package com.arena.smc.sales;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;

import com.arena.smc.adaper.BonusPartyAffiliationAdaper;
import com.arena.smc.adaper.BonusPartyAffiliationDeatilsAdaper;
import com.arena.smc.adaper.MarketReturnProductAdaper;
import com.arena.smc.adaper.SalesOrderAdaper;
import com.arena.smc.util.ParentActivity;

import android.app.Activity;
import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.view.Window;
import android.view.View.OnClickListener;
import android.view.animation.BounceInterpolator;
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

public class BonusPartyAffiliationDetailsActivity extends ParentActivity implements OnClickListener {
	
	Button NextButton;
	private Button btnBack, btnHome;
	TextView HeaderTitleTv, CodeNoTv;
	
	ListView ProductListView;
	SimpleCursorAdapter adapter;
	String  date="";
	
	Spinner ThanaSp, MarketSp, OutletCategorySp,BonusSp;
	

	ArrayList<String> ThanaID=new ArrayList<String>();
	ArrayList<String> ThanaName=new ArrayList<String>();
	String _ThanaID;
	String ThanaID2;

	
	ArrayList<String> MarketID=new ArrayList<String>();
	ArrayList<String> MarketName=new ArrayList<String>();
	String _MarketID;
	String MarketID2;
	
	
	ArrayList<String> BonusID=new ArrayList<String>();
	ArrayList<String> BonusName=new ArrayList<String>();
	String _BonusIDD;
	String BonusIDD2;
	
	Spinner ProductCategorySp,ProductNameSp;
	MarketReturnProductAdaper dataAdapter = null;
	
	ArrayList<HashMap<String, String>> ItemListFromDB = new ArrayList<HashMap<String, String>>();
	
	BonusPartyAffiliationDeatilsAdaper Adapter;
	@SuppressWarnings("deprecation")
	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		requestWindowFeature(Window.FEATURE_NO_TITLE);
		setContentView(R.layout.bonus_party_affiliation);
		
//		 = (ListView)findViewById(R.id.ProductListView);
		
	/*	idn.putExtra("ThanaID", _ThanaID);
		idn.putExtra("MarketID", _MarketID);
		idn.putExtra("BonusIDD", _BonusIDD);*/
		
		Bundle b = getIntent().getExtras();
		ThanaID2 = b.getString("ThanaID");
		MarketID2 = b.getString("MarketID");
		BonusIDD2 = b.getString("BonusIDD");
		TextView txtUser=(TextView)findViewById(R.id.txtUser);
		txtUser.setText(getPreference("UserName"));

		
		

		HeaderTitleTv = (TextView)findViewById(R.id.txtTitleName);
		CodeNoTv = (TextView)findViewById(R.id.txtSOCode);
		HeaderTitleTv.setText("Bonus Party Affiliation");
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
		
		NextButton = (Button)findViewById(R.id.NextButton);
		
		NextButton.setText("Save");
		
		
		/*NextButton.setOnClickListener(new OnClickListener() {
			
			@Override
			public void onClick(View arg0) {
				// TODO Auto-generated method stub
				
				Log.e("YYYYYYYYYYYYYYYYYYYYYYY", "YYYYYYYYYYYYYYYYYYYYYYYY _ThanaID "+_ThanaID);
				Log.e("YYYYYYYYYYYYYYYYYYYYYYY", "YYYYYYYYYYYYYYYYYYYYYYYY _MarketID "+_MarketID);
				Log.e("YYYYYYYYYYYYYYYYYYYYYYY", "YYYYYYYYYYYYYYYYYYYYYYYY _BonusIDD "+_BonusIDD);
				
				 LoginActivity.myDB.execSQL("UPDATE bonus_details_table SET boolean12 = "+"'"+"false"+"'"+" WHERE outlet_id = "+"'"+_outlet_id+"'");
				Intent idn = new Intent(BonusPartyAffiliationDetailsActivity.this, SO_AccountActivity.class);
				idn.putExtra("ThanaID", _ThanaID);
				idn.putExtra("MarketID", _MarketID);
				idn.putExtra("BonusIDD", _BonusIDD);
				startActivity(idn);
			}
		});*/
		
		
		ThanaParse();
		ThanaSp.setOnItemSelectedListener(new OnItemSelectedListener() {

			@Override
			public void onItemSelected(AdapterView<?> arg0, View arg1,
					int arg2, long arg3) {
				// TODO Auto-generated method stub

				 _ThanaID = ThanaID.get(arg2);
				String name = ThanaName.get(arg2);
				MarketParse();
				Log.e("****************", "&&&&&&&&&&&&&&&&&&&&&&"+_ThanaID+"     "+name);
				if(!ThanaID.equals("00"))
				{

				}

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
				BonusTableParse( );
				Log.e("****************", "&&&&&&&&&&&&&&&&&&&&&&_Market  "+_MarketID+"     "+Market_name);
				
				
				if(!_MarketID.equals("00"))
				{
					
				}
				
			}
			
			@Override
			public void onNothingSelected(AdapterView<?> arg0) {
				// TODO Auto-generated method stub
				
			}
		});
		
