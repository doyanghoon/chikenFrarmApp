package com.example.chickenfarmapp;

import static androidx.constraintlayout.motion.utils.Oscillator.TAG;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Base64;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.view.animation.TranslateAnimation;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager2.widget.ViewPager2;

import com.example.chickenfarmapp.Adapter.ViewPagerAdapter;
import com.example.chickenfarmapp.Event.WebSocketMessageEvent;
import com.example.chickenfarmapp.util.ApiConstants;
import com.example.chickenfarmapp.util.DLog;
import com.example.chickenfarmapp.util.HttpUtil;
import com.example.chickenfarmapp.util.IamgeUtil;
import com.example.chickenfarmapp.util.LocaleHelper;
import com.example.chickenfarmapp.util.ToastUtils;
import com.example.chickenfarmapp.util.WebSocketUtil;
import com.example.chickenfarmapp.util.ZipDecompressor;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;
import com.google.gson.Gson;
import com.google.gson.JsonObject;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Timer;
import java.util.TimerTask;


public class OperationActivity extends AppCompatActivity {


    //    private CustomView customView;
    private CustomView customView;

    private Map<String, String> headers;
    private String language;
    private int currentProgress;
    private String tokenStr;
    private String orgid;
    private String userNmae;
    //    private float[] resultagle;
    private double radians;

    private String inputmapName;  // 保存地图名称
    private AlertDialog alertSecurityverificationDialog;
    private Spinner deviceSpinner;
    private Spinner mapSpinner;
    private int mapSpinnerIndex;
    private int mapSpinnerPosition;
    private ArrayList<HashMap<String, Object>> mapList;

    private String mapId;
    private String Id;
    private String mapName;
    private String deitl;
    private String deviceId;
    private String deviceName;
    private String productId;
    private boolean isdisplayMap = false;
    private Double scale_value = 1.0;
    private String isMapId = "";
    private WebSocketUtil webSocketUtil;
    private WebSocketUtil webSocketUtil_;

    private TabLayout tabLayout;
    private TextView prompt;
    private ViewPager2 viewPager;
    private ViewPagerAdapter viewPagerAdapter;
    private long lastCallTime = 0;

    private LinearLayout bottom_sheet;
    private ImageView expand;
    private ImageView fold;

    private LinearLayout joystick_layout;
    private LinearLayout seekBar_layout;
    private JoystickView joystickView;
    private boolean MoveType = false;
    //    private double newRadian = 10;
    private String deviceTypeText = "";
    private String jsonBodyMove = "";
    private boolean heartbeats = false;
    private boolean MoveAction = false;
    private boolean IsMap = false;

    private TextView startBtn;
    private TextView setPointBtn;
    private TextView pauseBtn;
    private TextView continueBtn;
    private TextView endBtn;
    private TextView Enable_btn;

    private ArrayAdapter<String> adapterMap;
    private String resultMapName;
    private float startX;
    private float startY;
    private float startYaw;
    private float width;
    private float height;
    private float resolution;
    private String path;
    private String border;
    private String obstacales;
    private ArrayList<float[]> points1;
    private ArrayList<ArrayList<float[]>> points2;
    private Bitmap startIcon, endIcon, CarImage;
    private AlertDialog alertPlanParametersDialog;
    private Dialog loadingDialog;
    private Dialog loadingDialog_;

    private boolean isonUpdateButton = true;
    private boolean isShowInputDialog = true;
    private boolean isonPlanClick = true;
    private boolean isonPhotoAdd = true;
    private boolean isonStartClick = true;
    private boolean isonSetStartPointClick = true;
    //    private boolean setPoint = false;
    private boolean isonPauseClick = true;
    private boolean isonContinueClick = true;
    private boolean isonEndClick = true;
    private boolean isonMotorOnClick = true;
    private boolean isonRiseClick = true;
    private boolean isonMaintainClick = true;
    private boolean isonDeclineClick = true;
    private boolean isonBorrowStartClick = true;
    private boolean isonBorrowStopClick = true;
    private String position = "";

    private String mapNameWeb = "";
    private boolean ismapNameWeb = false;
    private String lastSentData = "";
    private int index = 1;
    private int indexDevice = 1;
    private double[] numbers;

    private Handler handlerJoystick = new Handler(Looper.getMainLooper());
    private Runnable sendRunnable;
    private boolean isSending = false;

    private int mapNameReceiveCount = 0; // 类里定义一个变量

    private int joy_hz = 200; //摇杆发送时间间隔,ms
    private long joy_pre_send_time = 0; //操作杆上次发送数据的时间
    private long joy_pre_end_time = 0; //joystickend时间

    private JSONArray resultArray;

    private boolean isShowIsMap = false;
    private boolean isOffline = true;
    private boolean isAdd = false;

    private boolean isMapNanme = true;

    private List<Integer> selectedPositions = new ArrayList<>();

    private TextView updateButton;
    private TextView stopUpdateButton;
    private TextView OperationBtn;
    private TextView drawGroup1Button;
    private TextView drawGroup2Button;

    private Handler handler = new Handler();
    private Runnable heartBeatRunnable = new Runnable() {
        @Override
        public void run() {
            Log.i(TAG, "heartBeatRunnable: =================================" + heartbeats);
            Log.i(TAG, "heartBeatRunnable: =================================" + MoveAction);

            if (!heartbeats) {
                Log.i(TAG, "run: 心跳已关闭");
                stopHeartBeat();
                return;
            }
            sendHeartBeat();  // 发送心跳数据
            handler.postDelayed(this, 500); // 1s 后再次执行
        }
    };
    private String mapImg;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Objects.requireNonNull(getSupportActionBar()).hide();  // 隐藏 ActionBar
        setContentView(R.layout.activity_operation);

        SharedPreferences sharedPreferences = getSharedPreferences("AppPreferences", MODE_PRIVATE);
        tokenStr = sharedPreferences.getString("token", "");  // 获取 token，默认值为 null
        orgid = sharedPreferences.getString("orgid", "");
        userNmae = sharedPreferences.getString("username", "");
        headers = new HashMap<>();
        headers.put("X-Access-Token", tokenStr);

        SharedPreferences prefs = getSharedPreferences("Settings", MODE_PRIVATE);
        language = prefs.getString("language", "ko");
//        setAppLocale(language);
//        Log.i(TAG, "onCreate: ========================" + language);


        prompt = findViewById(R.id.prompt);
        joystick_layout = findViewById(R.id.joystick_layout);
        seekBar_layout = findViewById(R.id.seekBar);

        //切换页面 Initialize TabLayout and ViewPager2
        tabLayout = findViewById(R.id.tabLayout);
        viewPager = findViewById(R.id.viewPager);
        // Set up ViewPager with an adapter
        viewPagerAdapter = new ViewPagerAdapter(this);
        viewPager.setAdapter(viewPagerAdapter);

        viewPager.setOffscreenPageLimit(2);  // 预加载相邻的页面

        // Link TabLayout with ViewPager2
        new TabLayoutMediator(tabLayout, viewPager, (tab, position) -> {
            // Set tab titles based on position
            switch (position) {
                case 0:
                    tab.setText(R.string.running_state);
                    break;
                case 1:
                    tab.setText(R.string.feedback_log);
                    break;
            }
        }).attach();


        bottom_sheet = findViewById(R.id.bottom_sheet);
        expand = findViewById(R.id.expand);
        fold = findViewById(R.id.fold);
        startIcon = BitmapFactory.decodeResource(getResources(), R.mipmap.start);
        endIcon = BitmapFactory.decodeResource(getResources(), R.mipmap.end);
        CarImage = BitmapFactory.decodeResource(getResources(), R.mipmap.car);


