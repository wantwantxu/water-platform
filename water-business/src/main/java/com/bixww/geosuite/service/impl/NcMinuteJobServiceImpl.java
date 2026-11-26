package com.bixww.geosuite.service.impl;

import com.bixww.geosuite.config.NcProperties;
import com.bixww.geosuite.constant.AppConstants;
import com.bixww.geosuite.service.NcMinuteJobService;
import com.bixww.geosuite.utils.*;
import com.bixww.xcommon.util.CollectionUtils;
import com.bixww.xcommon.util.DateUtils;
import com.bixww.xcommon.util.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.stereotype.Service;

import java.io.File;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.atomic.AtomicBoolean;

@Service
@ConditionalOnExpression("${platform.jobs.enabled:false} && ${platform.jobs.nc.enabled:false} && ${platform.nc.enabled:false}")
public class NcMinuteJobServiceImpl implements NcMinuteJobService {

    final Logger log = LoggerFactory.getLogger(NcMinuteJobServiceImpl.class);
    // 标识任务是否正在执行
    private static final AtomicBoolean IS_RUNNING = new AtomicBoolean(false);

    @Autowired
    @Qualifier("ncMinuteSerialExecutor")
    private ExecutorService serialExecutor;

    @Autowired
    private NcProperties ncProperties;


    @Override
    public void startAsync(String ncAbs) {
        // 尝试获取锁
        if (!IS_RUNNING.compareAndSet(false, true)) {
            log.warn("[nc_minute_tif_png] 上一个任务仍在执行，本次任务跳过");
            return ;
        }

        serialExecutor.submit(() -> {
            try {
                log.info("[nc_minute_tif_png] 定时任务 调用start");
//                Thread.sleep(120000); 测试异步 串口运行 用
                this.start(ncAbs);
                log.info("[[nc_minute_tif_png] 定时任务 执行完成");
            } catch (Exception e) {
                log.error("[nc_minute_tif_png] 定时任务 执行异常", e);
            } finally {
                IS_RUNNING.set(false); // 释放锁
                log.info("[nc_minute_tif_png] 定时任务 释放锁");
            }
        });
    }

    private Boolean start(String ncAbs) {
        try {
            removedOldFiles();
//              ✅ 读取nc分钟数据
           File[] files = getNcFile(ncAbs);
           if(files==null){
               return false;
           }
//            ✅ 转换分钟数据为tiff png
           convert( files);
            return true;
        }catch (Exception ex){
            log.error("[[nc_minute_tif_png]]convertTiff error！" + ex.getMessage());
        } finally {
            IS_RUNNING.set(false); // 任务完成后释放锁
        }

        return true;
    }

    private void removedOldFiles() {
        // ❌   删除MinuteTif目录下4小时前的数据
        FileUtil.removeOldFiles(ncProperties.getMinuteTif(), 4);
        log.info("[nc_minute_tif_png] 删除  " + ncProperties.getMinuteTif()+" 目录下4小时前的数据");
        // ❌   删除MinutePng目录下4小时前的数据
        FileUtil.removeOldFiles(ncProperties.getMinutePng(), 4);
        log.info("[nc_minute_tif_png] 删除  " + ncProperties.getMinutePng()+" 目录下4小时前的数据");
    }

    public File[]  getNcFile(String  ncAbs  ) {
        log.debug("[[nc_minute_tif_png]]nc dir = " + ncProperties.getMinuteDir());
   
        String ncDirStr = ncProperties.getMinuteNcAbs(60*8);
            File ncDir = new File(ncDirStr);
            if(StringUtils.isNotBlank(ncAbs)) {
                ncDir = new File(ncAbs);
            }

            if (ncDir.exists()) {
                File[] files = ncDir.listFiles((d, name) -> name.endsWith(".nc"));
                log.debug("[nc_minute_tif_png] nc files 总数  = " + files.length);
                if (files != null) {
                    Arrays.sort(files, Comparator.comparing(file -> {
                        String fileName = file.getName();
                        // 提取时间戳部分（如 data_2023101012.nc -> 2023101012）
                        String timestamp = fileName.split("_")[1].replace(".nc", "");
                        return timestamp;
                    }));

                    return files;
                }
            }
            return null;
    }

