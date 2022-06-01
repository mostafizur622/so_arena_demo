package com.arena.smc.adaper;

import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import com.arena.smc.sales.R;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.HashMap;

public class AdapterForOutletVisitReport extends BaseAdapter {

    // Declare Variables
    Context context;
    String SO_ID;

    ArrayList<HashMap<String, String>> itemListContent = new ArrayList<HashMap<String, String>>();
    public AdapterForOutletVisitReport(Context context, ArrayList<HashMap<String, String>> arraylistContent) {
        this.context = context;
        itemListContent = arraylistContent;

        Log.e("Threadis",itemListContent.size()+"");
    }

    @Override
    public int getCount() {
        Log.e("Threadisgg",itemListContent.size()+"");
        return itemListContent.size();
    }

    @Override
    public Object getItem(int position) {
        return null;
    }


    @Override
    public long getItemId(int position) {
        return position;
    }

    public View getView( int position, View convertView, ViewGroup parent) {
        Log.e("outlet_type","outlet_type");
        View view2 = LayoutInflater.from(parent.getContext()).inflate(R.layout.report_outlet_visite_row, null);
        TextView outlatetype = (TextView)view2.findViewById(R.id.outlatetype);
        TextView outlet_coverage = (TextView)view2.findViewById(R.id.outlet_coverage);
        TextView effctive_visit = (TextView)view2.findViewById(R.id.effctive_visit);
        TextView non_effective_visit = (TextView)view2.findViewById(R.id.non_effective_visit);

       /* TextView txtSaleValue = (TextView)view2.findViewById(R.id.txtSaleValue);
        TextView txtQty = (TextView)view2.findViewById(R.id.txtQty);
       */

        HashMap<String, String> mapContent = new HashMap<String, String>();
        mapContent = itemListContent.get(position);


        outlatetype.setText( mapContent.get("outlet_type"));
        outlet_coverage.setText( mapContent.get("outlet_coverage"));
        effctive_visit.setText( mapContent.get("effective_call"));
        non_effective_visit.setText( mapContent.get("non_effective_visit"));


        return view2;
    }








    double roundTwoDecimals(double d)
    {
        DecimalFormat twoDForm = new DecimalFormat("#.######");
        return Double.valueOf(twoDForm.format(d));
    }





}
