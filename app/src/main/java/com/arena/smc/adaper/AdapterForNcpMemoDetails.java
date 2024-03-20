package com.arena.smc.adaper;

import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import com.arena.smc.HelperClass.Model.NcpMemoDetails;
import com.arena.smc.sales.R;

import java.util.ArrayList;
import java.util.HashMap;

public class AdapterForNcpMemoDetails extends BaseAdapter {

	// Declare Variables
	Context context;
	String SO_ID;
	

	ArrayList<NcpMemoDetails> itemListContent = new ArrayList<NcpMemoDetails>();
	public AdapterForNcpMemoDetails(Context context, ArrayList<NcpMemoDetails> arraylistContent) {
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
	  
		View view2 = LayoutInflater.from(parent.getContext()).inflate(R.layout.memo_details_row, null);
		TextView txtProductName = (TextView)view2.findViewById(R.id.txtProductName);
		TextView txtPrice = (TextView)view2.findViewById(R.id.txtPrice);
		TextView txtQuantity = (TextView)view2.findViewById(R.id.txtQuantity);
		TextView txtVat = (TextView)view2.findViewById(R.id.txtVat);
		TextView txtTotalPrice = (TextView)view2.findViewById(R.id.txtTotalPrice);

		NcpMemoDetails npd = itemListContent.get(position);
		
		txtProductName.setText(npd.getProduct_name());
		txtPrice.setText(npd.getPrice());
		txtQuantity.setText(npd.getQuantity());
		txtVat.setText(npd.getVat());
		txtTotalPrice.setText(npd.getTotalPrice());

		
	
		return view2;
	}

		

   


	
	

	

}
