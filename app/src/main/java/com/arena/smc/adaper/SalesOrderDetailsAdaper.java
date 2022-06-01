package com.arena.smc.adaper;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.SharedPreferences.Editor;
import android.database.Cursor;
import android.database.DatabaseUtils;
import android.preference.PreferenceManager;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.arena.smc.Bonus_policy;
import com.arena.smc.sales.DatabaseHandler;
import com.arena.smc.sales.R;
import com.arena.smc.util.ParentActivity;
import com.arena.smc.util.TempData;

import java.text.DateFormat;
import java.text.DecimalFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;

import static com.arena.smc.util.TempData.BPbonus_product;
import static com.arena.smc.util.TempData.BPbonus_product_t;
import static com.arena.smc.util.TempData.BPbonus_product_temp;
import static com.arena.smc.util.TempData.SalesMemoNo;
import static com.arena.smc.util.TempData.discountmap;
import static com.arena.smc.util.TempData.discountoffer;
import static com.arena.smc.util.TempData.discounttype;

public class SalesOrderDetailsAdaper extends BaseAdapter {

    // Declare Variables
    boolean memoeditable = true;
    Context context;
    String SO_ID;
    int bonusPolicy = 0;
    ArrayList<String> inPolicyProductlist = new ArrayList<>();
    int policy_offer = 1;
    ArrayList<HashMap<String, String>> itemListContent = new ArrayList<HashMap<String, String>>();
    //	ArrayList<HashMap<String, String>> itemListData = new ArrayList<HashMap<String, String>>();
    //HomeProjectListAdapter featuredProjectsListAdapter;
    ArrayList<HashMap<String, String>> returnContent = new ArrayList<HashMap<String, String>>();
    ArrayList<HashMap<String, String>> Bonus = new ArrayList<HashMap<String, String>>();

    HashMap<String, String> priceMap = new HashMap<String, String>();
    ArrayList<Double> num = new ArrayList<Double>();
    ArrayList<Double> distnum = new ArrayList<Double>();
    // HashMap<String, String> priceMap = new HashMap<String, String>();
    ArrayList<Double> waternum = new ArrayList<Double>();
    ArrayList<String> productList = new ArrayList<String>();
    ArrayList<String> root_product_id = new ArrayList<String>();
    ArrayList<String> policy_ids = new ArrayList<String>();
    String price = "";
    String TargetCustomer = "0";
    String InstietuteID = "";
    int T;
    int state = 0;
    HashMap<String, String> vatMap = new HashMap<String, String>();
    HashMap<String, String> policy_map = new HashMap<String, String>();
    public static Bonus_policy bonus_policylistener;

    ArrayList<HashMap<String, String>> BonusItemList = new ArrayList<HashMap<String, String>>();
    TextView policy_tag, discount;

    TextView NameTv, TPrice, txtTotal, txtCredit, txtDueChanged, txtTotalVat, Tvat, discount_details, txtBonusPolicy, netpayable;
    EditText QuantityEd, etPayment, UPrice;
    ImageView ActionBtn;
    String product_name = "", Quantity = "",  quantity="", product_id = "", has_combination = "", general_price = "";
    String outlet_ID = "";
    String vatValue = "";
    String date, memodate;
    DatabaseHandler db;
    String vat;
    Double Total_Discount = 0.0;
    String Discounttext = "";
    TextView txtBonus;
    String vatvalue = "";
    double tableQty=0.0;
    double minQty=0.0;

    public SalesOrderDetailsAdaper(Context context, ArrayList<HashMap<String, String>> arraylistContent, String _SO_ID, String outlet_ID) {
        this.context = context;
        this.outlet_ID = outlet_ID;
        itemListContent = arraylistContent;

        db = new DatabaseHandler(context);
        if (TempData.policyClear) {
            db.excQuery("delete from policy_product_Option_temp");
            TempData.policyClear = true;
        }
        SO_ID = _SO_ID;
		/*myDB =  context.openOrCreateDatabase("SMC_SALES_db", SQLiteDatabase.CREATE_IF_NECESSARY, null);
		myDB.setVersion(1);
		myDB.setLocale(Locale.getDefault());*/
        TargetCustomer = TempData.TargetCustomer;

        if (TempData.editMemo.equalsIgnoreCase("true")) {
            date = TempData.MemoDateTime;
        } else {
            date = getCurrentDate();
        }


        bonus_policylistener = new Bonus_policy() {
            @Override
            public void setBonus_type(int state1) {
                Log.e("state123",state1+"");
                state = state1;
                if (state1!=2)
                    UpdatePrice();
                else
                    setBPProductBonus();
            }
        };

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


        InstietuteID = TempData.InstituteID;
        Log.e("Target:" + TargetCustomer, "Institude: " + InstietuteID + "OUTLETC_CATEGORY_ID" + TempData.OutletCatagoryID);
        txtBonus = (TextView) ((Activity) context).findViewById(R.id.txtBonus);
        txtTotal = (TextView) ((Activity) context).findViewById(R.id.TotalTv);
        txtTotalVat = (TextView) ((Activity) context).findViewById(R.id.TotalVatTv);
        txtCredit = (TextView) ((Activity) context).findViewById(R.id.CreditTv);
        etPayment = (EditText) ((Activity) context).findViewById(R.id.etPayment);
        txtDueChanged = (TextView) ((Activity) context).findViewById(R.id.txtDueChanged);
        policy_tag = (TextView) ((Activity) context).findViewById(R.id.policy_tag);
        discount = (TextView) ((Activity) context).findViewById(R.id.discount);
        discount_details = (TextView) ((Activity) context).findViewById(R.id.discount_details);
        txtBonusPolicy = (TextView) ((Activity) context).findViewById(R.id.txtBonusPolicy);
        netpayable = (TextView) ((Activity) context).findViewById(R.id.netpayable);

        Log.e("TargetUser:", TargetCustomer);

        if (TempData.OutletCatagoryID.equalsIgnoreCase("17")) {
            UpdateDistPrice();
        }

      /*  else if (TempData.OutletCatagoryID.equalsIgnoreCase("23")) {
           // UpdatePrice();
            UpdateWaterPrice();
        }*/

        else {
            UpdatePrice();
            Log.e("updatePrice", "general");
        }

//        if (!TempData.OutletCatagoryID.equalsIgnoreCase("17"))
//            UpdatePrice();
//        else {
//            UpdateDistPrice();
//        }
    }

    @Override
    public int getCount() {
        return itemListContent.size();
    }

    @Override
    public Object getItem(int position) {
        return null;
//		return position;
    }


    @Override
    public long getItemId(int position) {
        return position;
    }

