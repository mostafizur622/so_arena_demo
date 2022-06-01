package com.arena.smc.sales;

import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.Window;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import com.arena.smc.adaper.MemoEditAdapter;
import com.arena.smc.util.ParentActivity;
import com.arena.smc.util.TempData;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Locale;



public class MemoEditActivity extends ParentActivity  implements OnClickListener{


	MemoEditAdapter Adapter;
	ListView list_add_vehicle_details;

	private Button btnBack, btnHome;
	TextView HeaderTitleTv, CodeNoTv;
	Button SaveBtn, CalculatorButton,DraftButton;
	EditText PaymentEd,etPayment;
	TextView TotalPrice, CreditTv,txtGift,txtBonus;

	ArrayList<Integer> num=new ArrayList<Integer>();
	String price="";
	Double SubTotal=0.0;
	String memoNo="";
	String date="";

	ArrayList<HashMap<String, String>> ItemListFromDB = new ArrayList<HashMap<String, String>>();
	ArrayList<HashMap<String, String>> GiftItem = new ArrayList<HashMap<String, String>>();
	ArrayList<HashMap<String, String>> Bonus= new ArrayList<HashMap<String, String>>();
	ArrayList<HashMap<String, String>> orderList=new ArrayList<HashMap<String, String>>();
	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		requestWindowFeature(Window.FEATURE_NO_TITLE);
		setContentView(R.layout.memo_edit);

		TextView txtUser=(TextView)findViewById(R.id.txtUser);
		txtUser.setText(getPreference("UserName"));

		myDB = openOrCreateDatabase("SMC_SALES_db", SQLiteDatabase.CREATE_IF_NECESSARY, null);
		myDB.setVersion(1);
		myDB.setLocale(Locale.getDefault());

		DisplayMetrics dm = new DisplayMetrics();
		getWindowManager().getDefaultDisplay().getMetrics(dm);
		int width=dm.widthPixels/15;

		list_add_vehicle_details = (ListView)findViewById(R.id.list);
		HeaderTitleTv = (TextView)findViewById(R.id.txtTitleName);
		CodeNoTv = (TextView)findViewById(R.id.txtSOCode);
		txtGift = (TextView)findViewById(R.id.txtGift);
		txtBonus = (TextView)findViewById(R.id.txtBonus);
	
		
		HeaderTitleTv.setText("Sales Memo Edit");
		CodeNoTv.setText(getPreference("FiscalYearID"));

		initiateButtons(btnBack, R.id.btn_back);
		initiateButtons(btnHome, R.id.btn_home); 


		TotalPrice = (TextView)findViewById(R.id.TotalTv);
		CreditTv = (TextView)findViewById(R.id.CreditTv);

		PaymentEd = (EditText)findViewById(R.id.PaymentAmountEd);
		SaveBtn = (Button)findViewById(R.id.SaveButton);
		CalculatorButton = (Button)findViewById(R.id.CalculatorButton);
		DraftButton = (Button)findViewById(R.id.DraftButton);
		etPayment=(EditText)findViewById(R.id.etPayment);
		
		Log.e("SALABLE LIST:", TempData.INVOICE_DETAILS.toString());
		
		Adapter = new MemoEditAdapter(this, TempData.INVOICE_DETAILS, getPreference("SO"),getPreference("FiscalYearID"));
		list_add_vehicle_details.setAdapter(Adapter);
		
		if(TempData.InstituteID.equalsIgnoreCase(""))
			etPayment.setText(TotalPrice.getText().toString());

