package com.arena.smc.sales;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import com.arena.smc.adaper.MarketReturnProductAdaper;
import com.arena.smc.adaper.ReturnManagementAdaper;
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
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.AdapterView.OnItemSelectedListener;
import android.widget.LinearLayout.LayoutParams;

public class ReturnManagementActivity extends ParentActivity implements  OnClickListener{

	private Button btnBack, btnHome;
	TextView HeaderTitleTv, CodeNoTv;

	Spinner  MarketSp,OutletSp;


	Spinner ThanaSp;

	List<String> listThanaId= new ArrayList<String>();
	List<String> listThanaName= new ArrayList<String>();

	String ThanaId,ThanaName;


	ArrayList<String> MarketID=new ArrayList<String>();
	ArrayList<String> MarketName=new ArrayList<String>();
	String _MarketID;




	ArrayList<String> OutletID=new ArrayList<String>();
	ArrayList<String> OutletCode=new ArrayList<String>();
	ArrayList<String> OutletName=new ArrayList<String>();
	String _OutletID;

	ListView List_For_Return_Manager;
	DatabaseHandler db;
	
	ReturnManagementAdaper dataAdapter = null;
	ArrayList<HashMap<String, String>> ItemListFromDB = new ArrayList<HashMap<String, String>>();

	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		requestWindowFeature(Window.FEATURE_NO_TITLE);
		setContentView(R.layout.return_manager);
		db=new DatabaseHandler(this);
		
		HeaderTitleTv = (TextView)findViewById(R.id.txtTitleName);
		CodeNoTv = (TextView)findViewById(R.id.txtSOCode);

		TextView txtUser=(TextView)findViewById(R.id.txtUser);
		txtUser.setText(getPreference("UserName"));


		DisplayMetrics dm = new DisplayMetrics();
		getWindowManager().getDefaultDisplay().getMetrics(dm);
		int width=dm.widthPixels/15;


		LinearLayout layout = (LinearLayout)findViewById(R.id.layoutBg);
		LayoutParams params = new LayoutParams(LayoutParams.MATCH_PARENT,LayoutParams.MATCH_PARENT);            
		params.setMargins(width, 0, width, 0); 
		layout.setLayoutParams(params);

		HeaderTitleTv = (TextView)findViewById(R.id.txtTitleName);
		CodeNoTv = (TextView)findViewById(R.id.txtSOCode);
		HeaderTitleTv.setText("Issue Replacement to Outlet");
		CodeNoTv.setText(getPreference("SO"));

		initiateButtons(btnBack, R.id.btn_back);
		initiateButtons(btnHome, R.id.btn_home);



		ThanaSp = (Spinner)findViewById(R.id.spThana);
		MarketSp = (Spinner)findViewById(R.id.spMarket);
		OutletSp = (Spinner)findViewById(R.id.spOutlet);

		List_For_Return_Manager = (ListView)findViewById(R.id.list);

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
			
				Log.e("****************", "&&&&&&&&&&&&&&&&&&&&&&_Market  "+_MarketID+"     "+Market_name);
				OutletTableParse(_MarketID);

