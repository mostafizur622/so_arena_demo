package com.arena.smc.sales;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;

import com.arena.smc.adaper.Market_Name_Adapter;
import com.arena.smc.adaper.ProductNameForAddVehicleDeatils;
import com.arena.smc.util.ParentActivity;

import android.app.Activity;
import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.Window;
import android.widget.AdapterView;
import android.widget.AdapterView.OnItemClickListener;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.SimpleCursorAdapter;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.AdapterView.OnItemSelectedListener;
import android.widget.LinearLayout.LayoutParams;

public class SO_VisitPlanActivity extends ParentActivity implements OnClickListener{
	
	private Button btnBack, btnHome;
	TextView HeaderTitleTv, CodeNoTv;
	
	Market_Name_Adapter Adapter;
	
	ArrayList<HashMap<String, String>> ItemListFromDB = new ArrayList<HashMap<String, String>>();
	
	ArrayList<String> VisitDayDate=new ArrayList<String>();
	ArrayList<String> marketName=new ArrayList<String>();
	ArrayList<String> marketId=new ArrayList<String>();
	String _VisitDayDate;
	String _market_id;

	Spinner spVisitDay;
	
	ListView listVieVisitMarket;
	SimpleCursorAdapter adapter;
	Button CasualVisitEntryTxt;
	
	DatabaseHandler db;
	
	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		requestWindowFeature(Window.FEATURE_NO_TITLE);
		setContentView(R.layout.so_visit_plan);
		
		TextView txtUser=(TextView)findViewById(R.id.txtUser);
		txtUser.setText(getPreference("UserName"));

		db=new DatabaseHandler(this);
		
		DisplayMetrics dm = new DisplayMetrics();
		getWindowManager().getDefaultDisplay().getMetrics(dm);
		int width=dm.widthPixels/15;
		
		
		LinearLayout layout = (LinearLayout)findViewById(R.id.layoutBg);
		LayoutParams params = new LayoutParams(LayoutParams.MATCH_PARENT,LayoutParams.MATCH_PARENT);            
		params.setMargins(width, 0, width, 0); 
		layout.setLayoutParams(params);
		
		CasualVisitEntryTxt = (Button)findViewById(R.id.CasualVisitEntryTxt);
		
		
		HeaderTitleTv = (TextView)findViewById(R.id.txtTitleName);
		CodeNoTv = (TextView)findViewById(R.id.txtSOCode);
		HeaderTitleTv.setText("Visit Plan");
		CodeNoTv.setText(getPreference("SO"));
		
		initiateButtons(btnBack, R.id.btn_back);
		initiateButtons(btnHome, R.id.btn_home); 
		
		spVisitDay = (Spinner)findViewById(R.id.spVisitDay);
		
		listVieVisitMarket = (ListView)findViewById(R.id.list);
		
