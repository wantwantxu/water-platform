package com.bixww.forecast.api.utils;

import com.alibaba.excel.EasyExcel;
import com.bixww.forecast.api.model.SsFcstPeakLagTime;

import javax.servlet.http.HttpServletResponse;
import java.net.URLEncoder;
import java.util.List;

public class ExcelExportUtil {

    public static void export(HttpServletResponse response, List<SsFcstPeakLagTime> list) throws Exception {
        // 设置响应头
        response.setContentType("application/vnd.ms-excel");
        response.setCharacterEncoding("utf-8");
        String fileName = URLEncoder.encode("洪峰滞时数据", "UTF-8").replaceAll("\\+", "%20");
        response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");

        // 写出数据
        EasyExcel.write(response.getOutputStream(), SsFcstPeakLagTime.class)
                .sheet("洪峰滞时")
                .doWrite(list);
    }
}
