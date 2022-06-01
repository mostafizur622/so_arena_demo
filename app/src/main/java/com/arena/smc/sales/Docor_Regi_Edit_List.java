package com.arena.smc.sales;

import java.util.ArrayList;
import java.util.HashMap;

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
import android.widget.LinearLayout.LayoutParams;

import com.arena.smc.adaper.AdapterForDoctorRegi;
import com.arena.smc.adaper.AdapterForDoctorRegiEdit;
import com.arena.smc.adaper.AdapterForDoctorVisit;
import com.arena.smc.util.ParentActivity;

public class Docor_Regi_Edit_List  extends ParentActivity implements  OnClickListener{
	
	ArrayList<HashMap<String, String>> Data=new ArrayList<HashMap<String, String>>();
	
	private Button btnBack, btnHome;

	TextView HeaderTitleTv, CodeNoTv;
	
	ListView listView;
	AdapterForDoctorRegiEdit adapter;
	 
	 DatabaseHandler db;
	 
//	 SimpleCursorAdapter adapter;

	Spinner ThanaSp, MarketSp;

	ArrayList<String> ThanaID=new ArrayList<String>();
	ArrayList<String> ThanaName=new ArrayList<String>();
	String _ThanaID;


	ArrayList<String> MarketID=new ArrayList<String>();
	ArrayList<String> MarketName=new ArrayList<String>();
	String _MarketID;
	 
	@Override 
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		requestWindowFeature(Window.FEATURE_NO_TITLE);
		setContentView(R.layout.doctor_regi_edit_list);
		
		db=new DatabaseHandler(this);
		
		TextView txtUser=(TextView)findViewById(R.id.txtUser);
		txtUser.setText(getPreference("UserName"));

		DisplayMetrics dm = new DisplayMetrics();
		getWindowManager().getDefaultDisplay().getMetrics(dm);
		int width=dm.widthPixels/22;
		
		
		LinearLayout layout = (LinearLayout)findViewById(R.id.layoutListview);
		LayoutParams params = new LayoutParams(LayoutParams.MATCH_PARENT,LayoutParams.MATCH_PARENT);            
		params.setMargins(width, 0, width, 0); 
		layout.setLayoutParams(params);
		
		HeaderTitleTv = (TextView)findViewById(R.id.txtTitleName);
		CodeNoTv = (TextView)findViewById(R.id.txtSOCode);
		HeaderTitleTv.setText("Doctors List");
		CodeNoTv.setText(getPreference("SO"));

		ThanaSp = (Spinner)findViewById(R.id.spThana);
		MarketSp = (Spinner)findViewById(R.id.spMarket);

		initiateButtons(btnBack, R.id.btn_back);
		initiateButtons(btnHome, R.id.btn_home); 
		
//		Cursor c = db.rawQuery("SELECT * FROM doctor_registration");
		
		/* Cursor c = db.rawQuery("SELECT dr.doctor_name, o.outlet_name, m.market_name FROM doctor_registration dr INNER JOIN outlets o ON dr.outlet_id =o.outlet_id INNER JOIN markets m ON dr.market_id =m.market_id");
		 adapter = new SimpleCursorAdapter(Docor_Regi_History_List.this, R.layout.doctor_regi_history_row, c , new String[]{"outlet_name","market_name","doctor_name"},
				 new int[]{R.id.txtOutlet, R.id.txtMarket, R.id.txtDoctorName});
		 listView=(ListView)findViewById(R.id.listView);
		 listView.setAdapter(adapter);*/



		ThanaParse();

