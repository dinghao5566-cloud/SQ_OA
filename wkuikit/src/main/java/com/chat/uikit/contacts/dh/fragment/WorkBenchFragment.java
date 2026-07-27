package com.chat.uikit.contacts.dh.fragment;


import static android.view.View.GONE;
import static android.view.View.INVISIBLE;
import static android.view.View.VISIBLE;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.res.AssetFileDescriptor;
import android.database.Cursor;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.DocumentsContract;
import android.provider.MediaStore;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.webkit.CookieManager;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.AppCompatImageView;
import androidx.core.content.FileProvider;

import com.chat.base.utils.WKPermissions;

import com.chat.base.base.WKBaseFragment;
import com.chat.base.config.WKApiConfig;
import com.chat.base.config.WKBinder;
import com.chat.base.config.WKSharedPreferencesUtil;
import com.chat.base.endpoint.EndpointManager;
import com.chat.base.endpoint.EndpointSID;
import com.chat.base.endpoint.entity.ChatChooseContacts;
import com.chat.base.endpoint.entity.ChooseChatMenu;
import com.chat.base.entity.PopupMenuItem;
import com.chat.base.ui.components.BottomSheet;
import com.chat.base.utils.WKDialogUtils;
import com.chat.base.utils.WKToastUtils;
import com.chat.uikit.R;
import com.chat.uikit.WKUIKitApplication;
import com.chat.uikit.databinding.FragmentWorkBenchBinding;
import com.chat.uikit.filepicker.WKPickerContract;
import com.chat.uikit.filepicker.WKUniversalPickerActivity;
import com.chat.uikit.user.service.UserModel;
import com.chat.uikit.utils.DhUtils;
import com.xinbida.wukongim.WKIM;
import com.xinbida.wukongim.entity.WKChannel;
import com.xinbida.wukongim.entity.WKSendOptions;
import com.xinbida.wukongim.msgmodel.WKTextContent;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

@SuppressLint("JavascriptInterface")
public class WorkBenchFragment extends WKBaseFragment<FragmentWorkBenchBinding> {
    private static final int FILE_CHOOSER_RESULT_CODE = 101;
    private static final int IMAGE_PICKER_RESULT_CODE = 102;
    private static final int VIDEO_PICKER_RESULT_CODE = 103;

    private ValueCallback<Uri[]> mUploadCallbackAboveL;
    private Uri mCameraPhotoUri;

    private String cookie = "";
    private String cookie_time = "";
    private String url = WKApiConfig.system_url+"qiye/index/index";
    TextView titleTv;

