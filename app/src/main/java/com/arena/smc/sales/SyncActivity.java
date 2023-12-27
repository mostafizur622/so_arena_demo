package com.arena.smc.sales;

import static com.arena.smc.util.TempData.OldBPSelected_bonus;

import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.database.Cursor;
import android.database.DatabaseUtils;
import android.database.sqlite.SQLiteDatabase;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.telephony.TelephonyManager;
import android.text.Editable;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.view.View.OnClickListener;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.SimpleCursorAdapter;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.RequiresApi;

import com.arena.smc.adaper.Market_Name_Adapter;
import com.arena.smc.util.DatabaseBackManager;
import com.arena.smc.util.GetJson;
import com.arena.smc.util.ParentActivity;
import com.arena.smc.util.TempData;
import com.arena.smc.util.URL;
import com.google.gson.Gson;

public class SyncActivity extends ParentActivity {

    private Button btnBack, btnHome;
    TextView HeaderTitleTv, CodeNoTv;
    String tempID;
    String tempIDFORGIFT;
    Market_Name_Adapter Adapter;

    ArrayList<HashMap<String, String>> ItemListFromDB = new ArrayList<HashMap<String, String>>();
    ArrayList<HashMap<String, String>> ItemListFromDBExpire = new ArrayList<HashMap<String, String>>();
    ArrayList<HashMap<String, String>> VALUE = new ArrayList<HashMap<String, String>>();

    ArrayList<HashMap<String, String>> CREDITCOLLECTIONPUSH = new ArrayList<HashMap<String, String>>();
    ArrayList<HashMap<String, String>> INSTALLMENTPUSH = new ArrayList<HashMap<String, String>>();
    ArrayList<HashMap<String, String>> DEPOSITPUSH = new ArrayList<HashMap<String, String>>();

    ArrayList<String> VisitDayDate = new ArrayList<String>();
    ArrayList<String> marketName = new ArrayList<String>();
    ArrayList<String> marketId = new ArrayList<String>();
    String _VisitDayDate;
    String _market_id;

    Spinner spVisitDay;

    ListView listVieVisitMarket;
    SimpleCursorAdapter adapter;
    TextView CasualVisitEntryTxt;

    String userId = "", TerritoryId = "";
    static String StoreId = "";
    String SO = "";
    String OfficeID = "";

    int executed = 0;
    String responseDoctorRegi;
    String responseDoctorVisit;
    String responseCreateNewMarket = "";
    String responseCreateNewOutlet;
    String responseReceivedProduct;
    String responseMemos;
    String responseOutOfVisit;
    String responsCreateClinic;
    String responsPostDeposit;
    String responsPayment;

    String DoctorRegiList;
    String DoctorVisitList;
    String CreateNewMarketVisitList;
    String CreateNewOutletVisitList;
    String ReceivedProductVisitList;
    String MemosList;
    String SO_Send_MsgList;
    String OutOfVisitList;
    String CreateClinicList;
    String PostDepositList;
    char Qtation = '"';
    String memo_no = "";
    String response = "";

    //ArrayList RESPONSE=new ArrayList();
    DatabaseHandler db;

    String RESPONSE = "";
    ProgressBar progressBar1;
    String response_Designation;
    String responseThana;
    String responseMarket;
    String responseLogin;
    String responseOutletCategory;
    String responseOutlet;
    String responseProductCategories;
    String responseProductType;
    String responseProduct;
    String responseReceiveProduct;
    String responseMeasurementUnit;
    String responseCurrentStock;
    String responseNGOInstitutes;
    String responsePharmacy;
    String responseWeeks;
    String responseBank_Branch;
    String responseCurrentPromotion;
    String responseMarquee;
    String responseCreditCollectionList;

    String response_SMC_Products_Target;
    String response_Monthly_Outlet_Coverage;
    String response_Monthly_Effective_Call;
    String response_Inbox_Designation;
    String response_Visit_Plan;
    String response_General_Notice;
    String response_Territory;
    String response_Doctor;
    String response_product_combination;
    String response_product_price;
    String RESPONSE_BONUS;
    String StoreResponse = "";
    String AreaInfoResponse = "";

    String LoginStatus = "";

    JSONArray ThanaList = null;
    JSONArray MarketList = null;
    JSONArray OutletCategoryList = null;
    JSONArray OutletList = null;
    JSONArray ProductCategoriesList = null;
    JSONArray ProductTypeList = null;
    JSONArray ProductList = null;
    JSONArray ReceiveProductList = null;
    JSONArray MeasurementUnitList = null;
    JSONArray CurrentStockList = null;
    JSONArray NGOInstitutesList = null;
    JSONArray pharmacyList = null;
    JSONArray WeeksList = null;
    JSONArray Bank_BranchList = null;

    JSONArray SMC_Products_TargetList = null;
    JSONArray Monthly_Outlet_CoverageList = null;
    JSONArray Monthly_Effective_CallList = null;
    JSONArray Inbox_Designation_List = null;
    JSONArray Visit_Plan_List = null;
    JSONArray General_Notice_List = null;
    JSONArray Territory_List = null;
    JSONArray Doctor_List = null;
    JSONArray Login_List = null;
    JSONArray product_combination_List = null;
    JSONArray product_price_List = null;
    JSONArray CurrentPromotion_List = null;
    JSONArray Marquee_List = null;
    JSONArray CreditCollectionList_List = null;
    JSONArray Designation_List = null;
    ArrayList<String> ackList = new ArrayList<String>();
    JSONArray GetClaimList = null;

    String response_GetClaim = "";

    TelephonyManager telephonyManager;
    String MAC_Number;
    ProgressDialog pDialog;

    TextView loadingName;
    URL URL;
    TextView PendingMemoNo, PendingCreditCollection, PendingDeposit;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setContentView(R.layout.json_formater);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        com.arena.print.URL.context = this;
        URL = new URL(this);
        TextView txtUser = (TextView) findViewById(R.id.txtUser);
        txtUser.setText(getPreference("UserName"));
        db = new DatabaseHandler(this);

        MAC_Number = getPreference("mac_number");

        Log.e("IMENUMBER", MAC_Number);

        userId = getPreference("UserId");
//		TerritoryId = getPreference("Territory_Id");
        TerritoryId = db.SingleTerritoryId("1");
        StoreId = getPreference("Store_Id");
        SO = getPreference("SO");
        OfficeID = getPreference("Office_Id");

        HeaderTitleTv = (TextView) findViewById(R.id.txtTitleName);
        HeaderTitleTv.setText("SYNC");

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            getNotPushablememos();
        }

        Button btn_home = (Button) findViewById(R.id.btn_home);
        Button btn_back = (Button) findViewById(R.id.btn_back);
        Button btnResetPref = (Button) findViewById(R.id.btnResetPref);
        final Button btnPullFromServer = (Button) findViewById(R.id.btnPullFromServer);
        final Button btnPush = (Button) findViewById(R.id.btnPush);

        loadingName = (TextView) findViewById(R.id.loadingName);

        TextView DayCloseMSG = (TextView) findViewById(R.id.DayCloseMSG);

        PendingMemoNo = (TextView) findViewById(R.id.PendingMemoNo);
        PendingCreditCollection = (TextView) findViewById(R.id.PendingCreditCollection);
        PendingDeposit = (TextView) findViewById(R.id.PendingDeposit);

        int MEMO_Count = 0;
        String MEMO_query = "SELECT *from memos WHERE isPushed='0'";
        Cursor CMEMO = db.rawQuery(MEMO_query);
        MEMO_Count = CMEMO.getCount();
        Log.e("", "MEMO_Count" + MEMO_Count);
        PendingMemoNo.setText(String.valueOf(MEMO_Count));

        int Payments_Count = 0;

        String Payments_query = "SELECT *from payments WHERE is_pushed='0'";
        Cursor CPayment = db.rawQuery(Payments_query);
        Payments_Count = CPayment.getCount();
        PendingCreditCollection.setText("" + Payments_Count);

        int Deposits_Count = 0;

        String Deposits_query = "SELECT *from deposits WHERE isPushed='0'";
        Cursor CDeposits = db.rawQuery(Deposits_query);
        Deposits_Count = CDeposits.getCount();

        PendingDeposit.setText("" + Deposits_Count);

        DayCloseMSG.setText(getPreference("DayCloseAMPM"));

        btnPullFromServer.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                // TODO Auto-generated method
                btnPullFromServer.setEnabled(false);
                PullServices ps = new PullServices(getApplicationContext(), loadingName, SyncActivity.this);
                ps.CallServices();

            }
        });

        String from = getIntent().getStringExtra("ActivityFrom");
        if (from.equalsIgnoreCase("DayClose")) {
            new DayClose().execute();
            btnPush.setEnabled(false);
            btnPullFromServer.setEnabled(false);
        }

        btn_home.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View v) {
                // TODO Auto-generated method stub
                startActivity(new Intent(SyncActivity.this, MainActivity.class));
                finish();
            }
        });

        btn_back.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View v) {
                // TODO Auto-generated method stub
                startActivity(new Intent(SyncActivity.this, MainActivity.class));
                finish();
            }
        });

        btnResetPref.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View v) {
                // TODO Auto-generated method stub
                Toast.makeText(getApplicationContext(), "PREFERENCE RESET", Toast.LENGTH_LONG).show();
                savePreference("PushUnPushed", "NO PREFERENCE");
            }

        });

        btnPush.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View v) {
                btnPush.setEnabled(false);
                if (checkTime()) {
                    if (isInternetOn()) {
                        savePreference("lastSyncTime",(System.currentTimeMillis()+(5*60*1000))+"");
                        new UpdatePushTime().execute("");
                        // new AsyncMemo_Table_LOG().execute(""); // 6/16/2021
                        // new AsyncPost_Deposit_Table().execute();


                    } else
                        Toast.makeText(getApplicationContext(), "Your device have no internet connectivity!", Toast.LENGTH_LONG).show();
                }
            }

        });

        Button btnbackup = (Button) findViewById(R.id.btnbackup);

        btnbackup.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View arg0) {
                AlertDialog.Builder alert = new AlertDialog.Builder(SyncActivity.this);
                final EditText edittext = new EditText(SyncActivity.this);

                alert.setTitle("Enter Your Password");

                alert.setView(edittext);

                alert.setPositiveButton("Ok", new DialogInterface.OnClickListener() {

                    public void onClick(DialogInterface dialog, int whichButton) {
                        //What ever you want to do with the value
                        Editable YouEditTextValue = edittext.getText();
                        //OR
                        String result = edittext.getText().toString();

                        String so = getPreference("SO");
                        if (result.equals(so + "55555")) {
                            DatabaseBackManager.setBackUp(SyncActivity.this);
                        } else {
                            Toast.makeText(getApplicationContext(), "Your Password is Wrong", Toast.LENGTH_SHORT).show();
                        }
                    }
                });

                alert.setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int whichButton) {
                        // what ever you want to do with No option.
                    }
                });

                alert.show();
            }
        });
    }

    @RequiresApi(api = Build.VERSION_CODES.N)
    private void getNotPushablememos() {

        ArrayList<String> memos = db.getunPushableMemo();
       ArrayAdapter memos_adapter = new ArrayAdapter<String>(this, android.R.layout.simple_spinner_dropdown_item, memos);

       String memosst="";
        for (int i =0; i<memos.size() ; i++) {
            if (i==memos.size()-1){
                memosst+=memos.get(i);
            }else
            memosst+=memos.get(i)+",\n";
        }

       if (memos.size()>0) {
           android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(SyncActivity.this);
           builder.setTitle("Bonus Exceptions Memos:")
                   .setMessage("This memo won't push:\n"+memosst)
                   .setCancelable(false)
                   .setPositiveButton("OK", new DialogInterface.OnClickListener() {
                       public void onClick(DialogInterface dialog, int id) {
                           dialog.cancel();

                       }


                   })
                   .setSingleChoiceItems(memos_adapter, 0, new DialogInterface.OnClickListener() {
                       public void onClick(DialogInterface dialog, int which) {

                       }
                   });
           ;

           android.app.AlertDialog alert = builder.create();
           alert.show();
       }
    }


    private boolean checkTime() {
        //return true;
        if (getPreference("lastSyncTime").equalsIgnoreCase("NO PREFERENCE")){
            return true;
        }

        long lastSyncTime = Long.parseLong(getPreference("lastSyncTime"));
        long timeRem = lastSyncTime-System.currentTimeMillis();
        Log.e("exception",timeRem+"");
        if (timeRem<1){
            return true;
        }

        if (timeRem<(60*1000)){
            Toast.makeText(this, "Please Wait less than a Minute TO Sync Again", Toast.LENGTH_SHORT).show();
        }else {
            Toast.makeText(this, "Please Wait "+ TimeUnit.MILLISECONDS.toMinutes(timeRem)+" Minute TO Sync Again", Toast.LENGTH_SHORT).show();
        }

        return false;
    }

//.........................................................DAY CLOSE.................................................

    String DayCloseStatus = "";

    class DayClose extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {

            super.onPreExecute();

            pDialog = new ProgressDialog(SyncActivity.this);
            pDialog.setMessage(" Updating day close. Please wait.....");
            pDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            pDialog.setIndeterminate(false);
            pDialog.setCancelable(false);
            pDialog.show();
        }

        @Override
        protected String doInBackground(String... args) {

            try {
                String url = URL.DayClose;

                JSONObject obJson = new JSONObject();
                obJson.put("so_id", getPreference("SO"));
                obJson.put("territory_id", TerritoryId);
                obJson.put("closing_date", getPreference("DayCloseDate") + " " + getCurrentTime());
//				obJson.put("closing_date", getPreference("DayClose"));
                obJson.put("mac", MAC_Number);

                Log.e("DayClose json:", obJson.toString());
                response = JsonParse.makeServiceCall(url, obJson.toString());

                Log.e("DayClose RESPONSE:", response);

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

                        if (response != null) {

                            JSONObject jsonObj = new JSONObject(response);
                            JSONObject objson = jsonObj.getJSONObject("day_close");
                            if (objson.getString("status").equalsIgnoreCase("1")) {
                                savePreference("DayCloseDate", getCurrentDate());
                                DayCloseStatus = "Yes";
                            } else {
                                savePreference("DayClose", "NO PREFERENCE");
                                Toast.makeText(getApplicationContext(), "Day close error!", Toast.LENGTH_LONG);
                            }

                        } else {
                            Log.e("ServiceHandler", "Couldn't get any data from the url");
                        }

                    } catch (Exception e) {
                        Toast.makeText(getApplicationContext(), Constants.SERVER_MESSAGE, Toast.LENGTH_LONG).show();
                    }

                    pDialog.dismiss();
                }
            });

            if (DayCloseStatus.equalsIgnoreCase("Yes"))
                new UpdatePushTime().execute();
        }

    }

    @Override
    protected void onPause() {
        super.onPause();
        if (pDialog != null) {
            pDialog.dismiss();
        }
    }

    @Override
    protected void onStop() {
        super.onStop();

        if (pDialog != null) {
            pDialog.dismiss();
        }

    }


    //.........................................................UPDATE PUSH TIME.................................................

    class UpdatePushTime extends AsyncTask<String, String, String> {
        //		String GO = "0";
        @Override
        protected void onPreExecute() {

            super.onPreExecute();

            //   pDialog = new ProgressDialog(SyncActivity.this);
            //  pDialog.setMessage(" Update time pushing. Please wait.....");
            //  pDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
//            pDialog.setIndeterminate(false);
            //  pDialog.setCancelable(false);
            //  pDialog.show();
        }

        @Override
        protected String doInBackground(String... args) {

            try {
                String url = URL.UpdatePushTime;

                JSONObject obJson = new JSONObject();
                obJson.put("so_id", getPreference("SO"));
                obJson.put("version", TempData.APP_VERSION_FOR_PUSH);
                obJson.put("mac", MAC_Number);
                Log.e("++", "Update Time json:" + obJson.toString());
                response = JsonParse.makeServiceCall(url, obJson.toString());

                Log.e("UPDATE TIME RESPONSE:", response);

            } catch (Exception e) {

            }

            return null;
        }

        @Override
        protected void onPostExecute(String file_url) {

            runOnUiThread(new Runnable() {
                @SuppressLint("NewApi")
                @Override
                public void run() {


					/*try{

					   }catch(Exception e){Toast.makeText(getApplicationContext(), Constants.SERVER_MESSAGE, Toast.LENGTH_LONG).show();}*/

                    try {

                        if (response != null) {

                            Log.e("--", "UPDATE TIME RESPONSE: " + response);
                            JSONObject jsonObj = new JSONObject(response);
                            JSONObject objson = jsonObj.getJSONObject("response");

                            savePreference("Version_Change", objson.getString("status"));
                            Log.e("--------------", "++++++status++++++" + objson.getString("status"));
//                            savePreference("Version_Change","100");
							/*if(objson.getString("status").equalsIgnoreCase("100"))
							{
								Intent idn = new Intent(SyncActivity.this, LoginActivity.class);
								startActivity(idn);
								finishAffinity();
							}
							else
							{
								GO = "1";
								Log.e("--++--","GO:"+ GO);
								savePreference("Version_Change","1");
							}*/
                        } else {
                            Log.e("ServiceHandler", "Couldn't get any data from the url");
                        }
                    } catch (Exception e) {
                        Toast.makeText(getApplicationContext(), Constants.SERVER_MESSAGE, Toast.LENGTH_LONG).show();
                    }
                    // pDialog.dismiss();
                }
            });


			/*if(GO.equalsIgnoreCase("1"))
			{
				savePreference("last_syn_time", System.currentTimeMillis()+"");
				new TotalNumberOfMemo().execute();
			}*/
            savePreference("last_syn_time", System.currentTimeMillis() + "");
            new TotalNumberOfMemo().execute();

        }

    }

//.........................................................Total Number Of Memo.................................................

    class TotalNumberOfMemo extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();

            pDialog = new ProgressDialog(SyncActivity.this);
            pDialog.setMessage("Total number Of Memo sync. Please wait.....");
            pDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            pDialog.setIndeterminate(false);
            pDialog.setCancelable(false);
            pDialog.show();
        }

        @Override
        protected String doInBackground(String... args) {

            try {
                String url = URL.TotalMemoPush;
                int count = 0;
                JSONObject obJson = new JSONObject();
                //Cursor c=db.rawQuery("SELECT * FROM memos WHERE memo_date='"+getCurrentDate()+"'");
                Cursor c = db.rawQuery("SELECT * FROM memos WHERE isPushed=0");
                Log.e("Total Memo Query:", "SELECT * FROM memos WHERE memo_date='" + getCurrentDate() + "'");
                if (c.getCount() > 0) {
                    count = c.getCount();
                    obJson.put("total_memo", String.valueOf(count));
                    obJson.put("so_id", getPreference("SO"));
                    obJson.put("date", getCurrentDate());
                    obJson.put("mac", MAC_Number);
                }

                Log.e("total_num_memo json:", obJson.toString());
                response = JsonParse.makeServiceCall(url, obJson.toString());

                Log.e("memo total RESPONSE:", "" + response);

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

                    } catch (Exception e) {
                        Toast.makeText(getApplicationContext(), Constants.SERVER_MESSAGE, Toast.LENGTH_LONG).show();
                    }

                    pDialog.dismiss();
                }
            });


            new RecevingAcknowledgment().execute();


        }

    }


    //.........................................................CHALLAN RECEIVE ACK PUSH.................................................
    String challanResponse = "";
    String ExpireDate = "";





    class RecevingAcknowledgment extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();

            pDialog = new ProgressDialog(SyncActivity.this);
            pDialog.setMessage(" Please wait.....");
            pDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            pDialog.setIndeterminate(false);
            pDialog.setCancelable(false);
            pDialog.show();
        }

        @Override
        protected String doInBackground(String... args) {

            try {
                String url = URL.Challan_Received;

                JSONArray arrChallan = new JSONArray();

                String query = "SELECT * FROM challan WHERE isAck=0 AND received_date!='null'";
                Cursor c = db.rawQuery(query);
                if (c != null) {
                    if (c.moveToNext()) {
                        do {
                            JSONObject obChallan = new JSONObject();

                            String receivedate = c.getString(c.getColumnIndex("received_date"));
                            String fomratted = DateFormatedConverter1(receivedate.replace("/", "-"));
                            obChallan.put("received_date", fomratted);
                            obChallan.put("so_id", getPreference("SO"));
                            obChallan.put("store_id", getPreference("Store_Id"));
                            obChallan.put("challan_id", c.getString(c.getColumnIndex("chalan_id")));

                            JSONArray arrDetail = new JSONArray();
                            Cursor c1 = db.rawQuery("SELECT * FROM challan_details WHERE chalan_id='" + c.getString(c.getColumnIndex("chalan_id")) + "'");
                            if (c1 != null) {
                                if (c1.moveToFirst()) {
                                    do {
                                        JSONObject obDetails = new JSONObject();
                                        obDetails.put("product_id", c1.getString(c1.getColumnIndex("product_id")));
                                        obDetails.put("unit", c1.getString(c1.getColumnIndex("unit")));
                                        obDetails.put("received_qty", c1.getString(c1.getColumnIndex("received_quantity")));
                                        obDetails.put("batch", c1.getString(c1.getColumnIndex("batch_no")));
                                        String expireDate = c1.getString(c1.getColumnIndex("expire_date"));


                                        if (expireDate.equalsIgnoreCase("null"))
                                            ExpireDate = "";
                                        else
                                            ExpireDate = expireDate;


                                        Log.e("expireDate: ", ExpireDate);

                                        obDetails.put("expire_date", ExpireDate);
                                        arrDetail.put(obDetails);

                                    } while (c1.moveToNext());
                                }
                            }

                            obChallan.put("challan_details", arrDetail);
                            arrChallan.put(obChallan);

                        } while (c.moveToNext());
                    }

                }


                JSONObject obJson = new JSONObject();
                obJson.put("challan_list", arrChallan);
                obJson.put("mac", MAC_Number);
                obJson.put("so_id", getPreference("SO"));
                Log.e("challan json:", obJson.toString());
                challanResponse = JsonParse.makeServiceCall(url, obJson.toString());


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

                        if (challanResponse != null) {

                            Log.e("ACKNOWLEDGEMENT general11", challanResponse);
                            JSONObject jsonObj = new JSONObject(challanResponse);
                            JSONObject objson = jsonObj.getJSONObject("challan_received");


                            if (objson.getString("status").equalsIgnoreCase("1")) {

                                Log.e("loopstatus1", "status1");
                                Log.e("--------------------", "" + objson.getString("challan_id"));

                                Log.e("challan_id", objson.getString("challan_id"));
                                String challan_id2 = objson.getString("challan_id");
                                String challan_id = challan_id2.substring(1, challan_id2.length() - 1);
                                //if(challan_id.equalsIgnoreCase(string))
                                String[] challans_id = challan_id.split(",");//splits the string based on whitespace
                                Log.e("CHallan ID SIZE", challans_id.length + "");
                                if (challans_id.length == 1) {

                                    String challan_Id = challan_id.substring(1, challan_id.length() - 1);

                                    String query = "UPDATE challan SET  isAck='1' WHERE isAck='0' and chalan_id='" + challan_Id + "'";
                                    Log.e("SingleChallanUpdate", "" + query);
                                    db.excQuery(query);
                                } else {
                                    Log.e("loopstatus2", "status2");
                                    Log.e("Ki Hocche Ki??", challans_id.toString());
                                    for (String challanId : challans_id) {

                                        Log.e("Ki Hocche Ki??", challanId);

                                        String challan_Id = challanId.substring(1, challanId.length() - 1);

                                        String query = "UPDATE challan SET isAck='1' WHERE isAck='0' and chalan_id='" + challan_Id + "'";
                                        Log.e("MultipleChallanUpdate", query);
                                        db.excQuery(query);

                                    }
                                }


                                /*String query="";
                                 */

                            }


                        } else {
                            Log.e("ServiceHandler", "Couldn't get any data from the url");
                        }
                    } catch (Exception e) {
                        Toast.makeText(getApplicationContext(), Constants.SERVER_MESSAGE, Toast.LENGTH_LONG).show();
                    }
                    pDialog.dismiss();
                }
            });


            new NCPChallanAcknowledgment().execute();


        }

    }

    //.........................................................NCP CHALLAN RECEIVE ACK PUSH.................................................
    String ncpchallanResponse = "";

    class NCPChallanAcknowledgment extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();

            pDialog = new ProgressDialog(SyncActivity.this);
            pDialog.setMessage(" Please wait.....");
            pDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            pDialog.setIndeterminate(false);
            pDialog.setCancelable(false);
            pDialog.show();
        }

        @Override
        protected String doInBackground(String... args) {

            try {
                String url = URL.Ncp_Challan_Received;

                JSONObject obParrent = new JSONObject();
                obParrent.put("so_id", getPreference("SO"));
                obParrent.put("store_id", getPreference("Store_Id"));


                JSONArray arrChallan = new JSONArray();

                String query = "SELECT * FROM ncp_challan WHERE isAck=0 AND received_date!='null'";
                Cursor c = db.rawQuery(query);
                if (c != null) {
                    if (c.moveToNext()) {
                        do {
                            JSONObject obChallan = new JSONObject();
                            obChallan.put("received_date", c.getString(c.getColumnIndex("chalan_date")));
                            obChallan.put("challan_id", c.getString(c.getColumnIndex("chalan_id")));
                            arrChallan.put(obChallan);

                        } while (c.moveToNext());
                    }

                }

                obParrent.put("challan", arrChallan);

                JSONObject obJson = new JSONObject();
                obJson.put("challan_list", obParrent);
                obJson.put("mac", MAC_Number);
                obJson.put("so_id", getPreference("SO"));

                Log.e("NCP challan json:", obJson.toString());
                ncpchallanResponse = JsonParse.makeServiceCall(url, obJson.toString());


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

                        if (ncpchallanResponse != null) {

                            Log.e("ACKNOWLEDGEMENT ", ncpchallanResponse);
                            JSONObject jsonObj = new JSONObject(ncpchallanResponse);
                            JSONObject objson = jsonObj.getJSONObject("challan_received");
                            if (objson.getString("status").equalsIgnoreCase("1")) {
                                String query = "";
                                query = "UPDATE ncp_challan SET  isAck='1' WHERE isAck='0'";
                                db.excQuery(query);

                            }


                        } else {
                            Log.e("ServiceHandler", "Couldn't get any data from the url");
                        }
                    } catch (Exception e) {
                        Toast.makeText(getApplicationContext(), Constants.SERVER_MESSAGE, Toast.LENGTH_LONG).show();
                    }
                    pDialog.dismiss();
                }
            });


            new AsyncCreateMarket_Table().execute();


        }

    }


