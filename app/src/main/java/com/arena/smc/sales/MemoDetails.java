package com.arena.smc.sales;

import static com.arena.smc.util.TempData.BPSelected_bonus;
import static com.arena.smc.util.TempData.BPSelected_option_id;
import static com.arena.smc.util.TempData.BPSelected_policy_type;
import static com.arena.smc.util.TempData.BPSelected_product;
import static com.arena.smc.util.TempData.BPSelected_set;
import static com.arena.smc.util.TempData.OutletID;
import static com.arena.smc.util.TempData.PolicySetRelation;
import static com.arena.smc.util.TempData.discount_data;
import static com.arena.smc.util.TempData.policyArrayList;

import android.content.DialogInterface;
import android.content.Intent;
import android.database.Cursor;
import android.database.DatabaseUtils;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.Window;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import com.arena.print.BaseApplication;
import com.arena.print.PrintActivity;
import com.arena.print.PrintActivity1;
import com.arena.smc.HelperClass.BonusTargetHelper;
import com.arena.smc.adaper.AdapterForMemoDetails;
import com.arena.smc.util.ParentActivity;
import com.arena.smc.util.TempData;
import com.google.gson.Gson;

import java.text.DateFormat;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;


public class MemoDetails extends ParentActivity {

    TextView HeaderTitleTv, CodeNoTv;

    ArrayList<HashMap<String, String>> ItemListFromDB = new ArrayList<HashMap<String, String>>();
    ArrayList<HashMap<String, String>> GiftItem = new ArrayList<HashMap<String, String>>();

    AdapterForMemoDetails adapter;
    HashMap<String, String> map;
    TextView txtBonus, txtGift, txtTotal, txtPayment, txtCredit, txtDueChange, txtVat, total_discount, txtdiscount;
    public static String discount_info = "";
    public static String discount_info_display_product = "";
    DatabaseHandler db;
    BonusTargetHelper bonusTargetHelper;
    ArrayList<HashMap<String, String>> Data;
    Double totalvat = 0.0;
    Double vatsum = 0.0;
    //private static BixolonPrinter bxlPrinter = null;
    String tPrice, totalPrice;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setContentView(R.layout.memo_details);
        db = new DatabaseHandler(this);

        //bxlPrinter = new BixolonPrinter(this);
        bonusTargetHelper= new BonusTargetHelper(this);
        TextView txtUser = (TextView) findViewById(R.id.txtUser);
        txtUser.setText(getPreference("UserName"));

        HeaderTitleTv = (TextView) findViewById(R.id.txtTitleName);
        CodeNoTv = (TextView) findViewById(R.id.txtSOCode);

        HeaderTitleTv.setText("Details Sales Report");
        CodeNoTv.setText("SO Code");

        DisplayMetrics dm = new DisplayMetrics();
        getWindowManager().getDefaultDisplay().getMetrics(dm);
        int width = dm.widthPixels / 15;

        txtBonus = (TextView) findViewById(R.id.txtBonus);
        txtGift = (TextView) findViewById(R.id.txtGift);
        txtTotal = (TextView) findViewById(R.id.txtTotal);
        txtVat = (TextView) findViewById(R.id.txtVat);
        txtPayment = (TextView) findViewById(R.id.txtPayment);
        txtCredit = (TextView) findViewById(R.id.txtCredit);
        txtDueChange = (TextView) findViewById(R.id.txtDueChange);
        total_discount = (TextView) findViewById(R.id.total_discount);
        txtdiscount = (TextView) findViewById(R.id.txtdiscount);


        SaleAbleList();
        SaleAbleListForAll();
        Bonus();
        Gift();
        PaymentDetails();

        if (TempData.BonusShowList.toString().equalsIgnoreCase("[]")) {
            txtBonus.setVisibility(View.GONE);
        }

