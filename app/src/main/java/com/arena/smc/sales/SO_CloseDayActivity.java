package com.arena.smc.sales;

import com.arena.smc.util.ParentActivity;

import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.Window;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

public class SO_CloseDayActivity extends ParentActivity implements OnClickListener{
	
	TextView HeaderTitleTv, CodeNoTv,txtDayClose;
	Button btnDeayClose;
	private Button btnBack, btnHome;
	
	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		requestWindowFeature(Window.FEATURE_NO_TITLE);
		setContentView(R.layout.so_day_close);
		
		TextView txtUser=(TextView)findViewById(R.id.txtUser);
		txtUser.setText(getPreference("UserName"));

		HeaderTitleTv = (TextView)findViewById(R.id.txtTitleName);
		CodeNoTv = (TextView)findViewById(R.id.txtSOCode);

		HeaderTitleTv.setText("Day Close");
		CodeNoTv.setText("SO Code");

		DisplayMetrics dm = new DisplayMetrics();
		getWindowManager().getDefaultDisplay().getMetrics(dm);
		int width=dm.widthPixels/15;

		initiateButtons(btnBack, R.id.btn_back);
		initiateButtons(btnHome, R.id.btn_home);

		txtDayClose=(TextView)findViewById(R.id.txtDayClose);
		txtDayClose.setText("Date: "+getCurrentDate());
		
		
		btnDeayClose=(Button)findViewById(R.id.btnDeayClose);
		btnDeayClose.setOnClickListener(new OnClickListener() {
			
			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub
			
				 if(getPreference("DayClose").equalsIgnoreCase("NO PREFERENCE"))
				 {
					if(isInternetOn())
						 AlertDialog();
					else
					   Toast.makeText(getApplicationContext(), "Open your internet connectivity for closing day!", Toast.LENGTH_LONG).show();

				 }
				 else
				 {
						String DayCloseDate=getPreference("DayClose");
						Log.e("DayCloseDateTime", DayCloseDate);
						DayCloseDate=DayCloseDate.substring(0,10);
						Log.e("DayCloseDate", DayCloseDate);
						
						if(!DayCloseDate.equalsIgnoreCase(getCurrentDate()))
						{
							if(isInternetOn())
							 AlertDialog();
							else
								Toast.makeText(getApplicationContext(), "Open your internet connectivity for closing day!", Toast.LENGTH_LONG).show();
						}
						else
						 Toast.makeText(getApplicationContext(), "Day closed already!", Toast.LENGTH_LONG).show();
				 }
			}
		});
	}

	public void initiateButtons(Button btn, int id)
	{
		btn = (Button) findViewById(id);
		btn.setOnClickListener((OnClickListener) this);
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
	                savePreference("DayCloseDate", getCurrentDate());
	                savePreference("DayCloseAMPM", getCurrentDateTimeAMPM());
	                Intent in=new Intent(SO_CloseDayActivity.this, SyncActivity.class);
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
			Intent idd = new Intent(SO_CloseDayActivity.this, SO_AccountActivity.class);
			startActivity(idd);
			finish();
			return true;
		}
		return super.onKeyDown(keyCode, event);

	}


	@Override
	public void onClick(View v) {
		// TODO Auto-generated method stub

		if(v.getId()==R.id.btn_back)
		{


			Intent idd = new Intent(SO_CloseDayActivity.this, SO_AccountActivity.class);
			startActivity(idd);
			finish();

		}

		else if(v.getId()==R.id.btn_home){
			Intent intent = new Intent(SO_CloseDayActivity.this, MainActivity.class);
			startActivity(intent);
			finish();
		}

	}

}
