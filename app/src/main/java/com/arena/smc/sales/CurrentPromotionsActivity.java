package com.arena.smc.sales;

import java.util.ArrayList;

import com.arena.smc.util.ParentActivity;

import android.os.Bundle;
import android.app.Activity;
import android.content.Intent;
import android.database.Cursor;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.KeyEvent;
import android.view.Menu;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.Window;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.SimpleCursorAdapter;
import android.widget.Spinner;
import android.widget.AdapterView.OnItemSelectedListener;
import android.widget.LinearLayout.LayoutParams;
import android.widget.ListView;
import android.widget.TextView;

public class CurrentPromotionsActivity extends ParentActivity  implements  OnClickListener{
	
	//Button GoBtn;
//	EditText FromDateEd, ToDateEd;
	TextView LastLiftDateTv,MemoNoTv;
	
	ListView listViewForCurrentPromotions;
	SimpleCursorAdapter adapter;
	
	private Button btnBack, btnHome;
	TextView HeaderTitleTv, CodeNoTv;
	
	Spinner ProductNAMESp;
	
	ArrayList<String> ProductID=new ArrayList<String>();
	ArrayList<String> ProductName=new ArrayList<String>();
	String _ProductID;
	
	DatabaseHandler db;

	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		requestWindowFeature(Window.FEATURE_NO_TITLE);
		setContentView(R.layout.current_promotion);
		
		TextView txtUser=(TextView)findViewById(R.id.txtUser);
		txtUser.setText(getPreference("UserName"));

		db=new DatabaseHandler(this);
		
		listViewForCurrentPromotions = (ListView)findViewById(R.id.listViewForCurrentPromotions);

		DisplayMetrics dm = new DisplayMetrics();
		getWindowManager().getDefaultDisplay().getMetrics(dm);
		int width=dm.widthPixels/20;
		int TopMargin=dm.widthPixels/17;
		
		
		LinearLayout layout = (LinearLayout)findViewById(R.id.layoutBg);
		LayoutParams params = new LayoutParams(LayoutParams.MATCH_PARENT,LayoutParams.MATCH_PARENT);            
		params.setMargins(width, 0, width, 0); 
		layout.setLayoutParams(params);
		
		
		
		
		LastLiftDateTv = (TextView)findViewById(R.id.LastLiftDateTv);
		MemoNoTv = (TextView)findViewById(R.id.MemoNoTv);
		
		HeaderTitleTv = (TextView)findViewById(R.id.txtTitleName);
		CodeNoTv = (TextView)findViewById(R.id.txtSOCode);
		HeaderTitleTv.setText("Current Promotions");
		CodeNoTv.setText(getPreference("SO"));
		
		initiateButtons(btnBack, R.id.btn_back);
		initiateButtons(btnHome, R.id.btn_home); 
		
		ProductNAMESp = (Spinner)findViewById(R.id.ProductNameSp);
		
		ProductNameParse();
		
		ProductNAMESp.setOnItemSelectedListener(new OnItemSelectedListener() {

			@Override
			public void onItemSelected(AdapterView<?> arg0, View arg1,
					int arg2, long arg3) {
				// TODO Auto-generated method stub

				_ProductID = ProductID.get(arg2);
				

//				ProductNameParse(_ProductID);
				
			
				if(!_ProductID.equals("0"))
				{

					Cursor c = db.rawQuery("SELECT * FROM current_promotions CP LEFT JOIN current_promotion_products CPP ON (CP.current_promotion_id = CPP.current_promotion_id) WHERE CPP.product_id = "+_ProductID+" group by CP.current_promotion_id");

					 adapter = new SimpleCursorAdapter(CurrentPromotionsActivity.this, R.layout.current_promotion_row, c , new String[]{"message"},
							 new int[]{R.id.title});
					 listViewForCurrentPromotions.setAdapter(adapter);
				}
				else
				{
					Cursor c = db.rawQuery("SELECT * FROM current_promotions CP LEFT JOIN current_promotion_products CPP ON (CP.current_promotion_id = CPP.current_promotion_id) group by CP.current_promotion_id");

					 adapter = new SimpleCursorAdapter(CurrentPromotionsActivity.this, R.layout.current_promotion_row, c , new String[]{"message"},
							 new int[]{R.id.title});
					 listViewForCurrentPromotions.setAdapter(adapter);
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
	
			Cursor c = db.rawQuery("SELECT products.* FROM products INNER JOIN current_promotion_products CPP ON(products.product_id = CPP.product_id)  where products.so_id="+"'"+getPreference("SO")+"' group by products.product_id");
			if (c != null) {
				if (c.moveToFirst()) {
					do {

						String product_id = c.getString(c.getColumnIndex("product_id"));
						String product_name = c.getString(c.getColumnIndex("product_name"));
										
						ProductID.add(product_id);
						ProductName.add(product_name);

					} while (c.moveToNext());
				}
				
				ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(CurrentPromotionsActivity.this,R.layout.spinner_text, ProductName);
				dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
				ProductNAMESp.setAdapter(dataAdapter);
				
			}
			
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

			Intent idd = new Intent(CurrentPromotionsActivity.this, SO_AccountActivity.class);
			startActivity(idd);
			finish();
		}

		else if(v.getId()==R.id.btn_home){ 
			Intent intent = new Intent(CurrentPromotionsActivity.this, MainActivity.class);
			startActivity(intent);
			finish();  
		}

	}

	
	@Override
	public boolean onCreateOptionsMenu(Menu menu) {
		// Inflate the menu; this adds items to the action bar if it is present.
		getMenuInflater().inflate(R.menu.main, menu);
		return true;
	}
	
	@Override
	public boolean onKeyDown(int keyCode, KeyEvent event) {
		// TODO Auto-generated method stub
		if(keyCode==KeyEvent.KEYCODE_BACK)
		{
			Intent idd = new Intent(CurrentPromotionsActivity.this, SO_AccountActivity.class);
			startActivity(idd);
			finish();
			return true;
		}
		return super.onKeyDown(keyCode, event);

	}

}
