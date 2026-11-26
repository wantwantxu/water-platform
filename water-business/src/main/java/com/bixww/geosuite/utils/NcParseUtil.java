package com.bixww.geosuite.utils;

import com.bixww.geosuite.constant.AppConstants;
import com.bixww.geosuite.dto.GridsetPointDto;
import com.bixww.xcommon.util.DateUtils;
import org.geotools.data.crs.ForceCoordinateSystemFeatureResults;
import org.geotools.factory.CommonFactoryFinder;
import org.geotools.feature.FeatureCollection;
import org.geotools.filter.FilterFactoryImpl;
import org.geotools.filter.text.ecql.ECQL;
import org.geotools.geojson.feature.FeatureJSON;
import org.geotools.geometry.jts.ReferencedEnvelope;
import org.geotools.map.FeatureLayer;
import org.geotools.map.Layer;
import org.geotools.map.MapContent;
import org.geotools.referencing.CRS;
import org.geotools.referencing.crs.DefaultGeographicCRS;
import org.geotools.renderer.GTRenderer;
import org.geotools.renderer.label.LabelCacheImpl;
import org.geotools.renderer.lite.StreamingRenderer;
import org.geotools.api.style.Stroke;
import org.geotools.styling.*;
import org.geotools.api.filter.Filter;
import org.geotools.api.filter.FilterFactory;
import org.geotools.api.referencing.crs.CoordinateReferenceSystem;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ucar.ma2.Array;
import ucar.ma2.ArrayDouble;
import ucar.ma2.ArrayFloat;
import ucar.ma2.InvalidRangeException;
import ucar.nc2.NetcdfFile;
import ucar.nc2.Variable;

import javax.imageio.ImageIO;
import javax.imageio.stream.ImageOutputStream;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.List;

public class NcParseUtil {
    private static final Logger LOGGER = LoggerFactory.getLogger(NcParseUtil.class);
    String rainfallVarName = "pre";
    Variable rainfallVar = null;
    Variable latVar = null;
    Variable lonVar = null;
    Variable timeVar = null;
    String latVarName = "lat";
    String lonVarName = "lon";
    String timeVarName = "time";
    NetcdfFile dataFile = null;
    ArrayDouble.D1 latArray = null;
    ArrayDouble.D1 lonArray = null;
    Array timeArray = null;
    int lonLen = 0;
    int latLen = 0;
    ArrayFloat.D3 rainfallDoubleArray = null;

    public NcParseUtil(String ncFile){
        try {
            dataFile = NetcdfFile.open(ncFile, null);
            rainfallVar = dataFile.findVariable(rainfallVarName);
            latVar = dataFile.findVariable(latVarName);
            lonVar = dataFile.findVariable(lonVarName);
            timeVar = dataFile.findVariable(timeVarName);
            int latDimensions = latVar.getDimensions().size();

            latArray = (ArrayDouble.D1) latVar.read();
            lonArray = (ArrayDouble.D1) lonVar.read();

            int[] latArrayShape = latArray.getShape();
            int[] lonArrayShape = lonArray.getShape();
            lonLen = lonArrayShape[0];
            latLen = latArrayShape[0];
            timeArray = timeVar.read();

            Array rainfallArray = rainfallVar.read();
            int[] rainfallShape = rainfallArray.getShape();

            rainfallDoubleArray = (ArrayFloat.D3) rainfallArray;
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            if (dataFile != null) {
                try {
                    dataFile.close();
                } catch (IOException ioe) {
                    ioe.printStackTrace();
                }
            }
        }
    }

    public List<double[][]> get24hSum() {
        List<GridsetPointDto> dataList = new ArrayList<>();
        // 初始化每个网格点的雨量为 0
        for (int i = 0; i < latLen; i++) {
            for (int j = 0; j < lonLen; j++) {
                double x = lonArray.get(j);
                double y = latArray.get(i);
                GridsetPointDto gridsetPointDto = new GridsetPointDto();
                gridsetPointDto.setX(x);
                gridsetPointDto.setY(y);
                gridsetPointDto.setData(0d);
                dataList.add(gridsetPointDto);
            }
        }

        // 累加 24 小时的雨量
        for (int h = 0; h < timeArray.getSize(); h++) {
            for (int i = 0; i < latLen; i++) {
                for (int j = 0; j < lonLen; j++) {
                    int index = i * lonLen + j;
                    GridsetPointDto gridsetPointDto = dataList.get(index);
                    double data = rainfallDoubleArray.get(h, i, j);
                    gridsetPointDto.setData(gridsetPointDto.getData() + data);
                }
            }
        }

        double[][] trainData = new double[dataList.size()][3];
        int i = 0;
        for (GridsetPointDto gridsetPointDto : dataList) {
            trainData[i][0] = gridsetPointDto.getX();
            trainData[i][1] = gridsetPointDto.getY();
            trainData[i][2] = gridsetPointDto.getData();
            i++;
        }

        List<double[][]> trainDataGroupList = new ArrayList<>();
        trainDataGroupList.add(trainData);
        return trainDataGroupList;
    }



