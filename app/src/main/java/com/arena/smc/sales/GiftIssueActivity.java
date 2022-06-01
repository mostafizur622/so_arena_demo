package com.arena.smc.sales;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;

import com.arena.smc.adaper.BonusPartyAffiliationAdaper;
import com.arena.smc.adaper.GiftIssueAdaper;
import com.arena.smc.adaper.MarketReturnProductAdaper;
import com.arena.smc.util.ParentActivity;
import com.arena.smc.util.TempData;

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

public class GiftIssueActivity extends ParentActivity implements OnClickListener {

	GiftIssueAdaper Adapter;
	TextView  DateTv;
	private Button btnBack, btnHome;
	TextView HeaderTitleTv, CodeNoTv;


	SimpleCursorAdapter adapter;
	String  date="";

	Spinner OutletSp, MarketSp;

	ArrayList<HashMap<String, String>> ItemListFromDB = new ArrayList<HashMap<String, String>>();

	List<String> listThanaId= new ArrayList<String>();
	List<String> listThanaName= new ArrayList<String>();

	String ThanaId,ThanaName;

	ArrayList<String> OutletID=new ArrayList<String>();
	ArrayList<String> OutletName=new ArrayList<String>();
	ArrayList<String> PharmaType=new ArrayList<String>();
	String _OutletID,_OutletName;


	ArrayList<String> MarketID=new ArrayList<String>();
	ArrayList<String> MarketName=new ArrayList<String>();
	String _MarketID;




	Spinner ProductCategorySp,ProductNameSp,ThanaNameSp;
	MarketReturnProductAdaper dataAdapter = null;

	String _product_id="", _product_name="",_product_quantity="",_quantity_for_mini="";
	DatabaseHandler db;

	@SuppressWarnings("deprecation")
	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		requestWindowFeature(Window.FEATURE_NO_TITLE);
		setContentView(R.layout.gift_issue);

    db=new DatabaseHandler(this);




		TextView txtUser=(TextView)findViewById(R.id.txtUser);
		txtUser.setText(getPreference("UserName"));


		//SaveButton = (Button)findViewById(R.id.SaveButton);

		HeaderTitleTv = (TextView)findViewById(R.id.txtTitleName);
		CodeNoTv = (TextView)findViewById(R.id.txtSOCode);
		HeaderTitleTv.setText("Gift Issue");
		CodeNoTv.setText(getPreference("SO"));

		initiateButtons(btnBack, R.id.btn_back);
		initiateButtons(btnHome, R.id.btn_home); 
		
		TextView OutletTV=(TextView)findViewById(R.id.OutletTV);
		addAsMandetory(OutletTV, "Outlet:");


		DisplayMetrics dm = new DisplayMetrics();
		getWindowManager().getDefaultDisplay().getMetrics(dm);
		int width=dm.widthPixels/22;


		LinearLayout layout = (LinearLayout)findViewById(R.id.layoutBg);
		LayoutParams params = new LayoutParams(LayoutParams.MATCH_PARENT,LayoutParams.MATCH_PARENT);            
		params.setMargins(width, 0, width, 0); 
		layout.setLayoutParams(params);



		OutletSp = (Spinner)findViewById(R.id.OutletSp);
		MarketSp = (Spinner)findViewById(R.id.MarketSp);
		ThanaNameSp=(Spinner)findViewById(R.id.spThanaName);

//		MarketParse();
		ThanaParse();

