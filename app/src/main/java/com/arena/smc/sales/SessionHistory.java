package com.arena.smc.sales;

import java.util.ArrayList;
import java.util.HashMap;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.view.Window;
import android.view.View.OnClickListener;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.AdapterView.OnItemSelectedListener;
import android.widget.LinearLayout.LayoutParams;

import com.arena.smc.adaper.AdapterForSessionHistory;
import com.arena.smc.util.ParentActivity;

public class SessionHistory extends ParentActivity  implements OnClickListener{
	private Button btnBack, btnHome;
	TextView HeaderTitleTv, CodeNoTv;
	
	 DatabaseHandler db;
	 AdapterForSessionHistory adapter;

	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		requestWindowFeature(Window.FEATURE_NO_TITLE);
		setContentView(R.layout.session_history12);
		
		db=new DatabaseHandler(this);
		
		TextView txtUser=(TextView)findViewById(R.id.txtUser);
		txtUser.setText(getPreference("UserName"));


		
	    
	    
	    HeaderTitleTv = (TextView)findViewById(R.id.txtTitleName);
		CodeNoTv = (TextView)findViewById(R.id.txtSOCode);
		HeaderTitleTv.setText("Session History");
		CodeNoTv.setText(getPreference("SO"));
		
		initiateButtons(btnBack, R.id.btn_back);
		initiateButtons(btnHome, R.id.btn_home); 
		
		DisplayMetrics dm = new DisplayMetrics();
		getWindowManager().getDefaultDisplay().getMetrics(dm);
		int width=dm.widthPixels/20;
		
		LinearLayout layout = (LinearLayout)findViewById(R.id.layoutListview);
		LayoutParams params = new LayoutParams(LayoutParams.MATCH_PARENT,LayoutParams.MATCH_PARENT);            
		params.setMargins(width, 0, width, 0); 
		layout.setLayoutParams(params);
		
		SessionHistory();
		
		
		
		
	}
	
	
	
	private void SessionHistory() {
		// TODO Auto-generated method stub
		 ArrayList<HashMap<String,String>> SessionDeatils=new ArrayList<HashMap<String,String>>();
		   Cursor c=db.rawQuery("SELECT * FROM session");
		   Log.e("SessionHistryquryCount", "....."+c.getCount());
		   if(c.getCount()>0)
		   {
			   if(c.moveToFirst())
			   {
				   do{
					   HashMap<String,String> map=new HashMap<String, String>();
					   map.put("session_name", c.getString(c.getColumnIndex("session_name")));
					   map.put("date", c.getString(c.getColumnIndex("updated_at")));
					   map.put("session_id", c.getString(c.getColumnIndex("session_id")));
					   map.put("male", c.getString(c.getColumnIndex("male")));
					   map.put("female", c.getString(c.getColumnIndex("female")));
					   SessionDeatils.add(map);
				     }while(c.moveToNext());
			   }
		   }
		   
		   ListView lv=(ListView)findViewById(R.id.list);
		   adapter=new AdapterForSessionHistory(SessionHistory.this, SessionDeatils);
		   lv.setAdapter(adapter);
	}



	public void initiateButtons(Button btn, int id)
	{ 
		btn = (Button) findViewById(id);
		btn.setOnClickListener((OnClickListener) this);  
	}

	@Override
	public boolean onKeyDown(int keyCode, KeyEvent event) {
		// TODO Auto-generated method stub
		if(keyCode==KeyEvent.KEYCODE_BACK)
		{
			Intent idd = new Intent(SessionHistory.this, SessionListActivity.class);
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

			Intent idd = new Intent(SessionHistory.this, SessionListActivity.class);
			startActivity(idd);
			finish();
		}

		else if(v.getId()==R.id.btn_home){ 
			Intent intent = new Intent(SessionHistory.this, MainActivity.class);
			startActivity(intent);
			finish();  
		}
	}


	
}
