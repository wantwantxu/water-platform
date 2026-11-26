package com.bixww.geosuite.service.impl;

import com.bixww.geosuite.service.ContourService;
import com.bixww.geosuite.service.ShpLoaderService;
import com.bixww.geosuite.utils.StationEquiSurface;
import com.bixww.sl.query.StationTypeRainfallQuery;
import com.bixww.stats.dto.StationRainDto;
import com.bixww.stats.service.RainfallStatsService;
import org.geotools.api.feature.simple.SimpleFeature;
import org.geotools.api.feature.simple.SimpleFeatureType;
import org.geotools.feature.FeatureCollection;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ContourServiceImpl implements ContourService {

    private final Logger log = LoggerFactory.getLogger(ContourServiceImpl.class);

    @Autowired
    private ShpLoaderService shpLoaderService;
    @Autowired
    private RainfallStatsService rainfallStatsService;

    @Override
    public String getGeoJson(StationTypeRainfallQuery query) {
        List<StationRainDto> list = rainfallStatsService.listCumulativeRainByStation(query);
        double[][] tranData = getTrainData(list);

        double[] dataInterval = new double[]{0, 0.1, 9.9, 24.9, 49.9, 99.9, 249.9, 499.9, 3000};
        int[] size = new int[]{300, 300};
        StationEquiSurface equiSurface = new StationEquiSurface();
        try {
            FeatureCollection<SimpleFeatureType, SimpleFeature> features = shpLoaderService.loadDefaultShp();
            return equiSurface.calEquiSurface(tranData, dataInterval, size, features, true);
        } catch (Exception e) {
            log.error("生成实测等值面出错！", e);
        }
        return null;
    }

    private double[][] getTrainData(List<StationRainDto> dataList) {
        int size = dataList.size();
        double[][] trainData = new double[size][3];
        double[] xData = new double[size];
        double[] yData = new double[size];
        double[] rainData = new double[size];
        int i = 0;
        for (StationRainDto stationRainDto : dataList) {
            Double rain = stationRainDto.getRain();
            Double x = stationRainDto.getLgtd();
            Double y = stationRainDto.getLttd();
            if (x == null || y == null) {
                continue;
            }
            if (rain == null) {
                rain = 0.0;
            }
            xData[i] = x;
            yData[i] = y;
            rainData[i] = rain;
            i++;
        }
        trainData[0] = xData;
        trainData[1] = yData;
        trainData[2] = rainData;
        return trainData;
    }
}
