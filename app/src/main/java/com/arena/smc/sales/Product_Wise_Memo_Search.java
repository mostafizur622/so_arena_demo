package com.arena.smc.sales;

import android.annotation.TargetApi;
import android.app.DatePickerDialog;
import android.content.Intent;
import android.database.Cursor;
import android.os.Build;
import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;

import com.arena.smc.adaper.AdpaterForProduct_wise_memo_search;
import com.arena.smc.util.ParentActivity;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

public class Product_Wise_Memo_Search extends ParentActivity implements View.OnClickListener {
    private Button btnBack, btnHome;
    TextView HeaderTitleTv, CodeNoTv;

    Button FromDateEd,ToDateEd,btnSearch;
    ListView listView;

    static final int DATE_PICKER_ID1 = 1111;
    static final int DATE_PICKER_ID2 = 2222;

    private int year1;
    private int month1;
    private int day1;
    private int year2;
    private int month2;
    private int day2;
    AdpaterForProduct_wise_memo_search adapter;
    ArrayList<HashMap<String, String>> Data;
    ArrayList<HashMap<String, String>> listGiftTable;
    Spinner spGift;

    private DatePickerDialog fromDatePickerDialog;
    private DatePickerDialog toDatePickerDialog;

    private SimpleDateFormat dateFormatter;

    DatabaseHandler db;

    ArrayList<HashMap<String,String>> giftItem=new ArrayList<HashMap<String,String>>();
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setContentView(R.layout.activity_product__wise__memo__search);


        db=new DatabaseHandler(this);

        HeaderTitleTv = (TextView)findViewById(R.id.txtTitleName);
        CodeNoTv = (TextView)findViewById(R.id.txtSOCode);
        HeaderTitleTv.setText("Productwise Memo Search");
        CodeNoTv.setText(getPreference("FiscalYearID"));

        initiateButtons(btnBack, R.id.btn_back);
        initiateButtons(btnHome, R.id.btn_home);

        DisplayMetrics dm = new DisplayMetrics();
        getWindowManager().getDefaultDisplay().getMetrics(dm);
        int width=dm.widthPixels/22;


        LinearLayout layout = (LinearLayout)findViewById(R.id.layoutBg);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.MATCH_PARENT);
        params.setMargins(width, 0, width, 0);
        layout.setLayoutParams(params);


        ViewInitializationAndAction();

        TextView txtUser=(TextView)findViewById(R.id.txtUser);
        txtUser.setText(getPreference("UserName"));
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        Intent idd = new Intent(Product_Wise_Memo_Search.this, ReportList.class);
        startActivity(idd);
        finish();
    }

    public void initiateButtons(Button btn, int id)
    {
        btn = (Button) findViewById(id);
        btn.setOnClickListener((View.OnClickListener) this);
    }


    private void ViewInitializationAndAction() {
        // TODO Auto-generated method stub
        FromDateEd=(Button)findViewById(R.id.FromDateEd);
        ToDateEd=(Button)findViewById(R.id.ToDateEd);
        btnSearch=(Button)findViewById(R.id.btnSearch);
        listView=(ListView)findViewById(R.id.list);
        spGift=(Spinner)findViewById(R.id.spGift);

        ArrayList<String> list1 = new ArrayList<String>();

        Cursor c=db.rawQuery("SELECT product_name,product_id FROM  products ");

        //HashMap<String,String> map=new HashMap<String,String>();
        //map.put("product_id","0");
        //map.put("name", "");
        //giftItem.add(map);


        if(c!=null)
        {

            if(c.moveToFirst())
            {
                do{
                    HashMap<String,String> map1=new HashMap<String,String>();
                    map1.put("product_id", c.getString(1));
                    map1.put("name", c.getString(0));
                    giftItem.add(map1);
                    list1.add(c.getString(0));
                }while(c.moveToNext());
            }
        }

        ArrayAdapter<String> dataAdapter1 = new ArrayAdapter<String>(this,
                R.layout.spinner_text, list1);
        dataAdapter1.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spGift.setAdapter(dataAdapter1);

        spGift.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {

            @Override
            public void onItemSelected(AdapterView<?> arg0, View arg1,
                                       int arg2, long arg3) {
                // TODO Auto-generated method stub

                ShowAllData(giftItem.get(arg2).get("product_id"));

            }

            @Override
            public void onNothingSelected(AdapterView<?> arg0) {
                // TODO Auto-generated method stub

            }
        });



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
        String Year = parts[0];  // 004
        String Month = parts[1];  // 004

        FromDateEd.setText(getCurrentDate());
        ToDateEd.setText(getCurrentDate());


