package com.chat.base.act;

import android.graphics.Typeface;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.chat.base.R;

import java.io.File;
import java.util.List;

class FileListAdapter extends RecyclerView.Adapter<FileListAdapter.VH> {

    interface OnItemClickListener {
        void onClick(FileListActivity.FileItem item);
    }

    private final List<FileListActivity.FileItem> items;
    private final String highlightPath;
    private OnItemClickListener listener;

    FileListAdapter(List<FileListActivity.FileItem> items, String highlightPath) {
        this.items = items;
        this.highlightPath = highlightPath;
    }

    void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_file_list, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        FileListActivity.FileItem item = items.get(position);
        holder.nameTv.setText(item.name);
        holder.subTv.setText(item.buildSubText());

        if (item.isDir) {
            holder.iconIv.setImageResource(R.drawable.ic_folder);
        } else {
            holder.iconIv.setImageResource(R.drawable.ic_insert_drive_file);
        }

        boolean highlight = highlightPath != null && new File(highlightPath).getAbsolutePath().equals(item.path);
        holder.nameTv.setTypeface(null, highlight ? Typeface.BOLD : Typeface.NORMAL);
        holder.itemView.setAlpha(highlight ? 1f : 0.95f);

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onClick(item);
            }
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        ImageView iconIv;
        TextView nameTv;
        TextView subTv;

        VH(@NonNull View itemView) {
            super(itemView);
            iconIv = itemView.findViewById(R.id.iconIv);
            nameTv = itemView.findViewById(R.id.nameTv);
            subTv = itemView.findViewById(R.id.subTv);
        }
    }
}
