package com.bixww.notify.api.v1.service.impl;

import com.bixww.notify.api.v1.config.NotifyMethodEnum;
import com.bixww.notify.api.v1.config.NotifyTemplateConfig;
import com.bixww.notify.api.v1.dto.NotifyResult;
import com.bixww.notify.api.v1.dto.NotifyRuleRequest;
import com.bixww.notify.api.v1.service.NotifyEscalationService;
import com.bixww.notify.api.v1.service.NotifyMiddlewareService;
import com.bixww.notify.notifyRule.dto.ConfigNotifyRuleAndRouteDTO;
import com.bixww.notify.notifyRule.dto.ConfigNotifyRuleRouteDTO;
import com.bixww.notify.notifyRule.dto.RelPersonnelAndTagDTO;
import com.bixww.notify.notifyRule.model.SsConfigChannelAccount;
import com.bixww.notify.notifyRule.query.PersonnelTagQuery;
import com.bixww.notify.notifyRule.service.SsConfigChannelAccountService;
import com.bixww.notify.notifyRule.service.SsConfigNotifyRuleService;
import com.bixww.notify.notifyRule.service.SsRelPersonnelTagService;
import com.bixww.notify.sendLog.service.SsNotifySendLogService;
import com.bixww.notify.sms4j.service.*;
import com.bixww.notify.voicecall.service.AliyunVoiceService;
import com.bixww.notify.weixin.config.WxMpProperties;
import com.bixww.notify.weixin.service.WeixinService;
import com.bixww.xcommon.constants.WarnTypeEnum;
import com.bixww.xcommon.constants.StatusEnum;
import com.bixww.xcommon.util.CollectionUtils;
import com.bixww.xcommon.util.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.Locale;
import java.util.stream.Collectors;

/**
 * 通知中间件服务实现。
 * <p>
 * 根据通知规则路由解析模板与接收人，按渠道分发通知；
 * 发送成功后自动触发下一级升级调度。
 * </p>
 */
@Service
public class NotifyMiddlewareServiceImpl implements NotifyMiddlewareService {

    private static final Logger log = LoggerFactory.getLogger(NotifyMiddlewareServiceImpl.class);
    private static final Map<String, String> TEMPLATE_KEY_ALIASES;

    static {
        Map<String, String> aliases = new HashMap<>();
        aliases.put("RAIN_OVER_1H", "RAIN_OVERTHRESHOLD_1H");
        aliases.put("RAIN_OVER_3H", "RAIN_OVERTHRESHOLD_3H");
        aliases.put("RAIN_OVER_6H", "RAIN_OVERTHRESHOLD_6H");
        aliases.put("POWERSTATION_FLOW_CHANGE", "POWERSTATION_FLOW_UP");
        TEMPLATE_KEY_ALIASES = Collections.unmodifiableMap(aliases);
    }

    @Value("${platform.notify.enabled:true}")
    private boolean notifyEnabled;

    @Autowired
    private SsConfigNotifyRuleService notifyRuleService;
    @Autowired
    private SsRelPersonnelTagService ssRelPersonnelTagService;
    @Autowired
    private NotifyTemplateConfig notifyTemplateConfig;
    @Autowired
    private SmsService smsService;
    @Autowired
    private DingdingService dingdingService;
    @Autowired
    private AliyunVoiceService aliyunVoiceService;
    @Autowired
    private WechatWorkService wechatWorkService;
    @Autowired
    private EmailService emailService;
    @Autowired
    private WeixinService weixinService;
    @Autowired
    private WxMpProperties wxMpProperties;
    @Autowired(required = false)
    @Lazy
    private NotifyEscalationService notifyEscalationService;
    @Autowired(required = false)
    private SsNotifySendLogService sendLogService;
    @Autowired
    private SsConfigChannelAccountService channelAccountService;

