package com.arena.smc.HelperClass;

import android.annotation.SuppressLint;
import android.content.Context;
import android.database.Cursor;

import com.arena.smc.HelperClass.Model.NcpMemo;
import com.arena.smc.HelperClass.Model.NcpMemoDetails;
import com.arena.smc.sales.DatabaseHandler;
import com.arena.smc.util.ParentActivity;
import com.google.gson.JsonObject;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.ArrayList;

/******
 **** Created By  TANVIR3488 AT 19/3/24 6:44 PM
 ******/


public class NcpMemoHelper extends Helper {

public NcpMemoHelper(Context context) {
        super(context);
        }

    public static String TABLE_NAME_NCP_MEMO="ncp_memo";
    public static String TABLE_NAME_NCP_MEMO_DETAILS="ncp_memo_details";


    public static String CREATE_NCP_MEMO_TABLE = "CREATE TABLE IF NOT EXISTS " + TABLE_NAME_NCP_MEMO + "("
            + "_id" + " INTEGER PRIMARY KEY," +
            "ncp_memo_no" + " VARCHAR," +
            "outlet_id" + " VARCHAR," +
            "market_id" + " INTEGER," +
            "challan_no" + " VARCHAR," +
            "memo_create_date_time" + " DATE," +
            "date" + " DATE," +
            "gross_value" + " Double," +
            "total_vat" + " Double," +
            "remainQty" + " Double," +
            "is_pushed" + " INTEGER," +
            "end_date" + " DATE," +
            "updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" +
            ")";




    public static String CREATE_NCP_MEMO_DETAILS_TABLE = "CREATE TABLE IF NOT EXISTS " + TABLE_NAME_NCP_MEMO_DETAILS + "("
            + "_id" + " INTEGER PRIMARY KEY," +
            "ncp_memo_no" + " VARCHAR," +
            "product_id" + " VARCHAR," +
            "vat" + " DOUBLE," +
            "price" + " DOUBLE," +
            "quantity" + " DOUBLE," +
            "updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" +
            ")";





    public void CreateNcpMemo(NcpMemo ncpMemo){
      //  ncpMemo.modelToContentValues();
        db.InsertTable(ncpMemo.modelToContentValues(),TABLE_NAME_NCP_MEMO);
    }

    public void CreateNcpMemoDetails(NcpMemoDetails ncpMemoDetails){
       db.InsertTable(ncpMemoDetails.modelToContentValues(),TABLE_NAME_NCP_MEMO_DETAILS);
    }


    @SuppressLint("Range")
    public ArrayList<NcpMemo> getMemos(String start_date,String end_date,String outletid ){
        ArrayList<NcpMemo> list = new ArrayList<>();

        String query  = "select * from "+TABLE_NAME_NCP_MEMO+" where date>='"+start_date+"' and date<='"+end_date+"'";
        if (!outletid.equalsIgnoreCase("0")){
            query +=" and outlet_id='"+outletid+"'";
        }
      Cursor c = db.rawQuery(query);

      c.moveToFirst();
      if (c.getCount()>0 && c!=null){
          do {

              String ncp_memo_no = c.getString(c.getColumnIndex("ncp_memo_no"));
               String outlet_id= c.getString(c.getColumnIndex("outlet_id"));
               String market_id= c.getString(c.getColumnIndex("market_id"));
               String challan_no= c.getString(c.getColumnIndex("challan_no"));
               String memo_create_date_time= c.getString(c.getColumnIndex("memo_create_date_time"));
               String gross_value= c.getString(c.getColumnIndex("gross_value"));
               String date= c.getString(c.getColumnIndex("date"));
               String is_pushed= c.getString(c.getColumnIndex("is_pushed"));
               String total_vat= c.getString(c.getColumnIndex("total_vat"));
               String remainQty= c.getString(c.getColumnIndex("remainQty"));
               NcpMemo nm = new NcpMemo(ncp_memo_no,outlet_id,market_id,challan_no,memo_create_date_time,gross_value,date,is_pushed,total_vat,remainQty);
               nm.setOutlet_name(getOutlet_name(outlet_id));
               list.add(nm);


          }while (c.moveToNext());


      }

        return list;
    }

