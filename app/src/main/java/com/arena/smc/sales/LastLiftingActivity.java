package com.arena.smc.sales;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Locale;

import com.arena.smc.adaper.AdapterForLastLifting;
import com.arena.smc.util.ParentActivity;

import android.os.Bundle;
import android.app.Activity;
import android.app.DatePickerDialog;
import android.app.Dialog;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.KeyEvent;
import android.view.Menu;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.Window;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.LinearLayout.LayoutParams;
import android.widget.ListView;
import android.widget.TextView;

public class LastLiftingActivity extends ParentActivity implements  OnClickListener{
	
	Button GoBtn;
	EditText FromDateEd, ToDateEd;
	TextView LastLiftDateTv,MemoNoTv;
	
	private Button btnBack, btnHome,btnFromDate,btnTodate;
	TextView HeaderTitleTv, CodeNoTv;
	 static final int DATE_PICKER_ID1 = 1111; 
	 static final int DATE_PICKER_ID2 = 2222; 

	 private int year1;
	 private int month1;
	 private int day1;
	 private int year2;
	 private int month2;
	 private int day2;
     public static SQLiteDatabase myDB;
     ArrayList<HashMap<String, String>> Data=new   ArrayList<HashMap<String, String>>();

     AdapterForLastLifting adapter;
     ListView list;
     @Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		requestWindowFeature(Window.FEATURE_NO_TITLE);
		setContentView(R.layout.last_lifting);
		
		myDB =  this.openOrCreateDatabase("SMC_SALES_db", SQLiteDatabase.CREATE_IF_NECESSARY, null);
		myDB.setVersion(1);
		myDB.setLocale(Locale.getDefault());

		DisplayMetrics dm = new DisplayMetrics();
		getWindowManager().getDefaultDisplay().getMetrics(dm);
		int width=dm.widthPixels/15;
		int TopMargin=dm.widthPixels/15;
		
		
		LinearLayout layout = (LinearLayout)findViewById(R.id.layoutBg);
		LayoutParams params = new LayoutParams(LayoutParams.MATCH_PARENT,LayoutParams.MATCH_PARENT);            
		params.setMargins(width, 0, width, 0); 
		layout.setLayoutParams(params);
		
		
		TextView txtUser=(TextView)findViewById(R.id.txtUser);
		txtUser.setText(getPreference("UserName"));

		
		LastLiftDateTv = (TextView)findViewById(R.id.LastLiftDateTv);
		MemoNoTv = (TextView)findViewById(R.id.MemoNoTv);
		list=(ListView)findViewById(R.id.list);
		HeaderTitleTv = (TextView)findViewById(R.id.txtTitleName);
		CodeNoTv = (TextView)findViewById(R.id.txtSOCode);
		HeaderTitleTv.setText("View Last Memo");
		CodeNoTv.setText(getPreference("SO"));
		initiateButtons(btnBack, R.id.btn_back);
		initiateButtons(btnHome, R.id.btn_home); 
		DateUpdate();
		
		
		
		Cursor cursor=myDB.rawQuery("SELECT *FROM lastlifting WHERE  so_id=10 AND outlet_id=100", null);
	    try {
             Data.clear();
            if (cursor.moveToLast()) {
                do {
                	Log.e("CURSOR",cursor.getString(1));
                	LastLiftDateTv.setText(cursor.getString(1));
                	MemoNoTv.setText(cursor.getString(7));
                	HashMap<String, String> map=new HashMap<String,String>();
                	map.put("Product", cursor.getString(4));
                	map.put("Quantity", cursor.getString(5));
                	map.put("Amount", cursor.getString(6));
                	Data.add(map);
              } while (cursor.moveToNext());
          
                adapter=new AdapterForLastLifting(LastLiftingActivity.this,Data);
                list.setAdapter(adapter);
            }

        } finally {
            try { cursor.close(); } catch (Exception ignore) {}
        }
	
	   
	    
