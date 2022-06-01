package com.arena.smc.sales;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;

import org.json.JSONArray;
import org.json.JSONObject;

import com.arena.print.PrintReceiveProductActivity;
import com.arena.smc.adaper.AdapterForProductReceive;
import com.arena.smc.adaper.AdapterForVanStatus;
import com.arena.smc.util.GetJson;
import com.arena.smc.util.ParentActivity;
import com.arena.smc.util.TempData;
import com.arena.smc.util.URL;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.DatePickerDialog;
import android.app.Dialog;
import android.app.ProgressDialog;
import android.app.DatePickerDialog.OnDateSetListener;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.ParseException;
import android.os.AsyncTask;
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

@SuppressLint("NewApi")
public class SO_Product_Received_DetailsActivity extends ParentActivity implements OnClickListener{
	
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
	 String isProccesed="";
	    
	 String response="";
	 
	 static final int DATE_PICKER_ID1 = 1111; 
	 static final int DATE_PICKER_ID2 = 2222; 

	 private int year1;
	 private int month1;
	 private int day1;

	 AdapterForProductReceive adapter1;
	 DatabaseHandler db;
	 String from="";
	 String cdate ="";
	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		requestWindowFeature(Window.FEATURE_NO_TITLE);
		setContentView(R.layout.so_product_received_details);
		
		TextView txtUser=(TextView)findViewById(R.id.txtUser);
		txtUser.setText(getPreference("UserName"));

		db=new DatabaseHandler(this);
		
		Bundle b = getIntent().getExtras();
		chalan_id = b.getString("chalan_id_");
		chalan_no = b.getString("chalan_no_");
		chalan_date = b.getString("chalan_date");
		isProccesed = b.getString("isProccesed");
		from=b.getString("From");

		listViewMiniStore = (ListView)findViewById(R.id.listMiniStore);
		
		 TempData.ReceiveProductPrint.clear();
		
		SaveBtn = (Button)findViewById(R.id.save_button);
		chalan_no_Tv = (TextView)findViewById(R.id.ChalanNoTxt);
		ChalanDateTxt = (TextView)findViewById(R.id.ChalanDateTxt);
		chalan_no_Tv.setText(chalan_no);
		ChalanDateTxt.setText("Chal.Dat.:"+chalan_date);
		

		DateBtn = (Button)findViewById(R.id.DateBtn);
		
	    final Calendar c = Calendar.getInstance();
        year1  = c.get(Calendar.YEAR);
        month1 = c.get(Calendar.MONTH);
        day1   = c.get(Calendar.DAY_OF_MONTH);

        String day="",month="";
        if(day1<10)
        day="0"+String.valueOf(day1);
        else
        day=String.valueOf(day1);	
        if(month1+1<10)
        	month="0"+String.valueOf(month1+1);
        else
        month=String.valueOf(month1+1);
        Log.e("day","Day"+ String.valueOf(day));
        Log.e("month", String.valueOf(month));



        DateBtn.setText(new StringBuilder().append(day )
               .append("-").append(month).append("-").append(year1)
               .append(""));

		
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
		int width=dm.widthPixels/22;
		
		
		LinearLayout layout = (LinearLayout)findViewById(R.id.layoutBg);
		LayoutParams params = new LayoutParams(LayoutParams.MATCH_PARENT,LayoutParams.MATCH_PARENT);            
		params.setMargins(width, 0, width, 0); 
		layout.setLayoutParams(params);
		
		

		DateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");
		Date date = new Date();
		DateBtn.setText(dateFormat.format(date));
//		System.out.println(); //2016/11/16 12:08:43
		
		dateFormatter = new SimpleDateFormat("dd/MM/yyyy", Locale.US);
		Cursor c1;
		if(!from.equalsIgnoreCase("NCP"))	
		 c1 =db.rawQuery("SELECT CD.product_id,P.product_name,CD.quantity,unit.unit_name as unit,CD.batch_no,CD.expire_date,CD.received_quantity, CD.chalan_id FROM challan_details CD LEFT JOIN products P ON(CD.product_id=p.product_id) LEFT JOIN unit ON(CD.unit = unit.unit_id) where CD.chalan_id="+"'"+chalan_id+"'"+"and CD.so_id="+"'"+getPreference("SO")+"'");
		else
			 c1 =db.rawQuery("SELECT CD.product_id,P.product_name,CD.quantity,CD.unit,CD.batch_no,CD.expire_date FROM ncp_challan_details CD LEFT JOIN products P ON(CD.product_id=p.product_id) where CD.chalan_id="+"'"+chalan_id+"'"+"and CD.so_id="+"'"+getPreference("SO")+"'");
	
		
		
