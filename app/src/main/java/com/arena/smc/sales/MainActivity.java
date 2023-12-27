package com.arena.smc.sales;

import android.annotation.SuppressLint;
import android.app.ActivityManager;
import android.app.ActivityManager.RunningServiceInfo;
import android.app.AlarmManager;
import android.app.AlertDialog;
import android.app.PendingIntent;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.location.LocationManager;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Bundle;
import android.provider.Settings;
import android.telephony.TelephonyManager;
import android.text.TextUtils;
import android.util.Log;
import android.view.KeyEvent;
import android.view.Menu;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.Window;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.arena.smc.util.AppManager;
import com.arena.smc.util.DatabaseBackManager;
import com.arena.smc.util.ParentActivity;
import com.arena.smc.util.TempData;
import com.arena.smc.util.URL;

import org.json.JSONObject;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.HashMap;

public class MainActivity extends ParentActivity {

    ImageView btn_OutletAcoount, btn_SOAccount, btn_Deposit, btn_ReturnManagement, btn_ProductReturnNCP, btn_Gift_Issue, btn_Due_List, btnEdit, btnCredit;

    TextView txtMarquee;

    ImageView btnDoctorVisit, btnReport;
    Button btnLogout, btn_backUp;

    Context ctx;
    DatabaseHandler db;
    ImageView btn_Session;

    private TextView ecTextView, ocTextView, CashTextView, CreditTextView, NEOTextView;
    private Double totlaCash_received = 0.0;
    private Double totlaCredit = 0.0;

    long last_syn_time;

    ArrayList<String> datelist;
    TelephonyManager telephonyManager;
    String MAC_Number;
    com.arena.smc.util.URL URL ;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setContentView(R.layout.home_screen);
       //  TempData.Flag="0";

        URL = new URL(this);
        ctx = getApplicationContext();

        db = new DatabaseHandler(this);

        MAC_Number = getPreference("mac_number");
        if (!getPreference("last_syn_time").equals("NO PREFERENCE")) {
            last_syn_time = Long.parseLong(getPreference("last_syn_time"));
            long different = AppManager.printDifference(last_syn_time, System.currentTimeMillis());
            if (different > 4) {
                AlertDialog.Builder builder = new AlertDialog.Builder(MainActivity.this);
                builder.setMessage("Your Last Sync is Expired. Please Sync Now")
                        .setCancelable(false)
                        .setPositiveButton("OK", (dialog, id) -> {

                        });
                AlertDialog alert = builder.create();
                alert.show();
            }
        }

        if (!TextUtils.isEmpty(getEditablePreference("editableMemo"))){

            AlertDialog.Builder builder = new AlertDialog.Builder(MainActivity.this);
            builder.setMessage(getEditablePreference("editableMemo")+" This Memos Have editable Permission Please edit this")
                    .setCancelable(false)
                    .setPositiveButton("OK", new DialogInterface.OnClickListener() {
                        public void onClick(DialogInterface dialog, int id) {

                            savePreference("editableMemo","");
                        }
                    });
            AlertDialog alert = builder.create();
            alert.show();
        }

        //------------------------Version Change App Close--------------------------------------
        if (getPreference("Version_Change").equalsIgnoreCase("100")) {
            AlertDialogAppVersion();
        }

        //------------------------End Version Change App Close------------------------------------

        //------------------------ForceDayClose------------------------------------




