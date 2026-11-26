package com.bixww.forecast.giuh.utils;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.bixww.geosuite.utils.GeoJSONUtil;
import com.bixww.forecast.objects.dto.TmMeanDto;
import com.bixww.forecast.objects.dto.XYDrpDto;
import com.bixww.forecast.objects.dto.XYDto;
import org.geotools.data.simple.SimpleFeatureCollection;
import org.geotools.data.simple.SimpleFeatureIterator;
import org.geotools.geojson.feature.FeatureJSON;
import org.geotools.geojson.geom.GeometryJSON;
import org.geotools.geometry.jts.JTSFactoryFinder;
import org.geotools.geometry.jts.ReferencedEnvelope;
import org.locationtech.jts.geom.*;
import org.locationtech.jts.triangulate.VoronoiDiagramBuilder;
import org.geotools.api.feature.Feature;
import org.geotools.api.feature.simple.SimpleFeature;
import org.geotools.api.geometry.BoundingBox;
import org.geotools.api.referencing.FactoryException;

import java.io.*;
import java.util.*;
import java.util.stream.Collectors;

public class GeoMeanUtil {
    static GeoMeanUtil tsdbx = new GeoMeanUtil();

    /**
     * 示例流域面雨量测试
     *
     * @param xyDrpList
     */
    public List<TmMeanDto> test(List<XYDrpDto> xyDrpList) throws IOException, FactoryException {
        // 示例流域边界
        InputStream inputStream = Thread.currentThread().getContextClassLoader().getResourceAsStream("web/static/sample-basin.json");
        String ly = new BufferedReader(new InputStreamReader(inputStream)).lines().collect(Collectors.joining(System.lineSeparator()));
        Map<Coordinate, Double> xyDrpDtoList = voronoiParse(ly, xyDrpList);
        getMean(xyDrpDtoList, xyDrpList);
        return null;
    }


    /**
     * 计算出每个点位的权重
     *
     * @param geojson   流域/断面geojson
     * @param xyDrpList 经纬度降雨数据
     * @return
     * @throws IOException
     */
    public Map<XYDto, Double> voronoiFeatureParse(String geojson, List<XYDrpDto> xyDrpList) throws IOException {
        Map<XYDto, Double> meanMap = new HashMap<>();
        JSONArray jsonArray = JSON.parseArray(geojson);
        GeometryFactory geometryFactory = JTSFactoryFinder.getGeometryFactory();
        for (Object o : jsonArray) {
            JSONObject jsonObject = (JSONObject) o;
            long start = System.currentTimeMillis();
            FeatureJSON fjson_15 = new FeatureJSON(new GeometryJSON(15));
            SimpleFeature simpleFeature = fjson_15.readFeature(JSON.toJSONString(jsonObject));
            Geometry geometry = (Geometry) simpleFeature.getDefaultGeometry();

            BoundingBox bounds = simpleFeature.getBounds();
            Envelope envelope = new Envelope();
            envelope.init(bounds.getMinX(), bounds.getMaxX(), bounds.getMinY(), bounds.getMaxY());
            VoronoiDiagramBuilder voronoiDiagramBuilder = new VoronoiDiagramBuilder();

            List<Coordinate> coordinates = new ArrayList<>();
            // 筛选出在流域范围内的点位，不在范围内的抛弃
            for (XYDrpDto xyDrpDto : xyDrpList) {
                Double x = xyDrpDto.getX();
                Double y = xyDrpDto.getY();
                Coordinate coord = new Coordinate(x.floatValue(), y.floatValue());
                Point point = geometryFactory.createPoint(coord);
                // 判断点位是否在边界内，在的话就保留，不在抛弃
                if (geometry.contains(point)) {
//                if (bounds.contains(x, y)) {
                    coordinates.add(coord);
                }
            }
            voronoiDiagramBuilder.setSites(coordinates);
            voronoiDiagramBuilder.setClipEnvelope(envelope);
            Geometry geom = voronoiDiagramBuilder.getDiagram(JTSFactoryFinder.getGeometryFactory());
            long middle = System.currentTimeMillis() - start;
            System.out.println("泰森多边形绘制：" + middle);


            Geometry lyGeometry = (Geometry) simpleFeature.getProperty(
                    "geometry").getValue();
            double totalArea = lyGeometry.getArea();
            // 避免自相交出错
            Geometry lyIntersection = lyGeometry.intersection(lyGeometry);
            for (int i = 0; i < geom.getNumGeometries(); i++) {
                Geometry geo = geom.getGeometryN(i);
                Coordinate point = (Coordinate) geo.getUserData();
                XYDto xyDto = new XYDto((float) point.getX(), (float) point.getY());
                // 分割处理，取泰森多边形每一块与流域区域相交后的数据
                if (lyIntersection.overlaps(geo)) {
                    geo = lyIntersection.intersection(geo);
                }
                // 计算权重
                double blockArea = geo.getArea();
                // 相交后的区域面积 / 流域面积
                double blockRate = blockArea / totalArea;
//            BigDecimal blockRate = new BigDecimal(blockArea).divide(new BigDecimal(totalArea),3,BigDecimal.ROUND_HALF_UP);
                meanMap.put(xyDto, blockRate);
            }
            long end = System.currentTimeMillis() - middle;
            System.out.println("计算区域均值：" + end);
        }
        return meanMap;
    }


