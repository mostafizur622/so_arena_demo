package com.arena.smc.sales;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;

import android.app.DatePickerDialog;
import android.app.Dialog;
import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.view.Window;
import android.view.View.OnClickListener;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.LinearLayout.LayoutParams;

import com.arena.smc.adaper.AdapterForDoctorRegi;
import com.arena.smc.adaper.AdapterForDoctorVisit;
import com.arena.smc.util.ParentActivity;

public class Docor_Visit_History  extends ParentActivity implements  OnClickListener{
	
	ArrayList<HashMap<String, String>> Data;
	
	private Button btnBack, btnHome;
	private Button FromDateEd,ToDateEd;

	TextView HeaderTitleTv, CodeNoTv;
	
	ListView listView;
	 AdapterForDoctorVisit adapter;
	 static final int DATE_PICKER_ID1 = 1111; 
	 static final int DATE_PICKER_ID2 = 2222; 
	 DatabaseHandler db;
	 Calendar calendar;
	 private int year1;
	 private int month1;
	 private int day1;
	 private int year2;
	 private int month2;
	 private int day2;
	 private String day="",month="";
	 
	@Override 
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		requestWindowFeature(Window.FEATURE_NO_TITLE);
		setContentView(R.layout.doctor_visit_history);
		
		db=new DatabaseHandler(this);
		TextView txtUser=(TextView)findViewById(R.id.txtUser);
		txtUser.setText(getPreference("UserName"));

		DisplayMetrics dm = new DisplayMetrics();
		getWindowManager().getDefaultDisplay().getMetrics(dm);
		int width=dm.widthPixels/15;
		
		
		LinearLayout layout = (LinearLayout)findViewById(R.id.layoutListview);
		LayoutParams params = new LayoutParams(LayoutParams.MATCH_PARENT,LayoutParams.MATCH_PARENT);            
		params.setMargins(width, 0, width, 0); 
		layout.setLayoutParams(params);
		
		HeaderTitleTv = (TextView)findViewById(R.id.txtTitleName);
		CodeNoTv = (TextView)findViewById(R.id.txtSOCode);
		HeaderTitleTv.setText("Doctor Visit History");
		CodeNoTv.setText(getPreference("SO"));

