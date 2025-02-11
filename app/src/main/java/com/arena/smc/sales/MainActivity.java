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

import com.arena.smc.HelperClass.ChallanPushHelper;
import com.arena.smc.HelperClass.MemoPushHelper;
import com.arena.smc.HelperClass.NcpMemoHelper;
import com.arena.smc.util.AppManager;
import com.arena.smc.util.DatabaseBackManager;
import com.arena.smc.util.ParentActivity;
import com.arena.smc.util.TempData;
import com.arena.smc.util.URL;
import com.google.gson.Gson;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.HashMap;
import java.util.Random;

public class MainActivity extends ParentActivity {

    ImageView btn_OutletAcoount, btn_SOAccount, btn_Deposit, btn_ReturnManagement, btn_ProductReturnNCP, btn_Gift_Issue, btn_Due_List, btnEdit, btnCredit;

    TextView txtMarquee;

    ImageView btnDoctorVisit, btnReport;
    Button btnLogout, btn_backUp;

    Context ctx;
    DatabaseHandler db;
    ImageView btn_Session;

    ChallanPushHelper challanPushHelper;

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
        challanPushHelper = new ChallanPushHelper(MainActivity.this);
        URL = new URL(this);
        ctx = getApplicationContext();

        db = new DatabaseHandler(this);
        getOparatortime();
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

                        if (isInternetOn()) {
                            if (checkWebMemo()) {
                              new AsyncMemo_Table().execute();
                            }else {
                                Toast.makeText(getApplicationContext(), "Please Save All Web Memo First!", Toast.LENGTH_LONG).show();
                            }

                        } else {
                            Intent idn = new Intent(MainActivity.this, OutletAccountActivity.class);
                            startActivity(idn);
                            finish();
                            Toast.makeText(MainActivity.this, "Please turn On Internet TO Sync", Toast.LENGTH_LONG).show();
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



    private boolean checkWebMemo() {
        Cursor count = db.rawQuery("select * from memos_temp");
        count.moveToFirst();
        if (count.getCount()>0 && count!=null){
            return false;
        }
        return true;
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
                MemoPushHelper memoPushHelper = new MemoPushHelper(MainActivity.this);
                ArrayList requestJson= memoPushHelper.Memos();
                for(int i=0;i<requestJson.size();i++)
                {
                    Log.e("request_push_Service", requestJson.get(i).toString());
                    responseMemos= JsonParse.makeServiceCall(url, requestJson.get(i).toString());

                    memoPushHelper.processMemo(responseMemos);
                    Log.e("request_push_Service", responseMemos);

                }

            } catch (Exception e) {
            }

            return null;
        }

