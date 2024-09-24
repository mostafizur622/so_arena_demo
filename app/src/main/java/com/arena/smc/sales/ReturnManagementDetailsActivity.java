package com.arena.smc.sales;

import static com.arena.smc.sales.MemoDetails.getProductName;
import static com.arena.smc.util.TempData.discountmap;

import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.HashMap;

import android.annotation.SuppressLint;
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
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.LinearLayout.LayoutParams;
import android.widget.Toast;

import com.arena.smc.HelperClass.Helper;
import com.arena.smc.HelperClass.Model.NcpMemo;
import com.arena.smc.HelperClass.Model.NcpMemoDetails;
import com.arena.smc.HelperClass.NcpMemoHelper;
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

	String OutletName = "", Quantity = "", vat="0.00",memo_no="",ProductName="", ProvideQuantity, OutletId,ProductId="",id="",challan_no="";
	TextView OutletNameTxt, replacement_product,totalAmount,unitprice,providedAmount,txtTotalAmount;

	Spinner productSp;
	EditText QuantityEd, ProvideQuantityEd;

	DatabaseHandler db;

	Helper helper;

	int spPosition = 0;

	ArrayList<String> product_name = new ArrayList<>();
	ArrayList<String> product_id = new ArrayList<>();
	double prodvitQuantity;
	double quantity ;
	double availQuantity;

	CheckBox settle;
	ListView list;

	boolean isReplaceByValue=false;
	AdapterNcpReplacementList adapterNcpReplacementList ;

	ArrayList<HashMap<String,String>> replacementData;
	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		requestWindowFeature(Window.FEATURE_NO_TITLE);
		setContentView(R.layout.return_management_details);
		 memo_no = getMemoNo();
		db=new DatabaseHandler(this);
		TextView txtUser=(TextView)findViewById(R.id.txtUser);
		txtUser.setText(getPreference("UserName"));

		helper=new Helper(this);
		Bundle b = getIntent().getExtras();
		OutletId = b.getString("outlet_id");
		OutletName = b.getString("outlet_name");
		ProductName = b.getString("product_name");
		Quantity = b.getString("quantity");
		ProductId = b.getString("product_id");
		challan_no = b.getString("challan_no");
		id = b.getString("id");

		Log.e("--++---","--id-+++--"+id+" "+challan_no);


		DisplayMetrics dm = new DisplayMetrics();
		getWindowManager().getDefaultDisplay().getMetrics(dm);
		int width=dm.widthPixels/20;



		LinearLayout layout = (LinearLayout)findViewById(R.id.layoutBg);
		LayoutParams params = new LayoutParams(LayoutParams.MATCH_PARENT,LayoutParams.MATCH_PARENT);
		params.setMargins(width, 0, width, 0);
		layout.setLayoutParams(params);

		list_add_vehicle_details = (ListView)findViewById(R.id.list_add_vehicle_details);
		HeaderTitleTv = (TextView)findViewById(R.id.txtTitleName);
		settle = (CheckBox) findViewById(R.id.settle);
		CodeNoTv = (TextView)findViewById(R.id.txtSOCode);
		totalAmount = (TextView)findViewById(R.id.totalAmount);
		txtTotalAmount = (TextView)findViewById(R.id.txtTotalAmount);
		list = (ListView) findViewById(R.id.list);
		unitprice = (TextView)findViewById(R.id.unitprice);
		replacement_product = (TextView)findViewById(R.id.replacement_product);
		providedAmount = (TextView)findViewById(R.id.providedAmount);
		add = (Button) findViewById(R.id.add);
		productSp = (Spinner) findViewById(R.id.productSp);
		HeaderTitleTv.setText("Issue Replacement to Outlet");
		CodeNoTv.setText(getPreference("SO"));

		replacementData = new ArrayList<>();
		adapterNcpReplacementList = new AdapterNcpReplacementList(this,replacementData);
		list.setAdapter(adapterNcpReplacementList);

		initiateButtons(btnBack, R.id.btn_back);
		initiateButtons(btnHome, R.id.btn_home);

		replacement_product.setText(ProductName);
		getReplacmentProduct(ProductId,ProductName);
		if (isReplaceByValue)
		totalAmount.setText(String.format("%.2f",getProductPrice(ProductId)*Double.parseDouble(Quantity)));
		else {
			txtTotalAmount.setText("Total  Qty");
			totalAmount.setText(Quantity);
		}
		OutletNameTxt = (TextView)findViewById(R.id.OutletNameTxt);


		QuantityEd = (EditText)findViewById(R.id.QuantityEd);
		ProvideQuantityEd = (EditText)findViewById(R.id.ProvideQuantityEd);



		OutletNameTxt.setText(OutletName);

		//QuantityEd.setText(Quantity);


		 quantity = Double.parseDouble(Quantity);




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
					try {
						prodvitQuantity = Double.parseDouble(s.toString());
					}catch (Exception e){
						prodvitQuantity = 0.00;
					}

					if(prodvitQuantity>availQuantity)
					{   prodvitQuantity=Double.parseDouble(s.toString());
						ProvideQuantityEd.setText(availQuantity+"");
						Toast.makeText(getApplicationContext(), "Your Van stock for this product "+availQuantity , Toast.LENGTH_LONG).show();
					}else {

					}
				}
			}
		});


		add.setOnClickListener(new OnClickListener() {
			@Override
			public void onClick(View view) {

				if (prodvitQuantity<1){
					Toast.makeText(ReturnManagementDetailsActivity.this,"Please Input Product Quantity",Toast.LENGTH_LONG).show();
					return;
				}


				Double totaamount = Double.parseDouble(providedAmount.getText().toString())+(prodvitQuantity*Double.parseDouble(unitprice.getText().toString()));


				if (isReplaceByValue){

					if (totaamount>Double.parseDouble(totalAmount.getText().toString())){
						Toast.makeText(ReturnManagementDetailsActivity.this,"Provided Product Price IS Greater than NCP Product Price",Toast.LENGTH_LONG).show();
						return;
					}
				}else {
					if (getTotalcartQty()+prodvitQuantity > Double.parseDouble(Quantity)){
						Toast.makeText(ReturnManagementDetailsActivity.this,"Provided Product Quantity is Greater than NCP Product Qty",Toast.LENGTH_LONG).show();
						return;
					}
				}


					HashMap<String,String> map = new HashMap<>();
					map.put("product_name",product_name.get(spPosition));
					map.put("product_id",product_id.get(spPosition));
					map.put("qty",prodvitQuantity+"");
					map.put("vat",vat+"");
					map.put("price",unitprice.getText().toString()+"");
					availQuantity-=prodvitQuantity;
					Log.e("map",map.toString());
					Log.e("test", getVanStock(product_id.get(spPosition))+"");

					if (checkAndSave(map)) {
						replacementData.add(map);
					}
					adapterNcpReplacementList.notifyDataSetChanged();
					providedAmount.setText(totaamount + "");
					availQuantity = getVanStock(product_id.get(spPosition));
					ProvideQuantityEd.setText("0.00");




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

				double qty = 0.00;
				ArrayList<HashMap<String, String>> data = adapterNcpReplacementList.getData();


				if (isReplaceByValue){
					Log.e("isReplaceByValue",provided_amount+" "+getProductPrice(ProductId));
					DecimalFormat df = new DecimalFormat("#");
					df.setMaximumFractionDigits(8); // Set the desired number of decimal places
					String formattedNumber = df.format(provided_amount/getProductPrice(b.getString("product_id")));
					Log.e("price",formattedNumber);
					if (formattedNumber.contains("."))
					qty = Double.parseDouble(String.format("%.2f",Double.parseDouble(formattedNumber)));
					else {
						qty = Double.parseDouble(formattedNumber);
					}
					if (qty<0){
						qty=0;
					}
					if (provided_amount>require_amount){
						Toast.makeText(ReturnManagementDetailsActivity.this,"Provided Product Price IS Greater than NCP Product Price",Toast.LENGTH_LONG).show();
						return;
					}
				}else {
					qty = getTotalcartQty();
					Log.e("getTotalcartQty",qty+" ");
					if (getTotalcartQty() > Double.parseDouble(Quantity)){
						Toast.makeText(ReturnManagementDetailsActivity.this,"Provided Product Quantity is Greater than NCP Product Qty",Toast.LENGTH_LONG).show();
						return;
					}
				}



				if(data.size()>0)
				{

					if (settle.isChecked())
						qty=quantity;

					createMemo(String.valueOf(quantity-qty));

					db.excQuery("UPDATE ncp_stocks SET isStored = '0', quantity=quantity-"+qty+" WHERE product_id='"+b.getString("product_id")+"'");
					db.excQuery("UPDATE ncp_returns SET isStored = '0', quantity=quantity-"+qty+", provide_quantity=provide_quantity+"+qty+" WHERE product_id='"+b.getString("product_id")+"' AND outlet_id='"+OutletId+"' and _id='"+id+"'");
					Log.e("1---",""+"UPDATE ncp_returns SET isStored = '0', quantity=quantity-"+qty+", provide_quantity=provide_quantity+"+qty+" WHERE product_id="+ProductId+" AND outlet_id='"+OutletId+"' and _id='"+id+"'");
					Log.e("1---",""+"UPDATE ncp_stocks SET isStored = '0', quantity=quantity-"+qty+" WHERE product_id='"+b.getString("product_id")+"'");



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

	private void createMemo(String remainQty) {
		ArrayList<HashMap<String, String>> data = adapterNcpReplacementList.getData();
		if (data.size()>0) {

			NcpMemoHelper ncpMemoHelper = new NcpMemoHelper( this);

			Double total_vat = 0.00;
			for (int i = 0; i < data.size(); i++) {
				HashMap<String, String> map = data.get(i);
				total_vat+=calculateVat( map.get("price"), map.get("vat"),map.get("qty"),map.get("product_id"));
				String qty = ncpMemoHelper.ConvertToDispencer(map.get("product_id"),map.get("qty"),ncpMemoHelper.getBaseUnit(map.get("product_id")));
				UpdateVan(map.get("product_id"),qty);
				ncpMemoHelper.CreateNcpMemoDetails(new NcpMemoDetails(memo_no, map.get("product_id"), map.get("vat"), map.get("price"), map.get("qty")));
			}

			ncpMemoHelper.CreateNcpMemo(new NcpMemo(memo_no, OutletId, "", challan_no, getCurrentDateTime(), providedAmount.getText().toString().trim(), getCurrentDate(),"0",total_vat.toString(),remainQty));
		}else {

			Toast.makeText(this,"Please Select Product First",Toast.LENGTH_LONG).show();
		}

	}


	public void setupqty (){
		availQuantity = getVanStock(product_id.get(spPosition));
	}






	private Double calculateVat(String general_price, String vatvalue, String quantity, String product_id) {
		String vatval = "";
		if (vatvalue.equals("null")) {
			vatval = "0.00";
		} else {
			vatval = vatvalue;
		}

		Double vatvalues = Double.parseDouble(vatval);
		vatvalues = vatvalues + 100;


		Double product_price = Double.parseDouble(general_price);
		if (discountmap.get(product_id) != null) {
			Log.e("product_priceb" + product_id, product_price + "");
			product_price = product_price - Double.parseDouble(discountmap.get(product_id));
			Log.e("product_pricea" + product_id, product_price + "");
		}
		Double vatprice = product_price - product_price * 100 / vatvalues;
		Double totalvat = vatprice * Double.parseDouble(quantity);
		return totalvat;
	}


	@SuppressLint("LongLogTag")
	public void UpdateVan(String product_id, String quantity) {
		String checkAmount = "SELECT quantity,current_inventory_id,batch_no,expire_date,_id FROM van_stocks WHERE product_id= " + product_id + " AND so_id=" + getPreference("SO") + " AND quantity > 0 Order By  expire_date";
		Log.e("checkAmount1", checkAmount + "  " + quantity);
		Cursor cursor = db.rawQuery(checkAmount);
		double SellQuantity = Double.parseDouble(quantity);

		if (cursor != null) {
			if (cursor.moveToFirst()) {
				do {
					String inventoryID = cursor.getString(1);
					Log.e("Stock Amount1:", cursor.getString(0));
					Log.e("Inventory ID1:", cursor.getString(1));
					TempData.CurrentInventoryID = cursor.getString(1);
					double StrockQuantity = Double.parseDouble(cursor.getString(0));
					int _id = Integer.parseInt(cursor.getString(4));



					// int current_inventory_id = Integer.parseInt(cursor.getString(1));
					String quantity_value = cursor.getString(0);
					String batch_no = cursor.getString(2);
					String expire_date = cursor.getString(3);
					Log.e("MemoExp", TempData.CurrentInventoryID + "->" + product_id + "->" + quantity_value + "->" + batch_no + "->" + expire_date);
					double consumedQuantity = 0.0;

					if (SellQuantity != 0) {
						String UpdateQunatity = "";
						if (StrockQuantity >= SellQuantity) {
							UpdateQunatity = String.valueOf(StrockQuantity - SellQuantity);
							consumedQuantity = SellQuantity;
							SellQuantity = 0;
							Log.e("updateqtyoldinconditionif", StrockQuantity + " SellQuantity  " + SellQuantity + " product_id  " + product_id + "UpdateQunatity " + UpdateQunatity + "   consumedQuantity" + consumedQuantity);
						} else {
							UpdateQunatity = String.valueOf("0");
							SellQuantity = SellQuantity - StrockQuantity;
							consumedQuantity = StrockQuantity;
							Log.e("updateqtyoldinconditionelse", StrockQuantity + " SellQuantity  " + SellQuantity + " product_id  " + product_id + "UpdateQunatity " + UpdateQunatity + "   consumedQuantity" + consumedQuantity);
						}

						//------------------bappy------
						MemoDetailsBatchExp(TempData.CurrentInventoryID, product_id, "" + consumedQuantity, batch_no, expire_date);
						Log.e("updateqtyold", StrockQuantity + " SellQuantity  " + quantity + " product_id  " + product_id + "UpdateQunatity " + UpdateQunatity);

						UpdateQunatity = ParentActivity.UpdateVanQuntityMinus(consumedQuantity, StrockQuantity, product_id, db);

						String update = "UPDATE van_stocks SET quantity=" + UpdateQunatity + " WHERE product_id=" + product_id + " AND so_id=" + getPreference("SO") + " AND current_inventory_id='" + inventoryID + "' AND _id=" + _id;
						Log.e("update", update);
						db.excQuery(update);
					}

				} while (cursor.moveToNext());
			}
		}
		Cursor cursor1 = db.rawQuery(checkAmount);

		if (cursor1 != null) {
			if (cursor1.moveToFirst()) {
				do {
					Log.e("Current Stock:", cursor1.getString(0));

				} while (cursor1.moveToNext());
			}
		}


	}

	public void MemoDetailsBatchExp(String current_inventory_id, String product_id, String qunatity, String batch_no, String expire_date) {


		Log.e("CurrentInventoryID", TempData.CurrentInventoryID);
		HashMap<String, String> map = new HashMap<String, String>();
		map.put("memo_no", memo_no);
		map.put("current_inventory_id", current_inventory_id);
		map.put("product_id", product_id);
		map.put("quantity", qunatity + "");
		map.put("batch_no", batch_no);
		map.put("expire_date", expire_date);
		db.InsertTable(map, "memo_details_batch_exp");



	}

	private String getMemoNo(){
	final Calendar c = Calendar.getInstance();
	int year1 = c.get(Calendar.YEAR);
		int month1 = c.get(Calendar.MONTH);
		int day1 = c.get(Calendar.DAY_OF_MONTH);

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
	String date = year1 + "-" + month + "-" + day;

	return  "NCP"+getPreference("SO") + year + day + month + getCurrentTime24ForMemo();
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
		ArrayList<String> products = new ArrayList<>();
		product_name.clear();
		product_id.clear();

		product_name.add(productname);
		product_id.add(productid);

		Cursor c = db.rawQuery("select replacement_product_id from "+DatabaseHandler.TABLE_NCP_PRODUCT_REPLACEMENT+" where from_product_id='"+productid+"'");
       c.moveToFirst();
		if (c!=null && c.getCount()>0){
			isReplaceByValue = true;
			if (c.getString(0).contains(",") && !c.getString(0).equalsIgnoreCase("")) {

				products.addAll(Arrays.asList(c.getString(0).split(",")));
			}else {
				products.add(c.getString(0));
			}
		}

		if (!isReplaceByValue) {
			ArrayList<String> childParent = getChildParentProduct(productid);
			products.addAll(childParent);
		}
			for (int i = 0; i < products.size(); i++) {
				Log.e("Products", products.get(i) + " " + getProductName(products.get(i)));
				if (getVanStock(products.get(i)) > 0) {
					product_name.add(getProductName(products.get(i)));
					product_id.add(products.get(i));
				}

			}


		ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(ReturnManagementDetailsActivity.this,R.layout.spinner_text, product_name);
		dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
		productSp.setAdapter(dataAdapter);

		productSp.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
			@Override
			public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
				spPosition = i;
				ProductId = product_id.get(i);
				unitprice.setText(getProductPrice(product_id.get(i))+"");
				availQuantity = getVanStock(ProductId);
			}

			@Override
			public void onNothingSelected(AdapterView<?> adapterView) {

			}
		});


	}

	private ArrayList<String> getChildParentProduct(String productid) {

		ArrayList<String> products =new ArrayList<>();

		Cursor c = db.rawQuery("Select product_id from products where parent_id='"+productid+"'");
		c.moveToFirst();

		if (c!=null && c.getCount()>0){
			for (int i = 0 ; i<c.getCount() ; i++){
				products.add(c.getString(0));
			}
		}

		Cursor c1 = db.rawQuery("Select parent_id from products where product_id='"+productid+"'");
		c1.moveToFirst();

		if (c1!=null && c1.getCount()>0){
			for (int i = 0 ; i<c1.getCount() ; i++){
				products.add(c1.getString(0));
			}
		}




		return products;
	}


	private Double getVanStock(String productId) {

		Double qty = 0.00;
		Cursor c =db.rawQuery("select SUM(quantity) from van_stocks where product_id='"+productId+"'");


		c.moveToFirst();

		if (c!=null && c.getCount()>0){

			if (c.getString(0)!=null)
				qty=c.getDouble(0);
		}
		Log.e("van_stocks","select SUM(quantity) from van_stocks where product_id='"+productId+"'"+qty+"");

		qty=Double.parseDouble(helper.convertToBaseUnit(productId,String.valueOf(qty),helper.getsaleUnit(productId)));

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
				Log.e("getcartQty",map.get("qty"));
				return Double.parseDouble(map.get("qty"));
			}
		}

		return 0.00;
	}

	private Double getTotalcartQty() {
		ArrayList<HashMap<String,String>> list  = adapterNcpReplacementList.getData();
		if (list==null){
			return 0.00;
		}
		Double total_qty = 0.00;
		for (int i = 0 ; i<list.size() ; i++){

			HashMap<String,String> map = list.get(i);

			total_qty += Double.parseDouble(map.get("qty"));

		}

		return total_qty;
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
			if (!c.getString(1).equalsIgnoreCase("null"))
				vat=c.getString(1);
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
