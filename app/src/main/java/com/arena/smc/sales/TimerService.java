package com.arena.smc.sales;

import android.app.ActivityManager;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.os.Handler;
import android.os.IBinder;
import android.util.Log;

import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

public class TimerService extends Service {

	public static final long NOTIFY_INTERVAL = 10*1000; // 30minute
    private Handler mHandler = new Handler();
    private Timer mTimer = null;
 
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
 
    @Override
    public void onCreate() {
        // cancel if already existed
        if(mTimer != null) {
            mTimer.cancel();
        } else {
            // recreate new
            mTimer = new Timer();
        }
        // schedule task
        mTimer.scheduleAtFixedRate(new TimeDisplayTimerTaskManager(), 0, NOTIFY_INTERVAL);
    }
 
    class TimeDisplayTimerTaskManager extends TimerTask {
 
        @Override
        public void run() {
            // run on another thread
            mHandler.post(new Runnable() {
 
                @Override
                public void run() {
                    // display toast
                 
                	if (Helper.isAppRunning(TimerService.this, "com.arena.smc.sales")) {
                	    // App is running
                    	Log.e("Timer_Service", "Hello start timer service");
                    	//Toast.makeText(getApplicationContext(), "Service Running", 1000).show();
                	}
                	
                }
 
            });
        }
     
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
}
