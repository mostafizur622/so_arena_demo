package com.arena.smc.sales;

import java.net.NetworkInterface;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Random;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import com.arena.smc.HelperClass.NcpMemoHelper;
import com.arena.smc.adaper.AdapterForNCPStatus;
import com.arena.smc.adaper.AdapterForVanStatus;
import com.arena.smc.adaper.MarketReturnProductAdaper;
import com.arena.smc.util.ParentActivity;
import com.arena.smc.util.URL;

import android.app.Activity;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.AsyncTask;
import android.os.Bundle;
import android.telephony.TelephonyManager;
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
import android.widget.Toast;

public class NCPSendToASOActivity extends ParentActivity implements OnClickListener {
	
	
	  public ProgressDialog pDialog112;
	TextView  DateTv;
	private Button btnBack, btnHome;
	TextView HeaderTitleTv, CodeNoTv;
	
	ListView listViewMiniStore;
	SimpleCursorAdapter adapter;
	String  date="";
	URL URL;
	ArrayList<String> ProductTypeID=new ArrayList<String>();
	ArrayList<String> ProductTypeName=new ArrayList<String>();
	String _ProductTypeID;
	
	ArrayList<String> ProductID=new ArrayList<String>();
	ArrayList<String> ProductName=new ArrayList<String>();
	String _ProductID;
	String tempID;
	Spinner ProductCategorySp,ProductNameSp;
	MarketReturnProductAdaper dataAdapter = null;
	
	AdapterForNCPStatus adapter1=null;
	DatabaseHandler db;
	Button btnSent;
	TelephonyManager telephonyManager;
	String MAC_Number;
	String response="";
	
	@SuppressWarnings("deprecation")
	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		requestWindowFeature(Window.FEATURE_NO_TITLE);
		setContentView(R.layout.ncp_send_to_aso);
		TextView txtUser=(TextView)findViewById(R.id.txtUser);
		txtUser.setText(getPreference("UserName"));
		db=new DatabaseHandler(this);
		URL = new URL(this);
		MAC_Number = getPreference("mac_number");

		listViewMiniStore = (ListView)findViewById(R.id.listMiniStore);
		
		
		DateTv = (TextView)findViewById(R.id.DateTxt);
		
		

		HeaderTitleTv = (TextView)findViewById(R.id.txtTitleName);
		CodeNoTv = (TextView)findViewById(R.id.txtSOCode);
		HeaderTitleTv.setText("NCP Product To ASO");
		CodeNoTv.setText(getPreference("SO"));
		
		initiateButtons(btnBack, R.id.btn_back);
		initiateButtons(btnHome, R.id.btn_home); 
		

		DisplayMetrics dm = new DisplayMetrics();
		getWindowManager().getDefaultDisplay().getMetrics(dm);
		int width=dm.widthPixels/15;
		
		
		
		btnSent=(Button)findViewById(R.id.btnSent);
		ProductCategorySp = (Spinner)findViewById(R.id.spProductCategory);
		ProductNameSp = (Spinner)findViewById(R.id.spProductName);
		
		
		DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
		Date date = new Date();
		DateTv.setText(DateFormatedConverter(dateFormat.format(date)));
		
		ProductNameParse();
		ProductDetails("0");
		ProductNameSp.setOnItemSelectedListener(new OnItemSelectedListener() {
			
			@Override
			public void onItemSelected(AdapterView<?> arg0, View arg1,
					int arg2, long arg3) {
				// TODO Auto-generated method stub
				
				_ProductID = ProductID.get(arg2);
				try {
					ProductDetails(_ProductID);
				} catch (Exception e) {
					// TODO: handle exception
				}
			}
			
			@Override
			public void onNothingSelected(AdapterView<?> arg0) {
				// TODO Auto-generated method stub
				
			}
		});
		
