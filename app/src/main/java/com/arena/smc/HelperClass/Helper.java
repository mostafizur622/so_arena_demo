package com.arena.smc.HelperClass;

import android.content.Context;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.preference.PreferenceManager;
import android.util.Log;

import com.arena.print.BaseApplication;
import com.arena.smc.sales.DatabaseHandler;

/******
 **** Created By  TANVIR3488 AT 5/1/24 10:55 PM
 ******/


public class Helper {

    DatabaseHandler db;
    Context context;

    public Helper(DatabaseHandler db, Context context) {
        this.db = db;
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
}
