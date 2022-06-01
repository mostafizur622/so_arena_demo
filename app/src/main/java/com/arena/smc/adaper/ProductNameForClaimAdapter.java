package com.arena.smc.adaper;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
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
import com.arena.smc.sales.SO_AddVehicleStoctActivity;
import com.arena.smc.sales.SO_AddVehicleStoctDetailsActivity;
import com.arena.smc.sales.SO_ClaimListActivity;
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
import android.widget.AdapterView.OnItemSelectedListener;
import android.widget.CompoundButton.OnCheckedChangeListener;
import android.widget.AdapterView;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RatingBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

public class ProductNameForClaimAdapter extends BaseAdapter {

	// Declare Variables
	Context context;
	String SO_ID, ActivityName, CurrentDate;
	DatabaseHandler db;

	//	Spinner SpClaimType;
	ArrayList<HashMap<String, String>> itemListContent = new ArrayList<HashMap<String, String>>();
	Button NextButton;

	public static  ArrayList<HashMap<String, String>> ProductQuantity = new ArrayList<HashMap<String, String>>();
	public static  ArrayList<HashMap<String, String>> Claims = new ArrayList<HashMap<String, String>>();

	public static  ArrayList<String> chxSelected=new ArrayList<String>();


	ArrayList<String> ClaimID=new ArrayList<String>();
	ArrayList<String> ClaimName=new ArrayList<String>();
	String _ClaimType;
	Integer _ClaimTypeID;
	String CLAIM="";

	//	HomeProjectListAdapter featuredProjectsListAdapter;

	String nextStratus="";
	int BatchCount=0;
	double diffeciency=0;
	


