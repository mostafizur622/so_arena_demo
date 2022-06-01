package com.arena.smc.sales;

import java.util.ArrayList;
import java.util.HashMap;

import com.arena.smc.adaper.DoctorVisitProductsAdaper;
import com.arena.smc.adaper.ProductNameAdaper;
import com.arena.smc.adaper.ProductNameForAddVehicleAdaper;
import com.arena.smc.util.ParentActivity;
import com.arena.smc.util.Product;
import com.arena.smc.util.TempData;

import android.os.Bundle;
import android.preference.PreferenceManager;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.SharedPreferences.Editor;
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

public class DoctorVisitProductActivity extends ParentActivity implements OnClickListener{


	private Button btnBack, btnHome;
	TextView HeaderTitleTv, CodeNoTv;

	Button NextButton;

	Spinner ProductCategorySp;
//	LinearLayout ChallanNoLayout;
	DoctorVisitProductsAdaper dataAdapter = null;


	ArrayList<String> ProductCategoryID=new ArrayList<String>();
	ArrayList<String> ProductCategoryName=new ArrayList<String>();
	String _ProductCategoryID;

	ArrayList<String> ProductID=new ArrayList<String>();
	ArrayList<String> ProductName=new ArrayList<String>();

	ArrayList<Product> ProductList = new ArrayList<Product>();

	ArrayList<HashMap<String, String>> ItemListFromDB = new ArrayList<HashMap<String, String>>();
	String back="";
	String ActivityName="";


	ArrayList<String> ClaimID=new ArrayList<String>();
	ArrayList<String> ClaimName=new ArrayList<String>();
	String _ClaimType;

	ArrayList<String> ChallanID=new ArrayList<String>();
	ArrayList<String> ChallanNO=new ArrayList<String>();
	public String _ChallanID="",_ChallanNO = "";

	DatabaseHandler db;
//	String PlaceVisit,NightHolting;
	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		requestWindowFeature(Window.FEATURE_NO_TITLE);
		setContentView(R.layout.sales_order);

		db=new DatabaseHandler(this);
		TextView txtUser=(TextView)findViewById(R.id.txtUser);
		txtUser.setText(getPreference("UserName"));
		
		

		Bundle b = getIntent().getExtras();
		/* PlaceVisit = b.getString("PlaceVisit");
		 NightHolting = b.getString("NightHolting");*/
		 ActivityName = b.getString("ActivityName");
		
		 if(ActivityName.equals("Doctor_Visit_Add")){
			 ((LinearLayout)findViewById(R.id.layThanaSpinner)).setVisibility(View.GONE);
		 } else if(ActivityName.equals("SessionGiftSampleActivity")){
			 ((LinearLayout)findViewById(R.id.layThanaSpinner)).setVisibility(View.GONE);
		 }
		 






		HeaderTitleTv = (TextView)findViewById(R.id.txtTitleName);
		CodeNoTv = (TextView)findViewById(R.id.txtSOCode);
		HeaderTitleTv.setText("Products");
		CodeNoTv.setText(getPreference("SO"));

		initiateButtons(btnBack, R.id.btn_back);
		initiateButtons(btnHome, R.id.btn_home); 

		DisplayMetrics dm = new DisplayMetrics();
		getWindowManager().getDefaultDisplay().getMetrics(dm);
		int width=dm.widthPixels/24;


		LinearLayout layout = (LinearLayout)findViewById(R.id.layoutBg);
		LayoutParams params = new LayoutParams(LayoutParams.MATCH_PARENT,LayoutParams.MATCH_PARENT);            
		params.setMargins(width, 0, width, 0); 
		layout.setLayoutParams(params);


		NextButton = (Button)findViewById(R.id.NextButton);
		ProductCategorySp = (Spinner)findViewById(R.id.spProductCategory);

				

