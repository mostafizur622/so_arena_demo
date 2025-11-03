package com.arena.smc.sales;





import static com.arena.smc.sales.DatabaseHandler.TABLE_NCP_PRODUCT_REPLACEMENT;
import static com.arena.smc.util.TempData.MIN_ORDER_NUMBER;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.wifi.WifiInfo;
import android.net.wifi.WifiManager;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.telephony.TelephonyManager;
import android.text.Html;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.Menu;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.LinearLayout.LayoutParams;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.LifecycleOwner;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import androidx.lifecycle.ViewModelStoreOwner;

import com.arena.kotlin.DataViewModel;
import com.arena.kotlin.DataViewModelFactory;
import com.arena.smc.HelperClass.BonusTargetHelper;
import com.arena.smc.HelperClass.MemoPushHelper;
import com.arena.smc.HelperClass.SpecialPolicyHelper;
import com.arena.smc.util.ParentActivity;
import com.arena.smc.util.TempData;
import com.arena.smc.util.URL;
import com.google.firebase.crashlytics.FirebaseCrashlytics;
import com.google.gson.JsonObject;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.channels.FileChannel;
import java.util.ArrayList;
import java.util.HashMap;

public class LoginActivity extends ParentActivity {

    ProgressBar progressBar1;
    TextView loadingName, CodeTv, PasswordTv;
    Button buttonLogin, btnLogout, changeUrl;
    EditText UserCodeEd, PasswordEd;
    String RESPONSE = "";
    URL URL;
    boolean permission;
    String response_Designation;
    String responseThana;
    String responseMarket;
    String responseLogin;
    String responseOutletCategory;
    String responseOutlet;
    String responseProductCategories;
    String responseProductType;
    String responseProduct;
    String responseHistoryProduct;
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
    String response_Doctor = "";
    String response_product_combination;
    String response_Bonus_Policy;
    String response_Distibutor_product_combination;
    String response_product_price;
    String responseProject_product_price;
    String response_Distibutor_product_price;

    String responseWater_product_combination;
    String response_product_Fraction_slabe;
    String responseWater_product_price;

    String RESPONSE_BONUS;
    String StoreResponse = "";
    String AreaInfoResponse = "";
    String response1;
    String LoginStatus = "";
    String Loginmsg = "";

    JSONArray ThanaList = null;
    JSONArray MarketList = null;
    JSONArray OutletCategoryList = null;
    JSONArray ProductHistoryList = null;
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
    JSONObject Bonus_policy_Main = null;
    JSONArray Bonus_policy_outlet = null;
    JSONArray product_price_List = null;
    JSONArray CurrentPromotion_List = null;
    JSONArray Marquee_List = null;
    JSONArray CreditCollectionList_List = null;
    JSONArray Designation_List = null;

    JSONArray water_combination_list = null;
    JSONArray product_fraction_list = null;
    JSONArray water_price_list = null;

    ArrayList<String> ackList = new ArrayList<String>();
    JSONArray GetClaimList = null;

    String response_GetClaim = "";
    String so_id, imei_number;
    DatabaseHandler db;
    TextView txtAppVersion;
    char Qtation = '"';
    String ExpireDate = null;
    String NCP_ExpireDate = "";
    TelephonyManager telephonyManager;
    String MAC_Number;
    String storedIMEI;
    ArrayList<HashMap<String, String>> ItemListFromDB = new ArrayList<HashMap<String, String>>();
    ArrayList<String> strings;

    DataViewModel dataViewModel;

    public LoginActivity() {
        dataViewModel = null;
    }


    @RequiresApi(api = Build.VERSION_CODES.M)
    @SuppressLint("NewApi")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setContentView(R.layout.login_screen);

        Log.e("DeviceName", Build.BRAND);

        getOparatortime();

        //TempData.Flag="0";

        //String name = strings.get(100);

        com.arena.print.URL.context = LoginActivity.this;
        //String t = URL.Bank_Branch_Table;

        URL = new URL(this);

        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

        TextView txtUser = (TextView) findViewById(R.id.txtUser);
        txtUser.setVisibility(View.INVISIBLE);
        db = new DatabaseHandler(this);
        txtAppVersion = (TextView) findViewById(R.id.txtAppVersion);
        if(URL.DOMAIN.contains("157")){
            txtAppVersion.setText(TempData.APP_VERSION+" Local");
        }else {
            txtAppVersion.setText(TempData.APP_VERSION);
        }



        Log.e("TIME AND DATE:", getCurrentDateTime());
        Log.e("TIME AND DATE:", checkAndSetQuantity(1.10) + "");

        // new code --------------------------------------------------------------------------------

        dataViewModel = new ViewModelProvider(this, new DataViewModelFactory(this.getApplication())).get(DataViewModel.class);
        // Create the observer which updates the UI.
        final Observer<String> statusObserver = new Observer<String>() {
            @Override
            public void onChanged(@Nullable final String status) {

                Log.e("SuccessMessage", status);

            }
        };

        // Observe the LiveData, passing in this activity as the LifecycleOwner and the observer.
        dataViewModel.getSuccessStatus().observe(this, statusObserver);


        if (getPreference("last_syn_time").equalsIgnoreCase("NO PREFERENCE")) {
            savePreference("last_syn_time", System.currentTimeMillis() + "");
        }

        String textInBold = "Java_Prof_Level";
        Log.e("BOLD STRING", ",,,," + Html.fromHtml(textInBold));

        DisplayMetrics dm = new DisplayMetrics();
        getWindowManager().getDefaultDisplay().getMetrics(dm);
        int width = dm.widthPixels / 20;

        LinearLayout layout = (LinearLayout) findViewById(R.id.layoutBg);
        LayoutParams params = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT);
        params.setMargins(width, 0, width, 0);
        layout.setLayoutParams(params);

        btnLogout = (Button) findViewById(R.id.btnLogout);
        buttonLogin = (Button) findViewById(R.id.buttonLogin);
        UserCodeEd = (EditText) findViewById(R.id.editTextUserCode);
        PasswordEd = (EditText) findViewById(R.id.editTextPass);
        progressBar1 = (ProgressBar) findViewById(R.id.progressBar1);
        loadingName = (TextView) findViewById(R.id.loadingName);
        CodeTv = (TextView) findViewById(R.id.UserCodeTextView);
        PasswordTv = (TextView) findViewById(R.id.PassTextView);
        changeUrl = (Button) findViewById(R.id.changeUrl);

        changeUrl.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent idn = new Intent(LoginActivity.this, Coustom_Url.class);
                startActivity(idn);
            }
        });

        if (!getPreference("UserName").equalsIgnoreCase("") && !getPreference("UserName").equalsIgnoreCase("NO PREFERENCE")) {
            UserCodeEd.setEnabled(false);
            UserCodeEd.setText(getPreference("UserName"));
        }

        btnLogout.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View v) {
                // TODO Auto-generated method stub
                Intent idn = new Intent(LoginActivity.this, LoginActivity.class);
                startActivity(idn);
                finish();
            }
        });

        buttonLogin.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                Runtime.getRuntime().gc();

                checkForPermission();
                Log.e("permission", permission + "");

                if (checkForPermission()) {
                   /* telephonyManager = (TelephonyManager) getSystemService(Context.TELEPHONY_SERVICE);
                    MAC_Number = telephonyManager.getDeviceId();*/
                    // Toast.makeText(LoginActivity.this,"Permission Accepted",Toast.LENGTH_LONG).show();
                   /* if (TextUtils.isEmpty(MAC_Number)|| MAC_Number==null){
                        //Toast.makeText(LoginActivity.this,"Mac is "+MAC_Number,Toast.LENGTH_LONG).show();
                        MAC_Number = "null";
                    }*/
                    TempData.MAC = getPreference("mac");
                    MAC_Number = getPreference("mac");

                    //  Toast.makeText(LoginActivity.this,"Finally Mac is "+ TempData.MAC,Toast.LENGTH_LONG).show();
                    if (getPreference("get_url").equalsIgnoreCase("NO PREFERENCE")) {

                        Toast.makeText(LoginActivity.this, "Please Select A URL", Toast.LENGTH_LONG).show();
                        Intent idn = new Intent(LoginActivity.this, Coustom_Url.class);
                        startActivity(idn);
                        return;
                    }

                    Log.e("Mac1", MAC_Number + " Domain " + URL.DOMAIN);
                   /* WifiManager wifiManager = (WifiManager) getApplicationContext().getSystemService(Context.WIFI_SERVICE);
                    WifiInfo wInfo = wifiManager.getConnectionInfo();
                    String MAC_Numsber = wInfo.getMacAddress();*/
                    //Log.e("Mac2", MAC_Numsber);

                    // TODO Auto-generated method stub
                    if (UserCodeEd.getText().toString().equals("")) {
                        Toast.makeText(LoginActivity.this, "Enter User Name", Toast.LENGTH_LONG).show();
                        return;
                    } else if (PasswordEd.getText().toString().equals("")) {
                        Toast.makeText(LoginActivity.this, "Enter Password", Toast.LENGTH_LONG).show();
                        return;
                    }

                    {
                        if (isInternetOn()) {
                            txtAppVersion.setVisibility(View.GONE);
                            Cursor c = db.rawQuery("SELECT * FROM locations");
                            if (c.getCount() <= 0) {
                                HashMap<String, String> map1 = new HashMap<String, String>();
                                map1.put("location_id", "7");
                                map1.put("location_name", "Rural");
                                map1.put("thana_id", "");
                                db.InsertTable(map1, "locations");
                                HashMap<String, String> map2 = new HashMap<String, String>();
                                map2.put("location_id", "6");
                                map2.put("location_name", "Urban");
                                map2.put("thana_id", "locations");
                                db.InsertTable(map2, "locations");
                            }

                            Cursor c2 = db.rawQuery("SELECT * FROM claim_type");
                            if (c2.getCount() <= 0) {
                                HashMap<String, String> map1 = new HashMap<String, String>();
                                map1.put("claim_id", "0");
                                map1.put("claim_name", "Short");
                                db.InsertTable(map1, "claim_type");
                                HashMap<String, String> map2 = new HashMap<String, String>();
                                map2.put("claim_id", "1");
                                map2.put("claim_name", "Excess");
                                db.InsertTable(map2, "claim_type");
                            }

                            if (getPreference("UpdatePrice1").equalsIgnoreCase("NO PREFERENCE")) {

                                db.deleteAllRow("products");
                                db.deleteAllRow("product_combinations");
                                db.deleteAllRow("product_prices");
                                savePreference("UpdatePrice1", "Updated");
                                Log.e("UpdateTable", "Truncket!");
                            }

                            new AsyncLogin_Table().execute();

                        } else {
                            if (PasswordEd.getText().toString().length() > 0) {
                                if (PasswordEd.getText().toString().equalsIgnoreCase(getPreference("password"))) {
                                    if (getPreference("UpdatePrice1").equalsIgnoreCase("Updated")) {
                                        TempData.MatarialConditions.clear();
                                        Cursor c = db.rawQuery("SELECT * FROM matarials");
                                        if (c.getCount() > 0) {
                                            if (c.moveToFirst()) {
                                                do {
                                                    HashMap<String, String> map = new HashMap<String, String>();
                                                    map.put("id", c.getString(c.getColumnIndex("id")));
                                                    map.put("name", c.getString(c.getColumnIndex("name")));
                                                    TempData.MatarialConditions.add(map);
                                                } while (c.moveToNext());
                                            }
                                        }

                                        Intent idn = new Intent(LoginActivity.this, MainActivity.class);
                                        startActivity(idn);
                                        finish();
                                    } else
                                        Toast.makeText(getApplicationContext(), "You must login with internet for first time!", Toast.LENGTH_LONG).show();

                                } else if (isInternetOn()) {
                                    Toast.makeText(getApplicationContext(), "Invalid password!", Toast.LENGTH_LONG).show();
                                } else {
                                    Toast.makeText(getApplicationContext(), "No Internet Connection!", Toast.LENGTH_LONG).show();
                                }

                            } else
                                Toast.makeText(getApplicationContext(), "Enter password!", Toast.LENGTH_LONG).show();
                        }
                    }


                } else {
                    Toast.makeText(LoginActivity.this, "Please accept Permissions To continue", Toast.LENGTH_LONG).show();
                }
            }
        });

    }

    private double checkAndSetQuantity(double giventQty) {

        double actualquantity = giventQty;

        if (actualquantity == Math.floor(giventQty)) {

            return actualquantity;
        } else {

            double remainder = actualquantity - Math.floor(giventQty);

            Cursor c = db.rawQuery("select max(sales_qty) from product_fraction_slab where sales_qty<=" + remainder + " and use_for_sale=1 and product_id=23");
            c.moveToFirst();
            if (c != null && c.getCount() > 0) {

                return Math.floor(giventQty) + c.getDouble(0);

            } else {

                return 0.0;
            }


        }

    }

    private boolean checkForPermission() {
        Log.e("tag", "Permission"+Build.VERSION.SDK_INT);


        Boolean permission_check = false;
        String[] permission_list = new String[]{Manifest.permission.READ_EXTERNAL_STORAGE, Manifest.permission.WRITE_EXTERNAL_STORAGE, Manifest.permission.READ_PHONE_STATE, Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.ACCESS_FINE_LOCATION,Manifest.permission.BLUETOOTH_SCAN,
                Manifest.permission.BLUETOOTH_CONNECT,
                Manifest.permission.BLUETOOTH_PRIVILEGED};

        if ( Build.VERSION.SDK_INT>=Build.VERSION_CODES.S)
            permission_check = ActivityCompat.checkSelfPermission(this, Manifest.permission.READ_PHONE_STATE) != PackageManager.PERMISSION_GRANTED || ActivityCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED || ActivityCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED || ActivityCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED || ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED || ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED
                    || ActivityCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_SCAN) != PackageManager.PERMISSION_GRANTED;
        else {
            permission_check = ActivityCompat.checkSelfPermission(this, Manifest.permission.READ_PHONE_STATE) != PackageManager.PERMISSION_GRANTED || ActivityCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED || ActivityCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED || ActivityCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED || ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED || ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED ;
            permission_list = new String[]{Manifest.permission.READ_EXTERNAL_STORAGE, Manifest.permission.WRITE_EXTERNAL_STORAGE, Manifest.permission.READ_PHONE_STATE, Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.ACCESS_FINE_LOCATION};
        }
        Log.e("permission", permission_check+"" );
        if (permission_check) {
            // TODO: Consider calling
            //    ActivityCompat#requestPermissions
            // here to request the missing permissions, and then overriding
            //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
            //                                          int[] grantResults)
            // to handle the case where the user grants the permission. See the documentation
            // for ActivityCompat#requestPermissions for more details.
            permission = false;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                requestPermissions(permission_list, 1);
            }
            return false;
        } else {
            return true;
        }

    }

    public void importDB(String databaseName, String path) {

        String dir = Environment.getExternalStorageDirectory().getAbsolutePath();
        File sd = new File(dir);
        File data = Environment.getDataDirectory();
        FileChannel source = null;
        FileChannel destination = null;
        String backupDBPath = "//data//" + getPackageName() + "//databases//" + databaseName + "";
        String currentDBPath = path;
        File currentDB = new File(sd, currentDBPath);
        File backupDB = new File(data, backupDBPath);
        try {
            source = new FileInputStream(currentDB).getChannel();
            destination = new FileOutputStream(backupDB).getChannel();
            destination.transferFrom(source, 0, source.size());
            source.close();
            destination.close();
            Toast.makeText(this, "Database Imported", Toast.LENGTH_SHORT).show();
        } catch (IOException e) {
            e.printStackTrace();
            Log.e("exception", e.getMessage());
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        switch (requestCode) {
            case 1: {

                // If request is cancelled, the result arrays are empty.
                if (grantResults.length > 0
                        && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    permission = true;
                    // permission was granted, yay! Do the
                    // contacts-related task you need to do.
                } else {
                    permission = false;
                    // permission denied, boo! Disable the
                    // functionality that depends on this permission.
                    Toast.makeText(LoginActivity.this, "Please Accept the Permission", Toast.LENGTH_SHORT).show();
                }
                return;
            }

        }
    }

    class AsyncLogin_Table extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();

            progressBar1.setVisibility(View.VISIBLE);
            loadingName.setText("Login.......");
        }

        @Override
        protected String doInBackground(String... args) {

            try {
                String url = URL.Login_Table;
                //MAC_Number=null;
                String MyJson = Json_Value.Login_Json(UserCodeEd.getEditableText().toString(), PasswordEd.getEditableText().toString(), TempData.APP_VERSION_FOR_PUSH, MAC_Number);
                responseLogin = JsonParse.makeServiceCall(url, MyJson);

                Log.e("LOGIN_JSON:", MyJson+"  URL = "+url);
                Log.e("LOGIN_RESPONSE:", responseLogin);


            } catch (Exception e) {
                Log.e("error", e.getMessage());
            }

            return null;
        }

        @Override
        protected void onPostExecute(String file_url) {

            runOnUiThread(new Runnable() {
                @Override
                public void run() {

                    try {

                        if (responseLogin != null) {

                            Log.e("responseLogin", responseLogin);
                            JSONObject jsonObj = new JSONObject(responseLogin);

                            // Getting JSON Array node
                            Login_List = jsonObj.getJSONArray("user_info");


                            for (int i = 0; i < Login_List.length(); i++) {
                                JSONObject c = Login_List.getJSONObject(i);
                                LoginStatus = c.getString("status");
                                Loginmsg = c.getString("message");
                                if (c.getString("status").equalsIgnoreCase("1")) {

                                    savePreference(MIN_ORDER_NUMBER,c.getString(MIN_ORDER_NUMBER));
                                    JSONObject obj = c.getJSONObject("User");
                                    String id = obj.getString("id");
                                    String sales_person_id = obj.getString("sales_person_id");

                                    TempData.SO_ID = sales_person_id;
                                    String username = obj.getString("username");
                                    String outlet_delete_btn_hide_date = obj.getString("outlet_delete_btn_hide_date");

                                    JSONObject obj2 = c.getJSONObject("SalesPerson");
                                    String name = obj2.getString("name");
                                    String office_id = obj2.getString("office_id");
                                    String territory_id = obj2.getString("territory_id");


                                    JSONObject obj3 = c.getJSONObject("Store");
                                    String Store_id = obj3.getString("id");

                                    Log.d("outputstoreid", Store_id);
                                    JSONObject obj14 = c.getJSONObject("UserGroup");
                                    String group_id = obj14.getString("id");
                                    String group_name = obj14.getString("name");


                                    savePreference("UserId", id);
                                    savePreference("SO", sales_person_id);
                                    savePreference("UserName", username);
                                    savePreference("OutletAfter15DaysDelete", outlet_delete_btn_hide_date);
                                    FirebaseCrashlytics.getInstance().setUserId(username);
                                    savePreference("Name", name);
                                    savePreference("Office_Id", office_id);
                                    savePreference("Territory_Id", territory_id);


                                    savePreference("Store_Id", Store_id);
                                    savePreference("Group_Id", group_id);
                                    savePreference("Group_Name", group_name);

                                    JSONObject teritory = c.getJSONObject("Territory");

                                    if (!teritory.getString("parent_id").equalsIgnoreCase("0")) {
                                        savePreference("Child_Territory_Id", teritory.getString("id"));
                                        savePreference("Parent_Territory_Id", teritory.getString("parent_id"));
                                        savePreference("Territory_Id",teritory.getString("parent_id"));
                                        savePreference("territoryId",teritory.getString("parent_id"));
                                    } else {
                                        savePreference("Child_Territory_Id", "0");
                                        savePreference("Parent_Territory_Id", teritory.getString("id"));
                                    }


                                    JSONArray tarray = new JSONArray();
                                    for (int t = 0 ; t<c.getJSONArray("territory_wise_data").length() ; t++){

                                        tarray.put(c.getJSONArray("territory_wise_data").getJSONObject(t).getString("id"));
                                    }

                                    savePreference("product_group", tarray.toString());

                                   Log.e( "product_group",new JSONArray(getPreference("product_group")).getString(0));





                                    JSONObject ob4 = c.getJSONObject("head_office");
                                    JSONObject ob5 = c.getJSONObject("office");


                                    Log.e("Head Office Name:", ob4.getString("head_office_name"));
                                    Log.e("Office Name:", ob5.getString("office_name"));


                                    savePreference("head_office_name", ob4.getString("head_office_name"));
                                    savePreference("head_office_phone", ob4.getString("head_office_phone"));
                                    savePreference("head_office_email", ob4.getString("head_office_email"));
                                    savePreference("head_office_address", ob4.getString("head_office_address"));
                                    savePreference("office_name", ob5.getString("office_name"));
                                    savePreference("office_phone", ob5.getString("office_phone"));
                                    savePreference("office_email", ob5.getString("office_email"));
                                    savePreference("office_address", ob5.getString("office_address"));
                                    savePreference("password", PasswordEd.getText().toString());

                                }
                            }
                        } else {
                            Log.e("ServiceHandler", "Couldn't get any data from the url");
                        }
                    } catch (Exception e) {/*Toast.makeText(getApplicationContext(), Constants.SERVER_MESSAGE, 1000).show();*/}
                }
            });

            if (LoginStatus.equalsIgnoreCase("1")) {

                if (MAC_Number.length() > 1) {
                    savePreference("mac_number", MAC_Number);
                    Log.e("Mac1", MAC_Number);
                } else {

                    WifiManager wifiManager = (WifiManager) getApplicationContext().getSystemService(Context.WIFI_SERVICE);
                    WifiInfo wInfo = wifiManager.getConnectionInfo();
                    MAC_Number = wInfo.getMacAddress();
                    Log.e("Mac2", MAC_Number);
                }

                Log.e("IMELOGINTEST", MAC_Number);
                Log.e("TERITORY:::", getPreference("Territory_Id"));
                if (!getPreference("Territory_Id").equalsIgnoreCase("NO PREFERENCE")) {

                    Cursor c = db.rawQuery("SELECT soID,soName from soTable");
                    if (c.getCount() == 0) {
                        HashMap<String, String> map = new HashMap<String, String>();
                        map.put("soID", getPreference("SO"));
                        map.put("soName", getPreference("UserName"));
                        db.InsertTable(map, "soTable");

                        Log.e("soID", getPreference("SO"));
                        Log.e("soName", getPreference("Username"));
                        new AsyncTikerMSG_Table().execute();

                    } else {
                        String soID = "";
                        String soName = "";

                        if (c != null) {
                            if (c.moveToFirst()) {
                                do {
                                    soID = c.getString(0);
                                    soName = c.getString(1);

                                } while (c.moveToNext());
                            }
                        }

                        if (soID.equalsIgnoreCase(getPreference("SO"))) {
                            new AsyncTikerMSG_Table().execute();
                            Log.e("error", soID);
                            //db.close();

                        } else
                            Toast.makeText(getApplicationContext(), "You must login with " + soName, Toast.LENGTH_LONG).show();

                    }

                } else
                    Toast.makeText(getApplicationContext(), "You have no teritory!!", Toast.LENGTH_LONG).show();


            } else {
                Toast.makeText(getApplicationContext(), Loginmsg, Toast.LENGTH_LONG).show();
                progressBar1.setVisibility(View.GONE);
                loadingName.setText("Invalid username or password!");
            }

        }

    }

    String date_update;

    class AsyncTikerMSG_Table extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {

            super.onPreExecute();

            CodeTv.setVisibility(View.GONE);
            PasswordTv.setVisibility(View.GONE);
            UserCodeEd.setVisibility(View.GONE);
            PasswordEd.setVisibility(View.GONE);
            buttonLogin.setVisibility(View.GONE);
            btnLogout.setVisibility(View.VISIBLE);
            changeUrl.setVisibility(View.GONE);
            loadingName.setText("Tiker Message Loading.......");

        }

        @Override
        protected String doInBackground(String... args) {

            try {
                String url = URL.TikarMSG_Table;

                date_update = db.GetUpdatedDate("marquee", "updated_at");

                if (date_update.equals("")) {
                    String MyJson = Json_Value.Marquee_Json(getPreference("SO"), TempData.LastUpdateData, "1", MAC_Number);
                    Log.e(url, " MyJson: " + MyJson);
                    responseMarquee = JsonParse.makeServiceCall(url, MyJson).replaceAll("&", "and");
                } else {
                    String MyJson = Json_Value.Marquee_Json(getPreference("SO"), TempData.LastUpdateData, "0", MAC_Number);
                    Log.e(url, " MyJson :" + MyJson);
                    responseMarquee = JsonParse.makeServiceCall(url, MyJson).replaceAll("&", "and");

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

                        if (responseMarquee != null) {
                            Log.e("responseMarquee ", responseMarquee);
                            JSONObject jsonObj = new JSONObject(responseMarquee);

                            // Getting JSON Array node
                            Marquee_List = jsonObj.getJSONArray("ticker_message");

                            for (int i = 0; i < Marquee_List.length(); i++) {

                                JSONObject c = Marquee_List.getJSONObject(i);

                                JSONObject obj = c.getJSONObject("MessageList");
                                String id = obj.getString("id");
                                String message = obj.getString("message").replaceAll("and", "&");
                                String updated_at = obj.getString("updated_at");


                                HashMap<String, String> map = new HashMap<String, String>();
                                map.put("marquee_id", id);
                                map.put("marquee_name", message);
                                map.put("updated_at", updated_at);
                                db.InsertTable(map, "marquee");

                                Log.e("HHHHHHHHHHHHHHHHh", "$$$$$$$$$$$$$$$$$$ id " + id);
                                Log.e("HHHHHHHHHHHHHHHHh", "$$$$$$$$$$$$$$$$$$  name " + message);

                            }
                        } else {
                            Log.e("ServiceHandler", "Couldn't get any ticker data from the url");
                        }
                    } catch (Exception e) {/*Toast.makeText(getApplicationContext(), Constants.SERVER_MESSAGE, 1000).show();*/}
                }
            });
            new AsyncTerritory_Table().execute();
        }

    }

    //----------------------------------Territory_Table-----------------------------------------------
    class AsyncTerritory_Table extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            loadingName.setText("Territory Loading.......");
        }

        @Override
        protected String doInBackground(String... args) {

            try {
                String url = URL.Territory_Table;
                String requestJson = "";
                String territory_update;
                territory_update = db.GetUpdatedDate("territory", "updated_at");
                Log.e("", "territory_update:" + territory_update);
                if (territory_update.equals("")) {
                    territory_update = "2016-11-01";
                    requestJson = Json_Value.territory_Json(getPreference("Territory_Id"), territory_update, "1", MAC_Number, getPreference("SO"));
                    response_Territory = JsonParse.makeServiceCall(url, requestJson);
                } else {
                    requestJson = Json_Value.territory_Json(getPreference("Territory_Id"), territory_update, "0", MAC_Number, getPreference("SO"));
                    response_Territory = JsonParse.makeServiceCall(url, requestJson);
                }

                Log.e("requestJson: ", requestJson);
                Log.e("response_Territory: ", response_Territory);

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

                        if (response_Territory != null) {

                            Log.e("response_Territory ", response_Territory);
                            JSONObject jsonObj = new JSONObject(response_Territory);

                            // Getting JSON Array node
                            Territory_List = jsonObj.getJSONArray("territory");

                            for (int i = 0; i < Territory_List.length(); i++) {
                                JSONObject c = Territory_List.getJSONObject(i);

                                JSONObject obj = c.getJSONObject("Territory");
                                String id = obj.getString("id");
                                String name = obj.getString("name");
                                String updated_at = obj.getString("updated_at");
                                String action = obj.getString("action");

                                savePreference("Territory_Name", name);

                                HashMap<String, String> map = new HashMap<String, String>();
                                map.put("soID", getPreference("SO"));
                                map.put("territory_id", id);
                                map.put("territory_name", name);
                                map.put("type", "1");//self person
                                map.put("updated_at", updated_at);

                                if (action.equalsIgnoreCase("1") && !db.checkDuplicate("territory", "territory_id", id))
                                    db.InsertTable(map, "territory");
                                else
                                    db.UpdateTable(map, "territory", "territory_id", id);
                            }
                        } else {
                            Log.e("ServiceHandler", "Couldn't get any data from the url");
                        }
                    } catch (Exception e) {/*Toast.makeText(getApplicationContext(), Constants.SERVER_MESSAGE, 1000).show();*/}
                }
            });
//				pDialog.dismiss();
            new AsyncChildTerritory_Table().execute();

        }

    }

    //----------------------------------Territory_Table-----------------------------------------------
    class AsyncChildTerritory_Table extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            loadingName.setText("Child Territory Loading.......");
        }

        @Override
        protected String doInBackground(String... args) {

            try {
                String url = URL.Child_Territory_Table;
                String requestJson = "";

                requestJson = Json_Value.Child_territory_Json(getPreference("SO"), getPreference("Group_Id"), MAC_Number);
                response_Territory = JsonParse.makeServiceCall(url, requestJson);

                Log.e("Child_requestJson: ", requestJson);
                Log.e("Child_Territory: ", response_Territory);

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

                        if (response_Territory != null) {

                            Log.e("response_Territory ", response_Territory);
                            JSONObject jsonObj = new JSONObject(response_Territory);

                            // Getting JSON Array node
                            Territory_List = jsonObj.getJSONArray("territory");

                            for (int i = 0; i < Territory_List.length(); i++) {
                                JSONObject c = Territory_List.getJSONObject(i);

                                JSONObject obj = c.getJSONObject("Territory");
                                String id = obj.getString("id");
                                String name = obj.getString("name");
                                String updated_at = obj.getString("updated_at");
//								String action = obj.getString("action");

                                Log.e("id: ", id);
                                Log.e("name: ", name);
                                Log.e("updated_at: ", updated_at);

                                HashMap<String, String> map = new HashMap<String, String>();
                                map.put("soID", getPreference("SO"));
                                map.put("territory_id", id);
                                map.put("territory_name", name);
                                map.put("type", "2");//Assign
                                map.put("updated_at", updated_at);

                                if (!db.checkDuplicate("territory", "territory_id", id))
                                    db.InsertTable(map, "territory");
                                else
                                    db.UpdateTable(map, "territory", "territory_id", id);
                            }
                        } else {
                            Log.e("ServiceHandler", "Couldn't get any data from the url");
                        }
                    } catch (Exception e) {/*Toast.makeText(getApplicationContext(), Constants.SERVER_MESSAGE, 1000).show();*/}
                }
            });
//				pDialog.dismiss();
            new getAttdance().execute();

        }

    }



    //----------------------------------Territory_Table-----------------------------------------------
    class getAttdance extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            loadingName.setText("Attendance Loading.......");
        }

        @Override
        protected String doInBackground(String... args) {

            try {
                String url = URL.Get_LAST_ATTENDANCE;
                String requestJson = "";

                JSONObject jsonObject = new JSONObject();
                try {

                    jsonObject.put("so_id", getPreference("SO"));

                    jsonObject.put("mac", MAC_Number);

                } catch (JSONException e) {
                    // TODO Auto-generated catch block
                    e.printStackTrace();
                }
                requestJson = jsonObject.toString();
                response_Territory = JsonParse.makeServiceCall(url, requestJson);

                Log.e("Child_requestJson: ", requestJson);
                Log.e("Child_Territory: ", response_Territory);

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
                        Log.e("atteandaceRequestLogin", response_Territory);
                        if (response_Territory != null) {

                            Log.e("response_Territory ", response_Territory);
                            JSONObject jsonObj = new JSONObject(response_Territory).getJSONObject("res");
                            int in_out = jsonObj.getInt("in_out");
                            if (in_out!=3) {
                                HashMap<String, String> map = new HashMap<>();
                                map.put("in_out",in_out+"" );
                                map.put("date",jsonObj.getString("date"));
                                map.put("time",jsonObj.getString("time"));
                                map.put("lat","Tanvir");
                                map.put("lan","Tanvir");
                                map.put("is_push","1");
                                db.InsertTable(map,"attendance");

                                if (in_out==1){
                                     map = new HashMap<>();
                                    map.put("in_out","0" );
                                    map.put("date",jsonObj.getString("check_in_time").split(" ")[0]);
                                    map.put("time",jsonObj.getString("check_in_time").split(" ")[1]);
                                    map.put("lat","Tanvir");
                                    map.put("lan","Tanvir");
                                    map.put("is_push","1");
                                    db.InsertTable(map,"attendance");
                                }
                            }



                        } else {
                            Log.e("ServiceHandler", "Couldn't get any data from the url");
                        }
                    } catch (Exception e) {/*Toast.makeText(getApplicationContext(), Constants.SERVER_MESSAGE, 1000).show();*/}
                }
            });