    @Override
    protected void initView() {
        initWebViewSetting();
        cookie = WKSharedPreferencesUtil.getInstance().getSP("cookie");
        cookie_time = WKSharedPreferencesUtil.getInstance().getSP("cookie_time");
        System.out.println("=======================cookie_time==0=="+cookie_time);
        if (!TextUtils.isEmpty(cookie) && !TextUtils.isEmpty(cookie_time)){
            if (DhUtils.isMoreThan24HoursAgo(Long.valueOf(cookie_time))){
                // cookie 超过 30 天：仅提示用户 OA 已过期（不再退出 IM，避免点工作台/通讯录/我的导致闪退到登录页）
                System.out.println("====================quit===== cookie expired, skip exit-login");
                WKToastUtils.getInstance().showToast(getString(R.string.workbench_oa_unavailable));
            }else{
                // 启用跨域资源共享（CORS）的withCredentials标志需要在服务器端配置，并从客户端通过XMLHttpRequest或Fetch API发起请求时设置。
// 例如，在JavaScript中：
                CookieManager cookieManager = CookieManager.getInstance();
                cookieManager.setAcceptCookie(true); // 接受Cookie
// 设置特定的Cookie（如果需要）
                cookieManager.setCookie(url, cookie);
                String jsCode = "var xhr = new XMLHttpRequest();" +
                        "xhr.withCredentials = true;" + // 开启withCredentials
                        "xhr.open('GET', "+url+
                        ", true);" +
                        "xhr.send();";
                wkVBinding.webView.evaluateJavascript(jsCode, null);
//        synCookie(url);
                wkVBinding.webView.loadUrl(url);
            }
        }else{
            // cookie 缺失：仅提示用户并跳过 OA 加载，避免影响 IM 等其他业务（点击工作台不应强制退出登录）
            System.out.println("====================quit===== cookie missing, skip exit-login");
            WKToastUtils.getInstance().showToast(getString(R.string.workbench_oa_unavailable));
        }
    }
    @SuppressLint("SetJavaScriptEnabled")
    private void initWebViewSetting() {
        WebSettings webSettings = wkVBinding.webView.getSettings();
        webSettings.setJavaScriptEnabled(true); // 设置支持javascript脚本
        webSettings.setUseWideViewPort(true);
        webSettings.setPluginState(WebSettings.PluginState.ON);
        webSettings.setLoadWithOverviewMode(true);
//        webSettings.setDefaultTextEncodingName("UTF-8");
//        webSettings.setCacheMode(WebSettings.LOAD_NO_CACHE);
//        webSettings.setAppCacheEnabled(true);
        webSettings.setSupportMultipleWindows(true);
        webSettings.setJavaScriptCanOpenWindowsAutomatically(true);
        webSettings.setSavePassword(false);
        webSettings.setSaveFormData(false); // 禁止保存表单
        webSettings.setDomStorageEnabled(true);
//        webSettings.setAppCacheMaxSize(1024 * 1024 * 8);

        webSettings.setAllowUniversalAccessFromFileURLs(false);
        webSettings.setAllowFileAccessFromFileURLs(false);
        webSettings.setAllowFileAccess(true);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            webSettings.setMixedContentMode(0);
        }
        if (WKBinder.isDebug && Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
            WebView.setWebContentsDebuggingEnabled(true);
        }
        //支持屏幕缩放
        webSettings.setSupportZoom(true);
        webSettings.setBuiltInZoomControls(true);

        webSettings.setJavaScriptEnabled(true); // 启用JavaScript
        webSettings.setDomStorageEnabled(true); // 启用DOM存储

// 设置允许文件访问（如果你的网页需要访问文件系统）
        webSettings.setAllowFileAccess(true);
        webSettings.setAllowFileAccessFromFileURLs(true);
        webSettings.setAllowContentAccess(true);
        webSettings.setAllowUniversalAccessFromFileURLs(true);

