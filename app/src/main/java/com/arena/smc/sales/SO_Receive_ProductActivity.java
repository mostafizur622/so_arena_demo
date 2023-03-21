package com.arena.smc.sales;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.HashMap;
import java.util.Locale;

import com.arena.smc.util.ParentActivity;



import android.app.Activity;
import android.app.DatePickerDialog;
import android.app.Dialog;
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

public class SO_Receive_ProductActivity extends ParentActivity implements OnClickListener{

	private Button btnBack, btnHome;
	TextView HeaderTitleTv, CodeNoTv;

	Button buttonLogin;
	ArrayList<HashMap<String, String>> ItemListFromDB = new ArrayList<HashMap<String, String>>();

	ListView list;
	ListAdapter adapterProductReceive12;

	Button FromDateEd,ToDateEd;
	String FromDate,ToDate;


	 static final int DATE_PICKER_ID1 = 1111; 
	 static final int DATE_PICKER_ID2 = 2222;

	private DatePickerDialog fromDatePickerDialog;
	private DatePickerDialog toDatePickerDialog;



	private int year1;
	 private int previous_month;
	 private int day1;
	 private int year2;
	 private int current_month;
	 private int day2;
	 
	 private int currentMonth;
	 private int PreviousMonth;


	private SimpleDateFormat dateFormatter;
	
	DatabaseHandler db;
	String from="";
	
	String DateFrom1="";
	String DateTo1="";

	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		requestWindowFeature(Window.FEATURE_NO_TITLE);
		setContentView(R.layout.so_receive_product);

		 from=getIntent().getStringExtra("From");
		 
		 Log.e("PathName", from);

		
		TextView txtUser=(TextView)findViewById(R.id.txtUser);
		txtUser.setText(getPreference("UserName"));
		db=new DatabaseHandler(this);
		
		HeaderTitleTv = (TextView)findViewById(R.id.txtTitleName);
		CodeNoTv = (TextView)findViewById(R.id.txtSOCode);
		
		if(!from.equalsIgnoreCase("NCP"))
		HeaderTitleTv.setText("Receive Product");
		else
			HeaderTitleTv.setText("NCP Product Receive");
	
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

	    final Calendar c2 = Calendar.getInstance();
        year1  = c2.get(Calendar.YEAR);
        currentMonth = c2.get(Calendar.MONTH);
        current_month = c2.get(Calendar.MONTH)+1;
        day1   = c2.get(Calendar.DAY_OF_MONTH);
        if(current_month==1)
        {
        	previous_month=12;
            PreviousMonth = 12;
        }        	
        else
        {
        	previous_month =current_month-1;
        	PreviousMonth = currentMonth-1;
        }
        	
        
        Log.e("--------", "  previous_month "+previous_month);
        Log.e("--------", "  current_month "+current_month);
        Log.e("--------", "  c2.get(Calendar.MONTH) "+c2.get(Calendar.MONTH));
        
          String day="",month="",monthPrev="";
        if(day1<10)
        day="0"+String.valueOf(day1);
        else
        day=String.valueOf(day1);	
        
        
        if(current_month<10)
        	month="0"+String.valueOf(current_month);
        else
        	month=String.valueOf(current_month);
        
        if(previous_month<10)
        	monthPrev="0"+String.valueOf(previous_month);
        else
        	monthPrev=String.valueOf(previous_month);
        
        

               
        Log.e("day","Day"+ String.valueOf(day));
        Log.e("month", String.valueOf(month));


		if(monthPrev.equalsIgnoreCase("12"))
		{
			DateFrom1=new StringBuilder().append(year1-1)
					.append("-").append(monthPrev).append("-").append(day)
					.append("").toString();
		}
		else
		{
			DateFrom1=new StringBuilder().append(year1)
					.append("-").append(monthPrev).append("-").append(day)
					.append("").toString();
		}

        DateTo1=new StringBuilder().append(year1 )
                .append("-").append(month).append("-").append(day)
                .append("").toString();
 
        
        Log.e("DateFrom1", String.valueOf(DateFrom1));
        Log.e("DateTo1", String.valueOf(DateTo1));
		