    /**
     * 计算出每个点位的权重
     *
     * @param geojson   流域/断面geojson
     * @param xyDrpList 经纬度降雨数据
     * @return
     * @throws IOException
     */
    public Map<Coordinate, Double> voronoiParse(String geojson, List<XYDrpDto> xyDrpList) throws IOException {
        long start = System.currentTimeMillis();
        SimpleFeatureCollection featureCollection = GeoJSONUtil.readGeoJsonByString(geojson);
        SimpleFeatureIterator featureIterator = featureCollection.features();
        ReferencedEnvelope bounds = featureCollection.getBounds();

        VoronoiDiagramBuilder voronoiDiagramBuilder = new VoronoiDiagramBuilder();
        Envelope clipEnvelpoe = new Envelope();
        clipEnvelpoe.init(bounds);
        List<Coordinate> coords = new ArrayList<>();
        List<XYDrpDto> filterDrpList = new ArrayList<>();
        int z = 0;
        // 筛选出在流域范围内的点位，不在范围内的抛弃
        for (XYDrpDto xyDrpDto : xyDrpList) {
            Double x = xyDrpDto.getX();
            Double y = xyDrpDto.getY();
            Coordinate coord = new Coordinate(x, y, z++);
            // 判断点位是否在边界内，在的话就保留，不在抛弃
            if (bounds.contains(x, y)) {
                if (!coords.contains(coord)) {
                    coords.add(coord);
                }
                filterDrpList.add(xyDrpDto);
            }
        }
        voronoiDiagramBuilder.setSites(coords);
        voronoiDiagramBuilder.setClipEnvelope(clipEnvelpoe);
        Geometry geom = voronoiDiagramBuilder.getDiagram(JTSFactoryFinder.getGeometryFactory());
        long middle = System.currentTimeMillis() - start;
        System.out.println("泰森多边形绘制：" + middle);

        Map<Coordinate, Double> meanMap = new HashMap<>();
        while (featureIterator.hasNext()) {
            Feature feature = (Feature) featureIterator.next();
            Geometry lyGeometry = (Geometry) feature.getProperty(
                    "geometry").getValue();
            double totalArea = lyGeometry.getArea();
            // 避免自相交出错
            Geometry lyIntersection = lyGeometry.intersection(lyGeometry);
            for (int i = 0; i < geom.getNumGeometries(); i++) {
                Geometry geo = geom.getGeometryN(i);
                Coordinate point = (Coordinate) geo.getUserData();
                // 分割处理，取泰森多边形每一块与流域区域相交后的数据
                if (lyIntersection.overlaps(geo)) {
                    geo = lyIntersection.intersection(geo);
                }
                // 计算权重
                double blockArea = geo.getArea();
                double blockRate = blockArea / totalArea;
                meanMap.put(point, blockRate);
            }
            break;
        }
        long end = System.currentTimeMillis() - middle;
        System.out.println("计算区域均值：" + end);
        return meanMap;
    }