        SeekBar seekBar = findViewById(R.id.seekBarNum); // 获取 SeekBar 实例
        TextView progressText = findViewById(R.id.progressText);

        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                // 当进度变化时，获取当前进度
                currentProgress = progress;
                progressText.setText(progress + "");

            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
                // 当开始拖动时调用
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
                // 当停止拖动时调用
            }
        });


        joystickView = findViewById(R.id.joystickView);


        // 获取屏幕宽度
        DisplayMetrics displayMetrics = new DisplayMetrics();
        getWindowManager().getDefaultDisplay().getMetrics(displayMetrics);
        int screenWidth = displayMetrics.widthPixels;


        int size = (int) (screenWidth * 0.25);
        joystickView.getLayoutParams().width = size;
        joystickView.getLayoutParams().height = size;
        joystickView.requestLayout();  // 刷新布局

        //摇杆数据获取
        gueryJoyStick();
        queryDevice();
        queryMap();


        customView = findViewById(R.id.customView);

        updateButton = findViewById(R.id.updateButton);
        stopUpdateButton = findViewById(R.id.stopUpdateButton);
        OperationBtn = findViewById(R.id.OperationBtn);

        drawGroup1Button = findViewById(R.id.drawGroup1Button);
        drawGroup2Button = findViewById(R.id.drawGroup2Button);
        setupButtonEffect(drawGroup2Button);
        setupButtonEffect(drawGroup1Button);

        drawGroup1Button.setOnClickListener(v -> {
            isAdd = true;

            ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.start_framing), Color.parseColor("#1677ff"));

            customView.startDrawingGroup1();

            //禁用其他按钮
            //修改问绿色按钮

            updateButton.setBackgroundResource(R.drawable.operation_btn_prohibit);
            updateButton.setEnabled(false);
            stopUpdateButton.setBackgroundResource(R.drawable.operation_btn_prohibit);
            stopUpdateButton.setEnabled(false);
            drawGroup1Button.setBackgroundResource(R.drawable.avticity_green);
            drawGroup1Button.setText(R.string.drawing_borders_ing);
            drawGroup2Button.setBackgroundResource(R.drawable.operation_btn_prohibit);
            drawGroup2Button.setEnabled(false);
            OperationBtn.setBackgroundResource(R.drawable.operation_btn_prohibit);
            OperationBtn.setEnabled(false);


        });

        drawGroup2Button.setOnClickListener(v -> {
            isAdd = true;

            ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.start_drawing_obstacles), Color.parseColor("#1677ff"));

            customView.startDrawingGroup2();

            updateButton.setBackgroundResource(R.drawable.operation_btn_prohibit);
            updateButton.setEnabled(false);
            stopUpdateButton.setBackgroundResource(R.drawable.operation_btn_prohibit);
            stopUpdateButton.setEnabled(false);
            drawGroup1Button.setBackgroundResource(R.drawable.operation_btn_prohibit);
            drawGroup1Button.setEnabled(false);
            drawGroup2Button.setBackgroundResource(R.drawable.avticity_green);
            drawGroup2Button.setText(R.string.drawing_obstacles_ing);
            OperationBtn.setBackgroundResource(R.drawable.operation_btn_prohibit);
            OperationBtn.setEnabled(false);
        });

        startBtn = findViewById(R.id.start_btn);
        setPointBtn = findViewById(R.id.setPoint_btn);
        pauseBtn = findViewById(R.id.pause_btn);
        continueBtn = findViewById(R.id.continue_btn);
        endBtn = findViewById(R.id.end_btn);
        Enable_btn = findViewById(R.id.Enable_btn);


        loadingDialog = new Dialog(this);
        loadingDialog.setContentView(R.layout.dialog_loading);
        loadingDialog.setCancelable(false);
        if (loadingDialog.getWindow() != null) {
            loadingDialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }


        setupButtonEffect(updateButton);

        setupButtonEffect(stopUpdateButton);
        setupButtonEffect(startBtn);
        setupButtonEffect(setPointBtn);
        setupButtonEffect(pauseBtn);
        setupButtonEffect(continueBtn);
        setupButtonEffect(endBtn);
        setupButtonEffect(Enable_btn);


        ImageView lift_rise = findViewById(R.id.lift_rise);
        setupButtonEffect(lift_rise);
        ImageView lift_maintain = findViewById(R.id.lift_maintain);
        setupButtonEffect(lift_maintain);
        ImageView lift_decline = findViewById(R.id.lift_decline);
        setupButtonEffect(lift_decline);
        ImageView borrow_start = findViewById(R.id.borrow_start);
        setupButtonEffect(borrow_start);
        ImageView borrow_stop = findViewById(R.id.borrow_stop);
        setupButtonEffect(borrow_stop);

        setupButtonEffect(OperationBtn);
        TextView onPhotoAdd = findViewById(R.id.onPhotoAdd);
        setupButtonEffect(onPhotoAdd);
        TextView toggle_button = findViewById(R.id.toggle_button);
        setupButtonEffect(toggle_button);
        ImageView setup = findViewById(R.id.setup);
        setupButtonEffect(setup);

        webSocketUtil = WebSocketUtil.getInstance();


        loadingDialog_ = new Dialog(this);
        loadingDialog_.setContentView(R.layout.dialog_loading);
        loadingDialog_.setCancelable(false);
        if (loadingDialog_.getWindow() != null) {
            loadingDialog_.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }

        ProgressBar progressBar = loadingDialog_.findViewById(R.id.progressBar);
        TextView textContent = loadingDialog_.findViewById(R.id.textContent);

        Animation rotateAnimation = AnimationUtils.loadAnimation(this, R.anim.rotate_animation);

        progressBar.startAnimation(rotateAnimation);
        textContent.setText(R.string.Starting_please_wait);
        loadingDialog_.show();


        Timer timer = new Timer();
        timer.schedule(new TimerTask() {
            @Override
            public void run() {
                loadingDialog_.dismiss();
                // 获取 ProgressBar 组件
                ProgressBar progressBar = loadingDialog_.findViewById(R.id.progressBar);

                progressBar.clearAnimation();
                runOnUiThread(() -> {
                    isMapPhoto(removeExtension(mapId));
                });


            }
        }, 10_000); // 延迟 10 秒

    }


    public void gueryJoyStick() {

        joystickView.setOnJoystickMoveListener(new JoystickView.OnJoystickMoveListener() {
            @Override
            public void onJoystickMove(float xPercent, float yPercent) {

                int hz = joy_hz;  // Replace with actual way to get 'joy_hz'
                long pre_time = joy_pre_send_time;
                long now = System.currentTimeMillis();  // Get current time in milliseconds

                if ((now - pre_time > hz) && (now - joy_pre_end_time > 100)) {
                    joy_pre_send_time = now;


                    double val = 0;
                    int speed = 0;
                    if (xPercent > 0 && yPercent > 0) {
//                    val = Math.atan(yPercent / xPercent);
                        val = -Math.atan(xPercent / yPercent);
                        speed = currentProgress * -1;
                    } else if (xPercent < 0 && yPercent > 0) {
//                    val = Math.atan(yPercent / xPercent);
                        val = -Math.atan(xPercent / yPercent);
                        speed = currentProgress * -1;
                    } else if (xPercent < 0 && yPercent < 0) {
                        val = Math.atan(xPercent / yPercent);
                        speed = currentProgress * 1;
                    } else if (xPercent > 0 && yPercent < 0) {
                        val = Math.atan(xPercent / yPercent);
                        speed = currentProgress * 1;
                    } else {
                        val = 0;
                        speed = 0;

                    }

                    if (yPercent != 0) {
                        Log.i(TAG, "onJoystickMove: 发送");

                        try {
                            JSONObject loginJson = new JSONObject();
                            loginJson.put("speed", speed);

                            loginJson.put("angle", val);
                            jsonBodyMove = loginJson.toString();
                            HttpUtil.post(ApiConstants.MOVE_POST(), jsonBodyMove, headers, language, new HttpUtil.HttpCallback() {
                                @Override
                                public void onSuccess(String response) {
                                    Log.i(TAG, "onSuccess: 成功！");
                                }

                                @Override
                                public void onFailure(String error) {
                                    Log.i(TAG, "onSuccess: 失败！");
                                    Log.i(TAG, "onFailure: ========" + error);
                                }
                            });


                            if (!heartbeats && MoveType) {

                                heartbeats = true;
                                handler.post(heartBeatRunnable);
                            }

                        } catch (JSONException e) {
                            throw new RuntimeException(e);
                        }
                    } else {
                        Log.i(TAG, "onJoystickMove: ++++++++++++++++" + yPercent);
                    }
                }


            }

            @Override
            public void onJoystickEnd() {
                Log.i(TAG, "onJoystickEnd: ================" + joy_pre_end_time);
                Log.i(TAG, "onJoystickEnd: ================松开");
                joystickView.changeBtnColor();
                joy_pre_end_time = System.currentTimeMillis();
                try {
                    JSONObject loginJson = new JSONObject();
                    loginJson.put("speed", 0);
                    loginJson.put("angle", 0);
                    jsonBodyMove = loginJson.toString();

                    HttpUtil.post(ApiConstants.MOVE_POST(), jsonBodyMove, headers, language, new HttpUtil.HttpCallback() {
                        @Override
                        public void onSuccess(String response) {
//                                    Log.i(TAG, "onFailure: ========" + response);
                        }

                        @Override
                        public void onFailure(String error) {
                            Log.i(TAG, "onFailure: ========" + error);
                            Log.i(TAG, "onFailure: =================================" + heartbeats);
                            Log.i(TAG, "onFailure: =================================" + MoveAction);
                        }
                    });

                    if (!heartbeats && MoveType) {

                        heartbeats = true;
                        handler.post(heartBeatRunnable);
                    }
                } catch (JSONException e) {
                    throw new RuntimeException(e);
                }
            }


            @Override
            public void onArrowClick(String direction) {
                // 处理箭头点击事件
                switch (direction) {
                    case "UP":
                        try {
                            JSONObject loginJson = new JSONObject();
                            loginJson.put("speed", currentProgress);
                            loginJson.put("angle", 0 * (Math.PI / 180));
                            jsonBodyMove = loginJson.toString();

                            HttpUtil.post(ApiConstants.MOVE_POST(), jsonBodyMove, headers, language, new HttpUtil.HttpCallback() {
                                @Override
                                public void onSuccess(String response) {
                                    Log.i(TAG, "onFailure: ========" + response);
                                }

                                @Override
                                public void onFailure(String error) {
                                    Log.i(TAG, "onFailure: ========" + error);
//                                    Log.i(TAG, "onFailure: =================================" +heartbeats);
//                                    Log.i(TAG, "onFailure: =================================" +MoveAction);
                                }
                            });
                            Log.i(TAG, "onFailure: =================================" + heartbeats);
                            Log.i(TAG, "onFailure: =================================" + MoveAction);

                            if (!heartbeats && MoveType) {
                                Log.i(TAG, "onArrowClick: ++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++==");

                                heartbeats = true;
                                handler.post(heartBeatRunnable);
                            }
                        } catch (JSONException e) {
                            throw new RuntimeException(e);
                        }

                        break;
                    case "DOWN":

                        try {
                            JSONObject loginJson = new JSONObject();
                            loginJson.put("speed", -currentProgress);
                            loginJson.put("angle", 0 * (Math.PI / 180));
                            jsonBodyMove = loginJson.toString();

                            HttpUtil.post(ApiConstants.MOVE_POST(), jsonBodyMove, headers, language, new HttpUtil.HttpCallback() {
                                @Override
                                public void onSuccess(String response) {
//                                    Log.i(TAG, "onFailure: ========" + response);
                                }

                                @Override
                                public void onFailure(String error) {
                                    Log.i(TAG, "onFailure: ========" + error);
                                }
                            });

                            if (!heartbeats && MoveType) {

                                heartbeats = true;
                                handler.post(heartBeatRunnable);
                            }
                        } catch (JSONException e) {
                            throw new RuntimeException(e);
                        }

                        break;
                    case "LEFT":
//                        Log.d("Joystick", "左箭头被点击");
                        try {
                            JSONObject loginJson = new JSONObject();
                            loginJson.put("speed", currentProgress);
                            loginJson.put("angle", 90 * (Math.PI / 180));
                            jsonBodyMove = loginJson.toString();
                            HttpUtil.post(ApiConstants.MOVE_POST(), jsonBodyMove, headers, language, new HttpUtil.HttpCallback() {
                                @Override
                                public void onSuccess(String response) {
//                                    Log.i(TAG, "onFailure: ========" + response);
                                }

                                @Override
                                public void onFailure(String error) {
                                    Log.i(TAG, "onFailure: ========" + error);
                                }
                            });

                            if (!heartbeats && MoveType) {

                                heartbeats = true;
                                handler.post(heartBeatRunnable);
                            }
                        } catch (JSONException e) {
                            throw new RuntimeException(e);
                        }
                        break;
                    case "RIGHT":
//                        Log.d("Joystick", "右箭头被点击");
                        try {
                            JSONObject loginJson = new JSONObject();
                            loginJson.put("speed", currentProgress);
                            loginJson.put("angle", -90 * (Math.PI / 180));
                            jsonBodyMove = loginJson.toString();
                            HttpUtil.post(ApiConstants.MOVE_POST(), jsonBodyMove, headers, language, new HttpUtil.HttpCallback() {
                                @Override
                                public void onSuccess(String response) {
//                                    Log.i(TAG, "onFailure: ========" + response);
                                }

                                @Override
                                public void onFailure(String error) {
                                    Log.i(TAG, "onFailure: ========" + error);
                                }
                            });

                            if (!heartbeats && MoveType) {

                                heartbeats = true;
                                handler.post(heartBeatRunnable);
                            }
                        } catch (JSONException e) {
                            throw new RuntimeException(e);
                        }
                        break;
                    case "CENTER":
                        joystickView.changeBtnColor();
                        try {
                            JSONObject loginJson = new JSONObject();
                            loginJson.put("speed", 0);
                            loginJson.put("angle", 0);
                            jsonBodyMove = loginJson.toString();
                            HttpUtil.post(ApiConstants.MOVE_POST(), jsonBodyMove, headers, language, new HttpUtil.HttpCallback() {
                                @Override
                                public void onSuccess(String response) {
//                                    Log.i(TAG, "onFailure: ========" + response);
                                }

                                @Override
                                public void onFailure(String error) {
                                    Log.i(TAG, "onFailure: ========" + error);
                                }
                            });

                            if (!heartbeats && MoveType) {

                                heartbeats = true;
                                handler.post(heartBeatRunnable);
                            }
                        } catch (JSONException e) {
                            throw new RuntimeException(e);
                        }
                        break;

                }
            }

        });
    }

    // 发送心跳包
    private void sendHeartBeat() {

//        Log.i(TAG, "sendHeartBeat: =======" + jsonBodyMove);
        if (MoveAction) return;

        MoveAction = true;
        Log.i(TAG, "Joystick: 发送" + jsonBodyMove);
        HttpUtil.post(ApiConstants.MOVE_POST(), jsonBodyMove, headers, language, new HttpUtil.HttpCallback() {
            @Override
            public void onSuccess(String response) {
                Log.d("Joystick", "POST 请求成功: " + response);
                try {
                    JSONObject jsonObject = new JSONObject(response);
                    int status = jsonObject.getInt("status");
                    if (status == 200) {
                        MoveAction = false;

                    } else {
                        fetchDeviceStatusOnError();

                    }
                } catch (JSONException e) {
                    MoveType = false;
                    MoveAction = false;
                    heartbeats = false;
                    updateStatusDot(false);
                }


            }

            @Override
            public void onFailure(String error) {
                Log.i(TAG, "onFailure: ========" + error);
                fetchDeviceStatusOnError();
            }
        });


    }

    // 停止心跳
    public void stopHeartBeat() {
        Log.i(TAG, "stopHeartBeat: ========结束心跳");

        heartbeats = false;
        MoveAction = false;
        joystickView.changeBtnColor();
        handler.removeCallbacks(heartBeatRunnable);

        JSONObject loginJson = new JSONObject();
        try {
            loginJson.put("speed", 0);
            loginJson.put("angle", 0);
            jsonBodyMove = loginJson.toString();

            HttpUtil.post(ApiConstants.MOVE_POST(), jsonBodyMove, headers, language, new HttpUtil.HttpCallback() {
                @Override
                public void onSuccess(String response) {
//                                    Log.i(TAG, "onFailure: ========" + response);
                }

                @Override
                public void onFailure(String error) {
                    Log.i(TAG, "onFailure: ========" + error);
                }
            });


        } catch (JSONException e) {
            Log.i(TAG, "stopHeartBeat: ========结束心跳问题");
        }


    }

    private void updateStatusDot(boolean isOnline) {
        View statusDot = findViewById(R.id.statusDot);
        statusDot.setSelected(isOnline);
    }

    private void fetchDeviceStatusOnError() {
        HttpUtil.get(ApiConstants.DEVICE_DETAIL_POST(), headers, language, new HttpUtil.HttpCallback() {
            @Override
            public void onSuccess(String response) {
                try {
                    JSONObject jsonObject = new JSONObject(response);
                    JSONObject result = jsonObject.getJSONObject("result");
                    JSONObject deviceState = result.getJSONObject("state");
                    String deviceTypeText = deviceState.getString("text");
                    if (deviceTypeText.equals("Online") || deviceTypeText.equals("在线")) {
                        MoveAction = false;
                        MoveType = true;
                        updateStatusDot(true);
                    } else {
                        MoveType = false;
                        MoveAction = false;
                        heartbeats = false;
                        updateStatusDot(false);
                    }

                } catch (JSONException e) {
                    MoveType = false;
                    MoveAction = false;
                    heartbeats = false;
                    updateStatusDot(false);
                }


            }

            @Override
            public void onFailure(String error) {
                MoveType = false;
                MoveAction = false;
                heartbeats = false;
                updateStatusDot(false);

            }
        });

    }

    public void queryDevice() {
        if (heartbeats) {
            stopHeartBeat();
        }

        //获取设备
        try {
            // 创建 terms 数组
            JSONArray termsArray = new JSONArray();
            JSONObject termObject = new JSONObject();
            termObject.put("column", "id$in-dimension$device");

            // 创建 value 数组并添加数据
            JSONArray valueArray = new JSONArray();
            valueArray.put(orgid);

            // 将 value 数组放入 termObject
            termObject.put("value", valueArray);
            termsArray.put(termObject);

            // 创建 sorts 数组
            JSONArray sortsArray = new JSONArray();
            JSONObject sortObject = new JSONObject();
            sortObject.put("name", "createTime");
            sortObject.put("order", "desc");
            sortsArray.put(sortObject);

            // 创建最终的 JSON 对象
            JSONObject finalJson = new JSONObject();
            finalJson.put("terms", termsArray);
            finalJson.put("paging", false);
            finalJson.put("sorts", sortsArray);

            // 转换为 JSON 字符串
            String jsonBody = finalJson.toString();

            HttpUtil.post(ApiConstants.DEVICE_QUERY_POST, jsonBody, headers, language, new HttpUtil.HttpCallback() {
                @Override
                public void onSuccess(String response) {

                    try {
                        deviceSpinner = findViewById(R.id.deviceSpinner);
                        // 解析 JSON 响应
                        JSONObject jsonObject = new JSONObject(response);
                        JSONArray resultArray = jsonObject.getJSONArray("result");

                        // 创建 ArrayList 来存储设备名称
                        ArrayList<String> deviceNames = new ArrayList<>();
                        final ArrayList<HashMap<String, Object>> deviceList = new ArrayList<>();

                        for (int i = 0; i < resultArray.length(); i++) {
                            JSONObject deviceObject = resultArray.getJSONObject(i);

                            // 获取字段
                            String id = deviceObject.getString("id");
                            String name = deviceObject.getString("name");
                            String productId = deviceObject.getString("productId");

                            // 获取 deviceType 内部对象
                            JSONObject deviceType = deviceObject.getJSONObject("state");
                            String deviceTypeText = deviceType.getString("text");
                            String deviceTypeValue = deviceType.getString("value");

                            // 存储设备数据到 HashMap
                            HashMap<String, Object> deviceMap = new HashMap<>();
                            deviceMap.put("id", id);
                            deviceMap.put("name", name);
                            deviceMap.put("deviceTypeText", deviceTypeText);
                            deviceMap.put("deviceTypeValue", deviceTypeValue);
                            deviceMap.put("productId", productId);

                            Log.w("dyh", "1 :" + productId);
                            Log.w("dyh", "2 :" + deviceTypeText);
                            Log.w("dyh", "3 :" + deviceTypeValue);

                            deviceList.add(deviceMap);
                            deviceNames.add(name);  // 提取设备名称用于下拉菜单显示
                        }
                        Log.w("dyh", "3 :" + deviceNames.size());
                        // 使用 ArrayAdapter 将设备名称填充到 Spinner 中
                        ArrayAdapter<String> adapter = new ArrayAdapter<>(OperationActivity.this, android.R.layout.simple_spinner_item, deviceNames);
                        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

                        deviceSpinner.setAdapter(adapter);

                        // 设置 Spinner 选项选择监听器（如果需要）
                        deviceSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                            @Override
                            public void onItemSelected(AdapterView<?> parentView, View selectedItemView, int position, long id) {
                                // 获取选中的设备
                                HashMap<String, Object> selectedDevice = deviceList.get(position);
                                // 处理选中的设备信息
                                deviceId = selectedDevice.get("id").toString();
                                deviceName = selectedDevice.get("name").toString();
                                productId = selectedDevice.get("productId").toString();
                                deviceTypeText = selectedDevice.get("deviceTypeText").toString();

                                if (heartbeats) {
                                    stopHeartBeat();
                                }
//                                MoveAction = false;
//                                heartbeats = false;
                                MoveType = deviceTypeText.equals("Online") || deviceTypeText.equals("在线");
                                // 你可以在这里执行一些操作，比如显示设备详细信息等
                                Log.i(TAG, "onItemSelected: ====================" + deviceId);
                                ApiConstants.setDeviceId(deviceId);
                                Log.i(TAG, "onItemSelected: ====================" + deviceName);
                                Log.i(TAG, "onItemSelected: ====================" + MoveType);
                                Log.i(TAG, "onItemSelected: ====================" + deviceTypeText);
                                customView.clearCar();

//                                joystickView.changeBtnColor();
//                                if (isdisplayMap && deitl != null && mapId != null && !deitl.isEmpty() && !mapId.isEmpty()) {
//                                    uploadPath(deitl, path, removeExtension(mapId));
//                                    Log.i(TAG, "onItemSelected: +++++++++++++++++++++++++++++++++++++++++++++++++++++在开始扫描开启后切换地图");
//                                    isdisplayMap = false;
//                                    joystick_layout.setVisibility(View.GONE);
//                                    seekBar_layout.setVisibility(View.GONE);
//                                    prompt.setText("");
//                                    isMapId = mapId;
//                                }
//                                if (mapId.equals(isMapId)) {
//                                    isdisplayMap = true;
//                                    prompt.setText(getString(R.string.construction_process));
//                                    customView.clearPoints();
//                                    customView.stopPainting();
//                                    customView.clearPath();
//                                    isMapId = "";
//                                }

                                device_detail();
                                connectWebSocket1(productId);


                            }


                            @Override
                            public void onNothingSelected(AdapterView<?> parentView) {
                                // Do nothing if nothing is selected
                                Log.i(TAG, "onNothingSelected: ========================");
                            }
                        });


                    } catch (JSONException e) {
                        ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.request_failed), Color.parseColor("#F44336"));
                    }
                }

                @Override
                public void onFailure(String error) {
                    if (error.contains("<html>")) {
                        ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.err_message1), Color.parseColor("#F44336"));
                    } else {
                        try {
                            JSONObject errJson = new JSONObject(error);
                            String errorMessage = errJson.optString("message", getString(R.string.request_failed));
                            ToastUtils.showCustomToast(OperationActivity.this, errorMessage, Color.parseColor("#F44336"));
                        } catch (JSONException e) {
                            ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.request_failed), Color.parseColor("#F44336"));
                            Log.e("HTTP", "JSON解析错误", e); // Log the exception for debugging
                        }
                    }

                }
            });
        } catch (JSONException e) {
            ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.format_error), Color.parseColor("#FF9800"));
        }

    }

    //设备在线不在线
    public void device_detail() {
        HttpUtil.get(ApiConstants.queryDevice_detail(), headers, language, new HttpUtil.HttpCallback() {
            @Override
            public void onSuccess(String response) {
                try {
                    JSONObject jsonObject = new JSONObject(response);
                    JSONObject resultArray = jsonObject.getJSONObject("result");
                    JSONObject state = resultArray.getJSONObject("state");
                    String text = state.getString("text");
                    MoveType = text.equals("Online") || text.equals("在线");


                    updateStatusDot(text.equals("Online") || text.equals("在线"));

                } catch (JSONException e) {
                    updateStatusDot(false);
                }


            }

            @Override
            public void onFailure(String error) {
                Log.i(TAG, "onFailure: =============设备在线不在线获取失败");
                updateStatusDot(false);

            }
        });


    }

    //点击获取更新设备在线不在线
    public void onStatusDotClike(View view) {
        device_detail();
//        connectWebSocket1(productId);
    }

    public void connectWebSocket1(String productId) {
//        showLoading();
        ismapNameWeb = false;
        index = 1;
        startBtn.setEnabled(false);
        startBtn.setBackgroundResource(R.drawable.operation_btn_prohibit);
        setPointBtn.setEnabled(false);
        setPointBtn.setBackgroundResource(R.drawable.operation_btn_prohibit);
        pauseBtn.setEnabled(false);
        pauseBtn.setBackgroundResource(R.drawable.operation_btn_prohibit);
        continueBtn.setEnabled(false);
        continueBtn.setBackgroundResource(R.drawable.operation_btn_prohibit);
        endBtn.setEnabled(false);
        endBtn.setBackgroundResource(R.drawable.operation_btn_prohibit);
        Enable_btn.setEnabled(false);
        Enable_btn.setBackgroundResource(R.drawable.operation_btn_prohibit);


        if (webSocketUtil != null) {
            Log.i(TAG, "connectWebSocket1: 清除");
            webSocketUtil.unsubscribeFromTopics();

            webSocketUtil.closeConnection();
        }

        String wsUrl = "wss://" + ApiConstants.BASE_WEBS_URL + "/wss/messaging/" + tokenStr + "?:X_Access_Token=" + tokenStr;
        webSocketUtil.connectToWebSocket(wsUrl);


        // 连接 WebSocket

        try {
            // 订阅属性
            String val = "/dashboard/device/" + productId + "/properties/realTime";
            JSONObject device = new JSONObject();
            device.put("deviceId", deviceId);
            List<String> idList = Arrays.asList("memory", "bms", "position", "rtkMod", "rightMotor", "leftMotor", "mapImg", "mapName", "temperature", "humidity", "nh3", "co2", "h2s");
            JSONArray properties = new JSONArray(idList);
            device.put("properties", properties);
            device.put("history", 1);

            // 创建 value 对象
            JSONObject value = new JSONObject();
            value.put("id", "instance-info-property-" + deviceId + "-" + productId + "-memory-bms-position-rtkMod-rightMotor-leftMotor-mapImg-mapName-temperature-humidity-nh3-co2-h2s");
            value.put("topic", val);
            value.put("parameter", device);
            value.put("type", "sub");
            value.put("terms", "[{\"column\":\"deviceId\",\"termType\":\"eq\",\"value\":" + deviceId + "}]}");

            // 转换为 JSON 字符串
            String data = value.toString();


            //订阅事件
            String id = "instance-info-event-" + deviceId + "-" + productId;
            String topic = "/dashboard/device/" + productId + "/events/realTime";

            JSONObject parameter = new JSONObject();
            parameter.put("deviceId", deviceId);
            // 创建 value 对象
            JSONObject eventData = new JSONObject();
            eventData.put("id", id);
            eventData.put("topic", topic);
            eventData.put("parameter", parameter);
            eventData.put("type", "sub");

            eventData.put("terms", "[{\"column\":\"deviceId\",\"termType\":\"eq\",\"value\":" + deviceId + "}]}");

            // 转换为 JSON 字符串
            String dataEvent = eventData.toString();
            webSocketUtil.clearStringList();
            webSocketUtil.addToStringList(data);
            webSocketUtil.addToStringList(dataEvent);


//            webSocketUtil.sendMessage(data);
//            webSocketUtil.sendMessage(dataEvent);


        } catch (JSONException e) {
            ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.format_error), Color.parseColor("#FF9800"));
        }

    }

    public void queryMap() {
        try {
            // 创建 sorts 数组
            JSONArray sortsArray = new JSONArray();
            JSONObject sortObject = new JSONObject();
            sortObject.put("name", "createTime");
            sortObject.put("order", "desc");
            sortsArray.put(sortObject);

            // 创建最终的 JSON 对象
            JSONObject finalJson = new JSONObject();
            finalJson.put("paging", false);
            finalJson.put("sorts", sortsArray);

            // 转换为 JSON 字符串
            String jsonBody = finalJson.toString();

            Log.w("dyh", "111 : " + finalJson);
            Log.w("dyh", "111 : " + jsonBody);

            HttpUtil.post(ApiConstants.PHOTO_QUERY_POST, jsonBody, headers, language, new HttpUtil.HttpCallback() {
                @Override
                public void onSuccess(String response) {
                    try {
                        Log.i(TAG, "onSuccess: =========" + response);
                        mapSpinner = findViewById(R.id.mapSpinner);

                        // 解析 JSON 响应
                        JSONObject jsonObject = new JSONObject(response);
                        resultArray = jsonObject.getJSONArray("result");


                        ArrayList<String> mapNames = new ArrayList<>();
                        mapList = new ArrayList<>();

                        for (int i = 0; i < resultArray.length(); i++) {
                            JSONObject mapObject = resultArray.getJSONObject(i);

                            // 获取字段
                            String id = mapObject.getString("id");
                            String name = mapObject.getString("mapName");
                            String mapId = mapObject.getString("mapId");


                            // 存储设备数据到 HashMap
                            HashMap<String, Object> photoMap = new HashMap<>();
                            photoMap.put("id", id);
                            photoMap.put("name", name);
                            photoMap.put("mapId", mapId);


                            mapList.add(photoMap);
                            mapNames.add(name);  // 提取设备名称用于下拉菜单显示
                        }

                        Log.w("dyh", "111 : " + mapNames.size());
                        // 使用 ArrayAdapter 将设备名称填充到 Spinner 中
                        adapterMap = new ArrayAdapter<>(OperationActivity.this, android.R.layout.simple_spinner_item, mapNames);
                        adapterMap.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

                        mapSpinner.setAdapter(adapterMap);

                        //设置 Spinner 选项选择监听器（如果需要）
                        mapSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                            @Override
                            public void onItemSelected(AdapterView<?> parentView, View selectedItemView, int position, long id) {
                                if (heartbeats) {
                                    stopHeartBeat();
                                }
//                                Log.i(TAG, "onItemSelected:mapSpinnerIndex " + mapSpinnerIndex);
//                                Log.i(TAG, "onItemSelected:position " + position);
//                                mapSpinnerPosition = position;

                                Log.i(TAG, "onItemSelected: " + parentView);
                                Log.i(TAG, "onItemSelected: " + selectedItemView);
                                Log.i(TAG, "onItemSelected: " + position);
                                Log.i(TAG, "onItemSelected: " + id);
                                selectedPositions.add(position);


                                // 获取选中的设备
                                HashMap<String, Object> selectedMap = mapList.get(position);
                                // 处理选中的设备信息
                                Id = selectedMap.get("id").toString();

//                                selectMap(Id,num);
                                if (isMapNanme) {
                                    selectMap(Id, 0);
                                } else {
                                    selectMap(Id, 1);
                                    isMapNanme = true;
                                }


                            }

                            @Override
                            public void onNothingSelected(AdapterView<?> parentView) {
                                // Do nothing if nothing is selected
                                Log.i(TAG, "onNothingSelected: ========================");
                            }
                        });


                    } catch (JSONException e) {
                        runOnUiThread(() -> {
                            hideLoading();
                        });
                        ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.request_failed), Color.parseColor("#F44336"));
                    }
                }

                @Override
                public void onFailure(String error) {

                    if (error.contains("<html>")) {
                        ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.err_message1), Color.parseColor("#F44336"));
                    } else {
                        try {
                            JSONObject errJson = new JSONObject(error);
                            String errorMessage = errJson.optString("message", getString(R.string.request_failed));
                            ToastUtils.showCustomToast(OperationActivity.this, errorMessage, Color.parseColor("#F44336"));
                        } catch (JSONException e) {
                            ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.request_failed), Color.parseColor("#F44336"));
                            Log.e("HTTP", "JSON解析错误", e); // Log the exception for debugging
                        }
                    }

                }
            });
        } catch (JSONException e) {
            ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.format_error), Color.parseColor("#FF9800"));
        }


    }

    //选择地图
    public void selectMap(String id, int num) {
        Log.w("111", id);
        HttpUtil.get(ApiConstants.MAPPHOTO_GET(id), headers, language, new HttpUtil.HttpCallback() {
            @Override
            public void onSuccess(String response) {
                Log.d("HTTP", "POST 请求成功: " + response);

                try {
                    JSONObject jsonObject = new JSONObject(response);  // jsonStr 是你的原始字符串
                    JSONObject resultObject = jsonObject.getJSONObject("result");

                    mapId = resultObject.getString("mapId");
                    mapName = resultObject.getString("mapName");
                    deitl = resultObject.toString();

//                    Log.i("TAG", "mapId: " + mapId);
//                    Log.i("TAG", "mapName: " + mapName);
//                    Log.i("TAG", "detail原始字符串: " + deitl);


                    path = null;
                    border = null;
                    obstacales = null;
                    customView.clearPoints();


                    try {
                        JSONObject deitlJosn = new JSONObject(deitl);


                        String detail = deitlJosn.getString("detail");

                        JSONObject detailson = new JSONObject(detail);


//                        startX = Float.parseFloat(detailson.getString("startX"));
//                        startY = Float.parseFloat(detailson.getString("startY"));
//
//                        height = Float.parseFloat(detailson.getString("height"));
//                        border = deitlJosn.getString("border");
//
//                        obstacales = deitlJosn.getString("obstacales");
//
//
//                        path = deitlJosn.getString("path");
                        startX = Float.parseFloat(detailson.optString("startX", "0"));
                        startY = Float.parseFloat(detailson.optString("startY", "0"));
                        height = Float.parseFloat(detailson.optString("height", "0"));

                        border = deitlJosn.optString("border", "");
                        obstacales = deitlJosn.optString("obstacales", "");
                        path = deitlJosn.optString("path", "");


//                        Log.i(TAG, "onSuccess: ============" + border);
//                        Log.i(TAG, "onSuccess: ============" + obstacales);


                    } catch (JSONException e) {
                        customView.clearPath();
                    }

                    Log.w("dyh", deitl);
                    Log.w("dyh", path);
                    Log.w("dyh", border);
                    Log.w("dyh", obstacales);

                    //下载地图
                    uploadPath(deitl, path, border, obstacales, removeExtension(mapId), num);

                } catch (JSONException e) {
//                    runOnUiThread(() -> {
//                        hideLoading();
                    ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.no_moment), Color.parseColor("#F44336"));
//                    });


                }

            }

            @Override
            public void onFailure(String error) {

                Log.i(TAG, "onFailure: =======" + error);
                customView.clearAll();
                if (error.contains("<html>")) {
                    ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.err_message1), Color.parseColor("#F44336"));
                } else {
                    ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.request_failed), Color.parseColor("#F44336"));

                }
            }
        });

    }

    public void isMapPhoto(String mapImg) {

        if (ismapNameWeb) {
            if (mapImg != null && !mapImg.isEmpty()) {
                if (mapNameWeb.equals(mapImg)) {
                    //有地图
                    //打开自动化按钮
                    startBtn.setEnabled(true);
                    startBtn.setBackgroundResource(R.drawable.operation_btn);
                    setPointBtn.setEnabled(true);
                    setPointBtn.setBackgroundResource(R.drawable.operation_btn);
                    pauseBtn.setEnabled(true);
                    pauseBtn.setBackgroundResource(R.drawable.operation_btn);
                    continueBtn.setEnabled(true);
                    continueBtn.setBackgroundResource(R.drawable.operation_btn);
                    endBtn.setEnabled(true);
                    endBtn.setBackgroundResource(R.drawable.operation_btn);
                    Enable_btn.setEnabled(true);
                    Enable_btn.setBackgroundResource(R.drawable.operation_btn);

//                IsMap = true;
                } else {
                    //无地图，提示
                    showIsMap();
                    //是：跳转到相关地图
                    //否：禁止自动化按钮
                }
            }
        } else {
            Log.i(TAG, "isMapPhoto: websot没有链接");
        }


    }

    public void showIsMap() {

        // 获取自定义布局
        LayoutInflater inflater = getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialog_prompt, null);

        // 创建AlertDialog
        AlertDialog.Builder builder = new AlertDialog.Builder(this);

        builder.setView(dialogView)
                .setCancelable(true);

        // 设置标题和内容
        Button security_isMap_sure = dialogView.findViewById(R.id.security_isMap_sure);
        Button security_isMap_close = dialogView.findViewById(R.id.security_isMap_close);
        setupButtonEffect(security_isMap_sure);
        setupButtonEffect(security_isMap_close);

        // 创建并显示对话框
        AlertDialog dialog_prompt = builder.create();
        dialog_prompt.setCanceledOnTouchOutside(false); // 禁止点击空白处关闭
        dialog_prompt.getWindow().setBackgroundDrawableResource(android.R.color.transparent); // 设置透明背景
        dialog_prompt.show();


        security_isMap_close.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog_prompt.dismiss(); // 取消对话框
