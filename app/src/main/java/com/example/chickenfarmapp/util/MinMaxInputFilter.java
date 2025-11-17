package com.example.chickenfarmapp.util;

import android.text.InputFilter;
import android.text.Spanned;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class MinMaxInputFilter implements InputFilter {
    private final float min;
    private final float max;
    private final Pattern pattern;

    public MinMaxInputFilter(float min, float max) {
        this.min = min;
        this.max = max;
        // ✅ 允许 0 开头，最多 2 位整数，小数点后最多 2 位
        this.pattern = Pattern.compile("^(0(\\.\\d{0,2})?|([1-9]\\d{0,1}(\\.\\d{0,2})?))$\n");
    }

    @Override
    public CharSequence filter(CharSequence source, int start, int end, Spanned dest, int dstart, int dend) {
        String newValue = dest.subSequence(0, dstart) + source.toString() + dest.subSequence(dend, dest.length());

        if (newValue.isEmpty()) return null;

        // ✅ 检查格式（整数最多 2 位，小数最多 2 位）
        Matcher matcher = pattern.matcher(newValue);
        if (!matcher.matches()) return "";

        // ✅ 检查数值范围
        try {
            float input = Float.parseFloat(newValue);
            if (input < min || input > max) return "";
        } catch (NumberFormatException e) {
            return "";
        }

        return null;
    }
}
