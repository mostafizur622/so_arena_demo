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
import com.arena.smc.sales.LoginActivity;
import com.arena.smc.sales.R;
import com.arena.smc.sales.SO_AddVehicleStoctDetailsActivity;
import com.arena.smc.sales.SO_ClaimListEditActivity;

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

public class AdapterForClaimListEditDetails extends BaseAdapter {

	// Declare Variables
	Context context;
	String SO_ID;
	
	DatabaseHandler db;


	ArrayList<String> ClaimID=new ArrayList<String>();
	ArrayList<String> ClaimName=new ArrayList<String>();
	String _ClaimType;
	Integer _ClaimTypeID;
	String ProductId="";
   
	ArrayList<HashMap<String, String>> itemListContent = new ArrayList<HashMap<String, String>>();
	ArrayList<HashMap<String, String>>  itemClaims = new ArrayList<HashMap<String, String>>();
	
	public AdapterForClaimListEditDetails(Context context,ArrayList<HashMap<String, String>> arraylistContent) {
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
	
		
		View view2 = LayoutInflater.from(parent.getContext()).inflate(R.layout.so_claim_list_edit_details_row, null);
		final TextView ProductNametxt = (TextView)view2.findViewById(R.id.ProductNametxt);
		final EditText Quantitytxt = (EditText)view2.findViewById(R.id.QuantityEd);
		final Spinner SpClaimType = (Spinner)view2.findViewById(R.id.SpClaimType);
		
	
		
		
		HashMap<String, String> mapContent = new HashMap<String, String>();
		mapContent = itemListContent.get(position);
		ProductNametxt.setText( mapContent.get("product_name"));
		Quantitytxt.setText(mapContent.get("product_quantity"));
//		ClaimTypetxt.setText( mapContent.get("claim_type"));
		
		ProductId = mapContent.get("product_id");
		
		Log.e("-----------------------", "----------------claim_type----------------"+mapContent.get("claim_type"));
		
//		SpClaimType.setSelection(position);
		
		ClaimID.clear();
		ClaimName.clear();		
		Cursor c = db.rawQuery("SELECT * FROM claim_type");
		Log.e("LocationTableRow:", "........"+c.getCount());
		if (c != null) {
			if (c.moveToFirst()) {
				do {

					String Claim_ID = c.getString(c.getColumnIndex("claim_id"));
					String Claim_Name = c.getString(c.getColumnIndex("claim_name"));

					ClaimID.add(Claim_ID);
					ClaimName.add(Claim_Name);

				} while (c.moveToNext());
			}

			ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(context,R.layout.spinner_text, ClaimName);
			dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
			SpClaimType.setAdapter(dataAdapter);
		}

		if(mapContent.get("claim_type").equals("Short"))
			SpClaimType.setSelection(0);
		else
			SpClaimType.setSelection(1);
			
		
		SpClaimType.setOnItemSelectedListener(new OnItemSelectedListener() {

			@Override
			public void onItemSelected(AdapterView<?> arg0, View arg1,
					int arg2, long arg3) {
				// TODO Auto-generated method stub

				_ClaimTypeID = SpClaimType.getSelectedItemPosition();
				
				savePreference12(ProductId, ""+_ClaimTypeID); 
				
				
				
				
					/*HashMap<String,String> map=new HashMap<String,String>();
					map.put("product_id", ProductId);
					map.put("claim_id", getPreference12(ProductId));
					itemClaims.add(map);*/
					
					itemListContent.get(position).put("claim_id",  getPreference12(ProductId));
				
					Log.e("++++++++++++++", "+++++claim_id++++++"+itemListContent.get(position).put("claim_id",  getPreference12(ProductId)));
			}

			@Override
			public void onNothingSelected(AdapterView<?> arg0) {
				// TODO Auto-generated method stub

				
				
			}
		});
		
		Quantitytxt.addTextChangedListener(new TextWatcher() {

			@Override
			public void afterTextChanged(Editable s) {
				// TODO Auto-generated method stub
				
				/*for(int i =0;i<itemClaims.size();i++)
				{
					itemClaims.get(i).put("qunatity", Quantitytxt.getText().toString());
					
				}*/
				
				itemListContent.get(position).put("product_quantity",  s.toString());
				Log.e("++++++++++++++", "+++++qunatity++++++"+itemListContent.get(position).put("quantity_ext",  s.toString()));
				
				/*HashMap<String,String> map=new HashMap<String,String>();
				map.put("product_id", ProductId);
				map.put("quantity", Quantitytxt.getText().toString());
				itemClaims.add(map);*/
				
			}

			@Override
			public void beforeTextChanged(CharSequence arg0, int arg1,
					int arg2, int arg3) {
				// TODO Auto-generated method stub
				
			}

			@Override
			public void onTextChanged(CharSequence arg0, int arg1, int arg2,
					int arg3) {
				// TODO Auto-generated method stub
				
			}
			
		});
		
		
//		Button SaveButton = (Button)((Activity) context).findViewById(R.id.edit_button);
		Button EditBtn = (Button)((Activity) context).findViewById(R.id.edit_button);

		EditBtn.setOnClickListener(new OnClickListener() {
			
			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub
				
				
				for(int i=0; i<itemListContent.size();i++)
				{
					HashMap<String, String> Map = new HashMap<String, String>();
					Map = itemListContent.get(i);
					
					Log.e("------------", "------ProductId----------"+Map.get("product_id"));
					Log.e("------------", "------quantity_ext----------"+Map.get("product_quantity"));
					Log.e("------------", "------_ClaimTypeID----------"+Map.get("claim_type"));
					
					
					
					

					 String query="UPDATE claims SET quantity = '"+Map.get("product_quantity")+"', claim_type = '"+Map.get("claim_id")+"'  WHERE product_id = '"+Map.get("product_id")+"'";
				      db.excQuery(query);
				      
//				      Toast.makeText((Activity) context, "Updated Successfully", 1000).show();
				      
				      Intent idn = new Intent(context, SO_ClaimListEditActivity.class);
						context.startActivity(idn);   
						((Activity) context).finish();
				      
				}
				
				itemClaims.clear();
				
				
			}
		});

		return view2;
	}

		
	/*private void ClaimParse()
	{
		ClaimID.clear();
		ClaimName.clear();
		
		
		Cursor c = db.rawQuery("SELECT * FROM claim_type");
		Log.e("LocationTableRow:", "........"+c.getCount());
		if (c != null) {
			if (c.moveToFirst()) {
				do {

					String Claim_ID = c.getString(c.getColumnIndex("claim_id"));
					String Claim_Name = c.getString(c.getColumnIndex("claim_name"));

					ClaimID.add(Claim_ID);
					ClaimName.add(Claim_Name);

				} while (c.moveToNext());
			}

			ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(context,R.layout.spinner_text, ClaimName);
			dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
			SpClaimType.setAdapter(dataAdapter);
		}

	}*/
   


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
