package com.arena.smc.sales;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;

import com.arena.smc.util.ParentActivity;
import com.arena.smc.util.TempData;

import android.R.string;
import android.os.Bundle;
import android.app.Activity;
import android.app.DatePickerDialog;
import android.app.Dialog;
import android.content.Intent;
import android.database.Cursor;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.KeyEvent;
import android.view.Menu;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.Window;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.AdapterView.OnItemSelectedListener;
import android.widget.LinearLayout.LayoutParams;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.Toast;

public class Edit_CreditHistoryPayActivity extends ParentActivity implements  OnClickListener{

    Button SubmitCreditHistoryPayBtn;
    EditText MemoNoEd,MemoValueEd,PaymentAmountEd,InsNoEd,BankBranchEd,CollectDateEd, TaxAmountEd, TaxNoEd;
    Spinner InsTypeSp, BranchSp,InsSp;

    String  memo_no_ ;
    String Type="",ID;


    ArrayList<String> InstID=new ArrayList<String>();
    ArrayList<String> InstName=new ArrayList<String>();

    String _InstID;


    private Button btnBack, btnHome;
    TextView HeaderTitleTv, CodeNoTv;
    EditText DueEd,txtPaid;

    ArrayList<HashMap<String,String>> arrBankBanch=new ArrayList<HashMap<String,String>>();

    Button btnDate;
    private int year1;
    private int month1;
    private int day1;
    static final int DATE_PICKER_ID1 = 1111;

    String date="";

    DatabaseHandler db;
    HashMap<String,String> editMap=new HashMap<String, String>();
    Double DUE=0.0;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setContentView(R.layout.edit_credit_collection);
        TextView txtUser=(TextView)findViewById(R.id.txtUser);
        txtUser.setText(getPreference("UserName"));

        db=new DatabaseHandler(this);

        Bundle b =getIntent().getExtras();

        memo_no_ = b.getString("memo_no");
        Type = b.getString("type");
        ID = b.getString("_id");
        EditInformation();


        HeaderTitleTv = (TextView)findViewById(R.id.txtTitleName);
        CodeNoTv = (TextView)findViewById(R.id.txtSOCode);
        HeaderTitleTv.setText("Credit Collection");
        CodeNoTv.setText(getPreference("FiscalYearID"));
        initiateButtons(btnBack, R.id.btn_back);
        initiateButtons(btnHome, R.id.btn_home);


        TaxAmountEd = (EditText)findViewById(R.id.TexAmountEd2);
        TaxNoEd = (EditText)findViewById(R.id.TaxNoEd2);

        DisplayMetrics dm = new DisplayMetrics();
        getWindowManager().getDefaultDisplay().getMetrics(dm);
        int width=dm.widthPixels/15;


        ScrollView layout = (ScrollView)findViewById(R.id.layoutBg12);
        LayoutParams params = new LayoutParams(LayoutParams.MATCH_PARENT,LayoutParams.MATCH_PARENT);
        params.setMargins(width, 0, width, 0);
        layout.setLayoutParams(params);

        Double paidAmount=0.0;
        Cursor c6=db.rawQuery("SELECT * FROM payments where memo_no='"+memo_no_+"'");
        if(c6.getCount()>0) {
            if (c6.moveToFirst()) {
                do {

                    Double paidAmount1 = c6.getDouble(6);
                    paidAmount = paidAmount+paidAmount1;
                    BigDecimal bd = new BigDecimal(paidAmount).setScale(2, RoundingMode.HALF_UP);
                    paidAmount = bd.doubleValue();


                    Log.e("DUEpaidAmount1","paidAmount1...."+paidAmount1);

                }while(c6.moveToNext());
            }
        }


        Double taxAmount=0.0;
        Cursor c7=db.rawQuery("SELECT SUM(tax_amount) FROM payments where memo_no='"+memo_no_+"'");
        if(c7.getCount()>0) {
            if (c7.moveToFirst()) {
                do {

                    taxAmount = c7.getDouble(0);

                }while(c7.moveToNext());
            }
        }

        if(taxAmount!=0.0)
        {
            DUE = Double.parseDouble(editMap.get("memo_value"))- (paidAmount+taxAmount);
        }
        else
        {
            DUE = Double.parseDouble(editMap.get("memo_value"))- paidAmount;

            Log.e("DUE",editMap.get("memo_value")+"paidAmount " + paidAmount);
        }

       /* Cursor c6=db.rawQuery("SELECT due_amount FROM payments where memo_no='"+memo_no_+"'");
        if(c6.getCount()>0) {
            if (c6.moveToFirst()) {
                do {

                    DUE = c6.getDouble(0);
//                    paidAmount = paidAmount+paidAmount1;

                }while(c6.moveToNext());
            }
        }*/

        MemoNoEd = (EditText)findViewById(R.id.MemoNoEd);
        MemoValueEd = (EditText)findViewById(R.id.MemoValueEd);
        DueEd = (EditText) findViewById(R.id.DueEd);
        PaymentAmountEd = (EditText)findViewById(R.id.PaymentAmountEd);
        InsNoEd = (EditText)findViewById(R.id.InsNoEd);
//		BankBranchEd = (EditText)findViewById(R.id.BankBranchEd);
//        btnDate = (Button)findViewById(R.id.btnDate);
        txtPaid=(EditText)findViewById(R.id.txtPaid);
        InsTypeSp = (Spinner)findViewById(R.id.InsTypeSp);
        InsSp = (Spinner)findViewById(R.id.InsSp);
        BranchSp = (Spinner)findViewById(R.id.BranchSp);
        btnDate=(Button)findViewById(R.id.btnDate);
        MemoNoEd.setText(memo_no_);
        MemoValueEd.setText(editMap.get("memo_value"));

        txtPaid.setEnabled(false);

        PaymentAmountEd.setText(editMap.get("paid_amount"));
        txtPaid.setText("0");
        DueEd.setText(""+DUE);
        DueEd.setEnabled(false);
        InsNoEd.setText(editMap.get("instrument_no"));

        TaxAmountEd.setText(editMap.get("tax_amount"));
        TaxNoEd.setText(editMap.get("tax_no"));

        TextView PaymentAmountTV = (TextView)findViewById(R.id.PaymentAmountTV);
        addAsMandetory(PaymentAmountTV, "Payment Amount:");

        TextView InsTypeTV = (TextView)findViewById(R.id.InsTypeTV);
        addAsMandetory(InsTypeTV, "Type:");

