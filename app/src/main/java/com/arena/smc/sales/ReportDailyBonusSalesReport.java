package com.arena.smc.sales;

import java.lang.reflect.Array;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;



import java.util.Locale;
import java.util.concurrent.TimeUnit;

import com.arena.print.PrintOfVanStoctActivity;
import com.arena.print.PrintReportDailySalesReportActivity;
import com.arena.smc.adaper.AdapterForDailySalesBonusReport;
import com.arena.smc.adaper.AdapterForDailySalesReport;
import com.arena.smc.adaper.AdapterForLadger;
import com.arena.smc.adaper.AdapterForSalesReport;
import com.arena.smc.util.ParentActivity;
import com.arena.smc.util.TempData;

import android.annotation.TargetApi;
import android.app.Activity;
import android.app.DatePickerDialog;
import android.app.Dialog;
import android.app.DatePickerDialog.OnDateSetListener;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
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
import android.widget.SimpleCursorAdapter;
import android.widget.TextView;
import android.widget.LinearLayout.LayoutParams;

public class ReportDailyBonusSalesReport extends ParentActivity implements  OnClickListener{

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
    AdapterForDailySalesBonusReport adapter;
    ArrayList<HashMap<String, String>> Data;
    TextView txtTotal;
    DatabaseHandler db;
    double totalSaleValue=0.0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setContentView(R.layout.daily_sales_bonus_report);

        db=new DatabaseHandler(this);

        TextView txtUser=(TextView)findViewById(R.id.txtUser);
        txtUser.setText(getPreference("UserName"));
        txtTotal=(TextView)findViewById(R.id.txtTotal);


        HeaderTitleTv = (TextView)findViewById(R.id.txtTitleName);
        CodeNoTv = (TextView)findViewById(R.id.txtSOCode);
        HeaderTitleTv.setText("Product Wise Sales Bonus Report");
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

        //Cursor c =myDB.rawQuery("SELECT SUM(sales_qty) as sales_qty,SUM(price) as price,product_id FROM memo_details where memo_date>="+"'"+FromDateEd.getText().toString()+"'"+" and memo_date <="+"'"+ToDateEd.getText().toString()+"' AND price!='' GROUP BY product_id", null);
//		Cursor c =db.rawQuery("SELECT quantity, price, product_id FROM memo_details where memo_date>="+"'"+FromDateEd.getText().toString()+"'"+" and memo_date <="+"'"+ToDateEd.getText().toString()+"' AND price!='' and product_type='0'");
        Cursor c =db.rawQuery("SELECT quantity, price, product_id, product_type,memo_no,Unit_id,is_bonus FROM memo_details where memo_date>="+"'"+FromDateEd.getText().toString()+"'"+" and memo_date <="+"'"+ToDateEd.getText().toString()+"' and product_type='2'");

        Log.e("QRY","QRY "+"SELECT quantity, price, product_id, product_type,memo_no , Unit_id , is_bonus FROM memo_details where memo_date>="+"'"+FromDateEd.getText().toString()+"'"+" and memo_date <="+"'"+ToDateEd.getText().toString()+"' and product_type='2'");

