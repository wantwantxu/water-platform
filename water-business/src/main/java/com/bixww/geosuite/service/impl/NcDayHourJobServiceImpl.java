package com.bixww.geosuite.service.impl;

import com.bixww.geosuite.config.NcProperties;
import com.bixww.geosuite.constant.AppConstants;
import com.bixww.geosuite.service.NcDaysHourJobService;
import com.bixww.geosuite.service.SsForecastGridsetService;
import com.bixww.geosuite.utils.*;
import com.bixww.geosuite.utils.nc.Day8add24h;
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
import java.util.concurrent.ExecutorService;
import java.util.concurrent.atomic.AtomicBoolean;

@Service
@ConditionalOnExpression("${platform.jobs.enabled:false} && ${platform.jobs.nc.enabled:false} && ${platform.nc.enabled:false}")
public class NcDayHourJobServiceImpl implements NcDaysHourJobService {

    final Logger log = LoggerFactory.getLogger(NcDayHourJobServiceImpl.class);
    @Autowired
    private SsForecastGridsetService ssForecastGridsetService;
    // 标识任务是否正在执行
    private static final AtomicBoolean IS_RUNNING = new AtomicBoolean(false);

    @Autowired
    @Qualifier("ncDaysSerialExecutor")
    private ExecutorService serialExecutor;
    
    @Autowired
    private NcProperties ncProperties;


    @Override
    public void startAsync(String ncAbs) {
        // 尝试获取锁
        if (!IS_RUNNING.compareAndSet(false, true)) {
            log.warn("[nc_day_tif_png] 上一个任务仍在执行，本次任务跳过");
            return ;
        }

        serialExecutor.submit(() -> {
            try {
                log.info("[nc_day_tif_png] 定时任务 调用start");
                this.start(ncAbs);
                log.info("[nc_day_tif_png] 定时任务 执行完成");
            } catch (Exception e) {
                log.error("[nc_day_tif_png] 定时任务 执行异常", e);
            } finally {
                IS_RUNNING.set(false); // 释放锁
                log.info("[nc_day_tif_png] 定时任务 释放锁");
            }
        });
    }
    
    private Boolean start(String ncAbs) throws Exception {
        log.info("[nc_day_tif_png] 任务开始");
        File[] files= this.getNcFile(ncAbs);
        if (files == null){
            log.info("[nc_day_tif_png] 没有找到nc文件");
            return false;
        }
        saveToDatabase(files);
        removedOldFiles();
        // 统计日过程累计
        dayHouTiff(files);
        // sumDaysPng(files);//日累计等值面
        Day8add24h.contour(files ,ncProperties);// 日等值面 起始数据每日8点 提取小时数据 计算日等值面和日累计等值面
        hourContour(files);//小时等值面
        sumHourContour(files);//小时累计等值面
        log.info("[nc_day_tif_png] 任务结束");
        return true;
    }

    private void removedOldFiles() {
        // 删除3天前的数据
        FileUtil.removeOldFiles(ncProperties.getPngDir(), 24*3); //删除之前的文件
        log.info("[nc_day_tif_png] 删除  " + ncProperties.getPngDir()+" 目录下3天前的数据");
        // 删除3天前的数据
        FileUtil.removeOldFiles(ncProperties.getTiffDir(), 24*3);
        log.info("[nc_day_tif_png] 删除  " + ncProperties.getTiffDir()+" 目录下3天前的数据");
        FileUtil.removeOldFiles(ncProperties.getHourPng(), 24*3);
        log.info("[nc_day_tif_png] 删除  " + ncProperties.getHourPng()+" 目录下3天前的数据");
        FileUtil.removeOldFiles(ncProperties.getSumHourPng(), 24*3);
        log.info("[nc_day_tif_png] 删除  " + ncProperties.getSumHourPng()+" 目录下3天前的数据");
    }

