package com.arena.smc.sales;

import static com.arena.smc.sales.DatabaseHandler.TABLE_NCP_PRICE_AND_VAT;
import static com.arena.smc.sales.DatabaseHandler.TABLE_NCP_PRODUCT_REPLACEMENT;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.SharedPreferences.Editor;
import android.database.Cursor;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.AsyncTask;
import android.preference.PreferenceManager;
import android.telephony.TelephonyManager;
import android.util.Log;
import android.view.Window;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import com.arena.smc.HelperClass.SpecialPolicyHelper;
import com.arena.smc.util.GetJson;
import com.arena.smc.util.ParentActivity;
import com.arena.smc.util.TempData;
import com.arena.smc.util.URL;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;


public class PullServices {
    URL URL;
    ProgressBar progressBar1;
    String response_Designation;
    String responseThana;
    String responseMarket;
    String responseLogin;
    String responseOutletCategory;
    String responseOutlet;
    String responseProductCategories;
    String responseProductType;
    String responseProduct;
    String responseReceiveProduct;
    String responseMeasurementUnit;
    String responseCurrentStock;
    String responseNGOInstitutes;
    String responsePharmacy;
    String responseWeeks;
    String responseBank_Branch;
    String responseCurrentPromotion;
    String responseMarquee;
    String responseCreditCollectionList;

    String response_SMC_Products_Target;
    String response_Monthly_Outlet_Coverage;
    String response_Monthly_Effective_Call;
    String response_Inbox_Designation;
    String response_Visit_Plan;
    String response_General_Notice;
    String response_Territory;
    String response_Doctor;
    String response_product_combination;
    String response_product_price;
    String RESPONSE_BONUS;
    String StoreResponse = "";
    String AreaInfoResponse = "";

    String LoginStatus = "";
    char Qtation = '"';

    JSONArray ThanaList = null;
    JSONArray MarketList = null;
    JSONArray OutletCategoryList = null;
    JSONArray OutletList = null;
    JSONArray ProductCategoriesList = null;
    JSONArray ProductTypeList = null;
    JSONArray ProductList = null;
    JSONArray ReceiveProductList = null;
    JSONArray MeasurementUnitList = null;
    JSONArray CurrentStockList = null;
    JSONArray NGOInstitutesList = null;
    JSONArray pharmacyList = null;
    JSONArray WeeksList = null;
    JSONArray Bank_BranchList = null;

    JSONArray SMC_Products_TargetList = null;
    JSONArray Monthly_Outlet_CoverageList = null;
    JSONArray Monthly_Effective_CallList = null;
    JSONArray Inbox_Designation_List = null;
    JSONArray Visit_Plan_List = null;
    JSONArray General_Notice_List = null;
    JSONArray Territory_List = null;
    JSONArray Doctor_List = null;
    JSONArray Login_List = null;
    JSONArray product_combination_List = null;
    JSONArray product_price_List = null;
    JSONArray CurrentPromotion_List = null;
    JSONArray Marquee_List = null;
    JSONArray CreditCollectionList_List = null;
    JSONArray Designation_List = null;
    ArrayList<String> ackList = new ArrayList<String>();
    JSONArray GetClaimList = null;
    JSONArray ProductHistoryList = null;
    String RESPONSE = "";

    TelephonyManager telephonyManager;
    String MAC_Number;
    String response_GetClaim = "";

    String ExpireDate = null;
    String NCP_ExpireDate = null;

    ProgressDialog pDialog;

    DatabaseHandler db;
    Context context;
    TextView loadingName;
    Activity ac;
    ArrayList<HashMap<String, String>> ItemListFromDB = new ArrayList<HashMap<String, String>>();

    public PullServices(Context context, TextView tv, Activity activity) {
        loadingName = tv;
        context = context;
        db = new DatabaseHandler(context);
        ac = activity;
        URL = new URL(context);
        MAC_Number = getPreference("mac_number");
    }

    public void CallServices() {
        MAC_Number = getPreference("mac_number");

        Log.e("IMETESTVALUE", MAC_Number);
//		new AsyncTikerMSG_Table().execute();
        if (isInternetOn()) {
            new AsyncTikerMSG_Table().execute();
            Log.e("Execute Service", "Yes");
        } else
            Toast.makeText(ac, "Your device have no internet connectivity!", Toast.LENGTH_LONG).show();

    }

    String date_update;

    class AsyncTikerMSG_Table extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();


