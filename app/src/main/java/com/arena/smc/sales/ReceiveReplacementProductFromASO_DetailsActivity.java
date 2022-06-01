package com.arena.smc.sales;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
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
import android.view.View;
import android.view.View.OnClickListener;
import android.view.Window;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.SimpleCursorAdapter;
import android.widget.TextView;
import android.widget.LinearLayout.LayoutParams;
import android.widget.Toast;

public class ReceiveReplacementProductFromASO_DetailsActivity extends ParentActivity implements OnClickListener{
	
	TextView chalan_no_Tv;
	private Button btnBack, btnHome;
	TextView HeaderTitleTv, CodeNoTv,ChalanDateTxt;
	
	ListView listViewMiniStore;
	SimpleCursorAdapter adapter;
	String  chalan_no="",chalan_date="",chalan_id="";
	String _product_id="", _product_name="",_quantity_for_received="",_quantity_for_mini="";
	Button SaveBtn;
	
	
	Button DateBtn;
	
	 private DatePickerDialog DatePickerDialog;
	 private SimpleDateFormat dateFormatter;
	    
	 
	
	@SuppressWarnings("deprecation")
	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		requestWindowFeature(Window.FEATURE_NO_TITLE);
		setContentView(R.layout.so_product_received_details);
		
		TextView txtUser=(TextView)findViewById(R.id.txtUser);
		txtUser.setText(getPreference("UserName"));

		Bundle b = getIntent().getExtras();
		chalan_no = b.getString("chalan_no12");
		chalan_id = b.getString("chalan_id12");
		chalan_date = b.getString("chalan_date");
		
		Log.e("HHHHHHHHHHHHHHHHHHHH", "HHHHHHHHHHHHHHHHHHHHHHHHH"+chalan_no);
		
		listViewMiniStore = (ListView)findViewById(R.id.listMiniStore);
		
		
		SaveBtn = (Button)findViewById(R.id.save_button);
		chalan_no_Tv = (TextView)findViewById(R.id.ChalanNoTxt);
		ChalanDateTxt = (TextView)findViewById(R.id.ChalanDateTxt);
		chalan_no_Tv.setText(chalan_no);
		ChalanDateTxt.setText("Chal.Date: "+chalan_date);
		

		DateBtn = (Button)findViewById(R.id.DateBtn);
		
		
		HeaderTitleTv = (TextView)findViewById(R.id.txtTitleName);
		CodeNoTv = (TextView)findViewById(R.id.txtSOCode);
		HeaderTitleTv.setText("Receive Replacement Product from ASO");
		CodeNoTv.setText(getPreference("SO"));
		
		initiateButtons(btnBack, R.id.btn_back);
		initiateButtons(btnHome, R.id.btn_home); 

		DisplayMetrics dm = new DisplayMetrics();
		getWindowManager().getDefaultDisplay().getMetrics(dm);
		int width=dm.widthPixels/15;
		
		
		LinearLayout layout = (LinearLayout)findViewById(R.id.layoutBg);
		LayoutParams params = new LayoutParams(LayoutParams.MATCH_PARENT,LayoutParams.MATCH_PARENT);            
		params.setMargins(width, 0, width, 0); 
		layout.setLayoutParams(params);
		
		

		DateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");
		Date date = new Date();
		DateBtn.setText(dateFormat.format(date));
//		System.out.println(); //2016/11/16 12:08:43
		
		dateFormatter = new SimpleDateFormat("dd/MM/yyyy", Locale.US);
		setDateTimeField();
		
				
		Cursor c1 =LoginActivity.myDB.rawQuery("SELECT * FROM product_received_view_table where chalan_no="+"'"+chalan_no+"'", null);

		 adapter = new SimpleCursorAdapter(ReceiveReplacementProductFromASO_DetailsActivity.this, R.layout.so_product_received_details_row, c1 , new String[]{"product_name","batch_no","unit","quantity"},
				 new int[]{R.id.ProductNametxt,R.id.BatchNotxt,R.id.Unittxt, R.id.Quantitytxt});
		 listViewMiniStore.setAdapter(adapter);
		 
