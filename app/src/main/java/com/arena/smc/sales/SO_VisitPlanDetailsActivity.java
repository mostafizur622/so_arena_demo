package com.arena.smc.sales;

import java.util.ArrayList;
import java.util.HashMap;

import com.arena.smc.adaper.Market_Name_Adapter;
import com.arena.smc.adaper.ProductNameForAddVehicleDeatils;
import com.arena.smc.util.ParentActivity;

import android.app.Activity;
import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.Window;
import android.widget.AdapterView;
import android.widget.AdapterView.OnItemClickListener;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.SimpleCursorAdapter;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.AdapterView.OnItemSelectedListener;
import android.widget.LinearLayout.LayoutParams;

public class SO_VisitPlanDetailsActivity extends ParentActivity implements OnClickListener{
	
	private Button btnBack, btnHome;
	TextView HeaderTitleTv, CodeNoTv;
	
	Market_Name_Adapter Adapter;
	
	ArrayList<HashMap<String, String>> ItemListFromDB = new ArrayList<HashMap<String, String>>();
	
	
	String _VisitDayDate;
	String _market_id, _market_Name;

	
	
	ListView listVieVisitMarket;
	SimpleCursorAdapter adapter;
	TextView MarketMameTv;
	
	DatabaseHandler db;
	
	
	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		requestWindowFeature(Window.FEATURE_NO_TITLE);
		setContentView(R.layout.so_visit_plan_details);
		
		db=new DatabaseHandler(this);
		
		TextView txtUser=(TextView)findViewById(R.id.txtUser);
		txtUser.setText(getPreference("UserName"));

		Bundle b = getIntent().getExtras();
		_market_id = b.getString("market_ID");
		_market_Name = b.getString("market_Name");
		
		DisplayMetrics dm = new DisplayMetrics();
		getWindowManager().getDefaultDisplay().getMetrics(dm);
		int width=dm.widthPixels/15;
		
		
		LinearLayout layout = (LinearLayout)findViewById(R.id.layoutBg);
		LayoutParams params = new LayoutParams(LayoutParams.MATCH_PARENT,LayoutParams.MATCH_PARENT);            
		params.setMargins(width, 0, width, 0); 
		layout.setLayoutParams(params);
		
		MarketMameTv = (TextView)findViewById(R.id.MarketMameTv);
		HeaderTitleTv = (TextView)findViewById(R.id.txtTitleName);
		CodeNoTv = (TextView)findViewById(R.id.txtSOCode);
		HeaderTitleTv.setText("Visit Plan Details");
		CodeNoTv.setText(getPreference("SO"));
		
		initiateButtons(btnBack, R.id.btn_back);
		initiateButtons(btnHome, R.id.btn_home); 
		
		MarketMameTv.setText("Market Name: "+_market_Name);
		
		listVieVisitMarket = (ListView)findViewById(R.id.list);
		
		Cursor c1 =db.rawQuery("SELECT * FROM outlets where isDeactivated='0' and market_id="+"'"+_market_id+"'");

		 adapter = new SimpleCursorAdapter(SO_VisitPlanDetailsActivity.this, R.layout.so_visit_plan_details_row, c1 , new String[]{"outlet_name","outlet_id","address","mobile"},
				 new int[]{R.id.OutletName,R.id.OutletID,R.id.address,R.id.phone});
		 listVieVisitMarket.setAdapter(adapter);
	
	}
	
	
	@Override
	public boolean onKeyDown(int keyCode, KeyEvent event) {
		// TODO Auto-generated method stub
		if(keyCode==KeyEvent.KEYCODE_BACK)
		{
			Intent idd = new Intent(SO_VisitPlanDetailsActivity.this, SO_VisitPlanActivity.class);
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

			Intent idd = new Intent(SO_VisitPlanDetailsActivity.this, SO_VisitPlanActivity.class);
			startActivity(idd);
			finish();
		}

		else if(v.getId()==R.id.btn_home){ 
			Intent intent = new Intent(SO_VisitPlanDetailsActivity.this, MainActivity.class);
			startActivity(intent);
			finish();  
		}
		
		

	}


}