    /**
     * 按通知规则发送指定级别的通知。
     * <p>
     * 未指定 sendLevel 时自动取规则中的最低级别；发送成功后创建下一级待通知记录。
     * </p>
     *
     * @param request 通知规则请求
     * @return 发送结果
     */
    @Override
    public NotifyResult sendNotifyByRule(NotifyRuleRequest request) {
        if (!notifyEnabled) {
            log.info("[通知中间件] 通知服务已关闭，跳过发送 warnLogId={}", request.getWarnLogId());
            NotifyResult result = new NotifyResult();
            result.setSuccess(false);
            result.setMessage("通知服务已关闭（notify.enabled=false）");
            result.setTimestamp(System.currentTimeMillis());
            return result;
        }
        log.info("[通知中间件] 开始发送 warnLogId={}, warnType={}, targetType={}, forceMethod={}, manual={}, ruleIds={}",
                request.getWarnLogId(), request.getWarnType(), request.getTargetType(),
                request.getForceMethod(), request.getManual(), request.getRuleId());
        String routeTargetType = resolveRouteTargetType(request);
        if (routeTargetType == null && StringUtils.isNotBlank(request.getTargetType())) {
            log.info("[通知中间件] 人工强制渠道，不按对内/对外过滤路由 warnLogId={}, requestTargetType={}",
                    request.getWarnLogId(), request.getTargetType());
        }
        if (request.getSendLevel() == null) {
            String forceMethod = request.getForceMethod();
            if (StringUtils.isNotBlank(forceMethod)) {
                Integer forcedLevel = resolveMinLevelForMethod(
                        request.getRuleId(), routeTargetType, forceMethod);
                if (forcedLevel == null) {
                    log.warn("[通知中间件] 未找到强制渠道路由 warnLogId={}, forceMethod={}, routeTargetType={}",
                            request.getWarnLogId(), forceMethod, routeTargetType);
                    return buildNoRouteResult(request, forceMethod);
                }
                request.setSendLevel(forcedLevel);
            } else {
                request.setSendLevel(resolveMinLevel(request.getRuleId(), routeTargetType));
            }
        }
        log.info("[通知中间件] 解析发送级别 warnLogId={}, sendLevel={}", request.getWarnLogId(), request.getSendLevel());
        List<ConfigNotifyRuleAndRouteDTO> notifyRuleAndRouteDTOList =
                loadNotifyRules(request.getRuleId(), routeTargetType);
        if (!hasAnyRoute(notifyRuleAndRouteDTOList)) {
            log.warn("[通知中间件] 无可用路由 warnLogId={}, routeTargetType={}", request.getWarnLogId(), routeTargetType);
            return buildNoRouteResult(request, request.getForceMethod());
        }

        Map<NotifyMethodEnum, String> methodToTemplateMap = new HashMap<>();
        Map<NotifyMethodEnum, List<String>> methodToPersonnelMap = new HashMap<>();

        for (ConfigNotifyRuleAndRouteDTO configNotifyRuleAndRouteDTO : notifyRuleAndRouteDTOList) {
            List<ConfigNotifyRuleRouteDTO> relNotifyRuleRouteList = configNotifyRuleAndRouteDTO.getRelNotifyRuleRoutes();
            if (CollectionUtils.isEmpty(relNotifyRuleRouteList)) {
                continue;
            }

            // 规则级别频率限制：在时间窗口内发送次数超过上限则跳过该规则
            Integer repeatWindowMinutes = configNotifyRuleAndRouteDTO.getRepeatWindowMinutes();
            Integer maxNotifyCount = configNotifyRuleAndRouteDTO.getMaxNotifyCount();
            if (sendLogService != null
                    && !Boolean.TRUE.equals(request.getManual())
                    && repeatWindowMinutes != null && repeatWindowMinutes > 0
                    && maxNotifyCount != null && maxNotifyCount > 0) {
                boolean canSend = sendLogService.canSendByRuleLimit(
                        configNotifyRuleAndRouteDTO.getId(),
                        request.getWarnType(),
                        repeatWindowMinutes,
                        maxNotifyCount);
                if (!canSend) {
                    log.info("通知规则[{}]在{}分钟窗口内已达最大通知次数{}，跳过本次发送",
                            configNotifyRuleAndRouteDTO.getId(), repeatWindowMinutes, maxNotifyCount);
                    continue;
                }
            }

            List<ConfigNotifyRuleRouteDTO> scopedRoutes = filterRoutesByLevel(relNotifyRuleRouteList, request.getSendLevel());

            Map<String, List<ConfigNotifyRuleRouteDTO>> routeMap = scopedRoutes.stream()
                    .collect(Collectors.groupingBy(
                            ConfigNotifyRuleRouteDTO::getNotifyMethod,
                            Collectors.collectingAndThen(
                                    Collectors.toList(),
                                    list -> list.stream()
                                            .sorted(Comparator.comparing(ConfigNotifyRuleRouteDTO::getLevel))
                                            .collect(Collectors.toList())
                            )
                    ));

            for (Map.Entry<String, List<ConfigNotifyRuleRouteDTO>> entry : routeMap.entrySet()) {
                String notifyMethod = entry.getKey();
                List<ConfigNotifyRuleRouteDTO> routes = entry.getValue();

                NotifyMethodEnum method = safeFromCode(notifyMethod);
                if (method == null) {
                    continue;
                }

                // 强制单一渠道：指定 forceMethod 时只保留该渠道，其它渠道跳过
                // 接收人仍按规则配置解析（满足"拨打给规则里配置的人员"）
                String forceMethod = request.getForceMethod();
                if (StringUtils.isNotBlank(forceMethod) && !forceMethod.equalsIgnoreCase(notifyMethod)) {
                    continue;
                }

                String templateKey = resolveTemplateKey(request.getWarnType());
                String templateId = lookupTemplateId(method, templateKey);
                if (StringUtils.isBlank(templateId)) {
                    // 单个渠道缺模板时跳过该渠道，避免阻断短信等其它渠道
                    log.error("模板没找到，跳过该渠道！method={}, templateKey={}", method, templateKey);
                    continue;
                }
                methodToTemplateMap.putIfAbsent(method, templateId);

                List<Integer> personnelTagIdList = routes.stream()
                        .map(ConfigNotifyRuleRouteDTO::getPersonnelTagId)
                        .filter(Objects::nonNull)
                        .distinct()
                        .collect(Collectors.toList());

                // 钉钉/企业微信/邮箱：走渠道账号配置（群发到所有启用的该类型账号），不走人员个人联系方式
                if (isChannelAccountMethod(method)) {
                    List<SsConfigChannelAccount> accounts = channelAccountService.listEnabled(method.getCode());
                    if (CollectionUtils.isEmpty(accounts)) {
                        log.warn("渠道[{}]没有启用的账号配置，跳过该渠道", method);
                        continue;
                    }
                    List<String> targets = accounts.stream()
                            .map(SsConfigChannelAccount::getTargetAddress)
                            .filter(StringUtils::isNotBlank)
                            .collect(Collectors.toList());
                    methodToPersonnelMap.computeIfAbsent(method, k -> new ArrayList<>()).addAll(targets);
                    continue;
                }

                // 短信/语音/微信公众号：走人员标签 → resolveContact
                if (CollectionUtils.isEmpty(personnelTagIdList)) {
                    log.warn("渠道[{}]未配置有效人员标签，跳过该渠道", method);
                    continue;
                }
                PersonnelTagQuery query = new PersonnelTagQuery();
                query.setTagIds(personnelTagIdList);
                List<RelPersonnelAndTagDTO> personnelList = ssRelPersonnelTagService.list(query);

                if (CollectionUtils.isEmpty(personnelList)) {
                    log.warn("渠道[{}]根据人员标签没有找到人员信息，跳过该渠道", method);
                    continue;
                }

                List<String> contacts = personnelList.stream()
                        .map(dto -> resolveContact(method, dto))
                        .filter(Objects::nonNull)
                        .collect(Collectors.toList());
                if (CollectionUtils.isEmpty(contacts)) {
                    log.warn("渠道[{}]人员标签下未找到有效联系方式，跳过该渠道", method);
                    continue;
                }
                methodToPersonnelMap.computeIfAbsent(method, k -> new ArrayList<>()).addAll(contacts);
                log.info("[通知中间件] 解析渠道 warnLogId={}, method={}, template={}, targets={}",
                        request.getWarnLogId(), method.getCode(), templateId, contacts);
            }
        }

        log.info("[通知中间件] 待发送渠道 warnLogId={}, methods={}, personnelMap={}",
                request.getWarnLogId(), methodToTemplateMap.keySet(), methodToPersonnelMap);

        // 第二阶段：逐渠道发送。每个渠道用独立 try-catch 隔离，
        // 任一渠道失败（含语音 AK 报错等）绝不影响其他渠道，避免“渠道串扰”导致漏发短信等问题。
        List<NotifyResult> channelResults = new ArrayList<>();
        List<String> succeededChannels = new ArrayList<>();
        boolean anyChannelAttempted = false;
        boolean anyChannelSuccess = false;

        for (Map.Entry<NotifyMethodEnum, String> entry : methodToTemplateMap.entrySet()) {
            NotifyMethodEnum method = entry.getKey();
            String templateId = entry.getValue();
            List<String> targets = methodToPersonnelMap.getOrDefault(method, Collections.emptyList());

            log.debug("得到模板ID[{}]，目标号码[{}]", templateId, targets);
            if (templateId == null || targets.isEmpty()) {
                log.warn("[通知中间件] 跳过空目标渠道 warnLogId={}, method={}", request.getWarnLogId(), method);
                continue;
            }

            log.info("[通知中间件] 开始调用渠道 warnLogId={}, method={}, targets={}",
                    request.getWarnLogId(), method.getCode(), targets);

            NotifyResult channelResult;
            try {
                switch (method) {
                    case WECHAT:
                        channelResult = weixinService.send(templateId, targets, request);
                        break;
                    case SMS:
                        channelResult = smsService.send(templateId, targets, request);
                        break;
                    case VOICE_CALL:
                        channelResult = aliyunVoiceService.send(templateId, targets, request);
                        break;
                    case EMAIL:
                        channelResult = emailService.send(templateId, targets, request);
                        break;
                    case DINGDING:
                        channelResult = dingdingService.send(templateId, targets, request);
                        break;
                    case WECHAT_WORK:
                        channelResult = wechatWorkService.send(templateId, targets, request);
                        break;
                    default:
                        log.warn("暂不支持的通知方式: {}", method);
                        continue;
                }
            } catch (Exception e) {
                // 渠道发送本身抛出未捕获异常：记录失败，不影响后续渠道
                log.error("通知渠道发送异常，method={}，warnLogId={}，错误={}", method, request.getWarnLogId(), e.getMessage(), e);
                channelResult = new NotifyResult(false,
                        "渠道发送异常：" + method + " - " + e.getMessage(), "", System.currentTimeMillis());
            }

            anyChannelAttempted = true;
            if (channelResult != null) {
                channelResults.add(channelResult);
                log.info("[通知中间件] 渠道返回 warnLogId={}, method={}, success={}, message={}, okTargets={}, failTargets={}",
                        request.getWarnLogId(), method.getCode(), channelResult.isSuccess(),
                        channelResult.getMessage(), channelResult.getSuccessTargets(), channelResult.getFailedTargets());
                if (channelResult.isSuccess() || !CollectionUtils.isEmpty(channelResult.getSuccessTargets())) {
                    anyChannelSuccess = true;
                    succeededChannels.add(method.getCode());
                }
            }
        }

        // 聚合所有渠道结果：合并成功/失败目标，整体成功当且仅当至少有一个渠道成功
        NotifyResult result = new NotifyResult();
        result.setTimestamp(System.currentTimeMillis());
        result.setTaskId(UUID.randomUUID().toString());
        result.setSuccessChannels(succeededChannels);
        if (!anyChannelAttempted) {
            result.setSuccess(false);
            result.setMessage(buildNoRouteMessage(request));
        } else if (anyChannelSuccess) {
            result.setSuccess(true);
            result.setMessage(buildAggregatedMessage(succeededChannels, channelResults, true));
        } else {
            result.setSuccess(false);
            result.setMessage(buildAggregatedMessage(succeededChannels, channelResults, false));
        }
        // 合并各渠道的成功/失败目标，便于上游统计
        for (NotifyResult cr : channelResults) {
            if (cr.getSuccessTargets() != null) {
                result.getSuccessTargets().addAll(cr.getSuccessTargets());
            }
            if (cr.getFailedTargets() != null) {
                result.getFailedTargets().addAll(cr.getFailedTargets());
            }
        }

        log.info("[通知中间件] 发送结束 warnLogId={}, success={}, message={}, channels={}, targets={}",
                request.getWarnLogId(), result.isSuccess(), result.getMessage(),
                result.getSuccessChannels(), result.getSuccessTargets());
        // 只要至少一个渠道发送成功，就触发下一级升级通知调度
        if (anyChannelSuccess
                && notifyEscalationService != null
                && request.getSendLevel() != null
                && StringUtils.isNotBlank(request.getWarnLogId())) {
            notifyEscalationService.scheduleNextLevel(request, request.getSendLevel());
        }
        return result;
    }

