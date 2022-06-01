package com.arena.smc.sales;

import java.util.ArrayList;
import java.util.HashMap;

import com.arena.smc.adaper.DoctorVisitProductsAdaper;
import com.arena.smc.adaper.Doctor_Item_Add_ShowAdaper;
import com.arena.smc.util.ParentActivity;
import com.arena.smc.util.TempData;

import android.os.Bundle;
import android.app.Activity;
import android.content.Intent;
import android.database.Cursor;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.KeyEvent;
import android.view.Menu;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.Window;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.AdapterView.OnItemSelectedListener;
import android.widget.LinearLayout.LayoutParams;
import android.widget.ScrollView;
import android.widget.Spinner;

public class SessionGiftSampleActivity extends ParentActivity implements OnClickListener{
	
	Button btnSave, btnAdditems;
	
	Spinner SessionNameSp;
	
	
	Doctor_Item_Add_ShowAdaper dataAdaper;
	
	
	ArrayList<String> SESSIONID=new ArrayList<String>();
	ArrayList<String> SESSIONNAME=new ArrayList<String>();
	ArrayList<String> SESSION_MALE=new ArrayList<String>();
	ArrayList<String> SESSION_FEMALE=new ArrayList<String>();
	
	String _SESSIONID,_SESSIONNAME, _SESSION_MALE,_SESSION_FEMALE;

	ArrayList<HashMap<String, String>> ItemListFromDB = new ArrayList<HashMap<String, String>>();
	
	
	private Button btnBack, btnHome;
	TextView HeaderTitleTv, CodeNoTv;
	
	 DatabaseHandler db;
	

	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		requestWindowFeature(Window.FEATURE_NO_TITLE);
		setContentView(R.layout.session_gift_sample);
		
		db=new DatabaseHandler(this);
		
		TextView txtUser=(TextView)findViewById(R.id.txtUser);
		txtUser.setText(getPreference("UserName"));

		TextView SessionNameTV=(TextView)findViewById(R.id.SessionNameTV);
		addAsMandetory(SessionNameTV, "Session Name:");

		
		final DisplayMetrics dm = new DisplayMetrics();
		getWindowManager().getDefaultDisplay().getMetrics(dm);
		int width=dm.widthPixels/22;
		
		
		LinearLayout layout = (LinearLayout)findViewById(R.id.layoutbody);
		LayoutParams params = new LayoutParams(LayoutParams.MATCH_PARENT,LayoutParams.MATCH_PARENT);            
		params.setMargins(width, 0, width, 0); 
		layout.setLayoutParams(params);
		
		
	
		SessionNameSp = (Spinner)findViewById(R.id.spSessionName);
		btnSave = (Button)findViewById(R.id.btnSave);
		btnAdditems = (Button)findViewById(R.id.btnAdditems);
	    
	    
	    HeaderTitleTv = (TextView)findViewById(R.id.txtTitleName);
		CodeNoTv = (TextView)findViewById(R.id.txtSOCode);
		HeaderTitleTv.setText("Session Gift and Sample");
		CodeNoTv.setText(getPreference("SO"));
		
		initiateButtons(btnBack, R.id.btn_back);
		initiateButtons(btnHome, R.id.btn_home); 
		
		SessionParse();
		
		SessionNameSp.setOnItemSelectedListener(new OnItemSelectedListener() {

			@Override
			public void onItemSelected(AdapterView<?> arg0, View arg1,
					int arg2, long arg3) {
				// TODO Auto-generated method stub

				if(arg2>0){
					_SESSIONID = SESSIONID.get(arg2);
					TempData.SESSIONID = _SESSIONID;
				}
				
				 
			}

			@Override
			public void onNothingSelected(AdapterView<?> arg0) {
				// TODO Auto-generated method stub

			}
		});
		
	

