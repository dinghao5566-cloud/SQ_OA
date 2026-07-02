package com.chat.uikit.fragment;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.graphics.Typeface;
import android.os.Build;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.app.ActivityOptionsCompat;
import androidx.core.content.ContextCompat;
import androidx.core.util.Pair;
import androidx.recyclerview.widget.RecyclerView;

import com.chat.base.base.WKBaseFragment;
import com.chat.base.config.WKApiConfig;
import com.chat.base.config.WKConfig;
import com.chat.base.config.WKConstants;
import com.chat.base.config.WKSharedPreferencesUtil;
import com.chat.base.config.WKSystemAccount;
import com.chat.base.endpoint.EndpointCategory;
import com.chat.base.endpoint.EndpointManager;
import com.chat.base.endpoint.entity.ChatViewMenu;
import com.chat.base.endpoint.entity.ContactsMenu;
import com.chat.base.entity.PopupMenuItem;
import com.chat.base.entity.dh.Departments;
import com.chat.base.entity.dh.Employees;
import com.chat.base.entity.dh.OrgnizationAll;
import com.chat.base.net.IRequestResultListener;
import com.chat.base.ui.Theme;
import com.chat.base.utils.AndroidUtilities;
import com.chat.base.utils.HanziToPinyin;
import com.chat.base.utils.LayoutHelper;
import com.chat.base.utils.WKDialogUtils;
import com.chat.base.utils.WKReader;
import com.chat.base.utils.WKToastUtils;
import com.chat.base.utils.singleclick.SingleClickUtil;
import com.chat.base.views.sidebar.listener.OnQuickSideBarTouchListener;
import com.chat.uikit.R;
import com.chat.uikit.chat.manager.WKIMUtils;
import com.chat.uikit.contacts.FriendAdapter;
import com.chat.uikit.contacts.FriendUIEntity;
import com.chat.uikit.contacts.dh.ChooseUserInterface;
import com.chat.uikit.contacts.dh.holder.ArrowExpandSelectableHeaderNewHolder;
import com.chat.uikit.contacts.dh.holder.IconTreeItemHolder;
import com.chat.uikit.contacts.dh.holder.ProfileHolder;
import com.chat.uikit.contacts.service.FriendModel;
import com.chat.uikit.databinding.FragContactsLayoutBinding;
import com.chat.uikit.dh.AddressBookActivity;
import com.chat.uikit.dh.AddressBookAdapter;
import com.chat.uikit.dh.UserBean;
import com.chat.uikit.search.remote.GlobalActivity;
import com.chat.uikit.user.UserDetailActivity;
import com.chat.uikit.user.dh.UserDetailNewActivity;
import com.chat.uikit.utils.CharacterParser;
import com.chat.uikit.utils.PyingUtils;
import com.google.gson.Gson;
import com.unnamed.b.atv.model.TreeNode;
import com.unnamed.b.atv.view.AndroidTreeView;
import com.xinbida.wukongim.WKIM;
import com.xinbida.wukongim.entity.WKChannel;
import com.xinbida.wukongim.entity.WKChannelType;

import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.ObservableOnSubscribe;
import io.reactivex.rxjava3.core.Observer;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.schedulers.Schedulers;

/**
 * 2019-11-12 14:57
 * 联系人
 */
public class ContactsFragment extends WKBaseFragment<FragContactsLayoutBinding> implements OnQuickSideBarTouchListener , ChooseUserInterface {

    private ContactsHeaderAdapter contactsHeaderAdapter;
    private FriendAdapter friendAdapter;
    private TextView allContactsCountTv;
    private AndroidTreeView tView;
    private List<Employees> userList = new ArrayList<>();
    private int type = 0;//创建单聊
    private AddressBookAdapter adapter ;
    private List<UserBean> itemList = new ArrayList<>();
    private List<Departments> list =new ArrayList<>();
    private long lastSyncTime = 0;
    private static final long SYNC_INTERVAL_MS = 3000;

    @Override
    protected boolean isShowBackLayout() {
        return false;
    }

    @Override
    protected FragContactsLayoutBinding getViewBinding() {
        return FragContactsLayoutBinding.inflate(getLayoutInflater());
    }