		Log.e("Query:","SELECT CD.product_id,P.product_name,CD.quantity,unit.unit_name as unit,CD.batch_no FROM challan_details CD LEFT JOIN products P ON(CD.product_id=p.product_id) LEFT JOIN unit ON(CD.unit = unit.unit_id) where CD.chalan_id="+"'"+chalan_id+"'"+"and CD.so_id="+"'"+getPreference("SO")+"'");
		
		ArrayList<HashMap<String,String>> productList=new ArrayList<HashMap<String,String>>();
	    if(c1!=null)
	    {
	    	if(c1.moveToFirst())
	    	{
	    		do{
	    			
	    			HashMap<String,String> map=new HashMap<String,String>();
	    			map.put("product_id", c1.getString(0));
    			    map.put("name", c1.getString(1));
	    			map.put("unit", c1.getString(3));
	    			map.put("quantity", c1.getString(2));
	    			map.put("batch", c1.getString(4));
	    			map.put("expire_date", c1.getString(5));
	    		
	    			
	    			if(!from.equalsIgnoreCase("NCP"))
	    			{
	    				map.put("chalan_id", c1.getString(7));
	    				if(isProccesed.equalsIgnoreCase("0"))
	    					map.put("taken_quantity",  c1.getString(2));
	    				else
	    					map.put("taken_quantity",  c1.getString(6));
	    			}
	    			else
	    				map.put("taken_quantity",  c1.getString(2));

	 

	    			
	    			/*Log.e("product_id", c1.getString(0));
	    			Log.e("product_name", c1.getString(1));
	    			Log.e("product_unit", c1.getString(3));
	    			Log.e("product_Quantity", c1.getString(2));
	    			Log.e("batch_no", c1.getString(4));*/


	    			productList.add(map);
  		}while(c1.moveToNext());
	    	}
	    }
		
	    TempData.ReceiveProductPrint=productList;
	    adapter1=new AdapterForProductReceive(getApplicationContext(),productList,isProccesed,from);
		listViewMiniStore.setAdapter(adapter1);


		 Log.e("isProccesed", isProccesed);
		 
		 
		 if(isProccesed.equalsIgnoreCase("0"))
			 SaveBtn.setVisibility(View.VISIBLE);
		
		 else
			 SaveBtn.setVisibility(View.INVISIBLE);
 
		 
		 
