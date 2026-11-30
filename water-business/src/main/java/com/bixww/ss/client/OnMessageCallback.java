package com.bixww.ss.client;

import org.eclipse.paho.client.mqttv3.IMqttDeliveryToken;
import org.eclipse.paho.client.mqttv3.MqttCallback;
import org.eclipse.paho.client.mqttv3.MqttClient;
import org.eclipse.paho.client.mqttv3.MqttException;
import org.eclipse.paho.client.mqttv3.MqttMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class OnMessageCallback implements MqttCallback {

    private static final Logger log = LoggerFactory.getLogger(OnMessageCallback.class);
    private static final int MAX_RECONNECT_ATTEMPTS = 5;
    private static final long RECONNECT_DELAY_MILLIS = 10000L;

    private final MqttClient client;

    public OnMessageCallback() {
        this(null);
    }

    public OnMessageCallback(MqttClient client) {
        this.client = client;
    }

    @Override
    public void connectionLost(Throwable cause) {
        MqttClient mqttClient = client != null ? client : MQTTCilent.getClient();
        if (mqttClient == null) {
            log.warn("MQTT connection lost and no client is available for reconnect", cause);
            return;
        }
        for (int attempt = 1; attempt <= MAX_RECONNECT_ATTEMPTS; attempt++) {
            if (Thread.currentThread().isInterrupted()) {
                return;
            }
            try {
                if (mqttClient.isConnected()) {
                    return;
                }
                mqttClient.reconnect();
                log.info("MQTT reconnect succeeded on attempt {}", attempt);
                return;
            } catch (MqttException e) {
                log.warn("MQTT reconnect attempt {} failed", attempt, e);
                if (attempt < MAX_RECONNECT_ATTEMPTS) {
                    try {
                        Thread.sleep(RECONNECT_DELAY_MILLIS);
                    } catch (InterruptedException interrupted) {
                        Thread.currentThread().interrupt();
                        return;
                    }
                }
            }
        }
        log.error("MQTT reconnect failed after {} attempts", MAX_RECONNECT_ATTEMPTS);
    }

    @Override
    public void messageArrived(String topic, MqttMessage message) throws Exception {
        log.info("Received MQTT message, topic={}, qos={}, payload={}",
                topic, message.getQos(), new String(message.getPayload()));
    }

    @Override
    public void deliveryComplete(IMqttDeliveryToken token) {
        log.debug("MQTT delivery complete: {}", token.isComplete());
    }
}