    public View getView(final int position, View convertView, ViewGroup parent) {

        T = position;
        returnContent = itemListContent;

        // Declare Variables
//		View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.activity_main_row, null);
        View view2 = LayoutInflater.from(parent.getContext()).inflate(R.layout.sales_order_details_row, null);

        NameTv = (TextView) view2.findViewById(R.id.ProductNametxt);
        UPrice = (EditText) view2.findViewById(R.id.U_Pricetxt);
        TPrice = (TextView) view2.findViewById(R.id.T_Pricetxt);
        Tvat = (TextView) view2.findViewById(R.id.T_Vattxt);
        QuantityEd = (EditText) view2.findViewById(R.id.QuantityEdTxt);
        ActionBtn = (ImageView) view2.findViewById(R.id.ActionBtn);

        HashMap<String, String> mapContent = new HashMap<String, String>();
        mapContent = itemListContent.get(position);
        product_name = mapContent.get("product_name");
        Quantity = mapContent.get("quantity");
        Log.e("mapContent_qty", Quantity);

        product_id = mapContent.get("product_id");
        vat = mapContent.get("vat");

        Log.e("vatoutput", vat);


        has_combination = mapContent.get("has_combination");
        general_price = mapContent.get("general_price");
        Log.e("general_price", "....." + general_price);


        String is_bonus = mapContent.get("is_bonus");

        Log.e("valuse", product_id + "isbonus" + is_bonus);
        if (is_bonus.equalsIgnoreCase("0"))
            UPrice.setEnabled(true);
        else
            UPrice.setEnabled(false);

        if (!Quantity.equals("")) {

            if (general_price == null) {
                NameTv.setText(product_name);
                QuantityEd.setText(Quantity);

            } else {
                Double _generalPrice = Double.parseDouble(general_price);
                Double _Quantity = Double.parseDouble(Quantity);
                Double T_Price = _generalPrice * _Quantity;

                NameTv.setText(product_name);
                if (Quantity.equalsIgnoreCase("0")) {
                    QuantityEd.setText("");
                    UPrice.setText(String.valueOf(((ParentActivity) context).roundTwoDecimals(Double.parseDouble("0.00"))));

                } else {
                    Log.e("UPrice product_id: ", "" + getPreference("up" + itemListContent.get(position).get("product_id")));
                    Log.e("SalesUPrice: ", TempData.SalesUPricePosition);

                    if (getPreference("up" + itemListContent.get(position).get("product_id")).equalsIgnoreCase("0")) {
                        UPrice.setText(String.valueOf(((ParentActivity) context).roundTwoDecimals(Double.parseDouble(general_price))));

                    } else if (getPreference("up" + itemListContent.get(position).get("product_id")).equalsIgnoreCase("")) {
                        UPrice.setText(String.valueOf(((ParentActivity) context).roundTwoDecimals(Double.parseDouble(general_price))));

                    } else {
                        UPrice.setText(String.valueOf(((ParentActivity) context).roundTwoDecimals(Double.parseDouble(getPreference("up" + itemListContent.get(position).get("product_id"))))));
                        T_Price = Double.parseDouble(getPreference("up" + itemListContent.get(position).get("product_id"))) * _Quantity;
//						UpdatePrice();
                    }

                    QuantityEd.setText(Quantity);
                }

                Log.e("SCROLLING PRICE:", "......." + T_Price);
                Log.e("Valuettt :", getPreference("up" + mapContent.get("product_id")) + "   n");
                //TPrice.setText(""+T_Price);

                TPrice.setText(String.valueOf(((ParentActivity) context).roundTwoDecimals(Double.parseDouble("" + T_Price))));
                if (!vat.equalsIgnoreCase("null")) {
                    Tvat.setText(roundTwoDecimal(Double.parseDouble(vat)) + "%");
                } else {
                    Tvat.setText((Double.parseDouble("0")) + "%");
                }


                if (TempData.editMemo.equalsIgnoreCase("true")) { // if memo in edit moad then & open  price applied then open price will show from memo
                    Log.e("Valuettt", getPreference("up" + mapContent.get("product_id")));
                    if (getPreference("up" + itemListContent.get(position).get("product_id")).equalsIgnoreCase("0")) {
                        Log.e("Value", getPreference("up" + mapContent.get("product_id")));
                        UPrice.setText(String.valueOf(((ParentActivity) context).roundTwoDecimals(Double.parseDouble(general_price))));

                    } else {

                        /* if ()*/

                        UPrice.setText(String.valueOf(((ParentActivity) context).roundTwoDecimals(Double.parseDouble(getPreference("up" + mapContent.get("product_id"))))));
                    }


                }

                ///TempData.SalesUPricePosition
            }

        }

        // TODO Auto-generated method stub
        QuantityEd.addTextChangedListener(new TextWatcher() {
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

            }

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count,
                                          int after) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                // TODO Auto-generated method stub
                Log.e("AFTER:", s.toString());
                Quantity=s.toString();

                if (s.toString().length() == 0) {
                    itemListContent.get(position).put("quantity", "0");
                    String query = "UPDATE product_boolean_table SET quantity = " + "'" + s.toString() + "'" + " WHERE product_id = " + "'" + itemListContent.get(position).get("product_id") + "'" + " AND outlet_id='" + outlet_ID + "'";
                    db.excQuery(query);
                    Log.e("QUERY", query);
                    if (TempData.OutletCatagoryID.equalsIgnoreCase("17")) {
                        UpdateDistPrice();
                    }
                    /*else if (TempData.OutletCatagoryID.equalsIgnoreCase("23")) {
                        UpdatePrice();
                        UpdateWaterPrice();
                    }*/

                    else {
                        UpdatePrice();

                    }
//                    if (!TempData.OutletCatagoryID.equalsIgnoreCase("17"))
//                        UpdatePrice();
//                    else {
//                        UpdateDistPrice();
//                    }
                } else {
                    if (isDouble(s.toString())) {
                        Cursor c = db.rawQuery("SELECT quantity  FROM van_stocks WHERE  product_id = '" + itemListContent.get(position).get("product_id") + "' and so_id='" + SO_ID + "'");
                        Log.e(".......COUNT:", "" + c.getCount());
                        Log.e(".......QUERY:", "SELECT product_quantity  FROM product_for_add_vehicle_table WHERE  product_id = '" + itemListContent.get(position).get("product_id") + "' and so_id='" + SO_ID + "'");
                        String Quantity = s.toString();
                        double giventQty = Double.parseDouble(Quantity);
                        double stockqty = 0;

                        if (c != null) {
                            if (c.moveToFirst()) {
                                do {
                                    stockqty = stockqty + Double.parseDouble(c.getString(0));
                                    Log.e("vanqty", "" + stockqty);
                                } while (c.moveToNext());
                            }
                        }
                        c.close();

                        if (TempData.editMemo.equalsIgnoreCase("true")) {
                            Cursor c1 = db.rawQuery("SELECT quantity  FROM memo_details WHERE  product_id = '" + itemListContent.get(position).get("product_id") + "' AND memo_no='" + TempData.SalesMemoNo + "'" + " And price > 0");
                            if (c1 != null) {
                                if (c1.moveToFirst()) {
                                    do {
                                        stockqty = stockqty + Double.parseDouble(c1.getString(0));
                                    } while (c1.moveToNext());
                                }
                            }
                            c1.close();
                        }

                        String QUANTITY = "";
                        if (giventQty > stockqty) {
                            QUANTITY = "" + stockqty;
                            Toast.makeText(context, "Stoct limit of this product " + stockqty, Toast.LENGTH_LONG).show();

                        } else {
                            QUANTITY = "" + giventQty;

                        }

                        Log.e("quantity..........", "" + QUANTITY);
                        Log.e("QuantityEd quantity: ", "" + QuantityEd.getText().toString());
                        //QuantityEd.setText("0");

                        String query = "UPDATE product_boolean_table SET quantity = " + "'" + QUANTITY + "'" + " WHERE product_id = " + "'" + itemListContent.get(position).get("product_id") + "'" + " AND outlet_id='" + outlet_ID + "'";
                        Log.e("QUERY", query);
                        db.excQuery(query);
                        itemListContent.get(position).put("quantity", QUANTITY);
                        if (TempData.OutletCatagoryID.equalsIgnoreCase("17")) {
                            UpdateDistPrice();
                        }
                        /*else if (TempData.OutletCatagoryID.equalsIgnoreCase("23")) {
                           // UpdatePrice();
                            UpdateWaterPrice();
                        }*/
                        else {
                            UpdatePrice();
                        }
//                        if (!TempData.OutletCatagoryID.equalsIgnoreCase("17"))
//                        UpdatePrice();
//                        else {
//                            UpdateDistPrice();
//                        }
                    } else {
                        Toast.makeText(context, "Please enter correct number format!", Toast.LENGTH_LONG).show();
                        QuantityEd.setText("");

                    }
                }
            }
        });


        // TODO Auto-generated method stub
        UPrice.addTextChangedListener(new TextWatcher() {
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                if (s.toString().equals(".")) {


                }


                // TODO Auto-generated method stub
                Log.e("AFTER:", s.toString());
                Log.e("Position Logg:", "" + position);


                //assign position string value to a temp variable
                TempData.SalesUPricePosition = "" + position;

                TempData.SalesUPrice = "" + s.toString();
                savePreference("up" + itemListContent.get(position).get("product_id"), s.toString());
                Log.e("test114", s.toString());
                Log.e("product_id_Position", itemListContent.get(position).get("product_id"));
                Log.e("product_id_Sales", getPreference(itemListContent.get(position).get("product_id")));

                if (s.toString().length() == 0) {
                    if (TempData.OutletCatagoryID.equalsIgnoreCase("17")) {
                        UpdateDistPrice();
                    } else if (TempData.OutletCatagoryID.equalsIgnoreCase("23")) {
                        UpdatePrice();
                        UpdateWaterPrice();
                    } else {
                        UpdatePrice();
                    }

                } else {
                    if (isDouble(s.toString())) {
                        HashMap<String, String> mapContent = new HashMap<String, String>();
                        mapContent = itemListContent.get(position);
                        //product_name= mapContent.get("product_name");
                        String Quantity = mapContent.get("quantity");

                        double giventQty = Double.parseDouble(Quantity);
                        double stockqty = 0;

                        String QUANTITY = "";

                        QUANTITY = "" + giventQty;

                        Log.e("quantity..........", "" + QUANTITY);
                        if (TempData.OutletCatagoryID.equalsIgnoreCase("17")) {
                            UpdateDistPrice();
                        } else if (TempData.OutletCatagoryID.equalsIgnoreCase("23")) {
                            UpdatePrice();
                            UpdateWaterPrice();
                        } else {
                            UpdatePrice();
                        }

                    } else {
                        Toast.makeText(context, "Please enter correct number format!", Toast.LENGTH_LONG).show();
                        QuantityEd.setText("");

                    }
                }
            }
        });

        ActionBtn.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View v) {
                // TODO Auto-generated method stub

                Log.e("positionclick", position + " size " + itemListContent.size());
                db.excQuery("UPDATE product_boolean_table SET boolean = " + "'" + "false" + "'" + ", quantity=" + "'" + "" + "'" + " WHERE product_id = " + "'" + itemListContent.get(position).get("product_id") + "'" + "and so_id=" + "'" + SO_ID + "' AND outlet_id='" + outlet_ID + "'");
                Toast.makeText(context, "Product has deleted successfully", Toast.LENGTH_LONG).show();

                Log.e("ProductID_FromPosition", itemListContent.get(position).get("product_id"));

                savePreference(itemListContent.get(position).get("product_id"), "0.0");
                savePreference("up" + itemListContent.get(position).get("product_id"), "0");
                itemListContent.remove(position);
                notifyDataSetChanged();
                if (TempData.OutletCatagoryID.equalsIgnoreCase("17")) {
                    UpdateDistPrice();
                } else if (TempData.OutletCatagoryID.equalsIgnoreCase("23")) {
                    UpdatePrice();
                    UpdateWaterPrice();
                } else {
                    UpdatePrice();
                }
//                if (!TempData.OutletCatagoryID.equalsIgnoreCase("17"))
//                    UpdatePrice();
//                else {
//                    UpdateDistPrice();
//                }


            }
        });

        etPayment.addTextChangedListener(new TextWatcher() {

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count,
                                          int after) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                // TODO Auto-generated method stub

                double paymentAmunt = 0.0;
                double totalAmount = 0.0;
                totalAmount = Double.parseDouble(netpayable.getText().toString());
                Log.e("-------------", "~~~~~~s.toString().length()~~~~~~" + s.toString().length());

                if (!s.toString().equalsIgnoreCase(".")) {
                    if (s.toString().length() != 0) {
                        paymentAmunt = Double.parseDouble(s.toString());
                        if (paymentAmunt > totalAmount) {
                            txtDueChanged.setText("Change:");
                            txtCredit.setText(String.valueOf(paymentAmunt - totalAmount));
                        } else {
                            txtDueChanged.setText("Due:");
                            txtCredit.setText(String.valueOf(totalAmount - paymentAmunt));
                        }
                    }
                }
            }
        });

        return view2;
    }

    public boolean isDouble(String value) {
        try {
            Double.parseDouble(value);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    public void UpdatePrice() {

        ArrayList<ArrayList<String>> ArrCombine = new ArrayList<ArrayList<String>>();
        ArrayList<String> slaveID = new ArrayList<String>();
        ArrayList<String> generalID = new ArrayList<String>();
        ArrayList<String> combineID = new ArrayList<String>();
        ArrayList<String> inList = new ArrayList<String>();
        ArrayList<String> quantity = new ArrayList<String>();

        for (int i = 0; i < itemListContent.size(); i++) {
            inList.add(itemListContent.get(i).get("product_id"));
            Log.e("IDDDDDDDDDDDDDDDDDD:", itemListContent.get(i).get("product_id"));
            if (!productList.contains(itemListContent.get(i).get("product_id")))
                productList.add(itemListContent.get(i).get("product_id"));
        }

        for (int i = 0; i < itemListContent.size(); i++) {
            quantity.add(itemListContent.get(i).get("quantity"));
            savePreference(itemListContent.get(i).get("product_id"), itemListContent.get(i).get("quantity"));

            Log.e("quantity:", itemListContent.get(i).get("quantity"));
        }

        bonusPolicy = 0;
        priceMap.clear();

        String byPassNow = "YES";
        Log.e("NGO", TargetCustomer);

        if (TargetCustomer.equalsIgnoreCase("0") || byPassNow == "YES") {
            InstietuteID = "0";

            for (int i = 0; i < inList.size(); i++) {
                Log.e("PRISING TYPE: ", inList.get(i) + ": " + CheckPriceType(inList.get(i)));
                if (CheckPriceType(inList.get(i)).equalsIgnoreCase("COMBINE"))
                    combineID.add(inList.get(i));
                if (CheckPriceType(inList.get(i)).equalsIgnoreCase("SLAVE"))
                    slaveID.add(inList.get(i));
                if (CheckPriceType(inList.get(i)).equalsIgnoreCase("GENERAL"))
                    generalID.add(inList.get(i));
            }


            Log.e("COMBINE SIZE:", "" + combineID.size());
            String combination_id = "";
            for (int i = 0; i < combineID.size(); i++) {

                vatMap.put(combineID.get(i), CheckVat(combineID.get(i)));
                Cursor cursor = db.rawQuery("SELECT combination_id FROM product_combinations WHERE product_id= '" + combineID.get(i) + "' AND combination_id!=0 AND effective_date=(SELECT max(effective_date) from product_combinations where product_id='" + combineID.get(i) + "' AND effective_date<='" + memodate + "')");

                Log.e("query111", "SELECT combination_id FROM product_combinations WHERE product_id= '" + combineID.get(i) + "' AND combination_id!=0 AND effective_date=(SELECT max(effective_date) from product_combinations where product_id='" + combineID.get(i) + "' AND effective_date<='" + memodate + "')");
                Log.e("OUTER_QUERY_COUNT", "" + cursor.getCount());
                if (cursor != null) {
                    if (cursor.moveToFirst()) {
                        do {
                            combination_id = cursor.getString(0);
                            Cursor cursor1 = db.rawQuery("SELECT * FROM product_combinations WHERE combination_id= '" + cursor.getString(0) + "'");
                            Log.e("query112", "SELECT * FROM product_combinations WHERE combination_id= '" + cursor.getString(0) + "'");
                            Log.e("INNER QUERY_COUNT:", "" + cursor1.getCount());
                            if (cursor1 != null) {
                                if (cursor1.moveToFirst()) {
                                    ArrayList<String> combinationList = new ArrayList<String>();
                                    do {
                                        //.....combine id added  to list.......
                                        if (!combinationList.contains(cursor1.getString(1)))
                                            combinationList.add(cursor1.getString(1));
                                        Log.e("CombineID", cursor1.getString(1));

                                    } while (cursor1.moveToNext());

                                    if (ArrCombine.size() == 0) {
                                        ArrCombine.add(combinationList);
                                        Log.e("added to combine list", "added");
                                    } else {
                                        if (ArrCombine.contains(combinationList))
                                            Log.e("Duplicate", "True");
                                        else
                                            ArrCombine.add(combinationList);
                                    }
                                }
                            }

                            cursor1.close();
                        } while (cursor.moveToNext());
                    }
                }
                cursor.close();
            }

            Log.e("COMBINE ARRAY:", ArrCombine.toString());
            Log.e("ArrCombine.size()", ArrCombine.size() + "");
            Log.e("QUANTITY ARRAY", quantity.toString());

            for (int i = 0; i < ArrCombine.size(); i++) {
                double QUANTITY = 0;

                ArrayList<String> arrCheck = ArrCombine.get(i);
                Log.e("ArraySize:", arrCheck.size() + "");
                String comProduct = combineID.get(i);
                int index = inList.indexOf(combineID.get(i));

                for (int j = 0; j < arrCheck.size(); j++) {

                    Log.e(".............", ".............");
                    Log.e("COMBINE ID:", arrCheck.get(j));
                    Log.e("quantity:", getPreference(arrCheck.get(j)));
                    if (!getPreference(arrCheck.get(j)).equalsIgnoreCase(""))
                        QUANTITY = QUANTITY + Double.parseDouble(getPreference(arrCheck.get(j)));

                }
                Log.e("Given....QUANTITY", "" + QUANTITY);
                Log.e("INDi....inList", "" + inList.toString());
                Log.e("INDi....arrCheck", "" + arrCheck.toString());
                /// sql query to find combined quantity

                Double Combined_Quantity = 0.0;

                Cursor cursor = db.rawQuery("SELECT combination_id,min_quantity FROM product_combinations WHERE product_id= '" + arrCheck.get(0) + "' AND combination_id!=0 AND effective_date=(SELECT max(effective_date) from product_combinations where product_id='" + arrCheck.get(0) + "' AND effective_date<='" + memodate + "')");
                if (cursor != null) {
                    if (cursor.moveToFirst()) {
                        do {
//                            Combined_Quantity = Double.parseDouble(cursor.getString(1));
                            if (QUANTITY >= Double.parseDouble(cursor.getString(1))) {
                                Combined_Quantity = Double.parseDouble(cursor.getString(1));
                            }
                        } while (cursor.moveToNext());
                    }
                }
                cursor.close();

                Log.e("Combined_Quantity: ", "" + Combined_Quantity);

//		    	     if(inList.containsAll(arrCheck))
                if (QUANTITY >= Combined_Quantity) {

                    //Log.e("ArrCombine.get(i).get(index))",""+ArrCombine.get(i).get(index));
                    //Log.e("ArrCombine.get(index).get(i))",""+ArrCombine.get(index).get(i));
                    Log.e("QUANTITY111", "" + QUANTITY);

                    String ProductCombinationID = "";
//                    String query3="SELECT combination_id FROM product_combinations WHERE product_id='"+ArrCombine.get(i).get(0) +"' AND combination_id!=0  AND effective_date=(SELECT max(effective_date) from product_combinations where product_id='"+ArrCombine.get(i).get(0)+"' AND effective_date<='"+((ParentActivity) context).getCurrentDate()+"')";
                    String query3 = "SELECT combination_id FROM product_combinations WHERE product_id='" + ArrCombine.get(i).get(0) + "' AND combination_id!=0 AND min_quantity<=" + QUANTITY + "  AND effective_date=(SELECT max(effective_date) from product_combinations where product_id='" + ArrCombine.get(i).get(0) + "' AND effective_date<='" + memodate + "')";
                    Cursor cursor3 = db.rawQuery(query3);
                    if (cursor3.moveToFirst()) {
                        do {
                            ProductCombinationID = cursor3.getString(0);
                        } while (cursor3.moveToNext());
                    }
                    cursor3.close();
                    Log.e("ProductCombinationID", "..........." + ProductCombinationID);
                    if (CheckCombineQuantity(QUANTITY, ArrCombine.get(i).get(0), ProductCombinationID)) {
                        for (int j = 0; j < arrCheck.size(); j++) {
                            String combinationID = "";
//                            String query1="SELECT combination_id FROM product_combinations WHERE product_id='"+arrCheck.get(j) +"' AND combination_id!=0 AND effective_date=(SELECT max(effective_date) from product_combinations where product_id='"+arrCheck.get(j)+"' AND effective_date<='"+((ParentActivity) context).getCurrentDate()+"')";
                            String query1 = "SELECT combination_id FROM product_combinations WHERE product_id='" + arrCheck.get(j) + "' AND combination_id!=0 AND min_quantity<=" + QUANTITY + " AND effective_date=(SELECT max(effective_date) from product_combinations where product_id='" + arrCheck.get(j) + "' AND effective_date<='" + memodate + "')";
                            Log.e("query1", query1);
                            Cursor cursor1 = db.rawQuery(query1);
                            if (cursor1.moveToFirst()) {
                                do {
                                    combinationID = cursor1.getString(0);
                                } while (cursor1.moveToNext());
                            }cursor1.close();

                            Log.e("combinationID", combinationID);
                            String query2 = "SELECT price From product_combinations WHERE product_id='" + arrCheck.get(j) + "' AND combination_id='" + combinationID + "' AND effective_date=(SELECT max(effective_date) from product_combinations where product_id='" + arrCheck.get(j) + "' AND effective_date<='" + memodate + "') AND min_quantity<=" + QUANTITY + "  order by effective_date LIMIT 1";
                            Log.e("test111", query2);
                            Cursor cursor2 = db.rawQuery(query2);
                            if (cursor2.moveToFirst()) {
                                do {

                                    Log.e("test112:", cursor2.getString(0));
                                    savePreference("up" + arrCheck.get(j), "0");
                                    priceMap.put(arrCheck.get(j), cursor2.getString(0));

                                    //CheckSlapPrice(QUANTITY,arrCheck.get(j)  );

                                } while (cursor2.moveToNext());
                            }
                            cursor2.close();
                        }
                    } else {
                        slaveID.addAll(ArrCombine.get(i));
                        //ArrCombine.remove(i);
                        Log.e("RETURN1", "return1");
                        for (int t = 0; t < slaveID.size(); t++) {
                            Log.e("tese1112", slaveID.get(t));
                        }
                    }
                } else {
                    slaveID.addAll(ArrCombine.get(i));
                    for (int t = 0; t < slaveID.size(); t++) {
                        Log.e("tese1112", slaveID.get(t));
                    }

                    //ArrCombine.remove(i);
                }


            }
        }

        Log.e("..........", "......................");


        for (int i = 0; i < inList.size(); i++)
            Log.e("Selected ID", inList.get(i));


        Log.e("SLIVE SIZE:", "" + slaveID.size());

        for (int i = 0; i < slaveID.size(); i++) {

            if (inList.contains(slaveID.get(i))) {
                int index = inList.indexOf(slaveID.get(i));
                double Quantity = Double.parseDouble(quantity.get(index));
                if (!priceMap.containsKey(slaveID.get(i)))
                    Log.e("herecontains", CheckSlapPrice(Quantity, slaveID.get(i)));
                priceMap.put(slaveID.get(i), CheckSlapPrice(Quantity, slaveID.get(i)));
                vatMap.put(slaveID.get(i), CheckVat(slaveID.get(i)));
            }

        }


        Log.e("Quantity_slave", Quantity);

        for (int i = 0; i < generalID.size(); i++) {
            if (!priceMap.containsKey(generalID.get(i)))
                Log.e("herecontains_general", "check");
            priceMap.put(generalID.get(i), General_price(generalID.get(i)));
            vatMap.put(generalID.get(i), CheckVat(generalID.get(i)));
            //priceMap.put(generalID.get(i), "0");
        }

        if (!TargetCustomer.equalsIgnoreCase("0")) {
            for (int i = 0; i < inList.size(); i++) {
                String price = NGO_price(inList.get(i), quantity.get(i));
                if (!price.equalsIgnoreCase("0"))
                    priceMap.put(inList.get(i), price);
                Log.e("NGO", NGO_price(inList.get(i), quantity.get(i)));
            }
        }

        BPbonus_product.clear();
        BPbonus_product_temp.clear();
        discountmap.clear();
        discounttype.clear();
        Total_Discount = 0.0;
        Discounttext = "";
        txtBonusPolicy.setText("");
        discount_details.setText(Discounttext);
        root_product_id.clear();
        savePreference("tqty", "0");
        discount.setText("0.0");
        policy_ids.clear();
        checkBonusPolicy();

        if (TempData.editMemo.equalsIgnoreCase("true") && checkEligiblity(SalesMemoNo)&& memoeditable){
            //BPbonus_product_temp.clear();
            BPbonus_product.clear();
            memoeditable=false;
            getmemoBonusProduct(SalesMemoNo);
            Log.e("spsizetemp","sjkadn"+BPbonus_product.size());

            setBPProductBonus();
        }


        for (int i = 0; i < inList.size(); i++) {
            Log.e("ID: " + inList.get(i), "Price:" + priceMap.get(inList.get(i)));
            Log.e("...........", "......................");
            Log.e("...........", "..........product_id............" + getPreference("up" + itemListContent.get(i).get("product_id")));

            /*if(!getPreference("up"+itemListContent.get(i).get("product_id")).equalsIgnoreCase("0"))
            {
                itemListContent.get(i).put("general_price", getPreference("up"+itemListContent.get(i).get("product_id")));
                Log.e("", "++++++++++ general_price  "+getPreference("up"+itemListContent.get(i).get("product_id")));
                Log.e("", "i value=  "+i);
            }else {
                itemListContent.get(i).put("general_price", priceMap.get(inList.get(i)));
                Log.e("vvv", "vvv value=  "+i);
            }*/


            if (getPreference("up" + itemListContent.get(i).get("product_id")).equalsIgnoreCase("0")) {
                itemListContent.get(i).put("general_price", priceMap.get(inList.get(i)));
                Log.e("pricevalue", "vvv value=  " + priceMap.get(inList.get(i)));
            } else if (getPreference("up" + itemListContent.get(i).get("product_id")).equalsIgnoreCase("")) {
                itemListContent.get(i).put("general_price", priceMap.get(inList.get(i)));
                Log.e("pricevalue", "vvv value=  " + priceMap.get(inList.get(i)));
            } else {
                itemListContent.get(i).put("general_price", getPreference("up" + itemListContent.get(i).get("product_id")));
                Log.e("price", "++++++++++ general_price  " + getPreference("up" + itemListContent.get(i).get("product_id")));
                Log.e("pricevalue", "i value=  " + i);
            }

            itemListContent.get(i).put("vat", vatMap.get(inList.get(i)));

        }

        double sum = 0.0;
        double sumvat = 0.0;


        for (int i = 0; i < itemListContent.size(); i++) {
            HashMap<String, String> map = itemListContent.get(i);
            Log.e("Tgeneral price list", map.get("general_price") + "loth");
            Log.e("", "XXXXXXXXXXXXXXXXXXXXXXXXX  general_price  " + map.get("general_price"));
            Log.e("", "XXXXXXXXXXXXXXXXXXXXXXXXX  quantity " + map.get("quantity"));
            sum = sum + (Double.parseDouble(map.get("general_price")) * Double.parseDouble(map.get("quantity")));


            String vat = map.get("vat");
            Log.e("vatsvalue", vat);

            String vatget = map.get("vat");
            Double val = calculateVat(map.get("general_price"), vatget, map.get("quantity"), map.get("product_id"));
            vatvalue = String.valueOf(val);
            Log.e("vatssvaluess", vat);

            //Log.e("vatval",vatvalue);
            sumvat = sumvat + Double.parseDouble(vatvalue);
        }

        Log.e("sumvat", String.valueOf(sumvat));

        txtTotal.setText(String.valueOf(((ParentActivity) context).roundTwoDecimals(Double.parseDouble("" + sum))));
        if (!TextUtils.isEmpty(discount.getText().toString().trim())) {
            sum = sum - Double.parseDouble(discount.getText().toString().trim());
        }

        netpayable.setText(String.valueOf(((ParentActivity) context).roundTwoDecimals(Double.parseDouble("" + sum))));//;//String.valueOf(((ParentActivity) context).roundTwoDecimals(Double.parseDouble(""+sum))));
        txtTotalVat.setText(String.valueOf(((ParentActivity) context).roundTwoDecimals(Double.parseDouble("" + sumvat))));

        if (TempData.InstituteID.equalsIgnoreCase("0") || TempData.InstituteID.equalsIgnoreCase(""))
            etPayment.setText(netpayable.getText().toString());

        double paymentAmunt = 0.0;
        double totalAmount = 0.0;
        totalAmount = Double.parseDouble(netpayable.getText().toString());

        paymentAmunt = Double.parseDouble(etPayment.getText().toString());
        if (paymentAmunt > totalAmount) {
            txtDueChanged.setText("Change:");
            //String String.valueOf(((ParentActivity) context).roundTwoDecimals(Double.parseDouble(""+sum)));
            txtCredit.setText(String.valueOf(paymentAmunt - totalAmount));


        } else {
            txtDueChanged.setText("Due:");
            txtCredit.setText(String.valueOf(totalAmount - paymentAmunt));
        }

        BonusCalculation(itemListContent);
        notifyDataSetChanged();
    }

    public void UpdateDistPrice() {
        ArrayList<ArrayList<String>> ArrCombine = new ArrayList<ArrayList<String>>();
        ArrayList<String> slaveID = new ArrayList<String>();
        ArrayList<String> generalID = new ArrayList<String>();
        ArrayList<String> combineID = new ArrayList<String>();
        ArrayList<String> inList = new ArrayList<String>();
        ArrayList<String> quantity = new ArrayList<String>();

        for (int i = 0; i < itemListContent.size(); i++) {
            inList.add(itemListContent.get(i).get("product_id"));
            Log.e("IDDDDDDDDDDDDDDDDDD:", itemListContent.get(i).get("product_id"));
        }

        for (int i = 0; i < itemListContent.size(); i++) {
            quantity.add(itemListContent.get(i).get("quantity"));
            savePreference(itemListContent.get(i).get("product_id"), itemListContent.get(i).get("quantity"));

            Log.e("quantity:", itemListContent.get(i).get("quantity"));
        }

        HashMap<String, String> priceMap = new HashMap<String, String>();
        HashMap<String, String> vatMap = new HashMap<String, String>();

        String byPassNow = "YES";
        if (!TargetCustomer.equalsIgnoreCase("0")) {
            for (int i = 0; i < inList.size(); i++) {
                priceMap.put(inList.get(i), NGO_price(inList.get(i), quantity.get(i)));
                Log.e("NGO", NGO_price(inList.get(i), quantity.get(i)));
            }
        }

        if (TargetCustomer.equalsIgnoreCase("0") || byPassNow == "YES") {
            InstietuteID = "0";

            for (int i = 0; i < inList.size(); i++) {
                Log.e("PRISING TYPE: ", inList.get(i) + ": " + DistCheckPriceType(inList.get(i)));
                if (DistCheckPriceType(inList.get(i)).equalsIgnoreCase("COMBINE"))
                    combineID.add(inList.get(i));
                if (DistCheckPriceType(inList.get(i)).equalsIgnoreCase("SLAVE"))
                    slaveID.add(inList.get(i));
                if (DistCheckPriceType(inList.get(i)).equalsIgnoreCase("GENERAL"))
                    generalID.add(inList.get(i));
            }


            Log.e("COMBINE SIZE:", "" + combineID.size());
            String combination_id = "";
            for (int i = 0; i < combineID.size(); i++) {
                vatMap.put(combineID.get(i), CheckVatForDist(combineID.get(i)));
                Cursor cursor = db.rawQuery("SELECT combination_id FROM distributor_product_combinations WHERE product_id= '" + combineID.get(i) + "' AND combination_id!=0 AND effective_date=(SELECT max(effective_date) from distributor_product_combinations where product_id='" + combineID.get(i) + "' AND effective_date<='" + memodate + "')");

                Log.e("OUTER_QUERY:", "SELECT combination_id FROM distributor_product_combinations WHERE product_id= '" + combineID.get(i) + "' AND combination_id!=0");
                Log.e("OUTER_QUERY_COUNT", "" + cursor.getCount());
                if (cursor != null) {
                    if (cursor.moveToFirst()) {
                        do {
                            combination_id = cursor.getString(0);
                            Cursor cursor1 = db.rawQuery("SELECT * FROM distributor_product_combinations WHERE combination_id= '" + cursor.getString(0) + "'");
                            Log.e("INNER QUERY:", "SELECT * FROM distributor_product_combinations WHERE combination_id= '" + cursor.getString(0) + "'");
                            Log.e("INNER QUERY_COUNT:", "" + cursor1.getCount());
                            if (cursor1 != null) {
                                if (cursor1.moveToFirst()) {
                                    ArrayList<String> combinationList = new ArrayList<String>();
                                    do {
                                        //.....combine id added  to list.......
                                        if (!combinationList.contains(cursor1.getString(1)))
                                            combinationList.add(cursor1.getString(1));
                                        Log.e("CombineID", cursor1.getString(1));

                                    } while (cursor1.moveToNext());

                                    if (ArrCombine.size() == 0) {
                                        ArrCombine.add(combinationList);
                                        Log.e("added to combine list", "added");
                                    } else {
                                        if (ArrCombine.contains(combinationList))
                                            Log.e("Duplicate", "True");
                                        else
                                            ArrCombine.add(combinationList);
                                    }
                                }
                            }


                        } while (cursor.moveToNext());
                    }
                }
            }

            Log.e("COMBINE ARRAY:", ArrCombine.toString());
            Log.e("ArrCombine.size()", ArrCombine.size() + "");
            Log.e("QUANTITY ARRAY", quantity.toString());

            for (int i = 0; i < ArrCombine.size(); i++) {
                double QUANTITY = 0;

                ArrayList<String> arrCheck = ArrCombine.get(i);
                Log.e("ArraySize:", arrCheck.size() + "");
                String comProduct = combineID.get(i);
                int index = inList.indexOf(combineID.get(i));

                for (int j = 0; j < arrCheck.size(); j++) {

                    Log.e(".............", ".............");
                    Log.e("COMBINE ID:", arrCheck.get(j));
                    if (!getPreference(arrCheck.get(j)).equalsIgnoreCase(""))
                        QUANTITY = QUANTITY + Double.parseDouble(getPreference(arrCheck.get(j)));

                }
                Log.e("Given....QUANTITY", "" + QUANTITY);
                Log.e("INDi....inList", "" + inList.toString());
                Log.e("INDi....arrCheck", "" + arrCheck.toString());
                /// sql query to find combined quantity

                Double Combined_Quantity = 0.0;

                Cursor cursor = db.rawQuery("SELECT combination_id,min_quantity FROM distributor_product_combinations WHERE product_id= '" + arrCheck.get(0) + "' AND combination_id!=0 AND effective_date=(SELECT max(effective_date) from distributor_product_combinations where product_id='" + arrCheck.get(0) + "' AND effective_date<='" + memodate + "')");
                if (cursor != null) {
                    if (cursor.moveToFirst()) {
                        do {
//                            Combined_Quantity = Double.parseDouble(cursor.getString(1));
                            if (QUANTITY >= Double.parseDouble(cursor.getString(1))) {
                                Combined_Quantity = Double.parseDouble(cursor.getString(1));
                            }
                        } while (cursor.moveToNext());
                    }
                }

                Log.e("Combined_Quantity: ", "" + Combined_Quantity);

//		    	     if(inList.containsAll(arrCheck))
                if (QUANTITY >= Combined_Quantity) {

                    //Log.e("ArrCombine.get(i).get(index))",""+ArrCombine.get(i).get(index));
                    //Log.e("ArrCombine.get(index).get(i))",""+ArrCombine.get(index).get(i));
                    Log.e("QUANTITY111", "" + QUANTITY);

                    String ProductCombinationID = "";
//                    String query3="SELECT combination_id FROM distributor_product_combinations WHERE product_id='"+ArrCombine.get(i).get(0) +"' AND combination_id!=0  AND effective_date=(SELECT max(effective_date) from distributor_product_combinations where product_id='"+ArrCombine.get(i).get(0)+"' AND effective_date<='"+((ParentActivity) context).getCurrentDate()+"')";
                    String query3 = "SELECT combination_id FROM distributor_product_combinations WHERE product_id='" + ArrCombine.get(i).get(0) + "' AND combination_id!=0 AND min_quantity<=" + QUANTITY + "  AND effective_date=(SELECT max(effective_date) from distributor_product_combinations where product_id='" + ArrCombine.get(i).get(0) + "' AND effective_date<='" + memodate + "')";

                    Cursor cursor3 = db.rawQuery(query3);
                    if (cursor3.moveToFirst()) {
                        do {
                            ProductCombinationID = cursor3.getString(0);
                        } while (cursor3.moveToNext());
                    }

                    Log.e("ProductCombinationID", "..........." + ProductCombinationID);
                    if (DistCheckCombineQuantity(QUANTITY, ArrCombine.get(i).get(0), ProductCombinationID)) {
                        for (int j = 0; j < arrCheck.size(); j++) {
                            String combinationID = "";
//                            String query1="SELECT combination_id FROM distributor_product_combinations WHERE product_id='"+arrCheck.get(j) +"' AND combination_id!=0 AND effective_date=(SELECT max(effective_date) from distributor_product_combinations where product_id='"+arrCheck.get(j)+"' AND effective_date<='"+((ParentActivity) context).getCurrentDate()+"')";
                            String query1 = "SELECT combination_id FROM distributor_product_combinations WHERE product_id='" + arrCheck.get(j) + "' AND combination_id!=0 AND min_quantity<=" + QUANTITY + " AND effective_date=(SELECT max(effective_date) from distributor_product_combinations where product_id='" + arrCheck.get(j) + "' AND effective_date<='" + memodate + "')";
                            Log.e("query1", query1);
                            Cursor cursor1 = db.rawQuery(query1);
                            if (cursor1.moveToFirst()) {
                                do {
                                    combinationID = cursor1.getString(0);
                                } while (cursor1.moveToNext());
                            }

                            Log.e("combinationID", combinationID);
                            String query2 = "SELECT price From distributor_product_combinations WHERE product_id='" + arrCheck.get(j) + "' AND combination_id='" + combinationID + "' AND effective_date=(SELECT max(effective_date) from distributor_product_combinations where product_id='" + arrCheck.get(j) + "' AND effective_date<='" + memodate + "') AND min_quantity<=" + QUANTITY + "  order by effective_date LIMIT 1";
                            Log.e("COMBINATION PRICE QRY:", query2);
                            Cursor cursor2 = db.rawQuery(query2);
                            if (cursor2.moveToFirst()) {
                                do {
                                    Log.e("COMBINATION_Price:", cursor2.getString(0));
                                    priceMap.put(arrCheck.get(j), cursor2.getString(0));
                                } while (cursor2.moveToNext());
                            }
                        }
                    } else {
                        slaveID.addAll(ArrCombine.get(i));
                        //ArrCombine.remove(i);
                        Log.e("RETURN1", "return1");
                    }
                } else {
                    slaveID.addAll(ArrCombine.get(i));
                    //ArrCombine.remove(i);
                }


            }
        }

        Log.e("..........", "......................");


        for (int i = 0; i < inList.size(); i++)
            Log.e("Selected ID", inList.get(i));


        Log.e("SLIVE SIZE:", "" + slaveID.size());
        for (int i = 0; i < slaveID.size(); i++) {
            if (inList.contains(slaveID.get(i))) {
                int index = inList.indexOf(slaveID.get(i));
                double Quantity = Double.parseDouble(quantity.get(index));
                if (!priceMap.containsKey(slaveID.get(i)))
                    priceMap.put(slaveID.get(i), DistCheckSlapPrice(Quantity, slaveID.get(i)));
                vatMap.put(slaveID.get(i), CheckVatForDist(slaveID.get(i)));
            }

        }

        for (int i = 0; i < generalID.size(); i++) {
            if (!priceMap.containsKey(generalID.get(i)))
                priceMap.put(generalID.get(i), DistGeneral_price(generalID.get(i)));
            vatMap.put(generalID.get(i), CheckVatForDist(generalID.get(i)));
            //priceMap.put(generalID.get(i), "0");
        }

        for (int i = 0; i < inList.size(); i++) {
            Log.e("ID: " + inList.get(i), "Price:" + priceMap.get(inList.get(i)));
            Log.e("...........", "......................");
            Log.e("...........", "..........product_id............" + getPreference("up" + itemListContent.get(i).get("product_id")));

            /*if(!getPreference("up"+itemListContent.get(i).get("product_id")).equalsIgnoreCase("0"))
            {
                itemListContent.get(i).put("general_price", getPreference("up"+itemListContent.get(i).get("product_id")));
                Log.e("", "++++++++++ general_price  "+getPreference("up"+itemListContent.get(i).get("product_id")));
                Log.e("", "i value=  "+i);
            }else {
                itemListContent.get(i).put("general_price", priceMap.get(inList.get(i)));
                Log.e("vvv", "vvv value=  "+i);
            }*/



            itemListContent.get(i).put("vat", vatMap.get(inList.get(i)));
            if (getPreference("up" + itemListContent.get(i).get("product_id")).equalsIgnoreCase("0")) {
                itemListContent.get(i).put("general_price", priceMap.get(inList.get(i)));
                Log.e("vvv", "vvv value=  " + i);
            } else if (getPreference("up" + itemListContent.get(i).get("product_id")).equalsIgnoreCase("")) {
                itemListContent.get(i).put("general_price", priceMap.get(inList.get(i)));
                Log.e("vvv", "vvv value=  " + i);
            } else {
                itemListContent.get(i).put("general_price", getPreference("up" + itemListContent.get(i).get("product_id")));
                Log.e("", "++++++++++ general_price  " + getPreference("up" + itemListContent.get(i).get("product_id")));
                Log.e("", "i value=  " + i);
            }

        }

        double sum = 0.0;
        double sumvat = 0.0;

        for (int i = 0; i < itemListContent.size(); i++) {
            HashMap<String, String> map = itemListContent.get(i);
            Log.e("Tgeneral price list", map.get("general_price"));
            Log.e("", "XXXXXXXXXXXXXXXXXXXXXXXXX  general_price  " + map.get("general_price"));
            Log.e("", "XXXXXXXXXXXXXXXXXXXXXXXXX  quantity " + map.get("quantity"));
            sum = sum + (Double.parseDouble(map.get("general_price")) * Double.parseDouble(map.get("quantity")));

            String vat = map.get("vat");
            Log.e("vatss", vat);


            String vatget = map.get("vat");
            Double val = calculateVat(map.get("general_price"), vatget, map.get("quantity"), map.get("product_id"));
            vatvalue = String.valueOf(val);

            Log.e("vatval", vatvalue);
            sumvat = sumvat + Double.parseDouble(vatvalue);
        }
        Log.e("sumvat", String.valueOf(sumvat));

        txtTotal.setText(String.valueOf(((ParentActivity) context).roundTwoDecimals(Double.parseDouble("" + sum))));
        if (!TextUtils.isEmpty(discount.getText().toString().trim())) {
            sum = sum - Double.parseDouble(discount.getText().toString().trim());
        }

        netpayable.setText(String.valueOf(((ParentActivity) context).roundTwoDecimals(Double.parseDouble("" + sum))));//;//String.valueOf(((ParentActivity) context).roundTwoDecimals(Double.parseDouble(""+sum))));
        txtTotalVat.setText(String.valueOf(((ParentActivity) context).roundTwoDecimals(Double.parseDouble("" + sumvat))));

        if (TempData.InstituteID.equalsIgnoreCase("0") || TempData.InstituteID.equalsIgnoreCase(""))
            etPayment.setText(netpayable.getText().toString());

        double paymentAmunt = 0.0;
        double totalAmount = 0.0;
        totalAmount = Double.parseDouble(netpayable.getText().toString());

        paymentAmunt = Double.parseDouble(etPayment.getText().toString());
        if (paymentAmunt > totalAmount) {
            txtDueChanged.setText("Change:");
            //String String.valueOf(((ParentActivity) context).roundTwoDecimals(Double.parseDouble(""+sum)));
            txtCredit.setText(String.valueOf(paymentAmunt - totalAmount));


        } else {
            txtDueChanged.setText("Due:");
            txtCredit.setText(String.valueOf(totalAmount - paymentAmunt));
        }

        BonusCalculation(itemListContent);
        notifyDataSetChanged();
    }

    public void UpdateWaterPrice() {
        ArrayList<ArrayList<String>> ArrCombine = new ArrayList<ArrayList<String>>();
        ArrayList<String> slaveID = new ArrayList<String>();
        ArrayList<String> generalID = new ArrayList<String>();
        ArrayList<String> combineID = new ArrayList<String>();
        ArrayList<String> inList = new ArrayList<String>();
        ArrayList<String> quantity = new ArrayList<String>();

        for (int i = 0; i < itemListContent.size(); i++) {
            inList.add(itemListContent.get(i).get("product_id"));
            Log.e("IDDDDDDDDDDDDDDDDDD:", itemListContent.get(i).get("product_id"));
        }
        for (int i = 0; i < itemListContent.size(); i++) {
            quantity.add(itemListContent.get(i).get("quantity"));
            savePreference(itemListContent.get(i).get("product_id"), itemListContent.get(i).get("quantity"));

            Log.e("quantity:", itemListContent.get(i).get("quantity"));
        }

        HashMap<String, String> priceMap = new HashMap<String, String>();
        HashMap<String, String> vatMap = new HashMap<String, String>();

        String byPassNow = "YES";
        Log.e("NGO", TargetCustomer);
        if (!TargetCustomer.equalsIgnoreCase("0")) {
            for (int i = 0; i < inList.size(); i++) {
                priceMap.put(inList.get(i), NGO_price(inList.get(i), quantity.get(i)));
                Log.e("NGO", NGO_price(inList.get(i), quantity.get(i)));
            }
        }

        if (TargetCustomer.equalsIgnoreCase("0") || byPassNow == "YES") {
            InstietuteID = "0";

            for (int i = 0; i < inList.size(); i++) {
                Log.e("PRISING TYPE: ", inList.get(i) + ": " + WaterCheckPriceType(inList.get(i)));
                if (WaterCheckPriceType(inList.get(i)).equalsIgnoreCase("COMBINE"))
                    combineID.add(inList.get(i));
                if (WaterCheckPriceType(inList.get(i)).equalsIgnoreCase("SLAVE"))
                    slaveID.add(inList.get(i));
                if (WaterCheckPriceType(inList.get(i)).equalsIgnoreCase("GENERAL"))
                    generalID.add(inList.get(i));
            }


            Log.e("COMBINE SIZE:", "" + combineID.size());
            String combination_id = "";
            for (int i = 0; i < combineID.size(); i++) {
                vatMap.put(combineID.get(i), CheckVatForHotelAndRestaurant(combineID.get(i)));
                Cursor cursor = db.rawQuery("SELECT combination_id FROM water_product_combination WHERE product_id= '" + combineID.get(i) + "' AND combination_id!=0 AND effective_date=(SELECT max(effective_date) from water_product_combination where product_id='" + combineID.get(i) + "' AND effective_date<='" + memodate + "')");

                Log.e("OUTER_QUERY:", "SELECT combination_id FROM water_product_combination WHERE product_id= '" + combineID.get(i) + "' AND combination_id!=0");
                Log.e("OUTER_QUERY_COUNT", "" + cursor.getCount());
                if (cursor != null) {
                    if (cursor.moveToFirst()) {
                        do {
                            combination_id = cursor.getString(0);
                            Cursor cursor1 = db.rawQuery("SELECT * FROM water_product_combination WHERE combination_id= '" + cursor.getString(0) + "'");
                            Log.e("INNER QUERY:", "SELECT * FROM water_product_combination WHERE combination_id= '" + cursor.getString(0) + "'");
                            Log.e("INNER QUERY_COUNT:", "" + cursor1.getCount());
                            if (cursor1 != null) {
                                if (cursor1.moveToFirst()) {
                                    ArrayList<String> combinationList = new ArrayList<String>();
                                    do {
                                        //.....combine id added  to list.......
                                        if (!combinationList.contains(cursor1.getString(1)))
                                            combinationList.add(cursor1.getString(1));
                                        Log.e("CombineID", cursor1.getString(1));

                                    } while (cursor1.moveToNext());

                                    if (ArrCombine.size() == 0) {
                                        ArrCombine.add(combinationList);
                                        Log.e("added to combine list", "added");
                                    } else {
                                        if (ArrCombine.contains(combinationList))
                                            Log.e("Duplicate", "True");
                                        else
                                            ArrCombine.add(combinationList);
                                    }
                                }
                            }


                        } while (cursor.moveToNext());
                    }
                }
            }

            Log.e("COMBINE ARRAY:", ArrCombine.toString());
            Log.e("ArrCombine.size()", ArrCombine.size() + "");
            Log.e("QUANTITY ARRAY", quantity.toString());

            for (int i = 0; i < ArrCombine.size(); i++) {

                double QUANTITY = 0;

                ArrayList<String> arrCheck = ArrCombine.get(i);
                Log.e("ArraySize:", arrCheck.size() + "");
                String comProduct = combineID.get(i);
                int index = inList.indexOf(combineID.get(i));

                for (int j = 0; j < arrCheck.size(); j++) {

                    Log.e(".............", ".............");
                    Log.e("COMBINE ID:", arrCheck.get(j));
                    if (!getPreference(arrCheck.get(j)).equalsIgnoreCase(""))
                        QUANTITY = QUANTITY + Double.parseDouble(getPreference(arrCheck.get(j)));
                }

                Log.e("Given....QUANTITY", "" + QUANTITY);
                Log.e("INDi....inList", "" + inList.toString());
                Log.e("INDi....arrCheck", "" + arrCheck.toString());
                /// sql query to find combined quantity

                Double Combined_Quantity = 0.0;

                Cursor cursor = db.rawQuery("SELECT combination_id,min_quantity FROM water_product_combination WHERE product_id= '" + arrCheck.get(0) + "' AND combination_id!=0 AND effective_date=(SELECT max(effective_date) from water_product_combination where product_id='" + arrCheck.get(0) + "' AND effective_date<='" + memodate + "')");
                if (cursor != null) {
                    if (cursor.moveToFirst()) {
                        do {
//                            Combined_Quantity = Double.parseDouble(cursor.getString(1));
                            if (QUANTITY >= Double.parseDouble(cursor.getString(1))) {
                                Combined_Quantity = Double.parseDouble(cursor.getString(1));
                            }
                        } while (cursor.moveToNext());
                    }
                }

                Log.e("Combined_Quantity: ", "" + Combined_Quantity);

//		    	     if(inList.containsAll(arrCheck))
                if (QUANTITY >= Combined_Quantity) {

                    //Log.e("ArrCombine.get(i).get(index))",""+ArrCombine.get(i).get(index));
                    //Log.e("ArrCombine.get(index).get(i))",""+ArrCombine.get(index).get(i));
                    Log.e("QUANTITY111", "" + QUANTITY);

                    String ProductCombinationID = "";
//                    String query3="SELECT combination_id FROM distributor_product_combinations WHERE product_id='"+ArrCombine.get(i).get(0) +"' AND combination_id!=0  AND effective_date=(SELECT max(effective_date) from distributor_product_combinations where product_id='"+ArrCombine.get(i).get(0)+"' AND effective_date<='"+((ParentActivity) context).getCurrentDate()+"')";
                    String query3 = "SELECT combination_id FROM water_product_combination WHERE product_id='" + ArrCombine.get(i).get(0) + "' AND combination_id!=0 AND min_quantity<=" + QUANTITY + "  AND effective_date=(SELECT max(effective_date) from water_product_combination where product_id='" + ArrCombine.get(i).get(0) + "' AND effective_date<='" + memodate + "')";
                    Cursor cursor3 = db.rawQuery(query3);
                    if (cursor3.moveToFirst()) {
                        do {
                            ProductCombinationID = cursor3.getString(0);
                        } while (cursor3.moveToNext());
                    }

                    Log.e("ProductCombinationID", "..........." + ProductCombinationID);
                    if (WaterCheckCombineQuantity(QUANTITY, ArrCombine.get(i).get(0), ProductCombinationID)) {
                        for (int j = 0; j < arrCheck.size(); j++) {
                            String combinationID = "";
//                            String query1="SELECT combination_id FROM distributor_product_combinations WHERE product_id='"+arrCheck.get(j) +"' AND combination_id!=0 AND effective_date=(SELECT max(effective_date) from distributor_product_combinations where product_id='"+arrCheck.get(j)+"' AND effective_date<='"+((ParentActivity) context).getCurrentDate()+"')";
                            String query1 = "SELECT combination_id FROM water_product_combination WHERE product_id='" + arrCheck.get(j) + "' AND combination_id!=0 AND min_quantity<=" + QUANTITY + " AND effective_date=(SELECT max(effective_date) from water_product_combination where product_id='" + arrCheck.get(j) + "' AND effective_date<='" + memodate + "')";
                            Log.e("query1", query1);
                            Cursor cursor1 = db.rawQuery(query1);
                            if (cursor1.moveToFirst()) {
                                do {
                                    combinationID = cursor1.getString(0);
                                } while (cursor1.moveToNext());
                            }

                            Log.e("combinationID", combinationID);
                            String query2 = "SELECT price From water_product_combination WHERE product_id='" + arrCheck.get(j) + "' AND combination_id='" + combinationID + "' AND effective_date=(SELECT max(effective_date) from water_product_combination where product_id='" + arrCheck.get(j) + "' AND effective_date<='" + memodate + "') AND min_quantity<=" + QUANTITY + "  order by effective_date LIMIT 1";
                            Log.e("COMBINATION PRICE QRY:", query2);
                            Cursor cursor2 = db.rawQuery(query2);
                            if (cursor2.moveToFirst()) {
                                do {
                                    Log.e("COMBINATION_Price:", cursor2.getString(0));
                                    priceMap.put(arrCheck.get(j), cursor2.getString(0));
                                } while (cursor2.moveToNext());
                            }
                        }
                    } else {
                        slaveID.addAll(ArrCombine.get(i));
                        //ArrCombine.remove(i);
                        Log.e("RETURN1", "return1");
                    }
                } else {
                    slaveID.addAll(ArrCombine.get(i));
                    //ArrCombine.remove(i);
                }


            }
        }

        Log.e("..........", "......................");


        for (int i = 0; i < inList.size(); i++)
            Log.e("Selected ID", inList.get(i));


        Log.e("SLIVE SIZE:", "" + slaveID.size());
        for (int i = 0; i < slaveID.size(); i++) {
            if (inList.contains(slaveID.get(i))) {
                int index = inList.indexOf(slaveID.get(i));
                double Quantity = Double.parseDouble(quantity.get(index));
                if (!priceMap.containsKey(slaveID.get(i)))
                    priceMap.put(slaveID.get(i), WaterCheckSlapPrice(Quantity, slaveID.get(i)));
                vatMap.put(slaveID.get(i), CheckVatForHotelAndRestaurant(slaveID.get(i)));
            }

        }

        for (int i = 0; i < generalID.size(); i++) {
            if (!priceMap.containsKey(generalID.get(i)))
                priceMap.put(generalID.get(i), WaterGeneral_price(generalID.get(i)));
            vatMap.put(generalID.get(i), CheckVatForHotelAndRestaurant(generalID.get(i)));
            //priceMap.put(generalID.get(i), "0");
        }


        if (!TargetCustomer.equalsIgnoreCase("0")) {
            for (int i = 0; i < inList.size(); i++) {
                String price = NGO_price(inList.get(i), quantity.get(i));
                if (!price.equalsIgnoreCase("0"))
                    priceMap.put(inList.get(i), price);
                Log.e("NGO", NGO_price(inList.get(i), quantity.get(i)));
            }
        }


        for (int i = 0; i < inList.size(); i++) {
            Log.e("ID: " + inList.get(i), "Price:" + priceMap.get(inList.get(i)));
            Log.e("...........", "......................");
            Log.e("...........", "..........product_id............" + getPreference("up" + itemListContent.get(i).get("product_id")));

            /*if(!getPreference("up"+itemListContent.get(i).get("product_id")).equalsIgnoreCase("0"))
            {
                itemListContent.get(i).put("general_price", getPreference("up"+itemListContent.get(i).get("product_id")));
                Log.e("", "++++++++++ general_price  "+getPreference("up"+itemListContent.get(i).get("product_id")));
                Log.e("", "i value=  "+i);
            }else {
                itemListContent.get(i).put("general_price", priceMap.get(inList.get(i)));
                Log.e("vvv", "vvv value=  "+i);
            }*/

            itemListContent.get(i).put("vat", vatMap.get(inList.get(i)));
            if (getPreference("up" + itemListContent.get(i).get("product_id")).equalsIgnoreCase("0")) {
                itemListContent.get(i).put("general_price", priceMap.get(inList.get(i)));
                Log.e("vvv", "vvv value=  " + i);
            } else if (getPreference("up" + itemListContent.get(i).get("product_id")).equalsIgnoreCase("")) {
                itemListContent.get(i).put("general_price", priceMap.get(inList.get(i)));
                Log.e("vvv", "vvv value=  " + i);
            } else {
                itemListContent.get(i).put("general_price", getPreference("up" + itemListContent.get(i).get("product_id")));
                Log.e("", "++++++++++ general_price  " + getPreference("up" + itemListContent.get(i).get("product_id")));
                Log.e("", "i value=  " + i);
            }


        }

        double sum = 0.0;
        double sumvat = 0.0;

        for (int i = 0; i < itemListContent.size(); i++) {
            HashMap<String, String> map = itemListContent.get(i);
            Log.e("Tgeneral price list", map.get("general_price"));
            Log.e("", "XXXXXXXXXXXXXXXXXXXXXXXXX  general_price  " + map.get("general_price"));
            Log.e("", "XXXXXXXXXXXXXXXXXXXXXXXXX  quantity " + map.get("quantity"));
            sum = sum + (Double.parseDouble(map.get("general_price")) * Double.parseDouble(map.get("quantity")));

            String vat = map.get("vat");
            Log.e("vatss", vat);


            String vatget = map.get("vat");
            Double val = calculateVat(map.get("general_price"), vatget, map.get("quantity"), map.get("product_id"));
            vatvalue = String.valueOf(val);

            Log.e("vatval", vatvalue);
            sumvat = sumvat + Double.parseDouble(vatvalue);
        }Log.e("sumvat", String.valueOf(sumvat));

        txtTotal.setText(String.valueOf(((ParentActivity) context).roundTwoDecimals(Double.parseDouble("" + sum))));
        if (!TextUtils.isEmpty(discount.getText().toString().trim())) {
            sum = sum - Double.parseDouble(discount.getText().toString().trim());
        }

        netpayable.setText(String.valueOf(((ParentActivity) context).roundTwoDecimals(Double.parseDouble("" + sum))));//;//String.valueOf(((ParentActivity) context).roundTwoDecimals(Double.parseDouble(""+sum))));
        txtTotalVat.setText(String.valueOf(((ParentActivity) context).roundTwoDecimals(Double.parseDouble("" + sumvat))));

        if (TempData.InstituteID.equalsIgnoreCase("0") || TempData.InstituteID.equalsIgnoreCase(""))
            etPayment.setText(netpayable.getText().toString());

        double paymentAmunt = 0.0;
        double totalAmount = 0.0;
        totalAmount = Double.parseDouble(netpayable.getText().toString());

        paymentAmunt = Double.parseDouble(etPayment.getText().toString());
        if (paymentAmunt > totalAmount) {
            txtDueChanged.setText("Change:");
            //String String.valueOf(((ParentActivity) context).roundTwoDecimals(Double.parseDouble(""+sum)));
            txtCredit.setText(String.valueOf(paymentAmunt - totalAmount));


        } else {
            txtDueChanged.setText("Due:");
            txtCredit.setText(String.valueOf(totalAmount - paymentAmunt));
        }

        BonusCalculation(itemListContent);
        notifyDataSetChanged();
    }

    private void checkBonusPolicy() {
        Log.e("func_bonus_check", "bonus_policy_check");

        Cursor cursor = db.rawQuery("select beg.policy_id from Bonus_Eligible_Outlets as beo inner Join Bonus_Eligible_Group beg on beg.group_id = beo.group_id where beo.outlet_id='" + outlet_ID + "'", "Bonus_product_Policy1");

        if (cursor != null && cursor.getCount() > 0) {
            cursor.moveToFirst();
            do {
                setBonusPolicy(cursor.getString(0));
            } while (cursor.moveToNext());


        }
        cursor.close();
        Cursor cursor1 = db.rawQuery("select beoc.policy_id from outlets as o inner Join Bonus_Eligible_Outlet_Categories beoc on beoc.category_id = o.outlet_category_id where o.outlet_id='" + outlet_ID + "'", "Bonus_product_Policy2");

        if (cursor1 != null && cursor1.getCount() > 0) {
            cursor1.moveToFirst();
            do {
                setBonusPolicy(cursor1.getString(0));
            } while (cursor1.moveToNext());

        }
        cursor1.close();

    }

    private void setBonusPolicy(String policy_id) {

        Log.e("func_bonus", "bonus_policy");

        Cursor cursor = db.rawQuery("select * from Policy_Table where policy_id='" + policy_id + "' and start_date<='" + memodate + "' and end_date>='" + memodate + "'", "Bonus_product_Policy3");
        cursor.moveToFirst();

        Log.e("setpolicyfun__", DatabaseUtils.dumpCursorToString(cursor));

        if (cursor != null && cursor.getCount() > 0) {

            if (isRootProductAvailable(policy_id)) {
                try{
                    get_Option_products(policy_id);

                }

                catch (NumberFormatException e){
                    e.printStackTrace();
                }

            } else
              messionFailed(policy_id);

        } else
            messionFailed(policy_id);
        cursor.close();

    }

    private void get_Option_products(String policy_id) {

        Double qty = 0.0;

        inPolicyProductlist.clear();

        Cursor cursor = db.rawQuery("select distinct root_product_id from policy_root_product where policy_id='" + policy_id + "'", "Bonus_product_Policy4");
        cursor.moveToFirst();
        if (cursor != null && cursor.getCount() > 0) {

            for (int i = 0; i < cursor.getCount(); i++) {

                Log.e("policyqty", getPreference(cursor.getString(0)));
                if (Double.parseDouble(getPreference(cursor.getString(0))) > 0) {
                    inPolicyProductlist.add(cursor.getString(0));
                    qty = qty + Double.parseDouble(getPreference(cursor.getString(0)));
                }

                cursor.moveToNext();

            }

            Log.e("qntity_id", String.valueOf(qty));

            setPolicyType(qty, policy_id);


            //TODO show discount amount

        }else {
            messionFailed(policy_id);
        }
        cursor.close();

    }

    private void setPolicyType(Double qty, String policy_id) {

        Quantity= String.valueOf(qty);

        Log.e("minqty", qty + "");

        if (qty <= 0)
            return;

        final Cursor cursor1 = db.rawQuery("select * from policy_product_Option where  min_qty<='" + qty + "' and policy_id ='" + policy_id + "' order by min_qty DESC", "Bonus_product_Policy5");
        cursor1.moveToFirst();
        if (cursor1.getCount() <= 0) {
            messionFailed(policy_id);
            Log.e("Bonus_product_Policy5", cursor1.getCount() + "");
            cursor1.close();
            return;
        }

        double recallQty = 0.0;

        if (cursor1 != null && cursor1.getCount() > 0 ) {
            recallQty = qty - cursor1.getDouble(cursor1.getColumnIndex("min_qty"));
            Log.e("recallQty", String.valueOf(recallQty));

            for (int i = 0; i < inPolicyProductlist.size(); i++) {

                int policy_type = cursor1.getInt(cursor1.getColumnIndex("policy_type")); //0 stands for only Bonus 1 for only discount 2 discount & bonus 3 discount or bonus
                //POLICYTYPE 0 =  Only discount
                //POLICYTYPE 1 =  Only Bonus
                //POLICYTYPE 2 =  Bonus & discount
                //POLICYTYPE 3 =  Bonus / discount
                if (policy_type == 0) {
                    setOnlydiscount(cursor1.getString(
                            cursor1.getColumnIndex("option_id")),
                            cursor1.getString(cursor1.getColumnIndex("discount_type")),
                            cursor1.getString(cursor1.getColumnIndex("discount_amount")),
                            inPolicyProductlist.get(i),
                            cursor1.getString(cursor1.getColumnIndex("policy_id")),
                            recallQty + "");
                }

                else if (policy_type == 1) {

                    String query = "select * from policy_bonus_product where policy_id ='" + policy_id + "' and option_id ='" + cursor1.getString(cursor1.getColumnIndex("option_id")) + "'";
                    Cursor bonus_product = db.rawQuery(query, "Bonus_product_Policy99");
                    Log.e("Bonus_product_query", query);

                    bonus_product.moveToFirst();

                    if (bonus_product != null && bonus_product.getCount() > 0) {

                        if (bonus_product.getInt(bonus_product.getColumnIndex("relation")) == 0) {

                            HashMap<String, String> map = new HashMap<>();
                            map.put("policy_id", cursor1.getString(cursor1.getColumnIndex("policy_id")));
                            map.put("option_id", cursor1.getString(cursor1.getColumnIndex("option_id")));
                            map.put("policy_type", "5");

                            Cursor c = db.rawQuery("select policy_type from policy_product_Option_temp where policy_id='" + cursor1.getString(cursor1.getColumnIndex("policy_id")) + "'");
                            c.moveToFirst();
                            Log.e("Cursor", c.getCount() + "");
                            if (c != null && c.getCount() == 0)
                                Log.e("Cursor", c.getCount() + "");

                            db.InsertTable(map, "policy_product_Option_temp");
                        }

                    }

                    bonus_product.close();

                    try {
                        while (Double.parseDouble(qty + "") > 0) {
                            final Cursor cursor12 = db.rawQuery("select * from policy_product_Option where  min_qty<='" + qty + "' and policy_id ='" + policy_id + "' order by min_qty DESC", "Bonus_product_Policy");
                            Log.e("min_qty_query", "select * from policy_product_Option where  min_qty<='" + qty + "' and policy_id ='" + policy_id + "' order by min_qty DESC");
                            Log.d("result_db",  DatabaseUtils.dumpCursorToString(cursor12) );
                            cursor12.moveToFirst();

                            if (cursor12 != null && cursor12.getCount() > 0) {
                                minQty=cursor12.getDouble(cursor12.getColumnIndex("min_qty"));
                                Log.e("minQty_cursor_sss", String.valueOf(minQty));
                                //qty = qty - cursor12.getDouble(cursor12.getColumnIndex("min_qty"));
                                qty=0.0;
                                Log.e("quetity_check_for_test", String.valueOf(qty));


                                setProductBonusdiscountcalculation(
                                        cursor12.getString(cursor12.getColumnIndex("bonus_product_id")),
                                        cursor12.getString(cursor12.getColumnIndex("bonus_qty")),
                                        cursor12.getString(cursor12.getColumnIndex("policy_id")),
                                        recallQty + "",
                                        cursor12.getString(cursor12.getColumnIndex("unit_id")),
                                        cursor12.getString(cursor12.getColumnIndex("option_id")),
                                        cursor12.getString(cursor12.getColumnIndex("min_qty")));

                                setProductBonusdiscount(
                                        cursor12.getString(cursor12.getColumnIndex("bonus_product_id")),
                                        cursor12.getString(cursor12.getColumnIndex("bonus_qty")),
                                        cursor12.getString(cursor12.getColumnIndex("policy_id")),
                                        recallQty + "",
                                        cursor12.getString(cursor12.getColumnIndex("unit_id")),
                                        cursor12.getString(cursor12.getColumnIndex("option_id")),
                                        cursor12.getString(cursor12.getColumnIndex("min_qty"))
                                );

                                Log.e("quetity_pro_dis_", String.valueOf(cursor12.getColumnIndex("min_qty")));


                            } else
                                break;

                            cursor12.close();
                        }
                    } catch (NumberFormatException e) {
                        e.printStackTrace();
                    } finally {
                        Runtime.getRuntime().gc();
                    }
                }

                else if (policy_type == 2) {
                    setOnlydiscount(cursor1.getString(cursor1.getColumnIndex("option_id")), cursor1.getString(cursor1.getColumnIndex("discount_type")), cursor1.getString(cursor1.getColumnIndex("discount_amount")), inPolicyProductlist.get(i), cursor1.getString(cursor1.getColumnIndex("policy_id")), recallQty + "");
                    String query = "select * from policy_bonus_product where policy_id ='" + policy_id + "' and option_id ='" + cursor1.getString(cursor1.getColumnIndex("option_id")) + "'";
                    Log.e("query_search", query);

                    Cursor bonus_product = db.rawQuery(query, "Bonus_product_Policy99");
                    bonus_product.moveToFirst();
                    if (bonus_product != null && bonus_product.getCount() > 0) {
                        if (bonus_product.getInt(bonus_product.getColumnIndex("relation")) == 0) {

                            HashMap<String, String> map = new HashMap<>();
                            map.put("policy_id", cursor1.getString(cursor1.getColumnIndex("policy_id")));
                            map.put("option_id", cursor1.getString(cursor1.getColumnIndex("option_id")));
                            map.put("policy_type", "5");

                            Cursor c = db.rawQuery("select policy_type from policy_product_Option_temp where policy_id='" + cursor1.getString(cursor1.getColumnIndex("policy_id")) + "'");
                            c.moveToFirst();
                            Log.e("Cursor", c.getCount() + "");
                            if (c != null && c.getCount() == 0)
                                db.InsertTable(map, "policy_product_Option_temp");
                        }
                    }
                    bonus_product.close();
                    try {
                        while (Double.parseDouble(qty + "") > 0) {
                            final Cursor cursor12 = db.rawQuery("select * from policy_product_Option where  min_qty<='" + qty + "' and policy_id ='" + policy_id + "' order by min_qty DESC", "Bonus_product_Policy");
                            Log.e("min_qty_query", "select * from policy_product_Option where  min_qty<='" + qty + "' and policy_id ='" + policy_id + "' order by min_qty DESC");
                            cursor12.moveToFirst();
                            if (cursor12 != null && cursor12.getCount() > 0) {
                                qty = qty - cursor12.getDouble(cursor12.getColumnIndex("min_qty"));
                                setProductBonusdiscountcalculation(cursor12.getString(cursor12.getColumnIndex("bonus_product_id")), cursor12.getString(cursor12.getColumnIndex("bonus_qty")), cursor12.getString(cursor12.getColumnIndex("policy_id")), recallQty + "", cursor12.getString(cursor12.getColumnIndex("unit_id")),
                                        cursor12.getString(cursor12.getColumnIndex("option_id")),
                                        cursor12.getString(cursor12.getColumnIndex("min_qty")));
                                setProductBonusdiscount(cursor12.getString(cursor12.getColumnIndex("bonus_product_id")),
                                        cursor12.getString(cursor12.getColumnIndex("bonus_qty")), cursor12.getString(cursor12.getColumnIndex("policy_id")), recallQty + "", cursor12.getString(cursor12.getColumnIndex("unit_id")), cursor12.getString(cursor12.getColumnIndex("option_id")),

                                        cursor12.getString(cursor12.getColumnIndex("min_qty"))

                                );
                            } else
                                break;

                            cursor12.close();
                        }
                    } catch (NumberFormatException e) {
                        e.printStackTrace();
                    } finally {
                        Runtime.getRuntime().gc();
                    }

                }

                else if (policy_type == 3) {
                    if (TempData.editMemo.equalsIgnoreCase("true")) {
                        policy_offer = getPolicy_offer(inPolicyProductlist.get(i));
                    }
                    // messionFailed(cursor1.getString(cursor1.getColumnIndex("policy_id")));
                    HashMap<String, String> map = new HashMap<>();
                    map.put("policy_id", cursor1.getString(cursor1.getColumnIndex("policy_id")));
                    map.put("option_id", cursor1.getString(cursor1.getColumnIndex("option_id")));
                    map.put("policy_type", policy_offer + "");
                    Cursor c = db.rawQuery("select policy_type from policy_product_Option_temp where policy_id='" + cursor1.getString(cursor1.getColumnIndex("policy_id")) + "'");
                    c.moveToFirst();
                    Log.e("Cursor", c.getCount() + "");
                    if (c != null && c.getCount() == 0)
                        db.InsertTable(map, "policy_product_Option_temp");
                    else if (c.getCount() > 0) {
                        db.excQuery("update policy_product_Option_temp set option_id='" + cursor1.getString(cursor1.getColumnIndex("option_id")) + "' where policy_id='" + cursor1.getString(cursor1.getColumnIndex("policy_id")) + "'");
                        policy_offer = c.getInt(c.getColumnIndex("policy_type"));
                        Log.e("Cursor", policy_offer + "");
                    }
                    c.close();
                    //bonusPolicy = 1;
                    discountoffer.put(inPolicyProductlist.get(i), policy_offer + "");

                    if (policy_offer == 0) {
                        setOnlydiscount(
                                cursor1.getString(cursor1.getColumnIndex("option_id")),
                                cursor1.getString(cursor1.getColumnIndex("discount_type")),
                                cursor1.getString(cursor1.getColumnIndex("discount_amount")),
                                inPolicyProductlist.get(i),
                                cursor1.getString(cursor1.getColumnIndex("policy_id")),
                                recallQty + "");
                        Log.e("setOnlydiscount", "setOnlydiscount");

                    } else {
                        while (Double.parseDouble(qty + "") > 0) {
                            final Cursor cursor12 = db.rawQuery("select * from policy_product_Option where  min_qty<='" + qty + "' and policy_id ='" + policy_id + "' order by min_qty DESC", "Bonus_product_Policy");

                            cursor12.moveToFirst();
                            if (cursor12 != null && cursor12.getCount() > 0) {
                                qty = qty - cursor12.getDouble(cursor12.getColumnIndex("min_qty"));
                                setProductBonusdiscountcalculation(
                                        cursor12.getString(cursor12.getColumnIndex("bonus_product_id")),
                                        cursor12.getString(cursor12.getColumnIndex("bonus_qty")),
                                        cursor12.getString(cursor12.getColumnIndex("policy_id")),
                                        recallQty + "",
                                        cursor12.getString(cursor12.getColumnIndex("unit_id")),
                                        cursor12.getString(cursor12.getColumnIndex("option_id")),
                                        cursor12.getString(cursor12.getColumnIndex("min_qty")));

                                setProductBonusdiscount(
                                        cursor12.getString(cursor12.getColumnIndex("bonus_product_id")),
                                        cursor12.getString(cursor12.getColumnIndex("bonus_qty")),
                                        cursor12.getString(cursor12.getColumnIndex("policy_id")),
                                        recallQty + "",
                                        cursor12.getString(cursor12.getColumnIndex("unit_id")),
                                        cursor12.getString(cursor12.getColumnIndex("option_id")),
                                        cursor12.getString(cursor12.getColumnIndex("min_qty")));

                            } else
                                break;

                            cursor12.close();

                        }
                        Log.e("setOnlydiscount", "setBonusdiscount");
                    }
                }


            }

            cursor1.close();
        }

        cursor1.close();
        for (int i = 0; i < inPolicyProductlist.size(); i++) {

            if (discountmap.get(inPolicyProductlist.get(i)) != null) {
                Double discount = Double.parseDouble(discountmap.get(inPolicyProductlist.get(i))) * Double.parseDouble(getPreference(inPolicyProductlist.get(i)));
                Log.e("discount=",discount+" "+discountmap.get(inPolicyProductlist.get(i))+" "+Double.parseDouble(getPreference(inPolicyProductlist.get(i))));
                Discounttext = Discounttext + getDiscountText(inPolicyProductlist.get(i), roundTwoDecimal(discount));
                Total_Discount = Total_Discount + discount;
            }

        }
        if (Total_Discount > 0.0) {
            discount.setText(roundTwoDecimal(Total_Discount) + "");
            discount.setVisibility(View.VISIBLE);
            discount_details.setText(Discounttext.substring(0, Discounttext.length() - 1));
        } else
            discount.setVisibility(View.GONE);

        BPbonus_product_t.clear();
        BPbonus_product_t.addAll(BPbonus_product);
        for (int i = 0 ; i<BPbonus_product.size() ; i++){
            Log.e("valueofbp",BPbonus_product.get(i).toString());
        }

        setBPProductBonus();

    }

    private boolean checkEligiblity(String salesMemoNo) {
        boolean flag = true;

        Cursor cursor = db.rawQuery("select product_id,quantity, Unit_id from memo_details where memo_no='" + salesMemoNo + "' and product_type='0'");
        cursor.moveToFirst();
        if (cursor != null && cursor.getCount() > 0) {

            do {

                if (cursor.getDouble(1)!=Double.parseDouble(getPreference(cursor.getString(0)))){

                    return false;
                }

            } while (cursor.moveToNext());

        }
        cursor.close();

        Cursor cursor1 = db.rawQuery("select count(_id) from memo_details where memo_no='" + salesMemoNo + "' and product_type='0'");
        Cursor cursor2 = db.rawQuery("select count(_id) from product_boolean_table where outlet_id='" + TempData.OutletID + "' and boolean='true'","cursor2");
        cursor2.moveToFirst();
        cursor1.moveToFirst();
        if (cursor1!=null && cursor2!=null){
            Log.e("check123",cursor2.getInt(0)+" "+cursor1.getInt(0));
            if (cursor2.getInt(0)!=cursor1.getInt(0)){
                return false;
            }
        }

        return  flag;

    }

    private void getmemoBonusProduct(String salesMemoNo) {
        Cursor cursor = db.rawQuery("select product_id,quantity,Unit_id,policy_id from memo_details where memo_no='"+salesMemoNo+"' and is_bonus='3'");
        cursor.moveToFirst();
        if (cursor!=null && cursor.getCount()>0){

            do {
                String    mesurement_unit_id = cursor.getString(2);
                HashMap<String, String> map = new HashMap<String, String>();
                map.put("product_id", cursor.getString(0));
                map.put("item", getProductName(cursor.getString(0)));
                map.put("selected_s", "true");
                map.put("policy_id", cursor.getString(3));
                if (mesurement_unit_id != null) {
                    map.put("measurement_unit_id", mesurement_unit_id);
                    map.put("measurement_unit_name", getMeasurementUnitName(mesurement_unit_id));
                }
                Log.e("quantitytask",cursor.getString(1));
                map.put("quantity", cursor.getString(1));
                BPbonus_product.add(map);

            }while (cursor.moveToNext());
        }
        cursor.close();

    }

    private String getProductName(String bonus_product_id) {
        Cursor cursor=null;
        try {
            String pname = "";
            String productsquery = "SELECT product_id,product_name FROM  products WHERE product_id='" + bonus_product_id + "' limit 1";
            Log.e("STOCK QUERY:", productsquery);
            cursor = db.rawQuery(productsquery, "Bonus_product_Policy8");
            cursor.moveToFirst();
            if (cursor != null && cursor.getCount() > 0) {
                pname = cursor.getString(1);
                cursor.close();
                return pname;
            }

            cursor.close();
        } catch (Exception e) {
            e.printStackTrace();
        }

        finally {
            cursor.close();
        }

        return "unDefine";
    }

    private int getPolicy_offer(String Product_id) {
        int policy_type = 0;
        Cursor cursor = db.rawQuery("select policy_type from  memo_details where product_id='" + Product_id + "' and memo_no='" + TempData.SalesMemoNo + "'");

        cursor.moveToFirst();
        if (cursor != null && cursor.getCount() > 0) {

            policy_type = cursor.getInt(0);
        }
        cursor.close();
        return policy_type;
    }

    private void setBPProductBonus() {
        Log.e("BPbonus_product",BPbonus_product.size()+"");
        String bonusString = "";
        for (int i = 0; i < BPbonus_product.size(); i++) {
            bonusString = bonusString + BPbonus_product.get(i).get("item") + "(" + BPbonus_product.get(i).get("quantity") + " " + BPbonus_product.get(i).get("measurement_unit_name") + ")";

            HashMap<String, String> product_map = new HashMap<String, String>();

            product_map.put("bonus_name", BPbonus_product.get(i).get("item"));
            product_map.put("quantity", BPbonus_product.get(i).get("quantity"));

            if (i != BPbonus_product.size() - 1)
                bonusString = bonusString + ", ";
        }


        if (bonusString.length() > 0) {
            Log.e("bonusStringT", bonusString);
            txtBonusPolicy.setVisibility(View.VISIBLE);
            txtBonusPolicy.setText(bonusString);
        }
        else
            txtBonusPolicy.setText("");

      /*  if (TempData.OutletCatagoryID.equalsIgnoreCase("23")) { //
            txtBonusPolicy.setText(" ");
        }*/


    }

    private String getDiscountText(String s, String discount) {
        String line = "";
        String productsquery = "SELECT product_id,product_name FROM  products WHERE product_id='" + s + "' limit 1";
        Log.e("STOCK_QUERY:", productsquery+" "+discount);
        Cursor cursor = db.rawQuery(productsquery, "Bonus_product_Policy8");
        cursor.moveToFirst();
        if (cursor != null && cursor.getCount() > 0) {

            line = cursor.getString(1) + "(" + discount + "),";
        }
        cursor.close();
        return line;
    }


    private void messionFailed(String policy_id) {
        Log.e("mission_failed", policy_id);
        db.excQuery("delete from policy_product_Option_temp where policy_id ='" + policy_id + "'");

    }

    private String ConvertToDispencer(String product_id, String quantity, String measurement_unit_id) {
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
                cursor.close();
                Log.e("quantityd*",quantityd+"");
                Cursor cursor1 = db.rawQuery("select qty_in_base from unit_details where product_id='" + product_id + "' and measurement_unit_id ='7'");

                cursor1.moveToFirst();

                if (cursor1.getCount() > 0 && cursor1 != null) {

                    quantityd = quantityd / cursor1.getDouble(0);
                    quantityd = Double.parseDouble(ParentActivity.SpecialroundTwoDecimals(quantityd+""));
                    Log.e("quantityd/",quantityd+"");
                }

                cursor1.close();

            }else {
                Cursor cursor1 = db.rawQuery("select qty_in_base from unit_details where product_id='" + product_id + "' and measurement_unit_id ='7'");

                cursor1.moveToFirst();

                if (cursor1.getCount() > 0 && cursor1 != null) {

                    quantityd = quantityd / cursor1.getDouble(0);
                    quantityd = Double.parseDouble(ParentActivity.SpecialroundTwoDecimals(quantityd+""));
                    Log.e("quantityd/",quantityd+"");
                }
                cursor1.close();
            }

            cursor.close();

            Log.e("quantityd", quantityd + " pn"+getProductName(product_id));

            return quantityd + "";

        }

    }

    private String ConvertToAnyUnitFromDispencer(String product_id, String quantity, String measurement_unit_id) {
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
                cursor.close();
                Log.e("quantityd*",quantityd+"");
                Cursor cursor1 = db.rawQuery("select qty_in_base from unit_details where product_id='" + product_id + "' and measurement_unit_id ='7'");

                cursor1.moveToFirst();

                if (cursor1.getCount() > 0 && cursor1 != null) {

                    quantityd = quantityd / cursor1.getDouble(0);
                    quantityd = Double.parseDouble(ParentActivity.SpecialroundTwoDecimals(quantityd+""));
                    Log.e("quantityd/",quantityd+"");
                }

                cursor1.close();

            }else {
                Cursor cursor1 = db.rawQuery("select qty_in_base from unit_details where product_id='" + product_id + "' and measurement_unit_id ='7'");

                cursor1.moveToFirst();

                if (cursor1.getCount() > 0 && cursor1 != null) {

                    quantityd = quantityd * cursor1.getDouble(0);
                    quantityd = Double.parseDouble(ParentActivity.SpecialroundTwoDecimals(quantityd+""));
                    Log.e("quantityd/",quantityd+"");
                    Log.e("quantityd_qty",quantityd+"");

                }
                cursor1.close();
            }

            cursor.close();

            Log.e("quantityd_last", quantityd + " pn"+getProductName(product_id));
            return quantityd + "";

        }


    }

    private void setProductBonusdiscount(String bonus_product_id, String bonus_qty, String policy_id, String recall_Qty, String mesurement_unit_id, String option_id, String minQty) {

        try {

            int number_of_product=0;

            double tempbqty = 0.00;
            String query = "select * from policy_bonus_product where policy_id ='" + policy_id + "' and option_id ='" + option_id + "'";


            Cursor bonus_product = db.rawQuery(query, "Bonus_product_Policy998");

            bonus_product.moveToFirst();
            if (bonus_product != null && bonus_product.getCount() > 0) {

                do {

                     bonus_product_id = bonus_product.getString(bonus_product.getColumnIndex("bonus_product_id"));

                     bonus_qty = bonus_product.getString(bonus_product.getColumnIndex("bonus_qty"));

                   // bonus_qty= String.valueOf(((Integer.parseInt(bonus_qty)*Integer.parseInt(Quantity))/Integer.parseInt(minQty))); // Bonus Policy Change nasir vai for Joya 8 s belt

                     bonus_qty= String.valueOf(((Double.parseDouble(bonus_qty)*Double.parseDouble(Quantity))/Double.parseDouble(minQty))); // Bonus Policy Change nasir vai for Joya 8 s belt

                     bonus_qty=String.valueOf(Math.floor(Float.parseFloat(bonus_qty)));

                     mesurement_unit_id = bonus_product.getString(bonus_product.getColumnIndex("unit_id"));

                    Log.e("bonusqty_check_quantity", String.valueOf(Quantity));
                    Log.e("policy_min_quantity", minQty);
                    Log.e("bonusqty_check", String.valueOf(Math.round(Float.parseFloat(bonus_qty))));

                    double stockQty = 0;
                    if (bonus_product_id.equalsIgnoreCase("null")) {
                        Toast.makeText(context, "Bonus Product Id is Null", Toast.LENGTH_LONG).show();
                        continue;
                    }

                    if (TempData.editMemo.equalsIgnoreCase("true") &&  memoeditable && checkEligiblity(SalesMemoNo)) {
                        if (getmemoqty(bonus_product_id) == 0) {
                            Log.e("no_no",getmemoqty(bonus_product_id)+"");
                            continue;
                        }

                    }


                    String stockQtyquey = "SELECT SUM(quantity) as quantity FROM  van_stocks WHERE product_id='" + bonus_product_id + "'";
                    Log.e("STOCK_QUERY:", stockQtyquey);

                    Cursor cursor1 = db.rawQuery(stockQtyquey, "Bonus_product_Policy7");

                    if (cursor1 != null) {
                        if (cursor1.moveToFirst()) {
                            if (!TempData.editMemo.equalsIgnoreCase("true"))
                                stockQty = cursor1.getDouble(0) - Double.parseDouble(getPreference(bonus_product_id));
                            else {
                                stockQty = cursor1.getDouble(0);
                            }

                            double bonusqty = Double.parseDouble(ConvertToDispencer(bonus_product_id, bonus_qty, mesurement_unit_id));

                            Log.e("bonusqty__check", String.valueOf(bonusqty));

                            Log.e("stockQty", stockQty + " no " + cursor1.getDouble(0) + " yes" + getPreference(bonus_product_id) + "bonus_product_id");
                            if (TempData.editMemo.equalsIgnoreCase("true")) {
                                stockQty = stockQty + Double.parseDouble(ConvertToDispencer(bonus_product_id, getmemoqtywithpolicy(policy_id) + "", mesurement_unit_id));
                            }


                            Log.d("", " ");
                            stockQty = stockQty - Double.parseDouble(ConvertToDispencer(bonus_product_id, getInBPqty(bonus_product_id, policy_id) + "", mesurement_unit_id));


                            Log.e("stockQty", stockQty + "");

                            cursor1.close();

                            String productsquery = "SELECT product_id,product_name FROM  products WHERE product_id='" + bonus_product_id + "' limit 1";
                            Log.e("STOCK QUERY:", productsquery);
                            Cursor cursor = db.rawQuery(productsquery, "Bonus_product_Policy8");
                            cursor.moveToFirst();
                            // Log.e("selected_sstockQty",stockQty+" "+ bonus_qty+" "+bonusqty+" "+getProductName(bonus_product_id));

                            if (stockQty >=bonusqty ) {

                                if (cursor != null && cursor.getCount() > 0) {
                                    HashMap<String, String> map = new HashMap<String, String>();
                                    map.put("product_id", cursor.getString(0));
                                    map.put("item", cursor.getString(1));
                                    map.put("selected_s", "true");
                                    map.put("policy_id", policy_id);
                                    map.put("relation", bonus_product.getString(bonus_product.getColumnIndex("relation")));

                                    Log.e("policy_idpolicy_id",policy_id+"tanvir");
                                    if (mesurement_unit_id != null) {
                                        map.put("measurement_unit_id", mesurement_unit_id);
                                        map.put("measurement_unit_name", getMeasurementUnitName(mesurement_unit_id));
                                    }

                                    map.put("quantity", bonus_qty);
                                    map.put("min_qty", recall_Qty);
                                    // if (bonus_product.getInt(bonus_product.getColumnIndex("relation")) != 0)
                                    checkBonusproducts(map);

                                }

                            }

                            else {

                                if (getmemoqty(cursor.getString(0))>0 && TempData.editMemo.equalsIgnoreCase("true")){
                                    Log.e("tanvir","tanvie");
                                }else {
                                    if(checkpolicyStock(policy_id,option_id)) {

                                        number_of_product++;
                                        if (number_of_product==bonus_product.getCount()){
                                            Toast.makeText(context, "Bonus Product Stock Not Available", Toast.LENGTH_LONG).show();
                                        }
                                        continue;
                                    }
                                }
                            }
                            cursor.close();
                        }

                    }


                    if (bonus_product.getInt(bonus_product.getColumnIndex("relation")) == 0  ) {
                        savePreference("p=" + policy_id + "o=", bonus_product_id);
                        break;
                    }

                } while (bonus_product.moveToNext());

            }
            bonus_product.close();
        } catch (NumberFormatException e) {
            e.printStackTrace();
        }

        catch (Exception ex){
            ex.printStackTrace();
        }

        finally {
            Runtime.getRuntime().gc();
        }
    }

    private String getInBPqty(String bonus_product_id, String policy_id) {

        double qty=0.00;
        for (int i = 0 ; i<BPbonus_product.size() ; i++){
            if (BPbonus_product.get(i).get("policy_id").equalsIgnoreCase(policy_id) && BPbonus_product.get(i).get("product_id").equalsIgnoreCase(bonus_product_id)){
                qty=qty+Double.parseDouble(BPbonus_product.get(i).get("quantity"));
            }
        }

        Log.e("getInBPqty",qty+"");

        return qty+"";
    }

    private Double getTotalQty(String product_id,String policy_id) {

        double qty=0.00;
        for (int i = 0 ; i<BPbonus_product_temp.size() ; i++){
            if (BPbonus_product_temp.get(i).get("policy_id").equalsIgnoreCase(policy_id) && BPbonus_product_temp.get(i).get("product_id").equalsIgnoreCase(product_id)){
                qty=Double.parseDouble(BPbonus_product_temp.get(i).get("quantity"));
            }
        }
        return qty;

    }

    private boolean checkpolicyStock(String policy_id, String option_id) {

        double stockQty,tempbqty = 0.00;
        String query = "select * from policy_bonus_product where policy_id ='" + policy_id + "' and option_id ='" + option_id + "'";

        String bonus_product_id ,bonus_qty ,mesurement_unit_id;
        Cursor bonus_product = db.rawQuery(query, "Bonus_product_Policy998");

        bonus_product.moveToFirst();
        if (bonus_product != null && bonus_product.getCount() > 0) {

            do {

                bonus_product_id = bonus_product.getString(bonus_product.getColumnIndex("bonus_product_id"));
                bonus_qty = bonus_product.getString(bonus_product.getColumnIndex("bonus_qty"));
                mesurement_unit_id = bonus_product.getString(bonus_product.getColumnIndex("unit_id"));

                String stockQtyquey = "SELECT SUM(quantity) as quantity FROM  van_stocks WHERE product_id='" + bonus_product_id + "'";
                Log.e("STOCK_QUERY:", stockQtyquey);
                Cursor cursor1 = db.rawQuery(stockQtyquey, "Bonus_product_Policy7");
                if (cursor1 != null) {
                    if (cursor1.moveToFirst()) {
                        if (!TempData.editMemo.equalsIgnoreCase("true"))
                            stockQty = cursor1.getDouble(0) - Double.parseDouble(getPreference(bonus_product_id));
                        else {
                            stockQty = cursor1.getDouble(0);
                        }

                        double bonusqty = Double.parseDouble(ConvertToDispencer(bonus_product_id, bonus_qty, mesurement_unit_id));
                        Log.e("bonusqty_policy_stock", String.valueOf(bonusqty));

                        Log.e("stockQty", stockQty + " no " + cursor1.getDouble(0) + " yes" + getPreference(bonus_product_id) + "bonus_product_id");
                        if (TempData.editMemo.equalsIgnoreCase("true")) {
                            stockQty = stockQty + Double.parseDouble(ConvertToDispencer(bonus_product_id, getmemoqtywithpolicy(policy_id) + "", mesurement_unit_id));
                            Log.e("stockQtyfinal", stockQty + "" + getProductName(bonus_product_id));
                            Log.e("tanvirccccc", getmemoqty(bonus_product_id) + " " + getProductName(bonus_product_id));
                            if (getmemoqty(bonus_product_id) > 0)
                                bonusqty = getmemoqty(bonus_product_id);

                            tempbqty = tempbqty + Double.parseDouble(ConvertToAnyUnitFromDispencer(bonus_product_id, getmemoqty(bonus_product_id) + "", mesurement_unit_id));
                            bonus_qty = bonusqty + "";

                            Log.e("bonus_qty_last", String.valueOf(bonus_qty));

                        }

                        Log.e("stockQty", stockQty + "");
                        String productsquery = "SELECT product_id,product_name FROM  products WHERE product_id='" + bonus_product_id + "' limit 1";
                        Log.e("STOCK QUERY:", productsquery);
                        Cursor cursor = db.rawQuery(productsquery, "Bonus_product_Policy8");
                        cursor.moveToFirst();
                        Log.e("selected_s", ConvertToDispencer(bonus_product_id, bonus_qty, mesurement_unit_id));
                        if (stockQty < bonusqty) {
                            return true;
                        }


                    }

                }

                cursor1.close();


            } while (bonus_product.moveToNext()) ;
        }

        return false;
    }



    private Double getqtywithpolicy(String policy_id) {
        double qty=0.00;
        for (int i = 0 ; i<BPbonus_product.size() ; i++){
            if (BPbonus_product.get(i).get("policy_id").equalsIgnoreCase(policy_id)){
                qty=qty+Double.parseDouble(BPbonus_product.get(i).get("quantity"));
            }

        }
        return qty;
    }

    private void setProductBonusdiscountcalculation(String bonus_product_id, String bonus_qty, String policy_id, String recall_Qty, String mesurement_unit_id, String option_id, String minQty) {
        Log.e("quetity_pro_dis_", String.valueOf("check_here_"));
        Log.e("quetity_check", Quantity);

        HashMap<String, String> mapContent = new HashMap<String, String>();

        String query = "select * from policy_bonus_product where policy_id ='" + policy_id + "' and option_id ='" + option_id + "'";
        Log.e("prints__", quantity);

        Cursor bonus_product = db.rawQuery(query, "Bonus_product_Policy998");
        Log.d("printss", DatabaseUtils.dumpCursorToString(bonus_product));

        bonus_product.moveToFirst();


        if (bonus_product != null && bonus_product.getCount() > 0) {

            do {
                bonus_product_id = bonus_product.getString(bonus_product.getColumnIndex("bonus_product_id"));

                bonus_qty = bonus_product.getString(bonus_product.getColumnIndex("bonus_qty"));

              //  bonus_qty= String.valueOf(((Double.parseDouble(bonus_qty)*Double.parseDouble(Quantity))/Double.parseDouble(minQty))); // Bonus Policy Change nasir vai for Joya 8 s belt

               // bonus_qty=String.valueOf(Math.floor(Float.parseFloat(bonus_qty)));

                mesurement_unit_id = bonus_product.getString(bonus_product.getColumnIndex("unit_id"));

                Log.e("bonusqty_check_quantity", Quantity);
                Log.e("policy_min_quantity", minQty);
                Log.e("bonusqtycheck", bonus_qty);

                double stockQty = 0;
                if (bonus_product_id.equalsIgnoreCase("null")) {
                    Toast.makeText(context, "Bonus Product Id is Null", Toast.LENGTH_LONG).show();
                    return;
                }

                String stockQtyquey = "SELECT SUM(quantity) as quantity FROM  van_stocks WHERE product_id='" + bonus_product_id + "'";
                Log.e("STOCK_QUERY:", stockQtyquey);
                Cursor cursor1 = db.rawQuery(stockQtyquey, "Bonus_product_Policy7");
                if (cursor1 != null) {
                    if (cursor1.moveToFirst()) {
                        if (!TempData.editMemo.equalsIgnoreCase("true"))
                            stockQty = cursor1.getDouble(0) - Double.parseDouble(getPreference(bonus_product_id));
                        else {
                            stockQty = cursor1.getDouble(0);
                        }

                        Log.e("stockQty", stockQty + " no " + cursor1.getDouble(0) + " yes" + getPreference(bonus_product_id) + "bonus_product_id");

                        if (TempData.editMemo.equalsIgnoreCase("true")) {
                            stockQty = stockQty + Double.parseDouble(ConvertToDispencer(bonus_product_id, getmemoqtywithpolicy(policy_id) + "", mesurement_unit_id));
                            Log.e("stockQty", stockQty + "");
                        }

                        Log.e("stockQty_discount_", stockQty + "");

                        if (stockQty >= Double.parseDouble(ConvertToDispencer(bonus_product_id, bonus_qty, mesurement_unit_id))) {

                            String productsquery = "SELECT product_id,product_name FROM  products WHERE product_id='" + bonus_product_id + "' limit 1";
                            Log.e("STOCK QUERY:", productsquery);
                            Cursor cursor = db.rawQuery(productsquery, "Bonus_product_Policy8");
                            cursor.moveToFirst();
                            if (cursor != null && cursor.getCount() > 0) {
                                HashMap<String, String> map = new HashMap<String, String>();

                                map.put("product_id", cursor.getString(0));
                                map.put("policy_id", policy_id);
                                map.put("item", cursor.getString(1));
                                map.put("selected_s", "true");
                                map.put("relation", bonus_product.getString(bonus_product.getColumnIndex("relation")));
                                Log.e("product12"+cursor.getString(0),policy_id);
                                policy_map.put(cursor.getString(0),policy_id);
                                if (mesurement_unit_id != null) {
                                    map.put("measurement_unit_id", mesurement_unit_id);
                                    map.put("measurement_unit_name", getMeasurementUnitName(mesurement_unit_id));
                                }

                                map.put("quantity", bonus_qty);
                                map.put("min_qty", recall_Qty);

                                checkBonusproductscalculation(map);
                            }
                            cursor.close();
                        }
                    }
                    cursor1.close();
                }

            } while (bonus_product.moveToNext());
            bonus_product.close();
        }
    }

    private String getMeasurementUnitName(String mesurement_unit_id) {
        try {
            Cursor c = db.rawQuery("select unit_name from unit where unit_id='" + mesurement_unit_id + "'");
            c.moveToFirst();
            if (c.getCount() > 0) {
                return c.getString(0);
            }
            c.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return "Not specified";
    }

    private void checkBonusproducts(HashMap<String, String> map) {

        Log.e("mapDetails5555", map.toString());
        Log.e("mapDetails5555", map.get("policy_id"));
        for (int i = 0; i < BPbonus_product.size(); i++) {
            Log.e("all_print", BPbonus_product.get(i).toString());
        }

        if (BPbonus_product.size() == 0) {
            Log.e("size_Zero", map.toString());
            BPbonus_product.add(map);
            return;
        } else {
            for (int i = 0; i <BPbonus_product.size(); i++) {

                Log.e("size_bp", String.valueOf(BPbonus_product.size()));

                Log.e("BPbonus_product", BPbonus_product.get(i).toString() + " i=" + i);
                Log.e("size_product_id", BPbonus_product.get(i).get("product_id") + "  size " + BPbonus_product.size() + "  " + BPbonus_product.get(i).get("measurement_unit_id") + " " + map.get("quantity"));
                if (
                        BPbonus_product.get(i).get("product_id").equalsIgnoreCase(map.get("product_id"))
                        && BPbonus_product.get(i).get("measurement_unit_id").equalsIgnoreCase(map.get("measurement_unit_id"))
                        && BPbonus_product.get(i).get("policy_id").equalsIgnoreCase(map.get("policy_id"))
                )
                {
                    //Log.e("mapdental",map.toString());
                    Log.e("map123_", map.get("product_id") + "  BPbonus_product  " + Double.parseDouble(map.get("quantity")) + " " + BPbonus_product.get(i).get("quantity") + " i=" + i);
                    if(BPbonus_product.get(i).get("quantity")!=null) {

                        Log.e("map1234_", map.get("product_id") + " BPbonus_product  " + (Double.parseDouble(BPbonus_product.get(i).get("quantity")) + Double.parseDouble(map.get("quantity"))) + " i=" + i);
                        BPbonus_product.get(i).put("quantity", (Double.parseDouble(BPbonus_product.get(i).get("quantity")) + Double.parseDouble(map.get("quantity"))) + "");

                        /*Log.e("map1234_", map.get("product_id") + " BPbonus_product  " + ((Double.parseDouble(BPbonus_product.get(i).get("quantity"))/minQty)*Double.parseDouble(Quantity)) + " i=" + i);
                        Log.e("input_qty", BPbonus_product.get(i).get("quantity"));
                        BPbonus_product.get(i).put("quantity", ((Double.parseDouble(BPbonus_product.get(i).get("quantity"))/minQty)*Double.parseDouble(Quantity)) + "");
                        Log.e("input_",Quantity );
                        Log.e("min_qty_input", String.valueOf(minQty));*/

                    } return;

                } else {
                    Log.e("not_match", map.toString());
                    if (containbonusProduct(map)) {
                        BPbonus_product.add(map);

                        return;
                    }

                }

            }
        }


    }
    private void checkBonusproductscalculation(HashMap<String, String> map) {
        Log.e("mapDetailstemp", map.toString());

        if (BPbonus_product_temp.size() == 0) {
            Log.e("size_Zero", map.toString());
            BPbonus_product_temp.add(map);
            return;
        } else {
            for (int i = 0; i < BPbonus_product_temp.size(); i++) {
                Log.e("mapdental", map.toString() + " i=" + i);
                Log.e("size_product_id", BPbonus_product_temp.get(i).get("product_id") + "  size " + BPbonus_product_temp.size() + "  " + BPbonus_product_temp.get(i).get("measurement_unit_id") + " " + map.get("quantity"));
                if (BPbonus_product_temp.get(i).get("product_id").equalsIgnoreCase(map.get("product_id")) && BPbonus_product_temp.get(i).get("measurement_unit_id").equalsIgnoreCase(map.get("measurement_unit_id")) && BPbonus_product_temp.get(i).get("policy_id").equalsIgnoreCase(map.get("policy_id"))) {
                    //Log.e("mapdental",map.toString());
                    Log.e("map123", map.get("product_id") + "  BPbonus_product_temp  " + Double.parseDouble(map.get("quantity")) + " " + BPbonus_product_temp.get(i).get("quantity") + " i=" + i);
                    if(BPbonus_product_temp.get(i).get("quantity")!=null) {
                        Log.e("map1234", map.get("product_id") + " BPbonus_product_temp  " + (Double.parseDouble(BPbonus_product_temp.get(i).get("quantity")) + Double.parseDouble(map.get("quantity"))) + " i=" + i);
                        BPbonus_product_temp.get(i).put("quantity", (Double.parseDouble(BPbonus_product_temp.get(i).get("quantity")) + Double.parseDouble(map.get("quantity"))) + "");
                    }
                    return;

                }

                else {
                    if (containbonusProductcal(map)) {
                        BPbonus_product_temp.add(map);
                        return;
                    }

                    Log.e("not_match", map.toString());

                }

            }

        }

    }

    private boolean containbonusProduct(HashMap<String, String> map) {
        Log.e("containbonusProduct",map.toString());
        for (int i = 0; i < BPbonus_product.size(); i++) {
            Log.e("BPbonus_product", BPbonus_product.get(i).toString() + " i=" + i);
            Log.e("size_product_id", BPbonus_product.get(i).get("product_id") + "  size " + BPbonus_product.size() + "  " + BPbonus_product.get(i).get("measurement_unit_id"));
            if (BPbonus_product.get(i).get("product_id").equalsIgnoreCase(map.get("product_id")) && BPbonus_product.get(i).get("measurement_unit_id").equalsIgnoreCase(map.get("measurement_unit_id")) && BPbonus_product.get(i).get("policy_id").equalsIgnoreCase(map.get("policy_id"))) {

                // Log.e("map1", "  BPbonus_product  " + BPbonus_product.get(i).toString());
                //Log.e("map12", "  BPbonus_product  " + (Double.parseDouble(BPbonus_product.get(i).get("quantity")) + Double.parseDouble(map.get("quantity"))));
                //  BPbonus_product.get(i).put("quantity", (Double.parseDouble(BPbonus_product.get(i).get("quantity")) + Double.parseDouble(map.get("quantity"))) + "");
                return false;

            }
        }
        return true;
    }
    private boolean containbonusProductcal(HashMap<String, String> map) {
        for (int i = 0; i < BPbonus_product_temp.size(); i++) {
            Log.e("size_product_id", BPbonus_product_temp.get(i).get("product_id") + "  size " + BPbonus_product_temp.size() + "  " + BPbonus_product_temp.get(i).get("measurement_unit_id"));
            if (BPbonus_product_temp.get(i).get("product_id").equalsIgnoreCase(map.get("product_id")) && BPbonus_product_temp.get(i).get("measurement_unit_id").equalsIgnoreCase(map.get("measurement_unit_id")) && BPbonus_product_temp.get(i).get("policy_id").equalsIgnoreCase(map.get("policy_id"))) {

                // Log.e("map1", "  BPbonus_product  " + BPbonus_product.get(i).toString());
                //Log.e("map12", "  BPbonus_product  " + (Double.parseDouble(BPbonus_product.get(i).get("quantity")) + Double.parseDouble(map.get("quantity"))));
                //  BPbonus_product.get(i).put("quantity", (Double.parseDouble(BPbonus_product.get(i).get("quantity")) + Double.parseDouble(map.get("quantity"))) + "");
                return false;

            }
        }
        return true;
    }

    private boolean containbonusProductcal1(HashMap<String, String> map) {
        for (int i = 0; i < BPbonus_product_temp.size(); i++) {
            Log.e("size_product_id", BPbonus_product_temp.get(i).get("product_id") + "  size " + BPbonus_product_temp.size() + "  " + BPbonus_product_temp.get(i).get("measurement_unit_id"));
            if (BPbonus_product_temp.get(i).get("product_id").equalsIgnoreCase(map.get("product_id")) && BPbonus_product_temp.get(i).get("measurement_unit_id").equalsIgnoreCase(map.get("measurement_unit_id"))) {

                // Log.e("map1", "  BPbonus_product  " + BPbonus_product.get(i).toString());
                //Log.e("map12", "  BPbonus_product  " + (Double.parseDouble(BPbonus_product.get(i).get("quantity")) + Double.parseDouble(map.get("quantity"))));
                //  BPbonus_product.get(i).put("quantity", (Double.parseDouble(BPbonus_product.get(i).get("quantity")) + Double.parseDouble(map.get("quantity"))) + "");
                BPbonus_product_temp.remove(i);
                BPbonus_product_temp.add(map);


            }
        }
        return true;
    }

    private double getmemoqty(String bonus_product_id) {

        try {
            Cursor cursor = db.rawQuery("select quantity from memo_details where memo_no='" + TempData.SalesMemoNo + "' and product_id ='" + bonus_product_id + "' and is_bonus='3'", "getmemoqty");
            cursor.moveToFirst();
            if (cursor != null && cursor.getCount() > 0) {

                return cursor.getDouble(0);
            }
            cursor.close();
        } catch (Exception e) {
            e.printStackTrace();
        }

        return 0.0;
    }

    private double getmemoqtywithpolicy(String policy_id) {

        try {
            Cursor cursor = db.rawQuery("select Sum(quantity) from memo_details where memo_no='" + TempData.SalesMemoNo + "' and policy_id ='" + policy_id + "' and is_bonus='3'", "getmemoqty");
            cursor.moveToFirst();
            if (cursor != null && cursor.getCount() > 0) {

                return cursor.getDouble(0);
            }
            cursor.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0.0;
    }

    private void setOnlydiscount(String option_id, String discount_type, String discount_amount, String option_product_id, String policy_id, String recall_Qty) {

        try {
            //discount_type 0 % and 1 amount
            Cursor cursor = db.rawQuery("select pc.price from product_combinations as pc inner join policy_option_price_slab as pops on pops.slab_id = pc.slab_id where pops.policy_product_option_id='" + option_id + "' and pops.option_product_id='" + option_product_id + "' and pc.product_id = '" + option_product_id + "'", "Bonus_product_Policy6");
            cursor.moveToFirst();
            if (cursor != null && cursor.getCount() > 0) {
                Double price, discount = 0.0;

                Log.e("discount_type", discount_type);
                discounttype.put(option_product_id, discount_type);
                if (Integer.parseInt(discount_type) == 0) {

                    discount = (Double.parseDouble(cursor.getString(0)) / 100.00) * Double.parseDouble(discount_amount);
                    price = Double.parseDouble(cursor.getString(0)) - discount;
                } else {
                    discount = Double.parseDouble(discount_amount);
                    price = Double.parseDouble(cursor.getString(0)) - discount;
                }

                Log.e("discountmap", discount + "temp+ price =" + cursor.getString(0) + " discount_amount" + discount_amount);
                savePreference("up" + option_product_id, "0");
                priceMap.put(option_product_id, cursor.getString(0) + ""); //51482
                discountmap.put(option_product_id, roundTwoDecimal(discount) + "");
                vatMap.put(option_product_id, CheckVat(option_product_id));

              /*  if(Double.parseDouble(recall_Qty)>0)
                setPolicyType(Double.parseDouble(recall_Qty),policy_id);*/

            }
            cursor.close();
        } catch (NumberFormatException e) {
            e.printStackTrace();
        }

    }

    private boolean isRootProductAvailable(String policy_id) {
        boolean allproductIn = false;
        try {
            allproductIn = false;
            Log.e("Size", root_product_id.size() + "");
            Log.e("productList", productList.toString() + "");

            Cursor cursor = db.rawQuery("select * from policy_root_product where policy_id='" + policy_id + "'", "Bonus_product_Policy10");
            cursor.moveToFirst();
            if (cursor != null && cursor.getCount() > 0) {

                for (int i = 0; i < cursor.getCount(); i++) {
                    if (!root_product_id.contains(cursor.getString(cursor.getColumnIndex("root_product_id")))) {
                        root_product_id.add(cursor.getString(cursor.getColumnIndex("root_product_id")));
                        Log.e("Size2", false + " " + cursor.getString(cursor.getColumnIndex("root_product_id")));
                    } else {
                        cursor.close();
                        return false;
                    }
                    if (productList.contains(cursor.getString(cursor.getColumnIndex("root_product_id")))) {
                        allproductIn = true;
                        cursor.close();
                        return allproductIn;
                    }

                    cursor.moveToNext();

                }

                cursor.close();
            }
            cursor.close();
        } catch (Exception e) {
            e.printStackTrace();
        }

        return allproductIn;
    }

    public ArrayList<HashMap<String, String>> getAdapterHashMapList() {
        return returnContent;
    }

    public ArrayList<HashMap<String, String>> getBonusMapList() {
        return Bonus;
    }


    public void BonusCalculation(ArrayList<HashMap<String, String>> itemListContent) {


        Log.e("enter_memo_here", "memo cutting--");

        try {

            txtBonus.setText("");

            Bonus.clear();

            for (int i = 0; i < itemListContent.size(); i++) {

                String givenQty = itemListContent.get(i).get("quantity");
                String ProductID = itemListContent.get(i).get("product_id");
                Log.e("BONUS_QUANTITY------", givenQty);
                Log.e("PRODUCT_ID------", ProductID);

                //String currentDate=getCurrentDate();
                //Log.e("CURRENTDATE",currentDate);

                String query = "SELECT B.bonus_product_id, P.product_name, B.bonus_product_qty, B.mother_product_qty FROM bonuses B LEFT JOIN products P ON(B.bonus_product_id=P.product_id)  WHERE B.mother_product_id='" + ProductID + "' AND  B.mother_product_qty<='" + givenQty + "' AND '" + memodate + "'>=B.start_date  AND '" + memodate + "'<=B.end_date limit 1";
                Log.e("BONUS_QUERY:", query);

                Cursor cursor = db.rawQuery(query);
                Log.e("COURSOR_COUNT:", "" + cursor.getCount());
                if (cursor.getCount() > 0) {
                    if (cursor.moveToFirst()) {
                        do {
                            HashMap<String, String> map = new HashMap<String, String>();
                            map.put("product_id", cursor.getString(0));
                            map.put("item", cursor.getString(1));

                            double bonusQty = Double.parseDouble(cursor.getString(2)); //1 // bonus_product_id
                            Log.e("bonusQty", String.valueOf(bonusQty));
                            tableQty = Double.parseDouble(cursor.getString(3));//12 // Mother quentity
                            Log.e("tableQty", String.valueOf(tableQty));

                            double qty = (Double.parseDouble(givenQty) / tableQty) * bonusQty; //4.66*1.0

                            qty = (int) qty; // 4
                            String QuantityCheck = "";
                            Log.e("_qtry_print", String.valueOf(qty));

                            Log.e("QUANTITY_TABLE:", String.valueOf(tableQty));
                            Log.e("QUANTITY_GIVEN:",  givenQty);
                            Log.e("QUANTITY_PARSE:", String.valueOf(qty));

                            double stockQty = 0;
                            String stockQtyquey = "SELECT SUM(quantity) as quantity FROM  van_stocks WHERE product_id='" + ProductID + "'";
                            Log.e("STOCK_QUERY:", stockQtyquey);
                            Cursor cursor1 = db.rawQuery(stockQtyquey);
                            if (cursor1 != null) {

                                if (cursor1.moveToFirst()) {
                                    do {
                                        //                                    stockQty=Double.parseDouble(cursor1.getString(0));  //0 edit
                                        stockQty = cursor1.getDouble(0);  //0 edit 14.05.2018

                                        if (TempData.editMemo.equalsIgnoreCase("true")) {
                                            ///TempData.SalesMemoNo memo no
                                            /// query and get all memo details from memo_details table with memo no and product id cursor.getString(0))
                                            // loop through the memo details records and get quantity for cursor.getString(0)) product

                                            String MemoTablequey = "SELECT SUM(quantity) as quantity FROM  memo_details WHERE product_id='" + ProductID + "' and memo_no='" + TempData.SalesMemoNo + "'";
                                            Log.e("MemoTable_query:", MemoTablequey);

                                            Cursor cur = db.rawQuery(MemoTablequey);
                                            if (cur != null) {
                                                if (cur.moveToFirst()) {
                                                    do {
                                                        stockQty = stockQty + cur.getDouble(0);
                                                    } while (cur.moveToNext());
                                                }
                                            }
                                        }

                                    } while (cursor1.moveToNext());
                                }
                            }

                            double GivenAndBonusQty = Double.parseDouble(givenQty) + qty;  //22 edit
                            Log.e("stockQty", "" + stockQty);
                            Log.e("GivenAndBonusQty", "" + GivenAndBonusQty);

                            if (GivenAndBonusQty > stockQty) {
                                qty = stockQty - Double.parseDouble(givenQty);
                                Log.e("quantityvalue", String.valueOf(qty));
                            }


                            if (getIndex(cursor.getString(0)) < 0) {
                                Log.e("String.valueOf(qty)", String.valueOf(qty));
                                map.put("quantity", String.valueOf(qty));
                                Bonus.add(map);
                            } else {
                                double QUANTITY = Double.parseDouble(Bonus.get(getIndex(cursor.getString(4))).get("quantity")) + qty;
                                Log.e("Quantity", String.valueOf(QUANTITY));
                                Bonus.get(getIndex(cursor.getString(4))).put("quantity", String.valueOf(QUANTITY));  ///// Why index 4 where as query has 3 indexes
                            }
                        } while (cursor.moveToNext());
                    }
                }

                cursor.close();

            }

            String bonusString = "";
            TempData.BonusShowList.clear();
            // Bonus.addAll(BPbonus_product);
            for (int i = 0; i < Bonus.size(); i++) {
                bonusString = bonusString + Bonus.get(i).get("item") + "(" + Bonus.get(i).get("quantity") + ")";

                HashMap<String, String> product_map = new HashMap<String, String>();

                product_map.put("bonus_name", Bonus.get(i).get("item"));
                product_map.put("quantity", Bonus.get(i).get("quantity"));


                //          BonusItemList.add(product_map);
                TempData.BonusShowList.add(product_map);

                if (i != Bonus.size() - 1)
                    bonusString = bonusString + ", ";
            }

            if (bonusString.length() > 0) {
                Log.e("bonusStringT", bonusString);
                txtBonus.setVisibility(View.VISIBLE);
                txtBonus.setText(bonusString);// there are three types of bonus here txtbonus== product bonus
                TempData.Test = BonusItemList.toString();
                TempData.ProductBonusSave =bonusString;
                Log.e("openbonus", bonusString);

            } else
                txtBonus.setText("");
            //txtBonus.setVisibility(View.GONE);

            txtBonus.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {

                }

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {

                }

                @Override
                public void afterTextChanged(Editable s) {
                    Log.e("txtBonus", s.toString());
                }
            });
        } catch (NumberFormatException e) {
            e.printStackTrace();
        }

    }


    public String getCurrentDate() {
        DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        Date date = new Date();
        String CurrentDate = "" + dateFormat.format(date);

        return CurrentDate;

    }



    private Double calculateVat(String general_price, String vatvalue, String quantity, String product_id) {
        String vatval = "";
        if (vatvalue.equals("null")) {
            vatval = "0.00";
        } else {
            vatval = vatvalue;
        }

        Double vatvalues = Double.parseDouble(vatval);
        vatvalues = vatvalues + 100;


        Double product_price = Double.parseDouble(general_price);
        if (discountmap.get(product_id) != null) {
            Log.e("product_priceb" + product_id, product_price + "");
            product_price = product_price - Double.parseDouble(discountmap.get(product_id));
            Log.e("product_pricea" + product_id, product_price + "");
        }
        Double vatprice = product_price - product_price * 100 / vatvalues;
        Double totalvat = vatprice * Double.parseDouble(quantity);
        return totalvat;
    }

    public void DistBonusCalculation(ArrayList<HashMap<String, String>> itemListContent) {
        TextView txtBonus = (TextView) ((Activity) context).findViewById(R.id.txtBonus);
        txtBonus.setText("");

        Bonus.clear();

        for (int i = 0; i < itemListContent.size(); i++) {
            String givenQty = itemListContent.get(i).get("quantity");
            String ProductID = itemListContent.get(i).get("product_id");
            Log.e("BONUS_QUANTITY------", givenQty);
            Log.e("PRODUCT_ID------", ProductID);

            //String currentDate=getCurrentDate();
            //Log.e("CURRENTDATE",currentDate);

            String query = "SELECT B.bonus_product_id, P.product_name, B.bonus_product_qty, B.mother_product_qty FROM bonuses B LEFT JOIN products P ON(B.bonus_product_id=P.product_id)  WHERE B.mother_product_id='" + ProductID + "' AND  B.mother_product_qty<='" + givenQty + "' AND '" + memodate + "'>=B.start_date  AND '" + memodate + "'<=B.end_date limit 1";
            Log.e("BONUS_QUERY:", query);

            Cursor cursor = db.rawQuery(query);
            Log.e("COURSOR_COUNT:", "" + cursor.getCount());
            if (cursor.getCount() > 0) {
                if (cursor.moveToFirst()) {
                    do {
                        HashMap<String, String> map = new HashMap<String, String>();
                        map.put("product_id", cursor.getString(0));
                        map.put("item", cursor.getString(1));

                        double bonusQty = Double.parseDouble(cursor.getString(2)); //1
                        double tableQty = Double.parseDouble(cursor.getString(3));//12

                        double qty = (Double.parseDouble(givenQty) / tableQty) * bonusQty; //4.66*1.0

                        qty = (int) qty; // 4
                        String QuantityCheck = "";

                        Log.e("QUANTITY_TABLE:", "" + tableQty);
                        Log.e("QUANTITY_GIVEN:", "" + givenQty);
                        Log.e("QUANTITY_PARSE:", "" + qty);

                        double stockQty = 0;
                        String stockQtyquey = "SELECT SUM(quantity) as quantity FROM  van_stocks WHERE product_id='" + ProductID + "'";
                        Log.e("STOCK QUERY:", stockQtyquey);
                        Cursor cursor1 = db.rawQuery(stockQtyquey);
                        if (cursor1 != null) {
                            if (cursor1.moveToFirst()) {
                                do {
//                                    stockQty=Double.parseDouble(cursor1.getString(0));  //0 edit
                                    stockQty = cursor1.getDouble(0);  //0 edit 14.05.2018

                                    if (TempData.editMemo.equalsIgnoreCase("true")) {
                                        ///TempData.SalesMemoNo memo no
                                        /// query and get all memo details from memo_details table with memo no and product id cursor.getString(0))
                                        // loop through the memo details records and get quantity for cursor.getString(0)) product

                                        String MemoTablequey = "SELECT SUM(quantity) as quantity FROM  memo_details WHERE product_id='" + ProductID + "' and memo_no='" + TempData.SalesMemoNo + "'";
                                        Cursor cur = db.rawQuery(MemoTablequey);
                                        if (cur != null) {
                                            if (cur.moveToFirst()) {
                                                do {
                                                    stockQty = stockQty + cur.getDouble(0);
                                                } while (cur.moveToNext());
                                            }
                                        }
                                    }

                                } while (cursor1.moveToNext());
                            }
                        }

                        double GivenAndBonusQty = Double.parseDouble(givenQty) + qty;  //22 edit
                        Log.e("stockQty", "" + stockQty);
                        Log.e("GivenAndBonusQty", "" + GivenAndBonusQty);


                        if (GivenAndBonusQty > stockQty) {
                            qty = stockQty - Double.parseDouble(givenQty);
                            Log.e("quantityvalue", String.valueOf(qty));
                        }


                        if (getIndex(cursor.getString(0)) < 0) {
                            Log.e("String.valueOf(qty)", String.valueOf(qty));
                            map.put("quantity", String.valueOf(qty));
                            Bonus.add(map);
                        } else {
                            double QUANTITY = Double.parseDouble(Bonus.get(getIndex(cursor.getString(4))).get("quantity")) + qty;
                            Log.e("Quantity", String.valueOf(QUANTITY));
                            Bonus.get(getIndex(cursor.getString(4))).put("quantity", String.valueOf(QUANTITY));  ///// Why index 4 where as query has 3 indexes
                        }
                    } while (cursor.moveToNext());
                }
            }

        }

        String bonusString = "";
        TempData.BonusShowList.clear();
        for (int i = 0; i < Bonus.size(); i++) {
            bonusString = bonusString + Bonus.get(i).get("item") + "(" + Bonus.get(i).get("quantity") + ")";

            HashMap<String, String> product_map = new HashMap<String, String>();

            product_map.put("bonus_name", Bonus.get(i).get("item"));
            product_map.put("quantity", Bonus.get(i).get("quantity"));


//           BonusItemList.add(product_map);
            TempData.BonusShowList.add(product_map);


            if (i != Bonus.size() - 1)
                bonusString = bonusString + ", ";
        }


        if (bonusString.length() > 0) {
            txtBonus.setVisibility(View.VISIBLE);
            Log.e("bonusString", bonusString);
            txtBonus.setText(bonusString);
            TempData.Test = BonusItemList.toString();
        } else
            txtBonus.setText("");
           // txtBonus.setVisibility(View.GONE);

    }


    public void WaterBonusCalculation(ArrayList<HashMap<String, String>> itemListContent) {
        TextView txtBonus = (TextView) ((Activity) context).findViewById(R.id.txtBonus);
        txtBonus.setText("");

        Bonus.clear();

        for (int i = 0; i < itemListContent.size(); i++) {
            String givenQty = itemListContent.get(i).get("quantity");
            String ProductID = itemListContent.get(i).get("product_id");
            Log.e("BONUS_QUANTITY------", givenQty);
            Log.e("PRODUCT_ID------", ProductID);

            //String currentDate=getCurrentDate();
            //Log.e("CURRENTDATE",currentDate);

            String query = "SELECT B.bonus_product_id, P.product_name, B.bonus_product_qty, B.mother_product_qty FROM bonuses B LEFT JOIN products P ON(B.bonus_product_id=P.product_id)  WHERE B.mother_product_id='" + ProductID + "' AND  B.mother_product_qty<='" + givenQty + "' AND '" + memodate + "'>=B.start_date  AND '" + memodate + "'<=B.end_date limit 1";
            Log.e("BONUS_QUERY:", query);

            Cursor cursor = db.rawQuery(query);
            Log.e("COURSOR_COUNT:", "" + cursor.getCount());
            if (cursor.getCount() > 0) {
                if (cursor.moveToFirst()) {
                    do {
                        HashMap<String, String> map = new HashMap<String, String>();
                        map.put("product_id", cursor.getString(0));
                        map.put("item", cursor.getString(1));

                        double bonusQty = Double.parseDouble(cursor.getString(2)); //1
                        double tableQty = Double.parseDouble(cursor.getString(3));//12

                        double qty = (Double.parseDouble(givenQty) / tableQty) * bonusQty; //4.66*1.0

                        qty = (int) qty; // 4
                        String QuantityCheck = "";

                        Log.e("QUANTITY_TABLE:", "" + tableQty);
                        Log.e("QUANTITY_GIVEN:", "" + givenQty);
                        Log.e("QUANTITY_PARSE:", "" + qty);

                        double stockQty = 0;
                        String stockQtyquey = "SELECT SUM(quantity) as quantity FROM  van_stocks WHERE product_id='" + ProductID + "'";
                        Log.e("STOCK QUERY:", stockQtyquey);
                        Cursor cursor1 = db.rawQuery(stockQtyquey);
                        if (cursor1 != null) {
                            if (cursor1.moveToFirst()) {
                                do {
//                                    stockQty=Double.parseDouble(cursor1.getString(0));  //0 edit
                                    stockQty = cursor1.getDouble(0);  //0 edit 14.05.2018

                                    if (TempData.editMemo.equalsIgnoreCase("true")) {
                                        ///TempData.SalesMemoNo memo no
                                        /// query and get all memo details from memo_details table with memo no and product id cursor.getString(0))
                                        // loop through the memo details records and get quantity for cursor.getString(0)) product

                                        String MemoTablequey = "SELECT SUM(quantity) as quantity FROM  memo_details WHERE product_id='" + ProductID + "' and memo_no='" + TempData.SalesMemoNo + "'";
                                        Cursor cur = db.rawQuery(MemoTablequey);
                                        if (cur != null) {
                                            if (cur.moveToFirst()) {
                                                do {
                                                    stockQty = stockQty + cur.getDouble(0);
                                                } while (cur.moveToNext());
                                            }
                                        }
                                    }

                                } while (cursor1.moveToNext());
                            }
                        }

                        double GivenAndBonusQty = Double.parseDouble(givenQty) + qty;  //22 edit
                        Log.e("stockQty", "" + stockQty);
                        Log.e("GivenAndBonusQty", "" + GivenAndBonusQty);


                        if (GivenAndBonusQty > stockQty) {
                            qty = stockQty - Double.parseDouble(givenQty);
                            Log.e("quantityvalue", String.valueOf(qty));
                        }


                        if (getIndex(cursor.getString(0)) < 0) {
                            Log.e("String.valueOf(qty)", String.valueOf(qty));
                            map.put("quantity", String.valueOf(qty));
                            Bonus.add(map);
                        } else {
                            double QUANTITY = Double.parseDouble(Bonus.get(getIndex(cursor.getString(4))).get("quantity")) + qty;
                            Log.e("Quantity", String.valueOf(QUANTITY));
                            Bonus.get(getIndex(cursor.getString(4))).put("quantity", String.valueOf(QUANTITY));  ///// Why index 4 where as query has 3 indexes
                        }
                    } while (cursor.moveToNext());
                }
            }

        }

        String bonusString = "";
        TempData.BonusShowList.clear();
        for (int i = 0; i < Bonus.size(); i++) {
            bonusString = bonusString + Bonus.get(i).get("item") + "(" + Bonus.get(i).get("quantity") + ")";

            HashMap<String, String> product_map = new HashMap<String, String>();

            product_map.put("bonus_name", Bonus.get(i).get("item"));
            product_map.put("quantity", Bonus.get(i).get("quantity"));


//            BonusItemList.add(product_map);
            TempData.BonusShowList.add(product_map);


            if (i != Bonus.size() - 1)
                bonusString = bonusString + ", ";
        }


        if (bonusString.length() > 0) {
            Log.e("bonusString", bonusString);
            txtBonus.setText(bonusString);
            txtBonus.setVisibility(View.VISIBLE);
            TempData.Test = BonusItemList.toString();
        } else
            txtBonus.setText("");
        //txtBonus.setVisibility(View.GONE);

    }


    public String DistGeneral_price(String product_id) {
        String query2 = "SELECT price From distibutor_product_prices WHERE product_id='" + product_id + "' AND target_custommer='" + TargetCustomer + "' AND institute_id='" + InstietuteID + "' AND effective_date<='" + memodate + "' order by effective_date DESC, _id DESC LIMIT 1";
        Log.e("NGO_QUERY:", query2);


        Cursor cursor2 = db.rawQuery(query2);
        Log.e("count", " : " + cursor2.getCount());
        if (cursor2.getCount() > 0) {
            if (cursor2.moveToFirst()) {
                do {
                    return cursor2.getString(0);
                } while (cursor2.moveToNext());
            }
        } else {
            String query3 = "SELECT price From distibutor_product_prices WHERE product_id='" + product_id + "' AND target_custommer=0 AND price !='0.0' AND effective_date<='" + memodate + "' order by effective_date, _id DESC LIMIT 1";
            Cursor cursor3 = db.rawQuery(query3);
            if (cursor3.getCount() > 0) {
                if (cursor3.moveToFirst()) {
                    do {
                        return cursor3.getString(0);
                    } while (cursor3.moveToNext());
                }
            }
        }
        return "0.0";
    }

    public String WaterGeneral_price(String product_id) {
        String query2 = "SELECT price From water_product_prices WHERE product_id='" + product_id + "' AND target_custommer='" + TargetCustomer + "' AND institute_id='" + InstietuteID + "' AND effective_date<='" + memodate + "' order by effective_date DESC, _id DESC LIMIT 1";
        Log.e("NGO_QUERY:", query2);


        Cursor cursor2 = db.rawQuery(query2);
        Log.e("count", " : " + cursor2.getCount());
        if (cursor2.getCount() > 0) {
            if (cursor2.moveToFirst()) {
                do {
                    return cursor2.getString(0);
                } while (cursor2.moveToNext());
            }
        } else {
            String query3 = "SELECT price From water_product_prices WHERE product_id='" + product_id + "' AND target_custommer=0 AND price !='0.0' AND effective_date<='" + memodate + "' order by effective_date, _id DESC LIMIT 1";
            Cursor cursor3 = db.rawQuery(query3);
            if (cursor3.getCount() > 0) {
                if (cursor3.moveToFirst()) {
                    do {
                        return cursor3.getString(0);
                    } while (cursor3.moveToNext());
                }
            }
        }
        return "0.0";
    }


    public String DistCheckSlapPrice(double quantity, String product_id) {
        distnum.clear();
        //String query1="SELECT min_quantity From distributor_product_combinations WHERE product_id='"+product_id+"' AND combination_id=0 AND effective_date<='"+((ParentActivity) context).getCurrentDate()+"' order by effective_date LIMIT 1";
        String query1 = "SELECT min_quantity From distributor_product_combinations WHERE product_id='" + product_id + "' AND combination_id=0 AND effective_date=(SELECT max(effective_date) from distributor_product_combinations where product_id='" + String.valueOf(product_id) + "' AND combination_id=0 AND effective_date<='" + memodate + "') order by min_quantity DESC LIMIT 1";
        Cursor cursor = db.rawQuery(query1);
        Log.e("QUERY", query1);
        Log.e("COUNT", "" + cursor.getCount());

        if (cursor.getCount() > 0) {
            if (cursor.moveToFirst()) {
                do {
                    distnum.add(Double.parseDouble(cursor.getString(0)));
                } while (cursor.moveToNext());
            }
        }
        distnum.add(0, 0.0);
        distnum.add(quantity);
        distnum.add(8080.0);
        Collections.sort(distnum);


        int i = 0;
        for (int k = 0; k < distnum.size(); k++) {
            Log.e("NUM", " " + distnum.get(k));
            if (distnum.get(k) == quantity)
                i = k;
        }


        //String query="SELECT price From distributor_product_combinations WHERE product_id="+String.valueOf(product_id)+" AND combination_id=0 " +" AND "+ "min_quantity>="+String.valueOf(num.get(i-1))+" AND "+ "min_quantity <"+String.valueOf(num.get(i+1));
        //String query="SELECT price From distributor_product_combinations WHERE product_id='"+String.valueOf(product_id)+"' AND combination_id=0 AND min_quantity <="+String.valueOf(num.get(i))+"  AND effective_date<='"+((ParentActivity) context).getCurrentDate()+"' ORDER BY effective_date, min_quantity DESC LIMIT 1";
        //String query="SELECT price From distributor_product_combinations WHERE product_id='"+String.valueOf(product_id)+"' AND combination_id=0 AND min_quantity <="+String.valueOf(num.get(i))+"  AND effective_date<='"+((ParentActivity) context).getCurrentDate()+"' ORDER BY effective_date, min_quantity DESC LIMIT 1";

        String query = "SELECT price From distributor_product_combinations WHERE product_id='" + String.valueOf(product_id) + "' AND combination_id=0 AND min_quantity <=" + String.valueOf(distnum.get(i)) + "  AND effective_date=(SELECT max(effective_date) from distributor_product_combinations where product_id='" + String.valueOf(product_id) + "' AND combination_id=0 AND effective_date<='" + memodate + "') ORDER BY  min_quantity DESC LIMIT 1";

        Log.e("QUERY PRICE VALUE: ", query);
        Cursor cursor1 = db.rawQuery(query);
        Log.e("Second Cursor:", "" + cursor1.getCount());
        if (cursor1.getCount() > 0) {
            try {
                if (cursor1.moveToFirst()) {
                    do {
                        price = cursor1.getString(0);
                        Log.e("Slave price:", price);
                        return price;
                    } while (cursor1.moveToNext());
                }

            } finally {
                try {
                    cursor1.close();
                } catch (Exception ignore) {
                }
            }

        } else {
            //String query2="SELECT price From distibutor_product_prices WHERE product_id='"+product_id+ "' AND target_custommer=0 AND price!='0.0' AND effective_date=(SELECT max(effective_date) from distibutor_product_prices where product_id='"+product_id+"' AND effective_date<='"+((ParentActivity) context).getCurrentDate()+"')";
            String query2 = "SELECT price From distibutor_product_prices WHERE product_id='" + product_id + "' AND target_custommer=0 AND price!='0.0' AND effective_date<='" + memodate + "' ORDER by effective_date DESC , _id DESC limit 1";

            Log.e("query2", query2);
            Cursor cursor2 = db.rawQuery(query2);
            if (cursor2.getCount() == 0) {
                return "0.0";
            }

            if (cursor2.moveToFirst()) {
                do {
                    Log.e("General price:", cursor2.getString(0));
                    return cursor2.getString(0);
                    //return "0";
                } while (cursor2.moveToNext());
            }
        }
        return "0";
    }


    public String WaterCheckSlapPrice(double quantity, String product_id) {
        waternum.clear();
        //String query1="SELECT min_quantity From distributor_product_combinations WHERE product_id='"+product_id+"' AND combination_id=0 AND effective_date<='"+((ParentActivity) context).getCurrentDate()+"' order by effective_date LIMIT 1";
        String query1 = "SELECT min_quantity From water_product_combination WHERE product_id='" + product_id + "' AND combination_id=0 AND effective_date=(SELECT max(effective_date) from water_product_combination where product_id='" + String.valueOf(product_id) + "' AND combination_id=0 AND effective_date<='" + memodate + "') order by min_quantity DESC LIMIT 1";
        Cursor cursor = db.rawQuery(query1);
        Log.e("QUERY", query1);
        Log.e("COUNT", "" + cursor.getCount());

        if (cursor.getCount() > 0) {
            if (cursor.moveToFirst()) {
                do {
                    waternum.add(Double.parseDouble(cursor.getString(0)));
                } while (cursor.moveToNext());
            }
        }
        waternum.add(0, 0.0);
        waternum.add(quantity);
        waternum.add(8080.0);
        Collections.sort(waternum);


        int i = 0;
        for (int k = 0; k < waternum.size(); k++) {
            Log.e("NUM", " " + waternum.get(k));
            if (waternum.get(k) == quantity)
                i = k;
        }


        //String query="SELECT price From distributor_product_combinations WHERE product_id="+String.valueOf(product_id)+" AND combination_id=0 " +" AND "+ "min_quantity>="+String.valueOf(num.get(i-1))+" AND "+ "min_quantity <"+String.valueOf(num.get(i+1));
        //String query="SELECT price From distributor_product_combinations WHERE product_id='"+String.valueOf(product_id)+"' AND combination_id=0 AND min_quantity <="+String.valueOf(num.get(i))+"  AND effective_date<='"+((ParentActivity) context).getCurrentDate()+"' ORDER BY effective_date, min_quantity DESC LIMIT 1";
        //String query="SELECT price From distributor_product_combinations WHERE product_id='"+String.valueOf(product_id)+"' AND combination_id=0 AND min_quantity <="+String.valueOf(num.get(i))+"  AND effective_date<='"+((ParentActivity) context).getCurrentDate()+"' ORDER BY effective_date, min_quantity DESC LIMIT 1";

        String query = "SELECT price From water_product_combination WHERE product_id='" + String.valueOf(product_id) + "' AND combination_id=0 AND min_quantity <=" + String.valueOf(waternum.get(i)) + "  AND effective_date=(SELECT max(effective_date) from water_product_combination where product_id='" + String.valueOf(product_id) + "' AND combination_id=0 AND effective_date<='" + memodate + "') ORDER BY  min_quantity DESC LIMIT 1";

        Log.e("QUERY PRICE VALUE: ", query);
        Cursor cursor1 = db.rawQuery(query);
        Log.e("Second Cursor:", "" + cursor1.getCount());
        if (cursor1.getCount() > 0) {
            try {
                if (cursor1.moveToFirst()) {
                    do {
                        price = cursor1.getString(0);
                        Log.e("Slave price:", price);
                        return price;
                    } while (cursor1.moveToNext());
                }

            } finally {
                try {
                    cursor1.close();
                } catch (Exception ignore) {
                }
            }

        } else {
            //String query2="SELECT price From distibutor_product_prices WHERE product_id='"+product_id+ "' AND target_custommer=0 AND price!='0.0' AND effective_date=(SELECT max(effective_date) from distibutor_product_prices where product_id='"+product_id+"' AND effective_date<='"+((ParentActivity) context).getCurrentDate()+"')";
            String query2 = "SELECT price From water_product_prices WHERE product_id='" + product_id + "' AND target_custommer=0 AND price!='0.0' AND effective_date<='" + memodate + "' ORDER by effective_date DESC , _id DESC limit 1";

            Log.e("query2", query2);
            Cursor cursor2 = db.rawQuery(query2);
            if (cursor2.getCount() == 0) {
                return "0.0";
            }

            if (cursor2.moveToFirst()) {
                do {
                    Log.e("General price:", cursor2.getString(0));
                    return cursor2.getString(0);
                    //return "0";
                } while (cursor2.moveToNext());
            }
        }
        return "0";
    }

    public boolean DistCheckCombineQuantity(double quantity, String product_id, String combination_id) {

        Log.e("Calling this method:", "called for " + product_id);
        Log.e("quantity", "" + quantity);
        Log.e("product_id", "" + product_id);
        Log.e("combination_id", "" + combination_id);

        //Cursor cursor=db.rawQuery("SELECT *FROM distributor_product_combinations WHERE product_id= '"+product_id+"' AND combination_id='"+combination_id+"'", null);
        Cursor cursor = db.rawQuery("SELECT *FROM distributor_product_combinations WHERE combination_id='" + combination_id + "'");
        Log.e("CheckCombineQtyCount", "" + cursor.getCount());
        if (cursor.moveToFirst()) {
            do {
                double qty = Double.parseDouble(cursor.getString(3));
                Log.e("Pass Quantity:", "" + quantity);
                Log.e("Quantity:", "" + qty);
                if (quantity >= qty) {
                    Log.e("TRUE", "true");
                    return true;
                } else {
                    Log.e("FALSE", "false");
                    return false;
                }

            } while (cursor.moveToNext());
        }
        return false;
    }

    public String DistCheckPriceType(String ID) {


        try {
            db.getWritableDatabase();
            Cursor cursor = db.rawQuery("SELECT * FROM distributor_product_combinations WHERE product_id= '" + ID + "' AND effective_date = (SELECT max(effective_date) from distributor_product_combinations where product_id='" + ID + "' AND effective_date<='" + memodate + "') ORDER BY combination_id desc");

            Log.e("PRICE TYPE QUERY:", "SELECT * FROM distributor_product_combinations WHERE product_id= '" + ID + "' AND effective_date = (SELECT max(effective_date) from distributor_product_combinations where product_id='" + ID + "' AND effective_date<='" + memodate + "') ORDER BY combination_id desc");

            if (cursor.getCount() == 0) {
                db.close();
                cursor.close();
                return "GENERAL";
            } else {
                try {
                    if (cursor.moveToFirst()) {
                        do {
                            Log.e("COMBINATION ID", cursor.getString(2));
                            if (!cursor.getString(2).equalsIgnoreCase("0")) {
                                db.close();
                                cursor.close();
                                return "COMBINE";
                            } else {
                                db.close();
                                cursor.close();
                                return "SLAVE";
                            }
                        } while (cursor.moveToNext());
                    }
                } catch (Exception e) {
                }
            }

            db.close();
            cursor.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return "";
    }


    public String WaterCheckPriceType(String ID) {


        try {
            db.getWritableDatabase();
            Cursor cursor = db.rawQuery("SELECT * FROM water_product_combination WHERE product_id= '" + ID + "' AND effective_date = (SELECT max(effective_date) from water_product_combination where product_id='" + ID + "' AND effective_date<='" + memodate + "') ORDER BY combination_id desc");

            Log.e("PRICE TYPE QUERY:", "SELECT * FROM water_product_combination WHERE product_id= '" + ID + "' AND effective_date = (SELECT max(effective_date) from water_product_combination where product_id='" + ID + "' AND effective_date<='" + memodate + "') ORDER BY combination_id desc");

            if (cursor.getCount() == 0) {
                db.close();
                cursor.close();
                return "GENERAL";
            } else {
                try {
                    if (cursor.moveToFirst()) {
                        do {
                            Log.e("COMBINATION ID", cursor.getString(2));
                            if (!cursor.getString(2).equalsIgnoreCase("0")) {
                                db.close();
                                cursor.close();
                                return "COMBINE";
                            } else {
                                db.close();
                                cursor.close();
                                return "SLAVE";
                            }
                        } while (cursor.moveToNext());
                    }
                } catch (Exception e) {
                }
            }

            db.close();
            cursor.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return "";
    }


    public boolean WaterCheckCombineQuantity(double quantity, String product_id, String combination_id) {

        Log.e("Calling this method:", "called for " + product_id);
        Log.e("quantity", "" + quantity);
        Log.e("product_id", "" + product_id);
        Log.e("combination_id", "" + combination_id);

        //Cursor cursor=db.rawQuery("SELECT *FROM product_combinations WHERE product_id= '"+product_id+"' AND combination_id='"+combination_id+"'", null);
        Cursor cursor = db.rawQuery("SELECT *FROM water_product_combination WHERE combination_id='" + combination_id + "'");
        Log.e("CheckCombineQtyCount", "" + cursor.getCount());
        if (cursor.moveToFirst()) {
            do {
                double qty = Double.parseDouble(cursor.getString(3));
                Log.e("Pass Quantity:", "" + quantity);
                Log.e("Quantity:", "" + qty);
                if (quantity >= qty) {
                    Log.e("TRUE", "true");
                    return true;
                } else {
                    Log.e("FALSE", "false");
                    return false;
                }

            } while (cursor.moveToNext());
        }
        return false;
    }


    public boolean CheckCombineQuantity(double quantity, String product_id, String combination_id) {

        try {
            Log.e("Calling this method:", "called for " + product_id);
            Log.e("quantity", "" + quantity);
            Log.e("product_id", "" + product_id);
            Log.e("combination_id", "" + combination_id);

            //Cursor cursor=db.rawQuery("SELECT *FROM product_combinations WHERE product_id= '"+product_id+"' AND combination_id='"+combination_id+"'", null);
            Cursor cursor = db.rawQuery("SELECT *FROM product_combinations WHERE combination_id='" + combination_id + "'");
            Log.e("CheckCombineQtyCount", "" + cursor.getCount());
            if (cursor.moveToFirst()) {
                do {
                    double qty = Double.parseDouble(cursor.getString(3));
                    Log.e("Pass Quantity:", "" + quantity);
                    Log.e("Quantity:", "" + qty);
                    if (quantity >= qty) {
                        Log.e("TRUE", "true");
                        cursor.close();
                        return true;
                    } else {
                        Log.e("FALSE", "false");
                        cursor.close();
                        return false;
                    }

                } while (cursor.moveToNext());

            }
            cursor.close();
        } catch (NumberFormatException e) {
            e.printStackTrace();
        }

        return false;
    }

    public String CheckPriceType(String ID) {


        try {
            db.getWritableDatabase();
            Cursor cursor = db.rawQuery("SELECT * FROM product_combinations WHERE product_id= '" + ID + "' AND effective_date = (SELECT max(effective_date) from product_combinations where product_id='" + ID + "' AND effective_date<='" + memodate + "') ORDER BY combination_id desc");

            Log.e("test115", "SELECT * FROM product_combinations WHERE product_id= '" + ID + "' AND effective_date = (SELECT max(effective_date) from product_combinations where product_id='" + ID + "' AND effective_date<='" + memodate + "') ORDER BY combination_id desc");

            if (cursor.getCount() == 0) {
                db.close();
                cursor.close();
                return "GENERAL";
            } else {
                try {
                    if (cursor.moveToFirst()) {
                        do {

                            if (!cursor.getString(2).equalsIgnoreCase("0")) {
                                Log.e("test1116", cursor.getString(2) + " " + ID);
                                db.close();
                                cursor.close();
                                return "COMBINE";
                            } else {
                                Log.e("test1117", cursor.getString(2) + "SLAVE");
                                db.close();
                                cursor.close();
                                return "SLAVE";
                            }
                        } while (cursor.moveToNext());
                    }
                } catch (Exception e) {
                }
            }

            db.close();
            cursor.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return "";
    }

    public String General_price(String product_id) {
        String query2 = "SELECT price From product_prices WHERE product_id='" + product_id + "' AND target_custommer='" + TargetCustomer + "' AND institute_id='" + InstietuteID + "' AND effective_date<='" + memodate + "' order by effective_date DESC LIMIT 1";
        Log.e("NGO_QUERY:", query2);

        Cursor cursor2 = db.rawQuery(query2);
        Log.e("count", " : " + cursor2.getCount());
        if (cursor2.getCount() > 0) {
            if (cursor2.moveToFirst()) {
                do {
                    return cursor2.getString(0);
                } while (cursor2.moveToNext());
            }
        } else {
            String query3 = "SELECT price From product_prices WHERE product_id='" + product_id + "' AND target_custommer=0 AND price !='0.0' AND effective_date<='" + memodate + "' order by effective_date LIMIT 1";
            Cursor cursor3 = db.rawQuery(query3);
            if (cursor3.getCount() > 0) {
                if (cursor3.moveToFirst()) {
                    do {
                        return cursor3.getString(0);
                    } while (cursor3.moveToNext());
                }
            }
        }
        return "0.0";
    }


    public String NGO_price(String product_id, String quantity) {
        Cursor c4 = db.rawQuery("Select opr.product_price_id from Outlet_Project_relation as opr Inner Join Project_product_prices as ppp on opr.product_price_id = ppp.product_price_id where ppp.product_id=" + product_id + " and opr.outlet_id='" + outlet_ID + "' and '" + memodate + "' between opr.start_date and opr.end_dateta order by opr.start_date DESC limit 1");
        Log.e("C4qut", "Select opr.product_price_id from Outlet_Project_relation as opr Inner Join Project_product_prices as ppp on opr.product_price_id = ppp.product_price_id where ppp.product_id=" + product_id + " and opr.outlet_id='" + outlet_ID + "' and '" + memodate + "' between opr.start_date and opr.end_dateta order by opr.start_date DESC limit 1");
        c4.moveToFirst();
        if (c4 != null && c4.getCount() > 0) {

            return CheckSlapPriceForProject(Double.parseDouble(quantity), product_id, c4.getString(0));

        } else {
            return "0";

        }

    }

    public String CheckVat(String product_id) {
        try {
            String queryforvat = "SELECT vat From product_prices WHERE product_id='" + product_id + "' AND effective_date=(SELECT max(effective_date) from product_prices where product_id='" + String.valueOf(product_id) + "' AND has_combination=0 AND effective_date<='" + memodate + "') AND has_combination=0 ORDER BY  vat DESC LIMIT 1";
            Log.e("queryvatnormal", queryforvat);
            Cursor cursorvat = db.rawQuery(queryforvat);
            vat = "0.0";
            if (cursorvat.getCount() > 0) {
                try {
                    if (cursorvat.moveToFirst()) {
                        do {
                            vat = cursorvat.getString(0);
                        } while (cursorvat.moveToNext());
                    }

                } finally {
                    try {
                        cursorvat.close();
                    } catch (Exception ignore) {
                    }
                }
                cursorvat.close();
            }
            cursorvat.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return vat;
    }

    public String CheckVat(String product_id, String Project_product_price) {
        String queryforvat = "SELECT vat From Project_product_prices WHERE product_price_id='" + Project_product_price + "' AND product_id='" + product_id + "' AND has_combination=0 ORDER BY  vat DESC LIMIT 1";
        Log.e("queryvatnormal", queryforvat);
        Cursor cursorvat = db.rawQuery(queryforvat);
        vat = "0.0";
        if (cursorvat.getCount() > 0) {
            try {
                if (cursorvat.moveToFirst()) {
                    do {
                        vat = cursorvat.getString(0);
                        if (vat == null || vat.equalsIgnoreCase("null")) {
                            vat = "0.0";
                        }
                    } while (cursorvat.moveToNext());
                }
            } finally {
                try {
                    cursorvat.close();
                } catch (Exception ignore) {
                }
            }
        }
        return vat;
    }

    public String CheckVatForDist(String product_id) {
        String queryforvat = "SELECT vat From distibutor_product_prices WHERE product_id='" + product_id + "' AND effective_date=(SELECT max(effective_date) from distibutor_product_prices where product_id='" + String.valueOf(product_id) + "' AND has_combination=0 AND effective_date<='" + memodate + "') AND has_combination=0 ORDER BY  vat DESC LIMIT 1";
        Log.e("queryvatdist", queryforvat);
        Cursor cursorvat = db.rawQuery(queryforvat);
        vat = "0.0";
        if (cursorvat.getCount() > 0) {
            try {
                if (cursorvat.moveToFirst()) {
                    do {
                        vat = cursorvat.getString(0);
                    } while (cursorvat.moveToNext());
                }
            } finally {
                try {
                    cursorvat.close();
                } catch (Exception ignore) {
                }
            }
        }
        return vat;
    }

    public String CheckVatForHotelAndRestaurant(String product_id) {
        String queryforvat = "SELECT vat From water_product_prices WHERE product_id='" + product_id + "' AND effective_date=(SELECT max(effective_date) from water_product_prices where product_id='" + String.valueOf(product_id) + "' AND has_combination=0 AND effective_date<='" + memodate + "') AND has_combination=0 ORDER BY  vat DESC LIMIT 1";
        Log.e("queryvathotelandrestaurant", queryforvat);
        Cursor cursorvat = db.rawQuery(queryforvat);
        vat = "0.0";
        if (cursorvat.getCount() > 0) {
            try {
                if (cursorvat.moveToFirst()) {
                    do {
                        vat = cursorvat.getString(0);
                        Log.e("vat", vat);
                    } while (cursorvat.moveToNext());
                }
            } finally {
                try {
                    cursorvat.close();
                } catch (Exception ignore) {
                }
            }
        }
        return vat;
    }

    public String CheckSlapPrice(double quantity, String product_id) {
        num.clear();
        //String query1="SELECT min_quantity From product_combinations WHERE product_id='"+product_id+"' AND combination_id=0 AND effective_date<='"+((ParentActivity) context).getCurrentDate()+"' order by effective_date LIMIT 1";
        String query1 = "SELECT min_quantity From product_combinations WHERE product_id='" + product_id + "' AND combination_id=0 AND effective_date=(SELECT max(effective_date) from product_combinations where product_id='" + String.valueOf(product_id) + "' AND combination_id=0 AND effective_date<='" + memodate + "') order by min_quantity DESC LIMIT 1";
        Log.e("QUERY__slab", query1);

        Cursor cursor = db.rawQuery(query1);
        Log.e("QUERY123", query1 + " quantity=" + quantity);
        Log.e("COUNT", "" + cursor.getCount());

        Log.d("slabPrice_print", DatabaseUtils.dumpCursorToString(cursor));

        if (cursor.getCount() > 0) {
            if (cursor.moveToFirst()) {
                do {
                    num.add(Double.parseDouble(cursor.getString(0)));
                } while (cursor.moveToNext());
            }
        }
        num.add(0, 0.0);
        num.add(quantity);
        num.add(8080.0);
        Collections.sort(num);


        int i = 0;
        for (int k = 0; k < num.size(); k++) {
            Log.e("NUM", " " + num.get(k));
            if (num.get(k) == quantity)
                i = k;
        }


        //String query="SELECT price From product_combinations WHERE product_id="+String.valueOf(product_id)+" AND combination_id=0 " +" AND "+ "min_quantity>="+String.valueOf(num.get(i-1))+" AND "+ "min_quantity <"+String.valueOf(num.get(i+1));
        //String query="SELECT price From product_combinations WHERE product_id='"+String.valueOf(product_id)+"' AND combination_id=0 AND min_quantity <="+String.valueOf(num.get(i))+"  AND effective_date<='"+((ParentActivity) context).getCurrentDate()+"' ORDER BY effective_date, min_quantity DESC LIMIT 1";
        //String query="SELECT price From product_combinations WHERE product_id='"+String.valueOf(product_id)+"' AND combination_id=0 AND min_quantity <="+String.valueOf(num.get(i))+"  AND effective_date<='"+((ParentActivity) context).getCurrentDate()+"' ORDER BY effective_date, min_quantity DESC LIMIT 1";

        String query = "SELECT price From product_combinations WHERE product_id='" + String.valueOf(product_id) + "' AND combination_id=0 AND min_quantity <=" + String.valueOf(num.get(i)) + "  AND effective_date=(SELECT max(effective_date) from product_combinations where product_id='" + String.valueOf(product_id) + "' AND combination_id=0 AND effective_date<='" + memodate + "') ORDER BY  min_quantity DESC LIMIT 1";

        Log.e("QUERY PRICE VALUE: ", query);
        Cursor cursor1 = db.rawQuery(query);
        Log.e("Second Cursor:", "" + cursor1.getCount());
        Log.d("slabPrice_print_1", DatabaseUtils.dumpCursorToString(cursor1));

        if (cursor1.getCount() > 0) {
            try {
                if (cursor1.moveToFirst()) {
                    do {
                        price = cursor1.getString(0);
                        Log.e("Slave_price:", price);

                        if (TempData.editMemo.equalsIgnoreCase("true")) {

                            if (get_is_bonus(product_id) != 0) {
                                Log.e("upb", getPreference("up" + product_id));
                                savePreference("up" + product_id, "0");
                                Log.e("up1", getPreference("up" + product_id));
                            }
                        }

                        return price;
                    } while (cursor1.moveToNext());
                }
                cursor1.close();
            } finally {
                try {
                    cursor1.close();
                } catch (Exception ignore) {
                }
            }

        } else {
            //String query2="SELECT price From product_prices WHERE product_id='"+product_id+ "' AND target_custommer=0 AND price!='0.0' AND effective_date=(SELECT max(effective_date) from product_prices where product_id='"+product_id+"' AND effective_date<='"+((ParentActivity) context).getCurrentDate()+"')";
            String query2 = "SELECT price From product_prices WHERE product_id='" + product_id + "' AND target_custommer=0 AND price!='0.0' AND effective_date<='" + memodate + "' ORDER by effective_date DESC limit 1";

            Log.e("query2", query2);
            Cursor cursor2 = db.rawQuery(query2);
            if (cursor2.getCount() == 0) {
                return "0.0";
            }

            Log.d("Product_price_2", DatabaseUtils.dumpCursorToString(cursor2));

            if (cursor2.moveToFirst()) {
                do {
                    Log.e("General price:", cursor2.getString(0));
                    if (TempData.editMemo.equalsIgnoreCase("true")) {

                        if (get_is_bonus(product_id) != 0) {
                            Log.e("upb", getPreference("up" + product_id));
                            savePreference("up" + product_id, "0");
                            Log.e("up1", getPreference("up" + product_id));
                        }
                    }

                    return cursor2.getString(0);

                    //return "0";
                } while (cursor2.moveToNext());
            }
        }
        return "0";
    }


    public String CheckSlapPriceForProject(double quantity, String product_id, String product_price_id) {
        num.clear();
        //String query1="SELECT min_quantity From product_combinations WHERE product_id='"+product_id+"' AND combination_id=0 AND effective_date<='"+((ParentActivity) context).getCurrentDate()+"' order by effective_date LIMIT 1";
        String query1 = "SELECT min_quantity From Project_Price_combination WHERE product_id='" + product_id + "' AND combination_id=0 AND product_price_id= '" + product_price_id + "' AND effective_date=(SELECT max(effective_date) from product_combinations where product_id='" + String.valueOf(product_id) + "' AND combination_id=0 AND effective_date<='" + memodate + "') order by min_quantity DESC LIMIT 1";
        Cursor cursor = db.rawQuery(query1);
        Log.e("CheckSlapPriceForProject", query1);
        Log.e("CheckSlapPriceForProject", "" + cursor.getCount());

        if (cursor.getCount() > 0) {
            if (cursor.moveToFirst()) {
                do {
                    num.add(Double.parseDouble(cursor.getString(0)));
                } while (cursor.moveToNext());
            }
        }
        num.add(0, 0.0);
        num.add(quantity);
        num.add(8080.0);
        Collections.sort(num);


        int i = 0;
        for (int k = 0; k < num.size(); k++) {
            Log.e("CheckSlapPriceForProject", " " + num.get(k));
            if (num.get(k) == quantity)
                i = k;
        }

        //String query="SELECT price From product_combinations WHERE product_id="+String.valueOf(product_id)+" AND combination_id=0 " +" AND "+ "min_quantity>="+String.valueOf(num.get(i-1))+" AND "+ "min_quantity <"+String.valueOf(num.get(i+1));
        //String query="SELECT price From product_combinations WHERE product_id='"+String.valueOf(product_id)+"' AND combination_id=0 AND min_quantity <="+String.valueOf(num.get(i))+"  AND effective_date<='"+((ParentActivity) context).getCurrentDate()+"' ORDER BY effective_date, min_quantity DESC LIMIT 1";
        //String query="SELECT price From product_combinations WHERE product_id='"+String.valueOf(product_id)+"' AND combination_id=0 AND min_quantity <="+String.valueOf(num.get(i))+"  AND effective_date<='"+((ParentActivity) context).getCurrentDate()+"' ORDER BY effective_date, min_quantity DESC LIMIT 1";

        String query = "SELECT price From Project_Price_combination WHERE product_id='" + String.valueOf(product_id) + "' AND combination_id=0 AND product_price_id= '" + product_price_id + "' AND min_quantity <=" + String.valueOf(num.get(i)) + "  ORDER BY  min_quantity DESC LIMIT 1";

        Log.e("QUERY PRICE VALUE: ", query);
        Cursor cursor1 = db.rawQuery(query);
        Log.e("Second Cursor:", "" + cursor1.getCount());
        if (cursor1.getCount() > 0) {
            try {
                if (cursor1.moveToFirst()) {
                    do {
                        price = cursor1.getString(0);
                        Log.e("Slave__price:", price);

                        if (TempData.editMemo.equalsIgnoreCase("true")) {

                            if (get_is_bonus(product_id) != 0) {
                                Log.e("upb", getPreference("up" + product_id));
                                savePreference("up" + product_id, "0");
                                Log.e("up1", getPreference("up" + product_id));
                            }
                        }

                        vatMap.put(product_id, CheckVat(product_id, product_price_id));
                        return price;
                    } while (cursor1.moveToNext());
                }

            } finally {
                try {
                    cursor1.close();
                } catch (Exception ignore) {
                }
            }

        } else {
            //String query2="SELECT price From product_prices WHERE product_id='"+product_id+ "' AND target_custommer=0 AND price!='0.0' AND effective_date=(SELECT max(effective_date) from product_prices where product_id='"+product_id+"' AND effective_date<='"+((ParentActivity) context).getCurrentDate()+"')";
            String query2 = "SELECT price From Project_product_prices WHERE product_id='" + product_id + "' AND product_price_id= '" + product_price_id + "' AND target_custommer=0 AND price!='0.0'  ORDER by effective_date DESC limit 1";

            Log.e("query2", query2);
            Cursor cursor2 = db.rawQuery(query2);

            if (cursor2.getCount() == 0) {
                return CheckSlapPrice(quantity, product_id);
            }

            if (cursor2.moveToFirst()) {
                do {
                    Log.e("General price:", cursor2.getString(0));
                    if (TempData.editMemo.equalsIgnoreCase("true")) {

                        if (get_is_bonus(product_id) != 0) {
                            Log.e("upb", getPreference("up" + product_id));
                            savePreference("up" + product_id, "0");
                            Log.e("up1", getPreference("up" + product_id));
                        }
                    }
                    vatMap.put(product_id, CheckVat(product_id, product_price_id));
                    return cursor2.getString(0);

                    //return "0";
                } while (cursor2.moveToNext());
            }
        }
        return "0";
    }

    private int get_is_bonus(String product_id) {

        try {
            String products_query = "SELECT is_bonus FROM product_history WHERE start_date<=" + "'" + memodate + "'" + " and end_date>=" + "'" + memodate + "' and product_id='" + product_id + "' and is_bonus='0'";
            Cursor c5 = db.rawQuery(products_query);
            //	Log.e("sales order Unitprice: ","Unitprice: "+c5.getCount());
            Log.e("QUERY COUNT:", "..............." + products_query);
            if (c5 != null) {
                if (c5.moveToFirst()) {
                    do {
                        Log.e("bonus", product_id + " " + c5.getInt(0));
                        return c5.getInt(0);
                    } while (c5.moveToNext());
                }
            }
            c5.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 5;
    }


    ////// Added By Palash as combined price is not working for NGO ..... This will work if no price is set for the specific NGO

	/*public String CheckCombineSlabPrice(double quantity,String product_id)
	{   num.clear();
	    String query1="SELECT min_quantity From product_combinations WHERE product_id='"+product_id+"' AND combination_id=0 AND effective_date<='"+((ParentActivity) context).getCurrentDate()+"' order by effective_date LIMIT 1";
	    Cursor  cursor= db.rawQuery(query1);
	    Log.e("QUERY", query1);
	    Log.e("COUNT", ""+cursor.getCount());

	  if(cursor.getCount()>0)
	  {
	   if (cursor.moveToFirst())
	    {
	    	do{
	    		num.add(Double.parseDouble(cursor.getString(0)));
	    	}while(cursor.moveToNext());
	    }
	  }
	    num.add(0,0.0);
	    num.add(quantity);
	    num.add(8080.0);
	    Collections.sort(num);



	    int i = 0;
	    for(int k=0;k<num.size();k++)
	    {
	    	Log.e("NUM", " "+num.get(k));
		   if(num.get(k)==quantity)
			i=k;
	    }



	  //String query="SELECT price From product_combinations WHERE product_id="+String.valueOf(product_id)+" AND combination_id=0 " +" AND "+ "min_quantity>="+String.valueOf(num.get(i-1))+" AND "+ "min_quantity <"+String.valueOf(num.get(i+1));

	  //String query="SELECT price From product_combinations WHERE product_id='"+String.valueOf(product_id)+"' AND combination_id=0 AND min_quantity <="+String.valueOf(num.get(i))+"  AND effective_date<='"+((ParentActivity) context).getCurrentDate()+"' ORDER BY effective_date, min_quantity DESC LIMIT 1";

	    String query="SELECT price From product_combinations WHERE product_id='"+String.valueOf(product_id)+"' AND combination_id=0 AND min_quantity <="+String.valueOf(num.get(i))+"  AND effective_date<='"+((ParentActivity) context).getCurrentDate()+"' ORDER BY effective_date, min_quantity DESC LIMIT 1";

	  Log.e("QUERY: ", query);
	   Cursor  cursor1= db.rawQuery(query);
	   Log.e("Second Cursor:", ""+cursor1.getCount());
	   if(cursor1.getCount()>0)
	   {
		   try {
	            if (cursor1.moveToFirst()) {
	                do {
	                	price=cursor1.getString(0);
	                	Log.e("Slave price:", price);
	                    return price;
	               } while (cursor1.moveToNext());
	            }

	        } finally {
	            try { cursor1.close(); } catch (Exception ignore) {}
            }

	   }
	   else
	   {
		   String query2="SELECT price From product_prices WHERE product_id='"+product_id+ "' AND target_custommer=0 AND price!='0.0'";

		   Log.e("query2", query2);
		   Cursor  cursor2= db.rawQuery(query2);
		   if(cursor2.getCount()==0)
		   {
			   return "0.0";
		   }


		     if(cursor2.moveToFirst())
		     {
		    	 do{
	                	Log.e("General price:", cursor2.getString(0));
		    	        return cursor2.getString(0);
	                	//return "0";
		    	 }while(cursor2.moveToNext());
		     }

	   }




			return "0";

	}*/
    ///// End of Added by Palash combine price check

    int getIndex(String value) {
        int pos = -1;
        for (int i = 0; i < Bonus.size(); i++) {
            HashMap<String, String> map = Bonus.get(i);
            Log.e("PRODUCT_ID", map.get("product_id"));
            if (map.get("product_id").equalsIgnoreCase(value))
                pos = i;
        }

        return pos;
    }

    public void savePreference(String key, String value) {

        SharedPreferences sharedPreferences = PreferenceManager.getDefaultSharedPreferences(context);
        Editor editor = sharedPreferences.edit();
        editor.putString(key, value);
        editor.commit();
    }

    public String getPreference(String key) {
        String value = "";
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
        value = prefs.getString(key, "0");

        return value;

    }

    public String roundTwoDecimal(double d) {

        Log.e("Double:", String.valueOf(d));
        Log.e("Modulus:", String.valueOf(d % 1));

        if (d % 1 > 0.0) {
            DecimalFormat twoDForm = new DecimalFormat("#.##");

            Log.e("twoDForm:", twoDForm.format(d));
           /*
            String value = String.valueOf(twoDForm.format(d));
            String subValue = value.substring(value.indexOf('.'), value.length() - 1);
            Log.e("LENGTH:", subValue);
            if (subValue.length() > 1)
                return String.valueOf(twoDForm.format(d));
            else*/
            return String.valueOf(twoDForm.format(d));


        } else {

            return String.valueOf(d);
        }
    }

}