		initiateButtons(btnBack, R.id.btn_back);
		initiateButtons(btnHome, R.id.btn_home); 

		}
	private void getDoctorVisiteHistory(String fromdata,String todate) {
		Cursor c = db.rawQuery("SELECT dv.date, dv.place_of_visit, dv.night_halting, dv.visit_id, dv.clinic_name, t.territory_name, dr.doctor_name, t.thana_name, m.market_name,o.outlet_name FROM doctor_visit dv " +
				"LEFT JOIN territory t ON (dv.territory_id = t.territory_id) " +
				"LEFT JOIN doctor_registration dr ON (dv.doctor_id = dr.doctor_id) " +
				"LEFT JOIN thana t ON (dv.thana_id = t.thana_id)" +
				"LEFT JOIN markets m ON (dv.market_id = m.market_id)" +
				"LEFT JOIN outlets o ON (dv.pharmacy_id = o.outlet_id) WHERE dv.date>='"+fromdata+"' AND dv.date<='"+todate+"'");
		
		Log.e("------------", "SELECT dv.date, dv.place_of_visit, dv.night_halting, dv.visit_id, dv.clinic_name, t.territory_name, dr.doctor_name, m.market_name,o.outlet_name FROM doctor_visit dv " +
				"LEFT JOIN territory t ON (dv.territory_id = t.territory_id) " +
				"LEFT JOIN doctor_registration dr ON (dv.doctor_id = dr.doctor_id) " +
				"LEFT JOIN thana t ON (dv.thana_id = t.thana_id)" +
				"LEFT JOIN markets m ON (dv.market_id = m.market_id)" +
				"LEFT JOIN outlets o ON (dv.pharmacy_id = o.outlet_id) WHERE dv.date>='"+fromdata+"' AND dv.date<='"+todate+"'");
		Data=new ArrayList<HashMap<String, String>>();
		if (c != null) {
			if (c.moveToFirst()) {
				
				do {
					
					String date = c.getString(c.getColumnIndex("date"));
					String place_of_visit = c.getString(c.getColumnIndex("place_of_visit"));
					String territory_name = c.getString(c.getColumnIndex("territory_name"));
					String visit_id = c.getString(c.getColumnIndex("visit_id"));
					
					
					String night_halting = c.getString(c.getColumnIndex("night_halting"));
					String clinic_name = c.getString(c.getColumnIndex("clinic_name"));
					String doctor_name = c.getString(c.getColumnIndex("doctor_name"));
					String thana_name = c.getString(c.getColumnIndex("thana_name"));
					String market_name = c.getString(c.getColumnIndex("market_name"));
					String outlet_name = c.getString(c.getColumnIndex("outlet_name"));
					
					Log.e("--------------", "night_halting  "+night_halting);
					Log.e("--------------", "clinic_name  "+clinic_name);
					Log.e("--------------", "doctor_name  "+doctor_name);
					Log.e("--------------", "thana_name  "+thana_name);
					Log.e("--------------", "market_name  "+market_name);
					Log.e("--------------", "outlet_name  "+outlet_name);
					
										
					
					HashMap<String, String> map= new HashMap<String, String>();
                    map.put("Visit_Date", DateFormatedConverter(date));
                    map.put("Base_station",territory_name);
                    map.put("Visit_place", place_of_visit);
                    map.put("visit_id", visit_id);
                    map.put("night_halting", night_halting);
                    map.put("clinic_name", clinic_name);
                    map.put("doctor_name", doctor_name);
                    map.put("thana_name", thana_name);
                    map.put("market_name", market_name);
                    map.put("outlet_name",outlet_name);
                   Data.add(map);
				} while (c.moveToNext());
			}
			
			    listView=(ListView)findViewById(R.id.listView);
			    adapter=new AdapterForDoctorVisit(this,Data);
			    listView.setAdapter(adapter);
		}
	}
	@Override
	public boolean onKeyDown(int keyCode, KeyEvent event) {
		// TODO Auto-generated method stub
		if(keyCode==KeyEvent.KEYCODE_BACK)
		{
			Intent idd = new Intent(Docor_Visit_History.this, Doctor_Visit.class);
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
		FromDateEd=(Button)findViewById(R.id.FromDateEd);
		FromDateEd.setOnClickListener(this);
		ToDateEd=(Button)findViewById(R.id.ToDateEd);
		ToDateEd.setOnClickListener(this);
		
		FromDateEd.setText(InitCalendar(-7));
		ToDateEd.setText(InitCalendar(0));
		getDoctorVisiteHistory(FromDateEd.getText().toString().trim(), ToDateEd.getText().toString().trim());
		
	}

	@Override
	public void onClick(View view) {
		switch (view.getId()) {
		case R.id.btn_back:
			Intent idd = new Intent(Docor_Visit_History.this, Doctor_Visit.class);
			startActivity(idd);
			finish();
			break;
			
		case R.id.btn_home:
			Intent intent = new Intent(Docor_Visit_History.this, MainActivity.class);
			startActivity(intent);
			finish();  
			break;
		case R.id.FromDateEd:
			 showDialog(DATE_PICKER_ID1);
			break;
		case R.id.ToDateEd:
			showDialog(DATE_PICKER_ID2);
			break;
		default:
			break;
		}

	}
	
	private String InitCalendar(int dayoff){
		calendar = Calendar.getInstance();
		calendar.add(Calendar.DAY_OF_YEAR, dayoff);
		year1  = calendar.get(Calendar.YEAR);
        month1 = calendar.get(Calendar.MONTH);
        day1   = calendar.get(Calendar.DAY_OF_MONTH);
        
       
        if(day1<10)
        day="0"+String.valueOf(day1);
        else
        day=String.valueOf(day1);	
        if(month1+1<10)
        	month="0"+String.valueOf(calendar.get(Calendar.MONTH)+1);
        else
        month=String.valueOf(calendar.get(Calendar.MONTH)+1);
        
        return new StringBuilder().append(year1)
        .append("-").append(month).append("-").append(day)
        .append("").toString();
	}
	
	 @Override
	    protected Dialog onCreateDialog(int id) {
	       
		      if(id==DATE_PICKER_ID1)
		      return new DatePickerDialog(this, pickerListener1, year1, month1,day1);
		      if(id==DATE_PICKER_ID2)
		      return  new DatePickerDialog(this, pickerListener2, year1, month1,day1);
		      return null;
	    }
	 
	 private DatePickerDialog.OnDateSetListener pickerListener1 = new DatePickerDialog.OnDateSetListener() {
		 
	        // when dialog box is closed, below method will be called.
	        @Override
	        public void onDateSet(DatePicker view, int selectedYear,
	                int selectedMonth, int selectedDay) {
	            year1  = selectedYear;
	            month1 = selectedMonth;
	            day1  = selectedDay;
	            
	            String day="",month="";
	            if(day1<10)
	            day="0"+String.valueOf(day1);
	            else
	            day=String.valueOf(day1);	
	            if(month1+1<10)
	            	month="0"+String.valueOf(month1+1);
	            else
	            month=String.valueOf(month1+1);
	            Log.e("day","Day"+ String.valueOf(day));
	            Log.e("month", String.valueOf(month));

	            FromDateEd.setText(new StringBuilder().append(year1 )
	                    .append("-").append(month).append("-").append(day)
	                    .append(""));
	            getDoctorVisiteHistory(FromDateEd.getText().toString().trim(), ToDateEd.getText().toString().trim());
	           }
	        
	        };

	 
	    private DatePickerDialog.OnDateSetListener pickerListener2 = new DatePickerDialog.OnDateSetListener() {
	 
	        // when dialog box is closed, below method will be called.
	        @Override
	        public void onDateSet(DatePicker view, int selectedYear,
	                int selectedMonth, int selectedDay) {
	             
	            year2  = selectedYear;
	            month2 = selectedMonth;
	            day2   = selectedDay;
	            
	            String day="",month="";
	            if(day2<10)
	            day="0"+String.valueOf(day2);
	            else
	            day=String.valueOf(day2);	
	            if(month2+1<10)
	            	month="0"+String.valueOf(month2+1);
	            else
	            month=String.valueOf(month2+1);
	            Log.e("day","Day"+ String.valueOf(day));
	            Log.e("month", String.valueOf(month));

	            ToDateEd.setText(new StringBuilder().append(year2 )
	                    .append("-").append(month).append("-").append(day)
	                    .append(""));
	            getDoctorVisiteHistory(FromDateEd.getText().toString().trim(), ToDateEd.getText().toString().trim());
	           }
	        };
}
