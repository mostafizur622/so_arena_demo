package com.arena.smc.sales;

import java.util.ArrayList;
import java.util.List;

import com.arena.smc.adaper.ProductNameForAddVehicleAdaper;
import com.arena.smc.util.ParentActivity;
import com.arena.smc.util.TempData;





import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.view.Window;
import android.view.View.OnClickListener;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.LinearLayout;
import android.widget.LinearLayout.LayoutParams;
import android.widget.ListView;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.AdapterView.OnItemClickListener;
import android.widget.Toast;

public class OutletViewActivity extends ParentActivity implements  OnClickListener{

	

	private List<RowItem> rowItems;

	private Button btnBack, btnHome;
	TextView HeaderTitleTv, CodeNoTv;

	String Distributor_Id="",RSO_Id="",RSO_Code="";
	public static final String MyPREFERENCES = "MyPrefs" ;
	SharedPreferences sharedpreferences;
	
	
	DatabaseHandler db;
	String isDeactivated ="";
	

	@Override 
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		requestWindowFeature(Window.FEATURE_NO_TITLE);
		setContentView(R.layout.outlet_view_details);
		TextView txtUser=(TextView)findViewById(R.id.txtUser);
		txtUser.setText(getPreference("UserName"));
		
		db=new DatabaseHandler(this);

		DisplayMetrics dm = new DisplayMetrics();
		getWindowManager().getDefaultDisplay().getMetrics(dm);
		int width=dm.widthPixels/20;
		
		
		ScrollView layout = (ScrollView)findViewById(R.id.layoutListview);
		LayoutParams params = new LayoutParams(LayoutParams.MATCH_PARENT,LayoutParams.MATCH_PARENT);            
		params.setMargins(width, 0, width, 0); 
		layout.setLayoutParams(params);
		
	
		
		HeaderTitleTv = (TextView)findViewById(R.id.txtTitleName);
		CodeNoTv = (TextView)findViewById(R.id.txtSOCode);
		HeaderTitleTv.setText("Outlet View");
		CodeNoTv.setText(getPreference("SO"));
		
		initiateButtons(btnBack, R.id.btn_back);
		initiateButtons(btnHome, R.id.btn_home); 
		
		TextView OutletNameTV = (TextView)findViewById(R.id.OutletNameTV);
		TextView OutletTypeTV = (TextView)findViewById(R.id.OutletTypeTV);
		TextView NGOInsTV = (TextView)findViewById(R.id.NGOInsTV);
		TextView NGO_nameTV = (TextView)findViewById(R.id.ngo_nameTV);
		TextView PharmaTypeTV = (TextView)findViewById(R.id.PharmaTypeTV);
		TextView ThanaNameTV = (TextView)findViewById(R.id.ThanaNameTV);
		TextView InchargeNameTV = (TextView)findViewById(R.id.InchargeNameTV);
		TextView OwnerNameTV = (TextView)findViewById(R.id.OwnerNameTV);
		TextView MarketNameTV = (TextView)findViewById(R.id.MarketNameTV);
		TextView MobileTV = (TextView)findViewById(R.id.MobileTV);
		TextView AddressTV = (TextView)findViewById(R.id.AddressTV);


		
//		Cursor c = db.rawQuery("SELECT SS.*,P.product_name FROM so_stocks SS LEFT JOIN products P ON(SS.product_id = P.product_id) where SS.product_id='"+productID+"'");
//		Cursor c1=db.rawQuery("SELECT * FROM outlets where outlet_id='"+TempData.editOutletID+"'");
		Cursor c1=db.rawQuery("SELECT O.*, T.thana_name, M.market_name, OC.outlet_category_name FROM outlets O LEFT JOIN thana T ON(O.thana_id = T.thana_id) LEFT JOIN markets M ON(O.market_id = M.market_id) LEFT JOIN outlet_categories OC ON(O.outlet_category_id = OC.outlet_category_id) where O.outlet_id='"+TempData.editOutletID+"'");
		if(c1.getCount()>0)
		{
			 if(c1.moveToFirst())
			 {
				 do{
					 
					 OutletNameTV.setText(c1.getString(c1.getColumnIndex("outlet_name")));
					 OutletTypeTV.setText(c1.getString(c1.getColumnIndex("outlet_category_name")));
					 
					 String NGO = c1.getString(c1.getColumnIndex("isNgo"));
					 if(NGO.equals("1"))
						 NGOInsTV.setText("Yes");
					 else
						 NGOInsTV.setText("No");
					
					 String pharma_type = c1.getString(c1.getColumnIndex("pharma_type"));
					 if(pharma_type.equals("1"))
						 PharmaTypeTV.setText("Yes");
					 else
						 PharmaTypeTV.setText("No");
					 
						 
					
					 InchargeNameTV.setText(c1.getString(c1.getColumnIndex("incharge_name")));
					 OwnerNameTV.setText(c1.getString(c1.getColumnIndex("owner_name")));
					 MarketNameTV.setText(c1.getString(c1.getColumnIndex("market_name")));
					 ThanaNameTV.setText(c1.getString(c1.getColumnIndex("thana_name")));
					 MobileTV.setText(c1.getString(c1.getColumnIndex("mobile")));
					 AddressTV.setText(c1.getString(c1.getColumnIndex("address")));

					 isDeactivated = c1.getString(c1.getColumnIndex("isDeactivated"));


					 String ngo_ins_id = c1.getString(c1.getColumnIndex("ngo_ins_id"));
					 
					 Cursor c2=db.rawQuery("SELECT * FROM ngo where ngo_id='"+ngo_ins_id+"'");
						if(c2.getCount()>0)
						{
							 if(c2.moveToFirst())
							 {
								 do{
									 
									 String ngo_name = c2.getString(c2.getColumnIndex("ngo_name"));
									 NGO_nameTV.setText(ngo_name);
					 
								 }while(c2.moveToNext());
							 }
						}

				 }while(c1.moveToNext());
			 }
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

			Intent idd = new Intent(OutletViewActivity.this, OutletListActivity.class);
			startActivity(idd);
			finish();
		}

		else if(v.getId()==R.id.btn_home){ 
			Intent intent = new Intent(OutletViewActivity.this, MainActivity.class);
			startActivity(intent);
			finish();  
		}
		
	}



	


	@Override
	public boolean onKeyDown(int keyCode, KeyEvent event) {
		// TODO Auto-generated method stub
		if(keyCode==KeyEvent.KEYCODE_BACK)
		{
			Intent idd = new Intent(OutletViewActivity.this, OutletListActivity.class);
			startActivity(idd);
			finish();
			return true;
		}
		return super.onKeyDown(keyCode, event);

	}
}
