package com.arena.smc.sales;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Random;

import com.arena.smc.util.ParentActivity;
import com.arena.smc.util.TempData;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.location.LocationManager;
import android.os.Bundle;
import android.text.Layout;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.Window;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.Checkable;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.AdapterView.OnItemSelectedListener;
import android.widget.LinearLayout.LayoutParams;

public class EditOutletActivity extends ParentActivity implements OnClickListener{
	
	private Button btnBack, btnHome;
	TextView HeaderTitleTv, CodeNoTv;
	
	Button OutletSubmitBtn;
	Spinner ThanaSp, MarketSp, OutletCategorySp,NGOInsSp,NGOInsNameSp, TerritorySp;
	EditText OutletNameEd,OwnerNameEd, InchargeNameEd,MobileEd,AddressEd,TelephoneEd;
	CheckBox NGO_INsChk;


	ArrayList<String> TerritoryID=new ArrayList<String>();
	ArrayList<String> TerritoryName=new ArrayList<String>();
	String _TerritoryID;
	
	
	ArrayList<String> ThanaID=new ArrayList<String>();
	ArrayList<String> ThanaName=new ArrayList<String>();
	String _ThanaID;

	
	ArrayList<String> MarketID=new ArrayList<String>();
	ArrayList<String> MarketName=new ArrayList<String>();
	String _MarketID;
	
	
	ArrayList<String> OutletCategoryID=new ArrayList<String>();
	ArrayList<String> OutletCategoryName=new ArrayList<String>();
	String _OutletCategoryID;
	
	
	ArrayList<String> NGOInsID=new ArrayList<String>();
	ArrayList<String> NGOInsName=new ArrayList<String>();
	String _NGOInsID;
	
	
	ArrayList<String> NGOInsNameID=new ArrayList<String>();
	ArrayList<String> NGOInsNameName=new ArrayList<String>();
	String _NGOInsNameID;
	
	int selectedId;

	CheckBox OutletDeativationChk;
	String isCheckedValue = "";
	
	String PathNAME;
	String Outlet_Type_Id, NGO_Type_Id;
	  private RadioGroup radioGroup;
	  private RadioButton radioSeleted;

	String SelectedRadio="";
	LinearLayout layMarketSpinner11;
	
	DatabaseHandler db1;
	HashMap<String,String> editMap=new HashMap<String, String>();
	
	ArrayList<HashMap<String,String>> insList= new ArrayList<HashMap<String,String>>();
	ArrayList<String> ngo=new ArrayList<String>();
	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		requestWindowFeature(Window.FEATURE_NO_TITLE);
		setContentView(R.layout.so_new_outlet);
		db1=new DatabaseHandler(this);
		TextView txtUser=(TextView)findViewById(R.id.txtUser);
		txtUser.setText(getPreference("UserName"));
		
		
		TextView txtOutletName=(TextView)findViewById(R.id.txtOutletName);
        addAsMandetory(txtOutletName,"Outlet Name:");
		/*TextView txtMobileNo=(TextView)findViewById(R.id.txtMobileNo);
        addAsMandetory(txtMobileNo,"Mobile:");*/
		TextView txtThanaName=(TextView)findViewById(R.id.txtThanaName);
        addAsMandetory(txtThanaName,"Thana Name:");
		TextView txtMarketName=(TextView)findViewById(R.id.txtMarketName);
        addAsMandetory(txtMarketName,"Market Name:");
		TextView txtOutletType=(TextView)findViewById(R.id.txtOutletType); 
        addAsMandetory(txtOutletType,"Outlet Type:");
      
        HeaderTitleTv = (TextView)findViewById(R.id.txtTitleName);
		CodeNoTv = (TextView)findViewById(R.id.txtSOCode);
		HeaderTitleTv.setText("Outlet Edit");
		CodeNoTv.setText(getPreference("SO"));
		
		initiateButtons(btnBack, R.id.btn_back);
		initiateButtons(btnHome, R.id.btn_home); 

		DisplayMetrics dm = new DisplayMetrics();
		getWindowManager().getDefaultDisplay().getMetrics(dm);
		int width=dm.widthPixels/15;


		TerritorySp = (Spinner)findViewById(R.id.spTerritoryName);
		ThanaSp = (Spinner)findViewById(R.id.spThana);
		MarketSp = (Spinner)findViewById(R.id.spMarketName);
		OutletCategorySp = (Spinner)findViewById(R.id.spOutletCategory);
		NGOInsSp = (Spinner)findViewById(R.id.spNGOIns);
		NGOInsNameSp = (Spinner)findViewById(R.id.spNGOInsName);
		
		
		
