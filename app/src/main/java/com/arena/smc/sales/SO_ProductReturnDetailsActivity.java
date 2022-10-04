package com.arena.smc.sales;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;

import com.arena.smc.adaper.AdapterForProductReturnDetails;
import com.arena.smc.adaper.AdpaterForProductReturn;
import com.arena.smc.adaper.CustomOutletAdapter_ForProductReturn;
import com.arena.smc.adaper.ProductNameForAddVehicleAdaper;
import com.arena.smc.util.ParentActivity;
import com.arena.smc.util.TempData;



import android.app.Activity;
import android.app.DatePickerDialog;
import android.app.DatePickerDialog.OnDateSetListener;
import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.View.OnClickListener;
import android.widget.AdapterView;
import android.widget.AdapterView.OnItemClickListener;
import android.widget.AdapterView.OnItemSelectedListener;
import android.widget.ArrayAdapter;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.LinearLayout.LayoutParams;
import android.widget.Toast;

public class  SO_ProductReturnDetailsActivity extends ParentActivity implements OnClickListener,OnItemClickListener{

	private Button btnBack, btnHome;
	TextView HeaderTitleTv, CodeNoTv;

	Button buttonAdd, SaveBtn;
	ArrayList<HashMap<String, String>> ItemListFromDB = new ArrayList<HashMap<String, String>>();
	ArrayList<HashMap<String, String>> ItemListFromDBForDetails = new ArrayList<HashMap<String, String>>();

	

	ArrayList<String> ProductCategoryID=new ArrayList<String>();
	ArrayList<String> ProductCategoryName=new ArrayList<String>();
	String _ProductCategoryID;
	Spinner spProductCategory;

	DatabaseHandler db;
	AdapterForProductReturnDetails adapter;

	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		requestWindowFeature(Window.FEATURE_NO_TITLE);
		setContentView(R.layout.product_return_details);

		TextView txtUser=(TextView)findViewById(R.id.txtUser);
		txtUser.setText(getPreference("UserName"));
		
		db=new DatabaseHandler(this);
		
		HeaderTitleTv = (TextView)findViewById(R.id.txtTitleName);
		CodeNoTv = (TextView)findViewById(R.id.txtSOCode);
		HeaderTitleTv.setText("Product Return");
		CodeNoTv.setText(getPreference("SO"));

		spProductCategory = (Spinner)findViewById(R.id.spProductCategory);
		initiateButtons(btnBack, R.id.btn_back);
		initiateButtons(btnHome, R.id.btn_home); 


		DisplayMetrics dm = new DisplayMetrics();
		getWindowManager().getDefaultDisplay().getMetrics(dm);
		int width=dm.widthPixels/20;


		Log.e("PRODUCT RETRUN DEATILS",TempData.RerurnProductDetails.toString());
		
		for(int i=0;i<TempData.RerurnProductDetails.size();i++)
		{
			 HashMap<String, String> product_list_map2 = new HashMap<String, String>();
			 product_list_map2 = TempData.RerurnProductDetails.get(i);
				
			 
			 
			final String productID=product_list_map2.get("product_id");
			final String product_Name=product_list_map2.get("product_name");
			final String inventory_status_id=product_list_map2.get("inventory_status_id");
			
			 Log.e("productID  +++", "---   "+productID);
			 Log.e("product_Name  +++ ", "---   "+product_Name);
			 Log.e("inventory_status_id  +++ ", "---   "+inventory_status_id);

			 String query = "SELECT SS.*,P.product_name FROM so_stocks SS LEFT JOIN products P ON(SS.product_id = P.product_id) where SS.product_id='"+productID+"'";
			 Log.e("query",query);
//				Cursor c = db.rawQuery("SELECT SS.*,P.product_name FROM so_stocks SS LEFT JOIN products P ON(SS.product_id = P.product_id) where SS.product_id='"+productID+"' AND SS.quantity!=0");
				Cursor c = db.rawQuery("SELECT SS.*,P.product_name FROM so_stocks SS LEFT JOIN products P ON(SS.product_id = P.product_id) where SS.product_id='"+productID+"'");
				if (c != null) {
					if (c.moveToFirst()) {
						do {
							
							
							String Product_id = c.getString(c.getColumnIndex("product_id"));
							String Product_name = c.getString(c.getColumnIndex("product_name"));
							String Batch = c.getString(c.getColumnIndex("batch_no"));
							String ExpireDate = c.getString(c.getColumnIndex("expire_date"));
							String Unit = c.getString(c.getColumnIndex("unit"));
							String Quantity = c.getString(c.getColumnIndex("quantity"));
							

							 Log.e("batch", "........."+Batch);
							 Log.e("expireDate", "........."+ExpireDate);
							 Log.e("unit", "........."+Unit);
							 Log.e("product_name", "........."+Product_name);					  
							 Log.e("quantity", "........."+Quantity);
							 
							 
							 HashMap<String, String> product_list_map = new HashMap<String, String>();
							 product_list_map.put("product_id",Product_id);
							 product_list_map.put("product_name",getProductNameWithPrice(product_Name,Product_id));
							 product_list_map.put("batch_no",Batch);
							 product_list_map.put("expire_date",ExpireDate);
							 product_list_map.put("Stock_quantity",Quantity);
							 product_list_map.put("Flag","");
							 product_list_map.put("quantity","0.00");
							 product_list_map.put("unit",Unit);
							 product_list_map.put("inventory_status_id",inventory_status_id);
							 
							 ItemListFromDBForDetails.add(product_list_map);
							 
						}while (c.moveToNext());
					}
				}
				
		}

		  adapter = new AdapterForProductReturnDetails(this, ItemListFromDBForDetails);
		  ListView listView = (ListView) findViewById(R.id.list);
		  listView.setAdapter(adapter);

	}

	private String getProductNameWithPrice(String product_name,String Product_id) {
		Cursor c = db.rawQuery("select price from product_combinations where product_id ="+Product_id+" order by min_quantity ASC limit 1");
		c.moveToFirst();
		if (c!=null && c.getCount()>0){
			product_name= product_name+"("+c.getString(0)+")";
		}

		return product_name;
	}


	@Override
	public boolean onKeyDown(int keyCode, KeyEvent event) {
		// TODO Auto-generated method stub
		if(keyCode==KeyEvent.KEYCODE_BACK)
		{
			
			Log.e("ON BACK","................"+TempData.SelectedProductList.toString());
			//clearPref();
			Intent idd = new Intent(SO_ProductReturnDetailsActivity.this, SO_ProductReturnActivity.class);
			idd.putExtra("From", "GENERAL");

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
			//clearPref();
			Intent idd = new Intent(SO_ProductReturnDetailsActivity.this, SO_ProductReturnActivity.class);
			idd.putExtra("From", "GENERAL");
			startActivity(idd);
			finish();
		}

		else if(v.getId()==R.id.btn_home){ 
			//clearPref();
			Intent intent = new Intent(SO_ProductReturnDetailsActivity.this, MainActivity.class);
			startActivity(intent);
			finish();  
		}

	}


	@Override
	public void onItemClick(AdapterView<?> arg0, View arg1, int arg2, long arg3) {
		// TODO Auto-generated method stub

	}

	public void clearPref()
	{
		for(int i=0;i<TempData.RerurnProductDetails.size();i++)
			 savePreference(TempData.RerurnProductDetails.get(i).get("product_id"), "");
	}
	

}
