package com.arena.smc.HelperClass;

import android.content.Context;
import android.database.Cursor;
import android.util.Log;
import android.widget.Toast;

import com.arena.smc.sales.Constants;
import com.arena.smc.sales.DatabaseHandler;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/******
 **** Created By  TANVIR3488 AT 15/4/24 6:09 PM
 ******/


public class ChallanPushHelper extends Helper{

    DatabaseHandler db ;
    public ChallanPushHelper(Context context) {
        super(context);
        this.db = new DatabaseHandler(context);
    }

    public String getPendingAckChallan() throws JSONException {
        JSONArray arrChallan = new JSONArray();
        String ExpireDate ;
        String query = "SELECT * FROM challan WHERE isAck=0 AND received_date!='null'";
        Cursor c = db.rawQuery(query);
        if (c != null) {
            if (c.moveToNext()) {
                do {
                    JSONObject obChallan = new JSONObject();

                    String receivedate = c.getString(c.getColumnIndex("received_date"));
                    String fomratted = DateFormatedConverter1(receivedate.replace("/", "-"));
                    obChallan.put("received_date", fomratted);
                    obChallan.put("so_id", getPreference("SO"));
                    obChallan.put("store_id", getPreference("Store_Id"));
                    obChallan.put("challan_id", c.getString(c.getColumnIndex("chalan_id")));

                    JSONArray arrDetail = new JSONArray();
                    Cursor c1 = db.rawQuery("SELECT * FROM challan_details WHERE chalan_id='" + c.getString(c.getColumnIndex("chalan_id")) + "'");
                    if (c1 != null) {
                        if (c1.moveToFirst()) {
                            do {
                                JSONObject obDetails = new JSONObject();
                                obDetails.put("product_id", c1.getString(c1.getColumnIndex("product_id")));
                                obDetails.put("unit", c1.getString(c1.getColumnIndex("unit")));
                                obDetails.put("received_qty", c1.getString(c1.getColumnIndex("received_quantity")));
                                obDetails.put("batch", c1.getString(c1.getColumnIndex("batch_no")));
                                String expireDate = c1.getString(c1.getColumnIndex("expire_date"));


                                if (expireDate.equalsIgnoreCase("null"))
                                    ExpireDate = "";
                                else
                                    ExpireDate = expireDate;


                                Log.e("expireDate: ", ExpireDate);

                                obDetails.put("expire_date", ExpireDate);
                                arrDetail.put(obDetails);

                            } while (c1.moveToNext());
                        }
                    }

                    obChallan.put("challan_details", arrDetail);
                    arrChallan.put(obChallan);

                } while (c.moveToNext());
            }

        }


        JSONObject obJson = new JSONObject();
        obJson.put("challan_list", arrChallan);
        obJson.put("mac",  getMacNumber());
        obJson.put("so_id", getSo());
        return  obJson.toString();

    }

    public void processChallanPush(String challanResponse){
        try {

            if (challanResponse != null) {

                Log.e("ACKNOWLEDGEMENT general11", challanResponse);
                JSONObject jsonObj = new JSONObject(challanResponse);
                JSONObject objson = jsonObj.getJSONObject("challan_received");


                if (objson.getString("status").equalsIgnoreCase("1")) {

                    Log.e("loopstatus1", "status1");
                    Log.e("--------------------", "" + objson.getString("challan_id"));

                    Log.e("challan_id", objson.getString("challan_id"));
                    String challan_id2 = objson.getString("challan_id");
                    String challan_id = challan_id2.substring(1, challan_id2.length() - 1);
                    //if(challan_id.equalsIgnoreCase(string))
                    String[] challans_id = challan_id.split(",");//splits the string based on whitespace
                    Log.e("CHallan ID SIZE", challans_id.length + "");
                    if (challans_id.length == 1) {

                        String challan_Id = challan_id.substring(1, challan_id.length() - 1);

                        String query = "UPDATE challan SET  isAck='1' WHERE isAck='0' and chalan_id='" + challan_Id + "'";
                        Log.e("SingleChallanUpdate", "" + query);
                        db.excQuery(query);
                    } else {
                        Log.e("loopstatus2", "status2");
                        Log.e("Ki Hocche Ki??", challans_id.toString());
                        for (String challanId : challans_id) {

                            Log.e("Ki Hocche Ki??", challanId);

                            String challan_Id = challanId.substring(1, challanId.length() - 1);

                            String query = "UPDATE challan SET isAck='1' WHERE isAck='0' and chalan_id='" + challan_Id + "'";
                            Log.e("MultipleChallanUpdate", query);
                            db.excQuery(query);

                        }
                    }


                    /*String query="";
                     */

                }


            } else {
                Log.e("ServiceHandler", "Couldn't get any data from the url");
            }
        } catch (Exception e) {
            Toast.makeText(context, Constants.SERVER_MESSAGE, Toast.LENGTH_LONG).show();
        }
    }



}
