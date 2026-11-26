package com.bixww.geosuite.controller;

import com.bixww.geosuite.service.ContourService;
import com.bixww.geosuite.utils.KrigingUtil;
import com.bixww.geosuite.config.NcProperties;
import com.bixww.geosuite.dto.ContourFileDto;
import com.bixww.geosuite.dto.TiffRainDto;
import com.bixww.geosuite.query.TiffQuery;
import com.bixww.geosuite.utils.NcUtil;
import com.bixww.geosuite.utils.TiffUtil;
import com.bixww.sl.query.StationTypeRainfallQuery;
import com.bixww.stats.dto.StationRainDto;
import com.bixww.stats.service.RainfallStatsService;
import com.bixww.xcommon.util.DateUtils;
import com.bixww.xcommon.util.StringUtils;
import com.bixww.xcommon.vo.CommonResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

@Controller
@Api(tags = "contour", description = "等值面")
@RequestMapping(value = "/contour")
public class ContourController {
    private static final Logger logger = LoggerFactory.getLogger(ContourController.class);
    @Autowired
    private NcProperties ncProperties;
    @Autowired
    private ContourService contourService;
    @Autowired
    private RainfallStatsService rainfallStatsService;



    @ApiOperation("得到等值面")
    @RequestMapping(value = "/idw")
    @ResponseBody
    public CommonResult<String> idw(StationTypeRainfallQuery query) {
        return CommonResult.success(contourService.getGeoJson(query));
    }

    @ApiOperation("得到等值面")
    @RequestMapping(value = "/kriging")
    @ResponseBody
    public CommonResult<String> kriging(StationTypeRainfallQuery query) throws IOException {
        List<StationRainDto> list = rainfallStatsService.listCumulativeRainByStation(query);
        KrigingUtil krigingUtil = new KrigingUtil();
        double[] trainData = new double[list.size()];
        double[] xData = new double[list.size()];
        double[] yData = new double[list.size()];
        int i = 0;
        for (StationRainDto stationRainDto : list) {
            Double rain = stationRainDto.getRain();
            Double x = stationRainDto.getLgtd();
            Double y = stationRainDto.getLttd();
            if (rain == null) {
                rain = 0.0;
            }
            xData[i] = x;
            yData[i] = y;
            trainData[i] = rain;
            i++;
        }
        String geojson = krigingUtil.kriging(xData, yData, trainData);
        return CommonResult.success(geojson);
    }

    @RequestMapping(value = "/test")
    @ResponseBody
    public void test() throws IOException {
        //ssForecastGridsetService.saveAll("E:\\nc\\2025\\0507\\08\\2025050620_2025050720_pre.nc");

        //File ncDir = new File(ncAbsDir);
        //if (ncDir.exists()) {
            try {
//                ncJobService.convertContour(new File("E:\\nc\\2025\\0507\\08\\2025050620_2025050720_pre.nc"));
//                tiffJobService.convertTiff(new File("E:\\nc\\2025\\0507\\08\\2025050620_2025050720_pre.nc"));
            } catch (Exception e) {
                e.printStackTrace();
            }
       // }
    }

