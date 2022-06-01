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
import com.arena.smc.sales.LoginActivity;
import com.arena.smc.sales.R;
import com.arena.smc.sales.SO_AccountActivity;
import com.arena.smc.sales.SO_AddVehicleStoctDetailsActivity;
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
import android.view.inputmethod.InputMethodManager;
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

public class AdaperForSoStackSubtract extends BaseAdapter {

	// Declare Variables
	Context context;
	String SO_ID;
	DatabaseHandler db;

	ArrayList<HashMap<String, String>> itemListContent = new ArrayList<HashMap<String, String>>();
	Button NextButton;

	public static  ArrayList<HashMap<String, String>> ProductQuantity = new ArrayList<HashMap<String, String>>();

	public static  ArrayList<String> chxSelected=new ArrayList<String>();

	//	HomeProjectListAdapter featuredProjectsListAdapter;

	String nextStratus="";

	double updateQuantity=0;

	public AdaperForSoStackSubtract(Context context,ArrayList<HashMap<String, String>> arraylistContent, String _SO_ID) {
		this.context = context;

		itemListContent = arraylistContent;
		SO_ID = _SO_ID;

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

		View view2 = LayoutInflater.from(parent.getContext()).inflate(R.layout.product_row, null);
		TextView NameTv = (TextView)view2.findViewById(R.id.prodcutName);
		final EditText QuantityEd = (EditText)view2.findViewById(R.id.QuantityEdTxtforProduct);
		final CheckBox chbox = (CheckBox)view2.findViewById(R.id.checkBox1);

		HashMap<String, String> mapContent = new HashMap<String, String>();

		mapContent = itemListContent.get(position);

		final String product_name= mapContent.get("product_name");
		final String boolean100= mapContent.get("boolean12");
		final String _product_id= mapContent.get("product_id");
		final String product_category_id= mapContent.get("product_category_id");

		NameTv.setText(product_name);

		if(chxSelected.contains(""+position)&&!getPreference(_product_id).equalsIgnoreCase(""))
		{
			chbox.setChecked(true);
			QuantityEd.setVisibility(View.VISIBLE);
			QuantityEd.setText(getPreference(_product_id));
		}

		// QuantityEd.setText(getPreference(_product_id));

		chbox.setOnCheckedChangeListener(new OnCheckedChangeListener() {
			@Override
			public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
				// TODO Auto-generated method stub
				InputMethodManager imm = (InputMethodManager)context.getSystemService(Context.INPUT_METHOD_SERVICE);
				if(isChecked)
				{
					if(imm != null){
						imm.toggleSoftInput(0, InputMethodManager.SHOW_IMPLICIT);
					} 

					chbox.setFocusable(true);
					//QuantityEd.setFocusable(true);
					Log.e("Position:", ""+position);
					chxSelected.add(""+position);
					QuantityEd.setVisibility(View.VISIBLE);
					QuantityEd.setFocusableInTouchMode(true);
					QuantityEd.requestFocus();

					Log.e("GETINDEX ProductID",""+QuantityEd.getText().toString());
					if(QuantityEd.getText().toString().length()>=1)	
					{
						Log.e("GETINDEX ProductID",""+_product_id);
						Log.e("GETINDEX",""+getIndex(_product_id));
						Log.e("ProductQuantity Push",""+ProductQuantity.toString());
						if(getIndex(_product_id)<0)
						{
							HashMap<String,String> map=new HashMap<String,String>();
							map.put("product_id", _product_id);
							map.put("quantity", getPreference(_product_id));
							ProductQuantity.add(map);
						}
						else
						{
							ProductQuantity.get(getIndex(_product_id)).put("quantity",  getPreference(_product_id));
						}
					}

					for(int i=0;i<chxSelected.size();i++)
						Log.e("SELECTED POSITION:", ""+chxSelected.get(i));
				}



				else
				{  

					if(imm != null){
						imm.hideSoftInputFromWindow(QuantityEd.getWindowToken(), 0);
					}
					chxSelected.remove(""+position);
					for(int i=0;i<chxSelected.size();i++)
						Log.e("SELECTED POSITION:", ""+chxSelected.get(i));

					int index=getIndex(_product_id);
					Log.e("INDEX", ""+index);

					Log.e("BEFORE", ProductQuantity.toString());
					if(index!=-1)
					{
						ProductQuantity.remove(index);
					}

					Log.e("AFTER", ProductQuantity.toString());

					QuantityEd.setVisibility(View.INVISIBLE);
				}
			}
		});