    private boolean convert(File[] files) {
        Arrays.sort(files, Comparator.comparing(file -> {
            String fileName = file.getName();
            String[] parts = fileName.split("_");
            // 取倒数第三个下划线部分作为时间戳（索引5）
            String timestamp = parts[6].replace(".nc", "");
            return timestamp;
        }));

            for(int i=files.length-1; i<files.length; i++){
                File file = files[i];
                log.debug("[minute_tiff]file = " + file.getAbsolutePath());
                if (file.exists() ) {
                    convertTiff(file);
                    convertPng(file);

                }
            }
            return true;
    }


    private boolean convertPng(File file) {
        try {
            NcMinuteParseUtil ncMinuteParseUtil = new NcMinuteParseUtil(file.getAbsolutePath());
            List<double[][]> list = ncMinuteParseUtil.getMinuteData(AppConstants.NC_DATA_TYPE_PNG);

           if (null != list) {
                log.debug("[nc_minute_tif_png] png dir = " + ncProperties.getPngDir());
                int index = 0;

                for (double[][] minuteData : list) {
                    int finalIndex = index;

                        try {
                            String forecastTime = ncMinuteParseUtil.getMinuteForecastTimeFromPath(file.getAbsolutePath());
                            Date baseTime = DateUtils.parseDateTime(forecastTime);
                            int minuteIndex = ncMinuteParseUtil.timeArray.getInt(finalIndex);
                            Date newDate = DateUtils.addDate(baseTime, Calendar.MINUTE, minuteIndex);
                            String fileName = DateUtils.format(newDate, "yyyyMMddHHmmss");
                            log.debug("[nc_minute_tif_png] png output = " + ncProperties.getMinutePng() + fileName + ".png");
                            NcUtil ncUtil = new NcUtil();

                            double[][] arrayList = getMinuteData(minuteData[0], minuteData[1], minuteData[2]);
                            List<double[][]> minuteDataList = new ArrayList<>();
                            minuteDataList.add(arrayList);

                            File exitOutputPath = new File(ncProperties.getMinutePng() + File.separator + fileName+".png");
                            // ✅ 新增文件存在检查  存在跳过 避免一直计算
                            if (exitOutputPath.exists()){
                                index++;
                                continue;
                            }
                            ncUtil.getContourPng(minuteDataList, ncProperties.getMinutePng(), ncProperties.getClipShp(), fileName);

                            log.debug("[nc_minute_tif_png] png convert  finish");
                        } catch (Exception e) {
                            log.error("[nc_minute_tif_png] Png convert  error: " + e.getMessage());
                        }
                    index++;
                }
//                // 记录已处理的文件
//                log.debug("[tiff]start write processedFile");
//                FileUtil.writeProcessedFile(file.getAbsolutePath(), ncProperties.getMinutePngProcessedFile(), 300);
            }
            return true;
        } catch (Exception ex) {
            log.error("[nc_minute_tif_png] png convert  error！" + ex.getMessage());
            ex.printStackTrace();
        }
        return false;
    }

    private double[][] getMinuteData(double[] lons, double[] lats, double[] rain) throws Exception {
        // 检查数据长度是否匹配
        if (rain.length != lats.length * lons.length) {
            throw new IllegalArgumentException("rain 数组长度必须等于 latLen * lonLen");
        }

        // 创建列表存储每个网格点的 [lon, lat, rain]
        List<double[]> dataList = new ArrayList<>();

        // 收集数据：遍历纬度和经度，组合为每个网格点的三元组
        for (int i = 0; i < lats.length; i++) {
            int latIndex = lats.length - 1 - i; // 反转纬度索引
            double lat = lats[latIndex];
            for (int j = 0; j < lons.length; j++) {
                int index = i * lons.length + j; // 注意：i 仍用于 rain 索引
                double lon = lons[j];
                double rainfall = rain[index];
                dataList.add(new double[]{lon, lat, rainfall});
            }
        }

        // 转换为 double[][]
        return dataList.toArray(new double[0][]);
    }



