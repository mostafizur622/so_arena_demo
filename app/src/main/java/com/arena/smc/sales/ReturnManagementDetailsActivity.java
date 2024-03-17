package com.arena.smc.sales;

import static com.arena.smc.sales.MemoDetails.getProductName;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;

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
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.LinearLayout.LayoutParams;
import android.widget.Toast;

import com.arena.smc.adaper.AdapterNcpReplacementList;
import com.arena.smc.adaper.MarketReturnProductDetailsAdaper;
import com.arena.smc.adaper.SalesOrderDetailsAdaper1;
import com.arena.smc.util.ParentActivity;
import com.arena.smc.util.TempData;


public class ReturnManagementDetailsActivity extends ParentActivity  implements OnClickListener{

	MarketReturnProductDetailsAdaper Adapter;
	ListView list_add_vehicle_details;
	
	private Button btnBack, btnHome;
	TextView HeaderTitleTv, CodeNoTv;
	Button SubmitBtn,add;
	
	ArrayList<HashMap<String, String>> ItemListFromDB = new ArrayList<HashMap<String, String>>();
	
	String OutletName = "", Quantity = "", ProductName="", ProvideQuantity, OutletId,ProductId="",id="",challan_no="";
	TextView OutletNameTxt, replacement_product,totalAmount,unitprice,providedAmount;

	Spinner productSp;
	EditText QuantityEd, ProvideQuantityEd;
	
	DatabaseHandler db;

	int spPosition = 0;

	ArrayList<String> product_name = new ArrayList<>();
	ArrayList<String> product_id = new ArrayList<>();
	double prodvitQuantity;
	double quantity ;
	double availQuantity;

	ListView list;
	AdapterNcpReplacementList adapterNcpReplacementList ;

	ArrayList<HashMap<String,String>> replacementData;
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
		challan_no = b.getString("challan_no");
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
		totalAmount = (TextView)findViewById(R.id.totalAmount);
		list = (ListView) findViewById(R.id.list);
		unitprice = (TextView)findViewById(R.id.unitprice);
		replacement_product = (TextView)findViewById(R.id.replacement_product);
		providedAmount = (TextView)findViewById(R.id.providedAmount);
		add = (Button) findViewById(R.id.add);
		productSp = (Spinner) findViewById(R.id.productSp);
		HeaderTitleTv.setText("Issue Replacement to Outlet");
		CodeNoTv.setText(getPreference("SO"));
		
		initiateButtons(btnBack, R.id.btn_back);
		initiateButtons(btnHome, R.id.btn_home);

		replacement_product.setText(ProductName);
		totalAmount.setText(String.valueOf(getProductPrice(ProductId)*Double.parseDouble(Quantity)));
		OutletNameTxt = (TextView)findViewById(R.id.OutletNameTxt);

		
		QuantityEd = (EditText)findViewById(R.id.QuantityEd);
		ProvideQuantityEd = (EditText)findViewById(R.id.ProvideQuantityEd);


		
		OutletNameTxt.setText(OutletName);

		//QuantityEd.setText(Quantity);
		
		
		 quantity = Double.parseDouble(Quantity);


		replacementData = new ArrayList<>();
		adapterNcpReplacementList = new AdapterNcpReplacementList(this,replacementData);
		list.setAdapter(adapterNcpReplacementList);
		getReplacmentProduct(ProductId,ProductName);
//		Cursor c=db.rawQuery("SELECT quantity FROM ncp_stocks WHERE product_id='"+ProductId+"'");
//		if(c!=null)
//		{
//			 if(c.moveToFirst())
//			 {
//				 do{
//					 availQuantity=Integer.parseInt(c.getString(0));
//
//				 }while(c.moveToNext());
//			 }
//		}