		VisitDayDateParse();
		
		
		CasualVisitEntryTxt.setOnClickListener(new OnClickListener() {
			
			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub
				Intent idn = new Intent(SO_VisitPlanActivity.this, SO_Casual_Visit_EntryActivity.class);
				startActivity(idn);
				finish();
			}
		});
		
		spVisitDay.setOnItemSelectedListener(new OnItemSelectedListener() {

			@Override
			public void onItemSelected(AdapterView<?> arg0, View arg1,
					int arg2, long arg3) {
				// TODO Auto-generated method stub

				// _VisitDayDate = VisitDayDate.get(arg2);
				Log.e("VisitDate:", spVisitDay.getSelectedItem().toString());
				 VisitedMarketByDate( spVisitDay.getSelectedItem().toString());
				
				
				
				
			

			}

			@Override
			public void onNothingSelected(AdapterView<?> arg0) {
				// TODO Auto-generated method stub

			}
		});
	
		
		listVieVisitMarket.setOnItemClickListener(new OnItemClickListener() {

			@Override
			public void onItemClick(AdapterView<?> arg0, View arg1, int arg2,
					long arg3) {
				// TODO Auto-generated method stub
				
				
				HashMap<String, String> mapContent = new HashMap<String, String>();
				
				mapContent = ItemListFromDB.get(arg2);
				final String market_ID= mapContent.get("market_id");
				final String market_Name= mapContent.get("market_name");
				
				Intent idn = new Intent(SO_VisitPlanActivity.this, SO_VisitPlanDetailsActivity.class);
				idn.putExtra("market_ID", market_ID);
				idn.putExtra("market_Name", market_Name);
				startActivity(idn);
				finish();
				
//				String marketID = marketId.get(arg2);
				Log.e("****************", "&&&&&&&&&&&-----------&&&&&&&&&&"+market_ID);
			}
		});
		

		 
	}
	
	private void VisitDayDateParse()
	{
		
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd ");
		Calendar cal = Calendar.getInstance();

		cal.add(Calendar.DAY_OF_YEAR, 0);
		VisitDayDate.add(sdf.format(cal.getTime()).toString().trim());
		
		Log.e("+++++   1  +++++",""+VisitDayDate.toString());

		SimpleDateFormat sdf1 = new SimpleDateFormat("yyyy-MM-dd ");
		Calendar cal1 = Calendar.getInstance();
		cal1.add(Calendar.DAY_OF_YEAR, -3);

		for(int j = 4; j> 2; j--){
			cal1.add(Calendar.DAY_OF_YEAR, 1);
			VisitDayDate.add(sdf1.format(cal1.getTime()).toString().trim());
			Log.e("+++++  2  +++++",""+VisitDayDate.toString());
		}


		SimpleDateFormat sdf2 = new SimpleDateFormat("yyyy-MM-dd ");

		Calendar cal2 = Calendar.getInstance();
//		cal2.add(Calendar.DAY_OF_YEAR, +3);

		for(int i = 1; i< 5; i++){
			cal2.add(Calendar.DAY_OF_YEAR, 1);
			VisitDayDate.add(sdf2.format(cal2.getTime()).toString().trim());
			Log.e("+++++  3  +++++",""+VisitDayDate.toString());
		}

		
			ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(SO_VisitPlanActivity.this,R.layout.spinner_text, VisitDayDate);
			dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
			spVisitDay.setAdapter(dataAdapter);
			
		
		
	}
	
	private void VisitedMarketByDate(String VisitDayDate)
	{
		
			
		ItemListFromDB.clear();
		Cursor c = db.rawQuery("SELECT VP.market_id, M.market_name,VP.visit_plan_date FROM visit_plans VP LEFT JOIN markets M ON(VP.market_id=M.market_id) WHERE VP.visit_plan_date='"+VisitDayDate+"' ORDER BY M.market_name COLLATE NOCASE ASC");
		Log.e("QUERY:", "SELECT VP.market_id, M.market_name FROM visit_plans VP LEFT JOIN markets M ON(VP.market_id=M.market_id)");
		Log.e("COUNT QUERY:", ""+c.getCount());
		if (c != null) {
			if (c.moveToFirst()) {
				do {

					String market_id = c.getString(0);
					String market_name = c.getString(1);
					String date = c.getString(2);
					
					Log.e("visit plan date:", "....."+date);
					
					marketId.add(_market_id);
									
					 HashMap<String, String> product_list_map = new HashMap<String, String>();

					 product_list_map.put("market_id",market_id);
					 product_list_map.put("market_name",market_name);
					
					 ItemListFromDB.add(product_list_map);

				} while (c.moveToNext());
			}
			
			Adapter = new Market_Name_Adapter(this, ItemListFromDB, getPreference("SO"));
			listVieVisitMarket.setAdapter(Adapter);
			
		}
	}
	
	
	@Override
	public boolean onKeyDown(int keyCode, KeyEvent event) {
		// TODO Auto-generated method stub
		if(keyCode==KeyEvent.KEYCODE_BACK)
		{
			Intent idd = new Intent(SO_VisitPlanActivity.this, SO_AccountActivity.class);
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

			Intent idd = new Intent(SO_VisitPlanActivity.this, SO_AccountActivity.class);
			startActivity(idd);
			finish();
		}

		else if(v.getId()==R.id.btn_home){ 
			Intent intent = new Intent(SO_VisitPlanActivity.this, MainActivity.class);
			startActivity(intent);
			finish();  
		}

	}


}