            loadingName.setText("Tiker Message Loading.......");


        }

        @Override
        protected String doInBackground(String... args) {

            try {
                String url = URL.TikarMSG_Table;

                date_update = db.GetUpdatedDate("marquee", "updated_at");

                if (date_update.equals("")) {
                    String MyJson = Json_Value.Marquee_Json(getPreference("SO"), TempData.LastUpdateData, "1", MAC_Number);
                    Log.e("TTTTTTTTTTTTTTTT", " MyJson JJJJJJJJJJ" + MyJson);
                    responseMarquee = JsonParse.makeServiceCall(url, MyJson).replaceAll("&", "and");
                } else {
                    String MyJson = Json_Value.Marquee_Json(getPreference("SO"), TempData.LastUpdateData, "0", MAC_Number);
                    Log.e("TTTTTTTTTTTTTTTT", " MyJson JJJJJJJJJJ" + MyJson);
                    responseMarquee = JsonParse.makeServiceCall(url, MyJson).replaceAll("&", "and");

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


                    try {

                        if (responseMarquee != null) {


                            Log.e("responseMarquee ", responseMarquee);
                            JSONObject jsonObj = new JSONObject(responseMarquee);

                            // Getting JSON Array node
                            Marquee_List = jsonObj.getJSONArray("ticker_message");


                            for (int i = 0; i < Marquee_List.length(); i++) {
                                JSONObject c = Marquee_List.getJSONObject(i);

                                JSONObject obj = c.getJSONObject("MessageList");
                                String id = obj.getString("id");
                                String message = obj.getString("message").replaceAll("and", "&");
                                String updated_at = obj.getString("updated_at");


                                HashMap<String, String> map = new HashMap<String, String>();
                                map.put("marquee_id", id);
                                map.put("marquee_name", message);
                                map.put("updated_at", updated_at);
                                db.InsertTable(map, "marquee");


                                Log.e("HHHHHHHHHHHHHHHHh", "$$$$$$$$$$$$$$$$$$ id " + id);
                                Log.e("HHHHHHHHHHHHHHHHh", "$$$$$$$$$$$$$$$$$$  name " + message);

                            }
                        } else {
                            Log.e("ServiceHandler", "Couldn't get any ticker data from the url");
                        }
                    } catch (Exception e) {/*Toast.makeText(getApplicationContext(), Constants.SERVER_MESSAGE, 1000).show();*/}
                }
            });
            //			pDialog.dismiss();

            /// Bypassing Now. Will work on this once imrul confirms

            //if(date_update.equals(""))
            //loadingName.setText("Data is not available  in Tiker Table");
            //else
            new AsyncThana_Table().execute();
        }

    }

    String Thana_updated_at;

    class AsyncThana_Table extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();

            loadingName.setText("Thana Loading.......");
        }

        @Override
        protected String doInBackground(String... args) {

            try {
                String url = URL.Thana_Table;
                String requestJson = "";
                Thana_updated_at = db.GetUpdatedDate("thana", "updated_at");

                if (Thana_updated_at.equals("")) {
                    Thana_updated_at = "2016-11-01";
//					requestJson = Json_Value.Thana_Json(Thana_updated_at, getPreference("Territory_Id"),"1");
                    requestJson = db.MultiTerritoryId("1", Thana_updated_at, db.SingleTerritoryId("1"), getPreference("SO"), "2", MAC_Number);
                    responseThana = JsonParse.makeServiceCall(url, requestJson);
                } else {
//					requestJson = Json_Value.Thana_Json(Thana_updated_at, getPreference("Territory_Id"),"0");
                    requestJson = db.MultiTerritoryId("0", Thana_updated_at, db.SingleTerritoryId("1"), getPreference("SO"), "2", MAC_Number);
                    responseThana = JsonParse.makeServiceCall(url, requestJson);
                }


                Log.e("THANA requestJson", requestJson);
                Log.e("THANA RESPONSE JSON", responseThana);

            } catch (Exception e) {
            }

            return null;
        }

        @Override
        protected void onPostExecute(String file_url) {

            ac.runOnUiThread(new Runnable() {
                @Override
                public void run() {


                    try {

                        if (responseThana != null) {

                            ackList.clear();

                            Log.e("responseThana", responseThana);
                            JSONObject jsonObj = new JSONObject(responseThana);

                            // Getting JSON Array node
                            ThanaList = jsonObj.getJSONArray("thana_list");

                            for (int i = 0; i < ThanaList.length(); i++) {
                                JSONObject c = ThanaList.getJSONObject(i);

                                JSONObject obj = c.getJSONObject("Thana");
                                String id = obj.getString("id");
                                String name = obj.getString("name");

                                JSONObject obj2 = c.getJSONObject("ThanaTerritory");
                                String updated_at = obj2.getString("updated_at");
                                String action = obj2.getString("action");

                                Log.e("action:", action);


                                HashMap<String, String> map = new HashMap<String, String>();
                                map.put("thana_id", id);
                                map.put("thana_name", name);
                                map.put("updated_at", updated_at);
                                map.put("so_id", getPreference("SO"));


                                //if(action.equalsIgnoreCase("1"))
                                if (action.equalsIgnoreCase("1") && !db.checkDuplicate("thana", "thana_id", id))
                                    db.InsertTable(map, "thana");
                                else
                                    db.UpdateTable(map, "thana", "thana_id", id);
                                ackList.add(id);

                            }

                        } else {
                            Log.e("ServiceHandler", "Couldn't get any thana data from the url");
                        }
                    } catch (Exception e) {/*Toast.makeText(getApplicationContext(), Constants.SERVER_MESSAGE, 1000).show();*/}
                }
            });


            //			pDialog.dismiss();
            Thana_updated_at = db.GetUpdatedDate("thana", "updated_at");
            if (Thana_updated_at.equals("")) {
                //progressBar1.setVisibility(View.GONE);
                loadingName.setText("Data is not available  in Thana Table");
            } else


                new Async_Product_Fraction_Table().execute();
        }

    }

    //...............................GET Territory Thana........................................
    String product_fraction_update, response_product_Fraction_slabe;
    JSONArray product_fraction_list;

    class Async_Product_Fraction_Table extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            db.excQuery("delete  from product_fraction_slab");
            loadingName.setText("Product Fraction Loading.......");
        }

        @Override
        protected String doInBackground(String... args) {

            try {
                String url = URL.GET_PRODUCT_FRACTION_SLABE;

                product_fraction_update = db.GetUpdatedDate("product_fraction_slab", "updated_at");

                product_fraction_update = "2016-11-01";
                String MyJson = Json_Value.product_combination_Json(product_fraction_update, getPreference("SO"), "1", MAC_Number);
               // Log.e("product_fraction_update:", MyJson);
                response_product_Fraction_slabe = JsonParse.makeServiceCall(url, MyJson);


            } catch (Exception e) {

            }

            return null;
        }

        @Override
        protected void onPostExecute(String file_url) {

            ac.runOnUiThread(new Runnable() {
                @Override
                public void run() {


                    try {

                        if (response_product_Fraction_slabe != null) {

                           // Log.e("product_fraction_update ", response_product_Fraction_slabe);
                            JSONObject jsonObj = new JSONObject(response_product_Fraction_slabe);

                            // Getting JSON Array node
                            product_fraction_list = jsonObj.getJSONArray("product_fraciton_slab");


                            String insertProductFraction = "";
                            for (int i = 0; i < product_fraction_list.length(); i++) {

                                JSONObject c = product_fraction_list.getJSONObject(i);

                                JSONObject obj = c;
                                String id = obj.getString("id");
                                String sales_qty = obj.getString("sales_qty");
                                String base_qty = obj.getString("base_qty");
                                String product_id = obj.getString("product_id");
                                String use_for_sales = obj.getString("use_for_sales");
                                String use_for_bonus = obj.getString("use_for_bonus");
                                String updated_at = ParentActivity.getCurrentDate();

                                Log.e("fraction", product_id);


                                insertProductFraction += "("
                                        + product_id + ","
                                        + sales_qty + ","
                                        + base_qty + ","
                                        + use_for_sales + ","
                                        + use_for_bonus + ",'"
                                        + updated_at + "'),";

//                                Log.e("id", id);
//                                Log.e("product_price_id", product_price_id);
//                                Log.e("combination_id", combination_id);
//                                Log.e("product_id", product_id);
//                                Log.e("min_qty", min_qty);
//                                Log.e("price", price);
//
//
//                                HashMap<String, String> map = new HashMap<String, String>();
//                                map.put("product_id", product_id);
//                                map.put("combination_id", combination_id);
//                                map.put("min_quantity", min_qty);
//                                map.put("price", price);
//                                map.put("updated_at", updated_at);
//                                map.put("effective_date", effective_date);
//
//                                //if(action.equalsIgnoreCase("1")&&!db.checkDuplicate("product_combinations", "product_id", product_id))
//                                if (action.equalsIgnoreCase("1"))
//                                    db.InsertTable(map, "water_product_combination");
//                                else
//                                    db.UpdateTable(map, "water_product_combination", "product_id", product_id);
                            }

                            insertProductFraction = insertProductFraction.substring(0, insertProductFraction.length() - 1);
                            String insert_query = "INSERT INTO product_fraction_slab (product_id,sales_qty,base_qty,use_for_sale,use_for_bonus,updated_at) values" + insertProductFraction;
                            Log.e("insert_query", insert_query);
                            db.excQuery(insert_query);

                        } else {
                            Log.e("ServiceHandler+fraction", "Couldn't get any data from the url");

                        }
                    } catch (Exception e) {/*Toast.makeText(getApplicationContext(), Constants.SERVER_MESSAGE, 1000).show();*/}
                }
            });
//				pDialog.dismiss();


            new Get_TerritoryThana().execute();


        }

    }

    class Get_TerritoryThana extends AsyncTask<String, String, String> {
        String RESPONSE_TerritoryThan = "";

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            loadingName.setText(" Get Thana Territory Loading.......");

        }


        @Override
        protected String doInBackground(String... args) {


            try {
                String url = URL.GetTerritoryThana;

                String requestJsonTerritoryThan = db.MultiTerritoryId("", getPreference("PullTime"), db.SingleTerritoryId("1"), getPreference("SO"), "2", MAC_Number);
                RESPONSE_TerritoryThan = JsonParse.makeServiceCall(url, requestJsonTerritoryThan);

				/*if(getPreference("thana_territory").equalsIgnoreCase("NO PREFERENCE"))
				{
					String requestJson = db.MultiTerritoryId("1","2016-11-01",db.SingleTerritoryId("1"),getPreference("SO"),"2");
					Log.e("","TerritoryThanaRequestJson"+requestJson);
					RESPONSE = JsonParse.makeServiceCall(url, requestJson);
				}*/


            } catch (Exception e) {
            }

            return null;
        }

        @Override
        protected void onPostExecute(String file_url) {

            ac.runOnUiThread(new Runnable() {
                @Override
                public void run() {

                    try {

                        Log.e("Get TerritoryThana: ", RESPONSE_TerritoryThan);


                        if (RESPONSE_TerritoryThan != null) {


                            JSONObject jsonObj = new JSONObject(RESPONSE_TerritoryThan);
                            JSONArray jsonArray = jsonObj.getJSONArray("thana_list");

                            for (int i = 0; i < jsonArray.length(); i++) {
                                JSONObject data12 = jsonArray.getJSONObject(i);
                                JSONObject data = data12.getJSONObject("Thana");


                                String thana_id = data.getString("id");
                                String territory_id = data.getString("territory_id");

                                HashMap<String, String> map1 = new HashMap<String, String>();

                                map1.put("thana_id", thana_id);
                                map1.put("territory_id", territory_id);
//								db.InsertTable(map1, "thana_territory");
//								savePreference("thana_territory", "1");
                                if (!db.checkDuplicate("thana_territory", "thana_id", thana_id))
                                    db.InsertTable(map1, "thana_territory");
                                else
                                    db.UpdateTable(map1, "thana_territory", "thana_id", thana_id);
                            }
                        } else {
                            Log.e("ServiceHandler", "Couldn't get any data from the url");
                        }
                    } catch (Exception e) {
                    }
                }
            });


            new AsyncMarket_Table().execute();
        }

    }

    String Market_updated_at;

    class AsyncMarket_Table extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            loadingName.setText("Market Loading.......");
        }

        @Override
        protected String doInBackground(String... args) {

            try {
                String url = URL.Market_Table;

                String requestJson = "";
				/*Market_updated_at = db.GetUpdatedDate("markets", "updated_at");

				if(Market_updated_at.equals(""))
				{
					Market_updated_at = "2016-11-01";
//					requestJson = Json_Value.Market_Json(Market_updated_at,getPreference("Territory_Id"),getPreference("SO"),"1");
					requestJson = db.MultiTerritoryId("1",Market_updated_at,db.SingleTerritoryId("1"),getPreference("SO"),"2");
					responseMarket = JsonParse.makeServiceCall(url, requestJson);

				}
				else
				{
					Market_updated_at = "2016-11-01";
//					requestJson= Json_Value.Market_Json(Market_updated_at,getPreference("Territory_Id"),getPreference("SO"),"0");
					requestJson = db.MultiTerritoryId("0",Market_updated_at,db.SingleTerritoryId("1"),getPreference("SO"),"2");
					responseMarket = JsonParse.makeServiceCall(url, requestJson);

				}*/

                requestJson = db.MultiTerritoryId("", getPreference("PullTime"), db.SingleTerritoryId("1"), getPreference("SO"), "2", MAC_Number);
                responseMarket = JsonParse.makeServiceCall(url, requestJson);

                Log.e("Market requestJson:", requestJson);
                Log.e("MARKET_RESPONSE:", responseMarket);

            } catch (Exception e) {
            }

            return null;
        }

        @Override
        protected void onPostExecute(String file_url) {

            ac.runOnUiThread(new Runnable() {
                @Override
                public void run() {


                    try {

                        if (responseMarket != null) {
                            ackList.clear();

                            Log.e("response", responseMarket);
                            JSONObject jsonObj = new JSONObject(responseMarket);

                            // Getting JSON Array node
                            MarketList = jsonObj.getJSONArray("market_list");

                            for (int i = 0; i < MarketList.length(); i++) {
                                JSONObject c = MarketList.getJSONObject(i);

                                JSONObject obj = c.getJSONObject("Market");
                                String id = obj.getString("id");
                                String name = obj.getString("name");
                                String thana_id = obj.getString("thana_id");
                                String updated_at = obj.getString("updated_at");
                                String territory_id = obj.getString("territory_id");
                                String address = obj.getString("address");
                                String isDeactivated = obj.getString("is_active");
                                String location_type = obj.getString("location_type");


                                String is_deactivated = "";
                                if (isDeactivated.equalsIgnoreCase("1"))
                                    is_deactivated = "0";
                                else
                                    is_deactivated = "1";


                                HashMap<String, String> map = new HashMap<String, String>();
                                map.put("so_id", getPreference("SO"));
                                map.put("thana_id", thana_id);
                                map.put("location_type_id", location_type);
                                map.put("territory_id", territory_id);
                                map.put("market_name", name);
                                map.put("address", address);
                                map.put("isDeactivated", is_deactivated);
                                map.put("market_id", id);
                                map.put("isPushed", "1");
                                map.put("updated_at", updated_at);

//								if(action.equalsIgnoreCase("1") && !db.checkDuplicate("markets", "market_id", id))
                                if (!db.checkDuplicate("markets", "market_id", id))
                                    db.InsertTable(map, "markets");
                                else
                                    db.UpdateTable(map, "markets", "market_id", id);


                                ackList.add(id);

                            }

                            if (ackList.size() >= 1)
                                new AckJson("callback_market_list", ackList).execute();

                        } else {
                            Log.e("ServiceHandler", "Couldn't get any data from the url");
                        }
                    } catch (Exception e) {/*Toast.makeText(getApplicationContext(), Constants.SERVER_MESSAGE, 1000).show();*/}
                }
            });
            //			pDialog.dismiss();
			/*Market_updated_at = db.GetUpdatedDate("markets", "updated_at");
			if(Market_updated_at.equals(""))
			{
				progressBar1.setVisibility(View.GONE);
				loadingName.setText("Data is not available  in Market Table");
			}
			else*/

//            new AsyncProject_Product_price_Table().execute();
            //finish();
            //new AsyncOutlet_Table().execute();
            new AsyncOutlet_Categories_Table().execute();
        }

    }


    //----------------------------------Project_product_price-----------------------------------------------

    String Project_product_price_update;
    String responseProject_product_price;

    class AsyncProject_Product_price_Table extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();

            loadingName.setText("Outlet_Project_relation Loading.......");
        }

        @Override
        protected String doInBackground(String... args) {

            try {
                db.excQuery("delete from Project_product_prices");
                db.excQuery("delete from Project_Price_combination");
                db.excQuery("delete from Outlet_Project_relation");
                String url = URL.Product_project_price_Table;

                String MyJson;
                Project_product_price_update = db.GetUpdatedDate("Project_product_prices", "updated_at");
                if (Project_product_price_update.equals("")) {
                    Project_product_price_update = "2016-11-01";
                    MyJson = Json_Value.Product_price_Json(Project_product_price_update, getPreference("SO"), "1", MAC_Number);
                    responseProject_product_price = JsonParse.makeServiceCall(url, MyJson);
                }
                else {
                    MyJson = Json_Value.Product_price_Json(Project_product_price_update, getPreference("SO"), "0", MAC_Number);
                    responseProject_product_price = JsonParse.makeServiceCall(url, MyJson);
                }


                Log.e("PRODUCT_PRICE", responseProject_product_price + "+ " + MyJson);

            } catch (Exception e) {
            }

            return null;
        }

        @Override
        protected void onPostExecute(String file_url) {

            ac.runOnUiThread(new Runnable() {
                @Override
                public void run() {


                    try {

                        if (responseProject_product_price != null) {

                            Log.e("PRODUCT_PRICE ", responseProject_product_price);
                            JSONObject jsonObj = new JSONObject(responseProject_product_price);

                            // Getting JSON Array node
                            product_price_List = jsonObj.getJSONArray("product_price");
                            JSONArray product_combination = jsonObj.getJSONArray("product_combination");
                            JSONArray project_outlet_relation = jsonObj.getJSONArray("project_outlet_relation");

                            String insertString = "";
                            for (int i = 0; i < product_price_List.length(); i++) {

                                JSONObject c = product_price_List.getJSONObject(i);

                                JSONObject obj = c.getJSONObject("ProductPrice");
                                String id = obj.getString("product_id");
                                String target_custommer = obj.getString("target_custommer");
                                String institute_id = obj.getString("institute_id");
                                String general_price = obj.getString("general_price");
                                String product_price_id = obj.getString("id");
                                String vat = obj.getString("vat");
                                String has_combination = obj.getString("has_combination");
                                String updated_at = obj.getString("updated_at");
                                String effective_date = obj.getString("effective_date");
                                String action = obj.getString("action");

                                if (vat == "") {
                                    vat = "null";
                                }

                                insertString += "("
                                        + id + ","
                                        + target_custommer + ","
                                        + product_price_id + ","
                                        + institute_id + ",'"
                                        + vat + "',"
                                        + has_combination + ","
                                        + general_price + ",'"
                                        + effective_date + "','"
                                        + updated_at + "'),";

                                /*HashMap<String, String> map = new HashMap<String, String>();
                                map.put("product_id", id);
                                map.put("target_custommer", target_custommer);
                                map.put("institute_id", institute_id);
                                map.put("vat", vat);
                                map.put("has_combination",has_combination);
                                map.put("price", general_price);
                                map.put("updated_at", updated_at);
                                map.put("effective_date", effective_date);



                                //if(action.equalsIgnoreCase("1")&&!db.checkDuplicate("product_prices", "product_id", id))
                                if (action.equalsIgnoreCase("1"))
                                    db.InsertTable(map, "product_prices");
                                else
                                    db.UpdateTable(map, "product_prices", "product_id", id);*/
                            }
                            insertString = insertString.substring(0, insertString.length() - 1);
                            String insert_query = "INSERT INTO Project_product_prices (product_id,target_custommer,product_price_id,institute_id,vat,has_combination,price,effective_date,updated_at) values" + insertString;
                            Log.e("insert_query_p_pr", insert_query);
                            db.excQuery(insert_query);


                          //  Log.e("Project_Price_combination", "Project_Price_combination");


                            String insertHotelAndRestaurantStringCombinations = "";
                            for (int i = 0; i < product_combination.length(); i++) {
                                JSONObject c = product_combination.getJSONObject(i);

                                JSONObject obj = c.getJSONObject("ProductCombination");
                                String id = obj.getString("id");
                                String product_price_id = obj.getString("product_price_id");
                                String combination_id = obj.getString("combination_id");
                                String product_id = obj.getString("product_id");
                                String min_qty = obj.getString("min_qty");
                                String price = obj.getString("price");
                                String updated_at = obj.getString("updated_at");
                                String effective_date = obj.getString("effective_date");
                                String action = obj.getString("action");


                                insertHotelAndRestaurantStringCombinations += "("
                                        + product_id + ","
                                        + combination_id + ","
                                        + min_qty + ","
                                        + product_price_id + ","
                                        + price + ",'"
                                        + effective_date + "','"
                                        + updated_at + "'),";

//                                Log.e("id", id);
//                                Log.e("product_price_id", product_price_id);
//                                Log.e("combination_id", combination_id);
//                                Log.e("product_id", product_id);
//                                Log.e("min_qty", min_qty);
//                                Log.e("price", price);
//
//
//                                HashMap<String, String> map = new HashMap<String, String>();
//                                map.put("product_id", product_id);
//                                map.put("combination_id", combination_id);
//                                map.put("min_quantity", min_qty);
//                                map.put("price", price);
//                                map.put("updated_at", updated_at);
//                                map.put("effective_date", effective_date);
//
//                                //if(action.equalsIgnoreCase("1")&&!db.checkDuplicate("product_combinations", "product_id", product_id))
//                                if (action.equalsIgnoreCase("1"))
//                                    db.InsertTable(map, "water_product_combination");
//                                else
//                                    db.UpdateTable(map, "water_product_combination", "product_id", product_id);
                            }

                            insertHotelAndRestaurantStringCombinations = insertHotelAndRestaurantStringCombinations.substring(0, insertHotelAndRestaurantStringCombinations.length() - 1);
                            String insert_query2 = "INSERT INTO Project_Price_combination (product_id,combination_id,min_quantity,product_price_id,price,effective_date,updated_at) values" + insertHotelAndRestaurantStringCombinations;
                            Log.e("insert_query", insert_query2);
                            db.excQuery(insert_query2);


                            Log.e("Outlet_Project_relation", "Outlet_Project_relation");


                            String Insert_Outlet_project_relation = "";
                            for (int i = 0; i < project_outlet_relation.length(); i++) {
                                JSONObject obj = project_outlet_relation.getJSONObject(i);

                                String id = obj.getString("id");
                                String outlet_id = obj.getString("outlet_id");
                                String institute_id = obj.getString("institute_id");
                                String product_price_id = obj.getString("product_price_id");
                                String start_date = obj.getString("start_date");
                                String end_date = obj.getString("end_date");
                                String project_id = obj.getString("project_id");


                                Insert_Outlet_project_relation += "("
                                        + outlet_id + ","
                                        + product_price_id + ", '"
                                        + start_date + "','"
                                        + end_date + "','"
                                        + project_id + "'),";

//                                Log.e("id", id);
//                                Log.e("product_price_id", product_price_id);
//                                Log.e("combination_id", combination_id);
//                                Log.e("product_id", product_id);
//                                Log.e("min_qty", min_qty);
//                                Log.e("price", price);
//
//
//                                HashMap<String, String> map = new HashMap<String, String>();
//                                map.put("product_id", product_id);
//                                map.put("combination_id", combination_id);
//                                map.put("min_quantity", min_qty);
//                                map.put("price", price);
//                                map.put("updated_at", updated_at);
//                                map.put("effective_date", effective_date);
//
//                                //if(action.equalsIgnoreCase("1")&&!db.checkDuplicate("product_combinations", "product_id", product_id))
//                                if (action.equalsIgnoreCase("1"))
//                                    db.InsertTable(map, "water_product_combination");
//                                else
//                                    db.UpdateTable(map, "water_product_combination", "product_id", product_id);
                            }

                            Insert_Outlet_project_relation = Insert_Outlet_project_relation.substring(0, Insert_Outlet_project_relation.length() - 1);
                            String insert_query3 = "INSERT INTO Outlet_Project_relation (outlet_id,product_price_id,Start_Date,End_dateta,project_id) values" + Insert_Outlet_project_relation;
                            Log.e("insert_query", insert_query3);
                            db.excQuery(insert_query3);


                        } else {
                            Log.e("ServiceHandler", "Couldn't get any data from the url");
                        }
                    } catch (Exception e) {/*Toast.makeText(getApplicationContext(), Constants.SERVER_MESSAGE, 1000).show();*/}
                }
            });
//				pDialog.dismiss();
            //finish();


            new AsyncOutlet_Categories_Table().execute();


        }


    }


    public class AckJson extends AsyncTask<String, String, String> {
        String Url;
        ArrayList<String> VALUE;
        String RESPONSE = "";

        public AckJson(String url, ArrayList<String> values) {
            this.Url = URL.DOMAIN + url;
            this.VALUE = values;
        }


        @Override
        protected void onPreExecute() {
            super.onPreExecute();

            pDialog = new ProgressDialog(ac);
            pDialog.setMessage("Calling Back to server. Please wait...");
            pDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            pDialog.setIndeterminate(false);
            pDialog.setCancelable(false);
            pDialog.show();
        }

        @Override
        protected String doInBackground(String... args) {


            Log.e(" VALUE :", "" + VALUE);
            RESPONSE = GetJson.fetchAckJSON(Url, VALUE);
            return null;
        }

        @Override
        public void onPostExecute(String file_url) {
            ac.runOnUiThread(new Runnable() {
                @SuppressLint("SetJavaScriptEnabled")
                @Override
                public void run() {

                    try {
                        Log.e("RESPONSE:(" + Url + ")", RESPONSE);

                        Log.e("RESPONSE :", RESPONSE);

                    } catch (Exception e) {
                    }

                }

            });

            pDialog.dismiss();

        }

    }

    String Outlet_Categories_updated_at;

    class AsyncOutlet_Categories_Table extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {

            loadingName.setText("Outlet Category Loading.......");
        }

        @Override
        protected String doInBackground(String... args) {

            try {
                String url = URL.Outlet_Categories_Table_URL;

                String requestJson = "";
                Outlet_Categories_updated_at = db.GetUpdatedDate("outlet_categories", "updated_at");
                Log.e("TTTTTTTTTTTTTTTT", "JJJJJJJJJJ  Outlet_Categories_updated_at  JJJJJJJ  " + Outlet_Categories_updated_at);
                if (Outlet_Categories_updated_at.equals("")) {
                    Outlet_Categories_updated_at = "2016-11-01";
                    requestJson = Json_Value.Outlet_Categories_Json(Outlet_Categories_updated_at, "1", MAC_Number, getPreference("SO"));
                    responseOutletCategory = JsonParse.makeServiceCall(url, requestJson);
                } else {
                    requestJson = Json_Value.Outlet_Categories_Json(Outlet_Categories_updated_at, "0", MAC_Number, getPreference("SO"));
                    responseOutletCategory = JsonParse.makeServiceCall(url, requestJson);
                }

                Log.e("OC: requestJson", requestJson);
                Log.e("responseOutletCategory", responseOutletCategory);

            } catch (Exception e) {
            }

            return null;
        }

        @Override
        protected void onPostExecute(String file_url) {

            ac.runOnUiThread(new Runnable() {
                @Override
                public void run() {


                    try {

                        if (responseOutletCategory != null) {

                            Log.e("responseOutletCategory ", responseOutletCategory);
                            JSONObject jsonObj = new JSONObject(responseOutletCategory);

                            // Getting JSON Array node
                            OutletCategoryList = jsonObj.getJSONArray("outlet_category_list");

                            for (int i = 0; i < OutletCategoryList.length(); i++) {
                                JSONObject c = OutletCategoryList.getJSONObject(i);

                                JSONObject obj = c.getJSONObject("OutletCategory");
                                String id = obj.getString("id");
                                String name = obj.getString("category_name");
                                String updated_at = obj.getString("updated_at");
                                String action = obj.getString("action");

                                Log.e("action", action);

                                HashMap<String, String> map = new HashMap<String, String>();
                                map.put("outlet_category_id", id);
                                map.put("outlet_category_name", name);
                                map.put("updated_at", updated_at);


                                if (action.equalsIgnoreCase("1") && !db.checkDuplicate("outlet_categories", "outlet_category_id", id))
                                    db.InsertTable(map, "outlet_categories");
                                else
                                    db.UpdateTable(map, "outlet_categories", "outlet_category_id", id);

                            }
                        } else {
                            Log.e("ServiceHandler", "Couldn't get any data from the url");
                        }
                    } catch (Exception e) {/*Toast.makeText(getApplicationContext(), Constants.SERVER_MESSAGE, 1000).show();*/}


                    //
                }
            });


            Outlet_Categories_updated_at = db.GetUpdatedDate("outlet_categories", "updated_at");
            if (Outlet_Categories_updated_at.equals("")) {
                //progressBar1.setVisibility(View.GONE);
                loadingName.setText("Data is not available in Outlet Categories Table");
            } else
                new AsyncOutlet_Table().execute();

        }

    }


    String Outlet_Update = "";

    class AsyncOutlet_Table extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();


            loadingName.setText("Outlet Loading.......");

        }

        @Override
        protected String doInBackground(String... args) {


            try {
                String url = URL.Outlet_Table_URL;

                //String MyJson = Json_Value.Outlet_Json(getPreference("SO"),"2016-11-01" ,getPreference("Territory_Id"), "1").replaceAll("&", "and");
                //responseOutlet = JsonParse.makeServiceCall(url, MyJson);


				/*Outlet_Update = db.GetUpdatedDate("outlets", "updated_at");

				if(Outlet_Update.equals(""))
				{
					Outlet_Update = "2016-11-01";
//					String MyJson = Json_Value.Outlet_Json(getPreference("SO"),Outlet_Update ,getPreference("Territory_Id"), "1").replaceAll("&", "and");
					String requestJson = db.MultiTerritoryId("1",Outlet_Update,db.SingleTerritoryId("1"),getPreference("SO"),"2");
					responseOutlet = JsonParse.makeServiceCall(url, requestJson);

				}
				else
				{
					Outlet_Update = "2016-11-01";
//					String MyJson = Json_Value.Outlet_Json(getPreference("SO"),Outlet_Update ,getPreference("Territory_Id"), "0").replaceAll("&", "and");
					String requestJson = db.MultiTerritoryId("0",Outlet_Update,db.SingleTerritoryId("1"),getPreference("SO"),"2");
					responseOutlet = JsonParse.makeServiceCall(url, requestJson);

				}*/

                String requestJson = db.MultiTerritoryId("", getPreference("PullTime"), db.SingleTerritoryId("1"), getPreference("SO"), "2", MAC_Number);
                responseOutlet = JsonParse.makeServiceCall(url, requestJson);

                Log.e("OUTLET_RESPONSE:", responseOutlet);


            } catch (Exception e) {
            }

            return null;
        }

        @Override
        protected void onPostExecute(String file_url) {

            ac.runOnUiThread(new Runnable() {
                @Override
                public void run() {


                    try {

                        if (responseOutlet != null) {
                            ackList.clear();
                            Log.e("responseOutlet ", responseOutlet);
                            JSONObject jsonObj = new JSONObject(responseOutlet);

                            // Getting JSON Array node
                            OutletList = jsonObj.getJSONArray("outlet_list");

                            for (int i = 0; i < OutletList.length(); i++) {
                                JSONObject c = OutletList.getJSONObject(i);

                                JSONObject obj = c.getJSONObject("Outlet");
                                String id = obj.getString("id");
                                String code = obj.getString("code");
                                String name = obj.getString("name");
                                String category_id = obj.getString("category_id");
                                String is_pharma_type = obj.getString("is_pharma_type");
                                String in_charge = obj.getString("in_charge");
                                String owner_name = obj.getString("ownar_name");
                                String address = obj.getString("address");
                                String mobile = obj.getString("mobile");
                                String is_ngo = obj.getString("is_ngo");
                                String updated_at = obj.getString("updated_at");
                                String market_id = obj.getString("market_id");
                                String thana_id = obj.getString("thana_id");
                                String territory_id = obj.getString("territory_id");
                                String instituteID = obj.getString("institute_id");
                                String project_id = obj.getString("project_id");
                                String latitude = obj.getString("latitude");
                                String longitude = obj.getString("longitude");
                                String bonus_type_id = obj.getString("bonus_type_id");
                                String isDeactivated = obj.getString("is_active");
//								String is_within_group = obj.getString("is_within_group");


                                String is_deactivated = "";
                                if (isDeactivated.equalsIgnoreCase("1"))
                                    is_deactivated = "0";
                                else
                                    is_deactivated = "1";


								/*HashMap<String,String> map=new HashMap<String,String>();
								map.put("so_id",getPreference("SO"));
								map.put("outlet_id",id);
								map.put("thana_id","");
								map.put("market_id",market_id);
								map.put("outlet_category_id",category_id);
								map.put("ngo_ins_id",instituteID);
								map.put("outlet_name",name);
								map.put("market_id",market_id);
								map.put("owner_name",owner_name);
								map.put("mobile",mobile);
								map.put("address",address);
								map.put("outlet_code", code);
								map.put("pharma_type" ,is_pharma_type);
								map.put("outlet_code", code);
								map.put("latitude" ,latitude);
								map.put("langitude", longitude);
								map.put("isNgo" ,is_ngo);
								map.put("isPushed", "1");
								map.put("bonus_party_type", "0");
								map.put("updated_at", updated_at);
								map.put("isUpdated", "0");*/

                                HashMap<String, String> map = new HashMap<String, String>();
                                map.put("outlet_id", id);
                                map.put("so_id", getPreference("SO"));
                                map.put("territory_id", territory_id);
                                map.put("thana_id", thana_id);
                                map.put("market_id", market_id);
                                map.put("outlet_category_id", category_id);
                                map.put("ngo_ins_id", instituteID);
                                map.put("outlet_name", name);
                                map.put("market_id", market_id);
                                map.put("owner_name", owner_name);
                                map.put("mobile", mobile);
                                map.put("address", address);
                                map.put("outlet_code", code);
                                map.put("pharma_type", is_pharma_type);
                                map.put("outlet_code", code);
                                map.put("latitude", latitude);
                                map.put("langitude", longitude);
                                map.put("isNgo", is_ngo);
                                map.put("isPushed", "1");
                                map.put("isDeactivated", is_deactivated);
                                map.put("bonus_party_type", bonus_type_id);
                                map.put("updated_at", updated_at);
                                map.put("isUpdated", "0");
//								map.put("is_within_group", is_within_group);
                                map.put("is_within_group", "1");


//								if(action.equalsIgnoreCase("1") && !db.checkDuplicate("outlets", "outlet_id", id))
                                if (!db.checkDuplicate("outlets", "outlet_id", id))
                                    db.InsertTable(map, "outlets");
                                else
                                    db.UpdateTable(map, "outlets", "outlet_id", id);
                                ackList.add(id);
                            }

                            if (ackList.size() >= 1)
                                new AckJson("callback_outlet_list", ackList).execute();


                        } else {
                            Log.e("ServiceHandler", "Couldn't get any data from the url");
                        }
                    } catch (Exception e) {/*Toast.makeText(getApplicationContext(), Constants.SERVER_MESSAGE, 1000).show();*/}

					/*if (pDialog.isShowing()) {
						pDialog.dismiss();
					}*/
                }
            });

			/*Outlet_Update = db.GetUpdatedDate("outlets", "updated_at");
			if(Outlet_Update.equals(""))
			{
				progressBar1.setVisibility(View.GONE);
				loadingName.setText("Data is not available in Outlet Table");
			}
			else*/
            new AsyncProduct_Categories_Table().execute();

        }

    }

    String product_categories_update;

    class AsyncProduct_Categories_Table extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();

            loadingName.setText("Product Category Loading.......");
        }

        @Override
        protected String doInBackground(String... args) {

            try {
                String url = URL.Product_Categories_Table_URL;

                String requestJson = "";

                product_categories_update = db.GetUpdatedDate("product_categories", "updated_at");
                Log.e("TTTTTTTTTTTTTTTT", " product_categories_update JJJJJJJJJJ" + product_categories_update);
                if (product_categories_update.equals("")) {
                    product_categories_update = "2016-11-01";
                    requestJson = Json_Value.Product_Categories_Json(product_categories_update, "1", MAC_Number, getPreference("SO"));
                    responseProductCategories = JsonParse.makeServiceCall(url, requestJson);
                } else {
                    requestJson = Json_Value.Product_Categories_Json(product_categories_update, "0", MAC_Number, getPreference("SO"));
                    responseProductCategories = JsonParse.makeServiceCall(url, requestJson);
                }

                Log.e("ProductCategoryJson: ", requestJson);
            } catch (Exception e) {
            }


            return null;
        }

        @Override
        protected void onPostExecute(String file_url) {

            ac.runOnUiThread(new Runnable() {
                @Override
                public void run() {


                    try {

                        if (responseOutlet != null) {

                            Log.e("ProductCategories: ", responseProductCategories);
                            JSONObject jsonObj = new JSONObject(responseProductCategories);

                            // Getting JSON Array node
                            ProductCategoriesList = jsonObj.getJSONArray("product_categories");

                            for (int i = 0; i < ProductCategoriesList.length(); i++) {
                                JSONObject c = ProductCategoriesList.getJSONObject(i);

                                JSONObject obj = c.getJSONObject("ProductCategory");

                                String id = obj.getString("id");
                                String name = obj.getString("name");
                                String updated_at = obj.getString("updated_at");
                                String action = obj.getString("action");

                                Log.e("action", action);

                                HashMap<String, String> map = new HashMap<String, String>();
                                map.put("so_id", getPreference("SO"));
                                map.put("category_id", id);
                                map.put("category_name", name);
                                map.put("updated_at", updated_at);

                                if (action.equalsIgnoreCase("1") && !db.checkDuplicate("product_categories", "category_id", id))
                                    db.InsertTable(map, "product_categories");
                                else
                                    db.UpdateTable(map, "product_categories", "category_id", id);


                            }
                        } else {
                            Log.e("ServiceHandler", "Couldn't get any data from the url");
                        }
                    } catch (Exception e) {/*Toast.makeText(getApplicationContext(), Constants.SERVER_MESSAGE, 1000).show();*/}

                }
            });

            product_categories_update = db.GetUpdatedDate("product_categories", "updated_at");

            if (product_categories_update.equals("")) {
                //progressBar1.setVisibility(View.GONE);
                loadingName.setText("Data is not available in Product Categories Table");
            } else
                new AsyncProduct_Type_Table().execute();
            //new AsyncProduct_Table().execute();
        }

    }

    String product_type_update;

    class AsyncProduct_Type_Table extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();

            loadingName.setText("Product Type Loading.......");
        }

        @Override
        protected String doInBackground(String... args) {

            try {
                String url = URL.Product_Type_Table_URL;


                product_type_update = db.GetUpdatedDate("product_types", "updated_at");
                if (product_type_update.equals("")) {
                    product_type_update = "2016-11-01";
                    String MyJson = Json_Value.product_types_Json(product_type_update, "1", MAC_Number, getPreference("SO"));
                    responseProductType = JsonParse.makeServiceCall(url, MyJson);
                } else {
                    String MyJson = Json_Value.product_types_Json(product_type_update, "0", MAC_Number, getPreference("SO"));
                    responseProductType = JsonParse.makeServiceCall(url, MyJson);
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

                    Log.e("responseProductType ", "....................." + responseProductType);

                    try {

                        if (responseProductType != null) {

                            Log.e("responseProductType ", responseProductType);
                            JSONObject jsonObj = new JSONObject(responseProductType);

                            // Getting JSON Array node
                            ProductTypeList = jsonObj.getJSONArray("product_types");

                            for (int i = 0; i < ProductTypeList.length(); i++) {
                                JSONObject c = ProductTypeList.getJSONObject(i);

                                JSONObject obj = c.getJSONObject("ProductType");
                                String id = obj.getString("id");
                                String name = obj.getString("name");
                                String updated_at = obj.getString("updated_at");
                                String action = obj.getString("action");


                                HashMap<String, String> map = new HashMap<String, String>();
                                map.put("so_id", getPreference("SO"));
                                map.put("product_type_id", id);
                                map.put("product_type_name", name);
                                map.put("updated_at", updated_at);

                                if (action.equalsIgnoreCase("1") && !db.checkDuplicate("product_types", "product_type_id", id))
                                    db.InsertTable(map, "product_types");
                                else
                                    db.UpdateTable(map, "product_types", "product_type_id", id);


                            }
                        } else {
                            Log.e("ServiceHandler", "Couldn't get any data from the url");
                        }
                    } catch (Exception e) {/*Toast.makeText(getApplicationContext(), Constants.SERVER_MESSAGE, 1000).show();*/}

                }
            });
            product_type_update = db.GetUpdatedDate("product_types", "updated_at");
            if (product_type_update.equals("")) {
                //progressBar1.setVisibility(View.GONE);
                loadingName.setText("Data is not available in Product Type Table");
            } else
                new AsyncProduct_History_Table().execute();

        }

    }

    class AsyncProduct_History_Table extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {

            loadingName.setText("Product History Loading.......");
        }

        @Override
        protected String doInBackground(String... args) {

            RESPONSE = "";
            try {
                String url = URL.PRODUCT_HISTORY_Table;

                RESPONSE = JsonParse.makeServiceCall(url);


            } catch (Exception e) {
            }

            return null;
        }

        @Override
        protected void onPostExecute(String file_url) {

            ac.runOnUiThread(new Runnable() {
                @Override
                public void run() {


                    try {

                        if (RESPONSE != null) {

                            db.deleteAllRow("product_history");
                            Log.e("responseHistoryProduct", RESPONSE);
                            JSONObject jsonObj = new JSONObject(RESPONSE);

                            // Getting JSON Array node
                            ProductHistoryList = jsonObj.getJSONArray("list");
                            Log.e("arraysize", ProductHistoryList.length() + "");
                            for (int i = 0; i < ProductHistoryList.length(); i++) {
                                JSONObject c = ProductHistoryList.getJSONObject(i);

                                //JSONObject obj = c.getJSONObject("OutletCategory");
                                String is_bonus = c.getString("is_bonus");
                                String start_date = c.getString("start_date");
                                String end_date = c.getString("end_date");
                                String product_id = c.getString("product_id");
                                String combination_id = c.getString("combination_id");

                                HashMap<String, String> map = new HashMap<String, String>();
                                map.put("is_bonus", is_bonus);
                                map.put("start_date", start_date);
                                map.put("end_date", end_date);
                                map.put("product_id", product_id);
                                map.put("combination_id", combination_id);
                                Log.e("product_idtest2", product_id);

                                long id = db.InsertTable(map, "product_history");
                                Log.e("product_idTest", id + "");
                                Log.e("is_bonus", is_bonus + "");

                            }
                        } else {
                            Log.e("ServiceHandler", "Couldn't get any data from the url");
                        }
                    } catch (Exception e) {
                        Log.e("product_idTest", e.getMessage() + "");
                    }


//
                }
            });

            new AsyncProduct_Table().execute();

        }

    }

    String Product_update;

    class AsyncProduct_Table extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            loadingName.setText("Product Loading.......");
        }

        @Override
        protected String doInBackground(String... args) {

            try {
                String url = URL.Product_Table;


                Product_update = "2016-11-01";
                String MyJson = Json_Value.products_Json(Product_update, getPreference("SO"), "1", MAC_Number);
                responseProduct = JsonParse.makeServiceCall(url, MyJson);

				/*Product_update = db.GetUpdatedDate("products", "updated_at");

				if(Product_update.equals(""))
				{
					Product_update = "2016-11-01";
					String MyJson = Json_Value.products_Json(Product_update, getPreference("SO"), "1");
					responseProduct = JsonParse.makeServiceCall(url, MyJson);
				}
				else
				{
					String MyJson = Json_Value.products_Json(Product_update, getPreference("SO"), "0");
					responseProduct = JsonParse.makeServiceCall(url, MyJson);
				}*/


            } catch (Exception e) {
            }

            return null;
        }

        @Override
        protected void onPostExecute(String file_url) {

            ac.runOnUiThread(new Runnable() {
                @Override
                public void run() {


                    try {

                        if (responseProduct != null) {

                            Log.e("responseProduct ", responseProduct);
                            JSONObject jsonObj = new JSONObject(responseProduct);

                            // Getting JSON Array node
                            ProductList = jsonObj.getJSONArray("products");

                            for (int i = 0; i < ProductList.length(); i++) {
                                JSONObject c = ProductList.getJSONObject(i);

                                JSONObject obj = c.getJSONObject("Product");
                                String id = obj.getString("id");
                                String name = obj.getString("name");
                                String product_code = obj.getString("product_code");
                                String product_category_id = obj.getString("product_category_id");
                                String product_type_id = obj.getString("product_type_id");
                                String updated_at = obj.getString("updated_at");
                                String is_pharma = obj.getString("is_pharma");
                                String order = obj.getString("order");
                                String unit = obj.getString("sales_measurement_unit_id");
                                String action = obj.getString("action");
                                String price_open_start = obj.getString("price_open_start");
                                String price_open_end = obj.getString("price_open_end");
                                String price_bonus_start = obj.getString("price_bonus_start");
                                String price_bonus_end = obj.getString("price_bonus_end");
//								String is_injectable = obj.getString("is_injectable");
                                String qty_in_base = obj.getString("qty_in_base");
                                String is_virtual = obj.getString("is_virtual");
                                String parent_id = obj.getString("parent_id");
                                String sale_unit_id = obj.getString("sales_measurement_unit_id");// Added 21 April 2021
                                String base_unit_id = obj.getString("base_measurement_unit_id");// Added 21 April 2021

                                HashMap<String, String> map = new HashMap<String, String>();
                                map.put("so_id", getPreference("SO"));
                                map.put("product_id", id);
                                map.put("product_name", name);
                                map.put("quantity", "");
                                map.put("product_category_id", product_category_id);
                                map.put("product_type_id", product_type_id);
                                map.put("updated_at", updated_at);
                                map.put("product_order", order);
                                map.put("price_open_start", price_open_start);
                                map.put("price_open_end", price_open_end);
                                map.put("price_bonus_start", price_bonus_start);
                                map.put("price_bonus_end", price_bonus_end);
//								map.put("is_injectable", is_injectable);
                                map.put("is_injectable", "0");
                                map.put("is_virtual", is_virtual);
                                map.put("parent_id", parent_id);
                                map.put("qty_in_base", qty_in_base);
                                map.put("sale_unit_id", sale_unit_id);// Added 21 April 2021
                                map.put("base_unit_id", base_unit_id);// Added 21 April 2021
                                if (action.equalsIgnoreCase("1") && !db.checkDuplicate("products", "product_id", id))
                                    db.InsertTable(map, "products");
                                else
                                    db.UpdateTable(map, "products", "product_id", id);

                            }
                        } else {
                            Log.e("ServiceHandler", "Couldn't get any data from the url");
                        }
                    } catch (Exception e) {/*Toast.makeText(getApplicationContext(), Constants.SERVER_MESSAGE, 1000).show();*/}
                }
            });
            Product_update = db.GetUpdatedDate("products", "updated_at");
            if (Product_update.equals("")) {
                //progressBar1.setVisibility(View.GONE);
                loadingName.setText("Data is not available in Product Data Table");
            } else
                new AsyncProduct_group_Table().execute();
        }

    }

    class AsyncProduct_group_Table extends AsyncTask<String, String, String> {

        String Product_group;
        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            loadingName.setText("Product Group Loading.......");
        }

        @Override
        protected String doInBackground(String... args) {

            try {
                String url = URL.Product_Group;

                String requestJson = "";

                requestJson = db.MultiTerritoryId("1", Thana_updated_at, getPreference("Child_Territory_Id"), getPreference("SO"), "2", MAC_Number);
                requestJson= new JSONObject(requestJson).put("group_id",new JSONArray(getPreference("product_group"))).toString();
                Product_group = JsonParse.makeServiceCall(url, requestJson);


//				String requestJson = db.MultiTerritoryId("1","2016-11-01",db.SingleTerritoryId("1"),getPreference("SO"),"2");
//				responseThana = JsonParse.makeServiceCall(url, requestJson);
                Log.e("Product_group_requestJson", requestJson);
                Log.e("Product_group_url", url);
                Log.e("Product_group_RESPONSE JSON", Product_group);

            } catch (Exception e) {
            }

            return null;
        }

        @Override
        protected void onPostExecute(String file_url) {

            ac.runOnUiThread(new Runnable() {
                @Override
                public void run() {

                    try {

                        if (Product_group != null) {
                            JSONArray group_array = new JSONObject(Product_group).getJSONArray("product_group_list");
                            for (int i = 0 ; i<group_array.length() ; i++){
                                HashMap<String, String> map = new HashMap<String, String>();
                                map.put("is_useable", "1");
                                db.UpdateTable(map, "products", "product_id", group_array.getInt(i)+"");
                            }


                        } else {
                            Log.e("ServiceHandler", "Couldn't get any thana data from the url");
                        }
                    } catch (Exception e) {/*Toast.makeText(getApplicationContext(), Constants.SERVER_MESSAGE, 1000).show();*/}
                }
            });


//			pDialog.dismiss();

           new getRemarksList().execute();
            //new AsyncMarket_Table().execute();

        }

    }





    class getRemarksList extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            loadingName.setText("  Remarks List Loading.......");
        }


        @Override
        protected String doInBackground(String... args) {

            RESPONSE = "";
            try {
                String url = URL.NCP_REMARKS_LIST;


                String requestJson = Json_Value.NCP_Collection(getPreference("SO"), MAC_Number);
                Log.e("Json", "get_Outlet: " + requestJson);
                RESPONSE = JsonParse.makeServiceCall(url, requestJson);


            } catch (Exception e) {
            }

            return null;
        }

        @Override
        protected void onPostExecute(String file_url) {

            ac.runOnUiThread(new Runnable() {
                @Override
                public void run() {

                    try {


                        Log.e("Json", "get_outlet: " + RESPONSE);


                        if (RESPONSE != null) {


                            JSONObject jsonObj = new JSONObject(RESPONSE);
                            JSONArray b = jsonObj.getJSONArray("ncp_type");
//							JSONArray	jsonArray = jsonObj.getJSONArray("thana_list");
                            db.excQuery("delete  from ncp_remarks_list");
                            for (int i = 0; i < b.length(); i++) {
                                HashMap<String, String> map1 = new HashMap<String, String>();
                                map1.put("remarks_id", b.getJSONObject(i).getString("id"));
                                map1.put("name", b.getJSONObject(i).getString("name"));

                                db.InsertTable(map1, "ncp_remarks_list");

                            }


                        } else {
                            Log.e("ServiceHandler", "Couldn't get any data from the url");
                        }
                    } catch (Exception e) {
                    }
                }
            });

			/*Intent idn = new Intent(LoginActivity.this, MainActivity.class);
			startActivity(idn);
			finish();*/
            new getOfferType().execute();

        }

    }

    //...............................Offer_Type........................................
    class getOfferType extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            loadingName.setText("Get Offer type No Loading.......");
        }


        @Override
        protected String doInBackground(String... args) {

            RESPONSE = "";

            try {
                String url = URL.Offer_Type;

                String requestJson = Json_Value.NCP_Collection(getPreference("SO"), MAC_Number);
                Log.e("InstrumentNo Json", "" + requestJson);
                RESPONSE = JsonParse.makeServiceCall(url, requestJson);

            } catch (Exception e) {
            }



            return null;
        }

        @Override
        protected void onPostExecute(String file_url) {



                    try {

                        Log.e("offer_tyoe: ", "offer_tyoe: " + RESPONSE);


                        if (RESPONSE != null) {

                            db.excQuery("delete from offer_type");
                            JSONObject jsonObj = new JSONObject(RESPONSE);
                            JSONArray jsonArray = jsonObj.getJSONArray("offer_type");

                            for (int i = 0; i < jsonArray.length(); i++) {
                                JSONObject data = jsonArray.getJSONObject(i);

                                Log.e("InstrumentNo data: ", "InstrumentNo data: " + data.toString());

                                String id = data.getString("id");
                                String name = data.getString("name");
                                String status = data.getString("status");
                                String start_date = data.getString("start_dae");
                                String end_date = data.getString("end_date");
                                String updated_at = data.getString("updated_at");




                                HashMap<String, String> map1 = new HashMap<String, String>();
                                map1.put("offer_id", id);
                                map1.put("offer_name", name);
                                map1.put("start_date", start_date);
                                map1.put("end_date", end_date);
                                map1.put("status", status);
                                map1.put("updated_at", updated_at);


                                db.InsertTable(map1, "offer_type");


                            }
//								savePreference("CreditCollectionCheck", "1");
                        } else {
                            Log.e("ServiceHandler", "Couldn't get any data from the url");
                        }

                    } catch (Exception e) {
                    }


            new AsyncMeasurement_Unit_able().execute();

        }

    }










    //...........................
    String Measurement_update;

    class AsyncMeasurement_Unit_able extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            loadingName.setText("Measurement Unit Loading.......");
        }

        @Override
        protected String doInBackground(String... args) {

            try {
                String url = URL.Measurement_Unit_Table;


                Measurement_update = db.GetUpdatedDate("unit", "updated_at");
                if (Measurement_update.equals("")) {
                    Measurement_update = "2016-11-01";
                    String MyJson = Json_Value.measurement_unit_Json(Measurement_update, "1", MAC_Number, getPreference("SO"));
                    responseMeasurementUnit = JsonParse.makeServiceCall(url, MyJson);
                } else {
                    String MyJson = Json_Value.measurement_unit_Json(Measurement_update, "0", MAC_Number, getPreference("SO"));
                    responseMeasurementUnit = JsonParse.makeServiceCall(url, MyJson);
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


                    try {

                        if (responseMeasurementUnit != null) {

                            Log.e("MeasurementUnit ", responseMeasurementUnit);
                            JSONObject jsonObj = new JSONObject(responseMeasurementUnit);

                            // Getting JSON Array node
                            MeasurementUnitList = jsonObj.getJSONArray("measurement_units");

                            for (int i = 0; i < MeasurementUnitList.length(); i++) {
                                JSONObject c = MeasurementUnitList.getJSONObject(i);
                                JSONObject obj = c.getJSONObject("MeasurementUnit");
                                String id = obj.getString("id");
                                String name = obj.getString("name").replaceAll("and", "&");
                                String updated_at = obj.getString("updated_at");
                                String action = obj.getString("action");


                                HashMap<String, String> map = new HashMap<String, String>();
                                map.put("so_id", getPreference("SO"));
                                map.put("unit_id", id);
                                map.put("unit_name", name);
                                map.put("updated_at", updated_at);


                                if (action.equalsIgnoreCase("1") && !db.checkDuplicate("unit", "unit_id", id))
                                    db.InsertTable(map, "unit");
                                else
                                    db.UpdateTable(map, "unit", "unit_id", id);

                            }
                        } else {
                            Log.e("ServiceHandler", "Couldn't get any data from the url");
                        }
                    } catch (Exception e) {/*Toast.makeText(getApplicationContext(), Constants.SERVER_MESSAGE, 1000).show();*/}
                }
            });
            Measurement_update = db.GetUpdatedDate("unit", "updated_at");
            if (Measurement_update.equals("")) {
                //progressBar1.setVisibility(View.GONE);
                loadingName.setText("Data is not available in Unit Table");
            } else
                new AsyncReceiveProduct_Table().execute();
        }

    }

    String ReceiveProduct_update;
    String ReceiveProductView_ID = "";
    String ChallanSize = "";
    String is_it_update = "NO";

    class AsyncReceiveProduct_Table extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            loadingName.setText("Challan Received Loading.......");
        }


        @Override
        protected String doInBackground(String... args) {

            try {
                String url = URL.Received_Product_Table;


                ReceiveProduct_update = db.GetUpdatedDate("challan", "updated_at");
                if (ReceiveProduct_update.equals("")) {
                    ReceiveProduct_update = "2016-11-01";
                    String MyJson = Json_Value.received_products_Json(getPreference("Store_Id"), ReceiveProduct_update, getPreference("SO"), "1", MAC_Number);
                    responseReceiveProduct = JsonParse.makeServiceCall(url, MyJson);
                    Log.e("mysjson", MyJson);
                } else {
                    String MyJson = Json_Value.received_products_Json(getPreference("Store_Id"), ReceiveProduct_update, getPreference("SO"), "0", MAC_Number);
                    responseReceiveProduct = JsonParse.makeServiceCall(url, MyJson);
                    Log.e("mysjson1", MyJson);
                }


                Log.e("CHALLANReceiveProduct", responseReceiveProduct);

            } catch (Exception e) {
            }

            return null;
        }

        @Override
        protected void onPostExecute(String file_url) {

            ac.runOnUiThread(new Runnable() {
                @Override
                public void run() {

                    char p = '"';
                    String measurementUnitName = "";
                    String ProductName = "";
                    String ChallanDetails = "";
                    String challan_no = "";
                    try {

                        if (responseReceiveProduct != null) {
                            ackList.clear();

                            Log.e("responseReceiveProduct ", responseReceiveProduct);
                            JSONObject jsonObj = new JSONObject(responseReceiveProduct);

                            // Getting JSON Array node
                            ReceiveProductList = jsonObj.getJSONArray("challans");

                            ChallanSize = "" + ReceiveProductList.length();
                            Log.e("CHALAN SIZE:", "" + ReceiveProductList.length());

                            for (int i = 0; i < ReceiveProductList.length(); i++) {


                                JSONObject c = ReceiveProductList.getJSONObject(i);
                                String id = c.getString("id");
                                challan_no = c.getString("challan_no");
                                String challan_date = c.getString("challan_date");
                                String received_date = c.getString("received_date");
                                String updated_at = c.getString("updated_at");
                                String action = c.getString("action");


                                HashMap<String, String> map = new HashMap<String, String>();
                                map.put("so_id", getPreference("SO"));
                                map.put("chalan_id", id);
                                map.put("chalan_no", challan_no);
                                map.put("chalan_date", challan_date);
                                map.put("received_date", received_date);
                                map.put("updated_at", updated_at);


                                if (!received_date.equalsIgnoreCase("null")) {
                                    map.put("isAck", "1");
                                    map.put("status", "1");
                                    map.put("isProccesed", "1");
                                } else {
                                    map.put("status", "0");
                                    map.put("isProccesed", "0");
                                    map.put("isAck", "0");
                                }

                                ackList.add(id);

                                if (action.equalsIgnoreCase("1") && !db.checkDuplicate("challan", "chalan_id", id)) {
                                    db.InsertTable(map, "challan");
                                    is_it_update = "NO";

                                } else {
                                    map.remove("status");
                                    map.remove("isProccesed");
                                    map.remove("isAck");
                                    map.remove("received_date");
                                    db.UpdateTable(map, "challan", "chalan_id", id);
                                    is_it_update = "YES";
                                }


                                if (is_it_update.equalsIgnoreCase("YES")) {
//									db.delete_table_with_id("challan_details", "chalan_id", id);
                                }
                                Log.e(challan_no, "INSERTED");

                                JSONArray obj2 = c.getJSONArray("ChallanDetail");
                                Log.e("LENGTH ChallanDetails", "" + obj2.length());
                                for (int j = 0; j < obj2.length(); j++) {
                                    JSONObject s = obj2.getJSONObject(j);
                                    String challan_id = s.getString("challan_id");
                                    String product_id = s.getString("product_id");
                                    String measurement_unit_id = s.getString("measurement_unit_id");
                                    String challan_qty = s.getString("challan_qty");
                                    String received_qty = s.getString("received_qty");
                                    String batch_no = s.getString("batch_no");
                                    String expire_date = s.getString("expire_date");
                                    String inventory_status_id = s.getString("inventory_status_id");
                                    Cursor c2 = db.rawQuery("SELECT * FROM unit where unit_id=" + "'" + measurement_unit_id + "'");
                                    if (c2 != null) {
                                        if (c2.moveToFirst()) {
                                            do {
                                                measurementUnitName = c2.getString(c2.getColumnIndex("unit_name"));

                                            } while (c2.moveToNext());
                                        }
                                    }

                                    Cursor c3 = db.rawQuery("SELECT * FROM products where product_id=" + "'" + product_id + "'" + " LIMIT 1");

                                    Log.e("COUNT COUNT COUNT:", "" + c3.getCount());
                                    if (c3 != null) {
                                        if (c3.moveToFirst()) {
                                            do {
                                                ProductName = c3.getString(c3.getColumnIndex("product_name"));
                                            } while (c3.moveToNext());
                                        }
                                    }


                                    if (expire_date.trim().equals("") || expire_date.equalsIgnoreCase("null") || expire_date.equals(" "))
                                        ExpireDate = "null";
                                    else
                                        ExpireDate = expire_date;


                                    Log.e("ExpireDate:", ExpireDate);


                                    HashMap<String, String> map_details = new HashMap<String, String>();
                                    map_details.put("so_id", getPreference("SO"));
                                    map_details.put("chalan_id", challan_id);
                                    map_details.put("chalan_no", challan_no);
                                    map_details.put("product_id", product_id);
                                    map_details.put("quantity", challan_qty);
                                    map_details.put("received_quantity", received_qty);
                                    map_details.put("unit", measurement_unit_id);
                                    map_details.put("batch_no", batch_no);
                                    map_details.put("expire_date", ExpireDate);
                                    map_details.put("current_inventory_id", inventory_status_id);
                                    map_details.put("updated_at", updated_at);

                                    // If exists then its been deleted above before this part. So, Insert Only.
//									db.InsertTable(map_details, "challan_details");
                                    if (is_it_update.equalsIgnoreCase("YES")) {
                                        //db.delete_table_with_id("challan_details", "chalan_id", id);
                                        Log.e("--------------", "----------if condition----------");
                                    } else {

                                        Log.e("--------------", "----------else condition----------");
                                        // If exists then its been deleted above before this part. So, Insert Only.
                                        db.InsertTable(map_details, "challan_details");

                                    }
                                }
                            }

                            //new AckJson("", ackList).execute();


                        } else {
                            Log.e("ServiceHandler", "Couldn't get any data from the url");
                        }
                    } catch (Exception e) {/*Toast.makeText(getApplicationContext(), Constants.SERVER_MESSAGE, 1000).show();*/}
                }
            });


            if (db.GetUpdatedDate("so_stocks", "updated_at").equalsIgnoreCase(""))
                new GetCurrentStock().execute();
            else
                new AsyncNGO_Institutes_Table().execute();

        }

    }


    String ngo_ins_update;

    class AsyncNGO_Institutes_Table extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            loadingName.setText("NGO Institute Loading.......");
        }

        @Override
        protected String doInBackground(String... args) {

            try {
                String url = URL.NGO_Institutes_Table;


                ngo_ins_update = db.GetUpdatedDate("ngo", "updated_at");
                if (ngo_ins_update.equals("")) {
                    ngo_ins_update = "2016-11-01";
                    String MyJson = Json_Value.ngo_institutes_Json(getPreference("Office_Id"), ngo_ins_update, "1", MAC_Number, getPreference("SO"));
                    responseNGOInstitutes = JsonParse.makeServiceCall(url, MyJson);
                } else {
                    String MyJson = Json_Value.ngo_institutes_Json(getPreference("Office_Id"), ngo_ins_update, "0", MAC_Number, getPreference("SO"));
                    responseNGOInstitutes = JsonParse.makeServiceCall(url, MyJson);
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


                    try {

                        if (responseNGOInstitutes != null) {

                            Log.e("responseNGOInstitutes ", responseNGOInstitutes);
                            JSONObject jsonObj = new JSONObject(responseNGOInstitutes);

                            // Getting JSON Array node
                            NGOInstitutesList = jsonObj.getJSONArray("institutes");

                            Log.e("JsonLengthForNGo", NGOInstitutesList.length() + "");

                            for (int i = 0; i < NGOInstitutesList.length(); i++) {
                                JSONObject c = NGOInstitutesList.getJSONObject(i);

                                JSONObject obj = c.getJSONObject("Institute");
                                String id = obj.getString("id");
                                String name = obj.getString("name").replaceAll("and", "&");
                                String updated_at = obj.getString("updated_at");
                                String action = obj.getString("action");

                                HashMap<String, String> map = new HashMap<String, String>();
                                map.put("ngo_id", id);
                                map.put("ngo_name", name);
                                map.put("updated_at", updated_at);

                                if (action.equalsIgnoreCase("1") && !db.checkDuplicate("ngo", "ngo_id", id))
                                    db.InsertTable(map, "ngo");
                                else
                                    db.UpdateTable(map, "ngo", "ngo_id", id);


                            }
                        } else {
                            Log.e("ServiceHandler", "Couldn't get any data from the url");
                        }
                    } catch (Exception e) {/*Toast.makeText(getApplicationContext(), Constants.SERVER_MESSAGE, 1000).show();*/}
                }
            });
			/*ngo_ins_update = db.GetUpdatedDate("ngo", "updated_at");
			if(ngo_ins_update.equals(""))
			{
				progressBar1.setVisibility(View.GONE);
				loadingName.setText("Data is not available in NGO Institute Table");
			}
			else*/
            new AsyncWeeks_Table().execute();


        }

    }

    String Weeks_update;

    class AsyncWeeks_Table extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();


            loadingName.setText("Weeks Loading.......");
        }

        @Override
        protected String doInBackground(String... args) {

            try {

                String url = URL.Weeks_Table;

                Weeks_update = "2016-11-01";
                String MyJson = Json_Value.common_Json(Weeks_update, "1", MAC_Number, getPreference("SO"));
                Log.e("log.e", MyJson);
                responseWeeks = JsonParse.makeServiceCall(url, MyJson);

				/*Weeks_update = db.GetUpdatedDate("sales_weeks", "updated_at");
				if(Weeks_update.equals(""))
				{
					Weeks_update = "2016-11-01";
					String MyJson = Json_Value.common_Json(Weeks_update,"1");
					responseWeeks = JsonParse.makeServiceCall(url, MyJson);
				}
				else
				{
					String MyJson = Json_Value.common_Json(Weeks_update,"0");
					responseWeeks = JsonParse.makeServiceCall(url, MyJson);
				}*/

            } catch (Exception e) {
            }

            return null;
        }

        @Override
        protected void onPostExecute(String file_url) {

            ac.runOnUiThread(new Runnable() {
                @Override
                public void run() {


                    try {

                        if (responseWeeks != null) {

                            db.deleteAllRow("sales_weeks");
                            //Log.e("responseWeeks ", responseWeeks);
                            JSONObject jsonObj = new JSONObject(responseWeeks);

                            // Getting JSON Array node
                            WeeksList = jsonObj.getJSONArray("weeks");

                            for (int i = 0; i < WeeksList.length(); i++) {
                                JSONObject c = WeeksList.getJSONObject(i);

                                JSONObject obj = c.getJSONObject("Week");
                                String sales_week_id = obj.getString("id");
                                String week_name = obj.getString("week_name");
                                String updated_at = obj.getString("updated_at");

                                Log.e("sales_week_id: ", sales_week_id);
                                Log.e("week_name: ", week_name);
                                Log.e("updated_at: ", updated_at);


                                HashMap<String, String> map = new HashMap<String, String>();
                                map.put("sales_week_id", sales_week_id);
                                map.put("sales_week_name", week_name);
                                map.put("updated_at", updated_at);

                                Log.e("map: ", map.toString());

                                if (!db.checkDuplicate("sales_weeks", "sales_week_id", sales_week_id))
                                    db.InsertTable(map, "sales_weeks");
                                else
                                    db.UpdateTable(map, "sales_weeks", "sales_week_id", sales_week_id);


                            }


                        } else {
                            Log.e("ServiceHandler", "Couldn't get any data from the url");
                        }
                    } catch (Exception e) {/*Toast.makeText(getApplicationContext(), Constants.SERVER_MESSAGE, 1000).show();*/}
                }
            });
            //			pDialog.dismiss();
			/*Weeks_update = db.GetUpdatedDate("sales_weeks", "updated_at");
			if(Weeks_update.equals(""))
			{
				progressBar1.setVisibility(View.GONE);
				loadingName.setText("Data is not available in Weeks Table");
			}
			else*/
            new AsyncBank_Branch_Table().execute();

        }

    }

    String Bank_Branch_update;

    class AsyncBank_Branch_Table extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            loadingName.setText("Bank Loading.......");
        }

        @Override
        protected String doInBackground(String... args) {

            try {
                String url = URL.Bank_Branch_Table;
                Bank_Branch_update = "2016-11-01";
//					String MyJson = Json_Value.bank_Json(Bank_Branch_update, "1", getPreference("Territory_Id"));
                String MyJson = Json_Value.bank_Json(Bank_Branch_update, "1", db.SingleTerritoryId("1"), MAC_Number, getPreference("SO"));
                responseBank_Branch = JsonParse.makeServiceCall(url, MyJson);

				/*Bank_Branch_update = db.GetUpdatedDate("bank_banch", "updated_at");
				if(Bank_Branch_update.equals(""))
				{
					Bank_Branch_update = "2016-11-01";
//					String MyJson = Json_Value.bank_Json(Bank_Branch_update, "1", getPreference("Territory_Id"));
					String MyJson = Json_Value.bank_Json(Bank_Branch_update, "1", db.SingleTerritoryId("1"));
					responseBank_Branch = JsonParse.makeServiceCall(url, MyJson);
				}
				else
				{
//					String MyJson = Json_Value.bank_Json(Bank_Branch_update, "0", getPreference("Territory_Id"));
					String MyJson = Json_Value.bank_Json(Bank_Branch_update, "0", db.SingleTerritoryId("1"));
					responseBank_Branch = JsonParse.makeServiceCall(url, MyJson);
				}*/

            } catch (Exception e) {
            }

            return null;
        }

        @Override
        protected void onPostExecute(String file_url) {

            ac.runOnUiThread(new Runnable() {
                @Override
                public void run() {


                    try {

                        if (responseBank_Branch != null) {

                            Log.e("responseBank_Branch ", responseBank_Branch);
                            JSONObject jsonObj = new JSONObject(responseBank_Branch);

                            // Getting JSON Array node
                            Bank_BranchList = jsonObj.getJSONArray("BankBranch");

                            for (int i = 0; i < Bank_BranchList.length(); i++) {
                                JSONObject c = Bank_BranchList.getJSONObject(i);

                                JSONObject obj = c.getJSONObject("BankBranch");
                                String id = obj.getString("id");
                                String name = obj.getString("name").replaceAll("and", "&");
                                String updated_at = obj.getString("updated_at");
                                String action = obj.getString("action");


                                HashMap<String, String> map = new HashMap<String, String>();
                                map.put("soID", getPreference("SO"));
                                map.put("bank_banch_id", id);
                                map.put("bank_banch_name", name);
                                map.put("updated_at", updated_at);

                                if (action.equalsIgnoreCase("1") && !db.checkDuplicate("bank_banch", "bank_banch_id", id))
                                    db.InsertTable(map, "bank_banch");
                                else
                                    db.UpdateTable(map, "bank_banch", "bank_banch_id", id);


                            }
                        } else {
                            Log.e("ServiceHandler", "Couldn't get any data from the url");
                        }
                    } catch (Exception e) {/*Toast.makeText(getApplicationContext(), Constants.SERVER_MESSAGE, 1000).show();*/}
                }
            });
            new AsyncTerritory_Table().execute();
        }

    }


    //----------------------------------SMC_Products_Target-----------------------------------------------
    class AsyncTerritory_Table extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            loadingName.setText("Territory Loading.......");
        }

        @Override
        protected String doInBackground(String... args) {

            try {
                String url = URL.Territory_Table;
                String requestJson = "";
                String territory_update;
                territory_update = db.GetUpdatedDate("territory", "updated_at");
                Log.e("TTTTTTTTTTTTTTTT", "JJJJJJJJterritory_updateJJJJJJJJJ" + territory_update);
                if (territory_update.equals("")) {
                    territory_update = "2016-11-01";
                    requestJson = Json_Value.territory_Json(getPreference("Territory_Id"), territory_update, "1", MAC_Number, getPreference("SO"));
                    response_Territory = JsonParse.makeServiceCall(url, requestJson);
                } else {
                    requestJson = Json_Value.territory_Json(getPreference("Territory_Id"), territory_update, "0", MAC_Number, getPreference("SO"));
                    response_Territory = JsonParse.makeServiceCall(url, requestJson);
                }

                Log.e("Territory: requestJson", requestJson);
                Log.e("TerritoryTerritory", response_Territory);

            } catch (Exception e) {
            }

            return null;
        }

        @Override
        protected void onPostExecute(String file_url) {

            ac.runOnUiThread(new Runnable() {
                @Override
                public void run() {


                    try {

                        if (response_Territory != null) {

                            Log.e("response_Territory ", response_Territory);
                            JSONObject jsonObj = new JSONObject(response_Territory);

                            // Getting JSON Array node
                            Territory_List = jsonObj.getJSONArray("territory");

                            for (int i = 0; i < Territory_List.length(); i++) {
                                JSONObject c = Territory_List.getJSONObject(i);

                                JSONObject obj = c.getJSONObject("Territory");
                                String id = obj.getString("id");
                                String name = obj.getString("name");
                                String updated_at = obj.getString("updated_at");


                                String action = obj.getString("action");


                                HashMap<String, String> map = new HashMap<String, String>();
                                map.put("soID", getPreference("SO"));
                                map.put("territory_id", id);
                                map.put("territory_name", name);
                                map.put("updated_at", updated_at);

                                if (action.equalsIgnoreCase("1") && !db.checkDuplicate("territory", "territory_id", id))
                                    db.InsertTable(map, "territory");
                                else
                                    db.UpdateTable(map, "territory", "territory_id", id);
                            }
                        } else {
                            Log.e("ServiceHandler", "Couldn't get any data from the url");
                        }
                    } catch (Exception e) {/*Toast.makeText(getApplicationContext(), Constants.SERVER_MESSAGE, 1000).show();*/}
                }
            });
            //				pDialog.dismiss();
            //new AsyncProduct_Bonus_policy().execute();

            new AsyncDoctorName_Table().execute();
        }

    }


    //----------------------------------Bonus_policy-----------------------------------------------

    class AsyncProduct_Bonus_policy extends AsyncTask<String, String, String> {
        String response_Bonus_Policy;

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            loadingName.setText("Bonus_Policy Loading.......");
            Log.e("Bonus_policy_load", "Bonus_Policy Loading.......");
            db.excQuery("delete from Policy_Table");
            db.excQuery("delete from Bonus_Eligible_Group");
            db.excQuery("delete from Bonus_Eligible_Outlet_Categories");
            db.excQuery("delete from policy_root_product");
            db.excQuery("delete from policy_product_Option");
            db.excQuery("delete from policy_default_product");
            db.excQuery("delete from policy_option_price_slab");

        }

        @Override
        protected String doInBackground(String... args) {

            try {
                String url = URL.Bonus_Policy;


                String MyJson = Json_Value.Bonus_policy(getPreference("Territory_Id"), getPreference("SO"), MAC_Number);

                response_Bonus_Policy = JsonParse.makeServiceCall(url, MyJson);
                Log.e("Bonus_Policy:", MyJson + " Responce " + response_Bonus_Policy);


            } catch (Exception e) {
            }

            return null;
        }

        @Override
        protected void onPostExecute(String file_url) {


            try {

                if (response_Bonus_Policy != null) {

                    Log.e("response_Bonus_Policy ", response_Bonus_Policy);
                    JSONObject jsonObj = new JSONObject(response_Bonus_Policy);

                    // Getting JSON Array node
                    JSONObject Bonus_policy_Main;
                    for (int i = 0; i < jsonObj.getJSONArray("policy_list").length(); i++) {
                        Bonus_policy_Main = jsonObj.getJSONArray("policy_list").getJSONObject(i);

                        JSONObject policy_table;
                        JSONArray policy_group, policy_outlet_category, policy_root_product, policy_product_option, policy_option_price_slap;
                        policy_table = Bonus_policy_Main.getJSONObject("GroupWiseDiscountBonusPolicy");
                        policy_group = Bonus_policy_Main.getJSONArray("GroupWiseDiscountBonusPolicyToOutletGroup");
                        policy_outlet_category = Bonus_policy_Main.getJSONArray("GroupWiseDiscountBonusPolicyToOutletCategory");
                        policy_root_product = Bonus_policy_Main.getJSONArray("GroupWiseDiscountBonusPolicyProduct");
                        policy_product_option = Bonus_policy_Main.getJSONArray("GroupWiseDiscountBonusPolicyOption");


                        HashMap<String, String> map = new HashMap<>();
                        map.put("policy_id", policy_table.getString("id"));
                        map.put("start_date", policy_table.getString("start_date"));
                        map.put("policy_name",policy_table.getString("name"));
                        map.put("end_date", policy_table.getString("end_date"));
                        db.InsertTable(map, "Policy_Table");

                        for (int t = 0; t < policy_group.length(); t++) {
                            HashMap<String, String> map1 = new HashMap<>();
                            map1.put("Group_id", policy_group.getJSONObject(t).getString("outlet_group_id"));
                            map1.put("policy_id", policy_group.getJSONObject(t).getString("group_wise_discount_bonus_policy_id"));
                            db.InsertTable(map1, "Bonus_Eligible_Group");

                        }


                        for (int t = 0; t < policy_outlet_category.length(); t++) {
                            HashMap<String, String> map1 = new HashMap<>();
                            map1.put("category_id", policy_outlet_category.getJSONObject(t).getString("outlet_category_id"));
                            map1.put("policy_id", policy_outlet_category.getJSONObject(t).getString("group_wise_discount_bonus_policy_id"));
                            db.InsertTable(map1, "Bonus_Eligible_Outlet_Categories");

                        }

                        for (int t = 0; t < policy_root_product.length(); t++) {
                            HashMap<String, String> map1 = new HashMap<>();
                            map1.put("root_product_id", policy_root_product.getJSONObject(t).getString("product_id"));
                            map1.put("policy_id", policy_root_product.getJSONObject(t).getString("group_wise_discount_bonus_policy_id"));
                            db.InsertTable(map1, "policy_root_product");

                        }

                        for (int t = 0; t < policy_product_option.length(); t++) {
                            HashMap<String, String> map1 = new HashMap<>();
                            map1.put("policy_id", policy_product_option.getJSONObject(t).getString("discount_bonus_policy_id"));//group_wise_discount_bonus_policy_id
                            map1.put("option_id", policy_product_option.getJSONObject(t).getString("id"));
                            map1.put("main_min_qty", policy_product_option.getJSONObject(t).getString("min_qty")); // Added 12 January 2021
                            map1.put("min_qty", policy_product_option.getJSONObject(t).getString("min_qty_sale_unit")); // Added 15 jan 2022
                            map1.put("bonus_product_id", policy_product_option.getJSONObject(t).getString("bonus_product_id"));
                            map1.put("bonus_qty", policy_product_option.getJSONObject(t).getString("bonus_qty"));
                            map1.put("discount_type", policy_product_option.getJSONObject(t).getString("disccount_type"));
                            map1.put("discount_amount", policy_product_option.getJSONObject(t).getString("discount_amount"));
                            map1.put("policy_type", policy_product_option.getJSONObject(t).getString("policy_type"));
                            map1.put("unit_id", policy_product_option.getJSONObject(t).has("measurement_unit_id") ? policy_product_option.getJSONObject(t).getString("measurement_unit_id") : "null");
                            map1.put("min_memo_val", policy_product_option.getJSONObject(t).getString("min_memo_value")); //23 April2021 Added
                            map1.put("formula", policy_product_option.getJSONObject(t).getString("bonus_formula_text_with_product_id"));//23 April2021 Added
                            map1.put("formula_text", policy_product_option.getJSONObject(t).getString("bonus_formula_text"));//26 Jan 2021 Added
                            map1.put("qty_value_flag", policy_product_option.getJSONObject(t).getString("qty_value_flag"));//26 Jan 2021 Added
                            map1.put("deduct_from_value", policy_product_option.getJSONObject(t).getString("deduct_from_value"));//26 Jan 2021 Added
                            map1.put("min_value", policy_product_option.getJSONObject(t).getString("min_value"));//26 Jan 2021 Added
                            db.InsertTable(map1, "policy_product_Option");

                            JSONArray policy_deafult_product = policy_product_option.getJSONObject(t).
                                    getJSONArray("DiscountBonusPolicyDefaultBonusProductSelection");

                            for (int b = 0; b < policy_deafult_product.length(); b++) {
                                HashMap<String, String> map2 = new HashMap<>();
                                map2.put("policy_id", policy_deafult_product.getJSONObject(b).getString("discount_bonus_policy_id"));// group_wise_discount_bonus_policy_option_id
                                map2.put("discount_bonus_policy_option_id", policy_deafult_product.getJSONObject(b).getString("discount_bonus_policy_option_id"));
                                map2.put("product_id", policy_deafult_product.getJSONObject(b).getString("product_id")); //slab_id
                                db.InsertTable(map2, "policy_default_product");

                            }

                            policy_option_price_slap = policy_product_option.getJSONObject(t).getJSONArray("GroupWiseDiscountBonusPolicyOptionPriceSlab");
                            for (int b = 0; b < policy_option_price_slap.length(); b++) {
                                HashMap<String, String> map2 = new HashMap<>();
                                map2.put("policy_product_option_id", policy_option_price_slap.getJSONObject(b).getString("group_wise_discount_bonus_policy_option_id"));
                                map2.put("option_product_id", policy_option_price_slap.getJSONObject(b).getString("discount_product_id"));
                                map2.put("slab_id", policy_option_price_slap.getJSONObject(b).getString("slab_id"));
                                db.InsertTable(map2, "policy_option_price_slab");

                            }

                        }

                    }

                } else {
                    Log.e("ServiceHandler", "Couldn't get any data from the url");
                }
            } catch (Exception e) {/*Toast.makeText(getApplicationContext(), Constants.SERVER_MESSAGE, 1000).show();*/}

//				pDialog.dismiss();


            new AsyncProduct_Outlet_group().execute();


        }

    }

    //----------------------------------Bonus_policy Outlet-----------------------------------------------

    class AsyncProduct_Outlet_group extends AsyncTask<String, String, String> {

    	String response_Bonus_Policy;
    	JSONArray Bonus_policy_outlet;
        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            loadingName.setText("Bonus_Policy Outlet Group Loading.......");

            db.excQuery("delete from Bonus_Eligible_Outlets");

        }

        @Override
        protected String doInBackground(String... args) {

            try {
                String url = URL.Bonus_Policy_Outlet;


                String MyJson = Json_Value.Bonus_policy(getPreference("Territory_Id"), getPreference("SO"), MAC_Number);

                response_Bonus_Policy = JsonParse.makeServiceCall(url, MyJson);
                Log.e("Bonus_Policy:", MyJson + " Responce " + response_Bonus_Policy);


            } catch (Exception e) {
            }

            return null;
        }

        @Override
        protected void onPostExecute(String file_url) {


            try {

                if (response_Bonus_Policy != null) {

                    Log.e("response_Bonus_Policy ", response_Bonus_Policy);
                    JSONObject jsonObj = new JSONObject(response_Bonus_Policy);

                    // Getting JSON Array node
                    Bonus_policy_outlet = jsonObj.getJSONArray("outlet_group_list");
                    for (int i = 0; i < jsonObj.getJSONArray("outlet_group_list").length(); i++) {

                        JSONObject object = Bonus_policy_outlet.getJSONObject(i).getJSONObject("OutletGroupToOutlet");

                        HashMap<String, String> map = new HashMap<>();
                        map.put("outlet_id", object.getString("outlet_id"));
                        map.put("Group_id", object.getString("outlet_group_id"));
                        db.InsertTable(map, "Bonus_Eligible_Outlets");

                    }

                } else {
                    Log.e("ServiceHandler", "Couldn't get any data from the url");
                }
            } catch (Exception e) {/*Toast.makeText(getApplicationContext(), Constants.SERVER_MESSAGE, 1000).show();*/}

//				pDialog.dismiss();


            new AsyncProduct_combination_Table().execute();


        }

    }


    //----------------------------------Product_combination-----------------------------------------------

    String product_combination_update;

    class AsyncProduct_combination_Table extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            loadingName.setText("Product Combination Loading.......");
        }

        @Override
        protected String doInBackground(String... args) {

            try {
                String url = URL.product_combination_Table;


                product_combination_update = db.GetUpdatedDate("product_combinations", "updated_at");
                if (product_combination_update.equals("")) {
                    product_combination_update = "2016-11-01";
                    String MyJson = Json_Value.product_combination_Json(product_combination_update, getPreference("SO"), "1", MAC_Number);
                    Log.e("CombinationRequest:", MyJson);
                    response_product_combination = JsonParse.makeServiceCall(url, MyJson);
                } else {
                    String MyJson = Json_Value.product_combination_Json(product_combination_update, getPreference("SO"), "0", MAC_Number);

                    Log.e("CombinationRequest:", MyJson);
                    response_product_combination = JsonParse.makeServiceCall(url, MyJson);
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


                    try {

                        if (response_product_combination != null) {

                            Log.e("product_combination ", response_product_combination);
                            JSONObject jsonObj = new JSONObject(response_product_combination);

                            // Getting JSON Array node
                            product_combination_List = jsonObj.getJSONArray("product_combination");

                            Log.e("CombinationTableCount:", "" + product_combination_List.length());

                            String insertStringCombinations = "";
                            for (int i = 0; i < product_combination_List.length(); i++) {
                                JSONObject c = product_combination_List.getJSONObject(i);

                                JSONObject obj = c.getJSONObject("ProductCombination");
                                String id = obj.getString("id");
                                String product_price_id = obj.getString("product_price_id");
                                String combination_id = obj.getString("combination_id");
                                String product_id = obj.getString("product_id");
                                String min_qty = obj.getString("min_qty");
                                String price = obj.getString("price");
                                String updated_at = obj.getString("updated_at");
                                String effective_date = obj.getString("effective_date");
                                String action = obj.getString("action");


                                Log.e("id", id);
                                Log.e("product_price_id", product_price_id);
                                Log.e("combination_id", combination_id);
                                Log.e("product_id", product_id);
                                Log.e("min_qty", min_qty);
                                Log.e("price", price);


                                insertStringCombinations += "("

                                        + product_id + ","
                                        + combination_id + ","
                                        + min_qty + ","
                                        + price + ",'"
                                        + effective_date + "','"
                                        + id + "','"
                                        + updated_at + "'),";


//								HashMap<String,String> map=new HashMap<String,String>();
//								map.put("product_id", product_id);
//								map.put("combination_id", combination_id);
//								map.put("min_quantity", min_qty);
//								map.put("price", price);
//								map.put("updated_at",updated_at );
//								map.put("effective_date",effective_date );
//
//								//if(action.equalsIgnoreCase("1")&&!db.checkDuplicate("product_combinations", "product_id", product_id))
//								if(action.equalsIgnoreCase("1"))
//									db.InsertTable(map, "product_combinations");
//								else
//									db.UpdateTable(map, "product_combinations", "product_id", product_id);
                            }

                            insertStringCombinations = insertStringCombinations.substring(0, insertStringCombinations.length() - 1);
                            String insert_query = "INSERT INTO product_combinations (product_id,combination_id,min_quantity,price,effective_date,slab_id,updated_at) values" + insertStringCombinations;
                            Log.e("insert_query", insert_query);
                            db.excQuery(insert_query);
                        } else {
                            Log.e("ServiceHandler", "Couldn't get any data from the url");
                        }
                    } catch (Exception e) {/*Toast.makeText(getApplicationContext(), Constants.SERVER_MESSAGE, 1000).show();*/}
                }
            });
            //				pDialog.dismiss();
            product_combination_update = db.GetUpdatedDate("product_combinations", "updated_at");
            if (product_combination_update.equals("")) {
                //progressBar1.setVisibility(View.GONE);
                loadingName.setText("Data is not available in Product Combination Table");
            } else
                new AsyncProduct_price_Table().execute();


        }

    }

    //----------------------------------product_price-----------------------------------------------
    String product_price_update;

    class AsyncProduct_price_Table extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();

            loadingName.setText("Product Price Loading.......");
        }

        @Override
        protected String doInBackground(String... args) {

            try {
                String url = URL.Product_price_Table;


                product_price_update = db.GetUpdatedDate("product_prices", "updated_at");
                if (product_price_update.equals("")) {
                    product_price_update = "2016-11-01";
                    String MyJson = Json_Value.Product_price_Json(product_price_update, getPreference("SO"), "1", MAC_Number);
                    Log.e("myjson", MyJson);
                    response_product_price = JsonParse.makeServiceCall(url, MyJson);
                } else {
                    String MyJson = Json_Value.Product_price_Json(product_price_update, getPreference("SO"), "0", MAC_Number);
                    Log.e("myjson", MyJson);
                    response_product_price = JsonParse.makeServiceCall(url, MyJson);
                }


                Log.e("PRODUCT_PRICE", response_product_price);

            } catch (Exception e) {
            }

            return null;
        }

        @Override
        protected void onPostExecute(String file_url) {

            ac.runOnUiThread(new Runnable() {
                @Override
                public void run() {


                    try {

                        if (response_product_price != null) {

                            Log.e("PRODUCT_PRICE ", response_product_price);
                            JSONObject jsonObj = new JSONObject(response_product_price);

                            // Getting JSON Array node
                            product_price_List = jsonObj.getJSONArray("product_price");

                            String insertString = "";
                            for (int i = 0; i < product_price_List.length(); i++) {
                                JSONObject c = product_price_List.getJSONObject(i);

                                JSONObject obj = c.getJSONObject("ProductPrice");
                                String id = obj.getString("product_id");
                                String target_custommer = obj.getString("target_custommer");
                                String institute_id = obj.getString("institute_id");
                                String general_price = obj.getString("general_price");
                                String vat = obj.getString("vat");
                                String has_combination = obj.getString("has_combination");
                                String updated_at = obj.getString("updated_at");
                                String effective_date = obj.getString("effective_date");
                                String action = obj.getString("action");

                                if (vat == "") {
                                    vat = "null";
                                }

                                insertString += "("
                                        + id + ","
                                        + target_custommer + ","
                                        + institute_id + ",'"
                                        + vat + "',"
                                        + has_combination + ","
                                        + general_price + ",'"
                                        + effective_date + "','"
                                        + updated_at + "'),";

//								HashMap<String,String> map=new HashMap<String,String>();
//								map.put("product_id", id);
//								map.put("target_custommer", target_custommer);
//								map.put("institute_id", institute_id);
//								map.put("vat",vat);
//								map.put("has_combination",has_combination);
//								map.put("price",general_price );
//								map.put("updated_at", updated_at);
//								map.put("effective_date", effective_date);
//
//								//if(action.equalsIgnoreCase("1")&&!db.checkDuplicate("product_prices", "product_id", id))
//								if(action.equalsIgnoreCase("1"))
//									db.InsertTable(map, "product_prices");
//								else
//									db.UpdateTable(map, "product_prices","product_id", id);
                            }

                            insertString = insertString.substring(0, insertString.length() - 1);
                            String insert_query = "INSERT INTO product_prices (product_id,target_custommer,institute_id,vat,has_combination,price,effective_date,updated_at) values" + insertString;
                            Log.e("insert_query", insert_query);
                            db.excQuery(insert_query);
                        } else {
                            Log.e("ServiceHandler", "Couldn't get any data from the url");
                        }
                    } catch (Exception e) {/*Toast.makeText(getApplicationContext(), Constants.SERVER_MESSAGE, 1000).show();*/}
                }
            });
            //				pDialog.dismiss();
            //finish();

            product_price_update = db.GetUpdatedDate("product_prices", "updated_at");
            if (product_price_update.equals("")) {
                //progressBar1.setVisibility(View.GONE);
                loadingName.setText("Data is not available in Product Price Table");
            } else {
                //					new AsyncDoctorName_Table().execute();

                new AsyncDoctorName_Table().execute();
            }

        }


    }

    //----------------------------------DoctorName-----------------------------------------------

    String doctor_list_update;

    class AsyncDoctorName_Table extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();


				/*pDialog = new ProgressDialog(LoginActivity.this);
				pDialog.setMessage(" Please wait.....");
				pDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
				pDialog.setIndeterminate(false);
				pDialog.setCancelable(false);
				pDialog.show();*/

            loadingName.setText("Doctor Name Loading.......");
        }

        @Override
        protected String doInBackground(String... args) {

            try {


                String url = URL.DoctorName_Table;
//						String MyJson = Json_Value.doctor_list_Json(getPreference("Territory_Id"),"1");
//						String MyJson = db.MultiTerritoryId("1","2016-11-01",db.SingleTerritoryId("1"),getPreference("SO"),"2");
//					String MyJson = db.MultiTerritoryId("",getPreference("PullTime"),db.SingleTerritoryId("1"),getPreference("SO"),"2");
                String MyJson = db.MultiTerritoryId("1", "2016-11-01", db.SingleTerritoryId("1"), getPreference("SO"), "2", MAC_Number);
                Log.e("MyJson: ", MyJson);
                response_Doctor = JsonParse.makeServiceCall(url, MyJson);


            } catch (Exception e) {
            }

            return null;
        }

        @Override
        protected void onPostExecute(String file_url) {

            ac.runOnUiThread(new Runnable() {
                @Override
                public void run() {

                    Log.e("response_Doctor : ", "response_Doctor: " + response_Doctor);
                    try {

                        if (response_Doctor != null) {
                            db.deleteDoctorPush("doctor_registration");
                            Log.e("response_Doctor : ", response_Doctor);
                            JSONObject jsonObj = new JSONObject(response_Doctor);

                            // Getting JSON Array node
                            Doctor_List = jsonObj.getJSONArray("doctors");

                            for (int i = 0; i < Doctor_List.length(); i++) {
                                JSONObject c = Doctor_List.getJSONObject(i);

                                JSONObject obj = c.getJSONObject("Doctor");


                                Log.e(" id ", obj.getString("id"));
                                Log.e(" name ", obj.getString("name"));
                                Log.e(" doctor_qual_id ", obj.getString("doctor_qualification_id"));
                                Log.e(" doctor_type_id ", obj.getString("doctor_type_id"));
                                Log.e(" gender ", obj.getString("gender"));
                                Log.e(" territory_id ", obj.getString("territory_id"));
                                Log.e(" market_id ", obj.getString("market_id"));
                                Log.e(" thana_id ", obj.getString("thana_id"));
                                Log.e(" outlet_id ", obj.getString("outlet_id"));
                                Log.e(" clinic_name ", obj.getString("clinic_name"));

                                String id = obj.getString("id");
                                String name = obj.getString("name").replaceAll("and", "&");
                                String doctor_qualification_id = obj.getString("doctor_qualification_id");
                                String doctor_type_id = obj.getString("doctor_type_id");
                                String gender = obj.getString("gender");
                                String territory_id = obj.getString("territory_id");
                                String market_id = obj.getString("market_id");
                                String thana_id = obj.getString("thana_id");
                                String outlet_id = obj.getString("outlet_id");
                                String clinic_name = obj.getString("clinic_name");
                                String is_active = obj.getString("is_active");
									/*String created_at = obj.getString("created_at");
									String created_by = obj.getString("created_by");
									String updated_at = obj.getString("updated_at");
									String updated_by = obj.getString("updated_by");
									String temp_id = obj.getString("temp_id");
									String action = obj.getString("action");*/


                                HashMap<String, String> map = new HashMap<String, String>();
                                map.put("so_id", getPreference("SO"));
                                map.put("doctor_id", id);
                                map.put("territory_id", territory_id);
                                map.put("thana_id", thana_id);
                                map.put("market_id", market_id);
                                map.put("outlet_id", outlet_id);
                                map.put("doctor_name", name);
                                map.put("sex", gender);
                                map.put("qualification_id", doctor_qualification_id);
                                map.put("doctor_type_id", doctor_type_id);
                                map.put("clinic_name", clinic_name);
                                map.put("is_active", is_active);
                                map.put("isPushed", "1");
//								db.InsertTable(map, "doctor_registration");

                                db.InsertTable(map, "doctor_registration");
								/*if(!db.checkDuplicate("doctor_registration", "doctor_id", id))
									db.InsertTable(map,"doctor_registration");
								else
									db.UpdateTable(map, "doctor_registration", "doctor_id", id);*/


                            }

                            savePreference("PullTime", getCurrentDateTime());
                        } else {
                            Log.e("ServiceHandler", "Couldn't get any data from the url");
                        }
                    } catch (Exception e) {/*Toast.makeText(getApplicationContext(), Constants.SERVER_MESSAGE, 1000).show();*/}
                }
            });
//				pDialog.dismiss();
				/*doctor_list_update = GetUpdatedDate("doctor_table", "updated_at");
				if(doctor_list_update.equals(""))
				{
					progressBar1.setVisibility(View.GONE);
					loadingName.setText("Data is not available in Doctor Table");
				}
				else
				new AsyncGeneral_Notice_Table().execute();*/

            new AsyncGeneral_Notice_Table().execute();
        }

    }


    //----------------------------------General_Notice-----------------------------------------------

    class AsyncGeneral_Notice_Table extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();

            db.deleteAllRow("inbox_messages");
            loadingName.setText("General Notice Loading.......");
        }

        @Override
        protected String doInBackground(String... args) {

            try {
                String url = URL.General_Notice_Table;


                String updateDate = db.GetUpdatedDate("inbox_messages", "message_date");

                if (updateDate.equals("")) {
                    product_price_update = "2016-11-01";
                    String MyJson = Json_Value.Product_price_Json(updateDate, getPreference("SO"), "1", MAC_Number);
                    response_General_Notice = JsonParse.makeServiceCall(url, MyJson);
                } else {
                    String MyJson = Json_Value.Product_price_Json(updateDate, getPreference("SO"), "0", MAC_Number);
                    response_General_Notice = JsonParse.makeServiceCall(url, MyJson);
                }


                Log.e("response_General_Notice", "MessageResponse" + response_General_Notice);


            } catch (Exception e) {
            }

            return null;
        }

        @Override
        protected void onPostExecute(String file_url) {

            ac.runOnUiThread(new Runnable() {
                @Override
                public void run() {


                    try {

                        if (response_General_Notice != null) {


                            JSONObject jsonObj = new JSONObject(response_General_Notice);

                            // Getting JSON Array node
                            General_Notice_List = jsonObj.getJSONArray("inbox_message");

                            for (int i = 0; i < General_Notice_List.length(); i++) {
                                JSONObject c = General_Notice_List.getJSONObject(i);

                                JSONObject obj = c.getJSONObject("MessageList");
                                String id = obj.getString("id");
                                String name = obj.getString("message").replaceAll("and", "&");
                                String updated = obj.getString("created_at");
                                String action = obj.getString("action");

                                Log.e("ACTion", action);


                                HashMap<String, String> map = new HashMap<String, String>();
                                map.put("message", name);
                                map.put("message_id", id);
                                map.put("message_date", updated);
                                map.put("updated_at", updated);


                                if (action.equalsIgnoreCase("1") && !db.checkDuplicate("inbox_messages", "message_id", id))
                                    db.InsertTable(map, "inbox_messages");
                                else
                                    db.UpdateTable(map, "inbox_messages", "message_id", id);

                            }
                        } else {
                            Log.e("ServiceHandler", "Couldn't get any data from the url");
                        }
                    } catch (Exception e) {/*Toast.makeText(getApplicationContext(), Constants.SERVER_MESSAGE, 1000).show();*/}
                }
            });

            new AsyncGetClaims_Table().execute();
        }

    }


    class AsyncGetClaims_Table extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();

            loadingName.setText("Get Claims Loading.......");
        }

        @Override
        protected String doInBackground(String... args) {

            try {
                String url = URL.GetClaimsList;

                String MyJson = Json_Value.getclaims_Json(getPreference("Store_Id"), "2016-11-01", "1", MAC_Number, getPreference("SO"));
                response_GetClaim = JsonParse.makeServiceCall(url, MyJson);


            } catch (Exception e) {
            }

            return null;
        }

        @Override
        protected void onPostExecute(String file_url) {

            ac.runOnUiThread(new Runnable() {
                @Override
                public void run() {


                    try {

                        if (response_GetClaim != null) {
                            Log.e("", "response_GetClaim: " + response_GetClaim);


                            JSONObject jsonObj = new JSONObject(response_GetClaim);

                            // Getting JSON Array node
                            GetClaimList = jsonObj.getJSONArray("claims");

                            for (int i = 0; i < GetClaimList.length(); i++) {
                                JSONObject c = GetClaimList.getJSONObject(i);
                                String challan_no = c.getString("claim_id");
                                String claim_id = c.getString("id");
                                String challan_date = c.getString("challan_date");
                                String claim_by = c.getString("created_by");
                                String claim_details = c.getString("claim_details");


                                Log.e("", "challan_no: " + challan_no);
                                Log.e("", "claim_id: " + claim_id);
                                Log.e("", "challan_date: " + challan_date);
                                Log.e("", "claim_by:" + claim_by);


                                String claimDetails = "{" + Qtation + "Claim_Details" + Qtation + ":" + claim_details + "}";

                                Log.e("", "claimDetails" + claimDetails);

                                JSONObject jsonObj2 = new JSONObject(claimDetails);

                                // Getting JSON Array node
                                JSONArray ClaimsList2 = jsonObj2.getJSONArray("Claim_Details");

                                for (int j = 0; j < ClaimsList2.length(); j++) {
                                    JSONObject a = ClaimsList2.getJSONObject(j);
                                    String Product_id = a.getString("product_id");
                                    String Quantity = a.getString("quantity");
                                    String Claim_type = a.getString("claim_type");



									/*										if(!db.checkDuplicate("claims", "claim_id", claim_id))
										{
										HashMap<String,String> map1= new HashMap<String,String>();
										map1.put("challan_no", challan_no);
										map1.put("claim_id", claim_id);
										map1.put("claim_type", Claim_type);
										map1.put("product_id", Product_id);
										map1.put("quantity", Quantity);
										map1.put("claim_date",challan_date);
										map1.put("claim_by", claim_by);
										map1.put("ispushed", "1");
										map1.put("status", "Confirmed");
										db.InsertTable(map1, "claims");
										map1.clear();
										}
									 */

                                }

                                claimDetails = "";
                            }
                        } else {
                            Log.e("ServiceHandler", "Couldn't get any data from the url");
                        }
                    } catch (Exception e) {
                        Toast.makeText(ac, Constants.SERVER_MESSAGE, Toast.LENGTH_LONG).show();
                    }
                }
            });

            new AsyncDesignation_Table().execute();
        }

    }

    //----------------------------------Designation-----------------------------------------------


    class AsyncDesignation_Table extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();

            loadingName.setText("Designation Loading.......");
        }

        @Override
        protected String doInBackground(String... args) {

            try {
                String url = URL.Inbox_Designation_Table;
                response_Designation = JsonParse.makeServiceCall(url);

            } catch (Exception e) {
            }

            return null;
        }

        @Override
        protected void onPostExecute(String file_url) {

            ac.runOnUiThread(new Runnable() {
                @Override
                public void run() {


                    try {

                        if (response_Designation != null) {

                            Log.e("response_Designation: ", response_Designation);
                            JSONObject jsonObj = new JSONObject(response_Designation);

                            // Getting JSON Array node
                            Designation_List = jsonObj.getJSONArray("group_list");

                            for (int i = 0; i < Designation_List.length(); i++) {
                                JSONObject c = Designation_List.getJSONObject(i);

                                JSONObject obj = c.getJSONObject("UserGroup");
                                String id = obj.getString("id");
                                String name = obj.getString("name");


                                HashMap<String, String> map = new HashMap<String, String>();
                                map.put("designation_id", id);
                                map.put("designation_name", name);

                                if (!db.checkDuplicate("designation", "designation_id", id))
                                    db.InsertTable(map, "designation");
                                else
                                    db.UpdateTable(map, "designation", "designation_id", id);
                            }
                        } else {
                            Log.e("ServiceHandler", "Couldn't get any data from the url");
                        }
                    } catch (Exception e) {/*Toast.makeText(getApplicationContext(), Constants.SERVER_MESSAGE, 1000).show();*/}
                }
            });

            new AsyncCurrent_Promotion_Table().execute();
        }

    }


    //----------------------------------Current_Promotion-----------------------------------------------
    String Current_Promotion_update;
    char Q = '"';

    class AsyncCurrent_Promotion_Table extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();

            db.deleteAllRow("current_promotions");
            db.deleteAllRow("current_promotion_products");

            loadingName.setText("Current Promotion Loading.......");
        }

        @Override
        protected String doInBackground(String... args) {

            try {
                String url = URL.Current_Promotion;


                String MyJson = Json_Value.promotion_Json("2016-11-01", "1", MAC_Number, getPreference("SO"));
                responseCurrentPromotion = JsonParse.makeServiceCall(url, MyJson).replaceAll("&", "and");

					/*String responseCurrentPromotion3 = responseCurrentPromotion2.substring(23, responseCurrentPromotion2.length()-1);
					responseCurrentPromotion = "{"+Q+"promotion_message"+Q+":["+responseCurrentPromotion3+"]}";*/


            } catch (Exception e) {
            }

            return null;
        }

        @Override
        protected void onPostExecute(String file_url) {

            ac.runOnUiThread(new Runnable() {
                @Override
                public void run() {


                    try {

                        if (responseCurrentPromotion != null) {

                            Log.e("CurrentPromotion: ", "-----" + responseCurrentPromotion);
                            JSONObject jsonObj = new JSONObject(responseCurrentPromotion);

                            // Getting JSON Array node
//								CurrentPromotion_List = jsonObj.getJSONArray("promotion_message");
                            JSONObject CurrentPromotion_List12 = jsonObj.getJSONObject("promotion_message");

                            String _Message = CurrentPromotion_List12.getString("Message");
                            String _Products = CurrentPromotion_List12.getString("Products");

                            Log.e("Message: ", "---Message--" + _Message);
                            Log.e("Products: ", "---Products--" + _Products);

                            String Message = "{" + Q + "Messages" + Q + ":" + _Message + "}";

                            JSONObject jsonObj_Message = new JSONObject(Message);

                            JSONArray CurrentPromotion_List_Message = jsonObj_Message.getJSONArray("Messages");

                            for (int j = 0; j < CurrentPromotion_List_Message.length(); j++) {

                                JSONObject c = CurrentPromotion_List_Message.getJSONObject(j);

                                JSONObject obj = c.getJSONObject("MessageList");

                                String id = obj.getString("id");
                                String name = obj.getString("message");
                                Log.e("name  ", "name " + name);

                                HashMap<String, String> map = new HashMap<String, String>();
                                map.put("so_id", getPreference("SO"));
                                map.put("current_promotion_id", id);
                                map.put("message", name);
                                map.put("message_id", id);
                                db.InsertTable(map, "current_promotions");

                            }


                            String Products = "{" + Q + "Products" + Q + ":" + _Products + "}";

                            JSONObject jsonObj_Product = new JSONObject(Products);

                            // Getting JSON Array node
                            JSONArray CurrentPromotion_List_Product = jsonObj_Product.getJSONArray("Products");

                            for (int j = 0; j < CurrentPromotion_List_Product.length(); j++) {

                                JSONObject c = CurrentPromotion_List_Product.getJSONObject(j);

                                JSONObject obj = c.getJSONObject("MessageProduct");

                                String message_id = obj.getString("message_id");
                                String product_id = obj.getString("product_id");

                                Log.e("message_id  ", "message_id " + message_id);
                                Log.e("message_id  ", "message_id " + message_id);

                                HashMap<String, String> map = new HashMap<String, String>();
                                map.put("current_promotion_id", message_id);
                                map.put("product_id", product_id);
                                db.InsertTable(map, "current_promotion_products");

                            }


                        } else {
                            Log.e("ServiceHandler", "Couldn't get any data from the url");
                        }
                    } catch (Exception e) {/*Toast.makeText(getApplicationContext(), Constants.SERVER_MESSAGE, 1000).show();*/}
                }
            });

//						new AsyncSMC_Products_Target_Table().execute();
//				new GetMaterialCondition().execute();
            //new BonusTable().execute();
//			new LoginActivity.AsyncVisit_Plan_Table().execute();
            //new AsyncInbox_Designation_Table().execute();
            new AsyncVisit_Plan_Table().execute();
        }

    }


    //----------------------------------SMC_Products_Target-----------------------------------------------
    String SMC_Products_Target_update;

    class AsyncSMC_Products_Target_Table extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();


            pDialog = new ProgressDialog(context);
            pDialog.setMessage(" Please wait.....");
            pDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            pDialog.setIndeterminate(false);
            pDialog.setCancelable(false);
            pDialog.show();
        }

        @Override
        protected String doInBackground(String... args) {

            try {
                String url = URL.SMC_Products_Target_Table;


                SMC_Products_Target_update = db.GetUpdatedDate("smc_products_target", "updated_at");
                Log.e("", "SMC_Products_Target_update: " + SMC_Products_Target_update);

                if (SMC_Products_Target_update.equals("")) {
                    SMC_Products_Target_update = "2016-11-01";
                    String MyJson = Json_Value.SMC_Products_Target_Json(getPreference("Store_Id"), SMC_Products_Target_update, "1", MAC_Number, getPreference("SO"));
                    response_SMC_Products_Target = JsonParse.makeServiceCall(url, MyJson);
                } else {
                    String MyJson = Json_Value.SMC_Products_Target_Json(getPreference("Store_Id"), SMC_Products_Target_update, "0", MAC_Number, getPreference("SO"));
                    response_SMC_Products_Target = JsonParse.makeServiceCall(url, MyJson);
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


                    try {

                        if (response_SMC_Products_Target != null) {

                            Log.e("SMC_Products_Target: ", response_SMC_Products_Target);
							/*JSONObject jsonObj = new JSONObject(response_SMC_Products_Target);

							// Getting JSON Array node
							 SMC_Products_TargetList = jsonObj.getJSONArray("BankBranch");

							for (int i = 0; i < Bank_BranchList.length(); i++)
							{
								JSONObject c = Bank_BranchList.getJSONObject(i);

								JSONObject obj = c.getJSONObject("BankBranch");
								String id = obj.getString("id");
								String name = obj.getString("name").replaceAll("and", "&");*/


							/*ArrayList<String> smc_products_target=new ArrayList<String>();
								smc_products_target.add("smc_products_target");
								smc_products_target.add("so_id");
								smc_products_target.add("date");
								smc_products_target.add("product_name");
								smc_products_target.add("target_q");
								smc_products_target.add("target_v");
								smc_products_target.add("achievement_q");
								smc_products_target.add("achievement_v");
								CreateTable(smc_products_target);*/






							/*Log.e("HHHHHHHHHHHHHHHHh", "HHHHHHHHHHHHHH id "+id);
								Log.e("HHHHHHHHHHHHHHHHh", "HHHHHHHHHHHHHH name "+name);

							}*/
                        } else {
                            Log.e("ServiceHandler", "Couldn't get any data from the url");
                        }
                    } catch (Exception e) {/*Toast.makeText(getApplicationContext(), Constants.SERVER_MESSAGE, 1000).show();*/}
                }
            });
            pDialog.dismiss();
            new AsyncMonthly_Outlet_Coverage().execute();

        }

    }

    //----------------------------------Monthly_Outlet_Coverage-----------------------------------------------
    class AsyncMonthly_Outlet_Coverage extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();


            pDialog = new ProgressDialog(context);
            pDialog.setMessage(" Please wait.....");
            pDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            pDialog.setIndeterminate(false);
            pDialog.setCancelable(false);
            pDialog.show();
        }

        @Override
        protected String doInBackground(String... args) {

            try {
                String url = URL.Monthly_Outlet_Coverage_Target_Table;

                String monthly_outlet_update;
                monthly_outlet_update = db.GetUpdatedDate("monthly_outlet_coverage_target_table", "updated_at");
                if (monthly_outlet_update.equals("")) {
                    monthly_outlet_update = "2016-11-01";
                    String MyJson = Json_Value.common_Json(monthly_outlet_update, "1", MAC_Number, getPreference("SO")).replaceAll("&", "and");
                    response_Monthly_Outlet_Coverage = JsonParse.makeServiceCall(url, MyJson);
                } else {
                    String MyJson = Json_Value.common_Json(monthly_outlet_update, "0", MAC_Number, getPreference("SO")).replaceAll("&", "and");
                    response_Monthly_Outlet_Coverage = JsonParse.makeServiceCall(url, MyJson);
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


                    try {

                        if (response_Monthly_Outlet_Coverage != null) {

                            Log.e("MonthlyOutletCoverage: ", response_Monthly_Outlet_Coverage);
                            JSONObject jsonObj = new JSONObject(response_Monthly_Outlet_Coverage);

                            // Getting JSON Array node
                            Monthly_Outlet_CoverageList = jsonObj.getJSONArray("BankBranch");

                            for (int i = 0; i < Bank_BranchList.length(); i++) {
                                JSONObject c = Bank_BranchList.getJSONObject(i);

                                JSONObject obj = c.getJSONObject("BankBranch");
                                String id = obj.getString("id");
                                String name = obj.getString("name").replaceAll("and", "&");

                            }
                        } else {
                            Log.e("ServiceHandler", "Couldn't get any data from the url");
                        }
                    } catch (Exception e) {/*Toast.makeText(getApplicationContext(), Constants.SERVER_MESSAGE, 1000).show();*/}
                }
            });
            pDialog.dismiss();
            //new AsyncInbox_Designation_Table().execute();
        }

    }


    //----------------------------------Inbox_Designation-----------------------------------------------
    class AsyncInbox_Designation_Table extends AsyncTask<String, String, String> {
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
                String url = URL.Inbox_Designation_Table;

                String inbox_designation_updated_at;
                inbox_designation_updated_at = db.GetUpdatedDate("inbox_send_msg_table", "updated_at");

                if (inbox_designation_updated_at.equals("")) {
                    inbox_designation_updated_at = "2016-11-01";
                    String MyJson = Json_Value.common_Json(inbox_designation_updated_at, "1", MAC_Number, getPreference("SO")).replaceAll("&", "and");
                    response_Inbox_Designation = JsonParse.makeServiceCall(url, MyJson);
                } else {
                    String MyJson = Json_Value.common_Json(inbox_designation_updated_at, "0", MAC_Number, getPreference("SO")).replaceAll("&", "and");
                    response_Inbox_Designation = JsonParse.makeServiceCall(url, MyJson);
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


                    try {

                        if (response_Inbox_Designation != null) {

                            Log.e("Inbox_Designation: ", response_Inbox_Designation);
                            JSONObject jsonObj = new JSONObject(response_Inbox_Designation);

                            // Getting JSON Array node
                            Inbox_Designation_List = jsonObj.getJSONArray("BankBranch");

                            for (int i = 0; i < Bank_BranchList.length(); i++) {
                                JSONObject c = Bank_BranchList.getJSONObject(i);

                                JSONObject obj = c.getJSONObject("BankBranch");
                                String id = obj.getString("id");
                                String name = obj.getString("name").replaceAll("and", "&");


								/*								ArrayList<String> Nnbox_Send_Msg_table=new ArrayList<String>();
								Nnbox_Send_Msg_table.add("inbox_send_msg_table");
								Nnbox_Send_Msg_table.add(getPreference("SO"));
								Nnbox_Send_Msg_table.add(id);
								Nnbox_Send_Msg_table.add(name);
								InsertTable(Nnbox_Send_Msg_table);
								 */


                                Log.e("HHHHHHHHHHHHHHHHh", "HHHHHHHHHHHHHH id " + id);
                                Log.e("HHHHHHHHHHHHHHHHh", "HHHHHHHHHHHHHH name " + name);

                            }
                        } else {
                            Log.e("ServiceHandler", "Couldn't get any data from the url");
                        }
                    } catch (Exception e) {/*Toast.makeText(getApplicationContext(), Constants.SERVER_MESSAGE, 1000).show();*/}
                }
            });
            pDialog.dismiss();
            new AsyncVisit_Plan_Table().execute();

        }

    }


    //----------------------------------Visit_Plan-----------------------------------------------
    class AsyncVisit_Plan_Table extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();

            db.deleteAllRow("visit_plans");

            loadingName.setText("Visit Plan Loading.......");
        }

        @Override
        protected String doInBackground(String... args) {

            try {
                String url = URL.Visit_Plan_Table;

                String visit_plan_updated_at;
                visit_plan_updated_at = db.GetUpdatedDate("visit_plans", "updated_at");

                if (visit_plan_updated_at.equals("")) {
                    visit_plan_updated_at = "2016-11-01";
                    String MyJson = Json_Value.products_Json(visit_plan_updated_at, getPreference("SO"), "1", MAC_Number);
                    response_Visit_Plan = JsonParse.makeServiceCall(url, MyJson);
                    Log.e("response_Visit_request ", "..............." + MyJson);
                    Log.e("Visit_Plan_response: ", "" + response_Visit_Plan);

                } else {
                    String MyJson = Json_Value.products_Json(visit_plan_updated_at, getPreference("SO"), "0", MAC_Number);
                    response_Visit_Plan = JsonParse.makeServiceCall(url, MyJson);
                    Log.e("response_Visit_request ", "..............." + MyJson);
                    Log.e("Visit_Plan_response: ", "" + response_Visit_Plan);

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


                    try {

                        if (response_Visit_Plan != null) {

                            Log.e("response_Visit_Plan ", response_Visit_Plan);
                            JSONObject jsonObj = new JSONObject(response_Visit_Plan);

                            // Getting JSON Array node
                            Visit_Plan_List = jsonObj.getJSONArray("visit_list");

                            for (int i = 0; i < Visit_Plan_List.length(); i++) {
                                JSONObject c = Visit_Plan_List.getJSONObject(i);

                                JSONObject obj = c.getJSONObject("VisitPlanList");
                                String id = obj.getString("id");
                                String visit_plan_date = obj.getString("visit_plan_date");
                                String visit_status = obj.getString("visit_status");
                                String updated_at = obj.getString("updated_at");
                                String action = obj.getString("action");
                                String market_id = obj.getString("market_id");


                                Log.e("market_id", market_id);

                                HashMap<String, String> map = new HashMap<String, String>();
                                map.put("visit_plan_id", id);
                                map.put("visit_plan_date", visit_plan_date);
                                map.put("market_id", market_id);
                                map.put("so_id", getPreference("SO"));
                                map.put("description", "");
                                map.put("isPushed", "1");
                                map.put("updated_at", updated_at);


                                Log.e("VisitPlan", map.toString());

                                if (!db.checkDuplicate("visit_plans", "visit_plan_id", id))
                                    db.InsertTable(map, "visit_plans");
                                else
                                    db.UpdateTable(map, "visit_plans", "visit_plan_id", id);


                            }
                        } else {
                            Log.e("ServiceHandler", "Couldn't get any data from the url");
                        }
                    } catch (Exception e) {/*Toast.makeText(getApplicationContext(), Constants.SERVER_MESSAGE, 1000).show();*/}
                }
            });
            //pDialog.dismiss();

            new BonusTable().execute();

            //new AsyncCreditCollectionList_Table().execute();


        }

    }


    String Credit_date_update;

    class AsyncCreditCollectionList_Table extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();

			/*pDialog = new ProgressDialog(LoginActivity.this);
			pDialog.setMessage(" Please wait.....");
			pDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
			pDialog.setIndeterminate(false);
			pDialog.setCancelable(false);
			pDialog.show();*/

            loadingName.setText("Credit CollectionList Loading.......");

        }

        @Override
        protected String doInBackground(String... args) {

            try {
                String url = URL.CreditCollectionList;

                Credit_date_update = db.GetUpdatedDate("marquee_table", "marquee_id");
                if (Credit_date_update.equals(""))
                    Credit_date_update = "2016-11-01";
                String MyJson = Json_Value.CreditCollectionList_Json(getPreference("Territory_Id"), MAC_Number, getPreference("SO"));
                responseCreditCollectionList = JsonParse.makeServiceCall(url, MyJson).replaceAll("&", "and");

            } catch (Exception e) {
            }

            return null;
        }

        @Override
        protected void onPostExecute(String file_url) {

            ac.runOnUiThread(new Runnable() {
                @Override
                public void run() {


                    try {

                        if (responseCreditCollectionList != null) {

                            Log.e("CreditCollectionList: ", responseCreditCollectionList);
							/*JSONObject jsonObj = new JSONObject(responseCreditCollectionList);

							// Getting JSON Array node
							CreditCollectionList_List = jsonObj.getJSONArray("collection_list");

							for (int i = 0; i < CreditCollectionList_List.length(); i++)
							{
								JSONObject c = CreditCollectionList_List.getJSONObject(i);

								JSONObject obj = c.getJSONObject("MessageList");
								String id = obj.getString("id");
								String message = obj.getString("message").replaceAll("and", "&");
								String updated_at = obj.getString("created_at");

								ArrayList<String> marquee_table=new ArrayList<String>();
								marquee_table.add("marquee_table");
								marquee_table.add("marquee_id");
								marquee_table.add("marquee_name");
								marquee_table.add("updated_at");
								CreateTable(marquee_table);

								ArrayList<String> Marquee_Table=new ArrayList<String>();
								Marquee_Table.add("marquee_table");
								Marquee_Table.add(id);
								Marquee_Table.add(message);
								Marquee_Table.add(updated_at);
								InsertTable(Marquee_Table);



								Log.e("HHHHHHHHHHHHHHHHh", "$$$$$$$$$$$$$$$$$$ id "+id);
								Log.e("HHHHHHHHHHHHHHHHh", "$$$$$$$$$$$$$$$$$$  name "+message);

							}*/
                        } else {
                            Log.e("ServiceHandler", "Couldn't get any data from the url");
                        }
                    } catch (Exception e) {/*Toast.makeText(getApplicationContext(), Constants.SERVER_MESSAGE, 1000).show();*/}
                }
            });
            //			pDialog.dismiss();
            //new BonusTable().execute();
        }

    }

    //----------------------------------Bonus-----------------------------------------------
    class BonusTable extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();

            if (isInternetOn()) {
                db.deleteAllRow("bonuses");
            } else
                Toast.makeText(ac, "Your device have no internet connectivity!", Toast.LENGTH_LONG).show();

            loadingName.setText("Updating bonus table. Please wait.....");
        }

        @Override
        protected String doInBackground(String... args) {

            try {
                String url = URL.GetBounus;


                String visit_plan_updated_at;
                visit_plan_updated_at = db.GetUpdatedDate("bonuses", "updated_at");

                if (visit_plan_updated_at.equals("")) {
                    visit_plan_updated_at = "2016-11-01";
                    String MyJson = Json_Value.common_Json(visit_plan_updated_at, "1", MAC_Number, getPreference("SO"));
                    RESPONSE_BONUS = JsonParse.makeServiceCall(url, MyJson);
                } else {
                    String MyJson = Json_Value.common_Json(visit_plan_updated_at, "0", MAC_Number, getPreference("SO"));
                    RESPONSE_BONUS = JsonParse.makeServiceCall(url, MyJson);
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

                    Log.e("BONUS RESPONSE:", "" + RESPONSE_BONUS);

                    try {
                        JSONObject ob = new JSONObject(RESPONSE_BONUS);
                        JSONArray jsonArray = ob.getJSONArray("bonus_product");
                        for (int i = 0; i < jsonArray.length(); i++) {
                            JSONObject obData1 = jsonArray.getJSONObject(i);

                            JSONObject obData = obData1.getJSONObject("Bonus");
                            String updated_at = obData.getString("updated_at");
                            String action = obData.getString("action");


                            HashMap<String, String> map = new HashMap<String, String>();
                            map.put("mother_product_id", obData.getString("mother_product_id"));
                            map.put("mother_product_qty", obData.getString("mother_product_quantity"));
                            map.put("bonus_product_id", obData.getString("bonus_product_id"));
                            map.put("bonus_product_qty", obData.getString("bonus_product_quantity"));
                            //map.put("total_bonus_qty",obData.getString("total_bonus_qty"));
                            //map.put("total_bonus_used","0");
                            map.put("start_date", obData.getString("effective_date"));
                            map.put("end_date", obData.getString("end_date"));
                            map.put("updated_at", updated_at);

                            //if(action.equalsIgnoreCase("1")&&!db.checkDuplicate("bonuses", "mother_product_id", obData.getString("mother_product_id")))
                            if (action.equalsIgnoreCase("1"))
                                db.InsertTable(map, "bonuses");
                            else
                                db.UpdateTable(map, "bonuses", "mother_product_id", obData.getString("mother_product_id"));  /// This will not work. Need to check duplicate with mother product id and bonus product id

                        }

                    } catch (Exception e) {/*Toast.makeText(getApplicationContext(), Constants.SERVER_MESSAGE, 1000).show();*/}
                }
            });
            savePreference("PushUnPushed", "Pushed");
            //pDialog.dismiss();
            new NCP_Challan().execute();
            //new GetMaterialCondition().execute();

        }

    }


    //................................NCP Challan(Stock).........................................

    String NCPResponse = "";

    class NCP_Challan extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();

            loadingName.setText("NCP Challan Received Loading.......");
        }


        @Override
        protected String doInBackground(String... args) {

            try {
                String url = URL.Ncp_ChallanListRcv;
                String requestJson = "";
                Outlet_Categories_updated_at = db.GetUpdatedDate("ncp_challan", "updated_at");
                if (Outlet_Categories_updated_at.equals("")) {
                    Outlet_Categories_updated_at = "2016-11-01";
                    requestJson = Json_Value.received_products_Json(getPreference("Store_Id"), Outlet_Categories_updated_at, getPreference("SO"), "1", MAC_Number);
                    Log.e("NCPrequestJson", requestJson);

                    NCPResponse = JsonParse.makeServiceCall(url, requestJson);
                } else {
                    requestJson = Json_Value.received_products_Json(getPreference("Store_Id"), Outlet_Categories_updated_at, getPreference("SO"), "0", MAC_Number);
                    Log.e("NCPrequestJson", requestJson);

                    NCPResponse = JsonParse.makeServiceCall(url, requestJson);
                }

                Log.e("OC: requestJson", requestJson);
                Log.e("NCPResponse", NCPResponse);

            } catch (Exception e) {
            }

            return null;
        }

        @Override
        protected void onPostExecute(String file_url) {

            ac.runOnUiThread(new Runnable() {
                @Override
                public void run() {

                    char p = '"';
                    String measurementUnitName = "";
                    String ProductName = "";
                    String ChallanDetails = "";
                    String challan_no = "";
                    try {

                        if (NCPResponse != null) {

                            Log.e("responseReceiveProduct ", NCPResponse);
                            JSONObject jsonObj = new JSONObject(NCPResponse);

                            // Getting JSON Array node
                            ReceiveProductList = jsonObj.getJSONArray("ncp_challans");

                            ChallanSize = "" + ReceiveProductList.length();
                            Log.e("CHALAN SIZE:", "" + ReceiveProductList.length());

                            for (int i = 0; i < ReceiveProductList.length(); i++) {


                                JSONObject c = ReceiveProductList.getJSONObject(i);
                                String id = c.getString("id");
                                challan_no = c.getString("challan_no");
                                String challan_date = c.getString("challan_date");
                                String received_date = c.getString("received_date");
                                String updated_at = c.getString("updated_at");
                                String status = c.getString("status");



                                HashMap<String, String> map = new HashMap<String, String>();
                                map.put("so_id", getPreference("SO"));
                                map.put("chalan_id", id);
                                map.put("chalan_no", challan_no);
                                map.put("chalan_date", challan_date);
                                map.put("received_date", received_date);
                                map.put("updated_at", updated_at);
                                map.put("status", status);
                                if (status.equalsIgnoreCase("2")){
                                    map.put("isProccesed", "1");
                                    map.put("isAck", "1");
                                }else {
                                    map.put("isProccesed", "0");
                                    map.put("isAck", "0");
                                }


                                String UpdateFlag = "";
                                if (!db.checkDuplicate("ncp_challan", "chalan_id", id)) {
                                    db.InsertTable(map, "ncp_challan");
                                    Log.e("ncpin",map.toString());
                                } else {
                                    UpdateFlag = "YES";
                                  //  HashMap<String,String> ncpmap = db.getncpdata(id);
                                   // db.UpdateTable(map, "ncp_challan", "chalan_id", id);
                                    Log.e("ncpup",map.toString());
                                }


                                Log.e(challan_no, "INSERTED");

                                JSONArray obj2 = c.getJSONArray("ChallanDetail");
                                Log.e("LENGTH ChallanDetails", "" + obj2.length());
                                if (!UpdateFlag.equalsIgnoreCase("YES"))
                                for (int j = 0; j < obj2.length(); j++) {
                                    JSONObject s = obj2.getJSONObject(j);
                                    String challan_id = s.getString("challan_id");
                                    String product_id = s.getString("product_id");
                                    String measurement_unit_id = s.getString("measurement_unit_id");
                                    String challan_qty = s.getString("challan_qty");
                                    String batch_no = s.getString("batch_no");
                                    String expire_date = s.getString("expire_date");
                                    String inventory_status_id = s.getString("inventory_status_id");
                                    Cursor c2 = db.rawQuery("SELECT * FROM unit where unit_id=" + "'" + measurement_unit_id + "'");
                                    if (c2 != null) {
                                        if (c2.moveToFirst()) {
                                            do {
                                                measurementUnitName = c2.getString(c2.getColumnIndex("unit_name"));

                                            } while (c2.moveToNext());
                                        }
                                    }

                                    Cursor c3 = db.rawQuery("SELECT * FROM products where product_id=" + "'" + product_id + "'" + " LIMIT 1");

                                    Log.e("COUNT COUNT COUNT:", "" + c3.getCount());
                                    if (c3 != null) {
                                        if (c3.moveToFirst()) {
                                            do {
                                                ProductName = c3.getString(c3.getColumnIndex("product_name"));
                                            } while (c3.moveToNext());
                                        }
                                    }

                                   /* if (UpdateFlag.equalsIgnoreCase("YES"))
                                        db.delete_table_with_id("ncp_challan_details", "chalan_id", challan_id);*/


                                    if (expire_date.equals("") || expire_date.equals("null") || expire_date.equals(" "))
                                        NCP_ExpireDate = "null";
                                    else
                                        NCP_ExpireDate = expire_date;


                                    Log.e("NCP_ExpireDate: ", NCP_ExpireDate);


                                    HashMap<String, String> map1 = new HashMap<String, String>();
                                    map1.put("so_id", getPreference("SO"));
                                    map1.put("chalan_id", challan_id);
                                    map1.put("chalan_no", challan_no);
                                    map1.put("product_id", product_id);
                                    map1.put("quantity", challan_qty);
                                    map1.put("unit", measurementUnitName);
                                    map1.put("batch_no", batch_no);
                                    map1.put("expire_date", NCP_ExpireDate);
                                    map1.put("current_inventory_id", inventory_status_id);
                                    map1.put("updated_at", updated_at);

                                    db.InsertTable(map1, "ncp_challan_details");


                                }


                            }


                        } else {
                            Log.e("ServiceHandler", "Couldn't get any data from the url");
                        }
                    } catch (Exception e) {/*Toast.makeText(getApplicationContext(), Constants.SERVER_MESSAGE, 1000).show();*/}
                }
            });

            ReceiveProduct_update = db.GetUpdatedDate("ncp_challan", "updated_at");


            //new NCP_ChallanList().execute();
            //new NCP_ChallanList().execute();
            new GetMaterialCondition().execute();

        }

    }

    //.......................................................NCP PRODUCT RECEIVE.............................

    String NCPLIstResponse = "";

    class NCP_ChallanList extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            loadingName.setText("NCP Product List Received Loading.......");
        }


        @Override
        protected String doInBackground(String... args) {

            try {
                String url = URL.Ncp_ChallanList;
                String requestJson = "";
                Outlet_Categories_updated_at = db.GetUpdatedDate("ncp_returns", "updated_at");
                if (Outlet_Categories_updated_at.equals("")) {
                    Outlet_Categories_updated_at = "2016-11-01";
                    requestJson = Json_Value.received_products_Json(getPreference("Store_Id"), Outlet_Categories_updated_at, getPreference("SO"), "1", MAC_Number);
                    NCPLIstResponse = JsonParse.makeServiceCall(url, requestJson);
                } else {
                    requestJson = Json_Value.received_products_Json(getPreference("Store_Id"), Outlet_Categories_updated_at, getPreference("SO"), "0", MAC_Number);
                    NCPLIstResponse = JsonParse.makeServiceCall(url, requestJson);
                }

                Log.e("OC: requestJson", requestJson);
                Log.e("NCPLIstResponse", NCPLIstResponse);

            } catch (Exception e) {
            }

            return null;
        }

        @Override
        protected void onPostExecute(String file_url) {

            ac.runOnUiThread(new Runnable() {
                @Override
                public void run() {

                    char p = '"';
                    String measurementUnitName = "";
                    String ProductName = "";
                    String ChallanDetails = "";
                    String challan_no = "";
                    try {

                        if (NCPLIstResponse != null) {

                            Log.e("responseReceiveProduct ", NCPResponse);
                            JSONObject jsonObj = new JSONObject(NCPResponse);

                            // Getting JSON Array node
                            ReceiveProductList = jsonObj.getJSONArray("challans");

                            ChallanSize = "" + ReceiveProductList.length();
                            Log.e("CHALAN SIZE:", "" + ReceiveProductList.length());

                            for (int i = 0; i < ReceiveProductList.length(); i++) {


                                JSONObject c = ReceiveProductList.getJSONObject(i);
                                String id = c.getString("id");
                                challan_no = c.getString("challan_no");
                                String challan_date = c.getString("challan_date");
                                String received_date = c.getString("received_date");
                                String updated_at = c.getString("updated_at");
                                String action = c.getString("action");


                                HashMap<String, String> map = new HashMap<String, String>();
                                map.put("so_id", getPreference("SO"));
                                map.put("chalan_id", id);
                                map.put("chalan_no", challan_no);
                                map.put("chalan_date", challan_date);
                                map.put("received_date", received_date);
                                map.put("updated_at", updated_at);
                                map.put("status", "pending");
                                map.put("isProccesed", "0");
                                map.put("isAck", "0");


                                String UpdateFlag = "";
                                if (action.equalsIgnoreCase("1") && !db.checkDuplicate("ncp_challan", "chalan_id", id)) {
                                    db.InsertTable(map, "ncp_challan");
                                } else {
                                    UpdateFlag = "YES";
                                    db.UpdateTable(map, "ncp_challan", "chalan_id", id);
                                }


                                Log.e(challan_no, "INSERTED");

                                JSONArray obj2 = c.getJSONArray("ChallanDetail");
                                Log.e("LENGTH ChallanDetails", "" + obj2.length());
                                for (int j = 0; j < obj2.length(); j++) {
                                    JSONObject s = obj2.getJSONObject(j);
                                    String challan_id = s.getString("challan_id");
                                    String product_id = s.getString("product_id");
                                    String measurement_unit_id = s.getString("measurement_unit_id");
                                    String challan_qty = s.getString("challan_qty");
                                    String batch_no = s.getString("batch_no");
                                    String expire_date = s.getString("expire_date");
                                    String inventory_status_id = s.getString("inventory_status_id");
                                    Cursor c2 = db.rawQuery("SELECT * FROM unit where unit_id=" + "'" + measurement_unit_id + "'");
                                    if (c2 != null) {
                                        if (c2.moveToFirst()) {
                                            do {
                                                measurementUnitName = c2.getString(c2.getColumnIndex("unit_name"));

                                            } while (c2.moveToNext());
                                        }
                                    }

                                    Cursor c3 = db.rawQuery("SELECT * FROM products where product_id=" + "'" + product_id + "'" + " LIMIT 1");

                                    Log.e("COUNT COUNT COUNT:", "" + c3.getCount());
                                    if (c3 != null) {
                                        if (c3.moveToFirst()) {
                                            do {
                                                ProductName = c3.getString(c3.getColumnIndex("product_name"));
                                            } while (c3.moveToNext());
                                        }
                                    }

                                    if (UpdateFlag.equalsIgnoreCase("YES"))
                                        db.delete_table_with_id("ncp_challan_details", "chalan_id", challan_id);






									/*									String CREATE_PRODUCT_RETURNS_NCB = "CREATE TABLE IF NOT EXISTS " + TABLE_PRODUCT_RETURNS_NCB + "("
											+ "_id" + " INTEGER PRIMARY KEY," +
											"so_id" + " INTEGER,"	+
											"market_id" + " VARCHAR,"	+
											"outlet_id" + " INTEGER,"	+
											"challan_no" + " VARCHAR,"	+
											"challan_date" + " DATE,"	+
											"product_id" + " INTEGER,"	+
											"quantity" + " DOUBLE,"	+
											"provide_quantity" + " DOUBLE,"	+
											"unit" + " INTEGER,"	+
											"batch_no" + " VARCHAR,"	+
											"expire_date" + " DATE,"	+
											"product_category_id" + " INTEGER,"	+
											"remarks" + " VARCHAR,"	+
											"isPushed" + " INTEGER,"+
											"updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" +")";
									db.execSQL(CREATE_PRODUCT_RETURNS_NCB);

									 */


                                    HashMap<String, String> map1 = new HashMap<String, String>();
                                    map1.put("so_id", getPreference("SO"));
                                    map1.put("chalan_id", challan_id);
                                    map1.put("chalan_no", challan_no);
                                    map1.put("product_id", product_id);
                                    map1.put("quantity", challan_qty);
                                    map1.put("unit", measurementUnitName);
                                    map1.put("batch_no", batch_no);
                                    map1.put("expire_date", expire_date);
                                    map1.put("current_inventory_id", inventory_status_id);
                                    map1.put("updated_at", updated_at);

                                    db.InsertTable(map1, "ncp_challan_details");


                                }


                            }


                        } else {
                            Log.e("ServiceHandler", "Couldn't get any data from the url");
                        }
                    } catch (Exception e) {/*Toast.makeText(getApplicationContext(), Constants.SERVER_MESSAGE, 1000).show();*/}
                }
            });

            ReceiveProduct_update = db.GetUpdatedDate("ncp_challan", "updated_at");


            new GetMaterialCondition().execute();


        }

    }


    //................................PRODUCT METARIAL CONDITIONS.........................................

    class GetMaterialCondition extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            loadingName.setText(" Metarial Conditions Loading.......");
        }


        @Override
        protected String doInBackground(String... args) {

            try {
                String url = URL.GetMetarials;
                RESPONSE = JsonParse.makeServiceCall(url);
            } catch (Exception e) {
            }

            return null;
        }

        @Override
        protected void onPostExecute(String file_url) {

            ac.runOnUiThread(new Runnable() {
                @Override
                public void run() {

                    try {
                        //TempData.MatarialConditions.clear();
                        Log.e("Matarial Response: ", RESPONSE);

                        if (responseReceiveProduct != null) {

                            JSONObject jsonObj = new JSONObject(RESPONSE);
                            JSONArray jsonArray = jsonObj.getJSONArray("inventory_status");

                            db.deleteAllRow("matarials");


                            for (int i = 0; i < jsonArray.length(); i++) {
                                JSONObject c = jsonArray.getJSONObject(i);
                                JSONObject data = c.getJSONObject("InventoryStatus");
                                HashMap<String, String> map = new HashMap<String, String>();
                                map.put("id", data.getString("id"));
                                map.put("name", data.getString("name"));


                                //TempData.MatarialConditions.add(map); // temporary saved matarial condition  using preference

                                db.InsertTable(map, "matarials");


                            }

                            //Log.e("TempData.MatarialConditions After Login", TempData.MatarialConditions.toString());
                        } else {
                            Log.e("ServiceHandler", "Couldn't get any data from the url");
                        }
                    } catch (Exception e) {/*Toast.makeText(getApplicationContext(), Constants.SERVER_MESSAGE, 1000).show();*/}
                }
            });

            //Log.e("MatarialConditions:", TempData.MatarialConditions.toString());
            new GeReturnChallan().execute();

        }

    }

    //................................GET RETRUN CHALLAN........................................

    class GeReturnChallan extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            loadingName.setText("Get Return Challan  Loading.......");
        }


        @Override
        protected String doInBackground(String... args) {

            try {
                String url = URL.GetReturnChallan;

                String requestJson = "";
                Outlet_Categories_updated_at = db.GetUpdatedDate("product_returns", "updated_at");
                Log.e("", "Outlet_Categories_updated_at:  " + Outlet_Categories_updated_at);
                if (Outlet_Categories_updated_at.equals("")) {
                    Outlet_Categories_updated_at = "2016-11-01";
                    requestJson = Json_Value.received_products_Json(getPreference("Store_Id"), Outlet_Categories_updated_at, getPreference("SO"), "1", MAC_Number);
                    RESPONSE = JsonParse.makeServiceCall(url, requestJson);
                } else {
                    requestJson = Json_Value.received_products_Json(getPreference("Store_Id"), Outlet_Categories_updated_at, getPreference("SO"), "0", MAC_Number);
                    RESPONSE = JsonParse.makeServiceCall(url, requestJson);
                }

                Log.e("OC: requestJson", requestJson);
                Log.e("NCPResponse", NCPResponse);
            } catch (Exception e) {
            }

            return null;
        }

        @Override
        protected void onPostExecute(String file_url) {

            ac.runOnUiThread(new Runnable() {
                @Override
                public void run() {

                    try {
                        Log.e("Return challan: ", RESPONSE);

                        if (RESPONSE != null) {

                            JSONObject jsonObj = new JSONObject(RESPONSE);
                            JSONArray return_challanArray = jsonObj.getJSONArray("return_challans");

                            for (int j = 0; j < return_challanArray.length(); j++) {

                                JSONObject return_challan = return_challanArray.getJSONObject(j);
                                String _challan_id = return_challan.getString("id");
                                String challan_no = return_challan.getString("challan_no");
                                String challan_date = return_challan.getString("challan_date");
                                String remarks = return_challan.getString("remarks");
                                String sender_store_id = return_challan.getString("sender_store_id");
                                String inventory_status_id = return_challan.getString("inventory_status_id");

                                JSONArray challanDetails = return_challan.getJSONArray("ChallanDetail");

                                for (int i = 0; i < challanDetails.length(); i++) {
                                    JSONObject ob = challanDetails.getJSONObject(i);
                                    String id = ob.getString("id");
                                    String challan_id = ob.getString("challan_id");
                                    String product_id = ob.getString("product_id");
                                    String measurement_unit_id = ob.getString("measurement_unit_id");
                                    String challan_qty = ob.getString("challan_qty");
                                    String batch_no = ob.getString("batch_no");
                                    String expire_date = ob.getString("expire_date");
                                    String remarks1 = ob.getString("remarks");
                                    String action = ob.getString("action");
                                    String updated_at = ob.getString("updated_at");


                                    HashMap<String, String> map = new HashMap<String, String>();
                                    map.put("so_id", getPreference("SO"));
                                    map.put("challan_no", challan_no);
                                    map.put("challan_date", challan_date);
                                    map.put("product_id", product_id);
                                    map.put("quantity", challan_qty);
                                    map.put("unit", measurement_unit_id);
                                    map.put("batch_no", batch_no);
                                    map.put("expire_date", expire_date);
                                    map.put("product_category_id", "0");
                                    map.put("remarks", remarks1);
                                    map.put("inventory_status_id", inventory_status_id);
                                    map.put("isPushed", "1");
                                    map.put("updated_at", updated_at);

                                    if (action.equalsIgnoreCase("1") && !db.checkDuplicate("product_returns", "challan_no", challan_no))
                                        db.InsertTable(map, "product_returns");
                                    else
                                        db.UpdateTable(map, "product_returns", "challan_no", challan_no);

                                }


                            }
                        } else {
                            Log.e("ServiceHandler", "Couldn't get any data from the url");
                        }
                    } catch (Exception e) {/*Toast.makeText(getApplicationContext(), Constants.SERVER_MESSAGE, 1000).show();*/}
                }
            });


            new Get_NCP_Replacement_product().execute();

        }

    }

    class Get_NCP_Replacement_product extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            loadingName.setText("NCP Replacement Products.......");
        }


        @Override
        protected String doInBackground(String... args) {

            RESPONSE = "";
            try {
                String url = URL.GET_NCP_REPLACMENT_SETTING;

                RESPONSE = JsonParse.makeServiceCall(url);

            } catch (Exception e) {
            }

            return null;
        }

        @Override
        protected void onPostExecute(String file_url) {

            ac.runOnUiThread(new Runnable() {
                @Override
                public void run() {

                    try {


                        Log.e("Json", "GetDepositBalance: " + RESPONSE);


                        if (RESPONSE != null) {


                            JSONObject jsonObj = new JSONObject(RESPONSE);
                            JSONArray jsonArray = jsonObj.getJSONArray("res");
                                db.deleteAllRow(TABLE_NCP_PRODUCT_REPLACEMENT);
                            for (int i = 0; i < jsonArray.length(); i++) {
                                JSONObject data12 = jsonArray.getJSONObject(i).getJSONObject("NcpReturnProduct");

                                String from_product_id = data12.getString("from_product_id");
                                String replacement_product_id = data12.getString("replacement_product_id");
                                String is_active = data12.getString("is_active");

                                HashMap<String, String> map2 = new HashMap<String, String>();
                                map2.put("from_product_id", from_product_id);
                                map2.put("replacement_product_id", replacement_product_id);
                                map2.put("is_active", is_active);


                                if (!db.checkDuplicate(TABLE_NCP_PRODUCT_REPLACEMENT, "from_product_id", from_product_id))
                                    db.InsertTable(map2, TABLE_NCP_PRODUCT_REPLACEMENT);
                                else
                                    db.UpdateTable(map2, TABLE_NCP_PRODUCT_REPLACEMENT, "from_product_id", from_product_id);


                                //savePreference("Get_Instrument", "1");
                            }

                        } else {
                            Log.e("ServiceHandler", "Couldn't get any data from the url");
                        }
                    } catch (Exception e) {
                        Log.e("NCPReplacement", e.getLocalizedMessage());
                    }
                }
            });

            new GetIgnoreOutletForPolicy().execute();

        }

    }

    class GetIgnoreOutletForPolicy extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            loadingName.setText("Getting Bonus Target.......");
        }


        @Override
        protected String doInBackground(String... args) {

            RESPONSE = "";
            try {
                String url = URL.IGNORE_OUTLET_FOR_POLICY;

                JSONObject object = new JSONObject();
                object.put("territory_id",db.SingleTerritoryId("1"));
                RESPONSE = JsonParse.makeServiceCall(url,object.toString());

            } catch (Exception e) {
                Log.e("GET_BONUS_TARGET",e.getLocalizedMessage());
            }

            return null;
        }

        @Override
        protected void onPostExecute(String file_url) {

            ac.runOnUiThread(new Runnable() {
                @Override
                public void run() {

                    try {


                        Log.e("Json", "GetDepositBalance: " + RESPONSE);


                        if (RESPONSE != null) {


                            JSONObject jsonObj = new JSONObject(RESPONSE);
                            JSONArray jsonArray = jsonObj.getJSONArray("so_outlet");

                            SpecialPolicyHelper bonusTargetHelper = new SpecialPolicyHelper(context);
                            bonusTargetHelper.insert(jsonArray);


                        } else {
                            Log.e("ServiceHandler", "Couldn't get any data from the url");
                        }
                    } catch (Exception e) {
                        Log.e("JSON",e.getMessage());
                    }
                }
            });

            new Get_NCP_VAT_AND_Price().execute();

        }

    }
    class Get_NCP_VAT_AND_Price extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            loadingName.setText("NCP Price And Vat Loading.......");
        }


        @Override
        protected String doInBackground(String... args) {

            RESPONSE = "";
            try {
                String url = URL.GET_NCP_VAT_PRICE;

				/*if(getPreference("Get_Instrument").equalsIgnoreCase("NO PREFERENCE"))
				{
//					String  requestJson = Json_Value.NCP_Collection(getPreference("SO"));
//					Log.e("Json", "GetDepositBalance: "+requestJson);

				}*/

                RESPONSE = JsonParse.makeServiceCall(url);

            } catch (Exception e) {
            }

            return null;
        }

        @Override
        protected void onPostExecute(String file_url) {

            ac.runOnUiThread(new Runnable() {
                @Override
                public void run() {

                    try {


                        Log.e("Json", "GetDepositBalance: " + RESPONSE);


                        if (RESPONSE != null) {


//							JSONObject jsonObj = new JSONObject(RESPONSE);

							/*JSONArray	jsonArray = jsonObj.getJSONArray("instrument");
							JSONObject b = jsonObj.getJSONObject("instrument");*/


                            JSONObject jsonObj = new JSONObject(RESPONSE);
                            JSONArray jsonArray = jsonObj.getJSONArray("res");

                            for (int i = 0; i < jsonArray.length(); i++) {
                                JSONObject data12 = jsonArray.getJSONObject(i);

                                String product_id = data12.getString("product_id");
                                String price = data12.getString("price");
                                String vat = data12.getString("vat");

                                HashMap<String, String> map2 = new HashMap<String, String>();
                                map2.put("product_id", product_id);
                                map2.put("price", price);
                                map2.put("vat", vat);


                                if (!db.checkDuplicate(TABLE_NCP_PRICE_AND_VAT, "product_id", product_id))
                                    db.InsertTable(map2, TABLE_NCP_PRICE_AND_VAT);
                                else
                                    db.UpdateTable(map2, TABLE_NCP_PRICE_AND_VAT, "product_id", product_id);


                                //savePreference("Get_Instrument", "1");
                            }


							/*Cursor c1=db.rawQuery("SELECT *FROM instrument_type");
							if(c1.getCount()<=0)
							{
								HashMap<String,String> map2= new HashMap<String,String>();
								map2.put("instrument_type_id", "1");
								map2.put("instrument_type_name", "Cash");
								db.InsertTable(map2, "instrument_type");*/
//							JSONArray	jsonArray = jsonObj.getJSONArray("thana_list");
//							String balance = b.getString("amount");

							/*Log.e("------","----balance----"+balance);
							HashMap<String,String> map1= new HashMap<String,String>();
							map1.put("_id", "1");
							map1.put("deposit_balance_amount", balance);
							map1.put("instrument_type_id", "1");
							db.InsertTable(map1, "deposit_balance");
							savePreference("GetInstrument", "1");*/
                        } else {
                            Log.e("ServiceHandler", "Couldn't get any data from the url");
                        }
                    } catch (Exception e) {

                    }
                }
            });

            new DoctorType().execute();

        }

    }

    //----------------------------------Bonus-----------------------------------------------
    class GetCurrentStock extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();

            loadingName.setText(" Searching current  stock. Please wait.....");
        }

        @Override
        protected String doInBackground(String... args) {

            try {

                String url = URL.GetCurrentStock;
                String MyJson = Json_Value.storeJson("2016-11-01", getPreference("Store_Id"), MAC_Number, getPreference("SO"));
                StoreResponse = JsonParse.makeServiceCall(url, MyJson);
            } catch (Exception e) {
            }

            return null;
        }

        @Override
        protected void onPostExecute(String file_url) {

            ac.runOnUiThread(new Runnable() {
                @Override
                public void run() {

                    Log.e("StoreResponse:", StoreResponse);

                    Cursor c = db.rawQuery("SELECT * FROM so_stocks");
                    try {
                        JSONObject ob = new JSONObject(StoreResponse);
                        if (StoreResponse.contains("CurrentInventory")) {
                            Log.e("STOCK_STATUS", "STOCK AVAILABLE!!");
                            if (c.getCount() <= 0) {
                                Log.e("mini stock table", "insert data from service");
                                JSONObject ob1 = ob.getJSONObject("stock_info");
                                JSONArray arrJson = ob1.getJSONArray("CurrentInventory");

                                for (int i = 0; i < arrJson.length(); i++) {
                                    JSONObject data = arrJson.getJSONObject(i);
                                    ArrayList<String> miniData = new ArrayList<String>();


                                    HashMap<String, String> map = new HashMap<String, String>();
                                    map.put("so_id", getPreference("SO"));
                                    map.put("product_id", data.getString("product_id"));
                                    map.put("quantity", data.getString("qty"));


                                    map.put("unit", data.getString("m_unit"));

                                    String category_id = "";
                                    String query1 = "SELECT product_category_id from products WHERE product_id='" + data.getString("product_id") + "'";
                                    Cursor c1 = db.rawQuery(query1);
                                    if (c1 != null && c1.getCount() >= 1) {
                                        if (c1.moveToFirst()) {
                                            do {
                                                Log.e("BONUS_PRODUCT_NAME:", c1.getString(0));
                                                category_id = c1.getString(0);
                                            } while (c1.moveToNext());
                                        }
                                    }

                                    String expire_date = data.getString("expire_date");

                                    if (expire_date.trim().equals("") || expire_date.equalsIgnoreCase("null") || expire_date.equals(" "))
                                        ExpireDate = "null";
                                    else
                                        ExpireDate = expire_date;


                                    Log.e("ExpireDate: ", ExpireDate);


                                    map.put("product_category_id", category_id);
                                    map.put("batch_no", data.getString("batch_number"));
                                    map.put("expire_date", ExpireDate);
                                    map.put("current_inventory_id", "");
                                    map.put("product_type_id", data.getString("product_type_id"));

                                    Log.e("map: ", map.toString());

                                    //as product has multiple entry of multiple batch it will be inserted one times without duplicate checking
                                    db.InsertTable(map, "so_stocks");

                                }

                            }

                            new AsyncNGO_Institutes_Table().execute();

                        } else {
                            Log.e("STOCK_STATUS", "STOCK not AVAILABLE from service!!");
                            Log.e("ChallanSize", "" + ChallanSize);
                            Log.e("c.getCount()", c.getCount() + "");

                            Cursor challan = db.rawQuery("SELECT * FROM challan");

                            if (c.getCount() >= 1 || challan.getCount() >= 1) {
                                new AsyncNGO_Institutes_Table().execute();
                            }

                            if (c.getCount() <= 0 && challan.getCount() <= 0) {
                                loadingName.setText("You have no challan or current stock.");
                            }
                        }

                    } catch (Exception e) {/*Toast.makeText(getApplicationContext(), Constants.SERVER_MESSAGE, 1000).show();*/}
                }
            });
            //pDialog.dismiss();
        }

    }

    //................................DOCTOR TYPE.......................................................................

    class DoctorType extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            loadingName.setText("Doctor type Loading.......");
        }


        @Override
        protected String doInBackground(String... args) {

            try {
                String url = URL.get_doctor_type;

                RESPONSE = JsonParse.makeServiceCall(url);


            } catch (Exception e) {
            }

            return null;
        }

        @Override
        protected void onPostExecute(String file_url) {

            ac.runOnUiThread(new Runnable() {
                @Override
                public void run() {

                    try {

                        Log.e("doctor type Response: ", RESPONSE);


                        if (RESPONSE != null) {
                            db.deleteAllRow("doctor_type");
                            JSONObject jsonObj = new JSONObject(RESPONSE);
                            JSONArray jsonArray = jsonObj.getJSONArray("doctor_type");
                            for (int i = 0; i < jsonArray.length(); i++) {
                                JSONObject c = jsonArray.getJSONObject(i);
                                JSONObject data = c.getJSONObject("DoctorType");

                                HashMap<String, String> map = new HashMap<String, String>();
                                map.put("doctor_type_id", data.getString("id"));
                                map.put("type_name", data.getString("title"));
                                db.InsertTable(map, "doctor_type");


                            }
                        } else {
                            Log.e("ServiceHandler", "Couldn't get any data from the url");
                        }
                    } catch (Exception e) {/*Toast.makeText(getApplicationContext(), Constants.SERVER_MESSAGE, 1000).show();*/}
                }
            });

            //Log.e("MatarialConditions:", TempData.MatarialConditions.toString());
            new DoctorDesignation().execute();

        }

    }

    //................................DOCTOR DESIGNATION.........................................

    class DoctorDesignation extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            loadingName.setText("Doctor designation Loading.......");
        }


        @Override
        protected String doInBackground(String... args) {

            try {
                String url = URL.get_doctor_qualification;

                RESPONSE = JsonParse.makeServiceCall(url);
            } catch (Exception e) {
            }

            return null;
        }

        @Override
        protected void onPostExecute(String file_url) {

            ac.runOnUiThread(new Runnable() {
                @Override
                public void run() {

                    try {

                        Log.e("doctor designation: ", RESPONSE);

                        if (RESPONSE != null) {
                            db.deleteAllRow("doctor_qualification");
                            JSONObject jsonObj = new JSONObject(RESPONSE);
                            JSONArray jsonArray = jsonObj.getJSONArray("doctor_qualification");
                            for (int i = 0; i < jsonArray.length(); i++) {
                                JSONObject c = jsonArray.getJSONObject(i);
                                JSONObject data = c.getJSONObject("DoctorQualification");
                                HashMap<String, String> qualificationmap = new HashMap<String, String>();
                                qualificationmap.put("doctor_type_id", data.getString("doctor_type_id"));
                                qualificationmap.put("qualification_id", data.getString("id"));
                                qualificationmap.put("qualification_name", data.getString("title"));

                                Log.e("doctor_qualification:", "" + qualificationmap.toString());
                                db.InsertTable(qualificationmap, "doctor_qualification");


                            }
                        } else {
                            Log.e("ServiceHandler", "Couldn't get any data from the url");
                        }
                    } catch (Exception e) {/*Toast.makeText(getApplicationContext(), Constants.SERVER_MESSAGE, 1000).show();*/}
                }
            });

            new Get_Outlet_Permission().execute();
        }

    }

    //...............................Get outlet Permission........................................

    class Get_Outlet_Permission extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            loadingName.setText(" Get Outlet Permission.......");
        }


        @Override
        protected String doInBackground(String... args) {

            RESPONSE = "";
            try {
                String url = URL.OUTLET_PERMISSION;

				/*if(getPreference("Get_Instrument").equalsIgnoreCase("NO PREFERENCE"))
				{
//					String  requestJson = Json_Value.NCP_Collection(getPreference("SO"));
//					Log.e("Json", "GetDepositBalance: "+requestJson);

				}*/

                String json = Json_Value.ngo_institutes_Json(getPreference("Office_Id"), ngo_ins_update, "1", MAC_Number, getPreference("SO"));
                RESPONSE = JsonParse.makeServiceCall(url, json);

                Log.e("Outlet_JSON", "GetDepositBalance: "+json+"  "+url+" "+RESPONSE);

            } catch (Exception e) {
            }

            return null;
        }

        @Override
        protected void onPostExecute(String file_url) {



                    try {


                        Log.e("Json", "GetDepositBalance: " + RESPONSE);


                        if (RESPONSE != null) {


//							JSONObject jsonObj = new JSONObject(RESPONSE);

							/*JSONArray	jsonArray = jsonObj.getJSONArray("instrument");
							JSONObject b = jsonObj.getJSONObject("instrument");*/


                            JSONObject jsonObj = new JSONObject(RESPONSE);
                            JSONArray jsonArray = jsonObj.getJSONArray("res");

                            for (int i = 0; i < jsonArray.length(); i++) {
                                JSONObject data12 = jsonArray.getJSONObject(i);

                                String start_time = data12.getString("start_time");
                                String end_time = data12.getString("end_time");
                                String no_of_outlet = data12.getString("no_of_outlet");

                                HashMap<String, String> map2 = new HashMap<String, String>();
                                map2.put("start_time", start_time);
                                map2.put("end_time", end_time);
                                map2.put("no_of_outlet", no_of_outlet);

                                db.InsertTable(map2, "outlet_permission");


                                //savePreference("Get_Instrument", "1");
                            }

                        } else {
                            Log.e("ServiceHandler", "Couldn't get any data from the url");
                        }
                    } catch (Exception e) {

                    }


            new SessionPull().execute();

        }

    }
    //................................DOCTOR DESIGNATION.........................................

    class SessionPull extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            loadingName.setText("Session Loading.......");
        }


        @Override
        protected String doInBackground(String... args) {


            try {
                String url = URL.SessionPull;

                String all = "1";
                String date = "2016-11-01";
                if (!db.GetUpdatedDate("session", "updated_at").equalsIgnoreCase("")) {
                    all = "0";
                    date = db.GetUpdatedDate("session", "updated_at");
                }

                String requestJson = Json_Value.received_products_Json(getPreference("Store_Id"), date, getPreference("SO"), all, MAC_Number);
                Log.e("session requestJson", requestJson);
                RESPONSE = JsonParse.makeServiceCall(url, requestJson);

            } catch (Exception e) {
            }

            return null;
        }

        @Override
        protected void onPostExecute(String file_url) {

            ac.runOnUiThread(new Runnable() {
                @Override
                public void run() {

                    try {

                        Log.e("Session PUll Response: ", RESPONSE);


                        //db.deleteAllRow("doctor_qualification");
                        if (RESPONSE != null) {

                            JSONObject jsonObj = new JSONObject(RESPONSE);
                            JSONArray jsonArray = jsonObj.getJSONArray("sessions");

                            String total_male = "";
                            String total_female = "";

                            for (int i = 0; i < jsonArray.length(); i++) {
                                JSONObject c = jsonArray.getJSONObject(i);
                                JSONObject data = c.getJSONObject("ProgramSession");

                                total_male = data.getString("total_male");
                                total_female = data.getString("total_female");
                                if (total_male == "null") {
                                    total_male = "";
                                }
                                if (total_female == "null") {
                                    total_female = "";
                                }
                                HashMap<String, String> map1 = new HashMap<String, String>();
                                map1.put("session_name", data.getString("name"));
                                map1.put("session_id", data.getString("id"));
                                map1.put("is_held", "0");
                                map1.put("male", total_male);
                                map1.put("female", total_female);
                                map1.put("isPushed", "1");
                                map1.put("isgiftpushed", "0");
                                map1.put("updated_at", data.getString("updated_at"));

                                if (!db.checkDuplicate("session", "session_id", data.getString("id")))
                                    db.InsertTable(map1, "session");
                                else
                                    db.UpdateTable(map1, "session", "session_id", data.getString("id"));

                            }
                        } else {
                            Log.e("ServiceHandler", "Couldn't get any data from the url");
                        }
                    } catch (Exception e) {/*Toast.makeText(getApplicationContext(), Constants.SERVER_MESSAGE, 1000).show();*/}
                }
            });

            new SalesTargetPull().execute();


        }

    }


    //................................Sales Target Pull.........................................

    class SalesTargetPull extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            loadingName.setText("Sales Target Loading.......");
        }


        @Override
        protected String doInBackground(String... args) {


            try {
                String url = URL.TargetPull;

                String all = "1";
                String date = "2016-11-01";
                if (!db.GetUpdatedDate("sales_targets", "updated_at").equalsIgnoreCase("")) {
                    all = "0";
                    date = db.GetUpdatedDate("sales_targets", "updated_at");
                }

                String requestJson = Json_Value.Target_Json(db.SingleTerritoryId("1"), date, "1", all, MAC_Number, getPreference("SO"));
                Log.e("SalesTargetRequestJson", requestJson);
                String RESPONSE2 = JsonParse.makeServiceCall(url, requestJson);
                RESPONSE = RESPONSE2.replaceAll("null", "0.0");

            } catch (Exception e) {
            }

            return null;
        }

        @Override
        protected void onPostExecute(String file_url) {

            ac.runOnUiThread(new Runnable() {
                @Override
                public void run() {

                    try {

                        Log.e("SalesTargetPUll: ", "SalesTargetPUll: " + RESPONSE);


                        //db.deleteAllRow("doctor_qualification");
                        if (RESPONSE != null) {

                            JSONObject jsonObj = new JSONObject(RESPONSE);
                            JSONArray jsonArray = jsonObj.getJSONArray("target_list");


                            for (int i = 0; i < jsonArray.length(); i++) {
                                JSONObject c = jsonArray.getJSONObject(i);
                                JSONObject data = c.getJSONObject("sales_target");

                                Log.e("--data---", data.toString());

                                String id = data.getString("id");
                                String sale_target_id = data.getString("sale_target_id");
                                String aso_id = data.getString("aso_id");
                                String product_id = data.getString("product_id");
                                String fiscal_year_id = data.getString("fiscal_year_id");
                                String month_id = data.getString("month_id");
                                String updated_at = data.getString("updated_at");
                                String target_quantity = data.getString("target_quantity");
                                String target_amount = data.getString("target_amount");
                                String target_quantity_achievement = data.getString("target_quantity_achievement");
                                String target_amount_achievement = data.getString("target_amount_achievement");

                                Log.e("--id---", id);
                                Log.e("---sale_target_id--", sale_target_id);
                                Log.e("--aso_id---", aso_id);
                                Log.e("--product_id---", product_id);
                                Log.e("--fiscal_year_id---", fiscal_year_id);
                                Log.e("--month_id---", month_id);
                                Log.e("--updated_at---", updated_at);
                                Log.e("---target_quantity--", target_quantity);
                                Log.e("--target_amount---", target_amount);
                                Log.e("target_quantity_achiev:", target_quantity_achievement);
                                Log.e("target_amount_achiev:", target_amount_achievement);

                                HashMap<String, String> map1 = new HashMap<String, String>();
                                map1.put("sale_target_id", sale_target_id);
                                map1.put("so_id", getPreference("SO"));
                                map1.put("territory_id", getPreference("Territory_Id"));
                                map1.put("fiscal_year_id", fiscal_year_id);
                                map1.put("month_id", month_id);
                                map1.put("product_id", product_id);
                                map1.put("target_quantity", target_quantity);
                                map1.put("achieve_quantity", target_quantity_achievement);
                                map1.put("target_amount", target_amount);
                                map1.put("achieve_amount", target_amount_achievement);
                                map1.put("isPushed", "1");
                                map1.put("updated_at", data.getString("updated_at"));

                                if (!db.checkDuplicate("sales_targets", "_id", id)) {
                                    map1.put("_id", id);

                                    db.InsertTable(map1, "sales_targets");
                                } else
                                    db.UpdateTable(map1, "sales_targets", "_id", id);
                            }
                        } else {
                            Log.e("ServiceHandler", "Couldn't get any data from the url");
                        }
                    } catch (Exception e) {/*Toast.makeText(getApplicationContext(), Constants.SERVER_MESSAGE, 1000).show();*/}
                }
            });

			/*Intent idn = new Intent(LoginActivity.this, MainActivity.class);
				startActivity(idn);
				finish();*/
            new SOTargetPull().execute();
        }

    }

    //................................SO Target Pull.........................................

    class SOTargetPull extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            loadingName.setText("SO Target Loading.......");
        }


        @Override
        protected String doInBackground(String... args) {


            try {
                String url = URL.TargetPull;

                String all = "1";
                String date = "2016-11-01";
                if (!db.GetUpdatedDate("so_targets", "updated_at").equalsIgnoreCase("")) {
                    all = "0";
                    date = db.GetUpdatedDate("so_targets", "updated_at");
                }

//				String  requestJson = Json_Value.Target_Json(getPreference("Territory_Id"), date, "2",all);
                String requestJson = Json_Value.Target_Json(db.SingleTerritoryId("1"), date, "2", all, MAC_Number, getPreference("SO"));
                Log.e("So Target requestJson", requestJson);
                String RESPONSE2 = JsonParse.makeServiceCall(url, requestJson);
                RESPONSE = RESPONSE2.replaceAll("null", "0.0");

            } catch (Exception e) {
            }

            return null;
        }

        @Override
        protected void onPostExecute(String file_url) {

            ac.runOnUiThread(new Runnable() {
                @Override
                public void run() {

                    try {

                        Log.e("SO Target PUll: ", RESPONSE);


                        //db.deleteAllRow("doctor_qualification");
                        if (RESPONSE != null) {

                            JSONObject jsonObj = new JSONObject(RESPONSE);
                            JSONArray jsonArray = jsonObj.getJSONArray("target_list");


                            for (int i = 0; i < jsonArray.length(); i++) {
                                JSONObject c = jsonArray.getJSONObject(i);
                                JSONObject data = c.getJSONObject("so_target");

                                Log.e("--data---", data.toString());

                                String id = data.getString("id");
                                String so_target_id = data.getString("sale_target_id");
                                String aso_id = data.getString("aso_id");
                                String fiscal_year_id = data.getString("fiscal_year_id");
                                String month_id = data.getString("month_id");
                                String updated_at = data.getString("updated_at");
                                String outlet_coverage_pharma = data.getString("outlet_coverage_pharma");
                                String outlet_coverage_non_pharma = data.getString("outlet_coverage_non_pharma");
                                String outlet_coverage_pharma_achievement = data.getString("outlet_coverage_pharma_achievement");
                                String outlet_coverage_non_pharma_achievement = data.getString("outlet_coverage_non_pharma_achievement");
                                String effective_call_pharma = data.getString("effective_call_pharma");
                                String effective_call_non_pharma = data.getString("effective_call_non_pharma");
                                String effective_call_pharma_achievement = data.getString("effective_call_pharma_achievement");
                                String effective_call_non_pharma_achievement = data.getString("effective_call_non_pharma_achievement");
                                String session = data.getString("session");
                                String session_achievement = data.getString("session_achievement");
                                String session_participent = data.getString("session_participent");
                                String session_participent_achievement = data.getString("session_participent_achievement");


                                Log.e("--id---", id);
                                Log.e("---so_target_id--", so_target_id);
                                Log.e("--aso_id---", aso_id);
                                Log.e("--fiscal_year_id---", fiscal_year_id);
                                Log.e("--month_id---", month_id);
                                Log.e("--updated_at---", updated_at);
                                Log.e("outlet_coverage_pharma:", outlet_coverage_pharma);
                                Log.e("coverage_non_phar: ", outlet_coverage_non_pharma);
                                Log.e("coverage_pharma: ", outlet_coverage_pharma_achievement);
                                Log.e("coverage_non_pharma:", outlet_coverage_non_pharma_achievement);
                                Log.e("call_pharma:", effective_call_pharma);
                                Log.e("call_non_pharma:", effective_call_non_pharma);
                                Log.e("Call_pharma_achiev:", effective_call_pharma_achievement);
                                Log.e("Call_non_pharma_achiev:", effective_call_non_pharma_achievement);
                                Log.e("session:", session);
                                Log.e("session_achievement:", session_achievement);
                                Log.e("session_participent: ", session_participent);
                                Log.e("session_partici_achiev:", session_participent_achievement);


                                HashMap<String, String> map = new HashMap<String, String>();
                                map.put("so_target_id", so_target_id);
                                map.put("so_id", getPreference("SO"));
                                map.put("territory_id", getPreference("Territory_Id"));
                                map.put("type_id", "");
                                map.put("fiscal_year_id", fiscal_year_id);
                                map.put("month_id", month_id);
                                map.put("target_pharma_oc", outlet_coverage_pharma);
                                map.put("achieve_pharma_oc", outlet_coverage_pharma_achievement);
                                map.put("target_non_pharma_oc", outlet_coverage_non_pharma);
                                map.put("achieve_non_pharma_oc", outlet_coverage_non_pharma_achievement);
                                map.put("target_pharma_ec", effective_call_pharma);
                                map.put("achieve_pharma_ec", effective_call_pharma_achievement);
                                map.put("target_non_pharma_ec", effective_call_non_pharma);
                                map.put("achieve_non_pharma_ec", effective_call_non_pharma_achievement);
                                map.put("target_session", session);
                                map.put("achieve_session", session_achievement);
                                map.put("target_participient", session_participent);
                                map.put("achieve_participient", session_participent_achievement);
                                map.put("isPushed", "1");
                                map.put("updated_at", data.getString("updated_at"));

                                if (!db.checkDuplicate("so_targets", "_id", id)) {
                                    map.put("_id", id);

                                    db.InsertTable(map, "so_targets");
                                } else
                                    db.UpdateTable(map, "so_targets", "_id", id);

                            }
                        } else {
                            Log.e("ServiceHandler", "Couldn't get any data from the url");
                        }
                    } catch (Exception e) {/*Toast.makeText(getApplicationContext(), Constants.SERVER_MESSAGE, 1000).show();*/}
                }
            });


            new MemoPull().execute();
        }

    }


    //................................Memo Pull.........................................

    class MemoPull extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            loadingName.setText("Memo Loading.......");
        }


        @Override
        protected String doInBackground(String... args) {

            char Q = '"';


            try {
                String url = URL.Get_Memo_List;


                String Memo_updated_at = "2016-11-01";

                String memo_type = "from_web";

                String requestJson = Json_Value.memo_list_Json(getPreference("SO"), Memo_updated_at, "0", memo_type, MAC_Number);
                Log.e("Memo requestJson", requestJson);
                RESPONSE = JsonParse.makeServiceCall(url, requestJson);


            } catch (Exception e) {
            }

            return null;
        }

        @Override
        protected void onPostExecute(String file_url) {

            ac.runOnUiThread(new Runnable() {
                @Override
                public void run() {

                    try {

                        Log.e("Memo PUll Response: ", RESPONSE);


                        //db.deleteAllRow("doctor_qualification");
                        if (RESPONSE != null) {

                            JSONObject jsonObj = new JSONObject(RESPONSE);
                            JSONArray jsonArray = jsonObj.getJSONArray("memo_list");


                            for (int i = 0; i < jsonArray.length(); i++) {
                                JSONObject c = jsonArray.getJSONObject(i);
                                JSONObject data = c.getJSONObject("Memo");

                                String id = data.getString("id");
                                String memo_no = data.getString("memo_no");
                                String memo_date = data.getString("memo_date");
                                String sales_person_id = data.getString("sales_person_id");
                                String outlet_id = data.getString("outlet_id");
                                String market_id = data.getString("market_id");
                                String territory_id = data.getString("territory_id");
                                String gross_value = data.getString("gross_value");
                                String adjustment_amount = data.getString("adjustment_amount");
                                String adjustment_note = data.getString("adjustment_note");
                                String cash_recieved = data.getString("cash_recieved");
                                String credit_amount = data.getString("credit_amount");
                                String latitude = data.getString("latitude");
                                String longitude = data.getString("longitude");
                                String action = data.getString("action");
                                String isDist = data.getString("is_distributor");

                                String updated_at = data.getString("updated_at");
                                String from_app = data.getString("from_app");

                                String total_discount="";
                                if (data.has("total_discount"));
                                total_discount  = data.getString("total_discount");

                                Log.e("--id+++", id);
                                Log.e("--memo_no+++", memo_no);
                                Log.e("--memo_date+++", memo_date);
                                Log.e("--sales_person_id+++", sales_person_id);
                                Log.e("--outlet_id+++", outlet_id);
                                Log.e("--market_id+++", market_id);
                                Log.e("--territory_id+++", territory_id);
                                Log.e("--gross_value+++", gross_value);
                                Log.e("--adjustment_amount+++", adjustment_amount);
                                Log.e("--adjustment_note+++", adjustment_note);
                                Log.e("--cash_recieved+++", cash_recieved);
                                Log.e("--credit_amount+++", credit_amount);
                                Log.e("--latitude+++", latitude);
                                Log.e("--longitude+++", longitude);
                                Log.e("--action+++", action);
                                Log.e("--updated_at+++", updated_at);
                                Log.e("--from_app+++", from_app);


                                String memoDetails2 = data.getString("memo_details");
                                String memoDetails = memoDetails2.substring(1, memoDetails2.length() - 1);
                                String memo_details = "{" + Q + "memo_list2" + Q + ":[" + memoDetails + "]}";

                                Log.e("memo_details : ", memo_details);

                                JSONObject jsonObj_deatails = new JSONObject(memo_details);
                                JSONArray jsonArray_deatails = jsonObj_deatails.getJSONArray("memo_list2");

                                if (!db.GetMemoNO(memo_no).equalsIgnoreCase(memo_no)) {
                                    HashMap<String, String> map = new HashMap<String, String>();
                                    map.put("_id", id);
                                    map.put("memo_no", memo_no);
                                    map.put("memo_date", memo_date);
                                    map.put("memo_date_time", updated_at);
                                    map.put("sales_person_id", sales_person_id);
                                    map.put("sales_to", "");
                                    map.put("outlet_id", outlet_id);
                                    map.put("market_id", market_id);
                                    map.put("teritory_id", territory_id);
                                    map.put("gross_value", gross_value);
                                    map.put("cash_received", cash_recieved);
                                    map.put("credit_amount", credit_amount);
                                    map.put("is_active", "1");
                                    map.put("Latitude", latitude);
                                    map.put("Longitude", longitude);
                                    map.put("from_app", from_app);
                                    map.put("editable", "0");
                                    map.put("isPushed", "1");
                                    map.put("isDistibutor", isDist);
                                    map.put("total_discount",total_discount);
                                    map.put("updated_at", updated_at);
                                    db.InsertTable(map, "memos_temp");


                                    for (int j = 0; j < jsonArray_deatails.length(); j++) {
                                        JSONObject D = jsonArray_deatails.getJSONObject(j);

                                        String iD = D.getString("id");
                                        String memo_id = D.getString("memo_id");
                                        String product_id = D.getString("product_id");
                                        String measurement_unit_id = D.getString("measurement_unit_id");
                                        String sales_qty = D.getString("sales_qty");
                                        String price = D.getString("price");
                                        String product_price_id = D.getString("product_price_id");
                                        String bonus_qty = D.getString("bonus_qty");
                                        String offer_id = D.getString("offer_id");
                                        String bonus_product_id = D.getString("bonus_product_id");
                                        String current_inventory_id = D.getString("current_inventory_id");
                                        String bonus_inventory_id = D.getString("bonus_inventory_id");
                                        String product_type_id = D.getString("product_type_id");
                                        String bonus_id = D.getString("bonus_id");
                                        String isBonus = D.getString("is_bonus");
                                        String target_policy ="0";
                                        if (data.has("target_policy"))
                                            target_policy = data.getString("target_policy");
                                        String vat = D.getString("vat");
                                        String selected_set="";
                                        String virtual_product_id = D.getString("virtual_product_id");
                                        String provided_qty="";

                                       // Log.e("vatvalue", vat + "isbonus" + isBonus);
                                        String is_bonus = "";
                                        if (price.equalsIgnoreCase(".00") && isBonus.equalsIgnoreCase("0"))
                                            is_bonus = "1";
                                        else
                                            is_bonus = "0";

                                        if(!isBonus.equalsIgnoreCase("3")){
                                            isBonus = is_bonus;
                                        }

                                        String discount_type="",policy_type="",discount_amount = "",Unit_id="",policy_id="";

                                        if (D.has("discount_type") && !D.getString("discount_type").equalsIgnoreCase("null"))
                                            discount_type = D.getString("discount_type");

                                        if (D.has("measurement_unit_id") && !D.getString("measurement_unit_id").equalsIgnoreCase("null"))
                                            Unit_id = D.getString("measurement_unit_id");

                                        if (D.has("policy_type") && !D.getString("policy_type").equalsIgnoreCase("null"))
                                            policy_type = D.getString("policy_type");

                                        if (D.has("discount_amount") && !D.getString("discount_amount").equalsIgnoreCase("null"))
                                            discount_amount = D.getString("discount_amount");

                                        if (D.has("policy_id") && !D.getString("policy_id").equalsIgnoreCase("null"))
                                            policy_id = D.getString("policy_id");

                                        if (D.has("selected_set"))
                                            selected_set = D.getString("selected_set");
                                        if (D.has("provided_qty"))
                                            provided_qty = D.getString("provided_qty");

                                        Log.e("----iD---", iD);
                                        Log.e("----memo_id---", memo_id);
                                        Log.e("----product_id---", product_id);
                                        Log.e("measurement_unit_id:", measurement_unit_id);
                                        Log.e("----sales_qty---", sales_qty);
                                        Log.e("----price---", price);
                                        Log.e("----product_price_id---", product_price_id);
                                        Log.e("----bonus_qty---", bonus_qty);
                                        Log.e("----offer_id---", offer_id);
                                        Log.e("----bonus_product_id---", bonus_product_id);
                                        Log.e("current_inventory_id:", current_inventory_id);
                                        Log.e("bonus_inventory_id:", bonus_inventory_id);
                                        Log.e(":product_type_id:", product_type_id);
                                        Log.e(":is_bonus:", is_bonus);


                                        HashMap<String, String> map1 = new HashMap<String, String>();
                                        map1.put("_id", iD);
                                        map1.put("memo_no", memo_no);
                                        map1.put("current_inventory_id", current_inventory_id);
                                        map1.put("product_id", product_id);
                                        map1.put("product_type", product_type_id);
                                        map1.put("quantity", sales_qty);
                                        map1.put("price", price);
                                        map1.put("vat", vat);
                                        map1.put("bonus_id", bonus_id);
                                        map1.put("memo_date", memo_date);
                                        map1.put("is_bonus", isBonus);
                                        map1.put("discount_type", discount_type);
                                        map1.put("policy_type", policy_type);
                                        map1.put("discount_amount", discount_amount);
                                        map1.put("Unit_id", Unit_id);
                                        map1.put("updated_at", updated_at);
                                        map1.put("selected_set", selected_set);
                                        map1.put("target_policy", target_policy);
                                        map1.put("provided_qty", provided_qty);
                                        map1.put("virtual_product_id", virtual_product_id);
                                        map1.put("policy_id", policy_id);
                                        db.InsertTable(map1, "memo_details_temp");
                                        Log.d("Unit_id", Unit_id);

                                    }

//											UpdateSoStock(memo_no);
                                }

										/*if(from_app.equals("0"))
										{

										    if(!db.GetMemoNO(memo_no).equalsIgnoreCase(memo_no))
										    {
										    	HashMap<String,String> map= new HashMap<String,String>();
												map.put("_id", id);
												map.put("memo_no", memo_no);
												map.put("memo_date", memo_date);
												map.put("memo_date_time", updated_at);
												map.put("sales_person_id", sales_person_id);
												map.put("sales_to", "");
												map.put("outlet_id", outlet_id);
												map.put("market_id", market_id);
												map.put("teritory_id", territory_id);
												map.put("gross_value", gross_value);
												map.put("cash_received", cash_recieved);
												map.put("credit_amount", credit_amount);
												map.put("is_active", "1");
												map.put("Latitude", latitude);
												map.put("Longitude", longitude);
												map.put("isweb", from_app);
												map.put("isPushed", "1");
												map.put("updated_at", updated_at);
												db.InsertTable(map, "memos_temp");



												for (int j = 0; j < jsonArray_deatails.length(); j++)
												{
													JSONObject D = jsonArray_deatails.getJSONObject(j);

													String iD = D.getString("id");
													String memo_id = D.getString("memo_id");
													String product_id = D.getString("product_id");
													String measurement_unit_id = D.getString("measurement_unit_id");
													String sales_qty = D.getString("sales_qty");
													String price = D.getString("price");
													String product_price_id = D.getString("product_price_id");
													String bonus_qty = D.getString("bonus_qty");
													String offer_id = D.getString("offer_id");
													String bonus_product_id = D.getString("bonus_product_id");
													String current_inventory_id = D.getString("current_inventory_id");
													String bonus_inventory_id = D.getString("bonus_inventory_id");
													String product_type_id = D.getString("product_type_id");

													Log.e("----iD---", iD);
													Log.e("----memo_id---", memo_id);
													Log.e("----product_id---", product_id);
													Log.e("----measurement_unit_id---", measurement_unit_id);
													Log.e("----sales_qty---", sales_qty);
													Log.e("----price---", price);
													Log.e("----product_price_id---", product_price_id);
													Log.e("----bonus_qty---", bonus_qty);
													Log.e("----offer_id---", offer_id);
													Log.e("----bonus_product_id---", bonus_product_id);
													Log.e("----current_inventory_id---", current_inventory_id);
													Log.e("----bonus_inventory_id---", bonus_inventory_id);
													Log.e("----product_type_id---", product_type_id);



													HashMap<String,String> map1= new HashMap<String,String>();
													map1.put("_id", iD);
													map1.put("memo_no", memo_no);
													map1.put("current_inventory_id", current_inventory_id);
													map1.put("product_id", product_id);
													map1.put("product_type", product_type_id);
													map1.put("quantity", sales_qty);
													map1.put("price", price);
													map1.put("bonus_id", "");
													map1.put("memo_date",  memo_date);
													map1.put("updated_at",  updated_at);
													db.InsertTable(map1, "memo_details_temp");

												}

												UpdateSoStock(memo_no);
										      }
										    }
										    else
											{
												HashMap<String,String> map= new HashMap<String,String>();
												map.put("_id", id);
												map.put("memo_no", memo_no);
												map.put("memo_date", memo_date);
												map.put("memo_date_time", updated_at);
												map.put("sales_person_id", sales_person_id);
												map.put("sales_to", "");
												map.put("outlet_id", outlet_id);
												map.put("market_id", market_id);
												map.put("teritory_id", territory_id);
												map.put("gross_value", gross_value);
												map.put("cash_received", cash_recieved);
												map.put("credit_amount", credit_amount);
												map.put("is_active", "1");
												map.put("Latitude", latitude);
												map.put("Longitude", longitude);
												map.put("isweb", from_app);
												map.put("isPushed", "1");
												map.put("updated_at", updated_at);
												db.InsertTable(map, "memos_temp");


												for (int j = 0; j < jsonArray_deatails.length(); j++)
												{
													JSONObject D = jsonArray_deatails.getJSONObject(j);

													String iD = D.getString("id");
													String memo_id = D.getString("memo_id");
													String product_id = D.getString("product_id");
													String measurement_unit_id = D.getString("measurement_unit_id");
													String sales_qty = D.getString("sales_qty");
													String price = D.getString("price");
													String product_price_id = D.getString("product_price_id");
													String bonus_qty = D.getString("bonus_qty");
													String offer_id = D.getString("offer_id");
													String bonus_product_id = D.getString("bonus_product_id");
													String current_inventory_id = D.getString("current_inventory_id");
													String bonus_inventory_id = D.getString("bonus_inventory_id");
													String product_type_id = D.getString("product_type_id");

													Log.e("----iD---", iD);
													Log.e("----memo_id---", memo_id);
													Log.e("----product_id---", product_id);
													Log.e("----measurement_unit_id---", measurement_unit_id);
													Log.e("----sales_qty---", sales_qty);
													Log.e("----price---", price);
													Log.e("----product_price_id---", product_price_id);
													Log.e("----bonus_qty---", bonus_qty);
													Log.e("----offer_id---", offer_id);
													Log.e("----bonus_product_id---", bonus_product_id);
													Log.e("----current_inventory_id---", current_inventory_id);
													Log.e("----bonus_inventory_id---", bonus_inventory_id);
													Log.e("----product_type_id---", product_type_id);



													HashMap<String,String> map1= new HashMap<String,String>();
													map1.put("_id", iD);
													map1.put("memo_no", memo_no);
													map1.put("current_inventory_id", current_inventory_id);
													map1.put("product_id", product_id);
													map1.put("product_type", product_type_id);
													map1.put("quantity", sales_qty);
													map1.put("price", price);
													map1.put("bonus_id", "");
													map1.put("memo_date",  memo_date);
													map1.put("updated_at",  updated_at);
													db.InsertTable(map1, "memo_details_temp");

												}
											}*/
                            }
                        } else {
                            Log.e("ServiceHandler", "Couldn't get any data from the url");
                        }
                    } catch (Exception e) { Log.e("ServiceHandler", e.getMessage());}
                }
            });

					/*Intent idn = new Intent(LoginActivity.this, MainActivity.class);
					startActivity(idn);
					finish();*/

            new MemoACK().execute();


        }

    }