//				pDialog.dismiss();
            new AsyncThana_Table().execute();

        }

    }

    String Thana_updated_at;

    class AsyncThana_Table extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            loadingName.setText("Thana Loading.......");
        }

        @Override
        protected String doInBackground(String... args) {

            try {
                String url = URL.Thana_Table;

//				challanResponse=JsonParse.makeServiceCall(url, obJson.toString());

//				Log.e("MultiTerritoryId: ",""+db.MultiTerritoryId("1","2016-11-01",db.SingleTerritoryId("1"),getPreference("SO"),"2"));

                Thana_updated_at = db.GetUpdatedDate("thana", "updated_at");
                String requestJson = "";
                if (Thana_updated_at.equals("")) {
                    Thana_updated_at = "2016-11-01";
//					requestJson = Json_Value.Thana_Json(Thana_updated_at, getPreference("Territory_Id"),"1");
                    requestJson = db.MultiTerritoryId("1", Thana_updated_at, db.SingleTerritoryId("1"), getPreference("SO"), "2", MAC_Number);
                    responseThana = JsonParse.makeServiceCall(url, requestJson);
                } else {
//					requestJson = Json_Value.Thana_Json(Thana_updated_at, getPreference("Territory_Id"),"0");
                    requestJson = db.MultiTerritoryId("0", Thana_updated_at, db.SingleTerritoryId("1"), getPreference("SO"), "2", MAC_Number);
                    responseThana = JsonParse.makeServiceCall(url, requestJson);
                }

//				String requestJson = db.MultiTerritoryId("1","2016-11-01",db.SingleTerritoryId("1"),getPreference("SO"),"2");
//				responseThana = JsonParse.makeServiceCall(url, requestJson);
                Log.e("THANA requestJson", requestJson);
                Log.e("THANA RESPONSE JSON", responseThana);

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

                        if (responseThana != null) {

                            ackList.clear();

                            Log.e("responseThana", responseThana);
                            JSONObject jsonObj = new JSONObject(responseThana);

                            // Getting JSON Array node
                            ThanaList = jsonObj.getJSONArray("thana_list");

                            for (int i = 0; i < ThanaList.length(); i++) {
                                JSONObject c = ThanaList.getJSONObject(i);

                                JSONObject obj = c.getJSONObject("Thana");
                                String id = obj.getString("id");
                                String name = obj.getString("name");

                                JSONObject obj2 = c.getJSONObject("ThanaTerritory");
                                String updated_at = obj2.getString("updated_at");
                                String action = obj2.getString("action");

                                Log.e("action:", action);

                                HashMap<String, String> map = new HashMap<String, String>();
                                map.put("thana_id", id);
                                map.put("thana_name", name);
                                map.put("updated_at", updated_at);
                                map.put("so_id", getPreference("SO"));

                                //if(action.equalsIgnoreCase("1"))
                                if (action.equalsIgnoreCase("1") && !db.checkDuplicate("thana", "thana_id", id))
                                    db.InsertTable(map, "thana");
                                else
                                    db.UpdateTable(map, "thana", "thana_id", id);
                                ackList.add(id);

                            }

                        } else {
                            Log.e("ServiceHandler", "Couldn't get any thana data from the url");
                        }
                    } catch (Exception e) {/*Toast.makeText(getApplicationContext(), Constants.SERVER_MESSAGE, 1000).show();*/}
                }
            });


//			pDialog.dismiss();
            Thana_updated_at = db.GetUpdatedDate("thana", "updated_at");
            if (Thana_updated_at.equals("")) {
                progressBar1.setVisibility(View.GONE);
                loadingName.setText("Data is not available  in Thana Table");
            } else

                //new AsyncMarket_Table().execute();
                new Get_Day_Close_Info().execute();
                //new AsyncProduct_group_Table().execute();
        }

    }




    class Get_Day_Close_Info extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            loadingName.setText("Getting Day Close Info.......");
        }

        @Override
        protected String doInBackground(String... args) {
            if (getPreference("Get_Payments").equalsIgnoreCase("NO PREFERENCE")) {
                try {
                    String url = URL.GET_DAYCLOSE;
                    String requestJson = Json_Value.NCP_Collection(getPreference("SO"), MAC_Number);
                    Log.e("Day_close requestJson", requestJson);
                    RESPONSE = JsonParse.makeServiceCall(url, requestJson);
                } catch (Exception e) {
                }
            }
            return null;
        }

        @Override
        protected void onPostExecute(String file_url) {
            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    if (RESPONSE != null) {
                        Log.e("day_close", RESPONSE);
                        try {
                            JSONObject dayClose = new JSONObject(RESPONSE);
                            JSONObject object = dayClose.getJSONObject("day_close_info");
                            savePreference("DayClose", object.getString("DayClose"));
                            savePreference("DayCloseDate", object.getString("DayCloseDate"));
                            savePreference("DayCloseAMPM", object.getString("DayCloseAMPM"));
                        } catch (JSONException e) {
                            e.printStackTrace();
                        }
                    }
                }
            });
            new AsyncMarket_Table().execute();
        }
    }


    String Market_updated_at;

    class AsyncMarket_Table extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            loadingName.setText("Market Loading.......");
        }

        @Override
        protected String doInBackground(String... args) {

            try {
                String url = URL.Market_Table;

                String requestJson = "";

                Market_updated_at = "2016-11-01";

                requestJson = db.MultiTerritoryId("1", Market_updated_at, db.SingleTerritoryId("1"), getPreference("SO"), "2", MAC_Number);

                responseMarket = JsonParse.makeServiceCall(url, requestJson);

                Log.e("Market_requestJson:", requestJson);
                Log.e("MARKET_RESPONSE:", responseMarket);
                Log.e("bank_branch_json ", requestJson+" url"+ url);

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

                        if (responseMarket != null) {
                            ackList.clear();

                            Log.e("response", responseMarket);
                            JSONObject jsonObj = new JSONObject(responseMarket);

                            // Getting JSON Array node
                            MarketList = jsonObj.getJSONArray("market_list");

                            for (int i = 0; i < MarketList.length(); i++) {
                                JSONObject c = MarketList.getJSONObject(i);

                                JSONObject obj = c.getJSONObject("Market");
                                String id = obj.getString("id");
                                String name = obj.getString("name");
                                String thana_id = obj.getString("thana_id");
                                String updated_at = obj.getString("updated_at");
                                String action = obj.getString("action");
                                String address = obj.getString("address");
                                String isDeactivated = obj.getString("is_active");
                                String location_type = obj.getString("location_type");
                                String territory_id = obj.getString("territory_id");


                                String is_deactivated = "";
                                if (isDeactivated.equalsIgnoreCase("1"))
                                    is_deactivated = "0";
                                else
                                    is_deactivated = "1";


                                HashMap<String, String> map = new HashMap<String, String>();
                                map.put("so_id", getPreference("SO"));
                                map.put("thana_id", thana_id);
                                map.put("location_type_id", location_type);
                                map.put("territory_id", territory_id);
                                map.put("market_name", name);
                                map.put("address", address);
                                map.put("isDeactivated", is_deactivated);
                                map.put("market_id", id);
                                map.put("isPushed", "1");
                                map.put("updated_at", updated_at);

                                if (action.equalsIgnoreCase("1") && !db.checkDuplicate("markets", "market_id", id))
                                    db.InsertTable(map, "markets");
                                else
                                    db.UpdateTable(map, "markets", "market_id", id);


                                ackList.add(id);

                            }

                            if (ackList.size() >= 1)
                                new AckJson("callback_market_list", ackList).execute();

                        } else {
                            Log.e("ServiceHandler", "Couldn't get any data from the url");
                        }
                    } catch (Exception e) {/*Toast.makeText(getApplicationContext(), Constants.SERVER_MESSAGE, 1000).show();*/}
                }
            });

            new AsyncProduct_History_Table().execute();

        }

    }

    class AsyncProduct_History_Table extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {

            loadingName.setText("Product History Loading.......");
            Log.e("prdouct_history", "product history");

        }

        @Override
        protected String doInBackground(String... args) {

            RESPONSE = "";
            try {
                String url = URL.PRODUCT_HISTORY_Table;

                RESPONSE = JsonParse.makeServiceCall(url);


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

                        if (RESPONSE != null) {

                            db.deleteAllRow("product_history");

                            Log.e("responseHistoryProduct", RESPONSE);
                            JSONObject jsonObj = new JSONObject(RESPONSE);

                            // Getting JSON Array node
                            ProductHistoryList = jsonObj.getJSONArray("list");

                            for (int i = 0; i < ProductHistoryList.length(); i++) {
                                JSONObject c = ProductHistoryList.getJSONObject(i);

                                //JSONObject obj = c.getJSONObject("OutletCategory");
                                String is_bonus = c.getString("is_bonus");
                                String start_date = c.getString("start_date");
                                String end_date = c.getString("end_date");
                                String product_id = c.getString("product_id");
                                String combination_id = c.getString("combination_id");

                                Log.e("productid", product_id);
                                HashMap<String, String> map = new HashMap<String, String>();
                                map.put("is_bonus", is_bonus);
                                map.put("start_date", start_date);
                                map.put("end_date", end_date);
                                map.put("product_id", product_id);
                                map.put("combination_id", combination_id);

                                db.InsertTable(map, "product_history");

                            }
                        } else {
                            Log.e("ServiceHandler", "Couldn't get any data from the url");
                        }
                    } catch (Exception e) {/*Toast.makeText(getApplicationContext(), Constants.SERVER_MESSAGE, 1000).show();*/}

                }
            });

            new AsyncOutlet_Categories_Table().execute();

        }

    }


    String Outlet_Categories_updated_at;

    class AsyncOutlet_Categories_Table extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {

            loadingName.setText("Outlet Category Loading.......");
        }

        @Override
        protected String doInBackground(String... args) {

            try {
                String url = URL.Outlet_Categories_Table_URL;

                String requestJson = "";
                Outlet_Categories_updated_at = db.GetUpdatedDate("outlet_categories", "updated_at");
                Log.e("", "  Outlet_Categories_updated_at :  " + Outlet_Categories_updated_at);
                if (Outlet_Categories_updated_at.equals("")) {
                    Outlet_Categories_updated_at = "2016-11-01";
                    requestJson = Json_Value.Outlet_Categories_Json(Outlet_Categories_updated_at, "1", MAC_Number, getPreference("SO"));
                    responseOutletCategory = JsonParse.makeServiceCall(url, requestJson);
                } else {
                    requestJson = Json_Value.Outlet_Categories_Json(Outlet_Categories_updated_at, "0", MAC_Number, getPreference("SO"));
                    responseOutletCategory = JsonParse.makeServiceCall(url, requestJson);
                }

                Log.e("OC: requestJson", requestJson);
                Log.e("responseOutletCategory", responseOutletCategory);

            } catch (Exception e) {

            }

            return null;
        }

        @Override
        protected void onPostExecute(String file_url) {

            runOnUiThread(() -> {


                try {

                    if (responseOutletCategory != null) {

                        Log.e("responseOutletCategory ", responseOutletCategory);
                        JSONObject jsonObj = new JSONObject(responseOutletCategory);

                        // Getting JSON Array node
                        OutletCategoryList = jsonObj.getJSONArray("outlet_category_list");

                        for (int i = 0; i < OutletCategoryList.length(); i++) {
                            JSONObject c = OutletCategoryList.getJSONObject(i);

                            JSONObject obj = c.getJSONObject("OutletCategory");
                            String id = obj.getString("id");
                            String name = obj.getString("category_name");
                            String updated_at = obj.getString("updated_at");
                            String action = obj.getString("action");

                            Log.e("action", action);

                            HashMap<String, String> map = new HashMap<String, String>();
                            map.put("outlet_category_id", id);
                            map.put("outlet_category_name", name);
                            map.put("updated_at", updated_at);


                            if (action.equalsIgnoreCase("1") && !db.checkDuplicate("outlet_categories", "outlet_category_id", id))
                                db.InsertTable(map, "outlet_categories");
                            else
                                db.UpdateTable(map, "outlet_categories", "outlet_category_id", id);

                        }
                    } else {
                        Log.e("ServiceHandler", "Couldn't get any data from the url");
                    }
                } catch (Exception e) {/*Toast.makeText(getApplicationContext(), Constants.SERVER_MESSAGE, 1000).show();*/}


//
            });


            Outlet_Categories_updated_at = db.GetUpdatedDate("outlet_categories", "updated_at");
            if (Outlet_Categories_updated_at.equals("")) {
                progressBar1.setVisibility(View.GONE);
                loadingName.setText("Data is not available in Outlet Categories Table");
            } else
                new AsyncOutlet_Table().execute();

        }

    }

    String Outlet_Update = "";

    class AsyncOutlet_Table extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            loadingName.setText("Outlet Loading.......");
        }

        @Override
        protected String doInBackground(String... args) {
            try {

                if (getPreference("OUTLET_PULL").equalsIgnoreCase("NO PREFERENCE")) {
                    String url = URL.Outlet_Table_URL;
                    String requestJson = db.MultiTerritoryId("1", "2016-11-01", db.SingleTerritoryId("1"), getPreference("SO"), "2", MAC_Number);
                    Log.e("requestJson_outlet", "requestJson outlet " + requestJson);
                    responseOutlet = JsonParse.makeServiceCall(url, requestJson);
                    Log.e("OUTLET_RESPONSE:", "OUTLET_RESPONSE " + responseOutlet);
                }


            } catch (Exception e) {
                e.printStackTrace();
            }

            try {

                if (responseOutlet != null) {
                    ackList.clear();
                    Log.e("responseOutlet ", "responseOutlet " + responseOutlet);
                    JSONObject jsonObj = new JSONObject(responseOutlet);

                    // Getting JSON Array node
                    OutletList = jsonObj.getJSONArray("outlet_list");

                    for (int i = 0; i < OutletList.length(); i++) {
                        JSONObject c = OutletList.getJSONObject(i);

                        JSONObject obj = c.getJSONObject("Outlet");
                        String id = obj.getString("id");
                        String code = obj.getString("code");
                        String name = obj.getString("name");
                        String category_id = obj.getString("category_id");
                        String is_pharma_type = obj.getString("is_pharma_type");
                        String in_charge = obj.getString("in_charge");
                        String owner_name = obj.getString("ownar_name");
                        String address = obj.getString("address");
                        String mobile = obj.getString("mobile");
                        String is_ngo = obj.getString("is_ngo");
                        String updated_at = obj.getString("updated_at");
                        String market_id = obj.getString("market_id");
                        String thana_id = obj.getString("thana_id");
                        String territory_id = obj.getString("territory_id");
                        String instituteID = obj.getString("institute_id");
                        String project_id = obj.getString("project_id");
                        String latitude = obj.getString("latitude");
                        String longitude = obj.getString("longitude");
                        String isDeactivated = obj.getString("is_active");//
                        String action = obj.getString("action");
                        String bonus_type_id2 = obj.getString("bonus_type_id");
                        String is_within_group = obj.getString("is_within_group");

                        String bonus_type_id = "";

                        if (bonus_type_id2.equalsIgnoreCase("null"))
                            bonus_type_id = "0";
                        else if (bonus_type_id2.trim().equalsIgnoreCase(""))
                            bonus_type_id = "0";
                        else
                            bonus_type_id = bonus_type_id2;

                        String is_deactivated = "";
                        if (isDeactivated.equalsIgnoreCase("1"))
                            is_deactivated = "0";
                        else
                            is_deactivated = "1";


                        HashMap<String, String> map = new HashMap<String, String>();
                        map.put("outlet_id", id);
                        map.put("so_id", getPreference("SO"));
                        map.put("territory_id", territory_id);
                        map.put("thana_id", thana_id);
                        map.put("market_id", market_id);
                        map.put("outlet_category_id", category_id);
                        map.put("ngo_ins_id", instituteID);
                        map.put("project_id", project_id);
                        map.put("outlet_name", name);
                        map.put("incharge_name", in_charge);
                        map.put("owner_name", owner_name);
                        map.put("mobile", mobile);
                        map.put("address", address);
                        map.put("outlet_code", code);
                        map.put("pharma_type", is_pharma_type);
                        map.put("latitude", latitude);
                        map.put("langitude", longitude);
                        map.put("isNgo", is_ngo);
                        map.put("isPushed", "1");
                        map.put("isDeactivated", is_deactivated);
                        map.put("bonus_party_type", bonus_type_id);
                        map.put("isUpdated", "0");
                        map.put("is_within_group", is_within_group);
                        map.put("updated_at", updated_at);

                        if (action.equalsIgnoreCase("1") && !db.checkDuplicate("outlets", "outlet_id", id))
                            db.InsertTable(map, "outlets");
                        else
                            db.UpdateTable(map, "outlets", "outlet_id", id);
                        ackList.add(id);
                    }

                    if (ackList.size() >= 1)
                        new AckJson("callback_outlet_list", ackList).execute();

                    savePreference("OUTLET_PULL", "1");
                } else {
                    Log.e("ServiceHandler_outlets", "Couldn't get any data from the url");
                }
            } catch (Exception e) {/*Toast.makeText(getApplicationContext(), Constants.SERVER_MESSAGE, 1000).show();*/
                e.printStackTrace();
                Log.e("ServiceHandlerOutlets", e.getMessage());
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

            new AsyncProduct_Categories_Table().execute();

        }

    }

    String product_categories_update;

    class AsyncProduct_Categories_Table extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();

            loadingName.setText("Product Category Loading.......");
        }

        @Override
        protected String doInBackground(String... args) {

            try {
                String url = URL.Product_Categories_Table_URL;

                String requestJson = "";

                product_categories_update = db.GetUpdatedDate("product_categories", "updated_at");
                Log.e("", " product_categories_update :" + product_categories_update);
                if (product_categories_update.equals("")) {
                    product_categories_update = "2016-11-01";
                    requestJson = Json_Value.Product_Categories_Json(product_categories_update, "1", MAC_Number, getPreference("SO"));
                    responseProductCategories = JsonParse.makeServiceCall(url, requestJson);
                } else {
                    requestJson = Json_Value.Product_Categories_Json(product_categories_update, "0", MAC_Number, getPreference("SO"));
                    responseProductCategories = JsonParse.makeServiceCall(url, requestJson);
                }

                Log.e("ProductCategory Json", requestJson + responseProductCategories);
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

                        if (responseProductCategories != null) {

                            Log.e("ProductCategories ", responseProductCategories);
                            JSONObject jsonObj = new JSONObject(responseProductCategories);

                            // Getting JSON Array node
                            ProductCategoriesList = jsonObj.getJSONArray("product_categories");

                            for (int i = 0; i < ProductCategoriesList.length(); i++) {
                                JSONObject c = ProductCategoriesList.getJSONObject(i);

                                JSONObject obj = c.getJSONObject("ProductCategory");

                                String id = obj.getString("id");
                                String name = obj.getString("name");
                                String updated_at = obj.getString("updated_at");
                                String action = obj.getString("action");

                                Log.e("action", action);

                                HashMap<String, String> map = new HashMap<String, String>();
                                map.put("so_id", getPreference("SO"));
                                map.put("category_id", id);
                                map.put("category_name", name);
                                map.put("updated_at", updated_at);

                                if (action.equalsIgnoreCase("1") && !db.checkDuplicate("product_categories", "category_id", id))
                                    db.InsertTable(map, "product_categories");
                                else
                                    db.UpdateTable(map, "product_categories", "category_id", id);
                            }
                        } else {
                            Log.e("ServiceHandler", "Couldn't get any data from the url");
                        }
                    } catch (Exception e) {/*Toast.makeText(getApplicationContext(), Constants.SERVER_MESSAGE, 1000).show();*/}

                }
            });

            product_categories_update = db.GetUpdatedDate("product_categories", "updated_at");

            if (product_categories_update.equals("")) {
                progressBar1.setVisibility(View.GONE);
                loadingName.setText("Data is not available in Product Categories Table");
            } else
                new AsyncProduct_Type_Table().execute();
            //new AsyncProduct_Table().execute();
        }

    }

    String product_type_update;

    class AsyncProduct_Type_Table extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();

            loadingName.setText("Product Type Loading.......");
        }

        @Override
        protected String doInBackground(String... args) {

            try {
                String url = URL.Product_Type_Table_URL;

                product_type_update = db.GetUpdatedDate("product_types", "updated_at");
                if (product_type_update.equals("")) {
                    product_type_update = "2016-11-01";
                    String MyJson = Json_Value.product_types_Json(product_type_update, "1", MAC_Number, getPreference("SO"));
                    responseProductType = JsonParse.makeServiceCall(url, MyJson);
                } else {
                    String MyJson = Json_Value.product_types_Json(product_type_update, "0", MAC_Number, getPreference("SO"));
                    responseProductType = JsonParse.makeServiceCall(url, MyJson);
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

                    Log.e("responseProductType ", "....................." + responseProductType);

                    try {

                        if (responseProductType != null) {

                            Log.e("responseProductType ", responseProductType);
                            JSONObject jsonObj = new JSONObject(responseProductType);

                            // Getting JSON Array node
                            ProductTypeList = jsonObj.getJSONArray("product_types");

                            for (int i = 0; i < ProductTypeList.length(); i++) {
                                JSONObject c = ProductTypeList.getJSONObject(i);

                                JSONObject obj = c.getJSONObject("ProductType");
                                String id = obj.getString("id");
                                String name = obj.getString("name");
                                String updated_at = obj.getString("updated_at");
                                String action = obj.getString("action");

                                HashMap<String, String> map = new HashMap<String, String>();
                                map.put("so_id", getPreference("SO"));
                                map.put("product_type_id", id);
                                map.put("product_type_name", name);
                                map.put("updated_at", updated_at);

                                if (action.equalsIgnoreCase("1") && !db.checkDuplicate("product_types", "product_type_id", id))
                                    db.InsertTable(map, "product_types");
                                else
                                    db.UpdateTable(map, "product_types", "product_type_id", id);
                            }
                        } else {
                            Log.e("ServiceHandler", "Couldn't get any data from the url");
                        }
                    } catch (Exception e) {/*Toast.makeText(getApplicationContext(), Constants.SERVER_MESSAGE, 1000).show();*/}

                }
            });
            product_type_update = db.GetUpdatedDate("product_types", "updated_at");
            if (product_type_update.equals("")) {
                progressBar1.setVisibility(View.GONE);
                loadingName.setText("Data is not available in Product Type Table");
            } else
                new AsyncProduct_Table().execute();

        }

    }

    String Product_update;

    class AsyncProduct_Table extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            loadingName.setText("Product Loading.......");
        }

        @Override
        protected String doInBackground(String... args) {

            try {
                String url = URL.Product_Table;


                Product_update = db.GetUpdatedDate("products", "updated_at");

                if (Product_update.equals("")) {
                    Product_update = "2016-11-01";
                    String MyJson = Json_Value.products_Json(Product_update, getPreference("SO"), "1", MAC_Number);
                    Log.d("myjson", MyJson);
                    responseProduct = JsonParse.makeServiceCall(url, MyJson);
                } else {
                    String MyJson = Json_Value.products_Json(Product_update, getPreference("SO"), "0", MAC_Number);
                    Log.d("myjson", MyJson);
                    responseProduct = JsonParse.makeServiceCall(url, MyJson);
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

                    try {

                        if (responseProduct != null) {

                            Log.e("responseProduct ", responseProduct);
                            JSONObject jsonObj = new JSONObject(responseProduct);

                            // Getting JSON Array node
                            ProductList = jsonObj.getJSONArray("products");

                            for (int i = 0; i < ProductList.length(); i++) {
                                JSONObject c = ProductList.getJSONObject(i);

                                JSONObject obj = c.getJSONObject("Product");
                                String id = obj.getString("id");
                                String name = obj.getString("name");
                                String product_code = obj.getString("product_code");
                                String product_category_id = obj.getString("product_category_id");
                                String product_type_id = obj.getString("product_type_id");
                                String updated_at = obj.getString("updated_at");
                                String is_pharma = obj.getString("is_pharma");
                                String order = obj.getString("order");
                                String action = obj.getString("action");
                                String price_open_start = obj.getString("price_open_start");
                                String price_open_end = obj.getString("price_open_end");
                                String price_bonus_start = obj.getString("price_bonus_start");
                                String price_bonus_end = obj.getString("price_bonus_end");
                                String is_injectable = obj.getString("is_injectable");
                                String qty_in_base = obj.getString("qty_in_base");

                                String sale_unit_id = obj.getString("sales_measurement_unit_id");// Added 21 April 2021
                                String base_unit_id = obj.getString("base_measurement_unit_id");// Added 21 April 2021
                                String product_display_name = obj.getString("product_display_name");// Added 21 April 2021
                                String isSD = obj.optString("is_sd");// Added 11-02-2024
                                String is_active = obj.optString("is_active");// Added 08-07-2025

                                if (name.equals("SOMA-JECT")) {
                                    Log.d("isinjectable", is_injectable + "productname" + name);
                                }

                                HashMap<String, String> map = new HashMap<String, String>();
                                map.put("so_id", getPreference("SO"));
                                map.put("product_id", id);
                                map.put("product_name", name);
                                map.put("quantity", "");
                                map.put("product_category_id", product_category_id);
                                map.put("product_type_id", product_type_id);
                                map.put("updated_at", updated_at);
                                map.put("product_order", order);
                                map.put("price_open_start", price_open_start);
                                map.put("price_open_end", price_open_end);
                                map.put("price_bonus_start", price_bonus_start);
                                map.put("price_bonus_end", price_bonus_end);
                                map.put("is_injectable", is_injectable);
                                map.put("qty_in_base", qty_in_base);
                                map.put("product_display_name", product_display_name);
                                map.put("is_sd", isSD);
                                map.put("is_active", is_active);
                                map.put("is_useable", "0");
                                if (obj.has("is_virtual")){
                                    String is_virtual = obj.getString("is_virtual");
                                    map.put("is_virtual", is_virtual);
                                }

                                if (obj.has("parent_id")){
                                    String parent_id = obj.getString("parent_id");
                                    map.put("parent_id", parent_id);
                                }
                                map.put("sale_unit_id", sale_unit_id);// Added 21 April 2021
                                map.put("base_unit_id", base_unit_id);// Added 21 April 2021
                                //map.put("is_injectable", "0");

                                if (action.equalsIgnoreCase("1") && !db.checkDuplicate("products", "product_id", id))
                                    db.InsertTable(map, "products");
                                else
                                    db.UpdateTable(map, "products", "product_id", id);

                            }
                        } else {
                            Log.e("ServiceHandler", "Couldn't get any data from the url");
                        }
                    } catch (Exception e) {/*Toast.makeText(getApplicationContext(), Constants.SERVER_MESSAGE, 1000).show();*/}
                }
            });
            Product_update = db.GetUpdatedDate("products", "updated_at");
            if (Product_update.equals("")) {
                progressBar1.setVisibility(View.GONE);
                loadingName.setText("Data is not available in Product Data Table");
            } else
                new AsyncProduct_group_Table().execute();
        }

    }

    class AsyncProduct_group_Table extends AsyncTask<String, String, String> {

        String Product_group;
        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            loadingName.setText("Product Group Loading.......");
        }

        @Override
        protected String doInBackground(String... args) {

            try {
                String url = URL.Product_Group;

                String requestJson = "";

                requestJson = db.MultiTerritoryId("1", Thana_updated_at, getPreference("Child_Territory_Id"), getPreference("SO"), "2", MAC_Number);
                requestJson= new JSONObject(requestJson).put("group_id",new JSONArray(getPreference("product_group"))).toString();
                Product_group = JsonParse.makeServiceCall(url, requestJson);


//				String requestJson = db.MultiTerritoryId("1","2016-11-01",db.SingleTerritoryId("1"),getPreference("SO"),"2");
//				responseThana = JsonParse.makeServiceCall(url, requestJson);
                Log.e("Product_group_requestJson", requestJson);
                Log.e("Product_group_url", url);
                Log.e("Product_group_RESPONSE JSON", Product_group);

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

                        if (Product_group != null) {
                            JSONArray group_array = new JSONObject(Product_group).getJSONArray("product_group_list");
                            for (int i = 0 ; i<group_array.length() ; i++){
                                HashMap<String, String> map = new HashMap<String, String>();
                                map.put("is_useable", "1");
                                db.UpdateTable(map, "products", "product_id", group_array.getInt(i)+"");
                            }


                        } else {
                            Log.e("ServiceHandler", "Couldn't get any thana data from the url");
                        }
                    } catch (Exception e) {/*Toast.makeText(getApplicationContext(), Constants.SERVER_MESSAGE, 1000).show();*/}
                }
            });