    public List<double[]> getArrayList() {
        List<double[]> list = new ArrayList<>();
        double[] lat = new double[latLen];
        double[] lon = new double[lonLen];
        double[] rain = new double[latLen * lonLen];

        for (int i = 0; i < latLen; i++) {
            lat[i] = latArray.get(i);
        }

        for (int i = 0; i < lonLen; i++) {
            lon[i] = lonArray.get(i);
        }

        // 累加 24 小时的雨量
        for (int h = 0; h < timeArray.getSize(); h++) {
            for (int i = 0; i < latLen; i++) {
                for (int j = 0; j < lonLen; j++) {
                    double data = rainfallDoubleArray.get(h, i, j);
                    rain[(latLen - i - 1) * lonLen + j] = data;
                }
            }
        }
        list.add(lon);
        list.add(lat);
        list.add(rain);
        return list;
    }

    /**
     * 获取24小时中每个小时的网格降雨量数据* @return List<double[]> 结构说明：
     *   - 每个元素对应一个小时的double[3][]数组：
     *     - 第一个数组：经度数组
     *     - 第二个数组：纬度数组
     *     - 第三个数组：该小时的降雨量数据
     */
    public List<double[][]> getHourlyData(String type) {
        List<double[][]> hourlyData = new ArrayList<>(24);

        // 1. 准备基础的经纬度数组（保持不变）
        double[] lons = new double[lonLen];
        double[] lats = new double[latLen];

        for (int i = 0; i < lonLen; i++) {
            lons[i] = lonArray.get(i);
        }
        for (int i = 0; i < latLen; i++) {
            lats[i] = latArray.get(i);
        }

        // 2. 为每个小时创建数据组
        for (int hour = 0; hour < timeArray.getSize(); hour++) {
            double[][] hourData = new double[3][];
            hourData[0] = lons;  // 经度数组（共享引用）
            hourData[1] = lats;  // 纬度数组（共享引用）

            // 当前小时的降雨量数据
            double[] rainfall = new double[latLen * lonLen];
            if(type.equals(AppConstants.NC_DATA_TYPE_PNG)){
                for (int i = 0; i < latLen; i++) {
                    for (int j = 0; j < lonLen; j++) {
                        rainfall[(latLen - i - 1) * lonLen + j] = rainfallDoubleArray.get(hour, i, j);
                    }
                }
            } else if (type.equals(AppConstants.NC_DATA_TYPE_TIFF)) {
                for (int i = 0; i < latLen; i++) {
                    for (int j = 0; j < lonLen; j++) {
                        rainfall[i * lonLen + j] = rainfallDoubleArray.get(hour, i, j);
                    }
                }
            }

            hourData[2] = rainfall;

            hourlyData.add(hourData);
        }

        return hourlyData;
    }



    /**
     * 从NC文件绝对路径中提取预测时间
     * @param ncFile 文件绝对路径（如：/data/2025050620_2025050720_pre.nc）
     * @return 预测时间字符串（格式：yyyy-MM-dd HH:mm:ss）
     * @throws IllegalArgumentException 如果文件名格式不正确
    */
    public static String getForecastTimeFromPath(String ncFile) {
        try {
            // 获取纯文件名（去除路径和扩展名）
            String filename = new File(ncFile).getName().replace(".nc", "");

            // 验证文件名格式（必须包含两个时间部分）
            String[] parts = filename.split("_");
            if (parts.length < 2) {
                throw new IllegalArgumentException("文件名必须包含两个时间部分（格式：YYYYMMDDHH_YYYYMMDDHH_*）");
            }

            // 解析预测时间部分（第二个时间）
            String timeStr = parts[1];
            if (timeStr.length() != 10) { // 验证长度 YYYYMMDDHH
                throw new IllegalArgumentException("时间格式必须为YYYYMMDDHH");
            }

            // 格式转换
            SimpleDateFormat srcFormat = new SimpleDateFormat("yyyyMMddHH");
            SimpleDateFormat destFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            Date forecastDate = srcFormat.parse(timeStr);

            return destFormat.format(forecastDate);
        } catch (Exception e) {
            throw new IllegalArgumentException("从路径解析预测时间失败: " + ncFile, e);
        }
    }

}
