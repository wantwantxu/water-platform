package com.bixww.geosuite.utils;

import com.bixww.geosuite.constant.AppConstants;
import com.bixww.geosuite.dto.GridsetPointDto;
import com.bixww.xcommon.util.DateUtils;
import org.geotools.api.coverage.grid.InvalidRangeException;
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
import org.geotools.api.style.*;
import org.geotools.api.style.Stroke;
import org.geotools.api.filter.Filter;
import org.geotools.api.filter.FilterFactory;
import org.geotools.api.referencing.crs.CoordinateReferenceSystem;
import org.geotools.styling.SLD;
import org.geotools.styling.StyleFactoryImpl;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ucar.ma2.Array;
import ucar.ma2.ArrayDouble;
import ucar.ma2.ArrayFloat;
import ucar.nc2.NetcdfFile;
import ucar.nc2.Variable;

import javax.imageio.ImageIO;
import javax.imageio.stream.ImageOutputStream;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.List;

public class NcUtil {
    private static final Logger LOGGER = LoggerFactory.getLogger(NcUtil.class);

    NcMinuteParseUtil ncMinuteParseUtil;
    public static void main(String[] args) throws Exception {

        File directory = new File("src/main/resources");
        String resPath = directory.getCanonicalPath();

        NcUtil ncUtil = new NcUtil();
        ncUtil.start("./sample-data/demo.nc", "./sample-data/out/", "./sample-data/shp/boundary.shp");
    }

    public void start(String ncFile, String outPath, String clipShp) throws Exception {
        List<double[][]> tranDataList = getNcData(ncFile);
//        NcParseUtil parseUtil = new NcParseUtil(ncFile);
//        //获取NC的数据
//        List<double[][]> tranDataList = parseUtil.get24hSum();

        String fileName = ncFile.substring(ncFile.lastIndexOf("/") + 1);
        String startTimeStr = fileName.split("_")[1].replace(".nc", "");
        fileName = DateUtils.format(DateUtils.parse(startTimeStr, "yyyyMMddHH"), "yyyyMMdd");
        getContourPng(tranDataList, outPath, clipShp, fileName);
    }


