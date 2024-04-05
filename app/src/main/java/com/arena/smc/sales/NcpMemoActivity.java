package com.arena.smc.sales;

import androidx.appcompat.app.AppCompatActivity;

import android.annotation.SuppressLint;
import android.annotation.TargetApi;
import android.app.DatePickerDialog;
import android.content.Intent;
import android.database.Cursor;
import android.os.Build;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;

import com.arena.smc.HelperClass.Model.NcpMemo;
import com.arena.smc.HelperClass.NcpMemoHelper;
import com.arena.smc.adaper.AdapterForSalesReport;
import com.arena.smc.adaper.AdapterNcpMemoList;
import com.arena.smc.util.ParentActivity;

import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

public class NcpMemoActivity extends ParentActivity  implements View.OnClickListener {


    private Button btnBack, btnHome;
    TextView HeaderTitleTv, CodeNoTv;

    Button FromDateEd,ToDateEd;
    private DatePickerDialog fromDatePickerDialog;
    private DatePickerDialog toDatePickerDialog;

    private SimpleDateFormat dateFormatter;
    ArrayList<HashMap<String, String>> ItemListFromDB = new ArrayList<HashMap<String, String>>();

    ListView listView;

    Button PrintBtn;

    DatabaseHandler db;

    Spinner spOutlet;

    ArrayList<String> OutletID=new ArrayList<String>();
    ArrayList<String> OutletName=new ArrayList<String>();
    String outletID="0";
    NcpMemoHelper helper;

    AdapterNcpMemoList adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ncp_memo);

        db=new DatabaseHandler(this);
        helper= new NcpMemoHelper(this);
        TextView txtUser=(TextView)findViewById(R.id.txtUser);
        txtUser.setText(getPreference("UserName"));

        HeaderTitleTv = (TextView)findViewById(R.id.txtTitleName);
        CodeNoTv = (TextView)findViewById(R.id.txtSOCode);
        HeaderTitleTv.setText("Ncp Memo Report");
        CodeNoTv.setText(getPreference("FiscalYearID"));

        initiateButtons(btnBack, R.id.btn_back);
        initiateButtons(btnHome, R.id.btn_home);

        DisplayMetrics dm = new DisplayMetrics();
        getWindowManager().getDefaultDisplay().getMetrics(dm);
        int width=dm.widthPixels/23;

        Log.e("NcpJson",helper.generatePushJson().toString());


/*		LinearLayout layout = (LinearLayout)findViewById(R.id.layoutBg);
		LayoutParams params = new LayoutParams(LayoutParams.MATCH_PARENT,LayoutParams.MATCH_PARENT);            
		params.setMargins(width, 0, width, 0); 
		layout.setLayoutParams(params);
*/


        FromDateEd=(Button)findViewById(R.id.FromDateEd);
        ToDateEd=(Button)findViewById(R.id.ToDateEd);
        PrintBtn=(Button)findViewById(R.id.PrintBtn);
        listView=(ListView)findViewById(R.id.list);



        LinearLayout llOutlet = (LinearLayout)findViewById(R.id.llOutlet);
        llOutlet.setVisibility(View.VISIBLE);

        spOutlet=(Spinner)findViewById(R.id.spOutlet);

        Date today = new Date();



        Calendar calendar = Calendar.getInstance();
        calendar.setTime(today);

        calendar.add(Calendar.MONTH, 1);
        calendar.set(Calendar.DAY_OF_MONTH, 1);
        calendar.add(Calendar.DATE, -1);

        Date lastDayOfMonth = calendar.getTime();

//        DateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");  
        DateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        System.out.println("Today            : " + sdf.format(today));
        System.out.println("Last Day of Month: " + sdf.format(lastDayOfMonth));

        String[] parts = sdf.format(lastDayOfMonth).split("-", 3);
        String Year = parts[1];  // 004
        String Month = parts[2];  // 004


        Button btn_home = (Button) findViewById(R.id.btn_home);
        Button btn_back = (Button) findViewById(R.id.btn_back);
        btn_home.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View v) {
                // TODO Auto-generated method stub
                startActivity(new Intent(NcpMemoActivity.this, MainActivity.class));
                finish();
            }
        });

        btn_back.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View v) {
                // TODO Auto-generated method stub
                startActivity(new Intent(NcpMemoActivity.this, SO_Product_Return_NCP_ListActivity.class));
                finish();

            }
        });

//		FromDateEd.setText("01/"+Month+"/"+Year);
        //FromDateEd.setText(Year+"-"+Month+"-01");
        //ToDateEd.setText(sdf.format(lastDayOfMonth));