//			pDialog.dismiss();

                new AsyncMeasurement_Unit_able().execute();
            //new AsyncMarket_Table().execute();

        }

    }

    //...........................
    String Measurement_update;

    class AsyncMeasurement_Unit_able extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            loadingName.setText("Measurement Unit Loading.......");
        }

        @Override
        protected String doInBackground(String... args) {
            String MyJson = " ";
            try {
                String url = URL.Measurement_Unit_Table;

                Measurement_update = db.GetUpdatedDate("unit", "updated_at");
                if (Measurement_update.equals("")) {
                    Measurement_update = "2016-11-01";
                    MyJson = Json_Value.measurement_unit_Json(Measurement_update, "1", MAC_Number, getPreference("SO"));
                    responseMeasurementUnit = JsonParse.makeServiceCall(url, MyJson);
                } else {
                    MyJson = Json_Value.measurement_unit_Json(Measurement_update, "0", MAC_Number, getPreference("SO"));
                    responseMeasurementUnit = JsonParse.makeServiceCall(url, MyJson);
                }
            } catch (Exception e) {
            }

            Log.e("tag", MyJson);

            return null;
        }

        @Override
        protected void onPostExecute(String file_url) {

            runOnUiThread(new Runnable() {
                @Override
                public void run() {

                    try {

                        if (responseMeasurementUnit != null) {

                            Log.e("MeasurementUnit ", responseMeasurementUnit);
                            JSONObject jsonObj = new JSONObject(responseMeasurementUnit);

                            MeasurementUnitList = jsonObj.getJSONArray("measurement_units");

                            for (int i = 0; i < MeasurementUnitList.length(); i++) {
                                JSONObject c = MeasurementUnitList.getJSONObject(i);
                                JSONObject obj = c.getJSONObject("MeasurementUnit");
                                String id = obj.getString("id");
                                String name = obj.getString("name").replaceAll("and", "&");
                                String updated_at = obj.getString("updated_at");
                                String action = obj.getString("action");

                                HashMap<String, String> map = new HashMap<String, String>();
                                map.put("so_id", getPreference("SO"));
                                map.put("unit_id", id);
                                map.put("unit_name", name);
                                map.put("updated_at", updated_at);


                                if (action.equalsIgnoreCase("1") && !db.checkDuplicate("unit", "unit_id", id))
                                    db.InsertTable(map, "unit");
                                else
                                    db.UpdateTable(map, "unit", "unit_id", id);

                            }

                        } else {
                            Log.e("ServiceHandler", "Couldn't get any data from the url");
                        }
                    } catch (Exception e) {/*Toast.makeText(getApplicationContext(), Constants.SERVER_MESSAGE, 1000).show();*/}
                }
            });
            Measurement_update = db.GetUpdatedDate("unit", "updated_at");
            if (Measurement_update.equals("")) {
                progressBar1.setVisibility(View.GONE);
                loadingName.setText("Data is not available in Unit Table");
            } else
                new AsyncMeasurement_Unit_Details().execute();
        }

    }


    class AsyncMeasurement_Unit_Details extends AsyncTask<String, String, String> {

        String responseMeasurementUnit_details;

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            loadingName.setText("Unit Details Loading.......");
            db.rawQuery("delete from unit_details");
        }

        @Override
        protected String doInBackground(String... args) {
            String MyJson = " ";
            try {
                String url = URL.Measurement_Unit__Details_Table;


                MyJson = Json_Value.Bonus_policy(getPreference("Territory_Id"), getPreference("SO"), MAC_Number);
                responseMeasurementUnit_details = JsonParse.makeServiceCall(url, MyJson);

            } catch (Exception e) {

            }

            Log.e("tag_unit_details", MyJson + " " + responseMeasurementUnit_details);

            return null;
        }

        @Override
        protected void onPostExecute(String file_url) {

            runOnUiThread(new Runnable() {
                @Override
                public void run() {

                    try {

                        if (responseMeasurementUnit_details != null) {

                            Log.e("MeasurementUnit ", responseMeasurementUnit_details);
                            JSONObject jsonObj = new JSONObject(responseMeasurementUnit_details);

                            // Getting JSON Array node
                            JSONArray MeasurementUnitList = jsonObj.getJSONArray("unit_info");

                            for (int i = 0; i < MeasurementUnitList.length(); i++) {
                                JSONObject c = MeasurementUnitList.getJSONObject(i);
                                JSONObject obj = c.getJSONObject("ProductMeasurement");
                                String name = c.getJSONObject("MeasurementUnit").getString("name").replaceAll("and", "&");
                                String updated_at = obj.getString("updated_at");
                                String measurement_unit_id = obj.getString("measurement_unit_id");
                                String product_id = obj.getString("product_id");
                                String qty_in_base = obj.getString("qty_in_base");

                                String action = obj.getString("action");

                                HashMap<String, String> map = new HashMap<String, String>();
                                map.put("measurement_unit_id", measurement_unit_id);
                                map.put("product_id", product_id);
                                map.put("unit_name", name);
                                map.put("qty_in_base", qty_in_base);
                                map.put("updated_at", updated_at);

                                db.InsertTable(map, "unit_details");

                            }
                        } else {
                            Log.e("ServiceHandler", "Couldn't get any data from the url");
                        }
                    } catch (Exception e) {
                        Log.e("jsonexpud", e.getMessage());
                    }
                }
            });
            Measurement_update = db.GetUpdatedDate("unit", "updated_at");
            if (Measurement_update.equals("")) {
                progressBar1.setVisibility(View.GONE);
                loadingName.setText("Data is not available in Unit Table");
            } else
                new AsyncReceiveProduct_Table().execute();
        }

    }

    String ReceiveProduct_update;
    String ReceiveProductView_ID = "";
    String ChallanSize = "";
    String is_it_update = "NO";

    class AsyncReceiveProduct_Table extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            loadingName.setText("Challan Received Loading.......");
        }


        @Override
        protected String doInBackground(String... args) {

            try {
                String url = URL.Received_Product_Table;

                ReceiveProduct_update = db.GetUpdatedDate("challan", "updated_at");
                if (ReceiveProduct_update.equals("")) {
                    ReceiveProduct_update = "2016-11-01";
                    String MyJson = Json_Value.received_products_Json(getPreference("Store_Id"), ReceiveProduct_update, getPreference("SO"), "1", MAC_Number);
                    Log.d("storeid", getPreference("Store_Id"));
                    responseReceiveProduct = JsonParse.makeServiceCall(url, MyJson);
                } else {
                    String MyJson = Json_Value.received_products_Json(getPreference("Store_Id"), ReceiveProduct_update, getPreference("SO"), "0", MAC_Number);
                    Log.d("storeid", getPreference("Store_Id"));
                    responseReceiveProduct = JsonParse.makeServiceCall(url, MyJson);
                }

                Log.e("CHALLAN :ReceiveProduct", responseReceiveProduct);

            } catch (Exception e) {
            }

            return null;
        }

        @Override
        protected void onPostExecute(String file_url) {

            runOnUiThread(new Runnable() {
                @Override
                public void run() {

                    char p = '"';
                    String measurementUnitName = "";
                    String ProductName = "";
                    String ChallanDetails = "";
                    String challan_no = "";
                    try {

                        if (responseReceiveProduct != null) {
                            ackList.clear();

                            Log.e("responseReceiveProduct ", responseReceiveProduct);
                            JSONObject jsonObj = new JSONObject(responseReceiveProduct);

                            // Getting JSON Array node
                            ReceiveProductList = jsonObj.getJSONArray("challans");

                            ChallanSize = "" + ReceiveProductList.length();
                            Log.e("CHALAN SIZE:", "" + ReceiveProductList.length());

                            for (int i = 0; i < ReceiveProductList.length(); i++) {
                                JSONObject c = ReceiveProductList.getJSONObject(i);
                                String id = c.getString("id");
                                challan_no = c.getString("challan_no");
                                String challan_date = c.getString("challan_date");
                                String received_date = c.getString("received_date");
                                String updated_at = c.getString("updated_at");
                                String action = c.getString("action");


                                HashMap<String, String> map = new HashMap<String, String>();
                                map.put("so_id", getPreference("SO"));
                                map.put("chalan_id", id);
                                map.put("chalan_no", challan_no);
                                map.put("chalan_date", challan_date);
                                map.put("received_date", received_date);
                                map.put("updated_at", updated_at);


                                if (!received_date.equalsIgnoreCase("null")) {
                                    map.put("isAck", "1");
                                    map.put("status", "1");
                                    map.put("isProccesed", "1");
                                } else {
                                    map.put("isAck", "0");
                                    map.put("status", "0");
                                    map.put("isProccesed", "0");
                                }


                                ackList.add(id);

                                if (action.equalsIgnoreCase("1") && !db.checkDuplicate("challan", "chalan_id", id)) {
                                    db.InsertTable(map, "challan");
                                    is_it_update = "NO";

                                } else {
                                    map.remove("status");
                                    map.remove("isProccesed");
                                    map.remove("isAck");
                                    map.remove("received_date");
                                    db.UpdateTable(map, "challan", "chalan_id", id);
                                    is_it_update = "YES";
                                }


                                if (is_it_update.equalsIgnoreCase("YES")) {
//									db.delete_table_with_id("challan_details", "chalan_id", id);
                                }
                                Log.e(challan_no, "INSERTED");

                                JSONArray obj2 = c.getJSONArray("ChallanDetail");
                                Log.e("LENGTH ChallanDetails", "" + obj2.length());
                                for (int j = 0; j < obj2.length(); j++) {

                                    JSONObject s = obj2.getJSONObject(j);
                                    String challan_id = s.getString("challan_id");
                                    String product_id = s.getString("product_id");
                                    String measurement_unit_id = s.getString("measurement_unit_id");
                                    String challan_qty = s.getString("challan_qty");
                                    String received_qty = s.getString("received_qty");
                                    String batch_no = s.getString("batch_no");
                                    String expire_date = s.getString("expire_date");
                                    String inventory_status_id = s.getString("inventory_status_id");

                                    Log.e("challan_id: ", challan_id);
                                    Log.e("product_id: ", product_id);
                                    Log.e("measurement_unit_id: ", measurement_unit_id);
                                    Log.e("challan_qty: ", challan_qty);
                                    Log.e("batch_no: ", batch_no);
                                    Log.e("expire_date: ", expire_date);
                                    Log.e("inventory_status_id:", inventory_status_id);


                                    Cursor c2 = db.rawQuery("SELECT * FROM unit where unit_id=" + "'" + measurement_unit_id + "'");
                                    if (c2 != null) {
                                        if (c2.moveToFirst()) {
                                            do {
                                                measurementUnitName = c2.getString(c2.getColumnIndex("unit_name"));

                                            } while (c2.moveToNext());
                                        }
                                    }

                                    Cursor c3 = db.rawQuery("SELECT * FROM products where product_id=" + "'" + product_id + "'" + " LIMIT 1");

                                    Log.e("COUNT COUNT COUNT:", "" + c3.getCount());
                                    if (c3 != null) {
                                        if (c3.moveToFirst()) {
                                            do {
                                                ProductName = c3.getString(c3.getColumnIndex("product_name"));
                                            } while (c3.moveToNext());
                                        }
                                    }

                                    if (expire_date.trim().equals("") || expire_date.equalsIgnoreCase("null") || expire_date.equals(" "))
                                        ExpireDate = "null";
                                    else
                                        ExpireDate = expire_date;


                                    Log.e("ExpireDate: ", ExpireDate);


                                    HashMap<String, String> map_details = new HashMap<String, String>();
                                    map_details.put("so_id", getPreference("SO"));
                                    map_details.put("chalan_id", challan_id);
                                    map_details.put("chalan_no", challan_no);
                                    map_details.put("product_id", product_id);
                                    map_details.put("quantity", challan_qty);
                                    map_details.put("received_quantity", received_qty);
                                    map_details.put("unit", measurement_unit_id);
                                    map_details.put("batch_no", batch_no);
                                    map_details.put("expire_date", ExpireDate);
                                    map_details.put("current_inventory_id", inventory_status_id);
                                    map_details.put("updated_at", updated_at);

                                    // If exists then its been deleted above before this part. So, Insert Only.
//                                    db.InsertTable(map_details, "challan_details");
                                    if (is_it_update.equalsIgnoreCase("YES")) {
                                        //db.delete_table_with_id("challan_details", "chalan_id", id);
                                        Log.e("--------------", "----------if condition----------");
                                    } else {

                                        Log.e("--------------", "----------else condition----------");
                                        // If exists then its been deleted above before this part. So, Insert Only.
                                        db.InsertTable(map_details, "challan_details");

                                    }


                                }


                            }

                            //new AckJson("", ackList).execute();


                        } else {
                            Log.e("ServiceHandler", "Couldn't get any data from the url");
                        }
                    } catch (Exception e) {/*Toast.makeText(getApplicationContext(), Constants.SERVER_MESSAGE, 1000).show();*/}
                }
            });


            if (db.GetUpdatedDate("so_stocks", "updated_at").equalsIgnoreCase(""))
                new WebMemoPull().execute();
            else
                new AsyncNGO_Institutes_Table().execute();

        }

    }


    String ngo_ins_update;

    class AsyncNGO_Institutes_Table extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            loadingName.setText("NGO Institute Loading.......");
        }

        @Override
        protected String doInBackground(String... args) {

            try {
                String url = URL.NGO_Institutes_Table;


                ngo_ins_update = db.GetUpdatedDate("ngo", "updated_at");
                if (ngo_ins_update.equals("")) {
                    ngo_ins_update = "2016-11-01";
                    String MyJson = Json_Value.ngo_institutes_Json(getPreference("Office_Id"), ngo_ins_update, "1", MAC_Number, getPreference("SO"));
                    Log.e("MyJson Jahid: ", MyJson);
                    responseNGOInstitutes = JsonParse.makeServiceCall(url, MyJson);
                } else {
                    String MyJson = Json_Value.ngo_institutes_Json(getPreference("Office_Id"), ngo_ins_update, "0", MAC_Number, getPreference("SO"));
                    Log.e("MyJson Jahid: ", MyJson);
                    responseNGOInstitutes = JsonParse.makeServiceCall(url, MyJson);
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

                        if (responseNGOInstitutes != null) {

                            Log.e("responseNGOInstitutes ", responseNGOInstitutes);
                            JSONObject jsonObj = new JSONObject(responseNGOInstitutes);

                            // Getting JSON Array node
                            NGOInstitutesList = jsonObj.getJSONArray("institutes");

                            Log.e("JsonLengthForNGo", NGOInstitutesList.length() + "");

                            for (int i = 0; i < NGOInstitutesList.length(); i++) {
                                JSONObject c = NGOInstitutesList.getJSONObject(i);

                                JSONObject obj = c.getJSONObject("Institute");
                                String id = obj.getString("id");
                                String name = obj.getString("name").replaceAll("and", "&");
                                String updated_at = obj.getString("updated_at");
                                String action = obj.getString("action");

                                HashMap<String, String> map = new HashMap<String, String>();
                                map.put("ngo_id", id);
                                map.put("ngo_name", name);
                                map.put("updated_at", updated_at);

                                if (action.equalsIgnoreCase("1") && !db.checkDuplicate("ngo", "ngo_id", id)) {

                                    if (!name.equalsIgnoreCase("Kedarpur Tea State"))
                                        db.InsertTable(map, "ngo");
                                } else
                                    db.UpdateTable(map, "ngo", "ngo_id", id);

                            }
                        } else {
                            Log.e("ServiceHandler", "Couldn't get any data from the url");
                        }
                    } catch (Exception e) {/*Toast.makeText(getApplicationContext(), Constants.SERVER_MESSAGE, 1000).show();*/}
                }
            });

            new AsyncWeeks_Table().execute();
        }

    }

    String Weeks_update;

    class AsyncWeeks_Table extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            loadingName.setText("Weeks Loading.......");
        }

        @Override
        protected String doInBackground(String... args) {

            try {
                String url = URL.Weeks_Table;

                Weeks_update = db.GetUpdatedDate("sales_weeks", "updated_at");
                if (Weeks_update.equals("")) {
                    Weeks_update = "2016-11-01";
                    String MyJson = Json_Value.common_Json(Weeks_update, "1", MAC_Number, getPreference("SO"));
                    responseWeeks = JsonParse.makeServiceCall(url, MyJson);
                } else {
                    String MyJson = Json_Value.common_Json(Weeks_update, "0", MAC_Number, getPreference("SO"));
                    responseWeeks = JsonParse.makeServiceCall(url, MyJson);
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

                    Log.e("responseWeeks: ", "........" + responseWeeks);

                    try {

                        if (responseWeeks != null) {

                            //Log.e("responseWeeks ", responseWeeks);
                            JSONObject jsonObj = new JSONObject(responseWeeks);

                            // Getting JSON Array node
                            WeeksList = jsonObj.getJSONArray("weeks");

                            for (int i = 0; i < WeeksList.length(); i++) {
                                JSONObject c = WeeksList.getJSONObject(i);

                                JSONObject obj = c.getJSONObject("Week");
                                String sales_week_id = obj.getString("id");
                                String week_name = obj.getString("week_name");
                                String updated_at = obj.getString("updated_at");

                                Log.e("sales_week_id: ", sales_week_id);
                                Log.e("week_name: ", week_name);
                                Log.e("updated_at: ", updated_at);


                                HashMap<String, String> map = new HashMap<String, String>();
                                map.put("sales_week_id", sales_week_id);
                                map.put("sales_week_name", week_name);
                                map.put("updated_at", updated_at);

                                Log.e("mapsales: ", map.toString());

                                if (!db.checkDuplicate("sales_weeks", "sales_week_id", sales_week_id))
                                    db.InsertTable(map, "sales_weeks");
                                else
                                    db.UpdateTable(map, "sales_weeks", "sales_week_id", sales_week_id);

                            }
                        } else {
                            Log.e("ServiceHandler", "Couldn't get any data from the url");
                        }
                    } catch (Exception e) {/*Toast.makeText(getApplicationContext(), Constants.SERVER_MESSAGE, 1000).show();*/}
                }
            });

            new AsyncBank_Branch_Table().execute();

        }

    }

    String Bank_Branch_update;

    class AsyncBank_Branch_Table extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();

            db.excQuery("delete from product_price_other_for_slabs_v2");
            db.excQuery("delete from special_group");
            db.excQuery("delete from special_group_details");
            db.excQuery("delete from product_combination_list");
            db.excQuery("delete from Product_combination_list_details_v2");
            db.excQuery("delete from product_combinations");

            loadingName.setText("Bank Loading.......");
        }

        @Override
        protected String doInBackground(String... args) {

            try {
                String url = URL.Bank_Branch_Table;

                product_combination_update = db.GetUpdatedDate("product_combinations", "updated_at");

                if (product_combination_update.equals("")) {
                    product_combination_update = "2016-11-01";
                }

                Bank_Branch_update = db.GetUpdatedDate("bank_banch", "updated_at");
                String MyJson ="";
                if (Bank_Branch_update.equals("")) {
                    Bank_Branch_update = "2016-11-01";
                    MyJson = Json_Value.bank_Json(Bank_Branch_update, "1", db.SingleTerritoryId("1"), MAC_Number, getPreference("SO"));
                    responseBank_Branch = JsonParse.makeServiceCall(url, MyJson);
                } else {
                     MyJson = Json_Value.bank_Json(Bank_Branch_update, "0", db.SingleTerritoryId("1"), MAC_Number, getPreference("SO"));
                    responseBank_Branch = JsonParse.makeServiceCall(url, MyJson);
                }

                Log.e("bank_branch_json ", MyJson+" url"+ url);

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

                        if (responseBank_Branch != null) {

                            Log.e("responseBank_Branch ", responseBank_Branch);
                            JSONObject jsonObj = new JSONObject(responseBank_Branch);

                            // Getting JSON Array node
                            Bank_BranchList = jsonObj.getJSONArray("BankBranch");

                            for (int i = 0; i < Bank_BranchList.length(); i++) {
                                JSONObject c = Bank_BranchList.getJSONObject(i);

                                JSONObject obj = c.getJSONObject("BankBranch");
                                String id = obj.getString("id");
                                String name = obj.getString("name").replaceAll("and", "&");
                                String updated_at = obj.getString("updated_at");
                                String action = obj.getString("action");


                                HashMap<String, String> map = new HashMap<String, String>();
                                map.put("soID", getPreference("SO"));
                                map.put("bank_banch_id", id);
                                map.put("bank_banch_name", name);
                                map.put("updated_at", updated_at);

                                if (action.equalsIgnoreCase("1") && !db.checkDuplicate("bank_banch", "bank_banch_id", id))
                                    db.InsertTable(map, "bank_banch");
                                else
                                    db.UpdateTable(map, "bank_banch", "bank_banch_id", id);


                            }
                        } else {
                            Log.e("ServiceHandler", "Couldn't get any data from the url");
                        }
                    } catch (Exception e) {/*Toast.makeText(getApplicationContext(), Constants.SERVER_MESSAGE, 1000).show();*/}
                }
            });

            JsonObject jsonObject = null;

            jsonObject = new JsonObject();
            jsonObject.addProperty("territory_id", db.SingleTerritoryId("1")); //33
            jsonObject.addProperty("last_update_date", product_combination_update);
            jsonObject.addProperty("all", "1");
            jsonObject.addProperty("mac", MAC_Number); //3bb9d8f6-5602-4542-8635-5e1860a93844
            jsonObject.addProperty("so_id", getPreference("SO"));// 123

            dataViewModel.getProductCombinationV2Data(jsonObject);

            dataViewModel.getProductCombinationListData(jsonObject);

            dataViewModel.getSpecialGroupData(jsonObject);

            //  new AsyncProduct_combination_Table().execute();

            new AsyncProduct_Bonus_policy().execute();

        }

    }


    //---------------------------------- Product_combination -----------------------------------------------

    String product_combination_update;

    class AsyncProduct_combination_Table extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            loadingName.setText("Product Combination Loading.......");
        }

        @Override
        protected String doInBackground(String... args) {

            try {
                String url = URL.product_combination_Table;


                product_combination_update = db.GetUpdatedDate("product_combinations", "updated_at");
                if (product_combination_update.equals("")) {
                    product_combination_update = "2016-11-01";
                    String MyJson = Json_Value.product_combination_Json(product_combination_update, getPreference("SO"), "1", MAC_Number);
                    Log.e("CombinationRequest:", MyJson);
                    response_product_combination = JsonParse.makeServiceCall(url, MyJson);
                } else {
                    String MyJson = Json_Value.product_combination_Json(product_combination_update, getPreference("SO"), "0", MAC_Number);

                    Log.e("CombinationRequest:", MyJson);
                    response_product_combination = JsonParse.makeServiceCall(url, MyJson);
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

                        if (response_product_combination != null) {

                            Log.e("product_combination ", response_product_combination);
                            JSONObject jsonObj = new JSONObject(response_product_combination);

                            // Getting JSON Array node
                            product_combination_List = jsonObj.getJSONArray("product_combination");

                            Log.e("CombinationTableCount:", "" + product_combination_List.length());

                            String insertStringCombinations = "";
                            for (int i = 0; i < product_combination_List.length(); i++) {
                                JSONObject c = product_combination_List.getJSONObject(i);

                                JSONObject obj = c.getJSONObject("ProductCombination");
                                String id = obj.getString("id");
                                String product_price_id = obj.getString("product_price_id");
                                String combination_id = obj.getString("combination_id");
                                String product_id = obj.getString("product_id");
                                String min_qty = obj.getString("min_qty");
                                String price = obj.getString("price");
                                String updated_at = obj.getString("updated_at");
                                String effective_date = obj.getString("effective_date");
                                String action = obj.getString("action");


                                Log.e("id", id);
                                Log.e("product_price_id", product_price_id);
                                Log.e("combination_id", combination_id);
                                Log.e("product_id", product_id);
                                Log.e("min_qty", min_qty);
                                Log.e("price", price);

                                insertStringCombinations += "("

                                        + product_id + ","
                                        + combination_id + ","
                                        + min_qty + ","
                                        + price + ",'"
                                        + effective_date + "','"
                                        + id + "','"
                                        + updated_at + "'),";

                            }

                            insertStringCombinations = insertStringCombinations.substring(0, insertStringCombinations.length() - 1);
                            String insert_query = "INSERT INTO product_combinations (product_id,combination_id,min_quantity,price,effective_date,slab_id,updated_at) values" + insertStringCombinations;
                            Log.e("insert_query", insert_query);
                            db.excQuery(insert_query);
                        } else {
                            Log.e("ServiceHandler", "Couldn't get any data from the url");
                        }
                    } catch (Exception e) {/*Toast.makeText(getApplicationContext(), Constants.SERVER_MESSAGE, 1000).show();*/}
                }
            });
//				pDialog.dismiss();
            product_combination_update = db.GetUpdatedDate("product_combinations", "updated_at");
            if (product_combination_update.equals("")) {
                progressBar1.setVisibility(View.GONE);
                loadingName.setText("Data is not available in Product Combination Table");
            } else
                new AsyncProduct_Bonus_policy().execute();


        }

    }


    //----------------------------------Bonus_policy-----------------------------------------------

    String bonus_policy_update;

    class AsyncProduct_Bonus_policy extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            loadingName.setText("Bonus_Policy Loading.......");
            Log.e("Bonus_policy_load", "Bonus_Policy Loading.......");
            db.excQuery("delete from Policy_Table");
            db.excQuery("delete from Bonus_Eligible_Group");
            db.excQuery("delete from Bonus_Eligible_Outlet_Categories");
            db.excQuery("delete from policy_root_product");
            db.excQuery("delete from policy_product_Option");
            db.excQuery("delete from policy_option_price_slab");
            db.excQuery("delete from policy_bonus_product");
            db.excQuery("delete from policy_default_product");
            db.excQuery("delete from DiscountBonusPolicyToSpecialGroupSo");
            db.excQuery("delete from DiscountBonusPolicyOptionExclusionProduct");
            db.excQuery("delete from DiscountBonusPolicyOptionInclusionProduct");
            db.excQuery("delete from DiscountBonusPolicyToExcludingOutletGroupSo");
        }

        @Override
        protected String doInBackground(String... args) {

            try {
                String url = URL.Bonus_Policy;

                bonus_policy_update = db.GetUpdatedDate("Policy_Table", "updated_at");
                if (bonus_policy_update.equals("")) {
                    bonus_policy_update = "2016-11-01";
                    String t_id =  !getPreference("Child_Territory_Id").equalsIgnoreCase("0")?  getPreference("Child_Territory_Id") : getPreference("Territory_Id");
                    String MyJson = Json_Value.Bonus_Discount_policy(t_id, bonus_policy_update, "1", MAC_Number, getPreference("SO"));
                    response_Bonus_Policy = JsonParse.makeServiceCall(url, MyJson);
                    Log.e("Bonus_Policy:", MyJson + " Responce " + response_Bonus_Policy);
                } else {
                    String MyJson = Json_Value.Bonus_Discount_policy(getPreference("Territory_Id"), bonus_policy_update, "0", MAC_Number, getPreference("SO"));
                    response_Bonus_Policy = JsonParse.makeServiceCall(url, MyJson);
                    Log.e("Bonus_Policy:", MyJson + " Responce " + response_Bonus_Policy);
                }

            } catch (Exception e) {

            }

            try {

                if (response_Bonus_Policy != null) {

                    Log.e("response_Bonus_Policy ", response_Bonus_Policy);
                    Log.e("policy_table", "policy_table.toString()");
                    JSONObject jsonObj = null;
                    try {
                        jsonObj = new JSONObject(response_Bonus_Policy);
                    } catch (JSONException e) {
                        Log.e("policy_table", e.getMessage());
                    }

                    // Getting JSON Array node
                    Log.e("policy_tablelength", jsonObj.getJSONArray("policy_list").length() + "");
                    for (int i = 0; i < jsonObj.getJSONArray("policy_list").length(); i++) {
                        Log.e("policy_table", "policy_table.toString()");

                        JSONObject policy_table = null;
                        JSONArray policy_group, excludingOutletGroupSo, policy_outlet_category, policy_root_product,
                                policy_product_option, policy_option_price_slap, policy_bonus_product, policy_special_group, policy_option_exclusion, policy_option_inclusion;

                        Bonus_policy_Main = jsonObj.getJSONArray("policy_list").getJSONObject(i);
                        policy_table = Bonus_policy_Main.getJSONObject("DiscountBonusPolicy");//DiscountBonusPolicy
                        policy_group = Bonus_policy_Main.getJSONArray("DiscountBonusPolicyToOutletGroupSo");//DiscountBonusPolicyToOutletGroupSo
                        excludingOutletGroupSo = Bonus_policy_Main.getJSONArray("DiscountBonusPolicyToExcludingOutletGroupSo");//DiscountBonusPolicyToExcludingOutletGroupSo-Nov 15, 2021
                        policy_outlet_category = Bonus_policy_Main.getJSONArray("DiscountBonusPolicyToOutletCategorySo");//DiscountBonusPolicyToOutletCategorySo
                        policy_root_product = Bonus_policy_Main.getJSONArray("DiscountBonusPolicyProduct");//DiscountBonusPolicyProduct
                        policy_product_option = Bonus_policy_Main.getJSONArray("DiscountBonusPolicyOptionSo");//DiscountBonusPolicyOptionSo

                        //  try {
                        policy_special_group = Bonus_policy_Main.getJSONArray("DiscountBonusPolicyToSpecialGroupSo");//DiscountBonusPolicyToSpecialGroupSo -new add
                                /*} catch (JSONException e) {
                                    e.printStackTrace();
                                }*/

                        // new added------------------------------------------------------------------------------------------
                        try {
                            Log.e("policy_table", policy_table.toString());
                            HashMap<String, String> map = new HashMap<>();
                            map.put("policy_id", policy_table.getString("id"));
                            map.put("start_date", policy_table.getString("start_date"));
                            map.put("policy_name", policy_table.getString("name"));
                            map.put("end_date", policy_table.getString("end_date"));
                            map.put("updated_at", policy_table.getString("updated_at"));
                            map.put("bonus_applicable", policy_table.getString("policy_applicable"));
                            db.InsertTable(map, "Policy_Table");
                        } catch (Exception e) {
                            Log.e("policy_tablex1", e.getMessage());
                        }

                        for (int t = 0; t < policy_group.length(); t++) {
                            HashMap<String, String> map1 = new HashMap<>();
                            try {
                                map1.put("outlet_group_id", policy_group.getJSONObject(t).getString("reffrence_id")); //outlet_group_id
                                map1.put("policy_id", policy_group.getJSONObject(t).getString("discount_bonus_policy_id"));
                            } catch (JSONException e) {
                                e.printStackTrace();
                            }
                            db.InsertTable(map1, "Bonus_Eligible_Group");
                        }

                        for (int t = 0; t < policy_outlet_category.length(); t++) {
                            HashMap<String, String> map1 = new HashMap<>();
                            try {
                                map1.put("category_id", policy_outlet_category.getJSONObject(t).getString("reffrence_id")); //outlet_category_id
                                map1.put("policy_id", policy_outlet_category.getJSONObject(t).getString("discount_bonus_policy_id"));
                            } catch (JSONException e) {
                                e.printStackTrace();
                            }
                            db.InsertTable(map1, "Bonus_Eligible_Outlet_Categories");
                        }

                        // Added 15 Nov 2021
                        for (int exsp = 0; exsp < excludingOutletGroupSo.length(); exsp++) {
                            HashMap<String, String> exspMap = new HashMap<>();
                            exspMap.put("_id", excludingOutletGroupSo.getJSONObject(exsp).getString("id"));
                            exspMap.put("discount_bonus_policy_id", excludingOutletGroupSo.getJSONObject(exsp).getString("discount_bonus_policy_id"));
                            exspMap.put("for_so_sr", excludingOutletGroupSo.getJSONObject(exsp).getString("for_so_sr"));
                            exspMap.put("create_for", excludingOutletGroupSo.getJSONObject(exsp).getString("create_for"));
                            exspMap.put("reffrence_id", excludingOutletGroupSo.getJSONObject(exsp).getString("reffrence_id"));
                            db.InsertTable(exspMap, "DiscountBonusPolicyToExcludingOutletGroupSo");
                        }

                        // Added 23 April 2021
                        for (int sp = 0; sp < policy_special_group.length(); sp++) {
                            HashMap<String, String> spMap = new HashMap<>();
                            spMap.put("_id", policy_special_group.getJSONObject(sp).getString("id"));
                            spMap.put("discount_bonus_policy_id", policy_special_group.getJSONObject(sp).getString("discount_bonus_policy_id"));
                            spMap.put("create_for", policy_special_group.getJSONObject(sp).getString("create_for"));
                            spMap.put("reffrence_id", policy_special_group.getJSONObject(sp).getString("reffrence_id"));
                            db.InsertTable(spMap, "DiscountBonusPolicyToSpecialGroupSo");
                        }

                        for (int t = 0; t < policy_root_product.length(); t++) {
                            HashMap<String, String> map1 = new HashMap<>();
                            try {
                                map1.put("root_product_id", policy_root_product.getJSONObject(t).getString("product_id"));
                                map1.put("policy_id", policy_root_product.getJSONObject(t).getString("discount_bonus_policy_id"));
                            } catch (JSONException e) {
                                e.printStackTrace();
                            }
                            db.InsertTable(map1, "policy_root_product");
                        }

                        for (int t = 0; t < policy_product_option.length(); t++) {

                            HashMap<String, String> map1 = new HashMap<>();

                            map1.put("policy_id", policy_product_option.getJSONObject(t).getString("discount_bonus_policy_id"));//group_wise_discount_bonus_policy_id
                            map1.put("option_id", policy_product_option.getJSONObject(t).getString("id"));
                            map1.put("main_min_qty", policy_product_option.getJSONObject(t).getString("min_qty")); // Added 12 January 2021
                            map1.put("min_qty", policy_product_option.getJSONObject(t).getString("min_qty_sale_unit")); // Added 15 jan 2022
                            map1.put("bonus_product_id", policy_product_option.getJSONObject(t).getString("bonus_product_id"));
                            map1.put("bonus_qty", policy_product_option.getJSONObject(t).getString("bonus_qty"));
                            map1.put("discount_type", policy_product_option.getJSONObject(t).getString("disccount_type"));
                            map1.put("discount_amount", policy_product_option.getJSONObject(t).getString("discount_amount"));
                            map1.put("policy_type", policy_product_option.getJSONObject(t).getString("policy_type"));
                            map1.put("unit_id", policy_product_option.getJSONObject(t).has("measurement_unit_id") ? policy_product_option.getJSONObject(t).getString("measurement_unit_id") : "null");
                            map1.put("min_memo_val", policy_product_option.getJSONObject(t).getString("min_memo_value")); //23 April2021 Added
                            map1.put("formula", policy_product_option.getJSONObject(t).getString("bonus_formula_text_with_product_id"));//23 April2021 Added
                            map1.put("formula_text", policy_product_option.getJSONObject(t).getString("bonus_formula_text"));//26 Jan 2021 Added
                            map1.put("qty_value_flag", policy_product_option.getJSONObject(t).getString("qty_value_flag"));//26 Jan 2021 Added
                            map1.put("deduct_from_value", policy_product_option.getJSONObject(t).getString("deduct_from_value"));//26 Jan 2021 Added
                            map1.put("min_value", policy_product_option.getJSONObject(t).getString("min_value"));//26 Jan 2021 Added


                            db.InsertTable(map1, "policy_product_Option");

                            policy_option_price_slap = policy_product_option.getJSONObject(t).
                                    getJSONArray("DiscountBonusPolicyOptionPriceSlab");
                            policy_bonus_product = policy_product_option.getJSONObject(t).
                                    getJSONArray("DiscountBonusPolicyOptionBonusProduct");
                            policy_option_exclusion = policy_product_option.getJSONObject(t).
                                    getJSONArray("DiscountBonusPolicyOptionExclusionProduct");
                            policy_option_inclusion = policy_product_option.getJSONObject(t).
                                    getJSONArray("DiscountBonusPolicyOptionInclusionProduct");


                            JSONArray policy_deafult_product = policy_product_option.getJSONObject(t).
                                    getJSONArray("DiscountBonusPolicyDefaultBonusProductSelection");

                            for (int b = 0; b < policy_deafult_product.length(); b++) {
                                HashMap<String, String> map2 = new HashMap<>();
                                map2.put("policy_id", policy_deafult_product.getJSONObject(b).getString("discount_bonus_policy_id"));// group_wise_discount_bonus_policy_option_id
                                map2.put("discount_bonus_policy_option_id", policy_deafult_product.getJSONObject(b).getString("discount_bonus_policy_option_id"));
                                map2.put("product_id", policy_deafult_product.getJSONObject(b).getString("product_id")); //slab_id
                                db.InsertTable(map2, "policy_default_product");

                            }

                            for (int b = 0; b < policy_option_price_slap.length(); b++) {
                                HashMap<String, String> map2 = new HashMap<>();
                                map2.put("policy_product_option_id", policy_option_price_slap.getJSONObject(b).getString("discount_bonus_policy_option_id"));// group_wise_discount_bonus_policy_option_id
                                map2.put("option_product_id", policy_option_price_slap.getJSONObject(b).getString("discount_product_id"));
                                map2.put("slab_id", policy_option_price_slap.getJSONObject(b).getString("so_slab_id")); //slab_id
                                db.InsertTable(map2, "policy_option_price_slab");
                            }

                            for (int b = 0; b < policy_option_price_slap.length(); b++) {
                                HashMap<String, String> map2 = new HashMap<>();
                                map2.put("policy_product_option_id", policy_option_price_slap.getJSONObject(b).getString("discount_bonus_policy_option_id"));// group_wise_discount_bonus_policy_option_id
                                map2.put("option_product_id", policy_option_price_slap.getJSONObject(b).getString("discount_product_id"));
                                map2.put("slab_id", policy_option_price_slap.getJSONObject(b).getString("so_slab_id")); //slab_id
                                db.InsertTable(map2, "policy_option_price_slab");
                            }

                            for (int tt = 0; tt < policy_bonus_product.length(); tt++) {
                                HashMap<String, String> map2 = new HashMap<>();
                                try {
                                    map2.put("policy_id", policy_bonus_product.getJSONObject(tt).getString("discount_bonus_policy_id"));  //group_wise_discount_bonus_policy_id
                                    map2.put("option_id", policy_bonus_product.getJSONObject(tt).getString("discount_bonus_policy_option_id"));//group_wise_discount_bonus_policy_option_id
                                    map2.put("bonus_product_id", policy_bonus_product.getJSONObject(tt).getString("bonus_product_id"));
                                    Log.e("bonus_product_id898", policy_bonus_product.getJSONObject(tt).getString("bonus_product_id"));
                                    map2.put("bonus_qty", policy_bonus_product.getJSONObject(tt).getString("bonus_qty"));
                                    map2.put("relation", policy_bonus_product.getJSONObject(tt).getString("relation"));
                                    map2.put("unit_id", policy_bonus_product.getJSONObject(tt).has("measurement_unit_id") ? policy_bonus_product.getJSONObject(tt).getString("measurement_unit_id") : "null");
                                } catch (JSONException e) {
                                    e.printStackTrace();
                                }
                                db.InsertTable(map2, "policy_bonus_product");

                            }

                            //  added to 23 April 2021
                            for (int ex = 0; ex < policy_option_exclusion.length(); ex++) {
                                HashMap<String, String> map2 = new HashMap<>();
                                map2.put("discount_bonus_policy_id", policy_option_exclusion.getJSONObject(ex).getString("discount_bonus_policy_id"));
                                map2.put("discount_bonus_policy_option_id", policy_option_exclusion.getJSONObject(ex).getString("discount_bonus_policy_option_id"));
                                map2.put("product_id", policy_option_exclusion.getJSONObject(ex).getString("product_id"));
                                map2.put("min_qty", policy_option_exclusion.getJSONObject(ex).getString("min_qty"));
                                db.InsertTable(map2, "DiscountBonusPolicyOptionExclusionProduct");
                            }

                            //  added to 23 April 2021
                            for (int in = 0; in < policy_option_inclusion.length(); in++) {
                                HashMap<String, String> map2 = new HashMap<>();
                                map2.put("discount_bonus_policy_id", policy_option_inclusion.getJSONObject(in).getString("discount_bonus_policy_id"));
                                map2.put("discount_bonus_policy_option_id", policy_option_inclusion.getJSONObject(in).getString("discount_bonus_policy_option_id"));
                                map2.put("product_id", policy_option_inclusion.getJSONObject(in).getString("product_id"));
                                map2.put("min_qty", policy_option_inclusion.getJSONObject(in).getString("min_qty"));
                                db.InsertTable(map2, "DiscountBonusPolicyOptionInclusionProduct");
                            }

                        }

                    }

                } else {
                    Log.e("ServiceHandler", "Couldn't get any data from the url");
                }
            } catch (Exception e) {
                Log.e("policy_tablex", e.getMessage());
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

            new AsyncProduct_Outlet_group().execute();


        }

    }

    //----------------------------------Bonus_policy Outlet-----------------------------------------------

    class AsyncProduct_Outlet_group extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            loadingName.setText("Bonus_Policy Outlet Group Loading.......");

            db.excQuery("delete from Bonus_Eligible_Outlets");

        }

        @Override
        protected String doInBackground(String... args) {

            try {
                String url = URL.Bonus_Policy_Outlet;


                String MyJson = Json_Value.Bonus_policy(getPreference("Territory_Id"), getPreference("SO"), MAC_Number);

                response_Bonus_Policy = JsonParse.makeServiceCall(url, MyJson);
                Log.e("Bonus_Policy:", MyJson + " Responce " + response_Bonus_Policy);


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

                        if (response_Bonus_Policy != null) {

                            Log.e("response_Bonus_Policy ", response_Bonus_Policy);
                            JSONObject jsonObj = new JSONObject(response_Bonus_Policy);

                            // Getting JSON Array node
                            Bonus_policy_outlet = jsonObj.getJSONArray("outlet_group_list");
                            for (int i = 0; i < jsonObj.getJSONArray("outlet_group_list").length(); i++) {

                                JSONObject object = Bonus_policy_outlet.getJSONObject(i).getJSONObject("OutletGroupToOutlet");

                                HashMap<String, String> map = new HashMap<>();
                                map.put("outlet_id", object.getString("outlet_id"));
                                map.put("Group_id", object.getString("outlet_group_id"));
                                db.InsertTable(map, "Bonus_Eligible_Outlets");

                            }

                        } else {
                            Log.e("ServiceHandler", "Couldn't get any data from the url");
                        }
                    } catch (Exception e) {/*Toast.makeText(getApplicationContext(), Constants.SERVER_MESSAGE, 1000).show();*/}
                }
            });

            new Async_Product_Fraction_Table().execute();

        }

    }


    //----------------------------------HOTELANDRESTAURANT_WATER_PRODUCT_combination-----------------------------------------------
    String product_hotelrestaurant_combination_update;

    class Async_HOTELRESTAURANT_Product_combination_Table extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            loadingName.setText("Hotel & Restaurant Product Combination Loading.......");
        }

        @Override
        protected String doInBackground(String... args) {

            try {
                String url = URL.WATER_PRODUCT_COMBINATION;


                product_hotelrestaurant_combination_update = db.GetUpdatedDate("water_product_combination", "updated_at");
                if (product_hotelrestaurant_combination_update.equals("")) {
                    product_hotelrestaurant_combination_update = "2016-11-01";
                    String MyJson = Json_Value.product_combination_Json(product_hotelrestaurant_combination_update, getPreference("SO"), "1", MAC_Number);
                    Log.e("CombinationRequest:", MyJson);
                    responseWater_product_combination = JsonParse.makeServiceCall(url, MyJson);
                } else {
                    String MyJson = Json_Value.product_combination_Json(product_hotelrestaurant_combination_update, getPreference("SO"), "0", MAC_Number);

                    Log.e("CombinationRequest:", MyJson);
                    responseWater_product_combination = JsonParse.makeServiceCall(url, MyJson);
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

                        if (responseWater_product_combination != null) {

                            Log.e("product_combination ", responseWater_product_combination);
                            JSONObject jsonObj = new JSONObject(responseWater_product_combination);

                            // Getting JSON Array node
                            water_combination_list = jsonObj.getJSONArray("hotel_resturent_product_combination");

                            Log.e("CombinationTableCount:", "" + water_combination_list.length());

                            String insertHotelAndRestaurantStringCombinations = "";
                            for (int i = 0; i < water_combination_list.length(); i++) {
                                JSONObject c = water_combination_list.getJSONObject(i);

                                JSONObject obj = c.getJSONObject("SpecialProductCombination");
                                String id = obj.getString("id");
                                String product_price_id = obj.getString("product_price_id");
                                String combination_id = obj.getString("combination_id");
                                String product_id = obj.getString("product_id");
                                String min_qty = obj.getString("min_qty");
                                String price = obj.getString("price");
                                String updated_at = obj.getString("updated_at");
                                String effective_date = obj.getString("effective_date");
                                String action = obj.getString("action");


                                insertHotelAndRestaurantStringCombinations += "("
                                        + product_id + ","
                                        + combination_id + ","
                                        + min_qty + ","
                                        + price + ",'"
                                        + effective_date + "','"
                                        + updated_at + "'),";

                            }

                            insertHotelAndRestaurantStringCombinations = insertHotelAndRestaurantStringCombinations.substring(0, insertHotelAndRestaurantStringCombinations.length() - 1);
                            String insert_query = "INSERT INTO water_product_combination (product_id,combination_id,min_quantity,price,effective_date,updated_at) values" + insertHotelAndRestaurantStringCombinations;
                            Log.e("insert_query", insert_query);
                            db.excQuery(insert_query);

                        } else {
                            Log.e("ServiceHandler", "Couldn't get any data from the url");
                        }
                    } catch (Exception e) {/*Toast.makeText(getApplicationContext(), Constants.SERVER_MESSAGE, 1000).show();*/}
                }
            });
