package com.bixww.duty.controller;

import com.bixww.duty.dto.StationWithWarnTypesDTO;
import com.bixww.duty.dto.WarnLogAndStationInfoDTO;
import com.bixww.duty.query.WarnLogQuery;
import com.bixww.duty.service.SsWarnLogService;
import com.bixww.xcommon.vo.CommonResult;
import com.bixww.xcommon.vo.IPage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;

@Slf4j
@RestController
@RequestMapping(value = "/ss/duty/warn/log")
public class SsWarnLogController {

    @Autowired
    private SsWarnLogService service;
    /** SSE 为长连接，单独线程池避免阻塞 Tomcat 工作线程 */
    private final ExecutorService warnCountSseExecutor = Executors.newCachedThreadPool();

    @GetMapping(value = "/updateHandleStatus")
    @ResponseBody
    public CommonResult<Integer> updateHandleStatus(@RequestParam(name = "id") Integer id, @RequestParam(name = "handleStatus") String handleStatus) {
        return CommonResult.success(service.updateHandleStatus(id, handleStatus));
    }

    /**
     * 关联测站信息
     * @return
     */
    @PostMapping(value = "/listPage")
    @ResponseBody
    public CommonResult<IPage<WarnLogAndStationInfoDTO>> listPage(@RequestBody WarnLogQuery query) {
        IPage<WarnLogAndStationInfoDTO> list = service.listPage(query);
        return CommonResult.success(list);
    }


    /**
     * 按报警类型分组统计报警数量
     * @return
     */
    @GetMapping(value = "/listCountByWarnType")
    @ResponseBody
    public CommonResult<List<Map<String, Object>>> listCountByWarnType(WarnLogQuery query) {
        List<Map<String, Object>> list = service.listCountByWarnType(query);
        return CommonResult.success(list);
    }

    /**
     * 按测站分组统计报警数量
     * @return
     */
    @GetMapping(value = "/listWarnCountByTypeAndStation")
    @ResponseBody
    public CommonResult<List<Map<String, Object>>> listWarnCountByTypeAndStation(WarnLogQuery query) {
        List<Map<String, Object>> list = service.listWarnCountByTypeAndStation(query);
        return CommonResult.success(list);
    }

