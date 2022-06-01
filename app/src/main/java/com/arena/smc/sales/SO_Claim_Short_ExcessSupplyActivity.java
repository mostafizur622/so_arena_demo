package com.arena.smc.sales;

import java.util.ArrayList;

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
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.AdapterView.OnItemSelectedListener;
import android.widget.LinearLayout.LayoutParams;

public class SO_Claim_Short_ExcessSupplyActivity extends ParentActivity {

	TextView HeaderTitleTv, CodeNoTv;
	Spinner ChalanNoSp,ClaimTypeSp,ProductNameSp,BatchSp,UnitSp;

	ArrayList<String> ChalanNo =new ArrayList<String>();
	String _ChalanNo;


	ArrayList<String> ClaimTypeID=new ArrayList<String>();
	ArrayList<String> ClaimTypeName=new ArrayList<String>();
	String _ClaimTypeID;


	ArrayList<String> OutletCategoryID=new ArrayList<String>();
	ArrayList<String> OutletCategoryName=new ArrayList<String>();
	String _OutletCategoryID;


	ArrayList<String> ProductID=new ArrayList<String>();
	ArrayList<String> ProductName=new ArrayList<String>();
	String _ProductID;

	ArrayList<String> BatchID=new ArrayList<String>();
	ArrayList<String> BatchName=new ArrayList<String>();
	String _BatchID;

	ArrayList<String> UnitID=new ArrayList<String>();
	ArrayList<String> UnitName=new ArrayList<String>();
	String _UnitID;

	Button AddBtn;


	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		requestWindowFeature(Window.FEATURE_NO_TITLE);
		setContentView(R.layout.so_claim_short_excess_supply);
		TextView txtUser=(TextView)findViewById(R.id.txtUser);
		txtUser.setText(getPreference("UserName"));

		HeaderTitleTv = (TextView)findViewById(R.id.txtTitleName);
		CodeNoTv = (TextView)findViewById(R.id.txtSOCode);

		HeaderTitleTv.setText("Claim Short/ Excess Supply");
		CodeNoTv.setText("SO Code");

		DisplayMetrics dm = new DisplayMetrics();
		getWindowManager().getDefaultDisplay().getMetrics(dm);
		int width=dm.widthPixels/15;


		ScrollView layout = (ScrollView)findViewById(R.id.layoutBgScrollView);
		LayoutParams params = new LayoutParams(LayoutParams.MATCH_PARENT,LayoutParams.MATCH_PARENT);            
		params.setMargins(width, 0, width, 0); 
		layout.setLayoutParams(params);

		ChalanNoSp = (Spinner)findViewById(R.id.ChalanNoSp);
		ClaimTypeSp = (Spinner)findViewById(R.id.ClaimTypeSp);
		ProductNameSp = (Spinner)findViewById(R.id.ProductNameSp);
		BatchSp = (Spinner)findViewById(R.id.BatchSp);
		UnitSp = (Spinner)findViewById(R.id.UnitSp);
		AddBtn = (Button)findViewById(R.id.buttonAddforClaim);

		ChalanParse();

		ChalanNoSp.setOnItemSelectedListener(new OnItemSelectedListener() {

			@Override
			public void onItemSelected(AdapterView<?> arg0, View arg1,
					int arg2, long arg3) {
				// TODO Auto-generated method stub

				_ChalanNo = ChalanNo.get(arg2);
				
				ClaimTypeParse();
				ProductNameParse(_ChalanNo);
				Log.e("****************", "&&&&&&&&&&&&&&&&&&&&&&"+_ChalanNo);
				if(!_ChalanNo.equals("00"))
				{

				}

			}

			@Override
			public void onNothingSelected(AdapterView<?> arg0) {
				// TODO Auto-generated method stub

			}
		});

		ClaimTypeSp.setOnItemSelectedListener(new OnItemSelectedListener() {

			@Override
			public void onItemSelected(AdapterView<?> arg0, View arg1,
					int arg2, long arg3) {
				// TODO Auto-generated method stub

				_ClaimTypeID = ClaimTypeID.get(arg2);
//				String Market_name = MarketName.get(arg2);
			
				Log.e("****************", "&&&&&&&&&&&&&&&&&&&&&&_ClaimTypeID  "+_ClaimTypeID);


				if(!_ClaimTypeID.equals("00"))
				{

				}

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

				_ProductID = ProductID.get(arg2);
				

				BatchParse(_ProductID);

				Log.e("****************", "&&&&&&&&&&&&&&&&&&&&&& OutletCategoryName  "+_ProductID);


				if(!_ProductID.equals("00"))
				{

				}

			}

			@Override
			public void onNothingSelected(AdapterView<?> arg0) {
				// TODO Auto-generated method stub

			}
		});


		BatchSp.setOnItemSelectedListener(new OnItemSelectedListener() {

			@Override
			public void onItemSelected(AdapterView<?> arg0, View arg1,
					int arg2, long arg3) {
				// TODO Auto-generated method stub

				_BatchID = BatchID.get(arg2);
			
				UnitParse();

				Log.e("****************", "&&&&&&&&&&&&&&&&&&&&&& OutletCategoryName  "+_BatchID);


				if(!_BatchID.equals("00"))
				{
					
				}

			}

			@Override
			public void onNothingSelected(AdapterView<?> arg0) {
				// TODO Auto-generated method stub

			}
		});

