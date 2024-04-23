package com.arena.smc.sales;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;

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
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.LinearLayout.LayoutParams;
import android.widget.Toast;

import com.arena.smc.adaper.MarketReturnProductDetailsAdaper;
import com.arena.smc.adaper.ProductNameForAddVehicleAdaper;
import com.arena.smc.adaper.ProductNameForAddVehicleDeatils;
import com.arena.smc.util.ParentActivity;
import com.arena.smc.util.TempData;



public class OutleReturnNCPSOListDetailsActivity extends ParentActivity  implements OnClickListener{

	MarketReturnProductDetailsAdaper Adapter;
	ListView list_add_vehicle_details;
	
	private Button btnBack, btnHome;
	TextView HeaderTitleTv, CodeNoTv;
	Button SubmitBtn;
	
	ArrayList<HashMap<String, String>> ItemListFromDB = new ArrayList<HashMap<String, String>>();
	
	String expireDate,batchNo="",OutletName = "", Quantity = "", ProductName="", ProvideQuantity, OutletId,ProductId="",challan_date="",id="",remarks="",remarks_type="";
	EditText etBatch,etQuantity,etRemarks;
	Button etExpire,btnCurrentDate;
	TextView txtOutlet,txtDate,txtProductName,market,thana;
	private DatePickerDialog CurrentDatePickerDialog;
	Button btnDelete;
	 private int year1;
	 private int month1;
	 private int day1;
	 int pos=0;
	 Spinner remarkssp;
	 static final int DATE_PICKER_ID1 = 1111; 
	 
	DatabaseHandler db;
	private SimpleDateFormat dateFormatter;

	ArrayList<String> remark_id_list = new ArrayList<>();

	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		requestWindowFeature(Window.FEATURE_NO_TITLE);
		setContentView(R.layout.ncp_collections_edit);
		
		db=new DatabaseHandler(this);
		Bundle b = getIntent().getExtras();
		OutletId = b.getString("outlet_id");
		OutletName = b.getString("outlet_name");
		ProductName = b.getString("product_name");
		Quantity = b.getString("quantity");
		ProductId = b.getString("product_id");
		batchNo = b.getString("batch_no");
		expireDate = b.getString("expire_date");
		challan_date = b.getString("challan_date");
		id = b.getString("id");
		remarks = b.getString("remarks");
		remarks_type = b.getString("remarks_type");

		DisplayMetrics dm = new DisplayMetrics();
		getWindowManager().getDefaultDisplay().getMetrics(dm);
		int width=dm.widthPixels/20;

		TextView txtUser=(TextView)findViewById(R.id.txtUser);
		txtUser.setText(getPreference("UserName"));

		
		list_add_vehicle_details = (ListView)findViewById(R.id.list_add_vehicle_details);
		HeaderTitleTv = (TextView)findViewById(R.id.txtTitleName);
		CodeNoTv = (TextView)findViewById(R.id.txtSOCode);
		remarkssp = (Spinner)findViewById(R.id.remarks);
		HeaderTitleTv.setText("NCP Collection");
		CodeNoTv.setText(getPreference("SO"));
		
		initiateButtons(btnBack, R.id.btn_back);
		initiateButtons(btnHome, R.id.btn_home);



		txtOutlet = (TextView)findViewById(R.id.txtOutlet);
		market = (TextView)findViewById(R.id.market);
		thana = (TextView)findViewById(R.id.thana);
		txtDate = (TextView)findViewById(R.id.txtDate);
		txtProductName = (TextView)findViewById(R.id.txtProductName);

		etBatch=(EditText)findViewById(R.id.etBatch);
		btnCurrentDate=(Button)findViewById(R.id.btnStartDate);
		etExpire=(Button)findViewById(R.id.etExpire);
		etQuantity=(EditText)findViewById(R.id.etQuantity);
		etRemarks=(EditText)findViewById(R.id.etRemarks);

		btnCurrentDate.setText(challan_date);

		dateFormatter = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
		setDateTimeField();


	    Cursor c=db.rawQuery("SELECT product_name FROM products WHERE product_id="+ProductId);
	    
