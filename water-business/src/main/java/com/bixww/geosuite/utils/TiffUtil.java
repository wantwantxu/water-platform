package com.bixww.geosuite.utils;

import com.bixww.geosuite.dto.TiffRainDto;
import com.bixww.geosuite.query.TiffQuery;
import com.bixww.xcommon.util.DateUtils;
import org.geotools.coverage.grid.GridCoverage2D;
import org.geotools.coverage.grid.io.AbstractGridFormat;
import org.geotools.coverage.grid.io.GridCoverage2DReader;
import org.geotools.coverage.grid.io.GridFormatFinder;
import org.geotools.geometry.jts.JTS;
import org.geotools.referencing.CRS;
import org.locationtech.jts.geom.Coordinate;
import org.geotools.api.parameter.GeneralParameterValue;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.util.*;


public class TiffUtil {
    // 添加私有构造函数
    private TiffUtil() {
        throw new IllegalStateException("Utility class");
    }
    // 初始化日志记录器
    private static final Logger logger = LoggerFactory.getLogger(TiffUtil.class);

    public static List<TiffRainDto> listXyRain(String tiffDir, TiffQuery query) {

        logger.info("[query]查询: {}, 查询参数: {}", tiffDir, query.toString());

        File dir = new File(tiffDir);
        File[] allFiles = dir.listFiles();
        if (allFiles == null) {
            logger.warn("[query]查询: 目录不存在或为空: {}", tiffDir);
            return Collections.emptyList();
        }
        logger.info("[query]查询: 扫描到 {} 个文件", allFiles.length);

        // 解析时间范围
        Date startDate = DateUtils.parse(query.getTm());
        Date endDate = DateUtils.addDate(startDate, Calendar.HOUR_OF_DAY, query.getHour());
        logger.debug("[query]查询: 时间范围: {} 至 {}",
                DateUtils.format(startDate, "yyyy-MM-dd HH:mm:ss"),
                DateUtils.format(endDate, "yyyy-MM-dd HH:mm:ss")
        );

        List<TiffRainDto> tiffRainList = new ArrayList<>();
        Float x = query.getX();
        Float y = query.getY();
        logger.debug("[query]查询: 坐标位置: x={}, y={}", x, y);

        int validFileCount = 0;
        for (File file : allFiles) {
            String fileName = file.getName();
            if (!file.isFile() || !fileName.toLowerCase().endsWith(".tiff")) {
                logger.debug("[query]查询: 跳过非TIFF文件: {}", fileName);
                continue;
            }

            // 提取文件名中的时间
            String timeStr = fileName.substring(0, fileName.lastIndexOf('.'));
            logger.debug("[query] 文件时间 : {}", timeStr);
            Date fileDate = DateUtils.parse(timeStr, "yyyyMMddHHmmss");
            if (fileDate.compareTo(startDate) >= 0 && fileDate.compareTo(endDate) < 0) {
                logger.debug("处理文件: {}, 文件时间: {}", fileName,
                        DateUtils.format(fileDate, "yyyy-MM-dd HH:mm:ss"));




                double mean = TiffUtil.evalPixel(file.getAbsolutePath(), x.doubleValue(), y.doubleValue());
                logger.debug("[query]计算降雨量: {}", mean);

                TiffRainDto dto = new TiffRainDto();
                logger.debug("[query]1: {}", dto);
                dto.setDate(timeStr);
                logger.debug("[query]2: {}", timeStr);
                dto.setRain(mean);
                logger.debug("[query]3: {}", mean);
                tiffRainList.add(dto);
                logger.debug("[query]4: {}", dto);
                validFileCount++;
                logger.debug("[query]5: {}", validFileCount);
            } else {
                logger.debug("跳过时间范围外的文件: {}", fileName);
            }
        }
        logger.debug("[query]6: {}", validFileCount);
       logger.debug("[query]找到 {} 个有效TIFF文件", validFileCount);
        logger.info("[query]7: {}", tiffRainList);
        if (!tiffRainList.isEmpty()) {
            tiffRainList.sort(Comparator.comparing(TiffRainDto::getDate));
            logger.debug("[query] 结果已按时间排序");
        } else {
            logger.debug("[query] 未找到符合条件的TIFF文件");
        }
        logger.debug("[query] 7: {}", validFileCount);
        return tiffRainList;
    }

    public static Double evalPixel(String tif, double x, double y) {

        try {
            logger.debug( "tif文件读取参数-路径 {}", tif);
            logger.debug( "tif文件读取参数-经度 {}", x);
            logger.debug( "tif文件读取参数-纬度 {}", y);
            File tifFile = new File(tif);

            AbstractGridFormat format = GridFormatFinder.findFormat(tifFile);

            GridCoverage2DReader reader = format.getReader(tifFile);
            GridCoverage2D coverage = reader.read((GeneralParameterValue[])null);
            double[] value = coverage.evaluate(JTS.toDirectPosition(new Coordinate(x, y), CRS.decode("EPSG:4326")), (double[])null);
            logger.debug("tif文件读取值--value {}", value);
            return null != value && value.length > 0 ? value[0] : null;
        } catch (Exception var8) {
             logger.error("解析TIFF文件出错: {}", var8.getMessage());
            var8.printStackTrace();
//            如果读取失败 直接返回0
            return 0.0;
        }
    }
}
