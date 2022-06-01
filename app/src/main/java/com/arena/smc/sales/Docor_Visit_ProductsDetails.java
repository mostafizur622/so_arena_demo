package com.arena.smc.sales;

import java.util.ArrayList;
import java.util.HashMap;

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

import com.arena.smc.adaper.AdapterForDoctorRegi;
import com.arena.smc.adaper.AdapterForDoctorVisit;
import com.arena.smc.adaper.Doctor_Item_Add_ShowAdaper;
import com.arena.smc.adaper.Doctor_Item_Add_ShowAdaper2;
import com.arena.smc.util.ParentActivity;

public class Docor_Visit_ProductsDetails  extends ParentActivity implements  OnClickListener{
	
	ArrayList<HashMap<String, String>> Data=new ArrayList<HashMap<String, String>>();
	
	private Button btnBack, btnHome;

	TextView HeaderTitleTv, CodeNoTv;
	
	ListView listView;
//	 AdapterForDoctorVisit adapter;
	 
	 ArrayList<HashMap<String, String>> ItemListFromDB = new ArrayList<HashMap<String, String>>();
		ArrayList<HashMap<String, String>> ItemListFromDB2 = new ArrayList<HashMap<String, String>>();
		Doctor_Item_Add_ShowAdaper dataAdaper;
		Doctor_Item_Add_ShowAdaper2 dataAdaper2;
		
		String visit_id="";
	 
	 DatabaseHandler db;
	@Override 
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		requestWindowFeature(Window.FEATURE_NO_TITLE);
		setContentView(R.layout.doctor_visit_products_details);
		
		TextView PlaceOfVisitTxt = (TextView)findViewById(R.id.PlaceOfVisitTxt);
		TextView NightHaltingTxt = (TextView)findViewById(R.id.NightHaltingTxt);
		TextView DateTxt = (TextView)findViewById(R.id.DateTxt);
		TextView DoctorNameTxt = (TextView)findViewById(R.id.DoctorNameTxt);
		TextView Outlet_ClinicTxt = (TextView)findViewById(R.id.Outlet_ClinicTxt);

		TextView ThanaTxt = (TextView)findViewById(R.id.ThanaTxt);
		TextView MarketTxt = (TextView)findViewById(R.id.MarketTxt);

		Bundle b =getIntent().getExtras();
		visit_id = b.getString("visit_id");
		PlaceOfVisitTxt.setText(b.getString("Visit_place"));
		NightHaltingTxt.setText("Night Halting: "+b.getString("night_halting"));
		DateTxt.setText("Date: "+b.getString("Visit_Date"));
		DoctorNameTxt.setText("Doctor: "+b.getString("doctor_name"));

		ThanaTxt.setText("Thana: "+b.getString("thana_name"));
		MarketTxt.setText("Market: "+b.getString("market_name"));

		
		
		if(b.getString("clinic_name").equals("Select Chamber/Clinic"))
		{
			Outlet_ClinicTxt.setText("Outlet: "+b.getString("outlet_name"));
			
		}
		else
		{
			Outlet_ClinicTxt.setText("Clinic: "+b.getString("clinic_name"));
		}
		
		
		db=new DatabaseHandler(this);
		TextView txtUser=(TextView)findViewById(R.id.txtUser);
		txtUser.setText(getPreference("UserName"));

		DisplayMetrics dm = new DisplayMetrics();
		getWindowManager().getDefaultDisplay().getMetrics(dm);
		int width=dm.widthPixels/15;
		
		
		LinearLayout layout = (LinearLayout)findViewById(R.id.layoutbody);
		LayoutParams params = new LayoutParams(LayoutParams.MATCH_PARENT,LayoutParams.MATCH_PARENT);            
		params.setMargins(width, 0, width, 0); 
		layout.setLayoutParams(params);
		
		HeaderTitleTv = (TextView)findViewById(R.id.txtTitleName);
		CodeNoTv = (TextView)findViewById(R.id.txtSOCode);
		HeaderTitleTv.setText("Doctor Product Details");
		CodeNoTv.setText(getPreference("SO"));

