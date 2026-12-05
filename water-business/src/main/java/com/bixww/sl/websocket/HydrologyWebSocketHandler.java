package com.bixww.sl.websocket;

import com.bixww.auth.abac.engine.PolicyEvaluator;
import com.bixww.auth.basic.service.LoginTokenRedisService;
import com.bixww.auth.basic.util.JwtTokenUtil;
import com.bixww.auth.core.context.DataScopeContext;
import com.bixww.auth.core.service.OauthUser;
import com.bixww.sl.query.RsvrQueryParam;
import com.bixww.sl.query.StationTimeSeriesQuery;
import com.bixww.sl.query.WaterQuery;
import com.bixww.sl.service.StPptnRService;
import com.bixww.sl.service.StRsvrRService;
import com.bixww.sl.service.WaterService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Component
public class HydrologyWebSocketHandler extends TextWebSocketHandler {

    private static final Logger LOGGER = LoggerFactory.getLogger(HydrologyWebSocketHandler.class);
    private static final ScheduledExecutorService SCHEDULER = createScheduler();

    private static ScheduledExecutorService createScheduler() {
        ScheduledThreadPoolExecutor executor = new ScheduledThreadPoolExecutor(2, runnable -> {
            Thread thread = new Thread(runnable, "hydrology-websocket");
            thread.setDaemon(true);
            return thread;
        });
        executor.setRemoveOnCancelPolicy(true);
        return executor;
    }

    private final JwtTokenUtil jwtTokenUtil;
    private final LoginTokenRedisService loginTokenRedisService;
    private final UserDetailsService userDetailsService;
    private final PolicyEvaluator policyEvaluator;
    private final StPptnRService rainService;
    private final WaterService waterService;
    private final StRsvrRService reservoirService;
    private final ObjectMapper objectMapper;
    private final Map<WebSocketSession, ScheduledFuture<?>> tasks = new ConcurrentHashMap<>();
    /** 每个连接缓存最终作用域，只在角色或策略版本变化时重新求值。 */
    private final Map<WebSocketSession, ScopeState> scopes = new ConcurrentHashMap<>();

    public HydrologyWebSocketHandler(JwtTokenUtil jwtTokenUtil,
                                     LoginTokenRedisService loginTokenRedisService,
                                     UserDetailsService userDetailsService,
                                     PolicyEvaluator policyEvaluator,
                                     StPptnRService rainService,
                                     WaterService waterService,
                                     StRsvrRService reservoirService,
                                     ObjectMapper objectMapper) {
        this.jwtTokenUtil = jwtTokenUtil;
        this.loginTokenRedisService = loginTokenRedisService;
        this.userDetailsService = userDetailsService;
        this.policyEvaluator = policyEvaluator;
        this.rainService = rainService;
        this.waterService = waterService;
        this.reservoirService = reservoirService;
        this.objectMapper = objectMapper;
    }

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        String token = getToken(session);
        if (token == null) {
            session.close(CloseStatus.POLICY_VIOLATION.withReason("缺少 Token"));
            return;
        }
        String username;
        String jti;
        UserDetails user;
        try {
            username = jwtTokenUtil.getUserNameFromToken(token);
            jti = jwtTokenUtil.getJtiFromToken(token);
            if (username == null || jti == null || jwtTokenUtil.isTokenExpired(token)
                    || !loginTokenRedisService.isValid(username, jti)) {
                session.close(CloseStatus.POLICY_VIOLATION.withReason("Token 无效"));
                return;
            }
            user = userDetailsService.loadUserByUsername(username);
            if (!user.isEnabled() || !user.isAccountNonLocked()) {
                session.close(CloseStatus.POLICY_VIOLATION.withReason("账号不可用"));
                return;
            }
        } catch (Exception e) {
            LOGGER.warn("WebSocket 认证失败: {}", e.getClass().getSimpleName());
            session.close(CloseStatus.POLICY_VIOLATION.withReason("Token 无效"));
            return;
        }

        tasks.put(session, SCHEDULER.scheduleAtFixedRate(() -> pushSnapshots(session, username, jti),
                0, 30, TimeUnit.SECONDS));
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        if ("ping".equals(message.getPayload())) {
            send(session, Collections.singletonMap("ping", true));
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        ScheduledFuture<?> task = tasks.remove(session);
        if (task != null) {
            task.cancel(false);
        }
        scopes.remove(session);
    }

    @Override
    public void handleTransportError(WebSocketSession session, Throwable exception) {
        LOGGER.debug("WebSocket 传输异常: {}", exception.getClass().getSimpleName());
        closeQuietly(session, CloseStatus.SERVER_ERROR);
    }

