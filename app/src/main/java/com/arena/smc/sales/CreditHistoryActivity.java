package com.arena.smc.sales;

import java.util.ArrayList;
import java.util.HashMap;

import com.arena.smc.util.ParentActivity;



import android.os.Bundle;
import android.app.Activity;
import android.content.Intent;
import android.database.Cursor;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.View;
import android.view.ViewGroup;
import android.view.View.OnClickListener;
import android.view.Window;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.LinearLayout.LayoutParams;

public class CreditHistoryActivity extends ParentActivity implements  OnClickListener{
	
	Button buttonLogin;
	ArrayList<HashMap<String, String>> ItemListFromDB = new ArrayList<HashMap<String, String>>();

	ListView list;
	ListAdapter adapterMarketUpload;
	
	private Button btnBack, btnHome;
	TextView HeaderTitleTv, CodeNoTv;
	
	DatabaseHandler db;
	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		requestWindowFeature(Window.FEATURE_NO_TITLE);
		setContentView(R.layout.credit_history);
		db=new DatabaseHandler(this);
				
		TextView txtUser=(TextView)findViewById(R.id.txtUser);
		txtUser.setText(getPreference("UserName"));


		DisplayMetrics dm = new DisplayMetrics();
		getWindowManager().getDefaultDisplay().getMetrics(dm);
		int width=dm.widthPixels/15;
		
		
		LinearLayout layout = (LinearLayout)findViewById(R.id.layoutBg);
		LayoutParams params = new LayoutParams(LayoutParams.MATCH_PARENT,LayoutParams.MATCH_PARENT);            
		params.setMargins(width, 0, width, 0); 
		layout.setLayoutParams(params);
		
		HeaderTitleTv = (TextView)findViewById(R.id.txtTitleName);
		CodeNoTv = (TextView)findViewById(R.id.txtSOCode);
		HeaderTitleTv.setText("Credit Collection");
		CodeNoTv.setText(getPreference("FiscalYearID"));
		initiateButtons(btnBack, R.id.btn_back);
		initiateButtons(btnHome, R.id.btn_home); 
		
		
		
		list = (ListView)findViewById(R.id.list);

		Log.e("prefOutletid",getPreference("FiscalYearID"));
		
		Cursor c = db.rawQuery("SELECT * FROM credit_collections where outlet_id="+"'"+getPreference("FiscalYearID")+"' AND due_amount!='0.0' ORDER BY _id desc");
		Log.e("Credit:", "SELECT * FROM credit_collections where outlet_id="+"'"+getPreference("FiscalYearID")+"' AND due_amount!='0.0' ORDER BY _id desc");
		
		Log.e("count", ""+c.getCount());
		if (c != null) {
			if (c.moveToFirst()) {
				do {
					
					
					/*credit_collection_list_table.add("outlet_id");
					credit_collection_list_table.add("memo_no");
					credit_collection_list_table.add("memo_value");
					credit_collection_list_table.add("collect_date");
					credit_collection_list_table.add("inst_type");*/
					 
					String outlet_id = c.getString(c.getColumnIndex("outlet_id"));
					String date = c.getString(c.getColumnIndex("date"));
					String memo_no = c.getString(c.getColumnIndex("memo_no"));
					String memo_value = String.valueOf(c.getDouble(c.getColumnIndex("memo_value")));
					String collect_date = c.getString(c.getColumnIndex("collect_date"));
//					String inst_type = c.getString(c.getColumnIndex("inst_type"));
					
//					Log.e("****************", "&&&&==============&&&&"+_ProductCategoryID+"     "+product_id+"------------"+product_name+"--bool"+boolean12);
					
//					 Product product = new Product(product_id, product_name, bool);
					 
					 HashMap<String, String> product_list_map = new HashMap<String, String>();
					 
					 product_list_map.put("outlet_id",outlet_id);
					 product_list_map.put("date",DateFormatedConverter(date));
					 product_list_map.put("memo_no",memo_no);
					 product_list_map.put("memo_value",memo_value);
					 product_list_map.put("collect_date",collect_date);
					 product_list_map.put("due_amount",String.valueOf(c.getDouble(c.getColumnIndex("due_amount"))));
					 product_list_map.put("paid_amount",c.getString(c.getColumnIndex("paid_amount")));
					 Log.e("paid_amount","....."+c.getString(c.getColumnIndex("paid_amount")));
					 Log.e("Credit_details",product_list_map.toString());

//					 product_list_map.put("inst_type",inst_type);

					Log.e("productList",product_list_map.toString());
					 ItemListFromDB.add(product_list_map);
				
					
				} while (c.moveToNext());
			}
			
			
		}
		
