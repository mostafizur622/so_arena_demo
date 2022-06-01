package com.arena.smc.adaper;

import android.app.Activity;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import com.arena.smc.sales.R;

import java.util.ArrayList;
import java.util.HashMap;

public class AdapterForLadger extends BaseAdapter {

	// Declare Variables
	Context context;
	public static SQLiteDatabase myDB;
	String SO_ID;
	TextView txtSaleTotal,txtDepositTotal,txtClousing1,txtClousing2,txtSaleTotalFinal,txtDepositTotalFinal;

	ArrayList<HashMap<String, String>> itemListContent = new ArrayList<HashMap<String, String>>();
	public AdapterForLadger(Context context,ArrayList<HashMap<String, String>> arraylistContent) {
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
	  
		View view2 = LayoutInflater.from(parent.getContext()).inflate(R.layout.ladger_row_item, null);
		TextView Datetxt = (TextView)view2.findViewById(R.id.txtDate);
		TextView Particulerstxt = (TextView)view2.findViewById(R.id.txtParticulars);
		TextView Saletxt = (TextView)view2.findViewById(R.id.txtSale);
		TextView Deposittxt = (TextView)view2.findViewById(R.id.txtDeposit);
		
		HashMap<String, String> mapContent = new HashMap<String, String>();
		mapContent = itemListContent.get(position);
		Datetxt.setText( mapContent.get("date"));
		Particulerstxt.setText( mapContent.get("particulars"));
		Saletxt.setText( mapContent.get("sales"));
		Deposittxt.setText( mapContent.get("deposits"));

		Calculation();
		return view2;
	}

	private void Calculation() {
		// TODO Auto-generated method stub
		txtSaleTotal=(TextView)((Activity) context).findViewById(R.id.txtSaleTotal);
		txtDepositTotal=(TextView)((Activity) context).findViewById(R.id.txtDepositTotal);
		txtClousing1=(TextView)((Activity) context).findViewById(R.id.txtClousing1);
		txtClousing2=(TextView)((Activity) context).findViewById(R.id.txtClousing2);
		txtSaleTotalFinal=(TextView)((Activity) context).findViewById(R.id.txtSaleTotalFinal);
		//txtDepositTotalFinal=(TextView)((Activity) context).findViewById(R.id.txtDepositTotalFinal); //hide December 2, 2020
		
		double salesTotal=0.0;
		double DepositTotal=0.0;
		double ClousingBalance=0.0;

		for(int i=0;i<itemListContent.size();i++)
		{
			HashMap<String, String> mapContent = new HashMap<String, String>();
		    mapContent = itemListContent.get(i);
		    salesTotal=salesTotal+Double.parseDouble(mapContent.get("sales"));
		    DepositTotal=DepositTotal+Double.parseDouble(mapContent.get("deposits"));

		}
		
		txtSaleTotal.setText(String.valueOf(salesTotal));
		txtDepositTotal.setText(String.valueOf(DepositTotal));
		if(salesTotal<DepositTotal)
		{
		ClousingBalance=DepositTotal-salesTotal;
		txtClousing1.setText(String.valueOf(ClousingBalance));	
		txtClousing2.setText("");
		txtSaleTotalFinal.setText(String.valueOf(DepositTotal));
		txtDepositTotalFinal.setText(String.valueOf(DepositTotal));
		}
		if(salesTotal>=DepositTotal)
		{
		ClousingBalance=salesTotal-DepositTotal;
		txtClousing2.setText(String.valueOf(ClousingBalance));	
		txtClousing1.setText("");
		txtSaleTotalFinal.setText(String.valueOf(salesTotal));
		txtDepositTotalFinal.setText(String.valueOf(salesTotal));

		}

   }


	
	

	

}