    /**
     * 汇总各渠道发送结果为一段可读消息。
     *
     * @param channelResults 各渠道结果
     * @param anySuccess     是否至少有一个渠道成功
     * @return 汇总消息
     */
    private String buildAggregatedMessage(List<String> succeededChannels, List<NotifyResult> channelResults, boolean anySuccess) {
        int ok = 0;
        int fail = 0;
        for (NotifyResult cr : channelResults) {
            if (cr.isSuccess()) {
                ok++;
            } else {
                fail++;
            }
        }
        String channelDesc = succeededChannels.stream()
                .map(this::describeNotifyMethod)
                .distinct()
                .collect(Collectors.joining("、"));
        if (!StringUtils.isNotBlank(channelDesc)) {
            channelDesc = "通知";
        }
        return anySuccess
                ? channelDesc + "发送完成（成功渠道 " + ok + "，失败渠道 " + fail + "）"
                : channelDesc + "发送失败（共 " + fail + " 个渠道）";
    }

    /**
     * 路由查询用的通知对象类型。
     * <p>
     * 人工手动强制渠道（如界面点击「拨打语音」）时，不按对内/对外过滤，
     * 避免规则里仅配置「对外二级语音」而请求带 internal 导致匹配失败。
     * </p>
     */
    private String resolveRouteTargetType(NotifyRuleRequest request) {
        if (Boolean.TRUE.equals(request.getManual()) && StringUtils.isNotBlank(request.getForceMethod())) {
            return null;
        }
        return request.getTargetType();
    }

