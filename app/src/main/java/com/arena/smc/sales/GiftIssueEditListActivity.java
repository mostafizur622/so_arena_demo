package com.arena.smc.sales;

import java.lang.reflect.Array;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;



import java.util.Locale;

import com.arena.smc.adaper.AdapterForGiftIssueEditList;
import com.arena.smc.adaper.AdapterForLadger;
import com.arena.smc.adaper.AdapterForSalesReport;
import com.arena.smc.util.ParentActivity;

import android.app.Activity;
import android.app.DatePickerDialog;
import android.app.Dialog;
import android.app.DatePickerDialog.OnDateSetListener;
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
import android.widget.SimpleCursorAdapter;
import android.widget.TextView;
import android.widget.LinearLayout.LayoutParams;

public class GiftIssueEditListActivity extends ParentActivity implements  OnClickListener{
	
	private Button btnBack, btnHome;
	TextView HeaderTitleTv, CodeNoTv;


	private DatePickerDialog fromDatePickerDialog;
	private DatePickerDialog toDatePickerDialog;

	private SimpleDateFormat dateFormatter;

	ArrayList<HashMap<String, String>> ItemListFromDB = new ArrayList<HashMap<String, String>>();
	    
	ListView listView;

	AdapterForGiftIssueEditList adapter;
	 ArrayList<HashMap<String, String>> Data;
	 DatabaseHandler db;
	Button FromDateEd,ToDateEd;
//	Button FromDate,ToDate;
	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		requestWindowFeature(Window.FEATURE_NO_TITLE);
		setContentView(R.layout.gift_issue_edit_list);
		db=new DatabaseHandler(this);
		
		TextView txtUser=(TextView)findViewById(R.id.txtUser);
		txtUser.setText(getPreference("UserName"));

		HeaderTitleTv = (TextView)findViewById(R.id.txtTitleName);
		CodeNoTv = (TextView)findViewById(R.id.txtSOCode);
		HeaderTitleTv.setText("Gift Issue Edit List");
		CodeNoTv.setText(getPreference("FiscalYearID"));

		FromDateEd=(Button)findViewById(R.id.FromDateEd);
		ToDateEd=(Button)findViewById(R.id.ToDateEd);
		
		initiateButtons(btnBack, R.id.btn_back);
		initiateButtons(btnHome, R.id.btn_home); 

		DisplayMetrics dm = new DisplayMetrics();
		getWindowManager().getDefaultDisplay().getMetrics(dm);
		int width=dm.widthPixels/23;
	   
		listView=(ListView)findViewById(R.id.list);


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
		String Year = parts[0];  // 004
		String Month = parts[1];  // 004



//		FromDateEd.setText("01/"+Month+"/"+Year);
		FromDateEd.setText(Year+"-"+Month+"-01");
		ToDateEd.setText(sdf.format(lastDayOfMonth));

//	    MSC_Products();
//		 dateFormatter = new SimpleDateFormat("dd/MM/yyyy", Locale.US);
		dateFormatter = new SimpleDateFormat("yyyy-MM-dd", Locale.US);



		
		
		
		Cursor c6 =db.rawQuery("SELECT gift_issue_id FROM gift_issue where memo_no==''");
		if (c6 != null) {
			if (c6.moveToFirst()) {
				do {
					String _giid= c6.getString(0);
					
					 Log.e("-------_giid------", "++++++++++++++"+_giid);
					 
					  String _giidd="";
					
					Cursor c5 =db.rawQuery("SELECT gift_issue_id FROM gift_issue_details where gift_issue_id='"+_giid+"'");
					 Log.e("-------_giidd------", "UUUUUUUUUU c5 "+c5.toString());
					if (c5 != null) {
						if (c5.moveToFirst()) {
							do {
								
								 _giidd= c5.getString(0);
								 Log.e("-------_giidd------", "***********"+_giidd);
								
								
							} while (c5.moveToNext());
						}

					}					
					
					
					 if(_giidd=="")
						{
							
						 Log.e("-------_giidd------", "UUUUUUUUUU"+_giidd);
							db.deleteRow("gift_issue", _giid);
						}
					
					
				} while (c6.moveToNext());
			}
		}

