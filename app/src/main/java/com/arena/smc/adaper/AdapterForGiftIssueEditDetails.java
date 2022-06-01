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

import com.arena.smc.sales.CollectedListActivity;
import com.arena.smc.sales.DatabaseHandler;
import com.arena.smc.sales.Doctor_Visit_Add;
import com.arena.smc.sales.GiftIssueEditListActivity;
import com.arena.smc.sales.LoginActivity;
import com.arena.smc.sales.MainActivity;
import com.arena.smc.sales.R;
import com.arena.smc.sales.SO_AccountEditAllActivity;
import com.arena.smc.sales.SO_AddVehicleStoctDetailsActivity;
import com.arena.smc.sales.SO_ClaimListEditActivity;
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
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RatingBar;
import android.widget.RelativeLayout;
import android.widget.SimpleCursorAdapter;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.AdapterView.OnItemSelectedListener;

public class AdapterForGiftIssueEditDetails extends BaseAdapter {

	// Declare Variables
	Context context;
	String SO_ID;

	DatabaseHandler db;





	ArrayList<HashMap<String, String>> itemListContent = new ArrayList<HashMap<String, String>>();


	public AdapterForGiftIssueEditDetails(Context context,ArrayList<HashMap<String, String>> arraylistContent) {
		this.context = context;
		itemListContent = arraylistContent;
		db = new DatabaseHandler(context);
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


		View view2 = LayoutInflater.from(parent.getContext()).inflate(R.layout.gift_issue_edit_details_row, null);
		final TextView ProductNametxt = (TextView)view2.findViewById(R.id.ProductNametxt);
		final EditText QuantityEd = (EditText)view2.findViewById(R.id.QuantityEd);





		HashMap<String, String> mapContent = new HashMap<String, String>();
		mapContent = itemListContent.get(position);
		ProductNametxt.setText( mapContent.get("product_name"));

		String quantity = mapContent.get("product_quantity");
		final String _product_id = mapContent.get("product_id");
		final String gift_issue_id = mapContent.get("gift_issue_id");

		QuantityEd.setText(quantity);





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

				Log.e("Length:", "......................"+s.length());
				if(s.length()<=0)
				{
					Log.e("b_product_quantity:", ".........."+getPreference(_product_id));
					savePreference(_product_id," ");
					Log.e("a_product_quantity:", "..........."+getPreference(_product_id));


				}

				Log.e("Quantity_Length:", ""+s.length());
				
				
				 double vanqty=0; 
				double stockqty=0; 

				if(QuantityEd.getText().toString().length()>0)
				{
					if(isDouble(QuantityEd.getText().toString()))
					{
						
						Cursor c2= db.rawQuery("SELECT quantity FROM van_stocks WHERE  product_id = '"+_product_id+"'");
						 Log.e("Gitt Issue", "SELECT quantity  FROM van_stocks WHERE  product_id = '"+_product_id+"'");
				         Log.e(".......COUNT:", ""+c2.getCount());
				       			        
			        	
				         if(c2!=null)
				         {
				        	 if(c2.moveToFirst())
				        	 {
				        		 do{
				        			 vanqty=Double.parseDouble(c2.getString(0));
				        			 Log.e("vanqty", ""+vanqty);
				        		  }while(c2.moveToNext());
				        	 }
				         }
				         
				         
						Cursor c= db.rawQuery("SELECT quantity FROM gift_issue_details WHERE  product_id = '"+_product_id+"' and gift_issue_id='"+gift_issue_id+"'");
						Log.e("Gitt Issue", "SELECT quantity FROM gift_issue_details WHERE  product_id = '"+_product_id+"' and gift_issue_id='"+gift_issue_id+"'");
						Log.e(".......COUNT:", ""+c.getCount());
//						String Quantity =  s.toString().trim();
						String Quantity =  QuantityEd.getText().toString();
						double giventQty=Double.parseDouble(Quantity);

						if(c!=null)
						{
							if(c.moveToFirst())
							{
								do{
									stockqty=vanqty+Double.parseDouble(c.getString(0));
									Log.e("stockqty", ""+stockqty);
								}while(c.moveToNext());
							}
						}


						if(giventQty>stockqty)
						{

							QuantityEd.setText(String.valueOf(stockqty));
							savePreference(_product_id, String.valueOf(stockqty));
							
														
							Toast.makeText(context, "Your stock limit for this product is "+stockqty, 1000).show();

						}

					}


					else
					{
						Toast.makeText(context, "Please enter correct number format!", Toast.LENGTH_SHORT).show();
						QuantityEd.setText("");
					}
				}
				
				savePreference12(_product_id, QuantityEd.getText().toString());
			}
		});



		Button EditBtn = (Button)((Activity) context).findViewById(R.id.edit_button);

		EditBtn.setOnClickListener(new OnClickListener() {

			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub



				db=new DatabaseHandler(context);
				String query="SELECT product_id,quantity FROM gift_issue_details WHERE gift_issue_id='"+gift_issue_id+"'";
				Log.e("Memos Query:", query);
				Cursor cursor=  db.rawQuery(query);
				if(cursor!=null)
				{
					if(cursor.moveToFirst())
					{
						do{

							String productID=cursor.getString(0);
							double SalesQty=Double.parseDouble(cursor.getString(1));
							double vanStockQty = 0;
							Log.e("SalesQty", " "+SalesQty);


							String queryFirstRow="SELECT  * FROM van_stocks WHERE product_id='"+productID+"' LIMIT 1";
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
										vanStockQty = Double.parseDouble(c.getString(c.getColumnIndex("quantity")));
										double netAmount = vanStockQty+SalesQty;
										String updateQuery="UPDATE van_stocks SET quantity= '"+netAmount+"' WHERE _id='"+c.getString(0)+"'";	
										Log.e("UPDATE QUERY",updateQuery);
										db.excQuery(updateQuery);
									}while(c.moveToNext());
								}
							}

						}while(cursor.moveToNext());
					}
				}

				db.excQuery("DELETE  FROM gift_issue_details WHERE gift_issue_id='"+gift_issue_id+"'");


				for(int i=0;i<itemListContent.size();i++)
				{



					Log.e("gift_issue_id","~~~~~~~~~~~~~~~~~~~~~~~~"+ gift_issue_id);
					if(!itemListContent.get(i).get("product_quantity").equalsIgnoreCase("")&&!itemListContent.get(i).get("product_quantity").equalsIgnoreCase("0.0"))
					{
						
						String QTY = getPreference12(itemListContent.get(i).get("product_id"));
						
						if(!QTY.equals(""))
						{
							HashMap<String,String> map1=new HashMap<String,String>();

							Log.e("gift_issue_id","~~~~~~~~~~~~~~~~~~~~~~~~"+ gift_issue_id);
							Log.e("product_id","~~~~~~~~~~~~~~~~~~~~~~~~"+ itemListContent.get(i).get("product_id"));
							Log.e("quantity","~~~~~~~~~~~~~~~~~~~~~~~~"+ getPreference12(itemListContent.get(i).get("product_id")));
							
							
							String productId = itemListContent.get(i).get("product_id");
							
							/*String updateQuery="UPDATE gift_issue_details SET quantity= '"+QTY+"' WHERE product_id='"+productId+"' and gift_issue_id='"+gift_issue_id+"'";	
							Log.e("UPDATE Issue QUERY",updateQuery);
							db.excQuery(updateQuery);*/


							map1.put("gift_issue_id", gift_issue_id);
							map1.put("product_id", itemListContent.get(i).get("product_id"));
							map1.put("quantity",getPreference12(itemListContent.get(i).get("product_id")));
							db.InsertTable(map1, "gift_issue_details");
							UpdateVan(itemListContent.get(i).get("product_id"),getPreference12(itemListContent.get(i).get("product_id")));
						}
						
						
					}
					
					else
						Toast.makeText(context, "Please Enter Quantity",Toast.LENGTH_LONG).show();
				}
				
				
				
				Intent idn = new Intent(context, GiftIssueEditListActivity.class);
				context.startActivity(idn);
				((Activity) context).finish();

				
				/*String QTY = getPreference12(itemListContent.get(0).get("product_id"));

				if(!QTY.equalsIgnoreCase(""))
						{
					Intent idn = new Intent(context, GiftIssueEditListActivity.class);
					context.startActivity(idn);
					((Activity) context).finish();

						}
				else
					Toast.makeText(context, "Please Enter Quantity",Toast.LENGTH_LONG).show();
*/
			

				//				itemClaims.clear();


			}
		});

		return view2;
	}


	public void UpdateVan(String product_id,String quantity)
	{
		String checkAmount= "SELECT quantity,current_inventory_id,batch_no,expire_date,_id FROM van_stocks WHERE product_id= "+product_id+ " AND so_id="+getPreference("SO")+" Order By batch_no, expire_date";
		Log.e("checkAmount1", checkAmount);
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

	public boolean isDouble(String value) {
		try {
			Double.parseDouble(value);
			return true;
		} catch (NumberFormatException e) {
			return false;
		}
	}

	int getIndex(String value){
		int pos = -1;
		for(int i=0;i<itemListContent.size();i++)
		{
			HashMap<String,String> map=itemListContent.get(i);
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
	public void savePreference12(String key, String value) 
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
	public String getPreference12(String key)
	{
		String value="";
		SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
		value = prefs.getString(key, "");

		return value;

	}  





}