    /**
     * 解析规则中的最低通知级别。
     *
     * @param ruleIds    规则 ID 列表
     * @param targetType 通知目标类型
     * @return 最低级别，默认 1
     */
    private int resolveMinLevel(List<Integer> ruleIds, String targetType) {
        if (CollectionUtils.isEmpty(ruleIds)) {
            return 1;
        }
        Integer level = resolveMinLevelForMethod(ruleIds, targetType, null);
        return level != null ? level : 1;
    }

    /**
     * 解析指定通知渠道在规则中的最低级别。
     * <p>
     * 人工手动拨打语音时，语音路由常配置在二级及以上升级链路中；
     * 若仍取全局最低级别（通常为短信一级），会导致强制渠道被全部跳过。
     * </p>
     *
     * @param ruleIds      规则 ID 列表
     * @param targetType   通知目标类型
     * @param notifyMethod 指定渠道编码，为 null 时取任意渠道的最低级别
     * @return 最低级别，未匹配到有效路由时返回 null
     */
    private Integer resolveMinLevelForMethod(List<Integer> ruleIds, String targetType, String notifyMethod) {
        if (CollectionUtils.isEmpty(ruleIds)) {
            return null;
        }
        return loadNotifyRules(ruleIds, targetType).stream()
                .map(ConfigNotifyRuleAndRouteDTO::getRelNotifyRuleRoutes)
                .filter(Objects::nonNull)
                .flatMap(List::stream)
                .filter(route -> notifyMethod == null
                        || notifyMethod.equalsIgnoreCase(route.getNotifyMethod()))
                .map(ConfigNotifyRuleRouteDTO::getLevel)
                .filter(Objects::nonNull)
                .min(Comparator.naturalOrder())
                .orElse(null);
    }

