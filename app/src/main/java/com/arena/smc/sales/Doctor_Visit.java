package com.arena.smc.sales;

import java.util.ArrayList;
import java.util.List;

import com.arena.smc.util.ParentActivity;
import com.arena.smc.util.TempData;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.view.KeyEvent;
import android.view.View;
import android.view.Window;
import android.view.View.OnClickListener;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.AdapterView.OnItemClickListener;
import android.widget.LinearLayout.LayoutParams;




public class Doctor_Visit extends ParentActivity implements  OnClickListener, OnItemClickListener{

	public static final String[] titles = new String[] { "New Visit", 
		"Doctor Visit History","New Doctor Registration","Doctor Registration List"
	};

	public static final Integer[] images = { R.drawable.ic_launcher,R.drawable.ic_launcher
		,R.drawable.ic_launcher,R.drawable.ic_launcher};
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

		TextView txtUser=(TextView)findViewById(R.id.txtUser);
		txtUser.setText(getPreference("UserName"));

		HeaderTitleTv = (TextView)findViewById(R.id.txtTitleName);
		CodeNoTv = (TextView)findViewById(R.id.txtSOCode);
		HeaderTitleTv.setText("Doctor Visit");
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





	@Override
	public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
		// TODO Auto-generated method stub
		Intent intent;

		switch (position) {
		case 0:

			savePreference("DoctorNamePosition", "NO PREFERENCE");
			savePreference("PharmacyPosition", "NO PREFERENCE");
			savePreference("ChamberClinicPosition", "NO PREFERENCE");
			savePreference("MarketIdPosition", "NO PREFERENCE");
			TempData.SampleProductList.clear();
			TempData.GiftProductList.clear();
			TempData.TotalProductList.clear();
			TempData.ProductQuantity.clear();
			TempData.chxSelected.clear();
			TempData.SESSION_SCREEN = "Doctor_Screen";
			intent = new Intent(Doctor_Visit.this, Doctor_Visit_Add.class);
			startActivity(intent);
			finish();  
			break;

		case 1:
			intent = new Intent(Doctor_Visit.this, Docor_Visit_History.class);
			startActivity(intent);
			finish();  
			break;
	
		case 2:
			intent = new Intent(Doctor_Visit.this, DoctorRegistration.class);
			startActivity(intent);
			finish();  
			break;
			
		case 3:
			intent = new Intent(Doctor_Visit.this, Docor_Regi_History_List.class);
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
			Intent idd = new Intent(Doctor_Visit.this, MainActivity.class);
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

			Intent idd = new Intent(Doctor_Visit.this, MainActivity.class);
			startActivity(idd);
			finish();
		}

		else if(v.getId()==R.id.btn_home){ 
			Intent intent = new Intent(Doctor_Visit.this, MainActivity.class);
			startActivity(intent);
			finish();  
		}

	}
}

