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

import com.arena.smc.sales.CollectedListActivity;
import com.arena.smc.sales.Doctor_Visit_Add;
import com.arena.smc.sales.Edit_CreditHistoryPayActivity;
import com.arena.smc.sales.Edit_Deposit_PostActivity;
import com.arena.smc.sales.LoginActivity;
import com.arena.smc.sales.R;
import com.arena.smc.sales.SO_AddVehicleStoctDetailsActivity;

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
import android.widget.SimpleCursorAdapter;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

public class AdapterForEditCollectedList extends BaseAdapter {

	// Declare Variables
	Context context;
	String SO_ID;


	ArrayList<HashMap<String, String>> itemListContent = new ArrayList<HashMap<String, String>>();
	public AdapterForEditCollectedList(Context context,ArrayList<HashMap<String, String>> arraylistContent) {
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
	
		
		View view2 = LayoutInflater.from(parent.getContext()).inflate(R.layout.edit_collected_list_row, null);
		TextView txtDale = (TextView)view2.findViewById(R.id.txtDale);
		TextView txtMemoValue = (TextView)view2.findViewById(R.id.txtMemoValue);
		TextView txtMemoNo = (TextView)view2.findViewById(R.id.txtMemoNo);
		TextView txtCallDate = (TextView)view2.findViewById(R.id.txtCallDate);
		TextView txtCType = (TextView)view2.findViewById(R.id.txtCType);
		ImageView ActionBtn = (ImageView)view2.findViewById(R.id.ActionBtn);
		
	
		
		
		
		
		HashMap<String, String> mapContent = new HashMap<String, String>();
		mapContent = itemListContent.get(position);
		txtDale.setText( mapContent.get("memo_date"));
		txtMemoValue.setText( mapContent.get("memo_value"));
		txtMemoNo.setText( mapContent.get("memo_no"));
		txtCallDate.setText(mapContent.get("payment_amount"));
		final String memo_NO = mapContent.get("memo_no");
		final String type = mapContent.get("inst_type");
		final String _id = mapContent.get("_id");

//		double payment_amount=roundTwoDecimals(Double.parseDouble(mapContent.get("payment_amount")));
		
		if(mapContent.get("inst_type").equalsIgnoreCase("1"))
			txtCType.setText("Cash");
		else
			txtCType.setText("Inst.");
	
		
		
		TextView txtTotalAmount=(TextView)((Activity) context).findViewById(R.id.txtTotal);
		txtTotalAmount.setText("0.0");
		float sum=0;
		for(int i=0;i<itemListContent.size();i++)
		{
			sum=sum+Float.parseFloat(itemListContent.get(i).get("payment_amount"));

			Log.e("item","....."+itemListContent.get(i).get("payment_amount"));
		}
		
		sum=(float) roundTwoDecimals(sum);
		txtTotalAmount.setText(String.valueOf(sum));
		
		ActionBtn.setOnClickListener(new OnClickListener() {
			
			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub
				
				
				Intent idn = new Intent(context, Edit_CreditHistoryPayActivity.class);
				idn.putExtra("_id",_id);
				idn.putExtra("memo_no",memo_NO);
				idn.putExtra("type",type);
				context.startActivity(idn);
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