    /**
     * 得到流域、断面均值
     *
     * @param coordinateRatio 权重集合
     * @param xyDrpList       经纬度降雨点列表
     * @return
     */
    public Map<Coordinate, TmMeanDto> getMean(Map<Coordinate, Double> coordinateRatio, List<XYDrpDto> xyDrpList) {
        int z = 0;
        Map<Coordinate, TmMeanDto> meanMap = new HashMap<>();
        for (XYDrpDto xyDrpDto : xyDrpList) {
            Double x = xyDrpDto.getX();
            Double y = xyDrpDto.getY();
            Double drp = xyDrpDto.getDrp();
            String tm = xyDrpDto.getTm();
            Coordinate coord = new Coordinate(x, y, z++);

            Double blockRate = coordinateRatio.get(coord);
            if (null == drp || null == blockRate) {
                continue;
            }
            //加权平均
            double blockMean = drp * blockRate;
            double mean = 0;
            TmMeanDto exist = meanMap.get(coord);
            if (null != exist) {
                mean = blockMean;
            } else {
                mean += blockMean;
            }
            TmMeanDto tmMeanDto = new TmMeanDto();
            tmMeanDto.setTm(tm);
            tmMeanDto.setMean(mean);
            meanMap.put(coord, tmMeanDto);
        }
        return meanMap;
    }

    /**
     * 测试
     *
     * @param args
     * @throws IOException
     */
    public static void main(String[] args) throws IOException, FactoryException {
        List<XYDrpDto> xyDrpList = new ArrayList<>();
        XYDrpDto xyDrpDto = new XYDrpDto();
        xyDrpDto.setY(105.3911670);
        xyDrpDto.setY(30.8907780);
        xyDrpDto.setTm("2022-03-29 01:00:00");
        xyDrpDto.setDrp(3d);
        xyDrpList.add(xyDrpDto);
        xyDrpDto = new XYDrpDto();
        xyDrpDto.setX(105.2757614);
        xyDrpDto.setY(30.95129745);
        xyDrpDto.setTm("2022-03-29 01:00:00");
        xyDrpDto.setDrp(0.2d);
        xyDrpList.add(xyDrpDto);
        xyDrpDto = new XYDrpDto();
        xyDrpDto.setX(105.573889);
        xyDrpDto.setY(30.508333);
        xyDrpDto.setTm("2022-03-29 01:00:00");
        xyDrpDto.setDrp(1d);
        xyDrpList.add(xyDrpDto);
        xyDrpDto = new XYDrpDto();
        xyDrpDto.setX(105.523610133);
        xyDrpDto.setY(30.560588268);
        xyDrpDto.setTm("2022-03-29 02:00:00");
        xyDrpDto.setDrp(3.1d);
        xyDrpList.add(xyDrpDto);
        xyDrpDto = new XYDrpDto();
        xyDrpDto.setX(105.2757614);
        xyDrpDto.setY(30.95129745);
        xyDrpDto.setTm("2022-03-29 02:00:00");
        xyDrpDto.setDrp(0.5d);
        xyDrpList.add(xyDrpDto);
        xyDrpDto = new XYDrpDto();
        xyDrpDto.setX(105.573889);
        xyDrpDto.setY(30.508333);
        xyDrpDto.setTm("2022-03-29 02:00:00");
        xyDrpDto.setDrp(2d);
        xyDrpList.add(xyDrpDto);
        long start = System.currentTimeMillis();
        tsdbx.test(xyDrpList);
        System.out.println("共耗时" + (System.currentTimeMillis() - start) + "ms");
    }
}
