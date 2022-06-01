package com.arena.smc.sales;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.view.Window;
import android.view.View.OnClickListener;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.LinearLayout.LayoutParams;

import com.arena.smc.adaper.MarketReturnProductAdaper;
import com.arena.smc.adaper.MarketReturnProductDetailsAdaper;
import com.arena.smc.adaper.ProductNameForAddVehicleAdaper;
import com.arena.smc.adaper.ProductNameForAddVehicleDeatils;
import com.arena.smc.adaper.ProductReturnNCPDeatilsAdapter;
import com.arena.smc.util.ParentActivity;



public class ProductReturnNCPDetailsActivity extends ParentActivity  implements OnClickListener{

	ProductReturnNCPDeatilsAdapter Adapter;
	ListView list_add_vehicle_details;
	
	private Button btnBack, btnHome;
	TextView HeaderTitleTv, CodeNoTv;
	Button SaveBtn;
	EditText RemarkEd;
	String OutletID="",OutletName="";
	
	ArrayList<HashMap<String, String>> ItemListFromDB = new ArrayList<HashMap<String, String>>();
	
	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		requestWindowFeature(Window.FEATURE_NO_TITLE);
		setContentView(R.layout.return_product_ncp);
		
		
		TextView txtUser=(TextView)findViewById(R.id.txtUser);
		txtUser.setText(getPreference("UserName"));

		Bundle b = getIntent().getExtras();
		if (b != null) {
			
			OutletID = b.getString("FiscalYearID");
			OutletName = b.getString("FIscalyearCode");
	    }
		
		
		DisplayMetrics dm = new DisplayMetrics();
		getWindowManager().getDefaultDisplay().getMetrics(dm);
		int width=dm.widthPixels/15;


		LinearLayout layout = (LinearLayout)findViewById(R.id.layoutBg);
		LayoutParams params = new LayoutParams(LayoutParams.MATCH_PARENT,LayoutParams.MATCH_PARENT);            
		params.setMargins(width, 0, width, 0); 
		layout.setLayoutParams(params);
		
		list_add_vehicle_details = (ListView)findViewById(R.id.list_add_vehicle_details);
		HeaderTitleTv = (TextView)findViewById(R.id.txtTitleName);
		CodeNoTv = (TextView)findViewById(R.id.txtSOCode);
		HeaderTitleTv.setText("Outlet Return NCP to SO");
		CodeNoTv.setText(getPreference("FiscalYearID"));
		
		initiateButtons(btnBack, R.id.btn_back);
		initiateButtons(btnHome, R.id.btn_home); 
		
		RelativeLayout navigation_bar12 = (RelativeLayout)findViewById(R.id.navigation_bar12);
		navigation_bar12.setVisibility(View.GONE);
		
		RemarkEd = (EditText)findViewById(R.id.RemarksEd);
		SaveBtn = (Button)findViewById(R.id.SaveButton);
		
