package com.chat.uikit.utils;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.net.wifi.WifiInfo;
import android.net.wifi.WifiManager;
import android.os.Build;
import android.provider.OpenableColumns;
import android.text.TextUtils;
import android.widget.Toast;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class DhUtils {
    public static Uri convertWebpToJpg(Context context, Uri webpUri) throws IOException {
        InputStream inputStream = null;
        OutputStream outputStream = null;
        File jpgFile = null;
        try {
            inputStream = context.getContentResolver().openInputStream(webpUri);
            if (inputStream == null) {
                throw new IOException("Cannot open input stream for URI: " + webpUri);
            }
            Bitmap bitmap = BitmapFactory.decodeStream(inputStream);
            if (bitmap == null) {
                throw new IOException("Failed to decode WEBP image from URI: " + webpUri);
            }
            String originalFileName = getFileName(context, webpUri);
            if (originalFileName == null) {
                originalFileName = "converted_image";
            }
            String baseName = originalFileName.replaceFirst("(?i)\\.webp$", "");
            File cacheDir = context.getCacheDir();
            jpgFile = new File(cacheDir, baseName + ".jpg");
            outputStream = new FileOutputStream(jpgFile);
            boolean saved = bitmap.compress(Bitmap.CompressFormat.JPEG, 95, outputStream);
            if (!saved) {
                throw new IOException("Failed to compress bitmap to JPEG");
            }
            return Uri.fromFile(jpgFile);
        } finally {
            if (inputStream != null) {
                try { inputStream.close(); } catch (IOException ignored) {}
            }
            if (outputStream != null) {
                try { outputStream.close(); } catch (IOException ignored) {}
            }
        }
    }
    private static String getFileName(Context context, Uri uri) {
        String result = null;
        if ("content".equals(uri.getScheme())) {
            try (android.database.Cursor cursor = context.getContentResolver()
                    .query(uri, null, null, null, null)) {
                if (cursor != null && cursor.moveToFirst()) {
                    int index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                    if (index >= 0) {
                        result = cursor.getString(index);
                    }
                }
            }
        }
        if (result == null) {
            result = uri.getLastPathSegment();
        }
        return result;
    }
    private static boolean hasLocationPermission(Context context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.M) {
            return true;
        }
        return context.checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED
            || context.checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION)
                == PackageManager.PERMISSION_GRANTED
                || context.checkSelfPermission(Manifest.permission.ACCESS_WIFI_STATE)
                == PackageManager.PERMISSION_GRANTED;
    }

    public static String getWifeMacWithHint(Context context) {
        if (context == null) {
            return null;
        }
        if (!hasLocationPermission(context)) {
            Toast.makeText(context, "请授予位置权限、WIFI权限后重试", Toast.LENGTH_SHORT).show();
            return null;
        }
        // Java
        WifiManager wifiManager = (WifiManager) context.getSystemService(Context.WIFI_SERVICE);
        if (wifiManager == null || !wifiManager.isWifiEnabled()) {
            Toast.makeText(context, "请开启Wi-Fi后重试", Toast.LENGTH_SHORT).show();
            return null;
        }
        WifiInfo wifiInfo = wifiManager.getConnectionInfo();
        if (wifiInfo == null || wifiInfo.getNetworkId() == -1) {
            Toast.makeText(context, "请连接Wi-Fi后重试", Toast.LENGTH_SHORT).show();
            return null;
        }
        String ssid = wifiInfo.getSSID().replace("\"", "");
        String bssid = wifiInfo.getBSSID();
        System.out.println("============11=33==ssid===="+ssid);
        System.out.println("============11=33==bssid===="+bssid);
        if (TextUtils.isEmpty(bssid)) {
            Toast.makeText(context, "未获取到Wi-Fi路由器地址", Toast.LENGTH_SHORT).show();
            return null;
        }
        return bssid;
    }
    public static String decodeUnicode(String str) {
        StringBuilder sb = new StringBuilder();
        int i = -1;
        int len = str.length();
        while (++i < len) {
            if (str.charAt(i) == '\\' && i + 5 < len && str.charAt(i + 1) == 'u') {
                String hex = str.substring(i + 2, i + 6);
                try {
                    int code = Integer.parseInt(hex, 16);
                    sb.append((char) code);
                    i += 5;
                } catch (NumberFormatException e) {
                    sb.append(str.charAt(i));
                }
            } else {
                sb.append(str.charAt(i));
            }
        }
        return sb.toString();
    }

    //判断时间戳距离现在是否超过24小时*30（兼容10位秒级和13位毫秒级时间戳）
    public static boolean isMoreThan24HoursAgo(long timestamp) {
        // 获取当前时间的时间戳（毫秒）
        long currentTimeMillis = System.currentTimeMillis();

        // 兼容：如果传入的是秒级时间戳（10位），先转毫秒
        long timestampMs = timestamp;
        if (timestampMs < 10000000000L) { // 小于 10^10 视为秒级
            timestampMs = timestampMs * 1000L;
        }

        // 计算时间差
        long timeDifference = currentTimeMillis - timestampMs;

        // 判断是否超过或等于24小时*30
        return timeDifference >= 86400000L * 30; // 24小时*30转换为毫秒
    }

    //时间戳转时间
    public static String getTime(long timestamp){
        //10位数的时间戳
        long timestampInMillis = timestamp * 1000; // 转换为毫秒
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
        Date date = new Date(timestampInMillis);
        String formattedDate = sdf.format(date);
        return formattedDate;
    }
    public static String getTimeBySeconds(int totalSeconds){
        int hours = totalSeconds / 3600;
        int minutes = (totalSeconds % 3600) / 60;
        int seconds = totalSeconds % 60;
        return String.format("%02d:%02d:%02d", hours, minutes, seconds);
    }
}
