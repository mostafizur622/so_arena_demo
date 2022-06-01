package com.arena.smc.adaper;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Random;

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
import com.arena.smc.sales.SO_ProductReturnActivity;
import com.arena.smc.sales.SO_ProductReturnDetailsActivity;
import com.arena.smc.sales.SO_ProductReturnList;
import com.arena.smc.sales.SO_ProductReturnListDetailsActivity;
import com.arena.smc.util.ParentActivity;
import com.arena.smc.util.TempData;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.SharedPreferences.Editor;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.os.AsyncTask;
import android.preference.PreferenceManager;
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

public class AdapterForProductReturnList extends BaseAdapter {

	// Declare Variables
	Context context;
	String SO_ID;
	
	DatabaseHandler db;
	String batch,expire_date,product_id,challanNo;
	Double qty;
	int pos;
	

	ArrayList<HashMap<String, String>> itemListContent = new ArrayList<HashMap<String, String>>();
	public AdapterForProductReturnList(Context context,ArrayList<HashMap<String, String>> arraylistContent) {
		this.context = context;
		itemListContent = arraylistContent;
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
	
		
		View view2 = LayoutInflater.from(parent.getContext()).inflate(R.layout.product_return_list_rows, null);
		TextView txtChallanNo = (TextView)view2.findViewById(R.id.txtChallanNo);
		TextView txtChallanDate = (TextView)view2.findViewById(R.id.txtChallanDate);
		
	
		Button btnView=(Button)view2.findViewById(R.id.btnView);
		Button btnDelete=(Button)view2.findViewById(R.id.btnDelete);
	
		
			
		
		HashMap<String, String> mapContent = new HashMap<String, String>();
		mapContent = itemListContent.get(position);
		txtChallanNo.setText( mapContent.get("challan_no"));
		txtChallanDate.setText( mapContent.get("challan_date"));
		 challanNo=mapContent.get("challan_no");
		
		 qty=Double.parseDouble( mapContent.get("quantity"));
		 batch=mapContent.get("batch_no");
		 expire_date=mapContent.get("expire_date");
		 product_id=mapContent.get("product_id");

		 pos=position;
		
		if(mapContent.get("isPushed").equalsIgnoreCase("1"))
		{
			btnDelete.setVisibility(View.INVISIBLE);
		}
		
		btnView.setOnClickListener(new View.OnClickListener() {
			
			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub
				//TempData.ReturnListChallanNO=challanNo;
				
				TempData.ReturnListChallanNO=itemListContent.get(position).get("challan_no");
				context.startActivity(new Intent(context,SO_ProductReturnListDetailsActivity.class));
				((Activity) context).finish();
			}
		});

		
		btnDelete.setOnClickListener(new View.OnClickListener() {
			
			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub
				 
				AlertDialog(itemListContent.get(position).get("challan_no"),position);
			}
		});
	
		
		
		
		
	
		

		return view2;
	}

	public void AlertDialog(final String Challan_no,final int pos)
	{
		  android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(context);  
	        builder.setMessage("You want to delete this product. Are you sure?")  
	            .setCancelable(false)  
	            .setPositiveButton("YES", new DialogInterface.OnClickListener() {  
	                public void onClick(DialogInterface dialog, int id) {  
	                	dialog.dismiss();
	                DeleteProduct(Challan_no,pos);
	                }

				
	            })  
	            .setNegativeButton("NO", new DialogInterface.OnClickListener() {  
	                public void onClick(DialogInterface dialog, int id) {  
	                //  Action for 'NO' Button  
	                dialog.cancel();  
	             }  
	            });  
	  
	        //Creating dialog box  
	        android.app.AlertDialog alert = builder.create();  
	        //Setting the title manually  
	        alert.setTitle("Delete Alert!");  
	        alert.show();  
	}


	public void DeleteProduct(String Challan_no,int pos1)
	{
		double return_qty=0.0;
		Log.e("challanNo1", Challan_no);
		Log.e("Position", ""+pos1);
		Cursor c=db.rawQuery("SELECT quantity, so_stock_id FROM product_return_so_stock WHERE product_return_id='"+Challan_no+"'");
		Log.e("", "productReturnQueryCount:"+c.getCount());
				
		if(c.getCount()>0)
		{
			if(c.moveToFirst())
				do{
					
					return_qty=c.getDouble(0);
					String so_stock_id=c.getString(1);
				
					double stocks_qty=c.getDouble(0);
					Cursor c2=db.rawQuery("SELECT quantity FROM so_stocks WHERE _id='"+so_stock_id+"'");
					 if(c2.getCount()>0)
					 {
						 if(c2.moveToFirst())
							 do{
								 stocks_qty=return_qty+c2.getDouble(0);
								 Log.e("UpdateVanQuntityold",stocks_qty+"");
								//  ParentActivity.UpdateVanQuntityPlus(return_qty,c2.getDouble(0),product_id,db);

							  }while(c2.moveToNext());
					 }
					

					
					
					String UpdateQuery="UPDATE so_stocks SET quantity='"+roundTwoDecimals(stocks_qty)+"' WHERE _id='"+so_stock_id+"'";
		             db.excQuery(UpdateQuery);
					Log.e("UpdateQuery", UpdateQuery);
					
				}while(c.moveToNext());
		}
		
		String deleteQuery="DELETE FROM product_returns WHERE challan_no='"+Challan_no+"'";
		db.excQuery(deleteQuery);
		itemListContent.remove(pos1);
		notifyDataSetChanged();
		Toast.makeText(context, "Deleted successfully!", Toast.LENGTH_LONG).show();

	}


	public String roundTwoDecimals(double d)
	{
		Log.e("tEST:", String.format("%.2f", d));
		Log.e("Double:", String.valueOf(d));
		Log.e("Modulus:", String.valueOf(d%1));

		return String.format("%.2f", d);
	}

   
	public void savePreference(String key, String value) 
	{
		SharedPreferences sharedPreferences = PreferenceManager.getDefaultSharedPreferences(context);
		Editor editor = sharedPreferences.edit();
		editor.putString(key, value);
		editor.commit();
		
	}
	
	public String getPreference(String key)
	{
		String value="";
		SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
		value = prefs.getString(key, "");
		
		return value;
		
	}  


	
	

	

}