		 SaveBtn.setOnClickListener(new OnClickListener() {
			
			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub
				
				UpdateReceiveQuantity();
				
				SaveBtn.setEnabled(false);
				SaveBtn.setVisibility(View.INVISIBLE);
				
				MiniStore_ProductReceive_Cal();
				String query="";
				if(!from.equalsIgnoreCase("NCP"))	
				 query="UPDATE challan SET isProccesed=1 WHERE chalan_id = "+"'"+chalan_id+"'";
				else
				query="UPDATE ncp_challan SET isProccesed=1 WHERE chalan_id = "+"'"+chalan_id+"'";
	
				db.excQuery(query);
				
				
				if(!from.equalsIgnoreCase("NCP"))
				{
					Toast.makeText(getApplicationContext(), "Products has been received", Toast.LENGTH_LONG).show();
					Intent idn = new Intent(SO_Product_Received_DetailsActivity.this, PrintReceiveProductActivity.class);
					idn.putExtra("Date",  DateFormatedConverter(getCurrentDate()));
					startActivity(idn);
					finish();
				}
				else
				{
					Toast.makeText(getApplicationContext(), "Products has been received", Toast.LENGTH_LONG).show();
					Intent idn = new Intent(SO_Product_Received_DetailsActivity.this, SO_Receive_ProductActivity.class);
					idn.putExtra("From", "NCP");
					startActivity(idn);
					finish();

				}
				
					

				
				
			}
		});
		 
		 DateBtn.setOnClickListener(new OnClickListener() {
			
			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub
				 showDialog(DATE_PICKER_ID1);

			}
		});
	
	}
	
	
	
	
	
	
	private void MiniStore_ProductReceive_Cal()
	{
		Cursor c;
		if(!from.equalsIgnoreCase("NCP"))	
         c =db.rawQuery("SELECT * FROM challan_details where chalan_id="+"'"+chalan_id+"'"+"and so_id="+"'"+getPreference("SO")+"'");
		else
	         c =db.rawQuery("SELECT * FROM ncp_challan_details where chalan_id="+"'"+chalan_id+"'"+"and so_id="+"'"+getPreference("SO")+"'");

		if (c != null) {
			if (c.moveToFirst()) {
				do {

					
					_product_id = c.getString(c.getColumnIndex("product_id"));
				//	_product_name = c.getString(c.getColumnIndex("product_name"));
					_quantity_for_received = c.getString(c.getColumnIndex("quantity"));
					String _unit = c.getString(c.getColumnIndex("unit"));
					String _batch_no = c.getString(c.getColumnIndex("batch_no"));
					String _expire_date = c.getString(c.getColumnIndex("expire_date"));
					String _current_inventory_id = c.getString(c.getColumnIndex("current_inventory_id"));
					String chalan_id = c.getString(c.getColumnIndex("chalan_id"));
					String product_type_id="";
					
					
					String productCatagory="";
					Cursor cat= db.rawQuery("SELECT DISTINCT product_category_id, product_type_id FROM products WHERE product_id='"+_product_id+"'");
					if(cat!=null)
					{
						if(cat.moveToFirst()){do{
							
							productCatagory=cat.getString(0);
							product_type_id=cat.getString(1);
							
						}while(cat.moveToNext());}
					}
					
					Log.e("productCatagoryId", productCatagory);
					
					
					
					Log.e("PRODUCT_ID:", _product_id);
					Log.e("PRODUCT_NAME:", _product_name);
					Cursor c1;
					if(!from.equalsIgnoreCase("NCP"))	
					 c1 =db.rawQuery("SELECT * FROM so_stocks where product_id="+"'"+_product_id+"' AND  batch_no='"+_batch_no+"' AND expire_date='"+_expire_date+"'");
					else
				    c1 =db.rawQuery("SELECT * FROM ncp_stocks where product_id="+"'"+_product_id+"'");
	
					
					if (c1.getCount()!= 0) {
						if (c1.moveToFirst()) {
							do {
								_quantity_for_mini = c1.getString(c1.getColumnIndex("quantity"));
								
								
								double quantity_for_receive=0;
								//Integer quantity_for_receive = Integer.parseInt(_quantity_for_received);
								
								if(!GetTakenQuantity(_product_id,_batch_no,_expire_date).equalsIgnoreCase(""))
								 quantity_for_receive= Double.parseDouble(GetTakenQuantity(_product_id,_batch_no,_expire_date));
								else
								{	
								 quantity_for_receive= Double.parseDouble(_quantity_for_received);

								}

								Log.e("TAKEN QUANTITY:", ""+quantity_for_receive);
								
								double quantity_for_mini = Double.parseDouble(_quantity_for_mini);
								double total_quantity = quantity_for_receive+quantity_for_mini;
								Log.e("total_quantityold","TOAL_QUANTITY (in loop):"+total_quantity);
								Log.e("total_quantitynew","TOAL_QUANTITY (in loop):"+ParentActivity.UpdateVanQuntityPlus(quantity_for_receive,quantity_for_mini,_product_id,db));

								if(!from.equalsIgnoreCase("NCP"))	
								{
								db.excQuery("UPDATE so_stocks SET quantity = "+"'"+total_quantity+"'"+" WHERE product_id = "+"'"+_product_id+"'"+"and so_id="+"'"+getPreference("SO")+"' AND  batch_no='"+_batch_no+"' AND expire_date='"+_expire_date+"'");
								db.excQuery("UPDATE challan SET received_date = "+"'"+DateBtn.getText().toString()+"'"+", status = '1' WHERE chalan_id = "+"'"+chalan_id+"'"+"and so_id="+"'"+getPreference("SO")+"'");
								}
								
								else
								{
									db.excQuery("UPDATE ncp_stocks SET quantity = "+"'"+total_quantity+"', isStored='0' WHERE product_id = "+"'"+_product_id+"'"+"and so_id="+"'"+getPreference("SO")+"'");
									db.excQuery("UPDATE ncp_challan SET received_date = "+"'"+DateBtn.getText().toString()+"'"+", status = "+"'"+"1"+"'"+" WHERE chalan_id = "+"'"+chalan_id+"'"+"and so_id="+"'"+getPreference("SO")+"'");
	
								}
							}while (c1.moveToNext());
						}
					}
					
					else{
						
						double quantity_for_receive=0;
						if(!GetTakenQuantity(_product_id,_batch_no,_expire_date).equalsIgnoreCase(""))
						 quantity_for_receive= Double.parseDouble(GetTakenQuantity(_product_id,_batch_no,_expire_date));
						else
						 quantity_for_receive= Double.parseDouble(_quantity_for_received);

							Log.e("--", "TAKEN QUANTITY OUT OF LOOP: "+quantity_for_receive);
						

						 
						Log.e("PRODUCT ID (in else)",_product_id);
						
						
						HashMap<String,String> map=new HashMap<String,String>();
						map.put("so_id", getPreference("SO"));
						map.put("product_id",_product_id );
						map.put("quantity",roundTwoDecimals(quantity_for_receive));
						map.put("unit", _unit);
						map.put("product_category_id", productCatagory);
						map.put("batch_no", _batch_no);
						map.put("expire_date", _expire_date);
						map.put("current_inventory_id", _current_inventory_id);
						map.put("product_type_id",product_type_id);
						
						Log.e("INsert mapto SO stocks:", map.toString());
						Log.e("product_type_id:", product_type_id);
						
						if(!from.equalsIgnoreCase("NCP"))	
						db.InsertTable(map,"so_stocks");
						else
						{
							map.put("isStored","0");
							db.InsertTable(map,"ncp_stocks");
						}
						
		
						Toast.makeText(SO_Product_Received_DetailsActivity.this, "Save Successfully", Toast.LENGTH_LONG).show();
					}
					
					if(!from.equalsIgnoreCase("NCP"))	
						db.excQuery("UPDATE challan SET received_date = "+"'"+DateBtn.getText().toString()+"'"+", status = "+"'"+"1"+"'"+" WHERE chalan_id = "+"'"+chalan_id+"'"+"and so_id="+"'"+getPreference("SO")+"'");
					else
						db.excQuery("UPDATE ncp_challan SET received_date = "+"'"+DateBtn.getText().toString()+"'"+", status = "+"'"+"1"+"'"+" WHERE chalan_id = "+"'"+chalan_id+"'"+"and so_id="+"'"+getPreference("SO")+"'");
	
				
				} while (c.moveToNext());
			}
			
			
		}
		

	}
	
	
	
	public void UpdateReceiveQuantity()
	{
		for(int i=0;i<adapter1.TakenQuantity().size();i++)
		{
			String product_id=adapter1.TakenQuantity().get(i).get("product_id");
			String batch=adapter1.TakenQuantity().get(i).get("batch");
			String expire_date=adapter1.TakenQuantity().get(i).get("expire_date");
			String taken_quantity=adapter1.TakenQuantity().get(i).get("taken_quantity");
			String quantity=adapter1.TakenQuantity().get(i).get("quantity");
			String chalan_id=adapter1.TakenQuantity().get(i).get("chalan_id");
		
			Log.e("taken_quantity:", taken_quantity);
			Log.e("quantity:", quantity);

				db.excQuery("UPDATE challan_details SET received_quantity="+taken_quantity+" WHERE product_id="+product_id+" AND batch_no='"+batch+"' AND expire_date='"+expire_date+"' AND chalan_id='"+chalan_id+"'");
				Log.e("--","Taken Quantity update query: UPDATE challan_details SET received_quantity="+taken_quantity+" WHERE product_id="+product_id+" AND batch_no='"+batch+"' AND expire_date='"+expire_date+"'");
			
		}
	}
	
	public String GetTakenQuantity(String product_id, String batch_no, String expire_date)
	{
		Log.e("GetTakenQuantity", adapter1.TakenQuantity().toString());
		for(int i=0;i<adapter1.TakenQuantity().size();i++)
		{
			if(adapter1.TakenQuantity().get(i).get("product_id").equalsIgnoreCase(product_id) && adapter1.TakenQuantity().get(i).get("batch").equalsIgnoreCase(batch_no) && adapter1.TakenQuantity().get(i).get("expire_date").equalsIgnoreCase(expire_date))
				return adapter1.TakenQuantity().get(i).get("taken_quantity");
		}
		return "";
	}
	

	   public final boolean isInternetOn() {
	    	ConnectivityManager connec =  (ConnectivityManager)getSystemService(Context.CONNECTIVITY_SERVICE); 
	    	if ( connec.getNetworkInfo(0).getState() == NetworkInfo.State.CONNECTED ||
	    	connec.getNetworkInfo(0).getState() == NetworkInfo.State.CONNECTING ||
	    	connec.getNetworkInfo(1).getState() == NetworkInfo.State.CONNECTING ||
	    	connec.getNetworkInfo(1).getState() == NetworkInfo.State.CONNECTED ) {
	    	 
	    	return true;
	    	} else if ( connec.getNetworkInfo(0).getState() == NetworkInfo.State.DISCONNECTED ||  connec.getNetworkInfo(1).getState() == NetworkInfo.State.DISCONNECTED  ) {
	    	 
	    	return false;
	    	}
	    	return false; 
	    }

	
	@Override
	public boolean onKeyDown(int keyCode, KeyEvent event) {
		// TODO Auto-generated method stub
		if(keyCode==KeyEvent.KEYCODE_BACK)
		{
			Intent idd = new Intent(SO_Product_Received_DetailsActivity.this, SO_Receive_ProductActivity.class);
			idd.putExtra("From", from);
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

	@SuppressLint("NewApi")
	@Override
	public void onClick(View v) {
		// TODO Auto-generated method stub
		
		if(v.getId()==R.id.btn_back)
		{

			Intent idd = new Intent(SO_Product_Received_DetailsActivity.this, SO_Receive_ProductActivity.class);
			idd.putExtra("From", from);
			startActivity(idd);
			finish();
		}

		else if(v.getId()==R.id.btn_home){ 
			Intent intent = new Intent(SO_Product_Received_DetailsActivity.this, MainActivity.class);
			startActivity(intent);
			finish();  
		}
		
/*		if(v == DateBtn) {
			 showDialog(DATE_PICKER_ID1);
        }  
*/
	}


	 @Override
	    protected Dialog onCreateDialog(int id) {
	       
		      if(id==DATE_PICKER_ID1)
		      {
		    	     DatePickerDialog dialog = new DatePickerDialog(this, pickerListener1, year1, month1, day1);
		    	     
		    	    
		    	   String newDateString="";
		    	     DateFormat df = new SimpleDateFormat("yyyy-MM-dd"); 
		    	     Date startDate = null;

		    	     try {
		    	         try {
							startDate = df.parse(chalan_date);

						} catch (java.text.ParseException e) {
							// TODO Auto-generated catch block
							e.printStackTrace();
						}
		    	          newDateString = df.format(startDate);
		    	         System.out.println(newDateString);
		    	     } catch (ParseException e) {
		    	         e.printStackTrace();
		    	     }
		    	     
		    	     long timeMilli = startDate.getTime();
		    	     Log.e("ChalanDate", chalan_date);
		    	     Log.e("current date", ""+new Date().getTime());
		    	     Log.e("challan milis", ""+timeMilli);

		    	    dialog.getDatePicker().setMinDate(timeMilli);
		    	    dialog.getDatePicker().setMaxDate(System.currentTimeMillis());
		    	    return dialog;

		    	    
		    	    
		      }
		      return null;
	    }
	 
	 private DatePickerDialog.OnDateSetListener pickerListener1 = new DatePickerDialog.OnDateSetListener() {
		 
	        // when dialog box is closed, below method will be called.
	        @Override
	        public void onDateSet(DatePicker view, int selectedYear,
	                int selectedMonth, int selectedDay) {
	             
	        	
	        	
	            year1  = selectedYear;
	            month1 = selectedMonth;
	            day1  = selectedDay;
	            
	            String day="",month="";
	            if(day1<10)
	            day="0"+String.valueOf(day1);
	            else
	            day=String.valueOf(day1);	
	            if(month1+1<10)
	            	month="0"+String.valueOf(month1+1);
	            else
	            month=String.valueOf(month1+1);
	            Log.e("day","Day"+ String.valueOf(day));
	            Log.e("month", String.valueOf(month));

	            DateBtn.setText(new StringBuilder().append(day )
	                    .append("-").append(month).append("-").append(year1)
	                    .append(""));
	           }
	        };

	
	
	
	
}
