package com.arena.smc.HelperClass.Model;

import android.content.ContentValues;
import android.util.Log;

import org.json.JSONObject;

import java.lang.reflect.Field;

/******
 **** Created By  TANVIR3488 AT 19/3/24 6:54 PM
 ******/


public class NcpMemoDetails {

    private String ncp_memo_no;
    private String product_id;
    private String vat;
    private String price;
    private String quantity;
    private String product_name;


    public NcpMemoDetails(String ncp_memo_no, String product_id, String vat, String price, String quantity) {
        this.ncp_memo_no = ncp_memo_no;
        this.product_id = product_id;
        this.vat = vat;
        this.price = price;
        this.quantity = quantity;
    }


    public String getProduct_name() {
        return product_name;
    }


    public String getTotalPrice() {

        double price=0.00;
        double qty=0.00;

        try {
            price = Double.parseDouble(this.price);
            qty = Double.parseDouble(this.quantity);

            return String.valueOf(price*qty);
        }catch (Exception e){

            return "0.00";
        }


    }

    public void setProduct_name(String product_name) {
        this.product_name = product_name;
    }

    public String getNcp_memo_no() {
        return ncp_memo_no;
    }

    public void setNcp_memo_no(String ncp_memo_no) {
        this.ncp_memo_no = ncp_memo_no;
    }

    public String getProduct_id() {
        return product_id;
    }

    public void setProduct_id(String product_id) {
        this.product_id = product_id;
    }

    public String getVat() {
        return vat;
    }

    public void setVat(String vat) {
        this.vat = vat;
    }

    public String getPrice() {
        return price;
    }

    public void setPrice(String price) {
        this.price = price;
    }

    public String getQuantity() {
        return quantity;
    }

    public void setQuantity(String quantity) {
        this.quantity = quantity;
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
