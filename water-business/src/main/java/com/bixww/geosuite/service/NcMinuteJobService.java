package com.bixww.geosuite.service;

import java.io.File;
import java.util.concurrent.CompletableFuture;

//未来3小时分钟级预报
public interface NcMinuteJobService {
    public void startAsync(String ncAbs);



}
