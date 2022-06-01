package com.arena.smc.sales;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;

import com.arena.smc.util.ParentActivity;

import java.util.ArrayList;

public class Coustom_Url extends ParentActivity {
    Spinner urlSp;
    ArrayList<String> urls =new ArrayList<String>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_coustom__url);
        urlSp = (Spinner) findViewById(R.id.urlSp);
        Log.e("UrL",getPreference("get_url")+"fdkjdksj");

        urls.add("http://182.160.103.236:8079/api_data166_retrives/");
        urls.add("http://192.168.10.106/smc_sales/api_data168_retrives/");
        urls.add("http://202.126.123.157/smc_sales/api_data168_retrives/");

        ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(this,R.layout.spinner_text, urls);
        dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        urlSp.setAdapter(dataAdapter);

        if(getPreference("get_url").equalsIgnoreCase("http://182.160.103.236:8079/api_data168_retrives/")){
            urlSp.setSelection(0);
        }else if(getPreference("get_url").equalsIgnoreCase("http://192.168.10.106/smc_sales/api_data168_retrives/")){
            urlSp.setSelection(1);
        }else if (getPreference("get_url").equalsIgnoreCase("http://202.126.123.157/smc_sales/api_data168_retrives/")){
            urlSp.setSelection(2);
        }

        urlSp.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                savePreference("get_url",urls.get(position));
                Log.e("UrL",getPreference("get_url")+position+" edf");
                Log.e("position",position+"");
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });
    }

    public void savePreference(String key, String value)
    {
        SharedPreferences sharedPreferences = PreferenceManager.getDefaultSharedPreferences(this);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString(key, value);
        editor.commit();
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        Intent idn = new Intent(Coustom_Url.this, LoginActivity.class);
        startActivity(idn);
        finish();
    }

}