		/*Calendar c = new GregorianCalendar();
		c.setTime(new Date());
		SimpleDateFormat sdf11 = new SimpleDateFormat("yyyy-MM-dd");
			
		DateTo1 = sdf11.format(c.getTime());
		Log.e("DateTo1", DateTo1);
		
		c.add(Calendar.MONTH, -1);
		DateFrom1 = sdf11.format(c.getTime());
		Log.e("DateFrom1", DateFrom1);*/ 
        
        FromDateEd.setText(DateFormatedConverter(DateFrom1));
        ToDateEd.setText(DateFormatedConverter(DateTo1));


       /* FromDateEd.setOnClickListener(new OnClickListener() {

			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub
				 showDialog(DATE_PICKER_ID1);
			}
		});
        ToDateEd.setOnClickListener(new OnClickListener() {
			
			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub
				 showDialog(DATE_PICKER_ID2);
			}
		});*/



		dateFormatter = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
		setDateTimeField();
		Viewdata();


	}

	private void Viewdata()
	{
		ItemListFromDB.clear();
		list = (ListView)findViewById(R.id.list);

		Log.e("EEEEEEEEEEEEEEEEEEEEE", "EEEEEEEEEEEEEEEEEEEEEE  FromDateEd "+FromDate);
		Log.e("EEEEEEEEEEEEEEEEEEEEE", "EEEEEEEEEEEEEEEEEEEEEE  ToDateEd "+ToDate);

		Cursor c;
		String Query="";
		if(!from.equalsIgnoreCase("NCP")) {
			// c =db.rawQuery("SELECT * FROM challan");
			Query = "SELECT * FROM challan where chalan_date>=" + "'" + DateFrom1 + "'" + " and chalan_date <=" + "'" + DateTo1 + "'" + " and so_id=" + "'" + getPreference("SO") + "'";
			c = db.rawQuery(Query);
		}else {
			Query = "SELECT * FROM ncp_challan where chalan_date>=" + "'" + DateFrom1 + "'" + " and chalan_date <=" + "'" + DateTo1 + "'" + " and so_id=" + "'" + getPreference("SO") + "'";
			c = db.rawQuery(Query);
		}
		 Log.e("----Date------", "SELECT * FROM challan where chalan_date>="+"'"+DateFrom1+"'"+" and chalan_date <="+"'"+DateTo1+"'"+" and so_id="+"'"+getPreference("SO")+"'");
		 Log.e("CHALAN QRY RETURN COU:", ""+c.getCount()+"      "+Query);
		 
		if (c != null) {
			if (c.moveToFirst()) {
				do {
				    String chalan_id = c.getString(c.getColumnIndex("chalan_id"));
					String chalan_no = c.getString(c.getColumnIndex("chalan_no"));
					String chalan_date = c.getString(c.getColumnIndex("chalan_date"));
					String received_date = c.getString(c.getColumnIndex("received_date"));
					String isProccesed = c.getString(c.getColumnIndex("isProccesed"));


					HashMap<String, String> product_list_map = new HashMap<String, String>();

					product_list_map.put("chalan_id",chalan_id);
					product_list_map.put("chalan_no",chalan_no);
					product_list_map.put("chalan_date",chalan_date);
					product_list_map.put("received_date",received_date);
					product_list_map.put("isProccesed",isProccesed);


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
				vi = inflater.inflate(R.layout.so_received_product_row, null);

			viewHolder = new ViewHolder();

			viewHolder.chalan_dateTv = (TextView) vi.findViewById(R.id.Chanal_datetxt);
			viewHolder.chalan_noTv = (TextView) vi.findViewById(R.id.ChalanNotxt);
			viewHolder.received_dateTv = (TextView) vi.findViewById(R.id.Received_datetxt);
			viewHolder.Action = (ImageView) vi.findViewById(R.id.ViewBtn);
			viewHolder.Action2 = (ImageView) vi.findViewById(R.id.ViewBtn2);

			/*
			 * /*product_received_list_table2.add("chalan_date");
				product_received_list_table2.add("received_date");
			product_list_map.put("date",date);
			 product_list_map.put("memo_no",memo_no);
			 product_list_map.put("memo_value",memo_value);
			 product_list_map.put("collect_date",collect_date);
			 product_list_map.put("inst_type",inst_type);*/

			final HashMap<String, String> map = itemListFromDB5.get(position);

			final String _chalan_id = map.get("chalan_id");
			final String _chalan_no = map.get("chalan_no");
			final String chalan_date = map.get("chalan_date");
			final String received_date = map.get("received_date");
			final String isProccesed = map.get("isProccesed");

			Log.e("CHALAN_DATE:", chalan_date+"recevie date"+received_date);

			viewHolder.chalan_noTv.setText(_chalan_no);
			viewHolder.chalan_dateTv.setText(DateFormatedConverter(chalan_date));

            //viewHolder.received_dateTv.setText(received_date);

			if(!received_date.equalsIgnoreCase("null"))
			viewHolder.received_dateTv.setText(DateFormatedConverter1Ncp(received_date.replace("/", "-")));
			else
				viewHolder.received_dateTv.setText("");

			
			if(isProccesed.equalsIgnoreCase("1"))
			{
				viewHolder.Action2.setVisibility(View.VISIBLE);
				viewHolder.Action.setVisibility(View.GONE);
			}
			else
			{
				viewHolder.Action.setVisibility(View.VISIBLE);
				viewHolder.Action2.setVisibility(View.GONE);
			}
			
		
			viewHolder.chalan_dateTv.setVisibility(View.VISIBLE);
			viewHolder.Action.setOnClickListener(new OnClickListener() {

				@Override
				public void onClick(View v) {
					Intent idn =new Intent(SO_Receive_ProductActivity.this, SO_Product_Received_DetailsActivity.class);
					idn.putExtra("chalan_id_", _chalan_id);
					idn.putExtra("chalan_no_", _chalan_no);
					idn.putExtra("chalan_date", chalan_date);
					idn.putExtra("isProccesed", isProccesed);
					idn.putExtra("From", from);
					startActivity(idn);
					finish();



				}
			});
			
			viewHolder.Action2.setOnClickListener(new OnClickListener() {

				@Override
				public void onClick(View v) {

				    Intent idn =new Intent(SO_Receive_ProductActivity.this, SO_Product_Received_DetailsActivity.class);
					idn.putExtra("chalan_id_", _chalan_id);
					idn.putExtra("chalan_no_", _chalan_no);
					idn.putExtra("chalan_date", chalan_date);
					idn.putExtra("isProccesed", isProccesed);
					idn.putExtra("From", from);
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
		ImageView Action2;
	}


	
	
	/* @Override
	    protected Dialog onCreateDialog(int id) {
	       
		      if(id==DATE_PICKER_ID1)
		      return new DatePickerDialog(this, pickerListener1, year1, PreviousMonth,day1);
		      if(id==DATE_PICKER_ID2)
		      return  new DatePickerDialog(this, pickerListener2, year1, currentMonth ,day1);
		      return null;
	    }
	 
	 private DatePickerDialog.OnDateSetListener pickerListener1 = new DatePickerDialog.OnDateSetListener() {
		 
	        // when dialog box is closed, below method will be called.
	        @Override
	        public void onDateSet(DatePicker view, int selectedYear,
	                int selectedMonth, int selectedDay) {
	             
	        	
	        	
	        	year1  = selectedYear;
	            previous_month = selectedMonth+1;
	            day1  = selectedDay;
	            
	            Log.e("-----previous_month------", ""+previous_month);
	            
	            String day="",month="";
	            if(day1<10)
	            day="0"+String.valueOf(day1);
	            else
	            day=String.valueOf(day1);	
	            if(previous_month<10)
	            	month="0"+String.valueOf(previous_month);
	            else
	            month=String.valueOf(previous_month);
	            Log.e("day","Day"+ String.valueOf(day));
	            Log.e("month", String.valueOf(month));
	            DateFrom1=new StringBuilder().append(year1 )
	                    .append("-").append(month).append("-").append(day)
	                    .append("").toString();
	            Log.e("-----DateFrom1------", DateFrom1);
	            FromDateEd.setText(DateFormatedConverter(DateFrom1));
	        	
	        	
	            
	            Viewdata();	           
	            }
	        };

	 
	    private DatePickerDialog.OnDateSetListener pickerListener2 = new DatePickerDialog.OnDateSetListener() {
	 
	        // when dialog box is closed, below method will be called.
	        @Override
	        public void onDateSet(DatePicker view, int selectedYear,
	                int selectedMonth, int selectedDay) {
	        	
	        	*//*Calendar c = Calendar.getInstance();
	        	int mYear = c.get(Calendar.YEAR);
	        	int mMonth = c.get(Calendar.MONTH);
	        	int mDay = c.get(Calendar.DAY_OF_MONTH);*//*
	        	
	             
	            year2  = selectedYear;
	            current_month = selectedMonth+1;
	            day2   = selectedDay;
	            
	            Log.e("-----current_month------", ""+current_month);
	            
	            String day="",month="";
	            if(day2<10)
	            day="0"+String.valueOf(day2);
	            else
	            day=String.valueOf(day2);	
	            if(current_month<10)
	            	month="0"+String.valueOf(current_month);
	            else
	            month=String.valueOf(current_month);
	            Log.e("day","Day"+ String.valueOf(day));
	            Log.e("month", String.valueOf(month));

	            DateTo1=new StringBuilder().append(year2 )
	                    .append("-").append(month).append("-").append(day)
	                    .append("").toString();
	            
	            Log.e("-----DateTo1------", DateTo1);
	            
	            ToDateEd.setText(DateFormatedConverter(DateTo1));
	        	
	        	
	            
	            Viewdata();
	           }
	        };*/


	@Override
	public boolean onKeyDown(int keyCode, KeyEvent event) {
		// TODO Auto-generated method stub
		if(keyCode==KeyEvent.KEYCODE_BACK)
		{
			if(!from.equalsIgnoreCase("NCP"))
			{
			Intent idd = new Intent(SO_Receive_ProductActivity.this, SO_AccountActivity.class);
			startActivity(idd);
			finish();
			return true;
			}
			else
			{
				Intent idd = new Intent(SO_Receive_ProductActivity.this, SO_Product_Return_NCP_ListActivity.class);
				startActivity(idd);
				finish();
				return true;

			}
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

			if(!from.equalsIgnoreCase("NCP"))
			{
			Intent idd = new Intent(SO_Receive_ProductActivity.this, SO_AccountActivity.class);
			startActivity(idd);
			finish();
			}
			else
			{
				Intent idd = new Intent(SO_Receive_ProductActivity.this, SO_Product_Return_NCP_ListActivity.class);
				startActivity(idd);
				finish();

			}
		}

		else if(v.getId()==R.id.btn_home){ 
			Intent intent = new Intent(SO_Receive_ProductActivity.this, MainActivity.class);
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

				DateFrom1 = dateFormatter.format(newDate.getTime());
//				savePreference("FromDate", dateFormatter.format(newDate.getTime()));
				FromDateEd.setText(DateFormatedConverter(DateFrom1));
				Viewdata();

			}

		},newCalendar.get(Calendar.YEAR), newCalendar.get(Calendar.MONTH), newCalendar.get(Calendar.DAY_OF_MONTH));

		toDatePickerDialog = new DatePickerDialog(this, new OnDateSetListener() {

			public void onDateSet(DatePicker view, int year, int monthOfYear, int dayOfMonth) {
				Calendar newDate = Calendar.getInstance();
				newDate.set(year, monthOfYear, dayOfMonth);

				DateTo1 =  dateFormatter.format(newDate.getTime());
//				savePreference("ToDate", dateFormatter.format(newDate.getTime()));
				ToDateEd.setText(DateFormatedConverter(DateTo1));
//				ToDateEd.setText(getPreference("ToDate"));
				Viewdata();

			}

		},newCalendar.get(Calendar.YEAR), newCalendar.get(Calendar.MONTH), newCalendar.get(Calendar.DAY_OF_MONTH));



	       /* Intent idn = new Intent(SO_TargetActivity.this, SO_TargetActivity.class);
			 startActivity(idn);
			 finish();*/
	}
	
}
