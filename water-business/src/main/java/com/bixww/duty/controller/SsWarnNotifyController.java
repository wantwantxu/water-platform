package com.bixww.duty.controller;

import com.bixww.duty.dto.NotifyParamsDTO;
import com.bixww.duty.dto.NotifyResponseDTO;
import com.bixww.duty.service.SsWarnNotifyService;
import com.bixww.xcommon.vo.CommonResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 告警通知接口。
 * <p>
 * 供前端或内部服务触发对内/对外通知，实际发送委托 notify-hub 完成。
 * </p>
 */
@Slf4j
@RestController
@RequestMapping(value = "/ss/duty/warn/notify")
public class SsWarnNotifyController {

    @Autowired
    private SsWarnNotifyService service;

    /**
     * 发送告警通知。
     *
     * @param notifyParamsDTO 通知参数
     * @return 操作结果
     */
    @PostMapping(value = "/send")
    @ResponseBody
    public CommonResult<Object> send(@RequestBody NotifyParamsDTO notifyParamsDTO) {
        log.info("[告警通知] 收到发送请求 warnLogId={}, stcd={}, warnType={}, targetType={}, manual={}",
                notifyParamsDTO.getWarnLogId(),
                notifyParamsDTO.getStcd(),
                notifyParamsDTO.getWarnType(),
                notifyParamsDTO.getTargetType(),
                notifyParamsDTO.getManual());
        try {
            NotifyResponseDTO notifyResponseDTO = service.send(notifyParamsDTO);
            if (notifyResponseDTO.isSuccess()) {
                log.info("[告警通知] 发送完成 warnLogId={}, message={}",
                        notifyParamsDTO.getWarnLogId(), notifyResponseDTO.getBody());
                return CommonResult.success(null, notifyResponseDTO.getBody());
            }
            log.warn("[告警通知] 发送失败 warnLogId={}, message={}",
                    notifyParamsDTO.getWarnLogId(), notifyResponseDTO.getBody());
            return CommonResult.failed(notifyResponseDTO.getBody());
        } catch (Exception ex) {
            log.error("[告警通知] 发送异常 warnLogId={}, error={}",
                    notifyParamsDTO.getWarnLogId(), ex.getMessage(), ex);
            return CommonResult.failed(ex.getMessage());
        }
    }

    /**
     * 人工语音通知：仅需告警日志 ID，后端从日志查询语音模板参数后拨打。
     *
     * @param body 至少包含 warnLogId
     * @return 操作结果
     */
    @PostMapping(value = "/manualVoice")
    @ResponseBody
    public CommonResult<Object> manualVoice(@RequestBody NotifyParamsDTO body) {
        Integer warnLogId = body == null ? null : body.getWarnLogId();
        log.info("[人工语音] 收到请求 warnLogId={}", warnLogId);
        try {
            NotifyResponseDTO notifyResponseDTO = service.sendManualVoice(warnLogId);
            if (notifyResponseDTO.isSuccess()) {
                log.info("[人工语音] 发送完成 warnLogId={}, message={}",
                        warnLogId, notifyResponseDTO.getBody());
                return CommonResult.success(null, notifyResponseDTO.getBody());
            }
            log.warn("[人工语音] 发送失败 warnLogId={}, message={}",
                    warnLogId, notifyResponseDTO.getBody());
            return CommonResult.failed(notifyResponseDTO.getBody());
        } catch (Exception ex) {
            log.error("[人工语音] 发送异常 warnLogId={}, error={}", warnLogId, ex.getMessage(), ex);
            return CommonResult.failed(ex.getMessage());
        }
    }
}