		initiateButtons(btnBack, R.id.btn_back);
		initiateButtons(btnHome, R.id.btn_home); 
		
		
		 /* map.put("night_halting", night_halting);
        map.put("clinic_name", clinic_name);
        map.put("doctor_name", doctor_name);
        map.put("market_name", market_name);
        map.put("outlet_name",outlet_name);*/
		
		
		/*String CREATE_DOCTOR_DETAILS = "CREATE TABLE IF NOT EXISTS " + TABLE_DOCTOR_DETAILS + "("
		+ "_id" + " INTEGER PRIMARY KEY," + 
		"so_id" + " INTEGER,"	+ 
		"visit_id" + " INTEGER,"	+ //-id
		"product_id" + " INTEGER,"	+ 
		"product_type" + " VARCHAR,"	+ 
		"product_qty" + " DOUBLE,"	+ 
		"updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" +
		")";
		db.execSQL(CREATE_DOCTOR_DETAILS);*/
       
		
	  Cursor c = db.rawQuery("SELECT *from doctor_details where visit_id='"+visit_id+"'");
		if (c != null) {
			if (c.moveToFirst()) {
				do {
					
					
//					HashMap<String, String> map= new HashMap<String, String>();
					
					String product_id = c.getString(c.getColumnIndex("product_id"));
					String product_type_id = c.getString(c.getColumnIndex("product_type"));
					String product_quantity = c.getString(c.getColumnIndex("product_qty"));
					
					Log.e("---------------", "product_id  "+ product_id);
					Log.e("---------------", "product_type_id  "+ product_type_id);
					Log.e("---------------", "product_quantity  "+ product_quantity);
									
					if(product_type_id.equals("2"))
					{
						HashMap<String, String> product_list_map = new HashMap<String, String>();


						product_list_map.put("product_id",product_id);
						product_list_map.put("product_type_id",product_type_id);
						product_list_map.put("quantity",product_quantity);

						ItemListFromDB.add(product_list_map);
					}
					else
					{
						HashMap<String, String> product_list_map = new HashMap<String, String>();


						product_list_map.put("product_id",product_id);
						product_list_map.put("product_type_id",product_type_id);
						product_list_map.put("quantity",product_quantity);
						ItemListFromDB2.add(product_list_map);
					}
					
				} while (c.moveToNext());
			}
			
			int x ;
			if(ItemListFromDB.size()>ItemListFromDB2.size())
			{
				 x =ItemListFromDB.size()-ItemListFromDB2.size();
				 for(int i=0;i<x;i++)
				 {
					 HashMap<String, String> product_list_map = new HashMap<String, String>();



						product_list_map.put("product_id","");
						product_list_map.put("product_type_id","");
						product_list_map.put("quantity","");
						
						ItemListFromDB2.add(product_list_map);

				 }
			}
			
			if(ItemListFromDB2.size()>ItemListFromDB.size())
			{
				x =ItemListFromDB2.size()-ItemListFromDB.size();
				for(int i=0;i<x;i++)
				{
					HashMap<String, String> product_list_map = new HashMap<String, String>();
					product_list_map.put("product_id","");
					product_list_map.put("product_type_id","");
					product_list_map.put("quantity","");
					ItemListFromDB.add(product_list_map);
					
				}
			}

			//create an ArrayAdaptar from the String Array
			dataAdaper = new Doctor_Item_Add_ShowAdaper(this, ItemListFromDB, ItemListFromDB2, getPreference("SO"));
//			dataAdaper2 = new Doctor_Item_Add_ShowAdaper2(this, ItemListFromDB2, getPreference("SO"));
			ListView listView = (ListView) findViewById(R.id.list_2);
//			ListView listView2 = (ListView) findViewById(R.id.list_3);
			// Assign adapter to ListView
			listView.setAdapter(dataAdaper);
//			listView2.setAdapter(dataAdaper);


		}
	
		}
	@Override
	public boolean onKeyDown(int keyCode, KeyEvent event) {
		// TODO Auto-generated method stub
		if(keyCode==KeyEvent.KEYCODE_BACK)
		{
			Intent idd = new Intent(Docor_Visit_ProductsDetails.this, Docor_Visit_History.class);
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
			Intent idd = new Intent(Docor_Visit_ProductsDetails.this, Docor_Visit_History.class);
			startActivity(idd);
			finish();
		}

		else if(v.getId()==R.id.btn_home){ 
			Intent intent = new Intent(Docor_Visit_ProductsDetails.this, MainActivity.class);
			startActivity(intent);
			finish();  
		}

	}
}
