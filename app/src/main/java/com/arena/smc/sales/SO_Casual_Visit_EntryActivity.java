package com.arena.smc.sales;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;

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
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.AdapterView.OnItemSelectedListener;
import android.widget.LinearLayout.LayoutParams;
import android.widget.Spinner;
import android.widget.Toast;

public class SO_Casual_Visit_EntryActivity extends ParentActivity implements OnClickListener{
	
	Button buttonSave;
	Spinner ThanaSp, MarketSp;
	EditText VisitDayEd;
	
	
	ArrayList<String> ThanaID=new ArrayList<String>();
	ArrayList<String> ThanaName=new ArrayList<String>();
	String _ThanaID;

	
	ArrayList<String> MarketID=new ArrayList<String>();
	ArrayList<String> MarketName=new ArrayList<String>();
	String _MarketID;
	
	
	
	
	private Button btnBack, btnHome;
	TextView HeaderTitleTv, CodeNoTv;
	
	Button DateBtn;
	
	 private DatePickerDialog DatePickerDialog;
	 private SimpleDateFormat dateFormatter;
	 
	 DatabaseHandler db;
	    

	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		requestWindowFeature(Window.FEATURE_NO_TITLE);
		setContentView(R.layout.so_casual_visit_entry);
		
		db=new DatabaseHandler(this);
		
		TextView txtUser=(TextView)findViewById(R.id.txtUser);
		txtUser.setText(getPreference("UserName"));


		DisplayMetrics dm = new DisplayMetrics();
		getWindowManager().getDefaultDisplay().getMetrics(dm);
		int width=dm.widthPixels/15;
		
		
		LinearLayout layout = (LinearLayout)findViewById(R.id.layoutBg);
		LayoutParams params = new LayoutParams(LayoutParams.MATCH_PARENT,LayoutParams.MATCH_PARENT);            
		params.setMargins(width, width*2, width, 0); 
		layout.setLayoutParams(params);
		
		
		
		TextView MarketTV=(TextView)findViewById(R.id.MarketTV);
		addAsMandetory(MarketTV, "Market:");
		
		
		
		buttonSave = (Button)findViewById(R.id.save_for_casual_visit);
		ThanaSp = (Spinner)findViewById(R.id.spThanaName);
		MarketSp = (Spinner)findViewById(R.id.spMarket);
		DateBtn = (Button)findViewById(R.id.VisitDayDateBtn);
		
		
		HeaderTitleTv = (TextView)findViewById(R.id.txtTitleName);
		CodeNoTv = (TextView)findViewById(R.id.txtSOCode);
		HeaderTitleTv.setText("Out of Plan Visit");
		CodeNoTv.setText(getPreference("SO"));
		
		initiateButtons(btnBack, R.id.btn_back);
		initiateButtons(btnHome, R.id.btn_home); 
		
		
		DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
		Date date = new Date();
		DateBtn.setText(dateFormat.format(date));
//		System.out.println(); //2016/11/16 12:08:43
		
		dateFormatter = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
		setDateTimeField();
//		2016-11-01
		
		ThanaParse();
		
		ThanaSp.setOnItemSelectedListener(new OnItemSelectedListener() {

			@Override
			public void onItemSelected(AdapterView<?> arg0, View arg1,
					int arg2, long arg3) {
				// TODO Auto-generated method stub

				 _ThanaID = ThanaID.get(arg2);
				String name = ThanaName.get(arg2);
				MarketParse(_ThanaID);
				Log.e("****************", "&&&&&&&&&&&&&&&&&&&&&&"+_ThanaID+"     "+name);
				if(!ThanaID.equals("00"))
				{

				}

			}

			@Override
			public void onNothingSelected(AdapterView<?> arg0) {
				// TODO Auto-generated method stub

			}
		});
		
		MarketSp.setOnItemSelectedListener(new OnItemSelectedListener() {
			
			@Override
			public void onItemSelected(AdapterView<?> arg0, View arg1,
					int arg2, long arg3) {
				// TODO Auto-generated method stub
				
				 _MarketID = MarketID.get(arg2);
				String Market_name = MarketName.get(arg2);
				
				Log.e("****************", "&&&&&&&&&&&&&&&&&&&&&&_Market  "+_MarketID+"     "+Market_name);
				
				
				if(!_MarketID.equals("00"))
				{
					
				}
				
			}
			
			@Override
			public void onNothingSelected(AdapterView<?> arg0) {
				// TODO Auto-generated method stub
				
			}
		});
		
		
		
		
	
			
		
