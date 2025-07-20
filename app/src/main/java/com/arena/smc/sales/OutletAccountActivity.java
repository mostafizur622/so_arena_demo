package com.arena.smc.sales;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Random;


import com.arena.smc.HelperClass.ChallanPushHelper;
import com.arena.smc.HelperClass.MemoPushHelper;
import com.arena.smc.HelperClass.NcpMemoHelper;
import com.arena.smc.util.ParentActivity;
import com.arena.smc.util.TempData;
import com.arena.smc.util.URL;
import com.google.gson.Gson;

import android.app.ProgressDialog;
import android.content.Context;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.AsyncTask;
import android.os.Bundle;
import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.Window;
import android.view.inputmethod.InputMethodManager;
import android.widget.AdapterView;
import android.widget.AdapterView.OnItemClickListener;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RelativeLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.AdapterView.OnItemSelectedListener;
import android.widget.LinearLayout.LayoutParams;
import android.widget.Spinner;

import static com.arena.smc.util.TempData.BPSelected_bonus;
import static com.arena.smc.util.TempData.BPSelected_option_id;
import static com.arena.smc.util.TempData.BPSelected_policy_type;
import static com.arena.smc.util.TempData.BPSelected_product;
import static com.arena.smc.util.TempData.BPSelected_set;
import static com.arena.smc.util.TempData.OldBPSelected_bonus;
import static com.arena.smc.util.TempData.PolicySetRelation;
import static com.arena.smc.util.TempData.policyArrayList;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public class OutletAccountActivity extends ParentActivity implements OnClickListener,OnItemClickListener{

    Button buttonLogin;
    Spinner ThanaSp, MarketSp, OutletCategorySp,OutletSp , offerSp;
    int autoPos;
    ArrayAdapter<String> dataAdapter;
    ChallanPushHelper challanPushHelper;
    ArrayList<String> ThanaID=new ArrayList<String>();
    ArrayList<String> ThanaName=new ArrayList<String>();
    ArrayList<String> offerid=new ArrayList<String>();
    ArrayList<String> offerName=new ArrayList<String>();
    String _ThanaID;


    ArrayList<String> MarketID=new ArrayList<String>();
    ArrayList<String> MarketName=new ArrayList<String>();
    String _MarketID;
    com.arena.smc.util.URL URL;

    ArrayList<String> OutletCategoryID=new ArrayList<String>();
    ArrayList<String> OutletCategoryName=new ArrayList<String>();
    String _OutletCategoryID;


    ArrayList<String> OutletID=new ArrayList<String>();
    ArrayList<String> Is_Pharma_Type=new ArrayList<String>();
    ArrayList<String> OutletCode=new ArrayList<String>();
    ArrayList<String> OutletName=new ArrayList<String>();
    ArrayList<String> ProjectID=new ArrayList<String>();
    ArrayList<String> InstituteID=new ArrayList<String>();
    ArrayList<String> BonusPartyType=new ArrayList<String>();
    ArrayList<String> IsWithinGroup=new ArrayList<String>();

//	ArrayList<String> InstituteID=new ArrayList<String>();

    String _OutletID, _InstituteID, _ProjectID, OUTLET_ID="",_Is_Pharma_Type="",_is_group_within_group,offer_id;

	/*private Button btnBack, btnHome;
	TextView HeaderTitleTv, CodeNoTv;
	*/

    public static final String[] titles = new String[] { "GPS Update",
            "View Last Memo","Sales Memo","Credit Collection","Collected List","Bonus Party Affiliation"
    };

    public static final Integer[] images = { R.drawable.ic_launcher,
            R.drawable.ic_launcher,R.drawable.ic_launcher,R.drawable.ic_launcher,R.drawable.ic_launcher,
            R.drawable.ic_launcher
    };

    //	private ListView listView;
    private List<RowItem> rowItems;

    private Button btnBack, btnHome;
    TextView HeaderTitleTv, CodeNoTv,lastoutlatememodate;
    ScrollView layout4;
    ArrayList<HashMap<String, String>> list;
    CustomOutletAdapter radioAdapter;
    AutoCompleteTextView outltateauto;
    String Distributor_Id="",RSO_Id="",RSO_Code="";
    public static final String MyPREFERENCES = "MyPrefs" ;
    SharedPreferences sharedpreferences;

    String itemName = "";

    ImageView OuletlinkBtn,MarketLinkBtn;

    RadioButton radio_GPSUpdate,radio_ViewLastMemo,radio_SalesMemo,radio_CreditCollection,radio_CollectedList,radio_ProductReturn,radio_offer;

    RelativeLayout offer_lay;
    DatabaseHandler db;
    ArrayList<HashMap<String, String>> ItemListFromDB = new ArrayList<HashMap<String, String>>();
    String memo_no = "";
    static String StoreId = "";
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setContentView(R.layout.outlet_account111222);
        URL = new URL(this);
        challanPushHelper = new ChallanPushHelper(OutletAccountActivity.this);
        /*
        StrictMode.VmPolicy policy = new StrictMode.VmPolicy.Builder()
                .detectLeakedClosableObjects()
                .detectLeakedSqlLiteObjects()
                .penaltyDeath()
                .penaltyLog()
                .build();
        StrictMode.setVmPolicy(policy);
        */

        TextView txtUser=(TextView)findViewById(R.id.txtUser);
        txtUser.setText(getPreference("UserName"));
        db=new DatabaseHandler(this);

        DisplayMetrics dm = new DisplayMetrics();
        getWindowManager().getDefaultDisplay().getMetrics(dm);
        int width=dm.widthPixels/15;


        LinearLayout layout = (LinearLayout)findViewById(R.id.layoutBg);
        LayoutParams params = new LayoutParams(LayoutParams.MATCH_PARENT,LayoutParams.MATCH_PARENT);
        params.setMargins(width, 0, width, 0);
        layout.setLayoutParams(params);

        radio_GPSUpdate = (RadioButton)findViewById(R.id.radio_GPSUpdate);
        outltateauto = findViewById(R.id.outltateauto);
        layout4 = findViewById(R.id.layThanaSpinner15);
        radio_ViewLastMemo = (RadioButton)findViewById(R.id.radio_ViewLastMemo);
        radio_SalesMemo = (RadioButton)findViewById(R.id.radio_SalesMemo);
        radio_CreditCollection = (RadioButton)findViewById(R.id.radio_CreditCollection);
        radio_CollectedList = (RadioButton)findViewById(R.id.radio_CollectedList);
        radio_ProductReturn = (RadioButton)findViewById(R.id.radio_ProductReturn);
        radio_offer = (RadioButton)findViewById(R.id.radio_offer);
        offer_lay = (RelativeLayout) findViewById(R.id.offer_lay);


        buttonLogin = (Button)findViewById(R.id.buttonLogin);

        ThanaSp = (Spinner)findViewById(R.id.spThana);
        MarketSp = (Spinner)findViewById(R.id.spMarket);
        offerSp = (Spinner)findViewById(R.id.offer_sp);
        OutletCategorySp = (Spinner)findViewById(R.id.spOutletType);
        OutletSp = (Spinner)findViewById(R.id.spOutlet);

        HeaderTitleTv = (TextView)findViewById(R.id.txtTitleName);
        CodeNoTv = (TextView)findViewById(R.id.txtSOCode);
        lastoutlatememodate = (TextView)findViewById(R.id.lastoutlatememodate);
        HeaderTitleTv.setText("Access Retailer Account");
        CodeNoTv.setText(getPreference("SO"));

        initiateButtons(btnBack, R.id.btn_back);
        initiateButtons(btnHome, R.id.btn_home);

        MarketLinkBtn = (ImageView)findViewById(R.id.MarketLinkBtn);
        OuletlinkBtn = (ImageView)findViewById(R.id.OuletlinkBtn);

        itemName = radio_SalesMemo.getText().toString();
        StoreId = getPreference("Store_Id");

        savePreference("offer_id","0");
        radio_GPSUpdate.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View v) {
                // TODO Auto-generated method stub
                buttonLogin.setEnabled(true);
                Log.e("GGGGGGGGGGGGGGGGGGG", "GGGGGGGGGGGGGGGGG"+radio_GPSUpdate.getText().toString());
                itemName = radio_GPSUpdate.getText().toString();
                offer_lay.setVisibility(View.GONE);

            }
        });
        radio_ViewLastMemo.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View v) {
                // TODO Auto-generated method stub
                buttonLogin.setEnabled(true);
                Log.e("GGGGGGGGGGGGGGGGGGG", "GGGGGGGGGGGGGGGGG"+radio_ViewLastMemo.getText().toString());
                itemName = radio_ViewLastMemo.getText().toString();
                offer_lay.setVisibility(View.GONE);
            }
        });
        radio_SalesMemo.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View v) {
                // TODO Auto-generated method stub
                buttonLogin.setEnabled(true);
                Log.e("GGGGGGGGGGGGGGGGGGG", "GGGGGGGGGGGGGGGGG"+radio_SalesMemo.getText().toString());
                itemName = radio_SalesMemo.getText().toString();
                offer_lay.setVisibility(View.GONE);
            }
        });
        radio_CreditCollection.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View v) {
                // TODO Auto-generated method stub
                buttonLogin.setEnabled(true);
                Log.e("GGGGGGGGGGGGGGGGGGG", "GGGGGGGGGGGGGGGGG"+radio_CreditCollection.getText().toString());
                itemName = radio_CreditCollection.getText().toString();
                offer_lay.setVisibility(View.GONE);
            }
        });
        radio_CollectedList.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View v) {
                // TODO Auto-generated method stub
                buttonLogin.setEnabled(true);
                Log.e("GGGGGGGGGGGGGGGGGGG", "GGGGGGGGGGGGGGGGG"+radio_CollectedList.getText().toString());
                itemName = radio_CollectedList.getText().toString();
                offer_lay.setVisibility(View.GONE);
            }
        });

        radio_ProductReturn.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View v) {
                // TODO Auto-generated method stub
                buttonLogin.setEnabled(true);
                Log.e("GGGGGGGGGGGGGGGGGGG", "GGGGGGGGGGGGGGGGG"+radio_ProductReturn.getText().toString());
                itemName = radio_ProductReturn.getText().toString();
                offer_lay.setVisibility(View.GONE);
            }
        });

        radio_offer.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View v) {
                // TODO Auto-generated method stub
                buttonLogin.setEnabled(true);
                Log.e("GGGGGGGGGGGGGGGGGGG", "GGGGGGGGGGGGGGGGG"+radio_offer.getText().toString());
                itemName = radio_offer.getText().toString();
                offer_lay.setVisibility(View.VISIBLE);

            }
        });

        MarketLinkBtn.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View v) {
                // TODO Auto-generated method stub

                buttonLogin.setEnabled(true);
                Intent idn = new Intent(OutletAccountActivity.this,SO_Create_New_MarketActivity.class);
                idn.putExtra("PathName", "OutletAccount");
                startActivity(idn);
                finish();
            }
        });

        OuletlinkBtn.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View v) {
                // TODO Auto-generated method stub

                if(db.checkOutletCreatePermission(getCurrentDateTime())) {
                    buttonLogin.setEnabled(true);
                    Intent idn = new Intent(OutletAccountActivity.this, SO_New_OutletActivity.class);
                    idn.putExtra("PathName", "OutletAccount");
                    startActivity(idn);
                    finish();
                }else {
                    Toast.makeText(OutletAccountActivity.this,"You Don't Have Permission To Create Outlet",Toast.LENGTH_LONG).show();
                }
            }
        });



        ThanaParse();
        OfferType();
        OutletCategoriesTableParse();

        //.................spinnner selecton................................





        //.................spinnner selecton................................


        ThanaSp.setOnItemSelectedListener(new OnItemSelectedListener() {

            @Override
            public void onItemSelected(AdapterView<?> arg0, View arg1,
                                       int arg2, long arg3) {
                // TODO Auto-generated method stub

                buttonLogin.setEnabled(true);
                _ThanaID = ThanaID.get(arg2);
                String name = ThanaName.get(arg2);
                savePreference("Thana", name);
                savePreference("thanaID", _ThanaID);

                MarketParse(_ThanaID);
                Log.e("****************", "&&&&&&&&&&&&&&&&&&&&&&"+_ThanaID+"     "+name);
                if(!ThanaID.equals("00"))
                {

                }

            }

            @Override
            public void onNothingSelected(AdapterView<?> arg0) {
                // TODO Auto-generated method stub

            }
        });

  offerSp.setOnItemSelectedListener(new OnItemSelectedListener() {

            @Override
            public void onItemSelected(AdapterView<?> arg0, View arg1,
                                       int arg2, long arg3) {
                // TODO Auto-generated method stub

                buttonLogin.setEnabled(true);
                offer_id = offerid.get(arg2);

                savePreference("offer_id", offer_id);


            }

            @Override
            public void onNothingSelected(AdapterView<?> arg0) {
                // TODO Auto-generated method stub

            }
        });


        /*layout4.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                outltateauto.setText(getPreference("FIscalyearCode"));
                hideKeyboard(OutletAccountActivity.this);
            }
        });*/


        layout4.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {

                outltateauto.setText(getPreference("FIscalyearCode"));
                hideKeyboard(OutletAccountActivity.this);
                outltateauto.dismissDropDown();
                return true;
            }
        });

        MarketSp.setOnItemSelectedListener(new OnItemSelectedListener() {

            @Override
            public void onItemSelected(AdapterView<?> arg0, View arg1,
                                       int arg2, long arg3) {
                // TODO Auto-generated method stub

                buttonLogin.setEnabled(true);
                _MarketID = MarketID.get(arg2);
                savePreference("MarketID", _MarketID);
                String Market_name = MarketName.get(arg2);
                savePreference("Market", Market_name);

                //OutletCategoriesTableParse();

                Log.e("****************", "&&&&&&&&&&&&&&&&&&&&&&_Market  "+_MarketID+"     "+Market_name);


                if(!_MarketID.equals("00"))
                {
                    if(MarketID.size()>0 && OutletCategoryID.size()>0)
                        OutletAllTableParse(_MarketID,OutletCategoryID.get(OutletCategorySp.getSelectedItemPosition()));
                }

            }

            @Override
            public void onNothingSelected(AdapterView<?> arg0) {
                // TODO Auto-generated method stub

            }
        });

        OutletCategorySp.setOnItemSelectedListener(new OnItemSelectedListener() {

            @Override
            public void onItemSelected(AdapterView<?> arg0, View arg1,
                                       int arg2, long arg3) {
                // TODO Auto-generated method stub

                buttonLogin.setEnabled(true);
                _OutletCategoryID = OutletCategoryID.get(arg2);
                savePreference("OutletCategoryID", _OutletCategoryID);
                String _OutletCategoryName = OutletCategoryName.get(arg2);
                savePreference("OutletCategoryName", _OutletCategoryName);

                // OutletTableParse();

                Log.e("****************", "&&&&&&&&&&&&&&&&&&&&&& OutletCategoryName  "+_OutletCategoryID+"     "+_OutletCategoryName);


                Log.e("MarketID size", "...."+MarketID.size());
                Log.e("utletCategoryID size", "...."+OutletCategoryID.size());
                Log.e("utletCategoryID size", "...."+MarketSp.getSelectedItemPosition());

                if(MarketSp.getSelectedItemPosition()>=0)
                {
                    if(MarketID.size()>0 && OutletCategoryID.size()>0)
                    {

                        OutletAllTableParse(MarketID.get(MarketSp.getSelectedItemPosition()),_OutletCategoryID);
                    }
                }


            }

            @Override
            public void onNothingSelected(AdapterView<?> arg0) {
                // TODO Auto-generated method stub

            }
        });

        outltateauto.setOnItemClickListener(new OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int arg2, long id) {

                buttonLogin.setEnabled(true);
                autoPos=OutletName.indexOf(dataAdapter.getItem(arg2));

                _OutletID = OutletID.get(autoPos);



                Log.e("UUUUUUUUUUUUUUUUUU","UUUUUUUUUUU  _OutletID  UUUUUUUUUUUUU "+_OutletID);
                String _OutletCode = OutletCode.get(autoPos);
                String _OutletName = OutletName.get(autoPos);
                String ins = InstituteID.get(autoPos);
                String ngo = ProjectID.get(autoPos);
                String is_withinGroup = IsWithinGroup.get(autoPos);

                savePreference("FIscalyearCode", _OutletName) ;
                savePreference("FiscalYearID", _OutletID) ;
                Log.e("FiscalYearID", _OutletID) ;
                setLastMemoDate(_OutletID);
                savePreference("BonusPartyType", BonusPartyType.get(arg2));
                savePreference("Is_WithinGroup", is_withinGroup);

                Log.e("------------","--  is_withinGroup  -- "+is_withinGroup);
                Log.e("------------","--  Is_WithinGroup  -- "+getPreference("Is_WithinGroup"));

                TempData.OutletID= _OutletID;
                TempData.OutletName=_OutletName;

                TempData.TargetCustomer = ngo;
                TempData.InstituteID = ins;


                Log.e("TargetCustomer", " "+ngo);
                Log.e("InstituteID", " "+ins);


                if(!_OutletID.equals("00"))
                {
                    savePreference("OutletCode", _OutletCode);


                }

                InputMethodManager in = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
                in.hideSoftInputFromWindow(view.getApplicationWindowToken(), 0);
            }
        });


        OutletSp.setOnItemSelectedListener(new OnItemSelectedListener() {

            @Override
            public void onItemSelected(AdapterView<?> arg0, View arg1,
                                       int arg2, long arg3) {
                // TODO Auto-generated method stub

                buttonLogin.setEnabled(true);
                _OutletID = OutletID.get(arg2);

                Log.e("UUUUUUUUUUUUUUUUUU","UUUUUUUUUUU  _OutletID  UUUUUUUUUUUUU "+_OutletID);
                String _OutletCode = OutletCode.get(arg2);
                String _OutletName = OutletName.get(arg2);
                String ins = InstituteID.get(arg2);
                String ngo = ProjectID.get(arg2);
                String is_withinGroup = IsWithinGroup.get(arg2);

                savePreference("FIscalyearCode", _OutletName);
                savePreference("FiscalYearID", _OutletID) ;
                savePreference("BonusPartyType", BonusPartyType.get(arg2));
                savePreference("Is_WithinGroup", is_withinGroup);

                Log.e("------------","--  is_withinGroup  -- "+is_withinGroup);
                Log.e("------------","--  Is_WithinGroup  -- "+getPreference("Is_WithinGroup"));

                TempData.OutletID= _OutletID;
                TempData.OutletName=_OutletName;

                TempData.TargetCustomer = ngo;
                TempData.InstituteID = ins;


                Log.e("TargetCustomer", " "+ngo);
                Log.e("InstituteID", " "+ins);


                if(!_OutletID.equals("00"))
                {
                    savePreference("OutletCode", _OutletCode);
                }

            }

            @Override
            public void onNothingSelected(AdapterView<?> arg0) {
                // TODO Auto-generated method stub

            }
        });

        buttonLogin.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View v) {
                // TODO Auto-generated method stub

                buttonLogin.setEnabled(false);
                TempData.SaleScreen="OutletAccount";
                if(CheckOutletValidation())
                {
                    TempData.MarketID= _MarketID;
                    Log.e("GGGGGGGGGGGGGGGGGGGGG", "DDDDDDDDDDDDDDDDDDDDDDDDDDDDd"+_Is_Pharma_Type);


                    Cursor c5 = db.rawQuery("SELECT * FROM outlets where outlet_id = "+"'"+_OutletID+"'");
                    Log.e("query100","SELECT * FROM outlets where outlet_id = "+"'"+_OutletID+"'");
                    if (c5 != null) {
                        if (c5.moveToFirst()) {
                            do {


                                _Is_Pharma_Type = c5.getString(c5.getColumnIndex("pharma_type"));

                                Log.e("PHARMA TYPE", "................."+_Is_Pharma_Type);

                                savePreference("PharmaType", _Is_Pharma_Type);

                            } while (c5.moveToNext());
                        }
                    }


                    if(itemName.equalsIgnoreCase("GPS Update"))
                    {
                        Intent idn = new Intent(OutletAccountActivity.this, GPSUpdated.class);
                        startActivity(idn);
                        finish();
                    }

                    if(itemName.equalsIgnoreCase("View Last Memo"))
                    {
                        Intent idn = new Intent(OutletAccountActivity.this, LastMemoViewActivity.class);
                        startActivity(idn);
                        finish();
                    }

                    if(itemName.equals("Sales Memo"))
                    {





                        if (checkMemo()){


                                if (isInternetOn()) {
                                    if (checkWebMemo()) {
                                        new AsyncMemo_Table().execute();
                                    }else {
                                    Toast.makeText(getApplicationContext(), "Please Save All Web Memo First!", Toast.LENGTH_LONG).show();
                                   }

                                } else {
                                   // new GettingReadyForSales().execute();
                                    Toast.makeText(OutletAccountActivity.this, "Please turn On Internet TO Sync", Toast.LENGTH_LONG).show();
                                }


                        }else {
                            new GettingReadyForSales().execute();

                        }

                    }
                    if(itemName.equalsIgnoreCase("Credit Collection"))
                    {
                        Intent idn = new Intent(OutletAccountActivity.this, CreditHistoryActivity.class);
                        startActivity(idn);
                        finish();
                    }
                    if(itemName.equalsIgnoreCase("Collected List"))
                    {
                        Intent idn = new Intent(OutletAccountActivity.this, CollectedListActivity.class);
                        startActivity(idn);
                        finish();
                    }
                    if(itemName.equalsIgnoreCase("offer"))
                    {

                        if (isInternetOn()) {
                            if (!getPreference("offer_id").equalsIgnoreCase("0"))
                            new getToken().execute();
                            else {
                                Toast.makeText(OutletAccountActivity.this, "Please Select a Offer Type", Toast.LENGTH_LONG).show();
                                buttonLogin.setEnabled(true);
                            }
                        } else {
                            Toast.makeText(OutletAccountActivity.this, "No Internet Connection", Toast.LENGTH_LONG).show();
                            buttonLogin.setEnabled(true);
                        }
                    }

//                    if(itemName.equalsIgnoreCase("Outlet Return NCP to SO"))
//                    {
//
//                        Intent idn = new Intent(OutletAccountActivity.this, SO_ProductReturnActivity.class);
//                        TempData.RerurnProductDetails.clear();
//                        TempData.SelectedProductList.clear();
//                        idn.putExtra("From", "MEMO");
//                        TempData.FiscalYearID=getPreference("FiscalYearID");
//                        startActivity(idn);
//                        finish();
//
//                    }
                    if(itemName.equalsIgnoreCase("Bonus Party Affiliation")){
                        Intent intent = new Intent(OutletAccountActivity.this, BonusPartyAffiliationActivity.class);
                        intent.putExtra("Name","OutletAccountActivity");
                        intent.putExtra("FiscalYearID",_OutletID);
                        startActivity(intent);
                        finish();
                    }

/*				Intent idn = new Intent(OutletAccountActivity.this, SalesOrderActivity.class);
				idn.putExtra("FiscalYearID", _OutletID);
				startActivity(idn);
				finish();*/

                }

            }

        });


        outltateauto.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!outltateauto.getText().toString().equalsIgnoreCase(""))
                outltateauto.setText("");
                else
                    outltateauto.showDropDown();
               /* new Handler().postDelayed(new Runnable() {
                    @Override
                    public void run() {

                    }
                },10);*/


            }
        });

        outltateauto.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                if (!hasFocus) {

                }
            }
        });
    }

    private void setLastMemoDate(String outletID) {

        Cursor memodate = db.rawQuery("SELECT memo_date FROM memos WHERE outlet_id ='"+outletID+"' ORDER by _id DESC LIMIT 1");
        memodate.moveToFirst();
        if (memodate!=null & memodate.getCount()>0){
            lastoutlatememodate.setText(memodate.getString(0));

        }else {
            lastoutlatememodate.setText("NO Memo in Last 40 days");
        }
    }

    public int getPosofOutlate(String id){

        for (int i = 0; i<OutletID.size();i++){
            if (OutletID.get(i).equalsIgnoreCase(id)){
                Log.e("match",OutletID.get(i)+" "+id+" "+i+" "+OutletID.size());
                return i;
            }
        }

        return -1;
    }

    public boolean CheckOutletValidation()
    {

        if(OutletName.size()<=0 || outltateauto.getText().toString().trim().equalsIgnoreCase("")|| getPreference("FiscalYearID").equalsIgnoreCase("NO PREFERENCE") || getPreference("FiscalYearID").equalsIgnoreCase(""))
        {
            Toast.makeText(getApplicationContext(), "Select outlet first!", Toast.LENGTH_LONG).show();
            return false;
        }

        return true;

    }

    public void initiateButtons(Button btn, int id)
    {
        btn = (Button) findViewById(id);
        btn.setOnClickListener((OnClickListener) this);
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

            pDialog = new ProgressDialog(OutletAccountActivity.this);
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
                MemoPushHelper memoPushHelper = new MemoPushHelper(OutletAccountActivity.this);
                ArrayList requestJson= memoPushHelper.Memos();
                for(int i=0;i<requestJson.size();i++)
                {
                    Log.e("request_push_Service", requestJson.get(i).toString());
                    responseMemos= JsonParse.makeServiceCall(url, requestJson.get(i).toString());
                    Log.e("request_push_Service", responseMemos);

                    memoPushHelper.processMemo(responseMemos);

                }

            } catch (Exception e) {
                Log.e("MemoAutoPush",e.getLocalizedMessage());
            }

            return null;
        }

        @Override
        protected void onPostExecute(String file_url) {

//            runOnUiThread(new Runnable() {
//                @Override
//                public void run() {
//
//                }
//            });

            pDialog.dismiss();
            try {
                JSONObject challan_list =  challanPushHelper.getPendingAckChallan();
                Log.e("challan_list",challan_list.getJSONArray("challan_list")+"");
                if (challan_list.getJSONArray("challan_list").length()>0){
                    new RecevingAcknowledgment().execute();
                }else {
                    new  ProdcutReturn_Table().execute();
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

            pDialog = new ProgressDialog(OutletAccountActivity.this);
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
                                Toast.makeText(OutletAccountActivity.this, return_challan.getString("message"), Toast.LENGTH_LONG).show();
                            }

                        }


                    }catch(Exception e){Toast.makeText(OutletAccountActivity.this, Constants.SERVER_MESSAGE, Toast.LENGTH_LONG).show();}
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

    String challanResponse = "";
    String ExpireDate = "";

    String responsPayment;
    class AsyncNcpMemoPush extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();

            pDialog = new ProgressDialog(OutletAccountActivity.this);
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



                NcpMemoHelper mh = new NcpMemoHelper(OutletAccountActivity.this);

                responsPayment = JsonParse.makeServiceCall(url,mh.generatePushJson().toString());
                Log.e("Ncp_memo_create: ", responsPayment);
                JSONObject jsonObject=new JSONObject(responsPayment);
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

            new ProdcutReplacementToOutlet_Table().execute();
        }

    }
    class ProdcutReplacementToOutlet_Table extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();

            pDialog = new ProgressDialog(OutletAccountActivity.this);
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
                    ob.put("mac", getPreference("mac"));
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
                        Toast.makeText(OutletAccountActivity.this, Constants.SERVER_MESSAGE, Toast.LENGTH_LONG).show();
                    }
                }
            });

        }
    }


    class RecevingAcknowledgment extends AsyncTask<String, String, String> {


        @Override
        protected void onPreExecute() {
            super.onPreExecute();

            pDialog = new ProgressDialog(OutletAccountActivity.this);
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
                challanResponse = JsonParse.makeServiceCall(url, challanPushHelper.getPendingAckChallan().toString());
                challanPushHelper.processChallanPush(challanResponse);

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
                    new  ProdcutReturn_Table().execute();
                }
            });





        }

    }
    class AsyncTradeOfferPolicy extends AsyncTask<String, String, String> {
        String responseOutlet = "";

        @Override
        protected void onPreExecute() {
            super.onPreExecute();

            pDialog = new ProgressDialog(OutletAccountActivity.this);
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

                responseOutlet = JsonParse.makeServiceCall(url, ob.toString());
                Log.e("TradeOfferPolicy", "response: " + responseOutlet);
                JSONObject jsonObject=new JSONObject(responseOutlet.toString());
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
            pDialog = new ProgressDialog(OutletAccountActivity.this);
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

            pDialog = new ProgressDialog(OutletAccountActivity.this);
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
                        Toast.makeText(OutletAccountActivity.this, Constants.SERVER_MESSAGE, Toast.LENGTH_LONG).show();
                    }

                    pDialog.dismiss();

                }
            });

            pDialog.dismiss();
            Toast.makeText(getApplicationContext(), "Data push successfully done!", Toast.LENGTH_LONG).show();
        }
    }
    private void ThanaParse()
    {
        buttonLogin.setEnabled(true);
        ThanaID.clear();
        ThanaName.clear();
        Cursor c = db.rawQuery("SELECT * FROM thana ORDER BY thana_name ASC");
        if (c != null) {
            if (c.moveToFirst()) {
                do {

                    String Thana_Id = c.getString(c.getColumnIndex("thana_id"));
                    String Thana_Name = c.getString(c.getColumnIndex("thana_name"));

                    ThanaID.add(Thana_Id);
                    ThanaName.add(Thana_Name);

                } while (c.moveToNext());
            }

            ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(OutletAccountActivity.this,R.layout.spinner_text, ThanaName);
            dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            ThanaSp.setAdapter(dataAdapter);

            if(!getPreference("thanaID").equalsIgnoreCase("NO PREFERENCE")&&!getPreference("thanaID").equalsIgnoreCase(""))
            {
                int SelectedPos=ThanaID.indexOf(getPreference("thanaID"));
                Log.e("MARKET POS:", ".........."+SelectedPos);
                ThanaSp.setSelection(SelectedPos);
            }


        }

    }


    private void OfferType()
    {
        buttonLogin.setEnabled(true);
        offerid.clear();
        offerName.clear();
        offerid.add("0");
        offerName.add("Please Select a Offer Type");
        Cursor c = db.rawQuery("SELECT * FROM offer_type where status=1 and start_date>="+getCurrentDate()+" and "+getCurrentDate()+"<= end_date  ORDER BY offer_name ASC");
        if (c != null) {
            if (c.moveToFirst()) {
                do {

                    String offer_id = c.getString(c.getColumnIndex("offer_id"));
                    String offer_name = c.getString(c.getColumnIndex("offer_name"));

                    offerid.add(offer_id);
                    offerName.add(offer_name);

                } while (c.moveToNext());
            }

            ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(OutletAccountActivity.this,R.layout.spinner_text, offerName);
            dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            offerSp.setAdapter(dataAdapter);




        }

    }

    private void MarketParse(String Thana_ID)
    {
        MarketID.clear();
        MarketName.clear();
        Cursor c = db.rawQuery("SELECT * FROM markets where thana_id="+"'"+Thana_ID+"' and isDeactivated!='1' ORDER BY market_name COLLATE NOCASE ASC");
        if (c != null) {
            if (c.moveToFirst()) {
                do {

                    String Market_Id = c.getString(c.getColumnIndex("market_id"));
                    String Market_Name = c.getString(c.getColumnIndex("market_name"));

                    MarketID.add(Market_Id);
                    MarketName.add(Market_Name);


                } while (c.moveToNext());
            }

            if (MarketID.size()==0){
                savePreference("FIscalyearCode","");
                savePreference("FiscalYearID","");
                outltateauto.setText("");
            }
            ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(OutletAccountActivity.this,R.layout.spinner_text, MarketName);
            dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            MarketSp.setAdapter(dataAdapter);
            if(!getPreference("MarketID").equalsIgnoreCase("NO PREFERENCE")&&!getPreference("MarketID").equalsIgnoreCase(""))
            {
                int SelectedPos=MarketID.indexOf(getPreference("MarketID"));
                Log.e("MARKET POS:", ".........."+SelectedPos);
                MarketSp.setSelection(SelectedPos);
            }

        }

    }

    private void OutletCategoriesTableParse()
    {
        buttonLogin.setEnabled(true);
        OutletCategoryID.clear();
        OutletCategoryName.clear();
        OutletCategoryID.add("0");
        OutletCategoryName.add("All");

        Cursor c = db.rawQuery("SELECT * FROM outlet_categories ORDER BY outlet_category_name COLLATE NOCASE ASC");
        if (c != null) {
            if (c.moveToFirst()) {
                do {

                    String outlet_category_id = c.getString(c.getColumnIndex("outlet_category_id"));
                    String outlet_category_name = c.getString(c.getColumnIndex("outlet_category_name"));

                    OutletCategoryID.add(outlet_category_id);
                    OutletCategoryName.add(outlet_category_name);

                } while (c.moveToNext());
            }

            ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(OutletAccountActivity.this,R.layout.spinner_text, OutletCategoryName);
            dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            OutletCategorySp.setAdapter(dataAdapter);

            if(!getPreference("OutletCategoryID").equalsIgnoreCase("NO PREFERENCE")&&!getPreference("OutletCategoryID").equalsIgnoreCase(""))
            {
                int SelectedPos=OutletCategoryID.indexOf(getPreference("OutletCategoryID"));
                Log.e("Category POS:", ".........."+SelectedPos);
                OutletCategorySp.setSelection(SelectedPos);
            }

        }

    }

    private void OutletAllTableParse( String marketID,String typeID)
    {

        OutletID.clear();
        OutletCode.clear();
        OutletName.clear();
        ProjectID.clear();
        InstituteID.clear();
        IsWithinGroup.clear();
        BonusPartyType.clear();

        Cursor c;
        String Query ;
        if(typeID.equalsIgnoreCase("0")) {
            Query = "SELECT * FROM outlets  WHERE market_id='" + marketID + "' and isDeactivated!='1' ORDER BY outlet_name COLLATE NOCASE ASC";
            c = db.rawQuery(Query);
        }
        else {
            Query ="SELECT * FROM outlets  WHERE market_id='" + marketID + "' AND outlet_category_id='" + typeID + "' and isDeactivated!='1' ORDER BY outlet_name COLLATE NOCASE ASC";
            c = db.rawQuery(Query);

        }

        Log.e("courser count",Query+" "+c.getCount()+"");
        if (c != null) {
            if (c.moveToFirst()) {
                do {

                    String outlet_id = c.getString(c.getColumnIndex("outlet_id"));
                    String outlet_code = c.getString(c.getColumnIndex("outlet_code"));
                    String outlet_name = c.getString(c.getColumnIndex("outlet_name"));
                    String institute_id = c.getString(c.getColumnIndex("ngo_ins_id"));
                    String project_id = c.getString(c.getColumnIndex("isNgo"));
                    String bonusPartyType = c.getString(c.getColumnIndex("bonus_party_type"));
                    String is_within_group = c.getString(c.getColumnIndex("is_within_group"));

                    Log.e("is_within_group",project_id);

                    BonusPartyType.add(bonusPartyType);
                    OutletID.add(outlet_id);
                    Log.e("outlateID",outlet_id);
                    OutletCode.add(outlet_code);
                    OutletName.add(outlet_name);
                    ProjectID.add(project_id);
                    InstituteID.add(institute_id);
                    IsWithinGroup.add(is_within_group);

                } while (c.moveToNext());
            }

            for(int i=0;i<OutletName.size();i++)
            {
                Log.e("OUTLET_NAME:",OutletName.get(i));
                Log.e("OUTLET_ID:",OutletID.get(i));

            }



           dataAdapter = new ArrayAdapter<String>(OutletAccountActivity.this,R.layout.outlet_dw, OutletName);
            dataAdapter.setDropDownViewResource(R.layout.simple_spinner_dropdown_item);
            OutletSp.setAdapter(dataAdapter);
            outltateauto.setAdapter(dataAdapter);
            outltateauto.setThreshold(1);






            if(!getPreference("FiscalYearID").equalsIgnoreCase("NO PREFERENCE")&&!getPreference("FiscalYearID").equalsIgnoreCase(""))
            {
                int SelectedPos= OutletID.indexOf(getPreference("FiscalYearID").trim());
               if (SelectedPos>=0) {
                   Log.e("OUTlET POS:", ".........." + SelectedPos + " " + getPreference("FiscalYearID") + " " + OutletID.size());
                   OutletSp.setSelection(SelectedPos);
                   outltateauto.setListSelection(SelectedPos);
                 outltateauto.setText(OutletName.get(SelectedPos));
                   savePreference("Is_WithinGroup", IsWithinGroup.get(SelectedPos));
                   savePreference("FIscalyearCode",OutletName.get(SelectedPos));
                   TempData.OutletID= OutletID.get(SelectedPos);
                   Log.e("IamIN","3");
                   TempData.OutletName=OutletName.get(SelectedPos);
                   setLastMemoDate(TempData.OutletID);
                   _OutletID = OutletID.get(SelectedPos);
                   Log.e("_OutletId",_OutletID);
                   TempData.TargetCustomer = ProjectID.get(SelectedPos);
                   TempData.InstituteID = InstituteID.get(SelectedPos);
                //   savePreference("FiscalYearID",_OutletID);
               }else {
                   if (OutletName.size()>0) {
                       Log.e("IamIN","2");
                      outltateauto.setText(OutletName.get(0));
                       savePreference("Is_WithinGroup", IsWithinGroup.get(0));
                       savePreference("FIscalyearCode",OutletName.get(0));
                       TempData.OutletID = OutletID.get(0);
                       TempData.OutletName = OutletName.get(0);
                       setLastMemoDate(TempData.OutletID);
                       _OutletID = OutletID.get(0);
                       Log.e("_Out_OutletId",_OutletID);
                       TempData.TargetCustomer = ProjectID.get(0);
                       TempData.InstituteID = InstituteID.get(0);
                     savePreference("FiscalYearID",_OutletID);
                   }
                   else
                       outltateauto.setText("");
               }
            }else {
                if (OutletName.size()>0) {
                    Log.e("IamIN","1");
                    outltateauto.setText(OutletName.get(0));
                    savePreference("Is_WithinGroup", IsWithinGroup.get(0));
                    savePreference("FIscalyearCode",OutletName.get(0));
                    TempData.OutletID = OutletID.get(0);
                    _OutletID = OutletID.get(0);
                    TempData.OutletName = OutletName.get(0);
                    setLastMemoDate(TempData.OutletID);
                    TempData.TargetCustomer = ProjectID.get(0);
                    TempData.InstituteID = InstituteID.get(0);
                    savePreference("FiscalYearID",_OutletID);
                    Log.e("OutValue_OutletId",_OutletID);
                }
                else
                    outltateauto.setText("");
                savePreference("Is_WithinGroup", "0");

            }

        }

    }

    private void OutletTableParse()
    {

        OutletID.clear();
        OutletCode.clear();
        OutletName.clear();
        Is_Pharma_Type.clear();



        Cursor c = db.rawQuery("SELECT * FROM outlets where outlet_category_id="+"'"+_OutletCategoryID+"'"+" and market_id="+"'"+_MarketID+"' ORDER BY outlet_name ASC");
        if (c != null) {
            if (c.moveToFirst()) {
                do {

                    String outlet_id = c.getString(c.getColumnIndex("outlet_id"));
                    String outlet_code = c.getString(c.getColumnIndex("outlet_code"));
                    String outlet_name = c.getString(c.getColumnIndex("outlet_name"));



                    OutletID.add(outlet_id);
                    OutletCode.add(outlet_code);
                    OutletName.add(outlet_name);


                } while (c.moveToNext());
            }

            ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(OutletAccountActivity.this,R.layout.spinner_text, OutletName);
            dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            OutletSp.setAdapter(dataAdapter);
        }

    }

    public static void hideKeyboard(Activity activity) {
        InputMethodManager imm = (InputMethodManager) activity.getSystemService(Activity.INPUT_METHOD_SERVICE);
        //Find the currently focused view, so we can grab the correct window token from it.
        View view = activity.getCurrentFocus();
        //If no view currently has focus, create a new one, just so we can grab a window token from it
        if (view == null) {
            view = new View(activity);
        }
        imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        // TODO Auto-generated method stub
        if(keyCode==KeyEvent.KEYCODE_BACK)
        {
            Intent idd = new Intent(OutletAccountActivity.this, MainActivity.class);
            startActivity(idd);
            finish();
            return true;
        }
        return super.onKeyDown(keyCode, event);

    }

    @Override
    public void onClick(View v) {
        // TODO Auto-generated method stub
        if(v.getId()==R.id.btn_back)
        {

            Intent idd = new Intent(OutletAccountActivity.this, MainActivity.class);
            startActivity(idd);
            finish();
        }

        else if(v.getId()==R.id.btn_home){
            Intent intent = new Intent(OutletAccountActivity.this, MainActivity.class);
            startActivity(intent);
            finish();
        }
    }


    @Override
    public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
        // TODO Auto-generated method stub
        Intent intent;

		/*radioAdapter.setSelectedLocation(position);
		radioAdapter.notifyDataSetChanged();*/

		/*switch (position) {
		case 0:

			intent = new Intent(OutletAccountActivity.this, GPSUpdated.class);
			startActivity(intent);
			finish();
			break;

		case 1:
			intent = new Intent(OutletAccountActivity.this, LastLiftingActivity.class);
			startActivity(intent);
			finish();
			break;
		case 2:
			intent = new Intent(OutletAccountActivity.this, SalesOrderActivity.class);
			startActivity(intent);
			finish();
			break;

			case 3:
			intent = new Intent(OutletAccountActivity.this, CreditHistoryActivity.class);
			startActivity(intent);
			finish();
			break;

		case 4:
			intent = new Intent(OutletAccountActivity.this, CollectedListActivity.class);
			startActivity(intent);
			finish();
			break;
		case 5:
			intent = new Intent(OutletAccountActivity.this, MarketProductReturnActivity.class);
			startActivity(intent);
			finish();
			break;*/
		/*case 5:
			intent = new Intent(OutletAccountDetailsActivity.this, RSO_Commissions_Activity.class);
			startActivity(intent);
			finish();
			break;
		case 6:
			intent = new Intent(OutletAccountDetailsActivity.this, Market_Photo_upload_Activation.class);
			startActivity(intent);
			finish();
			break;
		case 7:
			intent = new Intent(OutletAccountDetailsActivity.this, TopBottom_List_Activity.class);
			startActivity(intent);
			finish();
			break;

		case 8:
			intent = new Intent(OutletAccountDetailsActivity.this, New_Outlet_Create_Activation.class);
			startActivity(intent);
			finish();
			break;

		case 9:
			intent = new Intent(OutletAccountDetailsActivity.this, Pending_Market_Upload_Activity.class);
			startActivity(intent);
			finish();
			break;

		case 10:
			intent = new Intent(OutletAccountDetailsActivity.this, PendingSMSRequest_Activity.class);
			startActivity(intent);
			finish();
			break;


		default:
			break;*/