    @RequestMapping(value = "/genPng")
    @ResponseBody
    public void genPng() throws IOException {
        NcUtil ncUtil = new NcUtil();
        try {
            ncUtil.start("./sample-data/demo.nc", "./sample-data/out/", "./sample-data/shp/boundary.shp");
            //ncUtil.start("/data/nc/demo.nc","/data/nc/out/","/data/nc/boundary.shp");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @PostMapping(value = "/listFeatureXyRain")
    @ResponseBody
    public CommonResult<List<TiffRainDto>> listFeatureXyRain(@RequestBody TiffQuery query) {
        try {
            String tm = query.getTm();
            if (StringUtils.isBlank(tm)) {
                query.setTm(DateUtils.now());
            }
            logger.info("开始根据经纬度计算雨量, 查询参数: {}", query);
            List<TiffRainDto> list = TiffUtil.listXyRain(ncProperties.getTiffDir(), query);
            return CommonResult.success(list);
        }catch (Exception e){
            return CommonResult.failed();
        }
    }

    @PostMapping(value = "/listFeatureXyRainMinute")
    @ResponseBody
    public CommonResult<List<TiffRainDto>> listFeatureXyRainMinute(@RequestBody TiffQuery query) {
        try {
        String tm = query.getTm();
        if(StringUtils.isBlank(tm)){
            query.setTm(DateUtils.now());
        }
//        分钟级只能查现在到未来3小时
        query.setHour(3);

            logger.info("开始根据经纬度计算雨量, 查询参数: {}", query);
            List<TiffRainDto> list = TiffUtil.listXyRain(ncProperties.getMinuteTif(), query);
            return CommonResult.success(list);
        }catch (Exception e){
            return CommonResult.failed();
        }


    }



    @RequestMapping(value = "/get")
    @ResponseBody
    public byte[] get(@RequestParam(name = "hour") Integer hour) throws IOException {
        try {
        Date date = DateUtils.addDate(new Date(), Calendar.HOUR_OF_DAY, hour);
        String fileName = DateUtils.format(date, "yyyyMMdd");

        ByteArrayOutputStream out = new ByteArrayOutputStream();

        File file = new File(ncProperties.getPngDir() + fileName + ".png");
        if(!file.exists()) {
            file = new File(ncProperties.getNullPng());
        }
        Long lastModified = file.lastModified();
        BufferedImage bufferedImage = ImageIO.read(new FileInputStream(file));
        ImageIO.write(bufferedImage, "png", out);

            ContourFileDto contourFileDto = new ContourFileDto();
            contourFileDto.setImg(out.toByteArray());
            contourFileDto.setLastModified(lastModified);
            return out.toByteArray();
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * 预报等值面数据解析/生成时间（对应 png 文件最后修改时间）
     */
    @ApiOperation("获取预报等值面数据解析时间")
    @RequestMapping(value = "/getLastModified")
    @ResponseBody
    public CommonResult<String> getLastModified(@RequestParam(name = "hour", defaultValue = "24") Integer hour) {
        try {
            Date date = DateUtils.addDate(new Date(), Calendar.HOUR_OF_DAY, hour);
            String fileName = DateUtils.format(date, "yyyyMMdd");
            File file = new File(ncProperties.getPngDir() + fileName + ".png");
            if (!file.exists() || file.lastModified() <= 0) {
                return CommonResult.success(null);
            }
            String time = DateUtils.format(new Date(file.lastModified()), "yyyy-MM-dd HH:mm:ss");
            return CommonResult.success(time);
        } catch (Exception e) {
            logger.error("获取等值面解析时间失败", e);
            return CommonResult.failed();
        }
    }

    @RequestMapping(value = "/getMinute")

    @ResponseBody
    public byte[] getMinute(@RequestParam(name = "tm") String tm) throws IOException {
        try {
        Date date = DateUtils.parse(tm, "yyyy-MM-dd HH:mm:00");
        String fileName  = DateUtils.format(DateUtils.offsetHour(date, 0), "yyyyMMddHHmm00");
        String outPath;
            outPath  = ncProperties.getMinutePng();
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        String p = outPath+ File.separator+fileName + ".png";
        File file = new File(p);
        if(!file.exists()) {
            file = new File(ncProperties.getNullPng());
        }
            Long lastModified = file.lastModified();
            BufferedImage bufferedImage = ImageIO.read(new FileInputStream(file));
            ImageIO.write(bufferedImage, "png", out);

                ContourFileDto contourFileDto = new ContourFileDto();
                contourFileDto.setImg(out.toByteArray());
                contourFileDto.setLastModified(lastModified);
                return out.toByteArray();
            } catch (Exception e) {
                return null;
            }
    }
    @RequestMapping(value = "/getHourPng")
    @ResponseBody
    public byte[] getHourPng(@RequestParam(name = "tm") String tm) throws IOException {
        try {
        Date date = DateUtils.parse(tm, "yyyy-MM-dd HH:00:00");
        String fileName  = DateUtils.format(DateUtils.offsetHour(date, 0), "yyyyMMddHH");
        String outPath;
        outPath  = ncProperties.getHourPng();
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        String p = outPath+ File.separator+fileName + ".png";
        File file = new File(p);
        if(!file.exists()) {
            file = new File(ncProperties.getNullPng());
        }
        Long lastModified = file.lastModified();
        BufferedImage bufferedImage = ImageIO.read(new FileInputStream(file));
        ImageIO.write(bufferedImage, "png", out);

            ContourFileDto contourFileDto = new ContourFileDto();
            contourFileDto.setImg(out.toByteArray());
            contourFileDto.setLastModified(lastModified);
            return out.toByteArray();
        } catch (Exception e) {
            return null;
        }
    }

    @RequestMapping(value = "/getSumHourPng")
    @ResponseBody
    public byte[] getSumHourPng(@RequestParam(name = "tm") String tm) throws IOException {
        try {
            Date date = DateUtils.parse(tm, "yyyy-MM-dd HH:00:00");
            String fileName  = DateUtils.format(DateUtils.offsetHour(date, 0), "yyyyMMddHH");
            String outPath;
            outPath  = ncProperties.getSumHourPng();
            ByteArrayOutputStream out = new ByteArrayOutputStream();

            String p = outPath+ File.separator+fileName + ".png";
            File file = new File(p);
            if(!file.exists()) {
                file = new File(ncProperties.getNullPng());
            }
            Long lastModified = file.lastModified();
            BufferedImage bufferedImage = ImageIO.read(new FileInputStream(file));
            ImageIO.write(bufferedImage, "png", out);

            ContourFileDto contourFileDto = new ContourFileDto();
            contourFileDto.setImg(out.toByteArray());
            contourFileDto.setLastModified(lastModified);
            return out.toByteArray();
        } catch (Exception e) {
            return null;
        }
    }


    @RequestMapping(value = "/getSumDay")

    @ResponseBody
    public byte[] getSumDay(@RequestParam(name = "tm") String tm) throws IOException {
        try {
        Date date = DateUtils.parse(tm, "yyyy-MM-dd");
        String fileName  = DateUtils.format(DateUtils.offsetHour(date, 0), "yyyyMMdd");
        String outPath;
        outPath  = ncProperties.getSumDayPng();
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        String p = outPath+ File.separator+fileName + ".png";
        File file = new File(p);
        if(!file.exists()) {
            file = new File(ncProperties.getNullPng());
        }
        Long lastModified = file.lastModified();
        BufferedImage bufferedImage = ImageIO.read(new FileInputStream(file));
        ImageIO.write(bufferedImage, "png", out);

            ContourFileDto contourFileDto = new ContourFileDto();
            contourFileDto.setImg(out.toByteArray());
            contourFileDto.setLastModified(lastModified);
            return out.toByteArray();
        } catch (Exception e) {
            return null;
        }
    }
}