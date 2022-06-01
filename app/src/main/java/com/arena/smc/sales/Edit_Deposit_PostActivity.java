package com.arena.smc.sales;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;

import com.arena.smc.util.ParentActivity;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.database.Cursor;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.provider.MediaStore;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.view.Window;
import android.view.View.OnClickListener;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.AdapterView.OnItemSelectedListener;
import android.widget.LinearLayout.LayoutParams;
import android.widget.Toast;

public class Edit_Deposit_PostActivity extends ParentActivity implements OnClickListener {

    private Button btnBack, btnHome;
    TextView HeaderTitleTv, CodeNoTv;
    Spinner spInstrumentType, spInstrumentNo, spSalesWeek, spBankBanch, spAccountNo, spIns;
    EditText etSlipNo;
    EditText etDepositAmount, etInstrumentRefNo;
    Button btnSubmit, etInstrumentDate, etSlipDate;

    private SimpleDateFormat dateFormatter;
    int SelectedPos;
    ArrayList<HashMap<String, String>> listInstrumentType;
    ArrayList<HashMap<String, String>> listInstrumentNo;
    ArrayList<HashMap<String, String>> listBankBanch;
    ArrayList<HashMap<String, String>> listBankAccount;

    HashMap<String, String> editMap = new HashMap<String, String>();

    ArrayList<String> InsID = new ArrayList<String>();
    ArrayList<String> InsName = new ArrayList<String>();
    ArrayList<String> Memo_No = new ArrayList<String>();
    String InsID12, Memo_No12;
    ArrayList<String> AccountNO = new ArrayList<String>();

    String _InsID;


    ArrayList<String> SalesWeekID = new ArrayList<String>();
    ArrayList<String> SalesWeekName = new ArrayList<String>();

    String _SalesWeekID;

    ArrayList<String> BankBanchID = new ArrayList<String>();
    ArrayList<String> BankBanchName = new ArrayList<String>();

    String _BankBanchID;


    //	 static final int DATE_PICKER_ID1 = 1111;
//	 static final int DATE_PICKER_ID2 = 2222;
    private DatePickerDialog fromDatePickerDialog;
    private DatePickerDialog toDatePickerDialog;

    private int year1;
    private int month1;
    private int day1;

    private int year2;
    private int month2;
    private int day2;
    List<String> list1, list2, list3, list4;
    private static int RESULT_LOAD_IMAGE = 1;
    String current_instrument_id;
    String previous_instrument_id;
    String deposit_payment_id;
    ArrayList<HashMap<String, String>> DataList = new ArrayList<HashMap<String, String>>();
    ArrayList<String> inst_list = new ArrayList<String>();
    ArrayList<String> paymentid_list = new ArrayList<String>();

    LinearLayout llInstrumentDate, llInsturmentNo;

    String instrumentDate = "";
    String slipDate = "";
    DatabaseHandler db;

    Double totalDiff = 0.0, paymentCheck = 0.0;
    String totalCash, totalCredit;
    String ID, Type;
    int Ty;

    LinearLayout InstrumentRefNoLayout, InsLayout;

    ArrayList<String> InstID = new ArrayList<String>();
    ArrayList<String> InstName = new ArrayList<String>();
    String _InstID;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setContentView(R.layout.post_deposit);
        TextView txtUser = (TextView) findViewById(R.id.txtUser);
        txtUser.setText(getPreference("UserName"));

        Bundle b = getIntent().getExtras();
        ID = b.getString("Id");
        Type = b.getString("Type");

        if (Type.equalsIgnoreCase("CSH")) {
            Ty = 0;
            //previous_instrument_id = "1";
            //previous_instrument_id = editMap.get("instrument_type_id");
            //Toast.makeText(Edit_Deposit_PostActivity.this,
            //"previousid"+previous_instrument_id, Toast
            //.LENGTH_SHORT).show();
        } else {
            Ty = 1;
            //previous_instrument_id = "2";
            //previous_instrument_id = editMap.get("instrument_type_id");
            //Toast.makeText(Edit_Deposit_PostActivity.this,
            //"previousid"+previous_instrument_id, Toast
            //.LENGTH_SHORT).show();
        }
        db = new DatabaseHandler(this);


        HeaderTitleTv = (TextView) findViewById(R.id.txtTitleName);
        CodeNoTv = (TextView) findViewById(R.id.txtSOCode);
        llInstrumentDate = (LinearLayout) findViewById(R.id.llInstrumentDate);
        llInsturmentNo = (LinearLayout) findViewById(R.id.llInsturmentNo);

        HeaderTitleTv.setText("Edit Post Deposit");
        CodeNoTv.setText("SO Code");
        initiateButtons(btnBack, R.id.btn_back);
        initiateButtons(btnHome, R.id.btn_home);

        TextView SlipNoTV = (TextView) findViewById(R.id.SlipNoTV);
        addAsMandetory(SlipNoTV, "Reference No:");

        TextView DepositAmountTV = (TextView) findViewById(R.id.DepositAmountTV);
        addAsMandetory(DepositAmountTV, "Deposit Amount:");

        TextView InstrumentTypeTV = (TextView) findViewById(R.id.InstrumentTypeTV);
        addAsMandetory(InstrumentTypeTV, "Instrument Type:");


        TextView SalesWeekTV = (TextView) findViewById(R.id.SalesWeekTV);
        addAsMandetory(SalesWeekTV, "Sales Week:");

        TextView BankBanchTV = (TextView) findViewById(R.id.BankBanchTV);
        addAsMandetory(BankBanchTV, "Bank Banch:");


        DisplayMetrics dm = new DisplayMetrics();
        getWindowManager().getDefaultDisplay().getMetrics(dm);
        int width = dm.widthPixels / 15;