		OutletNameEd = (EditText)findViewById(R.id.OutletNameEd);
		OwnerNameEd = (EditText)findViewById(R.id.OwnerNameEd);
		InchargeNameEd = (EditText)findViewById(R.id.InchargeNameEd);
		MobileEd = (EditText)findViewById(R.id.MobileEd);
		AddressEd = (EditText)findViewById(R.id.AddressEd);
		
		NGO_INsChk = (CheckBox)findViewById(R.id.chkIns);
		OutletSubmitBtn = (Button)findViewById(R.id.OutletSubmitBtn);

		OutletDeativationChk = (CheckBox)findViewById(R.id.OutletDeativationChk);
		OutletDeativationChk.setVisibility(View.VISIBLE);
		
		 EditInformation();

		
		layMarketSpinner11=(LinearLayout)findViewById(R.id.layMarketSpinner11);
		layMarketSpinner11.setVisibility(View.GONE);

		radioGroup=(RadioGroup)findViewById(R.id.radioGroup);
		radioGroup.setOnClickListener(new OnClickListener() {

			@Override
			public void onClick(View v) {
				 selectedId = radioGroup.getCheckedRadioButtonId();
				radioSeleted = (RadioButton) findViewById(selectedId);

				SelectedRadio=radioSeleted.getText().toString();
				Log.e("SelectedRadio", SelectedRadio);

			}

		});	
	
		if(editMap.get("isNgo").equalsIgnoreCase("1"))
		{
		     NGO_INsChk.setChecked(true);
		     layMarketSpinner11.setVisibility(View.VISIBLE);
		}
	

		
		ScrollView layout = (ScrollView)findViewById(R.id.layoutBgScrollView);
		LayoutParams params = new LayoutParams(LayoutParams.MATCH_PARENT,LayoutParams.MATCH_PARENT);            
		params.setMargins(width, 0, width, 0); 
		layout.setLayoutParams(params);
		
		
//		ThanaParse();
		if(getPreference("Group_Name").equalsIgnoreCase("SPO"))
			TerritoryParse();
		else
		{
			LinearLayout layTerritorySpinner = (LinearLayout)findViewById(R.id.layTerritorySpinner);
			layTerritorySpinner.setVisibility(View.GONE);
			ThanaParse();
		}


		String query="SELECT ngo_id,ngo_name FROM ngo ORDER BY ngo_name";
		
		Cursor c=db1.rawQuery(query);
		Log.e("NGO_COUNT:", ""+c.getCount());
		if(c!=null)
		{
			if(c.moveToFirst())
			{
				do{
					HashMap<String,String> map=new HashMap<String,String>();
					map.put("name", c.getString(1));
					map.put("id", c.getString(0));
					ngo.add(c.getString(1));
					NGOInsNameID.add(c.getString(0));
					insList.add(map);
				}while(c.moveToNext());
			}
		}
		
		
		
		
		ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(EditOutletActivity.this,R.layout.spinner_text, ngo);
		dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
		NGOInsNameSp.setAdapter(dataAdapter);
		  int SelectedPos=NGOInsNameID.indexOf(editMap.get("ngo_ins_id"));

		  if(!ngo.isEmpty()) {
			  NGOInsNameSp.setSelection(SelectedPos);
		  }







