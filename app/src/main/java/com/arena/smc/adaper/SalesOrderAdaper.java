package com.arena.smc.adaper;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.SharedPreferences.Editor;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Color;
import android.preference.PreferenceManager;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.arena.smc.sales.DatabaseHandler;
import com.arena.smc.sales.R;
import com.arena.smc.util.AppManager;
import com.arena.smc.util.TempData;

import java.util.ArrayList;
import java.util.HashMap;

public class SalesOrderAdaper extends BaseAdapter {

	// Declare Variables
	Context context;
	public static SQLiteDatabase myDB;
	String SO_ID;
	String OutletID;
	String qty="";

	ArrayList<HashMap<String, String>> itemListContent = new ArrayList<HashMap<String, String>>();


	ArrayList<String> SELECTED_POS=new ArrayList<String>();
	int CheckCount=0;

	DatabaseHandler db;

	public SalesOrderAdaper(Context context,ArrayList<HashMap<String, String>> arraylistContent, String _SO_ID, String _OutletID) {
		this.context = context;

		itemListContent = arraylistContent;
		SO_ID = _SO_ID;
		OutletID = _OutletID;
		db=new DatabaseHandler(context);
		Log.e("iam",_OutletID);
	}

	@Override
	public int getCount() {
		return itemListContent.size();
	}

	@Override
	public Object getItem(int position) {
		return null;
//		return position;
	}

	
	@Override
	public long getItemId(int position) {
		return position;
	}

