package com.arena.smc.sales;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;

import android.app.AlertDialog;
import android.content.DialogInterface;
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
import android.widget.ListView;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.AdapterView.OnItemSelectedListener;
import android.widget.LinearLayout.LayoutParams;

import com.arena.smc.adaper.DoctorAddProductItemAdaper;
import com.arena.smc.adaper.Doctor_Item_Add_ShowAdaper;
import com.arena.smc.adaper.Doctor_Item_Add_ShowAdaper2;
import com.arena.smc.util.ParentActivity;
import com.arena.smc.util.TempData;

public class Doctor_Visit_Add extends ParentActivity implements OnClickListener{
	private Button btnBack, btnHome;
	TextView HeaderTitleTv, CodeNoTv;

	List<String> list1= new ArrayList<String>();

	List<String> listPharmacyName= new ArrayList<String>();
	List<String> listPharmacyId= new ArrayList<String>();

	List<String> listDoctorId= new ArrayList<String>();
	List<String> listDoctorName= new ArrayList<String>();

	List<String> list3= new ArrayList<String>();
	List<String> list4= new ArrayList<String>();
	List<String> list5= new ArrayList<String>();
	List<String> list6= new ArrayList<String>();

	List<String> listThanaId= new ArrayList<String>();
	List<String> listThanaName= new ArrayList<String>();

	String ThanaId,ThanaName;


	List<String> MarketId= new ArrayList<String>();
	List<String> MarketName= new ArrayList<String>();
	String _MarketId;

	List<String> ChamberId= new ArrayList<String>();
	List<String> ChamberName= new ArrayList<String>();
	String _ChamberId, _ChamberName;



	/*ArrayList<HashMap<String, String>> arrayListPharmacy;
	ArrayList<HashMap<String, String>> arrayListDoctor;*/
	/*ArrayList<HashMap<String, String>> arrayListSample;
	ArrayList<HashMap<String, String>> arrayListGift;*/

	String PharmacyName,PharmacyId,DoctorId;
	double SellQuantity = 0;

	Button btnAdd;
	Spinner spPharmacyName,spDoctorName,DoctorName, spMarketName, spChamberClinic,ThanaNameSp;;
	//	 Spinner spSampleName,spGiftItem;
	EditText etPlaceVisit,etNightHolting,etGiftQuantity,etSampleQuantity;
	ArrayList<HashMap<String, String>> ItemListFromDB = new ArrayList<HashMap<String, String>>();
	ArrayList<HashMap<String, String>> ItemListFromDB2 = new ArrayList<HashMap<String, String>>();
	Doctor_Item_Add_ShowAdaper dataAdaper;
	Doctor_Item_Add_ShowAdaper2 dataAdaper2;

	Button AddItemsBtn;
	String PlaceVisit,NightHolting, pharmacy_id, doctor_id, spDoctorNamePostion;
	String latitude = "";
	String longitude = "";

	DatabaseHandler db;

	@Override 
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		requestWindowFeature(Window.FEATURE_NO_TITLE);
		setContentView(R.layout.doctor_visit_add_new_design);


		db=new DatabaseHandler(this);

		ViewInitializationAndAction();

		TextView txtUser=(TextView)findViewById(R.id.txtUser);
		txtUser.setText(getPreference("UserName"));

		etPlaceVisit=(EditText)findViewById(R.id.etPlaceVisit);
		etNightHolting=(EditText)findViewById(R.id.etNightHolting);

		/*Bundle b = getIntent().getExtras();
		if(b!=null)
		{
			PlaceVisit = b.getString("PlaceVisit");
			NightHolting = b.getString("NightHolting");

			etPlaceVisit.setText(PlaceVisit);
			etNightHolting.setText(NightHolting);

		}
*/

		DisplayMetrics dm = new DisplayMetrics();
		getWindowManager().getDefaultDisplay().getMetrics(dm);
		int width=dm.widthPixels/22;

		
		TextView PlaceVisitTV=(TextView)findViewById(R.id.PlaceVisitTV);
		addAsMandetory(PlaceVisitTV, "Place of Visit:");
		