		TerritorySp.setOnItemSelectedListener(new OnItemSelectedListener() {

			@Override
			public void onItemSelected(AdapterView<?> arg0, View arg1,
									   int arg2, long arg3) {
				// TODO Auto-generated method stub

				_TerritoryID = TerritoryID.get(arg2);
				String name = TerritoryName.get(arg2);
				savePreference("territoryId", _TerritoryID);
				ThanaParse(_TerritoryID);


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
				MarketParse(_ThanaID);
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
		
		MarketSp.setOnItemSelectedListener(new OnItemSelectedListener() {
			
			@Override
			public void onItemSelected(AdapterView<?> arg0, View arg1,
					int arg2, long arg3) {
				// TODO Auto-generated method stub
				
				 _MarketID = MarketID.get(arg2);
				String Market_name = MarketName.get(arg2);

				OutletCategoriesTableParse();
				Log.e("****************", "&&&&&&&&&&&&&&&&&&&&&&_Market  "+_MarketID+"     "+Market_name);
				
				
				if(!_MarketID.equals("00"))
				{
					
				}
				
			}
			
			@Override
			public void onNothingSelected(AdapterView<?> arg0) {
				// TODO Auto-generated method stub
				
			}
		});
		
		OutletCategorySp.setOnItemSelectedListener(new OnItemSelectedListener() {
			
			@Override
			public void onItemSelected(AdapterView<?> arg0, View arg1,
					int arg2, long arg3) {
				// TODO Auto-generated method stub
				
				 _OutletCategoryID = OutletCategoryID.get(arg2);
				 String _OutletCategoryName = OutletCategoryName.get(arg2);

			
				Log.e("****************", "&&&&&&&&&&&&&&&&&&&&&& OutletCategoryName  "+_OutletCategoryID+"     "+_OutletCategoryName);

				if (_OutletCategoryName.equals("NGO")){
					NGO_INsChk.setVisibility(View.VISIBLE);
				}
				else {
					NGO_INsChk.setVisibility(View.GONE);
				}

				if(_OutletCategoryName.equals("Pharma"))
					Outlet_Type_Id = "1";
				else
					Outlet_Type_Id = "0";
				
			}
			
			@Override
			public void onNothingSelected(AdapterView<?> arg0) {
				// TODO Auto-generated method stub
				
			}
		});
		

		
		NGO_INsChk.setOnClickListener(new OnClickListener() {
			
			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub
				Log.e("gggggggggggg", "GGGGGGGGGGGGGGGGG"+NGO_INsChk.getText().toString());
				Log.e("gggggggggggg", "gffffffffffffffff"+NGO_INsChk.isChecked());
//				ServiceBsProvideID="";
				String x = ""+NGO_INsChk.isChecked();
				
				if (x.equals("true")) 
				
				{
					
					layMarketSpinner11.setVisibility(View.VISIBLE);
				
				
				}
				else
				{
					
					
					layMarketSpinner11.setVisibility(View.GONE);

					
				}
			}
		});



		OutletDeativationChk.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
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
		
		OutletSubmitBtn.setOnClickListener(new OnClickListener() {
			
			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub
				if(CheckInputValidation())
				{
					/*if(MobileNoValidation())
					{*/
			            final LocationManager manager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);
			            if (!manager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
			                buildAlertMessageNoGps();
			            }
			            else
						{
					DateFormat dateFormat = new SimpleDateFormat("MMddHHmmss");
					Calendar cal = Calendar.getInstance();
					
					
				
					
					String lat=""+new GPSTracker(getApplicationContext()).getLatitude();
					String lng=""+new GPSTracker(getApplicationContext()).getLongitude();
				
					
					
					HashMap<String,String> map=new HashMap<String,String>();
					map.put("outlet_id", TempData.editOutletID);
					map.put("so_id", getPreference("SO"));
					if(getPreference("Group_Name").equalsIgnoreCase("SPO"))
						map.put("territory_id", _TerritoryID);
					else
						map.put("territory_id", db1.SingleTerritoryId("1"));

					map.put("thana_id", _ThanaID);
					map.put("market_id", _MarketID);
					map.put("outlet_category_id", _OutletCategoryID);
					if(NGO_INsChk.isChecked()) {
						//Log.e("valueofspinner",insList.get(NGOInsNameSp.getSelectedItemPosition()).get("id"));
						int pos = NGOInsNameSp.getSelectedItemPosition();

						if (pos>=0)
						map.put("ngo_ins_id", insList.get(NGOInsNameSp.getSelectedItemPosition()).get("id"));
						else {
							Toast.makeText(EditOutletActivity.this, "NO NGO name Selected", Toast.LENGTH_LONG).show();
							return;
						}
					}else
						map.put("ngo_ins_id", "");
					
					map.put("project_id", "");
					map.put("outlet_name", OutletNameEd.getText().toString().replace("'",""));
					
					String incharge_name = InchargeNameEd.getText().toString();
					String owner_name = OwnerNameEd.getText().toString();
					String address = AddressEd.getText().toString().replace("'","");
					
					if(incharge_name.equalsIgnoreCase(""))
						incharge_name = " ";
						
					if(owner_name.equalsIgnoreCase(""))
						owner_name = " ";	
					
					if(address.equalsIgnoreCase(""))
						address = " ";	
					
					map.put("incharge_name", incharge_name);
					map.put("owner_name", owner_name);
					map.put("mobile",MobileEd.getText().toString() );
					map.put("address", address);
					map.put("outlet_code", "");
					int selectedRadioButtonID1 = radioGroup.getCheckedRadioButtonId();
					if(selectedRadioButtonID1==R.id.rbPharma)
						map.put("pharma_type","1" );
					else
						map.put("pharma_type","0" );
				
					if(NGO_INsChk.isChecked())
					map.put("isNgo", "1");
					else
					map.put("isNgo", "0");
					map.put("isPushed", "0");
					map.put("isDeactivated", isCheckedValue);
					
					map.put("isUpdated", "0");
					map.put("updated_at", getCurrentDateTime24());


					db1.UpdateClaim(map, "outlets", "outlet_id", TempData.editOutletID);
					Toast.makeText(EditOutletActivity.this, "Outlet edit done Successfully", Toast.LENGTH_LONG).show();
						Intent idd = new Intent(EditOutletActivity.this, OutletListActivity.class);
						startActivity(idd);
						finish();
					
				}


				
//				}
					
			}	
				
			}
		});
	
	
	
	}
	
	public void EditInformation()
	{
		
		Cursor c1=db1.rawQuery("SELECT * FROM outlets where outlet_id='"+TempData.editOutletID+"'");
		if(c1.getCount()>0)
		{
			 if(c1.moveToFirst())
			 {
				 do{
					 editMap.put("outlet_name", c1.getString(c1.getColumnIndex("outlet_name")));
					 editMap.put("incharge_name", c1.getString(c1.getColumnIndex("incharge_name")));
					 editMap.put("owner_name", c1.getString(c1.getColumnIndex("owner_name")));
					 editMap.put("mobile", c1.getString(c1.getColumnIndex("mobile")));
					 editMap.put("address", c1.getString(c1.getColumnIndex("address")));
					 editMap.put("pharma_type", c1.getString(c1.getColumnIndex("pharma_type")));
					 editMap.put("isNgo", c1.getString(c1.getColumnIndex("isNgo")));
					 editMap.put("outlet_category_id", c1.getString(c1.getColumnIndex("outlet_category_id")));
					 editMap.put("ngo_ins_id", c1.getString(c1.getColumnIndex("ngo_ins_id")));
					 editMap.put("thana_id", c1.getString(c1.getColumnIndex("thana_id")));
					 editMap.put("territory_id", c1.getString(c1.getColumnIndex("territory_id")));
					 editMap.put("market_id", c1.getString(c1.getColumnIndex("market_id")));
					 editMap.put("isDeactivated", c1.getString(c1.getColumnIndex("isDeactivated")));

				 }while(c1.moveToNext());
			 }
		}
		OutletNameEd.setText(editMap.get("outlet_name"));
		InchargeNameEd.setText(editMap.get("incharge_name"));
		OwnerNameEd.setText(editMap.get("owner_name"));
		MobileEd.setText(editMap.get("mobile"));
		AddressEd.setText(editMap.get("address"));

		if(editMap.get("isDeactivated").equalsIgnoreCase("0"))
		{
			OutletDeativationChk.setChecked(true);
			isCheckedValue = "0";
		}
		else {
			OutletDeativationChk.setChecked(false);
			isCheckedValue = "1";
		}

		
        if(editMap.get("pharma_type").equalsIgnoreCase("1"))
        {
        	RadioButton rb=(RadioButton)findViewById(R.id.rbPharma);
        	rb.setChecked(true);
        }
        else
        {
           	RadioButton rb=(RadioButton)findViewById(R.id.rbNonPharma);
        	rb.setChecked(true);
 

        }
	}



	private void TerritoryParse()
	{

		Cursor c = db1.rawQuery("SELECT * FROM territory");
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

			ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(EditOutletActivity.this,R.layout.spinner_text, TerritoryName);
			dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
			TerritorySp.setAdapter(dataAdapter);

			int SelectedPos=TerritoryID.indexOf(editMap.get("territory_id"));
			Log.e("Territory POS:", ".........."+SelectedPos);
			TerritorySp.setSelection(SelectedPos);

			/*Log.e("Territory ID", getPreference("territoryId"));
//			Log.e("Thana",ThanaName.toString());
			if(!getPreference("territoryId").equalsIgnoreCase("NO PREFERENCE")&&!getPreference("territoryId").equalsIgnoreCase(""))
			{
				int SelectedPos=TerritoryID.indexOf(getPreference("territoryId"));
				Log.e("Territory POS:", ".........."+SelectedPos);
				TerritorySp.setSelection(SelectedPos);
			}*/


		}

	}

	private void ThanaParse(String _Territory_Id)
	{
		ThanaID.clear();
		ThanaName.clear();
		Cursor c2 = db1.rawQuery("SELECT * FROM thana_territory where territory_id='"+_Territory_Id+"'");
		if (c2 != null) {
			if (c2.moveToFirst()) {
				do {

					String ThanaId = c2.getString(c2.getColumnIndex("thana_id"));
//					String Thana_Name = c.getString(c.getColumnIndex("thana_name"));
					Cursor c = db1.rawQuery("SELECT * FROM thana where thana_id='"+ThanaId+"'");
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

			ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(EditOutletActivity.this,R.layout.spinner_text, ThanaName);
			dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
			ThanaSp.setAdapter(dataAdapter);

			int SelectedPos=ThanaID.indexOf(editMap.get("thana_id"));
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



	private void ThanaParse()
	{
		
		Cursor c = db1.rawQuery("SELECT * FROM thana");
		if (c != null) {
			if (c.moveToFirst()) {
				do {

					String Thana_Id = c.getString(c.getColumnIndex("thana_id"));
					String Thana_Name = c.getString(c.getColumnIndex("thana_name"));
									
					ThanaID.add(Thana_Id);
					ThanaName.add(Thana_Name);

				} while (c.moveToNext());
			}
			
			ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(EditOutletActivity.this,R.layout.spinner_text, ThanaName);
			dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
			ThanaSp.setAdapter(dataAdapter);

			int SelectedPos=ThanaID.indexOf(editMap.get("thana_id"));
			Log.e("Thana POS:", ".........."+SelectedPos);
			ThanaSp.setSelection(SelectedPos);
			  
				   /*int SelectedPos=ThanaID.indexOf(editMap.get("thana_id"));
				   ThanaSp.setSelection(SelectedPos);*/
			
			/*if(!getPreference("ThanaID_Edit").equalsIgnoreCase("NO PREFERENCE")&&!getPreference("ThanaID_Edit").equalsIgnoreCase(""))
		    {
			   int SelectedPos=ThanaID.indexOf(getPreference("ThanaID_Edit"));
//			   Log.e("MARKET POS:", ".........."+SelectedPos);
			   ThanaSp.setSelection(SelectedPos);
		    }*/
			    

			
		}
		
	}
	
	private void MarketParse(String Thana_ID)
	{
		MarketID.clear();
		MarketName.clear();
		
		MarketID.add("00");
		MarketName.add("Select Market");
		
		Cursor c = db1.rawQuery("SELECT * FROM markets where thana_id="+"'"+Thana_ID+"' and isDeactivated!='1'");
		if (c != null) {
			if (c.moveToFirst()) {
				do {
					
					String Market_Id = c.getString(c.getColumnIndex("market_id"));
					String Market_Name = c.getString(c.getColumnIndex("market_name"));
					
					MarketID.add(Market_Id);
					MarketName.add(Market_Name);
					
				} while (c.moveToNext());
			}
			
			ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(EditOutletActivity.this,R.layout.spinner_text, MarketName);
			dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
			MarketSp.setAdapter(dataAdapter);

			int SelectedPos=MarketID.indexOf(editMap.get("market_id"));
			Log.e("Market POS:", ".........."+SelectedPos);
			MarketSp.setSelection(SelectedPos);
			
				 /*  int SelectedPos=MarketID.indexOf(editMap.get("market_id"));
				   MarketSp.setSelection(SelectedPos);*/
			
			 /*if(!getPreference("MarketID_Edit").equalsIgnoreCase("NO PREFERENCE")&&!getPreference("MarketID_Edit").equalsIgnoreCase(""))
			    {
				   int SelectedPos=MarketID.indexOf(getPreference("MarketID_Edit"));
//				   Log.e("MARKET POS:", ".........."+SelectedPos);
				   MarketSp.setSelection(SelectedPos);
			    }*/
			    

		}
		
	}
	
	private void OutletCategoriesTableParse()
	{
		OutletCategoryID.clear();
		OutletCategoryName.clear();
		
		OutletCategoryID.add("00");
		OutletCategoryName.add("Select Outlet Category");
		
		Cursor c = db1.rawQuery("SELECT * FROM outlet_categories");
		if (c != null) {
			if (c.moveToFirst()) {
				do {
					
					String outlet_category_id = c.getString(c.getColumnIndex("outlet_category_id"));
					String outlet_category_name = c.getString(c.getColumnIndex("outlet_category_name"));
					
					OutletCategoryID.add(outlet_category_id);
					OutletCategoryName.add(outlet_category_name);
					
				} while (c.moveToNext());
			}
			
			ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(EditOutletActivity.this,R.layout.spinner_text, OutletCategoryName);
			dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
			OutletCategorySp.setAdapter(dataAdapter);
			
			   int SelectedPos=OutletCategoryID.indexOf(editMap.get("outlet_category_id"));
			   OutletCategorySp.setSelection(SelectedPos);
		    

		}
		
	}
	
	
	
	private void NGO_Ins_TableParse()
	{
		NGOInsID.clear();
		NGOInsName.clear();
		
		NGOInsID.add("0");
		NGOInsName.add("Select NGO/Ins");
		
		Cursor c = db1.rawQuery("SELECT * FROM ngo");
		if (c != null) {
			if (c.moveToFirst()) {
				do {
					
					String ngo_ins_id = c.getString(c.getColumnIndex("ngo_id"));
					String ngo_ins_name = c.getString(c.getColumnIndex("ngo_name"));
					
					NGOInsID.add(ngo_ins_id);
					NGOInsName.add(ngo_ins_name);
					
				} while (c.moveToNext());
			}
			
			ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(EditOutletActivity.this,R.layout.spinner_text, NGOInsName);
			dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
			NGOInsSp.setAdapter(dataAdapter);
			
			   int SelectedPos=NGOInsID.indexOf(editMap.get("ngo_ins_id"));
			   OutletCategorySp.setSelection(SelectedPos);

		}
		
	}
	
	
	private void NGO_Ins_NameTableParse()
	{
		
		NGOInsNameID.clear();
		NGOInsNameName.clear();
		
		NGOInsNameID.add("0");
		NGOInsNameName.add("Select NGO/Ins Name");
		
		Cursor c = db1.rawQuery("SELECT * FROM ngo");
		if (c != null) {
			if (c.moveToFirst()) {
				do {
					
					String ngo_ins_name_id = c.getString(c.getColumnIndex("ngo_id"));
					String ngo_ins_name_name = c.getString(c.getColumnIndex("ngo_name"));
					
					NGOInsNameID.add(ngo_ins_name_id);
					NGOInsNameName.add(ngo_ins_name_name);
					
				} while (c.moveToNext());
			}
			
			ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(EditOutletActivity.this,R.layout.spinner_text, NGOInsNameName);
			dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
			NGOInsNameSp.setAdapter(dataAdapter);
		}
		
	}
	
	
	
	public Boolean CheckInputValidation()
	{
		
		if(MarketSp.getSelectedItem().toString().equals("Select Market"))
		{
			Toast.makeText(getApplicationContext(), "Select Market", Toast.LENGTH_LONG).show();
			return false;
		}
		
		
		if(OutletCategorySp.getSelectedItem().toString().equals("Select Outlet Category"))
		{
			Toast.makeText(getApplicationContext(), "Select Outlet Category", Toast.LENGTH_LONG).show();
			return false;
		}
		 if(OutletNameEd.getText().toString().length()<=0)
		 {
		  Toast.makeText(getApplicationContext(), "Enter Outlet Name!", Toast.LENGTH_LONG).show();
		  return false;
		 }
		
	return true;
		
	}
	
public Boolean MobileNoValidation()
{
	if(MobileEd.getText().toString().length()==11 )
	{
	   if(	!MobileEd.getText().toString().substring(0, 2).equalsIgnoreCase("01"))
		{
			Toast.makeText(getApplicationContext(), "Enter Correct Mobile Number!", Toast.LENGTH_LONG).show();
			return false;
		}
	}
	else
	{	Toast.makeText(getApplicationContext(), "Enter Correct Mobile Number!", Toast.LENGTH_LONG).show();
		return false;
	}
	
	
	return true;
	

}
	
	
	@Override
	public boolean onKeyDown(int keyCode, KeyEvent event) {
		// TODO Auto-generated method stub
		if(keyCode==KeyEvent.KEYCODE_BACK)
		{
			
				Intent idd = new Intent(EditOutletActivity.this, OutletListActivity.class);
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

			
			Intent idd = new Intent(EditOutletActivity.this, OutletListActivity.class);
			startActivity(idd);
			finish();

		}

		else if(v.getId()==R.id.btn_home){ 
			Intent intent = new Intent(EditOutletActivity.this, MainActivity.class);
			startActivity(intent);
			finish();  
		}

	}

	
	
}
