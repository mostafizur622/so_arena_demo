package com.arena.smc.sales;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.Window;
import android.widget.AdapterView;
import android.widget.AdapterView.OnItemSelectedListener;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.LinearLayout.LayoutParams;
import android.widget.ListView;
import android.widget.SimpleCursorAdapter;
import android.widget.Spinner;
import android.widget.TextView;

import com.arena.print.PrintStockActivity;
import com.arena.smc.adaper.AdapterForSOStatus;
import com.arena.smc.adaper.MarketReturnProductAdaper;
import com.arena.smc.util.ParentActivity;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;

public class SO_Mini_Store_StatusActivity extends ParentActivity implements OnClickListener {
	
	TextView  DateTv;
	Button PrintBtn;
	private Button btnBack, btnHome;
	TextView HeaderTitleTv, CodeNoTv;
	
	ListView listViewMiniStore;
	SimpleCursorAdapter adapter;
	String  date="";
	
	ArrayList<String> ProductTypeID=new ArrayList<String>();
	ArrayList<String> ProductTypeName=new ArrayList<String>();
	String _ProductTypeID;
	
	ArrayList<String> ProductID=new ArrayList<String>();
	ArrayList<String> ProductName=new ArrayList<String>();
	String _ProductCategoryId;
	
	Spinner ProductCategorySp,ProductNameSp;
	MarketReturnProductAdaper dataAdapter = null;
	
	AdapterForSOStatus adapter1=null;
	DatabaseHandler db;
	@SuppressWarnings("deprecation")
	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		requestWindowFeature(Window.FEATURE_NO_TITLE);
		setContentView(R.layout.so_mini_store_status);
		TextView txtUser=(TextView)findViewById(R.id.txtUser);
		txtUser.setText(getPreference("UserName"));
		db=new DatabaseHandler(this);

		listViewMiniStore = (ListView)findViewById(R.id.listMiniStore);
		
		
		DateTv = (TextView)findViewById(R.id.DateTxt);
		PrintBtn=(Button)findViewById(R.id.PrintBtn);


		HeaderTitleTv = (TextView)findViewById(R.id.txtTitleName);
		CodeNoTv = (TextView)findViewById(R.id.txtSOCode);
		HeaderTitleTv.setText("SO Store Status");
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
		
		
		
		ProductCategorySp = (Spinner)findViewById(R.id.spProductCategory);
		ProductNameSp = (Spinner)findViewById(R.id.spProductName);
		
		
		DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
		Date date = new Date();
		DateTv.setText(DateFormatedConverter(dateFormat.format(date)));
		
		
//		ProductDetails();
		
		ProductTypeParse();
//		ProductDetails();
		
		
		
		ProductCategorySp.setOnItemSelectedListener(new OnItemSelectedListener() {

			@Override
			public void onItemSelected(AdapterView<?> arg0, View arg1,
					int arg2, long arg3) {
				// TODO Auto-generated method stub

				_ProductTypeID = ProductTypeID.get(arg2);
//				String _ProductCategoryName = ProductCategoryName.get(arg2);
				
				ProductNameParse();
				Log.e("****************", "&&&&&&&&&&&&&&&&&&&&&&  _ProductTypeID   "+_ProductTypeID);
				/*if(_ProductTypeID.equals("1"))
				{

				}*/
			}

			@Override
			public void onNothingSelected(AdapterView<?> arg0) {
				// TODO Auto-generated method stub

			}
		});
		
		ProductNameSp.setOnItemSelectedListener(new OnItemSelectedListener() {
			
			@Override
			public void onItemSelected(AdapterView<?> arg0, View arg1,
					int arg2, long arg3) {
				// TODO Auto-generated method stub
				
				_ProductCategoryId = ProductID.get(arg2);
				
				Log.e("****************", "&&&&&&&&&&&&&&&&&&&&&& _ProductID  "+_ProductCategoryId);
				
				try {
					ProductDetails(_ProductCategoryId, _ProductTypeID);
				} catch (Exception e) {
					// TODO: handle exception
				}
			}
			
			@Override
			public void onNothingSelected(AdapterView<?> arg0) {
				// TODO Auto-generated method stub
				
			}
		});

