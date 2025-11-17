package com.example.chickenfarmapp.util;

import android.content.Context;
import android.util.Log;
import org.eclipse.paho.android.service.MqttAndroidClient;
import org.eclipse.paho.client.mqttv3.*;

public class MQTTUtil {
    private static final String TAG = "MQTTUtil";
//    private static final String SERVER_URI = "tcp://robot.sweetai.cn:1883"; // MQTT 服务器地址
    private static final String SERVER_URI = "tcp://test.sweetai.cn:1883"; // MQTT 服务器地址
    private static final int QOS = 1; // QoS 等级
    private MqttAndroidClient mqttClient;
    private MqttConnectOptions connectOptions;
    private static MQTTUtil instance;

    // 获取单例
    public static synchronized MQTTUtil getInstance(Context context) {
        if (instance == null) {
            instance = new MQTTUtil(context.getApplicationContext());
        }
        return instance;
    }

    // 构造方法（初始化 MQTT 客户端）
    private MQTTUtil(Context context) {
        String clientId = "send/test" + System.currentTimeMillis(); // 使用唯一的客户端 ID
        mqttClient = new MqttAndroidClient(context, SERVER_URI, clientId);
        connectOptions = new MqttConnectOptions();
        connectOptions.setUserName("admin");  // 设置用户名
        connectOptions.setPassword("admin".toCharArray());  // 设置密码
        connectOptions.setAutomaticReconnect(true); // 自动重连
        connectOptions.setCleanSession(false); // 保留会话
    }

    // 连接 MQTT 服务器
    public void connect(IMqttActionListener callback) {
        if (mqttClient == null) {
            Log.e(TAG, "MQTT 客户端未初始化");
            return;
        }

        if (mqttClient.isConnected()) {
            Log.d(TAG, "MQTT 客户端已连接，跳过连接");
            if (callback != null) {
                callback.onSuccess(null); // 直接回调成功
            }
            return;
        }

        try {
            mqttClient.connect(connectOptions, null, new IMqttActionListener() {
                @Override
                public void onSuccess(IMqttToken asyncActionToken) {
                    Log.d(TAG, "MQTT 连接成功");
                    if (callback != null) {
                        callback.onSuccess(asyncActionToken);
                    }
                }

                @Override
                public void onFailure(IMqttToken asyncActionToken, Throwable exception) {
                    Log.e(TAG, "MQTT 连接失败", exception);
                    if (callback != null) {
                        callback.onFailure(asyncActionToken, exception);
                    }
                }
            });
        } catch (MqttException e) {
            Log.e(TAG, "MQTT 连接异常", e);
            if (callback != null) {
                callback.onFailure(null, e);
            }
        }
    }

    // 订阅主题
    public void subscribeToDeviceTopic(String deviceId, IMqttMessageListener listener) {
        String topic = deviceId + "/map/report"; // 动态生成主题
        try {
            if (mqttClient != null && mqttClient.isConnected()) {
                mqttClient.subscribe(topic, QOS, listener);
                Log.d(TAG, "已订阅主题: " + topic);
            } else {
                Log.e(TAG, "MQTT 客户端未连接，无法订阅主题");
            }
        } catch (MqttException e) {
            Log.e(TAG, "订阅失败", e);
        }
    }

    // 发布消息
    public void publish(String topic, String message) {
        try {
            if (mqttClient != null && mqttClient.isConnected()) {
                MqttMessage mqttMessage = new MqttMessage(message.getBytes());
                mqttMessage.setQos(QOS);
                mqttClient.publish(topic, mqttMessage);
                Log.d(TAG, "消息发布成功: " + message);
            } else {
                Log.e(TAG, "MQTT 客户端未连接，无法发布消息");
            }
        } catch (MqttException e) {
            Log.e(TAG, "发布消息失败", e);
        }
    }

    // 断开连接
    public void disconnect() {
        try {
            if (mqttClient != null && mqttClient.isConnected()) {
                mqttClient.disconnect();
                Log.d(TAG, "MQTT 连接已断开");
            }
        } catch (MqttException e) {
            Log.e(TAG, "断开连接失败", e);
        }
    }

    // 释放资源
    public void release() {
        try {
            if (mqttClient != null) {
                if (mqttClient.isConnected()) {
                    mqttClient.disconnect();
                    Log.d(TAG, "MQTT 连接已断开");
                }
                mqttClient.unregisterResources();
                mqttClient.close();
                mqttClient = null; // 释放实例
                Log.d(TAG, "MQTT 资源已释放");
            }
        } catch (Exception e) {
            Log.e(TAG, "释放 MQTT 资源失败", e);
        }
    }

    // 检查是否已连接
    public boolean isConnected() {
        return mqttClient != null && mqttClient.isConnected();
    }
}
