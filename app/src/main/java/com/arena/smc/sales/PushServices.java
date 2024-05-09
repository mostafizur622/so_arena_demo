package com.arena.smc.sales;

import android.app.Activity;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.SharedPreferences.Editor;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.AsyncTask;
import android.preference.PreferenceManager;
import android.telephony.TelephonyManager;
import android.util.Log;
import android.view.Window;
import android.widget.TextView;
import android.widget.Toast;

import com.arena.smc.util.GetJson;
import com.arena.smc.util.URL;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;

public class PushServices {

	String response="";
	String responseCreateNewMarket="";
	String responseCreateNewOutlet;
	String responseReceivedProduct;
	String responseMemos;
	String responseOutOfVisit;
	String responsCreateClinic;
	String responsPostDeposit;
	String responsPayment;

	String DoctorRegiList;
	String DoctorVisitList;
	String CreateNewMarketVisitList;
	String CreateNewOutletVisitList;
	String ReceivedProductVisitList;
	String MemosList;
	String SO_Send_MsgList;
	String OutOfVisitList;
	String CreateClinicList;
	String PostDepositList;

	char Qtation='"';
	String memo_no="";

	URL URL;
	ProgressDialog pDialog;

	DatabaseHandler_extra db;
	Context context;
	TextView loadingName;
	Activity ac;

	TelephonyManager telephonyManager;
	String MAC_Number;
	String userId="", TerritoryId="";
	static String StoreId="";
	String SO="";
	String OfficeID="";

	ArrayList<HashMap<String, String>> ItemListFromDB = new ArrayList<HashMap<String, String>>();

	public PushServices(Context context,Activity activity) {

		context=context;
		db=new DatabaseHandler_extra(context);
		ac=activity;
		URL = new URL(context);
		MAC_Number = getPreference("mac_number");
	}


	public void CallServices()
	{

		MAC_Number = getPreference("mac_number");
		/*db.deleteAllRow("products");
		db.deleteAllRow("product_combinations");
		db.deleteAllRow("product_prices");*/

		userId=getPreference("UserId");

		TerritoryId = getPreference("Territory_Id");
		Log.e("pteritory",getPreference("Territory_Id"));
		StoreId = getPreference("Store_Id");
		SO = getPreference("SO");
		OfficeID = getPreference("Office_Id");


		savePreference("last_syn_time", System.currentTimeMillis()+"");
		new TotalNumberOfMemo().execute();

		//		  new UpdatePushTime().execute("");
		Log.e("Execute Service", "Yes");
	}




	class TotalNumberOfMemo extends AsyncTask<String, String, String> {
		@Override
		protected void onPreExecute() {
			super.onPreExecute();

			pDialog = new ProgressDialog(ac);
			pDialog.setMessage("Total number Of Memo sync. Please wait.....");
			pDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
			pDialog.setIndeterminate(false);
			pDialog.setCancelable(false);
			pDialog.show();
		}

		@Override
		protected String doInBackground(String... args) {

			try {
				String url=URL.TotalMemoPush;
				int count=0;
				JSONObject obJson=new JSONObject();
				Cursor c=db.rawQuery("SELECT * FROM memos WHERE memo_date='"+getCurrentDate()+"'");
				Log.e("Total Memo Query:", "SELECT * FROM memos WHERE memo_date='"+getCurrentDate()+"'");
				if(c.getCount()>0)
				{
					count=c.getCount();
					obJson.put("total_memo", String.valueOf(count));
					obJson.put("so_id", getPreference("SO"));
					obJson.put("date", getCurrentDate());
					obJson.put("mac", MAC_Number);
				}

				Log.e("total_num_memo json:", obJson.toString());
				response=JsonParse.makeServiceCall(url, obJson.toString());

				Log.e("UPDATE memo total RESPONSE:", response);

			} catch (Exception e) {
			}

			return null;
		}

		@Override
		protected void onPostExecute(String file_url) {

			ac.runOnUiThread(new Runnable() {
				@Override
				public void run() {


					try{

					}catch(Exception e){Toast.makeText(ac, Constants.SERVER_MESSAGE, 1000).show();}
				}
			});
			pDialog.dismiss();

			new RecevingAcknowledgment().execute();


		}

	}

	//.........................................................CHALLAN RECEIVE ACK PUSH.................................................
	String challanResponse="";
	class RecevingAcknowledgment extends AsyncTask<String, String, String> {
		@Override
		protected void onPreExecute() {
			super.onPreExecute();

			pDialog = new ProgressDialog(ac);
			pDialog.setMessage(" Please wait.....");
			pDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
			pDialog.setIndeterminate(false);
			pDialog.setCancelable(false);
			pDialog.show();
		}

		@Override
		protected String doInBackground(String... args) {

			try {
				String url=URL.Challan_Received;

				JSONArray arrChallan=new JSONArray();

				String query="SELECT * FROM challan WHERE isAck=0 AND received_date!='null'";
				Cursor c=db.rawQuery(query);
				if(c!=null)
				{
					if(c.moveToNext())
					{
						do{
							JSONObject obChallan=new JSONObject();
							obChallan.put("received_date", c.getString(c.getColumnIndex("chalan_date")));
							obChallan.put("so_id", getPreference("SO"));
							obChallan.put("store_id", getPreference("Store_Id"));
							obChallan.put("challan_id", c.getString(c.getColumnIndex("chalan_id")));

							JSONArray arrDetail=new JSONArray();
							Cursor c1=db.rawQuery("SELECT * FROM challan_details WHERE chalan_id='"+c.getString(c.getColumnIndex("chalan_id"))+"'");
							if(c1!=null)
							{
								if(c1.moveToFirst())
								{
									do{
										JSONObject obDetails=new JSONObject();
										obDetails.put("product_id", c1.getString(c1.getColumnIndex("product_id")));
										obDetails.put("unit", c1.getString(c1.getColumnIndex("unit")));
										obDetails.put("quantity", c1.getString(c1.getColumnIndex("quantity")));
										obDetails.put("batch",c1.getString(c1.getColumnIndex("batch_no")));
										arrDetail.put(obDetails);

									}while(c1.moveToNext());
								}
							}

							obChallan.put("challan_details", arrDetail);
							arrChallan.put(obChallan);

						}while(c.moveToNext());
					}

				}


				JSONObject obJson=new JSONObject();
				obJson.put("challan_list", arrChallan);
				obJson.put("mac", MAC_Number);
				obJson.put("so_id",getPreference("SO"));
				Log.e("challan json:", obJson.toString());
				challanResponse=JsonParse.makeServiceCall(url, obJson.toString());


			} catch (Exception e) {
			}

			return null;
		}

		@Override
		protected void onPostExecute(String file_url) {

			ac.runOnUiThread(new Runnable() {
				@Override
				public void run() {


					try{

						if (challanResponse != null) 
						{

							Log.e("ACKNOWLEDGEMENT general", challanResponse);
							JSONObject jsonObj = new JSONObject(challanResponse);
							JSONObject objson = jsonObj.getJSONObject("challan_received");
							if(objson.getString("status").equalsIgnoreCase("1"))
							{
								String query="";
								query="UPDATE challan SET  isAck='1' WHERE isAck='0'";
								db.excQuery(query);

							}



						}
						else 
						{
							Log.e("ServiceHandler", "Couldn't get any data from the url");
						}
					}catch(Exception e){Toast.makeText(ac, Constants.SERVER_MESSAGE, 1000).show();}
				}
			});
			pDialog.dismiss();

			new NCPChallanAcknowledgment().execute();


		}

	}



	//.........................................................NCP CHALLAN RECEIVE ACK PUSH.................................................
	String ncpchallanResponse=""; 
	class NCPChallanAcknowledgment extends AsyncTask<String, String, String> {
		@Override
		protected void onPreExecute() {
			super.onPreExecute();

			pDialog = new ProgressDialog(ac);
			pDialog.setMessage(" Please wait.....");
			pDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
			pDialog.setIndeterminate(false);
			pDialog.setCancelable(false);
			pDialog.show();
		}

		@Override
		protected String doInBackground(String... args) {

			try {
				String url=URL.Ncp_Challan_Received;

				JSONObject obParrent=new JSONObject();
				obParrent.put("so_id", getPreference("SO"));
				obParrent.put("store_id", getPreference("Store_Id"));


				JSONArray arrChallan=new JSONArray();

				String query="SELECT * FROM ncp_challan WHERE isAck=0 AND received_date!='null'";
				Cursor c=db.rawQuery(query);
				if(c!=null)
				{
					if(c.moveToNext())
					{
						do{
							JSONObject obChallan=new JSONObject();
							obChallan.put("received_date", c.getString(c.getColumnIndex("chalan_date")));
							obChallan.put("challan_id", c.getString(c.getColumnIndex("chalan_id")));
							arrChallan.put(obChallan);

						}while(c.moveToNext());
					}

				}

				obParrent.put("challan", arrChallan);

				JSONObject obJson=new JSONObject();
				obJson.put("challan_list", obParrent);
				obJson.put("mac", MAC_Number);
				obJson.put("so_id",getPreference("SO"));

				Log.e("NCP challan json:", obJson.toString());
				ncpchallanResponse=JsonParse.makeServiceCall(url, obJson.toString());


			} catch (Exception e) {
			}

			return null;
		}

		@Override
		protected void onPostExecute(String file_url) {

			ac.runOnUiThread(new Runnable() {
				@Override
				public void run() {

					try{

						if (ncpchallanResponse != null) 
						{

							Log.e("ACKNOWLEDGEMENT ", challanResponse);
							JSONObject jsonObj = new JSONObject(ncpchallanResponse);
							JSONObject objson = jsonObj.getJSONObject("challan_received");
							if(objson.getString("status").equalsIgnoreCase("1"))
							{
								String query="";
								query="UPDATE ncp_challan SET  isAck='1' WHERE isAck='0'";
								db.excQuery(query);

							}



						}
						else 
						{
							Log.e("ServiceHandler", "Couldn't get any data from the url");
						}
					}catch(Exception e){Toast.makeText(ac, Constants.SERVER_MESSAGE, 1000).show();}
				}
			});
			pDialog.dismiss();

			new AsyncCreateMarket_Table().execute();


		}

	}

	//.........................................................MARKET PUSH.................................................

	public String CreateNewMarket()
	{
		JSONObject ob=new JSONObject();
		JSONArray arrJson=new JSONArray();


		if(getPreference("PushUnPushed").equalsIgnoreCase("NO PREFERENCE"))
		{
			Cursor c = db.rawQuery("SELECT * FROM markets");
			Log.e(" all MARKET COUNT:", ""+c.getCount());

			if (c != null) {
				if (c.moveToFirst()) {

					do {						

						JSONObject ob1=new JSONObject();     
						String thana_id = c.getString(c.getColumnIndex("thana_id"));
						String location_id = c.getString(c.getColumnIndex("location_type_id"));
						String market_name = c.getString(c.getColumnIndex("market_name"));
						String address = c.getString(c.getColumnIndex("address"));
						String new_market_id = c.getString(c.getColumnIndex("market_id"));

						try
						{
							ob1.put("temp_id", new_market_id);
							ob1.put("code", "0");
							ob1.put("address", address);
							ob1.put("location_type_id", location_id);
							ob1.put("thana_id", thana_id);
							ob1.put("territory_id", TerritoryId);
							ob1.put("user_id", userId);
							ob1.put("name", market_name);
						}catch(Exception e){}

						arrJson.put(ob1);


					} while (c.moveToNext());
				}

				try {
					ob.put("market_list", arrJson);
					ob.put("mac", MAC_Number);
					ob.put("so_id",getPreference("SO") );
				} catch (JSONException e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}
			}

		}


		else
		{
			Cursor c1 = db.rawQuery("SELECT * FROM markets WHERE isPushed=0 AND market_id LIKE 'MK%'");
			Log.e("MARKET COUNT:", ""+c1.getCount());
			if (c1 != null) {
				if (c1.moveToFirst()) {

					do {			
					    JSONObject ob1=new JSONObject();
						String thana_id = c1.getString(c1.getColumnIndex("thana_id"));
						String location_id = c1.getString(c1.getColumnIndex("location_type_id"));
						String market_name = c1.getString(c1.getColumnIndex("market_name"));
						String address = c1.getString(c1.getColumnIndex("address"));
						String new_market_id = c1.getString(c1.getColumnIndex("market_id"));

						try
						{
							ob1.put("temp_id", new_market_id);
							ob1.put("code", "0");
							ob1.put("address", address);
							ob1.put("location_type_id", location_id);
							ob1.put("thana_id", thana_id);
							ob1.put("territory_id", TerritoryId);
							ob1.put("user_id", userId);
							ob1.put("name", market_name);
						}catch(Exception e){}

						arrJson.put(ob1);
					} while (c1.moveToNext());
				}

				try {
					ob.put("market_list", arrJson);
					ob.put("mac", MAC_Number);
					ob.put("so_id",getPreference("SO"));
				} catch (JSONException e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}
			} 
		}

		Log.e("MARKET-JSON", ob.toString());

		return ob.toString();
	}