		CreditTv.setText(String.valueOf(Double.parseDouble(TotalPrice.getText().toString())-Double.parseDouble(etPayment.getText().toString())));
		SaveBtn.setOnClickListener(new OnClickListener() {
			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub
			Log.e("PaymmentText",""+etPayment.getText().toString());
			if(EmptyPaymentValidation()&&CheckValidation())
				{
				Memo();
				Log.e("MEMO", memoNo);
				TempData.SalesMemoNo=memoNo;
				TempData.INVOICE_DETAILS.clear();
				orderList=Adapter.getAdapterHashMapList();
				Log.e("SiZED IN SAVE button:", String.valueOf(orderList.size()));
				
				Bonus=Adapter.getBonusMapList();	
				GiftItem=GiftItem;
				for(int i=0;i<orderList.size();i++)
				{
					//UpdateStock(orderList.get(i).get("product_id"),orderList.get(i).get("quantity"));
                    UpdateVan(orderList.get(i).get("product_id"),orderList.get(i).get("quantity"));
                    MemoDetails("0",orderList.get(i).get("product_id"),orderList.get(i).get("quantity"),orderList.get(i).get("general_price"),"");
 				}
				
				for(int i=0;i<Bonus.size();i++)
				{
					//UpdateStock(Bonus.get(i).get("product_id"),Bonus.get(i).get("quantity"));
                    UpdateVan(Bonus.get(i).get("product_id"),Bonus.get(i).get("quantity"));
                    MemoDetails("2",Bonus.get(i).get("product_id"),Bonus.get(i).get("quantity"),"","");
				}
			
				for(int i=0;i<GiftItem.size();i++)
				{
                    MemoDetails("1",GiftItem.get(i).get("product_id"),GiftItem.get(i).get("quantity"),"","");
                    UpdateVan(GiftItem.get(i).get("product_id"),GiftItem.get(i).get("quantity"));

				}
				
				   EntryForCreditCollection();
				   startActivity(new Intent(MemoEditActivity.this,MemoDetails.class));
				   finish();
				}  

			}
              
		});
	
	}
	
	
	public boolean EmptyPaymentValidation()
	{
		if(etPayment.getText().toString().equalsIgnoreCase(""))
		{
			Toast.makeText(getApplicationContext(), "Enter into payment field!", 1000).show();
			return false;
		}
		return true;
	}
	
	public boolean CheckValidation()
	{
		Log.e("INSTRITUTE-ID", "..........."+TempData.InstituteID);
		
		if(!TempData.InstituteID.equalsIgnoreCase(""))
		{
	       if(etPayment.getText().toString().equalsIgnoreCase("0"))
			return true;
	       else
	       {
				double total=Double.parseDouble(TotalPrice.getText().toString());
				double payment=Double.parseDouble(etPayment.getText().toString());
				 if(payment<total)
				 {
					 Toast.makeText(getApplicationContext(), "Partial payment not allowed!", 1000).show();
					 return false;
				 }
  
	       }
		}
		else
		{
			double total=Double.parseDouble(TotalPrice.getText().toString());
			double payment=Double.parseDouble(etPayment.getText().toString());
			 if(payment<total)
			 {
				 Toast.makeText(getApplicationContext(), "Partial payment not allowed!", 1000).show();
				 return false;
			 }
		}
		return true;
	}

	

	
	public void  EntryForCreditCollection()
	{  
		
		double dueAmount=0.0;
		double memo_value = Double.parseDouble(TotalPrice.getText().toString());
		double paid_amount = Double.parseDouble(etPayment.getText().toString());
		
		Log.e("payment amount:", etPayment.getText().toString());
		if(paid_amount ==0.0)
		{
				dueAmount=memo_value;
		}
		else
		{  
			dueAmount=memo_value-paid_amount;	
		}
		if(dueAmount>=0.0)
		{
		
		Log.e("payment amount:", etPayment.getText().toString());
		ArrayList<String> addCreditData=new ArrayList<String>();
		addCreditData.add("credit_collection_list_table");
		addCreditData.add(TempData.OutletID);
		addCreditData.add(getCurrentDate());
		addCreditData.add(memoNo);
		addCreditData.add(TempData.InvoiceTotal);
		addCreditData.add(getCurrentDate());
		addCreditData.add("");//INTRUMENT TYPE
		addCreditData.add(String.valueOf(dueAmount));
		addCreditData.add(etPayment.getText().toString());
		InsertTable(addCreditData);
		}
		
	}
	
	public void Memo()
	{
		
		String lat=""+new GPSTracker(getApplicationContext()).getLatitude();
		String lng=""+new GPSTracker(getApplicationContext()).getLongitude();
	
		ArrayList<String> memo=new ArrayList<String>();
		memo.add("memos");
		memo.add(memoNo);
		memo.add(date);
		memo.add(getPreference("SO"));
		memo.add("0");
		memo.add(TempData.OutletID);
		memo.add(TempData.MarketID);
		memo.add(TempData.TeritoryID);
		memo.add(TotalPrice.getText().toString());
		memo.add(etPayment.getText().toString());
		memo.add(CreditTv.getText().toString());
		memo.add("1");
		memo.add(lat);
		memo.add(lng);
		memo.add("0");
		memo.add(getPreference("Market"));
		memo.add(getPreference("Thana"));

		
		InsertTable(memo);
		
	
		Log.e("Outside Check!","Checkede!");
		double paymentAmount=0.0;
		
		double memo_value = Double.parseDouble(TotalPrice.getText().toString());
		double paid_amount = Double.parseDouble(etPayment.getText().toString());
		if(paid_amount !=0.0)
		{
			Log.e("Check!","Checkede!");
		ArrayList<ArrayList<String>> InsertTABLE=new ArrayList<ArrayList<String>>();
		ArrayList<String> Payment_Table=new ArrayList<String>();
		Payment_Table.add("payment_table");
		Payment_Table.add(TempData.OutletID);
		Payment_Table.add(memoNo);
		Payment_Table.add(TotalPrice.getText().toString());
		Payment_Table.add("");
		
		
		if(paid_amount !=0.0)
		{
			if(paid_amount>memo_value)
				paymentAmount=memo_value;
			else
				paymentAmount=paid_amount;
			
		}
		else
		{  

			paymentAmount=0.0;	

		}
		
		
		Log.e("PAYMENT_AMOUNT", "......"+paymentAmount);
		Payment_Table.add(String.valueOf(paymentAmount));
		Payment_Table.add("1");
		Payment_Table.add("");
		Payment_Table.add("");
		Payment_Table.add(getCurrentDate());
		Payment_Table.add(getCurrentDate());
		Payment_Table.add("0");
		InsertTable(Payment_Table);
		}


	}
	
	public void MemoDetails(String type,String product_id,String qunatity,String price,String product_price_id)
	{
        Log.e("TempData.CurrentInventoryID", TempData.CurrentInventoryID);
        ArrayList<String> memodetails=new ArrayList<String>();
        memodetails.add("memo_details");
        memodetails.add(memoNo);
        memodetails.add(TempData.CurrentInventoryID);
        memodetails.add(product_id);
        memodetails.add(type);
        memodetails.add(qunatity);
        memodetails.add(price);
        memodetails.add(product_price_id);
        memodetails.add("0");
        memodetails.add(getCurrentDate());
	    InsertTable(memodetails);
	}
	
	

	
	public void UpdateVan(String product_id,String quantity)
	{
        String checkAmount= "SELECT product_quantity,current_invertory_id,batch_no,expire_date,_id FROM product_for_add_vehicle_table WHERE product_id= "+product_id+ " AND so_id="+getPreference("SO")+" Order By batch_no, expire_date";
        Log.e("checkAmount1", checkAmount);
        Cursor cursor=myDB.rawQuery(checkAmount,null);
 		  int SellQuantity= Integer.parseInt(quantity);

        if(cursor!=null)
        {
       	 if(cursor.moveToFirst())
       	 {
       		 do{
       			String inventoryID=cursor.getString(1);
       			 Log.e("Stock Amount1:", cursor.getString(0));
       			 Log.e("Inventory ID1:", cursor.getString(1));
       		     TempData.CurrentInventoryID=cursor.getString(1);
    		     int StrockQuantity= Integer.parseInt(cursor.getString(0));
    		     int _id = Integer.parseInt(cursor.getString(4));
   
       		   if(SellQuantity!=0)
       		   {
	       		     String UpdateQunatity="";
	       		     if(StrockQuantity>=SellQuantity)
	       		     {
	       		      UpdateQunatity=String.valueOf(StrockQuantity-SellQuantity);
	       		      SellQuantity=0;
	       		     }
	       		     else
	       		     {
	       		    	UpdateQunatity=String.valueOf("0");
	       		    	SellQuantity=SellQuantity-StrockQuantity;
	       		     }
	                 String update="UPDATE product_for_add_vehicle_table SET product_quantity="+UpdateQunatity+" WHERE product_id="+product_id+ " AND so_id="+getPreference("SO")+" AND current_invertory_id="+inventoryID+" AND _id="+_id;
	                 Log.e("update", update);
	                 myDB.execSQL(update);
       		   }
                 
       		 }while(cursor.moveToNext());
       	 }
        }
 	}   
    
	
	



	

	@Override
	public boolean onKeyDown(int keyCode, KeyEvent event) {
		// TODO Auto-generated method stub
		if(keyCode==KeyEvent.KEYCODE_BACK)
		{
			Intent idd = new Intent(MemoEditActivity.this, MemoDetails.class);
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

			Intent idd = new Intent(MemoEditActivity.this, MemoDetails.class);
			startActivity(idd);
			finish();
		}

		else if(v.getId()==R.id.btn_home){ 
			Intent intent = new Intent(MemoEditActivity.this, MainActivity.class);
			startActivity(intent);
			finish();  
		}

	}


	
}