//.........................................................MARKET PUSH.................................................

    public String CreateNewMarket() {
        JSONObject ob = new JSONObject();
        JSONArray arrJson = new JSONArray();


        if (getPreference("PushUnPushed").equalsIgnoreCase("NO PREFERENCE")) {
            Cursor c = db.rawQuery("SELECT * FROM markets");
            Log.e(" all MARKET COUNT:", "" + c.getCount());

            if (c != null) {
                if (c.moveToFirst()) {

                    do {

                        JSONObject ob1 = new JSONObject();
                        String territory_id = c.getString(c.getColumnIndex("territory_id"));
                        String thana_id = c.getString(c.getColumnIndex("thana_id"));
                        String location_id = c.getString(c.getColumnIndex("location_type_id"));
                        String market_name = c.getString(c.getColumnIndex("market_name"));
                        String address = c.getString(c.getColumnIndex("address"));
                        String isDeactivated = c.getString(c.getColumnIndex("isDeactivated"));
                        String new_market_id = c.getString(c.getColumnIndex("market_id"));
                        String updated_at = c.getString(c.getColumnIndex("updated_at"));

                        String is_deactivated = "";
                        if (isDeactivated.equalsIgnoreCase("1"))
                            is_deactivated = "0";
                        else
                            is_deactivated = "1";

                        try {
                            ob1.put("temp_id", new_market_id);
                            ob1.put("code", "0");
                            ob1.put("address", address);
                            ob1.put("location_type_id", location_id);
                            ob1.put("thana_id", thana_id);
                            ob1.put("territory_id", territory_id);
                            ob1.put("user_id", userId);
                            ob1.put("name", market_name);
                            ob1.put("is_active", is_deactivated);
                            ob1.put("updated_at", updated_at);
                        } catch (Exception e) {
                        }

                        arrJson.put(ob1);


                    } while (c.moveToNext());
                }

                try {
                    ob.put("market_list", arrJson);
                    ob.put("mac", MAC_Number);
                    ob.put("so_id", getPreference("SO"));
                } catch (JSONException e) {
                    // TODO Auto-generated catch block
                    e.printStackTrace();
                }
            }

        } else {
            Cursor c1 = db.rawQuery("SELECT * FROM markets WHERE isPushed=0");
            Log.e("MARKET COUNT:", "" + c1.getCount());
            if (c1 != null) {
                if (c1.moveToFirst()) {

                    do {
                        JSONObject ob1 = new JSONObject();
                        String thana_id = c1.getString(c1.getColumnIndex("thana_id"));
                        String territory_id = c1.getString(c1.getColumnIndex("territory_id"));
                        String location_id = c1.getString(c1.getColumnIndex("location_type_id"));
                        String market_name = c1.getString(c1.getColumnIndex("market_name"));
                        String address = c1.getString(c1.getColumnIndex("address"));
                        String isDeactivated = c1.getString(c1.getColumnIndex("isDeactivated"));
                        String new_market_id = c1.getString(c1.getColumnIndex("market_id"));
                        String updated_at = c1.getString(c1.getColumnIndex("updated_at"));

                        String is_deactivated = "";
                        if (isDeactivated.equalsIgnoreCase("1"))
                            is_deactivated = "0";
                        else
                            is_deactivated = "1";

                        try {
                            ob1.put("temp_id", new_market_id);
                            ob1.put("code", "0");
                            ob1.put("address", address);
                            ob1.put("location_type_id", location_id);
                            ob1.put("thana_id", thana_id);
                            ob1.put("territory_id", territory_id);
                            //ob1.put("territory_id", getPreference("Child_Territory_Id"));
                            ob1.put("user_id", userId);
                            ob1.put("name", market_name);
                            ob1.put("is_active", is_deactivated);
                            ob1.put("updated_at", updated_at);
                        } catch (Exception e) {
                        }

                        arrJson.put(ob1);


                    } while (c1.moveToNext());
                }

                try {
                    ob.put("market_list", arrJson);
                    ob.put("mac", MAC_Number);
                    ob.put("so_id", getPreference("SO"));
                } catch (JSONException e) {
                    // TODO Auto-generated catch block
                    e.printStackTrace();
                }
            }
        }

        Log.e("MARKET-JSON", ob.toString());

        return ob.toString();
    }


    class AsyncCreateMarket_Table extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();

            pDialog = new ProgressDialog(SyncActivity.this);
            pDialog.setMessage("Market updating. Please wait.....");
            pDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            pDialog.setIndeterminate(false);
            pDialog.setCancelable(false);
            pDialog.show();
        }


        @Override
        protected String doInBackground(String... args) {

            try {
                String url = URL.Create_Market;

                Log.e("url", url);
                Log.e("market_json:", CreateNewMarket());
                responseCreateNewMarket = JsonParse.makeServiceCall(url, CreateNewMarket());

                Log.e("responseCreateNewMarkets", "" + responseCreateNewMarket);

            } catch (Exception e) {
                Toast.makeText(getApplicationContext(), Constants.SERVER_MESSAGE, 1000).show();
            }

            return null;
        }

        @Override
        protected void onPostExecute(String file_url) {

            runOnUiThread(new Runnable() {
                @Override
                public void run() {

                    Log.e("responseCreateNewMarketupdate", responseCreateNewMarket);


                    try {

                        if (responseCreateNewMarket != null) {

                            JSONObject jsonCreateMarket = new JSONObject(responseCreateNewMarket);


                            JSONObject jsonObjMarket = jsonCreateMarket.getJSONObject("market");


                            Log.e("Length Above:", "kjkkljljlkdjflk");
                            if (jsonObjMarket.has("replaced_relation")) {
                                JSONArray jsonObjRelation = jsonObjMarket.getJSONArray("replaced_relation");
                                Log.e("Length:", "" + jsonObjRelation.length());
                                for (int i = 0; i < jsonObjRelation.length(); i++) {
                                    JSONObject c = jsonObjRelation.getJSONObject(i);
                                    String newID = c.getString("new_id");
                                    String previous_id = c.getString("previous_id");

                                    Log.e("newID", newID);
                                    Log.e("previous_id", previous_id);
                                    db.update_table_with_id("markets", "market_id", newID, previous_id);
                                    HashMap<String, String> mapMarket = new HashMap<String, String>();
                                    mapMarket.put("isPushed", "1");
                                    db.UpdateTable(mapMarket, "markets", "market_id", newID);
                                    db.update_table_with_id("memos", "market_id", newID, previous_id);
                                    db.update_table_with_id("outlets", "market_id", newID, previous_id);
                                    db.update_table_with_id("doctor_visit", "market_id", newID, previous_id);
                                    db.update_table_with_id("ncp_returns", "market_id", newID, previous_id);
                                    db.update_table_with_id("doctor_registration", "market_id", newID, previous_id);

                                    db.update_table_with_id("clinic", "market_id", newID, previous_id);

                                    db.update_table_with_id("visit_plans", "market_id", newID, previous_id);

                                    db.update_table_with_id("memos_draft", "market_id", newID, previous_id);


                                }
                            } else {
                                Log.e("Status:", "No Market List");

                            }

                            pDialog.dismiss();
                            new AsyncCreateOutlet_Table().execute("");

                        }


                    } catch (Exception e) {
                        e.printStackTrace();
                        //Toast.makeText(getApplicationContext(), Constants.SERVER_MESSAGE, 1000).show();
                    }
                }
            });
            pDialog.dismiss();


        }


    }

//............................................................OUTLET PUSH.............................................................

    public String CreateNewOutlet() {
        String NewOutletJsonValue2 = "", NewOutletJsonValue1 = "", NewOutletJsonValue = "";
        JSONObject ob = new JSONObject();
        JSONArray arrJson = new JSONArray();

        if (getPreference("PushUnPushed").equalsIgnoreCase("NO PREFERENCE")) {

            Cursor c3 = db.rawQuery("SELECT * FROM temp_outlets");
            if (c3 != null) {
                if (c3.moveToFirst()) {
                    do {


                        JSONObject ob1 = new JSONObject();
                        String so_id = c3.getString(c3.getColumnIndex("so_id"));
                        String territory_id = c3.getString(c3.getColumnIndex("territory_id"));
                        String thana_id = "";
                        String market_id = c3.getString(c3.getColumnIndex("market_id"));
                        String outlet_category_id = c3.getString(c3.getColumnIndex("outlet_category_id"));
                        String ngo_ins_id = c3.getString(c3.getColumnIndex("ngo_ins_id"));
                        String ngo_ins_name_id = "";
                        String outlet_name = c3.getString(c3.getColumnIndex("outlet_name"));
                        String incharge_name = "";
                        String owner_name = "";
                        String mobile = "";
                        String address = "";
                        String new_outlet_code = c3.getString(c3.getColumnIndex("outlet_code"));
                        String pharma = c3.getString(c3.getColumnIndex("is_pharma_type"));
                        String lat = c3.getString(c3.getColumnIndex("latitude"));
                        String lang = c3.getString(c3.getColumnIndex("langitude"));
                        String isDeactivated = c3.getString(c3.getColumnIndex("isDeactivated"));
                        String isNgo = c3.getString(c3.getColumnIndex("is_ngo"));
                        String updated_at = c3.getString(c3.getColumnIndex("updated_at"));
                        String is_within_group = c3.getString(c3.getColumnIndex("is_within_group"));


                        String is_deactivated = "";
                        if (isDeactivated.equalsIgnoreCase("1"))
                            is_deactivated = "0";
                        else
                            is_deactivated = "1";

                        try {

                            Log.e("isNgo", isNgo);

                            ob1.put("temp_id", new_outlet_code);
                            ob1.put("so_id", so_id);
                            ob1.put("name", outlet_name);
                            ob1.put("in_charge", incharge_name);
                            ob1.put("address", address);
                            ob1.put("telephone", " ");
                            ob1.put("mobile", mobile);
                            ob1.put("market_id", market_id);
                            ob1.put("territory_id", territory_id);
                            ob1.put("category_id", outlet_category_id);
                            ob1.put("is_ngo_type", isNgo);
                            ob1.put("user_id", userId);
                            ob1.put("institute_id", ngo_ins_id);
                            ob1.put("is_pharma_type", pharma);
                            ob1.put("latitude", lat);
                            ob1.put("langitude", lang);
                            ob1.put("is_active", is_deactivated);
                            ob1.put("updated_at", updated_at);
                            ob1.put("is_within_group", is_within_group);


                        } catch (JSONException e) {
                            // TODO Auto-generated catch block
                            e.printStackTrace();
                        }
                        arrJson.put(ob1);

                        //NewOutletJsonValue1 = NewOutletJsonValue1+","+NewOutletJsonValue2;
                    } while (c3.moveToNext());
                }
                try {
                    ob.put("outlet_list", arrJson);
                    ob.put("mac", MAC_Number);
                    ob.put("so_id", getPreference("SO"));

                } catch (Exception e) {
                }
                ;

            }

        } else {
            Cursor c3 = db.rawQuery("SELECT * FROM temp_outlets WHERE isPushed=0 ");
            if (c3 != null) {
                if (c3.moveToFirst()) {
                    do {

                        JSONObject ob1 = new JSONObject();
                        String so_id = c3.getString(c3.getColumnIndex("so_id"));
                        String territory_id = c3.getString(c3.getColumnIndex("territory_id"));
                        String thana_id = c3.getString(c3.getColumnIndex("thana_id"));
                        String market_id = c3.getString(c3.getColumnIndex("market_id"));
                        String outlet_category_id = c3.getString(c3.getColumnIndex("outlet_category_id"));
                        String ngo_ins_id = c3.getString(c3.getColumnIndex("ngo_ins_id"));
                        String ngo_ins_name_id = "";
                        String outlet_name = c3.getString(c3.getColumnIndex("outlet_name"));
                        String incharge_name = c3.getString(c3.getColumnIndex("incharge_name"));
                        String owner_name = c3.getString(c3.getColumnIndex("owner_name"));
                        String mobile = c3.getString(c3.getColumnIndex("mobile"));
                        String address = c3.getString(c3.getColumnIndex("address"));
                        String new_outlet_code = c3.getString(c3.getColumnIndex("outlet_id"));
                        String pharma = c3.getString(c3.getColumnIndex("pharma_type"));
                        String lat = c3.getString(c3.getColumnIndex("latitude"));
                        String lang = c3.getString(c3.getColumnIndex("langitude"));
                        String isDeactivated = c3.getString(c3.getColumnIndex("isDeactivated"));
                        String isNgo = c3.getString(c3.getColumnIndex("isNgo"));
                        String isUpdated = c3.getString(c3.getColumnIndex("isUpdated"));
                        String updated_at = c3.getString(c3.getColumnIndex("updated_at"));
                        String is_within_group = c3.getString(c3.getColumnIndex("is_within_group"));


					/*String outlet_id = c3.getString(c3.getColumnIndex("outlet_id"));
                    if(outlet_id.startsWith("O"))
                    	outlet_id="0";
				*/


                        if (incharge_name == null)
                            incharge_name = " ";

                        if (owner_name == null)
                            owner_name = " ";

                        if (address == null)
                            address = " ";


                        String bonus_party_type = c3.getString(c3.getColumnIndex("bonus_party_type"));


                        String is_deactivated = "";
                        if (isDeactivated.equalsIgnoreCase("1"))
                            is_deactivated = "0";
                        else
                            is_deactivated = "1";

                        try {

                            Log.e("isNgo", isNgo);
                            if (new_outlet_code.startsWith("O"))
                                ob1.put("id", "0");
                            else
                                ob1.put("id", new_outlet_code);
                            /*						ob1.put("outlet_id",outlet_id );
                             */
                            ob1.put("temp_id", new_outlet_code);
                            ob1.put("name", outlet_name);
                            ob1.put("in_charge", incharge_name);
                            ob1.put("owner_name", owner_name);
                            ob1.put("address", address);
                            ob1.put("telephone", " ");
                            ob1.put("mobile", mobile);
                            ob1.put("market_id", market_id);
                            ob1.put("territory_id", territory_id);
                            ob1.put("category_id", outlet_category_id);
                            ob1.put("bonus_party_type", bonus_party_type);
                            ob1.put("is_ngo_type", isNgo);
                            ob1.put("user_id", userId);
                            ob1.put("institute_id", ngo_ins_id);
                            ob1.put("is_pharma_type", pharma);
                            ob1.put("latitude", lat);
                            ob1.put("langitude", lang);
                            ob1.put("is_active", is_deactivated);
                            ob1.put("isUpdated", isUpdated);
                            ob1.put("updated_at", updated_at);
                            ob1.put("is_within_group", is_within_group);
                        } catch (JSONException e) {
                            // TODO Auto-generated catch block
                            e.printStackTrace();
                        }
                        arrJson.put(ob1);

                    } while (c3.moveToNext());
                }
                try {

                    ob.put("mac", MAC_Number);
                    ob.put("so_id", getPreference("SO"));
                    ob.put("outlet_list", arrJson);
                } catch (Exception e) {
                }


            }

        }

        Log.e("OutletJson", ob.toString());
        return ob.toString();
    }


    class AsyncCreateOutlet_Table extends AsyncTask<String, String, String> {

        String outlet = "";

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            outlet = CreateNewOutlet();
            pDialog = new ProgressDialog(SyncActivity.this);
            pDialog.setMessage("Outlet updating. Please wait.....");
            pDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            pDialog.setIndeterminate(false);
            pDialog.setCancelable(false);
            pDialog.show();
        }

        @Override
        protected String doInBackground(String... args) {


            try {
                String url = URL.Create_temp_Outlet;


                //  Log.e("", "Create_Outlet(): " + CreateNewOutlet());
                Log.e("Create_Outlet", outlet);
                responseCreateNewOutlet = JsonParse.makeServiceCall(url, outlet);
                Log.e("Create_Outlet", outlet + "       " + responseCreateNewOutlet);
                //responseCreateNewOutlet = JsonParse.makeServiceCall("http://192.168.0.183/pushdata.php",  CreateNewOutlet());

                // Log.e("responseCreateNewOutlet2", responseCreateNewOutlet);

            } catch (Exception e) {

                Log.e("", "Create_Outlet(): " + e.getLocalizedMessage());
            }

            return null;
        }

        @Override
        protected void onPostExecute(String file_url) {

            runOnUiThread(new Runnable() {
                @Override
                public void run() {


                    try {

                        if (responseCreateNewOutlet != null) {

                            JSONObject jsonCreateMarket = new JSONObject(responseCreateNewOutlet);
                            JSONObject jsonObjMarket = jsonCreateMarket.getJSONObject("outlet");

                            if (jsonObjMarket.has("replaced_relation")) {
                                JSONArray jsonObjRelation = jsonObjMarket.getJSONArray("replaced_relation");

                                Log.e("Length:", "" + jsonObjRelation.length());

                                for (int i = 0; i < jsonObjRelation.length(); i++) {
                                    JSONObject c = jsonObjRelation.getJSONObject(i);
                                    String newID = c.getString("new_id");
                                    String previous_id = c.getString("previous_id");

                                    Log.e("newID", newID);
                                    Log.e("previous_id", previous_id);

                                    db.update_table_with_id("temp_outlets", "outlet_id", newID, previous_id);
                                    HashMap<String, String> outletMarket = new HashMap<String, String>();
                                    outletMarket.put("isPushed", "1");
                                    outletMarket.put("isUpdated", "1");
                                    db.UpdateTable(outletMarket, "temp_outlets", "outlet_id", newID);
//                                    db.update_table_with_id("memos", "outlet_id", newID, previous_id);
//                                    db.update_table_with_id("payments", "outlet_id", newID, previous_id);
//                                    db.update_table_with_id("doctor_registration", "outlet_id", newID, previous_id);
//                                    db.update_table_with_id("gift_issue", "outlet_id", newID, previous_id);
//                                    db.update_table_with_id("product_boolean_table", "outlet_id", newID, previous_id);
//                                    db.update_table_with_id("ncp_returns", "outlet_id", newID, previous_id);
//                                    db.update_table_with_id("doctor_visit", "pharmacy_id", newID, previous_id);
//                                    db.update_table_with_id("credit_collections", "outlet_id", newID, previous_id);
//                                    db.update_table_with_id("memos_draft", "outlet_id", newID, previous_id);
//                                    db.update_table_with_id("outlet_visit", "outlet_id", newID, previous_id);


                                }
                            } else {
                                Log.e("Status:", "No Outlet List");

                            }
                            new OutOfPlanVisit().execute("");
                            pDialog.dismiss();
                        }


                    } catch (Exception e) {/*Toast.makeText(getApplicationContext(), Constants.SERVER_MESSAGE, 1000).show();*/}

                    pDialog.dismiss();
                }
            });


        }

    }

    //.........................................................VISIT PLAN.................................................
    class OutOfPlanVisit extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();

            pDialog = new ProgressDialog(SyncActivity.this);
            pDialog.setMessage("Vist Plan uploading. Please wait.....");
            pDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            pDialog.setIndeterminate(false);
            pDialog.setCancelable(false);
            pDialog.show();
        }

        @Override
        protected String doInBackground(String... args) {

            try {
                String url = URL.OutOfVisitPlan;

                JSONArray arrOb = new JSONArray();

                String query = "SELECT * FROM visit_plans WHERE isPushed=0 ";
                Cursor c = db.rawQuery(query);
                if (c != null) {
                    if (c.moveToFirst()) {
                        do {
                            JSONObject ob = new JSONObject();
                            ob.put("so_id", c.getString(c.getColumnIndex("so_id")));
                            ob.put("visit_plan_id", c.getString(c.getColumnIndex("visit_plan_id")));
                            ob.put("visit_plan_date", c.getString(c.getColumnIndex("visit_plan_date")));
                            ob.put("market_id", c.getString(c.getColumnIndex("market_id")));
                            ob.put("description", c.getString(c.getColumnIndex("description")));
                            arrOb.put(ob);

                        } while (c.moveToNext());
                    }

                }


                JSONObject obJson = new JSONObject();
                obJson.put("visit_list", arrOb);
                obJson.put("mac", MAC_Number);
                obJson.put("so_id", getPreference("SO"));
                Log.e("VISIT PLAN obJson", obJson.toString());
                response = JsonParse.makeServiceCall(url, obJson.toString());
                Log.e("VISIT PLAN RESPONSE:", response);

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

                        if (response != null) {

                            JSONObject jsonObj = new JSONObject(response);
                            JSONObject objson = jsonObj.getJSONObject("out_of_plan");

                            if (objson.getString("status").equalsIgnoreCase("1")) {
                                String query = "";
                                query = "UPDATE visit_plans SET  isPushed='1' WHERE isPushed='0'";
                                db.excQuery(query);

                            }


                        } else {
                            Log.e("ServiceHandler", "Couldn't get any data from the url");
                        }
                    } catch (Exception e) {
                        Toast.makeText(getApplicationContext(), Constants.SERVER_MESSAGE, Toast.LENGTH_LONG).show();
                    }

                    pDialog.dismiss();
                }
            });

