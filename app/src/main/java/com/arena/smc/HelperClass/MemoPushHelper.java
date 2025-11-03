package com.arena.smc.HelperClass;

import android.annotation.SuppressLint;
import android.content.Context;
import android.database.Cursor;
import android.os.Looper;
import android.os.Message;
import android.util.Log;
import android.widget.Toast;

import com.arena.smc.sales.Constants;
import com.arena.smc.sales.DatabaseHandler;
import com.arena.smc.util.ParentActivity;
import com.google.gson.Gson;

import org.json.JSONArray;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Set;
import java.util.logging.Handler;
import java.util.logging.LogRecord;

/******
 **** Created By  TANVIR3488 AT 5/1/24 10:54 PM
 ******/


public class MemoPushHelper extends Helper {

    public MemoPushHelper(Context context) {
        super(context);
    }

    @SuppressLint("Range")
    public ArrayList Memos() {

       ArrayList<HashMap<String,String>> ItemListFromDB = new ArrayList<>();
       ArrayList<HashMap<String,String>> DEPOSITPUSH = new ArrayList<>();
       ArrayList<HashMap<String,String>> ItemListFromDBExpire = new ArrayList<>();
       ArrayList<HashMap<String,String>> VALUE = new ArrayList<>();
       ArrayList<HashMap<String,String>> CREDITCOLLECTIONPUSH = new ArrayList<>();
       ArrayList<HashMap<String,String>> INSTALLMENTPUSH = new ArrayList<>();

        Runtime.getRuntime().gc();

        Runtime.getRuntime().freeMemory();

        String MemosJsonValue2 = "", MemosJsonValue1 = "", MemosJsonValue = "";
        String MemosDetailsJsonValue2 = "", MemosDetailsJsonValue1 = "", MemosDetailsJsonValue = "";

        ArrayList jsonWhole = new ArrayList();

        // Log.e("SharePref In memo", "............." + getPreference("PushUnPushed"));

        if (getPreference("PushUnPushed").equalsIgnoreCase("NO PREFERENCE")) {
            db.excQuery("UPDATE memos SET isPushed=0 WHERE isPushed=1");
        }

        Cursor c10 = db.rawQuery("SELECT * FROM challan WHERE isAck=0 AND received_date!='null'");
        //  Log.e("MemoCount:", "............." + c10.getCount());
        // Log.e("countvalue", String.valueOf(c10.getCount()));

        if (c10.getCount() != 0) {
            Runtime.getRuntime().gc();
            Runtime.getRuntime().freeMemory();

            //  Log.e("countvalue1", String.valueOf(c10.getCount()));
            //System.exit(0);

        }

        c10.close();

        Log.e("loopexecute", "loop executed");
        Cursor c6 = db.rawQuery("SELECT * FROM memos WHERE isPushed=0 AND provided_bonus=0 AND market_id NOT LIKE 'MK%' AND outlet_id NOT LIKE 'O%'");
        Log.e("MemoCount:", "............." + c6.getCount());
        if (c6 != null) {
            if (c6.moveToFirst()) {
                do {
                   String memo_no = c6.getString(c6.getColumnIndex("memo_no"));
                    //String memo_date = c6.getString(c6.getColumnIndex("memo_date"));
//					String memo_date = c6.getString(c6.getColumnIndex("updated_at"));
                    String memo_date = c6.getString(c6.getColumnIndex("memo_date_time"));
                    String outlet_id = c6.getString(c6.getColumnIndex("outlet_id"));
                    String market_id = c6.getString(c6.getColumnIndex("market_id"));
                    String gross_value = roundTwoDecimals(c6.getDouble(c6.getColumnIndex("gross_value")));
                    String cash_received = roundTwoDecimals(c6.getDouble(c6.getColumnIndex("cash_received")));
                    String credit_amount = c6.getString(c6.getColumnIndex("credit_amount"));
                    String is_active = c6.getString(c6.getColumnIndex("is_active"));
                    String Latitude = "" + c6.getDouble(c6.getColumnIndex("Latitude"));
                    String Longitude = "" + c6.getDouble(c6.getColumnIndex("Longitude"));
                    String from_app = c6.getString(c6.getColumnIndex("from_app"));
                    String isDistibutor = c6.getString(c6.getColumnIndex("isDistibutor"));
                    String total_discount = c6.getString(c6.getColumnIndex("total_discount"));
                    String memoIsPushed = c6.getString(c6.getColumnIndex("memoSync"));
                    String start_time= c6.getString(c6.getColumnIndex(Constants.MEMO_START_TIME));
                    String end_time =c6.getString(c6.getColumnIndex(Constants.MEMO_END_TIME));
                    String memoType =c6.getString(c6.getColumnIndex("memoType"));
                    Cursor c7 = db.rawQuery("SELECT * FROM memo_details WHERE memo_no='" + memo_no + "'");
                    Log.e("Query","SELECT * FROM memo_details WHERE memo_no='" + memo_no + "' "+c7.getCount());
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
                                String bonus_product_id = c7.getString(c7.getColumnIndex("bonus_id"));
                                String isBonus = c7.getString(c7.getColumnIndex("is_bonus"));
                                String discount_type = c7.getString(c7.getColumnIndex("discount_type"));
                                String policy_type = c7.getString(c7.getColumnIndex("policy_type"));
                                String discount_amount = c7.getString(c7.getColumnIndex("discount_amount"));
                                String measurement_unit_id = c7.getString(c7.getColumnIndex("Unit_id"));
                                String policy_id = c7.getString(c7.getColumnIndex("policy_id"));
                                String virtual_product_id = c7.getString(c7.getColumnIndex("virtual_product_id"));
                                String price_id = c7.getString(c7.getColumnIndex("price_id"));// 21 April 2021
                                String combination_id = c7.getString(c7.getColumnIndex("combination_id"));// 21 April 2021
                                String target_policy = c7.getString(c7.getColumnIndex("target_policy"));// 21 April 2021
                                String selected_set = "";// 30 May 2021 , Added by Naser. for set selection
                                String provided_qty = "";// 30 May 2021 , Added by Naser. for set selection
                                if (c7.getString(c7.getColumnIndex("selected_set")) != null) {
                                    selected_set = c7.getString(c7.getColumnIndex("selected_set"));
                                }
                                if (c7.getString(c7.getColumnIndex("provided_qty")) != null) {
                                    provided_qty = c7.getString(c7.getColumnIndex("provided_qty"));
                                }
                                String vat = c7.getString(c7.getColumnIndex("vat"));// 21 April 2021
                                String bonus_qty = "0";
                                String bonus_inventory_id = "0";
                                product_price_id = "0";


                                HashMap<String, String> product_list_map = new HashMap<String, String>();
                                product_list_map.put("memo_id", memo_id);
                                product_list_map.put("product_id", product_id);
                                product_list_map.put("current_inventory_id", current_inventory_id);
                                product_list_map.put("product_type", product_type);
                                product_list_map.put("sales_qty", sales_qty);

                                if (price.equalsIgnoreCase(""))
                                    product_list_map.put("price", "0");
                                else
                                    product_list_map.put("price", price);


                                product_list_map.put("product_price_id", product_price_id);
                                product_list_map.put("virtual_product_id", virtual_product_id);
                                product_list_map.put("bonus_product_id", bonus_product_id);
                                product_list_map.put("measurement_unit_id", measurement_unit_id);
                                product_list_map.put("bonus_qty", bonus_qty);
                                product_list_map.put("bonus_inventory_id", bonus_inventory_id);
                                product_list_map.put("discount_type", discount_type);
                                product_list_map.put("discount_amount", discount_amount);
                                product_list_map.put("policy_type", policy_type);
                                product_list_map.put("policy_id", policy_id);
                                product_list_map.put("target_policy", target_policy);
                                product_list_map.put("price_id", price_id); // 21 April 2021
                                product_list_map.put("combination_id", combination_id);// 21 April 2021
                                product_list_map.put("vat", vat);// 21 April 2021
                                product_list_map.put("selected_set", selected_set);// 30 May 2021 , Added by Naser. for set selection
                                product_list_map.put("provided_qty", provided_qty);// 30 May 2021 , Added by Naser. for set selection


                                if ((price.trim().equalsIgnoreCase("") && isBonus.equalsIgnoreCase("1")) || (price.trim().equalsIgnoreCase("0.0") && isBonus.equalsIgnoreCase("1")) || (price.trim().equalsIgnoreCase("0") && isBonus.equalsIgnoreCase("1"))) {
                                    product_list_map.put("is_bonus", "0");
                                } else {

                                    product_list_map.put("is_bonus", "1");
                                }

                                if (isBonus.equalsIgnoreCase("3"))
                                    product_list_map.put("is_bonus", isBonus);

                                ItemListFromDB.add(product_list_map);

                            } while (c7.moveToNext());

                        }
                    }
                    Log.e("itemListFromDB", new Gson().toJson(ItemListFromDB));
                    ItemListFromDBExpire.clear();
                    Cursor c8 = db.rawQuery("SELECT * FROM memo_details_batch_exp WHERE memo_no='" + memo_no + "'");
                    if (c8 != null) {
                        if (c8.moveToFirst()) {
                            do {

                                 memo_no = c8.getString(c8.getColumnIndex("memo_no"));

                                Log.e("memo_no: ", memo_no);

                                String product_id = c8.getString(c8.getColumnIndex("product_id"));
                                String quantity = c8.getString(c8.getColumnIndex("quantity"));
                                String batch_no = c8.getString(c8.getColumnIndex("batch_no"));
                                String expire_date = c8.getString(c8.getColumnIndex("expire_date"));

                                HashMap<String, String> product_list_map = new HashMap<String, String>();
                                product_list_map.put("product_id", product_id);
                                product_list_map.put("quantity", quantity);
                                product_list_map.put("batch_no", batch_no);
                                product_list_map.put("expire_date", expire_date);
                                ItemListFromDBExpire.add(product_list_map);
                            }
                            while (c8.moveToNext());

                        }
                    }

                    VALUE.clear();
                    /* Pushing Deposit */
                    String tax_amount = "", tax_no = "", instrument_no = "", payment_id = "";
                    Cursor c9 = db.rawQuery("SELECT * FROM payments WHERE memo_no='" + memo_no + "'");

                    Log.e("diposit SIze", c9.getCount() + "");
                    if (c9 != null) {
                        if (c9.moveToFirst()) {
                            do {
                                HashMap<String, String> map = new HashMap<String, String>();
                                map.put("payment_temp_id", c9.getString(c9.getColumnIndex("payment_temp_id")));
                                map.put("outlet_id", c9.getString(c9.getColumnIndex("outlet_id")));
                                map.put("memo_no", c9.getString(c9.getColumnIndex("memo_no")));

                                Double memoValue = c9.getDouble(c9.getColumnIndex("memo_value"));
                                map.put("memo_value", roundTwoDecimals(memoValue));

                                Double dueAmount = c9.getDouble(c9.getColumnIndex("due_amount"));
                                map.put("credit_or_due", roundTwoDecimals(dueAmount));

                                Double paidAmount = c9.getDouble(c9.getColumnIndex("paid_amount"));
                                map.put("payment_amount", roundTwoDecimals(paidAmount));

                                String instType = c9.getString(c9.getColumnIndex("inst_type"));
                                map.put("inst_type", instType);

                                if (instType.equalsIgnoreCase("1")) {
                                    map.put("inst", "0");
                                } else {
                                    map.put("inst", c9.getString(c9.getColumnIndex("inst")));
                                }


                                String tax_amount2 = c9.getString(c9.getColumnIndex("tax_amount"));
                                Log.e("-tax_amount2---", "tax_amount2: " + tax_amount2);
                                if (tax_amount2 == null)
                                    map.put("tax_amount", tax_amount);
                                else
                                    map.put("tax_amount", tax_amount2);

                                String tax_no2 = c9.getString(c9.getColumnIndex("tax_no"));
                                if (tax_no2 == null)
                                    map.put("tax_no", tax_no);
                                else
                                    map.put("tax_no", tax_no2);

                                String instrument_no2 = c9.getString(c9.getColumnIndex("instrument_no"));
                                if (instrument_no2 == null)
                                    map.put("instrument_no", instrument_no);
                                else
                                    map.put("instrument_no", instrument_no2);

                                String payment_id2 = c9.getString(c9.getColumnIndex("payment_id"));
                                if (payment_id2 == null)
                                    map.put("payment_id", payment_id);
                                else
                                    map.put("payment_id", payment_id2);

                                map.put("inst_no", "");
                                map.put("bank_branch", c9.getString(c9.getColumnIndex("bank_branch_id")));
                                map.put("collect_date", c9.getString(c9.getColumnIndex("collect_date")));
                                map.put("memo_date", c9.getString(c9.getColumnIndex("memo_date")));
                                map.put("so_id", getPreference("SO"));
                                map.put("is_credit_collection", c9.getString(c9.getColumnIndex("is_credit_collection")));
                                VALUE.add(map);
                            }
                            while (c9.moveToNext());

                        }
                    }


                    CREDITCOLLECTIONPUSH.clear();
                    Cursor c15 = db.rawQuery("SELECT * FROM credit_collections WHERE memo_no='" + memo_no + "'");
                    if (c15 != null) {
                        if (c15.moveToFirst()) {
                            do {
                                HashMap<String, String> map = new HashMap<String, String>();
                                map.put("outlet_id", c15.getString(c15.getColumnIndex("outlet_id")));
                                map.put("date", c15.getString(c15.getColumnIndex("date")));
                                map.put("memo_no", c15.getString(c15.getColumnIndex("memo_no")));
                                // DecimalFormat myFormatter = new DecimalFormat("############");
                                Log.e("memo_Value", c15.getDouble(c15.getColumnIndex("memo_value")) + "  " + c15.getDouble(c15.getColumnIndex("memo_value")) + "due_amount" + c15.getDouble(c15.getColumnIndex("due_amount")) + "paid_amount" + c15.getDouble(c15.getColumnIndex("paid_amount")));
                                Log.e("memo_Value2", "" + c15.getDouble(c15.getColumnIndex("memo_value")));
                                map.put("memo_value", "" + c15.getDouble(c15.getColumnIndex("memo_value")));
                                map.put("collect_date", c15.getString(c15.getColumnIndex("collect_date")));
                                map.put("inst_type", c15.getString(c15.getColumnIndex("inst_type")));
                                map.put("due_amount", "" + c15.getDouble(c15.getColumnIndex("due_amount")));
                                map.put("paid_amount", "" + c15.getDouble(c15.getColumnIndex("paid_amount")));
                                map.put("so_id", getPreference("SO"));

                                CREDITCOLLECTIONPUSH.add(map);


                            } while (c15.moveToNext());
                        }
                    }

                    INSTALLMENTPUSH.clear();

                    String query = "SELECT * FROM instrument_no WHERE memo_no='" + memo_no + "'";
                    Cursor c22 = db.rawQuery(query);

                    int count2 = c22.getCount();

                    if (c22 != null) {
                        if (c22.moveToFirst()) {
                            do {
                                HashMap<String, String> map = new HashMap<String, String>();
                                map.put("id", c22.getString(c22.getColumnIndex("_id")));
                                map.put("so_id", getPreference("SO"));
                                map.put("instrument_no_id", c22.getString(c22.getColumnIndex("instrument_no_id")));
                                map.put("instrument_no_name", c22.getString(c22.getColumnIndex("instrument_no_name")));
                                map.put("memo_no", c22.getString(c22.getColumnIndex("memo_no")));
                                map.put("memo_value", c22.getDouble(c22.getColumnIndex("memo_value")) + "");
                                map.put("isUsed", c22.getString(c22.getColumnIndex("isUsed")));
                                map.put("payment", c22.getDouble(c22.getColumnIndex("payment")) + "");
                                map.put("payment_id", c22.getString(c22.getColumnIndex("payment_id")));
                                map.put("isPushed", c22.getString(c22.getColumnIndex("isPushed")));
                                map.put("updated_at", c22.getString(c22.getColumnIndex("updated_at")));

                                INSTALLMENTPUSH.add(map);
                                //Toast.makeText(this, ""+INSTALLMENTPUSH.size(), Toast.LENGTH_SHORT).show();

                            } while (c22.moveToNext());
                        }
                    }


                    DEPOSITPUSH.clear();

                    String query23 = "SELECT * FROM deposits WHERE memo_no='" + memo_no + "'";
                    Log.e("depositquery", query23);
                    Cursor c16 = db.rawQuery(query23);

                    if (c16 != null) {
                        if (c16.moveToFirst()) {
                            do {
                                HashMap<String, String> map = new HashMap<String, String>();
                                map.put("so_id", getPreference("SO"));
                                map.put("deposit_id", c16.getString(c16.getColumnIndex("deposit_id")));
                                map.put("type", c16.getString(c16.getColumnIndex("instrument_type_id")));
                                map.put("instrument_type", c16.getString(c16.getColumnIndex("inst_id")));
                                //map.put("instrument_type_id", c16.getString(c16.getColumnIndex("instrument_type_id")));
                                //map.put("inst_id", c16.getString(c16.getColumnIndex("inst_id")));
                                map.put("instrument_ref_no", c16.getString(c16.getColumnIndex("instrument_ref_no")));
                                map.put("slip_no", c16.getString(c16.getColumnIndex("deposit_slip_no")));
                                map.put("deposit_date", c16.getString(c16.getColumnIndex("deposit_date")));
                                map.put("week_id", c16.getString(c16.getColumnIndex("sales_week_id")));

                                Double depositAmount = c16.getDouble(c16.getColumnIndex("deposit_amount"));
                                map.put("deposit_amount", roundTwoDecimals(depositAmount));

                                map.put("bank_banch_id", c16.getString(c16.getColumnIndex("bank_banch_id")));
                                map.put("memo_id", c16.getString(c16.getColumnIndex("memo_no")));
                                map.put("post_deposit_id", c16.getString(c16.getColumnIndex("post_deposit_id")));
                                map.put("payment_id", c16.getString(c16.getColumnIndex("payment_id")));
                                DEPOSITPUSH.add(map);


                            } while (c16.moveToNext());
                        }
                    }

                    MemosJsonValue = memos_Json(getMacNumber(), memo_no, memo_date, getSo(), outlet_id, market_id, getTerotoryID(), gross_value, cash_received, Latitude, Longitude, from_app, isDistibutor, ItemListFromDB, ItemListFromDBExpire, VALUE, CREDITCOLLECTIONPUSH, INSTALLMENTPUSH, DEPOSITPUSH, db, total_discount,start_time,end_time,memoIsPushed,memoType);
                    jsonWhole.add(MemosJsonValue);
                    ItemListFromDB.clear();
                } while (c6.moveToNext());
            }
        }

        Log.e("jsonWhole", ": " + jsonWhole.toString());

        return jsonWhole;
    }

    public String memos_Json(String mac, String memo_no, String memo_date, String sales_person_id, String outlet_id, String market_id, String territory_id, String gross_value, String cash_recieved, String latitude, String longitude, String from_app, String isDistibutor, ArrayList<HashMap<String,
            String>> arraylistContent,
                             ArrayList<HashMap<String, String>> arraylistContentExpire,
                             ArrayList<HashMap<String, String>> arraylistPayment, ArrayList<HashMap<String,
            String>> arraylistCollection, ArrayList<HashMap<String, String>> arraylistInstrument,
                             ArrayList<HashMap<String, String>> arraylistDeposit, DatabaseHandler db,
                             String total_discount,String start_time ,String endTime,String memoIsPushed,String memoType) {

        try {
            String Json = "";
            JSONArray ParentArray = new JSONArray();
            JSONArray ChildArray = new JSONArray();
            JSONArray ChildArray1 = new JSONArray();
            JSONArray ChildArrayExpire = new JSONArray();
            JSONArray ChildArrayCreditCollection = new JSONArray();
            JSONArray ChildArrayInstallment = new JSONArray();
            JSONArray ChildArrayDeposit = new JSONArray();
            JSONArray ChildArrayIMEI = new JSONArray();
            JSONObject ob111 = new JSONObject();
            JSONObject ob1222 = new JSONObject();
            JSONObject ob1IMEI = new JSONObject();

            JSONObject ob = new JSONObject();
//          ob.put("bill",TempData.Total);
            ob.put("memo_no", memo_no);
            //ob.put("memo_date", memo_date);
            /*change Rabbi vai at 12-05-2024*/
            if (memoIsPushed.equals("1")){
                ob.put("memo_date", memo_date);
                ob.put("isPrevious","0");
            }else {

               String currentdatetime = ParentActivity.getCurrentDateTime24();
               String cdate = ParentActivity.getCurrentDate();

                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
                try {
                    String memoDateIn = memo_date.substring(0,10);
                    Date currentDateParsed = sdf.parse(cdate);
                    Date memoDateParsed = sdf.parse(memoDateIn);
                    if (currentDateParsed.after(memoDateParsed)) {
                        ob.put("memo_date", currentdatetime);
                        ob.put("isPrevious","1");
                    } else {
                        ob.put("memo_date", memo_date);
                        ob.put("isPrevious","0");
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }


            }
            ob.put("sales_person_id", sales_person_id);
            ob.put("outlet_id", outlet_id);
            ob.put("market_id", market_id);
            ob.put("territory_id", territory_id);
            ob.put("Child_Territory_Id", getPreference("Child_Territory_Id"));
            ob.put("gross_value", gross_value);
            ob.put("cash_recieved", cash_recieved);
            ob.put("latitude", latitude);
            ob.put("longitude", longitude);
            ob.put("from_app", from_app);
            ob.put("isDistibutor", isDistibutor);
            ob.put("total_discount", total_discount);
            ob.put(Constants.MEMO_START_TIME, start_time);
            ob.put(Constants.MEMO_END_TIME, endTime);
            ob.put("store_id", getStoreID());
            ob.put("memo_type", memoType); // 17 Aug 2025, Added by Mostafizur. for memo type cash or credit

            Log.e("MEMO SIZE:", "" + arraylistContent.size());
            Log.e("itemListFromDB", new Gson().toJson(arraylistContent));
            //Set<String> seenJsonKeys = new HashSet<>();
            for (int i = 0; i < arraylistContent.size(); i++) {
                HashMap<String, String> map = arraylistContent.get(i);
//                String uniqueKey = map.get("product_id") + "_" + map.get("price");
//                if (seenJsonKeys.contains(uniqueKey)) {
//                    Log.w("DuplicateSkipped", "Duplicate JSON skipped for: " + uniqueKey);
//                    continue;
//                }
//                seenJsonKeys.add(uniqueKey); // mark as added
//                Log.d("uniqueKey",uniqueKey);
                JSONObject ob1 = new JSONObject();
                ob1.put("product_id", map.get("product_id"));
                Log.e("", "product_id: " + map.get("product_id"));
//	        	           ob1.put("current_inventory_id",  map.get("current_inventory_id"));
                ob1.put("current_inventory_id", "");
                ob1.put("product_type", map.get("product_type"));
                if (map.get("measurement_unit_id") == null || map.get("measurement_unit_id").equalsIgnoreCase("null") || map.get("measurement_unit_id").equalsIgnoreCase("")) {
                    ob1.put("measurement_unit_id", 0);
                    ob1.put("sales_qty_in_dispencer", map.get("sales_qty"));
                } else {
                    ob1.put("measurement_unit_id", map.get("measurement_unit_id"));
                    ob1.put("sales_qty_in_dispencer", ConvertToDispencer(map.get("product_id"), map.get("sales_qty"), map.get("measurement_unit_id"), db) + "");

                }


                ob1.put("sales_qty", map.get("sales_qty"));

                if (map.get("price").equalsIgnoreCase(""))
                    ob1.put("price", "0");
                else
                    ob1.put("price", map.get("price"));

                ob1.put("product_price_id", map.get("product_price_id"));
                ob1.put("bonus_qty", map.get("bonus_qty"));
                ob1.put("virtual_product_id", map.get("virtual_product_id"));
                ob1.put("is_bonus", map.get("is_bonus"));
                ob1.put("bonus_product_id", map.get("bonus_product_id"));
                ob1.put("bonus_inventory_id", map.get("bonus_inventory_id"));
                ob1.put("policy_type", map.get("policy_type"));
                ob1.put("policy_id", map.get("policy_id"));
                ob1.put("target_policy", map.get("target_policy"));
                ob1.put("vat", map.get("vat"));// 21 April , 2021
                ob1.put("price_id", map.get("price_id"));// 21 April , 2021
                ob1.put("combination_id", map.get("combination_id"));// 21 April , 2021

                Log.e("discount_type", map.get("discount_type") + "tanvir");
                if (map.get("discount_type") == null)
                    ob1.put("discount_type", "");
                else
                    ob1.put("discount_type", map.get("discount_type"));

                if (map.get("discount_amount") == null)
                    ob1.put("discount_amount", "0");
                else
                    ob1.put("discount_amount", map.get("discount_amount"));

                if (map.get("selected_set") == null)
                    ob1.put("selected_set", "");
                else
                    ob1.put("selected_set", map.get("selected_set"));

                if (map.get("provided_qty") == null)
                    ob1.put("provided_qty", "");
                else
                    ob1.put("provided_qty", map.get("provided_qty"));

                ChildArray.put(ob1);
            }


            for (int i = 0; i < arraylistPayment.size(); i++) {
                HashMap<String, String> map = arraylistPayment.get(i);
                JSONObject ob2 = new JSONObject();
                ob2.put("payment_temp_id", map.get("payment_temp_id"));
                ob2.put("outlet_id", map.get("outlet_id"));
                ob2.put("memo_no", map.get("memo_no"));
                ob2.put("memo_value", map.get("memo_value"));
                ob2.put("credit_or_due", map.get("credit_or_due"));
                ob2.put("payment_amount", map.get("payment_amount"));
                ob2.put("inst_type_id", map.get("inst"));
                ob2.put("type", map.get("inst_type"));

                ob2.put("tax_amount", map.get("tax_amount"));
                ob2.put("tax_no", map.get("tax_no"));

                ob2.put("instrument_no", map.get("instrument_no"));
                ob2.put("payment_id", map.get("payment_id"));

                ob2.put("inst_no", map.get("inst_no"));
                ob2.put("bank_branch_id", map.get("bank_branch"));
                ob2.put("collect_date", map.get("collect_date"));
                ob2.put("memo_date", map.get("memo_date"));
                ob2.put("so_id", map.get("so_id"));
                ob2.put("is_credit_collection", map.get("is_credit_collection"));
                ChildArray1.put(ob2);

            }

            Log.e("MEMO Expire SIZE:", "" + arraylistContentExpire.size());
            for (int i = 0; i < arraylistContentExpire.size(); i++) {
                HashMap<String, String> map = arraylistContentExpire.get(i);
                JSONObject ob1 = new JSONObject();
                ob1.put("product_id", map.get("product_id"));
                Log.e("", "product_id: " + map.get("product_id"));
                ob1.put("quantity", map.get("quantity"));
                ob1.put("batch_no", map.get("batch_no"));
                ob1.put("expire_date", map.get("expire_date"));
                ChildArrayExpire.put(ob1);
            }

            for (int i = 0; i < arraylistCollection.size(); i++) {
                HashMap<String, String> map = arraylistCollection.get(i);
                JSONObject ob13 = new JSONObject();
                ob13.put("outlet_id", map.get("outlet_id"));
                ob13.put("date", map.get("date"));
                ob13.put("memo_no", map.get("memo_no"));
                Log.e("memo_value2", map.get("memo_value"));
                ob13.put("memo_value", map.get("memo_value"));
                ob13.put("collect_date", map.get("collect_date"));
                ob13.put("inst_type", map.get("inst_type"));
                ob13.put("due_amount", map.get("due_amount"));
                ob13.put("paid_amount", map.get("paid_amount"));
                ob13.put("so_id", map.get("so_id"));
                ChildArrayCreditCollection.put(ob13);
            }

            for (int i = 0; i < arraylistInstrument.size(); i++) {
                HashMap<String, String> map = arraylistInstrument.get(i);
                JSONObject ob12 = new JSONObject();
                ob12.put("so_id", map.get("so_id"));
                ob12.put("id", map.get("id"));
                ob12.put("instrument_no_id", map.get("instrument_no_id"));
                ob12.put("instrument_no_name", map.get("instrument_no_name"));
                ob12.put("memo_no", map.get("memo_no"));
                ob12.put("memo_value", map.get("memo_value"));
                ob12.put("isUsed", map.get("isUsed"));
                ob12.put("payment", map.get("payment"));
                ob12.put("payment_id", map.get("payment_id"));
                ob12.put("isPushed", map.get("isPushed"));
                ob12.put("updated_at", map.get("updated_at"));
                ChildArrayInstallment.put(ob12);
                Log.e("inst_list", ChildArrayInstallment.toString());
            }

            for (int i = 0; i < arraylistDeposit.size(); i++) {
                HashMap<String, String> map = arraylistDeposit.get(i);
                JSONObject ob14 = new JSONObject();
                ob14.put("so_id", map.get("so_id"));
                ob14.put("deposit_id", map.get("deposit_id"));
                ob14.put("type", map.get("type"));
                ob14.put("instrument_type", map.get("instrument_type"));
                ob14.put("instrument_ref_no", map.get("instrument_ref_no"));
                ob14.put("slip_no", map.get("slip_no"));
                ob14.put("deposit_date", map.get("deposit_date"));
                ob14.put("week_id", map.get("week_id"));
                ob14.put("deposit_amount", map.get("deposit_amount"));
                ob14.put("bank_branch_id", map.get("bank_banch_id"));
                ob14.put("memo_id", map.get("memo_id"));
                ob14.put("post_deposit_id", map.get("post_deposit_id"));
                ob14.put("payment_id", map.get("payment_id"));
                ChildArrayDeposit.put(ob14);
                Log.e("arrayjson", ChildArrayDeposit.toString());
            }

            //ob1IMEI.put("mac",mac);
            //ChildArrayIMEI.put(ob1IMEI);

            ob.put("mac", mac);
            ob.put("so_id", sales_person_id);
            ob.put("memo_details", ChildArray);
            ob.put("payment_list", ChildArray1);
            ob.put("memo_details_batch_expire_date", ChildArrayExpire);
            ob.put("credit_collection", ChildArrayCreditCollection);
            ob.put("intrument_value", ChildArrayInstallment);
            ob.put("deposit_value", ChildArrayDeposit);
            ob1222.put("memo_list", ob);
            Log.e("Memo_Json", ob1222.toString());
            return ob1222.toString();


        } catch (Exception e) {
            Log.e("error", e.getMessage());
            e.printStackTrace();
        } finally {
            Runtime.getRuntime().gc();
        }

        return "NO RESPONSE";
    }

    private String ConvertToDispencer(String product_id, String quantity, String measurement_unit_id, DatabaseHandler db) {


        try {
            if (measurement_unit_id == null || measurement_unit_id.equalsIgnoreCase("null")) {
                return quantity;
            }
            Double quantityd = Double.parseDouble(quantity);
            Double measurement_unit_idd = Double.parseDouble(measurement_unit_id);

            if (measurement_unit_idd == 7) {
                return quantity;
            } else {

                Cursor cursor = db.rawQuery("select qty_in_base from unit_details where product_id='" + product_id + "' and measurement_unit_id ='" + measurement_unit_id + "'");

                cursor.moveToFirst();

                if (cursor.getCount() > 0 && cursor != null) {

                    quantityd = quantityd * cursor.getDouble(0);

                    Cursor cursor1 = db.rawQuery("select qty_in_base from unit_details where product_id='" + product_id + "' and measurement_unit_id ='" + getsaleUnit(product_id) + "'");

                    cursor1.moveToFirst();

                    if (cursor1.getCount() > 0 && cursor1 != null) {

                        quantityd = quantityd / cursor1.getDouble(0);
                    }

                } else {
                    Cursor cursor1 = db.rawQuery("select qty_in_base from unit_details where product_id='" + product_id + "' and measurement_unit_id ='" + getsaleUnit(product_id) + "'");

                    cursor1.moveToFirst();

                    if (cursor1.getCount() > 0 && cursor1 != null) {

                        quantityd = quantityd / cursor1.getDouble(0);
                        quantityd = Double.parseDouble(ParentActivity.SpecialroundTwoDecimals(quantityd + ""));
                        Log.e("quantityd/", quantityd + "");
                    }
                    cursor1.close();
                }

                cursor.close();

                return quantityd + "";

            }
        } finally {
            Runtime.getRuntime().gc();
        }
    }

    public void processMemo(String responseMemos) {
        try {

            if (responseMemos != null) {

                Log.e("responseMemosvalues_", responseMemos+new JSONObject(responseMemos).getJSONObject("memo").getString("message"));

                if (Looper.myLooper() == null)
                {
                    Looper.prepare();
                }
                Toast.makeText(getContext(),new JSONObject(responseMemos).getJSONObject("memo").getString("message"),Toast.LENGTH_LONG).show();
                JSONObject jsonMemo = new JSONObject(responseMemos);
                JSONObject jsonObjMemo = jsonMemo.getJSONObject("memo");
                JSONObject jsonObjDepositt = jsonObjMemo.getJSONObject("deposit_value");
                JSONObject jsonObjInstruement = jsonObjMemo.getJSONObject("intrument_value");
                JSONObject jsonObCreditCollection = jsonObjMemo.getJSONObject("credit_collection");
                JSONObject responsPayment = jsonObjMemo.getJSONObject("payments");

                if (jsonObjMemo.has("update_memo")) {

                    JSONObject data = jsonObjMemo.getJSONObject("update_memo").getJSONObject("Memo");
                    JSONArray memodetails = data.getJSONArray("memo_details");



                    String memo_no = data.getString("memo_no");

                    db.excQuery("delete from memos where memo_no="+memo_no);
                    db.excQuery("delete from memo_details where memo_no="+memo_no);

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
                    String total_discount = "";
                    if (data.has("total_discount")) ;
                    total_discount = data.getString("total_discount");


                    if (!db.GetMemoNO_FromApp(memo_no).equalsIgnoreCase(memo_no)) {
                        HashMap<String, String> map = new HashMap<String, String>();
//									map.put("_id", id);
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
                        map.put("for_memo_delete", "1");
                        map.put("editable", "0");
                        map.put("isPushed", "1");
                        map.put("isDistibutor", isDist);
                        map.put("total_discount", total_discount);
                        map.put("updated_at", updated_at);
                        map.put("memoSync", "1");
                        db.InsertTable(map, "memos");


                        for (int j = 0; j < memodetails.length(); j++) {
                            JSONObject D = memodetails.getJSONObject(j);

//										String iD = D.getString("id");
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
                            String isBonus = D.getString("is_bonus");
                            String vat = D.getString("vat");
                            String discount_type = "", policy_type = "", discount_amount = "", Unit_id = "", policy_id = "", selected_set = "", provided_qty
                                    = "";
                            ;
                            if (D.has("discount_type"))
                                discount_type = D.getString("discount_type");
                            if (D.has("measurement_unit_id"))
                                Unit_id = D.getString("measurement_unit_id");
                            if (D.has("policy_type"))
                                policy_type = D.getString("policy_type");
                            if (D.has("discount_amount"))
                                discount_amount = D.getString("discount_amount");
                            if (D.has("policy_id"))
                                policy_id = D.getString("policy_id");
                            if (D.has("selected_set"))
                                selected_set = D.getString("selected_set");
                            if (D.has("provided_qty"))
                                provided_qty = D.getString("provided_qty");
//										Log.e("----iD---", iD);
										/*Log.e("----memo_id---", memo_id);
										Log.e("----product_id---", product_id);
										Log.e("measurement_unit_id: ", measurement_unit_id);
										Log.e("----sales_qty---", sales_qty);
										Log.e("----price---", price);
										Log.e("----product_price_id---", product_price_id);
										Log.e("----bonus_qty---", bonus_qty);
										Log.e("----offer_id---", offer_id);
										Log.e("----bonus_product_id---", bonus_product_id);
										Log.e("----current_inventory_id---", current_inventory_id);
										Log.e("----bonus_inventory_id---", bonus_inventory_id);
										Log.e("----product_type_id---", product_type_id);*/

                            String is_bonus = "";
                            if (price.equalsIgnoreCase(".00") && isBonus.equalsIgnoreCase("0"))
                                is_bonus = "1";
                            else
                                is_bonus = "0";

                            if (D.getString("is_bonus").equalsIgnoreCase("3")) {
                                is_bonus = "3";
                            }

                            HashMap<String, String> map1 = new HashMap<String, String>();
//										map1.put("_id", iD);
                            map1.put("memo_no", memo_no);
                            map1.put("current_inventory_id", current_inventory_id);
                            map1.put("product_id", product_id);
                            map1.put("product_type", product_type_id);
                            map1.put("quantity", sales_qty);
                            map1.put("price", price);
                            map1.put("bonus_id", "");
                            map1.put("memo_date", memo_date);
                            map1.put("vat", vat);
                            map1.put("is_bonus", is_bonus);
                            map1.put("discount_type", discount_type);
                            map1.put("policy_type", policy_type);
                            map1.put("Unit_id", Unit_id);
                            map1.put("policy_id", policy_id);
                            map1.put("discount_amount", discount_amount);
                            map1.put("updated_at", updated_at);
                            map1.put("selected_set", selected_set);
                            map1.put("provided_qty", provided_qty);
                            db.InsertTable(map1, "memo_details");


                        }


                    }


                }

                if (responsPayment.has("replaced_relation")) {

                    JSONArray jsonObjRelation = responsPayment.getJSONArray("replaced_relation");

                    Log.e("Length:", "" + jsonObjRelation.length());

                    for (int j = 0; j < jsonObjRelation.length(); j++) {
                        JSONObject c = jsonObjRelation.getJSONObject(j);
                        String newID = c.getString("new_id");
                        String previous_id = c.getString("previous_id");

                        Log.e("newID", newID);
                        Log.e("previous_id", previous_id);
                        db.update_table_with_id("payments", "payment_temp_id", newID, previous_id);
                        HashMap<String, String> mapPayments = new HashMap<String, String>();
                        mapPayments.put("is_pushed", "1");
                        db.UpdateTable(mapPayments, "payments", "payment_temp_id", newID);
                    }

                }

                Log.e("STATUS", jsonObjMemo.getString("status"));
                Log.e("memo_no", jsonObjMemo.getString("memo_no"));

                if (jsonObjDepositt.has("replaced_relation")) {
                    JSONArray jsonObjRelation1 = jsonObjDepositt.getJSONArray("replaced_relation");

                    Log.e("Length:", "" + jsonObjRelation1.length());

                    for (int k = 0; k < jsonObjRelation1.length(); k++) {

                        JSONObject c = jsonObjRelation1.getJSONObject(k);
                        String newID = c.getString("new_id");
                        String previous_id = c.getString("previous_id");

                        Log.e("newID", newID);
                        Log.e("previous_id", previous_id);
                        db.update_table_with_id("deposits", "deposit_id", newID, previous_id);
                        HashMap<String, String> mapDeposit = new HashMap<String, String>();
                        mapDeposit.put("isPushed", "1");
                        db.UpdateTable(mapDeposit, "deposits", "deposit_id", newID);
                    }
                }

                Log.e("memo_no", jsonObjMemo.getString("memo_no") + " status " + jsonObjMemo.getString("status"));
                if (jsonObjMemo.getString("status").equalsIgnoreCase("1")) {
                    //IMPEMENT IN NEXT VERSION
                    //String queryMemoUpdte="UPDATE memos SET isPushed=1 WHERE isPushed=0 AND memo_no='"+memo_no+"'";
                    /*change by rabbi vai at 12-5-2024*/
                   // String queryMemoUpdte = "UPDATE memos SET isPushed=1,editable=0, for_memo_delete = 1 WHERE isPushed=0 and memo_no='" + jsonObjMemo.getString("memo_no") + "'";
                   String webStatus=jsonObjMemo.getString("webstatus");
                    String queryMemoUpdte;
                    if (webStatus.equalsIgnoreCase("1")){
                        queryMemoUpdte = "UPDATE memos SET isPushed=1, editable=0, for_memo_delete=1, memo_date='" + ParentActivity.getCurrentDate() + "',memo_date_time='" + ParentActivity.getCurrentDateTime24() + "' WHERE isPushed=0 and memo_no='" + jsonObjMemo.getString("memo_no") + "'";
                    }else {
                        queryMemoUpdte = "UPDATE memos SET isPushed=1, editable=0, for_memo_delete=1 WHERE isPushed=0 and memo_no='" + jsonObjMemo.getString("memo_no") + "'";
                    }
                    Log.e("queryMemoUpdate1", queryMemoUpdte);
                    db.excQuery(queryMemoUpdte);
                }

                if (jsonObjInstruement.getString("status").equalsIgnoreCase("1")) {
                    //IMPEMENT IN NEXT VERSION-----------------------------------------------------------------------
                    String queryMemoUpdte = "UPDATE instrument_no SET isPushed=1 WHERE isPushed=0 and memo_no='" + jsonObjMemo.getString("memo_no") + "'";
                    db.excQuery(queryMemoUpdte);
                    //Log.e("queryMemoUpdte", queryMemoUpdte);
                    //db.excQuery(queryMemoUpdte);
                }

                if (jsonObCreditCollection.getString("status").equalsIgnoreCase("1")) {
                    //IMPEMENT IN NEXT VERSION-----------------------------------------------------------------------
                    //String queryMemoUpdte="UPDATE memos SET isPushed=1 WHERE isPushed=0 AND memo_no='"+memo_no+"'";
                    String UpdateQuery = "UPDATE credit_collections SET isPushed=1 WHERE isPushed=0 and memo_no='" + jsonObjMemo.getString("memo_no") + "'";
                    db.excQuery(UpdateQuery);
                    // db.excQuery(UpdateQuery);
                }

            } else {
                Log.e("ServiceHandler", "Couldn't get any data from the url");
            }


        } catch (Exception e) {
            e.printStackTrace();
            /*Toast.makeText(getApplicationContext(), Constants.SERVER_MESSAGE, 1000).show();*/
        }
    }
}
