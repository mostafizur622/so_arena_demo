package com.arena.smc.sales;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;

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

public class Create_Outlet_ClinicActivity extends ParentActivity implements OnClickListener{

	private Button btnBack, btnHome;
	TextView HeaderTitleTv, CodeNoTv;
	Button market_submit,button1;
	Spinner ThanaSp, MarketSp;
	EditText ClinicNameEd, AddressEd;

	ArrayList<String> ThanaID=new ArrayList<String>();
	ArrayList<String> ThanaName=new ArrayList<String>();
	String _ThanaID;

	ArrayList<String> MarketID=new ArrayList<String>();
	ArrayList<String> MarketName=new ArrayList<String>();
	String _MarketID;

	String PathNAME;

	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		requestWindowFeature(Window.FEATURE_NO_TITLE);
		setContentView(R.layout.create_outlet_clinic);

		TextView txtUser=(TextView)findViewById(R.id.txtUser);
		txtUser.setText(getPreference("UserName"));
		//		Bundle b =getIntent().getExtras();
		//		PathNAME = b.getString("PathName");

		HeaderTitleTv = (TextView)findViewById(R.id.txtTitleName);
		CodeNoTv = (TextView)findViewById(R.id.txtSOCode);
		HeaderTitleTv.setText("Create New Clinic");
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

		ThanaSp = (Spinner)findViewById(R.id.spThanaName);
		MarketSp = (Spinner)findViewById(R.id.spMarket);
		ClinicNameEd = (EditText)findViewById(R.id.ClinicNameEd);
		AddressEd = (EditText)findViewById(R.id.AddressEd);

		market_submit = (Button)findViewById(R.id.save_for_market);


		ThanaParse();

		ThanaSp.setOnItemSelectedListener(new OnItemSelectedListener() {

			@Override
			public void onItemSelected(AdapterView<?> arg0, View arg1,
					int arg2, long arg3) {
				// TODO Auto-generated method stub

				_ThanaID = ThanaID.get(arg2);
				String name = ThanaName.get(arg2);
				MarketParse();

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


				DateFormat dateFormat = new SimpleDateFormat("MMddHHmmss");
				Calendar cal = Calendar.getInstance();

				String Clinic_id ="C"+getPreference("SO")+dateFormat.format(cal.getTime());


				String ClinicName = ClinicNameEd.getText().toString();
				String Address = AddressEd.getText().toString();

				if(MarketSp.getSelectedItem().toString().equals("Select Market"))
				{
					Toast.makeText(getApplicationContext(), "Select Market", Toast.LENGTH_LONG).show();
				}
				else if(ClinicName.equals(""))
				{
					Toast.makeText(getApplicationContext(), "Enter Clinic Name", Toast.LENGTH_LONG).show();
				}
				else if(Address.equals(""))
				{
					Toast.makeText(getApplicationContext(), "Enter Address", Toast.LENGTH_LONG).show();
				}
				else
				{


					/*market_table2.add("market_table");
					market_table2.add("market_id");
					market_table2.add("market_name");
					market_table2.add("thana_id");*/


					/*ArrayList<String> create_new_market_submit_table2=new ArrayList<String>();
					create_new_market_submit_table2.add("create_new_clinic_submit_table");
					create_new_market_submit_table2.add("so_id");
					create_new_market_submit_table2.add("thana_id");
					create_new_market_submit_table2.add("market_id");
					create_new_market_submit_table2.add("clinic_name");
					create_new_market_submit_table2.add("address");
					create_new_market_submit_table2.add("new_clinic_id");
					InsertTable(create_new_market_submit_table2);*/

					
					Log.e("HHHHHHH", "GGGGGGGGGGGGG"+_ThanaID);
					Log.e("HHHHHHH", "GGGGGGGGGGGGG"+_MarketID);
					Log.e("HHHHHHH", "GGGGGGGGGGGGG"+ClinicName);
					Log.e("HHHHHHH", "GGGGGGGGGGGGG"+Address);
					Log.e("HHHHHHH", "GGGGGGGGGGGGG"+Clinic_id);
					

					ArrayList<String> Clinic_Table=new ArrayList<String>();
					Clinic_Table.add("create_clinic_table");
					Clinic_Table.add(getPreference("SO"));
					Clinic_Table.add(_ThanaID);
					Clinic_Table.add(_MarketID);
					Clinic_Table.add(ClinicName);
					Clinic_Table.add(Address);
					Clinic_Table.add(Clinic_id);
					InsertTable(Clinic_Table);

					/*ArrayList<String> Create_New_Market_Submit_Table=new ArrayList<String>();
					Create_New_Market_Submit_Table.add("create_new_market_submit_table");
					Create_New_Market_Submit_Table.add(getPreference("SO"));
					Create_New_Market_Submit_Table.add(_ThanaID);
					Create_New_Market_Submit_Table.add(_LocationTypeID);
					Create_New_Market_Submit_Table.add(MarketName);
					Create_New_Market_Submit_Table.add(Address);
					Create_New_Market_Submit_Table.add(market_id);
					InsertTable(Create_New_Market_Submit_Table);*/




					Toast.makeText(Create_Outlet_ClinicActivity.this, "Clinic Information Save Successfully", Toast.LENGTH_LONG).show();

					Intent idn = new Intent(Create_Outlet_ClinicActivity.this, DoctorRegistration.class);
					startActivity(idn);
					finish();
				}
			}
		});

	}


	private void ThanaParse()
	{
		Cursor c = LoginActivity.myDB.rawQuery("SELECT * FROM thana_table", null);
		if (c != null) {
			if (c.moveToFirst()) {
				do {

					String Thana_Id = c.getString(c.getColumnIndex("thana_id"));
					String Thana_Name = c.getString(c.getColumnIndex("thana_name"));

					ThanaID.add(Thana_Id);
					ThanaName.add(Thana_Name);

				} while (c.moveToNext());
			}

			ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(Create_Outlet_ClinicActivity.this,R.layout.spinner_text, ThanaName);
			dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
			ThanaSp.setAdapter(dataAdapter);

		}

	}

	private void MarketParse()
	{

		MarketID.clear();
		MarketName.clear();

		MarketID.add("00");
		MarketName.add("Select Market");

		Cursor c = LoginActivity.myDB.rawQuery("SELECT * FROM market_table", null);
		if (c != null) {
			if (c.moveToFirst()) {
				do {

					String market_id = c.getString(c.getColumnIndex("market_id"));
					String market_name = c.getString(c.getColumnIndex("market_name"));

					MarketID.add(market_id);
					MarketName.add(market_name);

				} while (c.moveToNext());
			}

			ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(Create_Outlet_ClinicActivity.this,R.layout.spinner_text, MarketName);
			dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
			MarketSp.setAdapter(dataAdapter);
		}

	}

	@Override
	public boolean onKeyDown(int keyCode, KeyEvent event) {
		// TODO Auto-generated method stub
		if(keyCode==KeyEvent.KEYCODE_BACK)
		{
			Intent idd = new Intent(Create_Outlet_ClinicActivity.this, DoctorRegistration.class);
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
			Intent idd = new Intent(Create_Outlet_ClinicActivity.this, DoctorRegistration.class);
			startActivity(idd);
			finish();
		}

		else if(v.getId()==R.id.btn_home){ 
			Intent intent = new Intent(Create_Outlet_ClinicActivity.this, MainActivity.class);
			startActivity(intent);
			finish();  
		}

	}

}