        PaymentAmountEd.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void afterTextChanged(Editable editable) {
            if (editable.toString().length()>0){
               double  pay = Double.parseDouble(editable.toString());

               if (pay>(DUE+Double.parseDouble(editMap.get("paid_amount")))){

                   PaymentAmountEd.setText(DUE+Double.parseDouble(editMap.get("paid_amount"))+"");
               }


            }



            }
        });


      final Calendar c = Calendar.getInstance();
        year1  = c.get(Calendar.YEAR);
        month1 = c.get(Calendar.MONTH);
        day1   = c.get(Calendar.DAY_OF_MONTH);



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

        date=new StringBuilder().append(year1 )
                .append("-").append(month).append("-").append(day)
                .append("").toString();

        btnDate.setText(DateFormatedConverter(editMap.get("collect_date")));

        btnDate.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                showDialog(DATE_PICKER_ID1);
            }
        });


        ArrayList<String> instrumentType=new ArrayList<String>();
        instrumentType.add("Select Instrument");
        instrumentType.add("Cash");
        instrumentType.add("Instrument");


        ArrayList<String> BankBanch=new ArrayList<String>();
        BankBanch.add("Select Banch");
        String query="SELECT *FROM bank_banch";
        Cursor c1=db.rawQuery(query);
        if(c1!=null)
        {
            if(c1.moveToFirst())
            {
                do{
                    HashMap<String,String> map=new HashMap<String,String>();
                    map.put("ID", ""+c1.getString(2));
                    map.put("Name", c1.getString(3));
                    arrBankBanch.add(map);
                    BankBanch.add(c1.getString(3));
                }while(c1.moveToNext());
            }
        }




        ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(Edit_CreditHistoryPayActivity.this,R.layout.spinner_text, BankBanch);
        dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        BranchSp.setAdapter(dataAdapter);

        ArrayAdapter<String> dataAdapter1 = new ArrayAdapter<String>(Edit_CreditHistoryPayActivity.this,R.layout.spinner_text, instrumentType);
        dataAdapter1.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        InsTypeSp.setAdapter(dataAdapter1);

        int SelectedPos=Integer.parseInt(Type);
        InsTypeSp.setSelection(SelectedPos);

        instrument_TableParse();


        InsSp.setOnItemSelectedListener(new OnItemSelectedListener() {

            @Override
            public void onItemSelected(AdapterView<?> arg0, View arg1, int arg2,
                                       long arg3) {
                // TODO Auto-generated method stub

                _InstID = InstID.get(arg2);
                Log.e("-----","_InstID: "+_InstID);
//				_InstID = InstID.get(InsSp.getSelectedItemPosition()).get(arg2);


            }

            @Override
            public void onNothingSelected(AdapterView<?> arg0) {
                // TODO Auto-generated method stub

            }
        });


        InsTypeSp.setOnItemSelectedListener(new OnItemSelectedListener() {

            @Override
            public void onItemSelected(AdapterView<?> arg0, View arg1,
                                       int arg2, long arg3) {
                // TODO Auto-generated method stub

                TextView BranchTV = (TextView)findViewById(R.id.BranchTV);
                LinearLayout InsLayout = (LinearLayout)findViewById(R.id.InsLayout);
                if(String.valueOf(InsTypeSp.getSelectedItemPosition()).equals("2"))
                {

                    addAsMandetory(BranchTV, "Bank Branch:");
                    InsLayout.setVisibility(View.VISIBLE);
                }
                else
                {
                    BranchTV.setText("Bank Branch:");
                    InsLayout.setVisibility(View.GONE);
                }


            }

            @Override
            public void onNothingSelected(AdapterView<?> arg0) {
                // TODO Auto-generated method stub

            }
        });


       /* PaymentAmountEd.addTextChangedListener(new TextWatcher() {

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                // TODO Auto-generated method stub

            }

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count,
                                          int after) {
                // TODO Auto-generated method stub

            }

            @Override
            public void afterTextChanged(Editable s) {

                if(s.length()>0)
                {
                     if(!PaymentAmountEd.getText().toString().equalsIgnoreCase("."))
                     {
                        if(!PaymentAmountEd.getText().toString().equalsIgnoreCase(""))
                        {
                            if(!PaymentAmountEd.getText().toString().equalsIgnoreCase("0"))
                            {
                                float total = Float.parseFloat(MemoValueEd.getText().toString());
                                float due = Float.parseFloat(DueEd.getText().toString());
                                Double payment = Double.parseDouble(PaymentAmountEd.getText().toString());

                                Double paidAmount = 0.0;
                                Cursor c6 = db.rawQuery("SELECT * FROM payments where memo_no='" + memo_no_ + "'");
                                if (c6.getCount() > 0) {
                                    if (c6.moveToFirst()) {
                                        do {

                                            Double paidAmount1 = c6.getDouble(5);
                                            paidAmount = paidAmount + paidAmount1;

                                        } while (c6.moveToNext());
                                    }
                                }

                                Double taxAmount2 = 0.0;
                                Cursor c7 = db.rawQuery("SELECT SUM(tax_amount) FROM payments where memo_no='" + memo_no_ + "'");
                                if (c7.getCount() > 0) {
                                    if (c7.moveToFirst()) {
                                        do {

                                            taxAmount2 = c7.getDouble(0);

                                        } while (c7.moveToNext());
                                    }
                                }

                                Double memo_value2 = Double.parseDouble(editMap.get("memo_value"));
                                Double paid_amount2 = Double.parseDouble(editMap.get("paid_amount"));
                                Double Actual_Paid_Amount = paidAmount - Double.parseDouble(editMap.get("paid_amount"));

                                if (!TaxAmountEd.getText().toString().equalsIgnoreCase("") && taxAmount2 != 0.0) {
                                    Double tax_amount2 = Double.parseDouble(TaxAmountEd.getText().toString());
                                    Double Paymnet_Tax = payment + tax_amount2;
                                    Log.e("Paymnet_Tax ","Paymnet_Tax: "+Paymnet_Tax);

                                    Double PaymnetTax =Actual_Paid_Amount+Paymnet_Tax;
                                    Log.e("PaymnetTax ","PaymnetTax: "+PaymnetTax);
                                    Double DUE2 = memo_value2-PaymnetTax;
                                    Log.e("DUE2 ","DUE2: "+DUE2);

                                    DueEd.setText("" + DUE2);
                                } else if (!TaxAmountEd.getText().toString().equalsIgnoreCase("")) {
                                    Double tax_amount2 = Double.parseDouble(TaxAmountEd.getText().toString());

                                    Double payment_tax = payment + tax_amount2;
                                    Double PaymnetTax = Actual_Paid_Amount+payment_tax;
                                    Double DUE2 = memo_value2-PaymnetTax;
                                    DueEd.setText("" + DUE2);
                                }
                                else if (taxAmount2 != 0.0) {
                                    Double payment_tax = payment + taxAmount2;

                                    Double PaymnetTax = Actual_Paid_Amount+payment_tax;
                                    Double DUE2 = memo_value2-PaymnetTax;
                                    DueEd.setText("" + DUE2);
                                } else {
                                    Double Paymnet_2 = Actual_Paid_Amount+payment;
                                    Double DUE2 = memo_value2-Paymnet_2;
                                    DueEd.setText("" + DUE2);
                                }
                             }
                        }


                    }
                }
            }
        });*/

       /* TaxAmountEd.addTextChangedListener(new TextWatcher() {

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                // TODO Auto-generated method stub

            }

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count,
                                          int after) {
                // TODO Auto-generated method stub

            }

            @Override
            public void afterTextChanged(Editable s) {
                if(s.length()>0) {
                    if (!TaxAmountEd.getText().toString().equalsIgnoreCase("."))
                    {
                        if(!TaxAmountEd.getText().toString().equalsIgnoreCase(""))
                        {
                            if(!TaxAmountEd.getText().toString().equalsIgnoreCase("0"))
                            {
                                Double total = Double.parseDouble(MemoValueEd.getText().toString());
                                Double payment = Double.parseDouble(PaymentAmountEd.getText().toString());

                                Double paidAmount = 0.0;
                                Cursor c6 = db.rawQuery("SELECT * FROM payments where memo_no='" + memo_no_ + "'");
                                if (c6.getCount() > 0) {
                                    if (c6.moveToFirst()) {
                                        do {

                                            Double paidAmount1 = c6.getDouble(5);
                                            paidAmount = paidAmount + paidAmount1;

                                        } while (c6.moveToNext());
                                    }
                                }

                                Double taxAmount22 = 0.0;
                                Cursor c7 = db.rawQuery("SELECT SUM(tax_amount) FROM payments where memo_no='" + memo_no_ + "'");
                                if (c7.getCount() > 0) {
                                    if (c7.moveToFirst()) {
                                        do {

                                            taxAmount22 = c7.getDouble(0);

                                        } while (c7.moveToNext());
                                    }
                                }

                                Log.e("Amount2: ","editMap.get(tax_amount): : "+editMap.get("tax_amount"));
                                Log.e("Amount2: ","taxAmount22 : "+taxAmount22);

                                Double taxAmount2 = 0.0;
                                if(!editMap.get("tax_amount").equalsIgnoreCase(""))
                                {
                                     taxAmount2 = taxAmount22-Double.parseDouble(editMap.get("tax_amount"));

                                }
                                else
                                {
                                    taxAmount2 = taxAmount22;
                                }

                                Log.e("Amount2: ","taxAmount2 : "+taxAmount2);
                                Double Actual_Paid_Amount = paidAmount - Double.parseDouble(editMap.get("paid_amount"));

                                if (!TaxAmountEd.getText().toString().equalsIgnoreCase("")) {
                                    Double tax = Double.parseDouble(TaxAmountEd.getText().toString());
                                    Double Amount2 = Actual_Paid_Amount+payment;
                                    Log.e("Amount2: ","Actual_Paid_Amount+payment: : "+Amount2);

                                    Double Amount3 = Amount2+taxAmount2;

                                    Log.e("Amount3: ","Amount2+taxAmount2:  "+Amount3);

                                    Double Amount = Amount3+tax;
                                    Log.e("Amount3: ","Amount3+tax:  "+Amount);

                                    DueEd.setText(String.valueOf(total - Amount));

                                    Double Amount222 = total-Amount;
                                    Log.e("Amount3: ","total - Amount:  "+Amount222);
                                }
                                else if (taxAmount2!=0.0) {
                                    Double tax = Double.parseDouble(TaxAmountEd.getText().toString());
                                    Double Amount2 = Actual_Paid_Amount+payment;
                                    Log.e("Amount2: ","Amount2: "+Amount2);

                                    Double Amount3 = Amount2+taxAmount2;

                                    Log.e("Amount3: ","Amount3 "+Amount3);

                                    Double Amount = Amount3+tax;
                                    DueEd.setText(String.valueOf(total - Amount));
                                }
                                else
                                {
//                                    Double tax = Double.parseDouble(TaxAmountEd.getText().toString());
                                    DueEd.setText(String.valueOf(total - (Actual_Paid_Amount+payment+taxAmount2)));
                                }

                            }
                        }


                    }
                }

            }
        });*/


        SubmitCreditHistoryPayBtn = (Button)findViewById(R.id.SubmitCreditHistoryPayBtn);

        SubmitCreditHistoryPayBtn.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View v) {
                if (PaymentAmountEd.getText().toString().length()<=0){

                    return;
                }

                // TODO Auto-generated method stub
                String TaxAmount = TaxAmountEd.getText().toString();
                String TaxNo = TaxNoEd.getText().toString();


                Double paidAmount = 0.0;
                Cursor c6 = db.rawQuery("SELECT * FROM payments where memo_no='" + memo_no_ + "' and payment_id!='"+editMap.get("payment_id")+"'");
                if (c6.getCount() > 0) {
                    if (c6.moveToFirst()) {
                        do {

                            Double paidAmount1 = c6.getDouble(5);
                            paidAmount = paidAmount + paidAmount1;

                        } while (c6.moveToNext());
                    }
                }

                Double taxAmount22 = 0.0;
                Cursor c7 = db.rawQuery("SELECT SUM(tax_amount) FROM payments where memo_no='" + memo_no_ + "' and payment_id!='"+editMap.get("payment_id")+"'");
                if (c7.getCount() > 0) {
                    if (c7.moveToFirst()) {
                        do {

                            taxAmount22 = c7.getDouble(0);

                        } while (c7.moveToNext());
                    }
                }


                Double Tax_Amount2=0.0;
                if(!TaxAmount.equalsIgnoreCase(""))
                      Tax_Amount2 = Double.parseDouble(TaxAmount);

                Double Total = paidAmount+taxAmount22+Tax_Amount2+Double.parseDouble(PaymentAmountEd.getText().toString());
                Double memo_value2 = Double.parseDouble(editMap.get("memo_value"));

                Log.e("-----Total-------","Total: "+Total);
               /* if(Total>memo_value2)
                {
                    Toast.makeText(getApplicationContext(), "Enter correct Payment Amount", Toast.LENGTH_LONG).show();
                }
                else
                {*/


                if(checkValidation())
                {
//                    Double DueWithPayment = Double.parseDouble(PaymentAmountEd.getText().toString())+Double.parseDouble(DueEd.getText().toString());


                       // Log.e("hello","........"+InsTypeSp.getSelectedItemPosition());
                    if(InsTypeSp.getSelectedItemPosition()==1)
                    {
                        if(TaxAmount.length()>0)
                        {
                            if (TaxNo.equalsIgnoreCase("")) {
                                Toast.makeText(Edit_CreditHistoryPayActivity.this, "Enter Tax No.", Toast.LENGTH_LONG).show();
                            } else {
                                /*if ((Double.parseDouble(PaymentAmountEd.getText().toString())) > DueWithPayment) {
                                    Toast.makeText(getApplicationContext(), "Enter correct Payment Amount", Toast.LENGTH_LONG).show();
                                } else {*/
                                String NewFlag = "No";
                                String	DepositQuery = "SELECT *FROM deposits where payment_id='"+editMap.get("payment_id")+"'";
                                Cursor c22 =db.rawQuery(DepositQuery);
                                if(c22!=null)
                                {
                                    if(c22.moveToFirst())
                                    {
                                        do{
                                            NewFlag = "Yes";

                                            Log.e("-----------------","---1------InsTypeSp----Yes------"+InsTypeSp.getSelectedItemPosition());
                                        }while(c22.moveToNext());
                                    }
                                }

                                if(NewFlag.equalsIgnoreCase("Yes"))
                                {
                                    DepositCheckBalance();
                                    Log.e("ttt","tttttt");
                                }
                                else
                                {
                                    DepositBalanceCheck();

                                    String PaymentId = PaymentID();

                                    Log.e("--------1---------","---1------InsTypeSp----No------"+InsTypeSp.getSelectedItemPosition());

                                    double tan=0;
                                    String query = "Select sum(paid_amount) as sum from payments WHERE memo_no='" + memo_no_ + "'";
                                    Cursor c10 = db.rawQuery(query);
                                    if(c10!=null && c10.getCount()>0){

                                        c10.moveToFirst();

                                        tan = c10.getDouble(0);

                                        Log.e("tan",tan+".....");

                                    }

                                    Double t = Double.parseDouble(editMap.get("memo_value")) - tan;
                                    Double  due = t - Double.parseDouble(PaymentAmountEd.getText().toString());

                                    Log.e("due","memo_value= " +editMap.get("memo_value")+"\n totalcol="+tan+"\n edit "+PaymentAmountEd.getText().toString());
                                    Log.e("due2","due= "+due+" && due2= "+due);

                                    HashMap<String, String> map = new HashMap<String, String>();
                                    map.put("outlet_id", editMap.get("outlet_id"));
                                    map.put("memo_no", memo_no_);
                                    map.put("memo_value", editMap.get("memo_value"));
                                    map.put("due_amount", ""+due);
                                    map.put("paid_amount", PaymentAmountEd.getText().toString());
                                    map.put("inst_type", String.valueOf(InsTypeSp.getSelectedItemPosition()));
                                    map.put("inst", _InstID);
                                    map.put("bank_branch_id", "");
                                    map.put("collect_date", editMap.get("collect_date"));
                                    map.put("memo_date", editMap.get("memo_date"));
                                    map.put("is_pushed", "0");
                                    map.put("is_credit_collection", "1");
                                    map.put("tax_amount", TaxAmountEd.getText().toString());
                                    map.put("tax_no", TaxNoEd.getText().toString());
                                    map.put("instrument_no", InsNoEd.getText().toString());
                                    //map.put("payment_id", PaymentId);
                                    map.put("payment_id", editMap.get("payment_id"));
                                    db.UpdateClaim(map, "payments", "_id", ID);
                                    double tan1=0;
                                    String query1 = "Select sum(paid_amount) as sum from payments WHERE memo_no='" + memo_no_ + "'";
                                    Cursor c101 = db.rawQuery(query1);
                                    if(c101!=null && c101.getCount()>0){

                                        c101.moveToFirst();

                                        tan1 = c101.getDouble(0);

                                        Log.e("tan",tan1+".....");

                                    }



                                    Double due1 = Double.parseDouble(editMap.get("memo_value")) - tan1;
                                    // Double  due1 = t1 - Double.parseDouble(PaymentAmountEd.getText().toString());

                                    Log.e("due","memo_value= " +editMap.get("memo_value")+"\n totalcol="+tan1+"\n edit "+PaymentAmountEd.getText().toString());
                                    Log.e("due2","due= "+due1+" && due2= ");




                                    String due12 = "0.0";
                                    if(!DueEd.getText().toString().equalsIgnoreCase(""))
                                        due12 = DueEd.getText().toString();

                                    String paid12=PaymentAmountEd.getText().toString();

                                    //db.excQuery("UPDATE credit_collections SET due_amount="+due +" ,paid_amount="+paid12+",isPushed=0 WHERE memo_no='"+memo_no_+"'");

                                    String queryup =  "UPDATE credit_collections SET due_amount=" + due1 + " ,paid_amount=" + tan1 + ",isPushed=0 WHERE memo_no='" + memo_no_ + "'";
                                    db.excQuery(queryup);

                                    Log.e("queryup",queryup);



                                    Log.e("SELECTED iTEM", String.valueOf(InsTypeSp.getSelectedItemPosition()));
                                    Log.e("SELECTED iTEM position:", String.valueOf(InsTypeSp.getSelectedItemPosition()));

                                    db.deleteRowInst("instrument_no", editMap.get("payment_id"));



                                    startActivity(new Intent(Edit_CreditHistoryPayActivity.this, EditCollectedListActivity.class));
                                    finish();
//                                }
                                }
                                }


                        }
                        else
                        {
//                            DepositCheckBalance();

                            if (!TaxNo.equalsIgnoreCase("")) {
                                Toast.makeText(Edit_CreditHistoryPayActivity.this, "You can't enter Tax No. without Tax Amount", Toast.LENGTH_LONG).show();
                            } else {
                               /* if((Double.parseDouble(PaymentAmountEd.getText().toString()))>DueWithPayment)
                                {
                                    Toast.makeText(getApplicationContext(), "Enter correct Payment Amount", Toast.LENGTH_LONG).show();
                                }
                                else
                                {*/
                                String NewFlag = "No";
                                String	DepositQuery = "SELECT *FROM deposits where payment_id='"+editMap.get("payment_id")+"'";
                                Cursor c22 =db.rawQuery(DepositQuery);
                                if(c22!=null)
                                {
                                    if(c22.moveToFirst())
                                    {
                                        do{
                                            NewFlag = "Yes";
                                            Log.e("-----------------","---2------InsTypeSp----Yes------"+InsTypeSp.getSelectedItemPosition());

                                        }while(c22.moveToNext());
                                    }
                                }

                                if(NewFlag.equalsIgnoreCase("Yes"))
                                {
                                    DepositCheckBalance();
                                }
                                else
                                {
                                    DepositBalanceCheck();
                                    String PaymentId = PaymentID();

                                    Log.e("-----------------","---2------InsTypeSp----No------"+InsTypeSp.getSelectedItemPosition());


                                    double tan=0;
                                    String query = "Select sum(paid_amount) as sum from payments WHERE memo_no='" + memo_no_ + "'";
                                    Cursor c10 = db.rawQuery(query);
                                    if(c10!=null && c10.getCount()>0){

                                        c10.moveToFirst();

                                        tan = c10.getDouble(0);

                                        Log.e("tan",tan+".....");

                                    }



                                    Double t = Double.parseDouble(editMap.get("memo_value")) - tan;
                                    Double  due = t - Double.parseDouble(PaymentAmountEd.getText().toString());

                                    HashMap<String,String> map=new HashMap<String,String>();
                                    map.put("outlet_id", editMap.get("outlet_id"));
                                    map.put("memo_no", memo_no_);
                                    map.put("memo_value", editMap.get("memo_value"));
                                    map.put("due_amount", ""+due);
                                    map.put("paid_amount", PaymentAmountEd.getText().toString());
                                    map.put("inst_type", String.valueOf(InsTypeSp.getSelectedItemPosition()));
                                    map.put("inst", _InstID);
                                    map.put("bank_branch_id", "");
                                    map.put("collect_date",editMap.get("collect_date") );
                                    map.put("memo_date",editMap.get("memo_date") );
                                    map.put("is_pushed", "0");
                                    map.put("is_credit_collection", "1");
                                    map.put("tax_amount", TaxAmountEd.getText().toString());
                                    map.put("tax_no", TaxNoEd.getText().toString());
                                    map.put("instrument_no", InsNoEd.getText().toString());
                                    //map.put("payment_id", PaymentId);
                                    map.put("payment_id", editMap.get("payment_id"));
                                    db.UpdateClaim(map, "payments", "_id", ID);

                                    double tan1=0;
                                    String query1 = "Select sum(paid_amount) as sum from payments WHERE memo_no='" + memo_no_ + "'";
                                    Cursor c101 = db.rawQuery(query1);
                                    if(c101!=null && c101.getCount()>0){

                                        c101.moveToFirst();

                                        tan1 = c101.getDouble(0);

                                        Log.e("tan",tan1+".....");

                                    }



                                    Double due1 = Double.parseDouble(editMap.get("memo_value")) - tan1;
                                   // Double  due1 = t1 - Double.parseDouble(PaymentAmountEd.getText().toString());

                                    Log.e("due","memo_value= " +editMap.get("memo_value")+"\n totalcol="+tan1+"\n edit "+PaymentAmountEd.getText().toString());
                                    Log.e("due2","due= "+due1+" && due2= ");




                                    String due12 = "0.0";
                                    if(!DueEd.getText().toString().equalsIgnoreCase(""))
                                        due12 = DueEd.getText().toString();

                                    String paid12=PaymentAmountEd.getText().toString();

                                    //db.excQuery("UPDATE credit_collections SET due_amount="+due +" ,paid_amount="+paid12+",isPushed=0 WHERE memo_no='"+memo_no_+"'");

                                    String queryup =  "UPDATE credit_collections SET due_amount=" + due1 + " ,paid_amount=" + tan1 + ",isPushed=0 WHERE memo_no='" + memo_no_ + "'";
                                    db.excQuery(queryup);

                                    Log.e("queryup",queryup);
                                    Log.e("SELECTED iTEM", String.valueOf(InsTypeSp.getSelectedItemPosition()));
                                    Log.e("SELECTED iTEM position:", String.valueOf(InsTypeSp.getSelectedItemPosition()));

                                    db.deleteRowInst("instrument_no",editMap.get("payment_id"));

                                    startActivity(new Intent(Edit_CreditHistoryPayActivity.this,EditCollectedListActivity.class));
                                    finish();
                                }

                            }

                        }


                    }

                    if(InsTypeSp.getSelectedItemPosition()==2)
                    {
//                        DepositCheckBalance();

                        if(TaxAmount.length()>0)
                        {
                            if (TaxNo.equalsIgnoreCase(""))
                            {
                                Toast.makeText(Edit_CreditHistoryPayActivity.this, "Enter Tax No.", Toast.LENGTH_LONG).show();
                            }
                            else
                                {
                                   /* if((Double.parseDouble(PaymentAmountEd.getText().toString()))>DueWithPayment)
                                    {
                                        Toast.makeText(getApplicationContext(), "Enter correct Payment Amount", Toast.LENGTH_LONG).show();
                                    }
                                    else
                                    {*/
                                   String NewFlag = "No";
                                    String	DepositQuery = "SELECT *FROM deposits where payment_id='"+editMap.get("payment_id")+"'";
                                    Cursor c22 =db.rawQuery(DepositQuery);
                                    if(c22!=null)
                                    {
                                        if(c22.moveToFirst())
                                        {
                                            do{
                                                NewFlag = "Yes";
                                                Log.e("------1-----------","---1------InsTypeSp----Yes------"+InsTypeSp.getSelectedItemPosition());

                                            }while(c22.moveToNext());
                                        }
                                    }

                                    if(NewFlag.equalsIgnoreCase("Yes"))
                                    {
                                        DepositCheckBalance();
                                    }
                                    else
                                    {

                                        Log.e("-----------------","---1------InsTypeSp----No------"+InsTypeSp.getSelectedItemPosition());

                                        DepositBalanceCheck();

                                        String PaymentId = PaymentID();

                                        double tan=0;
                                        String query = "Select sum(paid_amount) as sum from payments WHERE memo_no='" + memo_no_ + "'";
                                        Cursor c10 = db.rawQuery(query);
                                        if(c10!=null && c10.getCount()>0){

                                            c10.moveToFirst();

                                            tan = c10.getDouble(0);

                                            Log.e("tan",tan+".....");

                                        }



                                        Double t = Double.parseDouble(editMap.get("memo_value")) - tan;
                                        Double  due = t - Double.parseDouble(PaymentAmountEd.getText().toString());

                                        HashMap<String,String> map=new HashMap<String,String>();
                                        map.put("outlet_id", editMap.get("outlet_id"));
                                        map.put("memo_no", memo_no_);
                                        map.put("memo_value", editMap.get("memo_value"));
                                        map.put("due_amount", ""+due);
                                        map.put("paid_amount", PaymentAmountEd.getText().toString());
                                        map.put("inst_type", String.valueOf(InsTypeSp.getSelectedItemPosition()));
                                        map.put("inst", _InstID);
                                        map.put("bank_branch_id", "");
                                        map.put("collect_date",editMap.get("collect_date") );
                                        map.put("memo_date",editMap.get("memo_date") );
                                        map.put("is_pushed", "0");
                                        map.put("is_credit_collection", "1");
                                        map.put("tax_amount", TaxAmountEd.getText().toString());
                                        map.put("tax_no", TaxNoEd.getText().toString());
                                        map.put("instrument_no", InsNoEd.getText().toString());
                                        //map.put("payment_id", PaymentId);
                                        map.put("payment_id", editMap.get("payment_id"));
                                        db.UpdateClaim(map, "payments", "_id", ID);

//                                        String due12= DueEd.getText().toString();
                                        double tan1=0;
                                        String query1 = "Select sum(paid_amount) as sum from payments WHERE memo_no='" + memo_no_ + "'";
                                        Cursor c101 = db.rawQuery(query1);
                                        if(c101!=null && c101.getCount()>0){

                                            c101.moveToFirst();

                                            tan1 = c101.getDouble(0);

                                            Log.e("tan",tan1+".....");

                                        }



                                        Double due1 = Double.parseDouble(editMap.get("memo_value")) - tan1;
                                        // Double  due1 = t1 - Double.parseDouble(PaymentAmountEd.getText().toString());

                                        Log.e("due","memo_value= " +editMap.get("memo_value")+"\n totalcol="+tan1+"\n edit "+PaymentAmountEd.getText().toString());
                                        Log.e("due2","due= "+due1+" && due2= ");




                                        String due12 = "0.0";
                                        if(!DueEd.getText().toString().equalsIgnoreCase(""))
                                            due12 = DueEd.getText().toString();

                                        String paid12=PaymentAmountEd.getText().toString();

                                        //db.excQuery("UPDATE credit_collections SET due_amount="+due +" ,paid_amount="+paid12+",isPushed=0 WHERE memo_no='"+memo_no_+"'");

                                        String queryup =  "UPDATE credit_collections SET due_amount=" + due1 + " ,paid_amount=" + tan1 + ",isPushed=0 WHERE memo_no='" + memo_no_ + "'";
                                        db.excQuery(queryup);

                                        Log.e("queryup",queryup);

                                        Log.e("SELECTED iTEM", String.valueOf(InsTypeSp.getSelectedItemPosition()));
                                        Log.e("SELECTED iTEM position:", String.valueOf(InsTypeSp.getSelectedItemPosition()));

                                        String Flag= "0";
                                        Cursor c1=db.rawQuery("SELECT payment_id FROM payments where instrument_no='"+InsNoEd.getText().toString()+"'");
                                        if(c1.getCount()>0) {
                                            if (c1.moveToFirst()) {
                                                do {

                                                    Cursor c2=db.rawQuery("SELECT * FROM instrument_no where payment_id='"+c1.getString(0)+"'");
                                                    if(c2.getCount()>0) {
                                                        if (c2.moveToFirst()) {
                                                            do {

                                                                Flag = "1";

                                                            }while(c2.moveToNext());
                                                        }
                                                    }

                                                }while(c1.moveToNext());
                                            }
                                        }

                                        db.deleteRowInst("instrument_no",editMap.get("payment_id"));
                                        HashMap<String,String> map1=new HashMap<String,String>();
                                        map1.put("instrument_no_id", InsNoEd.getText().toString());
                                        map1.put("instrument_no_name", String.valueOf(InsTypeSp.getSelectedItem()));
                                        map1.put("memo_no",memo_no_ );
                                        map1.put("memo_value", editMap.get("memo_value"));
                                        map1.put("isUsed", "0");
                                        map1.put("payment", PaymentAmountEd.getText().toString());
                                        //map1.put("payment_id", PaymentId);
                                        map1.put("payment_id", editMap.get("payment_id"));
                                        map1.put("isPushed", "0");
                                        db.InsertTable(map1, "instrument_no");

                                        Log.e("instrument_no_table", "Updated!!!!!!");



                                        startActivity(new Intent(Edit_CreditHistoryPayActivity.this,EditCollectedListActivity.class));
                                        finish();
                                    }

//                                    }
                            }

                        }
                        else
                        {
//                            DepositCheckBalance();
                            if (!TaxNo.equalsIgnoreCase("")) {
                                Toast.makeText(Edit_CreditHistoryPayActivity.this, "You can't enter Tax No. without Tax Amount", Toast.LENGTH_LONG).show();
                            }
                            else {
                               /* if((Double.parseDouble(PaymentAmountEd.getText().toString()))>DueWithPayment)
                                {
                                    Toast.makeText(getApplicationContext(), "Enter correct Payment Amount", Toast.LENGTH_LONG).show();
                                }
                                else
                                {*/
                                String NewFlag = "No";
                                String	DepositQuery = "SELECT *FROM deposits where payment_id='"+editMap.get("payment_id")+"'";
                                Cursor c22 =db.rawQuery(DepositQuery);
                                if(c22!=null)
                                {
                                    if(c22.moveToFirst())
                                    {
                                        do{
                                            NewFlag = "Yes";

                                            Log.e("------------2-----","-----2----InsTypeSp------Yes----"+InsTypeSp.getSelectedItemPosition());

                                        }while(c22.moveToNext());
                                    }
                                }

                                if(NewFlag.equalsIgnoreCase("Yes"))
                                {
                                    DepositCheckBalance();
                                }
                                else
                                {

                                    Log.e("----------2-------","----2-----InsTypeSp----No------"+InsTypeSp.getSelectedItemPosition());

                                    DepositBalanceCheck();
                                    String PaymentId = PaymentID();

                                    double tan=0;
                                    String query = "Select sum(paid_amount) as sum from payments WHERE memo_no='" + memo_no_ + "'";
                                    Cursor c10 = db.rawQuery(query);
                                    if(c10!=null && c10.getCount()>0){

                                        c10.moveToFirst();

                                        tan = c10.getDouble(0);

                                        Log.e("tan",tan+".....");

                                    }



                                    Double t = Double.parseDouble(editMap.get("memo_value")) - tan;
                                    Double  due = t - Double.parseDouble(PaymentAmountEd.getText().toString());

                                    HashMap<String,String> map=new HashMap<String,String>();
                                    map.put("outlet_id", editMap.get("outlet_id"));
                                    map.put("memo_no", memo_no_);
                                    map.put("memo_value", editMap.get("memo_value"));
                                    map.put("due_amount", ""+due);
                                    map.put("paid_amount", PaymentAmountEd.getText().toString());
                                    map.put("inst_type", String.valueOf(InsTypeSp.getSelectedItemPosition()));
                                    map.put("inst", _InstID);
                                    map.put("bank_branch_id", "");
                                    map.put("collect_date",editMap.get("collect_date") );
                                    map.put("memo_date",editMap.get("memo_date") );
                                    map.put("is_pushed", "0");
                                    map.put("is_credit_collection", "1");
                                    map.put("tax_amount", TaxAmountEd.getText().toString());
                                    map.put("tax_no", TaxNoEd.getText().toString());
                                    map.put("instrument_no", InsNoEd.getText().toString());
                                    //map.put("payment_id", PaymentId);
                                    map.put("payment_id", editMap.get("payment_id"));
                                    db.UpdateClaim(map, "payments", "_id", ID);
                                    double tan1=0;
                                    String query1 = "Select sum(paid_amount) as sum from payments WHERE memo_no='" + memo_no_ + "'";
                                    Cursor c101 = db.rawQuery(query1);
                                    if(c101!=null && c101.getCount()>0){

                                        c101.moveToFirst();

                                        tan1 = c101.getDouble(0);

                                        Log.e("tan",tan1+".....");

                                    }



                                    Double due1 = Double.parseDouble(editMap.get("memo_value")) - tan1;
                                    // Double  due1 = t1 - Double.parseDouble(PaymentAmountEd.getText().toString());

                                    Log.e("due","memo_value= " +editMap.get("memo_value")+"\n totalcol="+tan1+"\n edit "+PaymentAmountEd.getText().toString());
                                    Log.e("due2","due= "+due1+" && due2= ");




                                    String due12 = "0.0";
                                    if(!DueEd.getText().toString().equalsIgnoreCase(""))
                                        due12 = DueEd.getText().toString();

                                    String paid12=PaymentAmountEd.getText().toString();

                                    //db.excQuery("UPDATE credit_collections SET due_amount="+due +" ,paid_amount="+paid12+",isPushed=0 WHERE memo_no='"+memo_no_+"'");

                                    String queryup =  "UPDATE credit_collections SET due_amount=" + due1 + " ,paid_amount=" + tan1 + ",isPushed=0 WHERE memo_no='" + memo_no_ + "'";
                                    db.excQuery(queryup);

                                    Log.e("queryup",queryup);;

                                    Log.e("SELECTED iTEM", String.valueOf(InsTypeSp.getSelectedItemPosition()));
                                    Log.e("SELECTED iTEM position:", String.valueOf(InsTypeSp.getSelectedItemPosition()));

                                    String Flag= "0";
                                    Cursor c1=db.rawQuery("SELECT payment_id FROM payments where instrument_no='"+InsNoEd.getText().toString()+"'");
                                    if(c1.getCount()>0) {
                                        if (c1.moveToFirst()) {
                                            do {

                                                Cursor c2=db.rawQuery("SELECT * FROM instrument_no where payment_id='"+c1.getString(0)+"'");
                                                if(c2.getCount()>0) {
                                                    if (c2.moveToFirst()) {
                                                        do {

                                                            Flag = "1";

                                                        }while(c2.moveToNext());
                                                    }
                                                }

                                            }while(c1.moveToNext());
                                        }
                                    }

                                    db.deleteRowInst("instrument_no",editMap.get("payment_id"));
                                    HashMap<String,String> map1=new HashMap<String,String>();
                                    map1.put("instrument_no_id", InsNoEd.getText().toString());
                                    map1.put("instrument_no_name", String.valueOf(InsTypeSp.getSelectedItem()));
                                    map1.put("memo_no",memo_no_ );
                                    map1.put("memo_value", editMap.get("memo_value"));
                                    map1.put("isUsed", "0");
                                    map1.put("payment", PaymentAmountEd.getText().toString());
                                    //map1.put("payment_id", PaymentId);
                                    map1.put("payment_id", editMap.get("payment_id"));
                                    map1.put("isPushed", "0");
                                    db.InsertTable(map1, "instrument_no");

                                    Log.e("instrument_no_table", "Updated!!!!!!");


                                /*if(InsTypeSp.getSelectedItemPosition()==1)
                                {
                                    double depositBalance=0.0;
                                    String	DepositQuery = "SELECT deposit_balance_amount FROM deposit_balance";
                                    Cursor c11 =db.rawQuery(DepositQuery);
                                    if(c11!=null)
                                    {
                                        if(c11.moveToFirst())
                                        {
                                            do{
                                                depositBalance =c11.getDouble(0);

                                            }while(c11.moveToNext());
                                        }
                                    }

                                    double DepositBalance2 = depositBalance - Double.parseDouble(editMap.get("paid_amount"));

                                    String Total_depositBalance = roundTwoDecimals(DepositBalance2+Double.parseDouble(PaymentAmountEd.getText().toString()));

                                    String UpdateDepositBalanceQuery="UPDATE deposit_balance SET deposit_balance_amount="+Total_depositBalance+" WHERE _id=1";
                                    Log.e("----", "-UpdateDepositBalanceQuery-"+UpdateDepositBalanceQuery);
                                    db.excQuery(UpdateDepositBalanceQuery);
                                }*/


                                startActivity(new Intent(Edit_CreditHistoryPayActivity.this,EditCollectedListActivity.class));
                                    finish();
                                }
                            }

                        }
                    }

               // }
                }

            }
        });

    }

    public boolean checkValidation()
    {
        if(InsTypeSp.getSelectedItemPosition()==0)
        {
            Toast.makeText(getApplicationContext(), "Select Instument Type!", Toast.LENGTH_LONG).show();
            return false;
        }

        else
        {
            if(InsTypeSp.getSelectedItemPosition()==2)
            {

                /*if(BranchSp.getSelectedItemPosition()==0)
                {
                    Toast.makeText(getApplicationContext(), "Select Banch Name!", Toast.LENGTH_LONG).show();

                    return false;
                }*/

                if(InsNoEd.getText().toString().length()==0)
                {
                    Toast.makeText(getApplicationContext(), "Enter instrument no!", Toast.LENGTH_LONG).show();
                    return false;

                }

            }

        }

        return true;
    }

    @Override
    protected Dialog onCreateDialog(int id) {
        if(id==DATE_PICKER_ID1)
            return new DatePickerDialog(this, myDateListener1, year1, month1,day1);
        return null;


    }

    private DatePickerDialog.OnDateSetListener myDateListener1 = new DatePickerDialog.OnDateSetListener() {
        @Override
        public void onDateSet(DatePicker arg0, int arg1, int arg2, int arg3) {

            int year1  = arg1;
            int  month1 = arg2+1;
            int  day1  = arg3;



            String day="",month="";
            if(day1<10)
                day="0"+String.valueOf(day1);
            else
                day=String.valueOf(day1);
            if(month1<10)
                month="0"+String.valueOf(month1);
            else
                month=String.valueOf(month1);
            Log.e("day","Day"+ String.valueOf(day));
            Log.e("month", String.valueOf(month));

            date=new StringBuilder().append(year1 )
                    .append("-").append(month).append("-").append(day)
                    .append("").toString();

            btnDate.setText(DateFormatedConverter(date));


        }
    };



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
            Intent idd = new Intent(Edit_CreditHistoryPayActivity.this, EditCollectedListActivity.class);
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

            Intent idd = new Intent(Edit_CreditHistoryPayActivity.this, EditCollectedListActivity.class);
            startActivity(idd);
            finish();
        }

        else if(v.getId()==R.id.btn_home){
            Intent intent = new Intent(Edit_CreditHistoryPayActivity.this, MainActivity.class);
            startActivity(intent);
            finish();
        }
    }



    public void EditInformation()
    {

        Cursor c1=db.rawQuery("SELECT * FROM payments where _id='"+ID+"'");
        if(c1.getCount()>0)
        {
            if(c1.moveToFirst())
            {
                do{

                    editMap.put("_id", c1.getString(c1.getColumnIndex("_id")));
                    editMap.put("outlet_id", c1.getString(c1.getColumnIndex("outlet_id")));
                    editMap.put("memo_no", c1.getString(c1.getColumnIndex("memo_no")));
                    editMap.put("memo_value", c1.getDouble(c1.getColumnIndex("memo_value"))+"");
                    editMap.put("due_amount", c1.getDouble(c1.getColumnIndex("due_amount"))+"");
                    Log.e("memo_value",c1.getDouble(c1.getColumnIndex("memo_value"))+" string"+c1.getString(c1.getColumnIndex("memo_value"))+"ID"+ID);
                    editMap.put("paid_amount", c1.getDouble(c1.getColumnIndex("paid_amount"))+"");
                    editMap.put("tax_amount", c1.getString(c1.getColumnIndex("tax_amount")));
                    editMap.put("tax_no", c1.getString(c1.getColumnIndex("tax_no")));
                    editMap.put("inst_type", c1.getString(c1.getColumnIndex("inst_type")));
                    editMap.put("inst", c1.getString(c1.getColumnIndex("inst")));
                    editMap.put("bank_branch_id", c1.getString(c1.getColumnIndex("bank_branch_id")));
                    editMap.put("collect_date", c1.getString(c1.getColumnIndex("collect_date")));
                    editMap.put("memo_date", c1.getString(c1.getColumnIndex("memo_date")));
                    editMap.put("is_credit_collection", c1.getString(c1.getColumnIndex("is_credit_collection")));
                    editMap.put("instrument_no", c1.getString(c1.getColumnIndex("instrument_no")));
                    editMap.put("payment_id", c1.getString(c1.getColumnIndex("payment_id")));
					editMap.put("updated_at", c1.getString(c1.getColumnIndex("updated_at")));

                }while(c1.moveToNext());
            }
        }



        Cursor c2=db.rawQuery("SELECT * FROM instrument_no where payment_id='"+editMap.get("payment_id")+"'");
        if(c2.getCount()>0)
        {
            if(c2.moveToFirst())
            {
                do{

                    editMap.put("instrument_id", c2.getString(c2.getColumnIndex("_id")));
                    editMap.put("instrument_no_id", c2.getString(c2.getColumnIndex("instrument_no_id")));
                    editMap.put("instrument_no_name", c2.getString(c2.getColumnIndex("instrument_no_name")));
                    editMap.put("memo_no", c2.getString(c2.getColumnIndex("memo_no")));
                    editMap.put("memo_value", c2.getDouble(c2.getColumnIndex("memo_value"))+"");
                    editMap.put("payment", c2.getString(c2.getColumnIndex("payment")));
                    editMap.put("payment_id", c2.getString(c2.getColumnIndex("payment_id")));

                }while(c2.moveToNext());
            }
        }

    }

    public String PaymentID() {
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
        date = year1 + "-" + month + "-" + day;


        Log.e("Day", day);
        Log.e("Month", month);
        Log.e("Hour", "" + c.get(c.HOUR_OF_DAY));
        Log.e("Minute", "" + c.get(c.MINUTE));
        Log.e("SECOND", "" + c.get(c.SECOND));

        String Payment_ID = day + month + c.get(c.HOUR_OF_DAY) + c.get(c.MINUTE) + c.get(c.SECOND);
        return Payment_ID;
    }



    private void instrument_TableParse() {
        InstID.clear();
        InstName.clear();

		/*InstID.add("2");
		InstID.add("C");*/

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

            ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(Edit_CreditHistoryPayActivity.this, R.layout.spinner_text, InstName);
            dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            InsSp.setAdapter(dataAdapter);

            int SelectedPos=InstID.indexOf(editMap.get("inst"));
            InsSp.setSelection(SelectedPos);

        }
    }

    public void DepositBalanceCheck()
    {
        if(InsTypeSp.getSelectedItemPosition()==1 && editMap.get("inst_type").equalsIgnoreCase("1"))
        {
            double depositBalance=0.0;
            String	DepositQuery = "SELECT deposit_balance_amount FROM deposit_balance";
            Cursor c1 =db.rawQuery(DepositQuery);
            if(c1!=null)
            {
                if(c1.moveToFirst())
                {
                    do{
                        depositBalance =c1.getDouble(0);

                    }while(c1.moveToNext());
                }
            }

            double DepositBalance2 = depositBalance - Double.parseDouble(editMap.get("paid_amount"));

            String Total_depositBalance = roundTwoDecimals(DepositBalance2+Double.parseDouble(PaymentAmountEd.getText().toString()));

            String UpdateDepositBalanceQuery="UPDATE deposit_balance SET deposit_balance_amount="+Total_depositBalance+" WHERE _id=1";
            Log.e("----", "-UpdateDepositBalanceQuery-"+UpdateDepositBalanceQuery);
            db.excQuery(UpdateDepositBalanceQuery);
        }
        else if(InsTypeSp.getSelectedItemPosition()==2 && editMap.get("inst_type").equalsIgnoreCase("1"))
        {
            double depositBalance=0.0;
            String	DepositQuery = "SELECT deposit_balance_amount FROM deposit_balance";
            Cursor c1 =db.rawQuery(DepositQuery);
            if(c1!=null)
            {
                if(c1.moveToFirst())
                {
                    do{
                        depositBalance =c1.getDouble(0);

                    }while(c1.moveToNext());
                }
            }

            double DepositBalance2 = depositBalance - Double.parseDouble(editMap.get("paid_amount"));

//            String Total_depositBalance = roundTwoDecimals(DepositBalance2+Double.parseDouble(PaymentAmountEd.getText().toString()));

            String UpdateDepositBalanceQuery="UPDATE deposit_balance SET deposit_balance_amount="+roundTwoDecimals(DepositBalance2)+" WHERE _id=1";
            Log.e("----", "-UpdateDepositBalanceQuery-"+UpdateDepositBalanceQuery);
            db.excQuery(UpdateDepositBalanceQuery);
        }
        else if(InsTypeSp.getSelectedItemPosition()==1 && editMap.get("inst_type").equalsIgnoreCase("2"))
        {
            double depositBalance=0.0;
            String	DepositQuery = "SELECT deposit_balance_amount FROM deposit_balance";
            Cursor c1 =db.rawQuery(DepositQuery);
            if(c1!=null)
            {
                if(c1.moveToFirst())
                {
                    do{
                        depositBalance =c1.getDouble(0);

                    }while(c1.moveToNext());
                }
            }

//            double DepositBalance2 = depositBalance - Double.parseDouble(editMap.get("paid_amount"));

            String Total_depositBalance = roundTwoDecimals(depositBalance+Double.parseDouble(PaymentAmountEd.getText().toString()));

            String UpdateDepositBalanceQuery="UPDATE deposit_balance SET deposit_balance_amount="+Total_depositBalance+" WHERE _id=1";
            Log.e("----", "-UpdateDepositBalanceQuery-"+UpdateDepositBalanceQuery);
            db.excQuery(UpdateDepositBalanceQuery);
        }

    }

    public void DepositCheckBalance()
    {
         if(InsTypeSp.getSelectedItemPosition()==2 && editMap.get("inst_type").equalsIgnoreCase("2"))
         {
             double deposite=0.0;
             String	DepositQuery = "SELECT deposit_amount FROM deposits where payment_id='"+editMap.get("payment_id")+"'";
             Cursor c1 =db.rawQuery(DepositQuery);
             if(c1!=null)
             {
                 if(c1.moveToFirst())
                 {
                     do{
                         deposite =c1.getDouble(0);

                     }while(c1.moveToNext());
                 }
             }
             double deposite12 = Math.abs(deposite - Double.parseDouble(PaymentAmountEd.getText().toString()));

             String UpdateDepositQry="UPDATE deposits SET deposit_amount='"+Double.parseDouble(PaymentAmountEd.getText().toString())+"', isPushed='0' where payment_id='"+editMap.get("payment_id")+"'";
             Log.e("----", "-UpdateDepositQry-"+UpdateDepositQry);
             db.excQuery(UpdateDepositQry);


             db.excQuery("UPDATE credit_collections SET due_amount="+deposite12 +" ,paid_amount='"+Double.parseDouble(PaymentAmountEd.getText().toString())+"',isPushed=0 WHERE memo_no='"+memo_no_+"'");

             db.excQuery("UPDATE payments SET " +
                     "due_amount="+deposite12 +" ," +
                     "paid_amount='"+Double.parseDouble(PaymentAmountEd.getText().toString())+"'," +
                     "inst_type='"+String.valueOf(InsTypeSp.getSelectedItemPosition())+"'," +
                     "inst='"+_InstID+"'," +
                     "tax_amount='"+TaxAmountEd.getText().toString()+"'," +
                     "tax_no='"+TaxNoEd.getText().toString()+"'," +
                     "instrument_no='"+InsNoEd.getText().toString()+"'," +
                     " is_pushed=0 " +
                     "WHERE payment_id='"+editMap.get("payment_id")+"'");


//             db.excQuery("UPDATE instrument_no SET instrument_no_name='"+InsNoEd.getText().toString() +"' ,isPushed=0 WHERE memo_no='"+memo_no_+"'");

             db.deleteRowInst("instrument_no",editMap.get("payment_id"));
//             db.deleteRowInst("payments",editMap.get("payment_id"));

             startActivity(new Intent(Edit_CreditHistoryPayActivity.this,EditCollectedListActivity.class));
             finish();
         }

        if(InsTypeSp.getSelectedItemPosition()==1 && editMap.get("inst_type").equalsIgnoreCase("2"))
        {
            double deposite=0.0;
            String	DepositQuery = "SELECT deposit_amount FROM deposits where payment_id='"+editMap.get("payment_id")+"'";
            Cursor c1 =db.rawQuery(DepositQuery);
            if(c1!=null)
            {
                if(c1.moveToFirst())
                {
                    do{
                        deposite =c1.getDouble(0);

                    }while(c1.moveToNext());
                }
            }
            double deposite12 = Math.abs(deposite - Double.parseDouble(PaymentAmountEd.getText().toString()));

            String UpdateDepositQry="UPDATE deposits SET deposit_amount='"+Double.parseDouble(PaymentAmountEd.getText().toString())+"',instrument_type_id='1', isPushed='0' where payment_id='"+editMap.get("payment_id")+"'";
            Log.e("----", "-UpdateDepositQry-"+UpdateDepositQry);
            db.excQuery(UpdateDepositQry);


            db.excQuery("UPDATE credit_collections SET due_amount="+deposite12 +" ,paid_amount='"+Double.parseDouble(PaymentAmountEd.getText().toString())+"',isPushed=0 WHERE memo_no='"+memo_no_+"'");

            db.excQuery("UPDATE payments SET " +
                    "due_amount="+deposite12 +" ," +
                    "paid_amount='"+Double.parseDouble(PaymentAmountEd.getText().toString())+"'," +
                    "inst_type='"+String.valueOf(InsTypeSp.getSelectedItemPosition())+"'," +
                    "inst='"+_InstID+"'," +
                    "tax_amount='"+TaxAmountEd.getText().toString()+"'," +
                    "tax_no='"+TaxNoEd.getText().toString()+"'," +
                    "instrument_no='"+InsNoEd.getText().toString()+"'," +
                    " is_pushed=0 " +
                    "WHERE payment_id='"+editMap.get("payment_id")+"'");


//             db.excQuery("UPDATE instrument_no SET instrument_no_name='"+InsNoEd.getText().toString() +"' ,isPushed=0 WHERE memo_no='"+memo_no_+"'");

            db.deleteRowInst("instrument_no",editMap.get("payment_id"));
//             db.deleteRowInst("payments",editMap.get("payment_id"));

            startActivity(new Intent(Edit_CreditHistoryPayActivity.this,EditCollectedListActivity.class));
            finish();
        }
    }



}