//						new  AsyncMemo_Table().execute("");
            new AttdencePush().execute("");


        }

    }


    //.........................................................ATTENDANCE.................................................
    class AttdencePush extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();

            pDialog = new ProgressDialog(SyncActivity.this);
            pDialog.setMessage("Attendance Push. Please wait.....");
            pDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            pDialog.setIndeterminate(false);
            pDialog.setCancelable(false);
            pDialog.show();
        }

        @Override
        protected String doInBackground(String... args) {

            try {
                String url = URL.Attendance_push;

                JSONArray arrOb = new JSONArray();

                String query = "SELECT * FROM attendance WHERE is_push=0";
                Cursor c = db.rawQuery(query);
                if (c != null) {
                    if (c.moveToFirst()) {
                        do {
                            JSONObject ob = new JSONObject();
                            ob.put("in_out", c.getString(c.getColumnIndex("in_out")));
                            ob.put("time", c.getString(c.getColumnIndex("time")));
                            ob.put("date", c.getString(c.getColumnIndex("date")));
                            ob.put("lat", c.getString(c.getColumnIndex("lat")));
                            ob.put("lan", c.getString(c.getColumnIndex("lan")));
                            arrOb.put(ob);

                        } while (c.moveToNext());
                    }

                }


                JSONObject obJson = new JSONObject();
                obJson.put("attendance_data", arrOb);
                obJson.put("mac", MAC_Number);
                obJson.put("office_id",OfficeID);
                obJson.put("territory_id", getPreference("Territory_Id"));
                obJson.put("so_id", getPreference("SO"));
                Log.e("atteandaceRequestPush", obJson.toString());
                response = JsonParse.makeServiceCall(url, obJson.toString());
                Log.e("atteandaceRequestPushR:", response);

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

                        if (response != null) {
                            Log.e("atteandaceRequest",response);
                            //JSONObject jsonObj = new JSONObject(response);
                            JSONObject objson =new JSONObject(response).getJSONObject("res");

                            if (objson.getString("status").equalsIgnoreCase("1")) {
                                String query = "";
                                query = "UPDATE attendance SET  is_push='1' WHERE is_push='0'";
                                db.excQuery(query);

                            }


                        } else {
                            Log.e("ServiceHandler", "Couldn't get any data from the url");
                        }
                    } catch (Exception e) {
                        Toast.makeText(getApplicationContext(), Constants.SERVER_MESSAGE, Toast.LENGTH_LONG).show();
                    }

                    pDialog.dismiss();
                }
            });

//						new  AsyncMemo_Table().execute("");
            new AsyncDeleteMemo_Table().execute("");


        }

    }

    //-----------------------------DeleteMemo_Table-------------------------------------

    class AsyncDeleteMemo_Table extends AsyncTask<String, String, String> {
        String responseDeleteMemo = "";

        @Override
        protected void onPreExecute() {
            super.onPreExecute();

            pDialog = new ProgressDialog(SyncActivity.this);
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
                        ob.put("mac", MAC_Number);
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
                        Toast.makeText(SyncActivity.this, Constants.SERVER_MESSAGE, Toast.LENGTH_LONG).show();
                    }

                    pDialog.dismiss();

                }
            });


