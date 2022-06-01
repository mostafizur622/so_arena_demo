package com.arena.smc.sales;

import java.util.ArrayList;
import java.util.HashMap;

import com.arena.smc.adaper.AdapterForBonusPartyReport;
import com.arena.smc.adaper.MarketReturnProductAdaper;
import com.arena.smc.util.ParentActivity;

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
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.SimpleCursorAdapter;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.AdapterView.OnItemSelectedListener;
import android.widget.LinearLayout.LayoutParams;

public class BonusPartyActivity extends ParentActivity implements OnClickListener {
	
	TextView  DateTv;
	private Button btnBack, btnHome;
	TextView HeaderTitleTv, CodeNoTv;
	
	ListView listViewMiniStore;
	SimpleCursorAdapter adapter;
	String  date="";
	
	Spinner ThanaSp, MarketSp, OutletCategorySp,BonusSp;

	ArrayList<String> ThanaID=new ArrayList<String>();
	ArrayList<String> ThanaName=new ArrayList<String>();
	String _ThanaID;

	
	ArrayList<String> MarketID=new ArrayList<String>();
	ArrayList<String> MarketName=new ArrayList<String>();
	String _MarketID;
	
	
	ArrayList<String> BonusID=new ArrayList<String>();
	ArrayList<String> BonusName=new ArrayList<String>();
	String _BonusIDD;
	
	ArrayList<String> FiscalYearID =new ArrayList<String>();
	ArrayList<String> FIscalyearCode =new ArrayList<String>();
	String _outletIDD;

	Spinner ProductCategorySp,ProductNameSp;
	MarketReturnProductAdaper dataAdapter = null;
	DatabaseHandler db;
	Spinner fiscalyearsp;
	
	ArrayList<HashMap<String,String>> itemListDB=new ArrayList<HashMap<String,String>>();
	
	
	@SuppressWarnings("deprecation")
	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		requestWindowFeature(Window.FEATURE_NO_TITLE);
		setContentView(R.layout.bonus_party_report);
		db=new DatabaseHandler(getApplicationContext());
		listViewMiniStore = (ListView)findViewById(R.id.list);
		
		TextView txtUser=(TextView)findViewById(R.id.txtUser);
		txtUser.setText(getPreference("UserName"));

		LinearLayout llOutlet=(LinearLayout)findViewById(R.id.llOutlet);
		//llOutlet.setVisibility(View.GONE);
		

		HeaderTitleTv = (TextView)findViewById(R.id.txtTitleName);
		CodeNoTv = (TextView)findViewById(R.id.txtSOCode);
		HeaderTitleTv.setText("Bonus Party Report");
		CodeNoTv.setText(getPreference("SO"));
		
		initiateButtons(btnBack, R.id.btn_back);
		initiateButtons(btnHome, R.id.btn_home); 

		DisplayMetrics dm = new DisplayMetrics();
		getWindowManager().getDefaultDisplay().getMetrics(dm);
		int width=dm.widthPixels/22;

		LinearLayout layout = (LinearLayout)findViewById(R.id.layoutBg);
		LayoutParams params = new LayoutParams(LayoutParams.MATCH_PARENT,LayoutParams.MATCH_PARENT);            
		params.setMargins(width, 0, width, 0); 
		layout.setLayoutParams(params);

		ThanaSp = (Spinner)findViewById(R.id.ThanaSp);
		MarketSp = (Spinner)findViewById(R.id.MarketSp);
		BonusSp = (Spinner)findViewById(R.id.BonusTypeSp);
		fiscalyearsp = (Spinner)findViewById(R.id.spOutlets);

		FiscalyearParse();
		ThanaParse();
		BonusType();

		ThanaSp.setOnItemSelectedListener(new OnItemSelectedListener() {

			@Override
			public void onItemSelected(AdapterView<?> arg0, View arg1,
					int arg2, long arg3) {
				// TODO Auto-generated method stub

				 _ThanaID = ThanaID.get(arg2);
				String name = ThanaName.get(arg2);
				MarketParse(_ThanaID);
				BonusPartyReports();
			}

			@Override
			public void onNothingSelected(AdapterView<?> arg0) {

			}
		});
		
