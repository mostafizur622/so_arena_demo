package com.arena.smc.sales;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;

import com.arena.smc.adaper.AdapterForSoTargets;
import com.arena.smc.util.ParentActivity;
import com.google.gson.Gson;

import android.app.Activity;
import android.app.DatePickerDialog;
import android.app.DatePickerDialog.OnDateSetListener;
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
import android.widget.AdapterView.OnItemSelectedListener;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.SimpleCursorAdapter;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.LinearLayout.LayoutParams;

import static com.arena.smc.util.TempData.BPbonus_product;

public class SO_TargetActivity extends ParentActivity implements  OnClickListener{

	private Button btnBack, btnHome,SearchBtn;
	TextView HeaderTitleTv, CodeNoTv;
	ListView listViewTarget;
	//SimpleCursorAdapter adapter;
	String FromDate,ToDate;
	DatabaseHandler db;
	Spinner spMonth;
	ArrayList<HashMap<String,String>> dateList=new ArrayList<HashMap<String,String>>();
	ArrayList<String> month=new ArrayList<String>();

	AdapterForSoTargets adapter;
	ArrayList<HashMap<String,String>> itemListDB=new ArrayList<HashMap<String,String>>();


	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		requestWindowFeature(Window.FEATURE_NO_TITLE);
		setContentView(R.layout.so_target);

		TextView txtUser=(TextView)findViewById(R.id.txtUser);
		txtUser.setText(getPreference("UserName"));
		db=new DatabaseHandler(this);


		HeaderTitleTv = (TextView)findViewById(R.id.txtTitleName);
		CodeNoTv = (TextView)findViewById(R.id.txtSOCode);
		HeaderTitleTv.setText("SMC Products Target");
		CodeNoTv.setText(getPreference("SO"));

		initiateButtons(btnBack, R.id.btn_back);
		initiateButtons(btnHome, R.id.btn_home);

		listViewTarget = (ListView)findViewById(R.id.list);


		DisplayMetrics dm = new DisplayMetrics();
		getWindowManager().getDefaultDisplay().getMetrics(dm);
		int width=dm.widthPixels/24;


		LinearLayout layout = (LinearLayout)findViewById(R.id.layoutBg);
		LayoutParams params = new LayoutParams(LayoutParams.MATCH_PARENT,LayoutParams.MATCH_PARENT);
		params.setMargins(width, 0, width, 0);
		layout.setLayoutParams(params);

		spMonth=(Spinner)findViewById(R.id.spMonth);

		LastThreeMonth();

		Log.i("dateList_date", new Gson().toJson(dateList));
		Log.i("dateList_month", new Gson().toJson(month));

		for(int i=0;i<dateList.size();i++){
			month.add(dateList.get(i).get("month"));
		}


		ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(this, android.R.layout.simple_spinner_item, month);
		dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
		spMonth.setAdapter(dataAdapter);

		spMonth.setOnItemSelectedListener(new OnItemSelectedListener() {

			@Override
			public void onItemSelected(AdapterView<?> arg0, View arg1,
									   int arg2, long arg3) {
				// TODO Auto-generated method stub
				MSC_Products();
			}

			@Override
			public void onNothingSelected(AdapterView<?> arg0) {
				// TODO Auto-generated method stub

			}
		});
	}


	private void MSC_Products()
	{
		itemListDB.clear();
		int monthID = Integer.parseInt(dateList.get(spMonth.getSelectedItemPosition()).get("id"))+1;
		Cursor c =db.rawQuery("SELECT P.product_name,ST.target_quantity, ST.achieve_quantity, ST.target_amount,ST.achieve_amount FROM sales_targets ST LEFT JOIN products P ON(ST.product_id=P.product_id) WHERE ST.month_id="+monthID);
		if(c.getCount()>0)
		{
			if(c.moveToFirst())
			{
				do{
					HashMap<String,String> map=new HashMap<String,String>();
					map.put("product_name", c.getString(0));
					map.put("target_quantity", ""+c.getDouble(1));
					map.put("achieve_quantity", ""+c.getDouble(2));
					map.put("target_amount", ""+c.getDouble(3));
					map.put("achieve_amount", ""+c.getDouble(4));
					itemListDB.add(map);
				}while(c.moveToNext());
			}
		}

		Log.i("itemListDB__", new Gson().toJson(itemListDB));

		adapter=new AdapterForSoTargets(getApplicationContext(), itemListDB);
		listViewTarget.setAdapter(adapter);
	}

	public void LastThreeMonth()
	{
		int currentMonth = Calendar.getInstance().get(Calendar.MONTH);
		if(currentMonth==0)
		{
			HashMap<String,String> map=new HashMap<String,String>();
			map.put("id", "0");
			map.put("month", theMonth(0));
			dateList.add(map);

			HashMap<String,String> map1=new HashMap<String,String>();
			map1.put("id", "11");
			map1.put("month", theMonth(11));
			dateList.add(map1);

			HashMap<String,String> map2=new HashMap<String,String>();
			map2.put("id", "10");
			map2.put("month", theMonth(10));
			dateList.add(map2);

		}
		if(currentMonth==1)
		{
			HashMap<String,String> map=new HashMap<String,String>();
			map.put("id", "1");
			map.put("month", theMonth(1));
			dateList.add(map);

			HashMap<String,String> map1=new HashMap<String,String>();
			map1.put("id", "0");
			map1.put("month", theMonth(0));
			dateList.add(map1);

			HashMap<String,String> map2=new HashMap<String,String>();
			map2.put("id", "11");
			map2.put("month", theMonth(11));
			dateList.add(map2);

		}

		if(currentMonth>1)
		{
			for(int i=0;i<3;i++)
			{
				int currentMonth1 = Calendar.getInstance().get(Calendar.MONTH)-i;
				HashMap<String,String> map=new HashMap<String,String>();
				map.put("id", ""+currentMonth1);
				map.put("month", theMonth(currentMonth1));
				dateList.add(map);

			}
		}


	}


	public static String theMonth(int month){
		String[] monthNames = {"January", "February", "March", "April", "May", "June", "July", "August", "September", "October", "November", "December"};
		return monthNames[month];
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

			Intent idd = new Intent(SO_TargetActivity.this, SO_Target_ListActivity.class);
			startActivity(idd);
			finish();
		}

		else if(v.getId()==R.id.btn_home){
			Intent intent = new Intent(SO_TargetActivity.this, MainActivity.class);
			startActivity(intent);
			finish();
		}

	}


	@Override
	public boolean onKeyDown(int keyCode, KeyEvent event) {
		// TODO Auto-generated method stub
		if(keyCode==KeyEvent.KEYCODE_BACK)
		{
			Intent idd = new Intent(SO_TargetActivity.this, SO_Target_ListActivity.class);
			startActivity(idd);
			finish();
			return true;
		}
		return super.onKeyDown(keyCode, event);

	}


}