//			Toast.makeText(getApplicationContext(), "Data push succesfully done!", Toast.LENGTH_LONG).show();
//			new AsyncDeleteOutlet_Table().execute();
            new AsyncMemo_Table().execute("");
        }
    }

    //..................................................................MEMO PUSH....................................................

    public ArrayList Memos() {

        ItemListFromDB.clear();

        Runtime.getRuntime().gc();

        Runtime.getRuntime().freeMemory();

        String MemosJsonValue2 = "", MemosJsonValue1 = "", MemosJsonValue = "";
        String MemosDetailsJsonValue2 = "", MemosDetailsJsonValue1 = "", MemosDetailsJsonValue = "";

        ArrayList jsonWhole = new ArrayList();

        // Log.e("SharePref In memo", "............." + getPreference("PushUnPushed"));

        if (getPreference("PushUnPushed").equalsIgnoreCase("NO PREFERENCE")) {
            db.excQuery("UPDATE memos SET isPushed=0 WHERE isPushed=1");
        }

        Cursor c10 = db.rawQuery("SELECT * FROM challan WHERE isAck=0 AND received_date!='null'");
        //  Log.e("MemoCount:", "............." + c10.getCount());
        // Log.e("countvalue", String.valueOf(c10.getCount()));

        if (c10.getCount() != 0) {
            Runtime.getRuntime().gc();
            Runtime.getRuntime().freeMemory();

            //  Log.e("countvalue1", String.valueOf(c10.getCount()));
            //System.exit(0);
            executed = 1;
        }

        c10.close();

        Log.e("loopexecute", "loop executed");
        Cursor c6 = db.rawQuery("SELECT * FROM memos WHERE isPushed=0 AND provided_bonus=0 AND market_id NOT LIKE 'MK%' AND outlet_id NOT LIKE 'O%'");
        Log.e("MemoCount:", "............." + c6.getCount());
        if (c6 != null) {
            if (c6.moveToFirst()) {
                do {
                    memo_no = c6.getString(c6.getColumnIndex("memo_no"));
                    //String memo_date = c6.getString(c6.getColumnIndex("memo_date"));
//					String memo_date = c6.getString(c6.getColumnIndex("updated_at"));
                    String memo_date = c6.getString(c6.getColumnIndex("memo_date_time"));
                    String outlet_id = c6.getString(c6.getColumnIndex("outlet_id"));
                    String market_id = c6.getString(c6.getColumnIndex("market_id"));
                    String gross_value = roundTwoDecimals(c6.getDouble(c6.getColumnIndex("gross_value")));
                    String cash_received = roundTwoDecimals(c6.getDouble(c6.getColumnIndex("cash_received")));
                    String credit_amount = c6.getString(c6.getColumnIndex("credit_amount"));
                    String is_active = c6.getString(c6.getColumnIndex("is_active"));
                    String Latitude = "" + c6.getDouble(c6.getColumnIndex("Latitude"));
                    String Longitude = "" + c6.getDouble(c6.getColumnIndex("Longitude"));
                    String from_app = c6.getString(c6.getColumnIndex("from_app"));
                    String isDistibutor = c6.getString(c6.getColumnIndex("isDistibutor"));
                    String total_discount = c6.getString(c6.getColumnIndex("total_discount"));
                    String start_time= c6.getString(c6.getColumnIndex(Constants.MEMO_START_TIME));
                    String end_time =c6.getString(c6.getColumnIndex(Constants.MEMO_END_TIME));
                    Cursor c7 = db.rawQuery("SELECT * FROM memo_details WHERE memo_no='" + memo_no + "'");
                    if (c7 != null) {
                        if (c7.moveToFirst()) {
                            do {
                                String memo_id = c7.getString(c7.getColumnIndex("memo_no"));
                                String product_id = c7.getString(c7.getColumnIndex("product_id"));
                                String current_inventory_id = c7.getString(c7.getColumnIndex("current_inventory_id"));
                                String product_type = c7.getString(c7.getColumnIndex("product_type"));
                                String sales_qty = c7.getString(c7.getColumnIndex("quantity"));
                                String price = c7.getString(c7.getColumnIndex("price"));
                                String product_price_id = "";
                                String bonus_product_id = c7.getString(c7.getColumnIndex("bonus_id"));
                                String isBonus = c7.getString(c7.getColumnIndex("is_bonus"));
                                String discount_type = c7.getString(c7.getColumnIndex("discount_type"));
                                String policy_type = c7.getString(c7.getColumnIndex("policy_type"));
                                String discount_amount = c7.getString(c7.getColumnIndex("discount_amount"));
                                String measurement_unit_id = c7.getString(c7.getColumnIndex("Unit_id"));
                                String policy_id = c7.getString(c7.getColumnIndex("policy_id"));
                                String virtual_product_id = c7.getString(c7.getColumnIndex("virtual_product_id"));
                                String price_id = c7.getString(c7.getColumnIndex("price_id"));// 21 April 2021
                                String combination_id = c7.getString(c7.getColumnIndex("combination_id"));// 21 April 2021
                                String selected_set = "";// 30 May 2021 , Added by Naser. for set selection
                                String provided_qty = "";// 30 May 2021 , Added by Naser. for set selection
                                if (c7.getString(c7.getColumnIndex("selected_set")) != null) {
                                    selected_set = c7.getString(c7.getColumnIndex("selected_set"));
                                }
                                if (c7.getString(c7.getColumnIndex("provided_qty")) != null) {
                                    provided_qty = c7.getString(c7.getColumnIndex("provided_qty"));
                                }
                                String vat = c7.getString(c7.getColumnIndex("vat"));// 21 April 2021
                                String bonus_qty = "0";
                                String bonus_inventory_id = "0";
                                product_price_id = "0";


                                HashMap<String, String> product_list_map = new HashMap<String, String>();
                                product_list_map.put("memo_id", memo_id);
                                product_list_map.put("product_id", product_id);
                                product_list_map.put("current_inventory_id", current_inventory_id);
                                product_list_map.put("product_type", product_type);
                                product_list_map.put("sales_qty", sales_qty);

                                if (price.equalsIgnoreCase(""))
                                    product_list_map.put("price", "0");
                                else
                                    product_list_map.put("price", price);


                                product_list_map.put("product_price_id", product_price_id);
                                product_list_map.put("virtual_product_id", virtual_product_id);
                                product_list_map.put("bonus_product_id", bonus_product_id);
                                product_list_map.put("measurement_unit_id", measurement_unit_id);
                                product_list_map.put("bonus_qty", bonus_qty);
                                product_list_map.put("bonus_inventory_id", bonus_inventory_id);
                                product_list_map.put("discount_type", discount_type);
                                product_list_map.put("discount_amount", discount_amount);
                                product_list_map.put("policy_type", policy_type);
                                product_list_map.put("policy_id", policy_id);
                                product_list_map.put("price_id", price_id); // 21 April 2021
                                product_list_map.put("combination_id", combination_id);// 21 April 2021
                                product_list_map.put("vat", vat);// 21 April 2021
                                product_list_map.put("selected_set", selected_set);// 30 May 2021 , Added by Naser. for set selection
                                product_list_map.put("provided_qty", provided_qty);// 30 May 2021 , Added by Naser. for set selection


                                if ((price.trim().equalsIgnoreCase("") && isBonus.equalsIgnoreCase("1")) || (price.trim().equalsIgnoreCase("0.0") && isBonus.equalsIgnoreCase("1")) || (price.trim().equalsIgnoreCase("0") && isBonus.equalsIgnoreCase("1"))) {
                                    product_list_map.put("is_bonus", "0");
                                } else {

                                    product_list_map.put("is_bonus", "1");
                                }

                                if (isBonus.equalsIgnoreCase("3"))
                                    product_list_map.put("is_bonus", isBonus);

                                ItemListFromDB.add(product_list_map);

                            } while (c7.moveToNext());

                        }
                    }
                    Log.e("itemListFromDB", new Gson().toJson(ItemListFromDB));
                    ItemListFromDBExpire.clear();
                    Cursor c8 = db.rawQuery("SELECT * FROM memo_details_batch_exp WHERE memo_no='" + memo_no + "'");
                    if (c8 != null) {
                        if (c8.moveToFirst()) {
                            do {

                                String memo_no = c8.getString(c8.getColumnIndex("memo_no"));

                                Log.e("memo_no: ", memo_no);

                                String product_id = c8.getString(c8.getColumnIndex("product_id"));
                                String quantity = c8.getString(c8.getColumnIndex("quantity"));
                                String batch_no = c8.getString(c8.getColumnIndex("batch_no"));
                                String expire_date = c8.getString(c8.getColumnIndex("expire_date"));

                                HashMap<String, String> product_list_map = new HashMap<String, String>();
                                product_list_map.put("product_id", product_id);
                                product_list_map.put("quantity", quantity);
                                product_list_map.put("batch_no", batch_no);
                                product_list_map.put("expire_date", expire_date);
                                ItemListFromDBExpire.add(product_list_map);
                            }
                            while (c8.moveToNext());

                        }
                    }

                    VALUE.clear();
                    /* Pushing Deposit */
                    String tax_amount = "", tax_no = "", instrument_no = "", payment_id = "";
                    Cursor c9 = db.rawQuery("SELECT * FROM payments WHERE memo_no='" + memo_no + "'");

                    Log.e("diposit SIze", c9.getCount() + "");
                    if (c9 != null) {
                        if (c9.moveToFirst()) {
                            do {
                                HashMap<String, String> map = new HashMap<String, String>();
                                map.put("payment_temp_id", c9.getString(c9.getColumnIndex("payment_temp_id")));
                                map.put("outlet_id", c9.getString(c9.getColumnIndex("outlet_id")));
                                map.put("memo_no", c9.getString(c9.getColumnIndex("memo_no")));

                                Double memoValue = c9.getDouble(c9.getColumnIndex("memo_value"));
                                map.put("memo_value", roundTwoDecimals(memoValue));

                                Double dueAmount = c9.getDouble(c9.getColumnIndex("due_amount"));
                                map.put("credit_or_due", roundTwoDecimals(dueAmount));

                                Double paidAmount = c9.getDouble(c9.getColumnIndex("paid_amount"));
                                map.put("payment_amount", roundTwoDecimals(paidAmount));

                                String instType = c9.getString(c9.getColumnIndex("inst_type"));
                                map.put("inst_type", instType);

                                if (instType.equalsIgnoreCase("1")) {
                                    map.put("inst", "0");
                                } else {
                                    map.put("inst", c9.getString(c9.getColumnIndex("inst")));
                                }


                                String tax_amount2 = c9.getString(c9.getColumnIndex("tax_amount"));
                                Log.e("-tax_amount2---", "tax_amount2: " + tax_amount2);
                                if (tax_amount2 == null)
                                    map.put("tax_amount", tax_amount);
                                else
                                    map.put("tax_amount", tax_amount2);

                                String tax_no2 = c9.getString(c9.getColumnIndex("tax_no"));
                                if (tax_no2 == null)
                                    map.put("tax_no", tax_no);
                                else
                                    map.put("tax_no", tax_no2);

                                String instrument_no2 = c9.getString(c9.getColumnIndex("instrument_no"));
                                if (instrument_no2 == null)
                                    map.put("instrument_no", instrument_no);
                                else
                                    map.put("instrument_no", instrument_no2);

                                String payment_id2 = c9.getString(c9.getColumnIndex("payment_id"));
                                if (payment_id2 == null)
                                    map.put("payment_id", payment_id);
                                else
                                    map.put("payment_id", payment_id2);

                                map.put("inst_no", "");
                                map.put("bank_branch", c9.getString(c9.getColumnIndex("bank_branch_id")));
                                map.put("collect_date", c9.getString(c9.getColumnIndex("collect_date")));
                                map.put("memo_date", c9.getString(c9.getColumnIndex("memo_date")));
                                map.put("so_id", getPreference("SO"));
                                map.put("is_credit_collection", c9.getString(c9.getColumnIndex("is_credit_collection")));
                                VALUE.add(map);
                            }
                            while (c9.moveToNext());

                        }
                    }


                    CREDITCOLLECTIONPUSH.clear();
                    Cursor c15 = db.rawQuery("SELECT * FROM credit_collections WHERE memo_no='" + memo_no + "'");
                    if (c15 != null) {
                        if (c15.moveToFirst()) {
                            do {
                                HashMap<String, String> map = new HashMap<String, String>();
                                map.put("outlet_id", c15.getString(c15.getColumnIndex("outlet_id")));
                                map.put("date", c15.getString(c15.getColumnIndex("date")));
                                map.put("memo_no", c15.getString(c15.getColumnIndex("memo_no")));
                                // DecimalFormat myFormatter = new DecimalFormat("############");
                                Log.e("memo_Value", c15.getDouble(c15.getColumnIndex("memo_value")) + "  " + c15.getDouble(c15.getColumnIndex("memo_value")) + "due_amount" + c15.getDouble(c15.getColumnIndex("due_amount")) + "paid_amount" + c15.getDouble(c15.getColumnIndex("paid_amount")));
                                Log.e("memo_Value2", "" + c15.getDouble(c15.getColumnIndex("memo_value")));
                                map.put("memo_value", "" + c15.getDouble(c15.getColumnIndex("memo_value")));
                                map.put("collect_date", c15.getString(c15.getColumnIndex("collect_date")));
                                map.put("inst_type", c15.getString(c15.getColumnIndex("inst_type")));
                                map.put("due_amount", "" + c15.getDouble(c15.getColumnIndex("due_amount")));
                                map.put("paid_amount", "" + c15.getDouble(c15.getColumnIndex("paid_amount")));
                                map.put("so_id", getPreference("SO"));

                                CREDITCOLLECTIONPUSH.add(map);


                            } while (c15.moveToNext());
                        }
                    }

                    INSTALLMENTPUSH.clear();

                    String query = "SELECT * FROM instrument_no WHERE memo_no='" + memo_no + "'";
                    Cursor c22 = db.rawQuery(query);

                    int count2 = c22.getCount();

                    if (c22 != null) {
                        if (c22.moveToFirst()) {
                            do {
                                HashMap<String, String> map = new HashMap<String, String>();
                                map.put("id", c22.getString(c22.getColumnIndex("_id")));
                                map.put("so_id", getPreference("SO"));
                                map.put("instrument_no_id", c22.getString(c22.getColumnIndex("instrument_no_id")));
                                map.put("instrument_no_name", c22.getString(c22.getColumnIndex("instrument_no_name")));
                                map.put("memo_no", c22.getString(c22.getColumnIndex("memo_no")));
                                map.put("memo_value", c22.getDouble(c22.getColumnIndex("memo_value")) + "");
                                map.put("isUsed", c22.getString(c22.getColumnIndex("isUsed")));
                                map.put("payment", c22.getDouble(c22.getColumnIndex("payment")) + "");
                                map.put("payment_id", c22.getString(c22.getColumnIndex("payment_id")));
                                map.put("isPushed", c22.getString(c22.getColumnIndex("isPushed")));
                                map.put("updated_at", c22.getString(c22.getColumnIndex("updated_at")));

                                INSTALLMENTPUSH.add(map);
                                //Toast.makeText(this, ""+INSTALLMENTPUSH.size(), Toast.LENGTH_SHORT).show();

                            } while (c22.moveToNext());
                        }
                    }


                    DEPOSITPUSH.clear();

                    String query23 = "SELECT * FROM deposits WHERE memo_no='" + memo_no + "'";
                    Log.e("depositquery", query23);
                    Cursor c16 = db.rawQuery(query23);

                    if (c16 != null) {
                        if (c16.moveToFirst()) {
                            do {
                                HashMap<String, String> map = new HashMap<String, String>();
                                map.put("so_id", getPreference("SO"));
                                map.put("deposit_id", c16.getString(c16.getColumnIndex("deposit_id")));
                                map.put("type", c16.getString(c16.getColumnIndex("instrument_type_id")));
                                map.put("instrument_type", c16.getString(c16.getColumnIndex("inst_id")));
                                //map.put("instrument_type_id", c16.getString(c16.getColumnIndex("instrument_type_id")));
                                //map.put("inst_id", c16.getString(c16.getColumnIndex("inst_id")));
                                map.put("instrument_ref_no", c16.getString(c16.getColumnIndex("instrument_ref_no")));
                                map.put("slip_no", c16.getString(c16.getColumnIndex("deposit_slip_no")));
                                map.put("deposit_date", c16.getString(c16.getColumnIndex("deposit_date")));
                                map.put("week_id", c16.getString(c16.getColumnIndex("sales_week_id")));

                                Double depositAmount = c16.getDouble(c16.getColumnIndex("deposit_amount"));
                                map.put("deposit_amount", roundTwoDecimals(depositAmount));

                                map.put("bank_banch_id", c16.getString(c16.getColumnIndex("bank_banch_id")));
                                map.put("memo_id", c16.getString(c16.getColumnIndex("memo_no")));
                                map.put("post_deposit_id", c16.getString(c16.getColumnIndex("post_deposit_id")));
                                map.put("payment_id", c16.getString(c16.getColumnIndex("payment_id")));
                                DEPOSITPUSH.add(map);


                            } while (c16.moveToNext());
                        }
                    }

                    MemosJsonValue = memos_Json(MAC_Number, memo_no, memo_date, SO, outlet_id, market_id, TerritoryId, gross_value, cash_received, Latitude, Longitude, from_app, isDistibutor, ItemListFromDB, ItemListFromDBExpire, VALUE, CREDITCOLLECTIONPUSH, INSTALLMENTPUSH, DEPOSITPUSH, db, total_discount,start_time,end_time);
                    jsonWhole.add(MemosJsonValue);
                    ItemListFromDB.clear();
                } while (c6.moveToNext());
            }
        }

        Log.e("jsonWhole", ": " + jsonWhole.toString());

        return jsonWhole;
    }

    private String ConvertToDispencer(String product_id, String quantity, String measurement_unit_id, DatabaseHandler db) {


        try {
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

                    Cursor cursor1 = db.rawQuery("select qty_in_base from unit_details where product_id='" + product_id + "' and measurement_unit_id ='" + getsaleUnit(product_id) + "'");

                    cursor1.moveToFirst();

                    if (cursor1.getCount() > 0 && cursor1 != null) {

                        quantityd = quantityd / cursor1.getDouble(0);
                    }

                } else {
                    Cursor cursor1 = db.rawQuery("select qty_in_base from unit_details where product_id='" + product_id + "' and measurement_unit_id ='" + getsaleUnit(product_id) + "'");

                    cursor1.moveToFirst();

                    if (cursor1.getCount() > 0 && cursor1 != null) {

                        quantityd = quantityd / cursor1.getDouble(0);
                        quantityd = Double.parseDouble(ParentActivity.SpecialroundTwoDecimals(quantityd + ""));
                        Log.e("quantityd/", quantityd + "");
                    }
                    cursor1.close();
                }

                cursor.close();

                return quantityd + "";

            }
        } finally {
            Runtime.getRuntime().gc();
        }
    }

    private String getsaleUnit(String product_id) {

        Cursor c = db.rawQuery("select sale_unit_id from products where  product_id='" + product_id + "'");
        c.moveToFirst();
        if (c != null && c.getCount() > 0) {

            return c.getString(0);

        } else
            return "7";

    }

    public String memos_Json(String mac, String memo_no, String memo_date, String sales_person_id, String outlet_id, String market_id, String territory_id, String gross_value, String cash_recieved, String latitude, String longitude, String from_app, String isDistibutor, ArrayList<HashMap<String,
            String>> arraylistContent,
                             ArrayList<HashMap<String, String>> arraylistContentExpire,
                             ArrayList<HashMap<String, String>> arraylistPayment, ArrayList<HashMap<String,
            String>> arraylistCollection, ArrayList<HashMap<String, String>> arraylistInstrument,
                             ArrayList<HashMap<String, String>> arraylistDeposit, DatabaseHandler db,
                             String total_discount,String start_time ,String endTime) {

        try {
            String Json = "";
            JSONArray ParentArray = new JSONArray();
            JSONArray ChildArray = new JSONArray();
            JSONArray ChildArray1 = new JSONArray();
            JSONArray ChildArrayExpire = new JSONArray();
            JSONArray ChildArrayCreditCollection = new JSONArray();
            JSONArray ChildArrayInstallment = new JSONArray();
            JSONArray ChildArrayDeposit = new JSONArray();
            JSONArray ChildArrayIMEI = new JSONArray();
            JSONObject ob111 = new JSONObject();
            JSONObject ob1222 = new JSONObject();
            JSONObject ob1IMEI = new JSONObject();

            JSONObject ob = new JSONObject();
//          ob.put("bill",TempData.Total);
            ob.put("memo_no", memo_no);
            ob.put("memo_date", memo_date);
            ob.put("sales_person_id", sales_person_id);
            ob.put("outlet_id", outlet_id);
            ob.put("market_id", market_id);
            ob.put("territory_id", territory_id);
            ob.put("Child_Territory_Id", getPreference("Child_Territory_Id"));
            ob.put("gross_value", gross_value);
            ob.put("cash_recieved", cash_recieved);
            ob.put("latitude", latitude);
            ob.put("longitude", longitude);
            ob.put("from_app", from_app);
            ob.put("isDistibutor", isDistibutor);
            ob.put("total_discount", total_discount);
            ob.put(Constants.MEMO_START_TIME, start_time);
            ob.put(Constants.MEMO_END_TIME, endTime);
            ob.put("store_id", StoreId);

            Log.e("MEMO SIZE:", "" + arraylistContent.size());
            Log.e("itemListFromDB", new Gson().toJson(arraylistContent));
            for (int i = 0; i < arraylistContent.size(); i++) {
                HashMap<String, String> map = arraylistContent.get(i);
                JSONObject ob1 = new JSONObject();
                ob1.put("product_id", map.get("product_id"));
                Log.e("", "product_id: " + map.get("product_id"));
//	        	           ob1.put("current_inventory_id",  map.get("current_inventory_id"));
                ob1.put("current_inventory_id", "");
                ob1.put("product_type", map.get("product_type"));
                if (map.get("measurement_unit_id") == null || map.get("measurement_unit_id").equalsIgnoreCase("null") || map.get("measurement_unit_id").equalsIgnoreCase("")) {
                    ob1.put("measurement_unit_id", 0);
                    ob1.put("sales_qty_in_dispencer", map.get("sales_qty"));
                } else {
                    ob1.put("measurement_unit_id", map.get("measurement_unit_id"));
                    ob1.put("sales_qty_in_dispencer", ConvertToDispencer(map.get("product_id"), map.get("sales_qty"), map.get("measurement_unit_id"), db) + "");

                }


                ob1.put("sales_qty", map.get("sales_qty"));

                if (map.get("price").equalsIgnoreCase(""))
                    ob1.put("price", "0");
                else
                    ob1.put("price", map.get("price"));

                ob1.put("product_price_id", map.get("product_price_id"));
                ob1.put("bonus_qty", map.get("bonus_qty"));
                ob1.put("virtual_product_id", map.get("virtual_product_id"));
                ob1.put("is_bonus", map.get("is_bonus"));
                ob1.put("bonus_product_id", map.get("bonus_product_id"));
                ob1.put("bonus_inventory_id", map.get("bonus_inventory_id"));
                ob1.put("policy_type", map.get("policy_type"));
                ob1.put("policy_id", map.get("policy_id"));
                ob1.put("vat", map.get("vat"));// 21 April , 2021
                ob1.put("price_id", map.get("price_id"));// 21 April , 2021
                ob1.put("combination_id", map.get("combination_id"));// 21 April , 2021

                Log.e("discount_type", map.get("discount_type") + "tanvir");
                if (map.get("discount_type") == null)
                    ob1.put("discount_type", "");
                else
                    ob1.put("discount_type", map.get("discount_type"));

                if (map.get("discount_amount") == null)
                    ob1.put("discount_amount", "0");
                else
                    ob1.put("discount_amount", map.get("discount_amount"));

                if (map.get("selected_set") == null)
                    ob1.put("selected_set", "");
                else
                    ob1.put("selected_set", map.get("selected_set"));

                if (map.get("provided_qty") == null)
                    ob1.put("provided_qty", "");
                else
                    ob1.put("provided_qty", map.get("provided_qty"));

                ChildArray.put(ob1);
            }


            for (int i = 0; i < arraylistPayment.size(); i++) {
                HashMap<String, String> map = arraylistPayment.get(i);
                JSONObject ob2 = new JSONObject();
                ob2.put("payment_temp_id", map.get("payment_temp_id"));
                ob2.put("outlet_id", map.get("outlet_id"));
                ob2.put("memo_no", map.get("memo_no"));
                ob2.put("memo_value", map.get("memo_value"));
                ob2.put("credit_or_due", map.get("credit_or_due"));
                ob2.put("payment_amount", map.get("payment_amount"));
                ob2.put("inst_type_id", map.get("inst"));
                ob2.put("type", map.get("inst_type"));

                ob2.put("tax_amount", map.get("tax_amount"));
                ob2.put("tax_no", map.get("tax_no"));

                ob2.put("instrument_no", map.get("instrument_no"));
                ob2.put("payment_id", map.get("payment_id"));

                ob2.put("inst_no", map.get("inst_no"));
                ob2.put("bank_branch_id", map.get("bank_branch"));
                ob2.put("collect_date", map.get("collect_date"));
                ob2.put("memo_date", map.get("memo_date"));
                ob2.put("so_id", map.get("so_id"));
                ob2.put("is_credit_collection", map.get("is_credit_collection"));
                ChildArray1.put(ob2);

            }

            Log.e("MEMO Expire SIZE:", "" + arraylistContentExpire.size());
            for (int i = 0; i < arraylistContentExpire.size(); i++) {
                HashMap<String, String> map = arraylistContentExpire.get(i);
                JSONObject ob1 = new JSONObject();
                ob1.put("product_id", map.get("product_id"));
                Log.e("", "product_id: " + map.get("product_id"));
                ob1.put("quantity", map.get("quantity"));
                ob1.put("batch_no", map.get("batch_no"));
                ob1.put("expire_date", map.get("expire_date"));
                ChildArrayExpire.put(ob1);
            }

            for (int i = 0; i < arraylistCollection.size(); i++) {
                HashMap<String, String> map = arraylistCollection.get(i);
                JSONObject ob13 = new JSONObject();
                ob13.put("outlet_id", map.get("outlet_id"));
                ob13.put("date", map.get("date"));
                ob13.put("memo_no", map.get("memo_no"));
                Log.e("memo_value2", map.get("memo_value"));
                ob13.put("memo_value", map.get("memo_value"));
                ob13.put("collect_date", map.get("collect_date"));
                ob13.put("inst_type", map.get("inst_type"));
                ob13.put("due_amount", map.get("due_amount"));
                ob13.put("paid_amount", map.get("paid_amount"));
                ob13.put("so_id", map.get("so_id"));
                ChildArrayCreditCollection.put(ob13);
            }

            for (int i = 0; i < arraylistInstrument.size(); i++) {
                HashMap<String, String> map = arraylistInstrument.get(i);
                JSONObject ob12 = new JSONObject();
                ob12.put("so_id", map.get("so_id"));
                ob12.put("id", map.get("id"));
                ob12.put("instrument_no_id", map.get("instrument_no_id"));
                ob12.put("instrument_no_name", map.get("instrument_no_name"));
                ob12.put("memo_no", map.get("memo_no"));
                ob12.put("memo_value", map.get("memo_value"));
                ob12.put("isUsed", map.get("isUsed"));
                ob12.put("payment", map.get("payment"));
                ob12.put("payment_id", map.get("payment_id"));
                ob12.put("isPushed", map.get("isPushed"));
                ob12.put("updated_at", map.get("updated_at"));
                ChildArrayInstallment.put(ob12);
                Log.e("inst_list", ChildArrayInstallment.toString());
            }

            for (int i = 0; i < arraylistDeposit.size(); i++) {
                HashMap<String, String> map = arraylistDeposit.get(i);
                JSONObject ob14 = new JSONObject();
                ob14.put("so_id", map.get("so_id"));
                ob14.put("deposit_id", map.get("deposit_id"));
                ob14.put("type", map.get("type"));
                ob14.put("instrument_type", map.get("instrument_type"));
                ob14.put("instrument_ref_no", map.get("instrument_ref_no"));
                ob14.put("slip_no", map.get("slip_no"));
                ob14.put("deposit_date", map.get("deposit_date"));
                ob14.put("week_id", map.get("week_id"));
                ob14.put("deposit_amount", map.get("deposit_amount"));
                ob14.put("bank_branch_id", map.get("bank_banch_id"));
                ob14.put("memo_id", map.get("memo_id"));
                ob14.put("post_deposit_id", map.get("post_deposit_id"));
                ob14.put("payment_id", map.get("payment_id"));
                ChildArrayDeposit.put(ob14);
                Log.e("arrayjson", ChildArrayDeposit.toString());
            }

            //ob1IMEI.put("mac",mac);
            //ChildArrayIMEI.put(ob1IMEI);

            ob.put("mac", mac);
            ob.put("so_id", sales_person_id);
            ob.put("memo_details", ChildArray);
            ob.put("payment_list", ChildArray1);
            ob.put("memo_details_batch_expire_date", ChildArrayExpire);
            ob.put("credit_collection", ChildArrayCreditCollection);
            ob.put("intrument_value", ChildArrayInstallment);
            ob.put("deposit_value", ChildArrayDeposit);
            ob1222.put("memo_list", ob);
            Log.e("Memo_Json", ob1222.toString());
            return ob1222.toString();


        } catch (Exception e) {
            Log.e("error", e.getMessage());
            e.printStackTrace();
        } finally {
            Runtime.getRuntime().gc();
        }

        return "NO RESPONSE";
    }

    class AsyncMemo_Table extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {

            super.onPreExecute();

            pDialog = new ProgressDialog(SyncActivity.this);
            pDialog.setMessage(" Updating memo. Please wait.....");
            pDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            pDialog.setIndeterminate(false);
            pDialog.setCancelable(false);
            pDialog.show();

        }

        @Override
        protected String doInBackground(String... args) {

            //Log.e("HHHHHHHHHHHHHHHHHHH","*************MEMOS()**===***" +Memos());
            ArrayList requestJson = Memos();
            Log.e("requestJson", new Gson().toJson(requestJson));

            try {

                String url = URL.Memos;

                for (int i = 0; i < requestJson.size(); i++) {
                    Log.e("requestJson_memo", requestJson.get(i).toString());
                    responseMemos = JsonParse.makeServiceCall(url, requestJson.get(i).toString());

                    Log.e("responseMemosvalues", responseMemos);

                    try {

                        if (responseMemos != null) {

                            Log.e("responseMemosvalues_", responseMemos);

                            JSONObject jsonMemo = new JSONObject(responseMemos);
                            JSONObject jsonObjMemo = jsonMemo.getJSONObject("memo");
                            JSONObject jsonObjDepositt = jsonObjMemo.getJSONObject("deposit_value");
                            JSONObject jsonObjInstruement = jsonObjMemo.getJSONObject("intrument_value");
                            JSONObject jsonObCreditCollection = jsonObjMemo.getJSONObject("credit_collection");
                            JSONObject responsPayment = jsonObjMemo.getJSONObject("payments");

                            if (jsonObjMemo.has("update_memo")) {

                                JSONObject data = jsonObjMemo.getJSONObject("update_memo").getJSONObject("Memo");
                                JSONArray memodetails = data.getJSONArray("memo_details");



                                String memo_no = data.getString("memo_no");

                                db.excQuery("delete from memos where memo_no="+memo_no);
                                db.excQuery("delete from memo_details where memo_no="+memo_no);

                                String memo_date = data.getString("memo_date");
                                String sales_person_id = data.getString("sales_person_id");
                                String outlet_id = data.getString("outlet_id");
                                String market_id = data.getString("market_id");
                                String territory_id = data.getString("territory_id");
                                String gross_value = data.getString("gross_value");
                                String adjustment_amount = data.getString("adjustment_amount");
                                String adjustment_note = data.getString("adjustment_note");
                                String cash_recieved = data.getString("cash_recieved");
                                String credit_amount = data.getString("credit_amount");
                                String latitude = data.getString("latitude");
                                String longitude = data.getString("longitude");
                                String action = data.getString("action");
                                String isDist = data.getString("is_distributor");
                                String updated_at = data.getString("updated_at");
                                String from_app = data.getString("from_app");
                                String total_discount = "";
                                if (data.has("total_discount")) ;
                                total_discount = data.getString("total_discount");


                                if (!db.GetMemoNO_FromApp(memo_no).equalsIgnoreCase(memo_no)) {
                                    HashMap<String, String> map = new HashMap<String, String>();
//									map.put("_id", id);
                                    map.put("memo_no", memo_no);
                                    map.put("memo_date", memo_date);
                                    map.put("memo_date_time", updated_at);
                                    map.put("sales_person_id", sales_person_id);
                                    map.put("sales_to", "");
                                    map.put("outlet_id", outlet_id);
                                    map.put("market_id", market_id);
                                    map.put("teritory_id", territory_id);
                                    map.put("gross_value", gross_value);
                                    map.put("cash_received", cash_recieved);
                                    map.put("credit_amount", credit_amount);
                                    map.put("is_active", "1");
                                    map.put("Latitude", latitude);
                                    map.put("Longitude", longitude);
                                    map.put("from_app", from_app);
                                    map.put("for_memo_delete", "1");
                                    map.put("editable", "0");
                                    map.put("isPushed", "1");
                                    map.put("isDistibutor", isDist);
                                    map.put("total_discount", total_discount);
                                    map.put("updated_at", updated_at);
                                    db.InsertTable(map, "memos");


                                    for (int j = 0; j < memodetails.length(); j++) {
                                        JSONObject D = memodetails.getJSONObject(j);

//										String iD = D.getString("id");
                                        String memo_id = D.getString("memo_id");
                                        String product_id = D.getString("product_id");
                                        String measurement_unit_id = D.getString("measurement_unit_id");
                                        String sales_qty = D.getString("sales_qty");
                                        String price = D.getString("price");
                                        String product_price_id = D.getString("product_price_id");
                                        String bonus_qty = D.getString("bonus_qty");
                                        String offer_id = D.getString("offer_id");
                                        String bonus_product_id = D.getString("bonus_product_id");
                                        String current_inventory_id = D.getString("current_inventory_id");
                                        String bonus_inventory_id = D.getString("bonus_inventory_id");
                                        String product_type_id = D.getString("product_type_id");
                                        String isBonus = D.getString("is_bonus");
                                        String vat = D.getString("vat");
                                        String discount_type = "", policy_type = "", discount_amount = "", Unit_id = "", policy_id = "", selected_set = "", provided_qty
                                                = "";
                                        ;
                                        if (D.has("discount_type"))
                                            discount_type = D.getString("discount_type");
                                        if (D.has("measurement_unit_id"))
                                            Unit_id = D.getString("measurement_unit_id");
                                        if (D.has("policy_type"))
                                            policy_type = D.getString("policy_type");
                                        if (D.has("discount_amount"))
                                            discount_amount = D.getString("discount_amount");
                                        if (D.has("policy_id"))
                                            policy_id = D.getString("policy_id");
                                        if (D.has("selected_set"))
                                            selected_set = D.getString("selected_set");
                                        if (D.has("provided_qty"))
                                            provided_qty = D.getString("provided_qty");
//										Log.e("----iD---", iD);
										/*Log.e("----memo_id---", memo_id);
										Log.e("----product_id---", product_id);
										Log.e("measurement_unit_id: ", measurement_unit_id);
										Log.e("----sales_qty---", sales_qty);
										Log.e("----price---", price);
										Log.e("----product_price_id---", product_price_id);
										Log.e("----bonus_qty---", bonus_qty);
										Log.e("----offer_id---", offer_id);
										Log.e("----bonus_product_id---", bonus_product_id);
										Log.e("----current_inventory_id---", current_inventory_id);
										Log.e("----bonus_inventory_id---", bonus_inventory_id);
										Log.e("----product_type_id---", product_type_id);*/

                                        String is_bonus = "";
                                        if (price.equalsIgnoreCase(".00") && isBonus.equalsIgnoreCase("0"))
                                            is_bonus = "1";
                                        else
                                            is_bonus = "0";

                                        if (D.getString("is_bonus").equalsIgnoreCase("3")) {
                                            is_bonus = "3";
                                        }

                                        HashMap<String, String> map1 = new HashMap<String, String>();
//										map1.put("_id", iD);
                                        map1.put("memo_no", memo_no);
                                        map1.put("current_inventory_id", current_inventory_id);
                                        map1.put("product_id", product_id);
                                        map1.put("product_type", product_type_id);
                                        map1.put("quantity", sales_qty);
                                        map1.put("price", price);
                                        map1.put("bonus_id", "");
                                        map1.put("memo_date", memo_date);
                                        map1.put("vat", vat);
                                        map1.put("is_bonus", is_bonus);
                                        map1.put("discount_type", discount_type);
                                        map1.put("policy_type", policy_type);
                                        map1.put("Unit_id", Unit_id);
                                        map1.put("policy_id", policy_id);
                                        map1.put("discount_amount", discount_amount);
                                        map1.put("updated_at", updated_at);
                                        map1.put("selected_set", selected_set);
                                        map1.put("provided_qty", provided_qty);
                                        db.InsertTable(map1, "memo_details");


                                    }


                                }


                            }

                            if (responsPayment.has("replaced_relation")) {

                                JSONArray jsonObjRelation = responsPayment.getJSONArray("replaced_relation");

                                Log.e("Length:", "" + jsonObjRelation.length());

                                for (int j = 0; j < jsonObjRelation.length(); j++) {
                                    JSONObject c = jsonObjRelation.getJSONObject(j);
                                    String newID = c.getString("new_id");
                                    String previous_id = c.getString("previous_id");

                                    Log.e("newID", newID);
                                    Log.e("previous_id", previous_id);
                                    db.update_table_with_id("payments", "payment_temp_id", newID, previous_id);
                                    HashMap<String, String> mapPayments = new HashMap<String, String>();
                                    mapPayments.put("is_pushed", "1");
                                    db.UpdateTable(mapPayments, "payments", "payment_temp_id", newID);
                                }

                            }

                            Log.e("STATUS", jsonObjMemo.getString("status"));
                            Log.e("memo_no", jsonObjMemo.getString("memo_no"));

                            if (jsonObjDepositt.has("replaced_relation")) {
                                JSONArray jsonObjRelation1 = jsonObjDepositt.getJSONArray("replaced_relation");

                                Log.e("Length:", "" + jsonObjRelation1.length());

                                for (int k = 0; k < jsonObjRelation1.length(); k++) {

                                    JSONObject c = jsonObjRelation1.getJSONObject(k);
                                    String newID = c.getString("new_id");
                                    String previous_id = c.getString("previous_id");

                                    Log.e("newID", newID);
                                    Log.e("previous_id", previous_id);
                                    db.update_table_with_id("deposits", "deposit_id", newID, previous_id);
                                    HashMap<String, String> mapDeposit = new HashMap<String, String>();
                                    mapDeposit.put("isPushed", "1");
                                    db.UpdateTable(mapDeposit, "deposits", "deposit_id", newID);
                                }
                            }

                            Log.e("memo_no", jsonObjMemo.getString("memo_no") + " status " + jsonObjMemo.getString("status"));
                            if (jsonObjMemo.getString("status").equalsIgnoreCase("1")) {
                                //IMPEMENT IN NEXT VERSION
                                //String queryMemoUpdte="UPDATE memos SET isPushed=1 WHERE isPushed=0 AND memo_no='"+memo_no+"'";
                                String queryMemoUpdte = "UPDATE memos SET isPushed=1,editable=0, for_memo_delete = 1 WHERE isPushed=0 and memo_no='" + jsonObjMemo.getString("memo_no") + "'";
                                Log.e("queryMemoUpdte", queryMemoUpdte);
                                db.excQuery(queryMemoUpdte);
                            }

                            if (jsonObjInstruement.getString("status").equalsIgnoreCase("1")) {
                                //IMPEMENT IN NEXT VERSION-----------------------------------------------------------------------
                                String queryMemoUpdte = "UPDATE instrument_no SET isPushed=1 WHERE isPushed=0 and memo_no='" + jsonObjMemo.getString("memo_no") + "'";
                                db.excQuery(queryMemoUpdte);
                                //Log.e("queryMemoUpdte", queryMemoUpdte);
                                //db.excQuery(queryMemoUpdte);
                            }

                            if (jsonObCreditCollection.getString("status").equalsIgnoreCase("1")) {
                                //IMPEMENT IN NEXT VERSION-----------------------------------------------------------------------
                                //String queryMemoUpdte="UPDATE memos SET isPushed=1 WHERE isPushed=0 AND memo_no='"+memo_no+"'";
                                String UpdateQuery = "UPDATE credit_collections SET isPushed=1 WHERE isPushed=0 and memo_no='" + jsonObjMemo.getString("memo_no") + "'";
                                db.excQuery(UpdateQuery);
                                // db.excQuery(UpdateQuery);
                            }

                        } else {
                            Log.e("ServiceHandler", "Couldn't get any data from the url");
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                        /*Toast.makeText(getApplicationContext(), Constants.SERVER_MESSAGE, 1000).show();*/
                    }

                }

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


            if (executed != 1) {
                new AsyncMemo_Table_LOG().execute(); // If Log off credit collection and depost does not push
            } else {

            }
            //new AsyncPayment_Table().execute();
        }

    }


    class AsyncMemo_Table_LOG extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {

            super.onPreExecute();
            pDialog = new ProgressDialog(SyncActivity.this);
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

            new AsyncPost_Deposit_Table().execute();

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


                    jsonWhole.put(memos_Json_LOG(MAC_Number, memo_no, memo_date, SO, outlet_id, market_id, TerritoryId, gross_value, cash_received, Latitude, Longitude, isDeleted, delete_time, temp_id, ItemListFromDB,start_time,end_time));


                    ItemListFromDB.clear();
                } while (c6.moveToNext());
            }
        }

        JSONObject mainobj = new JSONObject();
        mainobj.put("memo_log", jsonWhole);

        JSONObject jsonObject = new JSONObject();

        jsonObject.put("mac", MAC_Number);
        jsonObject.put("so_id", SO);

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

            Log.e("Memo Json", ob1222.toString());
            return ob1222;


        } catch (Exception e) {

        }

        return ob1222;
    }

    //.....................................................................DEPOSIT PUSH............................................................
    class AsyncPost_Deposit_Table extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();

            pDialog = new ProgressDialog(SyncActivity.this);
            pDialog.setMessage("Updating deposit. Please wait.....");
            pDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            pDialog.setIndeterminate(false);
            pDialog.setCancelable(false);
            pDialog.show();
        }

        @Override
        protected String doInBackground(String... args) {


            try {
                String url = URL.PostDeposite;


                ArrayList<HashMap<String, String>> VALUE = new ArrayList<HashMap<String, String>>();
                VALUE.clear();


                Cursor c1 = db.rawQuery("SELECT * FROM deposits WHERE isPushed=0");
                Log.e("deposit", c1.getCount() + "");
                if (c1 != null) {
                    if (c1.moveToFirst()) {
                        do {

                            HashMap<String, String> map = new HashMap<String, String>();
                            map.put("so_id", getPreference("SO"));
                            map.put("deposit_id", c1.getString(c1.getColumnIndex("deposit_id")));
                            map.put("instrument_type_id", c1.getString(c1.getColumnIndex("instrument_type_id")));
                            map.put("inst_id", c1.getString(c1.getColumnIndex("inst_id")));
                            map.put("instrument_ref_no", c1.getString(c1.getColumnIndex("instrument_ref_no")));
                            map.put("slip_no", c1.getString(c1.getColumnIndex("deposit_slip_no")));
                            map.put("deposit_date", c1.getString(c1.getColumnIndex("deposit_date")));
                            map.put("week_id", c1.getString(c1.getColumnIndex("sales_week_id")));

                            Double depositAmount = c1.getDouble(c1.getColumnIndex("deposit_amount"));
                            map.put("deposit_amount", roundTwoDecimals(depositAmount));

                            map.put("bank_branch_id", c1.getString(c1.getColumnIndex("bank_banch_id")));

                            String isPushedMemo = memoPushed(c1.getString(c1.getColumnIndex("memo_no")));
                            //if (isPushedMemo.equals("1"))
                            map.put("memo_id", c1.getString(c1.getColumnIndex("memo_no")));

                            map.put("post_deposit_id", c1.getString(c1.getColumnIndex("post_deposit_id")));
                            map.put("payment_id", c1.getString(c1.getColumnIndex("payment_id")));
                            VALUE.add(map);

                        } while (c1.moveToNext());
                    }
                }

                Log.e("Json:", VALUE.toString());

                responsPostDeposit = GetJson.fetchDepositJSON(url, VALUE, MAC_Number, getPreference("SO"));

                Log.e("responsPostDeposit", responsPostDeposit);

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

                        if (responsPostDeposit != null) {

							/*Log.e("responsPostDeposit ", responsPostDeposit);
							JSONObject jsonObj = new JSONObject(responsPostDeposit);
							if(jsonObj.getJSONObject("deposits").getString("status").equalsIgnoreCase("1"))
							{

								Log.e("DEPOSIT LOG", "CALLED AND UPDATED ISPUSHED");
								String UpdateQuery="UPDATE deposits SET isPushed=1 WHERE isPushed=0";
								db.excQuery(UpdateQuery);
							}*/

                            JSONObject jsonCreateDeposit = new JSONObject(responsPostDeposit);
                            JSONObject jsonObjDepositt = jsonCreateDeposit.getJSONObject("deposit");

                            if (jsonObjDepositt.has("replaced_relation")) {
                                JSONArray jsonObjRelation = jsonObjDepositt.getJSONArray("replaced_relation");

                                Log.e("Length:", "" + jsonObjRelation.length());

                                for (int i = 0; i < jsonObjRelation.length(); i++) {

                                    JSONObject c = jsonObjRelation.getJSONObject(i);
                                    String newID = c.getString("new_id");
                                    String previous_id = c.getString("previous_id");

                                    Log.e("newID", newID);
                                    Log.e("previous_id", previous_id);
                                    db.update_table_with_id("deposits", "deposit_id", newID, previous_id);
                                    HashMap<String, String> mapDeposit = new HashMap<String, String>();
                                    mapDeposit.put("isPushed", "1");
                                    db.UpdateTable(mapDeposit, "deposits", "deposit_id", newID);
                                }
                            }
							/*for (int i = 0; i < jsonObjDeposit.length(); i++)
							{

								JSONObject c = jsonObjDeposit.getJSONObject(i);
								String  newID=   c.getString("new_id");
								String  previous_id=   c.getString("previous_id");

								Log.e("newID", newID);
								Log.e("previous_id", previous_id);
								db.update_table_with_id("deposits","deposit_id",newID,previous_id);
								HashMap<String, String> mapDeposit= new HashMap<String, String>();
								mapDeposit.put("isPushed", "1");
							}*/


							/*Log.e("Length Above:", "kjkkljljlkdjflk");
							if (jsonObjMarket.has("replaced_relation")) {
								JSONArray jsonObjRelation = jsonObjMarket.getJSONArray("replaced_relation");
								Log.e("Length:", ""+jsonObjRelation.length());
								for(int i=0;i<jsonObjRelation.length();i++)
								{
									JSONObject c = jsonObjRelation.getJSONObject(i);
									String  newID=   c.getString("new_id");
									String  previous_id=   c.getString("previous_id");

									Log.e("newID", newID);
									Log.e("previous_id", previous_id);
									db.update_table_with_id("markets","market_id",newID,previous_id);
									HashMap<String, String> mapMarket= new HashMap<String, String>();
									mapMarket.put("isPushed", "1");
									db.UpdateTable(mapMarket, "markets","market_id",newID);*/

                        } else {
                            Log.e("ServiceHandler", "Couldn't get any data from the url");
                        }
                    } catch (Exception e) {/*Toast.makeText(getApplicationContext(), Constants.SERVER_MESSAGE, 1000).show();*/}

                    pDialog.dismiss();
                }
            });

            new AsyncPayment_Table().execute();
            //new AsyncCreditCollection_Table().execute();

        }

    }

    public String memoPushed(String memo_no) {
        String isPushed = "1";
        Cursor c;
        c = db.rawQuery("SELECT isPushed FROM memos WHERE memo_no=" + memo_no);
        if (c.moveToFirst()) {
            do {
                isPushed = c.getString(c.getColumnIndex("isPushed"));

                Log.e("isPushed", isPushed);

            } while (c.moveToNext());
        }
        c.close();

        return isPushed;
    }

    //.....................................................................PAYMENT PUSH............................................................
    class AsyncPayment_Table extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {

            super.onPreExecute();

            pDialog = new ProgressDialog(SyncActivity.this);
            pDialog.setMessage(" Please wait.....");
            pDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            pDialog.setIndeterminate(false);
            pDialog.setCancelable(false);
            pDialog.show();
        }

        @Override
        protected String doInBackground(String... args) {


            try {
                String url = URL.Payment;
                ArrayList<HashMap<String, String>> VALUE = new ArrayList<HashMap<String, String>>();
                VALUE.clear();

                if (getPreference("PushUnPushed").equalsIgnoreCase("NO PREFERENCE")) {
                    db.excQuery("UPDATE payments SET isPushed=0 WHERE is_pushed=1");
                    savePreference("PushUnPushed", "Pushed");
                }

                String tax_amount = "", tax_no = "", instrument_no = "", payment_id = "";
                Cursor c1 = db.rawQuery("SELECT * FROM payments WHERE is_pushed=0", "payment_check");
                if (c1 != null) {
                    Log.e("requestCollection", c1.getCount()+"" );
                    if (c1.moveToFirst()) {
                        do {

                            HashMap<String, String> map = new HashMap<String, String>();
                            map.put("payment_temp_id", c1.getString(c1.getColumnIndex("payment_temp_id")));
                            map.put("outlet_id", c1.getString(c1.getColumnIndex("outlet_id")));
                            String isPushedMemo = memoPushed(c1.getString(c1.getColumnIndex("memo_no")));

                            map.put("memo_no", c1.getString(c1.getColumnIndex("memo_no")));

                            Double memoValue = c1.getDouble(c1.getColumnIndex("memo_value"));
                            map.put("memo_value", roundTwoDecimals(memoValue));

                            Double dueAmount = c1.getDouble(c1.getColumnIndex("due_amount"));
                            map.put("credit_or_due", roundTwoDecimals(dueAmount));

                            Double paidAmount = c1.getDouble(c1.getColumnIndex("paid_amount"));
                            map.put("payment_amount", roundTwoDecimals(paidAmount));

                            String instType = c1.getString(c1.getColumnIndex("inst_type"));
                            map.put("inst_type", instType);

                            if (instType.equalsIgnoreCase("1")) {
                                map.put("inst", "0");
                            } else {
                                map.put("inst", c1.getString(c1.getColumnIndex("inst")));
                            }

                            String tax_amount2 = c1.getString(c1.getColumnIndex("tax_amount"));
                            Log.e("-tax_amount2---", "tax_amount2: " + tax_amount2);
                            if (tax_amount2 == null)
                                map.put("tax_amount", tax_amount);
                            else
                                map.put("tax_amount", tax_amount2);

                            String tax_no2 = c1.getString(c1.getColumnIndex("tax_no"));
                            if (tax_no2 == null)
                                map.put("tax_no", tax_no);
                            else
                                map.put("tax_no", tax_no2);

                            String instrument_no2 = c1.getString(c1.getColumnIndex("instrument_no"));
                            if (instrument_no2 == null)
                                map.put("instrument_no", instrument_no);
                            else
                                map.put("instrument_no", instrument_no2);

                            String payment_id2 = c1.getString(c1.getColumnIndex("payment_id"));
                            if (payment_id2 == null)
                                map.put("payment_id", payment_id);
                            else
                                map.put("payment_id", payment_id2);

                            map.put("inst_no", "");
                            map.put("bank_branch", c1.getString(c1.getColumnIndex("bank_branch_id")));
                            map.put("collect_date", c1.getString(c1.getColumnIndex("collect_date")));
                            map.put("memo_date", c1.getString(c1.getColumnIndex("memo_date")));
                            map.put("so_id", getPreference("SO"));
                            map.put("is_credit_collection", c1.getString(c1.getColumnIndex("is_credit_collection")));

                            String collect_date = c1.getString(c1.getColumnIndex("collect_date"));
                            String memo_date = c1.getString(c1.getColumnIndex("memo_date"));
                            int is_credit_collection = c1.getInt(c1.getColumnIndex("is_credit_collection"));


                            if (isPushedMemo.equals("1") && is_credit_collection==1)
                            VALUE.add(map);


                        } while (c1.moveToNext());
                    }
                }

                Log.e("requestCollection", VALUE.toString() );

                responsPayment = GetJson.fetchPaymentJSON(url, VALUE, MAC_Number, getPreference("SO"));
                Log.e("requestCollection", responsPayment);


            } catch (Exception e) {
                Log.e("requestCollection", e.getMessage());
            }

            return null;
        }

        @Override
        protected void onPostExecute(String file_url) {

            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    try {

                        if (responsPayment != null) {

                            Log.e("responsPaymentss", responsPayment);
							/*JSONObject jsonObj = new JSONObject(responsPayment);
							if(jsonObj.getJSONObject("payments").getString("status").equalsIgnoreCase("1"))
							{
								String UpdateQuery="UPDATE payments SET is_pushed=1 WHERE is_pushed=0";
								db.excQuery(UpdateQuery);
							}*/

                            JSONObject jsonCreateDeposit = new JSONObject(responsPayment);
                            JSONObject jsonObjDepositt = jsonCreateDeposit.getJSONObject("payments");

                            if (jsonObjDepositt.has("replaced_relation")) {
                                JSONArray jsonObjRelation = jsonObjDepositt.getJSONArray("replaced_relation");

                                Log.e("Length:", "" + jsonObjRelation.length());

                                for (int i = 0; i < jsonObjRelation.length(); i++) {

                                    JSONObject c = jsonObjRelation.getJSONObject(i);
                                    String newID = c.getString("new_id");
                                    String previous_id = c.getString("previous_id");

                                    Log.e("newID", newID);
                                    Log.e("previous_id", previous_id);
                                    db.update_table_with_id("payments", "payment_temp_id", newID, previous_id);
                                    HashMap<String, String> mapPayments = new HashMap<String, String>();
                                    mapPayments.put("is_pushed", "1");
                                    db.UpdateTable(mapPayments, "payments", "payment_temp_id", newID);
                                }
                            }

                        } else {
                            Log.e("ServiceHandler", "Couldn't get any data from the url");
                        }


                    } catch (Exception e) {/*Toast.makeText(getApplicationContext(), Constants.SERVER_MESSAGE, 1000).show();*/}

                    pDialog.dismiss();
                }
            });


            new AsyncCreditCollection_Table().execute();
            //	new AsyncPost_Deposit_Table().execute();
        }

    }

    //.....................................................................PAYMENT PUSH............................................................
    class AsyncCreditCollection_Table extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();

            pDialog = new ProgressDialog(SyncActivity.this);
            pDialog.setMessage(" Please wait.....");
            pDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            pDialog.setIndeterminate(false);
            pDialog.setCancelable(false);
            pDialog.show();
        }

        @Override
        protected String doInBackground(String... args) {


            try {

                String url = URL.PUSH_CREDIT_COLLECTION;

                ArrayList<HashMap<String, String>> VALUE = new ArrayList<HashMap<String, String>>();
                VALUE.clear();

				/*if(getPreference("PUSH_CREDIT_COLLECTION").equalsIgnoreCase("NO PREFERENCE"))
				{
					db.excQuery("UPDATE credit_collections SET isPushed=0 WHERE isPushed=1");
					savePreference("PUSH_CREDIT_COLLECTION", "Pushed");
				}*/

                Cursor c1 = db.rawQuery("SELECT * FROM credit_collections WHERE isPushed=0");
                if (c1 != null) {
                    if (c1.moveToFirst()) {
                        do {

							/*String CREATE_CREDIT_COLLECTION_TABLE = "CREATE TABLE IF NOT EXISTS " + TABLE_CREDIT_COLLECTION + "("
									+ KEY_ID + " INTEGER PRIMARY KEY," +
									outlet_id + " VARCHAR,"	+
									date + " DATE,"	+
									memo_no + " VARCHAR,"	+
						     		memo_value + " DOUBLE,"	+
									collect_date + " DATE,"	+
									inst_type + " INTEGER,"	+
									due_amount + " DOUBLE,"	+
									paid_amount + " DOUBLE," +
									"updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" + ")";
							db.execSQL(CREATE_CREDIT_COLLECTION_TABLE);*/

                            HashMap<String, String> map = new HashMap<String, String>();
                            map.put("outlet_id", c1.getString(c1.getColumnIndex("outlet_id")));
                            map.put("date", c1.getString(c1.getColumnIndex("date")));
                            String isPushedMemo = memoPushed(c1.getString(c1.getColumnIndex("memo_no")));

                            map.put("memo_no", c1.getString(c1.getColumnIndex("memo_no")));
                            map.put("memo_value", c1.getDouble(c1.getColumnIndex("memo_value")) + "");
                            Log.e("memo_value", c1.getString(c1.getColumnIndex("memo_value")));
                            map.put("collect_date", c1.getString(c1.getColumnIndex("collect_date")));
                            map.put("inst_type", c1.getString(c1.getColumnIndex("inst_type")));
                            map.put("due_amount", "" + c1.getDouble(c1.getColumnIndex("due_amount")));
                            map.put("paid_amount", "" + c1.getDouble(c1.getColumnIndex("paid_amount")));
                            map.put("so_id", getPreference("SO"));
                            if (isPushedMemo.equals("1"))
                            VALUE.add(map);

                        } while (c1.moveToNext());
                    }
                }
                Log.e("CREDIT_VALUE: ", VALUE.toString());

                responsPayment = GetJson.fetchCreditCollectionJSON(url, VALUE, MAC_Number, getPreference("SO"));
                Log.e("CREDIT_COLLECTION: ", responsPayment);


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

                        if (responsPayment != null) {

                            Log.e("responsPaymentpayment ", responsPayment);
                            JSONObject jsonObj = new JSONObject(responsPayment);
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

            new ProdcutReturn_Table().execute();
        }

    }

    //.....................................................................PRODUCT RETURN PUSH............................................................
    public String ProductReturnList() {

        Cursor c2 = db.rawQuery("SELECT * FROM product_returns WHERE isPushed=0 and quantity!=0");
        JSONObject parrentObject = new JSONObject();
        JSONObject parrentData = new JSONObject();
        try {

            JSONArray challanDetails = new JSONArray();
            String statusID = "";
            String challan_date = "";
            int returnChallanFlag = 0;
            Log.e("GetReturnChallanCount:", "" + c2.getCount());
            if (c2.getCount() > 0) {
                returnChallanFlag = 1;
                if (c2.moveToFirst()) {
                    do {
                        JSONObject obChallanDetails = new JSONObject();
                        obChallanDetails.put("product_id", c2.getString(c2.getColumnIndex("product_id")));
                        obChallanDetails.put("quantity", c2.getString(c2.getColumnIndex("quantity")));
                        obChallanDetails.put("measurement_unit", c2.getString(c2.getColumnIndex("unit")));
                        obChallanDetails.put("batch_no", c2.getString(c2.getColumnIndex("batch_no")));

                        String expireDate = c2.getString(c2.getColumnIndex("expire_date"));
                        if (expireDate.equalsIgnoreCase("null"))
                            ExpireDate = "";
                        else
                            ExpireDate = expireDate;

                        Log.e("expireDate:", ExpireDate);

                        obChallanDetails.put("expire_date", ExpireDate);
                        obChallanDetails.put("remarks", c2.getString(c2.getColumnIndex("remarks")));
                        tempID = c2.getString(c2.getColumnIndex("temp_id"));
                        statusID = c2.getString(c2.getColumnIndex("inventory_status_id"));
                        challan_date = c2.getString(c2.getColumnIndex("challan_date"));
                        challanDetails.put(obChallanDetails);
                    } while (c2.moveToNext());
                }

                if (returnChallanFlag == 1) {
                    parrentData.put("challan_details", challanDetails);
                    parrentData.put("temp_id", tempID);
                    parrentData.put("inventory_status_id", statusID);
                    parrentData.put("challan_date", challan_date);
                    parrentData.put("store_id", getPreference("Store_Id"));
                    parrentData.put("so_id", getPreference("SO"));
                    parrentData.put("office_id", getPreference("Office_Id"));
                    parrentData.put("mac", MAC_Number);
                    JSONArray list = new JSONArray();
                    list.put(parrentData);
                }
            }

            parrentObject.put("challan_list", parrentData);

        } catch (JSONException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }

        Log.e("PRODUCT_RETURN JSON", parrentObject.toString());
        return parrentObject.toString();
    }

    class ProdcutReturn_Table extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();

            pDialog = new ProgressDialog(SyncActivity.this);
            pDialog.setMessage("Product Return updating. Please wait.....");
            pDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            pDialog.setIndeterminate(false);
            pDialog.setCancelable(false);
            pDialog.show();
        }

        @Override
        protected String doInBackground(String... args) {

            try {
                String url = URL.CreatetReturnChallan;
                Log.e("url", url);
                Log.e("ProductReturnList():", ProductReturnList());
                responseCreateNewMarket = JsonParse.makeServiceCall(url, ProductReturnList());
                Log.e("ResponseProductReturns:", "" + responseCreateNewMarket);

            } catch (Exception e) {

            }

            return null;
        }

        @Override
        protected void onPostExecute(String file_url) {

            runOnUiThread(() -> {

                Log.e("responseCreateNew", responseCreateNewMarket);
                try {

                    if (responseCreateNewMarket != null) {
                        JSONObject jsonObj = new JSONObject(responseCreateNewMarket);
                        JSONObject return_challan = jsonObj.getJSONObject("return_challan");

                        if (return_challan.getString("status").equalsIgnoreCase("1")) {
                            db.excQuery("UPDATE product_returns SET isPushed=1");
                        }
                    }

                } catch (Exception e) {
                    e.printStackTrace();
                }

                pDialog.dismiss();
            });

            new AsyncSO_SendMSG_Table().execute();
        }
    }

    //...................................................................SEND MESSAGE PUSH.............................................
    public String SO_SendMessage() {

        String SendMessageJsonValue2 = "", SendMessageJsonValue1 = "", SendMessageJsonValue = "";
        Cursor c1 = db.rawQuery("SELECT * FROM outbox_messages WHERE ispushed='0'");
        if (c1 != null) {
            if (c1.moveToFirst()) {
                do {
                    String designation_id = c1.getString(c1.getColumnIndex("send_to"));
                    String message = c1.getString(c1.getColumnIndex("message"));
                    SendMessageJsonValue2 = SO_SendMessage_Json(MAC_Number, designation_id, message, getPreference("SO"), OfficeID);
                    SendMessageJsonValue1 = SendMessageJsonValue1 + "," + SendMessageJsonValue2;
                } while (c1.moveToNext());
            }
        }

        SendMessageJsonValue = "{" + Qtation + "message_list" + Qtation + ":[" + (SendMessageJsonValue1.substring(1, SendMessageJsonValue1.length())) + "]}";
        Log.e("", "UUUUUUUUUUUU" + SendMessageJsonValue);
        return SendMessageJsonValue;
    }

    public static String SO_SendMessage_Json(String mac, String send_msg_id, String message, String SO, String OfficeID) {
        String json = "";
        // 3. build jsonObject
        JSONObject jsonObject = new JSONObject();
        try {
            jsonObject.accumulate("user_group_id", send_msg_id);
            jsonObject.accumulate("message", message);
            jsonObject.accumulate("so_id", SO);
            jsonObject.accumulate("office_id", OfficeID);
            jsonObject.accumulate("mac", mac);
        } catch (JSONException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }

        json = jsonObject.toString();

        return json;
    }

    String responseSO_Claim;
    String responseSO_Send_Msg;

    class AsyncSO_SendMSG_Table extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            pDialog = new ProgressDialog(SyncActivity.this);
            pDialog.setMessage(" Please wait.....");
            pDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            pDialog.setIndeterminate(false);
            pDialog.setCancelable(false);
            // pDialog.show();
        }

        @Override
        protected String doInBackground(String... args) {
            try {

                String url = URL.SO_Send_MSG;

                responseSO_Send_Msg = JsonParse.makeServiceCall(url, SO_SendMessage());

                Log.e("responseSO_Send_Msg2 ", "responseSO_Send_Msg2 " + responseSO_Send_Msg);

				/*String responseSO_Send_Msg3 = responseSO_Send_Msg2.substring(18, responseSO_Send_Msg2.length()-1);
				responseSO_Send_Msg = "{"+Qtation+"response_sms"+Qtation+":["+responseSO_Send_Msg3+"]}";*/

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

                        if (responseSO_Send_Msg != null) {

                            JSONObject jsonObj = new JSONObject(responseSO_Send_Msg);
                            JSONObject objson = jsonObj.getJSONObject("response");
                            Log.e("responseSO_Send_Msg", "responseSO_Send_Msg" + objson.getString("status"));
                            if (objson.getString("status").equalsIgnoreCase("1")) {
								/*String query="";
								query="UPDATE gift_issue SET  isPushed=1 WHERE isPushed=0";
								Log.e("query", query);
								db.excQuery(query);*/
                                String query = "UPDATE outbox_messages SET ispushed = '1' WHERE ispushed = '0'";
                                db.excQuery(query);
//								Toast.makeText(SyncActivity.this, message, Toast.LENGTH_LONG).show();
                            }

							/*Log.e("responseSO_Send_Msg ", "responseSO_Send_Msg "+responseSO_Send_Msg);
							JSONObject jsonObj = new JSONObject(responseSO_Send_Msg);
							// Getting JSON Array node
							JSONArray Send_Msg_List = jsonObj.getJSONArray("response_sms");

							for (int i = 0; i < Send_Msg_List.length(); i++)
							{
								JSONObject c = Send_Msg_List.getJSONObject(i);
								String status = c.getString("status");
								String message = c.getString("message");
								if(status.equals("1"))
								{
									 String query="UPDATE outbox_messages SET ispushed = '1' WHERE ispushed = '0'";
								      db.excQuery(query);
								      Toast.makeText(SyncActivity.this, message, Toast.LENGTH_LONG).show();
								}

							}*/
                        } else {
                            Log.e("ServiceHandler", "Couldn't get any data from the url");
                        }
                    } catch (Exception e) {
                        Toast.makeText(getApplicationContext(), Constants.SERVER_MESSAGE, Toast.LENGTH_LONG).show();
                    }

                    pDialog.dismiss();
                }
            });

            new AsyncSO_Claims_Table().execute();


        }

    }

    //...................................................................CLAIM PUSH.............................................................
    public String SO_Claims() {
        String SubClaimsJsonValue2 = "", SubClaimsJsonValue1 = "", SubClaimsJsonValue = "";
        String ClaimsJsonValue2 = "", ClaimsJsonValue1 = "", ClaimsJsonValue = "";
        Cursor c1 = db.rawQuery("SELECT * FROM claims WHERE ispushed='0' group by claim_id");
        if (c1 != null) {
            if (c1.moveToFirst()) {
                do {
                    String challan_no = c1.getString(c1.getColumnIndex("challan_no"));
                    String claim_id = c1.getString(c1.getColumnIndex("claim_id"));
                    String claim_date = c1.getString(c1.getColumnIndex("claim_date"));
                    String claim_by = c1.getString(c1.getColumnIndex("claim_by"));
//					String status = c1.getString(c1.getColumnIndex("status"));

                    SubClaimsJsonValue = "";
                    SubClaimsJsonValue1 = "";
                    SubClaimsJsonValue2 = "";
                    Cursor c2 = db.rawQuery("SELECT * FROM claim_datails WHERE claim_id='" + claim_id + "'");
                    if (c2 != null) {
                        if (c2.moveToFirst()) {
                            do {

                                String product_id = c2.getString(c2.getColumnIndex("product_id"));
                                String quantity = c2.getString(c2.getColumnIndex("quantity"));
                                String claim_type = c2.getString(c2.getColumnIndex("claim_type"));
                                String batch_no = c2.getString(c2.getColumnIndex("batch_no"));
                                String expire_date = c2.getString(c2.getColumnIndex("expire_date"));

                                SubClaimsJsonValue2 = SO_Sub_Claims_Json(claim_type, product_id, quantity, batch_no, expire_date, MAC_Number, getPreference("SO"));
                                SubClaimsJsonValue1 = SubClaimsJsonValue1 + "," + SubClaimsJsonValue2;

                            } while (c2.moveToNext());
                        }

                        SubClaimsJsonValue = "{" + Qtation + "details" + Qtation + ":[" + (SubClaimsJsonValue1.substring(1, SubClaimsJsonValue1.length())) + "]}";
                    }
                    ClaimsJsonValue2 = SO_Claims_Json(challan_no, claim_id, claim_date, claim_by, StoreId, OfficeID, MAC_Number, getPreference("SO"));
                    ClaimsJsonValue1 = ClaimsJsonValue1 + "," + ClaimsJsonValue2;
                    ClaimsJsonValue1 = ClaimsJsonValue1.substring(0, ClaimsJsonValue1.length() - 1) + "," + SubClaimsJsonValue.substring(1, SubClaimsJsonValue.length());
                    SubClaimsJsonValue = null;
                } while (c1.moveToNext());
            }
        }

        ClaimsJsonValue = "{" + Qtation + "claims_list" + Qtation + ":[" + (ClaimsJsonValue1.substring(1, ClaimsJsonValue1.length())) + "]}";
        Log.e("", "ClaimsJsonValue: " + ClaimsJsonValue);
        return ClaimsJsonValue;
    }

    public static String SO_Sub_Claims_Json(String claim_type, String product_id, String quantity, String batch_no, String expire_date, String mac, String so_id) {

        String json = "";

        // 3. build jsonObject
        JSONObject jsonObject = new JSONObject();
        try {


            jsonObject.accumulate("claim_type", claim_type);
            jsonObject.accumulate("product_id", product_id);
            jsonObject.accumulate("quantity", quantity);
            jsonObject.accumulate("batch_no", batch_no);
            jsonObject.accumulate("expire_date", expire_date);
            jsonObject.accumulate("mac", mac);
            jsonObject.accumulate("so_id", so_id);

        } catch (JSONException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }

        json = jsonObject.toString();

        return json;
    }

    public static String SO_Claims_Json(String challan_no, String claim_id, String claim_date, String claim_by, String store_id, String office_id, String mac, String so_id) {

        String json = "";

        // 3. build jsonObject
        JSONObject jsonObject = new JSONObject();
        try {

            jsonObject.accumulate("challan_no", challan_no);
            jsonObject.accumulate("claim_id", claim_id);
            jsonObject.accumulate("claim_date", claim_date);
            jsonObject.accumulate("claim_by", claim_by);
            jsonObject.accumulate("store_id", store_id);
            jsonObject.accumulate("office_id", office_id);
            jsonObject.accumulate("mac", mac);
            jsonObject.accumulate("so_id", so_id);

        } catch (JSONException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }

        json = jsonObject.toString();

        return json;
    }


    class AsyncSO_Claims_Table extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();

            pDialog = new ProgressDialog(SyncActivity.this);
            pDialog.setMessage(" Please wait.....");
            pDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            pDialog.setIndeterminate(false);
            pDialog.setCancelable(false);
            pDialog.show();
        }

        @Override
        protected String doInBackground(String... args) {
            try {
                String url = URL.SO_Claims;
                responseSO_Claim = JsonParse.makeServiceCall(url, SO_Claims());
                Log.e("----------", "+++++responseSO_Claim+++++++++" + responseSO_Claim);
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
                        if (responseSO_Claim != null) {
                            JSONObject jsonObj = new JSONObject(responseSO_Claim);
                            JSONObject objson = jsonObj.getJSONObject("claims");
//                            JSONObject ClaimsList = jsonObj.JSONObject("claims");


                            String Status = objson.getString("status");
                            String Claim_id = objson.getString("claim_id");
                            String message = objson.getString("message");
                            String claimId = "{" + Qtation + "ClaimId" + Qtation + ":" + Claim_id + "}";

                            Log.e("+++++++++", "++++++Status++++++++" + Status);
                            Log.e("+++++++++", "+++++++Claim_id+++++++" + Claim_id);
                            Log.e("+++++++++", "+++++++message+++++++" + message);
                            Log.e("+++++++++", "+++++++claimId+++++++" + claimId);

                            JSONObject jsonObj2 = new JSONObject(claimId);
                            // Getting JSON Array node
                            JSONArray ClaimsList2 = jsonObj2.getJSONArray("ClaimId");
                            for (int j = 0; j < ClaimsList2.length(); j++) {
                                JSONObject a = ClaimsList2.getJSONObject(j);
                                String new_id = a.getString("new_id");
                                String claim_id = a.getString("claim_id");
                                Log.e("-----", "--new_id:  " + new_id);
                                Log.e("------", "--challan_no: " + claim_id);

                                if (!new_id.equals("")) {
                                    String query = "UPDATE claims SET status = 'Confirmed', ispushed = '1' WHERE claim_id = '" + claim_id + "'";
                                    db.excQuery(query);

                                    Toast.makeText(SyncActivity.this, message, Toast.LENGTH_LONG).show();
                                } else {
                                    String query = "UPDATE claims SET status = 'Rejected', ispushed = '0' WHERE claim_id = '" + claim_id + "'";
                                    db.excQuery(query);
                                    Toast.makeText(SyncActivity.this, message, Toast.LENGTH_LONG).show();
                                }
                            }
                        } else {
                            Log.e("ServiceHandler", "Couldn't get any data from the url");
                        }
                    } catch (Exception e) {
                        Toast.makeText(getApplicationContext(), Constants.SERVER_MESSAGE, Toast.LENGTH_LONG).show();
                    }

                    pDialog.dismiss();
                }
            });

            new GiftIssue().execute();


        }

    }


    //.............................................................BONUS PARTY AFFILATION PUSH( in future we will decide it use or not)................................................
    String BonusPartyResponse = "";

    class BonusPartyAffilation extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();

            pDialog = new ProgressDialog(SyncActivity.this);
            pDialog.setMessage("Bonus party pushing. Please wait.....");
            pDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            pDialog.setIndeterminate(false);
            pDialog.setCancelable(false);
            pDialog.show();
        }

        @Override
        protected String doInBackground(String... args) {

            try {
                String url = URL.Challan_Received;

                JSONArray arrChallan = new JSONArray();

                String query = "SELECT * FROM outlets WHERE  bonus_party_type!='null'";
                Cursor c = db.rawQuery(query);
                if (c != null) {
                    if (c.moveToNext()) {
                        do {
                            JSONObject ob = new JSONObject();
                            ob.put("so_id", getPreference("SO"));
                            ob.put("market_id", c.getString(c.getColumnIndex("market_id")));
                            ob.put("outlet_id", c.getString(c.getColumnIndex("outlet_id")));
                            ob.put("bonus_party_type", c.getString(c.getColumnIndex("bonus_party_type")));
                            arrChallan.put(ob);

                        } while (c.moveToNext());
                    }

                }


                JSONObject obJson = new JSONObject();
                obJson.put("bonus_party_list", arrChallan);
                obJson.put("mac", MAC_Number);
                obJson.put("so_id", getPreference("SO"));
                Log.e("bonus_party json:", obJson.toString());
                //BonusPartyResponse=JsonParse.makeServiceCall(url, obJson.toString());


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

                        if (BonusPartyResponse != null) {
                            Log.e("ACKNOWLEDGEMENT ", BonusPartyResponse);
                            JSONObject jsonObj = new JSONObject(BonusPartyResponse);
                            JSONObject objson = jsonObj.getJSONObject("challan_received");
                            if (objson.getString("status").equalsIgnoreCase("1")) {
                                String query = "";
                                // query="UPDATE challan SET  isAck='1' WHERE isAck='0'";
                                db.excQuery(query);

                            }
                        } else {
                            Log.e("ServiceHandler", "Couldn't get any data from the url");
                        }
                    } catch (Exception e) {
                        Toast.makeText(getApplicationContext(), Constants.SERVER_MESSAGE, Toast.LENGTH_LONG).show();
                    }
                    pDialog.dismiss();
                }
            });


        }

    }

    //.............................................................GIFT ISSUE PUSH................................................
    String GiftIssue = "";

    class GiftIssue extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();

            pDialog = new ProgressDialog(SyncActivity.this);
            pDialog.setMessage("Gift issue pushing. Please wait.....");
            pDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            pDialog.setIndeterminate(false);
            pDialog.setCancelable(false);
            pDialog.show();
        }

        @Override
        protected String doInBackground(String... args) {

            try {
                String url = URL.giftIssue;
                String detailsStatus = "";
                JSONArray arrChallan = new JSONArray();

                String query = "SELECT * FROM gift_issue WHERE isPushed='0'";
                Cursor c = db.rawQuery(query);
                if (c != null) {
                    if (c.moveToFirst()) {
                        do {
                            JSONObject ob = new JSONObject();
                            ob.put("temp_id", c.getString(c.getColumnIndex("temp_id")));
                            ob.put("outlet_id", c.getString(c.getColumnIndex("outlet_id")));
                            ob.put("so_id", c.getString(c.getColumnIndex("gift_issued_by")));
                            ob.put("date", c.getString(c.getColumnIndex("gift_issue_date")));
                            ob.put("memo_no", c.getString(c.getColumnIndex("memo_no")));
                            ob.put("gift_for", "1");
                            ob.put("doctor_visit_id", "");
                            ob.put("session_id", "");
                            ob.put("store_id", getPreference("Store_Id"));
                            JSONArray obDetails = new JSONArray();

                            Log.e("Gift Query ID", "" + c.getColumnIndex("gift_issue_id"));
                            String Query = "SELECT * FROM  gift_issue_details WHERE gift_issue_id='" + c.getString(c.getColumnIndex("gift_issue_id")) + "'";
                            Log.e("Gift Query", Query);
                            Cursor c1 = db.rawQuery(Query);

                            Log.e("Gift ISSSU Details:", "..." + c1.getCount());

                            if (c1.getCount() > 0) {
                                detailsStatus = "true";
                            }


                            if (c1 != null) {
                                if (c1.moveToFirst()) {
                                    do {
                                        JSONObject ob1 = new JSONObject();
                                        ob1.put("product_id", c1.getString(c1.getColumnIndex("product_id")));
                                        ob1.put("quantity", c1.getString(c1.getColumnIndex("quantity")));
                                        obDetails.put(ob1);
                                    } while (c1.moveToNext());
                                }
                            }

                            ob.put("details", obDetails);
                            arrChallan.put(ob);

                        } while (c.moveToNext());
                    }

                }


                JSONObject obJson = new JSONObject();
                obJson.put("item_list", arrChallan);
                obJson.put("mac", MAC_Number);
                obJson.put("so_id", getPreference("SO"));

                Log.e("gift_json:", obJson.toString());
                if (!detailsStatus.equalsIgnoreCase("true"))
                    obJson = new JSONObject();
                obJson.put("mac", MAC_Number);
                obJson.put("so_id", getPreference("SO"));
                Log.e("gift_jsons:", obJson.toString());
                GiftIssue = JsonParse.makeServiceCall(url, obJson.toString());
                Log.e("GiftIssue", GiftIssue);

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

                        if (GiftIssue != null) {
                            JSONObject jsonObj = new JSONObject(GiftIssue);
                            JSONObject objson = jsonObj.getJSONObject("giftitem_received");
                            Log.e("Gift Received Status", objson.getString("status"));
                            if (objson.getString("status").equalsIgnoreCase("1")) {
                                String query = "";
                                query = "UPDATE gift_issue SET  isPushed=1 WHERE isPushed=0";
                                Log.e("query", query);
                                db.excQuery(query);
                            }
                        } else {
                            Log.e("ServiceHandler", "Couldn't get any data from the url");
                        }
                    } catch (Exception e) {
                        Toast.makeText(getApplicationContext(), Constants.SERVER_MESSAGE, Toast.LENGTH_LONG).show();
                    }
                    pDialog.dismiss();
                }
            });
            // pDialog.dismiss();

            new DoctorRegistration().execute();


        }

    }

    //.........................................................DOCTOR REGISTRATION.................................................
    String doctorRegistration = "";

    class DoctorRegistration extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();

            pDialog = new ProgressDialog(SyncActivity.this);
            pDialog.setMessage("Doctor registration uploading. Please wait.....");
            pDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            pDialog.setIndeterminate(false);
            pDialog.setCancelable(false);
            pDialog.show();
        }

        @Override
        protected String doInBackground(String... args) {

            try {
                String url = URL.CreateDoctor;

                if (pDialog.isShowing()) {
                    pDialog.dismiss();
                }
                JSONArray arrOb = new JSONArray();

                String query = "SELECT * FROM doctor_registration WHERE isPushed=0 ";
                Cursor c = db.rawQuery(query);
                if (c != null) {
                    if (c.moveToFirst()) {
                        do {
                            JSONObject ob = new JSONObject();
                            ob.put("so_id", c.getString(c.getColumnIndex("so_id")));
                            ob.put("doctor_id", c.getString(c.getColumnIndex("doctor_id")));
                            ob.put("market_id", c.getString(c.getColumnIndex("market_id")));
                            ob.put("thana_id", c.getString(c.getColumnIndex("thana_id")));
                            ob.put("outlet_id", c.getString(c.getColumnIndex("outlet_id")));
                            ob.put("territory_id", c.getString(c.getColumnIndex("territory_id")));
                            ob.put("doctor_name", c.getString(c.getColumnIndex("doctor_name")));
                            ob.put("sex", c.getString(c.getColumnIndex("sex")));
                            ob.put("qualification_id", c.getString(c.getColumnIndex("qualification_id")));
                            ob.put("doctor_type_id", c.getString(c.getColumnIndex("doctor_type_id")));
                            ob.put("clinic_name", c.getString(c.getColumnIndex("clinic_name")));
                            ob.put("is_active", c.getString(c.getColumnIndex("is_active")));
                            arrOb.put(ob);

                        } while (c.moveToNext());
                    }

                }


                JSONObject obJson = new JSONObject();
                obJson.put("doctor_list", arrOb);
                obJson.put("mac", MAC_Number);
                obJson.put("so_id", getPreference("SO"));
                Log.e("obJson", "obJson doc_reg" + obJson.toString());
                doctorRegistration = JsonParse.makeServiceCall(url, obJson.toString());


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

                        if (doctorRegistration != null) {

                            Log.e("ACKNOWLEDGEMENT ", doctorRegistration);
                            JSONObject jsonObj = new JSONObject(doctorRegistration);
                            JSONObject objson = jsonObj.getJSONObject("doctors");

                            if (objson.getString("status").equalsIgnoreCase("1")) {

                                JSONArray arrJson = objson.getJSONArray("replaced_relation");
                                for (int i = 0; i < arrJson.length(); i++) {
                                    JSONObject ob = arrJson.getJSONObject(i);
                                    db.excQuery("UPDATE doctor_registration SET doctor_id='" + ob.getString("new_id") + "' WHERE doctor_id='" + ob.getString("previous_id") + "'");
                                    db.update_table_with_id("doctor_visit", "doctor_id", ob.getString("new_id"), ob.getString("previous_id"));


                                    String query = "";
                                    query = "UPDATE doctor_registration SET  isPushed='1' WHERE  doctor_id= " + ob.getString("new_id");
                                    db.excQuery(query);
                                }


                            }
                            pDialog.dismiss();

                        } else {
                            Log.e("ServiceHandler", "Couldn't get any data from the url");
                            pDialog.dismiss();
                        }
                    } catch (Exception e) {
                        Toast.makeText(getApplicationContext(), Constants.SERVER_MESSAGE, Toast.LENGTH_LONG).show();
                    }
                    pDialog.dismiss();
                }
            });

            pDialog.dismiss();
            new DoctorVisit().execute();


        }

    }


    //.........................................................DOCTOR VISIT.................................................
    String doctorVisit = "";

    class DoctorVisit extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();

            pDialog = new ProgressDialog(SyncActivity.this);
            pDialog.setMessage("Doctor visit uploading.Please wait.....");
            pDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            pDialog.setIndeterminate(false);
            pDialog.setCancelable(false);
            //pDialog.show();
        }

        @Override
        protected String doInBackground(String... args) {

            try {
                String url = URL.DoctorVisit;
                String detailsStatus = "";
                JSONArray arrChallan = new JSONArray();

                String query = "SELECT * FROM doctor_visit WHERE isPushed=0";
                Cursor c = db.rawQuery(query);
                Log.e("Visit Query Count:", ".." + c.getCount());
                if (c != null) {
                    if (c.moveToFirst()) {
                        do {
                            JSONObject ob = new JSONObject();
                            ob.put("so_id", getPreference("SO"));
                            ob.put("place_of_visit", c.getString(c.getColumnIndex("place_of_visit")));
                            ob.put("night_halting", c.getString(c.getColumnIndex("night_halting")));
                            ob.put("market_id", c.getString(c.getColumnIndex("market_id")));
                            ob.put("outlet_id", c.getString(c.getColumnIndex("pharmacy_id")));


                            String clinicName = c.getString(c.getColumnIndex("clinic_name"));
                            if (clinicName.equalsIgnoreCase("Select Chamber/Clinic")) {
                                ob.put("clinic_name", "");
                            } else {
                                ob.put("clinic_name", clinicName);
                            }


                            ob.put("doctor_temp_id", c.getString(c.getColumnIndex("doctor_id")));
                            ob.put("doctor_id", c.getString(c.getColumnIndex("doctor_id")));
                            ob.put("visit_id", c.getString(c.getColumnIndex("visit_id")));
                            ob.put("visit_date", c.getString(c.getColumnIndex("date")));
                            ob.put("visit_date_time", c.getString(c.getColumnIndex("visit_date_time")));
                            ob.put("latitude", c.getString(c.getColumnIndex("lati")));
                            ob.put("longitude", c.getString(c.getColumnIndex("longi")));
                            ob.put("territory_id", TerritoryId);
                            ob.put("office_id", getPreference("Office_Id"));


                            Log.e("date_time", c.getString(c.getColumnIndex("visit_date_time")));
                            JSONArray arrDetail = new JSONArray();
                            Cursor c1 = db.rawQuery("SELECT * FROM doctor_details WHERE visit_id='" + c.getString(c.getColumnIndex("visit_id")) + "'");
                            if (c1.getCount() >= 0) {
                                detailsStatus = "true";
                            }

                            if (c1 != null) {
                                if (c1.moveToFirst()) {
                                    do {
                                        JSONObject obDetails = new JSONObject();
                                        obDetails.put("product_id", c1.getString(c1.getColumnIndex("product_id")));
                                        obDetails.put("quantity", c1.getString(c1.getColumnIndex("product_qty")));
                                        obDetails.put("product_type", c1.getString(c1.getColumnIndex("product_type")));
                                        arrDetail.put(obDetails);

                                    } while (c1.moveToNext());
                                }
                            }

                            ob.put("visit_details", arrDetail);
                            arrChallan.put(ob);

                        } while (c.moveToNext());
                    }

                }


                JSONObject obJson = new JSONObject();
                obJson.put("visit_list", arrChallan);
                obJson.put("mac", MAC_Number);
                obJson.put("so_id", getPreference("SO"));
                if (!detailsStatus.equalsIgnoreCase("true"))
                    obJson = new JSONObject();
                Log.e("Doctor Visit Json", "---------Doctor Visit Json--------" + obJson.toString());
                doctorVisit = JsonParse.makeServiceCall(url, obJson.toString());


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

                        if (doctorVisit != null) {

                            Log.e("ACKNOWLEDGEMENT ", doctorVisit);
                            JSONObject jsonObj = new JSONObject(doctorVisit);
                            JSONObject objson = jsonObj.getJSONObject("doctor_visit");
                            if (objson.getString("status").equalsIgnoreCase("1")) {
                                JSONArray arrJson = objson.getJSONArray("replaced_relation");
                                for (int i = 0; i < arrJson.length(); i++) {
                                    JSONObject ob = arrJson.getJSONObject(i);
                                    db.excQuery("UPDATE doctor_visit SET visit_id='" + ob.getString("new_id") + "' WHERE visit_id='" + ob.getString("previous_id") + "'");


                                    db.excQuery("UPDATE doctor_details SET visit_id='" + ob.getString("new_id") + "' WHERE visit_id='" + ob.getString("previous_id") + "'");


                                    String query = "";
                                    query = "UPDATE doctor_visit SET  isPushed='1' WHERE visit_id=" + ob.getString("new_id");
                                    db.excQuery(query);


                                }


                            }


                        } else {
                            Log.e("ServiceHandler", "Couldn't get any data from the url");
                            pDialog.dismiss();
                        }
                    } catch (Exception e) {
                        Toast.makeText(getApplicationContext(), Constants.SERVER_MESSAGE, Toast.LENGTH_LONG).show();
                        pDialog.dismiss();
                    }
                }
            });


            new Session().execute();


        }

    }


    //.........................................................SESSION................................................
    String sessionResponse = "";

    class Session extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();

            pDialog = new ProgressDialog(SyncActivity.this);
            pDialog.setMessage("Session uploading.Please wait.....");
            pDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            pDialog.setIndeterminate(false);
            pDialog.setCancelable(false);
            pDialog.show();
        }

        @Override
        protected String doInBackground(String... args) {

            try {
                String url = URL.SessionPush;
                String detailsStatus = "";
                JSONArray arrChallan = new JSONArray();

                String query = "SELECT * FROM session  WHERE isPushed=0";
                Cursor c = db.rawQuery(query);
                Log.e("Session Query Count:", ".." + c.getCount());
                if (c.getCount() > 0) {
                    if (c.moveToFirst()) {
                        do {
                            JSONObject ob = new JSONObject();
                            ob.put("so_id", getPreference("SO"));
                            ob.put("session_id", c.getString(c.getColumnIndex("session_id")));
                            ob.put("session_arranged_date", c.getString(c.getColumnIndex("updated_at")));
                            //SimpleDateFormat formatter = new SimpleDateFormat("yy-MM-dd");
                            // String newFormat = formatter.format(c.getString(c.getColumnIndex("updated_at")));

                            Double totalAtendence = Double.parseDouble(c.getString(c.getColumnIndex("male"))) + Double.parseDouble(c.getString(c.getColumnIndex("female")));
                            ob.put("total_attend", "" + totalAtendence);
                            ob.put("total_male", "" + Double.parseDouble(c.getString(c.getColumnIndex("male"))));
                            ob.put("total_female", "" + Double.parseDouble(c.getString(c.getColumnIndex("female"))));
                            ob.put("latitude", "" + Double.parseDouble(c.getString(c.getColumnIndex("Latitude"))));
                            ob.put("longitude", "" + Double.parseDouble(c.getString(c.getColumnIndex("Longitude"))));
                            ob.put("store_id", getPreference("Store_Id"));


                            JSONArray arrDetail = new JSONArray();
                            Cursor c1 = db.rawQuery("SELECT * FROM session_product WHERE session_id='" + c.getString(c.getColumnIndex("session_id")) + "'");

                            Log.e("C1 count:", "" + c1.getCount());

                            if (c1.getCount() >= 0) {
                                detailsStatus = "true";
                            }

                            if (c1 != null) {
                                if (c1.moveToFirst()) {
                                    do {
                                        JSONObject obDetails = new JSONObject();
                                        obDetails.put("product_id", c1.getString(c1.getColumnIndex("product_id")));
                                        obDetails.put("quantity", c1.getString(c1.getColumnIndex("quantity")));
                                        arrDetail.put(obDetails);
                                        Log.e("arrDetail", arrDetail.toString());

                                    } while (c1.moveToNext());
                                }
                            }

                            ob.put("session_details", arrDetail);
                            arrChallan.put(ob);
                            Log.e("SESSION REQUEST JSON:", arrChallan.toString());
                        } while (c.moveToNext());
                    }

                }


                Log.e("cHECK ", "sAIKAT TEST");

                JSONObject obJson = new JSONObject();
                obJson.put("session_list", arrChallan);
                obJson.put("mac", MAC_Number);
                obJson.put("so_id", getPreference("SO"));
                if (!detailsStatus.equalsIgnoreCase("true"))
                    obJson = new JSONObject();


                Log.e("session Json", obJson.toString());
                response = JsonParse.makeServiceCall(url, obJson.toString());
                Log.e("session response ", "" + response);

            } catch (Exception e) {
                Log.e("cHECK Exception ", "" + e.toString());
            }

            return null;
        }

        @Override
        protected void onPostExecute(String file_url) {

            runOnUiThread(new Runnable() {
                @Override
                public void run() {


                    try {

                        if (response != null) {

                            JSONObject jsonObj = new JSONObject(response);
                            JSONObject objson = jsonObj.getJSONObject("sessions");
                            if (objson.getString("status").equalsIgnoreCase("1")) {
                                /**/

                                String success2 = objson.getString("success");
                                String remove2 = objson.getString("remove");

                                if (!success2.equalsIgnoreCase("")) {
//									String success3 = success2.substring(1,success2.length()-1);
									/*if (!success2.matches("[,]*"))
									{

									}*/

                                    String query2 = "";
                                    query2 = "UPDATE session SET  isPushed='1' WHERE isPushed='0' and session_id='" + success2 + "'";
                                    db.excQuery(query2);

                                    db.excQuery("UPDATE session SET  is_held='0' WHERE is_held='1' and session_id='" + success2 + "'");

                                    String[] successes_id = success2.split(",");
                                    for (String Success_id : successes_id) {
                                        String query = "";
                                        query = "UPDATE session SET  isPushed='1' WHERE isPushed='0' and session_id='" + Success_id + "'";
                                        db.excQuery(query);

                                        db.excQuery("UPDATE session SET  is_held='0' WHERE is_held='1' and session_id='" + Success_id + "'");
                                    }

                                }

                                if (!remove2.equalsIgnoreCase("")) {
//									String remove3 = remove2.substring(1,remove2.length()-1);

									/*if (!remove2.matches("[,]*"))
									{
									}*/
                                    sessionProductRestore(remove2);

                                    String[] removes_id = remove2.split(",");
                                    for (String remove_id : removes_id) {
                                        sessionProductRestore(remove_id);

                                    }
                                }


                            }
                           /* else
							{
								if(objson.getString("remove").equalsIgnoreCase("1"))
								{
									db.excQuery("DELETE FROM session WHERE session_id='"+objson.getString("session_id")+"'");
								}
							}*/
                            pDialog.dismiss();

                        } else {
                            pDialog.dismiss();
                            Log.e("ServiceHandler", "Couldn't get any data from the url");
                        }
                    } catch (Exception e) {
                        Toast.makeText(getApplicationContext(), Constants.SERVER_MESSAGE, Toast.LENGTH_LONG).show();
                        pDialog.dismiss();
                    }
                }
            });


            new ProdcutReplacementToOutlet_Table().execute();
//           new NCPProdcutReturn_Table().execute();


        }

    }


    //.........................................................NCP PR0DUCT RETURN.................................................
    class NCPProdcutReturn_Table extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();

            pDialog = new ProgressDialog(SyncActivity.this);
            pDialog.setMessage("NCP Product Return updating. Please wait.....");
            pDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            pDialog.setIndeterminate(false);
            pDialog.setCancelable(false);
            pDialog.show();

        }


        @Override
        protected String doInBackground(String... args) {

            try {
                String url = URL.NCPCreatetReturnChallan;

                Log.e("url", url);
                response = JsonParse.makeServiceCall(url, NCPProductReturnList());

                Log.e("responseCreateNewMarketNCP", "" + response);

            } catch (Exception e) {
            }

            return null;
        }

        @Override
        protected void onPostExecute(String file_url) {

            runOnUiThread(new Runnable() {
                @Override
                public void run() {

                    Log.e("responseCreateNewMarketNCP", response);


                    try {

                        if (response != null) {
                            JSONObject jsonObj = new JSONObject(response);
                            JSONObject return_challan = jsonObj.getJSONObject("return_challan");
                            if (return_challan.getString("status").equalsIgnoreCase("1")) {
//								Toast.makeText(SyncActivity.this, return_challan.getString("message"), Toast.LENGTH_LONG).show();
                                db.excQuery("UPDATE ncp_returns SET isPushed=1");
                            }

                        }
                        pDialog.dismiss();

                    } catch (Exception e) {
                        pDialog.dismiss();
                        Toast.makeText(SyncActivity.this, Constants.SERVER_MESSAGE, Toast.LENGTH_LONG).show();
                    }
                }
            });


            new ProdcutReplacementToOutlet_Table().execute();

        }
    }


    public String NCPProductReturnList() {

        Cursor c2 = db.rawQuery("SELECT * FROM ncp_returns WHERE isPushed=0");
        JSONObject parrentObject = new JSONObject();
        JSONObject parrentData = new JSONObject();

        try {


            JSONArray challanDetails = new JSONArray();

            String statusID = "";
            String challan_date = "";
            String challan_no = "";
            Log.e("NCP", "Get return Challan Count:" + c2.getCount());
            String remarks = "";
            String remarks_type = "";
            if (c2 != null) {
                if (c2.moveToFirst()) {
                    do {
                        remarks = c2.getString(c2.getColumnIndex("remarks"));
                        remarks_type = c2.getString(c2.getColumnIndex("remarks_type"));
                        Log.e("product_id......", c2.getString(c2.getColumnIndex("product_id")));
                        JSONObject obChallanDetails = new JSONObject();

                        obChallanDetails.put("product_id", c2.getString(c2.getColumnIndex("product_id")));
                        obChallanDetails.put("quantity", c2.getString(c2.getColumnIndex("quantity")));
                        obChallanDetails.put("measurement_unit", c2.getString(c2.getColumnIndex("unit")));
                        obChallanDetails.put("batch_no", c2.getString(c2.getColumnIndex("batch_no")));
                        obChallanDetails.put("expire_date", c2.getString(c2.getColumnIndex("expire_date")));
                        obChallanDetails.put("expire_date", c2.getString(c2.getColumnIndex("expire_date")));
                        obChallanDetails.put("remarks", remarks);
                        obChallanDetails.put("remarks_type", remarks_type);

                        challan_date = c2.getString(c2.getColumnIndex("challan_date"));
                        challan_no = c2.getString(c2.getColumnIndex("challan_no"));
                        challanDetails.put(obChallanDetails);

                        Log.e("Details:", challanDetails.toString());


                    } while (c2.moveToNext());
                }

            }


            if (c2.getCount() >= 1) {
                parrentData.put("challan_details", challanDetails);
                parrentData.put("challan_date", challan_date);
                parrentData.put("challan_no", challan_no);
                parrentData.put("store_id", getPreference("Store_Id"));
                parrentData.put("so_id", getPreference("SO"));
                parrentData.put("office_id", getPreference("Office_Id"));
                parrentData.put("remarks", remarks);
                parrentData.put("remarks_type", remarks_type);
                parrentData.put("mac", MAC_Number);
                JSONArray list = new JSONArray();
                list.put(parrentData);
                JSONArray list1 = new JSONArray();
                list1.put(list);
                parrentObject.put("challan_list", parrentData);
            }

        } catch (JSONException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }


        Log.e("PRODUCT_RETURN LIST", parrentObject.toString());
        return parrentObject.toString();
    }


    //-----------------------------Prodcut Replacement To Outlet_Table-------------------------------------

    class ProdcutReplacementToOutlet_Table extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();

            pDialog = new ProgressDialog(SyncActivity.this);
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

                Log.e("url", url);

