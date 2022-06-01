package com.arena.smc.sales;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;

import com.arena.smc.adaper.AdapterForCollectedList;
import com.arena.smc.adaper.AdapterForMarketList;
import com.arena.smc.util.ParentActivity;

import android.os.Bundle;
import android.app.Activity;
import android.app.DatePickerDialog;
import android.app.DatePickerDialog.OnDateSetListener;
import android.content.Intent;
import android.database.Cursor;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.KeyEvent;
import android.view.Menu;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.Window;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.SimpleCursorAdapter;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.AdapterView.OnItemSelectedListener;
import android.widget.LinearLayout.LayoutParams;

public class MarketListActivity extends ParentActivity implements  OnClickListener{
	
	
	Spinner ThanaSp, MarketSp;
	
	
	
	ArrayList<String> ThanaID=new ArrayList<String>();
	ArrayList<String> ThanaName=new ArrayList<String>();
	String _ThanaID;

	
	/*ArrayList<String> MarketID=new ArrayList<String>();
	ArrayList<String> MarketName=new ArrayList<String>();
	String _MarketID;*/
	
	
	
	
	Button buttonLogin;
	ArrayList<HashMap<String, String>> ItemListFromDB = new ArrayList<HashMap<String, String>>();
	ListView list;
	private Button btnBack, btnHome;
	TextView HeaderTitleTv, CodeNoTv;
	DatabaseHandler db;
   ArrayList<String> MarketName=new ArrayList<String>();
   AdapterForMarketList adapter;
	
	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		requestWindowFeature(Window.FEATURE_NO_TITLE);
		setContentView(R.layout.common_edit_list);
		
		db=new DatabaseHandler(this);
		TextView txtUser=(TextView)findViewById(R.id.txtUser);
		txtUser.setText(getPreference("UserName"));


		DisplayMetrics dm = new DisplayMetrics();
		getWindowManager().getDefaultDisplay().getMetrics(dm);
		int width=dm.widthPixels/15;
		
		
		LinearLayout layout = (LinearLayout)findViewById(R.id.layoutBg);
		LayoutParams params = new LayoutParams(LayoutParams.MATCH_PARENT,LayoutParams.MATCH_PARENT);            
		params.setMargins(width, 0, width, 0); 
		layout.setLayoutParams(params);
		
		    HeaderTitleTv = (TextView)findViewById(R.id.txtTitleName);
			CodeNoTv = (TextView)findViewById(R.id.txtSOCode);
			HeaderTitleTv.setText("Market List");
			CodeNoTv.setText(getPreference("FiscalYearID"));
			initiateButtons(btnBack, R.id.btn_back);
			initiateButtons(btnHome, R.id.btn_home); 
		   
		    list = (ListView)findViewById(R.id.list);
		    
		    ThanaSp = (Spinner)findViewById(R.id.spThana);
			
		    ThanaParse();
		    
		
	
			ThanaSp.setOnItemSelectedListener(new OnItemSelectedListener() {

				@Override
				public void onItemSelected(AdapterView<?> arg0, View arg1,
						int arg2, long arg3) {
					// TODO Auto-generated method stub

					 _ThanaID = ThanaID.get(arg2);
					
					 DataShow(_ThanaID);
					

				}

				@Override
				public void onNothingSelected(AdapterView<?> arg0) {
					// TODO Auto-generated method stub

				}
			});

	
	}
	
	public void DataShow(String ThanaID)
	{
		ItemListFromDB.clear();
		list = (ListView)findViewById(R.id.list);
		
		 Cursor c =db.rawQuery("SELECT * FROM markets where thana_id='"+ThanaID+"' ORDER BY market_name COLLATE NOCASE ASC");

	
	        if(c!=null)
	           {
	        	   if(c.moveToFirst())
	        	   {
	        		   do{
	        			   HashMap<String,String> map=new HashMap<String,String>();
	        			   map.put("market_id",c.getString(c.getColumnIndex("market_id")));
	        			   map.put("market_name",c.getString(c.getColumnIndex("market_name")));
	        			  
	        			   
	        			   ItemListFromDB.add(map);
	        			   MarketName.add(c.getString(c.getColumnIndex("market_name")));
	        			 
	        			   
	        		   }while(c.moveToNext());
	        	   }
	           }
	      
			 
	        adapter=new AdapterForMarketList(MarketListActivity.this, ItemListFromDB);
	        list.setAdapter(adapter);
		 
	}
	
	
	private void ThanaParse()
	{
		ThanaID.clear();
		ThanaName.clear();
		Cursor c = db.rawQuery("SELECT * FROM thana");
		if (c != null) {
			if (c.moveToFirst()) {
				do {

					String Thana_Id = c.getString(c.getColumnIndex("thana_id"));
					String Thana_Name = c.getString(c.getColumnIndex("thana_name"));
									
					ThanaID.add(Thana_Id);
					ThanaName.add(Thana_Name);

				} while (c.moveToNext());
			}
			
			ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(MarketListActivity.this,R.layout.spinner_text, ThanaName);
			dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
			ThanaSp.setAdapter(dataAdapter);

			
		}
		
	}

	@Override
	public boolean onCreateOptionsMenu(Menu menu) {
		// Inflate the menu; this adds items to the action bar if it is present.
		getMenuInflater().inflate(R.menu.main, menu);
		return true;
	}

	@Override
	public boolean onKeyDown(int keyCode, KeyEvent event) {
		// TODO Auto-generated method stub
		if(keyCode==KeyEvent.KEYCODE_BACK)
		{
			Intent idd = new Intent(MarketListActivity.this, SO_AccountEditAllActivity.class);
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
	
	@Override
	public void onClick(View v) {
		// TODO Auto-generated method stub
		if(v.getId()==R.id.btn_back)
		{

			Intent idd = new Intent(MarketListActivity.this, SO_AccountEditAllActivity.class);
			startActivity(idd);
			finish();
		}

		else if(v.getId()==R.id.btn_home){ 
			Intent intent = new Intent(MarketListActivity.this, MainActivity.class);
			startActivity(intent);
			finish();  
		}
		

	}
	
	
	
}