		PrintBtn.setOnClickListener(new OnClickListener() {
			@Override
			public void onClick(View view) {
				Intent idn = new Intent(SO_Mini_Store_StatusActivity.this, PrintStockActivity.class);
				idn.putExtra("ProductCategoryId",_ProductCategoryId);
				idn.putExtra("ProductType_ID",_ProductTypeID);
				idn.putExtra("From", "StoreStatus");
				startActivity(idn);
			}
		});
	}
	
	private void ProductTypeParse()
	{
		
		ProductTypeID.clear();
		ProductTypeName.clear();
		
		Cursor c = db.rawQuery("SELECT * FROM product_types where so_id="+getPreference("SO")+" group by product_type_id");
		Log.e("COUNT:", c.getCount()+"");
		
		if (c != null) {
			if (c.moveToFirst()) {
				do {

					String product_type_id = c.getString(c.getColumnIndex("product_type_id"));
					String product_type_name = c.getString(c.getColumnIndex("product_type_name"));
									
					ProductTypeID.add(product_type_id);
					ProductTypeName.add(product_type_name);

				} while (c.moveToNext());
			}
			
			ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(SO_Mini_Store_StatusActivity.this,R.layout.spinner_text, ProductTypeName);
			dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
			ProductCategorySp.setAdapter(dataAdapter);
			
		}
	}
	
	private void ProductNameParse()
	{
		ProductID.clear();
		ProductName.clear();
		ProductID.add("0");
		ProductName.add("All");
		Cursor c = db.rawQuery("SELECT * FROM product_categories group by category_id");
			
			ArrayList<HashMap<String,String>> ListProductInfo=new ArrayList<HashMap<String,String>>();
			
			if (c != null) {
				if (c.moveToFirst()) {
					do {

						String category_id = c.getString(c.getColumnIndex("category_id"));
						String category_name = c.getString(c.getColumnIndex("category_name"));
						
						ProductID.add(category_id);
						ProductName.add(category_name);
						
						
	                   /* HashMap<String,String> mp=new HashMap<String,String>();
	                    mp.put("product_id", category_id);
	                    mp.put("product_name", category_name);
	                    ListProductInfo.add(mp);*/

					} while (c.moveToNext());
				}

				/*ListProductInfo=reOrder(ListProductInfo);
				for(int i=0;i<ListProductInfo.size();i++)
				{
					ProductID.add(ListProductInfo.get(i).get("product_id"));
					ProductName.add(ListProductInfo.get(i).get("product_name"));
				}
*/
			ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(SO_Mini_Store_StatusActivity.this,R.layout.spinner_text, ProductName);
			dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
			ProductNameSp.setAdapter(dataAdapter);
			}
		
	}
//	private void ProductDetails()
	private void ProductDetails(String ProductCategoryId, String ProductType_ID)
	{
		
		Cursor c1;
		String StockQuery;
		if(ProductCategoryId.equals("0"))
			StockQuery = "SELECT SS.product_id,P.product_name,U.unit_name,SUM(SS.quantity) as stock_quantity, SS.unit FROM so_stocks SS LEFT JOIN products P ON(SS.product_id = P.product_id) LEFT JOIN unit U ON(SS.unit=U.unit_id) where SS.product_type_id = "+"'"+ProductType_ID+"' AND SS.quantity!=0 Group By SS.product_id order by p.product_order ASC";
		else
			StockQuery = "SELECT SS.product_id,P.product_name,U.unit_name,SUM(SS.quantity) as stock_quantity, SS.unit FROM so_stocks SS LEFT JOIN products P ON(SS.product_id = P.product_id) LEFT JOIN unit U ON(SS.unit=U.unit_id) where P.product_category_id="+"'"+ProductCategoryId+"' AND SS.quantity!=0  AND SS.product_type_id = "+"'"+ProductType_ID+"'"+" Group By SS.product_id order by p.product_order ASC";

		c1=db.rawQuery(StockQuery);
		Log.e("SO STORE STOCK QUERY",""+StockQuery );
		
		ArrayList<HashMap<String,String>> productList=new ArrayList<HashMap<String,String>>();
	    if(c1!=null)
	    {
	    	if(c1.moveToFirst())
	    	{
	    		do{


	    			
	    			HashMap<String,String> map=new HashMap<String,String>();
	    			map.put("product_id", c1.getString(0));
    			    map.put("product_name", c1.getString(1));
	    			map.put("unit", c1.getString(2));
	    			map.put("product_quantity", roundTwoDecimals(c1.getDouble(3)));
	    			
	    			Log.e("product_id", c1.getString(0));
	    			Log.e("product_name", c1.getString(1));
	    			Log.e("product_unit", c1.getString(2));
	    			Log.e("product_Quantity", roundTwoDecimals(c1.getDouble(3)));
	    			Log.e("UnitID", c1.getString(4));

	    			productList.add(map);
  		}while(c1.moveToNext());
	    	}
	    }
		
	    adapter1=new AdapterForSOStatus(getApplicationContext(), reOrder(productList));
		listViewMiniStore.setAdapter(adapter1);


	}


	@Override
	public boolean onKeyDown(int keyCode, KeyEvent event) {
		// TODO Auto-generated method stub
		if(keyCode==KeyEvent.KEYCODE_BACK)
		{
			Intent idd = new Intent(SO_Mini_Store_StatusActivity.this, SO_AccountActivity.class);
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

			Intent idd = new Intent(SO_Mini_Store_StatusActivity.this, SO_AccountActivity.class);
			startActivity(idd);
			finish();
		}
		else if(v.getId()==R.id.btn_home){ 
			Intent intent = new Intent(SO_Mini_Store_StatusActivity.this, MainActivity.class);
			startActivity(intent);
			finish();  
		}

	}
}