//				String memo_no1="";

                JSONObject ob = new JSONObject();
                JSONArray arrJson = new JSONArray();

                String query = "SELECT *FROM ncp_returns WHERE isStored=0";
                Cursor c2 = db.rawQuery(query);
                int count2 = c2.getCount();

                if (c2 != null) {
                    if (c2.moveToFirst()) {
                        do {

                            JSONObject ob1 = new JSONObject();

                            String market_id = c2.getString(2);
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
                            String updated_at = c2.getString(16);
                            String remarks_type = c2.getString(c2.getColumnIndex("remarks_type"));

                            try {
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
                                ob1.put("updated_at", updated_at);

                            } catch (Exception e) {
                            }

                            arrJson.put(ob1);

                        } while (c2.moveToNext());
                    }

                    try {
                        ob.put("ncp_collection", arrJson);
                        ob.put("mac", MAC_Number);
                        ob.put("so_id", getPreference("SO"));
                    } catch (JSONException e) {
                        // TODO Auto-generated catch block
                        e.printStackTrace();
                    }
                }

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
                                db.excQuery("UPDATE ncp_returns SET isStored=1");
                            }

                        }
                        pDialog.dismiss();

                    } catch (Exception e) {
                        pDialog.dismiss();
                        Toast.makeText(SyncActivity.this, Constants.SERVER_MESSAGE, Toast.LENGTH_LONG).show();
                    }
                }
            });