        Log.e("COUNT:", ""+c.getCount());
        if (c != null) {
            if (c.moveToFirst()) {
                do {


                    Log.e("ProductID", ""+c.getString(2));
                    Log.e("Price", "............."+c.getDouble(1));
                    Log.e("Quantity", ""+c.getString(0));
                    Log.e("product_type", ""+c.getString(3));
                    Log.e("memo_no", ""+c.getString(4));



                    String product_name="";
                    String query1="SELECT product_name from products WHERE product_id='"+ c.getString(2)+"'";
                    Cursor c1=db.rawQuery(query1);
                    if(c1!=null&&c1.getCount()>=1)
                    {
                        if(c1.moveToFirst())
                        {
                            do{
                                product_name=c1.getString(0);
                                // map.put("product_name",c1.getString(0));

                            }while(c1.moveToNext());
                        }
                    }
                    c1.close();


//					int MEMO=0;
                    int MEMO_Count=0;
                    String MEMO_query="SELECT memo_no from memo_details WHERE product_id='"+ c.getString(2)+"' and product_type='2' and memo_date>="+"'"+FromDateEd.getText().toString()+"'"+" and memo_date <="+"'"+ToDateEd.getText().toString()+"'";
                    Cursor c5=db.rawQuery(MEMO_query);
                    MEMO_Count = c5.getCount();
                    Log.e("---MEMO_Count--","---MEMO_Count---"+MEMO_Count);
					/*if(c5!=null&&c5.getCount()>=1)
					{
						if(c5.moveToFirst())
						{
							do{
								 int MEMO2=c5.getInt(0);
								 MEMO = MEMO+MEMO2;
								// map.put("product_name",c1.getString(0));

							}while(c5.moveToNext());
						}
					}*/


                    HashMap<String, String> map = new HashMap<String, String>();


                    double quantity=0;
                    double price=0;

                    if(getIndex(product_name)>=0)
                    {

                        double LIST_QUANTITY=Double.parseDouble(ItemListFromDB.get(getIndex(product_name)).get("qty"));
                        double LIST_Bonus_QTY=Double.parseDouble(ItemListFromDB.get(getIndex(product_name)).get("Bonus_QTY"));
                        double LIST_SALE_VALUE=0.0;

                        if(!ItemListFromDB.get(getIndex(product_name)).get("sale_value").equals(""))
                        {
                            LIST_SALE_VALUE= Double.parseDouble(ItemListFromDB.get(getIndex(product_name)).get("sale_value"));
                        }



                        if(c.getString(3).equalsIgnoreCase("2"))
                        {
//										 double price1= Double.parseDouble(c.getString(1));
                            //int qty1= Integer.parseInt(c.getString(0));
                            double qty1= Double.parseDouble(c.getString(0));

                            Log.e("QUANTITYb3",LIST_Bonus_QTY+" "+qty1);

                            if (c.getInt(6)==3){
                                qty1 = Double.parseDouble(ConvertToDispencer(c.getString(2),qty1+"",c.getString(5)));
                            }
                            double QUANTITY=LIST_Bonus_QTY+qty1;


                            ItemListFromDB.get(getIndex(product_name)).put("qty", "0");
                            ItemListFromDB.get(getIndex(product_name)).put("sale_value", "0");
                            
                                ItemListFromDB.get(getIndex(product_name)).put("Bonus_QTY", String.valueOf(QUANTITY));

                            ItemListFromDB.get(getIndex(product_name)).put("memo_no", ""+MEMO_Count);
                            ItemListFromDB.get(getIndex(product_name)).put("product_id", ""+c.getString(2));
                        }
                        else
                        {
//										 double price1= Double.parseDouble(c.getString(1));
                            double price1= c.getDouble(1);
                            //int qty1= Integer.parseInt(c.getString(0));
                            double qty1= Double.parseDouble(c.getString(0));
                            totalSaleValue=totalSaleValue+(price1*qty1);

                            double QUANTITY=LIST_QUANTITY+qty1;
                            double SAle_Value=LIST_SALE_VALUE+(price1*qty1);

                            ItemListFromDB.get(getIndex(product_name)).put("qty", String.valueOf(QUANTITY));
                            ItemListFromDB.get(getIndex(product_name)).put("sale_value", roundTwoDecimals(SAle_Value));
                            ItemListFromDB.get(getIndex(product_name)).put("Bonus_QTY", "0");

                            ItemListFromDB.get(getIndex(product_name)).put("memo_no", ""+MEMO_Count);
                            ItemListFromDB.get(getIndex(product_name)).put("product_id", ""+c.getString(2));
                        }





                    }

                    else

                    {
                        String Bonus_QTY="0";
                        if(c.getString(3).equalsIgnoreCase("2"))
                        {
                            Bonus_QTY = c.getString(0);

                            map.put("product_id",c.getString(2));
                            map.put("product_name",product_name);
                            map.put("memo_no",""+MEMO_Count);
                            map.put("qty",         "0");

                            if (c.getInt(6)==3)
                                map.put("Bonus_QTY", String.valueOf(ConvertToDispencer(c.getString(2),Bonus_QTY+"",c.getString(5))));
                            else
                            map.put("Bonus_QTY",  Bonus_QTY);
                            if(!c.getString(1).equalsIgnoreCase(""))
                            {
//											 double price1= Double.parseDouble(c.getString(1));
                                double price1= c.getDouble(1);
                                double qty1= Double.parseDouble(c.getString(0));
                                totalSaleValue=totalSaleValue+(price1*qty1);

                                if(!c.getString(1).equalsIgnoreCase("")&&c.getString(1)!=null)
                                    map.put("sale_value",  roundTwoDecimals(price1*qty1));
                            }else
                            {
                                map.put("sale_value",  "0");
                            }
                            ItemListFromDB.add(map);
                        }
                        else
                        {
                            map.put("product_id",c.getString(2));
                            map.put("product_name",product_name);
                            map.put("memo_no",""+MEMO_Count);
                            map.put("qty",         c.getString(0));
                            map.put("Bonus_QTY",  Bonus_QTY);
                            if(!c.getString(1).equalsIgnoreCase(""))
                            {
//											 double price1= Double.parseDouble(c.getString(1));
                                double price1= c.getDouble(1);
                                double qty1= Double.parseDouble(c.getString(0));
                                totalSaleValue=totalSaleValue+(price1*qty1);

                                if(!c.getString(1).equalsIgnoreCase("")&&c.getString(1)!=null)
                                    map.put("sale_value",  roundTwoDecimals(price1*qty1));
                            }else
                            {
                                map.put("sale_value",  "0");
                            }
                            ItemListFromDB.add(map);
                        }



                    }










                } while (c.moveToNext());
            }


        }
        TempData.ReportDailySalesReportPrint = reOrderDailyReport(ItemListFromDB);
        Log.e(" ", "ReportDailySalesReportPrint: "+TempData.ReportDailySalesReportPrint.toString());
        Log.e(" ", "ItemListFromDB: "+ItemListFromDB.toString());
        txtTotal.setText("");
        adapter=new AdapterForDailySalesBonusReport(ReportDailyBonusSalesReport.this, reOrderDailyReport(ItemListFromDB));
        listView.setAdapter(adapter);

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