//				pDialog.dismiss();
            product_hotelrestaurant_combination_update = db.GetUpdatedDate("water_product_combination", "updated_at");
            if (product_hotelrestaurant_combination_update.equals("")) {
                progressBar1.setVisibility(View.GONE);
                loadingName.setText("Data is not available in Hotel & Restaurant Product Combination Table");
            } else
                new Async_Product_Fraction_Table().execute();


        }

    }

    String product_fraction_update;

    class Async_Product_Fraction_Table extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            db.excQuery("delete from product_fraction_slab");
            loadingName.setText("Product Fraction Loading.......");
        }

        @Override
        protected String doInBackground(String... args) {

            try {
                String url = URL.GET_PRODUCT_FRACTION_SLABE;

                product_fraction_update = db.GetUpdatedDate("product_fraction_slab", "updated_at");
                /*if (product_fraction_update.equals("")) {*/
                product_fraction_update = "2016-11-01";
                String MyJson = Json_Value.product_combination_Json(product_fraction_update, getPreference("SO"), "1", MAC_Number);
                Log.e("product_fraction_update:", MyJson);
                response_product_Fraction_slabe = JsonParse.makeServiceCall(url, MyJson);


                /*    response_product_Fraction_slabe = JsonParse.makeServiceCall(url, MyJson);
                } else {
                    String MyJson = Json_Value.product_combination_Json(product_fraction_update, getPreference("SO"), "0", MAC_Number);

                    Log.e("product_fraction_update:", MyJson);
                    response_product_Fraction_slabe = JsonParse.makeServiceCall(url, MyJson);
                }*/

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

                        if (response_product_Fraction_slabe != null) {

                            Log.e("product_fraction_update ", response_product_Fraction_slabe);
                            JSONObject jsonObj = new JSONObject(response_product_Fraction_slabe);

                            // Getting JSON Array node
                            product_fraction_list = jsonObj.getJSONArray("product_fraciton_slab");

                            Log.e("CombinationTableCount:", "" + product_fraction_list.length());

                            String insertProductFraction = "";
                            for (int i = 0; i < product_fraction_list.length(); i++) {
                                JSONObject c = product_fraction_list.getJSONObject(i);

                                JSONObject obj = c;
                                String id = obj.getString("id");
                                String sales_qty = obj.getString("sales_qty");
                                String base_qty = obj.getString("base_qty");
                                String product_id = obj.getString("product_id");
                                String use_for_sales = obj.getString("use_for_sales");
                                String use_for_bonus = obj.getString("use_for_bonus");
                                String updated_at = getCurrentDate();

                                Log.e("fraction", product_id);


                                insertProductFraction += "("
                                        + product_id + ","
                                        + sales_qty + ","
                                        + base_qty + ","
                                        + use_for_sales + ","
                                        + use_for_bonus + ",'"
                                        + updated_at + "'),";
                            }

                            insertProductFraction = insertProductFraction.substring(0, insertProductFraction.length() - 1);
                            String insert_query = "INSERT INTO product_fraction_slab (product_id,sales_qty,base_qty,use_for_sale,use_for_bonus,updated_at) values" + insertProductFraction;
                            Log.e("insert_query", insert_query);
                            db.excQuery(insert_query);

                        } else {
                            Log.e("ServiceHandler+fraction", "Couldn't get any data from the url");

                        }
                    } catch (Exception e) {/*Toast.makeText(getApplicationContext(), Constants.SERVER_MESSAGE, 1000).show();*/}
                }
            });
//				pDialog.dismiss();

            //new AsyncProject_Product_price_Table().execute();
            new AsyncProduct_price_Table().execute();


        }

    }


    //----------------------------------product_price-----------------------------------------------
    String product_price_update;

    class AsyncProduct_price_Table extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            db.excQuery("delete from product_prices");
            loadingName.setText("Product Price Loading.......");
        }

        @Override
        protected String doInBackground(String... args) {

            try {
                String url = URL.Product_price_Table;

                String MyJson;
                product_price_update = db.GetUpdatedDate("product_prices", "updated_at");
                if (product_price_update.equals("")) {
                    product_price_update = "2016-11-01";
                    MyJson = Json_Value.Product_price_Json(product_price_update, getPreference("SO"), "1", MAC_Number);
                    response_product_price = JsonParse.makeServiceCall(url, MyJson);
                } else {
                    MyJson = Json_Value.Product_price_Json(product_price_update, getPreference("SO"), "0", MAC_Number);
                    response_product_price = JsonParse.makeServiceCall(url, MyJson);
                }
                Log.e("PRODUCT_PRICE", response_product_price + "+ " + MyJson);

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

                        if (response_product_price != null) {

                            Log.e("PRODUCT_PRICE ", response_product_price);
                            JSONObject jsonObj = new JSONObject(response_product_price);

                            // Getting JSON Array node
                            product_price_List = jsonObj.getJSONArray("product_price");

                            String insertString = "";
                            for (int i = 0; i < product_price_List.length(); i++) {

                                JSONObject c = product_price_List.getJSONObject(i);

                                JSONObject obj = c.getJSONObject("ProductPricesV2"); // previous object ProductPrice
                                String id = obj.getString("product_id");
                                String target_custommer = obj.getString("target_custommer");
                                String institute_id = obj.getString("institute_id");
                                String general_price = obj.getString("general_price");
                                String vat = obj.getString("vat");
                                String has_combination = obj.getString("has_combination");
                                String updated_at = obj.getString("updated_at");
                                String effective_date = obj.getString("effective_date");
                                String action = obj.getString("action");

                                if (vat == "") {
                                    vat = "null";
                                }

                                insertString += "("
                                        + id + ","
                                        + target_custommer + ","
                                        + institute_id + ",'"
                                        + vat + "',"
                                        + has_combination + ","
                                        + general_price + ",'"
                                        + effective_date + "','"
                                        + updated_at + "'),";

                                /*HashMap<String, String> map = new HashMap<String, String>();
                                map.put("product_id", id);
                                map.put("target_custommer", target_custommer);
                                map.put("institute_id", institute_id);
                                map.put("vat", vat);
                                map.put("has_combination",has_combination);
                                map.put("price", general_price);
                                map.put("updated_at", updated_at);
                                map.put("effective_date", effective_date);


                                //if(action.equalsIgnoreCase("1")&&!db.checkDuplicate("product_prices", "product_id", id))
                                if (action.equalsIgnoreCase("1"))
                                    db.InsertTable(map, "product_prices");
                                else
                                    db.UpdateTable(map, "product_prices", "product_id", id);*/
                            }

                            insertString = insertString.substring(0, insertString.length() - 1);
                            String insert_query = "INSERT INTO product_prices (product_id,target_custommer,institute_id,vat,has_combination,price,effective_date,updated_at) values" + insertString;
                            Log.e("insert_query_p_pr", insert_query);
                            db.excQuery(insert_query);

                        } else {
                            Log.e("ServiceHandler", "Couldn't get any data from the url");
                        }
                    } catch (Exception e) {/*Toast.makeText(getApplicationContext(), Constants.SERVER_MESSAGE, 1000).show();*/}
                }
            });
//				pDialog.dismiss();
            //finish();

            product_price_update = db.GetUpdatedDate("product_prices", "updated_at");
            if (product_price_update.equals("")) {
                progressBar1.setVisibility(View.GONE);
                loadingName.setText("Data is not available in Product Price Table");
            } else {
                new Async_Distributor_Product_price_Table().execute();


            }

        }


    }


    //----------------------------------Distributor_product_price-----------------------------------------------
    String distributor_product_price_update;

    class Async_Distributor_Product_price_Table extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();

            loadingName.setText("Distributor Product Price Loading.......");
        }

        @Override
        protected String doInBackground(String... args) {

            try {
                String url = URL.Product_Distibutor_price_Table;


                distributor_product_price_update = db.GetUpdatedDate("distibutor_product_prices", "updated_at");
                if (distributor_product_price_update.equals("")) {
                    distributor_product_price_update = "2016-11-01";
                    String MyJson = Json_Value.Product_price_Json(distributor_product_price_update, getPreference("SO"), "1", MAC_Number);
                    response_Distibutor_product_price = JsonParse.makeServiceCall(url, MyJson);
                    Log.e("dist_product_price", MyJson);
                } else {
                    String MyJson = Json_Value.Product_price_Json(distributor_product_price_update, getPreference("SO"), "0", MAC_Number);
                    response_Distibutor_product_price = JsonParse.makeServiceCall(url, MyJson);
                    Log.e("dist_product_prices", MyJson);
                }


                Log.e("distributor_PRODUCT_PRICE", response_product_price);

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

                        if (response_Distibutor_product_price != null) {

                            Log.e("distributo_PRODUCT_PRICE ", response_Distibutor_product_price);
                            JSONObject jsonObj = new JSONObject(response_Distibutor_product_price);

                            // Getting JSON Array node
                            product_price_List = jsonObj.getJSONArray("dist_product_price");

                            String insertStringDist = "";
                            for (int i = 0; i < product_price_List.length(); i++) {
                                JSONObject c = product_price_List.getJSONObject(i);

                                JSONObject obj = c.getJSONObject("DistProductPrice");
                                String id = obj.getString("product_id");
                                String target_custommer = obj.getString("target_custommer");
                                String institute_id = obj.getString("institute_id");
                                String vat = obj.getString("vat");
                                String has_combination = obj.getString("has_combination");
                                String general_price = obj.getString("general_price");
                                String updated_at = obj.getString("updated_at");
                                String effective_date = obj.getString("effective_date");
                                String action = obj.getString("action");

                                if (vat == "") {
                                    vat = "null";
                                }
                                insertStringDist += "("
                                        + id + ","
                                        + target_custommer + ","
                                        + institute_id + ",'"
                                        + vat + "',"
                                        + has_combination + ","
                                        + general_price + ",'"
                                        + effective_date + "','"
                                        + updated_at + "'),";


                            }

                            insertStringDist = insertStringDist.substring(0, insertStringDist.length() - 1);
                            String insert_query = "INSERT INTO distibutor_product_prices (product_id,target_custommer,institute_id,vat,has_combination,price,effective_date,updated_at) values" + insertStringDist;
                            Log.e("insert_query_d_pr", insert_query);
                            db.excQuery(insert_query);

                            String insert_query1 = "INSERT INTO product_price_other_for_slabs_v2 (product_combination_id,type,reference_id,updated_at) values" + insertStringDist;
                            Log.e("insert_query_d_pr", insert_query1);
                            db.excQuery(insert_query1);

                        } else {
                            Log.e("ServiceHandler", "Couldn't get any data from the url");
                        }
                    } catch (Exception e) {/*Toast.makeText(getApplicationContext(), Constants.SERVER_MESSAGE, 1000).show();*/

                        Log.e("Log", e.getMessage());
                    }
                }
            });
//			pDialog.dismiss();
            //finish();

            distributor_product_price_update = db.GetUpdatedDate("distibutor_product_prices", "updated_at");
            if (distributor_product_price_update.equals("")) {
                progressBar1.setVisibility(View.GONE);
                loadingName.setText("Data is not available in Product Price Table");
            } else {
                new Async_Water_Product_price_Table().execute();
            }

        }

    }


    //----------------------------------Water_product_price-----------------------------------------------

    String water_product_price_update;

    class Async_Water_Product_price_Table extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();

            loadingName.setText("Hotel & Restaurant Product Price Loading.......");
        }

        @Override
        protected String doInBackground(String... args) {

            try {
                String url = URL.WATER_PRODUCT_PRICE;

                water_product_price_update = db.GetUpdatedDate("water_product_prices", "updated_at");
                if (water_product_price_update.equals("")) {
                    water_product_price_update = "2016-11-01";
                    String MyJson = Json_Value.Product_price_Json(water_product_price_update, getPreference("SO"), "1", MAC_Number);
                    responseWater_product_price = JsonParse.makeServiceCall(url, MyJson);
                    Log.e("handrestproduct_price", MyJson);
                } else {
                    String MyJson = Json_Value.Product_price_Json(water_product_price_update, getPreference("SO"), "0", MAC_Number);
                    responseWater_product_price = JsonParse.makeServiceCall(url, MyJson);
                    Log.e("handrestproduct_prices", MyJson);
                }

                Log.e("distributor_PRODUCT_PRICE", responseWater_product_price);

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

                        if (responseWater_product_price != null) {

                            Log.e("distributo_PRODUCT_PRICE ", responseWater_product_price);
                            JSONObject jsonObj = new JSONObject(responseWater_product_price);

                            // Getting JSON Array node
                            water_price_list = jsonObj.getJSONArray("hotel_resturent_product_price");

                            String insertStringHotelAndRestaurant = "";
                            for (int i = 0; i < water_price_list.length(); i++) {
                                JSONObject c = water_price_list.getJSONObject(i);

                                JSONObject obj = c.getJSONObject("SpecialProductPrice");
                                String id = obj.getString("product_id");
                                String target_custommer = obj.getString("target_custommer");
                                String institute_id = obj.getString("institute_id");
                                String vat = obj.getString("vat");
                                String has_combination = obj.getString("has_combination");
                                String general_price = obj.getString("general_price");
                                String updated_at = obj.getString("updated_at");
                                String effective_date = obj.getString("effective_date");
                                String action = obj.getString("action");

                                if (vat == "") {
                                    vat = "null";
                                }


                                insertStringHotelAndRestaurant += "("
                                        + id + ","
                                        + target_custommer + ","
                                        + institute_id + ",'"
                                        + vat + "',"
                                        + has_combination + ","
                                        + general_price + ",'"
                                        + effective_date + "','"
                                        + updated_at + "'),";
//                                HashMap<String, String> map = new HashMap<String, String>();
//                                map.put("product_id", id);
//                                map.put("target_custommer", target_custommer);
//                                map.put("institute_id", institute_id);
//                                map.put("vat", vat);
//                                map.put("has_combination",has_combination);
//                                map.put("price", general_price);
//                                map.put("updated_at", updated_at);
//                                map.put("effective_date", effective_date);
//
//                                //if(action.equalsIgnoreCase("1")&&!db.checkDuplicate("product_prices", "product_id", id))
//                                if (action.equalsIgnoreCase("1"))
//                                    db.InsertTable(map, "water_product_prices");
//                                else
//                                    db.UpdateTable(map, "water_product_prices", "product_id", id);
                            }

                            insertStringHotelAndRestaurant = insertStringHotelAndRestaurant.substring(0, insertStringHotelAndRestaurant.length() - 1);
                            String insert_query = "INSERT INTO water_product_prices (product_id,target_custommer,institute_id,vat,has_combination,price,effective_date,updated_at) values" + insertStringHotelAndRestaurant;

                            Log.e("insert_query", insert_query);
                            db.excQuery(insert_query);
                        } else {
                            Log.e("ServiceHandler", "Couldn't get any data from the url");
                        }
                    } catch (Exception e) {/*Toast.makeText(getApplicationContext(), Constants.SERVER_MESSAGE, 1000).show();*/

                        Log.e("Log", e.getMessage());
                    }
                }
            });
//				pDialog.dismiss();
            //finish();

            water_product_price_update = db.GetUpdatedDate("water_product_prices", "updated_at");
            if (water_product_price_update.equals("")) {
                progressBar1.setVisibility(View.GONE);
                loadingName.setText("Data is not available in Hotel & Restaurant Product Price Table");
            } else {
                new AsyncDoctorName_Table().execute();


            }

        }


    }


    //----------------------------------DoctorName-----------------------------------------------
    String doctor_list_update;

    class AsyncDoctorName_Table extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();


				/*pDialog = new ProgressDialog(LoginActivity.this);
				pDialog.setMessage(" Please wait.....");
				pDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
				pDialog.setIndeterminate(false);
				pDialog.setCancelable(false);
				pDialog.show();*/

            loadingName.setText("Doctor Name Loading.......");
        }

        @Override
        protected String doInBackground(String... args) {

            try {


                if (!getPreference("doctorRegistration").equals("1")) {
                    String url = URL.DoctorName_Table;
//						String MyJson = Json_Value.doctor_list_Json(getPreference("Territory_Id"),"1");
//						String MyJson = db.MultiTerritoryId("1","2016-11-01",db.SingleTerritoryId("1"),getPreference("SO"),"2");
                    String MyJson = db.MultiTerritoryId("1", "2016-11-01", db.SingleTerritoryId("1"), getPreference("SO"), "2", MAC_Number);
                    Log.e("MyJson: ", MyJson);
                    response_Doctor = JsonParse.makeServiceCall(url, MyJson);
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

                    Log.e("response_Doctor : ", response_Doctor);
                    try {

                        if (response_Doctor != null) {

                            Log.e("response_Doctor : ", response_Doctor);
                            JSONObject jsonObj = new JSONObject(response_Doctor);

                            // Getting JSON Array node
                            Doctor_List = jsonObj.getJSONArray("doctors");

                            for (int i = 0; i < Doctor_List.length(); i++) {
                                JSONObject c = Doctor_List.getJSONObject(i);

                                JSONObject obj = c.getJSONObject("Doctor");


                                Log.e(" id ", obj.getString("id"));
                                Log.e(" name ", obj.getString("name"));
                                Log.e(" doctor_qual_id ", obj.getString("doctor_qualification_id"));
                                Log.e(" doctor_type_id ", obj.getString("doctor_type_id"));
                                Log.e(" gender ", obj.getString("gender"));
                                Log.e(" territory_id ", obj.getString("territory_id"));
                                Log.e(" market_id ", obj.getString("market_id"));
                                Log.e(" thana_id ", obj.getString("thana_id"));
                                Log.e(" outlet_id ", obj.getString("outlet_id"));
                                Log.e(" clinic_name ", obj.getString("clinic_name"));

                                String id = obj.getString("id");
                                String name = obj.getString("name").replaceAll("and", "&");
                                String doctor_qualification_id = obj.getString("doctor_qualification_id");
                                String doctor_type_id = obj.getString("doctor_type_id");
                                String gender = obj.getString("gender");
                                String territory_id = obj.getString("territory_id");
                                String market_id = obj.getString("market_id");
                                String thana_id = obj.getString("thana_id");
                                String outlet_id = obj.getString("outlet_id");
                                String clinic_name = obj.getString("clinic_name");
                                String is_active = obj.getString("is_active");

                                /*String created_at = obj.getString("created_at");
									String created_by = obj.getString("created_by");
									String updated_at = obj.getString("updated_at");
									String updated_by = obj.getString("updated_by");
									String temp_id = obj.getString("temp_id");
									String action = obj.getString("action");*/

                                HashMap<String, String> map = new HashMap<String, String>();
                                map.put("so_id", getPreference("SO"));
                                map.put("doctor_id", id);
                                map.put("territory_id", territory_id);
                                map.put("thana_id", thana_id);
                                map.put("market_id", market_id);
                                map.put("outlet_id", outlet_id);
                                map.put("doctor_name", name);
                                map.put("sex", gender);
                                map.put("qualification_id", doctor_qualification_id);
                                map.put("doctor_type_id", doctor_type_id);
                                map.put("clinic_name", clinic_name);
                                map.put("is_active", is_active);
                                map.put("isPushed", "1");
                                db.InsertTable(map, "doctor_registration");
                            }

                            savePreference("doctorRegistration", "1");
                            savePreference("PullTime", getCurrentDateTime());
                        } else {
                            Log.e("ServiceHandler", "Couldn't get any data from the url");
                        }
                    } catch (Exception e) {/*Toast.makeText(getApplicationContext(), Constants.SERVER_MESSAGE, 1000).show();*/}
                }
            });
//				pDialog.dismiss();
				/*doctor_list_update = GetUpdatedDate("doctor_table", "updated_at");
				if(doctor_list_update.equals(""))
				{
					progressBar1.setVisibility(View.GONE);
					loadingName.setText("Data is not available in Doctor Table");
				}
				else
				new AsyncGeneral_Notice_Table().execute();*/

            new AsyncGeneral_Notice_Table().execute();
        }

    }

    //----------------------------------General_Notice-----------------------------------------------

    class AsyncGeneral_Notice_Table extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();

            loadingName.setText("General Notice Loading.......");
        }

        @Override
        protected String doInBackground(String... args) {

            try {
                String url = URL.General_Notice_Table;


                String updateDate = db.GetUpdatedDate("inbox_messages", "message_date");

                if (updateDate.equals("")) {
                    product_price_update = "2016-11-01";
                    String MyJson = Json_Value.Product_price_Json(updateDate, getPreference("SO"), "1", MAC_Number);
                    response_General_Notice = JsonParse.makeServiceCall(url, MyJson);
                } else {
                    String MyJson = Json_Value.Product_price_Json(updateDate, getPreference("SO"), "0", MAC_Number);
                    response_General_Notice = JsonParse.makeServiceCall(url, MyJson);
                }


                Log.e("response_General_Notice", "MessageResponse" + response_General_Notice);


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

                        if (response_General_Notice != null) {


                            JSONObject jsonObj = new JSONObject(response_General_Notice);

                            // Getting JSON Array node
                            General_Notice_List = jsonObj.getJSONArray("inbox_message");

                            for (int i = 0; i < General_Notice_List.length(); i++) {
                                JSONObject c = General_Notice_List.getJSONObject(i);

                                JSONObject obj = c.getJSONObject("MessageList");
                                String id = obj.getString("id");
                                String name = obj.getString("message").replaceAll("and", "&");
                                String updated = obj.getString("created_at");
                                String action = obj.getString("action");

                                Log.e("ACTion", action);


                                HashMap<String, String> map = new HashMap<String, String>();
                                map.put("message", name);
                                map.put("message_id", id);
                                map.put("message_date", updated);
                                map.put("updated_at", updated);


                                if (action.equalsIgnoreCase("1") && !db.checkDuplicate("inbox_messages", "message_id", id))
                                    db.InsertTable(map, "inbox_messages");
                                else
                                    db.UpdateTable(map, "inbox_messages", "message_id", id);

                            }
                        } else {
                            Log.e("ServiceHandler", "Couldn't get any data from the url");
                        }
                    } catch (Exception e) {/*Toast.makeText(getApplicationContext(), Constants.SERVER_MESSAGE, 1000).show();*/}
                }
            });

            new AsyncGetClaims_Table().execute();
        }

    }


    class AsyncGetClaims_Table extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();

            loadingName.setText("Get Claims Loading.......");
        }

        @Override
        protected String doInBackground(String... args) {

            if (getPreference("GetClaims").equalsIgnoreCase("NO PREFERENCE")) {
                try {
                    String url = URL.GetClaimsList;

                    String MyJson = Json_Value.getclaims_Json(getPreference("Store_Id"), "2016-11-01", "1", MAC_Number, getPreference("SO"));
                    response_GetClaim = JsonParse.makeServiceCall(url, MyJson);
                    Log.e("ClaimResponse:", response_GetClaim);


                } catch (Exception e) {
                }
            }


            return null;
        }

        @Override
        protected void onPostExecute(String file_url) {

            runOnUiThread(new Runnable() {
                @Override
                public void run() {


                    try {

                        if (response_GetClaim != null) {
                            Log.e("+++++++++++++", "++++++++++++response_GetClaim+++++++++++++" + response_GetClaim);


                            JSONObject jsonObj = new JSONObject(response_GetClaim);

                            // Getting JSON Array node
                            GetClaimList = jsonObj.getJSONArray("claims");

                            for (int i = 0; i < GetClaimList.length(); i++) {
                                JSONObject c = GetClaimList.getJSONObject(i);
                                String challan_no = c.getString("challan_no");
                                String claim_id = c.getString("claim_id");
                                String challan_date = c.getString("challan_date");
                                String claim_by = c.getString("created_by");
                                String claim_details = c.getString("claim_details");


                                Log.e("+++++++++++++", "((((((((challan_no))))))))))" + challan_no);
                                Log.e("+++++++++++++", "((((((((claim_id))))))))))" + claim_id);
                                Log.e("+++++++++++++", "((((((((challan_date))))))))))" + challan_date);
                                Log.e("+++++++++++++", "((((((((claim_by))))))))))" + claim_by);


                                String claimDetails = "{" + Qtation + "Claim_Details" + Qtation + ":" + claim_details + "}";

                                Log.e("--------------", "<<<<<<<<<<<<<claimDetails>>>>>>>>>" + claimDetails);

                                JSONObject jsonObj2 = new JSONObject(claimDetails);

                                // Getting JSON Array node
                                JSONArray ClaimsList2 = jsonObj2.getJSONArray("Claim_Details");

                                for (int j = 0; j < ClaimsList2.length(); j++) {
                                    JSONObject a = ClaimsList2.getJSONObject(j);
                                    String Product_id = a.getString("product_id");
                                    String Quantity = a.getString("quantity");
                                    String Claim_type = a.getString("claim_type");


                                    HashMap<String, String> map1 = new HashMap<String, String>();
                                    map1.put("challan_no", challan_no);
                                    map1.put("claim_id", claim_id);
                                    map1.put("claim_type", Claim_type);
                                    map1.put("product_id", Product_id);
                                    map1.put("quantity", Quantity);
                                    map1.put("claim_date", challan_date);
                                    map1.put("claim_by", claim_by);
                                    map1.put("ispushed", "1");
                                    map1.put("status", "Confirmed");
                                    db.InsertTable(map1, "claims");
                                    map1.clear();
	/*
										if(!db.checkDuplicate("claims", "claim_id", claim_id))
										{
										HashMap<String,String> map1= new HashMap<String,String>();
										map1.put("challan_no", challan_no);
										map1.put("claim_id", claim_id);
										map1.put("claim_type", Claim_type);
										map1.put("product_id", Product_id);
										map1.put("quantity", Quantity);
										map1.put("claim_date",challan_date);
										map1.put("claim_by", claim_by);
										map1.put("ispushed", "1");
										map1.put("status", "Confirmed");
										db.InsertTable(map1, "claims");
										map1.clear();
										}
*/
                                    savePreference("GetClaims", "1");

                                }

                                claimDetails = "";
                            }
                        } else {
                            Log.e("ServiceHandler", "Couldn't get any data from the url");
                        }
                    } catch (Exception e) {
                        Toast.makeText(getApplicationContext(), Constants.SERVER_MESSAGE, Toast.LENGTH_LONG).show();
                    }
                }
            });

            new AsyncDesignation_Table().execute();
        }

    }

    //----------------------------------Designation-----------------------------------------------


    class AsyncDesignation_Table extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();

            loadingName.setText("Designation Loading.......");
        }

        @Override
        protected String doInBackground(String... args) {

            try {
                String url = URL.Inbox_Designation_Table;
                response_Designation = JsonParse.makeServiceCall(url);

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

                        if (response_Designation != null) {

                            Log.e("response_Designation: ", response_Designation);
                            JSONObject jsonObj = new JSONObject(response_Designation);

                            // Getting JSON Array node
                            Designation_List = jsonObj.getJSONArray("group_list");

                            for (int i = 0; i < Designation_List.length(); i++) {
                                JSONObject c = Designation_List.getJSONObject(i);

                                JSONObject obj = c.getJSONObject("UserGroup");
                                String id = obj.getString("id");
                                String name = obj.getString("name");


                                HashMap<String, String> map = new HashMap<String, String>();
                                map.put("designation_id", id);
                                map.put("designation_name", name);

                                if (!db.checkDuplicate("designation", "designation_id", id))
                                    db.InsertTable(map, "designation");
                                else
                                    db.UpdateTable(map, "designation", "designation_id", id);
                            }
                        } else {
                            Log.e("ServiceHandler", "Couldn't get any data from the url");
                        }
                    } catch (Exception e) {/*Toast.makeText(getApplicationContext(), Constants.SERVER_MESSAGE, 1000).show();*/}
                }
            });

            new AsyncCurrent_Promotion_Table().execute();
        }

    }


    //----------------------------------Current_Promotion-----------------------------------------------
    char Q = '"';

    class AsyncCurrent_Promotion_Table extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();

            db.deleteAllRow("current_promotions");
            db.deleteAllRow("current_promotion_products");

            loadingName.setText("Current Promotion Loading.......");
        }

        @Override
        protected String doInBackground(String... args) {

            try {
                String url = URL.Current_Promotion;


                String MyJson = Json_Value.promotion_Json("2016-11-01", "1", MAC_Number, getPreference("SO"));
                responseCurrentPromotion = JsonParse.makeServiceCall(url, MyJson).replaceAll("&", "and");

					/*String responseCurrentPromotion3 = responseCurrentPromotion2.substring(23, responseCurrentPromotion2.length()-1);
					responseCurrentPromotion = "{"+Q+"promotion_message"+Q+":["+responseCurrentPromotion3+"]}";*/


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

                        if (responseCurrentPromotion != null) {

                            Log.e("CurrentPromotion: ", "-----" + responseCurrentPromotion);
                            JSONObject jsonObj = new JSONObject(responseCurrentPromotion);

                            // Getting JSON Array node
//								CurrentPromotion_List = jsonObj.getJSONArray("promotion_message");
                            JSONObject CurrentPromotion_List12 = jsonObj.getJSONObject("promotion_message");

                            String _Message = CurrentPromotion_List12.getString("Message");
                            String _Products = CurrentPromotion_List12.getString("Products");

                            Log.e("Message: ", "---Message--" + _Message);
                            Log.e("Products: ", "---Products--" + _Products);

                            String Message = "{" + Q + "Messages" + Q + ":" + _Message + "}";

                            JSONObject jsonObj_Message = new JSONObject(Message);

                            JSONArray CurrentPromotion_List_Message = jsonObj_Message.getJSONArray("Messages");

                            for (int j = 0; j < CurrentPromotion_List_Message.length(); j++) {

                                JSONObject c = CurrentPromotion_List_Message.getJSONObject(j);

                                JSONObject obj = c.getJSONObject("MessageList");

                                String id = obj.getString("id");
                                String name = obj.getString("message");
                                Log.e("name  ", "name " + name);

                                HashMap<String, String> map = new HashMap<String, String>();
                                map.put("so_id", getPreference("SO"));
                                map.put("current_promotion_id", id);
                                map.put("message", name);
                                map.put("message_id", id);
                                db.InsertTable(map, "current_promotions");

                            }


                            String Products = "{" + Q + "Products" + Q + ":" + _Products + "}";

                            JSONObject jsonObj_Product = new JSONObject(Products);

                            // Getting JSON Array node
                            JSONArray CurrentPromotion_List_Product = jsonObj_Product.getJSONArray("Products");

                            for (int j = 0; j < CurrentPromotion_List_Product.length(); j++) {

                                JSONObject c = CurrentPromotion_List_Product.getJSONObject(j);

                                JSONObject obj = c.getJSONObject("MessageProduct");

                                String message_id = obj.getString("message_id");
                                String product_id = obj.getString("product_id");

                                Log.e("message_id  ", "message_id " + message_id);
                                Log.e("message_id  ", "message_id " + message_id);

                                HashMap<String, String> map = new HashMap<String, String>();
                                map.put("current_promotion_id", message_id);
                                map.put("product_id", product_id);
                                db.InsertTable(map, "current_promotion_products");
                            }
                        } else {
                            Log.e("ServiceHandler", "Couldn't get any data from the url");
                        }
                    } catch (Exception e) {/*Toast.makeText(getApplicationContext(), Constants.SERVER_MESSAGE, 1000).show();*/}
                }
            });