		ProductCategoryParse();
		//		ProductDisplayListView();
		ProductDisplayListView("0");
		ProductCategorySp.setOnItemSelectedListener(new OnItemSelectedListener() {

			@Override
			public void onItemSelected(AdapterView<?> arg0, View arg1,
					int arg2, long arg3) {
				// TODO Auto-generated method stub

				_ProductCategoryID = ProductCategoryID.get(arg2);
				Log.e("_ProductCategoryID",""+_ProductCategoryID);
				String _ProductCategoryName = ProductCategoryName.get(arg2);
				//ProductDisplayListView(_ProductCategoryID);

				Log.e("****************", "&&&&&&&&&&&&&&&&&&&&&&"+_ProductCategoryID+"     "+_ProductCategoryName);
				if(_ProductCategoryID.equals("0"))
				{
					ProductDisplayListView("0");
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



	}


	private void ProductCategoryParse()
	{

		ProductCategoryID.clear();
		ProductCategoryName.clear();
		ProductCategoryID.add("0");
		ProductCategoryName.add("All");

		String proIn="IN(";
		Cursor c1=db.rawQuery("SELECT DISTINCT product_category_id FROM so_stocks where so_id="+"'"+getPreference("SO")+"'");
		Log.e("Count",""+c1.getCount());
		if (c1 != null) {
			if (c1.moveToFirst()) {
				do {

					String product_id = c1.getString(c1.getColumnIndex("product_category_id"));
					proIn=proIn+"'"+product_id+"'"+",";

				} while (c1.moveToNext());
			}
			//Log.e("proIn", " "+proIn);
			if(proIn != "IN(")
				proIn=proIn.substring(0,proIn.length()-1);
		}
		proIn=proIn+")";
		Log.e("proIn", " "+proIn);



		Log.e("Query","SELECT * FROM product_categories where so_id="+"'"+getPreference("SO")+"' AND category_id "+proIn);
		//Cursor c = db.rawQuery("SELECT * FROM product_categories where so_id="+"'"+getPreference("SO")+"' AND category_id "+proIn);	
		Cursor c = db.rawQuery("SELECT * FROM product_categories where so_id="+"'"+getPreference("SO")+"'");	
		Log.e("CategoryCont:", c.getCount()+"");
		if (c != null) {
			if (c.moveToFirst()) {
				do {

					String product_category_id = c.getString(c.getColumnIndex("category_id"));
					String product_category_name = c.getString(c.getColumnIndex("category_name"));
					Log.e("product_category_id", " "+product_category_id);
					Log.e("product_category_name", " "+product_category_name);



					ProductCategoryID.add(product_category_id);
					ProductCategoryName.add(product_category_name);


				} while (c.moveToNext());
			}

			ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(DoctorVisitProductActivity.this,R.layout.spinner_text, ProductCategoryName);
			dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
			ProductCategorySp.setAdapter(dataAdapter);

		}

	}



	private void ProductDisplayListView(String CategoryID) {

		Log.e("****************", "&&&&=====++++++++++++++++==&&&&"+_ProductCategoryID);
		ItemListFromDB.clear();
		Cursor c2=null;
		
		/*if(CategoryID.equalsIgnoreCase("0"))
		{
			c = db.rawQuery("SELECT *FROM products where product_type_id in (2,3)");
			
		}
		else
		{ 
			c = db.rawQuery("SELECT *FROM products where product_category_id='"+CategoryID+"'");
			
		}*/
	
		
//		c = db.rawQuery("SELECT VK.product_id, VK.product_type_id, P.product_name FROM van_stocks VK LEFT JOIN products P ON(VK.product_id = P.product_id) where P.product_type_id in (2,3)");
//		Log.e("------------", "SELECT VK.product_id, P.product_type_id, P.product_name FROM van_stocks VK LEFT JOIN products P ON(VK.product_id = P.product_id) where .product_type_id in (2,3)");
		
		
		if(TempData.SESSION_SCREEN.equalsIgnoreCase("Session_Screen"))
		{
			c2 = db.rawQuery("SELECT product_id, product_name, product_type_id FROM products where product_type_id in (2,3)");
			if (c2 != null) {
				if (c2.moveToFirst()) {
					do {

						String product_id = c2.getString(0);
						String product_name = c2.getString(1);
						String product_type_id = c2.getString(2);
						
						Cursor c1 = db.rawQuery("SELECT product_id FROM van_stocks  where product_id='"+product_id+"' and quantity>0");
						if (c1!= null) {
							if (c1.moveToFirst()) {
								do {
									
									String productID = c1.getString(0);
									
									Log.e("~~~~~~~~~~~~~~~~~~~~", "product_id : "+productID);
									Log.e("~~~~~~~~~~~~~~~~~~~~", "product_name : "+product_name);
									Log.e("~~~~~~~~~~~~~~~~~~~~", "product_type_id : "+product_type_id);
									

								
									HashMap<String, String> product_list_map = new HashMap<String, String>();

									product_list_map.put("product_category_id",CategoryID);
									product_list_map.put("product_id",productID);
									product_list_map.put("product_name",product_name);
									product_list_map.put("product_type_id",product_type_id);
									
									if(getIndex(product_id,ItemListFromDB)<0)
										ItemListFromDB.add(product_list_map);
									
									
								}while (c1.moveToNext());
							}	
						}
						
				

					} while (c2.moveToNext());
				}			
				dataAdapter = new DoctorVisitProductsAdaper(this, reOrder(ItemListFromDB), getPreference("SO"), ActivityName);
				ListView listView = (ListView) findViewById(R.id.ProductListView);
				listView.setAdapter(dataAdapter);
				listView.setChoiceMode(ListView.CHOICE_MODE_MULTIPLE);
			}
		}

		else if(TempData.SESSION_SCREEN.equalsIgnoreCase("Doctor_Screen")){
			Log.e("SessionScreen11","getit");
			Cursor c = db.rawQuery("SELECT *FROM products where product_type_id in (2,3)");
			if (c != null) {
				if (c.moveToFirst()) {
					do {

						String product_id = c.getString(c.getColumnIndex("product_id"));
						String product_name = c.getString(c.getColumnIndex("product_name"));
						String product_type_id = c.getString(c.getColumnIndex("product_type_id"));

						Log.e("~~~~~~~~~~~~~~~~~~~~", "product_ids : "+product_id);
						Log.e("~~~~~~~~~~~~~~~~~~~~", "product_names : "+product_name);
						Log.e("~~~~~~~~~~~~~~~~~~~~", "product_type_ids : "+product_type_id);


						Cursor cursor = db.rawQuery("SELECT product_id FROM van_stocks  where product_id='"+product_id+"' and quantity>0");
						Log.e("output", "SELECT product_id FROM van_stocks  where product_id='"+product_id+"' and quantity>0");
						if(cursor!=null){
							if(cursor.moveToFirst()){
								do{
									String productId = cursor.getString(0);

									Log.e("prodId",productId);
									HashMap<String, String> product_list_map = new HashMap<String, String>();

									product_list_map.put("product_category_id",CategoryID);
									product_list_map.put("product_id",productId);
									product_list_map.put("product_name",product_name);
									product_list_map.put("product_type_id",product_type_id);

									if(getIndex(product_id,ItemListFromDB)<0)
										ItemListFromDB.add(product_list_map);
						/*ProductID.add(product_id);
						ProductName.add(product_name);*/
								}while(cursor.moveToNext());
							}
						}
					} while (c.moveToNext());
				}
				dataAdapter = new DoctorVisitProductsAdaper(this, reOrder(ItemListFromDB), getPreference("SO"), ActivityName);
				ListView listView = (ListView) findViewById(R.id.ProductListView);
				listView.setAdapter(dataAdapter);
				listView.setChoiceMode(ListView.CHOICE_MODE_MULTIPLE);
			}
		}
		else
		{
			Cursor c = db.rawQuery("SELECT *FROM products where product_type_id in (2,3)");
			if (c != null) {
				if (c.moveToFirst()) {
					do {

						String product_id = c.getString(c.getColumnIndex("product_id"));
						String product_name = c.getString(c.getColumnIndex("product_name"));
						String product_type_id = c.getString(c.getColumnIndex("product_type_id"));
						
						Log.e("~~~~~~~~~~~~~~~~~~~~", "product_id : "+product_id);
						Log.e("~~~~~~~~~~~~~~~~~~~~", "product_name : "+product_name);
						Log.e("~~~~~~~~~~~~~~~~~~~~", "product_type_id : "+product_type_id);
						


						HashMap<String, String> product_list_map = new HashMap<String, String>();

						product_list_map.put("product_category_id",CategoryID);
						product_list_map.put("product_id",product_id);
						product_list_map.put("product_name",product_name);
						product_list_map.put("product_type_id",product_type_id);

						if(getIndex(product_id,ItemListFromDB)<0)
							ItemListFromDB.add(product_list_map);
						/*ProductID.add(product_id);
						ProductName.add(product_name);*/

					} while (c.moveToNext());
				}			
				dataAdapter = new DoctorVisitProductsAdaper(this, reOrder(ItemListFromDB), getPreference("SO"), ActivityName);
				ListView listView = (ListView) findViewById(R.id.ProductListView);
				listView.setAdapter(dataAdapter);
				listView.setChoiceMode(ListView.CHOICE_MODE_MULTIPLE);
			}
		}
		
	}


	

	

	



	int getIndex(String value,ArrayList<HashMap<String,String>> orderList){
		int pos = -1;
		for(int i=0;i<orderList.size();i++)
		{
			HashMap<String,String> map=orderList.get(i);
			Log.e("PRODUCT_ID", map.get("product_id"));
			if(map.get("product_id").equalsIgnoreCase(value))
				pos=i;
		}

		return pos;
	}




	@Override
	public boolean onKeyDown(int keyCode, KeyEvent event) {
		// TODO Auto-generated method stub
		if(keyCode==KeyEvent.KEYCODE_BACK)
		{

			/*TempData.SampleProductList.clear();
			TempData.GiftProductList.clear();
			TempData.TotalProductList.clear();
			TempData.ProductQuantity.clear();
			TempData.chxSelected.clear();*/
			

			/*for(int i=0;i<ItemListFromDB.size();i++)
			{
				Log.e("PRODUCT_ID", ItemListFromDB.get(i).get("product_id"));
				savePreference(ItemListFromDB.get(i).get("product_id"),"");
			}
*/
			if(ActivityName.equals("Doctor_Visit_Add"))
			{

				/*Intent idd = new Intent(DoctorVisitProductActivity.this, Doctor_Visit_Add.class);
				startActivity(idd);*/
				finish();
			}
			else
			{
				/*Intent idd = new Intent(DoctorVisitProductActivity.this, SessionGiftSampleActivity.class);
				startActivity(idd);*/
				finish();
			}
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

			
			/*TempData.SampleProductList.clear();
			TempData.GiftProductList.clear();
			TempData.TotalProductList.clear();
			TempData.ProductQuantity.clear();
			TempData.chxSelected.clear();
			*/
			/*for(int i=0;i<ItemListFromDB.size();i++)
			{
				Log.e("PRODUCT_ID", ItemListFromDB.get(i).get("product_id"));
				savePreference(ItemListFromDB.get(i).get("product_id"),"");
			}
*/
			if(ActivityName.equals("Doctor_Visit_Add"))
			{

				/*Intent idd = new Intent(DoctorVisitProductActivity.this, Doctor_Visit_Add.class);
				startActivity(idd);*/
				finish();
			}
			else
			{
				/*Intent idd = new Intent(DoctorVisitProductActivity.this, SessionGiftSampleActivity.class);
				startActivity(idd);*/
				finish();
			}

		}

		else if(v.getId()==R.id.btn_home){ 
			for(int i=0;i<ItemListFromDB.size();i++)
			{
				Log.e("PRODUCT_ID", ItemListFromDB.get(i).get("product_id"));
				savePreference(ItemListFromDB.get(i).get("product_id"),"");
			}
			Intent intent = new Intent(DoctorVisitProductActivity.this, MainActivity.class);
			startActivity(intent);
			finishAffinity();  
		}

	}


	public void savePreferenceChallan(String key, String value) 
	{
		SharedPreferences sharedPreferences = PreferenceManager.getDefaultSharedPreferences(DoctorVisitProductActivity.this);
		Editor editor = sharedPreferences.edit();
		editor.putString(key, value);
		editor.commit();

	}

}
