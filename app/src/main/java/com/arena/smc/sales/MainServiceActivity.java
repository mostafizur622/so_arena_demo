package com.arena.smc.sales;

import com.arena.smc.util.ParentActivity;

import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.view.KeyEvent;
import android.view.View;
import android.view.Window;
import android.widget.Button;
import android.widget.TextView;

public class MainServiceActivity extends ParentActivity {
	
	TextView HeaderTitleTv, CodeNoTv,txtDayClose;
	Button btnStart, btnStop;
	
	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		requestWindowFeature(Window.FEATURE_NO_TITLE);
		setContentView(R.layout.main_service);
		
		TextView txtUser=(TextView)findViewById(R.id.txtUser);
		txtUser.setText(getPreference("UserName"));

		HeaderTitleTv = (TextView)findViewById(R.id.txtTitleName);
		CodeNoTv = (TextView)findViewById(R.id.txtSOCode);

		HeaderTitleTv.setText("Day Close");
		CodeNoTv.setText("SO Code");

		DisplayMetrics dm = new DisplayMetrics();
		getWindowManager().getDefaultDisplay().getMetrics(dm);
		int width=dm.widthPixels/15;
		
		
		
		btnStart=(Button)findViewById(R.id.btnStart);
		btnStop=(Button)findViewById(R.id.btnStop);
	
		
		btnStart.setOnClickListener(new View.OnClickListener() {

			@Override
			public void onClick(View v) {
				Intent serviceIntent = new Intent(MainServiceActivity.this,
						GPSUpdateService.class);
				startService(serviceIntent);
				
			}
		});

		btnStop.setOnClickListener(new View.OnClickListener() {

			@Override
			public void onClick(View v) {
				
				Intent serviceIntent = new Intent(MainServiceActivity.this,
						GPSUpdateService.class);
				stopService(serviceIntent);
				
			}
		});
	
	}
	
	public final boolean isInternetOn() {
		ConnectivityManager connec =  (ConnectivityManager)getSystemService(Context.CONNECTIVITY_SERVICE); 
		if ( connec.getNetworkInfo(0).getState() == NetworkInfo.State.CONNECTED ||
				connec.getNetworkInfo(0).getState() == NetworkInfo.State.CONNECTING ||
				connec.getNetworkInfo(1).getState() == NetworkInfo.State.CONNECTING ||
				connec.getNetworkInfo(1).getState() == NetworkInfo.State.CONNECTED ) {
			return true;
		} else if ( connec.getNetworkInfo(0).getState() == NetworkInfo.State.DISCONNECTED ||  connec.getNetworkInfo(1).getState() == NetworkInfo.State.DISCONNECTED  ) {
			return false;
		}
		return false; 
	}

	
	public void AlertDialog()
	{
		  android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(this);  
	        builder.setMessage("You want to close day. You can't edit and delete memo. Are you sure?")  
	            .setCancelable(false)  
	            .setPositiveButton("YES", new DialogInterface.OnClickListener() {  
	                public void onClick(DialogInterface dialog, int id) {  
	                	dialog.cancel();
	                savePreference("DayClose", getCurrentDateTime());
	                Intent in=new Intent(MainServiceActivity.this, SyncActivity.class);
	                in.putExtra("ActivityFrom", "DayClose");
	                startActivity(in);
	                finish();
	                }

				
	            })  
	            .setNegativeButton("NO", new DialogInterface.OnClickListener() {  
	                public void onClick(DialogInterface dialog, int id) {  
	                //  Action for 'NO' Button  
	                dialog.cancel();  
	             }  
	            });  
	  
	        //Creating dialog box  
	        android.app.AlertDialog alert = builder.create();  
	        //Setting the title manually  
	        alert.setTitle("Day Close Alert!");  
	        alert.show();  
	}
	
	@Override
	public boolean onKeyDown(int keyCode, KeyEvent event) {
		// TODO Auto-generated method stub
		if(keyCode==KeyEvent.KEYCODE_BACK)
		{
			Intent idd = new Intent(MainServiceActivity.this, SO_AccountActivity.class);
			startActivity(idd);
			finish();
			return true;
		}
		return super.onKeyDown(keyCode, event);

	}

}
