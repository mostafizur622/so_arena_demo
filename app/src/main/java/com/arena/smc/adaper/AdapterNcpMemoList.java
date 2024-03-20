package com.arena.smc.adaper;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import com.arena.smc.HelperClass.Model.NcpMemo;
import com.arena.smc.sales.DatabaseHandler;
import com.arena.smc.sales.R;

import java.util.ArrayList;
import java.util.HashMap;

public class AdapterNcpMemoList extends BaseAdapter {

	// Declare Variables
	Context context;
	String SO_ID;

	DatabaseHandler db;

	ArrayList<NcpMemo> itemListContent = new ArrayList<NcpMemo>();
	public AdapterNcpMemoList(Context context, ArrayList<NcpMemo> arraylistContent,DatabaseHandler db) {
		this.context = context;
		this.db = db;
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

	public ArrayList<NcpMemo> getData(){

		return itemListContent;
	}

	
	@Override
	public long getItemId(int position) {
		return position;
	}

	public View getView(final int position, View convertView, ViewGroup parent) {


		View view2 = LayoutInflater.from(parent.getContext()).inflate(R.layout.report_ncp_replacement_row, null);

		TextView txtSL = (TextView)view2.findViewById(R.id.txtSL);
		TextView txtDate = (TextView)view2.findViewById(R.id.txtDate);
		TextView txtMemo = (TextView)view2.findViewById(R.id.txtMemo);
		final TextView txtOutlet = (TextView)view2.findViewById(R.id.txtOutlet);
		TextView txtAmount = (TextView)view2.findViewById(R.id.txtAmount);
		ImageView ActionBtn = (ImageView)view2.findViewById(R.id.ActionBtn);
		txtSL.setText(String.valueOf(position+1));
		NcpMemo nm = itemListContent.get(position);
		txtDate.setText(nm.getDate());
		txtMemo.setText(nm.getNcp_memo_no());
		txtOutlet.setText(nm.getOutlet_name());
		txtAmount.setText(nm.getGross_value());

		ActionBtn.setOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View view) {

				Intent i = new Intent(context,NcpMemoDetails.class);
				i.putExtra("ncpMemo",nm);
				context.startActivity(i);


			}
		});

	

		return view2;
	}




}
