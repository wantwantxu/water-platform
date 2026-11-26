package com.bixww.forecast.objects.service.impl;

import cn.hutool.json.JSONUtil;
import com.bixww.forecast.objects.dto.FcstObjectsBoundaryDto;
import com.bixww.forecast.objects.dto.FcstPlanRelStationDto;
import com.bixww.forecast.objects.mapper.SsFcstObjectsBoundaryMapper;
import com.bixww.forecast.objects.model.SsFcstObjectsBoundary;
import com.bixww.forecast.objects.model.SsFcstPlanRelStation;
import com.bixww.forecast.objects.service.SsFcstObjectsBoundaryService;
import com.bixww.forecast.objects.service.SsFcstObjectsService;
import com.bixww.forecast.objects.service.SsFcstPlanRelStationService;
import com.bixww.sl.conf.Sttp;
import com.bixww.sl.model.StStbprpB;
import com.bixww.sl.query.StationQuery;
import com.bixww.sl.service.StStbprpBService;
import com.bixww.xcommon.util.CollectionUtils;
import org.geotools.geojson.feature.FeatureJSON;
import org.geotools.geojson.geom.GeometryJSON;
import org.geotools.referencing.GeodeticCalculator;
import org.geotools.referencing.crs.DefaultGeographicCRS;
import org.locationtech.jts.geom.*;
import org.geotools.api.feature.simple.SimpleFeature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class SsFcstObjectsBoundaryServiceImpl implements SsFcstObjectsBoundaryService {
    private static final Logger LOGGER = LoggerFactory.getLogger(SsFcstObjectsBoundaryServiceImpl.class);
    @Autowired
    private StStbprpBService stbprpBService;
    @Autowired
    private SsFcstObjectsService riverBasinService;
    @Autowired
    private SsFcstObjectsBoundaryMapper ssFcstObjectsBoundaryMapper;
    @Autowired
    private SsFcstPlanRelStationService ssFcstPlanRelStationService;

    @Override
    public List<SsFcstObjectsBoundary> list() {
        return list(null);
    }

    @Override
    public List<SsFcstObjectsBoundary> list(String objectsId) {
        return ssFcstObjectsBoundaryMapper.list(objectsId);
    }

    /**
     * 当geo范围内没有关联的测站时，调用此方法，查找geo最近的监测站点
     *
     * @param ssFcstObjectsBoundaryList
     * @return
     * @throws IOException
     */
    public List<FcstObjectsBoundaryDto> saveRelNearStcd(List<SsFcstObjectsBoundary> ssFcstObjectsBoundaryList) throws IOException {
        StationQuery stationQuery = new StationQuery();
        stationQuery.setSttpList(Sttp.rainfallStations());
        List<StStbprpB> list = stbprpBService.list(stationQuery);

        Map<String, FcstObjectsBoundaryDto> map = new HashMap<>();
        for (SsFcstObjectsBoundary ssFcstObjectsBoundary : ssFcstObjectsBoundaryList) {
            String objectsId = ssFcstObjectsBoundary.getObjectsId();
            String geo = ssFcstObjectsBoundary.getGeom();
            FeatureJSON fjson_15 = new FeatureJSON(new GeometryJSON(15));
            SimpleFeature simpleFeature = fjson_15.readFeature(geo);
            /*SimpleFeatureCollection featureCollection = GeoJSONUtil.readGeoJsonByString(geo);
            ReferencedEnvelope bounds = featureCollection.getBounds();*/
            Polygon p = (Polygon) simpleFeature.getDefaultGeometry();

            // 84坐标系构造GeodeticCalculator
            GeodeticCalculator geodeticCalculator = new GeodeticCalculator(DefaultGeographicCRS.WGS84);
            double x = p.getInteriorPoint().getX();
            double y = p.getInteriorPoint().getY();
            // 起点经纬度
            geodeticCalculator.setStartingGeographicPoint(x, y);
            double minDistance = 0;
            StStbprpB nearStcd = null;
            for (StStbprpB stStbprpB : list) {
                String stcd = stStbprpB.getStcd();
                Double lgtd = stStbprpB.getLgtd();
                Double lttd = stStbprpB.getLttd();
                // 末点经纬度
                geodeticCalculator.setDestinationGeographicPoint(lgtd, lttd);
                // 计算距离，单位：米
                double distance = geodeticCalculator.getOrthodromicDistance();
                LOGGER.info("======== stcd: " + stcd + "======= distance: " + distance);
                if (minDistance == 0 || minDistance > distance) {
                    minDistance = distance;
                    nearStcd = stStbprpB;
                }
            }
            if (minDistance > 0) {
                List<SsFcstPlanRelStation> ssFcstPlanRelStationList = ssFcstPlanRelStationService.list(objectsId, nearStcd.getStcd());
                if (CollectionUtils.isEmpty(ssFcstPlanRelStationList)) {
                    FcstPlanRelStationDto fcstPlanRelStationDto = new FcstPlanRelStationDto();
                    fcstPlanRelStationDto.setObjectsId(objectsId);
                    fcstPlanRelStationDto.setStcd(nearStcd.getStcd());
                    fcstPlanRelStationDto.setSttp(nearStcd.getSttp());
                    ssFcstPlanRelStationService.save(fcstPlanRelStationDto);
                }

                FcstObjectsBoundaryDto fcstObjectsBoundaryDto = new FcstObjectsBoundaryDto();
                fcstObjectsBoundaryDto.setObjectsId(objectsId);
                fcstObjectsBoundaryDto.setGeo(geo);
                List<StStbprpB> relStcdList = fcstObjectsBoundaryDto.getRelStcdList();
                if (CollectionUtils.isEmpty(relStcdList)) {
                    relStcdList = new ArrayList<>();
                }
                relStcdList.add(nearStcd);
                fcstObjectsBoundaryDto.setRelStcdList(relStcdList);
                LOGGER.info("====== found nearStation ====== riverbasin ：" + JSONUtil.toJsonStr(fcstObjectsBoundaryDto));
                map.put(objectsId, fcstObjectsBoundaryDto);
            }
        }
        return new ArrayList<>(map.values());
    }
}
