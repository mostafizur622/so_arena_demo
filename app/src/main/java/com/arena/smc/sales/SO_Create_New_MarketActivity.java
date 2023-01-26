package com.arena.smc.sales;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;

import com.arena.smc.util.ParentActivity;

import android.app.Activity;
import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.Window;
import android.view.inputmethod.InputMethodManager;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.AdapterView.OnItemSelectedListener;
import android.widget.LinearLayout.LayoutParams;

public class SO_Create_New_MarketActivity extends ParentActivity implements OnClickListener{

	private Button btnBack, btnHome;
	TextView HeaderTitleTv, CodeNoTv;
	Button market_submit,button1;
	Spinner ThanaSp, LocationTypeSp, TerritoryNameSp;
	EditText MarketNameEd, AddressEd;


	ArrayList<String> ThanaID=new ArrayList<String>();
	ArrayList<String> ThanaName=new ArrayList<String>();
	String _ThanaID;

	ArrayList<String> TerritoryID=new ArrayList<String>();
	ArrayList<String> TerritoryName=new ArrayList<String>();
	String _Territory_Id;


	ArrayList<String> LocationTypeID=new ArrayList<String>();
	ArrayList<String> LocationTypeName=new ArrayList<String>();
	String _LocationTypeID;
	
	String PathNAME;

//String THANA="";

DatabaseHandler db;

	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		requestWindowFeature(Window.FEATURE_NO_TITLE);
		setContentView(R.layout.so_create_new_market);
		TextView txtUser=(TextView)findViewById(R.id.txtUser);
		txtUser.setText(getPreference("UserName"));

		TextView txtMarketName=(TextView)findViewById(R.id.txtMarketName);
		addAsMandetory(txtMarketName, "Market Name:");
	
		TextView txtThanaName=(TextView)findViewById(R.id.txtThanaName);
		addAsMandetory(txtThanaName, "Thana Name:");
		TextView txtLoctionType=(TextView)findViewById(R.id.txtLoctionType);
		addAsMandetory(txtLoctionType, "Location Type:");
		
		db=new DatabaseHandler(this);
		Bundle b =getIntent().getExtras();
		PathNAME = b.getString("PathName");

		HeaderTitleTv = (TextView)findViewById(R.id.txtTitleName);
		CodeNoTv = (TextView)findViewById(R.id.txtSOCode);
		HeaderTitleTv.setText("Create New Market");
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


		TerritoryNameSp=(Spinner) findViewById(R.id.SpTerritoryName);
		ThanaSp = (Spinner)findViewById(R.id.spThanaName);
		LocationTypeSp = (Spinner)findViewById(R.id.spLocationType);
		MarketNameEd = (EditText)findViewById(R.id.MarketNameEd);
		AddressEd = (EditText)findViewById(R.id.AddressEd);

		market_submit = (Button)findViewById(R.id.save_for_market);

		if(getPreference("Group_Name").equalsIgnoreCase("SPO"))
			TerritoryNameSp.setEnabled(true);
		else
			TerritoryNameSp.setEnabled(false);
		TerritoryParse();
//		ThanaParse();


		/*Cursor c=db.rawQuery("SELECT territory_name FROM territory WHERE territory_id='"+getPreference("Territory_Id")+"'");
		String teritoryName="";
		if(c!=null)
		{
			if(c.moveToFirst())
			{
				do{
					teritoryName=c.getString(0);
				}while(c.moveToNext());
			}
		}
		 
		 TerritoryNameEd.setText(teritoryName);*/



		TerritoryNameSp.setOnItemSelectedListener(new OnItemSelectedListener() {

			@Override
			public void onItemSelected(AdapterView<?> arg0, View arg1,
									   int arg2, long arg3) {
				// TODO Auto-generated method stub

				_Territory_Id = TerritoryID.get(arg2);
//				String name = TerritoryName.get(arg2);
				savePreference("territoryId", _Territory_Id);

				Log.e("","Territory_Id:  "+_Territory_Id);

				ThanaParse(_Territory_Id);
			}

			@Override
			public void onNothingSelected(AdapterView<?> arg0) {
				// TODO Auto-generated method stub

			}
		});

		ThanaSp.setOnItemSelectedListener(new OnItemSelectedListener() {

			@Override
			public void onItemSelected(AdapterView<?> arg0, View arg1,
									   int arg2, long arg3) {
				// TODO Auto-generated method stub

				_ThanaID = ThanaID.get(arg2);
				String name = ThanaName.get(arg2);
				savePreference("thanaID", _ThanaID);
				MarketParse();
				Log.e("", "&&&&&&&&&&&&&&&&&&&&&&"+_ThanaID+"     "+name);
				if(!ThanaID.equals("00"))
				{

				}

			}

			@Override
			public void onNothingSelected(AdapterView<?> arg0) {
				// TODO Auto-generated method stub

			}
		});

