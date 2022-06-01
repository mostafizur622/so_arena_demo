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
import android.widget.ListView;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.AdapterView.OnItemSelectedListener;
import android.widget.LinearLayout.LayoutParams;

import com.arena.smc.adaper.AdapterForSessionHistory;
import com.arena.smc.adaper.AdapterForSessionHistoryDetails;
import com.arena.smc.util.ParentActivity;
import com.arena.smc.util.TempData;

public class SessionHistoryDetails extends ParentActivity  implements OnClickListener{
	private Button btnBack, btnHome;
	TextView HeaderTitleTv, CodeNoTv,txtSession;
	
	 DatabaseHandler db;
	 AdapterForSessionHistoryDetails adapter;

	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		requestWindowFeature(Window.FEATURE_NO_TITLE);
		setContentView(R.layout.session_history_details);
		
		db=new DatabaseHandler(this);
		
		TextView txtUser=(TextView)findViewById(R.id.txtUser);
		txtUser.setText(getPreference("UserName"));
		TextView txtSession=(TextView)findViewById(R.id.txtSession);

		
		/*in.putExtra("male", male);
		in.putExtra("female", female);*/
		Bundle b = getIntent().getExtras();
		
		if(b!=null)
		{
			String male = b.getString("male");
			String female = b.getString("female");
			TextView txtMale=(TextView)findViewById(R.id.txtMale);
			TextView txtFemale=(TextView)findViewById(R.id.txtFemale);
			
			txtMale.setText("Male: "+male);
			txtFemale.setText("Female: "+female);
			
		}
			    
		
		txtSession.setText(TempData.sessionName);
	    HeaderTitleTv = (TextView)findViewById(R.id.txtTitleName);
		CodeNoTv = (TextView)findViewById(R.id.txtSOCode);
		HeaderTitleTv.setText("Session History");
		CodeNoTv.setText(getPreference("SO"));
		
		initiateButtons(btnBack, R.id.btn_back);
		initiateButtons(btnHome, R.id.btn_home); 
		
		
		SessionHistory();
		
		
		
		
	}
	
	
	
	private void SessionHistory() {
		// TODO Auto-generated method stub
		 ArrayList<HashMap<String,String>> SessionDeatils=new ArrayList<HashMap<String,String>>();
		   Cursor c=db.rawQuery("SELECT P.product_name, SP.quantity FROM session_product SP LEFT JOIN products P ON(SP.product_id=P.product_id) WHERE SP.session_id="+TempData.sessionID);
		   Log.e("SessionHistryquryCount", "....."+c.getCount());
		   if(c.getCount()>0)
		   {
			   if(c.moveToFirst())
			   {
				   do{
					   HashMap<String,String> map=new HashMap<String, String>();
					   map.put("ProductName", c.getString(0));
					   map.put("quantity", c.getString(1));
					   SessionDeatils.add(map);
				     }while(c.moveToNext());
			   }
		   }
		   
		   ListView lv=(ListView)findViewById(R.id.list);
		   adapter=new AdapterForSessionHistoryDetails(SessionHistoryDetails.this, SessionDeatils);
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
			Intent idd = new Intent(SessionHistoryDetails.this, SessionHistory.class);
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

			Intent idd = new Intent(SessionHistoryDetails.this, SessionHistory.class);
			startActivity(idd);
			finish();
		}

		else if(v.getId()==R.id.btn_home){ 
			Intent intent = new Intent(SessionHistoryDetails.this, MainActivity.class);
			startActivity(intent);
			finish();  
		}
	}


	
}
