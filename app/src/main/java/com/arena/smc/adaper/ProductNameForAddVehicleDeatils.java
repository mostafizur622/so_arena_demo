package com.arena.smc.adaper;

import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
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
import com.arena.smc.sales.LoginActivity;
import com.arena.smc.sales.OutletAccountActivity;
import com.arena.smc.sales.R;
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
import android.widget.AdapterView;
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
import android.widget.AdapterView.OnItemSelectedListener;

public class ProductNameForAddVehicleDeatils extends BaseAdapter {

	// Declare Variables
	Context context;
	public static SQLiteDatabase myDB;
	String SO_ID;

	ArrayList<HashMap<String, String>> itemListContent = new ArrayList<HashMap<String, String>>();

	ArrayList<String> BatchNo=new ArrayList<String>();
	//	ArrayList<String> ThanaName=new ArrayList<String>();
	String _BatchNo;


	ArrayList<String> ExpireDate=new ArrayList<String>();
	ArrayList<String> FullExpireDate=new ArrayList<String>();
	//	ArrayList<String> MarketName=new ArrayList<String>();
	String _ExpireDate,_FullExpireDate;

	TextView txtBatchNo,txtexpireDate;
	
	EditText QuantityEdTxt;

	
	DatabaseHandler db;

	//	HomeProjectListAdapter featuredProjectsListAdapter;




	public ProductNameForAddVehicleDeatils(Context context,ArrayList<HashMap<String, String>> arraylistContent, String _SO_ID) {
		this.context = context;

		itemListContent = arraylistContent;
		SO_ID = _SO_ID;

		db=new DatabaseHandler(context);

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
		View view2 = LayoutInflater.from(parent.getContext()).inflate(R.layout.so_add_vehicle_stock_details_row, null);

		TextView NameTv = (TextView)view2.findViewById(R.id.ProductNametxt);
		 final EditText QuantityEd = (EditText)view2.findViewById(R.id.QuantityEdTxt);
		ImageView ActionBtn = (ImageView)view2.findViewById(R.id.ActionBtn);

		txtBatchNo = (TextView)view2.findViewById(R.id.txtBatchNo);
		txtexpireDate = (TextView)view2.findViewById(R.id.txtexpireDate);



		HashMap<String, String> mapContent = new HashMap<String, String>();

		mapContent = itemListContent.get(position);


		final String product_name= mapContent.get("product_name");
		final String Quantity= mapContent.get("quantity");
		final String product_id= mapContent.get("product_id");
		final String batch= mapContent.get("batch_no");

		NameTv.setText(product_name);
		
	
		QuantityEd.setText(Quantity);
		
		
		
	Log.e("ExDate",mapContent.get("expire_date"));
	Log.e("BatchNo",mapContent.get("batch_no"));
		
		/*if(!mapContent.get("expire_date").equalsIgnoreCase("null"))
		{
		txtBatchNo.setText(mapContent.get("batch_no"));
		String date1=mapContent.get("expire_date").substring(2, 7);
		String date=date1.substring(3,5)+"-"+date1.substring(0,2);
		txtexpireDate.setText(date);
		}
		
		else
		{
			txtBatchNo.setText("");
			txtexpireDate.setText("");
		}*/
     

		
		String expire_date="";
		String ExpDate=mapContent.get("expire_date");
		if(!ExpDate.equalsIgnoreCase("null"))
		{
			
			txtBatchNo.setText(mapContent.get("batch_no"));
			String ExpireDate = DateFormatedConverter(ExpDate);
			
//			String string = mapContent.get("expire_date");
			String[] parts = ExpireDate.split("-");
			
			String day = parts[0];
			String month = parts[1];
			String year = parts[2]; // 004
			
			
			expire_date = month+"-"+year.substring(2, 4);
			txtexpireDate.setText(expire_date);
		}
		else
		{
			txtBatchNo.setText("");
			txtexpireDate.setText("");
		}

		ActionBtn.setOnClickListener(new OnClickListener() {

			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub
				savePreference(product_id, "");
				itemListContent.remove(position);
				notifyDataSetChanged();

			}
		});

