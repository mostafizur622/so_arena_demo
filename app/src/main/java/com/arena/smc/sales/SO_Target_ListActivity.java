package com.arena.smc.sales;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

import com.arena.smc.util.ParentActivity;




import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.view.Window;
import android.view.View.OnClickListener;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.LinearLayout.LayoutParams;
import android.widget.ListView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.AdapterView.OnItemClickListener;

public class SO_Target_ListActivity extends ParentActivity implements  OnClickListener, OnItemClickListener{

	public static final String[] titles = new String[] { "SMC Products Target", 
		"Monthly Outlet Coverage","Monthly Effective Call Target","Session Target"
	};

	public static final Integer[] images = { R.drawable.ic_launcher,
		R.drawable.ic_launcher,
		R.drawable.ic_launcher,
		R.drawable.ic_launcher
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
		setContentView(R.layout.so_target_listview);

		TextView txtUser=(TextView)findViewById(R.id.txtUser);
		txtUser.setText(getPreference("UserName"));

		
		HeaderTitleTv = (TextView)findViewById(R.id.txtTitleName);
		CodeNoTv = (TextView)findViewById(R.id.txtSOCode);
		HeaderTitleTv.setText("SO Target");
		CodeNoTv.setText(getPreference("SO"));
		
		initiateButtons(btnBack, R.id.btn_back);
		initiateButtons(btnHome, R.id.btn_home); 
		
		
		DisplayMetrics dm = new DisplayMetrics();
		getWindowManager().getDefaultDisplay().getMetrics(dm);
		int width=dm.widthPixels/15;
		
		
		LinearLayout layout = (LinearLayout)findViewById(R.id.layoutListview);
		LayoutParams params = new LayoutParams(LayoutParams.MATCH_PARENT,LayoutParams.MATCH_PARENT);            
		params.setMargins(width, 0, width, 0); 
		layout.setLayoutParams(params);
		
	
		
		TextView TargetMonthTxt = (TextView)findViewById(R.id.TargetMonthTxt);
		Calendar mCalendar = Calendar.getInstance();    
		String month = mCalendar.getDisplayName(Calendar.MONTH, Calendar.LONG, Locale.getDefault());
		TargetMonthTxt.setText(month);
		
		listView = (ListView) findViewById(R.id.listViewForOutletAccount);
		
		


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

			Intent idd = new Intent(SO_Target_ListActivity.this, SO_AccountActivity.class);
			startActivity(idd);
			finish();
		}

		else if(v.getId()==R.id.btn_home){ 
			Intent intent = new Intent(SO_Target_ListActivity.this, MainActivity.class);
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

			intent = new Intent(SO_Target_ListActivity.this, SO_TargetActivity.class);
			startActivity(intent);
			finish();  
			break;

		case 1:
			intent = new Intent(SO_Target_ListActivity.this, SO_Monthly_Outlet_CoverageTargetActivity.class);
			startActivity(intent);
			finish();  
			break;
	

			case 2:
			intent = new Intent(SO_Target_ListActivity.this, SO_Monthly_Effective_CallTargetActivity.class);
			startActivity(intent);
			finish();  
			break;
			
			case 3:
			intent = new Intent(SO_Target_ListActivity.this, SO_Monthly_Session_TargetActivity.class);
			startActivity(intent);
			finish();  
			break;

		default:
			break;
		}
	}


	@Override
	public boolean onKeyDown(int keyCode, KeyEvent event) {
		// TODO Auto-generated method stub
		if(keyCode==KeyEvent.KEYCODE_BACK)
		{
			Intent idd = new Intent(SO_Target_ListActivity.this, SO_AccountActivity.class);
			startActivity(idd);
			finish();
			return true;
		}
		return super.onKeyDown(keyCode, event);

	}
}
