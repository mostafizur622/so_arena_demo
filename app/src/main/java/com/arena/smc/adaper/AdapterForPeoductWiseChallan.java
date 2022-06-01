package com.arena.smc.adaper;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import com.arena.smc.sales.R;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.HashMap;

public class AdapterForPeoductWiseChallan extends BaseAdapter {

    // Declare Variables
    Context context;
    String SO_ID;

    ArrayList<HashMap<String, String>> itemListContent = new ArrayList<HashMap<String, String>>();
    public AdapterForPeoductWiseChallan(Context context, ArrayList<HashMap<String, String>> arraylistContent) {
        this.context = context;
        itemListContent = arraylistContent;
    }

    @Override
    public int getCount() {
        return itemListContent.size();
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

        View view2 = LayoutInflater.from(parent.getContext()).inflate(R.layout.report_daily_sales_bonus_row, null);
        TextView txtProductName = (TextView)view2.findViewById(R.id.txtProductName);
        TextView txtMemoNo = (TextView)view2.findViewById(R.id.txtMemoNo);
        TextView txtBonusQTY = (TextView)view2.findViewById(R.id.txtBonusQTY);

       /* TextView txtSaleValue = (TextView)view2.findViewById(R.id.txtSaleValue);
        TextView txtQty = (TextView)view2.findViewById(R.id.txtQty);
       */


        HashMap<String, String> mapContent = new HashMap<String, String>();
        mapContent = itemListContent.get(position);
        txtProductName.setText( mapContent.get("product_name"));
        txtMemoNo.setText( mapContent.get("No_of_challan"));
        txtBonusQTY.setText( mapContent.get("qty"));
        /* txtQty.setText( mapContent.get("qty"));
       txtSaleValue.setText( mapContent.get("sale_value"));
        txtBonusQTY.setText( mapContent.get("Bonus_QTY"));*/

//		Log.e("MEMO--"," MEMO++"+mapContent.get("memo_no"));

        /*TextView txtTotalAmount=(TextView)((Activity) context).findViewById(R.id.txtTotal);
        txtTotalAmount.setText("0.0");
        Double sum=0.0;
        for(int i=0;i<itemListContent.size();i++)
        {
            sum=sum+Double.parseDouble(itemListContent.get(i).get("sale_value"));
            Log.e("----------------------", "sum: "+sum);
        }

//		sum=(Double) roundTwoDecimals(sum);
        txtTotalAmount.setText(String.format("%.2f", sum));
        TempData.TotalSaleValue = String.format("%.2f", sum);*/

        return view2;
    }








    double roundTwoDecimals(double d)
    {
        DecimalFormat twoDForm = new DecimalFormat("#.######");
        return Double.valueOf(twoDForm.format(d));
    }





}
