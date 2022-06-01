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
import com.arena.smc.sales.EditMarketActivity;
import com.arena.smc.sales.LoginActivity;
import com.arena.smc.sales.OutleReturnNCPSOListActivity;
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
import android.widget.SimpleCursorAdapter;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

public class AdapterForMarketList extends BaseAdapter {

	// Declare Variables
	Activity context;
	String SO_ID;

	ArrayList<HashMap<String, String>> itemListContent = new ArrayList<HashMap<String, String>>();
	public AdapterForMarketList(Activity context,ArrayList<HashMap<String, String>> arraylistContent) {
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
	
		
		View view2 = LayoutInflater.from(parent.getContext()).inflate(R.layout.market_list_row, null);
		TextView txtName = (TextView)view2.findViewById(R.id.txtName);
		Button btnEdit=(Button)view2.findViewById(R.id.btnEdit); 
			
		HashMap<String, String> mapContent = new HashMap<String, String>();
		mapContent = itemListContent.get(position);
		txtName.setText( mapContent.get("market_name"));

	/*	if(!mapContent.get("market_id").startsWith("M"))
			btnEdit.setVisibility(View.GONE);*/
		
		btnEdit.setOnClickListener(new OnClickListener() {
			
			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub
				TempData.editMarketID=itemListContent.get(position).get("market_id");
				Intent in=new Intent(context,EditMarketActivity.class);
				context.startActivity(in);
				((Activity) context).finish();
			}
		});

		return view2;
	}

		

   
	

	

}
