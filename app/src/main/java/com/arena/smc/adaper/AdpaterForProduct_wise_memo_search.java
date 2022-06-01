package com.arena.smc.adaper;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.database.Cursor;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.arena.smc.sales.DatabaseHandler;
import com.arena.smc.sales.R;

import java.util.ArrayList;
import java.util.HashMap;

public class AdpaterForProduct_wise_memo_search extends BaseAdapter {

	// Declare Variables
	Context context;
	String SO_ID;

	ArrayList<HashMap<String, String>> itemListContent = new ArrayList<HashMap<String, String>>();
	public AdpaterForProduct_wise_memo_search(Context context, ArrayList<HashMap<String, String>> arraylistContent) {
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

		View view2 = LayoutInflater.from(parent.getContext()).inflate(R.layout.product_wise_memo_report_row, null);
		TextView txtDate = (TextView)view2.findViewById(R.id.txtDate);
		TextView txtOutlet = (TextView)view2.findViewById(R.id.txtOutlet);
		TextView txtItem = (TextView)view2.findViewById(R.id.txtItem);
		TextView txtQty = (TextView)view2.findViewById(R.id.txtQty);
		TextView txtMemo = (TextView)view2.findViewById(R.id.txtMemo);


		HashMap<String, String> mapContent = new HashMap<String, String>();
		mapContent = itemListContent.get(position);
		txtDate.setText( mapContent.get("memo_date"));
		txtOutlet.setText( mapContent.get("outlet_name"));
		txtItem.setText( mapContent.get("bonus_qty"));
		txtQty.setText( mapContent.get("sale_qty"));
		txtMemo.setText( mapContent.get("memo_no"));





	return view2;
	}




	
	

	

}
