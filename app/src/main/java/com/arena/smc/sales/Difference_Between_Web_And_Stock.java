package com.arena.smc.sales;

import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.AsyncTask;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.arena.smc.adaper.AdapterForStockDifference;
import com.arena.smc.util.ParentActivity;
import com.arena.smc.util.URL;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
public class Difference_Between_Web_And_Stock extends ParentActivity implements View.OnClickListener {

    URL URL;
    Spinner ProductNameSp;
    ListView listViewStoreDifference;
    TextView HeaderTitleTv, CodeNoTv;
    private Button btnBack, btnHome;
    ArrayList<String> ProductTypeID=new ArrayList<String>();
    ArrayList<String> ProductTypeName=new ArrayList<String>();
    String _ProductTypeID;

    ArrayList<String> ProductID=new ArrayList<String>();
    ArrayList<String> ProductName=new ArrayList<String>();
    String _ProductCategoryId;
    DatabaseHandler db;
    AdapterForStockDifference adapter1=null;
    String _ProductID;
    String MAC_Number;
    String StoreResponse="";
    ProgressDialog pDialog112;
    int difference=0;
    ArrayList<HashMap<String,String>> List=new ArrayList<HashMap<String,String>>();
    String productId,product_name,appqty,webqty,diff;
    float webstock,quantity;
    JSONObject arrJson;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setContentView(R.layout.activity_difference__between__web__and__stock);
        URL = new URL(this);
        TextView txtUser=(TextView)findViewById(R.id.txtUser);
        txtUser.setText(getPreference("UserName"));
        db=new DatabaseHandler(this);

        HeaderTitleTv = (TextView)findViewById(R.id.txtTitleName);
        CodeNoTv = (TextView)findViewById(R.id.txtSOCode);
        HeaderTitleTv.setText("Stock Comparison Report");
        CodeNoTv.setText(getPreference("SO"));

        initiateButtons(btnBack, R.id.btn_back);
        initiateButtons(btnHome, R.id.btn_home);


        DisplayMetrics dm = new DisplayMetrics();
        getWindowManager().getDefaultDisplay().getMetrics(dm);
        int width=dm.widthPixels/15;

        listViewStoreDifference = (ListView)findViewById(R.id.listStoreForDifference);

        MAC_Number = getPreference("mac_number");
        if (isInternetOn()) {
            new GetCurrentStock().execute();

        } else {
            Toast.makeText(Difference_Between_Web_And_Stock.this, "Please Turn on Internet", Toast.LENGTH_LONG).show();
        }