        Button btn_home = (Button) findViewById(R.id.btn_home);
        Button btn_back = (Button) findViewById(R.id.btn_back);
        btn_home.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View v) {
                // TODO Auto-generated method stub
                startActivity(new Intent(MemoDetails.this, MainActivity.class));
                finish();
            }
        });

        btn_back.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View v) {
                // TODO Auto-generated method stub
                startActivity(new Intent(MemoDetails.this, ReportSalesReport.class));
                finish();

            }
        });


        txtBonus.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent idn = new Intent(MemoDetails.this, BonusShowListActivity.class);
                startActivity(idn);
            }
        });


        Button btnDelete = (Button) findViewById(R.id.btnDelete);
        btnDelete.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View v) {
                // TODO Auto-generated method stub
                AlertDialog();
            }
        });

        Button btnPrint = (Button) findViewById(R.id.btnPrint);
        btnPrint.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View v) {
                // TODO Auto-generated method stub

                TempData.SalesMemoNo = TempData.SelectedMemoID;

                Cursor c7 = db.rawQuery("SELECT outlet_id FROM memos where memo_no='" + TempData.SalesMemoNo + "'");
                if (c7.getCount() > 0) {
                    if (c7.moveToFirst()) {
                        do {

                            String outletId = c7.getString(0);

                            Cursor c6 = db.rawQuery("SELECT OC.outlet_category_name FROM outlets O LEFT JOIN outlet_categories OC ON (O.outlet_category_id = OC.outlet_category_id) where outlet_id='" + outletId + "'");
                            if (c6.getCount() > 0) {
                                if (c6.moveToFirst()) {
                                    do {
                                        String outlet_category_name = c6.getString(0);
                                        savePreference("OutletCategoryName", outlet_category_name);

                                    } while (c6.moveToNext());
                                }
                            }


                        } while (c7.moveToNext());
                    }
                }

                //TempData.TempBonus="";
              //  BaseApplication.getInstance().setRtPrinter(null);
                Intent idn = new Intent(MemoDetails.this, PrintActivity1.class);
                idn.putExtra("From", "MemoDetails");
                idn.putExtra("total_price", totalPrice);
                idn.putExtra("received_amt", txtPayment.getText().toString());
                idn.putExtra("flag", TempData.Flag);
                startActivity(idn);
                finishAffinity();
            }
        });

        final Button btnEdit = (Button) findViewById(R.id.btnEdit);

        btnEdit.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View v) {
                btnEdit.setEnabled(false);
                TempData.SalesMemoNo = TempData.SelectedMemoID;
                TempData.SalesMemoNo = TempData.SelectedMemoID;

                Log.e("disable", "disable");
                TempData.editMemo = "true";
                Log.e("editMemo No:", TempData.SalesMemoNo = TempData.SelectedMemoID);

                Cursor c = db.rawQuery("SELECT _id,memo_no, isPushed,outlet_id,memo_date,market_id, from_app, memo_date_time, teritory_id, editable, gross_value,for_memo_delete,memoSync FROM memos where memo_no='" + TempData.SalesMemoNo + "'");
                if (c != null) {

                    Log.e("NOt", "null" + c.getCount());
                    if (c.moveToFirst()) {
                        do {
                            TempData.SelectedMemoID = c.getString(1);
                            TempData.MemoTotalView = c.getString(0);
                            TempData.isPushed = c.getString(2);
                            TempData.OutletID = c.getString(3);
                            TempData.MemoDate = c.getString(4);
                            TempData.MarketID = c.getString(5);
                            TempData.From_App = c.getString(6);
                            TempData.MemoDateTime = c.getString(7);
                            TempData.TeritoryID = c.getString(8);
                            TempData.DayCloseMemoEditable = c.getString(9);
                            TempData.gross_value = c.getString(10);
                            TempData.for_memo_delete = c.getString(11);
                            TempData.MemoSync = c.getString(12);

                            Log.e("FiscalYearID test------", "~~~~~~" + TempData.OutletID);
                            Log.e("MemoTotalView test----", "~~~~~~" + TempData.MemoTotalView);
                            Log.e("----PrimaryID----", "~~~~~~" + TempData.SelectedMemoID);
                            Log.e("----MarketID----", "~~~~~~" + TempData.MarketID);
                            Log.e("----From_App----", "~~~~~~" + TempData.From_App);
                            Log.e("----for_memo_delete----", "~~~~~~" + TempData.for_memo_delete);


                        } while (c.moveToNext());
                    }
                }

                TempData.OutletCatagoryID = getOutletCategory(TempData.OutletID);

                db.excQuery("delete from product_boolean_table where outlet_id='" + TempData.OutletID + "'");
                BPSelected_bonus.clear();
                BPSelected_product.clear();
                BPSelected_set.clear();
                BPSelected_policy_type.clear();
                BPSelected_option_id.clear();
                policyArrayList.clear();
                PolicySetRelation.clear();

                Cursor setzerotoqty = db.rawQuery("SELECT * FROM products ORDER BY product_order ASC");
                if (setzerotoqty != null) {
                    if (setzerotoqty.moveToFirst()) {
                        do {
                            String product_id = setzerotoqty.getString(setzerotoqty.getColumnIndex("product_id"));
                            savePreference(product_id, "0.0");

                        } while (setzerotoqty.moveToNext());
                    }
                }
                exiting_policy_map_created(TempData.SalesMemoNo);

                SwitchToSaleOrder();

            }
        });


        Log.e("TempData.isPushed:", "" + TempData.isPushed);


        if (TempData.From_App.equals("0")) {
            btnEdit.setVisibility(View.VISIBLE);
            btnDelete.setVisibility(View.INVISIBLE);
        }


        Log.e("datecompare","Memo_Date"+TempData.MemoDate+" value"+convertoDate(TempData.MemoDate).equals(convertoDate(getCurrentDate())));
            if (convertoDate(TempData.MemoDate).equals(convertoDate(getCurrentDate()))) {
                btnEdit.setVisibility(View.VISIBLE);
                btnDelete.setVisibility(View.VISIBLE);

            }else {
                if (TempData.From_App.equals("0")) {

                    if (TempData.From_App.equals("0") && TempData.isPushed.equalsIgnoreCase("0")) {
                        btnEdit.setVisibility(View.INVISIBLE);
                        btnDelete.setVisibility(View.VISIBLE);
                    }
                } else {
                    if (TempData.isPushed.equalsIgnoreCase("1")) {
                        btnEdit.setVisibility(View.INVISIBLE);
                        btnDelete.setVisibility(View.INVISIBLE);
                    }
                }
            }

        if (TempData.DayCloseMemoEditable.equalsIgnoreCase("1")) {
            btnEdit.setVisibility(View.VISIBLE);
            btnDelete.setVisibility(View.VISIBLE);
        }


		
		/*if(TempData.From_App.equals("0"))
		{
			btnEdit.setVisibility(View.VISIBLE);
			btnDelete.setVisibility(View.INVISIBLE);
			
		}
				
		if(!getPreference("DayClose").equals("NO PREFERENCE"))
		{
			String DayClose2 = getPreference("DayClose");
			String DayClose = DayClose2.substring(0, 10);
			Log.e("DayClose: ", DayClose);
			
			if(TempData.MemoDate.compareTo(DayClose)<=0)
			{
				
				Log.e("test: ","DayClose: "+DayClose);
				if(TempData.DayCloseMemoEditable.equalsIgnoreCase("1") && TempData.isPushed.equalsIgnoreCase("0"))
				{
					btnEdit.setVisibility(View.VISIBLE);
					btnDelete.setVisibility(View.INVISIBLE);
				}
				else if(TempData.DayCloseMemoEditable.equalsIgnoreCase("1") && TempData.isPushed.equalsIgnoreCase("1"))
				{
					btnEdit.setVisibility(View.VISIBLE);
					btnDelete.setVisibility(View.INVISIBLE);
				}
				else
				{
					btnEdit.setVisibility(View.INVISIBLE);
					btnDelete.setVisibility(View.INVISIBLE);
				}
			}
		
		}*/


    }

    private String getOutletCategory(String outletID) {

        Cursor c = db.rawQuery("SELECT outlet_category_id FROM outlets where outlet_id='" + outletID + "'");
        c.moveToFirst();
        if (c != null) {

            return c.getString(0);
        }

        return "0";
    }


    //	public static BixolonPrinter getPrinterInstance() {
