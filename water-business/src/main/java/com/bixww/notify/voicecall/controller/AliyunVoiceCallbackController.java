package com.bixww.notify.voicecall.controller;

import com.bixww.notify.sendLog.model.SsNotifySendLog;
import com.bixww.notify.sendLog.service.SsNotifySendLogService;
import com.bixww.notify.voicecall.config.AliyunVoiceStatusCodeMapper;
import com.bixww.notify.voicecall.dto.AliyunVoiceCallbackDTO;
import com.bixww.notify.voicecall.dto.AliyunVoiceCallbackResponse;
import com.bixww.xcommon.constants.HandleStatusEnum;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/aliyun/voice")
public class AliyunVoiceCallbackController {
    private final Logger log = LoggerFactory.getLogger(AliyunVoiceCallbackController.class);
    @Autowired
    private SsNotifySendLogService ssNotifySendLogService;

    @PostMapping("/callback")
    public AliyunVoiceCallbackResponse receiveVoiceCallback(@RequestBody List<AliyunVoiceCallbackDTO> callbackList) {
        log.info("收到阿里云语音回执，共 {} 条记录", callbackList.size());

        for (AliyunVoiceCallbackDTO callback : callbackList) {
            log.info("通话记录：callId={}, callee={}, status={}, msg={}, duration={}秒",
                    callback.getCall_id(),
                    callback.getCallee(),
                    callback.getStatus_code(),
                    callback.getStatus_msg(),
                    callback.getDuration()
            );

            String outId = callback.getOut_id();
            String statusCode = callback.getStatus_code();
            String description = AliyunVoiceStatusCodeMapper.getDescription(statusCode);
            boolean isAnswered = AliyunVoiceStatusCodeMapper.isAnswered(statusCode);
            SsNotifySendLog ssNotifySendLog = ssNotifySendLogService.getByOutId(outId);
            ssNotifySendLog.setSendStatus(isAnswered ? HandleStatusEnum.RECEIVED.getCode() : HandleStatusEnum.FAILED.getCode());
            ssNotifySendLog.setComments(description);
            ssNotifySendLogService.update(ssNotifySendLog);
        }
        // 阿里云要求返回 200+OK 即认为成功
        return AliyunVoiceCallbackResponse.ok();
    }
}
