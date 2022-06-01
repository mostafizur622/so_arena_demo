package com.arena.smc.sales;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.view.KeyEvent;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.Window;
import android.widget.AdapterView;
import android.widget.AdapterView.OnItemClickListener;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.LinearLayout.LayoutParams;
import android.widget.ListView;
import android.widget.TextView;

import com.arena.smc.util.ParentActivity;
import com.arena.smc.util.TempData;

import java.util.ArrayList;
import java.util.List;

public class SessionListActivity extends ParentActivity implements  OnClickListener, OnItemClickListener{

	public static final String[] titles = new String[] { "Session Participant", 
		"Session Gift and Sample","Session History"
	};

	public static final Integer[] images = { R.drawable.ic_launcher,R.drawable.ic_launcher,R.drawable.ic_launcher
	};
	private ListView listView;
	private List<RowItem> rowItems;

	private Button btnBack, btnHome;
	TextView HeaderTitleTv, CodeNoTv;

	String Distributor_Id="",RSO_Id="",RSO_Code="";
	public static final String MyPREFERENCES = "MyPrefs" ;
	SharedPreferences sharedpreferences;

	@Override 
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		requestWindowFeature(Window.FEATURE_NO_TITLE);
		setContentView(R.layout.outlet_account_details);

		HeaderTitleTv = (TextView)findViewById(R.id.txtTitleName);
		CodeNoTv = (TextView)findViewById(R.id.txtSOCode);

		HeaderTitleTv.setText("Session Information");
		CodeNoTv.setText("SO Code");
		
		
		DisplayMetrics dm = new DisplayMetrics();
		getWindowManager().getDefaultDisplay().getMetrics(dm);
		int width=dm.widthPixels/20;
		
		
		Button btn_home=(Button)findViewById(R.id.btn_home);
		Button btn_back=(Button)findViewById(R.id.btn_back);
		btn_home.setOnClickListener(new OnClickListener() {
			
			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub
				startActivity(new Intent(SessionListActivity.this,MainActivity.class));
				finish();
			}
		});
		
		btn_back.setOnClickListener(new OnClickListener() {
			
			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub
				startActivity(new Intent(SessionListActivity.this,MainActivity.class));
				finish();
	
			}
		});
		

		
		LinearLayout layout = (LinearLayout)findViewById(R.id.layoutListview);
		LayoutParams params = new LayoutParams(LayoutParams.MATCH_PARENT,LayoutParams.MATCH_PARENT);            
		params.setMargins(width, 0, width, 0); 
		layout.setLayoutParams(params);
		
		
		
		listView = (ListView) findViewById(R.id.listViewForOutletAccount);
		
		
		TextView txtUser=(TextView)findViewById(R.id.txtUser);
		txtUser.setText(getPreference("UserName"));


		rowItems = new ArrayList<RowItem>();


		for (int i = 0; i < titles.length; i++) {
			RowItem item = new RowItem(images[i], titles[i]);
			rowItems.add(item);
		}

		
		CustomAdapter adapter = new CustomAdapter(this,
				R.layout.list_item_leaf, rowItems);
		listView.setAdapter(adapter); 
		listView.setOnItemClickListener(this);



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

			Intent idd = new Intent(SessionListActivity.this, MainActivity.class);
			startActivity(idd);
			finish();
		}

		else if(v.getId()==R.id.btn_home){ 
			Intent intent = new Intent(SessionListActivity.this, MainActivity.class);
			startActivity(intent);
			finish();  
		}

	}



	@Override
	public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
		// TODO Auto-generated method stub
		Intent intent;

		switch (position) {
		case 0:

			intent = new Intent(SessionListActivity.this, SessionParticipant2Activity.class);
			startActivity(intent);
			finish();  
			break;

			
		case 1:
			
			
			TempData.SampleProductList.clear();
			TempData.GiftProductList.clear();
			TempData.TotalProductList.clear();
			TempData.ProductQuantity.clear();
			TempData.chxSelected.clear();
			TempData.SESSION_SCREEN="Session_Screen";
			intent = new Intent(SessionListActivity.this, SessionGiftSampleActivity.class);
			startActivity(intent);
			finish();  
			break;
	

		case 2:
			intent = new Intent(SessionListActivity.this, SessionHistory.class);
			startActivity(intent);
			finish();  
			break;

		}
	}


	@Override
	public boolean onKeyDown(int keyCode, KeyEvent event) {
		// TODO Auto-generated method stub
		if(keyCode==KeyEvent.KEYCODE_BACK)
		{
			Intent idd = new Intent(SessionListActivity.this, MainActivity.class);
			startActivity(idd);
			finish();
			return true;
		}
		return super.onKeyDown(keyCode, event);

	}
}
