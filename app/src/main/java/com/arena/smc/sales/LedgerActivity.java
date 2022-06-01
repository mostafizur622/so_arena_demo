package com.arena.smc.sales;

import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;



import java.util.Locale;

import com.arena.smc.adaper.AdapterForLadger;
import com.arena.smc.util.ParentActivity;

import android.app.Activity;
import android.app.DatePickerDialog;
import android.app.Dialog;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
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
import android.widget.TextView;
import android.widget.LinearLayout.LayoutParams;

public class LedgerActivity extends ParentActivity implements  OnClickListener{
	
	private Button btnBack, btnHome;
	TextView HeaderTitleTv, CodeNoTv;
	
	Button btnStartDate,btnEndDate,btnSearch;
	ListView listView;
	
	 static final int DATE_PICKER_ID1 = 1111; 
	 static final int DATE_PICKER_ID2 = 2222; 

	 private int year1;
	 private int month1;
	 private int day1;
	 private int year2;
	 private int month2;
	 private int day2;
	 AdapterForLadger adapter;
	 ArrayList<HashMap<String, String>> Data;
	 TextView txtSaleTotal,txtDepositTotal,txtClousing1,txtClousing2,txtSaleTotalFinal,txtDepositTotalFinal;
	
	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		requestWindowFeature(Window.FEATURE_NO_TITLE);
		setContentView(R.layout.ladger);
		

		HeaderTitleTv = (TextView)findViewById(R.id.txtTitleName);
		CodeNoTv = (TextView)findViewById(R.id.txtSOCode);

		HeaderTitleTv.setText("Ledger");
		CodeNoTv.setText("SO Code");
		initiateButtons(btnBack, R.id.btn_back);
		initiateButtons(btnHome, R.id.btn_home); 

		DisplayMetrics dm = new DisplayMetrics();
		getWindowManager().getDefaultDisplay().getMetrics(dm);
		int width=dm.widthPixels/15;
		
		TextView txtUser=(TextView)findViewById(R.id.txtUser);
		txtUser.setText(getPreference("UserName"));

		
/*		LinearLayout layout = (LinearLayout)findViewById(R.id.layoutBg);
		LayoutParams params = new LayoutParams(LayoutParams.MATCH_PARENT,LayoutParams.MATCH_PARENT);            
		params.setMargins(width, 0, width, 0); 
		layout.setLayoutParams(params);
*/		
		initiateButtons(btnBack, R.id.btn_back);
		initiateButtons(btnHome, R.id.btn_home); 
	    
		    

		ViewInitializationAndAction();
		
	
	}
	
	private void ViewInitializationAndAction() {
		// TODO Auto-generated method stub
		btnStartDate=(Button)findViewById(R.id.btnStartDate);
		btnEndDate=(Button)findViewById(R.id.btnEndDate);
		btnSearch=(Button)findViewById(R.id.btnSearch);
		listView=(ListView)findViewById(R.id.listView);
		
	
		txtSaleTotal=(TextView)findViewById(R.id.txtSaleTotal);
		txtDepositTotal=(TextView)findViewById(R.id.txtDepositTotal);
		txtClousing1=(TextView)findViewById(R.id.txtClousing1);
		txtClousing2=(TextView)findViewById(R.id.txtClousing2);
		txtSaleTotalFinal=(TextView)findViewById(R.id.txtSaleTotalFinal);
		txtDepositTotalFinal=(TextView)findViewById(R.id.txtDepositTotalFinal);
		
		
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


        btnStartDate.setText(new StringBuilder().append(year1 )
               .append("-").append(month).append("-").append(day)
               .append(""));
        btnEndDate.setText(new StringBuilder().append(year1 )
               .append("-").append(month).append("-").append(day)
               .append(""));
	

		btnStartDate.setOnClickListener(new OnClickListener() {
			
			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub
				 showDialog(DATE_PICKER_ID1);
			}
		});
		btnEndDate.setOnClickListener(new OnClickListener() {
			
			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub
				 showDialog(DATE_PICKER_ID2);
			}
		});
		
		btnSearch.setOnClickListener(new OnClickListener() {
			
			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub
			    adapter=new AdapterForLadger(LedgerActivity.this,getAllData());
			    listView.setAdapter(adapter);


			}
		});
		
	}

	
	
	public ArrayList<HashMap<String, String>> getAllData()
	{
        myDB =  this.openOrCreateDatabase("SMC_SALES_db", SQLiteDatabase.CREATE_IF_NECESSARY, null);
        myDB.setVersion(1);
        myDB.setLocale(Locale.getDefault());
        String FromDate=btnStartDate.getText().toString();
        String EndDate=btnEndDate.getText().toString();
        
        String query1="SELECT * FROM ladger_table " +"WHERE date between "+"'"+FromDate+"'"+" AND  "+"'"+EndDate+"'";
            
        
    Log.e("QUERY", query1);
        
		Cursor  cursor = myDB.rawQuery(query1,null);

		
		 Data= new  ArrayList<HashMap<String, String>>();
			
		    try {

	            if (cursor.moveToFirst()) {
	                do {
	                	HashMap<String, String> map= new HashMap<String, String>();
	                    map.put("date", cursor.getString(1));
	                    map.put("particulars", cursor.getString(2));
	                    map.put("sales", cursor.getString(3));
	                    map.put("deposits", cursor.getString(4));
	                    map.put("so_id", cursor.getString(5));
	                    
	                    Data.add(map);
	                } while (cursor.moveToNext());
	            }

	        } finally {
	            try { cursor.close(); } catch (Exception ignore) {}
	        }

		    Log.e("Size:", ""+Data.size());
		    return  Data;
	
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

	            btnStartDate.setText(new StringBuilder().append(year1 )
	                    .append("-").append(month).append("-").append(day)
	                    .append(""));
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

	            btnEndDate.setText(new StringBuilder().append(year2 )
	                    .append("-").append(month).append("-").append(day)
	                    .append(""));
	           }
	        };

	
	@Override
	public boolean onKeyDown(int keyCode, KeyEvent event) {
		// TODO Auto-generated method stub
		if(keyCode==KeyEvent.KEYCODE_BACK)
		{
			Intent idd = new Intent(LedgerActivity.this, DepositActivity.class);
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

			Intent idd = new Intent(LedgerActivity.this, DepositActivity.class);
			startActivity(idd);
			finish();
		}

		else if(v.getId()==R.id.btn_home){ 
			Intent intent = new Intent(LedgerActivity.this, MainActivity.class);
			startActivity(intent);
			finish();  
		}
	}

}
