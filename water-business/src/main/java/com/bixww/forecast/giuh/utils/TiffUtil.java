package com.bixww.forecast.giuh.utils;

import org.gdal.gdal.Dataset;
import org.gdal.gdal.gdal;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ucar.ma2.ArrayDouble;
import ucar.ma2.ArrayFloat;
import ucar.nc2.NetcdfFile;
import ucar.nc2.Variable;

import java.io.IOException;
import java.util.List;

public class TiffUtil {
    private static final Logger LOGGER = LoggerFactory.getLogger(TiffUtil.class);

    //https://www.gisinternals.com/release.php
    //jdk位数与GDAL位数必须相同
    //1. 把release-xxxx/bin/目录下的dll文件全部复制到你要使用的JDK版本%JAVA_HOME%/jre/bin/目录下
    //2. 把release-xxxx/bin/gdal/java/下的五个文件（gdal.jar、gdaljni.dll）复制到java工程根目录下，然后在项目中引入该gdal.jar文件。
    public static void convertTiff(String ncFile, String outPath) throws Exception{
        LOGGER.info("==============开始转换TIFF：" + ncFile + "===============" + outPath);

        String filename = ncFile;
        String filepath = outPath;

        double[] rainIn = null;
        double[] latsIn = null;
        double[] lonsIn = null;
        NetcdfFile dataFile = null;
        try {
            dataFile = NetcdfFile.open(filename, null);
            Variable latVar = dataFile.findVariable("latitude");
            if (latVar == null) {
                LOGGER.info("Cant find Variable latitude");
                return;
            }
            Variable lonVar = dataFile.findVariable("longitude");
            if (lonVar == null) {
                LOGGER.info("Cant find Variable longitude");
                return;
            }

            if (latVar.getDimensions().size() != 1) {
                LOGGER.info(" fail to get the dimensions of variable latitude");
                return;
            }

            List<Variable> listVar = dataFile.getVariables();

            // Read the latitude and longitude coordinate variables into arrays
            // latsIn and lonsIn.

            ArrayFloat.D1 latArray;
            ArrayFloat.D1 lonArray;

            latArray = (ArrayFloat.D1) latVar.read();
            lonArray = (ArrayFloat.D1) lonVar.read();


            int[] shape = latArray.getShape();
            latsIn = new double[shape[0]];
            for (int i = 0; i < shape[0]; i++) {
                latsIn[i] = latArray.get(i);
            }

            shape = lonArray.getShape();
            lonsIn = new double[shape[0]];
            for (int j = 0; j < shape[0]; j++) {
                lonsIn[j] = lonArray.get(j);
            }

            int xSize = lonsIn.length;
            int ySize = latsIn.length;
            rainIn = new double[xSize * ySize];

            gdal.AllRegister();

            org.gdal.gdal.Driver driver = gdal.GetDriverByName("GTiff");
            for (int varIndex = 0; varIndex < 180; varIndex++) {
                Variable variable = listVar.get(varIndex);
                String shortName = variable.getShortName();
                ArrayDouble.D2 arrayDouble = (ArrayDouble.D2) variable.read();
                for (int i = 0; i < ySize; i++) {
                    for (int j = 0; j < xSize; j++) {
                        rainIn[(ySize - i - 1) * xSize + j] = arrayDouble.get(i, j);
                    }
                }
                double xllcorner = lonsIn[0];
                double xcellsize = (lonsIn[lonsIn.length - 1] - lonsIn[0]) / xSize;
                double ycellsize = (latsIn[latsIn.length - 1] - latsIn[0]) / ySize;
                double yllcorner = latsIn[latsIn.length - 1];
                String fileout = filepath + (varIndex + 1) + ".tiff";
                Dataset dataset = driver.Create(fileout, xSize, ySize, 1, gdal.GetDataTypeByName("Float32"));
                dataset.SetGeoTransform(new double[]{xllcorner, xcellsize, 0, yllcorner, 0, -ycellsize});
                //dataset.SetProjection(osr.);
                dataset.GetRasterBand(1).SetNoDataValue(0);
                dataset.GetRasterBand(1).WriteRaster(0, 0, xSize, ySize, rainIn);
                dataset.FlushCache();
                dataset.delete();

            }
			/*String gdalwarpPath	= "D:\\Program Files\\QGIS 3.24.1\\bin\\gdalwarp.exe --config GDAL_FILENAME_IS_UTF8 NO"; //通过配置文件配置
			String chinaRegion = "E:/test/China.shp";//通过配置文件配置
			fileout = "./sample-data/tif/test.tif";
			String outTiffPath = "./sample-data/tif/out.tif"; //裁剪后输出数据
			String cmdarray =gdalwarpPath+"  -co COMPRESS=DEFLATE  -of GTiff -overwrite  -crop_to_cutline -cutline "+chinaRegion+" "+fileout+" "+outTiffPath;
			Runtime.getRuntime().exec(cmdarray);*/

        } finally {
            if (dataFile != null){
                try {
                    dataFile.close();
                } catch (IOException ioe) {
                    ioe.printStackTrace();
                }
            }
            gdal.GDALDestroyDriverManager();
        }
        LOGGER.info("==============转换TIFF成功===============");
    }


    public static void main(String[] args) throws Exception {
        //convertTiff("./sample-data/demo.nc", "./sample-data/out/");
        convertTiff("./sample-data/demo.nc", "./sample-data/out/");
    }
}