	class AsyncCreateMarket_Table extends AsyncTask<String, String, String> {
		@Override
		protected void onPreExecute() {
			super.onPreExecute();

			pDialog = new ProgressDialog(ac);
			pDialog.setMessage("Market updating. Please wait.....");
			pDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
			pDialog.setIndeterminate(false);
			pDialog.setCancelable(false);
			pDialog.show();
		}


		@Override
		protected String doInBackground(String... args) {

			try {
				String url=URL.Create_Market;

				Log.e("url", url);
				Log.e("market_json:", CreateNewMarket());
				responseCreateNewMarket= JsonParse.makeServiceCall(url, CreateNewMarket());

				Log.e("responseCreateNewMarket", ""+responseCreateNewMarket);

			} catch (Exception e) {
				e.printStackTrace();
			}

			return null;
		}

		@Override
		protected void onPostExecute(String file_url) {

			ac.runOnUiThread(new Runnable() {
				@Override
				public void run() {

					Log.e("responseCreateNewMarket", responseCreateNewMarket);

					try{

						if (responseCreateNewMarket != null ) 
						{

							JSONObject jsonCreateMarket = new JSONObject(responseCreateNewMarket);


							JSONObject jsonObjMarket = jsonCreateMarket.getJSONObject("market");

							Log.e("Length Above:", "kjkkljljlkdjflk");
							if (jsonObjMarket.has("replaced_relation")) {
								JSONArray jsonObjRelation = jsonObjMarket.getJSONArray("replaced_relation");
								Log.e("Length:", ""+jsonObjRelation.length());
								for(int i=0;i<jsonObjRelation.length();i++)
								{
									JSONObject c = jsonObjRelation.getJSONObject(i);
									String  newID=   c.getString("new_id");
									String  previous_id=   c.getString("previous_id");

									Log.e("newID", newID);
									Log.e("previous_id", previous_id);
									db.update_table_with_id("markets","market_id",newID,previous_id);
									HashMap<String, String> mapMarket= new HashMap<String, String>();
									mapMarket.put("isPushed", "1");
									db.UpdateTable(mapMarket, "markets","market_id",newID);
									db.update_table_with_id("memos","market_id",newID,previous_id);
									db.update_table_with_id("outlets","market_id",newID,previous_id);
									db.update_table_with_id("temp_outlets","market_id",newID,previous_id);
									db.update_table_with_id("doctor_visit", "market_id", newID, previous_id);
									db.update_table_with_id("ncp_returns", "market_id", newID, previous_id);

									db.update_table_with_id("clinic", "market_id", newID, previous_id);

									db.update_table_with_id("visit_plans", "market_id", newID, previous_id);


								}
							}
							else
							{
								Log.e("Status:", "No Market List");

							}	

							pDialog.dismiss();
							new  AsyncCreateOutlet_Table().execute("");

						}		


					}catch(Exception e){/*Toast.makeText(getApplicationContext(), Constants.SERVER_MESSAGE, 1000).show();*/}
				}
			});
			pDialog.dismiss();



		}


	}


	//............................................................OUTLET PUSH.............................................................

	public String CreateNewOutlet()
	{
		String NewOutletJsonValue2="",NewOutletJsonValue1="",NewOutletJsonValue="";
		JSONObject ob=new JSONObject();
		JSONArray arrJson=new JSONArray();


		if(getPreference("PushUnPushed").equalsIgnoreCase("NO PREFERENCE"))
		{

			Cursor c3 = db.rawQuery("SELECT * FROM temp_outlets");
			if (c3 != null) {
				if (c3.moveToFirst()) {
					do {						
						JSONObject ob1=new JSONObject();
						String so_id = c3.getString(c3.getColumnIndex("so_id"));
						String thana_id = "";
						String market_id = c3.getString(c3.getColumnIndex("market_id"));
						String outlet_category_id = c3.getString(c3.getColumnIndex("outlet_category_id"));
						String ngo_ins_id = c3.getString(c3.getColumnIndex("ngo_ins_id"));
						String ngo_ins_name_id = "";
						String outlet_name = c3.getString(c3.getColumnIndex("outlet_name"));
						String incharge_name = "";
						String owner_name = "";
						String mobile = "";
						String address = "";
						String new_outlet_code = c3.getString(c3.getColumnIndex("outlet_code"));
						String pharma = c3.getString(c3.getColumnIndex("is_pharma_type"));
						String lat = c3.getString(c3.getColumnIndex("latitude"));
						String lang = c3.getString(c3.getColumnIndex("langitude"));
						String isNgo = c3.getString(c3.getColumnIndex("is_ngo"));

						try {

							Log.e("isNgo", isNgo);

							ob1.put("temp_id",new_outlet_code );
							ob1.put("so_id",so_id );
							ob1.put("name",outlet_name );
							ob1.put("in_charge",incharge_name );
							ob1.put("address", address);
							ob1.put("telephone", " ");
							ob1.put("mobile", mobile);
							ob1.put("market_id", market_id);
							ob1.put("category_id", outlet_category_id);
							ob1.put("is_ngo_type", isNgo);
							ob1.put("user_id", userId);
							ob1.put("institute_id", ngo_ins_id);
							ob1.put("is_pharma_type",pharma);
							ob1.put("latitude", lat);
							ob1.put("langitude",lang);


						} catch (JSONException e) {
							// TODO Auto-generated catch block
							e.printStackTrace();
						}
						arrJson.put(ob1);

						//NewOutletJsonValue1 = NewOutletJsonValue1+","+NewOutletJsonValue2;
					} while (c3.moveToNext());
				}
				try
				{
					ob.put("outlet_list", arrJson);
					ob.put("mac", MAC_Number);
					ob.put("so_id",getPreference("SO"));
				}catch(Exception e){};

			} 

		}

		else
		{
			Cursor c3 = db.rawQuery("SELECT * FROM temp_outlets WHERE isPushed=0");
			if (c3 != null) {
				if (c3.moveToFirst()) {
					do {						

						JSONObject ob1=new JSONObject();
						String so_id = c3.getString(c3.getColumnIndex("so_id"));
						String thana_id = c3.getString(c3.getColumnIndex("thana_id"));
						String market_id = c3.getString(c3.getColumnIndex("market_id"));
						String outlet_category_id = c3.getString(c3.getColumnIndex("outlet_category_id"));
						String ngo_ins_id = c3.getString(c3.getColumnIndex("ngo_ins_id"));
						String ngo_ins_name_id = "";
						String outlet_name = c3.getString(c3.getColumnIndex("outlet_name"));
						String incharge_name = c3.getString(c3.getColumnIndex("incharge_name"));
						String owner_name = c3.getString(c3.getColumnIndex("owner_name"));
						String mobile = c3.getString(c3.getColumnIndex("mobile"));
						String address = c3.getString(c3.getColumnIndex("address"));
						String new_outlet_code = c3.getString(c3.getColumnIndex("outlet_id"));
						String pharma = c3.getString(c3.getColumnIndex("pharma_type"));
						String lat = c3.getString(c3.getColumnIndex("latitude"));
						String lang = c3.getString(c3.getColumnIndex("langitude"));
						String isNgo = c3.getString(c3.getColumnIndex("isNgo"));
						String isUpdated = c3.getString(c3.getColumnIndex("isUpdated"));


						/*String outlet_id = c3.getString(c3.getColumnIndex("outlet_id"));
	                    if(outlet_id.startsWith("O"))
	                    	outlet_id="0";
						 */	



						if(incharge_name==null)
							incharge_name = " ";

						if(owner_name==null)
							owner_name = " ";	

						if(address==null)
							address = " ";	


						String bonus_party_type = c3.getString(c3.getColumnIndex("bonus_party_type"));
						try {

							Log.e("isNgo", isNgo);
							if(new_outlet_code.startsWith("O"))
								ob1.put("id","0" );
							else
								ob1.put("id",new_outlet_code );
							/*						ob1.put("outlet_id",outlet_id );
							 */						ob1.put("temp_id",new_outlet_code );
							 ob1.put("name",outlet_name );
							 ob1.put("in_charge",incharge_name );
							 ob1.put("owner_name",owner_name );
							 ob1.put("address", address);
							 ob1.put("telephone", " ");
							 ob1.put("mobile", mobile);
							 ob1.put("market_id", market_id);
							 ob1.put("category_id", outlet_category_id);
							 ob1.put("bonus_party_type", bonus_party_type);
							 ob1.put("is_ngo_type", isNgo);
							 ob1.put("user_id", userId);
							 ob1.put("institute_id", ngo_ins_id);
							 ob1.put("is_pharma_type",pharma);
							 ob1.put("latitude", lat);
							 ob1.put("langitude",lang);
							 ob1.put("isUpdated",isUpdated);
						} catch (JSONException e) {
							// TODO Auto-generated catch block
							e.printStackTrace();
						}
						arrJson.put(ob1);

					} while (c3.moveToNext());
				}
				try
				{
					ob.put("outlet_list", arrJson);
					ob.put("mac", MAC_Number);
					ob.put("so_id",getPreference("SO"));

				}catch(Exception e){};

			} 

		}

		Log.e("OutletJson", ob.toString());
		return ob.toString();
	}



	class AsyncCreateOutlet_Table extends AsyncTask<String, String, String> {
		@Override
		protected void onPreExecute() {
			super.onPreExecute();
			Log.e("text", "AsyncCreateOutlet_Table");
			pDialog = new ProgressDialog(ac);
			pDialog.setMessage("Outlet updating. Please wait.....");
			pDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
			pDialog.setIndeterminate(false);
			pDialog.setCancelable(false);
			pDialog.show();
		}

		@Override
		protected String doInBackground(String... args) {

			Log.e("AsyncCreateOutlet_Table","*************Create_Outlet()**===***" +CreateNewOutlet());
			try {
				String url=URL.Create_temp_Outlet;
				Log.e("AsyncCreateOutlet_Table","*************Create_Outlet()*********" +CreateNewOutlet());
				responseCreateNewOutlet= JsonParse.makeServiceCall(url, CreateNewOutlet());

				Log.e("responseCreateNewOutlet", responseCreateNewOutlet);

			} catch (Exception e) {
			}

			return null;
		}

		@Override
		protected void onPostExecute(String file_url) {

			ac.runOnUiThread(new Runnable() {
				@Override
				public void run() {


					try{

						if (responseCreateNewOutlet != null) 
						{

							JSONObject jsonCreateMarket = new JSONObject(responseCreateNewOutlet);
							JSONObject jsonObjMarket = jsonCreateMarket.getJSONObject("outlet");

							if (jsonObjMarket.has("replaced_relation")) {	
								JSONArray jsonObjRelation = jsonObjMarket.getJSONArray("replaced_relation");

								Log.e("Length:", ""+jsonObjRelation.length());

								for(int i=0;i<jsonObjRelation.length();i++)
								{
									JSONObject c = jsonObjRelation.getJSONObject(i);
									String  newID=   c.getString("new_id");
									String  previous_id=   c.getString("previous_id");

									Log.e("newID", newID);
									Log.e("previous_id", previous_id);

									db.update_table_with_id("temp_outlets", "outlet_id", newID, previous_id);
									HashMap<String, String> outletMarket= new HashMap<String, String>();
									outletMarket.put("isPushed", "1");
									outletMarket.put("isUpdated", "1");
									db.UpdateTable(outletMarket, "temp_outlets","outlet_id",newID);
//									db.update_table_with_id("memos", "outlet_id", newID, previous_id);
//									db.update_table_with_id("payments", "outlet_id", newID, previous_id);
//									db.update_table_with_id("doctor_registration", "outlet_id", newID, previous_id);
//									db.update_table_with_id("gift_issue", "outlet_id", newID, previous_id);
//									db.update_table_with_id("product_boolean_table", "outlet_id", newID, previous_id);
//									db.update_table_with_id("ncp_returns", "outlet_id", newID, previous_id);
//									db.update_table_with_id("doctor_visit", "pharmacy_id", newID, previous_id);
//									db.update_table_with_id("credit_collections", "outlet_id", newID, previous_id);
									}
							}
							else
							{
								Log.e("Status:", "No Outlet List");

							}	
							new  AsyncUpdate_Table().execute("");
							pDialog.dismiss();
						}		


					}catch(Exception e){/*Toast.makeText(getApplicationContext(), Constants.SERVER_MESSAGE, 1000).show();*/}
				}
			});
			pDialog.dismiss();

		}

	}	

