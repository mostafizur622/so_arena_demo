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
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.LinearLayout.LayoutParams;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.arena.smc.util.ParentActivity;
import com.arena.smc.util.TempData;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;

public class EditMarketActivity extends ParentActivity implements OnClickListener{

	private Button btnBack, btnHome;
	TextView HeaderTitleTv, CodeNoTv;
	Button market_submit,button1;
	Spinner ThanaSp, LocationTypeSp,TerritoryNameSp;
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

	String territoryID,thanaID;
	CheckBox MarketDeativationChk;
	String isCheckedValue = "";

DatabaseHandler db;
HashMap<String,String> editMap=new HashMap<String,String>();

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

		HeaderTitleTv = (TextView)findViewById(R.id.txtTitleName);
		CodeNoTv = (TextView)findViewById(R.id.txtSOCode);
		HeaderTitleTv.setText("Market Edit");
		CodeNoTv.setText(getPreference("SO"));

		MarketDeativationChk = (CheckBox)findViewById(R.id.MarketDeativationChk);
		MarketDeativationChk.setVisibility(View.VISIBLE);
		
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

		Cursor c1=db.rawQuery("SELECT *FROM markets where market_id='"+TempData.editMarketID+"'");
		if(c1.getCount()>0)
		{
			 if(c1.moveToFirst())
			 {
				 do{

					 territoryID = c1.getString(c1.getColumnIndex("territory_id"));
					 thanaID = c1.getString(c1.getColumnIndex("thana_id"));
					 Log.e("territoryID: ", "territoryID: "+territoryID);
					 Log.e("thanaID: ", "thanaID: "+thanaID);

					 editMap.put("territory_id", territoryID);
					 editMap.put("thana_id", thanaID);
					 editMap.put("location_type_id", c1.getString(c1.getColumnIndex("location_type_id")));
					 editMap.put("market_name", c1.getString(c1.getColumnIndex("market_name")));
					 editMap.put("address", c1.getString(c1.getColumnIndex("address")));
					 editMap.put("isDeactivated", c1.getString(c1.getColumnIndex("isDeactivated")));
				   }while(c1.moveToNext());
			 }
		}
		
		MarketNameEd.setText(editMap.get("market_name"));
		AddressEd.setText(editMap.get("address"));


		if(editMap.get("isDeactivated").equalsIgnoreCase("0"))
		{
			MarketDeativationChk.setChecked(true);
			isCheckedValue = "0";
		}
		else {
			MarketDeativationChk.setChecked(false);
			isCheckedValue = "1";
		}


		if(getPreference("Group_Name").equalsIgnoreCase("SPO"))
		{
			TerritoryNameSp.setEnabled(true);

		}

		else
		{
			TerritoryNameSp.setEnabled(false);
//			ThanaParse();
		}

		TerritoryParse();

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
			
				LocationParse();
				Log.e("****************", "&&&&&&&&&&&&&&&&&&&&&&"+_ThanaID+"     "+name);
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
			}

			@Override
			public void onNothingSelected(AdapterView<?> arg0) {
				// TODO Auto-generated method stub

			}
		});


		MarketDeativationChk.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
			@Override
			public void onCheckedChanged(CompoundButton compoundButton, boolean isChecked) {

				if(isChecked)
				{
					isCheckedValue = "0";
				}
				else
				{
					isCheckedValue = "1";

				}
			}
		});

		market_submit.setOnClickListener(new OnClickListener() {

			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub

				
				DateFormat dateFormat = new SimpleDateFormat("MMddHHmmss");
				Calendar cal = Calendar.getInstance();
				
				

				String MarketName = MarketNameEd.getText().toString().replace("'","");
				String Address = AddressEd.getText().toString().replace("'","");

				if(LocationTypeSp.getSelectedItem().toString().equals("Select Location"))
				{
					Toast.makeText(getApplicationContext(), "Select Location", Toast.LENGTH_LONG).show();
				}
				else if(MarketName.equals(""))
				{
					Toast.makeText(getApplicationContext(), "Enter Market Name", Toast.LENGTH_LONG).show();
				}
				
				else
				{

			
					HashMap<String,String> map=new HashMap<String,String>();
					map.put("so_id", getPreference("SO"));
					map.put("thana_id", _ThanaID);
					map.put("location_type_id", _LocationTypeID);
					map.put("territory_id",_Territory_Id);
					map.put("market_name", MarketName);
					map.put("is_active", "0");
					map.put("market_code", "");
					map.put("address", Address);
					map.put("isDeactivated", isCheckedValue);
					map.put("market_id", TempData.editMarketID);
					map.put("isPushed", "0");
					map.put("updated_at", getCurrentDateTime24());



					db.UpdateClaim(map, "markets", "market_id",  TempData.editMarketID);
					
					
				
					
					
					   Toast.makeText(EditMarketActivity.this, "Market edit done successfully!", Toast.LENGTH_LONG).show();
					
					
						Intent idd = new Intent(EditMarketActivity.this, MarketListActivity.class);
						startActivity(idd);
						finish();
					

				}
			}
		});

	}


	private void ThanaParse(String _Territory_Id12)
	{
		ThanaID.clear();
		ThanaName.clear();
		Cursor c2 = db.rawQuery("SELECT * FROM thana_territory where territory_id='"+_Territory_Id12+"'");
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
				} while (c2.moveToNext());
			}

			ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(EditMarketActivity.this,R.layout.spinner_text, ThanaName);
			dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
			ThanaSp.setAdapter(dataAdapter);

