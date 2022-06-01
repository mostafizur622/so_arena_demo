package com.arena.smc.adaper;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import com.arena.smc.sales.LoginActivity;
import com.arena.smc.sales.R;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.os.AsyncTask;
import android.sax.StartElementListener;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.view.View.OnClickListener;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RatingBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

public class DoctorAddProductItemAdaper extends BaseAdapter {

	// Declare Variables
	Context context;
	public static SQLiteDatabase myDB;
	String SO_ID;
	
	ArrayList<HashMap<String, String>> itemListContent = new ArrayList<HashMap<String, String>>();


	

	
//	HomeProjectListAdapter featuredProjectsListAdapter;
 

	

	public DoctorAddProductItemAdaper(Context context,ArrayList<HashMap<String, String>> arraylistContent, String _SO_ID) {
		this.context = context;
		
		itemListContent = arraylistContent;
		SO_ID = _SO_ID;
		
		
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
		
		
		
		
		// Declare Variables
//		View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.activity_main_row, null);
		View view2 = LayoutInflater.from(parent.getContext()).inflate(R.layout.doctor_add_product_items_row, null);
		
		TextView NameTv = (TextView)view2.findViewById(R.id.prodcutName);
		final EditText QuantityEd = (EditText)view2.findViewById(R.id.QuantityEdTxtforProduct);
//		final EditText QuantityEd2 = (EditText)view2.findViewById(R.id.QuantityEdTxtforProduct_2);
		final CheckBox chbox = (CheckBox)view2.findViewById(R.id.checkBox1);
		final CheckBox chboxReItem = (CheckBox)view2.findViewById(R.id.checkBox_Re_product_item);
		
		

		
	
		
//		ImageView thumb_image=(ImageView)view2.findViewById(R.id.list_image); // thumb image 
	   
		HashMap<String, String> mapContent = new HashMap<String, String>();
		
		mapContent = itemListContent.get(position);
		
		
//		String product_id= mapContent.get("product_id");
		String product_name= mapContent.get("product_name");
//		final String boolean100= mapContent.get("boolean12");
//		final String show_boolean100= mapContent.get("showing_boolean12");
		final String _product_id= mapContent.get("product_id");
		final String _product_type_id= mapContent.get("product_type_id");
		
		
		
				
		if(_product_type_id.equals("1"))
		NameTv.setText(product_name+"(S)");
		
		
		if(_product_type_id.equals("3"))
			NameTv.setText(product_name+"(G)");
		
		
		
		
		/*Cursor c = LoginActivity.myDB.rawQuery("SELECT * FROM product_table where boolean12 = "+"'"+"true"+"'", null);
//		Cursor c = LoginActivity.myDB.rawQuery("SELECT * FROM product_table", null);
		if (c != null) {
			if (c.moveToFirst()) {
				do {

					String product_id = c.getString(c.getColumnIndex("product_id"));
					String product_name = c.getString(c.getColumnIndex("product_name"));
					String boolean12 = c.getString(c.getColumnIndex("boolean12"));
					String product_category_id = c.getString(c.getColumnIndex("product_category_id"));
					
					chbox.setSelected(true);
									
				
				} while (c.moveToNext());
			}

		}*/
//		if(!mapContent.get("boolean12").equals("true"))
		
		Log.e("~~~~~~~~~~~~~~~~~~~~~~~~~", "~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~"+mapContent.get("product_quantity"));
			
	  Boolean b = Boolean.valueOf(mapContent.get("boolean12"));
	  chbox.setChecked(b);
	  if(mapContent.get("boolean12").equals("true"))
	  {
		  QuantityEd.setVisibility(View.VISIBLE);
		  chboxReItem.setVisibility(View.VISIBLE);
		  Cursor c = LoginActivity.myDB.rawQuery("SELECT * FROM product_data_table where product_id = "+"'"+_product_id+"'", null);
			if (c != null) {
				if (c.moveToFirst()) {
					do {
						
						 
						String product_quantity = c.getString(c.getColumnIndex("product_quantity"));
						QuantityEd.setText(product_quantity);
						
						String showing_boolean12 = c.getString(c.getColumnIndex("showing_boolean12"));
						Boolean bb = Boolean.valueOf(showing_boolean12);
						chboxReItem.setChecked(bb);
						
					} while (c.moveToNext());
				}
			}
			
	  }
	
		  
		
		 
		chbox.setOnClickListener(new OnClickListener() {
			
			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub
				
				
			
				/*Log.e("~~~~~~~~~~~~~~~~~~~~", "%%%%^^^^^^^^&&&&&&&&"+chbox.isChecked());
				String x = ""+chbox.isChecked();
			    Log.e("~~~~~~~~~~~~~~~~~~~~", "kkkkkkkkkkkkkkkkkkkkkk"+boolean100);
				Log.e("~~~~~~~~~~~~~~~~~~~~", "kkkkkkkkkkkkkkkkkkkkkkk"+_product_id);*/
				
//				  LoginActivity.myDB.execSQL("UPDATE product_for_add_vehicle_table SET boolean12 = "+"'"+chbox.isChecked()+"'"+" WHERE product_id = "+"'"+_product_id+"'"+"and so_id="+"'"+SO_ID+"'");

				  /*  if(x.equals("true"))
				  {
					 LoginActivity.myDB.execSQL("INSERT INTO " +
			                   "product_table" +
			                   " Values (null,'"+mapContent.get("product_id")+"','"+mapContent.get("product_name")+"','"+mapContent.get("bool")+"','"+mapContent.get("product_category_id")+"');");
					

					 
								  }*/
				
				
				  if(chbox.isChecked())
				  {
					  
						QuantityEd.setVisibility(View.VISIBLE);
						chboxReItem.setVisibility(View.VISIBLE);
						
						Cursor c = LoginActivity.myDB.rawQuery("SELECT * FROM product_data_table where product_id = "+"'"+_product_id+"'", null);
						if (c != null) {
							if (c.moveToFirst()) {
								do {
									
									 
									String product_quantity = c.getString(c.getColumnIndex("product_quantity"));
									QuantityEd.setText(product_quantity);

									String showing_boolean12 = c.getString(c.getColumnIndex("showing_boolean12"));
									Boolean bb = Boolean.valueOf(showing_boolean12);
									chboxReItem.setChecked(bb);
									
								} while (c.moveToNext());
							}
						}
						
					   QuantityEd.addTextChangedListener(new TextWatcher() {
						  

				          public void afterTextChanged(Editable s) {
				          }

				          public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

				          public void onTextChanged(CharSequence s, int start, int before, int count) {
				        	  	        	  
				        	 String Quantity =  s.toString();
				        	  Log.e("EEEEEEEEEEEEEEEE", "EEEEEEEEEEEEEEEEEEEEEEEEE"+ Quantity);
				        	  
				        	  LoginActivity.myDB.execSQL("UPDATE product_data_table SET boolean12 = "+"'"+chbox.isChecked()+"'"+" WHERE product_id = "+"'"+_product_id+"'"+"and so_id="+"'"+SO_ID+"'");
				        	  
				        	  LoginActivity.myDB.execSQL("UPDATE product_data_table SET product_quantity = "+"'"+Quantity+"'"+" WHERE product_id = "+"'"+_product_id+"'");

				        	  
				          }
				       });
					   

					   chboxReItem.setOnClickListener(new OnClickListener() {
							
							@Override
							public void onClick(View v) {
								
								if(chboxReItem.isChecked())
								
								LoginActivity.myDB.execSQL("UPDATE product_data_table SET showing_boolean12 = "+"'"+chbox.isChecked()+"'"+" WHERE product_id = "+"'"+_product_id+"'"+"and so_id="+"'"+SO_ID+"'");
								else
									LoginActivity.myDB.execSQL("UPDATE product_data_table SET showing_boolean12 = "+"'"+"false"+"'"+" WHERE product_id = "+"'"+_product_id+"'"+"and so_id="+"'"+SO_ID+"'");
							}
						});
					
				  }
				  
				  else
				  {
					  Log.e("EEEEEEEEEEEEEEEE", "EEEEEEEEEEEEEEEEEEEEEEEEE"   + chbox.isChecked());

					  QuantityEd.setVisibility(View.INVISIBLE);
					  chboxReItem.setVisibility(View.INVISIBLE);
					  
					  Cursor c = LoginActivity.myDB.rawQuery("SELECT * FROM product_data_table where product_id = "+"'"+_product_id+"'", null);
						if (c != null) {
							if (c.moveToFirst()) {
								do {
									
									 
									String product_quantity = c.getString(c.getColumnIndex("product_quantity"));
									QuantityEd.setText(product_quantity);


									String showing_boolean12 = c.getString(c.getColumnIndex("showing_boolean12"));
									Boolean bb = Boolean.valueOf(showing_boolean12);
									chboxReItem.setChecked(bb);
									
								} while (c.moveToNext());
							}
						}
				  }
				
				  LoginActivity.myDB.execSQL("UPDATE product_data_table SET boolean12 = "+"'"+chbox.isChecked()+"'"+" WHERE product_id = "+"'"+_product_id+"'"+"and so_id="+"'"+SO_ID+"'");
								
			}
		});
		
//		showing_boolean12
		

