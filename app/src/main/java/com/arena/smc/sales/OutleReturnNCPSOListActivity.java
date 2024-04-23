package com.arena.smc.sales;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;

import com.arena.smc.adaper.OutleReturnNCPSOListAdaper;
import com.arena.smc.adaper.ReturnManagementAdaper;
import com.arena.smc.util.ParentActivity;

import android.app.DatePickerDialog;
import android.app.Dialog;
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
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.AdapterView.OnItemSelectedListener;
import android.widget.LinearLayout.LayoutParams;

public class OutleReturnNCPSOListActivity extends ParentActivity implements  OnClickListener{

	private Button btnBack, btnHome;
	TextView HeaderTitleTv, CodeNoTv;

	Spinner  MarketSp,OutletSp;

	 static final int DATE_PICKER_ID1 = 1111; 
	 static final int DATE_PICKER_ID2 = 2222; 

	 private int year1;
	 private int month1;
	 private int day1;
	 private int year2;
	 private int month2;
	 private int day2;




	ArrayList<String> MarketID=new ArrayList<String>();
	ArrayList<String> MarketName=new ArrayList<String>();
	String _MarketID;

	Spinner ThanaSp;

	List<String> listThanaId= new ArrayList<String>();
	List<String> listThanaName= new ArrayList<String>();

	String ThanaId,ThanaName;


	ArrayList<String> OutletID=new ArrayList<String>();
	ArrayList<String> OutletCode=new ArrayList<String>();
	ArrayList<String> OutletName=new ArrayList<String>();
	String _OutletID;

	ListView List_For_Return_Manager;
	
	OutleReturnNCPSOListAdaper dataAdapter = null;
	ArrayList<HashMap<String, String>> ItemListFromDB = new ArrayList<HashMap<String, String>>();
	
	Button FromDateEd,ToDateEd;
	String FromDate,ToDate;

	 private DatePickerDialog fromDatePickerDialog;
	    private DatePickerDialog toDatePickerDialog;
	    
	    private SimpleDateFormat dateFormatter;

	    DatabaseHandler db;

	    

	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		requestWindowFeature(Window.FEATURE_NO_TITLE);
		setContentView(R.layout.ncp_product_return_details);

		HeaderTitleTv = (TextView)findViewById(R.id.txtTitleName);
		CodeNoTv = (TextView)findViewById(R.id.txtSOCode);

		
		TextView txtUser=(TextView)findViewById(R.id.txtUser);
		txtUser.setText(getPreference("UserName"));

		DisplayMetrics dm = new DisplayMetrics();
		getWindowManager().getDefaultDisplay().getMetrics(dm);
		int width=dm.widthPixels/20;


	
		HeaderTitleTv = (TextView)findViewById(R.id.txtTitleName);
		CodeNoTv = (TextView)findViewById(R.id.txtSOCode);
		HeaderTitleTv.setText("NCP Collection");
		CodeNoTv.setText(getPreference("SO"));

		initiateButtons(btnBack, R.id.btn_back);
		initiateButtons(btnHome, R.id.btn_home); 
		db= new DatabaseHandler(this);


		ThanaSp = (Spinner)findViewById(R.id.spThana);
		MarketSp = (Spinner)findViewById(R.id.spMarket);
		OutletSp = (Spinner)findViewById(R.id.spOutlet);
		List_For_Return_Manager = (ListView)findViewById(R.id.list);
		FromDateEd = (Button)findViewById(R.id.btnStartDate);
		ToDateEd = (Button)findViewById(R.id.btnEndDate);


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


        FromDateEd.setText(new StringBuilder().append(year1 )
               .append("-").append(month).append("-").append(day)
               .append(""));
        ToDateEd.setText(new StringBuilder().append(year1 )
               .append("-").append(month).append("-").append(day)
               .append(""));
	

        FromDateEd.setOnClickListener(new OnClickListener() {
			
			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub
				 showDialog(DATE_PICKER_ID1);
			}
		});
		ToDateEd.setOnClickListener(new OnClickListener() {
			
			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub
				 showDialog(DATE_PICKER_ID2);
			}
		});

		
		
