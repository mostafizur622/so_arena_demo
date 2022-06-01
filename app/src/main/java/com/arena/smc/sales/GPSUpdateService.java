package com.arena.smc.sales;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

import android.app.ActivityManager;
import android.app.Notification;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.IBinder;
import android.preference.PreferenceManager;
import android.util.Log;
import android.widget.Toast;

public class GPSUpdateService extends Service {

//	public static long NOTIFY_INTERVAL = 1000*5; // 30minute
//	public static long NOTIFY_INTERVAL = 1000*30; // 1minute
	public static long NOTIFY_INTERVAL = 0; // 30minute
    private Handler mHandler = new Handler();
    private Timer mTimer = null;
    DatabaseHandler db;
 
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
 
    @Override
    public void onCreate() {
        // cancel if already existed
    	  db = new DatabaseHandler(this);
        if(mTimer != null) {
            mTimer.cancel();
        } else {
            // recreate new
            mTimer = new Timer();
        }
        // schedule task
        NOTIFY_INTERVAL = 1000*60*Integer.parseInt(getPreference("interval"));
        
        Log.e("--------NOTIFY_INTERVAL-------------", ""+NOTIFY_INTERVAL);
        
        mTimer.scheduleAtFixedRate(new TimeDisplayTimerTask12(), 0, NOTIFY_INTERVAL);
    }
 
    class TimeDisplayTimerTask12 extends TimerTask {
 
        @Override
        public void run() {
            // run on another thread
            mHandler.post(new Runnable() {
 
                @Override
                public void run() {
                    // display toast
                	
                	Log.e("uuuuuuuuuuuuu", "Hello start GPS update service");
                	
                	
                	GPSTracker gps = new GPSTracker(GPSUpdateService.this);
                	 
                    // check if GPS enabled     
                    if(gps.canGetLocation()){
                         
                        double latitude = gps.getLatitude();
                        double longitude = gps.getLongitude();
                        
                        gps.stopUsingGPS();
                        
                        
                        new Thread(new Runnable() {  
                            public void run() {
                                  // TODO Auto-generated method stub


                                  try
                                  {
                                        Thread.sleep(20000);


                                  }
                                  catch(Exception e){}
                                                           }
                      }).start();
                        
                         
                        Log.e("------latitude--------", ""+latitude);
                        Log.e("-----longitude--------", ""+longitude);
                        
                        String date = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(Calendar.getInstance().getTime());
                        
                        HashMap<String,String> map= new HashMap<String,String>();
						map.put("so_id", getPreference("SO"));
						map.put("latitude", ""+latitude);
						map.put("longitude", ""+longitude);
						map.put("gps_bts", getPreference("gps_bts"));
						map.put("isPushed", "0");
						map.put("updated_at", date);
						db.InsertTable(map, "gps_tracker");
						
						
                        // \n is for new line
//                        Toast.makeText(getApplicationContext(), "Your Location is - \nLat: " + latitude + "\nLong: " + longitude, Toast.LENGTH_LONG).show();    
                    }
                 
                /*	if (Helper.isAppRunning(GPSUpdateService.this, "com.arena.smc.sales")) {
                	    // App is running
                    	Log.e("uuuuuuuuuuuuu", "Hello start GPS service");
                    	//Toast.makeText(getApplicationContext(), "Service Running", 1000).show();
                	}*/
                	
                }
 
            });
        }
 
     
    }
    
    @Override
	public void onDestroy() 
	{
		super.onDestroy();
		
		if (mTimer != null) 
		{
			mTimer.cancel();
			
		}
		
		Log.d("onDestroy()", "Service Destroyed");
	}

    public static class Helper {

        public static boolean isAppRunning(final Context context, final String packageName) {
            final ActivityManager activityManager = (ActivityManager) context.getSystemService(Context.ACTIVITY_SERVICE);
            final List<ActivityManager.RunningAppProcessInfo> procInfos = activityManager.getRunningAppProcesses();
            if (procInfos != null)
            {
                for (final ActivityManager.RunningAppProcessInfo processInfo : procInfos) {
                    if (processInfo.processName.equals(packageName)) {
                        return true;
                    }
                }
            }
            return false;
        }
    }
    
    
    public String getPreference(String key)
	{
		String value="";
		SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(this);
		value = prefs.getString(key, "NO PREFERENCE");
		
		return value;
		
	} 
}
