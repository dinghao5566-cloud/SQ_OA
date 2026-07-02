package com.chat.base.net;

import android.text.TextUtils;
import android.util.Log;

import com.chat.base.WKBaseApplication;
import com.chat.base.config.WKApiConfig;
import com.chat.base.config.WKSharedPreferencesUtil;
import com.chat.base.utils.WKNetUtil;
import com.google.gson.Gson;

import java.io.File;
import java.security.cert.X509Certificate;
import java.util.concurrent.TimeUnit;

import javax.net.ssl.X509TrustManager;

import okhttp3.Cache;
import okhttp3.CacheControl;
import okhttp3.ConnectionPool;
import okhttp3.Interceptor;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

/**
 * 2020-07-17 14:55
 */
public class OkHttpUtils {
    private OkHttpUtils() {
    }

    private static class OkHttpUtilsBinder {
        final static OkHttpUtils okHttp = new OkHttpUtils();
    }

    public static OkHttpUtils getInstance() {
        return OkHttpUtilsBinder.okHttp;
    }

    private OkHttpClient sOkHttpClient;
    //缓存天数
    private static final long CACHE_STALE_SEC = 60 * 60 * 24 * 2;
    private boolean isChange=false;
    public OkHttpClient getOkHttpClient() {
        if (sOkHttpClient == null || isChange) {
            synchronized (OkHttpUtils.class) {
                Cache cache = new Cache(new File(WKBaseApplication.getInstance().getContext().getCacheDir(), "HttpCache"),
                        1024 * 1024 * 100);
                if (sOkHttpClient == null || isChange) {
                    isChange = false;
                    System.out.println("============myUlr=sOkHttpClient=111="+ WKApiConfig.baseUrl);
                    sOkHttpClient = new OkHttpClient.Builder().cache(cache)
                            .connectTimeout(60 * 10, TimeUnit.SECONDS)
                            .readTimeout(60 * 10, TimeUnit.SECONDS)
                            .writeTimeout(60 * 10, TimeUnit.SECONDS).connectionPool(new ConnectionPool(5, 5, TimeUnit.SECONDS))
                            .sslSocketFactory(SSLSocketClient.getSSLSocketFactory(), new X509TrustManager() {
                                @Override
                                public void checkClientTrusted(X509Certificate[] chain, String authType) {

                                }

                                @Override
                                public void checkServerTrusted(X509Certificate[] chain, String authType) {

                                }

                                @Override
                                public X509Certificate[] getAcceptedIssuers() {
                                    return new X509Certificate[0];
                                }
                            })
                            .hostnameVerifier(SSLSocketClient.getHostnameVerifier())
                            .addInterceptor(mRewriteCacheControlInterceptor)
                            .addInterceptor(new CommonRequestParamInterceptor())
                            .addNetworkInterceptor(mRewriteCacheControlInterceptor)
                            .addInterceptor(new LogInterceptor()).build();
                }
            }
        }
        return sOkHttpClient;
    }
    public OkHttpClient getOkHttpClientByLogin() {
//        if (sOkHttpClient == null) {
        isChange = true;
        synchronized (OkHttpUtils.class) {
            Cache cache = new Cache(new File(WKBaseApplication.getInstance().getContext().getCacheDir(), "HttpCache"),
                    1024 * 1024 * 100);
//            if (sOkHttpClient == null) {
            System.out.println("============myUlr=sOkHttpClient=222="+ WKApiConfig.baseUrl);
                sOkHttpClient = new OkHttpClient.Builder().cache(cache)
                        .connectTimeout(60 * 10, TimeUnit.SECONDS)
                        .readTimeout(60 * 10, TimeUnit.SECONDS)
                        .writeTimeout(60 * 10, TimeUnit.SECONDS).connectionPool(new ConnectionPool(5, 5, TimeUnit.SECONDS))
                        .sslSocketFactory(SSLSocketClient.getSSLSocketFactory(), new X509TrustManager() {
                            @Override
                            public void checkClientTrusted(X509Certificate[] chain, String authType) {

                            }

                            @Override
                            public void checkServerTrusted(X509Certificate[] chain, String authType) {

                            }

                            @Override
                            public X509Certificate[] getAcceptedIssuers() {
                                return new X509Certificate[0];
                            }
                        })
                        .hostnameVerifier(SSLSocketClient.getHostnameVerifier())
                        .addInterceptor(mRewriteCacheControlInterceptorLogin)
                        .addInterceptor(new CommonRequestLoginParamInterceptor())
                        .addNetworkInterceptor(mRewriteCacheControlInterceptorLogin)
                        .addInterceptor(new LogInterceptor()).build();
//            }
        }
//        }
        return sOkHttpClient;
    }
    private final Interceptor mRewriteCacheControlInterceptor = chain -> {
        Request request = chain.request();
        if (!WKNetUtil.isNetworkAvailable(WKBaseApplication.getInstance().getContext())) {
            request = request.newBuilder()
                    .cacheControl(CacheControl.FORCE_CACHE)
                    .build();
            Log.e("无网络连接：", "------->");
        }
        Response originalResponse = chain.proceed(request);
        String cookie = originalResponse.header("set-cookie");
        System.out.println("===============cookie==================55=="+cookie);
        if (!TextUtils.isEmpty(cookie)){
            WKSharedPreferencesUtil.getInstance().putSP("cookie",cookie);
            WKSharedPreferencesUtil.getInstance().putSP("cookie_time",String.valueOf(System.currentTimeMillis()));
        }
        if (WKNetUtil.isNetworkAvailable(WKBaseApplication.getInstance().getContext())) {
            //有网的时候读接口上的@Headers里的配置，你可以在这里进行统一的设置
            String cacheControl = request.cacheControl().toString();
            return originalResponse.newBuilder()
                    .header("Cache-Control", cacheControl)
                    .removeHeader("Pragma")
                    .build();
        } else {
            return originalResponse.newBuilder()
                    .header("Cache-Control", "public, only-if-cached, max-stale=" + CACHE_STALE_SEC)
                    .removeHeader("Pragma")
                    .build();
        }
    };
    private final Interceptor mRewriteCacheControlInterceptorLogin = chain -> {
        Request request = chain.request();
        if (!WKNetUtil.isNetworkAvailable(WKBaseApplication.getInstance().getContext())) {
            request = request.newBuilder()
                    .cacheControl(CacheControl.FORCE_CACHE)
                    .build();
            Log.e("无网络连接：", "------->");
        }
        Response originalResponse = chain.proceed(request);
        Gson gson = new Gson();
        String cookie = WKSharedPreferencesUtil.getInstance().getSP("cookie");
//        if (TextUtils.isEmpty(cookie)){
            cookie = originalResponse.header("set-cookie");
//        }
        System.out.println("===============cookie==================11=="+cookie);
        if (!TextUtils.isEmpty(cookie)){
            WKSharedPreferencesUtil.getInstance().putSP("cookie",cookie);
            WKSharedPreferencesUtil.getInstance().putSP("cookie_time",String.valueOf(System.currentTimeMillis()));
        }
        System.out.println("===================gson.toJson(set-cookie)======="+gson.toJson(originalResponse.header("set-cookie")));
        if (WKNetUtil.isNetworkAvailable(WKBaseApplication.getInstance().getContext())) {
            //有网的时候读接口上的@Headers里的配置，你可以在这里进行统一的设置
            String cacheControl = request.cacheControl().toString();
            return originalResponse.newBuilder()
                    .header("Cache-Control", cacheControl)
                    .removeHeader("Pragma")
                    .build();
        } else {
            return originalResponse.newBuilder()
                    .header("Cache-Control", "public, only-if-cached, max-stale=" + CACHE_STALE_SEC)
                    .removeHeader("Pragma")
                    .build();
        }
    };

}