	//.........................................................VISIT PLAN.................................................


	public String updateOutlets()
	{
		String NewOutletJsonValue2="",NewOutletJsonValue1="",NewOutletJsonValue="";
		JSONObject ob=new JSONObject();
		JSONArray arrJson=new JSONArray();


		if(getPreference("PushUnPushed").equalsIgnoreCase("NO PREFERENCE"))
		{

			Cursor c3 = db.rawQuery("SELECT * FROM outlets");
			if (c3 != null) {
				if (c3.moveToFirst()) {
					do {
						JSONObject ob1=new JSONObject();
						String so_id = c3.getString(c3.getColumnIndex("so_id"));
						String thana_id = "";
						String market_id = c3.getString(c3.getColumnIndex("market_id"));
						String outlet_category_id = c3.getString(c3.getColumnIndex("outlet_category_id"));
						String ngo_ins_id = c3.getString(c3.getColumnIndex("ngo_ins_id"));
						String ngo_ins_name_id = "";
						String outlet_name = c3.getString(c3.getColumnIndex("outlet_name"));
						String incharge_name = "";
						String owner_name = "";
						String mobile = "";
						String address = "";
						String new_outlet_code = c3.getString(c3.getColumnIndex("outlet_code"));
						String pharma = c3.getString(c3.getColumnIndex("is_pharma_type"));
						String lat = c3.getString(c3.getColumnIndex("latitude"));
						String lang = c3.getString(c3.getColumnIndex("langitude"));
						String isNgo = c3.getString(c3.getColumnIndex("is_ngo"));

						try {

							Log.e("isNgo", isNgo);

							ob1.put("temp_id",new_outlet_code );
							ob1.put("so_id",so_id );
							ob1.put("name",outlet_name );
							ob1.put("in_charge",incharge_name );
							ob1.put("address", address);
							ob1.put("telephone", " ");
							ob1.put("mobile", mobile);
							ob1.put("market_id", market_id);
							ob1.put("category_id", outlet_category_id);
							ob1.put("is_ngo_type", isNgo);
							ob1.put("user_id", userId);
							ob1.put("institute_id", ngo_ins_id);
							ob1.put("is_pharma_type",pharma);
							ob1.put("latitude", lat);
							ob1.put("langitude",lang);


						} catch (JSONException e) {
							// TODO Auto-generated catch block
							e.printStackTrace();
						}
						arrJson.put(ob1);

						//NewOutletJsonValue1 = NewOutletJsonValue1+","+NewOutletJsonValue2;
					} while (c3.moveToNext());
				}
				try
				{
					ob.put("outlet_list", arrJson);
					ob.put("mac", MAC_Number);
					ob.put("so_id",getPreference("SO"));
				}catch(Exception e){};

			}

		}

		else
		{
			Cursor c3 = db.rawQuery("SELECT * FROM outlets WHERE isPushed=0");
			if (c3 != null) {
				if (c3.moveToFirst()) {
					do {

						JSONObject ob1=new JSONObject();
						String so_id = c3.getString(c3.getColumnIndex("so_id"));
						String thana_id = c3.getString(c3.getColumnIndex("thana_id"));
						String market_id = c3.getString(c3.getColumnIndex("market_id"));
						String outlet_category_id = c3.getString(c3.getColumnIndex("outlet_category_id"));
						String ngo_ins_id = c3.getString(c3.getColumnIndex("ngo_ins_id"));
						String ngo_ins_name_id = "";
						String outlet_name = c3.getString(c3.getColumnIndex("outlet_name"));
						String incharge_name = c3.getString(c3.getColumnIndex("incharge_name"));
						String owner_name = c3.getString(c3.getColumnIndex("owner_name"));
						String mobile = c3.getString(c3.getColumnIndex("mobile"));
						String address = c3.getString(c3.getColumnIndex("address"));
						String new_outlet_code = c3.getString(c3.getColumnIndex("outlet_id"));
						String pharma = c3.getString(c3.getColumnIndex("pharma_type"));
						String lat = c3.getString(c3.getColumnIndex("latitude"));
						String lang = c3.getString(c3.getColumnIndex("langitude"));
						String isNgo = c3.getString(c3.getColumnIndex("isNgo"));
						String isUpdated = c3.getString(c3.getColumnIndex("isUpdated"));


						/*String outlet_id = c3.getString(c3.getColumnIndex("outlet_id"));
	                    if(outlet_id.startsWith("O"))
	                    	outlet_id="0";
						 */



						if(incharge_name==null)
							incharge_name = " ";

						if(owner_name==null)
							owner_name = " ";

						if(address==null)
							address = " ";


						String bonus_party_type = c3.getString(c3.getColumnIndex("bonus_party_type"));
						try {

							Log.e("isNgo", isNgo);
							if(new_outlet_code.startsWith("O"))
								ob1.put("id","0" );
							else
								ob1.put("id",new_outlet_code );
							/*						ob1.put("outlet_id",outlet_id );
							 */						ob1.put("temp_id",new_outlet_code );
							ob1.put("name",outlet_name );
							ob1.put("in_charge",incharge_name );
							ob1.put("owner_name",owner_name );
							ob1.put("address", address);
							ob1.put("telephone", " ");
							ob1.put("mobile", mobile);
							ob1.put("market_id", market_id);
							ob1.put("category_id", outlet_category_id);
							ob1.put("bonus_party_type", bonus_party_type);
							ob1.put("is_ngo_type", isNgo);
							ob1.put("user_id", userId);
							ob1.put("institute_id", ngo_ins_id);
							ob1.put("is_pharma_type",pharma);
							ob1.put("latitude", lat);
							ob1.put("langitude",lang);
							ob1.put("isUpdated",isUpdated);
						} catch (JSONException e) {
							// TODO Auto-generated catch block
							e.printStackTrace();
						}
						arrJson.put(ob1);

					} while (c3.moveToNext());
				}
				try
				{
					ob.put("outlet_list", arrJson);
					ob.put("mac", MAC_Number);
					ob.put("so_id",getPreference("SO"));

				}catch(Exception e){};

			}

		}

		Log.e("OutletJson", ob.toString());
		return ob.toString();
	}



	class AsyncUpdate_Table extends AsyncTask<String, String, String> {
		@Override
		protected void onPreExecute() {
			super.onPreExecute();
			Log.e("text", "AsyncCreateOutlet_Table");
			pDialog = new ProgressDialog(ac);
			pDialog.setMessage("Outlet updating. Please wait.....");
			pDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
			pDialog.setIndeterminate(false);
			pDialog.setCancelable(false);
			pDialog.show();
		}

		@Override
		protected String doInBackground(String... args) {

			Log.e("AsyncCreateOutlet_Table","*************Create_Outlet()**===***" +CreateNewOutlet());
			try {
				String url=URL.Create_Outlet;
				Log.e("AsyncCreateOutlet_Table","*************Create_Outlet()*********" +CreateNewOutlet());
				responseCreateNewOutlet= JsonParse.makeServiceCall(url, updateOutlets());

				Log.e("responseCreateNewOutlet", responseCreateNewOutlet);

			} catch (Exception e) {
			}

			return null;
		}

		@Override
		protected void onPostExecute(String file_url) {

			ac.runOnUiThread(new Runnable() {
				@Override
				public void run() {


					try{

						if (responseCreateNewOutlet != null)
						{

							JSONObject jsonCreateMarket = new JSONObject(responseCreateNewOutlet);
							JSONObject jsonObjMarket = jsonCreateMarket.getJSONObject("outlet");

							if (jsonObjMarket.has("replaced_relation")) {
								JSONArray jsonObjRelation = jsonObjMarket.getJSONArray("replaced_relation");

								Log.e("Length:", ""+jsonObjRelation.length());

								for(int i=0;i<jsonObjRelation.length();i++)
								{
									JSONObject c = jsonObjRelation.getJSONObject(i);
									String  newID=   c.getString("new_id");
									String  previous_id=   c.getString("previous_id");

									Log.e("newID", newID);
									Log.e("previous_id", previous_id);

									db.update_table_with_id("outlets", "outlet_id", newID, previous_id);
									HashMap<String, String> outletMarket= new HashMap<String, String>();
									outletMarket.put("isPushed", "1");
									outletMarket.put("isUpdated", "1");
									db.UpdateTable(outletMarket, "outlets","outlet_id",newID);
									db.update_table_with_id("memos", "outlet_id", newID, previous_id);
									db.update_table_with_id("payments", "outlet_id", newID, previous_id);
									db.update_table_with_id("doctor_registration", "outlet_id", newID, previous_id);
									db.update_table_with_id("gift_issue", "outlet_id", newID, previous_id);
									db.update_table_with_id("product_boolean_table", "outlet_id", newID, previous_id);
									db.update_table_with_id("ncp_returns", "outlet_id", newID, previous_id);
									db.update_table_with_id("doctor_visit", "pharmacy_id", newID, previous_id);
									db.update_table_with_id("credit_collections", "outlet_id", newID, previous_id);
								}
							}
							else
							{
								Log.e("Status:", "No Outlet List");

							}
							new  OutOfPlanVisit().execute("");
							pDialog.dismiss();
						}


					}catch(Exception e){/*Toast.makeText(getApplicationContext(), Constants.SERVER_MESSAGE, 1000).show();*/}
				}
			});
			pDialog.dismiss();

		}

	}
	class OutOfPlanVisit extends AsyncTask<String, String, String> {
		@Override
		protected void onPreExecute() {
			super.onPreExecute();

			pDialog = new ProgressDialog(ac);
			pDialog.setMessage("Vist Plan uploading. Please wait.....");
			pDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
			pDialog.setIndeterminate(false);
			pDialog.setCancelable(false);
			pDialog.show();
		}

		@Override
		protected String doInBackground(String... args) {

			try {
				String url=URL.OutOfVisitPlan;

				JSONArray arrOb=new JSONArray();

				String query="SELECT * FROM visit_plans WHERE isPushed=0 ";
				Cursor c=db.rawQuery(query);
				if(c!=null)
				{
					if(c.moveToFirst())
					{
						do{
							JSONObject ob=new JSONObject();
							ob.put("so_id", c.getString(c.getColumnIndex("so_id")));
							ob.put("visit_plan_id", c.getString(c.getColumnIndex("visit_plan_id")));
							ob.put("visit_plan_date", c.getString(c.getColumnIndex("visit_plan_date")));
							ob.put("market_id", c.getString(c.getColumnIndex("market_id")));
							ob.put("description", c.getString(c.getColumnIndex("description")));
							arrOb.put(ob);

						}while(c.moveToNext());
					}

				}


				JSONObject obJson=new JSONObject();
				obJson.put("visit_list", arrOb);
				obJson.put("mac", MAC_Number);
				obJson.put("so_id",getPreference("SO"));
				Log.e("VISIT PLAN obJson", obJson.toString());
				response=JsonParse.makeServiceCall(url, obJson.toString());
				Log.e("VISIT PLAN RESPONSE:", response);

			} catch (Exception e) {
			}

			return null;
		}

		@Override
		protected void onPostExecute(String file_url) {

			ac.runOnUiThread(new Runnable() {
				@Override
				public void run() {


					try{

						if (response != null) 
						{

							JSONObject jsonObj = new JSONObject(response);
							JSONObject objson = jsonObj.getJSONObject("out_of_plan");

							if(objson.getString("status").equalsIgnoreCase("1"))
							{
								String query="";
								query="UPDATE visit_plans SET  isPushed='1' WHERE isPushed='0'";
								db.excQuery(query);

							}



						}
						else 
						{
							Log.e("ServiceHandler", "Couldn't get any data from the url");
						}
					}catch(Exception e){Toast.makeText(ac, Constants.SERVER_MESSAGE, 1000).show();}
				}
			});
			pDialog.dismiss();
			new  AsyncMemo_Table().execute("");



		}

	}	




