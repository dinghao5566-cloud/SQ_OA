package com.chat.uikit.user.dh;

import android.app.Activity;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;

import androidx.activity.ComponentActivity;
import androidx.activity.EdgeToEdge;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.bumptech.glide.Glide;
import com.chat.base.base.WKBaseActivity;
import com.chat.base.endpoint.entity.ChatViewMenu;
import com.chat.uikit.R;
import com.chat.uikit.chat.manager.WKIMUtils;
import com.chat.uikit.databinding.ActivityUserDetailNewBinding;
import com.chat.uikit.search.SearchUserEntity;
import com.chat.uikit.search.service.SearchModel;
import com.chat.uikit.user.service.UserModel;
import com.google.gson.Gson;
import com.xinbida.wukongim.entity.WKChannelType;

public class UserDetailNewActivity extends WKBaseActivity<ActivityUserDetailNewBinding> {
    private String id=null;
    private String name=null;
    private String icon=null;
    private String part=null;
    private String company=null;
    @Override
    protected void initView() {
        super.initView();
        id=getIntent().getStringExtra("id");
        name=getIntent().getStringExtra("name");
        icon=getIntent().getStringExtra("icon");
        part=getIntent().getStringExtra("part");
        company=getIntent().getStringExtra("company");
        Glide.with(this).load(icon).into(wkVBinding.icHead);
        wkVBinding.userName.setText(name);
        wkVBinding.part.setText(part);
        wkVBinding.enterprise.setText(company);
    }
    @Override
    protected void initData() {
        super.initData();
        if (!TextUtils.isEmpty(id)){
            UserModel.getInstance().getUserInfo(id,null, (code, msg, userInfo) ->  {
                Gson gson =new Gson();
                System.out.println("=================gson========="+gson.toJson(userInfo));
                if (userInfo.sex==1){
                    Glide.with(this).load(R.mipmap.icon_man).into(wkVBinding.sex);
                }else{
                    Glide.with(this).load(R.mipmap.icon_women).into(wkVBinding.sex);
                }
            });
//            SearchModel.getInstance().searchUser(id, new SearchModel.IsearchLisenter() {
//                @Override
//                public void onResult(int code, String msg, SearchUserEntity searchUserEntity) {
//                    Gson gson =new Gson();
//                    System.out.println("=================gson=========111=="+gson.toJson(searchUserEntity.data));
//                }
//            });
        }
    }

    @Override
    protected void initListener() {
        super.initListener();
        wkVBinding.sendMessage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (!TextUtils.isEmpty(id)){
                    WKIMUtils.getInstance().startChatActivity(new ChatViewMenu((ComponentActivity) view.getContext(), id, WKChannelType.PERSONAL, 0, true, null));
                }
            }
        });
        wkVBinding.back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });
    }

    @Override
    protected ActivityUserDetailNewBinding getViewBinding() {
        return ActivityUserDetailNewBinding.inflate(getLayoutInflater());
    }
}