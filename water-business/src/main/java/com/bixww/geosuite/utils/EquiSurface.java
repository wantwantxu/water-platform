package com.bixww.geosuite.utils;

import org.geotools.api.data.FeatureWriter;
import org.geotools.api.data.SimpleFeatureSource;
import org.geotools.data.DataUtilities;
import org.geotools.data.collection.ListFeatureCollection;
import org.geotools.data.shapefile.ShapefileDataStore;
import org.geotools.data.simple.SimpleFeatureCollection;
import org.geotools.data.simple.SimpleFeatureIterator;
import org.geotools.feature.FeatureCollection;
import org.geotools.feature.FeatureIterator;
import org.geotools.feature.SchemaException;
import org.geotools.feature.simple.SimpleFeatureBuilder;
import org.geotools.geojson.feature.FeatureJSON;
import org.geotools.referencing.CRS;
import org.json.simple.JSONObject;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.Geometry;
import org.geotools.api.feature.simple.SimpleFeature;

import org.geotools.api.feature.simple.SimpleFeatureType;
import org.geotools.api.referencing.crs.CoordinateReferenceSystem;
import org.locationtech.jts.geom.GeometryFactory;
import wcontours.Contour;
import wcontours.Interpolate;
import wcontours.global.Border;
import wcontours.global.PointD;
import wcontours.global.PolyLine;
import wcontours.global.Polygon;

import java.io.*;
import java.nio.charset.Charset;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

public class EquiSurface {