//						new AsyncSMC_Products_Target_Table().execute();
//				new GetMaterialCondition().execute();
            //new BonusTable().execute();
            new AsyncVisit_Plan_Table().execute();
            //new AsyncInbox_Designation_Table().execute();
        }

    }


    //----------------------------------Visit_Plan-----------------------------------------------
    class AsyncVisit_Plan_Table extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();

            loadingName.setText("Visit Plan Loading.......");
        }

        @Override
        protected String doInBackground(String... args) {

            try {
                String url = URL.Visit_Plan_Table;

                String visit_plan_updated_at;
                visit_plan_updated_at = db.GetUpdatedDate("visit_plans", "updated_at");

                if (visit_plan_updated_at.equals("")) {
                    visit_plan_updated_at = "2016-11-01";
                    String MyJson = Json_Value.products_Json(visit_plan_updated_at, getPreference("SO"), "1", MAC_Number);
                    response_Visit_Plan = JsonParse.makeServiceCall(url, MyJson);
                    Log.e("response_Visit_request ", "..............." + MyJson);
                    Log.e("Visit_Plan_response: ", "..............." + response_Visit_Plan);

                } else {
                    String MyJson = Json_Value.products_Json(visit_plan_updated_at, getPreference("SO"), "0", MAC_Number);
                    response_Visit_Plan = JsonParse.makeServiceCall(url, MyJson);
                    Log.e("response_Visit_request ", "..............." + MyJson);
                    Log.e("Visit_Plan_response: ", "..............." + response_Visit_Plan);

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

                        if (response_Visit_Plan != null) {

                            Log.e("response_Visit_Plan ", response_Visit_Plan);
                            JSONObject jsonObj = new JSONObject(response_Visit_Plan);

                            // Getting JSON Array node
                            Visit_Plan_List = jsonObj.getJSONArray("visit_list");

                            for (int i = 0; i < Visit_Plan_List.length(); i++) {
                                JSONObject c = Visit_Plan_List.getJSONObject(i);

                                JSONObject obj = c.getJSONObject("VisitPlanList");
                                String id = obj.getString("id");
                                String visit_plan_date = obj.getString("visit_plan_date");
                                String visit_status = obj.getString("visit_status");
                                String updated_at = obj.getString("updated_at");
                                String action = obj.getString("action");
                                String market_id = obj.getString("market_id");


                                Log.e("market_id", market_id);

                                HashMap<String, String> map = new HashMap<String, String>();
                                map.put("visit_plan_id", id);
                                map.put("visit_plan_date", visit_plan_date);
                                map.put("market_id", market_id);
                                map.put("so_id", getPreference("SO"));
                                map.put("description", "");
                                map.put("isPushed", "1");
                                map.put("updated_at", updated_at);


                                Log.e("VisitPlan", map.toString());

                                if (!db.checkDuplicate("visit_plans", "visit_plan_id", id))
                                    db.InsertTable(map, "visit_plans");
                                else
                                    db.UpdateTable(map, "visit_plans", "visit_plan_id", id);


                            }
                        } else {
                            Log.e("ServiceHandler", "Couldn't get any data from the url");
                        }
                    } catch (Exception e) {/*Toast.makeText(getApplicationContext(), Constants.SERVER_MESSAGE, 1000).show();*/}
                }
            });
            //pDialog.dismiss();

            new BonusTable().execute();

            //new AsyncCreditCollectionList_Table().execute();


        }

    }


    //----------------------------------Bonus-----------------------------------------------
    class BonusTable extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();

            loadingName.setText("Updating bonus table. Please wait.....");
        }

        @Override
        protected String doInBackground(String... args) {

            try {
                String url = URL.GetBounus;


                if (getPreference("GetBounus").equalsIgnoreCase("NO PREFERENCE")) {
                    String visit_plan_updated_at = "2016-11-01";
                    String MyJson = Json_Value.common_Json(visit_plan_updated_at, "1", MAC_Number, getPreference("SO"));
                    RESPONSE_BONUS = JsonParse.makeServiceCall(url, MyJson);
                }


				/*String visit_plan_updated_at;
				visit_plan_updated_at = db.GetUpdatedDate("bonuses", "updated_at");

				if(visit_plan_updated_at.equals(""))
				{
					visit_plan_updated_at = "2016-11-01";
					String MyJson = Json_Value.common_Json(visit_plan_updated_at,"1");
					RESPONSE_BONUS= JsonParse.makeServiceCall(url, MyJson);
				}
				else
				{
					String MyJson = Json_Value.common_Json(visit_plan_updated_at,"0");
					RESPONSE_BONUS= JsonParse.makeServiceCall(url, MyJson);
				}*/
            } catch (Exception e) {
            }

            return null;
        }

        @Override
        protected void onPostExecute(String file_url) {

            runOnUiThread(new Runnable() {
                @Override
                public void run() {

                    Log.e("BONUS RESPONSE:", ".........................." + RESPONSE_BONUS);

                    try {
                        JSONObject ob = new JSONObject(RESPONSE_BONUS);
                        JSONArray jsonArray = ob.getJSONArray("bonus_product");
                        for (int i = 0; i < jsonArray.length(); i++) {
                            JSONObject obData1 = jsonArray.getJSONObject(i);

                            JSONObject obData = obData1.getJSONObject("Bonus");
                            String updated_at = obData.getString("updated_at");
                            String action = obData.getString("action");


                            HashMap<String, String> map = new HashMap<String, String>();
                            map.put("mother_product_id", obData.getString("mother_product_id"));
                            map.put("mother_product_qty", obData.getString("mother_product_quantity"));
                            map.put("bonus_product_id", obData.getString("bonus_product_id"));
                            map.put("bonus_product_qty", obData.getString("bonus_product_quantity"));
                            //map.put("total_bonus_qty",obData.getString("total_bonus_qty"));
                            //map.put("total_bonus_used","0");
                            map.put("start_date", obData.getString("effective_date"));
                            map.put("end_date", obData.getString("end_date"));
                            map.put("updated_at", updated_at);

                            //if(action.equalsIgnoreCase("1")&&!db.checkDuplicate("bonuses", "mother_product_id", obData.getString("mother_product_id")))
                            if (action.equalsIgnoreCase("1"))
                                db.InsertTable(map, "bonuses");
                            else
                                db.UpdateTable(map, "bonuses", "mother_product_id", obData.getString("mother_product_id"));  /// This will not work. Need to check duplicate with mother product id and bonus product id

                        }

                    } catch (Exception e) {/*Toast.makeText(getApplicationContext(), Constants.SERVER_MESSAGE, 1000).show();*/}
                }
            });
            savePreference("PushUnPushed", "Pushed");
            savePreference("GetBounus", "1");
            //pDialog.dismiss();
            new NCP_Challan().execute();
            //new GetMaterialCondition().execute();

        }

    }


    //................................NCP Challan(Stock).........................................

    String NCPResponse = "";

    class NCP_Challan extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();

            loadingName.setText("NCP Challan Received Loading.......");
        }


        @Override
        protected String doInBackground(String... args) {

            try {
                String url = URL.Ncp_ChallanListRcv;
                String requestJson = "";
                Outlet_Categories_updated_at = db.GetUpdatedDate("ncp_challan", "updated_at");
                if (Outlet_Categories_updated_at.equals("")) {
                    Outlet_Categories_updated_at = "2016-11-01";
                    requestJson = Json_Value.received_products_Json(getPreference("Store_Id"), Outlet_Categories_updated_at, getPreference("SO"), "1", MAC_Number);
                    Log.e("NCPrequestJson", requestJson);

                    NCPResponse = JsonParse.makeServiceCall(url, requestJson);
                } else {
                    requestJson = Json_Value.received_products_Json(getPreference("Store_Id"), Outlet_Categories_updated_at, getPreference("SO"), "0", MAC_Number);
                    Log.e("NCPrequestJson", requestJson);

                    NCPResponse = JsonParse.makeServiceCall(url, requestJson);
                }

                Log.e("OC: requestJson", requestJson);
                Log.e("NCPResponse", NCPResponse);

            } catch (Exception e) {
            }

            return null;
        }

        @Override
        protected void onPostExecute(String file_url) {

            runOnUiThread(new Runnable() {
                @Override
                public void run() {

                    char p = '"';
                    String measurementUnitName = "";
                    String ProductName = "";
                    String ChallanDetails = "";
                    String challan_no = "";
                    try {

                        if (NCPResponse != null) {

                            Log.e("responseReceiveProduct ", NCPResponse);
                            JSONObject jsonObj = new JSONObject(NCPResponse);

                            // Getting JSON Array node
                            ReceiveProductList = jsonObj.getJSONArray("ncp_challans");

                            ChallanSize = "" + ReceiveProductList.length();
                            Log.e("CHALAN SIZE:", "" + ReceiveProductList.length());

                            for (int i = 0; i < ReceiveProductList.length(); i++) {


                                JSONObject c = ReceiveProductList.getJSONObject(i);
                                String id = c.getString("id");
                                challan_no = c.getString("challan_no");
                                String challan_date = c.getString("challan_date");
                                String received_date = c.getString("received_date");
                                String updated_at = c.getString("updated_at");
                                //String action = c.getString("action");
                                String status = c.getString("status");


                                HashMap<String, String> map = new HashMap<String, String>();
                                map.put("so_id", getPreference("SO"));
                                map.put("chalan_id", id);
                                map.put("chalan_no", challan_no);
                                map.put("chalan_date", challan_date);
                                map.put("received_date", received_date);
                                map.put("updated_at", updated_at);
                                map.put("status", "pending");
                                if (received_date.equalsIgnoreCase("null")) {
                                    map.put("isProccesed", "0");
                                    map.put("isAck", "0");
                                } else {
                                    map.put("isProccesed", "1");
                                    map.put("isAck", "1");
                                }


                                String UpdateFlag = "";
                                if (!db.checkDuplicate("ncp_challan", "chalan_id", id)) {
                                    db.InsertTable(map, "ncp_challan");
                                } else {
                                   UpdateFlag = "YES";
                                   // db.UpdateTable(map, "ncp_challan", "chalan_id", id);
                                }


                                Log.e(challan_no, "INSERTED");

                                JSONArray obj2 = c.getJSONArray("ChallanDetail");
                                Log.e("LENGTH ChallanDetails", "" + obj2.length());
                                if (!UpdateFlag.equalsIgnoreCase("YES"))
                                for (int j = 0; j < obj2.length(); j++) {
                                    JSONObject s = obj2.getJSONObject(j);
                                    String challan_id = s.getString("challan_id");
                                    String product_id = s.getString("product_id");
                                    String measurement_unit_id = s.getString("measurement_unit_id");
                                    String challan_qty = s.getString("challan_qty");
                                    String batch_no = s.getString("batch_no");
                                    String expire_date = s.getString("expire_date");
                                    String inventory_status_id = s.getString("inventory_status_id");
                                    Cursor c2 = db.rawQuery("SELECT * FROM unit where unit_id=" + "'" + measurement_unit_id + "'");
                                    if (c2 != null) {
                                        if (c2.moveToFirst()) {
                                            do {
                                                measurementUnitName = c2.getString(c2.getColumnIndex("unit_name"));

                                            } while (c2.moveToNext());
                                        }
                                    }
                                    c2.close();
                                    Cursor c3 = db.rawQuery("SELECT * FROM products where product_id=" + "'" + product_id + "'" + " LIMIT 1");

                                    Log.e("COUNT COUNT COUNT:", "" + c3.getCount());
                                    if (c3 != null) {
                                        if (c3.moveToFirst()) {
                                            do {
                                                ProductName = c3.getString(c3.getColumnIndex("product_name"));
                                            } while (c3.moveToNext());
                                        }
                                    }
                                    c3.close();
                                    if (expire_date.equals("") || expire_date.equals("null") || expire_date.equals(" "))
                                        NCP_ExpireDate = "null";
                                    else
                                        NCP_ExpireDate = expire_date;


                                    Log.e("NCP_ExpireDate: ", NCP_ExpireDate);


                                  /*  if (UpdateFlag.equalsIgnoreCase("YES"))
                                        db.delete_table_with_id("ncp_challan_details", "chalan_id", challan_id);*/


                                    HashMap<String, String> map1 = new HashMap<String, String>();
                                    map1.put("so_id", getPreference("SO"));
                                    map1.put("chalan_id", challan_id);
                                    map1.put("chalan_no", challan_no);
                                    map1.put("product_id", product_id);
                                    map1.put("quantity", challan_qty);
                                    map1.put("unit", measurementUnitName);
                                    map1.put("batch_no", batch_no);
                                    map1.put("expire_date", NCP_ExpireDate);
                                    map1.put("current_inventory_id", inventory_status_id);
                                    map1.put("updated_at", updated_at);

                                    db.InsertTable(map1, "ncp_challan_details");


                                }


                            }


                        } else {
                            Log.e("ServiceHandler", "Couldn't get any data from the url");
                        }
                    } catch (Exception e) {/*Toast.makeText(getApplicationContext(), Constants.SERVER_MESSAGE, 1000).show();*/}
                }
            });

            ReceiveProduct_update = db.GetUpdatedDate("ncp_challan", "updated_at");


            //new NCP_ChallanList().execute();
            //new NCP_ChallanList().execute();
            new GetMaterialCondition().execute();

        }

    }


    //................................PRODUCT METARIAL CONDITIONS.........................................

    class GetMaterialCondition extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            loadingName.setText(" Metarial Conditions Loading.......");
        }


        @Override
        protected String doInBackground(String... args) {

            try {
                String url = URL.GetMetarials;
                RESPONSE = JsonParse.makeServiceCall(url);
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
                        //TempData.MatarialConditions.clear();
                        Log.e("Matarial Response: ", RESPONSE);

                        if (responseReceiveProduct != null) {

                            JSONObject jsonObj = new JSONObject(RESPONSE);
                            JSONArray jsonArray = jsonObj.getJSONArray("inventory_status");

                            db.deleteAllRow("matarials");


                            for (int i = 0; i < jsonArray.length(); i++) {
                                JSONObject c = jsonArray.getJSONObject(i);
                                JSONObject data = c.getJSONObject("InventoryStatus");
                                HashMap<String, String> map = new HashMap<String, String>();
                                map.put("id", data.getString("id"));
                                map.put("name", data.getString("name"));


                                //TempData.MatarialConditions.add(map); // temporary saved matarial condition  using preference

                                db.InsertTable(map, "matarials");


                            }

                            //Log.e("TempData.MatarialConditions After Login", TempData.MatarialConditions.toString());
                        } else {
                            Log.e("ServiceHandler", "Couldn't get any data from the url");
                        }
                    } catch (Exception e) {/*Toast.makeText(getApplicationContext(), Constants.SERVER_MESSAGE, 1000).show();*/}
                }
            });

            //Log.e("MatarialConditions:", TempData.MatarialConditions.toString());
            new GeReturnChallan().execute();

        }

    }

    //................................GET RETRUN CHALLAN........................................

    class GeReturnChallan extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            loadingName.setText("Get Return Challan  Loading.......");
        }


        @Override
        protected String doInBackground(String... args) {

            try {
                String url = URL.GetReturnChallan;

                String requestJson = "";
                Outlet_Categories_updated_at = db.GetUpdatedDate("product_returns", "updated_at");
                Log.e("", "Outlet_Categories:   " + Outlet_Categories_updated_at);
                if (Outlet_Categories_updated_at.equals("")) {
                    Outlet_Categories_updated_at = "2016-11-01";
                    requestJson = Json_Value.received_products_Json(getPreference("Store_Id"), Outlet_Categories_updated_at, getPreference("SO"), "1", MAC_Number);
                    RESPONSE = JsonParse.makeServiceCall(url, requestJson);
                } else {
                    requestJson = Json_Value.received_products_Json(getPreference("Store_Id"), Outlet_Categories_updated_at, getPreference("SO"), "0", MAC_Number);
                    RESPONSE = JsonParse.makeServiceCall(url, requestJson);
                }

                Log.e("OC: requestJson", requestJson);
                Log.e("NCPResponse", NCPResponse);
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
                        Log.e("Return challan:  ", RESPONSE);

                        if (RESPONSE != null) {

                            JSONObject jsonObj = new JSONObject(RESPONSE);
                            JSONArray return_challanArray = jsonObj.getJSONArray("return_challans");

                            for (int j = 0; j < return_challanArray.length(); j++) {

                                JSONObject return_challan = return_challanArray.getJSONObject(j);
                                String _challan_id = return_challan.getString("id");
                                String challan_no = return_challan.getString("challan_no");
                                String challan_date = return_challan.getString("challan_date");
                                String remarks = return_challan.getString("remarks");
                                String sender_store_id = return_challan.getString("sender_store_id");
                                String inventory_status_id = return_challan.getString("inventory_status_id");

                                JSONArray challanDetails = return_challan.getJSONArray("ChallanDetail");

                                for (int i = 0; i < challanDetails.length(); i++) {
                                    JSONObject ob = challanDetails.getJSONObject(i);
                                    String id = ob.getString("id");
                                    String challan_id = ob.getString("challan_id");
                                    String product_id = ob.getString("product_id");
                                    String measurement_unit_id = ob.getString("measurement_unit_id");
                                    String challan_qty = ob.getString("challan_qty");
                                    String batch_no = ob.getString("batch_no");
                                    String expire_date = ob.getString("expire_date");
                                    String remarks1 = ob.getString("remarks");
                                    String action = ob.getString("action");
                                    String updated_at = ob.getString("updated_at");


                                    HashMap<String, String> map = new HashMap<String, String>();
                                    map.put("so_id", getPreference("SO"));
                                    map.put("challan_no", challan_no);
                                    map.put("challan_date", challan_date);
                                    map.put("product_id", product_id);
                                    map.put("quantity", challan_qty);
                                    map.put("unit", measurement_unit_id);
                                    map.put("batch_no", batch_no);
                                    map.put("expire_date", expire_date);
                                    map.put("product_category_id", "0");
                                    map.put("remarks", remarks1);
                                    map.put("inventory_status_id", inventory_status_id);
                                    map.put("isPushed", "1");
                                    map.put("updated_at", updated_at);

                                    if (action.equalsIgnoreCase("1") && !db.checkDuplicate("product_returns", "challan_no", challan_no))
                                        db.InsertTable(map, "product_returns");
                                    else
                                        db.UpdateTable(map, "product_returns", "challan_no", challan_no);

                                }


                            }
                        } else {
                            Log.e("ServiceHandler", "Couldn't get any data from the url");
                        }
                    } catch (Exception e) {/*Toast.makeText(getApplicationContext(), Constants.SERVER_MESSAGE, 1000).show();*/}
                }
            });


            new DoctorType().execute();

        }

    }


    HashMap<String,Double> webmemostocks = new HashMap<>();

    class WebMemoPull extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            loadingName.setText("Memo Loading.......");
            webmemostocks.clear();
        }


        @Override
        protected String doInBackground(String... args) {

            char Q = '"';


            try {
                String url = URL.Get_Memo_List;


                String Memo_updated_at = "2016-11-01";

                String memo_type = "from_web";

                String requestJson = Json_Value.memo_list_Json(getPreference("SO"), Memo_updated_at, "0", memo_type, MAC_Number);
                Log.e("Memo requestJson", requestJson);
                RESPONSE = JsonParse.makeServiceCall(url, requestJson);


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

                        Log.e("Memo PUll Response: ", RESPONSE);


                        //db.deleteAllRow("doctor_qualification");
                        if (RESPONSE != null) {

                            JSONObject jsonObj = new JSONObject(RESPONSE);
                            JSONArray jsonArray = jsonObj.getJSONArray("memo_list");


                            for (int i = 0; i < jsonArray.length(); i++) {
                                JSONObject c = jsonArray.getJSONObject(i);
                                JSONObject data = c.getJSONObject("Memo");

                                String id = data.getString("id");
                                String memo_no = data.getString("memo_no");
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
                                String target_policy ="0";
                                if (data.has("target_policy"))
                                 target_policy = data.getString("target_policy");
                                String updated_at = data.getString("updated_at");
                                String from_app = data.getString("from_app");

                                String total_discount="";
                                if (data.has("total_discount"));
                                total_discount  = data.getString("total_discount");

                                Log.e("--id+++", id);
                                Log.e("--memo_no+++", memo_no);
                                Log.e("--memo_date+++", memo_date);
                                Log.e("--sales_person_id+++", sales_person_id);
                                Log.e("--outlet_id+++", outlet_id);
                                Log.e("--market_id+++", market_id);
                                Log.e("--territory_id+++", territory_id);
                                Log.e("--gross_value+++", gross_value);
                                Log.e("--adjustment_amount+++", adjustment_amount);
                                Log.e("--adjustment_note+++", adjustment_note);
                                Log.e("--cash_recieved+++", cash_recieved);
                                Log.e("--credit_amount+++", credit_amount);
                                Log.e("--latitude+++", latitude);
                                Log.e("--longitude+++", longitude);
                                Log.e("--action+++", action);
                                Log.e("--updated_at+++", updated_at);
                                Log.e("--from_app+++", from_app);


                                String memoDetails2 = data.getString("memo_details");
                                String memoDetails = memoDetails2.substring(1, memoDetails2.length() - 1);
                                String memo_details = "{" + Q + "memo_list2" + Q + ":[" + memoDetails + "]}";

                                Log.e("memo_details : ", memo_details);

                                JSONObject jsonObj_deatails = new JSONObject(memo_details);
                                JSONArray jsonArray_deatails = jsonObj_deatails.getJSONArray("memo_list2");

                                if (!db.GetMemoNO(memo_no).equalsIgnoreCase(memo_no)) {
                                    HashMap<String, String> map = new HashMap<String, String>();
                                    map.put("_id", id);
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
                                    map.put("editable", "0");
                                    map.put("isPushed", "1");
                                    map.put("isDistibutor", isDist);
                                    map.put("target_policy", target_policy);
                                    map.put("total_discount",total_discount);
                                    map.put("updated_at", updated_at);
                                    db.InsertTable(map, "memos_temp");


                                    for (int j = 0; j < jsonArray_deatails.length(); j++) {
                                        JSONObject D = jsonArray_deatails.getJSONObject(j);

                                        String iD = D.getString("id");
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
                                        String bonus_id = D.getString("bonus_id");
                                        String isBonus = D.getString("is_bonus");
                                        String vat = D.getString("vat");
                                        String selected_set="";
                                        String virtual_product_id = D.getString("virtual_product_id");
                                        String provided_qty="";

                                        // Log.e("vatvalue", vat + "isbonus" + isBonus);
                                        String is_bonus = "";
                                        if (price.equalsIgnoreCase(".00") && isBonus.equalsIgnoreCase("0"))
                                            is_bonus = "1";
                                        else
                                            is_bonus = "0";

                                        if(!isBonus.equalsIgnoreCase("3")){
                                            isBonus = is_bonus;
                                        }

                                        String discount_type="",policy_type="",discount_amount = "",Unit_id="",policy_id="";

                                        if (D.has("discount_type") && !D.getString("discount_type").equalsIgnoreCase("null"))
                                            discount_type = D.getString("discount_type");

                                        if (D.has("measurement_unit_id") && !D.getString("measurement_unit_id").equalsIgnoreCase("null"))
                                            Unit_id = D.getString("measurement_unit_id");

                                        if (D.has("policy_type") && !D.getString("policy_type").equalsIgnoreCase("null"))
                                            policy_type = D.getString("policy_type");

                                        if (D.has("discount_amount") && !D.getString("discount_amount").equalsIgnoreCase("null"))
                                            discount_amount = D.getString("discount_amount");

                                        if (D.has("policy_id") && !D.getString("policy_id").equalsIgnoreCase("null"))
                                            policy_id = D.getString("policy_id");

                                        if (D.has("selected_set"))
                                            selected_set = D.getString("selected_set");
                                        if (D.has("provided_qty"))
                                            provided_qty = D.getString("provided_qty");

                                        Log.e("----iD---", iD);
                                        Log.e("----memo_id---", memo_id);
                                        Log.e("----product_id---", product_id);
                                        Log.e("measurement_unit_id:", measurement_unit_id);
                                        Log.e("----sales_qty---", sales_qty);
                                        Log.e("----price---", price);
                                        Log.e("----product_price_id---", product_price_id);
                                        Log.e("----bonus_qty---", bonus_qty);
                                        Log.e("----offer_id---", offer_id);
                                        Log.e("----bonus_product_id---", bonus_product_id);
                                        Log.e("current_inventory_id:", current_inventory_id);
                                        Log.e("bonus_inventory_id:", bonus_inventory_id);
                                        Log.e(":product_type_id:", product_type_id);
                                        Log.e(":is_bonus:", is_bonus);

                                        String pid = product_id;

                                        if (!virtual_product_id.equalsIgnoreCase("0")){
                                            pid=virtual_product_id;
                                        }

                                       String cqty = ConvertToDispencer(pid,sales_qty,measurement_unit_id);

                                        if (webmemostocks.containsKey(pid)){
                                          Double qty =  webmemostocks.get(pid)+Double.parseDouble(cqty);
                                          webmemostocks.put(pid,qty);
                                        }else {
                                            webmemostocks.put(pid,Double.parseDouble(cqty));
                                        }

                                        Log.e("Webmemo_details",cqty+" "+pid);

                                        HashMap<String, String> map1 = new HashMap<String, String>();
                                        map1.put("_id", iD);
                                        map1.put("memo_no", memo_no);
                                        map1.put("current_inventory_id", current_inventory_id);
                                        map1.put("product_id", product_id);
                                        map1.put("product_type", product_type_id);
                                        map1.put("quantity", sales_qty);
                                        map1.put("price", price);
                                        map1.put("vat", vat);
                                        map1.put("bonus_id", bonus_id);
                                        map1.put("memo_date", memo_date);
                                        map1.put("is_bonus", isBonus);
                                        map1.put("discount_type", discount_type);
                                        map1.put("policy_type", policy_type);
                                        map1.put("discount_amount", discount_amount);
                                        map1.put("Unit_id", Unit_id);
                                        map1.put("updated_at", updated_at);
                                        map1.put("selected_set", selected_set);
                                        map1.put("provided_qty", provided_qty);
                                        map1.put("virtual_product_id", virtual_product_id);
                                        map1.put("policy_id", policy_id);
                                        db.InsertTable(map1, "memo_details_temp");
                                        Log.d("Unit_id", Unit_id);

                                    }

//											UpdateSoStock(memo_no);
                                }


                            }
                        } else {
                            Log.e("ServiceHandler", "Couldn't get any data from the url");
                        }
                    } catch (Exception e) { Log.e("ServiceHandler", e.getMessage());}
                }
            });


            new GetCurrentStock().execute();


        }

    }

    private String ConvertToDispencer(String product_id, String quantity, String measurement_unit_id) {

        String queryFirstRow="SELECT unit FROM so_stocks WHERE product_id='"+product_id+"'";
        Log.e("queryFirstRow", queryFirstRow);
        Cursor c=db.rawQuery(queryFirstRow);
        c.moveToFirst();
        if (c !=null && c.getCount()>0){
            if (c.getDouble(0)==Double.parseDouble(measurement_unit_id)){
                return quantity;
            }
        }


        String convert_to_unit="7";
        String product_unit_query="SELECT sale_unit_id FROM products WHERE product_id='"+product_id+"'";
        Log.e("queryFirstRow", queryFirstRow);
        Cursor sell_unit=db.rawQuery(queryFirstRow);
        sell_unit.moveToFirst();
        if (sell_unit !=null && sell_unit.getCount()>0){
            convert_to_unit = sell_unit.getString(0);
        }


        Double measurement_unit_idd=0.0;
        Double quantityd=0.0;
        try {

            quantityd = Double.parseDouble(quantity);

            measurement_unit_idd = Double.parseDouble(measurement_unit_id);
        }
        catch (Exception e){
            e.printStackTrace();
        }

        Log.e("ConvertToDispencer", product_id + " " + quantity + " " + measurement_unit_id);


        if (measurement_unit_idd == 7) {
            return quantity;
        }

        else {

            Cursor cursor = db.rawQuery("select qty_in_base from unit_details where product_id='" + product_id + "' and measurement_unit_id ='" + measurement_unit_id + "'");

            cursor.moveToFirst();

            if (cursor.getCount() > 0 && cursor != null) {

                quantityd = quantityd * cursor.getDouble(0);

                Cursor cursor1 = db.rawQuery("select qty_in_base from unit_details where product_id='" + product_id + "' and measurement_unit_id ='"+convert_to_unit+"'");

                cursor1.moveToFirst();

                if (cursor1.getCount() > 0 && cursor1 != null) {

                    quantityd = quantityd / cursor1.getDouble(0);
                }

            } else {

                Cursor cursor1 = db.rawQuery("select qty_in_base from unit_details where product_id='" + product_id + "' and measurement_unit_id ='"+convert_to_unit+"'");

                cursor1.moveToFirst();

                if (cursor1.getCount() > 0 && cursor1 != null) {

                    quantityd = quantityd / cursor1.getDouble(0);
                    quantityd = Double.parseDouble(ParentActivity.SpecialroundTwoDecimals(quantityd + ""));
                    Log.e("quantityd/", quantityd + "");

                }
                cursor1.close();
            }

            cursor.close();

            Log.e("ConvertToDispencer", product_id + " " + quantityd + " " + measurement_unit_id);

            return quantityd + "";

        }




    }


    //----------------------------------Bonus-----------------------------------------------
    class 
    GetCurrentStock extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();

            loadingName.setText(" Searching current  stock. Please wait.....");
        }

        @Override
        protected String doInBackground(String... args) {

            try {

                String url = URL.GetCurrentStock;
                String MyJson = Json_Value.storeJson("2016-11-01", getPreference("Store_Id"), MAC_Number, getPreference("SO"));

                StoreResponse = JsonParse.makeServiceCall(url, MyJson);
                Log.e("so_Store", "so Store" + MyJson+" "+StoreResponse);




                Cursor c = db.rawQuery("SELECT * FROM so_stocks");
                try {
                    JSONObject ob = new JSONObject(StoreResponse);
                    if (StoreResponse.contains("CurrentInventory")) {
                        Log.e("STOCK_STATUS", "STOCK AVAILABLE!!");
                        if (c.getCount() <= 0) {
                            Log.e("mini stock table", "insert data from service");
                            JSONObject ob1 = ob.getJSONObject("stock_info");
                            JSONArray arrJson = ob1.getJSONArray("CurrentInventory");

                            for (int i = 0; i < arrJson.length(); i++) {
                                JSONObject data = arrJson.getJSONObject(i);
                                ArrayList<String> miniData = new ArrayList<String>();

                                Log.e("product_id:", "product_id " + data.getString("product_id"));
                                Log.e("quantity:", "quantity " + data.getString("qty"));

                                HashMap<String, String> map = new HashMap<String, String>();
                                map.put("so_id", getPreference("SO"));
                                map.put("product_id", data.getString("product_id"));
                                Double qty = data.getDouble("qty");
                                if (webmemostocks.containsKey(data.getString("product_id"))){

                                    qty+= webmemostocks.get(data.getString("product_id"));
                                    webmemostocks.remove(data.getString("product_id"));
                                }
                                map.put("quantity", qty+"");



                                map.put("unit", data.getString("m_unit"));

                                String category_id = "";
                                String query1 = "SELECT product_category_id from products WHERE product_id='" + data.getString("product_id") + "'";
                                Cursor c1 = db.rawQuery(query1);
                                if (c1 != null && c1.getCount() >= 1) {
                                    if (c1.moveToFirst()) {
                                        do {
                                            Log.e("BONUS_PRODUCT_NAME:", c1.getString(0));
                                            category_id = c1.getString(0);
                                        } while (c1.moveToNext());
                                    }
                                }

                                c1.close();

                                String expire_date = data.getString("expire_date");

                                if (expire_date.trim().equals("") || expire_date.equalsIgnoreCase("null") || expire_date.equals(" "))
                                    ExpireDate = "null";
                                else
                                    ExpireDate = expire_date;


                                Log.e("ExpireDate: ", ExpireDate);


                                map.put("product_category_id", category_id);
                                map.put("batch_no", data.getString("batch_number"));
                                map.put("expire_date", ExpireDate);
                                map.put("current_inventory_id", "");
                                map.put("product_type_id", data.getString("product_type_id"));

                                Log.e("Map: ", map.toString());

                                //as product has multiple entry of multiple batch it will be inserted one times without duplicate checking
                                db.InsertTable(map, "so_stocks");

                            }

                        }



                    }

                } catch (Exception e) {Log.e("so_stockInven",e.getMessage());}



            } catch (Exception e) {
            }

            return null;
        }

        @Override
        protected void onPostExecute(String file_url) {

            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    Cursor c = db.rawQuery("SELECT * FROM so_stocks");
                    if (StoreResponse.contains("CurrentInventory")) {
                        new AsyncNGO_Institutes_Table().execute();

                    }else if (StoreResponse.contains("is_return_challan_pending")) {
                        progressBar1.setVisibility(View.GONE);
                        loadingName.setText("You have a pending return challan on web.");
                    } else {
                        Log.e("STOCK_STATUS", "STOCK not AVAILABLE from service!!");
                        Log.e("ChallanSize", "" + ChallanSize);
                        Log.e("c.getCount()", c.getCount() + "");

                        Cursor challan = db.rawQuery("SELECT * FROM challan");

                        if (c.getCount() >= 1 || challan.getCount() >= 1) {
                            new AsyncNGO_Institutes_Table().execute();
                        }

                        if (c.getCount() <= 0 && challan.getCount() <= 0) {
                            loadingName.setText("You have no challan or current stock.");
                        }
                        challan.close();
                        c.close();
                    }
                }
            });
            //pDialog.dismiss();
        }

    }

    //................................DOCTOR TYPE.......................................................................

    class DoctorType extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            loadingName.setText("Doctor type Loading.......");
        }


        @Override
        protected String doInBackground(String... args) {

            try {
                String url = URL.get_doctor_type;

                RESPONSE = JsonParse.makeServiceCall(url);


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

                        Log.e("doctor type Response: ", RESPONSE);


                        if (RESPONSE != null) {
                            db.deleteAllRow("doctor_type");
                            JSONObject jsonObj = new JSONObject(RESPONSE);
                            JSONArray jsonArray = jsonObj.getJSONArray("doctor_type");
                            for (int i = 0; i < jsonArray.length(); i++) {
                                JSONObject c = jsonArray.getJSONObject(i);
                                JSONObject data = c.getJSONObject("DoctorType");

                                HashMap<String, String> map = new HashMap<String, String>();
                                map.put("doctor_type_id", data.getString("id"));
                                map.put("type_name", data.getString("title"));
                                db.InsertTable(map, "doctor_type");


                            }
                        } else {
                            Log.e("ServiceHandler", "Couldn't get any data from the url");
                        }
                    } catch (Exception e) {/*Toast.makeText(getApplicationContext(), Constants.SERVER_MESSAGE, 1000).show();*/}
                }
            });

            //Log.e("MatarialConditions:", TempData.MatarialConditions.toString());
            new DoctorDesignation().execute();

        }

    }

    //................................DOCTOR DESIGNATION.........................................

    class DoctorDesignation extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            loadingName.setText("Doctor designation Loading.......");
        }


        @Override
        protected String doInBackground(String... args) {

            try {
                String url = URL.get_doctor_qualification;

                RESPONSE = JsonParse.makeServiceCall(url);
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

                        Log.e("doctor designation: ", RESPONSE);

                        if (RESPONSE != null) {
                            db.deleteAllRow("doctor_qualification");
                            JSONObject jsonObj = new JSONObject(RESPONSE);
                            JSONArray jsonArray = jsonObj.getJSONArray("doctor_qualification");
                            for (int i = 0; i < jsonArray.length(); i++) {
                                JSONObject c = jsonArray.getJSONObject(i);
                                JSONObject data = c.getJSONObject("DoctorQualification");
                                HashMap<String, String> qualificationmap = new HashMap<String, String>();
                                qualificationmap.put("doctor_type_id", data.getString("doctor_type_id"));
                                qualificationmap.put("qualification_id", data.getString("id"));
                                qualificationmap.put("qualification_name", data.getString("title"));

                                Log.e("doctor_qualification:", "" + qualificationmap.toString());
                                db.InsertTable(qualificationmap, "doctor_qualification");
                            }
                        } else {
                            Log.e("ServiceHandler", "Couldn't get any data from the url");
                        }
                    } catch (Exception e) {/*Toast.makeText(getApplicationContext(), Constants.SERVER_MESSAGE, 1000).show();*/}
                }
            });

            new SessionPull().execute();
        }

    }

