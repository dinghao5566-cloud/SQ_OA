package com.chat.base.act;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.text.TextUtils;
import android.view.View;
import android.webkit.WebSettings;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.FileProvider;

import com.bumptech.glide.Glide;
import com.chat.base.R;
import com.chat.base.base.WKBaseActivity;
import com.chat.base.databinding.ActFilePreviewLayoutBinding;

import java.io.File;

/**
 * 文件预览页面
 * 支持图片直接预览
 * 支持 PDF/HTML/TXT/Word/Excel 等通过 WebView 预览
 * 支持 APK 安装、压缩包/音视频/代码文件等用系统应用打开
 */
@SuppressLint("SetJavaScriptEnabled")
public class FilePreviewActivity extends WKBaseActivity<ActFilePreviewLayoutBinding> {

    private static final String EXTRA_FILE_PATH = "file_path";
    private static final String EXTRA_FILE_NAME = "file_name";

    private ImageView imageView;
    private com.chat.base.jsbrigde.BridgeWebView webView;
    private ProgressBar progressBar;
    private View unsupportedLayout;
    private TextView unsupportedTv;
    private TextView unsupportedNameTv;
    private Button openWithOtherAppsBtn;

    private String currentFilePath;
    private String currentFileName;

    @Override
    protected ActFilePreviewLayoutBinding getViewBinding() {
        return ActFilePreviewLayoutBinding.inflate(getLayoutInflater());
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    protected void setTitle(@NonNull TextView titleTv) {
        super.setTitle(titleTv);
        if (!TextUtils.isEmpty(currentFileName)) {
            titleTv.setText(currentFileName);
        } else {
            titleTv.setText(R.string.file_preview);
        }
    }

    @Override
    protected void initView() {
        super.initView();
        imageView = wkVBinding.imageView;
        webView = wkVBinding.webView;
        progressBar = wkVBinding.progressBar;
        unsupportedLayout = wkVBinding.getRoot().findViewById(R.id.unsupportedLayout);
        unsupportedTv = wkVBinding.getRoot().findViewById(R.id.unsupportedTv);
        unsupportedNameTv = wkVBinding.getRoot().findViewById(R.id.unsupportedNameTv);
        openWithOtherAppsBtn = wkVBinding.getRoot().findViewById(R.id.openWithOtherAppsBtn);

        currentFilePath = getIntent().getStringExtra(EXTRA_FILE_PATH);
        currentFileName = getIntent().getStringExtra(EXTRA_FILE_NAME);

        if (TextUtils.isEmpty(currentFilePath)) {
            showUnsupported(getString(R.string.file_preview_unsupported), null);
            return;
        }

        String actualFilePath = currentFilePath;
        if (currentFilePath.startsWith("file://")) {
            actualFilePath = currentFilePath.substring(7);
        }
        File file = new File(actualFilePath);
        if (!file.exists()) {
            showUnsupported(getString(R.string.file_not_exist), currentFileName);
            return;
        }

        String lowerName = file.getName().toLowerCase();

        // 图片：直接预览
        if (isImageFile(lowerName)) {
            showImage(actualFilePath);

        // APK：安装
        } else if (lowerName.endsWith(".apk")) {
            openApkInstall(actualFilePath);

        // Office 文档 / PDF：调外部应用
        } else if (isOfficeFile(lowerName) || lowerName.endsWith(".pdf")) {
            openWithExternalApp(actualFilePath);

        // 压缩包、音视频、代码文件等：尝试用系统应用打开
        } else if (isSystemOpenable(lowerName)) {
            openWithSystemApp(actualFilePath);

        // WebView 可直接预览的文本文件
        } else if (isWebViewSupported(lowerName)) {
            showWithWebView(actualFilePath);

        // 彻底不支持
        } else {
            showUnsupported(getString(R.string.file_preview_unsupported), currentFileName);
        }
    }

    private boolean isImageFile(String lowerName) {
        return lowerName.endsWith(".jpg")
                || lowerName.endsWith(".jpeg")
                || lowerName.endsWith(".png")
                || lowerName.endsWith(".gif")
                || lowerName.endsWith(".webp")
                || lowerName.endsWith(".bmp")
                || lowerName.endsWith(".heic")
                || lowerName.endsWith(".svg");
    }

    private boolean isOfficeFile(String lowerName) {
        return lowerName.endsWith(".doc")
                || lowerName.endsWith(".docx")
                || lowerName.endsWith(".xls")
                || lowerName.endsWith(".xlsx")
                || lowerName.endsWith(".ppt")
                || lowerName.endsWith(".pptx");
    }

    private boolean isWebViewSupported(String lowerName) {
        return lowerName.endsWith(".html")
                || lowerName.endsWith(".htm")
                || lowerName.endsWith(".txt")
                || lowerName.endsWith(".xml")
                || lowerName.endsWith(".json")
                || lowerName.endsWith(".js")
                || lowerName.endsWith(".css")
                || lowerName.endsWith(".log")
                || lowerName.endsWith(".md");
    }

    /**
     * 尝试用系统应用打开的文件类型
     */
    private boolean isSystemOpenable(String lowerName) {
        return lowerName.endsWith(".pdf")
                || lowerName.endsWith(".zip")
                || lowerName.endsWith(".rar")
                || lowerName.endsWith(".7z")
                || lowerName.endsWith(".tar")
                || lowerName.endsWith(".gz")
                || lowerName.endsWith(".mp3")
                || lowerName.endsWith(".mp4")
                || lowerName.endsWith(".avi")
                || lowerName.endsWith(".mkv")
                || lowerName.endsWith(".mov")
                || lowerName.endsWith(".wmv")
                || lowerName.endsWith(".flv")
                || lowerName.endsWith(".wav")
                || lowerName.endsWith(".aac")
                || lowerName.endsWith(".ogg")
                || lowerName.endsWith(".m4a")
                || lowerName.endsWith(".wma")
                || lowerName.endsWith(".flac")
                || lowerName.endsWith(".apk")
                || lowerName.endsWith(".txt")
                || lowerName.endsWith(".xml")
                || lowerName.endsWith(".json")
                || lowerName.endsWith(".html")
                || lowerName.endsWith(".htm")
                || lowerName.endsWith(".csv")
                || lowerName.endsWith(".rtf")
                || lowerName.endsWith(".url")
                || lowerName.endsWith(".m3u")
                || lowerName.endsWith(".m3u8")
                || lowerName.endsWith(".ts")
                || lowerName.endsWith(".pem")
                || lowerName.endsWith(".cer")
                || lowerName.endsWith(".crt")
                || lowerName.endsWith(".db")
                || lowerName.endsWith(".sql")
                || lowerName.endsWith(".ePub")
                || lowerName.endsWith(".mobi")
                || lowerName.endsWith(".azw")
                || lowerName.endsWith(".ttf")
                || lowerName.endsWith(".otf")
                || lowerName.endsWith(".woff")
                || lowerName.endsWith(".woff2");
    }

    /**
     * APK 安装：弹安全设置页面引导用户授权安装未知来源
     */
    private void openApkInstall(String filePath) {
        showUnsupported(getString(R.string.apk_tip_install), currentFileName);

        if (openWithOtherAppsBtn != null) {
            openWithOtherAppsBtn.setText(R.string.install_apk);
            openWithOtherAppsBtn.setVisibility(View.VISIBLE);
            openWithOtherAppsBtn.setOnClickListener(v -> installApk(filePath));
        }
    }

    private void installApk(String filePath) {
        File apkFile = new File(filePath);
        try {
            Uri uri;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                uri = FileProvider.getUriForFile(this, getPackageName() + ".fileProvider", apkFile);
            } else {
                uri = Uri.fromFile(apkFile);
            }

            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setDataAndType(uri, "application/vnd.android.package-archive");
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

            if (intent.resolveActivity(getPackageManager()) != null) {
                startActivity(intent);
                finish();
            } else {
                Toast.makeText(this, R.string.no_app_can_open_apk, Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            // SDK 8.0+ 需要手动开启「安装未知应用」权限
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                try {
                    Intent settingIntent = new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES);
                    settingIntent.setData(Uri.parse("package:" + getPackageName()));
                    settingIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(settingIntent);
                } catch (Exception e2) {
                    Toast.makeText(this, R.string.apk_install_permission_denied, Toast.LENGTH_LONG).show();
                }
            } else {
                Toast.makeText(this, R.string.apk_open_failed, Toast.LENGTH_SHORT).show();
            }
        }
    }

