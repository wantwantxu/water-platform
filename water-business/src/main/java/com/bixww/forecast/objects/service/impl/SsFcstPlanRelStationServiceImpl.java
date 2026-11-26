package com.bixww.forecast.objects.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.bixww.forecast.giuh.utils.GeoMeanUtil;
import com.bixww.forecast.objects.dao.SsFcstPlanRelStationDao;
import com.bixww.forecast.objects.dto.*;
import com.bixww.forecast.objects.mapper.SsFcstPlanMapper;
import com.bixww.forecast.objects.mapper.SsFcstPlanRelStationMapper;
import com.bixww.forecast.objects.model.SsFcstPlan;
import com.bixww.forecast.objects.model.SsFcstPlanRelStation;
import com.bixww.forecast.objects.model.SsFcstObjectsBoundary;
import com.bixww.forecast.objects.query.AddPlanRelStationQuery;
import com.bixww.forecast.objects.service.SsFcstPlanRelStationService;
import com.bixww.geosuite.utils.GeoJSONUtil;
import com.bixww.sl.conf.Sttp;
import com.bixww.sl.model.StStbprpB;
import com.bixww.sl.query.StationQuery;
import com.bixww.sl.service.StStbprpBService;
import com.bixww.sl.vo.StStbprpBVo;
import com.bixww.xcommon.util.CollectionUtils;
import com.bixww.xcommon.util.StringUtils;
import org.geotools.data.simple.SimpleFeatureCollection;
import org.geotools.geojson.feature.FeatureJSON;
import org.geotools.geojson.geom.GeometryJSON;
import org.geotools.geometry.jts.JTSFactoryFinder;
import org.geotools.geometry.jts.ReferencedEnvelope;
import org.geotools.referencing.GeodeticCalculator;
import org.geotools.referencing.crs.DefaultGeographicCRS;
import org.locationtech.jts.geom.*;
import org.geotools.api.feature.simple.SimpleFeature;
import org.geotools.api.referencing.FactoryException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class SsFcstPlanRelStationServiceImpl implements SsFcstPlanRelStationService {
    @Autowired
    private SsFcstPlanRelStationMapper mapper;
    @Autowired
    private SsFcstPlanRelStationDao dao;
    @Autowired
    private SsFcstPlanMapper ssFcstPlanMapper;
    @Autowired
    private StStbprpBService stbprpBService;

    @Override
    public int save(AddPlanRelStationQuery addPlanRelStationQuery) {

        String planName = addPlanRelStationQuery.getPlanName();
        Integer modelId = addPlanRelStationQuery.getModelId();
        String objectsId = addPlanRelStationQuery.getObjectsId();
        List<StStbprpBVo> list = addPlanRelStationQuery.getStationList();

        SsFcstPlan ssFcstPlan = new SsFcstPlan();
        ssFcstPlan.setName(planName);
        ssFcstPlan.setObjectsId(objectsId);
        ssFcstPlanMapper.insert(ssFcstPlan);

        SsFcstPlanRelStation ssFcstPlanRelStation = new SsFcstPlanRelStation();
        ssFcstPlanRelStation.setObjectsId(objectsId);
        ssFcstPlanRelStation.setPlanId(ssFcstPlanRelStation.getPlanId());
        ssFcstPlanRelStation.setModelId(modelId);
        for(StStbprpBVo stStbprpBVo : list){
            ssFcstPlanRelStation.setStcd(stStbprpBVo.getStcd());
            ssFcstPlanRelStation.setStnm(stStbprpBVo.getStnm());
            ssFcstPlanRelStation.setSttp(stStbprpBVo.getSttp());
        }
        return 0;
    }

    @Override
    @Transactional
    public int save(List<SsFcstPlanRelStation> ssStationList) {
        int result = 0;
        for(SsFcstPlanRelStation ssFcstPlanRelStation: ssStationList) {
            result += mapper.insert(ssFcstPlanRelStation);
        }
        return result;
    }

    @Override
    public int delete(FcstPlanRelStationUniqueKey fcstPlanRelStationUniqueKey) {
        String objectsId = fcstPlanRelStationUniqueKey.getObjectsId();
        Integer planId = fcstPlanRelStationUniqueKey.getPlanId();
        Integer modelId = fcstPlanRelStationUniqueKey.getModelId();
        return mapper.delete(new QueryWrapper<SsFcstPlanRelStation>().eq("objects_id", objectsId).eq("plan_id", planId).eq("model_id", modelId));
    }

    @Override
    public int save(FcstPlanRelStationDto fcstPlanRelStationDto) {
        SsFcstPlanRelStation ssFcstPlanRelStation = new SsFcstPlanRelStation();
        BeanUtil.copyProperties(fcstPlanRelStationDto, ssFcstPlanRelStation);
        return mapper.insert(ssFcstPlanRelStation);
    }

    @Override
    public int save(FcstPlanRelStationUniqueKey fcstPlanRelStationUniqueKey, List<FcstPlanRelStationDto> list) {
        String objectsId = fcstPlanRelStationUniqueKey.getObjectsId();
        Integer planId = fcstPlanRelStationUniqueKey.getPlanId();
        Integer modelId = fcstPlanRelStationUniqueKey.getModelId();
        return dao.batchInsert(objectsId, planId, modelId, list);
    }


    public List<FcstObjectsBoundaryDto> getRelStcd(List<SsFcstObjectsBoundary> ssFcstObjectsBoundaryList) throws IOException, FactoryException {
        StationQuery stationQuery = new StationQuery();
        stationQuery.setSttpList(Sttp.rainfallStations());
        List<StStbprpB> list = stbprpBService.list(stationQuery);

        Map<String, FcstObjectsBoundaryDto> map = new HashMap<>();
        for (SsFcstObjectsBoundary ssFcstObjectsBoundary : ssFcstObjectsBoundaryList) {
            String objectsId = ssFcstObjectsBoundary.getObjectsId();
            String geo = ssFcstObjectsBoundary.getGeom();
            Object json = JSON.parse(geo);
            if (json instanceof JSONArray) {
                JSONArray jsonArray = (JSONArray) json;
                for (Object o : jsonArray) {
                    JSONObject jsonObject = (JSONObject) o;
                    processJsonObject(jsonObject, geo, objectsId, list, map);
                }
            } else if (json instanceof JSONObject) {
                JSONObject jsonObject = (JSONObject) json;
                processJsonObject(jsonObject, geo, objectsId, list, map);
            }
        }
        return new ArrayList<>(map.values());
    }

    /**
     * 得到范围内测站信息
     * @param jsonObject
     * @param geo
     * @param objectsId
     * @param list
     * @param map
     */
    private void processJsonObject(JSONObject jsonObject, String geo, String objectsId, List<StStbprpB> list, Map<String, FcstObjectsBoundaryDto> map) {
        GeometryFactory geometryFactory = JTSFactoryFinder.getGeometryFactory();
        FeatureJSON fjson_15 = new FeatureJSON(new GeometryJSON(15));
        try {
            SimpleFeature simpleFeature = fjson_15.readFeature(jsonObject.toJSONString());
            Geometry geometry = (Geometry) simpleFeature.getDefaultGeometry();
            SimpleFeatureCollection featureCollection = GeoJSONUtil.readGeoJsonByString(geo);
            ReferencedEnvelope bounds = featureCollection.getBounds();
            if (geometry instanceof Polygon || geometry instanceof MultiPolygon) {
                for (StStbprpB stStbprpB : list) {
                    String stcd = stStbprpB.getStcd();
                    String stnm = stStbprpB.getStnm();
                    Double lgtd = stStbprpB.getLgtd();
                    Double lttd = stStbprpB.getLttd();
                    String sttp = stStbprpB.getSttp();
                    if (lgtd == null || lttd == null) {
                        continue;
                    }
                    Point point = geometryFactory.createPoint(new Coordinate(lgtd, lttd));
                    if (geometry.contains(point)) {
                        List<SsFcstPlanRelStation> sectionStcdList = mapper.list(objectsId, stcd);
                        if (CollectionUtils.isEmpty(sectionStcdList)) {
                            FcstPlanRelStationDto fcstPlanRelStationDto = new FcstPlanRelStationDto();
                            fcstPlanRelStationDto.setObjectsId(objectsId);
                            fcstPlanRelStationDto.setStcd(stcd);
                            fcstPlanRelStationDto.setStnm(stnm);
                            fcstPlanRelStationDto.setSttp(sttp);
                            this.save(fcstPlanRelStationDto);
                        }
                        // 创建树形结构
                        FcstObjectsBoundaryDto fcstObjectsBoundaryDto = map.get(objectsId);
                        if (fcstObjectsBoundaryDto == null) {
                            fcstObjectsBoundaryDto = new FcstObjectsBoundaryDto();
                            fcstObjectsBoundaryDto.setObjectsId(objectsId);
                            fcstObjectsBoundaryDto.setGeo(geo);
                        }
                        List<StStbprpB> relStcdList = fcstObjectsBoundaryDto.getRelStcdList();
                        if (CollectionUtils.isEmpty(relStcdList)) {
                            relStcdList = new ArrayList<>();
                        }
                        relStcdList.add(stStbprpB);
                        fcstObjectsBoundaryDto.setRelStcdList(relStcdList);
                        map.put(objectsId, fcstObjectsBoundaryDto);
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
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
                if (minDistance == 0 || minDistance > distance) {
                    minDistance = distance;
                    nearStcd = stStbprpB;
                }
            }
            if (minDistance > 0) {
                List<SsFcstPlanRelStation> sectionStcdList = list(objectsId, nearStcd.getStcd());
                if (CollectionUtils.isEmpty(sectionStcdList)) {
                    FcstPlanRelStationDto sectionStcdDto = new FcstPlanRelStationDto();
                    sectionStcdDto.setObjectsId(objectsId);
                    sectionStcdDto.setStcd(nearStcd.getStcd());
                    save(sectionStcdDto);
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
                map.put(objectsId, fcstObjectsBoundaryDto);
            }
        }
        return new ArrayList<>(map.values());
    }

    @Override
    @Transactional
    public int saveAll(List<SsFcstObjectsBoundary> list) throws IOException, FactoryException {
        List<FcstObjectsBoundaryDto> fcstObjectsBoundaryDtoList = getRelStcd(list);
        return updateWeight(fcstObjectsBoundaryDtoList);
    }

    @Override
    public List<SsFcstPlanRelStation> list(String hygroId, String stcd) {
        List<SsFcstPlanRelStation> list = mapper.list(hygroId, stcd);
        return list;
    }

    @Override
    public List<SsFcstPlanRelStation> list(String objectsId) {
        List<SsFcstPlanRelStation> list = mapper.list(objectsId);
        return list;
    }

    @Override
    public List<FcstPlanRelStationDto> listRelStcd(String objectsId, Integer modelId) {
        return dao.listRelStcd(objectsId, modelId);
    }

    @Override
    public List<FcstObjectsRelStcdMeanDto> listDrp(String hygroId, String stm, String etm) {
        return dao.listDrp(hygroId, stm, etm);
    }


    /**
     * 计算权重（不做数据库操作）
     */
    public List<SsFcstPlanRelStation> calculateWeight(List<FcstObjectsBoundaryDto> fcstObjectsBoundaryDtoList) throws IOException {
        List<SsFcstPlanRelStation> result = new ArrayList<>();
        GeoMeanUtil geoMeanUtil = new GeoMeanUtil();

        for (FcstObjectsBoundaryDto fcstObjectsBoundaryDto : fcstObjectsBoundaryDtoList) {
            String objectsId = fcstObjectsBoundaryDto.getObjectsId();
            String geo = fcstObjectsBoundaryDto.getGeo();
            List<StStbprpB> relStcdList = fcstObjectsBoundaryDto.getRelStcdList();

            if (CollectionUtils.isEmpty(relStcdList)) {
                continue;
            }

            // ✅ 直接用 relStcdList 构造 SsFcstPlanRelStation
            List<SsFcstPlanRelStation> ssFcstPlanRelStationList = new ArrayList<>();
            for (StStbprpB st : relStcdList) {
                SsFcstPlanRelStation rel = new SsFcstPlanRelStation();
                rel.setObjectsId(objectsId);
                rel.setStcd(st.getStcd());
                rel.setStnm(st.getStnm());
                ssFcstPlanRelStationList.add(rel);
            }

            int size = relStcdList.size();
            if (size == 1) {
                ssFcstPlanRelStationList.get(0).setWeight(1d);
            } else if (size == 2) {
                for (SsFcstPlanRelStation exist : ssFcstPlanRelStationList) {
                    exist.setWeight(0.5d);
                }
            } else {
                // 构造坐标点
                List<XYDrpDto> xyDrpList = new ArrayList<>();
                for (StStbprpB st : relStcdList) {
                    XYDrpDto xyDrpDto = new XYDrpDto();
                    xyDrpDto.setStcd(st.getStcd());
                    xyDrpDto.setX(st.getLgtd());
                    xyDrpDto.setY(st.getLttd());
                    xyDrpList.add(xyDrpDto);
                }

                // 计算 Voronoi 权重
                Map<XYDto, Double> map = geoMeanUtil.voronoiFeatureParse(geo, xyDrpList);
                double sum = map.values().stream().mapToDouble(Double::doubleValue).sum();

                for (StStbprpB st : relStcdList) {
                    XYDto coor = new XYDto(st.getLgtd().floatValue(), st.getLttd().floatValue());
                    Double ratio = map.get(coor);
                    if (ratio != null) {
                        for (SsFcstPlanRelStation exist : ssFcstPlanRelStationList) {
                            if (StringUtils.equalsIgnoreCase(exist.getStcd(), st.getStcd())) {
                                double weight = ratio / sum;
                                exist.setWeight(formatWeight(weight));
                                break;
                            }
                        }
                    }
                }
            }

            // 累加结果
            result.addAll(ssFcstPlanRelStationList);
        }

        return result;
    }


    /**
     * 更新数据库
     */
    public int updateWeight(List<FcstObjectsBoundaryDto> fcstObjectsBoundaryDtoList) throws IOException {
        int success = 0;
        List<SsFcstPlanRelStation> stations = calculateWeight(fcstObjectsBoundaryDtoList);

        for (SsFcstPlanRelStation exist : stations) {
            success += mapper.update(exist);
        }
        return success;
    }

    /**
     * 格式化权重，保留3位小数
     */
    private double formatWeight(double value) {
        return BigDecimal.valueOf(value).setScale(3, RoundingMode.HALF_UP).doubleValue();
    }
}
