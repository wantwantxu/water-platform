package com.bixww.forecast.api.utils;

import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * 通用 Excel 导入分页监听器
 * @param <T> 读取的模型类
 */
public class ExcelImportUtilPageReadListener<T> extends AnalysisEventListener<T> {

    /** 每次处理的数量（分页大小） */
    private static final int BATCH_COUNT = 500;

    /** 缓存数据 */
    private List<T> cachedDataList = new ArrayList<>(BATCH_COUNT);

    /** 自定义处理逻辑（例如保存到数据库） */
    private final Consumer<List<T>> consumer;

    public ExcelImportUtilPageReadListener(Consumer<List<T>> consumer) {
        this.consumer = consumer;
    }

    @Override
    public void invoke(T data, AnalysisContext context) {
        cachedDataList.add(data);
        if (cachedDataList.size() >= BATCH_COUNT) {
            saveData();
            // 清理缓存
            cachedDataList = new ArrayList<>(BATCH_COUNT);
        }
    }

    @Override
    public void doAfterAllAnalysed(AnalysisContext context) {
        // 处理最后一批
        saveData();
    }

    /** 保存数据（调用外部的 consumer） */
    private void saveData() {
        if (!cachedDataList.isEmpty()) {
            consumer.accept(cachedDataList);
        }
    }
}