//................................Session Pull.........................................

    class SessionPull extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            loadingName.setText("Session Loading.......");
        }


        @Override
        protected String doInBackground(String... args) {


            try {
                String url = URL.SessionPull;

                String all = "1";
                String date = "2016-11-01";
                if (!db.GetUpdatedDate("session", "updated_at").equalsIgnoreCase("")) {
                    all = "0";
                    date = db.GetUpdatedDate("session", "updated_at");
                }

                String requestJson = Json_Value.received_products_Json(getPreference("Store_Id"), date, getPreference("SO"), all, MAC_Number);
                Log.e("session requestJson", requestJson);
                RESPONSE = JsonParse.makeServiceCall(url, requestJson);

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

                        Log.e("Session PUll Response: ", RESPONSE);


                        //db.deleteAllRow("doctor_qualification");
                        if (RESPONSE != null) {

                            JSONObject jsonObj = new JSONObject(RESPONSE);
                            JSONArray jsonArray = jsonObj.getJSONArray("sessions");

                            String total_male = "";
                            String total_female = "";

                            for (int i = 0; i < jsonArray.length(); i++) {
                                JSONObject c = jsonArray.getJSONObject(i);
                                JSONObject data = c.getJSONObject("ProgramSession");

                                total_male = data.getString("total_male");
                                total_female = data.getString("total_female");
                                if (total_male == "null") {
                                    total_male = "";
                                }
                                if (total_female == "null") {
                                    total_female = "";
                                }
                                HashMap<String, String> map1 = new HashMap<String, String>();
                                map1.put("session_name", data.getString("name"));
                                map1.put("session_id", data.getString("id"));
                                map1.put("is_held", "0");
                                map1.put("male", total_male);
                                map1.put("female", total_female);
                                map1.put("isPushed", "1");
                                map1.put("isgiftpushed", "0");
                                map1.put("updated_at", data.getString("updated_at"));

                                if (!db.checkDuplicate("session", "session_id", data.getString("id")))
                                    db.InsertTable(map1, "session");
                                else
                                    db.UpdateTable(map1, "session", "session_id", data.getString("id"));

                            }
                        } else {
                            Log.e("ServiceHandler", "Couldn't get any data from the url");
                        }
                    } catch (Exception e) {/*Toast.makeText(getApplicationContext(), Constants.SERVER_MESSAGE, 1000).show();*/}
                }
            });


            new SessionProductPull().execute();
        }

    }


    //................................Session Pull.........................................

    class SessionProductPull extends AsyncTask<String, String, String> {

        String RESPONSE_SessionProductPull = "";

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            loadingName.setText("Session Product Loading.......");
        }


        @Override
        protected String doInBackground(String... args) {


            try {
                String url = URL.SessionProductPull;


                if (getPreference("SessionProductPull").equalsIgnoreCase("NO PREFERENCE")) {
                    String requestJson = Json_Value.NCP_Collection(getPreference("SO"), MAC_Number);
                    Log.e("SessionProductPull", "SessionProductPull: " + requestJson);
                    RESPONSE_SessionProductPull = JsonParse.makeServiceCall(url, requestJson);
                }



				/*String all="1";
				String date="2016-11-01";
				if(!db.GetUpdatedDate("session", "updated_at").equalsIgnoreCase(""))
				{
					all="0";
					date=db.GetUpdatedDate("session", "updated_at");
				}

				String  requestJson = Json_Value.received_products_Json(getPreference("Store_Id"), date, getPreference("SO"),all);
				Log.e("session requestJson", requestJson);
				RESPONSE = JsonParse.makeServiceCall(url, requestJson);*/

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

                        Log.e("Session PUll Response: ", "Session Product: " + RESPONSE_SessionProductPull);


                        //db.deleteAllRow("doctor_qualification");
                        if (RESPONSE_SessionProductPull != null) {

                            JSONObject jsonObj = new JSONObject(RESPONSE_SessionProductPull);
                            JSONArray jsonArray = jsonObj.getJSONArray("session_product");

                            for (int i = 0; i < jsonArray.length(); i++) {
                                JSONObject c = jsonArray.getJSONObject(i);
                                String session_id = c.getString("session_id");
                                String product_id = c.getString("product_id");
                                String quantity = c.getString("quantity");

                                HashMap<String, String> map1 = new HashMap<String, String>();
                                map1.put("session_id", session_id);
                                map1.put("product_id", product_id);
                                map1.put("quantity", quantity);
                                db.InsertTable(map1, "session_product");

                                savePreference("SessionProductPull", "1");
							   /* if(!db.checkDuplicate("session", "session_id", data.getString("id")))
									db.InsertTable(map1, "session");
								else
									db.UpdateTable(map1, "session", "session_id", data.getString("id"));*/

                            }
                        } else {
                            Log.e("ServiceHandler", "Couldn't get any data from the url");
                        }
                    } catch (Exception e) {/*Toast.makeText(getApplicationContext(), Constants.SERVER_MESSAGE, 1000).show();*/}
                }
            });


            new SalesTargetPull().execute();
        }

    }
//................................Sales Target Pull.........................................

    class SalesTargetPull extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            loadingName.setText("Sales Target Loading.......");
        }


        @Override
        protected String doInBackground(String... args) {


            try {
                String url = URL.TargetPull;

				/*String all="1";
				String date="2016-11-01";
				if(!db.GetUpdatedDate("sales_targets", "updated_at").equalsIgnoreCase(""))
				{
					all="0";
					date=db.GetUpdatedDate("sales_targets", "updated_at");
				}*/

                String SalesTarget_updated_at = db.GetUpdatedDate("sales_targets", "updated_at");
                if (SalesTarget_updated_at.equals("")) {
                    SalesTarget_updated_at = "2016-11-01";

                    String requestJson = Json_Value.Target_Json(db.SingleTerritoryId("1"), SalesTarget_updated_at, "1", "1", MAC_Number, getPreference("SO"));
                    Log.e("SalesTargetRequestJson", requestJson);
                    String RESPONSE2 = JsonParse.makeServiceCall(url, requestJson);
                    RESPONSE = RESPONSE2.replaceAll("null", "0.0");

                } else {
                    String requestJson = Json_Value.Target_Json(db.SingleTerritoryId("1"), SalesTarget_updated_at, "1", "0", MAC_Number, getPreference("SO"));
                    Log.e("SalesTargetRequestJson", requestJson);
                    String RESPONSE2 = JsonParse.makeServiceCall(url, requestJson);
                    RESPONSE = RESPONSE2.replaceAll("null", "0.0");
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

                        Log.e("Sales Target PUll: ", RESPONSE);


                        //db.deleteAllRow("doctor_qualification");
                        if (RESPONSE != null) {

                            JSONObject jsonObj = new JSONObject(RESPONSE);
                            JSONArray jsonArray = jsonObj.getJSONArray("target_list");


                            for (int i = 0; i < jsonArray.length(); i++) {
                                JSONObject c = jsonArray.getJSONObject(i);
                                JSONObject data = c.getJSONObject("sales_target");

                                Log.e("--data---", data.toString());

                                String id = data.getString("id");
                                String sale_target_id = data.getString("sale_target_id");
                                String aso_id = data.getString("aso_id");
                                String product_id = data.getString("product_id");
                                String fiscal_year_id = data.getString("fiscal_year_id");
                                String month_id = data.getString("month_id");
                                String updated_at = data.getString("updated_at");
                                String target_quantity = data.getString("target_quantity");
                                String target_amount = data.getString("target_amount");
                                String target_quantity_achievement = data.getString("target_quantity_achievement");
                                String target_amount_achievement = data.getString("target_amount_achievement");

                                Log.e("--id>>>>>>>>>>>>", id);
                                Log.e("sale_target_id: ", sale_target_id);
                                Log.e("--aso_id>>>>>>>>>>", aso_id);
                                Log.e("--product_id>>>>>>", product_id);
                                Log.e("--fiscal_year_id>>>>>", fiscal_year_id);
                                Log.e("--month_id>>>>>>>", month_id);
                                Log.e("--updated_at>>>>>", updated_at);
                                Log.e("---target_quantity>>>>", target_quantity);
                                Log.e("--target_amount>>>>", target_amount);
                                Log.e("target_quantity_achie: ", target_quantity_achievement);
                                Log.e("target_amount_achiev: ", target_amount_achievement);

                                HashMap<String, String> map1 = new HashMap<String, String>();

                                map1.put("sale_target_id", sale_target_id);
                                map1.put("so_id", getPreference("SO"));
                                map1.put("territory_id", getPreference("Territory_Id"));
                                map1.put("fiscal_year_id", fiscal_year_id);
                                map1.put("month_id", month_id);
                                map1.put("product_id", product_id);
                                map1.put("target_quantity", target_quantity);
                                map1.put("achieve_quantity", target_quantity_achievement);
                                map1.put("target_amount", target_amount);
                                map1.put("achieve_amount", target_amount_achievement);
                                map1.put("isPushed", "1");
                                map1.put("updated_at", data.getString("updated_at"));


                                if (!db.checkDuplicate("sales_targets", "_id", id)) {
                                    map1.put("_id", id);

                                    db.InsertTable(map1, "sales_targets");
                                } else
                                    db.UpdateTable(map1, "sales_targets", "_id", id);

                            }
                        } else {
                            Log.e("ServiceHandler", "Couldn't get any data from the url");
                        }
                    } catch (Exception e) {
                    }
                }
            });


            new SOTargetPull().execute();
        }

    }

