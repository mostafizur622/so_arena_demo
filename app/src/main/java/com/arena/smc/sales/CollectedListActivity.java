package com.arena.smc.sales;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;

import com.arena.smc.adaper.AdapterForCollectedList;
import com.arena.smc.adaper.AdapterForDoctorVisit;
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
import android.widget.LinearLayout.LayoutParams;

public class CollectedListActivity extends ParentActivity implements  OnClickListener{
	
	Button buttonLogin;

	ArrayList<HashMap<String, String>> ItemListFromDB = new ArrayList<HashMap<String, String>>();

	List<String> CTypeId= new ArrayList<String>();
	List<String> CTypeName= new ArrayList<String>();

	String _CTypeId,_CTypeName;
	
	AdapterForCollectedList adapter;
	ListView list;
	
	private Button btnBack, btnHome;
	TextView HeaderTitleTv, CodeNoTv;
	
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
	 Spinner spCollectionType;
	
	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		requestWindowFeature(Window.FEATURE_NO_TITLE);
		setContentView(R.layout.collection_list_2);
		
		TextView txtUser=(TextView)findViewById(R.id.txtUser);
		txtUser.setText(getPreference("UserName"));

		db=new DatabaseHandler(this);

		DisplayMetrics dm = new DisplayMetrics();
		getWindowManager().getDefaultDisplay().getMetrics(dm);
		int width=dm.widthPixels/22;

		LinearLayout layout = (LinearLayout)findViewById(R.id.layout4);
		LayoutParams params = new LayoutParams(LayoutParams.MATCH_PARENT,LayoutParams.MATCH_PARENT);            
		params.setMargins(width, 0, width, 0); 
		layout.setLayoutParams(params);
		
		 HeaderTitleTv = (TextView)findViewById(R.id.txtTitleName);
			CodeNoTv = (TextView)findViewById(R.id.txtSOCode);
			HeaderTitleTv.setText("Collected List");
			CodeNoTv.setText(getPreference("FiscalYearID"));
			initiateButtons(btnBack, R.id.btn_back);
			initiateButtons(btnHome, R.id.btn_home); 
			
			FromDateEd=(Button)findViewById(R.id.FromDateEd);
			ToDateEd=(Button)findViewById(R.id.ToDateEd);
			spCollectionType=(Spinner) findViewById(R.id.spCollectionType);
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
//		    ll.setVisibility(View.GONE);
			InstrumentTypeParse();
//		    DataView();

