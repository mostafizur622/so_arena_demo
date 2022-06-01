package com.arena.smc.sales;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;

import com.arena.smc.adaper.AdapterForCollectedList;
import com.arena.smc.adaper.AdapterForDoctorVisit;
import com.arena.smc.adaper.AdapterForEditCollectedList;
import com.arena.smc.util.ParentActivity;

import android.os.Bundle;
import android.app.Activity;
import android.app.DatePickerDialog;
import android.app.DatePickerDialog.OnDateSetListener;
import android.content.Intent;
import android.database.Cursor;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.KeyEvent;
import android.view.Menu;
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

public class EditCollectedListActivity extends ParentActivity implements  OnClickListener{

    Button buttonLogin;
    ArrayList<HashMap<String, String>> ItemListFromDB = new ArrayList<HashMap<String, String>>();

    AdapterForEditCollectedList adapter;
    ListView list;

    private Button btnBack, btnHome;
    TextView HeaderTitleTv, CodeNoTv;

    static final int DATE_PICKER_ID1 = 1111;
    static final int DATE_PICKER_ID2 = 2222;

    private int year1;
    private int month1;
    private int day1;
    private int year2;
    private int month2;
    private int day2;

    Button FromDateEd,ToDateEd;
    private DatePickerDialog fromDatePickerDialog;
    private DatePickerDialog toDatePickerDialog;

    private SimpleDateFormat dateFormatter;

    DatabaseHandler db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setContentView(R.layout.edit_collection_list);

        TextView txtUser=(TextView)findViewById(R.id.txtUser);
        txtUser.setText(getPreference("UserName"));

        db=new DatabaseHandler(this);

       /* DisplayMetrics dm = new DisplayMetrics();
        getWindowManager().getDefaultDisplay().getMetrics(dm);
        int width=dm.widthPixels/22;


        LinearLayout layout = (LinearLayout)findViewById(R.id.layout4);
        LayoutParams params = new LayoutParams(LayoutParams.MATCH_PARENT,LayoutParams.MATCH_PARENT);
        params.setMargins(width, 0, width, 0);
        layout.setLayoutParams(params);*/

        HeaderTitleTv = (TextView)findViewById(R.id.txtTitleName);
        CodeNoTv = (TextView)findViewById(R.id.txtSOCode);
        HeaderTitleTv.setText("Collected List");
        CodeNoTv.setText(getPreference("FiscalYearID"));
        initiateButtons(btnBack, R.id.btn_back);
        initiateButtons(btnHome, R.id.btn_home);

        FromDateEd = (Button)findViewById(R.id.FromDateEd);
        ToDateEd = (Button)findViewById(R.id.ToDateEd);

        Date today = new Date();

        Calendar calendar = Calendar.getInstance();
        calendar.setTime(today);

        calendar.add(Calendar.MONTH, 1);
        calendar.set(Calendar.DAY_OF_MONTH, 1);
        calendar.add(Calendar.DATE, -1);

        Date lastDayOfMonth = calendar.getTime();

        DateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
        System.out.println("Today            : " + sdf.format(today));
        System.out.println("Last Day of Month: " + sdf.format(lastDayOfMonth));

        String[] parts = sdf.format(lastDayOfMonth).split("/", 3);
        String Month = parts[1];  // 004
        String Year = parts[2];  // 004


        if(getPreference("FromDateCollected").equalsIgnoreCase("NO PREFERENCE"))
            FromDateEd.setText(getCurrentDate());
        else
            FromDateEd.setText(getPreference("FromDateCollected"));

        if(getPreference("ToDateCollected").equalsIgnoreCase("NO PREFERENCE"))
            ToDateEd.setText(getCurrentDate());
        else
            ToDateEd.setText(getPreference("ToDateCollected"));




        dateFormatter = new SimpleDateFormat("yyyy-MM-dd", Locale.US);