		availQuantity = getVanStock(ProductId);
		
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
						Toast.makeText(getApplicationContext(), "Your Van stock for this product "+availQuantity , Toast.LENGTH_LONG).show();
					}
				}
			}
		});


		add.setOnClickListener(new OnClickListener() {
			@Override
			public void onClick(View view) {

				HashMap<String,String> map = new HashMap<>();
				map.put("product_name",product_name.get(spPosition));
				map.put("product_id",product_id.get(spPosition));
				map.put("qty",prodvitQuantity+"");
				map.put("price",unitprice.getText().toString()+"");

				Log.e("map",map.toString());

				Double totaamount = Double.parseDouble(providedAmount.getText().toString())+(prodvitQuantity*Double.parseDouble(unitprice.getText().toString()));

				if (totaamount>Double.parseDouble(totalAmount.getText().toString())){
					Toast.makeText(ReturnManagementDetailsActivity.this,"Provided Product Price IS Greater than NCP Product Price",Toast.LENGTH_LONG).show();
				}else {
					Log.e("test", getVanStock(product_id.get(spPosition))+"");

					if (checkAndSave(map)) {
						replacementData.add(map);
					}
					adapterNcpReplacementList.notifyDataSetChanged();
					providedAmount.setText(totaamount + "");
					availQuantity = getVanStock(product_id.get(spPosition));
					ProvideQuantityEd.setText("0.00");

				}


			}
		});
		SubmitBtn = (Button)findViewById(R.id.SubnitForReturnMangamentButton);
		SubmitBtn.setOnClickListener(new OnClickListener() {
			
			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub
				double totalQuantity = quantity-prodvitQuantity;

				Double provided_amount = Double.parseDouble(providedAmount.getText().toString().trim());
				Double require_amount = Double.parseDouble(totalAmount.getText().toString().trim());

				double qty = provided_amount/getProductPrice(ProductId);
				if(provided_amount<=require_amount)
				{
					db.excQuery("UPDATE ncp_stocks SET isStored = '0', quantity=quantity-"+qty+" WHERE product_id="+ProductId);
					db.excQuery("UPDATE ncp_returns SET isStored = '0', quantity=quantity-"+qty+", provide_quantity=provide_quantity+"+qty+" WHERE product_id="+ProductId+" AND outlet_id='"+OutletId+"' and _id='"+id+"'");
					Log.e("---",""+"UPDATE ncp_returns SET isStored = '0', quantity=quantity-"+qty+", provide_quantity=provide_quantity+"+qty+" WHERE product_id="+ProductId+" AND outlet_id='"+OutletId+"' and _id='"+id+"'");

					createMemo();
					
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

	private void createMemo() {



	}


	public void Memo() {






		final Calendar c = Calendar.getInstance();
	 int	year1 = c.get(Calendar.YEAR);
	 int	month1 = c.get(Calendar.MONTH);
	 int	day1 = c.get(Calendar.DAY_OF_MONTH);

		String day = "", month = "", year;


		String year_ = String.valueOf(year1);
		year = year_.substring(2, 4);


		if (day1 < 10)
			day = "0" + String.valueOf(day1);
		else
			day = String.valueOf(day1);
		if (month1 + 1 < 10)
			month = "0" + String.valueOf(month1 + 1);
		else
			month = String.valueOf(month1 + 1);
	String	date = year1 + "-" + month + "-" + day;


	 String	memoNo = getPreference("SO") + year + day + month + getCurrentTime24ForMemo();



		String lat = "", lng = "";
		GPSTracker gps = new GPSTracker(ReturnManagementDetailsActivity.this);
		double latitude = gps.getLatitude();
		double longitude = gps.getLongitude();

		lat = String.valueOf(latitude);
		lng = String.valueOf(longitude);

		Log.e("lat: ", "" + lat);
		Log.e("lng: ", "" + lng);


		double paid_amount = Double.parseDouble(providedAmount.getText().toString());
		HashMap<String, String> map1 = new HashMap<String, String>();
		map1.put("memo_no", memoNo);
		map1.put("memo_date", getCurrentDate());
//		map1.put("memo_date", date);
		map1.put("memo_date_time", getCurrentDateTime());
		map1.put("sales_person_id", getPreference("SO"));
		map1.put("sales_to", "0");
		map1.put("outlet_id", TempData.OutletID);
		map1.put("market_id", TempData.MarketID);
		map1.put("teritory_id", db.SingleTerritoryId("1"));
		map1.put("gross_value", paid_amount+"");
		map1.put("cash_received", paid_amount+"");
		map1.put("credit_amount","0");
		map1.put("is_active", "1");
		map1.put("Latitude", lat);
		map1.put("Longitude", lng);
		String outlate = "0";
		if (TempData.OutletCatagoryID.equalsIgnoreCase("17")) {
			outlate = "1";
		} else if (TempData.OutletCatagoryID.equalsIgnoreCase("23")) {
			outlate = "2";
		}
		map1.put("isDistibutor", outlate);
		map1.put("from_app", FromApp);
		map1.put("for_memo_delete", for_memo_delete);
		map1.put("editable", editableAllow);
		map1.put("isPushed", "0");
		map1.put(Constants.MEMO_START_TIME, getPreference(Constants.MEMO_START_TIME));
		map1.put(Constants.MEMO_END_TIME, getCurrentDateTime());
		map1.put("provided_bonus", SalesOrderDetailsAdaper1.not_bonus+"");
		map1.put("total_discount", total_discount.getText().toString().trim());

		db.InsertTable(map1, "memos");




	}

	private boolean checkAndSave(HashMap<String, String> map) {

		for (int i = 0 ; i<replacementData.size() ; i++){
			HashMap<String,String> map1 =  replacementData.get(i);
			if (map1.get("product_id").equalsIgnoreCase(map.get("product_id"))){

				replacementData.get(i).put("qty",(Double.parseDouble(map1.get("qty"))+Double.parseDouble(map.get("qty")))+"");
				//adapterNcpReplacementList.notifyDataSetChanged();
				return false;
			}
		}

		return true;
	}

	private void getReplacmentProduct(String productid, String productname) {
		String[] products = {"65","66","67"};
		product_name.clear();
		product_id.clear();
		product_name.add(productname);
		product_id.add(productid);

		Cursor c = db.rawQuery("select replacement_product_id from "+DatabaseHandler.TABLE_NCP_PRODUCT_REPLACEMENT+" where from_product_id='"+productid+"'");

		if (c!=null && c.getCount()>0){
			 products = c.getString(0).split(",");
		}


		for (int i =0 ; i<products.length ; i++){

			if (getVanStock(products[i])>0) {
				product_name.add(getProductName(products[i]));
				product_id.add(products[i]);
			}

		}

		ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(ReturnManagementDetailsActivity.this,R.layout.spinner_text, product_name);
		dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
		productSp.setAdapter(dataAdapter);

		productSp.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
			@Override
			public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
				spPosition = i;
				unitprice.setText(getProductPrice(product_id.get(i))+"");
				availQuantity = getVanStock(ProductId);
			}

			@Override
			public void onNothingSelected(AdapterView<?> adapterView) {

			}
		});


	}


	private Double getVanStock(String productId) {

		Double qty = 10.00;
		Cursor c =db.rawQuery("select quantity from van_stocks where product_id='"+productId+"'");


		c.moveToFirst();

		if (c!=null && c.getCount()>0){

			if (!c.getString(0).equalsIgnoreCase("null"))
				qty=c.getDouble(0);
		}
		Log.e("Price_Query",qty+"");


		return qty-getcartQty(productId);
	}

	private Double getcartQty(String productId) {
		ArrayList<HashMap<String,String>> list  = adapterNcpReplacementList.getData();
		if (list==null){
			return 0.00;
		}
		for (int i = 0 ; i<list.size() ; i++){

			HashMap<String,String> map = list.get(i);
			if (map.get("product_id").equalsIgnoreCase(productId)){
				return Double.parseDouble(map.get("qty"));
			}
		}

		return 0.00;
	}

	private Double getProductPrice(String productId) {

		Double price = 124.00;
		Cursor c =db.rawQuery("select price,vat from "+DatabaseHandler.TABLE_NCP_PRICE_AND_VAT+" where product_id='"+productId+"'");

		Log.e("Price_Query","select price,vat from "+DatabaseHandler.TABLE_NCP_PRICE_AND_VAT+" where product_id='"+productId+"'");

		c.moveToFirst();

		if (c!=null && c.getCount()>0){
			Log.e("Price_Query",price+""+(c.getString(0)!=null));
			if (!c.getString(0).equalsIgnoreCase("null"))
			price=c.getDouble(0);
		}
		Log.e("Price_Query",price+"");
		return price;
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