		ThanaSp.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {

			@Override
			public void onItemSelected(AdapterView<?> arg0, View arg1,
									   int arg2, long arg3) {
				// TODO Auto-generated method stub

				_ThanaID = ThanaID.get(arg2);

				savePreference("ThanaID_Doctor_Edit", _ThanaID);

//				DataShow2(_ThanaID);
				MarketParse(_ThanaID);


			}

			@Override
			public void onNothingSelected(AdapterView<?> arg0) {
				// TODO Auto-generated method stub

			}
		});


		MarketSp.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {

			@Override
			public void onItemSelected(AdapterView<?> arg0, View arg1,
									   int arg2, long arg3) {
				// TODO Auto-generated method stub

				_MarketID = MarketID.get(arg2);

				savePreference("MarketID_Doctor_Edit", _MarketID);

				if(!_MarketID.equals("0"))
					DataShow( _MarketID);
				else
					DataShow2(_ThanaID);

			}

			@Override
			public void onNothingSelected(AdapterView<?> arg0) {
				// TODO Auto-generated method stub

			}
		});
		
		}
	@Override
	public boolean onKeyDown(int keyCode, KeyEvent event) {
		// TODO Auto-generated method stub
		if(keyCode==KeyEvent.KEYCODE_BACK)
		{
			Intent idd = new Intent(Docor_Regi_Edit_List.this, SO_AccountEditAllActivity.class);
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

			Intent idd = new Intent(Docor_Regi_Edit_List.this, SO_AccountEditAllActivity.class);
			startActivity(idd);
			finish();
		}

		else if(v.getId()==R.id.btn_home){ 
			Intent intent = new Intent(Docor_Regi_Edit_List.this, MainActivity.class);
			startActivity(intent);
			finish();  
		}

	}


	private void MarketParse(String Thana_ID)
	{
		MarketID.clear();
		MarketName.clear();
		MarketID.add("0");
		MarketName.add("Select Market");
		Cursor c = db.rawQuery("SELECT * FROM markets where thana_id="+"'"+Thana_ID+"' and isDeactivated!='1' ORDER BY market_name COLLATE NOCASE ASC");
		if (c != null) {
			if (c.moveToFirst()) {
				do {

					String Market_Id = c.getString(c.getColumnIndex("market_id"));
					String Market_Name = c.getString(c.getColumnIndex("market_name"));

					MarketID.add(Market_Id);
					MarketName.add(Market_Name);

				} while (c.moveToNext());
			}

			ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(Docor_Regi_Edit_List.this,R.layout.spinner_text, MarketName);
			dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
			MarketSp.setAdapter(dataAdapter);

			if(!getPreference("MarketID_Doctor_Edit").equalsIgnoreCase("NO PREFERENCE")&&!getPreference("MarketID_Doctor_Edit").equalsIgnoreCase(""))
			{
				int SelectedPos=MarketID.indexOf(getPreference("MarketID_Doctor_Edit"));
//				   Log.e("MARKET POS:", ".........."+SelectedPos);
				MarketSp.setSelection(SelectedPos);
			}

		}

	}

	private void ThanaParse()
	{
		ThanaID.clear();
		ThanaName.clear();
	/*	ThanaID.add("0");
		ThanaName.add("All");*/
		Cursor c = db.rawQuery("SELECT * FROM thana ORDER BY thana_name COLLATE NOCASE ASC");
		if (c != null) {
			if (c.moveToFirst()) {
				do {

					String Thana_Id = c.getString(c.getColumnIndex("thana_id"));
					String Thana_Name = c.getString(c.getColumnIndex("thana_name"));

					ThanaID.add(Thana_Id);
					ThanaName.add(Thana_Name);

				} while (c.moveToNext());
			}

			ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(Docor_Regi_Edit_List.this,R.layout.spinner_text, ThanaName);
			dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
			ThanaSp.setAdapter(dataAdapter);

			if(!getPreference("ThanaID_Doctor_Edit").equalsIgnoreCase("NO PREFERENCE")&&!getPreference("ThanaID_Doctor_Edit").equalsIgnoreCase(""))
			{
				int SelectedPos=ThanaID.indexOf(getPreference("ThanaID_Doctor_Edit"));
//			   Log.e("MARKET POS:", ".........."+SelectedPos);
				ThanaSp.setSelection(SelectedPos);
			}

		}

	}



	public void DataShow(String Market_ID) {
		Data.clear();
		String clinic_name ="";
		Cursor c = db.rawQuery("SELECT dr.doctor_id, dr.doctor_name,dr.clinic_name, o.outlet_name, m.market_name FROM doctor_registration dr LEFT JOIN outlets o ON (dr.outlet_id =o.outlet_id) LEFT JOIN markets m ON (dr.market_id =m.market_id) where dr.market_id='" + Market_ID + "'");
		if (c != null) {
			if (c.moveToFirst()) {
				do {

					String outletName="", clinicName="";
					HashMap<String, String> map= new HashMap<String, String>();

					String doctor_id = c.getString(c.getColumnIndex("doctor_id"));
					String doctor_name = c.getString(c.getColumnIndex("doctor_name"));
					String outlet_name = c.getString(c.getColumnIndex("outlet_name"));
					String market_name = c.getString(c.getColumnIndex("market_name"));
					clinic_name = c.getString(c.getColumnIndex("clinic_name"));
					Log.e("~~~~~~~~~~~~~~~~~~", "~~~~~~~~~~~~~~doctor_name~~~~~~~~~~~ "+doctor_name);
					Log.e("~~~~~~~~~~~~~~~~~~", "~~~~~~~~~~~~~~outlet_name~~~~~~~~~~~ "+outlet_name);
					Log.e("~~~~~~~~~~~~~~~~~~", "~~~~~~~~~~~market_name~~~~~~~~~~~~~~ "+market_name);
					Log.e("~~~~~~~~~~~~~~~~~~", "~~~~~~~~~~~clinic_name~~~~~~~~~~~~~~ "+clinic_name);
						/*if(outlet_name.equals("null"))
							outletName="";

						if(clinic_name.equals(""))
							clinicName="";*/

					map.put("doctor_id", doctor_id);
					map.put("doctor_name", doctor_name);
					map.put("outlet_name", outlet_name);
					map.put("market_name", market_name);
					map.put("clinic_name", clinic_name);
					Data.add(map);
				} while (c.moveToNext());
			}

			listView=(ListView)findViewById(R.id.listView);
			adapter=new AdapterForDoctorRegiEdit(this,Data);
			listView.setAdapter(adapter);
		}

	}

	public void DataShow2(String _ThanaID) {

		Data.clear();
		String clinic_name ="";
		Cursor c = db.rawQuery("SELECT dr.doctor_id, dr.doctor_name,dr.clinic_name, o.outlet_name, m.market_name FROM doctor_registration dr LEFT JOIN outlets o ON (dr.outlet_id =o.outlet_id) LEFT JOIN markets m ON (dr.market_id =m.market_id) where dr.thana_id='" + _ThanaID + "'");
		if (c != null) {
			if (c.moveToFirst()) {
				do {

					String outletName="", clinicName="";
					HashMap<String, String> map= new HashMap<String, String>();

					String doctor_id = c.getString(c.getColumnIndex("doctor_id"));
					String doctor_name = c.getString(c.getColumnIndex("doctor_name"));
					String outlet_name = c.getString(c.getColumnIndex("outlet_name"));
					String market_name = c.getString(c.getColumnIndex("market_name"));
					clinic_name = c.getString(c.getColumnIndex("clinic_name"));
					Log.e("~~~~~~~~~~~~~~~~~~", "~~~~~~~~~~~~~~doctor_name~~~~~~~~~~~ "+doctor_name);
					Log.e("~~~~~~~~~~~~~~~~~~", "~~~~~~~~~~~~~~outlet_name~~~~~~~~~~~ "+outlet_name);
					Log.e("~~~~~~~~~~~~~~~~~~", "~~~~~~~~~~~market_name~~~~~~~~~~~~~~ "+market_name);
					Log.e("~~~~~~~~~~~~~~~~~~", "~~~~~~~~~~~clinic_name~~~~~~~~~~~~~~ "+clinic_name);
						/*if(outlet_name.equals("null"))
							outletName="";

						if(clinic_name.equals(""))
							clinicName="";*/

					map.put("doctor_id", doctor_id);
					map.put("doctor_name", doctor_name);
					map.put("outlet_name", outlet_name);
					map.put("market_name", market_name);
					map.put("clinic_name", clinic_name);
					Data.add(map);
				} while (c.moveToNext());
			}

			listView=(ListView)findViewById(R.id.listView);
			adapter=new AdapterForDoctorRegiEdit(this,Data);
			listView.setAdapter(adapter);
		}

	}
}
