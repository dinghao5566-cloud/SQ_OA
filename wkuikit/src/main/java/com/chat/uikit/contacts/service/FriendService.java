package com.chat.uikit.contacts.service;

import com.alibaba.fastjson.JSONObject;
import com.chat.base.entity.dh.OrgnizationAll;
import com.chat.base.entity.dh.OrgnizationInfo;
import com.chat.base.net.entity.CommonResponse;
import com.chat.uikit.enity.UserInfo;

import java.util.List;

import io.reactivex.rxjava3.core.Observable;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;
import retrofit2.http.Query;

/**
 * 2020-07-20 23:06
 */
public interface FriendService {
    @POST("api/index/get_orgnization_info")
    Observable<List<OrgnizationInfo>> getOrgnizationInfoList(@Body JSONObject jsonObject);

    @POST("api/index/get_orgnization_all")
    Observable<OrgnizationAll> getOrgnizationAll();
    @POST("friend/apply")
    Observable<CommonResponse> applyAddFriend(@Body JSONObject jsonObject);

    @POST("friend/sure")
    Observable<CommonResponse> agreeFriendApply(@Body JSONObject jsonObject);

    @GET("friend/sync")
    Observable<List<UserInfo>> syncFriends(@Query("version") long version, @Query("limit") int limit, @Query("api_version") int api_version);

    @PUT("users/{uid}/setting")
    Observable<CommonResponse> updateUserSetting(@Path("uid") String uid, @Body JSONObject jsonObject);

}
