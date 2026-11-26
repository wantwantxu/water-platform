package com.bixww.duty.job;

import org.quartz.Job;

public interface DynamicJob extends Job {
    void executeTask();
}
