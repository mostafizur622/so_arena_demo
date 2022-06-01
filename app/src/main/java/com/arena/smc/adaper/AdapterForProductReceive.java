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
import com.arena.smc.sales.DatabaseHandler;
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
import android.widget.SimpleCursorAdapter;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

public class AdapterForProductReceive extends BaseAdapter {

	// Declare Variables
	Context context;
	String SO_ID;
	DatabaseHandler db;
	String isProccesed="";
    String activity;
	ArrayList<HashMap<String, String>> itemListContent = new ArrayList<HashMap<String, String>>();
	public AdapterForProductReceive(Context context,ArrayList<HashMap<String, String>> arraylistContent,String isProccesed,String activity) {
		this.context = context;
		itemListContent = arraylistContent;
		this.activity=activity;
		db=new DatabaseHandler(context);
		this.isProccesed=isProccesed;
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
	
		
		View view2 = LayoutInflater.from(parent.getContext()).inflate(R.layout.so_product_received_details_row, null);
		TextView ProductNametxt = (TextView)view2.findViewById(R.id.ProductNametxt);
		TextView BatchNotxt = (TextView)view2.findViewById(R.id.BatchNotxt);
		TextView Unittxt = (TextView)view2.findViewById(R.id.Unittxt);
		TextView txtReceiveQty = (TextView)view2.findViewById(R.id.txtReceiveQty);

		EditText etQuantity = (EditText)view2.findViewById(R.id.etQuantity);
	
		
		
		HashMap<String, String> mapContent = new HashMap<String, String>();
		mapContent = itemListContent.get(position);
		ProductNametxt.setText( mapContent.get("name"));
		BatchNotxt.setText( mapContent.get("batch"));
		Unittxt.setText( mapContent.get("unit"));
		txtReceiveQty.setText( mapContent.get("quantity"));
		etQuantity.setText(mapContent.get("taken_quantity"));

		if(activity.equalsIgnoreCase("NCP"))
		{
			etQuantity.setEnabled(false);
			etQuantity.setFocusable(false);
		}
		
		
/*		if(!isProccesed.equalsIgnoreCase("0"))
		{
			etQuantity.setText(mapContent.get("taken_quantity"));
			etQuantity.setFocusable(false);
			etQuantity.setFocusableInTouchMode(false); 
			etQuantity.setClickable(false);		
		  }
*/		
		
		final String product_id=mapContent.get("product_id");
		final String quantity=mapContent.get("quantity");
		final String batch=mapContent.get("batch");
		final String expire_date=mapContent.get("expire_date");

		etQuantity.addTextChangedListener(new TextWatcher() {
			
			@Override
			public void onTextChanged(CharSequence s, int start, int before, int count) {
			}
			
			@Override
			public void beforeTextChanged(CharSequence s, int start, int count,
					int after) {
			}
			
			@Override
			public void afterTextChanged(Editable s) {
				// TODO Auto-generated method stub
				if(s.length()==0)
				{
					itemListContent.get(position).put("taken_quantity", "");
					//String updateQuery="UPDATE challan_details SET  received_quantity=0 WHERE product_id="+product_id+" AND batch_no='"+batch+"' AND expire_date='"+expire_date+"'";
					//Log.e("updateQuery", updateQuery);
					//db.excQuery(updateQuery);
				}
				
				else
				{
					itemListContent.get(position).put("taken_quantity", s.toString());
					//String updateQuery="UPDATE challan_details SET  received_quantity="+s.toString()+" WHERE product_id="+product_id+" AND batch_no='"+batch+"' AND expire_date='"+expire_date+"'";
					//Log.e("updateQuery", updateQuery);
					//db.excQuery(updateQuery);

				}
			}
		});


		return view2;
	}

		

   
	public ArrayList<HashMap<String,String>> TakenQuantity(){
		return itemListContent;
		
	}



	
	

	

}
