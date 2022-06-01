package com.arena.smc.sales;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.view.Window;
import android.view.View.OnClickListener;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.LinearLayout.LayoutParams;
import android.widget.Toast;

import com.arena.smc.adaper.MarketReturnProductDetailsAdaper;
import com.arena.smc.adaper.ProductNameForAddVehicleAdaper;
import com.arena.smc.adaper.ProductNameForAddVehicleDeatils;
import com.arena.smc.util.ParentActivity;



public class ReturnManagementDetailsActivity extends ParentActivity  implements OnClickListener{

	MarketReturnProductDetailsAdaper Adapter;
	ListView list_add_vehicle_details;
	
	private Button btnBack, btnHome;
	TextView HeaderTitleTv, CodeNoTv;
	Button SubmitBtn;
	
	ArrayList<HashMap<String, String>> ItemListFromDB = new ArrayList<HashMap<String, String>>();
	
	String OutletName = "", Quantity = "", ProductName="", ProvideQuantity, OutletId,ProductId="",id="";
	TextView OutletNameTxt, ProductNameTxt;
	EditText QuantityEd, ProvideQuantityEd;
	
	DatabaseHandler db;
	
	double prodvitQuantity; 
	double quantity ;
	double availQuantity;
	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		requestWindowFeature(Window.FEATURE_NO_TITLE);
		setContentView(R.layout.return_management_details);
		
		db=new DatabaseHandler(this);
		TextView txtUser=(TextView)findViewById(R.id.txtUser);
		txtUser.setText(getPreference("UserName"));

		Bundle b = getIntent().getExtras();
		OutletId = b.getString("outlet_id");
		OutletName = b.getString("outlet_name");
		ProductName = b.getString("product_name");
		Quantity = b.getString("quantity");
		ProductId = b.getString("product_id");
		id = b.getString("id");

		Log.e("--++---","--id-+++--"+id);


		DisplayMetrics dm = new DisplayMetrics();
		getWindowManager().getDefaultDisplay().getMetrics(dm);
		int width=dm.widthPixels/20;


		LinearLayout layout = (LinearLayout)findViewById(R.id.layoutBg);
		LayoutParams params = new LayoutParams(LayoutParams.MATCH_PARENT,LayoutParams.MATCH_PARENT);            
		params.setMargins(width, 0, width, 0); 
		layout.setLayoutParams(params);
		
		list_add_vehicle_details = (ListView)findViewById(R.id.list_add_vehicle_details);
		HeaderTitleTv = (TextView)findViewById(R.id.txtTitleName);
		CodeNoTv = (TextView)findViewById(R.id.txtSOCode);
		HeaderTitleTv.setText("Issue Replacement to Outlet");
		CodeNoTv.setText(getPreference("SO"));
		
		initiateButtons(btnBack, R.id.btn_back);
		initiateButtons(btnHome, R.id.btn_home); 
		
		
		OutletNameTxt = (TextView)findViewById(R.id.OutletNameTxt);
		ProductNameTxt = (TextView)findViewById(R.id.ProductNameTxt);
		
		QuantityEd = (EditText)findViewById(R.id.QuantityEd);
		ProvideQuantityEd = (EditText)findViewById(R.id.ProvideQuantityEd);
		
		OutletNameTxt.setText(OutletName);
		ProductNameTxt.setText(ProductName);
		QuantityEd.setText(Quantity);
		
		
		 quantity = Double.parseDouble(QuantityEd.getText().toString());
		

		
		Cursor c=db.rawQuery("SELECT quantity FROM ncp_stocks WHERE product_id='"+ProductId+"'");
		if(c!=null)
		{
			 if(c.moveToFirst())
			 {
				 do{
					 availQuantity=Integer.parseInt(c.getString(0)); 
					 
				 }while(c.moveToNext());
			 }
		}
		
		
		ProvideQuantityEd.addTextChangedListener(new TextWatcher() {
			
			@Override
			public void onTextChanged(CharSequence s, int start, int before, int count) {
				// TODO Auto-generated method stub
			}
			
			@Override
			public void beforeTextChanged(CharSequence s, int start, int count,
					int after) {
			}
			
			@Override
			public void afterTextChanged(Editable s) {
				if(s.toString().length()>=1)
				{
					prodvitQuantity = Double.parseDouble(s.toString());
					if(prodvitQuantity>availQuantity)
					{   prodvitQuantity=Double.parseDouble(s.toString());
						ProvideQuantityEd.setText(availQuantity+"");
						Toast.makeText(getApplicationContext(), "Your NCP strock for this product "+availQuantity , Toast.LENGTH_LONG).show();
					}
				}
			}
		});
		
		
		
