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
import com.arena.smc.sales.Doctor_Visit_Add;
import com.arena.smc.sales.LoginActivity;
import com.arena.smc.sales.MemoDetails;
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
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

public class AdpaterForGiftReport extends BaseAdapter {

	// Declare Variables
	Context context;
	String SO_ID;

	ArrayList<HashMap<String, String>> itemListContent = new ArrayList<HashMap<String, String>>();
	public AdpaterForGiftReport(Context context,ArrayList<HashMap<String, String>> arraylistContent) {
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
	  
		View view2 = LayoutInflater.from(parent.getContext()).inflate(R.layout.gift_report_row, null);
		TextView txtDate = (TextView)view2.findViewById(R.id.txtDate);
		TextView txtOutlet = (TextView)view2.findViewById(R.id.txtOutlet);
		TextView txtItem = (TextView)view2.findViewById(R.id.txtItem);
		TextView txtQty = (TextView)view2.findViewById(R.id.txtQty);
		TextView txtMemo = (TextView)view2.findViewById(R.id.txtMemo);
		Button btnDelete=(Button)view2.findViewById(R.id.btnDelete);
		LinearLayout delete=(LinearLayout)view2.findViewById(R.id.DeleteLinearLayout);
	
		HashMap<String, String> mapContent = new HashMap<String, String>();
		mapContent = itemListContent.get(position);
		txtDate.setText( mapContent.get("date"));
		txtOutlet.setText( mapContent.get("outlet"));
		txtItem.setText( mapContent.get("item"));
		txtQty.setText( mapContent.get("qty"));
		
		String gift_issue_id = mapContent.get("gift_issue_id");
		
	
		
		
		if(!mapContent.get("memo").equalsIgnoreCase(""))
		{
		  btnDelete.setVisibility(View.INVISIBLE);
		  txtMemo.setText("Yes");
		}
		else
		{
		 btnDelete.setVisibility(View.VISIBLE);
		 txtMemo.setText("No");	
		}
		
		
		
		String isPushed="";
		DatabaseHandler db=new DatabaseHandler(context);
		String query="SELECT isPushed FROM gift_issue WHERE memo_no is NULL or memo_no='' and gift_issue_id='"+gift_issue_id+"'";
		Log.e("gift_issue Query:", query);
		Cursor cursor=  db.rawQuery(query);
		if(cursor!=null)
		{
			if(cursor.moveToFirst())
			{
				do{

					 isPushed=cursor.getString(0);
					
				}while(cursor.moveToNext());
			}
		}
		
		Log.e("------isPushed----------", isPushed);
		if(isPushed.equalsIgnoreCase("1"))
		{
			delete.setVisibility(View.INVISIBLE);
		}
		else
		{
			delete.setVisibility(View.VISIBLE);
		}
		
		
		TextView txtTotalAmount=(TextView)((Activity) context).findViewById(R.id.TotalAmount);
		double sum=0;
		for(int i=0;i<itemListContent.size();i++)
		{
			sum=sum+Double.parseDouble(itemListContent.get(i).get("qty"));
		}
		txtTotalAmount.setText(String.valueOf(sum));
	
		
		btnDelete.setOnClickListener(new OnClickListener() {
			
			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub
				AlertDialog(position);
			}
		});
		
		

		
		
	return view2;
	}

		
	public void AlertDialog(final int itemPosition)
	{
		  android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(context);  
		 
			  builder.setMessage("You want delete it. Are you sure?");
		  	     builder .setCancelable(false)  
	            .setPositiveButton("YES", new DialogInterface.OnClickListener() {  
	                public void onClick(DialogInterface dialog, int id) {  
	                		UpdateVan(itemPosition);
	                	
	                dialog.dismiss();
	                 
	                }

				
	            })  
	            .setNegativeButton("NO", new DialogInterface.OnClickListener() {  
	                public void onClick(DialogInterface dialog, int id) {  
	                //  Action for 'NO' Button  
	                dialog.cancel();  
	             }  
	            });  
	  
	       
	        android.app.AlertDialog alert = builder.create();  
	        alert.show();  
	}

   
	public void UpdateVan(int pos)
	{
		String productID=itemListContent.get(pos).get("product_id");
		String giftIssueID=itemListContent.get(pos).get("gift_issue_id");

		double quanity=Double.parseDouble(itemListContent.get(pos).get("qty"));
			
		Log.e("QUANTITY: ", ",,,"+quanity);
		DatabaseHandler db=new DatabaseHandler(context);
		db.excQuery("UPDATE van_stocks SET quantity=quantity+"+quanity+" WHERE product_id="+productID);
		Toast.makeText(context, "Delete Successfully!", 1000).show();
		
		db.excQuery("DELETE FROM gift_issue_details WHERE gift_issue_id="+giftIssueID+" AND product_id="+productID);

		
		itemListContent.remove(pos);
		notifyDataSetChanged();
	
	}

	
	

	

}
