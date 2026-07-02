package com.chat.base.net;

import com.chat.base.config.WKApiConfig;

import retrofit2.Retrofit;
import retrofit2.adapter.rxjava3.RxJava3CallAdapterFactory;

/**
 * 2020-07-17 14:52
 * Retrofit管理
 */
public class RetrofitUtils {
    private RetrofitUtils() {
    }

    private static class RetrofitUtilsBinder {
        final static RetrofitUtils retrofit = new RetrofitUtils();
    }

    public static RetrofitUtils getInstance() {
        return RetrofitUtilsBinder.retrofit;
    }

    private Retrofit retrofit;
    private boolean isChange=false;

    public Retrofit getRetrofit() {
        System.out.println("============myUlr=111="+WKApiConfig.baseUrl);
        if (retrofit == null || isChange) {
            isChange = false;
            System.out.println("============myUlr=222="+WKApiConfig.baseUrl);
            synchronized (RetrofitUtils.class) {
                retrofit = new Retrofit.Builder()
                        .baseUrl(WKApiConfig.baseUrl)
                        .client(OkHttpUtils.getInstance().getOkHttpClient())
                        .addConverterFactory(FastJsonConverterFactory.Companion.create())
                        .addCallAdapterFactory(RxJava3CallAdapterFactory.create()).build();
            }
            // GsonConverterFactory.create(new GsonBuilder().setLenient().create())
        }
        System.out.println("===========================on=getRetrofit=retrofit.baseUrl()=="+retrofit.baseUrl());
        return retrofit;
    }
    public Retrofit getRetrofitNew() {
//        if (retrofit == null || isChange) {
            isChange = true;
        System.out.println("===========================on=new=retrofit.baseUrl()=WKApiConfig.system_url=8888888="+WKApiConfig.system_url);
            synchronized (RetrofitUtils.class) {
                retrofit = new Retrofit.Builder()
                        .baseUrl(WKApiConfig.system_url)
                        .client(OkHttpUtils.getInstance().getOkHttpClient())
                        .addConverterFactory(FastJsonConverterFactory.Companion.create())
                        .addCallAdapterFactory(RxJava3CallAdapterFactory.create()).build();
            }
            // GsonConverterFactory.create(new GsonBuilder().setLenient().create())
//        }
        System.out.println("===========================on=new=retrofit.baseUrl()=="+retrofit.baseUrl());
        return retrofit;
    }
    public Retrofit getRetrofitByLogin() {
        System.out.println("============myUlr=333="+WKApiConfig.baseUrl_login);
        isChange = true;
//        if (retrofit == null) {
            System.out.println("============myUlr=444="+WKApiConfig.baseUrl_login);
            synchronized (RetrofitUtils.class) {
                retrofit = new Retrofit.Builder()
                        .baseUrl(WKApiConfig.baseUrl_login)
                        .client(OkHttpUtils.getInstance().getOkHttpClientByLogin())
                        .addConverterFactory(FastJsonConverterFactory.Companion.create())
                        .addCallAdapterFactory(RxJava3CallAdapterFactory.create()).build();
            }
            // GsonConverterFactory.create(new GsonBuilder().setLenient().create())
//        }
        System.out.println("===========================on=Login=retrofit.baseUrl()=="+retrofit.baseUrl());
        return retrofit;
    }

    public void resetRetrofit() {
        retrofit = null;
    }
    public <T> T createNewService(Class<T> service) {
        return getRetrofitNew().create(service);
    }

    public <T> T createService(Class<T> service) {
        return getRetrofit().create(service);
    }

    public <T> T createLoginService(Class<T> service) {
        return getRetrofitByLogin().create(service);
    }
}
