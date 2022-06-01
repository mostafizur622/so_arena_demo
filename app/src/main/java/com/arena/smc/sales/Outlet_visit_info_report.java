package com.arena.smc.sales;

import android.annotation.TargetApi;
import android.app.DatePickerDialog;
import android.app.DatePickerDialog.OnDateSetListener;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.Window;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import com.arena.smc.adaper.AdapterForOutletVisitReport;
import com.arena.smc.adaper.AdapterForPeoductWiseChallan;
import com.arena.smc.util.ParentActivity;
import com.arena.smc.util.TempData;
import com.arena.smc.util.URL;

import org.json.JSONException;
import org.json.JSONObject;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

public class Outlet_visit_info_report extends ParentActivity implements OnClickListener {

    private Button btnBack, btnHome;
    TextView HeaderTitleTv, CodeNoTv;

    Button FromDateEd, ToDateEd;
    private DatePickerDialog fromDatePickerDialog;
    private DatePickerDialog toDatePickerDialog;

    private SimpleDateFormat dateFormatter;
    ArrayList<HashMap<String, String>> ItemListFromDB = new ArrayList<HashMap<String, String>>();

    ListView listView;
    ProgressDialog
            pDialog112;

    static final int DATE_PICKER_ID1 = 1111;
    static final int DATE_PICKER_ID2 = 2222;
    com.arena.smc.util.URL URL;
    AdapterForOutletVisitReport adapter;
    ArrayList<HashMap<String, String>> Data;
    TextView txtTotal;
    DatabaseHandler db;
    Button submit;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setContentView(R.layout.activity_outlate_visit_info_report);
        URL = new URL(this);
        db = new DatabaseHandler(this);

        TextView txtUser = (TextView) findViewById(R.id.txtUser);
        txtUser.setText(getPreference("UserName"));
        txtTotal = (TextView) findViewById(R.id.txtTotal);
        submit = (Button) findViewById(R.id.submit);


        HeaderTitleTv = (TextView) findViewById(R.id.txtTitleName);
        CodeNoTv = (TextView) findViewById(R.id.txtSOCode);
        HeaderTitleTv.setText("Outlet Visit Report");
        CodeNoTv.setText(getPreference("FiscalYearID"));

        initiateButtons(btnBack, R.id.btn_back);
        initiateButtons(btnHome, R.id.btn_home);

        DisplayMetrics dm = new DisplayMetrics();
        getWindowManager().getDefaultDisplay().getMetrics(dm);
        int width = dm.widthPixels / 23;


        FromDateEd = (Button) findViewById(R.id.FromDateEd);
        ToDateEd = (Button) findViewById(R.id.ToDateEd);
//		btnSearch=(Button)findViewById(R.id.btnSearch);
        listView = (ListView) findViewById(R.id.list);
        if (!getPreference("outlet_visit_report").equalsIgnoreCase("NO PREFERENCE")) {

            setListView(getPreference("outlet_visit_report"));
        }
        LinearLayout PrintLinearLayout = (LinearLayout) findViewById(R.id.PrintLinearLayout);
        PrintLinearLayout.setVisibility(View.GONE);

        Button btnPrint = (Button) findViewById(R.id.btnPrint);
        btnPrint.setVisibility(View.GONE);
        Date today = new Date();

        Calendar calendar = Calendar.getInstance();
        calendar.setTime(today);

        calendar.add(Calendar.MONTH, 1);
        calendar.set(Calendar.DAY_OF_MONTH, 1);
        calendar.add(Calendar.DATE, -1);

        Date lastDayOfMonth = calendar.getTime();

        DateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        System.out.println("Today            : " + sdf.format(today));
        System.out.println("Last Day of Month: " + sdf.format(lastDayOfMonth));

        String[] parts = sdf.format(lastDayOfMonth).split("-", 3);
        String Year = parts[1];  // 004
        String Month = parts[2];  // 004

        if (!getPreference("end_date").equalsIgnoreCase("NO PREFERENCE") && !getPreference("start_date").equalsIgnoreCase("NO PREFERENCE")) {
            FromDateEd.setText(getPreference("start_date"));
            ToDateEd.setText(getPreference("end_date"));
        } else {
            FromDateEd.setText(getCurrentDateforChallan());
            ToDateEd.setText(getCurrentDateforChallan());
            savePreference("end_date",getCurrentDateforChallan());
            savePreference("start_date",getCurrentDateforChallan());
        }

        dateFormatter = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        setDateTimeField();