    /**
     * SSE 实时推送报警数量（按报警类型+测站）
     * intervalSeconds: 推送间隔（秒），默认10秒
     */
    @GetMapping(value = "/sseWarnCountByTypeAndStation", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter sseWarnCountByTypeAndStation(
            WarnLogQuery query,
            HttpServletResponse response,
            @RequestParam(name = "intervalSeconds", required = false, defaultValue = "10") Long intervalSeconds) {
        // 反向代理（Nginx 等）默认会缓冲响应，导致 SSE 在 F12 中一直挂起且无数据刷新
        response.setHeader("X-Accel-Buffering", "no");
        response.setHeader("Cache-Control", "no-cache, no-transform");
        response.setCharacterEncoding("UTF-8");

        long safeInterval = Math.max(intervalSeconds == null ? 10L : intervalSeconds, 3L);
        SseEmitter emitter = new SseEmitter(0L);
        AtomicBoolean active = new AtomicBoolean(true);

        emitter.onCompletion(() -> active.set(false));
        emitter.onTimeout(() -> active.set(false));
        emitter.onError((e) -> active.set(false));

        warnCountSseExecutor.execute(() -> {
            try {
                try {
                    emitter.send(SseEmitter.event().comment("connected"));
                } catch (IOException | IllegalStateException sendException) {
                    active.set(false);
                    log.debug("sseWarnCountByTypeAndStation client disconnected before ready");
                    return;
                }
                while (active.get()) {
                    try {
                        List<Map<String, Object>> list = service.listWarnCountByTypeAndStation(query);
                        emitter.send(SseEmitter.event()
                                .name("warnCountUpdate")
                                .data(CommonResult.success(list)));
                    } catch (IOException | IllegalStateException sendException) {
                        active.set(false);
                        log.debug("sseWarnCountByTypeAndStation client disconnected");
                        break;
                    } catch (Exception pushException) {
                        log.warn("sseWarnCountByTypeAndStation push failed, retry after {}s", safeInterval, pushException);
                    }

                    if (!active.get()) {
                        break;
                    }
                    try {
                        Thread.sleep(safeInterval * 1000);
                    } catch (InterruptedException interruptedException) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                }
            } finally {
                try {
                    emitter.complete();
                } catch (Exception completeException) {
                    log.debug("sseWarnCountByTypeAndStation complete ignored", completeException);
                }
            }
        });
        return emitter;
    }

    /**
     * SSE 实时推送最近时间窗口内的报警记录（含测站信息）。
     * <p>
     * 每个推送周期重新查询 [now - windowMinutes, now] 窗口内、按 trigger_time 倒序的报警记录，
     * 复用 {@link SsWarnLogService#listPage} 渲染可读的 warnContent。前端按 id 去重判定“新报警”。
     * </p>
     * intervalSeconds: 推送间隔（秒），默认10秒；windowMinutes: 回看窗口（分钟），默认5分钟；size: 单次最多返回条数，默认50，上限100。
     */
    @GetMapping(value = "/sseRecentWarnLogs", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter sseRecentWarnLogs(
            WarnLogQuery query,
            HttpServletResponse response,
            @RequestParam(name = "intervalSeconds", required = false, defaultValue = "10") Long intervalSeconds,
            @RequestParam(name = "windowMinutes", required = false, defaultValue = "5") Long windowMinutes,
            @RequestParam(name = "size", required = false, defaultValue = "50") Integer size) {
        // 反向代理（Nginx 等）默认会缓冲响应，导致 SSE 在 F12 中一直挂起且无数据刷新
        response.setHeader("X-Accel-Buffering", "no");
        response.setHeader("Cache-Control", "no-cache, no-transform");
        response.setCharacterEncoding("UTF-8");

        long safeInterval = Math.max(intervalSeconds == null ? 10L : intervalSeconds, 3L);
        long safeWindowMinutes = Math.max(windowMinutes == null ? 5L : windowMinutes, 1L);
        int safeSize = Math.max(Math.min(size == null ? 50 : size, 100), 1);

        SseEmitter emitter = new SseEmitter(0L);
        AtomicBoolean active = new AtomicBoolean(true);

        emitter.onCompletion(() -> active.set(false));
        emitter.onTimeout(() -> active.set(false));
        emitter.onError((e) -> active.set(false));

        warnCountSseExecutor.execute(() -> {
            try {
                try {
                    emitter.send(SseEmitter.event().comment("connected"));
                } catch (IOException | IllegalStateException sendException) {
                    active.set(false);
                    log.debug("sseRecentWarnLogs client disconnected before ready");
                    return;
                }
                while (active.get()) {
                    try {
                        WarnLogQuery recentQuery = new WarnLogQuery();
                        recentQuery.setCurrent(1);
                        recentQuery.setSize(safeSize);
                        recentQuery.setSortField("trigger_time");
                        recentQuery.setSortOrder("desc");
                        LocalDateTime end = LocalDateTime.now();
                        LocalDateTime start = end.minusMinutes(safeWindowMinutes);
                        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
                        recentQuery.setStartDate(formatter.format(start));
                        recentQuery.setEndDate(formatter.format(end));

                        IPage<WarnLogAndStationInfoDTO> page = service.listPage(recentQuery);
                        List<WarnLogAndStationInfoDTO> records = page != null ? page.getRecords() : null;
                        emitter.send(SseEmitter.event()
                                .name("recentWarnLogs")
                                .data(CommonResult.success(records)));
                    } catch (IOException | IllegalStateException sendException) {
                        active.set(false);
                        log.debug("sseRecentWarnLogs client disconnected");
                        break;
                    } catch (Exception pushException) {
                        log.warn("sseRecentWarnLogs push failed, retry after {}s", safeInterval, pushException);
                    }

                    if (!active.get()) {
                        break;
                    }
                    try {
                        Thread.sleep(safeInterval * 1000);
                    } catch (InterruptedException interruptedException) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                }
            } finally {
                try {
                    emitter.complete();
                } catch (Exception completeException) {
                    log.debug("sseRecentWarnLogs complete ignored", completeException);
                }
            }
        });
        return emitter;
    }

    /**
     * 得到每个测站报警数量列表
     * @return
     */
    @GetMapping(value = "/listStationsWithWarnTypes")
    @ResponseBody
    public CommonResult<List<StationWithWarnTypesDTO>> listStationsWithWarnTypes(WarnLogQuery query) {
        List<StationWithWarnTypesDTO> list = service.listStationsWithWarnTypes(query);
        return CommonResult.success(list);
    }
}
