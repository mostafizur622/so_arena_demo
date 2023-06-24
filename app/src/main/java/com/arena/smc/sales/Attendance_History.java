package com.arena.smc.sales;

import androidx.appcompat.app.AppCompatActivity;

import android.app.DatePickerDialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.AsyncTask;
import android.os.Bundle;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.view.Window;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import com.arena.smc.adaper.AdapterForAttendanceHistory;
import com.arena.smc.adaper.AdapterForStockDifference;
import com.arena.smc.util.ParentActivity;
import com.arena.smc.util.URL;

import org.json.JSONArray;
import org.json.JSONObject;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

public class Attendance_History extends ParentActivity implements View.OnClickListener{
    private Button btnBack, btnHome;
    TextView HeaderTitleTv, CodeNoTv;

    Button FromDateEd,ToDateEd;
    private DatePickerDialog fromDatePickerDialog;
    private DatePickerDialog toDatePickerDialog;
    DatabaseHandler db;
    ListView listView;
    private SimpleDateFormat dateFormatter;
    URL url = new URL(this);
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_attendance_history);
        db=new DatabaseHandler(this);
        FromDateEd=(Button)findViewById(R.id.FromDateEd);
        ToDateEd=(Button)findViewById(R.id.ToDateEd);
        listView=findViewById(R.id.list);
        HeaderTitleTv = (TextView)findViewById(R.id.txtTitleName);
        CodeNoTv = (TextView)findViewById(R.id.txtSOCode);
        HeaderTitleTv.setText("SO Store Status");
        CodeNoTv.setText(getPreference("SO"));
        dateFormatter = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        initiateButtons(btnBack, R.id.btn_back);
        initiateButtons(btnHome, R.id.btn_home);

        setDateTimeField();
        DataView();
    }
    private void setDateTimeField() {
        FromDateEd.setText(getCurrentDate());
        ToDateEd.setText(getCurrentDate());
        FromDateEd.setOnClickListener(this);
        ToDateEd.setOnClickListener(this);

        Calendar newCalendar = Calendar.getInstance();
        fromDatePickerDialog = new DatePickerDialog(this, new DatePickerDialog.OnDateSetListener() {

            public void onDateSet(DatePicker view, int year, int monthOfYear, int dayOfMonth) {
                Calendar newDate = Calendar.getInstance();
                newDate.set(year, monthOfYear, dayOfMonth);

                savePreference("FromDate", dateFormatter.format(newDate.getTime()));
                FromDateEd.setText(getPreference("FromDate"));
                DataView();

            }

        },newCalendar.get(Calendar.YEAR), newCalendar.get(Calendar.MONTH), newCalendar.get(Calendar.DAY_OF_MONTH));




        toDatePickerDialog = new DatePickerDialog(this, new DatePickerDialog.OnDateSetListener() {

            public void onDateSet(DatePicker view, int year, int monthOfYear, int dayOfMonth) {
                Calendar newDate = Calendar.getInstance();
                newDate.set(year, monthOfYear, dayOfMonth);

                savePreference("ToDate", dateFormatter.format(newDate.getTime()));
                ToDateEd.setText(getPreference("ToDate"));
                DataView();

            }

        },newCalendar.get(Calendar.YEAR), newCalendar.get(Calendar.MONTH), newCalendar.get(Calendar.DAY_OF_MONTH));

    }

    private void DataView() {

        if (isInternetOn()) {
            new getAttdanceHistory(FromDateEd.getText().toString(),ToDateEd.getText().toString()).execute();

        } else {
            Toast.makeText(Attendance_History.this, "Please Turn on Internet", Toast.LENGTH_LONG).show();
        }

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

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        // TODO Auto-generated method stub
        if(keyCode==KeyEvent.KEYCODE_BACK)
        {
            Intent idd = new Intent(Attendance_History.this, Attendance.class);
            startActivity(idd);
            finish();
            //return true;
        }
        return super.onKeyDown(keyCode, event);

    }

    @Override
    public void onClick(View v) {
        // TODO Auto-generated method stub
        if(v.getId()==R.id.btn_back)
        {

            Intent idd = new Intent(Attendance_History.this, MainActivity.class);
            startActivity(idd);
            finish();
        }

        else if(v.getId()==R.id.btn_home){
            Intent intent = new Intent(Attendance_History.this, MainActivity.class);
            startActivity(intent);
            finish();
        }
        if(v == FromDateEd) {
            fromDatePickerDialog.show();
            // MSC_Products();
        } else if(v == ToDateEd) {
            toDatePickerDialog.show();
        }


    }


    public void initiateButtons(Button btn, int id)
    {
        btn = (Button) findViewById(id);
        btn.setOnClickListener((View.OnClickListener) this);
    }


    class getAttdanceHistory extends AsyncTask<String, String, String> {
       String  StoreResponse ="";
       String  start_date ="";
       String  end_date ="";
        ProgressDialog  pDialog112;

        public getAttdanceHistory(String start_date, String end_date) {
            this.start_date = start_date;
            this.end_date = end_date;
        }

        protected void onPreExecute() {
            super.onPreExecute();


            pDialog112 = new ProgressDialog(Attendance_History.this);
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
                String url_=url.Attendance_history;

                JSONObject  json = new JSONObject();
                json.put("so_id",getPreference("SO"));
                json.put("mac",getPreference("mac_number"));
                json.put("from_date",start_date);
                json.put("to_date",end_date);

                String MyJson = json.toString();
                Log.e("so_Store_stock", "so Store" + MyJson);
                StoreResponse= JsonParse.makeServiceCall(url_, MyJson);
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
                        JSONArray ob= new JSONObject(StoreResponse).getJSONArray("res");

                        ArrayList<HashMap<String ,String>> list = new ArrayList<>();

                        for (int i=0 ; i<ob.length() ; i++){
                            JSONObject obj = ob.getJSONObject(i);
                            HashMap<String ,String> map = new HashMap<>();

                            map.put("date",obj.getString("date"));
                            if (!obj.getString("check_in_time").equalsIgnoreCase("null") )
                            map.put("check_in",obj.getString("check_in_time").split(" ")[1]);
                            else {
                                map.put("check_in","Not Checked IN");
                            }

                            if (!obj.getString("check_out_time").equalsIgnoreCase("null") )
                            map.put("check_out",obj.getString("check_out_time").split(" ")[1]);
                            else {
                                map.put("check_out","Not Checked OUT");
                            }
                            map.put("sl",i+1+"");
                            if (obj.has("status")){
                                map.put("status",obj.getString("status"));
                            }else {
                                map.put("status","1");
                            }

                            list.add(map);
                        }

                        AdapterForAttendanceHistory adapterForAttendanceHistory = new AdapterForAttendanceHistory(Attendance_History.this,list);
                        listView.setAdapter(adapterForAttendanceHistory);

                    }catch(Exception e){
                        Log.e("except",e.getMessage());
                        Toast.makeText(getApplicationContext(), Constants.SERVER_MESSAGE, 1000).show();}

                    pDialog112.dismiss();
                }
            });
            //pDialog.dismiss();

        }

    }
}