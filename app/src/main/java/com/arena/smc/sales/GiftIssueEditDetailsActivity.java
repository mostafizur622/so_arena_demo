package com.arena.smc.sales;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;

import org.json.JSONArray;
import org.json.JSONObject;

import com.arena.smc.adaper.AdapterForClaimListDetails;
import com.arena.smc.adaper.AdapterForClaimListEditDetails;
import com.arena.smc.adaper.AdapterForGiftIssueEditDetails;
import com.arena.smc.adaper.AdapterForProductReceive;
import com.arena.smc.adaper.AdapterForVanStatus;
import com.arena.smc.adaper.GiftIssueAdaper;
import com.arena.smc.adaper.GiftIssueDetailsAdaper111;
import com.arena.smc.util.GetJson;
import com.arena.smc.util.ParentActivity;
import com.arena.smc.util.URL;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.DatePickerDialog;
import android.app.Dialog;
import android.app.ProgressDialog;
import android.app.DatePickerDialog.OnDateSetListener;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.ParseException;
import android.os.AsyncTask;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.Window;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.RelativeLayout;
import android.widget.SimpleCursorAdapter;
import android.widget.TextView;
import android.widget.LinearLayout.LayoutParams;
import android.widget.Toast;

@SuppressLint("NewApi")
public class GiftIssueEditDetailsActivity extends ParentActivity implements OnClickListener{
	
	TextView chalan_no_Tv;
	private Button btnBack, btnHome;
	TextView HeaderTitleTv, CodeNoTv,ClaimDateTxt,StatusTxt, ClaimIDTxt;
	
	ListView listViewMiniStore;
	SimpleCursorAdapter adapter;

	 String isProccesed="";
	    
	 String response="";
	 
	 GiftIssueDetailsAdaper111 adapter1;
	 DatabaseHandler db;
	 String outlet,market,gift_issue_id;
	 
	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		requestWindowFeature(Window.FEATURE_NO_TITLE);
		setContentView(R.layout.gift_issue_edit_details);
		
		db=new DatabaseHandler(this);
		
		TextView txtUser=(TextView)findViewById(R.id.txtUser);
		txtUser.setText(getPreference("UserName"));

		
		
		
		Bundle b = getIntent().getExtras();
		gift_issue_id = b.getString("gift_issue_id");
		outlet = b.getString("outlet");
		market = b.getString("market");
		
	
		listViewMiniStore = (ListView)findViewById(R.id.listMiniStore);
		
		
//		 EditBtn = (Button)findViewById(R.id.edit_button);
		TextView MarketTv = (TextView)findViewById(R.id.MarketTv);
		TextView OutletTv = (TextView)findViewById(R.id.OutletTv);
		
		MarketTv.setText(market);
		OutletTv.setText(outlet);
	
			
		HeaderTitleTv = (TextView)findViewById(R.id.txtTitleName);
		CodeNoTv = (TextView)findViewById(R.id.txtSOCode);
		HeaderTitleTv.setText("Gift Issue Edit");
		CodeNoTv.setText(getPreference("SO"));
		
		initiateButtons(btnBack, R.id.btn_back);
		initiateButtons(btnHome, R.id.btn_home); 

		DisplayMetrics dm = new DisplayMetrics();
		getWindowManager().getDefaultDisplay().getMetrics(dm);
		int width=dm.widthPixels/22;
		
		
		LinearLayout layout = (LinearLayout)findViewById(R.id.layoutBg);
		LayoutParams params = new LayoutParams(LayoutParams.MATCH_PARENT,LayoutParams.MATCH_PARENT);            
		params.setMargins(width, 0, width, 0); 
		layout.setLayoutParams(params);
		
		

		
		
				

		
		//Cursor c1 =db.rawQuery("SELECT P.product_id, GID.quantity, P.product_name, GID.gift_issue_id FROM gift_issue_details GID INNER JOIN products P ON(P.product_id = GID.product_id) where gift_issue_id='"+gift_issue_id+"'");
		
		
		//First Query
		String productId="";
		String productName="";
		Double productQuantity = 0.0;
		
		ArrayList<HashMap<String,String>> productList=new ArrayList<HashMap<String,String>>();
		Cursor c2 =db.rawQuery("SELECT SS.product_id,P.product_name FROM so_stocks SS LEFT JOIN products P ON(SS.product_id=P.product_id) WHERE SS.product_type_id in(3,2) GROUP BY SS.product_id");
		  if(c2!=null)
		    {
		    	if(c2.moveToFirst())
		    	{
		    		do{
		    			
		    			
		    			productId =c2.getString(0);
		    			productName =c2.getString(1);
		    			
		    		
		    			productQuantity=0.0;
		    			Cursor c1 =db.rawQuery("SELECT quantity FROM gift_issue_details where gift_issue_id='"+gift_issue_id+"' and product_id='"+productId+"'");
		    			 if(c1!=null)
		    			    {
		    			    	if(c1.moveToFirst())
		    			    	{
		    			    		do{
		    			    			
		    			    			
		    			    			
		    			    			productQuantity = c1.getDouble(0);
		    			    			//Log.e("product_id", productId);
		    			    			Log.e("product_quantity", ""+c1.getDouble(0));
		    			    			//Log.e("product_name", productName);
		    			    			//Log.e("gift_issue_id", gift_issue_id);
		    			    			
		    			    		}while(c1.moveToNext());
		    			    	}
		    			    }
		    			 else
		    				 productQuantity=0.0;
		    			 
		    			 
		    				HashMap<String,String> map=new HashMap<String,String>();
			    			
			    			map.put("product_id", productId);		
			    			map.put("quantity", ""+productQuantity);
			    			map.put("product_name", productName);
			    			map.put("gift_issue_id", gift_issue_id);
			    			
			    			Log.e("Product info",map.toString());
		    			 		    			 
		    			 productList.add(map);
		    		}while(c2.moveToNext());
		    	}
		    }
	
//		    adapter1=new AdapterForGiftIssueEditDetails(GiftIssueEgift_issue_idditDetailsActivity.this, productList);
		  Log.e("-------------------", productList.toString());
		 adapter1 = new GiftIssueDetailsAdaper111(this, productList, getPreference("SO"), getPreference("FiscalYearID"));
			listViewMiniStore.setAdapter(adapter1);
		  
