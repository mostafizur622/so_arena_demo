package com.arena.smc.sales;

import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.DatabaseUtils;
import android.graphics.Color;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import com.arena.bonusPolicy.PolicyBonusProduct;
import com.arena.bonusPolicy.PolicyProduct;
import com.arena.smc.adaper.AdapterForBonusPolicyProductSelection;
import com.arena.smc.adaper.AdapterForBonusPolicyProductSelection1;
import com.arena.smc.util.ParentActivity;
import com.arena.smc.util.TempData;
import com.google.gson.Gson;

import java.util.ArrayList;
import java.util.HashMap;

import static android.content.ContentValues.TAG;
import static com.arena.smc.adaper.SalesOrderDetailsAdaper1.bonus_policylistener;
import static com.arena.smc.util.TempData.BPBonusProductView;
import static com.arena.smc.util.TempData.BPSelected_policy_type;
import static com.arena.smc.util.TempData.BPSelected_set;
import static com.arena.smc.util.TempData.BPbonus_product;
import static com.arena.smc.util.TempData.BPbonus_product_t;
import static com.arena.smc.util.TempData.BPbonus_product_temp;
import static com.arena.smc.util.TempData.PolicySetRelation;
import static com.arena.smc.util.TempData.SalesMemoNo;
import static com.arena.smc.util.TempData.discount_data;
import static com.arena.smc.util.TempData.discountmap;
import static com.arena.smc.util.TempData.discounttype;
import static com.arena.smc.util.TempData.policyArrayList;
import static com.arena.smc.util.TempData.policyBonusProductArrList;
import static com.arena.smc.util.TempData.policy_id;
import static com.arena.smc.util.TempData.priceMap;
import static com.arena.smc.util.TempData.price_idMap;
import static com.arena.smc.util.TempData.roundTwoDecimal;

public class policy_set_for_dis_or_bonus extends ParentActivity {