				/*if(_MarketID.equals("0"))
				{
					OutletTableParse();
				}
				else
				{
					OutletTableParse(_MarketID);
				}*/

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

//				ProductDisplayListView(_OutletID);
//				ProductDisplayListView(_OutletID);
				Log.e("****************", "&&&&&&&&&&&&&&&&&&&&&& OutletCategoryName  "+_OutletName);

//				savePreference("OutletCode", _OutletCode);
				if(_OutletID.equals("0"))
				{
					ProductDisplayListView();
				}
				else
				{
					ProductDisplayListView(_OutletID);
				}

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

			ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(ReturnManagementActivity.this,R.layout.spinner_text, listThanaName);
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

			ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(ReturnManagementActivity.this,R.layout.spinner_text, MarketName);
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

			ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(ReturnManagementActivity.this,R.layout.spinner_text, OutletName);
			dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
			OutletSp.setAdapter(dataAdapter);
		}

	}
	
	private void OutletTableParse()
	{
		
		OutletID.clear();
		OutletCode.clear();
		OutletName.clear();
		
		OutletID.add("0");
		OutletName.add("All");
		
		Cursor c = db.rawQuery("SELECT * FROM outlets WHERE isDeactivated!='1' ORDER BY outlet_name COLLATE NOCASE ASC");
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
			
			ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(ReturnManagementActivity.this,R.layout.spinner_text, OutletName);
			dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
			OutletSp.setAdapter(dataAdapter);
		}
		
	}

	
	private void ProductDisplayListView(String outletId) {
		 
		Log.e("****************", "&&&&=====++++++++++++++++==&&&&"+OutletID);
		ItemListFromDB.clear();

		Cursor c = db.rawQuery("SELECT NR.outlet_id, O.outlet_name, NR.product_id, P.product_name, NR.quantity, NR._id, NR.challan_no,NR.challan_date FROM ncp_returns NR LEFT JOIN products P ON(NR.product_id=P.product_id) LEFT JOIN outlets O ON(NR.outlet_id=O.outlet_id) where NR.outlet_id="+"'"+outletId+"' AND  NR.quantity>0");
		if (c != null) {
			if (c.moveToFirst()) {
				do {
					
					 
					String outlet_id = c.getString(0);
					String outlet_name = c.getString(1);
					String product_id = c.getString(2);
					String product_name = c.getString(3);
					String quantity = c.getString(4);
					String id = c.getString(5);
					String challan_no = c.getString(6);
					String challan_date = c.getString(7);

					Log.e("TTT****************", "&&&&==============HHHHHidHHHhh"+challan_no);

					Log.e("QUANTITY: ", "....."+quantity);
					
					
//					 Product product = new Product(product_id, product_name, bool);
					 
					 if(!quantity.equalsIgnoreCase("0"))
					 {
						 Log.e("QUANTITY(LOOP): ", "....."+quantity);
					 HashMap<String, String> product_list_map = new HashMap<String, String>();
					 
					 product_list_map.put("outlet_id",outlet_id);
					 product_list_map.put("outlet_name",outlet_name);
					 product_list_map.put("product_id",product_id);
					 product_list_map.put("product_name",product_name);
					 product_list_map.put("quantity",quantity);
					 product_list_map.put("challan_no",challan_no);
					 product_list_map.put("date",challan_date);
					 product_list_map.put("id",id);
					 ItemListFromDB.add(product_list_map);
					 }
					
					
				} while (c.moveToNext());
			}
	
		 
		  //create an ArrayAdaptar from the String Array
		  dataAdapter = new ReturnManagementAdaper(this, ItemListFromDB, getPreference("SO"));
//		  ListView listView = (ListView) findViewById(R.id.ProductListView);
		  // Assign adapter to ListView
		  List_For_Return_Manager.setAdapter(dataAdapter);
	
	    	}
		 }
	
	
	
	private void ProductDisplayListView() {
		
		Log.e("****************", "&&&&=====++++++++++++++++==&&&&"+OutletID);
		ItemListFromDB.clear();
		
//		Cursor c = LoginActivity.myDB.rawQuery("SELECT * FROM product_market_table where outlet_id="+"'"+FiscalYearID+"'"+"and so_id="+"'"+getPreference("SO")+"'", null);
		Cursor c = db.rawQuery("SELECT NR.outlet_id, O.outlet_name, NR.product_id,P.product_name,NR.quantity, NR._id, NR.challan_no,NR.challan_date FROM ncp_returns NR LEFT JOIN products P ON(NR.product_id=P.product_id) LEFT JOIN outlets O ON(NR.outlet_id=O.outlet_id) WHERE NR.quantity>0");
		if (c != null) {
			if (c.moveToFirst()) {
				do {
					
					
					
					String outlet_id = c.getString(0);
					String outlet_name = c.getString(1);
					String product_id = c.getString(2);
					String product_name = c.getString(3);
					String quantity = c.getString(4);
					String id = c.getString(5);
					String challan_no = c.getString(6);
					String challan_date = c.getString(7);
					Log.e("****************", "&&&&==============HHHHHHHHhh"+outlet_id);
					Log.e("****************", "&&&&==============HHHHHHHHhh"+outlet_name);
					Log.e("****************", "&&&&==============HHHHHHHHhh"+product_name);
					Log.e("****************", "&&&&==============HHHHHHHHhh"+quantity);
					
					
//					 Product product = new Product(product_id, product_name, bool);
					
					
					 if(!quantity.equalsIgnoreCase("0"))
					 {
					HashMap<String, String> product_list_map = new HashMap<String, String>();
					
					product_list_map.put("outlet_id",outlet_id);
					product_list_map.put("outlet_name",outlet_name);
					product_list_map.put("product_id",product_id);
					product_list_map.put("product_name",product_name);
					product_list_map.put("quantity",quantity);
					product_list_map.put("id",id);
					product_list_map.put("challan_no",challan_no);
					product_list_map.put("date",challan_date);

					ItemListFromDB.add(product_list_map);
					 }
					/*ProductID.add(product_id);
					ProductName.add(product_name);*/
					
				} while (c.moveToNext());
			}
			
			
			//create an ArrayAdaptar from the String Array
			dataAdapter = new ReturnManagementAdaper(this, ItemListFromDB, getPreference("SO"));
//		  ListView listView = (ListView) findViewById(R.id.ProductListView);
			// Assign adapter to ListView
			List_For_Return_Manager.setAdapter(dataAdapter);
			
		}
	}
	
	
	
	
	@Override
	public void onClick(View v) {
		// TODO Auto-generated method stub

		if(v.getId()==R.id.btn_back)
		{

			Intent idd = new Intent(ReturnManagementActivity.this, SO_Product_Return_NCP_ListActivity.class);
			startActivity(idd);
			finish();
		}

		else if(v.getId()==R.id.btn_home){ 
			Intent intent = new Intent(ReturnManagementActivity.this, MainActivity.class);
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
			Intent idd = new Intent(ReturnManagementActivity.this, SO_Product_Return_NCP_ListActivity.class);
			startActivity(idd);
			finish();
			return true;
		}
		return super.onKeyDown(keyCode, event);

	}

}
