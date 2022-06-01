package com.arena.smc.sales;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;

import com.arena.smc.adaper.AdapterForLastLifting;
import com.arena.smc.adaper.AdapterForMemoDetails;
import com.arena.smc.adaper.LastMemoViewAdapter;
import com.arena.smc.adaper.ProductNameForAddVehicleDeatils;
import com.arena.smc.util.ParentActivity;
import com.arena.smc.util.TempData;

import android.os.Bundle;
import android.app.Activity;
import android.app.DatePickerDialog;
import android.app.Dialog;
import android.app.DatePickerDialog.OnDateSetListener;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.KeyEvent;
import android.view.Menu;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.Window;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.LinearLayout.LayoutParams;
import android.widget.ListView;
import android.widget.TextView;

public class LastMemoViewActivity extends ParentActivity implements  OnClickListener{
	
	Button GoBtn;
//	Button FromDateEd, ToDateEd;
//	TextView MemoNoTv;
	
	private Button btnBack, btnHome;
	TextView HeaderTitleTv, CodeNoTv;
	 static final int DATE_PICKER_ID1 = 1111; 
	 static final int DATE_PICKER_ID2 = 2222;

	 private int year1;
	 private int month1;
	 private int day1;
	 private int year2;
	 private int month2;
	 private int day2;
     public static SQLiteDatabase myDB;
     ArrayList<HashMap<String, String>> Data=new   ArrayList<HashMap<String, String>>();

//     AdapterForLastLifting adapter;
     ListView list;
     LastMemoViewAdapter Adapter;

	String memo_no = "";

     DatabaseHandler db;

	TextView txtBonus,txtGift,txtTotal,txtPayment,txtCredit,txtDueChange,memoNo,outlateName,memoDate;
     
     private DatePickerDialog fromDatePickerDialog;
	    private DatePickerDialog toDatePickerDialog;
	    
	    private SimpleDateFormat dateFormatter;
	    
	    ArrayList<HashMap<String, String>> ItemListFromDB = new ArrayList<HashMap<String, String>>();
     @Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		requestWindowFeature(Window.FEATURE_NO_TITLE);
		setContentView(R.layout.last_memo_view);
		db=new DatabaseHandler(this);
		
		TextView txtUser=(TextView)findViewById(R.id.txtUser);
		txtUser.setText(getPreference("UserName"));


	
		DisplayMetrics dm = new DisplayMetrics();
		getWindowManager().getDefaultDisplay().getMetrics(dm);
		int width=dm.widthPixels/22;
//		int TopMargin=dm.widthPixels/15;
		
		

		 txtBonus=(TextView)findViewById(R.id.txtBonus);
		 txtGift=(TextView)findViewById(R.id.txtGift);
		 txtTotal=(TextView)findViewById(R.id.txtTotal);
		 txtPayment=(TextView)findViewById(R.id.txtPayment);
		 txtCredit=(TextView)findViewById(R.id.txtCredit);
		 txtDueChange=(TextView)findViewById(R.id.txtDueChange);
		 memoNo=(TextView)findViewById(R.id.MemoNo);
		 outlateName=(TextView)findViewById(R.id.outlatename);
		 memoDate=(TextView)findViewById(R.id.Memodate);




//		LastLiftDateTv = (TextView)findViewById(R.id.LastLiftDateTv);
//		MemoNoTv = (TextView)findViewById(R.id.MemoNoTv);
		list=(ListView)findViewById(R.id.list);
		HeaderTitleTv = (TextView)findViewById(R.id.txtTitleName);
		CodeNoTv = (TextView)findViewById(R.id.txtSOCode);
		HeaderTitleTv.setText("View Last Memo");
		CodeNoTv.setText(getPreference("SO"));
		initiateButtons(btnBack, R.id.btn_back);
		initiateButtons(btnHome, R.id.btn_home); 
		
		/*FromDateEd = (Button)findViewById(R.id.FromDateEd);
		ToDateEd = (Button)findViewById(R.id.ToDateEd);*/
		
		
		/*DateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");
		Date date = new Date();
		LastLiftDateTv.setText(dateFormat.format(date));*/
		
		
		Date today = new Date();  

        Calendar calendar = Calendar.getInstance();  
        calendar.setTime(today);  