//................................SO Target Pull.........................................

    class SOTargetPull extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            loadingName.setText("SO Target Loading.......");
        }


        @Override
        protected String doInBackground(String... args) {


            try {
                String url = URL.TargetPull;

				/*String all="1";
				String date="2016-11-01";
				if(!db.GetUpdatedDate("so_targets", "updated_at").equalsIgnoreCase(""))
				{
					all="0";
					date=db.GetUpdatedDate("so_targets", "updated_at");
				}

				String  requestJson = Json_Value.Target_Json(getPreference("Territory_Id"), date, "2",all);
				Log.e("So Target requestJson", requestJson);
				String RESPONSE2 = JsonParse.makeServiceCall(url, requestJson);
				RESPONSE = RESPONSE2.replaceAll("null", "0.0").replaceAll(".00", ".0");*/


                String SoTarget_updated_at = db.GetUpdatedDate("so_targets", "updated_at");
                if (SoTarget_updated_at.equals("")) {
                    SoTarget_updated_at = "2016-11-01";

                    String requestJson = Json_Value.Target_Json(db.SingleTerritoryId("1"), SoTarget_updated_at, "2", "1", MAC_Number, getPreference("SO"));
                    Log.e("So Target requestJson", requestJson);
                    String RESPONSE2 = JsonParse.makeServiceCall(url, requestJson);
                    RESPONSE = RESPONSE2.replaceAll("null", "0.0");

                } else {
                    String requestJson = Json_Value.Target_Json(db.SingleTerritoryId("1"), SoTarget_updated_at, "2", "0", MAC_Number, getPreference("SO"));
                    Log.e("So Target requestJson", requestJson);
                    String RESPONSE2 = JsonParse.makeServiceCall(url, requestJson);
                    RESPONSE = RESPONSE2.replaceAll("null", "0.0");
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

                        Log.e("SO Target PUll: ", RESPONSE);


                        //db.deleteAllRow("doctor_qualification");
                        if (RESPONSE != null) {

                            JSONObject jsonObj = new JSONObject(RESPONSE);
                            JSONArray jsonArray = jsonObj.getJSONArray("target_list");


                            for (int i = 0; i < jsonArray.length(); i++) {
                                JSONObject c = jsonArray.getJSONObject(i);
                                JSONObject data = c.getJSONObject("so_target");

                                Log.e("--data---", data.toString());

                                String id = data.getString("id");
                                String so_target_id = data.getString("sale_target_id");
                                String aso_id = data.getString("aso_id");
                                String fiscal_year_id = data.getString("fiscal_year_id");
                                String month_id = data.getString("month_id");
                                String updated_at = data.getString("updated_at");
                                String outlet_coverage_pharma = data.getString("outlet_coverage_pharma");
                                String outlet_coverage_non_pharma = data.getString("outlet_coverage_non_pharma");
                                String outlet_coverage_pharma_achievement = data.getString("outlet_coverage_pharma_achievement");
                                String outlet_coverage_non_pharma_achievement = data.getString("outlet_coverage_non_pharma_achievement");
                                String effective_call_pharma = data.getString("effective_call_pharma");
                                String effective_call_non_pharma = data.getString("effective_call_non_pharma");
                                String effective_call_pharma_achievement = data.getString("effective_call_pharma_achievement");
                                String effective_call_non_pharma_achievement = data.getString("effective_call_non_pharma_achievement");
                                String session = data.getString("session");
                                String session_achievement = data.getString("session_achievement");
                                String session_participent = data.getString("session_participent");
                                String session_participent_achievement = data.getString("session_participent_achievement");


								/*Log.e("--id---",id);
								Log.e("---so_target_id--",so_target_id);
								Log.e("--aso_id---",aso_id);
								Log.e("--fiscal_year_id---",fiscal_year_id);
								Log.e("--month_id---",month_id);
								Log.e("--updated_at---",updated_at);
								Log.e("---outlet_coverage_pharma--",outlet_coverage_pharma);
								Log.e("--outlet_coverage_non_pharma---",outlet_coverage_non_pharma);
								Log.e("--outlet_coverage_pharma_achievement---",outlet_coverage_pharma_achievement);
								Log.e("--outlet_coverage_non_pharma_achievement---",outlet_coverage_non_pharma_achievement);
								Log.e("--effective_call_pharma---",effective_call_pharma);
								Log.e("--effective_call_non_pharma---",effective_call_non_pharma);
								Log.e("--effective_call_pharma_achievement---",effective_call_pharma_achievement);
								Log.e("--effective_call_non_pharma_achievement---",effective_call_non_pharma_achievement);
								Log.e("--session---",session);
								Log.e("---session_achievement--",session_achievement);
								Log.e("--session_participent---",session_participent);
								Log.e("---session_participent_achievement--",session_participent_achievement);*/


                                HashMap<String, String> map = new HashMap<String, String>();


                                map.put("so_target_id", so_target_id);
                                map.put("so_id", getPreference("SO"));
                                map.put("territory_id", getPreference("Territory_Id"));
                                map.put("type_id", "");
                                map.put("fiscal_year_id", fiscal_year_id);
                                map.put("month_id", month_id);
                                map.put("target_pharma_oc", outlet_coverage_pharma);
                                map.put("achieve_pharma_oc", outlet_coverage_pharma_achievement);
                                map.put("target_non_pharma_oc", outlet_coverage_non_pharma);
                                map.put("achieve_non_pharma_oc", outlet_coverage_non_pharma_achievement);
                                map.put("target_pharma_ec", effective_call_pharma);
                                map.put("achieve_pharma_ec", effective_call_pharma_achievement);
                                map.put("target_non_pharma_ec", effective_call_non_pharma);
                                map.put("achieve_non_pharma_ec", effective_call_non_pharma_achievement);
                                map.put("target_session", session);
                                map.put("achieve_session", session_achievement);
                                map.put("target_participient", session_participent);
                                map.put("achieve_participient", session_participent_achievement);
                                map.put("isPushed", "1");
                                map.put("updated_at", data.getString("updated_at"));


                                if (!db.checkDuplicate("so_targets", "_id", id)) {
                                    map.put("_id", id);

                                    db.InsertTable(map, "so_targets");
                                } else
                                    db.UpdateTable(map, "so_targets", "_id", id);


                            }
                        } else {
                            Log.e("ServiceHandler", "Couldn't get any data from the url");
                        }
                    } catch (Exception e) {
                    }
                }
            });


            new MemoPull().execute();

        }

    }


    //................................Working Memo Pull.........................................

    class MemoPull extends AsyncTask<String, String, String> {

        String RESPONSE;

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            loadingName.setText("Memo Loading.......");
        }


        @Override
        protected String doInBackground(String... args) {

            char Q = '"';

            if (getPreference("MemoPullAllData").equalsIgnoreCase("NO PREFERENCE")) {
                try {
                    String url = URL.Get_Memo_List;


                    String Memo_updated_at = "2016-11-01";

                    String memo_type = "from_app";

                    String requestJson = Json_Value.memo_list_Json(getPreference("SO"), Memo_updated_at, "0", memo_type, MAC_Number);
                    Log.e("Memo_memo_editable_requestJson1", requestJson);
                    RESPONSE = JsonParse.makeServiceCall(url, requestJson);


                } catch (Exception e) {
                }
                try {

                    Log.e("Memo PUll Responsefrom_app: ", RESPONSE);


                    //db.deleteAllRow("doctor_qualification");
                    if (RESPONSE != null) {

                        JSONObject jsonObj = new JSONObject(RESPONSE);
                        JSONArray jsonArray = jsonObj.getJSONArray("memo_list");

                        MemoPushHelper mp = new MemoPushHelper(LoginActivity.this);
                       // mp.processMemo();

                        for (int i = 0; i < jsonArray.length(); i++) {
                            JSONObject c = jsonArray.getJSONObject(i);
                            JSONObject data = c.getJSONObject("Memo");

//								String id = data.getString("id");
                            String memo_no = data.getString("memo_no");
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
                            String start_time =  data.has(Constants.MEMO_START_TIME)? data.getString(Constants.MEMO_START_TIME) : "";
                            String end_time =data.has(Constants.MEMO_END_TIME)? data.getString(Constants.MEMO_END_TIME) : "";
                            String total_discount = "";
                            if (data.has("total_discount")) ;
                            total_discount = data.getString("total_discount");


//								Log.e("--id+++",id);
                            Log.e("--memo_no+++", memo_no);
                            Log.e("--memo_date+++", memo_date);
                            Log.e("--sales_person_id+++", sales_person_id);
                            Log.e("--outlet_id+++", outlet_id);
                            Log.e("--market_id+++", market_id);
                            Log.e("--territory_id+++", territory_id);
                            Log.e("--gross_value+++", gross_value);
                            Log.e("--adjustment_amount+++", adjustment_amount);
                            Log.e("--adjustment_note+++", adjustment_note);
                            Log.e("--cash_recieved+++", cash_recieved);
                            Log.e("--credit_amount+++", credit_amount);
                            Log.e("--latitude+++", latitude);
                            Log.e("--longitude+++", longitude);
                            Log.e("--action+++", action);
                            Log.e("--updated_at+++", updated_at);
                            Log.e("--from_app+++", from_app);


                            String memoDetails2 = data.getString("memo_details");
                            String memoDetails = memoDetails2.substring(1, memoDetails2.length() - 1);
                            String memo_details = "{" + Q + "memo_list2" + Q + ":[" + memoDetails + "]}";

                            Log.e("memo_details : ", memo_details);

                            JSONObject jsonObj_deatails = new JSONObject(memo_details);
                            JSONArray jsonArray_deatails = jsonObj_deatails.getJSONArray("memo_list2");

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
                                map.put(Constants.MEMO_START_TIME, start_time);
                                map.put(Constants.MEMO_END_TIME, end_time);
                                map.put("for_memo_delete", "1");
                                map.put("editable", "0");

                                map.put("isPushed", "1");
                                map.put("isDistibutor", isDist);
                                map.put("total_discount", total_discount);
                                map.put("updated_at", updated_at);
                                map.put("memoSync", "1");
                                db.InsertTable(map, "memos");


                                for (int j = 0; j < jsonArray_deatails.length(); j++) {
                                    JSONObject D = jsonArray_deatails.getJSONObject(j);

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
                                    String discount_type = "", policy_type = "", discount_amount = "", Unit_id = "", policy_id = "", selected_set = "", provided_qty="",virtual_product_id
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

                                    if (D.has("virtual_product_id"))
                                        virtual_product_id = D.getString("virtual_product_id");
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
                                    map1.put("virtual_product_id", virtual_product_id);
                                    map1.put("updated_at", updated_at);
                                    map1.put("selected_set", selected_set);
                                    map1.put("provided_qty", provided_qty);
                                    db.InsertTable(map1, "memo_details");


                                }


                            }


                        }
                        savePreference("MemoPullAllData", "1");
//							UpdateSoStock(memo_no);

                        if (getPreference("UpdateVanStockFromSoStock").equalsIgnoreCase("NO PREFERENCE")) {
                            UpdateVanStockFromSoStock();
                        }

                    } else {
                        Log.e("ServiceHandler", "Couldn't get any data from the url");
                    }
                } catch (Exception e) {
                    Log.e("jsonexp", e.getMessage());
                }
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


            new MemoEdiablePull().execute();


        }

    }


    //................................Working Memo Pull.........................................

    class MemoEdiablePull extends AsyncTask<String, String, String> {

        String RESPONSE;

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            loadingName.setText("Editable Memo Loading.......");
        }


        @Override
        protected String doInBackground(String... args) {

            char Q = '"';

            if (!getPreference("MemoPullAllData").equalsIgnoreCase("NO PREFERENCE")) {
                try {
                    String url = URL.Get_Memo_List;


                    String Memo_updated_at = "2016-11-01";

                    String memo_type = "memo_editable";

                    String requestJson = Json_Value.memo_list_Json(getPreference("SO"), Memo_updated_at, "0", memo_type, MAC_Number);
                    Log.e("Memo_memo_editable_requestJson", requestJson);
                    RESPONSE = JsonParse.makeServiceCall(url, requestJson);


                } catch (Exception e) {
                }
            }


            return null;
        }

        @Override
        protected void onPostExecute(String file_url) {

            runOnUiThread(new Runnable() {
                @Override
                public void run() {

                    try {

                        Log.e("MemoeditablePUllmemo_editable: ", RESPONSE);


                        //db.deleteAllRow("doctor_qualification");
                        if (RESPONSE != null) {

                            JSONObject jsonObj = new JSONObject(RESPONSE);
                            JSONArray jsonArray = jsonObj.getJSONArray("memo_list");


                            for (int i = 0; i < jsonArray.length(); i++) {
                                JSONObject c = jsonArray.getJSONObject(i);
                                JSONObject data = c.getJSONObject("Memo");

//								String id = data.getString("id");
                                String memo_no = data.getString("memo_no");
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
                                String start_time =  data.has(Constants.MEMO_START_TIME)? data.getString(Constants.MEMO_START_TIME) : "";
                                String end_time =data.has(Constants.MEMO_END_TIME)? data.getString(Constants.MEMO_END_TIME) : "";
                                String total_discount = "";
                                if (data.has("total_discount")) ;
                                total_discount = data.getString("total_discount");

//								Log.e("--id+++",id);
                                Log.e("--memo_no+++", memo_no);
                                Log.e("--memo_date+++", memo_date);
                                Log.e("--sales_person_id+++", sales_person_id);
                                Log.e("--outlet_id+++", outlet_id);
                                Log.e("--market_id+++", market_id);
                                Log.e("--territory_id+++", territory_id);
                                Log.e("--gross_value+++", gross_value);
                                Log.e("--adjustment_amount+++", adjustment_amount);
                                Log.e("--adjustment_note+++", adjustment_note);
                                Log.e("--cash_recieved+++", cash_recieved);
                                Log.e("--credit_amount+++", credit_amount);
                                Log.e("--latitude+++", latitude);
                                Log.e("--longitude+++", longitude);
                                Log.e("--action+++", action);
                                Log.e("--updated_at+++", updated_at);
                                Log.e("--from_app+++", from_app);


                                String memoDetails2 = data.getString("memo_details");
                                String memoDetails = memoDetails2.substring(1, memoDetails2.length() - 1);
                                String memo_details = "{" + Q + "memo_list2" + Q + ":[" + memoDetails + "]}";

                                Log.e(" memo_details: ", memo_details);

                                JSONObject jsonObj_deatails = new JSONObject(memo_details);
                                JSONArray jsonArray_deatails = jsonObj_deatails.getJSONArray("memo_list2");
                                savePreference("editableMemo", getEditablePreference("editableMemo") + memo_no + ",");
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
                                    map.put(Constants.MEMO_START_TIME, start_time);
                                    map.put(Constants.MEMO_END_TIME, end_time);
                                    map.put("editable", "1");
                                    map.put("isPushed", "1");
                                    map.put("isDistibutor", isDist);
                                    map.put("total_discount", total_discount);
                                    map.put("updated_at", updated_at);
                                    map.put("memoSync", "1");
                                    db.InsertTable(map, "memos");


                                    for (int j = 0; j < jsonArray_deatails.length(); j++) {
                                        JSONObject D = jsonArray_deatails.getJSONObject(j);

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
                                        // String price_id=D.getString("price_id"); // added 21 April 2021
                                        // String combination_id=D.getString("combination_id"); //added 21 April 2021

                                        String discount_type = "", policy_type = "", discount_amount = "", Unit_id = "", policy_id = "", selected_set = "", provided_qty = "",virtual_product_id = "";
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

                                        if (D.has("virtual_product_id"))
                                            virtual_product_id = D.getString("virtual_product_id");

//										Log.e("----iD---", iD);
										/*Log.e("----memo_id---", memo_id);
										Log.e("----product_id---", product_id);
										Log.e("----measurement_unit_id---", measurement_unit_id);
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
                                        map1.put("vat", vat); //
                                        map1.put("bonus_id", "");
                                        map1.put("memo_date", memo_date);
                                        map1.put("is_bonus", is_bonus);
                                        map1.put("discount_type", discount_type);
                                        map1.put("policy_type", policy_type);
                                        map1.put("discount_amount", discount_amount);
                                        map1.put("policy_id", policy_id);
                                        map1.put("Unit_id", Unit_id);
                                        map1.put("virtual_product_id", virtual_product_id);
                                        // map1.put("combination_id", combination_id);
                                        map1.put("updated_at", updated_at);

                                        map1.put("selected_set", selected_set);
                                        map1.put("provided_qty", provided_qty);
                                        db.InsertTable(map1, "memo_details");

                                    }


                                } else {
                                    String updateQuery_EdiableMemo = "UPDATE memos SET editable= 1, for_memo_delete = 1 WHERE memo_no='" + memo_no + "'";
                                    Log.e("UPDATE QUERY", "updateQuery_EdiableMemo: " + updateQuery_EdiableMemo);
                                    db.excQuery(updateQuery_EdiableMemo);
                                }


                            }
                            savePreference("MemoPullAllData", "1");
//							UpdateSoStock(memo_no);

                            if (getPreference("UpdateVanStockFromSoStock").equalsIgnoreCase("NO PREFERENCE")) {
                                UpdateVanStockFromSoStock();
                            }

                        } else {
                            Log.e("ServiceHandler", "Couldn't get any data from the url");
                        }
                    } catch (Exception e) {/*Toast.makeText(getApplicationContext(), Constants.SERVER_MESSAGE, 1000).show();*/}
                }
            });


            new BonusPartyPull().execute();


        }

    }

    //................................Bonus Pary Pull.........................................

    class BonusPartyPull extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            loadingName.setText("Bonus Party Loading.......");
        }


        @Override
        protected String doInBackground(String... args) {


            try {
                String url = URL.BonusParty;

                String requestJson = Json_Value.Bonus_Json(db.SingleTerritoryId("1"), "2016-11-01", "1", MAC_Number, getPreference("SO"));
                Log.e("Bonus requestJson", requestJson+" "+url);
                RESPONSE = JsonParse.makeServiceCall(url, requestJson);
                Log.e("BonusRESPONSE", RESPONSE);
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

                        Log.e("Bonus Party PUll: ", RESPONSE);


                        //db.deleteAllRow("doctor_qualification");
                        if (RESPONSE != null) {

                            JSONObject jsonObj = new JSONObject(RESPONSE);
                            JSONArray jsonArray = jsonObj.getJSONArray("bonus_target");
                            JSONArray jsonArrayfiscal_years = jsonObj.getJSONArray("fiscal_years");
                            db.excQuery("delete from fiscal_years");
                            for (int i = 0; i < jsonArrayfiscal_years.length(); i++) {
                                JSONObject data = jsonArrayfiscal_years.getJSONObject(i);
                                HashMap<String, String> map1 = new HashMap<String, String>();

                                map1.put("fiscal_year_id", data.getString("fiscal_year_id"));
                                map1.put("fiscal_year_code", data.getString("fiscal_year_code"));
                                db.InsertTable(map1, "fiscal_years");
                            }


                            for (int i = 0; i < jsonArray.length(); i++) {
                                JSONObject c = jsonArray.getJSONObject(i);
                                JSONObject data = c.getJSONObject("product_bonus_target");

                                String market_id = data.getString("market_id");
                                String outlet_id = data.getString("outlet_id");
                                String bonus_party_id = data.getString("bonus_party_id");
                                String product_id = data.getString("product_id");
                                String target_quantity = data.getString("target_quantity");
                                String achieve_quantity = data.getString("achieve_quantity");
                                String stamp = data.getString("stamp");


                                Log.e("---market_id--", market_id);
                                Log.e("--outlet_id---", outlet_id);
                                Log.e("--bonus_party_id---", bonus_party_id);
                                Log.e("--product_id---", product_id);
                                Log.e("--target_quantity---", target_quantity);
                                Log.e("--achieve_quantity---", achieve_quantity);
                                Log.e("---stump--", stamp);


                                HashMap<String, String> map1 = new HashMap<String, String>();
                                map1.put("so_id", getPreference("SO"));
                                map1.put("market_id", market_id);
                                map1.put("outlet_id", outlet_id);
                                map1.put("bonus_party_id", bonus_party_id);
                                map1.put("product_id", product_id);
                                map1.put("target_quantity", target_quantity);
                                map1.put("achieve_quantity", achieve_quantity);
                                map1.put("fiscal_year_id", data.getString("fiscal_year_id"));
                                map1.put("call_quantity", "");
                                map1.put("stump", stamp);
                                map1.put("isPushed", "1");
                                map1.put("updated_at", "2016-11-01");

                                if (!db.checkDuplicateForBonus("bonus_party", product_id, outlet_id, bonus_party_id))
                                    db.InsertTable(map1, "bonus_party");
                                else
                                    db.UpdateForBonus(map1, "bonus_party", product_id, outlet_id, bonus_party_id);

                            }
                        } else {
                            Log.e("ServiceHandler", "Couldn't get any data from the url");
                        }
                    } catch (Exception e) {
                    }
                }
            });


            new Get_NCP_Collection().execute();

        }

    }


    //...............................Get_NCP_Collection........................................

    class Get_NCP_Collection extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            loadingName.setText("NCP Collection Loading.......");
        }


        @Override
        protected String doInBackground(String... args) {

            if (getPreference("ncp_collection_pulled").equalsIgnoreCase("NO PREFERENCE")) {
                try {
                    String url = URL.Get_NCPCOLLECTION;

                    String requestJson = Json_Value.NCP_Collection(getPreference("SO"), MAC_Number);
                    Log.e("NCP COLLECTION Json", requestJson);
                    RESPONSE = JsonParse.makeServiceCall(url, requestJson);

                } catch (Exception e) {
                }
            }
            return null;
        }

        @Override
        protected void onPostExecute(String file_url) {

            runOnUiThread(new Runnable() {
                @Override
                public void run() {

                    try {

                        Log.e("NCP COLLECTION PUll: ", "++NCP COLLECTION PUll: +++ " + RESPONSE);


                        if (RESPONSE != null) {


                            JSONObject jsonObj = new JSONObject(RESPONSE);
                            JSONArray jsonArray = jsonObj.getJSONArray("ncp_collection");

                            for (int i = 0; i < jsonArray.length(); i++) {
                                JSONObject data = jsonArray.getJSONObject(i);

                                String so_id = data.getString("so_id");
                                String market_id = data.getString("market_id");
                                String outlet_id = data.getString("outlet_id");
                                String challan_no = data.getString("challan_no");
                                String challan_date = data.getString("challan_date");
                                String product_id = data.getString("product_id");
                                String batch_no = data.getString("batch_no");
                                String exp_date = data.getString("exp_date");
                                String unit_id = data.getString("unit_id");
                                String product_category_id = data.getString("product_category_id");
                                double collected_qty = (data.get("collected_qty")==null)? 0.00 : data.getDouble("collected_qty");
                                double return_qty = data.getDouble("return_qty");
                                String remarks = data.getString("remarks");
                                String remarks_type = data.has("ncp_type_id")?data.getString("ncp_type_id"):"";
                                String isPushed = data.getString("isPushed");
                                String updated_at = data.getString("updated_at");

                                String _unit_id = "";

                                if (unit_id.equalsIgnoreCase("null"))
                                    _unit_id = "";
                                else
                                    _unit_id = unit_id;

                                Log.e("---market_id--", market_id);
                                Log.e("--outlet_id---", outlet_id);
                                Log.e("--challan_no---", challan_no);
                                Log.e("--challan_date---", challan_date);
                                Log.e("--product_id---", product_id);
                                Log.e("--batch_no---", batch_no);
                                Log.e("---exp_date--", exp_date);
                                Log.e("--unit_id---", _unit_id);
                                Log.e("product_category_id: ", product_category_id);
                                Log.e("--collected_qty---", "" + collected_qty);
                                Log.e("---return_qty--", "" + return_qty);
                                Log.e("--remarks---", remarks);
                                Log.e("--isPushed---", isPushed);
                                Log.e("--updated_at---", updated_at);


									 /* String CREATE_PRODUCT_RETURNS_NCB = "CREATE TABLE IF NOT EXISTS " + TABLE_PRODUCT_RETURNS_NCB + "("
			                        + "_id" + " INTEGER PRIMARY KEY," +
			                        "so_id" + " INTEGER,"    +
			                        "market_id" + " VARCHAR,"    +
			                        "outlet_id" + " INTEGER,"    +
			                        "challan_no" + " VARCHAR,"    +
			                        "challan_date" + " DATE,"    +
			                        "product_id" + " INTEGER,"    +
			                        "quantity" + " DOUBLE,"    +
			                        "provide_quantity" + " DOUBLE,"    +
			                        "unit" + " INTEGER,"    +
			                        "batch_no" + " VARCHAR,"    +
			                        "expire_date" + " DATE,"    +
			                        "product_category_id" + " INTEGER,"    +
			                        "remarks" + " VARCHAR,"    +
			                        "isPushed" + " INTEGER,"+
			                        "updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" +")";
			                db.execSQL(CREATE_PRODUCT_RETURNS_NCB);*/

                                //if (return_qty - collected_qty != 0.00) {
                                    HashMap<String, String> map1 = new HashMap<String, String>();
                                    map1.put("so_id", so_id);
                                    map1.put("market_id", market_id);
                                    map1.put("outlet_id", outlet_id);
                                    map1.put("challan_no", challan_no);
                                    map1.put("challan_date", challan_date);
                                    map1.put("product_id", product_id);
                                    map1.put("quantity", "" + collected_qty);
                                    map1.put("provide_quantity", "" + return_qty);
                                    map1.put("unit", _unit_id);
                                    map1.put("batch_no", batch_no);
                                    map1.put("expire_date", exp_date);
                                    map1.put("product_category_id", product_category_id);
                                    map1.put("remarks", remarks);
                                    map1.put("remarks_type", remarks_type);
                                    map1.put("isPushed", "1");
                                    map1.put("isStored", "1");
                                    if (return_qty>0)
                                    map1.put("isReplaced", "1");
                                    else
                                     map1.put("isReplaced", "0");
                                    map1.put("updated_at", updated_at);

                                    db.InsertTable(map1, "ncp_returns");
                                //}


                                //if(!db.checkDuplicateForNCP_Collection("ncp_returns", product_id, batch_no, exp_date, outlet_id, challan_no))
//										db.InsertTable(map1, "ncp_returns");
                                //else
                                //db.UpdateForNCP_Collection(map1,"ncp_returns", product_id, batch_no, exp_date, outlet_id, challan_no);

                                savePreference("ncp_collection_pulled", "1");

                            }
                        } else {
                            Log.e("ServiceHandler", "Couldn't get any data from the url");
                        }
                    } catch (Exception e) {
                        Log.e("ncp_returns_exc", "Couldn't get any data from the url"+e.getLocalizedMessage());
                    }
                }
            });



            new Get_NCP_Stocks().execute();
        }

    }


    //...............................Get_NCP_Stocks........................................

    class Get_NCP_Stocks extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            loadingName.setText("NCP Stocks Loading.......");
        }


        @Override
        protected String doInBackground(String... args) {

            if (getPreference("ncp_stocks_pulled").equalsIgnoreCase("NO PREFERENCE")) {

                try {
                    String url = URL.Get_NCP_STOCK;

                    String requestJson = Json_Value.NCP_Collection(getPreference("SO"), MAC_Number);
                    Log.e("NCP Stocks requestJson", requestJson);
                    RESPONSE = JsonParse.makeServiceCall(url, requestJson);

                } catch (Exception e) {
                }
            }

            return null;
        }

        @Override
        protected void onPostExecute(String file_url) {

            runOnUiThread(new Runnable() {
                @Override
                public void run() {

                    try {

                        Log.e("NCP Stocks PUll: ", RESPONSE);


                        if (RESPONSE != null) {


                            JSONObject jsonObj = new JSONObject(RESPONSE);
                            JSONArray jsonArray = jsonObj.getJSONArray("ncp_so_stock");

                            for (int i = 0; i < jsonArray.length(); i++) {
                                JSONObject data = jsonArray.getJSONObject(i);

                                String so_id = data.getString("so_id");
                                String current_inventory_id = data.getString("current_inventory_id");
                                String product_id = data.getString("product_id");
                                String batch_number = data.getString("batch_number");
                                String expire_date = data.getString("expire_date");
                                String m_unit = data.getString("m_unit");
                                String qty = data.getString("qty");
                                String product_category_id = data.getString("product_category_id");
                                String product_type_id = data.getString("product_type_id");
                                String updated_at = data.getString("updated_at");


									/*String _unit_id="";

									if(unit_id.equalsIgnoreCase("null"))
										_unit_id = "";
									else
										_unit_id = unit_id;*/

                                Log.e("---so_id--", so_id);
                                Log.e("current_inventory_id: ", current_inventory_id);
                                Log.e("--product_id---", product_id);
                                Log.e("--batch_number---", batch_number);
                                Log.e("--expire_date---", expire_date);
                                Log.e("---m_unit--", m_unit);
                                Log.e("--qty---", qty);
                                Log.e("--updated_at---", updated_at);


                                HashMap<String, String> map1 = new HashMap<String, String>();
                                map1.put("so_id", so_id);
                                map1.put("product_id", product_id);
                                map1.put("quantity", qty);
                                map1.put("unit", m_unit);
                                map1.put("product_category_id", product_category_id);
                                map1.put("batch_no", batch_number);
                                map1.put("expire_date", expire_date);
                                map1.put("current_inventory_id", current_inventory_id);
                                map1.put("product_type_id", product_type_id);
                                map1.put("isStored", "1");
                                map1.put("updated_at", updated_at);

                                //if(!db.checkDuplicateForNCP_Collection("ncp_returns", product_id, batch_no, exp_date, outlet_id, challan_no))
                                db.InsertTable(map1, "ncp_stocks");
                                //else
                                //db.UpdateForNCP_Collection(map1,"ncp_returns", product_id, batch_no, exp_date, outlet_id, challan_no);

                                savePreference("ncp_stocks_pulled", "1");

                            }
                        } else {
                            Log.e("ServiceHandler", "Couldn't get any data from the url");
                        }
                    } catch (Exception e) {
                    }
                }
            });


            new Get_DoctorVisitHistory().execute();
        }

    }


    //...............................Get_DoctorVisitHistory........................................

    class Get_DoctorVisitHistory extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            loadingName.setText("Doctor Visit Loading.......");
        }


        @Override
        protected String doInBackground(String... args) {

            if (getPreference("DoctorVisitHistory").equalsIgnoreCase("NO PREFERENCE")) {
                try {
                    String url = URL.GET_DOCTOR_VISIT_HISTORY;

                    String requestJson = Json_Value.NCP_Collection(getPreference("SO"), MAC_Number);
                    Log.e("DOCTOR VISIT HISTORY:", requestJson);
                    RESPONSE = JsonParse.makeServiceCall(url, requestJson);

                } catch (Exception e) {
                }
            }


            return null;
        }

        @Override
        protected void onPostExecute(String file_url) {

            runOnUiThread(new Runnable() {
                @Override
                public void run() {

                    try {

                        Log.e("DOCTOR VISIT HISTORY: ", "DOCTOR VISIT HISTORY: " + RESPONSE);


                        if (RESPONSE != null) {


                            JSONObject jsonObj = new JSONObject(RESPONSE);
                            JSONArray jsonArray = jsonObj.getJSONArray("doctor_visit_list");

                            for (int i = 0; i < jsonArray.length(); i++) {
                                JSONObject data = jsonArray.getJSONObject(i);

                                String territory_id = data.getString("territory_id");
                                String market_id = data.getString("market_id");
                                String doctor_id = data.getString("doctor_id");
                                String visit_date = data.getString("visit_date");
                                String latitude = data.getString("latitude");
                                String longitude = data.getString("longitude");
                                String created_at = data.getString("created_at");
                                String created_by = data.getString("created_by");
                                String action = data.getString("action");
                                String visit_date_time = data.getString("visit_date_time");
                                String place_of_visit = data.getString("place_of_visit");
                                String night_halting = data.getString("night_halting");
                                String clinic_name = data.getString("clinic_name");
                                String outlet_id = data.getString("outlet_id");
                                String visit_id = data.getString("id");

                                if (clinic_name.equalsIgnoreCase(""))
                                    clinic_name = "Select Chamber/Clinic";

                                Log.e("---territory_id--", territory_id);
                                Log.e("--market_id---", market_id);
                                Log.e("--doctor_id---", doctor_id);
                                Log.e("---visit_date--", visit_date);
                                Log.e("--latitude---", latitude);
                                Log.e("--longitude---", longitude);
                                Log.e("--created_at---", created_at);
                                Log.e("--created_by---", created_by);
                                Log.e("---action--", action);
                                Log.e("---visit_date_time--", visit_date_time);
                                Log.e("---place_of_visit--", place_of_visit);
                                Log.e("---night_halting--", night_halting);
                                Log.e("---clinic_name--", clinic_name);
                                Log.e("---outlet_id--", outlet_id);
                                Log.e("---visit_id--", visit_id);


                                HashMap<String, String> map1 = new HashMap<String, String>();
                                map1.put("so_id", getPreference("SO"));
                                map1.put("territory_id", territory_id);
                                map1.put("place_of_visit", place_of_visit);
                                map1.put("night_halting", night_halting);
                                map1.put("market_id", market_id);
                                map1.put("pharmacy_id", outlet_id);
                                map1.put("clinic_name", clinic_name);
                                map1.put("doctor_id", doctor_id);
                                map1.put("visit_id", visit_id);
                                map1.put("date", visit_date);
                                map1.put("visit_date_time", visit_date_time);
                                map1.put("lati", latitude);
                                map1.put("longi", longitude);
                                map1.put("isPushed", "1");
                                map1.put("isgiftpushed", "");
                                db.InsertTable(map1, "doctor_visit");


                                String Details2 = data.getString("visit_details");
                                String Details = Details2.substring(1, Details2.length() - 1);
                                String details = "{" + Q + "doctor_visit_details" + Q + ":[" + Details + "]}";

                                Log.e("details: ", details);

                                JSONObject jsonObj_deatails = new JSONObject(details);
                                JSONArray jsonArray_deatails = jsonObj_deatails.getJSONArray("doctor_visit_details");

                                for (int j = 0; j < jsonArray_deatails.length(); j++) {
                                    JSONObject D = jsonArray_deatails.getJSONObject(j);


                                    String product_id = D.getString("product_id");
                                    String product_type = D.getString("product_type");
                                    String product_qty = D.getString("quantity");


                                    Log.e("--product_id---", product_id);
                                    Log.e("--product_type---", product_type);
                                    Log.e("---product_qty--", product_qty);


                                    HashMap<String, String> map = new HashMap<String, String>();
                                    map.put("so_id", getPreference("SO"));
                                    map.put("visit_id", visit_id);
                                    map.put("product_id", product_id);
                                    map.put("product_type", product_type);
                                    map.put("product_qty", product_qty);
                                    db.InsertTable(map, "doctor_details");


                                }

//									savePreference("DoctorVisitHistory", "1");

                            }
                        } else {
                            Log.e("ServiceHandler", "Couldn't get any data from the url");
                        }

                        savePreference("DoctorVisitHistory", "1");


                    } catch (Exception e) {
                    }
                }
            });


            new Get_DoctorVisitPlan().execute();
        }

    }

    //...............................Get_DoctorVisitHistory........................................

    class Get_DoctorVisitPlan extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            loadingName.setText("Doctor Visit Plan Loading.......");
        }


        @Override
        protected String doInBackground(String... args) {

            if (getPreference("DoctorVisitPlan").equalsIgnoreCase("NO PREFERENCE")) {
                try {
                    String url = URL.GET_DOCTOR_VISIT_PLAN;

                    String requestJson = Json_Value.NCP_Collection(getPreference("SO"), MAC_Number);
                    Log.e("GET DOCTOR VISIT PLAN: ", requestJson);
                    RESPONSE = JsonParse.makeServiceCall(url, requestJson);

                } catch (Exception e) {
                }
            }


            return null;
        }

        @Override
        protected void onPostExecute(String file_url) {

            runOnUiThread(new Runnable() {
                @Override
                public void run() {

                    try {

                        Log.e("DOCTOR VISIT  PUll: ", "DOCTOR VISIT  PUll: " + RESPONSE);


                        if (RESPONSE != null) {


                            JSONObject jsonObj = new JSONObject(RESPONSE);
                            JSONArray jsonArray = jsonObj.getJSONArray("user_doctor_visit_plan_list");

                            for (int i = 0; i < jsonArray.length(); i++) {
                                JSONObject data = jsonArray.getJSONObject(i);

                                String territory_id = data.getString("territory_id");
                                String market_id = data.getString("market_id");
                                String doctor_id = data.getString("doctor_id");
                                String visit_plan_date = data.getString("visit_plan_date");


                                Log.e("---territory_id--", territory_id);
                                Log.e("--market_id---", market_id);
                                Log.e("--doctor_id---", doctor_id);
                                Log.e("---visit_plan_date--", visit_plan_date);


                                HashMap<String, String> map1 = new HashMap<String, String>();
                                map1.put("territory_id", territory_id);
                                map1.put("market_id", market_id);
                                map1.put("doctor_id", doctor_id);
                                map1.put("visit_plan_date", visit_plan_date);
                                db.InsertTable(map1, "doctor_visit_plan");


//									savePreference("DoctorVisitPlan", "1");

                            }
                        } else {
                            Log.e("ServiceHandler", "Couldn't get any data from the url");
                        }

                        savePreference("DoctorVisitPlan", "1");


                    } catch (Exception e) {
                    }
                }
            });

            new Get_GiftIssues().execute();

        }

    }


    //...............................Get_GiftIssues........................................

    class Get_GiftIssues extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            loadingName.setText("Gift Issues Loading.......");
        }


        @Override
        protected String doInBackground(String... args) {
            RESPONSE = "";

            if (getPreference("PullGiftIssues").equalsIgnoreCase("NO PREFERENCE")) {
                try {
                    String url = URL.GET_GIFT_ISSUE;

                    String requestJson = Json_Value.NCP_Collection(getPreference("SO"), MAC_Number);
                    Log.e("Gift Issues requestJson", requestJson);
                    RESPONSE = JsonParse.makeServiceCall(url, requestJson);

                } catch (Exception e) {
                }
            }
            try {

                Log.e("Gift Issues PUll: ", "Gift Issues PUll: " + RESPONSE);


                if (RESPONSE != null) {


                    JSONObject jsonObj = new JSONObject(RESPONSE);
                    JSONArray jsonArray = jsonObj.getJSONArray("gift_issue");

                    for (int i = 0; i < jsonArray.length(); i++) {
                        JSONObject data = jsonArray.getJSONObject(i);

                        String gift_issue_id = data.getString("id");
                        String memo_no = data.getString("memo_no");
                        String so_id = data.getString("so_id");
                        String gift_for = data.getString("gift_for");
                        String outlet_id = data.getString("outlet_id");
                        String date = data.getString("date");
                        String created_at = data.getString("created_at");
                        String created_by = data.getString("created_by");


                        Log.e("---gift_issue_id--", gift_issue_id);
                        Log.e("--memo_no---", memo_no);
                        Log.e("--outlet_id---", outlet_id);
                        Log.e("--date---", date);
                        Log.e("---created_by--", created_by);
                        Log.e("---so_id--", so_id);

                        if (gift_for.equals("1")) {
                            HashMap<String, String> map1 = new HashMap<String, String>();
                            map1.put("so_id", so_id);
                            map1.put("outlet_id", outlet_id);
                            map1.put("gift_issue_id", gift_issue_id);
                            map1.put("gift_issued_by", created_by);
                            map1.put("gift_issue_date", date);
                            map1.put("memo_no", memo_no);
                            map1.put("isPushed", "1");
                            db.InsertTable(map1, "gift_issue");


                            String Details2 = data.getString("gift_issue_detail");
                            String Details = Details2.substring(1, Details2.length() - 1);
                            String details = "{" + Q + "gift_issue_details" + Q + ":[" + Details + "]}";

                            Log.e("details: ", details);

                            JSONObject jsonObj_deatails = new JSONObject(details);
                            JSONArray jsonArray_deatails = jsonObj_deatails.getJSONArray("gift_issue_details");

                            for (int j = 0; j < jsonArray_deatails.length(); j++) {
                                JSONObject D = jsonArray_deatails.getJSONObject(j);


                                String product_id = D.getString("product_id");
//											String product_type = D.getString("product_type");
                                String quantity = D.getString("quantity");

                                Log.e("--product_id---", product_id);
                                Log.e("---quantity--", quantity);

                                HashMap<String, String> map = new HashMap<String, String>();
                                map.put("gift_issue_id", gift_issue_id);
                                map.put("product_id", product_id);
//											map.put("product_type", product_type);
                                map.put("quantity", quantity);
                                db.InsertTable(map, "gift_issue_details");

                            }

//										savePreference("PullGiftIssues", "1");
                        }


                    }
                } else {
                    Log.e("ServiceHandler", "Couldn't get any data from the url");
                }
                savePreference("PullGiftIssues", "1");
            } catch (Exception e) {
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


            new Get_Deposit().execute();

        }

    }


    //...............................Get_Deposit........................................

    class Get_Deposit extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            loadingName.setText("Get Deposit Loading.......");
        }


        @Override
        protected String doInBackground(String... args) {

            if (getPreference("Get_Deposit11111").equalsIgnoreCase("NO PREFERENCE")) {
                try {
                    String url = URL.GET_DEPOSIT_LIST;

                    String requestJson = Json_Value.NCP_Collection(getPreference("SO"), MAC_Number);
                    Log.e("Deposit requestJson", requestJson);
                    RESPONSE = JsonParse.makeServiceCall(url, requestJson);

                    Log.e("Deposit PUll", "Deposit PUll Response:" + RESPONSE);

                } catch (Exception e) {
                }
            }


            return null;
        }

        @Override
        protected void onPostExecute(String file_url) {

            runOnUiThread(new Runnable() {
                @Override
                public void run() {

                    try {

                        Log.e("Deposit PUll Response: ", "Deposit PUll Response: " + RESPONSE);


                        if (RESPONSE != null) {


                            JSONObject jsonObj = new JSONObject(RESPONSE);
                            JSONArray jsonArray = jsonObj.getJSONArray("deposit_list");

                            for (int i = 0; i < jsonArray.length(); i++) {
                                JSONObject data = jsonArray.getJSONObject(i);

                                String id = data.getString("id");
                                String memo_id = data.getString("memo_id");
                                String sales_person_id = data.getString("sales_person_id");
                                String deposit_amount = data.getString("deposit_amount");
                                String deposit_date = data.getString("deposit_date");
                                String type = data.getString("type");
                                String instrument_type = data.getString("instrument_type");
                                String instrument_ref_no = data.getString("instrument_ref_no");
                                String bank_branch_id = data.getString("bank_branch_id");
                                String slip_no = data.getString("slip_no");
                                String instrument_clearing_status = data.getString("instrument_clearing_status");
                                String week_id = data.getString("week_id");
                                String fiscal_year_id = data.getString("fiscal_year_id");
                                String month_id = data.getString("month_id");
                                String remarks = data.getString("remarks");
                                String created_at = data.getString("created_at");
                                String action = data.getString("action");
                                String payment_id = data.getString("payment_id");

                                Log.e("id ", id);
                                Log.e("memo_id ", memo_id);
                                Log.e("sales_person_id ", sales_person_id);
                                Log.e("deposit_amount ", deposit_amount);
                                Log.e("deposit_date ", deposit_date);
                                Log.e("type ", type);
                                Log.e("instrument_type ", instrument_type);
                                Log.e("instrument_ref_no ", instrument_ref_no);
                                Log.e("bank_branch_id ", bank_branch_id);
                                Log.e("slip_no ", slip_no);
                                Log.e("inst_clearing_status ", instrument_clearing_status);
                                Log.e("week_id ", week_id);
                                Log.e("fiscal_year_id ", fiscal_year_id);
                                Log.e("month_id ", month_id);
                                Log.e("remarks ", remarks);
                                Log.e("created_at ", created_at);
                                Log.e("action ", action);
                                Log.e("payment_id ", payment_id);


                                HashMap<String, String> map1 = new HashMap<String, String>();
                                map1.put("deposit_id", id);      //Vai say
                                map1.put("post_deposit_id", "5");      //Vai say
                                map1.put("instrument_type_id", type);
                                map1.put("inst_id", instrument_type);
                                map1.put("instrument_date", "");
                                map1.put("instrument_no_id", "");
                                map1.put("instrument_ref_no", instrument_ref_no);
                                map1.put("deposit_slip_no", slip_no);
                                map1.put("deposit_slip_date", deposit_date);
                                map1.put("sales_week_id", week_id);
                                map1.put("deposit_amount", deposit_amount);
                                map1.put("bank_banch_id", bank_branch_id);
                                map1.put("so_id", sales_person_id);
                                map1.put("memo_no", memo_id);
                                map1.put("isPushed", "1");
                                map1.put("deposit_date", deposit_date);
                                map1.put("payment_id", payment_id);
                                db.InsertTable(map1, "deposits");

//									savePreference("Get_Deposit", "1");

                            }
                        } else {
                            Log.e("ServiceHandler", "Couldn't get any data from the url");
                        }

                        savePreference("Get_Deposit11111", "1");
                    } catch (Exception e) {
                    }
                }
            });

            new Get_Payments().execute();

        }

    }


    //...............................Get_Deposit........................................

    class Get_Payments extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            loadingName.setText("Get Payment Loading.......");
        }

        @Override
        protected String doInBackground(String... args) {

            if (getPreference("Get_Payments").equalsIgnoreCase("NO PREFERENCE")) {
                try {
                    String url = URL.GET_PAYMENTS;

                    String requestJson = Json_Value.NCP_Collection(getPreference("SO"), MAC_Number);
                    Log.e("Payment_requestJson", requestJson);
                    RESPONSE = JsonParse.makeServiceCall(url, requestJson);

                } catch (Exception e) {
                }
            }


            return null;
        }

        @Override
        protected void onPostExecute(String file_url) {

            runOnUiThread(new Runnable() {
                @Override
                public void run() {

                    try {

                        Log.e("Payment_requestJson_Response: ", "Payment PUll" + RESPONSE);


                        if (RESPONSE != null) {
                            JSONObject jsonObj = new JSONObject(RESPONSE);
                            JSONArray jsonArray = jsonObj.getJSONArray("collection_list");

                            for (int i = 0; i < jsonArray.length(); i++) {
                                JSONObject data = jsonArray.getJSONObject(i);

                                String id = data.getString("id");
                                String memo_id = data.getString("memo_id");
                                String is_credit_collection = data.getString("is_credit_collection");
                                String instrument_type = data.getString("instrument_type");
                                String type = data.getString("type");
                                String bank_account_id = data.getString("bank_account_id");
                                String instrumentRefNo = data.getString("instrumentRefNo");
                                String instrument_date = data.getString("instrument_date");
                                String collectionAmount = data.getString("collectionAmount");
                                String collectionDate = data.getString("collectionDate");
                                String deposit_id = data.getString("deposit_id");
                                String created_at = data.getString("created_at");
                                String outlet_id = data.getString("outlet_id");
                                String memo_date = data.getString("memo_date");
                                String memo_value = data.getString("memo_value");//double
                                String due_amount = data.getString("credit_or_due"); // double

                                String tax_amount = data.getString("tax_ammount");
                                String tax_no = data.getString("tax_no");
                                String instrument_no = data.getString("instrument_no");
                                String payment_id = data.getString("payment_id");

									/*Log.e("--------memo_id--------", memo_id);
									Log.e("is_credit_collection--", is_credit_collection);
									Log.e("instrument_type-", instrument_type);
									Log.e("bank_account_id--------", bank_account_id);
									Log.e("--------instrumentRefNo--------", instrumentRefNo);
									Log.e("--------instrument_date--------", instrument_date);
									Log.e("--------collectionAmount--------", collectionAmount);
									Log.e("--------collectionDate--------", collectionDate);
									Log.e("---------deposit_id-------", deposit_id);
									Log.e("---------created_at-------", created_at);
									Log.e("----------outlet_id------", outlet_id);
									Log.e("-----------memo_date-----", memo_date);
									Log.e("----------memo_value------", memo_value);
									Log.e("----------due_amount------", due_amount);*/


                                HashMap<String, String> map1 = new HashMap<String, String>();
                                map1.put("payment_temp_id", id);
                                map1.put("outlet_id", outlet_id);
                                map1.put("memo_no", memo_id);
                                map1.put("memo_value", memo_value);
                                map1.put("due_amount", due_amount);
                                map1.put("paid_amount", collectionAmount);
                                map1.put("inst_type", type);
                                map1.put("inst", instrument_type);
                                map1.put("bank_branch_id", bank_account_id);
                                map1.put("collect_date", collectionDate);
                                map1.put("memo_date", memo_date);
                                map1.put("is_pushed", "1");
                                map1.put("is_credit_collection", is_credit_collection);

                                map1.put("tax_amount", tax_amount);
                                map1.put("tax_no", tax_no);
                                map1.put("instrument_no", instrument_no);
                                map1.put("payment_id", payment_id);


                                db.InsertTable(map1, "payments");

                                // credit collection needs to enter here...
                                //savePreference("Get_Payments", "1");
                            }
                        } else {
                            Log.e("ServiceHandler", "Couldn't get any data from the url");
                        }

                        savePreference("Get_Payments", "1");
                    } catch (Exception e) {
                    }
                }
            });


            new Get_CreditCollection().execute();


        }

    }
    //...............................Get_Deposit........................................

    class Get_CreditCollection extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            loadingName.setText("Get Credit Collection Loading.......");
        }


        @Override
        protected String doInBackground(String... args) {

            RESPONSE = "";

                try {
                    String url = URL.GET_CreditCollection;

                    String requestJson = Json_Value.NCP_Collection(getPreference("SO"), MAC_Number);
                    Log.e("Credit Collection Json", "" + requestJson);
                    RESPONSE = JsonParse.makeServiceCall(url, requestJson);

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

                        Log.e("Credit_Collection: ", "Credit Collection: " + RESPONSE);


                        if (RESPONSE != null) {
                            db.excQuery("delete from credit_collections where isPushed='1'");

                            JSONObject jsonObj = new JSONObject(RESPONSE);
                            JSONArray jsonArray = jsonObj.getJSONArray("credit_collection_list");

                            for (int i = 0; i < jsonArray.length(); i++) {
                                JSONObject data = jsonArray.getJSONObject(i);

                                String outlet_id = data.getString("outlet_id");
                                String date = data.getString("date");
                                String memo_no = data.getString("memo_no");
                                String memo_value = data.getString("memo_value");
                                String collect_date = data.getString("collect_date");
                                String inst_type = data.getString("inst_type");
                                String due_amount = data.getString("due_ammount");
                                String paid_amount = data.getString("paid_ammount");
//									String updated_at = data.getString("updated_at");



									/*"id":"1",
									"so_id":"20110",
									"outlet_id":"222222",
									"date":"22324",
									"memo_no":"rewrwer",
									"memo_value":"wrewr",
									"collect_date":"werwr",
									"inst_type":"werwer",
									"due_ammount":"werwer",
									"paid_ammount":"rwer",
									"updated_at":"werwe"*/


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
									"isPushed" + " INTEGER, "+
									"updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" + ")";
							db.execSQL(CREATE_CREDIT_COLLECTION_TABLE);*/

                                HashMap<String, String> map1 = new HashMap<String, String>();
                                map1.put("outlet_id", outlet_id);
                                map1.put("date", date);
                                map1.put("memo_no", memo_no);
                                map1.put("memo_value", memo_value);
                                map1.put("collect_date", collect_date);
                                map1.put("inst_type", inst_type);
                                map1.put("due_amount", due_amount);
                                map1.put("paid_amount", paid_amount);
                                map1.put("isPushed", "1");
//									map1.put("updated_at", updated_at);


                                db.InsertTable(map1, "credit_collections");

                                // credit collection needs to enter here...


                            }
//								savePreference("CreditCollectionCheck", "1");
                        } else {
                            Log.e("ServiceHandler", "Couldn't get any data from the url");
                        }

                        savePreference("CreditCollectionCheck", "1");
                    } catch (Exception e) {
                    }
                }
            });

