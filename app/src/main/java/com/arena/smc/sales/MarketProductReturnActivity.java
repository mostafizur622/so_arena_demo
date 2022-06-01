package com.arena.smc.sales;

import java.util.ArrayList;
import java.util.HashMap;

import com.arena.smc.adaper.MarketReturnProductAdaper;
import com.arena.smc.adaper.ProductNameAdaper;
import com.arena.smc.adaper.ProductNameForAddVehicleAdaper;
import com.arena.smc.util.ParentActivity;
import com.arena.smc.util.Product;
import android.os.Bundle;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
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

public class MarketProductReturnActivity extends ParentActivity implements OnClickListener{

	
	private Button btnBack, btnHome;
	TextView HeaderTitleTv, CodeNoTv;
	
	Button NextButton;

	Spinner ProductCategorySp;
	MarketReturnProductAdaper dataAdapter = null;


	ArrayList<String> ProductCategoryID=new ArrayList<String>();
	ArrayList<String> ProductCategoryName=new ArrayList<String>();
	String _ProductCategoryID;
	
	ArrayList<String> ProductID=new ArrayList<String>();
	ArrayList<String> ProductName=new ArrayList<String>();
	
	ArrayList<Product> ProductList = new ArrayList<Product>();
	
	ArrayList<HashMap<String, String>> ItemListFromDB = new ArrayList<HashMap<String, String>>();
	String Product_name12="";

	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		requestWindowFeature(Window.FEATURE_NO_TITLE);
		setContentView(R.layout.sales_order);

		TextView txtUser=(TextView)findViewById(R.id.txtUser);
		txtUser.setText(getPreference("UserName"));


		HeaderTitleTv = (TextView)findViewById(R.id.txtTitleName);
		CodeNoTv = (TextView)findViewById(R.id.txtSOCode);
		HeaderTitleTv.setText("Outlet Return NCP to SO");
		CodeNoTv.setText(getPreference("FiscalYearID"));
		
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


		ProductCategoryParse();
//		ProductDisplayListView();

		ProductCategorySp.setOnItemSelectedListener(new OnItemSelectedListener() {

			@Override
			public void onItemSelected(AdapterView<?> arg0, View arg1,
					int arg2, long arg3) {
				// TODO Auto-generated method stub

				_ProductCategoryID = ProductCategoryID.get(arg2);
				String _ProductCategoryName = ProductCategoryName.get(arg2);
				ProductDisplayListView(_ProductCategoryID);
				
				Log.e("****************", "&&&&&&&&&&&&&&&&&&&&&&"+_ProductCategoryID+"     "+_ProductCategoryName);
				if(!_ProductCategoryID.equals("00"))
				{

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
				
				Intent idn = new Intent(MarketProductReturnActivity.this, MarketProductReturnDetailsActivity.class);
				startActivity(idn);
				finish();
			
			}
		});
	}
	
	
	
	private void ProductCategoryParse()
	{
		Cursor c = LoginActivity.myDB.rawQuery("SELECT * FROM product_market_categories_table where so_id="+"'"+getPreference("SO")+"'"+"and outlet_id="+"'"+getPreference("FiscalYearID")+"'", null);
		if (c != null) {
			if (c.moveToFirst()) {
				do {

					String product_category_id = c.getString(c.getColumnIndex("product_category_id"));
					String product_category_name = c.getString(c.getColumnIndex("product_category_name"));
									
					ProductCategoryID.add(product_category_id);
					ProductCategoryName.add(product_category_name);

				} while (c.moveToNext());
			}
			
			ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(MarketProductReturnActivity.this,R.layout.spinner_text, ProductCategoryName);
			dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
			ProductCategorySp.setAdapter(dataAdapter);
			
		}
		
	}

	
	
	private void ProductDisplayListView(String CategoryID) {
		 
		Log.e("****************", "ppppppppppppppppppp"+getPreference("FiscalYearID"));
		ItemListFromDB.clear();
		
		Cursor c = LoginActivity.myDB.rawQuery("SELECT * FROM product_market_table where product_category_id="+"'"+CategoryID+"'"+"and outlet_id="+"'"+getPreference("FiscalYearID")+"'", null);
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
			
		  dataAdapter = new MarketReturnProductAdaper(this, ItemListFromDB, getPreference("SO"),getPreference("FiscalYearID"));
		  ListView listView = (ListView) findViewById(R.id.ProductListView);
		  // Assign adapter to ListView
		  listView.setAdapter(dataAdapter);
		 
		 
		
	    	}
		 }
	
	
	
		 
		
	
	@Override
	public boolean onKeyDown(int keyCode, KeyEvent event) {
		// TODO Auto-generated method stub
		if(keyCode==KeyEvent.KEYCODE_BACK)
		{
			Intent idd = new Intent(MarketProductReturnActivity.this, OutletAccountActivity.class);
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

			Intent idd = new Intent(MarketProductReturnActivity.this, OutletAccountActivity.class);
			startActivity(idd);
			finish();
		}

		else if(v.getId()==R.id.btn_home){ 
			Intent intent = new Intent(MarketProductReturnActivity.this, MainActivity.class);
			startActivity(intent);
			finish();  
		}

	}
}
