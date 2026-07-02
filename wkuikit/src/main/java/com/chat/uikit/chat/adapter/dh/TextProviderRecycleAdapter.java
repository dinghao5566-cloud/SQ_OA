package com.chat.uikit.chat.adapter.dh;

import android.widget.TextView;

import androidx.annotation.NonNull;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.viewholder.BaseViewHolder;
import com.chat.uikit.R;
import com.chat.uikit.enity.dh.TextProviderRecycleItemBean;

import java.util.List;

public class TextProviderRecycleAdapter extends BaseQuickAdapter<TextProviderRecycleItemBean, BaseViewHolder> {
    public TextProviderRecycleAdapter(List<TextProviderRecycleItemBean> data) {
        super(R.layout.text_provider_recycle_item_adapter, data);
    }

    @Override
    protected void convert(@NonNull BaseViewHolder helper, TextProviderRecycleItemBean item) {
        TextView name = helper.getView(R.id.one_text);
        TextView result = helper.getView(R.id.tow_text);
        name.setText(item.getName());
        result.setText(item.getResult());
    }
}