//			 Toast.makeText(getApplicationContext(), "Data push succesfully done!", 1000).show();
            new NCP_Stock_Status_Table().execute();

        }
    }


    //-----------------------------Prodcut Replacement To Outlet_Table-------------------------------------

    class NCP_Stock_Status_Table extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();

            pDialog = new ProgressDialog(SyncActivity.this);
            pDialog.setMessage("NCP Stock Status Please wait.....");
            pDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            pDialog.setIndeterminate(false);
            pDialog.setCancelable(false);
            pDialog.show();
        }


        @Override
        protected String doInBackground(String... args) {

            try {
                String url = URL.UPDATE_NCP_STOCK;

                Log.e("url", url);

//				String memo_no1="";

                JSONObject ob = new JSONObject();
                JSONArray arrJson = new JSONArray();

                String query = "SELECT *FROM ncp_stocks WHERE isStored=0";
                Cursor c2 = db.rawQuery(query);
                int count2 = c2.getCount();

                if (c2 != null) {
                    if (c2.moveToFirst()) {
                        do {

                            JSONObject ob1 = new JSONObject();


							/*String CREATE_SO_TABLE_NCP = "CREATE TABLE IF NOT EXISTS " + TABLE_NCP_STOCK + "("
									+ "_id" + " INTEGER PRIMARY KEY," +
									"so_id" + " INTEGER,"	+
									"product_id" + " INTEGER,"	+
									"quantity" + " DOUBLE,"	+
									"unit" + " INTEGER,"	+
									"product_category_id" + " INTEGER,"	+
									"batch_no" + " VARCHAR,"	+
									"expire_date" + " DATE,"	+
									"current_inventory_id" + " INTEGER,"	+
									"product_type_id" + " INTEGER,"+
									"isStored" + " INTEGER,"+
									"updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" + ")";
									db.execSQL(CREATE_SO_TABLE_NCP);*/

                            String product_id = c2.getString(2);
                            String quantity = c2.getString(3);
                            String unit = c2.getString(4);
                            String product_category_id = c2.getString(5);
                            String batch_no = c2.getString(6);
                            String expire_date = c2.getString(7);
                            String current_inventory_id = c2.getString(8);
                            String product_type_id = c2.getString(9);
                            String updated_at = c2.getString(11);


                            try {

								/*"store_id":"46",
								"inventory_status_id":"1",
								"product_id":"28",
								"batch_number":"asssssaasa",
								"expire_date":"2017-12-31",
								"m_unit":null,
								"qty":"10.00",
								"updated_at":"2017-08-15 18:35:43"*/

                                ob1.put("so_id", getPreference("SO"));
                                ob1.put("current_inventory_id", current_inventory_id);
                                ob1.put("product_id", product_id);
                                ob1.put("batch_number", batch_no);
                                ob1.put("expire_date", expire_date);
                                ob1.put("m_unit", unit);
                                ob1.put("qty", quantity);
                                ob1.put("product_category_id", product_category_id);
                                ob1.put("product_type_id", product_type_id);
                                ob1.put("updated_at", updated_at);


                            } catch (Exception e) {
                            }

                            arrJson.put(ob1);

                        } while (c2.moveToNext());
                    }

                    try {
                        ob.put("ncp_so_stock", arrJson);
                        ob.put("mac", MAC_Number);
                        ob.put("so_id", getPreference("SO"));
                    } catch (JSONException e) {
                        // TODO Auto-generated catch block
                        e.printStackTrace();
                    }
                }

                Log.e("", "ncp_so_stock: " + ob.toString());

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

                    Log.e("response NCP Stock", response);


                    try {

                        if (response != null) {
                            JSONObject jsonObj = new JSONObject(response);
                            JSONObject ncp_so_stock = jsonObj.getJSONObject("ncp_so_stock");
                            if (ncp_so_stock.getString("status").equalsIgnoreCase("1")) {
                                db.excQuery("UPDATE ncp_stocks SET isStored=1");
                            }

                        }
                        pDialog.dismiss();

                    } catch (Exception e) {
                        Toast.makeText(SyncActivity.this, Constants.SERVER_MESSAGE, Toast.LENGTH_LONG).show();
                        pDialog.dismiss();
                    }
                }
            });


