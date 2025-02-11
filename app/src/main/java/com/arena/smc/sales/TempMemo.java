package com.arena.smc.sales;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.database.Cursor;
import android.database.DatabaseUtils;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.Window;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import com.arena.smc.HelperClass.BonusTargetHelper;
import com.arena.smc.adaper.AdapterForTempMemo;
import com.arena.smc.util.ParentActivity;
import com.arena.smc.util.TempData;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;

public class TempMemo extends ParentActivity implements  OnClickListener{
	
	private Button btnBack, btnHome;
	TextView HeaderTitleTv, CodeNoTv;
	
//	    Button FromDateEd,ToDateEd;
	    private DatePickerDialog fromDatePickerDialog;
	    private DatePickerDialog toDatePickerDialog;
	    private SimpleDateFormat dateFormatter;
	    ArrayList<HashMap<String, String>> ItemListFromDB = new ArrayList<HashMap<String, String>>();
	    
	    ListView listView;

		BonusTargetHelper bonusTargetHelper ;
	
	 static final int DATE_PICKER_ID1 = 1111; 
	 static final int DATE_PICKER_ID2 = 2222; 

	 private int year1;
	 private int month1;
	 private int day1;
	 private int year2;
	 private int month2;
	 private int day2;
	 AdapterForTempMemo adapter;
	 ArrayList<HashMap<String, String>> Data;
	 DatabaseHandler db;
	 
		Button SaveToMemoButton;
	 
//	Button FromDate,ToDate;
	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		requestWindowFeature(Window.FEATURE_NO_TITLE);
		setContentView(R.layout.temp_memo);
		db=new DatabaseHandler(this);
		bonusTargetHelper = new BonusTargetHelper(this);
		TextView txtUser=(TextView)findViewById(R.id.txtUser);
		txtUser.setText(getPreference("UserName"));

		HeaderTitleTv = (TextView)findViewById(R.id.txtTitleName);
		CodeNoTv = (TextView)findViewById(R.id.txtSOCode);
		HeaderTitleTv.setText("Memo Web To App");
		CodeNoTv.setText(getPreference("FiscalYearID"));
		
		initiateButtons(btnBack, R.id.btn_back);
		initiateButtons(btnHome, R.id.btn_home); 

		DisplayMetrics dm = new DisplayMetrics();
		getWindowManager().getDefaultDisplay().getMetrics(dm);
		int width=dm.widthPixels/23;

		
		SaveToMemoButton = (Button)findViewById(R.id.SaveToMemoButton);

/*		LinearLayout layout = (LinearLayout)findViewById(R.id.layoutBg);
		LayoutParams params = new LayoutParams(LayoutParams.MATCH_PARENT,LayoutParams.MATCH_PARENT);            
		params.setMargins(width, 0, width, 0); 
		layout.setLayoutParams(params);
*/
		
		
//		ToDateEd=(Button)findViewById(R.id.ToDateEd);
//		btnSearch=(Button)findViewById(R.id.btnSearch);
		listView=(ListView)findViewById(R.id.list);
		
		/*TextView FromTv =(TextView)findViewById(R.id.FromTv);
		TextView ToTv =(TextView)findViewById(R.id.ToTv);*/

		
//		FromDateEd.setText("01/"+Month+"/"+Year);
		//FromDateEd.setText(Year+"-"+Month+"-01");
	    //ToDateEd.setText(sdf.format(lastDayOfMonth));
	    
//	 
		/*FromDateEd.setVisibility(View.GONE);
	    ToDateEd.setVisibility(View.GONE);
	    
	    FromTv.setVisibility(View.GONE);
	    ToTv.setVisibility(View.GONE);*/


		 DataView();
		 
