package com.example.chickenfarmapp.util;


import android.os.Build;
import android.util.Log;

import com.example.chickenfarmapp.BuildConfig;

import java.util.function.BiConsumer;

public class DLog {

    private static final boolean isShow = BuildConfig.DEBUG;
    private static final int CHUNK_SIZE = 1000; // 한 번에 찍을 최대 길이

    private static String buildLogMsg(String message) {
        StackTraceElement ste = Thread.currentThread().getStackTrace()[5];
        return "[[" + ste.getFileName() + ">" + ste.getMethodName() + ">#" + ste.getLineNumber() + "]] " + message;
    }

    private static void logLong(String tag, String message, BiConsumer<String, String> type) {
        String logMsg = buildLogMsg(message);
        int i = 0;
        while (i < logMsg.length()) {
            int end = Math.min(i + CHUNK_SIZE, logMsg.length());
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                type.accept(tag, logMsg.substring(i, end));
            }
            i = end;
        }
    }

    public static void d(String text) {
        if (isShow) {
            logLong("dyh", text, (t, msg) -> Log.d(t, buildLogMsg(msg)));
        }
    }

    public static void d(String tag, String text) {
        if (isShow) {
            logLong(tag, text, (t, msg) -> Log.d(t, msg));
            Log.d(tag, buildLogMsg(text));
        }
    }

    public static void i(String text) {
        if (isShow) {
            Log.i("dyh", buildLogMsg(text));
        }
    }

    public static void i(String tag, String text) {
        if (isShow) {
            Log.i(tag, buildLogMsg(text));
        }
    }

    public static void w(String text) {
        if (isShow) {
            logLong("dyh", text, (t, msg) -> Log.w(t, msg));
        }
    }

    public static void w(String tag, String text) {
        if (isShow) {
            Log.w(tag, buildLogMsg(text));
        }
    }

    public static void e(String text) {
        if (isShow) {
            logLong("dyh", text, (t, msg) -> Log.e(t, buildLogMsg(msg)));
        }
    }

    public static void e(String tag, String text) {
        if (isShow) {
            Log.e(tag, buildLogMsg(text));
        }
    }
}
