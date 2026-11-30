package com.bixww.ss.service.impl;

import com.bixww.ss.client.OnMessageCallback;
import com.bixww.ss.convert.SsMessageAudioConert;
import com.bixww.ss.dto.SsMessageAudioDto;
import com.bixww.ss.mapper.SsMessageAudioMapper;
import com.bixww.ss.query.SsQuery;
import com.bixww.ss.service.SsMessageAudioService;
import com.bixww.ss.utils.JsonUtil;
import org.eclipse.paho.client.mqttv3.MqttClient;
import org.eclipse.paho.client.mqttv3.MqttConnectOptions;
import org.eclipse.paho.client.mqttv3.MqttException;
import org.eclipse.paho.client.mqttv3.MqttMessage;
import org.eclipse.paho.client.mqttv3.persist.MemoryPersistence;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

@Service
public class SsMessageAudioServiceImpl implements SsMessageAudioService {

    private static final Logger log = LoggerFactory.getLogger(SsMessageAudioServiceImpl.class);

    @Autowired
    private SsMessageAudioMapper mapper;

    @Value("${platform.mqtt.broker}")
    private String broker;
    @Value("${platform.mqtt.pub-topic}")
    private String pubTopic;
    @Value("${platform.mqtt.client-id}")
    private String clientId;
    @Value("${platform.mqtt.username}")
    private String username;
    @Value("${platform.mqtt.password}")
    private String password;
    @Value("${platform.mqtt.device-host}")
    private String deviceHost;
    @Value("${platform.mqtt.device-port}")
    private String devicePort;
    @Value("${platform.mqtt.device-usr}")
    private String deviceUsr;
    @Value("${platform.mqtt.device-pwd}")
    private String devicePwd;
    @Value("${platform.mqtt.device-topic}")
    private String deviceTopic;
    @Value("${platform.mqtt.device-key}")
    private String deviceKey;
    @Value("${platform.mqtt.device-welcome}")
    private String deviceWelcome;


    @Override
    public List<SsMessageAudioDto> list(SsQuery query) {
        return SsMessageAudioConert.INSTANCE.convert(mapper.list());
    }

    @Override
    public int deleteMultiple(ArrayList<String> idList) {
        return mapper.deleteMultiple(idList);
    }

    @Override
    public int deleteByID(SsQuery query) {
        return mapper.deleteById(query.getId());
    }

    @Override
    public int update(SsMessageAudioDto ssMessageAudioDto) {
        return mapper.updateById(SsMessageAudioConert.INSTANCE.convert(ssMessageAudioDto));
    }

    @Override
    public int insert(SsMessageAudioDto ssMessageAudioDto) {
        return mapper.insert(SsMessageAudioConert.INSTANCE.convert(ssMessageAudioDto));
    }

    @Override
    public void connect(String simid) {
        MqttClient client = null;
        int qos = 1;

        MemoryPersistence persistence = new MemoryPersistence();

        HashMap<String,String> map = new HashMap<>();
        map.put("op","devState");
        map.put("simid",simid);
        map.put("ts", String.valueOf(System.currentTimeMillis()));
        map.put("msg","OK");
        String content = JsonUtil.jsonObj2Sting(map);
        try {
            client = new MqttClient(broker, clientId, persistence);

            // MQTT 连接选项
            MqttConnectOptions connOpts = new MqttConnectOptions();
            connOpts.setUserName(username);
            connOpts.setPassword(password.toCharArray());
            // 保留会话
            connOpts.setCleanSession(true);

            // 设置回调
            client.setCallback(new OnMessageCallback(client));

            // 建立连接
            client.connect(connOpts);

            // 消息发布所需参数
            MqttMessage message = new MqttMessage(content.getBytes(StandardCharsets.UTF_8));
            message.setQos(qos);
            client.publish(pubTopic, message);
        } catch (MqttException e) {
            throw new IllegalStateException("MQTT消息发送失败", e);
        } finally {
            if (client != null) {
                try {
                    client.close();
                } catch (MqttException e) {
                    log.warn("MQTT客户端关闭失败", e);
                }
            }
        }
    }

    @Override
    public void configuration(String simid) {
        this.connect(simid);
        MqttClient client = null;
        int qos = 1;
        MemoryPersistence persistence = new MemoryPersistence();

        HashMap<String,String> map = new HashMap<>();
        map.put("op","set");
        map.put("simid",simid);
        map.put("ts", String.valueOf(System.currentTimeMillis()));
        map.put("key",deviceKey);
        map.put("host",deviceHost);
        map.put("port",devicePort);
        map.put("usr",deviceUsr);
        map.put("pwd",devicePwd);
        map.put("topic",deviceTopic);
        map.put("welcome",deviceWelcome);
        String content = JsonUtil.jsonObj2Sting(map);
        try {
            client = new MqttClient(broker, clientId, persistence);

            // MQTT 连接选项
            MqttConnectOptions connOpts = new MqttConnectOptions();
            connOpts.setUserName(username);
            connOpts.setPassword(password.toCharArray());
            // 保留会话
            connOpts.setCleanSession(true);
            // 设置回调
            client.setCallback(new OnMessageCallback(client));
            // 建立连接
            client.connect(connOpts);
            // 消息发布所需参数
            MqttMessage message = new MqttMessage(content.getBytes(StandardCharsets.UTF_8));
            message.setQos(qos);
            client.publish(pubTopic, message);
        } catch (MqttException e) {
            throw new IllegalStateException("MQTT消息发送失败", e);
        } finally {
            if (client != null) {
                try {
                    client.close();
                } catch (MqttException e) {
                    log.warn("MQTT客户端关闭失败", e);
                }
            }
        }
    }
}
