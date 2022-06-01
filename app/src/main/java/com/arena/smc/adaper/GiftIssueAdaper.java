package com.arena.smc.adaper;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import com.arena.smc.sales.DatabaseHandler;
import com.arena.smc.sales.GiftIssueActivity;
import com.arena.smc.sales.LoginActivity;
import com.arena.smc.sales.MainActivity;
import com.arena.smc.sales.R;
import com.arena.smc.util.AppManager;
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

public class GiftIssueAdaper extends BaseAdapter {

	// Declare Variables
	Context context;
	public static SQLiteDatabase myDB;
	String SO_ID;
	String OutletID;

	ArrayList<HashMap<String, String>> itemListContent = new ArrayList<HashMap<String, String>>();

	ArrayList<String> SELECTED_POS=new ArrayList<String>();
	DatabaseHandler db;
	Boolean validInput;


	public GiftIssueAdaper(Context context,ArrayList<HashMap<String, String>> arraylistContent, String _SO_ID, String _OutletID) {
		this.context = context;
		db=new DatabaseHandler(context);
		itemListContent = arraylistContent;
		SO_ID = _SO_ID;
		OutletID = _OutletID;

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
		View view2 = LayoutInflater.from(parent.getContext()).inflate(R.layout.gift_issue_row, null);

		TextView NameTv = (TextView)view2.findViewById(R.id.ProductNametxt);
		final EditText etQuantity = (EditText)view2.findViewById(R.id.etQuantity);
		final CheckBox chbox = (CheckBox)view2.findViewById(R.id.checkBox1);

		Button SaveButton = (Button)((Activity) context).findViewById(R.id.SaveButton);
		HashMap<String, String> mapContent = new HashMap<String, String>();
		mapContent = itemListContent.get(position);


		//		String product_id= mapContent.get("product_id");
		String product_name= mapContent.get("product_name");
		final String quantity= mapContent.get("quantity");
		final String _product_id = mapContent.get("product_id");
		Boolean b = Boolean.valueOf(mapContent.get("boolean"));

		chbox.setChecked(b);


		if(mapContent.get("boolean").equals("true"))
		{

			etQuantity.setText(mapContent.get("quantity"));

	     }


		NameTv.setText(product_name);


		chbox.setOnCheckedChangeListener(new OnCheckedChangeListener() {

			@Override
			public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
				// TODO Auto-generated method stub

				if(isChecked)
				{
					//validInput = true;
					AppManager.setOpenKeyBoard(context);
					etQuantity.setVisibility(View.VISIBLE);
					etQuantity.setFocusable(true);
					etQuantity.requestFocus();

					if(getArrayListIndex(""+position)<0)
						SELECTED_POS.add(""+position);
					itemListContent.get(position).put("boolean", "true");

					etQuantity.addTextChangedListener(new TextWatcher() {

						@Override
						public void onTextChanged(CharSequence s, int start, int before, int count) {
						}

						@Override
						public void beforeTextChanged(CharSequence s, int start, int count,
													  int after) {
						}

						@Override
						public void afterTextChanged(Editable s) {

							if(s.toString().length()>0)
							{
								itemListContent.get(position).put("quantity", etQuantity.getText().toString());

								Log.e("~~~~~~~~~~~~~~~~~~", "~~~~~~~~~~~~~~s.toString()~~~~~~~~~~~~"+s.toString());
							}
						}
					} );

				}
				else
				{
					//validInput = false;
					if(getArrayListIndex(""+position)>=0)
						SELECTED_POS.remove(""+position);
					itemListContent.get(position).put("boolean", "false");
					AppManager.setCloseKeyBoard(context, etQuantity);
					etQuantity.setVisibility(View.INVISIBLE);
					itemListContent.get(position).put("quantity", "");

				}

			}
		});