    private List<ConfigNotifyRuleAndRouteDTO> loadNotifyRules(List<Integer> ruleIds, String targetType) {
        List<ConfigNotifyRuleAndRouteDTO> rules = notifyRuleService.listRelRoute(ruleIds, targetType);
        rules.removeIf(rule -> !isRuleEnabled(rule.getStatus()));
        sanitizeRuleRoutes(rules);
        if (!hasAnyRoute(rules) && StringUtils.isNotBlank(targetType)) {
            log.warn("targetType={} 未匹配到通知路由，回退为不区分通知对象查询", targetType);
            rules = notifyRuleService.listRelRoute(ruleIds, null);
            rules.removeIf(rule -> !isRuleEnabled(rule.getStatus()));
            sanitizeRuleRoutes(rules);
        }
        return rules;
    }

    private boolean isRuleEnabled(String status) {
        if (!StringUtils.isNotBlank(status)) {
            return true;
        }
        return String.valueOf(StatusEnum.ENABLED.getNumCode()).equals(status)
                || StatusEnum.ENABLED.getCode().equalsIgnoreCase(status);
    }

    private void sanitizeRuleRoutes(List<ConfigNotifyRuleAndRouteDTO> rules) {
        if (CollectionUtils.isEmpty(rules)) {
            return;
        }
        for (ConfigNotifyRuleAndRouteDTO rule : rules) {
            List<ConfigNotifyRuleRouteDTO> routes = rule.getRelNotifyRuleRoutes();
            if (CollectionUtils.isEmpty(routes)) {
                rule.setRelNotifyRuleRoutes(Collections.emptyList());
                continue;
            }
            List<ConfigNotifyRuleRouteDTO> validRoutes = routes.stream()
                    .filter(route -> StringUtils.isNotBlank(route.getNotifyMethod()))
                    .filter(route -> {
                        NotifyMethodEnum method = safeFromCode(route.getNotifyMethod());
                        if (method == null) {
                            return false;
                        }
                        if (isChannelAccountMethod(method)) {
                            return true;
                        }
                        return route.getPersonnelTagId() != null;
                    })
                    .collect(Collectors.toList());
            rule.setRelNotifyRuleRoutes(validRoutes);
        }
    }

