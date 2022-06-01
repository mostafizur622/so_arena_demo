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

import com.arena.smc.sales.Docor_Visit_ProductsDetails;
import com.arena.smc.sales.Doctor_Visit_Add;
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
import android.webkit.WebView.FindListener;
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

public class AdapterForDoctorVisit extends BaseAdapter {

	// Declare Variables
	Context context;
	String SO_ID;

	ArrayList<HashMap<String, String>> itemListContent = new ArrayList<HashMap<String, String>>();
	public AdapterForDoctorVisit(Context context,ArrayList<HashMap<String, String>> arraylistContent) {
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
	  
		View view2 = LayoutInflater.from(parent.getContext()).inflate(R.layout.doctor_visit_history_row, null);
		TextView txtVisitDate = (TextView)view2.findViewById(R.id.txtVisitDate);
		TextView txtBaseStation = (TextView)view2.findViewById(R.id.txtBaseStation);
		TextView txtVisitPlace = (TextView)view2.findViewById(R.id.txtVisitPlace);
		Button btnView=(Button)view2.findViewById(R.id.btnView);
		
		HashMap<String, String> mapContent = new HashMap<String, String>();
		mapContent = itemListContent.get(position);
		txtVisitDate.setText( mapContent.get("Visit_Date"));
		txtBaseStation.setText( mapContent.get("Base_station"));
		txtVisitPlace.setText( mapContent.get("Visit_place"));
		
		final String visit_id =  mapContent.get("visit_id");
		
		final String Visit_Date = mapContent.get("Visit_Date");
		final String Visit_place = mapContent.get("Visit_place");
		final String night_halting = mapContent.get("night_halting");
		final String clinic_name = mapContent.get("clinic_name");
		final String doctor_name = mapContent.get("doctor_name");
		final String thana_name = mapContent.get("thana_name");
		final String market_name = mapContent.get("market_name");
		final String outlet_name = mapContent.get("outlet_name");
		
		
		 Log.e("-----", "clinic_name: "+clinic_name);
		
		
		/*  map.put("Visit_Date", cursor.getString(8));
          map.put("Base_station", cursor.getString(2));
          map.put("Visit_place", cursor.getString(3));*/
          
		btnView.setOnClickListener(new OnClickListener() {
			
			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub
				Intent in=new Intent(context,Docor_Visit_ProductsDetails.class);
				in.putExtra("visit_id", visit_id);
				in.putExtra("Visit_Date", Visit_Date);
				in.putExtra("Visit_place", Visit_place);
				in.putExtra("night_halting", night_halting);
				in.putExtra("clinic_name", clinic_name);
				in.putExtra("doctor_name", doctor_name);
				in.putExtra("thana_name", thana_name);
				in.putExtra("market_name", market_name);
				in.putExtra("outlet_name", outlet_name);
				context.startActivity(in);
				((Activity)context).finish();
				
			}
		});

		return view2;
	}

		

   


	
	

	

}
