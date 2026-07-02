package com.chat.uikit.dh;

import static android.view.View.GONE;
import static android.view.View.VISIBLE;

import android.annotation.SuppressLint;
import android.content.Context;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.chat.uikit.R;
import com.chat.uikit.contacts.dh.ChooseUserInterface;
import com.makeramen.roundedimageview.RoundedImageView;

import java.util.List;

public class AddressBookAdapter extends RecyclerView.Adapter<AddressBookAdapter.ViewHolder> {
    private List<UserBean> itemList;
    private Context context;
    private ChooseUserInterface chooseUserInterface;
    private String partName;

    public AddressBookAdapter(List<UserBean> itemList, Context context,ChooseUserInterface chooseUserInterface) {
        this.itemList = itemList;
        this.context = context;
        this.chooseUserInterface = chooseUserInterface;
    }

    @NonNull
    @Override
    public AddressBookAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        AddressBookAdapter.ViewHolder holer = null;
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.address_book_adapter, parent, false);
        holer = new AddressBookAdapter.ViewHolder(view);
        return holer;
    }

    public void setPartName(String partName) {
        this.partName = partName;
    }

    @Override
    public void onBindViewHolder(@NonNull AddressBookAdapter.ViewHolder holder, @SuppressLint("RecyclerView") int position) {
        UserBean bean = itemList.get(position);
        holder.name.setText(bean.getName());
        if (TextUtils.isEmpty(partName)){
            holder.part.setVisibility(GONE);
        }else{
            holder.part.setText(partName);
            holder.part.setVisibility(VISIBLE);
        }
        if (bean.is_file){
            Glide.with(context).load(R.drawable.ic_file).into(holder.icon);
        }else{
            Glide.with(context).load(bean.icon).into(holder.icon);
        }
        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                chooseUserInterface.selectUserByUid(position+"",bean.name,bean.is_file);
            }
        });
    }
    @Override
    public long getItemId(int i) {
        return i;
    }
    @Override
    public int getItemCount() {
        return itemList.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        RoundedImageView icon;
        TextView name;
        TextView part;

        public ViewHolder(@NonNull View view) {
            super(view);
            icon = view.findViewById(R.id.icon);
            name = view.findViewById(R.id.name);
            part = view.findViewById(R.id.part);
        }
    }
}