		SaveButton.setOnClickListener(new OnClickListener() {

			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub

				if(!TempData.OutletID.equalsIgnoreCase("0")) {

					if (hasSelect()) {
							DateFormat dateFormat = new SimpleDateFormat("yyyyMMddHHmmss");
							Calendar cal = Calendar.getInstance();


							String tempId = "GIFT_" + getPreference("SO") + dateFormat.format(cal.getTime());

							int currentMonth = Calendar.getInstance().get(Calendar.MONTH);
							if (getPreference("PharmaType").equalsIgnoreCase("1"))
								db.excQuery("UPDATE so_targets SET achieve_pharma_oc=achieve_pharma_oc+1 WHERE month_id=" + currentMonth + " AND territory_id=" + getPreference("Territory_Id") + " AND so_id=" + getPreference("SO"));
							else
								db.excQuery("UPDATE so_targets SET achieve_non_pharma_oc=achieve_non_pharma_oc+1 WHERE month_id=" + currentMonth + " AND territory_id=" + getPreference("Territory_Id") + " AND so_id=" + getPreference("SO"));


							String giftID = getPreference("SO") + dateFormat.format(cal.getTime());


							HashMap<String, String> map = new HashMap<String, String>();
							map.put("so_id", getPreference("SO"));
							map.put("temp_id", tempId);
							map.put("outlet_id", TempData.OutletID);
							map.put("gift_issue_id", "" + giftID);
							map.put("gift_issued_by", getPreference("SO"));
							map.put("gift_issue_date", ParentActivity.getCurrentDate());
							map.put("memo_no", "");
							map.put("isPushed", "0");
							db.InsertTable(map, "gift_issue");


							for (int i = 0; i < itemListContent.size(); i++) {

								Log.e("~~~~~~~~~~~~~~~~~~", "~~~~~~~~~~~~~~itemListContent~~~~~~~~~~~~" + itemListContent.toString());

								if (!itemListContent.get(i).get("quantity").equalsIgnoreCase("") && !itemListContent.get(i).get("quantity").equalsIgnoreCase("0.0")) {
									HashMap<String, String> map1 = new HashMap<String, String>();

									Log.e("~~~~~~~~~~~~~~~~~~", "~~~~~~~~~~~~~~product_id~~~~~~~~~~~~" + itemListContent.get(i).get("product_id"));
									Log.e("~~~~~~~~~~~~~~~~~~", "~~~~~~~~~~~~~~quantity~~~~~~~~~~~~" + itemListContent.get(i).get("quantity"));

									map1.put("gift_issue_id", "" + giftID);
									map1.put("product_id", itemListContent.get(i).get("product_id"));
									map1.put("quantity", itemListContent.get(i).get("quantity"));
									db.InsertTable(map1, "gift_issue_details");
									UpdateVan(itemListContent.get(i).get("product_id"), itemListContent.get(i).get("quantity"));
								}
							}

							TempData.OutletID = "";
							Toast.makeText(context, "Save Successfully", Toast.LENGTH_SHORT).show();
							Intent idn = new Intent(context, MainActivity.class);
							context.startActivity(idn);
							((Activity) context).finish();
						} else
							Toast.makeText(context, "Select gift item!", Toast.LENGTH_LONG).show();
				}else
						Toast.makeText(context, "Select Outlet!", Toast.LENGTH_LONG).show();
			  }
		});



		etQuantity.addTextChangedListener(new TextWatcher() {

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
					//validInput = false;
					Log.e("a_product_quantity:", "..........."+getPreference(_product_id));
				}

				Log.e("Quantity_Length:", ""+s.length());

				if(s.length()>0)
				{
					//validInput = true;
					if(isInteger(s.toString()))
					{
						Cursor c= db.rawQuery("SELECT quantity FROM van_stocks WHERE  product_id = '"+_product_id+"' and so_id='"+SO_ID+"'");
						Log.e("Gitt Issue", "SELECT quantity  FROM van_stocks WHERE  product_id = '"+_product_id+"' and so_id='"+SO_ID+"'");
						Log.e(".......COUNT:", ""+c.getCount());
						int count = c.getCount();
						String Quantity =  etQuantity.getText().toString().trim();
						double giventQty=Double.parseDouble(Quantity);
						itemListContent.get(position).put("quantity", String.valueOf(giventQty));
						double stockqty=0;
						if(c!=null)
						{
							if(c.moveToFirst())
							{
								do{
									stockqty=stockqty+Double.parseDouble(c.getString(0));
									Log.e("vanqty", ""+stockqty);
								}while(c.moveToNext());
							}
						}


						if(giventQty>stockqty)
						{



							etQuantity.setText(String.valueOf(stockqty));
							savePreference(_product_id, String.valueOf(stockqty));


//						    if(getIndex(_product_id)<0)
//						    {
//							HashMap<String,String> map=new HashMap<String,String>();
//							map.put("product_id", _product_id);
//							map.put("quantity", getPreference(_product_id));
//							ProductQuantity.add(map);
//						    }
//						    else
//						    {
//						    	ProductQuantity.get(getIndex(_product_id)).put("quantity",  getPreference(_product_id));
//						    }


							Toast.makeText(context, "Your stock limit for this product is "+stockqty, Toast.LENGTH_LONG).show();

						}

					}


					else
					{
						Toast.makeText(context, "Please enter correct number format!", Toast.LENGTH_SHORT).show();
						etQuantity.setText("");
					}
				}
			}
		});

		if(chbox.isChecked())
		{
			Log.e("checkboxcheck", String.valueOf(chbox.isChecked()));
			etQuantity.setVisibility(View.VISIBLE);
			//db.excQuery("UPDATE product_boolean_table SET quantity ="+"'"+QuantityEd.getText().toString()+"'" +", boolean = "+"'"+chbox.isChecked()+"'"+" WHERE product_id = "+"'"+_product_id+"'"+"and so_id="+"'"+SO_ID+"'"+" and outlet_id="+"'"+OutletID+"'");
		}
		return view2;
	}

	private boolean CheckValidation() {

		Log.e("itemlistcontent", String.valueOf(itemListContent.size()));
		Boolean reBool=true;
		for(int x=0;x<itemListContent.size();x++){
			Log.e("itemlist",itemListContent.get(x).get("quantity"));
		}
		return reBool;

	}

	public int getArrayListIndex(String value)
	{
		return SELECTED_POS.indexOf(value);
	}


	public Boolean hasSelect()
	{
		Boolean retBoll=false;
		for(int i=0;i<itemListContent.size();i++)
		{
			if(itemListContent.get(i).get("quantity").length()>0)
			{
				double qty =Double.parseDouble(itemListContent.get(i).get("quantity"));
				Log.e("qty", String.valueOf(qty));
				if(qty>0)
				{
					retBoll=true;
				}
			}
		}
		return retBoll;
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
					double consumedQuantity = 0.0;
					if(SellQuantity!=0)
					{
						String UpdateQunatity="";
						if(StrockQuantity>=SellQuantity)
						{
							UpdateQunatity=String.valueOf(StrockQuantity-SellQuantity);
							consumedQuantity = SellQuantity;
							SellQuantity=0;
						//	Log.e("update_qty2",UpdateQunatity+" consumedQuantity"+consumedQuantity+"SellQuantity"+SellQuantity);

						}
						else
						{
							UpdateQunatity=String.valueOf("0");
							SellQuantity=SellQuantity-StrockQuantity;
							consumedQuantity = StrockQuantity;
							//Log.e("update_qty1",UpdateQunatity+" consumedQuantity"+consumedQuantity+" StrockQuantity "+StrockQuantity);
						}
						Log.e("update_qty",UpdateQunatity+" consumedQuantity"+consumedQuantity);
						UpdateQunatity = ParentActivity.UpdateVanQuntityMinus(consumedQuantity,StrockQuantity,product_id,db);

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

	/*public boolean isDouble(String value) {
	    try {
	        Double.parseDouble(value);
	        return true;
	    } catch (NumberFormatException e) {
	        return false;
	    }
	}*/

	public boolean isInteger(String value) {
		try {
			Integer.parseInt(value);
			return true;
		} catch (NumberFormatException e) {
			return false;
		}
	}

	//	int getIndex(String value){
//		  int pos = -1;
//		  for(int i=0;i<ProductQuantity.size();i++)
//		  {
//			  HashMap<String,String> map=ProductQuantity.get(i);
//			  Log.e("PRODUCT_ID", map.get("product_id"));
//			  if(map.get("product_id").equalsIgnoreCase(value))
//				  pos=i;
//		  }
//
//		return pos;
//		}
	public String getPreference(String key)
	{
		String value="";
		SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
		value = prefs.getString(key, "0");

		return value;

	}

	public void savePreference(String key, String value)
	{
		SharedPreferences sharedPreferences = PreferenceManager.getDefaultSharedPreferences(context);
		Editor editor = sharedPreferences.edit();
		editor.putString(key, value);
		editor.commit();

	}

}
