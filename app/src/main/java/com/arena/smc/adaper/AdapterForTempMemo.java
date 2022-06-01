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
import com.arena.smc.sales.TempMemoDetails;
import com.arena.smc.util.TempData;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.os.AsyncTask;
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

public class AdapterForTempMemo extends BaseAdapter {

	// Declare Variables
	Context context;
	String SO_ID;
	DatabaseHandler db;

	ArrayList<HashMap<String, String>> itemListContent = new ArrayList<HashMap<String, String>>();
	public AdapterForTempMemo(Context context,ArrayList<HashMap<String, String>> arraylistContent) {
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
		double amount=roundTwoDecimals(Double.parseDouble(mapContent.get("amount")));
		txtAmount.setText( String.valueOf(amount));
		
		final String memoNO = mapContent.get("memo");
		Log.e("---------memoNO--------",memoNO);
		
		TextView txtTotalAmount=(TextView)((Activity) context).findViewById(R.id.TotalAmount);
		
		
		ActionBtn.setOnClickListener(new OnClickListener() {
			
			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub
				
//				Log.e("---------memo NO test--------",memoNO);
				
				
			/*	TempData.MarketID="";
				Cursor c =db.rawQuery("SELECT _id,memo_no, isPushed,outlet_id,memo_date,market_id FROM memos where memo_no='"+memoNO+"'");		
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
						
						

						Log.e("---------OutletID test--------",TempData.OutletID);
						Log.e("---------MemoTotalView test--------",TempData.MemoTotalView);
						Log.e("----PrimaryID----", TempData.SelectedMemoID);
						Log.e("----MarketID----", TempData.MarketID);
					}while(c.moveToNext());
					}
				}
				
				 c = db.rawQuery("SELECT * FROM outlets  WHERE outlet_id='"+TempData.OutletID+"'");
				  if (c != null) {
						if (c.moveToFirst()) {
							do {
								
								
								String institute_id = c.getString(c.getColumnIndex("ngo_ins_id"));
								String project_id = c.getString(c.getColumnIndex("isNgo"));
								
								TempData.TargetCustomer = project_id;
								TempData.InstituteID = institute_id;
								
							} while (c.moveToNext());
						}
				  }*/
						
				
//				TempData.OutletName =txtOutlet.getText().toString();
				Intent in=new Intent(context,TempMemoDetails.class);
				in.putExtra("memoNO", memoNO);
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




	
	

	

}