//

        if (getPreference("FromDate").equalsIgnoreCase("NO PREFERENCE"))
            FromDateEd.setText(getCurrentDate());
        else
            FromDateEd.setText(getPreference("FromDate"));


        if(getPreference("ToDate").equalsIgnoreCase("NO PREFERENCE"))
            ToDateEd.setText(getCurrentDate());
        else
            ToDateEd.setText(getPreference("ToDate"));


        dateFormatter = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        setDateTimeField();

        DataView();
        OutletAllTableParse();

        spOutlet.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {

            @Override
            public void onItemSelected(AdapterView<?> arg0, View arg1,
                                       int arg2, long arg3) {
                outletID = OutletID.get(arg2);
                savePreference("OutletIDSave", ""+spOutlet.getSelectedItemPosition());
                DataView();

            }

            @Override
            public void onNothingSelected(AdapterView<?> arg0) {
                // TODO Auto-generated method stub

            }
        });
    }

    private void DataView(){
       ArrayList<NcpMemo> list = helper.getMemos(FromDateEd.getText().toString(),ToDateEd.getText().toString(),outletID);

       adapter=new AdapterNcpMemoList(this,list,db);
       listView.setAdapter(adapter);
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

            Intent idd = new Intent(NcpMemoActivity.this, ReportList.class);
            startActivity(idd);
            finish();
        }

        else if(v.getId()==R.id.btn_home){
            Intent intent = new Intent(NcpMemoActivity.this, MainActivity.class);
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


    @TargetApi(Build.VERSION_CODES.HONEYCOMB)
    private void setDateTimeField() {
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

        long currentmili = System.currentTimeMillis();
        Long fourtyDAYS =  TimeUnit.DAYS.toMillis(40);
        Long value = currentmili - TimeUnit.DAYS.toMillis(40);
        Cursor cursor = db.rawQuery("SELECT memo_date FROM memos  order by memo_date ASC limit 1");
        cursor.moveToFirst();

        if (cursor != null & cursor.getCount()>0) {
            cursor.moveToFirst();
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            Date date = null;
            try {
                date = sdf.parse(cursor.getString(0));
            } catch (ParseException e) {
                e.printStackTrace();
            }
            value = date.getTime();

            Log.e("date__",cursor.getString(0));

        }
        Log.e("value",value+" fourty days"+fourtyDAYS+"cmils :"+currentmili);
        Log.e("value__", String.valueOf(value));

        fromDatePickerDialog.getDatePicker().setMinDate(value);


        toDatePickerDialog = new DatePickerDialog(this, new DatePickerDialog.OnDateSetListener() {

            public void onDateSet(DatePicker view, int year, int monthOfYear, int dayOfMonth) {
                Calendar newDate = Calendar.getInstance();
                newDate.set(year, monthOfYear, dayOfMonth);

                savePreference("ToDate", dateFormatter.format(newDate.getTime()));
                ToDateEd.setText(getPreference("ToDate"));
                DataView();

            }

        },newCalendar.get(Calendar.YEAR), newCalendar.get(Calendar.MONTH), newCalendar.get(Calendar.DAY_OF_MONTH));
        toDatePickerDialog.getDatePicker().setMinDate(value);
    }

    @SuppressLint("Range")
    private void OutletAllTableParse()
    {

        OutletID.clear();
        OutletID.add("0");
        OutletName.clear();
        OutletName.add("All");
        Cursor c;

        c = db.rawQuery("SELECT DISTINCT M.outlet_id, O.outlet_name FROM memos M LEFT JOIN outlets O ON(M.outlet_id=O.outlet_id) ORDER BY O.outlet_name COLLATE NOCASE ASC");
//			  c = db.rawQuery("SELECT M.outlet_id, O.outlet_name FROM memos M LEFT JOIN outlets O ON(M.outlet_id=O.outlet_id) GROUP BY M.outlet_id");

//			c = db.rawQuery("SELECT * FROM memos  WHERE market_id='"+marketID+"'  ORDER BY outlet_name COLLATE NOCASE ASC");
//			else
//				c = db.rawQuery("SELECT * FROM outlets ORDER BY outlet_name COLLATE NOCASE ASC");


        if (c != null) {
            if (c.moveToFirst()) {
                do {

                 String outlet_id = c.getString(c.getColumnIndex("outlet_id"));
                    String outlet_name = c.getString(c.getColumnIndex("outlet_name"));
                    OutletID.add(outlet_id);
                    OutletName.add(outlet_name);

                } while (c.moveToNext());
            }
            ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(NcpMemoActivity.this,R.layout.spinner_text, OutletName);
            dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spOutlet.setAdapter(dataAdapter);

            if(!getPreference("OutletIDSave").equalsIgnoreCase("NO PREFERENCE"))
            {
                int pos=Integer.parseInt(getPreference("OutletIDSave"));
                spOutlet.setSelection(pos);
            }


        }

    }

}