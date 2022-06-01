package com.arena.smc.sales.updateoutletlocation;

import android.content.Context;
import android.content.SharedPreferences;
import android.preference.PreferenceManager;

import com.arena.print.URL;

public class test {

    Context context;



    public  String temp=getPreference("taa");
    public test(Context context) {
        this.context = context;
    }


    public String getPreference(String key)
    {
        String value="";
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(URL.context);
        value = prefs.getString(key, "NO PREFERENCE");

        return value;

    }
}