		QuantityEd.addTextChangedListener(new TextWatcher() {

			public void afterTextChanged(Editable s) {

		
				Log.e("TYPE STRING:", s.toString());
				
			if(s.toString().length()>0)
			{
				
				if(isDouble(s.toString()))
				{
					
					if(s.toString().charAt(s.toString().length()-1)!='.')
					{
					Log.e("TYPE STRING IN LOOP:", s.toString());

					 Cursor c= db.rawQuery("SELECT quantity  FROM so_stocks WHERE  product_id = '"+product_id+"' AND so_id='"+SO_ID+"' AND batch_no='"+batch+"'");
			         Log.e(".......COUNT:", ""+c.getCount());
			         Log.e(".......QUERY:", ""+"SELECT quantity  FROM so_stocks WHERE  product_id = '"+product_id+"' AND so_id='"+SO_ID+"' AND batch_no='"+batch+"'");
			         String Quantity =  s.toString();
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
			         

				
			         
                HashMap<String,String> map=TempData.VehicalList.get(position);
                map.put("outlet_id", map.get("outlet_id"));
                map.put("so_id", map.get("so_id"));
                map.put("product_id", map.get("product_id"));
                map.put("product_name", map.get("product_name"));
                map.put("products_code", map.get("products_code"));
                map.put("project_type_id", map.get("project_type_id"));
                map.put("stock_amount", map.get("stock_amount"));
                map.put("unit", map.get("unit"));
                map.put("stock_date", map.get("stock_date"));
                map.put("batch_no", map.get("batch_no"));
                map.put("expire_date", map.get("expire_date"));
                map.put("current_inventory_id", map.get("current_inventory_id"));
                map.put("current_inventory_id", map.get("current_inventory_id"));
                map.put("product_category_id", map.get("product_category_id"));

                
              
                if(giventQty>stockqty)
                {
                map.put("quantity",  ""+stockqty);
                Toast.makeText(context, "Stoct limit of this product "+stockqty, 1000).show();
                savePreference(map.get("product_id"),""+stockqty);
                }
                else
                {
                map.put("quantity",  ""+giventQty);
                savePreference(map.get("product_id"),""+giventQty);
                }
       	
				
				itemListContent.set(position, map);
				notifyDataSetChanged();//refresh whole screen
				}
				}
			 
			else
			{
				Toast.makeText(context, "Please enter correct number format!", 1000).show();
				QuantityEd.setText("");
			}

		 
				}
			}

			public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

			public void onTextChanged(CharSequence s, int start, int before, int count) {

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


	public ArrayList<HashMap<String, String>> getArrayList() {
		// TODO Auto-generated method stub
		TempData.VehicalList=itemListContent;
		return itemListContent;
		
		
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


	public String DateFormatedYearFirst(String oldDateString)
	{
		final String OLD_FORMAT = "yyyy-mm-dd";
		final String NEW_FORMAT = "dd-MMM-yyyy";
		Date d = null;

		// August 12, 2010
//		String oldDateString = "12/08/2010";
		String newDateString;

		SimpleDateFormat sdf = new SimpleDateFormat(OLD_FORMAT);
	
		try {
			d = sdf.parse(oldDateString);
		} catch (ParseException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		sdf.applyPattern(NEW_FORMAT);
		newDateString = sdf.format(d);
		
		return newDateString;
		
	}  
	
	
	public String DateFormatedConverter(String oldDateString)
	{
		DateFormat originalFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH);
		DateFormat targetFormat = new SimpleDateFormat("dd-MMM-yyyy");
		Date date;
		String formattedDate="";
		try {
			date = originalFormat.parse(oldDateString);
			 formattedDate = targetFormat.format(date); 
		} catch (ParseException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return formattedDate;
		
	} 
}
