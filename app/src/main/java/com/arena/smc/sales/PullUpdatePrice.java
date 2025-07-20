package com.arena.smc.sales;

import static com.arena.smc.sales.DatabaseHandler.TABLE_NCP_PRICE_AND_VAT;

import android.app.Activity;
import android.app.Application;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.SharedPreferences.Editor;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.AsyncTask;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.util.Log;
import android.view.Window;
import android.widget.Toast;

import com.arena.kotlin.DataViewModel;
import com.arena.smc.util.ParentActivity;
import com.arena.smc.util.URL;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;


public class PullUpdatePrice extends ParentActivity {
    URL URL;
    String responseProduct12;
    String response_product_combination;
    String response_product_price;
    String RESPONSE_BONUS;
    JSONArray ProductList = null;
    JSONArray product_combination_List = null;
    JSONArray product_price_List = null;
    JSONArray ProductHistoryList = null;
    JSONArray water_combination_list = null;
    JSONArray water_price_list = null;
    String RESPONSE = "";
    String MAC_Number;
    ProgressDialog pDialog;
    DatabaseHandler db;
    Context context;
    Activity ac;
    String Product_update;
    String product_distibutor_combination_update;
    String response_Distibutor_product_combination;
    //----------------------------------Water_product_combination----------------------------------------------------
    String product_hotelrestaurant_combination_update, responseWater_product_combination;
    //----------------------------------Water_product_price----------------------------------------------------
    String water_product_price_update, responseWater_product_price;
    //----------------------------------Distributor_product_price-----------------------------------------------
    String distributor_product_price_update, response_Distibutor_product_price;
    String Project_product_price_update;
    String responseProject_product_price;
    String product_combination_update;
    //----------------------------------product_price-----------------------------------------------
    String product_price_update;

    DataViewModel dataViewModel;
    String json_all_data, json;
    Application application;

