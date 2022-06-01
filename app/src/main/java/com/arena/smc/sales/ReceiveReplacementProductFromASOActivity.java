package com.arena.smc.sales;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;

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
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.LinearLayout.LayoutParams;

public class ReceiveReplacementProductFromASOActivity extends ParentActivity implements OnClickListener{

	private Button btnBack, btnHome;
	TextView HeaderTitleTv, CodeNoTv;

	Button buttonLogin;
	ArrayList<HashMap<String, String>> ItemListFromDB = new ArrayList<HashMap<String, String>>();

	ListView list;
	ListAdapter adapterProductReceive;
	
	Button FromDateEd,ToDateEd;
	String FromDate,ToDate;
	
	 private DatePickerDialog fromDatePickerDialog;
	    private DatePickerDialog toDatePickerDialog;
	    
	    private SimpleDateFormat dateFormatter;

	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		requestWindowFeature(Window.FEATURE_NO_TITLE);
		setContentView(R.layout.so_receive_product);

		TextView txtUser=(TextView)findViewById(R.id.txtUser);
		txtUser.setText(getPreference("UserName"));

		HeaderTitleTv = (TextView)findViewById(R.id.txtTitleName);
		CodeNoTv = (TextView)findViewById(R.id.txtSOCode);
		HeaderTitleTv.setText("Receive Replacement Product from ASO");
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
		
		
		FromDateEd = (Button)findViewById(R.id.FromDateEd);
		ToDateEd = (Button)findViewById(R.id.ToDateEd);
		
		
		Date today = new Date();  

        Calendar calendar = Calendar.getInstance();  
        calendar.setTime(today);  

        calendar.add(Calendar.MONTH, 1);  
        calendar.set(Calendar.DAY_OF_MONTH, 1);  
        calendar.add(Calendar.DATE, -1);  

        Date lastDayOfMonth = calendar.getTime();  


//		DateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");  
		DateFormat sdf = new SimpleDateFormat("yyyy-MM-dd"); 
		DateFormat sdf3 = new SimpleDateFormat("yyyy-MMM-dd");  
		DateFormat sdf4 = new SimpleDateFormat("dd-MMM-yyyy");  
		System.out.println("Today            : " + sdf.format(today));  
		System.out.println("Last Day of Month: " + sdf.format(lastDayOfMonth));

		String[] parts = sdf.format(lastDayOfMonth).split("-", 3);
		
		String Year = parts[0];  // 004
		String Month = parts[1];  // 004
		
		String[] parts3 = sdf3.format(lastDayOfMonth).split("-", 3);
		
		String Year3 = parts3[0];  // 004
		String Month3 = parts3[1];  // 004




		FromDateEd.setText("01"+"-"+Month3+"-"+Year3);
		FromDate = Year+"-"+Month+"-01";
		ToDateEd.setText(sdf4.format(lastDayOfMonth));
		ToDate = sdf.format(lastDayOfMonth);
	    
	 
		dateFormatter = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
		 setDateTimeField();
		 DataView();
		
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
				vi = inflater.inflate(R.layout.so_received_product_row, null);

			viewHolder = new ViewHolder();

			viewHolder.chalan_dateTv = (TextView) vi.findViewById(R.id.Chanal_datetxt);
			viewHolder.chalan_noTv = (TextView) vi.findViewById(R.id.ChalanNotxt);
			viewHolder.received_dateTv = (TextView) vi.findViewById(R.id.Received_datetxt);
			viewHolder.Action = (ImageView) vi.findViewById(R.id.ViewBtn);
			
			

			 /*
			  * /*product_received_list_table2.add("chalan_date");
				product_received_list_table2.add("received_date");
			product_list_map.put("date",date);
			 product_list_map.put("memo_no",memo_no);
			 product_list_map.put("memo_value",memo_value);
			 product_list_map.put("collect_date",collect_date);
			 product_list_map.put("inst_type",inst_type);*/

			 final HashMap<String, String> map = itemListFromDB5.get(position);
			 
			 final String _chalan_no = map.get("chalan_no");
			 final String _chalan_id = map.get("chalan_id");
			 final String chalan_date = map.get("chalan_date");
			 final String received_date = map.get("received_date");
			
		     
		     viewHolder.chalan_noTv.setText(_chalan_no);
		     viewHolder.chalan_dateTv.setText(chalan_date);
		     viewHolder.received_dateTv.setText(received_date);

