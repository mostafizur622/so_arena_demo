package com.arena.smc.sales;

import java.lang.reflect.Array;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;



import java.util.Locale;
import java.util.concurrent.TimeUnit;

import com.arena.smc.adaper.AdapterForLadger;
import com.arena.smc.adaper.AdpaterForGiftReport;
import com.arena.smc.util.ParentActivity;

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
import android.widget.AdapterView.OnItemSelectedListener;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.LinearLayout.LayoutParams;

public class ReportGiftItemIssueReport extends ParentActivity implements  OnClickListener{
	
	private Button btnBack, btnHome;
	TextView HeaderTitleTv, CodeNoTv;
	
	Button FromDateEd,ToDateEd,btnSearch;
	ListView listView;
	
	 static final int DATE_PICKER_ID1 = 1111; 
	 static final int DATE_PICKER_ID2 = 2222; 

	 private int year1;
	 private int month1;
	 private int day1;
	 private int year2;
	 private int month2;
	 private int day2;
	 AdpaterForGiftReport adapter;
	 ArrayList<HashMap<String, String>> Data;
      ArrayList<HashMap<String, String>> listGiftTable;
      Spinner spGift;
      
      private DatePickerDialog fromDatePickerDialog;
	    private DatePickerDialog toDatePickerDialog;
	    
	    private SimpleDateFormat dateFormatter;

	    DatabaseHandler db;
	    
	    ArrayList<HashMap<String,String>> giftItem=new ArrayList<HashMap<String,String>>();
	
	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		requestWindowFeature(Window.FEATURE_NO_TITLE);
		setContentView(R.layout.gift_report);
		
		db=new DatabaseHandler(this);
		
		HeaderTitleTv = (TextView)findViewById(R.id.txtTitleName);
		CodeNoTv = (TextView)findViewById(R.id.txtSOCode);
		HeaderTitleTv.setText("Gift Item Issue Report");
		CodeNoTv.setText(getPreference("FiscalYearID"));
		
		initiateButtons(btnBack, R.id.btn_back);
		initiateButtons(btnHome, R.id.btn_home); 

		DisplayMetrics dm = new DisplayMetrics();
		getWindowManager().getDefaultDisplay().getMetrics(dm);
		int width=dm.widthPixels/22;


		LinearLayout layout = (LinearLayout)findViewById(R.id.layoutBg);
		LayoutParams params = new LayoutParams(LayoutParams.MATCH_PARENT,LayoutParams.MATCH_PARENT);            
		params.setMargins(width, 0, width, 0); 
		layout.setLayoutParams(params);
		
		
		ViewInitializationAndAction();
		