		LocationTypeSp.setOnItemSelectedListener(new OnItemSelectedListener() {

			@Override
			public void onItemSelected(AdapterView<?> arg0, View arg1,
					int arg2, long arg3) {
				// TODO Auto-generated method stub

				_LocationTypeID = LocationTypeID.get(arg2);
				String Market_name = LocationTypeName.get(arg2);

				Log.e("****************", "&&&&&&&&&&&&&&&&&&&&&&_Market  "+_LocationTypeID+"     "+Market_name);


				if(!_LocationTypeID.equals("00"))
				{

				}

			}

			@Override
			public void onNothingSelected(AdapterView<?> arg0) {
				// TODO Auto-generated method stub

			}
		});

		market_submit.setOnClickListener(new OnClickListener() {

			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub
				// TODO Auto-generated method stub
				// TODO Auto-generated method stub

				
				DateFormat dateFormat = new SimpleDateFormat("yyyyMMddHHmmss");
				Calendar cal = Calendar.getInstance();
				
				String market_id ="MK"+getPreference("SO")+dateFormat.format(cal.getTime());
				

				String MarketName = MarketNameEd.getText().toString().replace("'","");
				String Address = AddressEd.getText().toString().replace("'","");
				
				String ReturnMarket_name="false";
				Cursor c = db.rawQuery("SELECT market_name FROM markets where market_name="+"'"+MarketName.trim()+"' COLLATE NOCASE and thana_id='"+_ThanaID+"'");
				if (c != null) {
					if (c.moveToFirst()) {
						do {
							
							
							String Market_name = c.getString(0);
							if(Market_name.equalsIgnoreCase(MarketName.trim()))
							{
								ReturnMarket_name = "true";
							}
							Log.e("","Market_name: "+ Market_name);
							
						} while (c.moveToNext());
					}
				}
				

				if(ReturnMarket_name.trim().equalsIgnoreCase("true"))
				{
					Toast.makeText(getApplicationContext(), "You have already created this market name", Toast.LENGTH_LONG).show();
				}
				else if(LocationTypeSp.getSelectedItem().toString().equals("Select Location"))
				{
					Toast.makeText(getApplicationContext(), "Select Location", Toast.LENGTH_LONG).show();
				}
				else if(MarketName.equals(""))
				{
					Toast.makeText(getApplicationContext(), "Enter Market Name", Toast.LENGTH_LONG).show();
				}
				
				else
				{

				
			/*		ArrayList<String> _Market_Table=new ArrayList<String>();
					_Market_Table.add("market_table");
					_Market_Table.add(getPreference("SO"));
					_Market_Table.add(market_id);
					_Market_Table.add(MarketName);
					_Market_Table.add(_ThanaID);
					_Market_Table.add(getCurrentDate());
					InsertTable(_Market_Table);
					
		*/
					Log.e("","------_Territory_Id----"+_Territory_Id);
					HashMap<String,String> map=new HashMap<String,String>();
					map.put("so_id", getPreference("SO"));
					map.put("thana_id", _ThanaID);
					map.put("location_type_id", _LocationTypeID);
					map.put("territory_id",_Territory_Id);
					map.put("market_name", MarketName);
					map.put("is_active", "0");
					map.put("market_code", "");
					map.put("address", Address);
					map.put("isDeactivated", "0");
					map.put("market_id", market_id);
					map.put("isPushed", "0");

					//Log.e("markets",map.toString());
					db.InsertTable(map, "markets");
					
					
				
					savePreference("MarketID", market_id);
					
					
					Toast.makeText(SO_Create_New_MarketActivity.this, "Market Information Save Successfully", Toast.LENGTH_LONG).show();
					
					if(PathNAME.equalsIgnoreCase("OutletAccount"))
					{
						Intent idd = new Intent(SO_Create_New_MarketActivity.this, OutletAccountActivity.class);
						startActivity(idd);
						finish();
					}
					else
					{
						Intent idd = new Intent(SO_Create_New_MarketActivity.this, SO_AccountActivity.class);
						startActivity(idd);
						finish();
					}

				}
			}
		});

	}


	private void ThanaParse(String _Territory_Id)
	{
		ThanaID.clear();
		ThanaName.clear();
		Cursor c2 = db.rawQuery("SELECT * FROM thana_territory where territory_id='"+_Territory_Id+"'");
		if (c2 != null) {
			if (c2.moveToFirst()) {
				do {

					String ThanaId = c2.getString(c2.getColumnIndex("thana_id"));
//					String Thana_Name = c.getString(c.getColumnIndex("thana_name"));
					Cursor c = db.rawQuery("SELECT * FROM thana where thana_id='"+ThanaId+"'");
					if (c != null) {
						if (c.moveToFirst()) {
							do {

								String Thana_Id = c2.getString(c2.getColumnIndex("thana_id"));
								String Thana_Name = c.getString(c.getColumnIndex("thana_name"));

								ThanaID.add(Thana_Id);
								ThanaName.add(Thana_Name);

							} while (c.moveToNext());
						}
					}


//					THANA=Thana_Name;
				} while (c2.moveToNext());
			}

			ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(SO_Create_New_MarketActivity.this,R.layout.spinner_text, ThanaName);
			dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
			ThanaSp.setAdapter(dataAdapter);
			
			Log.e("THANA ID", getPreference("ThanaID"));
			Log.e("Thana",ThanaName.toString());
			   if(!getPreference("thanaID").equalsIgnoreCase("NO PREFERENCE")&&!getPreference("thanaID").equalsIgnoreCase(""))
			    {
				   int SelectedPos=ThanaID.indexOf(getPreference("thanaID"));
				   Log.e("thana POS:", ".........."+SelectedPos);
				   ThanaSp.setSelection(SelectedPos);
			    }


		}

	}

	private void TerritoryParse()
	{
		Cursor c = db.rawQuery("SELECT * FROM territory");
		if (c != null) {
			if (c.moveToFirst()) {
				do {

					String territory_id = c.getString(c.getColumnIndex("territory_id"));
					String territory_name = c.getString(c.getColumnIndex("territory_name"));

					TerritoryID.add(territory_id);
					TerritoryName.add(territory_name);
//					THANA=Thana_Name;
				} while (c.moveToNext());
			}

			ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(SO_Create_New_MarketActivity.this,R.layout.spinner_text, TerritoryName);
			dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
			TerritoryNameSp.setAdapter(dataAdapter);

			Log.e("Territory ID", getPreference("territoryId"));
//			Log.e("Thana",ThanaName.toString());
			if(!getPreference("territoryId").equalsIgnoreCase("NO PREFERENCE")&&!getPreference("territoryId").equalsIgnoreCase(""))
			{
				int SelectedPos=TerritoryID.indexOf(getPreference("territoryId"));
				Log.e("Territory POS:", ".........."+SelectedPos);
				TerritoryNameSp.setSelection(SelectedPos);
			}


		}

	}


	private void MarketParse()
	{
		
		LocationTypeID.clear();
		LocationTypeName.clear();
		
		LocationTypeID.add("00");
		LocationTypeName.add("Select Location");
		
		Cursor c = db.rawQuery("SELECT * FROM locations");
		Log.e("LocationTableRow:", "........"+c.getCount());
		if (c != null) {
			if (c.moveToFirst()) {
				do {

					String location_id = c.getString(c.getColumnIndex("location_id"));
					String location_name = c.getString(c.getColumnIndex("location_name"));

					LocationTypeID.add(location_id);
					LocationTypeName.add(location_name);

				} while (c.moveToNext());
			}

			ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(SO_Create_New_MarketActivity.this,R.layout.spinner_text, LocationTypeName);
			dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
			LocationTypeSp.setAdapter(dataAdapter);
		}

	}

	@Override
	public boolean onKeyDown(int keyCode, KeyEvent event) {
		// TODO Auto-generated method stub
		if(keyCode==KeyEvent.KEYCODE_BACK)
		{
			Log.e("PathNAME", PathNAME);
			if(PathNAME.equalsIgnoreCase("OutletAccount"))
			{
				Intent idd = new Intent(SO_Create_New_MarketActivity.this, OutletAccountActivity.class);
				startActivity(idd);
				finish();
			}
			else
			{
				Intent idd = new Intent(SO_Create_New_MarketActivity.this, SO_AccountActivity.class);
				startActivity(idd);
				finish();
			}
			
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

			
			Log.e("PathNAME", PathNAME);
			
			if(PathNAME.equalsIgnoreCase("OutletAccount"))
			{
				Intent idd = new Intent(SO_Create_New_MarketActivity.this, OutletAccountActivity.class);
				startActivity(idd);
				finish();
			}
			else
			{
				Intent idd = new Intent(SO_Create_New_MarketActivity.this, SO_AccountActivity.class);
				startActivity(idd);
				finish();
			}
			
		}

		else if(v.getId()==R.id.btn_home){ 
			Intent intent = new Intent(SO_Create_New_MarketActivity.this, MainActivity.class);
			startActivity(intent);
			finish();  
		}

	}

}
