package com.arena.smc.sales;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;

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
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.LinearLayout.LayoutParams;

public class SO_ClaimListEditActivity extends ParentActivity implements OnClickListener{

	private Button btnBack, btnHome;
	TextView HeaderTitleTv, CodeNoTv;

	Button buttonLogin;
	ArrayList<HashMap<String, String>> ItemListFromDB = new ArrayList<HashMap<String, String>>();

	ListView list;
	ListAdapter adapterProductReceive12;

	

	
	
	DatabaseHandler db;

	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		requestWindowFeature(Window.FEATURE_NO_TITLE);
		setContentView(R.layout.so_claim_list);
		
		db=new DatabaseHandler(this);

		TextView txtUser=(TextView)findViewById(R.id.txtUser);
		txtUser.setText(getPreference("UserName"));

		
		HeaderTitleTv = (TextView)findViewById(R.id.txtTitleName);
		CodeNoTv = (TextView)findViewById(R.id.txtSOCode);
		HeaderTitleTv.setText("Claim List");
		CodeNoTv.setText(getPreference("SO"));

		
		initiateButtons(btnBack, R.id.btn_back);
		initiateButtons(btnHome, R.id.btn_home); 


		DisplayMetrics dm = new DisplayMetrics();
		getWindowManager().getDefaultDisplay().getMetrics(dm);
		int width=dm.widthPixels/20;


		LinearLayout layout = (LinearLayout)findViewById(R.id.layoutBg);
		LayoutParams params = new LayoutParams(LayoutParams.MATCH_PARENT,LayoutParams.MATCH_PARENT);            
		params.setMargins(width, 0, width, 0); 
		layout.setLayoutParams(params);


		Viewdata();


	}

	private void Viewdata()
	{
		ItemListFromDB.clear();
		list = (ListView)findViewById(R.id.list);

	
			Cursor c =db.rawQuery("SELECT * FROM claims GROUP BY claim_id ORDER BY claim_id DESC");
			if (c != null) {
			if (c.moveToFirst()) {
				do {
					
					String challan_no = c.getString(c.getColumnIndex("challan_no"));
					String claim_id = c.getString(c.getColumnIndex("claim_id"));
					String claim_type = c.getString(c.getColumnIndex("claim_type"));
					String product_id = c.getString(c.getColumnIndex("product_id"));
					String quantity = c.getString(c.getColumnIndex("quantity"));
					String claim_date = c.getString(c.getColumnIndex("claim_date"));
					String status = c.getString(c.getColumnIndex("status"));

					Log.e("--------------","----------------claim_date "+claim_date);

					HashMap<String, String> product_list_map = new HashMap<String, String>();

					product_list_map.put("challan_no",challan_no);
					product_list_map.put("claim_id",claim_id);
					product_list_map.put("claim_type",claim_type);
					product_list_map.put("product_id",product_id);
					product_list_map.put("quantity",quantity);
					product_list_map.put("claim_date",claim_date);
					product_list_map.put("status",status);
				
					ItemListFromDB.add(product_list_map);


				} while (c.moveToNext());
			}


		}

		adapterProductReceive12=new ListAdapter(ItemListFromDB, this);

		list.setAdapter(adapterProductReceive12);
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
				vi = inflater.inflate(R.layout.so_claim_list_row, null);

			viewHolder = new ViewHolder();

			viewHolder.challan_NoTv = (TextView) vi.findViewById(R.id.ChallanNotxt);
			viewHolder.claim_dateTv = (TextView) vi.findViewById(R.id.Claim_datetxt);
			viewHolder.statusTv = (TextView) vi.findViewById(R.id.statustxt);
			viewHolder.ClaimIDTv = (TextView) vi.findViewById(R.id.ClaimIDtxt);
			viewHolder.Action = (ImageView) vi.findViewById(R.id.ViewBtn);
			viewHolder.Action2 = (ImageView) vi.findViewById(R.id.ViewBtn2);
			
			viewHolder.Action.setVisibility(View.GONE);
			viewHolder.Action2.setVisibility(View.VISIBLE);

			final HashMap<String, String> map = itemListFromDB5.get(position);

			final String _challan_no = map.get("challan_no");
			final String _claim_id = map.get("claim_id");
			final String _claim_type = map.get("claim_type");
			final String _product_id = map.get("product_id");
			final String _quantity = map.get("quantity");
			final String _claim_date = map.get("claim_date");
			final String _status = map.get("status");

			Log.e("-------------_claim_date:-------------", _claim_date);

			viewHolder.challan_NoTv.setText(_challan_no);
			viewHolder.claim_dateTv.setText(DateFormatedConverter(_claim_date));
			viewHolder.ClaimIDTv.setText(_claim_id);
			viewHolder.statusTv.setText(_status);
			
			viewHolder.Action2.setOnClickListener(new OnClickListener() {

				@Override
				public void onClick(View v) {
                    
					TempData.claimID=_claim_id;
					TempData.ChallanNo=_challan_no;
					Intent idn =new Intent(SO_ClaimListEditActivity.this, SO_AddVehicleStoctActivity.class);
					idn.putExtra("Name", "ClaimEdit");

					startActivity(idn);
					finish();

				}
			});
			
			
		


			return vi;
		}

	}
	private class ViewHolder {
		TextView challan_NoTv;
		TextView claim_dateTv;
		TextView ClaimIDTv;
		TextView statusTv;
		ImageView Action, Action2;
	
	}



	@Override
	public boolean onKeyDown(int keyCode, KeyEvent event) {
		// TODO Auto-generated method stub
		if(keyCode==KeyEvent.KEYCODE_BACK)
		{
			Intent idd = new Intent(SO_ClaimListEditActivity.this, SO_AccountEditAllActivity.class);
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

			Intent idd = new Intent(SO_ClaimListEditActivity.this, SO_AccountEditAllActivity.class);
			startActivity(idd);
			finish();
		}

		else if(v.getId()==R.id.btn_home){ 
			Intent intent = new Intent(SO_ClaimListEditActivity.this, MainActivity.class);
			startActivity(intent);
			finish();  
		}

		

	}







	
}