		ThanaNameSp.setOnItemSelectedListener(new OnItemSelectedListener() {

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


		MarketSp.setOnItemSelectedListener(new OnItemSelectedListener() {

			@Override
			public void onItemSelected(AdapterView<?> arg0, View arg1,
					int arg2, long arg3) {
				// TODO Auto-generated method stub

				_MarketID = MarketID.get(arg2);
				String Market_name = MarketName.get(arg2);
				OutletParse(_MarketID);
			}

			@Override
			public void onNothingSelected(AdapterView<?> arg0) {
				// TODO Auto-generated method stub
			}
		});

		OutletSp.setOnItemSelectedListener(new OnItemSelectedListener() {

			@Override
			public void onItemSelected(AdapterView<?> arg0, View arg1,
					int arg2, long arg3) {
				// TODO Auto-generated method stub

				_OutletID = OutletID.get(arg2);
				_OutletName = OutletName.get(arg2);
				savePreference("PharmaType", PharmaType.get(arg2));
				TempData.OutletID=_OutletID;
				
				
			}

			@Override
			public void onNothingSelected(AdapterView<?> arg0) {
				// TODO Auto-generated method stub

			}
		});


		ProductDetails();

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

			ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(GiftIssueActivity.this,R.layout.spinner_text, listThanaName);
			dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
			ThanaNameSp.setAdapter(dataAdapter);
		}
	}




private void OutletParse(String MarketID)
{
	OutletID.clear();
	OutletID.add("0");
	OutletName.clear();
	OutletName.add("All");
	PharmaType.clear();
	PharmaType.add("");
	Cursor c;
	/*if(!MarketID.equalsIgnoreCase("0"))
	c=db.rawQuery("SELECT * FROM outlets where market_id = "+"'"+MarketID+"' and isDeactivated!='1' ORDER BY outlet_name COLLATE NOCASE ASC");
	else
		c=db.rawQuery("SELECT * FROM outlets WHERE isDeactivated!='1' ORDER BY outlet_name COLLATE NOCASE ASC");*/
	c=db.rawQuery("SELECT * FROM outlets where market_id = "+"'"+MarketID+"' and isDeactivated!='1' ORDER BY outlet_name COLLATE NOCASE ASC");
	if (c != null) {
		if (c.moveToFirst()) {
			do {

				String outlet_id = c.getString(c.getColumnIndex("outlet_id"));
				String outlet_name = c.getString(c.getColumnIndex("outlet_name"));

				OutletID.add(outlet_id);
				OutletName.add(outlet_name);
				PharmaType.add( c.getString(c.getColumnIndex("pharma_type")));

			} while (c.moveToNext());
		}

		
		ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(GiftIssueActivity.this,R.layout.spinner_text, OutletName);
		dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
		OutletSp.setAdapter(dataAdapter);

	}

}

private void MarketParse(String Thana_ID)
{
	MarketID.clear();
	MarketID.add("0");
	MarketName.clear();
	MarketName.add("All");
	Cursor c = db.rawQuery("SELECT * FROM markets where isDeactivated!='1' and thana_id="+"'"+Thana_ID+"' ORDER BY market_name COLLATE NOCASE ASC");
	if (c != null) {
		if (c.moveToFirst()) {
			do {

				String Market_Id = c.getString(c.getColumnIndex("market_id"));
				String Market_Name = c.getString(c.getColumnIndex("market_name"));

				MarketID.add(Market_Id);
				MarketName.add(Market_Name);

			} while (c.moveToNext());
		}

		ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(GiftIssueActivity.this,R.layout.spinner_text, MarketName);
		dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
		MarketSp.setAdapter(dataAdapter);
	}

}



private void ProductDetails()
{
	ItemListFromDB.clear();

	Cursor c1 =db.rawQuery("SELECT SS.product_id,P.product_name FROM so_stocks SS LEFT JOIN products P ON(SS.product_id=P.product_id) WHERE SS.product_type_id in(3,2) GROUP BY SS.product_id");

		if (c1 != null) {
		if (c1.moveToFirst()) {
			do {


				String product_id = c1.getString(c1.getColumnIndex("product_id"));




				HashMap<String, String> product_list_map = new HashMap<String, String>();

				product_list_map.put("product_id",c1.getString(0));
				product_list_map.put("product_name",c1.getString(1 ));
				product_list_map.put("boolean", "false");
				product_list_map.put("quantity","");
				ItemListFromDB.add(product_list_map);


			} while (c1.moveToNext());
		}

		Adapter = new GiftIssueAdaper(this, ItemListFromDB, getPreference("SO"), getPreference("FiscalYearID"));
		ListView listView = (ListView) findViewById(R.id.list);
		listView.setAdapter(Adapter);




	}
}

@Override
public boolean onKeyDown(int keyCode, KeyEvent event) {
	// TODO Auto-generated method stub
	if(keyCode==KeyEvent.KEYCODE_BACK)
	{
		Intent idd = new Intent(GiftIssueActivity.this, MainActivity.class);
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

		Intent idd = new Intent(GiftIssueActivity.this, MainActivity.class);
		startActivity(idd);
		finish();
	}

	else if(v.getId()==R.id.btn_home){ 
		Intent intent = new Intent(GiftIssueActivity.this, MainActivity.class);
		startActivity(intent);
		finish();  
	}

}


}