		/*if(!getPreference("DayClose").equalsIgnoreCase("NO PREFERENCE"))
		{
			Cursor c1 = db.rawQuery("select memo_date from memos where isPushed=0 and editable=0 and from_app=1 ORDER BY _id desc limit 1");
			if(c1.getCount()==0)
			{
				savePreference("DayCloseDate",getCurrentDate());
			}else {
				if (c1 != null) {
					if (c1.moveToFirst()) {
						do {

							String memo_date = c1.getString(0);
							savePreference("DayCloseDate",memo_date);

						} while (c1.moveToNext());
					}
				}
			}


			Log.e("+++++++++++++","------DayCloseDate---------"+getPreference("DayCloseDate"));
			Log.e("+++++++++++++","------getCurrentDate()---------"+getCurrentDate());

			SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
			Date _DayCloseDate = null;
			Date _getCurrentDate = null;
			try {
				_DayCloseDate = sdf.parse(getPreference("DayCloseDate"));
				_getCurrentDate = sdf.parse(getCurrentDate());

				Log.e("----","_DayCloseDate : " + sdf.format(_DayCloseDate));
				Log.e("----","_getCurrentDate : " + sdf.format(_getCurrentDate));

					if (_DayCloseDate.compareTo(_getCurrentDate) < 0)
					{
						if(isInternetOn())
							AlertDialog();
						else
							Toast.makeText(getApplicationContext(), "Open your internet connectivity for closing day!", Toast.LENGTH_LONG).show();
					}

			} catch (ParseException e) {
				e.printStackTrace();
			}

		}*/
        //--------------------------end ForceDayClose-------------------------------

        //----------------------------GPS Tracker Start---------------------------


        datelist = new ArrayList<String>();

        SimpleDateFormat sdf2 = new SimpleDateFormat("dd-MM-yyyy");
        for (int i = 0; i < 7; i++) {
            Calendar calendar = new GregorianCalendar();
            calendar.add(Calendar.DATE, i);
            String day = sdf2.format(calendar.getTime());
            datelist.add(day);
        }

//        String[] Datetest2 = { "13-09-2017 07:28:00", "14-09-2017 07:28:00", "15-09-2017 07:28:00"};

        for (int i = 0; i < datelist.size(); i++) {


            Calendar c = Calendar.getInstance();
            SimpleDateFormat sdf4 = new SimpleDateFormat("dd-MM-yyyy HH:mm");
            String strDate = sdf4.format(c.getTime());

            Log.e("--------date2---------", "" + strDate);
            Log.e("--------date2---------", "" + strDate.substring(14, 16));
            int CurrentTime = Integer.parseInt(strDate.substring(11, 13) + strDate.substring(14, 16));
            Log.e("CurrentTime--------", "" + CurrentTime);
            Log.e("CurrentTime--------", "" + getPreference("end_time"));

            //savePreference("end_time","");

            int EndTime = 0;
            try {
                EndTime = Integer.parseInt(getPreference("end_time").substring(0, 2) + strDate.substring(3, 5));
            } catch (Exception e) {

            }

            Log.e("EndTime---------", "" + EndTime);

            Log.e("Service check()-------", "" + check());

            if (check() != true) {
                if (CurrentTime < EndTime) {

                    Intent intentStart = new Intent(this, MyServiceStart.class);
                    PendingIntent pendingIntentStart = PendingIntent.getService(MainActivity.this, i, intentStart, 0);

                    AlarmManager alarmStart = (AlarmManager) getSystemService(Context.ALARM_SERVICE);

                    try {
//                 		SimpleDateFormat dateFormat = new SimpleDateFormat("dd-MM-yyyy");
                        SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy hh:mm:ss");
//                 		String dateInString = "07-09-2017 16:48:00";
//                 		Date date2 = new Date();
                        String dateInString = datelist.get(i) + " " + getPreference("start_time");
                        Date date = sdf.parse(dateInString);
//                 		Date date = sdf.parse(Datetest2[i]);
                        Log.e("dateInString---------", "" + dateInString);
                        Log.e("date------------", "" + date.getTime());
                        alarmStart.set(AlarmManager.RTC_WAKEUP, date.getTime(), pendingIntentStart);
                    } catch (ParseException e) {
                        // TODO Auto-generated catch block
                        e.printStackTrace();
                    }
                }

            }
        }


        //----------------------------GPS Tracker End---------------------------


        //----------------------------GPS Tracker Stop--------------------------

//        String[] Datetest = { "13-09-2017 07:30:00", "14-09-2017 07:30:00", "15-09-2017 07:30:00"};