		/*  adapter1=new AdapterForGiftIssueEditDetails(GiftIssueEditDetailsActivity.this, productList);
			listViewMiniStore.setAdapter(adapter1);*/
		//Loop 
		 //Second Query 
		//End loop
		
		/*Cursor c1 =db.rawQuery("SELECT SS.product_id,GID.quantity,P.product_name FROM so_stocks SS LEFT JOIN products P ON(SS.product_id=P.product_id) LEFT JOIN gift_issue_details GID ON (GID.product_id = SS.product_id) WHERE SS.product_type_id = '3' AND GID.gift_issue_id='"+gift_issue_id+"' GROUP BY SS.product_id");
		Log.e("GIFT ITEM EDIT QUERY","SELECT SS.product_id,GID.quantity,P.product_name FROM so_stocks SS LEFT JOIN products P ON(SS.product_id=P.product_id) LEFT JOIN gift_issue_details GID ON (GID.product_id = SS.product_id) WHERE SS.product_type_id = '3' AND GID.gift_issue_id='"+gift_issue_id+"' GROUP BY SS.product_id");
		
//		ArrayList<HashMap<String,String>> productList=new ArrayList<HashMap<String,String>>();
	    if(c1!=null)
	    {
	    	if(c1.moveToFirst())
	    	{
	    		do{
	    			
	    			HashMap<String,String> map=new HashMap<String,String>();
	    			map.put("product_id", c1.getString(0));
	    			map.put("product_quantity", c1.getString(1));
	    			map.put("product_name", c1.getString(2));
	    			map.put("gift_issue_id", gift_issue_id);
    			   
    			 
 			
	    			
	    			Log.e("product_id", c1.getString(0));
	    			Log.e("product_quantity", c1.getString(1));
	    			Log.e("product_name", c1.getString(2));
	    			Log.e("gift_issue_id", gift_issue_id);
	    	
	    			
	    		
		
	    			productList.add(map);
  		}while(c1.moveToNext());
	    	}
	    }
		
	    adapter1=new AdapterForGiftIssueEditDetails(GiftIssueEditDetailsActivity.this, productList);
		listViewMiniStore.setAdapter(adapter1);*/
	
	
	}
	



	   public final boolean isInternetOn() {
	    	ConnectivityManager connec =  (ConnectivityManager)getSystemService(Context.CONNECTIVITY_SERVICE); 
	    	if ( connec.getNetworkInfo(0).getState() == NetworkInfo.State.CONNECTED ||
	    	connec.getNetworkInfo(0).getState() == NetworkInfo.State.CONNECTING ||
	    	connec.getNetworkInfo(1).getState() == NetworkInfo.State.CONNECTING ||
	    	connec.getNetworkInfo(1).getState() == NetworkInfo.State.CONNECTED ) {
	    	 
	    	return true;
	    	} else if ( connec.getNetworkInfo(0).getState() == NetworkInfo.State.DISCONNECTED ||  connec.getNetworkInfo(1).getState() == NetworkInfo.State.DISCONNECTED  ) {
	    	 
	    	return false;
	    	}
	    	return false; 
	    }

	
	@Override
	public boolean onKeyDown(int keyCode, KeyEvent event) {
		// TODO Auto-generated method stub
		if(keyCode==KeyEvent.KEYCODE_BACK)
		{
			Intent idd = new Intent(GiftIssueEditDetailsActivity.this, GiftIssueEditListActivity.class);
			startActivity(idd);
			finish();
			return true;
		}
		return super.onKeyDown(keyCode, event);

	}
	
	
	public void initiateButtons(Button btn, int id)
	{ 
		btn = (Button) findViewById(id);
		btn.setOnClickListener((OnClickListener) this);  
	}

	@SuppressLint("NewApi")
	@Override
	public void onClick(View v) {
		// TODO Auto-generated method stub
		
		if(v.getId()==R.id.btn_back)
		{

			Intent idd = new Intent(GiftIssueEditDetailsActivity.this, GiftIssueEditListActivity.class);
			startActivity(idd);
			finish();
		}

		else if(v.getId()==R.id.btn_home){ 
			Intent intent = new Intent(GiftIssueEditDetailsActivity.this, MainActivity.class);
			startActivity(intent);
			finish();  
		}
		
	}


	
	
}
