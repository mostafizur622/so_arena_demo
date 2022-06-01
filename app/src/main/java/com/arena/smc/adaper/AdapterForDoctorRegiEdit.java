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

import com.arena.smc.sales.DoctorRegistrationEdit;
import com.arena.smc.sales.Doctor_Visit_Add;
import com.arena.smc.sales.EditMarketActivity;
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

public class AdapterForDoctorRegiEdit extends BaseAdapter {

	// Declare Variables
	Context context;
	String SO_ID;

	ArrayList<HashMap<String, String>> itemListContent = new ArrayList<HashMap<String, String>>();
	public AdapterForDoctorRegiEdit(Context context,ArrayList<HashMap<String, String>> arraylistContent) {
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
	  
		View view2 = LayoutInflater.from(parent.getContext()).inflate(R.layout.doctor_regi_edit_row, null);
		TextView txtOutlet = (TextView)view2.findViewById(R.id.txtOutlet);
		TextView txtClinic = (TextView)view2.findViewById(R.id.txtClinic);
		TextView txtMarket = (TextView)view2.findViewById(R.id.txtMarket);
		TextView txtDoctorName = (TextView)view2.findViewById(R.id.txtDoctorName);
		Button btnEdit = (Button)view2.findViewById(R.id.btnEdit);
		
		
		HashMap<String, String> mapContent = new HashMap<String, String>();
		mapContent = itemListContent.get(position);
		txtOutlet.setText( mapContent.get("outlet_name"));
		txtMarket.setText( mapContent.get("market_name"));
		txtDoctorName.setText( mapContent.get("doctor_name"));
		final String doctor_id =  mapContent.get("doctor_id");
		
		if(!mapContent.get("clinic_name").equals(""))
		{
			txtOutlet.setVisibility(View.GONE);
			txtClinic.setVisibility(View.VISIBLE);
			txtClinic.setText( mapContent.get("clinic_name"));
		}
		else
		{
			txtClinic.setVisibility(View.GONE);
			txtOutlet.setVisibility(View.VISIBLE);
			txtOutlet.setText( mapContent.get("outlet_name"));
		}
			
		btnEdit.setOnClickListener(new OnClickListener() {
			
			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub
				
				Intent in=new Intent(context,DoctorRegistrationEdit.class);
				in.putExtra("doctor_id", doctor_id);
				context.startActivity(in);
				((Activity) context).finish();
			}
		});
		
			
		/*  map.put("Visit_Date", cursor.getString(8));
          map.put("Base_station", cursor.getString(2));
          map.put("Visit_place", cursor.getString(3));*/
          
		

		return view2;
	}

		

   


	
	

	

}