    /**
     * 用第三方/系统应用打开（Office 文档等有专业 App 的文件走这里）
     */
    private void openWithExternalApp(String filePath) {
        File file = new File(filePath);
        String mime = getMimeType(file.getName());
        try {
            Uri uri = FileProvider.getUriForFile(this, getPackageName() + ".fileProvider", file);
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setDataAndType(uri, mime);
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        } catch (Exception e) {
            showUnsupported(getString(R.string.no_app_can_open_file), currentFileName);
        }
    }

    /**
     * 用系统通用方式打开（压缩包/音视频/代码文件等）
     * 特点：不限定 MIME 类型，只要系统有能处理的应用即可
     */
    private void openWithSystemApp(String filePath) {
        File file = new File(filePath);
        try {
            Uri uri = FileProvider.getUriForFile(this, getPackageName() + ".fileProvider", file);
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setDataAndType(uri, getMimeType(file.getName()));
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);

            if (intent.resolveActivity(getPackageManager()) != null) {
                startActivity(intent);
                finish();
            } else {
                // 系统没有对应 App，回退显示提示
                showUnsupported(getString(R.string.no_app_can_open_file), currentFileName);
            }
        } catch (Exception e) {
            showUnsupported(getString(R.string.no_app_can_open_file), currentFileName);
        }
    }

    private void showImage(String filePath) {
        imageView.setVisibility(View.VISIBLE);
        webView.setVisibility(View.GONE);
        progressBar.setVisibility(View.VISIBLE);
        Glide.with(this)
                .load(new File(filePath))
                .into(imageView);
        imageView.setOnClickListener(v -> finish());
        imageView.post(() -> progressBar.setVisibility(View.GONE));
    }

    private void showWithWebView(String filePath) {
        webView.setVisibility(View.VISIBLE);
        imageView.setVisibility(View.GONE);
        progressBar.setVisibility(View.VISIBLE);

        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setBuiltInZoomControls(true);
        settings.setDisplayZoomControls(false);
        settings.setUseWideViewPort(true);
        settings.setLoadWithOverviewMode(true);
        settings.setDomStorageEnabled(true);

        webView.loadUrl("file://" + filePath);
        webView.setWebViewClient(new android.webkit.WebViewClient() {
            @Override
            public void onPageStarted(android.webkit.WebView view, String url, Bitmap favicon) {
                super.onPageStarted(view, url, favicon);
                progressBar.setVisibility(View.VISIBLE);
            }

            @Override
            public void onPageFinished(android.webkit.WebView view, String url) {
                super.onPageFinished(view, url);
                progressBar.setVisibility(View.GONE);
            }

            @Override
            public void onReceivedError(android.webkit.WebView view, int errorCode, String description, String failingUrl) {
                super.onReceivedError(view, errorCode, description, failingUrl);
                progressBar.setVisibility(View.GONE);
                String url = failingUrl;
                if (url != null && url.startsWith("file://")) {
                    url = url.substring(7);
                }
                String name = url != null ? new File(url).getName() : null;
                showUnsupported(description, name);
            }
        });
    }

    private String getMimeType(String fileName) {
        String n = fileName.toLowerCase();
        if (n.endsWith(".pdf")) return "application/pdf";
        if (n.endsWith(".txt")) return "text/plain";
        if (n.endsWith(".html") || n.endsWith(".htm")) return "text/html";
        if (n.endsWith(".xml")) return "text/xml";
        if (n.endsWith(".json")) return "application/json";
        if (n.endsWith(".css")) return "text/css";
        if (n.endsWith(".js")) return "application/javascript";
        if (n.endsWith(".apk")) return "application/vnd.android.package-archive";
        if (n.endsWith(".doc")) return "application/msword";
        if (n.endsWith(".docx")) return "application/vnd.openxmlformats-officedocument.wordprocessingml.document";
        if (n.endsWith(".xls")) return "application/vnd.ms-excel";
        if (n.endsWith(".xlsx")) return "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
        if (n.endsWith(".ppt")) return "application/vnd.ms-powerpoint";
        if (n.endsWith(".pptx")) return "application/vnd.openxmlformats-officedocument.presentationml.presentation";
        if (n.endsWith(".zip")) return "application/zip";
        if (n.endsWith(".rar")) return "application/x-rar-compressed";
        if (n.endsWith(".7z")) return "application/x-7z-compressed";
        if (n.endsWith(".tar")) return "application/x-tar";
        if (n.endsWith(".gz")) return "application/gzip";
        if (n.endsWith(".mp3")) return "audio/mpeg";
        if (n.endsWith(".mp4")) return "video/mp4";
        if (n.endsWith(".avi")) return "video/x-msvideo";
        if (n.endsWith(".mkv")) return "video/x-matroska";
        if (n.endsWith(".mov")) return "video/quicktime";
        if (n.endsWith(".wmv")) return "video/x-ms-wmv";
        if (n.endsWith(".wav")) return "audio/wav";
        if (n.endsWith(".aac")) return "audio/aac";
        if (n.endsWith(".ogg")) return "audio/ogg";
        if (n.endsWith(".m4a")) return "audio/mp4";
        if (n.endsWith(".flac")) return "audio/flac";
        if (n.endsWith(".csv")) return "text/csv";
        if (n.endsWith(".rtf")) return "application/rtf";
        if (n.endsWith(".sql")) return "application/sql";
        if (n.endsWith(".pem") || n.endsWith(".cer") || n.endsWith(".crt")) return "application/x-x509-ca-cert";
        return "*/*";
    }

    private void showUnsupported(String tip, String fileName) {
        unsupportedLayout.setVisibility(View.VISIBLE);
        webView.setVisibility(View.GONE);
        imageView.setVisibility(View.GONE);
        if (tip != null) {
            unsupportedTv.setText(tip);
        }
        if (!TextUtils.isEmpty(fileName)) {
            unsupportedNameTv.setVisibility(View.VISIBLE);
            unsupportedNameTv.setText(fileName);
        } else {
            unsupportedNameTv.setVisibility(View.GONE);
        }
        // 非 APK 场景下也显示「用其他应用打开」按钮兜底
        if (openWithOtherAppsBtn != null) {
            openWithOtherAppsBtn.setText(R.string.open_with_other_apps);
            openWithOtherAppsBtn.setVisibility(View.VISIBLE);
            openWithOtherAppsBtn.setOnClickListener(v -> {
                if (!TextUtils.isEmpty(currentFilePath)) {
                    String path = currentFilePath;
                    if (path.startsWith("file://")) path = path.substring(7);
                    openWithSystemApp(path);
                }
            });
        }
    }

    @Override
    protected void onDestroy() {
        if (webView != null) {
            webView.destroy();
        }
        super.onDestroy();
    }

    public static void launch(String filePath, String fileName, android.content.Context context) {
        Intent intent = new Intent(context, FilePreviewActivity.class);
        intent.putExtra(EXTRA_FILE_PATH, filePath);
        intent.putExtra(EXTRA_FILE_NAME, fileName);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        context.startActivity(intent);
    }
}