        @Override
        protected void onPostExecute(String file_url) {





            pDialog.dismiss();
            try {
                JSONObject challan_list =  challanPushHelper.getPendingAckChallan();
                Log.e("challan_list",challan_list.getJSONArray("challan_list")+"");
                if (challan_list.getJSONArray("challan_list").length()>0){
                    new RecevingAcknowledgment().execute();
                }else {
                    new ProdcutReturn_Table().execute();
                }
            } catch (JSONException e) {
                throw new RuntimeException(e);
            }


        }

    }

    String response="";
    String tempID;
    class ProdcutReturn_Table extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();

            pDialog = new ProgressDialog(MainActivity.this);
            pDialog.setMessage("Product Return updating. Please wait.....");
            pDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            pDialog.setIndeterminate(false);
            pDialog.setCancelable(false);
            pDialog.show();

        }


        @Override
        protected String doInBackground(String... args) {

            try {
                String url=URL.NCPCreatetReturnChallan;

                Log.e("url", url);

                String requestjson = ProductReturnList();
                Log.e("requestjson",requestjson);
                response= JsonParse.makeServiceCall(url, requestjson);

                Log.e("responseCreateNewMarket", ""+response);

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


                    try{

                        if (response != null )
                        {
                            JSONObject jsonObj = new JSONObject(response);
                            JSONObject return_challan=jsonObj.getJSONObject("return_challan");
                            if(return_challan.getString("status").equalsIgnoreCase("1"))
                            {
                                for (int i=0;i<return_challan.getJSONArray("temp_id").length();i++) {
                                    String query = "UPDATE ncp_returns SET isPushed=1 where isPushed=0 and temp_id='"+ return_challan.getJSONArray("temp_id").getString(i)+"'";
                                    db.excQuery(query);
                                    Log.e("NCP Tbl Update",query);
                                }
                                Toast.makeText(MainActivity.this, return_challan.getString("message"), Toast.LENGTH_LONG).show();
                            }

                        }


                    }catch(Exception e){Toast.makeText(MainActivity.this, Constants.SERVER_MESSAGE, Toast.LENGTH_LONG).show();}
                }
            });
            pDialog.dismiss();
            new AsyncNcpMemoPush().execute();
        }
    }

    public String ProductReturnList() throws JSONException {
        JSONArray list = new JSONArray();
        JSONObject parrentObject = new JSONObject();


        Random rnd = new Random();
        int n = 100000 + rnd.nextInt(900000);

        DateFormat dateFormat = new SimpleDateFormat("MMddHHmmss");
        Calendar cal = Calendar.getInstance();

        tempID  ="NCP"+getPreference("SO")+dateFormat.format(cal.getTime());

        db.excQuery("update ncp_returns set temp_id='"+tempID+"' Where isPushed=0 and temp_id is NULL");


        Cursor cursort= db.rawQuery("select DISTINCT temp_id from ncp_returns where isPushed=0");
        Log.e("cursort","select DISTINCT temp_id from ncp_returns where isPushed=0");

        cursort.moveToFirst();
        Log.e("requestjson",cursort.getCount()+"");
        Log.e("cursort","update ncp_returns set temp_id='"+tempID+"' Where isPushed=0 and temp_id='Null'");
        if (cursort.getCount()>0) {

            do{

                String remarks_type="0";
                JSONObject parrentData = new JSONObject();

                Cursor c2 = db.rawQuery("SELECT * FROM ncp_returns WHERE temp_id='"+cursort.getString(0) +"'");
                Log.e("c2","SELECT * FROM ncp_returns WHERE temp_id='"+cursort.getString(0) +"'");


                try {


                    JSONArray challanDetails = new JSONArray();

                    String statusID = "";
                    String challan_date = "";
                    String challan_no = "";
                    String update_at = "";
                    Log.e("return Challan Count:", "" + c2.getCount());
                    String remarks = "";
                    if (c2 != null) {
                        if (c2.moveToFirst()) {
                            do {


                                remarks = c2.getString(c2.getColumnIndex("remarks"));
                                Log.e("product_id......", c2.getString(c2.getColumnIndex("product_id")));
                                JSONObject obChallanDetails = new JSONObject();

                                obChallanDetails.put("product_id", c2.getString(c2.getColumnIndex("product_id")));
                                obChallanDetails.put("quantity", String.valueOf(c2.getDouble(c2.getColumnIndex("quantity"))+c2.getDouble(c2.getColumnIndex("provide_quantity"))));
                                obChallanDetails.put("measurement_unit", c2.getString(c2.getColumnIndex("unit")));
                                obChallanDetails.put("batch_no", c2.getString(c2.getColumnIndex("batch_no")));
                                obChallanDetails.put("expire_date", c2.getString(c2.getColumnIndex("expire_date")));
                                obChallanDetails.put("remarks", c2.getString(c2.getColumnIndex("remarks")));
                                remarks_type= c2.getString(c2.getColumnIndex("remarks_type"));

                                challan_date = c2.getString(c2.getColumnIndex("challan_date"));
                                challan_no = c2.getString(c2.getColumnIndex("challan_no"));
                                update_at = c2.getString(c2.getColumnIndex("updated_at"));
                                challanDetails.put(obChallanDetails);

                                Log.e("Details:", challanDetails.toString());


                            } while (c2.moveToNext());
                        }

                    }


                    if (c2.getCount() >= 1) {
                        parrentData.put("challan_details", challanDetails);
                        parrentData.put("remarks_type", remarks_type);
                        parrentData.put("challan_date", getCurrentDate());
                        parrentData.put("temp_id", cursort.getString(0));
                        parrentData.put("challan_create_time", update_at);
                        parrentData.put("challan_no", challan_no);
                        parrentData.put("store_id", getPreference("Store_Id"));
                        parrentData.put("office_id", getPreference("Office_Id"));


                        list.put(parrentData);


                    }

                } catch (JSONException e) {
                    // TODO Auto-generated catch block
                    e.printStackTrace();
                }
            }while (cursort.moveToNext());

            parrentObject.put("challan_list", list);
            parrentObject.put("mac", getPreference("mac_number"));
            parrentObject.put("so_id", getPreference("SO"));
        }

        Log.e("PRODUCT_RETURN LIST", parrentObject.toString());
        return parrentObject.toString();
    }

    String responsPayment1;
    class AsyncNcpMemoPush extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();

            pDialog = new ProgressDialog(MainActivity.this);
            pDialog.setMessage(" Please wait.....");
            pDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            pDialog.setIndeterminate(false);
            pDialog.setCancelable(false);
            pDialog.show();
        }

        @Override
        protected String doInBackground(String... args) {


            try {

                String url = URL.CREATE_NCP_MEMO;



                NcpMemoHelper mh = new NcpMemoHelper(MainActivity.this);

                responsPayment1 = JsonParse.makeServiceCall(url,mh.generatePushJson().toString());
                Log.e("Ncp_memo_create: ", responsPayment1);
                JSONObject jsonObject=new JSONObject(responsPayment1);
                JSONObject responseObject= jsonObject.getJSONObject("memo");
                if (responseObject.getString("status").equalsIgnoreCase("1")){
                    db.excQuery("update ncp_memo set is_pushed='1' WHERE is_pushed = 0");
                }

            } catch (Exception e) {
            }

            return null;
        }

        @Override
        protected void onPostExecute(String file_url) {

            runOnUiThread(new Runnable() {
                @Override
                public void run() {

                    try {

                        if (responsPayment1 != null) {

                            Log.e("responsPaymentpayment ", responsPayment1);
                            JSONObject jsonObj = new JSONObject(responsPayment1);
                            if (jsonObj.getJSONObject("credit_collection").getString("status").equalsIgnoreCase("1")) {
                                String UpdateQuery = "UPDATE credit_collections SET isPushed=1 WHERE isPushed=0";
                                db.excQuery(UpdateQuery);
                            }

                        } else {
                            Log.e("ServiceHandler", "Couldn't get any data from the url");
                        }


                    } catch (Exception e) {/*Toast.makeText(getApplicationContext(), Constants.SERVER_MESSAGE, 1000).show();*/}

                    pDialog.dismiss();
                }
            });

            new ProdcutReplacementToOutlet_Table().execute();
        }

    }
    class ProdcutReplacementToOutlet_Table extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            pDialog = new ProgressDialog(MainActivity.this);
            pDialog.setMessage("Product Replacement To Outlet. Please wait.....");
            pDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            pDialog.setIndeterminate(false);
            pDialog.setCancelable(false);
            pDialog.show();

        }


        @Override
        protected String doInBackground(String... args) {

            try {
                String url = URL.NCPCOLLECTION;

                Log.e("url12", url);

//				String memo_no1="";

                JSONObject ob = new JSONObject();
                JSONArray arrJson = new JSONArray();

                String query = "SELECT *FROM ncp_returns WHERE isStored=0";
                Cursor c2 = db.rawQuery(query,null);
                int count2 = c2.getCount();

                if (c2 != null) {
                    if (c2.moveToFirst()) {
                        do {
                            try {
                                // Create the JSON object for each record
                                JSONObject ob1 = new JSONObject();

                                // Check if the market_id is null or "null" in string
                                String market_id = c2.getString(2);
                                if ("null".equalsIgnoreCase(market_id)) {
                                    market_id = "";  // Assign an empty string if it's "null"
                                }

                                // Fetch values from the cursor and assign them to variables
                                String outlet_id = c2.getString(3);
                                String challan_no = c2.getString(4);
                                String challan_date = c2.getString(5);
                                String product_id = c2.getString(6);
                                String quantity = c2.getString(8);
                                String provide_quantity = c2.getString(9);
                                String unit = c2.getString(10);
                                String batch_no = c2.getString(11);
                                String expire_date = c2.getString(12);
                                String product_category_id = c2.getString(13);
                                String remarks = c2.getString(14);
                                String isPushed = c2.getString(15);
                                String remarks_type = c2.getString(c2.getColumnIndex("remarks_type"));
                                String updated_at = c2.getString(c2.getColumnIndex("updated_at"));

                                // Fill the JSON object with data
                                ob1.put("so_id", getPreference("SO"));
                                ob1.put("market_id", market_id);
                                ob1.put("outlet_id", outlet_id);
                                ob1.put("challan_no", challan_no);
                                ob1.put("challan_date", challan_date);
                                ob1.put("product_id", product_id);
                                ob1.put("batch_no", batch_no);
                                ob1.put("exp_date", expire_date);
                                ob1.put("unit_id", unit);
                                ob1.put("product_category_id", product_category_id);
                                ob1.put("collected_qty", quantity);
                                ob1.put("return_qty", provide_quantity);
                                ob1.put("remarks", remarks);
                                ob1.put("remarks_type", remarks_type);
                                ob1.put("isPushed", isPushed);
                                ob1.put("challan_create_time", updated_at);

                                // Add the current JSON object to the JSON array
                                arrJson.put(ob1);

                            } catch (JSONException e) {
                                // Log any issues when creating JSON objects
                                Log.e("JSONException", "Error creating JSON object: " + e.getMessage());
                            } catch (Exception e) {
                                // Log any other errors
                                Log.e("Error", "Error processing row: " + e.getMessage());
                            }
                        } while (c2.moveToNext());
                    }
                }

// Now, put the array into the final object
                try {
                    ob.put("ncp_collection", arrJson);
                    ob.put("mac", MAC_Number);
                    ob.put("so_id", getPreference("SO"));
                } catch (JSONException e) {
                    // Log any issues while putting data into the final object
                    Log.e("JSONException", "Error adding to final JSON: " + e.getMessage());
                }

// Log the resulting JSON
                Log.e("ncp_collection", "ncp_collection: " + ob.toString());

                response = JsonParse.makeServiceCall(url, ob.toString());

                Log.e("responseNCP COLLECTION", "" + response);

            } catch (Exception e) {
            }

            return null;
        }

        @Override
        protected void onPostExecute(String file_url) {

            runOnUiThread(new Runnable() {
                @Override
                public void run() {

                    Log.e("response NCP COLLECTION", response);


                    try {

                        if (response != null) {
                            JSONObject jsonObj = new JSONObject(response);
                            JSONObject ncp_collection = jsonObj.getJSONObject("ncp_collection");
                            if (ncp_collection.getString("status").equalsIgnoreCase("1")) {
                                db.excQuery("UPDATE ncp_returns SET isStored=1,isPushed=1");
                            }

                        }
                        pDialog.dismiss();

                    } catch (Exception e) {
                        //pDialog112.dismiss();
                        Toast.makeText(MainActivity.this, Constants.SERVER_MESSAGE, Toast.LENGTH_LONG).show();
                    }
                }
            });

        }
    }
    String challanResponse = "";
    String ExpireDate = "";





    class RecevingAcknowledgment extends AsyncTask<String, String, String> {


        @Override
        protected void onPreExecute() {
            super.onPreExecute();

            pDialog = new ProgressDialog(MainActivity.this);
            pDialog.setMessage(" Please wait.....");
            pDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            pDialog.setIndeterminate(false);
            pDialog.setCancelable(false);
            pDialog.show();
        }

        @Override
        protected String doInBackground(String... args) {
            try {
          JSONObject challan_list =  challanPushHelper.getPendingAckChallan();

                if (challan_list.getJSONArray("challan_list").length()>0) {
                    String url = URL.Challan_Received;
                    challanResponse = JsonParse.makeServiceCall(url,challan_list.toString() );
                    challanPushHelper.processChallanPush(challanResponse);
                }

            } catch (Exception e) {
            }

            return null;
        }

        @Override
        protected void onPostExecute(String file_url) {

            runOnUiThread(new Runnable() {
                @Override
                public void run() {


                    pDialog.dismiss();
                    new ProdcutReturn_Table().execute();
                }
            });





        }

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
