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

import com.arena.smc.sales.DatabaseHandler;
import com.arena.smc.sales.LoginActivity;
import com.arena.smc.sales.OutletAccountActivity;
import com.arena.smc.sales.R;
import com.arena.smc.sales.SO_AccountActivity;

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

public class BonusPartyAffiliationAdaper extends BaseAdapter {

	// Declare Variables
	Context context;
	public static SQLiteDatabase myDB;
	String SO_ID;
	String OutletID;
	String Activityname;
	
	ArrayList<HashMap<String, String>> itemListContent = new ArrayList<HashMap<String, String>>();

	DatabaseHandler db;

	

	
//	HomeProjectListAdapter featuredProjectsListAdapter;
 

	public BonusPartyAffiliationAdaper(Context context,ArrayList<HashMap<String, String>> arraylistContent, String _SO_ID, String _OutletID,String activityname) {
		this.context = context;
		
		itemListContent = arraylistContent;
		SO_ID = _SO_ID;
		OutletID = _OutletID;
		Activityname = activityname;

		Log.e("outlteid", OutletID+"Activityname"+Activityname);
		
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
		TextView outletName = (TextView)view2.findViewById(R.id.prodcutName);
		final CheckBox chbox = (CheckBox)view2.findViewById(R.id.checkBox1);
		Button btnSave=(Button)((Activity) context).findViewById(R.id.btnSave);
		final Spinner BonusTypeSp=(Spinner)((Activity) context).findViewById(R.id.BonusTypeSp);
		
		HashMap<String, String> mapContent = new HashMap<String, String>();
		mapContent = itemListContent.get(position);
		
		String outlet= mapContent.get("outlet_name");
		final String outletId= mapContent.get("outlet_id");
		outletName.setText(outlet);
		
		
/*		Log.e("Selected Position:", ""+BonusTypeSp.getSelectedItemPosition());
		Log.e("Checkded Status::", ""+mapContent.get("checked"));

*/	
		/*if(mapContent.get("checked").equalsIgnoreCase("1"))
			chbox.setChecked(true);
		
		if(mapContent.get("checked").equalsIgnoreCase("2"))
			chbox.setChecked(true);*/
		if(BonusTypeSp.getSelectedItemPosition()==1&&mapContent.get("checked").equalsIgnoreCase("1"))
			chbox.setChecked(true);
		
		if(BonusTypeSp.getSelectedItemPosition()==2&&mapContent.get("checked").equalsIgnoreCase("2"))
			chbox.setChecked(true);
		
		chbox.setOnCheckedChangeListener(new OnCheckedChangeListener() {
			
			@Override
			public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
				// TODO Auto-generated method stub
				
				if(isChecked)
				{
					Log.e("Hello:", "checked!");
					if(BonusTypeSp.getSelectedItemPosition()==1)
					itemListContent.get(position).put("checked", "1");
					else if(BonusTypeSp.getSelectedItemPosition()==2)
					itemListContent.get(position).put("checked", "2");

					Log.e("GET Status", itemListContent.get(position).get("checked"));
	
				}
				else
				{
					Log.e("Hello:", "Unchecked!");
					itemListContent.get(position).put("checked", "0");
					Log.e("GET Status", itemListContent.get(position).get("checked"));
				}
	
				
			}
		});
		
		
		btnSave.setOnClickListener(new OnClickListener() {
			
			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub
				db=new DatabaseHandler(context);


                if(Activityname.equalsIgnoreCase("OutletAccountActivity")){
                	if(BonusTypeSp.getSelectedItem().toString().equalsIgnoreCase("Retailer")){
						db.excQuery("UPDATE outlets SET bonus_party_type="+1+",isPushed=0 WHERE outlet_id='"+OutletID+"'");
					}else if(BonusTypeSp.getSelectedItem().toString().equalsIgnoreCase("Regular")){
						db.excQuery("UPDATE outlets SET bonus_party_type="+2+",isPushed=0 WHERE outlet_id='"+OutletID+"'");
					}else{
						db.excQuery("UPDATE outlets SET bonus_party_type="+0+",isPushed=0 WHERE outlet_id='"+OutletID+"'");
					}

				}

				savePreference("selected_item",BonusTypeSp.getSelectedItem().toString());

				if(BonusTypeSp.getSelectedItem().toString().equalsIgnoreCase("Select Bonus"))
				{
					Toast.makeText(context,"Please, Select Bonus",Toast.LENGTH_LONG).show();
				}
				else
				{
					for(int i=0;i<itemListContent.size();i++)
					{
						//Log.e("Checked!", itemListContent.get(i).get("checked")+"");
						if(!itemListContent.get(i).get("checked").equalsIgnoreCase(""))
						{


							if(itemListContent.get(i).get("outlet_id").startsWith("O"))
								db.excQuery("UPDATE outlets SET bonus_party_type="+itemListContent.get(i).get("checked")+", isUpdated='0',isPushed='0' WHERE outlet_id='"+itemListContent.get(i).get("outlet_id")+"' ");
							else
								db.excQuery("UPDATE outlets SET bonus_party_type="+itemListContent.get(i).get("checked")+", isUpdated='1',isPushed='0' WHERE outlet_id='"+itemListContent.get(i).get("outlet_id")+"' ");


							Log.e("Updated:", "UPDATE outlets SET bonus_party_type="+itemListContent.get(i).get("checked") +" WHERE outlet_id='"+itemListContent.get(i).get("outlet_id")+"'");

							/*Intent in=new Intent(context,SO_AccountActivity.class);
							context.startActivity(in);
							((Activity) context).finish();*/


						}
					}

					Toast.makeText(context,"Save Successfully",Toast.LENGTH_LONG).show();
				}

				Log.e("selecteditem",BonusTypeSp.getSelectedItem().toString());

			}
		});
	
		
		return view2;
	}

	private void savePreference(String key, String value) {
		SharedPreferences sharedPreferences = PreferenceManager.getDefaultSharedPreferences(context);
		SharedPreferences.Editor editor = sharedPreferences.edit();
		editor.putString(key, value);
		editor.commit();
	}


}