        for (int i = 0; i < datelist.size(); i++) {

            Intent intentStop = new Intent(this, MyServiceStop.class);
            PendingIntent pendingIntentStop = PendingIntent.getService(MainActivity.this, i, intentStop, 0);

            AlarmManager alarmStop = (AlarmManager) getSystemService(Context.ALARM_SERVICE);

            try {
//              	SimpleDateFormat dateFormat = new SimpleDateFormat("dd-MM-yyyy");
                SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy hh:mm:ss");
//          		String dateInString = "07-09-2017 16:48:00";
//              	Date date2 = new Date();
                String dateInString = datelist.get(i) + " " + getPreference("end_time");
                Date date = sdf.parse(dateInString);
//              	Date date = sdf.parse(Datetest[i]);
                Log.e("dateInString------", "" + dateInString);
                Log.e("date------------", "" + date.getTime());
                alarmStop.set(AlarmManager.RTC_WAKEUP, date.getTime(), pendingIntentStop);

            } catch (ParseException e) {
                // TODO Auto-generated catch block
                e.printStackTrace();
            }

        }


     // isMyServiceRunning(GPSUpdateService.class, MainActivity.this);
//        check();


        //----------------------------GPS Tracker End---------------------------


        startService(new Intent(this, TimerService.class));

        final LocationManager manager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);
        if (!manager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
            buildAlertMessageNoGps();
        }

        ecTextView = (TextView) findViewById(R.id.ecTextView);
        ocTextView = (TextView) findViewById(R.id.ocTextView);
        NEOTextView = (TextView) findViewById(R.id.NEOTextView);
        CashTextView = (TextView) findViewById(R.id.CashTextView);
        CreditTextView = (TextView) findViewById(R.id.CreditTextView);

        Cursor cursorneo = db.rawQuery("SELECT count(_id) as num  FROM outlet_visit WHERE  date(updated_at)='" + getCurrentDate() + "' AND ispushed != '3'");

        cursorneo.moveToFirst();
        if (cursorneo.getCount() > 0) {

            NEOTextView.setText(cursorneo.getString(0));
        }


        Cursor cursor = db.rawQuery("SELECT cash_received, credit_amount FROM memos where memo_date=" + "'" + getCurrentDate() + "'");
        Log.e("Count", "" + cursor.getCount());
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                do {
                    Double cash_received = cursor.getDouble(0);
                    Double credit_amount = cursor.getDouble(1);
                    totlaCash_received = totlaCash_received + cash_received;
                    totlaCredit = totlaCredit + credit_amount;
                } while (cursor.moveToNext());
            }
        }
        ecTextView.setText(cursor.getCount() + "");