    public void getContourPng(List<double[][]> tranDataList, String outPath, String clipShp, String fileName) throws Exception {

        Map<Double, String> levelPros = new HashMap<>();
        levelPros.put(0.0, "#FFFFFF");
        levelPros.put(10.0, "#A9F18D");
        levelPros.put(25.0, "#38A801");
        levelPros.put(50.0, "#61B8FF");
        levelPros.put(100.0, "#0100FC");
        levelPros.put(250.0, "#FA00FA");
        levelPros.put(500.0, "#FF0000");


        LOGGER.info("==============NC数据获取成功=====");
        //根据NC生成等值面

        double[] dataInterval = new double[]{0.0, 0.1, 9.9, 24.9, 49.9, 99.9, 249.9, 499.9, 3000};
//        int[] size = new int[]{100, 134};
        int[] size = new int[]{105, 151};
//        double[] dataInterval = new double[]{0.0, 10.0, 25.0, 50.0, 100.0, 250.0, 500.0};
//        int[] size = new int[]{100, 100};
        LOGGER.info("[nc]tranDataList size：" + tranDataList.size());
        for (double[][] tranData : tranDataList) {
            LOGGER.info("==============开始插值=====");
            LOGGER.info(outPath+"/"+fileName+".png");

//            for (int i1 = 0; i1 < tranData.length; i1++) {
//                double[] tranDatum = tranData[i1];
//                    System.out.println(tranDatum[0]+","+tranDatum[1]+","+tranDatum[2]);
//            }
            EquiSurface equiSurface = new EquiSurface();
            String geojson = equiSurface.calEquiSurface(tranData, dataInterval, size, clipShp, true);

//            saveGeoJSONToFile(outPath + File.separator + fileName + ".geojson", geojson);

            FeatureJSON featureJSON = new FeatureJSON();
            FeatureCollection features = featureJSON.readFeatureCollection(geojson);

            MapContent mapContent = new MapContent();
            Style style = SLD.createSimpleStyle(features.getSchema());
            StyleFactory styleFactory = CommonFactoryFinder.getStyleFactory();
            FilterFactory filterFactory = CommonFactoryFinder.getFilterFactory();
            FeatureTypeStyle fts = styleFactory.createFeatureTypeStyle();
//            for (int j = 1;j < dataInterval.length;j++) {
//                double hvalue = dataInterval[j];
//                double lvalue = dataInterval[j-1];
//                String color = levelPros.get(lvalue);
//                Stroke stroke = styleFactory.createStroke(filterFactory.literal(color), filterFactory.literal(1), filterFactory.literal(0.5));
//                Fill fill = styleFactory.createFill(filterFactory.literal(color), filterFactory.literal(0.5));
//                PolygonSymbolizer sym = styleFactory.createPolygonSymbolizer(stroke, fill, null);
//                Rule rule = styleFactory.createRule();
//                rule.symbolizers().add(sym);
//                // 插值后发现geojson的properties的lvalue和hvalue值都是相等的
//                Filter filter = ECQL.toFilter("lvalue = "+lvalue+" or (lvalue >="+lvalue+" and lvalue <="+hvalue+ ")");
//                rule.setFilter(filter);
//                fts.rules().add(rule);
//            }
            for (int j = 1; j < dataInterval.length; j++) {
                double hvalue = dataInterval[j];
                double lvalue = dataInterval[j - 1];
                String color = levelPros.get(lvalue);
                if (lvalue == 0.0) {
                    color = levelPros.get(0.0); // 将雨量为 0 的区间的颜色设为白色 #FFFFFF
                } else if (lvalue >= 0.1 && lvalue < 9.9) {
                    color = levelPros.get(10.0); // 将雨量在 0-10 区间的颜色设为 #A9F18D
                } else if (lvalue >= 9.9 && lvalue < 24.9) {
                    color = levelPros.get(25.0); // 将雨量在 10-25 区间的颜色设为 #38A801
                } else if (lvalue >= 24.9 && lvalue < 49.9) {
                    color = levelPros.get(50.0); // 将雨量在 25-50 区间的颜色设为 #61B8FF
                } else if (lvalue >= 49.9 && lvalue < 99.9) {
                    color = levelPros.get(100.0); // 将雨量在 50-100 区间的颜色设为 #0100FC
                }else if (lvalue >= 99.9 && lvalue < 249.9) {
                    color = levelPros.get(250.0); // 将雨量在 100-250 区间的颜色设为 #FA00FA
                } else if (lvalue >= 249.9 && lvalue < 499.9) {
                    color = levelPros.get(500.0); // 将雨量在 250-500 区间的颜色设为 #FF0000
                } else if (lvalue >= 499.9) {
                    color = levelPros.get(500.0); // 将雨量在 250-500 区间的颜色设为 #FF0000
                }
                Stroke stroke = styleFactory.createStroke(filterFactory.literal(color), filterFactory.literal(1), filterFactory.literal(0.5));
                Fill fill = styleFactory.createFill(filterFactory.literal(color), filterFactory.literal(0.5));
                PolygonSymbolizer sym = styleFactory.createPolygonSymbolizer(stroke, fill, null);
                Rule rule = styleFactory.createRule();
                rule.symbolizers().add(sym);
                Filter filter;
                if (lvalue == 500.0) {
                    filter = ECQL.toFilter("lvalue >= " + lvalue);
                } else {
                    filter = ECQL.toFilter("lvalue >= " + lvalue + " and lvalue <= " + hvalue);
//                     filter = ECQL.toFilter("lvalue = "+lvalue+" or (lvalue >="+lvalue+" and lvalue <="+hvalue+ ")");
                }
                rule.setFilter(filter);
                fts.rules().add(rule);
            }
            style.featureTypeStyles().add(fts);

            Layer layer = new FeatureLayer(features, style);
            mapContent.addLayer(layer);
            LOGGER.info("==============结束插值=====");
            LOGGER.info("outputFile path：" + outPath + File.separator + fileName + ".png");
            File outputFile = new File(outPath + File.separator + fileName + ".png");

            ImageOutputStream outputImageFile = null;
            FileOutputStream fileOutputStream = null;
            try {
                fileOutputStream = new FileOutputStream(outputFile);
                outputImageFile = ImageIO.createImageOutputStream(fileOutputStream);
                int w = 1000;
                ReferencedEnvelope bounds = features.getBounds();
                int h = (int) (w * (bounds.getHeight() / bounds.getWidth()));
                BufferedImage bufferedImage = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
                Graphics2D g2d = bufferedImage.createGraphics();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);

                mapContent.getViewport().setMatchingAspectRatio(true);

                mapContent.getViewport().setScreenArea(new Rectangle(Math.round(w), Math.round(h)));
                mapContent.getViewport().setBounds(bounds);

                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                Rectangle outputArea = new Rectangle(w, h);

                GTRenderer renderer = new StreamingRenderer();
                LabelCacheImpl labelCache = new LabelCacheImpl();
                Map<Object, Object> hints = renderer.getRendererHints();
                if (hints == null) {
                    hints = new HashMap<>();
                }
                hints.put(StreamingRenderer.LABEL_CACHE_KEY, labelCache);
                renderer.setRendererHints(hints);
                renderer.setMapContent(mapContent);
                renderer.paint(g2d, outputArea, bounds);
                LOGGER.info("output file：" + outputImageFile);
                ImageIO.write(bufferedImage, "png", outputImageFile);
            } catch (IOException ex) {
                LOGGER.error("getContourPng error!" + ex.getMessage());
                ex.printStackTrace();
            } finally {
                mapContent.dispose();
                try {
                    if (outputImageFile != null) {
                        outputImageFile.flush();
                        outputImageFile.close();
                        fileOutputStream.flush();
                        fileOutputStream.close();
                    }
                } catch (IOException e) {// don't care now
                }
            }
        }
    }
    /**
     * 将 GeoJSON 字符串保存为文件
     * @param geojson GeoJSON 内容字符串
     * @param filePath 保存的文件路径
     * @throws IOException 如果写入文件时发生错误
     */
    public static void saveGeoJSONToFile(String filePath,String geojson) throws IOException {
        LOGGER.info("==============保存geojson=====");
        Path path = Paths.get(filePath);
        // 使用 UTF-8 编码写入文件
        Files.write(path, geojson.getBytes());
        LOGGER.info("GeoJSON 已保存到: {}", path.toAbsolutePath());
    }
    /**
     * 添加featureCollection等值面图层
     *
     * @param featureCollection 等值面要素几何
     * @param levelProps        色阶,结构如：{0.1:"#a5f38d"}
     * @param opacity           透明度
     */
    public void addShapeLayer(MapContent map, FeatureCollection featureCollection, Map<Double, String> levelProps, float opacity) {
        try {
            // 由坐标顺序引发坐标变换，这三行由于修正数据，不加的话会出现要素漏缺。
           /* SimpleFeatureType simpleFeatureType = (SimpleFeatureType) featureCollection.getSchema();
            LOGGER.info("==============添加图层=====" + simpleFeatureType.getCoordinateReferenceSystem());
            String crs = CRS.lookupIdentifier(simpleFeatureType.getCoordinateReferenceSystem(), true);
            featureCollection = new ForceCoordinateSystemFeatureResults(featureCollection, CRS.decode(crs, true));*/
            featureCollection = new ForceCoordinateSystemFeatureResults(
                    featureCollection, CRS.decode("EPSG:4326"));
            //创建样式
            StyleFactory sf = new StyleFactoryImpl();
            FilterFactory ff = new FilterFactoryImpl();
            FeatureTypeStyle fts = sf.createFeatureTypeStyle();

            for (Map.Entry entry : levelProps.entrySet()) {
                double key = (Double) entry.getKey();
                String value = (String) entry.getValue();

                Fill fill = sf.createFill(ff.literal(value), ff.literal(opacity));
                Stroke stroke = sf.createStroke(ff.literal("#ff0000"), ff.literal(0), ff.literal(0));
                Symbolizer symbolizer = sf.createPolygonSymbolizer(stroke, fill, "geometry");
                Rule rule = sf.createRule();
                rule.setName("dzm_" + key);
                rule.symbolizers().add(symbolizer);
                Filter filter = ECQL.toFilter("lvalue <=" + key);
                rule.setFilter(filter);
                fts.rules().add(rule);
            }

            Style style = sf.createStyle();
            style.setName("style_dzm");
            style.featureTypeStyles().add(fts);

            Layer layer = new FeatureLayer(featureCollection, style);
            map.addLayer(layer);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    /**
     * 根据四至坐标、长、宽像素获取地图内容，并生成图片
     *
     * @param params
     * @param imgPath
     */
    public void getMapContent(MapContent map, Map params, String imgPath) {
        try {
            double[] bbox = (double[]) params.get("bbox");
            double x1 = bbox[0], y1 = bbox[1],
                    x2 = bbox[2], y2 = bbox[3];
            int width = Integer.parseInt(params.get("width").toString()),
                    height = Integer.parseInt(params.get("height").toString());
            // 设置输出范围
            CoordinateReferenceSystem crs = DefaultGeographicCRS.WGS84;
            ReferencedEnvelope mapArea = new ReferencedEnvelope(x1, x2, y1, y2, crs);
            // 初始化渲染器
            StreamingRenderer sr = new StreamingRenderer();
            sr.setMapContent(map);
            // 初始化输出图像
            BufferedImage bi = new BufferedImage(width, height,
                    BufferedImage.TYPE_INT_ARGB);
            Graphics g = bi.getGraphics();
            ((Graphics2D) g).setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            ((Graphics2D) g).setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                    RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            Rectangle rect = new Rectangle(0, 0, width, height);
            // 绘制地图
            sr.paint((Graphics2D) g, rect, mapArea);
            //将BufferedImage变量写入文件中。
            ImageIO.write(bi, "png", new File(imgPath));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static List<double[][]> getNcData(String ncFile) throws InvalidRangeException {
        String rainfallVarName = "pre";
        String latVarName = "lat";
        String lonVarName = "lon";
        String timeVarName = "time";

        NetcdfFile dataFile = null;
        try {
            dataFile = NetcdfFile.open(ncFile, null);
            Variable rainfallVar = dataFile.findVariable(rainfallVarName);
            if (rainfallVar == null) {
                return new ArrayList<>();
            }
            Variable latVar = dataFile.findVariable(latVarName);
            if (latVar == null) {
                return new ArrayList<>();
            }
            Variable lonVar = dataFile.findVariable(lonVarName);
            if (lonVar == null) {
                return new ArrayList<>();
            }
            Variable timeVar = dataFile.findVariable(timeVarName);
            if (timeVar == null) {
                return new ArrayList<>();
            }
            if (latVar.getDimensions().size() != 1) {
                return new ArrayList<>();
            }

            ArrayDouble.D1 latArray = (ArrayDouble.D1) latVar.read();
            ArrayDouble.D1 lonArray = (ArrayDouble.D1) lonVar.read();

            int[] latArrayShape = latArray.getShape();
            int[] lonArrayShape = lonArray.getShape();
            int lonLen = lonArrayShape[0];
            int latLen = latArrayShape[0];
            Array timeArray = timeVar.read();

            Array rainfallArray = rainfallVar.read();
            int[] rainfallShape = rainfallArray.getShape();

            SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHH");
            String fileName = ncFile.substring(ncFile.lastIndexOf("/") + 1);
            String startTimeStr = fileName.split("_")[1].replace(".nc", "");
            sdf.parse(startTimeStr);

            ArrayFloat.D3 rainfallDoubleArray = (ArrayFloat.D3) rainfallArray;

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

        } catch (IOException | ParseException e) {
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
        return new ArrayList<>();
    }
    public static List<double[][]> getNcMiuteData(String ncFile) throws InvalidRangeException {
        String rainfallVarName = "MQPF";
        String latVarName = "lat";
        String lonVarName = "lon";
        String timeVarName = "time";

        NetcdfFile dataFile = null;
        try {
            dataFile = NetcdfFile.open(ncFile, null);
            Variable rainfallVar = dataFile.findVariable(rainfallVarName);
            if (rainfallVar == null) {
                return new ArrayList<>();
            }
            Variable latVar = dataFile.findVariable(latVarName);
            if (latVar == null) {
                return new ArrayList<>();
            }
            Variable lonVar = dataFile.findVariable(lonVarName);
            if (lonVar == null) {
                return new ArrayList<>();
            }
            Variable timeVar = dataFile.findVariable(timeVarName);
            if (timeVar == null) {
                return new ArrayList<>();
            }
            if (latVar.getDimensions().size() != 1) {
                return new ArrayList<>();
            }

            ArrayDouble.D1 latArray = (ArrayDouble.D1) latVar.read();
            ArrayDouble.D1 lonArray = (ArrayDouble.D1) lonVar.read();

            int[] latArrayShape = latArray.getShape();
            int[] lonArrayShape = lonArray.getShape();
            int lonLen = lonArrayShape[0];
            int latLen = latArrayShape[0];
            Array timeArray = timeVar.read();

            Array rainfallArray = rainfallVar.read();
            int[] rainfallShape = rainfallArray.getShape();


            SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHH");
            String fileName = ncFile.substring(ncFile.lastIndexOf("/") + 1);
            String startTimeStr = fileName.split("_")[1].replace(".nc", "");
            sdf.parse(startTimeStr);

            ArrayFloat.D3 rainfallDoubleArray = (ArrayFloat.D3) rainfallArray;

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

        } catch (IOException | ParseException e) {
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
        return new ArrayList<>();
    }

    private static String arrayShapeToString(int[] shape) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < shape.length; i++) {
            if (i > 0) {
                sb.append(", ");
            }
            sb.append(shape[i]);
        }
        sb.append("]");
        return sb.toString();
    }
}