    public PullUpdatePrice() {
        // dataViewModel = null;
    }


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        com.arena.print.URL.context = PullUpdatePrice.this;

    }

    public PullUpdatePrice(Context context, Activity activity) {
        this.context = context;
        db = new DatabaseHandler(context);
        ac = activity;
        URL = new URL(context);
        MAC_Number = getPreference("mac_number");

    }

    public void CallServices() {
        MAC_Number = getPreference("mac_number");

        Log.e("IMETEST", MAC_Number);
        if (isInternetOn()) {

            new AsyncProduct_Table().execute();
            Log.e("Execute Service", "Yes");
        } else
            Toast.makeText(ac, "Your device have no internet connectivity!", Toast.LENGTH_LONG).show();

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

    //----------------------------------Project_product_price-----------------------------------------------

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

    class AsyncProduct_Table extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            pDialog = new ProgressDialog(ac);
            pDialog.setMessage(" Please wait...");
            pDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            pDialog.setIndeterminate(false);
            pDialog.setCancelable(false);
            pDialog.show();
        }

        @Override
        protected String doInBackground(String... args) {

            try {
                String url = URL.Product_Table;

                Product_update = "2016-11-01";
                String MyJson = Json_Value.products_Json(Product_update, getPreference("SO"), "1", MAC_Number);
                responseProduct12 = JsonParse.makeServiceCall(url, MyJson);

            } catch (Exception e) {
            }

            return null;
        }

        @Override
        protected void onPostExecute(String file_url) {

            ac.runOnUiThread(() -> {

                try {

                    if (responseProduct12 != null) {
                        db.deleteAllRow("products");

                        Log.e("responseProduct ", responseProduct12);
                        JSONObject jsonObj = new JSONObject(responseProduct12);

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
                            String is_injectable = obj.getString("is_injectable");
                            String qty_in_base = obj.getString("qty_in_base");
                            String sale_unit_id = obj.getString("sales_measurement_unit_id");// Added 21 April 2021
                            String base_unit_id = obj.getString("base_measurement_unit_id");// Added 21 April 2021
                            String product_display_name = obj.getString("product_display_name");// Added 21 April 2021
                            String isSD = obj.optString("is_sd");// Added 11-02-2024
                            String is_active = obj.optString("is_active");// Added 08-07-2025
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
                            map.put("is_injectable", is_injectable);
                            map.put("qty_in_base", qty_in_base);
                            map.put("product_display_name", product_display_name);
                            map.put("is_sd", isSD);// Added 11-02-2024
                            map.put("is_active", is_active);// Added 08-07-2025
                            if (obj.has("is_virtual")){
                                String is_virtual = obj.getString("is_virtual");
                                map.put("is_virtual", is_virtual);
                            }

                            if (obj.has("parent_id")){
                                String parent_id = obj.getString("parent_id");
                                map.put("parent_id", parent_id);
                            }

                            map.put("sale_unit_id", sale_unit_id);// Added 21 April 2021
                            map.put("base_unit_id", base_unit_id);// Added 21 April 2021
                            //map.put("is_injectable", "1");

                            if (action.equalsIgnoreCase("1") && !db.checkDuplicate("products", "product_id", id))
                                db.InsertTable(map, "products");
                            else
                                db.UpdateTable(map, "products", "product_id", id);


                        }
                    } else {
                        Log.e("ServiceHandler", "Couldn't get any data from the url");
                    }
                } catch (Exception e) {
                    Log.e("exception", "Couldn't get any data from the url");
                }
            });
            Product_update = db.GetUpdatedDate("products", "updated_at");
            if (Product_update.equals("")) {

            } else
                new AsyncProduct_group_Table().execute();

               // new Async_Distibutor_Product_combination_Table().execute();
        }

    }




    class AsyncProduct_group_Table extends AsyncTask<String, String, String> {

        String Product_group;
        @Override
        protected void onPreExecute() {
            super.onPreExecute();
           // loadingName.setText("Product Group Loading.......");
        }

        @Override
        protected String doInBackground(String... args) {

            try {
                String url = URL.Product_Group;

                String requestJson = "";

                requestJson = db.MultiTerritoryId("1", "", getPreference("Child_Territory_Id"), getPreference("SO"), "2", MAC_Number);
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

            runOnUiThread(new Runnable() {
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

              new AsyncProject_Product_price_Table().execute();
            //new AsyncMarket_Table().execute();

        }

    }

    class Async_Distibutor_Product_combination_Table extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            //	loadingName.setText("Distributor Product Combination Loading.......");
        }

        @Override
        protected String doInBackground(String... args) {

            try {
                String url = URL.product_Distibutor_combination_Table;

                db.deleteAllRow("distributor_product_combinations");
                product_distibutor_combination_update = db.GetUpdatedDate("distributor_product_combinations", "updated_at");
                if (product_distibutor_combination_update.equals("")) {
                    product_distibutor_combination_update = "2016-11-01";
                    String MyJson = Json_Value.product_combination_Json(product_distibutor_combination_update, getPreference("SO"), "1", MAC_Number);
                    Log.e("CombinationRequest:", MyJson);
                    response_Distibutor_product_combination = JsonParse.makeServiceCall(url, MyJson);
                } else {
                    String MyJson = Json_Value.product_combination_Json(product_distibutor_combination_update, getPreference("SO"), "0", MAC_Number);

                    Log.e("CombinationRequest:", MyJson);
                    response_Distibutor_product_combination = JsonParse.makeServiceCall(url, MyJson);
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


                        if (response_Distibutor_product_combination != null) {

                            Log.e("product_combination ", response_Distibutor_product_combination);
                            JSONObject jsonObj = new JSONObject(response_Distibutor_product_combination);

                            // Getting JSON Array node
                            product_combination_List = jsonObj.getJSONArray("dist_product_combination");

                            Log.e("CombinationTableCount:", "" + product_combination_List.length());

                            String insertDistStringCombinations = "";
                            for (int i = 0; i < product_combination_List.length(); i++) {
                                JSONObject c = product_combination_List.getJSONObject(i);

                                JSONObject obj = c.getJSONObject("DistProductCombination");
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


                                insertDistStringCombinations += "("
                                        + product_id + ","
                                        + combination_id + ","
                                        + min_qty + ","
                                        + price + ",'"
                                        + effective_date + "','"
                                        + updated_at + "'),";
                            }

                            insertDistStringCombinations = insertDistStringCombinations.substring(0, insertDistStringCombinations.length() - 1);
                            String insert_query = "INSERT INTO distributor_product_combinations (product_id,combination_id,min_quantity,price,effective_date,updated_at) values" + insertDistStringCombinations;
                            Log.e("insert_query", insert_query);
                            db.excQuery(insert_query);
                        } else {
                            Log.e("ServiceHandler", "Couldn't get any data from the url");
                        }
                    } catch (Exception e) {
                        e.getMessage();
                    }
                }
            });
            product_distibutor_combination_update = db.GetUpdatedDate("distributor_product_combinations", "updated_at");
            if (product_distibutor_combination_update.equals("")) {
            } else
                new Async_HOTELRESTAURANT_Product_combination_Table().execute();
        }

    }


    //----------------------------------Product_combination-----------------------------------------------

    class Async_HOTELRESTAURANT_Product_combination_Table extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();
        }

        @Override
        protected String doInBackground(String... args) {

            try {
                String url = URL.WATER_PRODUCT_COMBINATION;

                db.deleteAllRow("water_product_combination");
                product_hotelrestaurant_combination_update = db.GetUpdatedDate("water_product_combination", "updated_at");
                if (product_hotelrestaurant_combination_update.equals("")) {
                    product_hotelrestaurant_combination_update = "2016-11-01";
                    String MyJson = Json_Value.product_combination_Json(product_hotelrestaurant_combination_update, getPreference("SO"), "1", MAC_Number);
                    Log.e("waterCombination:", MyJson);
                    responseWater_product_combination = JsonParse.makeServiceCall(url, MyJson);
                } else {
                    String MyJson = Json_Value.product_combination_Json(product_hotelrestaurant_combination_update, getPreference("SO"), "0", MAC_Number);

                    Log.e("waterCombination:", MyJson);
                    responseWater_product_combination = JsonParse.makeServiceCall(url, MyJson);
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

                        if (responseWater_product_combination != null) {

                            Log.e("product_combination ", responseWater_product_combination);
                            JSONObject jsonObj = new JSONObject(responseWater_product_combination);

                            // Getting JSON Array node
                            water_combination_list = jsonObj.getJSONArray("hotel_resturent_product_combination");

                            Log.e("CombinationTableCount:", "" + water_combination_list.length());

                            String insertHotelAndRestaurantStringCombinations = "";
                            for (int i = 0; i < water_combination_list.length(); i++) {
                                JSONObject c = water_combination_list.getJSONObject(i);

                                JSONObject obj = c.getJSONObject("SpecialProductCombination");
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


                                insertHotelAndRestaurantStringCombinations += "("
                                        + product_id + ","
                                        + combination_id + ","
                                        + min_qty + ","
                                        + price + ",'"
                                        + effective_date + "','"
                                        + updated_at + "'),";
                            }

                            insertHotelAndRestaurantStringCombinations = insertHotelAndRestaurantStringCombinations.substring(0, insertHotelAndRestaurantStringCombinations.length() - 1);
                            String insert_query = "INSERT INTO water_product_combination (product_id,combination_id,min_quantity,price,effective_date,updated_at) values" + insertHotelAndRestaurantStringCombinations;
                            Log.e("insert_query", insert_query);
                            db.excQuery(insert_query);
                        } else {
                            Log.e("ServiceHandler", "Couldn't get any data from the url");
                        }
                    } catch (Exception e) {

                    }
                }
            });
            product_hotelrestaurant_combination_update = db.GetUpdatedDate("water_product_combination", "updated_at");
            if (product_hotelrestaurant_combination_update.equals("")) {
            } else
                new Async_Water_Product_price_Table().execute();
        }

    }

    class Async_Water_Product_price_Table extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();

        }

        @Override
        protected String doInBackground(String... args) {

            try {
                String url = URL.WATER_PRODUCT_PRICE;

                db.deleteAllRow("water_product_prices");
                water_product_price_update = db.GetUpdatedDate("water_product_prices", "updated_at");
                if (water_product_price_update.equals("")) {
                    water_product_price_update = "2016-11-01";
                    String MyJson = Json_Value.Product_price_Json(water_product_price_update, getPreference("SO"), "1", MAC_Number);
                    Log.e("req_product_json", MyJson);
                    responseWater_product_price = JsonParse.makeServiceCall(url, MyJson);
                } else {
                    String MyJson = Json_Value.Product_price_Json(water_product_price_update, getPreference("SO"), "0", MAC_Number);
                    Log.e("req_product_json", MyJson);
                    responseWater_product_price = JsonParse.makeServiceCall(url, MyJson);
                }

                Log.e("water_PRODUCT_PRICE", responseWater_product_price);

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

                        if (responseWater_product_price != null) {

                            Log.e("distributor_P_PRICE ", responseWater_product_price);
                            JSONObject jsonObj = new JSONObject(responseWater_product_price);

                            // Getting JSON Array node
                            water_price_list = jsonObj.getJSONArray("hotel_resturent_product_price");

                            String insertStringHotelAndRestaurant = "";
                            for (int i = 0; i < water_price_list.length(); i++) {
                                JSONObject c = water_price_list.getJSONObject(i);

                                JSONObject obj = c.getJSONObject("SpecialProductPrice");
                                String id = obj.getString("product_id");
                                String target_custommer = obj.getString("target_custommer");
                                String institute_id = obj.getString("institute_id");
                                String vat = obj.getString("vat");
                                String has_combination = obj.getString("has_combination");
                                String general_price = obj.getString("general_price");
                                String updated_at = obj.getString("updated_at");
                                String effective_date = obj.getString("effective_date");
                                String action = obj.getString("action");

                                if (vat == "") {
                                    vat = "null";
                                }

                                insertStringHotelAndRestaurant += "("
                                        + id + ","
                                        + target_custommer + ","
                                        + institute_id + ",'"
                                        + vat + "',"
                                        + has_combination + ","
                                        + general_price + ",'"
                                        + effective_date + "','"
                                        + updated_at + "'),";

                            }

                            insertStringHotelAndRestaurant = insertStringHotelAndRestaurant.substring(0, insertStringHotelAndRestaurant.length() - 1);
                            String insert_query = "INSERT INTO water_product_prices (product_id,target_custommer,institute_id,vat,has_combination,price,effective_date,updated_at) values" + insertStringHotelAndRestaurant;
                            Log.e("insert_query", insert_query);
                            db.excQuery(insert_query);
                        } else {
                            Log.e("ServiceHandler", "Couldn't get any data from the url");
                        }
                    } catch (Exception e) {

                        Log.e("Log", e.getMessage());

                    }
                }
            });

            water_product_price_update = db.GetUpdatedDate("water_product_prices", "updated_at");
            if (water_product_price_update.equals("")) {
            } else {
                new Async_Distributor_Product_price_Table().execute();
            }

        }

    }

    class Async_Distributor_Product_price_Table extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();

        }

        @Override
        protected String doInBackground(String... args) {

            try {
                String url = URL.Product_Distibutor_price_Table;

                db.deleteAllRow("distributor_product_prices");
                distributor_product_price_update = db.GetUpdatedDate("distributor_product_prices", "updated_at");
                if (distributor_product_price_update.equals("")) {
                    distributor_product_price_update = "2016-11-01";
                    String MyJson = Json_Value.Product_price_Json(distributor_product_price_update, getPreference("SO"), "1", MAC_Number);
                    response_Distibutor_product_price = JsonParse.makeServiceCall(url, MyJson);
                } else {
                    String MyJson = Json_Value.Product_price_Json(distributor_product_price_update, getPreference("SO"), "0", MAC_Number);
                    response_Distibutor_product_price = JsonParse.makeServiceCall(url, MyJson);
                }

                Log.e("distributor_P_PRICE", response_product_price);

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

                        if (response_Distibutor_product_price != null) {

                            Log.e("distributor_P_PRICE ", response_Distibutor_product_price);
                            JSONObject jsonObj = new JSONObject(response_Distibutor_product_price);

                            // Getting JSON Array node
                            product_price_List = jsonObj.getJSONArray("dist_product_price");

                            String insertStringDist = "";
                            for (int i = 0; i < product_price_List.length(); i++) {
                                JSONObject c = product_price_List.getJSONObject(i);

                                JSONObject obj = c.getJSONObject("DistProductPrice");
                                String id = obj.getString("product_id");
                                String target_custommer = obj.getString("target_custommer");
                                String institute_id = obj.getString("institute_id");
                                String vat = obj.getString("vat");
                                String has_combination = obj.getString("has_combination");
                                String general_price = obj.getString("general_price");
                                String updated_at = obj.getString("updated_at");
                                String effective_date = obj.getString("effective_date");
                                String action = obj.getString("action");

                                if (vat == "") {
                                    vat = "null";
                                }

                                insertStringDist += "("
                                        + id + ","
                                        + target_custommer + ","
                                        + institute_id + ",'"
                                        + vat + "',"
                                        + has_combination + ","
                                        + general_price + ",'"
                                        + effective_date + "','"
                                        + updated_at + "'),";

                            }
                            insertStringDist = insertStringDist.substring(0, insertStringDist.length() - 1);
                            String insert_query = "INSERT INTO distibutor_product_prices (product_id,target_custommer,institute_id,vat,has_combination,price,effective_date,updated_at) values" + insertStringDist;
                            Log.e("insert_query", insert_query);
                            db.excQuery(insert_query);
                        } else {
                            Log.e("ServiceHandler", "Couldn't get any data from the url");
                        }
                    } catch (Exception e) {/*Toast.makeText(getApplicationContext(), Constants.SERVER_MESSAGE, 1000).show();*/

                        Log.e("Log", e.getMessage());
                    }
                }
            });

            distributor_product_price_update = db.GetUpdatedDate("distibutor_product_prices", "updated_at");
            if (distributor_product_price_update.equals("")) {
            } else {
                new Get_NCP_VAT_AND_Price().execute();


            }

        }


    }



    class Get_NCP_VAT_AND_Price extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();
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

            new AsyncProduct_History_Table().execute();

        }

    }

    class AsyncProduct_History_Table extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {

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

                                db.InsertTable(map, "product_history");

                            }
                        } else {
                            Log.e("ServiceHandler", "Couldn't get any data from the url");
                        }
                    } catch (Exception e) {

                    }

                }
            });

            new AsyncProject_Product_price_Table().execute();

        }

    }


    //----------------------------------Bonus_policy-----------------------------------------------


    class AsyncProject_Product_price_Table extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();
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
                } else {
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

                            }
                            insertString = insertString.substring(0, insertString.length() - 1);
                            String insert_query = "INSERT INTO Project_product_prices (product_id,target_custommer,product_price_id,institute_id,vat,has_combination,price,effective_date,updated_at) values" + insertString;
                            Log.e("insert_query_p_pr", insert_query);
                            db.excQuery(insert_query);


                            Log.e("Project_Price_", "Project_Price_combination");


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
                                        + id + "','"
                                        + updated_at + "'),";

                            }

                            insertHotelAndRestaurantStringCombinations = insertHotelAndRestaurantStringCombinations.substring(0, insertHotelAndRestaurantStringCombinations.length() - 1);
                            String insert_query2 = "INSERT INTO Project_Price_combination (product_id,combination_id,min_quantity,product_price_id,price,effective_date,slab_id,updated_at) values" + insertHotelAndRestaurantStringCombinations;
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

                            }

                            Insert_Outlet_project_relation = Insert_Outlet_project_relation.substring(0, Insert_Outlet_project_relation.length() - 1);
                            String insert_query3 = "INSERT INTO Outlet_Project_relation (outlet_id,product_price_id,Start_Date,End_dateta,project_id) values" + Insert_Outlet_project_relation;
                            Log.e("insert_query", insert_query3);
                            db.excQuery(insert_query3);


                        } else {
                            Log.e("ServiceHandler", "Couldn't get any data from the url");
                        }
                    } catch (Exception e) {
                        Log.e("Exception", "Exception from product price table.");

                    }
                }
            });

            new AsyncProduct_price_Table().execute();

        }


    }

    class AsyncProduct_price_Table extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();

            db.deleteAllRow("product_prices");

        }

        @Override
        protected String doInBackground(String... args) {

            try {
                String url = URL.Product_price_Table;

                db.deleteAllRow("product_prices");

                product_price_update = db.GetUpdatedDate("product_prices", "updated_at");
                if (product_price_update.equals("")) {
                    product_price_update = "2016-11-01";
                    String MyJson = Json_Value.Product_price_Json(product_price_update, getPreference("SO"), "1", MAC_Number);
                    response_product_price = JsonParse.makeServiceCall(url, MyJson);
                } else {
                    String MyJson = Json_Value.Product_price_Json(product_price_update, getPreference("SO"), "0", MAC_Number);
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

                                JSONObject obj = c.getJSONObject("ProductPricesV2");// 31/05/2021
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

                            }

                            insertString = insertString.substring(0, insertString.length() - 1);
                            String insert_query = "INSERT INTO product_prices (product_id,target_custommer,institute_id,vat,has_combination,price,effective_date,updated_at) values" + insertString;
                            Log.e("insert_query", insert_query);
                            db.excQuery(insert_query);
                        } else {
                            Log.e("ServiceHandler", "Couldn't get any data from the url");
                        }
                    } catch (Exception e) {
                        Log.e("Exception", "Exception from product price table.");

                    }
                }
            });

            new AsyncProduct_Bonus_policy().execute();

        }

    }

    class AsyncProduct_Bonus_policy extends AsyncTask<String, String, String> {
        String response_Bonus_Policy;

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            db.excQuery("delete from Policy_Table");
            db.excQuery("delete from Bonus_Eligible_Group");
            db.excQuery("delete from Bonus_Eligible_Outlet_Categories");
            db.excQuery("delete from policy_root_product");
            db.excQuery("delete from policy_product_Option");
            db.excQuery("delete from policy_option_price_slab");
            db.excQuery("delete from policy_bonus_product");
            db.excQuery("delete from policy_default_product");
            db.excQuery("delete from DiscountBonusPolicyToSpecialGroupSo");
            db.excQuery("delete from DiscountBonusPolicyOptionExclusionProduct");
            db.excQuery("delete from DiscountBonusPolicyOptionInclusionProduct");
            db.excQuery("delete from DiscountBonusPolicyToExcludingOutletGroupSo");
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

            try {

                if (response_Bonus_Policy != null) {

                    Log.e("response_Bonus_Policy ", response_Bonus_Policy);
                    Log.e("policy_table", "policy_table.toString()");
                    JSONObject jsonObj = null;
                    try {
                        jsonObj = new JSONObject(response_Bonus_Policy);
                    } catch (JSONException e) {
                        Log.e("policy_table", e.getMessage());
                    }
                    JSONObject Bonus_policy_Main = null;

                    // Getting JSON Array node
                    Log.e("policy_tablelength", jsonObj.getJSONArray("policy_list").length() + "");
                    for (int i = 0; i < jsonObj.getJSONArray("policy_list").length(); i++) {
                        Log.e("policy_table", "policy_table.toString()");

                        JSONObject policy_table = null;
                        JSONArray policy_group, excludingOutletGroupSo, policy_outlet_category, policy_root_product,
                                policy_product_option, policy_option_price_slap, policy_bonus_product, policy_special_group, policy_option_exclusion, policy_option_inclusion;


                        Bonus_policy_Main = jsonObj.getJSONArray("policy_list").getJSONObject(i);
                        policy_table = Bonus_policy_Main.getJSONObject("DiscountBonusPolicy");//DiscountBonusPolicy
                        policy_group = Bonus_policy_Main.getJSONArray("DiscountBonusPolicyToOutletGroupSo");//DiscountBonusPolicyToOutletGroupSo
                        excludingOutletGroupSo = Bonus_policy_Main.getJSONArray("DiscountBonusPolicyToExcludingOutletGroupSo");//DiscountBonusPolicyToExcludingOutletGroupSo-Nov 15, 2021
                        policy_outlet_category = Bonus_policy_Main.getJSONArray("DiscountBonusPolicyToOutletCategorySo");//DiscountBonusPolicyToOutletCategorySo
                        policy_root_product = Bonus_policy_Main.getJSONArray("DiscountBonusPolicyProduct");//DiscountBonusPolicyProduct
                        policy_product_option = Bonus_policy_Main.getJSONArray("DiscountBonusPolicyOptionSo");//DiscountBonusPolicyOptionSo

                        //  try {
                        policy_special_group = Bonus_policy_Main.getJSONArray("DiscountBonusPolicyToSpecialGroupSo");//DiscountBonusPolicyToSpecialGroupSo -new add
                                /*} catch (JSONException e) {
                                    e.printStackTrace();
                                }*/

                        // new added------------------------------------------------------------------------------------------
                        try {
                            Log.e("policy_table", policy_table.toString());
                            HashMap<String, String> map = new HashMap<>();
                            map.put("policy_id", policy_table.getString("id"));
                            map.put("start_date", policy_table.getString("start_date"));
                            map.put("policy_name", policy_table.getString("name"));
                            map.put("end_date", policy_table.getString("end_date"));
                            map.put("updated_at", policy_table.getString("updated_at"));
                            map.put("bonus_applicable", policy_table.getString("policy_applicable"));
                            db.InsertTable(map, "Policy_Table");
                        } catch (Exception e) {
                            Log.e("policy_tablex1", e.getMessage());
                        }
                        for (int t = 0; t < policy_group.length(); t++) {
                            HashMap<String, String> map1 = new HashMap<>();
                            try {
                                map1.put("outlet_group_id", policy_group.getJSONObject(t).getString("reffrence_id")); //outlet_group_id
                                map1.put("policy_id", policy_group.getJSONObject(t).getString("discount_bonus_policy_id"));
                            } catch (JSONException e) {
                                e.printStackTrace();
                            }
                            db.InsertTable(map1, "Bonus_Eligible_Group");
                        }

                        for (int t = 0; t < policy_outlet_category.length(); t++) {
                            HashMap<String, String> map1 = new HashMap<>();
                            try {
                                map1.put("category_id", policy_outlet_category.getJSONObject(t).getString("reffrence_id")); //outlet_category_id
                                map1.put("policy_id", policy_outlet_category.getJSONObject(t).getString("discount_bonus_policy_id"));
                            } catch (JSONException e) {
                                e.printStackTrace();
                            }
                            db.InsertTable(map1, "Bonus_Eligible_Outlet_Categories");
                        }

                        // Added 15 Nov 2021
                        for (int exsp = 0; exsp < excludingOutletGroupSo.length(); exsp++) {
                            HashMap<String, String> exspMap = new HashMap<>();
                            exspMap.put("_id", excludingOutletGroupSo.getJSONObject(exsp).getString("id"));
                            exspMap.put("discount_bonus_policy_id", excludingOutletGroupSo.getJSONObject(exsp).getString("discount_bonus_policy_id"));
                            exspMap.put("for_so_sr", excludingOutletGroupSo.getJSONObject(exsp).getString("for_so_sr"));
                            exspMap.put("create_for", excludingOutletGroupSo.getJSONObject(exsp).getString("create_for"));
                            exspMap.put("reffrence_id", excludingOutletGroupSo.getJSONObject(exsp).getString("reffrence_id"));
                            db.InsertTable(exspMap, "DiscountBonusPolicyToExcludingOutletGroupSo");
                        }


                        // Added 23 April 2021
                        for (int sp = 0; sp < policy_special_group.length(); sp++) {
                            HashMap<String, String> spMap = new HashMap<>();
                            spMap.put("_id", policy_special_group.getJSONObject(sp).getString("id"));
                            spMap.put("discount_bonus_policy_id", policy_special_group.getJSONObject(sp).getString("discount_bonus_policy_id"));
                            spMap.put("create_for", policy_special_group.getJSONObject(sp).getString("create_for"));
                            spMap.put("reffrence_id", policy_special_group.getJSONObject(sp).getString("reffrence_id"));
                            db.InsertTable(spMap, "DiscountBonusPolicyToSpecialGroupSo");
                        }


                        for (int t = 0; t < policy_root_product.length(); t++) {
                            HashMap<String, String> map1 = new HashMap<>();
                            try {
                                map1.put("root_product_id", policy_root_product.getJSONObject(t).getString("product_id"));
                                map1.put("policy_id", policy_root_product.getJSONObject(t).getString("discount_bonus_policy_id"));
                            } catch (JSONException e) {
                                e.printStackTrace();
                            }

                            db.InsertTable(map1, "policy_root_product");

                        }

                        for (int t = 0; t < policy_product_option.length(); t++) {
                            HashMap<String, String> map1 = new HashMap<>();
                            map1.put("policy_id", policy_product_option.getJSONObject(t).getString("discount_bonus_policy_id"));//group_wise_discount_bonus_policy_id
                            map1.put("option_id", policy_product_option.getJSONObject(t).getString("id"));
                            map1.put("main_min_qty", policy_product_option.getJSONObject(t).getString("min_qty")); // Added 12 January 2021
                            map1.put("min_qty", policy_product_option.getJSONObject(t).getString("min_qty_sale_unit")); // Added 23 April 2021
                            map1.put("bonus_product_id", policy_product_option.getJSONObject(t).getString("bonus_product_id"));
                            map1.put("bonus_qty", policy_product_option.getJSONObject(t).getString("bonus_qty"));
                            map1.put("discount_type", policy_product_option.getJSONObject(t).getString("disccount_type"));
                            map1.put("discount_amount", policy_product_option.getJSONObject(t).getString("discount_amount"));
                            map1.put("policy_type", policy_product_option.getJSONObject(t).getString("policy_type"));
                            map1.put("unit_id", policy_product_option.getJSONObject(t).has("measurement_unit_id") ? policy_product_option.getJSONObject(t).getString("measurement_unit_id") : "null");
                            map1.put("min_memo_val", policy_product_option.getJSONObject(t).getString("min_memo_value")); //23 April2021 Added
                            map1.put("formula_text", policy_product_option.getJSONObject(t).getString("bonus_formula_text"));//23 Jan 2022 Added
                            map1.put("formula", policy_product_option.getJSONObject(t).getString("bonus_formula_text_with_product_id"));//23 April2021 Added
                            map1.put("qty_value_flag", policy_product_option.getJSONObject(t).getString("qty_value_flag"));//26 Jan 2021 Added
                            map1.put("deduct_from_value", policy_product_option.getJSONObject(t).getString("deduct_from_value"));//26 Jan 2021 Added
                            map1.put("min_value", policy_product_option.getJSONObject(t).getString("min_value"));//26 Jan 2021 Added

                            db.InsertTable(map1, "policy_product_Option");

                            policy_option_price_slap = policy_product_option.getJSONObject(t).
                                    getJSONArray("DiscountBonusPolicyOptionPriceSlab");
                            policy_bonus_product = policy_product_option.getJSONObject(t).
                                    getJSONArray("DiscountBonusPolicyOptionBonusProduct");
                            policy_option_exclusion = policy_product_option.getJSONObject(t).
                                    getJSONArray("DiscountBonusPolicyOptionExclusionProduct");
                            policy_option_inclusion = policy_product_option.getJSONObject(t).
                                    getJSONArray("DiscountBonusPolicyOptionInclusionProduct");


                            JSONArray policy_deafult_product = policy_product_option.getJSONObject(t).
                                    getJSONArray("DiscountBonusPolicyDefaultBonusProductSelection");

                            for (int b = 0; b < policy_deafult_product.length(); b++) {
                                HashMap<String, String> map2 = new HashMap<>();
                                map2.put("policy_id", policy_deafult_product.getJSONObject(b).getString("discount_bonus_policy_id"));// group_wise_discount_bonus_policy_option_id
                                map2.put("discount_bonus_policy_option_id", policy_deafult_product.getJSONObject(b).getString("discount_bonus_policy_option_id"));
                                map2.put("product_id", policy_deafult_product.getJSONObject(b).getString("product_id")); //slab_id
                                db.InsertTable(map2, "policy_default_product");

                            }

                            for (int b = 0; b < policy_option_price_slap.length(); b++) {
                                HashMap<String, String> map2 = new HashMap<>();
                                map2.put("policy_product_option_id", policy_option_price_slap.getJSONObject(b).getString("discount_bonus_policy_option_id"));// group_wise_discount_bonus_policy_option_id
                                map2.put("option_product_id", policy_option_price_slap.getJSONObject(b).getString("discount_product_id"));
                                map2.put("slab_id", policy_option_price_slap.getJSONObject(b).getString("so_slab_id")); //slab_id
                                db.InsertTable(map2, "policy_option_price_slab");
                            }


                            for (int tt = 0; tt < policy_bonus_product.length(); tt++) {
                                HashMap<String, String> map2 = new HashMap<>();
                                try {
                                    map2.put("policy_id", policy_bonus_product.getJSONObject(tt).getString("discount_bonus_policy_id"));  //group_wise_discount_bonus_policy_id
                                    map2.put("option_id", policy_bonus_product.getJSONObject(tt).getString("discount_bonus_policy_option_id"));//group_wise_discount_bonus_policy_option_id
                                    map2.put("bonus_product_id", policy_bonus_product.getJSONObject(tt).getString("bonus_product_id"));
                                    Log.e("bonus_product_id898", policy_bonus_product.getJSONObject(tt).getString("bonus_product_id"));
                                    map2.put("bonus_qty", policy_bonus_product.getJSONObject(tt).getString("bonus_qty"));
                                    map2.put("relation", policy_bonus_product.getJSONObject(tt).getString("relation"));
                                    map2.put("unit_id", policy_bonus_product.getJSONObject(tt).has("measurement_unit_id") ? policy_bonus_product.getJSONObject(tt).getString("measurement_unit_id") : "null");
                                } catch (JSONException e) {
                                    e.printStackTrace();
                                }
                                db.InsertTable(map2, "policy_bonus_product");

                            }

                            //  added to 23 April 2021
                            for (int ex = 0; ex < policy_option_exclusion.length(); ex++) {
                                HashMap<String, String> map2 = new HashMap<>();
                                map2.put("discount_bonus_policy_id", policy_option_exclusion.getJSONObject(ex).getString("discount_bonus_policy_id"));
                                map2.put("discount_bonus_policy_option_id", policy_option_exclusion.getJSONObject(ex).getString("discount_bonus_policy_option_id"));
                                map2.put("product_id", policy_option_exclusion.getJSONObject(ex).getString("product_id"));
                                map2.put("min_qty", policy_option_exclusion.getJSONObject(ex).getString("min_qty"));
                                db.InsertTable(map2, "DiscountBonusPolicyOptionExclusionProduct");
                            }

                            //  added to 23 April 2021
                            for (int in = 0; in < policy_option_inclusion.length(); in++) {
                                HashMap<String, String> map2 = new HashMap<>();
                                map2.put("discount_bonus_policy_id", policy_option_inclusion.getJSONObject(in).getString("discount_bonus_policy_id"));
                                map2.put("discount_bonus_policy_option_id", policy_option_inclusion.getJSONObject(in).getString("discount_bonus_policy_option_id"));
                                map2.put("product_id", policy_option_inclusion.getJSONObject(in).getString("product_id"));
                                map2.put("min_qty", policy_option_inclusion.getJSONObject(in).getString("min_qty"));
                                db.InsertTable(map2, "DiscountBonusPolicyOptionInclusionProduct");
                            }

                        }

                    }

                } else {
                    Log.e("ServiceHandler", "Couldn't get any data from the url");
                }
            } catch (Exception e) {
                Log.e("policy_tablex", e.getMessage());
            }

            return null;
        }

        @Override
        protected void onPostExecute(String file_url) {




            new AsyncProduct_Outlet_group().execute();


        }

    }

    class AsyncProduct_Outlet_group extends AsyncTask<String, String, String> {

        String response_Bonus_Policy;
        JSONArray Bonus_policy_outlet;

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            //loadingName.setText("Bonus_Policy Outlet Group Loading.......");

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


            new BonusTable().execute();


        }

    }

    //----------------------------------Bonus-----------------------------------------------
    class BonusTable extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();

			/*pDialog = new ProgressDialog(context);
			pDialog.setMessage("Please wait...");
			pDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
			pDialog.setIndeterminate(false);
			pDialog.setCancelable(false);
			pDialog.show();*/
        }

        @Override
        protected String doInBackground(String... args) {

            try {
                String url = URL.GetBounus;

                db.deleteAllRow("bonuses");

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

            pDialog.dismiss();
            Toast.makeText(ac, "Prices updated successfully!", Toast.LENGTH_LONG).show();

        }

    }


}