		NextButton = (Button)((Activity) context).findViewById(R.id.NextButton);
		NextButton.setText("Save");
		NextButton.setOnClickListener(new OnClickListener() {

			@Override
			public void onClick(View v) {

				int Id=0;
				TempData.VehicalList.clear();
				int BatchCount=0;

				if(ProductQuantity.size()>=1)
				{

					Log.e("Hello", ProductQuantity.get(0).get("quantity"));
					// TODO Auto-generated method stub
					Log.e("Sized:", ""+ProductQuantity.size());
					String ProductName="";



					Log.e("ProductQuantity Array Before", ""+""+ProductQuantity.toString());  
					for(int i=0;i<ProductQuantity.size();i++)
					{


						String productId =ProductQuantity.get(i).get("product_id");
						double quantity = Double.parseDouble(ProductQuantity.get(i).get("quantity"));

						
						Log.e("ProductID", ProductQuantity.get(i).get("product_id"));
						Log.e("QUANTITY", " "+ProductQuantity.get(i).get("quantity"));
						Log.e("QUANTITY111", " "+ProductQuantity.get(i).get("quantity").length());
						Log.e("", "...................................................");


						Log.e("ProductQuantity Array", ""+""+ProductQuantity.toString());
						Log.e("ProductQuantity length for an index", ""+ProductQuantity.get(i).get("quantity").trim().length());
						Log.e("ProductQuantity Index", ""+""+""+i);
						
						
						Cursor cgetcat =db.rawQuery("select _id from so_stocks where product_id='"+productId+"'  order by quantity asc limit 0,1");
						
						if (cgetcat != null) {
							if (cgetcat.moveToFirst()) {
								do {
									
									 
									Id = cgetcat.getInt(0);
									
									String upateSoStock="UPDATE so_stocks SET quantity=quantity-'"+quantity+"' WHERE _id="+Id;
									Log.e("upateSoStock",upateSoStock);
							    	db.excQuery(upateSoStock);
									
								} while (cgetcat.moveToNext());
							}
						}
						
						/*if(ProductQuantity.get(i).get("quantity").trim().length()!=0)
						{
							

						}*/


					}

				}

				Log.e("Hhhhhhhhhhhhhhhhhh:",   TempData.VehicalList.toString());

				Set<String> hs = new HashSet<String>();
				hs.addAll(chxSelected);
				chxSelected.clear();
				chxSelected.addAll(hs);


				Log.e("Size1", ""+(chxSelected.size()));
				Log.e("Size2", ""+ProductQuantity.size());


				for(int i=0;i<chxSelected.size();i++)
					Log.e("chxSelected", ""+chxSelected.get(i));

				for(int i=0;i<TempData.VehicalList.size();i++)
					Log.e("VehicalList", ""+TempData.VehicalList.get(i));



				if(ProductQuantity.size()==(chxSelected.size()))
				{
					ProductQuantity.clear();
					itemListContent.clear();
					chxSelected.clear();
					Intent idn = new Intent(context, SO_AccountActivity.class);
					context.startActivity(idn);   
					((Activity) context).finish();
				}
				else
				{
					Toast.makeText((Activity) context, "Quantity not set for selected product!", 1000).show();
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

				Log.e("Length:", "......................"+s.length());
				if(s.length()<=0)
				{
					Log.e("b_product_quantity:", ".........."+getPreference(_product_id));
					savePreference(_product_id," ");
					Log.e("a_product_quantity:", "..........."+getPreference(_product_id));

					if(getIndex(_product_id)<0)
					{
						HashMap<String,String> map=new HashMap<String,String>();
						map.put("product_id", _product_id);
						map.put("quantity", getPreference(_product_id));
						ProductQuantity.add(map);
					}
					else
					{
						ProductQuantity.get(getIndex(_product_id)).put("quantity",  getPreference(_product_id));
					}

				}

				Log.e("Quantity_Length:", ""+s.length());

				if(s.length()>0)
				{


					if(isDouble(s.toString()))
					{
						

						Log.e("INDEX2", ""+getIndex(_product_id));

						Log.e("ProductID", _product_id);
						savePreference(_product_id, s.toString()); 
						Log.e("SEARCHING ID(IN ELSE)", ""+getIndex(_product_id));
						
						if(getIndex(_product_id)<0)
						{
							HashMap<String,String> map=new HashMap<String,String>();
							map.put("product_id", _product_id);
							map.put("quantity", getPreference(_product_id));
							ProductQuantity.add(map);
						}
						else
						{
							ProductQuantity.get(getIndex(_product_id)).put("quantity",  getPreference(_product_id));
						}

						
						/*Cursor c= db.rawQuery("SELECT quantity  FROM so_stocks WHERE  product_id = '"+_product_id+"' and so_id='"+SO_ID+"'");
						Log.e(".......COUNT:", ""+c.getCount());
						String Quantity =  s.toString().trim();
						double giventQty=Double.parseDouble(Quantity);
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
*/
/*
						if(giventQty>stockqty)
						{



							QuantityEd.setText(String.valueOf(stockqty));
							savePreference(_product_id, String.valueOf(stockqty));
							Log.e("INDEX1", ""+getIndex(_product_id));
							Log.e("ProductID", _product_id);
							Log.e("SEARCHING ID(IN IF)", ""+getIndex(_product_id));

							if(getIndex(_product_id)<0)
							{
								HashMap<String,String> map=new HashMap<String,String>();
								map.put("product_id", _product_id);
								map.put("quantity", getPreference(_product_id));
								ProductQuantity.add(map);
							}
							else
							{
								ProductQuantity.get(getIndex(_product_id)).put("quantity",  getPreference(_product_id));
							}


							Toast.makeText(context, "Your stock limit for this product is "+stockqty, 1000).show();

						}
						else
						{
							Log.e("INDEX2", ""+getIndex(_product_id));

							Log.e("ProductID", _product_id);
							savePreference(_product_id, Quantity); 
							Log.e("SEARCHING ID(IN ELSE)", ""+getIndex(_product_id));
							if(getIndex(_product_id)<0)
							{
								HashMap<String,String> map=new HashMap<String,String>();
								map.put("product_id", _product_id);
								map.put("quantity", getPreference(_product_id));
								ProductQuantity.add(map);
							}
							else
							{
								ProductQuantity.get(getIndex(_product_id)).put("quantity",  getPreference(_product_id));
							}

						}
*/
					}


					else
					{
						Toast.makeText(context, "Please enter correct number format!", 1000).show();
						QuantityEd.setText("");
					}
				}
			}
		});






		return view2;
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
		for(int i=0;i<ProductQuantity.size();i++)
		{
			HashMap<String,String> map=ProductQuantity.get(i);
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







}