	    if(c!=null)
	    {
	    	if(c.moveToFirst())
	    	{
	    		do{
	    			txtProductName.setText(c.getString(0));
	    		}while(c.moveToNext());
	    	}
	    }
	    
	    Log.e("OutletId", "........."+OutletId);
	    Cursor c1=db.rawQuery("SELECT t.thana_name,o.outlet_name,m.market_name FROM  outlets as o inner join markets as m on o.market_id=m.market_id inner join thana as t on m.thana_id==t.thana_id WHERE outlet_id='"+OutletId+"'");
	    
	    Log.e("Outlet Name Query", ",,,,,"+c1.getCount());
	    if(c1!=null)
	    {
	    	if(c1.moveToFirst())
	    	{
	    		do{
	    			txtOutlet.setText("Outlet Name:"+c1.getString(1));
	    			market.setText("Market Name:"+c1.getString(2));
	    			thana.setText("Thana Name:"+c1.getString(0));
	    		}while(c1.moveToNext());
	    	}
	    }

		
		
		txtDate.setText("Date: "+expireDate);
		etBatch.setText(batchNo);
		etExpire.setText(expireDate);
		etQuantity.setText(Quantity);
		
		
		
		
		btnDelete=(Button)findViewById(R.id.btnDelete);
		
		btnDelete.setOnClickListener(new OnClickListener() {
			
			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub
				db.excQuery("DELETE FROM ncp_returns WHERE product_id='"+ProductId+"'");
				Intent idn = new Intent( OutleReturnNCPSOListDetailsActivity.this, OutleReturnNCPSOListActivity.class);
				startActivity(idn);
				finish();

			}
		});
		
		
		SubmitBtn = (Button)findViewById(R.id.btnNext);
		SubmitBtn.setOnClickListener(new OnClickListener() {
			
			@Override
			public void onClick(View v) {
				// TODO Aurto-generated method stub
					db.excQuery("UPDATE  ncp_returns SET remarks='"+etRemarks.getText().toString()+"', batch_no='"+etBatch.getText().toString()+"', expire_date='"+etExpire.getText().toString()+"', quantity='"+etQuantity.getText().toString()+"', isStored='0', challan_date ='"+btnCurrentDate.getText().toString()+"' WHERE product_id='"+ProductId+"' and _id='"+id+"'");
					
					Log.e("Edit Query NCP:", "UPDATE  ncp_returns SET remarks='"+etRemarks.getText().toString()+"', batch_no='"+etBatch.getText().toString()+"', expire_date='"+etExpire.getText().toString()+"', quantity='"+etQuantity.getText().toString()+"' WHERE product_id="+ProductId);
					Intent idn = new Intent( OutleReturnNCPSOListDetailsActivity.this, OutleReturnNCPSOListActivity.class);
					startActivity(idn);
					finish();
			}
		});
		
		
		
		etExpire.setOnClickListener(new OnClickListener() {
			
			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub
//				pos=position;
			    final Calendar c = Calendar.getInstance();
		        year1  = c.get(Calendar.YEAR);
		        month1 = c.get(Calendar.MONTH);
		        day1   = c.get(Calendar.DAY_OF_MONTH);

				
				Log.e("Called", "Date Picker!");
				new DatePickerDialog(OutleReturnNCPSOListDetailsActivity.this, dateListener, year1, month1,
                        day1).show();			
				
			}
		});

		getremarksList();

		etRemarks.setText(remarks);
	}
	
	
	
	
	DatePickerDialog.OnDateSetListener dateListener =  new DatePickerDialog.OnDateSetListener() {

        @Override
        public void onDateSet(DatePicker view, int selectedYear, int selectedMonth,
                int selectedDay) {
            // TODO Auto-generated method stub
        
	            year1  = selectedYear;
	            month1 = selectedMonth;
	            day1  = selectedDay;
	            String day="",month="", MONTH="";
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

	            if(month.equals("01"))
		           {
		        	   MONTH = "Jan";
		           }
		           else if(month.equals("02"))
		           {
		        	   MONTH = "Feb";
		           }
		           else if(month.equals("03"))
		           {
		        	   MONTH = "Mar";
		           }
		           else if(month.equals("04"))
		           {
		        	   MONTH = "Apr";
		           }
		           else if(month.equals("05"))
		           {
		        	   MONTH = "May";
		           }
		           else if(month.equals("06"))
		           {
		        	   MONTH = "Jun";
		           }
		           else if(month.equals("07"))
		           {
		        	   MONTH = "Jul";
		           }
		           else if(month.equals("08"))
		           {
		        	   MONTH = "Aug";
		           }
		           else if(month.equals("09"))
		           {
		        	   MONTH = "Sep";
		           }
		           else if(month.equals("10"))
		           {
		        	   MONTH = "Oct";
		           }
		           else if(month.equals("11"))
		           {
		        	   MONTH = "Nov";
		           }
		           else if(month.equals("12"))
		           {
		        	   MONTH = "Dec";
		           }
	            
	            String date=MONTH+"-"+String.valueOf(year1).substring(2,4);
	            etExpire.setText(date);
	            
				/*TempData.RerurnProductDetails.get(pos).put("expire_date", date);
				itemListContent.get(pos).put("expire_date", date);
               notifyDataSetChanged();*/
	            
	   
	          
        }
        
        

 }; 



