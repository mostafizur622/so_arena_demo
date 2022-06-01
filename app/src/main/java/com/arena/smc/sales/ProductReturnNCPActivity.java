package com.arena.smc.sales;

import java.util.ArrayList;
import java.util.HashMap;

import com.arena.smc.adaper.MarketReturnProductAdaper;
import com.arena.smc.adaper.ProductNameAdaper;
import com.arena.smc.adaper.ProductNameForAddVehicleAdaper;
import com.arena.smc.adaper.ProductReturnNCPAdaper;
import com.arena.smc.util.ParentActivity;
import com.arena.smc.util.Product;
import android.os.Bundle;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.text.Layout;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.AdapterView;
import android.widget.AdapterView.OnItemClickListener;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.AdapterView.OnItemSelectedListener;
import android.widget.LinearLayout.LayoutParams;
import android.widget.TextView;
import android.widget.Toast;

public class ProductReturnNCPActivity extends ParentActivity implements OnClickListener{


	private Button btnBack, btnHome;
	TextView HeaderTitleTv, CodeNoTv;

	Button NextButton;

	Spinner ProductCategorySp,MarketSp,OutletSp;
	ProductReturnNCPAdaper dataAdapter = null;

	LinearLayout MarketSpLay,OutletSpLay;


	ArrayList<String> MarketID=new ArrayList<String>();
	ArrayList<String> MarketName=new ArrayList<String>();
	String _MarketID;


	ArrayList<String> OutletCategoryID=new ArrayList<String>();
	ArrayList<String> OutletCategoryName=new ArrayList<String>();
	String _OutletCategoryID;


	ArrayList<String> OutletID=new ArrayList<String>();
	ArrayList<String> OutletCode=new ArrayList<String>();
	ArrayList<String> OutletName=new ArrayList<String>();
	String _OutletID;
	String _OutletName;



	ArrayList<String> ProductCategoryID=new ArrayList<String>();
	ArrayList<String> ProductCategoryName=new ArrayList<String>();
	String _ProductCategoryID;

	ArrayList<String> ProductID=new ArrayList<String>();
	ArrayList<String> ProductName=new ArrayList<String>();

	ArrayList<Product> ProductList = new ArrayList<Product>();

	ArrayList<HashMap<String, String>> ItemListFromDB = new ArrayList<HashMap<String, String>>();

	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		requestWindowFeature(Window.FEATURE_NO_TITLE);
		setContentView(R.layout.sales_order);

		TextView txtUser=(TextView)findViewById(R.id.txtUser);
		txtUser.setText(getPreference("UserName"));


		MarketSpLay = (LinearLayout)findViewById(R.id.layMarketSpinner);
		OutletSpLay = (LinearLayout)findViewById(R.id.layOutletSpinner);

		MarketSpLay.setVisibility(View.VISIBLE);
		OutletSpLay.setVisibility(View.VISIBLE);

		MarketSp = (Spinner)findViewById(R.id.spMarket);
		OutletSp = (Spinner)findViewById(R.id.spOutlet);


		HeaderTitleTv = (TextView)findViewById(R.id.txtTitleName);
		CodeNoTv = (TextView)findViewById(R.id.txtSOCode);
		HeaderTitleTv.setText("Outlet Return NCP to SO");
		CodeNoTv.setText(getPreference("SO"));

		initiateButtons(btnBack, R.id.btn_back);
		initiateButtons(btnHome, R.id.btn_home); 

		DisplayMetrics dm = new DisplayMetrics();
		getWindowManager().getDefaultDisplay().getMetrics(dm);
		int width=dm.widthPixels/15;


		LinearLayout layout = (LinearLayout)findViewById(R.id.layoutBg);
		LayoutParams params = new LayoutParams(LayoutParams.MATCH_PARENT,LayoutParams.MATCH_PARENT);            
		params.setMargins(width, 0, width, 0); 
		layout.setLayoutParams(params);


