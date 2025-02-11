package com.arena.smc.sales;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;

import com.arena.smc.adaper.AdapterForProductReturnDetails;
import com.arena.smc.adaper.AdpaterForProductReturn;
import com.arena.smc.adaper.CustomOutletAdapter_ForProductReturn;
import com.arena.smc.adaper.NCPAdapterForProductReturnDetails;
import com.arena.smc.adaper.ProductNameForAddVehicleAdaper;
import com.arena.smc.util.ParentActivity;
import com.arena.smc.util.TempData;



import android.app.Activity;
import android.app.DatePickerDialog;
import android.app.DatePickerDialog.OnDateSetListener;
import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.View.OnClickListener;
import android.widget.AdapterView;
import android.widget.AdapterView.OnItemClickListener;
import android.widget.AdapterView.OnItemSelectedListener;
import android.widget.ArrayAdapter;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.LinearLayout.LayoutParams;
import android.widget.Toast;

public class NCP_ProductReturnDetailsActivity extends ParentActivity implements OnClickListener,OnItemClickListener{

	private Button btnBack, btnHome;
	TextView HeaderTitleTv, CodeNoTv;

	Button buttonAdd, SaveBtn;
	ArrayList<HashMap<String, String>> ItemListFromDB = new ArrayList<HashMap<String, String>>();
	ArrayList<String> remark_id_list = new ArrayList<>();
	

	ArrayList<String> ProductCategoryID=new ArrayList<String>();
	ArrayList<String> ProductCategoryName=new ArrayList<String>();
	String _ProductCategoryID;
	Spinner spProductCategory,remarkssp;

	DatabaseHandler db;

	EditText etRemarks;
	NCPAdapterForProductReturnDetails adapter;

	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		requestWindowFeature(Window.FEATURE_NO_TITLE);
		setContentView(R.layout.ncp_product_return_list);

		TextView txtUser=(TextView)findViewById(R.id.txtUser);
		txtUser.setText(getPreference("UserName"));
		
		db=new DatabaseHandler(this);
		
		HeaderTitleTv = (TextView)findViewById(R.id.txtTitleName);
		etRemarks = (EditText) findViewById(R.id.etRemarks);
		remarkssp = (Spinner) findViewById(R.id.remarks);
		CodeNoTv = (TextView)findViewById(R.id.txtSOCode);
		HeaderTitleTv.setText("NCP Collections");
		CodeNoTv.setText(getPreference("SO"));

		spProductCategory = (Spinner)findViewById(R.id.spProductCategory);
		initiateButtons(btnBack, R.id.btn_back);
		initiateButtons(btnHome, R.id.btn_home);

		getremarksList();
		DisplayMetrics dm = new DisplayMetrics();
		getWindowManager().getDefaultDisplay().getMetrics(dm);
		int width=dm.widthPixels/20;
		Log.e("MarketID",TempData.MarketID);


		Log.e("NCP PRODUCT RETRUN DEATILS",TempData.RerurnProductDetails.toString());

		Log.e("OUtlet ID from memo!!", "..."+TempData.OutletID);
		adapter = new NCPAdapterForProductReturnDetails(this, TempData.RerurnProductDetails,remark_id_list);
		  ListView listView = (ListView) findViewById(R.id.list);
		  listView.setAdapter(adapter);



	}

	private void getremarksList() {

		ArrayList<String> remark_list = new ArrayList<>();

		Cursor c = db.rawQuery("select * from ncp_remarks_list");
		c.moveToFirst();
		if (c.getCount()>0 && c!=null)
		{
			for (int i=0 ; i<c.getCount() ; i++){

				remark_list.add(c.getString(1));
				remark_id_list.add(c.getString(c.getColumnIndex("remarks_id")));
				c.moveToNext();
			}
		}
		ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(this,R.layout.spinner_text, remark_list);
		dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
		remarkssp.setAdapter(dataAdapter);

		remarkssp.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
			@Override
			public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
				//etRemarks.setText(remark_list.get(i));
			}

			@Override
			public void onNothingSelected(AdapterView<?> adapterView) {

			}
		});



	}


	@Override
	public boolean onKeyDown(int keyCode, KeyEvent event) {
		// TODO Auto-generated method stub
		if(keyCode==KeyEvent.KEYCODE_BACK)
		{
			Intent idd = new Intent(NCP_ProductReturnDetailsActivity.this, SO_ProductReturnActivity.class);
			idd.putExtra("From", "NCP");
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

			Intent idd = new Intent(NCP_ProductReturnDetailsActivity.this, SO_ProductReturnActivity.class);
			idd.putExtra("From", "NCP");
			startActivity(idd);
			finish();
		}

		else if(v.getId()==R.id.btn_home){ 
			Intent intent = new Intent(NCP_ProductReturnDetailsActivity.this, MainActivity.class);
			startActivity(intent);
			finish();  
		}

	}


	@Override
	public void onItemClick(AdapterView<?> arg0, View arg1, int arg2, long arg3) {
		// TODO Auto-generated method stub

	}


}