		SubmitBtn = (Button)findViewById(R.id.SubnitForReturnMangamentButton);
		SubmitBtn.setOnClickListener(new OnClickListener() {
			
			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub
				double totalQuantity = quantity-prodvitQuantity;
				
				
				if(prodvitQuantity<=quantity)
				{
					db.excQuery("UPDATE ncp_stocks SET isStored = '0', quantity=quantity-"+prodvitQuantity+" WHERE product_id="+ProductId);
					db.excQuery("UPDATE ncp_returns SET isStored = '0', quantity=quantity-"+prodvitQuantity+", provide_quantity=provide_quantity+"+prodvitQuantity+" WHERE product_id="+ProductId+" AND outlet_id='"+OutletId+"' and _id='"+id+"'");
					Log.e("---",""+"UPDATE ncp_returns SET isStored = '0', quantity=quantity-"+prodvitQuantity+", provide_quantity=provide_quantity+"+prodvitQuantity+" WHERE product_id="+ProductId+" AND outlet_id='"+OutletId+"' and _id='"+id+"'");
					/*Cursor c = db.rawQuery("SELECT _id, quantity FROM ncp_returns WHERE product_id="+ProductId+" AND outlet_id='"+OutletId+"' order by quantity desc limit 1");
					if (c != null) {
						if (c.moveToFirst()) {
							do {

								double QTY = c.getDouble(1);
								if(prodvitQuantity<=QTY)
								{
									db.excQuery("UPDATE ncp_stocks SET isStored = '0', quantity=quantity-"+prodvitQuantity+" WHERE product_id="+ProductId);
									db.excQuery("UPDATE ncp_returns SET isStored = '0', quantity=quantity-"+prodvitQuantity+", provide_quantity=provide_quantity+"+prodvitQuantity+" WHERE product_id="+ProductId+" AND outlet_id='"+OutletId+"' and _id='"+c.getString(0)+"'");

								}




							} while (c.moveToNext());
						}

					}*/

//					db.excQuery("UPDATE ncp_stocks SET isStored = '0', quantity=quantity-"+prodvitQuantity+" WHERE product_id="+ProductId);
//					db.excQuery("UPDATE ncp_returns SET isStored = '0', quantity=quantity-"+prodvitQuantity+", provide_quantity=provide_quantity+"+prodvitQuantity+" WHERE product_id="+ProductId+" AND outlet_id='"+OutletId+"'");
					//db.excQuery("UPDATE ncp_returns SET isStored = '0', quantity=quantity-"+prodvitQuantity+", provide_quantity=provide_quantity+"+prodvitQuantity+" WHERE product_id="+ProductId+" AND outlet_id='"+OutletId+"' order by quantity desc limit 1");

//					db.excQuery("UPDATE ncp_returns SET isStored = '0', provide_quantity=provide_quantity+"+prodvitQuantity+" WHERE product_id="+ProductId+" AND outlet_id='"+OutletId+"'");
					
					
					Toast.makeText(getApplicationContext(), "Successfully return to outlet!", Toast.LENGTH_LONG).show();
					Intent idn = new Intent(ReturnManagementDetailsActivity.this, ReturnManagementActivity.class);
					startActivity(idn);
					finish();
			

				}
				else
				{
					Toast.makeText(getApplicationContext(), "Check your provided quantity!", Toast.LENGTH_LONG).show();
				}
				
				
			
			
			}
		});
		
		
//		ProductDisplayListView();
	}
	
	
	
	
	@Override
	public boolean onKeyDown(int keyCode, KeyEvent event) {
		// TODO Auto-generated method stub
		if(keyCode==KeyEvent.KEYCODE_BACK)
		{
			Intent idd = new Intent(ReturnManagementDetailsActivity.this, ReturnManagementActivity.class);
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

			Intent idd = new Intent(ReturnManagementDetailsActivity.this, ReturnManagementActivity.class);
			startActivity(idd);
			finish();
		}

		else if(v.getId()==R.id.btn_home){ 
			Intent intent = new Intent(ReturnManagementDetailsActivity.this, MainActivity.class);
			startActivity(intent);
			finish();  
		}

	}
}
