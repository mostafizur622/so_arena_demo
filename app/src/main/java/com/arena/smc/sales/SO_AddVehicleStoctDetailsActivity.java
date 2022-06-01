package com.arena.smc.sales;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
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
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.LinearLayout.LayoutParams;

import com.arena.print.PrintAddVehicleStoctDetailsActivity;
import com.arena.smc.adaper.ProductNameForAddVehicleAdaper;
import com.arena.smc.adaper.ProductNameForAddVehicleDeatils;
import com.arena.smc.util.ParentActivity;
import com.arena.smc.util.TempData;



public class SO_AddVehicleStoctDetailsActivity extends ParentActivity  implements OnClickListener{

	ProductNameForAddVehicleDeatils Adapter;
	ListView list_add_vehicle_details;
	
	private Button btnBack, btnHome;
	TextView HeaderTitleTv, CodeNoTv;
	Button SaveBtn;
	TextView DateTv;
	
	DatabaseHandler db;
	
	ArrayList<HashMap<String, String>> ItemListFromDB = new ArrayList<HashMap<String, String>>();
	
	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		requestWindowFeature(Window.FEATURE_NO_TITLE);
		setContentView(R.layout.so_add_vehicle_stock);
		
		db=new DatabaseHandler(this);
		TextView txtUser=(TextView)findViewById(R.id.txtUser);
		txtUser.setText(getPreference("UserName"));

		DisplayMetrics dm = new DisplayMetrics();
		getWindowManager().getDefaultDisplay().getMetrics(dm);
		int width=dm.widthPixels/22;


		LinearLayout layout = (LinearLayout)findViewById(R.id.layoutBg);
		LayoutParams params = new LayoutParams(LayoutParams.MATCH_PARENT,LayoutParams.MATCH_PARENT);            
		params.setMargins(width, 0, width, 0); 
		layout.setLayoutParams(params);
		
		list_add_vehicle_details = (ListView)findViewById(R.id.list_add_vehicle_details);
		HeaderTitleTv = (TextView)findViewById(R.id.txtTitleName);
		CodeNoTv = (TextView)findViewById(R.id.txtSOCode);
		HeaderTitleTv.setText("Add Vehicle Stock");
		CodeNoTv.setText(getPreference("SO"));
		
		initiateButtons(btnBack, R.id.btn_back);
		initiateButtons(btnHome, R.id.btn_home); 
		
		
		DateTv = (TextView)findViewById(R.id.DateTxt);
		DateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");
		Date date = new Date();
		DateTv.setText(dateFormat.format(date));
		