//			Toast.makeText(getApplicationContext(), "Data push succesfully done!", 1000).show();
            new PUSH_SO_Tracking_Table().execute();

        }
    }


    //-----------------------------Prodcut Replacement To Outlet_Table-------------------------------------

    class PUSH_SO_Tracking_Table extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();

            pDialog = new ProgressDialog(SyncActivity.this);
            pDialog.setMessage("SO GPS Tracking Please wait.....");
            pDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            pDialog.setIndeterminate(false);
            pDialog.setCancelable(false);
            pDialog.show();
        }


        @Override
        protected String doInBackground(String... args) {

            try {
                String url = URL.PUSH_SO_Tracking;

                Log.e("url", url);

//				String memo_no1="";

                JSONObject ob = new JSONObject();
                JSONArray arrJson = new JSONArray();

                String query = "SELECT *FROM gps_tracker WHERE isPushed=0";
                Cursor c2 = db.rawQuery(query);
                int count2 = c2.getCount();

                if (c2 != null) {
                    if (c2.moveToFirst()) {
                        do {

                            JSONObject ob1 = new JSONObject();

							/*
							String CREATE_GPS_TRACKER = "CREATE TABLE IF NOT EXISTS " + "gps_tracker" + "("
									+ "_id" + " INTEGER PRIMARY KEY," +
									"so_id" + " INTEGER,"	+
									"latitude" + " DOUBLE,"	+
									"longitude" + " DOUBLE,"	+
									"isPushed"+		" INTEGER,"+
									"updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" +
									")";
									db.execSQL(CREATE_GPS_TRACKER);*/

                            String _id = c2.getString(0);
                            String so_id = c2.getString(1);
                            String latitude = c2.getString(2);
                            String longitude = c2.getString(3);
                            String updated_at = c2.getString(6);

                            try {


                                ob1.put("id", _id);
                                ob1.put("so_id", so_id);
                                ob1.put("latitude", latitude);
                                ob1.put("longitude", longitude);
                                ob1.put("created", updated_at);

                            } catch (Exception e) {
                            }

                            arrJson.put(ob1);

                        } while (c2.moveToNext());
                    }

                    try {
                        ob.put("gps_tracking", arrJson);
                        ob.put("mac", MAC_Number);
                        ob.put("so_id", getPreference("SO"));
                    } catch (JSONException e) {
                        // TODO Auto-generated catch block
                        e.printStackTrace();
                    }
                }

                Log.e("", "GPS-tracking: " + ob.toString());
                Log.e("gps_tracking_post_json", ob.toString());

                response = JsonParse.makeServiceCall(url, ob.toString());

                Log.e("response tracking", "" + response);

            } catch (Exception e) {

            }

            return null;
        }

        @Override
        protected void onPostExecute(String file_url) {

            runOnUiThread(new Runnable() {
                @Override
                public void run() {

                    Log.e("response GPS tracking", response);


                    try {

                        if (response != null) {
                            JSONObject jsonObj = new JSONObject(response);
                            JSONObject so_tracking = jsonObj.getJSONObject("response");
                            if (so_tracking.getString("status").equalsIgnoreCase("1")) {
                                db.excQuery("UPDATE gps_tracker SET isPushed=1");
                            }

                        }
                        pDialog.dismiss();

                    } catch (Exception e) {
                        Toast.makeText(SyncActivity.this, Constants.SERVER_MESSAGE, Toast.LENGTH_LONG).show();
                        pDialog.dismiss();
                    }
                }
            });


//			new AsyncDeleteMemo_Table().execute();
            new PUSH_InstumentNumber_Table().execute();


        }
    }

//-----------------------------PUSH_InstumentNumber_Table-----------------------------------

    String responseInstumentNumber = "";

    class PUSH_InstumentNumber_Table extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();

            pDialog = new ProgressDialog(SyncActivity.this);
            pDialog.setMessage("Instument Number Please wait.....");
            pDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            pDialog.setIndeterminate(false);
            pDialog.setCancelable(false);
            pDialog.show();
        }


        @Override
        protected String doInBackground(String... args) {

            try {
                String url = URL.CreateInstrumentNo;

                Log.e("url", url);

//				String memo_no1="";

                JSONObject ob = new JSONObject();
                JSONArray arrJson = new JSONArray();

                String query = "SELECT * FROM instrument_no WHERE isPushed=0";
                Cursor c2 = db.rawQuery(query);
                int count2 = c2.getCount();

                if (c2 != null) {
                    if (c2.moveToFirst()) {
                        do {

                            JSONObject ob1 = new JSONObject();

							/*
							String CREATE_INSTRUMENT_NO = "CREATE TABLE IF NOT EXISTS " + TABLE_INSTRUMENT_NO + "("
			+ "_id" + " INTEGER PRIMARY KEY," +
			"instrument_no_id" + " INTEGER,"	+  ////???????????
			"instrument_no_name" + " VARCHAR,"	+  ////???????????
			"memo_no" + " VARCHAR,"	+
			"memo_value" + " DOUBLE,"	+
			"isUsed" + " INTEGER,"	+
			"payment" + " DOUBLE,"	+
			"payment_id" + " VARCHAR,"	+
			"updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" +
			")";
			db.execSQL(CREATE_INSTRUMENT_NO);*/

                            String _id = c2.getString(0);
                            String instrument_no_id = c2.getString(1);
                            String instrument_no_name = c2.getString(2);
                            String memo_no = c2.getString(3);
                            String memo_value = c2.getDouble(4) + "";
                            String isUsed = c2.getString(5);
                            String payment = c2.getDouble(6) + "";
                            String payment_id = c2.getString(7);
                            String isPushed = c2.getString(8);
                            String updated_at = c2.getString(9);

                            try {
                                ob1.put("id", _id);
                                ob1.put("instrument_no_id", instrument_no_id);
                                ob1.put("instrument_no_name", instrument_no_name);
                                ob1.put("memo_no", memo_no);
                                ob1.put("memo_value", memo_value);
                                ob1.put("isUsed", isUsed);
                                ob1.put("payment", payment);
                                ob1.put("payment_id", payment_id);
                                ob1.put("so_id", getPreference("SO"));
                                ob1.put("isPushed", isPushed);
                                ob1.put("updated_at", updated_at);

                            } catch (Exception e) {
                            }

                            arrJson.put(ob1);

                        } while (c2.moveToNext());
                    }

                    try {
                        ob.put("instrument_no", arrJson);
                        ob.put("mac", MAC_Number);
                        ob.put("so_id", getPreference("SO"));
                    } catch (JSONException e) {
                        // TODO Auto-generated catch block
                        e.printStackTrace();
                    }
                }

                Log.e("instrument_no:", "instrument_no: " + ob.toString());

                responseInstumentNumber = JsonParse.makeServiceCall(url, ob.toString());

                Log.e("instrument_no", "instrument_no: " + responseInstumentNumber);

            } catch (Exception e) {
            }

            return null;
        }

        @Override
        protected void onPostExecute(String file_url) {

            runOnUiThread(new Runnable() {
                @Override
                public void run() {

                    Log.e("response instrument_no", "response instrument_no" + responseInstumentNumber);


                    try {

                        if (response != null) {
                            JSONObject jsonObj = new JSONObject(responseInstumentNumber);
                            JSONObject so_tracking12 = jsonObj.getJSONObject("response");
                            if (so_tracking12.getString("status").equalsIgnoreCase("1")) {
                                db.excQuery("UPDATE instrument_no SET isPushed=1");
                            }

                        }
                        pDialog.dismiss();

                    } catch (Exception e) {
                        Toast.makeText(SyncActivity.this, Constants.SERVER_MESSAGE, Toast.LENGTH_LONG).show();
                        pDialog.dismiss();
                    }
                }
            });


//			new AsyncDeleteMemo_Table().execute();
            new AsyncDeleteOutlet_Table().execute();

        }
    }