	//..................................................................MEMO PUSH....................................................
	public ArrayList Memos()
	{
		ItemListFromDB.clear();
		String MemosJsonValue2="", MemosJsonValue1="",MemosJsonValue="";
		String MemosDetailsJsonValue2="", MemosDetailsJsonValue1="",MemosDetailsJsonValue="";
		ArrayList jsonWhole= new ArrayList();

		Log.e("SharePref In memo","............."+getPreference("PushUnPushed"));

		if(getPreference("PushUnPushed").equalsIgnoreCase("NO PREFERENCE"))
		{
			db.excQuery("UPDATE memos SET isPushed=0 WHERE isPushed=1");
		}

		SQLiteDatabase db1 = db.getReadableDatabase();

		Cursor c6 = db1.rawQuery("SELECT * FROM memos WHERE isPushed=0 AND market_id NOT LIKE 'MK%' AND outlet_id NOT LIKE 'O%'",null);
		Log.e("MemoCount:", "............."+c6.getCount()+" "+"SELECT * FROM memos WHERE isPushed=0 AND market_id NOT LIKE 'MK%' AND outlet_id NOT LIKE 'O%'");
		if (c6 != null) {
			if (c6.moveToFirst()) {
				do {						
					memo_no = c6.getString(c6.getColumnIndex("memo_no")); 
					//String memo_date = c6.getString(c6.getColumnIndex("memo_date"));
					String memo_date = c6.getString(c6.getColumnIndex("updated_at"));
					String outlet_id = c6.getString(c6.getColumnIndex("outlet_id"));
					String market_id = c6.getString(c6.getColumnIndex("market_id"));
					String gross_value = c6.getString(c6.getColumnIndex("gross_value"));
					String cash_received = c6.getString(c6.getColumnIndex("cash_received"));
					String credit_amount = c6.getString(c6.getColumnIndex("credit_amount"));
					String is_active = c6.getString(c6.getColumnIndex("is_active"));
					String Latitude = ""+c6.getDouble(c6.getColumnIndex("Latitude"));
					String Longitude = ""+c6.getDouble(c6.getColumnIndex("Longitude"));
					String total_discount = c6.getString(c6.getColumnIndex("total_discount"));
					Cursor c7 = db.rawQuery("SELECT * FROM memo_details WHERE memo_no='"+memo_no+"'");
					if (c7 != null) {
						if (c7.moveToFirst()) {
							do {						
								String memo_id = c7.getString(c7.getColumnIndex("memo_no"));
								String product_id = c7.getString(c7.getColumnIndex("product_id"));
								String current_inventory_id = c7.getString(c7.getColumnIndex("current_inventory_id"));
								String product_type = c7.getString(c7.getColumnIndex("product_type"));
								String sales_qty = c7.getString(c7.getColumnIndex("quantity"));
								String price = c7.getString(c7.getColumnIndex("price"));
								String discount_type = c7.getString(c7.getColumnIndex("discount_type"));
								String policy_type = c7.getString(c7.getColumnIndex("policy_type"));
								String Unit_id = c7.getString(c7.getColumnIndex("Unit_id"));
								String discount_amount = c7.getString(c7.getColumnIndex("discount_amount"));
								String product_price_id = "";
								String  bonus_product_id= c7.getString(c7.getColumnIndex("bonus_id"));
								String measurement_unit_id ="0";
								String bonus_qty ="0";
								String bonus_inventory_id ="0";
								product_price_id ="0";
								String selected_set = c7.getString(c7.getColumnIndex("selected_set"));
								String provided_qty = c7.getString(c7.getColumnIndex("provided_qty"));

								HashMap<String, String> product_list_map = new HashMap<String, String>();
								product_list_map.put("memo_id",memo_id);
								product_list_map.put("product_id",product_id);
								product_list_map.put("current_inventory_id",current_inventory_id);
								product_list_map.put("product_type",product_type);
								product_list_map.put("sales_qty",sales_qty);


								product_list_map.put("selected_set",selected_set);
								product_list_map.put("provided_qty",provided_qty);

								if(price.equalsIgnoreCase(""))
									product_list_map.put("price","0");
								else
									product_list_map.put("price",price);


								product_list_map.put("product_price_id",product_price_id);
								product_list_map.put("bonus_product_id",bonus_product_id);
								product_list_map.put("measurement_unit_id",measurement_unit_id);
								product_list_map.put("bonus_qty",bonus_qty);
								product_list_map.put("bonus_inventory_id",bonus_inventory_id);
								product_list_map.put("product_price_id",product_price_id);
								product_list_map.put("discount_type", discount_type);
								product_list_map.put("discount_amount", discount_amount);
								product_list_map.put("Unit_id", Unit_id);
								product_list_map.put("policy_type", policy_type);
								ItemListFromDB.add(product_list_map);

							} while (c7.moveToNext());

						}
					}

					MemosJsonValue = memos_Json(MAC_Number,memo_no, memo_date, SO, outlet_id, market_id, TerritoryId, gross_value, cash_received, Latitude, Longitude, total_discount, ItemListFromDB,getPreference("Child_Territory_Id"));
					jsonWhole.add(MemosJsonValue);
					ItemListFromDB.clear();
				} while (c6.moveToNext());
			}
		} 



		Log.e("EEEEEEEEEEEEEEEEEEEE", "EEEEEEEEEEEEEEEEEEEEEE jsonWhole "+jsonWhole.toString());

		return jsonWhole;
	}
	public static String memos_Json(String mac,String memo_no, String memo_date,String sales_person_id,String outlet_id,String market_id,String territory_id,String gross_value,String cash_recieved,String latitude,String longitude,String totalDiscount, ArrayList<HashMap<String, String>> arraylistContent,String Child_Territory_Id)
	{
		try
		{
			String Json="";
			JSONArray ParentArray= new JSONArray();
			JSONArray ChildArray= new JSONArray();
			JSONObject ob111 = new JSONObject();
			JSONObject ob1222 = new JSONObject();

			JSONObject ob = new JSONObject();
			//ob.put("bill",TempData.Total);
			ob.put("memo_no", memo_no);
			ob.put("memo_date", memo_date);
			ob.put("sales_person_id", sales_person_id);
			ob.put("outlet_id", outlet_id);
			ob.put("market_id", market_id);
			ob.put("territory_id",territory_id);
			ob.put("Child_Territory_Id",Child_Territory_Id);
			ob.put("gross_value", gross_value);
			ob.put("cash_recieved",cash_recieved);
			ob.put("latitude",latitude);
			ob.put("longitude",longitude);
			ob.put("store_id",StoreId);
			ob.put("total_Discount",totalDiscount);

			Log.e("MEMO SIZE:",""+arraylistContent.size());
			for(int i=0;i<arraylistContent.size();i++)
			{
				HashMap<String, String> map=arraylistContent.get(i);
				JSONObject ob1 = new JSONObject();
				ob1.put("product_id", map.get("product_id"));
				Log.e("UUUUUUUUUUUUUUUUUUUU", "UUUUUUUUUUUUUUUUUUUUUUUU"+map.get("product_id"));
				ob1.put("current_inventory_id",  map.get("current_inventory_id"));
				ob1.put("product_type",  map.get("product_type"));
				ob1.put("measurement_unit_id",  map.get("measurement_unit_id"));
				ob1.put("sales_qty",  map.get("sales_qty"));

				if(map.get("price").equalsIgnoreCase(""))
					ob1.put("price",  "0");
				else
					ob1.put("price", map.get("price"));

				ob1.put("product_price_id",  map.get("product_price_id"));
				ob1.put("bonus_qty",  map.get("bonus_qty"));
				ob1.put("bonus_product_id",  map.get("bonus_product_id"));
				ob1.put("bonus_inventory_id",  map.get("bonus_inventory_id"));
				ob1.put("policy_type", map.get("policy_type"));
				ob1.put("measurement_unit_id", map.get("Unit_id"));

				ob1.put("selected_set",  map.get("selected_set"));
				ob1.put("provided_qty",  map.get("provided_qty"));

				Log.e("discount_type",map.get("discount_type")+"tanvir");
				if (map.get("discount_type")==null)
					ob1.put("discount_type", "");
				else
					ob1.put("discount_type", map.get("discount_type"));

				if (map.get("discount_amount")==null)
					ob1.put("discount_amount", "0");
				else
					ob1.put("discount_amount", map.get("discount_amount"));

				ChildArray.put(ob1);      
			}

			ob.put("memo_details", ChildArray);
			ob.put("mac",mac);
			ob.put("so_id",sales_person_id);
			ob1222.put("memo_list", ob);

			Log.e("Memo Json", ob1222.toString());
			return ob1222.toString();


		}catch(Exception e){}

		return "NO RESPONSE";
	}


	//..................................................................MEMO LOG PUSH....................................................
	public ArrayList Memos_LOG()
	{
		ItemListFromDB.clear();
		String MemosJsonValue2="", MemosJsonValue1="",MemosJsonValue="";
		String MemosDetailsJsonValue2="", MemosDetailsJsonValue1="",MemosDetailsJsonValue="";
		ArrayList jsonWhole= new ArrayList();

		Log.e("SharePref In memo","............."+getPreference("PushUnPushed"));

		if(getPreference("PushUnPushed").equalsIgnoreCase("NO PREFERENCE"))
		{
			db.excQuery("UPDATE memos SET isPushed=0 WHERE isPushed=1");
		}

		Cursor c6 = db.rawQuery("SELECT * FROM memos_LOG WHERE isPushed=0 AND market_id NOT LIKE 'MK%' AND outlet_id NOT LIKE 'O%'");
		Log.e("MemoCount:", "............."+c6.getCount());
		if (c6 != null) {
			if (c6.moveToFirst()) {
				do {
					memo_no = c6.getString(c6.getColumnIndex("memo_no"));
					//String memo_date = c6.getString(c6.getColumnIndex("memo_date"));
					String memo_date = c6.getString(c6.getColumnIndex("updated_at"));
					String outlet_id = c6.getString(c6.getColumnIndex("outlet_id"));
					String market_id = c6.getString(c6.getColumnIndex("market_id"));
					String gross_value = c6.getString(c6.getColumnIndex("gross_value"));
					String cash_received = c6.getString(c6.getColumnIndex("cash_received"));
					String credit_amount = c6.getString(c6.getColumnIndex("credit_amount"));
					String is_active = c6.getString(c6.getColumnIndex("is_active"));
					String Latitude = ""+c6.getDouble(c6.getColumnIndex("Latitude"));
					String Longitude = ""+c6.getDouble(c6.getColumnIndex("Longitude"));
					Cursor c7 = db.rawQuery("SELECT * FROM memo_details_LOG WHERE memo_no='"+memo_no+"'");
					if (c7 != null) {
						if (c7.moveToFirst()) {
							do {
								String memo_id = c7.getString(c7.getColumnIndex("memo_no"));
								String product_id = c7.getString(c7.getColumnIndex("product_id"));
								String current_inventory_id = c7.getString(c7.getColumnIndex("current_inventory_id"));
								String product_type = c7.getString(c7.getColumnIndex("product_type"));
								String sales_qty = c7.getString(c7.getColumnIndex("quantity"));
								String price = c7.getString(c7.getColumnIndex("price"));

								String product_price_id = "";
								String  bonus_product_id= c7.getString(c7.getColumnIndex("bonus_id"));
								String measurement_unit_id ="0";
								String bonus_qty ="0";
								String bonus_inventory_id ="0";
								product_price_id ="0";

								HashMap<String, String> product_list_map = new HashMap<String, String>();
								product_list_map.put("memo_id",memo_id);
								product_list_map.put("product_id",product_id);
								product_list_map.put("current_inventory_id",current_inventory_id);
								product_list_map.put("product_type",product_type);
								product_list_map.put("sales_qty",sales_qty);

								if(price.equalsIgnoreCase(""))
									product_list_map.put("price","0");
								else
									product_list_map.put("price",price);


								product_list_map.put("product_price_id",product_price_id);
								product_list_map.put("bonus_product_id",bonus_product_id);
								product_list_map.put("measurement_unit_id",measurement_unit_id);
								product_list_map.put("bonus_qty",bonus_qty);
								product_list_map.put("bonus_inventory_id",bonus_inventory_id);
								product_list_map.put("product_price_id",product_price_id);
								ItemListFromDB.add(product_list_map);

							} while (c7.moveToNext());

						}
					}

					MemosJsonValue = memos_Json_LOG(MAC_Number,memo_no, memo_date, SO, outlet_id, market_id, TerritoryId, gross_value, cash_received, Latitude, Longitude, ItemListFromDB,getPreference("Child_Territory_Id"));
					jsonWhole.add(MemosJsonValue);
					ItemListFromDB.clear();
				} while (c6.moveToNext());
			}
		}



		Log.e("EEEEEEEEEEEEEEEEEEEE", "EEEEEEEEEEEEEEEEEEEEEE jsonWhole "+jsonWhole.toString());

		return jsonWhole;
	}
	public static String memos_Json_LOG(String mac,String memo_no, String memo_date,String sales_person_id,String outlet_id,String market_id,String territory_id,String gross_value,String cash_recieved,String latitude,String longitude, ArrayList<HashMap<String, String>> arraylistContent,String Child_Territory_Id)
	{
		try
		{
			String Json="";
			JSONArray ParentArray= new JSONArray();
			JSONArray ChildArray= new JSONArray();
			JSONObject ob111 = new JSONObject();
			JSONObject ob1222 = new JSONObject();

			JSONObject ob = new JSONObject();
			//ob.put("bill",TempData.Total);
			ob.put("memo_no", memo_no);
			ob.put("memo_date", memo_date);
			ob.put("sales_person_id", sales_person_id);
			ob.put("outlet_id", outlet_id);
			ob.put("market_id", market_id);
			ob.put("territory_id",territory_id);
			ob.put("Child_Territory_Id",Child_Territory_Id);
			ob.put("gross_value", gross_value);
			ob.put("cash_recieved",cash_recieved);
			ob.put("latitude",latitude);
			ob.put("longitude",longitude);
			ob.put("store_id",StoreId);

			Log.e("MEMO SIZE:",""+arraylistContent.size());
			for(int i=0;i<arraylistContent.size();i++)
			{
				HashMap<String, String> map=arraylistContent.get(i);
				JSONObject ob1 = new JSONObject();
				ob1.put("product_id", map.get("product_id"));
				Log.e("UUUUUUUUUUUUUUUUUUUU", "UUUUUUUUUUUUUUUUUUUUUUUU"+map.get("product_id"));
				ob1.put("current_inventory_id",  map.get("current_inventory_id"));
				ob1.put("product_type",  map.get("product_type"));
				ob1.put("measurement_unit_id",  map.get("measurement_unit_id"));
				ob1.put("sales_qty",  map.get("sales_qty"));
				ob1.put("selected_set",  map.get("selected_set"));
				ob1.put("provided_qty",  map.get("provided_qty"));

				if(map.get("price").equalsIgnoreCase(""))
					ob1.put("price",  "0");
				else
					ob1.put("price", map.get("price"));

				ob1.put("product_price_id",  map.get("product_price_id"));
				ob1.put("bonus_qty",  map.get("bonus_qty"));
				ob1.put("bonus_product_id",  map.get("bonus_product_id"));
				ob1.put("bonus_inventory_id",  map.get("bonus_inventory_id"));

				ChildArray.put(ob1);
			}

			ob.put("memo_details", ChildArray);
			ob.put("mac",mac);
			ob.put("so_id",sales_person_id);
			ob1222.put("memo_list", ob);

			Log.e("Memo Json", ob1222.toString());
			return ob1222.toString();


		}catch(Exception e){}

		return "NO RESPONSE";
	}