	public View getView(final int position, View convertView, ViewGroup parent) {

		
		View view2 = LayoutInflater.from(parent.getContext()).inflate(R.layout.product_row, null);
		TextView NameTv = (TextView)view2.findViewById(R.id.prodcutName);
		final EditText QuantityEd = (EditText)view2.findViewById(R.id.QuantityEdTxtforProduct);
		final CheckBox chbox = (CheckBox)view2.findViewById(R.id.checkBox1);

		HashMap<String, String> mapContent = new HashMap<String, String>();
		mapContent = itemListContent.get(position);
		String product_name= mapContent.get("product_name");
		final String boolean100= mapContent.get("boolean");
		final String _product_id= mapContent.get("product_id");
		NameTv.setText(product_name);
		Log.e("~~~~~~~~~~~~~~~~~~~~~~~~~", "~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~"+_product_id);
			
	   Boolean b = Boolean.valueOf(mapContent.get("boolean"));

	 // Log.e("CHECK STATUS:", String.valueOf(b));

		NameTv.setTextColor(Color.parseColor("#000000"));


		chbox.setChecked(b);
	  if(mapContent.get("boolean").equals("true"))
	  {

		  Log.e("Edit Memo","quantity for edit memo");
		  CheckCount=CheckCount+1;

		  if(getArrayListIndex(""+position)<0)
		  SELECTED_POS.add(""+position);
		  QuantityEd.setVisibility(View.VISIBLE);
		  Log.e("product_id",_product_id);
		  Log.e("Edited Products From Memo Details Should Go Here","SELECT * FROM product_boolean_table where product_id = "+_product_id+" and outlet_id="+"'"+OutletID+"'");
		  Cursor c = db.rawQuery("SELECT * FROM product_boolean_table where product_id = "+_product_id+" and outlet_id="+"'"+OutletID+"'");
			if (c != null) {
				if (c.moveToFirst()) {
					do {
						
						Log.e("Edit Memo in query","quantity for edit memo");
						String product_quantity = c.getString(c.getColumnIndex("quantity"));
						Log.e("ProductQuantity:", product_quantity);
						QuantityEd.setText(product_quantity);

					} while (c.moveToNext());
				}
			}

			c.close();
	  }


  chbox.setOnClickListener(new OnClickListener() {
			
			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub

				  if(chbox.isChecked())
				  {
					//  QuantityEd.setInputType(InputType.TYPE_NUMBER_FLAG_DECIMAL);
					  AppManager.setOpenKeyBoard(context);

					  db.excQuery("UPDATE product_boolean_table SET quantity = "+"'"+qty+"'"+", boolean = "+"'"+chbox.isChecked()+"'"+" WHERE product_id = "+"'"+_product_id+"'"+"and so_id="+"'"+SO_ID+"'"+" and outlet_id="+"'"+OutletID+"'");

			        	 Log.e("UPDATED AFTER CHECKED:", "UPDATED");

					  CheckCount=CheckCount+1;
					  if(getArrayListIndex(""+position)<0)
					  SELECTED_POS.add(""+position);

					 // Log.e("CHECKED", "true");

						QuantityEd.setVisibility(View.VISIBLE);
						  itemListContent.get(position).put("boolean", "true");

						//QuantityEd.setFocusableInTouchMode(true);
						QuantityEd.requestFocus();
						
						Cursor c = db.rawQuery("SELECT * FROM product_boolean_table where product_id = "+"'"+_product_id+"'" +" and outlet_id="+"'"+OutletID+"'");
						if (c != null) {
							if (c.moveToFirst()) {
													do {
														String product_quantity = c.getString(c.getColumnIndex("quantity"));
														QuantityEd.setText(product_quantity);
													    Log.e("product_quantity", " "+product_quantity);
													
													} while (c.moveToNext());
							                     } 
				                     }
						
						
						QuantityEd.addTextChangedListener(new TextWatcher() {
							
							@Override
							public void onTextChanged(CharSequence s, int start, int before, int count) {
								// TODO Auto-generated method stub
							}
							
							@Override
							public void beforeTextChanged(CharSequence s, int start, int count,
									int after) {
								// TODO Auto-generated method stub
							}
							
							@Override
							public void afterTextChanged(Editable s) {
								// TODO Auto-generated method stub
					        	// String Quantity =  s.toString();
					        	 //LoginActivity.myDB.execSQL("UPDATE product_table SET product_quantity ="+"'"+Quantity+"'" +", boolean12 = "+"'"+chbox.isChecked()+"'"+" WHERE product_id = "+"'"+_product_id+"'"+"and so_id="+"'"+SO_ID+"'"+" and outlet_id="+"'"+OutletID+"'");
							     Log.e("LENGTH:", ""+s.toString().length());
								if(s.toString().length()==0)
								{
									 db.excQuery("UPDATE product_boolean_table SET quantity ="+"'"+qty+"'"+", boolean = "+"'"+chbox.isChecked()+"'"+" WHERE product_id = "+"'"+_product_id+"'"+"and so_id="+"'"+SO_ID+"'"+" and outlet_id="+"'"+OutletID+"'");
				                        Log.e("AFTER EDIT1 :", "UPDATE product_boolean_table SET quantity ="+"'"+qty+"'"+", boolean = "+"'"+chbox.isChecked()+"'"+" WHERE product_id = "+"'"+_product_id+"'"+"and so_id="+"'"+SO_ID+"'"+" and outlet_id="+"'"+OutletID+"'");

						        	 Log.e("UPDATED IN TEXTCHANGED:", "UPDATED");
								}
								
							if(s.toString().length()>=1)
							{
									
								  if(isDouble(s.toString()))
						     {
								  String Quantity =  QuantityEd.getText().toString().trim();

//								  String Quantity =  s.toString().trim();
					        	 double giventQty=Double.parseDouble(Quantity);
					        	/* if(checkAndSetQuantityValidation(giventQty, _product_id)) {
									 giventQty = checkAndSetQuantity(giventQty, _product_id);
									 QuantityEd.setText(giventQty + "");
								 }*/
					        	 Log.e("giventQty", ""+giventQty);
					        	 db.excQuery("UPDATE product_boolean_table SET quantity ="+"'"+Quantity+"'" +", boolean = "+"'"+chbox.isChecked()+"'"+" WHERE product_id = "+"'"+_product_id+"'"+"and so_id="+"'"+SO_ID+"'"+" and outlet_id="+"'"+OutletID+"'");
					        	 Cursor c= db.rawQuery("SELECT SUM(quantity) as quantity  FROM van_stocks WHERE  product_id = '"+_product_id+"' and so_id='"+SO_ID+"'");
					 	       
						         double vanqty=0; 
						         if(c!=null)
						         {
						        	 if(c.moveToFirst())
						        	 {
						        		 do{
						        			 vanqty=vanqty+Double.parseDouble(c.getString(0));
						        			 Log.e("vanqty", ""+vanqty);
						        		  }while(c.moveToNext());
						        	 }
						         }
						         c.close();

						         if(TempData.editMemo.equalsIgnoreCase("true"))
		    			         {
		         					 Cursor c1= db.rawQuery("SELECT SUM(quantity) as quantity  FROM memo_details WHERE  product_id = '"+itemListContent.get(position).get("product_id")+"' AND memo_no='"+TempData.SalesMemoNo+"'");
		                             if(c1!=null)
		                             {
		                            	 if(c1.moveToFirst())
		                            	 {
		                            		 do{ 
		                            			 vanqty=vanqty+c1.getDouble(0);
		                            		 }while(c1.moveToNext());
		                            	 }
		                             }
		         					 
		    			         }

					         
						         if(giventQty>vanqty)
					 			{
					 				QuantityEd.setText(String.valueOf(vanqty));
					 				Toast.makeText(context, "Your stock limit for this product is "+vanqty, 1000).show();
					 				
					 			}
						  }  
							  else
							 {
				    				Toast.makeText(context, "Please enter correct number format!", 1000).show();
				    				QuantityEd.setText("");
							 }
				        	 

								}
							
							}
						});
						
				  }
				  
				  else
				  {
					  AppManager.setCloseKeyBoard(context, QuantityEd);
					  CheckCount=CheckCount-1;
					  if(getArrayListIndex(""+position)>=0)
					  SELECTED_POS.remove(""+position);

					  db.excQuery("UPDATE product_boolean_table SET quantity ="+"'"+qty+"'"+", boolean = "+"'"+chbox.isChecked()+"'"+" WHERE product_id = "+"'"+_product_id+"'"+"and so_id="+"'"+SO_ID+"'"+" and outlet_id="+"'"+OutletID+"'");
                        Log.e("UNCHECKED:", "UPDATE product_table SET product_quantity ="+"'"+qty+"'"+", boolean = "+"'"+chbox.isChecked()+"'"+" WHERE product_id = "+"'"+_product_id+"'"+"and so_id="+"'"+SO_ID+"'"+" and outlet_id="+"'"+OutletID+"'");
			        	 
			        	 
			        	 
					 // Log.e("CHECKED", "False");
					 // Log.e("EEEEEEEEEEEEEEEE", "EEEEEEEEEEEEEEEEEEEEEEEEE"   + chbox.isChecked());

					  QuantityEd.setVisibility(View.INVISIBLE);
					  
					  //saikat
					  itemListContent.get(position).put("boolean", "false");
					  savePreference(itemListContent.get(position).get("product_id"), "0.0");
					  
					  Cursor c = db.rawQuery("SELECT * FROM product_boolean_table where product_id = "+"'"+_product_id+"'" +" and outlet_id="+"'"+OutletID+"'");
						if (c != null) {
							if (c.moveToFirst()) {
								do {
									String product_quantity = c.getString(c.getColumnIndex("quantity"));
									QuantityEd.setText(product_quantity);

								} while (c.moveToNext());
							}
						}
				  }
				  db.excQuery("UPDATE product_boolean_table SET boolean = "+"'"+chbox.isChecked()+"'"+" WHERE product_id = "+"'"+_product_id+"'"+"and so_id="+"'"+SO_ID+"'"+" and outlet_id="+"'"+OutletID+"'");
								
			}
		});