		adapterMarketUpload=new ListAdapter(ItemListFromDB, this);

		list.setAdapter(adapterMarketUpload);
	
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
			Intent idd = new Intent(CreditHistoryActivity.this, OutletAccountActivity.class);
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

			Intent idd = new Intent(CreditHistoryActivity.this, OutletAccountActivity.class);
			startActivity(idd);
			finish();
		}

		else if(v.getId()==R.id.btn_home){ 
			Intent intent = new Intent(CreditHistoryActivity.this, MainActivity.class);
			startActivity(intent);
			finish();  
		}
	}
	
	
	private class ListAdapter extends BaseAdapter {


		LayoutInflater inflater;
		ViewHolder viewHolder;
		Activity activity;
		ArrayList<HashMap<String, String>> itemListFromDB5;
		public ListAdapter(ArrayList<HashMap<String, String>> itemListFromDB12,  Activity act) {
			// TODO Auto-generated constructor stub

			inflater = LayoutInflater.from(getBaseContext());
			this.itemListFromDB5 =itemListFromDB12;
			this.activity = act;
		}

		@Override
		public int getCount() {
			return itemListFromDB5.size();
		}

		@Override
		public Object getItem(int position) {
			return position;
		}

		@Override
		public long getItemId(int position) {
			return position;
		}



		@Override
		public View getView(final int position, View convertView, ViewGroup parent) {
			View vi=convertView;
			if(convertView==null)
				vi = inflater.inflate(R.layout.credit_history_row, null);

			viewHolder = new ViewHolder();

			viewHolder.dateTv = (TextView) vi.findViewById(R.id.txtDale);
			viewHolder.memo_noTv = (TextView) vi.findViewById(R.id.txtMemoNo);
			viewHolder.memo_valueTv = (TextView) vi.findViewById(R.id.txtMemoValue);
			viewHolder.col_dateTv = (TextView) vi.findViewById(R.id.txtCallDate);
			viewHolder.Action = (ImageView) vi.findViewById(R.id.ActionBtn);
			

			 /*product_list_map.put("date",date);
			 product_list_map.put("memo_no",memo_no);
			 product_list_map.put("memo_value",memo_value);
			 product_list_map.put("collect_date",collect_date);
			 product_list_map.put("inst_type",inst_type);*/

			 final HashMap<String, String> map = itemListFromDB5.get(position);
			 
			 final String _outlet_id = map.get("outlet_id");
			 final String _date = map.get("date");
			 final String _memo_no = map.get("memo_no");
			 final String _memo_value = map.get("memo_value");
			 final String _collect_date = map.get("collect_date");
			 final String due_amount = map.get("due_amount");
			 final String paid_amount = map.get("paid_amount");
			 
			 Log.e("paid_amount", ""+paid_amount);
			 Log.e("due_amount", ""+due_amount);
  
		     viewHolder.dateTv.setText(_date);
		     viewHolder.memo_noTv.setText(_memo_no);
		     viewHolder.memo_valueTv.setText(_memo_value);
		     viewHolder.col_dateTv.setText(map.get("due_amount"));
		    
		     viewHolder.Action.setOnClickListener(new OnClickListener() {

				@Override
				public void onClick(View v) {
					 Intent idn =new Intent(CreditHistoryActivity.this, CreditHistoryPayActivity.class);
					 idn.putExtra("outlet_id", _outlet_id);
					 idn.putExtra("date", _date);
					 idn.putExtra("memo_no", _memo_no);
					 idn.putExtra("memo_value", _memo_value);
					 idn.putExtra("collect_date", _collect_date);
					 idn.putExtra("due_amount", due_amount);
					 idn.putExtra("paid_amount", paid_amount);
	
					 startActivity(idn);
					 finish();
				}
			});



			
			return vi;
		}

	}
	private class ViewHolder {
		TextView dateTv;
		TextView memo_noTv;
		TextView memo_valueTv;
		TextView col_dateTv;
//		TextView memo_valueTv;
		ImageView Action;
		
	}
	
}
