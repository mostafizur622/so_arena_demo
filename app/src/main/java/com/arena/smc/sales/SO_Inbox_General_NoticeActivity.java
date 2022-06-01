package com.arena.smc.sales;

import com.arena.smc.util.ParentActivity;

import android.os.Bundle;
import android.app.Activity;
import android.content.Intent;
import android.database.Cursor;
import android.util.DisplayMetrics;
import android.view.KeyEvent;
import android.view.Menu;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.Window;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.SimpleCursorAdapter;
import android.widget.LinearLayout.LayoutParams;
import android.widget.ListView;
import android.widget.TextView;

public class SO_Inbox_General_NoticeActivity extends ParentActivity  implements  OnClickListener{
	
	
	TextView LastLiftDateTv,MemoNoTv;
	
	ListView listViewForCurrentPromotions;
	SimpleCursorAdapter adapter;
	
	private Button btnBack, btnHome;
	TextView HeaderTitleTv, CodeNoTv;
	 DatabaseHandler db;

	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		requestWindowFeature(Window.FEATURE_NO_TITLE);
		setContentView(R.layout.current_promotion);
		
		db=new DatabaseHandler(this);
		
		TextView txtUser=(TextView)findViewById(R.id.txtUser);
		txtUser.setText(getPreference("UserName"));

		listViewForCurrentPromotions = (ListView)findViewById(R.id.listViewForCurrentPromotions);

		DisplayMetrics dm = new DisplayMetrics();
		getWindowManager().getDefaultDisplay().getMetrics(dm);
		int width=dm.widthPixels/22;
		int TopMargin=dm.widthPixels/17;
		
		
		LinearLayout layout = (LinearLayout)findViewById(R.id.layoutBg);
		LayoutParams params = new LayoutParams(LayoutParams.MATCH_PARENT,LayoutParams.MATCH_PARENT);            
		params.setMargins(width, 0, width, 0); 
		layout.setLayoutParams(params);
		
		LinearLayout lay01 =(LinearLayout)findViewById(R.id.lay01);
		lay01.setVisibility(View.GONE);
		
		
		LastLiftDateTv = (TextView)findViewById(R.id.LastLiftDateTv);
		MemoNoTv = (TextView)findViewById(R.id.MemoNoTv);
		
		HeaderTitleTv = (TextView)findViewById(R.id.txtTitleName);
		CodeNoTv = (TextView)findViewById(R.id.txtSOCode);
		HeaderTitleTv.setText("Messages");
		CodeNoTv.setText(getPreference("SO"));
		
		initiateButtons(btnBack, R.id.btn_back);
		initiateButtons(btnHome, R.id.btn_home); 
		
		
		Cursor c =db.rawQuery("SELECT * FROM inbox_messages");

		 adapter = new SimpleCursorAdapter(SO_Inbox_General_NoticeActivity.this, R.layout.inbox_general_notice_row, c , new String[]{"message_date","message"},
				 new int[]{R.id.dateTv,R.id.title});
		 listViewForCurrentPromotions.setAdapter(adapter);

		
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

			Intent idd = new Intent(SO_Inbox_General_NoticeActivity.this, SO_InboxActivity.class);
			startActivity(idd);
			finish();
		}

		else if(v.getId()==R.id.btn_home){ 
			Intent intent = new Intent(SO_Inbox_General_NoticeActivity.this, MainActivity.class);
			startActivity(intent);
			finish();  
		}

	}

	
	@Override
	public boolean onCreateOptionsMenu(Menu menu) {
		// Inflate the menu; this adds items to the action bar if it is present.
		getMenuInflater().inflate(R.menu.main, menu);
		return true;
	}
	
	@Override
	public boolean onKeyDown(int keyCode, KeyEvent event) {
		// TODO Auto-generated method stub
		if(keyCode==KeyEvent.KEYCODE_BACK)
		{
			Intent idd = new Intent(SO_Inbox_General_NoticeActivity.this, SO_InboxActivity.class);
			startActivity(idd);
			finish();
			return true;
		}
		return super.onKeyDown(keyCode, event);

	}

}