	    GoBtn.setOnClickListener(new OnClickListener() {
			
			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub
			  String FromDate=btnFromDate.getText().toString().replace('.', '-');
			  String EndDate=btnTodate.getText().toString().replace('.', '-');	
			 String query="SELECT *FROM lastlifting WHERE lifting_date BETWEEN "+"'"+FromDate+"'"+" AND "+"'"+EndDate+"'";
			  Cursor cursor=myDB.rawQuery(query, null);
				 Log.e("FromDate:", FromDate);
				 Log.e("EndDate:", EndDate);

			  Log.e("Query:", query);
				try {
		           Data.clear();
		            if (cursor.moveToFirst()) {
		                do {
		                	Log.e("CURSOR",cursor.getString(1));
		                	LastLiftDateTv.setText(cursor.getString(1));
		                	MemoNoTv.setText(cursor.getString(7));
		                	HashMap<String, String> map=new HashMap<String,String>();
		                	map.put("Product", cursor.getString(4));
		                	map.put("Quantity", cursor.getString(5));
		                	map.put("Amount", cursor.getString(6));
		                	Data.add(map);
		              } while (cursor.moveToNext());
		          
		                adapter=new AdapterForLastLifting(LastLiftingActivity.this,Data);
		                list.setAdapter(adapter);
		            }

		        } finally {
		            try { cursor.close(); } catch (Exception ignore) {}
		        }
			

			}
		});
	    
	
	}

	private void DateUpdate() {
		// TODO Auto-generated method stub
		btnFromDate = (Button)findViewById(R.id.FromDateEd);
		btnTodate = (Button)findViewById(R.id.ToDateEd);
	    final Calendar c = Calendar.getInstance();
        year1  = c.get(Calendar.YEAR);
        month1 = c.get(Calendar.MONTH);
        day1   = c.get(Calendar.DAY_OF_MONTH);

   
        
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

        btnFromDate.setText(new StringBuilder().append(year1 )
                .append(".").append(month).append(".").append(day)
                .append(""));

     
        btnTodate.setText(new StringBuilder().append(year1 )
                .append(".").append(month).append(".").append(day)
                .append(""));

       
        
        
        btnFromDate.setOnClickListener(new OnClickListener() {
			@Override
			public void onClick(View v) {
				 showDialog(DATE_PICKER_ID1);
			}
		});
        btnTodate.setOnClickListener(new OnClickListener() {
			@Override
			public void onClick(View v) {
				 showDialog(DATE_PICKER_ID2);
			}
		});

	}

	public void initiateButtons(Button btn, int id)
	{ 
		btn = (Button) findViewById(id);
		btn.setOnClickListener((OnClickListener) this);  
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
			Intent idd = new Intent(LastLiftingActivity.this, OutletAccountActivity.class);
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

			Intent idd = new Intent(LastLiftingActivity.this, OutletAccountActivity.class);
			startActivity(idd);
			finish();
		}

		else if(v.getId()==R.id.btn_home){ 
			Intent intent = new Intent(LastLiftingActivity.this, MainActivity.class);
			startActivity(intent);
			finish();  
		}
		
		
	}
	
	 @Override
	    protected Dialog onCreateDialog(int id) {
	       
		      if(id==DATE_PICKER_ID1)
		      return new DatePickerDialog(this, myDateListener1, year1, month1,day1);
		      if(id==DATE_PICKER_ID2)
		      return  new DatePickerDialog(this, myDateListener2, year1, month1,day1);
		      return null;
	    }
	 
	   private DatePickerDialog.OnDateSetListener myDateListener1 = new DatePickerDialog.OnDateSetListener() {
		      @Override
		      public void onDateSet(DatePicker arg0, int arg1, int arg2, int arg3) {
		    	 
		    	    int year1  = arg1;
		            int  month1 = arg2+1;
		            int  day1  = arg3;
		           
		          
		            
		            String day="",month="";
		            if(day1<10)
		            day="0"+String.valueOf(day1);
		            else
		            day=String.valueOf(day1);	
		            if(month1<10)
		            	month="0"+String.valueOf(month1);
		            else
		            month=String.valueOf(month1);
		            Log.e("day","Day"+ String.valueOf(day));
		            Log.e("month", String.valueOf(month));

		            
		            btnFromDate.setText(new StringBuilder().append(year1 )
		                    .append(".").append(month).append(".").append(day)
		                    .append(""));
		     
		    	 
		      }
		   };

		   private DatePickerDialog.OnDateSetListener myDateListener2 = new DatePickerDialog.OnDateSetListener() {
			      @Override
			      public void onDateSet(DatePicker arg0, int arg1, int arg2, int arg3) {
			    	  int year1  = arg1;
			            int  month1 = arg2+1;
			            int  day1  = arg3;
			            String day="",month="";
			            if(day1<10)
			            day="0"+String.valueOf(day1);
			            else
			            day=String.valueOf(day1);	
			            if(month1<10)
			            	month="0"+String.valueOf(month1);
			            else
			            month=String.valueOf(month1);

			            
			            Log.e("day", String.valueOf(day));
			            Log.e("month", String.valueOf(month));
			            
			            btnTodate.setText(new StringBuilder().append(year1)
			                    .append(".").append(month).append(".").append(day)
			                    .append(""));
			     
			    	  
			    	 
			      }
			   }; 


}
