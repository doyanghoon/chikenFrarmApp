package com.example.chickenfarmapp.util;


import android.content.Context;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import com.example.chickenfarmapp.R;

public class ToastUtils {

    private static Toast currentToast;

    // 显示自定义Toast的方法
    public static void showCustomToast(Context context, String message, int textColor) {
        if (currentToast != null) {
            currentToast.cancel();  // 取消之前显示的Toast
        }

        // Inflate the custom layout
        LayoutInflater inflater = LayoutInflater.from(context);
        View layout = inflater.inflate(R.layout.custom_toast, null);

        // 获取布局中的TextView并设置文本和颜色
        TextView toastText = layout.findViewById(R.id.toast_text);
        toastText.setText(message);
        toastText.setTextColor(textColor);

        // 创建新的Toast实例并显示
        currentToast = new Toast(context);
        currentToast.setDuration(Toast.LENGTH_SHORT);
        currentToast.setView(layout);
        currentToast.setGravity(Gravity.TOP | Gravity.CENTER_HORIZONTAL, 0, 100); // 100 是偏移量，可以调整
        currentToast.show();
    }
}