		   btnSent.setOnClickListener(new OnClickListener() {
				
				@Override
				public void onClick(View v) {
					// TODO Auto-generated method stub
					if(isInternetOn())
					{
						new ProdcutReturn_Table().execute();
						
//						Toast.makeText(NCPSendToASOActivity.this, "NCP Return Send Successfully", 1000).show();
					}
					else
					Toast.makeText(NCPSendToASOActivity.this, "You have no internet!", Toast.LENGTH_LONG).show();
				}
			});
		
	}
	


	
	private void ProductNameParse()
	{
		ProductID.clear();
		ProductName.clear();
		ProductID.add("0");
		ProductName.add("All");
		Cursor c = db.rawQuery("SELECT * FROM products group by product_id");
			
			ArrayList<HashMap<String,String>> ListProductInfo=new ArrayList<HashMap<String,String>>();
			
			if (c != null) {
				if (c.moveToFirst()) {
					do {

						String product_id = c.getString(c.getColumnIndex("product_id"));
						String product_name = c.getString(c.getColumnIndex("product_name"));
	                    HashMap<String,String> mp=new HashMap<String,String>();
	                    mp.put("product_id", product_id);
	                    mp.put("product_name", product_name);
	                    ListProductInfo.add(mp);

					} while (c.moveToNext());
				}

				ListProductInfo=reOrder(ListProductInfo);
				for(int i=0;i<ListProductInfo.size();i++)
				{
					ProductID.add(ListProductInfo.get(i).get("product_id"));
					ProductName.add(ListProductInfo.get(i).get("product_name"));
				}

			ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(NCPSendToASOActivity.this,R.layout.spinner_text, ProductName);
			dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
			ProductNameSp.setAdapter(dataAdapter);
			
		}
		
	}