		   chboxReItem.setOnClickListener(new OnClickListener() {
				
				@Override
				public void onClick(View v) {
					
					if(chboxReItem.isChecked())
					
					LoginActivity.myDB.execSQL("UPDATE product_data_table SET showing_boolean12 = "+"'"+chbox.isChecked()+"'"+" WHERE product_id = "+"'"+_product_id+"'"+"and so_id="+"'"+SO_ID+"'");
					else
						LoginActivity.myDB.execSQL("UPDATE product_data_table SET showing_boolean12 = "+"'"+"false"+"'"+" WHERE product_id = "+"'"+_product_id+"'"+"and so_id="+"'"+SO_ID+"'");
				}
			});
		  
		 
		
		/*if(chbox.isChecked())
		{
			QuantityEd.addTextChangedListener(new TextWatcher() {

		          public void afterTextChanged(Editable s) {
		          }

		          public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

		          public void onTextChanged(CharSequence s, int start, int before, int count) {
		        	  
		        	 String Quantity =  s.toString();
		        	  Log.e("EEEEEEEEEEEEEEEE", "EEEEEEEEEEEEEEEEEEEEEEEEE"+ Quantity);
		        	  
		        	  LoginActivity.myDB.execSQL("UPDATE product_for_add_vehicle_table SET product_quantity = "+"'"+Quantity+"'"+" WHERE product_id = "+"'"+_product_id+"'");

		        	  
		          }
		       });
		}*/
		
		return view2;
	}


	
	

	

}
