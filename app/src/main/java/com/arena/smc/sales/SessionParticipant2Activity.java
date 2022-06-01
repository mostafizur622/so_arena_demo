package com.arena.smc.sales;

import android.content.Intent;
import android.database.Cursor;
import android.location.Location;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.Window;
import android.widget.AdapterView;
import android.widget.AdapterView.OnItemSelectedListener;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout.LayoutParams;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.arena.smc.location.MyLocation;
import com.arena.smc.location.MyLocation.LocationResult;
import com.arena.smc.util.ParentActivity;

import java.util.ArrayList;
import java.util.HashMap;

public class SessionParticipant2Activity extends ParentActivity implements OnClickListener{
	
	Button SubmitBtn;
	EditText ParticipantMaleEd,ParticipantFemaleEd;
	Spinner SessionNameSp;

	ArrayList<String> SESSIONID=new ArrayList<String>();
	ArrayList<String> SESSIONNAME=new ArrayList<String>();
	ArrayList<String> SESSION_MALE=new ArrayList<String>();
	ArrayList<String> SESSION_FEMALE=new ArrayList<String>();
	
	String _SESSIONID,_SESSIONNAME, _SESSION_MALE,_SESSION_FEMALE;

	String latitude = "";
	String longitude = "";
	private Location CurrentLocation;

	private Button btnBack, btnHome;
	TextView HeaderTitleTv, CodeNoTv;
	DatabaseHandler db;


	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		requestWindowFeature(Window.FEATURE_NO_TITLE);
		setContentView(R.layout.session_participient_2);
		
		db=new DatabaseHandler(this);
		
		TextView txtUser=(TextView)findViewById(R.id.txtUser);
		txtUser.setText(getPreference("UserName"));


		DisplayMetrics dm = new DisplayMetrics();
		getWindowManager().getDefaultDisplay().getMetrics(dm);
		int width=dm.widthPixels/22;
		
		
		ScrollView layout = (ScrollView)findViewById(R.id.layoutBg12);
		LayoutParams params = new LayoutParams(LayoutParams.MATCH_PARENT,LayoutParams.MATCH_PARENT);            
		params.setMargins(width, 0, width, 0); 
		layout.setLayoutParams(params);
		
		TextView SessionNameTV=(TextView)findViewById(R.id.SessionNameTV);
		addAsMandetory(SessionNameTV, "Session Name:");
		
		TextView ParticipantMale=(TextView)findViewById(R.id.ParticipantMale);
		addAsMandetory(ParticipantMale, "Participant (Male):");
		
		TextView ParticipantFemale=(TextView)findViewById(R.id.ParticipantFemale);
		addAsMandetory(ParticipantFemale, "Participant (Female):");
		
		
		ParticipantMaleEd = (EditText)findViewById(R.id.ParticipantMaleEd);
		ParticipantFemaleEd = (EditText)findViewById(R.id.ParticipantFemaleEd);
		SessionNameSp = (Spinner)findViewById(R.id.SessionNameSp);
		SubmitBtn = (Button)findViewById(R.id.SubmitBtn);
	    
	    
	    HeaderTitleTv = (TextView)findViewById(R.id.txtTitleName);
		CodeNoTv = (TextView)findViewById(R.id.txtSOCode);
		HeaderTitleTv.setText("Session Participant");
		CodeNoTv.setText(getPreference("SO"));
		
		initiateButtons(btnBack, R.id.btn_back);
		initiateButtons(btnHome, R.id.btn_home); 
		
		SessionParse();
		
		SessionNameSp.setOnItemSelectedListener(new OnItemSelectedListener() {

			@Override
			public void onItemSelected(AdapterView<?> arg0, View arg1,
					int arg2, long arg3) {
				// TODO Auto-generated method stub

				 _SESSIONID = SESSIONID.get(arg2);
				 _SESSION_MALE = SESSION_MALE.get(arg2);
				 _SESSION_FEMALE = SESSION_FEMALE.get(arg2);
				
				if(!_SESSIONID.equals("00"))
				{
					ParticipantMaleEd.setText(_SESSION_MALE);
					ParticipantFemaleEd.setText(_SESSION_FEMALE);
				}

			}

			@Override
			public void onNothingSelected(AdapterView<?> arg0) {
				// TODO Auto-generated method stub

			}
		});
		
