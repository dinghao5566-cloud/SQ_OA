package com.chat.uikit.filepicker;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.documentfile.provider.DocumentFile;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import com.chat.uikit.R;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class WKUniversalPickerListAdapter extends RecyclerView.Adapter<WKUniversalPickerListAdapter.VH> {

    public interface OnItemClick {
        void onClick(@NonNull DocumentFile file);
    }

    public interface IsSelected {
        boolean isSelected(@NonNull DocumentFile file);
    }

    public interface ToggleSelect {
        void toggle(@NonNull DocumentFile file);
    }

    private final Context context;
    private final OnItemClick onItemClick;
    private final IsSelected isSelected;
    private final ToggleSelect toggleSelect;

    private final List<DocumentFile> items = new ArrayList<>();

    public WKUniversalPickerListAdapter(@NonNull Context context,
                                      @NonNull OnItemClick onItemClick,
                                      @NonNull IsSelected isSelected,
                                      @NonNull ToggleSelect toggleSelect) {
        this.context = context;
        this.onItemClick = onItemClick;
        this.isSelected = isSelected;
        this.toggleSelect = toggleSelect;
    }

    public void submit(@NonNull List<DocumentFile> list) {
        items.clear();
        items.addAll(list);
        sortItems();
        notifyDataSetChanged();
    }

    private void sortItems() {
        Collections.sort(items, (a, b) -> {
            boolean ad = a.isDirectory();
            boolean bd = b.isDirectory();
            if (ad != bd) {
                return ad ? -1 : 1;
            }
            String an = a.getName();
            String bn = b.getName();
            if (an == null) an = "";
            if (bn == null) bn = "";
            return an.compareToIgnoreCase(bn);
        });
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.wk_universal_picker_item, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        DocumentFile f = items.get(position);
        String name = f.getName();
        if (name == null) {
            name = "";
        }
        holder.nameTv.setText(name);

        if (f.isDirectory()) {
            holder.iconIv.setImageResource(android.R.drawable.ic_menu_agenda);
            holder.subTv.setText("文件夹");
            holder.itemView.setAlpha(1f);
        } else {
            holder.iconIv.setImageResource(android.R.drawable.ic_menu_save);
            holder.subTv.setText(isSelected.isSelected(f) ? "已选" : "");
            holder.itemView.setAlpha(isSelected.isSelected(f) ? 0.7f : 1f);
        }

        holder.itemView.setOnClickListener(v -> onItemClick.onClick(f));
        holder.itemView.setOnLongClickListener(v -> {
            if (!f.isDirectory()) {
                toggleSelect.toggle(f);
                notifyItemChanged(position);
                return true;
            }
            return false;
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