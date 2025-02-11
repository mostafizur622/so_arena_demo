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
import com.arena.smc.sales.OutleReturnNCPSOListDetailsActivity;
import com.arena.smc.sales.R;
import com.arena.smc.sales.ReturnManagementDetailsActivity;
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

public class OutleReturnNCPSOListAdaper extends BaseAdapter {

	// Declare Variables
	Context context;
	public static SQLiteDatabase myDB;
	String SO_ID;
	
	ArrayList<HashMap<String, String>> itemListContent = new ArrayList<HashMap<String, String>>();


	DatabaseHandler db;
	
	String product_name="";
    String outlet_name= "";

	
//	HomeProjectListAdapter featuredProjectsListAdapter;
 

	

	public OutleReturnNCPSOListAdaper(Context context,ArrayList<HashMap<String, String>> arraylistContent, String _SO_ID) {
		this.context = context;
		
		itemListContent = arraylistContent;
		SO_ID = _SO_ID;
		db=new DatabaseHandler(context);
		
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
		View view2 = LayoutInflater.from(parent.getContext()).inflate(R.layout.outlet_return_ncp_so_list_row, null);
		
		TextView NameTv = (TextView)view2.findViewById(R.id.ProductNametxt);
		TextView QuantityTv = (TextView)view2.findViewById(R.id.Quantitytxt);
		TextView OutletTv = (TextView)view2.findViewById(R.id.Outlettxt);
		TextView BatchTv = (TextView)view2.findViewById(R.id.BatchTxt);
		
		ImageView ActionBtn = (ImageView)view2.findViewById(R.id.ViewBtn);
		

	   
		HashMap<String, String> mapContent = new HashMap<String, String>();
		
		mapContent = itemListContent.get(position);
	
		
		
		 
		 
		final  String outlet_id= mapContent.get("outlet_id");
	    final String product_id= mapContent.get("product_id");
	    final String quantity= mapContent.get("quantity");
	    final String batch_no= mapContent.get("batch_no");
	    final String expire_date= mapContent.get("expire_date");
	    final String challan_date= mapContent.get("challan_date");
	    final String id= mapContent.get("id");
	    final String remarks= mapContent.get("remarks");
	    final String remarks_type= mapContent.get("remarks_type");

	    Log.e("isPushed..........", "..."+mapContent.get("ispush"));
	    
//	    if(mapContent.get("ispush").equals("1"))
//	    	ActionBtn.setVisibility(View.INVISIBLE);
//	    else
//	    	ActionBtn.setVisibility(View.VISIBLE);
	    
	 /*  Cursor c5=db.rawQuery("SELECT isPushed FROM ncp_returns WHERE outlet_id='"+outlet_id+"' and isPushed = '1'");
	    
	    if(c5!=null)
	    {
	    	if(c5.moveToFirst())
	    	{
	    		do{
	    			
	    			String isPushed=c5.getString(0);
	    			Log.e("isPushed..........", "..."+isPushed);
	    			ActionBtn.setVisibility(View.INVISIBLE);
	    			
	    			
	    			if(isPushed.equals("1"))
	    			{
	    				
	    			}
	    			
	    		}while(c5.moveToNext());
	    	}
	    }*/
	    


				
	    
	    Cursor c=db.rawQuery("SELECT product_name FROM products WHERE product_id='"+mapContent.get("product_id")+"'");
	    
	    if(c!=null)
	    {
	    	if(c.moveToFirst())
	    	{
	    		do{
	    			product_name=c.getString(0);
	    			NameTv.setText(c.getString(0));
	    		}while(c.moveToNext());
	    	}
	    }
	    
		QuantityTv.setText(quantity);
	    Cursor c1=db.rawQuery("SELECT outlet_name FROM outlets WHERE outlet_id='"+mapContent.get("outlet_id")+"'");
	    
	    if(c1!=null)
	    {
	    	if(c1.moveToFirst())
	    	{
	    		do{
	    			outlet_name=c1.getString(0);
	    			OutletTv.setText(c1.getString(0));
	    		}while(c1.moveToNext());
	    	}
	    }
	    

		BatchTv.setText(batch_no);
		

		ActionBtn.setOnClickListener(new OnClickListener() {
			
			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub
				
				Intent idn = new Intent(context, OutleReturnNCPSOListDetailsActivity.class);
				idn.putExtra("outlet_id", outlet_id);
				idn.putExtra("outlet_name", outlet_name);
				idn.putExtra("product_id", product_id);
				idn.putExtra("product_name", product_name);
				idn.putExtra("quantity", quantity);
				idn.putExtra("batch_no", batch_no);
				idn.putExtra("batch_no", batch_no);
				idn.putExtra("expire_date", expire_date);
				idn.putExtra("challan_date", challan_date);
				idn.putExtra("remarks", remarks);
				idn.putExtra("remarks_type", remarks_type);
				idn.putExtra("id", id);

				context.startActivity(idn);
				((Activity)context).finish();
				
			}
		});
	  
	
		
		
		return view2;
	}


	
	

	

}