//		return bxlPrinter;
//	}
    private void exiting_policy_map_created(String memo_no) {
        String query = "SELECT " +
                "product_id," +
                "quantity," +
                "policy_id," +
                "policy_type," +
                "selected_set," +
                "provided_qty," +
                "is_bonus, " +
                "virtual_product_id " +
                "FROM " +
                "memo_details " +
                "WHERE " +
                "memo_no='" + memo_no + "' AND " +
                "policy_id is not null AND policy_id !='null'" +
                " AND policy_id !=''  AND policy_id!=0";
        Cursor pwmd = db.rawQuery(query);
        Log.e("MemoDetailsQuery", query);
        Log.e("policy_memo_data_print", DatabaseUtils.dumpCursorToString(pwmd));


        if (pwmd != null) {
            if (pwmd.moveToFirst()) {
                do {

                    if (pwmd.getString((pwmd.getColumnIndex("is_bonus"))).equals("3")
                            && pwmd.getString((pwmd.getColumnIndex("policy_type"))).equals("3")
                    ) {
                        BPSelected_policy_type.put(pwmd.getString(pwmd.getColumnIndex("policy_id")), "2");
                    } else if (pwmd.getString((pwmd.getColumnIndex("policy_type"))) == "3") {
                        BPSelected_policy_type.put(pwmd.getString(pwmd.getColumnIndex("policy_id")), "1");
                    }
                    String selected_set = pwmd.getString(pwmd.getColumnIndex("selected_set"));
                    if (selected_set == null)
                        continue;
                    BPSelected_set.put(pwmd.getString(pwmd.getColumnIndex("policy_id")), selected_set);
                    HashMap<String, String> map = new HashMap<>();
                    map.put("product_id", swapProductID(pwmd.getString(pwmd.getColumnIndex("product_id")),pwmd.getString(pwmd.getColumnIndex("virtual_product_id"))));
                    map.put("policy_id", pwmd.getString(pwmd.getColumnIndex("policy_id")));
                    map.put("set", selected_set);
                    map.put("qty", pwmd.getString(pwmd.getColumnIndex("quantity")));
                    try {
                        if (
                                !pwmd.getString(pwmd.getColumnIndex("provided_qty")).equals("")
                                        && Double.valueOf(pwmd.getString(pwmd.getColumnIndex("provided_qty"))) > 0.0
                        ) {
                            map.put("provided_qty", pwmd.getString(pwmd.getColumnIndex("provided_qty")));
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }

                    if (BPSelected_bonus.get(pwmd.getString(pwmd.getColumnIndex("policy_id"))) == null) {
                        HashMap<String, HashMap<String, HashMap<String, String>>> set_map = new HashMap<>();
                        HashMap<String, HashMap<String, String>> product_map = new HashMap<>();
                        product_map.put(swapProductID(pwmd.getString(pwmd.getColumnIndex("product_id")),pwmd.getString(pwmd.getColumnIndex("virtual_product_id"))), map);
                        set_map.put(selected_set, product_map);
                        BPSelected_bonus.put(pwmd.getString(pwmd.getColumnIndex("policy_id")), set_map);
                    } else if (BPSelected_bonus.get(pwmd.getString(pwmd.getColumnIndex("policy_id"))).get(selected_set) == null) {
                        HashMap<String, HashMap<String, String>> product_map = new HashMap<>();
                        product_map.put(swapProductID(pwmd.getString(pwmd.getColumnIndex("product_id")),pwmd.getString(pwmd.getColumnIndex("virtual_product_id"))), map);

                        BPSelected_bonus.get(pwmd.getString(pwmd.getColumnIndex("policy_id"))).put(selected_set, product_map);
                    }
                    BPSelected_bonus.get(pwmd.getString(pwmd.getColumnIndex("policy_id"))).get(selected_set).put(swapProductID(pwmd.getString(pwmd.getColumnIndex("product_id")),pwmd.getString(pwmd.getColumnIndex("virtual_product_id"))), map);
                } while (pwmd.moveToNext());
            }
            pwmd.close();
        }
        Log.e("BPSelected_bonus_me", new Gson().toJson(BPSelected_bonus));
        Log.e("BPSelected_set_me", new Gson().toJson(BPSelected_set));
        Log.e("BPSelected_type_me", new Gson().toJson(BPSelected_policy_type));
    }

    private void PaymentDetails() {

        Log.e("MemoTotalView test22 : ", TempData.MemoTotalView);

        String query = "SELECT M.gross_value, M.cash_received, M.credit_amount, MR.market_name, TH.thana_name,M.total_discount FROM memos M LEFT JOIN outlets O ON(M.outlet_id=O.outlet_id) LEFT JOIN markets MR ON(M.market_id=MR.market_id) LEFT JOIN thana TH ON(MR.thana_id=TH.thana_id)  WHERE M.memo_no='" + TempData.SelectedMemoID + "'";
        Log.e("MemoDetails", query);
        Cursor cursor = db.rawQuery(query);
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                do {
                    txtTotal.setText(roundTwoDecimals(cursor.getDouble(0)));
                    totalPrice = String.valueOf(cursor.getDouble(0));
                    txtPayment.setText(roundTwoDecimals(cursor.getDouble(1)-cursor.getDouble(5)));
                    txtVat.setText(roundTwoDecimals(totalvat));
                    txtCredit.setText(roundTwoDecimals(cursor.getDouble(2)));
                    total_discount.setText(roundTwoDecimals(cursor.getDouble(5)));
					
					
					
					/*TempData.InvoiceTotal=cursor.getString(0);
					TempData.InvoicePayment=cursor.getString(1);
					TempData.InvoiceGrand=cursor.getString(2);*/

                    TempData.tempThana = cursor.getString(4);
                    TempData.tempMarket = cursor.getString(3);


                    savePreference("Thana", cursor.getString(4));
                    savePreference("Market", cursor.getString(3));

                } while (cursor.moveToNext());
            }
            cursor.close();
        }

        double PaymentTV = 0.0;
        double TotalTV = 0.0;
        if (!txtPayment.getText().toString().equals("")) {
            PaymentTV = Double.parseDouble(txtPayment.getText().toString());
        }

        if (!txtTotal.getText().toString().equals("")) {
            TotalTV = Double.parseDouble(txtTotal.getText().toString());
        }

        if (PaymentTV > TotalTV)
            txtDueChange.setText("Changed:");
        else
            txtDueChange.setText("Due:");


    }


    private void SaleAbleList() {
        // TODO Auto-generated method stub
        discount_info = "";
        discount_info_display_product="";
        Data = new ArrayList<HashMap<String, String>>();
        Data.clear();
        String memo_id = "";
        memo_id = "SELECT product_id, quantity, price, vat,discount_type,discount_amount,virtual_product_id,Unit_id,virtual_product_id FROM memo_details WHERE memo_no='" + TempData.SelectedMemoID + "' AND product_type='0'";
        Log.e("MemoDetails", memo_id);

        Cursor cursor = db.rawQuery(memo_id);
        if (cursor != null) {
            if (cursor.moveToFirst()) {

                do {
                    String product_name = getProductName(cursor.getString(0));
                    String product_display_name;
                    if(Integer.parseInt(cursor.getString(8))>0 ){
                        product_display_name = getProductNameForPrint(cursor.getString(8));
                    }else{
                        product_display_name = getProductNameForPrint(cursor.getString(0));
                    }

                    Log.e("vatprice", roundTwoDecimals(cursor.getDouble(3)));
                    Double price = cursor.getDouble(2) - getDiscountAmount(cursor.getString(0),TempData.SelectedMemoID);
                    Double val = calculateVat(price, cursor.getDouble(3), cursor.getDouble(1));
                    totalvat = totalvat + val;
                    Log.e("totalvat", String.valueOf(totalvat));

                    map = new HashMap<String, String>();
                    map.put("product_name", product_name);
                    map.put("product_display_name",product_display_name);
                    map.put("quantity", String.valueOf(cursor.getDouble(1)));
                    map.put("unit_id", cursor.getString(7));
                    map.put("unit_title", getUnitname(cursor.getString(7)));
                    map.put("price", roundTwoDecimals(cursor.getDouble(2)));
                    tPrice = roundTwoDecimals(cursor.getDouble(1) * cursor.getDouble(2));
                    map.put("total_price", String.valueOf(tPrice));
                    map.put("totalvat", String.valueOf(totalvat));
                    map.put("vat", roundTwoDecimalsVat((cursor.getDouble(3))));
                    map.put("product_id", swapProductID(cursor.getString(0),cursor.getString(6)));
                    Log.e("virtual_product_id",  swapProductID(cursor.getString(0),cursor.getString(6))+" "+cursor.getString(0)+" "+cursor.getString(6));
                    Data.add(map);

                    discount_info = discount_info + getdiscount(
                            cursor.getDouble(1),
                            cursor.getDouble(2),
                            cursor.getInt(4),
                            cursor.getDouble(5),
                            product_name);
                    discount_info_display_product = discount_info_display_product + getdiscount(
                            cursor.getDouble(1),
                            cursor.getDouble(2),
                            cursor.getInt(4),
                            cursor.getDouble(5),
                            product_display_name);

                    Log.e("discount_info", String.valueOf(discount_info));


                } while (cursor.moveToNext());
            }
        }

        txtdiscount.setText(discount_info);
        //txtdiscount.setText(discount_data);


        Log.e("Size", String.valueOf(Data.size()));

        adapter = new AdapterForMemoDetails(MemoDetails.this, Data);

        ListView list = (ListView) findViewById(R.id.list);

        list.setAdapter(adapter);

        TempData.INVOICE_DETAILS = Data;

        Log.e("data_from_sales_details", String.valueOf(Data.size()));

    }

    private double getDiscountAmount(String product_id, String selectedMemoID) {

      String  memo_id = "SELECT product_id, quantity, price, vat,discount_type,discount_amount,virtual_product_id FROM memo_details WHERE memo_no='" +selectedMemoID + "' AND product_type='0' and product_id='"+product_id+"'";
        Log.e("getDiscountAmount",memo_id);
      Cursor c = db.rawQuery(memo_id);
      c.moveToFirst();
      Double discount = 0.0;
      if (c.getCount()>0 && c!=null){
          discount = c.getDouble(5);
      }

      Log.e("DiscountQQQ",discount+" ");
      return discount;

    }

    public static String swapProductID(String product_id, String virtual_product_id) {

        Log.e("swapProductID",   product_id+" "+ virtual_product_id);
        if (virtual_product_id!=null && !virtual_product_id.equalsIgnoreCase("0") && !virtual_product_id.equalsIgnoreCase("") && !virtual_product_id.equalsIgnoreCase("null")){
            return virtual_product_id;
        }else {
            return product_id;
        }

    }

    public static String getProductName(String product_id) {
       DatabaseHandler db = new DatabaseHandler(BaseApplication.context);
        String product_name ="";
        String query = "SELECT CASE \n" +
                "WHEN p.is_virtual==11 \n" +
                "THEN (SELECT product_name from products WHERE product_id = p.parent_id) \n" +
                "ELSE p.product_name end as product_name from products as p  WHERE  product_id='" + product_id + "'";
        Cursor c1 = db.rawQuery(query);
        Log.e("query_product_name",query);
        if (c1 != null) {
            if (c1.moveToFirst()) {
                do {
                    product_name = c1.getString(0);

                } while (c1.moveToNext());
            }

        }
        return product_name;
    }
    public static String getProductNameForPrint(String product_id) {
       DatabaseHandler db = new DatabaseHandler(BaseApplication.context);
        String product_name ="";
        String query = "SELECT case when product_display_name is null or product_display_name='null' then product_name else product_display_name end   from products  WHERE product_id ='" + product_id + "'";
        Cursor c1 = db.rawQuery(query);
        Log.e("query_product_name",query);
        if (c1 != null) {
            if (c1.moveToFirst()) {
                do {
                    product_name = c1.getString(0);

                } while (c1.moveToNext());
            }

        }
        return product_name;
    }

    private String getdiscount(double qty, double price, int distype, double disamount, String product_name) {

        if (disamount <= 0) {
            return "";
        }

        //return product_name + "(" + (roundTwoDecimals(disamount * qty)) + ")";
        return product_name + "(" + (Math.round(disamount * qty)) + ")";

    }

    private Double calculateVat(double price, double vat, double quantity) {
        double vatvalue = vat + 100;
        Double vatprice = price - price * 100 / vatvalue;
        Double totalvat = vatprice * quantity;

        Log.e("testr",totalvat+" "+price);
        return totalvat;
    }

    private void SaleAbleListForAll() {
        // TODO Auto-generated method stub


        ArrayList<HashMap<String, String>> Data = new ArrayList<HashMap<String, String>>();
        Data.clear();
        String memo_id = "";
        memo_id = "SELECT product_id, quantity, price,virtual_product_id FROM memo_details WHERE memo_no='" + TempData.SelectedMemoID + "'";
        Log.e("MemoDetails", memo_id);

        Cursor cursor = db.rawQuery(memo_id);
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                String product_name = "";
                do {
                    String productId = cursor.getString(0);
                    Log.e("productId: ", productId);
                    Cursor c1 = db.rawQuery("SELECT product_name From products WHERE product_id='" + productId + "'");
                    Log.e("raw Query : ", "SELECT product_name From products WHERE product_id='" + productId + "'");
                    if (c1 != null) {
                        if (c1.moveToFirst()) {
                            do {
                                product_name = c1.getString(0);
                            } while (c1.moveToNext());
                        }

                    }
                    HashMap<String, String> map = new HashMap<String, String>();
                    map.put("product_name", getProductName(cursor.getString(0)));
                    map.put("quantity", String.valueOf(cursor.getDouble(1)));
                    map.put("price", roundTwoDecimals(cursor.getDouble(2)));
                    String tPrice = roundTwoDecimals(cursor.getDouble(1) * cursor.getDouble(2));
                    map.put("total_price", String.valueOf(tPrice));
                    map.put("product_id", swapProductID(cursor.getString(0),cursor.getString(3)));
                    Data.add(map);

                } while (cursor.moveToNext());
            }
        }
        Log.e("Size", String.valueOf(Data.size()));
		
	/*	adapter=new AdapterForMemoDetails(MemoDetails.this,Data);
		ListView inst_list=(ListView)findViewById(R.id.inst_list);
		inst_list.setAdapter(adapter);*/

        TempData.INVOICE_DETAILS_FOR_ALL_PRODUCT = Data;


    }


    public void SwitchToSaleOrder() {

        //db.rawQuery("delete * from product_boolean_table")

        savePreference("FiscalYearID", TempData.OutletID);
        Log.e("BonusArrayList:", "..........." + TempData.BonusArrayList.toString());
        Log.e("GiftArrayList:", "..........." + TempData.GiftArrayList.toString());
        // To Do
        // Delete All Product For This Outlet ID from product boolean table


        // Then Insert all products in Product Boolean Table for that outlet id

        //Cursor c3 = db.rawQuery("SELECT * FROM products ORDER BY product_order ASC");
        Cursor c3 = db.rawQuery("SELECT P.product_id,P.so_id,P.product_name,P.quantity,P.product_category_id,P.product_type_id FROM products P INNER JOIN so_stocks SS ON P.product_id=SS.product_id WHERE P.is_active ='1' group by P.product_id,P.so_id,P.product_name,P.quantity,P.product_category_id,P.product_type_id ORDER BY P.product_order ASC");
        if (c3 != null) {
            if (c3.moveToFirst()) {
                do {


                    String so_id = c3.getString(c3.getColumnIndex("so_id"));
                    String product_id = c3.getString(c3.getColumnIndex("product_id"));
                    String product_name = c3.getString(c3.getColumnIndex("product_name"));
                    String product_quantity = c3.getString(c3.getColumnIndex("quantity"));
                    String product_category_id = c3.getString(c3.getColumnIndex("product_category_id"));
                    String product_type_id = c3.getString(c3.getColumnIndex("product_type_id"));

                    boolean is_checked = false;


                    int saleable = getIndexSaleAble(product_id);
                    int gift = getIndexGift(product_id);
                    int bonus = getIndexBonus(product_id);

                    if (saleable >= 0) {
                        is_checked = true;
                        product_quantity = TempData.INVOICE_DETAILS.get(saleable).get("quantity");

                    } else if (gift >= 0) {
                        is_checked = true;
                        product_quantity = TempData.GiftArrayList.get(gift).get("quantity");

                    }/*else if (bonus>=0){
						is_checked=true;
						product_quantity=TempData.BonusArrayList.get(bonus).get("quantity");

						Log.e("type_id",product_type_id);


					}*/


                    HashMap<String, String> map = new HashMap<String, String>();
                    map.put("so_id", so_id);
                    map.put("outlet_id", getPreference("FiscalYearID"));
                    map.put("product_id", product_id);
                    map.put("quantity", product_quantity);
                    map.put("boolean", is_checked + "");
                    map.put("product_category_id", product_category_id);
                    map.put("product_type_id", product_type_id);

                    db.InsertTable(map, "product_boolean_table");
                    //Log.e("Printed", query);


                } while (c3.moveToNext());

            }
        }

		/*Cursor c2 = db.rawQuery("SELECT * FROM products ORDER BY product_order ASC");
		if (c2 != null) {
			if (c2.moveToFirst()) {
				do {
					
					//Log.e("EEEEEEEEEEEEEEEEEE", "-----------***********----------");
					 String so_id = c2.getString(c2.getColumnIndex("so_id"));
					 String product_id = c2.getString(c2.getColumnIndex("product_id"));
					 String product_name = c2.getString(c2.getColumnIndex("product_name"));
					 String product_quantity = c2.getString(c2.getColumnIndex("quantity"));
					 String product_category_id = c2.getString(c2.getColumnIndex("product_category_id"));
					 String product_type_id = c2.getString(c2.getColumnIndex("product_type_id"));
						
						Log.e("test",TempData.INVOICE_DETAILS.size()+"produ"+product_id);




					 if(getIndexSaleAble(product_id)>=0)
						{
							Log.e("hereitcalls:", "..."+product_quantity);
							 Log.e("product_name:", "..."+product_name);
							 Log.e("product quantity:", "..."+product_quantity);

							product_quantity=TempData.INVOICE_DETAILS.get(getIndexSaleAble(product_id)).get("quantity");
							db.excQuery("UPDATE product_boolean_table SET  quantity='"+product_quantity+"', boolean='true'  WHERE product_id='"+product_id+"' AND outlet_id='"+ TempData.FiscalYearID +"'");


							Log.e("Status:", "..."+product_quantity+" Updated "+product_id);
						}
						
*//*						else if(getIndexBonus(product_id)>=0)
						{
							 Log.e("product_name:", "..."+product_name);
							 Log.e("product quantity:", "..."+product_quantity);

							product_quantity=TempData.BonusArrayList.get(getIndexBonus(product_id)).get("quantity");
							db.excQuery("UPDATE product_boolean_table SET  quantity='"+product_quantity+"', boolean='true'  WHERE product_id='"+product_id+"' AND outlet_id='"+ TempData.FiscalYearID +"'");
						}
						
*//*						else if(getIndexGift(product_id)>=0)
						{
							 Log.e("product_name:", "..."+product_name);
							 Log.e("product quantity:", "..."+product_quantity);

							product_quantity=TempData.GiftArrayList.get(getIndexGift(product_id)).get("quantity");
							db.excQuery("UPDATE product_boolean_table SET  quantity='"+product_quantity+"', boolean='true'  WHERE product_id='"+product_id+"' AND outlet_id='"+ TempData.FiscalYearID +"'");
							Log.e("Status:", "..."+product_quantity+" Updated "+product_id);
						}
						else
							db.excQuery("UPDATE product_boolean_table SET  quantity='"+product_quantity+"', boolean='false'  WHERE product_id='"+product_id+"' AND outlet_id='"+ TempData.FiscalYearID +"'");
					Log.e("Status:", "..."+product_quantity+" Updated "+product_id);



						*//*String query="SELECT * FROM product_boolean_table WHERE product_id='"+product_id+"' AND outlet_id='"+ getPreference("FiscalYearID")+"'";
					 Log.e("ProductInsertCheckQuery", query);
					 Cursor c1=db.rawQuery(query);
					 if(c1.getCount()==0)
					 {
					 	 boolean is_checked=false;
						 if(getIndexSaleAble(product_id)>=0){

						 	is_checked=true;

						 }
						 
						 HashMap<String,String> map=new HashMap<String,String>();
						 map.put("so_id", so_id);
						 map.put("outlet_id", getPreference("FiscalYearID"));
						 map.put("product_id", product_id);
						 map.put("quantity", product_quantity);
						 map.put("boolean",is_checked+"" );
						 map.put("product_category_id", product_category_id);
						 map.put("product_type_id", product_type_id);

						 db.InsertTable(map, "product_boolean_table");
						 Log.e("Printed", query);

					 }*//*
				} while (c2.moveToNext());
			}
		}*/
        savePreference(Constants.MEMO_START_TIME,getCurrentDateTime());
        Intent idn = new Intent(MemoDetails.this, SalesOrderActivity.class);
        startActivity(idn);
        finish();


    }

    @Override
    protected void onStart() {
        super.onStart();

    }

    @Override
    protected void onPause() {
        super.onPause();
        Log.e("hpause", "onPause");

    }

    private void Bonus() {
        Log.e("T1", TempData.TempBonus + "no data");
        TempData.TempBonus = "";
        Log.e("T2", TempData.TempBonus + "no data");

        // TODO Auto-generated method stub
        ArrayList<HashMap<String, String>> bonusList = new ArrayList<HashMap<String, String>>();

        String memoQuery = "SELECT product_id, quantity,Unit_id ,virtual_product_id FROM memo_details WHERE memo_no='" + TempData.SelectedMemoID + "' AND product_type='2'";
        Log.e("memoQuery", memoQuery);
        Cursor cursor = db.rawQuery(memoQuery);
        Log.e("memoQueryCount", String.valueOf(cursor.getCount()));
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                String product_name = "";
                do {
                    String product_name1;
                    if(Integer.parseInt(cursor.getString(3))>0 ){
                        product_name1 = getProductNameForPrint(cursor.getString(3));
                    }else{
                        product_name1 = getProductNameForPrint(cursor.getString(0));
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
                    map.put("product_name", getProductName(cursor.getString(0)));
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
            product_map.put("product_name", map.get("product_name"));
            product_map.put("product_display_name", map.get("product_display_name"));
            product_map.put("product_id", map.get("product_id"));
            product_map.put("unit_title", Unit_name);
            product_map.put("unit_id", map.get("Unit_id"));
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
                txtBonus.setText(bonus);
                TempData.TempBonus = bonus;
                Log.e("Horeca", "Horeca Data");

            } else {
                TempData.TempBonus = "";
                txtBonus.setText(bonus);
                TempData.TempBonus = bonus;
                Log.e("Others", "All Data");
            }

        } else {

            LinearLayout llBonus = (LinearLayout) findViewById(R.id.llBonus);
            llBonus.setVisibility(View.GONE);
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


    private void Gift() {
        // TODO Auto-generated method stub
        ArrayList<HashMap<String, String>> giftList = new ArrayList<HashMap<String, String>>();

        String memoGIFTQuery = "SELECT product_id, quantity,virtual_product_id,Unit_id FROM memo_details WHERE memo_no='" + TempData.SelectedMemoID + "' AND product_type='1'";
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
                    map.put("product_name", getProductName(cursor.getString(0)));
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
        if (gift.length() > 0) {
            txtGift.setText(gift);
            TempData.TempGift = gift;
        } else {
            LinearLayout llGift = (LinearLayout) findViewById(R.id.llGift);
            llGift.setVisibility(View.GONE);
        }
        TempData.GiftArrayList = giftList;
    }

    public void AlertDialog() {
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(MemoDetails.this);
        builder.setMessage("You want to delete this memo.Collection and Deposit will also be delected. Are you sure?");
        builder.setCancelable(false)
                .setPositiveButton("YES", new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int id) {
                        UpdateVan(TempData.SelectedMemoID);
//						    UpdateVanForBonus(TempData.SelectedMemoID);
                        dialog.dismiss();

                    }


                })
                .setNegativeButton("NO", new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int id) {
                        //  Action for 'NO' Button
                        dialog.cancel();
                    }
                });

        //Creating dialog box
        android.app.AlertDialog alert = builder.create();
        alert.show();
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

        } else
            return "7";

    }

    public void UpdateVan(String SelectedMemoID) {
        deleteMemoSave();
        //String query="SELECT product_id,current_inventory_id,sales_qty FROM memo_details WHERE memo_id='"+momoID111+"'";
        String query = "SELECT product_id,current_inventory_id,quantity,Unit_id,virtual_product_id FROM memo_details WHERE memo_no='" + SelectedMemoID + "'";
        Log.e("Memos Query:", query);
        Cursor cursor = db.rawQuery(query);
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                do {

                    String productID = swapProductID(cursor.getString(0),cursor.getString(4));
                    String currentInventoryID = cursor.getString(1);
                    double SalesQty = Double.parseDouble(ConvertToDispencer(productID, cursor.getString(2), cursor.getString(3)));
                    double vanStockQty = 0;
                    Log.e("SalesQty", " " + SalesQty);


                    String queryFirstRow = "SELECT  * FROM van_stocks WHERE product_id='" + productID + "' order by expire_date ASC LIMIT 1";
                    Log.e("queryFirstRow", queryFirstRow);
                    Cursor c = db.rawQuery(queryFirstRow);
                    Log.e("Count", "...." + c.getCount());
                    if (c != null) {
                        if (c.moveToFirst()) {
                            do {
                                Log.e("PRODUCT ID", productID);
                                Log.e("PRIMARY ID", c.getString(0));
                                Log.e("vanStockQty", c.getString(c.getColumnIndex("quantity")));
                                Log.e("SalesQty", "" + SalesQty);
                                vanStockQty = Double.parseDouble(c.getString(c.getColumnIndex("quantity")));
                                double netAmount = vanStockQty + SalesQty;

                                netAmount = Double.parseDouble(ParentActivity.UpdateVanQuntityPlus(SalesQty, vanStockQty, productID, db));


                                String updateQuery = "UPDATE van_stocks SET quantity= '" + netAmount + "' WHERE _id='" + c.getString(0) + "'";
                                Log.e("UPDATE QUERY", updateQuery);
                                db.excQuery(updateQuery);
                            } while (c.moveToNext());
                        }
                    }
                    //  LoginActivity.myDB.execSQL("UPDATE product_for_add_vehicle_table SET product_quantity= product_quantity+ '"+SalesQty+"' WHERE product_id= '"+productID+"' AND current_invertory_id='"+currentInventoryID+"'");
                } while (cursor.moveToNext());
            }
        }

        deleteMemo();
    }

    private boolean isFractionSlabExsist(String product_id) {

        Cursor c = db.rawQuery("select sales_qty from product_fraction_slab where use_for_sale=1 and product_id='" + product_id + "'");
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


        UpdateQunatity = String.valueOf(totalStock + totalSell);
        Log.e("updateqtynewtin", baseUnit + " " + "UpdateQunatity =" + UpdateQunatity + " totalStock =" + totalStock + " totalSell=" + totalSell);
        Log.e("updateqtynew", (SpecialroundTwoDecimals((Double.parseDouble(UpdateQunatity) / baseUnit) + "") + ""));

        return (ParentActivity.SpecialroundTwoDecimals((Double.parseDouble(UpdateQunatity) / baseUnit) + "")) + "";
    }

    public void deleteMemo() {


	/*String	PayQuery = "SELECT inst_type FROM payments where memo_no='"+TempData.SelectedMemoID+"' and inst_type='1'";
	Cursor c10 =db.rawQuery(PayQuery);
	if(c10!=null)
	{
		if(c10.moveToFirst())
		{
			do{



			}while(c10.moveToNext());
		}
	}*/


        //	String	MemoQuery = "SELECT cc.paid_amount, p.inst_type FROM credit_collections cc LEFT JOIN payments p ON p.memo_no = cc.memo_no where cc.memo_no='"+TempData.SelectedMemoID+"' and p.inst_type=1";
	/*String	MemoQuery = "SELECT paid_amount FROM credit_collections where memo_no='"+TempData.SelectedMemoID+"'";
	Log.e("MemoQuery  ","  MemoQuery "+MemoQuery);
	Cursor c2 =db.rawQuery(MemoQuery);
	if(c2!=null)
	{
		if(c2.moveToFirst())
		{
			do{
				double paid_amount =c2.getDouble(0);
				if(paid_amount!=0.0)
				{


				}

			}while(c2.moveToNext());
		}
	}*/

        String PayQuery = "SELECT paid_amount, inst_type FROM payments where memo_no='" + TempData.SelectedMemoID + "' and inst_type='1'";
        Cursor c10 = db.rawQuery(PayQuery);
        if (c10 != null) {
            if (c10.moveToFirst()) {
                do {

                    double paid_amount = c10.getDouble(0);

                    double depositBalance = 0.0;
                    String DepositQuery = "SELECT deposit_balance_amount FROM deposit_balance";
                    Cursor c1 = db.rawQuery(DepositQuery);
                    if (c1 != null) {
                        if (c1.moveToFirst()) {
                            do {
                                depositBalance = c1.getDouble(0);

                            } while (c1.moveToNext());
                        }
                    }

                    String Total_depositBalance = roundTwoDecimals(depositBalance - paid_amount);

                    String UpdateDepositBalanceQuery = "UPDATE deposit_balance SET deposit_balance_amount=" + Total_depositBalance + " WHERE _id=1";
                    Log.e("----", "-UpdateDepositBalanceQuery-" + UpdateDepositBalanceQuery);
                    db.excQuery(UpdateDepositBalanceQuery);

                } while (c10.moveToNext());
            }
        }


//   String selectquery=	"SELECT _id FROM  memos WHERE memo_no='"+TempData.SelectedMemoID+"' AND isPushed=0";
        String selectquery = "SELECT * FROM  memos WHERE memo_no='" + TempData.SelectedMemoID + "'";
        Cursor c = db.rawQuery(selectquery);
        Log.e("queryeee", selectquery + "  " + c.getCount());

        if (c != null && c.getCount() > 0) {
            db.excQuery("INSERT INTO delete_memos (memo_no, memo_date,memo_date_time,sales_person_id,sales_to,outlet_id,market_id,teritory_id,gross_value,cash_received," +
                    "credit_amount,is_active,Latitude,Longitude,"+Constants.MEMO_START_TIME+","+ Constants.MEMO_START_TIME+",from_app,for_memo_delete,editable,isPushed,delete_time,updated_at) " +
                    "SELECT memo_no, memo_date,memo_date_time,sales_person_id,sales_to,outlet_id,market_id,teritory_id,gross_value,cash_received,credit_amount," +
                    "is_active,Latitude,Longitude,"+Constants.MEMO_START_TIME+","+ Constants.MEMO_START_TIME+",from_app,for_memo_delete,editable,isPushed, DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME') ,updated_at FROM  " +
                    " memos WHERE memo_no ='" + TempData.SelectedMemoID + "'");
            db.excQuery("INSERT INTO delete_memo_details (memo_no, current_inventory_id,product_id,product_type,quantity,price,bonus_id,memo_date,is_bonus,delete_time,updated_at)" +
                    "SELECT memo_no, current_inventory_id,product_id,product_type,quantity,price,bonus_id,memo_date,is_bonus, DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME') ,updated_at" +
                    " FROM   memo_details WHERE memo_no ='" + TempData.SelectedMemoID + "'");


            c.moveToFirst();

            HashMap<String, String> map = new HashMap<>();

            map.put("memo_no", c.getString(c.getColumnIndex("memo_no")));
            map.put("memo_date", c.getString(c.getColumnIndex("memo_date")));
            map.put("memo_date_time", c.getString(c.getColumnIndex("memo_date_time")));
            map.put("sales_person_id", c.getString(c.getColumnIndex("sales_person_id")));
            map.put("sales_to", c.getString(c.getColumnIndex("sales_to")));
            map.put("outlet_id", c.getString(c.getColumnIndex("outlet_id")));
            map.put("market_id", c.getString(c.getColumnIndex("market_id")));
            map.put("teritory_id", c.getString(c.getColumnIndex("teritory_id")));
            map.put("gross_value", c.getString(c.getColumnIndex("gross_value")));
            map.put("cash_received", c.getString(c.getColumnIndex("cash_received")));
            map.put("temp_id", gettempId(c.getString(c.getColumnIndex("sales_to"))));
            map.put("credit_amount", c.getString(c.getColumnIndex("credit_amount")));
            map.put("is_active", c.getString(c.getColumnIndex("is_active")));
            map.put("Latitude", c.getString(c.getColumnIndex("Latitude")));
            map.put("Longitude", c.getString(c.getColumnIndex("Longitude")));
            map.put("from_app", c.getString(c.getColumnIndex("from_app")));
            map.put("for_memo_delete", c.getString(c.getColumnIndex("for_memo_delete")));
            map.put("editable", c.getString(c.getColumnIndex("editable")));
            map.put("isPushed", "0");
            map.put("delete_time", ParentActivity.getCurrentDateTime24());
            map.put("updated_at", ParentActivity.getCurrentDateTime24());
            map.put(Constants.MEMO_START_TIME, c.getString(c.getColumnIndex(Constants.MEMO_START_TIME)));
            map.put(Constants.MEMO_END_TIME, c.getString(c.getColumnIndex(Constants.MEMO_END_TIME)));
            map.put("isDeleted", "1");

            long mpid = db.InsertTable(map, "memos_LOG");

            String selectquery1 = "SELECT * FROM  memo_details WHERE memo_no='" + TempData.SelectedMemoID + "'";
            Cursor c1 = db.rawQuery(selectquery1);
            c1.moveToFirst();
            if (c1 != null && c1.getCount() > 0) {

                do {
                    HashMap<String, String> map1 = new HashMap<>();

                    map1.put("memo_no", c1.getString(c1.getColumnIndex("memo_no")));
                    map1.put("memo_pid", mpid + "");
                    map1.put("current_inventory_id", c1.getString(c1.getColumnIndex("current_inventory_id")));
                    map1.put("product_id", c1.getString(c1.getColumnIndex("product_id")));
                    map1.put("product_type", c1.getString(c1.getColumnIndex("product_type")));
                    map1.put("quantity", c1.getString(c1.getColumnIndex("quantity")));
                    map1.put("price", c1.getString(c1.getColumnIndex("price")));
                    map1.put("bonus_id", c1.getString(c1.getColumnIndex("bonus_id")));
                    map1.put("memo_date", c1.getString(c1.getColumnIndex("memo_date")));
                    String product_id = swapProductID(c1.getString(c1.getColumnIndex("product_id")),c1.getString(c1.getColumnIndex("virtual_product_id")));
                    CheckAndUpdateTarget(c1.getString(c1.getColumnIndex("target_policy")),c1.getString(c1.getColumnIndex("quantity")),product_id);
                    map1.put("is_bonus", c1.getString(c1.getColumnIndex("is_bonus")));
                    map1.put("updated_at", ParentActivity.getCurrentDateTime24());
                    db.InsertTable(map1, "memo_details_LOG");


                } while (c1.moveToNext());


            }

            db.excQuery("DELETE FROM memos WHERE memo_no='" + TempData.SelectedMemoID + "'");
            db.excQuery("DELETE  FROM memo_details WHERE memo_no='" + TempData.SelectedMemoID + "'");
            db.excQuery("DELETE  FROM memo_details_batch_exp WHERE memo_no='" + TempData.SelectedMemoID + "'");

            //new delete.....................
            db.excQuery("DELETE  FROM payments WHERE memo_no='" + TempData.SelectedMemoID + "'");
            db.excQuery("DELETE  FROM credit_collections WHERE memo_no='" + TempData.SelectedMemoID + "'");
            db.excQuery("DELETE  FROM instrument_no WHERE memo_no='" + TempData.SelectedMemoID + "'");
            db.excQuery("DELETE  FROM deposits WHERE memo_no='" + TempData.SelectedMemoID + "'");


            String GiftIssueID = "";
            Cursor Cursor = db.rawQuery("SELECT gift_issue_id FROM gift_issue WHERE memo_no='" + TempData.SelectedMemoID + "'");
            if (Cursor.getCount() > 0) {
                if (Cursor.moveToFirst()) {
                    do {
                        GiftIssueID = Cursor.getString(0);
                        db.excQuery("DELETE  FROM gift_issue_details WHERE gift_issue_id='" + GiftIssueID + "'");
                    } while (Cursor.moveToNext());
                }
            }


            Toast.makeText(getApplicationContext(), "Memo delete successfully!", Toast.LENGTH_LONG).show();
            startActivity(new Intent(MemoDetails.this, ReportSalesReport.class));
            finish();
        }
        //Toast.makeText(getApplicationContext(), "This memo has beeen transfered to server already!", 10000).show();


    }

    private void CheckAndUpdateTarget(String policy_id,String qty,String product_id) {

        if (Integer.parseInt(policy_id)>0 && Double.parseDouble(qty) > 0) {

            bonusTargetHelper.decrementAchiveQuantity(policy_id, product_id, qty);

        }


    }
    private String gettempId(String sr_id) {


        final Calendar c = Calendar.getInstance();
        int year1 = c.get(Calendar.YEAR);
        int month1 = c.get(Calendar.MONTH);
        int day1 = c.get(Calendar.DAY_OF_MONTH);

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
        String date = year1 + "-" + month + "-" + day;
        Log.e("FiscalYearID", TempData.OutletID);
        Log.e("SO", sr_id);
        Log.e("Day", day);
        Log.e("year", year);
        Log.e("Month", month);
        Log.e("Hour", "" + c.get(c.HOUR_OF_DAY));
        Log.e("Minute", "" + c.get(c.MINUTE));
        Log.e("SECOND", "" + c.get(c.SECOND));

        // memoNo=TempData.FiscalYearID+getPreference("SO")+day+month+c.get(c.HOUR_OF_DAY)+c.get(c.MINUTE)+c.get(c.SECOND);

//        	memoNo=getPreference("SO")+day+month+c.get(c.HOUR_OF_DAY)+c.get(c.MINUTE)+c.get(c.SECOND);
        return "TEMP" + sr_id + year + day + month + getCurrentTime24ForMemo();
    }

    public String getCurrentTime24ForMemo() {
        DateFormat dateFormat = new SimpleDateFormat("kkmmss");
        Date date = new Date();
        String CurrentDate = dateFormat.format(date);
        return CurrentDate;

    }

    public void deleteMemoSave() {
        Log.e("SelectedMemoID: ", "SelectedMemoID: " + TempData.SelectedMemoID);
        Cursor Cursor = db.rawQuery("SELECT * FROM memos WHERE memo_no='" + TempData.SelectedMemoID + "' AND for_memo_delete=1");
        if (Cursor.getCount() > 0) {
            if (Cursor.moveToFirst()) {
                do {
                    int _id = Cursor.getInt(0);
                    String memo_no = Cursor.getString(1);
                    String memo_date = Cursor.getString(2);
                    String memo_date_time = Cursor.getString(3);
                    int sales_person_id = Cursor.getInt(4);
                    int sales_to = Cursor.getInt(5);
                    String outlet_id = Cursor.getString(6);
                    String market_id = Cursor.getString(7);
                    int teritory_id = Cursor.getInt(8);
                    Double gross_value = Cursor.getDouble(9);
                    Double cash_received = Cursor.getDouble(10);
                    Double credit_amount = Cursor.getDouble(11);
                    int is_active = Cursor.getInt(12);
                    Double Latitude = Cursor.getDouble(13);
                    Double Longitude = Cursor.getDouble(14);
                    String from_app = Cursor.getString(15);
                    int isPushed = Cursor.getInt(16);
                    String updated_at = Cursor.getString(17);


                    HashMap<String, String> map = new HashMap<String, String>();
//				map.put("_id", ""+_id);
                    map.put("memo_no", memo_no);
                    map.put("memo_date", memo_date);
                    map.put("memo_date_time", memo_date_time);
                    map.put("sales_person_id", "" + sales_person_id);
                    map.put("sales_to", "");
                    map.put("outlet_id", outlet_id);
                    map.put("market_id", market_id);
                    map.put("teritory_id", "" + teritory_id);
                    map.put("gross_value", "" + gross_value);
                    map.put("cash_received", "" + cash_received);
                    map.put("credit_amount", "" + credit_amount);
                    map.put("is_active", "" + is_active);
                    map.put("Latitude", "" + Latitude);
                    map.put("Longitude", "" + Longitude);
                    map.put("from_app", from_app);
                    map.put("isPushed", "0");
                    map.put("updated_at", updated_at);
                    db.InsertTable(map, "delete_memos");
                    Log.e("----------", "---map--" + map.toString());


                } while (Cursor.moveToNext());
            }
        }


	/*String query="SELECT *FROM memo_details WHERE memo_no='"+TempData.SelectedMemoID+"'";
	Log.e("MemosDetails Query:", query);
	Cursor cursor=  db.rawQuery(query);
	if(cursor!=null)
	{
		if(cursor.moveToFirst())
		{
			do{
				String memo_no=cursor.getString(1);
				String current_inventory_id=cursor.getString(2);
				String product_id=cursor.getString(3);
				String product_type=cursor.getString(4);
				String quantity=cursor.getString(5);
				String price=cursor.getString(6);
				String bonus_id=cursor.getString(7);
				String memo_date=cursor.getString(8);
				String updated_at=cursor.getString(9);


				HashMap<String,String> map1= new HashMap<String,String>();
				map1.put("memo_no", memo_no);
				map1.put("current_inventory_id", current_inventory_id);
				map1.put("product_id", product_id);
				map1.put("product_type", product_type);
				map1.put("quantity", quantity);
				map1.put("price", price);
				map1.put("bonus_id", bonus_id);
				map1.put("memo_date",  memo_date);
				map1.put("updated_at",  updated_at);
				db.InsertTable(map1, "delete_memo_details");

			}while(cursor.moveToNext());
		}
	}*/
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        // TODO Auto-generated method stub
        if (keyCode == KeyEvent.KEYCODE_BACK) {
            Intent idd = new Intent(MemoDetails.this, ReportSalesReport.class);
            startActivity(idd);
            finish();
            return true;
        }
        return super.onKeyDown(keyCode, event);

    }

    int getIndexSaleAble(String value) {
        int pos = -1;
        for (int i = 0; i < TempData.INVOICE_DETAILS.size(); i++) {
            HashMap<String, String> map = TempData.INVOICE_DETAILS.get(i);
            // Log.e("PRODUCT_ID salable", map.get("product_id"));
            if (map.get("product_id").equalsIgnoreCase(value))
                pos = i;
        }

        return pos;
    }

    int getIndexBonus(String value) {
        int pos = -1;
        for (int i = 0; i < TempData.BonusArrayList.size(); i++) {
            HashMap<String, String> map = TempData.BonusArrayList.get(i);
            // Log.e("PRODUCT_ID bonus", map.get("product_id"));
            if (map.get("product_id").equalsIgnoreCase(value))
                pos = i;
        }

        return pos;
    }

    int getIndexGift(String value) {
        int pos = -1;
        for (int i = 0; i < TempData.GiftArrayList.size(); i++) {
            HashMap<String, String> map = TempData.GiftArrayList.get(i);
            //Log.e("PRODUCT_ID gift", map.get("product_id"));
            if (map.get("product_id").equalsIgnoreCase(value))
                pos = i;
        }

        return pos;
    }


    public void UpdateVanForBonus(String SelectedMemoID) {

        String query = "SELECT product_id,quantity FROM bonus_items WHERE memo_no='" + SelectedMemoID + "'";
        Log.e("Bonus Memos Query:", query);
        Cursor cursor = db.rawQuery(query);
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                do {

                    String productID = cursor.getString(0);
                    double SalesQty = Double.parseDouble(cursor.getString(1));
                    double vanStockQty = 0;
                    Log.e("SalesQty", " " + SalesQty);


                    String queryFirstRow = "SELECT  * FROM van_stocks WHERE product_id='" + productID + "' LIMIT 1";
                    Log.e("queryFirstRow", queryFirstRow);
                    Cursor c = db.rawQuery(queryFirstRow);
                    Log.e("Count", "...." + c.getCount());
                    if (c != null) {
                        if (c.moveToFirst()) {
                            do {
                                Log.e("PRODUCT ID", productID);
                                Log.e("PRIMARY ID", c.getString(0));
                                Log.e("vanStockQty", c.getString(c.getColumnIndex("quantity")));
                                Log.e("SalesQty", "" + SalesQty);
                                vanStockQty = Double.parseDouble(c.getString(c.getColumnIndex("quantity")));
                                double netAmount = vanStockQty + SalesQty;
                                String updateQuery = "UPDATE van_stocks SET quantity= '" + netAmount + "' WHERE _id='" + c.getString(0) + "'";
                                Log.e("UPDATE QUERY", updateQuery);
                                db.excQuery(updateQuery);
                            } while (c.moveToNext());
                        }
                    }


                    //  LoginActivity.myDB.execSQL("UPDATE product_for_add_vehicle_table SET product_quantity= product_quantity+ '"+SalesQty+"' WHERE product_id= '"+productID+"' AND current_invertory_id='"+currentInventoryID+"'");


                } while (cursor.moveToNext());
            }
        }

        db.excQuery("DELETE FROM bonus_items WHERE memo_no='" + TempData.SelectedMemoID + "'");
//        deleteMemo(context);
    }

}
