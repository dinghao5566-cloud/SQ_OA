package com.chat.uikit.dh;

import android.content.Intent;
import android.view.View;

import com.chat.base.base.WKBaseActivity;
import com.chat.base.config.WKApiConfig;
import com.chat.base.entity.dh.Departments;
import com.chat.base.entity.dh.Employees;
import com.chat.base.utils.WKToastUtils;
import com.chat.base.views.sidebar.listener.OnQuickSideBarTouchListener;
import com.chat.uikit.contacts.dh.ChooseUserInterface;
import com.chat.uikit.databinding.ActivityAddressBookBinding;
import com.chat.uikit.user.dh.UserDetailNewActivity;
import com.google.gson.Gson;
import com.xinbida.wukongim.entity.WKChannelType;

import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

public class AddressBookActivity extends WKBaseActivity<ActivityAddressBookBinding> implements ChooseUserInterface {
    private AddressBookAdapter adapter ;
    private List<UserBean> itemList = new ArrayList<>();
    private List<Departments> children = new ArrayList<>();

    private String company;
    @Override
    protected void initView() {
        super.initView();
        adapter = new AddressBookAdapter(itemList,this,this::selectUserByUid);
        wkVBinding.recyclerAll.setAdapter(adapter);
        wkVBinding.back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });
    }

    @Override
    protected void initData() {
        super.initData();
        Intent intent = getIntent();
        Departments departments = (Departments)intent.getSerializableExtra("departments");
        company = intent.getStringExtra("company");
        adapter.setPartName(intent.getStringExtra("partName"));
        children.clear();
        children.addAll(departments.getChildren());
        List<Employees> employees = departments.getEmployees();
        if (children!=null && children.size()>0){
            for (int i = 0; i < children.size(); i++) {
                UserBean bean = new UserBean();
                Departments childrenBean = children.get(i);
                bean.name = childrenBean.getName();
                bean.icon = null;
                bean.is_file = true;
                itemList.add(bean);
            }
        }
        if (employees!=null && employees.size()>0){
             for (int i = 0; i < employees.size(); i++) {
                UserBean bean = new UserBean();
                Employees employeesBean = employees.get(i);
                String url = WKApiConfig.getShowAvatar(employeesBean.getUid(), WKChannelType.PERSONAL);
                bean.name = employeesBean.getEmployee_name();
                bean.icon = url;
                bean.id=employeesBean.getUid();
                bean.part=intent.getStringExtra("partName");
                bean.is_file = false;
//                 bean.sex=employeesBean.get
                itemList.add(bean);
            }
        }
        adapter.notifyDataSetChanged();
//        List<Departments> list =new ArrayList<>();
////        list.addAll(result.getDepartments());
//        if (list!=null && list.size()>0){
//            for (int i = 0; i < list.size(); i++) {
//                UserBean bean = new UserBean();
//                Departments departments = list.get(i);
//                bean.name = departments.getName();
//                bean.icon = null;
//                bean.is_file = true;
//                itemList.add(bean);
//            }
//            adapter.notifyDataSetChanged();
//        }
    }

    @Override
    protected ActivityAddressBookBinding getViewBinding() {
        return ActivityAddressBookBinding.inflate(getLayoutInflater());
    }

    @Override
    public void selectUserByUid(@NotNull String position, @NotNull String name, boolean selected) {
        if (selected){
            //文件夹，继续打开文件夹下的信息
            Departments departments = children.get(Integer.valueOf(position));
            System.out.println("====================selectUserByUid==position=="+position);
            Gson gson = new Gson();
            System.out.println("====================selectUserByUid==departments=="+gson.toJson(departments));
            List<@NotNull Departments> childrenList = departments.getChildren();
            List<@NotNull Employees> employees = departments.getEmployees();
            if ((childrenList!=null && childrenList.size()>0) || (employees!=null && employees.size()>0)){
                Intent intent = new Intent(this, AddressBookActivity.class);
                intent.putExtra("departments",departments);
                intent.putExtra("partName",name);
                intent.putExtra("company",company);
                startActivity(intent);
            }else{
                WKToastUtils.getInstance().showToast("没有人员");
            }
        }else {
            //用户，跳转到用户详情页
            Intent intent = new Intent(this, UserDetailNewActivity.class);
            UserBean bean =  itemList.get(Integer.valueOf(position));
            intent.putExtra("id",bean.id);
            intent.putExtra("name",bean.name);
            intent.putExtra("icon",bean.icon);
            intent.putExtra("part",bean.part);
            intent.putExtra("company",company);
            startActivity(intent);
        }
    }
}