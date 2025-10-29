package com.example.cst2335_lab5;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import java.util.List;

public class TodoAdapter extends BaseAdapter {

    private final Context context;
    private final List<TodoItem> items;

    public TodoAdapter(Context context, List<TodoItem> items) {
        this.context = context;
        this.items = items;
    }

    @Override
    public int getCount() {
        return items.size();
    }

    @Override
    public Object getItem(int position) {
        return items.get(position);
    }

    @Override
    public long getItemId(int position) {
        return items.get(position).id;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        View row = convertView;
        if (row == null) {
            row = LayoutInflater.from(context).inflate(R.layout.row_todo, parent, false);
        }

        TodoItem item = items.get(position);
        TextView tv = row.findViewById(R.id.todoTextView);
        tv.setText(item.text);

        if (item.urgent) {
            row.setBackgroundColor(Color.RED);
            tv.setTextColor(Color.WHITE);
        } else {
            row.setBackgroundColor(Color.TRANSPARENT);
            tv.setTextColor(Color.BLACK);
        }

        return row;
    }
}
