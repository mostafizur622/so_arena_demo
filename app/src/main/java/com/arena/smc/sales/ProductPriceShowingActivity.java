package com.arena.smc.sales;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.view.Window;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.SimpleCursorAdapter;
import android.widget.Spinner;
import android.widget.TextView;

import com.arena.smc.adaper.AdapterForProductPriceShowing;
import com.arena.smc.adaper.MarketReturnProductAdaper;
import com.arena.smc.util.ParentActivity;

import java.util.ArrayList;
import java.util.HashMap;

/**
 * Created by User on 11/29/2017.
 */

public class ProductPriceShowingActivity extends ParentActivity implements View.OnClickListener {
    TextView DateTv;
    private Button btnBack, btnHome;
    TextView HeaderTitleTv, CodeNoTv;

    ListView listViewMiniStore;
    SimpleCursorAdapter adapter;
    String  date="";



    Spinner ProductCategorySp,ProductNameSp;
    MarketReturnProductAdaper dataAdapter = null;
    DatabaseHandler db;
    Spinner spOutlets;

    ArrayList<HashMap<String,String>> itemListDB=new ArrayList<HashMap<String,String>>();
    ArrayList<HashMap<String,String>> innerItemListDB=new ArrayList<HashMap<String,String>>();


    @SuppressWarnings("deprecation")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setContentView(R.layout.product_price_show);
        db=new DatabaseHandler(getApplicationContext());
        listViewMiniStore = (ListView)findViewById(R.id.list);

        TextView txtUser=(TextView)findViewById(R.id.txtUser);
        txtUser.setText(getPreference("UserName"));





        HeaderTitleTv = (TextView)findViewById(R.id.txtTitleName);
        CodeNoTv = (TextView)findViewById(R.id.txtSOCode);
        HeaderTitleTv.setText("Price List");
        CodeNoTv.setText(getPreference("SO"));

        initiateButtons(btnBack, R.id.btn_back);
        initiateButtons(btnHome, R.id.btn_home);


        DisplayMetrics dm = new DisplayMetrics();
        getWindowManager().getDefaultDisplay().getMetrics(dm);
        int width=dm.widthPixels/22;


       LinearLayout layout = (LinearLayout)findViewById(R.id.layoutBg);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.MATCH_PARENT);
        params.setMargins(width, 0, width, 0);
        layout.setLayoutParams(params);



//        Cursor c2 = db.rawQuery("SELECT PC.product_id, P.product_name FROM products P LEFT JOIN  product_combinations PC ON P.product_id = PC.product_id group by P.product_id");
        Cursor c2 = db.rawQuery("SELECT product_id, product_name FROM products group by product_id");
        if (c2 != null) {
            if (c2.moveToFirst()) {
                do {
                    String product_name = c2.getString(1);

                    Cursor c1 = db.rawQuery("SELECT PC.product_id FROM product_combinations PC where PC.product_id='"+c2.getString(0)+"' group by product_id");
                    if (c1 != null) {
                        if (c1.moveToFirst()) {
                            do {
                                String Product_Id = c1.getString(0);

                                HashMap<String,String> map=new HashMap<String,String>();
                                map.put("product_id", Product_Id);
                                map.put("product_name", product_name);
                                innerItemListDB.add(map);
                            }while (c1.moveToNext());
                        }
                    }

                } while (c2.moveToNext());
            }
        }

        Log.e("innerItemListDB------","innerItemListDB: "+innerItemListDB.toString());
        Log.e("innerItemListDB------","reOrder(innerItemListDB): "+reOrderDailyReport(innerItemListDB).toString());
        ListView list = (ListView)findViewById(R.id.list);
        AdapterForProductPriceShowing adpater=new AdapterForProductPriceShowing(getApplicationContext(), reOrderDailyReport(innerItemListDB));
        list.setAdapter(adpater);
    }


    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        // TODO Auto-generated method stub
        if(keyCode==KeyEvent.KEYCODE_BACK)
        {
            Intent idd = new Intent(ProductPriceShowingActivity.this, SO_AccountEditAllActivity.class);
            startActivity(idd);
            finish();
            return true;
        }
        return super.onKeyDown(keyCode, event);

    }

    public void initiateButtons(Button btn, int id)
    {
        btn = (Button) findViewById(id);
        btn.setOnClickListener((View.OnClickListener) this);
    }

    @Override
    public void onClick(View v) {
        // TODO Auto-generated method stub

        if(v.getId()==R.id.btn_back)
        {

            Intent idd = new Intent(ProductPriceShowingActivity.this, SO_AccountEditAllActivity.class);
            startActivity(idd);
            finish();
        }

        else if(v.getId()==R.id.btn_home){
            Intent intent = new Intent(ProductPriceShowingActivity.this, MainActivity.class);
            startActivity(intent);
            finish();
        }

    }


}
