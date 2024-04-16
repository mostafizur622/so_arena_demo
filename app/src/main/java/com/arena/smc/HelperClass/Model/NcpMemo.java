package com.arena.smc.HelperClass.Model;

import android.content.ContentValues;
import android.util.Log;

import com.google.gson.JsonObject;

import org.json.JSONObject;

import java.io.Serializable;
import java.lang.reflect.Field;

/******
 **** Created By  TANVIR3488 AT 19/3/24 6:54 PM
 ******/


public class NcpMemo implements Serializable {

    private String ncp_memo_no;
    private String outlet_id;
    private String market_id;
    private String challan_no;
    private String memo_create_date_time;
    private String gross_value;
    private String date;
    private String total_vat;
    private String is_pushed;
    private String outlet_name;

    private String remaining_qty;

    public NcpMemo(String ncp_memo_no, String outlet_id, String market_id, String challan_no, String memo_create_date_time , String gross_value,String date,String is_pushed,String total_vat,String remaining_qty) {
        this.ncp_memo_no = ncp_memo_no;
        this.outlet_id = outlet_id;
        this.market_id = market_id;
        this.challan_no = challan_no;
        this.memo_create_date_time = memo_create_date_time;
        this.gross_value = gross_value;
        this.date = date;
        this.is_pushed = is_pushed;
        this.total_vat = total_vat;
        this.remaining_qty = remaining_qty;
    }


    public String getOutlet_name() {
        return outlet_name;
    }

    public void setOutlet_name(String outlet_name) {
        this.outlet_name = outlet_name;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getTotal_vat() {
        return total_vat;
    }

    public void setTotal_vat(String total_vat) {
        this.total_vat = total_vat;
    }

    public String getIs_pushed() {
        return is_pushed;
    }

    public void setIs_pushed(String is_pushed) {
        this.is_pushed = is_pushed;
    }

    public String getNcp_memo_no() {
        return ncp_memo_no;
    }

    public void setNcp_memo_no(String ncp_memo_no) {
        this.ncp_memo_no = ncp_memo_no;
    }

    public String getOutlet_id() {
        return outlet_id;
    }

    public void setOutlet_id(String outlet_id) {
        this.outlet_id = outlet_id;
    }

    public String getMarket_id() {
        return market_id;
    }

    public void setMarket_id(String market_id) {
        this.market_id = market_id;
    }

    public String getChallan_no() {
        return challan_no;
    }

    public void setChallan_no(String challan_no) {
        this.challan_no = challan_no;
    }

    public String getMemo_create_date_time() {
        return memo_create_date_time;
    }

    public void setMemo_create_date_time(String memo_create_date_time) {
        this.memo_create_date_time = memo_create_date_time;
    }

    public String getGross_value() {
        return gross_value;
    }

    public void setGross_value(String gross_value) {
        this.gross_value = gross_value;
    }

    public ContentValues modelToContentValues () {
        Field[] filds =this.getClass().getDeclaredFields();
        Log.e("modelToContentValues",ncp_memo_no+" "+filds.length);

       ContentValues cv = new ContentValues();
       for (int i = 0 ; i<filds.length ; i++){
           Field f = filds[i];
           try {
               //Log.e("field",f.getName());
               if (f.get(this).toString()!=null) {
                   Log.e(f.getName(), f.get(this).toString());
                   cv.put(f.getName(), f.get(this).toString());
               }
           } catch (Exception e) {
               Log.e("modelToContentValues",e.getLocalizedMessage());
           }
       }

       return cv;
    }

    public JSONObject modelToJsonObject () {
        Field[] filds =this.getClass().getDeclaredFields();
        Log.e("modelToContentValues",ncp_memo_no+" "+filds.length);

        JSONObject cv = new JSONObject();
        for (int i = 0 ; i<filds.length ; i++){
            Field f = filds[i];
            try {
                //Log.e("field",f.getName());
                if (f.get(this).toString()!=null) {
                    Log.e(f.getName(), f.get(this).toString());
                    cv.put(f.getName(), f.get(this).toString());
                }
            } catch (Exception e) {
                Log.e("modelToContentValues",e.getLocalizedMessage());
            }
        }

        return cv;
    }
}