        ScrollView layout = (ScrollView) findViewById(R.id.layoutBg12);
        LayoutParams params = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT);
        params.setMargins(width, 0, width, 0);
        layout.setLayoutParams(params);


        EditInformation();
        ViewInitalizationAndAction();


    }


    private void ViewInitalizationAndAction() {
        // TODO Auto-generated method stub
        spInstrumentType = (Spinner) findViewById(R.id.spInstrumentType);
        spInstrumentNo = (Spinner) findViewById(R.id.spInstrumentNo);
        spSalesWeek = (Spinner) findViewById(R.id.spSalesWeek);
        spBankBanch = (Spinner) findViewById(R.id.spBankBanch);
        spAccountNo = (Spinner) findViewById(R.id.spAccountNo);
        spIns = (Spinner) findViewById(R.id.InsSp);

//		spInstrumentType.setEnabled(false);

        etInstrumentDate = (Button) findViewById(R.id.etInstrumentDate);
        etSlipNo = (EditText) findViewById(R.id.etSlipNo);
        etSlipDate = (Button) findViewById(R.id.etSlipDate);
        etDepositAmount = (EditText) findViewById(R.id.etDepositAmount);
        etInstrumentRefNo = (EditText) findViewById(R.id.etInstrumentRefNo);

        InsLayout = (LinearLayout) findViewById(R.id.InsLayout);
        InstrumentRefNoLayout = (LinearLayout) findViewById(R.id.InstrumentRefNoLayout);

        btnSubmit = (Button) findViewById(R.id.btnSubmit);

        listInstrumentType = db.AllDataFromTableForInstrumentType("instrument_type");
        //listInstrumentNo=db.AllDataFromTable("instrument_no");
//		listSalesWeek=db.AllDataFromTable("sales_weeks");
//		listBankBanch=db.AllDataFromTable("bank_banch");


        Log.e("deposit_amount: ", "deposit_amount: " + editMap.get("deposit_amount"));

        etInstrumentDate.setText(editMap.get("instrument_date"));
        etSlipNo.setText(editMap.get("deposit_slip_no"));
        etInstrumentRefNo.setText(editMap.get("instrument_ref_no"));
//		etSlipDate.setText(DateFormatedConverter(editMap.get("deposit_slip_date")));
        etSlipDate.setText(editMap.get("deposit_date"));

        dateFormatter = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        setDateTimeField();

        SalesWeek_TableParse();
        BankTableParse();
        Ins_TableParse();

//		list1.add("Select Instrument Type"); 
        list1 = new ArrayList<String>();
        for (int i = 0; i < listInstrumentType.size(); i++) {
            HashMap<String, String> map = listInstrumentType.get(i);
            list1.add(map.get("name"));
        }

        ArrayAdapter<String> dataAdapter1 = new ArrayAdapter<String>(this,
                R.layout.spinner_text, list1);
        dataAdapter1.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spInstrumentType.setAdapter(dataAdapter1);
        spInstrumentType.setSelection(Ty);


//		Log.e("BankBanch:", listBankBanch.toString());
        Log.e("SO:", getPreference("SO"));


        spIns.setOnItemSelectedListener(new OnItemSelectedListener() {

            @Override
            public void onItemSelected(AdapterView<?> arg0, View arg1, int arg2,
                                       long arg3) {
                // TODO Auto-generated method stub

                _InstID = InstID.get(arg2);
                Log.e("-----", "_InstID: " + _InstID);
//				_InstID = InstID.get(InsSp.getSelectedItemPosition()).get(arg2);


            }

            @Override
            public void onNothingSelected(AdapterView<?> arg0) {
                // TODO Auto-generated method stub

            }
        });


        spInstrumentType.setOnItemSelectedListener(new OnItemSelectedListener() {

            @Override
            public void onItemSelected(AdapterView<?> arg0, View arg1,
                                       int arg2, long arg3) {

                if (Ty == 0) {
                    totalCash = String.format("%.2f", Double.parseDouble(editMap.get("deposit_amount")));
                    ;
                    totalCredit = "0.0";
                } else {
                    totalCash = "0.0";
                    totalCredit = String.format("%.2f", Double.parseDouble(editMap.get("deposit_amount")));
                }

                // TODO Auto-generated method stub

                String spInstrumentType = "" + list1.get(arg2);

                Log.e("", "RRRRRRRRRRRRRR   " + spInstrumentType);


                if (spInstrumentType.equals("Instrument")) {
                    current_instrument_id = "2";
                    //Toast.makeText(Edit_Deposit_PostActivity.this, ""+current_instrument_id,
                    //	 Toast.LENGTH_SHORT).show();
                    etDepositAmount.setEnabled(false);
                    etDepositAmount.setText("");
                    llInstrumentDate.setVisibility(View.VISIBLE);
                    llInsturmentNo.setVisibility(View.VISIBLE);
                    inst_list.clear();
                    DataList.clear();
                    InsLayout.setVisibility(View.GONE);
                    InstrumentRefNoLayout.setVisibility(View.GONE);

                    //String test = String.format("%.2f",Double.parseDouble(editMap.get("deposit_amount")));
                    //	Toast.makeText(Edit_Deposit_PostActivity.this, ""+test, Toast.LENGTH_SHORT).show();


                    String query = "SELECT _id, instrument_no_id, memo_no ,memo_value,payment," +
                            "payment_id" +
                            " FROM instrument_no WHERE isUsed=0";
                    Log.e("query:", query);

                    Cursor c1 = db.rawQuery(query);
                    Log.e("Coursor Count:", "" + c1.getCount());
                    if (c1 != null) {
                        if (c1.moveToFirst()) {
                            do {
                                HashMap<String, String> map = new HashMap<String, String>();
                                map.put("ID", c1.getString(0));
                                map.put("instrument_no_id", c1.getString(1));
                                map.put("memo_no", c1.getString(2));
                                map.put("memo_value", c1.getString(3));
                                map.put("payment", c1.getString(4));
                                map.put("payment_id", c1.getString(5));

                                Log.e("ID", c1.getString(0));
                                Log.e("instrument_no_id", c1.getString(1));
                                Log.e("memo_no", c1.getString(2));
                                Log.e("memo_value", c1.getString(3));
                                Log.e("payment", c1.getString(4));
                                Log.e("payment_id", c1.getString(5));

                                Log.e("testsp,,,,,,,,", c1.getString(1));

                                inst_list.add(c1.getString(1));
                                paymentid_list.add(c1.getString(5));
                                DataList.add(map);
                                Memo_No.add(c1.getString(2));
                                //c1.close();

                            } while (c1.moveToNext());
                        }
                    }

                    String query_deposit_insrument_no = "SELECT inn._id, inn.instrument_no_id, " +
                            "inn.memo_no ," +
                            "inn.memo_value,inn.payment,inn.payment_id FROM deposits dp inner join " +
                            "instrument_no " +
                            "inn on inn" +
                            ".payment_id=dp.payment_id WHERE dp._id=" + editMap.get("_id");

                    Log.e("cursor_deent_no", query_deposit_insrument_no);

                    Cursor cursor_deposit_insrument_no = db.rawQuery(query_deposit_insrument_no);
                    cursor_deposit_insrument_no.moveToFirst();

                    Log.e("size", cursor_deposit_insrument_no.getCount() + "");

                    if (cursor_deposit_insrument_no != null && cursor_deposit_insrument_no.getCount
                            () > 0) {

                        do {
                            cursor_deposit_insrument_no.getString(4);
                            HashMap<String, String> map = new HashMap<String, String>();
                            map.put("ID", cursor_deposit_insrument_no.getString(0));
                            map.put("instrument_no_id", cursor_deposit_insrument_no.getString(1));
                            map.put("memo_no", cursor_deposit_insrument_no.getString(2));
                            map.put("memo_value", cursor_deposit_insrument_no.getString(3));
                            map.put("payment", cursor_deposit_insrument_no.getString(4));
                            map.put("payment_id", cursor_deposit_insrument_no.getString(5));


                            Log.e("ID", cursor_deposit_insrument_no.getString(0));
                            Log.e("instrument_no_id", cursor_deposit_insrument_no.getString(1));
                            Log.e("memo_no", cursor_deposit_insrument_no.getString(2));
                            Log.e("memo_value", cursor_deposit_insrument_no.getString(3));
                            Log.e("payment", cursor_deposit_insrument_no.getString(4));
                            Log.e("payment_id", cursor_deposit_insrument_no.getString(5));

                            inst_list.add(cursor_deposit_insrument_no.getString(1));
                            paymentid_list.add(cursor_deposit_insrument_no.getString(5));
                            Memo_No.add(cursor_deposit_insrument_no.getString(2));
                            DataList.add(map);

                        } while (cursor_deposit_insrument_no.moveToNext());


                    }


                    //etDepositAmount.setText( editMap.get("deposit_amount"));
                    ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(Edit_Deposit_PostActivity.this, R.layout.spinner_text, inst_list);
                    dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                    spInstrumentNo.setAdapter(dataAdapter);

                    Log.e("mapval", "........" + editMap.get("payment_id"));

                    SelectedPos = paymentid_list.indexOf(editMap.get("payment_id"));
                    Log.e("selectedPosition", SelectedPos + "");
                    spInstrumentNo.setSelection(SelectedPos);
                    // Memo_No12 = Memo_No.get(SelectedPos);
                    Log.e("selectedPosition", SelectedPos + "     " + Memo_No12);
                    for (int t = 0; t < inst_list.size(); t++) {
                        Log.e("inst_list", inst_list.get(t).toString());
                    }

                    for (int t = 0; t < paymentid_list.size(); t++) {
                        Log.e("inst_list", paymentid_list.get(t).toString());
                    }


                } else {

                    current_instrument_id = "1";
                    //Toast.makeText(Edit_Deposit_PostActivity.this, ""+current_instrument_id,
                    //	Toast.LENGTH_SHORT).show();
                    etDepositAmount.setEnabled(true);
//					etDepositAmount.setText(editMap.get("deposit_amount"));
                    etDepositAmount.setText(totalCash);
                    llInstrumentDate.setVisibility(View.GONE);
                    llInsturmentNo.setVisibility(View.GONE);
                    InsLayout.setVisibility(View.VISIBLE);
                    InstrumentRefNoLayout.setVisibility(View.VISIBLE);
                    instrument_TableParse();

					/*Double totalPayment = 0.0;
					Double totalDeposit =0.0;

//					Cursor paymentCursor=db.rawQuery("SELECT SUM(P.paid_amount) as paid_amount FROM payments P where P.collect_date="+"'"+getCurrentDate()+"' AND P.inst_type=1 GROUP BY P.inst_type");
//					Cursor paymentCursor=db.rawQuery("SELECT SUM(P.paid_amount) as paid_amount FROM payments P where P.inst_type=1 AND P.is_pushed=='0' GROUP BY P.inst_type");
					Cursor paymentCursor=db.rawQuery("SELECT SUM(P.paid_amount) as paid_amount FROM payments P where P.inst_type=1 GROUP BY P.inst_type");
					Log.e("Count",""+paymentCursor.getCount());
					if (paymentCursor != null) {
						if (paymentCursor.moveToFirst()) {
							do {
								String paid_amount = paymentCursor.getString(paymentCursor.getColumnIndex("paid_amount"));
								totalPayment=Double.parseDouble(paid_amount);
								Log.e("---totalPayment---", ""+totalPayment);



							} while (paymentCursor.moveToNext());
						}
					}
					paymentCursor.close();

//					Cursor depositCursor=db.rawQuery("SELECT SUM(D.deposit_amount) as deposit_amount FROM deposits D where D.deposit_date="+"'"+getCurrentDate()+"' AND D.instrument_type_id=1 GROUP BY D.instrument_type_id");
//					Cursor depositCursor=db.rawQuery("SELECT SUM(D.deposit_amount) as deposit_amount FROM deposits D where D.instrument_type_id=1 AND D.isPushed=='0' GROUP BY D.instrument_type_id");
					Cursor depositCursor=db.rawQuery("SELECT SUM(D.deposit_amount) as deposit_amount FROM deposits D where D.instrument_type_id=1 GROUP BY D.instrument_type_id");

					Log.e("Count",""+depositCursor.getCount());
					if (depositCursor != null) {
						if (depositCursor.moveToFirst()) {
							do {


								String deposit_amount = depositCursor.getString(depositCursor.getColumnIndex("deposit_amount"));
								totalDeposit=Double.parseDouble(deposit_amount);
								Log.e("---totalDeposit---", ""+totalDeposit);

							} while (depositCursor.moveToNext());
						}
					}
					depositCursor.close();

					totalDiff = Math.abs(totalPayment - totalDeposit);
					etDepositAmount.setText(totalDiff+"");
					Log.e("---totalDiff---", ""+totalDiff);

					llInstrumentDate.setVisibility(View.GONE);
					 llInsturmentNo.setVisibility(View.GONE);

					//Ins_TableParse();
					 inst_list.clear();DataList.clear();
						ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(Edit_Deposit_PostActivity.this,R.layout.spinner_text, inst_list);
						dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
						spInstrumentNo.setAdapter(dataAdapter);

					int SelectedPos=InsID.indexOf(editMap.get("instrument_no_id"));
					spInstrumentNo.setSelection(SelectedPos);*/
                }

            }

            @Override
            public void onNothingSelected(AdapterView<?> arg0) {
                // TODO Auto-generated method stub

            }
        });


        spInstrumentNo.setOnItemSelectedListener(new OnItemSelectedListener() {

            @Override
            public void onItemSelected(AdapterView<?> arg0, View arg1, int arg2,
                                       long arg3) {
                // TODO Auto-generated method stub
                InsID12 = inst_list.get(arg2);

                Log.e("Instrumennt_id", InsID12);
                Memo_No12 = Memo_No.get(arg2);
                Log.e("selectedmemo_nosp", Memo_No12);
                SelectedPos = arg2;

                String d = roundTwoDecimals(Double.parseDouble(DataList.get(arg2).get("payment")));

                paymentCheck = Double.parseDouble(d);
                etDepositAmount.setText(String.valueOf(d));

            }

            @Override
            public void onNothingSelected(AdapterView<?> arg0) {
                // TODO Auto-generated method stub

            }
        });
		/*new Handler().postDelayed(new Runnable() {
			@Override
			public void run() {
				Memo_No12 = editMap.get("memo_no");
			}
		},100);*/

        //Log.e("memo_nosp",Memo_No12+" "+SelectedPos);
        spSalesWeek.setOnItemSelectedListener(new OnItemSelectedListener() {

            @Override
            public void onItemSelected(AdapterView<?> arg0, View arg1, int arg2,
                                       long arg3) {
                // TODO Auto-generated method stub
                _SalesWeekID = SalesWeekID.get(arg2);

                savePreference("SalesWeekID", _SalesWeekID);

            }

            @Override
            public void onNothingSelected(AdapterView<?> arg0) {
                // TODO Auto-generated method stub

            }
        });

        spBankBanch.setOnItemSelectedListener(new OnItemSelectedListener() {

            @Override
            public void onItemSelected(AdapterView<?> arg0, View arg1, int arg2,
                                       long arg3) {
                // TODO Auto-generated method stub
                _BankBanchID = BankBanchID.get(arg2);

            }

            @Override
            public void onNothingSelected(AdapterView<?> arg0) {
                // TODO Auto-generated method stub

            }
        });
		
		/* list3 = new ArrayList<String>();
		for(int i=0;i<listSalesWeek.size();i++)
		{
			HashMap<String, String> map=listSalesWeek.get(i);
			list3.add(map.get("name"));
		}
		
		ArrayAdapter<String> dataAdapter3 = new ArrayAdapter<String>(this,
			R.layout.spinner_text, list3);
		dataAdapter3.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
		spSalesWeek.setAdapter(dataAdapter3);*/
//.......................................................................................		
//		list4.add("Select Bank Banch"); 
		/* list4 = new ArrayList<String>();
		for(int i=0;i<listBankBanch.size();i++)
		{
			HashMap<String, String> map=listBankBanch.get(i);
			list4.add(map.get("name"));
		}
		
		ArrayAdapter<String> dataAdapter4 = new ArrayAdapter<String>(this,
			R.layout.spinner_text, list4);
		dataAdapter4.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
		spBankBanch.setAdapter(dataAdapter4);*/

        final Calendar c = Calendar.getInstance();
        year1 = c.get(Calendar.YEAR);
        month1 = c.get(Calendar.MONTH);
        day1 = c.get(Calendar.DAY_OF_MONTH);

        String day = "", month = "";
        if (day1 < 10)
            day = "0" + String.valueOf(day1);
        else
            day = String.valueOf(day1);
        if (month1 + 1 < 10)
            month = "0" + String.valueOf(month1 + 1);
        else
            month = String.valueOf(month1 + 1);
        Log.e("day", "Day" + String.valueOf(day));
        Log.e("month", String.valueOf(month));
        instrumentDate = new StringBuilder().append(year1)
                .append("-").append(month).append("-").append(day)
                .append(" ").toString();
        slipDate = new StringBuilder().append(year1)
                .append("-").append(month).append("-").append(day)
                .append(" ").toString();

        etInstrumentDate.setText(DateFormatedConverter(instrumentDate));
//		   etSlipDate.setText(DateFormatedConverter(instrumentDate));
		
		/*etInstrumentDate.setOnClickListener(new OnClickListener() {
			
			@Override
			public void onClick(View v) {
				
				// TODO Auto-generated method stub
				   final Calendar c = Calendar.getInstance();
			        year1  = c.get(Calendar.YEAR);
			        month1 = c.get(Calendar.MONTH);
			        day1   = c.get(Calendar.DAY_OF_MONTH);
				    showDialog(DATE_PICKER_ID1);
			}
		});*/
		
		/*etSlipDate.setOnClickListener(new OnClickListener() {
			
			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub
				final Calendar c = Calendar.getInstance();
		        year2  = c.get(Calendar.YEAR);
		        month2 = c.get(Calendar.MONTH);
		        day2   = c.get(Calendar.DAY_OF_MONTH);
			    showDialog(DATE_PICKER_ID2);
			}
		});*/

        Button buttonLoadImage = (Button) findViewById(R.id.Browsebtn);

        buttonLoadImage.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View arg0) {

                Intent i = new Intent(
                        Intent.ACTION_PICK,
                        MediaStore.Images.Media.EXTERNAL_CONTENT_URI);

                startActivityForResult(i, RESULT_LOAD_IMAGE);
            }
        });


        btnSubmit.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View v) {
                // TODO Auto-generated method stub


                try {
                    Memo_No12 = Memo_No.get(spInstrumentNo.getSelectedItemPosition());
                    Log.e("Selected_position", SelectedPos + " " + Memo_No12);
                } catch (Exception e) {
                    e.printStackTrace();
                }

                if (CheckValidation()) {
//					btnSubmit.setEnabled(false);
                    String ids = editMap.get("_id");
                    //Toast.makeText(Edit_Deposit_PostActivity.this, ""+ids, Toast.LENGTH_SHORT)
                    //		.show();


                    String deposit = "Select * FROM deposits WHERE _id=" + ids;
                    Cursor cursordeposit = db.rawQuery(deposit);
                    Log.e("Coursor Count:", "" + cursordeposit.getCount());
                    if (cursordeposit != null) {
                        if (cursordeposit.moveToFirst()) {
                            do {
                                HashMap<String, String> map = new HashMap<String, String>();

                                previous_instrument_id = cursordeposit.getString(3);
                                //map.put("instrument_type", previous_instrument_id);
                                Log.e("previoust_instrument", previous_instrument_id);

                                //current_instrument_id = editMap.get("instrument_type_id");
                                deposit_payment_id = cursordeposit.getString(17);
                                Log.e("currentid", current_instrument_id);


                            } while (cursordeposit.moveToNext());
                        }
                    }


                    //current_instrument_id =

                    //if((spInstrumentType.getSelectedItem().toString().equals("Instrument")) )
                    //2 = instrument 1=Cash
                    if (current_instrument_id.equalsIgnoreCase("2") && previous_instrument_id.equalsIgnoreCase("1")) {
                        Log.e("dipositdata", "1");
                        /** block for cash to instrument**/
                        Log.e("instrument_no:", DataList.get(spInstrumentNo.getSelectedItemPosition()
                        ).get("ID"));

					/* if(Double.parseDouble(etDepositAmount.getText().toString())>paymentCheck)
					{
						Toast.makeText(getApplicationContext(), "Enter Correct Deposit Amount!", Toast.LENGTH_LONG).show();
					}
					else
					{*/

                        //Log.e("memo_no:", Memo_No.get(spInstrumentNo.getSelectedItemPosition()).get("memo_no"));
                        //Log.e("memo_no:", DataList.get(spInstrumentNo.getSelectedItemPosition()).get("memo_no"));

                        if (!etSlipNo.getText().toString().matches("[a-zA-Z0-9 ]*")) {
                            Toast.makeText(getApplicationContext(), "Enter Correct Reference No.!", Toast.LENGTH_LONG).show();
                        } else {
                            Log.e("InstrumentDate: ", "InstrumentDate: " + etInstrumentDate.getText().toString());
                            Log.e("slipDate: ", "slipDate: " + slipDate);

                            HashMap<String, String> map = new HashMap<String, String>();
                            map.put("post_deposit_id", "2");
                            map.put("instrument_type_id", listInstrumentType.get(spInstrumentType.getSelectedItemPosition()).get("id"));
                            map.put("inst_id", "");
                            map.put("instrument_date", etInstrumentDate.getText().toString());
//							map.put("instrument_no_id",DataList.get(spInstrumentNo.getSelectedItemPosition()).get("instrument_no_id") );
                            map.put("instrument_no_id", InsID12);
                            map.put("instrument_ref_no", "");
                            map.put("deposit_slip_no", etSlipNo.getText().toString().trim());
                            map.put("deposit_slip_date", slipDate);
                            map.put("sales_week_id", _SalesWeekID);
                            map.put("deposit_amount", etDepositAmount.getText().toString());
//							map.put("bank_banch_id", listBankBanch.get(spBankBanch.getSelectedItemPosition()).get("id"));
                            map.put("bank_banch_id", _BankBanchID);
                            map.put("so_id", getPreference("SO"));
                            map.put("memo_no", Memo_No12);
                            map.put("isPushed", "0");
                            map.put("payment_id", paymentid_list.get(SelectedPos).toString());
                            map.put("deposit_date", etSlipDate.getText().toString().trim());


                            Log.e("memo_no", Memo_No12);
                            db.UpdateClaim(map, "deposits", "_id", ID);
//							db.InsertTable(map, "deposits");

                            String updateInsturment = "UPDATE instrument_no SET isUsed=1,isPushed=0" +
                                    " WHERE " +
                                    "_id=" + DataList.get(spInstrumentNo.getSelectedItemPosition()).get("ID");
                            Log.e("query", updateInsturment);
                            db.excQuery(updateInsturment);

                            double depositBalance = 0.0;
                            String DepositQuery = "SELECT deposit_balance_amount FROM deposit_balance";
                            Cursor c2 = db.rawQuery(DepositQuery);
                            if (c2 != null) {
                                if (c2.moveToFirst()) {
                                    do {
                                        depositBalance = c2.getDouble(0);

                                    } while (c2.moveToNext());
                                }
                            }

                            Double Total = depositBalance + Double.parseDouble(editMap.get("deposit_amount"));

                            String UpdateDepositBalanceQuery = "UPDATE deposit_balance SET deposit_balance_amount='" + Total + "' WHERE _id=1";
                            Log.e("----", "-UpdateDepositBalanceQuery-" + UpdateDepositBalanceQuery);
                            db.excQuery(UpdateDepositBalanceQuery);

                            startActivity(new Intent(Edit_Deposit_PostActivity.this, EditDepositListActivity_New.class));
                            finish();
//						}
                        }


                    } else if (current_instrument_id.equalsIgnoreCase("1") && previous_instrument_id.equalsIgnoreCase("1")) {
                        /** block for cash to cash**/

                        Log.e("dipositdata", "2");
                        if (!etSlipNo.getText().toString().matches("[a-zA-Z0-9 ]*")) {
                            Toast.makeText(getApplicationContext(), "Enter Correct Reference No.!", Toast.LENGTH_LONG).show();
                        } else {
                            Log.e("InstrumentDate: ", "InstrumentDate: " + etInstrumentDate.getText().toString());
                            Log.e("slipDate: ", "slipDate: " + slipDate);

                            HashMap<String, String> map = new HashMap<String, String>();
                            map.put("post_deposit_id", "2");
                            map.put("instrument_type_id", listInstrumentType.get(spInstrumentType.getSelectedItemPosition()).get("id"));
                            map.put("inst_id", "0");
                            map.put("instrument_date", etInstrumentDate.getText().toString());
//							map.put("instrument_no_id",DataList.get(spInstrumentNo.getSelectedItemPosition()).get("instrument_no_id") );
                            map.put("instrument_no_id", "");
                            map.put("instrument_ref_no", "");
                            map.put("deposit_slip_no", etSlipNo.getText().toString().trim());
                            map.put("deposit_slip_date", slipDate);
                            map.put("sales_week_id", _SalesWeekID);
                            map.put("deposit_amount", etDepositAmount.getText().toString());
//							map.put("bank_banch_id", listBankBanch.get(spBankBanch.getSelectedItemPosition()).get("id"));
                            map.put("bank_banch_id", _BankBanchID);
                            map.put("so_id", getPreference("SO"));
                            map.put("memo_no", "0");
                            map.put("isPushed", "0");
                            map.put("deposit_date", etSlipDate.getText().toString().trim());

                            db.UpdateClaim(map, "deposits", "_id", ID);
//							db.InsertTable(map, "deposits");

                            double depositBalance = 0.0;
                            String DepositQuery = "SELECT deposit_balance_amount FROM deposit_balance";
                            Cursor c2 = db.rawQuery(DepositQuery);
                            if (c2 != null) {
                                if (c2.moveToFirst()) {
                                    do {
                                        depositBalance = c2.getDouble(0);

                                    } while (c2.moveToNext());
                                }
                            }

                            Double Total = depositBalance + Double.parseDouble(editMap.get("deposit_amount")) - Double.parseDouble(etDepositAmount.getText().toString());

                            String UpdateDepositBalanceQuery = "UPDATE deposit_balance SET deposit_balance_amount='" + Total + "' WHERE _id=1";
                            Log.e("----", "-UpdateDepositBalanceQuery-" + UpdateDepositBalanceQuery);
                            db.excQuery(UpdateDepositBalanceQuery);


                            startActivity(new Intent(Edit_Deposit_PostActivity.this, EditDepositListActivity_New.class));
                            finish();

                            startActivity(new Intent(Edit_Deposit_PostActivity.this, EditDepositListActivity_New.class));
                            finish();
//						}
                        }


                    } else if (current_instrument_id.equalsIgnoreCase("1") && previous_instrument_id.equalsIgnoreCase("2")) {
                        /** block for instrument to cash**/
                        //Toast.makeText(Edit_Deposit_PostActivity.this, ""+deposit_payment_id,
                        //	Toast
                        //		.LENGTH_SHORT).show();
                        Log.e("dipositdata", "3");
                        if (!etSlipNo.getText().toString().matches("[a-zA-Z0-9 ]*")) {
                            Toast.makeText(getApplicationContext(), "Enter Correct Reference No.!", Toast.LENGTH_LONG).show();
                        } else {
                            Log.e("InstrumentDate: ", "InstrumentDate: " + etInstrumentDate.getText().toString());
                            Log.e("slipDate: ", "slipDate: " + slipDate);

                            HashMap<String, String> map = new HashMap<String, String>();
                            map.put("post_deposit_id", "2");
                            map.put("instrument_type_id", listInstrumentType.get(spInstrumentType.getSelectedItemPosition()).get("id"));
                            map.put("inst_id", "");
                            map.put("instrument_date", etInstrumentDate.getText().toString());
//							map.put("instrument_no_id",DataList.get(spInstrumentNo.getSelectedItemPosition()).get("instrument_no_id") );
                            map.put("instrument_no_id", "");
                            map.put("instrument_ref_no", "");
                            map.put("deposit_slip_no", etSlipNo.getText().toString().trim());
                            map.put("deposit_slip_date", slipDate);
                            map.put("sales_week_id", _SalesWeekID);
                            map.put("deposit_amount", etDepositAmount.getText().toString());
//							map.put("bank_banch_id", listBankBanch.get(spBankBanch.getSelectedItemPosition()).get("id"));
                            map.put("bank_banch_id", _BankBanchID);
                            map.put("so_id", getPreference("SO"));
                            map.put("memo_no", Memo_No12);
                            map.put("isPushed", "0");
                            map.put("payment_id", "");
                            map.put("deposit_date", etSlipDate.getText().toString().trim());

                            db.UpdateClaim(map, "deposits", "_id", ID);
//							db.InsertTable(map, "deposits");

                            String updateInsturment = "UPDATE instrument_no SET isUsed=0,isPushed=0" +
                                    " WHERE " +
                                    "payment_id='" + deposit_payment_id + "'";
                            Log.e("queryupdate", updateInsturment);
                            db.excQuery(updateInsturment);

                            double depositBalance = 0.0;
                            String DepositQuery = "SELECT deposit_balance_amount FROM deposit_balance";
                            Cursor c2 = db.rawQuery(DepositQuery);
                            if (c2 != null) {
                                if (c2.moveToFirst()) {
                                    do {
                                        depositBalance = c2.getDouble(0);

                                    } while (c2.moveToNext());
                                }
                            }


                            Double Total = depositBalance - Double.parseDouble(etDepositAmount.getText().toString());

                            String UpdateDepositBalanceQuery = "UPDATE deposit_balance SET deposit_balance_amount='" + Total + "' WHERE _id=1";
                            Log.e("----", "-UpdateDepositBalanceQuery-" + UpdateDepositBalanceQuery);
                            db.excQuery(UpdateDepositBalanceQuery);


                            startActivity(new Intent(Edit_Deposit_PostActivity.this, EditDepositListActivity_New.class));
                            finish();
//						}
                        }


                    } else {
                        /*block for instrument to instrument*/
                        /// Previous Instrument to Current Instrument
                        //String SelectedPos= spInstrumentNo.getSelectedItem().toString();
                        //Toast.makeText(Edit_Deposit_PostActivity.this, ""+SelectedPos, Toast
                        //	.LENGTH_SHORT)
                        //		.show();
//					 if(Double.parseDouble(etDepositAmount.getText().toString())<=totalDiff)
                        Log.e("dipositdata", "4" + spInstrumentNo.getSelectedItemPosition());
                        if (!etSlipNo.getText().toString().matches("[a-zA-Z0-9- ]*")) {
                            Toast.makeText(getApplicationContext(), "Enter Correct Reference No.!", Toast.LENGTH_LONG).show();
                        } else {
                            Log.e("slipDate: ", "slipDate: " + slipDate);
                            HashMap<String, String> map = new HashMap<String, String>();
                            map.put("post_deposit_id", "1");
                            map.put("instrument_type_id", listInstrumentType.get(spInstrumentType.getSelectedItemPosition()).get("id"));
                            map.put("inst_id", "");
                            map.put("instrument_date", "");
                            map.put("instrument_no_id", InsID12);
                            map.put("instrument_ref_no", etInstrumentRefNo.getText().toString());
                            map.put("deposit_slip_no", etSlipNo.getText().toString().trim());
                            map.put("deposit_slip_date", slipDate);
                            map.put("sales_week_id", _SalesWeekID);
                            map.put("payment_id", paymentid_list.get(SelectedPos).toString());
                            map.put("deposit_amount", etDepositAmount.getText().toString());
//							map.put("bank_banch_id", listBankBanch.get(spBankBanch.getSelectedItemPosition()).get("id"));
                            map.put("bank_banch_id", _BankBanchID);
                            map.put("so_id", getPreference("SO"));
                            map.put("memo_no", Memo_No12);
                            map.put("isPushed", "0");
                            map.put("deposit_date", etSlipDate.getText().toString().trim());
//							db.InsertTable(map, "deposits");
                            db.UpdateClaim(map, "deposits", "_id", ID);


                            String updateInsturment = "UPDATE instrument_no SET isUsed=0,isPushed=0" +
                                    " WHERE " +
                                    "payment_id='" + deposit_payment_id + "'";
                            Log.e("query", updateInsturment);
                            db.excQuery(updateInsturment);

                            updateInsturment = "UPDATE instrument_no SET isUsed=1,isPushed=0" +
                                    " WHERE " +
                                    "_id=" + DataList.get(spInstrumentNo.getSelectedItemPosition()).get("ID");
                            Log.e("query", updateInsturment);
                            db.excQuery(updateInsturment);

                            startActivity(new Intent(Edit_Deposit_PostActivity.this, EditDepositListActivity_New.class));
                            finish();
                        }
					/* else
						 Toast.makeText(getApplicationContext(), "Enter Correct Deposit Amount!", Toast.LENGTH_LONG).show();

*/
                    }


                }
            }
        });

    }


    public Boolean CheckValidation() {
		/*Double deposit_amount = 0.0;
		if(etDepositAmount.getText().toString().length()>0)
		{
			deposit_amount = Double.parseDouble(etDepositAmount.getText().toString());
		}else {
			Toast.makeText(getApplicationContext(), "Enter Deposit Amount!", 500).show();;
			return false;
		}*/


        if (etDepositAmount.getText().toString().length() == 0) {
            Toast.makeText(getApplicationContext(), "Enter Deposit Amount!", Toast.LENGTH_LONG).show();
            ;
            return false;
        }

        if (etSlipNo.getText().toString().length() <= 0) {
            Toast.makeText(getApplicationContext(), "Enter Slip No!", Toast.LENGTH_LONG).show();
            ;
            return false;
        }

        if (spSalesWeek.getSelectedItem().equals("Select Sales Week")) {
            Toast.makeText(getApplicationContext(), "Please Select Sales Week!", Toast.LENGTH_LONG).show();
            ;
            return false;
        }

        if (_BankBanchID.equals("0")) {
            Toast.makeText(getApplicationContext(), "Select Bank Branch!", Toast.LENGTH_LONG).show();
            return false;
        }

        Date currentDate = null, depositDate = null, previousDate = null;

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        try {
            currentDate = sdf.parse(getCurrentDate());
        } catch (ParseException e) {
            e.printStackTrace();
        }
        try {
            depositDate = sdf.parse(etSlipDate.getText().toString());
        } catch (ParseException e) {
            e.printStackTrace();
        }
        try {
            previousDate = sdf.parse(getPrvious3monthsDate());
        } catch (ParseException e) {
            e.printStackTrace();
        }

        if (depositDate.compareTo(currentDate) > 0) {
            Toast.makeText(getApplicationContext(), "Select Correct Date!", Toast.LENGTH_LONG).show();
            return false;
        }


        if (depositDate.compareTo(previousDate) < 0) {
            Toast.makeText(getApplicationContext(), "You can select only current and last 2 months!", Toast.LENGTH_LONG).show();
            return false;
        }


        return true;
    }


    private void Ins_TableParse() {
        InsID.clear();
        InsName.clear();

		
		/*InsID.add("00");
		InsName.add("Select Ins No.");*/

        Cursor c = db.rawQuery("SELECT * FROM instrument_no");
        if (c != null) {
            if (c.moveToFirst()) {
                do {

                    String ins_id = c.getString(c.getColumnIndex("instrument_no_id"));
                    String ins_name = c.getString(c.getColumnIndex("instrument_no_name"));
                    String memo_no = c.getString(c.getColumnIndex("memo_no"));


                    InsID.add(ins_id);
                    InsName.add(ins_name);
                    //Memo_No.add(memo_no);


                } while (c.moveToNext());
            }

			/*ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(Edit_Deposit_PostActivity.this,R.layout.spinner_text, InsID);
			dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
			spInstrumentNo.setAdapter(dataAdapter);*/

            //int SelectedPos=InsID.indexOf(editMap.get("instrument_no_id"));
            //spInstrumentNo.setSelection(SelectedPos);


        }

    }

    private void BankTableParse() {
        BankBanchID.clear();
        BankBanchName.clear();

        BankBanchID.add("0");
        BankBanchName.add("Select Bank Branch");

        Cursor c = db.rawQuery("SELECT * FROM bank_banch");
        if (c != null) {
            if (c.moveToFirst()) {
                do {

                    String bank_banch_id = c.getString(c.getColumnIndex("bank_banch_id"));
                    String bank_banch_name = c.getString(c.getColumnIndex("bank_banch_name"));

                    BankBanchID.add(bank_banch_id);
                    BankBanchName.add(bank_banch_name);

                } while (c.moveToNext());
            }

            ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(Edit_Deposit_PostActivity.this, R.layout.spinner_text, BankBanchName);
            dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spBankBanch.setAdapter(dataAdapter);


            int SelectedPos = BankBanchID.indexOf(editMap.get("bank_banch_id"));
            spBankBanch.setSelection(SelectedPos);
        }

    }

    private void SalesWeek_TableParse() {
        SalesWeekID.clear();
        SalesWeekName.clear();

        SalesWeekID.add("0");
        SalesWeekName.add("Select Sales Week");

        Cursor c = db.rawQuery("SELECT * FROM sales_weeks");
        if (c != null) {
            if (c.moveToFirst()) {
                do {

                    String sales_week_id = c.getString(c.getColumnIndex("sales_week_id"));
                    String sales_week_name = c.getString(c.getColumnIndex("sales_week_name"));

                    SalesWeekID.add(sales_week_id);
                    SalesWeekName.add(sales_week_name);

                } while (c.moveToNext());
            }

            ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(Edit_Deposit_PostActivity.this, R.layout.spinner_text, SalesWeekName);
            dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spSalesWeek.setAdapter(dataAdapter);

            int SelectedPos = SalesWeekID.indexOf(editMap.get("sales_week_id"));
            spSalesWeek.setSelection(SelectedPos);

        }

    }
	
	
	/* @Override
	    protected Dialog onCreateDialog(int id) {
	       
		      if(id==DATE_PICKER_ID1)
		      return new DatePickerDialog(this, pickerListener1, year1, month1,day1);
		      if(id==DATE_PICKER_ID2)
		      return  new DatePickerDialog(this, pickerListener2, year2, month2,day2);
			
		      
		      return null;
			
			
	        
	       
	    }*/
	 
	/* private DatePickerDialog.OnDateSetListener pickerListener1 = new DatePickerDialog.OnDateSetListener() {
		 
	        // when dialog box is closed, below method will be called.
	        @Override
	        public void onDateSet(DatePicker view, int selectedYear,
	                int selectedMonth, int selectedDay) {

	            year1  = selectedYear;
	            month1 = selectedMonth;
	            day1  = selectedDay;

	            String day="",month="";
	            if(day1<10)
	            day="0"+String.valueOf(day1);
	            else
	            day=String.valueOf(day1);
	            if(month1+1<10)
	            	month="0"+String.valueOf(month1+1);
	            else
	            month=String.valueOf(month1+1);
	            Log.e("day","Day"+ String.valueOf(day));
	            Log.e("month", String.valueOf(month));

	            instrumentDate=new StringBuilder().append(year1 )
	                     .append("-").append(month).append("-").append(day)
	                     .append(" ").toString();

			   etInstrumentDate.setText(DateFormatedConverter(instrumentDate));



	     
	           }
	        };*/


    /*private DatePickerDialog.OnDateSetListener pickerListener2 = new DatePickerDialog.OnDateSetListener() {

        // when dialog box is closed, below method will be called.
        @Override
        public void onDateSet(DatePicker view, int selectedYear,
                int selectedMonth, int selectedDay) {




            year2  = selectedYear;
            month2 = selectedMonth;
            day2   = selectedDay;

            String day="",month="";
            if(day2<10)
            day="0"+String.valueOf(day2);
            else
            day=String.valueOf(day2);
            if(month2+1<10)
                month="0"+String.valueOf(month2+1);
            else
            month=String.valueOf(month1+1);
            Log.e("day","Day"+ String.valueOf(day));
            Log.e("month", String.valueOf(month));

            slipDate=new StringBuilder().append(year1 )
                     .append("-").append(month).append("-").append(day)
                     .append(" ").toString();

            etSlipDate.setText(DateFormatedConverter(slipDate));

           }
        };
*/
    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        // TODO Auto-generated method stub
        if (keyCode == KeyEvent.KEYCODE_BACK) {
            Intent idd = new Intent(Edit_Deposit_PostActivity.this, EditDepositListActivity_New.class);
            startActivity(idd);
            finish();
            return true;
        }
        return super.onKeyDown(keyCode, event);

    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == RESULT_LOAD_IMAGE && resultCode == RESULT_OK && null != data) {
            Uri selectedImage = data.getData();
            String[] filePathColumn = {MediaStore.Images.Media.DATA};

            Cursor cursor = getContentResolver().query(selectedImage,
                    filePathColumn, null, null, null);
            cursor.moveToFirst();

            int columnIndex = cursor.getColumnIndex(filePathColumn[0]);
            String picturePath = cursor.getString(columnIndex);
            cursor.close();

            ImageView imageView = (ImageView) findViewById(R.id.BrowseIm);
            imageView.setImageBitmap(BitmapFactory.decodeFile(picturePath));

        }


    }

    public void initiateButtons(Button btn, int id) {
        btn = (Button) findViewById(id);
        btn.setOnClickListener((OnClickListener) this);
    }

    @Override
    public void onClick(View v) {
        // TODO Auto-generated method stub
        if (v.getId() == R.id.btn_back) {

            Intent idd = new Intent(Edit_Deposit_PostActivity.this, EditDepositListActivity_New.class);
            startActivity(idd);
            finish();
        } else if (v.getId() == R.id.btn_home) {
            Intent intent = new Intent(Edit_Deposit_PostActivity.this, MainActivity.class);
            startActivity(intent);
            finish();
        }

        if (v == etSlipDate) {
            fromDatePickerDialog.show();
            // MSC_Products();
        } else if (v == etInstrumentDate) {
            toDatePickerDialog.show();

        }
    }

    public void EditInformation() {

        Cursor c1 = db.rawQuery("SELECT * FROM deposits where _id='" + ID + "'");
        if (c1.getCount() > 0) {
            if (c1.moveToFirst()) {
                do {
                    slipDate = c1.getString(c1.getColumnIndex("deposit_slip_date"));
                    editMap.put("_id", c1.getString(c1.getColumnIndex("_id")));
                    editMap.put("payment_id", c1.getString(c1.getColumnIndex("payment_id")));
                    editMap.put("post_deposit_id", c1.getString(c1.getColumnIndex("post_deposit_id")));
                    editMap.put("instrument_type_id", c1.getString(c1.getColumnIndex("instrument_type_id")));
                    editMap.put("inst_id", c1.getString(c1.getColumnIndex("inst_id")));
                    editMap.put("instrument_date", c1.getString(c1.getColumnIndex("instrument_date")));
                    editMap.put("instrument_no_id", c1.getString(c1.getColumnIndex("instrument_no_id")));
                    editMap.put("instrument_ref_no", c1.getString(c1.getColumnIndex("instrument_ref_no")));
                    editMap.put("deposit_slip_no", c1.getString(c1.getColumnIndex("deposit_slip_no")));
                    editMap.put("deposit_slip_date", c1.getString(c1.getColumnIndex("deposit_slip_date")));
                    editMap.put("memo_no", c1.getString(c1.getColumnIndex("memo_no")));
                    editMap.put("sales_week_id", c1.getString(c1.getColumnIndex("sales_week_id")));
                    editMap.put("deposit_amount", "" + c1.getDouble(c1.getColumnIndex("deposit_amount")));
                    editMap.put("bank_banch_id", c1.getString(c1.getColumnIndex("bank_banch_id")));
                    editMap.put("deposit_date", c1.getString(c1.getColumnIndex("deposit_date")));
//					editMap.put("", c1.getString(c1.getColumnIndex("")));

                } while (c1.moveToNext());
            }
        }

		/*spInstrumentType=(Spinner)findViewById(R.id.spInstrumentType);
		spInstrumentNo=(Spinner)findViewById(R.id.spInstrumentNo);
		spSalesWeek=(Spinner)findViewById(R.id.spSalesWeek);
		spBankBanch=(Spinner)findViewById(R.id.spBankBanch);
		spAccountNo=(Spinner)findViewById(R.id.spAccountNo);


		etInstrumentDate=(Button)findViewById(R.id.etInstrumentDate);
		etSlipNo=(EditText)findViewById(R.id.etSlipNo);
		etSlipDate=(Button)findViewById(R.id.etSlipDate);
		etDepositAmount=(EditText)findViewById(R.id.etDepositAmount);*/




		/*if(editMap.get("pharma_type").equalsIgnoreCase("1"))
		{
			RadioButton rb=(RadioButton)findViewById(R.id.rbPharma);
			rb.setChecked(true);
		}
		else
		{
			RadioButton rb=(RadioButton)findViewById(R.id.rbNonPharma);
			rb.setChecked(true);


		}*/

    }

    private void setDateTimeField() {
        etSlipDate.setOnClickListener(this);
        etInstrumentDate.setOnClickListener(this);

        Calendar newCalendar = Calendar.getInstance();
        fromDatePickerDialog = new DatePickerDialog(this, new DatePickerDialog.OnDateSetListener() {

            public void onDateSet(DatePicker view, int year, int monthOfYear, int dayOfMonth) {
                Calendar newDate = Calendar.getInstance();
                newDate.set(year, monthOfYear, dayOfMonth);

                slipDate = dateFormatter.format(newDate.getTime());

//				etSlipDate.setText(DateFormatedConverter(dateFormatter.format(newDate.getTime())));
                etSlipDate.setText(dateFormatter.format(newDate.getTime()));


            }

        }, newCalendar.get(Calendar.YEAR), newCalendar.get(Calendar.MONTH), newCalendar.get(Calendar.DAY_OF_MONTH));

        toDatePickerDialog = new DatePickerDialog(this, new DatePickerDialog.OnDateSetListener() {

            public void onDateSet(DatePicker view, int year, int monthOfYear, int dayOfMonth) {
                Calendar newDate = Calendar.getInstance();
                newDate.set(year, monthOfYear, dayOfMonth);

                etInstrumentDate.setText(DateFormatedConverter(dateFormatter.format(newDate.getTime())));
//				FilteringProduct();

            }

        }, newCalendar.get(Calendar.YEAR), newCalendar.get(Calendar.MONTH), newCalendar.get(Calendar.DAY_OF_MONTH));



	       /* Intent idn = new Intent(SO_TargetActivity.this, SO_TargetActivity.class);
			 startActivity(idn);
			 finish();*/
    }

    private void instrument_TableParse() {
        InstID.clear();
        InstName.clear();

        InstID.add("0");
        InstName.add("Select Inst.Type");

        Cursor c = db.rawQuery("SELECT * FROM instrument_type where instrument_type_id!=1 and instrument_type_id!=2");
        if (c != null) {
            if (c.moveToFirst()) {
                do {

                    String instrument_type_id = c.getString(c.getColumnIndex("instrument_type_id"));
                    String instrument_type_name = c.getString(c.getColumnIndex("instrument_type_name"));

                    InstID.add(instrument_type_id);
                    InstName.add(instrument_type_name);

                } while (c.moveToNext());
            }

            ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(Edit_Deposit_PostActivity.this, R.layout.spinner_text, InstName);
            dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spIns.setAdapter(dataAdapter);

            int SelectedPos = InstID.indexOf(editMap.get("inst_id"));
            spIns.setSelection(SelectedPos);


			/*if(!getPreference("InstID").equalsIgnoreCase("NO PREFERENCE")&&!getPreference("SalesWeekID").equalsIgnoreCase(""))
			{
				int SelectedPos=InstID.indexOf(getPreference("SalesWeekID"));
				Log.e("SalesWeek POS:", ".........."+SelectedPos);
				spSalesWeek.setSelection(SelectedPos);
			}*/

        }

    }
}