		BonusSp.setOnItemSelectedListener(new OnItemSelectedListener() {
			
			@Override
			public void onItemSelected(AdapterView<?> arg0, View arg1,
					int arg2, long arg3) {
				// TODO Auto-generated method stub
				
				 _BonusIDD = BonusID.get(arg2);
				 ProductDetails(_BonusIDD);
				
				 Log.e("****************", "&&&&&&&&&&&&&&&&&&&&&& OutletCategoryName    "+_BonusIDD);
				 
				/* OutletTableParse();
			
				Log.e("****************", "&&&&&&&&&&&&&&&&&&&&&& OutletCategoryName  "+_OutletCategoryID+"     "+_OutletCategoryName);
				
				
				if(_OutletCategoryID.equals("0"))
				{
					OutletAllTableParse();
				}
				else
				{
					OutletTableParse();
				}*/
				
			}
			
			@Override
			public void onNothingSelected(AdapterView<?> arg0) {
				// TODO Auto-generated method stub
				
			}
		});
		
		
		
		
		
	
	
	}
	

	
	
	
	private void ProductDetails(String bonus_type_id)
	{
		ItemListFromDB.clear();
		if(bonus_type_id.equals("0"))
		{
			Cursor c1 =LoginActivity.myDB.rawQuery("SELECT * FROM bonus_details_table where boolean12 = 'true'", null);

		/*	 adapter = new SimpleCursorAdapter(BonusPartyAffiliationActivity.this, R.layout.bonus_row, c1 , new String[]{"outlet","produt","target","achieve","stamp"},
					 new int[]{R.id.outlet, R.id.produt, R.id.target, R.id.achieve , R.id.stamp});
			 .setAdapter(adapter);
*/	
			if (c1 != null) {
				if (c1.moveToFirst()) {
					do {
						
						 
						String outlet = c1.getString(c1.getColumnIndex("outlet"));
						String outlet_id = c1.getString(c1.getColumnIndex("outlet_id"));
						String boolean12 = c1.getString(c1.getColumnIndex("boolean12"));
						/*String product_name = c1.getString(c1.getColumnIndex("product_name"));
						String boolean12 = c1.getString(c1.getColumnIndex("boolean12"));
						String product_category_id = c1.getString(c1.getColumnIndex("product_category_id"));*/
						
						Log.e("GGGGGGGGGGGGGGGGGGGGGGG", "GGGGGGGGGGGGGGGGGGGGGGGGGGGGGG outlet "+ outlet);
					/*	Log.e("GGGGGGGGGGGGGGGGGGGGGGG", "GGGGGGGGGGGGGGGGGGGGGGGGGGGGGG product_name "+ product_name);
						Log.e("GGGGGGGGGGGGGGGGGGGGGGG", "GGGGGGGGGGGGGGGGGGGGGGGGGGGGGG boolean12 "+ boolean12);
						Log.e("GGGGGGGGGGGGGGGGGGGGGGG", "GGGGGGGGGGGGGGGGGGGGGGGGGGGGGG product_category_id "+ product_category_id);*/
//						Log.e("****************", "&&&&==============&&&&"+_ProductCategoryID+"     "+product_id+"------------"+product_name+"--bool"+boolean12);
						
//						 Product product = new Product(product_id, product_name, bool);
						 
						 HashMap<String, String> product_list_map = new HashMap<String, String>();
						 
						 product_list_map.put("outlet_id",outlet_id);
						 product_list_map.put("outlet",outlet);
						 product_list_map.put("boolean12",boolean12);
					/*	 product_list_map.put("product_id",product_id);
						 product_list_map.put("product_name",product_name);
						 product_list_map.put("boolean12",boolean12);*/
						 
						 ItemListFromDB.add(product_list_map);
						/*ProductID.add(product_id);
						ProductName.add(product_name);*/
						
					} while (c1.moveToNext());
				}
				
			  Adapter = new BonusPartyAffiliationDeatilsAdaper(this, ItemListFromDB, getPreference("SO"), getPreference("FiscalYearID"));
			  ListView listView = (ListView) findViewById(R.id.ProductListView);
			  // Assign adapter to ListView
			  listView.setAdapter(Adapter);
			 
			 
			
		    	}
			}
		else
		{
			/*Cursor c1 =LoginActivity.myDB.rawQuery("SELECT * FROM bonus_details_table where bonus_type_id="+"'"+bonus_type_id+"'", null);

			adapter = new SimpleCursorAdapter(BonusPartyAffiliationActivity.this, R.layout.bonus_row, c1 , new String[]{"outlet","produt","target","achieve","stamp"},
					 new int[]{R.id.outlet, R.id.produt, R.id.target, R.id.achieve , R.id.stamp});
			 .setAdapter(adapter);*/
			
			Cursor c1 =LoginActivity.myDB.rawQuery("SELECT * FROM bonus_details_table where boolean12 = 'true'  and bonus_type_id="+"'"+bonus_type_id+"'", null);

			/*	 adapter = new SimpleCursorAdapter(BonusPartyAffiliationActivity.this, R.layout.bonus_row, c1 , new String[]{"outlet","produt","target","achieve","stamp"},
						 new int[]{R.id.outlet, R.id.produt, R.id.target, R.id.achieve , R.id.stamp});
				 .setAdapter(adapter);
	*/	
				if (c1 != null) {
					if (c1.moveToFirst()) {
						do {
							
							 
							String outlet = c1.getString(c1.getColumnIndex("outlet"));
							String outlet_id = c1.getString(c1.getColumnIndex("outlet_id"));
							String boolean12 = c1.getString(c1.getColumnIndex("boolean12"));
							/*String product_name = c1.getString(c1.getColumnIndex("product_name"));
							String boolean12 = c1.getString(c1.getColumnIndex("boolean12"));
							String product_category_id = c1.getString(c1.getColumnIndex("product_category_id"));*/
							
							Log.e("GGGGGGGGGGGGGGGGGGGGGGG", "GGGGGGGGGGGGGGGGGGGGGGGGGGGGGG outlet "+ outlet);
						/*	Log.e("GGGGGGGGGGGGGGGGGGGGGGG", "GGGGGGGGGGGGGGGGGGGGGGGGGGGGGG product_name "+ product_name);
							Log.e("GGGGGGGGGGGGGGGGGGGGGGG", "GGGGGGGGGGGGGGGGGGGGGGGGGGGGGG boolean12 "+ boolean12);
							Log.e("GGGGGGGGGGGGGGGGGGGGGGG", "GGGGGGGGGGGGGGGGGGGGGGGGGGGGGG product_category_id "+ product_category_id);*/
//							Log.e("****************", "&&&&==============&&&&"+_ProductCategoryID+"     "+product_id+"------------"+product_name+"--bool"+boolean12);
							
//							 Product product = new Product(product_id, product_name, bool);
							 
							 HashMap<String, String> product_list_map = new HashMap<String, String>();
							 
							 product_list_map.put("outlet",outlet);
							 product_list_map.put("outlet_id",outlet_id);
							 product_list_map.put("boolean12",boolean12);
						/*	 product_list_map.put("product_id",product_id);
							 product_list_map.put("product_name",product_name);
							 product_list_map.put("boolean12",boolean12);*/
							 
							 ItemListFromDB.add(product_list_map);
							/*ProductID.add(product_id);
							ProductName.add(product_name);*/
							
						} while (c1.moveToNext());
					}
					
				  Adapter = new BonusPartyAffiliationDeatilsAdaper(this, ItemListFromDB, getPreference("SO"), getPreference("FiscalYearID"));
				  ListView listView = (ListView) findViewById(R.id.ProductListView);
				  // Assign adapter to ListView
				  listView.setAdapter(Adapter);
				 
				 
				
			    	}
			
		}
		
		
	}
	
	private void ThanaParse()
	{
		ThanaID.clear();
		ThanaName.clear();
		Cursor c = LoginActivity.myDB.rawQuery("SELECT * FROM thana_table where thana_id="+"'"+ThanaID2+"'", null);
		if (c != null) {
			if (c.moveToFirst()) {
				do {

					String Thana_Id = c.getString(c.getColumnIndex("thana_id"));
					String Thana_Name = c.getString(c.getColumnIndex("thana_name"));
									
					ThanaID.add(Thana_Id);
					ThanaName.add(Thana_Name);

				} while (c.moveToNext());
			}
			
			ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(BonusPartyAffiliationDetailsActivity.this,R.layout.spinner_text, ThanaName);
			dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
			ThanaSp.setAdapter(dataAdapter);
			
		}
		
	}
	
	private void MarketParse()
	{
		MarketID.clear();
		MarketName.clear();
		Cursor c = LoginActivity.myDB.rawQuery("SELECT * FROM market_table where market_id="+"'"+MarketID2+"'", null);
		if (c != null) {
			if (c.moveToFirst()) {
				do {
					
					String Market_Id = c.getString(c.getColumnIndex("market_id"));
					String Market_Name = c.getString(c.getColumnIndex("market_name"));
					
					MarketID.add(Market_Id);
					MarketName.add(Market_Name);
					
				} while (c.moveToNext());
			}
			
			ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(BonusPartyAffiliationDetailsActivity.this,R.layout.spinner_text, MarketName);
			dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
			MarketSp.setAdapter(dataAdapter);
		}
		
	}
	
	private void BonusTableParse()
	{
		if(BonusIDD2.equals("0"))
		{
			BonusID.clear();
			BonusName.clear();
			BonusID.add("0");
			BonusName.add("All");
			
			Cursor c = LoginActivity.myDB.rawQuery("SELECT * FROM bonus_type_table where bonus_type_id="+"'"+BonusIDD2+"'", null);
			if (c != null) {
				if (c.moveToFirst()) {
					do {
						
						String bonus_type_id = c.getString(c.getColumnIndex("bonus_type_id"));
						String bonus_type_name = c.getString(c.getColumnIndex("bonus_type_name"));
						
						BonusID.add(bonus_type_id);
						BonusName.add(bonus_type_name);
						
					} while (c.moveToNext());
				}
				
				ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(BonusPartyAffiliationDetailsActivity.this,R.layout.spinner_text, BonusName);
				dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
				BonusSp.setAdapter(dataAdapter);
			}
		}
		else
		{
			BonusID.clear();
			BonusName.clear();
		
			
			Cursor c = LoginActivity.myDB.rawQuery("SELECT * FROM bonus_type_table where bonus_type_id="+"'"+BonusIDD2+"'", null);
			if (c != null) {
				if (c.moveToFirst()) {
					do {
						
						String bonus_type_id = c.getString(c.getColumnIndex("bonus_type_id"));
						String bonus_type_name = c.getString(c.getColumnIndex("bonus_type_name"));
						
						BonusID.add(bonus_type_id);
						BonusName.add(bonus_type_name);
						
					} while (c.moveToNext());
				}
				
				ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(BonusPartyAffiliationDetailsActivity.this,R.layout.spinner_text, BonusName);
				dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
				BonusSp.setAdapter(dataAdapter);
			}
		}
		
		
	}

	
	
	@Override
	public boolean onKeyDown(int keyCode, KeyEvent event) {
		// TODO Auto-generated method stub
		if(keyCode==KeyEvent.KEYCODE_BACK)
		{
			Intent idd = new Intent(BonusPartyAffiliationDetailsActivity.this, BonusPartyAffiliationActivity.class);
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

			Intent idd = new Intent(BonusPartyAffiliationDetailsActivity.this, BonusPartyAffiliationActivity.class);
			startActivity(idd);
			finish();
		}

		else if(v.getId()==R.id.btn_home){ 
			Intent intent = new Intent(BonusPartyAffiliationDetailsActivity.this, MainActivity.class);
			startActivity(intent);
			finish();  
		}

	}


}