	QuantityEd.addTextChangedListener(new TextWatcher() {
		
		@Override
		public void onTextChanged(CharSequence s, int start, int before, int count) {
			// TODO Auto-generated method stub
		}
		
		@Override
		public void beforeTextChanged(CharSequence s, int start, int count,
				int after) {
			// TODO Auto-generated method stub
		}
		
		@Override
		public void afterTextChanged(Editable s) {
			// TODO Auto-generated method stub
        	// String Quantity =  s.toString();
        	 //LoginActivity.myDB.execSQL("UPDATE product_table SET product_quantity ="+"'"+Quantity+"'" +", boolean12 = "+"'"+chbox.isChecked()+"'"+" WHERE product_id = "+"'"+_product_id+"'"+"and so_id="+"'"+SO_ID+"'"+" and outlet_id="+"'"+OutletID+"'");
			TempData.edit_data_remove="1";

			Log.e("LENGTH:", ""+s.toString().length());
			if(s.toString().length()==0)
			{
				 db.excQuery("UPDATE product_boolean_table SET quantity ="+"'"+qty+"'"+", boolean = "+"'"+chbox.isChecked()+"'"+" WHERE product_id = "+"'"+_product_id+"'"+"and so_id="+"'"+SO_ID+"'"+" and outlet_id="+"'"+OutletID+"'");
                 Log.e("AFTER EDIT:", "UPDATE product_table SET product_quantity ="+"'"+qty+"'"+", boolean = "+"'"+chbox.isChecked()+"'"+" WHERE product_id = "+"'"+_product_id+"'"+"and so_id="+"'"+SO_ID+"'"+" and outlet_id="+"'"+OutletID+"'");

	        	 Log.e("UPDATED IN TEXTCHANGED:", "UPDATED");
			}
		
			if(s.toString().length()>=1)
			{
				if(isDouble(s.toString()))
			  {
			  String Quantity =  s.toString().trim();
        	 double giventQty=Double.parseDouble(Quantity);
				/*  if(checkAndSetQuantityValidation(giventQty, _product_id)) {
					  giventQty = checkAndSetQuantity(giventQty, _product_id);
					  QuantityEd.setText(giventQty + "");
				  }*/
        	 Log.e("giventQty", ""+giventQty);
        	 Log.e("Quantity", "Quantity: "+Quantity);

        	 db.excQuery("UPDATE product_boolean_table SET quantity ="+"'"+Quantity+"'" +", boolean = "+"'"+chbox.isChecked()+"'"+" WHERE product_id = "+"'"+_product_id+"'"+"and so_id="+"'"+SO_ID+"'"+" and outlet_id="+"'"+OutletID+"'");

        	 Cursor c= db.rawQuery("SELECT SUM(quantity) as quantity  FROM van_stocks WHERE  product_id = '"+_product_id+"' and so_id='"+SO_ID+"'");
         
				         double vanqty=0; 
				         if(c!=null)
				         {
				        	 if(c.moveToFirst())
				        	 {
				        		 do{
				        			 vanqty=vanqty+Double.parseDouble(c.getString(0));
				        			 Log.e("vanqty", ""+vanqty);
				        		  }while(c.moveToNext());
				        	 }
				         }
				         
				         
    			         if(TempData.editMemo.equalsIgnoreCase("true"))
    			         {
         					 Cursor c1= db.rawQuery("SELECT SUM(quantity) as quantity  FROM " +
									 "memo_details WHERE  product_id = '"+getProduct_id(itemListContent.get
									 (position).get("product_id"))+"' AND memo_no='"+TempData
									 .SalesMemoNo+"'"+" And price > 0");
                             if(c1!=null)
                             {
                            	 if(c1.moveToFirst())
                            	 {
                            		 do{ 
                            			 vanqty=vanqty+c1.getDouble(0);
                            		 }while(c1.moveToNext());
                            	 }
                             }
         					 
    			         }
    			         Log.e("giventQty validation",""+giventQty);
    			         Log.e("vanqty validation",""+vanqty);


					         if(giventQty>vanqty)
								{
									
					        	 Log.e("giventQty validation error",""+giventQty);
		    			         Log.e("vanqty validation error",""+vanqty);

					        	 	QuantityEd.setText(String.valueOf(vanqty));
									Toast.makeText(context, "Your stock limit for this product is "+vanqty, 1000).show();
									
								}
				}
				
				else
				{
     				Toast.makeText(context, "Please enter correct number format!", 1000).show();
    				QuantityEd.setText("");

				}
			}	 
	}
	
	
});
 
  
	

	

  
  if(chbox.isChecked())
  {
  	  Log.e("checkboxcheck", String.valueOf(chbox.isChecked()));
	  QuantityEd.setVisibility(View.VISIBLE);
	  db.excQuery("UPDATE product_boolean_table SET quantity ="+"'"+QuantityEd.getText().toString()+"'" +", boolean = "+"'"+chbox.isChecked()+"'"+" WHERE product_id = "+"'"+_product_id+"'"+"and so_id="+"'"+SO_ID+"'"+" and outlet_id="+"'"+OutletID+"'");
  }
		return view2;
	}

	private String getProduct_id(String productId) {

		Cursor virtual_cursor = db.rawQuery("select is_virtual,parent_id from products where product_id='"+productId+"'");
		virtual_cursor.moveToFirst();
		if (virtual_cursor.getCount()>0 && virtual_cursor!=null){
			if (virtual_cursor.getInt(0)==1){
				return virtual_cursor.getString(1);
			}
		}

		return productId;
	}

	private double checkAndSetQuantity(double giventQty,String product_id) {

		double actualquantity=giventQty;

		if(actualquantity==Math.floor(giventQty)){

			return actualquantity;
		}else {

			if (isFractionSlabExsist(product_id)) {
				double remainder = actualquantity - Math.floor(giventQty);

				Cursor c = db.rawQuery("select max(sales_qty) from product_fraction_slab where sales_qty<=" + remainder + " and use_for_sale=1 and product_id=23");
				Log.e("check", "select max(sales_qty) from product_fraction_slab where sales_qty<=" + remainder + " and use_for_sale=1 and product_id=23");
				c.moveToFirst();
				if (c != null && c.getCount() > 0) {

					return Math.floor(giventQty) + c.getDouble(0);

				} else {

					return 0.0;
				}
			}else {
				return actualquantity;
			}


		}

	}
	private boolean checkAndSetQuantityValidation(double giventQty,String product_id) {

		double actualquantity=giventQty;

		if(actualquantity==Math.floor(giventQty)){

			return false;
		}else {

			if (isFractionSlabExsist(product_id)) {
				double remainder = actualquantity - Math.floor(giventQty);

				Cursor c = db.rawQuery("select max(sales_qty) from product_fraction_slab where sales_qty<=" + remainder + " and use_for_sale=1 and product_id=23");
				Log.e("check", "select max(sales_qty) from product_fraction_slab where sales_qty<=" + remainder + " and use_for_sale=1 and product_id=23");
				c.moveToFirst();
				if (c != null && c.getCount() > 0) {

					if ( Math.floor(giventQty) + c.getDouble(0)==actualquantity)
					return false;
					else
						return true;

				} else {

					return false;
				}
			}else {
				return false;
			}

		}

	}

	private boolean isFractionSlabExsist(String product_id) {

		/*Cursor c = db.rawQuery("select max(sales_qty) from product_fraction_slab where  use_for_sale=1 and product_id='"+product_id+"'");
		if (c!=null && c.getCount()>0){

			return true;

		}else {

			return false;
		}*/
		return true;
	}


	public int CheckCountQuantity(){
		return  CheckCount;
	}

	public ArrayList<String> SelectedQuantity(){
		
		return SELECTED_POS;
		
	}

	
	public int getArrayListIndex(String value)
	{
		return SELECTED_POS.indexOf(value);
	}
	
	public ArrayList<HashMap<String,String>> SItemMap()
	{
		return itemListContent;
	}
	
	public void savePreference(String key, String value) 
	{
		SharedPreferences sharedPreferences = PreferenceManager.getDefaultSharedPreferences(context);
		Editor editor = sharedPreferences.edit();
		editor.putString(key, value);
		editor.commit();
	}

	public boolean isDouble(String value) {
	    try {
	        Double.parseDouble(value);
	        return true;
	    } catch (NumberFormatException e) {
	        return false;
	    }
	}


}
