package com.arena.smc.sales.ncpRequisition;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.app.DatePickerDialog;
import android.app.Dialog;
import android.app.ProgressDialog;
import android.content.Intent;
import android.database.Cursor;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.view.Window;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.arena.smc.sales.DatabaseHandler;
import com.arena.smc.sales.JsonParse;
import com.arena.smc.sales.MainActivity;
import com.arena.smc.sales.R;
import com.arena.smc.sales.SO_Product_Return_NCP_ListActivity;
import com.arena.smc.util.ParentActivity;
import com.arena.smc.util.URL;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Calendar;

public class RequisitionReport extends ParentActivity implements View.OnClickListener {
    DatabaseHandler db;
    TextView HeaderTitleTv, CodeNoTv;
    private Button btnBack, btnHome;
    Button FromDateEd,ToDateEd;
    private int year1;
    private int month1;
    private int day1;
    static final int DATE_PICKER_ID1 = 1111;
    static final int DATE_PICKER_ID2 = 2222;
    private int year2;
    private int month2;
    private int day2;
    Spinner ProductCategorySp,productSpinner;
    ArrayList<String> ProductCategoryID = new ArrayList<String>();
    ArrayList<String> ProductID = new ArrayList<String>();
    ArrayList<String> ProductCategoryName = new ArrayList<String>();
    ArrayList<String> ProductName = new ArrayList<String>();
    String _ProductCategoryID;
    String _ProductID;
    com.arena.smc.util.URL URL;
    RecyclerView recyclerView;
    RequisitionReportAdapter adapter = null;
    ArrayList<RequisitionReportModel>reportData=new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_requisition_report);
        TextView txtUser=(TextView)findViewById(R.id.txtUser);
        txtUser.setText(getPreference("UserName"));
        db=new DatabaseHandler(this);
        DisplayMetrics dm = new DisplayMetrics();
        getWindowManager().getDefaultDisplay().getMetrics(dm);
        int width=dm.widthPixels/14;
        URL = new URL(this);
        initiateButtons(btnBack, R.id.btn_back);
        initiateButtons(btnHome, R.id.btn_home);

        LinearLayout layout = (LinearLayout)findViewById(R.id.layoutBg);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.MATCH_PARENT);
        params.setMargins(width, 0, width, 0);
        layout.setLayoutParams(params);

        HeaderTitleTv = (TextView)findViewById(R.id.txtTitleName);
        CodeNoTv = (TextView)findViewById(R.id.txtSOCode);
        HeaderTitleTv.setText("NCP Collection Report");
        CodeNoTv.setText(getPreference("SO"));


        final Calendar c = Calendar.getInstance();
        year1  = c.get(Calendar.YEAR);
        month1 = c.get(Calendar.MONTH);
        day1   = c.get(Calendar.DAY_OF_MONTH);

        String day="",month="";
        if(day1<10)
            day="0"+String.valueOf(day1);
        else
            day=String.valueOf(day1);
        if(month1+1<10)
            month="0"+String.valueOf(month1+1);
        else
            month=String.valueOf(month1+1);
        Log.e("day","Day"+ String.valueOf(day));
        Log.e("month", String.valueOf(month));

        FromDateEd = (Button)findViewById(R.id.btnStartDate);
        ToDateEd = (Button)findViewById(R.id.btnEndDate);

        FromDateEd.setText(new StringBuilder().append(year1 )
                .append("-").append(month).append("-").append(day)
                .append(""));
        ToDateEd.setText(new StringBuilder().append(year1 )
                .append("-").append(month).append("-").append(day)
                .append(""));

        FromDateEd.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View v) {
                // TODO Auto-generated method stub
                showDialog(DATE_PICKER_ID1);
            }
        });
        ToDateEd.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View v) {
                // TODO Auto-generated method stub
                showDialog(DATE_PICKER_ID2);
            }
        });

        //Spinner
        ProductCategorySp = (Spinner) findViewById(R.id.spProductCategory);
        ProductCategoryParse();
        ProductCategorySp.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {

            @Override
            public void onItemSelected(AdapterView<?> arg0, View arg1,
                                       int arg2, long arg3) {
                // TODO Auto-generated method stub

                _ProductCategoryID = ProductCategoryID.get(arg2);
                String _ProductCategoryName = ProductCategoryName.get(arg2);
                  if (arg2!=0){
                      ProductName.clear();
                      ProductID.clear();
                      ProductParse(_ProductCategoryID);
                      Log.e("_ProductCategoryID",_ProductCategoryID);
                      reportData.clear();
                      JSONObject jsonObject=new JSONObject();
                      try {
                          jsonObject.put("office_id",getPreference("Office_Id"));
                          jsonObject.put("territory_id",getPreference("Territory_Id"));
                          jsonObject.put("start_date",FromDateEd.getText().toString());
                          jsonObject.put("end_date",ToDateEd.getText().toString());
                          jsonObject.put("product_categories_id",_ProductCategoryID);
                          jsonObject.put("product_id",_ProductID);
                      }catch (Exception e){
                          e.printStackTrace();
                      }
                      new GetDataFromOnline(jsonObject).execute();
                 }

            }

            @Override
            public void onNothingSelected(AdapterView<?> arg0) {
                // TODO Auto-generated method stub

            }
        });

        //Spinner
        productSpinner = (Spinner) findViewById(R.id.productSpinner);
        ProductParse("00");
        productSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {

            @Override
            public void onItemSelected(AdapterView<?> arg0, View arg1,
                                       int arg2, long arg3) {
                // TODO Auto-generated method stub

                _ProductID = ProductID.get(arg2);
                String _ProductCategoryName = ProductName.get(arg2);
                  if (arg2!=0){
                      reportData.clear();
                      JSONObject jsonObject=new JSONObject();
                      try {
                          jsonObject.put("office_id",getPreference("Office_Id"));
                          jsonObject.put("territory_id",getPreference("Territory_Id"));
                          jsonObject.put("start_date",FromDateEd.getText().toString());
                          jsonObject.put("end_date",ToDateEd.getText().toString());
                          jsonObject.put("product_categories_id",_ProductCategoryID);
                          jsonObject.put("product_id",_ProductID);
                      }catch (Exception e){
                          e.printStackTrace();
                      }
                      new GetDataFromOnline(jsonObject).execute();
                 }

            }

            @Override
            public void onNothingSelected(AdapterView<?> arg0) {
                // TODO Auto-generated method stub

            }
        });

        recyclerView =findViewById(R.id.list);
        JSONObject jsonObject=new JSONObject();
        try {
            jsonObject.put("office_id",getPreference("Office_Id"));
            jsonObject.put("territory_id",getPreference("Territory_Id"));
            jsonObject.put("start_date",FromDateEd.getText().toString());
            jsonObject.put("end_date",ToDateEd.getText().toString());
            jsonObject.put("product_categories_id",_ProductCategoryID);
            jsonObject.put("product_id",_ProductID);
        }catch (Exception e){
            e.printStackTrace();
        }
        if (!isInternetOn(getApplicationContext())) {
            Toast.makeText(getApplicationContext(), "Your device have no internet connectivity!", Toast.LENGTH_LONG).show();
            return;
        }
        new GetDataFromOnline(jsonObject).execute();


    }
    private void ProductCategoryParse() {
        String proIn = "IN(";
        Cursor c1 = db.rawQuery("SELECT  VS.product_category_id FROM van_stocks VS INNER JOIN products P ON(P.product_id = VS.product_id) where VS.so_id=" + "'" + getPreference("SO") + "' AND VS.quantity >0 and P.product_type_id IN (1,2,3)");
        Log.e("VanSizeRow", "count..........." + c1.getCount());

        if (c1 != null) {
            if (c1.moveToFirst()) {
                do {

                    String product_id = c1.getString(0);
                    proIn = proIn + "'" + product_id + "'" + ",";

                } while (c1.moveToNext());
            }
            //Log.e("proIn", " "+proIn);
            if (proIn != "IN(")
                proIn = proIn.substring(0, proIn.length() - 1);
        }
        proIn = proIn + ")";
        Log.e("proIn111111.", " " + proIn);


        ProductCategoryID.add("00");
        ProductCategoryName.add("Select Category");
        Cursor c = db.rawQuery("SELECT * FROM product_categories");
        //  Cursor c = db.rawQuery("SELECT * FROM product_categories where so_id=" + "'" + getPreference("SO") + "' AND category_id " + proIn);
        Log.e("CATEGORY COUNT:", "count..." + c.getCount());

        if (c != null) {
            if (c.moveToFirst()) {
                do {

                    String product_category_id = c.getString(c.getColumnIndex("category_id"));
                    String product_category_name = c.getString(c.getColumnIndex("category_name"));

                    ProductCategoryID.add(product_category_id);
                    ProductCategoryName.add(product_category_name);

                } while (c.moveToNext());
            }
            ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(RequisitionReport.this, R.layout.spinner_text, ProductCategoryName);
            dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            ProductCategorySp.setAdapter(dataAdapter);

        }

    }

    private void ProductParse(String categoryID) {
        ProductID.add("00");
        ProductName.add("Select Product");
        Log.e("categoryID11",categoryID);
        Cursor c;
        if (categoryID.equals("00")){
            c = db.rawQuery("SELECT product_id,product_name FROM products");
            Log.e("1","y");
        }else {
            c = db.rawQuery("SELECT product_id,product_name FROM products where product_category_id='"+categoryID+"'");
            Log.e("2","y");
        }


        if (c != null) {
            if (c.moveToFirst()) {
                do {

                    String product_category_id = c.getString(c.getColumnIndex("product_id"));
                    String product_category_name = c.getString(c.getColumnIndex("product_name"));

                    ProductID.add(product_category_id);
                    ProductName.add(product_category_name);

                } while (c.moveToNext());
            }
            ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(RequisitionReport.this, R.layout.spinner_text, ProductName);
            dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            productSpinner.setAdapter(dataAdapter);

        }

    }



    class GetDataFromOnline extends AsyncTask<String, String, String> {
        JSONObject sendData;
        public GetDataFromOnline(JSONObject jsonObject) {
            this.sendData = jsonObject;
        }
        @Override
        protected void onPreExecute() {

            super.onPreExecute();

            pDialog = new ProgressDialog(RequisitionReport.this);
            pDialog.setMessage("Getting Requisition Please wait.....");
            pDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            pDialog.setIndeterminate(false);
            pDialog.setCancelable(false);
            pDialog.show();

        }

        @Override
        protected String doInBackground(String... args) {

            try {

                String url = URL.GetNcpReport;
                Log.e("url",url);
                String response = JsonParse.makeServiceCall(url, sendData.toString());

                new Handler(Looper.getMainLooper()).post(new Runnable() {
                    @Override
                    public void run() {
                        try {
                            JSONObject jsonObject=new JSONObject(response);
                            Log.e("response",jsonObject.toString());
                            LinearLayoutManager linearLayoutManager=new LinearLayoutManager(RequisitionReport.this);
                            JSONArray jsonArray=jsonObject.getJSONArray("ncp_data");
                            for (int k =0; k<jsonArray.length();k++){
                                JSONObject dataObject=jsonArray.getJSONObject(k);
                                reportData.add(new RequisitionReportModel(dataObject.getString("outlet"),dataObject.getString("product_name"),dataObject.getString("collection_qty"),dataObject.getString("issue_qty")));

                            }
                            adapter=new RequisitionReportAdapter(reportData);
                            recyclerView.setLayoutManager(linearLayoutManager);
                            recyclerView.setAdapter(adapter);

                        }catch (Exception e){
                            e.printStackTrace();
                        }
                    }
                });


            } catch (Exception e) {
                e.printStackTrace();
            }

            return null;
        }

        @Override
        protected void onPostExecute(String file_url) {

            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    pDialog.dismiss();

                }
            });
        }

    }
    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        // TODO Auto-generated method stub
        if(keyCode==KeyEvent.KEYCODE_BACK)
        {
            Intent idd = new Intent(RequisitionReport.this, SO_Product_Return_NCP_ListActivity.class);
            startActivity(idd);
            finish();
            return true;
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

            Intent idd = new Intent(RequisitionReport.this, SO_Product_Return_NCP_ListActivity.class);
            startActivity(idd);
            finish();
        }

        else if(v.getId()==R.id.btn_home){
            Intent intent = new Intent(RequisitionReport.this, MainActivity.class);
            startActivity(intent);
            finish();
        }

    }

    @Override
    protected Dialog onCreateDialog(int id) {

        if(id==DATE_PICKER_ID1)
            return new DatePickerDialog(this, pickerListener1, year1, month1,day1);
        if(id==DATE_PICKER_ID2)
            return  new DatePickerDialog(this, pickerListener2, year1, month1,day1);
        return null;
    }

    private DatePickerDialog.OnDateSetListener pickerListener1 = new DatePickerDialog.OnDateSetListener() {

        // when dialog box is closed, below method will be called.
        @Override
        public void onDateSet(DatePicker view, int selectedYear,
                              int selectedMonth, int selectedDay) {



            year1  = selectedYear;
            month1 = selectedMonth;
            day1  = selectedDay;

            String day="",month="";
            if(day1<10)
                day="0"+String.valueOf(day1);
            else
                day=String.valueOf(day1);
            if(month1+1<10)
                month="0"+String.valueOf(month1+1);
            else
                month=String.valueOf(month1+1);
            Log.e("day","Day"+ String.valueOf(day));
            Log.e("month", String.valueOf(month));

            FromDateEd.setText(new StringBuilder().append(year1 )
                    .append("-").append(month).append("-").append(day)
                    .append(""));



        }
    };


    private DatePickerDialog.OnDateSetListener pickerListener2 = new DatePickerDialog.OnDateSetListener() {

        // when dialog box is closed, below method will be called.
        @Override
        public void onDateSet(DatePicker view, int selectedYear,
                              int selectedMonth, int selectedDay) {

            year2  = selectedYear;
            month2 = selectedMonth;
            day2   = selectedDay;

            String day="",month="";
            if(day2<10)
                day="0"+String.valueOf(day2);
            else
                day=String.valueOf(day2);
            if(month2+1<10)
                month="0"+String.valueOf(month2+1);
            else
                month=String.valueOf(month2+1);
            Log.e("day","Day"+ String.valueOf(day));
            Log.e("month", String.valueOf(month));

            ToDateEd.setText(new StringBuilder().append(year2 )
                    .append("-").append(month).append("-").append(day)
                    .append(""));

            reportData.clear();
            JSONObject jsonObject=new JSONObject();

            try {
                jsonObject.put("office_id",getPreference("Office_Id"));
                jsonObject.put("territory_id",getPreference("Territory_Id"));
                jsonObject.put("start_date",FromDateEd.getText().toString());
                jsonObject.put("end_date",ToDateEd.getText().toString());
                jsonObject.put("product_categories_id",_ProductCategoryID);
                jsonObject.put("product_id",_ProductID);
            }catch (Exception e){
                e.printStackTrace();
            }
            new GetDataFromOnline(jsonObject).execute();
        }
    };
}