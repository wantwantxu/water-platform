package com.bixww.video.hik.controller;


import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.bixww.video.hik.service.EventService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import java.text.SimpleDateFormat;
import java.util.Date;

@RestController
@RequestMapping(value = "/hik/event")
public class EventController {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());
    @Autowired
    private EventService eventService;

    @Value("${server.port}")
    private String port;

    @RequestMapping(value = "/receiveData", method = RequestMethod.POST, consumes = "application/json")
    public String receiveData(@RequestBody String data) {
        Date date = new Date();
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        //格式化输出json
        JSONObject jsonObject = JSON.parseObject(data);
        //System.out.println(simpleDateFormat.format(date) + "收到数据:" + System.lineSeparator() + prettyData);
        logger.info(simpleDateFormat.format(date) + "========Receive event:" + data);
        eventService.insertWarn(jsonObject);
        JSONObject jsonBody = new JSONObject();
        jsonBody.put("code", "0");
        jsonBody.put("msg", "success");
        jsonBody.put("data", null);
        return jsonBody.toJSONString();
    }


}