    private boolean hasAnyRoute(List<ConfigNotifyRuleAndRouteDTO> rules) {
        if (CollectionUtils.isEmpty(rules)) {
            return false;
        }
        return rules.stream()
                .map(ConfigNotifyRuleAndRouteDTO::getRelNotifyRuleRoutes)
                .filter(Objects::nonNull)
                .anyMatch(routes -> !routes.isEmpty());
    }

    private String lookupTemplateId(NotifyMethodEnum method, String templateKey) {
        if (StringUtils.isBlank(templateKey)) {
            return null;
        }
        String templateId = notifyTemplateConfig.getTemplate(method, templateKey);
        if (StringUtils.isNotBlank(templateId)) {
            return templateId;
        }
        String aliasKey = TEMPLATE_KEY_ALIASES.get(templateKey);
        if (StringUtils.isNotBlank(aliasKey)) {
            templateId = notifyTemplateConfig.getTemplate(method, aliasKey);
            if (StringUtils.isNotBlank(templateId)) {
                return templateId;
            }
        }
        if (!templateKey.endsWith("_THRESHOLD")) {
            templateId = notifyTemplateConfig.getTemplate(method, templateKey + "_THRESHOLD");
            if (StringUtils.isNotBlank(templateId)) {
                return templateId;
            }
        }
        // 微信公众号：未按报警类型配置模板时，回退到全局 wx.mp.templateId，避免漏配阻断推送
        if (method == NotifyMethodEnum.WECHAT && wxMpProperties != null) {
            String globalTplId = wxMpProperties.getTemplateId();
            if (StringUtils.isNotBlank(globalTplId)) {
                return globalTplId;
            }
        }
        return null;
    }

    private NotifyResult buildNoRouteResult(NotifyRuleRequest request, String forceMethod) {
        NotifyResult result = new NotifyResult();
        result.setSuccess(false);
        result.setTimestamp(System.currentTimeMillis());
        result.setTaskId(UUID.randomUUID().toString());
        if (StringUtils.isNotBlank(forceMethod)) {
            result.setMessage("通知规则中未配置「"
                    + describeNotifyMethod(forceMethod)
                    + "」路由，请在消息规则中补充对应级别的人员标签与通知方式");
        } else {
            result.setMessage("通知规则中未配置可用的通知路由（"
                    + describeTargetType(request.getTargetType())
                    + "），请检查消息规则、人员标签及报警配置关联");
        }
        return result;
    }

