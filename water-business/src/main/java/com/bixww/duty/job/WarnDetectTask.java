package com.bixww.duty.job;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;


@Slf4j
@Component
@RequiredArgsConstructor
public class WarnDetectTask {
    //@Scheduled(cron = "0 * * * * ?")
    public void detect() {

    }

}
