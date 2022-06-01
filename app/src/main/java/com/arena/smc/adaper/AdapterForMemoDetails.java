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

public class AdapterForMemoDetails extends BaseAdapter {

	// Declare Variables
	Context context;
	String SO_ID;

	ArrayList<HashMap<String, String>> itemListContent = new ArrayList<HashMap<String, String>>();
	public AdapterForMemoDetails(Context context,ArrayList<HashMap<String, String>> arraylistContent) {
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
	  
		View view2 = LayoutInflater.from(parent.getContext()).inflate(R.layout.memo_details_row, null);
		TextView txtProductName = (TextView)view2.findViewById(R.id.txtProductName);
		TextView txtPrice = (TextView)view2.findViewById(R.id.txtPrice);
		TextView txtQuantity = (TextView)view2.findViewById(R.id.txtQuantity);
		TextView txtVat = (TextView)view2.findViewById(R.id.txtVat);
		TextView txtTotalPrice = (TextView)view2.findViewById(R.id.txtTotalPrice);
		
		HashMap<String, String> mapContent = new HashMap<String, String>();
		mapContent = itemListContent.get(position);
		txtProductName.setText( mapContent.get("product_name"));
		txtPrice.setText( mapContent.get("price"));

		Log.e("vatvalue",mapContent.get("vat"));
		if(mapContent.get("vat").equalsIgnoreCase("null")){
			txtVat.setText("0.0"+"%");
		}else {
			txtVat.setText(mapContent.get("vat")+"%");
		}
		txtQuantity.setText( mapContent.get("quantity"));
		txtTotalPrice.setText( mapContent.get("total_price"));

		
	
		return view2;
	}

		

   


	
	

	

}
