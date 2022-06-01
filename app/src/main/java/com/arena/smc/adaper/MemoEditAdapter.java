package com.arena.smc.adaper;

import java.lang.reflect.Modifier;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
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
import com.arena.smc.sales.MarketProductReturnDetailsActivity;
import com.arena.smc.sales.R;
import com.arena.smc.sales.SO_AddVehicleStoctDetailsActivity;
import com.arena.smc.sales.SalesOrderDetailsActivity;
import com.arena.smc.util.ParentActivity;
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
import android.webkit.WebView.FindListener;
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

public class MemoEditAdapter extends BaseAdapter {

	// Declare Variables
	Context context;
	public static SQLiteDatabase myDB;
	String SO_ID;
	ArrayList<HashMap<String, String>> itemListContent = new ArrayList<HashMap<String, String>>();
	ArrayList<HashMap<String, String>> returnContent = new ArrayList<HashMap<String, String>>();
	ArrayList<HashMap<String,String>> Bonus=new ArrayList<HashMap<String,String>>();
	ArrayList<Integer> num=new ArrayList<Integer>();
	String price="";
	String TargetCustomer="0";
	String InstietuteID="";


	TextView NameTv,UPrice,TPrice,txtTotal,txtCredit,txtDueChanged;
	EditText QuantityEd,etPayment;
	ImageView ActionBtn;
	String product_name="",Quantity="",product_id="",has_combination="",general_price="";
	Double sum=0.0;
	String outlet_ID="";

