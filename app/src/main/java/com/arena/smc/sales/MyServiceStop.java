package com.arena.smc.sales;

import android.app.Service;
import android.content.Intent;
import android.os.IBinder;
import android.util.Log;
import android.widget.Toast;
 
public class MyServiceStop extends Service {
 
    @Override
    public IBinder onBind(Intent intent) {
        // TODO Auto-generated method stub
        return null;
    }
 
    @Override
    public void onCreate() {
//        Toast.makeText(this, " MyService Created ", Toast.LENGTH_LONG).show();
        
    	
    }
 
    @Override
    public void onStart(Intent intent, int startId) {
//        Toast.makeText(this, " MyService Started", Toast.LENGTH_LONG).show();
    	/*Intent serviceIntent = new Intent(MyServiceStop.this,
				GPSUpdateService.class);*/
        Intent serviceIntent = new Intent(MyServiceStop.this,
                MyStartGPSService.class);
		stopService(serviceIntent);
    	
    }
 
    @Override
    public void onDestroy() {
        // TODO Auto-generated method stub
        Toast.makeText(this, "Servics Stopped", Toast.LENGTH_SHORT).show();
        super.onDestroy();
    }
 
}