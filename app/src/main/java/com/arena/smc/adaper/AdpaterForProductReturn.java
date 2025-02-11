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
import com.arena.smc.sales.Doctor_Visit_Add;
import com.arena.smc.sales.LoginActivity;
import com.arena.smc.sales.NCP_ProductReturnDetailsActivity;
import com.arena.smc.sales.R;
import com.arena.smc.sales.SO_AddVehicleStoctDetailsActivity;
import com.arena.smc.sales.SO_ProductReturnDetailsActivity;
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
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RatingBar;
import android.widget.SimpleCursorAdapter;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.CompoundButton.OnCheckedChangeListener;

public class AdpaterForProductReturn extends BaseAdapter {

	// Declare Variables
	Context context;
	String SO_ID;

	ArrayList<HashMap<String, String>> itemListContent = new ArrayList<HashMap<String, String>>();
	public static  ArrayList<String> chxSelected=new ArrayList<String>();
	

	
	String from;
	String outletID;
	String marketID;
	
	public AdpaterForProductReturn(String path,Context context,ArrayList<HashMap<String, String>> arraylistContent,String marketID,String outletID) {
		this.context = context;
		itemListContent = arraylistContent;
		this.outletID=outletID;
	    this.marketID=marketID;
		this.from=path;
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
	
		
		View view2 = LayoutInflater.from(parent.getContext()).inflate(R.layout.product_return_rows, null);
		TextView txtProductName = (TextView)view2.findViewById(R.id.txtProductName);
		final CheckBox chbox=(CheckBox)view2.findViewById(R.id.chPrChk);
		final Button btnNext=(Button)((Activity) context).findViewById(R.id.btnNext);
		final Spinner spOutlet=(Spinner)((Activity) context).findViewById(R.id.spOutlet);

		
		Log.e("2nd Time back:", "..................."+TempData.SelectedProductList.toString());
		

		HashMap<String, String> mapContent = new HashMap<String, String>();
		mapContent = itemListContent.get(position);
		txtProductName.setText( mapContent.get("product_name"));
		
		
		final String ProdcutID= mapContent.get("product_id");
		final String ProductName= mapContent.get("product_name");
		final String Batch= mapContent.get("batch_no");
		final String ExpireDate= mapContent.get("expire_date");
		final String product_category_id= mapContent.get("product_category_id");
		final String unit= mapContent.get("unit");
		final String inventory_status_id= mapContent.get("inventory_status_id");

		
		if(chxSelected.contains(""+position)&&!getPreference(ProdcutID).equalsIgnoreCase(""))
			chbox.setChecked(true);
		
		
	   // QuantityEd.setText(getPreference(_product_id));

	chbox.setOnCheckedChangeListener(new OnCheckedChangeListener() {
		@Override
		public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
			// TODO Auto-generated method stub
			if(isChecked)
			{
				chbox.setFocusable(true);
				chxSelected.add(""+position);
				savePreference(ProdcutID, ProdcutID);
				HashMap<String,String> map=new HashMap<String,String>();
				map.put("product_id", ProdcutID);
				map.put("product_name", ProductName);
				map.put("batch_no", Batch);
				map.put("expire_date", ExpireDate);
				map.put("quanity", "");
				map.put("product_category_id", product_category_id);
				map.put("unit", unit);
				map.put("inventory_status_id", inventory_status_id);
				TempData.SelectedProductList.add(map);
				
				Log.e("ONCheck:", TempData.SelectedProductList.toString());
			}
			else
			{
				chxSelected.remove(""+position);
				savePreference("ProdcutID", "");
                if(getIndex(ProdcutID)>=0)
                	TempData.SelectedProductList.remove(getIndex(ProdcutID));
			}
	
		
		}
	});
	
	btnNext.setOnClickListener(new View.OnClickListener() {
		
		@Override
		public void onClick(View v) {
			// TODO Auto-generated method stub
			
			
			Log.e("SELECTE PRODCUT DETAILS:", TempData.SelectedProductList.toString());
			
			    TempData.RerurnProductDetails=TempData.SelectedProductList;
			
			
			
	   if(TempData.RerurnProductDetails.size()>=1)
	   {
			if(from.equalsIgnoreCase("NCP"))
			{
				
				Log.e("outletID","..........."+ outletID);
				
				
				if(spOutlet.getSelectedItemPosition()>=1)
				{
				// TempData.MarketID=marketID;
				context.startActivity(new Intent(context,NCP_ProductReturnDetailsActivity.class));
				((Activity) context).finish();
				}
				else
				{
					Toast.makeText(context, "Select outlet!", 1000).show();
				}
			}
			if(from.equalsIgnoreCase("MEMO"))
			{
				TempData.OutletID=getPreference("OutletID");
				context.startActivity(new Intent(context,NCP_ProductReturnDetailsActivity.class));
				((Activity) context).finish();
			}

			
			
			if(from.equalsIgnoreCase("GENERAL"))
			{
			context.startActivity(new Intent(context,SO_ProductReturnDetailsActivity.class));
			((Activity) context).finish();
			}
		}
		
		else
		{
			Toast.makeText(context, "Select product first!", 1000).show();
		}
	}
	});
		
		return view2;
	}



	int getIndex(String value){
		  int pos = -1;
		  for(int i=0;i<TempData.SelectedProductList.size();i++)
		  {
			  HashMap<String,String> map=TempData.SelectedProductList.get(i);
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
