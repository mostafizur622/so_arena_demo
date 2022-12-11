package com.arena.smc.sales;

import java.lang.reflect.Array;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;



import java.util.Locale;
import java.util.concurrent.TimeUnit;

import com.arena.print.PrintAllMemosActivity;
import com.arena.smc.adaper.AdapterForLadger;
import com.arena.smc.adaper.AdapterForSalesReport;
import com.arena.smc.util.ParentActivity;
import com.arena.smc.util.TempData;

import android.annotation.TargetApi;
import android.app.Activity;
import android.app.DatePickerDialog;
import android.app.Dialog;
import android.app.DatePickerDialog.OnDateSetListener;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Build;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.KeyEvent;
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

public class ReportSalesReport extends ParentActivity implements  OnClickListener{
	
	private Button btnBack, btnHome;
	TextView HeaderTitleTv, CodeNoTv,Totaldiscount;
	
	Button FromDateEd,ToDateEd;
	 private DatePickerDialog fromDatePickerDialog;
	    private DatePickerDialog toDatePickerDialog;
	    
	    private SimpleDateFormat dateFormatter;
	    ArrayList<HashMap<String, String>> ItemListFromDB = new ArrayList<HashMap<String, String>>();
	    
	ListView listView;

	Button PrintBtn;
	 static final int DATE_PICKER_ID1 = 1111; 
	 static final int DATE_PICKER_ID2 = 2222; 

	 private int year1;
	 private int month1;
	 private int day1;
	 private int year2;
	 private int month2;
	 private int day2;
	 AdapterForSalesReport adapter;
	 ArrayList<HashMap<String, String>> Data;
	 DatabaseHandler db;
	 
	 Spinner spOutlet;
	 
	 ArrayList<String> OutletID=new ArrayList<String>();
		ArrayList<String> OutletName=new ArrayList<String>();
		String outletID="";
	 
//	Button FromDate,ToDate;
	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		requestWindowFeature(Window.FEATURE_NO_TITLE);
		setContentView(R.layout.sales_report);
		//TempData.Flag="0";

		db=new DatabaseHandler(this);
		
		TextView txtUser=(TextView)findViewById(R.id.txtUser);
		txtUser.setText(getPreference("UserName"));

		HeaderTitleTv = (TextView)findViewById(R.id.txtTitleName);
		CodeNoTv = (TextView)findViewById(R.id.txtSOCode);
		HeaderTitleTv.setText("Sales Report");
		CodeNoTv.setText(getPreference("FiscalYearID"));
		
		initiateButtons(btnBack, R.id.btn_back);
		initiateButtons(btnHome, R.id.btn_home); 

		DisplayMetrics dm = new DisplayMetrics();
		getWindowManager().getDefaultDisplay().getMetrics(dm);
		int width=dm.widthPixels/23;


/*		LinearLayout layout = (LinearLayout)findViewById(R.id.layoutBg);
		LayoutParams params = new LayoutParams(LayoutParams.MATCH_PARENT,LayoutParams.MATCH_PARENT);            
		params.setMargins(width, 0, width, 0); 
		layout.setLayoutParams(params);
*/	    
		    
	
		FromDateEd=(Button)findViewById(R.id.FromDateEd);
		ToDateEd=(Button)findViewById(R.id.ToDateEd);
		PrintBtn=(Button)findViewById(R.id.PrintBtn);
		listView=(ListView)findViewById(R.id.list);



		LinearLayout llOutlet = (LinearLayout)findViewById(R.id.llOutlet);
		llOutlet.setVisibility(View.VISIBLE);
		
		spOutlet=(Spinner)findViewById(R.id.spOutlet);
		
		Date today = new Date();  
		
		

        Calendar calendar = Calendar.getInstance();  
        calendar.setTime(today);  

        calendar.add(Calendar.MONTH, 1);  
        calendar.set(Calendar.DAY_OF_MONTH, 1);  
        calendar.add(Calendar.DATE, -1);  

        Date lastDayOfMonth = calendar.getTime();  

//        DateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");  
        DateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");  
        System.out.println("Today            : " + sdf.format(today));  
        System.out.println("Last Day of Month: " + sdf.format(lastDayOfMonth));
        
        String[] parts = sdf.format(lastDayOfMonth).split("-", 3);
        String Year = parts[1];  // 004
		String Month = parts[2];  // 004


//		FromDateEd.setText("01/"+Month+"/"+Year);
		//FromDateEd.setText(Year+"-"+Month+"-01");
	    //ToDateEd.setText(sdf.format(lastDayOfMonth));
//