	class AsyncMemo_Table extends AsyncTask<String, String, String> {
		@Override
		protected void onPreExecute() {
			super.onPreExecute();

			pDialog = new ProgressDialog(ac);
			pDialog.setMessage(" Updating memo. Please wait.....");
			pDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
			pDialog.setIndeterminate(false);
			pDialog.setCancelable(false);
			pDialog.show();
		}

		@Override
		protected String doInBackground(String... args) {

			//Log.e("HHHHHHHHHHHHHHHHHHH","*************MEMOS()**===***" +Memos());
			try {
				String url=URL.Memos;
				Log.e("request_push_Service_memo", "inMemo");
				ArrayList requestJson= Memos();
				for(int i=0;i<requestJson.size();i++)
				{
					Log.e("request_push_Service", requestJson.get(i).toString());
					responseMemos= JsonParse.makeServiceCall(url, requestJson.get(i).toString());
					Log.e("request_push_Service", responseMemos);

				}

			} catch (Exception e) {
			}

			return null;
		}

		@Override
		protected void onPostExecute(String file_url) {

			ac.runOnUiThread(new Runnable() {
				@Override
				public void run() {

					try{
						if (responseMemos !=null) 
						{
							JSONObject jsonMemo = new JSONObject(responseMemos);
							JSONObject jsonObjMemo = jsonMemo.getJSONObject("memo");
							Log.e("STATUS_push", jsonObjMemo.getString("status"));

							if(jsonObjMemo.getString("status").equalsIgnoreCase("1"))
							{
								//IMPEMENT IN NEXT VERSION
								//String queryMemoUpdte="UPDATE memos SET isPushed=1 WHERE isPushed=0 AND memo_no='"+memo_no+"'";
								String queryMemoUpdte="UPDATE memos SET isPushed=1 WHERE isPushed=0";
								Log.e("queryMemoUpdte_push", queryMemoUpdte);
								db.excQuery(queryMemoUpdte);
							}else {
								Toast.makeText(context,jsonObjMemo.getString("message"),Toast.LENGTH_LONG).show();
							}
						}
						else 
						{
							Log.e("ServiceHandler", "Couldn't get any data from the url");
						}
					}catch(Exception e){/*Toast.makeText(getApplicationContext(), Constants.SERVER_MESSAGE, 1000).show();*/}
				}
			});

			pDialog.dismiss();

			//new AsyncMemo_Table_LOG().execute();

		}

	}



	class AsyncMemo_Table_LOG extends AsyncTask<String, String, String> {
		@Override
		protected void onPreExecute() {
			super.onPreExecute();

			pDialog = new ProgressDialog(ac);
			pDialog.setMessage(" Updating memo_LOG. Please wait.....");
			pDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
			pDialog.setIndeterminate(false);
			pDialog.setCancelable(false);
			pDialog.show();
		}

		@Override
		protected String doInBackground(String... args) {

			//Log.e("HHHHHHHHHHHHHHHHHHH","*************MEMOS()**===***" +Memos());
			try {
				String url=URL.Memos;

				ArrayList requestJson= Memos_LOG();
				for(int i=0;i<requestJson.size();i++)
				{
					Log.e("request_push_Service", requestJson.get(i).toString());
					responseMemos= JsonParse.makeServiceCall(url, requestJson.get(i).toString());
					Log.e("response_push_service", responseMemos);

				}

			} catch (Exception e) {
			}

			return null;
		}

		@Override
		protected void onPostExecute(String file_url) {

			ac.runOnUiThread(new Runnable() {
				@Override
				public void run() {

					try{
						if (responseMemos !=null)
						{
							JSONObject jsonMemo = new JSONObject(responseMemos);
							JSONObject jsonObjMemo = jsonMemo.getJSONObject("memo");
							Log.e("STATUS_push", jsonObjMemo.getString("status"));

							if(jsonObjMemo.getString("status").equalsIgnoreCase("1"))
							{
								//IMPEMENT IN NEXT VERSION
								//String queryMemoUpdte="UPDATE memos SET isPushed=1 WHERE isPushed=0 AND memo_no='"+memo_no+"'";
								String queryMemoUpdte="UPDATE memos_LOG SET isPushed=1 WHERE isPushed=0";
								Log.e("queryMemoUpdte_push", queryMemoUpdte);
								db.excQuery(queryMemoUpdte);
							}
						}
						else
						{
							Log.e("ServiceHandler", "Couldn't get any data from the url");
						}
					}catch(Exception e){/*Toast.makeText(getApplicationContext(), Constants.SERVER_MESSAGE, 1000).show();*/}
				}
			});

			pDialog.dismiss();
			new AsyncPost_Deposit_Table().execute();

		}

	}



	//.....................................................................DEPOSIT PUSH............................................................
	class AsyncPost_Deposit_Table extends AsyncTask<String, String, String> {
		@Override
		protected void onPreExecute() {
			super.onPreExecute();

			pDialog = new ProgressDialog(ac);
			pDialog.setMessage("Updating deposit. Please wait.....");
			pDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
			pDialog.setIndeterminate(false);
			pDialog.setCancelable(false);
			pDialog.show();
		}

		@Override
		protected String doInBackground(String... args) {


			try {
				String url=URL.PostDeposite;


				ArrayList<HashMap<String,String>> VALUE=new ArrayList<HashMap<String,String>>();
				VALUE.clear();

				Cursor c1 = db.rawQuery("SELECT * FROM deposits WHERE isPushed=0");
				if (c1 != null) {
					if (c1.moveToFirst()) {
						do {						


							HashMap<String,String> map=new HashMap<String,String>();
							map.put("so_id", getPreference("SO"));
							map.put("instrument_type_id", c1.getString(c1.getColumnIndex("instrument_type_id")));
							map.put("slip_no", c1.getString(c1.getColumnIndex("deposit_slip_no")));
							map.put("deposit_date", c1.getString(c1.getColumnIndex("deposit_date")));
							map.put("week_id", c1.getString(c1.getColumnIndex("sales_week_id")));
							map.put("deposit_amount", c1.getString(c1.getColumnIndex("deposit_amount")));
							map.put("bank_branch_id", c1.getString(c1.getColumnIndex("bank_banch_id")));
							map.put("memo_id", c1.getString(c1.getColumnIndex("memo_no")));
							VALUE.add(map);


						} while (c1.moveToNext());
					}}


				Log.e("Json:", VALUE.toString());

				responsPostDeposit=GetJson.fetchDepositJSON(url, VALUE,MAC_Number,getPreference("SO"));
				Log.e("responsPostDeposit", responsPostDeposit)	;	


			} catch (Exception e) {
			}

			return null;
		}

		@Override
		protected void onPostExecute(String file_url) {

			ac.runOnUiThread(new Runnable() {
				@Override
				public void run() {


					try{

						if (responsPostDeposit != null) 
						{

							Log.e("responsPostDeposit ", responsPostDeposit);
							JSONObject jsonObj = new JSONObject(responsPostDeposit);
							if(jsonObj.getJSONObject("deposits").getString("status").equalsIgnoreCase("1"))
							{

								Log.e("DEPOSIT LOG", "CALLED AND UPDATED ISPUSHED");
								String UpdateQuery="UPDATE deposits SET isPushed=1 WHERE isPushed=0";
								db.excQuery(UpdateQuery);
							}

						}
						else 
						{
							Log.e("ServiceHandler", "Couldn't get any data from the url");
						}
					}catch(Exception e){/*Toast.makeText(getApplicationContext(), Constants.SERVER_MESSAGE, 1000).show();*/}
				}
			});
			pDialog.dismiss();
			new AsyncPayment_Table().execute();


		}

	}	
	//.....................................................................PAYMENT PUSH............................................................
	class AsyncPayment_Table extends AsyncTask<String, String, String> {
		@Override
		protected void onPreExecute() {
			super.onPreExecute();

			pDialog = new ProgressDialog(ac);
			pDialog.setMessage(" Please wait.....");
			pDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
			pDialog.setIndeterminate(false);
			pDialog.setCancelable(false);
			pDialog.show();
		}

		@Override
		protected String doInBackground(String... args) {

			Log.e("requestCollection","Try this" );

			try {
				String url=URL.Payment;

				ArrayList<HashMap<String,String>> VALUE=new ArrayList<HashMap<String,String>>();
				VALUE.clear();

				if(getPreference("PushUnPushed").equalsIgnoreCase("NO PREFERENCE"))
				{
					db.excQuery("UPDATE payments SET isPushed=0 WHERE is_pushed=1");
					savePreference("PushUnPushed", "Pushed");
				}


				Cursor c1 = db.rawQuery("SELECT * FROM payments WHERE is_pushed=0");

				if (c1 != null) {
					Log.e("requestCollection",c1.getCount()+"" );
					if (c1.moveToFirst()) {
						do {						
							HashMap<String,String> map=new HashMap<String,String>();
							map.put("outlet_id", c1.getString(c1.getColumnIndex("outlet_id")));
							map.put("memo_no", c1.getString(c1.getColumnIndex("memo_no")));
							map.put("memo_value", c1.getString(c1.getColumnIndex("memo_value")));
							map.put("credit_or_due", c1.getString(c1.getColumnIndex("due_amount")));
							map.put("payment_amount", c1.getString(c1.getColumnIndex("paid_amount")));
							map.put("inst_type", c1.getString(c1.getColumnIndex("inst_type")));
							map.put("inst_no", "");
							map.put("bank_branch", c1.getString(c1.getColumnIndex("bank_branch_id")));
							map.put("collect_date", c1.getString(c1.getColumnIndex("collect_date")));
							map.put("memo_date", c1.getString(c1.getColumnIndex("memo_date")));
							map.put("so_id", getPreference("SO"));
							VALUE.add(map);
						} while (c1.moveToNext());
					}}
				Log.e("requestCollection", VALUE.toString() );
					responsPayment=GetJson.fetchPaymentJSON(url, VALUE,MAC_Number,getPreference("SO"));
				    Log.e("responsPayment", responsPayment)	;


			} catch (Exception e) {

				Log.e("requestCollection", e.getMessage() );
			}

			return null;
		}

