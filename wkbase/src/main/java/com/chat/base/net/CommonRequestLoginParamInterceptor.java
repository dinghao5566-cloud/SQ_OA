package com.chat.base.net;

import android.os.Build;
import android.text.TextUtils;

import com.chat.base.WKBaseApplication;
import com.chat.base.config.WKApiConfig;
import com.chat.base.config.WKConfig;
import com.chat.base.config.WKSharedPreferencesUtil;

import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import okhttp3.Interceptor;
import okhttp3.Request;
import okhttp3.Response;

public class CommonRequestLoginParamInterceptor  implements Interceptor {

    @NotNull
    @Override
    public Response intercept(Chain chain) throws IOException {
        Request request = chain.request();
        Request.Builder builder = request.newBuilder();
        Map<String, String> commonParams = getCommonParamsByLogin();
        for (Map.Entry<String, String> entry : commonParams.entrySet()) {
            if (!TextUtils.isEmpty(entry.getValue())) {
                builder.addHeader(entry.getKey(), entry.getValue());
            }
        }
        request = builder.build();
        return chain.proceed(request);
    }

    private Map<String, String> getCommonParamsByLogin() {
        Map<String, String> mCommonParams = new HashMap<>();
        mCommonParams.put("token", WKConfig.getInstance().getToken());
        mCommonParams.put("model", Build.MODEL);
        mCommonParams.put("os", "Android");
        mCommonParams.put("appid", WKBaseApplication.getInstance().appID);
        mCommonParams.put("version", WKBaseApplication.getInstance().versionName);
        mCommonParams.put("package", WKBaseApplication.getInstance().packageName);
        mCommonParams.put("Origin", "http://localhost:3000");
        mCommonParams.put("Access-Control-Allow-Credentials", "true");
        mCommonParams.put("accept", "application/json, text/plain, */*");
        mCommonParams.put("content-type", "application/json");
        String cookie = WKSharedPreferencesUtil.getInstance().getSP("cookie");
        System.out.println("===============cookie==================22=="+cookie);
        if (TextUtils.isEmpty(cookie)){
            mCommonParams.put("Cookie",cookie);
        }
        mCommonParams.put("Referer","http://localhost:3000/");
        mCommonParams.put("Access-Control-Allow-Origin", WKApiConfig.system_url_two);
        return mCommonParams;
    }
}