        wkVBinding.webView.setLayerType(View.LAYER_TYPE_HARDWARE, null);
        // wkVBinding.webView.setBackgroundColor(ContextCompat.getColor(this, R.color.homeColor));
    }

    @Override
    protected void initListener() {
        wkVBinding.backNew.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                wkVBinding.webView.goBack();
            }
        });
        wkVBinding.webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onReceivedTitle(WebView webView, String s) {
                super.onReceivedTitle(webView, s);
                if (!TextUtils.isEmpty(s) && !"about:blank".equals(s)) {
                    titleTv.setText(s);
                }
                if (wkVBinding.webView.canGoBack()){
                    wkVBinding.backNew.setVisibility(VISIBLE);
                }else {
                    wkVBinding.backNew.setVisibility(INVISIBLE);
                }
            }
            @Override
            public void onProgressChanged(WebView webView, int i) {
                super.onProgressChanged(webView, i);
                if (i > 99) {
                    wkVBinding.progress.setVisibility(View.GONE);
                } else {
                    wkVBinding.progress.setVisibility(View.VISIBLE);
                    wkVBinding.progress.setProgress(i);
                }
            }
            @Override
            public boolean onShowFileChooser(WebView webView, ValueCallback<Uri[]> filePathCallback, FileChooserParams fileChooserParams) {
                if (mUploadCallbackAboveL != null) {
                    mUploadCallbackAboveL.onReceiveValue(null);
                }
                mUploadCallbackAboveL = filePathCallback;

                Intent cameraIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
                boolean canUseCamera = cameraIntent.resolveActivity(requireContext().getPackageManager()) != null;
                if (canUseCamera) {
                    try {
                        File photoFile = createImageFile();
                        mCameraPhotoUri = FileProvider.getUriForFile(requireContext(), requireContext().getPackageName() + ".fileProvider", photoFile);
                        cameraIntent.putExtra(MediaStore.EXTRA_OUTPUT, mCameraPhotoUri);
                        cameraIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                        cameraIntent.addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
                    } catch (Exception e) {
                        canUseCamera = false;
                        mCameraPhotoUri = null;
                    }
                }

                BottomSheet.Builder builder = new BottomSheet.Builder(requireContext(), false);
                builder.setDimBehind(true);
                builder.setApplyBottomPadding(false);

                View sheetView = LayoutInflater.from(requireContext()).inflate(R.layout.wk_upload_chooser_sheet, null, false);
                LinearLayout actionCamera = sheetView.findViewById(R.id.actionCamera);
                LinearLayout actionVideo = sheetView.findViewById(R.id.actionVideo);
                LinearLayout actionFile = sheetView.findViewById(R.id.actionFile);
                LinearLayout actionImage = sheetView.findViewById(R.id.actionImage);

                builder.setCustomView(sheetView);
                BottomSheet bottomSheet = builder.show();

                final boolean[] hasLaunchedPicker = {false};

                actionCamera.setVisibility(canUseCamera ? View.VISIBLE : View.GONE);

                actionCamera.setOnClickListener(v -> {
                    hasLaunchedPicker[0] = true;
                    bottomSheet.dismiss();
                    String desc = String.format(getString(R.string.file_permissions_des), getString(R.string.app_name));
                    WKPermissions.getInstance().checkPermissions(new WKPermissions.IPermissionResult() {
                        @Override
                        public void onResult(boolean result) {
                            if (result) {
                                startActivityForResult(cameraIntent, FILE_CHOOSER_RESULT_CODE);
                            } else {
                                if (mUploadCallbackAboveL != null) {
                                    mUploadCallbackAboveL.onReceiveValue(null);
                                    mUploadCallbackAboveL = null;
                                }
                                mCameraPhotoUri = null;
                            }
                        }

                        @Override
                        public void clickResult(boolean isCancel) {
                            if (isCancel) {
                                if (mUploadCallbackAboveL != null) {
                                    mUploadCallbackAboveL.onReceiveValue(null);
                                    mUploadCallbackAboveL = null;
                                }
                                mCameraPhotoUri = null;
                            }
                        }
                    }, requireActivity(), desc, Manifest.permission.CAMERA);
                });

                actionVideo.setOnClickListener(v -> {
                    hasLaunchedPicker[0] = true;
                    bottomSheet.dismiss();
                    Intent fallbackIntent = new Intent(Intent.ACTION_PICK, MediaStore.Video.Media.EXTERNAL_CONTENT_URI);
                    startActivityForResult(fallbackIntent, VIDEO_PICKER_RESULT_CODE);
                });

                actionFile.setOnClickListener(v -> {
                    hasLaunchedPicker[0] = true;
                    bottomSheet.dismiss();
                    Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
                    intent.addCategory(Intent.CATEGORY_OPENABLE);
                    intent.setType("*/*");
                    intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                    intent.addFlags(Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
                    if (intent.resolveActivity(requireContext().getPackageManager()) != null) {
                        Uri initialUri = DocumentsContract.buildDocumentUri("com.android.externalstorage.documents", "primary:Download");
                        intent.putExtra(DocumentsContract.EXTRA_INITIAL_URI, initialUri);
                        startActivityForResult(intent, FILE_CHOOSER_RESULT_CODE);
                    } else {
                        Intent fallbackIntent = new Intent(Intent.ACTION_GET_CONTENT);
                        fallbackIntent.setType("*/*");
                        fallbackIntent.addCategory(Intent.CATEGORY_OPENABLE);
                        fallbackIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                        startActivityForResult(fallbackIntent, FILE_CHOOSER_RESULT_CODE);
                    }
                });

                actionImage.setOnClickListener(v -> {
                    hasLaunchedPicker[0] = true;
                    bottomSheet.dismiss();
                    Intent fallbackIntent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
                    startActivityForResult(fallbackIntent, IMAGE_PICKER_RESULT_CODE);
                });

                bottomSheet.setOnDismissListener(dialog -> {
                    if (hasLaunchedPicker[0]) {
                        return;
                    }
                    if (mUploadCallbackAboveL != null) {
                        mUploadCallbackAboveL.onReceiveValue(null);
                        mUploadCallbackAboveL = null;
                        mCameraPhotoUri = null;
                    }
                });

                return true;
            }

        });
    }

    @Override
    protected void rightLayoutClick() {
        super.rightLayoutClick();
        List<PopupMenuItem> list = new ArrayList<>();
        list.add(new PopupMenuItem(getString(R.string.copy_url), R.mipmap.search_links, () -> {
            ClipboardManager cm = (ClipboardManager) getContext().getSystemService(Context.CLIPBOARD_SERVICE);
            ClipData mClipData = ClipData.newPlainText("Label", wkVBinding.webView.getUrl());
            assert cm != null;
            cm.setPrimaryClip(mClipData);
            WKToastUtils.getInstance().showToastNormal(getString(R.string.copyed));
        }));
        list.add(new PopupMenuItem(getString(R.string.forward), R.mipmap.msg_forward, () -> {
            WKTextContent textContent = new WKTextContent(wkVBinding.webView.getUrl());
            EndpointManager.getInstance().invoke(EndpointSID.showChooseChatView, new ChooseChatMenu(new ChatChooseContacts(new ChatChooseContacts.IChoose() {
                @Override
                public void onResult(List<WKChannel> list) {
                    for (WKChannel channel : list) {
                        WKSendOptions options = new WKSendOptions();
                        options.setting.receipt = channel.receipt;
                        WKIM.getInstance().getMsgManager().sendWithOptions(textContent, channel,options);
                    }
                }
            }), textContent));
        }));

        list.add(new PopupMenuItem(getString(R.string.refresh), R.mipmap.tool_rotate, () -> {
            wkVBinding.webView.reload();
        }));
        list.add(new PopupMenuItem(getString(R.string.open_system_browser), R.mipmap.msg_openin, () -> {
            Uri uri = Uri.parse(wkVBinding.webView.getUrl());
            Intent intent = new Intent(Intent.ACTION_VIEW, uri);
            startActivity(intent);
        }));
        ImageView rightIV = getActivity().findViewById(R.id.titleRightIv);
        WKDialogUtils.getInstance().showScreenPopup(rightIV, list);
        AppCompatImageView back = getActivity().findViewById(R.id.backIv);
        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                System.out.println("=======kVBinding.webView.goBack()===");
                wkVBinding.webView.goBack();
            }
        });
    }

    @Override
    protected void setTitle(TextView titleTv) {
        this.titleTv = titleTv;
    }

    @Override
    public void onPause() {
        wkVBinding.webView.onPause();
        System.out.println("===========wkVBinding.webView.onPause()======");
        super.onPause();
    }
    private long lastClickTime = 0;
    @Override
    public void onResume() {
        long time = System.currentTimeMillis();
        if ( time - lastClickTime < 5000) {
            System.out.println("===========wkVBinding.webView.onResume()======");
            lastClickTime = time;
            try {
                wkVBinding.webView.reload();
            }catch (Exception e){
                lastClickTime = 0;
            }
        }
        wkVBinding.webView.onResume();
        super.onResume();
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == IMAGE_PICKER_RESULT_CODE) {
            if (mUploadCallbackAboveL == null) {
                return;
            }
            if (resultCode != Activity.RESULT_OK || data == null) {
                mUploadCallbackAboveL.onReceiveValue(null);
                mUploadCallbackAboveL = null;
                return;
            }
            Uri uri = data.getData();
            String[] projection = { MediaStore.Images.Media.DISPLAY_NAME }; // 仅获取显示名称
            Cursor cursor = getActivity().getContentResolver().query(uri, projection, null, null, null);
            if (cursor != null) {
                if (cursor.moveToFirst()) {
                    int columnIndex = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DISPLAY_NAME);
                    String imageName = cursor.getString(columnIndex); // 获取图片名
                    cursor.close();
                    // 使用imageName变量
                    System.out.println("=============uri.toString()============"+imageName);
                    if (imageName.toUpperCase().contains(".WEBP")||imageName.toUpperCase().contains(".BMP")||imageName.toUpperCase().contains(".TIFF")||imageName.toUpperCase().contains(".TIF")||imageName.toUpperCase().contains(".GIF")||imageName.toUpperCase().contains(".ICO")){
                        try {
                            uri = DhUtils.convertWebpToJpg(getActivity(),uri);
                        } catch (IOException e) {
                            Toast.makeText(getContext(), "系统不支持此图片格式，请重新选择", Toast.LENGTH_LONG).show();
                            System.out.println("=============uri.toString()============1111=="+imageName);
                            throw new RuntimeException(e);
                        }
                    }
                }
            }
            if (uri != null) {
                mUploadCallbackAboveL.onReceiveValue(new Uri[]{uri});
            } else {
                mUploadCallbackAboveL.onReceiveValue(null);
            }
            mUploadCallbackAboveL = null;
            return;
        }
        if (requestCode == VIDEO_PICKER_RESULT_CODE) {
            if (mUploadCallbackAboveL == null) {
                return;
            }
            if (resultCode != Activity.RESULT_OK || data == null) {
                mUploadCallbackAboveL.onReceiveValue(null);
                mUploadCallbackAboveL = null;
                return;
            }
            Uri uri = data.getData();
            if (uri != null) {
                try {
                    AssetFileDescriptor afd = getActivity().getContentResolver().openAssetFileDescriptor(uri, "r");
                    if (afd != null) {
                        long bytes = afd.getLength();
                        double mb = bytes / (1024.0 * 1024.0);
                        Log.d("VideoSize", "Size: " + mb + " MB");
                        afd.close();
                        if (mb < 50) {
                            mUploadCallbackAboveL.onReceiveValue(new Uri[]{uri});
                        } else {
                            mUploadCallbackAboveL.onReceiveValue(null);
                            Toast.makeText(getContext(), "视频文件太大,请重新选择", Toast.LENGTH_LONG).show();
                        }
                    }
                } catch (IOException e) {
                    mUploadCallbackAboveL.onReceiveValue(null);
                    Toast.makeText(getContext(), "出错了", Toast.LENGTH_LONG).show();
                    e.printStackTrace();
                }
            } else {
                mUploadCallbackAboveL.onReceiveValue(null);
            }
            mUploadCallbackAboveL = null;
            return;
        }
        if (requestCode != FILE_CHOOSER_RESULT_CODE) {
            return;
        }
        if (mUploadCallbackAboveL == null) {
            return;
        }

        Uri[] results = null;
        if (resultCode == Activity.RESULT_OK) {
            if (data != null && data.hasExtra(WKPickerContract.EXTRA_RESULT_URIS)) {
                ArrayList<Uri> picked = data.getParcelableArrayListExtra(WKPickerContract.EXTRA_RESULT_URIS);
                if (picked != null && !picked.isEmpty()) {
                    results = picked.toArray(new Uri[0]);
                }
            } else if (data == null) {
                if (mCameraPhotoUri != null) {
                    results = new Uri[]{mCameraPhotoUri};
                }
            } else {
                ClipData clipData = data.getClipData();
                String dataString = data.getDataString();
                if (clipData != null) {
                    results = new Uri[clipData.getItemCount()];
                    for (int i = 0; i < clipData.getItemCount(); i++) {
                        results[i] = clipData.getItemAt(i).getUri();
                    }
                } else if (dataString != null) {
                    results = new Uri[]{Uri.parse(dataString)};
                } else if (data.getData() != null) {
                    results = new Uri[]{data.getData()};
                }
            }
        }

        mUploadCallbackAboveL.onReceiveValue(results);
        mUploadCallbackAboveL = null;
        mCameraPhotoUri = null;
    }

    private File createImageFile() throws IOException {
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
        String imageFileName = "IMG_" + timeStamp + "_";
        File storageDir = requireContext().getExternalFilesDir(Environment.DIRECTORY_PICTURES);
        return File.createTempFile(imageFileName, ".jpg", storageDir);
    }

    @Override
    protected FragmentWorkBenchBinding getViewBinding() {
        return FragmentWorkBenchBinding.inflate(getLayoutInflater());
    }

}