//			int SelectedPos=ThanaID.indexOf(editMap.get("thana_id"));
			int SelectedPos=ThanaID.indexOf(thanaID);
			Log.e("Thana POS:", ".........."+SelectedPos);
			ThanaSp.setSelection(SelectedPos);

			/*Log.e("THANA ID", getPreference("ThanaID"));
			Log.e("Thana",ThanaName.toString());
			if(!getPreference("thanaID").equalsIgnoreCase("NO PREFERENCE")&&!getPreference("thanaID").equalsIgnoreCase(""))
			{
				int SelectedPos=ThanaID.indexOf(getPreference("thanaID"));
				Log.e("thana POS:", ".........."+SelectedPos);
				ThanaSp.setSelection(SelectedPos);
			}*/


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
				} while (c.moveToNext());
			}

			ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(EditMarketActivity.this,R.layout.spinner_text, TerritoryName);
			dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
			TerritoryNameSp.setAdapter(dataAdapter);

			int SelectedPos=TerritoryID.indexOf(territoryID);
			Log.e("Territory POS:", ".........."+SelectedPos);
			TerritoryNameSp.setSelection(SelectedPos);

			/*Log.e("Territory ID", getPreference("territoryId"));
			if(!getPreference("territoryId").equalsIgnoreCase("NO PREFERENCE")&&!getPreference("territoryId").equalsIgnoreCase(""))
			{
				int SelectedPos=TerritoryID.indexOf(getPreference("territoryId"));
				Log.e("Territory POS:", ".........."+SelectedPos);
				TerritoryNameSp.setSelection(SelectedPos);
			}*/


		}

	}


	private void ThanaParse()
	{
		Cursor c = db.rawQuery("SELECT * FROM thana");
		if (c != null) {
			if (c.moveToFirst()) {
				do {

					String Thana_Id = c.getString(c.getColumnIndex("thana_id"));
					String Thana_Name = c.getString(c.getColumnIndex("thana_name"));

					ThanaID.add(Thana_Id);
					ThanaName.add(Thana_Name);

				} while (c.moveToNext());
			}

			ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(EditMarketActivity.this,R.layout.spinner_text, ThanaName);
			dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
			ThanaSp.setAdapter(dataAdapter);
			
			
				   int SelectedPos=ThanaID.indexOf(thanaID);
				   Log.e("MARKET POS:", ".........."+SelectedPos);
				   ThanaSp.setSelection(SelectedPos);
		}

	}

	private void LocationParse()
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

			ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(EditMarketActivity.this,R.layout.spinner_text, LocationTypeName);
			dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
			LocationTypeSp.setAdapter(dataAdapter);
			
			   int SelectedPos=LocationTypeID.indexOf(editMap.get("location_type_id"));
			   LocationTypeSp.setSelection(SelectedPos);

		}

	}

	@Override
	public boolean onKeyDown(int keyCode, KeyEvent event) {
		// TODO Auto-generated method stub
		if(keyCode==KeyEvent.KEYCODE_BACK)
		{

			
				Intent idd = new Intent(EditMarketActivity.this, MarketListActivity.class);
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

			
			
		
				Intent idd = new Intent(EditMarketActivity.this, MarketListActivity.class);
				startActivity(idd);
				finish();
			
		}

		else if(v.getId()==R.id.btn_home){ 
			Intent intent = new Intent(EditMarketActivity.this, MainActivity.class);
			startActivity(intent);
			finish();  
		}

	}

}