//		MarketParse();

		ThanaParse();
		ThanaSp.setOnItemSelectedListener(new OnItemSelectedListener() {

			@Override
			public void onItemSelected(AdapterView<?> arg0, View arg1,
									   int arg2, long arg3) {
				// TODO Auto-generated method stub

				ThanaId = listThanaId.get(arg2);
				ThanaName = listThanaName.get(arg2);
				MarketParse(ThanaId);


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
					OutletTableParse(_MarketID);
				

			}

			@Override
			public void onNothingSelected(AdapterView<?> arg0) {
				// TODO Auto-generated method stub

			}
		});




		OutletSp.setOnItemSelectedListener(new OnItemSelectedListener() {

			@Override
			public void onItemSelected(AdapterView<?> arg0, View arg1,
					int arg2, long arg3) {
				// TODO Auto-generated method stub

				_OutletID = OutletID.get(arg2);
			
				String _OutletName = OutletName.get(arg2);
				ProductDisplayListView(_OutletID);

			}

			@Override
			public void onNothingSelected(AdapterView<?> arg0) {
				// TODO Auto-generated method stub

			}
		});

	}



	private void ThanaParse()
	{
		listThanaId.clear();
		listThanaName.clear();
		listThanaId.add("0");
		listThanaName.add("Select Thana");
		Cursor c = db.rawQuery("SELECT * FROM thana ORDER BY thana_name COLLATE NOCASE ASC");
		if (c != null) {
			if (c.moveToFirst()) {
				do {

					String thana_id = c.getString(c.getColumnIndex("thana_id"));
					String thana_name = c.getString(c.getColumnIndex("thana_name"));

					listThanaId.add(thana_id);
					listThanaName.add(thana_name);

				} while (c.moveToNext());
			}

			ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(OutleReturnNCPSOListActivity.this,R.layout.spinner_text, listThanaName);
			dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
			ThanaSp.setAdapter(dataAdapter);
		}
	}


	private void MarketParse(String Thana_ID)
	{

		MarketID.clear();
		MarketName.clear();

		MarketID.add("0");
		MarketName.add("All");

		Cursor c = db.rawQuery("SELECT * FROM markets where isDeactivated!='1' and thana_id="+"'"+Thana_ID+"' ORDER BY market_name COLLATE NOCASE ASC");
		if (c != null) {
			if (c.moveToFirst()) {
				do {

					String Market_Id = c.getString(c.getColumnIndex("market_id"));
					String Market_Name = c.getString(c.getColumnIndex("market_name"));

					MarketID.add(Market_Id);
					MarketName.add(Market_Name);

				} while (c.moveToNext());
			}

			ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(OutleReturnNCPSOListActivity.this,R.layout.spinner_text, MarketName);
			dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
			MarketSp.setAdapter(dataAdapter);
		}

	}

	
	
	


	private void OutletTableParse(String MarketID)
	{

		OutletID.clear();
		OutletCode.clear();
		OutletName.clear();
		
		OutletID.add("0");
		OutletName.add("All");

		
		Cursor c = db.rawQuery("SELECT * FROM outlets where market_id="+"'"+MarketID+"' and isDeactivated!='1' ORDER BY outlet_name COLLATE NOCASE ASC");
		if (c != null) {
			if (c.moveToFirst()) {
				do {

					String outlet_id = c.getString(c.getColumnIndex("outlet_id"));
					String outlet_code = c.getString(c.getColumnIndex("outlet_code"));
					String outlet_name = c.getString(c.getColumnIndex("outlet_name"));

					OutletID.add(outlet_id);
					OutletCode.add(outlet_code);
					OutletName.add(outlet_name);

				} while (c.moveToNext());
			}

			ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(OutleReturnNCPSOListActivity.this,R.layout.spinner_text, OutletName);
			dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
			OutletSp.setAdapter(dataAdapter);
		}

	}
	


	
	private void ProductDisplayListView(String outletId) {
		 
		Log.e("****************", "&&&&=====++++++++++++++++==&&&&"+OutletID);
		ItemListFromDB.clear();
		
		Log.e("UUUUUUUUUUUUUUUUUUU", "UUUUUUUUUUUUUUUUU" +FromDate);
		Log.e("UUUUUUUUUUUUUUUUUUU", "UUUUUUUUUUUUUUUUU" +ToDate);
		
		String query="";
		if(!_OutletID.equals("0"))
		 query="SELECT * FROM ncp_returns WHERE outlet_id='"+outletId+"' AND challan_date>='"+FromDateEd.getText().toString()+"' and challan_date<='"+ ToDateEd.getText().toString()+"' and provide_quantity='0'";
		else
		 query="SELECT * FROM ncp_returns WHERE challan_date>='"+FromDateEd.getText().toString()+"' and challan_date<='"+ ToDateEd.getText().toString()+"'  and provide_quantity='0'";
	
			
			Cursor c = db.rawQuery(query);
			Log.e("query", query);
			Log.e("CursorReturnCountFor000", "............."+c.getCount());
			
			
			if (c != null) {
				if (c.moveToFirst()) {
					do {
						String outlet_id = c.getString(c.getColumnIndex("outlet_id"));
						String product_id = c.getString(c.getColumnIndex("product_id"));
						String quantity = c.getString(c.getColumnIndex("quantity"));
						String ret_quantity = c.getString(c.getColumnIndex("provide_quantity"));
						String batch_no = c.getString(c.getColumnIndex("batch_no"));
						String expire_date = c.getString(c.getColumnIndex("expire_date"));
						String ispush = c.getString(c.getColumnIndex("isPushed"));
						String challan_date = c.getString(c.getColumnIndex("challan_date"));
						String id = c.getString(c.getColumnIndex("_id"));
						String remarks = c.getString(c.getColumnIndex("remarks"));
						String remarks_type = c.getString(c.getColumnIndex("remarks_type"));

						
						if(!quantity.equalsIgnoreCase(""))
						{
							double qty=Double.parseDouble(quantity);
							double ret_qty=Double.parseDouble(ret_quantity);
							if(qty>ret_qty)
							{
						    HashMap<String, String> product_list_map = new HashMap<String, String>();
							product_list_map.put("outlet_id",outlet_id);
							product_list_map.put("outlet_name","");
							product_list_map.put("product_id",product_id);
							product_list_map.put("product_name","");
							product_list_map.put("quantity",quantity);
							product_list_map.put("batch_no",batch_no);
							product_list_map.put("expire_date",expire_date);
							product_list_map.put("ispush",ispush);
							product_list_map.put("challan_date",challan_date);
							product_list_map.put("remarks",remarks);
							product_list_map.put("remarks_type",remarks_type);
							product_list_map.put("id",id);
							ItemListFromDB.add(product_list_map);
							}
						}
						
					} while (c.moveToNext());
				}
				
				
			
			}

			
			  dataAdapter = new OutleReturnNCPSOListAdaper(this, ItemListFromDB, getPreference("SO"));
			  List_For_Return_Manager.setAdapter(dataAdapter);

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
	                 
	            
	            ProductDisplayListView(_OutletID);	           }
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
	            
	            ProductDisplayListView(_OutletID);
	           }
	        };


	
	
	
	
	
	@Override
	public void onClick(View v) {
		// TODO Auto-generated method stub

		if(v.getId()==R.id.btn_back)
		{

			Intent idd = new Intent(OutleReturnNCPSOListActivity.this, SO_Product_Return_NCP_ListActivity.class);
			startActivity(idd);
			finish();
		}

		else if(v.getId()==R.id.btn_home){ 
			Intent intent = new Intent(OutleReturnNCPSOListActivity.this, MainActivity.class);
			startActivity(intent);
			finish();  
		}
		
	}

	public void initiateButtons(Button btn, int id)
	{ 
		btn = (Button) findViewById(id);
		btn.setOnClickListener((OnClickListener) this);  
	}


	@Override
	public boolean onKeyDown(int keyCode, KeyEvent event) {
		// TODO Auto-generated method stub
		if(keyCode==KeyEvent.KEYCODE_BACK)
		{
			Intent idd = new Intent(OutleReturnNCPSOListActivity.this, SO_Product_Return_NCP_ListActivity.class);
			startActivity(idd);
			finish();
			return true;
		}
		return super.onKeyDown(keyCode, event);

	}
	
	


	

}