    @SuppressLint("Range")
    public ArrayList<NcpMemoDetails> getMemoDetails(String memo_no){
        ArrayList<NcpMemoDetails> list = new ArrayList<>();

        Cursor c = db.rawQuery("select * from "+TABLE_NAME_NCP_MEMO_DETAILS+" where ncp_memo_no='"+memo_no+"'");

        c.moveToFirst();
        if (c.getCount()>0 && c!=null){
            do {
                String ncp_memo_no = c.getString(c.getColumnIndex("ncp_memo_no"));
                String product_id= c.getString(c.getColumnIndex("product_id"));
                String vat= c.getString(c.getColumnIndex("vat"));
                String price= c.getString(c.getColumnIndex("price"));
                String quantity= c.getString(c.getColumnIndex("quantity"));

                NcpMemoDetails ncpMemoDetails = new NcpMemoDetails(ncp_memo_no,product_id,vat,price,quantity);
                ncpMemoDetails.setProduct_name(getProductName(product_id));
                list.add(ncpMemoDetails);

            }while (c.moveToNext());


        }

        return list;
    }
    @SuppressLint("Range")
    public ArrayList<NcpMemoDetails> getMemoDetails2(String memo_no){
        ArrayList<NcpMemoDetails> list = new ArrayList<>();

        Cursor c = db.rawQuery("select * from "+TABLE_NAME_NCP_MEMO_DETAILS+" where ncp_memo_no='"+memo_no+"'");

        c.moveToFirst();
        if (c.getCount()>0 && c!=null){
            do {
                String ncp_memo_no = c.getString(c.getColumnIndex("ncp_memo_no"));
                String product_id= c.getString(c.getColumnIndex("product_id"));
                String vat= c.getString(c.getColumnIndex("vat"));
                String price= c.getString(c.getColumnIndex("price"));
                String quantity= c.getString(c.getColumnIndex("quantity"));

                NcpMemoDetails ncpMemoDetails = new NcpMemoDetails(ncp_memo_no,product_id,vat,price,quantity);
                ncpMemoDetails.setProduct_name("");
                list.add(ncpMemoDetails);

            }while (c.moveToNext());


        }

        return list;
    }
    @SuppressLint("Range")
    public JSONObject generatePushJson(){
        JSONArray mainarray = new JSONArray();
        JSONObject rtobj = new JSONObject();
        Cursor c = db.rawQuery("select * from "+TABLE_NAME_NCP_MEMO+" where is_pushed=0");

        c.moveToFirst();
        if (c.getCount()>0 && c!=null){
            do {

                 String ncp_memo_no = c.getString(c.getColumnIndex("ncp_memo_no"));
                String outlet_id= c.getString(c.getColumnIndex("outlet_id"));
                String market_id= c.getString(c.getColumnIndex("market_id"));
                String challan_no= c.getString(c.getColumnIndex("challan_no"));
                //String memo_create_date_time= c.getString(c.getColumnIndex("memo_create_date_time"));
                String memo_create_date_time= ParentActivity.getCurrentDateTime24();
                String gross_value= c.getString(c.getColumnIndex("gross_value"));
                String date= c.getString(c.getColumnIndex("date"));
                String is_pushed= c.getString(c.getColumnIndex("is_pushed"));
                String total_vat= c.getString(c.getColumnIndex("total_vat"));
                String remainQty= c.getString(c.getColumnIndex("remainQty"));
                NcpMemo memo =   new NcpMemo(ncp_memo_no,outlet_id,market_id,challan_no,memo_create_date_time,gross_value,date,is_pushed,total_vat,remainQty);

                JSONObject memoObject =  memo.modelToJsonObject();
                JSONArray detailsArr = new JSONArray();
                ArrayList<NcpMemoDetails> memoDetails =  getMemoDetails2(ncp_memo_no);
                for (int i = 0 ; i<memoDetails.size() ; i++){

                    JSONObject obj = memoDetails.get(i).modelToJsonObject();
                    try {
                        obj.put("virtual_product_id",getVirtualProductID(memoDetails.get(i).getProduct_id()));
                        obj.put("measurement_unit_id",getBaseUnit(memoDetails.get(i).getProduct_id()));
                    } catch (JSONException e) {
                        throw new RuntimeException(e);
                    }
                    detailsArr.put(obj);
                }
                try {
                    memoObject.put("memo_details",detailsArr);
                    mainarray.put(memoObject);

                } catch (JSONException e) {
                    throw new RuntimeException(e);
                }


            }while (c.moveToNext());


        }


        try {
            rtobj.put("so_id",getSo());

        rtobj.put("mac",getMacNumber());
        rtobj.put("territory_id",getTerotoryID());
        rtobj.put("child_territory_id",getChildTerotoryID());
        rtobj.put("ncp_memo",mainarray);

        } catch (JSONException e) {
            throw new RuntimeException(e);
        }
        return rtobj;
    }






}
