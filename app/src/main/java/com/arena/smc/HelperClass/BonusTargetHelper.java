package com.arena.smc.HelperClass;

import android.content.Context;
import android.database.Cursor;
import android.util.Log;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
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
            "achieve_quantity" + " DOUBLE," +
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
                if (obj.has("achieve_quality"))
                    qty = obj.getString("achieve_quality");

                map.put("achieve_quantity",qty);
                db.InsertTable(map,TABLE_NAME_BONUS_TARGET);

            } catch (JSONException e) {
                //throw new RuntimeException(e);
                Log.e("BonusTargetHelper",e.getLocalizedMessage());
            }
        }


    }


    public Double getAvailableQty(String policy_id,String product_id){
      Cursor cursor =  db.rawQuery("Select (quantity-achieve_quantity) from "+TABLE_NAME_BONUS_TARGET+" where policy_id='"+policy_id+"' and product_id='"+product_id+"'");
      Double qty = 0.00;
      cursor.moveToFirst();
      if (cursor!=null && cursor.getCount()>0){
          qty = Double.parseDouble(ConvertToDispencer(product_id,cursor.getString(0),getBaseUnit(product_id)));
      }else {
          return -10000.00;
      }
      return qty;
    }


    public void incrementAchiveQuantity(String policy_id, String product_id, String qty){
        qty=convertToBaseUnit(product_id,qty,getsaleUnit(product_id));
        if (getAvailableQty(policy_id,product_id)>=Double.parseDouble(qty)) {

            Log.e("policy_T", "Update " + TABLE_NAME_BONUS_TARGET + " set achieve_quantity = achieve_quantity + " + qty + " where policy_id='" + policy_id + "' and product_id='" + product_id + "'");
            db.excQuery("Update " + TABLE_NAME_BONUS_TARGET + " set achieve_quantity = achieve_quantity + " + qty + " where policy_id='" + policy_id + "' and product_id='" + product_id + "'");
        }
    }

    public void decrementAchiveQuantity(String policy_id, String product_id, String qty){
        qty=convertToBaseUnit(product_id,qty,getsaleUnit(product_id));
        db.excQuery("Update "+TABLE_NAME_BONUS_TARGET+" set achieve_quantity = achieve_quantity - "+qty+" where policy_id='"+policy_id+"' and product_id='"+product_id+"'");
    }

    public ArrayList<String> getProduct_id_with_policy(String policy_id){
        ArrayList<String> product_list = new ArrayList<>();

      Cursor c =  db.rawQuery("select product_id from "+TABLE_NAME_BONUS_TARGET+" where policy_id='"+policy_id+"'");

      if (c.getCount()>0 && c!=null){
          c.moveToFirst();
          do {
              product_list.add(c.getString(0));
          }while (c.moveToNext());

      }
        Log.e("product_list",product_list.toString());
      return product_list;
    }

}
