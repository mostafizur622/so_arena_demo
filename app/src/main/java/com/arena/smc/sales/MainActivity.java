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
import com.arena.smc.sales.productRecquisition.ProductRequisitionEditCopy;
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

    ImageView btn_OutletAcoount, btn_SOAccount, btn_Deposit, btn_ReturnManagement, btn_ProductReturnNCP, btn_Gift_Issue, btn_Due_List, btnEdit, btnCredit,productRequisition;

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
    ArrayList<HashMap<String, String>> ItemListFromDB = new ArrayList<HashMap<String, String>>();
    String memo_no = "";
    static String StoreId = "";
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
        StoreId = getPreference("Store_Id");

        btn_OutletAcoount = (ImageView) findViewById(R.id.btn_OutletAcoount);
        btn_SOAccount = (ImageView) findViewById(R.id.btn_SOAccount);
        btn_Deposit = (ImageView) findViewById(R.id.btn_Deposit);
        btn_ReturnManagement = (ImageView) findViewById(R.id.btn_ReturnManagement);
        productRequisition = (ImageView) findViewById(R.id.btnProductRequisition);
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
        productRequisition.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View arg0) {
                // TODO Auto-generated method stub

                Intent idn = new Intent(MainActivity.this, ProductRequisitionEditCopy.class);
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
                        new AsyncTradeOfferPolicy().execute();

                    } catch (Exception e) {
                        //pDialog112.dismiss();
                        Toast.makeText(MainActivity.this, Constants.SERVER_MESSAGE, Toast.LENGTH_LONG).show();
                    }
                }
            });

        }
    }
    class AsyncTradeOfferPolicy extends AsyncTask<String, String, String> {
        String responseMain = "";

        @Override
        protected void onPreExecute() {
            super.onPreExecute();

            pDialog = new ProgressDialog(MainActivity.this);
            pDialog.setMessage("Trade Offer Policy Loading Please wait.....");
            pDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            pDialog.setIndeterminate(false);
            pDialog.setCancelable(false);
            pDialog.show();
        }


        @Override
        protected String doInBackground(String... args) {
            try {
                String url = URL.TradeOfferPolicy;
                JSONObject ob = new JSONObject();
                try {
                    ob.put("so_id", getPreference("SO"));

                } catch (JSONException e) {
                    // TODO Auto-generated catch block
                    e.printStackTrace();
                    Log.e("Jsone", e.getMessage());
                }

                responseMain = JsonParse.makeServiceCall(url, ob.toString());
                Log.e("TradeOfferPolicy", "response: " + responseMain);
                JSONObject jsonObject=new JSONObject(responseMain.toString());
                JSONArray array=jsonObject.getJSONArray("policy_data");
                for (int i =0 ; i<array.length();i++){
                    JSONObject policyOBject=array.getJSONObject(i);
                    String policyId=policyOBject.getString("policy_id");
                    String bonusApplicable=policyOBject.getString("policy_applicable");
                    Log.e("policyId",policyId);
                    Log.e("bonusApplicable",bonusApplicable);
                    String queryUpdateTable = "UPDATE " + "Policy_Table" + " SET " + "bonus_applicable" + "='" + bonusApplicable + "'  WHERE " + "policy_id" + "='" + policyId + "'";
                    db.excQuery(queryUpdateTable);
                }

            }
            catch (Exception e) {
            }


            return null;
        }


        @Override
        protected void onPostExecute(String file_url) {

            runOnUiThread(new Runnable() {
                @Override
                public void run() {

                }
            });
            pDialog.dismiss();
            new AsyncMemo_Table_LOG().execute();
        }
    }

    class AsyncMemo_Table_LOG extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {

            super.onPreExecute();
            pDialog = new ProgressDialog(MainActivity.this);
            pDialog.setMessage(" Updating memo_LOG. Please wait.....");
            pDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            pDialog.setIndeterminate(false);
            pDialog.setCancelable(false);
            pDialog.show();
        }

        @Override
        protected String doInBackground(String... args) {

            //Log.e("HHHHHHHHHHHHHHHHHHH","*************MEMOS()**===***" +Memos());
            try {
                // String url=URL.Memos;
                String url = URL.DELETED_MEMO_LOG;

                JSONObject requestJson = Memos_LOG();

                Log.e("listsize", requestJson.toString() + "");

                Log.e("request_push_Service", requestJson.toString());

                responseMemos = JsonParse.makeServiceCall(url, requestJson.toString());

                Log.e("response_push_service", responseMemos);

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

                    try {
                        if (responseMemos != null) {
                            JSONObject jsonMemo = new JSONObject(responseMemos);
                            JSONObject jsonObjMemo = jsonMemo.getJSONObject("memo");
                            Log.e("STATUS_push", jsonObjMemo.getString("status"));

                            if (jsonObjMemo.getString("status").equalsIgnoreCase("1")) {
                                //IMPEMENT IN NEXT VERSION
                                //String queryMemoUpdte="UPDATE memos SET isPushed=1 WHERE isPushed=0 AND memo_no='"+memo_no+"'";
                                String queryMemoUpdte = "UPDATE memos_LOG SET isPushed=1 WHERE isPushed=0";
                                String delete = "UPDATE memos_LOG SET isPushed=1 WHERE isPushed=0";
                                Log.e("queryMemoUpdte_push", queryMemoUpdte);
                                db.excQuery(queryMemoUpdte);
                            }
                        } else {
                            Log.e("ServiceHandler", "Couldn't get any data from the url");
                        }
                    } catch (Exception e) {/*Toast.makeText(getApplicationContext(), Constants.SERVER_MESSAGE, 1000).show();*/}
                }
            });

            pDialog.dismiss();

            new AsyncDeleteMemo_Table().execute();

        }

    }

    public JSONObject Memos_LOG() throws JSONException {
        ItemListFromDB.clear();
        String MemosJsonValue2 = "", MemosJsonValue1 = "", MemosJsonValue = "";
        String MemosDetailsJsonValue2 = "", MemosDetailsJsonValue1 = "", MemosDetailsJsonValue = "";
        JSONArray jsonWhole = new JSONArray();

        Log.e("SharePref In memo", "............." + getPreference("PushUnPushed"));

        if (getPreference("PushUnPushed").equalsIgnoreCase("NO PREFERENCE")) {
            db.excQuery("UPDATE memos SET isPushed=0 WHERE isPushed=1");
        }

        Cursor c6 = db.rawQuery("SELECT * FROM memos_LOG WHERE isPushed=0 AND market_id NOT LIKE 'MK%' AND outlet_id NOT LIKE 'O%'");
        Log.e("MemoCount:", "............." + c6.getCount());
        if (c6 != null) {
            if (c6.moveToFirst()) {
                do {
                    memo_no = c6.getString(c6.getColumnIndex("memo_no"));
                    //String memo_date = c6.getString(c6.getColumnIndex("memo_date"));
                    String memo_date = c6.getString(c6.getColumnIndex("updated_at"));
                    String outlet_id = c6.getString(c6.getColumnIndex("outlet_id"));
                    String market_id = c6.getString(c6.getColumnIndex("market_id"));
                    String gross_value = c6.getString(c6.getColumnIndex("gross_value"));
                    String cash_received = c6.getString(c6.getColumnIndex("cash_received"));
                    String credit_amount = c6.getString(c6.getColumnIndex("credit_amount"));
                    String is_active = c6.getString(c6.getColumnIndex("is_active"));
                    String Latitude = "" + c6.getDouble(c6.getColumnIndex("Latitude"));
                    String Longitude = "" + c6.getDouble(c6.getColumnIndex("Longitude"));
                    String delete_time = "" + c6.getString(c6.getColumnIndex("delete_time"));
                    String start_time= c6.getString(c6.getColumnIndex(Constants.MEMO_START_TIME));
                    String end_time = c6.getString(c6.getColumnIndex(Constants.MEMO_END_TIME));
                    String isDeleted = "" + c6.getString(c6.getColumnIndex("isDeleted"));
                    String temp_id = "" + c6.getString(c6.getColumnIndex("temp_id"));
                    Cursor c7 = db.rawQuery("SELECT * FROM memo_details_LOG WHERE memo_no='" + memo_no + "' and memo_pid='" + c6.getString(0) + "'");
                    if (c7 != null) {
                        if (c7.moveToFirst()) {
                            do {
                                String memo_id = c7.getString(c7.getColumnIndex("memo_no"));
                                String product_id = c7.getString(c7.getColumnIndex("product_id"));
                                String current_inventory_id = c7.getString(c7.getColumnIndex("current_inventory_id"));
                                String product_type = c7.getString(c7.getColumnIndex("product_type"));
                                String sales_qty = c7.getString(c7.getColumnIndex("quantity"));
                                String price = c7.getString(c7.getColumnIndex("price"));
                                String is_bonus = c7.getString(c7.getColumnIndex("is_bonus"));
                                String product_price_id = "";
                                String bonus_product_id = c7.getString(c7.getColumnIndex("bonus_id"));
                                String measurement_unit_id = "0";
                                String bonus_qty = "0";
                                String bonus_inventory_id = "0";
                                product_price_id = "0";

                                HashMap<String, String> product_list_map = new HashMap<String, String>();
                                product_list_map.put("memo_id", memo_id);
                                product_list_map.put("product_id", product_id);
                                product_list_map.put("current_inventory_id", current_inventory_id);
                                product_list_map.put("product_type", product_type);
                                product_list_map.put("sales_qty", sales_qty);
                                product_list_map.put("is_bonus", is_bonus);

                                if (price.equalsIgnoreCase(""))
                                    product_list_map.put("price", "0");
                                else
                                    product_list_map.put("price", price);

                                product_list_map.put("product_price_id", product_price_id);
                                product_list_map.put("bonus_product_id", bonus_product_id);
                                product_list_map.put("measurement_unit_id", measurement_unit_id);
                                product_list_map.put("bonus_qty", bonus_qty);
                                product_list_map.put("bonus_inventory_id", bonus_inventory_id);
                                product_list_map.put("product_price_id", product_price_id);
                                ItemListFromDB.add(product_list_map);

                            } while (c7.moveToNext());

                        }
                    }


                    jsonWhole.put(memos_Json_LOG(getPreference("mac"), memo_no, memo_date, getPreference("SO"), outlet_id, market_id,  db.SingleTerritoryId("1"), gross_value, cash_received, Latitude, Longitude, isDeleted, delete_time, temp_id, ItemListFromDB,start_time,end_time));


                    ItemListFromDB.clear();
                } while (c6.moveToNext());
            }
        }

        JSONObject mainobj = new JSONObject();
        mainobj.put("memo_log", jsonWhole);

        JSONObject jsonObject = new JSONObject();

        jsonObject.put("mac", getPreference("mac"));
        jsonObject.put("so_id", getPreference("SO"));

        mainobj.put("user_info", jsonObject);


        //  Log.e("EEEEEEEEEEEEEEEEEEEE", "EEEEEEEEEEEEEEEEEEEEEE jsonWhole "+mainobj.toString());


        return mainobj;
    }

    public static JSONObject memos_Json_LOG(String mac, String memo_no, String memo_date, String sales_person_id, String outlet_id, String market_id, String territory_id, String gross_value, String cash_recieved, String latitude, String longitude, String isDeleted, String delete_time, String temp_id, ArrayList<HashMap<String, String>> arraylistContent,String start_time ,String endTime) {
        JSONObject ob1222 = new JSONObject();
        try {
            String Json = "";

            JSONArray ParentArray = new JSONArray();
            JSONArray ChildArray = new JSONArray();
            JSONObject ob111 = new JSONObject();

            JSONObject ob = new JSONObject();
            //ob.put("bill",TempData.Total);
            ob.put("memo_no", memo_no);
            ob.put("memo_date", memo_date);
            ob.put("sales_person_id", sales_person_id);
            ob.put("outlet_id", outlet_id);
            ob.put("market_id", market_id);
            ob.put("territory_id", territory_id);
            ob.put("gross_value", gross_value);
            ob.put("cash_recieved", cash_recieved);
            ob.put("latitude", latitude);
            ob.put("longitude", longitude);
            ob.put("isDeleted", isDeleted);
            ob.put("delete_time", delete_time);
            ob.put("temp_id", temp_id);
            Log.e("start_end",start_time+" T "+endTime);
            ob.put(Constants.MEMO_START_TIME, start_time);
            ob.put(Constants.MEMO_END_TIME, endTime);
            ob.put("store_id", StoreId);

            Log.e("MEMO SIZE:", "" + arraylistContent.size());

            for (int i = 0; i < arraylistContent.size(); i++) {
                HashMap<String, String> map = arraylistContent.get(i);
                JSONObject ob1 = new JSONObject();
                ob1.put("product_id", map.get("product_id"));
                Log.e("UUUUUUUUUUUUUUUUUUUU", "UUUUUUUUUUUUUUUUUUUUUUUU" + map.get("product_id"));
                ob1.put("current_inventory_id", map.get("current_inventory_id"));
                ob1.put("product_type", map.get("product_type"));
                ob1.put("measurement_unit_id", map.get("measurement_unit_id"));
                ob1.put("sales_qty", map.get("sales_qty"));

                if (map.get("price").equalsIgnoreCase(""))
                    ob1.put("price", "0");
                else
                    ob1.put("price", map.get("price"));

                ob1.put("product_price_id", map.get("product_price_id"));
                ob1.put("bonus_qty", map.get("bonus_qty"));
                ob1.put("bonus_product_id", map.get("bonus_product_id"));
                ob1.put("bonus_inventory_id", map.get("bonus_inventory_id"));

                ChildArray.put(ob1);
            }

            ob.put("memo_details", ChildArray);
            ob1222.put("memo_list", ob);

            Log.e("deleteMemoJson", ob1222.toString());
            return ob1222;


        } catch (Exception e) {

        }

        return ob1222;
    }

    //-----------------------------DeleteMemo_Table-------------------------------------
    class AsyncDeleteMemo_Table extends AsyncTask<String, String, String> {
        String responseDeleteMemo = "";

        @Override
        protected void onPreExecute() {
            super.onPreExecute();

            pDialog = new ProgressDialog(MainActivity.this);
            pDialog.setMessage("Delete Memos Please wait.....");
            pDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            pDialog.setIndeterminate(false);
            pDialog.setCancelable(false);
            pDialog.show();
        }
        @Override
        protected String doInBackground(String... args) {
            try {
                String url = URL.DELETE_MEMOS;
                Log.e("url", url);

                JSONObject ob = new JSONObject();
                JSONArray arrJson = new JSONArray();

                Cursor c2 = db.rawQuery("SELECT * FROM delete_memos WHERE isPushed='0'");
                int count2 = c2.getCount();
                if (c2 != null) {
                    if (c2.moveToFirst()) {
                        do {
                            JSONObject ob1 = new JSONObject();
                            String memoNo = c2.getString(c2.getColumnIndex("memo_no"));
                            Log.e("memoNo", " memoNo:  " + memoNo);
                            try {
                                ob1.put("memo_no", memoNo);

                            } catch (Exception e) {

                            }

                            arrJson.put(ob1);

                        } while (c2.moveToNext());
                    }

                    try {
                        ob.put("delete_memos", arrJson);
                        ob.put("mac", getPreference("mac"));
                        ob.put("so_id", getPreference("SO"));
                    } catch (JSONException e) {
                        // TODO Auto-generated catch block
                        e.printStackTrace();
                    }
                }

                Log.e("memoNo", "memoNo: " + ob.toString());
                Log.e("memoNo", "memoNo: " + ob.toString().length());


                if (ob.toString().length() > 19) {
                    Log.e("memoNo", "memoNo:ggggg " + ob.toString().length());
                    responseDeleteMemo = JsonParse.makeServiceCall(url, ob.toString());
                }


                Log.e("response_memoNo", "" + responseDeleteMemo);

            } catch (Exception e) {
            }

            return null;
        }

        @Override
        protected void onPostExecute(String file_url) {

            runOnUiThread(new Runnable() {
                @Override
                public void run() {

                    Log.e("response_memoNo", responseDeleteMemo);


                    try {

                        if (responseDeleteMemo != null) {
                            JSONObject jsonObj12 = new JSONObject(responseDeleteMemo);
                            JSONObject memoNo12 = jsonObj12.getJSONObject("memo");
                            if (memoNo12.getString("status").equalsIgnoreCase("1")) {
                                String queryMemoUpdte = "UPDATE delete_memos SET isPushed=1 WHERE isPushed=0";
                                Log.e("queryMemoUpdte", queryMemoUpdte);
                                db.excQuery(queryMemoUpdte);
                            }

                        }


                    } catch (Exception e) {
                        Toast.makeText(MainActivity.this, Constants.SERVER_MESSAGE, Toast.LENGTH_LONG).show();
                    }

                    pDialog.dismiss();

                }
            });

            pDialog.dismiss();
            Toast.makeText(getApplicationContext(), "Data push successfully done!", Toast.LENGTH_LONG).show();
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
