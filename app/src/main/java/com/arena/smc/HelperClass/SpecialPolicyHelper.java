package com.arena.smc.HelperClass;

import android.content.Context;
import android.database.Cursor;
import android.util.Log;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;

/******
 **** Created By  TANVIR3488 AT 30/5/24 7:58 PM
 ******/


public class SpecialPolicyHelper extends Helper{
    public SpecialPolicyHelper(Context context) {
        super(context);
    }

    public static String TABLE_NAME_INGONORE_OUTLET_FOR_POLICY="igonre_outlet_for_sp_policy";


    public static String CREATE_IGNORE_OUTLET_FOR_POLICY_TABLE = "CREATE TABLE IF NOT EXISTS " + TABLE_NAME_INGONORE_OUTLET_FOR_POLICY + "("
            + "_id" + " INTEGER PRIMARY KEY," +
            "outlet_id" + " VARCHAR," +
            "updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" +
            ")";

    public void insert(JSONArray array){
        Log.e("Tagget_array",array.toString());
        db.deleteAllRow(TABLE_NAME_INGONORE_OUTLET_FOR_POLICY);
        for (int i = 0 ; i<array.length() ; i++){
            try {
                JSONObject obj = array.getJSONObject(i);
                saveToTable(obj.getString("outlet_id"));
            } catch (JSONException e) {
                throw new RuntimeException(e);
            }
        }

    }

    public void saveToTable(String outlet_id){
        HashMap<String,String> map = new HashMap<>();
        map.put("outlet_id",outlet_id);
        db.InsertTable(map,TABLE_NAME_INGONORE_OUTLET_FOR_POLICY);
    }

    public boolean checkOutlet(String outlet_id){

        Cursor c = db.rawQuery("Select * from "+TABLE_NAME_INGONORE_OUTLET_FOR_POLICY+" where outlet_id='"+outlet_id+"'");
        c.moveToFirst();

        return c.getCount()>0;
    }


}