//	private void ProductDetails()
	private void ProductDetails(String productId)
	{
		
		Cursor c1;
		String query;
		if(productId.equals("0"))
			query="SELECT P.product_name, NR.batch_no, NR.unit, NR.expire_date, (NR.quantity+NR.provide_quantity) as quantity, NR.product_id FROM ncp_returns NR LEFT JOIN products P ON(NR.product_id=P.product_id) WHERE NR.isPushed=0";
		else
			query="SELECT P.product_name, NR.batch_no, NR.unit, NR.expire_date, (NR.quantity+NR.provide_quantity) as quantity, NR.product_id FROM ncp_returns NR LEFT JOIN products P ON(NR.product_id=P.product_id) WHERE NR.product_id='"+productId+"' AND NR.isPushed=0";
	
		c1=db.rawQuery(query);
		Log.e("query",".............."+query );
		Log.e("queryCount",".............."+c1.getCount() );

		
		ArrayList<HashMap<String,String>> productList=new ArrayList<HashMap<String,String>>();
	    if(c1!=null)
	    {
	    	if(c1.moveToFirst())
	    	{
	    		do{
	    			
	    			if(!c1.getString(4).equalsIgnoreCase("0")&&!c1.getString(4).equalsIgnoreCase(""))
	    			{
	    			HashMap<String,String> map=new HashMap<String,String>();
    			    map.put("product_name", c1.getString(0));
	    			map.put("batch_no", c1.getString(1));
	    			map.put("unit", c1.getString(2));
	    			map.put("expire_date", c1.getString(3));
	    			map.put("product_quantity", c1.getString(4));
	    			map.put("product_id", c1.getString(5));

	    			productList.add(map);
	    			
	    			Log.e("batch_no", c1.getString(1));
	    			Log.e("ProductName", c1.getString(0));
	    			Log.e("product_id", productId);
	    			Log.e("unit", c1.getString(2));
	    			Log.e("product_quantity", c1.getString(3));
	    			}
  			
  		}while(c1.moveToNext());
	    	}
	    }
		
	    adapter1=new AdapterForNCPStatus(getApplicationContext(), productList);
		listViewMiniStore.setAdapter(adapter1);

	}

	
	
	
	class ProdcutReturn_Table extends AsyncTask<String, String, String> {
		@Override
		protected void onPreExecute() {
			super.onPreExecute();

			pDialog112 = new ProgressDialog(NCPSendToASOActivity.this);
			pDialog112.setMessage("Product Return updating. Please wait.....");
			pDialog112.requestWindowFeature(Window.FEATURE_NO_TITLE);
			pDialog112.setIndeterminate(false);
			pDialog112.setCancelable(false);
			pDialog112.show();
			
		}


		@Override
		protected String doInBackground(String... args) {

			try {
				String url=URL.NCPCreatetReturnChallan;
				
				Log.e("url", url);

				String requestjson = ProductReturnList();
				Log.e("requestjson",requestjson);
				response= JsonParse.makeServiceCall(url, requestjson);
				
				Log.e("responseCreateNewMarket", ""+response);

			} catch (Exception e) {
			}

			return null;
		}

		@Override
		protected void onPostExecute(String file_url) {

			runOnUiThread(new Runnable() {
				@Override
				public void run() {

					Log.e("responseCreateNewMarket", response);
					
					
					try{

						if (response != null ) 
						{
							JSONObject jsonObj = new JSONObject(response);
							JSONObject return_challan=jsonObj.getJSONObject("return_challan");
							if(return_challan.getString("status").equalsIgnoreCase("1"))
							{
								for (int i=0;i<return_challan.getJSONArray("temp_id").length();i++) {
									String query = "UPDATE ncp_returns SET isPushed=1 where isPushed=0 and temp_id='"+ return_challan.getJSONArray("temp_id").getString(i)+"'";
									db.excQuery(query);
									Log.e("NCP Tbl Update",query);
								}
								Toast.makeText(NCPSendToASOActivity.this, return_challan.getString("message"), Toast.LENGTH_LONG).show();

							}

						}		

						
					}catch(Exception e){Toast.makeText(NCPSendToASOActivity.this, Constants.SERVER_MESSAGE, Toast.LENGTH_LONG).show();}
				}
				});
			pDialog112.dismiss();
			new AsyncNcpMemoPush().execute();
			
		}
			}
		

   

	public String ProductReturnList() throws JSONException {
		JSONArray list = new JSONArray();
		JSONObject parrentObject = new JSONObject();


		Random rnd = new Random();
		int n = 100000 + rnd.nextInt(900000);

		DateFormat dateFormat = new SimpleDateFormat("MMddHHmmss");
		Calendar cal = Calendar.getInstance();

		tempID  ="NCP"+getPreference("SO")+dateFormat.format(cal.getTime());

		db.excQuery("update ncp_returns set temp_id='"+tempID+"' Where isPushed=0 and temp_id is NULL");


		Cursor cursort= db.rawQuery("select DISTINCT temp_id from ncp_returns where isPushed=0");
		Log.e("cursort","select DISTINCT temp_id from ncp_returns where isPushed=0");

		cursort.moveToFirst();
		Log.e("requestjson",cursort.getCount()+"");
		Log.e("cursort","update ncp_returns set temp_id='"+tempID+"' Where isPushed=0 and temp_id='Null'");
		if (cursort.getCount()>0) {

			do{

			String remarks_type="0";
			JSONObject parrentData = new JSONObject();

			Cursor c2 = db.rawQuery("SELECT * FROM ncp_returns WHERE temp_id='"+cursort.getString(0) +"'");
			Log.e("c2","SELECT * FROM ncp_returns WHERE temp_id='"+cursort.getString(0) +"'");


			try {


				JSONArray challanDetails = new JSONArray();

				String statusID = "";
				String challan_date = "";
				String challan_no = "";
				String update_at = "";
				Log.e("return Challan Count:", "" + c2.getCount());
				String remarks = "";
				if (c2 != null) {
					if (c2.moveToFirst()) {
						do {


							remarks = c2.getString(c2.getColumnIndex("remarks"));
							Log.e("product_id......", c2.getString(c2.getColumnIndex("product_id")));
							JSONObject obChallanDetails = new JSONObject();

							obChallanDetails.put("product_id", c2.getString(c2.getColumnIndex("product_id")));
							obChallanDetails.put("quantity", String.valueOf(c2.getDouble(c2.getColumnIndex("quantity"))+c2.getDouble(c2.getColumnIndex("provide_quantity"))));
							obChallanDetails.put("measurement_unit", c2.getString(c2.getColumnIndex("unit")));
							obChallanDetails.put("batch_no", c2.getString(c2.getColumnIndex("batch_no")));
							obChallanDetails.put("expire_date", c2.getString(c2.getColumnIndex("expire_date")));
							obChallanDetails.put("remarks", c2.getString(c2.getColumnIndex("remarks")));
							remarks_type= c2.getString(c2.getColumnIndex("remarks_type"));

							challan_date = c2.getString(c2.getColumnIndex("challan_date"));
							challan_no = c2.getString(c2.getColumnIndex("challan_no"));
							update_at = c2.getString(c2.getColumnIndex("updated_at"));
							challanDetails.put(obChallanDetails);

							Log.e("Details:", challanDetails.toString());


						} while (c2.moveToNext());
					}

				}


				if (c2.getCount() >= 1) {
					parrentData.put("challan_details", challanDetails);
					parrentData.put("remarks_type", remarks_type);
					parrentData.put("challan_date", getCurrentDate());
					parrentData.put("temp_id", cursort.getString(0));
					parrentData.put("challan_create_time", update_at);
					parrentData.put("challan_no", challan_no);
					parrentData.put("store_id", getPreference("Store_Id"));
					parrentData.put("office_id", getPreference("Office_Id"));


					list.put(parrentData);


				}

			} catch (JSONException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
			}while (cursort.moveToNext());

			parrentObject.put("challan_list", list);
			parrentObject.put("mac", MAC_Number);
			parrentObject.put("so_id", getPreference("SO"));
		}
       
        Log.e("PRODUCT_RETURN LIST", parrentObject.toString());
		return parrentObject.toString();
	}
	String responsPayment;
	class AsyncNcpMemoPush extends AsyncTask<String, String, String> {
		@Override
		protected void onPreExecute() {
			super.onPreExecute();

			pDialog112 = new ProgressDialog(NCPSendToASOActivity.this);
			pDialog112.setMessage(" Please wait.....");
			pDialog112.requestWindowFeature(Window.FEATURE_NO_TITLE);
			pDialog112.setIndeterminate(false);
			pDialog112.setCancelable(false);
			pDialog112.show();
		}

		@Override
		protected String doInBackground(String... args) {


			try {

				String url = URL.CREATE_NCP_MEMO;



				NcpMemoHelper mh = new NcpMemoHelper(NCPSendToASOActivity.this);

				responsPayment = JsonParse.makeServiceCall(url,mh.generatePushJson().toString());
				Log.e("Ncp_memo_create: ", responsPayment);
				JSONObject jsonObject=new JSONObject(responsPayment);
				JSONObject responseObject= jsonObject.getJSONObject("memo");
				if (responseObject.getString("status").equalsIgnoreCase("1")){
					db.excQuery("update ncp_memo set is_pushed='1' WHERE is_pushed = 0");
				}

			} catch (Exception e) {
			}

			return null;
		}

		@Override
		protected void onPostExecute(String file_url) {

			runOnUiThread(new Runnable() {
				@Override
				public void run() {

					try {

						if (responsPayment != null) {

							Log.e("responsPaymentpayment ", responsPayment);
							JSONObject jsonObj = new JSONObject(responsPayment);
							if (jsonObj.getJSONObject("credit_collection").getString("status").equalsIgnoreCase("1")) {
								String UpdateQuery = "UPDATE credit_collections SET isPushed=1 WHERE isPushed=0";
								db.excQuery(UpdateQuery);
							}

						} else {
							Log.e("ServiceHandler", "Couldn't get any data from the url");
						}


					} catch (Exception e) {/*Toast.makeText(getApplicationContext(), Constants.SERVER_MESSAGE, 1000).show();*/}

					pDialog112.dismiss();
				}
			});

			new ProdcutReplacementToOutlet_Table().execute();
		}

	}
	class ProdcutReplacementToOutlet_Table extends AsyncTask<String, String, String> {
		@Override
		protected void onPreExecute() {
			super.onPreExecute();

			pDialog112 = new ProgressDialog(NCPSendToASOActivity.this);
			pDialog112.setMessage("Product Replacement To Outlet. Please wait.....");
			pDialog112.requestWindowFeature(Window.FEATURE_NO_TITLE);
			pDialog112.setIndeterminate(false);
			pDialog112.setCancelable(false);
			pDialog112.show();
		}


		@Override
		protected String doInBackground(String... args) {

			try {
				String url = URL.NCPCOLLECTION;

				Log.e("url12", url);

//				String memo_no1="";

				JSONObject ob = new JSONObject();
				JSONArray arrJson = new JSONArray();

				String query = "SELECT *FROM ncp_returns WHERE isStored=0";
				Cursor c2 = db.rawQuery(query,null);
				int count2 = c2.getCount();

				if (c2 != null) {
					if (c2.moveToFirst()) {
						do {
							try {
								// Create the JSON object for each record
								JSONObject ob1 = new JSONObject();

								// Check if the market_id is null or "null" in string
								String market_id = c2.getString(2);
								if ("null".equalsIgnoreCase(market_id)) {
									market_id = "";  // Assign an empty string if it's "null"
								}

								// Fetch values from the cursor and assign them to variables
								String outlet_id = c2.getString(3);
								String challan_no = c2.getString(4);
								String challan_date = c2.getString(5);
								String product_id = c2.getString(6);
								String quantity = c2.getString(8);
								String provide_quantity = c2.getString(9);
								String unit = c2.getString(10);
								String batch_no = c2.getString(11);
								String expire_date = c2.getString(12);
								String product_category_id = c2.getString(13);
								String remarks = c2.getString(14);
								String isPushed = c2.getString(15);
								String remarks_type = c2.getString(c2.getColumnIndex("remarks_type"));
								String updated_at = c2.getString(c2.getColumnIndex("updated_at"));

								// Fill the JSON object with data
								ob1.put("so_id", getPreference("SO"));
								ob1.put("market_id", market_id);
								ob1.put("outlet_id", outlet_id);
								ob1.put("challan_no", challan_no);
								ob1.put("challan_date", challan_date);
								ob1.put("product_id", product_id);
								ob1.put("batch_no", batch_no);
								ob1.put("exp_date", expire_date);
								ob1.put("unit_id", unit);
								ob1.put("product_category_id", product_category_id);
								ob1.put("collected_qty", quantity);
								ob1.put("return_qty", provide_quantity);
								ob1.put("remarks", remarks);
								ob1.put("remarks_type", remarks_type);
								ob1.put("isPushed", isPushed);
								ob1.put("challan_create_time", updated_at);

								// Add the current JSON object to the JSON array
								arrJson.put(ob1);

							} catch (JSONException e) {
								// Log any issues when creating JSON objects
								Log.e("JSONException", "Error creating JSON object: " + e.getMessage());
							} catch (Exception e) {
								// Log any other errors
								Log.e("Error", "Error processing row: " + e.getMessage());
							}
						} while (c2.moveToNext());
					}
				}

// Now, put the array into the final object
				try {
					ob.put("ncp_collection", arrJson);
					ob.put("mac", MAC_Number);
					ob.put("so_id", getPreference("SO"));
				} catch (JSONException e) {
					// Log any issues while putting data into the final object
					Log.e("JSONException", "Error adding to final JSON: " + e.getMessage());
				}

// Log the resulting JSON
				Log.e("ncp_collection", "ncp_collection: " + ob.toString());

				response = JsonParse.makeServiceCall(url, ob.toString());

				Log.e("responseNCP COLLECTION", "" + response);

			} catch (Exception e) {
			}

			return null;
		}

		@Override
		protected void onPostExecute(String file_url) {

			runOnUiThread(new Runnable() {
				@Override
				public void run() {

					Log.e("response NCP COLLECTION", response);


					try {

						if (response != null) {
							JSONObject jsonObj = new JSONObject(response);
							JSONObject ncp_collection = jsonObj.getJSONObject("ncp_collection");
							if (ncp_collection.getString("status").equalsIgnoreCase("1")) {
								db.excQuery("UPDATE ncp_returns SET isStored=1");
							}

						}


					} catch (Exception e) {
						//pDialog112.dismiss();
						Toast.makeText(NCPSendToASOActivity.this, Constants.SERVER_MESSAGE, Toast.LENGTH_LONG).show();
					}
				}
			});

			pDialog112.dismiss();
			Intent idd = new Intent(NCPSendToASOActivity.this, SO_Product_Return_NCP_ListActivity.class);
			startActivity(idd);
			finish();

		}
	}
	

	
	public final boolean isInternetOn() {
		ConnectivityManager connec =  (ConnectivityManager)getSystemService(Context.CONNECTIVITY_SERVICE); 
		if ( connec.getNetworkInfo(0).getState() == NetworkInfo.State.CONNECTED ||
				connec.getNetworkInfo(0).getState() == NetworkInfo.State.CONNECTING ||
				connec.getNetworkInfo(1).getState() == NetworkInfo.State.CONNECTING ||
				connec.getNetworkInfo(1).getState() == NetworkInfo.State.CONNECTED ) {
			return true;
		} else if ( connec.getNetworkInfo(0).getState() == NetworkInfo.State.DISCONNECTED ||  connec.getNetworkInfo(1).getState() == NetworkInfo.State.DISCONNECTED  ) {
			return false;
		}
		return false; 
	}
	
	@Override
	public boolean onKeyDown(int keyCode, KeyEvent event) {
		// TODO Auto-generated method stub
		if(keyCode==KeyEvent.KEYCODE_BACK)
		{
			Intent idd = new Intent(NCPSendToASOActivity.this, SO_Product_Return_NCP_ListActivity.class);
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

			Intent idd = new Intent(NCPSendToASOActivity.this, SO_Product_Return_NCP_ListActivity.class);
			startActivity(idd);
			finish();
		}

		else if(v.getId()==R.id.btn_home){ 
			Intent intent = new Intent(NCPSendToASOActivity.this, MainActivity.class);
			startActivity(intent);
			finish();  
		}

	}


}
