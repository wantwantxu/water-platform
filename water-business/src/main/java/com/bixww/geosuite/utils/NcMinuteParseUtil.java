package com.bixww.geosuite.utils;

import com.bixww.geosuite.constant.AppConstants;
import com.bixww.geosuite.dto.GridsetPointDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ucar.ma2.Array;
import ucar.ma2.ArrayDouble;
import ucar.ma2.ArrayFloat;
import ucar.nc2.NetcdfFile;
import ucar.nc2.Variable;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.*;

public class NcMinuteParseUtil {
    private static final Logger LOGGER = LoggerFactory.getLogger(NcMinuteParseUtil.class);
    String rainfallVarName = "MQPF";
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
    public Array timeArray = null;
    int lonLen = 0;
    int latLen = 0;
    ArrayFloat.D3 rainfallDoubleArray = null;

    public NcMinuteParseUtil(String ncFile){
        try {
            dataFile = NetcdfFile.open(ncFile, null);

            rainfallVar = dataFile.findVariable(rainfallVarName);
            latVar = dataFile.findVariable(latVarName);
            lonVar = dataFile.findVariable(lonVarName);
            timeVar = dataFile.findVariable(timeVarName);
            int latDimensions = latVar.getDimensions().size();

            Array lata = latVar.read();
            Array lona = lonVar.read();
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
    public List<double[][]> getMinuteData(String type) {
        List<double[][]> minuteData = new ArrayList<>(31);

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

            // 当前分钟的降雨量数据  ✅ png和和tif生成的数据排列顺序不同，所以这里需要调整
            double[] rainfall = new double[latLen * lonLen];
//            PNG 处理方式   ：
//            数据排列方向   ：   纬度 i 被反转：rainfall[(latLen - i - 1) * lonLen + j]
//            设计意图 ：wcontour 或者 Java2D 的 Y 轴向下递增）

//            TIFF 处理方式：
//            数据排列方向    直接使用原始纬度顺序：rainfall[i * lonLen + j]
//            设计意图   适配 GDAL 的地理坐标系（Y 轴向下递减，需通过地理变换参数控制方向）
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

            minuteData.add(hourData);
        }

        return minuteData;
    }

    /**
     * 从分钟 NC文件绝对路径中提取预测时间
     * @param ncFile 文件绝对路径（如：/data/MSP2_WTX_AIW_QPF_L88_CHN_202506270006_00000-00300-00006.nc）
     * @return 预测时间字符串（格式：yyyy-MM-dd HH:mm:ss）
     * @throws IllegalArgumentException 如果文件名格式不正确
     */
    public static String getMinuteForecastTimeFromPath(String ncFile) {
        try {
            // 获取纯文件名（去除路径和扩展名）
            String filename = new File(ncFile).getName().replaceFirst("\\.nc$", "");

            // 按下划线分割并查找时间部分（倒数第三个元素）
            String[] parts = filename.split("_");
            if (parts.length < 3) {
                throw new IllegalArgumentException("文件名必须包含至少三个下划线分隔部分");
            }

            // 提取时间部分（假设时间在倒数第三个位置）
            String timeStr = parts[parts.length - 2];  // 取 "202506270006"

            // 验证时间字符串格式
            if (timeStr.length() != 12 || !timeStr.matches("\\d{12}")) {
                throw new IllegalArgumentException("时间部分必须为12位数字（格式：yyyyMMddHHmm）");
            }

            // 定义时间解析格式（支持分钟解析）
            SimpleDateFormat srcFormat = new SimpleDateFormat("yyyyMMddHHmm");
            srcFormat.setTimeZone(TimeZone.getTimeZone("UTC")); // 明确原始时区

            // 解析并转换时间
            Date forecastDate = srcFormat.parse(timeStr);

            // 添加8小时时区偏移（转换为北京时间）
            SimpleDateFormat destFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            destFormat.setTimeZone(TimeZone.getTimeZone("Asia/Shanghai"));

            return destFormat.format(forecastDate);
        } catch (Exception e) {
            throw new IllegalArgumentException("从路径解析预测时间失败: " + ncFile, e);
        }
    }

}
