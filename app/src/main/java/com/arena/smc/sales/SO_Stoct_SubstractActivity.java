package com.arena.smc.sales;

import java.util.ArrayList;
import java.util.HashMap;

import com.arena.smc.adaper.AdaperForSoStackAdd;
import com.arena.smc.adaper.AdaperForSoStackSubtract;
import com.arena.smc.adaper.ProductNameAdaper;
import com.arena.smc.adaper.ProductNameForAddVehicleAdaper;
import com.arena.smc.adaper.ProductNameForClaimAdapter;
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

public class SO_Stoct_SubstractActivity extends ParentActivity implements OnClickListener{


	private Button btnBack, btnHome;
	TextView HeaderTitleTv, CodeNoTv;

	Button NextButton;

	Spinner ProductCategorySp, spChallanNo;
	LinearLayout ChallanNoLayout;
	AdaperForSoStackSubtract dataAdapter = null;


	ArrayList<String> ProductCategoryID=new ArrayList<String>();
	ArrayList<String> ProductCategoryName=new ArrayList<String>();
	String _ProductCategoryID;

	ArrayList<String> ProductID=new ArrayList<String>();
	ArrayList<String> ProductName=new ArrayList<String>();

	ArrayList<Product> ProductList = new ArrayList<Product>();

	ArrayList<HashMap<String, String>> ItemListFromDB = new ArrayList<HashMap<String, String>>();
	
	


	ArrayList<String> ClaimID=new ArrayList<String>();
	ArrayList<String> ClaimName=new ArrayList<String>();
	String _ClaimType;

	ArrayList<String> ChallanID=new ArrayList<String>();
	ArrayList<String> ChallanNO=new ArrayList<String>();
	public String _ChallanID="",_ChallanNO = "";
	ArrayList<HashMap<String,String>> arrProductAndDeficiencyEdit=new ArrayList<HashMap<String,String>>();
	ArrayList<HashMap<String,String>> arrProductAndDeficiency=new ArrayList<HashMap<String,String>>();
	
	ProductNameForClaimAdapter claimAdapter;
	DatabaseHandler db;
	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		requestWindowFeature(Window.FEATURE_NO_TITLE);
		setContentView(R.layout.sales_order);

		db=new DatabaseHandler(this);
		TextView txtUser=(TextView)findViewById(R.id.txtUser);
		txtUser.setText(getPreference("UserName"));



		HeaderTitleTv = (TextView)findViewById(R.id.txtTitleName);
		CodeNoTv = (TextView)findViewById(R.id.txtSOCode);
		HeaderTitleTv.setText("SO Store Subtract");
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

		spChallanNo = (Spinner)findViewById(R.id.spChallanNo);


		ChallanNoLayout = (LinearLayout)findViewById(R.id.ChallanNoLayout);


	
		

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


		
		

