package com.arena.smc.sales;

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
        //savePreference("get_url", "test");
             // savePreference("get_url", "http://202.126.123.157/smc_test/api_data176_Retrives/");//  15 Nov, 21  smc arena test url -----
        //savePreference("get_url", "http://202.126.123.157/smc_test/api_data177_Retrives/");// virtual_product -----
      //  savePreference("get_url", "http://202.126.123.157/smc_test/api_data178_Retrives/");// virtual_product -----
           // savePreference("get_url", "http://182.160.103.236:8079/api_data177_Retrives/");// virtual_product -----
            savePreference("get_url", "http://182.160.103.236:8079/api_data178_Retrives/");// virtual_product -----
            //    savePreference("get_url", "http://52.148.73.105/api_data176_retrives/"); //   smc arena live server url 27th January -2022
              //  savePreference("get_url", "http://182.160.103.236:8079/api_data176_retrives/"); //   smc arena live server url 27th January -2022
                // savePreference("get_url", "http://172.16.101.10:8079/api_data176_retrives/"); //   smc arena live server url 27th January -2022

        Handler handler = new Handler();


        Log.e("version", Build.VERSION.SDK_INT+"");
        handler.postDelayed(() -> {
            Log.e("HHHHHHHHHHHHHHHHHHHHH", "HHHHHHHH  getPreference(SO)  HHHHHHHHHHH" + getPreference("SO"));
            finish();
            Intent intent = new Intent(SplashActivity.this, LoginActivity.class);
            startActivity(intent);
        }, 2000);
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
                savePreference("mac", advertId);
            } catch (NullPointerException e) {
                e.printStackTrace();
                Log.e("advertId", e.getMessage());
            }

            return null;
        }
    }
}
