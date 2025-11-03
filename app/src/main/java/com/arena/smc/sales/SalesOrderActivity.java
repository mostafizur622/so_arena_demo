package com.arena.smc.sales;

import static com.arena.smc.util.TempData.BPSelected_bonus;
import static com.arena.smc.util.TempData.BPSelected_option_id;
import static com.arena.smc.util.TempData.BPSelected_policy_type;
import static com.arena.smc.util.TempData.BPSelected_product;
import static com.arena.smc.util.TempData.BPSelected_set;
import static com.arena.smc.util.TempData.PolicySetRelation;
import static com.arena.smc.util.TempData.policyArrayList;

import android.content.Intent;
import android.database.Cursor;
import android.graphics.Color;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.Window;
import android.widget.AdapterView;
import android.widget.AdapterView.OnItemSelectedListener;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.LinearLayout.LayoutParams;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.arena.smc.adaper.SalesOrderAdaper;
import com.arena.smc.adaper.SalesOrderDetailsAdaper1;
import com.arena.smc.util.ParentActivity;
import com.arena.smc.util.Product;
import com.arena.smc.util.TempData;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.HashMap;

public class SalesOrderActivity extends ParentActivity implements OnClickListener {

    private Button btnBack, btnHome;
    TextView HeaderTitleTv, CodeNoTv;

    Button NextButton;

    Spinner ProductCategorySp;
    SalesOrderAdaper dataAdapter = null;

    ArrayList<String> ProductCategoryID = new ArrayList<String>();
    ArrayList<String> ProductCategoryName = new ArrayList<String>();
    String _ProductCategoryID;

    ArrayList<String> ProductID = new ArrayList<String>();
    ArrayList<String> ProductName = new ArrayList<String>();

    ArrayList<Product> ProductList = new ArrayList<Product>();

    ArrayList<HashMap<String, String>> ItemListFromDB = new ArrayList<HashMap<String, String>>();
    ArrayList<HashMap<String, String>> orderWithID = new ArrayList<HashMap<String, String>>();

    String OutletID = "";

    DatabaseHandler db;
    Button VisitButton;
    String product_type_id;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setContentView(R.layout.sales_order);
        TextView txtUser = (TextView) findViewById(R.id.txtUser);
        txtUser.setText(getPreference("UserName"));
        db = new DatabaseHandler(SalesOrderActivity.this);
        TextView txtBonusParty = (TextView) findViewById(R.id.txtBonusParty);
        TextView txtGPSUpdate = (TextView) findViewById(R.id.txtGPSUpdate);
        TextView txtProgram = (TextView) findViewById(R.id.txtProgram);

        VisitButton = (Button) findViewById(R.id.VisitButton);
        VisitButton.setVisibility(View.VISIBLE);
        String BonusPartyType = "";
        String latitude = "";
        String langitude = "";

        String outlet = getPreference("FiscalYearID");
        Cursor c3 = db.rawQuery("select outlet_category_id from outlets where outlet_id='"+outlet+"'");
        c3.moveToFirst();
        Log.e("count",c3.getCount()+"");
        if (c3!=null && c3.getCount()>0){

            TempData.OutletCatagoryID = c3.getString(0);
        }
        Log.d( "outlet", outlet);
        String query = "SELECT bonus_party_type,latitude,langitude FROM outlets WHERE outlet_id='" + getPreference("FiscalYearID") + "'";
        Cursor c = db.rawQuery(query);
        if (c.getCount() > 0) {
            if (c.moveToFirst()) {
                do {
                    BonusPartyType = c.getString(0);
                    latitude = c.getString(1);
                    langitude = c.getString(2);
                } while (c.moveToNext());
            }
        }


