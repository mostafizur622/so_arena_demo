package com.arena.smc.sales;

import java.util.ArrayList;
import java.util.HashMap;

import com.arena.smc.adaper.DoctorAddProductItemAdaper;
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

public class DoctorAddProductItemActivity extends ParentActivity implements OnClickListener{

	
	private Button btnBack, btnHome;
	TextView HeaderTitleTv, CodeNoTv;
	
	Button NextButton;

	Spinner ProductCategorySp;
	DoctorAddProductItemAdaper dataAdapter = null;


	ArrayList<String> ProductCategoryID=new ArrayList<String>();
	ArrayList<String> ProductCategoryName=new ArrayList<String>();
	String _ProductCategoryID;
	
	ArrayList<String> ProductID=new ArrayList<String>();
	ArrayList<String> ProductName=new ArrayList<String>();
	
	ArrayList<Product> ProductList = new ArrayList<Product>();
	
	ArrayList<HashMap<String, String>> ItemListFromDB = new ArrayList<HashMap<String, String>>();
	String PlaceVisit,NightHolting;

	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		requestWindowFeature(Window.FEATURE_NO_TITLE);
		setContentView(R.layout.sales_order);
		TextView txtUser=(TextView)findViewById(R.id.txtUser);
		txtUser.setText(getPreference("UserName"));

		/*idn.putExtra("PlaceVisit", etPlaceVisit.getText().toString());
		idn.putExtra("NightHolting", etNightHolting.getText().toString());*/
		Bundle b = getIntent().getExtras();
		if(b!=null)
		{
			PlaceVisit = b.getString("PlaceVisit");
			NightHolting = b.getString("NightHolting");
		}


		HeaderTitleTv = (TextView)findViewById(R.id.txtTitleName);
		CodeNoTv = (TextView)findViewById(R.id.txtSOCode);
		HeaderTitleTv.setText("Add Doctor's Product Items");
		CodeNoTv.setText(getPreference("SO"));
		
		initiateButtons(btnBack, R.id.btn_back);
		initiateButtons(btnHome, R.id.btn_home); 

		DisplayMetrics dm = new DisplayMetrics();
		getWindowManager().getDefaultDisplay().getMetrics(dm);
		int width=dm.widthPixels/20;


		LinearLayout layout = (LinearLayout)findViewById(R.id.layoutBg);
		LayoutParams params = new LayoutParams(LayoutParams.MATCH_PARENT,LayoutParams.MATCH_PARENT);            
		params.setMargins(width, 0, width, 0); 
		layout.setLayoutParams(params);


		NextButton = (Button)findViewById(R.id.NextButton);
		ProductCategorySp = (Spinner)findViewById(R.id.spProductCategory);
		
		NextButton.setText("Back");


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
				
