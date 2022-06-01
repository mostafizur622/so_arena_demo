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

public class DoctorVisitPlan_Adapter extends BaseAdapter {

	// Declare Variables
	Context context;
	public static SQLiteDatabase myDB;
	String SO_ID;
	
	ArrayList<HashMap<String, String>> itemListContent = new ArrayList<HashMap<String, String>>();


	

	
//	HomeProjectListAdapter featuredProjectsListAdapter;
 

	

	public DoctorVisitPlan_Adapter(Context context,ArrayList<HashMap<String, String>> arraylistContent, String _SO_ID) {
		this.context = context;
		
		itemListContent = arraylistContent;
		SO_ID = _SO_ID;
		
		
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
		View view2 = LayoutInflater.from(parent.getContext()).inflate(R.layout.doctor_visit_plan_row, null);
		
		TextView DoctorNameTv = (TextView)view2.findViewById(R.id.DoctorName);
		TextView DoctorQualification = (TextView)view2.findViewById(R.id.DoctorQualification);
		TextView Pharma = (TextView)view2.findViewById(R.id.PharmaTV);
		TextView Market = (TextView)view2.findViewById(R.id.Market);
		
		
		
		/*  product_list_map.put("market_name",market_name);
						 product_list_map.put("visit_plan_date",visit_plan_date);
						 product_list_map.put("doctor_name",doctor_name);
						 product_list_map.put("qualification_name",qualification_name);
						 product_list_map.put("clinic_name",clinic_name);
						 product_list_map.put("outlet_name","");*/
		
		

	   
		HashMap<String, String> mapContent = new HashMap<String, String>();
		
		mapContent = itemListContent.get(position);
		
		
		final String doctor_name= mapContent.get("doctor_name");
		final String qualification_name= mapContent.get("qualification_name");
		final String clinic_name= mapContent.get("clinic_name");
		final String outlet_name= mapContent.get("outlet_name");
		final String market_name= mapContent.get("market_name");
		
		
		if(!outlet_name.equalsIgnoreCase("0"))
		{
			DoctorNameTv.setText(doctor_name);
			DoctorQualification.setText(qualification_name);
			Pharma.setText(outlet_name);
			Market.setText(market_name);
		}
		else
		{
			DoctorNameTv.setText(doctor_name);
			DoctorQualification.setText(qualification_name);
			Pharma.setText(clinic_name);
			Market.setText(market_name);
		}
	
				
//		NameTv.setText(market_name);
				
		return view2;
	}


	
	

	

}
