package com.bixww.geosuite.service.impl;

import com.bixww.geosuite.constant.AppConstants;
import com.bixww.geosuite.dao.SsForecastGridsetDao;
import com.bixww.geosuite.model.SsForecastGridset;
import com.bixww.geosuite.query.SsForecastGridsetQuery;
import com.bixww.geosuite.service.SsForecastGridsetService;
import com.bixww.geosuite.utils.NcParseUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.*;

@Service
public class SsForecastGridsetServiceImpl implements SsForecastGridsetService {
    private static final Logger log = LoggerFactory.getLogger(SsForecastGridsetServiceImpl.class);
    @Autowired
    private SsForecastGridsetDao dao;

    @Override
    @Transactional
    public boolean saveAll(String filePath) {
        try {
            NcParseUtil parseUtil = new NcParseUtil(filePath);
            List<double[][]> hourlyData = parseUtil.getHourlyData(AppConstants.NC_DATA_TYPE_PNG);

            String forecastTime = parseUtil.getForecastTimeFromPath(filePath);

            removeByTime(forecastTime);
            // 准备批量插入数据
            List<SsForecastGridset> entities = new ArrayList<>();
            for (int period = 0; period < hourlyData.size(); period++) {
                double[][] hourData = hourlyData.get(period);
                double[] lons = hourData[0];  // 经度数组
                double[] lats = hourData[1];  // 纬度数组
                double[] rainfall = hourData[2];  // 降雨量数组

                // 为每个网格点创建记录
                for (int i = 0; i < lats.length; i++) {
                    for (int j = 0; j < lons.length; j++) {
                        SsForecastGridset entity = new SsForecastGridset();
                        entity.setTm(forecastTime);
                        entity.setLat(lats[i]);  // 保留2位小数
                        entity.setLon(lons[j]);
                        entity.setData(rainfall[i * lons.length + j]); // 保留1位小数
                        entity.setPeriod(period + 1);  // 时段从1开始计数
                        entities.add(entity);
                    }
                }
            }
            // 3. 分批次插入（每批1000条）
            int batchSize = 300;
            for (int i = 0; i < entities.size(); i += batchSize) {
                int end = Math.min(i + batchSize, entities.size());
                List<SsForecastGridset> batch = entities.subList(i, end);
                dao.insertBatch(batch);
            }

            return true;
        } catch (Exception e) {
            log.error("数据处理失败！" + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    private void removeByTime(String forecastTime) {
        SsForecastGridsetQuery ssForecastGridsetQuery = new SsForecastGridsetQuery();
        ssForecastGridsetQuery.setTm(forecastTime);
        try {
            dao.deleteByTime(ssForecastGridsetQuery);
        }catch (Exception e){
            e.printStackTrace();
        }

    }

    private boolean exportEntitiesToCsv(List<SsForecastGridset> entities, String outputFilePath) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(outputFilePath))) {
            // 写入 CSV 表头
            writer.write("tm,lat,lon,data,period");
            writer.newLine();

            // 写入数据行
            for (SsForecastGridset entity : entities) {
                writer.write(String.format("%s,%.2f,%.2f,%.1f,%d",
                        entity.getTm(),
                        entity.getLat(),
                        entity.getLon(),
                        entity.getData(),
                        entity.getPeriod()));
                writer.newLine();
            }
            log.info("entities 已成功导出至 CSV: {}", outputFilePath);
            return true;
        } catch (IOException e) {
            log.error("导出 entities 到 CSV 失败！", e);
            return false;
        }
    }
    private boolean exportGroupedDataToCsv(Map<String, Double> groupedData, String outputFilePath) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(outputFilePath))) {
            // 写入 CSV 表头
            writer.write("tm,lat,lon,data");
            writer.newLine();

            // 写入数据行
            for (Map.Entry<String, Double> entry : groupedData.entrySet()) {
                String key = entry.getKey();
                Double totalData = entry.getValue();
                String[] parts = key.split("_");

                writer.write(String.format("%s,%.2f,%.2f,%.1f",
                        parts[0], // tm
                        Double.parseDouble(parts[1]), // lat
                        Double.parseDouble(parts[2]), // lon
                        totalData)); // data
                writer.newLine();
            }

            log.info("分组后的数据已成功导出至 CSV: {}", outputFilePath);
            return true;
        } catch (IOException e) {
            log.error("导出分组后的数据到 CSV 失败！", e);
            return false;
        }
    }

}
