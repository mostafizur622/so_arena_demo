package com.arena.smc.adaper;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import com.arena.smc.sales.DatabaseHandler;
import com.arena.smc.sales.Doctor_Visit_Add;
import com.arena.smc.sales.LoginActivity;
import com.arena.smc.sales.R;
import com.arena.smc.sales.SO_AddVehicleStoctDetailsActivity;
import com.arena.smc.sales.SessionGiftSampleActivity;
import com.arena.smc.util.AppManager;
import com.arena.smc.util.TempData;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.SharedPreferences.Editor;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.os.AsyncTask;
import android.preference.PreferenceManager;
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
import android.widget.CompoundButton;
import android.widget.CompoundButton.OnCheckedChangeListener;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RatingBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

public class DoctorVisitProductsAdaper extends BaseAdapter {

	// Declare Variables
	Context context;
	String SO_ID;
	DatabaseHandler db;
	String ActivityName="";

	ArrayList<HashMap<String, String>> itemListContent = new ArrayList<HashMap<String, String>>();
	Button NextButton;

//	public static  ArrayList<HashMap<String, String>> ProductQuantity = new ArrayList<HashMap<String, String>>();

//	public static  ArrayList<String> chxSelected=new ArrayList<String>();


	//	HomeProjectListAdapter featuredProjectsListAdapter;

	String nextStratus="";
	int BatchCount=0;

	
	

	public DoctorVisitProductsAdaper(Context context,ArrayList<HashMap<String, String>> arraylistContent, String _SO_ID, String _ActivityName) {
		this.context = context;

		itemListContent = arraylistContent;
		SO_ID = _SO_ID;

		db = new DatabaseHandler(context);
		ActivityName = _ActivityName;
		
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


		/*product_list_map.put("product_category_id",CategoryID);
		product_list_map.put("product_id",product_id);
		product_list_map.put("product_name",product_name);
		product_list_map.put("product_type_id",product_type_id);*/


		final String product_name= mapContent.get("product_name");
		final String _product_type_id= mapContent.get("product_type_id");
		final String _product_id= mapContent.get("product_id");
		final String product_category_id= mapContent.get("product_category_id");

		Log.e("((((((((((((((_product_id)))))))))))))))))))", ""+_product_id);
		Log.e("((((((((((((((product_name)))))))))))))))))))", ""+product_name);
		Log.e("((((((((((((((product_type_id)))))))))))))))))))", ""+_product_type_id);
		Log.e("((((((((((((((product_category_id)))))))))))))))))))", ""+product_category_id);


		NameTv.setText(product_name);




		//comment out(saikat) for selection mismatch for doctor and session

		if(TempData.chxSelected.contains(""+position)&&!getPreference(_product_id).equalsIgnoreCase(""))
		{
			chbox.setChecked(true);
			QuantityEd.setVisibility(View.VISIBLE);
			QuantityEd.setText(getPreference(_product_id));

		}



		chbox.setOnCheckedChangeListener(new OnCheckedChangeListener() {
			@Override
			public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
				// TODO Auto-generated method stub
				if(isChecked)
				{
					AppManager.setOpenKeyBoard(context);
					chbox.setFocusable(true);
					//QuantityEd.setFocusable(true);
					Log.e("Position:", ""+position);
					TempData.chxSelected.add(""+position);
					QuantityEd.setVisibility(View.VISIBLE);
					QuantityEd.setFocusableInTouchMode(true);
					QuantityEd.requestFocus();
					//				savePreference(_product_id, QuantityEd.getText().toString());
					Log.e("GETINDEX ProductID",""+QuantityEd.getText().toString());
					if(QuantityEd.getText().toString().length()>=1)	
					{
						Log.e("GETINDEX ProductID",""+_product_id);
						Log.e("GETINDEX ProductTYPEID",""+_product_type_id);
						Log.e("GETINDEX",""+getIndex(_product_id));
						Log.e("ProductQuantity Push",""+TempData.ProductQuantity.toString());
						if(getIndex(_product_id)<0)
						{
							HashMap<String,String> map=new HashMap<String,String>();
							map.put("product_id", _product_id);
							map.put("product_type_id", _product_type_id);
							map.put("quantity", getPreference(_product_id));
							TempData.ProductQuantity.add(map);
						}
						else
						{
							TempData.ProductQuantity.get(getIndex(_product_id)).put("quantity",  getPreference(_product_id));
						}
					}

					for(int i=0;i<TempData.chxSelected.size();i++)
						Log.e("SELECTED POSITION:", ""+TempData.chxSelected.get(i));


				}
				else
				{  

					AppManager.setCloseKeyBoard(context, QuantityEd);
					TempData.chxSelected.remove(""+position);
					for(int i=0;i<TempData.chxSelected.size();i++)
						Log.e("SELECTED POSITION:", ""+TempData.chxSelected.get(i));



					int index=getIndex(_product_id);
					Log.e("INDEX", ""+index);

					Log.e("BEFORE", TempData.ProductQuantity.toString());
					if(index!=-1)
					{
						TempData.ProductQuantity.remove(index);
					}

					Log.e("AFTER", TempData.ProductQuantity.toString());



					QuantityEd.setVisibility(View.INVISIBLE);
				}
			}
		});








