package com.arena.smc.sales;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;

import com.arena.smc.adaper.AdapterForNCPStatus;
import com.arena.smc.adaper.AdapterForVanStatus;
import com.arena.smc.adaper.MarketReturnProductAdaper;
import com.arena.smc.util.ParentActivity;

import android.app.Activity;
import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.view.Window;
import android.view.View.OnClickListener;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.SimpleCursorAdapter;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.AdapterView.OnItemSelectedListener;
import android.widget.LinearLayout.LayoutParams;

public class NcpStockStatusActivity extends ParentActivity implements OnClickListener {
	
	TextView  DateTv;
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
	String _ProductID;
	
	Spinner ProductCategorySp,ProductNameSp;
	MarketReturnProductAdaper dataAdapter = null;
	
	AdapterForNCPStatus adapter1=null;
	DatabaseHandler db;
	@SuppressWarnings("deprecation")
	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		requestWindowFeature(Window.FEATURE_NO_TITLE);
		setContentView(R.layout.ncp_store_status);
		TextView txtUser=(TextView)findViewById(R.id.txtUser);
		txtUser.setText(getPreference("UserName"));
		db=new DatabaseHandler(this);

		listViewMiniStore = (ListView)findViewById(R.id.listMiniStore);
		
		
		DateTv = (TextView)findViewById(R.id.DateTxt);
		
		

		HeaderTitleTv = (TextView)findViewById(R.id.txtTitleName);
		CodeNoTv = (TextView)findViewById(R.id.txtSOCode);
		HeaderTitleTv.setText("NCP Store Status");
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
		
		ProductNameParse();
		ProductDetails("0");
		ProductNameSp.setOnItemSelectedListener(new OnItemSelectedListener() {
			
			@Override
			public void onItemSelected(AdapterView<?> arg0, View arg1,
					int arg2, long arg3) {
				// TODO Auto-generated method stub
				
				_ProductID = ProductID.get(arg2);
				try {
					ProductDetails(_ProductID);
				} catch (Exception e) {
					// TODO: handle exception
				}
			}
			
			@Override
			public void onNothingSelected(AdapterView<?> arg0) {
				// TODO Auto-generated method stub
				
			}
		});
	}
	


	
	private void ProductNameParse()
	{
		ProductID.clear();
		ProductName.clear();
		ProductID.add("0");
		ProductName.add("All");
		Cursor c = db.rawQuery("SELECT * FROM products group by product_id");
			
			ArrayList<HashMap<String,String>> ListProductInfo=new ArrayList<HashMap<String,String>>();
			
			if (c != null) {
				if (c.moveToFirst()) {
					do {

						String product_id = c.getString(c.getColumnIndex("product_id"));
						String product_name = c.getString(c.getColumnIndex("product_name"));
	                    HashMap<String,String> mp=new HashMap<String,String>();
	                    mp.put("product_id", product_id);
	                    mp.put("product_name", product_name);
	                    ListProductInfo.add(mp);

					} while (c.moveToNext());
				}

				ListProductInfo=reOrder(ListProductInfo);
				for(int i=0;i<ListProductInfo.size();i++)
				{
					ProductID.add(ListProductInfo.get(i).get("product_id"));
					ProductName.add(ListProductInfo.get(i).get("product_name"));
				}

			ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(NcpStockStatusActivity.this,R.layout.spinner_text, ProductName);
			dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
			ProductNameSp.setAdapter(dataAdapter);
			
		}
		
	}
//	private void ProductDetails()
	private void ProductDetails(String productId)
	{
		
		Cursor c1;
		String StockQuery;
		if(productId.equals("0"))
			StockQuery = "SELECT SS.batch_no, SS.product_id, P.product_name, SS.unit, SUM(SS.quantity) as stock_quantity FROM ncp_stocks SS LEFT JOIN products P ON(SS.product_id = P.product_id) Group By SS.product_id";
		else
			StockQuery = "SELECT SS.batch_no, SS.product_id, P.product_name, SS.unit, SUM(SS.quantity) as stock_quantity FROM ncp_stocks SS LEFT JOIN products P ON(SS.product_id = P.product_id) where SS.product_id="+"'"+productId+"'"+ "  Group By SS.product_id";

		c1=db.rawQuery(StockQuery);
		Log.e("SO STORE STOCK QUERY",""+StockQuery );
		
		ArrayList<HashMap<String,String>> productList=new ArrayList<HashMap<String,String>>();
	    if(c1!=null)
	    {
	    	if(c1.moveToFirst())
	    	{
	    		do{
	    			
	    			if(!c1.getString(4).equalsIgnoreCase("0"))
	    			{
	    			HashMap<String,String> map=new HashMap<String,String>();
	    			map.put("batch_no", c1.getString(0));
	    			map.put("product_id", c1.getString(1));
    			    map.put("product_name", c1.getString(2));
	    			map.put("unit", c1.getString(3));
	    			map.put("product_quantity", c1.getString(4));
	    			
	    			Log.e("batch_no", c1.getString(0));
	    			Log.e("product_id", c1.getString(1));
	    			Log.e("product_name", c1.getString(2));
	    			Log.e("unit", c1.getString(3));
	    			Log.e("product_Quantity", c1.getString(4));
		
	    			productList.add(map);
	    			}
  		}while(c1.moveToNext());
	    	}
	    }
		
	    Log.e("----------UNIT-----------------",productList.toString());
	    adapter1=new AdapterForNCPStatus(getApplicationContext(), reOrder(productList));
		listViewMiniStore.setAdapter(adapter1);

	}

	
	
	@Override
	public boolean onKeyDown(int keyCode, KeyEvent event) {
		// TODO Auto-generated method stub
		if(keyCode==KeyEvent.KEYCODE_BACK)
		{
			Intent idd = new Intent(NcpStockStatusActivity.this, SO_Product_Return_NCP_ListActivity.class);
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

			Intent idd = new Intent(NcpStockStatusActivity.this, SO_Product_Return_NCP_ListActivity.class);
			startActivity(idd);
			finish();
		}

		else if(v.getId()==R.id.btn_home){ 
			Intent intent = new Intent(NcpStockStatusActivity.this, MainActivity.class);
			startActivity(intent);
			finish();  
		}

	}


}
