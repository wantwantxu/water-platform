package com.bixww.xcommon.exception;

import java.util.List;
import java.util.Map;

public class BatchSaveException extends RuntimeException {
    private final List<Map<String, Object>> failInfos;

    public BatchSaveException(List<Map<String, Object>> failInfos) {
        this.failInfos = failInfos;
    }

    public List<Map<String, Object>> getFailInfos() {
        return failInfos;
    }
}