        submit.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View v) {
                // TODO Auto-generated method stub

                if (isInternetOn()) {
                    new Outlate_visit_info().execute();
                } else {
                    Toast.makeText(Outlet_visit_info_report.this, "Please Turn on Internet", Toast.LENGTH_LONG).show();
                }


            }
        });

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
        if (keyCode == KeyEvent.KEYCODE_BACK) {
            Intent idd = new Intent(Outlet_visit_info_report.this, ReportList.class);
            startActivity(idd);
            finish();
            return true;
        }
        return super.onKeyDown(keyCode, event);

    }

    public void initiateButtons(Button btn, int id) {
        btn = (Button) findViewById(id);
        btn.setOnClickListener((OnClickListener) this);
    }

    @Override
    public void onClick(View v) {
        // TODO Auto-generated method stub

        if (v.getId() == R.id.btn_back) {

            Intent idd = new Intent(Outlet_visit_info_report.this, ReportList.class);
            startActivity(idd);
            finish();
        } else if (v.getId() == R.id.btn_home) {
            Intent intent = new Intent(Outlet_visit_info_report.this, MainActivity.class);
            startActivity(intent);
            finish();
        }

        if (v == FromDateEd) {
            fromDatePickerDialog.show();
            // MSC_Products();
        } else if (v == ToDateEd) {
            toDatePickerDialog.show();

        }

    }

    @TargetApi(Build.VERSION_CODES.HONEYCOMB)
    private void setDateTimeField() {
        FromDateEd.setOnClickListener(this);
        ToDateEd.setOnClickListener(this);

        Calendar newCalendar = Calendar.getInstance();
        fromDatePickerDialog = new DatePickerDialog(this, new OnDateSetListener() {

            public void onDateSet(DatePicker view, int year, int monthOfYear, int dayOfMonth) {
                Calendar newDate = Calendar.getInstance();
                newDate.set(year, monthOfYear, dayOfMonth);
                Date date = new Date();
                date.setTime(newDate.getTimeInMillis());
                formateDate_forChallan(date);
                FromDateEd.setText(formateDate_forChallan(date));
                savePreference("start_date", formateDate_forChallan(date));

            }

        }, newCalendar.get(Calendar.YEAR), newCalendar.get(Calendar.MONTH), newCalendar.get(Calendar.DAY_OF_MONTH));

       /* long currentmili = System.currentTimeMillis();
        Long fourtyDAYS = TimeUnit.DAYS.toMillis(40);
        Long value = currentmili - TimeUnit.DAYS.toMillis(40);

        Log.e("value", value + " fourty days" + fourtyDAYS + "cmils :" + currentmili);
        fromDatePickerDialog.getDatePicker().setMinDate(value);*/

        toDatePickerDialog = new DatePickerDialog(this, new OnDateSetListener() {

            public void onDateSet(DatePicker view, int year, int monthOfYear, int dayOfMonth) {
                Calendar newDate = Calendar.getInstance();
                newDate.set(year, monthOfYear, dayOfMonth);
                Date date = new Date();
                date.setTime(newDate.getTimeInMillis());
                ToDateEd.setText(formateDate_forChallan(date));
                savePreference("end_date", formateDate_forChallan(date));

            }

        }, newCalendar.get(Calendar.YEAR), newCalendar.get(Calendar.MONTH), newCalendar.get(Calendar.DAY_OF_MONTH));



	       /* Intent idn = new Intent(SO_TargetActivity.this, SO_TargetActivity.class);
			 startActivity(idn);
			 finish();*/
    }


    class Outlate_visit_info extends AsyncTask<String, String, String> {

        String response = "";

        @Override
        protected void onPreExecute() {
            super.onPreExecute();


            pDialog112 = new ProgressDialog(Outlet_visit_info_report.this);
            pDialog112.setMessage("Generating Report . Please wait.....");
            pDialog112.requestWindowFeature(Window.FEATURE_NO_TITLE);
            pDialog112.setIndeterminate(false);
            pDialog112.setCancelable(false);
            pDialog112.show();

        }


        @Override
        protected String doInBackground(String... args) {

            try {
                String url = URL.Outlate_visit_info;

                Log.e("url", url);

                String requestjson = so_info();
                Log.e("requestjson", requestjson);
                response = JsonParse.makeServiceCall(url, requestjson);

                Log.e("responseCreateNewMarket", "" + response);

            } catch (Exception e) {
            }

            return null;
        }

        @Override
        protected void onPostExecute(String file_url) {

            runOnUiThread(new Runnable() {
                @Override
                public void run() {

                    Log.e("responseCreateNewMarket", response);


                    try {

                        if (response != null) {


                            setListView(response);

                            savePreference("outlet_visit_report", response);


                            pDialog112.dismiss();

                        }


                    } catch (Exception e) {
                        Toast.makeText(Outlet_visit_info_report.this, Constants.SERVER_MESSAGE, Toast.LENGTH_LONG).show();
                    }
                }
            });


        }
    }

    private void setListView(String response) {

        try {

            ArrayList<HashMap<String, String>> arrayList = new ArrayList<>();

            JSONObject jsonObject = new JSONObject(response);
            Log.e("tanvir",response);

            for (int i = 0; i < jsonObject.getJSONArray("outlet_visit_report_data").length(); i++) {

                HashMap<String, String> map = new HashMap<>();
                map.put("outlet_coverage", jsonObject.getJSONArray("outlet_visit_report_data").getJSONObject(i).getString("outlet_coverage"));
                map.put("effective_call", jsonObject.getJSONArray("outlet_visit_report_data").getJSONObject(i).getString("effective_call"));
                map.put("non_effective_visit", jsonObject.getJSONArray("outlet_visit_report_data").getJSONObject(i).getString("non_effective_visit"));
                map.put("outlet_type", jsonObject.getJSONArray("outlet_visit_report_data").getJSONObject(i).getString("outlet_type"));
                //Log.e("outlet_type", jsonObject.getJSONArray("outlet_visit_report_data").getJSONObject(i).getString("outlet_type"));
                arrayList.add(map);
            }

            adapter = new AdapterForOutletVisitReport(Outlet_visit_info_report.this, arrayList);
            listView.setAdapter(adapter);
        } catch (Exception e) {
            Toast.makeText(Outlet_visit_info_report.this, Constants.SERVER_MESSAGE, Toast.LENGTH_LONG).show();
            Log.e("Loagg",e.getMessage());
        }
    }

    private String so_info() throws JSONException {

        JSONObject jsonObject = new JSONObject();

        jsonObject.put("so_id", getPreference("SO"));
        jsonObject.put("start_date", FromDateEd.getText().toString().trim());
        jsonObject.put("end_date", ToDateEd.getText().toString().trim());
        jsonObject.put("mac", getPreference("mac_number"));
        jsonObject.put("territory_id", "");


        return jsonObject.toString();
    }

}
