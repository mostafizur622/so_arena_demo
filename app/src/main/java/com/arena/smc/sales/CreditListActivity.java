package com.arena.smc.sales;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;

import com.arena.smc.adaper.AdapterForCollectedList;
import com.arena.smc.adaper.AdapterForCreditList;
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
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.SimpleCursorAdapter;
import android.widget.TextView;
import android.widget.LinearLayout.LayoutParams;

public class CreditListActivity extends ParentActivity implements  OnClickListener{
	
	Button buttonLogin;
	ArrayList<HashMap<String, String>> ItemListFromDB = new ArrayList<HashMap<String, String>>();
	
	//SimpleCursorAdapter adapter;
	ListView list;
	
	private Button btnBack, btnHome;
	TextView HeaderTitleTv, CodeNoTv;
	AdapterForCreditList adapter;
	
	 static final int DATE_PICKER_ID1 = 1111; 
	 static final int DATE_PICKER_ID2 = 2222; 

	 private int year1;
	 private int month1;
	 private int day1;
	 private int year2;
	 private int month2;
	 private int day2;

	 Button FromDateEd,ToDateEd;
	 private DatePickerDialog fromDatePickerDialog;
	    private DatePickerDialog toDatePickerDialog;
	    
	    private SimpleDateFormat dateFormatter;
	    DatabaseHandler db;

	
	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		requestWindowFeature(Window.FEATURE_NO_TITLE);
		setContentView(R.layout.credit_list);
		
		db=new DatabaseHandler(this);
		TextView txtUser=(TextView)findViewById(R.id.txtUser);
		txtUser.setText(getPreference("UserName"));


		DisplayMetrics dm = new DisplayMetrics();
		getWindowManager().getDefaultDisplay().getMetrics(dm);
		int width=dm.widthPixels/22;
		
		
		LinearLayout layout = (LinearLayout)findViewById(R.id.layout4);
		LayoutParams params = new LayoutParams(LayoutParams.MATCH_PARENT,LayoutParams.MATCH_PARENT);            
		params.setMargins(width, 0, width, 0); 
		layout.setLayoutParams(params);
		
		 HeaderTitleTv = (TextView)findViewById(R.id.txtTitleName);
			CodeNoTv = (TextView)findViewById(R.id.txtSOCode);
			HeaderTitleTv.setText("Credit List");
			CodeNoTv.setText(getPreference("FiscalYearID"));
			initiateButtons(btnBack, R.id.btn_back);
			initiateButtons(btnHome, R.id.btn_home); 
			
			
			FromDateEd=(Button)findViewById(R.id.FromDateEd);
			ToDateEd=(Button)findViewById(R.id.ToDateEd);
//			btnSearch=(Button)findViewById(R.id.btnSearch);
			Date today = new Date();  

	        Calendar calendar = Calendar.getInstance();  
	        calendar.setTime(today);  

	        calendar.add(Calendar.MONTH, 1);  
	        calendar.set(Calendar.DAY_OF_MONTH, 1);  
	        calendar.add(Calendar.DATE, -1);  

	        Date lastDayOfMonth = calendar.getTime();  

	        DateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");  
	        System.out.println("Today            : " + sdf.format(today));  
	        System.out.println("Last Day of Month: " + sdf.format(lastDayOfMonth));
	        
	        String[] parts = sdf.format(lastDayOfMonth).split("-", 3);
	        String Year = parts[1];  // 004
			String Month = parts[2];  // 004
			
			
			
			FromDateEd.setText(getCurrentDate());
		    ToDateEd.setText(getCurrentDate());
		    
			 dateFormatter = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
			 setDateTimeField();
		    
		    LinearLayout ll=(LinearLayout)findViewById(R.id.llLayout);
		    ll.setVisibility(View.VISIBLE);

			
		    DataShow();
		
	

	
	}
	
	public void DataShow()
	{
		ItemListFromDB.clear();
		list = (ListView)findViewById(R.id.list);
		
		 Cursor c =db.rawQuery("SELECT CC.date, CC.memo_no, O.outlet_name, CC.due_amount FROM credit_collections CC LEFT JOIN outlets O ON(CC.outlet_id=O.outlet_id) WHERE CC.date>="+"'"+FromDateEd.getText().toString()+"'"+" AND CC.date <="+"'"+ToDateEd.getText().toString()+"' AND CC.due_amount>'0.0' ORDER BY CC._id desc");

	
	        if(c!=null)
	           {
	        	   if(c.moveToFirst())
	        	   {
	        		   do{
	        			   HashMap<String,String> map=new HashMap<String,String>();
	        			   String date=DateFormatedConverter(c.getString(0));
	        			   map.put("memo_date",date);
	        			   map.put("memo_no",c.getString(1));
	        			   map.put("outlet_name",c.getString(2));
	        			   map.put("due_amount",roundTwoDecimals(c.getDouble(3)));
	        			   
	        			   ItemListFromDB.add(map);
	        			   
	        		   }while(c.moveToNext());
	        	   }
	           }
			 
	        TextView txtTotalAmount=(TextView)findViewById(R.id.txtTotal);
			txtTotalAmount.setText("");
			    adapter=new AdapterForCreditList(this,ItemListFromDB);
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
			Intent idd = new Intent(CreditListActivity.this, MainActivity.class);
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

			Intent idd = new Intent(CreditListActivity.this, MainActivity.class);
			startActivity(idd);
			finish();
		}

		else if(v.getId()==R.id.btn_home){ 
			Intent intent = new Intent(CreditListActivity.this, MainActivity.class);
			startActivity(intent);
			finish();  
		}
		
		if(v == FromDateEd) {
            fromDatePickerDialog.show();
           // MSC_Products();
        } else if(v == ToDateEd) {
            toDatePickerDialog.show();
           
        }    

	}
	
	
	 private void setDateTimeField() {
	        FromDateEd.setOnClickListener(this);
	        ToDateEd.setOnClickListener(this);
	        
	        Calendar newCalendar = Calendar.getInstance();
	        fromDatePickerDialog = new DatePickerDialog(this, new OnDateSetListener() {
	 
	            public void onDateSet(DatePicker view, int year, int monthOfYear, int dayOfMonth) {
	                Calendar newDate = Calendar.getInstance();
	                newDate.set(year, monthOfYear, dayOfMonth);
	                FromDateEd.setText(dateFormatter.format(newDate.getTime()));
	                DataShow();
	            }
	 
	        },newCalendar.get(Calendar.YEAR), newCalendar.get(Calendar.MONTH), newCalendar.get(Calendar.DAY_OF_MONTH));
	        
	        toDatePickerDialog = new DatePickerDialog(this, new OnDateSetListener() {
	 
	            public void onDateSet(DatePicker view, int year, int monthOfYear, int dayOfMonth) {
	                Calendar newDate = Calendar.getInstance();
	                newDate.set(year, monthOfYear, dayOfMonth);
	                ToDateEd.setText(dateFormatter.format(newDate.getTime()));
	                DataShow();
	              
	            }
	 
	        },newCalendar.get(Calendar.YEAR), newCalendar.get(Calendar.MONTH), newCalendar.get(Calendar.DAY_OF_MONTH));
	        
	      
	        
	       /* Intent idn = new Intent(SO_TargetActivity.this, SO_TargetActivity.class);
			 startActivity(idn);
			 finish();*/
	 }
}
