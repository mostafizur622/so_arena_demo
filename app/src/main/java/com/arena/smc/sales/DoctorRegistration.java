package com.arena.smc.sales;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;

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
import android.widget.ImageView;
import android.widget.LinearLayout.LayoutParams;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.arena.smc.util.ParentActivity;
import com.arena.smc.util.TempData;

public class DoctorRegistration extends ParentActivity implements OnClickListener{


	List<String> TerritoryID= new ArrayList<String>();
	List<String> TerritoryName= new ArrayList<String>();
	String _TerritoryID;

	List<String> listThanaId= new ArrayList<String>();
	List<String> listThanaName= new ArrayList<String>();


	List<String> listMarketId= new ArrayList<String>();
	List<String> listMarketName= new ArrayList<String>();
	List<String> list3= new ArrayList<String>();
	List<String> list4= new ArrayList<String>();
	List<String> list5= new ArrayList<String>();
	List<String> listChamberType= new ArrayList<String>();
	List<String> listOutletId= new ArrayList<String>();
	List<String> listOutletName= new ArrayList<String>();

	ArrayList<HashMap<String, String>> arrayThanaName;
	ArrayList<HashMap<String, String>> arrayMarketName;
	ArrayList<HashMap<String, String>> arraySex;
	ArrayList<HashMap<String, String>> arrayQualification;
	ArrayList<HashMap<String, String>> arrayDoctorType;
	ArrayList<HashMap<String, String>> arrayOutlet;


	
	ArrayList<String> OutletID=new ArrayList<String>();
	ArrayList<String> OutletName=new ArrayList<String>();
	String _OutletID;
	
	ArrayList<String> MarketID=new ArrayList<String>();
	ArrayList<String> MarketName=new ArrayList<String>();
	String _MarketID;
	
	ArrayList<String> DoctorTypeID=new ArrayList<String>();
	ArrayList<String> DoctorTypeName=new ArrayList<String>();
	String _DoctorTypeID;
	
	ArrayList<String> DoctorQualificattionID=new ArrayList<String>();
	ArrayList<String>DoctorQualificattionName=new ArrayList<String>();
	String _DoctorQualificattionID;
	
	
	Button btnAdd;
	Spinner spThanaName,spMarketName,spSex,spQualification,spDoctorType,spOutlet,spChamberType, SpTerritoryName;
	EditText etDoctorName, ClinicName;

	Button btnBack,btnHome;

	TextView HeaderTitleTv, CodeNoTv;
	
	String ThanaId,ThanaName,_MarketId,_MarketName,OutletId_,OutletName_, ChamberId;
	

	 DatabaseHandler db;

	@Override 
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		requestWindowFeature(Window.FEATURE_NO_TITLE);
		setContentView(R.layout.doctor_registration);
		ViewInitializationAndAction();
		TextView txtUser=(TextView)findViewById(R.id.txtUser);
		txtUser.setText(getPreference("UserName"));
		
		db=new DatabaseHandler(this);

		HeaderTitleTv = (TextView)findViewById(R.id.txtTitleName);
		CodeNoTv = (TextView)findViewById(R.id.txtSOCode);

		HeaderTitleTv.setText("New Doctor Registration");
		CodeNoTv.setText("SO Code");


		DisplayMetrics dm = new DisplayMetrics();
		getWindowManager().getDefaultDisplay().getMetrics(dm);
		int width=dm.widthPixels/22;


		ScrollView layout = (ScrollView)findViewById(R.id.scrollView1);
		LayoutParams params = new LayoutParams(LayoutParams.MATCH_PARENT,LayoutParams.MATCH_PARENT);            
		params.setMargins(width, 0, width, 0); 
		layout.setLayoutParams(params);
		
		TextView ThanaNameTV=(TextView)findViewById(R.id.ThanaNameTV);
		addAsMandetory(ThanaNameTV, "Thana Name:");
		
