package com.example.chickenfarmapp;


import static androidx.constraintlayout.motion.utils.Oscillator.TAG;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.ColorInt;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;


import com.example.chickenfarmapp.util.ApiConstants;
import com.example.chickenfarmapp.util.HttpUtil;
import com.example.chickenfarmapp.util.LocaleHelper;
import com.example.chickenfarmapp.util.ToastUtils;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {
    private static final String TAG = "登录"; // 设置日志标签
    private String language;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // 加载上次用户选择的语言
        loadLanguage();


        super.onCreate(savedInstanceState);
        getSupportActionBar().hide();  // 隐藏 ActionBar
        setContentView(R.layout.activity_main);


        // 跳转到设置界面
//        findViewById(R.id.btn_settings).setOnClickListener(v -> {
//            Intent intent = new Intent(MainActivity.this, SettingsActivity.class);
//            startActivity(intent);
//        });
        findViewById(R.id.btn_settings).setOnClickListener(v -> {
            // Inflate the custom layout for the dialog
            View dialogView = getLayoutInflater().inflate(R.layout.activity_settings, null);

            // Create the AlertDialog and set the custom view
            AlertDialog.Builder builder = new AlertDialog.Builder(MainActivity.this);
            builder.setView(dialogView)
                    .setCancelable(true);  // Make it dismissable by tapping outside the dialog

            // Create the dialog
            AlertDialog dialog = builder.create();
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent); // 设置透明背景

            // Find the buttons in the dialog layout
            Button btnEnglish = dialogView.findViewById(R.id.btn_english);
            btnEnglish.setBackgroundColor(ContextCompat.getColor(this, R.color.red));
            Button btnChinese = dialogView.findViewById(R.id.btn_chinese);
            btnChinese.setBackgroundColor(ContextCompat.getColor(this, R.color.red));
            Button btnKorean = dialogView.findViewById(R.id.btn_korean);
            btnKorean.setBackgroundColor(ContextCompat.getColor(this, R.color.red));

            // Set click listeners for each button to change the language
            btnEnglish.setOnClickListener(v1 -> {
//                SharedPreferences.Editor editor = getSharedPreferences("Settings", MODE_PRIVATE).edit();
//                editor.putString("language", "en");
//                editor.apply();
//                setAppLocale("en");
                dialog.dismiss();  // Dismiss the dialog
//                Intent intent = new Intent(this, MainActivity.class);
//                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
//                startActivity(intent);

                SharedPreferences.Editor editor = getSharedPreferences("Settings", MODE_PRIVATE).edit();
                editor.putString("language", "en");
                editor.apply();

                // 重启 Activity：语言将在 attachBaseContext 中加载
                Intent intent = new Intent(this, MainActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);

            });
            btnChinese.setOnClickListener(v1 -> {
//                SharedPreferences.Editor editor = getSharedPreferences("Settings", MODE_PRIVATE).edit();
//                editor.putString("language", "zh");
//                editor.apply();
//                setAppLocale("zh");
                dialog.dismiss();  // Dismiss the dialog
//                Intent intent = new Intent(this, MainActivity.class);
//                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
//                startActivity(intent);

                SharedPreferences.Editor editor = getSharedPreferences("Settings", MODE_PRIVATE).edit();
                editor.putString("language", "zh");
                editor.apply();

                // 重启 Activity：语言将在 attachBaseContext 中加载
                Intent intent = new Intent(this, MainActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);

            });
            btnKorean.setOnClickListener(v1 -> {
//                SharedPreferences.Editor editor = getSharedPreferences("Settings", MODE_PRIVATE).edit();
//                editor.putString("language", "ko");
//                editor.apply();
//                setAppLocale("ko");
                dialog.dismiss();  // Dismiss the dialog
//                Intent intent = new Intent(this, MainActivity.class);
//                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
//                startActivity(intent);

                SharedPreferences.Editor editor = getSharedPreferences("Settings", MODE_PRIVATE).edit();
                editor.putString("language", "ko");
                editor.apply();

                // 重启 Activity：语言将在 attachBaseContext 中加载
                Intent intent = new Intent(this, MainActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
            });

            dialog.show();
        });


    }

    //登录
    public void onLoginClick(View view) {

        EditText usernameEditText = findViewById(R.id.et_username);
        EditText passwordEditText = findViewById(R.id.et_password);

        String username;
        String password;
        if (!usernameEditText.getText().toString().isEmpty())
            username = usernameEditText.getText().toString();
        else username = "bigvalue";

        if (!passwordEditText.getText().toString().isEmpty())
            password = passwordEditText.getText().toString();
        else password = "GbpbeTRj";

        if (!username.isEmpty()) {


            try {
                JSONObject loginJson = new JSONObject();
                loginJson.put("password", password);
                loginJson.put("username", username);

                String jsonBody = loginJson.toString();
                HttpUtil.post(ApiConstants.LOGIN_POST, jsonBody, null, language, new HttpUtil.HttpCallback() {
                    @Override
                    public void onSuccess(String response) {


                        try {
                            JSONObject jsonResponse = new JSONObject(response);
                            // 从 JSON 中获取 token
                            JSONObject result = jsonResponse.getJSONObject("result");
                            String token = result.getString("token");
                            JSONObject user = result.getJSONObject("user");
                            String username = user.getString("username");
                            JSONArray orgList = user.getJSONArray("orgList");
                            JSONObject org = (JSONObject) orgList.get(0);
                            String id = (String) org.get("id");

                            //保存token
                            SharedPreferences sharedPreferences = getSharedPreferences("AppPreferences", MODE_PRIVATE);
                            SharedPreferences.Editor editor = sharedPreferences.edit();
                            editor.putString("token", token);
                            editor.putString("orgid", id);
                            editor.putString("username", username);


                            editor.apply(); // 保存 token
                            ToastUtils.showCustomToast(MainActivity.this, getString(R.string.login_succeeded), Color.parseColor("#4CAF50"));
                            Intent intent = new Intent(MainActivity.this, OperationActivity.class);
                            startActivity(intent);
                            finish();


                        } catch (JSONException e) {
                            ToastUtils.showCustomToast(MainActivity.this, getString(R.string.format_error), Color.parseColor("#FF9800"));
                        }


                    }

                    @Override
                    public void onFailure(String error) {
                        Log.e("HTTP", "POST 请求失败: " + error);
                        if (error.contains("<html>")) {
                            ToastUtils.showCustomToast(MainActivity.this, getString(R.string.err_message1), Color.parseColor("#F44336"));
                        } else {


                            try {
                                JSONObject errJson = new JSONObject(error);
                                String errorMessage = errJson.optString("message");
                                ToastUtils.showCustomToast(MainActivity.this, errorMessage, Color.parseColor("#F44336"));
                            } catch (JSONException e) {
                                ToastUtils.showCustomToast(MainActivity.this, getString(R.string.login_error), Color.parseColor("#F44336"));
                                Log.e("HTTP", "JSON解析错误", e); // Log the exception for debugging
                            }
                        }

                    }
                });
            } catch (JSONException e) {
                ToastUtils.showCustomToast(MainActivity.this, getString(R.string.format_error), Color.parseColor("#FF9800"));
            }

        } else {

            ToastUtils.showCustomToast(MainActivity.this, getString(R.string.new_input), Color.parseColor("#FF9800"));
        }


    }

    private void loadLanguage() {
        SharedPreferences prefs = getSharedPreferences("Settings", MODE_PRIVATE);
        language = prefs.getString("language", "ko");
//        Log.i(TAG, "onCreate: ===================" + language);
//        setAppLocale(language);
//        SharedPreferences.Editor editor = getSharedPreferences("Settings", MODE_PRIVATE).edit();
//        editor.putString("language", "ko");
//        editor.apply();

    }

    @Override
    protected void attachBaseContext(Context newBase) {
        super.attachBaseContext(LocaleHelper.setLocale(newBase, getSavedLanguage(newBase)));
    }

    private String getSavedLanguage(Context context) {
        SharedPreferences prefs = context.getSharedPreferences("Settings", MODE_PRIVATE);
        return prefs.getString("language", "ko");
    }

//    private void setAppLocale(String langCode) {
//        Locale locale = new Locale(langCode);
//        Locale.setDefault(locale);
//        Configuration config = new Configuration();
//
//        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
//            // 从 Android 7.0 (API 24) 开始，使用 setLocale
//            config.setLocale(locale);
//        } else {
//            // 对于 Android 6.0 及以下版本，使用 locale 字段
//            config.locale = locale;
//        }
//
//        // 更新应用的语言设置
//        getResources().updateConfiguration(config, getResources().getDisplayMetrics());
//    }


}