    /**
     * 1. 得到6分钟的nc预报数据
     * 2. 每个6分钟的nc预报数据转换成tiff
     * 3. 前端需要未来3小时每6分钟的降雨量预报数据
     * @return
     */
    private boolean convertTiff(File file) {
        try {
            NcMinuteParseUtil ncMinuteParseUtil = new NcMinuteParseUtil(file.getAbsolutePath());
            List<double[][]> list = ncMinuteParseUtil.getMinuteData(AppConstants.NC_DATA_TYPE_TIFF);

            if (null != list) {
                log.debug("[nc_minute_tif_png] tiff dir = " + ncProperties.getMinuteTif());
                int index = 0;

                for (double[][] minuteData : list) {
                        try {
                            String forecastTime = ncMinuteParseUtil.getMinuteForecastTimeFromPath(file.getAbsolutePath());
                            Date baseTime = DateUtils.parseDateTime(forecastTime);
                            int minuteIndex = ncMinuteParseUtil.timeArray.getInt(index); // 这里使用正确的索引
                            Date newDate = DateUtils.addDate(baseTime, Calendar.MINUTE, minuteIndex);
                            String fileName = DateUtils.format(newDate, "yyyyMMddHHmmss");
                            File exitOutputPath = new File(ncProperties.getMinuteTif() + File.separator + fileName+".tiff");
                            // ✅ 新增文件存在检查  存在跳过 避免一直计算
                            if (exitOutputPath.exists()){
                                index++;
                                continue;
                            }
                            log.debug("[nc_minute_tif_png] tiff output = " + ncProperties.getMinuteTif() + fileName + ".tiff");
                            
                            double[][] arrayList = getMinuteData(minuteData[0], minuteData[1], minuteData[2]);

//                            分钟数据生成tif有点大 降低采样数据

                            int scaleFactor = 2; // 降采样比例（如 2 表示分辨率减半）

// 对经纬度数组降采样
                            double[] sampledLons = downsampleArray(minuteData[0], scaleFactor);
                            double[] sampledLats = downsampleArray(minuteData[1], scaleFactor);

// 对降雨量数据进行降采样（取局部区域平均值）
                            int xSize = sampledLons.length;
                            int ySize = sampledLats.length;
                            double[] sampledRain = new double[xSize * ySize];

                            for (int y = 0; y < ySize; y++) {
                                for (int x = 0; x < xSize; x++) {
                                    int srcX = x * scaleFactor;
                                    int srcY = y * scaleFactor;
                                    double sum = 0;
                                    int count = 0;
                                    for (int dy = 0; dy < scaleFactor && (srcY + dy) < minuteData[1].length; dy++) {
                                        for (int dx = 0; dx < scaleFactor && (srcX + dx) < minuteData[0].length; dx++) {
                                            sum += minuteData[2][(srcY + dy) * minuteData[0].length + (srcX + dx)];
                                            count++;
                                        }
                                    }
                                    sampledRain[y * xSize + x] = count > 0 ? sum / count : 0;
                                }
                            }

//                            TiffConvertUtil.convertTiff(minuteData[0], minuteData[1], minuteData[2], ncProperties.getMinuteTif() + fileName + ".tiff");
//
//
                            TiffConvertUtil.convertTiff(sampledLons, sampledLats, sampledRain, ncProperties.getMinuteTif() + fileName + ".tiff");
                            log.debug("[nc_minute_tif_png]convert tiff finish");
                        } catch (Exception e) {
                            log.error("[nc_minute_tif_png] Tiff  convert error: " + e.getMessage());
                        }
                        index++;
                }
//                // 记录已处理的文件
//                log.debug("[minute_tiff]start write processedFile");
//                FileUtil.writeProcessedFile(file.getAbsolutePath(), ncProperties.getMinuteTiffProcessedFile(), 300);
            }
            return true;
        } catch (Exception ex) {
            log.error("[nc_minute_tif_png] Tiffconvert error！" + ex.getMessage());
            ex.printStackTrace();
        }
        return false;
    }

    private double[] downsampleArray(double[] data, int factor) {
        int newSize = (int) Math.ceil((double) data.length / factor);
        double[] result = new double[newSize];
        for (int i = 0, j = 0; i < data.length; i += factor, j++) {
            result[j] = data[i]; // 取第一个点作为代表值（可替换为均值）
        }
        return result;
    }
}
