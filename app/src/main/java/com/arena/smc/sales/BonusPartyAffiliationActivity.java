package com.arena.smc.sales;

import android.content.Intent;
import android.database.Cursor;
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
import android.widget.SimpleCursorAdapter;
import android.widget.Spinner;
import android.widget.TextView;

import com.arena.smc.adaper.BonusPartyAffiliationAdaper;
import com.arena.smc.adaper.MarketReturnProductAdaper;
import com.arena.smc.util.ParentActivity;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class BonusPartyAffiliationActivity extends ParentActivity implements OnClickListener {

    Button NextButton;
    private Button btnBack, btnHome;
    TextView HeaderTitleTv, CodeNoTv;

    ListView ProductListView;
    SimpleCursorAdapter adapter;
    String date = "";

    Spinner ThanaSp, MarketSp, OutletCategorySp, BonusSp;

    ArrayList<String> ThanaID = new ArrayList<String>();
    ArrayList<String> ThanaName = new ArrayList<String>();
    String _ThanaID;

    ArrayList<String> MarketID = new ArrayList<String>();
    ArrayList<String> MarketName = new ArrayList<String>();
    String _MarketID;

    ArrayList<String> BonusID = new ArrayList<String>();
    ArrayList<String> BonusName = new ArrayList<String>();
    String _BonusIDD;

    Spinner ProductCategorySp, ProductNameSp;
    MarketReturnProductAdaper dataAdapter = null;

    ArrayList<HashMap<String, String>> ItemListFromDB = new ArrayList<HashMap<String, String>>();
    BonusPartyAffiliationAdaper Adapter;
    DatabaseHandler db;
    String ActivityName;
    ListView listView;
    TextView productName;
    TextView thanatxt, markettxt;
    String type = "0";
    String outletId = "";

    @SuppressWarnings("deprecation")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setContentView(R.layout.bonus_party_affiliation);

        db = new DatabaseHandler(this);

        Bundle extras = getIntent().getExtras();
        if (extras != null) {
            ActivityName = extras.getString("Name");
            outletId = extras.getString("FiscalYearID");
        }

        listView = (ListView) findViewById(R.id.ProductListView);
        productName = (TextView) findViewById(R.id.ProductName);

        ThanaSp = (Spinner) findViewById(R.id.ThanaSp);
        MarketSp = (Spinner) findViewById(R.id.MarketSp);
        BonusSp = (Spinner) findViewById(R.id.BonusTypeSp);

        thanatxt = (TextView) findViewById(R.id.ThanaTv);
        markettxt = (TextView) findViewById(R.id.MarketTv);

        if (ActivityName.equalsIgnoreCase("OutletAccountActivity")) {

            Log.e("outletidvalue", outletId);
            Cursor c;
            c = db.rawQuery("SELECT bonus_party_type from outlets where outlet_id='" + outletId + "'");
            String query = "SELECT bonus_party_type from outlets where outlet_id='" + outletId + "'";
            Log.e("query200", query);
            if (c != null) {
                if (c.moveToFirst()) {
                    do {
                        type = c.getString(c.getColumnIndex("bonus_party_type"));
                        Log.e("typevalue", type);
                    } while (c.moveToNext());
                }
            }

            if (type.equalsIgnoreCase("1")) {
                List<String> list = new ArrayList<String>();
                list.add("Retailer");
                list.add("Regular");
                ArrayAdapter<String> adapter = new ArrayAdapter<String>(this, android.R.layout.simple_spinner_dropdown_item, list);
                adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                BonusSp.setAdapter(adapter);
            } else if (type.equalsIgnoreCase("2")) {
                List<String> list = new ArrayList<String>();
                list.add("Regular");
                list.add("Retailer");
                ArrayAdapter<String> adapter = new ArrayAdapter<String>(this, android.R.layout.simple_spinner_dropdown_item, list);
                adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                BonusSp.setAdapter(adapter);
            } else {
                List<String> list = new ArrayList<String>();
                list.add("Select Bonus");
                list.add("Retailer");
                list.add("Regular");
                ArrayAdapter<String> adapter = new ArrayAdapter<String>(this, android.R.layout.simple_spinner_dropdown_item, list);
                adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                BonusSp.setAdapter(adapter);
            }

            listView.setVisibility(View.INVISIBLE);
            productName.setVisibility(View.INVISIBLE);
            ThanaSp.setVisibility(View.INVISIBLE);
            MarketSp.setVisibility(View.INVISIBLE);

            thanatxt.setVisibility(View.INVISIBLE);
            markettxt.setVisibility(View.INVISIBLE);
        } else {
            BonusName.add("Select Bonus");
            BonusName.add("Retailer");
            BonusName.add("Regular");
            ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(BonusPartyAffiliationActivity.this, R.layout.spinner_text, BonusName);
            dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            BonusSp.setAdapter(dataAdapter);
        }

        TextView txtUser = (TextView) findViewById(R.id.txtUser);
        txtUser.setText(getPreference("UserName"));

        HeaderTitleTv = (TextView) findViewById(R.id.txtTitleName);
        CodeNoTv = (TextView) findViewById(R.id.txtSOCode);
        HeaderTitleTv.setText("Bonus Party Affiliation");
        CodeNoTv.setText(getPreference("SO"));

        initiateButtons(btnBack, R.id.btn_back);
        initiateButtons(btnHome, R.id.btn_home);


        DisplayMetrics dm = new DisplayMetrics();
        getWindowManager().getDefaultDisplay().getMetrics(dm);
        int width = dm.widthPixels / 22;


        LinearLayout layout = (LinearLayout) findViewById(R.id.layoutBg);
        LayoutParams params = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT);
        params.setMargins(width, 0, width, 0);
        layout.setLayoutParams(params);


        ThanaParse();
        ThanaSp.setOnItemSelectedListener(new OnItemSelectedListener() {

            @Override
            public void onItemSelected(AdapterView<?> arg0, View arg1,
                                       int arg2, long arg3) {
                MarketParse(ThanaID.get(arg2));

            }

            @Override
            public void onNothingSelected(AdapterView<?> arg0) {
                // TODO Auto-generated method stub

            }
        });

        MarketSp.setOnItemSelectedListener(new OnItemSelectedListener() {

            @Override
            public void onItemSelected(AdapterView<?> arg0, View arg1,
                                       int arg2, long arg3) {
                _MarketID = MarketID.get(arg2);
                OutletsParse(_MarketID);

				/*if(BonusSp.getSelectedItem().toString().equalsIgnoreCase("Retailer"))
				{
					OutletsParseForRetailer(_MarketID);
				}
				else if(BonusSp.getSelectedItem().toString().equalsIgnoreCase("Regular"))
				{
					OutletsParseForRegular(_MarketID);
				}*/
            }

            @Override
            public void onNothingSelected(AdapterView<?> arg0) {
                // TODO Auto-generated method stub
            }
        });
