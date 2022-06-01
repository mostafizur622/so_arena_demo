package com.arena.smc.sales;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;

import com.arena.smc.adaper.AdapterForSoTargets;
import com.arena.smc.util.ParentActivity;

import android.app.Activity;
import android.app.DatePickerDialog;
import android.app.DatePickerDialog.OnDateSetListener;
import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.view.Window;
import android.view.View.OnClickListener;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.SimpleCursorAdapter;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.AdapterView.OnItemSelectedListener;
import android.widget.LinearLayout.LayoutParams;

public class SO_Monthly_Outlet_CoverageTargetActivity extends ParentActivity implements  OnClickListener{
	
	private Button btnBack, btnHome;
	TextView HeaderTitleTv, CodeNoTv;
	SimpleCursorAdapter adapter;
	ListView listViewTarget;
	ArrayList<HashMap<String,String>> dateList=new ArrayList<HashMap<String,String>>();
    ArrayList<String> month=new ArrayList<String>();
    Spinner spMonth;

	    DatabaseHandler db;
	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		requestWindowFeature(Window.FEATURE_NO_TITLE);
		setContentView(R.layout.so_monthly_outlet_coverage_target);
		
		db=new DatabaseHandler(getApplicationContext());
		TextView txtUser=(TextView)findViewById(R.id.txtUser);
		txtUser.setText(getPreference("UserName"));

		
			
		HeaderTitleTv = (TextView)findViewById(R.id.txtTitleName);
		CodeNoTv = (TextView)findViewById(R.id.txtSOCode);
		HeaderTitleTv.setText("Monthly Outlet Coverage");
		CodeNoTv.setText(getPreference("SO"));
		
		initiateButtons(btnBack, R.id.btn_back);
		initiateButtons(btnHome, R.id.btn_home); 
		
		listViewTarget = (ListView)findViewById(R.id.list);
		
		
		DisplayMetrics dm = new DisplayMetrics();
		getWindowManager().getDefaultDisplay().getMetrics(dm);
		int width=dm.widthPixels/15;
		
		
		LinearLayout layout = (LinearLayout)findViewById(R.id.layoutBg);
		LayoutParams params = new LayoutParams(LayoutParams.MATCH_PARENT,LayoutParams.MATCH_PARENT);            
		params.setMargins(width, 0, width, 0); 
		layout.setLayoutParams(params);
		
		
	spMonth=(Spinner)findViewById(R.id.spMonth);
		
		LastThreeMonth();
		for(int i=0;i<dateList.size();i++)
		 month.add(dateList.get(i).get("month"));
		
		
		  ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(this, android.R.layout.simple_spinner_item, month);
	      dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
	      spMonth.setAdapter(dataAdapter);
	   
	      spMonth.setOnItemSelectedListener(new OnItemSelectedListener() {

			@Override
			public void onItemSelected(AdapterView<?> arg0, View arg1,
					int arg2, long arg3) {
				// TODO Auto-generated method stub
				Outlet_Coverage();
			}

			@Override
			public void onNothingSelected(AdapterView<?> arg0) {
				// TODO Auto-generated method stub
				
			}
		});
	
		
	}
	
	private void Outlet_Coverage()
	{
		
		int monthID = Integer.parseInt(dateList.get(spMonth.getSelectedItemPosition()).get("id"))+1;
		Cursor c1 =db.rawQuery("SELECT * FROM so_targets WHERE  month_id="+monthID);
		
		Log.e("------------", "SELECT * FROM so_targets WHERE  month_id="+monthID);
		
		
		
		adapter = new SimpleCursorAdapter(SO_Monthly_Outlet_CoverageTargetActivity.this, R.layout.so_monthly_outlet_coverage_target_row, c1 , new String[]{"target_pharma_oc","achieve_pharma_oc","target_non_pharma_oc","achieve_non_pharma_oc"},
				new int[]{R.id.Phar_T,R.id.Phar_A,R.id.Non_Phar_T,R.id.Non_Phar_A});
		listViewTarget.setAdapter(adapter);
		
		
	}
	
	
	
	
	public void LastThreeMonth()
	{
		int currentMonth = Calendar.getInstance().get(Calendar.MONTH);
		if(currentMonth==0)
		{
			HashMap<String,String> map=new HashMap<String,String>();
			map.put("id", "0");
			map.put("month", theMonth(0));
			dateList.add(map);
			
			HashMap<String,String> map1=new HashMap<String,String>();
			map1.put("id", "11");
			map1.put("month", theMonth(11));
			dateList.add(map1);

			HashMap<String,String> map2=new HashMap<String,String>();
			map2.put("id", "10");
			map2.put("month", theMonth(10));
			dateList.add(map2);
			
		}
		if(currentMonth==1)
		{
			HashMap<String,String> map=new HashMap<String,String>();
			map.put("id", "1");
			map.put("month", theMonth(1));
			dateList.add(map);
			
			HashMap<String,String> map1=new HashMap<String,String>();
			map1.put("id", "0");
			map1.put("month", theMonth(0));
			dateList.add(map1);

			HashMap<String,String> map2=new HashMap<String,String>();
			map2.put("id", "11");
			map2.put("month", theMonth(11));
			dateList.add(map2);
			
		}
		
		if(currentMonth>1)
		{
			for(int i=0;i<3;i++)
			{
				int currentMonth1 = Calendar.getInstance().get(Calendar.MONTH)-i;
				HashMap<String,String> map=new HashMap<String,String>();
				map.put("id", ""+currentMonth1);
				map.put("month", theMonth(currentMonth1));
				dateList.add(map);

			}
		}
		
		
	}
	
	
	public static String theMonth(int month){
	    String[] monthNames = {"January", "February", "March", "April", "May", "June", "July", "August", "September", "October", "November", "December"};
	    return monthNames[month];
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

			Intent idd = new Intent(SO_Monthly_Outlet_CoverageTargetActivity.this, SO_Target_ListActivity.class);
			startActivity(idd);
			finish();
		}

		else if(v.getId()==R.id.btn_home){ 
			Intent intent = new Intent(SO_Monthly_Outlet_CoverageTargetActivity.this, MainActivity.class);
			startActivity(intent);
			finish();  
		}
		 
		       

	}

	
	@Override
	public boolean onKeyDown(int keyCode, KeyEvent event) {
		// TODO Auto-generated method stub
		if(keyCode==KeyEvent.KEYCODE_BACK)
		{
			Intent idd = new Intent(SO_Monthly_Outlet_CoverageTargetActivity.this, SO_Target_ListActivity.class);
			startActivity(idd);
			finish();
			return true;
		}
		return super.onKeyDown(keyCode, event);

	}

	
	
}
