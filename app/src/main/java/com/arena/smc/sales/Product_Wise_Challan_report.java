package com.arena.smc.sales;

import android.annotation.TargetApi;
import android.app.DatePickerDialog;
import android.app.DatePickerDialog.OnDateSetListener;
import android.content.Intent;
import android.database.Cursor;
import android.os.Build;
import android.os.Bundle;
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

import com.arena.smc.adaper.AdapterForPeoductWiseChallan;
import com.arena.smc.util.ParentActivity;
import com.arena.smc.util.TempData;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

public class Product_Wise_Challan_report extends ParentActivity implements OnClickListener {

    private Button btnBack, btnHome;
    TextView HeaderTitleTv, CodeNoTv;

    Button FromDateEd,ToDateEd;
    private DatePickerDialog fromDatePickerDialog;
    private DatePickerDialog toDatePickerDialog;

    private SimpleDateFormat dateFormatter;
    ArrayList<HashMap<String, String>> ItemListFromDB = new ArrayList<HashMap<String, String>>();

    ListView listView;

    static final int DATE_PICKER_ID1 = 1111;
    static final int DATE_PICKER_ID2 = 2222;

    private int year1;
    private int month1;
    private int day1;
    private int year2;
    private int month2;
    private int day2;
    AdapterForPeoductWiseChallan adapter;
    ArrayList<HashMap<String, String>> Data;
    TextView txtTotal;
    DatabaseHandler db;
    double totalSaleValue=0.0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setContentView(R.layout.activity_product__wise__challan_report);

        db=new DatabaseHandler(this);

        TextView txtUser=(TextView)findViewById(R.id.txtUser);
        txtUser.setText(getPreference("UserName"));
        txtTotal=(TextView)findViewById(R.id.txtTotal);


        HeaderTitleTv = (TextView)findViewById(R.id.txtTitleName);
        CodeNoTv = (TextView)findViewById(R.id.txtSOCode);
        HeaderTitleTv.setText("Product Wise Challan Report");
        CodeNoTv.setText(getPreference("FiscalYearID"));

        initiateButtons(btnBack, R.id.btn_back);
        initiateButtons(btnHome, R.id.btn_home);

        DisplayMetrics dm = new DisplayMetrics();
        getWindowManager().getDefaultDisplay().getMetrics(dm);
        int width=dm.widthPixels/23;



        FromDateEd=(Button)findViewById(R.id.FromDateEd);
        ToDateEd=(Button)findViewById(R.id.ToDateEd);
//		btnSearch=(Button)findViewById(R.id.btnSearch);
        listView=(ListView)findViewById(R.id.list);

        LinearLayout PrintLinearLayout = (LinearLayout)findViewById(R.id.PrintLinearLayout);
        PrintLinearLayout.setVisibility(View.GONE);

        Button btnPrint = (Button)findViewById(R.id.btnPrint);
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



        FromDateEd.setText(getCurrentDate());
        ToDateEd.setText(getCurrentDate());

        dateFormatter = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        setDateTimeField();
        DataView();

