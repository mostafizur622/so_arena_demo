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
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RatingBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

public class ProductNameAdaper extends BaseAdapter {

	// Declare Variables
	Context context;
	public static SQLiteDatabase myDB;
	
	ArrayList<HashMap<String, String>> itemListContent = new ArrayList<HashMap<String, String>>();


	

	
//	HomeProjectListAdapter featuredProjectsListAdapter;
 

	

	public ProductNameAdaper(Context context,ArrayList<HashMap<String, String>> arraylistContent) {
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
		
		
		
		
		// Declare Variables
//		View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.activity_main_row, null);
		View view2 = LayoutInflater.from(parent.getContext()).inflate(R.layout.product_row, null);
		
		TextView NameTv = (TextView)view2.findViewById(R.id.prodcutName);
		final CheckBox chbox = (CheckBox)view2.findViewById(R.id.checkBox1);
		
		

		
	
		
//		ImageView thumb_image=(ImageView)view2.findViewById(R.id.list_image); // thumb image 
	   
		HashMap<String, String> mapContent = new HashMap<String, String>();
		
		mapContent = itemListContent.get(position);
		
		
		String product_name= mapContent.get("product_name");
		final String boolean100= mapContent.get("boolean12");
		final String product_id= mapContent.get("product_id");
				
		NameTv.setText(mapContent.get("product_name"));
		
		
		
		
		/*Cursor c = LoginActivity.myDB.rawQuery("SELECT * FROM product_table where boolean12 = "+"'"+"true"+"'", null);
//		Cursor c = LoginActivity.myDB.rawQuery("SELECT * FROM product_table", null);
		if (c != null) {
			if (c.moveToFirst()) {
				do {

					String product_id = c.getString(c.getColumnIndex("product_id"));
					String product_name = c.getString(c.getColumnIndex("product_name"));
					String boolean12 = c.getString(c.getColumnIndex("boolean12"));
					String product_category_id = c.getString(c.getColumnIndex("product_category_id"));
					
					chbox.setSelected(true);
									
				
				} while (c.moveToNext());
			}

		}*/
//		if(!mapContent.get("boolean12").equals("true"))
			
	  Boolean b = Boolean.valueOf(mapContent.get("boolean12"));
	  chbox.setChecked(b);
		 
		chbox.setOnClickListener(new OnClickListener() {
			
			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub
				Log.e("~~~~~~~~~~~~~~~~~~~~", "%%%%^^^^^^^^&&&&&&&&"+chbox.isChecked());
				String x = ""+chbox.isChecked();
				
				  Log.e("~~~~~~~~~~~~~~~~~~~~", "kkkkkkkkkkkkkkkkkkkkkk"+boolean100);
				  Log.e("~~~~~~~~~~~~~~~~~~~~", "kkkkkkkkkkkkkkkkkkkkkkk"+product_id);
				  LoginActivity.myDB.execSQL("UPDATE product_table SET boolean12 = "+"'"+chbox.isChecked()+"'"+" WHERE product_id = "+"'"+product_id+"'");

				  /*  if(x.equals("true"))
				  {
					 LoginActivity.myDB.execSQL("INSERT INTO " +
			                   "product_table" +
			                   " Values (null,'"+mapContent.get("product_id")+"','"+mapContent.get("product_name")+"','"+mapContent.get("bool")+"','"+mapContent.get("product_category_id")+"');");
					

					 
								  }*/
			        
								
			}
		});
		

		Log.e("~~~~~~~~~~~~~~~~~~~~", "%%%%^^^^^^^^&&&&&&&&"+mapContent.get("product_name"));
		
		
	/*    ;
        String image_view = mapContent.get("My_Screenshot");
       

        imageLoader.DisplayImage(image_view, thumb_image);*/
        
//        ProjectsList.addView(p_name);
		return view2;
	}


	
	

	

}
