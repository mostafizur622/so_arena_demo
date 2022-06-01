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
import com.arena.smc.adaper.AdapterForMemoDraftList;
import com.arena.smc.util.ParentActivity;
import com.arena.smc.util.TempData;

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

public class DraftMemosListActivity extends ParentActivity implements  OnClickListener{
	
	
	
	
	
	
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
   ArrayList<String> OutletName=new ArrayList<String>();
   AdapterForMemoDraftList adapter;
	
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
		
		LinearLayout layThanaSpinner12 = (LinearLayout)findViewById(R.id.layThanaSpinner12);
		layThanaSpinner12.setVisibility(View.GONE);
		
		    HeaderTitleTv = (TextView)findViewById(R.id.txtTitleName);
			CodeNoTv = (TextView)findViewById(R.id.txtSOCode);
			HeaderTitleTv.setText("Memos Draft");
			CodeNoTv.setText(getPreference("FiscalYearID"));
			initiateButtons(btnBack, R.id.btn_back);
			initiateButtons(btnHome, R.id.btn_home); 
		   
		    list = (ListView)findViewById(R.id.list);
		    
		 
		    DataShow();
		
	
		

	
	}
	
	public void DataShow()
	{
		ItemListFromDB.clear();
		list = (ListView)findViewById(R.id.list);
		
		 Cursor c =db.rawQuery("SELECT MD.outlet_id, MD.market_id, O.outlet_name, MD.ngo_ins_id, MD.project_id FROM memos_draft MD LEFT JOIN outlets O ON (MD.outlet_id = O.outlet_id) where MD.isPushed='0' ORDER BY O.outlet_name ASC");

	
	        if(c!=null)
	           {
	        	   if(c.moveToFirst())
	        	   {
	        		   do{
	        			   HashMap<String,String> map=new HashMap<String,String>();
	        			   map.put("outlet_id",c.getString(0));
	        			   map.put("market_id",c.getString(1));
	        			   map.put("outlet_name",c.getString(2));
	        			   map.put("ngo_ins_id",c.getString(3));
	        			   map.put("project_id",c.getString(4));
	        			  
	        			   
	        			   ItemListFromDB.add(map);
	        			   OutletName.add(c.getString(2));
	        			 
	        			   
	        		   }while(c.moveToNext());
	        	   }
	           }
	      
			 
	        adapter=new AdapterForMemoDraftList(DraftMemosListActivity.this, ItemListFromDB);
	        list.setAdapter(adapter);
		 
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
			Intent idd = new Intent(DraftMemosListActivity.this, SO_AccountEditAllActivity.class);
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

			Intent idd = new Intent(DraftMemosListActivity.this, SO_AccountEditAllActivity.class);
			startActivity(idd);
			finish();
		}

		else if(v.getId()==R.id.btn_home){ 
			Intent intent = new Intent(DraftMemosListActivity.this, MainActivity.class);
			startActivity(intent);
			finish();  
		}
		

	}
	
	
	
}