       /* btnPrint.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View v) {
                // TODO Auto-generated method stub
                String CurrentDate = DateFormatedConverter(getCurrentDate());
                Log.e("CurrentDate--------", CurrentDate);
                Intent idn = new Intent(ReportDailyBonusSalesReport.this, PrintReportDailySalesReportActivity.class);
                idn.putExtra("totalSaleValue",  TempData.TotalSaleValue);
                idn.putExtra("Date",  CurrentDate);
                startActivity(idn);
                finish();

            }
        });
*/

    }






    private void DataView()
    {


        ItemListFromDB.clear();
       /* SELECT cd.product_id, Sum(quantity) as quantity,product_id, count(DISTINCT cd.chalan_id) FROM Challan as c LEFT JOIN challan_details as cd on c.chalan_id=cd.chalan_id where received_date>='10/05/2019' and received_date <='11/07/2019' group by cd.product_id*/
        //Cursor c =myDB.rawQuery("SELECT SUM(sales_qty) as sales_qty,SUM(price) as price,product_id FROM memo_details where memo_date>="+"'"+FromDateEd.getText().toString()+"'"+" and memo_date <="+"'"+ToDateEd.getText().toString()+"' AND price!='' GROUP BY product_id", null);
//		Cursor c =db.rawQuery("SELECT quantity, price, product_id FROM memo_details where memo_date>="+"'"+FromDateEd.getText().toString()+"'"+" and memo_date <="+"'"+ToDateEd.getText().toString()+"' AND price!='' and product_type='0'");
        Cursor c =db.rawQuery("SELECT cd.product_id, Sum(cd.quantity) as quantity,p.product_name, count(DISTINCT cd.chalan_id) as chalan_number FROM Challan as c LEFT JOIN challan_details as cd on c.chalan_id=cd.chalan_id LEFT JOIN products as p on  cd.product_id=p.product_id where strftime('%Y-%m-%d',datetime(substr(c.received_date, 7, 4) || '-' || substr(c.received_date, 4, 2) || '-' || substr(c.received_date, 1, 2))) BETWEEN "+"'"+FromDateEd.getText().toString()+"'"+" and "+"'"+ToDateEd.getText().toString()+"' group by cd.product_id");

        Log.e("QRY","QRY "+"SELECT cd.product_id, Sum(cd.quantity) as quantity,p.product_name, count(DISTINCT cd.chalan_id) as chalan_number FROM Challan as c LEFT JOIN challan_details as cd on c.chalan_id=cd.chalan_id LEFT JOIN products as p on  cd.product_id=p.product_id where strftime('%Y-%m-%d',datetime(substr(c.received_date, 7, 4) || '-' || substr(c.received_date, 4, 2) || '-' || substr(c.received_date, 1, 2))) BETWEEN "+"'"+FromDateEd.getText().toString()+"'"+" and "+"'"+ToDateEd.getText().toString()+"' group by cd.product_id");

        Log.e("COUNT:", ""+c.getCount());
        if (c != null) {
            if (c.moveToFirst()) {
                do {
                    HashMap<String, String> map = new HashMap<String, String>();

                    Log.e("ProductID", ""+c.getString(c.getColumnIndex("product_id")));
                    Log.e("Quantity", "............."+c.getDouble(c.getColumnIndex("quantity")));
                    Log.e("product_name", ""+c.getString(c.getColumnIndex("product_name")));
                    Log.e("chalan_number", ""+c.getString(c.getColumnIndex("chalan_number")));



                    map.put("product_id",c.getString(c.getColumnIndex("product_id")));
                    map.put("product_name",c.getString(c.getColumnIndex("product_name")));
                    map.put("No_of_challan",c.getString(c.getColumnIndex("chalan_number")));
                    map.put("qty",c.getString(c.getColumnIndex("quantity")));
                    ItemListFromDB.add(map);

                } while (c.moveToNext());
            }


        }
        TempData.ReportDailySalesReportPrint = reOrderDailyReport(ItemListFromDB);
        Log.e(" ", "ReportDailySalesReportPrint: "+ TempData.ReportDailySalesReportPrint.toString());
        Log.e(" ", "ItemListFromDB: "+ItemListFromDB.toString());
        txtTotal.setText("");
        adapter=new AdapterForPeoductWiseChallan(Product_Wise_Challan_report.this, reOrderDailyReport(ItemListFromDB));
        listView.setAdapter(adapter);

    }


    int getIndex(String value){
        int pos = -1;
        for(int i=0;i<ItemListFromDB.size();i++)
        {
            HashMap<String, String> map=ItemListFromDB.get(i);
            if(map.get("product_name").equalsIgnoreCase(value))
                pos=i;
        }

        return pos;
    }






    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        // TODO Auto-generated method stub
        if(keyCode== KeyEvent.KEYCODE_BACK)
        {
            Intent idd = new Intent(Product_Wise_Challan_report.this, ReportList.class);
            startActivity(idd);
            finish();
            return true;
        }
        return super.onKeyDown(keyCode, event);

    }

    public void initiateButtons(Button btn, int id)
    {
        btn = (Button) findViewById(id);
        btn.setOnClickListener((OnClickListener) this);
    }

    @Override
    public void onClick(View v) {
        // TODO Auto-generated method stub

        if(v.getId()== R.id.btn_back)
        {

            Intent idd = new Intent(Product_Wise_Challan_report.this, ReportList.class);
            startActivity(idd);
            finish();
        }

        else if(v.getId()== R.id.btn_home){
            Intent intent = new Intent(Product_Wise_Challan_report.this, MainActivity.class);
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
        fromDatePickerDialog = new DatePickerDialog(this, new OnDateSetListener() {

            public void onDateSet(DatePicker view, int year, int monthOfYear, int dayOfMonth) {
                Calendar newDate = Calendar.getInstance();
                newDate.set(year, monthOfYear, dayOfMonth);
                Date date = new Date();
                date.setTime(newDate.getTimeInMillis());
                formateDate_forChallan(date);
                FromDateEd.setText(formateDate_forChallanreport(date));
                DataView();
            }

        },newCalendar.get(Calendar.YEAR), newCalendar.get(Calendar.MONTH), newCalendar.get(Calendar.DAY_OF_MONTH));

        long currentmili = System.currentTimeMillis();
        Long fourtyDAYS =  TimeUnit.DAYS.toMillis(40);
        Long value = currentmili - TimeUnit.DAYS.toMillis(40);

        Log.e("value",value+" fourty days"+fourtyDAYS+"cmils :"+currentmili);
        fromDatePickerDialog.getDatePicker().setMinDate(value);

        toDatePickerDialog = new DatePickerDialog(this, new OnDateSetListener() {

            public void onDateSet(DatePicker view, int year, int monthOfYear, int dayOfMonth) {
                Calendar newDate = Calendar.getInstance();
                newDate.set(year, monthOfYear, dayOfMonth);
                Date date = new Date();
                date.setTime(newDate.getTimeInMillis());
                ToDateEd.setText(formateDate_forChallanreport(date));
                DataView();

            }

        },newCalendar.get(Calendar.YEAR), newCalendar.get(Calendar.MONTH), newCalendar.get(Calendar.DAY_OF_MONTH));



	       /* Intent idn = new Intent(SO_TargetActivity.this, SO_TargetActivity.class);
			 startActivity(idn);
			 finish();*/
    }

}
