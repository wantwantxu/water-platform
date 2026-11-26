package com.bixww.geosuite.service;

import com.bixww.geosuite.config.ShpProperties;
import org.geotools.api.data.DataStore;
import org.geotools.api.data.DataStoreFinder;
import org.geotools.api.data.FeatureSource;
import org.geotools.api.feature.simple.SimpleFeature;
import org.geotools.api.feature.simple.SimpleFeatureType;
import org.geotools.feature.FeatureCollection;
import org.geotools.feature.FeatureIterator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;

@Service
public class ShpLoaderService {

    @Autowired
    private ResourceLoader resourceLoader;

    @Autowired
    private ShpProperties shpProperties;

    public FeatureCollection<SimpleFeatureType, SimpleFeature> loadDefaultShp() throws IOException {
        String defaultType = shpProperties.getDefaultType();
        if (defaultType == null || defaultType.isEmpty()) {
            throw new IllegalArgumentException("配置文件中未设置默认type（contour.default-type）");
        }

        if (!shpProperties.getSupportNamesList().contains(defaultType)) {
            throw new IllegalArgumentException("默认type不支持: " + defaultType + "，请检查配置文件");
        }

        String resourcePath = shpProperties.getBasePath() + defaultType + "/" + shpProperties.getFileName();
        Resource resource = resourceLoader.getResource(resourcePath);
        if (!resource.exists()) {
            throw new IOException("shape文件不存在: " + resourcePath);
        }

        URL shpUrl = resource.getURL();
        Map<String, Object> params = new HashMap<>();
        params.put("url", shpUrl);
        params.put("create spatial index", false);

        DataStore dataStore = DataStoreFinder.getDataStore(params);
        if (dataStore == null) {
            throw new IOException("无法加载shape文件，请检查文件格式: " + resourcePath);
        }

        String typeName = dataStore.getTypeNames()[0];
        FeatureSource<SimpleFeatureType, SimpleFeature> featureSource = dataStore.getFeatureSource(typeName);
        return featureSource.getFeatures();
    }

    public void printFeatures(FeatureCollection<SimpleFeatureType, SimpleFeature> features) {
        try (FeatureIterator<SimpleFeature> iterator = features.features()) {
            while (iterator.hasNext()) {
                SimpleFeature feature = iterator.next();
                System.out.println("要素ID: " + feature.getID() + "，属性: " + feature.getAttributes());
            }
        }
    }
}