//                if (selectedPositions.size() >= 2) {
//                    int last = selectedPositions.get(selectedPositions.size() - 1);        // 倒数第一个
//                    int secondLast = selectedPositions.get(selectedPositions.size() - 2);  // 倒数第二个
//                    Log.i(TAG, "onClick: ======================================" + secondLast);
//                    mapSpinnerIndex = secondLast;
//                    mapSpinner.setSelection(secondLast); // UI 操作 ✅
//                } else {
//                    mapSpinnerIndex = mapSpinnerPosition;
//                }

                startBtn.setEnabled(false);
                startBtn.setBackgroundResource(R.drawable.operation_btn_prohibit);
                setPointBtn.setEnabled(false);
                setPointBtn.setBackgroundResource(R.drawable.operation_btn_prohibit);
                pauseBtn.setEnabled(false);
                pauseBtn.setBackgroundResource(R.drawable.operation_btn_prohibit);
                continueBtn.setEnabled(false);
                continueBtn.setBackgroundResource(R.drawable.operation_btn_prohibit);
                endBtn.setEnabled(false);
                endBtn.setBackgroundResource(R.drawable.operation_btn_prohibit);
                Enable_btn.setEnabled(false);
                Enable_btn.setBackgroundResource(R.drawable.operation_btn_prohibit);

            }
        });

        security_isMap_sure.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View v) {
                showLoading();
                try {
                    JSONObject loginJson = new JSONObject();
                    loginJson.put("mapName", removeExtension(mapId));

                    String jsonBody = loginJson.toString();

                    isShowIsMap = true;
                    dialog_prompt.dismiss(); // 取消对话框

                    HttpUtil.put(ApiConstants.property_POST(), jsonBody, headers, language, new HttpUtil.HttpCallback() {
                        @Override
                        public void onSuccess(String response) {
                            Log.i(TAG, "onSuccess: =================" + response);

                        }

                        @Override
                        public void onFailure(String error) {
                            Log.i(TAG, "onFailure: ==========" + error);

                            if (error.contains("<html>")) {
                                ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.err_message1), Color.parseColor("#F44336"));
                            } else {
                                try {
                                    JSONObject jsonObject = new JSONObject(error);
                                    String message = jsonObject.getString("message");
                                    if (!message.equals("超时") && !message.equals("Timeout")) {
                                        Log.i(TAG, "onFailure: =====================" + message);
                                        isOffline = false;
//                                        ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.Setting_err), Color.parseColor("#F44336"));
                                    }
                                } catch (JSONException e) {
                                    Log.e("JSONError", "Failed to parse error JSON: " + error, e);
                                }
                                device_detail();
                            }


                        }
                    });


                    Timer timer = new Timer();
                    timer.schedule(new TimerTask() {
                        @Override
                        public void run() {
                            if (isOffline) {
                                runOnUiThread(() -> {
                                    hideLoading();
                                    ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.Setting_successful), Color.parseColor("#4CAF50"));
                                });
                            } else {
                                runOnUiThread(() -> {
                                    hideLoading();
                                    ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.Setting_err), Color.parseColor("#F44336"));
                                    if (mapList.size() > 0) {
                                        int index_ = -1;
                                        for (int i = 0; i < mapList.size(); i++) {
                                            HashMap<String, Object> photoMap = mapList.get(i);
                                            String name = (String) photoMap.get("mapId");

                                            if (mapNameWeb.equals(removeExtension(name))) {
                                                index_ = i;
                                                break;
                                            }
                                        }

                                        if (index_ != -1) {
                                            mapSpinner.setSelection(index_); // UI 操作 ✅
                                            startBtn.setEnabled(true);
                                            startBtn.setBackgroundResource(R.drawable.operation_btn);
                                            setPointBtn.setEnabled(true);
                                            setPointBtn.setBackgroundResource(R.drawable.operation_btn);
                                            pauseBtn.setEnabled(true);
                                            pauseBtn.setBackgroundResource(R.drawable.operation_btn);
                                            continueBtn.setEnabled(true);
                                            continueBtn.setBackgroundResource(R.drawable.operation_btn);
                                            endBtn.setEnabled(true);
                                            endBtn.setBackgroundResource(R.drawable.operation_btn);
                                            Enable_btn.setEnabled(true);
                                            Enable_btn.setBackgroundResource(R.drawable.operation_btn);
                                        }
                                    }
                                });
                            }
                        }
                    }, 10_000); // 延迟 10 秒
                } catch (JSONException e) {

                    runOnUiThread(() -> {
                        hideLoading();
                    });

                    ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.Setting_err), Color.parseColor("#F44336"));


                    device_detail();


                }


            }
        });
    }

    public void uploadPath(String deitl, String path, String border, String obstacales, String mapId1, int num) {
        try {

            JSONObject deitlObject = new JSONObject(deitl);
            String uploadPath = deitlObject.getString("uploadPath");

            IamgeUtil.get(ApiConstants.DOWNLOAD_POST + "?filePath=" + uploadPath, headers, language, new IamgeUtil.HttpCallback() {
                @Override
                public void onSuccess(byte[] response) {

                    try {
                        byte[] decompressedData = ZipDecompressor.unzipByteArray(response);
                        if (decompressedData != null) {

                            customView.loadImageFromBase64(decompressedData, startYaw, width, height, resolution, OperationActivity.this);

                            if (path != null && !path.isEmpty()) {
                                Gson gson = new Gson();
                                float[][] path_array = gson.fromJson(path, float[][].class);

                                float offsetX = startX;
                                float offsetY = startY + (height * 0.05f);
                                for (int i = 0; i < path_array.length; i++) {
                                    path_array[i][0] = path_array[i][0] - offsetX;
                                    path_array[i][1] = offsetY - path_array[i][1];
                                }
                                // 设置到 CustomView
                                customView.setPoints(path_array, startIcon, endIcon);
                            } else {
                                customView.clearPath();
                            }
                            if (border != null && !border.isEmpty()) {
                                Gson gson = new Gson();
                                float[][] path_array = gson.fromJson(border, float[][].class);
                                float offsetX = startX;
                                float offsetY = startY + (height * 0.05f);
                                for (int i = 0; i < path_array.length; i++) {
                                    path_array[i][0] = path_array[i][0] - offsetX;
                                    path_array[i][1] = offsetY - path_array[i][1];
                                }
//                                String path_array_ = "[[0,0],[0,1],[0.5],[5,0]]";
//                                float[][] array = {
//                                        {0, 0},
//                                        {1,0},
//                                        {5,0},
//                                        {0,1},
//                                        {0,5},
//                                };

                                Log.i(TAG, "onSuccess: ================================" + path_array);
                                customView.setpaintGroup1(path_array);


                            } else {
                                customView.clearPoints();
                            }
                            if (obstacales != null && !obstacales.isEmpty()) {
                                Log.i(TAG, "onSuccess: ================" + obstacales);
                                try {
                                    // 解析 JSON 字符串
                                    JSONArray outerArray = new JSONArray(obstacales);  // 外层数组
                                    ArrayList<ArrayList<float[]>> pointsGroup = new ArrayList<>();
                                    float offsetX = startX;
                                    float offsetY = startY + (height * 0.05f);

                                    // 遍历外层数组
                                    for (int i = 0; i < outerArray.length(); i++) {
                                        JSONArray innerArray = outerArray.getJSONArray(i);  // 内层数组
                                        ArrayList<float[]> pointList = new ArrayList<>();

                                        // 遍历内层数组
                                        for (int j = 0; j < innerArray.length(); j++) {
                                            JSONArray point = innerArray.getJSONArray(j);
                                            float[] coords = new float[2];
                                            coords[0] = ((float) point.getDouble(0) - offsetX) / 0.05f;  // 获取 x 坐标
                                            coords[1] = (offsetY - (float) point.getDouble(1)) / 0.05f;  // 获取 y 坐标
                                            pointList.add(coords);  // 将坐标添加到点列表
                                        }
                                        // 删除最后一个点
                                        if (!pointList.isEmpty()) {
                                            pointList.remove(pointList.size() - 1);
                                        }
                                        pointsGroup.add(pointList);  // 将内层点列表添加到外层
                                    }

                                    customView.setpaintGroup2(pointsGroup);


                                } catch (Exception e) {
                                    e.printStackTrace();
                                }


                            } else {
                                customView.clearPoints();
                            }

                            if (num == 0) {
                                isMapPhoto(mapId1);

                            }


                        } else {
                            customView.clearAll();
                            ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.Map_format_error), Color.parseColor("#F44336"));
                        }


                    } catch (IOException e) {
                        customView.clearAll();
                        ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.Map_format_error), Color.parseColor("#F44336"));
                    }


                }

                @Override
                public void onFailure(String error) {
                    Log.i(TAG, "onFailure: " + error);

                    customView.clearAll();
                    if (error.contains("<html>")) {
                        ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.err_message1), Color.parseColor("#F44336"));
                    } else {
                        try {
                            JSONObject errJson = new JSONObject(error);
                            String errorMessage = errJson.optString("message");
                            ToastUtils.showCustomToast(OperationActivity.this, errorMessage, Color.parseColor("#F44336"));
                        } catch (JSONException e) {
                            ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.Map_download_failed), Color.parseColor("#F44336"));
                            Log.e("HTTP", "JSON解析错误", e); // Log the exception for debugging
                        }
                    }
                }
            });

        } catch (JSONException e) {
//            runOnUiThread(() -> {
//                hideLoading();
//            });
            customView.clearAll();
//            customView.loadImageFromBase64(null, startYaw, width, height, resolution, OperationActivity.this);

        }


    }


    //开始扫描地图
    public void onUpdateButton(View view) {
        if (isonUpdateButton) {
//            ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.Start_scanning_the_map), Color.parseColor("#1677ff"));
            isdisplayMap = true;
            isonUpdateButton = false;
            try {

                JSONObject loginJson = new JSONObject();
                loginJson.put("value", "start");

                String jsonBody = loginJson.toString();
                HttpUtil.post(ApiConstants.MAPGENERATOR_POST(), jsonBody, headers, language, new HttpUtil.HttpCallback() {
                    @Override
                    public void onSuccess(String response) {
                        isonUpdateButton = true;
                        Log.d("HTTP", "POST 请求成功: " + response);
                        try {
                            JSONObject responseJson = new JSONObject(response);
                            JSONArray result = responseJson.getJSONArray("result");
                            JSONObject resultObject = result.getJSONObject(0);
                            boolean success = resultObject.getBoolean("success");
                            String msg = resultObject.getString("msg");
                            if (success) {
                                prompt.setText(getString(R.string.construction_process));
                                customView.clearPoints();
                                customView.stopPainting();
                                customView.clearPath();


                                ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.scanning_map), Color.parseColor("#4CAF50"));
                                joystick_layout.setVisibility(View.VISIBLE);
                                seekBar_layout.setVisibility(View.VISIBLE);

                            } else {
                                isdisplayMap = false;
                                if (msg.equals("")) {
                                    ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.Failed_scanning_map), Color.parseColor("#F44336"));
                                } else {
                                    ToastUtils.showCustomToast(OperationActivity.this, msg, Color.parseColor("#F44336"));
                                }

                            }


                        } catch (JSONException e) {
                            isdisplayMap = false;
                            ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.format_error), Color.parseColor("#F44336"));
                        }
                    }

                    @Override
                    public void onFailure(String error) {
                        isdisplayMap = false;
                        isonUpdateButton = true;
                        //查询设备在线不在线
                        device_detail();
                        if (error.contains("<html>")) {
                            ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.err_message1), Color.parseColor("#F44336"));
                        } else {
                            try {
                                JSONObject errJson = new JSONObject(error);
                                String errorMessage = errJson.optString("message", getString(R.string.request_failed));
                                ToastUtils.showCustomToast(OperationActivity.this, errorMessage, Color.parseColor("#F44336"));
                            } catch (JSONException e) {
                                ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.Failed_scanning_map), Color.parseColor("#F44336"));
                                Log.e("HTTP", "JSON解析错误", e); // Log the exception for debugging
                            }
                        }
                    }
                });
            } catch (JSONException e) {
                isdisplayMap = false;
                ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.format_error), Color.parseColor("#FF9800"));
                Log.e("HTTP", "JSON解析错误", e); // Log the exception for debugging
            }
        } else {
            ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.Frequent_operation), Color.parseColor("#FF9800"));

        }


    }

    //结束扫描地图
    public void onStopUpdateButton(View view) {


        showInputDialog();  // 显示输入框

    }

    private void showInputDialog() {
        // 获取自定义布局
        LayoutInflater inflater = getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialog_custom_input, null);
        EditText inputField = dialogView.findViewById(R.id.inputField);

        // 创建AlertDialog
        AlertDialog.Builder builder = new AlertDialog.Builder(this);

        builder.setView(dialogView)
                .setCancelable(true);

        // 设置标题和内容
        Button security_verification_sure = dialogView.findViewById(R.id.security_verification_sure);
        Button security_verification_close = dialogView.findViewById(R.id.security_verification_close);
        setupButtonEffect(security_verification_sure);
        setupButtonEffect(security_verification_close);

        // 创建并显示对话框
        alertSecurityverificationDialog = builder.create();
        alertSecurityverificationDialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent); // 设置透明背景
        alertSecurityverificationDialog.show();


        security_verification_close.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                alertSecurityverificationDialog.dismiss(); // 取消对话框

            }
        });

        security_verification_sure.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View v) {


                inputmapName = inputField.getText().toString();


                if (!inputmapName.isEmpty()) {
                    if (isShowInputDialog) {
                        isShowInputDialog = false;
                        showLoading();
                        try {
                            saveMapName();
                        } catch (JSONException e) {
                            throw new RuntimeException(e);
                        }

                    } else {
                        ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.Frequent_operation), Color.parseColor("#FF9800"));
                    }
                } else {
                    ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.map_empty), Color.parseColor("#FF9800"));

                }


            }
        });

    }

    //上传地图名称
    private void saveMapName() throws JSONException {
        Log.i(TAG, "saveMapName: ======" + resultArray);
        Log.i(TAG, "saveMapName: ======" + inputmapName);
        for (int i = 0; i < resultArray.length(); i++) {
            JSONObject mapObject = resultArray.getJSONObject(i);

            String name = mapObject.getString("mapName");
            if (inputmapName.equals(name)) {
                runOnUiThread(() -> {
                    hideLoading();
                });
                isShowInputDialog = true;
                ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.map_duplicate), Color.parseColor("#FF9800"));
                return;
            }

        }

        JSONObject loginJson = new JSONObject();
        loginJson.put("token", tokenStr);
        loginJson.put("name", inputmapName);
        String jsonBody = loginJson.toString();

        HttpUtil.post(ApiConstants.MAPUPLOAD_POST(), jsonBody, headers, language, new HttpUtil.HttpCallback() {
            @Override
            public void onSuccess(String response) {
                isShowInputDialog = true;
                Log.d("HTTP", "POST 请求成功: " + response);
                try {
                    JSONObject responseJson = new JSONObject(response);
                    JSONArray result = responseJson.getJSONArray("result");
                    JSONObject resultObject = result.getJSONObject(0);
                    boolean success = resultObject.getBoolean("success");
                    String msg = resultObject.getString("msg");
                    if (success) {
                        isMapNanme = false;
                        scale_value = 1.0;

                        runOnUiThread(() -> {
                            hideLoading();
                        });
                        joystick_layout.setVisibility(View.GONE);
                        seekBar_layout.setVisibility(View.GONE);
                        alertSecurityverificationDialog.dismiss();
                        prompt.setText("");
                        isdisplayMap = false;
                        ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.Scan_completed_successfully), Color.parseColor("#4CAF50"));
                        queryMap();

                        startBtn.setEnabled(true);
                        startBtn.setBackgroundResource(R.drawable.operation_btn);
                        setPointBtn.setEnabled(true);
                        setPointBtn.setBackgroundResource(R.drawable.operation_btn);
                        pauseBtn.setEnabled(true);
                        pauseBtn.setBackgroundResource(R.drawable.operation_btn);
                        continueBtn.setEnabled(true);
                        continueBtn.setBackgroundResource(R.drawable.operation_btn);
                        endBtn.setEnabled(true);
                        endBtn.setBackgroundResource(R.drawable.operation_btn);
                        Enable_btn.setEnabled(true);
                        Enable_btn.setBackgroundResource(R.drawable.operation_btn);


                    } else {

                        runOnUiThread(() -> {
                            hideLoading();
                        });

                        if (msg.equals("")) {
                            ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.Scan_completed_failed), Color.parseColor("#F44336"));
                        } else {
                            ToastUtils.showCustomToast(OperationActivity.this, msg, Color.parseColor("#F44336"));
                        }

                    }


                } catch (JSONException e) {
                    runOnUiThread(() -> {
                        hideLoading();
                    });
                    ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.format_error), Color.parseColor("#F44336"));
                }


            }

            @Override
            public void onFailure(String error) {
                runOnUiThread(() -> {
                    hideLoading();
                });
                scale_value = 1.0;
                prompt.setText("");
                isShowInputDialog = true;
                //查询设备在线不在线
                device_detail();
                if (error.contains("<html>")) {
                    ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.err_message1), Color.parseColor("#F44336"));
                } else {
                    try {
                        JSONObject errJson = new JSONObject(error);
                        String errorMessage = errJson.optString("message", getString(R.string.request_failed));
                        ToastUtils.showCustomToast(OperationActivity.this, errorMessage, Color.parseColor("#F44336"));
                    } catch (JSONException e) {
                        ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.Scan_completed_failed), Color.parseColor("#F44336"));
                        Log.e("HTTP", "JSON解析错误", e); // Log the exception for debugging
                    }
                }
            }
        });


    }

    //设置起始点
    public void onSetStartPointClick(View view) throws JSONException {
        if (isonSetStartPointClick) {

//            ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.Set_distribution), Color.parseColor("#1677ff"));
            isonSetStartPointClick = false;
            float x = (float) numbers[0];
            float y = (float) numbers[1];
            float yaw = (float) numbers[2];

            JSONObject loginJson = new JSONObject();
            loginJson.put("x", x);
            loginJson.put("y", y);
            loginJson.put("yaw", yaw);
            String jsonBody = loginJson.toString();
            Log.i(TAG, "onStartClick: ==========================" + jsonBody);
            HttpUtil.post(ApiConstants.setInitialPose(), jsonBody, headers, language, new HttpUtil.HttpCallback() {
                @Override
                public void onSuccess(String response) {
                    isonSetStartPointClick = true;
                    try {
                        JSONObject responseJson = new JSONObject(response);
                        JSONArray result = responseJson.getJSONArray("result");
                        JSONObject resultObject = result.getJSONObject(0);
                        boolean success = resultObject.getBoolean("success");
                        String msg = resultObject.getString("msg");
                        if (success) {
//                            setPoint = true;

                            ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.Successfully_starting_point), Color.parseColor("#4CAF50"));

                        } else {

                            if (msg.equals("")) {
                                ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.error_starting_point), Color.parseColor("#F44336"));
                            } else {
                                ToastUtils.showCustomToast(OperationActivity.this, msg, Color.parseColor("#F44336"));
                            }

                        }


                    } catch (JSONException e) {
                        ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.format_error), Color.parseColor("#F44336"));
                    }
                }

                @Override
                public void onFailure(String error) {
                    isonSetStartPointClick = true;
                    //查询设备在线不在线
                    device_detail();
                    if (error.contains("<html>")) {
                        ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.err_message1), Color.parseColor("#F44336"));
                    } else {


                        try {
                            JSONObject errJson = new JSONObject(error);
                            String errorMessage = errJson.optString("message");
                            ToastUtils.showCustomToast(OperationActivity.this, errorMessage, Color.parseColor("#F44336"));
                        } catch (JSONException e) {
                            ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.error_starting_point), Color.parseColor("#F44336"));
                            Log.e("HTTP", "JSON解析错误", e); // Log the exception for debugging
                        }
                    }
                }
            });
        } else {
            ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.Frequent_operation), Color.parseColor("#FF9800"));
        }

    }

    //启动
    public void onStartClick(View view) throws JSONException {

        if (isonStartClick) {

//            ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.Start_issuing), Color.parseColor("#1677ff"));
            isonStartClick = false;
            final float min = 0.2f;
            final float max = 1.5f;
            float value = min + (currentProgress / 100.0f) * (max - min);
            JSONObject loginJson = new JSONObject();
            loginJson.put("cmd", "start");
            loginJson.put("speed", value);
            String jsonBody = loginJson.toString();
            Log.i(TAG, "onStartClick: ==========================" + jsonBody);
            HttpUtil.post(ApiConstants.MISSIONON_POST(), jsonBody, headers, language, new HttpUtil.HttpCallback() {
                @Override
                public void onSuccess(String response) {
                    isonStartClick = true;
                    Log.i(TAG, "onSuccess: -===" + response);
                    try {
                        JSONObject responseJson = new JSONObject(response);
                        JSONArray result = responseJson.getJSONArray("result");
                        JSONObject resultObject = result.getJSONObject(0);
                        boolean success = resultObject.getBoolean("success");
                        String msg = resultObject.getString("msg");
                        if (success) {

                            ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.Startup_successful), Color.parseColor("#4CAF50"));

                        } else {

                            if (msg.equals("")) {
                                ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.Startup_failed), Color.parseColor("#F44336"));
                            } else {
                                ToastUtils.showCustomToast(OperationActivity.this, msg, Color.parseColor("#F44336"));
                            }

                        }


                    } catch (JSONException e) {
                        ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.format_error), Color.parseColor("#F44336"));
                    }
                }

                @Override
                public void onFailure(String error) {
                    isonStartClick = true;
                    //查询设备在线不在线
                    device_detail();
                    if (error.contains("<html>")) {
                        ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.err_message1), Color.parseColor("#F44336"));
                    } else {


                        try {
                            JSONObject errJson = new JSONObject(error);
                            String errorMessage = errJson.optString("message");
                            ToastUtils.showCustomToast(OperationActivity.this, errorMessage, Color.parseColor("#F44336"));
                        } catch (JSONException e) {
                            ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.Startup_failed), Color.parseColor("#F44336"));
                            Log.e("HTTP", "JSON解析错误", e); // Log the exception for debugging
                        }
                    }
                }
            });
        } else {
            ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.Frequent_operation), Color.parseColor("#FF9800"));
        }


    }

    //暂停
    public void onPauseClick(View view) throws JSONException {
        if (isonPauseClick) {

//            ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.Suspend_distribution), Color.parseColor("#1677ff"));
            isonPauseClick = false;
            final float min = 0.2f;
            final float max = 1.5f;
            float value = min + (currentProgress / 100.0f) * (max - min);

            JSONObject loginJson = new JSONObject();
            loginJson.put("cmd", "pause");
            loginJson.put("speed", value);
            String jsonBody = loginJson.toString();
            Log.i(TAG, "onPauseClick: ======================" + jsonBody);
            HttpUtil.post(ApiConstants.MISSIONON_POST(), jsonBody, headers, language, new HttpUtil.HttpCallback() {
                @Override
                public void onSuccess(String response) {
                    isonPauseClick = true;
                    try {
                        JSONObject responseJson = new JSONObject(response);
                        JSONArray result = responseJson.getJSONArray("result");
                        JSONObject resultObject = result.getJSONObject(0);
                        boolean success = resultObject.getBoolean("success");
                        String msg = resultObject.getString("msg");
                        if (success) {


                            ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.Pause_successful), Color.parseColor("#4CAF50"));

                        } else {

                            if (msg.equals("")) {
                                ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.Pause_failed), Color.parseColor("#F44336"));
                            } else {
                                ToastUtils.showCustomToast(OperationActivity.this, msg, Color.parseColor("#F44336"));
                            }

                        }


                    } catch (JSONException e) {
                        ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.format_error), Color.parseColor("#F44336"));
                    }
                }

                @Override
                public void onFailure(String error) {
                    isonPauseClick = true;
                    //查询设备在线不在线
                    device_detail();
                    if (error.contains("<html>")) {
                        ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.err_message1), Color.parseColor("#F44336"));
                    } else {


                        try {
                            JSONObject errJson = new JSONObject(error);
                            String errorMessage = errJson.optString("message");
                            ToastUtils.showCustomToast(OperationActivity.this, errorMessage, Color.parseColor("#F44336"));
                        } catch (JSONException e) {
                            ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.Pause_failed), Color.parseColor("#F44336"));
                            Log.e("HTTP", "JSON解析错误", e); // Log the exception for debugging
                        }
                    }
                }
            });
        } else {
            ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.Frequent_operation), Color.parseColor("#FF9800"));

        }
    }

    //继续
    public void onContinueClick(View view) throws JSONException {
        if (isonContinueClick) {
            isonContinueClick = false;

            final float min = 0.2f;
            final float max = 1.5f;
            float value = min + (currentProgress / 100.0f) * (max - min);
            JSONObject loginJson = new JSONObject();
            loginJson.put("cmd", "continue");
            loginJson.put("speed", value);
            String jsonBody = loginJson.toString();
            Log.i(TAG, "onContinueClick: ============================" + jsonBody);
            HttpUtil.post(ApiConstants.MISSIONON_POST(), jsonBody, headers, language, new HttpUtil.HttpCallback() {
                @Override
                public void onSuccess(String response) {
                    isonContinueClick = true;
                    try {
                        JSONObject responseJson = new JSONObject(response);
                        JSONArray result = responseJson.getJSONArray("result");
                        JSONObject resultObject = result.getJSONObject(0);
                        boolean success = resultObject.getBoolean("success");
                        String msg = resultObject.getString("msg");
                        if (success) {

                            ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.Continue_succeed), Color.parseColor("#4CAF50"));


                        } else {

                            if (msg.equals("")) {
                                ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.Continue_error), Color.parseColor("#F44336"));
                            } else {
                                ToastUtils.showCustomToast(OperationActivity.this, msg, Color.parseColor("#F44336"));
                            }

                        }


                    } catch (JSONException e) {
                        ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.format_error), Color.parseColor("#F44336"));
                    }
                }

                @Override
                public void onFailure(String error) {
                    isonContinueClick = true;
                    //查询设备在线不在线
                    device_detail();
                    if (error.contains("<html>")) {
                        ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.err_message1), Color.parseColor("#F44336"));
                    } else {

                        try {
                            JSONObject errJson = new JSONObject(error);
                            String errorMessage = errJson.optString("message");
                            ToastUtils.showCustomToast(OperationActivity.this, errorMessage, Color.parseColor("#F44336"));
                        } catch (JSONException e) {
                            ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.Continue_error), Color.parseColor("#F44336"));
                            Log.e("HTTP", "JSON解析错误", e); // Log the exception for debugging
                        }
                    }
                }
            });
        } else {
            ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.Frequent_operation), Color.parseColor("#FF9800"));
        }
    }

    //结束
    public void onEndClick(View view) throws JSONException {
        if (isonEndClick) {
            isonEndClick = false;
//            ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.End_distribution), Color.parseColor("#1677ff"));

            final float min = 0.2f;
            final float max = 1.5f;
            float value = min + (currentProgress / 100.0f) * (max - min);

            JSONObject loginJson = new JSONObject();
            loginJson.put("cmd", "stop");
            loginJson.put("speed", value);
            String jsonBody = loginJson.toString();
            HttpUtil.post(ApiConstants.MISSIONON_POST(), jsonBody, headers, language, new HttpUtil.HttpCallback() {
                @Override
                public void onSuccess(String response) {
                    isonEndClick = true;
                    try {
                        JSONObject responseJson = new JSONObject(response);
                        JSONArray result = responseJson.getJSONArray("result");
                        JSONObject resultObject = result.getJSONObject(0);
                        boolean success = resultObject.getBoolean("success");
                        String msg = resultObject.getString("msg");
                        if (success) {
                            ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.End_successfully), Color.parseColor("#4CAF50"));


                        } else {

                            if (msg.equals("")) {
                                ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.End_failed), Color.parseColor("#F44336"));
                            } else {
                                ToastUtils.showCustomToast(OperationActivity.this, msg, Color.parseColor("#F44336"));
                            }

                        }


                    } catch (JSONException e) {
                        ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.format_error), Color.parseColor("#F44336"));
                    }
                }

                @Override
                public void onFailure(String error) {
                    isonEndClick = true;
                    //查询设备在线不在线
                    device_detail();
                    if (error.contains("<html>")) {
                        ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.err_message1), Color.parseColor("#F44336"));
                    } else {


                        try {
                            JSONObject errJson = new JSONObject(error);
                            String errorMessage = errJson.optString("message");
                            ToastUtils.showCustomToast(OperationActivity.this, errorMessage, Color.parseColor("#F44336"));
                        } catch (JSONException e) {
                            ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.End_failed), Color.parseColor("#F44336"));
                            Log.e("HTTP", "JSON解析错误", e); // Log the exception for debugging
                        }
                    }
                }
            });
        } else {
            ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.Frequent_operation), Color.parseColor("#FF9800"));
        }
    }


    //始能
    public void onMotorOnClick(View view) throws JSONException {
        if (isonMotorOnClick) {
            isonMotorOnClick = false;

            JSONObject loginJson = new JSONObject();
            loginJson.put("value", "true");
            String jsonBody = loginJson.toString();
            HttpUtil.post(ApiConstants.MISS1_POST(), jsonBody, headers, language, new HttpUtil.HttpCallback() {
                @Override
                public void onSuccess(String response) {
                    isonMotorOnClick = true;
                    try {
                        JSONObject responseJson = new JSONObject(response);
                        JSONArray result = responseJson.getJSONArray("result");
                        JSONObject resultObject = result.getJSONObject(0);
                        boolean success = resultObject.getBoolean("success");
                        String msg = resultObject.getString("msg");
                        if (success) {
                            ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.End_successfully1), Color.parseColor("#4CAF50"));
                        } else {

                            if (msg.isEmpty()) {
                                ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.End_failed1), Color.parseColor("#F44336"));
                            } else {
                                ToastUtils.showCustomToast(OperationActivity.this, msg, Color.parseColor("#F44336"));
                            }

                        }


                    } catch (JSONException e) {
                        ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.format_error), Color.parseColor("#F44336"));
                    }
                }

                @Override
                public void onFailure(String error) {
                    isonMotorOnClick = true;
                    //查询设备在线不在线
                    device_detail();
                    if (error.contains("<html>")) {
                        ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.err_message1), Color.parseColor("#F44336"));
                    } else {


                        try {
                            JSONObject errJson = new JSONObject(error);
                            String errorMessage = errJson.optString("message");
                            ToastUtils.showCustomToast(OperationActivity.this, errorMessage, Color.parseColor("#F44336"));
                        } catch (JSONException e) {
                            ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.End_failed1), Color.parseColor("#F44336"));
                            Log.e("HTTP", "JSON解析错误", e); // Log the exception for debugging
                        }
                    }
                }
            });
        } else {
            ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.Frequent_operation), Color.parseColor("#FF9800"));
        }
    }

    //上升
    public void onRiseClick(View view) throws JSONException {
        if (isonRiseClick) {
            isonRiseClick = false;

//            ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.Upward_issuance), Color.parseColor("#1677ff"));

            JSONObject loginJson = new JSONObject();
            loginJson.put("value", "1");
            String jsonBody = loginJson.toString();
            HttpUtil.post(ApiConstants.LIFT_POST(), jsonBody, headers, language, new HttpUtil.HttpCallback() {
                @Override
                public void onSuccess(String response) {
                    isonRiseClick = true;
                    Log.d("HTTP", "POST 请求成功: " + response);
                    try {
                        JSONObject responseJson = new JSONObject(response);
                        JSONArray result = responseJson.getJSONArray("result");
                        JSONObject resultObject = result.getJSONObject(0);
                        String msg = resultObject.getString("msg");
                        boolean success = resultObject.getBoolean("success");
                        if (success) {
                            ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.Ascending_successfully), Color.parseColor("#4CAF50"));
                        } else {
                            if (msg.equals("")) {
                                ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.Rise_failed), Color.parseColor("#F44336"));
                            } else {
                                ToastUtils.showCustomToast(OperationActivity.this, msg, Color.parseColor("#F44336"));
                            }
                        }


                    } catch (JSONException e) {
                        ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.format_error), Color.parseColor("#F44336"));
                    }
                }

                @Override
                public void onFailure(String error) {
                    isonRiseClick = true;
                    Log.e("HTTP", "POST 请求失败: " + error);
                    //查询设备在线不在线
                    device_detail();
                    if (error.contains("<html>")) {
                        ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.err_message1), Color.parseColor("#F44336"));
                    } else {

                        try {
                            JSONObject errJson = new JSONObject(error);
                            String errorMessage = errJson.optString("message");
                            ToastUtils.showCustomToast(OperationActivity.this, errorMessage, Color.parseColor("#F44336"));

                        } catch (JSONException e) {
                            ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.Rise_failed), Color.parseColor("#F44336"));
                            Log.e("HTTP", "JSON解析错误", e); // Log the exception for debugging
                        }
                    }

                }
            });
        } else {
            ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.Frequent_operation), Color.parseColor("#FF9800"));
        }

    }

    //保持
    public void onMaintainClick(View view) throws JSONException {
        if (isonMaintainClick) {
            isonMaintainClick = false;
//            ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.Keep_issuing), Color.parseColor("#1677ff"));

            JSONObject loginJson = new JSONObject();
            loginJson.put("value", "0");
            String jsonBody = loginJson.toString();
            HttpUtil.post(ApiConstants.LIFT_POST(), jsonBody, headers, language, new HttpUtil.HttpCallback() {
                @Override
                public void onSuccess(String response) {
                    isonMaintainClick = true;
                    try {
                        JSONObject responseJson = new JSONObject(response);
                        JSONArray result = responseJson.getJSONArray("result");
                        JSONObject resultObject = result.getJSONObject(0);
                        String msg = resultObject.getString("msg");
                        boolean success = resultObject.getBoolean("success");
                        if (success) {
                            ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.Maintain_success), Color.parseColor("#4CAF50"));
                        } else {

                            if (msg.equals("")) {
                                ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.Keep_failing), Color.parseColor("#F44336"));
                            } else {
                                ToastUtils.showCustomToast(OperationActivity.this, msg, Color.parseColor("#F44336"));
                            }
                        }
                    } catch (JSONException e) {
                        ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.format_error), Color.parseColor("#F44336"));
                    }

                }

                @Override
                public void onFailure(String error) {
                    isonMaintainClick = true;
                    //查询设备在线不在线
                    device_detail();
                    if (error.contains("<html>")) {
                        ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.err_message1), Color.parseColor("#F44336"));
                    } else {

                        try {
                            JSONObject errJson = new JSONObject(error);
                            String errorMessage = errJson.optString("message");
                            ToastUtils.showCustomToast(OperationActivity.this, errorMessage, Color.parseColor("#F44336"));
                        } catch (JSONException e) {
                            ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.Keep_failing), Color.parseColor("#F44336"));
                        }
                    }
                }
            });
        } else {
            ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.Frequent_operation), Color.parseColor("#FF9800"));
        }

    }

    //下降
    public void onDeclineClick(View view) throws JSONException {
        if (isonDeclineClick) {
            isonDeclineClick = false;


//            ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.Decreased_issuance), Color.parseColor("#1677ff"));

            JSONObject loginJson = new JSONObject();
            loginJson.put("value", "2");
            String jsonBody = loginJson.toString();
            HttpUtil.post(ApiConstants.LIFT_POST(), jsonBody, headers, language, new HttpUtil.HttpCallback() {
                @Override
                public void onSuccess(String response) {
                    isonDeclineClick = true;
                    try {
                        JSONObject responseJson = new JSONObject(response);
                        JSONArray result = responseJson.getJSONArray("result");
                        JSONObject resultObject = result.getJSONObject(0);
                        String msg = resultObject.getString("msg");
                        boolean success = resultObject.getBoolean("success");
                        if (success) {
                            ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.Successfully_descended), Color.parseColor("#4CAF50"));
                        } else {
                            if (msg.equals("")) {
                                ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.error_descended), Color.parseColor("#F44336"));
                            } else {
                                ToastUtils.showCustomToast(OperationActivity.this, msg, Color.parseColor("#F44336"));
                            }
                        }

                    } catch (JSONException e) {
                        ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.format_error), Color.parseColor("#F44336"));
                    }
                }

                @Override
                public void onFailure(String error) {
                    isonDeclineClick = true;
                    //查询设备在线不在线
                    device_detail();
                    if (error.contains("<html>")) {
                        ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.err_message1), Color.parseColor("#F44336"));
                    } else {


                        try {
                            JSONObject errJson = new JSONObject(error);
                            String errorMessage = errJson.optString("message", getString(R.string.request_failed));
                            ToastUtils.showCustomToast(OperationActivity.this, errorMessage, Color.parseColor("#F44336"));
                        } catch (JSONException e) {
                            ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.error_descended), Color.parseColor("#F44336"));
                            Log.e("HTTP", "JSON解析错误", e); // Log the exception for debugging
                        }
                    }
                }
            });
        } else {
            ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.Frequent_operation), Color.parseColor("#FF9800"));
        }


    }

    //开始电机
    public void onBorrowStartClick(View view) throws JSONException {
        if (isonBorrowStartClick) {
            isonBorrowStartClick = false;


//            ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.Start_motor_issue), Color.parseColor("#1677ff"));

            JSONObject loginJson = new JSONObject();
            loginJson.put("value", true);
            String jsonBody = loginJson.toString();
            HttpUtil.post(ApiConstants.BORROW_POST(), jsonBody, headers, language, new HttpUtil.HttpCallback() {
                @Override
                public void onSuccess(String response) {
                    isonBorrowStartClick = true;
                    try {
                        JSONObject responseJson = new JSONObject(response);
                        JSONArray result = responseJson.getJSONArray("result");
                        JSONObject resultObject = result.getJSONObject(0);
                        String msg = resultObject.getString("msg");
                        boolean success = resultObject.getBoolean("success");
                        if (success) {
                            ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.Successfully_started_motor), Color.parseColor("#4CAF50"));
                        } else {

                            if (msg.equals("")) {
                                ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.Faile_start_motor), Color.parseColor("#F44336"));
                            } else {
                                ToastUtils.showCustomToast(OperationActivity.this, msg, Color.parseColor("#F44336"));
                            }
                        }

                    } catch (JSONException e) {
                        ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.format_error), Color.parseColor("#F44336"));
                    }
                }

                @Override
                public void onFailure(String error) {
                    isonBorrowStartClick = true;
                    //查询设备在线不在线
                    device_detail();
                    if (error.contains("<html>")) {
                        ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.err_message1), Color.parseColor("#F44336"));
                    } else {


                        try {
                            JSONObject errJson = new JSONObject(error);
                            String errorMessage = errJson.optString("message", getString(R.string.request_failed));
                            ToastUtils.showCustomToast(OperationActivity.this, errorMessage, Color.parseColor("#F44336"));
                        } catch (JSONException e) {
                            ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.Faile_start_motor), Color.parseColor("#F44336"));
                            Log.e("HTTP", "JSON解析错误", e); // Log the exception for debugging
                        }
                    }
                }
            });
        } else {
            ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.Frequent_operation), Color.parseColor("#FF9800"));
        }

    }

    //停止电机
    public void onBorrowStopClick(View view) throws JSONException {
        if (isonBorrowStopClick) {

            isonBorrowStopClick = false;
//            ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.Stop_motor_issuing), Color.parseColor("#1677ff"));


            JSONObject loginJson = new JSONObject();
            loginJson.put("value", false);
            String jsonBody = loginJson.toString();
            HttpUtil.post(ApiConstants.BORROW_POST(), jsonBody, headers, language, new HttpUtil.HttpCallback() {
                @Override
                public void onSuccess(String response) {
                    isonBorrowStopClick = true;
                    try {
                        JSONObject responseJson = new JSONObject(response);
                        JSONArray result = responseJson.getJSONArray("result");
                        JSONObject resultObject = result.getJSONObject(0);
                        String msg = resultObject.getString("msg");
                        boolean success = resultObject.getBoolean("success");
                        if (success) {
                            ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.Successfully_stopped_motor), Color.parseColor("#4CAF50"));
                        } else {
                            if (msg.equals("")) {
                                ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.Stop_motor_failed), Color.parseColor("#F44336"));
                            } else {
                                ToastUtils.showCustomToast(OperationActivity.this, msg, Color.parseColor("#F44336"));
                            }
                        }

                    } catch (JSONException e) {
                        ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.format_error), Color.parseColor("#F44336"));
                    }
                }

                @Override
                public void onFailure(String error) {
                    isonBorrowStopClick = true;
                    //查询设备在线不在线
                    device_detail();
                    if (error.contains("<html>")) {
                        ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.err_message1), Color.parseColor("#F44336"));
                    } else {


                        try {
                            JSONObject errJson = new JSONObject(error);
                            String errorMessage = errJson.optString("message", getString(R.string.request_failed));
                            ToastUtils.showCustomToast(OperationActivity.this, errorMessage, Color.parseColor("#F44336"));
                        } catch (JSONException e) {
                            ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.Stop_motor_failed), Color.parseColor("#F44336"));
                            Log.e("HTTP", "JSON解析错误", e); // Log the exception for debugging
                        }
                    }
                }
            });
        } else {
            ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.Frequent_operation), Color.parseColor("#FF9800"));
        }

    }

    //规划
    public void onPlanClick(View view) throws JSONException {

        if (isonPlanClick) {
            isonPlanClick = false;


            JSONObject detailObj = new JSONObject(deitl);
            String detailString = detailObj.getString("detail");
            JSONObject detailJson = new JSONObject(detailString);
            startX = (float) detailJson.getDouble("startX");
            startY = (float) detailJson.getDouble("startY");
            startYaw = (float) detailJson.getDouble("startYaw");
            width = (float) detailJson.getDouble("width");
            height = (float) detailJson.getDouble("height");
            resolution = (float) detailJson.getDouble("res");

            // 访问 CustomView 的 pointsGroup1
            points1 = customView.getPointsGroup1(startX, startY, height, startYaw, resolution);
            points2 = customView.getPointsGroup2(startX, startY, height, startYaw, resolution);

            float result = customView.getMaxDistanceAndAngle();
//            float[] distanceAndAngle = (float[]) result[0];
//            float[] firstPoint = (float[]) result[1];
//            float[] secondPoint = (float[]) result[2];


//            float angle = distanceAndAngle[1];
            radians = result;


            Gson gsonPoints1 = new Gson();
            JSONArray jsonArrayPoints1 = new JSONArray(gsonPoints1.toJson(points1));
Log.w("11111", String.valueOf(points1));
Log.w("11111",jsonArrayPoints1.toString());
            Gson gsonPoints2 = new Gson();
            JSONArray jsonArrayPoints2 = new JSONArray(gsonPoints2.toJson(points2));


            if (jsonArrayPoints1 != null && jsonArrayPoints1.length() > 0) {
                LayoutInflater inflater = getLayoutInflater();
                View dialogView = inflater.inflate(R.layout.dialog_plan_parameters, null);

                Button btnDecreaseCarWidth1 = dialogView.findViewById(R.id.btnDecreaseCarWidth1);
                EditText etCarWidth1 = dialogView.findViewById(R.id.etCarWidth1);
                etCarWidth1.addTextChangedListener(new TextWatcher() {
                    @Override
                    public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                    }

                    @Override
                    public void onTextChanged(CharSequence s, int start, int before, int count) {
                    }

                    @Override
                    public void afterTextChanged(Editable s) {
                        if (s.toString().isEmpty()) return;

                        try {
                            float value = Float.parseFloat(s.toString());

                            // 判断数字是否在范围内
                            if (value < 0.20f || value > 2.00f) {
                                etCarWidth1.setError(getString(R.string.range_plan));
                                return;
                            }

                            // 使用正则表达式验证是否最多保留两位小数
                            if (!s.toString().matches("^(0|[1-9]\\d*)(\\.\\d{0,2})?$")) {
                                etCarWidth1.setError(getString(R.string.range1_plan));
                                return;
                            }

                        } catch (NumberFormatException e) {
                            etCarWidth1.setError(getString(R.string.range2_plan));
                        }
                    }
                });
                Button btnIncreaseCarWidth1 = dialogView.findViewById(R.id.btnIncreaseCarWidth1);
                btnDecreaseCarWidth1.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {

                        float value = 0.0f;
                        value = Float.parseFloat(etCarWidth1.getText().toString().trim());
                        value = Math.round(value * 100) / 100f;
                        float newValue = Math.round((value - 0.01f) * 100) / 100f;
                        if (newValue >= 0.20f) {
                            String formattedValue = String.format("%.2f", newValue);
                            etCarWidth1.setText(formattedValue);
                        } else {
                            ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.range), Color.parseColor("#FF9800"));
                        }


                    }
                });
                btnIncreaseCarWidth1.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        float value = 0.0f;
                        value = Float.parseFloat(etCarWidth1.getText().toString().trim());
                        value = Math.round(value * 100) / 100f;
                        float newValue = Math.round((value + 0.01f) * 100) / 100f;
                        if (newValue <= 2.00f) {
                            String formattedValue = String.format("%.2f", newValue);
                            etCarWidth1.setText(formattedValue);
                        } else {
                            ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.range), Color.parseColor("#FF9800"));
                        }

                    }
                });

                Button btnDecreaseCarWidth2 = dialogView.findViewById(R.id.btnDecreaseCarWidth2);
                EditText etCarWidth2 = dialogView.findViewById(R.id.etCarWidth2);
                etCarWidth2.addTextChangedListener(new TextWatcher() {
                    @Override
                    public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                    }

                    @Override
                    public void onTextChanged(CharSequence s, int start, int before, int count) {
                    }

                    @Override
                    public void afterTextChanged(Editable s) {
                        if (s.toString().isEmpty()) return;

                        try {
                            float value = Float.parseFloat(s.toString());

                            // 判断数字是否在范围内
                            if (value < 0.20f || value > 2.00f) {
                                etCarWidth2.setError(getString(R.string.range_plan));
                                return;
                            }

                            // 使用正则表达式验证是否最多保留两位小数
                            if (!s.toString().matches("^(0|[1-9]\\d*)(\\.\\d{0,2})?$")) {
                                etCarWidth2.setError(getString(R.string.range1_plan));
                                return;
                            }

                        } catch (NumberFormatException e) {
                            etCarWidth2.setError(getString(R.string.range2_plan));
                        }
                    }
                });
                Button btnIncreaseCarWidth2 = dialogView.findViewById(R.id.btnIncreaseCarWidth2);
                btnDecreaseCarWidth2.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {

                        float value = 0.0f;
                        value = Float.parseFloat(etCarWidth2.getText().toString().trim());
                        value = Math.round(value * 100) / 100f;
                        float newValue = Math.round((value - 0.01f) * 100) / 100f;
                        if (newValue >= 0.20f) {
                            String formattedValue = String.format("%.2f", newValue);
                            etCarWidth2.setText(formattedValue);
                        } else {
                            ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.range), Color.parseColor("#FF9800"));
                        }


                    }
                });
                btnIncreaseCarWidth2.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        float value = 0.0f;
                        value = Float.parseFloat(etCarWidth2.getText().toString().trim());
                        value = Math.round(value * 100) / 100f;
                        float newValue = Math.round((value + 0.01f) * 100) / 100f;
                        if (newValue <= 2.00f) {
                            String formattedValue = String.format("%.2f", newValue);
                            etCarWidth2.setText(formattedValue);
                        } else {
                            ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.range), Color.parseColor("#FF9800"));
                        }

                    }
                });

                Button btnDecreaseCarWidth3 = dialogView.findViewById(R.id.btnDecreaseCarWidth3);
                EditText etCarWidth3 = dialogView.findViewById(R.id.etCarWidth3);
                etCarWidth3.addTextChangedListener(new TextWatcher() {
                    @Override
                    public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                    }

                    @Override
                    public void onTextChanged(CharSequence s, int start, int before, int count) {
                    }

                    @Override
                    public void afterTextChanged(Editable s) {
                        if (s.toString().isEmpty()) return;

                        try {
                            float value = Float.parseFloat(s.toString());

                            // 判断数字是否在范围内
                            if (value < 0.50f || value > 2.00f) {
                                etCarWidth3.setError(getString(R.string.range_plan));
                                return;
                            }

                            // 使用正则表达式验证是否最多保留两位小数
                            if (!s.toString().matches("^(0|[1-9]\\d*)(\\.\\d{0,2})?$")) {
                                etCarWidth3.setError(getString(R.string.range1_plan));
                                return;
                            }

                        } catch (NumberFormatException e) {
                            etCarWidth3.setError(getString(R.string.range2_plan));
                        }
                    }
                });
                Button btnIncreaseCarWidth3 = dialogView.findViewById(R.id.btnIncreaseCarWidth3);
                btnDecreaseCarWidth3.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {

                        float value = 0.0f;
                        value = Float.parseFloat(etCarWidth3.getText().toString().trim());
                        value = Math.round(value * 100) / 100f;
                        float newValue = Math.round((value - 0.01f) * 100) / 100f;
                        if (newValue >= 0.50f) {
                            String formattedValue = String.format("%.2f", newValue);
                            etCarWidth3.setText(formattedValue);
                        } else {
                            ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.range), Color.parseColor("#FF9800"));
                        }


                    }
                });
                btnIncreaseCarWidth3.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        float value = 0.0f;
                        value = Float.parseFloat(etCarWidth3.getText().toString().trim());
                        value = Math.round(value * 100) / 100f;
                        float newValue = Math.round((value + 0.01f) * 100) / 100f;
                        if (newValue <= 2.00f) {
                            String formattedValue = String.format("%.2f", newValue);
                            etCarWidth3.setText(formattedValue);
                        } else {
                            ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.range), Color.parseColor("#FF9800"));
                        }

                    }
                });

                Button btnDecreaseCarWidth4 = dialogView.findViewById(R.id.btnDecreaseCarWidth4);
                EditText etCarWidth4 = dialogView.findViewById(R.id.etCarWidth4);
                etCarWidth4.addTextChangedListener(new TextWatcher() {
                    @Override
                    public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                    }

                    @Override
                    public void onTextChanged(CharSequence s, int start, int before, int count) {
                    }

                    @Override
                    public void afterTextChanged(Editable s) {
                        if (s.toString().isEmpty()) return;

                        try {
                            float value = Float.parseFloat(s.toString());

                            // 判断数字是否在范围内
                            if (value < 0.20f || value > 2.00f) {
                                etCarWidth4.setError(getString(R.string.range_plan));
                                return;
                            }

                            // 使用正则表达式验证是否最多保留两位小数
                            if (!s.toString().matches("^(0|[1-9]\\d*)(\\.\\d{0,2})?$")) {
                                etCarWidth4.setError(getString(R.string.range1_plan));
                                return;
                            }

                        } catch (NumberFormatException e) {
                            etCarWidth4.setError(getString(R.string.range2_plan));
                        }
                    }
                });
                Button btnIncreaseCarWidth4 = dialogView.findViewById(R.id.btnIncreaseCarWidth4);
                btnDecreaseCarWidth4.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {

                        float value = 0.0f;
                        value = Float.parseFloat(etCarWidth4.getText().toString().trim());
                        value = Math.round(value * 100) / 100f;
                        float newValue = Math.round((value - 0.01f) * 100) / 100f;
                        if (newValue >= 0.20f) {
                            String formattedValue = String.format("%.2f", newValue);
                            etCarWidth4.setText(formattedValue);
                        } else {
                            ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.range), Color.parseColor("#FF9800"));
                        }


                    }
                });
                btnIncreaseCarWidth4.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        float value = 0.0f;
                        value = Float.parseFloat(etCarWidth4.getText().toString().trim());
                        value = Math.round(value * 100) / 100f;
                        float newValue = Math.round((value + 0.01f) * 100) / 100f;
                        if (newValue <= 2.00f) {
                            String formattedValue = String.format("%.2f", newValue);
                            etCarWidth4.setText(formattedValue);
                        } else {
                            ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.range), Color.parseColor("#FF9800"));
                        }

                    }
                });


                // 创建AlertDialog
                AlertDialog.Builder builder = new AlertDialog.Builder(this);

                builder.setView(dialogView)
                        .setCancelable(true);

                // 设置标题和内容
                Button btnCancel = dialogView.findViewById(R.id.btnCancel);
                Button btnConfirm = dialogView.findViewById(R.id.btnConfirm);


                // 创建并显示对话框
                alertPlanParametersDialog = builder.create();
                alertPlanParametersDialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent); // 设置透明背景
                alertPlanParametersDialog.setOnCancelListener(new DialogInterface.OnCancelListener() {
                    @Override
                    public void onCancel(DialogInterface dialog) {
                        // 这里是点击外部区域或按返回键取消对话框时的回调
//                        Log.d("Dialog", "对话框已取消");
                        // 你可以在这里执行取消后的逻辑
                        isonPlanClick = true;
                        alertPlanParametersDialog.dismiss(); // 取消对话框
                    }
                });
                alertPlanParametersDialog.show();


                btnCancel.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        isonPlanClick = true;
                        alertPlanParametersDialog.dismiss(); // 取消对话框


                    }
                });

                btnConfirm.setOnClickListener(new View.OnClickListener() {

                    @Override
                    public void onClick(View v) {
                        showLoading();
                        isonPlanClick = true;
                        try {
                            double value1 = Double.parseDouble(etCarWidth1.getText().toString().trim());
                            value1 = Math.round(value1 * 100.0) / 100.0;
                            double value2 = Double.parseDouble(etCarWidth2.getText().toString().trim());
                            value2 = Math.round(value2 * 100.0) / 100.0;
                            double value3 = Double.parseDouble(etCarWidth3.getText().toString().trim());
                            value3 = Math.round(value3 * 100.0) / 100.0;
                            double value4 = Double.parseDouble(etCarWidth4.getText().toString().trim());
                            value4 = Math.round(value4 * 100.0) / 100.0;
                            boolean allInRange =
                                    (0.2 <= value1 && value1 <= 2.0) &&
                                            (0.2 <= value2 && value2 <= 2.0) &&
                                            (0.5 <= value3 && value3 <= 2.0) &&  // value3 范围不同
                                            (0.2 <= value4 && value4 <= 2.0);

                            Log.e("dyh", mapId);
                            Log.e("dyh", removeExtension(mapId));
                            if (allInRange) {
                                JSONObject loginJson = new JSONObject();
                                loginJson.put("mapId", removeExtension(mapId));
                                loginJson.put("robot_width", value1);
                                loginJson.put("headland_width", value2);
                                loginJson.put("operation_width", value3);
                                loginJson.put("min_turning_radius", value4);
                                loginJson.put("step_angle", radians);
//                                loginJson.put("step_angle", 3.14+1.57);

                                loginJson.put("border", jsonArrayPoints1);

                                loginJson.put("obstacales", jsonArrayPoints2);
                                JSONObject res = new JSONObject();
                                res.put("value", loginJson);

                                Log.e("dyh", res.toString());


                                String jsonBody = res.toString();
                                Log.i(TAG, "onClick: =====================" + jsonBody);

//                                runOnUiThread(() -> {
//                                    hideLoading();
//                                });

                                Log.w("111", "11111 : " + jsonBody);
                                HttpUtil.post(ApiConstants.planningPath_POST(), jsonBody, headers, language, new HttpUtil.HttpCallback() {
                                    @Override
                                    public void onSuccess(String response) {
                                        DLog.d("HTTP", "POST 请求成功: " + response);
                                        alertPlanParametersDialog.dismiss();
                                        runOnUiThread(() -> {
                                            hideLoading();
                                        });

                                        Gson gson = new Gson();
                                        JsonObject jsonObject = gson.fromJson(response, JsonObject.class);

                                        boolean success = jsonObject.getAsJsonArray("result")
                                                .get(0)
                                                .getAsJsonObject()
                                                .get("success")
                                                .getAsBoolean();  // ✅ 获取布尔值
                                        String msg = jsonObject.getAsJsonArray("result")
                                                .get(0)
                                                .getAsJsonObject()
                                                .get("msg")
                                                .getAsString();

                                        if (success) {
//                                            ToastUtils.showCustomToast(OperationActivity.this, "规划成功！", Color.parseColor("#4CAF50"));

                                            Gson gson1 = new Gson();

                                            // 解析 JSON 为 JsonObject
                                            JsonObject jsonObject1 = gson1.fromJson(msg, JsonObject.class);

                                            // 获取 path 字段
                                            String path = jsonObject1.getAsJsonArray("path").toString();
                                            Gson gson2 = new Gson();
                                            float[][] path_array = gson2.fromJson(path, float[][].class);
                                            float offsetX = startX;
                                            float offsetY = startY + (height * resolution);
                                            Log.i(TAG, "onSuccess: =============" + offsetX);
                                            Log.i(TAG, "onSuccess: =============" + offsetY);


                                            for (int i = 0; i < path_array.length; i++) {
                                                path_array[i][0] = path_array[i][0] - offsetX;
                                                path_array[i][1] = offsetY - path_array[i][1];
                                            }

                                            customView.setPoints(path_array, startIcon, endIcon);


                                            ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.successfully_planned), Color.parseColor("#4CAF50"));

                                        } else {

                                            if (msg.equals("")) {
                                                ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.Planning_failed), Color.parseColor("#F44336"));
                                            } else {
                                                ToastUtils.showCustomToast(OperationActivity.this, msg, Color.parseColor("#F44336"));
                                            }

                                        }


                                    }

                                    @Override
                                    public void onFailure(String error) {
                                        alertPlanParametersDialog.dismiss();
                                        runOnUiThread(() -> {
                                            hideLoading();
                                        });
                                        Log.i(TAG, "onFailure:" + error);
                                        //查询设备在线不在线
                                        device_detail();
                                        if (error.contains("<html>")) {
                                            ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.err_message1), Color.parseColor("#F44336"));
                                        } else {


                                            try {
                                                JSONObject errJson = new JSONObject(error);
                                                String errorMessage = errJson.optString("message", getString(R.string.request_failed));
                                                ToastUtils.showCustomToast(OperationActivity.this, errorMessage, Color.parseColor("#F44336"));
                                            } catch (JSONException e) {
                                                ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.Planning_failed), Color.parseColor("#F44336"));
                                                Log.e("HTTP", "JSON解析错误", e); // Log the exception for debugging
                                            }
                                        }
                                    }
                                });


                            } else {
                                ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.range_value), Color.parseColor("#FF9800"));

                            }


                        } catch (JSONException e) {
                            ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.range_value), Color.parseColor("#FF9800"));
                        }


                    }
                });
            } else {
                isonPlanClick = true;
                ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.draw_plan), Color.parseColor("#FF9800"));
            }
        } else {
            ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.Frequent_operation), Color.parseColor("#FF9800"));
        }


    }

    //保存
    public void onPhotoAdd(View view) throws JSONException {
        if (isAdd) {
            isAdd = false;
            if (isonPhotoAdd) {
                isonPhotoAdd = false;


                JSONObject detailObj = new JSONObject(deitl);
                String detailString = detailObj.getString("detail");
                JSONObject detailJson = new JSONObject(detailString);
                startX = (float) detailJson.getDouble("startX");
                startY = (float) detailJson.getDouble("startY");
                startYaw = (float) detailJson.getDouble("startYaw");
                resolution = (float) detailJson.getDouble("res");
                height = (float) detailJson.getDouble("height");


                // 访问 CustomView 的 pointsGroup1
                points1 = customView.getPointsGroup1(startX, startY, height, startYaw, resolution);
                points2 = customView.getPointsGroup2(startX, startY, height, startYaw, resolution);

                Gson gsonPoints1 = new Gson();
                String jsonStringPoints1 = gsonPoints1.toJson(points1);
                Gson gsonPoints2 = new Gson();
                String jsonStringPoints2 = gsonPoints2.toJson(points2);
                JSONObject deitlJson = new JSONObject(deitl);

//            if (!jsonStringPoints1.equals("null") && !jsonStringPoints1.equals("[]")) {
                showLoading();
                JSONObject loginJson = new JSONObject();
                loginJson.put("mapName", deitlJson.getString("mapName"));
                loginJson.put("mapId", deitlJson.getString("mapId"));

                loginJson.put("border", jsonStringPoints1);


                loginJson.put("obstacales", jsonStringPoints2);


                Log.i(TAG, "onPhotoAdd: " + deitl);

                String jsonBody = loginJson.toString();
                Log.i(TAG, "onPhotoAdd: =====================加规划后的path路径" + jsonBody);
                customView.setPointDraggingEnabled(false);
                customView.stopPainting();
                updateButton.setBackgroundResource(R.drawable.operation_btn);
                updateButton.setEnabled(true);
                stopUpdateButton.setBackgroundResource(R.drawable.operation_btn);
                stopUpdateButton.setEnabled(true);
                drawGroup1Button.setBackgroundResource(R.drawable.operation_btn);
                drawGroup1Button.setText(R.string.operation_border);
                drawGroup1Button.setEnabled(true);
                drawGroup2Button.setBackgroundResource(R.drawable.operation_btn);
                drawGroup2Button.setText(R.string.operation_obstacles);
                drawGroup2Button.setEnabled(true);
                OperationBtn.setBackgroundResource(R.drawable.operation_btn);
                OperationBtn.setEnabled(true);
                HttpUtil.put(ApiConstants.PHOTO_ADD_POST(Id), jsonBody, headers, language, new HttpUtil.HttpCallback() {
                    @Override
                    public void onSuccess(String response) {
                        Log.d("HTTP", "POST 请求成功: " + response);
                        isonPhotoAdd = true;
                        runOnUiThread(() -> {
                            hideLoading();
                        });
                        ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.save_suceess), Color.parseColor("#4CAF50"));
                    }

                    @Override
                    public void onFailure(String error) {
                        runOnUiThread(() -> {
                            hideLoading();
                        });
                        isonPhotoAdd = true;

                        if (error.contains("<html>")) {
                            ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.err_message1), Color.parseColor("#F44336"));
                        } else {
                            try {
                                JSONObject errJson = new JSONObject(error);
                                String errorMessage = errJson.optString("message");
                                ToastUtils.showCustomToast(OperationActivity.this, errorMessage, Color.parseColor("#F44336"));
                            } catch (JSONException e) {
                                ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.Save_failed), Color.parseColor("#F44336"));
                                Log.e("HTTP", "JSON解析错误", e); // Log the exception for debugging
                            }
                        }
                    }
                });
