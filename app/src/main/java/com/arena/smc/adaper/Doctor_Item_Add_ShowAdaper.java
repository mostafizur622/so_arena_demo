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
import com.arena.smc.sales.R;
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

public class Doctor_Item_Add_ShowAdaper extends BaseAdapter {

	// Declare Variables
	Context context;
	public static SQLiteDatabase myDB;
	String SO_ID;
	DatabaseHandler db;
	ArrayList<HashMap<String, String>> itemListContentForSample = new ArrayList<HashMap<String, String>>();
	ArrayList<HashMap<String, String>> itemListContentForGift = new ArrayList<HashMap<String, String>>();


	

	
//	HomeProjectListAdapter featuredProjectsListAdapter;
 

	

	public Doctor_Item_Add_ShowAdaper(Context context,ArrayList<HashMap<String, String>> arraylistContentForSample ,ArrayList<HashMap<String, String>> arraylistContentForGift, String _SO_ID) {
		this.context = context;
		
		itemListContentForSample = arraylistContentForSample;
		itemListContentForGift = arraylistContentForGift;
		SO_ID = _SO_ID;
		db = new DatabaseHandler(context);
		
		
	}

	@Override
	public int getCount() {
		return itemListContentForSample.size();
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
		View view2 = LayoutInflater.from(parent.getContext()).inflate(R.layout.doctor_add_product_show_items_row, null);
//		View view3 = LayoutInflater.from(parent.getContext()).inflate(R.layout.doctor_add_product_show_items_row2, null);
		
		TextView NameTv = (TextView)view2.findViewById(R.id.SampleTxt);
		TextView SampleQTYTxt = (TextView)view2.findViewById(R.id.SampleQTYTxt);
		TextView GiftTxt = (TextView)view2.findViewById(R.id.GiftTxt);
		TextView GiftQTYTxt = (TextView)view2.findViewById(R.id.GiftQTYTxt);

	   
		HashMap<String, String> mapContentForSample = new HashMap<String, String>();
		
		mapContentForSample = itemListContentForSample.get(position);
		
		final String _product_id= mapContentForSample.get("product_id");
		final String _quantity= mapContentForSample.get("quantity");
		final String product_type_id= mapContentForSample.get("product_type_id");

		
		HashMap<String, String> mapContentForGift = new HashMap<String, String>();
		mapContentForGift = itemListContentForGift.get(position);

		final String _product_idForGift= mapContentForGift.get("product_id");
		final String _quantityForGift= mapContentForGift.get("quantity");
		final String product_type_idForGift= mapContentForGift.get("product_type_id");
		
		Log.e("itemListContentForSample", itemListContentForSample.toString());
		Log.e("itemListContentForGift", itemListContentForGift.toString());
		
		
		if(product_type_id.equals("2"))
		{
			SampleQTYTxt.setText(_quantity);
			
			
			Cursor c = db.rawQuery("SELECT * FROM products where product_id='"+_product_id+"'");
			if (c != null) {
				if (c.moveToFirst()) {
					do {
						
						String product_name = c.getString(c.getColumnIndex("product_name"));
						NameTv.setText(product_name+"(S)");
					
						
					} while (c.moveToNext());
				}
			}
		}
	
		
			
			
		if(product_type_idForGift.equals("3"))
		{
			GiftQTYTxt.setText(_quantityForGift);
			
			
			Cursor c = db.rawQuery("SELECT * FROM products where product_id='"+_product_idForGift+"'");
			if (c != null) {
				if (c.moveToFirst()) {
					do {
						
						String product_name = c.getString(c.getColumnIndex("product_name"));
						GiftTxt.setText(product_name+"(G)");
						
						
					} while (c.moveToNext());
				}
			}
		}
		
		
		
		
	
		return view2;
	
	}


	
	

	

}