		DataView();
		setDateTimeField();

	
	}
	
	private void DataView()
	{
		
		
		
		
		ItemListFromDB.clear();

		String FromDate=FromDateEd.getText().toString();
		String EndDate=ToDateEd.getText().toString();

		String QRY = "SELECT GI.gift_issue_id, GI.gift_issue_date, O.outlet_name, O.market_id FROM gift_issue GI INNER JOIN outlets O ON(O.outlet_id = GI.outlet_id) where GI.gift_issue_date>="+"'"+FromDate+"'"+" and GI.gift_issue_date <="+"'"+EndDate+"' AND GI.memo_no=='' GROUP BY GI.gift_issue_id  ORDER BY GI.gift_issue_date DESC";

		Log.e("QRY: ", "QRY: "+QRY);
		Cursor c =db.rawQuery(QRY);
//		Cursor c =db.rawQuery("SELECT GI.gift_issue_id, GI.gift_issue_date, O.outlet_name, O.market_id FROM gift_issue GI INNER JOIN outlets O ON(O.outlet_id = GI.outlet_id) GROUP BY GI.gift_issue_id");
	
		//Cursor c =myDB.rawQuery("SELECT * FROM memos ",null);//where memo_date>="+"'"+FromDateEd.getText().toString()+"'"+" and memo_date <="+"'"+ToDateEd.getText().toString()+"'", null);

		
		Log.e("sdf", "Heeeeeeeeeeeeello");
		Log.e("Size:",String.valueOf(c.getCount()));
		
		if (c != null) {
			if (c.moveToFirst()) {
				do {

					HashMap<String, String> product_list_map = new HashMap<String, String>();

				       String marketName="";
				      String outletNameQ= "SELECT market_name FROM markets WHERE market_id='"+c.getString(c.getColumnIndex("market_id"))+"'";
				        Cursor cursor=db.rawQuery(outletNameQ);
				        if(cursor!=null)
				        {
				        	if(cursor.moveToFirst())
				        	{
				        		do{
				        			Log.e("MEEEEEEEE:", cursor.getString(0));
				        			marketName=cursor.getString(0);
				        		}while(cursor.moveToNext());
				        	}
				        }


	        	    String date=DateFormatedConverter(c.getString(c.getColumnIndex("gift_issue_date")));
					product_list_map.put("date",date);
					product_list_map.put("outletName",c.getString(c.getColumnIndex("outlet_name")));
					product_list_map.put("marketName",marketName);
					product_list_map.put("gift_issue_id",c.getString(c.getColumnIndex("gift_issue_id")));
					

					ItemListFromDB.add(product_list_map);


				} while (c.moveToNext());
			}


		}
		
		 adapter=new AdapterForGiftIssueEditList(GiftIssueEditListActivity.this,ItemListFromDB);
		  listView.setAdapter(adapter);

	}
	
	
	
	

	  

	
	@Override
	public boolean onKeyDown(int keyCode, KeyEvent event) {
		// TODO Auto-generated method stub
		if(keyCode==KeyEvent.KEYCODE_BACK)
		{
			Intent idd = new Intent(GiftIssueEditListActivity.this, SO_AccountEditAllActivity.class);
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

			Intent idd = new Intent(GiftIssueEditListActivity.this, SO_AccountEditAllActivity.class);
			startActivity(idd);
			finish();
		}

		else if(v.getId()==R.id.btn_home){ 
			Intent intent = new Intent(GiftIssueEditListActivity.this, MainActivity.class);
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
				Log.e("","dateFormatter: "+ dateFormatter.format(newDate.getTime()));
				DataView();


			}

		},newCalendar.get(Calendar.YEAR), newCalendar.get(Calendar.MONTH), newCalendar.get(Calendar.DAY_OF_MONTH));

		toDatePickerDialog = new DatePickerDialog(this, new OnDateSetListener() {

			public void onDateSet(DatePicker view, int year, int monthOfYear, int dayOfMonth) {
				Calendar newDate = Calendar.getInstance();
				newDate.set(year, monthOfYear, dayOfMonth);
				ToDateEd.setText(dateFormatter.format(newDate.getTime()));

				Log.e("","dateFormatter: "+ dateFormatter.format(newDate.getTime()));

				DataView();


			}

		},newCalendar.get(Calendar.YEAR), newCalendar.get(Calendar.MONTH), newCalendar.get(Calendar.DAY_OF_MONTH));
	}
}
