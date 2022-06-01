package com.arena.smc.adaper;

import java.util.ArrayList;
import java.util.HashMap;

import com.arena.smc.sales.DatabaseHandler;
import com.arena.smc.sales.R;

import android.app.ProgressDialog;
import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

public class AdapterForNCPStatus extends BaseAdapter {

	// Declare Variables
	Context context;
	String SO_ID;
	
	DatabaseHandler db;
    public ProgressDialog pDialog;
    
    String response="";


	ArrayList<HashMap<String, String>> itemListContent = new ArrayList<HashMap<String, String>>();
	public AdapterForNCPStatus(Context context,ArrayList<HashMap<String, String>> arraylistContent) {
		this.context = context;
		itemListContent = arraylistContent;
		db=new DatabaseHandler(context);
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
	
		
		View view2 = LayoutInflater.from(parent.getContext()).inflate(R.layout.ncp_stock_status_rows, null);
		TextView txtProdcutName = (TextView)view2.findViewById(R.id.txtProdcutName);
		TextView txtBatch = (TextView)view2.findViewById(R.id.txtBatch);
		TextView txtUnit = (TextView)view2.findViewById(R.id.txtUnit);
		TextView txtQunatity = (TextView)view2.findViewById(R.id.txtQunatity);


	
		

		
		HashMap<String, String> mapContent = new HashMap<String, String>();
		mapContent = itemListContent.get(position);
		txtProdcutName.setText( mapContent.get("product_name"));
		txtBatch.setText( mapContent.get("batch_no"));
		txtUnit.setText( mapContent.get("expire_date"));
		txtQunatity.setText( mapContent.get("product_quantity"));

		Log.e("unit   :", mapContent.get("unit"));

	
		
		return view2;
	}

		

	


}
