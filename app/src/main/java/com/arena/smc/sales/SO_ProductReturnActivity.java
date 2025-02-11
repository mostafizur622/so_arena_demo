package com.arena.smc.sales;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;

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

public class SO_ProductReturnActivity extends ParentActivity implements OnClickListener,OnItemClickListener{

	private Button btnBack, btnHome;
	TextView HeaderTitleTv, CodeNoTv;

	Button buttonAdd, SaveBtn;
	ArrayList<HashMap<String, String>> ItemListFromDB = new ArrayList<HashMap<String, String>>();


	ArrayList<String> MarketID=new ArrayList<String>();
	ArrayList<String> MarketName=new ArrayList<String>();
	String _MarketID;

	ArrayList<String> OutletID=new ArrayList<String>();
	ArrayList<String> OutletName=new ArrayList<String>();
	String outletID="";


	ArrayList<String> ProductCategoryID=new ArrayList<String>();
	ArrayList<String> ProductCategoryName=new ArrayList<String>();
	String _ProductCategoryID;
	Spinner spProductCategory;
	String from="";
	DatabaseHandler db;
	AdpaterForProductReturn adapter;
	Spinner spMarket,spOutlet,spMatarial,spThana;

	List<String> listThanaId= new ArrayList<String>();
	List<String> listThanaName= new ArrayList<String>();

	String ThanaId,ThanaName;

	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		requestWindowFeature(Window.FEATURE_NO_TITLE);
		setContentView(R.layout.product_return);

		
		 from=getIntent().getStringExtra("From");
		 TempData.OutletID="";
		 Log.e("----", "TempData.RerurnProductDetails: "+TempData.SelectedProductList.toString());
		 
		
		TextView txtUser=(TextView)findViewById(R.id.txtUser);
		txtUser.setText(getPreference("UserName"));
		
		db=new DatabaseHandler(this);
		
		HeaderTitleTv = (TextView)findViewById(R.id.txtTitleName);
		CodeNoTv = (TextView)findViewById(R.id.txtSOCode);
		LinearLayout llThana=(LinearLayout)findViewById(R.id.llThana);
		LinearLayout llMarket=(LinearLayout)findViewById(R.id.llMarket);
		LinearLayout llOutlet=(LinearLayout)findViewById(R.id.llOutlet);
		LinearLayout llMatarialConditions=(LinearLayout)findViewById(R.id.llMatarialConditions);
		
		
		if(from.equalsIgnoreCase("MEMO"))
		{
			HeaderTitleTv.setText("NCP Collection");
			llMarket.setVisibility(View.GONE);
			llOutlet.setVisibility(View.GONE);

		}
		
		if(from.equalsIgnoreCase("GENERAL"))
		{
			HeaderTitleTv.setText("Product Return");
			llMatarialConditions.setVisibility(View.VISIBLE);
			spMatarial=(Spinner)findViewById(R.id.spMatarial);
			
			Log.e("---", "TempData.MatarialConditions: "+TempData.MatarialConditions.toString());
			
			ArrayList<String> name= new ArrayList<String>();
			if(!(TempData.MatarialConditions.size() >0))
			{
				Cursor c=db.rawQuery("SELECT * FROM matarials");
				if(c.getCount()>0)
				{
					if(c.moveToFirst())
					{
						do{
							HashMap<String, String> map=new HashMap<String,String>();
							map.put("id", c.getString(c.getColumnIndex("id")));
							map.put("name", c.getString(c.getColumnIndex("name")));
							TempData.MatarialConditions.add(map);
							name.add(c.getString(c.getColumnIndex("name")));
						}while(c.moveToNext());
					}
				}
			}else
			{
			
			for(int i=0;i< TempData.MatarialConditions.size();i++)
				name.add(TempData.MatarialConditions.get(i).get("name"));
			}
			ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(SO_ProductReturnActivity.this,R.layout.spinner_text, name);
			dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
			spMatarial.setAdapter(dataAdapter);

			
		}	
			