			viewHolder.Action.setOnClickListener(new OnClickListener() {

				@Override
				public void onClick(View v) {
				
					
					
					 
					 Intent idn =new Intent(ReceiveReplacementProductFromASOActivity.this, ReceiveReplacementProductFromASO_DetailsActivity.class);
					 Log.e("HHHHHHHHHHHHHHHHHHHHHHH", "HHHHHHHHHHHHHHHHHHHHHHHHHHHHHHH" + _chalan_no);
					 idn.putExtra("chalan_id12", _chalan_id);
					 idn.putExtra("chalan_no12", _chalan_no);
					 idn.putExtra("chalan_date", chalan_date);
					 startActivity(idn);
					 finish();
					
				    
					 
				}
			});



			
			return vi;
		}

	}
	private class ViewHolder {
		TextView chalan_dateTv;
		TextView received_dateTv;
		TextView chalan_noTv;

		ImageView Action;
		
	}
	
	

	@Override
	public boolean onKeyDown(int keyCode, KeyEvent event) {
		// TODO Auto-generated method stub
		if(keyCode==KeyEvent.KEYCODE_BACK)
		{
			Intent idd = new Intent(ReceiveReplacementProductFromASOActivity.this, SO_Product_Return_NCP_ListActivity.class);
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

			Intent idd = new Intent(ReceiveReplacementProductFromASOActivity.this, SO_Product_Return_NCP_ListActivity.class);
			startActivity(idd);
			finish();
		}

		else if(v.getId()==R.id.btn_home){ 
			Intent intent = new Intent(ReceiveReplacementProductFromASOActivity.this, MainActivity.class);
			startActivity(intent);
			finish();  
		}

		if(v == FromDateEd) {
            fromDatePickerDialog.show();
           // MSC_Products();
        } else if(v == ToDateEd) {
            toDatePickerDialog.show();
           
        }    
	}
	
	private void setDateTimeField() {
        FromDateEd.setOnClickListener(this);
        ToDateEd.setOnClickListener(this);
        
        Calendar newCalendar = Calendar.getInstance();
        fromDatePickerDialog = new DatePickerDialog(this, new OnDateSetListener() {
 
            public void onDateSet(DatePicker view, int year, int monthOfYear, int dayOfMonth) {
                Calendar newDate = Calendar.getInstance();
                newDate.set(year, monthOfYear, dayOfMonth);
                FromDate=dateFormatter.format(newDate.getTime());
				FromDateEd.setText(DateFormatedConverter(dateFormatter.format(newDate.getTime())));
            }
 
        },newCalendar.get(Calendar.YEAR), newCalendar.get(Calendar.MONTH), newCalendar.get(Calendar.DAY_OF_MONTH));
        
        toDatePickerDialog = new DatePickerDialog(this, new OnDateSetListener() {
 
            public void onDateSet(DatePicker view, int year, int monthOfYear, int dayOfMonth) {
                Calendar newDate = Calendar.getInstance();
                newDate.set(year, monthOfYear, dayOfMonth);
                ToDate = dateFormatter.format(newDate.getTime());
				ToDateEd.setText(DateFormatedConverter(dateFormatter.format(newDate.getTime())));
                DataView();
            }
 
        },newCalendar.get(Calendar.YEAR), newCalendar.get(Calendar.MONTH), newCalendar.get(Calendar.DAY_OF_MONTH));
 }
	
	private void DataView()
	{
		ItemListFromDB.clear();
		list = (ListView)findViewById(R.id.list);

//		Cursor c = LoginActivity.myDB.rawQuery("SELECT * FROM product_received_list_table where so_id="+"'"+getPreference("SO")+"'", null);
		Cursor c =LoginActivity.myDB.rawQuery("SELECT * FROM product_received_list_table where chalan_date>="+"'"+FromDate+"'"+" and chalan_date <="+"'"+ToDate+"'", null);
		if (c != null) {
			if (c.moveToFirst()) {
				do {


					/*product_received_list_table.add("product_received_list_table");
					product_received_list_table.add("so_id");
					product_received_list_table.add("chalan_no");
					/*product_received_list_table2.add("chalan_date");
				product_received_list_table2.add("received_date");*/

					String chalan_no = c.getString(c.getColumnIndex("chalan_no"));
					String chalan_id = c.getString(c.getColumnIndex("chalan_id"));
					String chalan_date = c.getString(c.getColumnIndex("chalan_date"));
					String received_date = c.getString(c.getColumnIndex("received_date"));
					

					HashMap<String, String> product_list_map = new HashMap<String, String>();

					product_list_map.put("chalan_no",chalan_no);
					product_list_map.put("chalan_id",chalan_id);
					product_list_map.put("chalan_date",chalan_date);
					product_list_map.put("received_date",received_date);
					

					ItemListFromDB.add(product_list_map);


				} while (c.moveToNext());
			}


		}

		adapterProductReceive=new ListAdapter(ItemListFromDB, this);

		list.setAdapter(adapterProductReceive);

	}

}