//		}
    }

    class GettingReadyForSales extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {

            super.onPreExecute();

            pDialog = new ProgressDialog(OutletAccountActivity.this);
            pDialog.setMessage("Getting Ready Your Products");
            pDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            pDialog.setIndeterminate(false);
            pDialog.setCancelable(false);
            pDialog.show();
        }

        @Override
        protected String doInBackground(String... args) {

            BPSelected_bonus.clear();
            BPSelected_product.clear();
            BPSelected_set.clear();
            BPSelected_policy_type.clear();
            BPSelected_option_id.clear();
            policyArrayList.clear();
            PolicySetRelation.clear();

            Log.e("Selected_bonus_old",new Gson().toJson(OldBPSelected_bonus));
            Log.e("Selected_bonus",new Gson().toJson(BPSelected_bonus));

            savePreference("Market", MarketSp.getSelectedItem().toString());
            savePreference("Thana", ThanaSp.getSelectedItem().toString());

            TempData.tempThana=ThanaSp.getSelectedItem().toString();
            TempData.tempMarket=MarketSp.getSelectedItem().toString();


            Log.e("TempData.tempMarket", ".................."+MarketSp.getSelectedItem().toString());
            Log.e("TempData.tempThana", ".............."+ThanaSp.getSelectedItem().toString());

            Cursor c2 = db.rawQuery("SELECT P.product_id,P.so_id,P.product_name,P.quantity,P.product_category_id,P.product_type_id FROM products P INNER JOIN so_stocks SS ON P.product_id=SS.product_id WHERE P.is_active ='1' group by P.product_id,P.so_id,P.product_name,P.quantity,P.product_category_id,P.product_type_id ORDER BY P.product_order ASC");
            if (c2 != null) {
                if (c2.moveToFirst()) {
                    do {

                        Log.e("EEEEEEEEEEEEEEEEEE", "-----------***********----------");


                        String so_id = c2.getString(c2.getColumnIndex("so_id"));
                        String product_id = c2.getString(c2.getColumnIndex("product_id"));
                        String product_name = c2.getString(c2.getColumnIndex("product_name"));
                        String product_quantity = c2.getString(c2.getColumnIndex("quantity"));
                        String product_category_id = c2.getString(c2.getColumnIndex("product_category_id"));
                        String product_type_id = c2.getString(c2.getColumnIndex("product_type_id"));


                        savePreference(product_id, "0.0");

                        String query="SELECT * FROM product_boolean_table WHERE product_id='"+product_id+"' AND outlet_id='"+ _OutletID+"'";
                        Log.e("ProductInsertCheckQuery", query);
                        Log.e("productcheck","SELECT * FROM product_boolean_table WHERE product_id='"+product_id+"' AND outlet_id='"+ _OutletID+"'");
                        Cursor c1=db.rawQuery(query);
                        if(c1.getCount()==0)
                        {
                            HashMap<String,String> map=new HashMap<String,String>();
                            map.put("so_id", so_id);
                            map.put("outlet_id", _OutletID);
                            map.put("product_id", product_id);
                            map.put("quantity", product_quantity);
                            map.put("boolean","false" );
                            map.put("product_category_id", product_category_id);
                            map.put("product_type_id", product_type_id);

                            db.InsertTable(map, "product_boolean_table");
                        }
                    } while (c2.moveToNext());
                }
            }

            //Log.e("EEEEEEEEEEEEEEEEEE", "UUUUUUUUUUUUUUUUUUU*** OUTLET_ID" +OUTLET_ID);

            savePreference("Market", MarketSp.getSelectedItem().toString());
            savePreference("Thana", ThanaSp.getSelectedItem().toString());

            TempData.tempThana=ThanaSp.getSelectedItem().toString();
            TempData.tempMarket=MarketSp.getSelectedItem().toString();
            savePreference("BonusPartyType", BonusPartyType.get(autoPos));

            Log.e("TempData.tempMarket", ".................."+MarketSp.getSelectedItem().toString());
            Log.e("TempData.tempThana", ".............."+ThanaSp.getSelectedItem().toString());
            Log.e("BonusPartyType", ".............."+ BonusPartyType.get(autoPos));



            return null;
        }

        @Override
        protected void onPostExecute(String file_url) {

            runOnUiThread(new Runnable() {
                @Override
                public void run() {

                   // TempData.priceMap.clear();
                    TempData.open_bonus.clear();
                    savePreference(Constants.MEMO_START_TIME,getCurrentDateTime());
                    TempData.editMemo="false";
                    Intent idn = new Intent(OutletAccountActivity.this, SalesOrderActivity.class);
                    idn.putExtra("FiscalYearID", _OutletID);
                    startActivity(idn);
                    finish();

                    pDialog.dismiss();
                }
            });


        }

    }


    class getToken extends AsyncTask<String, String, String> {
        String RESPONSE;
        ProgressDialog progressDialog;
        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            progressDialog = new ProgressDialog(OutletAccountActivity.this);
            progressDialog.setTitle("Getting Token.......");
            progressDialog.setCancelable(false);
            progressDialog.show();
        }


        @Override
        protected String doInBackground(String... args) {

            RESPONSE = "";

            try {
               String url = "http://182.160.103.236:8079/api_data_webtoapp_retrives/get_so_token.json";
               // String url = "http://202.126.123.157/smc_test/api_data_webtoapp_retrives/get_so_token.json";

                String requestJson = generateTokenJson();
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
                        progressDialog.dismiss();
                        Log.e("token: ", "token: " + RESPONSE);
                        buttonLogin.setEnabled(true);
                        JSONObject jsonObject = new JSONObject(RESPONSE);
                        if (RESPONSE != null) {

                            Intent intent = new Intent(OutletAccountActivity.this,WebView.class);
                            intent.putExtra("url",jsonObject.getString("form_url"));
                            startActivity(intent);

//								savePreference("CreditCollectionCheck", "1");
                        } else {
                            Log.e("ServiceHandler", "Couldn't get any data from the url");
                        }

                    } catch (Exception e) {
                    }
                }
            });



        }

    }

    private String generateTokenJson() {



        JSONObject jsonObject = new JSONObject();
        try {

            jsonObject.put("office_id",  getPreference("Office_Id"));
            jsonObject.put("mac",  getPreference("mac"));
            jsonObject.put("so_id",getPreference("SO"));
            jsonObject.put("offer_type_id",getPreference("offer_id"));
            jsonObject.put("outlet_id",TempData.OutletID);


        } catch (JSONException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }

        return jsonObject.toString();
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
}
