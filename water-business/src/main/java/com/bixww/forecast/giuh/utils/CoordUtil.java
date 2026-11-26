package com.bixww.forecast.giuh.utils;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.Point;
import org.locationtech.jts.geom.Polygon;
import org.locationtech.jts.io.ParseException;
import org.locationtech.jts.io.WKTReader;

import java.util.ArrayList;
import java.util.List;

/**
 * @author xy
 * @date 2024/6/24 下午5:09
 */
public class CoordUtil {
    public static boolean isRiverScope(Double x, Double y, List<String> fujianPolygonWKTs) {
        // 假设这是涪江流域的多边形数据（示例）
        try {
            for (String fujianPolygonWKT : fujianPolygonWKTs) {
                WKTReader reader = new WKTReader();
                GeometryFactory geometryFactory = new GeometryFactory();
                Polygon fujianPolygon = (Polygon) reader.read(fujianPolygonWKT);
                // 假设这是要检查的点
                Coordinate pointCoordinate = new Coordinate(x, y);
                Point point = geometryFactory.createPoint(pointCoordinate);
                // 判断点是否在涪江流域多边形内
//                boolean isPointInFujian = fujianPolygon.contains(point);
                boolean isPointInFujian = fujianPolygon.contains(point) || fujianPolygon.intersects(point);
                if (isPointInFujian) {
                    return isPointInFujian;
                }
            }
        } catch (ParseException e) {
            e.printStackTrace();
        }
        return false;
    }

    public static List<String> getWKT(String geoJson) {
        List<String> list = new ArrayList<>();
        try {
            ObjectMapper objectMapper = new ObjectMapper();
            JsonNode rootNode = objectMapper.readTree(geoJson);
//            JsonNode featuresNode = rootNode.path("features");
            // 检查featuresNode是否是数组并且至少有一个元素
            if (rootNode.isArray() && rootNode.size() > 0) {
                JsonNode featureNode = rootNode.get(0);
                JsonNode geometryNode = featureNode.path("geometry");
                JsonNode coordinatesNode = geometryNode.path("coordinates"); // 取外层多边形坐标
                for (JsonNode jsonNode : coordinatesNode) {
                    list.add(buildPolygonString(jsonNode.get(0)));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    private static String buildPolygonString(JsonNode coordinatesNode) {
        StringBuffer stringBuffer = new StringBuffer();
        stringBuffer.append("POLYGON((");
        boolean first = true;
        for (JsonNode coordPair : coordinatesNode) {
            if (!first) {
                stringBuffer.append(", ");
            }
            double longitude = coordPair.get(0).asDouble();
            double latitude = coordPair.get(1).asDouble();
            stringBuffer.append(String.format("%.6f %.6f", longitude, latitude));
            first = false;
        }
        // 确保多边形是闭合的，即最后一个点与第一个点相同
        stringBuffer.append(", ");
        JsonNode firstCoord = coordinatesNode.get(0);
        stringBuffer.append(String.format("%.6f %.6f", firstCoord.get(0).asDouble(), firstCoord.get(1).asDouble()));
        stringBuffer.append("))");
        return stringBuffer.toString();
    }

}
