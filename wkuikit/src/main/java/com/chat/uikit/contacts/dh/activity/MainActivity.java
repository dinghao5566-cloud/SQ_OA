package com.chat.uikit.contacts.dh.activity;


import android.content.Context;
import android.content.Intent;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ExpandableListView;
import android.widget.Toast;

import com.chat.base.base.WKBaseActivity;
import com.chat.uikit.R;
import com.chat.uikit.contacts.dh.fragment.CustomViewHolderFragment;
import com.chat.uikit.contacts.dh.fragment.FolderStructureFragment;
import com.chat.uikit.contacts.dh.fragment.SelectableTreeFragment;
import com.chat.uikit.contacts.dh.fragment.TwoDScrollingArrowExpandFragment;
import com.chat.uikit.contacts.dh.fragment.TwoDScrollingFragment;
import com.chat.uikit.databinding.ActivityMainBinding;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;


public class MainActivity extends WKBaseActivity<ActivityMainBinding> {

    @Override
    protected void initView() {
        LinkedHashMap<String, Class<?>> listItems = new LinkedHashMap<>();
        listItems.put("Folder Structure Example", FolderStructureFragment.class);
        listItems.put("Custom Holder Example", CustomViewHolderFragment.class);
        listItems.put("Selectable Nodes", SelectableTreeFragment.class);
        listItems.put("2d scrolling", TwoDScrollingFragment.class);
        listItems.put("Expand with arrow only", TwoDScrollingArrowExpandFragment.class);

        List<String> list = new ArrayList(listItems.keySet());
        ExpandableListView listview = findViewById(R.id.listview);
        SimpleArrayAdapter adapter = new SimpleArrayAdapter(this, list);
        if (listview!=null){
            listview.setAdapter(adapter);
            listview.setOnItemClickListener(new AdapterView.OnItemClickListener() {
                @Override
                public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                    Class<?> clazz = listItems.values().toArray(new Class<?>[]{})[position];
                    Intent i = new Intent(MainActivity.this, SingleFragmentActivity.class);
                    i.putExtra(SingleFragmentActivity.FRAGMENT_PARAM, clazz);
                    MainActivity.this.startActivity(i);
                }
            });
        }else{
            Toast.makeText(this, "空的", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void initData() {
        super.initData();
    }

    @Override
    protected ActivityMainBinding getViewBinding() {
        return ActivityMainBinding.inflate(getLayoutInflater());
    }

    private class SimpleArrayAdapter extends ArrayAdapter<String> {
        public SimpleArrayAdapter(Context context, List<String> objects) {
            super(context, android.R.layout.simple_list_item_1, objects);
        }
        @Override
        public long getItemId(int position) {
            return position;
        }
    }
}