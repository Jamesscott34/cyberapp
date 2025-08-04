package com.jdscott.cyber.core.payload;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import java.util.List;

/**
 * PayloadSpinnerAdapter - Custom spinner adapter for payload operations
 *
 * This adapter provides a custom layout for the operation and format spinners
 * in the payload creation interface.
 *
 * @author Cyber Toolkit Team
 * @version 1.0
 * @since 2024
 */
public class PayloadSpinnerAdapter extends ArrayAdapter<String> {

    private Context context;
    private List<String> items;

    public PayloadSpinnerAdapter(Context context, List<String> items) {
        super(context, android.R.layout.simple_spinner_item, items);
        this.context = context;
        this.items = items;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        return createItemView(position, convertView, parent);
    }

    @Override
    public View getDropDownView(int position, View convertView, ViewGroup parent) {
        return createItemView(position, convertView, parent);
    }

    private View createItemView(int position, View convertView, ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(
                android.R.layout.simple_spinner_item, parent, false);
        }

        TextView textView = convertView.findViewById(android.R.id.text1);
        textView.setText(items.get(position));
        textView.setTextSize(16);

        return convertView;
    }
} 