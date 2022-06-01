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
import com.arena.smc.sales.ProductReturnNCPDetailsActivity;
import com.arena.smc.sales.R;
import com.arena.smc.sales.SO_AddVehicleStoctDetailsActivity;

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

public class ProductReturnNCPDeatilsAdapter extends BaseAdapter {

	// Declare Variables
	Context context;
	public static SQLiteDatabase myDB;
	String SO_ID;
	String OutletID;
	
	ArrayList<HashMap<String, String>> itemListContent = new ArrayList<HashMap<String, String>>();


	

	
//	HomeProjectListAdapter featuredProjectsListAdapter;
 

	

	public ProductReturnNCPDeatilsAdapter(Context context,ArrayList<HashMap<String, String>> arraylistContent, String _SO_ID, String _OutletID) {
		this.context = context;
		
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
		View view2 = LayoutInflater.from(parent.getContext()).inflate(R.layout.so_market_return_details_row, null);
		
		TextView NameTv = (TextView)view2.findViewById(R.id.ProductNametxt);
		final EditText QuantityEd = (EditText)view2.findViewById(R.id.QuantityEdTxt);
		final EditText BatchNoEd = (EditText)view2.findViewById(R.id.BatchNoEdTxt);
		ImageView ActionBtn = (ImageView)view2.findViewById(R.id.ActionBtn);
		

	   
		HashMap<String, String> mapContent = new HashMap<String, String>();
		
		mapContent = itemListContent.get(position);
		
		
		final String product_name= mapContent.get("product_name");
	    final String Quantity= mapContent.get("quantity");
	    final String Qroduct_Batch_No= mapContent.get("product_batch_no");
		final String product_id= mapContent.get("product_id");
		final String remarks= mapContent.get("remarks");
				
		NameTv.setText(product_name);
		QuantityEd.setText(Quantity);
		BatchNoEd.setText(Qroduct_Batch_No);

		ActionBtn.setOnClickListener(new OnClickListener() {
			
			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub
				
//				LoginActivity.myDB.execSQL("DELETE FROM product_market_table where product_id="+"'"+product_id+"'"+" and outlet_id="+"'"+OutletID+"'");
				LoginActivity.myDB.execSQL("DELETE FROM product_market_table where product_id="+"'"+product_id+"'");
				Toast.makeText(context, product_name+" has deleted successfully", Toast.LENGTH_LONG).show();
				
				Intent idn = new Intent(context, ProductReturnNCPDetailsActivity.class);
				context.startActivity(idn);
				((Activity)context).finish();
			
				
			}
		});
	  
		QuantityEd.addTextChangedListener(new TextWatcher() {

	          public void afterTextChanged(Editable s) {

	            // you can call or do what you want with your EditText here
	           
//	        		QuantityEd.setText(Quantity);
	        	  
	        		
	          }

	          public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

	          public void onTextChanged(CharSequence s, int start, int before, int count) {
	        	  
	        	  String Quantity = s.toString();
	        	  Log.e("EEEEEEEEEEEEEEEE", "EEEEEEEEEEEEEEEEEEEEEEEEE"+ s.toString());
	        	  
//	        	  LoginActivity.myDB.execSQL("UPDATE product_market_table SET product_quantity = "+"'"+Quantity+"'"+" WHERE product_id = "+"'"+product_id+"'"+" and outlet_id="+"'"+OutletID+"'");
	        	  LoginActivity.myDB.execSQL("UPDATE product_market_table SET product_quantity = "+"'"+Quantity+"'"+" WHERE product_id = "+"'"+product_id+"'");
	        	  
	          }
	       });
		
		
	BatchNoEd.addTextChangedListener(new TextWatcher() {
			
			public void afterTextChanged(Editable s) {
				
				// you can call or do what you want with your EditText here
				
//	        		QuantityEd.setText(Quantity);
				
				
			}
			
			public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
			
			public void onTextChanged(CharSequence s, int start, int before, int count) {
				
				String BatchNo = s.toString();
				Log.e("EEEEEEEEEEEEEEEE", "EEEEEEEEEEEEEEEEEEEEEEEEE"+ s.toString());
				
//				LoginActivity.myDB.execSQL("UPDATE product_market_table SET product_batch_no = "+"'"+BatchNo+"'"+" WHERE product_id = "+"'"+product_id+"'"+" and outlet_id="+"'"+OutletID+"'");
				LoginActivity.myDB.execSQL("UPDATE product_market_table SET product_batch_no = "+"'"+BatchNo+"'"+" WHERE product_id = "+"'"+product_id+"'");
				
			}
		});
		
		
		return view2;
		
		
	}


	
	

	

}
