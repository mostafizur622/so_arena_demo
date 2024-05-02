package com.arena.smc.HelperClass;

import android.content.Context;
import android.database.Cursor;
import android.util.Log;

import com.arena.smc.sales.DatabaseHandler;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;

/******
 **** Created By  TANVIR3488 AT 31/3/24 7:09 PM
 ******/


public class BonusTargetHelper extends Helper{
    public BonusTargetHelper(Context context) {
        super(context);
    }


    public static String TABLE_NAME_BONUS_TARGET="bonus_target";


    public static String CREATE_BONUS_TARGET_TABLE = "CREATE TABLE IF NOT EXISTS " + TABLE_NAME_BONUS_TARGET + "("
            + "_id" + " INTEGER PRIMARY KEY," +
            "policy_id" + " VARCHAR," +
            "product_id" + " VARCHAR," +
            "quantity" + " DOUBLE," +
            "achieve_quality" + " DOUBLE," +
            "updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" +
            ")";


    public void insert(JSONArray array){
        Log.e("Tagget_array",array.toString());
        db.deleteAllRow(TABLE_NAME_BONUS_TARGET);
        for (int i = 0 ; i<array.length() ; i++){
            try {
                JSONObject obj = array.getJSONObject(i);
                HashMap<String,String> map = new HashMap<>();
                map.put("policy_id",obj.getString("policy_id"));
                map.put("product_id",obj.getString("product_id"));
                map.put("quantity",obj.getString("quantity"));
                String qty = "0";
                if (obj.get("policy_id")==null)
                    qty = obj.getString("policy_id");

                map.put("achieve_quality",qty);
                db.InsertTable(map,TABLE_NAME_BONUS_TARGET);

            } catch (JSONException e) {
                throw new RuntimeException(e);
            }
        }


    }


    public Double getAvailableQty(String policy_id,String product_id){
      Cursor cursor =  db.rawQuery("Select (quantity-achieve_quality) from "+TABLE_NAME_BONUS_TARGET+" where policy_id='"+policy_id+"' and product_id='"+product_id+"'");
      Double qty = 0.00;
      cursor.moveToFirst();
      if (cursor!=null && cursor.getCount()>0){
          qty = cursor.getDouble(0);
      }
      return qty;
    }


    public void updateAvailableQty(String policy_id,String product_id,String qty){
        db.rawQuery("Update "+TABLE_NAME_BONUS_TARGET+" set achieve_quality+="+qty+" where policy_id='"+policy_id+"' and product_id='"+product_id+"'");
    }

}
