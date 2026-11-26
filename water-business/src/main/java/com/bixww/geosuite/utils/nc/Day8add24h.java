package com.bixww.geosuite.utils.nc;

import com.bixww.geosuite.config.NcProperties;
import com.bixww.geosuite.constant.AppConstants;
import com.bixww.geosuite.service.impl.NcDayHourJobServiceImpl;
import com.bixww.geosuite.utils.ArrayUtil;
import com.bixww.geosuite.utils.FormatContourData;
import com.bixww.geosuite.utils.NcParseUtil;
import com.bixww.geosuite.utils.NcUtil;
import com.bixww.xcommon.util.DateUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.*;

import static com.bixww.geosuite.utils.ArrayUtil.deepCopy;

public class Day8add24h {
    final static   Logger log = LoggerFactory.getLogger(Day8add24h.class);

    public static void contour(File[] files, NcProperties ncProperties) throws Exception {
        log.info("[nc_day_tif]  日 png 任务开始");


        List<double[][]> tranDataList = new ArrayList<>(); // 存放累计数据

        // 获取基准时间（第一个文件的时间）
        File firstFile = files[0];
        String ncFile = firstFile.getAbsolutePath();
        String fileName = new File(ncFile).getName();
        String[] parts = fileName.split("_");
        String startTimeStr = parts[0];
        Date baseDate = DateUtils.parse(startTimeStr, "yyyyMMddHH");

        // 设置当天8点基准
        Calendar today8AM = Calendar.getInstance();
        today8AM.set(Calendar.HOUR_OF_DAY, 8);
        today8AM.set(Calendar.MINUTE, 0);
        today8AM.set(Calendar.SECOND, 0);
        today8AM.set(Calendar.MILLISECOND, 0);
        long today8AMTime = today8AM.getTimeInMillis();

        // 获取当前系统时间
        long currentTime = System.currentTimeMillis();

        // 创建一个日历实例用于时间计算
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(baseDate);

        // 用于跟踪是否达到24小时限制
        boolean reached24Hours = false;

        // 遍历所有文件
        for (int i = 0; i < files.length && !reached24Hours; i++) {
            File file = files[i];

            if (!file.exists()) {
                continue;
            }

            NcParseUtil ncParseUtil = new NcParseUtil(file.getAbsolutePath());
            List<double[][]> list = ncParseUtil.getHourlyData(AppConstants.NC_DATA_TYPE_PNG);

            // 处理每个文件中的每个小时数据
            for (double[][] current : list) {
                // 计算当前数据的时间
                calendar.add(Calendar.HOUR_OF_DAY, 1);
                Date dataTime = calendar.getTime();
                long dataTimeMillis = dataTime.getTime();

                // 如果数据时间早于等于今天8点，跳过
                if (dataTimeMillis <= today8AMTime) {
                    continue;
                }
                tranDataList.add(current);

            }
        }

        // 按24小时为一组进行数据累加处理
        int totalGroups = (int) Math.ceil(tranDataList.size() / 24.0);
        List<List<double[][]>> groupedData = new ArrayList<>(totalGroups);

        // 初始化所有组
        for (int i = 0; i < totalGroups; i++) {
            groupedData.add(new ArrayList<>());
        }

        // 将数据分配到各个组
        for (int i = 0; i < tranDataList.size(); i++) {
            int groupIndex = i / 24;
            groupedData.get(groupIndex).add(tranDataList.get(i));
        }

//        计算每天的数据
        everyDay(groupedData,ncProperties,today8AMTime);


            log.info("[nc_day_tif]  日 png 任务结束");
        }



    private static void everyDay(List<List<double[][]>> groupedData,NcProperties ncProperties, long dateTime8) throws Exception {

        List<double[][]> sumDayList = new ArrayList<>();
        // 处理每个组的数据
        for (int groupIndex = 0; groupIndex < groupedData.size(); groupIndex++) {
            List<double[][]> currentGroup = groupedData.get(groupIndex);

            // 如果是空组，跳过处理
            if (currentGroup.isEmpty()) {
                continue;
            }

            // 初始化累加数据
            double[][] accumulatedData = ArrayUtil.deepCopy(currentGroup.get(0));

            // 对组内数据进行累加
            for (int dataIndex = 1; dataIndex < currentGroup.size(); dataIndex++) {
                double[][] currentData = currentGroup.get(dataIndex);

                // 仅累加降雨数据（索引为2的数组）
                for (int k = 0; k < currentData[2].length; k++) {
                    accumulatedData[2][k] += currentData[2][k];
                }
            }

            // 创建包含累加数据的列表
            List<double[][]> dayDataList = new ArrayList<>();
            double[][] arrayList = FormatContourData.convert(accumulatedData[0], accumulatedData[1], accumulatedData[2]);
            dayDataList.add(arrayList);
            //日累计计算用
            if (sumDayList.isEmpty()){
                sumDayList.add(ArrayUtil.deepCopy(arrayList));
            }else {
                for (int sumIndex = 0; sumIndex < arrayList.length; sumIndex++) {
                    double[]item = arrayList[sumIndex];
                    sumDayList.get(0)[sumIndex][2]+= item[2];

                }
            }

            NcUtil ncUtil = new NcUtil();
            // 1. 将时间戳转换为 Date 对象
            Date date = new Date(dateTime8);

            // 2. 使用 Calendar 增加天数
            Calendar calendar = Calendar.getInstance();
            calendar.setTime(date);
            calendar.add(Calendar.DAY_OF_MONTH, groupIndex+1);
            // 2. 增加天数
            SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
            sdf.setTimeZone(TimeZone.getTimeZone("UTC"));
            // 4. 生成文件名
            String fileName = sdf.format(calendar.getTime());

            ncUtil.getContourPng(dayDataList, ncProperties.getPngDir(), ncProperties.getClipShp(), fileName);

//            日累计
            ncUtil.getContourPng(sumDayList, ncProperties.getSumDayPng(), ncProperties.getClipShp(), fileName);
        }


    }

    private static void sumDay(List<List<double[][]>> groupedData,NcProperties ncProperties, long dateTime8) throws Exception {

    }

}
