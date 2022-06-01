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

public class Doctor_Item_Add_ShowAdaper2 extends BaseAdapter {

	// Declare Variables
	Context context;
	public static SQLiteDatabase myDB;
	String SO_ID;
	
	ArrayList<HashMap<String, String>> itemListContent = new ArrayList<HashMap<String, String>>();


	

	
//	HomeProjectListAdapter featuredProjectsListAdapter;
 

	

	public Doctor_Item_Add_ShowAdaper2(Context context,ArrayList<HashMap<String, String>> arraylistContent, String _SO_ID) {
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
//		View view2 = LayoutInflater.from(parent.getContext()).inflate(R.layout.doctor_add_product_show_items_row, null);
		View view3 = LayoutInflater.from(parent.getContext()).inflate(R.layout.doctor_add_product_show_items_row2, null);
		
		/*TextView NameTv = (TextView)view2.findViewById(R.id.SampleTxt);
		TextView SampleQTYTxt = (TextView)view2.findViewById(R.id.SampleQTYTxt);*/
		TextView GiftTxt = (TextView)view3.findViewById(R.id.GiftTxt);
		TextView GiftQTYTxt = (TextView)view3.findViewById(R.id.GiftQTYTxt);
	
		
		

		
	
		
//		ImageView thumb_image=(ImageView)view2.findViewById(R.id.list_image); // thumb image 
	   
		HashMap<String, String> mapContent = new HashMap<String, String>();
		
		mapContent = itemListContent.get(position);
		
		
//		String product_id= mapContent.get("product_id");
		String product_name= mapContent.get("product_name");
		final String boolean100= mapContent.get("boolean12");
		final String show_boolean100= mapContent.get("showing_boolean12");
		final String _product_id= mapContent.get("product_id");
		final String _product_type_id= mapContent.get("product_type_id");
		final String _product_quantity= mapContent.get("product_quantity");
		
		/*
		String  x="",y="";
			
		if(_product_type_id.equals("1"))
		{
			NameTv.setText(product_name+"(S)");
			SampleQTYTxt.setText(_product_quantity);
			x= product_name+"(S)";
		}else
//			(_product_type_id.equals("3"))
		{
			GiftTxt.setText(product_name+"(G)");
			GiftQTYTxt.setText(_product_quantity);
			y= product_name+"(G)";
		}*/
			
	/*	
		NameTv.setText(x);
		SampleQTYTxt.setText(_product_quantity);*/
		if(!_product_type_id.equals("1") && !_product_type_id.equals(""))
		{
			GiftTxt.setText(product_name+"(G)");
			GiftQTYTxt.setText(_product_quantity);
		}
		
		
		
		
		
	
		return view3;
	
	}


	
	

	

}