//				new Get_SO_Tracking_Time().execute();
            new Get_InstrumentNo().execute();

        }

    }


    //...............................Get_InstrumentNo........................................

    class Get_InstrumentNo extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            loadingName.setText("Get Instrument No Loading.......");
        }


        @Override
        protected String doInBackground(String... args) {

            RESPONSE = "";
            if (getPreference("InstrumentNo").equalsIgnoreCase("NO PREFERENCE")) {
                try {
                    String url = URL.GetInstrumentNo;

                    String requestJson = Json_Value.NCP_Collection(getPreference("SO"), MAC_Number);
                    Log.e("InstrumentNo Json", "" + requestJson);
                    RESPONSE = JsonParse.makeServiceCall(url, requestJson);

                } catch (Exception e) {
                }
            }


            return null;
        }

        @Override
        protected void onPostExecute(String file_url) {

            runOnUiThread(new Runnable() {
                @Override
                public void run() {

                    try {

                        Log.e("InstrumentNo: ", "InstrumentNo: " + RESPONSE);


                        if (RESPONSE != null) {


                            JSONObject jsonObj = new JSONObject(RESPONSE);
                            JSONArray jsonArray = jsonObj.getJSONArray("installment_no");

                            for (int i = 0; i < jsonArray.length(); i++) {
                                JSONObject data = jsonArray.getJSONObject(i);

                                Log.e("InstrumentNo data: ", "InstrumentNo data: " + data.toString());

                                String id = data.getString("id");
                                Log.e("id ", "id " + id);

                                String instrument_no_id = data.getString("installment_no_id");
                                Log.e("instrument_no_id", " instrument_no_id " + instrument_no_id);

                                String instrument_no_name = data.getString("installment_no_name");
                                Log.e("instrument_no_name ", " instrument_no_name " + instrument_no_name);

                                String memo_no = data.getString("memo_no");
                                Log.e("memo_no", " memo_no" + memo_no);

                                String memo_value = data.getString("memo_value");
                                Log.e("memo_value ", " memo_value " + memo_value);

                                String isUsed = data.getString("is_used");
                                Log.e("isUsed ", " isUsed " + isUsed);

                                String payment = data.getString("payment");
                                Log.e("payment ", "payment " + payment);

                                String payment_id = data.getString("payment_id");
                                Log.e("payment_id ", "payment_id " + payment_id);

                                String isPushed = data.getString("is_pushed");
                                Log.e("isPushed ", " isPushed " + isPushed);

                                String updated_at = data.getString("updated_at");
                                Log.e("updated_at ", " updated_at " + updated_at);


								/*String CREATE_INSTRUMENT_NO = "CREATE TABLE IF NOT EXISTS " + TABLE_INSTRUMENT_NO + "("
			+ "_id" + " INTEGER PRIMARY KEY," +
			"instrument_no_id" + " INTEGER,"	+  ////???????????
			"instrument_no_name" + " VARCHAR,"	+  ////???????????
			"memo_no" + " VARCHAR,"	+
			"memo_value" + " DOUBLE,"	+
			"isUsed" + " INTEGER,"	+
			"payment" + " DOUBLE,"	+
			"payment_id" + " VARCHAR,"	+
			"isPushed" + " INTEGER,"	+
			"updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" +
			")";
			db.execSQL(CREATE_INSTRUMENT_NO);*/

                                HashMap<String, String> map1 = new HashMap<String, String>();
                                map1.put("_id", id);
                                map1.put("instrument_no_id", instrument_no_id);
                                map1.put("instrument_no_name", instrument_no_name);
                                map1.put("memo_no", memo_no);
                                map1.put("memo_value", memo_value);
                                map1.put("isUsed", isUsed);
                                map1.put("payment", payment);
                                map1.put("payment_id", payment_id);
                                map1.put("isPushed", "1");
                                map1.put("updated_at", updated_at);


                                db.InsertTable(map1, "instrument_no");


                            }
//								savePreference("CreditCollectionCheck", "1");
                        } else {
                            Log.e("ServiceHandler", "Couldn't get any data from the url");
                        }

                        savePreference("InstrumentNo", "1");
                    } catch (Exception e) {
                    }
                }
            });

            new Get_SO_Tracking_Time().execute();

        }

    }





    //...............................Get_SO_Tracking_Time........................................

    class Get_SO_Tracking_Time extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            loadingName.setText(" Get SO Tracking Time Loading.......");
        }


        @Override
        protected String doInBackground(String... args) {

            RESPONSE = "";
            try {
                String url = URL.Get_SO_TrackingTime;
                String requestJsontrack = Json_Value.SO_Tracking(getPreference("SO"), MAC_Number);
                Log.e("Tracking Json", "" + requestJsontrack);
                RESPONSE = JsonParse.makeServiceCall(url, requestJsontrack);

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

                        Log.e("Get SO Tracking Time: ", RESPONSE);


                        if (RESPONSE != null) {


                            JSONObject jsonObj = new JSONObject(RESPONSE);
                            JSONArray jsonArray = jsonObj.getJSONArray("tracking_list");

                            for (int i = 0; i < jsonArray.length(); i++) {
                                JSONObject data12 = jsonArray.getJSONObject(i);
                                JSONObject data = data12.getJSONObject("LiveSalesTrack");

                                String start_time = data.getString("start_time");
                                String end_time = data.getString("end_time");
                                String interval = data.getString("interval");

                                Log.e("-----------------------", "----------start_time--------------" + start_time);
                                Log.e("-----------------------", "----------end_time--------------" + end_time);
                                Log.e("-----------------------", "----------interval--------------" + interval);

                                savePreference("start_time", start_time);
                                savePreference("end_time", end_time);
                                savePreference("interval", interval);
                                savePreference("gps_bts", "TEST");

									/* savePreference("start_time", "12:00:00");
									 savePreference("end_time", "20:00:00");
									 savePreference("interval", "3");*/

                            }
                        } else {
                            Log.e("ServiceHandler", "Couldn't get any data from the url");
                        }
                    } catch (Exception e) {
                    }
                }
            });

            new Get_TerritoryThana().execute();


        }

    }


    //...............................Get_SO_Tracking_Time........................................

    class Get_TerritoryThana extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            loadingName.setText(" Get Thana Territory Loading.......");
        }


        @Override
        protected String doInBackground(String... args) {

            RESPONSE = "";
            try {
                String url = URL.GetTerritoryThana;

                if (getPreference("thana_territory").equalsIgnoreCase("NO PREFERENCE")) {
                    String requestJson = db.MultiTerritoryId("1", "2016-11-01", db.SingleTerritoryId("1"), getPreference("SO"), "2", MAC_Number);
                    Log.e("", "TerritoryThanaRequestJson" + requestJson);
                    RESPONSE = JsonParse.makeServiceCall(url, requestJson);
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

                        Log.e("Get TerritoryThana: ", RESPONSE);

                        if (RESPONSE != null) {


                            JSONObject jsonObj = new JSONObject(RESPONSE);
                            JSONArray jsonArray = jsonObj.getJSONArray("thana_list");

                            for (int i = 0; i < jsonArray.length(); i++) {
                                JSONObject data12 = jsonArray.getJSONObject(i);
                                JSONObject data = data12.getJSONObject("Thana");


                                String thana_id = data.getString("id");
                                String territory_id = data.getString("territory_id");

                                HashMap<String, String> map1 = new HashMap<String, String>();

                                map1.put("thana_id", thana_id);
                                map1.put("territory_id", territory_id);
                                db.InsertTable(map1, "thana_territory");
                                savePreference("thana_territory", "1");

                            }
                        } else {
                            Log.e("ServiceHandler", "Couldn't get any data from the url");
                        }
                    } catch (Exception e) {
                    }
                }
            });

            new Get_Deposit_balance().execute();

        }

    }


    //...............................Get_Deposit_balance........................................

    class Get_Deposit_balance extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            loadingName.setText(" Get Deposit balance Loading.......");
        }


        @Override
        protected String doInBackground(String... args) {

            RESPONSE = "";
            try {
                String url = URL.GetDepositBalance;

                if (getPreference("DepositBalance").equalsIgnoreCase("NO PREFERENCE")) {
                    String requestJson = Json_Value.NCP_Collection(getPreference("SO"), MAC_Number);
                    Log.e("Json", "GetDepositBalance: " + requestJson);
                    RESPONSE = JsonParse.makeServiceCall(url, requestJson);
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


                        Log.e("Json", "GetDepositBalance: " + RESPONSE);


                        if (RESPONSE != null) {


                            JSONObject jsonObj = new JSONObject(RESPONSE);
                            JSONObject b = jsonObj.getJSONObject("balance");
//							JSONArray	jsonArray = jsonObj.getJSONArray("thana_list");
                            String balance = b.getString("amount");

                            Log.e("------", "----balance----" + balance);
                            HashMap<String, String> map1 = new HashMap<String, String>();
                            map1.put("_id", "1");
                            map1.put("deposit_balance_amount", balance);
                            map1.put("instrument_type_id", "1");
                            db.InsertTable(map1, "deposit_balance");
                            savePreference("DepositBalance", "1");
                        } else {
                            Log.e("ServiceHandler", "Couldn't get any data from the url");
                        }
                    } catch (Exception e) {
                    }
                }
            });


            new Get_Visit_outlet().execute();

        }

    }

    //...............................Get_Deposit_balance........................................

    class Get_Visit_outlet extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            loadingName.setText("  Visit Outlet Loading.......");
        }


        @Override
        protected String doInBackground(String... args) {

            RESPONSE = "";
            try {
                String url = URL.GET_OUTLET_VISIT;


                String requestJson = Json_Value.NCP_Collection(getPreference("SO"), MAC_Number);
                Log.e("Json", "get_Outlet: " + requestJson);
                RESPONSE = JsonParse.makeServiceCall(url, requestJson);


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


                        Log.e("Json", "get_outlet: " + RESPONSE);


                        if (RESPONSE != null) {


                            JSONObject jsonObj = new JSONObject(RESPONSE);
                            JSONArray b = jsonObj.getJSONArray("visited_outlets");
//							JSONArray	jsonArray = jsonObj.getJSONArray("thana_list");
                            db.excQuery("delete  from outlet_visit");
                            for (int i = 0; i < b.length(); i++) {
                                HashMap<String, String> map1 = new HashMap<String, String>();
                                map1.put("outlet_id", b.getJSONObject(i).getString("outlet_id"));
                                map1.put("so_id", b.getJSONObject(i).getString("so_id"));
                                map1.put("longitude", b.getJSONObject(i).getString("longitude"));
                                map1.put("latitude", b.getJSONObject(i).getString("latitude"));
                                map1.put("updated_at", b.getJSONObject(i).getString("updated_at"));
                                map1.put("isPushed", "1");

                                db.InsertTable(map1, "outlet_visit");

                            }


                        } else {
                            Log.e("ServiceHandler", "Couldn't get any data from the url");
                        }
                    } catch (Exception e) {
                    }
                }
            });


            new getRemarksList().execute();

        }

    }



    //...............................Get_Ncp_remarks........................................

    class getRemarksList extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            loadingName.setText("  Remarks List Loading.......");
        }


        @Override
        protected String doInBackground(String... args) {

            RESPONSE = "";
            try {
                String url = URL.NCP_REMARKS_LIST;


                String requestJson = Json_Value.NCP_Collection(getPreference("SO"), MAC_Number);
                Log.e("Json", "get_Outlet: " + requestJson);
                RESPONSE = JsonParse.makeServiceCall(url, requestJson);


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


                        Log.e("Json", "get_outlet: " + RESPONSE);


                        if (RESPONSE != null) {


                            JSONObject jsonObj = new JSONObject(RESPONSE);
                            JSONArray b = jsonObj.getJSONArray("ncp_type");
//							JSONArray	jsonArray = jsonObj.getJSONArray("thana_list");
                            db.excQuery("delete  from ncp_remarks_list");
                            for (int i = 0; i < b.length(); i++) {
                                HashMap<String, String> map1 = new HashMap<String, String>();
                                map1.put("remarks_id", b.getJSONObject(i).getString("id"));
                                map1.put("name", b.getJSONObject(i).getString("name"));

                                db.InsertTable(map1, "ncp_remarks_list");

                            }


                        } else {
                            Log.e("ServiceHandler", "Couldn't get any data from the url");
                        }
                    } catch (Exception e) {
                    }
                }
            });


            new getOfferType().execute();

        }

    }

    //...............................Offer_Type........................................
    class getOfferType extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            loadingName.setText("Get Offer type No Loading.......");
        }


        @Override
        protected String doInBackground(String... args) {

            RESPONSE = "";

                try {
                    String url = URL.Offer_Type;

                    String requestJson = Json_Value.NCP_Collection(getPreference("SO"), MAC_Number);
                    Log.e("InstrumentNo Json", "" + requestJson);
                    RESPONSE = JsonParse.makeServiceCall(url, requestJson);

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

                        Log.e("offer_tyoe: ", "offer_tyoe: " + RESPONSE);


                        if (RESPONSE != null) {

                            db.excQuery("delete from offer_type");
                            JSONObject jsonObj = new JSONObject(RESPONSE);
                            JSONArray jsonArray = jsonObj.getJSONArray("offer_type");

                            for (int i = 0; i < jsonArray.length(); i++) {
                                JSONObject data = jsonArray.getJSONObject(i);

                                Log.e("InstrumentNo data: ", "InstrumentNo data: " + data.toString());

                                String id = data.getString("id");
                                String name = data.getString("name");
                                String status = data.getString("status");
                                String start_date = data.getString("start_dae");
                                String end_date = data.getString("end_date");
                                String updated_at = data.getString("updated_at");




                                HashMap<String, String> map1 = new HashMap<String, String>();
                                map1.put("offer_id", id);
                                map1.put("offer_name", name);
                                map1.put("start_date", start_date);
                                map1.put("end_date", end_date);
                                map1.put("status", status);
                                map1.put("updated_at", updated_at);


                                db.InsertTable(map1, "offer_type");


                            }
//								savePreference("CreditCollectionCheck", "1");
                        } else {
                            Log.e("ServiceHandler", "Couldn't get any data from the url");
                        }

                    } catch (Exception e) {
                    }
                }
            });

            new Get_Outlet_Permission().execute();


        }

    }


    //...............................Get outlet Permission........................................

    class Get_Outlet_Permission extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            loadingName.setText(" Get Outlet Permission.......");
        }


        @Override
        protected String doInBackground(String... args) {

            RESPONSE = "";
            try {
                String url = URL.OUTLET_PERMISSION;

				/*if(getPreference("Get_Instrument").equalsIgnoreCase("NO PREFERENCE"))
				{
//					String  requestJson = Json_Value.NCP_Collection(getPreference("SO"));
//					Log.e("Json", "GetDepositBalance: "+requestJson);

				}*/

                RESPONSE = JsonParse.makeServiceCall(url, Json_Value.ngo_institutes_Json(getPreference("Office_Id"), ngo_ins_update, "1", MAC_Number, getPreference("SO")));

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


                        Log.e("Json", "GetDepositBalance: " + RESPONSE);


                        if (RESPONSE != null) {


//							JSONObject jsonObj = new JSONObject(RESPONSE);

							/*JSONArray	jsonArray = jsonObj.getJSONArray("instrument");
							JSONObject b = jsonObj.getJSONObject("instrument");*/


                            JSONObject jsonObj = new JSONObject(RESPONSE);
                            JSONArray jsonArray = jsonObj.getJSONArray("res");
                            db.excQuery("delete from outlet_permission");
                            for (int i = 0; i < jsonArray.length(); i++) {
                                JSONObject data12 = jsonArray.getJSONObject(i);

                                String start_time = data12.getString("start_time");
                                String end_time = data12.getString("end_time");
                                String no_of_outlet = data12.getString("no_of_outlet");

                                HashMap<String, String> map2 = new HashMap<String, String>();
                                map2.put("start_time", start_time);
                                map2.put("end_time", end_time);
                                map2.put("no_of_outlet", no_of_outlet);

                                db.InsertTable(map2, "outlet_permission");


                                //savePreference("Get_Instrument", "1");
                            }

                        } else {
                            Log.e("ServiceHandler", "Couldn't get any data from the url");
                        }
                    } catch (Exception e) {
                    }
                }
            });

            new Get_Temp_Outlet().execute();

        }

    }


    class Get_Temp_Outlet extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            loadingName.setText("Pending Outlet Loading.......");
        }

        @Override
        protected String doInBackground(String... args) {
            try {

                if (getPreference("OUTLET_PULL").equalsIgnoreCase("NO PREFERENCE")) {
                    String url = URL.GET_PENDING_OUTLET_LIST;
                    String requestJson = db.MultiTerritoryId("1", "2016-11-01", db.SingleTerritoryId("1"), getPreference("SO"), "2", MAC_Number);
                    Log.e("requestJson_outlet", "requestJson outlet " + requestJson);
                    responseOutlet = JsonParse.makeServiceCall(url, requestJson);
                    Log.e("OUTLET_RESPONSE:", "OUTLET_RESPONSE " + responseOutlet);
                }


            } catch (Exception e) {
                e.printStackTrace();
            }

            try {

                if (responseOutlet != null) {
                    ackList.clear();
                    Log.e("responseOutlet ", "responseOutlet " + responseOutlet);
                    JSONObject jsonObj = new JSONObject(responseOutlet);

                    // Getting JSON Array node
                    OutletList = jsonObj.getJSONArray("outlet_list");

                    for (int i = 0; i < OutletList.length(); i++) {
                        JSONObject c = OutletList.getJSONObject(i).getJSONObject("TempOutlet");

                        JSONObject obj = c.getJSONObject("Outlet");
                        String id = obj.getString("id");
                        String code = obj.getString("code");
                        String name = obj.getString("name");
                        String category_id = obj.getString("category_id");
                        String is_pharma_type = obj.getString("is_pharma_type");
                        String in_charge = obj.getString("in_charge");
                        String owner_name = obj.getString("ownar_name");
                        String address = obj.getString("address");
                        String mobile = obj.getString("mobile");
                        String is_ngo = obj.getString("is_ngo");
                        String updated_at = obj.getString("updated_at");
                        String market_id = obj.getString("market_id");
                        String thana_id = obj.getString("thana_id");
                        String territory_id = obj.getString("territory_id");
                        String instituteID = obj.getString("institute_id");
                        String project_id = obj.getString("project_id");
                        String latitude = obj.getString("latitude");
                        String longitude = obj.getString("longitude");
                        String isDeactivated = obj.getString("is_active");//
                        String action = obj.getString("action");
                        String bonus_type_id2 = obj.getString("bonus_type_id");
                        String is_within_group = obj.getString("is_within_group");

                        String bonus_type_id = "";

                        if (bonus_type_id2.equalsIgnoreCase("null"))
                            bonus_type_id = "0";
                        else if (bonus_type_id2.trim().equalsIgnoreCase(""))
                            bonus_type_id = "0";
                        else
                            bonus_type_id = bonus_type_id2;

                        String is_deactivated = "";
                        if (isDeactivated.equalsIgnoreCase("1"))
                            is_deactivated = "0";
                        else
                            is_deactivated = "1";


                        HashMap<String, String> map = new HashMap<String, String>();
                        map.put("outlet_id", id);
                        map.put("so_id", getPreference("SO"));
                        map.put("territory_id", territory_id);
                        map.put("thana_id", thana_id);
                        map.put("market_id", market_id);
                        map.put("outlet_category_id", category_id);
                        map.put("ngo_ins_id", instituteID);
                        map.put("project_id", project_id);
                        map.put("outlet_name", name);
                        map.put("incharge_name", in_charge);
                        map.put("owner_name", owner_name);
                        map.put("mobile", mobile);
                        map.put("address", address);
                        map.put("outlet_code", code);
                        map.put("pharma_type", is_pharma_type);
                        map.put("latitude", latitude);
                        map.put("langitude", longitude);
                        map.put("isNgo", is_ngo);
                        map.put("isPushed", "1");
                        map.put("isDeactivated", is_deactivated);
                        map.put("bonus_party_type", bonus_type_id);
                        map.put("isUpdated", "0");
                        map.put("is_within_group", is_within_group);
                        map.put("updated_at", updated_at);

                        if (action.equalsIgnoreCase("1") && !db.checkDuplicate("outlets", "outlet_id", id))
                            db.InsertTable(map, "temp_outlets");
                        else
                            db.UpdateTable(map, "temp_outlets", "outlet_id", id);
                        ackList.add(id);
                    }



                    savePreference("OUTLET_PULL", "1");
                } else {
                    Log.e("ServiceHandler_outlets", "Couldn't get any data from the url");
                }
            } catch (Exception e) {/*Toast.makeText(getApplicationContext(), Constants.SERVER_MESSAGE, 1000).show();*/
                e.printStackTrace();
                Log.e("ServiceHandlerOutlets", e.getMessage());
            }


            return null;
        }

        protected void onPostExecute(String file_url) {

            runOnUiThread(new Runnable() {
                @Override
                public void run() {



                }
            });

            new Get_Instrument().execute();

        }

    }

    class Get_Instrument extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            loadingName.setText(" Get Instrument Loading.......");
        }


        @Override
        protected String doInBackground(String... args) {

            RESPONSE = "";
            try {
                String url = URL.GetInstrument;

				/*if(getPreference("Get_Instrument").equalsIgnoreCase("NO PREFERENCE"))
				{
//					String  requestJson = Json_Value.NCP_Collection(getPreference("SO"));
//					Log.e("Json", "GetDepositBalance: "+requestJson);

				}*/

                RESPONSE = JsonParse.makeServiceCall(url);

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


                        Log.e("Json", "GetDepositBalance: " + RESPONSE);


                        if (RESPONSE != null) {


//							JSONObject jsonObj = new JSONObject(RESPONSE);

							/*JSONArray	jsonArray = jsonObj.getJSONArray("instrument");
							JSONObject b = jsonObj.getJSONObject("instrument");*/


                            JSONObject jsonObj = new JSONObject(RESPONSE);
                            JSONArray jsonArray = jsonObj.getJSONArray("instrument");

                            for (int i = 0; i < jsonArray.length(); i++) {
                                JSONObject data12 = jsonArray.getJSONObject(i);

                                String id = data12.getString("id");
                                String name = data12.getString("name");

                                HashMap<String, String> map2 = new HashMap<String, String>();
                                map2.put("instrument_type_id", id);
                                map2.put("instrument_type_name", name);


                                if (!db.checkDuplicate("instrument_type", "instrument_type_id", id))
                                    db.InsertTable(map2, "instrument_type");
                                else
                                    db.UpdateTable(map2, "instrument_type", "instrument_type_id", id);


                                //savePreference("Get_Instrument", "1");
                            }


							/*Cursor c1=db.rawQuery("SELECT *FROM instrument_type");
							if(c1.getCount()<=0)
							{
								HashMap<String,String> map2= new HashMap<String,String>();
								map2.put("instrument_type_id", "1");
								map2.put("instrument_type_name", "Cash");
								db.InsertTable(map2, "instrument_type");*/
//							JSONArray	jsonArray = jsonObj.getJSONArray("thana_list");
//							String balance = b.getString("amount");

							/*Log.e("------","----balance----"+balance);
							HashMap<String,String> map1= new HashMap<String,String>();
							map1.put("_id", "1");
							map1.put("deposit_balance_amount", balance);
							map1.put("instrument_type_id", "1");
							db.InsertTable(map1, "deposit_balance");
							savePreference("GetInstrument", "1");*/
                        } else {
                            Log.e("ServiceHandler", "Couldn't get any data from the url");
                        }
                    } catch (Exception e) {
                    }
                }
            });

           new Get_NCP_Replacement_product().execute();

        }

    }
    class Get_NCP_Replacement_product extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            loadingName.setText("NCP Replacement Products.......");
        }


        @Override
        protected String doInBackground(String... args) {

            RESPONSE = "";
            try {
                String url = URL.GET_NCP_REPLACMENT_SETTING;

                RESPONSE = JsonParse.makeServiceCall(url);

            } catch (Exception e) {
                Log.e("NCPJSONEXCE",e.getLocalizedMessage());
            }

            return null;
        }

        @Override
        protected void onPostExecute(String file_url) {

            runOnUiThread(new Runnable() {
                @Override
                public void run() {

                    try {


                        Log.e("Json", "GetDepositBalance: " + RESPONSE);


                        if (RESPONSE != null) {


                            JSONObject jsonObj = new JSONObject(RESPONSE);
                            JSONArray jsonArray = jsonObj.getJSONArray("res");

                            for (int i = 0; i < jsonArray.length(); i++) {
                                JSONObject data12 = jsonArray.getJSONObject(i).getJSONObject("NcpReturnProduct");

                                String from_product_id = data12.getString("from_product_id");
                                String replacement_product_id = data12.getString("replacement_product_id");
                                String is_active = data12.getString("is_active");

                                HashMap<String, String> map2 = new HashMap<String, String>();
                                map2.put("from_product_id", from_product_id);
                                map2.put("replacement_product_id", replacement_product_id);
                                map2.put("is_active", is_active);


                                if (!db.checkDuplicate(TABLE_NCP_PRODUCT_REPLACEMENT, "from_product_id", from_product_id))
                                    db.InsertTable(map2, TABLE_NCP_PRODUCT_REPLACEMENT);
                                else
                                    db.UpdateTable(map2, TABLE_NCP_PRODUCT_REPLACEMENT, "from_product_id", from_product_id);


                                //savePreference("Get_Instrument", "1");
                            }

                        } else {
                            Log.e("ServiceHandler", "Couldn't get any data from the url");
                        }
                    } catch (Exception e) {
                        Log.e("JSON",e.getMessage());
                    }
                }
            });

            new GetBonusTaget().execute();

        }

    }
    class GetBonusTaget extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            loadingName.setText("Getting Bonus Target.......");
        }


        @Override
        protected String doInBackground(String... args) {

            RESPONSE = "";
            try {
                String url = URL.GET_BONUS_TARGET;

                JSONObject object = new JSONObject();
                object.put("territory_id",db.SingleTerritoryId("1"));
                RESPONSE = JsonParse.makeServiceCall(url,object.toString());

            } catch (Exception e) {
                Log.e("GET_BONUS_TARGET",e.getLocalizedMessage());
            }

            return null;
        }

        @Override
        protected void onPostExecute(String file_url) {

            runOnUiThread(new Runnable() {
                @Override
                public void run() {

                    try {


                        Log.e("Json", "GetDepositBalance: " + RESPONSE);


                        if (RESPONSE != null) {


                            JSONObject jsonObj = new JSONObject(RESPONSE);
                            JSONArray jsonArray = jsonObj.getJSONArray("res");

                            BonusTargetHelper bonusTargetHelper = new BonusTargetHelper(LoginActivity.this);
                            bonusTargetHelper.insert(jsonArray);


                        } else {
                            Log.e("ServiceHandler", "Couldn't get any data from the url");
                        }
                    } catch (Exception e) {
                        Log.e("JSON",e.getMessage());
                    }
                }
            });

            new GetIgnoreOutletForPolicy().execute();

        }

    }
    class GetIgnoreOutletForPolicy extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            loadingName.setText("Getting Bonus Target.......");
        }


        @Override
        protected String doInBackground(String... args) {

            RESPONSE = "";
            try {
                String url = URL.IGNORE_OUTLET_FOR_POLICY;

                JSONObject jsonObject = new JSONObject();
                try {

                    jsonObject.put("so_id", getPreference("SO"));

                    jsonObject.put("mac", MAC_Number);

                } catch (JSONException e) {
                    // TODO Auto-generated catch block
                    e.printStackTrace();
                }
                RESPONSE = JsonParse.makeServiceCall(url,jsonObject.toString());

            } catch (Exception e) {
                Log.e("GET_BONUS_TARGET",e.getLocalizedMessage());
            }

            return null;
        }

        @Override
        protected void onPostExecute(String file_url) {

            runOnUiThread(new Runnable() {
                @Override
                public void run() {

                    try {


                        Log.e("Json", "GetDepositBalance: " + RESPONSE);


                        if (RESPONSE != null) {


                            JSONObject jsonObj = new JSONObject(RESPONSE);
                            JSONArray jsonArray = jsonObj.getJSONArray("so_outlet");

                            SpecialPolicyHelper bonusTargetHelper = new SpecialPolicyHelper(LoginActivity.this);
                            bonusTargetHelper.insert(jsonArray);


                        } else {
                            Log.e("ServiceHandler", "Couldn't get any data from the url");
                        }
                    } catch (Exception e) {
                        Log.e("JSON",e.getMessage());
                    }
                }
            });

            new Get_SD_VAT().execute();

        }

    }

    class Get_SD_VAT extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            loadingName.setText("SD Price Loading.......");
        }


        @Override
        protected String doInBackground(String... args) {

            RESPONSE = "";
            try {
                String url = URL.GET_SD_VAT;

                RESPONSE = JsonParse.makeServiceCall(url);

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


                        Log.e("Json", "GETSDPRICE: " + RESPONSE);


                        if (RESPONSE != null) {
                            JSONObject jsonObj = new JSONObject(RESPONSE);
                            JSONArray jsonArray = jsonObj.getJSONArray("res");

                            for (int i = 0; i < jsonArray.length(); i++) {
                                JSONObject data12 = jsonArray.getJSONObject(i);
                                JSONObject data = data12.getJSONObject("SdProduct");

                                String product_type = data.getString("product_type");
                                String product_id = data.getString("product_id");
                                String sd_percentage = data.getString("sd_percentage");

                                HashMap<String, String> map2 = new HashMap<String, String>();
                                map2.put("product_type", product_type);
                                map2.put("product_id", product_id);
                                map2.put("sd_percentage", sd_percentage);

                                if (!db.checkDuplicate(DatabaseHandler.TABLE_SD_PERCENTAGE, "product_id", product_id))
                                    db.InsertTable(map2, DatabaseHandler.TABLE_SD_PERCENTAGE);
                                else
                                    db.UpdateTable(map2, DatabaseHandler.TABLE_SD_PERCENTAGE, "product_id", product_id);

                            }

                        } else {
                            Log.e("ServiceHandler", "Couldn't get any data from the url");
                        }
                    } catch (Exception e) {
                    }
                }
            });

            new Get_MARKET_INACTIVE_PRODUCT().execute();

        }

    }
    class Get_MARKET_INACTIVE_PRODUCT extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            loadingName.setText("Market Inactive Product Loading.......");
            db.excQuery("delete from market_product_controls");
        }


        @Override
        protected String doInBackground(String... args) {

            RESPONSE = "";
            try {
                String url = URL.GET_MARKET_INACTIVE_PRODUCT;
                String requestJson = "";

                JSONObject jsonObject = new JSONObject();
                try {

                    jsonObject.put("so_id", getPreference("SO"));
                    jsonObject.put("mac", MAC_Number);
                    jsonObject.put("office_id", getPreference("Office_Id"));
                    jsonObject.put("territory_id", getPreference("Territory_Id"));

                } catch (JSONException e) {
                    // TODO Auto-generated catch block
                    e.printStackTrace();
                }
                requestJson = jsonObject.toString();
                RESPONSE = JsonParse.makeServiceCall(url,requestJson);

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


                        Log.e("Inactive-Product", "Market: " + RESPONSE);


                        if (RESPONSE != null) {
                            JSONObject jsonObj = new JSONObject(RESPONSE);
                            JSONArray jsonArray = jsonObj.getJSONArray("territory_wise_market_product_controls");

                            for (int i = 0; i < jsonArray.length(); i++) {
                                JSONObject data = jsonArray.getJSONObject(i);

                                String market_id = data.getString("market_id");
                                String product_id = data.getString("product_id");

                                HashMap<String, String> map2 = new HashMap<String, String>();
                                map2.put("market_id", market_id);
                                map2.put("product_id", product_id);

                               db.InsertTable(map2, DatabaseHandler.TABLE_MARKET_INACTIVE_PRODUCT);


                            }

                        } else {
                            Log.e("ServiceHandler", "Couldn't get any data from the url");
                        }
                    } catch (Exception e) {
                    }
                }
            });

            new Get_NCP_VAT_AND_Price().execute();

        }

    }
    class Get_NCP_VAT_AND_Price extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            loadingName.setText("NCP Price And Vat Loading.......");
        }


        @Override
        protected String doInBackground(String... args) {

            RESPONSE = "";
            try {
                String url = URL.GET_NCP_VAT_PRICE;

                RESPONSE = JsonParse.makeServiceCall(url);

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


                        Log.e("Json", "GetDepositBalance: " + RESPONSE);


                        if (RESPONSE != null) {


                            JSONObject jsonObj = new JSONObject(RESPONSE);
                            JSONArray jsonArray = jsonObj.getJSONArray("res");

                            for (int i = 0; i < jsonArray.length(); i++) {
                                JSONObject data12 = jsonArray.getJSONObject(i);

                                String product_id = data12.getString("product_id");
                                String price = data12.getString("price");
                                String vat = data12.getString("vat");

                                HashMap<String, String> map2 = new HashMap<String, String>();
                                map2.put("product_id", product_id);
                                map2.put("price", price);
                                map2.put("vat", vat);


                                if (!db.checkDuplicate(DatabaseHandler.TABLE_NCP_PRICE_AND_VAT, "product_id", product_id))
                                    db.InsertTable(map2, DatabaseHandler.TABLE_NCP_PRICE_AND_VAT);
                                else
                                    db.UpdateTable(map2, DatabaseHandler.TABLE_NCP_PRICE_AND_VAT, "product_id", product_id);


                                //savePreference("Get_Instrument", "1");
                            }

                        } else {
                            Log.e("ServiceHandler", "Couldn't get any data from the url");
                        }
                    } catch (Exception e) {
                    }
                }
            });

            Intent idn = new Intent(LoginActivity.this, MainActivity.class);
            startActivity(idn);
            finish();

        }

    }

    public void UpdateVanStockFromSoStock() {


        String query2 = "SELECT *FROM so_stocks";
        Log.e("Memos Query:", query2);
        Cursor cursor2 = db.rawQuery(query2);
        if (cursor2 != null) {
            if (cursor2.moveToFirst()) {
                do {

                    String SOstocks_so_id = cursor2.getString(1);
                    String SOstocks_productID = cursor2.getString(2);
                    String SOstocks_quantity = cursor2.getString(3);
                    String SOstocks_unit = cursor2.getString(4);
                    String SOstocks_product_category_id = cursor2.getString(5);
                    String SOstocks_batch_no = cursor2.getString(6);
                    String SOstocks_expire_date = cursor2.getString(7);
                    String SOstocks_current_inventory_id = cursor2.getString(8);
                    String SOstocks_product_type_id = cursor2.getString(9);
                    String SOstocks_id = cursor2.getString(0);


                    //String query="SELECT _id,product_id, batch_no,expire_date,so_id,unit,product_category_id,product_type_id FROM van_stocks where product_id='"+SOstocks_productID+"'";
                    String query = "SELECT * from van_stocks where product_id='" + SOstocks_productID + "' AND batch_no = '" + SOstocks_batch_no + "' AND expire_date = '" + SOstocks_expire_date + "'";
                    Log.e("vvvvv Query:", query);
                    Cursor cursor = db.rawQuery(query);


                    if (cursor != null) {

                        if (!(cursor.moveToFirst()) || cursor.getCount() == 0) {
                            Log.e("-------", "---------+++++++  Save Van  ++++++----------");
                            HashMap<String, String> addData = new HashMap<String, String>();
                            addData.put("so_id", SOstocks_so_id);
                            addData.put("product_id", SOstocks_productID);
                            addData.put("quantity", "0");
                            addData.put("unit", SOstocks_unit);
                            addData.put("so_stock_id", SOstocks_id);


                            String product_category_id = "";
                            Cursor cgetcat = db.rawQuery("SELECT product_category_id FROM products where product_id='" + SOstocks_productID + "'");

                            if (cgetcat != null) {
                                if (cgetcat.moveToFirst()) {
                                    do {


                                        product_category_id = cgetcat.getString(0);


                                    } while (cgetcat.moveToNext());
                                }

                                cgetcat.close();
                            }

                            addData.put("product_category_id", product_category_id);
                            addData.put("batch_no", SOstocks_batch_no);
                            addData.put("expire_date", SOstocks_expire_date);
                            addData.put("current_inventory_id", SOstocks_current_inventory_id);
                            addData.put("product_type_id", SOstocks_product_type_id);

                            db.InsertTable(addData, "van_stocks");
                            db.close();
                            savePreference("UpdateVanStockFromSoStock", "1");
                        }

                    }

                    cursor.close();


                } while (cursor2.moveToNext());


                cursor2.close();
            }
        }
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
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflate the menu; this adds items to the action bar if it is present.
        getMenuInflater().inflate(R.menu.main, menu);
        return true;
    }

}
