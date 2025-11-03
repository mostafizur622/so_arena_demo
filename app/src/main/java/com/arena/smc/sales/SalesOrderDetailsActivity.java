package com.arena.smc.sales;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.database.Cursor;
import android.location.LocationManager;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.Environment;
import android.text.TextUtils;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.Window;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.arena.print.PrintActivity1;
import com.arena.print.PrintDaftMemoActivity;
import com.arena.smc.HelperClass.BonusTargetHelper;
import com.arena.smc.adaper.SalesOrderDetailsAdaper1;
import com.arena.smc.util.EditMemoDatabaseHelper;
import com.arena.smc.util.ParentActivity;
import com.arena.smc.util.TempData;
import com.google.gson.Gson;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.text.DecimalFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;

import static com.arena.smc.util.TempData.BPSelected_bonus;
import static com.arena.smc.util.TempData.BPSelected_product;
import static com.arena.smc.util.TempData.combination_idMap;
import static com.arena.smc.util.TempData.discountmap;
import static com.arena.smc.util.TempData.discountoffer;
import static com.arena.smc.util.TempData.discountofferPolicyid;
import static com.arena.smc.util.TempData.discounttype;
import static com.arena.smc.util.TempData.policyArrayList;
import static com.arena.smc.util.TempData.price_idMap;


public class SalesOrderDetailsActivity extends ParentActivity implements OnClickListener {

    ArrayList<HashMap<String, String>> Data = new ArrayList<HashMap<String, String>>();
    private DatePickerDialog CurrentDatePickerDialog;
    private SimpleDateFormat dateFormatter;
    private int year1;
    private int month1;
    private int day1;

    //SalesOrderDetailsAdaper Adapter;
    SalesOrderDetailsAdaper1 Adapter;
    ListView list_add_vehicle_details;
    private Button btnBack, btnHome;

    TextView HeaderTitleTv, CodeNoTv, total_discount;
    Button SaveBtn, SavePrintButton, DraftPrintButton, DatePicker;
    EditText PaymentEd, etPayment;
    TextView TotalPrice, CreditTv, txtGift, txtBonus, txtBonusExtra, policy_tag;
    ImageView addDiscount;
    ArrayList<HashMap<String, String>> product_history;
    ArrayList<Integer> num = new ArrayList<Integer>();
    String price = "";
    Double SubTotal = 0.0;
    String memoNo = "";
    String FromApp = "";
    String for_memo_delete = "";
    String MemosDate = "";
    String MemoDateTime = "";
    String MemoSyncStatus = "";
    String date = "";
    String editableAllow = "0";
    DatabaseHandler db;
    Double totalvat = 0.0;
    //String giftID="";
    private String file = "mydata";

    ArrayList<HashMap<String, String>> ItemListFromDB = new ArrayList<HashMap<String, String>>();
    ArrayList<HashMap<String, String>> GiftItem = new ArrayList<HashMap<String, String>>();
    ArrayList<HashMap<String, String>> SampleItem = new ArrayList<HashMap<String, String>>();
    ArrayList<HashMap<String, String>> Bonus = new ArrayList<HashMap<String, String>>();
    ArrayList<HashMap<String, String>> orderList = new ArrayList<HashMap<String, String>>();
    BonusTargetHelper bonusTargetHelper;
    private String ForEditMeno;
    private String memodate;
    ImageView addBonusBtn;

    String product_name, product_type_id;
    //private static BixolonPrinter bxlPrinter = null;
    Spinner memoTypeSpinner;
    ArrayList<String> MemoTypeID = new ArrayList<String>();
    ArrayList<String> MemoTypeName = new ArrayList<String>();
    String saveMemoType = "0"; // 0 for Cash, 1 for Credit
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setContentView(R.layout.sales_order_details);

        policyArrayList.clear();
        bonusTargetHelper = new BonusTargetHelper(this);
        Bundle b = getIntent().getExtras();
        if (b != null) {
            ForEditMeno = b.getString("ForEditMeno");
        }

        if (TempData.editMemo.equalsIgnoreCase("true")) {
            date = TempData.MemoDateTime;
        } else {
            date = getCurrentDate();
        }

        Log.e("Date:", String.valueOf(date));
        String pattern = "yyyy-MM-dd";
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat(pattern, Locale.getDefault());
        Date datevalue = null;

        try {
            datevalue = simpleDateFormat.parse(String.valueOf(date));
            simpleDateFormat.applyPattern(pattern);
            memodate = simpleDateFormat.format(datevalue);

            //memodate = datevalue.toString();
            Log.e("MemoDate:", String.valueOf(memodate));
        } catch (ParseException e) {
            e.printStackTrace();
        }

        db = new DatabaseHandler(this);

        TextView txtUser = (TextView) findViewById(R.id.txtUser);

        txtUser.setText(getPreference("UserName"));

        DisplayMetrics dm = new DisplayMetrics();

        getWindowManager().getDefaultDisplay().getMetrics(dm);

        int width = dm.widthPixels / 15;

      /*  LinearLayout layout = (LinearLayout)findViewById(R.id.layoutBg);
		LayoutParams params = new LayoutParams(LayoutParams.MATCH_PARENT,LayoutParams.MATCH_PARENT);
		params.setMargins(width, 0, width, 0);
		layout.setLayoutParams(params);
      */

        Log.e("INSTRITUTE-ID", "..........." + TempData.InstituteID);

        TempData.INVOICE_DETAILS.clear();

        list_add_vehicle_details = (ListView) findViewById(R.id.list);
        HeaderTitleTv = (TextView) findViewById(R.id.txtTitleName);
        CodeNoTv = (TextView) findViewById(R.id.txtSOCode);
        txtGift = (TextView) findViewById(R.id.txtGift);
        txtBonus = (TextView) findViewById(R.id.txtBonus);
        total_discount = (TextView) findViewById(R.id.discount);
        policy_tag = (TextView) findViewById(R.id.policy_tag);
        txtBonusExtra = (TextView) findViewById(R.id.txtBonusExtra);
        addBonusBtn = (ImageView) findViewById(R.id.addBonusBtn);
        addDiscount = (ImageView) findViewById(R.id.addDiscount);

        policy_tag.setOnClickListener(v -> {
            Intent intent = new Intent(SalesOrderDetailsActivity.this, BonusPolicySet.class);
            startActivity(intent);
            Log.e("click", "policy_tag");
        });

        addDiscount.setOnClickListener(v -> {
            Intent intent = new Intent(SalesOrderDetailsActivity.this, BonusPolicySet.class);
            startActivity(intent);
            Log.e("click", "add_Discount");
        });

        LinearLayout BonusLayout = (LinearLayout) findViewById(R.id.BonusLayout);

        HeaderTitleTv.setText("Product Sales");

        CodeNoTv.setText(getPreference("FiscalYearID"));

        initiateButtons(btnBack, R.id.btn_back);
        initiateButtons(btnHome, R.id.btn_home);

		/*TempData.FiscalYearID="";
		TempData.MarketID="null";*/

        TotalPrice = (TextView) findViewById(R.id.netpayable);
        CreditTv = (TextView) findViewById(R.id.CreditTv);

        PaymentEd = (EditText) findViewById(R.id.PaymentAmountEd);
        SaveBtn = (Button) findViewById(R.id.SaveButton);
        SavePrintButton = (Button) findViewById(R.id.SavePrintButton);
        DraftPrintButton = (Button) findViewById(R.id.DraftPrintButton);

        etPayment = (EditText) findViewById(R.id.etPayment);

        DatePicker = (Button) findViewById(R.id.DatePickerButton);
        DatePicker.setText(getCurrentDate());

        dateFormatter = new SimpleDateFormat("yyyy-MM-dd", Locale.US);

        setDateTimeField();

        Log.e("InstituteID1: ", TempData.InstituteID);

        BonusButtonShow();

        ProduSctDisplayListView();

        bonus_show_WithoutDB();

        //bonus_show();

		/*if(TempData.editMemo.equalsIgnoreCase("true"))
		{
			DraftPrintButton.setVisibility(View.GONE);
		}
		else
		{
			DraftPrintButton.setVisibility(View.VISIBLE);
		}*/