		TextView txtUser=(TextView)findViewById(R.id.txtUser);
		txtUser.setText(getPreference("UserName"));

	}
	
	private void ViewInitializationAndAction() {
		// TODO Auto-generated method stub
		FromDateEd=(Button)findViewById(R.id.FromDateEd);
		ToDateEd=(Button)findViewById(R.id.ToDateEd);
		btnSearch=(Button)findViewById(R.id.btnSearch);
		listView=(ListView)findViewById(R.id.list);
		spGift=(Spinner)findViewById(R.id.spGift);
	
		
		
		
		
		ArrayList<String> list1 = new ArrayList<String>();
		list1.add("All");
		
		
		Cursor c=db.rawQuery("SELECT P.product_name,GID.product_id FROM gift_issue_details GID LEFT JOIN products P ON(GID.product_id=P.product_id) GROUP BY GID.product_id");
		
		HashMap<String,String> map=new HashMap<String,String>();
		map.put("product_id","0");
		map.put("name", "");
		giftItem.add(map);

		
		if(c!=null)
		{
			
			if(c.moveToFirst())
			{
				do{
					HashMap<String,String> map1=new HashMap<String,String>();
					map1.put("product_id", c.getString(1));
					map1.put("name", c.getString(0));
					giftItem.add(map1);
					list1.add(c.getString(0));
				}while(c.moveToNext());
			}
		}
		
		
		ArrayAdapter<String> dataAdapter1 = new ArrayAdapter<String>(this,
				R.layout.spinner_text, list1);
		dataAdapter1.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
			spGift.setAdapter(dataAdapter1);
			
			spGift.setOnItemSelectedListener(new OnItemSelectedListener() {

				@Override
				public void onItemSelected(AdapterView<?> arg0, View arg1,
						int arg2, long arg3) {
					// TODO Auto-generated method stub
					
					ShowAllData(giftItem.get(arg2).get("product_id"));
					
				}

				@Override
				public void onNothingSelected(AdapterView<?> arg0) {
					// TODO Auto-generated method stub
					
				}
			});
			
			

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


		 setDateTimeField();
		

			
		Log.e("Hello", "Hello");
	

	
		
	}

	
	
	
	private void ShowAllData(String ID)
	{
         String FromDate=FromDateEd.getText().toString();
         String EndDate=ToDateEd.getText().toString();
     
        
        String query1="";
             if(!ID.equalsIgnoreCase("0"))
              //query1="SELECT GI.gift_issue_date,O.outlet_name,P.product_name, GID.quantity, GI.memo_no FROM gift_issue_details GID LEFT JOIN products P ON(GID.product_id=P.product_id) LEFT JOIN outlets O ON(GI.outlet_id=O.outlet_id) LEFT JOIN gift_issue GI ON (GI.gift_issue_id = GID.gift_issue_id)" +"WHERE GI.gift_issue_date between "+"'"+FromDate+"'"+" AND  "+"'"+EndDate+"' AND GID.product_id="+giftItem.get(spGift.getSelectedItemPosition()).get("product_id");
             //else
             //query1="SELECT GI.gift_issue_date,O.outlet_name,P.product_name, GID.quantity, GI.memo_no FROM gift_issue GI LEFT JOIN products P ON(GI.product_id=P.product_id) LEFT JOIN outlets O ON(GI.outlet_id=O.outlet_id) " +"WHERE GI.gift_issue_date between "+"'"+FromDate+"'"+" AND  "+"'"+EndDate+"'";
  	 
           /*  query1="SELECT GI.gift_issue_date,O.outlet_name,P.product_name, GID.quantity, GI.memo_no, P.product_id,  GI.gift_issue_id, GI.isPushed FROM gift_issue_details GID INNER JOIN products P ON(GID.product_id=P.product_id) INNER JOIN outlets O ON(GI.outlet_id=O.outlet_id) INNER JOIN gift_issue GI ON (GI.gift_issue_id = GID.gift_issue_id) "+"WHERE GI.gift_issue_date between "+"'"+FromDate+"'"+" AND  "+"'"+EndDate+"' AND GID.product_id="+giftItem.get(spGift.getSelectedItemPosition()).get("product_id") ;
        else
        	query1="SELECT GI.gift_issue_date,O.outlet_name,P.product_name, GID.quantity, GI.memo_no, P.product_id, GI.gift_issue_id, GI.isPushed FROM gift_issue_details GID INNER JOIN products P ON(GID.product_id=P.product_id) INNER JOIN outlets O ON(GI.outlet_id=O.outlet_id) INNER JOIN gift_issue GI ON (GI.gift_issue_id = GID.gift_issue_id) "+"WHERE GI.gift_issue_date between "+"'"+FromDate+"'"+" AND  "+"'"+EndDate+"'" ;	
*/
				 query1="SELECT GID._id, GI.gift_issue_date,O.outlet_name,P.product_name, GID.quantity, GI.memo_no, P.product_id,  GI.gift_issue_id, GI.isPushed FROM gift_issue_details GID INNER JOIN products P ON(GID.product_id=P.product_id) INNER JOIN outlets O ON(GI.outlet_id=O.outlet_id) INNER JOIN gift_issue GI ON (GI.gift_issue_id = GID.gift_issue_id) "+"WHERE GI.gift_issue_date>="+"'"+FromDate+"'"+" and GI.gift_issue_date <="+"'"+EndDate+"' AND GID.product_id='"+giftItem.get(spGift.getSelectedItemPosition()).get("product_id")+"' order by GID._id DESC" ;
			 else
				 query1="SELECT GID._id, GI.gift_issue_date,O.outlet_name,P.product_name, GID.quantity, GI.memo_no, P.product_id, GI.gift_issue_id, GI.isPushed FROM gift_issue_details GID INNER JOIN products P ON(GID.product_id=P.product_id) INNER JOIN outlets O ON(GI.outlet_id=O.outlet_id) INNER JOIN gift_issue GI ON (GI.gift_issue_id = GID.gift_issue_id) "+"WHERE GI.gift_issue_date>="+"'"+FromDate+"'"+" and GI.gift_issue_date <="+"'"+EndDate+"' order by GID._id DESC" ;

		Cursor  cursor = db.rawQuery(query1);
		Log.e("query1",query1);
		
		 Data= new  ArrayList<HashMap<String, String>>();
			
		    try {

	            if (cursor.moveToFirst()) {
	                do {
	                	HashMap<String, String> map= new HashMap<String, String>();
	                    map.put("date", cursor.getString(cursor.getColumnIndex("gift_issue_date")));
	                    map.put("id", cursor.getString(cursor.getColumnIndex("_id")));
	                    map.put("outlet", cursor.getString(cursor.getColumnIndex("outlet_name")));
	                    map.put("item", cursor.getString(cursor.getColumnIndex("product_name")));
	                    map.put("qty", cursor.getString(cursor.getColumnIndex("quantity")));
	                    map.put("memo", cursor.getString(cursor.getColumnIndex("memo_no")));
	                    map.put("product_id", cursor.getString(cursor.getColumnIndex("product_id")));
	                    map.put("gift_issue_id", cursor.getString(cursor.getColumnIndex("gift_issue_id")));
//	                    map.put("isPushed", cursor.getString(cursor.getColumnIndex("isPushed")));
	                   
	                    Log.e("map",""+map.toString());
	                    Data.add(map);
	                } while (cursor.moveToNext());
	            }

	        	adapter=new AdpaterForGiftReport(ReportGiftItemIssueReport.this,Data);
	    	    listView.setAdapter(adapter);
	    	    
	        } finally {
	            try { cursor.close(); } catch (Exception ignore) {}
	        }

		
	
	}
	
	
	@Override
	public boolean onKeyDown(int keyCode, KeyEvent event) {
		// TODO Auto-generated method stub
		if(keyCode==KeyEvent.KEYCODE_BACK)
		{
			Intent idd = new Intent(ReportGiftItemIssueReport.this, ReportList.class);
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

			Intent idd = new Intent(ReportGiftItemIssueReport.this, ReportList.class);
			startActivity(idd);
			finish();
		}

		else if(v.getId()==R.id.btn_home){ 
			Intent intent = new Intent(ReportGiftItemIssueReport.this, MainActivity.class);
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
                FromDateEd.setText(dateFormatter.format(newDate.getTime()));
				Log.e("","dateFormatter: "+ dateFormatter.format(newDate.getTime()));
                ShowAllData(giftItem.get(spGift.getSelectedItemPosition()).get("product_id"));


            }
 
        },newCalendar.get(Calendar.YEAR), newCalendar.get(Calendar.MONTH), newCalendar.get(Calendar.DAY_OF_MONTH));

		long currentmili = System.currentTimeMillis();
		Long fourtyDAYS =  TimeUnit.DAYS.toMillis(40);
		Long value = currentmili - TimeUnit.DAYS.toMillis(40);

		Log.e("value",value+" fourty days"+fourtyDAYS+"cmils :"+currentmili);
		fromDatePickerDialog.getDatePicker().setMinDate(value);

        toDatePickerDialog = new DatePickerDialog(this, new OnDateSetListener() {
 
            public void onDateSet(DatePicker view, int year, int monthOfYear, int dayOfMonth) {
                Calendar newDate = Calendar.getInstance();
                newDate.set(year, monthOfYear, dayOfMonth);
                ToDateEd.setText(dateFormatter.format(newDate.getTime()));

				Log.e("","dateFormatter: "+ dateFormatter.format(newDate.getTime()));

                ShowAllData(giftItem.get(spGift.getSelectedItemPosition()).get("product_id"));
                
                
            }
 
        },newCalendar.get(Calendar.YEAR), newCalendar.get(Calendar.MONTH), newCalendar.get(Calendar.DAY_OF_MONTH));
 }

}
