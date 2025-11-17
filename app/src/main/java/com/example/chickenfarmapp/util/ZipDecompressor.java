package com.example.chickenfarmapp.util;
import static androidx.constraintlayout.motion.utils.Oscillator.TAG;

import android.util.Log;

import java.io.*;
import java.util.zip.*;

public class ZipDecompressor {
    public static byte[] unzipByteArray(byte[] zipData) throws IOException {
        try (ByteArrayInputStream byteArrayInputStream = new ByteArrayInputStream(zipData);
             ZipInputStream zipInputStream = new ZipInputStream(byteArrayInputStream);
             ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream()) {

            ZipEntry entry = zipInputStream.getNextEntry();
            if (entry == null) {
//                throw new IOException("ZIP 文件为空！");
                Log.i(TAG, "unzipByteArray: 文件为空");
                return null;
            }

            byte[] buffer = new byte[4096];
            int bytesRead;
            while ((bytesRead = zipInputStream.read(buffer)) != -1) {
                byteArrayOutputStream.write(buffer, 0, bytesRead);
            }

            return byteArrayOutputStream.toByteArray();
        }
    }
}