		UnitSp.setOnItemSelectedListener(new OnItemSelectedListener() {
			
			@Override
			public void onItemSelected(AdapterView<?> arg0, View arg1,
					int arg2, long arg3) {
				// TODO Auto-generated method stub
				
				_UnitID = UnitID.get(arg2);
				
				Log.e("****************", "&&&&&&&&&&&&&&&&&&&&&& OutletCategoryName  "+_BatchID);
				
				
				if(!_BatchID.equals("00"))
				{
					
				}
			}
			
			@Override
			public void onNothingSelected(AdapterView<?> arg0) {
				// TODO Auto-generated method stub
				
			}
		});
		
		AddBtn.setOnClickListener(new OnClickListener() {

			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub

				/*Intent idn = new Intent(OutletAccountActivity.this, OutletAccountDetailsActivity.class);
				startActivity(idn);
				finish();*/

			}
		});

	}
	
	private void ChalanParse()
	{
		Cursor c = LoginActivity.myDB.rawQuery("SELECT * FROM chalan_no_table", null);
		if (c != null) {
			if (c.moveToFirst()) {
				do {

					String chalan_no = c.getString(c.getColumnIndex("chalan_no"));
					
									
					ChalanNo.add(chalan_no);
			

				} while (c.moveToNext());
			}
			
			ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(SO_Claim_Short_ExcessSupplyActivity.this,android.R.layout.simple_spinner_item, ChalanNo);
			dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
			ChalanNoSp.setAdapter(dataAdapter);
			
		}
		
	}
	
	private void ClaimTypeParse()
	{
		Cursor c = LoginActivity.myDB.rawQuery("SELECT * FROM claim_type_table where so_id="+"'"+getPreference("SO")+"'", null);
		if (c != null) {
			if (c.moveToFirst()) {
				do {
					
					String claim_type_id = c.getString(c.getColumnIndex("claim_type_id"));
					String claim_type_name = c.getString(c.getColumnIndex("claim_type_name"));
					
					ClaimTypeID.add(claim_type_id);
					ClaimTypeName.add(claim_type_name);
					
				} while (c.moveToNext());
			}
			
			ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(SO_Claim_Short_ExcessSupplyActivity.this,android.R.layout.simple_spinner_item, ClaimTypeName);
			dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
			ClaimTypeSp.setAdapter(dataAdapter);
		}
		
	}
	
	private void ProductNameParse(String Chalan_No)
	{
//		Cursor c = LoginActivity.myDB.rawQuery("SELECT * FROM product_chalan_table", null);
		Cursor c = LoginActivity.myDB.rawQuery("SELECT * FROM product_chalan_table where chalan_no="+"'"+Chalan_No+"'", null);
		if (c != null) {
			if (c.moveToFirst()) {
				do {
					
					String product_id = c.getString(c.getColumnIndex("product_id"));
					String product_name = c.getString(c.getColumnIndex("product_name"));
					
					ProductID.add(product_id);
					ProductName.add(product_name);
					
				} while (c.moveToNext());
			}
			
			ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(SO_Claim_Short_ExcessSupplyActivity.this,android.R.layout.simple_spinner_item, ProductName);
			dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
			ProductNameSp.setAdapter(dataAdapter);
		}
		
	}
	
	private void BatchParse(String Product_Id)
	{
		Cursor c = LoginActivity.myDB.rawQuery("SELECT * FROM batch_table where product_id="+"'"+Product_Id+"'", null);
		if (c != null) {
			if (c.moveToFirst()) {
				do {
					
					String batch_no = c.getString(c.getColumnIndex("batch_no"));
					
					
					BatchID.add(batch_no);
					
					
				} while (c.moveToNext());
			}
			
			ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(SO_Claim_Short_ExcessSupplyActivity.this,android.R.layout.simple_spinner_item, BatchID);
			dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
			BatchSp.setAdapter(dataAdapter);
		}
		
	}
	
	private void UnitParse()
	{
		Cursor c = LoginActivity.myDB.rawQuery("SELECT * FROM unit_table", null);
		if (c != null) {
			if (c.moveToFirst()) {
				do {
					
					String unit_id = c.getString(c.getColumnIndex("unit_id"));
					String unit_name = c.getString(c.getColumnIndex("unit_name"));
					
					UnitID.add(unit_id);
					UnitName.add(unit_name);
					
				} while (c.moveToNext());
			}
			
			ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(SO_Claim_Short_ExcessSupplyActivity.this,android.R.layout.simple_spinner_item, UnitName);
			dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
			UnitSp.setAdapter(dataAdapter);
		}
		
	}

	@Override
	public boolean onKeyDown(int keyCode, KeyEvent event) {
		// TODO Auto-generated method stub
		if(keyCode==KeyEvent.KEYCODE_BACK)
		{
			Intent idd = new Intent(SO_Claim_Short_ExcessSupplyActivity.this, SO_AccountActivity.class);
			startActivity(idd);
			finish();
			return true;
		}
		return super.onKeyDown(keyCode, event);

	}

}