    private String buildNoRouteMessage(NotifyRuleRequest request) {
        String forceMethod = request.getForceMethod();
        if (StringUtils.isNotBlank(forceMethod)) {
            return "未匹配到可发送的「"
                    + describeNotifyMethod(forceMethod)
                    + "」路由（"
                    + describeTargetType(request.getTargetType())
                    + "，级别 "
                    + request.getSendLevel()
                    + "），请检查人员标签、手机号或渠道账号配置";
        }
        return "未匹配到可发送的通知路由（级别 "
                + request.getSendLevel()
                + "，"
                + describeTargetType(request.getTargetType())
                + "），请检查消息规则、人员标签及渠道账号配置";
    }

    private String describeNotifyMethod(String notifyMethod) {
        NotifyMethodEnum method = safeFromCode(notifyMethod);
        return method == null ? notifyMethod : method.getDesc();
    }

    private String describeTargetType(String targetType) {
        if ("internal".equalsIgnoreCase(targetType)) {
            return "对内通知";
        }
        if ("external".equalsIgnoreCase(targetType)) {
            return "对外通知";
        }
        return StringUtils.isNotBlank(targetType) ? targetType : "未指定目标";
    }

    private String resolveTemplateKey(String warnType) {
        if (StringUtils.isBlank(warnType)) {
            return warnType;
        }
        String enumKey = WarnTypeEnum.toTemplateKey(warnType);
        if (StringUtils.isNotBlank(enumKey)) {
            return enumKey;
        }
        return warnType.toUpperCase(Locale.ROOT);
    }

    private NotifyMethodEnum safeFromCode(String notifyMethod) {
        if (StringUtils.isBlank(notifyMethod)) {
            return null;
        }
        try {
            return NotifyMethodEnum.fromCode(notifyMethod);
        } catch (IllegalArgumentException ex) {
            log.warn("忽略无效通知方式: {}", notifyMethod);
            return null;
        }
    }

    /**
     * 按发送级别过滤路由。
     *
     * @param routes    路由列表
     * @param sendLevel 发送级别，为 null 时返回全部
     * @return 过滤后的路由
     */
    private List<ConfigNotifyRuleRouteDTO> filterRoutesByLevel(
            List<ConfigNotifyRuleRouteDTO> routes,
            Integer sendLevel) {
        if (sendLevel == null) {
            return routes.stream()
                    .filter(route -> StringUtils.isNotBlank(route.getNotifyMethod()))
                    .collect(Collectors.toList());
        }
        return routes.stream()
                .filter(route -> StringUtils.isNotBlank(route.getNotifyMethod()))
                .filter(route -> route.getLevel() != null && route.getLevel().equals(sendLevel))
                .collect(Collectors.toList());
    }

    /**
     * 根据通知方式解析人员联系方式。
     *
     * @param method 通知方式
     * @param dto    人员标签关联信息
     * @return 联系方式，不支持时返回 null
     */
    private String resolveContact(NotifyMethodEnum method, RelPersonnelAndTagDTO dto) {
        switch (method) {
            case SMS:
            case VOICE_CALL:
                return StringUtils.isNotBlank(dto.getTel()) ? dto.getTel() : null;
            case EMAIL:
                return StringUtils.isNotBlank(dto.getEmail()) ? dto.getEmail() : null;
            case DINGDING:
                return StringUtils.isNotBlank(dto.getDingtalkId()) ? dto.getDingtalkId() : null;
            case WECHAT_WORK:
                return StringUtils.isNotBlank(dto.getWechatworkId()) ? dto.getWechatworkId() : null;
            case WECHAT:
                return StringUtils.isNotBlank(dto.getWechatId()) ? dto.getWechatId() : null;
            default:
                log.warn("未知的通知方式: {}", method);
                return null;
        }
    }

    /**
     * 判断是否为"渠道账号"类渠道（钉钉/企业微信/邮箱）。
     * <p>
     * 这三类渠道的发送目标来自 {@code ss_config_channel_account} 表（群webhook/邮箱地址），
     * 不走人员个人联系方式。
     * </p>
     *
     * @param method 通知方式
     * @return true 表示走渠道账号配置
     */
    private boolean isChannelAccountMethod(NotifyMethodEnum method) {
        return method == NotifyMethodEnum.DINGDING
                || method == NotifyMethodEnum.WECHAT_WORK
                || method == NotifyMethodEnum.EMAIL;
    }
}