		 SaveBtn.setOnClickListener(new OnClickListener() {
			
			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub
//				MiniStore_ProductReceive_Cal();
				
				LoginActivity.myDB.execSQL("UPDATE product_received_list_table SET received_date = "+"'"+DateBtn.getText().toString()+"'"+" WHERE chalan_id = "+"'"+chalan_id+"'"+"and so_id="+"'"+getPreference("SO")+"'");
				
				Toast.makeText(getApplicationContext(), "Products has been received", Toast.LENGTH_LONG).show();
				Intent idn = new Intent(ReceiveReplacementProductFromASO_DetailsActivity.this, ReceiveReplacementProductFromASOActivity.class);
				startActivity(idn);
				finish();
			}
		});
	
	}
	
	private void MiniStore_ProductReceive_Cal()
	{
		Cursor c =LoginActivity.myDB.rawQuery("SELECT * FROM product_received_view_table where chalan_no="+"'"+chalan_no+"'", null);
		if (c != null) {
			if (c.moveToFirst()) {
				do {
//					String product_id, product_name,quantity;
					_product_id = c.getString(c.getColumnIndex("product_id"));
					_product_name = c.getString(c.getColumnIndex("product_name"));
					_quantity_for_received = c.getString(c.getColumnIndex("quantity"));
					
					Log.e("HHHHHHHHHHHH***********", "***********PPPPPPPPPPPP "+_product_id);
					
					Log.e("HHHHHHHHHHHH***********", "***********PPPPPPPPPPPP "+_quantity_for_received);
					  
					Cursor c1 =LoginActivity.myDB.rawQuery("SELECT * FROM mini_stock_store_table where products_id="+"'"+_product_id+"'"+" and project_type_id='3'", null);
					if (c1 != null) {
						if (c1.moveToFirst()) {
							do {
								_quantity_for_mini = c1.getString(c1.getColumnIndex("stock_amount"));
								
								Integer quantity_for_receive = Integer.parseInt(_quantity_for_received);
								Integer quantity_for_mini = Integer.parseInt(_quantity_for_mini);
								Integer total_quantity = quantity_for_receive+quantity_for_mini;
								Log.e("HHHHHHHHHHHH***********", "***********HHHHHHHHHHHH "+total_quantity);
								
								LoginActivity.myDB.execSQL("UPDATE mini_stock_store_table SET stock_amount = "+"'"+total_quantity+"'"+" WHERE products_id = "+"'"+_product_id+"'"+"and so_id="+"'"+getPreference("SO")+"'"+" and project_type_id='3'");

								
							}while (c1.moveToNext());
						}
					}
					

				} while (c.moveToNext());
			}
			
			
		}
		

	}
	
	
	@Override
	public boolean onKeyDown(int keyCode, KeyEvent event) {
		// TODO Auto-generated method stub
		if(keyCode==KeyEvent.KEYCODE_BACK)
		{
			Intent idd = new Intent(ReceiveReplacementProductFromASO_DetailsActivity.this, ReceiveReplacementProductFromASOActivity.class);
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

			Intent idd = new Intent(ReceiveReplacementProductFromASO_DetailsActivity.this, ReceiveReplacementProductFromASOActivity.class);
			startActivity(idd);
			finish();
		}

		else if(v.getId()==R.id.btn_home){ 
			Intent intent = new Intent(ReceiveReplacementProductFromASO_DetailsActivity.this, MainActivity.class);
			startActivity(intent);
			finish();  
		}
		
		if(v == DateBtn) {
            DatePickerDialog.show();
        }  

	}


	
	private void setDateTimeField() {
		 DateBtn.setOnClickListener(this);
	     
	        
	        Calendar newCalendar = Calendar.getInstance();
	        DatePickerDialog = new DatePickerDialog(this, new OnDateSetListener() {
	 
	            public void onDateSet(DatePicker view, int year, int monthOfYear, int dayOfMonth) {
	                Calendar newDate = Calendar.getInstance();
	                newDate.set(year, monthOfYear, dayOfMonth);
	                DateBtn.setText(dateFormatter.format(newDate.getTime()));
	            }
	 
	        },newCalendar.get(Calendar.YEAR), newCalendar.get(Calendar.MONTH), newCalendar.get(Calendar.DAY_OF_MONTH));
	        
	      
	 }
}
