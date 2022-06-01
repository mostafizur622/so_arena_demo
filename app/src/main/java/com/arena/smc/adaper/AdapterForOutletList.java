package com.arena.smc.adaper;

import java.text.DateFormat;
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

import com.arena.smc.sales.CollectedListActivity;
import com.arena.smc.sales.DatabaseHandler;
import com.arena.smc.sales.Doctor_Visit_Add;
import com.arena.smc.sales.EditMarketActivity;
import com.arena.smc.sales.EditOutletActivity;
import com.arena.smc.sales.LoginActivity;
import com.arena.smc.sales.OutletListActivity;
import com.arena.smc.sales.OutletViewActivity;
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
import android.widget.SimpleCursorAdapter;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

public class AdapterForOutletList extends BaseAdapter {

	// Declare Variables
	Activity context;
	String SO_ID;
	DatabaseHandler db;
	ArrayList<HashMap<String, String>> itemListContent = new ArrayList<HashMap<String, String>>();
	public AdapterForOutletList(Activity context,ArrayList<HashMap<String, String>> arraylistContent) {
		this.context = context;
		itemListContent = arraylistContent;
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

		db=new DatabaseHandler(context);
		View view2 = LayoutInflater.from(parent.getContext()).inflate(R.layout.market_list_row, null);
		TextView txtName = (TextView)view2.findViewById(R.id.txtName);
		Button btnEdit=(Button)view2.findViewById(R.id.btnEdit); 
		Button btnView=(Button)view2.findViewById(R.id.btnView); 
		Button btnDelete=(Button)view2.findViewById(R.id.btnDelete);

		btnView.setVisibility(View.VISIBLE);
		btnDelete.setVisibility(View.VISIBLE);

		HashMap<String, String> mapContent = new HashMap<String, String>();
		mapContent = itemListContent.get(position);
		txtName.setText( mapContent.get("outlet_name"));

	/*	if(!mapContent.get("outlet_id").startsWith("O"))
			btnEdit.setVisibility(View.GONE);*/
		

		
		btnView.setOnClickListener(new OnClickListener() {
			
			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub
				
				TempData.editOutletID=itemListContent.get(position).get("outlet_id");
				Intent in=new Intent(context,OutletViewActivity.class);
				context.startActivity(in);
				((Activity) context).finish();

			}
		});
		
		btnEdit.setOnClickListener(new OnClickListener() {
			
			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub
				
				TempData.editOutletID=itemListContent.get(position).get("outlet_id");
				Intent in=new Intent(context,EditOutletActivity.class);
				context.startActivity(in);
				((Activity) context).finish();
				
			}
		});


		DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
		Date date = new Date();
		String CurrentDate = ""+dateFormat.format(date);



		Log.e("----","---After current days--"+CurrentDate);
		Log.e("----","---After 15days--"+getPreference("OutletAfter15DaysDelete"));

		if(CurrentDate.compareTo(getPreference("OutletAfter15DaysDelete"))>0){
			btnDelete.setVisibility(View.GONE);
		}

		btnDelete.setOnClickListener(new OnClickListener() {
			@Override
			public void onClick(View view) {



				AlertDialog.Builder builder1 = new AlertDialog.Builder(context);
				builder1.setMessage("Do you want delete this outlet?");
				builder1.setCancelable(true);

				builder1.setPositiveButton(
						"Yes",
						new DialogInterface.OnClickListener() {
							public void onClick(DialogInterface dialog, int id) {

								Cursor c =db.rawQuery("SELECT * FROM memos where outlet_id='"+itemListContent.get(position).get("outlet_id")+"'");

								Log.e("-----------------------", "SELECT * FROM memos where outlet_id='"+itemListContent.get(position).get("outlet_id")+"'");

								Log.e("----","--c.getCount()--"+c.getCount());
								if(c.getCount()==0)
								{
									String OUTLET = itemListContent.get(position).get("outlet_id");
									String Sub_Outlet = OUTLET.substring(0,1);
									Log.e("--------","++Sub_Outlet+++"+Sub_Outlet);
									if(Sub_Outlet.equalsIgnoreCase("O"))
									{
										db.deleteOulet("outlets",itemListContent.get(position).get("outlet_id"));

										Intent idn = new Intent(context, OutletListActivity.class);
										context.startActivity(idn);
										((Activity) context).finish();
									}
									else
									{
										db.deleteOulet("outlets",itemListContent.get(position).get("outlet_id"));

										HashMap<String,String> map=new HashMap<String,String>();
										map.put("outlet_id", itemListContent.get(position).get("outlet_id"));
										map.put("isPushed", "0");
										db.InsertTable(map,"outlet_delete");

										Intent idn = new Intent(context, OutletListActivity.class);
										context.startActivity(idn);
										((Activity) context).finish();
									}

								}
								else
								{
									Toast.makeText(context,"Outlet can't be deleted as this outlet has memo",Toast.LENGTH_LONG).show();
								}
							}
						});

				builder1.setNegativeButton(
						"No",
						new DialogInterface.OnClickListener() {
							public void onClick(DialogInterface dialog, int id) {
								dialog.cancel();
							}
						});

				AlertDialog alert11 = builder1.create();
				alert11.show();
			}
		});

		return view2;
	}



	public String getPreference(String key)
	{
		String value="";
		SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
		value = prefs.getString(key, "NO PREFERENCE");

		return value;

	}




}
