package com.chat.uikit.filepicker;

import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.provider.DocumentsContract;
import android.text.TextUtils;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.documentfile.provider.DocumentFile;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.chat.base.base.WKBaseActivity;
import com.chat.base.utils.WKToastUtils;
import com.chat.uikit.databinding.WkUniversalPickerActivityBinding;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

public class WKUniversalPickerActivity extends WKBaseActivity<WkUniversalPickerActivityBinding> {

    private String mode;

    private final ArrayList<Uri> selected = new ArrayList<>();

    private DocumentFile currentDir;
    private final Deque<Uri> backStack = new ArrayDeque<>();

    private WKUniversalPickerListAdapter listAdapter;
    private WKUniversalPickerSelectedAdapter selectedAdapter;

    private final ActivityResultLauncher<Intent> pickDownloadsTreeLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() != RESULT_OK || result.getData() == null) {
                    return;
                }
                Uri treeUri = result.getData().getData();
                if (treeUri == null) {
                    return;
                }

                int takeFlags = result.getData().getFlags()
                        & (Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_WRITE_URI_PERMISSION);

                try {
                    getContentResolver().takePersistableUriPermission(treeUri, takeFlags);
                } catch (Throwable ignore) {
                }

                saveDownloadsTreeUri(treeUri);
                openDir(treeUri, true);
            }
    );

    @Override
    protected WkUniversalPickerActivityBinding getViewBinding() {
        return WkUniversalPickerActivityBinding.inflate(getLayoutInflater());
    }

    @Override
    protected void setTitle(TextView titleTv) {
        titleTv.setText("");
    }

    @Override
    protected void initPresenter() {
    }

    @Override
    protected void initView() {
        mode = getIntent().getStringExtra(WKPickerContract.EXTRA_MODE);
        if (TextUtils.isEmpty(mode)) {
            mode = WKPickerContract.MODE_FILE;
        }

        wkVBinding.selectRootTv.setOnClickListener(v -> requestDownloadsRoot());
        wkVBinding.confirmTv.setOnClickListener(v -> finishWithResult());

        RecyclerView listRv = wkVBinding.listRv;
        listRv.setLayoutManager(new LinearLayoutManager(this));
        listAdapter = new WKUniversalPickerListAdapter(this, this::onItemClick, this::isSelected, this::toggleSelect);
        listRv.setAdapter(listAdapter);

        RecyclerView selectedRv = wkVBinding.selectedRv;
        selectedRv.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        selectedAdapter = new WKUniversalPickerSelectedAdapter(this, selected, this::removeSelected, this::previewSelected);
        selectedRv.setAdapter(selectedAdapter);

        updateSelectedCount();

        Uri saved = getSavedDownloadsTreeUri();
        if (saved != null) {
            openDir(saved, true);
        } else {
            requestDownloadsRoot();
        }
    }

    @Override
    public void onBackPressed() {
        if (!backStack.isEmpty()) {
            Uri prev = backStack.pollLast();
            openDir(prev, false);
            return;
        }
        super.onBackPressed();
    }

    private void requestDownloadsRoot() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE);
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        intent.addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
        intent.addFlags(Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
        intent.addFlags(Intent.FLAG_GRANT_PREFIX_URI_PERMISSION);

        Uri initial = tryBuildDownloadsInitialUri();
        if (initial != null) {
            intent.putExtra(DocumentsContract.EXTRA_INITIAL_URI, initial);
        }

        pickDownloadsTreeLauncher.launch(intent);
    }

    @Nullable
    private Uri tryBuildDownloadsInitialUri() {
        try {
            Uri downloads = DocumentsContract.buildDocumentUri("com.android.externalstorage.documents", "primary:Download");
            return downloads;
        } catch (Throwable ignore) {
            return null;
        }
    }

    private void openDir(@NonNull Uri treeUri, boolean clearBackStack) {
        DocumentFile dir = DocumentFile.fromTreeUri(this, treeUri);
        if (dir == null || !dir.isDirectory()) {
            WKToastUtils.getInstance().showToastNormal("无法打开目录");
            return;
        }

        if (currentDir != null && !clearBackStack) {
            Uri cur = currentDir.getUri();
            if (cur != null) {
                backStack.addLast(cur);
            }
        }

        if (clearBackStack) {
            backStack.clear();
        }

        currentDir = dir;
        wkVBinding.pathTv.setText(safePathLabel(dir));

        List<DocumentFile> children = new ArrayList<>();
        try {
            for (DocumentFile child : dir.listFiles()) {
                if (child == null) {
                    continue;
                }
                if (shouldShow(child)) {
                    children.add(child);
                }
            }
        } catch (Throwable ignore) {
        }

        listAdapter.submit(children);
    }

    private String safePathLabel(@NonNull DocumentFile dir) {
        String name = dir.getName();
        if (!TextUtils.isEmpty(name)) {
            return name;
        }
        return dir.getUri().toString();
    }

    private boolean shouldShow(@NonNull DocumentFile file) {
        if (file.isDirectory()) {
            return true;
        }
        if (WKPickerContract.MODE_FILE.equals(mode)) {
            return true;
        }
        if (WKPickerContract.MODE_VIDEO.equals(mode)) {
            String type = file.getType();
            return type != null && type.startsWith("video/");
        }
        if (WKPickerContract.MODE_IMAGE.equals(mode)) {
            String name = file.getName();
            return name != null && WKPickerContract.isImageAllowedByExt(name);
        }
        return true;
    }

    private void onItemClick(@NonNull DocumentFile file) {
        if (file.isDirectory()) {
            openDir(file.getUri(), false);
            return;
        }
        toggleSelect(file);
    }

    private boolean isSelected(@NonNull DocumentFile file) {
        Uri uri = file.getUri();
        for (Uri u : selected) {
            if (u.equals(uri)) {
                return true;
            }
        }
        return false;
    }

    private void toggleSelect(@NonNull DocumentFile file) {
        if (file.isDirectory()) {
            return;
        }

        Uri uri = file.getUri();
        int idx = indexOfSelected(uri);
        if (idx >= 0) {
            selected.remove(idx);
            selectedAdapter.notifyDataSetChanged();
            updateSelectedCount();
            return;
        }

        if (selected.size() >= WKPickerContract.MAX_SELECT) {
            WKToastUtils.getInstance().showToastNormal("最多选择" + WKPickerContract.MAX_SELECT + "个");
            return;
        }

        selected.add(uri);
        selectedAdapter.notifyDataSetChanged();
        updateSelectedCount();
    }

    private int indexOfSelected(@NonNull Uri uri) {
        for (int i = 0; i < selected.size(); i++) {
            if (uri.equals(selected.get(i))) {
                return i;
            }
        }
        return -1;
    }

    private void removeSelected(@NonNull Uri uri) {
        int idx = indexOfSelected(uri);
        if (idx >= 0) {
            selected.remove(idx);
            selectedAdapter.notifyDataSetChanged();
            listAdapter.notifyDataSetChanged();
            updateSelectedCount();
        }
    }

    private void previewSelected(@NonNull Uri uri) {
        Intent intent = new Intent(Intent.ACTION_VIEW);
        intent.setData(uri);
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        try {
            startActivity(intent);
        } catch (Throwable ignore) {
        }
    }

    private void updateSelectedCount() {
        wkVBinding.selectedCountTv.setText("已选：" + selected.size() + "/" + WKPickerContract.MAX_SELECT);
    }

    private void finishWithResult() {
        Intent data = new Intent();
        data.putParcelableArrayListExtra(WKPickerContract.EXTRA_RESULT_URIS, selected);
        setResult(RESULT_OK, data);
        finish();
    }

    private void saveDownloadsTreeUri(@NonNull Uri uri) {
        SharedPreferences sp = getSharedPreferences(WKPickerContract.PREFS, Context.MODE_PRIVATE);
        sp.edit().putString(WKPickerContract.KEY_TREE_URI_DOWNLOADS, uri.toString()).apply();
    }

    @Nullable
    private Uri getSavedDownloadsTreeUri() {
        SharedPreferences sp = getSharedPreferences(WKPickerContract.PREFS, Context.MODE_PRIVATE);
        String s = sp.getString(WKPickerContract.KEY_TREE_URI_DOWNLOADS, null);
        if (TextUtils.isEmpty(s)) {
            return null;
        }
        try {
            return Uri.parse(s);
        } catch (Throwable ignore) {
            return null;
        }
    }
}