		NextButton = (Button)findViewById(R.id.NextButton);
		ProductCategorySp = (Spinner)findViewById(R.id.spProductCategory);


		 MarketParse();
//		ProductCategoryParse();
		//		ProductDisplayListView();
		
		

		MarketSp.setOnItemSelectedListener(new OnItemSelectedListener() {

			@Override
			public void onItemSelected(AdapterView<?> arg0, View arg1,
					int arg2, long arg3) {
				// TODO Auto-generated method stub

				_MarketID = MarketID.get(arg2);
				String Market_name = MarketName.get(arg2);
				OutletTableParse(_MarketID);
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



		OutletSp.setOnItemSelectedListener(new OnItemSelectedListener() {

			@Override
			public void onItemSelected(AdapterView<?> arg0, View arg1,
					int arg2, long arg3) {
				// TODO Auto-generated method stub

				_OutletID = OutletID.get(arg2);
				String _OutletCode = OutletCode.get(arg2);
				 _OutletName = OutletName.get(arg2);
				savePreference("FIscalyearCode", _OutletName) ;
				savePreference("FiscalYearID", _OutletID) ;
				ProductCategoryParse(_OutletID);
				Log.e("****************", "&&&&&&&&&&&&&&&&&&&&&& OutletCategoryName  "+_OutletCategoryID+"     "+_OutletID+"  "+_OutletName);


				if(!_OutletID.equals("00"))
				{
					savePreference("OutletCode", _OutletCode);
				}

			}

			@Override
			public void onNothingSelected(AdapterView<?> arg0) {
				// TODO Auto-generated method stub

			}
		});

		ProductCategorySp.setOnItemSelectedListener(new OnItemSelectedListener() {

			@Override
			public void onItemSelected(AdapterView<?> arg0, View arg1,
					int arg2, long arg3) {
				// TODO Auto-generated method stub

				_ProductCategoryID = ProductCategoryID.get(arg2);
				String _ProductCategoryName = ProductCategoryName.get(arg2);
				

				Log.e("****************", "&&&&&&&&&&&&&&&&&&&&&&"+_ProductCategoryID+"     "+_ProductCategoryName);
				if(_ProductCategoryID.equals("0"))
				{
					ProductDisplayListView();
				}
				else
				{
					ProductDisplayListView(_ProductCategoryID);
				}

			}

			@Override
			public void onNothingSelected(AdapterView<?> arg0) {
				// TODO Auto-generated method stub

			}
		});


		NextButton.setOnClickListener(new OnClickListener() {

			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub

				Intent idn = new Intent(ProductReturnNCPActivity.this, ProductReturnNCPDetailsActivity.class);
				idn.putExtra("FiscalYearID", _OutletID);
				idn.putExtra("FIscalyearCode", _OutletName);
				startActivity(idn);
				finish();


			}
		});
	}


	
	private void MarketParse()
	{
		Cursor c = LoginActivity.myDB.rawQuery("SELECT * FROM market_table", null);
		if (c != null) {
			if (c.moveToFirst()) {
				do {
					
					String Market_Id = c.getString(c.getColumnIndex("market_id"));
					String Market_Name = c.getString(c.getColumnIndex("market_name"));
					
					MarketID.add(Market_Id);
					MarketName.add(Market_Name);
					
				} while (c.moveToNext());
			}
			
			ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(ProductReturnNCPActivity.this,R.layout.spinner_text, MarketName);
			dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
			MarketSp.setAdapter(dataAdapter);
		}
		
	}
	

	
	private void OutletTableParse(String MarketID12)
	{
		Cursor c = LoginActivity.myDB.rawQuery("SELECT * FROM outlet_table where market_id="+"'"+MarketID12+"'", null);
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
			
			ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(ProductReturnNCPActivity.this,R.layout.spinner_text, OutletName);
			dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
			OutletSp.setAdapter(dataAdapter);
		}
		
	}
	
	
	private void ProductCategoryParse(String outletId)
	{
		
		ProductCategoryID.clear();
		ProductCategoryName.clear();
		ProductCategoryID.add("0");
		ProductCategoryName.add("All");
//		Cursor c = LoginActivity.myDB.rawQuery("SELECT * FROM product_categories_for_add_vehicle_table where outlet_id="+"'"+outletId+"'", null);
//		Cursor c = LoginActivity.myDB.rawQuery("SELECT * FROM product_categories_table where outlet_id="+"'"+outletId+"'", null);
		Cursor c = LoginActivity.myDB.rawQuery("SELECT * FROM product_categories_table", null);
		if (c != null) {
			if (c.moveToFirst()) {
				do {

					String product_category_id = c.getString(c.getColumnIndex("product_category_id"));
					String product_category_name = c.getString(c.getColumnIndex("product_category_name"));
									
					ProductCategoryID.add(product_category_id);
					ProductCategoryName.add(product_category_name);

				} while (c.moveToNext());
			}
			
			ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(ProductReturnNCPActivity.this,R.layout.spinner_text, ProductCategoryName);
			dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
			ProductCategorySp.setAdapter(dataAdapter);
			
		}
		
	}

	
	private void ProductDisplayListView(String CategoryID) {
		 
		Log.e("****************", "ppppppppppppppppppp"+getPreference("FiscalYearID"));
		ItemListFromDB.clear();
		
//		Cursor c = LoginActivity.myDB.rawQuery("SELECT * FROM product_market_table where product_category_id="+"'"+CategoryID+"'"+"and outlet_id="+"'"+_OutletID+"'", null);
		Cursor c = LoginActivity.myDB.rawQuery("SELECT * FROM product_market_table where product_category_id="+"'"+CategoryID+"'", null);
		if (c != null) {
			if (c.moveToFirst()) {
				do {
					
					 
					String product_id = c.getString(c.getColumnIndex("product_id"));
					String product_name = c.getString(c.getColumnIndex("product_name"));
					String boolean12 = c.getString(c.getColumnIndex("boolean12"));
					
					
					
					Log.e("****************", "&&&&==============&&&&"+_ProductCategoryID+"     "+product_id+"------------"+product_name+"--bool"+boolean12);
					
//					 Product product = new Product(product_id, product_name, bool);
					 
					 HashMap<String, String> product_list_map = new HashMap<String, String>();
					 
					 product_list_map.put("product_category_id",CategoryID);
					 product_list_map.put("product_id",product_id);
					 product_list_map.put("product_name",product_name);
					 product_list_map.put("boolean12",boolean12);
					
					 
					 ItemListFromDB.add(product_list_map);
					/*ProductID.add(product_id);
					ProductName.add(product_name);*/
					
				} while (c.moveToNext());
			}
			
		  dataAdapter = new ProductReturnNCPAdaper(this, ItemListFromDB, getPreference("SO"), _OutletID);
		  ListView listView = (ListView) findViewById(R.id.ProductListView);
		  // Assign adapter to ListView
		  listView.setAdapter(dataAdapter);
		 
		 
		
	    	}
		 }
	
	
	private void ProductDisplayListView() {
		
		Log.e("****************", "ppppppppppppppppppp"+getPreference("FiscalYearID"));
		ItemListFromDB.clear();
		
//		Cursor c = LoginActivity.myDB.rawQuery("SELECT * FROM product_market_table where  outlet_id="+"'"+_OutletID+"'", null);
		Cursor c = LoginActivity.myDB.rawQuery("SELECT * FROM product_market_table", null);
		if (c != null) {
			if (c.moveToFirst()) {
				do {
					
					
					String product_id = c.getString(c.getColumnIndex("product_id"));
					String product_name = c.getString(c.getColumnIndex("product_name"));
					String boolean12 = c.getString(c.getColumnIndex("boolean12"));
					
					
					
					Log.e("****************", "&&&&==============&&&&"+_ProductCategoryID+"     "+product_id+"------------"+product_name+"--bool"+boolean12);
					
//					 Product product = new Product(product_id, product_name, bool);
					
					HashMap<String, String> product_list_map = new HashMap<String, String>();
					
					
					product_list_map.put("product_id",product_id);
					product_list_map.put("product_name",product_name);
					product_list_map.put("boolean12",boolean12);
					
					
					ItemListFromDB.add(product_list_map);
					/*ProductID.add(product_id);
					ProductName.add(product_name);*/
					
				} while (c.moveToNext());
			}
			
			dataAdapter = new ProductReturnNCPAdaper(this, ItemListFromDB, getPreference("SO"), _OutletID);
			ListView listView = (ListView) findViewById(R.id.ProductListView);
			// Assign adapter to ListView
			listView.setAdapter(dataAdapter);
			
			
			
		}
	}