    private void pushSnapshots(WebSocketSession session, String username, String jti) {
        if (!session.isOpen()) {
            return;
        }
        DataScopeContext.clear();
        try {
            if (!loginTokenRedisService.isValid(username, jti)) {
                closeQuietly(session, CloseStatus.NORMAL.withReason("登录状态已失效"));
                return;
            }
            UserDetails user = userDetailsService.loadUserByUsername(username);
            if (!user.isEnabled() || !user.isAccountNonLocked()) {
                closeQuietly(session, CloseStatus.POLICY_VIOLATION.withReason("账号不可用"));
                return;
            }
            boolean superAdmin = user instanceof OauthUser
                    && "ALL".equalsIgnoreCase(((OauthUser) user).getDataScope());
            List<String> roleIds = superAdmin ? Collections.emptyList() : user.getAuthorities().stream()
                    .map(GrantedAuthority::getAuthority)
                    .filter(authority -> authority != null && authority.startsWith("ROLE_"))
                    .map(authority -> authority.substring("ROLE_".length()))
                    .collect(Collectors.toList());
            String version = superAdmin ? "superadmin" : policyEvaluator.scopeVersion(roleIds);
            ScopeState state = scopes.get(session);
            if (state == null || !state.matches(superAdmin, roleIds, version)) {
                Set<String> allowedStcds = superAdmin ? null : policyEvaluator.evaluate(roleIds);
                String tableKey = superAdmin || allowedStcds == null
                        ? null : policyEvaluator.ensureScope(roleIds, version, allowedStcds);
                state = new ScopeState(superAdmin || allowedStcds == null, roleIds,
                        tableKey == null ? version : version + "|" + tableKey, allowedStcds);
                scopes.put(session, state);
            }
            DataScopeContext.setSnapshot(state.snapshot());
            send(session, message("rbjointrain", rainService.getLatestRain(new StationTimeSeriesQuery())));
            send(session, message("water", waterService.listLatest(new WaterQuery())));
            send(session, message("reservoir", reservoirService.getLatestByStation(new RsvrQueryParam())));
        } catch (Exception e) {
            LOGGER.error("WebSocket 水雨情推送失败", e);
            closeQuietly(session, CloseStatus.SERVER_ERROR.withReason("数据推送失败"));
        } finally {
            DataScopeContext.clear();
        }
    }

    private Map<String, Object> message(String type, Object data) {
        Map<String, Object> message = new LinkedHashMap<>();
        message.put("type", type);
        message.put("data", data);
        return message;
    }

    private void send(WebSocketSession session, Object payload) throws Exception {
        synchronized (session) {
            if (session.isOpen()) {
                session.sendMessage(new TextMessage(objectMapper.writeValueAsString(payload)));
            }
        }
    }

    private String getToken(WebSocketSession session) {
        String authorization = session.getHandshakeHeaders().getFirst("Authorization");
        if (authorization != null && authorization.startsWith("Bearer ")) {
            return authorization.substring("Bearer ".length()).trim();
        }
        Map<String, String> parameters = session.getUri().getQuery() == null
                ? Collections.emptyMap() : parseQuery(session.getUri().getQuery());
        String token = parameters.get("token");
        return token == null ? parameters.get("access_token") : token;
    }

    private Map<String, String> parseQuery(String query) {
        Map<String, String> parameters = new LinkedHashMap<>();
        for (String pair : query.split("&")) {
            String[] values = pair.split("=", 2);
            if (values.length == 2 && ("token".equals(values[0]) || "access_token".equals(values[0]))) {
                try {
                    parameters.put(values[0], java.net.URLDecoder.decode(values[1], "UTF-8"));
                } catch (IllegalArgumentException | java.io.UnsupportedEncodingException e) {
                    return Collections.emptyMap();
                }
            }
        }
        return parameters;
    }

    private void closeQuietly(WebSocketSession session, CloseStatus status) {
        ScheduledFuture<?> task = tasks.remove(session);
        if (task != null) {
            task.cancel(false);
        }
        scopes.remove(session);
        try {
            session.close(status);
        } catch (Exception e) {
            LOGGER.debug("关闭 WebSocket 失败: {}", e.getClass().getSimpleName());
        }
    }

    private static final class ScopeState {
        private final boolean superAdmin;
        private final List<String> roleIds;
        private final String version;
        private final Set<String> allowedStcds;

        private ScopeState(boolean superAdmin, List<String> roleIds, String version, Set<String> allowedStcds) {
            this.superAdmin = superAdmin;
            this.roleIds = roleIds == null ? Collections.emptyList() : new ArrayList<>(roleIds);
            this.version = version;
            this.allowedStcds = allowedStcds == null ? null : new HashSet<>(allowedStcds);
        }

        private boolean matches(boolean candidateSuperAdmin, List<String> candidateRoleIds, String candidateVersion) {
            return superAdmin == candidateSuperAdmin
                    && roleIds.equals(candidateRoleIds)
                    && Objects.equals(version, candidateVersion);
        }

        private DataScopeContext.ScopeSnapshot snapshot() {
            return superAdmin
                    ? DataScopeContext.ScopeSnapshot.all(version)
                    : DataScopeContext.ScopeSnapshot.of(allowedStcds, version);
        }
    }
}
