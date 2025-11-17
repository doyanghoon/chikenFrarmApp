package com.example.chickenfarmapp.Fragments;

import static androidx.constraintlayout.motion.utils.Oscillator.TAG;

import android.graphics.Color;
import android.os.Bundle;
import androidx.fragment.app.Fragment;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ScrollView;
import android.widget.TableLayout;
import android.widget.TableRow;
import android.widget.TextView;

import com.example.chickenfarmapp.Event.WebSocketMessageEvent;
import com.example.chickenfarmapp.R;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class FeedbackLogFragment extends Fragment {
    private View view;
    private TableLayout tableLayout;
    private ScrollView scrollView;

    public FeedbackLogFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        view = inflater.inflate(R.layout.fragment_feedback_log, container, false);
        tableLayout = view.findViewById(R.id.event_manual_data);
        scrollView = view.findViewById(R.id.scrollView);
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
        if ("events".equals(type)) {
            //{"payload":{"timeString":"2025-03-18 10:48:25","timestamp":1742266105853,"value":{"data":{"content":"自动控制暂停！","eventName":"自动控制暂停"},"event":"info"}}}
//            Log.d("FeedbackLogFragment", "Received WebSocket message: " + message);
            try {
                JSONObject jsonObject = new JSONObject(message);
                JSONObject payload = jsonObject.optJSONObject("payload");
                JSONObject value = payload.optJSONObject("value");
                String eventDate = value.optString("event");
                JSONObject data = value.optJSONObject("data");
                String eventName = data.optString("eventName");
                String content = data.optString("content");


                String currentTime = getCurrentTime();

                TableRow tableRow = new TableRow(getContext());
                TextView notificationView = new TextView(getContext());
                notificationView.setText(eventName);
                notificationView.setPadding(5, 5, 5, 5);
                notificationView.setTextSize(14);
                notificationView.setLayoutParams(new TableRow.LayoutParams(0, TableRow.LayoutParams.WRAP_CONTENT, 1));


                TextView contentView = new TextView(getContext());
                contentView.setText(content);
                contentView.setPadding(5, 5, 5, 5);
                contentView.setTextSize(14);
                contentView.setLayoutParams(new TableRow.LayoutParams(0, TableRow.LayoutParams.WRAP_CONTENT, 1));


                TextView timeView = new TextView(getContext());
                timeView.setText(currentTime);
                timeView.setPadding(5, 5, 5, 5);
                timeView.setTextSize(14);
                timeView.setLayoutParams(new TableRow.LayoutParams(0, TableRow.LayoutParams.WRAP_CONTENT, 1));


                tableRow.addView(notificationView);
                tableRow.addView(contentView);
                tableRow.addView(timeView);


                tableLayout.addView(tableRow);


                View separator = new View(getContext());
                separator.setLayoutParams(new TableRow.LayoutParams(
                        TableRow.LayoutParams.MATCH_PARENT, 1));
                separator.setBackgroundColor(Color.parseColor("#BEBEBE"));
                tableLayout.addView(separator);

                scrollView.post(() -> scrollView.fullScroll(View.FOCUS_DOWN));

                switch (eventDate) {
                    case "info":
                        contentView.setTextColor(Color.parseColor("#43CF7C"));
                        timeView.setTextColor(Color.parseColor("#43CF7C"));
                        notificationView.setTextColor(Color.parseColor("#43CF7C"));
                        break;
                    case "error":
                        notificationView.setTextColor(Color.parseColor("#FF5733"));
                        contentView.setTextColor(Color.parseColor("#FF5733"));
                        timeView.setTextColor(Color.parseColor("#FF5733"));
                        break;
                    case "warn":
                        notificationView.setTextColor(Color.parseColor("#E6B000"));
                        contentView.setTextColor(Color.parseColor("#E6B000"));
                        timeView.setTextColor(Color.parseColor("#E6B000"));
                        break;
                }



            } catch (JSONException e) {
//            throw new RuntimeException(e);
            }
        }

    }

    private String getCurrentTime() {
        // 创建 SimpleDateFormat 实例
        SimpleDateFormat sdf = new SimpleDateFormat("MM-dd HH:mm:ss", Locale.getDefault());
        // 获取当前时间
        Date now = new Date();
        // 格式化并返回当前时间
        return sdf.format(now);
    }

}