    @Override
    protected void initView() {
        wkVBinding.textView.setTextSize(22);
        Typeface face = Typeface.createFromAsset(getResources().getAssets(),
                "fonts/mw_bold.ttf");
        wkVBinding.textView.setTypeface(face);
        wkVBinding.quickSideBarView.setTextChooseColor(Theme.colorAccount);
        wkVBinding.quickSideBarTipsView.setBackgroundColor(Theme.colorAccount);
        wkVBinding.refreshLayout.setEnableOverScrollDrag(true);
        wkVBinding.refreshLayout.setEnableLoadMore(false);
        wkVBinding.refreshLayout.setEnableRefresh(false);
        Theme.setPressedBackground(wkVBinding.searchIv);
        Theme.setPressedBackground(wkVBinding.rightIv);

        adapter = new AddressBookAdapter(itemList,getContext(),this::selectUserByUid);
        wkVBinding.recyclerAll.setAdapter(adapter);
    }

    @SuppressLint("ClickableViewAccessibility")
    @Override
    protected void initListener() {
        Object orgViewObject = EndpointManager.getInstance().invoke("org_contacts_view", requireContext());
        friendAdapter = new FriendAdapter();
        RecyclerView headerRecyclerView = new RecyclerView(requireContext());
        friendAdapter.addHeaderView(headerRecyclerView);
        if (orgViewObject != null) {
            View orgView = (View) orgViewObject;
            friendAdapter.addHeaderView(orgView);
        }
        friendAdapter.addFooterView(getFooterView());
        initAdapter(wkVBinding.recyclerView, friendAdapter);
        headerRecyclerView.setNestedScrollingEnabled(false);
        contactsHeaderAdapter = new ContactsHeaderAdapter();
        initAdapter(headerRecyclerView, contactsHeaderAdapter);
        wkVBinding.quickSideBarView.setOnQuickSideBarTouchListener(this);
        friendAdapter.addChildClickViewIds(R.id.contentLayout);
        friendAdapter.setOnItemChildClickListener((adapter, view, position) -> SingleClickUtil.determineTriggerSingleClick(view, view1 -> {
            FriendUIEntity friendEntity = (FriendUIEntity) adapter.getItem(position);
            if (friendEntity != null) {
                Intent intent = new Intent(getActivity(), UserDetailActivity.class);
                intent.putExtra("uid", friendEntity.channel.channelID);
                startActivity(intent);
            }
        }));
        contactsHeaderAdapter.setOnItemClickListener((adapter, view, position) -> SingleClickUtil.determineTriggerSingleClick(view, view1 -> {
            ContactsMenu item = (ContactsMenu) adapter.getItem(position);
            if (item != null && item.iMenuClick != null) {
                item.iMenuClick.onClick();
            }
        }));
        wkVBinding.rightIv.setOnClickListener(view -> {
            List<PopupMenuItem> list = EndpointManager.getInstance().invokes(EndpointCategory.tabMenus, null);
            WKDialogUtils.getInstance().showScreenPopup(view, list);
        });
        //成员刷新监听
        WKIM.getInstance().getChannelManager().addOnRefreshChannelInfo("contacts_fragment_refresh_channel", (channel, isEnd) -> {
            if (channel != null) {
                Observable.create((ObservableOnSubscribe<Integer>) e -> {
                    for (int i = 0, size = friendAdapter.getData().size(); i < size; i++) {
                        if (friendAdapter.getData().get(i).channel != null
                                && friendAdapter.getData().get(i).channel.channelID.equals(channel.channelID)
                                && friendAdapter.getData().get(i).channel.channelType == channel.channelType) {
                            friendAdapter.getData().get(i).channel.channelName = channel.channelName;
                            friendAdapter.getData().get(i).channel.channelRemark = channel.channelRemark;
                            friendAdapter.getData().get(i).channel.mute = channel.mute;
                            friendAdapter.getData().get(i).channel.top = channel.top;
                            friendAdapter.getData().get(i).channel.avatar = channel.avatar;
                            friendAdapter.getData().get(i).channel.remoteExtraMap = channel.remoteExtraMap;
                            friendAdapter.getData().get(i).channel.online = channel.online;
                            friendAdapter.getData().get(i).channel.lastOffline = channel.lastOffline;
                            friendAdapter.getData().get(i).channel.deviceFlag = channel.deviceFlag;
                            e.onNext(i);
                            break;
                        }
                    }
                }).observeOn(AndroidSchedulers.mainThread()).subscribeOn(Schedulers.io()).subscribe(new Observer<>() {
                    @Override
                    public void onSubscribe(@NotNull Disposable d) {

                    }

                    @Override
                    public void onNext(@NotNull Integer index) {
                        friendAdapter.notifyItemChanged(index + friendAdapter.getHeaderLayoutCount());
                    }

                    @Override
                    public void onError(@NotNull Throwable e) {

                    }

                    @Override
                    public void onComplete() {

                    }
                });

            }
        });
        wkVBinding.searchIv.setOnClickListener(view -> {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                @SuppressWarnings("unchecked") ActivityOptionsCompat activityOptions = ActivityOptionsCompat.makeSceneTransitionAnimation(requireActivity(), new Pair<>(wkVBinding.searchIv, "searchView"));
                startActivity(new Intent(getActivity(), GlobalActivity.class), activityOptions.toBundle());
            } else {
                startActivity(new Intent(getActivity(), GlobalActivity.class));
            }
        });
        //监听刷新通讯录
        EndpointManager.getInstance().setMethod("", EndpointCategory.wkRefreshMailList, object -> {
            resetHeaderData();
            return null;
        });

