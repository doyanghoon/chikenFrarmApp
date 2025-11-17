package com.example.chickenfarmapp.util;


import android.os.Handler;
import android.util.Log;

import com.example.chickenfarmapp.Event.WebSocketMessageEvent;

import org.greenrobot.eventbus.EventBus;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.WebSocket;
import okhttp3.WebSocketListener;
import okio.ByteString;

public class WebSocketUtil {

    private static final String TAG = "WebSocketUtil";
    private WebSocket webSocket;
    private OkHttpClient client;
    private String webSocketUrl;
//    private boolean isReconnecting = false;
    private boolean isMessageing = false;
    private static final long RECONNECT_DELAY = 5000; // 5秒后重连
    private Handler handler = new Handler();
    private static WebSocketUtil instance;

    // 订阅的 WebSocket 主题列表
    public static WebSocketUtil getInstance() {
        if (instance == null) {
            instance = new WebSocketUtil();
        }
        return instance;
    }

    private List<String> stringList = new ArrayList<>();


    public WebSocketUtil() {
        client = new OkHttpClient();
    }

    // 添加数据
    public void addToStringList(String value) {
        if (!stringList.contains(value)) {  // 防止重复订阅
            stringList.add(value);
            Log.i(TAG, "添加订阅主题: " + value);
        }
    }

    // 获取数据
    public List<String> getStringList() {
        return stringList;
    }

    public void clearStringList() {
        Log.i(TAG, "addToStringList: ===================================清空");
        stringList.clear();
    }

    // 初始化 WebSocket
    public void connectToWebSocket(String url) {
        this.webSocketUrl = url;
        Request request = new Request.Builder().url(url).build();

        webSocket = client.newWebSocket(request, new WebSocketListener() {
            @Override
            public void onOpen(WebSocket webSocket, okhttp3.Response response) {
                Log.d(TAG, "WebSocket Connected");
                for (String topic : getStringList()) {
                    Log.d(TAG, "订阅主题: " + topic);
                    if (webSocket != null) {
                        boolean success = webSocket.send(topic);
                        if (!success) {
                            Log.e(TAG, "WebSocket 发送失败 " + topic);
                        }
                    } else {
                        Log.e(TAG, "WebSocket is not connected!");
                    }

                }

//                isReconnecting = false; // 连接成功，取消重连状态
//                if (isMessageing) {
//                    subscribeToTopics(); // 重新订阅主题
//                    isMessageing = false;
//                }


            }

            @Override
            public void onMessage(WebSocket webSocket, String text) {

                try {
                    JSONObject jsonObject = new JSONObject(text);
                    String topic = jsonObject.optString("topic");

                    if (topic.contains("/properties/realTime")) {
                        JSONObject value = jsonObject.getJSONObject("payload").getJSONObject("value");
                        String property = value.getString("property");
                        if (property.equals("mapImg") || property.equals("position") || property.equals("mapName")) {
//                            Log.i(TAG, "onMessage: " + text);
                            EventBus.getDefault().post(new WebSocketMessageEvent(text, "operation"));
                        }
                        if(!property.equals("mapImg") && !property.equals("mapName")){
                            EventBus.getDefault().post(new WebSocketMessageEvent(text, "properties"));
                        }
                    } else if (topic.contains("/events/realTime")) {
//                        Log.i(TAG, "onMessage: " + text);
                        EventBus.getDefault().post(new WebSocketMessageEvent(text, "events"));
                    } else {
                        Log.e(TAG, "未知消息类型：" + text);
                    }
                } catch (JSONException e) {
                    Log.e(TAG, "解析 WebSocket 消息失败: " + text, e);
                }
            }

            @Override
            public void onMessage(WebSocket webSocket, ByteString bytes) {
                Log.d(TAG, "Byte message received: " + bytes.hex());
            }

            @Override
            public void onClosing(WebSocket webSocket, int code, String reason) {
                Log.d(TAG, "Closing WebSocket: " + reason);
            }

            @Override
            public void onClosed(WebSocket webSocket, int code, String reason) {
                Log.d(TAG, "WebSocket Closed: " + reason);
//                attemptReconnect();
            }

            @Override
            public void onFailure(WebSocket webSocket, Throwable t, okhttp3.Response response) {
//                Log.e(TAG, "WebSocket Error: " + t);  // 直接打印异常对象（包含类名）
//                t.printStackTrace();                  // 打印完整堆栈，方便定位问题
                Log.e(TAG, "WebSocket Error: " + t.getMessage());
                attemptReconnect();
            }
        });
    }

//    // 发送消息到服务器
//    public void sendMessage(String message) {
//        if (webSocket != null) {
//            boolean success = webSocket.send(message);
//            Log.i(TAG, "sendMessage: 发送成功！");
//            if (!success) {
//                Log.e(TAG, "WebSocket 发送失败: " + message);
//            }
//        } else {
//            Log.e(TAG, "WebSocket is not connected!");
//        }
//
//    }

    // 重新订阅主题
    private void subscribeToTopics() {
        System.out.println("List1: " + getStringList().size());
        for (String topic : getStringList()) {
            Log.d(TAG, "订阅主题: " + topic);
            if (webSocket != null) {
                boolean success = webSocket.send(topic);
                if (!success) {
                    Log.e(TAG, "WebSocket 发送失败 " + topic);
                }
            } else {
                Log.e(TAG, "WebSocket is not connected!");
            }

        }
    }

    // 取消所有订阅
    public void unsubscribeFromTopics() {
        Log.i(TAG, "取消所有订阅");
        for (String topic : new ArrayList<>(stringList)) { // 遍历副本防止并发修改错误
            removeFromStringList(topic);
        }
    }

    // 取消订阅某个主题
    public void removeFromStringList(String value) {
        if (stringList.contains(value)) {
//            stringList.remove(value);


            // 发送取消订阅指令
            if (webSocket != null) {
                try {
                    JSONObject Data = new JSONObject(value);
                    String idStr = Data.getString("id");

                    JSONObject newData = new JSONObject();
                    newData.put("id", idStr);
                    newData.put("type", "unsub");
                    boolean success = webSocket.send(newData.toString());
                    Log.i(TAG, "取消订阅主题: " + newData.toString());
                    if (!success) {
                        Log.e(TAG, "WebSocket 取消订阅失败: " + newData.toString());
                    }
                } catch (JSONException e) {
                    Log.w(TAG, "取消订阅失败");
                }

            } else {
                Log.e(TAG, "WebSocket is not connected!");
            }
        } else {
            Log.w(TAG, "取消订阅失败，主题不存在: " + value);
        }
    }

    // 关闭 WebSocket 连接
    public void closeConnection() {
        if (webSocket != null) {
            webSocket.close(1000, "Goodbye!");
            webSocket = null;
        }
    }

    // 尝试重新连接 WebSocket
    private void attemptReconnect() {
        if (webSocketUrl == null) {
            return;
        }
//        isReconnecting = true;
        Log.d(TAG, "WebSocket 断开，" + (RECONNECT_DELAY / 1000) + " 秒后尝试重连...");
        isMessageing = true;
        unsubscribeFromTopics();

        handler.postDelayed(() -> {
            Log.d(TAG, "尝试重新连接 WebSocket...");
            connectToWebSocket(webSocketUrl);

        }, RECONNECT_DELAY);
    }
}










