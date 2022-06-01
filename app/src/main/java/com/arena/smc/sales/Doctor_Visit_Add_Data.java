package com.arena.smc.sales;

import java.util.ArrayList;
import java.util.HashMap;

import android.content.Intent;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.view.KeyEvent;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.Window;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.LinearLayout.LayoutParams;

import com.arena.smc.adaper.AdapterForDoctorVisitAdd;
import com.arena.smc.adaper.AdapterForLadger;
import com.arena.smc.util.ParentActivity;
import com.arena.smc.util.TempData;

public class Doctor_Visit_Add_Data extends ParentActivity implements OnClickListener{
	
	private Button btnBack, btnHome;
	TextView HeaderTitleTv, CodeNoTv;
	
	AdapterForDoctorVisitAdd adapter;
	ListView listView;
	String tableName="doctor_visit_table";
	Button btnSubmit;
	@Override 
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		requestWindowFeature(Window.FEATURE_NO_TITLE);
		setContentView(R.layout.doctor_visit_add_data);
		TextView txtUser=(TextView)findViewById(R.id.txtUser);
		txtUser.setText(getPreference("UserName"));

		DisplayMetrics dm = new DisplayMetrics();
		getWindowManager().getDefaultDisplay().getMetrics(dm);
		int width=dm.widthPixels/15;
		
		
		LinearLayout layout = (LinearLayout)findViewById(R.id.layoutListview);
		LayoutParams params = new LayoutParams(LayoutParams.MATCH_PARENT,LayoutParams.MATCH_PARENT);            
		params.setMargins(width, 0, width, 0); 
		layout.setLayoutParams(params);
		
		HeaderTitleTv = (TextView)findViewById(R.id.txtTitleName);
		CodeNoTv = (TextView)findViewById(R.id.txtSOCode);

		HeaderTitleTv.setText("New Visit Show");
		CodeNoTv.setText("SO Code");
		
	

		
		initiateButtons(btnBack, R.id.btn_back);
		initiateButtons(btnHome, R.id.btn_home); 
		
		listView=(ListView)findViewById(R.id.listView);
	    adapter=new AdapterForDoctorVisitAdd(Doctor_Visit_Add_Data.this,TempData.tempData);
	    listView.setAdapter(adapter);
	    btnSubmit=(Button)findViewById(R.id.btnSubmit);
	    btnSubmit.setOnClickListener(new OnClickListener() {
			
			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub
				for(int i=0;i<TempData.tempData.size();i++)
				{
					ArrayList<String> key=new ArrayList<String>();
					                  key.add("doctor_visit_table");
					                  key.add("2016-5-15");
					                  key.add(TempData.tempData.get(i).get("base_station_id"));
					                  key.add(TempData.tempData.get(i).get("base_station_name"));
					                  key.add(TempData.tempData.get(i).get("place_of_visit"));
					                  key.add(TempData.tempData.get(i).get("night_halting"));
					                  key.add(TempData.tempData.get(i).get("pharmacy_id"));
					                  key.add(TempData.tempData.get(i).get("pharmacy_name"));
					                  key.add(TempData.tempData.get(i).get("doctor_id"));
					                  key.add(TempData.tempData.get(i).get("doctor_type"));
					                  key.add(TempData.tempData.get(i).get("doctor_name"));
					                  key.add(TempData.tempData.get(i).get("sample_id"));
					                  key.add(TempData.tempData.get(i).get("sample_name"));
					                  key.add(TempData.tempData.get(i).get("sample_check"));
					                  key.add(TempData.tempData.get(i).get("sample_quantity"));
					                  key.add(TempData.tempData.get(i).get("gift_id"));
					                  key.add(TempData.tempData.get(i).get("gift_name"));
					                  key.add(TempData.tempData.get(i).get("gift_quantity"));
					                  key.add(TempData.tempData.get(i).get("so_id"));
				InsertTable(key);
				
					                  

				}
				
				TempData.tempData.clear();
				listView=(ListView)findViewById(R.id.listView);
			    adapter=new AdapterForDoctorVisitAdd(Doctor_Visit_Add_Data.this,TempData.tempData);
			    listView.setAdapter(adapter);
			    
				Toast.makeText(getApplicationContext(), "Success", 1000).show();
				Intent idn = new Intent(Doctor_Visit_Add_Data.this, Docor_Visit_History.class);
				startActivity(idn);
			}
		});

		}
	@Override
	public boolean onKeyDown(int keyCode, KeyEvent event) {
		// TODO Auto-generated method stub
		if(keyCode==KeyEvent.KEYCODE_BACK)
		{
			Intent idd = new Intent(Doctor_Visit_Add_Data.this, Doctor_Visit_Add.class);
			startActivity(idd);
			finish();
			return true;
		}
		return super.onKeyDown(keyCode, event);

	}


	public void initiateButtons(Button btn, int id)
	{ 
		btn = (Button) findViewById(id);
		btn.setOnClickListener((OnClickListener) this);  
	}

	@Override
	public void onClick(View v) {
		// TODO Auto-generated method stub
		
		if(v.getId()==R.id.btn_back)
		{

			Intent idd = new Intent(Doctor_Visit_Add_Data.this, Doctor_Visit_Add.class);
			startActivity(idd);
			finish();
		}

		else if(v.getId()==R.id.btn_home){ 
			Intent intent = new Intent(Doctor_Visit_Add_Data.this, MainActivity.class);
			startActivity(intent);
			finish();  
		}

	}
}