		 SaveToMemoButton.setOnClickListener(new OnClickListener() {
			
			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub
				
				
				SoStockCheck();
			}
		});
		 
		
		
	
	}
	
	

	
	
	
	private void DataView()
	{
		ItemListFromDB.clear();
		

		Cursor c =db.rawQuery("SELECT * FROM memos_temp WHERE from_app='0' ORDER BY _id DESC");
	
		//Cursor c =myDB.rawQuery("SELECT * FROM memos ",null);//where memo_date>="+"'"+FromDateEd.getText().toString()+"'"+" and memo_date <="+"'"+ToDateEd.getText().toString()+"'", null);

		Log.e("Database Query","SELECT * FROM memos_temp WHERE from_app='0' ORDER BY _id DESC");
		Log.e("sdf", "Heeeeeeeeeeeeello");
		Log.e("Size:",String.valueOf(c.getCount()));
		
		if (c != null) {
			if (c.moveToFirst()) {
				do {

					HashMap<String, String> product_list_map = new HashMap<String, String>();

				       String outletName="";
				      String outletNameQ= "SELECT outlet_name FROM outlets WHERE outlet_id='"+c.getString(c.getColumnIndex("outlet_id"))+"'";
				        Cursor cursor=db.rawQuery(outletNameQ);
				        if(cursor!=null)
				        {
				        	if(cursor.moveToFirst())
				        	{
				        		do{
				        			Log.e("MEEEEEEOOOOOOOOOOOO:", cursor.getString(0));
				        			outletName=cursor.getString(0);
				        		}while(cursor.moveToNext());
				        	}
				        }


	        	    String date=DateFormatedConverter(c.getString(c.getColumnIndex("memo_date")));
					product_list_map.put("date",date);
					product_list_map.put("memo",c.getString(c.getColumnIndex("memo_no")));
					product_list_map.put("outlet",outletName);
					product_list_map.put("amount",c.getString(c.getColumnIndex("gross_value")));
					

					ItemListFromDB.add(product_list_map);


				} while (c.moveToNext());
			}


		}
		
		 adapter=new AdapterForTempMemo(TempMemo.this,ItemListFromDB);
		 listView.setAdapter(adapter);

	}

	public void UpdateMemo(String SelectedMemoID)
	{

		java.text.DateFormat dateFormat = new SimpleDateFormat("MMddHHmmssSSS");
		Calendar cal = Calendar.getInstance();
		String paymentTempId  ="P"+getPreference("SO")+dateFormat.format(cal.getTime());

		String query="SELECT * FROM memos_temp WHERE memo_no='"+SelectedMemoID+"'";
		Log.e("Memos Query:", query);
		Cursor cursor=  db.rawQuery(query);
		if(cursor!=null)
		{
			if(cursor.moveToFirst())
			{
				do{

					String memo_no=cursor.getString(1);
					String memo_date=cursor.getString(2);
					String memo_date_time=cursor.getString(3);
					String sales_person_id=cursor.getString(4);
					String sales_to=cursor.getString(5);
					String outlet_id=cursor.getString(6);
					String market_id=cursor.getString(7);
					String teritory_id=cursor.getString(8);
					String gross_value=cursor.getString(9);
					Double cash_received=cursor.getDouble(10);
					Double credit_amount=cursor.getDouble(11);
					String is_active=cursor.getString(12);
					String Latitude=cursor.getString(13);
					String Longitude=cursor.getString(14);
					String from_app=cursor.getString(15);
					String editable=cursor.getString(16);
					String isPushed=cursor.getString(17);
					String isDistributor=cursor.getString(18);
					String total_discount=cursor.getString(19);
					String updated_at=cursor.getString(20);


					HashMap<String,String> map= new HashMap<String,String>();
					map.put("memo_no", memo_no);
					map.put("memo_date", memo_date);
					map.put("memo_date_time", updated_at);
					map.put("sales_person_id", sales_person_id);
					map.put("sales_to", "");
					map.put("outlet_id", outlet_id);
					map.put("market_id", market_id);
					map.put("teritory_id", teritory_id);
					map.put("gross_value", gross_value);
					map.put("cash_received", ""+cash_received);
					map.put("credit_amount", ""+credit_amount);
					map.put("is_active", is_active);
					map.put("Latitude", Latitude);
					map.put("Longitude", Longitude);
					map.put("from_app", from_app);
					map.put("for_memo_delete", "1");
					map.put("editable", editable);
					map.put("isPushed", "0");
					map.put("provided_bonus", "0");
					map.put("isDistibutor",isDistributor);
					map.put("total_discount",total_discount);
					map.put("updated_at", updated_at);
					map.put("memoSync", "1");
					db.InsertTable(map, "memos");

					HashMap<String,String> map1=new HashMap<String,String>();
					map1.put("so_id", sales_person_id);
					map1.put("outlet_id", outlet_id);
					map1.put("gift_issue_id", ""+memo_no);
					map1.put("gift_issued_by", sales_person_id);
//					map1.put("gift_issue_date", getCurrentDate());
					map1.put("gift_issue_date", memo_date);
					map1.put("memo_no",""+memo_no);
					map1.put("isPushed","0");
					db.InsertTable(map1, "gift_issue");

					if(cash_received>0.0)
					{
						double depositBalance=0.0;
						String	DepositQuery = "SELECT deposit_balance_amount FROM deposit_balance";
						Cursor c1 =db.rawQuery(DepositQuery);
						if(c1!=null)
						{
							if(c1.moveToFirst())
							{
								do{
									depositBalance =c1.getDouble(0);

								}while(c1.moveToNext());
							}
						}

						String Total_depositBalance = roundTwoDecimals(depositBalance+cash_received);

						String UpdateDepositBalanceQuery="UPDATE deposit_balance SET deposit_balance_amount="+Total_depositBalance+" WHERE _id=1";
						Log.e("----", "-UpdateDepositBalanceQuery-"+UpdateDepositBalanceQuery);
						db.excQuery(UpdateDepositBalanceQuery);
					}




					/// Cash 	
					if(cash_received>0.0)
					{
						HashMap<String,String> map2=new HashMap<String,String>();
						map2.put("payment_temp_id", paymentTempId);
						map2.put("outlet_id", outlet_id);
						map2.put("memo_no",memo_no );
						map2.put("memo_value",gross_value );
						map2.put("due_amount","0" );
						map2.put("paid_amount",""+cash_received );
						map2.put("inst_type", "1");
						map2.put("bank_branch_id","" );
						map2.put("collect_date", memo_date);
						map2.put("memo_date",memo_date );
						map2.put("is_pushed", "0");
						db.InsertTable(map2, "payments");
					}
					
					
					/// Credit collection 
					if(credit_amount>0.0)
					{
						HashMap<String,String> mapcc=new HashMap<String,String>();
						mapcc.put("outlet_id", outlet_id);
						mapcc.put("date",memo_date );
						mapcc.put("memo_no", memo_no);
						mapcc.put("memo_value", gross_value);
						mapcc.put("collect_date", memo_date);
						mapcc.put("inst_type","1" );
						mapcc.put("due_amount", ""+credit_amount);
						mapcc.put("paid_amount", ""+cash_received);
						mapcc.put("isPushed", "0");
						db.InsertTable(mapcc, "credit_collections");
					}

					
					
					
					
					
				}while(cursor.moveToNext());
			}
		}

	}
	  

	public void UpdateMemoDetails(String SelectedMemoID)
	{
		String query="SELECT *FROM memo_details_temp WHERE memo_no='"+SelectedMemoID+"'";
		Log.e("MemosDetails Query:", query);
		Cursor cursor=  db.rawQuery(query);
		Log.e("memo_details__", DatabaseUtils.dumpCursorToString(cursor));

		if(cursor!=null)
		{
			if(cursor.moveToFirst())
			{
				do{
				/*	String memo_no=cursor.getString(0);
					String current_inventory_id=cursor.getString(1);
					String product_id=cursor.getString(2);
					String product_type=cursor.getString(3);
					String quantity=cursor.getString(4);
					String price=cursor.getString(5);
					String vat=cursor.getString(6);
					String bonus_id=cursor.getString(7);
					String memo_date=cursor.getString(8);
					String is_bonus=cursor.getString(9);
					String discount_amount=cursor.getString(10);
					String discount_type=cursor.getString(11);
					String policy_type=cursor.getString(12);
					String policy_id=cursor.getString(13);
					String Unit_id=cursor.getString(14);
					String updated_at=cursor.getString(15);*/


					String memo_no=cursor.getString(1);
					String current_inventory_id=cursor.getString(2);
					String product_id=cursor.getString(3);
					String product_type=cursor.getString(4);
					String quantity=cursor.getString(5);
					String price=cursor.getString(6);
					String vat=cursor.getString(7);
					String bonus_id=cursor.getString(8);
					String memo_date=cursor.getString(9);
					String is_bonus=cursor.getString(10);
					String discount_amount=cursor.getString(11);
					String discount_type=cursor.getString(12);
					String policy_type=cursor.getString(13);
					String selected_set=cursor.getString(14);
					String provided_qty=cursor.getString(15);
					String policy_id=cursor.getString(16);
					String virtual_product_id=cursor.getString(18);
					String Unit_id=cursor.getString(cursor.getColumnIndex("Unit_id"));
					String updated_at=cursor.getString(cursor.getColumnIndex("updated_at"));
					String target_policy=cursor.getString(cursor.getColumnIndex("target_policy"));

					HashMap<String,String> map1= new HashMap<String,String>();
					map1.put("memo_no", memo_no);
					map1.put("current_inventory_id", current_inventory_id);
					map1.put("product_id", product_id);
					map1.put("product_type", product_type);
					map1.put("quantity", quantity);
					map1.put("price", price);
					map1.put("vat", vat);
					map1.put("bonus_id", bonus_id);
					map1.put("memo_date",  memo_date);
					map1.put("is_bonus",  is_bonus);
					map1.put("discount_amount",  discount_amount);
					map1.put("discount_type",  discount_type);
					map1.put("policy_type",  policy_type);
					map1.put("selected_set",  selected_set);
					map1.put("provided_qty",  provided_qty);
					map1.put("policy_id",  policy_id);
					map1.put("target_policy",  target_policy);
					map1.put("virtual_product_id",  virtual_product_id);
					map1.put("Unit_id",  Unit_id);
					Log.e("Unit_id",Unit_id);
					map1.put("updated_at",  updated_at);
					if (target_policy!=null && !target_policy.equalsIgnoreCase("null"))
					CheckAndUpdateTarget(target_policy,quantity,product_id);


					db.InsertTable(map1, "memo_details");

					if(product_type.equalsIgnoreCase("1")) {
						HashMap<String,String> map2=new HashMap<String,String>();
						map2.put("gift_issue_id", ""+memo_no);
						map2.put("product_id", product_id);
						map2.put("quantity",quantity);
						db.InsertTable(map2, "gift_issue_details");
					}

					/*if(price.trim().equalsIgnoreCase(".00") && is_bonus.trim().equalsIgnoreCase("0"))
					{
						HashMap<String,String> map1= new HashMap<String,String>();
						map1.put("memo_no", memo_no);
						map1.put("current_inventory_id", current_inventory_id);
						map1.put("product_id", product_id);
						map1.put("product_type", product_type);
						map1.put("quantity", quantity);
						map1.put("price", price);
						map1.put("bonus_id", bonus_id);
						map1.put("memo_date",  memo_date);
						map1.put("is_bonus",  "1");
						map1.put("updated_at",  updated_at);
						db.InsertTable(map1, "memo_details");
					}
					else
					{
						HashMap<String,String> map1= new HashMap<String,String>();
						map1.put("memo_no", memo_no);
						map1.put("current_inventory_id", current_inventory_id);
						map1.put("product_id", product_id);
						map1.put("product_type", product_type);
						map1.put("quantity", quantity);
						map1.put("price", price);
						map1.put("bonus_id", bonus_id);
						map1.put("memo_date",  memo_date);
						map1.put("is_bonus",  "0");
						map1.put("updated_at",  updated_at);
						db.InsertTable(map1, "memo_details");
					}*/
					
				}while(cursor.moveToNext());
		}
	}

}
	private void CheckAndUpdateTarget(String policy_id,String qty,String product_id) {

		Log.e("CheckAndUpdateTarget",policy_id+" "+qty+" "+product_id);

		try {
			if (Integer.parseInt(policy_id) > 0 && Double.parseDouble(qty) > 0) {

				bonusTargetHelper.incrementAchiveQuantity(policy_id, product_id, qty);

			}
		}catch (Exception e) {

		}


	}
	
	public void UpdateSoStock(String SelectedMemoID)
	{

		//String query="SELECT product_id,current_inventory_id,sales_qty FROM memo_details WHERE memo_id='"+momoID111+"'";
		String query="SELECT case when virtual_product_id=0 Then product_id ELSE virtual_product_id end as product_id,current_inventory_id,quantity,unit_id FROM memo_details_temp WHERE memo_no='"+SelectedMemoID+"'";
		Log.e("Memos Query:", query);
		Cursor cursor=  db.rawQuery(query);
		if(cursor!=null)
		{
			if(cursor.moveToFirst())
			{
				do{
					double SalesQty=0.0;
					String productID=cursor.getString(0);
					String currentInventoryID=cursor.getString(1);
					if(
							cursor.getString(3).equalsIgnoreCase("null")
							|| cursor.getString(3).equalsIgnoreCase("0")
							|| cursor.getString(3)==null
					) {
						 SalesQty = Double.parseDouble(cursor.getString(2));
					}
					else
					{
						 SalesQty = Double.parseDouble(ConvertToDispencer(productID,cursor.getString(2),cursor.getString(3)));;

					}
					double SoStockQty = 0;
					Log.e("SalesQty", " "+SalesQty);
					UpdateSo_Stock(productID,SalesQty+"");

					/*String queryFirstRow="SELECT  * FROM so_stocks WHERE product_id='"+productID+"' and quantity>= LIMIT 1";
					Log.e("queryFirstRow", queryFirstRow);
					Cursor c=db.rawQuery(queryFirstRow);
					Log.e("Count","...."+ c.getCount());
					if(c!=null)
					{
						if(c.moveToFirst())
						{
							do{
								Log.e("PRODUCT ID", productID);
								Log.e("PRIMARY ID", c.getString(0));
								Log.e("vanStockQty", c.getString(c.getColumnIndex("quantity")));
								Log.e("SalesQty", ""+SalesQty);
								SoStockQty = Double.parseDouble(c.getString(c.getColumnIndex("quantity")));
								double netAmount = SoStockQty-SalesQty;
								String updateQuery="UPDATE so_stocks SET quantity= '"+roundTwoDecimals(netAmount)+"' WHERE _id='"+c.getString(0)+"'";
								Log.e("UPDATE QUERY",updateQuery);
								db.excQuery(updateQuery);
							}while(c.moveToNext());
						}
					}*/
					//  LoginActivity.myDB.execSQL("UPDATE product_for_add_vehicle_table SET product_quantity= product_quantity+ '"+SalesQty+"' WHERE product_id= '"+productID+"' AND current_invertory_id='"+currentInventoryID+"'");
				}while(cursor.moveToNext());
			}
		}


	}
	private String ConvertToDispencer(String product_id, String quantity, String measurement_unit_id) {

		String queryFirstRow="SELECT unit FROM so_stocks WHERE product_id='"+product_id+"'";
		Log.e("queryFirstRow", queryFirstRow);
		Cursor c=db.rawQuery(queryFirstRow);
		c.moveToFirst();
		if (c !=null && c.getCount()>0){
			if (c.getDouble(0)==Double.parseDouble(measurement_unit_id)){
				return quantity;
			}
		}


		String convert_to_unit="7";
		String product_unit_query="SELECT sale_unit_id FROM products WHERE product_id='"+product_id+"'";
		Log.e("queryFirstRow", queryFirstRow);
		Cursor sell_unit=db.rawQuery(queryFirstRow);
		sell_unit.moveToFirst();
		if (sell_unit !=null && sell_unit.getCount()>0){
			convert_to_unit = sell_unit.getString(0);
		}


		Double measurement_unit_idd=0.0;
		Double quantityd=0.0;
		try {

			quantityd = Double.parseDouble(quantity);

			measurement_unit_idd = Double.parseDouble(measurement_unit_id);
		}
		catch (Exception e){
			e.printStackTrace();
		}

		Log.e("ConvertToDispencer", product_id + " " + quantity + " " + measurement_unit_id);


		if (measurement_unit_idd == 7) {
			return quantity;
		}

		else {

			Cursor cursor = db.rawQuery("select qty_in_base from unit_details where product_id='" + product_id + "' and measurement_unit_id ='" + measurement_unit_id + "'");

			cursor.moveToFirst();

			if (cursor.getCount() > 0 && cursor != null) {

				quantityd = quantityd * cursor.getDouble(0);

				Cursor cursor1 = db.rawQuery("select qty_in_base from unit_details where product_id='" + product_id + "' and measurement_unit_id ='"+convert_to_unit+"'");

				cursor1.moveToFirst();

				if (cursor1.getCount() > 0 && cursor1 != null) {

					quantityd = quantityd / cursor1.getDouble(0);
				}

			} else {

				Cursor cursor1 = db.rawQuery("select qty_in_base from unit_details where product_id='" + product_id + "' and measurement_unit_id ='"+convert_to_unit+"'");

				cursor1.moveToFirst();

				if (cursor1.getCount() > 0 && cursor1 != null) {

					quantityd = quantityd / cursor1.getDouble(0);
					quantityd = Double.parseDouble(ParentActivity.SpecialroundTwoDecimals(quantityd + ""));
					Log.e("quantityd/", quantityd + "");

				}
				cursor1.close();
			}

			cursor.close();

			Log.e("ConvertToDispencer", product_id + " " + quantityd + " " + measurement_unit_id);

			return quantityd + "";

		}




	}
	public void UpdateSo_Stock(String product_id,String quantity)
	{
		String checkAmount= "SELECT  Cast(quantity as text),current_inventory_id,batch_no,expire_date,_id FROM so_stocks WHERE product_id= "+product_id+ " AND so_id="+getPreference("SO")+" AND quantity > 0 Order By  expire_date";
		Log.e("checkAmount1", checkAmount+"  "+quantity);
		Cursor cursor=db.rawQuery(checkAmount);
		double SellQuantity= Double.parseDouble(quantity);

		if(cursor!=null)
		{
			if(cursor.moveToFirst())
			{
				do{
					String inventoryID=cursor.getString(1);
					Log.e("Stock Amount1:", cursor.getString(0));
					Log.e("Inventory ID1:", cursor.getString(1));
					TempData.CurrentInventoryID=cursor.getString(1);
					double StrockQuantity= Double.parseDouble(cursor.getString(0));
					int _id = Integer.parseInt(cursor.getString(4));

					//------------------bappy------
					// int current_inventory_id = Integer.parseInt(cursor.getString(1));
					String quantity_value = cursor.getString(0);
					String batch_no = cursor.getString(2);
					String expire_date =  cursor.getString(3);
					Log.e("MemoExp",TempData.CurrentInventoryID+"->"+product_id+"->"+quantity_value+"->"+batch_no+"->"+expire_date);
					double consumedQuantity = 0.0;

					if(SellQuantity!=0)
					{
						String UpdateQunatity="";
						if(StrockQuantity>=SellQuantity)
						{
							UpdateQunatity=String.valueOf(StrockQuantity-SellQuantity);
							consumedQuantity = SellQuantity;
							SellQuantity=0;
						}
						else
						{
							UpdateQunatity=String.valueOf("0");
							SellQuantity=SellQuantity-StrockQuantity;
							consumedQuantity = StrockQuantity;
						}

						//------------------bappy------
						//MemoDetailsBatchExp(TempData.CurrentInventoryID, product_id, ""+consumedQuantity, batch_no, expire_date);
						Log.e("updateqtyold", StrockQuantity+" SellQuantity  "+quantity+" product_id  "+product_id+"UpdateQunatity "+UpdateQunatity);

						UpdateQunatity= ParentActivity.UpdateVanQuntityMinus(consumedQuantity,StrockQuantity,product_id,db);

						String update="UPDATE so_stocks SET quantity="+UpdateQunatity+" WHERE product_id="+product_id+ " AND so_id="+getPreference("SO")+" AND current_inventory_id='"+inventoryID+"' AND _id="+_id;
						Log.e("update", update);
						db.excQuery(update);
					}

				}while(cursor.moveToNext());
			}
		}
		Cursor cursor1=db.rawQuery(checkAmount);

		if(cursor1!=null)
		{
			if(cursor1.moveToFirst())
			{
				do{
					Log.e("Current Stock:", cursor1.getString(0));

				}while(cursor1.moveToNext());
			}
		}

	}
	
	public void SoStockCheck()
	{
		String Flag="1";
		String MemoNO="";
		String Memosquery="SELECT memo_no FROM memos_temp";
		Log.e("Memos Query:", Memosquery);
		Cursor cursorMemos=  db.rawQuery(Memosquery);
		if(cursorMemos!=null)
		{
			if(cursorMemos.moveToFirst())
			{
				do{
					
					MemoNO=cursorMemos.getString(0);
					
					//String query="SELECT product_id,current_inventory_id,sales_qty FROM memo_details WHERE memo_id='"+momoID111+"'";

					String query="SELECT case when virtual_product_id=0 Then product_id ELSE virtual_product_id end as product_id ,quantity FROM memo_details_temp WHERE memo_no='"+MemoNO+"'";
					Log.e("Memos Query:", query);
					Cursor cursor=  db.rawQuery(query);
					if(cursor!=null)
					{
						if(cursor.moveToFirst())
						{
							do{
								
								String productID=cursor.getString(0);
								double SalesQty=cursor.getDouble(1);
								double SoStockQty = 0;
								Log.e("productID", " "+productID);
								Log.e("SalesQty", " "+SalesQty);

								String queryFirstRow="SELECT  SUM(quantity) as quantity FROM so_stocks WHERE product_id='"+productID+"'";
								Log.e("queryFirstRow", queryFirstRow);
								Cursor c=db.rawQuery(queryFirstRow);
								Log.e("Count","...."+ c.getCount());
								if(c!=null)
								{
									if(c.moveToFirst())
									{
										do{
											Log.e("PRODUCT ID", productID);
											Log.e("So StockQty", ""+c.getDouble(0));
											Log.e("SalesQty", ""+SalesQty);
//											SoStockQty = Double.parseDouble(c.getString(c.getColumnIndex("quantity")));
											SoStockQty = c.getDouble(0);
											
										}while(c.moveToNext());
									}
								}
								
								
								Log.e("---PRODUCT ID-------", productID);
								Log.e("---So StockQty------", ""+SoStockQty);
								Log.e("--SalesQty---------", ""+SalesQty);
								
								if(SalesQty>SoStockQty)
								{
									
									Flag="0";
									Toast.makeText(TempMemo.this, "Stock Limit exceeds", Toast.LENGTH_LONG).show();
									Log.e("Flag------------", ""+Flag);
									
								}
									
							}while(cursor.moveToNext());
						}
					}
					
					
					if(Flag.equals("1"))
					{
						UpdateMemo(MemoNO);
						UpdateMemoDetails(MemoNO);
						UpdateSoStock(MemoNO);
						db.delete_Temp("memos_temp", MemoNO);
						db.delete_Temp("memo_details_temp", MemoNO);
					}
					/*else
					{
						Toast.makeText(TempMemoDetails.this, "Stock is not Available!", Toast.LENGTH_LONG).show();
					}*/
					
					Intent idd = new Intent(TempMemo.this, TempMemo.class);
					startActivity(idd);
					finish();
					
				}while(cursorMemos.moveToNext());
		}
	}

					
		
		
	}
	
	@Override
	public boolean onKeyDown(int keyCode, KeyEvent event) {
		// TODO Auto-generated method stub
		if(keyCode==KeyEvent.KEYCODE_BACK)
		{
			Intent idd = new Intent(TempMemo.this, SO_AccountEditAllActivity.class);
			startActivity(idd);
			finish();
			//return true;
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

			Intent idd = new Intent(TempMemo.this, SO_AccountEditAllActivity.class);
			startActivity(idd);
			finish();
		}

		else if(v.getId()==R.id.btn_home){ 
			Intent intent = new Intent(TempMemo.this, MainActivity.class);
			startActivity(intent);
			finish();  
		}

	 }
	
	
	
	

}