        //ProductNameParse();

    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        Intent idd = new Intent(Difference_Between_Web_And_Stock.this, SO_AccountActivity.class);
        startActivity(idd);
        finish();
    }

    public final boolean isInternetOn() {
        ConnectivityManager connec = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        if (connec.getNetworkInfo(0).getState() == NetworkInfo.State.CONNECTED ||
                connec.getNetworkInfo(0).getState() == NetworkInfo.State.CONNECTING ||
                connec.getNetworkInfo(1).getState() == NetworkInfo.State.CONNECTING ||
                connec.getNetworkInfo(1).getState() == NetworkInfo.State.CONNECTED) {
            return true;
        } else if (connec.getNetworkInfo(0).getState() == NetworkInfo.State.DISCONNECTED || connec.getNetworkInfo(1).getState() == NetworkInfo.State.DISCONNECTED) {
            return false;
        }
        return false;
    }


    class GetCurrentStock extends AsyncTask<String, String, String> {

        protected void onPreExecute() {
            super.onPreExecute();


            pDialog112 = new ProgressDialog(Difference_Between_Web_And_Stock.this);
            pDialog112.setMessage("Data Loading Please wait.....");
            pDialog112.requestWindowFeature(Window.FEATURE_NO_TITLE);
            pDialog112.setIndeterminate(false);
            pDialog112.setCancelable(false);
            pDialog112.show();

        }


        @Override
        protected String doInBackground(String... args) {
            try {
                Log.e("so_called", "call");
                //Log.e("output","storeid"+storeid+"macid"+mac+"soid"+so);
                String url=URL.CurrentStockwithoutBatch;
                String MyJson = stock();
                Log.e("so_Store_stock", "so Store" + MyJson);
                StoreResponse= JsonParse.makeServiceCall(url, MyJson);
                Log.e("called",StoreResponse);
            } catch (Exception e) {
                Log.e("error",e.getMessage());
            }

            return null;
        }

        @Override
        protected void onPostExecute(String file_url) {

             runOnUiThread(new Runnable() {
                @Override
                public void run() {

                    Log.e("StoreResponse:", StoreResponse);


                    try{
                        JSONObject ob= new JSONObject(StoreResponse);
                      //  Log.e("object",ob.toString());
                        if(StoreResponse.contains("CurrentInventory"))
                        {
                            Log.e("STOCK_STATUS", "STOCK AVAILABLE!!");

                                Log.e("mini stock table", "insert data from service");
                                JSONObject ob1=ob.getJSONObject("stock_info");
                                arrJson=new JSONObject(ob1.getJSONObject("CurrentInventory").toString());

                                Log.e("arrjson_size", String.valueOf(arrJson.toString()));

                            String query = "SELECT p.product_id,p.product_name, sum(ss.quantity) as quantity from so_stocks ss inner join products p on p.product_id=ss.product_id group by p.product_id,p.product_order,p.product_name Order By p.product_order";
                            Log.e("query",query);
                            Cursor c = db.rawQuery(query);
                            if (c != null) {
                                if (c.moveToNext()) {
                                    do {

                                        productId = c.getString(c.getColumnIndex("product_id"));
                                        quantity =c.getFloat(c.getColumnIndex("quantity"));
                                        product_name = c.getString(c.getColumnIndex("product_name"));
                                        Log.e("productId",productId);
                                        webstock=Float.parseFloat(arrJson.getString(productId));
                                        Log.e("proid ","product_name "+product_name+"Product_id "+productId+"quantity "+quantity+"difference "+difference+"    c.toString()"+   c.getFloat(c.getColumnIndex("quantity"))+" "+c.getString(c.getColumnIndex("quantity")));
                                        float difference =  webstock - quantity;

                                        HashMap<String,String> map=new HashMap<String,String>();
                                        map.put("product_id",productId);
                                        map.put("product_name", product_name);
                                        map.put("web_qty", webstock+"");
                                        map.put("app_qty", quantity+"");
                                        map.put("difference", String.valueOf(ParentActivity.SpecialroundTwoDecimals(difference+"")));
                                        map.put("store_id",getPreference("Store_Id"));
                                        map.put("so_id",getPreference("SO"));
                                        map.put("physical_store","");
                                        map.put("mac",getPreference("mac_number"));

                                        List.add(map);

                                        Log.e("Listsize", String.valueOf(List.size()));


                                        pDialog112.dismiss();
                                    } while (c.moveToNext());


                                }
                            }

                            adapter1=new AdapterForStockDifference(Difference_Between_Web_And_Stock.this, List);
                            listViewStoreDifference.setAdapter(adapter1);
                                //for(int i=0;i<arrJson.length();i++)
                                //{
//                                    //JSONObject data=arrJson.getJSONObject(i);
//                                    ArrayList<String> miniData=new ArrayList<String>();
//
//                                    HashMap<String,String> map=new HashMap<String,String>();
//                                    map.put("so_id", getPreference("SO"));
//                                    map.put("product_id", data.getString("product_id"));
//                                    map.put("quantity", data.getString("qty"));
//                                    map.put("unit", data.getString("m_unit"));
//
//                                    Log.e("so_id",getPreference("SO"));
//                                    Log.e("quantity","productid"+data.getString("product_id")+"quantity"+data.getString("qty"));
//
//                                    String webqty = data.getString("qty");
//                                    if(productId.equalsIgnoreCase(data.getString("product_id"))){
//                                        difference = Integer.parseInt(webqty) - Integer.parseInt(appqty);
//                                        diff = String.valueOf(difference);
//                                    }




                                    //adapter1=new AdapterForStockDifference(getApplicationContext(), reOrder(List));
                                    //listViewStoreDifference.setAdapter(adapter1);
                                    //pDialog112.dismiss();

                                }
                      //  }


                        Log.e("arrayjson",arrJson.toString());
                    }catch(Exception e){
                        Log.e("except",e.getMessage());
                        Toast.makeText(getApplicationContext(), Constants.SERVER_MESSAGE, 1000).show();}
                }
            });
            //pDialog.dismiss();

        }

    }

    private String stock() throws JSONException {

        JSONObject jsonObject = new JSONObject();

        jsonObject.put("last_update_date", "2016-11-01");
        jsonObject.put("store_id", getPreference("Store_Id"));
        jsonObject.put("mac",MAC_Number);
        jsonObject.put("so_id",getPreference("SO"));


        return jsonObject.toString();
    }

    public void initiateButtons(Button btn, int id)
    {
        btn = (Button) findViewById(id);
        btn.setOnClickListener((View.OnClickListener) this);
    }

    @Override
    public void onClick(View v) {
        // TODO Auto-generated method stub

        if(v.getId()==R.id.btn_back)
        {

            Intent idd = new Intent(Difference_Between_Web_And_Stock.this, SO_AccountActivity.class);
            startActivity(idd);
            finish();
        }
        else if(v.getId()==R.id.btn_home){
            Intent intent = new Intent(Difference_Between_Web_And_Stock.this, MainActivity.class);
            startActivity(intent);
            finish();
        }

    }
}
