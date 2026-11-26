package com.bixww.geosuite.utils;

import org.geotools.api.data.DataStore;
import org.geotools.api.data.DataStoreFinder;
import org.geotools.api.data.FeatureSource;
import org.geotools.api.feature.simple.SimpleFeature;
import org.geotools.api.feature.simple.SimpleFeatureType;
import org.geotools.feature.FeatureCollection;
import org.geotools.feature.FeatureIterator;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class ShapefileLoaderUtil {

    /**
     * 加载Shapefile文件并返回FeatureCollection
     * @param shapefilePath Shapefile文件路径（如：D:/data/cities.shp）
     * @return FeatureCollection对象
     * @throws IOException 当文件不存在或读取失败时抛出
     */
    public static FeatureCollection<SimpleFeatureType, SimpleFeature> loadShapefile(String shapefilePath) throws IOException {
        // 验证文件是否存在
        File shapeFile = new File(shapefilePath);
        if (!shapeFile.exists()) {
            throw new IOException("Shapefile文件不存在: " + shapefilePath);
        }

        // 设置连接参数
        Map<String, Object> params = new HashMap<>();
        params.put("url", shapeFile.toURI().toURL());
        params.put("create spatial index", false);

        // 获取DataStore
        DataStore dataStore = DataStoreFinder.getDataStore(params);
        if (dataStore == null) {
            throw new IOException("无法创建DataStore，检查文件是否为有效的Shapefile");
        }

        // 获取要素源（默认使用第一个要素类型名称）
        String typeName = dataStore.getTypeNames()[0];
        FeatureSource<SimpleFeatureType, SimpleFeature> featureSource = dataStore.getFeatureSource(typeName);

        // 获取要素集合
        FeatureCollection<SimpleFeatureType, SimpleFeature> featureCollection = featureSource.getFeatures();
        
        // 注意：这里不要关闭dataStore，否则featureCollection会无法使用
        // 建议在使用完featureCollection后关闭dataStore
        
        return featureCollection;
    }

    // 使用示例
    public static void main(String[] args) {
        String shapefilePath = "./sample-data/shp/boundary.shp";
        
        try {
            FeatureCollection<SimpleFeatureType, SimpleFeature> features = loadShapefile(shapefilePath);
            System.out.println("成功加载要素数量: " + features.size());
            
            // 遍历要素示例
            try (FeatureIterator<SimpleFeature> iterator = features.features()) {
                while (iterator.hasNext()) {
                    SimpleFeature feature = iterator.next();
                    // 获取要素属性（示例：获取名称属性）
                    Object name = feature.getAttribute("NAME");
                    // 获取几何对象
                    Object geometry = feature.getDefaultGeometry();
                    System.out.println("要素名称: " + name + ", 几何类型: " + geometry.getClass().getSimpleName());
                }
            }
            
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