//		roundTwoDecimals(sum)

        CashTextView.setText(roundTwoDecimals(totlaCash_received) + "");
        CreditTextView.setText(roundTwoDecimals(totlaCredit) + "");

		/*CashTextView.setText(totlaCash_received+"");
		CreditTextView.setText(totlaCredit+"");*/

        Cursor ocCursor = db.rawQuery("SELECT count(*) FROM memos where memo_date=" + "'" + getCurrentDate() + "' GROUP BY outlet_id");
        ocTextView.setText(ocCursor.getCount() + "");
        // turnGPSOn();
        TextView txtUser = (TextView) findViewById(R.id.txtUser);
        txtUser.setText(getPreference("UserName"));

        savePreference("MainActivity", "MainScreen");

        txtMarquee = (TextView) findViewById(R.id.txtMarquee);


        btn_OutletAcoount = (ImageView) findViewById(R.id.btn_OutletAcoount);
        btn_SOAccount = (ImageView) findViewById(R.id.btn_SOAccount);
        btn_Deposit = (ImageView) findViewById(R.id.btn_Deposit);
        btn_ReturnManagement = (ImageView) findViewById(R.id.btn_ReturnManagement);
        btn_ProductReturnNCP = (ImageView) findViewById(R.id.btn_ProductReturnNCP);

        btnDoctorVisit = (ImageView) findViewById(R.id.btnDoctorVisit);
        btnReport = (ImageView) findViewById(R.id.btnReport);
        btn_Gift_Issue = (ImageView) findViewById(R.id.btn_Gift_Issue);
        btn_Due_List = (ImageView) findViewById(R.id.btn_Due_List);
        btnCredit = (ImageView) findViewById(R.id.btnCredit);
        btnEdit = (ImageView) findViewById(R.id.btnEdit);

        btnLogout = (Button) findViewById(R.id.btnLogout);
        btnLogout.setVisibility(View.VISIBLE);
        btnLogout.setOnClickListener(new OnClickListener() {

            @SuppressLint("NewApi")
            @Override
            public void onClick(View v) {
                // TODO Auto-generated method stub

                savePreference("MainActivity", "");


                startActivity(new Intent(MainActivity.this, LoginActivity.class));
//               finish();
                finishAffinity();

            }
        });


        btn_Session = (ImageView) findViewById(R.id.btn_Session);

        btn_Session.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View arg0) {
                // TODO Auto-generated method stub

                Intent idn = new Intent(MainActivity.this, SessionListActivity.class);
                startActivity(idn);
                finish();
            }
        });


        Cursor c = db.rawQuery("SELECT * FROM marquee");
        if (c != null) {
            if (c.moveToFirst()) {
                do {

                    String marquee_name = c.getString(c.getColumnIndex("marquee_name"));
                    txtMarquee.setText(marquee_name);

                } while (c.moveToNext());
            }
        }

        txtMarquee.setSelected(true);  // Set focus to the textview

        btn_OutletAcoount.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View arg0) {
                // TODO Auto-generated method stub

                if (checkMemo()){

                    if (isInternetOn()){
                        new AsyncMemo_Table().execute();

                    }else {
                        Intent idn = new Intent(MainActivity.this, OutletAccountActivity.class);
                        startActivity(idn);
                        finish();
                        Toast.makeText(MainActivity.this,"Please turn On Internet TO Sync",Toast.LENGTH_LONG).show();
                    }

                }else {
                    Intent idn = new Intent(MainActivity.this, OutletAccountActivity.class);
                    startActivity(idn);
                    finish();
                }

            }
        });

        btn_SOAccount.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View arg0) {
                // TODO Auto-generated method stub

                Intent idn = new Intent(MainActivity.this, SO_AccountActivity.class);
                startActivity(idn);
                finish();
            }
        });

        btn_ReturnManagement.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View arg0) {
                // TODO Auto-generated method stub

                Intent idn = new Intent(MainActivity.this, SyncActivity.class);
                idn.putExtra("ActivityFrom", "Main");
                startActivity(idn);
                finish();
            }
        });

        btn_ProductReturnNCP.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View arg0) {
                // TODO Auto-generated method stub

                Intent idn = new Intent(MainActivity.this, SO_Product_Return_NCP_ListActivity.class);
                startActivity(idn);
                finish();
            }
        });


        btn_Deposit.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View arg0) {
                // TODO Auto-generated method stub

                Intent idn = new Intent(MainActivity.this, DepositActivity.class);
                startActivity(idn);
                finish();
            }
        });


        btnDoctorVisit.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View arg0) {
                // TODO Auto-generated method stub

                Intent idn = new Intent(MainActivity.this, Doctor_Visit.class);
                startActivity(idn);
                finish();
            }
        });
        btn_Gift_Issue.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View arg0) {
                // TODO Auto-generated method stub

                Intent idn = new Intent(MainActivity.this, GiftIssueActivity.class);
                startActivity(idn);
                finish();
            }
        });
        btnReport.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View arg0) {
                // TODO Auto-generated method stub

                Intent idn = new Intent(MainActivity.this, ReportList.class);
                startActivity(idn);
                finish();
            }
        });


        btn_Due_List.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View arg0) {
                // TODO Auto-generated method stub

                Intent idn = new Intent(MainActivity.this, CollectedDueListActivity.class);
                startActivity(idn);
                finish();
            }
        });

        btnCredit.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View arg0) {
                // TODO Auto-generated method stub

                Intent idn = new Intent(MainActivity.this, CreditListActivity.class);
                startActivity(idn);
                finish();
            }
        });

        btnEdit.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View arg0) {
                // TODO Auto-generated method stub
                Intent idn = new Intent(MainActivity.this, SO_AccountEditAllActivity.class);
                startActivity(idn);
                finish();
            }
        });

        btn_backUp = (Button) findViewById(R.id.btn_backUp);
        btn_backUp.setVisibility(View.GONE);
        btn_backUp.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View arg0) {
                DatabaseBackManager.setBackUp(MainActivity.this);

            }
        });


    }

    private boolean checkMemo() {

        Cursor count = db.rawQuery("Select count(_id) from memos where isPushed='0'");

        count.moveToFirst();
        if (count.getInt(0)>=10){
            return true;
        }

                return false;
    }


    String responseMemos="";
    class AsyncMemo_Table extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();

            pDialog = new ProgressDialog(MainActivity.this);
            pDialog.setMessage(" Updating memo. Please wait.....");
            pDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            pDialog.setIndeterminate(false);
            pDialog.setCancelable(false);
            pDialog.show();
        }

        @Override
        protected String doInBackground(String... args) {

            //Log.e("HHHHHHHHHHHHHHHHHHH","*************MEMOS()**===***" +Memos());
            try {
                String url=URL.Memos;
                Log.e("request_push_Service_memo", "inMemo");
                ArrayList requestJson= Memos();
                for(int i=0;i<requestJson.size();i++)
                {
                    Log.e("request_push_Service", requestJson.get(i).toString());
                    responseMemos= JsonParse.makeServiceCall(url, requestJson.get(i).toString());
                    Log.e("request_push_Service", responseMemos);

                }

            } catch (Exception e) {
            }

            return null;
        }

        @Override
        protected void onPostExecute(String file_url) {



                    try{
                        if (responseMemos !=null)
                        {
                            JSONObject jsonMemo = new JSONObject(responseMemos);
                            JSONObject jsonObjMemo = jsonMemo.getJSONObject("memo");
                            Log.e("STATUS_push", jsonObjMemo.getString("status"));

                            if(jsonObjMemo.getString("status").equalsIgnoreCase("1"))
                            {
                                //IMPEMENT IN NEXT VERSION
                                //String queryMemoUpdte="UPDATE memos SET isPushed=1 WHERE isPushed=0 AND memo_no='"+memo_no+"'";
                                String queryMemoUpdte="UPDATE memos SET isPushed=1 WHERE isPushed=0";
                                Log.e("queryMemoUpdte_push", queryMemoUpdte);
                                db.excQuery(queryMemoUpdte);
                            }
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

    public ArrayList Memos()
    {
       ArrayList ItemListFromDB = new ArrayList();
        String MemosJsonValue2="", MemosJsonValue1="",MemosJsonValue="";
        String MemosDetailsJsonValue2="", MemosDetailsJsonValue1="",MemosDetailsJsonValue="";
        ArrayList jsonWhole= new ArrayList();

        Log.e("SharePref In memo","............."+getPreference("PushUnPushed"));

        if(getPreference("PushUnPushed").equalsIgnoreCase("NO PREFERENCE"))
        {
            db.excQuery("UPDATE memos SET isPushed=0 WHERE isPushed=1");
        }

        SQLiteDatabase db1 = db.getReadableDatabase();

        Cursor c6 = db1.rawQuery("SELECT * FROM memos WHERE isPushed=0 AND market_id NOT LIKE 'MK%' AND outlet_id NOT LIKE 'O%'",null);
        Log.e("MemoCount:", "............."+c6.getCount()+" "+"SELECT * FROM memos WHERE isPushed=0 AND market_id NOT LIKE 'MK%' AND outlet_id NOT LIKE 'O%'");
        if (c6 != null) {
            if (c6.moveToFirst()) {
                do {
                    String memo_no = c6.getString(c6.getColumnIndex("memo_no"));
                    //String memo_date = c6.getString(c6.getColumnIndex("memo_date"));
                    String memo_date = c6.getString(c6.getColumnIndex("updated_at"));
                    String outlet_id = c6.getString(c6.getColumnIndex("outlet_id"));
                    String market_id = c6.getString(c6.getColumnIndex("market_id"));
                    String gross_value = c6.getString(c6.getColumnIndex("gross_value"));
                    String cash_received = c6.getString(c6.getColumnIndex("cash_received"));
                    String credit_amount = c6.getString(c6.getColumnIndex("credit_amount"));
                    String is_active = c6.getString(c6.getColumnIndex("is_active"));
                    String Latitude = ""+c6.getDouble(c6.getColumnIndex("Latitude"));
                    String Longitude = ""+c6.getDouble(c6.getColumnIndex("Longitude"));
                    String total_discount = c6.getString(c6.getColumnIndex("total_discount"));
                    Cursor c7 = db.rawQuery("SELECT * FROM memo_details WHERE memo_no='"+memo_no+"'");
                    if (c7 != null) {
                        if (c7.moveToFirst()) {
                            do {
                                String memo_id = c7.getString(c7.getColumnIndex("memo_no"));
                                String product_id = c7.getString(c7.getColumnIndex("product_id"));
                                String current_inventory_id = c7.getString(c7.getColumnIndex("current_inventory_id"));
                                String product_type = c7.getString(c7.getColumnIndex("product_type"));
                                String sales_qty = c7.getString(c7.getColumnIndex("quantity"));
                                String price = c7.getString(c7.getColumnIndex("price"));
                                String discount_type = c7.getString(c7.getColumnIndex("discount_type"));
                                String policy_type = c7.getString(c7.getColumnIndex("policy_type"));
                                String Unit_id = c7.getString(c7.getColumnIndex("Unit_id"));
                                String discount_amount = c7.getString(c7.getColumnIndex("discount_amount"));
                                String product_price_id = "";
                                String  bonus_product_id= c7.getString(c7.getColumnIndex("bonus_id"));
                                String measurement_unit_id ="0";
                                String bonus_qty ="0";
                                String bonus_inventory_id ="0";
                                product_price_id ="0";
                                String selected_set = c7.getString(c7.getColumnIndex("selected_set"));
                                String provided_qty = c7.getString(c7.getColumnIndex("provided_qty"));

                                HashMap<String, String> product_list_map = new HashMap<String, String>();
                                product_list_map.put("memo_id",memo_id);
                                product_list_map.put("product_id",product_id);
                                product_list_map.put("current_inventory_id",current_inventory_id);
                                product_list_map.put("product_type",product_type);
                                product_list_map.put("sales_qty",sales_qty);


                                product_list_map.put("selected_set",selected_set);
                                product_list_map.put("provided_qty",provided_qty);

                                if(price.equalsIgnoreCase(""))
                                    product_list_map.put("price","0");
                                else
                                    product_list_map.put("price",price);


                                product_list_map.put("product_price_id",product_price_id);
                                product_list_map.put("bonus_product_id",bonus_product_id);
                                product_list_map.put("measurement_unit_id",measurement_unit_id);
                                product_list_map.put("bonus_qty",bonus_qty);
                                product_list_map.put("bonus_inventory_id",bonus_inventory_id);
                                product_list_map.put("product_price_id",product_price_id);
                                product_list_map.put("discount_type", discount_type);
                                product_list_map.put("discount_amount", discount_amount);
                                product_list_map.put("Unit_id", Unit_id);
                                product_list_map.put("policy_type", policy_type);
                                ItemListFromDB.add(product_list_map);

                            } while (c7.moveToNext());

                        }
                    }

                    MemosJsonValue = PushServices.memos_Json(MAC_Number,memo_no, memo_date,  getPreference("SO"), outlet_id, market_id, getPreference("Territory_Id"), gross_value, cash_received, Latitude, Longitude, total_discount, ItemListFromDB,getPreference("Child_Territory_Id"));
                    jsonWhole.add(MemosJsonValue);
                    ItemListFromDB.clear();
                } while (c6.moveToNext());
            }
        }



        Log.e("EEEEEEEEEEEEEEEEEEEE", "EEEEEEEEEEEEEEEEEEEEEE jsonWhole "+jsonWhole.toString());

        return jsonWhole;
    }
    public void TestingTable() {

        String TEST = "create table "
                + "Test" + " ("
                + "id" + " integer primary key autoincrement, "
                + "date" + " text not null )";
        myDB.execSQL(TEST);

        String insert1 = "INSERT INTO Test VALUES('2017-05-01')";
        myDB.execSQL(insert1);

        String query = "";

    }


    public void turnGPSOn() {
        Intent intent = new Intent("android.location.GPS_ENABLED_CHANGE");
        intent.putExtra("enabled", true);
        MainActivity.this.sendBroadcast(intent);

        Log.e("Called", "gps function");

        String provider = Settings.Secure.getString(ctx.getContentResolver(), Settings.Secure.LOCATION_PROVIDERS_ALLOWED);
        if (!provider.contains("gps")) { //if gps is disabled
            final Intent poke = new Intent();
            poke.setClassName("com.android.settings", "com.android.settings.widget.SettingsAppWidgetProvider");
            poke.addCategory(Intent.CATEGORY_ALTERNATIVE);
            poke.setData(Uri.parse("3"));
            MainActivity.this.sendBroadcast(poke);
        }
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
        if (keyCode == KeyEvent.KEYCODE_BACK) {
			/*Intent idd = new Intent(MainActivity.this, SO_AccountActivity.class);
			startActivity(idd);
			finish();*/
            return true;
        }
        return super.onKeyDown(keyCode, event);

    }


    private boolean isMyServiceRunning(Class<?> serviceClass, Context context) {
        ActivityManager manager = (ActivityManager) context.getSystemService(Context.ACTIVITY_SERVICE);
        for (RunningServiceInfo service : manager.getRunningServices(Integer.MAX_VALUE)) {
            if (serviceClass.getName().equals(service.service.getClassName())) {
                Log.i("Service already", "running");
                return true;
            }
        }
        Log.i("Service not", "running");
        return false;
    }


    public boolean check() {
        ActivityManager manager = (ActivityManager) getSystemService(ACTIVITY_SERVICE);
        for (RunningServiceInfo service : manager.getRunningServices(Integer.MAX_VALUE)) {

//    			Log.e("kkkkkkkkkkkkkkkkkkkkkkkkkkkkkk","----"+service.service.getClassName());

            if ("com.arena.smc.sales.GPSUpdateService".equals(service.service.getClassName())) {
//                	  Log.e("Service already","running");
                return true;
            }
              /*  else
                	Log.e("Service not","running");*/
        }
        return false;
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


    public void AlertDialog() {
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(this);
        builder.setMessage("Do You want to close day?")
                .setCancelable(false)
                .setPositiveButton("YES", new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int id) {
                        dialog.cancel();


                        String DayCloseDate = getPreference("DayCloseDate");
                        Log.e("DayCloseDateTime", DayCloseDate);

                        savePreference("DayClose", DayCloseDate + " " + getCurrentTime());
                        savePreference("DayCloseAMPM", DayCloseDate + " " + getCurrentTimeAMPM());

                        Intent in = new Intent(MainActivity.this, SyncActivity.class);
                        in.putExtra("ActivityFrom", "DayClose");
                        startActivity(in);
                        finish();
                    }


                });
				/*.setNegativeButton("NO", new DialogInterface.OnClickListener() {
					public void onClick(DialogInterface dialog, int id) {
						//  Action for 'NO' Button
						dialog.cancel();
					}
				});*/

        //Creating dialog box
        android.app.AlertDialog alert = builder.create();
        //Setting the title manually
        alert.setTitle("Day Close Alert!");
        alert.show();
    }

    public void AlertDialogAppVersion() {
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(this);
        builder.setMessage("You can only push to server. Please, Install the new version!")
                .setCancelable(false)
                .setPositiveButton("YES", new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int id) {
                        dialog.cancel();


                        Intent in = new Intent(MainActivity.this, SyncActivity.class);
                        in.putExtra("ActivityFrom", "Main");
                        startActivity(in);
                        finish();
                    }


                });
				/*.setNegativeButton("NO", new DialogInterface.OnClickListener() {
					public void onClick(DialogInterface dialog, int id) {
						//  Action for 'NO' Button
						dialog.cancel();
					}
				});*/

        //Creating dialog box
        android.app.AlertDialog alert = builder.create();
        //Setting the title manually
        alert.setTitle(TempData.APP_VERSION);
        alert.show();
    }

}