/*	//-----------------------------DeleteMemo_Table-------------------------------------

	class AsyncDeleteMemo_Table extends AsyncTask<String, String, String> {
		String  responseDeleteMemo="";
		@Override
		protected void onPreExecute() {
			super.onPreExecute();

			pDialog = new ProgressDialog(SyncActivity.this);
			pDialog.setMessage("Delete Memos Please wait.....");
			pDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
			pDialog.setIndeterminate(false);
			pDialog.setCancelable(false);
			pDialog.show();
		}


		@Override
		protected String doInBackground(String... args) {

			try {
				String url=URL.DELETE_MEMOS;

				Log.e("url", url);


				JSONObject ob=new JSONObject();
				JSONArray arrJson=new JSONArray();

				Cursor c2 = db.rawQuery("SELECT * FROM delete_memos WHERE isPushed='0'");
				int count2=c2.getCount();

				if(c2!=null)
				{
					if(c2.moveToFirst())
					{
						do{

							JSONObject ob1=new JSONObject();

							String memoNo = c2.getString(c2.getColumnIndex("memo_no"));
							Log.e("memoNo", " memoNo:  "+memoNo);
							try
							{
  								ob1.put("memo_no", memoNo);

							}catch(Exception e){}

							arrJson.put(ob1);

						}while(c2.moveToNext());
					}

					try {
						ob.put("delete_memos", arrJson);
					} catch (JSONException e) {
						// TODO Auto-generated catch block
						e.printStackTrace();
					}
				}

				Log.e("memoNo", "memoNo: "+ob.toString());
				Log.e("memoNo", "memoNo: "+ob.toString().length());


				if(ob.toString().length()>19)
				{
					Log.e("memoNo", "memoNo:ggggg "+ob.toString().length());
					responseDeleteMemo= JsonParse.makeServiceCall(url, ob.toString());
				}


				Log.e("response memoNo", ""+responseDeleteMemo);

			} catch (Exception e) {
			}

			return null;
		}

		@Override
		protected void onPostExecute(String file_url) {

			runOnUiThread(new Runnable() {
				@Override
				public void run() {

					Log.e("response memoNo", responseDeleteMemo);


					try{

						if (responseDeleteMemo != null )
						{
							JSONObject jsonObj12 = new JSONObject(responseDeleteMemo);
							JSONObject memoNo12=jsonObj12.getJSONObject("memo");
							if(memoNo12.getString("status").equalsIgnoreCase("1"))
							{
								String queryMemoUpdte="UPDATE delete_memos SET isPushed=1 WHERE isPushed=0";
								Log.e("queryMemoUpdte", queryMemoUpdte);
								db.excQuery(queryMemoUpdte);
							}

						}


					}catch(Exception e){Toast.makeText(SyncActivity.this, Constants.SERVER_MESSAGE, Toast.LENGTH_LONG).show();}
				}
			});
			pDialog.dismiss();

//			Toast.makeText(getApplicationContext(), "Data push succesfully done!", Toast.LENGTH_LONG).show();
//			new AsyncDeleteOutlet_Table().execute();

		}
	}*/


//-----------------------------DeleteOutlet_Table-------------------------------------

    class AsyncDeleteOutlet_Table extends AsyncTask<String, String, String> {
        String responseDeleteOutlet = "";

        @Override
        protected void onPreExecute() {
            super.onPreExecute();

            pDialog = new ProgressDialog(SyncActivity.this);
            pDialog.setMessage("Delete Outlet Please wait.....");
            pDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            pDialog.setIndeterminate(false);
            pDialog.setCancelable(false);
            pDialog.show();
        }


        @Override
        protected String doInBackground(String... args) {

            try {
                String url = URL.DELETE_OUTLET;

                Log.e("url", url);


                JSONObject ob = new JSONObject();
                JSONArray arrJson = new JSONArray();

                Cursor c2 = db.rawQuery("SELECT * FROM outlet_delete WHERE isPushed='0'");
                int count2 = c2.getCount();

                if (c2 != null) {
                    if (c2.moveToFirst()) {
                        do {

                            JSONObject ob1 = new JSONObject();

                            String outlet_id = c2.getString(c2.getColumnIndex("outlet_id"));
                            Log.e("outlet_id", " outlet_id:  " + outlet_id);
                            try {
                                ob1.put("outlet_id", outlet_id);

                            } catch (Exception e) {
                            }

                            arrJson.put(ob1);

                        } while (c2.moveToNext());
                    }

                    try {
                        ob.put("delete_outlets", arrJson);
                        ob.put("mac", MAC_Number);
                        ob.put("so_id", getPreference("SO"));

                    } catch (JSONException e) {
                        // TODO Auto-generated catch block
                        e.printStackTrace();
                    }
                }

                Log.e("outlet_id", "outlet_id: " + ob.toString());
                Log.e("outlet_id", "outlet_id: " + ob.toString().length());


                if (ob.toString().length() > 21) {
                    Log.e("outlet_id", "outlet_id:outlet_id " + ob.toString().length());
                    responseDeleteOutlet = JsonParse.makeServiceCall(url, ob.toString());
                }


                Log.e("response Outlet", "" + responseDeleteOutlet);

            } catch (Exception e) {
            }

            return null;
        }

        @Override
        protected void onPostExecute(String file_url) {

            runOnUiThread(new Runnable() {
                @Override
                public void run() {

                    Log.e("response Outlet", responseDeleteOutlet);


                    try {

                        if (responseDeleteOutlet != null) {
                            JSONObject jsonObj12 = new JSONObject(responseDeleteOutlet);
                            JSONObject memoNo12 = jsonObj12.getJSONObject("outlet");
                            if (memoNo12.getString("status").equalsIgnoreCase("1")) {
                                String queryOutletUpdte = "UPDATE outlet_delete SET isPushed=1 WHERE isPushed=0";
                                Log.e("queryOutletUpdte", "queryOutletUpdte: " + queryOutletUpdte);
                                db.excQuery(queryOutletUpdte);
                            }

                        }


                    } catch (Exception e) {
                        Toast.makeText(SyncActivity.this, Constants.SERVER_MESSAGE, Toast.LENGTH_LONG).show();
                    }
                }
            });
            pDialog.dismiss();

            new AsyncDeleteDeposit_Table().execute();
//			Toast.makeText(getApplicationContext(), "Data push succesfully done!", Toast.LENGTH_LONG).show();


        }
    }


    //-----------------------------DeleteOutlet_Table-------------------------------------

    class AsyncDeleteDeposit_Table extends AsyncTask<String, String, String> {
        String responseDeleteDesposit = "";

        @Override
        protected void onPreExecute() {
            super.onPreExecute();

            pDialog = new ProgressDialog(SyncActivity.this);
            pDialog.setMessage("Deposit Delete Please wait.....");
            pDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            pDialog.setIndeterminate(false);
            pDialog.setCancelable(false);
            pDialog.show();
        }


        @Override
        protected String doInBackground(String... args) {

            try {
                String url = URL.DELETE_DEPOSIT;

                Log.e("url", url);


                JSONObject ob = new JSONObject();
                JSONArray arrJson = new JSONArray();

                Cursor c2 = db.rawQuery("SELECT * FROM deposit_delete where isPushed='0'");
                int count2 = c2.getCount();

                if (c2 != null) {
                    if (c2.moveToFirst()) {
                        do {

                            JSONObject ob1 = new JSONObject();

                            String deposit_id = c2.getString(c2.getColumnIndex("deposit_id"));
                            Log.e("deposit_id", " deposit_id:  " + deposit_id);
                            try {
                                ob1.put("deposit_id", deposit_id);

                            } catch (Exception e) {
                            }

                            arrJson.put(ob1);

                        } while (c2.moveToNext());
                    }

                    try {
                        ob.put("delete_deposits", arrJson);
                        ob.put("mac", MAC_Number);
                        ob.put("so_id", getPreference("SO"));
                    } catch (JSONException e) {
                        // TODO Auto-generated catch block
                        e.printStackTrace();
                    }
                }

                Log.e("deposit_id", "deposit_id: " + ob.toString());
                Log.e("deposit_id", "deposit_id: " + ob.toString().length());


                if (ob.toString().length() > 21) {
                    Log.e("deposit_id", "deposit_id:deposit_id " + ob.toString().length());
                    responseDeleteDesposit = JsonParse.makeServiceCall(url, ob.toString());
                }


                Log.e("response deposit", "" + responseDeleteDesposit);

            } catch (Exception e) {
            }

            return null;
        }

        @Override
        protected void onPostExecute(String file_url) {

            runOnUiThread(new Runnable() {
                @Override
                public void run() {

                    Log.e("response deposit", "" + responseDeleteDesposit);


                    try {

                        if (responseDeleteDesposit != null) {
                            JSONObject jsonObj12 = new JSONObject(responseDeleteDesposit);
                            JSONObject memoNo12 = jsonObj12.getJSONObject("deposit");
                            if (memoNo12.getString("status").equalsIgnoreCase("1")) {
                                String queryOutletUpdte = "UPDATE deposit_delete SET isPushed=1 WHERE isPushed=0";
                                Log.e("queryDepositUpdte", "queryDepositUpdte: " + queryOutletUpdte);
                                db.excQuery(queryOutletUpdte);
                            }

                        }


                    } catch (Exception e) {
                        Toast.makeText(SyncActivity.this, Constants.SERVER_MESSAGE, Toast.LENGTH_LONG).show();
                    }
                }
            });
            pDialog.dismiss();

            new AsyncOutletVisit_Table().execute();
//			Toast.makeText(getApplicationContext(), "Data push succesfully done!", Toast.LENGTH_LONG).show();


        }
    }

    //-----------------------------Outlet_Visit_Table-------------------------------------

    class AsyncOutletVisit_Table extends AsyncTask<String, String, String> {
        String responseOutletVisit = "";

        @Override
        protected void onPreExecute() {
            super.onPreExecute();

            pDialog = new ProgressDialog(SyncActivity.this);
            pDialog.setMessage("Outlet Visit Please wait.....");
            pDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            pDialog.setIndeterminate(false);
            pDialog.setCancelable(false);
            pDialog.show();
        }


        @Override
        protected String doInBackground(String... args) {

            try {
                String url = URL.OUTLET_Visit;

                Log.e("url ", "url " + url);
                JSONObject ob = new JSONObject();
                JSONArray arrJson = new JSONArray();

                String query = "SELECT * FROM outlet_visit WHERE isPushed='0'";
                Cursor c2 = db.rawQuery(query);
                int count2 = c2.getCount();
                Log.e("count", count2 + "");

                if (c2 != null) {
                    if (c2.moveToFirst()) {
                        do {

                            JSONObject ob1 = new JSONObject();

							/*
							String CREATE_OUTLET_VISIT = "CREATE TABLE IF NOT EXISTS " + "outlet_visit" + "("
				+ "_id" + " INTEGER PRIMARY KEY," +
				"outlet_id" + " VARCHAR,"	+
				"so_id" + " INTEGER,"	+
				"latitude" + " DOUBLE,"	+
				"longitude" + " DOUBLE,"	+
				"isPushed" + " INTEGER,"	+
				"updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" +
				")";*/

                            String _id = c2.getString(0);
                            String outlet_id = c2.getString(1);
                            String so_id = c2.getString(2);
                            double latitude = c2.getDouble(3);
                            double longitude = c2.getDouble(4);
                            String updated_at = c2.getString(6);

                            try {
                                ob1.put("id", _id);
                                ob1.put("outlet_id", outlet_id);
                                ob1.put("so_id", so_id);
                                ob1.put("latitude", "" + latitude);
                                ob1.put("longitude", "" + longitude);
                                ob1.put("updated_at", updated_at);

                            } catch (Exception e) {

                            }

                            arrJson.put(ob1);

                        } while (c2.moveToNext());
                    }
                }


                JSONArray jsonArray = new JSONArray();
                String query1 = "SELECT *FROM outlet_visit WHERE isPushed='3'";
                Cursor c3 = db.rawQuery(query1);


                if (c3 != null) {
                    if (c3.moveToFirst()) {
                        do {

                            JSONObject ob1 = new JSONObject();

							/*
							String CREATE_OUTLET_VISIT = "CREATE TABLE IF NOT EXISTS " + "outlet_visit" + "("
				+ "_id" + " INTEGER PRIMARY KEY," +
				"outlet_id" + " VARCHAR,"	+
				"so_id" + " INTEGER,"	+
				"latitude" + " DOUBLE,"	+
				"longitude" + " DOUBLE,"	+
				"isPushed" + " INTEGER,"	+
				"updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" +
				")";*/

                            String _id = c3.getString(0);
                            String outlet_id = c3.getString(1);
                            String so_id = c3.getString(2);
                            double latitude = c3.getDouble(3);
                            double longitude = c3.getDouble(4);
                            String updated_at = c3.getString(6);

                            try {
                                ob1.put("id", _id);
                                ob1.put("outlet_id", outlet_id);
                                ob1.put("so_id", so_id);
                                ob1.put("latitude", "" + latitude);
                                ob1.put("longitude", "" + longitude);
                                ob1.put("updated_at", updated_at);

                            } catch (Exception e) {
                                Log.e("Jsone", e.getMessage());
                            }

                            jsonArray.put(ob1);

                        } while (c3.moveToNext());

                        Log.e("Jsone", arrJson.toString());


                    }


                    try {
                        ob.put("outlet_visit", arrJson);
                        ob.put("outlet_delete", jsonArray);
                        ob.put("mac", MAC_Number);
                        ob.put("so_id", getPreference("SO"));
                        Log.e("outlet_visit", "outlet_visit: " + ob.toString());

                    } catch (JSONException e) {
                        // TODO Auto-generated catch block
                        e.printStackTrace();

                        Log.e("Jsone", e.getMessage());
                    }

                    Log.e("outlet_visit", "outlet_visit: " + ob.toString());

                    responseOutletVisit = JsonParse.makeServiceCall(url, ob.toString());

                    Log.e("response outlet_visit", "outlet_visit: " + responseOutletVisit);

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

                    Log.e("--", "response Outlet" + responseOutletVisit);


                    try {

                        if (responseOutletVisit != null) {
                            JSONObject jsonObj12 = new JSONObject(responseOutletVisit);
                            JSONObject memoNo12 = jsonObj12.getJSONObject("outlet_visit");
                            if (memoNo12.getString("status").equalsIgnoreCase("1")) {
                                String queryOutletVisitUpdte = "UPDATE outlet_visit SET isPushed=1 WHERE isPushed=0";
                                Log.e("queryOutletUpdte", "queryOutletUpdte: " + queryOutletVisitUpdte);
                                db.excQuery(queryOutletVisitUpdte);


                                for (int i = 0; i < memoNo12.getJSONArray("deleted_id").length(); i++) {

                                    db.excQuery("DELETE from outlet_visit WHERE _id ='" + memoNo12.getJSONArray("deleted_id").getString(i) + "'");
                                    Log.e("querydelete", "DELETE from outlet_visit WHERE _id ='" + memoNo12.getJSONArray("deleted_id").getString(i) + "'");
                                }

                            }

                        }


                    } catch (Exception e) {
                        Toast.makeText(SyncActivity.this, Constants.SERVER_MESSAGE, Toast.LENGTH_LONG).show();
                        Log.e("error", e.getMessage());
                    }
                }
            });
            pDialog.dismiss();


            Toast.makeText(getApplicationContext(), "Data push succesfully done!", Toast.LENGTH_LONG).show();

            Intent idn = new Intent(SyncActivity.this, SyncActivity.class);
            idn.putExtra("ActivityFrom", "Main");
            startActivity(idn);
            finish();

        }
    }

    //..................................................................DELETE MEMO PUSH....................................................
    public ArrayList DeleteMemos() {
        ItemListFromDB.clear();

        String MemosJsonValue2 = "", MemosJsonValue1 = "", MemosJsonValue = "";
        String MemosDetailsJsonValue2 = "", MemosDetailsJsonValue1 = "", MemosDetailsJsonValue = "";
        ArrayList jsonWhole = new ArrayList();

//		Log.e("SharePref In memo","............."+getPreference("PushUnPushed"));

		/*if(getPreference("PushUnPushed").equalsIgnoreCase("NO PREFERENCE"))
		{
			db.excQuery("UPDATE delete_memos SET isPushed=0 WHERE isPushed=1");
		}*/

        Cursor c6 = db.rawQuery("SELECT * FROM delete_memos WHERE isPushed=0");
        Log.e("MemoCount:", "............." + c6.getCount());
        if (c6 != null) {
            if (c6.moveToFirst()) {
                do {
                    String memoNo = c6.getString(c6.getColumnIndex("memo_no"));
                    //String memo_date = c6.getString(c6.getColumnIndex("memo_date"));
//					String memo_date = c6.getString(c6.getColumnIndex("updated_at"));
                    String memo_date = c6.getString(c6.getColumnIndex("memo_date_time"));
                    String outlet_id = c6.getString(c6.getColumnIndex("outlet_id"));
                    String market_id = c6.getString(c6.getColumnIndex("market_id"));
                    String gross_value = c6.getString(c6.getColumnIndex("gross_value"));
                    String cash_received = c6.getString(c6.getColumnIndex("cash_received"));
                    String credit_amount = c6.getString(c6.getColumnIndex("credit_amount"));
                    String is_active = c6.getString(c6.getColumnIndex("is_active"));
                    String Latitude = "" + c6.getDouble(c6.getColumnIndex("Latitude"));
                    String Longitude = "" + c6.getDouble(c6.getColumnIndex("Longitude"));
                    String from_app = c6.getString(c6.getColumnIndex("from_app"));

                    MemosJsonValue = delete_memos_Json(memoNo, memo_date, SO, outlet_id, TerritoryId);
                    jsonWhole.add(MemosJsonValue);
//					ItemListFromDB.clear();
                } while (c6.moveToNext());
            }
        }


        Log.e("", "jsonWhole: " + jsonWhole.toString());

        return jsonWhole;
    }

    public static String delete_memos_Json(String memo_no, String memo_date, String sales_person_id, String outlet_id, String territory_id) {
        try {
            String Json = "";
            JSONArray ParentArray = new JSONArray();
            JSONArray ChildArray = new JSONArray();
            JSONArray ChildArrayExpire = new JSONArray();
            JSONObject ob111 = new JSONObject();
            JSONObject ob1222 = new JSONObject();

            JSONObject ob = new JSONObject();
//       ob.put("bill",TempData.Total);
            ob.put("memo_no", memo_no);
			/*ob.put("memo_date", memo_date);
			ob.put("sales_person_id", sales_person_id);
			ob.put("outlet_id", outlet_id);
			ob.put("territory_id",territory_id);
			ob.put("store_id",StoreId);*/


            ob1222.put("memo_list", ob);
            Log.e("Memo Json", ob1222.toString());
            return ob1222.toString();


        } catch (Exception e) {
        }

        return "NO RESPONSE";
    }

    class AsyncDeleteMemo_Table2222 extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();

            pDialog = new ProgressDialog(SyncActivity.this);
            pDialog.setMessage(" Updating delete memo. Please wait.....");
            pDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            pDialog.setIndeterminate(false);
            pDialog.setCancelable(false);
            pDialog.show();
        }

        @Override
        protected String doInBackground(String... args) {

            //Log.e("HHHHHHHHHHHHHHHHHHH","*************MEMOS()**===***" +Memos());
            try {
                String url = URL.Memos;

                ArrayList requestJson = Memos();
                for (int i = 0; i < requestJson.size(); i++) {
                    Log.e("requestJson", requestJson.get(i).toString());
                    responseMemos = JsonParse.makeServiceCall(url, requestJson.get(i).toString());
                    Log.e("responseMemos", responseMemos);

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
                        if (responseMemos != null) {
                            JSONObject jsonMemo = new JSONObject(responseMemos);
                            JSONObject jsonObjMemo = jsonMemo.getJSONObject("memo");
                            Log.e("STATUS", jsonObjMemo.getString("status"));

                            if (jsonObjMemo.getString("status").equalsIgnoreCase("1")) {
                                //IMPEMENT IN NEXT VERSION
                                //String queryMemoUpdte="UPDATE memos SET isPushed=1 WHERE isPushed=0 AND memo_no='"+memo_no+"'";
                                String queryMemoUpdte = "UPDATE delete_memos SET isPushed=1 WHERE isPushed=0";
                                Log.e("queryMemoUpdte", queryMemoUpdte);
                                db.excQuery(queryMemoUpdte);
                            }
                        } else {
                            Log.e("ServiceHandler", "Couldn't get any data from the url");
                        }
                    } catch (Exception e) {/*Toast.makeText(getApplicationContext(), Constants.SERVER_MESSAGE, 1000).show();*/}
                }
            });

            pDialog.dismiss();


        }

    }


    public void sessionProductRestore(String session_id) {
        String query = "SELECT product_id,quantity FROM session_product WHERE session_id='" + session_id + "'";
        Log.e("session_product Query:", "" + query);
        Cursor cursor = db.rawQuery(query);
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                do {

                    String productID = cursor.getString(0);
                    double SalesQty = Double.parseDouble(cursor.getString(1));
                    double vanStockQty = 0;
                    Log.e("SalesQty", "SalesQty: " + SalesQty);


                    String queryFirstRow = "SELECT  * FROM van_stocks WHERE product_id='" + productID + "' LIMIT 1";
                    Log.e("queryFirstRow", queryFirstRow);
                    Cursor c = db.rawQuery(queryFirstRow);
                    Log.e("Count", "...." + c.getCount());
                    if (c != null) {
                        if (c.moveToFirst()) {
                            do {
                                Log.e("PRODUCT ID", productID);
                                Log.e("PRIMARY ID", c.getString(0));
                                Log.e("vanStockQty", "vanStockQty: " + c.getString(c.getColumnIndex("quantity")));
                                Log.e("SalesQty", "SalesQty: " + SalesQty);
                                vanStockQty = Double.parseDouble(c.getString(c.getColumnIndex("quantity")));
                                double netAmount = vanStockQty + SalesQty;
                                String updateQuery = "UPDATE van_stocks SET quantity= '" + roundTwoDecimals(netAmount) + "' WHERE _id='" + c.getString(0) + "'";
                                Log.e("UPDATE QUERY", updateQuery);
                                db.excQuery(updateQuery);
                            } while (c.moveToNext());
                        }
                    }


                    //  LoginActivity.myDB.execSQL("UPDATE product_for_add_vehicle_table SET product_quantity= product_quantity+ '"+SalesQty+"' WHERE product_id= '"+productID+"' AND current_invertory_id='"+currentInventoryID+"'");


                } while (cursor.moveToNext());
            }
        }
        db.excQuery("DELETE FROM session WHERE session_id='" + session_id + "'");
        db.excQuery("DELETE FROM session_product WHERE session_id='" + session_id + "'");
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
            startActivity(new Intent(SyncActivity.this, MainActivity.class));
            finish();
            return true;
        }
        return super.onKeyDown(keyCode, event);
    }
}