        if (BonusPartyType.equalsIgnoreCase("2")) {
            txtBonusParty.setVisibility(View.VISIBLE);
            txtBonusParty.setText("Bonus Party(Regular)");
            txtBonusParty.setBackgroundColor(Color.RED);
        } else if (BonusPartyType.equalsIgnoreCase("1")) {
            txtBonusParty.setVisibility(View.VISIBLE);
            txtBonusParty.setText("Bonus Party(Retailer)");
            txtBonusParty.setBackgroundColor(Color.BLUE);
        } else
            txtBonusParty.setVisibility(View.GONE);


        if (latitude.equalsIgnoreCase("null") && langitude.equalsIgnoreCase("null")) {

            txtGPSUpdate.setText("Not GPS Update");
            txtGPSUpdate.setTextColor(Color.BLACK);
        } else if (latitude.equalsIgnoreCase("0.0") && langitude.equalsIgnoreCase("0.0")) {

            txtGPSUpdate.setText("Not GPS Update");
            txtGPSUpdate.setTextColor(Color.BLACK);
        } else {
            txtGPSUpdate.setText("GPS Updated");
            txtGPSUpdate.setTextColor(Color.parseColor("#008000"));
        }

        db = new DatabaseHandler(this);

        Bundle b = getIntent().getExtras();
        if (b != null) {
            OutletID = b.getString("FiscalYearID");
        }

        HeaderTitleTv = (TextView) findViewById(R.id.txtTitleName);
        CodeNoTv = (TextView) findViewById(R.id.txtSOCode);
        HeaderTitleTv.setText("Sales Memo");
        CodeNoTv.setText(getPreference("FiscalYearID"));

        initiateButtons(btnBack, R.id.btn_back);
        initiateButtons(btnHome, R.id.btn_home);

        DisplayMetrics dm = new DisplayMetrics();
        getWindowManager().getDefaultDisplay().getMetrics(dm);
        int width = dm.widthPixels / 15;


        LinearLayout layout = (LinearLayout) findViewById(R.id.layoutBg);
        LayoutParams params = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT);
        params.setMargins(width, 0, width, 0);
        layout.setLayoutParams(params);

        ItemListFromDB.clear();
        NextButton = (Button) findViewById(R.id.NextButton);
        ProductCategorySp = (Spinner) findViewById(R.id.spProductCategory);


        ProductCategoryParse();
