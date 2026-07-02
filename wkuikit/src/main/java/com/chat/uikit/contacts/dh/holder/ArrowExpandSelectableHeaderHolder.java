package com.chat.uikit.contacts.dh.holder;

import android.content.Context;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.TextView;

import androidx.annotation.NonNull;

import com.bumptech.glide.Glide;
import com.chat.uikit.R;
import com.chat.uikit.contacts.dh.ChooseUserInterface;
import com.github.johnkil.print.PrintView;
import com.unnamed.b.atv.model.TreeNode;

import java.util.List;

/**
 * Created by Bogdan Melnychuk on 2/15/15, modified by Szigeti Peter 2/2/16.
 */
public class ArrowExpandSelectableHeaderHolder extends TreeNode.BaseNodeViewHolder<IconTreeItemHolder.IconTreeItem> {
    private TextView tvValue;
    private PrintView arrowView;
    private CheckBox nodeSelector;
    private ChooseUserInterface anInterface;

    public ArrowExpandSelectableHeaderHolder(Context context,ChooseUserInterface anInterface) {
        super(context);
        this.anInterface = anInterface;
    }

    @Override
    public View createNodeView(final TreeNode node, IconTreeItemHolder.IconTreeItem value) {
        final LayoutInflater inflater = LayoutInflater.from(context);
        final View view = inflater.inflate(R.layout.layout_selectable_header, null, false);

        tvValue = (TextView) view.findViewById(R.id.node_value);
        tvValue.setText(value.text);

        final PrintView iconView = (PrintView) view.findViewById(R.id.icon);
        if (!TextUtils.isEmpty(value.url)){
            Glide.with(context).load(value.url).into(iconView);
        }else{
//            iconView.setIconText(context.getResources().getString(value.icon));
            iconView.setImageDrawable(context.getResources().getDrawable(R.drawable.ic_file));
        }

        arrowView = (PrintView) view.findViewById(R.id.arrow_icon);
        arrowView.setPadding(0,10,10,10);
        if (node.isLeaf()) {
            arrowView.setVisibility(View.INVISIBLE);
        }
        arrowView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                tView.toggleNode(node);
            }
        });

        nodeSelector = (CheckBox) view.findViewById(R.id.node_selector);
        boolean canSelectNode = !TextUtils.isEmpty(value.uid) || hasSelectableDescendant(node);
        nodeSelector.setVisibility(canSelectNode ? View.VISIBLE : View.GONE);
        if (canSelectNode) {
            nodeSelector.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
                @Override
                public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                    if (!TextUtils.isEmpty(value.uid) && !TextUtils.isEmpty(value.text)){
                        System.out.println("=====================click==onCheckedChanged=value.uid="+value.uid+"=isChecked=="+isChecked);
                        anInterface.selectUserByUid(value.uid,value.text,isChecked);
                    }
                    node.setSelected(isChecked);
                    for (TreeNode n : node.getChildren()) {
                        getTreeView().selectNode(n, isChecked);
                    }
                }
            });
            nodeSelector.setChecked(node.isSelected());
        }
        return view;
    }

    private boolean hasSelectableDescendant(TreeNode node) {
        if (node == null) return false;
        List<TreeNode> children = node.getChildren();
        if (children == null || children.isEmpty()) return false;
        for (TreeNode c : children) {
            if (c == null) continue;
            Object v = c.getValue();
            if (v instanceof IconTreeItemHolder.IconTreeItem) {
                IconTreeItemHolder.IconTreeItem item = (IconTreeItemHolder.IconTreeItem) v;
                if (item != null && !TextUtils.isEmpty(item.uid)) {
                    return true;
                }
            }
            if (hasSelectableDescendant(c)) {
                return true;
            }
        }
        return false;
    }
    @Override
    public int getContainerStyle() {
        return R.style.TreeNodeStyleCustom;
    }
    @Override
    public void toggle(boolean active) {
        arrowView.setIconText(context.getResources().getString(active ? R.string.ic_keyboard_arrow_down : R.string.ic_keyboard_arrow_right));
    }

    @Override
    public void toggleSelectionMode(boolean editModeEnabled) {
        nodeSelector.setVisibility(editModeEnabled ? View.VISIBLE : View.GONE);
        nodeSelector.setChecked(mNode.isSelected());
    }
}