    Button bonus_product, set_discount, CancelButton, set1, set2;
    DatabaseHandler db;
    String polictype, policy_id, option_id, formula;
    ListView listView, ListViewSetRelation;
    LinearLayout bproducts, policy_set;
    View devider;
    TextView ProductName;
    TextView edqty;
    AdapterForBonusPolicyProductSelection adapterForBonusPolicyProductSelection;
    AdapterForBonusPolicyProductSelection1 adapterForBonusPolicyProductSelection1;
    ArrayList<PolicyBonusProduct> policyBonusProductArrayList;
    String minQty, Quantity, setSelection, disSelection;
    int setSelectionPostion, disPosition;
    ArrayList<HashMap<String, String>> formulaArrayMap = new ArrayList<>();
    boolean memoeditable = true;
    ArrayList<HashMap<String, String>> list = new ArrayList<>();
    double totalqty = 0.00;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_policy_set_for_dis_or_bonus);

        db = new DatabaseHandler(this);
        bonus_product = findViewById(R.id.bonus_product);
        set_discount = findViewById(R.id.set_discount);
        set1 = findViewById(R.id.set1);
        set2 = findViewById(R.id.set2);
        edqty = findViewById(R.id.edqty);
        ProductName = findViewById(R.id.ProductName);
        listView = findViewById(R.id.ProductListView);
        ListViewSetRelation = findViewById(R.id.ProductListView1);// set relation list view---------
        bproducts = findViewById(R.id.policy_tag_layout);
        policy_set = findViewById(R.id.policy_set);
        devider = findViewById(R.id.devider);
        CancelButton = findViewById(R.id.CancelButton);

        if (getIntent() != null) {

            polictype = getIntent().getStringExtra("policy_type");
            policy_id = getIntent().getStringExtra("policy_id");
            option_id = getIntent().getStringExtra("option_id");
            option_id = getIntent().getStringExtra("option_id");

            if (getIntent().hasExtra("disPosition")){
                disSelection = getIntent().getStringExtra("disSelection");
                disPosition = getIntent().getIntExtra("disPosition", 0);
                Log.i("disSelection", String.valueOf(disSelection) );
            }

            if (getIntent().hasExtra("formula")) {
                formula = getIntent().getStringExtra("formula");
                setSelection = getIntent().getStringExtra("setSelection");
                setSelectionPostion = getIntent().getIntExtra("setPosition", 0);
                Log.i("setSelection", String.valueOf(setSelection) );
            } else {
                formula = "";
            }

            if (getIntent().hasExtra("min_qty")) {
                minQty = getIntent().getStringExtra("min_qty");
            } else {
                minQty = "";
            }

            if (getIntent().hasExtra("combinedQty")) {
                Quantity = getIntent().getStringExtra("combinedQty");
            } else {
                Quantity = "";
            }

            ProductName.setText(getIntent().getStringExtra("policy_name"));
            Log.e("productpolictype", "polictype=" + polictype + "policy_id=" + policy_id + "option_id=" + option_id + "" + formula);
        }

        int dm=0,dm_chk = 1;
        if(disSelection.equals("1"))
        {
            dm=0;
            dm_chk=1;
            set_discount.setBackgroundResource(R.drawable.bg_btn_submit);
            listView.setVisibility(View.VISIBLE);
            bonus_product.setBackgroundColor(Color.parseColor("#DDDDDD"));
            set_discount.setTextColor(Color.parseColor("#ffffff"));
            bonus_product.setTextColor(Color.parseColor("#000000"));

        }
        else if(disSelection.equals("2"))
        {
            dm=1;
            dm_chk=2;
            bonus_product.setBackgroundResource(R.drawable.bg_btn_submit);
            set_discount.setBackgroundColor(Color.parseColor("#DDDDDD"));
            bonus_product.setTextColor(Color.parseColor("#ffffff"));
            set_discount.setTextColor(Color.parseColor("#000000"));


            ArrayList<HashMap<String, String>> BPBonusProductView_policy_id = new ArrayList<HashMap<String, String>>();
            BPBonusProductView_policy_id=BPBonusProductView.get(policy_id);

            Log.e("policy_id111111",policy_id+"  "+PolicySetRelation.size());

            Log.e("SetRelation",PolicySetRelation.get(policy_id)+"---");
          //  if (PolicySetRelation.containsKey(policy_id))
            if(!PolicySetRelation.containsKey(policy_id) || PolicySetRelation.get(policy_id).equals("AND"))
            {
                ArrayList<HashMap<String, String>> set1 = new ArrayList<HashMap<String, String>>();
                ArrayList<HashMap<String, String>> set2 = new ArrayList<HashMap<String, String>>();
                for (int i = 0; i < BPBonusProductView_policy_id.size(); i++) {
                    if(BPBonusProductView_policy_id.get(i).get("set").equals("1"))
                    {
                        set1.add(BPBonusProductView_policy_id.get(i));
                    }
                    else if(BPBonusProductView_policy_id.get(i).get("set").equals("2"))
                    {
                        set2.add(BPBonusProductView_policy_id.get(i));
                    }
                }

                Log.e(TAG, "Set1: " + new Gson().toJson(set1));
                Log.e(TAG, "Set2: " + new Gson().toJson(set2));
                if(set1.size()>0 && !set1.get(0).get("relation").equals("AND")) {

                    adapterForBonusPolicyProductSelection = new AdapterForBonusPolicyProductSelection(this, set1, Double.parseDouble(set1.get(0).get("provided_qty")));
                    listView.setAdapter(adapterForBonusPolicyProductSelection);
                }
                else
                {
                    listView.setVisibility(View.GONE);
                    devider.setVisibility(View.GONE);
                }
                if(set2.size()>0 && !set2.get(0).get("relation").equals("AND"))
                { Log.e("Debug_T7", "Set1: " + new Gson().toJson(set1));
                    adapterForBonusPolicyProductSelection1 = new AdapterForBonusPolicyProductSelection1(this, set2, Double.parseDouble(set2.get(0).get("provided_qty")));
                    ListViewSetRelation.setAdapter(adapterForBonusPolicyProductSelection1);
                }
                else
                {
                    ListViewSetRelation.setVisibility(View.GONE);
                    devider.setVisibility(View.GONE);
                }

            }
            else
            {
                set1.setVisibility(View.VISIBLE);
                set2.setVisibility(View.VISIBLE);
                if(BPSelected_set.get(policy_id).equals("1"))
                {
                    set1.setTextColor(Color.parseColor("#fff"));
                    set1.setBackgroundColor(Color.parseColor("#00a65a"));

                    set2.setBackgroundColor(Color.parseColor("#fafafa"));
                    set2.setTextColor(Color.parseColor("#666"));
                }
                else
                {
                    set2.setBackgroundColor(Color.parseColor("#00a65a"));
                    set2.setTextColor(Color.parseColor("#fff"));

                    set1.setBackgroundColor(Color.parseColor("#fafafa"));
                    set1.setTextColor(Color.parseColor("#666"));
                }
                if(BPBonusProductView_policy_id.size()>0 && !BPBonusProductView_policy_id.get(0).get("relation").equals("AND")) {
                    Log.e("Debug_T6", "Set1: " + new Gson().toJson(set1));
                    adapterForBonusPolicyProductSelection = new AdapterForBonusPolicyProductSelection(this, BPBonusProductView_policy_id, Double.parseDouble(BPBonusProductView_policy_id.get(0).get("provided_qty")));
                    listView.setAdapter(adapterForBonusPolicyProductSelection);
                    ListViewSetRelation.setVisibility(View.GONE);
                    devider.setVisibility(View.GONE);
                }
            }
        }

        bonus_product.setOnClickListener(view -> {
            BPSelected_policy_type.put(policy_id,"2");
            bonus_policylistener.setBonus_type(2);
            listView.setVisibility(View.VISIBLE);
            bonus_product.setBackgroundResource(R.drawable.bg_btn_submit);
            set_discount.setBackgroundColor(Color.parseColor("#DDDDDD"));
            bonus_product.setTextColor(Color.parseColor("#ffffff"));
            set_discount.setTextColor(Color.parseColor("#000000"));

            set1.setOnClickListener(v -> {
                BPSelected_set.put(policy_id,"1");
                bonus_policylistener.setBonus_type(2);

                set1.setTextColor(Color.parseColor("#FFFFFF"));
                set1.setBackgroundColor(Color.parseColor("#00A65A"));

                set2.setBackgroundColor(Color.parseColor("#FAFAFA"));
                set2.setTextColor(Color.parseColor("#666666"));

                ArrayList<HashMap<String, String>> BPBonusProductView_policy_id = new ArrayList<HashMap<String, String>>();
                BPBonusProductView_policy_id=BPBonusProductView.get(policy_id);
                if(BPBonusProductView_policy_id.size()>0 && !BPBonusProductView_policy_id.get(0).get("relation").equals("AND"))
                { Log.e("Debug_T0", "Set1: " + new Gson().toJson(set1));
                    adapterForBonusPolicyProductSelection = new AdapterForBonusPolicyProductSelection(this, BPBonusProductView_policy_id, Double.parseDouble(BPBonusProductView_policy_id.get(0).get("provided_qty")));
                    listView.setAdapter(adapterForBonusPolicyProductSelection);
                }
                else
                {
                    listView.setAdapter(null);
                }
            });

            set2.setOnClickListener(v -> {
                BPSelected_set.put(policy_id,"2");
                bonus_policylistener.setBonus_type(2);

                set2.setBackgroundColor(Color.parseColor("#00A65A"));
                set2.setTextColor(Color.parseColor("#FFFFFF"));

                set1.setBackgroundColor(Color.parseColor("#FAFAFA"));
                set1.setTextColor(Color.parseColor("#666666"));

                ArrayList<HashMap<String, String>> BPBonusProductView_policy_id = new ArrayList<HashMap<String, String>>();
                BPBonusProductView_policy_id=BPBonusProductView.get(policy_id);
                if(BPBonusProductView_policy_id.size()>0 && !BPBonusProductView_policy_id.get(0).get("relation").equals("AND"))
                {
                    Log.e("Debug_T3", "Set1: " + new Gson().toJson(set1));
                    adapterForBonusPolicyProductSelection = new AdapterForBonusPolicyProductSelection(this, BPBonusProductView_policy_id, Double.parseDouble(BPBonusProductView_policy_id.get(0).get("provided_qty")));
                    listView.setAdapter(adapterForBonusPolicyProductSelection);
                }
                else
                {
                    listView.setAdapter(null);
                }
            });





            ArrayList<HashMap<String, String>> BPBonusProductView_policy_id = new ArrayList<HashMap<String, String>>();
            BPBonusProductView_policy_id=BPBonusProductView.get(policy_id);
            Log.e(TAG, "BPBonusProductView_policy_id: " + new Gson().toJson(BPBonusProductView_policy_id));
            Log.e(TAG, "PolicySetRelation: " + new Gson().toJson(PolicySetRelation));
            Log.e("SetRelation",PolicySetRelation.get(policy_id)+"---");
            if(PolicySetRelation.get(policy_id) == null || PolicySetRelation.get(policy_id).equals("") || PolicySetRelation.get(policy_id).equals("AND") )
            {
                ArrayList<HashMap<String, String>> set1 = new ArrayList<HashMap<String, String>>();
                ArrayList<HashMap<String, String>> set2 = new ArrayList<HashMap<String, String>>();
                for (int i = 0; i < BPBonusProductView_policy_id.size(); i++) {
                    if(BPBonusProductView_policy_id.get(i).get("set").equals("1"))
                    {
                        set1.add(BPBonusProductView_policy_id.get(i));
                    }
                    else if(BPBonusProductView_policy_id.get(i).get("set").equals("2"))
                    {
                        set2.add(BPBonusProductView_policy_id.get(i));
                    }
                }

                Log.e("Debug_T1", "Set1: " + new Gson().toJson(set1));
                Log.e("Debug_T2", "Set2: " + new Gson().toJson(set2));
                if(set1.size()>0 && set1.get(0).get("relation").equals("OR")) {

                    adapterForBonusPolicyProductSelection = new AdapterForBonusPolicyProductSelection(this, set1, Double.parseDouble(set1.get(0).get("provided_qty")));
                    listView.setAdapter(adapterForBonusPolicyProductSelection);
                }
                else if(set2.size()>0 && set2.get(0).get("relation").equals("OR"))
                  {
                    Log.e("Debug_T8", "Set1: " + new Gson().toJson(set2));
                    adapterForBonusPolicyProductSelection1 = new AdapterForBonusPolicyProductSelection1(this, set2, Double.parseDouble(set2.get(0).get("provided_qty")));
                    ListViewSetRelation.setAdapter(adapterForBonusPolicyProductSelection1);
                }
                else if(set1.size()>0 && set1.get(0).get("relation").equals("AND")) {
                    Double eligeble_qty=0.0;
                    for (int t=0; t<set1.size();t++){
                        eligeble_qty+=Double.parseDouble(set1.get(t).get("provided_qty"));
                    }
                    adapterForBonusPolicyProductSelection = new AdapterForBonusPolicyProductSelection(this, set1, eligeble_qty);
                    listView.setAdapter(adapterForBonusPolicyProductSelection);
                }
                else if(set2.size()>0 && set2.get(0).get("relation").equals("AND"))
                { Double eligeble_qty=0.0;
                    for (int t=0; t<set2.size();t++){
                        eligeble_qty+=Double.parseDouble(set2.get(t).get("provided_qty"));
                    }
                    Log.e("Debug_T8", "Set1: " + new Gson().toJson(set2));
                    adapterForBonusPolicyProductSelection1 = new AdapterForBonusPolicyProductSelection1(this, set2, eligeble_qty);
                    ListViewSetRelation.setAdapter(adapterForBonusPolicyProductSelection1);
                }
                else
                {
                    ListViewSetRelation.setVisibility(View.GONE);
                    devider.setVisibility(View.GONE);
                }

            }
            else
            {
                set1.setVisibility(View.VISIBLE);
                set2.setVisibility(View.VISIBLE);
                set1.setVisibility(View.VISIBLE);
                set2.setVisibility(View.VISIBLE);
                if(BPSelected_set.get(policy_id).equals("1"))
                {
                    set1.setBackgroundColor(Color.parseColor("#00A65A"));
                    set1.setTextColor(Color.parseColor("#FFFFFF"));

                    set2.setBackgroundColor(Color.parseColor("#FAFAFA"));
                    set2.setTextColor(Color.parseColor("#666666"));
                }
                else
                {
                    set2.setBackgroundColor(Color.parseColor("#00A65A"));
                    set2.setTextColor(Color.parseColor("#FFFFFF"));

                    set1.setBackgroundColor(Color.parseColor("#FAFAFA"));
                    set1.setTextColor(Color.parseColor("#666666"));
                }
                if(BPBonusProductView_policy_id.size()>0 && !BPBonusProductView_policy_id.get(0).get("relation").equals("AND")) {
                    Log.e("Debug_T4", "Set1: " + new Gson().toJson(set1));
                    adapterForBonusPolicyProductSelection = new AdapterForBonusPolicyProductSelection(this, BPBonusProductView_policy_id, Double.parseDouble(BPBonusProductView_policy_id.get(0).get("provided_qty")));
                    listView.setAdapter(adapterForBonusPolicyProductSelection);
                    ListViewSetRelation.setVisibility(View.GONE);
                    devider.setVisibility(View.GONE);
                }
            }

        });

        set_discount.setOnClickListener(view -> {
            BPSelected_policy_type.put(policy_id,"1");
            bonus_policylistener.setBonus_type(2);

            set_discount.setBackgroundResource(R.drawable.bg_btn_submit);
            listView.setVisibility(View.INVISIBLE);
            bonus_product.setBackgroundColor(Color.parseColor("#DDDDDD"));
            set_discount.setTextColor(Color.parseColor("#ffffff"));
            bonus_product.setTextColor(Color.parseColor("#000000"));
        });
        CancelButton.setOnClickListener(v -> {

            if (adapterForBonusPolicyProductSelection != null) {

                ArrayList<HashMap<String, String>> list = adapterForBonusPolicyProductSelection.getdata();
                Log.e(TAG, "AdapterList1: " + new Gson().toJson(list));
                for (int i = 0; i < list.size(); i++) {
                    if (Double.parseDouble(list.get(i).get("quantity")) <= 0 && Boolean.parseBoolean(list.get(i).get("selected_s"))) {
                        Toast.makeText(getApplicationContext(), "Can Not select 0 Quantity For " + list.get(i).get("item"), Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if (
                            !chekVanstock(
                                    list.get(i).get("product_id"),
                                    Double.parseDouble(list.get(i).get("quantity")),
                                    Boolean.parseBoolean(list.get(i).get("selected_s")),
                                    list.get(i).get("policy_id"),
                                    list.get(i).get("measurement_unit_id"))
                    )
                    {
                        Toast.makeText(getApplicationContext(), "Van Stock not available of " + list.get(i).get("item"), Toast.LENGTH_SHORT).show();
                        return;
                    }

                }
            }
            if (adapterForBonusPolicyProductSelection1 != null) {
                ArrayList<HashMap<String, String>> list = adapterForBonusPolicyProductSelection1.getdata();
                Log.e(TAG, "AdapterList2: " + new Gson().toJson(list));
                for (int i = 0; i < list.size(); i++) {
                    if (Double.parseDouble(list.get(i).get("quantity")) <= 0 && Boolean.parseBoolean(list.get(i).get("selected_s"))) {
                        Toast.makeText(getApplicationContext(), "Can Not select 0 Quantity For " + list.get(i).get("item"), Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if (
                            !chekVanstock(
                                    list.get(i).get("product_id"),
                                    Double.parseDouble(list.get(i).get("quantity")),
                                    Boolean.parseBoolean(list.get(i).get("selected_s")),
                                    list.get(i).get("policy_id"),
                                    list.get(i).get("measurement_unit_id"))
                    )
                    {
                        Toast.makeText(getApplicationContext(), "Van Stock not available of " + list.get(i).get("item"), Toast.LENGTH_SHORT).show();
                        return;
                    }

                }
            }

            finish();

        });

}


    private void setDiscount(String policy_id, String option_id) {

        ArrayList<PolicyProduct> policy_product_list = db.getPolicy_Product_List(policy_id);
        ArrayList<HashMap<String, String>> policyWiseSlabArrayList=db.getOption_List(option_id);

        Log.i(TAG, "policy_product_list: " + new Gson().toJson(policy_product_list));

        for(int pp=0; pp<policy_product_list.size(); pp++){
            Integer product_id = Integer.valueOf(policy_product_list.get(pp).getRoot_product_id());

            setOnlydiscount(policyWiseSlabArrayList.get(0).get("Option_id"),
                    policyWiseSlabArrayList.get(0).get("Discount_type"),
                    policyWiseSlabArrayList.get(0).get("Discount_amt"),
                    String.valueOf(product_id),
                    policyWiseSlabArrayList.get(0).get("Policy_id"), "0");

        }

    }


    private void setOnlydiscount(String option_id, String discount_type, String discount_amount, String option_product_id, String policy_id, String recall_Qty) {

        try {
            //discount_type 0 % and 1 amount
            Cursor cursor = db.rawQuery("select pc.price, pc.slab_id from product_combinations as pc inner join policy_option_price_slab as pops on pops.slab_id = pc.slab_id where pops.policy_product_option_id='" + option_id + "' and pops.option_product_id='" + option_product_id + "' and pc.product_id = '" + option_product_id + "'", "Bonus_product_Policy6");
            Log.d("discount", DatabaseUtils.dumpCursorToString(cursor) + " : " + discount_amount);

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
                price_idMap.put(option_product_id, cursor.getString(1) + ""); //51482
            }
            cursor.close();
        } catch (NumberFormatException e) {
            e.printStackTrace();
        }

    }


    private void clearprevioutdata(String Product_id, String Meadurement_id, String policy_id) {
        try {
            for (int i = 0; i < BPbonus_product_t.size(); i++) {
                if (BPbonus_product_t.get(i).get("product_id").equalsIgnoreCase(Product_id) && BPbonus_product_t.get(i).get("measurement_unit_id").equalsIgnoreCase(Meadurement_id) && BPbonus_product_t.get(i).get("policy_id").equalsIgnoreCase(policy_id)) {
                    Log.e("remove", BPbonus_product_t.get(i).get("item"));
                    BPbonus_product_t.remove(i);

                    return;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    private ArrayList<HashMap<String, String>> getmemoqtywithpolicy(String policy_id) {
        ArrayList<HashMap<String, String>> list = new ArrayList<>();

        Cursor cursor = db.rawQuery("select product_id,quantity,Unit_id from memo_details where memo_no='" + SalesMemoNo + "' and policy_id ='" + policy_id + "' and is_bonus='3'", "getmemoqty");
        cursor.moveToFirst();
        if (cursor != null && cursor.getCount() > 0) {

            do {

                HashMap<String, String> map = new HashMap<String, String>();
                map.put("product_id", cursor.getString(0));
                map.put("item", getProductName(cursor.getString(0)));
                map.put("policy_id", policy_id);

                if (cursor.getString(2) != null) {
                    map.put("measurement_unit_id", cursor.getString(2));
                    map.put("measurement_unit_name", getMeasurementUnitName(cursor.getString(2)));
                }
                map.put("quantity", cursor.getString(1));

                list.add(map);
            } while (cursor.moveToNext());
        }
        cursor.close();

        return list;
    }

    private void checkBonusproducts(HashMap<String, String> map) {
        Log.e("mapDetails123", map.toString());
      /*  double count = Double.parseDouble(map.get("quantity"));
        savePreference("tqty" + map.get("product_id"), (Double.parseDouble(getPreference("tqty" + map.get("product_id"))) + count) + "");*/


        if (BPbonus_product_t.size() == 0) {
            Log.e("size_Zero", map.toString());
            BPbonus_product_t.add(map);
            return;
        } else {
            for (int i = 0; i < BPbonus_product_t.size(); i++) {
                Log.e("mapdental", map.toString() + " i=" + i);
                Log.e("size_product_id", BPbonus_product_t.get(i).get("product_id") + "  size " + BPbonus_product_t.size() + "  " + BPbonus_product_t.get(i).get("measurement_unit_id") + " " + map.get("quantity"));
                if (BPbonus_product_t.get(i).get("product_id").equalsIgnoreCase(map.get("product_id")) && BPbonus_product_t.get(i).get("measurement_unit_id").equalsIgnoreCase(map.get("measurement_unit_id")) && BPbonus_product_t.get(i).get("policy_id").equalsIgnoreCase(map.get("policy_id"))) {
                    //Log.e("mapdental",map.toString());
                    Log.e("map123", map.get("product_id") + "  BPbonus_product_t  " + Double.parseDouble(map.get("quantity")) + " " + BPbonus_product_t.get(i).get("quantity") + " i=" + i);
                    Log.e("map1234", map.get("product_id") + " BPbonus_product_t  " + (Double.parseDouble(BPbonus_product_t.get(i).get("quantity")) + Double.parseDouble(map.get("quantity"))) + " i=" + i);
                    BPbonus_product_t.get(i).put("quantity", (Double.parseDouble(BPbonus_product_t.get(i).get("quantity")) + Double.parseDouble(map.get("quantity"))) + "");
                    return;

                } else {
                    if (containbonusProduct(map)) {
                        BPbonus_product_t.add(map);
                        return;
                    }

                    Log.e("not_match", map.toString());

                }

            }


        }


    }

    private boolean containbonusProduct(HashMap<String, String> map) {
        for (int i = 0; i < BPbonus_product_t.size(); i++) {
            Log.e("size_product_id", BPbonus_product_t.get(i).get("product_id") + "  size " + BPbonus_product_t.size() + "  " + BPbonus_product_t.get(i).get("measurement_unit_id"));
            if (BPbonus_product_t.get(i).get("product_id").equalsIgnoreCase(map.get("product_id")) && BPbonus_product_t.get(i).get("measurement_unit_id").equalsIgnoreCase(map.get("measurement_unit_id")) && BPbonus_product_t.get(i).get("policy_id").equalsIgnoreCase(map.get("policy_id"))) {


                return false;

            }
        }
        return true;
    }

    private void setBonusProductlist(String policy_id, String option_id, LinearLayout bproducts) {

        String query = "select * from policy_bonus_product where policy_id ='" + policy_id + "' and option_id ='" + option_id + "'";

        Cursor bonus_product = db.rawQuery(query, "Bonus_product_Policy99");

        bonus_product.moveToFirst();
        if (bonus_product != null && bonus_product.getCount() > 0) {

            do {
                if (bonus_product.getInt(bonus_product.getColumnIndex("relation")) == 0) {

                    String stockQtyquey = "SELECT SUM(quantity) as quantity FROM  van_stocks WHERE product_id='" + bonus_product.getString(bonus_product.getColumnIndex("bonus_product_id")) + "'";
                    Log.e("STOCK_QUERY:", stockQtyquey);
                    double stockQty = 0;
                    Cursor cursor1 = db.rawQuery(stockQtyquey, "Bonus_product_Policy7");
                    if (cursor1 != null) {
                        if (cursor1.moveToFirst()) {

                            if (!TempData.editMemo.equalsIgnoreCase("true"))
                                stockQty = cursor1.getDouble(0) - Double.parseDouble(getPreference(bonus_product.getString(bonus_product.getColumnIndex("bonus_product_id"))));
                            else {
                                stockQty = cursor1.getDouble(0);
                            }
                            Log.e("stockQty", stockQty + " no " + cursor1.getDouble(0) + " yes" + getPreference(bonus_product.getString(bonus_product.getColumnIndex("bonus_product_id"))) + "bonus_product_id");
                            Double requrid_stock = 0.00;
                            if (TempData.editMemo.equalsIgnoreCase("false")) {
                                requrid_stock = Double.parseDouble(ConvertToDispencer(bonus_product.getString(bonus_product.getColumnIndex("bonus_product_id")), getmemoqty(bonus_product.getString(bonus_product.getColumnIndex("bonus_product_id")), policy_id) + "", bonus_product.getString(bonus_product.getColumnIndex("unit_id"))));
                                stockQty = stockQty + Double.parseDouble(ConvertToDispencer(bonus_product.getString(bonus_product.getColumnIndex("bonus_product_id")), getmemoqty(bonus_product.getString(bonus_product.getColumnIndex("bonus_product_id")), policy_id) + "", bonus_product.getString(bonus_product.getColumnIndex("unit_id"))));
                                Log.e("stockQtyfinal", stockQty + getProductName(bonus_product.getString(bonus_product.getColumnIndex("bonus_product_id"))) + " " + Double.parseDouble(ConvertToDispencer(bonus_product.getString(bonus_product.getColumnIndex("bonus_product_id")), bonus_product.getString(bonus_product.getColumnIndex("bonus_qty")), bonus_product.getString(bonus_product.getColumnIndex("unit_id")))));
                            } else {
                                requrid_stock = Double.parseDouble(ConvertToDispencer(bonus_product.getString(bonus_product.getColumnIndex("bonus_product_id")), bonus_product.getString(bonus_product.getColumnIndex("bonus_qty")), bonus_product.getString(bonus_product.getColumnIndex("unit_id"))));
                            }
                            Log.e("stockQty", stockQty + "");


                            if (stockQty >= requrid_stock) {

                                bproducts.setVisibility(View.VISIBLE);

                                Cursor product_name = db.rawQuery("select product_name,product_id from products where product_id=" + bonus_product.getString(bonus_product.getColumnIndex("bonus_product_id")), "Bonus_product_Policy995");
                                product_name.moveToFirst();
                                if (product_name != null && product_name.getCount() > 0) {

                                    HashMap<String, String> map = new HashMap<>();
                                    map.put("item", product_name.getString(0));
                                    map.put("quantity", getQty(product_name.getString(1), bonus_product.getString(bonus_product.getColumnIndex("unit_id")), policy_id));
                                    Log.e("hobenakano " + product_name.getString(0), getQty(product_name.getString(1), bonus_product.getString(bonus_product.getColumnIndex("unit_id")), policy_id) + "" + policy_id);
                                    map.put("quantitydb", bonus_product.getString(bonus_product.getColumnIndex("bonus_qty")));
                                    map.put("quantityin", getproductwiseQty(product_name.getString(1), bonus_product.getString(bonus_product.getColumnIndex("unit_id")), policy_id));
                                    map.put("selected_s", getproducselected(product_name.getString(1), bonus_product.getString(bonus_product.getColumnIndex("unit_id")), policy_id));
                                    map.put("product_id", product_name.getString(1));
                                    map.put("policy_id", policy_id);
                                    map.put("measurement_unit_id", bonus_product.getString(bonus_product.getColumnIndex("unit_id")));
                                    map.put("measurement_unit_name", getMeasurementUnitName(bonus_product.getString(bonus_product.getColumnIndex("unit_id"))));
                                    map.put("editable", "true");
                                    Log.e("mydatas", map.toString());
                                    list.add(map);


                                    totalqty = totalqty + Double.parseDouble(getQty1(product_name.getString(1), bonus_product.getString(bonus_product.getColumnIndex("unit_id")), policy_id));

                                    for (int i = 0; i < list.size() - 1; i++) {
                                        if (Double.parseDouble(list.get(i).get("quantitydb")) != Double.parseDouble(list.get(i + 1).get("quantitydb")) && list.get(i).get("policy_id").equalsIgnoreCase(policy_id)) {

                                            for (int j = 0; j < list.size(); j++) {
                                                list.get(i).put("editable", "false");
                                                list.get(i).put("quantity", list.get(i).get("quantityin"));
                                            }

                                        }

                                    }

                                    Log.e("tostring", map.toString());
                                }

                            }
                        }
                    }
                    cursor1.close();
                    bproducts.setVisibility(View.VISIBLE);
                } else {

                    bproducts.setVisibility(View.GONE);

                    continue;
                }


            } while (bonus_product.moveToNext());

            bonus_product.close();
        }
        if (list.size() >= 1) {
            Log.e("Debug_T5", "Set1: " + new Gson().toJson(set1));
            adapterForBonusPolicyProductSelection = new AdapterForBonusPolicyProductSelection(this, list, totalqty);
            listView.setAdapter(adapterForBonusPolicyProductSelection);
        }

    }

    private String getProductName(String bonus_product_id) {
        String pname = "";
        String productsquery = "SELECT product_id,product_name FROM  products WHERE product_id='" + bonus_product_id + "' limit 1";
        Log.e("STOCK QUERY:", productsquery);
        Cursor cursor = db.rawQuery(productsquery, "Bonus_product_Policy8");
        cursor.moveToFirst();
        if (cursor != null && cursor.getCount() > 0) {
            return getProductName(bonus_product_id,cursor.getString(1));
        }

        return "unDefine";
    }

    private String getProductName(String product_id, String product_name) {

        Cursor virtual_cursor = db.rawQuery("select is_virtual,parent_id from products where product_id="+product_id);
        virtual_cursor.moveToFirst();
        if (virtual_cursor!=null && virtual_cursor.getCount()>0){

            if (virtual_cursor.getInt(0)==1){

                Cursor cname = db.rawQuery("select quantity from van_stocks where product_id="+virtual_cursor.getString(1));
                if (cname!=null && cname.getCount()>0){
                    cname.moveToFirst();
                    if (cname.getDouble(0)==0){
                        Cursor childCount = db.rawQuery("SELECT count(p._id) from Products as p INNER JOIN van_stocks as vs on p.product_id=vs.product_id WHERE vs.quantity>0 and p.parent_id="+virtual_cursor.getString(1));
                            childCount.moveToFirst();
                        if (childCount.getInt(0)==1){
                            Cursor pro_name = db.rawQuery("select product_name from products where product_id="+virtual_cursor.getString(1));
                            pro_name.moveToFirst();
                            product_name= pro_name.getString(0);
                        }
                    }
                }
            }

        }



        return product_name;
    }


    private String getproducpolicy(String pid) {

        for (int i = 0; i < BPbonus_product_temp.size(); i++) {

            if (BPbonus_product_temp.get(i).get("product_id").equalsIgnoreCase(pid)) {
                // Log.e("quantity"+pid,BPbonus_product.get(i).get("selected_s"));
                return BPbonus_product_temp.get(i).get("policy_id");
            }
        }
        return "0";
    }

    private String getproductwiseQty(String pid, String m_id, String Policy_id) {
        try {
            for (int i = 0; i < BPbonus_product_temp.size(); i++) {

                if (BPbonus_product_temp.get(i).get("product_id").equalsIgnoreCase(pid) && BPbonus_product_temp.get(i).get("measurement_unit_id").equalsIgnoreCase(m_id) && BPbonus_product_temp.get(i).get("policy_id").equalsIgnoreCase(Policy_id)) {
                    Log.e("quantitytt" + pid, BPbonus_product_temp.get(i).get("quantity"));
                    return BPbonus_product_temp.get(i).get("quantity");
                }
            }
        } catch (NullPointerException e) {
            e.printStackTrace();
        }

        return "0";
    }

    private String getproducselected(String pid, String m_id, String Policy_id) {
        try {
            for (int i = 0; i < BPbonus_product_t.size(); i++) {

                if (BPbonus_product_t.get(i).get("product_id").equalsIgnoreCase(pid) && BPbonus_product_t.get(i).get("measurement_unit_id").equalsIgnoreCase(m_id) && BPbonus_product_t.get(i).get("policy_id").equalsIgnoreCase(Policy_id)) {
                    // Log.e("quantity"+pid,BPbonus_product.get(i).get("selected_s"));
                    return BPbonus_product_t.get(i).get("selected_s");
                }
            }
        } catch (NullPointerException e) {
            e.printStackTrace();
        }

        return "false";
    }

    private String getQty(String pid, String m_id, String Policy_id) {
        try {


            for (int i = 0; i < BPbonus_product_t.size(); i++) {

                if (BPbonus_product_t.get(i).get("product_id").equalsIgnoreCase(pid) && BPbonus_product_t.get(i).get("measurement_unit_id").equalsIgnoreCase(m_id) && BPbonus_product_t.get(i).get("policy_id").equalsIgnoreCase(Policy_id)) {
                    Log.e("qtytt555" + BPbonus_product_t.get(i).get("item"), BPbonus_product_t.get(i).get("quantity"));
                    return BPbonus_product_t.get(i).get("quantity");
                }
            }
        } catch (NullPointerException e) {
            e.printStackTrace();
        }

       /* for (int i = 0; i < BPbonus_product_temp.size(); i++) {

            if (BPbonus_product_temp.get(i).get("product_id").equalsIgnoreCase(pid) && BPbonus_product_temp.get(i).get("measurement_unit_id").equalsIgnoreCase(m_id) && BPbonus_product_temp.get(i).get("policy_id").equalsIgnoreCase(Policy_id)) {
                Log.e("qtytt666" + BPbonus_product_temp.get(i).get("item"), BPbonus_product_temp.get(i).get("quantity"));
                return BPbonus_product_temp.get(i).get("quantity");
            }
        }*/
        return "0.00";
    }

    private String getQty1(String pid, String m_id, String Policy_id) {
        try {


            for (int i = 0; i < BPbonus_product.size(); i++) {

                if (BPbonus_product.get(i).get("product_id").equalsIgnoreCase(pid) && BPbonus_product.get(i).get("measurement_unit_id").equalsIgnoreCase(m_id) && BPbonus_product.get(i).get("policy_id").equalsIgnoreCase(Policy_id)) {
                    Log.e("qtytt " + BPbonus_product.get(i).get("item"), BPbonus_product.get(i).get("quantity"));
                    return BPbonus_product.get(i).get("quantity");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return "0.00";
    }

    private String getMeasurementUnitName(String mesurement_unit_id) {
        Cursor c = db.rawQuery("select unit_name from unit where unit_id='" + mesurement_unit_id + "'");
        c.moveToFirst();
        if (c.getCount() > 0) {
            return c.getString(0);
        }
        return "Not specified";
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

                Cursor cursor1 = db.rawQuery("select qty_in_base from unit_details where product_id='" + product_id + "' and measurement_unit_id ='7'");

                cursor1.moveToFirst();

                if (cursor1.getCount() > 0 && cursor1 != null) {

                    quantityd = quantityd / cursor1.getDouble(0);
                }
                cursor1.close();
            } else {

                Cursor cursor1 = db.rawQuery("select qty_in_base from unit_details where product_id='" + product_id + "' and measurement_unit_id ='7'");

                cursor1.moveToFirst();

                if (cursor1.getCount() > 0 && cursor1 != null) {

                    quantityd = quantityd / cursor1.getDouble(0);
                    quantityd = Double.parseDouble(ParentActivity.SpecialroundTwoDecimals(quantityd + ""));
                    Log.e("quantityd/", quantityd + "");
                    cursor1.close();
                }
                cursor1.close();
            }

            cursor.close();

            Log.e("quantityd", quantityd + "");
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

            Cursor cursor = db.rawQuery("select qty_in_base from unit_details where product_id='" + product_id + "' and measurement_unit_id ='7'");

            cursor.moveToFirst();

            if (cursor.getCount() > 0 && cursor != null) {

                quantityd = quantityd * cursor.getDouble(0);
                cursor.close();
                Log.e("quantityd*", quantityd + "");
                Cursor cursor1 = db.rawQuery("select qty_in_base from unit_details where product_id='" + product_id + "' and measurement_unit_id ='" + measurement_unit_id + "'");

                cursor1.moveToFirst();

                if (cursor1.getCount() > 0 && cursor1 != null) {

                    quantityd = quantityd / cursor1.getDouble(0);
                    quantityd = Double.parseDouble(ParentActivity.SpecialroundTwoDecimals(quantityd + ""));
                    Log.e("quantityd/", quantityd + "");
                }
                cursor1.close();


            } else {
                Cursor cursor1 = db.rawQuery("select qty_in_base from unit_details where product_id='" + product_id + "' and measurement_unit_id ='7'");

                cursor1.moveToFirst();

                if (cursor1.getCount() > 0 && cursor1 != null) {

                    quantityd = quantityd * cursor1.getDouble(0);
                    quantityd = Double.parseDouble(ParentActivity.SpecialroundTwoDecimals(quantityd + ""));
                    Log.e("quantityd/", quantityd + "");
                }
                cursor1.close();
            }

            cursor.close();

            Log.e("quantityd", quantityd + " pn" + getProductName(product_id));
            return quantityd + "";

        }


    }

    private boolean chekVanstock(String product_id, Double qty, boolean b, String policy_id, String measurement_unit_id) {
        if (!b) {
            return true;
        }
        boolean isstockavilable = true;
        String stockQtyquey = "SELECT SUM(quantity) as quantity FROM  van_stocks WHERE product_id='" + product_id + "'";
        Log.e("STOCK_QUERY:", stockQtyquey);
        double stockQty = 0;
        Cursor cursor1 = db.rawQuery(stockQtyquey, "Bonus_product_Policy7");
        if (cursor1 != null) {
            if (cursor1.moveToFirst()) {
                Double stock = cursor1.getDouble(0);

                Log.e("stocke", stock + "");
                if (TempData.editMemo.equalsIgnoreCase("true")) {
                    stock = stock + getvanqtyafteredit(product_id);
                } else
                    stock = stock - Double.parseDouble(getPreference(product_id));
                Log.e("stocke1", stock + "  , " + Double.parseDouble(getPreference(product_id)));
                stock = Double.parseDouble(ConvertToAnyUnitFromDispencer(product_id, stock + "", measurement_unit_id));
                Log.e("stocke2", stock + "" + getPreference(product_id));
                if (TempData.editMemo.equalsIgnoreCase("true")) {
                    stock = stock + getmemoqty(product_id, policy_id);
                }
                Log.e("stocvsqty", stock + " " + qty);
                if (stock < qty)
                    isstockavilable = false;


            }
        } else {
            isstockavilable = false;
        }
        cursor1.close();
        Log.e("isstockavilable", getProductName(product_id) + " " + isstockavilable);
        return isstockavilable;
    }

    private Double getvanqtyafteredit(String product_id) {

        Cursor cursor = db.rawQuery("select quantity from memo_details where memo_no='" + SalesMemoNo + "' and product_id ='" + product_id + "' and is_bonus='0' and product_type='" + 0 + "'", "getmemoqty");
        cursor.moveToFirst();
        if (cursor != null && cursor.getCount() > 0) {

            return cursor.getDouble(0) - Double.parseDouble(getPreference(product_id));
        }
        return 0.00;
    }

    private double chekVanstock(String product_id) {
        double stockqty = 0.00;
        String stockQtyquey = "SELECT SUM(quantity) as quantity FROM  van_stocks WHERE product_id='" + product_id + "'";
        Log.e("STOCK_QUERY:", stockQtyquey);

        Cursor cursor1 = db.rawQuery(stockQtyquey, "Bonus_product_Policy7");
        if (cursor1 != null) {
            if (cursor1.moveToFirst()) {
                stockqty = cursor1.getDouble(0) - Double.parseDouble(getPreference(product_id));
                return stockqty;
            }
        } else {
            return stockqty;
        }
        return stockqty;
    }

    private double getmemoqty(String bonus_product_id, String policy_id) {

        Cursor cursor = db.rawQuery("select quantity from memo_details where memo_no='" + SalesMemoNo + "' and product_id ='" + bonus_product_id + "' and is_bonus='3' and policy_id='" + policy_id + "'", "getmemoqty");
        cursor.moveToFirst();
        if (cursor != null && cursor.getCount() > 0) {

            return cursor.getDouble(0);
        }
        return 0.00;
    }

    public ArrayList<HashMap<String, String>> parseFormula(String str) {

        String[] arrOfStr = str.split(" ");
        String set_relation = "";
        ArrayList<HashMap<String, String>> arrayList = new ArrayList<>();
        Log.e("formula_", str);

        String element = "";
        String relation = "";
        for (int a = 0; a < arrOfStr.length; a++) {
            if (arrOfStr[a].equals("(")) {
                continue;
            } else if (arrOfStr[a].equals(")")) {
                HashMap<String, String> map = new HashMap<>();
                if(relation.length()==0)
                {
                    relation="AND";
                }
                map.put("element", element);
                map.put("relation", relation);
                arrayList.add(map);
                if (a + 1 < arrOfStr.length) {
                    set_relation = arrOfStr[a + 1];
                    a++;
                }
                element = "";
                relation = "";
                continue;
            } else {
                if (arrOfStr[a].matches("-?\\d+(\\.\\d+)?")) {
                    if (element.equals("")) {

                        element += arrOfStr[a];
                        continue;

                    } else {
                        element += "," + arrOfStr[a];
                        continue;
                    }
                } else {
                    relation = arrOfStr[a];
                    // Log.e("formula_", relation);

                    continue;
                }
            }

        }
        if (!element.equals("") && relation.equals("")) {
            relation="AND";
        }
        if (!element.equals("") && !relation.equals("")) {
            HashMap<String, String> map = new HashMap<>();
            map.put("element", element);
            map.put("relation", relation);
            arrayList.add(map);
        }

        TempData.SetRelation = set_relation;
        Log.e("formula_", TempData.SetRelation);

        Log.i(TAG, "formula_: " + new Gson().toJson(arrayList));


        return arrayList;
    }

    private String getInBPqty(String bonus_product_id, String policy_id) {

        double qty = 0.00;
        for (int i = 0; i < BPbonus_product.size(); i++) {
            if (!BPbonus_product.get(i).get("policy_id").equalsIgnoreCase(policy_id) && BPbonus_product.get(i).get("product_id").equalsIgnoreCase(bonus_product_id)) {
                qty = qty + Double.parseDouble(BPbonus_product.get(i).get("quantity"));
            }
        }

        Log.e("getInBPqty", qty + "");

        return qty + "";
    }

    private String ConvertDisToBonusMeasurement(String product_id, String quantity, String measurement_unit_id) {
        if (measurement_unit_id == null || measurement_unit_id.equalsIgnoreCase("null")) {
            return quantity;
        }

        Double quantityd = Double.parseDouble(quantity);
        Double measurement_unit_idd = Double.parseDouble(measurement_unit_id);


        Cursor cursor = db.rawQuery("select \n" +
                "\tROUND(((case when ud.qty_in_base is null then 1 else ud.qty_in_base end)*" + quantityd + "),0)\n" +
                "from \n" +
                "products p\n" +
                "left join unit_details ud on ud.product_id=p.product_id and ud.measurement_unit_id=p.sale_unit_id\n" +
                "where \n" +
                "\tp.product_id=" + product_id + "\n" +
                "limit 1");

        cursor.moveToFirst();

        if (cursor.getCount() > 0 && cursor != null) {

            quantityd = cursor.getDouble(0);
            cursor.close();
            Log.e("quantityd*", quantityd + "");
            Cursor cursor1 = db.rawQuery("select \n" +
                    "\tprintf('%.2f'," + quantityd + "/(case when ud.qty_in_base is null then 1 else ud.qty_in_base end))\n" +
                    "from \n" +
                    "products p\n" +
                    "left join unit_details ud on ud.product_id=p.product_id and ud.measurement_unit_id=" + measurement_unit_id + "\n" +
                    "where \n" +
                    "\tp.product_id==" + product_id + "\n" +
                    "limit 1");

            cursor1.moveToFirst();

            if (cursor1.getCount() > 0 && cursor1 != null) {

                quantityd = cursor1.getDouble(0);
                quantityd = Double.parseDouble(ParentActivity.SpecialroundTwoDecimals(quantityd + ""));
                Log.e("quantityd/", quantityd + "");
            }

            cursor1.close();

        }
        return quantityd + "";

    }

    public void savePreference(String key, String value) {

        SharedPreferences sharedPreferences = PreferenceManager.getDefaultSharedPreferences(this);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString(key, value);
        editor.commit();
    }

    public String getPreference(String key) {
        String value = "";
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(this);
        value = prefs.getString(key, "0");

        return value;

    }

    private boolean checkEligiblity(String salesMemoNo) {
        boolean flag = true;

        Cursor cursor = db.rawQuery("select product_id,quantity, Unit_id from memo_details where memo_no='" + salesMemoNo + "' and product_type='0'");
        cursor.moveToFirst();
        if (cursor != null && cursor.getCount() > 0) {

            do {

                if (cursor.getDouble(1) != Double.parseDouble(getPreference(cursor.getString(0)))) {

                    return false;
                }

            } while (cursor.moveToNext());

        }
        cursor.close();

        Cursor cursor1 = db.rawQuery("select count(_id) from memo_details where memo_no='" + salesMemoNo + "' and product_type='0'");
        Cursor cursor2 = db.rawQuery("select count(_id) from product_boolean_table where outlet_id='" + TempData.OutletID + "' and boolean='true'", "cursor2");
        cursor2.moveToFirst();
        cursor1.moveToFirst();
        if (cursor1 != null && cursor2 != null) {
            Log.e("check123", cursor2.getInt(0) + " " + cursor1.getInt(0));
            if (cursor2.getInt(0) != cursor1.getInt(0)) {
                return false;
            }
        }

        return flag;

    }

    private String getDiscountText(String s, String discount) {
        String line = "";
        String productsquery = "SELECT product_id,product_name FROM  products WHERE product_id='" + s + "' limit 1";
        Log.e("STOCK_QUERY:", productsquery + " " + discount);
        Cursor cursor = db.rawQuery(productsquery, "Bonus_product_Policy8");
        cursor.moveToFirst();
        if (cursor != null && cursor.getCount() > 0) {

            line = cursor.getString(1) + "(" + discount + "),";
        }
        cursor.close();
        return line;
    }
}