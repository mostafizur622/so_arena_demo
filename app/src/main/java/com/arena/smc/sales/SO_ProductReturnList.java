package com.arena.smc.sales;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;

import com.arena.smc.adaper.AdapterForProductReturnList;
import com.arena.smc.adaper.AdpaterForProductReturn;
import com.arena.smc.adaper.CustomOutletAdapter_ForProductReturn;
import com.arena.smc.adaper.ProductNameForAddVehicleAdaper;
import com.arena.smc.util.ParentActivity;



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

public class SO_ProductReturnList extends ParentActivity implements OnClickListener,OnItemClickListener{

	private Button btnBack, btnHome;
	TextView HeaderTitleTv, CodeNoTv;

	Button buttonAdd, SaveBtn;
	ArrayList<HashMap<String, String>> ItemListFromDB = new ArrayList<HashMap<String, String>>();

	

	ArrayList<String> ProductCategoryID=new ArrayList<String>();
	ArrayList<String> ProductCategoryName=new ArrayList<String>();
	String _ProductCategoryID;
	Spinner spProductCategory;

	DatabaseHandler db;
	AdapterForProductReturnList adapter;
	
	
	ArrayList<HashMap<String,String>> returnList= new ArrayList<HashMap<String,String>>();

	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		requestWindowFeature(Window.FEATURE_NO_TITLE);
		setContentView(R.layout.product_return_list);

		TextView txtUser=(TextView)findViewById(R.id.txtUser);
		txtUser.setText(getPreference("UserName"));
		
		db=new DatabaseHandler(this);
		
		HeaderTitleTv = (TextView)findViewById(R.id.txtTitleName);
		CodeNoTv = (TextView)findViewById(R.id.txtSOCode);
		HeaderTitleTv.setText("Product Return List");
		CodeNoTv.setText(getPreference("SO"));

		spProductCategory = (Spinner)findViewById(R.id.spProductCategory);
		initiateButtons(btnBack, R.id.btn_back);
		initiateButtons(btnHome, R.id.btn_home); 


		DisplayMetrics dm = new DisplayMetrics();
		getWindowManager().getDefaultDisplay().getMetrics(dm);
		int width=dm.widthPixels/20;

		
		String query="SELECT * FROM product_returns GROUP BY challan_no";
		Cursor c=db.rawQuery(query);
       if(c!=null)
       {
    	   if(c.moveToFirst())
    	   {
    		   do{
    			   HashMap<String,String> map=new HashMap<String,String>();
    			   map.put("challan_no", c.getString(c.getColumnIndex("challan_no")));
    			   map.put("challan_date", c.getString(c.getColumnIndex("challan_date")));
    			   map.put("product_id", c.getString(c.getColumnIndex("product_id")));
    			   map.put("quantity", c.getString(c.getColumnIndex("quantity")));
    			   map.put("unit", c.getString(c.getColumnIndex("unit")));
    			   map.put("batch_no", c.getString(c.getColumnIndex("batch_no")));
    			   map.put("expire_date", c.getString(c.getColumnIndex("expire_date")));
    			   map.put("isPushed", c.getString(c.getColumnIndex("isPushed")));
    			   
    			   returnList.add(map);
  		   }while(c.moveToNext());
    	   }
       }
		ListView ll=(ListView)findViewById(R.id.listView1);
		adapter= new AdapterForProductReturnList(SO_ProductReturnList.this, returnList);
		ll.setAdapter(adapter);

	}
		
		







	@Override
	public boolean onKeyDown(int keyCode, KeyEvent event) {
		// TODO Auto-generated method stub
		if(keyCode==KeyEvent.KEYCODE_BACK)
		{
			Intent idd = new Intent(SO_ProductReturnList.this, SO_AccountActivity.class);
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

			Intent idd = new Intent(SO_ProductReturnList.this, SO_AccountActivity.class);
			startActivity(idd);
			finish();
		}

		else if(v.getId()==R.id.btn_home){ 
			Intent intent = new Intent(SO_ProductReturnList.this, MainActivity.class);
			startActivity(intent);
			finish();  
		}

	}


	@Override
	public void onItemClick(AdapterView<?> arg0, View arg1, int arg2, long arg3) {
		// TODO Auto-generated method stub

	}


}