		@Override
		protected void onPostExecute(String file_url) {

			ac.runOnUiThread(new Runnable() {
				@Override
				public void run() {
					 try{
					 	if (responsPayment != null)
						{

							Log.e("responsPayment ", responsPayment);
							JSONObject jsonObj = new JSONObject(responsPayment);
							if(jsonObj.getJSONObject("payments").getString("status").equalsIgnoreCase("1"))
							{
								String UpdateQuery="UPDATE payments SET is_pushed=1 WHERE is_pushed=0";
								db.excQuery(UpdateQuery);
							}

						}
						else 
						{
							Log.e("ServiceHandler", "Couldn't get any data from the url");
						}



					}catch(Exception e){/*Toast.makeText(getApplicationContext(), Constants.SERVER_MESSAGE, 1000).show();*/}
				}
			});

			pDialog.dismiss();
			new ProdcutReturn_Table().execute();
		}

	}	
	//.....................................................................PRODUCT RETURN PUSH............................................................
	public String ProductReturnList()
	{

		Cursor c2=db.rawQuery("SELECT * FROM product_returns WHERE isPushed=0");
		JSONObject parrentObject=new JSONObject();
		JSONObject parrentData=new JSONObject();
		try {

			JSONArray challanDetails=new JSONArray();
			String statusID="";
			String challan_date="";
			int returnChallanFlag = 0;
			Log.e("Get return Challan Count:", ""+c2.getCount());
			if(c2.getCount() > 0)
			{
				returnChallanFlag = 1;
				if(c2.moveToFirst())
				{
					do{
						JSONObject obChallanDetails=new JSONObject();
						obChallanDetails.put("product_id", c2.getString(c2.getColumnIndex("product_id")));
						obChallanDetails.put("quantity", c2.getString(c2.getColumnIndex("quantity")));
						obChallanDetails.put("measurement_unit",c2.getString(c2.getColumnIndex("unit")) );
						obChallanDetails.put("remarks",c2.getString(c2.getColumnIndex("remarks")));
						statusID=c2.getString(c2.getColumnIndex("inventory_status_id"));
						challan_date=c2.getString(c2.getColumnIndex("challan_date"));
						challanDetails.put(obChallanDetails);
					}while(c2.moveToNext());
				}

				if(returnChallanFlag == 1)
				{
					parrentData.put("challan_details", challanDetails);
					parrentData.put("inventory_status_id", statusID);
					parrentData.put("challan_date", challan_date);
					parrentData.put("store_id",getPreference("Store_Id") );
					parrentData.put("so_id", getPreference("SO"));
					parrentData.put("office_id", getPreference("Office_Id"));
					parrentData.put("mac", MAC_Number);
					JSONArray list=new JSONArray();
					list.put(parrentData);
				}

			}


			parrentObject.put("challan_list", parrentData);

		} catch (JSONException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}


		Log.e("PRODUCT_RETURN REQUEST JSON", parrentObject.toString());
		return parrentObject.toString();
	}

	class ProdcutReturn_Table extends AsyncTask<String, String, String> {
		@Override
		protected void onPreExecute() {
			super.onPreExecute();

			pDialog = new ProgressDialog(ac);
			pDialog.setMessage("Product Return updating. Please wait.....");
			pDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
			pDialog.setIndeterminate(false);
			pDialog.setCancelable(false);
			pDialog.show();
		}


		@Override
		protected String doInBackground(String... args) {

			try {
				String url=URL.CreatetReturnChallan;
				Log.e("url", url);
				responseCreateNewMarket= JsonParse.makeServiceCall(url, ProductReturnList());
				Log.e("responseProductReturnList", ""+responseCreateNewMarket);

			} catch (Exception e) {
			}

			return null;
		}

		@Override
		protected void onPostExecute(String file_url) {

			ac.runOnUiThread(new Runnable() {
				@Override
				public void run() {

					Log.e("responseCreateNewMarket", responseCreateNewMarket);
					try{

						if (responseCreateNewMarket != null ) 
						{
							JSONObject jsonObj = new JSONObject(responseCreateNewMarket);
							JSONObject return_challan=jsonObj.getJSONObject("return_challan");
							if(return_challan.getString("status").equalsIgnoreCase("1"))
							{
								db.excQuery("UPDATE product_returns SET isPushed=1");
							}

						}		


					}catch(Exception e){/*Toast.makeText(getApplicationContext(), Constants.SERVER_MESSAGE, 1000).show();*/}
				}
			});
			pDialog.dismiss();
			new AsyncSO_SendMSG_Table().execute();
		}
	}

	//...................................................................SEND MESSAGE PUSH.............................................
	public String SO_SendMessage()
	{
		String SendMessageJsonValue2="",SendMessageJsonValue1="",SendMessageJsonValue="";
		Cursor c1 = db.rawQuery("SELECT * FROM outbox_messages WHERE ispushed='0'");
		if (c1 != null) {
			if (c1.moveToFirst()) {
				do {						
					String designation_id = c1.getString(c1.getColumnIndex("send_to"));
					String message = c1.getString(c1.getColumnIndex("message"));
					SendMessageJsonValue2 = SO_SendMessage_Json(MAC_Number,designation_id,message, getPreference("SO"), OfficeID);
					SendMessageJsonValue1 = SendMessageJsonValue1+","+SendMessageJsonValue2;
				} while (c1.moveToNext());
			}
		} 
		SendMessageJsonValue = "{"+Qtation+"message_list"+Qtation+":["+(SendMessageJsonValue1.substring(1,SendMessageJsonValue1.length()))+"]}";
		Log.e("KKKKKKKKK", "UUUUUUUUUUUU"+SendMessageJsonValue);
		return SendMessageJsonValue;
	}

