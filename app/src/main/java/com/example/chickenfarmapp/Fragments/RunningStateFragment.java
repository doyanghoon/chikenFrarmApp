package com.example.chickenfarmapp.Fragments;

import static androidx.constraintlayout.motion.utils.Oscillator.TAG;

import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.example.chickenfarmapp.Event.WebSocketMessageEvent;
import com.example.chickenfarmapp.R;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;
import org.json.JSONException;
import org.json.JSONObject;

public class RunningStateFragment extends Fragment {
    private View view;

    public RunningStateFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        view = inflater.inflate(R.layout.fragment_running_state, container, false);
        return view;
    }

    @Override
    public void onStart() {
        super.onStart();
        EventBus.getDefault().register(this); // 注册 EventBus
    }

    @Override
    public void onStop() {
        super.onStop();
        EventBus.getDefault().unregister(this); // 取消注册 EventBus
    }

    // 处理 WebSocket 消息
    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onWebSocketMessageEvent(WebSocketMessageEvent event) {
        // 在这里处理 WebSocket 消息
        String type = event.getType();
        String message = event.getMessage();
        if ("properties".equals(type)) {
//            Log.d("RunningStateFragment", "Received WebSocket message: " + message);
            try {
                JSONObject payload = new JSONObject(message);
                //右电机
                JSONObject value = payload.getJSONObject("payload")
                        .getJSONObject("value");
                String property = value.getString("property");

                switch (property) {
                    case "rightMotor": {
                        JSONObject formatValue = value.getJSONObject("formatValue");

                        String I = formatValue.getString("I");
                        String U = formatValue.getString("U");
                        String speed = formatValue.getString("speed");
                        String status = formatValue.getString("status");
                        TextView RMI = view.findViewById(R.id.RMI);
                        TextView RMS = view.findViewById(R.id.RMS);
                        TextView RMU = view.findViewById(R.id.RMU);
                        TextView RMST = view.findViewById(R.id.RMST);
                        RMI.setText(I);
                        RMS.setText(speed);
                        RMU.setText(U);
                        RMST.setText(status);
                        break;
                    }
                    case "leftMotor": {
                        JSONObject formatValue = value.getJSONObject("formatValue");
                        String I = formatValue.getString("I");
                        String U = formatValue.getString("U");
                        String speed = formatValue.getString("speed");
                        String status = formatValue.getString("status");
                        TextView LMI = view.findViewById(R.id.LMI);
                        TextView LMS = view.findViewById(R.id.LMS);
                        TextView LMU = view.findViewById(R.id.LMU);
                        TextView LMST = view.findViewById(R.id.LMST);
                        LMI.setText(I);
                        LMS.setText(speed);
                        LMU.setText(U);
                        LMST.setText(status);

                        break;
                    }
                    case "rtkMod": {
                        String formatValue = value.getString("formatValue");
                        TextView rtkM = view.findViewById(R.id.rtkM);

                        rtkM.setText(formatValue);

                        break;
                    }
                    case "memory": {
                        String formatValue = value.getString("formatValue");
                        TextView memory = view.findViewById(R.id.memory);

                        memory.setText(formatValue);

                        break;
                    }
                    case "bms": {
                        JSONObject formatValue = value.getJSONObject("formatValue");
                        String mos_tempreture = formatValue.getString("mos_tempreture");
                        String max_tempreture = formatValue.getString("max_tempreture");
                        String U = formatValue.getString("U");
                        String min_tempreture = formatValue.getString("min_tempreture");
                        String single_max_vol = formatValue.getString("single_max_vol");
                        String battery_capacity = formatValue.getString("battery_capacity");
                        String power = formatValue.getString("power");
                        String single_min_vol = formatValue.getString("single_min_vol");
                        String status = formatValue.getString("status");
                        String I = formatValue.getString("I");
                        TextView bms_dl = view.findViewById(R.id.bms_dl);
                        TextView bms_dy = view.findViewById(R.id.bms_dy);
                        TextView bms_dll = view.findViewById(R.id.bms_dll);
                        TextView bms_zgl = view.findViewById(R.id.bms_zgl);
                        TextView bms_wd = view.findViewById(R.id.bms_wd);
                        TextView bms_zgwd = view.findViewById(R.id.bms_zgwd);
                        TextView bms_zdwd = view.findViewById(R.id.bms_zdwd);
                        TextView bms_zt = view.findViewById(R.id.bms_zt);
                        TextView bms_zgdy = view.findViewById(R.id.bms_zgdy);
                        TextView bms_zddy = view.findViewById(R.id.bms_zddy);
                        bms_dl.setText(battery_capacity);
                        bms_dy.setText(U);
                        bms_dll.setText(I);
                        bms_zgl.setText(power);
                        bms_wd.setText(mos_tempreture);
                        bms_zgwd.setText(max_tempreture);
                        bms_zdwd.setText(min_tempreture);
                        bms_zt.setText(status);
                        bms_zgdy.setText(single_max_vol);
                        bms_zddy.setText(single_min_vol);

                        break;
                    }
                    case "position": {
                        String formatValue = value.getString("formatValue");
                        TextView PS = view.findViewById(R.id.PS);

                        PS.setText(formatValue);
                        break;
                    }
                    case "mapImg": {
                        Log.i(TAG, "onWebSocketMessageEvent: =====================" + message);
                        break;
                    }

                    case "h2s": {
                        String formatValue = value.getString("formatValue");
                        TextView h2s = view.findViewById(R.id.h2s);

                        h2s.setText(formatValue);
                        break;
                    }
                    case "co2": {
                        String formatValue = value.getString("formatValue");
                        TextView co2 = view.findViewById(R.id.co2);
                        co2.setText(formatValue);
                        break;
                    }
                    case "nh3": {
                        String formatValue = value.getString("formatValue");
                        TextView nh3 = view.findViewById(R.id.nh3);
                        nh3.setText(formatValue);

                        break;
                    }
                    case "humidity": {
                        String formatValue = value.getString("formatValue");
                        TextView humidity = view.findViewById(R.id.humidity);
                        humidity.setText(formatValue);
                        break;
                    }
                    case "temperature": {
                        String formatValue = value.getString("formatValue");
                        TextView temperature = view.findViewById(R.id.temperature);
                        temperature.setText(formatValue);
                        break;
                    }

                }
            } catch (JSONException e) {
//            throw new RuntimeException(e);
            }
        }

    }


}