		TextView MarketNameTV=(TextView)findViewById(R.id.MarketNameTV);
		addAsMandetory(MarketNameTV, "Market Name:");
		
		TextView DoctorNameTV=(TextView)findViewById(R.id.DoctorNameTV);
		addAsMandetory(DoctorNameTV, "Doctor Name/Provider:");
		
		TextView SexTV=(TextView)findViewById(R.id.SexTV);
		addAsMandetory(SexTV, "Gender:");
		
		TextView DoctorTypeTV=(TextView)findViewById(R.id.DoctorTypeTV);
		addAsMandetory(DoctorTypeTV, "Doctor Type:");
		
		TextView QualificationTV=(TextView)findViewById(R.id.QualificationTV);
//		addAsMandetory(QualificationTV, "Qualification:");
		
		TextView OutletClinicTv=(TextView)findViewById(R.id.OutletClinicTv);
		addAsMandetory(OutletClinicTv, "Outlet/Clinic:");
		
		
		

		initiateButtons(btnBack, R.id.btn_back);
		initiateButtons(btnHome, R.id.btn_home);


		if(getPreference("Group_Name").equalsIgnoreCase("SPO"))
			TerritoryParse();
		else
		{
			LinearLayout layTerritorySpinner = (LinearLayout)findViewById(R.id.layTerritorySpinner);
			layTerritorySpinner.setVisibility(View.GONE);
			ThanaParse();
		}


