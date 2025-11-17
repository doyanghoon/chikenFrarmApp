package com.example.chickenfarmapp.util;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class IamgeUtil {
    private static final String TAG = "IamgeUtil";
//    private static final OkHttpClient client = new OkHttpClient();
    private static final OkHttpClient client = new OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build();
    private static final Handler mainHandler = new Handler(Looper.getMainLooper());


    // 定义回调接口
    public interface HttpCallback {
        void onSuccess(byte[]  response);

        void onFailure(String error);
    }


    /**
     * 发送 GET 请求
     */
    public static void get(String url, Map<String, String> headers, String languag, HttpCallback callback) {
        Request.Builder requestBuilder = new Request.Builder().url(url).get();
        if (headers != null) {
            for (Map.Entry<String, String> entry : headers.entrySet()) {
                requestBuilder.addHeader(entry.getKey(), entry.getValue());
            }
        }
        switch (languag) {
            case "ko":
            case "en":
                //                requestBuilder.addHeader("Accept-Language", "ko-KR,ko;q=0.9");
                requestBuilder.addHeader("Accept-Language", "en-US,en;q=0.9");
                break;
            case "zh":
                requestBuilder.addHeader("Accept-Language", "zh-CN,zh;q=0.8");
                break;
        }

        Request request = requestBuilder.build();
        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(@NotNull Call call, @NotNull IOException e) {
                Log.e(TAG, "GET 请求失败: " + e.getMessage());
                mainHandler.post(() -> callback.onFailure(e.getMessage()));
            }

            @Override
            public void onResponse(@NotNull Call call, @NotNull Response response) throws IOException {

                if (response.isSuccessful()) {
                    byte[] imageBytes = response.body().bytes();
                    mainHandler.post(() -> {callback.onSuccess(imageBytes);});
                } else {
                    String responseData = response.body().string();
                    mainHandler.post(() -> callback.onFailure(responseData));
                }
            }
        });
    }



}

