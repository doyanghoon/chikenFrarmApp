package com.example.chickenfarmapp.util;

import static androidx.constraintlayout.motion.utils.Oscillator.TAG;

import android.graphics.Bitmap;
import android.graphics.Color;
import android.util.Base64;
import android.util.Log;

import java.io.*;

public class PGMUtils_ {

    public static Bitmap loadPGM(byte[] base64Data) throws IOException {
//        Log.i(TAG, "loadPGM: iiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiii" + base64Data);


        ByteArrayInputStream bis = new ByteArrayInputStream(base64Data);
        DataInputStream dis = new DataInputStream(bis);

        // 读取 PGM 头部信息
        String magicNumber = readNextToken(dis);
        if (!magicNumber.equals("P5")) {
            throw new IOException("Only P5 PGM format is supported");
        }

        int width = Integer.parseInt(readNextToken(dis));
        int height = Integer.parseInt(readNextToken(dis));
        int maxGray = Integer.parseInt(readNextToken(dis));

        if (maxGray > 255) {
            throw new IOException("Only 8-bit PGM files are supported");
        }

        // 读取 PGM 数据
        Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        byte[] pixelData = new byte[width * height];
        dis.readFully(pixelData);

        // 转换灰度图到 Bitmap
        int[] pixels = new int[width * height];
        for (int i = 0; i < pixelData.length; i++) {
            int gray = pixelData[i] & 0xFF;
            pixels[i] = Color.rgb(gray, gray, gray);
        }

        bitmap.setPixels(pixels, 0, width, 0, 0, width, height);
        dis.close();
        return bitmap;
    }

    // 解析 PGM 头部的 Token（跳过空格和注释）
    private static String readNextToken(DataInputStream dis) throws IOException {
        StringBuilder sb = new StringBuilder();
        byte b;
        do {
            b = dis.readByte();
            if (b == '#') { // 跳过注释
                while ((b = dis.readByte()) != '\n');
            }
        } while (Character.isWhitespace(b));

        do {
            sb.append((char) b);
            b = dis.readByte();
        } while (!Character.isWhitespace(b));

        return sb.toString();
    }


}
