package com.arena.smc.sales;

import java.util.ArrayList;
import java.util.HashMap;


import com.arena.smc.adaper.AdapterForBonusShow;
import com.arena.smc.util.ParentActivity;
import com.arena.smc.util.Product;
import com.arena.smc.util.TempData;

import android.os.Bundle;
import android.preference.PreferenceManager;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.SharedPreferences.Editor;
import android.database.Cursor;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.AdapterView;
import android.widget.AdapterView.OnItemClickListener;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.AdapterView.OnItemSelectedListener;
import android.widget.LinearLayout.LayoutParams;
import android.widget.TextView;
import android.widget.Toast;

public class BonusShowListActivity extends ParentActivity implements OnClickListener{

    Button NextButton, CancelButton;
    AdapterForBonusShow dataAdapter;
    ArrayList<HashMap<String, String>> BonusItemList = new ArrayList<HashMap<String, String>>();

    public String _ChallanID="";
    DatabaseHandler db;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setContentView(R.layout.bonus_show_dialog);

        db=new DatabaseHandler(this);

        NextButton = (Button)findViewById(R.id.NextButton);
        CancelButton = (Button)findViewById(R.id.CancelButton);

        CancelButton.setOnClickListener(view -> finish());

        Log.e("+TotalBonusProductList","TotalBonusProductList"+TempData.TotalBonusProductList);

        if (TempData.editMemo.equalsIgnoreCase("false")) {
            for(int j=0;j<TempData.BPbonus_product_t.size();j++)
            {
                HashMap<String, String> mapContent = new HashMap<String, String>();
                mapContent = TempData.BPbonus_product_t.get(j);
                String bonus_name = mapContent.get("item");
                String quantity = mapContent.get("quantity");

                Log.e("+++++","bonus_name"+bonus_name);

                HashMap<String, String> map = new HashMap<String, String>();
                map.put("bonus_name",bonus_name);
                map.put("quantity",quantity);

                BonusItemList.add(map);
            }
        }

       /* else {
            for(int j=0;j<TempData.TotalBonusProductList.size();j++)
            {
                HashMap<String, String> mapContent = new HashMap<String, String>();
                mapContent = TempData.TotalBonusProductList.get(j);
                String bonus_name = mapContent.get("product_name");
                String quantity = mapContent.get("quantity");

                Log.e("+++++","bonus_name"+bonus_name);

                HashMap<String, String> map = new HashMap<String, String>();
                map.put("bonus_name",bonus_name);
                map.put("quantity",quantity);

                BonusItemList.add(map);
            }
        }*/

        else {
        for(int i=0;i<TempData.BonusShowList.size();i++)
        {
            HashMap<String, String> mapContent = new HashMap<String, String>();
            mapContent = TempData.BonusShowList.get(i);
            String bonus_name = mapContent.get("bonus_name");
            String quantity = mapContent.get("quantity");

            Log.e("+++++","bonus_name"+bonus_name);

            HashMap<String, String> map = new HashMap<String, String>();
            map.put("bonus_name",bonus_name);
            map.put("quantity",quantity);

            BonusItemList.add(map);
        }
        }

        Log.e("++BonusItemList+++","BonusItemList"+TempData.BonusShowList.toString());


        Log.e("++BonusItemList+++","BonusItemList"+BonusItemList.toString());
        dataAdapter = new AdapterForBonusShow(BonusShowListActivity.this, BonusItemList);
        ListView listView = (ListView) findViewById(R.id.ProductListView);
        listView.setAdapter(dataAdapter);

    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        // TODO Auto-generated method stub
        if(keyCode==KeyEvent.KEYCODE_BACK)
        {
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

    }
}