		TextView NightHoltingTV=(TextView)findViewById(R.id.NightHoltingTV);
		addAsMandetory(NightHoltingTV, "Night Halting:");
		
		
		TextView MarketNameTV=(TextView)findViewById(R.id.MarketNameTV);
		addAsMandetory(MarketNameTV, "Market Name:");
		
		
		TextView DoctorNameTV=(TextView)findViewById(R.id.DoctorNameTV);
		addAsMandetory(DoctorNameTV, "Doctor Name:");
		

		LinearLayout layout = (LinearLayout)findViewById(R.id.layoutbody);
		LayoutParams params = new LayoutParams(LayoutParams.MATCH_PARENT,LayoutParams.MATCH_PARENT);            
		params.setMargins(width, 0, width, 0); 
		layout.setLayoutParams(params);

		HeaderTitleTv = (TextView)findViewById(R.id.txtTitleName);
		CodeNoTv = (TextView)findViewById(R.id.txtSOCode);
		HeaderTitleTv.setText("New Visit");
		CodeNoTv.setText(getPreference("SO"));

		initiateButtons(btnBack, R.id.btn_back);
		initiateButtons(btnHome, R.id.btn_home); 


		Log.e("-------------", "TempData: "+TempData.VehicalList.toString());


	}
	
	@Override
	protected void onResume() {
		// TODO Auto-generated method stub
		super.onResume();
		int x ;

		if(TempData.SampleProductList.size()>TempData.GiftProductList.size())
		{
			x =TempData.SampleProductList.size()-TempData.GiftProductList.size();
			for(int i=0;i<x;i++)
			{
				HashMap<String, String> product_list_map = new HashMap<String, String>();


				product_list_map.put("product_id","");
				product_list_map.put("product_type_id","3");
				product_list_map.put("quantity","");

				TempData.GiftProductList.add(product_list_map);

				for(int z=0; z<TempData.GiftProductList.size(); z++){
					Log.e("SIZE_TEmp",TempData.GiftProductList.get(z).get("quantity"));
				}
			}
		}

		if(TempData.GiftProductList.size()>TempData.SampleProductList.size())
		{
			x =TempData.GiftProductList.size()-TempData.SampleProductList.size();
			for(int i=0;i<x;i++)
			{
				HashMap<String, String> product_list_map = new HashMap<String, String>();


				product_list_map.put("product_id","");
				product_list_map.put("product_type_id","2");
				product_list_map.put("quantity","");


				TempData.SampleProductList.add(product_list_map);

			}
		}


		dataAdaper = new Doctor_Item_Add_ShowAdaper(this, TempData.SampleProductList,TempData.GiftProductList, getPreference("SO"));
		//		dataAdaper2 = new Doctor_Item_Add_ShowAdaper2(this, TempData.GiftProductList, getPreference("SO"));
		//		ListView listView = (ListView) findViewById(R.id.list_2);
		ListView listView2 = (ListView) findViewById(R.id.list_3);

		//		listView.setAdapter(dataAdaper);
		listView2.setAdapter(dataAdaper);
	}


	private void ViewInitializationAndAction() {
		// TODO Auto-generated method stub

		spPharmacyName=(Spinner)findViewById(R.id.spPharmacyName);
		spDoctorName=(Spinner)findViewById(R.id.spDoctorName);
		spMarketName=(Spinner)findViewById(R.id.spMarketName);
		ThanaNameSp=(Spinner)findViewById(R.id.spThanaName);
		spChamberClinic=(Spinner)findViewById(R.id.spChamberClinic);

		etSampleQuantity=(EditText)findViewById(R.id.etSampleQuantity);
		etGiftQuantity=(EditText)findViewById(R.id.etGiftQuantity);

		btnAdd=(Button)findViewById(R.id.btnAdd);
		btnAdd.setEnabled(true);
		AddItemsBtn=(Button)findViewById(R.id.btnAdditems);

//		MarketParse();

		ThanaParse();


		ThanaNameSp.setOnItemSelectedListener(new OnItemSelectedListener() {

			@Override
			public void onItemSelected(AdapterView<?> arg0, View arg1,
									   int arg2, long arg3) {
				// TODO Auto-generated method stub

				btnAdd.setEnabled(true);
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
				btnAdd.setEnabled(true);
				if(arg2>0){
					_MarketId = MarketId.get(arg2);		
					ParmacyParse(_MarketId);
					ChamberClinicParse(_MarketId);

				}
			}

			@Override
			public void onNothingSelected(AdapterView<?> arg0) {
			}
		});
		
		if(!getPreference("MarketIdPosition").equals("NO PREFERENCE")){
			int position=Integer.parseInt(getPreference("MarketIdPosition"));
			spMarketName.setSelection(position, true);
			savePreference("MarketIdPosition", "NO PREFERENCE");
			
		}
		
		
		spPharmacyName.setOnItemSelectedListener(new OnItemSelectedListener() {

			@Override
			public void onItemSelected(AdapterView<?> arg0, View arg1,
					int arg2, long arg3) {
				// TODO Auto-generated method stub
				btnAdd.setEnabled(true);
				if(arg2>0){
					PharmacyId = listPharmacyId.get(arg2);
					DoctorParse(PharmacyId);
					spChamberClinic.setSelection(0);
//					if(!PharmacyId.equals("0"))
//					{
//						ChamberClinicParse("0");
//						
//					}
				}
				
				

			}

			@Override
			public void onNothingSelected(AdapterView<?> arg0) {
				// TODO Auto-generated method stub

			}
		});


		spChamberClinic.setOnItemSelectedListener(new OnItemSelectedListener() {

			@Override
			public void onItemSelected(AdapterView<?> arg0, View arg1,
									   int arg2, long arg3) {
				btnAdd.setEnabled(true);
				if(arg2>0){
					_ChamberId = ChamberId.get(arg2);
					_ChamberName = ChamberName.get(arg2);

					Log.e("------------", "_ChamberName"+_ChamberName);

					DoctorChamberParse(_MarketId, _ChamberName);
					spDoctorName.setSelection(0);
//					if(!_ChamberId.equals("0"))
//					{
//						ParmacyParse(_MarketId);
//					}
				}



			}

			@Override
			public void onNothingSelected(AdapterView<?> arg0) {
			}
		});


		spDoctorName.setOnItemSelectedListener(new OnItemSelectedListener() {

			@Override
			public void onItemSelected(AdapterView<?> arg0, View arg1,
					int arg2, long arg3) {
				// TODO Auto-generated method stub
				btnAdd.setEnabled(true);
				DoctorId = listDoctorId.get(arg2);
			}

			@Override
			public void onNothingSelected(AdapterView<?> arg0) {
				// TODO Auto-generated method stub

			}
		});

	

		

		AddItemsBtn.setOnClickListener(new OnClickListener() {

			@Override
			public void onClick(View v) {
				btnAdd.setEnabled(true);
				savePreference("MarketIdPosition", spMarketName.getSelectedItemPosition()+"");
				if(spPharmacyName.getSelectedItemPosition()>0){
					savePreference("PharmacyPosition", spPharmacyName.getSelectedItemPosition()+"");
				}
				
				if(spChamberClinic.getSelectedItemPosition()>0){
					savePreference("ChamberClinicPosition", spChamberClinic.getSelectedItemPosition()+"");
				}
				if(spDoctorName.getSelectedItemPosition()>0){
					savePreference("DoctorNamePosition", spDoctorName.getSelectedItemPosition()+"");
				}
				Intent idn =new Intent(Doctor_Visit_Add.this,DoctorVisitProductActivity.class);
				idn.putExtra("ActivityName", "Doctor_Visit_Add");
				/*idn.putExtra("PlaceVisit", etPlaceVisit.getText().toString());
				idn.putExtra("NightHolting", etNightHolting.getText().toString());*/
				startActivity(idn);
				//finish();

			}
		});

		//............................................................................................................



		btnAdd.setOnClickListener(new OnClickListener() {

			DateFormat dateFormat = new SimpleDateFormat("HHmmss");
			Calendar cal = Calendar.getInstance();

			String visit_id = "DV"+getPreference("SO")+dateFormat.format(cal.getTime());

			@Override
			public void onClick(View v) {

				btnAdd.setEnabled(false);
				GPSTracker gps = new GPSTracker(Doctor_Visit_Add.this);
				if (gps.canGetLocation()) {
					latitude = String.valueOf(gps.getLatitude());
					longitude = String.valueOf(gps.getLongitude());
					if(latitude.equals("0.0") && longitude.equals("0.0"))
					{
						Toast.makeText(Doctor_Visit_Add.this, "GPS do not get the lat and long values", Toast.LENGTH_LONG).show();
					}
					else
					{
						if(CheckValidation())
						{

							Log.e("spChamberClinic: ", spChamberClinic.getSelectedItem().toString());
							HashMap<String,String> map1= new HashMap<String,String>();
							map1.put("so_id",getPreference("SO"));
							map1.put("doctor_id", doctor_id);
//							map1.put("territory_id", getPreference("Territory_Id"));
							map1.put("territory_id", db.SingleTerritoryId("1"));
							map1.put("place_of_visit", etPlaceVisit.getText().toString());
							map1.put("night_halting", etNightHolting.getText().toString());
							map1.put("thana_id", ThanaId);
							map1.put("market_id", _MarketId);
							map1.put("pharmacy_id", PharmacyId);
							map1.put("clinic_name", spChamberClinic.getSelectedItem().toString());
							map1.put("doctor_id", DoctorId);
							map1.put("visit_id", visit_id);
							map1.put("date", getCurrentDate());
							map1.put("visit_date_time", getCurrentDateTimeAMPM());
							map1.put("lati", latitude);
							map1.put("longi", longitude);
							map1.put("isPushed", "0");
							map1.put("isgiftpushed", "0");
							//								map1.put("updated_at", "0");
							db.InsertTable(map1, "doctor_visit");


							for(int i =0;i<TempData.TotalProductList.size();i++)
							{
								HashMap<String, String> mapContent = new HashMap<String, String>();
								mapContent = TempData.TotalProductList.get(i);

								String productId = mapContent.get("product_id");
								String product_typeId = mapContent.get("product_type_id");
								String Quantity = mapContent.get("quantity");

								HashMap<String,String> map= new HashMap<String,String>();
								map.put("so_id", getPreference("SO"));
								map.put("visit_id", visit_id);
								map.put("product_id", productId);
								map.put("product_type", product_typeId);
								map.put("product_qty", Quantity);
								db.InsertTable(map, "doctor_details");
							}

							for(int i=0;i<TempData.TotalProductList.size();i++)
							{
								Log.e("", "PRODUCT_ID TotalProduct "+TempData.TotalProductList.get(i).get("product_id"));
								//UpdateVan(TempData.TotalProductList.get(i).get("product_id"),TempData.TotalProductList.get(i).get("quantity"));
								savePreference(TempData.TotalProductList.get(i).get("product_id"),"");

								Log.e("-----TotalProduct------", ""+getPreference(TempData.TotalProductList.get(i).get("product_id")));


							}
							
							for(int i=0;i<TempData.GiftProductList.size();i++)
							{
								Log.e("PRODUCT_ID GiftProduct", TempData.GiftProductList.get(i).get("product_id"));
								Log.e("------Gift_QTY-----", ""+TempData.GiftProductList.get(i).get("quantity"));
								UpdateVan(TempData.GiftProductList.get(i).get("product_id"),TempData.GiftProductList.get(i).get("quantity"));

								savePreference(TempData.GiftProductList.get(i).get("product_id"),"");
								Log.e("------GiftProduct-----", ""+getPreference(TempData.TotalProductList.get(i).get("product_id")));
							}
							
							for(int i=0;i<TempData.SampleProductList.size();i++)
							{
								Log.e("----", "PRODUCT_ID SampleProduct: "+TempData.SampleProductList.get(i).get("product_id"));
								Log.e("------Gift_QTYSS-----", ""+TempData.SampleProductList.get(i).get("quantity"));
								UpdateVan(TempData.SampleProductList.get(i).get("product_id"),TempData.SampleProductList.get(i).get("quantity"));

								savePreference(TempData.SampleProductList.get(i).get("product_id"),"");
								Log.e("------", "SampleProduct: "+getPreference(TempData.TotalProductList.get(i).get("product_id")));


							}
												
							
							TempData.SampleProductList.clear();
							TempData.GiftProductList.clear();
							TempData.TotalProductList.clear();
							TempData.ProductQuantity.clear();
							TempData.chxSelected.clear();



							Intent idd = new Intent(Doctor_Visit_Add.this, Docor_Visit_History.class);
							startActivity(idd);
							finish();
						

						}

					}


				}else
				{
					AlertDialog.Builder builder = new AlertDialog.Builder(Doctor_Visit_Add.this);
	        		builder.setMessage("Enable GPS First Then Try Again")
	        		       .setCancelable(false)
	        		       .setPositiveButton("OK", new DialogInterface.OnClickListener() {
	        		           public void onClick(DialogInterface dialog, int id) {
	        		              
	        		           }
	        		       });
	        		AlertDialog alert = builder.create();
	        		alert.show();
				}

			}
		});
	}

	private void UpdateVan(String product_id, String quantity) {
		Log.e("quant",quantity);
		String checkAmount= "SELECT quantity,current_inventory_id,batch_no,expire_date,_id FROM van_stocks WHERE product_id='"+product_id+"' AND so_id='"+getPreference("SO")+"' Order By batch_no, expire_date";
		Log.e("checkAmount1", checkAmount);
		Cursor cursor=db.rawQuery(checkAmount);

		if(!quantity.equalsIgnoreCase("")) {
			SellQuantity = Double.parseDouble(quantity);
		}else{
			SellQuantity = 0;
		}

		if(cursor!=null)
		{
			if(cursor.moveToFirst())
			{
				do{
					String inventoryID=cursor.getString(1);
					Log.e("Stock Amount1:", cursor.getString(0));
					Log.e("Inventory ID1:", cursor.getString(1));
					TempData.CurrentInventoryID=cursor.getString(1);
					double StrockQuantity= Double.parseDouble(cursor.getString(0));
					int _id = Integer.parseInt(cursor.getString(4));

					if(SellQuantity!=0)
					{
						String UpdateQunatity="";
						if(StrockQuantity>=SellQuantity)
						{
							UpdateQunatity=String.valueOf(StrockQuantity-SellQuantity);
							SellQuantity=0;
						}
						else
						{
							UpdateQunatity=String.valueOf("0");
							SellQuantity=SellQuantity-StrockQuantity;
						}

						Log.e("UpdateQty",UpdateQunatity);

						String update="UPDATE van_stocks SET quantity="+UpdateQunatity+" WHERE product_id="+product_id+ " AND so_id="+getPreference("SO")+" AND current_inventory_id='"+inventoryID+"' AND _id="+_id;
						Log.e("update", update);
						db.excQuery(update);
					}

				}while(cursor.moveToNext());
			}
		}
		Cursor cursor1=db.rawQuery(checkAmount);

		if(cursor1!=null)
		{
			if(cursor1.moveToFirst())
			{
				do{
					Log.e("Current Stock:", cursor1.getString(0));

				}while(cursor1.moveToNext());
			}
		}

	}


	public boolean	CheckValidation()
	{

		if(etPlaceVisit.getText().toString().length()<=0
				||etNightHolting.getText().toString().length()<=0 ||
				spMarketName.getSelectedItemPosition()==0 ||
				spDoctorName.getSelectedItemPosition()==0 || dataAdaper.getCount()==0)
//				TempData.TotalProductList.isEmpty())
		{
			Toast.makeText(getApplicationContext(), "Check input fields!", Toast.LENGTH_LONG).show();
			return false;
		}
		return true;

	}

	@Override
	public boolean onKeyDown(int keyCode, KeyEvent event) {
		// TODO Auto-generated method stub
		if(keyCode==KeyEvent.KEYCODE_BACK)
		{
			Intent idd = new Intent(Doctor_Visit_Add.this, Doctor_Visit.class);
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

			Intent idd = new Intent(Doctor_Visit_Add.this, Doctor_Visit.class);
			startActivity(idd);
			finish();
		}

		else if(v.getId()==R.id.btn_home){ 
			Intent intent = new Intent(Doctor_Visit_Add.this, MainActivity.class);
			startActivity(intent);
			finish();  
		}

	}





	private void DoctorParse(String Outlet_Id)
	{
		listDoctorId.clear();
		listDoctorName.clear();
		listDoctorId.add("0");
		listDoctorName.add("Select Doctor");
		Cursor c = db.rawQuery("SELECT * FROM doctor_registration where outlet_id="+"'"+Outlet_Id+"' and is_active!='0'");
		Log.e("Doctor Parse", "SELECT * FROM doctor_registration where outlet_id="+"'"+Outlet_Id+"' and is_active!='0'");
		if (c != null) {
			if (c.moveToFirst()) {
				do {

					String doctor_id = c.getString(c.getColumnIndex("doctor_id"));
					String doctor_name = c.getString(c.getColumnIndex("doctor_name"));
					
					Log.e("", "doctor_id  "+doctor_id);
					Log.e("", "doctor_name  "+doctor_name);

					listDoctorId.add(doctor_id);
					listDoctorName.add(doctor_name);

				} while (c.moveToNext());
			}

			ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(Doctor_Visit_Add.this,R.layout.spinner_text, listDoctorName);
			dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
			spDoctorName.setAdapter(dataAdapter);
			if(!getPreference("DoctorNamePosition").equals("NO PREFERENCE"))
			{
				int position=Integer.parseInt(getPreference("DoctorNamePosition"));
				spDoctorName.setSelection(position, true);
				savePreference("DoctorNamePosition", "NO PREFERENCE");
			}
					
			
		}

	}
	
	
	private void DoctorChamberParse(String Marketid, String ClinicName)
	{
		listDoctorId.clear();
		listDoctorName.clear();
		listDoctorId.add("0");
		listDoctorName.add("Select Doctor");
		Cursor c = db.rawQuery("SELECT * FROM doctor_registration where market_id="+"'"+Marketid+"' and clinic_name='"+ClinicName+"' and is_active!='0'");
		Log.e("Doctor Chamber Parse", "SELECT * FROM doctor_registration where market_id="+"'"+Marketid+"' and clinic_name='"+ClinicName+"' and is_active!='0'");
		if (c != null) {
			if (c.moveToFirst()) {
				do {

					String doctor_id = c.getString(c.getColumnIndex("doctor_id"));
					String doctor_name = c.getString(c.getColumnIndex("doctor_name"));
					Log.e("", "ChamberParse doctor_id  "+doctor_id);
					Log.e("", "ChamberParse doctor_name  "+doctor_name);
					listDoctorId.add(doctor_id);
					listDoctorName.add(doctor_name);

				} while (c.moveToNext());
			}

			ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(Doctor_Visit_Add.this,R.layout.spinner_text, listDoctorName);
			dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
			spDoctorName.setAdapter(dataAdapter);
			if(!getPreference("DoctorNamePosition").equals("NO PREFERENCE"))
			{
				int position=Integer.parseInt(getPreference("DoctorNamePosition"));
				spDoctorName.setSelection(position, true);
				savePreference("DoctorNamePosition", "NO PREFERENCE");
			}
					
			
		}

	}

	private void ParmacyParse(String MarketId)
	{
		if(!MarketId.equals("0"))
		{
			listPharmacyId.clear();
			listPharmacyName.clear();
			listPharmacyId.add("0");
			listPharmacyName.add("Select Pharmacy");
			Cursor c = db.rawQuery("SELECT * FROM outlets where market_id = '"+MarketId+"'");
			if (c != null) {
				if (c.moveToFirst()) {
					do {

						String outlet_id = c.getString(c.getColumnIndex("outlet_id"));
						String outlet_name = c.getString(c.getColumnIndex("outlet_name"));

						listPharmacyId.add(outlet_id);
						listPharmacyName.add(outlet_name);

					} while (c.moveToNext());
				}

				ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(Doctor_Visit_Add.this,R.layout.spinner_text, listPharmacyName);
				dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
				spPharmacyName.setAdapter(dataAdapter);
				if(!getPreference("PharmacyPosition").equals("NO PREFERENCE"))
				{
					int position=Integer.parseInt(getPreference("PharmacyPosition"));
					spPharmacyName.setSelection(position, true);
					savePreference("PharmacyPosition", "NO PREFERENCE");
				}
								
			}
		}
		else
		{
			listPharmacyId.clear();
			listPharmacyName.clear();
			listPharmacyId.add("0");
			listPharmacyName.add("Select Pharmacy");
			Cursor c = db.rawQuery("SELECT * FROM outlets");
			if (c != null) {
				if (c.moveToFirst()) {
					do {

						String outlet_id = c.getString(c.getColumnIndex("outlet_id"));
						String outlet_name = c.getString(c.getColumnIndex("outlet_name"));

						listPharmacyId.add(outlet_id);
						listPharmacyName.add(outlet_name);

					} while (c.moveToNext());
				}

				ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(Doctor_Visit_Add.this,R.layout.spinner_text, listPharmacyName);
				dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
				spPharmacyName.setAdapter(dataAdapter);
			}
		}

	}


	private void ChamberClinicParse(String MarketId)
	{
		Log.e("marketId",MarketId);
		if(!MarketId.equals("0"))
		{
			ChamberId.clear();
			ChamberName.clear();
			ChamberId.add("0");
			ChamberName.add("Select Chamber/Clinic");
			Cursor c = db.rawQuery("SELECT * FROM doctor_registration where market_id = '"+MarketId+"' and clinic_name!='' and is_active!='0'");
			if (c != null) {
				if (c.moveToFirst()) {
					do {

						String id = c.getString(c.getColumnIndex("_id"));
						String clinic_name = c.getString(c.getColumnIndex("clinic_name"));

						ChamberId.add(id);
						ChamberName.add(clinic_name);

					} while (c.moveToNext());
				}

				ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(Doctor_Visit_Add.this,R.layout.spinner_text, ChamberName);
				dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
				spChamberClinic.setAdapter(dataAdapter);
				if(!getPreference("ChamberClinicPosition").equals("NO PREFERENCE"))
				{
					int Position=Integer.parseInt(getPreference("ChamberClinicPosition"));
					spChamberClinic.setSelection(Position, true);
					savePreference("ChamberClinicPosition", "NO PREFERENCE");
				}
				
			}

		}
		else
		{
			ChamberId.clear();
			ChamberName.clear();
			ChamberId.add("0");
			ChamberName.add("Select Chamber/Clinic");
			Cursor c = db.rawQuery("SELECT * FROM doctor_registration where clinic_name!='' and is_active!='0'");
			if (c != null) {
				if (c.moveToFirst()) {
					do {

						String id = c.getString(c.getColumnIndex("_id"));
						String clinic_name = c.getString(c.getColumnIndex("clinic_name"));

						ChamberId.add(id);
						ChamberName.add(clinic_name);

					} while (c.moveToNext());
				}

				ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(Doctor_Visit_Add.this,R.layout.spinner_text, ChamberName);
				dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
				spChamberClinic.setAdapter(dataAdapter);
				
				
			
			}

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

			ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(Doctor_Visit_Add.this,R.layout.spinner_text, listThanaName);
			dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
			ThanaNameSp.setAdapter(dataAdapter);
		}
	}


	private void MarketParse(String Thana_ID)
	{
		MarketId.clear();
		MarketName.clear();
		MarketId.add("0");
		MarketName.add("Select Market");
		Cursor c = db.rawQuery("SELECT * FROM markets where isDeactivated!='1' and thana_id="+"'"+Thana_ID+"' ORDER BY market_name COLLATE NOCASE ASC");
		if (c != null) {
			if (c.moveToFirst()) {
				do {

					String market_id = c.getString(c.getColumnIndex("market_id"));
					String market_name = c.getString(c.getColumnIndex("market_name"));

					MarketId.add(market_id);
					MarketName.add(market_name);

				} while (c.moveToNext());
			}

			ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(Doctor_Visit_Add.this,R.layout.spinner_text, MarketName);
			dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
			spMarketName.setAdapter(dataAdapter);
			
		}

	}

}