////		FromDateEd.setText("01/"+Month+"/"+Year);
//        FromDateEd.setText(Year+"-"+Month+"-01");
//        ToDateEd.setText(sdf.format(lastDayOfMonth));

//	    MSC_Products();
//		 dateFormatter = new SimpleDateFormat("dd/MM/yyyy", Locale.US);
        dateFormatter = new SimpleDateFormat("yyyy-MM-dd", Locale.US);


        setDateTimeField();



        Log.e("Hello", "Hello");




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
                FromDateEd.setText(dateFormatter.format(newDate.getTime()));
                Log.e("","dateFormatter: "+ dateFormatter.format(newDate.getTime()));
                ShowAllData(giftItem.get(spGift.getSelectedItemPosition()).get("product_id"));


            }

        },newCalendar.get(Calendar.YEAR), newCalendar.get(Calendar.MONTH), newCalendar.get(Calendar.DAY_OF_MONTH));

        long currentmili = System.currentTimeMillis();
        Long fourtyDAYS =  TimeUnit.DAYS.toMillis(40);
        Long value = currentmili - TimeUnit.DAYS.toMillis(40);

        Log.e("value",value+" fourty days"+fourtyDAYS+"cmils :"+currentmili);
        fromDatePickerDialog.getDatePicker().setMinDate(value);

        toDatePickerDialog = new DatePickerDialog(this, new DatePickerDialog.OnDateSetListener() {

            public void onDateSet(DatePicker view, int year, int monthOfYear, int dayOfMonth) {
                Calendar newDate = Calendar.getInstance();
                newDate.set(year, monthOfYear, dayOfMonth);
                ToDateEd.setText(dateFormatter.format(newDate.getTime()));

                Log.e("","dateFormatter: "+ dateFormatter.format(newDate.getTime()));

                ShowAllData(giftItem.get(spGift.getSelectedItemPosition()).get("product_id"));


            }

        },newCalendar.get(Calendar.YEAR), newCalendar.get(Calendar.MONTH), newCalendar.get(Calendar.DAY_OF_MONTH));
    }

    @Override
    public void onClick(View v) {

        if(v.getId()==R.id.btn_back)
        {

            Intent idd = new Intent(Product_Wise_Memo_Search.this, ReportList.class);
            startActivity(idd);
            finish();
        }

        else if(v.getId()==R.id.btn_home){
            Intent intent = new Intent(Product_Wise_Memo_Search.this, MainActivity.class);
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


    private void ShowAllData(String ID)
    {
        String FromDate=FromDateEd.getText().toString();
        String EndDate=ToDateEd.getText().toString();


        String query1="";
        String query2="";
        if(!ID.equalsIgnoreCase("0")) {
            //query1="SELECT GI.gift_issue_date,O.outlet_name,P.product_name, GID.quantity, GI.memo_no FROM gift_issue_details GID LEFT JOIN products P ON(GID.product_id=P.product_id) LEFT JOIN outlets O ON(GI.outlet_id=O.outlet_id) LEFT JOIN gift_issue GI ON (GI.gift_issue_id = GID.gift_issue_id)" +"WHERE GI.gift_issue_date between "+"'"+FromDate+"'"+" AND  "+"'"+EndDate+"' AND GID.product_id="+giftItem.get(spGift.getSelectedItemPosition()).get("product_id");
            //else
            //query1="SELECT GI.gift_issue_date,O.outlet_name,P.product_name, GID.quantity, GI.memo_no FROM gift_issue GI LEFT JOIN products P ON(GI.product_id=P.product_id) LEFT JOIN outlets O ON(GI.outlet_id=O.outlet_id) " +"WHERE GI.gift_issue_date between "+"'"+FromDate+"'"+" AND  "+"'"+EndDate+"'";

           /*  query1="SELECT GI.gift_issue_date,O.outlet_name,P.product_name, GID.quantity, GI.memo_no, P.product_id,  GI.gift_issue_id, GI.isPushed FROM gift_issue_details GID INNER JOIN products P ON(GID.product_id=P.product_id) INNER JOIN outlets O ON(GI.outlet_id=O.outlet_id) INNER JOIN gift_issue GI ON (GI.gift_issue_id = GID.gift_issue_id) "+"WHERE GI.gift_issue_date between "+"'"+FromDate+"'"+" AND  "+"'"+EndDate+"' AND GID.product_id="+giftItem.get(spGift.getSelectedItemPosition()).get("product_id") ;
        else
        	query1="SELECT GI.gift_issue_date,O.outlet_name,P.product_name, GID.quantity, GI.memo_no, P.product_id, GI.gift_issue_id, GI.isPushed FROM gift_issue_details GID INNER JOIN products P ON(GID.product_id=P.product_id) INNER JOIN outlets O ON(GI.outlet_id=O.outlet_id) INNER JOIN gift_issue GI ON (GI.gift_issue_id = GID.gift_issue_id) "+"WHERE GI.gift_issue_date between "+"'"+FromDate+"'"+" AND  "+"'"+EndDate+"'" ;
*/
            query1 = "SELECT m.memo_no,m.memo_date,md.product_id,ot.outlet_name ,SUM(case when md.price > 0 and is_bonus!='3' then md.quantity end ) as sales_qty,  ifnull( SUM(case when md.price = 0 and is_bonus!='3' then md.quantity end ), '0') as bonus_qty from memos m inner join memo_details md on md.memo_no=m.memo_no inner join  outlets ot on ot.outlet_id=m.outlet_id where m.memo_date BETWEEN '" + FromDate + "'" + " and " + "'" + EndDate + "' AND md.product_id='" + giftItem.get(spGift.getSelectedItemPosition()).get("product_id") + "' group by m.memo_no,m.memo_date,md.product_id, ot.outlet_name ";
            query2 = "SELECT count(distinct m.outlet_id) as outlet from memo_details as md INNER JOIN memos as m on md.memo_no = m.memo_no where md.product_id='" + giftItem.get(spGift.getSelectedItemPosition()).get("product_id") + "' and m.memo_date BETWEEN '" + FromDate + "'" + " and " + "'" + EndDate + "'";
        } else {
            query1 = "SELECT m.memo_no,m.memo_date,md.product_id,ot.outlet_name ,SUM(case when md.price > 0 and is_bonus!='3' then md.quantity end ) as sales_qty,  ifnull( SUM(case when md.price = 0 and is_bonus!='3' then md.quantity end ), '0') as bonus_qty from memos m inner join memo_details md on md.memo_no=m.memo_no inner join  outlets ot on ot.outlet_id=m.outlet_id where m.memo_date BETWEEN '" + FromDate + "'" + " and " + "'" + EndDate + "' group by m.memo_no,m.memo_date,md.product_id, ot.outlet_name ";
            query2 = "SELECT count(distinct m.outlet_id) as outlet from memo_details as md INNER JOIN memos as m on md.memo_no = m.memo_no where  m.memo_date BETWEEN '" + FromDate + "'" + " and " + "'" + EndDate + "'";
        }
        Cursor  cursor = db.rawQuery(query1);
        Log.e("query1",query1);

        Data= new  ArrayList<HashMap<String, String>>();

        try {

            if (cursor.moveToFirst()) {
                do {
                    HashMap<String, String> map= new HashMap<String, String>();
                    map.put("memo_date", cursor.getString(cursor.getColumnIndex("memo_date")));
                    map.put("memo_no", cursor.getString(cursor.getColumnIndex("memo_no")));
                    map.put("outlet_name", cursor.getString(cursor.getColumnIndex("outlet_name")));
                    map.put("sale_qty", cursor.getString(cursor.getColumnIndex("sales_qty")));
                    map.put("bonus_qty", cursor.getDouble(cursor.getColumnIndex("bonus_qty"))+getBonusqty(cursor.getString(cursor.getColumnIndex("memo_no")),cursor.getString(cursor.getColumnIndex("product_id")))+"");

//	                    map.put("isPushed", cursor.getString(cursor.getColumnIndex("isPushed")));

                    Log.e("map",""+map.toString());
                    Data.add(map);
                } while (cursor.moveToNext());
            }

            adapter=new AdpaterForProduct_wise_memo_search(Product_Wise_Memo_Search.this,Data);
            listView.setAdapter(adapter);


            Log.e("query2",query2);

            Cursor coutlet = db.rawQuery(query2);

            coutlet.moveToFirst();
            if (coutlet.getCount()>0){

                TextView totaloutlet = findViewById(R.id.totaloutlet);
                totaloutlet.setText(coutlet.getString(0 ));
            }


        } finally {
            try { cursor.close(); } catch (Exception ignore) {}
        }



    }

    private double getBonusqty(String memo_no,String Product_id) {
        double quantity = 0.00;
        Cursor c = db.rawQuery("select quantity, Unit_id from memo_details where memo_no='"+memo_no+"' and product_id='"+Product_id+"' and is_bonus='3'");
        c.moveToFirst();
        if (c!=null && c.getCount()>0){
            do {
                quantity=quantity+Double.parseDouble(ConvertToDispencer(Product_id,c.getString(0),c.getString(1)));
            }while (c.moveToNext());
            return quantity;

        }
        return quantity;
    }

    private String ConvertToDispencer(String product_id, String quantity, String measurement_unit_id) {
        if (measurement_unit_id == null || measurement_unit_id.equalsIgnoreCase("null")) {
            return quantity;
        }
        Double quantityd = Double.parseDouble(quantity);
        Double measurement_unit_idd = Double.parseDouble(measurement_unit_id);

        if (measurement_unit_idd == 7) {
            return quantity;
        } else {

            Cursor cursor = db.rawQuery("select qty_in_base from unit_details where product_id='" + product_id + "' and measurement_unit_id ='" + measurement_unit_id + "'");

            cursor.moveToFirst();

            if (cursor.getCount() > 0 && cursor != null) {

                quantityd = quantityd * cursor.getDouble(0);
                cursor.close();
                Log.e("quantityd*",quantityd+"");
                Cursor cursor1 = db.rawQuery("select qty_in_base from unit_details where product_id='" + product_id + "' and measurement_unit_id ='7'");

                cursor1.moveToFirst();

                if (cursor1.getCount() > 0 && cursor1 != null) {

                    quantityd = quantityd / cursor1.getDouble(0);
                    quantityd = Double.parseDouble(ParentActivity.SpecialroundTwoDecimals(quantityd+""));
                    Log.e("quantityd/",quantityd+"");
                }
                cursor1.close();


            }else {
                Cursor cursor1 = db.rawQuery("select qty_in_base from unit_details where product_id='" + product_id + "' and measurement_unit_id ='7'");

                cursor1.moveToFirst();

                if (cursor1.getCount() > 0 && cursor1 != null) {

                    quantityd = quantityd / cursor1.getDouble(0);
                    quantityd = Double.parseDouble(ParentActivity.SpecialroundTwoDecimals(quantityd+""));
                    Log.e("quantityd/",quantityd+"");
                }
                cursor1.close();
            }

            cursor.close();


            return quantityd + "";

        }


    }
}