		MarketSp.setOnItemSelectedListener(new OnItemSelectedListener() {
			
			@Override
			public void onItemSelected(AdapterView<?> arg0, View arg1,
					int arg2, long arg3) {
				// TODO Auto-generated method stub
				 _MarketID = MarketID.get(arg2);
				 //OutletParse(_MarketID);
				 BonusPartyReports();
			}
			
			@Override
			public void onNothingSelected(AdapterView<?> arg0) {}
		});
		fiscalyearsp.setOnItemSelectedListener(new OnItemSelectedListener() {
			
			@Override
			public void onItemSelected(AdapterView<?> arg0, View arg1, int arg2, long arg3) {
				BonusPartyReports();
			}
			
			@Override
			public void onNothingSelected(AdapterView<?> arg0) {

			}
		});

		BonusSp.setOnItemSelectedListener(new OnItemSelectedListener() {
			
			@Override
			public void onItemSelected(AdapterView<?> arg0, View arg1,
					int arg2, long arg3) {
				
				BonusPartyReports();
			}
			
			@Override
			public void onNothingSelected(AdapterView<?> arg0) {}
		});

	}
	
	private void  BonusPartyReports()
	{   
		itemListDB.clear();
		String whereCon="";
		int i = 0;
		 if(MarketSp.getSelectedItemPosition()>0&& BonusSp.getSelectedItemPosition()>0)
		 {
			 whereCon=whereCon+" WHERE BP.market_id='"+MarketID.get(MarketSp.getSelectedItemPosition())+"'";
			 whereCon=whereCon+" AND BP.bonus_party_id="+BonusID.get(BonusSp.getSelectedItemPosition());
			 i=1;
		 }
		
		 if(MarketSp.getSelectedItemPosition()>0&& BonusSp.getSelectedItemPosition()==0)
	{
		whereCon=whereCon+" WHERE BP.market_id='"+MarketID.get(MarketSp.getSelectedItemPosition())+"'";
		i=1;
	}

		 if(MarketSp.getSelectedItemPosition()==0 && BonusSp.getSelectedItemPosition()>0)
		  {
			 whereCon=whereCon+" WHERE BP.bonus_party_id="+BonusID.get(BonusSp.getSelectedItemPosition());
			  i=1;
		  }

		 if (ThanaSp.getSelectedItemPosition()==0){
			 whereCon="";
		 }
		if (ThanaSp.getSelectedItemPosition()==0 &  BonusSp.getSelectedItemPosition()>0){
			whereCon=whereCon+" WHERE BP.bonus_party_id="+BonusID.get(BonusSp.getSelectedItemPosition());
			i=1;
		}

		if (ThanaSp.getSelectedItemPosition()>0 && MarketSp.getSelectedItemPosition()==0){
			if (i==0) {
				whereCon = whereCon + " WHERE BP.market_id in (select market_id from markets where thana_id = '" + ThanaID.get(ThanaSp.getSelectedItemPosition()) + "')";
			}else {
				whereCon = whereCon + " AND BP.market_id in (select market_id from markets where thana_id = '" + ThanaID.get(ThanaSp.getSelectedItemPosition()) + "')";
			}
			i=1;
		}

		if (ThanaSp.getSelectedItemPosition()>0 && MarketSp.getSelectedItemPosition()==0 &&  BonusSp.getSelectedItemPosition()>0){
		if (i==0) {
			whereCon = whereCon + " WHERE BP.market_id in (select market_id from markets where thana_id = '" + ThanaID.get(ThanaSp.getSelectedItemPosition()) + "')AND BP.bonus_party_id='"+BonusID.get(BonusSp.getSelectedItemPosition())+"'";
		}else {
			whereCon = whereCon + " AND BP.market_id in (select market_id from markets where thana_id = '" + ThanaID.get(ThanaSp.getSelectedItemPosition()) + "') AND BP.bonus_party_id='"+BonusID.get(BonusSp.getSelectedItemPosition())+"'";
		}
		i=1;
	}
		if (fiscalyearsp.getSelectedItemPosition()>0){
			if (i==0) {
				whereCon = whereCon + " WHERE BP.fiscal_year_id  = '" + FiscalYearID.get(fiscalyearsp.getSelectedItemPosition()) + "'";
			}else {
				whereCon = whereCon + " AND BP.fiscal_year_id  = '" + FiscalYearID.get(fiscalyearsp.getSelectedItemPosition()) + "'";
			}
			i=1;
		}
	 
		 String query="SELECT O.outlet_name, P.product_name, BP.target_quantity,BP.achieve_quantity,BP.stump FROM bonus_party BP LEFT JOIN outlets O ON(BP.outlet_id=O.outlet_id) LEFT JOIN products P ON(BP.product_id=P.product_id) "+whereCon;
		 Log.e("QUERY:", query);
	     Cursor c=db.rawQuery(query);
	     if(c.getCount()>0)
	     {
	    	  if(c.moveToFirst())
	    	  {
	    		  do{
	    			  
	    			  Log.e("------- target --------", ""+Double.valueOf(c.getDouble(2)).longValue());
	    			  HashMap<String,String> map=new HashMap<String,String>();
	    			  map.put("outlet_name", c.getString(0));
	    			  map.put("product_name", c.getString(1));
	    			  map.put("target", ""+Double.valueOf(c.getDouble(2)).longValue());
	    			  map.put("achieve", ""+Double.valueOf(c.getDouble(3)).longValue());
	    			  map.put("stamp", ""+c.getString(4));
	    		 
	    			  itemListDB.add(map);
	    		  }while(c.moveToNext());
	    	  }
	     }
	     
		 AdapterForBonusPartyReport adpater=new AdapterForBonusPartyReport(getApplicationContext(), itemListDB);
		listViewMiniStore.setAdapter(adpater);
		 
	}
	
	private void ThanaParse()
	{
		ThanaID.clear();
		ThanaName.clear();
		Cursor c = db.rawQuery("SELECT * FROM thana");
		if (c != null) {
			if (c.moveToFirst()) {
				do {

					String Thana_Id = c.getString(c.getColumnIndex("thana_id"));
					String Thana_Name = c.getString(c.getColumnIndex("thana_name"));
									
					ThanaID.add(Thana_Id);
					ThanaName.add(Thana_Name);

				} while (c.moveToNext());
			}

			ThanaName.add(0,"All");
			ThanaID.add(0,"0");
			ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(BonusPartyActivity.this,R.layout.spinner_text, ThanaName);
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
		Cursor c = db.rawQuery("SELECT * FROM markets where thana_id='"+Thana_ID+"' and isDeactivated!='1' ORDER BY market_name COLLATE NOCASE ASC");
		if (c != null) {
			if (c.moveToFirst()) {
				do {
					
					String Market_Id = c.getString(c.getColumnIndex("market_id"));
					String Market_Name = c.getString(c.getColumnIndex("market_name"));
					
					MarketID.add(Market_Id);
					MarketName.add(Market_Name);
					
					Log.e("MarketID", Market_Id);
					
				} while (c.moveToNext());
			}
			
			ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(BonusPartyActivity.this,R.layout.spinner_text, MarketName);
			dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
			MarketSp.setAdapter(dataAdapter);
		}
		
	}
	
	private void BonusType()
	{
		BonusID.clear();
		BonusName.clear();
		BonusID.add("0");
		BonusName.add("All");
		BonusID.add("1");
		BonusName.add("Retailer");
		BonusID.add("2");
		BonusName.add("Regular");
		

			
		ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(BonusPartyActivity.this,R.layout.spinner_text, BonusName);
		dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
		BonusSp.setAdapter(dataAdapter);
	
		
	}

private void FiscalyearParse()
	{
		FiscalYearID.clear();
		FIscalyearCode.clear();
		FiscalYearID.add("0");
		FIscalyearCode.add("All");
		
		Cursor c ;

		 c= db.rawQuery("SELECT * FROM fiscal_years ");


		
	if (c != null) {
			if (c.moveToFirst()) {
				do {
					
					String Market_Id = c.getString(c.getColumnIndex("fiscal_year_id"));
					String Market_Name = c.getString(c.getColumnIndex("fiscal_year_code"));
					
					FiscalYearID.add(Market_Id);
					FIscalyearCode.add(Market_Name);
					
					Log.e("OUTLET ID", Market_Id);
					
				} while (c.moveToNext());
			}
			
			ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(BonusPartyActivity.this,R.layout.spinner_text, FIscalyearCode);
			dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
			fiscalyearsp.setAdapter(dataAdapter);
		}
		
	}

	
	
	
	@Override
	public boolean onKeyDown(int keyCode, KeyEvent event) {
		// TODO Auto-generated method stub
		if(keyCode==KeyEvent.KEYCODE_BACK)
		{
			Intent idd = new Intent(BonusPartyActivity.this, ReportList.class);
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

			Intent idd = new Intent(BonusPartyActivity.this, ReportList.class);
			startActivity(idd);
			finish();
		}

		else if(v.getId()==R.id.btn_home){ 
			Intent intent = new Intent(BonusPartyActivity.this, MainActivity.class);
			startActivity(intent);
			finish();  
		}

	}


}