		spCollectionType.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {

			@Override
			public void onItemSelected(AdapterView<?> arg0, View arg1,
									   int arg2, long arg3) {
				// TODO Auto-generated method stub

				_CTypeId = CTypeId.get(arg2);
				_CTypeName = CTypeName.get(arg2);
				Log.e("collectionType", _CTypeName);
//				MarketParse(ThanaId);
				Log.e("--------","----_CTypeId----"+_CTypeId);
				DataView(_CTypeId);
			}

			@Override
			public void onNothingSelected(AdapterView<?> arg0) {
				// TODO Auto-generated method stub

			}
		});

	
	}
	
	public void  DataView(String _CTypeId)
	{

		list = (ListView)findViewById(R.id.list);

		if(_CTypeId.equalsIgnoreCase("0"))
		{
			ItemListFromDB.clear();
			Cursor c =db.rawQuery("SELECT * FROM payments where outlet_id="+"'"+getPreference("FiscalYearID")+"' AND memo_value!='' and collect_date>="+"'"+FromDateEd.getText().toString()+"'"+" AND collect_date <="+"'"+ToDateEd.getText().toString()+"' ORDER BY _id desc" );
			Log.e("---","---"+"SELECT * FROM payments where outlet_id="+"'"+getPreference("FiscalYearID")+"' AND memo_value!='' ORDER BY _id desc");
			if(c!=null)
			{
				if(c.moveToFirst())
				{
					do{
						HashMap<String,String> map=new HashMap<String,String>();
						String date=DateFormatedConverter(c.getString(c.getColumnIndex("memo_date")));
						map.put("memo_date",date);
						map.put("memo_value",c.getString(c.getColumnIndex("memo_value")));
						map.put("memo_no",c.getString(c.getColumnIndex("memo_no")));
						map.put("payment_amount",c.getString(c.getColumnIndex("paid_amount")));
						map.put("inst_type",c.getString(c.getColumnIndex("inst_type")));

						ItemListFromDB.add(map);

					}while(c.moveToNext());
				}
			}

			TextView txtTotalAmount=(TextView)findViewById(R.id.txtTotal);
			txtTotalAmount.setText("");
			adapter=new AdapterForCollectedList(this,ItemListFromDB);
			list.setAdapter(adapter);

		}
		else
		{
			ItemListFromDB.clear();
			Cursor c =db.rawQuery("SELECT * FROM payments where outlet_id="+"'"+getPreference("FiscalYearID")+"' AND memo_value!='' and collect_date>="+"'"+FromDateEd.getText().toString()+"'"+" AND collect_date <="+"'"+ToDateEd.getText().toString()+"' and inst_type ='"+_CTypeId+"' ORDER BY _id desc");
			Log.e("---","---"+"SELECT * FROM payments where outlet_id="+"'"+getPreference("FiscalYearID")+"' AND memo_value!='' and inst_type ='"+_CTypeId+"' ORDER BY _id desc");
			if(c!=null)
			{
				if(c.moveToFirst())
				{
					do{
						HashMap<String,String> map=new HashMap<String,String>();
						String date=DateFormatedConverter(c.getString(c.getColumnIndex("memo_date")));
						map.put("memo_date",date);
						map.put("memo_value",c.getString(c.getColumnIndex("memo_value")));
						map.put("memo_no",c.getString(c.getColumnIndex("memo_no")));
						map.put("payment_amount",c.getString(c.getColumnIndex("paid_amount")));
						map.put("inst_type",c.getString(c.getColumnIndex("inst_type")));

						ItemListFromDB.add(map);

					}while(c.moveToNext());
				}
			}

			TextView txtTotalAmount=(TextView)findViewById(R.id.txtTotal);
			txtTotalAmount.setText("");
			adapter=new AdapterForCollectedList(this,ItemListFromDB);
			list.setAdapter(adapter);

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
			Intent idd = new Intent(CollectedListActivity.this, OutletAccountActivity.class);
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

			Intent idd = new Intent(CollectedListActivity.this, OutletAccountActivity.class);
			startActivity(idd);
			finish();
		}

		else if(v.getId()==R.id.btn_home){ 
			Intent intent = new Intent(CollectedListActivity.this, MainActivity.class);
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
	                DataView(_CTypeId);

	            }
	 
	        },newCalendar.get(Calendar.YEAR), newCalendar.get(Calendar.MONTH), newCalendar.get(Calendar.DAY_OF_MONTH));
	        
	        toDatePickerDialog = new DatePickerDialog(this, new OnDateSetListener() {
	 
	            public void onDateSet(DatePicker view, int year, int monthOfYear, int dayOfMonth) {
	                Calendar newDate = Calendar.getInstance();
	                newDate.set(year, monthOfYear, dayOfMonth);
	                ToDateEd.setText(dateFormatter.format(newDate.getTime()));
					DataView(_CTypeId);
	              
	            }
	 
	        },newCalendar.get(Calendar.YEAR), newCalendar.get(Calendar.MONTH), newCalendar.get(Calendar.DAY_OF_MONTH));
	        
	      
	        
	       /* Intent idn = new Intent(SO_TargetActivity.this, SO_TargetActivity.class);
			 startActivity(idn);
			 finish();*/
	 }



	private void InstrumentTypeParse()
	{
		CTypeId.clear();
		CTypeName.clear();
		CTypeId.add("0");
		CTypeName.add("All");
		Cursor c = db.rawQuery("SELECT * FROM instrument_type where instrument_type_id in (1,2)");
		if (c != null) {
			if (c.moveToFirst()) {
				do {

					String instrument_type_id = c.getString(c.getColumnIndex("instrument_type_id"));
					String instrument_type_name = c.getString(c.getColumnIndex("instrument_type_name"));

					CTypeId.add(instrument_type_id);
					CTypeName.add(instrument_type_name);

				} while (c.moveToNext());
			}

			ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(CollectedListActivity.this,R.layout.spinner_text, CTypeName);
			dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
			spCollectionType.setAdapter(dataAdapter);
		}
	}

}