//----------------------------------------------MemoACK-------------------------------------

    class MemoACK extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            loadingName.setText("Memo ACK Loading.......");
        }


        @Override
        protected String doInBackground(String... args) {

            char Q = '"';


            try {
                String url = URL.CallBack_Memo_List;


                String memo_no1 = "";

                JSONObject ob = new JSONObject();
                JSONArray arrJson = new JSONArray();

                String query = "SELECT memo_no FROM memos_temp WHERE from_app='0'";
                Cursor c2 = db.rawQuery(query);
                int count2 = c2.getCount();

                if (c2 != null) {
                    if (c2.moveToFirst()) {
                        do {

                            JSONObject ob1 = new JSONObject();
                            String memo_no2 = c2.getString(0);

                            try {
                                ob1.put("memo_no", memo_no2);

                            } catch (Exception e) {
                            }

                            arrJson.put(ob1);

                        } while (c2.moveToNext());
                    }

                    try {
                        ob.put("memo", arrJson);
                        ob.put("mac", MAC_Number);
                        ob.put("so_id", getPreference("SO"));
                    } catch (JSONException e) {
                        // TODO Auto-generated catch block
                        e.printStackTrace();
                    }
                }

//					String memo_no = "{"+memo_no1.substring(0, memo_no1.length()-2)+"}";

                Log.e("", "memo_no: " + ob.toString());


//					String  requestJson = Json_Value.memo_list_Json(getPreference("SO"),Memo_updated_at,"0");
//					Log.e("Memo requestJson", requestJson);
                RESPONSE = JsonParse.makeServiceCall(url, ob.toString());


            } catch (Exception e) {
            }

            return null;
        }

        @Override
        protected void onPostExecute(String file_url) {

            ac.runOnUiThread(new Runnable() {
                @Override
                public void run() {

                    try {

                        Log.e("MemoACKPUll Response: ", RESPONSE);


                        //db.deleteAllRow("doctor_qualification");
								/*if (RESPONSE!= null)
								{

									JSONObject jsonObj = new JSONObject(RESPONSE);
									JSONArray	jsonArray = jsonObj.getJSONArray("memo_list");


								}
								else
								{
									Log.e("ServiceHandler", "Couldn't get any data from the url");
								}*/
                    } catch (Exception e) {/*Toast.makeText(getApplicationContext(), Constants.SERVER_MESSAGE, 1000).show();*/}
                }
            });

					/*Intent idn = new Intent(LoginActivity.this, MainActivity.class);
					startActivity(idn);
					finish();*/

            new BonusPartyPull().execute();


        }

    }


    //................................Bonus Pary Pull.........................................

    class BonusPartyPull extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            loadingName.setText("Bonus Party Loading.......");
        }


        @Override
        protected String doInBackground(String... args) {


            try {
                String url = URL.BonusParty;

                String requestJson = Json_Value.Bonus_Json(db.SingleTerritoryId("1"), "2016-11-01", "1", MAC_Number, getPreference("SO"));
                Log.e("Bonus requestJson", requestJson);
                RESPONSE = JsonParse.makeServiceCall(url, requestJson);

            } catch (Exception e) {
            }

            return null;
        }

        @Override
        protected void onPostExecute(String file_url) {

            ac.runOnUiThread(new Runnable() {
                @Override
                public void run() {

                    try {

                        Log.e("Bonus Party PUll: ", "Bonus Party: " + RESPONSE);


                        //db.deleteAllRow("doctor_qualification");
                        if (RESPONSE != null) {

                            JSONObject jsonObj = new JSONObject(RESPONSE);
                            JSONArray jsonArray = jsonObj.getJSONArray("bonus_target");

                            db.excQuery("delete from fiscal_years");
                            JSONArray jsonArrayfiscal_years = jsonObj.getJSONArray("fiscal_years");
                            for (int i = 0; i < jsonArrayfiscal_years.length(); i++) {
                                JSONObject data = jsonArrayfiscal_years.getJSONObject(i);
                                HashMap<String, String> map1 = new HashMap<String, String>();

                                map1.put("fiscal_year_id", data.getString("fiscal_year_id"));
                                map1.put("fiscal_year_code", data.getString("fiscal_year_code"));
                                db.InsertTable(map1, "fiscal_years");
                            }

                            for (int i = 0; i < jsonArray.length(); i++) {
                                JSONObject c = jsonArray.getJSONObject(i);
                                JSONObject data = c.getJSONObject("product_bonus_target");

                                String market_id = data.getString("market_id");
                                String outlet_id = data.getString("outlet_id");
                                String bonus_party_id = data.getString("bonus_party_id");
                                String product_id = data.getString("product_id");
                                String target_quantity = data.getString("target_quantity");
                                String achieve_quantity = data.getString("achieve_quantity");
                                String stamp = data.getString("stamp");


                                Log.e("---market_id--", market_id);
                                Log.e("--outlet_id---", outlet_id);
                                Log.e("--bonus_party_id---", bonus_party_id);
                                Log.e("--product_id---", product_id);
                                Log.e("--target_quantity---", target_quantity);
                                Log.e("--achieve_quantity---", achieve_quantity);
                                Log.e("---stump--", stamp);


                                HashMap<String, String> map1 = new HashMap<String, String>();
                                map1.put("so_id", getPreference("SO"));
                                map1.put("market_id", market_id);
                                map1.put("outlet_id", outlet_id);
                                map1.put("bonus_party_id", bonus_party_id);
                                map1.put("product_id", product_id);
                                map1.put("target_quantity", target_quantity);
                                map1.put("achieve_quantity", achieve_quantity);
                                map1.put("call_quantity", "");
                                map1.put("fiscal_year_id", data.getString("fiscal_year_id"));
                                map1.put("stump", stamp);
                                map1.put("isPushed", "1");
                                map1.put("updated_at", "2016-11-01");

                                if (!db.checkDuplicateForBonus("bonus_party", product_id, outlet_id, bonus_party_id))
                                    db.InsertTable(map1, "bonus_party");
                                else
                                    db.UpdateForBonus(map1, "bonus_party", product_id, outlet_id, bonus_party_id);

                            }
                        } else {
                            Log.e("ServiceHandler", "Couldn't get any data from the url");
                        }
                    } catch (Exception e) {
                    }
                }
            });

            new Get_SO_Tracking_Time().execute();

        }

    }


    //...............................Get_SO_Tracking_Time........................................

    class Get_SO_Tracking_Time extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            loadingName.setText(" Get SO Tracking Time Loading.......");
        }


        @Override
        protected String doInBackground(String... args) {

            RESPONSE = "";
            try {
                String url = URL.Get_SO_TrackingTime;
                JSONObject jsonObject = new JSONObject();
                jsonObject.put("mac", MAC_Number);
                RESPONSE = JsonParse.makeServiceCall(jsonObject.toString(), url);

            } catch (Exception e) {
            }

            return null;
        }

        @Override
        protected void onPostExecute(String file_url) {

            ac.runOnUiThread(new Runnable() {
                @Override
                public void run() {

                    try {

                        Log.e("Get SO Tracking Time: ", RESPONSE);


                        if (RESPONSE != null) {


                            JSONObject jsonObj = new JSONObject(RESPONSE);
                            JSONArray jsonArray = jsonObj.getJSONArray("tracking_list");

                            for (int i = 0; i < jsonArray.length(); i++) {
                                JSONObject data12 = jsonArray.getJSONObject(i);
                                JSONObject data = data12.getJSONObject("LiveSalesTrack");

                                String start_time = data.getString("start_time");
                                String end_time = data.getString("end_time");
                                String interval = data.getString("interval");

                                Log.e("", "start_time: " + start_time);
                                Log.e("", "end_time: " + end_time);
                                Log.e("", "interval: " + interval);

                                savePreference("start_time", start_time);
                                savePreference("end_time", end_time);
                                savePreference("interval", interval);

                            }
                        } else {
                            Log.e("ServiceHandler", "Couldn't get any data from the url");
                        }
                    } catch (Exception e) {
                    }
                }
            });


            loadingName.setText("");
            Toast.makeText(ac, "Pull successfully done!", Toast.LENGTH_LONG).show();

        }

    }


    public void UpdateSoStock(String SelectedMemoID) {

        //String query="SELECT product_id,current_inventory_id,sales_qty FROM memo_details WHERE memo_id='"+momoID111+"'";
        String query = "SELECT product_id,current_inventory_id,quantity FROM memo_details WHERE memo_no='" + SelectedMemoID + "'";
        Log.e("Memos Query:", query);
        Cursor cursor = db.rawQuery(query);
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                do {

                    String productID = cursor.getString(0);
                    String currentInventoryID = cursor.getString(1);
                    double SalesQty = Double.parseDouble(cursor.getString(2));
                    double SoStockQty = 0;
                    Log.e("SalesQty", " " + SalesQty);


                    String queryFirstRow = "SELECT  * FROM so_stocks WHERE product_id='" + productID + "' LIMIT 1";
                    Log.e("queryFirstRow", queryFirstRow);
                    Cursor c = db.rawQuery(queryFirstRow);
                    Log.e("Count", "...." + c.getCount());
                    if (c != null) {
                        if (c.moveToFirst()) {
                            do {
                                Log.e("PRODUCT ID", productID);
                                Log.e("PRIMARY ID", c.getString(0));
                                Log.e("vanStockQty", c.getString(c.getColumnIndex("quantity")));
                                Log.e("SalesQty", "" + SalesQty);
                                SoStockQty = Double.parseDouble(c.getString(c.getColumnIndex("quantity")));
                                double netAmount = SoStockQty - SalesQty;
                                String updateQuery = "UPDATE so_stocks SET quantity= '" + roundTwoDecimals(netAmount) + "' WHERE _id='" + c.getString(0) + "'";
                                Log.e("UPDATE QUERY", updateQuery);
                                db.excQuery(updateQuery);
                            } while (c.moveToNext());
                        }
                    }
                    //  LoginActivity.myDB.execSQL("UPDATE product_for_add_vehicle_table SET product_quantity= product_quantity+ '"+SalesQty+"' WHERE product_id= '"+productID+"' AND current_invertory_id='"+currentInventoryID+"'");
                } while (cursor.moveToNext());
            }
        }


    }

    public String roundTwoDecimals(double d) {
        Log.e("tEST:", String.format("%.2f", d));
        Log.e("Double:", String.valueOf(d));
        Log.e("Modulus:", String.valueOf(d % 1));

        return String.format("%.2f", d);
    }

    public String getPreference(String key) {
        String value = "";
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(ac);
        value = prefs.getString(key, "NO PREFERENCE");

        return value;

    }

    public void savePreference(String key, String value) {
        SharedPreferences sharedPreferences = PreferenceManager.getDefaultSharedPreferences(ac);
        Editor editor = sharedPreferences.edit();
        editor.putString(key, value);
        editor.commit();
    }


    public String getCurrentDateTime() {
        DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        Date date = new Date();
        String CurrentDate = dateFormat.format(date);

        return CurrentDate;

    }


    public final boolean isInternetOn() {
        ConnectivityManager connec = (ConnectivityManager) ac.getSystemService(Context.CONNECTIVITY_SERVICE);
        if (connec.getNetworkInfo(0).getState() == NetworkInfo.State.CONNECTED ||
                connec.getNetworkInfo(0).getState() == NetworkInfo.State.CONNECTING ||
                connec.getNetworkInfo(1).getState() == NetworkInfo.State.CONNECTING ||
                connec.getNetworkInfo(1).getState() == NetworkInfo.State.CONNECTED) {
            return true;
        } else if (connec.getNetworkInfo(0).getState() == NetworkInfo.State.DISCONNECTED || connec.getNetworkInfo(1).getState() == NetworkInfo.State.DISCONNECTED) {
            return false;
        }
        return false;
    }

}