		if(from.equalsIgnoreCase("NCP"))
		{
		HeaderTitleTv.setText("NCP Collection");
		llThana.setVisibility(View.VISIBLE);
		llMarket.setVisibility(View.VISIBLE);
		llOutlet.setVisibility(View.VISIBLE);
		spThana=(Spinner)findViewById(R.id.spThana);
		spMarket=(Spinner)findViewById(R.id.spMarket);
		spOutlet=(Spinner)findViewById(R.id.spOutlet);
//		MarketParse();
		ThanaParse();
			spThana.setOnItemSelectedListener(new OnItemSelectedListener() {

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

			spMarket.setOnItemSelectedListener(new OnItemSelectedListener() {
			
			@Override
			public void onItemSelected(AdapterView<?> arg0, View arg1,
					int arg2, long arg3) {
				// TODO Auto-generated method stub
				  
				    savePreference("MarketPosition", ""+arg2);
				    _MarketID = MarketID.get(arg2);
					OutletAllTableParse(_MarketID);
					TempData.MarketID=MarketID.get(arg2);
				   
				  
			}
			
			@Override
			public void onNothingSelected(AdapterView<?> arg0) {
				// TODO Auto-generated method stub
				
			}
		});
		
		
		
		
		spOutlet.setOnItemSelectedListener(new OnItemSelectedListener() {
			
			@Override
			public void onItemSelected(AdapterView<?> arg0, View arg1,
					int arg2, long arg3) {
				outletID = OutletID.get(arg2);
				savePreference(""+spMarket.getSelectedItemPosition(), ""+arg2);
				Log.e(".--..", "..outletID......."+outletID);
				TempData.OutletID=OutletID.get(arg2);
				Log.e("TempData.FiscalYearID", "........."+TempData.OutletID);
		}
			
			@Override
			public void onNothingSelected(AdapterView<?> arg0) {
				// TODO Auto-generated method stub
				
			}
		});

		
		}
		
		
		CodeNoTv.setText(getPreference("SO"));

		spProductCategory = (Spinner)findViewById(R.id.spProductCategory);
		initiateButtons(btnBack, R.id.btn_back);
		initiateButtons(btnHome, R.id.btn_home); 


		DisplayMetrics dm = new DisplayMetrics();
		getWindowManager().getDefaultDisplay().getMetrics(dm);
		int width=dm.widthPixels/20;



		ProductCategoryParse();

		
		spProductCategory.setOnItemSelectedListener(new OnItemSelectedListener() {

			@Override
			public void onItemSelected(AdapterView<?> arg0, View arg1,int arg2, long arg3) {
				   
				    _ProductCategoryID = ProductCategoryID.get(arg2);
				    Log.e("CategoryID", _ProductCategoryID);
					 ProductDisplayListView(_ProductCategoryID);
	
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

			ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(SO_ProductReturnActivity.this,R.layout.spinner_text, listThanaName);
			dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
			spThana.setAdapter(dataAdapter);
		}
	}


	private void MarketParse(String ThanaId)
	{
		MarketID.clear();
		MarketID.add("0");
		MarketName.clear();
		MarketName.add("All");
		Cursor c = db.rawQuery("SELECT * FROM markets where isDeactivated!='1' and thana_id = '"+ThanaId+"' ORDER BY market_name COLLATE NOCASE ASC");
		if (c != null) {
			if (c.moveToFirst()) {
				do {
					
					String Market_Id = c.getString(c.getColumnIndex("market_id"));
					String Market_Name = c.getString(c.getColumnIndex("market_name"));
					
					MarketID.add(Market_Id);
					MarketName.add(Market_Name);
					
				} while (c.moveToNext());
			}
			
			ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(SO_ProductReturnActivity.this,R.layout.spinner_text, MarketName);
			dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
			spMarket.setAdapter(dataAdapter);
			
			/*if(!getPreference("MarketPosition").equalsIgnoreCase("NO PREFERENCE"))
			{
				int pos=Integer.parseInt(getPreference("MarketPosition"));
				spMarket.setSelection(pos);
			}*/

			 
		}
		
	}

	
	
	private void OutletAllTableParse( String marketID)
	{
		
		OutletID.clear();
		OutletID.add("0");
		OutletName.clear();
		OutletName.add("All");
		Cursor c;
		/*if(!marketID.equalsIgnoreCase("0"))
		  c = db.rawQuery("SELECT * FROM outlets  WHERE market_id='"+marketID+"' and isDeactivated!='1' ORDER BY outlet_name COLLATE NOCASE ASC");
		else
			c = db.rawQuery("SELECT * FROM outlets where isDeactivated!='1' ORDER BY outlet_name COLLATE NOCASE ASC");*/

		c = db.rawQuery("SELECT * FROM outlets  WHERE market_id='"+marketID+"' and isDeactivated!='1' ORDER BY outlet_name COLLATE NOCASE ASC");
		if (c != null) {
			if (c.moveToFirst()) {
				do {
					
					String outlet_id = c.getString(c.getColumnIndex("outlet_id"));
					String outlet_name = c.getString(c.getColumnIndex("outlet_name"));
					OutletID.add(outlet_id);
					OutletName.add(outlet_name);
					
				} while (c.moveToNext());
			}
			ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(SO_ProductReturnActivity.this,R.layout.spinner_text, OutletName);
			dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
			spOutlet.setAdapter(dataAdapter);
			   
			Log.e("Saikat......", "Called this method");
			Log.e("......", "Saikat outlet pos pref: "+getPreference(""+spMarket.getSelectedItemPosition()));
			
			/*if(!getPreference(""+spMarket.getSelectedItemPosition()).equalsIgnoreCase("NO PREFERENCE"))
			{
				int pos=Integer.parseInt(getPreference(""+spMarket.getSelectedItemPosition()));
				spOutlet.setSelection(pos);
			}*/

			
		}
		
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
		
		
		Cursor c;
		
			if(from.equalsIgnoreCase("NCP"))
			c = db.rawQuery("SELECT * FROM product_categories where so_id="+"'"+getPreference("SO")+"'");	
			else
			c = db.rawQuery("SELECT * FROM product_categories where so_id="+"'"+getPreference("SO")+"' AND category_id "+proIn);	
	
			
			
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
			
			ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(SO_ProductReturnActivity.this,R.layout.spinner_text, ProductCategoryName);
			dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
			spProductCategory.setAdapter(dataAdapter);
			
		}
		
	}
	
	private void ProductDisplayListView(String ProductCategoryID)
	{
		ItemListFromDB.clear();
		Cursor c=null;
	
		if(from.equalsIgnoreCase("GENERAL"))
		{
		if(ProductCategoryID.equalsIgnoreCase("0"))
		{
			c = db.rawQuery("SELECT SS.*,P.product_name FROM so_stocks SS LEFT JOIN products P ON(SS.product_id = P.product_id) where SS.so_id="+"'"+getPreference("SO")+"' AND SS.quantity!=0");
			Log.e("QUERY FROM SO STOCKS:", "SELECT SS.*,P.product_name FROM so_stocks SS LEFT JOIN products P ON(SS.product_id = P.product_id) where SS.so_id="+"'"+getPreference("SO")+"' AND SS.quantity!=0");
		}
		else
		{ 
			c = db.rawQuery("SELECT SS.*,P.product_name FROM so_stocks SS LEFT JOIN products P ON(SS.product_id = P.product_id) where SS.product_category_id="+"'"+ProductCategoryID+"'"+"and SS.so_id="+"'"+getPreference("SO")+"' AND SS.quantity!=0");
			Log.e("QUERY FROM JOIN:", "SELECT SS.*,P.product_name FROM so_stocks SS LEFT JOIN products P ON(SS.product_id = P.product_id) where SS.product_category_id="+"'"+ProductCategoryID+"'"+"and SS.so_id="+"'"+getPreference("SO")+"' AND SS.quantity!=0");
			Log.e("COUNT:",""+c.getCount());
		}
	
		if (c != null) {
			if (c.moveToFirst()) {
				do {
					
					Log.e("CategoryID",ProductCategoryID);
					
					String product_id = c.getString(c.getColumnIndex("product_id"));
					String product_name = c.getString(c.getColumnIndex("product_name"));
					String batch = c.getString(c.getColumnIndex("batch_no"));
					String expireDate = c.getString(c.getColumnIndex("expire_date"));
					String unit = c.getString(c.getColumnIndex("unit"));
					String product_category_id = c.getString(c.getColumnIndex("product_category_id"));

					 Log.e("batch", "........."+batch);
					 Log.e("expireDate", "........."+expireDate);
					 Log.e("unit", "........."+unit);
					
					
					 HashMap<String, String> product_list_map = new HashMap<String, String>();
					 product_list_map.put("product_id",product_id);
					 product_list_map.put("product_name",product_name);
					 product_list_map.put("batch_no",batch);
					 product_list_map.put("expire_date",expireDate);
					 product_list_map.put("quantity","");
					 product_list_map.put("product_category_id",product_category_id);
					 product_list_map.put("unit",unit);
					 product_list_map.put("inventory_status_id", TempData.MatarialConditions.get(spMatarial.getSelectedItemPosition()).get("id"));

					 
					 if(getIndex(product_id,ItemListFromDB)<0)
					 ItemListFromDB.add(product_list_map);
					
					
					 
					

				} while (c.moveToNext());
			}
			
			

			}
			
		}
		else
		{
			//ncp return
			
			if(ProductCategoryID.equalsIgnoreCase("0"))
                c=db.rawQuery("SELECT * FROM products");
           else
               c=db.rawQuery("SELECT * FROM products WHERE product_category_id='"+ProductCategoryID+"'");

			
			if (c != null) {
				if (c.moveToFirst()) {
					do {
						
						Log.e("CategoryID",ProductCategoryID);
						
						if(!c.getString(c.getColumnIndex("product_type_id")).equalsIgnoreCase("3"))
						{
						String product_id = c.getString(c.getColumnIndex("product_id"));
						String product_name = c.getString(c.getColumnIndex("product_name"));
						
						 HashMap<String, String> product_list_map = new HashMap<String, String>();
						 product_list_map.put("product_name",product_name);
						 product_list_map.put("product_id",product_id);
						 product_list_map.put("batch_no","");
						 product_list_map.put("expire_date","");
						 product_list_map.put("quantity","");
						 product_list_map.put("product_category_id",ProductCategoryID);
						 product_list_map.put("unit","");
						 if(getIndex(product_id,ItemListFromDB)<0)
						 ItemListFromDB.add(product_list_map);
						}
						
					} while (c.moveToNext());
				}
			}
			
			
		}
		 
		
		
	  adapter = new AdpaterForProductReturn(from,this, reOrder(ItemListFromDB),_MarketID,outletID);

	  
	  ListView listView = (ListView) findViewById(R.id.listView1);
	  listView.setAdapter(adapter);
	    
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
			ClearPreference();
			Intent idd;
			if(from.equalsIgnoreCase("NCP"))
				 idd = new Intent(SO_ProductReturnActivity.this, SO_Product_Return_NCP_ListActivity.class);
			else
				 idd = new Intent(SO_ProductReturnActivity.this, SO_AccountActivity.class);
			startActivity(idd);
			finish();
			return true;
		}
		return super.onKeyDown(keyCode, event);

	}

	
	public void ClearPreference()
	{
		for(int i=0;i<ItemListFromDB.size();i++)
			savePreference(ItemListFromDB.get(i).get("product_id"), "");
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
			ClearPreference();
			Intent idd;
			if(from.equalsIgnoreCase("NCP"))
				 idd = new Intent(SO_ProductReturnActivity.this, SO_Product_Return_NCP_ListActivity.class);
			else
				 idd = new Intent(SO_ProductReturnActivity.this, SO_AccountActivity.class);

			startActivity(idd);
			finish();
		}

		else if(v.getId()==R.id.btn_home){ 
			Intent intent = new Intent(SO_ProductReturnActivity.this, MainActivity.class);
			startActivity(intent);
			finish();  
		}

	}


	@Override
	public void onItemClick(AdapterView<?> arg0, View arg1, int arg2, long arg3) {
		// TODO Auto-generated method stub

	}


}