			if (getPreference("FromDate").equalsIgnoreCase("NO PREFERENCE"))
				FromDateEd.setText(getCurrentDate());
			else
				FromDateEd.setText(getPreference("FromDate"));


		if(getPreference("ToDate").equalsIgnoreCase("NO PREFERENCE"))
			 ToDateEd.setText(getCurrentDate());
		else 
			ToDateEd.setText(getPreference("ToDate"));

		//MSC_Products();
		 dateFormatter = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
		 setDateTimeField();

		 DataView();
		 OutletAllTableParse();
		
		 spOutlet.setOnItemSelectedListener(new OnItemSelectedListener() {
				
				@Override
				public void onItemSelected(AdapterView<?> arg0, View arg1,
						int arg2, long arg3) {
					outletID = OutletID.get(arg2);
					savePreference("OutletIDSave", ""+spOutlet.getSelectedItemPosition());
					DataView(outletID);
				
			}
				
				@Override
				public void onNothingSelected(AdapterView<?> arg0) {
					// TODO Auto-generated method stub
					
				}
			});

		PrintBtn.setOnClickListener(new OnClickListener() {
			@Override
			public void onClick(View view) {

				Intent idn = new Intent(ReportSalesReport.this, PrintAllMemosActivity.class);
				idn.putExtra("FromDate",FromDateEd.getText().toString());
				idn.putExtra("ToDate",ToDateEd.getText().toString());
				startActivity(idn);
				finish();
			}
		});
			
	
	}
	
	private void DataView()
	{
		ItemListFromDB.clear();
		

//		Cursor c =db.rawQuery("SELECT * FROM memos where memo_date>="+"'"+FromDateEd.getText().toString()+"'"+" and memo_date <="+"'"+ToDateEd.getText().toString()+"' AND outlet_id='"+outletID+"' ORDER BY _id DESC");
	
		//Cursor c =myDB.rawQuery("SELECT * FROM memos ",null);//where memo_date>="+"'"+FromDateEd.getText().toString()+"'"+" and memo_date <="+"'"+ToDateEd.getText().toString()+"'", null);

		Cursor c;
		if(outletID.equals("0"))
			 c =db.rawQuery("SELECT * FROM memos where memo_date>="+"'"+FromDateEd.getText().toString()+"'"+" and memo_date <="+"'"+ToDateEd.getText().toString()+"' ORDER BY _id DESC");
		else
			 c =db.rawQuery("SELECT * FROM memos where memo_date>="+"'"+FromDateEd.getText().toString()+"'"+" and memo_date <="+"'"+ToDateEd.getText().toString()+"' AND outlet_id='"+outletID+"' ORDER BY _id DESC");

		
		Log.e("Database Query","SELECT * FROM memos where memo_date>="+"'"+FromDateEd.getText().toString()+"'"+" and memo_date <="+"'"+ToDateEd.getText().toString()+"' ORDER BY _id DESC");
		Log.e("sdf", "Heeeeeeeeeeeeello");
		Log.e("Size:",String.valueOf(c.getCount()));
		
		if (c != null) {
			if (c.moveToFirst()) {
				do {

					HashMap<String, String> product_list_map = new HashMap<String, String>();

				       String outletName="";
				      String outletNameQ= "SELECT outlet_name FROM outlets WHERE outlet_id='"+c.getString(c.getColumnIndex("outlet_id"))+"'";
				        Cursor cursor=db.rawQuery(outletNameQ);
				        if(cursor!=null)
				        {
				        	if(cursor.moveToFirst())
				        	{
				        		do{
				        			Log.e("MEEEEEEEOOOOOOOO:", cursor.getString(0));
				        			outletName=cursor.getString(0);
				        		}while(cursor.moveToNext());
				        	}
				        	cursor.close();
				        }


	        	    String date=DateFormatedConverter(c.getString(c.getColumnIndex("memo_date")));
					product_list_map.put("date",date);
					product_list_map.put("memo",c.getString(c.getColumnIndex("memo_no")));
					product_list_map.put("total_discount",c.getString(c.getColumnIndex("total_discount")));
					product_list_map.put("outlet",outletName);
					product_list_map.put("amount",roundTwoDecimals(c.getDouble(c.getColumnIndex("gross_value"))));
					product_list_map.put("cash_received",roundTwoDecimals(c.getDouble(c.getColumnIndex("cash_received"))));
					product_list_map.put("credit_amount",roundTwoDecimals(c.getDouble(c.getColumnIndex("credit_amount"))));
					product_list_map.put("from_app",c.getString(c.getColumnIndex("from_app")));

					ItemListFromDB.add(product_list_map);
				} while (c.moveToNext());
			}
		}
		TextView txtTotalAmount=(TextView)findViewById(R.id.TotalAmount);
		txtTotalAmount.setText("");
		TextView TotalEC=(TextView)findViewById(R.id.TotalEC);
		TotalEC.setText("");
		TextView TotalCredit=(TextView)findViewById(R.id.TotalCredit);
		TotalCredit.setText("");
		TextView TotalCash=(TextView)findViewById(R.id.TotalCash);
		TotalCash.setText("");
		 adapter=new AdapterForSalesReport(ReportSalesReport.this,ItemListFromDB);
		  listView.setAdapter(adapter);

	}
	
	
	
	private void DataView(String  outletID12)
	{
		ItemListFromDB.clear();
		Cursor c;
		if(outletID12.equals("0"))
			 c =db.rawQuery("SELECT * FROM memos where memo_date>="+"'"+FromDateEd.getText().toString()+"'"+" and memo_date <="+"'"+ToDateEd.getText().toString()+"' ORDER BY _id DESC");
		else
			 c =db.rawQuery("SELECT * FROM memos where memo_date>="+"'"+FromDateEd.getText().toString()+"'"+" and memo_date <="+"'"+ToDateEd.getText().toString()+"' AND outlet_id='"+outletID12+"' ORDER BY _id DESC");
		//Cursor c =myDB.rawQuery("SELECT * FROM memos ",null);//where memo_date>="+"'"+FromDateEd.getText().toString()+"'"+" and memo_date <="+"'"+ToDateEd.getText().toString()+"'", null);
		
		Log.e("Database Query","SELECT * FROM memos where memo_date>="+"'"+FromDateEd.getText().toString()+"'"+" and memo_date <="+"'"+ToDateEd.getText().toString()+"' ORDER BY _id DESC");
		Log.e("sdf", "Heeeeeeeeeeeeello");
		Log.e("Size:",String.valueOf(c.getCount()));
		
		if (c != null) {
			if (c.moveToFirst()) {
				do {
					
					HashMap<String, String> product_list_map = new HashMap<String, String>();
					
					String outletName="";
					String outletNameQ= "SELECT outlet_name FROM outlets WHERE outlet_id='"+c.getString(c.getColumnIndex("outlet_id"))+"'";
					Cursor cursor=db.rawQuery(outletNameQ);
					if(cursor!=null)
					{
						if(cursor.moveToFirst())
						{
							do{
								Log.e("MEEEEEEEOOOOOOO:", ""+cursor.getString(0));
								outletName=cursor.getString(0);
							}while(cursor.moveToNext());
						}
						cursor.close();
					}
					
					
					String date=DateFormatedConverter(c.getString(c.getColumnIndex("memo_date")));
					product_list_map.put("date",date);
					product_list_map.put("memo",c.getString(c.getColumnIndex("memo_no")));
					product_list_map.put("outlet",outletName);
					product_list_map.put("total_discount",c.getString(c.getColumnIndex("total_discount")));
					product_list_map.put("amount",""+c.getDouble(c.getColumnIndex("gross_value")));
					product_list_map.put("cash_received",""+c.getDouble(c.getColumnIndex("cash_received")));
					product_list_map.put("credit_amount",""+c.getDouble(c.getColumnIndex("credit_amount")));
					product_list_map.put("from_app",c.getString(c.getColumnIndex("from_app")));
					
					
					ItemListFromDB.add(product_list_map);
					} while (c.moveToNext());
			}
		}
		TextView txtTotalAmount=(TextView)findViewById(R.id.TotalAmount);
		txtTotalAmount.setText("");
		TextView TotalEC=(TextView)findViewById(R.id.TotalEC);
		TotalEC.setText("");
		TextView TotalCredit=(TextView)findViewById(R.id.TotalCredit);
		TotalCredit.setText("");
		TextView TotalCash=(TextView)findViewById(R.id.TotalCash);
		TotalCash.setText("");
		adapter=new AdapterForSalesReport(ReportSalesReport.this,ItemListFromDB);
		listView.setAdapter(adapter);
		
	}
	
	
	@Override
	public boolean onKeyDown(int keyCode, KeyEvent event) {
		// TODO Auto-generated method stub
		if(keyCode==KeyEvent.KEYCODE_BACK)
		{
			Intent idd = new Intent(ReportSalesReport.this, ReportList.class);
			startActivity(idd);
			finish();
			//return true;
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

			Intent idd = new Intent(ReportSalesReport.this, ReportList.class);
			startActivity(idd);
			finish();
		}

		else if(v.getId()==R.id.btn_home){ 
			Intent intent = new Intent(ReportSalesReport.this, MainActivity.class);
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
	
	 @TargetApi(Build.VERSION_CODES.HONEYCOMB)
	 private void setDateTimeField() {
	        FromDateEd.setOnClickListener(this);
	        ToDateEd.setOnClickListener(this);
	        
	        Calendar newCalendar = Calendar.getInstance();
	        fromDatePickerDialog = new DatePickerDialog(this, new OnDateSetListener() {
	 
	            public void onDateSet(DatePicker view, int year, int monthOfYear, int dayOfMonth) {
	                Calendar newDate = Calendar.getInstance();
	                newDate.set(year, monthOfYear, dayOfMonth);
	                
	                savePreference("FromDate", dateFormatter.format(newDate.getTime()));
	                FromDateEd.setText(getPreference("FromDate"));
	                DataView();
	                
	            }
	 
	        },newCalendar.get(Calendar.YEAR), newCalendar.get(Calendar.MONTH), newCalendar.get(Calendar.DAY_OF_MONTH));

	        long currentmili = System.currentTimeMillis();
	        Long fourtyDAYS =  TimeUnit.DAYS.toMillis(40);
	        Long value = currentmili - TimeUnit.DAYS.toMillis(40);
		 Cursor cursor = db.rawQuery("SELECT memo_date FROM memos  order by memo_date ASC limit 1");
		 cursor.moveToFirst();

		 if (cursor != null & cursor.getCount()>0) {
			 cursor.moveToFirst();
			 SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
			 Date date = null;
			 try {
				 date = sdf.parse(cursor.getString(0));
			 } catch (ParseException e) {
				 e.printStackTrace();
			 }
			  value = date.getTime();

			 Log.e("date__",cursor.getString(0));

		 }
	        Log.e("value",value+" fourty days"+fourtyDAYS+"cmils :"+currentmili);
		 Log.e("value__", String.valueOf(value));

		 fromDatePickerDialog.getDatePicker().setMinDate(value);


	        toDatePickerDialog = new DatePickerDialog(this, new OnDateSetListener() {
	 
	            public void onDateSet(DatePicker view, int year, int monthOfYear, int dayOfMonth) {
	                Calendar newDate = Calendar.getInstance();
	                newDate.set(year, monthOfYear, dayOfMonth);
	                
	                savePreference("ToDate", dateFormatter.format(newDate.getTime()));
	                ToDateEd.setText(getPreference("ToDate"));
	                DataView();
	              
	            }
	 
	        },newCalendar.get(Calendar.YEAR), newCalendar.get(Calendar.MONTH), newCalendar.get(Calendar.DAY_OF_MONTH));
		      toDatePickerDialog.getDatePicker().setMinDate(value);
	 }
	 
	 
	 private void OutletAllTableParse()
		{
			
			OutletID.clear();
			OutletID.add("0");
			OutletName.clear();
			OutletName.add("All");
			Cursor c;
			
			  c = db.rawQuery("SELECT DISTINCT M.outlet_id, O.outlet_name FROM memos M LEFT JOIN outlets O ON(M.outlet_id=O.outlet_id) ORDER BY O.outlet_name COLLATE NOCASE ASC");
//			  c = db.rawQuery("SELECT M.outlet_id, O.outlet_name FROM memos M LEFT JOIN outlets O ON(M.outlet_id=O.outlet_id) GROUP BY M.outlet_id");
			  
//			c = db.rawQuery("SELECT * FROM memos  WHERE market_id='"+marketID+"'  ORDER BY outlet_name COLLATE NOCASE ASC");
//			else
//				c = db.rawQuery("SELECT * FROM outlets ORDER BY outlet_name COLLATE NOCASE ASC");
			
			
			if (c != null) {
				if (c.moveToFirst()) {
					do {
						
						String outlet_id = c.getString(c.getColumnIndex("outlet_id"));
						String outlet_name = c.getString(c.getColumnIndex("outlet_name"));
						OutletID.add(outlet_id);
						OutletName.add(outlet_name);

					} while (c.moveToNext());
				}
				ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(ReportSalesReport.this,R.layout.spinner_text, OutletName);
				dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
				spOutlet.setAdapter(dataAdapter);
				   
				if(!getPreference("OutletIDSave").equalsIgnoreCase("NO PREFERENCE"))
				{
					int pos=Integer.parseInt(getPreference("OutletIDSave"));
					spOutlet.setSelection(pos);
				}

			
			}
			
		}

}