		SubmitBtn.setOnClickListener(new OnClickListener() {
			
			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub
				
				
				 GPSTracker gps = new GPSTracker(SessionParticipant2Activity.this);
					if (gps.canGetLocation()) {
						try
						{

							if (SessionNameSp.getSelectedItemPosition()<1){

								Toast.makeText(SessionParticipant2Activity.this, "Select Session Name", Toast.LENGTH_LONG).show();
								return;
							}

							new MyLocation().getLocation(SessionParticipant2Activity.this, new LocationResult() {

								@Override
								public void gotLocation(Location location) {
									try
									{
										CurrentLocation=location;
										latitude = String.valueOf(CurrentLocation.getLatitude());
										longitude = String.valueOf(CurrentLocation.getLongitude());
										Log.e("latitude----------", "latitude: "+latitude);
										Log.e("longitude----------", "latitude: "+longitude);
									}catch (Exception e) {
                                        new Handler(Looper.getMainLooper()).post(new Runnable() {
                                            @Override
                                            public void run() {
                                                Toast.makeText(SessionParticipant2Activity.this, "GPS do not get the lat and long values",Toast.LENGTH_LONG).show();

                                            }
                                        });
									}

									Log.e("latitude----------", "latitude2: "+latitude);
									Log.e("longitude----------", "latitude2: "+longitude);

									if(latitude.equals("0.0") && longitude.equals("0.0"))
									{
										Toast.makeText(SessionParticipant2Activity.this, "GPS do not get the lat and long values", Toast.LENGTH_LONG).show();
									}
									else if(ParticipantMaleEd.getText().toString().equals(""))
									{
										Toast.makeText(SessionParticipant2Activity.this, "Enter Participant Male", Toast.LENGTH_LONG).show();
									}
									else if(ParticipantFemaleEd.getText().toString().equals(""))
									{
										Toast.makeText(SessionParticipant2Activity.this, "Enter Participant female", Toast.LENGTH_LONG).show();
									}
									else
									{
										HashMap<String,String> map= new HashMap<String,String>();
										map.put("is_held", "1");
										map.put("male", ParticipantMaleEd.getText().toString());
										map.put("female", ParticipantFemaleEd.getText().toString());
										map.put("Latitude", latitude);
										map.put("Longitude", longitude);
										map.put("isPushed", "0");
										map.put("updated_at", getCurrentDateTime());
										db.UpdateTable(map, "session","session_id",_SESSIONID);

										new Handler(Looper.getMainLooper()).post(new Runnable() {
											@Override
											public void run() {
												Toast.makeText(SessionParticipant2Activity.this, "Save Successfully", Toast.LENGTH_LONG).show();
											}
										});
										//Toast.makeText(SessionParticipant2Activity.this, "Save Successfully", Toast.LENGTH_LONG).show();

										Intent idn = new Intent(SessionParticipant2Activity.this,SessionListActivity.class);
										startActivity(idn);
										finish();

									}

								}
							});
						}catch (Exception e) {
							Toast.makeText(SessionParticipant2Activity.this, "GPS do not get the lat and long values",Toast.LENGTH_LONG).show();
						}

						}
				
										
				/*if(ParticipantMaleEd.getText().toString().equals(""))
				{
					Toast.makeText(SessionParticipant2Activity.this, "Enter Participant Male", Toast.LENGTH_LONG).show();
				}
				else if(ParticipantFemaleEd.getText().toString().equals(""))
				{
					Toast.makeText(SessionParticipant2Activity.this, "Enter Participant female", Toast.LENGTH_LONG).show();
				}
				else
				{
//					UpdateTable(HashMap<String,String> map,String tableName,String updateCullumn,String UpdateCullumnValue)
					
					HashMap<String,String> map= new HashMap<String,String>();
					map.put("is_held", "1");
					map.put("male", ParticipantMaleEd.getText().toString());
					map.put("female", ParticipantFemaleEd.getText().toString());
					map.put("isPushed", "0");
					map.put("updated_at", getCurrentDateTime());
					db.UpdateTable(map, "session","session_id",_SESSIONID);
			
					Intent idn = new Intent(SessionParticipant2Activity.this,SessionListActivity.class);
					startActivity(idn);
					finish();
					Toast.makeText(SessionParticipant2Activity.this, "Save Successfully", Toast.LENGTH_LONG).show();
					
					int currentMonth = Calendar.getInstance().get(Calendar.MONTH);

//					   db.excQuery("UPDATE so_targets SET achieve_session=achieve_session+1 WHERE month_id="+currentMonth+" AND territory_id="+getPreference("Territory_Id")+" AND so_id="+getPreference("SO"));
					  
					   double participient=Double.parseDouble(ParticipantMaleEd.getText().toString())+Double.parseDouble(ParticipantFemaleEd.getText().toString());
					  
					   
//					   db.excQuery("UPDATE so_targets SET achieve_participient=achieve_participient+"+participient+" WHERE month_id="+currentMonth+" AND territory_id="+getPreference("Territory_Id")+" AND so_id="+getPreference("SO"));

				}*/
				
				
				
			}
		});
	
	}
	
	
	public void initiateButtons(Button btn, int id)
	{ 
		btn = (Button) findViewById(id);
		btn.setOnClickListener((OnClickListener) this);  
	}
	
	private void SessionParse()
	{
		SESSIONID.clear();
		SESSIONNAME.clear();		
		SESSION_MALE.clear();		
		SESSION_FEMALE.clear();	
		SESSIONNAME.add("Select Session");
		SESSIONID.add("0");
		SESSION_MALE.add("");	
		SESSION_FEMALE.add("");
		
		
		Cursor c = db.rawQuery("SELECT * FROM session");
		if (c != null) {
			if (c.moveToFirst()) {
				do {

					String designation_id = c.getString(c.getColumnIndex("session_id"));
					String designation_name = c.getString(c.getColumnIndex("session_name"));
					String male = c.getString(c.getColumnIndex("male"));
					String female = c.getString(c.getColumnIndex("female"));
					String isPushed = c.getString(c.getColumnIndex("isPushed"));
					
					Log.e("designation_id  -----", designation_id);
					Log.e("designation_name  -----", designation_name);
					Log.e("male  -----", male);
					Log.e("female  -----", female);
					
					SESSIONID.add(designation_id);
					SESSIONNAME.add(designation_name);
					SESSION_MALE.add(male);
					SESSION_FEMALE.add(female);
			
					/*if(male.length()<=0)
					{
					SESSIONID.add(designation_id);
					SESSIONNAME.add(designation_name);
					SESSION_MALE.add(male);
					SESSION_FEMALE.add(female);
					}*/

				} while (c.moveToNext());
			}
			
			ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(SessionParticipant2Activity.this,R.layout.spinner_text, SESSIONNAME);
			dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
			SessionNameSp.setAdapter(dataAdapter);
			
		}
		
	}

	@Override
	public boolean onKeyDown(int keyCode, KeyEvent event) {
		// TODO Auto-generated method stub
		if(keyCode==KeyEvent.KEYCODE_BACK)
		{
			Intent idd = new Intent(SessionParticipant2Activity.this, SessionListActivity.class);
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
			Intent idd = new Intent(SessionParticipant2Activity.this, SessionListActivity.class);
			startActivity(idd);
			finish();
		}

		else if(v.getId()==R.id.btn_home){ 
			Intent intent = new Intent(SessionParticipant2Activity.this, MainActivity.class);
			startActivity(intent);
			finish();  
		}

	}

}