    /**
     * 生成等值面
     *
     * @param trainData    训练数据
     * @param dataInterval 数据间隔
     * @param size         大小，宽，高
     * @param boundryFile  四至
     * @param isclip       是否裁剪
     * @return
     */
    public String calEquiSurface(double[][] trainData,
                                 double[] dataInterval,
                                 int[] size,
                                 String boundryFile,
                                 boolean isclip) {
        String geojsonpogylon = "";
//        输出网格, 和 等值面叠加 测试数据是否正确 用
//        saveTrainDataToCSV(trainData, "g:\\nc\\nc_grid.csv");
        try {
            double _undefData = -9999.0;
            SimpleFeatureCollection polygonCollection = null;
            List<PolyLine> cPolylineList = new ArrayList<PolyLine>();
            List<Polygon> cPolygonList = new ArrayList<Polygon>();

            int width = size[0],
                    height = size[1];
            double[] _X = new double[width];
            double[] _Y = new double[height];

            File file = new File(boundryFile);
            ShapefileDataStore shpDataStore = null;

            shpDataStore = new ShapefileDataStore(file.toURL());
            //设置编码
            Charset charset = Charset.forName("GBK");
            shpDataStore.setCharset(charset);
            String typeName = shpDataStore.getTypeNames()[0];
            SimpleFeatureSource featureSource = null;
            featureSource = shpDataStore.getFeatureSource(typeName);
            SimpleFeatureCollection fc = featureSource.getFeatures();

            double minX = fc.getBounds().getMinX();
            double minY = fc.getBounds().getMinY();
            double maxX = fc.getBounds().getMaxX();
            double maxY = fc.getBounds().getMaxY();

            Interpolate.createGridXY_Num(minX, minY, maxX, maxY, _X, _Y);

            double[][] _gridData = new double[width][height];

            int nc = dataInterval.length;

            _gridData = Interpolate.interpolation_IDW_Neighbor(trainData,
                    _X, _Y, 8, _undefData);// IDW插值
            int[][] S1 = new int[_gridData.length][_gridData[0].length];
            List<Border> _borders = Contour.tracingBorders(_gridData, _X, _Y,
                    S1, _undefData);

            cPolylineList = Contour.tracingContourLines(_gridData, _X, _Y, nc,
                    dataInterval, _undefData, _borders, S1);// 生成等值线

            cPolylineList = Contour.smoothLines(cPolylineList);// 平滑

            cPolygonList = Contour.tracingPolygons(_gridData, cPolylineList,
                    _borders, dataInterval);
            String outputPath = "g:\\nc\\output.shp";
//            exportPolygonToShapefile(cPolygonList, outputPath);
            //todo  此处使用的方法之前使用的 getPolygonGeoJson 已经修改成 getPolygonGeoJson2
            //todo getPolygonGeoJson2 是直接将面长度不符合要求的过滤掉, 未封闭的面进行封闭， 然后转为GeoJSON
            geojsonpogylon = getPolygonGeoJson(cPolygonList);

            if (isclip) {
                polygonCollection = GeoJSONUtil.readGeoJsonByString(geojsonpogylon);
                SimpleFeatureCollection sm = parallelClipPolygonFeatureCollection(fc, polygonCollection);
                FeatureJSON featureJSON = new FeatureJSON();
                StringWriter writer = new StringWriter();
                featureJSON.writeFeatureCollection(sm, writer);
                geojsonpogylon = writer.toString();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return geojsonpogylon;
    }

    private double[][] parallelIDWInterpolation(double[][] trainData, double[] _X, double[] _Y, int k, double _undefData) {
        int width = _X.length, height = _Y.length;
        double[][] _gridData = new double[width][height];

        int numThreads = Runtime.getRuntime().availableProcessors();
        ExecutorService executor = Executors.newFixedThreadPool(numThreads);
        List<Future<double[]>> futures = new ArrayList<>();

        for (int i = 0; i < width; i++) {
            final int row = i;
            futures.add(executor.submit(() -> {
                double[] rowData = new double[height];
                for (int j = 0; j < height; j++) {
                    rowData[j] = Interpolate.idwSinglePoint(trainData, _X[row], _Y[j], k, _undefData);
                }
                return rowData;
            }));
        }

        for (int i = 0; i < width; i++) {
            try {
                _gridData[i] = futures.get(i).get();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        executor.shutdown();
        return _gridData;
    }





    private SimpleFeatureCollection parallelClipPolygonFeatureCollection(FeatureCollection fc, SimpleFeatureCollection gs) throws SchemaException, InterruptedException {
        List<SimpleFeature> results = Collections.synchronizedList(new ArrayList<>());
//        int numThreads = Runtime.getRuntime().availableProcessors();
//        ExecutorService executor = Executors.newFixedThreadPool(numThreads);

        try (SimpleFeatureIterator gsIt = gs.features()) {
            while (gsIt.hasNext()) {
                final SimpleFeature contourFeature = gsIt.next();
//                executor.submit(() -> {
                    try (FeatureIterator fcIt = fc.features()) {
                        while (fcIt.hasNext()) {
                            SimpleFeature dataFeature = (SimpleFeature) fcIt.next();
                            Geometry dataGeometry = (Geometry) dataFeature.getDefaultGeometry();
                            Geometry contourGeometry = (Geometry) contourFeature.getDefaultGeometry();

                            if (dataGeometry.intersects(contourGeometry)) {
                                Geometry geo = dataGeometry.intersection(contourGeometry);
                                SimpleFeatureBuilder featureBuilder = new SimpleFeatureBuilder(
                                        DataUtilities.createType("polygons",
                                                "geometry:MultiPolygon:srid=4326,lvalue:double,hvalue:double"));
                                featureBuilder.add(geo);
                                featureBuilder.add(contourFeature.getProperty("lvalue").getValue());
                                featureBuilder.add(contourFeature.getProperty("hvalue").getValue());
                                results.add(featureBuilder.buildFeature(null));
                            }
                        }
                    } catch (SchemaException e) {
                        throw new RuntimeException(e);
                    }
//                });
            }
        }

//        executor.shutdown();
//        executor.awaitTermination(1, TimeUnit.HOURS);

        return new ListFeatureCollection(
                DataUtilities.createType("polygons", "geometry:MultiPolygon:srid=4326,lvalue:double,hvalue:double"),
                results
        );
    }

    public String getPolygonGeoJson(List<Polygon> cPolygonList) {
        String geo = null;
        String geometry = " { \"type\":\"Feature\",\"geometry\":";
        String properties = ",\"properties\":{ \"hvalue\":";

        String head = "{\"type\": \"FeatureCollection\"," + "\"features\": [";
        String end = "  ] }";
        if (cPolygonList == null || cPolygonList.size() == 0) {
            return null;
        }
        try {
            for (Polygon pPolygon : cPolygonList) {

                List<Object> ptsTotal = new ArrayList<Object>();
                List<Object> pts = new ArrayList<Object>();

                PolyLine pline = pPolygon.OutLine;

                for (PointD ptD : pline.PointList) {
                    List<Double> pt = new ArrayList<Double>();
                    pt.add(ptD.X);
                    pt.add(ptD.Y);
                    pts.add(pt);
                }

                ptsTotal.add(pts);

                if (pPolygon.HasHoles()) {
                    for (PolyLine cptLine : pPolygon.HoleLines) {
                        List<Object> cpts = new ArrayList<Object>();
                        for (PointD ccptD : cptLine.PointList) {
                            List<Double> pt = new ArrayList<Double>();
                            pt.add(ccptD.X);
                            pt.add(ccptD.Y);
                            cpts.add(pt);
                        }
                        if (cpts.size() > 0) {
                            ptsTotal.add(cpts);
                        }
                    }
                }

                JSONObject js = new JSONObject();
                js.put("type", "Polygon");
                js.put("coordinates", ptsTotal);
                double hv = pPolygon.HighValue;
                double lv = pPolygon.LowValue;

                if (hv == lv) {
                    if (pPolygon.IsClockWise) {
                        if (!pPolygon.IsHighCenter) {
                            hv = hv - 0.1;
                            lv = lv - 0.1;
                        }

                    } else {
                        if (!pPolygon.IsHighCenter) {
                            hv = hv - 0.1;
                            lv = lv - 0.1;
                        }
                    }
                } else {
                    if (!pPolygon.IsClockWise) {
                        lv = lv + 0.1;
                    } else {
                        if (pPolygon.IsHighCenter) {
                            hv = hv - 0.1;
                        }
                    }

                }

                geo = geometry + js.toString() + properties + hv
                        + ", \"lvalue\":" + lv + "} }" + "," + geo;

            }
            if (geo.contains(",")) {
                geo = geo.substring(0, geo.lastIndexOf(","));
            }

            geo = head + geo + end;
        } catch (Exception e) {
            e.printStackTrace();
            return geo;
        }
        return geo;
    }

    /**
     * 将多边形数据转换为GeoJSON格式
     *
     * @param cPolygonList 多边形对象列表
     * @return GeoJSON格式的字符串表示
     */
    public String getPolygonGeoJson2(List<Polygon> cPolygonList) {
        if (cPolygonList == null || cPolygonList.isEmpty()) {
            return "{\"type\": \"FeatureCollection\", \"features\": []}";
        }

        StringBuilder geoBuilder = new StringBuilder();
        String featureTemplate = "  {\"type\":\"Feature\",\"geometry\":%s,\"properties\":{\"hvalue\":%f,\"lvalue\":%f}}";

        try {
            for (Polygon polygon : cPolygonList) {
                List<List<List<Double>>> coordinates = new ArrayList<>();

                // 处理外环
                List<List<Double>> outerRing = processRing(polygon.OutLine);
                if (outerRing == null || outerRing.size() < 3) {
                    continue; // 跳过无效多边形
                }

                coordinates.add(ensureClosedRing(outerRing));

                // 处理内环
                if (polygon.HasHoles()) {
                    for (PolyLine holeLine : polygon.HoleLines) {
                        List<List<Double>> innerRing = processRing(holeLine);
                        if (innerRing != null && !innerRing.isEmpty()) {
                            coordinates.add(ensureClosedRing(innerRing));
                        }
                    }
                }

                // 构建GeoJSON片段
                String geometry = String.format("{\"type\":\"Polygon\",\"coordinates\":%s}",
                        toJsonArray(coordinates));

                // 计算属性值
                double hv = polygon.HighValue;
                double lv = polygon.LowValue;

                if (hv == lv) {
                    if (polygon.IsClockWise) {
                        if (!polygon.IsHighCenter) {
                            hv = hv - 0.1;
                            lv = lv - 0.1;
                        }

                    } else {
                        if (!polygon.IsHighCenter) {
                            hv = hv - 0.1;
                            lv = lv - 0.1;
                        }
                    }
                } else {
                    if (!polygon.IsClockWise) {
                        lv = lv + 0.1;
                    } else {
                        if (polygon.IsHighCenter) {
                            hv = hv - 0.1;
                        }
                    }

                }



                // 添加特征到结果
                geoBuilder.append(String.format(featureTemplate, geometry, hv, lv)).append(",");

            }

            // 移除末尾多余逗号
            if (geoBuilder.length() > 0 && geoBuilder.charAt(geoBuilder.length() - 1) == ',') {
                geoBuilder.deleteCharAt(geoBuilder.length() - 1);
            }

            return String.format("{\"type\": \"FeatureCollection\", \"features\": [%s]}", geoBuilder.toString());

        } catch (Exception e) {
            System.err.println("GeoJSON转换错误: " + e.getMessage());
            e.printStackTrace();
            return "{\"type\": \"FeatureCollection\", \"features\": []}";
        }
    }

    /**
     * 处理单个环数据
     */
    private List<List<Double>> processRing(PolyLine line) {
        if (line == null || line.PointList == null || line.PointList.size() < 3) {
            return null;
        }

        List<List<Double>> points = new ArrayList<>();
        for (PointD ptD : line.PointList) {
            List<Double> point = new ArrayList<>(2);
            point.add(roundCoordinate(ptD.X));
            point.add(roundCoordinate(ptD.Y));
            points.add(point);
        }

        return points;
    }

    /**
     * 确保环闭合
     */
    private List<List<Double>> ensureClosedRing(List<List<Double>> ring) {
        if (ring.size() < 2 || !ring.get(0).equals(ring.get(ring.size() - 1))) {
            ring.add(new ArrayList<>(ring.get(0)));
        }
        return ring;
    }

    /**
     * 坐标值四舍五入（保留6位小数）
     */
    private double roundCoordinate(double value) {
        return Math.round(value * 1e6) / 1e6;
    }


    /**
     * 将坐标列表转换为JSON数组字符串
     */
    private String toJsonArray(List<List<List<Double>>> coordinates) {
        StringBuilder sb = new StringBuilder();
        sb.append("[");

        for (int i = 0; i < coordinates.size(); i++) {
            if (i > 0) sb.append(",");
            sb.append("[");

            List<List<Double>> ring = coordinates.get(i);
            for (int j = 0; j < ring.size(); j++) {
                if (j > 0) sb.append(",");
                sb.append("[")
                        .append(ring.get(j).get(0))
                        .append(",")
                        .append(ring.get(j).get(1))
                        .append("]");
            }

            sb.append("]");
        }

        sb.append("]");
        return sb.toString();
    }
    /**
     * 将训练数据保存为CSV文件
     *
     * @param trainData  训练数据（经度, 纬度, 雨量值）
     * @param filePath   文件保存路径
     * @throws IOException 如果文件写入失败
     */
    public static void saveTrainDataToCSV(double[][] trainData, String filePath) {
        if (trainData == null || filePath == null || filePath.isEmpty()) {
            throw new IllegalArgumentException("参数不能为空");
        }

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            // 写入表头
            writer.write("经度,纬度,雨量值");
            writer.newLine();

            // 写入数据
            for (double[] data : trainData) {
                if (data.length < 3) {
                    System.err.println("跳过无效数据行: " + Arrays.toString(data));
                    continue;
                }

                writer.write(String.format("%.6f,%.6f,%.2f",
                        data[0],  // 经度
                        data[1],  // 纬度
                        data[2])); // 雨量值
                writer.newLine();
            }
        }
        catch (IOException e){

        }
    }

    public static void main(String[] args) {
        /*long start = System.currentTimeMillis();

        EquiSurface equiSurface = new EquiSurface();
        CommonMethod cm = new CommonMethod();

        // 雨量站点经纬度及雨量值
        JSONArray jsonArray = GeoJSONUtil.yuliang();
        double[][] trainData = new double[jsonArray.size()][3];
        for (int i = 0; i < jsonArray.size(); i++){
            trainData[i][0] = jsonArray.getJSONObject(i).getDouble("LGTD");
            trainData[i][1] = jsonArray.getJSONObject(i).getDouble("LTTD");
            trainData[i][2] = jsonArray.getJSONObject(i).getDouble("DYP");
        }

        double[] dataInterval = new double[]{0.0001, 2, 4, 6, 9, 10, 20, 30};

        String boundryFile = "F:\\我的文档\\等值面图研究\\jz-data\\jz-shape\\锦州_R.shp";

        int[] size = new int[]{100, 100};

        boolean isclip = false;

        try {
            String strJson = equiSurface.calEquiSurface(trainData, dataInterval, size, boundryFile, isclip);
            String strFile = "C:\\Users\\admin\\Desktop\\临时\\jinzhou.json";
            cm.append2File(strFile, strJson);
            System.out.println(strFile + "差值成功, 共耗时" + (System.currentTimeMillis() - start) + "ms");
        } catch (Exception e) {
            e.printStackTrace();
        }*/
    }
}