        EndpointManager.getInstance().setMethod(WKConstants.refreshContacts, object -> {
            getContacts();
            return null;
        });
    }

    @Override
    protected void initData() {
        FriendModel.getInstance().getOrgnizationAll(new IRequestResultListener<OrgnizationAll>() {
            @Override
            public void onSuccess(OrgnizationAll result) {
                Gson gson = new Gson();
                System.out.println("=====================onSuccess===getDepartments="+gson.toJson(result.getDepartments()));
                System.out.println("=====================onSuccess===getEmployees="+gson.toJson(result.getEmployees()));
                list.clear();
                list.addAll(result.getDepartments());
                if (list!=null && list.size()>0){
                    for (int i = 0; i < list.size(); i++) {
                        UserBean bean = new UserBean();
                        Departments departments = list.get(i);
                        bean.name = departments.getName();
                        bean.icon = null;
                        bean.is_file = true;
                        itemList.add(bean);
                    }
                    adapter.notifyDataSetChanged();
                }

                TreeNode root = TreeNode.root();
                TreeNode s1 = new TreeNode(new IconTreeItemHolder.IconTreeItem(R.string.ic_folder,null, result.getDepartments().get(0).getName(),null)).setViewHolder(new ProfileHolder(wkVBinding.containerView.getContext()));
                s1.setSelectable(false);
                fillFolder(s1,result.getDepartments().get(0).getChildren(),result.getDepartments().get(0).getEmployees());

                if (s1.getChildren() == null || s1.getChildren().isEmpty()) {
                    return;
                }

//                s1.addChildren(folder1, folder2);
                root.addChildren(s1);

                tView = new AndroidTreeView(wkVBinding.containerView.getContext(), root);
                tView.setDefaultAnimation(true);
                tView.setSelectionModeEnabled(true);
                tView.setDefaultNodeClickListener((node, value) -> {
                    if (node == null || node.getChildren() == null || node.getChildren().isEmpty()) {
                        Toast.makeText(getContext(), "没有人员", Toast.LENGTH_SHORT).show();
                    }
                });
                wkVBinding.containerView.addView(tView.getView());
            }
            @Override
            public void onFail(int code, String msg) {
                System.out.println("=====================onFail===msg="+msg +"==code=="+code);
            }
        });

        wkVBinding.quickSideBarView.setLetters(CharacterParser.getInstance().getList());
        contactsHeaderAdapter.setList(EndpointManager.getInstance().invokes(EndpointCategory.mailList, getActivity()));
        getContacts();
    }
    private void fillFolder(TreeNode folder, List<Departments> list, List<Employees> list2) {
        if (list2!=null && list2.size()>0){
            userList.clear();
            for (int i = 0; i < list2.size(); i++) {
                String url = WKApiConfig.getShowAvatar(list2.get(i).getUid(), WKChannelType.PERSONAL);
                System.out.println("============================on==url=="+url);
                TreeNode file = new TreeNode(new IconTreeItemHolder.IconTreeItem(R.string.ic_folder,url, list2.get(i).getEmployee_name(),list2.get(i).getUid())).setViewHolder(new ArrowExpandSelectableHeaderNewHolder(getContext(),this::selectUserByUid));
                file.setSelected(list2.get(i).getSelected());
                folder.addChild(file);
            }
        }
        if (list!=null && list.size()>0){
            for (int i = 0; i < list.size(); i++) {
                TreeNode file = new TreeNode(new IconTreeItemHolder.IconTreeItem(R.string.ic_folder,null, list.get(i).getName(),null)).setViewHolder(new ArrowExpandSelectableHeaderNewHolder(getContext(),this::selectUserByUid));
                file.setSelected(list.get(i).selected);
                List<Departments> departmentsList = list.get(i).getChildren();
                List<Employees> employeesList = list.get(i).getEmployees();
                if ((employeesList!=null && employeesList.size()>0) || (departmentsList!=null && departmentsList.size()>0)){
                    fillFolder(file,departmentsList,employeesList);
                }
                folder.addChild(file);
            }
        }
    }
    @Override
    public void onResume() {
        super.onResume();
        resetHeaderData();
        long now = System.currentTimeMillis();
        if (now - lastSyncTime >= SYNC_INTERVAL_MS) {
            lastSyncTime = now;
            FriendModel.getInstance().syncFriends((code, msg) -> {
                getContacts();
            });
        }
    }

    private void getContacts() {
        List<WKChannel> allList = WKIM.getInstance().getChannelManager().getWithFollowAndStatus(WKChannelType.PERSONAL, 1, 1);
        List<FriendUIEntity> list = new ArrayList<>();
        for (int i = 0, size = allList.size(); i < size; i++) {
            list.add(new FriendUIEntity(allList.get(i)));
        }
        List<FriendUIEntity> otherList = new ArrayList<>();
        List<FriendUIEntity> letterList = new ArrayList<>();
        List<FriendUIEntity> numList = new ArrayList<>();
        for (int i = 0, size = list.size(); i < size; i++) {
            String showName = list.get(i).channel.channelRemark;
            if (TextUtils.isEmpty(showName))
                showName = list.get(i).channel.channelName;
            if (list.get(i).channel.channelID.equals(WKSystemAccount.system_file_helper)) {
                if (isAdded())
                    showName = getString(R.string.wk_file_helper);
                list.get(i).channel.channelName = showName;
            }
            if (list.get(i).channel.channelID.equals(WKSystemAccount.system_team)) {
                if (isAdded())
                    showName = getString(R.string.wk_system_notice);
                list.get(i).channel.channelName = showName;
            }
            if (!TextUtils.isEmpty(showName)) {
                if (PyingUtils.getInstance().isStartNum(showName)) {
                    list.get(i).pying = "#";
                } else
                    list.get(i).pying = HanziToPinyin.getInstance().getPY(showName);
            } else list.get(i).pying = "#";
        }
        PyingUtils.getInstance().sortListBasic(list);

        for (int i = 0, size = list.size(); i < size; i++) {
            if (PyingUtils.getInstance().isStartLetter(list.get(i).pying)) {
                //字母
                letterList.add(list.get(i));
            } else if (PyingUtils.getInstance().isStartNum(list.get(i).pying)) {
                //数字
                numList.add(list.get(i));
            } else otherList.add(list.get(i));
        }
        List<FriendUIEntity> tempList = new ArrayList<>();
        tempList.addAll(letterList);
        tempList.addAll(numList);
        tempList.addAll(otherList);
        friendAdapter.setList(tempList);
        if (isAdded())
            allContactsCountTv.setText(String.format(getString(R.string.contacts_num), tempList.size()));
    }

    private View getFooterView() {
        allContactsCountTv = new TextView(requireContext());
        allContactsCountTv.setGravity(Gravity.CENTER);
        allContactsCountTv.setTextSize(16);
        allContactsCountTv.setTextColor(ContextCompat.getColor(requireContext(), R.color.colorDark));
        LinearLayout linearLayout = new LinearLayout(requireContext());
        linearLayout.setOrientation(LinearLayout.HORIZONTAL);
        linearLayout.setLayoutParams(new FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));

        linearLayout.setBackgroundColor(ContextCompat.getColor(requireContext(), R.color.homeColor));
        linearLayout.addView(allContactsCountTv, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, Gravity.CENTER));
        LinearLayout.LayoutParams layoutParams = (LinearLayout.LayoutParams) allContactsCountTv.getLayoutParams();
        layoutParams.topMargin = AndroidUtilities.dp(15);
        layoutParams.bottomMargin = AndroidUtilities.dp(15);
        return linearLayout;
    }

    @Override
    public void onLetterChanged(String letter, int position, float y) {
        wkVBinding.quickSideBarTipsView.setText(letter, position, y);
        //有此key则获取位置并滚动到该位置
        List<FriendUIEntity> list = friendAdapter.getData();
        if (WKReader.isNotEmpty(list)) {
            for (int i = 0, size = list.size(); i < size; i++) {
                if (list.get(i).pying.startsWith(letter)) {
                    wkVBinding.recyclerView.scrollToPosition(i + friendAdapter.getHeaderLayoutCount());
                    break;
                }
            }
        }
    }

    @Override
    public void onLetterTouching(boolean touching) {
        wkVBinding.quickSideBarTipsView.setVisibility(touching ? View.VISIBLE : View.INVISIBLE);
    }

    private void resetHeaderData() {
        if (isAdded()) {
            List<ContactsMenu> list = EndpointManager.getInstance().invokes(EndpointCategory.mailList, getActivity());
            for (int i = 0, size = list.size(); i < size; i++) {
                if (!TextUtils.isEmpty(list.get(i).sid) && list.get(i).sid.equals("friend")) {
                    list.get(i).badgeNum = WKSharedPreferencesUtil.getInstance().getInt(WKConfig.getInstance().getUid() + "_new_friend_count");
                    break;
                }
            }
            contactsHeaderAdapter.setList(list);
        }
    }

    @Override
    public void selectUserByUid(@NotNull String position, @NotNull String name, boolean selected) {
        if (selected){
            //文件夹，继续打开文件夹下的信息
            Departments departments = list.get(Integer.valueOf(position));
            List<@NotNull Departments> children = departments.getChildren();
            List<@NotNull Employees> employees = departments.getEmployees();
            if ((children!=null && children.size()>0) || (employees!=null && employees.size()>0)){
                Intent intent = new Intent(getContext(), AddressBookActivity.class);
                intent.putExtra("departments",departments);
                intent.putExtra("partName",name);
                intent.putExtra("company",departments.name);
                getContext().startActivity(intent);
            }else{
                WKToastUtils.getInstance().showToast("没有人员");
            }
        }else {
            //用户，跳转到用户详情页

        }


        //使用树型图市才放开使用
//        userList.clear();
//        if (selected){
//            Employees bean = new Employees();
//            bean.setUid(position);
//            bean.setEmployee_name(name);
//            bean.setSelected(selected);
//            userList.add(bean);
//            buttonClick();
//        }
    }
    public void buttonClick(){
        List<FriendUIEntity> list = new ArrayList<>();
        if (userList!=null && userList.size()>0){
            for (int i = 0; i < userList.size(); i++) {
                FriendUIEntity bean = new FriendUIEntity(new WKChannel(userList.get(i).getUid(), WKChannelType.PERSONAL));
                bean.check=userList.get(i).getSelected();
                bean.isCanCheck=true;
                bean.channel.channelID=userList.get(i).getUid();
                bean.channel.channelName=userList.get(i).getEmployee_name();
                list.add(bean);
            }
        }
        if (type == 0 && list!=null && list.size()>0) {
            List<String> ids = new ArrayList<>();
            List<String> names = new ArrayList<>();
            StringBuilder name = new StringBuilder();
            int count = 0;
            for (int i = 0, size = list.size(); i < size; i++) {
                if (list.get(i).check) {
                    ids.add(list.get(i).channel.channelID);
                    names.add(list.get(i).channel.channelName);
                    if (count < 3) {
                        if (!TextUtils.isEmpty(name)) {
                            name.append("、");
                        }
                        name.append(list.get(i).channel.channelName);
                    }
                    count++;
                }
            }
            if (ids.size() == 1) {
                WKIMUtils.getInstance().startChatActivity(new ChatViewMenu(getActivity(), ids.get(0), WKChannelType.PERSONAL, 0, true, null));
            }
        }
    }
}
