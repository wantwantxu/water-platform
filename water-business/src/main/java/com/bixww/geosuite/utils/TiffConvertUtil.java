package com.bixww.geosuite.utils;

import com.bixww.xcommon.util.FileUtils;
import com.bixww.xcommon.util.StringUtils;
import org.gdal.gdal.Dataset;
import org.gdal.gdal.gdal;
import org.gdal.osr.SpatialReference;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;

public class TiffConvertUtil {
    // 添加私有构造函数
    private TiffConvertUtil() {
        throw new IllegalStateException("Utility class");
    }
    private static final Logger log = LoggerFactory.getLogger(TiffUtil.class);

    public static void deleteTIff(String ncFile){
        //得到文件里面全部的文件及文件夹
        File file = new File(ncFile);
        File[] files = file.listFiles();
        //遍历files里面的全部文件及文件夹
        for(File f : files) {
            String ext = FileUtils.getSuffix(f);
            if (!StringUtils.equalsAnyIgnoreCase("tiff", ext)) {
                continue;
            }
            //得到绝对路径下的文件及文件夹
            File absFile = f.getAbsoluteFile();
            //计算时间
            long day = 7;
            long hour = 24;
            long minute = 60;
            long second = 60;
            long mmcond = 1000;
            long currTime = System.currentTimeMillis(); //当前时间
            long lastTime = absFile.lastModified(); //文件被最后一次修改的时间
            //时间差
            long diffen = currTime - lastTime;
            // 定义指定天数删除时间
            long thDay = day * hour * minute * second * mmcond;
            if(diffen > 1000 * 60 * 60 * 24) { // 删除24小时以前的文件
                log.info("=== 开始删除历史TIFF：" + absFile.getAbsoluteFile().getAbsolutePath());
                absFile.delete();
            }
        }
    }

    /**
     * 创建tiff文件
     * @param lonsIn
     * @param latsIn
     * @param rainIn
     * @param tiffOutpath
     */
    public static void convertTiff(double[] lonsIn, double[] latsIn, double[] rainIn, String tiffOutpath) {
        try {

            gdal.AllRegister();
            org.gdal.gdal.Driver driver = gdal.GetDriverByName("GTiff");
            int xSize = lonsIn.length;
            int ySize = latsIn.length;
            double xllcorner = lonsIn[0];
            double xcellsize = (lonsIn[lonsIn.length - 1] - lonsIn[0]) / xSize;
            // 确保 ycellsize 为负值（Y 轴向下递减）
            double ycellsize = (latsIn[0] - latsIn[latsIn.length - 1]) / ySize; // ✅ 结果为正值
            double yllcorner = latsIn[0]; // 左上角 Y 坐标（顶部纬度）
            String fileout = tiffOutpath;
            log.debug("xSize: " + xSize);
            log.debug("ySize: " + ySize);
            log.debug("Top-left: {}", rainIn[0]);
            log.debug("Bottom-right: {}", rainIn[rainIn.length - 1]);
            Dataset dataset = driver.Create(fileout, xSize, ySize, 1, gdal.GetDataTypeByName("Float32"));
            dataset.SetGeoTransform(new double[]{
                    xllcorner,      // 左上角 X 坐标（最西经度）
                    xcellsize,      // X 方向分辨率
                    0,              // 旋转参数（无旋转）
                    yllcorner,      // 左上角 Y 坐标（最北纬度）
                    0,              // 旋转参数（无旋转）
                    -ycellsize      // Y 方向分辨率（负值表示向下递减）
            });
            SpatialReference srs = new SpatialReference();
            srs.ImportFromEPSG(4326); // 使用WGS84坐标系
            dataset.SetProjection(srs.ExportToWkt());
            dataset.GetRasterBand(1).SetNoDataValue(0);

            dataset.GetRasterBand(1).WriteRaster(0, 0, xSize, ySize, rainIn);
            dataset.FlushCache();
            dataset.delete();
        }catch (Exception ex) {
            ex.printStackTrace();
            log.error(ex.getMessage());
        } finally {
            gdal.GDALDestroyDriverManager();
        }
    }

}