		SaveBtn.setOnClickListener(new OnClickListener() {
			
			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub
				
				ProductSave();
				Intent idn = new Intent(ProductReturnNCPDetailsActivity.this, MainActivity.class);
				startActivity(idn);
				finish();
			}
		});
		
		
		ProductDisplayListView();
	}
	
	
	private void ProductDisplayListView() {
		 
//		Log.e("****************", "&&&&=====++++++++++++++++==&&&&"+_ProductCategoryID);
		ItemListFromDB.clear();
		
//		Cursor c = LoginActivity.myDB.rawQuery("SELECT * FROM product_market_table where boolean12="+"'"+"true"+"'"+" and so_id="+"'"+getPreference("SO")+"'"+" and outlet_id="+"'"+FiscalYearID+"'", null);
		Cursor c = LoginActivity.myDB.rawQuery("SELECT * FROM product_market_table where boolean12="+"'"+"true"+"'"+" and so_id="+"'"+getPreference("SO")+"'", null);
		if (c != null) {
			if (c.moveToFirst()) {
				do {
					
					 
					String product_id = c.getString(c.getColumnIndex("product_id"));
					String product_name = c.getString(c.getColumnIndex("product_name"));
					String quantity = c.getString(c.getColumnIndex("product_quantity"));
					String boolean12 = c.getString(c.getColumnIndex("boolean12"));
					String product_batch_no = c.getString(c.getColumnIndex("product_batch_no"));
					
					
					Log.e("****************", "&&&&=====ooooooo=========&&&& product_id"+product_id);
					Log.e("****************", "&&&&=====ooooooo=========&&&& product_name"+product_name);
					Log.e("****************", "&&&&=====ooooooo=========&&&& quantity"+quantity);
					Log.e("****************", "&&&&=====ooooooo=========&&&& product_batch_no"+product_batch_no);

					 
					 HashMap<String, String> product_list_map = new HashMap<String, String>();

					 product_list_map.put("product_id",product_id);
					 product_list_map.put("product_name",product_name);
					 product_list_map.put("quantity",quantity);
					 product_list_map.put("product_batch_no",product_batch_no);
					 product_list_map.put("remarks",RemarkEd.getText().toString());
					 
					 ItemListFromDB.add(product_list_map);
					
					
				} while (c.moveToNext());
			}
			
		  Adapter = new ProductReturnNCPDeatilsAdapter(this, ItemListFromDB, getPreference("SO"), OutletID);
//		  ListView listView = (ListView) findViewById(R.id.ProductListView);
		  list_add_vehicle_details.setAdapter(Adapter);
		 
	    	}
		 }
	
	
	
	private void ProductSave() {
		 
		
		ItemListFromDB.clear();
		
		Cursor c = LoginActivity.myDB.rawQuery("SELECT * FROM product_market_table", null);
		if (c != null) {
			if (c.moveToFirst()) {
				do {
					
//					getPreference("FIscalyearCode")
//					getPreference("FiscalYearID")
					 
					String product_id = c.getString(c.getColumnIndex("product_id"));
					String product_name = c.getString(c.getColumnIndex("product_name"));
					String product_quantity = c.getString(c.getColumnIndex("product_quantity"));
					String product_batch_no = c.getString(c.getColumnIndex("product_batch_no"));
					
					/*
					 	return_manager_table2.add("so_id");
				return_manager_table2.add("outlet_id");
				return_manager_table2.add("outlet_name");
				return_manager_table2.add("market_id");
				return_manager_table2.add("product_id");
				return_manager_table2.add("product_name");
				return_manager_table2.add("quantity");
				return_manager_table2.add("batch_no");
					 */
					
					/*		ArrayList<String> return_manager_table2=new ArrayList<String>();
				return_manager_table2.add("return_manager_table");
				return_manager_table2.add("so_id");
				return_manager_table2.add("outlet_id");
				return_manager_table2.add("outlet_name");
				return_manager_table2.add("market_id");
				return_manager_table2.add("product_id");
				return_manager_table2.add("product_name");
				return_manager_table2.add("quantity");
				return_manager_table2.add("return_quantity");
				return_manager_table2.add("batch_no");
				return_manager_table2.add("date");
				TABLE2.add(return_manager_table2);*/

					
					Log.e("HHHHHHHHHHHHHHHH", "HHHHHHHHHHHHHHHHH "+getCurrentDate());
					
					ArrayList<String> Return_Manager_Table=new ArrayList<String>();
					Return_Manager_Table.add("return_manager_table");
					Return_Manager_Table.add(getPreference("SO"));
					Return_Manager_Table.add(OutletID);
					Return_Manager_Table.add(OutletName);
					Return_Manager_Table.add("");
					Return_Manager_Table.add(product_id);
					Return_Manager_Table.add(product_name);
					Return_Manager_Table.add(product_quantity);
					Return_Manager_Table.add("");
					Return_Manager_Table.add(product_batch_no);
					Return_Manager_Table.add(getCurrentDate());
					InsertTable(Return_Manager_Table);
			

					
					
//					 LoginActivity.myDB.execSQL("UPDATE product_market_table SET boolean12 = "+"'"+"false"+"'"+", product_quantity="+"'"+""+"'"+" WHERE product_id = "+"'"+product_id+"'"+" and outlet_id="+"'"+FiscalYearID+"'");
					 LoginActivity.myDB.execSQL("UPDATE product_market_table SET boolean12 = "+"'"+"false"+"'"+", product_quantity="+"'"+""+"'"+" WHERE product_id = "+"'"+product_id+"'");
					
				} while (c.moveToNext());
			}
			
				
	    	}
		 }
	
	@Override
	public boolean onKeyDown(int keyCode, KeyEvent event) {
		// TODO Auto-generated method stub
		if(keyCode==KeyEvent.KEYCODE_BACK)
		{
			Intent idd = new Intent(ProductReturnNCPDetailsActivity.this, ProductReturnNCPActivity.class);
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

			Intent idd = new Intent(ProductReturnNCPDetailsActivity.this, ProductReturnNCPActivity.class);
			startActivity(idd);
			finish();
		}

		else if(v.getId()==R.id.btn_home){ 
			Intent intent = new Intent(ProductReturnNCPDetailsActivity.this, MainActivity.class);
			startActivity(intent);
			finish();  
		}

	}
}