		spChallanNo.setOnItemSelectedListener(new OnItemSelectedListener() {

			@Override
			public void onItemSelected(AdapterView<?> arg0, View arg1,
					int arg2, long arg3) {
				// TODO Auto-generated method stub
				 arrProductAndDeficiency.clear();
				_ChallanID = ChallanID.get(arg2);
				_ChallanNO = ChallanNO.get(arg2);	
				
	
				Cursor c=db.rawQuery("SELECT product_id, sum(quantity)-sum(received_quantity) as deficiency FROM challan_details WHERE chalan_no='"+_ChallanNO+"' GROUP BY product_id");
				if(c!=null)
				{
					if(c.moveToFirst())
					{
						do{
							HashMap<String,String> map=new HashMap<String,String>();
							map.put("product_id", c.getString(c.getColumnIndex("product_id")));
							map.put("deficiency", c.getString(c.getColumnIndex("deficiency")));
							arrProductAndDeficiency.add(map);
							
							
							
						}while(c.moveToNext());
					}
				}
				
				ProductDisplayListView("0");
				savePreferenceChallan("ChallanNO12",_ChallanNO);
				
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

			ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(SO_Stoct_SubstractActivity.this,R.layout.spinner_text, ProductCategoryName);
			dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
			ProductCategorySp.setAdapter(dataAdapter);

		}

	}



	private void ProductDisplayListView(String CategoryID) {

		
	
		
		
		Log.e("CLAIM EDIT ARRAY DIFFECIENCY:", arrProductAndDeficiency.toString());
		
		
		Log.e("****************", "&&&&=====++++++++++++++++==&&&&"+_ProductCategoryID);
		ItemListFromDB.clear();
		Cursor c=null;
		if(CategoryID.equalsIgnoreCase("0"))
		{
			c = db.rawQuery("SELECT SS.*,P.product_name FROM so_stocks SS LEFT JOIN products P ON(SS.product_id = P.product_id) where SS.so_id="+"'"+getPreference("SO")+"' GROUP BY SS.product_id,SS.batch_no,SS.expire_date");
			Log.e("COUNT:",""+c.getCount());

		}
		else
		{ 
			c = db.rawQuery("SELECT SS.*,P.product_name FROM so_stocks SS LEFT JOIN products P ON(SS.product_id = P.product_id) where SS.product_category_id="+"'"+CategoryID+"'"+"and SS.so_id="+"'"+getPreference("SO")+"' GROUP BY  SS.product_id,SS.batch_no,SS.expire_date");
			Log.e("QUERY FROM JOIN:", "SELECT SS.*,P.product_name FROM so_stocks SS LEFT JOIN products P ON(SS.product_id = P.product_id) where SS.product_category_id="+"'"+CategoryID+"'"+"and SS.so_id="+"'"+getPreference("SO")+"'  GROUP BY SS.product_id,batch_no,expire_date");
			Log.e("COUNT:",""+c.getCount());
		}

		if (c != null) {
			if (c.moveToFirst()) {
				do {

					String product_id = c.getString(c.getColumnIndex("product_id"));
					String product_name = c.getString(c.getColumnIndex("product_name"));
					String batch_no = c.getString(c.getColumnIndex("batch_no"));
					String expire_date = c.getString(c.getColumnIndex("expire_date"));

				
					HashMap<String, String> product_list_map = new HashMap<String, String>();

					product_list_map.put("product_category_id",CategoryID);
					product_list_map.put("product_id",product_id);
					product_list_map.put("product_name",product_name);
					product_list_map.put("batch_no",batch_no);
					product_list_map.put("expire_date",expire_date);
					
					
				
				
				
		  /*else if(ActivityName.equals("ClaimEdit"))
				{
					
					

		

				}
				
			else
			{
			 product_list_map.put("selection","false");
			 product_list_map.put("deficiency", "");
			 product_list_map.put("claim_type", "0");
			}*/

		
					
					
					if(getIndex(product_id,ItemListFromDB)<0)
						ItemListFromDB.add(product_list_map);
					
                    Log.e("ItemListFromDB", ItemListFromDB.toString());
					
					
				} while (c.moveToNext());
			}
			
			Log.e("ItemListFromDB", ItemListFromDB.toString());
			   
			   
			dataAdapter = new AdaperForSoStackSubtract(this, reOrder(ItemListFromDB), getPreference("SO"));
			ListView listView = (ListView) findViewById(R.id.ProductListView);
			listView.setAdapter(dataAdapter);
		}
		
	}



	public Boolean CheckProductIDEdit(String product_id)
	{    
		String rtnFlag="";
		for(int i=0;i<arrProductAndDeficiencyEdit.size();i++)
		{
			if(arrProductAndDeficiencyEdit.get(i).get("product_id").equalsIgnoreCase(product_id))
			{
				rtnFlag="true";
				break;
			}
		}
		if(rtnFlag.equalsIgnoreCase(""))
		return false;
		else
		return true;
	}

	
	public Boolean CheckProductID(String product_id)
	{    
		String rtnFlag="";
		for(int i=0;i<arrProductAndDeficiency.size();i++)
		{
			if(arrProductAndDeficiency.get(i).get("product_id").equalsIgnoreCase(product_id))
			{
				rtnFlag="true";
				break;
			}
		}
		if(rtnFlag.equalsIgnoreCase(""))
		return false;
		else
		return true;
	}


	private void ChallanParse()
	{

		ChallanID.clear();
		ChallanNO.clear();

		Cursor c = db.rawQuery("SELECT * FROM challan WHERE isProccesed=1");
		Log.e("LocationTableRow:", "........"+c.getCount());
		if (c != null) {
			if (c.moveToFirst()) {
				do {

					String chalan_id = c.getString(c.getColumnIndex("chalan_id"));
					String chalan_no = c.getString(c.getColumnIndex("chalan_no"));

					ChallanID.add(chalan_id);
					ChallanNO.add(chalan_no);

				} while (c.moveToNext());
			}

			ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(SO_Stoct_SubstractActivity.this,R.layout.spinner_text, ChallanNO);
			dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
			spChallanNo.setAdapter(dataAdapter);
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


			for(int i=0;i<ItemListFromDB.size();i++)
			{
				Log.e("PRODUCT_ID", ItemListFromDB.get(i).get("product_id"));
				savePreference(ItemListFromDB.get(i).get("product_id"),"");
			}

			Intent idd = new Intent(SO_Stoct_SubstractActivity.this, SO_AccountActivity.class);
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

			for(int i=0;i<ItemListFromDB.size();i++)
			{
				Log.e("PRODUCT_ID", ItemListFromDB.get(i).get("product_id"));
				savePreference(ItemListFromDB.get(i).get("product_id"),"");
			}


			Intent idd = new Intent(SO_Stoct_SubstractActivity.this, SO_AccountActivity.class);
			startActivity(idd);
			finish();
		}

		else if(v.getId()==R.id.btn_home){ 
			for(int i=0;i<ItemListFromDB.size();i++)
			{
				Log.e("PRODUCT_ID", ItemListFromDB.get(i).get("product_id"));
				savePreference(ItemListFromDB.get(i).get("product_id"),"");
			}
			Intent intent = new Intent(SO_Stoct_SubstractActivity.this, MainActivity.class);
			startActivity(intent);
			finish();  
		}

	}


	public void savePreferenceChallan(String key, String value) 
	{
		SharedPreferences sharedPreferences = PreferenceManager.getDefaultSharedPreferences(SO_Stoct_SubstractActivity.this);
		Editor editor = sharedPreferences.edit();
		editor.putString(key, value);
		editor.commit();

	}

}