protected Dialog onCreateDialog(int id){
    switch(id) {
    case DATE_PICKER_ID1:
        return new DatePickerDialog(OutleReturnNCPSOListDetailsActivity.this, dateListener, year1, month1, day1);

    }
    return null;

}


	private void getremarksList() {

		ArrayList<String> remark_list = new ArrayList<>();

		Cursor c = db.rawQuery("select * from ncp_remarks_list");
		c.moveToFirst();
		if (c.getCount()>0 && c!=null)
		{
			for (int i=0 ; i<c.getCount() ; i++){

				remark_list.add(c.getString(1));
				remark_id_list.add(c.getString(c.getColumnIndex("remarks_id")));
				c.moveToNext();
			}
		}
		ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(this,R.layout.spinner_text, remark_list);
		dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
		remarkssp.setAdapter(dataAdapter);

		remarkssp.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
			@Override
			public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
				//etRemarks.setText(remark_list.get(i));
			}

			@Override
			public void onNothingSelected(AdapterView<?> adapterView) {

			}
		});

		Log.e("remarks",remark_list.indexOf(remarks)+" "+remarks);

		if (remark_id_list.indexOf(remarks_type)>-1)
		remarkssp.setSelection(remark_id_list.indexOf(remarks_type));
		else
			remarkssp.setSelection(0);

	}
	
	@Override
	public boolean onKeyDown(int keyCode, KeyEvent event) {
		// TODO Auto-generated method stub
		if(keyCode==KeyEvent.KEYCODE_BACK)
		{
			Intent idd = new Intent(OutleReturnNCPSOListDetailsActivity.this, OutleReturnNCPSOListActivity.class);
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

			Intent idd = new Intent(OutleReturnNCPSOListDetailsActivity.this, OutleReturnNCPSOListActivity.class);
			startActivity(idd);
			finish();
		}

		else if(v.getId()==R.id.btn_home){ 
			Intent intent = new Intent(OutleReturnNCPSOListDetailsActivity.this, MainActivity.class);
			startActivity(intent);
			finish();  
		}

		if(v == btnCurrentDate) {
			CurrentDatePickerDialog.show();
		}

	}

	private void setDateTimeField() {
		btnCurrentDate.setOnClickListener(this);


		Calendar newCalendar = Calendar.getInstance();
		CurrentDatePickerDialog = new DatePickerDialog(this, new DatePickerDialog.OnDateSetListener() {

			public void onDateSet(DatePicker view, int year, int monthOfYear, int dayOfMonth) {
				Calendar newDate = Calendar.getInstance();
				newDate.set(year, monthOfYear, dayOfMonth);

//	                savePreference("FromDate", );
				btnCurrentDate.setText(dateFormatter.format(newDate.getTime()));


			}

		},newCalendar.get(Calendar.YEAR), newCalendar.get(Calendar.MONTH), newCalendar.get(Calendar.DAY_OF_MONTH));




	       /* Intent idn = new Intent(SO_TargetActivity.this, SO_TargetActivity.class);
			 startActivity(idn);
			 finish();*/
	}
}