		Log.e("++++++++++++++++", "(ProductQuantity)  "+TempData.ProductQuantity.toString());
		Log.e("++++++++++++++++", "(SampleProductList)  "+TempData.SampleProductList.toString());
		Log.e("++++++++++++++++", "(GiftProductList)  "+TempData.GiftProductList.toString());
		Log.e("++++++++++++++++", "(TotalProductList)  "+TempData.TotalProductList.toString());



		NextButton = (Button)((Activity) context).findViewById(R.id.NextButton);
		NextButton.setText("Save");
		NextButton.setOnClickListener(new OnClickListener() {

			@Override
			public void onClick(View v) {

				Log.e("++++++++++++++++", "++++++ProductQuantity++++++++++++"+TempData.ProductQuantity.toString());
				if(CheckValidation())
				{
					if(TempData.ProductQuantity.size()>=1)
					{

						Log.e("Hello", TempData.ProductQuantity.get(0).get("quantity"));
						// TODO Auto-generated method stub
						Log.e("Sized:", ""+TempData.ProductQuantity.size());
						String ProductName="";



						Log.e("ProductQuantity Array Before", ""+""+TempData.ProductQuantity.toString());  
						TempData.SampleProductList.clear();
						TempData.GiftProductList.clear();
						TempData.TotalProductList.clear();
						
						
						for(int i=0;i<TempData.ProductQuantity.size();i++)
						{


							Log.e("ProductID", TempData.ProductQuantity.get(i).get("product_id"));
							Log.e("ProductTypeId", " "+TempData.ProductQuantity.get(i).get("product_type_id"));
							Log.e("QUANTITY", " "+TempData.ProductQuantity.get(i).get("quantity"));
							Log.e("QUANTITY111", " "+TempData.ProductQuantity.get(i).get("quantity").length());
							Log.e("", "...................................................");


							Log.e("ProductQuantity Array", ""+""+TempData.ProductQuantity.toString());
							Log.e("ProductQuantity length for an index", ""+TempData.ProductQuantity.get(i).get("quantity").trim().length());
							Log.e("ProductQuantity Index", ""+""+""+i);
							
							
							
							if(TempData.ProductQuantity.get(i).get("product_type_id").equals("3"))
							{
								 HashMap<String,String> map=new HashMap<String,String>();
				                   map.put("product_id", TempData.ProductQuantity.get(i).get("product_id"));
				                   map.put("product_type_id", TempData.ProductQuantity.get(i).get("product_type_id"));
				                   map.put("quantity", TempData.ProductQuantity.get(i).get("quantity"));
				                   Log.e("GiftProductList ", map.toString());
				                   TempData.GiftProductList.add(map);
							}
							else
							{
											                 
				                 HashMap<String,String> map=new HashMap<String,String>();
				                   map.put("product_id", TempData.ProductQuantity.get(i).get("product_id"));
				                   map.put("product_type_id", TempData.ProductQuantity.get(i).get("product_type_id"));
				                   map.put("quantity", TempData.ProductQuantity.get(i).get("quantity"));
				                   Log.e("SampleProductList ", map.toString());
				                   
				                 TempData.SampleProductList.add(map);
							}
							

							  HashMap<String,String> map=new HashMap<String,String>();
			                   map.put("product_id", TempData.ProductQuantity.get(i).get("product_id"));
			                   map.put("product_type_id", TempData.ProductQuantity.get(i).get("product_type_id"));
			                   map.put("quantity", TempData.ProductQuantity.get(i).get("quantity"));
			                   Log.e("TotalProductList ", map.toString());

			                 TempData.TotalProductList.add(map);
			                 
			                   
						}

					}		
					
					 Set<String> hs = new HashSet<String>();
				     hs.addAll(TempData.chxSelected);
				     TempData.chxSelected.clear();
				     TempData.chxSelected.addAll(hs);

					
					Log.e("Size1", ""+(TempData.chxSelected.size()+BatchCount));
				    Log.e("Size2", ""+TempData.SampleProductList.size());
				    Log.e("Size3", ""+TempData.GiftProductList.size());
					
					 
			        for(int i=0;i<TempData.chxSelected.size();i++)
			           Log.e("chxSelected", ""+TempData.chxSelected.get(i));
			           
			        for(int i=0;i<TempData.TotalProductList.size();i++)
				           Log.e("TotalProductList", ""+TempData.TotalProductList.get(i));
			        
			        /*for(int i=0;i<TempData.GiftProductList.size();i++)
			        	Log.e("VehicalList", ""+TempData.GiftProductList.get(i));*/
			        
			        Integer TotalList = TempData.SampleProductList.size()+TempData.GiftProductList.size();
					   
			        
			     // add elements to al, including duplicates
			        
			        Log.e("================", "++++++chxSelected.size()  +++++"+ TempData.chxSelected.size());
			        Log.e("================", "++++++TotalProductList.size()  +++++"+ TempData.TotalProductList.size());

				       if(TempData.TotalProductList.size()==(TempData.chxSelected.size()))
				       {
						
				    		if(ActivityName.equals("Doctor_Visit_Add"))
							{
				    			/*Intent idn = new Intent(context, Doctor_Visit_Add.class);
								idn.putExtra("PlaceVisit", PlaceVisit);
								idn.putExtra("NightHolting", NightHolting);
								context.startActivity(idn); */  
								((Activity) context).finish();
							}
							else
							{
								 /* Intent idn = new Intent(context, SessionGiftSampleActivity.class);
									context.startActivity(idn); */  
									((Activity) context).finish();
							}
				    		
				       }
				       else if(TempData.chxSelected.size()==0)
				       {
				    	   TempData.SampleProductList.clear();
							TempData.GiftProductList.clear();
							TempData.TotalProductList.clear();
							TempData.chxSelected.clear();
							TempData.ProductQuantity.clear();
							
							if(ActivityName.equals("Doctor_Visit_Add"))
							{
								 /* Intent idn = new Intent(context, Doctor_Visit_Add.class);
									idn.putExtra("PlaceVisit", PlaceVisit);
									idn.putExtra("NightHolting", NightHolting);
									context.startActivity(idn);   */
									((Activity) context).finish();
							}
							else
							{
								  /*Intent idn = new Intent(context, SessionGiftSampleActivity.class);
									context.startActivity(idn); */  
									((Activity) context).finish();
							}
				    	 
				       }			       
				       else
				       {
				    	   Toast.makeText((Activity) context, "Quantity not set for selected product!", 1000).show();
				       }
				}
				else
				{
					Toast.makeText(context, "Enter all feilds/Correct value!", 1000).show();
				}

				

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


				/*if(getIndex(_product_id)<0)
		    {
			savePreference(_product_id, s.);
			HashMap<String,String> map=new HashMap<String,String>();
			map.put("product_id", _product_id);
			map.put("product_type_id", _product_type_id);
			map.put("quantity", getPreference(_product_id));			
			ProductQuantity.add(map);
		    }
		    else
		    {
		    	ProductQuantity.get(getIndex(_product_id)).put("quantity",  getPreference(_product_id));
		    }*/

//				String Quantity =  s.toString().trim();
				Log.e("Length:", "......................"+s.length());
//				if(s.length()<=0)
				if(QuantityEd.getText().toString().length()<=0)
				{
					Log.e("b_product_quantity:", ".........."+getPreference(_product_id));
					savePreference(_product_id," ");
					Log.e("a_product_quantity:", "..........."+getPreference(_product_id));

					if(getIndex(_product_id)<0)
					{
						HashMap<String,String> map=new HashMap<String,String>();
						map.put("product_id", _product_id);
						map.put("product_type_id", _product_type_id);
						map.put("quantity", getPreference(_product_id));			
						TempData.ProductQuantity.add(map);
					}
					else
					{
						TempData.ProductQuantity.get(getIndex(_product_id)).put("quantity",  getPreference(_product_id));
					}

				}

				/*if(s.length()>0)
				{




					Log.e("INDEX2", ""+getIndex(_product_id));

					Log.e("ProductID", _product_id);
					savePreference(_product_id, Quantity); 
					Log.e("SEARCHING ID(IN ELSE)", ""+getIndex(_product_id));
					if(getIndex(_product_id)<0)
					{
						HashMap<String,String> map=new HashMap<String,String>();
						map.put("product_id", _product_id);
						map.put("product_type_id", _product_type_id);
						map.put("quantity", getPreference(_product_id));
						TempData.ProductQuantity.add(map);
					}
					else
					{
						TempData.ProductQuantity.get(getIndex(_product_id)).put("quantity",  getPreference(_product_id));
					}

				}*/
				
				
				if(TempData.SESSION_SCREEN.equalsIgnoreCase("Session_Screen"))
				{
					
					if(QuantityEd.getText().toString().length()>0)
				    {
						if(isDouble(QuantityEd.getText().toString()))
						{
							
							Log.e("---------------TempData.SESSIONID-----------", TempData.SESSIONID);
							double session_quantity = 0.0;
							 Cursor c2= db.rawQuery("SELECT quantity FROM session_product WHERE  product_id = '"+_product_id+"' and session_id='"+TempData.SESSIONID+"'");
					         if(c2!=null)
					         {
					        	 if(c2.moveToFirst())
					        	 {
					        		 do{
					        			 session_quantity = c2.getDouble(0);
					        			 
					        		  }while(c2.moveToNext());
					        	 }
					         }
					         
					         Log.e("session_quantity", ""+session_quantity);
					         
					         Cursor c= db.rawQuery("SELECT quantity FROM van_stocks WHERE  product_id = '"+_product_id+"' and so_id='"+SO_ID+"'");
					         Log.e("Gitt Issue", "SELECT quantity  FROM van_stocks WHERE  product_id = '"+_product_id+"' and so_id='"+SO_ID+"'");
					         Log.e(".......COUNT:", ""+c.getCount());
					         String Quantity =  QuantityEd.getText().toString().trim();
					         double giventQty=Double.parseDouble(Quantity);
					         double stockqty=0; 
					         if(c!=null)
					         {
					        	 if(c.moveToFirst())
					        	 {
					        		 do{
					        			 stockqty=session_quantity+c.getDouble(0);
					        			 
					        			 Log.e("vanqty", ""+c.getDouble(0));
					        			 
					        			 Log.e("Total vanqty", ""+stockqty);
					        		 }while(c.moveToNext());
					        	 }
					         }
					         
					         
					         if(giventQty>stockqty)
					         {



					        	 QuantityEd.setText(String.valueOf(stockqty));
					        	 savePreference(_product_id, String.valueOf(stockqty));


					        	 if(getIndex(_product_id)<0)
					        	 {
					        		 HashMap<String,String> map=new HashMap<String,String>();
					        		 map.put("product_id", _product_id);
					        		 map.put("product_type_id", _product_type_id);
					        		 map.put("quantity", getPreference(_product_id));
					        		 TempData.ProductQuantity.add(map);
					        	 }
					        	 else
					        	 {
					        		 TempData.ProductQuantity.get(getIndex(_product_id)).put("quantity",  getPreference(_product_id));
					        	 }


					        	 Toast.makeText(context, "Your stock limit for this product is "+stockqty, 1000).show();

					         }
					         else
					         {
//					        	 QuantityEd.setText(String.valueOf(giventQty));
					        	 savePreference(_product_id, String.valueOf(giventQty));


					        	 if(getIndex(_product_id)<0)
					        	 {
					        		 HashMap<String,String> map=new HashMap<String,String>();
					        		 map.put("product_id", _product_id);
					        		 map.put("product_type_id", _product_type_id);
					        		 map.put("quantity", getPreference(_product_id));
					        		 TempData.ProductQuantity.add(map);
					        	 }
					        	 else
					        	 {
					        		 TempData.ProductQuantity.get(getIndex(_product_id)).put("quantity",  getPreference(_product_id));
					        	 }
					         }

						}
				    
				    
					else
					{
						Toast.makeText(context, "Please enter correct number format!", Toast.LENGTH_SHORT).show();
						QuantityEd.setText("");
					}
				    }

				}

				else if(TempData.SESSION_SCREEN.equalsIgnoreCase("Doctor_Screen")){
					if(QuantityEd.getText().toString().length()>0)
				    {
						if(isDouble(QuantityEd.getText().toString()))
						{
							Cursor c= db.rawQuery("SELECT quantity FROM van_stocks WHERE  product_id = '"+_product_id+"' and so_id='"+SO_ID+"'");
					         Log.e("Gitt Issue", "SELECT quantity  FROM van_stocks WHERE  product_id = '"+_product_id+"' and so_id='"+SO_ID+"'");
					         Log.e(".......COUNT:", ""+c.getCount());
					         String Quantity =  QuantityEd.getText().toString().trim();
					         double giventQty=Double.parseDouble(Quantity);
					         double stockqty=0;
					         if(c!=null)
					         {
					        	 if(c.moveToFirst())
					        	 {
					        		 do{
					        			 stockqty=stockqty+c.getDouble(0);

					        			 Log.e("vanqty_output", ""+c.getDouble(0));

					        			 Log.e("Total vanqty_output", ""+stockqty);
					        		 }while(c.moveToNext());
					        	 }
					         }


					         if(giventQty>stockqty)
					         {
					         	 QuantityEd.setText(String.valueOf(stockqty));
					        	 savePreference(_product_id, String.valueOf(stockqty));


					        	 if(getIndex(_product_id)<0)
					        	 {
					        		 HashMap<String,String> map=new HashMap<String,String>();
					        		 map.put("product_id", _product_id);
					        		 map.put("product_type_id", _product_type_id);
					        		 map.put("quantity", getPreference(_product_id));
					        		 TempData.ProductQuantity.add(map);
					        	 }
					        	 else
					        	 {
					        		 TempData.ProductQuantity.get(getIndex(_product_id)).put("quantity",  getPreference(_product_id));
					        	 }


					        	 Toast.makeText(context, "Your stock limit for this product is "+stockqty, 1000).show();

					         }
					         else
					         {
//					        	 QuantityEd.setText(String.valueOf(giventQty));
					        	 savePreference(_product_id, String.valueOf(giventQty));


					        	 if(getIndex(_product_id)<0)
					        	 {
					        		 HashMap<String,String> map=new HashMap<String,String>();
					        		 map.put("product_id", _product_id);
					        		 map.put("product_type_id", _product_type_id);
					        		 map.put("quantity", getPreference(_product_id));
					        		 TempData.ProductQuantity.add(map);
					        	 }
					        	 else
					        	 {
					        		 TempData.ProductQuantity.get(getIndex(_product_id)).put("quantity",  getPreference(_product_id));
					        	 }
					         }
						}

						else
					{
						Toast.makeText(context, "Please enter correct number format!", Toast.LENGTH_SHORT).show();
						QuantityEd.setText("");
					}
				    }

				}
				else
				{
					
					 String Quantity =  QuantityEd.getText().toString().trim();
//			         double giventQty=Double.parseDouble(Quantity);

					Log.e("INDEX2", ""+getIndex(_product_id));

					Log.e("ProductID", _product_id);
					savePreference(_product_id, Quantity); 
					Log.e("SEARCHING ID(IN ELSE)", ""+getIndex(_product_id));
					if(getIndex(_product_id)<0)
					{
						HashMap<String,String> map=new HashMap<String,String>();
						map.put("product_id", _product_id);
						map.put("product_type_id", _product_type_id);
						map.put("quantity", getPreference(_product_id));
						TempData.ProductQuantity.add(map);
					}
					else
					{
						TempData.ProductQuantity.get(getIndex(_product_id)).put("quantity",  getPreference(_product_id));
					}


					
					/*if(QuantityEd.getText().toString().length()>0)
				    {
						if(isDouble(QuantityEd.getText().toString()))
						{
							
							
					         
					         Cursor c= db.rawQuery("SELECT quantity FROM van_stocks WHERE  product_id = '"+_product_id+"' and so_id='"+SO_ID+"'");
					         Log.e("Gitt Issue", "SELECT quantity  FROM van_stocks WHERE  product_id = '"+_product_id+"' and so_id='"+SO_ID+"'");
					         Log.e(".......COUNT:", ""+c.getCount());
					         String Quantity =  QuantityEd.getText().toString().trim();
					         double giventQty=Double.parseDouble(Quantity);
					         double stockqty=0; 
					         if(c!=null)
					         {
					        	 if(c.moveToFirst())
					        	 {
					        		 do{
					        			 stockqty=stockqty+c.getDouble(0);
					        			 
					        			 Log.e("vanqty", ""+c.getDouble(0));
					        			 
					        			 Log.e("Total vanqty", ""+stockqty);
					        		 }while(c.moveToNext());
					        	 }
					         }
					         
					         
					         if(giventQty>stockqty)
					         {



					        	 QuantityEd.setText(String.valueOf(stockqty));
					        	 savePreference(_product_id, String.valueOf(stockqty));


					        	 if(getIndex(_product_id)<0)
					        	 {
					        		 HashMap<String,String> map=new HashMap<String,String>();
					        		 map.put("product_id", _product_id);
					        		 map.put("product_type_id", _product_type_id);
					        		 map.put("quantity", getPreference(_product_id));
					        		 TempData.ProductQuantity.add(map);
					        	 }
					        	 else
					        	 {
					        		 TempData.ProductQuantity.get(getIndex(_product_id)).put("quantity",  getPreference(_product_id));
					        	 }


					        	 Toast.makeText(context, "Your stock limit for this product is "+stockqty, 1000).show();

					         }
					         else
					         {
//					        	 QuantityEd.setText(String.valueOf(giventQty));
					        	 savePreference(_product_id, String.valueOf(giventQty));


					        	 if(getIndex(_product_id)<0)
					        	 {
					        		 HashMap<String,String> map=new HashMap<String,String>();
					        		 map.put("product_id", _product_id);
					        		 map.put("product_type_id", _product_type_id);
					        		 map.put("quantity", getPreference(_product_id));
					        		 TempData.ProductQuantity.add(map);
					        	 }
					        	 else
					        	 {
					        		 TempData.ProductQuantity.get(getIndex(_product_id)).put("quantity",  getPreference(_product_id));
					        	 }
					         }

						}
				    
				    
					else
					{
						Toast.makeText(context, "Please enter correct number format!", Toast.LENGTH_SHORT).show();
						QuantityEd.setText("");
					}
				    }*/

				}
				

			}
		});