//            } else {
//                isonPhotoAdd = true;
//                ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.plan), Color.parseColor("#FF9800"));
//
//            }
            } else {
                ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.Frequent_operation), Color.parseColor("#FF9800"));
            }
        } else {
            ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.draw_border_obstacle), Color.parseColor("#FF9800"));
        }

    }

    //回收
    public void onFoldClick(View view) {
        TranslateAnimation animation;

        // Create a translation animation to move the bottom_sheet off the screen
        animation = new TranslateAnimation(0, 0, 0, bottom_sheet.getHeight());
        animation.setDuration(300);
        animation.setFillAfter(true);

        // Start the animation
        bottom_sheet.startAnimation(animation);

        // After the animation completes, make the layout gone and show the fold button
        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                bottom_sheet.setVisibility(View.GONE);
                fold.setVisibility(View.GONE);
                expand.setVisibility(View.VISIBLE);
                tabLayout.setVisibility(View.GONE);
                viewPager.setVisibility(View.GONE);
            }
        }, 300);  // Make sure this delay matches the duration of the animation
    }


    public void onExpandClick(View view) {
        TranslateAnimation animation;

        animation = new TranslateAnimation(0, 0, bottom_sheet.getHeight(), 0);
        expand.setVisibility(View.GONE);
        fold.setVisibility(View.VISIBLE);
        bottom_sheet.setVisibility(View.VISIBLE);
        tabLayout.setVisibility(View.VISIBLE);
        viewPager.setVisibility(View.VISIBLE);

        animation.setDuration(300);
        animation.setFillAfter(true);

        bottom_sheet.startAnimation(animation);


    }


    public void onSwitchModeClick(View view) {
        //切换驾驶模式
        if (heartbeats) {
            stopHeartBeat();
        }
        TextView toggleButton = findViewById(R.id.toggle_button);
        HorizontalScrollView firstLayout = findViewById(R.id.one_layout);
        HorizontalScrollView secondLayout = findViewById(R.id.tow_layout);
//        LinearLayout seekBar_layout = findViewById(R.id.seekBar);
        LinearLayout function_layout = findViewById(R.id.function);


        if (secondLayout.getVisibility() == View.GONE) {
            customView.setEditMode(true);
            secondLayout.setVisibility(View.VISIBLE);
            firstLayout.setVisibility(View.GONE);
            seekBar_layout.setVisibility(View.GONE);
            function_layout.setVisibility(View.GONE);
            joystick_layout.setVisibility(View.GONE);

            TranslateAnimation animation;

            animation = new TranslateAnimation(0, 0, 0, bottom_sheet.getHeight());
            animation.setDuration(0);
            animation.setFillAfter(true);

            // Start the animation
            bottom_sheet.startAnimation(animation);
            bottom_sheet.setVisibility(View.GONE);
            fold.setVisibility(View.GONE);
            expand.setVisibility(View.GONE);
            tabLayout.setVisibility(View.GONE);
            viewPager.setVisibility(View.GONE);

            toggleButton.setText(R.string.operation_drivingMode);
            customView.setPointDraggingEnabled(false);
        } else {
            customView.setEditMode(false);
            secondLayout.setVisibility(View.GONE);
            firstLayout.setVisibility(View.VISIBLE);
            seekBar_layout.setVisibility(View.VISIBLE);
            function_layout.setVisibility(View.VISIBLE);
            joystick_layout.setVisibility(View.VISIBLE);

            expand.setVisibility(View.VISIBLE);

            toggleButton.setText(R.string.operation_edit);
            customView.stopPainting();
        }


    }

    public void onSetUpClick(View view) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        LayoutInflater inflater = LayoutInflater.from(this);
        View dialogView = inflater.inflate(R.layout.dialog_image, null);


        // 绑定点击事件
        LinearLayout btnLanguage = dialogView.findViewById(R.id.btn_language);
        LinearLayout btnChangePassword = dialogView.findViewById(R.id.btn_change_password);
        LinearLayout btnLogout = dialogView.findViewById(R.id.btn_logout);
        TextView userText = dialogView.findViewById(R.id.userText);
        userText.setText(userNmae);

        builder.setView(dialogView);
        AlertDialog dialog = builder.create();
        dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent); // 设置透明背景
        dialog.show();


        btnLanguage.setOnClickListener(v -> {
            // Inflate the custom layout for the dialog
            View dialogViewLanguage = getLayoutInflater().inflate(R.layout.activity_settings, null);

            // Create the AlertDialog and set the custom view
            AlertDialog.Builder builderLanguage = new AlertDialog.Builder(OperationActivity.this);
            builderLanguage.setView(dialogViewLanguage)
                    .setCancelable(true);  // Make it dismissable by tapping outside the dialog

            // Create the dialog
            AlertDialog dialogLanguage = builderLanguage.create();
            dialogLanguage.getWindow().setBackgroundDrawableResource(android.R.color.transparent); // 设置透明背景

            // Find the buttons in the dialog layout
            Button btnEnglish = dialogViewLanguage.findViewById(R.id.btn_english);
            Button btnChinese = dialogViewLanguage.findViewById(R.id.btn_chinese);
            Button btnKorean = dialogViewLanguage.findViewById(R.id.btn_korean);

            // Set click listeners for each button to change the language
            btnEnglish.setOnClickListener(v1 -> {
//                SharedPreferences.Editor editor = getSharedPreferences("Settings", MODE_PRIVATE).edit();
//                editor.putString("language", "en");
//                editor.apply();
//                setAppLocale("en");


                if (heartbeats) {
                    stopHeartBeat();
                }
                dialogLanguage.dismiss();  // Dismiss the dialog
                dialog.dismiss();
//                Intent intent = new Intent(this, OperationActivity.class);
//                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
//                startActivity(intent);

                SharedPreferences.Editor editor = getSharedPreferences("Settings", MODE_PRIVATE).edit();
                editor.putString("language", "en");
                editor.apply();

                // 重启 Activity：语言将在 attachBaseContext 中加载
                Intent intent = new Intent(this, OperationActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);

            });
            btnChinese.setOnClickListener(v1 -> {
//                SharedPreferences.Editor editor = getSharedPreferences("Settings", MODE_PRIVATE).edit();
//                editor.putString("language", "zh");
//                editor.apply();
//                setAppLocale("zh");
                if (heartbeats) {
                    stopHeartBeat();
                }
                dialogLanguage.dismiss();  // Dismiss the dialog
                dialog.dismiss();
//                Intent intent = new Intent(this, OperationActivity.class);
//                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
//                startActivity(intent);

                SharedPreferences.Editor editor = getSharedPreferences("Settings", MODE_PRIVATE).edit();
                editor.putString("language", "zh");
                editor.apply();

                // 重启 Activity：语言将在 attachBaseContext 中加载
                Intent intent = new Intent(this, OperationActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);

            });
            btnKorean.setOnClickListener(v1 -> {
//                SharedPreferences.Editor editor = getSharedPreferences("Settings", MODE_PRIVATE).edit();
//                editor.putString("language", "ko");
//                editor.apply();
//                setAppLocale("ko");
                if (heartbeats) {
                    stopHeartBeat();
                }
                dialogLanguage.dismiss();  // Dismiss the dialog
                dialog.dismiss();
//                Intent intent = new Intent(this, OperationActivity.class);
//                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
//                startActivity(intent);

                SharedPreferences.Editor editor = getSharedPreferences("Settings", MODE_PRIVATE).edit();
                editor.putString("language", "ko");
                editor.apply();

                // 重启 Activity：语言将在 attachBaseContext 中加载
                Intent intent = new Intent(this, OperationActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
            });

            dialogLanguage.show();

        });

        btnChangePassword.setOnClickListener(v -> {
            // 获取自定义布局
            LayoutInflater inflaterchangePsd = getLayoutInflater();
            View dialogViewchangePsd = inflaterchangePsd.inflate(R.layout.dialog_change_password, null);
            EditText inputField = dialogViewchangePsd.findViewById(R.id.inputPsd);
            EditText newInputField = dialogViewchangePsd.findViewById(R.id.inputNewPsd);
            EditText newInputFieldAgan = dialogViewchangePsd.findViewById(R.id.inputPsdAgan);

            // 创建AlertDialog
            AlertDialog.Builder builderchangePsd = new AlertDialog.Builder(this);

            builderchangePsd.setView(dialogViewchangePsd)
                    .setCancelable(true);

            // 设置标题和内容
            Button security_sure = dialogViewchangePsd.findViewById(R.id.security_sure);
            Button security_close = dialogViewchangePsd.findViewById(R.id.security_close);
            setupButtonEffect(security_sure);
            setupButtonEffect(security_close);

            // 创建并显示对话框
            AlertDialog alertChangePsdDialog = builderchangePsd.create();
            alertChangePsdDialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent); // 设置透明背景
            alertChangePsdDialog.show();


            security_close.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    alertChangePsdDialog.dismiss(); // 取消对话框

                }
            });

            security_sure.setOnClickListener(new View.OnClickListener() {

                @Override
                public void onClick(View v) {

                    String inputPsd = inputField.getText().toString();
                    String inputNewPsd = newInputField.getText().toString();
                    String inputNewPsdAgan = newInputFieldAgan.getText().toString();


                    if (!inputPsd.isEmpty() && !inputNewPsd.isEmpty() && !inputNewPsdAgan.isEmpty()) {
                        if (inputNewPsd.equals(inputNewPsdAgan)) {
                            try {
                                showLoading();
                                JSONObject loginJson = new JSONObject();
                                loginJson.put("oldPassword", inputPsd);
                                loginJson.put("newPassword", inputNewPsd);

                                String jsonBody = loginJson.toString();
                                HttpUtil.put(ApiConstants.modify_PUT, jsonBody, headers, language, new HttpUtil.HttpCallback() {
                                    @Override
                                    public void onSuccess(String response) {
                                        runOnUiThread(() -> {
                                            hideLoading();
                                        });
                                        alertChangePsdDialog.dismiss();
                                        dialog.dismiss();
                                        ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.modify), Color.parseColor("#4CAF50"));
                                        Intent intent = new Intent(OperationActivity.this, MainActivity.class);
                                        startActivity(intent);
                                        finish();

                                    }

                                    @Override
                                    public void onFailure(String error) {
                                        runOnUiThread(() -> {
                                            hideLoading();
                                        });
                                        Log.e("HTTP", "POST 请求失败: " + error);
                                        if (error.contains("<html>")) {
                                            ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.err_message1), Color.parseColor("#F44336"));
                                        } else {
                                            try {
                                                JSONObject errJson = new JSONObject(error);
                                                String errorMessage = errJson.optString("message");
                                                ToastUtils.showCustomToast(OperationActivity.this, errorMessage, Color.parseColor("#F44336"));
                                            } catch (JSONException e) {
                                                ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.Modification_failed), Color.parseColor("#F44336"));
                                                Log.e("HTTP", "JSON解析错误", e); // Log the exception for debugging
                                            }
                                        }

                                    }
                                });
                            } catch (JSONException e) {
                                ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.format_error), Color.parseColor("#FF9800"));
                            }

                        } else {
                            ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.map_isPas), Color.parseColor("#FF9800"));
                        }


                    } else {
                        ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.map_empty), Color.parseColor("#FF9800"));

                    }

                }
            });

        });

        btnLogout.setOnClickListener(v -> {
            dialog.dismiss(); // 取消对话框
            if (heartbeats) {
                stopHeartBeat();
            }
            Intent intent = new Intent(OperationActivity.this, MainActivity.class);
            startActivity(intent);
            finish();
        });


    }

    public static String removeExtension(String fileName) {
        Log.e("dyh", fileName);
        if (fileName != null && !fileName.isEmpty()) {
            int dotIndex = fileName.lastIndexOf(".");
            if (dotIndex != -1) {
                return fileName.substring(0, dotIndex);
            }
            return fileName; // 如果没有"."，返回原始字符串
        } else {
            return "";
        }


    }


    public void setupButtonEffect(View button) {
        button.setOnTouchListener((v, event) -> {
            switch (event.getAction()) {
                case MotionEvent.ACTION_DOWN:
                    // 按下时缩小
                    v.setScaleX(0.8f);
                    v.setScaleY(0.8f);
                    // 创建带圆角的背景
//                    GradientDrawable drawable = new GradientDrawable();
//                    drawable.setColor(Color.parseColor("#0063C9")); // 设置背景颜色
//                    drawable.setCornerRadius(20f); // 设置圆角半径（单位是 px）
//
//                    // 设置背景
//                    v.setBackground(drawable);
                    break;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    // 抬起时恢复原状
                    v.setScaleX(1.0f);
                    v.setScaleY(1.0f);
//                    GradientDrawable drawable_ = new GradientDrawable();
//                    drawable_.setColor(Color.parseColor("#409EFF")); // 设置背景颜色
//                    drawable_.setCornerRadius(20f); // 设置圆角半径（单位是 px）
//
//                    // 设置背景
//                    v.setBackground(drawable_);
                    break;
            }
            return false; // 继续处理点击事件
        });
    }


    @Override
    public void onStart() {
        super.onStart();
        Log.i(TAG, "onStart: 注册台、、、、、、、、、、、、、、、、");
        EventBus.getDefault().register(this); // 注册 EventBus
    }

    @Override
    public void onStop() {
        super.onStop();
        if (heartbeats) {
            stopHeartBeat();
        }
        joystickView.changeBtnColor();
        Log.i(TAG, "onStop: 跳转或者后台、、、、、、、、、、、、、、、、、、、、、、、、、、、、、、、、、、、、、、、、、、、、、、、、、、、、、、、、、");
        EventBus.getDefault().unregister(this); // 取消注册 EventBus
    }


    // 处理 WebSocket 消息
    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onWebSocketMessageEvent(WebSocketMessageEvent event) {

        // 在这里处理 WebSocket 消息
        String type = event.getType();
        String message = event.getMessage();
        if ("operation".equals(type)) {
            try {
                JSONObject payload = new JSONObject(message);
                JSONObject value = payload.getJSONObject("payload")
                        .getJSONObject("value");
                String property = value.getString("property");
                switch (property) {
                    case "mapImg": {
                        Log.w("dyh", "mapImg");
                        if (isdisplayMap) {
                            String formatValue = value.getString("formatValue");
//                        Log.i(TAG, "onWebSocketMessageEvent: " + formatValue);
                            try {
                                String[] parts = formatValue.split("--");
                                Log.w("333", Arrays.toString(parts));
                                if (parts.length < 2) {
                                    Log.e(TAG, "格式错误，parts 长度小于2，formatValue = " + formatValue);
                                    return; // 或者做其他兜底处理
                                }
//                            Log.i(TAG, "onWebSocketMessageEvent: =============" + parts[0]);
//                            Log.i(TAG, "onWebSocketMessageEvent: =============" + parts[1]);

                                scale_value = Double.parseDouble(parts[0]);
                                startX = Float.parseFloat(parts[1]);
                                startY = Float.parseFloat(parts[2]);
                                height = Float.parseFloat(parts[3]);
                                byte[] pgmBytes = Base64.decode(parts[4], Base64.DEFAULT);
                                customView.loadImageFromBase64(pgmBytes, startYaw, width, height, resolution, OperationActivity.this);

                            } catch (Exception e) {
                                Log.e(TAG, "解析失败: " + e.getMessage(), e);
                            }


                        }
                        break;
                    }
                    case "position": {
                        Log.w("dyh", "position");
                        String formatValue = value.getString("formatValue");
                        JSONArray jsonArray = new JSONArray(formatValue);
                        numbers = new double[]{Double.parseDouble(jsonArray.getString(0)), Double.parseDouble(jsonArray.getString(1)), Double.parseDouble(jsonArray.getString(2))};

                        double offsetX = startX * scale_value;
                        double offsetY = startY * scale_value + (height * 0.05f);

                        double firstNumber = numbers[0] * scale_value;
                        double scondNumber = numbers[1] * scale_value;
                        double numbers1 = firstNumber - offsetX;
                        double numbers2 = offsetY - scondNumber;
                        double[] numbers3 = {numbers1, numbers2, Double.parseDouble(jsonArray.getString(2))};


                        customView.setCarPoints(numbers3, CarImage);

                        break;
                    }
                    case "mapName": {
                        String formatValue = value.getString("formatValue");
//                        Log.i(TAG, "onWebSocketMessageEvent: ______________________________名称" + formatValue);
                        mapNameWeb = formatValue;


                        Log.w("dyh", "mapName");
                        if (mapList.size() > 0) {
                            int index_ = -1;
                            for (int i = 0; i < mapList.size(); i++) {
                                HashMap<String, Object> photoMap = mapList.get(i);
                                String name = (String) photoMap.get("mapId");

                                if (mapNameWeb.equals(removeExtension(name))) {
                                    index_ = i;
                                    break;
                                }
                            }

                            if (index_ != -1) {
                                mapSpinner.setSelection(index_); // UI 操作 ✅

                                startBtn.setEnabled(true);
                                startBtn.setBackgroundResource(R.drawable.operation_btn);
                                setPointBtn.setEnabled(true);
                                setPointBtn.setBackgroundResource(R.drawable.operation_btn);
                                pauseBtn.setEnabled(true);
                                pauseBtn.setBackgroundResource(R.drawable.operation_btn);
                                continueBtn.setEnabled(true);
                                continueBtn.setBackgroundResource(R.drawable.operation_btn);
                                endBtn.setEnabled(true);
                                endBtn.setBackgroundResource(R.drawable.operation_btn);
                                Enable_btn.setEnabled(true);
                                Enable_btn.setBackgroundResource(R.drawable.operation_btn);
                            }
                        }

                        if (index == 1) {
                            index = 2;
                            ismapNameWeb = true;
                        }
                        if (indexDevice == 1) {
                            indexDevice = 2;
                        } else {
                            isMapPhoto(mapImg);
                        }

                        if (isShowIsMap) {
                            if (mapId != null && !mapId.isEmpty()) {
                                if (mapNameWeb.equals(removeExtension(mapId))) {
                                    startBtn.setEnabled(true);
                                    startBtn.setBackgroundResource(R.drawable.operation_btn);
                                    setPointBtn.setEnabled(true);
                                    setPointBtn.setBackgroundResource(R.drawable.operation_btn);
                                    pauseBtn.setEnabled(true);
                                    pauseBtn.setBackgroundResource(R.drawable.operation_btn);
                                    continueBtn.setEnabled(true);
                                    continueBtn.setBackgroundResource(R.drawable.operation_btn);
                                    endBtn.setEnabled(true);
                                    endBtn.setBackgroundResource(R.drawable.operation_btn);
                                    Enable_btn.setEnabled(true);
                                    Enable_btn.setBackgroundResource(R.drawable.operation_btn);


                                }
                            }

                            isShowIsMap = false;

                        }


                        break;
                    }
                }


            } catch (JSONException e) {
                Log.i(TAG, "onWebSocketMessageEvent: =======================wes");
            }
        }

//        if ("events".equals(type)) {
//            try {
//                JSONObject jsonObject = new JSONObject(message);
//                JSONObject payload = jsonObject.optJSONObject("payload");
//                JSONObject value = payload.optJSONObject("value");
////                String eventDate = value.optString("event");
//                JSONObject data = value.optJSONObject("data");
////                String eventName = data.optString("eventName");
//                String content = data.optString("content");
//
//                if (content.equals("控制超时")){
//                    ToastUtils.showCustomToast(OperationActivity.this, getString(R.string.control_timeout), Color.parseColor("#FF9800"));
//                }
//            } catch (JSONException e) {
//                Log.i(TAG, "onWebSocketMessageEvent: =======================wes");
//            }
//
//        }


    }


    private void showLoading() {
        if (!loadingDialog.isShowing()) {
            // 获取 ProgressBar 组件
            ProgressBar progressBar = loadingDialog.findViewById(R.id.progressBar);

            Animation rotateAnimation = AnimationUtils.loadAnimation(this, R.anim.rotate_animation);

            progressBar.startAnimation(rotateAnimation);
            loadingDialog.show();
        }
    }

    private void hideLoading() {
        if (loadingDialog.isShowing()) {
            loadingDialog.dismiss();
            // 获取 ProgressBar 组件
            ProgressBar progressBar = loadingDialog.findViewById(R.id.progressBar);

            progressBar.clearAnimation();
        }
    }


    @Override
    protected void attachBaseContext(Context newBase) {
        super.attachBaseContext(LocaleHelper.setLocale(newBase, getSavedLanguage(newBase)));
    }

    private String getSavedLanguage(Context context) {
        SharedPreferences prefs = context.getSharedPreferences("Settings", MODE_PRIVATE);
        return prefs.getString("language", "ko"); // 默认是韩语
    }


}
