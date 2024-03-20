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

import java.util.ArrayList;
import java.util.List;

public class ReportList extends ParentActivity implements OnClickListener, OnItemClickListener {

	public static final String[] titles = new String[] { "Sales report",
		"Bonus party report","Gift item issue report","Product wise sales report","Product wise sales Bonus report","Product wise Chalan report","Outlet Visit report","Product wise Memo Search","Ncp Memo Report"};

	public static final Integer[] images = { R.drawable.ic_launcher, R.drawable.ic_launcher, R.drawable.ic_launcher, R.drawable.ic_launcher, R.drawable.ic_launcher, R.drawable.ic_launcher,
			R.drawable.ic_launcher,R.drawable.ic_launcher,R.drawable.ic_launcher};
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

		HeaderTitleTv.setText("Reports");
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
				startActivity(new Intent(ReportList.this, MainActivity.class));
				finish();
			}
		});
		
		btn_back.setOnClickListener(new OnClickListener() {
			
			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub
				startActivity(new Intent(ReportList.this, MainActivity.class));
				finish();
	
			}
		});
		

		
		LinearLayout layout = (LinearLayout)findViewById(R.id.layoutListview);
		LayoutParams params = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT);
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
		
		if(v.getId()== R.id.btn_back)
		{

			Intent idd = new Intent(ReportList.this, MainActivity.class);
			startActivity(idd);
			finish();
		}

		else if(v.getId()== R.id.btn_home){
			Intent intent = new Intent(ReportList.this, MainActivity.class);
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

			 savePreference("FromDate", "NO PREFERENCE");
			 savePreference("ToDate", "NO PREFERENCE");
			 savePreference("OutletIDSave", "NO PREFERENCE");
			intent = new Intent(ReportList.this, ReportSalesReport.class);
			startActivity(intent);
			finish();  
			break;

		case 1:
			intent = new Intent(ReportList.this, BonusPartyActivity.class);
			startActivity(intent);
			finish();  
			break;
	

			case 2:
			intent = new Intent(ReportList.this, ReportGiftItemIssueReport.class);
			startActivity(intent);
			finish();  
			break;
			case 3:
			intent = new Intent(ReportList.this, ReportDailySalesReport.class);
			startActivity(intent);
			finish();  
			break;

			case 4:
				intent = new Intent(ReportList.this, ReportDailyBonusSalesReport.class);
				startActivity(intent);
				finish();
				break;

			case 5:
				intent = new Intent(ReportList.this, Product_Wise_Challan_report.class);
				startActivity(intent);
				finish();
				break;

			case 6:
				intent = new Intent(ReportList.this, Outlet_visit_info_report.class);
				startActivity(intent);
				finish();
				break;

			case 7:
				intent = new Intent(ReportList.this, Product_Wise_Memo_Search.class);
				startActivity(intent);
				finish();
				break;
			case 8:
				intent = new Intent(ReportList.this, NcpMemoActivity.class);
				startActivity(intent);
				finish();
				break;

		}
	}


	@Override
	public boolean onKeyDown(int keyCode, KeyEvent event) {
		// TODO Auto-generated method stub
		if(keyCode== KeyEvent.KEYCODE_BACK)
		{
			Intent idd = new Intent(ReportList.this, MainActivity.class);
			startActivity(idd);
			finish();
			return true;
		}
		return super.onKeyDown(keyCode, event);

	}
}
