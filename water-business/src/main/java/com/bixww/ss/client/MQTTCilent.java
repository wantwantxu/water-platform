package com.bixww.ss.client;


import com.bixww.ss.utils.JsonUtil;
import org.eclipse.paho.client.mqttv3.MqttClient;
import org.eclipse.paho.client.mqttv3.MqttConnectOptions;
import org.eclipse.paho.client.mqttv3.MqttException;
import org.eclipse.paho.client.mqttv3.MqttMessage;
import org.eclipse.paho.client.mqttv3.persist.MemoryPersistence;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;


public class MQTTCilent implements Runnable {

    private static final Logger log = LoggerFactory.getLogger(MQTTCilent.class);

    List<String> stringList = new ArrayList<>();

    public void init(List<String> stringList) {
        this.stringList = stringList;
    }

    MemoryPersistence persistence = new MemoryPersistence();
    private static volatile MqttClient client;

    public static MqttClient getClient() {
        return client;
    }

    public static void setClient(MqttClient client) {
        MQTTCilent.client = client;
    }

    @Override
    public void run() {
        MqttClient mqttClient = null;
        int qos = 0;
        String broker = System.getenv().getOrDefault("MQTT_BROKER", "tcp://127.0.0.1:1883");
        String pubTopic = System.getenv().getOrDefault("MQTT_PUB_TOPIC", "water-platform");
        String clientId = System.getenv().getOrDefault("MQTT_CLIENT_ID", "water-platform");
        String username = System.getenv().getOrDefault("MQTT_USERNAME", "");
        String password = System.getenv().getOrDefault("MQTT_PASSWORD", "");
        String deviceHost = System.getenv().getOrDefault("MQTT_DEVICE_HOST", "127.0.0.1");
        String devicePort = System.getenv().getOrDefault("MQTT_DEVICE_PORT", "1883");
        String deviceUsr = System.getenv().getOrDefault("MQTT_DEVICE_USR", "");
        String devicePwd = System.getenv().getOrDefault("MQTT_DEVICE_PWD", "");
        String deviceTopic = System.getenv().getOrDefault("MQTT_DEVICE_TOPIC", "");
        String deviceKey = System.getenv().getOrDefault("MQTT_DEVICE_KEY", "");
        String deviceSimId = System.getenv().getOrDefault("MQTT_DEVICE_SIM_ID", "");
        String deviceWelcome = System.getenv().getOrDefault("MQTT_DEVICE_WELCOME", "");
        MemoryPersistence persistence = new MemoryPersistence();
        HashMap<String, String> map = new HashMap<>();
        map.put("op", "set");
        map.put("simid", deviceSimId);
        map.put("ts", "12323291188941112212321231");
        map.put("key", deviceKey);
        map.put("host", deviceHost);
        map.put("port", devicePort);
        map.put("usr", deviceUsr);
        map.put("pwd", devicePwd);
        map.put("topic", deviceTopic);
        map.put("welcome", deviceWelcome);
        String content = JsonUtil.jsonObj2Sting(map);

        try {
            mqttClient = new MqttClient(broker, clientId, persistence);
            setClient(mqttClient);

            MqttConnectOptions connOpts = new MqttConnectOptions();
            connOpts.setUserName(username);
            connOpts.setPassword(password.toCharArray());
            connOpts.setCleanSession(true);
            mqttClient.setCallback(new OnMessageCallback(mqttClient));

            log.info("Connecting to MQTT broker: {}", broker);
            mqttClient.connect(connOpts);
            log.info("Connected to MQTT broker");

            MqttMessage message = new MqttMessage(content.getBytes());
            message.setQos(qos);
            mqttClient.publish(pubTopic, message);
            log.info("MQTT configuration message published");
        } catch (MqttException e) {
            log.error("MQTT configuration publication failed", e);
        } finally {
            if (mqttClient != null) {
                try {
                    mqttClient.close();
                } catch (MqttException e) {
                    log.warn("Failed to close MQTT client", e);
                }
            }
            if (client == mqttClient) {
                client = null;
            }
        }
    }

    public void disconnect() {
        MqttClient mqttClient = client;
        if (mqttClient == null) {
            return;
        }
        try {
            mqttClient.disconnect();
            log.info("MQTT client disconnected");
        } catch (Exception e) {
            log.warn("Failed to disconnect MQTT client", e);
        }
    }
}