	public MemoEditAdapter(Context context,ArrayList<HashMap<String, String>> arraylistContent, String _SO_ID,String outlet_ID) {
		this.context = context;
		this.outlet_ID=outlet_ID;
		itemListContent = arraylistContent;
		SO_ID = _SO_ID;
		/*myDB =  context.openOrCreateDatabase("SMC_SALES_db", SQLiteDatabase.CREATE_IF_NECESSARY, null);
		myDB.setVersion(1);
		myDB.setLocale(Locale.getDefault());*/
		TargetCustomer=TempData.TargetCustomer;
	    InstietuteID=TempData.InstituteID;
		Log.e("Target:"+TargetCustomer, "Institude: "+InstietuteID);
		sum=0.0;
		 txtTotal = (TextView)((Activity) context).findViewById(R.id.TotalTv);
	     txtCredit = (TextView)((Activity) context).findViewById(R.id.CreditTv);
        etPayment = (EditText)((Activity) context).findViewById(R.id.etPayment);
        txtDueChanged = (TextView)((Activity) context).findViewById(R.id.txtDueChanged);

        Log.e("TargetUser:",TargetCustomer);

		UpdatePrice();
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
		
		
		returnContent=itemListContent;
		
		// Declare Variables
//		View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.activity_main_row, null);
		View view2 = LayoutInflater.from(parent.getContext()).inflate(R.layout.sales_order_details_row, null);
		
		 NameTv = (TextView)view2.findViewById(R.id.ProductNametxt);
		 UPrice = (TextView)view2.findViewById(R.id.U_Pricetxt);
		 TPrice = (TextView)view2.findViewById(R.id.T_Pricetxt);
		 QuantityEd = (EditText)view2.findViewById(R.id.QuantityEdTxt);
		 ActionBtn = (ImageView)view2.findViewById(R.id.ActionBtn);

	   
		HashMap<String, String> mapContent = new HashMap<String, String>();
		mapContent = itemListContent.get(position);
		product_name= mapContent.get("product_name");
	    Quantity= mapContent.get("quantity");
		
	    
	    product_id= mapContent.get("product_id");
		
		
		
		 has_combination= mapContent.get("has_combination");
		 general_price= mapContent.get("general_price");
		 Log.e("general_price", "....."+general_price);
		

		
		if(!Quantity.equals(""))
		{
			
			if(general_price==null)
			{
				NameTv.setText(product_name);
				QuantityEd.setText(Quantity);
				
			}
			else
			{
				Double _generalPrice = Double.parseDouble(general_price);
				Double _Quantity = Double.parseDouble(Quantity);
				Double T_Price= _generalPrice*_Quantity;
						
				NameTv.setText(product_name);
				if(Quantity.equalsIgnoreCase("0"))
				{
				QuantityEd.setText("");
				UPrice.setText(String.valueOf(((ParentActivity) context).roundTwoDecimals(Double.parseDouble("0.00"))));

				}
				else
				{
			    UPrice.setText(String.valueOf(((ParentActivity) context).roundTwoDecimals(Double.parseDouble(general_price))));
				QuantityEd.setText(Quantity);
				}
				
				Log.e("SCROLLING PRICE:","......."+T_Price);
				//TPrice.setText(""+T_Price);
				
				TPrice.setText(String.valueOf(((ParentActivity) context).roundTwoDecimals(Double.parseDouble(""+T_Price))));
			}
			
		}
		
				// TODO Auto-generated method stub
				QuantityEd.addTextChangedListener(new TextWatcher() {
					@Override
					public void onTextChanged(CharSequence s, int start, int before, int count) {
					}
					
					@Override
					public void beforeTextChanged(CharSequence s, int start, int count,
							int after) {
					}
					@Override
					public void afterTextChanged(Editable s) {
						// TODO Auto-generated method stub
						Log.e("AFTER:", s.toString());

						
						if(s.toString().length()==0)
                          {
					      itemListContent.get(position).put("quantity", "0");
	 					  String query="UPDATE product_table SET product_quantity = "+"'"+s.toString()+"'"+" WHERE product_id = "+"'"+itemListContent.get(position).get("product_id")+"'"+" AND outlet_id='"+outlet_ID+"'";
					      LoginActivity.myDB.execSQL(query);
					      Log.e("QUERY", query);
					      UpdatePrice();
                          }
                          else
                          {
                        	
                        	  
         					 Cursor c= LoginActivity.myDB.rawQuery("SELECT product_quantity  FROM product_for_add_vehicle_table WHERE  product_id = '"+itemListContent.get(position).get("product_id")+"' and so_id='"+SO_ID+"'",null);
        			         Log.e(".......COUNT:", ""+c.getCount());
        			         Log.e(".......QUERY:", "SELECT product_quantity  FROM product_for_add_vehicle_table WHERE  product_id = '"+itemListContent.get(position).get("product_id")+"' and so_id='"+SO_ID+"'");
        			         String Quantity =  s.toString();
        		        	 int giventQty=Integer.parseInt(Quantity);
        			         int stockqty=0; 
        			         
        			      
        			         if(c!=null)
        			         {
        			        	 if(c.moveToFirst())
        			        	 {
        			        		 do{
        			        			 stockqty=stockqty+Integer.parseInt(c.getString(0));
        			        			 Log.e("vanqty", ""+stockqty);
        			        		  }while(c.moveToNext());
        			        	 }
        			         }
        			         
        			         String QUANTITY="";
        		               if(giventQty>stockqty)
        		                {
        		            	   QUANTITY=""+stockqty;
        		                  Toast.makeText(context, "Stoct limit of this product "+stockqty, 1000).show();
        		               
        		                }
        		                else
        		                {
        		                	QUANTITY=""+giventQty;

        		                }

        		               Log.e("quantity..........",""+ QUANTITY);
        		               Log.e("QuantityEd quantity..........",""+ QuantityEd.getText().toString());

        		               
     					   

        		               //QuantityEd.setText("0");
                        	  
     					   String query="UPDATE product_table SET product_quantity = "+"'"+QUANTITY+"'"+" WHERE product_id = "+"'"+itemListContent.get(position).get("product_id")+"'"+" AND outlet_id='"+outlet_ID+"'";
 					       Log.e("QUERY", query);
   					       LoginActivity.myDB.execSQL(query);
    					   itemListContent.get(position).put("quantity", QUANTITY);
    					   UpdatePrice();
                          
                          
                          
                          }
					}
				});
		
		
		

		ActionBtn.setOnClickListener(new OnClickListener() {
			
			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub
				
				//itemListContent.get(position).get("product_id");
				
//				LoginActivity.myDB.execSQL("DELETE FROM product_market_table where product_id="+"'"+product_id+"'");
				LoginActivity.myDB.execSQL("UPDATE product_table SET boolean12 = "+"'"+"false"+"'"+", product_quantity="+"'"+""+"'"+" WHERE product_id = "+"'"+itemListContent.get(position).get("product_id")+"'"+"and so_id="+"'"+SO_ID+"' AND outlet_id='"+outlet_ID+"'");
			
				Log.e("Delete Query:", "UPDATE product_table SET boolean12 = "+"'"+"false"+"'"+", product_quantity="+"'"+""+"'"+" WHERE product_id = "+"'"+itemListContent.get(position).get("product_id")+"'"+"and so_id="+"'"+SO_ID+"' AND outlet_id='"+outlet_ID+"'");
				
				Toast.makeText(context, "Product has deleted successfully", Toast.LENGTH_LONG).show();
				itemListContent.remove(position);
				UpdatePrice();
				
				
				
			}
		});
	  
