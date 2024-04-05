package com.arena.smc.adaper;

import android.app.Activity;
import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import com.arena.smc.sales.R;
import com.arena.smc.sales.ReturnManagementDetailsActivity;

import java.util.ArrayList;
import java.util.HashMap;

public class AdapterNcpReplacementList extends BaseAdapter {

	// Declare Variables
	Context context;
	String SO_ID;

	ArrayList<HashMap<String, String>> itemListContent = new ArrayList<HashMap<String, String>>();
	public AdapterNcpReplacementList(Context context, ArrayList<HashMap<String, String>> arraylistContent) {
		this.context = context;
		itemListContent = arraylistContent;
	}

	@Override
	public int getCount() {
		Log.e("getCount",itemListContent.size()+"");
		return itemListContent.size();
	}

	@Override
	public Object getItem(int position) {
		return position;

	}

	public ArrayList<HashMap<String, String>> getData(){

		return itemListContent;
	}

	
	@Override
	public long getItemId(int position) {
		return position;
	}

	public View getView(final int position, View convertView, ViewGroup parent) {
	
		
		View view2 = LayoutInflater.from(parent.getContext()).inflate(R.layout.ncp_replacement_row, null);
		TextView product_name = (TextView)view2.findViewById(R.id.product_name);
		TextView price = (TextView)view2.findViewById(R.id.price);
		TextView qty = (TextView)view2.findViewById(R.id.qty);
		ImageView delete = (ImageView)view2.findViewById(R.id.delete);
		TextView providedAmount = (TextView) ((Activity) context).findViewById(R.id.providedAmount);

		HashMap<String, String> mapContent = new HashMap<String, String>();
		mapContent = itemListContent.get(position);
		product_name.setText( mapContent.get("product_name"));
		price.setText( mapContent.get("price"));
		qty.setText( mapContent.get("qty"));

		HashMap<String, String> finalMapContent = mapContent;
		delete.setOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View view) {

				itemListContent.remove(position);
				Double totaamount = Double.parseDouble(providedAmount.getText().toString())-(Double.parseDouble(finalMapContent.get("qty"))*Double.parseDouble(finalMapContent.get("price")));
				providedAmount.setText(totaamount+"");
				notifyDataSetChanged();
				ReturnManagementDetailsActivity tv =	(ReturnManagementDetailsActivity) context;
				tv.setupqty();

			}
		});
		
	

		return view2;
	}




	

}
