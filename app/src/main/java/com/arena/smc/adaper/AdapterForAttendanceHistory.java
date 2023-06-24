package com.arena.smc.adaper;

import android.app.Activity;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.arena.smc.sales.R;


import java.util.ArrayList;
import java.util.HashMap;

public class AdapterForAttendanceHistory extends BaseAdapter {

    // Declare Variables
    Activity context;


    ArrayList<HashMap<String, String>> BonusItemList = new ArrayList<HashMap<String, String>>();
    public AdapterForAttendanceHistory(Activity context, ArrayList<HashMap<String, String>> arraylistContent) {
        this.context = context;
        BonusItemList = arraylistContent;
    }

    @Override
    public int getCount() {
        return BonusItemList.size();
    }

    @Override
    public Object getItem(int position) {
        return null;
//		return position;
    }


    @Override
    public long getItemId(int position) {
        return position;
    }

    public View getView(final int position, View convertView, ViewGroup parent) {


        HashMap<String, String> mapContent = new HashMap<String, String>();
        mapContent = BonusItemList.get(position);
        View view2 = LayoutInflater.from(parent.getContext()).inflate(R.layout.attendance_history_row, null);
        TextView date = (TextView)view2.findViewById(R.id.date);
        TextView sl = (TextView)view2.findViewById(R.id.sl);
        TextView check_in_time = (TextView)view2.findViewById(R.id.in_time);
        TextView check_out_time = (TextView)view2.findViewById(R.id.outtime);
        LinearLayout main_lay = (LinearLayout)view2.findViewById(R.id.main_lay);

        date.setText(mapContent.get("date"));
        check_in_time.setText(mapContent.get("check_in"));
        check_out_time.setText(mapContent.get("check_out"));
        sl.setText(mapContent.get("sl"));
        if (mapContent.get("status").equalsIgnoreCase("1")){
            main_lay.setBackgroundColor(Color.parseColor("#0DC143"));
        }



        return view2;
    }








}