       /* LinearLayout ll=(LinearLayout)findViewById(R.id.llLayout);
        ll.setVisibility(View.GONE);*/
        setDateTimeField();
        DataView();


    }

    public void  DataView()
    {

        ItemListFromDB.clear();
        list = (ListView)findViewById(R.id.list);


//		 Cursor c =db.rawQuery("SELECT * FROM payments where outlet_id="+"'"+getPreference("FiscalYearID")+"' AND memo_value!='' ORDER BY _id desc" );
//        Cursor c =db.rawQuery("SELECT * FROM payments where memo_value!='' ORDER BY _id desc" );
        Cursor c =db.rawQuery("SELECT * FROM payments where collect_date>="+"'"+FromDateEd.getText().toString()+"'"+" and collect_date <="+"'"+ToDateEd.getText().toString()+"' and memo_value!='' and is_credit_collection ='1.0' ORDER BY _id desc" );
        if(c!=null)
        {
            if(c.moveToFirst())
            {
                do{
                    HashMap<String,String> map=new HashMap<String,String>();
                    String date=DateFormatedConverter(c.getString(c.getColumnIndex("memo_date")));
                    map.put("_id",c.getString(c.getColumnIndex("_id")));
                    map.put("memo_date",date);
                    map.put("memo_value",c.getString(c.getColumnIndex("memo_value")));
                    map.put("memo_no",c.getString(c.getColumnIndex("memo_no")));
                    map.put("payment_amount",c.getString(c.getColumnIndex("paid_amount")));
                    map.put("inst_type",c.getString(c.getColumnIndex("inst_type")));

                    ItemListFromDB.add(map);

                }while(c.moveToNext());
            }
        }

        TextView txtTotalAmount=(TextView)findViewById(R.id.txtTotal);
        txtTotalAmount.setText("");
        adapter=new AdapterForEditCollectedList(this,ItemListFromDB);
        list.setAdapter(adapter);

    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflate the menu; this adds items to the action bar if it is present.
        getMenuInflater().inflate(R.menu.main, menu);
        return true;
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        // TODO Auto-generated method stub
        if(keyCode==KeyEvent.KEYCODE_BACK)
        {
            Intent idd = new Intent(EditCollectedListActivity.this, SO_AccountEditAllActivity.class);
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

            Intent idd = new Intent(EditCollectedListActivity.this, SO_AccountEditAllActivity.class);
            startActivity(idd);
            finish();
        }

        else if(v.getId()==R.id.btn_home){
            Intent intent = new Intent(EditCollectedListActivity.this, MainActivity.class);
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



    private void setDateTimeField() {
        FromDateEd.setOnClickListener(this);
        ToDateEd.setOnClickListener(this);

        Calendar newCalendar = Calendar.getInstance();
        fromDatePickerDialog = new DatePickerDialog(this, new OnDateSetListener() {

            public void onDateSet(DatePicker view, int year, int monthOfYear, int dayOfMonth) {
                Calendar newDate = Calendar.getInstance();
                newDate.set(year, monthOfYear, dayOfMonth);

                savePreference("FromDateCollected", dateFormatter.format(newDate.getTime()));
                FromDateEd.setText(getPreference("FromDateCollected"));
                DataView();

            }

        },newCalendar.get(Calendar.YEAR), newCalendar.get(Calendar.MONTH), newCalendar.get(Calendar.DAY_OF_MONTH));

        toDatePickerDialog = new DatePickerDialog(this, new OnDateSetListener() {

            public void onDateSet(DatePicker view, int year, int monthOfYear, int dayOfMonth) {
                Calendar newDate = Calendar.getInstance();
                newDate.set(year, monthOfYear, dayOfMonth);

                savePreference("ToDateCollected", dateFormatter.format(newDate.getTime()));
                ToDateEd.setText(getPreference("ToDateCollected"));

//                ToDateEd.setText(dateFormatter.format(newDate.getTime()));
                DataView();

            }

        },newCalendar.get(Calendar.YEAR), newCalendar.get(Calendar.MONTH), newCalendar.get(Calendar.DAY_OF_MONTH));



	       /* Intent idn = new Intent(SO_TargetActivity.this, SO_TargetActivity.class);
			 startActivity(idn);
			 finish();*/
    }


}