//			BonusName.add("Select Bonus");
//		    BonusName.add("Retailer");
//			BonusName.add("Regular");
//			ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(BonusPartyAffiliationActivity.this,R.layout.spinner_text, BonusName);
//			dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
//			BonusSp.setAdapter(dataAdapter);

        BonusSp.setOnItemSelectedListener(new OnItemSelectedListener() {

            @Override
            public void onItemSelected(AdapterView<?> arg0, View arg1,
                                       int arg2, long arg3) {
                // TODO Auto-generated method stub
                if (BonusSp.getSelectedItem().toString().equalsIgnoreCase("Retailer")) {
                    OutletsParseForRetailer(MarketID.get(MarketSp.getSelectedItemPosition()));
                } else if (BonusSp.getSelectedItem().toString().equalsIgnoreCase("Regular")) {
                    OutletsParseForRegular(MarketID.get(MarketSp.getSelectedItemPosition()));
                } else if (BonusSp.getSelectedItem().toString().equalsIgnoreCase("Select Bonus")) {
                    OutletsParse(MarketID.get(MarketSp.getSelectedItemPosition()));
                }

            }

            @Override
            public void onNothingSelected(AdapterView<?> arg0) {

            }
        });

    }

    private void OutletsParseForRetailer(String market_id) {
        ItemListFromDB.clear();
        Cursor c;
        if (market_id.equalsIgnoreCase("0"))
            c = db.rawQuery("SELECT * FROM outlets WHERE bonus_party_type!='2' and isDeactivated='0' ORDER BY outlet_name COLLATE NOCASE ASC");
        else
            c = db.rawQuery("SELECT * FROM outlets WHERE market_id='" + market_id + "' and bonus_party_type!='2' and isDeactivated='0' ORDER BY outlet_name COLLATE NOCASE ASC");

        if (c != null) {
            if (c.moveToFirst()) {
                do {
                    HashMap<String, String> map = new HashMap<String, String>();
                    map.put("outlet_id", c.getString(c.getColumnIndex("outlet_id")));
                    map.put("outlet_name", c.getString(c.getColumnIndex("outlet_name")));

                    String bonus_party_type = c.getString(c.getColumnIndex("bonus_party_type"));

                    if (!bonus_party_type.equalsIgnoreCase("0")) {
                        Log.e("bonus_party_type:", bonus_party_type);
                        map.put("checked", bonus_party_type);

                    } else
                        map.put("checked", "");

                    ItemListFromDB.add(map);
                } while (c.moveToNext());
            }

            Adapter = new BonusPartyAffiliationAdaper(this, ItemListFromDB, getPreference("SO"), getPreference("FiscalYearID"), ActivityName);

            // Assign adapter to ListView
            listView.setAdapter(Adapter);
        }


    }

    private void OutletsParseForRegular(String market_id) {
        ItemListFromDB.clear();
        Cursor c;
        if (market_id.equalsIgnoreCase("0"))
            c = db.rawQuery("SELECT * FROM outlets WHERE bonus_party_type!='1' and isDeactivated!='1' ORDER BY outlet_name COLLATE NOCASE ASC");
        else
            c = db.rawQuery("SELECT * FROM outlets WHERE market_id='" + market_id + "' and bonus_party_type!='1' and isDeactivated!='1' ORDER BY outlet_name COLLATE NOCASE ASC");

        if (c != null) {
            if (c.moveToFirst()) {
                do {
                    HashMap<String, String> map = new HashMap<String, String>();
                    map.put("outlet_id", c.getString(c.getColumnIndex("outlet_id")));
                    map.put("outlet_name", c.getString(c.getColumnIndex("outlet_name")));

                    String bonus_party_type = c.getString(c.getColumnIndex("bonus_party_type"));

                    if (!bonus_party_type.equalsIgnoreCase("0")) {
                        Log.e("bonus_party_type:", bonus_party_type);
                        map.put("checked", bonus_party_type);


                    } else
                        map.put("checked", "");


                    ItemListFromDB.add(map);
                } while (c.moveToNext());
            }

            Adapter = new BonusPartyAffiliationAdaper(this, ItemListFromDB, getPreference("SO"), getPreference("FiscalYearID"), ActivityName);
            // Assign adapter to ListView
            listView.setAdapter(Adapter);
        }


    }

    private void OutletsParse(String market_id) {
        ItemListFromDB.clear();
        Cursor c;
        if (market_id.equalsIgnoreCase("0"))
            c = db.rawQuery("SELECT * FROM outlets WHERE isDeactivated!='1' ORDER BY outlet_name COLLATE NOCASE ASC");
        else
            c = db.rawQuery("SELECT * FROM outlets WHERE market_id='" + market_id + "' and isDeactivated!='1' ORDER BY outlet_name COLLATE NOCASE ASC");

        if (c != null) {
            if (c.moveToFirst()) {
                do {
                    HashMap<String, String> map = new HashMap<String, String>();
                    map.put("outlet_id", c.getString(c.getColumnIndex("outlet_id")));
                    map.put("outlet_name", c.getString(c.getColumnIndex("outlet_name")));

                    String bonus_party_type = c.getString(c.getColumnIndex("bonus_party_type"));

                    if (!bonus_party_type.equalsIgnoreCase("0")) {
                        Log.e("bonus_party_type:", bonus_party_type);
                        map.put("checked", bonus_party_type);


                    } else
                        map.put("checked", "");

                    ItemListFromDB.add(map);
                } while (c.moveToNext());
            }

            Adapter = new BonusPartyAffiliationAdaper(this, ItemListFromDB, getPreference("SO"), getPreference("FiscalYearID"), ActivityName);
            // Assign adapter to ListView
            listView.setAdapter(Adapter);
        }


    }

    private void ThanaParse() {
        ThanaID.clear();
        ThanaName.clear();
        ThanaID.add("0");
        ThanaName.add("All");
        Cursor c = db.rawQuery("SELECT * FROM thana ORDER BY thana_name COLLATE NOCASE ASC");
        if (c != null) {
            if (c.moveToFirst()) {
                do {

                    String Thana_Id = c.getString(c.getColumnIndex("thana_id"));
                    String Thana_Name = c.getString(c.getColumnIndex("thana_name"));

                    ThanaID.add(Thana_Id);
                    ThanaName.add(Thana_Name);

                } while (c.moveToNext());
            }

            ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(BonusPartyAffiliationActivity.this, R.layout.spinner_text, ThanaName);
            dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            ThanaSp.setAdapter(dataAdapter);

        }

    }

    private void MarketParse(String Thana_ID) {
        MarketID.clear();
        MarketName.clear();
        MarketID.add("0");
        MarketName.add("All");
        Cursor c;
        if (Thana_ID.equalsIgnoreCase("0"))
            c = db.rawQuery("SELECT * FROM markets where isDeactivated!='1'ORDER BY market_name COLLATE NOCASE ASC");
        else
            c = db.rawQuery("SELECT * FROM markets where thana_id=" + "'" + Thana_ID + "' and isDeactivated!='1' ORDER BY market_name COLLATE NOCASE ASC");


        if (c != null) {
            if (c.moveToFirst()) {
                do {

                    String Market_Id = c.getString(c.getColumnIndex("market_id"));
                    String Market_Name = c.getString(c.getColumnIndex("market_name"));

                    MarketID.add(Market_Id);
                    MarketName.add(Market_Name);

                } while (c.moveToNext());
            }

            ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(BonusPartyAffiliationActivity.this, R.layout.spinner_text, MarketName);
            dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            MarketSp.setAdapter(dataAdapter);
        }

    }


    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        // TODO Auto-generated method stub
        if (keyCode == KeyEvent.KEYCODE_BACK) {
            if (ActivityName.equalsIgnoreCase("OutletAccountActivity")) {
                Intent idd = new Intent(BonusPartyAffiliationActivity.this, OutletAccountActivity.class);
                startActivity(idd);
                finish();
            }
            if (ActivityName.equalsIgnoreCase("SO_AccountActivity")) {
                Intent idd = new Intent(BonusPartyAffiliationActivity.this, SO_AccountActivity.class);
                startActivity(idd);
                finish();
            }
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
            if (ActivityName.equalsIgnoreCase("OutletAccountActivity")) {
                Intent idd = new Intent(BonusPartyAffiliationActivity.this, OutletAccountActivity.class);
                startActivity(idd);
                finish();
            }
            if (ActivityName.equalsIgnoreCase("SO_AccountActivity")) {
                Intent idd = new Intent(BonusPartyAffiliationActivity.this, SO_AccountActivity.class);
                startActivity(idd);
                finish();
            }

        } else if (v.getId() == R.id.btn_home) {
            Intent intent = new Intent(BonusPartyAffiliationActivity.this, MainActivity.class);
            startActivity(intent);
            finish();
        }

    }


}