		SaveBtn = (Button)findViewById(R.id.SaveButton);
		
		
		Log.e("TempData", TempData.VehicalList.toString());
		  Adapter = new ProductNameForAddVehicleDeatils(this, TempData.VehicalList, getPreference("SO"));
//		  ListView listView = (ListView) findViewById(R.id.ProductListView);
		  list_add_vehicle_details.setAdapter(Adapter);
		  
		  
	
		
		SaveBtn.setOnClickListener(new OnClickListener() {
			
			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub
				
				
				
//				
				ArrayList<HashMap<String, String>> VehicleData=Adapter.getArrayList();
				
				Log.e("Array List", VehicleData.toString());
				for(int i=0;i<VehicleData.size();i++)
				{
					Log.e("STATUS", "INSERTED");
				HashMap<String,String> map=VehicleData.get(i);
				HashMap<String,String> addData=new HashMap<String,String>();
				addData.put("so_id",map.get("so_id"));
				addData.put("product_id",map.get("product_id"));
				addData.put("quantity",map.get("quantity"));
				addData.put("unit",map.get("unit"));
						
			
				
				String product_category_id = "";
				// Getting Product Category ID from product data table for inserting in product for add vehicle table
				//Cursor cgetcat =db.rawQuery("SELECT category_id FROM product_categories where product_id='"+map.get("product_id")+"' AND so_id="+"'"+getPreference("SO")+"'");
				Log.e("product_categoryId qry:","SELECT product_category_id FROM product_data_table where product_id="+"'"+map.get("product_id")+"'"+"and so_id="+"'"+getPreference("SO")+"'");
				//Log.e("product_category_id count",""+cgetcat.getCount());
				
				Cursor cgetcat =db.rawQuery("SELECT product_category_id FROM products where product_id='"+map.get("product_id")+"'");
	
				if (cgetcat != null) {
					if (cgetcat.moveToFirst()) {
						do {
							
							 
							product_category_id = cgetcat.getString(0);
							
							
						} while (cgetcat.moveToNext());
					}
				}
				
				addData.put("product_category_id",product_category_id);
				addData.put("batch_no",map.get("batch_no"));
				addData.put("expire_date",map.get("expire_date"));
				addData.put("current_inventory_id",map.get("current_inventory_id"));
				addData.put("product_type_id",map.get("project_type_id"));


				SaveBtn.setEnabled(false);
			
				
				double updateQuantity=0;
				String id="";
				String VanCheck="SELECT _id, quantity FROM van_stocks WHERE product_id='"+map.get("product_id")+"'"+" AND batch_no='"+map.get("batch_no")+"' AND expire_date='"+map.get("expire_date")+"' AND current_inventory_id='"+map.get("current_inventory_id")+"'";
				Log.e("VanCheck", VanCheck);
				Cursor cursorVanStock=db.rawQuery(VanCheck);
				Log.e("cursorVanStock Count:", ""+cursorVanStock.getCount());
				
				if(cursorVanStock.getCount()<=0)
					db.InsertTable(addData, "van_stocks");
				else
				{
					if(cursorVanStock.moveToFirst())
					{
						do{
							id=cursorVanStock.getString(0);
							Log.e("updatevan_details",cursorVanStock.getString(1)+"    "+Double.parseDouble(map.get("quantity")));
							updateQuantity=Double.parseDouble(cursorVanStock.getString(1))+Double.parseDouble(map.get("quantity"));
							
						}while(cursorVanStock.moveToNext());
					}
					String upateVan="UPDATE van_stocks SET quantity='"+updateQuantity+"' WHERE _id="+id;
					Log.e("upateVan",upateVan);
				    db.excQuery(upateVan);
				}

				
				
				/*String total_quantity=String.valueOf(Double.parseDouble(map.get("stock_amount"))-Double.parseDouble(map.get("quantity")));
				Log.e("Updated Quantity:", total_quantity);*/

					Double total_quantity = Double.parseDouble(map.get("stock_amount"))-Double.parseDouble(map.get("quantity"));
					Log.e("---", "Updated_Quantity: "+total_quantity+" "+ Double.parseDouble(map.get("stock_amount"))+"  "+Double.parseDouble(map.get("quantity")));
				
				
				int so_stock_id=0;
				String So_stockCheck="SELECT _id FROM so_stocks WHERE batch_no = '"+map.get("batch_no")+"'"+" and so_id="+"'"+getPreference("SO")+"'"+"   AND product_id='"+map.get("product_id")+"' AND expire_date='"+map.get("expire_date")+"'";
				Log.e("So_stockCheck", So_stockCheck);
				Cursor cursorSoStock=db.rawQuery(So_stockCheck);
				if (cursorSoStock != null) {
					if (cursorSoStock.moveToFirst()) {
						do {
							

							 so_stock_id = cursorSoStock.getInt(0);
							

						} while (cursorSoStock.moveToNext());
					}
				}
				
				
				
				String VanStockquery="UPDATE van_stocks SET so_stock_id = '"+so_stock_id+"'"+" WHERE batch_no = "+"'"+map.get("batch_no")+"'"+" and so_id="+"'"+getPreference("SO")+"'"+"   AND product_id='"+map.get("product_id")+"' AND expire_date='"+map.get("expire_date")+"'";
				Log.e("VanStockquery",VanStockquery);
				db.excQuery(VanStockquery);
				
				
				
				String query="UPDATE so_stocks SET quantity = "+"'"+ParentActivity.SpecialroundTwoDecimals(total_quantity+"")+"'"+" WHERE batch_no = "+"'"+map.get("batch_no")+"'"+" and so_id="+"'"+getPreference("SO")+"'"+"   AND product_id='"+map.get("product_id")+"' AND expire_date='"+map.get("expire_date")+"'";
				Log.e("query",query);
				db.excQuery(query);

				
				savePreference(map.get("product_id"), "");

				}
				Log.e("-------------------", "---------------VehicleData--------------------"+VehicleData.toString());
				
				
				TempData.AddVehicleStoctDetailsPrint = VehicleData;
				Intent idn = new Intent(SO_AddVehicleStoctDetailsActivity.this, PrintAddVehicleStoctDetailsActivity.class);
				idn.putExtra("Date",  DateFormatedConverter(getCurrentDate()));
				startActivity(idn);
				finish();
			}
		});
		
		
		//ProductDisplayListView();
	}

	
	private void ProductDisplayListView() {
		 
//		Log.e("****************", "&&&&=====++++++++++++++++==&&&&"+_ProductCategoryID);
		ItemListFromDB.clear();
		
		
		Cursor c5 = LoginActivity.myDB.rawQuery("SELECT * FROM product_for_add_vehicle_table where boolean12="+"'"+"true"+"'"+"and so_id="+"'"+getPreference("SO")+"'", null);
		if (c5 != null) {
			if (c5.moveToFirst()) {
				do {
					
					 
					String product_id = c5.getString(c5.getColumnIndex("product_id"));
					String product_name = c5.getString(c5.getColumnIndex("product_name"));
					String quantity = c5.getString(c5.getColumnIndex("product_quantity"));
					String boolean12 = c5.getString(c5.getColumnIndex("boolean12"));
					
					Log.e("****************", "&&&&==============&&&&"+"     "+product_id+"------------"+product_name+"--Quantity"+quantity);
					Log.e("****************", "&&&&=====ooooooo=========&&&&"+boolean12);

					 
					 HashMap<String, String> product_list_map = new HashMap<String, String>();

					 product_list_map.put("product_id",product_id);
					 product_list_map.put("product_name",product_name);
					 product_list_map.put("quantity",quantity);
					 
					 ItemListFromDB.add(product_list_map);
					
					
				} while (c5.moveToNext());
			}
			
		  Adapter = new ProductNameForAddVehicleDeatils(this, reOrder(ItemListFromDB), getPreference("SO"));
//		  ListView listView = (ListView) findViewById(R.id.ProductListView);
		  list_add_vehicle_details.setAdapter(Adapter);
		 
	    	}
		 }
	
	@Override
	public boolean onKeyDown(int keyCode, KeyEvent event) {
		// TODO Auto-generated method stub
		if(keyCode==KeyEvent.KEYCODE_BACK)
		{

			Intent idd = new Intent(SO_AddVehicleStoctDetailsActivity.this, SO_AddVehicleStoctActivity.class);
			idd.putExtra("From", "back");
			idd.putExtra("Name", "AddVehicleStoct");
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

			Intent idd = new Intent(SO_AddVehicleStoctDetailsActivity.this, SO_AddVehicleStoctActivity.class);
			idd.putExtra("From", "back");
			idd.putExtra("Name", "AddVehicleStoct");
			startActivity(idd);
			finish();
		}

		else if(v.getId()==R.id.btn_home){ 
			Intent intent = new Intent(SO_AddVehicleStoctDetailsActivity.this, MainActivity.class);
			startActivity(intent);
			finish();  
		}

	}
}
