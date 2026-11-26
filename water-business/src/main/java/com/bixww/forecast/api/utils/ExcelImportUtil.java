package com.bixww.forecast.api.utils;

import com.alibaba.excel.EasyExcel;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Excel 导入通用工具类
 */
public class ExcelImportUtil {

    /**
     * 通用 Excel 导入
     *
     * @param inputStream Excel 输入流
     * @param clazz       映射实体类
     * @param <T>         泛型
     * @return 数据列表
     */
    public static <T> List<T> importExcel(InputStream inputStream, Class<T> clazz) {
        List<T> list = new ArrayList<>();

        EasyExcel.read(inputStream, clazz,
                new ExcelImportUtilPageReadListener<T>(
                        dataList -> list.addAll(dataList)
                )).sheet().doRead();

        return list;
    }

    /**
     * 通用 Excel 导入（带回调函数）
     *
     * @param inputStream Excel 输入流
     * @param clazz       映射实体类
     * @param consumer    自定义处理逻辑（例如批量保存数据库）
     * @param <T>         泛型
     */
    public static <T> void importExcel(InputStream inputStream, Class<T> clazz, Consumer<List<T>> consumer) {
        EasyExcel.read(inputStream, clazz,
                new ExcelImportUtilPageReadListener<T>(consumer)).sheet().doRead();
    }
}
