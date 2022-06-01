package com.arena.smc.sales;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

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
import android.widget.TextView;
import android.widget.AdapterView.OnItemClickListener;

public class OutletAccountDetailsActivity extends ParentActivity implements  OnClickListener, OnItemClickListener{

	public static final String[] titles = new String[] { "GPS Update", 
		"View Last Memo","Sales Memo","Credit Collection","Collected List","Product Return"
	};

	public static final Integer[] images = { R.drawable.ic_launcher, 
		R.drawable.ic_launcher,R.drawable.ic_launcher,R.drawable.ic_launcher,R.drawable.ic_launcher,
		R.drawable.ic_launcher
	};
	private ListView listView;
	private List<RowItem> rowItems;

	private Button btnBack, btnHome;
	TextView HeaderTitleTv, CodeNoTv;


	String Distributor_Id="",RSO_Id="",RSO_Code="";
	public static final String MyPREFERENCES = "MyPrefs" ;
	SharedPreferences sharedpreferences;
	
	ArrayList<HashMap<String, String>> list;
	CustomOutletAdapter radioAdapter;

	@Override 
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		requestWindowFeature(Window.FEATURE_NO_TITLE);
		setContentView(R.layout.outlet_account_details);

		TextView txtUser=(TextView)findViewById(R.id.txtUser);
		txtUser.setText(getPreference("UserName"));

		DisplayMetrics dm = new DisplayMetrics();
		getWindowManager().getDefaultDisplay().getMetrics(dm);
		int width=dm.widthPixels/15;
		
		
		LinearLayout layout = (LinearLayout)findViewById(R.id.layoutListview);
		LayoutParams params = new LayoutParams(LayoutParams.MATCH_PARENT,LayoutParams.MATCH_PARENT);            
		params.setMargins(width, 0, width, 0); 
		layout.setLayoutParams(params);
		
		Log.e("~~~~~~~~~~~~~~~~~~~~~~~~~~", "~~~~~~~~~~~~~~~~~~~~~~~~~~"+getPreference("OutletCode"));
		
		listView = (ListView) findViewById(R.id.listViewForOutletAccount);
		
		HeaderTitleTv = (TextView)findViewById(R.id.txtTitleName);
		CodeNoTv = (TextView)findViewById(R.id.txtSOCode);
		HeaderTitleTv.setText("Retailer Dashboard");
		CodeNoTv.setText(getPreference("FiscalYearID"));
		
		initiateButtons(btnBack, R.id.btn_back);
		initiateButtons(btnHome, R.id.btn_home); 


		
		list = new ArrayList<HashMap<String, String>>();
//		rowItems = new ArrayList<RowItem>();


		for (int i = 0; i < titles.length; i++) {
		/*	RowItem item = new RowItem(images[i], titles[i]);
			rowItems.add(item);*/
			
			HashMap<String, String> rmap = new HashMap<String, String>();
			rmap.put("ItemName", titles[i]);
			list.add(rmap);
		}

		
		radioAdapter = new CustomOutletAdapter( OutletAccountDetailsActivity.this, list);
		listView.setAdapter(radioAdapter); 
		listView.setOnItemClickListener(this);


		/*HomeBtn.setOnClickListener(new OnClickListener() {

			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub

				Intent idn = new Intent(OutletAccountDetailsActivity.this,DashboardActivity.class);
				startActivity(idn);
				finish();
			}
		});
		
		BackBtn.setOnClickListener(new OnClickListener() {

			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub

				Intent idn = new Intent(OutletAccountDetailsActivity.this,DashboardActivity.class);
				startActivity(idn);
				finish();
			}
		});*/

	}



	@Override
	public void onClick(View v) {
		// TODO Auto-generated method stub

		if(v.getId()==R.id.btn_back)
		{

			Intent idd = new Intent(OutletAccountDetailsActivity.this, OutletAccountActivity.class);
			startActivity(idd);
			finish();
		}

		else if(v.getId()==R.id.btn_home){ 
			Intent intent = new Intent(OutletAccountDetailsActivity.this, MainActivity.class);
			startActivity(intent);
			finish();  
		}
	}

	public void initiateButtons(Button btn, int id)
	{ 
		btn = (Button) findViewById(id);
		btn.setOnClickListener((OnClickListener) this);  
	}


	@Override
	public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
		// TODO Auto-generated method stub
		Intent intent;

		switch (position) {
		case 0:

			intent = new Intent(OutletAccountDetailsActivity.this, GPSUpdated.class);
			startActivity(intent);
			finish();  
			break;

		case 1:
			intent = new Intent(OutletAccountDetailsActivity.this, LastLiftingActivity.class);
			startActivity(intent);
			finish();  
			break;
		case 2:
			intent = new Intent(OutletAccountDetailsActivity.this, SalesOrderActivity.class);
			startActivity(intent);
			finish();  
			break;

			case 3:
			intent = new Intent(OutletAccountDetailsActivity.this, CreditHistoryActivity.class);
			startActivity(intent);
			finish();  
			break;

		case 4:
			intent = new Intent(OutletAccountDetailsActivity.this, CollectedListActivity.class);
			startActivity(intent);
			finish();  
			break;
		case 5:
			intent = new Intent(OutletAccountDetailsActivity.this, MarketProductReturnActivity.class);
			startActivity(intent);
			finish();  
			break;
		/*case 5:
			intent = new Intent(OutletAccountDetailsActivity.this, RSO_Commissions_Activity.class);
			startActivity(intent);
			finish();  
			break;
		case 6:
			intent = new Intent(OutletAccountDetailsActivity.this, Market_Photo_upload_Activation.class);
			startActivity(intent);
			finish();  
			break;
		case 7:
			intent = new Intent(OutletAccountDetailsActivity.this, TopBottom_List_Activity.class);
			startActivity(intent);
			finish();  
			break;

		case 8:
			intent = new Intent(OutletAccountDetailsActivity.this, New_Outlet_Create_Activation.class);
			startActivity(intent);
			finish();  
			break;
			
		case 9:
			intent = new Intent(OutletAccountDetailsActivity.this, Pending_Market_Upload_Activity.class);
			startActivity(intent);
			finish();  
			break;
			
		case 10:
			intent = new Intent(OutletAccountDetailsActivity.this, PendingSMSRequest_Activity.class);
			startActivity(intent);
			finish();  
			break;


		default:
			break;*/
		}
	}


	@Override
	public boolean onKeyDown(int keyCode, KeyEvent event) {
		// TODO Auto-generated method stub
		if(keyCode==KeyEvent.KEYCODE_BACK)
		{
			Intent idd = new Intent(OutletAccountDetailsActivity.this, OutletAccountActivity.class);
			startActivity(idd);
			finish();
			return true;
		}
		return super.onKeyDown(keyCode, event);

	}
}