        etPayment.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View view) {
                SavePrintButton.setEnabled(true);
                SaveBtn.setEnabled(true);
            }
        });

        if (TempData.InstituteID.equalsIgnoreCase("0") || TempData.InstituteID.equalsIgnoreCase(""))
            etPayment.setText(TotalPrice.getText().toString());
        else
            etPayment.setText("0.0");

        Log.e("checkt", TotalPrice.getText().toString() + " " + etPayment.getText().toString());
        try {
            CreditTv.setText(String.valueOf(Double.parseDouble(TotalPrice.getText().toString()) - Double.parseDouble(etPayment.getText().toString())));
        } catch (NumberFormatException e) {
            e.printStackTrace();
        }

        addBonusBtn.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View view) {

                Intent idn = new Intent(SalesOrderDetailsActivity.this, BonusProductListActivity.class);
                startActivity(idn);
//				finish();
            }
        });

		/*if(TempData.TotalBonusProductList.toString().equalsIgnoreCase("[]") && TempData.BonusShowList.toString().equalsIgnoreCase("[]"))
		{
			BonusLayout.setVisibility(View.GONE);
		}*/

        BonusLayout.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View view) {

                TempData.TempBonus = txtBonus.getText().toString();
                TempData.TempExtraBonus = txtBonusExtra.getText().toString();
                Log.e("++++++", "TempData.TempBonus: " + TempData.TempBonus);
                Log.e("++++++", "TempData.TempExtraBonus: " + TempData.TempExtraBonus);
                Log.e("++++++", "TempData.BonusShowList " + TempData.BonusShowList);

                Intent idn = new Intent(SalesOrderDetailsActivity.this, BonusShowListActivity.class);
                startActivity(idn);
                //finish();

            }
        });

        DraftPrintButton.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View v) {
                // TODO Auto-generated method stub
                Cursor c2 = db.rawQuery("SELECT * FROM products ORDER BY product_order ASC");
                if (c2 != null) {
                    if (c2.moveToFirst()) {
                        do {

                            String product_id = c2.getString(c2.getColumnIndex("product_id"));
                            savePreference(product_id, "0.0");

                        } while (c2.moveToNext());
                    }
                }

                if (!TotalPrice.getText().toString().equals("0.00")) {
                    bonus_Draft_WithoutDB();
                    DaftPrintDataToTable();

                }
            }
        });


        SavePrintButton.setOnClickListener(v -> {

            if (SalesOrderDetailsAdaper1.not_bonus==1){
                Toast.makeText(getApplicationContext(), "This Memo Doesn't meet Bonus Policy!", Toast.LENGTH_LONG).show();
                return;
            }

            SavePrintButton.setEnabled(false);

            SaveBtn.setEnabled(false);

            Cursor c2 = db.rawQuery("SELECT * FROM products ORDER BY product_order ASC");
            if (c2 != null) {
                if (c2.moveToFirst()) {
                    do {

                        String product_id = c2.getString(c2.getColumnIndex("product_id"));
                        savePreference(product_id, "0.0");

                    } while (c2.moveToNext());
                }
            }

            Log.e("PaymmentText", "" + etPayment.getText().toString() + getPreference("Is_WithinGroup"));
            if (EmptyPaymentValidation()) {

                    if (injectable_product_check().equalsIgnoreCase("0")) {
                        if (EmptyPaymentValidation()) {
                            if (TempData.editMemo.equalsIgnoreCase("true"))
                                SavePrintAlertDialog();
                            else {
                                if (!TotalPrice.getText().toString().equals("0.00")) {

                                    new SavePrintData().execute();
                                }
                            }
                        }
                    } else if (injectable_product_check().equalsIgnoreCase("1") && getPreference("Is_WithinGroup").equalsIgnoreCase("1")) {
                        if (EmptyPaymentValidation()) {
                            if (TempData.editMemo.equalsIgnoreCase("true"))
                                SavePrintAlertDialog();
                            else {
                                if (!TotalPrice.getText().toString().equals("0.00")) {

                                    new SavePrintData().execute();
                                }
                            }
                        }
                    } else {
                        Toast.makeText(getApplicationContext(), "Not Saleable Product!", Toast.LENGTH_LONG).show();
                    }

            }

            Log.e("----", "------injectable_product_check()-----" + injectable_product_check());

        });

        SaveBtn.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                if (SalesOrderDetailsAdaper1.not_bonus==1){
                    Toast.makeText(getApplicationContext(), "This Memo Doesn't meet Bonus Policy!", Toast.LENGTH_LONG).show();
                    return;
                }
                SavePrintButton.setEnabled(false);
                SaveBtn.setEnabled(false);
                Cursor c1 = db.rawQuery("SELECT * FROM memos where from_app='1' order by _id DESC limit 1");
                c1.moveToFirst();
                if (c1.getCount() > 0) {
                    SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH);
                    Date date = null;
                    try {
                        date = format.parse(c1.getString(c1.getColumnIndex("memo_date")));
                    } catch (ParseException e) {
                        e.printStackTrace();
                    }

                    Calendar timetcal = Calendar.getInstance();

                    Date currentDate = timetcal.getTime();

                    Log.e("date", String.valueOf(date));
                    if (TempData.editMemo.equalsIgnoreCase("false")) {
                        SavePrintButton.setEnabled(false);
                        SaveBtn.setEnabled(false);
                        if (!currentDate.after(date)) {
                            Log.e("date", c1.getString(c1.getColumnIndex("memo_date")));
                            Toast.makeText(SalesOrderDetailsActivity.this, "Invalid Date", Toast.LENGTH_LONG).show();
                            return;
                        }

                    }
                }

				/*Cursor c2 = db.rawQuery("SELECT * FROM products ORDER BY product_order ASC");
					if (c2 != null) {
						if (c2.moveToFirst()) {
							do {

								String product_id = c2.getString(c2.getColumnIndex("product_id"));
								savePreference(product_id, "0.0");

							} while (c2.moveToNext());
						}
					}*/

                Log.e("PaymmentText", "" + etPayment.getText().toString());


                if (EmptyPaymentValidation()) {

                        if (injectable_product_check().equalsIgnoreCase("0")) {
                            if (TempData.editMemo.equalsIgnoreCase("true"))
                                AlertDialog();
                            else {
                                if (!TotalPrice.getText().toString().equals("0.00")) {

                                    new SaveData().execute();
                                    Log.e("save_btn", "save button");


                                }
                            }

                        } else if (injectable_product_check().equalsIgnoreCase("1") && getPreference("Is_WithinGroup").equalsIgnoreCase("1")) {
                            if (TempData.editMemo.equalsIgnoreCase("true"))
                                AlertDialog();
                            else {
                                if (!TotalPrice.getText().toString().equals("0.00")) {

                                    new SaveData().execute();
                                    Log.e("save_btn1", "save button");

                                }
                            }
                        } else {
                            Toast.makeText(getApplicationContext(), "Not Saleable Product!", Toast.LENGTH_LONG).show();
                        }

                }
            }
        });
        memoTypeSpinner = (Spinner) findViewById(R.id.memoType);
        CashCreditParse();
        memoTypeSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> arg0, View arg1,
                                       int arg2, long arg3) {
                // TODO Auto-generated method stub
                saveMemoType = MemoTypeID.get(arg2);
                if (saveMemoType.equals("0")){
                    etPayment.setEnabled(false);
                } else {
                    etPayment.setEnabled(true);
                }
                Log.e("memoType", "Selected: " + saveMemoType);
            }
            @Override
            public void onNothingSelected(AdapterView<?> arg0) {
                // TODO Auto-generated method stub
            }
        });
    }
    private void CashCreditParse() {
        MemoTypeID.clear();
        MemoTypeName.clear();

        MemoTypeID.add("0");
        MemoTypeName.add("Cash");
        MemoTypeID.add("1");
        MemoTypeName.add("Credit");

        ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(SalesOrderDetailsActivity.this, R.layout.spinner_text, MemoTypeName);
        dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        memoTypeSpinner.setAdapter(dataAdapter);

    }

    @Override
    protected void onRestart() {
        super.onRestart();

    }


    @Override
    protected void onStop() {
        super.onStop();
        //txtBonusExtra.setText("  "); //if  activity change clear bonus item for getting new bonus of different outlet //14/12/2020
    }

    public class SaveData extends AsyncTask<Void, Void, Void> {

        @Override
        protected Void doInBackground(Void... voids) {

            SaveDataToTable();

            return null;
        }
    }

    public class SavePrintData extends AsyncTask<Void, Void, Void> {

        @Override

        protected Void doInBackground(Void... voids) {

            try {
                SavePrintDataToTable();
            } catch (Exception e) {
                e.printStackTrace();
            }

            return null;
        }
    }

    public void SaveDataToTable() {

        orderList = Adapter.getAdapterHashMapList();

        if (checkBPstatus()) {
            return;
        }

        Cursor setzerotoqty = db.rawQuery("SELECT * FROM products ORDER BY product_order ASC");
        if (setzerotoqty != null) {
            if (setzerotoqty.moveToFirst()) {
                do {
                    String product_id = setzerotoqty.getString(setzerotoqty.getColumnIndex("product_id"));
                    savePreference(product_id, "0.0");

                } while (setzerotoqty.moveToNext());
            }
        }

        Log.e("ReturnAdapter ", "ReturnAdapter " + orderList.toString());
        //print
        //OC UPDATE
        int currentMonth = Calendar.getInstance().get(Calendar.MONTH);
		/*if(getPreference("PharmaType").equalsIgnoreCase("1"))
		   db.excQuery("UPDATE so_targets SET achieve_pharma_oc=achieve_pharma_oc+1 WHERE month_id="+currentMonth+" AND territory_id="+getPreference("Territory_Id")+" AND so_id="+getPreference("SO"));
		else
		  db.excQuery("UPDATE so_targets SET achieve_non_pharma_oc=achieve_non_pharma_oc+1 WHERE month_id="+currentMonth+" AND territory_id="+getPreference("Territory_Id")+" AND so_id="+getPreference("SO"));
		*/

        //EC UPDATE
		/*if(orderList.size()>0)
		{
		  if(getPreference("PharmaType").equalsIgnoreCase("1"))
		   db.excQuery("UPDATE so_targets SET achieve_pharma_ec=achieve_pharma_ec+1 WHERE month_id="+currentMonth+" AND territory_id="+getPreference("Territory_Id")+" AND so_id="+getPreference("SO"));
		  else
		   db.excQuery("UPDATE so_targets SET achieve_non_pharma_ec=achieve_non_pharma_ec+1 WHERE month_id="+currentMonth+" AND territory_id="+getPreference("Territory_Id")+" AND so_id="+getPreference("SO"));
		}*/

        double MemoQuantity = 0.0;

        String query = "SELECT product_id, quantity FROM product_boolean_table WHERE outlet_id='" + getPreference("FiscalYearID") + "' AND boolean='true'";
        Cursor c = db.rawQuery(query);
        int count = c.getCount();
        int VanQtyCheckFlag = 1;
        Log.e("QUERY COUNT:", "..............." + count);
        if (c != null) {
            if (c.moveToFirst()) {
                do {

                    String productId = c.getString(0);
                    double Quantity = c.getDouble(1);
                    if (checkAndSetQuantityValidation(Quantity, productId)) {
                        showAssistToast(productId);
                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                SavePrintButton.setEnabled(true);
                                SaveBtn.setEnabled(true);
                            }
                        });

                        return;
                    }

                    Log.e("productId: ", "" + productId);
                    Log.e("Quantity: ", "" + Quantity);
                    Log.e("SalesMemoNo: ", "" + TempData.SalesMemoNo);
                    if (Quantity==0.0){
                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                Toast.makeText(getApplicationContext(), "Product Quantity 0 is not excepted", Toast.LENGTH_SHORT).show();
                                SavePrintButton.setEnabled(true);
                                SaveBtn.setEnabled(true);
                            }
                        });
                        return;
                    }
                    //check cash credit memo type when memo value is not less
                    double dueAmount = 0.0;
                    double memo_value = Double.parseDouble((Double.parseDouble(TotalPrice.getText().toString())+ Double.parseDouble(total_discount.getText().toString().trim()))+"");
                    double paid_amount = (Double.parseDouble(etPayment.getText().toString())+Double.parseDouble(total_discount.getText().toString()));
                    Log.e("payment amount:", etPayment.getText().toString());
                    if (paid_amount == 0.0) {
                        dueAmount = memo_value;
                    } else {
                        dueAmount = memo_value - paid_amount;
                    }
                    if (saveMemoType.equals("1") && dueAmount == 0.0){
                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                Toast.makeText(getApplicationContext(), "You select memo type is credit but not collect any amount!", Toast.LENGTH_SHORT).show();
                                SavePrintButton.setEnabled(true);
                                SaveBtn.setEnabled(true);
                            }
                        });
                        return;

                    }


                    String Memoquery = "SELECT SUM(quantity) FROM memo_details WHERE "+ checkProductType(productId)+"='" + productId + "' and memo_no='" + TempData.SalesMemoNo + "'";
                    Cursor c3 = db.rawQuery(Memoquery);
                    int count3 = c3.getCount();

                    if (c3 != null) {
                        if (c3.moveToFirst()) {
                            do {
                                MemoQuantity = c3.getDouble(0);
                            } while (c3.moveToNext());
                        }
                    }

                    String Vanquery = "SELECT SUM(quantity) as quantity FROM van_stocks WHERE product_id='" + productId + "'";
                    Cursor c2 = db.rawQuery(Vanquery);
                    int count2 = c2.getCount();
                    Log.e("Van QUERY COUNT:", "..............." + count2);
                    if (c2 != null) {
                        if (c2.moveToFirst()) {
                            do {

                                double VanQuantity = c2.getDouble(0);

                                double TotalQTY = VanQuantity + MemoQuantity;

                                Log.e("VanQuantity: ", "" + VanQuantity);
                                Log.e("MemoQuantity: ", "" + MemoQuantity);
                                Log.e("Given Quantity: ", "" + Quantity);
                                Log.e("Total Quantity: ", "" + TotalQTY);

//								if(Quantity>(VanQuantity+MemoQuantity))
                                if (Quantity > TotalQTY) {
                                    // no isert
                                    VanQtyCheckFlag = 0;
                                    SalesOrderDetailsActivity.this.runOnUiThread(new Runnable() {
                                        public void run() {
                                            String product_name = "";
                                            String query1 = "SELECT product_name FROM products WHERE product_id='" + productId + "'";
                                            Cursor c2 = db.rawQuery(query1);
                                            if (c2 != null) {
                                                if (c2.moveToFirst()) {
                                                    do {
                                                        product_name = c2.getString(0);
                                                    } while (c2.moveToNext());
                                                }
                                                c2.close();
                                            }

                                            Toast.makeText(SalesOrderDetailsActivity.this, product_name + " Stock Limit Exceeds", Toast.LENGTH_LONG).show();
                                        }
                                    });
                                }

                            } while (c2.moveToNext());
                        }
                    }


                } while (c.moveToNext());
            }
        }

        if (VanQtyCheckFlag == 1) {
            VanQtyCheckFlag = 1;

            SimpleDateFormat dateFormat = new SimpleDateFormat("MMddHHmmss");
            Calendar cal = Calendar.getInstance();


            final LocationManager manager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);
            if (!manager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        final AlertDialog.Builder builder = new AlertDialog.Builder(SalesOrderDetailsActivity.this);
                        builder.setMessage("You need to enable GPS, do you want to enable it?")
                                .setCancelable(false)
                                .setPositiveButton("Yes", new DialogInterface.OnClickListener() {
                                    public void onClick(final DialogInterface dialog, final int id) {
                                        startActivity(new Intent(android.provider.Settings.ACTION_LOCATION_SOURCE_SETTINGS));
                                        SaveBtn.setEnabled(true);
                                    }
                                })
                                .setNegativeButton("No", new DialogInterface.OnClickListener() {
                                    public void onClick(final DialogInterface dialog, final int id) {
                                        dialog.cancel();
                                    }
                                });
                        final AlertDialog alert = builder.create();
                        alert.show();
                        //buildAlertMessageNoGps();
                    }
                });

            } else {
                if (TempData.editMemo.equalsIgnoreCase("true")) {
                    Log.e("Check_print_memo", TempData.editMemo);
                    Log.e("------------", "----Subroto--------");
                    memoNo = TempData.SalesMemoNo;
                    FromApp = TempData.From_App;
                    for_memo_delete = TempData.for_memo_delete;
                    MemosDate = TempData.MemoDate;
                    MemoDateTime = TempData.MemoDateTime;
                    MemoSyncStatus=TempData.MemoSync;
                    new EditMemoDatabaseHelper().UpdateVan(SalesOrderDetailsActivity.this, memoNo);
                    SalesMemoNO(false);
                    editableAllow = TempData.DayCloseMemoEditable;

                } else {
                    FromApp = "1";
                    for_memo_delete = "0";
                    MemosDate = DatePicker.getText().toString().trim();
                    MemoSyncStatus="0";
                    MemoDateTime = getCurrentDateTime();
                    SalesMemoNO(true);
                    editableAllow = "0";
                }

                Memo();

                Log.e("MEMO", memoNo);

//			   giftID=getPreference("SO")+dateFormat.format(cal.getTime());
                HashMap<String, String> map1 = new HashMap<String, String>();
                map1.put("so_id", getPreference("SO"));
                map1.put("outlet_id", TempData.OutletID);
                map1.put("gift_issue_id", "" + memoNo);
                map1.put("gift_issued_by", getPreference("SO"));
                map1.put("gift_issue_date", MemosDate);
//				map1.put("gift_issue_date", getCurrentDate());
                map1.put("memo_no", memoNo);
                map1.put("isPushed", "0");
                db.InsertTable(map1, "gift_issue");


                Log.e("MEMO", memoNo);
                TempData.SalesMemoNo = memoNo;
                TempData.INVOICE_DETAILS.clear();

                Log.e("SiZED IN SAVE button:", String.valueOf(orderList.size()));

                Bonus = Adapter.getBonusMapList();
                GiftItem = GiftItem;

                int currentMonth1 = Calendar.getInstance().get(Calendar.MONTH);

                Log.e("orderList size", orderList.size() + "");


                for (int i = 0; i < orderList.size(); i++) {
                    Log.e("TAG:", "target");
                    //SO TARGETS
                    double totalAmount = Double.parseDouble(orderList.get(i).get("quantity")) * Double.parseDouble(orderList.get(i).get("general_price"));
                    Log.e("totalAmount", "" + totalAmount);
                    Log.e("PRODUCT_ID(TARGET)", orderList.get(i).get("product_id"));
                    Log.e("SO TARGET query:", "UPDATE sales_targets SET achieve_quantity=achieve_quantity+" + Double.parseDouble(orderList.get(i).get("quantity")) + ", achieve_amount=achieve_amount+" + totalAmount + " WHERE product_id=" + orderList.get(i).get("product_id") + " AND month_id=" + currentMonth1 + " AND territory_id=" + getPreference("Territory_Id") + " AND so_id=" + getPreference("SO"));
//	               db.excQuery("UPDATE sales_targets SET achieve_quantity=achieve_quantity+"+Double.parseDouble(orderList.get(i).get("quantity"))+", achieve_amount=achieve_amount+"+totalAmount+" WHERE product_id="+orderList.get(i).get("product_id")+" AND month_id="+currentMonth1+" AND territory_id="+getPreference("Territory_Id")+" AND so_id="+getPreference("SO"));

                }
                for (int i = 0; i < orderList.size(); i++) {
                    Log.e("vatprice", orderList.get(i).get("vat"));
                    //UpdateStock(orderList.get(i).get("product_id"),orderList.get(i).get("quantity"));
                    UpdateVan(orderList.get(i).get("product_id"), orderList.get(i).get("quantity"));
                    MemoDetails("0",
                            orderList.get(i).get("product_id"),
                            orderList.get(i).get("quantity"),
                            orderList.get(i).get("general_price"),
                            price_idMap.get(orderList.get(i).get("product_id")),
                            orderList.get(i).get("vat"),
                            orderList.get(i).get("combination_id")
                    );
                    InvoiceTemporary(orderList.get(i).get("product_id"), orderList.get(i).get("product_name"), orderList.get(i).get("quantity"), orderList.get(i).get("general_price"), orderList.get(i).get("vat"));
                    //UpdateLastLifting(orderList.get(i).get("product_id"),orderList.get(i).get("product_name"),orderList.get(i).get("quantity"),orderList.get(i).get("general_price"));
                    db.excQuery("UPDATE product_boolean_table SET quantity ='', boolean = 'false' WHERE product_id = " + "'" + orderList.get(i).get("product_id") + "'" + "and so_id=" + "'" + getPreference("SO") + "'" + " and outlet_id=" + "'" + getPreference("FiscalYearID") + "'");

                }

                for (int i = 0; i < Bonus.size(); i++) {
                    //UpdateStock(Bonus.get(i).get("product_id"),Bonus.get(i).get("quantity"));
                    UpdateVan(Bonus.get(i).get("product_id"), Bonus.get(i).get("quantity"));
                    MemoDetails("2", Bonus.get(i).get("product_id"), Bonus.get(i).get("quantity"), "", "", "", "");
                    Log.e("bonus_loop", "bonus loop list");
                }

                for (int i = 0; i < BPSelected_product.size(); i++) {
                    //UpdateStock(Bonus.get(i).get("product_id"),Bonus.get(i).get("quantity"));
                    UpdateVanBP(BPSelected_product.get(i).get("product_id"), BPSelected_product.get(i).get("qty"), BPSelected_product.get(i).get("measurement_unit_id"));

                    MemoDetailsBP("2",
                            BPSelected_product.get(i).get("product_id"),
                            BPSelected_product.get(i).get("qty"),
                            "",
                            "",
                            "",
                            BPSelected_product.get(i).get("measurement_unit_id"),
                            BPSelected_product.get(i).get("policy_id"),
                            BPSelected_product.get(i).get("policy_type"),
                            BPSelected_product.get(i).get("set")
                    );

                    Log.e("bp_bonus_loop", "bonus loop list");

                }

                for (int i = 0; i < GiftItem.size(); i++) {
                    MemoDetails("1", GiftItem.get(i).get("product_id"), GiftItem.get(i).get("quantity"), "", "", "", "");
                    UpdateVan(GiftItem.get(i).get("product_id"), GiftItem.get(i).get("quantity"));
                    db.excQuery("UPDATE product_boolean_table SET quantity ='', boolean = 'false' WHERE product_id = " + "'" + GiftItem.get(i).get("product_id") + "'" + "and so_id=" + "'" + getPreference("SO") + "'" + " and outlet_id=" + "'" + getPreference("FiscalYearID") + "'");
                }
                for (int i = 0; i < SampleItem.size(); i++) {
                    MemoDetails("1", SampleItem.get(i).get("product_id"), SampleItem.get(i).get("quantity"), "", "", "", "");
                    UpdateVan(SampleItem.get(i).get("product_id"), SampleItem.get(i).get("quantity"));
                    db.excQuery("UPDATE product_boolean_table SET quantity ='', boolean = 'false' WHERE product_id = " + "'" + SampleItem.get(i).get("product_id") + "'" + "and so_id=" + "'" + getPreference("SO") + "'" + " and outlet_id=" + "'" + getPreference("FiscalYearID") + "'");
                }


                for (int i = 0; i < TempData.TotalBonusProductList.size(); i++) {
                    UpdateVan(TempData.TotalBonusProductList.get(i).get("product_id"), TempData.TotalBonusProductList.get(i).get("quantity"));
                    MemoDetailsForBonus(TempData.TotalBonusProductList.get(i).get("product_id"), TempData.TotalBonusProductList.get(i).get("quantity"));
                    Log.e("total_bonus_loop", "bonus loop list");

                }


//			db.excQuery("UPDATE memos_draft SET isPushed ='1' WHERE outlet_id='"+getPreference("FiscalYearID")+"'");
                db.deleteRowOFDraft("memos_draft", getPreference("FiscalYearID"));


                TempData.InvoiceTotal =(Double.parseDouble(TotalPrice.getText().toString())+ Double.parseDouble(total_discount.getText().toString().trim()))+"";
                TempData.InvoicePayment = etPayment.getText().toString();
                TempData.InvoiceGrand = CreditTv.getText().toString();
                TempData.TempBonus = txtBonus.getText().toString();
                TempData.TempExtraBonus = txtBonusExtra.getText().toString();
                TempData.TempGift = txtGift.getText().toString();

                Log.e("palash", "palash");
                EntryForCreditCollection();
                writeToFile("smc");

                DeleteBefore40DaysMemos();


                if (TempData.editMemo.equalsIgnoreCase("true")) {
                    TempData.SalesMemoNo = "";
                    TempData.From_App = "";
                    tempClean();
                    TempBonus();
                    TempData.TotalBonusProductList.clear();
                    TempData.BonusChxSelected.clear();
                    TempData.BonusProductQuantity.clear();
                    TempData.TempBonus = "";
                    TempData.TempExtraBonus = "";
                    TempData.editMemo = "";
                    db.deleteRowOFDraft("bonus_items", TempData.OutletID);
                    startActivity(new Intent(SalesOrderDetailsActivity.this, MemoDetails.class));
                    finish();
                } else {
                    tempClean();
                    TempBonus();
                    TempData.TotalBonusProductList.clear();
                    TempData.BonusChxSelected.clear();
                    TempData.BonusProductQuantity.clear();
                    TempData.TempBonus = "";
                    TempData.TempExtraBonus = "";
                    db.deleteRowOFDraft("bonus_items", TempData.OutletID);
                    startActivity(new Intent(SalesOrderDetailsActivity.this, OutletAccountActivity.class));
                    finish();
                }
            }
        }
    }

    private String checkProductType(String productId) {
        Cursor c = db.rawQuery("Select * from products where is_virtual=1 and product_id="+productId);
        c.moveToFirst();
        if (c!=null && c.getCount()>0){
            return "virtual_product_id";
        }else {
            return "product_id";
        }
    }

    private boolean checkBPstatus() {

        for (int i = 0; i < BPSelected_product.size(); i++) {


            if (getStockqty(
                    BPSelected_product.get(i).get("product_id"),
                    BPSelected_product.get(i).get("measurement_unit_id"),
                    BPSelected_product.get(i).get("policy_id")
            ) < Double.parseDouble(ConvertToDispencer(
                    BPSelected_product.get(i).get("product_id"),
                    BPSelected_product.get(i).get("qty"),
                    BPSelected_product.get(i).get("measurement_unit_id")))
            ) {
                final int finalI = i;
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        SavePrintButton.setEnabled(true);
                        SaveBtn.setEnabled(true);
                        Toast.makeText(SalesOrderDetailsActivity.this, BPSelected_product.get(finalI).get("item") + " Stock is not avilable change In BP", Toast.LENGTH_LONG).show();
                    }
                });

                return true;

            }

	       /* else {
	        	return false;
			}*/
        }

        return false;
    }

    private Double getStockqty(String product_id, String mesurement_unit_id, String policy_id) {
        Double stockQty = 0.00;

        String stockQtyquey = "SELECT SUM(quantity) as quantity FROM  van_stocks WHERE product_id='" + product_id + "'";
        Log.e("STOCK_QUERY:", stockQtyquey);
        Cursor cursor1 = db.rawQuery(stockQtyquey, "Bonus_product_Policy7");
        if (cursor1 != null) {
            if (cursor1.moveToFirst()) {

                stockQty =  cursor1.getDouble(0) - Double.parseDouble(getPreference(product_id));


                Log.e("resultofminus",stockQty+"  "+roundTwoDecimals(stockQty));


               // Log.e("minus",df.format(10.12-10)+"");
                try {

                    stockQty = stockQty + Float.parseFloat(getmemoqty(product_id)+"");
                    stockQty= Double.parseDouble(roundTwoDecimals(stockQty));

                } catch (Exception e) {
                    e.printStackTrace();
                }

                Log.e("BPStockChk",
                        "product_id :" + product_id + " " +
                                "StockQty :" + cursor1.getDouble(0) + " " +
                                "cartQty :" + Double.parseDouble(getPreference(product_id)) + " " +
                                "DiffQty :" + stockQty + " " +
                                "MemoQty :" + getmemoqty(product_id) + " "
                );
            }
        }
        cursor1.close();
        Log.e("chheck1233", stockQty + " " + product_id);
        stockQty = Double.parseDouble(ParentActivity.SpecialroundTwoDecimals(stockQty + ""));
        return Double.parseDouble(stockQty+"");
    }

    private Double getvanqtyafteredit(String product_id) {

        Cursor cursor = db.rawQuery("select quantity from memo_details where memo_no='" + TempData.SalesMemoNo + "' and product_id ='" + product_id + "' and is_bonus='0' and product_type='" + 0 + "'", "getmemoqty");
        cursor.moveToFirst();
        if (cursor != null && cursor.getCount() > 0) {
            Log.e("check555", cursor.getDouble(0) + " " + Double.parseDouble(getPreference(product_id)) + " ");
            return cursor.getDouble(0) - Double.parseDouble(getPreference(product_id));
        }
        return 0.00;

    }


    private double getmemoqty(String bonus_product_id) {
        Double Qty = 0.0;
        try {
            Cursor memo_product = db.rawQuery("select quantity,unit_id from memo_details where memo_no='" + TempData.SalesMemoNo + "' and "+ checkProductType(bonus_product_id)+" ='" + bonus_product_id + "'", "getmemoqty");

            if (memo_product != null && memo_product.getCount() > 0) {
                if (memo_product.moveToFirst()) {
                    do {
                        if (
                                memo_product.getString(1) == null
                                        || memo_product.getString(1).equalsIgnoreCase("null")
                                        || memo_product.getString(1).equalsIgnoreCase("0")
                                        || memo_product.getString(1).equalsIgnoreCase("")
                        ) {
                            Qty += Double.parseDouble(memo_product.getString(0));
                        } else
                            Qty += Double.parseDouble(ConvertToDispencer(bonus_product_id, memo_product.getString(0), memo_product.getString(1)));
                    } while (memo_product.moveToNext());
                }
                memo_product.close();
            }
            memo_product.close();
        } catch (Exception e) {
            e.printStackTrace();
        }

        return Qty;
    }

    private double getmemoqty(String bonus_product_id, String policy_id) {

        Cursor cursor = db.rawQuery("select quantity from memo_details where memo_no='" + TempData.SalesMemoNo + "' and product_id ='" + bonus_product_id + "' and policy_id ='" + policy_id + "' and is_bonus='3'", "getmemoqty");
        cursor.moveToFirst();
        if (cursor != null && cursor.getCount() > 0) {

            return cursor.getDouble(0);
        }
        cursor.close();
        return 0.0;
    }

    public void DaftPrintDataToTable() {

        orderList = Adapter.getAdapterHashMapList();

        TempData.INVOICE_DETAILS_DRAFT_PRINT.clear();

        Log.e("SiZED IN SAVE button:", String.valueOf(orderList.size()));

        Bonus = Adapter.getBonusMapList();
        GiftItem = GiftItem;

        Log.e("orderList size", orderList.size() + "");

        for (int i = 0; i < orderList.size(); i++) {
            InvoiceTemporaryDaftPrint(orderList.get(i).get("product_id"), orderList.get(i).get("product_name"), orderList.get(i).get("quantity"), orderList.get(i).get("general_price"), orderList.get(i).get("vat"));
        }

        TempData.InvoiceTotal = (Double.parseDouble(TotalPrice.getText().toString())+ Double.parseDouble(total_discount.getText().toString().trim()))+"";
        TempData.InvoicePayment = etPayment.getText().toString();
        TempData.InvoiceGrand = CreditTv.getText().toString();
        TempData.TempBonus = txtBonus.getText().toString();
        TempData.TempExtraBonus = txtBonusExtra.getText().toString();
        TempData.TempGift = txtGift.getText().toString();

        TempBonus();
        TempData.TotalBonusProductList.clear();
        TempData.BonusChxSelected.clear();
        TempData.BonusProductQuantity.clear();

        Toast.makeText(getApplicationContext(), "Successfully draft!", Toast.LENGTH_LONG).show();

        Intent idn = new Intent(SalesOrderDetailsActivity.this, PrintDaftMemoActivity.class);
        idn.putExtra("Date", DateFormatedConverter(getCurrentDate()));
//		idn.putExtra("Date",  MemosDate);
        startActivity(idn);
        finish();


    }

    public void SavePrintDataToTable() {

        orderList = Adapter.getAdapterHashMapList();
        if (checkBPstatus()) {
            return;
        }

        Cursor setzerotoqty = db.rawQuery("SELECT * FROM products ORDER BY product_order ASC");
        if (setzerotoqty != null) {
            if (setzerotoqty.moveToFirst()) {
                do {

                    String product_id = setzerotoqty.getString(setzerotoqty.getColumnIndex("product_id"));
                    savePreference(product_id, "0.0");

                } while (setzerotoqty.moveToNext());
            }
        }
        //OC UPDATE
        int currentMonth = Calendar.getInstance().get(Calendar.MONTH);
		/*if(getPreference("PharmaType").equalsIgnoreCase("1"))
			db.excQuery("UPDATE so_targets SET achieve_pharma_oc=achieve_pharma_oc+1 WHERE month_id="+currentMonth+" AND territory_id="+getPreference("Territory_Id")+" AND so_id="+getPreference("SO"));
		else
			db.excQuery("UPDATE so_targets SET achieve_non_pharma_oc=achieve_non_pharma_oc+1 WHERE month_id="+currentMonth+" AND territory_id="+getPreference("Territory_Id")+" AND so_id="+getPreference("SO"));
		*/

        //EC UPDATE
		/*if(orderList.size()>0)
		{
			if(getPreference("PharmaType").equalsIgnoreCase("1"))
				db.excQuery("UPDATE so_targets SET achieve_pharma_ec=achieve_pharma_ec+1 WHERE month_id="+currentMonth+" AND territory_id="+getPreference("Territory_Id")+" AND so_id="+getPreference("SO"));
			else
				db.excQuery("UPDATE so_targets SET achieve_non_pharma_ec=achieve_non_pharma_ec+1 WHERE month_id="+currentMonth+" AND territory_id="+getPreference("Territory_Id")+" AND so_id="+getPreference("SO"));
		}*/
        double MemoQuantity = 0.0;
        String query = "SELECT product_id, quantity FROM product_boolean_table WHERE outlet_id='" + getPreference("FiscalYearID") + "' AND boolean='true'";
        Cursor c = db.rawQuery(query);
        int count = c.getCount();
        int VanQtyCheckFlag = 1;
        Log.e("QUERY COUNT:", "..............." + count);
        if (c != null) {
            if (c.moveToFirst()) {
                do {

                    String productId = c.getString(0);
                    double Quantity = c.getDouble(1);
                    if (checkAndSetQuantityValidation(Quantity, productId)) {
                        showAssistToast(productId);
                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                SavePrintButton.setEnabled(true);
                                SaveBtn.setEnabled(true);
                            }
                        });

                        return;
                    }

                    Log.e("productId: ", "" + productId);
                    Log.e("Quantity : ", "" + Quantity);

                    if (Quantity==0.0){
                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                Toast.makeText(getApplicationContext(), "Product Quantity 0 is not excepted", Toast.LENGTH_SHORT).show();
                                SavePrintButton.setEnabled(true);
                                SaveBtn.setEnabled(true);
                            }
                        });
                        return;
                    }
                    //check cash credit memo type when memo value is not less
                    double dueAmount = 0.0;
                    double memo_value = Double.parseDouble((Double.parseDouble(TotalPrice.getText().toString())+ Double.parseDouble(total_discount.getText().toString().trim()))+"");
                    double paid_amount = (Double.parseDouble(etPayment.getText().toString())+Double.parseDouble(total_discount.getText().toString()));
                    Log.e("payment amount:", etPayment.getText().toString());
                    if (paid_amount == 0.0) {
                        dueAmount = memo_value;
                    } else {
                        dueAmount = memo_value - paid_amount;
                    }
                    if (saveMemoType.equals("1") && dueAmount == 0.0){
                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                Toast.makeText(getApplicationContext(), "You select memo type is credit but not collect any amount!", Toast.LENGTH_SHORT).show();
                                SavePrintButton.setEnabled(true);
                                SaveBtn.setEnabled(true);
                            }
                        });
                        return;

                    }
                    Log.e("SalesMemoNo : ", "" + TempData.SalesMemoNo);

                    Log.e("memo_query", "SELECT SUM(quantity) FROM memo_details WHERE "+ checkProductType(productId)+"='" + productId + "' and memo_no='" + TempData.SalesMemoNo + "'");

                    String Memoquery = "SELECT SUM(quantity) FROM memo_details WHERE "+ checkProductType(productId)+"='" + productId + "' and memo_no='" + TempData.SalesMemoNo + "'";
                    Cursor c3 = db.rawQuery(Memoquery);
                    int count3 = c3.getCount();

                    if (c3 != null) {

                        if (c3.moveToFirst()) {
                            do {

                                MemoQuantity = c3.getDouble(0);


                            } while (c3.moveToNext());
                        }
                    }

                    String Vanquery = "SELECT SUM(quantity) as quantity FROM van_stocks WHERE product_id='" + productId + "'";
                    Cursor c2 = db.rawQuery(Vanquery);
                    int count2 = c2.getCount();
                    Log.e("Van QUERY COUNT:", "..............." + count2);
                    if (c2 != null) {
                        if (c2.moveToFirst()) {
                            do {

                                double VanQuantity = c2.getDouble(0);
                                Log.e("VanQuantity: ", "" + VanQuantity);
                                Log.e("Quantity : ", "" + Quantity);
                                if (Quantity > (VanQuantity + MemoQuantity)) {
                                    // no isert
                                    VanQtyCheckFlag = 0;
                                    SalesOrderDetailsActivity.this.runOnUiThread(new Runnable() {
                                        public void run() {
                                            String product_name = "";
                                            String query1 = "SELECT product_name FROM products WHERE product_id='" + productId + "'";
                                            Cursor c2 = db.rawQuery(query1);
                                            if (c2 != null) {
                                                if (c2.moveToFirst()) {
                                                    do {
                                                        product_name = c2.getString(0);
                                                    } while (c2.moveToNext());
                                                }
                                                c2.close();
                                            }
                                            Toast.makeText(SalesOrderDetailsActivity.this, product_name + " Stock Limit Exceeds", Toast.LENGTH_LONG).show();
                                        }
                                    });
                                    //Toast.makeText(SalesOrderDetailsActivity.this, "Stock Limit exceeds", Toast.LENGTH_LONG).show();
                                }

                            } while (c2.moveToNext());
                        }
                    }


                } while (c.moveToNext());
            }
        }

        if (VanQtyCheckFlag == 1) {
            VanQtyCheckFlag = 1;
            SimpleDateFormat dateFormat = new SimpleDateFormat("MMddHHmmss");
            Calendar cal = Calendar.getInstance();

            final LocationManager manager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);
            if (!manager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        final AlertDialog.Builder builder = new AlertDialog.Builder(SalesOrderDetailsActivity.this);
                        builder.setMessage("You need to enable GPS, do you want to enable it?")
                                .setCancelable(false)
                                .setPositiveButton("Yes", new DialogInterface.OnClickListener() {
                                    public void onClick(final DialogInterface dialog, final int id) {
                                        startActivity(new Intent(android.provider.Settings.ACTION_LOCATION_SOURCE_SETTINGS));
                                        SavePrintButton.setEnabled(true);
                                    }
                                })
                                .setNegativeButton("No", new DialogInterface.OnClickListener() {
                                    public void onClick(final DialogInterface dialog, final int id) {
                                        dialog.cancel();
                                    }
                                });
                        final AlertDialog alert = builder.create();
                        alert.show();
                        //buildAlertMessageNoGps();
                    }
                });
            } else {
                if (TempData.editMemo.equalsIgnoreCase("true")) {
                    memoNo = TempData.SalesMemoNo;
                    FromApp = TempData.From_App;
                    for_memo_delete = TempData.for_memo_delete;
                    //for_memo_delete="1";
                    MemosDate = TempData.MemoDate;
                    MemoDateTime = TempData.MemoDateTime;
                    MemoSyncStatus = TempData.MemoSync;

                    new EditMemoDatabaseHelper().UpdateVan(SalesOrderDetailsActivity.this, memoNo);
                    SalesMemoNO(false);
                    editableAllow = TempData.DayCloseMemoEditable;
                } else {
                    FromApp = "1";
                    for_memo_delete = "0";
                    MemosDate = DatePicker.getText().toString().trim();
                    MemoDateTime = getCurrentDateTime();
                    MemoSyncStatus = "0";
                    SalesMemoNO(true);
                    editableAllow = "0";
                }

                Memo();

                Log.e("MEMO", memoNo);

//			   giftID=getPreference("SO")+dateFormat.format(cal.getTime());
                HashMap<String, String> map1 = new HashMap<String, String>();
                map1.put("so_id", getPreference("SO"));
                map1.put("outlet_id", TempData.OutletID);
                map1.put("gift_issue_id", "" + memoNo);
                map1.put("gift_issued_by", getPreference("SO"));
//				map1.put("gift_issue_date", getCurrentDate());
                map1.put("gift_issue_date", MemosDate);
                map1.put("memo_no", memoNo);
                map1.put("isPushed", "0");
                db.InsertTable(map1, "gift_issue");


                Log.e("MEMO", memoNo);
                TempData.SalesMemoNo = memoNo;
                TempData.INVOICE_DETAILS.clear();

                Log.e("SiZED IN SAVE button:", String.valueOf(orderList.size()));

                Bonus = Adapter.getBonusMapList();
                GiftItem = GiftItem;

                int currentMonth1 = Calendar.getInstance().get(Calendar.MONTH);

                Log.e("orderList size", orderList.size() + "");

                for (int i = 0; i < orderList.size(); i++) {
                    Log.e("TAG:", "target");
                    //SO TARGETS
                    double totalAmount = Double.parseDouble(orderList.get(i).get("quantity")) * Double.parseDouble(orderList.get(i).get("general_price"));
                    Log.e("totalAmount", "" + totalAmount);
                    Log.e("PRODUCT_ID(TARGET)", orderList.get(i).get("product_id"));
                    Log.e("SO TARGET query:", "UPDATE sales_targets SET achieve_quantity=achieve_quantity+" + Double.parseDouble(orderList.get(i).get("quantity")) + ", achieve_amount=achieve_amount+" + totalAmount + " WHERE product_id=" + orderList.get(i).get("product_id") + " AND month_id=" + currentMonth1 + " AND territory_id=" + getPreference("Territory_Id") + " AND so_id=" + getPreference("SO"));
//					db.excQuery("UPDATE sales_targets SET achieve_quantity=achieve_quantity+"+Double.parseDouble(orderList.get(i).get("quantity"))+", achieve_amount=achieve_amount+"+totalAmount+" WHERE product_id="+orderList.get(i).get("product_id")+" AND month_id="+currentMonth1+" AND territory_id="+getPreference("Territory_Id")+" AND so_id="+getPreference("SO"));

                }
                for (int i = 0; i < orderList.size(); i++) {
                    Log.e("vat", orderList.get(i).get("vat"));
                    //UpdateStock(orderList.get(i).get("product_id"),orderList.get(i).get("quantity"));
                    UpdateVan(orderList.get(i).get("product_id"), orderList.get(i).get("quantity"));
                    MemoDetails("0", orderList.get(i).get("product_id"), orderList.get(i).get("quantity"), orderList.get(i).get("general_price"), "", orderList.get(i).get("vat"), "");
                    InvoiceTemporary(orderList.get(i).get("product_id"), orderList.get(i).get("product_name"), orderList.get(i).get("quantity"), orderList.get(i).get("general_price"), orderList.get(i).get("vat"));
                    //UpdateLastLifting(orderList.get(i).get("product_id"),orderList.get(i).get("product_name"),orderList.get(i).get("quantity"),orderList.get(i).get("general_price"));
                    db.excQuery("UPDATE product_boolean_table SET quantity ='', boolean = 'false' WHERE product_id = " + "'" + orderList.get(i).get("product_id") + "'" + "and so_id=" + "'" + getPreference("SO") + "'" + " and outlet_id=" + "'" + getPreference("FiscalYearID") + "'");

                }

                for (int i = 0; i < Bonus.size(); i++) {
                    //UpdateStock(Bonus.get(i).get("product_id"),Bonus.get(i).get("quantity"));
                    UpdateVan(Bonus.get(i).get("product_id"), Bonus.get(i).get("quantity"));
                    MemoDetails("2", Bonus.get(i).get("product_id"), Bonus.get(i).get("quantity"), "", "", "", "");
                }

                TempData.BonusArrayList.clear();
                for (int i = 0; i < BPSelected_product.size(); i++) {
                    //UpdateStock(Bonus.get(i).get("product_id"),Bonus.get(i).get("quantity"));
                    UpdateVanBP(BPSelected_product.get(i).get("product_id"), BPSelected_product.get(i).get("qty"), BPSelected_product.get(i).get("measurement_unit_id"));
                    MemoDetailsBP("2",
                            BPSelected_product.get(i).get("product_id"),
                            BPSelected_product.get(i).get("qty"),
                            "", "",
                            "",
                            BPSelected_product.get(i).get("measurement_unit_id"),
                            BPSelected_product.get(i).get("policy_id"),
                            BPSelected_product.get(i).get("policy_type"),
                            BPSelected_product.get(i).get("set")
                    );

                    HashMap<String, String> map = new HashMap<String, String>();
                    map.put("product_id", BPSelected_product.get(i).get("product_id"));
                    map.put("product_name", product_name);
                    map.put("quantity",  BPSelected_product.get(i).get("qty"));
                    map.put("Unit_id",BPSelected_product.get(i).get("measurement_unit_id"));
                    TempData.BonusArrayList.add(map);
                }

                for (int i = 0; i < GiftItem.size(); i++) {
                    MemoDetails("1", GiftItem.get(i).get("product_id"), GiftItem.get(i).get("quantity"), "", "", "", "");
                    UpdateVan(GiftItem.get(i).get("product_id"), GiftItem.get(i).get("quantity"));
                    db.excQuery("UPDATE product_boolean_table SET quantity ='', boolean = 'false' WHERE product_id = " + "'" + GiftItem.get(i).get("product_id") + "'" + "and so_id=" + "'" + getPreference("SO") + "'" + " and outlet_id=" + "'" + getPreference("FiscalYearID") + "'");
                }
                for (int i = 0; i < SampleItem.size(); i++) {
                    MemoDetails("1", SampleItem.get(i).get("product_id"), SampleItem.get(i).get("quantity"), "", "", "", "");
                    UpdateVan(SampleItem.get(i).get("product_id"), SampleItem.get(i).get("quantity"));
                    db.excQuery("UPDATE product_boolean_table SET quantity ='', boolean = 'false' WHERE product_id = " + "'" + SampleItem.get(i).get("product_id") + "'" + "and so_id=" + "'" + getPreference("SO") + "'" + " and outlet_id=" + "'" + getPreference("FiscalYearID") + "'");
                }

                for (int i = 0; i < TempData.TotalBonusProductList.size(); i++) {
                    UpdateVan(TempData.TotalBonusProductList.get(i).get("product_id"), TempData.TotalBonusProductList.get(i).get("quantity"));
                    MemoDetailsForBonus(TempData.TotalBonusProductList.get(i).get("product_id"), TempData.TotalBonusProductList.get(i).get("quantity"));
                }

//				db.excQuery("UPDATE memos_draft SET isPushed ='1' WHERE outlet_id='"+getPreference("FiscalYearID")+"'");
                db.deleteRowOFDraft("memos_draft", getPreference("FiscalYearID"));

                if (!TotalPrice.getText().toString().isEmpty())
                    TempData.InvoiceTotal = (Double.parseDouble(TotalPrice.getText().toString())+ Double.parseDouble(total_discount.getText().toString().trim()))+"";
                TempData.InvoicePayment = etPayment.getText().toString();
                TempData.InvoiceGrand = CreditTv.getText().toString();
                TempData.TempBonus = txtBonus.getText().toString();
                TempData.TempExtraBonus = txtBonusExtra.getText().toString();
                TempData.TempGift = txtGift.getText().toString();

                //Log.e("palash", "palash");
                EntryForCreditCollection();
                writeToFile("smc");

				/*TempData.SalesMemoNo="";
				TempData.From_App="";*/

                DeleteBefore40DaysMemos();

                tempClean();
                TempBonus();
                TempData.TotalBonusProductList.clear();
                TempData.BonusChxSelected.clear();
                TempData.BonusProductQuantity.clear();

                db.deleteRowOFDraft("bonus_items", TempData.OutletID);
                getOutletCategory_name();
                TempData.MemoDate = date;
                Log.e("datesalesorder",TempData.MemoDate);
                Bonus();
                Gift();
                Intent idn = new Intent(SalesOrderDetailsActivity.this, PrintActivity1.class);


                idn.putExtra("total_price", (Double.parseDouble(TotalPrice.getText().toString())+ Double.parseDouble(total_discount.getText().toString().trim()))+""); // send total price to print activity
                idn.putExtra("received_amt", etPayment.getText().toString()); // send total price to print activity
                idn.putExtra("flag", TempData.Flag);

                if (TempData.editMemo.equalsIgnoreCase("true")) idn.putExtra("From", "MemoDetails");
                else {
                    idn.putExtra("From", "SalesOrderDetails");
                }
                //MemoDetails.discount_info = ((TextView) findViewById(R.id.discount_details)).getText().toString().trim();
                MemoDetails.discount_info_display_product = SalesOrderDetailsAdaper1.DiscounttextForPrint;
                TempData.txtBonusPolicy = ((TextView) findViewById(R.id.txtBonusPolicy)).getText().toString().trim();
                startActivity(idn);

                finish();

            }
        }
    }

    private String getSaleQty(String product_id){
        String qty = "0.00";
        for (int i = 0; i < orderList.size(); i++) {
            if (orderList.get(i).get("product_id").equalsIgnoreCase(product_id)){
                return orderList.get(i).get("quantity");
            }
        }
        return qty;
    }
    private void Gift() {
        // TODO Auto-generated method stub
        ArrayList<HashMap<String, String>> giftList = new ArrayList<HashMap<String, String>>();

        String memoGIFTQuery = "SELECT product_id, quantity,virtual_product_id,Unit_id FROM memo_details WHERE memo_no='" + memoNo + "' AND product_type='1'";
        Log.e("memoGIFTQuery", memoGIFTQuery);
        Cursor cursor = db.rawQuery(memoGIFTQuery);
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                String product_name = "";
                do {
                    String product_name1;
                    if(Integer.parseInt(cursor.getString(2))>0 ){
                        product_name1 = MemoDetails.getProductNameForPrint(cursor.getString(2));
                    }else{
                        product_name1 = MemoDetails.getProductNameForPrint(cursor.getString(0));
                    }
                    Log.e("product_id: ", cursor.getString(0));
                    Log.e("quantity: ", cursor.getString(1));

                    Log.e("memoGIFTQuery products", "SELECT product_name From products WHERE product_id='" + cursor.getString(0) + "'");

                    Cursor c1 = db.rawQuery("SELECT product_name From products WHERE product_id='" + cursor.getString(0) + "'");

                    if (c1 != null) {
                        if (c1.moveToFirst()) {
                            do {
                                product_name = c1.getString(0);

                                Log.e("product_name: ", product_name);
                            } while (c1.moveToNext());
                        }

                    }
                    String Unit_name = getUnitname(cursor.getString(3));
                    HashMap<String, String> map = new HashMap<String, String>();
                    map.put("product_id", swapProductID(cursor.getString(0),cursor.getString(2)));
                    map.put("product_name", MemoDetails.getProductName(cursor.getString(0)));
                    map.put("product_display_name", product_name1);
                    map.put("quantity", cursor.getString(1));
                    map.put("unit_id", cursor.getString(3));
                    map.put("unit_title", Unit_name);
                    HashMap<String,String> vatprice = getProductPrice(map.get("product_id"));
                    map.put("vat", vatprice.get("vat"));
                    map.put("price", vatprice.get("price"));
                    giftList.add(map);
                } while (cursor.moveToNext());
            }
        }

        Log.e("giftList : ", giftList.toString());

        String gift = "";
        for (int i = 0; i < giftList.size(); i++) {
            HashMap<String, String> map = giftList.get(i);
            gift = gift + map.get("product_name") + "(" + map.get("quantity") + ")";
            if (i != giftList.size() - 1)
                gift = gift + ", ";

            Log.e("gift: ", gift);
        }

        TempData.GiftArrayList = giftList;
    }
    private void Bonus() {
        Log.e("T1", TempData.TempBonus + "no data");
        TempData.TempBonus = "";
        Log.e("T2", TempData.TempBonus + "no data");

        // TODO Auto-generated method stub
        ArrayList<HashMap<String, String>> bonusList = new ArrayList<HashMap<String, String>>();

        String memoQuery = "SELECT product_id, quantity,Unit_id ,virtual_product_id FROM memo_details WHERE memo_no='" + memoNo + "' AND product_type='2'";
        Log.e("memoQuery", memoQuery);
        Cursor cursor = db.rawQuery(memoQuery);
        Log.e("memoQueryCount", String.valueOf(cursor.getCount()));
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                String product_name = "";
                do {
                    String product_name1;
                    if(Integer.parseInt(cursor.getString(3))>0 ){
                        product_name1 = MemoDetails.getProductNameForPrint(cursor.getString(3));
                    }else{
                        product_name1 = MemoDetails.getProductNameForPrint(cursor.getString(0));
                    }
                    Cursor c1 = db.rawQuery("SELECT product_name From products WHERE product_id='" + cursor.getString(0) + "'");
                    if (c1 != null) {
                        if (c1.moveToFirst()) {
                            do {
                                product_name = c1.getString(0);
                            } while (c1.moveToNext());
                        }
                    }

                    HashMap<String, String> map = new HashMap<String, String>();
                    map.put("product_id", swapProductID(cursor.getString(0),cursor.getString(3)));
                    map.put("product_name", MemoDetails.getProductName(cursor.getString(0)));
                    map.put("product_display_name", product_name1);
                    map.put("quantity", cursor.getString(1));
                    map.put("Unit_id", cursor.getString(2));
                    bonusList.add(map);
                } while (cursor.moveToNext());
            }
        }

        String bonus = "";
        String bonus1 = "";
        TempData.BonusShowList.clear();

        for (int i = 0; i < bonusList.size(); i++) {

            HashMap<String, String> map = bonusList.get(i);
            String Unit_name = getUnitname(map.get("Unit_id"));
            bonus = bonus + map.get("product_name") + "(" + map.get("quantity") + "" + Unit_name + ")";
            Log.e("horecabonus", bonus);


            HashMap<String, String> product_map = new HashMap<String, String>();

            product_map.put("bonus_name", map.get("product_name"));
            product_map.put("product_display_name", map.get("product_display_name"));
            product_map.put("product_name", map.get("product_name"));
            product_map.put("product_id", map.get("product_id"));
            product_map.put("unit_id", map.get("Unit_id"));
            product_map.put("unit_title", Unit_name);
            HashMap<String,String> vatprice = getProductPrice(map.get("product_id"));
            product_map.put("quantity", map.get("quantity"));
            product_map.put("vat", vatprice.get("vat"));
            product_map.put("price", vatprice.get("price"));

            //BonusItemList.add(product_map);
            TempData.BonusShowList.add(product_map);

            if (i != bonusList.size() - 1)
                bonus = bonus + ", ";
        }

        if (bonus.length() > 0) {

            if (TempData.OutletName.equalsIgnoreCase("HoReCa")) {

                /*String tembonus="";
                for (int i = 0; i < bonusList.size(); i++) {
                    tembonus= TempData.OpenBonusSave.trim()+ ", "+ TempData.ProductBonusSave;
                    ArrayList<String> bonusArrayList = new ArrayList<String>();
                    bonusArrayList.add(tembonus);
                }
                txtBonus.setText(tembonus);
                bonus=TempData.OpenBonusSave.trim()+ ", "+ TempData.ProductBonusSave;*/

                TempData.TempBonus = "";
               // txtBonus.setText(bonus);
                TempData.TempBonus = bonus;
                Log.e("Horeca", "Horeca Data");

            } else {
                TempData.TempBonus = "";
                //txtBonus.setText(bonus);
                TempData.TempBonus = bonus;
                Log.e("Others", "All Data");
            }

        } else {

           // LinearLayout llBonus = (LinearLayout) findViewById(R.id.llBonus);
          //  llBonus.setVisibility(View.GONE);
        }

        //txtBonus.setText("Nill");
        TempData.BonusArrayList = bonusList;

        Log.e("T", TempData.TempBonus + "no data");
    }


    private HashMap<String,String> getProductPrice(String productId) {

        Double price = 0.00;
        String vat = "0.00";

        HashMap<String,String> map  = new HashMap<>();
        Cursor c =db.rawQuery("select price,vat from "+DatabaseHandler.TABLE_NCP_PRICE_AND_VAT+" where product_id='"+productId+"'");

        Log.e("Price_Query","select price,vat from "+DatabaseHandler.TABLE_NCP_PRICE_AND_VAT+" where product_id='"+productId+"'");

        c.moveToFirst();

        if (c!=null && c.getCount()>0){
            Log.e("Price_Query",price+""+(c.getString(0)!=null));
            if (!c.getString(0).equalsIgnoreCase("null"))
                price=c.getDouble(0);
            if (!c.getString(1).equalsIgnoreCase("null"))
                vat=c.getString(1);
        }
        Log.e("Price_Query",price+"");

        map.put("price",price.toString());
        map.put("vat",vat);
        return map;
    }

    private String getUnitname(String unit_id) {

        if (unit_id == null) {
            return "";
        }
        Cursor c = db.rawQuery("select unit_name from unit where unit_id='" + unit_id + "'");
        c.moveToFirst();
        if (c.getCount() > 0) {
            return " " + c.getString(0);
        }
        return "";
    }

    public static String swapProductID(String product_id, String virtual_product_id) {

        Log.e("swapProductID",   product_id+" "+ virtual_product_id);
        if (virtual_product_id!=null && !virtual_product_id.equalsIgnoreCase("0") && !virtual_product_id.equalsIgnoreCase("") && !virtual_product_id.equalsIgnoreCase("null")){
            return virtual_product_id;
        }else {
            return product_id;
        }

    }
    public boolean EmptyPaymentValidation() {
        if (etPayment.getText().toString().equalsIgnoreCase("") || etPayment.getText().toString().equalsIgnoreCase(".")) {
            Toast.makeText(getApplicationContext(), "Enter into payment field!", Toast.LENGTH_LONG).show();
            return false;
        } else if (TempData.MarketID.equalsIgnoreCase("") || TempData.MarketID.equalsIgnoreCase
                ("null")) {
            Toast.makeText(getApplicationContext(), "No Found Market!", Toast.LENGTH_LONG).show();
            return false;
        } else if (TempData.OutletID.equalsIgnoreCase("") || TempData.OutletID.equalsIgnoreCase
                ("null")) {
            Toast.makeText(getApplicationContext(), "No Found Outlet", Toast.LENGTH_LONG).show();
            return false;
        }
        return true;
    }

    public boolean CheckValidation() {
        Log.e("INSTRITUTE-ID", "..........." + TempData.InstituteID);

        if (!TempData.InstituteID.equalsIgnoreCase("0")) {
            if (etPayment.getText().toString().equalsIgnoreCase("0.0"))
                return true;
            else {
                double total = Double.parseDouble(TotalPrice.getText().toString());
                double payment = Double.parseDouble(etPayment.getText().toString());
                if (payment < total) {
                    Toast.makeText(getApplicationContext(), "Partial payment not allowed!", Toast.LENGTH_LONG).show();
                    return false;
                }
            }
        } else {
            double total = Double.parseDouble(TotalPrice.getText().toString());
            double payment = Double.parseDouble(etPayment.getText().toString());
            if (payment < total) {
                Toast.makeText(getApplicationContext(), "Partial payment not allowed!", Toast.LENGTH_LONG).show();
                return false;
            }
        }

        return true;

    }


    public void UpdateLastLifting(String product_id, String product_name, String quantity, String amount) {
        //........................last lifting...........................
        ArrayList<String> lastLifting = new ArrayList<String>();
        lastLifting.add("lastlifting");
        lastLifting.add(MemosDate);
        lastLifting.add(getPreference("SO"));
        lastLifting.add(TempData.OutletID);

        String query = "SELECT unit FROM mini_stock_store_table WHERE products_id=" + product_id + " LIMIT 1";
        Cursor c1 = db.rawQuery(query);
        String unit = "";
        if (c1 != null) {
            if (c1.moveToFirst()) {
                do {
                    unit = c1.getString(0);
                } while (c1.moveToNext());
            }
        }
        lastLifting.add(product_name);
        lastLifting.add(quantity);
        lastLifting.add(amount);
        //lastLifting.add(unit);
        lastLifting.add(memoNo);
        InsertTable(lastLifting);

    }

    public void EntryForCreditCollection() {
        if (TempData.editMemo.equalsIgnoreCase("true")) {
            memoNo = TempData.SalesMemoNo;
            db.excQuery("DELETE FROM credit_collections WHERE memo_no='" + TempData.SalesMemoNo + "'");
        }

        double dueAmount = 0.0;

        double memo_value = Double.parseDouble((Double.parseDouble(TotalPrice.getText().toString())+ Double.parseDouble(total_discount.getText().toString().trim()))+"");
        double paid_amount = (Double.parseDouble(etPayment.getText().toString())+Double.parseDouble(total_discount.getText().toString()));

        Log.e("payment amount:", etPayment.getText().toString());


        if (paid_amount == 0.0) {
            dueAmount = memo_value;
        } else {
            dueAmount = memo_value - paid_amount;
        }
        if (dueAmount > 0.0)
        //if(etPayment.getText().toString().equalsIgnoreCase("0"))
        {

            HashMap<String, String> map = new HashMap<String, String>();
            map.put("outlet_id", TempData.OutletID);
//		map.put("date",getCurrentDate() );
            map.put("date", MemosDate);
            map.put("memo_no", memoNo);
            map.put("memo_value", memo_value+"");
//		map.put("collect_date", getCurrentDate());
            map.put("collect_date", MemosDate);
            map.put("inst_type", "1");
            map.put("due_amount", String.valueOf(dueAmount));
            map.put("paid_amount", paid_amount+"");
            map.put("isPushed", "0");
            db.InsertTable(map, "credit_collections");

        }

    }

    public void Memo() {

//		if(TempData.editMemo.equalsIgnoreCase("true"))
//		{
//			     memoNo=TempData.SalesMemoNo;
//			     db.excQuery("DELETE FROM memos WHERE memo_no='"+TempData.SalesMemoNo+"'");
//			     db.excQuery("DELETE FROM payments WHERE memo_no='"+TempData.SalesMemoNo+"'");
//	    }

		/*String lat=""+new GPSTracker(SalesOrderDetailsActivity.this).getLatitude();
		String lng=""+new GPSTracker(SalesOrderDetailsActivity.this).getLongitude();*/

        String lat = "", lng = "";
        GPSTracker gps = new GPSTracker(SalesOrderDetailsActivity.this);
        double latitude = gps.getLatitude();
        double longitude = gps.getLongitude();

        lat = String.valueOf(latitude);
        lng = String.valueOf(longitude);

        Log.e("lat: ", "" + lat);
        Log.e("lng: ", "" + lng);

        Log.e("----FromApp Memo----", FromApp);
        double paid_amount = (Double.parseDouble(etPayment.getText().toString())+Double.parseDouble(total_discount.getText().toString()));
        HashMap<String, String> map1 = new HashMap<String, String>();
        map1.put("memo_no", memoNo);
        map1.put("memo_date", MemosDate);
//		map1.put("memo_date", date);
        map1.put("memo_date_time", MemoDateTime);
        map1.put("sales_person_id", getPreference("SO"));
        map1.put("sales_to", "0");
        map1.put("outlet_id", TempData.OutletID);
        map1.put("market_id", TempData.MarketID);
        map1.put("teritory_id", db.SingleTerritoryId("1"));
        Log.e("gross_valuettt", "Memo: "+(Double.parseDouble(TotalPrice.getText().toString())+ Double.parseDouble(total_discount.getText().toString().trim()))+"");
        map1.put("gross_value", (Double.parseDouble(TotalPrice.getText().toString())+ Double.parseDouble(total_discount.getText().toString().trim()))+"");
        map1.put("cash_received", paid_amount+"");
        map1.put("credit_amount", CreditTv.getText().toString());
        map1.put("is_active", "1");
        map1.put("Latitude", lat);
        map1.put("Longitude", lng);
        map1.put("memoSync", MemoSyncStatus);
        map1.put("memoType", saveMemoType);
        String outlate = "0";
        if (TempData.OutletCatagoryID.equalsIgnoreCase("17")) {
            outlate = "1";
        } else if (TempData.OutletCatagoryID.equalsIgnoreCase("23")) {
            outlate = "2";
        }
        map1.put("isDistibutor", outlate);
        map1.put("from_app", FromApp);
        map1.put("for_memo_delete", for_memo_delete);
        map1.put("editable", editableAllow);
        map1.put("isPushed", "0");
        map1.put(Constants.MEMO_START_TIME, getPreference(Constants.MEMO_START_TIME));
        map1.put(Constants.MEMO_END_TIME, getCurrentDateTime());
        map1.put("provided_bonus", SalesOrderDetailsAdaper1.not_bonus+"");
        map1.put("total_discount", total_discount.getText().toString().trim());

        db.InsertTable(map1, "memos");


        db.excQuery(" UPDATE outlet_visit SET ispushed='3'  WHERE  date(updated_at)='" + getCurrentDate() + "' and outlet_id ='" + getPreference("FiscalYearID") + "'");


        Log.e("Outside Check!", "Checkede!");
        double paymentAmount = 0.0;

        double memo_value = Double.parseDouble((Double.parseDouble(TotalPrice.getText().toString())+ Double.parseDouble(total_discount.getText().toString().trim()))+"");


        if (paid_amount != 0.0)
        //if(!etPayment.getText().toString().equalsIgnoreCase("")&&!etPayment.getText().toString().equalsIgnoreCase("0"))
        {
            Log.e("Check!", "Checkede!");

            java.text.DateFormat dateFormat = new SimpleDateFormat("MMddHHmmss");
            Calendar cal = Calendar.getInstance();
            String paymentTempId = "P" + getPreference("SO") + dateFormat.format(cal.getTime());

            HashMap<String, String> map2 = new HashMap<String, String>();
            map2.put("payment_temp_id", paymentTempId);
            map2.put("outlet_id", TempData.OutletID);
            map2.put("memo_no", memoNo);
            map2.put("memo_value", memo_value+"");
            map2.put("due_amount", "0");


            if (paid_amount != 0.0) {
                if (paid_amount > memo_value)
                    paymentAmount = memo_value;
                else
                    paymentAmount = paid_amount;
            } else {
                paymentAmount = 0.0;
            }
            Log.e("PAYMENT_AMOUNT", "......" + paymentAmount);

            map2.put("paid_amount", String.valueOf(paymentAmount));
            map2.put("inst_type", "1");
            map2.put("bank_branch_id", "");
//		  map2.put("collect_date", getCurrentDate());
            map2.put("collect_date", MemosDate);
//		  map2.put("memo_date",getCurrentDate() );
            map2.put("memo_date", MemosDate);
            map2.put("is_pushed", "0");

            db.InsertTable(map2, "payments");
        }

        double depositBalance = 0.0;
        String DepositQuery = "SELECT deposit_balance_amount FROM deposit_balance";
        Cursor c1 = db.rawQuery(DepositQuery);
        if (c1 != null) {
            if (c1.moveToFirst()) {
                do {
                    depositBalance = c1.getDouble(0);
                    Log.e("testtt112", depositBalance + " , " + paid_amount);

                } while (c1.moveToNext());
            }
        }

        Log.e("testtt11", depositBalance + " , " + paid_amount);

        String Total_depositBalance = roundTwoDecimals(depositBalance + paid_amount);

        String UpdateDepositBalanceQuery = "UPDATE deposit_balance SET deposit_balance_amount=" + Total_depositBalance + " WHERE _id=1";
        Log.e("paidCheck_2", depositBalance + "&" + paid_amount + " " + UpdateDepositBalanceQuery + "UpdateDepositBalanceQuery");
        db.excQuery(UpdateDepositBalanceQuery);

    }

    public void MemoDetails(String type, String product_id, String qunatity, String price, String product_price_id, String vat, String unit_id) {
        Log.e("vatcheck", vat);
        //Toast.makeText(this, "sample", Toast.LENGTH_SHORT).show();
        Log.e("CurrentInventoryID: ", TempData.CurrentInventoryID);
        HashMap<String, String> map = new HashMap<String, String>();
        map.put("memo_no", memoNo);
        map.put("current_inventory_id", TempData.CurrentInventoryID);
        map.put("product_id", getProductID(product_id));
        map.put("virtual_product_id", getVirtualProductID(product_id));
        if (price_idMap.get(product_id) != null)
            map.put("price_id", price_idMap.get(product_id));
        if (combination_idMap.get(product_id) != null)
            map.put("combination_id", combination_idMap.get(product_id));
        map.put("product_type", type);
        map.put("quantity", qunatity);
        map.put("Unit_id", getsaleUnit(product_id));
        map.put("price", price);
        if (vat.equalsIgnoreCase("null")) {
            map.put("vat", "0.00");
        } else {
            map.put("vat", vat);
        }
        map.put("bonus_id", "");
        //map.put("memo_date", getCurrentDate());
        map.put("memo_date", MemosDate);
        map.put("is_bonus", "0");
        if (discountmap.get(product_id) != null)
            map.put("discount_amount", discountmap.get(product_id));
        if (discounttype.get(product_id) != null)
            map.put("discount_type", discounttype.get(product_id));
        if (discountoffer.get(product_id) != null)
            map.put("policy_type", discountoffer.get(product_id));
        if (discountofferPolicyid.get(product_id) != null) {
            map.put("policy_id", discountofferPolicyid.get(product_id));
          //  CheckAndUpdateTarget(discountofferPolicyid.get(product_id));
        }


        map.put("price_id", product_price_id); // Added 21 April , 2021
        map.put("combination_id", TempData.PriceCombinationID); //Added 21 April , 2021

        db.InsertTable(map, "memo_details","MAIN_PRODUCT");

        if (type.equalsIgnoreCase("1")) {
            HashMap<String, String> map2 = new HashMap<String, String>();
            map2.put("gift_issue_id", "" + memoNo);
            map2.put("product_id", product_id);
            map2.put("quantity", qunatity);
            db.InsertTable(map2, "gift_issue_details");
        }

    }



    private void CheckAndUpdateTarget(String policy_id) {

        Log.e("policy_T",policy_id);
        for (String product_id : bonusTargetHelper.getProduct_id_with_policy(policy_id)) {
            String qunatity =  getSaleQty(product_id);
            Log.e("policy_T",policy_id);
            if (Double.parseDouble(qunatity)>0 && bonusTargetHelper.getAvailableQty(policy_id,product_id)>=Double.parseDouble(qunatity)) {
                Log.e("policy_T","update memo_details set target_policy='"+policy_id+"' where memo_no='"+memoNo+"' and product_id='"+product_id+"' and product_type='0'");
              Cursor c =  db.rawQuery("select * from memo_details where memo_no='"+memoNo+"' and product_id='"+product_id+"' and product_type='0'");
                  Log.e("Cursore",c.getCount()+"");
                db.excQuery("update memo_details set target_policy='"+policy_id+"' where memo_no='"+memoNo+"' and product_id='"+getProductID(product_id)+"' and product_type='0'");
                bonusTargetHelper.incrementAchiveQuantity(policy_id, product_id, qunatity);
            }

        }


    }

    private String getVirtualProductID(String product_id) {
        Cursor virtual_cursor = db.rawQuery("select is_virtual,parent_id from products where product_id="+product_id);
        virtual_cursor.moveToFirst();
        if (virtual_cursor!=null && virtual_cursor.getCount()>0){
            if (virtual_cursor.getInt(0)==0){

                product_id="0";

            }

        }

        return product_id;
    }

    private String getProductID(String product_id) {

        Cursor virtual_cursor = db.rawQuery("select is_virtual,parent_id from products where product_id="+product_id);
        Log.e("p_id", "select is_virtual,parent_id from products where product_id="+product_id);
        virtual_cursor.moveToFirst();
        if (virtual_cursor!=null && virtual_cursor.getCount()>0){
            if (virtual_cursor.getInt(0)==1){

                product_id=virtual_cursor.getString(1);

            }

        }

        return product_id;
    }

    public void MemoDetailsBP(String type, String product_id, String qunatity, String price, String product_price_id, String vat, String unit_id, String policy_id, String policy_type, String set) {
        Log.e("vatcheck", vat);
        //Toast.makeText(this, "sample", Toast.LENGTH_SHORT).show();
        Log.e("CurrentInventoryID: ", new Gson().toJson(BPSelected_bonus));
        Log.e("CurrentInventoryID: ", BPSelected_bonus.get(policy_id).get(set).get(product_id).get("provided_qty"));
        HashMap<String, String> map = new HashMap<String, String>();
        map.put("memo_no", memoNo);
        map.put("current_inventory_id", TempData.CurrentInventoryID);
        map.put("product_id", getProductID(product_id));
        map.put("virtual_product_id", getVirtualProductID(product_id));
        map.put("product_type", type);
        map.put("quantity", qunatity);
        map.put("Unit_id", unit_id);
        map.put("price", price);
        map.put("policy_id", policy_id);
        map.put("policy_type", policy_type);
        map.put("selected_set", set);
        map.put("provided_qty", BPSelected_bonus.get(policy_id).get(set).get(product_id).get("provided_qty"));
        if (vat.equalsIgnoreCase("null")) {
            map.put("vat", "0.00");
        } else {
            map.put("vat", vat);
        }

        map.put("bonus_id", "");
        //map.put("memo_date", getCurrentDate());
        map.put("memo_date", MemosDate);
        map.put("is_bonus", "3");
        db.InsertTable(map, "memo_details");
        CheckAndUpdateTarget(policy_id);

        if (type.equalsIgnoreCase("1")) {
            HashMap<String, String> map2 = new HashMap<String, String>();
            map2.put("gift_issue_id", "" + memoNo);
            map2.put("product_id", product_id);
            map2.put("quantity", qunatity);
            db.InsertTable(map2, "gift_issue_details");
        }

    }

    public void MemoDetailsForBonus(String product_id, String qunatity) {

        //db.excQuery("DELETE FROM bonus_items WHERE memo_no='"+TempData.SelectedMemoID+"'");

        //Toast.makeText(this, "total bonus product list", Toast.LENGTH_SHORT).show();
        HashMap<String, String> map = new HashMap<String, String>();
        map.put("memo_no", memoNo);
        map.put("current_inventory_id", TempData.CurrentInventoryID);
        map.put("product_id", getProductID(product_id));
        map.put("virtual_product_id", getVirtualProductID(product_id));
        map.put("product_type", "2");
        map.put("quantity", qunatity);
        map.put("price", "0.0");
        map.put("bonus_id", "");
//      map.put("memo_date", getCurrentDate());
        map.put("memo_date", MemosDate);
        map.put("is_bonus", "1");
        db.InsertTable(map, "memo_details");
    }




    private String getOutletCategory_name() {

        Cursor c = db.rawQuery("SELECT outlet_category_name FROM outlet_categories where outlet_category_id='" + TempData.OutletCatagoryID + "'");
        c.moveToFirst();
        if (c != null) {

             savePreference("OutletCategoryName",c.getString(0));
        }

        return "0";
    }

    public void SalesMemoNO(Boolean createMemo) {
        final Calendar c = Calendar.getInstance();
        year1 = c.get(Calendar.YEAR);
        month1 = c.get(Calendar.MONTH);
        day1 = c.get(Calendar.DAY_OF_MONTH);

        String day = "", month = "", year;


        String year_ = String.valueOf(year1);
        year = year_.substring(2, 4);


        if (day1 < 10)
            day = "0" + String.valueOf(day1);
        else
            day = String.valueOf(day1);
        if (month1 + 1 < 10)
            month = "0" + String.valueOf(month1 + 1);
        else
            month = String.valueOf(month1 + 1);
        date = year1 + "-" + month + "-" + day;
        Log.e("FiscalYearID", TempData.OutletID);
        Log.e("SO", getPreference("SO"));
        Log.e("Day", day);
        Log.e("year", year);
        Log.e("Month", month);
        Log.e("Hour", "" + c.get(c.HOUR_OF_DAY));
        Log.e("Minute", "" + c.get(c.MINUTE));
        Log.e("SECOND", "" + c.get(c.SECOND));

        // memoNo=TempData.FiscalYearID+getPreference("SO")+day+month+c.get(c.HOUR_OF_DAY)+c.get(c.MINUTE)+c.get(c.SECOND);
        if (createMemo) {
//        	memoNo=getPreference("SO")+day+month+c.get(c.HOUR_OF_DAY)+c.get(c.MINUTE)+c.get(c.SECOND);
            memoNo = getPreference("SO") + year + day + month + getCurrentTime24ForMemo();
        }



/*			ArrayList<String> salesReport1=new ArrayList<String>();
			salesReport1.add("salesReport");
			salesReport1.add(year1+"-"+month+"-"+day);
			salesReport1.add(memoNo);
			salesReport1.add(TempData.FIscalyearCode);
			salesReport1.add(TotalPrice.getText().toString());
			salesReport1.add(getPreference("SO"));
			InsertTable(salesReport1);

*/
    }



    public void InvoiceTemporary(String product_id, String product_name, String quantity, String price, String vat) {

        Log.e("value_test", "productid" + product_id + "price" + price + "quantity" + quantity + "vat" + vat);
        Double val = calculateVat(price, vat, quantity);
        totalvat = totalvat + val;
        Log.e("totalvat", String.valueOf(totalvat));
        Log.e("getProductName", MemoDetails.getProductName(product_id));

        HashMap<String, String> map = new HashMap<String, String>();
        map.put("product_name", MemoDetails.getProductName(product_id));
        map.put("product_display_name", MemoDetails.getProductNameForPrint(product_id));
        map.put("quantity", quantity);
        map.put("price", price);
        map.put("vat", vat);
        map.put("totalvat", String.valueOf(totalvat));
        String unit = getsaleUnit(product_id);
        map.put("unit_id", unit);
        map.put("unit_title", getUnitname(unit));
        TempData.INVOICE_DETAILS.add(map);

        Log.e("quan", quantity);
        Log.e("price", price);
        Log.e("VAT", vat);

    }

    private Double calculateVat(String price, String vat, String quantity) {
        String vatval = "";
        if (vat.equals("null")) {
            vatval = "0.00";
        } else {
            vatval = vat;
        }

        Double vatvalue = Double.parseDouble(vatval);
        vatvalue = vatvalue + 100;
        Double vatprice = Double.parseDouble(price) - Double.parseDouble(price) * 100 / vatvalue;
        Double totalvat = vatprice * Double.parseDouble(quantity);
        return totalvat;
    }

    public void InvoiceTemporaryDaftPrint(String product_id, String product_name, String quantity, String price, String vat) {

        //Log.e("Cursor","null");
        HashMap<String, String> map = new HashMap<String, String>();
        map.put("product_name", product_name);
        map.put("quantity", quantity);
        map.put("price", price);
        map.put("vat", vat);
        TempData.INVOICE_DETAILS_DRAFT_PRINT.add(map);

    }

    public void UpdateVan(String product_id, String quantity) {
        String checkAmount = "SELECT quantity,current_inventory_id,batch_no,expire_date,_id FROM van_stocks WHERE product_id= " + product_id + " AND so_id=" + getPreference("SO") + " AND quantity > 0 Order By  expire_date";
        Log.e("checkAmount1", checkAmount + "  " + quantity);
        Cursor cursor = db.rawQuery(checkAmount);
        double SellQuantity = Double.parseDouble(quantity);

        if (cursor != null) {
            if (cursor.moveToFirst()) {
                do {
                    String inventoryID = cursor.getString(1);
                    Log.e("Stock Amount1:", cursor.getString(0));
                    Log.e("Inventory ID1:", cursor.getString(1));
                    TempData.CurrentInventoryID = cursor.getString(1);
                    double StrockQuantity = Double.parseDouble(cursor.getString(0));
                    int _id = Integer.parseInt(cursor.getString(4));


                    //------------------bappy------
                    // int current_inventory_id = Integer.parseInt(cursor.getString(1));
                    String quantity_value = cursor.getString(0);
                    String batch_no = cursor.getString(2);
                    String expire_date = cursor.getString(3);
                    Log.e("MemoExp", TempData.CurrentInventoryID + "->" + product_id + "->" + quantity_value + "->" + batch_no + "->" + expire_date);
                    double consumedQuantity = 0.0;

                    if (SellQuantity != 0) {
                        String UpdateQunatity = "";
                        if (StrockQuantity >= SellQuantity) {
                            UpdateQunatity = String.valueOf(StrockQuantity - SellQuantity);
                            consumedQuantity = SellQuantity;
                            SellQuantity = 0;
                            Log.e("updateqtyoldinconditionif", StrockQuantity + " SellQuantity  " + SellQuantity + " product_id  " + product_id + "UpdateQunatity " + UpdateQunatity + "   consumedQuantity" + consumedQuantity);
                        } else {
                            UpdateQunatity = String.valueOf("0");
                            SellQuantity = SellQuantity - StrockQuantity;
                            consumedQuantity = StrockQuantity;
                            Log.e("updateqtyoldinconditionelse", StrockQuantity + " SellQuantity  " + SellQuantity + " product_id  " + product_id + "UpdateQunatity " + UpdateQunatity + "   consumedQuantity" + consumedQuantity);
                        }

                        //------------------bappy------
                        MemoDetailsBatchExp(TempData.CurrentInventoryID, product_id, "" + consumedQuantity, batch_no, expire_date);
                        Log.e("updateqtyold", StrockQuantity + " SellQuantity  " + quantity + " product_id  " + product_id + "UpdateQunatity " + UpdateQunatity);

                        UpdateQunatity = ParentActivity.UpdateVanQuntityMinus(consumedQuantity, StrockQuantity, product_id, db);

                        String update = "UPDATE van_stocks SET quantity=" + UpdateQunatity + " WHERE product_id=" + product_id + " AND so_id=" + getPreference("SO") + " AND current_inventory_id='" + inventoryID + "' AND _id=" + _id;
                        Log.e("update", update);
                        db.excQuery(update);
                    }

                } while (cursor.moveToNext());
            }
        }
        Cursor cursor1 = db.rawQuery(checkAmount);

        if (cursor1 != null) {
            if (cursor1.moveToFirst()) {
                do {
                    Log.e("Current Stock:", cursor1.getString(0));

                } while (cursor1.moveToNext());
            }
        }


    }


    public void UpdateVanBP(String product_id, String quantity, String measurement_unit_id) {
        quantity = ConvertToDispencer(product_id, quantity, measurement_unit_id);
        String checkAmount = "SELECT quantity,current_inventory_id,batch_no,expire_date,_id FROM van_stocks WHERE product_id= " + product_id + " AND so_id=" + getPreference("SO") + " AND quantity > 0 Order By  expire_date";
        Log.e("checkAmount1", checkAmount + "  " + quantity);
        Cursor cursor = db.rawQuery(checkAmount);
        double SellQuantity = Double.parseDouble(quantity);

        if (cursor != null) {
            if (cursor.moveToFirst()) {
                do {
                    String inventoryID = cursor.getString(1);
                    Log.e("Stock Amount1:", cursor.getString(0));
                    Log.e("Inventory ID1:", cursor.getString(1));
                    TempData.CurrentInventoryID = cursor.getString(1);
                    double StrockQuantity = Double.parseDouble(cursor.getString(0));
                    int _id = Integer.parseInt(cursor.getString(4));


                    //------------------bappy------
                    // int current_inventory_id = Integer.parseInt(cursor.getString(1));
                    String quantity_value = cursor.getString(0);
                    String batch_no = cursor.getString(2);
                    String expire_date = cursor.getString(3);
                    Log.e("MemoExp", TempData.CurrentInventoryID + "->" + product_id + "->" + quantity_value + "->" + batch_no + "->" + expire_date);
                    double consumedQuantity = 0.0;

                    if (SellQuantity != 0) {
                        String UpdateQunatity = "";
                        if (StrockQuantity >= SellQuantity) {
                            UpdateQunatity = String.valueOf(StrockQuantity - SellQuantity);
                            consumedQuantity = SellQuantity;
                            SellQuantity = 0;
                            Log.e("updateqtyoldinconditionif", StrockQuantity + " SellQuantity  " + SellQuantity + " product_id  " + product_id + "UpdateQunatity " + UpdateQunatity + "   consumedQuantity" + consumedQuantity);
                        } else {
                            UpdateQunatity = String.valueOf("0");
                            SellQuantity = SellQuantity - StrockQuantity;
                            consumedQuantity = StrockQuantity;
                            Log.e("updateqtyoldinconditionelse", StrockQuantity + " SellQuantity  " + SellQuantity + " product_id  " + product_id + "UpdateQunatity " + UpdateQunatity + "   consumedQuantity" + consumedQuantity);
                        }

                        //------------------bappy------
                        MemoDetailsBatchExp(TempData.CurrentInventoryID, product_id, "" + consumedQuantity, batch_no, expire_date);
                        Log.e("updateqtyold", StrockQuantity + " SellQuantity  " + quantity + " product_id  " + product_id + "UpdateQunatity " + UpdateQunatity);

                        UpdateQunatity = ParentActivity.UpdateVanQuntityMinus(consumedQuantity, StrockQuantity, product_id, db);

                        String update = "UPDATE van_stocks SET quantity=" + UpdateQunatity + " WHERE product_id=" + product_id + " AND so_id=" + getPreference("SO") + " AND current_inventory_id='" + inventoryID + "' AND _id=" + _id;
                        Log.e("update", update);
                        db.excQuery(update);
                    }

                } while (cursor.moveToNext());
            }
        }
        Cursor cursor1 = db.rawQuery(checkAmount);

        if (cursor1 != null) {
            if (cursor1.moveToFirst()) {
                do {
                    Log.e("Current Stock:", cursor1.getString(0));

                } while (cursor1.moveToNext());
            }
        }

    }

    private String ConvertToDispencer(String product_id, String quantity, String measurement_unit_id) {

        Double measurement_unit_idd = 0.0;
        Double quantityd = 0.0;
        try {

            quantityd = Double.parseDouble(quantity);

            measurement_unit_idd = Double.parseDouble(measurement_unit_id);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Log.e("ConvertToDispencer", product_id + " " + quantity + " " + measurement_unit_id);


        if (measurement_unit_idd == 7) {
            return quantity;
        } else {

            Cursor cursor = db.rawQuery("select qty_in_base from unit_details where product_id='" + product_id + "' and measurement_unit_id ='" + measurement_unit_id + "'");

            cursor.moveToFirst();

            if (cursor.getCount() > 0 && cursor != null) {

                quantityd = quantityd * cursor.getDouble(0);

                Cursor cursor1 = db.rawQuery("select qty_in_base from unit_details where product_id='" + product_id + "' and measurement_unit_id ='"+getsaleUnit(product_id)+"'");

                cursor1.moveToFirst();

                if (cursor1.getCount() > 0 && cursor1 != null) {

                    quantityd = quantityd / cursor1.getDouble(0);
                }

            } else {

                Cursor cursor1 = db.rawQuery("select qty_in_base from unit_details where product_id='" + product_id + "' and measurement_unit_id ='"+getsaleUnit(product_id)+"'");

                cursor1.moveToFirst();

                if (cursor1.getCount() > 0 && cursor1 != null) {

                    quantityd = quantityd / cursor1.getDouble(0);
//						quantityd = Double.parseDouble(ParentActivity.SpecialroundTwoDecimals(quantityd + ""));
                    Log.e("quantityd/", quantityd + "");

                }
                cursor1.close();
            }

            cursor.close();

            Log.e("ConvertToDispencer", product_id + " " + quantityd + " " + measurement_unit_id);
            quantityd = Double.parseDouble(ParentActivity.SpecialroundTwoDecimals(quantityd + ""));
            return quantityd + "";

        }


    }

    private String getsaleUnit(String product_id) {

        Cursor c = db.rawQuery("select sale_unit_id from products where  product_id='" + product_id + "'");
        c.moveToFirst();
        if (c != null && c.getCount() > 0) {

            return c.getString(0);

        }else
            return "7";

    }

    private boolean isFractionSlabExsist(String product_id) {

        Cursor c = db.rawQuery("select sales_qty from product_fraction_slab where use_for_sale=1 and product_id='" + product_id + "'");
        c.moveToFirst();
        if (c != null && c.getCount() > 0) {

            return true;

        } else {

            return false;
        }

    }

    private String UpdateVanQuntity(double sellQuantity, double strockQuantity, String product_id) {
        Log.e("totalSell", sellQuantity + "");
        double remaindersell, remainderstock, totalSell, totalStock;
        double baseUnit = 0.00, baseUnitF = 0.00;
        String UpdateQunatity = "";
        DecimalFormat df = new DecimalFormat("#.##");
        Cursor c1 = db.rawQuery("select qty_in_base from products where product_id='" + product_id + "'");
        c1.moveToFirst();
        if (c1 != null && c1.getCount() > 0) {

            baseUnit = c1.getDouble(0);
        }

        if (sellQuantity == Math.floor(sellQuantity)) {

            totalSell = sellQuantity * baseUnit;

            totalSell = Math.round(totalSell);
            Log.e("totalSell", totalSell + "");

        } else {

            if (isFractionSlabExsist(product_id)) {
                remaindersell = sellQuantity - Math.floor(sellQuantity);

                remaindersell = Double.parseDouble(df.format(remaindersell));
                Cursor c2 = db.rawQuery("select base_qty from product_fraction_slab where product_id='" + product_id + "' and sales_qty='" + remaindersell + "'");
                Log.e("totalSellquery", "select base_qty from product_fraction_slab where product_id='" + product_id + "' and sales_qty='" + remaindersell + "'");
                c2.moveToFirst();
                if (c2 != null && c2.getCount() > 0) {

                    baseUnitF = c2.getDouble(0);
                }

                totalSell = (Math.floor(sellQuantity) * baseUnit) + baseUnitF;

                totalSell = Math.round(totalSell);


            } else {

                totalSell = sellQuantity * baseUnit;
                Log.e("remaindersell", sellQuantity + " baseUnit=" + baseUnit + "remaindersell " + totalSell);
                totalSell = Math.round(totalSell);

            }


        }

        Log.e("updateqtynewtinbefore", "baseUnit=" + baseUnit + " " + "UpdateQunatity =" + UpdateQunatity + " strockQuantity =" + strockQuantity + " totalSell=" + totalSell);

        totalStock = strockQuantity * baseUnit;
        totalStock = Math.round(totalStock);


        if (totalSell != 0) {

            if (totalStock >= totalSell) {
                UpdateQunatity = String.valueOf(totalStock - totalSell);


            } else {
                UpdateQunatity = String.valueOf("0");
                totalSell = totalSell - totalStock;

            }


        }
        Log.e("updateqtynewtin", baseUnit + " " + "UpdateQunatity =" + UpdateQunatity + " totalStock =" + totalStock + " totalSell=" + totalSell);
        Log.e("updateqtynew", (SpecialroundTwoDecimals((Double.parseDouble(UpdateQunatity) / baseUnit) + "")) + "");

        return (ParentActivity.SpecialroundTwoDecimals((Double.parseDouble(UpdateQunatity) / baseUnit) + "")) + "";
    }

    public void UpdateStock(String product_id, String quantity) {
        String checkAmount = "SELECT stock_amount,current_inventory_id FROM so_stocks WHERE product_id= " + product_id + " AND so_id=" + getPreference("SO") + " Order By batch_no, expire_date";
        Log.e("checkAmount", checkAmount);
        Cursor cursor = db.rawQuery(checkAmount);
        double SellQuantity = Double.parseDouble(quantity);


        if (cursor != null) {
            if (cursor.moveToFirst()) {
                do {
                    String inventoryID = cursor.getString(1);
                    Log.e("STROCK AMOUNT:", cursor.getString(0));
                    Log.e("SellQuantity:", "" + SellQuantity);

                    Log.e("INVENTORY_ID:", cursor.getString(1));
                    TempData.CurrentInventoryID = cursor.getString(1);
                    double StrockQuantity = Double.parseDouble(cursor.getString(0));

                    if (SellQuantity != 0) {
                        String UpdateQunatity = "";
                        if (StrockQuantity >= SellQuantity) {
                            UpdateQunatity = String.valueOf(StrockQuantity - SellQuantity);
                            SellQuantity = 0;
                        } else {
                            UpdateQunatity = String.valueOf("0");
                            SellQuantity = SellQuantity - StrockQuantity;
                        }
                        String update = "UPDATE so_stocks SET quantity=" + UpdateQunatity + " WHERE product_id=" + product_id + " AND so_id=" + getPreference("SO") + " AND current_inventory_id=" + inventoryID;
                        Log.e("update", update);
                        db.excQuery(update);
                    }
                } while (cursor.moveToNext());
            }
        }
        Cursor cursor1 = db.rawQuery(checkAmount);

        if (cursor1 != null) {
            if (cursor1.moveToFirst()) {
                do {
                    Log.e("Current Stock:", cursor1.getString(0));

                } while (cursor1.moveToNext());
            }
        }

    }

    private void ProduSctDisplayListView() {

        ItemListFromDB.clear();

        Cursor c = db.rawQuery("SELECT DISTINCT * FROM product_boolean_table where boolean=" + "'" + "true" + "'" + "and so_id=" + "'" + getPreference("SO") + "' AND outlet_id='" + getPreference("FiscalYearID") + "'");
        if (c != null) {
            if (c.moveToFirst()) {
                do {

                    String product_id = c.getString(c.getColumnIndex("product_id"));
                    String is_bonus = "";
                    String products_query = "SELECT * FROM product_history WHERE start_date<=" + "'" + memodate + "'" + " and end_date>=" + "'" + memodate + "' and product_id='" + product_id + "'";
                    Log.e("products_query", products_query);
                    Cursor c5 = db.rawQuery(products_query);
                    Log.e("QUERY COUNT:", "..............." + products_query);
                    if (c5 != null) {
                        if (c5.moveToFirst()) {
                            do {

                                String product_id_ = c5.getString(c5.getColumnIndex("product_id"));
                                is_bonus = c5.getString(c5.getColumnIndex("is_bonus"));
                                Log.e("isbonus_test", "productid" + product_id + "isbonus_ts" + is_bonus);

                                if (TempData.editMemo.equalsIgnoreCase("true")) {
                                    String Unitprice = "";
                                    Log.e("is it edit?", "YES");
                                    Log.e("salesrrrr", "SELECT * FROM memo_details where "+ checkProductType(product_id_)+"='" + product_id_ + "' and memo_no='" + TempData.SalesMemoNo + "' and is_bonus='0'");
                                    Cursor c2 = db.rawQuery("SELECT * FROM memo_details where "+ checkProductType(product_id_)+"='" + product_id_ + "' and memo_no='" + TempData.SalesMemoNo + "' and is_bonus='0'");
                                    if (c2 != null) {
                                        if (c2.moveToFirst()) {
                                            do {

                                                Unitprice = c2.getString(c2.getColumnIndex("price"));
                                                Log.e("salesrrrr ", "Unitprice: " + Unitprice);
                                                if (!TextUtils.isEmpty(Unitprice))
                                                    savePreference("up" + product_id, Unitprice);

                                            } while (c2.moveToNext());
                                        }
                                    }
                                }


                            } while (c5.moveToNext());
                        }
                    }

					/*c5.close();
					db.close();*/

                    String product_name = "";
                    String query1 = "SELECT product_name FROM products WHERE product_id='" + product_id + "'";
                    Cursor c2 = db.rawQuery(query1);
                    if (c2 != null) {
                        if (c2.moveToFirst()) {
                            do {
                                product_name = c2.getString(0);
                            } while (c2.moveToNext());
                        }
                        c2.close();
                    }


                    String quantity = c.getString(c.getColumnIndex("quantity"));

                    Log.e("QUANTITY:", "  " + quantity);

/*					String boolean = c.getString(c.getColumnIndex("boolean"));
					String general_price = c.getString(c.getColumnIndex("product_u_price"));
					String has_combination = c.getString(c.getColumnIndex("product_combination"));
*/
                    String product_category_id = c.getString(c.getColumnIndex("product_category_id"));
                    String product_type_id = c.getString(c.getColumnIndex("product_type_id"));

//					if(!product_category_id.equalsIgnoreCase("32"))
                    if (product_type_id.equalsIgnoreCase("1")) {
                        Log.e("valusess", product_id + "isbonus" + is_bonus);
                        HashMap<String, String> product_list_map = new HashMap<String, String>();
                        product_list_map.put("product_id", product_id);
                        product_list_map.put("product_name", getProductName(product_id,product_name));
                        product_list_map.put("quantity", quantity);
                        product_list_map.put("is_bonus", is_bonus);
                        product_list_map.put("vat", "");
                        //	product_list_map.put("general_price",general_price);
                        //product_list_map.put("has_combination", has_combination);
                        product_list_map.put("product_category_id", product_category_id);
                        ItemListFromDB.add(product_list_map);
                    } else if(product_type_id.equalsIgnoreCase("3")) {
                        HashMap<String, String> map = new HashMap<String, String>();
                        map.put("Name", product_name);
                        map.put("quantity", quantity);
                        map.put("product_id", product_id);

                        GiftItem.add(map);
                    }else if(product_type_id.equalsIgnoreCase("2")) {
                        HashMap<String, String> map = new HashMap<String, String>();
                        map.put("Name", product_name);
                        map.put("quantity", quantity);
                        map.put("product_id", product_id);

                        SampleItem.add(map);
                    }


                } while (c.moveToNext());
            }


			/*Log.e("ItemListFromDB prd","ItemListFromDB prd: "+ItemListFromDB);
			Adapter = new SalesOrderDetailsAdaper(this, reOrder(ItemListFromDB), getPreference("SO"),getPreference("FiscalYearID"));
			//		  ListView listView = (ListView) findViewById(R.id.ProductListView);
			list_add_vehicle_details.setAdapter(Adapter);*/

            Log.e("ItemListFromDB prd", "ItemListFromDB prd: " + ItemListFromDB);
            Adapter = new SalesOrderDetailsAdaper1(this, reOrder(ItemListFromDB), getPreference("SO"), getPreference("FiscalYearID"));
            list_add_vehicle_details.setAdapter(Adapter);

            String gift = "";
            for (int i = 0; i < GiftItem.size(); i++) {
                HashMap<String, String> map = GiftItem.get(i);
                gift = gift + map.get("Name") + "(" + map.get("quantity") + ")";
                if (i != GiftItem.size() - 1)
                    gift = gift + ", ";
            }

            for (int i = 0; i < SampleItem.size(); i++) {
                HashMap<String, String> map = SampleItem.get(i);
                gift = gift + map.get("Name") + "(" + map.get("quantity") + ")";
                if (i != SampleItem.size() - 1)
                    gift = gift + ", ";
            }
            if (gift.length() > 0)
                txtGift.setText(gift);
            else
                txtGift.setText("Nill");

            Log.e("GIFT", gift);
        }

        Log.e("SalesOrderDetailsActivity", " End");
    }
    
    
    private String getProductName(String product_id, String product_name) {

        Cursor virtual_cursor = db.rawQuery("select is_virtual,parent_id from products where product_id="+product_id);
        Log.e("virtual_cursor", "select is_virtual,parent_id from products where product_id="+product_id);
        virtual_cursor.moveToFirst();
        if (virtual_cursor!=null && virtual_cursor.getCount()>0){

            if (virtual_cursor.getInt(0)==1){
                Log.e("cname", "select quantity from van_stocks where product_id="+virtual_cursor.getString(1));
                Cursor cname = db.rawQuery("select quantity from van_stocks where product_id="+virtual_cursor.getString(1));
                cname.moveToFirst();
                Log.e("cname", cname.getCount()+"");
                if (cname!=null && cname.getCount()>0) {
                    if (cname.getDouble(0)==0) {
                        Log.e("childCount", "SELECT count(p._id) from Products as p INNER JOIN van_stocks as vs on p.product_id=vs.product_id WHERE vs.quantity>0 and p.parent_id=" + virtual_cursor.getString(1));
                        Cursor childCount = db.rawQuery("SELECT count(p._id) from Products as p INNER JOIN van_stocks as vs on p.product_id=vs.product_id WHERE vs.quantity>0 and p.parent_id=" + virtual_cursor.getString(1));
                        childCount.moveToFirst();
                        if (childCount.getInt(0) == 1) {
                            Cursor pro_name = db.rawQuery("select product_name from products where product_id=" + virtual_cursor.getString(1));
                            pro_name.moveToFirst();
                            product_name = pro_name.getString(0);
                        }
                    }

                }
            }

        }

        return product_name;
    }
    
    
    private int getIndexPid(String product_id) {
        int index = -1;
        for (int i = 0; i < product_history.size(); i++) {
            HashMap<String, String> map = new HashMap<>();
            product_history.get(i).get("product_id");
            index = i;
        }
        return index;
    }


    //.................................Insert Method...........................................
    //------------------bappy------
    public void MemoDetailsBatchExp(String current_inventory_id, String product_id, String qunatity, String batch_no, String expire_date) {


        Log.e("CurrentInventoryID", TempData.CurrentInventoryID);
        HashMap<String, String> map = new HashMap<String, String>();
        map.put("memo_no", memoNo);
        map.put("current_inventory_id", current_inventory_id);
        map.put("product_id", product_id);
        map.put("quantity", qunatity + "");
        map.put("batch_no", batch_no);
        map.put("expire_date", expire_date);
        db.InsertTable(map, "memo_details_batch_exp");



    }


    public void writeToFile(String fileName) {
        FileOutputStream fos = null;

        try {
            final File dir = new File(Environment.getExternalStorageDirectory().getAbsolutePath() + "/SMC_Print/");

            if (!dir.exists()) {
                if (!dir.mkdirs()) {
                    Log.e("ALERT", "could not create the directories");
                }
            }

            final File myFile = new File(dir, fileName + ".txt");

            if (!myFile.exists()) {
                myFile.createNewFile();
            }

            fos = new FileOutputStream(myFile);

            String data = TempData.INVOICE_DETAILS.toString() + TempData.TempGift.toString() + TempData.TempBonus.toString();
            String hexDump = hexDump(data.getBytes(), data);
            Log.e(" hext dump:", "..." + hexDump);
            fos.write(hexDump.getBytes());
            fos.close();
        } catch (IOException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
    }


    public static String hexDump(byte[] data, String encoding) {
        StringBuilder sb = new StringBuilder();

        if (encoding == null) {
            encoding = System.getProperty("file.encoding");
        }

        final int bytesPerLine = 16;

        int i = 0;
        for (i = 0; i < data.length; i++) {
            if (i % bytesPerLine == 0) {
                if (i > 0) {
                    sb.append("  ");
                    try {
                        sb.append(new String(data, i - bytesPerLine, bytesPerLine, encoding));
                    } catch (UnsupportedEncodingException e) {

                    }
                    sb.append("\n");
                }
                sb.append(String.format("%08x:", i));
            } else if (i % 4 == 0) {
                sb.append(' ');
            }

            sb.append(String.format(" %02x", data[i]));
        }

//		    Log.v(Constants.LOG_TAG, "data size: " + data.length + ", dumped size: " + i);

        if (i % bytesPerLine != 0) {
            if (i / bytesPerLine > 0) {
                for (int j = i; j % bytesPerLine != 0; j++) {
                    if (j % 4 == 0) {
                        sb.append(" ");
                    }
                    sb.append("   ");
                }
            }
            sb.append("  ");
            try {
                sb.append(new String(data, i - i % bytesPerLine, i % bytesPerLine, encoding));
            } catch (UnsupportedEncodingException e) {

            }
            sb.append("\n");
        }

        return sb.toString();
    }

    /*	public static String bytesToHex11(byte[] bytes,String data) {

		final char[] hexArray = data.toCharArray();
		char[] hexChars = new char[bytes.length * 2];
	    for ( int j = 0; j < bytes.length; j++ ) {
	        int v = bytes[j] & 0xFF;
	        hexChars[j * 2] = hexArray[v >>> 4];
	        hexChars[j * 2 + 1] = hexArray[v & 0x0F];
	    }
	    return new String(hexChars);
	}

*/
    public static String byteArrayToHex(byte[] a) {
        StringBuilder sb = new StringBuilder(a.length * 2);
        for (byte b : a)
            sb.append(String.format("%02x", b));
        return sb.toString();
    }

    public void AlertDialog() {
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(SalesOrderDetailsActivity.this);
        builder.setMessage("If you edit this memo then Collection and Deposit will be removed. Are you sure?");
        builder.setCancelable(false)
                .setPositiveButton("YES", new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int id) {
                        dialog.dismiss();

                        if (!TotalPrice.getText().toString().equals("0.00")) {

                            new SaveData().execute();
                            Log.e("alert_save_btn", "save button");

                        }

                        // dialog.dismiss();

                    }


                })
                .setNegativeButton("NO", new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int id) {
                        //  Action for 'NO' Button
                        SavePrintButton.setEnabled(true);
                        SaveBtn.setEnabled(true);
                        dialog.cancel();
                    }
                });

        //Creating dialog box
        android.app.AlertDialog alert = builder.create();
        alert.show();
    }

    public void SavePrintAlertDialog() {
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(SalesOrderDetailsActivity.this);
        builder.setMessage("If you edit this memo then Collection and Deposit will be removed. Are you sure?");
        builder.setCancelable(false)
                .setPositiveButton("YES", new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int id) {

                        if (!TotalPrice.getText().toString().equals("0.00")) {

                            new SavePrintData().execute();
                        }

                        dialog.dismiss();

                    }


                })
                .setNegativeButton("NO", new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int id) {
                        //  Action for 'NO' Button
                        SaveBtn.setEnabled(true);
                        SavePrintButton.setEnabled(true);
                        dialog.cancel();
                    }
                });

        //Creating dialog box
        android.app.AlertDialog alert = builder.create();
        alert.show();
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        // TODO Auto-generated method stub
        if (keyCode == KeyEvent.KEYCODE_BACK) {
            tempClean();
            TempBonus();
            Intent idd = new Intent(SalesOrderDetailsActivity.this, SalesOrderActivity.class);
            startActivity(idd);
            finish();
            return true;
        }
        return super.onKeyDown(keyCode, event);

    }


    public void initiateButtons(Button btn, int id) {
        btn = (Button) findViewById(id);
        btn.setOnClickListener((OnClickListener) this);
    }

    @Override
    public void onClick(View v) {
        // TODO Auto-generated method stub

        if (v.getId() == R.id.btn_back) {
            tempClean();
            TempBonus();
            Intent idd = new Intent(SalesOrderDetailsActivity.this, SalesOrderActivity.class);
            startActivity(idd);
            finish();
        } else if (v.getId() == R.id.btn_home) {
            Intent intent = new Intent(SalesOrderDetailsActivity.this, MainActivity.class);
            startActivity(intent);
            finish();
        }

		/*if(v == DatePicker) {
			CurrentDatePickerDialog.show();
		}*/
    }


    private void setDateTimeField() {
		/* DatePicker.setOnClickListener(this);


	        Calendar newCalendar = Calendar.getInstance();
	        CurrentDatePickerDialog = new DatePickerDialog(this, new OnDateSetListener() {

	            public void onDateSet(DatePicker view, int year, int monthOfYear, int dayOfMonth) {
	                Calendar newDate = Calendar.getInstance();
	                newDate.set(year, monthOfYear, dayOfMonth);

//	                savePreference("FromDate", );
	                DatePicker.setText(dateFormatter.format(newDate.getTime()));


	            }

	        },newCalendar.get(Calendar.YEAR), newCalendar.get(Calendar.MONTH), newCalendar.get(Calendar.DAY_OF_MONTH));*/




	       /* Intent idn = new Intent(SO_TargetActivity.this, SO_TargetActivity.class);
			 startActivity(idn);
			 finish();*/
    }


    private void DeleteBefore40DaysMemos() {
        String memo_no1 = "";
        String AllMemoNos = "";
        String not_in_condition = "";
        Cursor c5 = db.rawQuery("SELECT memo_no FROM credit_collections where outlet_id ='" + TempData.OutletID + "' and due_amount>'0.0'");
        if (c5 != null) {
            if (c5.moveToFirst()) {
                do {
                    String memo_no2 = c5.getString(0);
                    Log.e("memo_no2: ", memo_no2);
                    memo_no1 = memo_no1 + "," + memo_no2;
                    Log.e("memo_no1 ", "memo_no1: " + memo_no1);
                    //Toast.makeText(SalesOrderDetailsActivity.this, ""+memo_no1, Toast.LENGTH_SHORT).show();

                } while (c5.moveToNext());
            }
        }

        db.excQuery("DELETE FROM product_boolean_table WHERE outlet_id ='" + TempData
                .OutletID + "'");

        Cursor cd = db.rawQuery(" DELETE FROM product_boolean_table where strftime('%Y/%m/%d', updated_at) < ( strftime('%Y/%m/%d', date('now','-2 day')))");

        //Toast.makeText(SalesOrderDetailsActivity.this, ct.getCount()+"", Toast.LENGTH_SHORT).show();

        if (memo_no1.length() > 1) {
            AllMemoNos = memo_no1.substring(1, memo_no1.length());
            not_in_condition = "AND memo_no NOT IN (" + AllMemoNos + ")";
            Log.e("AllMemoNos ", "AllMemoNos: " + AllMemoNos);
//				Cursor c6 =db.rawQuery("SELECT memo_no FROM memos where outlet_id ='"+TempData.FiscalYearID+"' and memo_date<=date('"+MemosDate+"') "+not_in_condition);
            String QRY = "SELECT memo_no FROM memos where outlet_id ='" + TempData.OutletID + "' and memo_date < (SELECT DATETIME('now', '-40  day')) " + not_in_condition + " and isPushed=1";
            Log.e("QRY ", "QRY " + QRY);
            Cursor c6 = db.rawQuery(QRY);
            if (c6 != null) {
                if (c6.moveToFirst()) {
                    do {
                        String memo_no6 = c6.getString(0);

                        Log.e("memo_no6 ", "memo_no6: " + memo_no6);

                        db.deleteRowOfMemo("memos", memo_no6);
                        db.deleteRowOfMemo("memo_details", memo_no6);
                        db.deleteRowOfMemo("credit_collections", memo_no6);
                        db.deleteRowOfMemo("payments", memo_no6);

                    } while (c6.moveToNext());
                }
            }
        } else {
            String QRY = "SELECT memo_no FROM memos where outlet_id ='" + TempData.OutletID + "' and memo_date < (SELECT DATETIME('now', '-40  day'))" + " and isPushed=1";
            Log.e("QRY ", "QRY " + QRY);
            Cursor c6 = db.rawQuery(QRY);
            if (c6 != null) {
                if (c6.moveToFirst()) {
                    do {
                        String memo_no6 = c6.getString(0);

                        Log.e("memo_no6 ", "memo_no6: " + memo_no6);

                        db.deleteRowOfMemo("memos", memo_no6);
                        db.deleteRowOfMemo("memo_details", memo_no6);
                        db.deleteRowOfMemo("credit_collections", memo_no6);
                        db.deleteRowOfMemo("payments", memo_no6);

                    } while (c6.moveToNext());
                }
            }
        }

    }

    private void tempClean() {
        orderList = Adapter.getAdapterHashMapList();
        for (int k = 0; k < orderList.size(); k++) {

            savePreference("up" + orderList.get(k).get("product_id"), "0");
//			savePreference(TempData.FiscalYearID+orderList.get(k).get("product_id"),"0");
        }
    }


    private void TempBonus() {

        for (int k = 0; k < TempData.TotalBonusProductList.size(); k++) {
            savePreference("bonus" + TempData.TotalBonusProductList.get(k).get("product_id"), "0.0");
            Log.e("TempBonus()", "TempBonus()" + getPreference("bonus" + TempData.TotalBonusProductList.get(k).get("product_id")));
        }
    }

    //---------------Subroto Bonus Product Start-----------------------
	/*String bonus_value="";
	@Override

	protected void onResume() {
		// TODO Auto-generated method stub
		super.onResume();
		int x ;
		Log.e("BonusProductList: ", TempData.TotalBonusProductList.toString());
		Log.e("BonusProductList Size: ", ""+TempData.TotalBonusProductList.toString().length());


		 bonus_value="";
		for(int i=0;i<TempData.TotalBonusProductList.size();i++)
		{
			HashMap<String, String> product_list_map2 = new HashMap<String, String>();

			product_list_map2 = TempData.TotalBonusProductList.get(i);



			Log.e("product_id: ",""+product_list_map2.get("product_id"));
			Log.e("product_name: ",""+product_list_map2.get("product_name"));
			Log.e("quantity: ",""+product_list_map2.get("quantity"));

			String product_name = product_list_map2.get("product_name");
			String quantity = product_list_map2.get("quantity");

			String bonus_value2 = product_name+"("+quantity+")";
			String bonus_value1 = bonus_value+","+bonus_value2;
			bonus_value = bonus_value1.substring(1,bonus_value1.length());
			txtBonus.setText(bonus_value);

		}


	}*/
    //---------------------------------------------------




    private void bonus_show_WithoutDB() {
        Log.e("TotalBonusProductList", " TotalBonusProductList for Sales Order details: " + TempData.TotalBonusProductList);
        String bonus_value1 = "";
        for (int i = 0; i < TempData.TotalBonusProductList.size(); i++) {
            HashMap<String, String> product_list_map2 = new HashMap<String, String>();

            product_list_map2 = TempData.TotalBonusProductList.get(i);

            Log.e("product_id: ", "" + product_list_map2.get("product_id"));
            Log.e("product_name: ", "" + product_list_map2.get("product_name"));
            Log.e("quantity: ", "" + product_list_map2.get("quantity"));

            String product_id = product_list_map2.get("product_id");
            String product_name = getProductName(product_id,product_list_map2.get("product_name"));
            String quantity = product_list_map2.get("quantity");

            String bonus_value2 = product_name + "(" + quantity + ")";
            bonus_value1 = bonus_value1 + "," + bonus_value2;
            String bonus_value = bonus_value1.substring(1, bonus_value1.length());
            txtBonusExtra.setText(bonus_value); //txtBonusExtra = open bonus
            TempData.OpenBonusSave = bonus_value;

        }
    }



    private void bonus_Draft_WithoutDB() {
        Log.e("TotalBonusProductList", " TotalBonusProductList for Sales Order details: " + TempData.TotalBonusProductList);
        String bonus_value1 = "";
        for (int i = 0; i < TempData.TotalBonusProductList.size(); i++) {
            HashMap<String, String> product_list_map2 = new HashMap<String, String>();

            product_list_map2 = TempData.TotalBonusProductList.get(i);


            Log.e("product_id: ", "" + product_list_map2.get("product_id"));
            Log.e("product_name: ", "" + product_list_map2.get("product_name"));
            Log.e("quantity: ", "" + product_list_map2.get("quantity"));

            String product_id = product_list_map2.get("product_id");
            String product_name = product_list_map2.get("product_name");
            String quantity = product_list_map2.get("quantity");


            HashMap<String, String> map = new HashMap<String, String>();
            map.put("outlet_id", TempData.OutletID);
            map.put("product_id", product_id);
            map.put("quantity", quantity);
            map.put("is_draft", "1");
            db.InsertTable(map, "bonus_items");


        }
    }


    private void BonusButtonShow() {
        Runtime.getRuntime().gc();
        double boolean_quantity = 0.0;
        double memo_details_quantity = 0.0;

        ArrayList<HashMap<String, String>> BonusItemListFromDB = new ArrayList<HashMap<String, String>>();
        BonusItemListFromDB.clear();
        Cursor c2 = null;
//            c2 = db.rawQuery("SELECT product_id, product_name, product_type_id FROM products where product_type_id='1'");
//            c2 = db.rawQuery("SELECT product_id, product_name, product_type_id FROM products WHERE price_bonus_start<="+"'2017-11-17'"+" and price_bonus_end >="+"'2017-11-17' and product_type_id='1'");
        c2 = db.rawQuery("SELECT product_id FROM product_history WHERE start_date<=" + "'" + memodate + "'" + " and end_date>=" + "'" + memodate + "' AND is_bonus=1");
        //String query = "SELECT product_id FROM product_history WHERE start_date<="+"'"+memodate+"'"+" and end_date>="+"'"+memodate+"' AND is_bonus=1";
        Log.e("queryoutput","SELECT product_id FROM product_history WHERE start_date<=" + "'" + memodate + "'" + " and end_date>=" + "'" + memodate + "' AND is_bonus=1");
        if (c2 != null) {
            if (c2.moveToFirst()) {
                do {

                    String product_id = c2.getString(0);
					/*String product_name = c2.getString(1);
					String product_type_id = c2.getString(2);*/

                    String EditQuery = " and quantity>0";
                    if (TempData.editMemo.equalsIgnoreCase("true")) {

                        EditQuery = "and quantity>=0";
                    }

                    Cursor c1 = db.rawQuery("SELECT product_id FROM van_stocks  where product_id='" + product_id + "'" + EditQuery);
                    if (c1 != null) {
                        if (c1.moveToFirst()) {
                            do {
                                String productID = c1.getString(0);

								/*Cursor c12 = db.rawQuery("SELECT product_name, product_type_id FROM products WHERE product_id='"+product_id+"'");

								if(c12!=null){
									if(c12.moveToFirst()){
										do{
											product_name = c12.getString(0);
											product_type_id = c12.getString(1);
										}while(c12.moveToNext());
									}
								}*/


								/*c12.close();
								db.close();*/


                                Log.e("~~~~~~~~~~~~~~~~~~~~", "product_id : " + productID);
								/*Log.e("~~~~~~~~~~~~~~~~~~~~", "product_name : "+product_name);
								Log.e("~~~~~~~~~~~~~~~~~~~~", "product_type_id : "+product_type_id);*/

                                HashMap<String, String> product_list_map = new HashMap<String, String>();


                                product_list_map.put("product_id", productID);
								/*product_list_map.put("product_name",product_name);
								product_list_map.put("product_type_id",product_type_id);*/

                                BonusItemListFromDB.add(product_list_map);
                            } while (c1.moveToNext());

							/*c1.close();
							db.close();*/
                        }
                    }


                } while (c2.moveToNext());

				/*c2.close();
				db.close();*/
            }
            Log.e("BonusItemListFromDB--", "BonusItemListFromDB--" + BonusItemListFromDB.toString());

            Log.e("AddBonusBtn", memo_details_quantity + "-" + boolean_quantity
                    + "=" + (memo_details_quantity - boolean_quantity));

            if (BonusItemListFromDB.toString().equalsIgnoreCase("[]")) {
                addBonusBtn.setVisibility(View.GONE);
            } else {
                addBonusBtn.setVisibility(View.VISIBLE);
            }

        }
    }

    private void showAssistToast(String string) {
        String query = "SELECT product_name FROM products WHERE product_id='" + string + "' ";
        Log.e("QUERY_VALUE:", "..............." + "query" + query);
        final Cursor c2 = db.rawQuery(query);
        int count = c2.getCount();
        Log.e("QUERY COUNT:", "..............." + count + "query" + query);
        c2.moveToFirst();
        if (c2 != null && c2.getCount() > 0) {

            runOnUiThread(new Runnable() {

                @Override
                public void run() {

                    Toast.makeText(SalesOrderDetailsActivity.this, c2.getString(0) + " Product Quantity Not Meet The Fraction Salb", Toast.LENGTH_LONG).show();

                }
            });


        }

    }


    private boolean checkAndSetQuantityValidation(double giventQty, String product_id) {

        double actualquantity = giventQty;

        Log.e("floor", actualquantity + " - " + Math.floor(giventQty) + "= " + (actualquantity - Math.floor(giventQty)));
        if (actualquantity == Math.floor(giventQty)) {

            return false;
        } else {

            Cursor c1 = db.rawQuery("select qty_in_base from products where product_id='" + product_id + "'");
            c1.moveToFirst();
            if (c1 != null && c1.getCount() > 0) {

                Double baseUnit = c1.getDouble(0);
                if (baseUnit == 1) {

                    return true;
                }
            }

            if (isFractionSlabExsist(product_id)) {
                double remainder = actualquantity - Math.floor(giventQty);
                DecimalFormat df2 = new DecimalFormat("#.##");

                Cursor c = db.rawQuery("select sales_qty from product_fraction_slab where sales_qty =" + df2.format(remainder) + " and use_for_sale=1 and product_id='" + product_id + "'");
                Log.e("check", "select sales_qty from product_fraction_slab where sales_qty =" + df2.format(remainder) + " and use_for_sale=1 and product_id=23" + c.getCount());
                c.moveToFirst();
                if (c != null && c.getCount() > 0) {

                    return false;

                } else {

                    return true;
                }
            } else {
                return false;
            }

        }

    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        Runtime.getRuntime().gc();
    }

    @Override
    protected void onResume() {
        super.onResume();
        Log.e("onResume", "onResume");
    }

    @Override
    protected void onPause() {
        super.onPause();
        Log.e("onPause", "onPause");
		/*if (TempData.editMemo.equalsIgnoreCase("true")) {
			Log.e("enter_memo_edit", "memo_edit");
			//TempData.BonusShowList.clear();
			TempData.TempBonus.replace(TempData.TempBonus, " ");
		}*/
    }

}