	etPayment.addTextChangedListener(new TextWatcher() {
			
			@Override
			public void onTextChanged(CharSequence s, int start, int before, int count) {
			}
			
			@Override
			public void beforeTextChanged(CharSequence s, int start, int count,
					int after) {
			}
			
			@Override
			public void afterTextChanged(Editable s) {
				// TODO Auto-generated method stub
				
				double paymentAmunt=0.0;
				double totalAmount=0.0;
				totalAmount= Double.parseDouble(txtTotal.getText().toString());
				if(s.toString().length()!=0)
				{
				 paymentAmunt= Double.parseDouble(s.toString());
				 if(paymentAmunt>totalAmount)
				 {
					 txtDueChanged.setText("Change:"); 
					 txtCredit.setText(String.valueOf(paymentAmunt-totalAmount));
				 }
				 else
				 {
					 txtDueChanged.setText("Due:"); 
					 txtCredit.setText(String.valueOf(totalAmount-paymentAmunt));
 
				 }
				 
				}
				
			}
		});

		
		return view2;
	}





	
	
public void	UpdatePrice()
	{
	
	
	ArrayList<ArrayList<String>> ArrCombine=new ArrayList<ArrayList<String>>();
    ArrayList<String> slaveID=new ArrayList<String>();
    ArrayList<String> generalID=new ArrayList<String>();
    ArrayList<String> combineID=new ArrayList<String>();
	ArrayList<String> inList=new ArrayList<String>();
	ArrayList<String> quantity=new ArrayList<String>();
	
	for(int i=0;i<itemListContent.size();i++)
		{
		 inList.add(itemListContent.get(i).get("product_id")) ;
		 Log.e("IDDDDDDDDDDDDDDDDDD:", itemListContent.get(i).get("product_id"));
		}
	for(int i=0;i<itemListContent.size();i++)
	{
		quantity.add(itemListContent.get(i).get("quantity")) ;
		savePreference(itemListContent.get(i).get("product_id"), itemListContent.get(i).get("quantity"));
		
	   Log.e("quantity:", itemListContent.get(i).get("quantity"));
	}
	
	HashMap<String,String> priceMap=new HashMap<String,String>();
	
	if(!TargetCustomer.equalsIgnoreCase("0"))
	{
		for(int i=0;i<inList.size();i++)
			priceMap.put(inList.get(i), Checkproduct_price(inList.get(i)));
	}

		if(TargetCustomer.equalsIgnoreCase("0"))
		{
			InstietuteID="0";
		
		    for(int i=0;i<inList.size();i++)
		    {
		    	Log.e("PRISING TYPE: ", inList.get(i)+": "+CheckPriceType(inList.get(i)));
		    	    if(CheckPriceType(inList.get(i)).equalsIgnoreCase("COMBINE"))
		    	    	combineID.add(inList.get(i));
		    	    if(CheckPriceType(inList.get(i)).equalsIgnoreCase("SLAVE"))
		    	    		slaveID.add(inList.get(i));
		    	    if(CheckPriceType(inList.get(i)).equalsIgnoreCase("GENERAL"))
		    	    	generalID.add(inList.get(i));
		    }
		    
		    
		    Log.e("COMBINE SIZE:", ""+combineID.size());
		    String combination_id = "";
		    for(int i=0;i<combineID.size();i++) 
		    { 
		    	Cursor cursor=LoginActivity.myDB.rawQuery("SELECT combination_id FROM product_combination WHERE product_id= '"+combineID.get(i)+"' AND combination_id!=0", null);
		    	Log.e("OUTER_QUERY:", "SELECT combination_id FROM product_combination WHERE product_id= '"+combineID.get(i)+"' AND combination_id!=0");
		    	Log.e("OUTER_QUERY_COUNT", ""+cursor.getCount());
		    	if(cursor!=null)
		    	{
		    		if(cursor.moveToFirst())
		    		{
		    			do{
		    				combination_id = cursor.getString(0);
				        	Cursor cursor1=LoginActivity.myDB.rawQuery("SELECT * FROM product_combination WHERE combination_id= '"+cursor.getString(0)+"'", null);
				        	Log.e("INNER QUERY:", "SELECT * FROM product_combination WHERE combination_id= '"+cursor.getString(0)+"'")	;
				        	Log.e("INNER QUERY_COUNT:", ""+cursor1.getCount())	;
				        	 if(cursor1!=null)
				        		{
				        			if(cursor1.moveToFirst())
				        			{
				        				  ArrayList<String> combinationList=new ArrayList<String>();
				        				  do{
				        					//.....combine id added  to list.......
				        					  if(!combinationList.contains(cursor1.getString(1)))
				        					     combinationList.add( cursor1.getString(1));
				        					Log.e("CombineID",  cursor1.getString(1));
				        					
				        				  }while(cursor1.moveToNext());
				        				  
						     			   if(ArrCombine.size()==0)
						     			   {
						     			   ArrCombine.add(combinationList);
								           Log.e("added to combine list", "added");
						     			   }
						     			   else
						     			   {
						     				   if(ArrCombine.contains(combinationList))
						     					   Log.e("Duplicate", "True");
						     				   else 
						     					   ArrCombine.add(combinationList);   
						     			   }
				        			}
				        		}
		    				
		    				
		    			}while(cursor.moveToNext());
		    		}
		    	}
		    	
		    	
		    	
		    	
	    }
		    
		    Log.e("COMBINE ARRAY:", ArrCombine.toString());
		 
		

	
		    Log.e("ArrCombine.size()", ArrCombine.size()+"");
		     Log.e("QUANTITY ARRAY", quantity.toString());
		    
		    for(int i=0;i<ArrCombine.size();i++)
		    {
		    	
		    	
		    	
		    	 int QUANTITY=0;
		    	
		    	 ArrayList<String> arrCheck=ArrCombine.get(i);
		    	 Log.e("ArraySize:", arrCheck.size()+"");
		    	 String  comProduct=combineID.get(i);
		    	 int index=inList.indexOf(combineID.get(i));

		    	 for(int j=0;j<arrCheck.size();j++)
		    	 {
		    		 
		    		 Log.e(".............", ".............");
		    		 Log.e("COMBINE ID:",arrCheck.get(j));
		    	     if(!getPreference(arrCheck.get(j)).equalsIgnoreCase(""))
		    		 QUANTITY=QUANTITY+Integer.parseInt(getPreference(arrCheck.get(j)));
		    	
		         }
		    	 Log.e("INDi....QUANTITY", ""+QUANTITY);
		    	     if(inList.containsAll(arrCheck))
		        	     {
		        	      
		    	    	 //Log.e("ArrCombine.get(i).get(index))",""+ArrCombine.get(i).get(index));
		    	    	 //Log.e("ArrCombine.get(index).get(i))",""+ArrCombine.get(index).get(i));
		    	    	 Log.e("QUANTITY111",""+QUANTITY);
		    	    	 
		    	    	    String ProductCombinationID="";
	        	        	String query3="SELECT combination_id FROM product_combination WHERE product_id='"+ArrCombine.get(i).get(0) +"' AND combination_id!=0";
	        	        	Cursor  cursor3= LoginActivity.myDB.rawQuery(query3, null); 
		        	        	if(cursor3.moveToFirst())
		        	        	{
				        	        		do{
				        	        			ProductCombinationID=cursor3.getString(0);
				        	        		 }while(cursor3.moveToNext());
		        	        	}

		    	    	         Log.e("ProductCombinationID","..........."+ProductCombinationID);
		    	    	         if(CheckCombineQuantity(QUANTITY, ArrCombine.get(i).get(0),ProductCombinationID))
		    	    	         {
		 		        	        for(int j=0;j<arrCheck.size();j++)
				        	        {
				        	        	String combinationID="";
				        	        	String query1="SELECT combination_id FROM product_combination WHERE product_id='"+arrCheck.get(j) +"' AND combination_id!=0";
				        	        	Log.e("query1", query1);
				        	        	Cursor  cursor1= LoginActivity.myDB.rawQuery(query1, null); 
				        	        	if(cursor1.moveToFirst())
				        	        	{
				        	        		do{
				        	        			combinationID=cursor1.getString(0);
				        	        		}while(cursor1.moveToNext());
				        	        	}
				        	        	
				        	            Log.e("combinationID", combinationID);	
				        	        	String query2="SELECT price From product_combination WHERE product_id='"+arrCheck.get(j)+"' AND combination_id='"+combinationID+"' AND effective_date<='"+((ParentActivity) context).getCurrentDate()+"' AND min_quantity<="+QUANTITY+"  order by effective_date LIMIT 1";
				        	        	Log.e("COMBINATION PRICE QUERY:", query2);
				        	        	Cursor  cursor2= LoginActivity.myDB.rawQuery(query2, null);  
				        	        	if(cursor2.moveToFirst())
				        	        	{
					        		    	 do{
					        		    		 Log.e("COMBINATION_Price:", cursor2.getString(0));
					        		    		 priceMap.put(arrCheck.get(j),cursor2.getString(0));
					        		    	 }while(cursor2.moveToNext());
				        	        	}
				        	        } 
		    	    	         
		    	    	         }
		    	    	         else
		    	    	         {
				    	    	      slaveID.addAll(ArrCombine.get(i));
				        	    	 //ArrCombine.remove(i);
				        	    	  Log.e("RETURN1", "return1");
		    	    	         }
		    	    	         
		  
		        	     
		                 }
		   
		    	     else
		    	     {
		    	    	 slaveID.addAll(ArrCombine.get(i));
			   	    	  //ArrCombine.remove(i);
		    	     }
		  
		    
		
		    }}    
		    
		    Log.e("............................................................................", "......................");
		
		
		   for(int i=0;i<inList.size();i++)
			   Log.e("Selected ID",inList.get(i));
		     
		   
		   Log.e("SLIVE SIZE:", ""+slaveID.size());
		   for(int i=0;i<slaveID.size();i++)
		   {
			     if(inList.contains(slaveID.get(i)))
			     {
			     int index=inList.indexOf(slaveID.get(i));
		    	 int Quantity=Integer.parseInt(quantity.get(index));
		         if(!priceMap.containsKey(slaveID.get(i)))
		        	priceMap.put(slaveID.get(i), CheckSlapPrice(Quantity, slaveID.get(i)));
			     }
					 
	      }
		
		   for(int i=0;i<generalID.size();i++)
		   {
		        if(!priceMap.containsKey(generalID.get(i)))
		        	priceMap.put(generalID.get(i), Checkproduct_price(generalID.get(i)));
		        	//priceMap.put(generalID.get(i), "0");
		   }
	   

     
   
   
   for(int i=0;i<inList.size();i++)
  {
	  Log.e("ID: "+inList.get(i), "Price:"+priceMap.get(inList.get(i)));
      Log.e("............................................................................", "......................");

      itemListContent.get(i).put("general_price", priceMap.get(inList.get(i)));
     
    
  }	
      sum=0.0;
   
	for(int i=0;i<itemListContent.size();i++)
	{
		HashMap<String, String> map = itemListContent.get(i);
		Log.e("EEEEEEEEEEEEEEEEEEE", "XXXXXXXXXXXXXXXXXXXXXXXXX  general_price  "+map.get("general_price"));
		Log.e("EEEEEEEEEEEEEEEEEEE", "XXXXXXXXXXXXXXXXXXXXXXXXX  quantity "+map.get("quantity"));
	  sum=sum+(Double.parseDouble(map.get("general_price"))*Double.parseDouble(map.get("quantity")));
	}
	txtTotal.setText(String.valueOf(((ParentActivity) context).roundTwoDecimals(Double.parseDouble(""+sum))));//;//String.valueOf(((ParentActivity) context).roundTwoDecimals(Double.parseDouble(""+sum))));
	
	if(TempData.InstituteID.equalsIgnoreCase(""))
		etPayment.setText(txtTotal.getText().toString());
    
	double paymentAmunt=0.0;
	double totalAmount=0.0;
	totalAmount= Double.parseDouble(txtTotal.getText().toString());
	
	 paymentAmunt= Double.parseDouble(etPayment.getText().toString());
	 if(paymentAmunt>totalAmount)
	 {
		 txtDueChanged.setText("Change:"); 
		//String String.valueOf(((ParentActivity) context).roundTwoDecimals(Double.parseDouble(""+sum)));
		 txtCredit.setText(String.valueOf(paymentAmunt-totalAmount));
		 
		 
	 }
	 else
	 {
		 txtDueChanged.setText("Due:"); 
		 txtCredit.setText(String.valueOf(totalAmount-paymentAmunt));

	 }
	 
	
	 
	 BonusCalculation(itemListContent);
    notifyDataSetChanged();
		    
}
	
	
	
	
public ArrayList<HashMap<String, String>> getAdapterHashMapList()
{
	return returnContent;
}
public ArrayList<HashMap<String, String>> getBonusMapList()
{
	return Bonus;
}
	
	
public void BonusCalculation(ArrayList<HashMap<String,String>> itemListContent )
{
	TextView txtBonus=(TextView)((Activity) context).findViewById(R.id.txtBonus);
	txtBonus.setText("");
	
	Bonus.clear();

			for(int i=0;i<itemListContent.size();i++)
			{
				String	givenQty=itemListContent.get(i).get("quantity");
				String	ProductID=itemListContent.get(i).get("product_id");
			    Log.e("BONUS_QUANTITY------", givenQty);
			    Log.e("PRODUCT_ID------", ProductID);
			  
			    String query="SELECT * FROM bonus WHERE mother_product_id="+ProductID+" AND  mother_product_qty<="+givenQty+" limit 1";
			    Log.e("BONUS_QUERY:", query);
			    
			    Cursor cursor=LoginActivity.myDB.rawQuery(query,null);
			    //Log.e("COURSOR_COUNT:", ""+cursor.getCount());
			    if(cursor.getCount()>0)
			    {
			    	if(cursor.moveToFirst())
			    	{
			    		do{
			    			HashMap<String,String> map=new HashMap<String,String>();
			    			map.put("product_id", cursor.getString(4));
			    			map.put("item", cursor.getString(5));
			    			int bonusQty=Integer.parseInt(cursor.getString(6));
			    			int tableQty=Integer.parseInt(cursor.getString(3));
			    			
			    			int qty=(Integer.parseInt(givenQty)/tableQty)*bonusQty;
			    			
			    			         String QuantityCheck="";
			    			
			    			
			    			Log.e("QUANTITY_TABLE:", ""+tableQty);
			    			Log.e("QUANTITY_GIVEN:", ""+givenQty);
			    			Log.e("QUANTITY_PARSE:", ""+qty);
			    			
			    			
			    			
			    			int stockQty=0;
			    			String stockQtyquey="SELECT product_quantity FROM  product_for_add_vehicle_table WHERE product_id='"+ProductID+ "'";
			    			Log.e("STOCK QUERY:", stockQtyquey);
						    Cursor cursor1=LoginActivity.myDB.rawQuery(stockQtyquey,null);
						    if(cursor1!=null)
						    {
						    	if(cursor1.moveToFirst())
						    	{
						    		do{
						    			stockQty=Integer.parseInt(cursor1.getString(0));
						    			
						    		}while(cursor1.moveToNext());
						    	}
						    }
             
						   int GivenAndBonusQty=Integer.parseInt(givenQty)+qty;
						   Log.e("stockQty", ""+stockQty);
						   Log.e("GivenAndBonusQty", ""+GivenAndBonusQty);
			    			if(GivenAndBonusQty>stockQty)
			    			{
			    				qty=stockQty-Integer.parseInt(givenQty);
			    			}
			    			
			    	
						    if(getIndex(cursor.getString(4))<0)
						    {
						    	map.put("quantity", String.valueOf(qty));
						    	Bonus.add(map);
						    }
						    else
						    {
						    	int QUANTITY=Integer.parseInt(Bonus.get(getIndex(cursor.getString(4))).get("quantity"))+qty;
						    	Bonus.get(getIndex(cursor.getString(4))).put("quantity",String.valueOf(QUANTITY));
						    }

			    			
			    			
			    		}while(cursor.moveToNext());
			    	}
			    }
			
			}
		
		String bonusString="";
		for(int i=0;i<Bonus.size();i++)
		{
			bonusString=bonusString+ Bonus.get(i).get("item")+"("+Bonus.get(i).get("quantity")+")";
		    if(i!=Bonus.size()-1)
		    	bonusString=bonusString+", ";
		}

		
		if(bonusString.length()>0)
		txtBonus.setText(bonusString);
		else
		txtBonus.setText("");

}
	
	
	
	
	
	public boolean CheckCombineQuantity(int quantity,String product_id,String combination_id)
	{
		
		Log.e("Calling this method:", "called for "+product_id);
		Log.e("quantity", ""+quantity);
		Log.e("product_id", ""+product_id);
		Log.e("combination_id", ""+combination_id);

		//Cursor cursor=LoginActivity.myDB.rawQuery("SELECT *FROM product_combination WHERE product_id= '"+product_id+"' AND combination_id='"+combination_id+"'", null);
		Cursor cursor=LoginActivity.myDB.rawQuery("SELECT *FROM product_combination WHERE combination_id='"+combination_id+"'", null);
		Log.e("CheckCombineQuantityCount", ""+cursor.getCount());
	if(cursor.moveToFirst())
		{
			do{
				int qty=Integer.parseInt(cursor.getString(3));
				Log.e("Pass Quantity:", ""+quantity);
				Log.e("Quantity:", ""+qty);
	              if(quantity>=qty)
	              {
	            	  Log.e("TRUE","true");
	            	  return true;
	              }
	              else
	              {	            	  
	            	  Log.e("FALSE","false");
	            	  return false;
	              }
				
			}while(cursor.moveToNext());
		}
		return false;
	}
	
	public String CheckPriceType(String ID)
	{
		Cursor cursor=LoginActivity.myDB.rawQuery("SELECT *FROM product_combination WHERE product_id= '"+ID+"' ORDER BY combination_id desc", null);
		   if(cursor.getCount()==0)
		   {
			 return "GENERAL";
		   }
		   else
		   {
	            try
	            {
	            	if(cursor.moveToFirst())
	            	{
	            		do{
	            			 if(!cursor.getString(2).equalsIgnoreCase("0"))
	            				 return "COMBINE";
	            			 else
	            				 return "SLAVE";
	            		} while (cursor.moveToNext());
	            	}
	            }catch(Exception e){}
		   }
		return "";
	}

	
	
	public String Checkproduct_price(String product_id)
	{
		   String query2="SELECT price From product_price WHERE id='"+product_id+"' AND target_customer='"+TargetCustomer+"' AND institute_id='"+InstietuteID+"' AND effective_date<='"+((ParentActivity) context).getCurrentDate()+"' order by effective_date LIMIT 1";
		   Log.e("NGO_QUERY:", query2);
		   
		   
		   Cursor  cursor2= LoginActivity.myDB.rawQuery(query2, null);  
		   Log.e("count", " : "+cursor2.getCount());
		   if(cursor2.getCount() > 0)
		   {
		     if(cursor2.moveToFirst())
		     {
		    	 do{
		    		 return cursor2.getString(0);
		    	 }while(cursor2.moveToNext());
		     }
		   }else
		   {
			   String query3="SELECT price From product_price WHERE id='"+product_id+"' AND target_customer=0 AND price !='0.0' AND effective_date<='"+((ParentActivity) context).getCurrentDate()+"' order by effective_date LIMIT 1";
			   Cursor  cursor3= LoginActivity.myDB.rawQuery(query3, null);  
			   if(cursor3.getCount() > 0)
			   {
			   if(cursor3.moveToFirst())
			     {
			    	 do{
			    		 return cursor3.getString(0);
			    	 }while(cursor3.moveToNext());
			     }
			   }
		   }
         return "0.0";
	}
	
	public String CheckSlapPrice(int quantity,String product_id)
	{   num.clear();
	    String query1="SELECT min_quantity From product_combination WHERE product_id='"+product_id+"' AND combination_id=0 AND effective_date<='"+((ParentActivity) context).getCurrentDate()+"' order by effective_date LIMIT 1";
	    Cursor  cursor= LoginActivity.myDB.rawQuery(query1, null);
	    Log.e("QUERY", query1);
	    Log.e("COUNT", ""+cursor.getCount());
	    
	  if(cursor.getCount()>0) 
	  {
	   if (cursor.moveToFirst())
	    {
	    	do{
	    		num.add(Integer.parseInt(cursor.getString(0)));
	    	}while(cursor.moveToNext());
	    }
	  }  
	    num.add(0,0);
	    num.add(quantity);
	    num.add(8080);
	    Collections.sort(num);

	   
	
	    int i = 0; 
	    for(int k=0;k<num.size();k++)
	    {
	    	Log.e("NUM", " "+num.get(k));
		   if(num.get(k)==quantity)
			i=k;
	    }
	
	  
	    
	  //String query="SELECT price From product_combination WHERE product_id="+String.valueOf(product_id)+" AND combination_id=0 " +" AND "+ "min_quantity>="+String.valueOf(num.get(i-1))+" AND "+ "min_quantity <"+String.valueOf(num.get(i+1));

	  String query="SELECT price From product_combination WHERE product_id='"+String.valueOf(product_id)+"' AND combination_id=0 AND min_quantity <="+String.valueOf(num.get(i))+"  AND effective_date<='"+((ParentActivity) context).getCurrentDate()+"' ORDER BY effective_date, min_quantity DESC LIMIT 1";
 
	  Log.e("QUERY: ", query);
	   Cursor  cursor1= LoginActivity.myDB.rawQuery(query, null);  
	   Log.e("Second Cursor:", ""+cursor1.getCount());
	   if(cursor1.getCount()>0)
	   {
		   try {
	            if (cursor1.moveToFirst()) {
	                do {
	                	price=cursor1.getString(0);
	                	Log.e("Slave price:", price);
	                    return price;
	               } while (cursor1.moveToNext());
	            }
	
	        } finally {
	            try { cursor1.close(); } catch (Exception ignore) {}
            }

	   }
	   else
	   {
		   String query2="SELECT price From product_price WHERE id='"+product_id+ "' AND target_customer=0 AND price!='0.0'";
		   
		   Log.e("query2", query2);
		   Cursor  cursor2= LoginActivity.myDB.rawQuery(query2, null);  
		   if(cursor2.getCount()==0)
		   {
			   return "0.0";
		   }
		   
		   
		     if(cursor2.moveToFirst())
		     {
		    	 do{
	                	Log.e("General price:", cursor2.getString(0));
		    	        return cursor2.getString(0);
	                	//return "0";
		    	 }while(cursor2.moveToNext());
		     }
		
	   }
	   
	   
	   
	   
			return "0";

	}

	int getIndex(String value){
		  int pos = -1;
		  for(int i=0;i<Bonus.size();i++)
		  {
			  HashMap<String,String> map=Bonus.get(i);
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
		value = prefs.getString(key, "0");
		
		return value;
		
	}  

	public String roundTwoDecimal(double d)
	 {
		
		Log.e("Double:", String.valueOf(d));
		Log.e("Modulus:", String.valueOf(d%1));
		
		  if(d%1>0.0)
		  {
			  
	     DecimalFormat twoDForm = new DecimalFormat("#.##");
	     String value= String.valueOf(twoDForm.format(d));
	     String subValue=value.substring(value.indexOf('.'),value.length()-1);
	     Log.e("LENGTH:", subValue);
	              if(subValue.length()>1)
	        	 return String.valueOf(twoDForm.format(d));
	              else
	 	        	 return String.valueOf(twoDForm.format(d))+"0";
	  
	        
		  }
		  else
		  {
			     
			     return String.valueOf(d)+"0";
		  }
	 }	

	
}