	public static String SO_SendMessage_Json(String mac,String send_msg_id,String message, String SO, String OfficeID)
	{
		String json = "";
		// 3. build jsonObject
		JSONObject jsonObject = new JSONObject();
		try {

			jsonObject.accumulate("user_group_id", send_msg_id);
			jsonObject.accumulate("message", message);
			jsonObject.accumulate("so_id",SO);
			jsonObject.accumulate("office_id", OfficeID);
			jsonObject.accumulate("mac", mac);
		} catch (JSONException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

		json = jsonObject.toString();

		return json;
	}

	String responseSO_Claim;
	String responseSO_Send_Msg;
	class AsyncSO_SendMSG_Table extends AsyncTask<String, String, String> {
		@Override
		protected void onPreExecute() {
			super.onPreExecute();
			pDialog = new ProgressDialog(ac);
			pDialog.setMessage(" Please wait.....");
			pDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
			pDialog.setIndeterminate(false);
			pDialog.setCancelable(false);
			pDialog.show();
		}

		@Override
		protected String doInBackground(String... args) {
			try {
				String url=URL.SO_Send_MSG;
				String responseSO_Send_Msg2= JsonParse.makeServiceCall(url, SO_SendMessage());
				String responseSO_Send_Msg3 = responseSO_Send_Msg2.substring(18, responseSO_Send_Msg2.length()-1);
				responseSO_Send_Msg = "{"+Qtation+"response_sms"+Qtation+":["+responseSO_Send_Msg3+"]}";

			} catch (Exception e) {
			}

			return null;
		}

		@Override
		protected void onPostExecute(String file_url) {

			ac.runOnUiThread(new Runnable() {
				@Override
				public void run() {
					try{
						if (responseSO_Send_Msg != null) 
						{
							Log.e("responseSO_Send_Msg ", responseSO_Send_Msg);
							JSONObject jsonObj = new JSONObject(responseSO_Send_Msg);
							// Getting JSON Array node
							JSONArray Send_Msg_List = jsonObj.getJSONArray("response_sms");

							for (int i = 0; i < Send_Msg_List.length(); i++) 
							{
								JSONObject c = Send_Msg_List.getJSONObject(i);
								String status = c.getString("status");
								String message = c.getString("message");
								if(status.equals("1"))
								{
									String query="UPDATE outbox_messages SET ispushed = '1' WHERE ispushed = '0'";
									db.excQuery(query);
									Toast.makeText(ac, message, Toast.LENGTH_LONG).show();
								}

							}
						}
						else 
						{
							Log.e("ServiceHandler", "Couldn't get any data from the url");
						}
					}catch(Exception e){Toast.makeText(ac, Constants.SERVER_MESSAGE, 1000).show();}
				}
			});
			pDialog.dismiss();
			new AsyncSO_Claims_Table().execute();


		}

	}	

	//...................................................................CLAIM PUSH.............................................................
	public String SO_Claims()
	{
		String SubClaimsJsonValue2="",SubClaimsJsonValue1="",SubClaimsJsonValue="";
		String ClaimsJsonValue2="",ClaimsJsonValue1="",ClaimsJsonValue="";
		Cursor c1 = db.rawQuery("SELECT * FROM claims WHERE ispushed='0' group by claim_id");
		if (c1 != null) {
			if (c1.moveToFirst()) {
				do {						
					String challan_no = c1.getString(c1.getColumnIndex("challan_no"));
					String claim_id = c1.getString(c1.getColumnIndex("claim_id"));
					String claim_date = c1.getString(c1.getColumnIndex("claim_date"));
					String claim_by = c1.getString(c1.getColumnIndex("claim_by"));
					//							String status = c1.getString(c1.getColumnIndex("status"));

					SubClaimsJsonValue="";
					SubClaimsJsonValue1="";
					SubClaimsJsonValue2="";
					Cursor c2 = db.rawQuery("SELECT * FROM claims WHERE ispushed='0' and claim_id='"+claim_id+"'");
					if (c2 != null) {
						if (c2.moveToFirst()) {
							do {				

								String product_id = c2.getString(c2.getColumnIndex("product_id"));
								String quantity = c2.getString(c2.getColumnIndex("quantity"));
								String claim_type = c2.getString(c2.getColumnIndex("claim_type"));

								SubClaimsJsonValue2 = SO_Sub_Claims_Json(claim_type, product_id, quantity,MAC_Number,getPreference("SO"));
								SubClaimsJsonValue1 = SubClaimsJsonValue1+","+SubClaimsJsonValue2;

							} while (c2.moveToNext());
						}

						SubClaimsJsonValue = "{"+Qtation+"details"+Qtation+":["+(SubClaimsJsonValue1.substring(1,SubClaimsJsonValue1.length()))+"]}";
					} 
					ClaimsJsonValue2 = SO_Claims_Json(challan_no, claim_id, claim_date, claim_by, StoreId, OfficeID,MAC_Number,SO);
					ClaimsJsonValue1 = ClaimsJsonValue1+","+ClaimsJsonValue2;
					ClaimsJsonValue1 = ClaimsJsonValue1.substring(0, ClaimsJsonValue1.length()-1)+","+SubClaimsJsonValue.substring(1, SubClaimsJsonValue.length());
					SubClaimsJsonValue=null;
				} while (c1.moveToNext());
			}
		} 

		ClaimsJsonValue = "{"+Qtation+"claims_list"+Qtation+":["+(ClaimsJsonValue1.substring(1,ClaimsJsonValue1.length()))+"]}";
		Log.e("KKKKKKKKK", "UUUUUUUUUUUU"+ClaimsJsonValue);
		return ClaimsJsonValue;
	}
	public static String SO_Sub_Claims_Json(String claim_type, String product_id, String quantity,String mac,String so_id)
	{

		String json = "";

		// 3. build jsonObject
		JSONObject jsonObject = new JSONObject();
		try {


			jsonObject.accumulate("claim_type", claim_type);
			jsonObject.accumulate("product_id",product_id);
			jsonObject.accumulate("quantity", quantity);
			jsonObject.accumulate("mac", mac);
			jsonObject.accumulate("so_id", so_id);

		} catch (JSONException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

		json = jsonObject.toString();

		return json;
	}	
	public static String SO_Claims_Json(String challan_no,String claim_id, String claim_date, String claim_by, String store_id, String office_id,String mac,String so_id)
	{

		String json = "";

		// 3. build jsonObject
		JSONObject jsonObject = new JSONObject();
		try {

			jsonObject.accumulate("challan_no", challan_no);
			jsonObject.accumulate("claim_id", claim_id);
			jsonObject.accumulate("claim_date", claim_date);
			jsonObject.accumulate("claim_by", claim_by);
			jsonObject.accumulate("store_id", store_id);
			jsonObject.accumulate("office_id", office_id);
			jsonObject.accumulate("mac", mac);
			jsonObject.accumulate("so_id", so_id);



		} catch (JSONException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

		json = jsonObject.toString();

		return json;
	}	


	class AsyncSO_Claims_Table extends AsyncTask<String, String, String> {
		@Override
		protected void onPreExecute() {
			super.onPreExecute();

			pDialog = new ProgressDialog(ac);
			pDialog.setMessage(" Please wait.....");
			pDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
			pDialog.setIndeterminate(false);
			pDialog.setCancelable(false);
			pDialog.show();
		}

		@Override
		protected String doInBackground(String... args) {
			try {
				String url=URL.SO_Claims;
				String responseSO_Claim2 = JsonParse.makeServiceCall(url, SO_Claims());
				String responseSO_Claim3 = responseSO_Claim2.substring(16, responseSO_Claim2.length()-1);
				responseSO_Claim = "{"+Qtation+"claims"+Qtation+":["+responseSO_Claim3+"]}";
			} catch (Exception e) {
			}
			return null;
		}

		@Override
		protected void onPostExecute(String file_url) {

			ac.runOnUiThread(new Runnable() {
				@Override
				public void run() {
					try{
						if (responseSO_Claim != null) 
						{
							JSONObject jsonObj = new JSONObject(responseSO_Claim);
							JSONArray ClaimsList = jsonObj.getJSONArray("claims");
							for (int i = 0; i < ClaimsList.length(); i++) 
							{
								JSONObject c = ClaimsList.getJSONObject(i);
								String Status = c.getString("status");
								String Claim_id = c.getString("claim_id");
								String message = c.getString("message");
								String claimId = "{"+Qtation+"ClaimId"+Qtation+":"+Claim_id+"}";
								Log.e("---------------", "message:  "+message);
								Log.e("---------------", "claimId:  "+claimId);
								JSONObject jsonObj2 = new JSONObject(claimId);
								// Getting JSON Array node
								JSONArray ClaimsList2 = jsonObj2.getJSONArray("ClaimId");
								for (int j = 0; j < ClaimsList2.length(); j++) 
								{
									JSONObject a = ClaimsList2.getJSONObject(j);
									String new_id = a.getString("new_id");
									String claim_id = a.getString("claim_id");
									Log.e("---------------", "new_id:  "+new_id);
									Log.e("---------------", "challan_no: "+claim_id);

									if(!new_id.equals(""))
									{
										String query="UPDATE claims SET status = 'Confirmed', ispushed = '1' WHERE claim_id = '"+claim_id+"'";
										db.excQuery(query);

										Toast.makeText(ac, message, Toast.LENGTH_LONG).show();
									}
									else
									{
										String query="UPDATE claims SET status = 'Rejected', ispushed = '0' WHERE claim_id = '"+claim_id+"'";
										db.excQuery(query);
										Toast.makeText(ac, message, Toast.LENGTH_LONG).show();
									}


								}							  						 

							}
						}
						else 
						{
							Log.e("ServiceHandler", "Couldn't get any data from the url");
						}
					}catch(Exception e){Toast.makeText(ac, Constants.SERVER_MESSAGE, 1000).show();}
				}
			});
			pDialog.dismiss();
			new GiftIssue().execute();


		}

	}


	//.............................................................GIFT ISSUE PUSH................................................
	String GiftIssue="";
	class  GiftIssue extends AsyncTask<String, String, String> {
		@Override
		protected void onPreExecute() {
			super.onPreExecute();

			pDialog = new ProgressDialog(ac);
			pDialog.setMessage("Gift issue pushing. Please wait.....");
			pDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
			pDialog.setIndeterminate(false);
			pDialog.setCancelable(false);
			pDialog.show();
		}

		@Override
		protected String doInBackground(String... args) {

			try {
				String url=URL.giftIssue;
				String detailsStatus="";
				JSONArray arrChallan=new JSONArray();

				String query="SELECT * FROM gift_issue WHERE isPushed='0'";
				Cursor c=db.rawQuery(query);
				if(c!=null)
				{
					if(c.moveToFirst())
					{
						do{
							JSONObject ob=new JSONObject();
							ob.put("outlet_id",c.getString(c.getColumnIndex("outlet_id")));
							ob.put("so_id", c.getString(c.getColumnIndex("gift_issued_by")));
							ob.put("date", c.getString(c.getColumnIndex("gift_issue_date")));
							ob.put("memo_no", c.getString(c.getColumnIndex("memo_no")));
							ob.put("gift_for", "1");
							ob.put("doctor_visit_id", "");
							ob.put("session_id", "");
							ob.put("store_id", getPreference("Store_Id"));
							JSONArray obDetails=new JSONArray();

							Log.e("Gift Query ID", ""+c.getColumnIndex("gift_issue_id"));
							String Query="SELECT * FROM  gift_issue_details WHERE gift_issue_id='"+c.getString(c.getColumnIndex("gift_issue_id"))+"'";
							Log.e("Gift Query", Query);
							Cursor c1=db.rawQuery(Query);

							Log.e("Gift ISSSU Details:", "..."+c1.getCount());

							if(c1.getCount()>=0)
							{
								detailsStatus="true";
							}



							if(c1!=null)
							{
								if(c1.moveToFirst())
								{
									do{
										JSONObject ob1=new JSONObject();
										ob1.put("product_id", c1.getString(c1.getColumnIndex("product_id")));
										ob1.put("quantity",    c1.getString(c1.getColumnIndex("quantity")));
										obDetails.put(ob1);
									}while(c1.moveToNext());
								}
							}

							ob.put("details", obDetails);
							arrChallan.put(ob);

						}while(c.moveToNext());
					}

				}


				JSONObject obJson=new JSONObject();
				obJson.put("item_list", arrChallan);
				obJson.put("mac", MAC_Number);
				obJson.put("so_id", getPreference("SO"));
				if(!detailsStatus.equalsIgnoreCase("true"))
					obJson=new JSONObject();
				Log.e("gift_json:", obJson.toString());
				GiftIssue=JsonParse.makeServiceCall(url, obJson.toString());
				Log.e("GiftIssue", GiftIssue);

			} catch (Exception e) {
			}

			return null;
		}

		@Override
		protected void onPostExecute(String file_url) {

			ac.runOnUiThread(new Runnable() {
				@Override
				public void run() {


					try{

						if (GiftIssue != null) 
						{
							JSONObject jsonObj = new JSONObject(GiftIssue);
							JSONObject objson = jsonObj.getJSONObject("giftitem_received");
							Log.e("Gift Received Status", objson.getString("status"));
							if(objson.getString("status").equalsIgnoreCase("1"))
							{
								String query="";
								query="UPDATE gift_issue SET  isPushed=1 WHERE isPushed=0";
								Log.e("query", query);
								db.excQuery(query);
							}
						}
						else 
						{
							Log.e("ServiceHandler", "Couldn't get any data from the url");
						}
					}catch(Exception e){Toast.makeText(ac, Constants.SERVER_MESSAGE, 1000).show();}
				}
			});
			pDialog.dismiss();

			new DoctorRegistration().execute();


		}

	}


	//.........................................................DOCTOR REGISTRATION.................................................
	String doctorRegistration="";
	class DoctorRegistration extends AsyncTask<String, String, String> {
		@Override
		protected void onPreExecute() {
			super.onPreExecute();

			pDialog = new ProgressDialog(ac);
			pDialog.setMessage("Doctor registration uploading. Please wait.....");
			pDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
			pDialog.setIndeterminate(false);
			pDialog.setCancelable(false);
			pDialog.show();
		}

		@Override
		protected String doInBackground(String... args) {

			try {
				String url=URL.CreateDoctor;

				JSONArray arrOb=new JSONArray();

				String query="SELECT * FROM doctor_registration WHERE isPushed=0 ";
				Cursor c=db.rawQuery(query);
				if(c!=null)
				{
					if(c.moveToFirst())
					{
						do{
							JSONObject ob=new JSONObject();
							ob.put("so_id", c.getString(c.getColumnIndex("so_id")));
							ob.put("doctor_id", c.getString(c.getColumnIndex("doctor_id")));
							ob.put("market_id", c.getString(c.getColumnIndex("market_id")));
							ob.put("outlet_id", c.getString(c.getColumnIndex("outlet_id")));
							ob.put("territory_id", getPreference("Territory_Id"));
							ob.put("doctor_name", c.getString(c.getColumnIndex("doctor_name")));
							ob.put("sex", c.getString(c.getColumnIndex("sex")));
							ob.put("qualification_id", c.getString(c.getColumnIndex("qualification_id")));
							ob.put("doctor_type_id", c.getString(c.getColumnIndex("doctor_type_id")));
							ob.put("clinic_name", c.getString(c.getColumnIndex("clinic_name")));
							arrOb.put(ob);

						}while(c.moveToNext());
					}

				}


				JSONObject obJson=new JSONObject();
				obJson.put("doctor_list", arrOb);
				obJson.put("mac", MAC_Number);
				obJson.put("so_id", getPreference("SO"));
				Log.e("obJson", obJson.toString());
				doctorRegistration=JsonParse.makeServiceCall(url, obJson.toString());


			} catch (Exception e) {
			}

			return null;
		}

		@Override
		protected void onPostExecute(String file_url) {

			ac.runOnUiThread(new Runnable() {
				@Override
				public void run() {


					try{

						if (doctorRegistration != null) 
						{

							Log.e("ACKNOWLEDGEMENT ", doctorRegistration);
							JSONObject jsonObj = new JSONObject(doctorRegistration);
							JSONObject objson = jsonObj.getJSONObject("doctors");

							if(objson.getString("status").equalsIgnoreCase("1"))
							{

								JSONArray arrJson=objson.getJSONArray("replaced_relation");
								for(int i=0;i<arrJson.length();i++)
								{
									JSONObject ob=arrJson.getJSONObject(i);
									db.excQuery("UPDATE doctor_registration SET doctor_id='"+ob.getString("new_id")+"' WHERE doctor_id='"+ ob.getString("previous_id")+"'");
									db.update_table_with_id("doctor_visit", "doctor_id", ob.getString("new_id"), ob.getString("previous_id"));


									String query="";
									query="UPDATE doctor_registration SET  isPushed='1' WHERE  doctor_id= "+ob.getString("new_id");
									db.excQuery(query);
								}


							}



						}
						else 
						{
							Log.e("ServiceHandler", "Couldn't get any data from the url");
						}
					}catch(Exception e){Toast.makeText(ac, Constants.SERVER_MESSAGE, 1000).show();}
				}
			});
			pDialog.dismiss();

			new DoctorVisit().execute();


		}

	}	


	//.........................................................DOCTOR VISIT.................................................
	String doctorVisit="";
	class DoctorVisit extends AsyncTask<String, String, String> {
		@Override
		protected void onPreExecute() {
			super.onPreExecute();

			pDialog = new ProgressDialog(ac);
			pDialog.setMessage("Doctor visit uploading.Please wait.....");
			pDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
			pDialog.setIndeterminate(false);
			pDialog.setCancelable(false);
			pDialog.show();
		}

		@Override
		protected String doInBackground(String... args) {

			try {
				String url=URL.DoctorVisit;
				String detailsStatus="";
				JSONArray arrChallan=new JSONArray();

				String query="SELECT * FROM doctor_visit WHERE isPushed=0";
				Cursor c=db.rawQuery(query);
				Log.e("Visit Query Count:", ".."+c.getCount());
				if(c!=null)
				{
					if(c.moveToFirst())
					{
						do{
							JSONObject ob=new JSONObject();
							ob.put("so_id", getPreference("SO"));
							ob.put("place_of_visit",  c.getString(c.getColumnIndex("place_of_visit")));
							ob.put("night_halting", c.getString(c.getColumnIndex("night_halting")));
							ob.put("market_id", c.getString(c.getColumnIndex("market_id")));
							ob.put("outlet_id", c.getString(c.getColumnIndex("pharmacy_id")));
							ob.put("clinic_name", c.getString(c.getColumnIndex("clinic_name")));
							ob.put("doctor_temp_id", c.getString(c.getColumnIndex("doctor_id")));
							ob.put("doctor_id", c.getString(c.getColumnIndex("doctor_id")));
							ob.put("visit_id", c.getString(c.getColumnIndex("visit_id")));
							ob.put("visit_date", c.getString(c.getColumnIndex("date")));
							ob.put("visit_date_time", c.getString(c.getColumnIndex("visit_date_time")));
							ob.put("latitude", c.getString(c.getColumnIndex("lati")));
							ob.put("longitude", c.getString(c.getColumnIndex("longi")));
							ob.put("territory_id", getPreference("Territory_Id"));
							ob.put("office_id", getPreference("Office_Id"));




							JSONArray arrDetail=new JSONArray();
							Cursor c1=db.rawQuery("SELECT * FROM doctor_details WHERE visit_id='"+c.getString(c.getColumnIndex("visit_id"))+"'");
							if(c1.getCount()>=0)
							{
								detailsStatus="true";
							}

							if(c1!=null)
							{
								if(c1.moveToFirst())
								{
									do{
										JSONObject obDetails=new JSONObject();
										obDetails.put("product_id", c1.getString(c1.getColumnIndex("product_id")));
										obDetails.put("quantity", c1.getString(c1.getColumnIndex("product_qty")));
										//obDetails.put("visit_id", c.getString(c.getColumnIndex("visit_id")));
										arrDetail.put(obDetails);

									}while(c1.moveToNext());
								}
							}

							ob.put("visit_details", arrDetail);
							arrChallan.put(ob);

						}while(c.moveToNext());
					}

				}


				JSONObject obJson=new JSONObject();
				obJson.put("visit_list", arrChallan);
				obJson.put("mac", MAC_Number);
				obJson.put("so_id", getPreference("SO"));
				if(!detailsStatus.equalsIgnoreCase("true"))
					obJson=new JSONObject();
				Log.e("Doctor Visit Json", obJson.toString());
				doctorVisit=JsonParse.makeServiceCall(url, obJson.toString());


			} catch (Exception e) {
			}

			return null;
		}

		@Override
		protected void onPostExecute(String file_url) {

			ac.runOnUiThread(new Runnable() {
				@Override
				public void run() {


					try{

						if (doctorVisit != null) 
						{

							Log.e("ACKNOWLEDGEMENT ", doctorVisit);
							JSONObject jsonObj = new JSONObject(doctorVisit);
							JSONObject objson = jsonObj.getJSONObject("doctor_visit");
							if(objson.getString("status").equalsIgnoreCase("1"))
							{
								JSONArray arrJson=objson.getJSONArray("replaced_relation");
								for(int i=0;i<arrJson.length();i++)
								{
									JSONObject ob=arrJson.getJSONObject(i);
									db.excQuery("UPDATE doctor_visit SET visit_id='"+ob.getString("new_id")+"' WHERE visit_id='"+ob.getString("previous_id")+"'");


									db.excQuery("UPDATE doctor_details SET visit_id='"+ob.getString("new_id")+"' WHERE visit_id='"+ob.getString("previous_id")+"'");


									String query="";
									query="UPDATE doctor_visit SET  isPushed='1' WHERE visit_id="+ob.getString("new_id");
									db.excQuery(query);


								}



							}



						}
						else 
						{
							Log.e("ServiceHandler", "Couldn't get any data from the url");
						}
					}catch(Exception e){Toast.makeText(ac, Constants.SERVER_MESSAGE, 1000).show();}
				}
			});
			pDialog.dismiss();

			new Session().execute();


		}

	}	


	//.........................................................SESSION................................................
	String sessionResponse="";
	class Session extends AsyncTask<String, String, String> {
		@Override
		protected void onPreExecute() {
			super.onPreExecute();

			pDialog = new ProgressDialog(ac);
			pDialog.setMessage("Session uploading.Please wait.....");
			pDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
			pDialog.setIndeterminate(false);
			pDialog.setCancelable(false);
			pDialog.show();
		}

		@Override
		protected String doInBackground(String... args) {

			try
			{
				String url=URL.SessionPush;
				String detailsStatus="";
				JSONArray arrChallan=new JSONArray();

				String query="SELECT * FROM session  WHERE isPushed=0";
				Cursor c=db.rawQuery(query);
				Log.e("Session Query Count:", ".."+c.getCount());
				if(c.getCount() > 0)
				{
					if(c.moveToFirst())
					{
						do{
							JSONObject ob=new JSONObject();
							ob.put("so_id", getPreference("SO"));
							ob.put("session_id", c.getString(c.getColumnIndex("session_id")));
							ob.put("session_arranged_date", c.getString(c.getColumnIndex("updated_at")));
							//SimpleDateFormat formatter = new SimpleDateFormat("yy-MM-dd");
							// String newFormat = formatter.format(c.getString(c.getColumnIndex("updated_at")));

							Double totalAtendence=Double.parseDouble(c.getString(c.getColumnIndex("male")))+Double.parseDouble(c.getString(c.getColumnIndex("female")));
							ob.put("total_attend", ""+totalAtendence);
							ob.put("total_male", ""+Double.parseDouble(c.getString(c.getColumnIndex("male"))));
							ob.put("total_female", ""+Double.parseDouble(c.getString(c.getColumnIndex("female"))));
							ob.put("store_id", getPreference("Store_Id"));



							JSONArray arrDetail=new JSONArray();
							Cursor c1=db.rawQuery("SELECT * FROM session_product WHERE session_id='"+c.getString(c.getColumnIndex("session_id"))+"'");

							Log.e("C1 count:", ""+c1.getCount());

							if(c1.getCount()>=0)
							{
								detailsStatus="true";
							}

							if(c1!=null)
							{
								if(c1.moveToFirst())
								{
									do{
										JSONObject obDetails=new JSONObject();
										obDetails.put("product_id", c1.getString(c1.getColumnIndex("product_id")));
										obDetails.put("quantity", c1.getString(c1.getColumnIndex("quantity")));
										arrDetail.put(obDetails);
										Log.e("arrDetail", arrDetail.toString());

									}while(c1.moveToNext());
								}
							}

							ob.put("session_details", arrDetail);
							arrChallan.put(ob);
							Log.e("SESSION REQUEST arrayJSON in loop:", arrChallan.toString());
						}while(c.moveToNext());
					}

				}


				Log.e("cHECK ", "sAIKAT TEST");

				JSONObject obJson=new JSONObject();
				obJson.put("session_list", arrChallan);
				obJson.put("mac", MAC_Number);
				obJson.put("so_id", getPreference("SO"));
				if(!detailsStatus.equalsIgnoreCase("true"))
					obJson=new JSONObject();


				Log.e("session Json", obJson.toString());
				response=JsonParse.makeServiceCall(url, obJson.toString());
				Log.e("session response ", ""+response);

			} catch (Exception e) {
				Log.e("cHECK Exception ", ""+e.toString());
			}

			return null;
		}

		@Override
		protected void onPostExecute(String file_url) {

			ac.runOnUiThread(new Runnable() {
				@Override
				public void run() {


					try{

						if (response != null) 
						{

							JSONObject jsonObj = new JSONObject(response);
							JSONObject objson = jsonObj.getJSONObject("sessions");
							if(objson.getString("status").equalsIgnoreCase("1"))
							{
								String query="";
								query="UPDATE session SET  isPushed='1' WHERE isPushed='0'";
								db.excQuery(query);

							}



						}
						else 
						{
							Log.e("ServiceHandler", "Couldn't get any data from the url");
						}
					}catch(Exception e){Toast.makeText(ac, Constants.SERVER_MESSAGE, 1000).show();}
				}
			});
			pDialog.dismiss();
			Toast.makeText(ac, "Data push succesfully done!", 1000).show();					   

			new UpdatePushTime().execute();			 
		}

	}	


	class UpdatePushTime extends AsyncTask<String, String, String> {
		@Override
		protected void onPreExecute() {
			super.onPreExecute();

			pDialog = new ProgressDialog(ac);
			pDialog.setMessage(" Update time pushing. Please wait.....");
			pDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
			pDialog.setIndeterminate(false);
			pDialog.setCancelable(false);
			pDialog.show();
		}

		@Override
		protected String doInBackground(String... args) {

			try {
				String url=URL.Update_So_Current_Inventory;
//				String url=URL.UpdatePushTime;
				JSONObject obJson=new JSONObject();
				obJson.put("store_id", getPreference("Store_Id"));
				obJson.put("so_id", getPreference("SO"));
				obJson.put("mac", MAC_Number);
				Log.e("Update Time json:", obJson.toString());
				response=JsonParse.makeServiceCall(url, obJson.toString());

				Log.e("====UPDATE TIME RESPONSE:====", response);

			} catch (Exception e) {
			}

			return null;
		}

		@Override
		protected void onPostExecute(String file_url) {

			ac.runOnUiThread(new Runnable() {
				@Override
				public void run() {


					try{

						if (response != null) 
						{

							JSONObject jsonObj = new JSONObject(response);
							JSONObject objson = jsonObj.getJSONObject("response");
							Log.e("", "---------DB objson.getString(status)---------"+objson.getString("status"));
							if(objson.getString("status").equalsIgnoreCase("1"))
							{
								Log.e("", "---------DB Delete---------");

								
								
								/*db.dropTable("bonus_party");
								db.dropTable("sales_targets");
								db.dropTable("so_targets");*/
								/*db.dropTable("memos");
								db.dropTable("memo_details");
								db.dropTable("matarials");
								db.dropTable("session");
								db.dropTable("session_product");
								db.dropTable("doctor_type");
								db.dropTable("doctor_qualification");
								db.dropTable("doctor_registration");
								db.dropTable("doctor_visit");
								db.dropTable("doctor_details");
								db.dropTable("claim_type");
								db.dropTable("claims");
								db.dropTable("visit_plans");
								db.dropTable("locations");
								db.dropTable("credit_collections");
								db.dropTable("product_combinations");
								db.dropTable("product_prices");
								db.dropTable("payments");
								db.dropTable("current_promotions");
								db.dropTable("current_promotion_products");
								db.dropTable("product_returns");
								db.dropTable("inbox_messages");
								db.dropTable("designation");
								db.dropTable("outbox_messages");
								db.dropTable("bonuses");
								db.dropTable("van_stocks");
								db.dropTable("so_stocks");
								db.dropTable("ncp_returns");
								db.dropTable("ncp_stocks");
								db.dropTable("ncp_challan");
								db.dropTable("ncp_challan_details");
								db.dropTable("products");
								db.dropTable("product_boolean_table");
								db.dropTable("outlet_categories");
								db.dropTable("outlets");
								db.dropTable("markets");
								db.dropTable("bonus_type");
								db.dropTable("bonus_details");
								db.dropTable("gift_issue");
								db.dropTable("gift_issue_details");
								db.dropTable("marquee");
								db.dropTable("thana");
								db.dropTable("ngo");
								db.dropTable("product_categories");
								db.dropTable("challan");
								db.dropTable("challan_details");
								db.dropTable("unit");
								db.dropTable("clinic");
								db.dropTable("products_target");
								db.dropTable("monthly_effective_call");
								db.dropTable("monthly_outlet_coverage");
								db.dropTable("general_notice");
								db.dropTable("instrument_type");
								db.dropTable("instrument_no");
								db.dropTable("sales_weeks");
								db.dropTable("deposits");
								db.dropTable("soTable");
								db.dropTable("bank_banch");
								db.dropTable("territory");
								db.dropTable("product_types");*/		
								
								Toast.makeText(ac, objson.getString("message"), 1000).show();

							}



						}
						else 
						{
							Log.e("ServiceHandler", "Couldn't get any data from the url");
						}

					}catch(Exception e){Toast.makeText(ac, Constants.SERVER_MESSAGE, 1000).show();}
				}
			});
			pDialog.dismiss();





		}

	}		
	
	
/*	public static SQLiteDatabase myDB;

	public void dropTable(String table_name)
	    {
	        myDB =  ac.openOrCreateDatabase("sales_db", SQLiteDatabase.CREATE_IF_NECESSARY, null);
	        myDB.setVersion(1);
	        myDB.setLocale(Locale.getDefault());
	        myDB.execSQL("DROP TABLE IF EXISTS '" + table_name + "'");
	    }*/

	public String getPreference(String key)
	{
		String value="";
		SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(ac);
		value = prefs.getString(key, "NO PREFERENCE");

		return value;

	}  

	public void savePreference(String key, String value) 
	{
		SharedPreferences sharedPreferences = PreferenceManager.getDefaultSharedPreferences(ac);
		Editor editor = sharedPreferences.edit();
		editor.putString(key, value);
		editor.commit();
	}


	public static String getCurrentDate()
	{
		DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
		Date date = new Date();
		String CurrentDate = ""+dateFormat.format(date);

		return CurrentDate;

	}  

	public String getCurrentDateTime()
	{
		DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		Date date = new Date();
		String CurrentDate =dateFormat.format(date);

		return CurrentDate;

	}  

	public String ViewFormatedDate(String date)
	{

		SimpleDateFormat formatter = new SimpleDateFormat("dd-MMM-yyyy");
		String formateddate = formatter.format(Date.parse(date));
		return formateddate;
	}
}