		buttonSave.setOnClickListener(new OnClickListener() {
			
			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub
				
				if(DateBtn.getText().toString().equals(""))
				{
					Toast.makeText(SO_Casual_Visit_EntryActivity.this, "Enter Date", Toast.LENGTH_LONG).show();
				}
				else if(MarketSp.getSelectedItem().toString().equals("Select Market"))
				{
					Toast.makeText(getApplicationContext(), "Select Market", Toast.LENGTH_LONG).show();
				}
				else
				{
					
					
					HashMap<String,String> map=new HashMap<String,String>();
					map.put("visit_plan_id", "");
					map.put("visit_plan_date", DateBtn.getText().toString());
					map.put("market_id", _MarketID);
					map.put("so_id",getPreference("SO") );
					map.put("description","" );
					map.put("isPushed","0");
					map.put("updated_at","" );
					db.InsertTable(map, "visit_plans");

					Toast.makeText(getApplicationContext(), "Save Successfully", Toast.LENGTH_LONG).show();
					Intent idn = new Intent(SO_Casual_Visit_EntryActivity.this, SO_VisitPlanActivity.class);
					startActivity(idn);
					finish();
				}
				
				
				
				
			}
		});
	}
	
	public void initiateButtons(Button btn, int id)
	{ 
		btn = (Button) findViewById(id);
		btn.setOnClickListener((OnClickListener) this);  
	}
	
	private void ThanaParse()
	{
		Cursor c = db.rawQuery("SELECT * FROM thana ORDER BY thana_name COLLATE NOCASE ASC");
		if (c != null) {
			if (c.moveToFirst()) {
				do {

					String Thana_Id = c.getString(c.getColumnIndex("thana_id"));
					String Thana_Name = c.getString(c.getColumnIndex("thana_name"));
									
					ThanaID.add(Thana_Id);
					ThanaName.add(Thana_Name);

				} while (c.moveToNext());
			}
			
			ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(SO_Casual_Visit_EntryActivity.this,R.layout.spinner_text, ThanaName);
			dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
			ThanaSp.setAdapter(dataAdapter);
			
		}
		
	}
	
	private void MarketParse(String Thana_ID)
	{
		MarketID.clear();
		MarketName.clear();
		
		MarketID.add("00");
		MarketName.add("Select Market");
		
		Cursor c = db.rawQuery("SELECT * FROM markets where thana_id="+"'"+Thana_ID+"' and isDeactivated='0' ORDER BY market_name COLLATE NOCASE ASC");
		if (c != null) {
			if (c.moveToFirst()) {
				do {
					
					String Market_Id = c.getString(c.getColumnIndex("market_id"));
					String Market_Name = c.getString(c.getColumnIndex("market_name"));
					
					MarketID.add(Market_Id);
					MarketName.add(Market_Name);
					
				} while (c.moveToNext());
			}
			
			ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(SO_Casual_Visit_EntryActivity.this,R.layout.spinner_text, MarketName);
			dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
			MarketSp.setAdapter(dataAdapter);
		}
		
	}
	
	
	
	
	
	
	@Override
	public boolean onKeyDown(int keyCode, KeyEvent event) {
		// TODO Auto-generated method stub
		if(keyCode==KeyEvent.KEYCODE_BACK)
		{
			Intent idd = new Intent(SO_Casual_Visit_EntryActivity.this, SO_VisitPlanActivity.class);
			startActivity(idd);
			finish();
			return true;
		}
		return super.onKeyDown(keyCode, event);

	}

	@Override
	public void onClick(View v) {
		// TODO Auto-generated method stub
		if(v.getId()==R.id.btn_back)
		{

			Intent idd = new Intent(SO_Casual_Visit_EntryActivity.this, SO_VisitPlanActivity.class);
			startActivity(idd);
			finish();
		}

		else if(v.getId()==R.id.btn_home){ 
			Intent intent = new Intent(SO_Casual_Visit_EntryActivity.this, MainActivity.class);
			startActivity(intent);
			finish();  
		}
		
		if(v == DateBtn) {
            DatePickerDialog.show();
        }  
	}

	
	 private void setDateTimeField() {
		 DateBtn.setOnClickListener(this);
	     
	        
	        Calendar newCalendar = Calendar.getInstance();
	        DatePickerDialog = new DatePickerDialog(this, new OnDateSetListener() {
	 
	            public void onDateSet(DatePicker view, int year, int monthOfYear, int dayOfMonth) {
	                Calendar newDate = Calendar.getInstance();
	                newDate.set(year, monthOfYear, dayOfMonth);
	                DateBtn.setText(dateFormatter.format(newDate.getTime()));
	            }
	 
	        },newCalendar.get(Calendar.YEAR), newCalendar.get(Calendar.MONTH), newCalendar.get(Calendar.DAY_OF_MONTH));
	        
	      
	 }
}