        calendar.add(Calendar.MONTH, 1);  
        calendar.set(Calendar.DAY_OF_MONTH, 1);  
        calendar.add(Calendar.DATE, -1);  

        Date lastDayOfMonth = calendar.getTime();  

        DateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");  
        System.out.println("Today            : " + sdf.format(today));  
        System.out.println("Last Day of Month: " + sdf.format(lastDayOfMonth));
        
        String[] parts = sdf.format(lastDayOfMonth).split("/", 3);
		String Month = parts[1];  // 004
		String Year = parts[2];  // 004
		
		
		/*FromDateEd.setText("01/"+Month+"/"+Year);
	    ToDateEd.setText(sdf.format(lastDayOfMonth));*/
	    Lastlift();

		 Bonus();
		 Gift();
		 PaymentDetails();
//		 SaleAbleListForAll();

		 if(TempData.BonusShowList.toString().equalsIgnoreCase("[]"))
		 {
			 txtBonus.setVisibility(View.GONE);
		 }

		 txtBonus.setOnClickListener(new OnClickListener() {
			 @Override
			 public void onClick(View view) {
				 Intent idn = new Intent(LastMemoViewActivity.this, BonusShowListActivity.class);
				 startActivity(idn);
			 }
		 });
		
     }    

     private void memodetails(){

		String memoinfo = "select m.memo_no,m.memo_date,o.outlet_name  FROM memos as m LEFT JOIN outlets as o on m.outlet_id=o.outlet_id WHERE memo_no='"+memo_no+"'";
		Log.e("memoinfo",memoinfo);
		Cursor memoinfoc = db.rawQuery(memoinfo);
		 Log.e("memoinfo",memoinfoc.getCount()+"");
		 memoinfoc.moveToFirst();
		if (memoinfoc!=null && memoinfoc.getCount()>0){

			memoNo.setText(memo_no);
			outlateName.setText(memoinfoc.getString(2));
			memoDate.setText(memoinfoc.getString(1));

		}


	 }

 	private void Lastlift() {
		// TODO Auto-generated method stub
		ArrayList<HashMap<String,String>> Data=new ArrayList<HashMap<String,String>>();
		Data.clear();
		String memo_id1="SELECT DISTINCT memo_no FROM memos WHERE outlet_id = '"+getPreference("FiscalYearID")+"'  order by _id desc limit 1 ";
	    Log.e("MemoDetails",memo_id1);
	    Cursor cursor1=db.rawQuery(memo_id1);

	    if(cursor1!=null)
        {
        	if(cursor1.moveToFirst())
        	{
        		memo_no = cursor1.getString(0);
        		do{
        		
        		}while(cursor1.moveToNext());
        	}
	    
		String memo_id="SELECT product_id, quantity, price FROM memo_details WHERE memo_no='"+memo_no+"' AND product_type=0";
	    Log.e("MemoDetails",memo_id);
		
		Cursor cursor=db.rawQuery(memo_id);
		 Log.e("MemoDetails Count"," "+cursor.getCount());
	            if(cursor!=null)
	            {
	            	if(cursor.moveToFirst())
	            	{
	            		 String product_name="";
	            		 String product_id="";
	            		do{
	            			 Cursor c1=db.rawQuery("SELECT product_name,product_id From products WHERE product_id="+cursor.getString(0));
	            			  if(c1!=null)
	            			  {
	            				 if(c1.moveToFirst())
	            				 {
	            					 do{
	   	            				  product_name=c1.getString(0);
	   	            				product_id=c1.getString(1);

	            					 }while(c1.moveToNext());
	            				 }
	            					  
	            			  }
	            			  
	            			 String q="SELECT unit FROM van_stocks WHERE product_id="+product_id;
	            			  	String unit="";
	            			  Cursor cur=db.rawQuery(q);
	            			  
	            			  if(cur!=null)
	            			  {
	            				  if(cur.moveToFirst())
	            				  {
	            					  do{
	            						unit=cur.getString(0)  ;
	            					  }while(cur.moveToNext());
	            				  }
	            			  }
	            			  
	            			  HashMap<String,String> map=new HashMap<String,String>();
	            			  map.put("Product", product_name);
	            			  map.put("Quantity", cursor.getString(1));
	            			  map.put("unit", unit);
	            			  String tPrice=roundTwoDecimals(Double.parseDouble(cursor.getString(1))*Double.parseDouble(cursor.getString(2)));
	            			  map.put("Amount", String.valueOf(tPrice));
          			  
	            			  Data.add(map);
	            			  
	            		}while(cursor.moveToNext());
	            	}
	            }
	Log.e("Size", String.valueOf(Data.size()));
	
	  Adapter = new LastMemoViewAdapter(LastMemoViewActivity.this, Data, getPreference("SO"),memo_no);
      list.setAdapter(Adapter);



        }
		memodetails();
	}

	private void SaleAbleListForAll() {
		// TODO Auto-generated method stub


		ArrayList<HashMap<String,String>> Data=new ArrayList<HashMap<String,String>>();
		Data.clear();
		String memo_id="";
		memo_id="SELECT product_id, quantity, price FROM memo_details WHERE memo_no='"+TempData.SelectedMemoID+"'";
		Log.e("MemoDetails",memo_id);

		Cursor cursor=db.rawQuery(memo_id);
		if(cursor!=null)
		{
			if(cursor.moveToFirst())
			{
				String product_name="";
				do{
					String productId =cursor.getString(0);
					Log.e("productId: ", productId);
					Cursor c1=db.rawQuery("SELECT product_name From products WHERE product_id='"+productId+"'");
					Log.e("raw Query : ", "SELECT product_name From products WHERE product_id='"+productId+"'");
					if(c1!=null)
					{
						if(c1.moveToFirst())
						{
							do{
								product_name=c1.getString(0);
							}while(c1.moveToNext());
						}

					}
					HashMap<String,String> map=new HashMap<String,String>();
					map.put("product_name", product_name);
					map.put("quantity", String.valueOf(cursor.getDouble(1)));
					map.put("price", roundTwoDecimals(cursor.getDouble(2)));
					String tPrice=roundTwoDecimals(cursor.getDouble(1)*cursor.getDouble(2));
					map.put("total_price", String.valueOf(tPrice));
					map.put("product_id", cursor.getString(0));
					Data.add(map);

				}while(cursor.moveToNext());
			}
		}
		Log.e("Size", String.valueOf(Data.size()));

	/*	adapter=new AdapterForMemoDetails(MemoDetails.this,Data);
		ListView inst_list=(ListView)findViewById(R.id.inst_list);
		inst_list.setAdapter(adapter);*/

		TempData.INVOICE_DETAILS_FOR_ALL_PRODUCT=Data;


	}
	private void PaymentDetails() {

		Log.e("MemoTotalView test22 : ",TempData.MemoTotalView);

		String query="SELECT M.gross_value, M.cash_received, M.credit_amount, MR.market_name, TH.thana_name FROM memos M LEFT JOIN outlets O ON(M.outlet_id=O.outlet_id) LEFT JOIN markets MR ON(M.market_id=MR.market_id) LEFT JOIN thana TH ON(MR.thana_id=TH.thana_id)  WHERE M.memo_no='"+memo_no+"'";
		Log.e("MemoDetails",query);
		Cursor cursor=db.rawQuery(query);
		if(cursor!=null)
		{
			if(cursor.moveToFirst())
			{
				do{
					txtTotal.setText(cursor.getString(0));
					txtPayment.setText(cursor.getString(1));
					txtCredit.setText(cursor.getString(2));



					TempData.InvoiceTotal=cursor.getString(0);
					TempData.InvoicePayment=cursor.getString(1);
					TempData.InvoiceGrand=cursor.getString(2);



					TempData.tempThana=cursor.getString(4);
					TempData.tempMarket=cursor.getString(3);


					savePreference("Thana", cursor.getString(4));
					savePreference("Market", cursor.getString(3));

				}while(cursor.moveToNext());
			}
		}

		double PaymentTV=0.0;
		double TotalTV=0.0;
		if(!txtPayment.getText().toString().equals(""))
		{
			PaymentTV = Double.parseDouble(txtPayment.getText().toString());
		}

		if(!txtTotal.getText().toString().equals(""))
		{
			TotalTV = Double.parseDouble(txtTotal.getText().toString());
		}

		if(PaymentTV>TotalTV)
			txtDueChange.setText("Changed:");
		else
			txtDueChange.setText("Due:");


	}



	private void Bonus() {
		// TODO Auto-generated method stub
		ArrayList<HashMap<String,String>> bonusList=new ArrayList<HashMap<String,String>>();

		String memoQuery="SELECT product_id, quantity FROM memo_details WHERE memo_no='"+memo_no+"' AND product_type='2'";
		Log.e("memoQuery",memoQuery);
		Cursor cursor=db.rawQuery(memoQuery);
		if(cursor!=null)
		{
			if(cursor.moveToFirst())
			{
				String product_name="";
				do{
					Cursor c1=db.rawQuery("SELECT product_name From products WHERE product_id='"+cursor.getString(0)+"'");
					if(c1!=null)
					{
						if(c1.moveToFirst())
						{
							do{
								product_name=c1.getString(0);
							}while(c1.moveToNext());
						}

					}

					HashMap<String,String> map=new HashMap<String,String>();
					map.put("product_id", cursor.getString(0));
					map.put("product_name", product_name);
					map.put("quantity", cursor.getString(1));
					bonusList.add(map);
				}while(cursor.moveToNext());
			}
		}

		String bonus="";
		TempData.BonusShowList.clear();
		for(int i=0;i<bonusList.size();i++)
		{
			HashMap<String, String> map=bonusList.get(i);
			bonus=bonus+map.get("product_name")+"("+map.get("quantity")+")";

			HashMap<String, String> product_map = new HashMap<String, String>();

			product_map.put("bonus_name",map.get("product_name"));
			product_map.put("quantity",map.get("quantity"));


//            BonusItemList.add(product_map);
			TempData.BonusShowList.add(product_map);

			if(i!=bonusList.size()-1)
				bonus=bonus+", ";
		}
		if(bonus.length()>0)
		{
			TempData.TempBonus="";
			txtBonus.setText(bonus);
			TempData.TempBonus=bonus;
		}
		else
		{
			LinearLayout llBonus=(LinearLayout)findViewById(R.id.llBonus);
			llBonus.setVisibility(View.GONE);
		}
		//txtBonus.setText("Nill");
		TempData.BonusArrayList=bonusList;

	}


	private void Gift() {
		// TODO Auto-generated method stub
		ArrayList<HashMap<String,String>> giftList=new ArrayList<HashMap<String,String>>();

		String memoGIFTQuery="SELECT product_id, quantity FROM memo_details WHERE memo_no='"+memo_no+"' AND product_type='1'";
		Log.e("memoGIFTQuery",memoGIFTQuery);
		Cursor cursor=db.rawQuery(memoGIFTQuery);
		if(cursor!=null)
		{
			if(cursor.moveToFirst())
			{
				String product_name="";
				do{

					Log.e("product_id: ",cursor.getString(0));
					Log.e("quantity: ",cursor.getString(1));

					Log.e("memoGIFTQuery products","SELECT product_name From products WHERE product_id='"+cursor.getString(0)+"'");

					Cursor c1=db.rawQuery("SELECT product_name From products WHERE product_id='"+cursor.getString(0)+"'");

					if(c1!=null)
					{
						if(c1.moveToFirst())
						{
							do{
								product_name=c1.getString(0);

								Log.e("product_name: ",product_name);
							}while(c1.moveToNext());
						}

					}
					HashMap<String,String> map=new HashMap<String,String>();
					map.put("product_id", cursor.getString(0));
					map.put("product_name", product_name);
					map.put("quantity", cursor.getString(1));
					giftList.add(map);
				}while(cursor.moveToNext());
			}
		}

		Log.e("giftList : ", giftList.toString());

		String gift="";
		for(int i=0;i<giftList.size();i++)
		{
			HashMap<String, String> map=giftList.get(i);
			gift=gift+map.get("product_name")+"("+map.get("quantity")+")";
			if(i!=giftList.size()-1)
				gift=gift+", ";

			Log.e("gift: ", gift);
		}
		if(gift.length()>0)
		{
			txtGift.setText(gift);
			TempData.TempGift=gift;
		}
		else
		{
			LinearLayout llGift=(LinearLayout)findViewById(R.id.llGift);
			llGift.setVisibility(View.GONE);
		}
		TempData.GiftArrayList=giftList;
	}





	public void initiateButtons(Button btn, int id)
	{ 
		btn = (Button) findViewById(id);
		btn.setOnClickListener((OnClickListener) this);  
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
			Intent idd = new Intent(LastMemoViewActivity.this, OutletAccountActivity.class);
			startActivity(idd);
			finish();
			return true;
		}
		return super.onKeyDown(keyCode, event);

	}

	@Override
	public void onClick(View v) {
		// TODO Auto-generated method stub
		if(v.getId()==R.id.btn_back)
		{

			Intent idd = new Intent(LastMemoViewActivity.this, OutletAccountActivity.class);
			startActivity(idd);
			finish();
		}

		else if(v.getId()==R.id.btn_home){ 
			Intent intent = new Intent(LastMemoViewActivity.this, MainActivity.class);
			startActivity(intent);
			finish();  
		}
		
		
	}
	
	/* private void setDateTimeField() {
	        FromDateEd.setOnClickListener(this);
	        ToDateEd.setOnClickListener(this);
	        
	        Calendar newCalendar = Calendar.getInstance();
	        fromDatePickerDialog = new DatePickerDialog(this, new OnDateSetListener() {
	 
	            public void onDateSet(DatePicker view, int year, int monthOfYear, int dayOfMonth) {
	                Calendar newDate = Calendar.getInstance();
	                newDate.set(year, monthOfYear, dayOfMonth);
	                FromDateEd.setText(dateFormatter.format(newDate.getTime()));
	            }
	 
	        },newCalendar.get(Calendar.YEAR), newCalendar.get(Calendar.MONTH), newCalendar.get(Calendar.DAY_OF_MONTH));
	        
	        toDatePickerDialog = new DatePickerDialog(this, new OnDateSetListener() {
	 
	            public void onDateSet(DatePicker view, int year, int monthOfYear, int dayOfMonth) {
	                Calendar newDate = Calendar.getInstance();
	                newDate.set(year, monthOfYear, dayOfMonth);
	                ToDateEd.setText(dateFormatter.format(newDate.getTime()));
	            }
	 
	        },newCalendar.get(Calendar.YEAR), newCalendar.get(Calendar.MONTH), newCalendar.get(Calendar.DAY_OF_MONTH));
	 }*/
	/*
	 @Override
	    protected Dialog onCreateDialog(int id) {
	       
		      if(id==DATE_PICKER_ID1)
		      return new DatePickerDialog(this, myDateListener1, year1, month1,day1);
		      if(id==DATE_PICKER_ID2)
		      return  new DatePickerDialog(this, myDateListener2, year1, month1,day1);
		      return null;
	    }
	 */
	  /* private DatePickerDialog.OnDateSetListener myDateListener1 = new DatePickerDialog.OnDateSetListener() {
		      @Override
		      public void onDateSet(DatePicker arg0, int arg1, int arg2, int arg3) {
		    	 
		    	    int year1  = arg1;
		            int  month1 = arg2+1;
		            int  day1  = arg3;
		           
		          
		            
		            String day="",month="";
		            if(day1<10)
		            day="0"+String.valueOf(day1);
		            else
		            day=String.valueOf(day1);	
		            if(month1<10)
		            	month="0"+String.valueOf(month1);
		            else
		            month=String.valueOf(month1);
		            Log.e("day","Day"+ String.valueOf(day));
		            Log.e("month", String.valueOf(month));

		            
		            btnFromDate.setText(new StringBuilder().append(year1 )
		                    .append(".").append(month).append(".").append(day)
		                    .append(""));
		     
		    	 
		      }
		   };*/

		 /*  private DatePickerDialog.OnDateSetListener myDateListener2 = new DatePickerDialog.OnDateSetListener() {
			      @Override
			      public void onDateSet(DatePicker arg0, int arg1, int arg2, int arg3) {
			    	  int year1  = arg1;
			            int  month1 = arg2+1;
			            int  day1  = arg3;
			            String day="",month="";
			            if(day1<10)
			            day="0"+String.valueOf(day1);
			            else
			            day=String.valueOf(day1);	
			            if(month1<10)
			            	month="0"+String.valueOf(month1);
			            else
			            month=String.valueOf(month1);

			            
			            Log.e("day", String.valueOf(day));
			            Log.e("month", String.valueOf(month));
			            
			            btnTodate.setText(new StringBuilder().append(year1)
			                    .append(".").append(month).append(".").append(day)
			                    .append(""));
			     
			    	  
			    	 
			      }
			   }; 
*/

}
