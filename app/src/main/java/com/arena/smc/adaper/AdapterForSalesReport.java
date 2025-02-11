package com.arena.smc.adaper;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import com.arena.smc.sales.DatabaseHandler;
import com.arena.smc.sales.Doctor_Visit_Add;
import com.arena.smc.sales.LoginActivity;
import com.arena.smc.sales.MemoDetails;
import com.arena.smc.sales.R;
import com.arena.smc.sales.SO_AddVehicleStoctDetailsActivity;
import com.arena.smc.util.TempData;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.drawable.BitmapDrawable;
import android.os.AsyncTask;
import android.preference.PreferenceManager;
import android.sax.StartElementListener;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.view.View.OnClickListener;
import android.view.ViewGroup;
import android.webkit.WebView.FindListener;
import android.widget.ArrayAdapter;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RatingBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

public class AdapterForSalesReport extends BaseAdapter {

	// Declare Variables
	Context context;
	String SO_ID;
	DatabaseHandler db;

	ArrayList<HashMap<String, String>> itemListContent = new ArrayList<HashMap<String, String>>();
	public AdapterForSalesReport(Context context,ArrayList<HashMap<String, String>> arraylistContent) {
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
	  
		View view2 = LayoutInflater.from(parent.getContext()).inflate(R.layout.report_sales_row, null);
		
		TextView txtSL = (TextView)view2.findViewById(R.id.txtSL);
		TextView txtDate = (TextView)view2.findViewById(R.id.txtDate);
		TextView txtMemo = (TextView)view2.findViewById(R.id.txtMemo);
		final TextView txtOutlet = (TextView)view2.findViewById(R.id.txtOutlet);
		TextView txtAmount = (TextView)view2.findViewById(R.id.txtAmount);
		ImageView ActionBtn = (ImageView)view2.findViewById(R.id.ActionBtn);

		txtSL.setText(String.valueOf(position+1));
		
		HashMap<String, String> mapContent = new HashMap<String, String>();
		mapContent = itemListContent.get(position);
		txtDate.setText( mapContent.get("date"));
		txtMemo.setText( mapContent.get("memo"));
		txtOutlet.setText( mapContent.get("outlet"));
//		double amount=roundTwoDecimals(Double.parseDouble(mapContent.get("amount")));

		txtAmount.setText(mapContent.get("amount"));
		
		LinearLayout txtAction12 = (LinearLayout)view2.findViewById(R.id.txtAction12);
		
		final String from_app = mapContent.get("from_app");
		if(from_app.equals("0"))
		{
			txtSL.setBackgroundResource(R.drawable.bbgg);
			txtDate.setBackgroundResource(R.drawable.bbgg);
			txtMemo.setBackgroundResource(R.drawable.bbgg);
			txtOutlet.setBackgroundResource(R.drawable.bbgg);
			txtAmount.setBackgroundResource(R.drawable.bbgg);
			txtAction12.setBackgroundResource(R.drawable.bbgg);
		}
		
		
		
		final String memoNO = mapContent.get("memo");
		Log.e("---------memoNO--------",memoNO);
		
		TextView txtTotalAmount=(TextView)((Activity) context).findViewById(R.id.TotalAmount);
		TextView TotalEC=(TextView)((Activity) context).findViewById(R.id.TotalEC);
		txtTotalAmount.setText("0.0");
		Double sum=0.0;
		int countEC=0;
		for(int i=0;i<itemListContent.size();i++)
		{
			sum=sum+Double.parseDouble(itemListContent.get(i).get("amount"));
			countEC = countEC+1;
		}
		
//		sum=(Double) roundTwoDecimals(sum);
//		txtTotalAmount.setText(String.valueOf(sum));
		txtTotalAmount.setText(String.format("%.2f", sum));
		TotalEC.setText(String.valueOf(countEC));
		
		
		
		TextView TotalCredit=(TextView)((Activity) context).findViewById(R.id.TotalCredit);
		TotalCredit.setText("0.0");
		Double sum2=0.0;
		for(int i=0;i<itemListContent.size();i++)
		{
			sum2=sum2+Double.parseDouble(itemListContent.get(i).get("credit_amount"));
		}
		
//		sum2=(float) roundTwoDecimals(sum2);
		TotalCredit.setText(String.format("%.2f", sum2));



		TextView Totaldiscount=(TextView)((Activity) context).findViewById(R.id.Totaldiscount);
		TotalCredit.setText("0.0");
		Double sum3=0.0;
		for(int i=0;i<itemListContent.size();i++)
		{
			sum3=sum3+Double.parseDouble(itemListContent.get(i).get("total_discount"));
		}

//		sum2=(float) roundTwoDecimals(sum2);
		Totaldiscount.setText(String.format("%.2f", sum3));
		
		
		TextView TotalCash=(TextView)((Activity) context).findViewById(R.id.TotalCash);
		TotalCash.setText("0.0");
		Double sum1=0.0;
		for(int i=0;i<itemListContent.size();i++)
		{
			sum1=sum1+Double.parseDouble(itemListContent.get(i).get("cash_received"));
		}
		
//		sum1=(float) roundTwoDecimals(sum1);
		TotalCash.setText(String.format("%.2f", sum1));
		
	
		
		ActionBtn.setOnClickListener(new OnClickListener() {
			
			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub
				
				Log.e("memo NO test--------",""+memoNO);
				
				
				TempData.MarketID="";
				TempData.From_App="";
				TempData.DayCloseMemoEditable="";
				Cursor c =db.rawQuery("SELECT _id,memo_no, isPushed,outlet_id,memo_date,market_id, from_app, memo_date_time, teritory_id, editable, gross_value,for_memo_delete,memoSync FROM memos where memo_no='"+memoNO+"'");
				if(c!=null)
				{
					
					if(c.moveToFirst())
					{do{
						TempData.SelectedMemoID=c.getString(1);
						TempData.MemoTotalView=c.getString(0);
						TempData.isPushed=c.getString(2);
						TempData.OutletID=c.getString(3);
						TempData.MemoDate=c.getString(4);
						TempData.MarketID=c.getString(5);
						TempData.From_App=c.getString(6);
						TempData.MemoDateTime=c.getString(7);
						TempData.TeritoryID = c.getString(8);
						TempData.DayCloseMemoEditable = c.getString(9);
						TempData.gross_value = c.getString(10);
						TempData.for_memo_delete = c.getString(11);
						TempData.MemoSync = c.getString(12);

						Log.e("OutletID test------",TempData.OutletID);
						Log.e("MemoTotalView test----",TempData.MemoTotalView);
						Log.e("----PrimaryID----", TempData.SelectedMemoID);
						Log.e("----MarketID----", TempData.MarketID);
						Log.e("----From_App----", TempData.From_App);
						Log.e("----for_memo_delete----", TempData.for_memo_delete);
					}while(c.moveToNext());
					}
				}

				/*Double paid_amount = 0.0;
				Cursor c2 = db.rawQuery("SELECT SUM(paid_amount) as PA FROM payments  WHERE outlet_id='"+TempData.OutletID+"' and memo_no='"+memoNO+"'");
				Log.e("--------","++++"+"SELECT SUM(paid_amount) as PA FROM payments  WHERE outlet_id='"+TempData.OutletID+"' and memo_no='"+memoNO+"'");
				if (c2 != null) {
					if (c2.moveToFirst()) {
						do {


							paid_amount = c2.getDouble(0);
							TempData.cash_received = paid_amount;


						} while (c2.moveToNext());
					}
				}

				if(paid_amount==0.0)
					TempData.cash_received = 0.0;
				else
					TempData.cash_received = paid_amount;*/


				Cursor c3 = db.rawQuery("SELECT * FROM outlets  WHERE outlet_id='"+TempData.OutletID+"'");
				  if (c3 != null) {
						if (c3.moveToFirst()) {
							do {
								
								
								String institute_id = c3.getString(c3.getColumnIndex("ngo_ins_id"));
								String project_id = c3.getString(c3.getColumnIndex("isNgo"));
								String is_withinGroup = c3.getString(c3.getColumnIndex("is_within_group"));

								TempData.TargetCustomer = project_id;
								TempData.InstituteID = institute_id;
								savePreference("Is_WithinGroup", is_withinGroup);

								Log.e("------------","--  is_withinGroup  -- "+is_withinGroup);
								Log.e("------------","--  Is_WithinGroup  -- "+getPreference("Is_WithinGroup"));
								
							} while (c3.moveToNext());
						}
				  }

				TempData.OutletName =txtOutlet.getText().toString();
				Intent in=new Intent(context,MemoDetails.class);
				context.startActivity(in);
				((Activity) context).finish();
			}
		});
		
		return view2;
	}

	 double roundTwoDecimals(double d)
	 {
	     DecimalFormat twoDForm = new DecimalFormat("#.######");
	     return Double.valueOf(twoDForm.format(d));
	 }

	public String getPreference(String key)
	{
		String value="";
		SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
		value = prefs.getString(key, "NO PREFERENCE");

		return value;

	}


	public void savePreference(String key, String value)
	{
		SharedPreferences sharedPreferences = PreferenceManager.getDefaultSharedPreferences(context);
		SharedPreferences.Editor editor = sharedPreferences.edit();
		editor.putString(key, value);
		editor.commit();
	}


}
