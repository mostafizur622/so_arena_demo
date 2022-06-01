package com.arena.smc.sales;

import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.KeyEvent;
import android.view.Window;
import android.widget.Button;
import android.widget.ListView;

import androidx.annotation.RequiresApi;

import com.arena.smc.adaper.AdapterForBonusPolicySet;
import com.arena.smc.util.ParentActivity;
import com.google.gson.Gson;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Set;

import static android.content.ContentValues.TAG;
import static com.arena.smc.adaper.SalesOrderDetailsAdaper1.bonus_policylistener;
import static com.arena.smc.util.TempData.BPbonus_product;
import static com.arena.smc.util.TempData.BPbonus_product_t;
import static com.arena.smc.util.TempData.policyArrayList;

public class BonusPolicySet extends ParentActivity {
    Button NextButton, CancelButton;
    AdapterForBonusPolicySet dataAdapter;
    DatabaseHandler db;

    @RequiresApi(api = Build.VERSION_CODES.LOLLIPOP)
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setContentView(R.layout.bonus_show_dialog);
        db = new DatabaseHandler(this);

        NextButton = (Button) findViewById(R.id.NextButton);
        CancelButton = (Button) findViewById(R.id.CancelButton);
        Log.e("befoeremove", "before");

        CancelButton.setOnClickListener(view -> {
            bonus_policylistener.setBonus_type(2);
           finishAndRemoveTask(); // Before- finish();

        });

        dataAdapter = new AdapterForBonusPolicySet(BonusPolicySet.this, policyArrayList);
        ListView listView = (ListView) findViewById(R.id.ProductListView);
        listView.setAdapter(dataAdapter);
    }
    @Override
    public void onBackPressed() {
        return;
    }
    private boolean checkpolicy_type(String policy_id) {

        for (int pt = 0; pt < policyArrayList.size(); pt++) {

            if (policy_id.equals(policyArrayList.get(pt).get("policy_id"))) {
                if (policyArrayList.get(pt).get("option_id").equalsIgnoreCase("0")) {
                    return true;
                }
            }
        }

        return false;
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        // TODO Auto-generated method stub
        if (keyCode == KeyEvent.KEYCODE_BACK) {
            finish();
            return true;
        }
        return super.onKeyDown(keyCode, event);
    }

    @Override
    protected void onResume() {
        super.onResume();
    }
}