    // 获取nc文件排序后返回
    private File[] getNcFile(String ncAbs) {
        String rootDir = ncProperties.getHourNcAbsByYmd();
        log.info("开始扫描目录 " + rootDir);
        File dir = new File(rootDir);
        if(StringUtils.isNotBlank(ncAbs)){
            dir = new File(ncAbs);
        }
        if (dir.exists() && dir.isDirectory()) {
            File[] files = dir.listFiles((d, name) -> name.endsWith(".nc"));
            if (files != null && files.length == 10) {
                // 在获取 files 后立即排序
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


    private void hourContour(File[] files) throws Exception {
        //取前3天的数据
        for (int i = 0; i < 2 && i < files.length; i++) {
            File file = files[i];
            if (file.exists()) {
                NcParseUtil ncParseUtil = new NcParseUtil(file.getAbsolutePath());
                List<double[][]> list = ncParseUtil.getHourlyData(AppConstants.NC_DATA_TYPE_PNG);
                //取到每小时的数据
                for(int j = 0; j < list.size(); j++){
                    double[][] singleElement = list.get(j);
                    List<double[][]> hourList = new ArrayList<>();
                    hourList.add(singleElement);
                    //计算每小时的 数据  j是小时数据索引+1
                    hourConvertContour(hourList,file,j+1);
                }
            }
        }
    }

    private void sumHourContour(File[] files) throws Exception{
        log.info("[nc_day_tif_png] 日过程累计等值面 任务开始");
        List<double[][]> tranDataList = new ArrayList<>(); //存放累计数据
        int hourCount=0; //计数器只计算今天8点到明天8点小时数
        File firstFile = files[0];
        String ncFile = firstFile.getAbsolutePath();

        String fileName = new File(ncFile).getName(); // 使用 File 工具获取文件名（跨平台兼容）
        String[] parts = fileName.split("_"); // 拆分文件名
        String startTimeStr = parts[0];// 获取第一个时间戳部分（2025072420）
        // 只计算了今天明天的数据  时间是顺序排列的 所以直接用它hourCount 控制累加
        int cont =1; //限制生成了多少个 png
        for (int i = 0; i < 3 && i < files.length; i++) {
            File file = files[i];
            if (file.exists()) {
                NcParseUtil ncParseUtil = new NcParseUtil(file.getAbsolutePath());
                List<double[][]> list = ncParseUtil.getHourlyData(AppConstants.NC_DATA_TYPE_PNG);
                //  取到每小时的数据
                for(int j = 0; j < list.size(); j++){
                    hourCount++;
                    Date date = DateUtils.parse(startTimeStr, "yyyyMMddHH");
                    Calendar calendar = Calendar.getInstance();
                    calendar.setTime(date);
                    calendar.add(Calendar.HOUR_OF_DAY, hourCount); // i 是需要增加的小时数，例如 1
                    Date tepDate = calendar.getTime();
                    String startTimeStr1 = DateUtils.format(tepDate, "yyyyMMddHH");
                    // 如果小于今天9点不参与计算
                    Calendar today9AM = Calendar.getInstance();
                    today9AM.set(Calendar.HOUR_OF_DAY, 9);
                    today9AM.set(Calendar.MINUTE, 0);
                    today9AM.set(Calendar.SECOND, 0);
                    today9AM.set(Calendar.MILLISECOND, 0);
                    if(calendar.getTimeInMillis() < today9AM.getTimeInMillis()){
                        continue;
                    }
                    // 只计算当天到未来48小时
                    if(cont>40){
                        return;
                    }
                    fileName =DateUtils.format(calendar.getTime(), "yyyyMMddHH");
                    double[][] current = list.get(j);
                    if(tranDataList.isEmpty()){
                        tranDataList.add(current);
                    }else {
                        // 大于1累加雨量数据
                        for(int k=0; k<current[2].length; k++) {
                            double rian = tranDataList.get(0)[2][k];
                            double currentRian = current[2][k];
                            tranDataList.get(0)[2][k]= rian + currentRian;
                        }
                    }
                    // sumHourConvertContour(tranDataList,fileName);
                    double[][] sumHourData = tranDataList.get(0);
                    double[][] arrayList = FormatContourData.convert(sumHourData[0], sumHourData[1], sumHourData[2]);
                    List<double[][]> hourDataList = new ArrayList<>();
                    hourDataList.add(arrayList);
                    NcUtil ncUtil = new NcUtil();
                    ncUtil.getContourPng(hourDataList, ncProperties.getSumHourPng(), ncProperties.getClipShp(), fileName);
                    cont++;
                }

            }
        }
    }


//  取文件第一个时间部分+1小时 源时间2025072421     +1小时后 2025072421 是2025年7月24日20点 - 2025年7月4日21点的降雨数据
    public void hourConvertContour(List<double[][]> tranDataList, File file, int i) throws Exception {
        String ncFile = file.getAbsolutePath();

        String fileName = new File(ncFile).getName(); // 使用 File 工具获取文件名（跨平台兼容）
        String[] parts = fileName.split("_"); // 拆分文件名
        String startTimeStr = parts[0];// 获取第一个时间戳部分（2025072420）
        Date date = DateUtils.parse(startTimeStr, "yyyyMMddHH");

        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        calendar.add(Calendar.HOUR_OF_DAY, i); // i 是需要增加的小时数，例如 1
        //        如果小于当前时间不计算
        if(calendar.getTimeInMillis() < System.currentTimeMillis()){
            return;
        }
        fileName =DateUtils.format(calendar.getTime(), "yyyyMMddHH");

        double[][] hourData = tranDataList.get(0);
        double[][] arrayList = FormatContourData.convert(hourData[0], hourData[1], hourData[2]);
        List<double[][]> hourDataList = new ArrayList<>();
        hourDataList.add(arrayList);

        NcUtil ncUtil = new NcUtil();
        ncUtil.getContourPng(hourDataList, ncProperties.getHourPng(), ncProperties.getClipShp(), fileName);
    }

    public void sumHourConvertContour(List<double[][]> tranDataList, String fileName) throws Exception {
        double[][] sumHourData = tranDataList.get(0);
        double[][] arrayList = FormatContourData.convert(sumHourData[0], sumHourData[1], sumHourData[2]);
        List<double[][]> hourDataList = new ArrayList<>();
        hourDataList.add(arrayList);
        NcUtil ncUtil = new NcUtil();
        ncUtil.getContourPng(hourDataList, ncProperties.getSumHourPng(), ncProperties.getClipShp(), fileName);
    }



    public Boolean dayConvertContour(File file) {
        try {
            NcUtil ncUtil = new NcUtil();
            ncUtil.start(file.getAbsolutePath(), ncProperties.getPngDir(), ncProperties.getClipShp());
            log.debug("[nc_day_png]convert finish");

            return true;
        } catch (Exception e) {
            e.printStackTrace();
            log.error("[nc_day_png]convert error！" + e.getMessage());
        }
        return false;
    }

    private void dayHouTiff(File[] files){
        log.info("[nc_day_tif] 开始转换 日 tiff");
        for (File file : files) {
            log.debug("[nc_day_tif]file = " + file.getAbsolutePath());
            if (file.exists()) {
                log.debug("[nc_day_tif]start convert" + file.getAbsolutePath());
                 convertTiff(file);
            }
        }
        log.info("[nc_day_tif] 开始转换 日 tiff");
    }

    public Boolean convertTiff(File file) {
        try {
            NcParseUtil ncParseUtil = new NcParseUtil(file.getAbsolutePath());
            List<double[][]> list = ncParseUtil.getHourlyData(AppConstants.NC_DATA_TYPE_TIFF);
            log.debug("[nc_day_tif]nc data list size = " + list.size());
            if (null != list) {
                log.debug("[nc_day_tif]tiff dir = " + ncProperties.getTiffDir());
                int index = 0;
                for (double[][] hourlyData : list) {
                    String forecastTime = ncParseUtil.getForecastTimeFromPath(file.getAbsolutePath());
                    log.debug("[nc_day_tif]forecastTime = " + forecastTime);
                    Date newDate = DateUtils.addDate(DateUtils.parseDate(forecastTime), Calendar.HOUR_OF_DAY, index);
                    log.debug("[nc_day_tif]newDate = " + DateUtils.formatDateTime(newDate));
                    String fileName = DateUtils.format(newDate, "yyyyMMddHHmmss");
                    log.debug("[nc_day_tif]fileName = " + ncProperties.getTiffDir());
                    log.debug("[nc_day_tif]output = " + ncProperties.getTiffDir() + fileName + ".tiff");
                    TiffConvertUtil.convertTiff(hourlyData[0], hourlyData[1], hourlyData[2], ncProperties.getTiffDir() + fileName + ".tiff");
                    log.debug("[nc_day_tif]convert tiff finish");
                    index++;
                }
                // 记录已处理的文件
                log.debug("[nc_day_tif]start write processedFile");
                FileUtil.writeProcessedFile(file.getAbsolutePath(), ncProperties.getTiffProcessedFile(),300);
            }
            return true;
        }catch (Exception ex) {
            log.error("[nc_day_tif]convertTiff error！" + ex.getMessage());
            ex.printStackTrace();
        }
        return false;
    }

    private void saveToDatabase(File[] files) {
        for (File file : files) {
            log.debug("[nc_day_tif]file = " + file.getAbsolutePath());
            if (file.exists()) {
                log.debug("[nc_day_tif]start convert" + file.getAbsolutePath());
                save(file.getAbsolutePath());
            }
        }
    }

    public void save(String filePath) {
        log.info("[nc_day_tif]  日 保存到数据库开始");
        ssForecastGridsetService.saveAll(filePath);
        log.info("[nc_day_tif]  日 保存到数据库结束");
    }
}
