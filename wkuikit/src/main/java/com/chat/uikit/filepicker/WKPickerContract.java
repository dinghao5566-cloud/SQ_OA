package com.chat.uikit.filepicker;

import android.content.ContentResolver;
import android.content.Context;
import android.net.Uri;
import android.provider.DocumentsContract;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public final class WKPickerContract {
    public static final String EXTRA_MODE = "wk_picker_mode";
    public static final String EXTRA_RESULT_URIS = "wk_picker_result_uris";

    public static final String MODE_IMAGE = "image";
    public static final String MODE_VIDEO = "video";
    public static final String MODE_FILE = "file";

    public static final int MAX_SELECT = 6;

    public static final String PREFS = "wk_universal_picker";
    public static final String KEY_TREE_URI_DOWNLOADS = "tree_uri_downloads";

    private static final List<String> IMAGE_EXTS = Arrays.asList("png", "jpg", "jpeg");

    private WKPickerContract() {
    }

    public static boolean isImageAllowedByExt(@NonNull String name) {
        int dot = name.lastIndexOf('.');
        if (dot <= 0 || dot == name.length() - 1) {
            return false;
        }
        String ext = name.substring(dot + 1).toLowerCase();
        return IMAGE_EXTS.contains(ext);
    }

    @Nullable
    public static Uri buildDownloadsInitialUri(@NonNull Context context) {
        try {
            Uri downloads = DocumentsContract.buildRootUri("com.android.externalstorage.documents", "primary");
            return downloads;
        } catch (Throwable ignore) {
            return null;
        }
    }

    @NonNull
    public static ArrayList<Uri> toArrayList(@Nullable List<Uri> uris) {
        ArrayList<Uri> list = new ArrayList<>();
        if (uris == null) {
            return list;
        }
        list.addAll(uris);
        return list;
    }
}