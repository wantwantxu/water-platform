package com.bixww.video.hik.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.bixww.video.hik.mapper.SsVideoWarnEventMapper;
import com.bixww.video.hik.model.SsVideoWarnEvent;
import com.bixww.video.hik.query.CamerasPreviewQuery;
import com.bixww.video.hik.service.CamerasPreviewService;
import com.bixww.video.hik.service.EventService;
import com.bixww.video.hik.utils.FileUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.UUID;

@Service
public class EventServiceImpl implements EventService {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Autowired
    private SsVideoWarnEventMapper ssVideoWarnEventMapper;

    @Autowired
    private CamerasPreviewService camerasPreviewService;

/*    @Autowired
    private ExecutorService executorService;*/

//    @Value("${platform.file.videoPic.path}")
//    private String videoUrl;
    @Value("${platform.file.path}")
    private String rootPath;


    @Override
    public void insertWarn(JSONObject jsonObject) {
        DateFormat fmt = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSXXX");
        JSONObject params = (JSONObject) jsonObject.get("params");
        JSONArray events = (JSONArray) params.get("events");
        for (Object arrayEvent : events) {
            if (arrayEvent != null) {
                JSONObject event = (JSONObject) arrayEvent;
                String prettyData = JSON.toJSONString(event, SerializerFeature.PrettyFormat,
                        SerializerFeature.WriteMapNullValue);
                String eventId = null;
                Integer eventType = null;
                Date happenTime = null;
                if (event.get("eventId") != null) {
                    eventId = (String) event.get("eventId");
                }
                if (event.get("eventType") != null) {
                    eventType = (Integer) event.get("eventType");
                }

                if (event.get("happenTime") != null) {
                    try {
                        happenTime = fmt.parse((String) event.get("happenTime"));
                    } catch (ParseException e) {
                        throw new RuntimeException(e);
                    }
                }
                JSONArray regionEntrances = (JSONArray) ((JSONObject) event.get("data")).get("regionEntrance");
                for (Object o : regionEntrances) {
                    JSONObject regionEntrance = (JSONObject) o;
                    String imageUrl = null;
                    String cameraIndexCode = null;
                    if (regionEntrance.get("imageUrl") != null) {
                        String sourceImgPath = (String) regionEntrance.get("imageUrl");
                        String filePath = FileUtil.mkdirByTime(rootPath,"/videoPic");
                        String fileName = UUID.randomUUID().toString().replaceAll("-", "")+".jpg";
                        imageUrl = filePath+"/"+fileName;
                        String imgAbsUrl = rootPath+imageUrl;
                        FileUtil.downloadImageByUrl(sourceImgPath,imgAbsUrl);
                    }
                    if (regionEntrance.get("targetAttrs") != null && ((JSONObject) regionEntrance.get("targetAttrs")).get("cameraIndexCode") != null) {
                        cameraIndexCode = (String) ((JSONObject) regionEntrance.get("targetAttrs")).get("cameraIndexCode");
                    }
                    SsVideoWarnEvent ssVideoWarnEvent = new SsVideoWarnEvent();
                    ssVideoWarnEvent.setTm(happenTime);
                    ssVideoWarnEvent.setEventId(eventId);
                    ssVideoWarnEvent.setEventType(eventType == null ? null : eventType.toString());
                    ssVideoWarnEvent.setImgUrl(imageUrl);
                    ssVideoWarnEvent.setCode(cameraIndexCode);
                    ssVideoWarnEvent.setJsonRes(prettyData);
                    ssVideoWarnEventMapper.insert(ssVideoWarnEvent);
                   /* executorService.submit(()->{
                        task(ssVideoWarnEvent);
                    });*/
                }
            }
        }
    }

    private void task(SsVideoWarnEvent ssVideoWarnEvent) {
            try {
                Thread.sleep(5 * 60 * 1000);
                CamerasPreviewQuery CamerasPreviewQuery = new CamerasPreviewQuery();
                CamerasPreviewQuery.setCameraIndexCode(ssVideoWarnEvent.getCode());
                cn.hutool.json.JSONObject jsonObject = camerasPreviewService.getPic(CamerasPreviewQuery);
                for (int i = 0; i < 5; i++) {
                    if(jsonObject!=null&&jsonObject.get("picUrl")!=null){
                        String sourceImgPath =(String) jsonObject.get("picUrl");
                        String filePath = FileUtil.mkdirByTime(rootPath,"/videoPic");
                        String fileName = UUID.randomUUID().toString().replaceAll("-", "")+".jpg";
                        String imageUrl = filePath+"/"+fileName;
                        FileUtil.downloadImageByUrl(sourceImgPath,rootPath+imageUrl);
                        ssVideoWarnEvent.setImgAfterUrl(imageUrl);
                        ssVideoWarnEventMapper.updateById(ssVideoWarnEvent);
                        break;
                    }
                    Thread.sleep(2 * 1000);
                }
            } catch (Exception e) {
                logger.info("获取海康5分钟图片抓图失败"+e.getMessage());
                throw new RuntimeException(e);
            }
    }

}
