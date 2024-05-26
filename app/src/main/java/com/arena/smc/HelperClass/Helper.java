package com.arena.smc.HelperClass;

import android.content.Context;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.preference.PreferenceManager;
import android.util.Log;

import com.arena.print.BaseApplication;
import com.arena.smc.sales.DatabaseHandler;
import com.arena.smc.util.ParentActivity;

import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/******
 **** Created By  TANVIR3488 AT 5/1/24 10:55 PM
 ******/


public class Helper {

    DatabaseHandler db;
    Context context;

    public Helper(Context context) {
        this.db = new DatabaseHandler(context);
        this.context = context;
    }

    public DatabaseHandler getDb() {
        return db;
    }


    public Context getContext() {
        return context;
    }

    public void savePreference(String key, String value)
    {  Log.e("valutt",key+"  "+value);
        SharedPreferences sharedPreferences = PreferenceManager.getDefaultSharedPreferences(context);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString(key, value);
        editor.commit();
    }

    public String convertToBaseUnit(String product_id, String quantity, String measurement_unit_id) {
        if (measurement_unit_id == null || measurement_unit_id.equalsIgnoreCase("null")) {
            return quantity;
        }

        Double quantityd = Double.parseDouble(quantity);
        Double measurement_unit_idd = Double.parseDouble(measurement_unit_id);


        Cursor cursor = db.rawQuery("select \n" +
                "\tROUND(((case when ud.qty_in_base is null then 1 else ud.qty_in_base end)*" + quantityd + "),0)\n" +
                "from \n" +
                "unit_details ud\n" +
                "where \n" +
                "\tud.product_id=" + product_id + "\n" +
                " and ud.measurement_unit_id="+measurement_unit_id+ "\n" +
                "limit 1");
        Log.e("ConvertCursor", "select \n" +
                "\tROUND(((case when ud.qty_in_base is null then 1 else ud.qty_in_base end)*" + quantityd + "),0)\n" +
                "from \n" +
                "unit_details ud\n" +
                "where \n" +
                "\tud.product_id=" + product_id + "\n" +
                " and ud.measurement_unit_id="+measurement_unit_id+ "\n" +
                "limit 1");
        cursor.moveToFirst();

        if (cursor.getCount() > 0 && cursor != null) {

            quantityd = cursor.getDouble(0);


        }
        return quantityd + "";


    }

    public String DateFormatedConverter1(String oldDateString)
    {
        DateFormat originalFormat = new SimpleDateFormat("dd-MM-yyyy", Locale.ENGLISH);
        DateFormat targetFormat = new SimpleDateFormat("dd-MMM-yyyy");
        Date date;
        String formattedDate="";
        try {
            date = originalFormat.parse(oldDateString);
            formattedDate = targetFormat.format(date);
        } catch (ParseException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
        Log.e("DATE AFTER CONVERT:", formattedDate);
        return formattedDate;

    }
     String getVirtualProductID(String product_id) {
        Cursor virtual_cursor = db.rawQuery("select is_virtual,parent_id from products where product_id="+product_id);
        virtual_cursor.moveToFirst();
        if (virtual_cursor!=null && virtual_cursor.getCount()>0){
            if (virtual_cursor.getInt(0)==0){

                product_id="0";

            }

        }

        return product_id;
    }
    public String getPreference(String key)
    {
        String value="";
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
        value = prefs.getString(key, "NO PREFERENCE");

        return value;

    }

    public String getOutlet_name(String outlet_id) {
        String outletName="";
        String outletNameQ= "SELECT outlet_name FROM outlets WHERE outlet_id='"+outlet_id+"'";
        Cursor cursor=db.rawQuery(outletNameQ);
        if(cursor!=null)
        {
            if(cursor.moveToFirst())
            {
                do{
                    Log.e("MEEEEEEEOOOOOOOO:", cursor.getString(0));
                    outletName=cursor.getString(0);
                }while(cursor.moveToNext());
            }
            cursor.close();
        }

        return outletName;
    }
    public  String getProductName(String product_id) {
        DatabaseHandler db = new DatabaseHandler(BaseApplication.context);
        String product_name ="";
        String query = "SELECT CASE \n" +
                "WHEN p.is_virtual==1 \n" +
                "THEN (SELECT product_name from products WHERE product_id = p.parent_id) \n" +
                "ELSE p.product_name end as product_name from products as p  WHERE  product_id='" + product_id + "'";
        Cursor c1 = db.rawQuery(query);
        Log.e("query_product_name",query);
        if (c1 != null) {
            if (c1.moveToFirst()) {
                do {
                    product_name = c1.getString(0);

                } while (c1.moveToNext());
            }

        }
        return product_name;
    }
    public  String roundTwoDecimals(double d)
    {

        Log.e("tEST:", String.format("%.2f", d));
        Log.e("Double:", String.valueOf(d));
        Log.e("Modulus:", String.valueOf(d%1));



        return String.format("%.2f", d);
    }

    public String getsaleUnit(String product_id) {

        Cursor c = db.rawQuery("select sale_unit_id from products where  product_id='" + product_id + "'");
        c.moveToFirst();
        if (c != null && c.getCount() > 0) {

            return c.getString(0);

        } else
            return "7";

    }

    public String getBaseUnit(String product_id) {

        Cursor c = db.rawQuery("select base_unit_id from products where  product_id='" + product_id + "'");
        c.moveToFirst();
        if (c != null && c.getCount() > 0) {

            return c.getString(0);

        } else
            return "7";

    }

    public String getStoreID(){
        return getPreference("Store_Id");
    }

    public String getMacNumber(){
        return  getPreference("mac_number");
    }

    public String getSo(){
        return    getPreference("SO");
    }

    public String getTerotoryID(){
        return   db.SingleTerritoryId("1");
    }

    public String getChildTerotoryID(){
        return   getPreference("Child_Territory_Id");
    }


     public String ConvertToDispencer(String product_id, String quantity, String measurement_unit_id) {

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
}