				Intent idn = new Intent(DoctorAddProductItemActivity.this, Doctor_Visit_Add.class);
				idn.putExtra("PlaceVisit", PlaceVisit);
				idn.putExtra("NightHolting",NightHolting);
				startActivity(idn);
				finish();
				
			
			}
		});
	}
	
	
	
	private void ProductCategoryParse()
	{
		ProductCategoryID.clear();
		ProductCategoryName.clear();
		ProductCategoryID.add("0");
		ProductCategoryName.add("All");
		
//		Cursor c = LoginActivity.myDB.rawQuery("SELECT * FROM product_categories_table where so_id="+"'"+getPreference("SO")+"'", null);
		Cursor c = LoginActivity.myDB.rawQuery("SELECT * FROM product_categories_table where so_id="+"'"+getPreference("SO")+"'", null);
		if (c != null) {
			if (c.moveToFirst()) {
				do {

					String product_category_id = c.getString(c.getColumnIndex("product_category_id"));
					String product_category_name = c.getString(c.getColumnIndex("product_category_name"));
									
					ProductCategoryID.add(product_category_id);
					ProductCategoryName.add(product_category_name);

				} while (c.moveToNext());
			}
			
			ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(DoctorAddProductItemActivity.this,R.layout.spinner_text, ProductCategoryName);
			dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
			ProductCategorySp.setAdapter(dataAdapter);
			
		}
		
	}

	
	
	private void ProductDisplayListView(String CategoryID) {
		 
		Log.e("****************", "&&&&=====++++++++++++++++==&&&&"+_ProductCategoryID);
		ItemListFromDB.clear();
		
		Cursor c = LoginActivity.myDB.rawQuery("SELECT * FROM product_data_table where product_category_id="+"'"+CategoryID+"'"+"and so_id="+"'"+getPreference("SO")+"'", null);
		if (c != null) {
			if (c.moveToFirst()) {
				do {
					
					 
					String product_id = c.getString(c.getColumnIndex("product_id"));
					String product_name = c.getString(c.getColumnIndex("product_name"));
					String boolean12 = c.getString(c.getColumnIndex("boolean12"));
					String showing_boolean12 = c.getString(c.getColumnIndex("showing_boolean12"));
					String product_type_id = c.getString(c.getColumnIndex("product_type_id"));
					
					
					Log.e("****************", "&&&&==============&&&&"+_ProductCategoryID+"     "+product_id+"------------"+product_name+"--bool"+boolean12);
					
//					 Product product = new Product(product_id, product_name, bool);
					 
					 HashMap<String, String> product_list_map = new HashMap<String, String>();
					 
					 product_list_map.put("product_category_id",CategoryID);
					 product_list_map.put("product_id",product_id);
					 product_list_map.put("product_name",product_name);
					 product_list_map.put("boolean12",boolean12);
					 product_list_map.put("showing_boolean12",showing_boolean12);
					 product_list_map.put("product_type_id",product_type_id);
					 
					 ItemListFromDB.add(product_list_map);
					/*ProductID.add(product_id);
					ProductName.add(product_name);*/
					
				} while (c.moveToNext());
			}
			
			
		
		  //create an ArrayAdaptar from the String Array
		  dataAdapter = new DoctorAddProductItemAdaper(this, ItemListFromDB, getPreference("SO"));
		  ListView listView = (ListView) findViewById(R.id.ProductListView);
		  // Assign adapter to ListView
		  listView.setAdapter(dataAdapter);
		 
		 
		
	    	}
		 }
	
	
	private void ProductDisplayListView() {
		
		Log.e("****************", "&&&&=====++++++++++++++++==&&&&"+_ProductCategoryID);
		ItemListFromDB.clear();
		
		Cursor c = LoginActivity.myDB.rawQuery("SELECT * FROM product_data_table where so_id="+"'"+getPreference("SO")+"'", null);
		if (c != null) {
			if (c.moveToFirst()) {
				do {
					
					
					String product_id = c.getString(c.getColumnIndex("product_id"));
					String product_name = c.getString(c.getColumnIndex("product_name"));
					String boolean12 = c.getString(c.getColumnIndex("boolean12"));
					String showing_boolean12 = c.getString(c.getColumnIndex("showing_boolean12"));
					String product_type_id = c.getString(c.getColumnIndex("product_type_id"));
					
					Log.e("****************", "&&&&==============&&&&"+_ProductCategoryID+"     "+product_id+"------------"+product_name+"--bool"+boolean12);
					
//					 Product product = new Product(product_id, product_name, bool);
					
					HashMap<String, String> product_list_map = new HashMap<String, String>();
					
//					product_list_map.put("product_category_id",CategoryID);
					product_list_map.put("product_id",product_id);
					product_list_map.put("product_name",product_name);
					product_list_map.put("boolean12",boolean12);
					product_list_map.put("showing_boolean12",showing_boolean12);
					 product_list_map.put("product_type_id",product_type_id);
				
					
					ItemListFromDB.add(product_list_map);
					/*ProductID.add(product_id);
					ProductName.add(product_name);*/
					
				} while (c.moveToNext());
			}
			
			
			
			//create an ArrayAdaptar from the String Array
			dataAdapter = new DoctorAddProductItemAdaper(this, ItemListFromDB, getPreference("SO"));
			ListView listView = (ListView) findViewById(R.id.ProductListView);
			// Assign adapter to ListView
			listView.setAdapter(dataAdapter);
			
			
			
		}
	}
	
	
	
		 
		/* private class MyCustomAdapter extends ArrayAdapter<Product> {
		 
		  private ArrayList<Product> ProductList;
		 
		  public MyCustomAdapter(Context context, ArrayList<Product> ProductList) {
		   super(context, ProductList);
		   this.ProductList = new ArrayList<Product>();
//		   this.ProductList.addAll(ProductList);
		  }
		 
		  private class ViewHolder {
		   TextView ProductName;
		   CheckBox ckBox;
		  }
		 
		  @Override
		  public View getView(int position, View convertView, ViewGroup parent) {
		 
		   ViewHolder holder = null;
		   Log.v("ConvertView", String.valueOf(position));
		 
		   if (convertView == null) {
		   LayoutInflater vi = (LayoutInflater)getSystemService(
		     Context.LAYOUT_INFLATER_SERVICE);
		   convertView = vi.inflate(R.layout.product_row, null);
		 
		   holder = new ViewHolder();
		   holder.ProductName = (TextView) convertView.findViewById(R.id.code);
		   holder.ckBox = (CheckBox) convertView.findViewById(R.id.checkBox1);
		   
		   
		   convertView.setTag(holder);
		   
		   
		   Cursor c = LoginActivity.myDB.rawQuery("SELECT * FROM product_manage_table where boolean12 = "+"'"+"true"+"'", null);
			if (c != null) {
				if (c.moveToFirst()) {
					do {
						
						String boolean12 = c.getString(c.getColumnIndex("boolean12"));

						Log.e("~~~~~~~~~~~~~~~~~~~~~`", "~~~~~~~hhhhhhhhhhhhh~~`"+boolean12);
						String product_id = c.getString(c.getColumnIndex("product_id"));
						String product_name = c.getString(c.getColumnIndex("product_name"));
//						String boolean12 = c.getString(c.getColumnIndex("boolean12"));
//						String product_category_id = c.getString(c.getColumnIndex("product_category_id"));
						
						holder.name.isChecked();
										
//						Log.e("~~~~~~~~~~~~~~~~~~~~~`", "~~~~~~~~~~~~~~~~~~~~`"+product_id+"---"+product_name+"===="+boolean12+"-------"+product_category_id);
					} while (c.moveToNext());
				}

			}
			
		 
		    holder.name.setOnClickListener( new View.OnClickListener() {  
		     public void onClick(View v) {  
		      CheckBox cb = (CheckBox) v ;  
		      TextView tv = (TextView) v ;  
		      Product product = (Product) cb.getTag();  
//		      Product product1 = (Product) tv.getTag();  
		      Toast.makeText(getApplicationContext(),
		       "Clicked on Checkbox: " + cb.getText() +
		       " is " + cb.isChecked(), 
		       Toast.LENGTH_LONG).show();
		      
		      Log.e("+++++++++++++++++++++++", "---------------------------"+tv.getText());
		      Log.e("+++++++++++++++++++++++", "---------------------------"+cb.getText());
		      Log.e("+++++++++++++++++++++++", "---------------------------"+cb.isChecked());
		      Log.e("+++++++++++++++++++++++", "---------------------------"+_ProductCategoryID);
		      
		      
		      
//		      DashboardActivity.myDB.execSQL("DELETE FROM market_photo_upload where _id="+"'"+MyId15+"'");

//		      product.setSelected(cb.isChecked());
		      
					      
		      ArrayList<ArrayList<String>> InsertTABLE=new ArrayList<ArrayList<String>>();
		      ArrayList<String> product_manage_table=new ArrayList<String>();
		      product_manage_table.add("product_manage_table");
		      product_manage_table.add(""+tv.getText());
		      product_manage_table.add(""+cb.getText());
		      product_manage_table.add(""+cb.isChecked());
		      product_manage_table.add(_ProductCategoryID);
			  InsertTABLE.add(product_manage_table);
				
			  for(int i=0;i<InsertTABLE.size();i++)	
					InsertTable(InsertTABLE.get(i));
			  
			 
				
		     }  
		    });  
		   } 
		   else {
		    holder = (ViewHolder) convertView.getTag();
		   }
		 
		   Product product = ProductList.get(position);
		   holder.code.setText(" (" +  product.getProductID() + ")");
		   holder.name.setText(product.getProductName());
		   holder.name.setChecked(product.isSelected());
		   holder.name.setTag(product);
		 
		   return convertView;
		 
		  }
		 
		 }
*/
	
	@Override
	public boolean onKeyDown(int keyCode, KeyEvent event) {
		// TODO Auto-generated method stub
		if(keyCode==KeyEvent.KEYCODE_BACK)
		{
			Intent idd = new Intent(DoctorAddProductItemActivity.this, Doctor_Visit_Add.class);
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

		Intent idd = new Intent(DoctorAddProductItemActivity.this, Doctor_Visit_Add.class);
			startActivity(idd);
			finish();
		}

		else if(v.getId()==R.id.btn_home){ 
			Intent intent = new Intent(DoctorAddProductItemActivity.this, MainActivity.class);
			startActivity(intent);
			finish();  
		}

	}
}
