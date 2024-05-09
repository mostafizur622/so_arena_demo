package com.arena.smc.util;

import com.arena.smc.HelperClass.BonusTargetHelper;
import com.arena.smc.sales.Constants;
import com.arena.smc.sales.DatabaseHandler;
import com.arena.smc.sales.MemoDetails;

import android.content.Context;
import android.database.Cursor;
import android.util.Log;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;

public class EditMemoDatabaseHelper {
    DatabaseHandler db;
    BonusTargetHelper bonusTargetHelper;

    public void UpdateVan(Context context, String SelectedMemoID) {

        db = new DatabaseHandler(context);
        bonusTargetHelper = new BonusTargetHelper(context);
        String query = "SELECT product_id,current_inventory_id,quantity,Unit_id,virtual_product_id,policy_id FROM memo_details WHERE memo_no='" + SelectedMemoID + "'";
        Log.e("Memos Query:", query);
        Cursor cursor = db.rawQuery(query);
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                do {

                    String productID = MemoDetails.swapProductID(cursor.getString(0),cursor.getString(4));
                    String currentInventoryID = cursor.getString(1);
                    double SalesQty = Double.parseDouble(ConvertToDispencer(productID, cursor.getString(2), cursor.getString(3)));


                    double vanStockQty = 0;
                    Log.e("SalesQty", "SalesQty: " + SalesQty);

                    CheckAndUpdateTarget(cursor.getString(5),SalesQty+"");
                    String queryFirstRow = "SELECT  * FROM van_stocks WHERE product_id='" + productID + "' LIMIT 1";
                    Log.e("queryFirstRow", queryFirstRow);
                    Cursor c = db.rawQuery(queryFirstRow);
                    Log.e("Count", "...." + c.getCount());
                    if (c != null) {
                        if (c.moveToFirst()) {
                            do {
                                Log.e("PRODUCT ID", productID);
                                Log.e("PRIMARY ID", c.getString(0));
                                Log.e("vanStockQty", "vanStockQty: " + c.getString(c.getColumnIndex("quantity")));
                                Log.e("SalesQty", "SalesQty: " + SalesQty);
                                vanStockQty = Double.parseDouble(c.getString(c.getColumnIndex("quantity")));
                                double netAmount = vanStockQty + SalesQty;
                                String updateQuery = "UPDATE van_stocks SET quantity= '" + netAmount + "' WHERE _id='" + c.getString(0) + "'";
                                Log.e("UPDATE QUERY", updateQuery);
                                db.excQuery(updateQuery);
                            } while (c.moveToNext());
                        }
                    }


                    //  LoginActivity.myDB.execSQL("UPDATE product_for_add_vehicle_table SET product_quantity= product_quantity+ '"+SalesQty+"' WHERE product_id= '"+productID+"' AND current_invertory_id='"+currentInventoryID+"'");


                } while (cursor.moveToNext());
            }
        }

        deleteMemo(context);
    }


    private void CheckAndUpdateTarget(String policy_id,String qty) {

//
//        for (String product_id : bonusTargetHelper.getProduct_id_with_policy(policy_id)) {
//            String qunatity = qty;
//            if (Double.parseDouble(qunatity)>0)
//                bonusTargetHelper.decrementAchiveQuantity(policy_id,product_id,qunatity);
//        }


    }

    private String ConvertToDispencer(String product_id, String quantity, String measurement_unit_id) {

        Double measurement_unit_idd = 0.0;
        Double quantityd = 0.0;
        try {

            quantityd = Double.parseDouble(quantity);

            measurement_unit_idd = Double.parseDouble(measurement_unit_id);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Log.e("ConvertToDispencer", product_id + " " + quantity + " " + measurement_unit_id);


        if (measurement_unit_idd == 7) {
            return quantity;
        } else {

            Cursor cursor = db.rawQuery("select qty_in_base from unit_details where product_id='" + product_id + "' and measurement_unit_id ='" + measurement_unit_id + "'");

            cursor.moveToFirst();

            if (cursor.getCount() > 0 && cursor != null) {

                quantityd = quantityd * cursor.getDouble(0);

                Cursor cursor1 = db.rawQuery("select qty_in_base from unit_details where product_id='" + product_id + "' and measurement_unit_id ='"+getsaleUnit(product_id)+"'");

                cursor1.moveToFirst();

                if (cursor1.getCount() > 0 && cursor1 != null) {

                    quantityd = quantityd / cursor1.getDouble(0);
                }

            } else {

                Cursor cursor1 = db.rawQuery("select qty_in_base from unit_details where product_id='" + product_id + "' and measurement_unit_id ='"+getsaleUnit(product_id)+"'");

                cursor1.moveToFirst();

                if (cursor1.getCount() > 0 && cursor1 != null) {

                    quantityd = quantityd / cursor1.getDouble(0);
//						quantityd = Double.parseDouble(ParentActivity.SpecialroundTwoDecimals(quantityd + ""));
                    Log.e("quantityd/", quantityd + "");

                }
                cursor1.close();
            }

            cursor.close();

            Log.e("ConvertToDispencer", product_id + " " + quantityd + " " + measurement_unit_id);
            quantityd = Double.parseDouble(ParentActivity.SpecialroundTwoDecimals(quantityd + ""));
            return quantityd + "";

        }


    }


/*
    private String ConvertToDispencer(String product_id, String quantity, String measurement_unit_id) {
        if (measurement_unit_id == null || measurement_unit_id.equalsIgnoreCase("null")) {
            return quantity;
        }
        Double quantityd = Double.parseDouble(quantity);
        Double measurement_unit_idd = null;

        measurement_unit_idd = Double.parseDouble(measurement_unit_id);

        if (measurement_unit_idd == 7) {
            return quantity;
        } else {

            Cursor cursor = db.rawQuery("select qty_in_base from unit_details where product_id='" + product_id + "' and measurement_unit_id ='" + measurement_unit_id + "'");

            cursor.moveToFirst();

            if (cursor.getCount() > 0 && cursor != null) {

                quantityd = quantityd * cursor.getDouble(0);

                Cursor cursor1 = db.rawQuery("select qty_in_base from unit_details where product_id='" + product_id + "' and measurement_unit_id ='"+getsaleUnit(product_id)+"'");

                cursor1.moveToFirst();

                if (cursor1.getCount() > 0 && cursor1 != null) {

                    quantityd = quantityd / cursor1.getDouble(0);
                }

            } else {

                Cursor cursor1 = db.rawQuery("select qty_in_base from unit_details where product_id='" + product_id + "' and measurement_unit_id ='"+getsaleUnit(product_id)+"'");

                cursor1.moveToFirst();

                if (cursor1.getCount() > 0 && cursor1 != null) {

                    quantityd = quantityd / cursor1.getDouble(0);
                    quantityd = Double.parseDouble(ParentActivity.SpecialroundTwoDecimals(quantityd + ""));
                    Log.e("quantityd/", quantityd + "");
                }
                cursor1.close();
            }

            return quantityd + "";

        }


    }
*/


    private String getsaleUnit(String product_id) {

        Cursor c = db.rawQuery("select sale_unit_id from products where  product_id='" + product_id + "'");
        c.moveToFirst();
        if (c != null && c.getCount() > 0) {

            return c.getString(0);

        }else
            return "7";

    }
    private void deleteMemo(Context context) {
        double paidAmount = 0.00;
        String PayQuery = "SELECT paid_amount, inst_type FROM payments where memo_no='" + TempData.SelectedMemoID + "' and inst_type='1'";

        Cursor c10 = db.rawQuery(PayQuery);
        Log.e("paidCheckc10", c10.getCount() + "c10");

        if (c10 != null) {
            if (c10.moveToFirst()) {
                do {


                    paidAmount = c10.getDouble(0);
                    Log.e("tanvir",paidAmount+" ");

                } while (c10.moveToNext());
            }
        }


        double depositBalance = 0.0;
        String DepositQuery = "SELECT deposit_balance_amount FROM deposit_balance";
        if (paidAmount<=0)
        paidAmount = paidAmount + getmemoCashRecived();
        Log.e("tanvir",paidAmount+" , "+getmemoCashRecived());
        Cursor c11 = db.rawQuery(DepositQuery);
        Log.e("paidCheckDepositQuery", c11.getCount() + "c10");
        if (c11 != null) {
            if (c11.moveToFirst()) {
                do {
                    depositBalance = c11.getDouble(0);

                } while (c11.moveToNext());
            }
        }

        Log.e("paidCheck", depositBalance + "---TempData.cash_received---" + paidAmount);
        double depositBalance_edit = depositBalance - paidAmount;

        String UpdateDepositBalanceQuery = "UPDATE deposit_balance SET deposit_balance_amount=" + depositBalance_edit + " WHERE _id=1";
        Log.e("paidCheck3", "-UpdateDepositBalanceQuery-" + UpdateDepositBalanceQuery);
        db.excQuery(UpdateDepositBalanceQuery);


//	   String selectquery=	"SELECT _id FROM  memos WHERE memo_no='"+TempData.SelectedMemoID+"' AND isPushed=0";
        String selectquery = "SELECT * FROM  memos WHERE memo_no='" + TempData.SelectedMemoID + "'";
        Cursor c = db.rawQuery(selectquery);
        c.moveToFirst();
        if (c != null && c.getCount() > 0) {


            HashMap<String, String> map = new HashMap<>();

            map.put("memo_no", c.getString(c.getColumnIndex("memo_no")));
            map.put("memo_date", c.getString(c.getColumnIndex("memo_date")));
            map.put("memo_date_time", c.getString(c.getColumnIndex("memo_date_time")));
            map.put("sales_person_id", c.getString(c.getColumnIndex("sales_person_id")));
            map.put("sales_to", c.getString(c.getColumnIndex("sales_to")));
            map.put("outlet_id", c.getString(c.getColumnIndex("outlet_id")));
            map.put("temp_id", gettempId(c.getString(c.getColumnIndex("sales_to"))));
            map.put("market_id", c.getString(c.getColumnIndex("market_id")));
            map.put("teritory_id", c.getString(c.getColumnIndex("teritory_id")));
            map.put("gross_value", c.getString(c.getColumnIndex("gross_value")));
            map.put("cash_received", c.getString(c.getColumnIndex("cash_received")));
            map.put("credit_amount", c.getString(c.getColumnIndex("credit_amount")));
            map.put("is_active", c.getString(c.getColumnIndex("is_active")));
            map.put("Latitude", c.getString(c.getColumnIndex("Latitude")));
            map.put("Longitude", c.getString(c.getColumnIndex("Longitude")));
            map.put("from_app", c.getString(c.getColumnIndex("from_app")));
            map.put("for_memo_delete", c.getString(c.getColumnIndex("for_memo_delete")));
            map.put("editable", c.getString(c.getColumnIndex("editable")));
            map.put(Constants.MEMO_START_TIME, c.getString(c.getColumnIndex(Constants.MEMO_START_TIME)));
            map.put(Constants.MEMO_END_TIME, c.getString(c.getColumnIndex(Constants.MEMO_END_TIME)));
            map.put("delete_time", ParentActivity.getCurrentDateTime24());
            map.put("isPushed", "0");
            map.put("updated_at", ParentActivity.getCurrentDateTime24());
            map.put("isDeleted", "0");



            long mpid = db.InsertTable(map, "memos_LOG");
            Log.e("delete_memo_detailsLOG_memo:", map.toString()+" "+mpid);
            String selectquery1 = "SELECT * FROM  memo_details WHERE memo_no='" + TempData.SelectedMemoID + "'";
            Cursor c1 = db.rawQuery(selectquery1);
            c1.moveToFirst();
            if (c1 != null && c1.getCount() > 0) {

                do {
                    HashMap<String, String> map1 = new HashMap<>();

                    map1.put("memo_no", c1.getString(c1.getColumnIndex("memo_no")));
                    map1.put("memo_pid", mpid + "");
                    map1.put("current_inventory_id", c1.getString(c1.getColumnIndex("current_inventory_id")));
                    map1.put("product_id", c1.getString(c1.getColumnIndex("product_id")));
                    map1.put("product_type", c1.getString(c1.getColumnIndex("product_type")));
                    map1.put("quantity", c1.getString(c1.getColumnIndex("quantity")));
                    map1.put("price", c1.getString(c1.getColumnIndex("price")));
                    map1.put("bonus_id", c1.getString(c1.getColumnIndex("bonus_id")));
                    map1.put("memo_date", c1.getString(c1.getColumnIndex("memo_date")));
                    map1.put("is_bonus", c1.getString(c1.getColumnIndex("is_bonus")));
                    map1.put("updated_at", ParentActivity.getCurrentDateTime24());
                    Log.e("delete_memo_detailsLOG:", map1.toString()+" "+  db.InsertTable(map1, "memo_details_LOG"));



                } while (c1.moveToNext());


            }


            db.excQuery("DELETE FROM memos WHERE memo_no='" + TempData.SelectedMemoID + "'");
            db.excQuery("DELETE  FROM memo_details WHERE memo_no='" + TempData.SelectedMemoID + "'");
            db.excQuery("DELETE  FROM memo_details_batch_exp WHERE memo_no='" + TempData.SelectedMemoID + "'");

            //new delete.....................
            db.excQuery("DELETE  FROM payments WHERE memo_no='" + TempData.SelectedMemoID + "'");
            db.excQuery("DELETE  FROM credit_collections WHERE memo_no='" + TempData.SelectedMemoID + "'");
            db.excQuery("DELETE  FROM instrument_no WHERE memo_no='" + TempData.SelectedMemoID + "'");


            db.excQuery("DELETE  FROM deposits WHERE memo_no='" + TempData.SelectedMemoID + "'");

            db.excQuery("DELETE  FROM gift_issue WHERE gift_issue_id='" + TempData.SelectedMemoID + "'");
            db.excQuery("DELETE  FROM gift_issue_details WHERE gift_issue_id='" + TempData.SelectedMemoID + "'");
        }
        //Toast.makeText(context, "This memo has beeen transfered to server already!", Toast.LENGTH_SHORT).show();


    }

    private double getmemoCashRecived() {
        String PayQuery = "SELECT cash_received FROM memos where memo_no='" + TempData.SelectedMemoID + "'";

        Cursor c1 = db.rawQuery(PayQuery,"PayQuery");
        c1.moveToFirst();
        if (c1 != null) {
            return c1.getDouble(0);
        }
        return 0.00;
    }

    private String gettempId(String sr_id) {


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
        Log.e("OutletID", TempData.OutletID);
        Log.e("SO", sr_id);
        Log.e("Day", day);
        Log.e("year", year);
        Log.e("Month", month);
        Log.e("Hour", "" + c.get(c.HOUR_OF_DAY));
        Log.e("Minute", "" + c.get(c.MINUTE));
        Log.e("SECOND", "" + c.get(c.SECOND));

        // memoNo=TempData.OutletID+getPreference("SO")+day+month+c.get(c.HOUR_OF_DAY)+c.get(c.MINUTE)+c.get(c.SECOND);

//        	memoNo=getPreference("SO")+day+month+c.get(c.HOUR_OF_DAY)+c.get(c.MINUTE)+c.get(c.SECOND);
        return "TEMP" + sr_id + year + day + month + getCurrentTime24ForMemo();
    }

    public String getCurrentTime24ForMemo() {
        DateFormat dateFormat = new SimpleDateFormat("kkmmss");
        Date date = new Date();
        String CurrentDate = dateFormat.format(date);
        return CurrentDate;

    }
}




