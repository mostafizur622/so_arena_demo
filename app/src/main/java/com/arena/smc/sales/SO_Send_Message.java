package com.arena.smc.sales;

import java.util.ArrayList;
import java.util.HashMap;

import com.arena.smc.util.ParentActivity;

import android.os.Bundle;
import android.app.Activity;
import android.content.Intent;
import android.database.Cursor;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.KeyEvent;
import android.view.Menu;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.Window;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.AdapterView.OnItemSelectedListener;
import android.widget.LinearLayout.LayoutParams;
import android.widget.ScrollView;
import android.widget.Spinner;

public class SO_Send_Message extends ParentActivity implements OnClickListener{
	
	Button SendBtn;
	EditText MessageEd;
	Spinner SendMessageToSp;
	
	
	
	
	
	ArrayList<String> DESIGNATIONID=new ArrayList<String>();
	ArrayList<String> DESIGNATIONNAME=new ArrayList<String>();
	String _DESIGNATIONID;

	
	
	
	private Button btnBack, btnHome;
	TextView HeaderTitleTv, CodeNoTv;
	
	 DatabaseHandler db;
	

	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		requestWindowFeature(Window.FEATURE_NO_TITLE);
		setContentView(R.layout.so_send_message);
		
		db=new DatabaseHandler(this);
		
		TextView txtUser=(TextView)findViewById(R.id.txtUser);
		txtUser.setText(getPreference("UserName"));


		DisplayMetrics dm = new DisplayMetrics();
		getWindowManager().getDefaultDisplay().getMetrics(dm);
		int width=dm.widthPixels/15;
		
		
		ScrollView layout = (ScrollView)findViewById(R.id.layoutBg12);
		LayoutParams params = new LayoutParams(LayoutParams.MATCH_PARENT,LayoutParams.MATCH_PARENT);            
		params.setMargins(width, 0, width, 0); 
		layout.setLayoutParams(params);
		
		
		MessageEd = (EditText)findViewById(R.id.MessageEd);
	    SendMessageToSp = (Spinner)findViewById(R.id.SendMessageToSp);
	    SendBtn = (Button)findViewById(R.id.SendBtn);
	    
	    
	    HeaderTitleTv = (TextView)findViewById(R.id.txtTitleName);
		CodeNoTv = (TextView)findViewById(R.id.txtSOCode);
		HeaderTitleTv.setText("Send Message");
		CodeNoTv.setText(getPreference("SO"));
		
		initiateButtons(btnBack, R.id.btn_back);
		initiateButtons(btnHome, R.id.btn_home); 
		
		SendMessageToSpParse();
		
		SendMessageToSp.setOnItemSelectedListener(new OnItemSelectedListener() {

			@Override
			public void onItemSelected(AdapterView<?> arg0, View arg1,
					int arg2, long arg3) {
				// TODO Auto-generated method stub

				 _DESIGNATIONID = DESIGNATIONID.get(arg2);
				String name = DESIGNATIONNAME.get(arg2);
			
				
				if(!_DESIGNATIONID.equals("00"))
				{

				}

			}

			@Override
			public void onNothingSelected(AdapterView<?> arg0) {
				// TODO Auto-generated method stub

			}
		});
		
		SendBtn.setOnClickListener(new OnClickListener() {
			
			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub
				
							
				if(MessageEd.getText().toString().equals(""))
				{
					Toast.makeText(SO_Send_Message.this, "Enter message", Toast.LENGTH_LONG).show();
				}
				else
				{
					
					
					HashMap<String,String> map= new HashMap<String,String>();
					map.put("message", MessageEd.getText().toString());
					map.put("send_to", _DESIGNATIONID);
					map.put("message_date", getCurrentDate());
					map.put("ispushed", "0");
					db.InsertTable(map, "outbox_messages");
			
					Intent idn = new Intent(SO_Send_Message.this,SO_InboxActivity.class);
					startActivity(idn);
					finish();
					Toast.makeText(SO_Send_Message.this, "Message Save Successfully", Toast.LENGTH_LONG).show();
				}
				
				
				
			}
		});
	
	}
	
	
	public void initiateButtons(Button btn, int id)
	{ 
		btn = (Button) findViewById(id);
		btn.setOnClickListener((OnClickListener) this);  
	}
	
	private void SendMessageToSpParse()
	{
		Cursor c = db.rawQuery("SELECT * FROM designation");
		if (c != null) {
			if (c.moveToFirst()) {
				do {

					String designation_id = c.getString(c.getColumnIndex("designation_id"));
					String designation_name = c.getString(c.getColumnIndex("designation_name"));
									
					DESIGNATIONID.add(designation_id);
					DESIGNATIONNAME.add(designation_name);

				} while (c.moveToNext());
			}
			
			ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(SO_Send_Message.this,R.layout.spinner_text, DESIGNATIONNAME);
			dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
			SendMessageToSp.setAdapter(dataAdapter);
			
		}
		
	}

	@Override
	public boolean onKeyDown(int keyCode, KeyEvent event) {
		// TODO Auto-generated method stub
		if(keyCode==KeyEvent.KEYCODE_BACK)
		{
			Intent idd = new Intent(SO_Send_Message.this, SO_InboxActivity.class);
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

			Intent idd = new Intent(SO_Send_Message.this, SO_InboxActivity.class);
			startActivity(idd);
			finish();
		}

		else if(v.getId()==R.id.btn_home){ 
			Intent intent = new Intent(SO_Send_Message.this, MainActivity.class);
			startActivity(intent);
			finish();  
		}
	}

	
}
