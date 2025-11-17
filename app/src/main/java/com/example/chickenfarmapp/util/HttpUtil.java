package com.example.chickenfarmapp.util;

import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import org.jetbrains.annotations.NotNull;
import org.json.JSONException;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import okhttp3.*;

public class HttpUtil {
    private static final String TAG = "HttpUtil";
    //    private static final OkHttpClient client = new OkHttpClient();
    private static final OkHttpClient client = new OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build();
    private static final Handler mainHandler = new Handler(Looper.getMainLooper());


    // 定义回调接口
    public interface HttpCallback {
        void onSuccess(String response);

        void onFailure(String error);
    }


    /**
     * 发送 GET 请求
     */
    public static void get(String url, Map<String, String> headers, String languag, HttpCallback callback) {
        Log.w("dyh",url);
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
                String responseData = response.body().string();
                if (response.isSuccessful()) {

//                    Log.d(TAG, "GET 请求成功: " + responseData);
                    mainHandler.post(() -> {
                        callback.onSuccess(responseData);
                    });
                } else {
//                    Log.e(TAG, "GET 请求错误: " + response.code());
//                    mainHandler.post(() -> callback.onFailure("Error Code: " + response));
                    mainHandler.post(() -> callback.onFailure(responseData));
                }
            }
        });
    }

    /**
     * 发送 POST 请求
     */
    public static void post(String url, String json, Map<String, String> headers, String languag, HttpCallback callback) {
        RequestBody requestBody = RequestBody.create(json, MediaType.get("application/json; charset=utf-8"));

        Log.w("dyh",url);
        // 构建请求
        Request.Builder requestBuilder = new Request.Builder().url(url).post(requestBody);


        // 添加 Headers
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
                Log.e(TAG, "POST 请求失败: " + e);
                mainHandler.post(() -> callback.onFailure(e.getMessage()));
            }

            @Override
            public void onResponse(@NotNull Call call, @NotNull Response response) throws IOException {
                String responseData = response.body().string();
                if (response.isSuccessful()) {

                    mainHandler.post(() -> {
                        callback.onSuccess(responseData);
                    });
                } else {
                    Log.e(TAG, "POST 请求错误: " + responseData);
                    mainHandler.post(() -> callback.onFailure(responseData));
                }
            }
        });
    }


    public static void put(String url, String json, Map<String, String> headers, String language, HttpCallback callback) {
        RequestBody requestBody = RequestBody.create(json, MediaType.get("application/json; charset=utf-8"));
        Log.w("dyh",url);
        // 构建请求
        Request.Builder requestBuilder = new Request.Builder().url(url).put(requestBody);

        // 添加 Headers
        if (headers != null) {
            for (Map.Entry<String, String> entry : headers.entrySet()) {
                requestBuilder.addHeader(entry.getKey(), entry.getValue());
            }
        }

        // 处理语言
        switch (language) {
            case "ko":
            case "en":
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
                Log.e(TAG, "PUT 请求失败: " + e);
                mainHandler.post(() -> callback.onFailure(e.getMessage()));
            }

            @Override
            public void onResponse(@NotNull Call call, @NotNull Response response) throws IOException {
                try {
                    String responseData = response.body().string();
                    if (response.isSuccessful()) {
                        mainHandler.post(() -> callback.onSuccess(responseData));
                    } else {
                        Log.e(TAG, "PUT 请求错误: " + responseData);
                        mainHandler.post(() -> callback.onFailure(responseData));
                    }
                } finally {
                    response.close();  // 这里手动关闭 response
                }
            }
        });
    }


}

