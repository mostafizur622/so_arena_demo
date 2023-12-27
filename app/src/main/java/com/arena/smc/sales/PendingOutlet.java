package com.arena.smc.sales;

import androidx.appcompat.app.AppCompatActivity;

import android.app.ProgressDialog;
import android.content.Intent;
import android.database.Cursor;
import android.os.AsyncTask;
import android.os.Bundle;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.view.Window;
import android.widget.Button;
import android.widget.ListView;

import com.arena.smc.adaper.AdapterForPendingOutlet;
import com.arena.smc.util.ParentActivity;
import com.arena.smc.util.URL;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;

public class PendingOutlet extends ParentActivity implements View.OnClickListener {

    com.arena.smc.util.URL URL ;
    DatabaseHandler db;
    ListView listView;

    AdapterForPendingOutlet adapter;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pending_outlet);
        URL = new URL(this);
        db = new DatabaseHandler(this);
        listView = findViewById(R.id.list);
        findViewById(R.id.btn_back).setOnClickListener(this);
        findViewById(R.id.btn_home).setOnClickListener(this);

        new AsyncMemo_Table().execute();
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        // TODO Auto-generated method stub
        if(keyCode==KeyEvent.KEYCODE_BACK)
        {
            Intent idd = new Intent(PendingOutlet.this, SO_AccountEditAllActivity.class);
            startActivity(idd);
            finish();
            //return true;
        }
        return super.onKeyDown(keyCode, event);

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

            Intent idd = new Intent(PendingOutlet.this, SO_AccountEditAllActivity.class);
            startActivity(idd);
            finish();
        }

        else if(v.getId()==R.id.btn_home){
            Intent intent = new Intent(PendingOutlet.this, MainActivity.class);
            startActivity(intent);
            finish();
        }

    }


    class AsyncMemo_Table extends AsyncTask<String, String, String> {

        String responseMemos="";
        @Override
        protected void onPreExecute() {
            super.onPreExecute();

            pDialog = new ProgressDialog(PendingOutlet.this);
            pDialog.setMessage(" Getting Outlet Status. Please wait.....");
            pDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            pDialog.setIndeterminate(false);
            pDialog.setCancelable(false);
            pDialog.show();
        }

        @Override
        protected String doInBackground(String... args) {

            //Log.e("HHHHHHHHHHHHHHHHHHH","*************MEMOS()**===***" +Memos());
            try {
                String url=URL.TEMP_OUTLET_STATUS;
                Log.e("request_push_Service_memo", "inMemo");
                responseMemos= JsonParse.makeServiceCall(url,getOutlets());

            } catch (Exception e) {
                Log.e("request_push_Service_memo", "inMemo"+e.getLocalizedMessage());
            }

            return null;
        }

        @Override
        protected void onPostExecute(String file_url) {



            try{
                if (responseMemos !=null)
                {
                    ArrayList<HashMap<String,String>> list = new ArrayList<>();
                    JSONObject jsonMemo = new JSONObject(responseMemos);
                    JSONArray array = jsonMemo.getJSONArray("res");

                    for (int i = 0 ; i<array.length() ; i++){
                        JSONObject obj = array.getJSONObject(i);

                        HashMap<String,String> map= getOutlet(obj.getString("id"),obj.getString("approval_status"),obj.getString("main_id"));
                        list.add(map);

                        if (obj.getInt("approval_status")==Constants.SUCCESS){

                            db.rawQuery("INSERT INTO outlets SELECT * FROM temp_outlets WHERE outlet_id='"+obj.getString("id")+"'");
                            db.rawQuery("Update outlets set outlet_id ='"+obj.getString("main_id")+"' WHERE outlet_id='"+obj.getString("id")+"'");
                            db.rawQuery("delete from temp_outlets WHERE outlet_id='"+obj.getString("id")+"'");
                        } else if (obj.getInt("approval_status")==Constants.REJECT) {
                            db.rawQuery("delete from temp_outlets WHERE outlet_id='"+obj.getString("id")+"'");
                        }
                    }

                    adapter = new AdapterForPendingOutlet(PendingOutlet.this,list);
                    listView.setAdapter(adapter);


                }
                else
                {
                    Log.e("ServiceHandler", "Couldn't get any data from the url");
                }
            }catch(Exception e){/*Toast.makeText(getApplicationContext(), Constants.SERVER_MESSAGE, 1000).show();*/}


            pDialog.dismiss();

            //new AsyncMemo_Table_LOG().execute();

        }

    }

    private HashMap<String, String> getOutlet(String id, String approval_status, String main_id) {
        HashMap<String, String> map = new HashMap<>();
        Cursor c = db.rawQuery("select outlet_id,outlet_name,market_name from temp_outlets as o Inner Join markets as m on o.market_id=m.market_id where outlet_id='"+id+"'");
        c.moveToFirst();
        if (c.getCount()>0 && c!=null){

            map.put("outlet_id",id);
            map.put("market_name",c.getString(2));
            map.put("outlet_name",c.getString(1));
            map.put("status",approval_status);
            map.put("main_id",main_id);
        }

        return map;
    }

    private String getOutlets() throws JSONException {
        String outlets="";
        Cursor c = db.rawQuery("select Outlet_id from temp_outlets");


        JSONArray array = new JSONArray();

        c.moveToFirst();
        if (c.getCount()>0 && c!=null){

            for (int i = 0 ; i<c.getCount() ; i++) {
                array.put(c.getString(0));
                c.moveToNext();
            }
        }

        outlets = new JSONObject().put("temp_outlet_id",array).toString();
        return outlets;
    }
}