		return view2;
	}




	int getIndex(String value){
		int pos = -1;
		for(int i=0;i<TempData.ProductQuantity.size();i++)
		{
			HashMap<String,String> map=TempData.ProductQuantity.get(i);
			Log.e("PRODUCT_ID", map.get("product_id"));
			if(map.get("product_id").equalsIgnoreCase(value))
				pos=i;
		}

		return pos;
	}

	public void savePreference(String key, String value) 
	{
		SharedPreferences sharedPreferences = PreferenceManager.getDefaultSharedPreferences(context);
		Editor editor = sharedPreferences.edit();
		editor.putString(key, value);
		editor.commit();

	}

	public String getPreference(String key)
	{
		String value="";
		SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
		value = prefs.getString(key, "");

		return value;

	}  



	public boolean isDouble(String value) {
	    try {
	        Double.parseDouble(value);
	        return true;
	    } catch (NumberFormatException e) {
	        return false;
	    }
	}

	public boolean CheckValidation()
	{
		Log.e("ItemListFromDBForDetails",TempData.ProductQuantity.toString());
		for(int i=0;i<TempData.ProductQuantity.size();i++)
		{
			HashMap<String,String> map=TempData.ProductQuantity.get(i);
			Log.e("quantity", map.get("quantity"));
			if(map.get("quantity").equalsIgnoreCase("0.0")||map.get("quantity").equalsIgnoreCase("0")||map.get("quantity").equalsIgnoreCase(""))
//			if(map.get("Flag").equals("1"))
				return false;
		}
	   return true;
	}

}