		btnAdditems.setOnClickListener(new OnClickListener() {

			@Override
			public void onClick(View v) {
				
				ItemListFromDB.clear();
				
				String sessionID="";

				db.getReadableDatabase();
				
				 Cursor c3= db.rawQuery("SELECT session_id FROM session_product WHERE session_id='"+_SESSIONID+"' GROUP BY session_id");
		         if(c3!=null)
		         {
		        	 if(c3.moveToFirst())
		        	 {
		        		 do{
		        			 sessionID = c3.getString(0);
		        			 
		        		  }while(c3.moveToNext());
		        	 }
		         }

		         c3.close();


		         
		         if(!sessionID.equalsIgnoreCase(""))
		        	 
		         {
		        	 double session_quantity = 0.0;
					 Cursor c2= db.rawQuery("SELECT product_id, quantity FROM session_product WHERE session_id='"+sessionID+"'");
			         if(c2!=null)
			         {
			        	 if(c2.moveToFirst())
			        	 {
			        		 do{
			        			String  _product_id = c2.getString(0);
			        			session_quantity = c2.getDouble(1);
			        			
			        			Cursor c= db.rawQuery("SELECT quantity FROM van_stocks WHERE  product_id = '"+_product_id+"'");
						        double stockqty=0; 
						         if(c!=null)
						         {
						        	 if(c.moveToFirst())
						        	 {
						        		 do{
						        			 stockqty=session_quantity+c.getDouble(0);
						        			 
						        			 HashMap<String, String> product_list_map = new HashMap<String, String>();

												
												product_list_map.put("product_id",_product_id);
//												product_list_map.put("product_name",product_name);
												ItemListFromDB.add(product_list_map);
												
						        			 
						        			 Log.e("vanqty", ""+c.getDouble(0));
						        			 
						        			 Log.e("Total vanqty", ""+stockqty);
						        		 }while(c.moveToNext());
						        	 }
						         }
			        			 
			        		  }while(c2.moveToNext());
			        	 }
			         }

			         c2.close();

		         }
		         else
		         {

		        	 Cursor c2 = db.rawQuery("SELECT product_id, product_name, product_type_id FROM products where product_type_id in (2,3)");
						if (c2 != null) {
							if (c2.moveToFirst()) {
								do {

									String product_id = c2.getString(0);
									String product_name = c2.getString(1);
									String product_type_id = c2.getString(2);
									
									Cursor c1 = db.rawQuery("SELECT product_id FROM van_stocks  where product_id='"+product_id+"'");
									if (c1!= null) {
										if (c1.moveToFirst()) {
											do {
												
												String productID = c1.getString(0);
												
												Log.e("~~~~~~~~~~~~~~~~~~~~", "product_id : "+productID);
												Log.e("~~~~~~~~~~~~~~~~~~~~", "product_name : "+product_name);
												Log.e("~~~~~~~~~~~~~~~~~~~~", "product_type_id : "+product_type_id);
												

											
												HashMap<String, String> product_list_map = new HashMap<String, String>();

												
												product_list_map.put("product_id",productID);
//												product_list_map.put("product_name",product_name);
//												product_list_map.put("product_type_id",product_type_id);
												ItemListFromDB.add(product_list_map);
											
												
												
											}while (c1.moveToNext());
										}	
									}
									c1.close();
									
							

								} while (c2.moveToNext());
							}			

						}

					 c2.close();
		         }
		         
						
						
						Log.e("---------", ""+ItemListFromDB.toString());
						if(CheckValidation())
						{
							savePreference("SessionIdPosition", SessionNameSp.getSelectedItemPosition()+"");
							Intent idn =new Intent(SessionGiftSampleActivity.this,DoctorVisitProductActivity.class);
							idn.putExtra("ActivityName", "SessionGiftSampleActivity");
							startActivity(idn);
						}
				
				db.close();
				//finish();

			}
		});

		
		btnSave.setOnClickListener(new OnClickListener() {
			
			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub
				
										
				
					if(CheckValidation())
					{
						String queryVan="SELECT session_id FROM session  WHERE session_id='"+_SESSIONID+"'";
						Cursor c2=db.rawQuery(queryVan);
						Log.e("Session Query Count:", ".."+c2.getCount());
								if(c2.getCount() > 0)
								{
									if(c2.moveToFirst())
									{
										do{

											String session_id = c2.getString(0);
											if(!session_id.equals(""))
											{
												ProductAddVan(_SESSIONID);
												
											}
											
										}while(c2.moveToNext());
									}
									
								}
											

						if(hasStock())
						{
							
							String query="SELECT session_id FROM session  WHERE session_id='"+_SESSIONID+"'";
							Cursor c=db.rawQuery(query);
							Log.e("Session Query Count:", ".."+c.getCount());
									if(c.getCount() > 0)
									{
										if(c.moveToFirst())
										{
											do{

												String session_id = c.getString(0);
												if(!session_id.equals(""))
												{
													db.deleteRowOFSession("session_product", session_id);
													
												}
												
											}while(c.moveToNext());
										}
										
									}
							
						for(int i =0;i<TempData.TotalProductList.size();i++)
						{
							HashMap<String, String> mapContent = new HashMap<String, String>();
							mapContent = TempData.TotalProductList.get(i);

							String productId = mapContent.get("product_id");
							String Quantity = mapContent.get("quantity");

							Log.e("NNNNNNNNNNNNNNNNNN", "NNNNNNNNN  _SESSIONID  NNNNNNNNNNNN" +_SESSIONID);
							HashMap<String,String> map= new HashMap<String,String>();
							map.put("session_id", TempData.SESSIONID);
							map.put("product_id", productId);
							map.put("quantity", Quantity);
							db.InsertTable(map, "session_product");
						}

						for(int i=0;i<TempData.TotalProductList.size();i++)
						{
							Log.e("PRODUCT_ID TotalProduct ", TempData.TotalProductList.get(i).get("product_id"));
							savePreference(TempData.TotalProductList.get(i).get("product_id"),"");
							Log.e("-----TotalProduct------", ""+getPreference(TempData.TotalProductList.get(i).get("product_id")));
						}
						
						for(int i=0;i<TempData.GiftProductList.size();i++)
						{
							Log.e("PRODUCT_ID GiftProduct", TempData.GiftProductList.get(i).get("product_id"));
							savePreference(TempData.GiftProductList.get(i).get("product_id"),"");
							Log.e("------GiftProduct-----", ""+getPreference(TempData.TotalProductList.get(i).get("product_id")));
						}
						
						for(int i=0;i<TempData.SampleProductList.size();i++)
						{
							Log.e("PRODUCT_ID SampleProduct ", TempData.SampleProductList.get(i).get("product_id"));
							savePreference(TempData.SampleProductList.get(i).get("product_id"),"");
							Log.e("-SampleProduct: ", ""+getPreference(TempData.TotalProductList.get(i).get("product_id")));
						}
											
						
						UpdateVan();
						
						TempData.SampleProductList.clear();
						TempData.GiftProductList.clear();
						TempData.TotalProductList.clear();
						TempData.ProductQuantity.clear();
						TempData.chxSelected.clear();


						savePreference("SessionIdPosition", "NO PREFERENCE");

						Intent idn = new Intent(SessionGiftSampleActivity.this,SessionListActivity.class);
						startActivity(idn);
						finish();
						Toast.makeText(SessionGiftSampleActivity.this, "Save Successfully", Toast.LENGTH_LONG).show();
					
					}
					
					else
						Toast.makeText(SessionGiftSampleActivity.this, "Check Van stock!!", Toast.LENGTH_LONG).show();
		
					}
					}
			
		});
	
	}
	
	
	public Boolean hasStock()
	{
        Boolean reBool=true;
		for(int i=0;i<TempData.TotalProductList.size();i++)
		{
			String productId = TempData.TotalProductList.get(i).get("product_id");
			double Quantity = Double.parseDouble(TempData.TotalProductList.get(i).get("quantity"));
			Log.e("....productId", productId);
			Log.e("...Quantity", ""+Quantity);
		
            Cursor c=db.rawQuery("SELECT Sum(quantity) FROM van_stocks WHERE product_id="+productId);
            Log.e("output","SELECT quantity FROM van_stocks WHERE product_id="+productId);
            if(c.getCount()==0)
            	reBool=false;
			if(c.getCount()>0)
			{
				if(c.moveToFirst())
					do{
						double stockQty = Double.parseDouble(c.getString(0));
						Log.e("stockQty", "..."+stockQty+"  Quantity ="+Quantity+" productId"+productId);
						
						if(Quantity>stockQty)
							reBool=false;
					  }while(c.moveToNext());
			}
		}
		
		return reBool;
	}
	
	public void UpdateVan()
	{
		for(int i=0;i<TempData.TotalProductList.size();i++)
		{
			Double quantity = 0.0;
					
					String productId = TempData.TotalProductList.get(i).get("product_id");
					double Quantity = Double.parseDouble(TempData.TotalProductList.get(i).get("quantity"));
					//String UpdateQueryVan="UPDATE van_stocks SET quantity=quantity-"+Quantity+" WHERE product_id="+productId+" AND _id='(SELECT MAX(_id) FROM van_stocks WHERE product_id="+productId+")'";
			String getVanStock = "Select quantity from van_stocks WHERE product_id="+productId+" AND _id=(SELECT MAX(_id) FROM van_stocks WHERE product_id="+productId+")";
				Cursor c = db.rawQuery(getVanStock);
				 c.moveToFirst();
				if (c!=null && c.getCount()>0){
					quantity = c.getDouble(0);

				}


					String UpdateQueryVan="UPDATE van_stocks SET quantity="+ParentActivity.UpdateVanQuntityMinus(Quantity,quantity,productId,db)+" WHERE product_id="+productId+" AND _id=(SELECT MAX(_id) FROM van_stocks WHERE product_id="+productId+")";
					Log.e("SESSION UpdateVanStock", UpdateQueryVan);
					db.excQuery(UpdateQueryVan);

			//UpdateVan(productId,Quantity+"");
			
		}
 }

	public void UpdateVan(String product_id,String quantity)
	{
		String checkAmount= "SELECT quantity,current_inventory_id,batch_no,expire_date,_id FROM van_stocks WHERE product_id= "+product_id+ " AND so_id="+getPreference("SO")+" AND quantity > 0 Order By  expire_date";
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

						String update="UPDATE van_stocks SET quantity="+UpdateQunatity+" WHERE product_id="+product_id+ " AND so_id="+getPreference("SO")+" AND current_inventory_id='"+inventoryID+"' AND _id="+_id;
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


	public void ProductAddVan(String SESSIONID)
	{
		String Outerquery="SELECT product_id, quantity FROM session_product WHERE session_id='"+SESSIONID+"'";
		Cursor c2=db.rawQuery(Outerquery);
		Log.e("Session Query Count:", ".."+c2.getCount());
				if(c2.getCount() > 0)
				{
					if(c2.moveToFirst())
					{
						do{

							String productId = c2.getString(0);
							Double session_qty = c2.getDouble(1);
							
							
							String query="SELECT quantity,_id FROM van_stocks WHERE product_id='"+productId+"' order by expire_date ASC LIMIT 1";
							Cursor c=db.rawQuery(query);
							Log.e("Session Query Count:", query+".."+c.getCount());
									if(c.getCount() > 0)
									{
										if(c.moveToFirst())
										{
											do{

												
												Double van_qty = session_qty+c.getDouble(0);
												
												String UpdateQueryVan="UPDATE van_stocks SET quantity='"+van_qty+"' WHERE product_id='"+productId+"' and _id ='"+c.getString(1)+"'";
												Log.e("SESSION UpdateVanStock", UpdateQueryVan);
												db.excQuery(UpdateQueryVan);
												
												
											}while(c.moveToNext());
										}
										
									}
									
							
						}while(c2.moveToNext());
					}
					
				}
				
	}
	
	public void initiateButtons(Button btn, int id)
	{ 
		btn = (Button) findViewById(id);
		btn.setOnClickListener((OnClickListener) this);  
	}
	
	private void SessionParse()
	{
		SESSIONID.clear();
		SESSIONNAME.clear();		
	
		SESSIONNAME.add("Select Session");
		SESSIONID.add("0");

		
		
		Cursor c = db.rawQuery("SELECT * FROM session where is_held='1'");
		if (c != null) {
			if (c.moveToFirst()) {
				do {

					String designation_id = c.getString(c.getColumnIndex("session_id"));
					String designation_name = c.getString(c.getColumnIndex("session_name"));
					
					SESSIONID.add(designation_id);
					SESSIONNAME.add(designation_name);
					
				} while (c.moveToNext());


			}

			if(!getPreference("SessionIdPosition").equals("NO PREFERENCE")){
				int position=Integer.parseInt(getPreference("SessionIdPosition"));
				if (position>=SESSIONID.size()) {
					SessionNameSp.setSelection(0, true);
					savePreference("SessionIdPosition","0");

				}


			}
			
			ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(SessionGiftSampleActivity.this,R.layout.spinner_text, SESSIONNAME);
			dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
			SessionNameSp.setAdapter(dataAdapter);
			
			if(!getPreference("SessionIdPosition").equals("NO PREFERENCE")){
				int position=Integer.parseInt(getPreference("SessionIdPosition"));
				SessionNameSp.setSelection(position, true);
				
				
			}
			
		}
		
	}

	@Override
	public boolean onKeyDown(int keyCode, KeyEvent event) {
		// TODO Auto-generated method stub
		if(keyCode==KeyEvent.KEYCODE_BACK)
		{
			Intent idd = new Intent(SessionGiftSampleActivity.this, SessionListActivity.class);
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

			Intent idd = new Intent(SessionGiftSampleActivity.this, SessionListActivity.class);
			startActivity(idd);
			finish();
		}

		else if(v.getId()==R.id.btn_home){ 
			Intent intent = new Intent(SessionGiftSampleActivity.this, MainActivity.class);
			startActivity(intent);
			finish();  
		}
	}

	
	
	
	@Override
	protected void onResume() {
		// TODO Auto-generated method stub
		super.onResume();
		int x ;
		Log.e("SampleProductListBefore", TempData.SampleProductList.toString());
		Log.e("GiftProductListBefore", TempData.GiftProductList.toString());

		
		if(TempData.SampleProductList.size()>TempData.GiftProductList.size())
		{
			x =TempData.SampleProductList.size()-TempData.GiftProductList.size();
			for(int i=0;i<x;i++)
			{
				HashMap<String, String> product_list_map = new HashMap<String, String>();


				product_list_map.put("product_id","");
				product_list_map.put("product_type_id","3");
				product_list_map.put("quantity","");

				TempData.GiftProductList.add(product_list_map);
			}
		}

		if(TempData.GiftProductList.size()>TempData.SampleProductList.size())
		{
			x =TempData.GiftProductList.size()-TempData.SampleProductList.size();
			for(int i=0;i<x;i++)
			{
				HashMap<String, String> product_list_map = new HashMap<String, String>();


				product_list_map.put("product_id","");
				product_list_map.put("product_type_id","2");
				product_list_map.put("quantity","");


				TempData.SampleProductList.add(product_list_map);

			}
		}


		Log.e("SampleProductList", TempData.SampleProductList.toString());
		Log.e("GiftProductList", TempData.GiftProductList.toString());
		
		dataAdaper = new Doctor_Item_Add_ShowAdaper(this, TempData.SampleProductList,TempData.GiftProductList, getPreference("SO"));
		//		dataAdaper2 = new Doctor_Item_Add_ShowAdaper2(this, TempData.GiftProductList, getPreference("SO"));
		//		ListView listView = (ListView) findViewById(R.id.list_2);
		ListView listView2 = (ListView) findViewById(R.id.list_3);

		//		listView.setAdapter(dataAdaper);
		listView2.setAdapter(dataAdaper);
	}

	public boolean	CheckValidation()
	{

		if(	SessionNameSp.getSelectedItemPosition()==0)
		{
			Toast.makeText(getApplicationContext(), "Check input fields!", Toast.LENGTH_LONG).show();
			Log.e("janina","2");
			return false;
		}
		
		if(ItemListFromDB.toString().equals("[]"))
		{
			Log.e("janina","1");
			Toast.makeText(getApplicationContext(), "Van stock is empty!", Toast.LENGTH_LONG).show();
			return false;
		}
		
			/*Log.e("-------------------------", ""+ItemListFromDB.toString());
			for(int i=0;i<ItemListFromDB.size();i++)
			{
				HashMap<String, String> map = new HashMap<String, String>();
				Log.e("product_id", map.get("product_id"));
				if(map.get("product_id").equalsIgnoreCase("null")||map.get("product_id").equalsIgnoreCase(""))

					return false;
			}*/
			
	
			return true;
		
	}
	
	
	/*public boolean CheckValidation12()
	{
		Log.e("ItemListFromDBForDetails",TempData.ProductQuantity.toString());
		for(int i=0;i<TempData.TotalProductList.size();i++)
		{
			HashMap<String,String> map=TempData.ProductQuantity.get(i);
			Log.e("quantity", map.get("quantity"));
			if(map.get("quantity").equalsIgnoreCase("0.0")||map.get("quantity").equalsIgnoreCase("0")||map.get("quantity").equalsIgnoreCase(""))
//			if(map.get("Flag").equals("1"))
				return false;
		}
	   return true;
	}*/

}
