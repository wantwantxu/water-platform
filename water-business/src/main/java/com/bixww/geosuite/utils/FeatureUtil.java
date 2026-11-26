package com.bixww.geosuite.utils;

import com.bixww.xcommon.util.CollectionUtils;
import org.geotools.data.DataUtilities;
import org.geotools.feature.DefaultFeatureCollection;
import org.geotools.feature.FeatureCollection;
import org.geotools.feature.SchemaException;
import org.geotools.feature.simple.SimpleFeatureBuilder;
import org.geotools.geojson.geom.GeometryJSON;
import org.geotools.geometry.jts.JTS;
import org.geotools.geometry.jts.JTSFactoryFinder;
import org.geotools.referencing.CRS;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.Geometry;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.Point;
import org.geotools.api.feature.simple.SimpleFeature;
import org.geotools.api.feature.simple.SimpleFeatureType;
import org.geotools.api.referencing.FactoryException;
import org.geotools.api.referencing.crs.CoordinateReferenceSystem;
import org.geotools.api.referencing.operation.MathTransform;
import org.geotools.api.referencing.operation.TransformException;

import java.io.IOException;
import java.io.StringWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class FeatureUtil {
    private static GeometryFactory geometryFactory = JTSFactoryFinder.getGeometryFactory( null );
    private static final String[] GEO_TYPE = new String[]{"Geometry", "Point", "LineString", "Polygon", "MultiPoint", "MultiLineString", "MultiPolygon", "GeometryCollection"};


    public static FeatureCollection creatFeatureCollection(String typeName, String typeSpec, List<Map<String, Object>> values) throws SchemaException {
        SimpleFeatureType type = DataUtilities.createType(typeName, typeSpec);
        SimpleFeatureBuilder featureBuilder = new SimpleFeatureBuilder(type);
        DefaultFeatureCollection collection = new DefaultFeatureCollection();
        for (Map feat: values) {
            featureBuilder.reset();
            featureBuilder.add(feat.get("the_geom"));
            featureBuilder.add(feat.get("value"));
            SimpleFeature feature = featureBuilder.buildFeature(null);
            collection.add(feature);
        }
        return collection;
    }


    public static FeatureCollection createPoint(List<double[]> xyList, Map<String, Object> map) throws SchemaException {
        DefaultFeatureCollection collection = new DefaultFeatureCollection();
        for(double[] xy : xyList){
            double x = xy[0];
            double y = xy[1];
            Point point = geometryFactory.createPoint(new Coordinate(x, y));
            StringBuilder typSpec = new StringBuilder("the_geom:Point:srid=4326");
            if(!CollectionUtils.isEmpty(map)){
                typSpec.append(",");
                typSpec.append(getFeatureTypeSpec(map));
            }
            SimpleFeatureType type = DataUtilities.createType("Point", typSpec.toString());
            SimpleFeatureBuilder featureBuilder = new SimpleFeatureBuilder(type);
            featureBuilder.add(point);
            if(null != map){
                for (Map.Entry<String, Object> entry : map.entrySet()) {
                    featureBuilder.add(entry.getValue());
                }
            }
            SimpleFeature feature = featureBuilder.buildFeature(null);
            collection.add(feature);
        }
        return collection;
    }

    public static Double getArea(Geometry geometry) throws FactoryException, TransformException {
        // 定义源坐标系（例如 WGS84）
        CoordinateReferenceSystem sourceCRS = CRS.decode("EPSG:4326");
        // 定义目标投影坐标系（例如 UTM 分区 50N）
        CoordinateReferenceSystem targetCRS = CRS.decode("EPSG:32650");

        // 创建坐标转换对象
        MathTransform transform = CRS.findMathTransform(sourceCRS, targetCRS, true);

        // 转换 Geometry 对象到目标投影坐标系
        Geometry transformedGeometry = JTS.transform(geometry, transform);

        // 计算转换后 Geometry 的面积
        double area = transformedGeometry.getArea();
        System.out.println("投影坐标系下的面积: " + area + " 平方米");
        return area;
    }

    public static String convertGeometryToGeoJSON(Geometry geometry) {
        GeometryJSON geometryJSON = new GeometryJSON();
        StringWriter writer = new StringWriter();
        try {
            geometryJSON.write(geometry, writer);
        } catch (IOException e) {
            e.printStackTrace();
        }
        return writer.toString();
    }

    public static String getFeatureTypeSpec(Map<String, Object> map){
        List<String> list = new ArrayList<>();
        for (Map.Entry<String, Object> entry : map.entrySet()) {
            String key = entry.getKey();
            Object val = entry.getValue();
            String typeSpec = "java.lang.String";
            if(null != val){
                typeSpec = key+":"+val.getClass().getName();
            }
            list.add(typeSpec);
        }
        return CollectionUtils.join(list, ",");
    }


}
