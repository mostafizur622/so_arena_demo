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
import com.arena.smc.sales.GiftIssueEditDetailsActivity;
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

public class AdapterForGiftIssueEditList extends BaseAdapter {

	// Declare Variables
	Context context;
	String SO_ID;
	DatabaseHandler db;

	ArrayList<HashMap<String, String>> itemListContent = new ArrayList<HashMap<String, String>>();
	public AdapterForGiftIssueEditList(Context context,ArrayList<HashMap<String, String>> arraylistContent) {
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
	  
		View view2 = LayoutInflater.from(parent.getContext()).inflate(R.layout.gift_issue_edit_row, null);
		
		TextView IssueDatetxt = (TextView)view2.findViewById(R.id.IssueDatetxt);
		TextView OutletNametxt = (TextView)view2.findViewById(R.id.OutletNametxt);
		TextView Markettxt = (TextView)view2.findViewById(R.id.Markettxt);
	
		ImageView ActionBtn = (ImageView)view2.findViewById(R.id.ActionBtn);

		
		
		HashMap<String, String> mapContent = new HashMap<String, String>();
		mapContent = itemListContent.get(position);
		
		
		final String gift_issue_id = mapContent.get("gift_issue_id");
		final String marketName = mapContent.get("marketName");
		final String outletName = mapContent.get("outletName");
		
		IssueDatetxt.setText( mapContent.get("date"));
		Markettxt.setText(marketName);
		OutletNametxt.setText(outletName);

		ActionBtn.setOnClickListener(new OnClickListener() {
			
			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub
								
//				TempData.OutletName =txtOutlet.getText().toString();
				Intent in=new Intent(context,GiftIssueEditDetailsActivity.class);
				in.putExtra("gift_issue_id", gift_issue_id);
				in.putExtra("market", marketName);
				in.putExtra("outlet", outletName);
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