	/*private void ProductCategoryParse(String outletId)
	{
		Cursor c = LoginActivity.myDB.rawQuery("SELECT * FROM product_categories_for_add_vehicle_table where outlet_id="+"'"+outletId+"'", null);
		if (c != null) {
			if (c.moveToFirst()) {
				do {

					String product_category_id = c.getString(c.getColumnIndex("product_category_id"));
					String product_category_name = c.getString(c.getColumnIndex("product_category_name"));

					ProductCategoryID.add(product_category_id);
					ProductCategoryName.add(product_category_name);

				} while (c.moveToNext());
			}

			ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(ProductReturnNCPActivity.this,android.R.layout.simple_spinner_item, ProductCategoryName);
			dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
			ProductCategorySp.setAdapter(dataAdapter);

		}

	}*/



	/*private void ProductDisplayListView(String CategoryID) {

		Log.e("****************", "&&&&=====++++++++++++++++==&&&&"+_ProductCategoryID);
		ItemListFromDB.clear();

		Cursor c = LoginActivity.myDB.rawQuery("SELECT * FROM product_for_add_vehicle_table where product_category_id="+"'"+CategoryID+"'"+"and so_id="+"'"+getPreference("SO")+"'", null);
		if (c != null) {
			if (c.moveToFirst()) {
				do {


					String product_id = c.getString(c.getColumnIndex("product_id"));
					String product_name = c.getString(c.getColumnIndex("product_name"));
					String boolean12 = c.getString(c.getColumnIndex("boolean12"));

					Log.e("****************", "&&&&==============&&&&"+_ProductCategoryID+"     "+product_id+"------------"+product_name+"--bool"+boolean12);

					//					 Product product = new Product(product_id, product_name, bool);

					HashMap<String, String> product_list_map = new HashMap<String, String>();

					product_list_map.put("product_category_id",CategoryID);
					product_list_map.put("product_id",product_id);
					product_list_map.put("product_name",product_name);
					product_list_map.put("boolean12",boolean12);

					ItemListFromDB.add(product_list_map);


				} while (c.moveToNext());
			}

			//create an ArrayAdaptar from the String Array
			dataAdapter = new ProductReturnNCPAdaper(this, ItemListFromDB, getPreference("SO"));
			ListView listView = (ListView) findViewById(R.id.ProductListView);
			// Assign adapter to ListView
			listView.setAdapter(dataAdapter);

		}
	}*/






	@Override
	public boolean onKeyDown(int keyCode, KeyEvent event) {
		// TODO Auto-generated method stub
		if(keyCode==KeyEvent.KEYCODE_BACK)
		{
			Intent idd = new Intent(ProductReturnNCPActivity.this, SO_Product_Return_NCP_ListActivity.class);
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

			Intent idd = new Intent(ProductReturnNCPActivity.this, SO_Product_Return_NCP_ListActivity.class);
			startActivity(idd);
			finish();
		}

		else if(v.getId()==R.id.btn_home){ 
			Intent intent = new Intent(ProductReturnNCPActivity.this, MainActivity.class);
			startActivity(intent);
			finish();  
		}

	}
}