	public ProductNameForClaimAdapter(Context context,ArrayList<HashMap<String, String>> arraylistContent, String _SO_ID, String _ActivityName, String _CurrentDate) {
		this.context = context;

		itemListContent = arraylistContent;
		SO_ID = _SO_ID;
		ActivityName = _ActivityName;
		CurrentDate = _CurrentDate;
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
		TextView productName = (TextView)view2.findViewById(R.id.prodcutName);
		final EditText QuantityEd = (EditText)view2.findViewById(R.id.QuantityEdTxtforProduct);
		final CheckBox chbox = (CheckBox)view2.findViewById(R.id.checkBox1);
		final Spinner SpClaimType = (Spinner)view2.findViewById(R.id.SpClaimType);
		
		SetClaimType(SpClaimType);
		
		

		HashMap<String, String> mapContent = new HashMap<String, String>();
		mapContent = itemListContent.get(position);

		final String product_name= mapContent.get("product_name");
		final String boolean100= mapContent.get("boolean12");
		final String _product_id= mapContent.get("product_id");
		final String product_category_id= mapContent.get("product_category_id");
		final String deficiency= mapContent.get("deficiency");
		final String claimType= mapContent.get("claim_type");

		/*final String batch_no= mapContent.get("batch_no");
		final String expire_date= mapContent.get("expire_date");

		Log.e("batch_no", batch_no);
		Log.e("expire_date", expire_date);*/

		
		Log.e("claimType", claimType);
		Log.e("check list:", itemListContent.toString());
		
		if(claimType.equalsIgnoreCase("1"))
			SpClaimType.setSelection(1);

		productName.setText(product_name);
	
		
		
		if(!deficiency.equalsIgnoreCase("")&&!deficiency.equalsIgnoreCase("0"))
		{
			chbox.setChecked(true);
			QuantityEd.setVisibility(View.VISIBLE);
			SpClaimType.setVisibility(View.VISIBLE);
			QuantityEd.setFocusableInTouchMode(true);
			QuantityEd.requestFocus();

		   
			double defiCheck=Double.parseDouble(deficiency);
		    if(defiCheck>0)
		    {
		    	QuantityEd.setText(""+defiCheck);
		    }
		    if(defiCheck<0)
		    {
		    	QuantityEd.setText(""+defiCheck*-1);
		    }
		}
		
		
		
		
		chbox.setOnCheckedChangeListener(new OnCheckedChangeListener() {
			
			@Override
			public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
				// TODO Auto-generated method stub
				if(isChecked)
				{
					AppManager.setOpenKeyBoard(context);
					QuantityEd.setVisibility(View.VISIBLE);
					SpClaimType.setVisibility(View.VISIBLE);
					QuantityEd.setFocusableInTouchMode(true);
					QuantityEd.requestFocus();

					
					itemListContent.get(position).put("selection", "true");

					
				}
				else
				{
					AppManager.setCloseKeyBoard(context, QuantityEd);
					QuantityEd.setVisibility(View.INVISIBLE);
					SpClaimType.setVisibility(View.INVISIBLE);
					itemListContent.get(position).put("selection", "false");

				}
			}
		});
		
		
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
				if(s.toString().length()>0)
				{
					itemListContent.get(position).put("deficiency", s.toString());
				}
			}
		});
		
		
		SpClaimType.setOnItemSelectedListener(new OnItemSelectedListener() {

			@Override
			public void onItemSelected(AdapterView<?> arg0, View arg1,
					int arg2, long arg3) {
				// TODO Auto-generated method stub
				itemListContent.get(position).put("claim_type", ""+arg2);

			}

			@Override
			public void onNothingSelected(AdapterView<?> arg0) {
				// TODO Auto-generated method stub
				
			}
		});
		
		
		NextButton = (Button)((Activity) context).findViewById(R.id.NextButton);
		NextButton.setOnClickListener(new OnClickListener() {
			
			@Override
			public void onClick(View v) {
				NextButton.setEnabled(false);
				
				Log.e("SELECTED LIST", itemListContent.toString());
				DateFormat dateFormat = new SimpleDateFormat("HHmmss");
				Date date = new Date();
				
				String ID_Claim = "CL"+SO_ID+dateFormat.format(date);
				String Challan=getPreference("ChallanNO12");
				if(ActivityName.equalsIgnoreCase("ClaimEdit"))
				{
					ID_Claim=TempData.claimID;
					Challan=TempData.ChallanNo;
					db.delete_table_with_id("claims", "claim_id", TempData.claimID);
				}

                for(int i=0;i<itemListContent.size();i++)
                {
                	Log.e("Boolean:", itemListContent.get(i).get("selection"));
					Log.e("expire_date:", itemListContent.get(i).get("expire_date"));
					Log.e("batch_no:", itemListContent.get(i).get("batch_no"));

					String expire_date = itemListContent.get(i).get("expire_date");
					String batch_no= itemListContent.get(i).get("batch_no");

                if(itemListContent.get(i).get("selection").equalsIgnoreCase("true"))
                {
                 if(!itemListContent.get(i).get("deficiency").equalsIgnoreCase(""))
                 {
                	 
                	 
				HashMap<String,String> map1= new HashMap<String,String>();
				double dificiency=Double.parseDouble(itemListContent.get(i).get("deficiency"));
				if(dificiency<0)
					dificiency=dificiency*-1;
				
				if(dificiency>0)
				{
					map1.put("challan_no", Challan);
					map1.put("claim_id", ID_Claim);
					map1.put("claim_date",CurrentDate);
					map1.put("claim_by", SO_ID);
					map1.put("ispushed", "0");
					map1.put("status", "Applied");
					Log.e("Insert Into Claim:", map1.toString());
					db.InsertTable(map1, "claims");


					map1.put("claim_id", ID_Claim);
					map1.put("claim_type", itemListContent.get(i).get("claim_type"));
					map1.put("product_id",itemListContent.get(i).get("product_id"));
					map1.put("quantity", ""+dificiency);
					map1.put("expire_date", ""+expire_date);
					map1.put("batch_no", ""+batch_no);

					Log.e("Insert Into Claim:", map1.toString());
					db.InsertTable(map1, "claim_datails");

				}
				   }
                }
                }
                context.startActivity(new Intent(context,SO_ClaimListActivity.class));
                ((Activity) context).finish();
			}
		});
		
		
		
		
		return view2;
	
	}
	

	

	
	
	
	
	
	
	
	
	
	
	public void SetClaimType(Spinner SpClaimType)
	{
		ClaimID.clear();
		ClaimName.clear();
		Cursor c = db.rawQuery("SELECT * FROM claim_type");
		Log.e("claim_type_TableRow:", "........"+c.getCount());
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
	}
	public String getPreference(String key)
	{
		String value="";
		SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
		value = prefs.getString(key, "");

		return value;

	}  

}