    int getIndex(String value){
        int pos = -1;
        for(int i=0;i<ItemListFromDB.size();i++)
        {
            HashMap<String,String> map=ItemListFromDB.get(i);
            if(map.get("product_name").equalsIgnoreCase(value))
                pos=i;
        }

        return pos;
    }






    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        // TODO Auto-generated method stub
        if(keyCode==KeyEvent.KEYCODE_BACK)
        {
            Intent idd = new Intent(ReportDailyBonusSalesReport.this, ReportList.class);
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

        if(v.getId()==R.id.btn_back)
        {

            Intent idd = new Intent(ReportDailyBonusSalesReport.this, ReportList.class);
            startActivity(idd);
            finish();
        }

        else if(v.getId()==R.id.btn_home){
            Intent intent = new Intent(ReportDailyBonusSalesReport.this, MainActivity.class);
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
                FromDateEd.setText(dateFormatter.format(newDate.getTime()));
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
                ToDateEd.setText(dateFormatter.format(newDate.getTime()));
                DataView();

            }

        },newCalendar.get(Calendar.YEAR), newCalendar.get(Calendar.MONTH), newCalendar.get(Calendar.DAY_OF_MONTH));



	       /* Intent idn = new Intent(SO_TargetActivity.this, SO_TargetActivity.class);
			 startActivity(idn);
			 finish();*/
    }

}