		DoctorTypeParse();
		

	}


	private void ViewInitializationAndAction() {
		// TODO Auto-generated method stub
		SpTerritoryName=(Spinner)findViewById(R.id.SpTerritoryName);
		spThanaName=(Spinner)findViewById(R.id.spThanaName);
		spMarketName=(Spinner)findViewById(R.id.spMarketName);
		spSex=(Spinner)findViewById(R.id.spSex);
		spQualification=(Spinner)findViewById(R.id.spQualification);
		spDoctorType=(Spinner)findViewById(R.id.spDoctorType);
		spOutlet=(Spinner)findViewById(R.id.spOutlet);
		spChamberType=(Spinner)findViewById(R.id.spChamberType);
		etDoctorName=(EditText)findViewById(R.id.etDoctorName);
		ClinicName=(EditText)findViewById(R.id.etClinic);


		btnAdd=(Button)findViewById(R.id.btnAdd);





		SpTerritoryName.setOnItemSelectedListener(new OnItemSelectedListener() {

			@Override
			public void onItemSelected(AdapterView<?> arg0, View arg1,
									   int arg2, long arg3) {
				// TODO Auto-generated method stub

				_TerritoryID = TerritoryID.get(arg2);
//				String name = TerritoryName.get(arg2);
				savePreference("territoryId", _TerritoryID);
				Log.e("","Territory_Id:  "+_TerritoryID);

				ThanaParse(_TerritoryID);
			}

			@Override
			public void onNothingSelected(AdapterView<?> arg0) {
				// TODO Auto-generated method stub

			}
		});



		spThanaName.setOnItemSelectedListener(new OnItemSelectedListener() {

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


		


		spMarketName.setOnItemSelectedListener(new OnItemSelectedListener() {

			@Override
			public void onItemSelected(AdapterView<?> arg0, View arg1,
					int arg2, long arg3) {
				// TODO Auto-generated method stub

				_MarketId = MarketID.get(arg2);
				_MarketName = MarketName.get(arg2);
				OutletParse(_MarketId);
				

			}

			@Override
			public void onNothingSelected(AdapterView<?> arg0) {
				// TODO Auto-generated method stub

			}
		});

		spDoctorType.setOnItemSelectedListener(new OnItemSelectedListener() {
			
			@Override
			public void onItemSelected(AdapterView<?> arg0, View arg1,
					int arg2, long arg3) {
				// TODO Auto-generated method stub
				
				_DoctorTypeID = DoctorTypeID.get(arg2);
				DoctorQualificationParse(_DoctorTypeID);
			
			}
			
			@Override
			public void onNothingSelected(AdapterView<?> arg0) {
				// TODO Auto-generated method stub
				
			}
		});
		
		spQualification.setOnItemSelectedListener(new OnItemSelectedListener() {
			
			@Override
			public void onItemSelected(AdapterView<?> arg0, View arg1,
					int arg2, long arg3) {
				// TODO Auto-generated method stub
				
				_DoctorQualificattionID = DoctorQualificattionID.get(arg2);
				
			}
			
			@Override
			public void onNothingSelected(AdapterView<?> arg0) {
				// TODO Auto-generated method stub
				
			}
		});
		

		//..........................Sex..........................................................
		list3.add("Select Gender");
		list3.add("Male");
		list3.add("Female");
		ArrayAdapter<String> dataAdapter3 = new ArrayAdapter<String>(this,
				R.layout.spinner_text, list3);
		dataAdapter3.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
		spSex.setAdapter(dataAdapter3);
		
		//........................................Chamber Type................................................................
//		listChamberType.add("Select Chamber");
		listChamberType.add("Select Outlet/Clinic");
		listChamberType.add("Outlet");
		listChamberType.add("Chamber/Clinic");
		
		
		ArrayAdapter<String> dataAdapter7 = new ArrayAdapter<String>(this,
				R.layout.spinner_text, listChamberType);
		dataAdapter7.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
		spChamberType.setAdapter(dataAdapter7);
		
		spChamberType.setOnItemSelectedListener(new OnItemSelectedListener() {

			@Override
			public void onItemSelected(AdapterView<?> arg0, View arg1,
					int arg2, long arg3) {
				// TODO Auto-generated method stub
				
				Log.e("----------------------","------------------------"+spChamberType.getSelectedItem().toString());
				
				ChamberId = ""+spChamberType.getSelectedItemId();

					if(spChamberType.getSelectedItem().toString().equals("Outlet"))
					{
						Log.e("******************","MarketId"+_MarketId);
						OutletParse(_MarketId);
						ClinicName.setVisibility(View.GONE);
						spOutlet.setVisibility(View.VISIBLE);
						ClinicName.setText("");
					}
					else if(spChamberType.getSelectedItem().toString().equals("Chamber/Clinic"))
					{
						ClinicName.setVisibility(View.VISIBLE);
						spOutlet.setVisibility(View.GONE);
						OutletId_ = "0";
					}
					else
					{
						ClinicName.setVisibility(View.GONE);
						spOutlet.setVisibility(View.GONE);
					}
					
				}

			@Override
			public void onNothingSelected(AdapterView<?> arg0) {
				// TODO Auto-generated method stub

			}
		});
		
		//.............................................outlet...........................................................
		/*listOutletId.add("Select Outlet");
		for(int i=0;i<arrayOutlet.size();i++)
		{
			HashMap<String, String> map=arrayOutlet.get(i);
			listOutletId.add(map.get("id"));
			listOutletName.add(map.get("name"));
		}

		ArrayAdapter<String> dataAdapter6 = new ArrayAdapter<String>(this,
				R.layout.spinner_text, listOutletName);
		dataAdapter6.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
		spOutlet.setAdapter(dataAdapter6);*/

		spOutlet.setOnItemSelectedListener(new OnItemSelectedListener() {

			@Override
			public void onItemSelected(AdapterView<?> arg0, View arg1,
					int arg2, long arg3) {
				// TODO Auto-generated method stub

				OutletId_ = OutletID.get(arg2);
				OutletName_ = OutletName.get(arg2);
				

			}

			@Override
			public void onNothingSelected(AdapterView<?> arg0) {
				// TODO Auto-generated method stub

			}
		});

		//............................................................................................................

		btnAdd.setOnClickListener(new OnClickListener() {

			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub

				/*Log.e("", "GGGGGGGGGGGGGGGGGGGGGGGg"+_MarketId);
				Log.e("", "GGGGGGGGGGGGGGGGGGGGGGGg"+_MarketName);*/
				
				DateFormat dateFormat = new SimpleDateFormat("HHmmss");
				Calendar cal = Calendar.getInstance();
				
				String doctor_id ="D"+OutletId_+getPreference("SO")+dateFormat.format(cal.getTime());
				
				Log.e("HHHHHHHHHHHHHHHHHH", "ThanaId " +ThanaId);
				Log.e("HHHHHHHHHHHHHHHHHH", "_MarketId " +_MarketId);
				Log.e("HHHHHHHHHHHHHHHHHH", "DoctorName " + etDoctorName.getText().toString());
				Log.e("HHHHHHHHHHHHHHHHHH", "Sex " +spSex.getSelectedItem().toString());
				Log.e("HHHHHHHHHHHHHHHHHH", "DoctorType " +_DoctorTypeID);
				Log.e("HHHHHHHHHHHHHHHHHH", "DoctorQualificattion  " +_DoctorQualificattionID);
				Log.e("HHHHHHHHHHHHHHHHHH", "ChamberId " +ChamberId);
				Log.e("HHHHHHHHHHHHHHHHHH", "OutletId:" +OutletId_);
				Log.e("HHHHHHHHHHHHHHHHHH", "ClinicName" +ClinicName.getText().toString());

				
		    
				
				if(CheckValidation())
				{

					HashMap<String,String> map1= new HashMap<String,String>();
					map1.put("so_id",getPreference("SO"));
					map1.put("doctor_id", doctor_id);

					if(getPreference("Group_Name").equalsIgnoreCase("SPO"))
						map1.put("territory_id", _TerritoryID);
					else
						map1.put("territory_id", db.SingleTerritoryId("1"));


					map1.put("thana_id", ThanaId);
					map1.put("market_id", _MarketId);
					map1.put("outlet_id", OutletId_);
					map1.put("doctor_name", etDoctorName.getText().toString());
					map1.put("sex", spSex.getSelectedItem().toString());
					map1.put("doctor_type_id", _DoctorTypeID);
					map1.put("qualification_id", _DoctorQualificattionID);
					map1.put("clinic_name", ClinicName.getText().toString());
					map1.put("is_active", "1");
					map1.put("isPushed", "0");
//					map1.put("updated_at", "0");
					db.InsertTable(map1, "doctor_registration");
					
					Toast.makeText(getApplicationContext(), "Successfully Added!", Toast.LENGTH_LONG).show();
					Intent idn = new Intent(DoctorRegistration.this, Docor_Regi_History_List.class);
					startActivity(idn);
					finish();				
					
				}
			}
		});
	}


	public boolean	CheckValidation()
	{

		if(getPreference("Group_Name").equalsIgnoreCase("SPO"))
		{
			if(spChamberType.getSelectedItem().toString().equals("Outlet"))
			{
				if(etDoctorName.getText().toString().length()<=0
					||spDoctorType.getSelectedItemPosition()==0
					||SpTerritoryName.getSelectedItemPosition()==0
						||spMarketName.getSelectedItemPosition()==0
						||spSex.getSelectedItemPosition()==0
						||spThanaName.getSelectedItemPosition()==0
						||spChamberType.getSelectedItemPosition()==0
						||spOutlet.getSelectedItemPosition()==0)
				{
					Toast.makeText(getApplicationContext(), "Check input feilds!", Toast.LENGTH_LONG).show();
					return false;
				}
			}

			else
			{
				if(etDoctorName.getText().toString().length()<=0||spDoctorType.getSelectedItemPosition()==0
						||spMarketName.getSelectedItemPosition()==0
						||SpTerritoryName.getSelectedItemPosition()==0
						||spSex.getSelectedItemPosition()==0
						||spThanaName.getSelectedItemPosition()==0
						||spChamberType.getSelectedItemPosition()==0
						||ClinicName.getText().toString().length()<=0)
				{
					Toast.makeText(getApplicationContext(), "Check input feilds!", Toast.LENGTH_LONG).show();
					return false;
				}
			}



			return true;
		}
		else
		{
			if(spChamberType.getSelectedItem().toString().equals("Outlet"))
			{
				if(etDoctorName.getText().toString().length()<=0
					||spDoctorType.getSelectedItemPosition()==0
						||spMarketName.getSelectedItemPosition()==0
						||spSex.getSelectedItemPosition()==0
						||spThanaName.getSelectedItemPosition()==0
						||spChamberType.getSelectedItemPosition()==0
						||spOutlet.getSelectedItemPosition()==0)
				{
					Toast.makeText(getApplicationContext(), "Check input feilds!", Toast.LENGTH_LONG).show();
					return false;
				}
			}

			else
			{
				if(etDoctorName.getText().toString().length()<=0||spDoctorType.getSelectedItemPosition()==0
						||spMarketName.getSelectedItemPosition()==0
						||spSex.getSelectedItemPosition()==0
						||spThanaName.getSelectedItemPosition()==0
						||spChamberType.getSelectedItemPosition()==0
						||ClinicName.getText().toString().length()<=0)
				{
					Toast.makeText(getApplicationContext(), "Check input feilds!", Toast.LENGTH_LONG).show();
					return false;
				}
			}



			return true;
		}


	}

	@Override
	public boolean onKeyDown(int keyCode, KeyEvent event) {
		// TODO Auto-generated method stub
		if(keyCode==KeyEvent.KEYCODE_BACK)
		{
			Intent idd = new Intent(DoctorRegistration.this, Doctor_Visit.class);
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

			Intent idd = new Intent(DoctorRegistration.this, Doctor_Visit.class);
			startActivity(idd);
			finish();
		}

		else if(v.getId()==R.id.btn_home){ 
			Intent intent = new Intent(DoctorRegistration.this, MainActivity.class);
			startActivity(intent);
			finish();  
		}

	}


	private void TerritoryParse()
	{
		TerritoryID.clear();
		TerritoryName.clear();
		TerritoryID.add("0");
		TerritoryName.add("Select Territory");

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

			ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(DoctorRegistration.this,R.layout.spinner_text, TerritoryName);
			dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
			SpTerritoryName.setAdapter(dataAdapter);

			/*Log.e("Territory ID", getPreference("territoryId"));
//			Log.e("Thana",ThanaName.toString());
			if(!getPreference("territoryId").equalsIgnoreCase("NO PREFERENCE")&&!getPreference("territoryId").equalsIgnoreCase(""))
			{
				int SelectedPos=TerritoryID.indexOf(getPreference("territoryId"));
				Log.e("Territory POS:", ".........."+SelectedPos);
				SpTerritoryName.setSelection(SelectedPos);
			}*/


		}

	}

	private void ThanaParse(String _Territory_Id)
	{
		listThanaId.clear();
		listThanaName.clear();
		listThanaId.add("0");
		listThanaName.add("Select Thana");
		Cursor c2 = db.rawQuery("SELECT * FROM thana_territory where territory_id='"+_Territory_Id+"'");
		if (c2 != null) {
			if (c2.moveToFirst()) {
				do {

					String ThanaId = c2.getString(c2.getColumnIndex("thana_id"));

					Cursor c = db.rawQuery("SELECT * FROM thana where thana_id='"+ThanaId+"'");
					if (c != null) {
						if (c.moveToFirst()) {
							do {

								String Thana_Id = c2.getString(c2.getColumnIndex("thana_id"));
								String Thana_Name = c.getString(c.getColumnIndex("thana_name"));

								listThanaId.add(Thana_Id);
								listThanaName.add(Thana_Name);

							} while (c.moveToNext());
						}
					}


				} while (c2.moveToNext());
			}

			ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(DoctorRegistration.this,R.layout.spinner_text, listThanaName);
			dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
			spThanaName.setAdapter(dataAdapter);

		/*	Log.e("THANA ID", getPreference("ThanaID"));
			Log.e("Thana",ThanaName.toString());
			if(!getPreference("thanaID").equalsIgnoreCase("NO PREFERENCE")&&!getPreference("thanaID").equalsIgnoreCase(""))
			{
				int SelectedPos=listThanaId.indexOf(getPreference("thanaID"));
				Log.e("thana POS:", ".........."+SelectedPos);
				spThanaName.setSelection(SelectedPos);
			}*/


		}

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
			
			ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(DoctorRegistration.this,R.layout.spinner_text, listThanaName);
			dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
			spThanaName.setAdapter(dataAdapter);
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
			
			ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(DoctorRegistration.this,R.layout.spinner_text, MarketName);
			dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
			spMarketName.setAdapter(dataAdapter);
		}
	}
		
	private void DoctorTypeParse()
		{
			DoctorTypeID.clear();
			DoctorTypeName.clear();
			DoctorTypeID.add("0");
			DoctorTypeName.add("Select Doctor Type");
			Cursor c = db.rawQuery("SELECT * FROM doctor_type");
			if (c != null) {
				if (c.moveToFirst()) {
					do {
						
						String _Id = c.getString(c.getColumnIndex("doctor_type_id"));
						String type = c.getString(c.getColumnIndex("type_name"));
						
						DoctorTypeID.add(_Id);
						DoctorTypeName.add(type);
						
					} while (c.moveToNext());
				}
				
				ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(DoctorRegistration.this,R.layout.spinner_text, DoctorTypeName);
				dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
				spDoctorType.setAdapter(dataAdapter);
			}
			
	}
		
		private void DoctorQualificationParse(String type)
		{
			DoctorQualificattionID.clear();
			DoctorQualificattionName.clear();
			DoctorQualificattionID.add("0");
			DoctorQualificattionName.add("Qualification");
			
			
			Log.e("Doctor type", type);
			Cursor c;
			if(type.equalsIgnoreCase("0"))
			 c = db.rawQuery("SELECT * FROM doctor_qualification");
			else
				c = db.rawQuery("SELECT * FROM doctor_qualification WHERE doctor_type_id="+type);
	
			Log.e("", "Doctor Qualification query Count: "+c.getCount());
			
			if (c != null) {
				if (c.moveToFirst()) {
					do {
						
						String _Id = c.getString(c.getColumnIndex("qualification_id"));
						String name = c.getString(c.getColumnIndex("qualification_name"));
						
						DoctorQualificattionID.add(_Id);
						DoctorQualificattionName.add(name);
						
					} while (c.moveToNext());
				}
				
				ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(DoctorRegistration.this,R.layout.spinner_text, DoctorQualificattionName);
				dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
				spQualification.setAdapter(dataAdapter);
			}
			
		}
	
		
		
private void OutletParse(String MarketId)
	{
		OutletID.clear();
		OutletName.clear();
		OutletID.add("0");
		OutletName.add("Select Outlet");
		Cursor c = db.rawQuery("SELECT * FROM outlets where market_id = '"+MarketId+"' and isDeactivated!='1'");
		if (c != null) {
			if (c.moveToFirst()) {
				do {
					
					String outlet_id = c.getString(c.getColumnIndex("outlet_id"));
					String outlet_name = c.getString(c.getColumnIndex("outlet_name"));
					
					OutletID.add(outlet_id);
					OutletName.add(outlet_name);
					
				} while (c.moveToNext());
			}
			
			ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(DoctorRegistration.this,R.layout.spinner_text, OutletName);
			dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
			spOutlet.setAdapter(dataAdapter);
		}
		
	}
	

}
