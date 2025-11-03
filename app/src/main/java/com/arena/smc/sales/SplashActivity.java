package com.arena.smc.sales;

import static com.arena.smc.util.TempData.discountmap;

import android.content.Intent;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.Window;

import com.arena.smc.util.ParentActivity;
import com.google.android.gms.ads.identifier.AdvertisingIdClient;
import com.google.android.gms.common.GooglePlayServicesNotAvailableException;
import com.google.android.gms.common.GooglePlayServicesRepairableException;

import java.io.IOException;

public class SplashActivity extends ParentActivity {

    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setContentView(R.layout.splash);
        new advertizingId().execute();
       //savePreference("get_url", "http://202.126.123.157/smc_test/api_data195_retrives/");// virtual_product -----
     savePreference("get_url", "http://202.126.123.157/arena_sales_demo/api_data200_retrives/");// virtual_product -----
        // savePreference("get_url", "http://182.160.103.236:8079/api_data999_retrives/");// virtual_product -----
      // savePreference("get_url", "http://182.160.103.236:8079/api_data195_Retrives/");// virtual_product -----
       //savePreference("get_url", "http://182.160.103.236:8079/api_data203_retrives/");// virtual_product -----
     //  savePreference("get_url", "http://182.160.103.236:8079/api_data_modify_v1_retrives/");// virtual_product -----



        Handler handler = new Handler();


        Log.e("version", Build.VERSION.SDK_INT+"");
        handler.postDelayed(() -> {
            Log.e("HHHHHHHHHHHHHHHHHHHHH", "HHHHHHHH  getPreference(SO)  HHHHHHHHHHH" + getPreference("SO"));
            finish();
            Intent intent = new Intent(SplashActivity.this, LoginActivity.class);
            startActivity(intent);
        }, 2000);


       // Double vatvalues = 0.00;

   //        vatvalues+=calculateVat(15.0,92.58);

       // Log.e("Vat",vatvalues.toString());
    }

    public class advertizingId extends AsyncTask<Void, Void, Void> {

        @Override
        protected Void doInBackground(Void... voids) {
            AdvertisingIdClient.Info idInfo = null;

            try {
                idInfo = AdvertisingIdClient.getAdvertisingIdInfo(SplashActivity.this);
            } catch (IOException e) {
                e.printStackTrace();
            } catch (GooglePlayServicesNotAvailableException e) {
                e.printStackTrace();
            } catch (GooglePlayServicesRepairableException e) {
                e.printStackTrace();
            }

            String advertId = null;
            try {
                advertId = idInfo.getId();
                Log.e("advertId", advertId);
               // savePreference("mac", "cba37a35-5410-4e2e-9aa1-75db1626f9b2");
                savePreference("mac", advertId);
            } catch (NullPointerException e) {
                e.printStackTrace();
                Log.e("advertId", e.getMessage());
            }

            return null;
        }
    }

    private Double calculateVat(Double vatvalues,Double product_price) {

        vatvalues = vatvalues + 100;
        Double vatprice = product_price - product_price * 100 / vatvalues;
        Log.e("product_pricea",vatprice+" "+product_price+" "+vatvalues);
        return vatprice;
    }
}
