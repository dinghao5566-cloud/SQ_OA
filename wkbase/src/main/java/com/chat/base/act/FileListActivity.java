package com.chat.base.act;

import android.content.Context;
import android.text.TextUtils;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.chat.base.R;
import com.chat.base.base.WKBaseActivity;
import com.chat.base.databinding.ActFileListLayoutBinding;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class FileListActivity extends WKBaseActivity<ActFileListLayoutBinding> {

    private File currentDir;
    public static final String EXTRA_DIR_PATH = "dir_path";
    public static final String EXTRA_HIGHLIGHT_PATH = "highlight_path";

    private final List<FileItem> items = new ArrayList<>();
    private FileListAdapter adapter;

    @Override
    protected ActFileListLayoutBinding getViewBinding() {
        return ActFileListLayoutBinding.inflate(getLayoutInflater());
    }

    @Override
    protected void setTitle(@NonNull TextView titleTv) {
        super.setTitle(titleTv);
        titleTv.setText("文件位置");
    }

    @Override
    protected int getRightIvResourceId(ImageView imageView) {
        return -1;
    }

    @Override
    protected int getRightIvLeftResourceId(ImageView imageView) {
        return currentDir != null && currentDir.getParentFile() != null ? R.mipmap.ic_ab_back : -1;
    }

    @Override
    protected void rightLeftLayoutClick() {
        if (currentDir != null && currentDir.getParent() != null) {
            launch(currentDir.getParent(), null, this);
        }
    }

    @Override
    protected void initView() {
        super.initView();

        String dirPath = getIntent().getStringExtra(EXTRA_DIR_PATH);
        String highlightPath = getIntent().getStringExtra(EXTRA_HIGHLIGHT_PATH);
        if (TextUtils.isEmpty(dirPath)) {
            finish();
            return;
        }

        wkVBinding.pathTv.setText(dirPath);

        File dir = new File(dirPath);
        currentDir = dir;
        if (dir.getParentFile() == null) {
            hideTitleRightView();
        } else {
            showOrHideRightBtn(false);
            hideTitleRightView();
        }

        wkVBinding.recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new FileListAdapter(items, highlightPath);
        wkVBinding.recyclerView.setAdapter(adapter);

        adapter.setOnItemClickListener(item -> {
            if (item.isDir) {
                launch(item.path, null, this);
            } else {
                FilePreviewActivity.launch(item.path, item.name, this);
            }
        });

        loadDir(dirPath);
    }

    private void loadDir(String dirPath) {
        items.clear();

        File dir = new File(dirPath);
        File[] children = dir.listFiles();
        if (children == null) {
            adapter.notifyDataSetChanged();
            return;
        }

        List<File> list = Arrays.asList(children);
        Collections.sort(list, new Comparator<File>() {
            @Override
            public int compare(File o1, File o2) {
                if (o1.isDirectory() && !o2.isDirectory()) return -1;
                if (!o1.isDirectory() && o2.isDirectory()) return 1;
                return o1.getName().compareToIgnoreCase(o2.getName());
            }
        });

        for (File f : list) {
            items.add(new FileItem(f));
        }

        adapter.notifyDataSetChanged();
    }

    public static void launch(String dirPath, @Nullable String highlightPath, Context context) {
        android.content.Intent intent = new android.content.Intent(context, FileListActivity.class);
        intent.putExtra(EXTRA_DIR_PATH, dirPath);
        intent.putExtra(EXTRA_HIGHLIGHT_PATH, highlightPath);
        intent.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK);
        context.startActivity(intent);
    }

    static class FileItem {
        final String name;
        final String path;
        final boolean isDir;
        final long lastModified;
        final long size;

        FileItem(File file) {
            this.name = file.getName();
            this.path = file.getAbsolutePath();
            this.isDir = file.isDirectory();
            this.lastModified = file.lastModified();
            this.size = file.length();
        }

        String buildSubText() {
            String time = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
                    .format(new Date(lastModified));
            if (isDir) {
                return "文件夹  ·  " + time;
            }
            return humanReadableSize(size) + "  ·  " + time;
        }

        static String humanReadableSize(long bytes) {
            if (bytes < 1024) return bytes + " B";
            int exp = (int) (Math.log(bytes) / Math.log(1024));
            String pre = "KMGTPE".charAt(exp - 1) + "";
            return String.format(Locale.getDefault(), "%.1f %sB", bytes / Math.pow(1024, exp), pre);
        }
    }
}