//		ProductDisplayListView();

        VisitButton.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View view) {
                OutletVisit();
            }
        });

        VihicalStock("00");
        ProductCategorySp.setOnItemSelectedListener(new OnItemSelectedListener() {

            @Override
            public void onItemSelected(AdapterView<?> arg0, View arg1,
                                       int arg2, long arg3) {
                // TODO Auto-generated method stub

                _ProductCategoryID = ProductCategoryID.get(arg2);
                String _ProductCategoryName = ProductCategoryName.get(arg2);
                VihicalStock(_ProductCategoryID);

            }

            @Override
            public void onNothingSelected(AdapterView<?> arg0) {
                // TODO Auto-generated method stub

            }
        });


        NextButton.setOnClickListener(v -> {
            SalesOrderDetailsAdaper1.not_bonus=0;
            BPSelected_bonus.clear();
            BPSelected_product.clear();
            BPSelected_set.clear();
            BPSelected_policy_type.clear();
            BPSelected_option_id.clear();
            policyArrayList.clear();
            PolicySetRelation.clear();
            Log.e("SalesOrderDetailsActivity1"," Start");
            // TODO Auto-generated method stub
            Boolean validInput = true;

        Log.e("x","click"+getPreference("FiscalYearID"));
            String query12 = "SELECT quantity,product_id FROM product_boolean_table WHERE outlet_id='" + getPreference("FiscalYearID") + "' AND boolean='true' ";
            Log.e("QUERY_VALUE:", "..............." + "query" + query12);
            Cursor c2 = db.rawQuery(query12);
            int count = c2.getCount();
            Log.e("QUERY COUNT:", "..............." + count + "query" + query12);
            if (c2 != null) {
                if (c2.moveToFirst()) {
                    do {

                    // tanvir
                        if (checkAndSetQuantityValidation(c2.getDouble(0),c2.getString(1))){

                            showAssistToast(c2.getString(1));

                            return;
                        }

                        if (!TempData.editMemo.equalsIgnoreCase("true")) {
                            Log.e("Query:", "..........:   SELECT quantity FROM van_stocks WHERE product_id='" + c2.getString(1) + "' and quantity>= '" + c2.getString(0) + "'");

                            Cursor cursor = db.rawQuery("SELECT Sum(quantity) as quantity FROM van_stocks WHERE product_id='" + c2.getString(1) + "'");
                            if (cursor != null && cursor.getCount() > 0) {

                                // This is for the check is the product quantity available In van Stock or not
                                cursor.moveToFirst();
                                double quantity = cursor.getDouble(0);
                                if (quantity <= 0) {

                                    validInput = false;
                                    String query1 = "Update  product_boolean_table set boolean='false' , quantity = 0.0 WHERE outlet_id='" + getPreference("FiscalYearID") + "' AND  product_id= '" + c2.getString(1) + "' AND boolean='true'";
                                    db.getWritableDatabase();
                                    db.excQuery(query1);
                                    Log.e("queryUpdate", query1);

                                }

                            }
                        }
                             //   Log.e("logeee",Math.abs(Double.parseDouble(c2.getString(0)))+"dkl");
                       // double t=0.00;
                        if ( c2.getString(0).trim().length() == 0) {
                            validInput = false;
                            Log.e("falsevalidation","falsevalidation");
                        }
                        try {

                            if (Double.parseDouble(c2.getString(0))<=0){
                                validInput = false;
                            }

                        }catch (Exception e){
                            validInput = false;
                        }

                    } while (c2.moveToNext());
                }
            }

            c2.close();

            //Log.e("validInput", String.valueOf(validInput));

            if (count >= 1 && validInput) {
                Log.e("validInput", String.valueOf(validInput));
                String outlet_ID = "";
                Cursor c5 = db.rawQuery("SELECT * FROM memos_draft where outlet_id='" + TempData.OutletID + "'");
                if (c5 != null) {
                    if (c5.moveToFirst()) {
                        do {
                            outlet_ID = c5.getString(c5.getColumnIndex("outlet_id"));
                        } while (c5.moveToNext());
                    }
                }

                Log.e("TempData.FiscalYearID: ", TempData.OutletID);

                if (!TempData.OutletID.equals(outlet_ID)) {
                    HashMap<String, String> map = new HashMap<String, String>();
                    map.put("isPushed", "0");
                    map.put("ngo_ins_id", TempData.InstituteID);
                    map.put("project_id", TempData.TargetCustomer);
                    map.put("outlet_id", TempData.OutletID);
                    map.put("market_id", TempData.MarketID);
                    db.InsertTable(map, "memos_draft");
                }

                TempData.TotalBonusProductList.clear();
                TempData.BonusChxSelected.clear();
                TempData.BonusProductQuantity.clear();

                String outlet_ID_For_Draft = "";
                Cursor c1 = db.rawQuery("SELECT * FROM bonus_items where is_draft='1' and outlet_id='" + TempData.OutletID + "' GROUP BY outlet_id");
                if (c1 != null) {
                    if (c1.moveToFirst()) {
                        do {
                            outlet_ID_For_Draft = c1.getString(c1.getColumnIndex("outlet_id"));
                        } while (c1.moveToNext());
                    }
                }

                Log.e(" outlet_ID_For_Draft ", " outlet_ID_For_Draft " + outlet_ID_For_Draft);
                Log.e("outlet_ID_For_Draft ", "TempData outlet_ID_For_Draft " + TempData.OutletID);
                if (TempData.OutletID.equalsIgnoreCase(outlet_ID_For_Draft)) {
                    Log.e("Intent_Draft ", " Intent_Draft " + outlet_ID_For_Draft);

                    Cursor c7 = db.rawQuery("SELECT outlet_name FROM outlets where outlet_id='" + TempData.OutletID + "'");
                    if (c7 != null) {
                        if (c7.moveToFirst()) {
                            do {
                                String outlet_name = c7.getString(0);
                                TempData.OutletName = outlet_name;
                            } while (c7.moveToNext());
                        }
                    }

                    Bonus_Draft();
                    Intent idn = new Intent(SalesOrderActivity.this, SalesOrderDetailsActivity.class);
                    startActivity(idn);
                    finish();

                } else {
                    if (TempData.editMemo.equalsIgnoreCase("true")) {
                        bonus_show();
                        Intent idn = new Intent(SalesOrderActivity.this, SalesOrderDetailsActivity.class);
                        startActivity(idn);
                        finish();
                        Log.e("editMemo", "Edit memo open");

                    } else {
                        Log.e("SalesOrderDetailsActivity1"," End");
                        Intent idn = new Intent(SalesOrderActivity.this, SalesOrderDetailsActivity.class);
                        startActivity(idn);
                        Log.e("editMemo1", "Edit memo open");
                        finish();
                    }
                }
            } else {
                Log.e("validintputs", String.valueOf(validInput)+"22");
                Toast.makeText(getApplicationContext(), "Please Enter Quantity For Selected Product!", Toast.LENGTH_LONG).show();
            }

        });
    }

    @Override
    protected void onPause() {
        super.onPause();
        TempData.BPbonus_product.clear();// Clear Data for HoReCa product bonus and open bonus shows in memo details
    }

    private void showAssistToast(String string) {
        String query = "SELECT product_name FROM products WHERE product_id='" + string + "' ";
        Log.e("QUERY_VALUE:", "..............." + "query" + query);
        Cursor c2 = db.rawQuery(query);
        int count = c2.getCount();
        Log.e("QUERY COUNT:", "..............." + count + "query" + query);
        c2.moveToFirst();
        if (c2 != null && c2.getCount()>0) {

            Toast.makeText(this,c2.getString(0)+" Product Quantity Not Meet The Fraction Salb",Toast.LENGTH_LONG).show();
        }

    }

    private boolean isFractionSlabExsist(String product_id) {

		Cursor c = db.rawQuery("select sales_qty from product_fraction_slab where  use_for_sale=1 and product_id='"+product_id+"'");
		if (c!=null && c.getCount()>0){

			return true;

		}else {

			return false;
		}

    }
    private boolean checkAndSetQuantityValidation(double giventQty,String product_id) {

        double actualquantity=giventQty;

        Log.e("floor",actualquantity+" - "+Math.floor(giventQty)+"= "+(actualquantity - Math.floor(giventQty)));
        if(actualquantity==Math.floor(giventQty)){

            return false;
        }else {

            Cursor c1 = db.rawQuery("select qty_in_base from products where product_id='"+product_id+"'");
            c1.moveToFirst();
            if (c1!=null && c1.getCount()>0 ){

               Double baseUnit = c1.getDouble(0);
               if (baseUnit==1){

                   return true;
               }
            }

            if (isFractionSlabExsist(product_id)) {
                  double remainder = actualquantity - Math.floor(giventQty);
                  DecimalFormat df2 = new DecimalFormat("#.##");

                Cursor c = db.rawQuery("select sales_qty from product_fraction_slab where sales_qty =" + df2.format(remainder) + " and use_for_sale=1 and product_id='"+product_id+"'");
                Log.e("check", "select sales_qty from product_fraction_slab where sales_qty =" +  df2.format(remainder)+ " and use_for_sale=1 and product_id=23" + c.getCount());
                c.moveToFirst();
                if (c != null && c.getCount() > 0) {

                        return false;

                } else {

                    return true;
                }
            }else {
                return true;
            }


        }

    }
    private void ProductCategoryParse() {
//		Cursor c = LoginActivity.myDB.rawQuery("SELECT * FROM product_categories_table where so_id="+"'"+getPreference("SO")+"'"+" and outlet_id="+"'"+getPreference("FiscalYearID")+"'", null);

        String proIn = "IN(";
        Cursor c1 = db.rawQuery("SELECT  VS.product_category_id FROM van_stocks VS INNER JOIN products P ON(P.product_id = VS.product_id) where VS.so_id=" + "'" + getPreference("SO") + "' AND VS.quantity >0 and P.product_type_id IN (1,2,3)");
        Log.e("VanSizeRow", "count..........." + c1.getCount());

        if (c1 != null) {
            if (c1.moveToFirst()) {
                do {

                    String product_id = c1.getString(0);
                    proIn = proIn + "'" + product_id + "'" + ",";

                } while (c1.moveToNext());
            }
            //Log.e("proIn", " "+proIn);
            if (proIn != "IN(")
                proIn = proIn.substring(0, proIn.length() - 1);
        }
        proIn = proIn + ")";
        Log.e("proIn111111.", " " + proIn);


        ProductCategoryID.add("00");
        ProductCategoryName.add("All");
        Cursor c = db.rawQuery("SELECT * FROM product_categories where so_id=" + "'" + getPreference("SO") + "' AND category_id " + proIn);
        Log.e("CATEGORY COUNT:", "count..." + c.getCount());

        if (c != null) {
            if (c.moveToFirst()) {
                do {

                    String product_category_id = c.getString(c.getColumnIndex("category_id"));
                    String product_category_name = c.getString(c.getColumnIndex("category_name"));

                    ProductCategoryID.add(product_category_id);
                    ProductCategoryName.add(product_category_name);

                } while (c.moveToNext());
            }

            ProductCategoryID.add("32");
            ProductCategoryName.add("Gift Item");

            ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(SalesOrderActivity.this, R.layout.spinner_text, ProductCategoryName);
            dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            ProductCategorySp.setAdapter(dataAdapter);

        }

    }


    //Saikat.....................................................
    public void VihicalStock(String CategoryID) {
        String proIn = "IN(";

        String pharmaQuery = "";
        if (getPreference("PharmaType").equalsIgnoreCase("1"))
            pharmaQuery = " AND ";


        Log.e("Van Stock Quantity > 0", " " + "SELECT DISTINCT * FROM van_stocks VS INNER JOIN products P ON(VS.product_id = P.product_id) where VS.so_id=" + "'" + getPreference("SO") + "' AND VS.quantity >0 AND P.product_type_id IN (1,3)");
        Cursor c1 = db.rawQuery("SELECT DISTINCT * FROM van_stocks VS INNER JOIN products P ON(VS.product_id = P.product_id) where VS.so_id=" + "'" + getPreference("SO") + "' AND VS.quantity >0 AND P.product_type_id IN (1,2,3) AND p.is_useable=1");

        if (c1 != null) {
            if (c1.moveToFirst()) {
                do {
                    String product_id = c1.getString(c1.getColumnIndex("product_id"));
                    proIn = proIn + "'" + product_id + "'" + ",";
                } while (c1.moveToNext());
            }
            Log.e("proIn", " " + proIn);
            if (TempData.editMemo.equalsIgnoreCase("true")) {

                Log.e("edited memo", " " + TempData.INVOICE_DETAILS_FOR_ALL_PRODUCT.toString());
                for (int i = 0; i < TempData.INVOICE_DETAILS_FOR_ALL_PRODUCT.size(); i++)
                    if (!proIn.contains(TempData.INVOICE_DETAILS_FOR_ALL_PRODUCT.get(i).get("product_id")))
                        proIn = proIn + "'" + TempData.INVOICE_DETAILS_FOR_ALL_PRODUCT.get(i).get("product_id") + "'" + ",";
            }
            if (proIn != "IN(")
                proIn = proIn.substring(0, proIn.length() - 1);
        }
        proIn = proIn + ")";
        Log.e("proIn", " " + proIn);

        //Start remove market wise product for not sale
        String productOut = "NOT IN(";
        Cursor removeMarketWiseProductQuery = db.rawQuery("SELECT * from market_product_controls where market_id=" + "'" +TempData.MarketID + "'");

        if (removeMarketWiseProductQuery != null) {
            if (removeMarketWiseProductQuery.moveToFirst()) {
                do {
                    String product_id = removeMarketWiseProductQuery.getString(removeMarketWiseProductQuery.getColumnIndex("product_id"));
                    productOut = productOut + "'" + product_id + "'" + ",";
                } while (removeMarketWiseProductQuery.moveToNext());
            }

            if (productOut != "NOT IN(")
                productOut = productOut.substring(0, productOut.length() - 1);
        }
        productOut = productOut + ")";
        Log.e("______productOut_____", " " + productOut);
        //End remove market wise product for not sale
        Log.e("TempDetails:", TempData.INVOICE_DETAILS_FOR_ALL_PRODUCT.toString());

        String query = "";
        if (!CategoryID.equalsIgnoreCase("00"))
            query = "SELECT DISTINCT * FROM product_boolean_table WHERE product_category_id=" + "'" + CategoryID + "'" + " AND outlet_id=" + "'" + getPreference("FiscalYearID") + "'" + " AND product_id " + proIn+ " and product_id " + productOut;
        else
            query = "SELECT DISTINCT * FROM product_boolean_table WHERE  product_id " + proIn + " and product_id " + productOut + " AND outlet_id=" + "'" + getPreference("FiscalYearID") + "'";

        //subrata da..................................................
        ItemListFromDB.clear();
        Cursor c = db.rawQuery(query);
        Log.e("INquery", query+" size="+c.getCount());
        if (c != null) {
            if (c.moveToFirst()) {
                do {


                    String outlet_id = c.getString(c.getColumnIndex("outlet_id"));
                    String product_id = c.getString(c.getColumnIndex("product_id"));
                    String quantity = c.getString(c.getColumnIndex("product_id"));


                    String product_name = "";
                    String query1 = "SELECT product_type_id,product_name FROM products WHERE product_id='" + product_id + "'";
                    Cursor c2 = db.rawQuery(query1);
                    if (c2 != null) {
                        if (c2.moveToFirst()) {
                            do {
                                product_type_id = c2.getString(0);
                                product_name = c2.getString(1);
                            } while (c2.moveToNext());
                        } c2.close();
                    }


                    String boolean12 = c.getString(c.getColumnIndex("boolean"));

                    Log.e("GGGGGGGGGGGGGGGGGGGGGGG", "HHHHHHHHHHHHHHHHHHHHHHHHHHHHHH outlet_id " + outlet_id);
                    Log.e("GGGGGGGGGGGGGGGGGGGGGGG", "GGGGGGGGGGGGGGGGGGGGGGGGGGGGGG product_id " + product_id);
                    Log.e("GGGGGGGGGGGGGGGGGGGGGGG", "GGGGGGGGGGGGGGGGGGGGGGGGGGGGGG product_name " + product_name);
                    Log.e("GGGGGGGGGGGGGGGGGGGGGGG", "GGGGGGGGGGGGGGGGGGGGGGGGGGGGGG product_boolean " + boolean12);

                    HashMap<String, String> product_list_map = new HashMap<String, String>();

                    product_list_map.put("product_category_id", CategoryID);
                    product_list_map.put("product_id", product_id);
                    product_list_map.put("product_name", getProductName(product_id,product_name));
                    product_list_map.put("boolean", boolean12);
                    ItemListFromDB.add(product_list_map);


                } while (c.moveToNext());
            }

            Log.e("SIZE:", "" + ItemListFromDB.size());
            Log.e("DATA:", "" + ItemListFromDB.toString());


            //reOrder(ItemListFromDB);

        }

        dataAdapter = new SalesOrderAdaper(this, reOrder(ItemListFromDB), getPreference("SO"), getPreference("FiscalYearID"));
        ListView listView = (ListView) findViewById(R.id.ProductListView);
        listView.setAdapter(dataAdapter);

        // reOrder(ItemListFromDB);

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

        Log.e("product_name", product_name);



        return product_name;
    }

    int getIndex(String value) {
        int pos = -1;
        for (int i = 0; i < orderWithID.size(); i++) {
            HashMap<String, String> map = orderWithID.get(i);
            Log.e("PRODUCT_ID", map.get("product_order"));
            if (map.get("product_order").equalsIgnoreCase(value))
                pos = i;
            Log.e("POS:", pos + "");
        }

        return pos;
    }


    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        // TODO Auto-generated method stub
        if (keyCode == KeyEvent.KEYCODE_BACK) {
            if (TempData.editMemo.equalsIgnoreCase("true")) {
                Intent idd = new Intent(SalesOrderActivity.this, MemoDetails.class);
                db.excQuery("UPDATE product_boolean_table SET  boolean='false'  WHERE  outlet_id='" + TempData.OutletID + "'");

                startActivity(idd);
                finish();
                return true;
            } else if (TempData.SaleScreen.equalsIgnoreCase("DraftScreen")) {
                Intent idd = new Intent(SalesOrderActivity.this, DraftMemosListActivity.class);
                startActivity(idd);
                finish();

            } else if (TempData.SaleScreen.equalsIgnoreCase("OutletAccount")) {
                Intent idd = new Intent(SalesOrderActivity.this, OutletAccountActivity.class);
                startActivity(idd);
                finish();

            }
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

            if (TempData.editMemo.equalsIgnoreCase("true")) {
                Intent idd = new Intent(SalesOrderActivity.this, MemoDetails.class);
                db.excQuery("UPDATE product_boolean_table SET  boolean='false'  WHERE  outlet_id='" + TempData.OutletID + "'");
                startActivity(idd);
                finish();
            } else if (TempData.SaleScreen.equalsIgnoreCase("DraftScreen")) {
                Intent idd = new Intent(SalesOrderActivity.this, DraftMemosListActivity.class);
                startActivity(idd);
                finish();

            } else if (TempData.SaleScreen.equalsIgnoreCase("OutletAccount")) {
                Intent idd = new Intent(SalesOrderActivity.this, OutletAccountActivity.class);
                startActivity(idd);
                finish();

            }
        } else if (v.getId() == R.id.btn_home) {
            Intent intent = new Intent(SalesOrderActivity.this, MainActivity.class);
            startActivity(intent);
            finish();
        }

    }

    private void bonus_show() {

        Log.e("SalesMemoNo", TempData.SalesMemoNo);
        String query1 = "SELECT MD.product_id, MD.quantity, P.product_name FROM memo_details MD LEFT JOIN products P ON (MD.product_id = P.product_id) WHERE MD.memo_no='" + TempData.SalesMemoNo + "' and MD.is_bonus='1' and product_type='2'";
        Log.e("bonus_show(query1)", "bonus_show(query1)" + query1);
        Cursor c2 = db.rawQuery(query1);
        if (c2 != null) {
            if (c2.moveToFirst()) {
                do {

                    String product_id = c2.getString(0);
                    String quantity = c2.getString(1);
                    String product_name = c2.getString(2);
                    HashMap<String, String> product_list_map = new HashMap<String, String>();

                    savePreference("bonus" + product_id, quantity);

                    product_list_map.put("product_id", product_id);
                    product_list_map.put("product_name", getProductName(c2.getString(0),c2.getString(2)));
                    product_list_map.put("quantity", quantity);

                    TempData.BonusProductQuantity.add(product_list_map);
                    TempData.TotalBonusProductList.add(product_list_map);

                    Log.e("TotalBonusProductList", " TotalBonusProductList for Sales Order: " + TempData.TotalBonusProductList);

                } while (c2.moveToNext());
            }
        }
    }

    private void Bonus_Draft() {

        Log.e("OutletData", TempData.OutletID);
        String query1 = "SELECT BI.product_id, BI.quantity, P.product_name FROM bonus_items BI LEFT JOIN products P ON (BI.product_id = P.product_id) WHERE BI.outlet_id='" + TempData.OutletID + "'";
        Log.e("bonus_show(query1)", "bonus_show(query1)" + query1);
        Cursor c2 = db.rawQuery(query1);
        if (c2 != null) {
            if (c2.moveToFirst()) {
                do {

                    String product_id = c2.getString(0);
                    String quantity = c2.getString(1);
                    String product_name = getProductName(c2.getString(0),c2.getString(2));
                    HashMap<String, String> product_list_map = new HashMap<String, String>();

                    savePreference("bonus" + product_id, quantity);

                    product_list_map.put("product_id", product_id);
                    product_list_map.put("product_name", product_name);
                    product_list_map.put("quantity", quantity);

                    TempData.BonusProductQuantity.add(product_list_map);
                    TempData.TotalBonusProductList.add(product_list_map);


                    Log.e("TotalBonusProductList", " TotalBonusProductList for Sales Order Draft : " + TempData.TotalBonusProductList);


                } while (c2.moveToNext());
            }
        }
    }

    private void OutletVisit() {

        Cursor cursor = db.rawQuery("SELECT count(_id) as num  FROM outlet_visit WHERE  date(updated_at)='"+getCurrentDate()+"' and outlet_id ='"+ getPreference("FiscalYearID")+"'");

        cursor.moveToFirst();
        Log.e("cursorvalue", "SELECT count(_id) as num  FROM outlet_visit WHERE  date(updated_at)='"+getCurrentDate()+"' and outlet_id ='"+ getPreference("FiscalYearID")+"'");
        if (cursor.getInt(0)<1){

            Cursor cursor1 = db.rawQuery("SELECT count(_id) as num  FROM memos WHERE memo_date='"+getCurrentDate()+"' and outlet_id ='"+ getPreference("FiscalYearID")+"'");

            Log.e("log_value","log");
            Log.e("cursor_inside", "SELECT count(_id) as num  FROM memos WHERE memo_date='"+getCurrentDate()+"' and outlet_id ='"+ getPreference("FiscalYearID")+"'");
            cursor1.moveToFirst();
            if (cursor1.getInt(0)<1){

        String lat = "" + new GPSTracker(getApplicationContext()).getLatitude();
        String lng = "" + new GPSTracker(getApplicationContext()).getLongitude();

        HashMap<String, String> map = new HashMap<String, String>();
        map.put("outlet_id", getPreference("FiscalYearID"));
        map.put("so_id", getPreference("SO"));
        map.put("latitude", lat);
        map.put("longitude", lng);
        map.put("isPushed", "0");
        db.InsertTable(map, "outlet_visit");

        //Log.e("map_data",map.get("outlet_id").toString());
        Toast.makeText(SalesOrderActivity.this, "Outlet Visit Successfully", Toast.LENGTH_LONG).show();
        db.rawQuery("DELETE FROM product_boolean_table WHERE outlet_id ='" + TempData
                .OutletID + "'");
            }else
                Toast.makeText(this,"You Have Visited This Outlet Today",Toast.LENGTH_LONG).show();
        }else {
            Toast.makeText(this,"You Have Visited This Outlet Today",Toast.LENGTH_LONG).show();
        }

        Intent idd = new Intent(SalesOrderActivity.this, OutletAccountActivity.class);
        startActivity(idd);
        finish();
    }
}
