package com.chat.uikit.filepicker;

import android.content.Context;
import android.net.Uri;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import com.chat.base.glide.GlideUtils;
import com.chat.uikit.R;

import java.util.List;

public class WKUniversalPickerSelectedAdapter extends RecyclerView.Adapter<WKUniversalPickerSelectedAdapter.VH> {

    public interface OnRemove {
        void remove(@NonNull Uri uri);
    }

    public interface OnPreview {
        void preview(@NonNull Uri uri);
    }

    private final Context context;
    private final List<Uri> items;
    private final OnRemove onRemove;
    private final OnPreview onPreview;

    public WKUniversalPickerSelectedAdapter(@NonNull Context context,
                                          @NonNull List<Uri> items,
                                          @NonNull OnRemove onRemove,
                                          @NonNull OnPreview onPreview) {
        this.context = context;
        this.items = items;
        this.onRemove = onRemove;
        this.onPreview = onPreview;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.wk_universal_picker_selected_item, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        Uri uri = items.get(position);

        try {
            GlideUtils.getInstance().showImg(context, uri.toString(), holder.thumbIv);
        } catch (Throwable ignore) {
            holder.thumbIv.setImageResource(android.R.drawable.ic_menu_report_image);
        }

        holder.removeIv.setOnClickListener(v -> onRemove.remove(uri));
        holder.thumbIv.setOnClickListener(v -> onPreview.preview(uri));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        ImageView thumbIv;
        ImageView removeIv;

        VH(@NonNull View itemView) {
            super(itemView);
            thumbIv = itemView.findViewById(R.id.thumbIv);
            removeIv = itemView.findViewById(R.id.removeIv);
        }
    }
}