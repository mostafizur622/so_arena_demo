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
import com.arena.smc.sales.OutletAccountActivity;
import com.arena.smc.sales.R;
import com.arena.smc.sales.SO_AddVehicleStoctDetailsActivity;
import com.arena.smc.util.ParentActivity;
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

public class LastMemoViewAdapter extends BaseAdapter {

	// Declare Variables
	Context context;
	public static SQLiteDatabase myDB;
	String SO_ID;
	String momoID111;
	
	ArrayList<HashMap<String, String>> itemListContent = new ArrayList<HashMap<String, String>>();


	

	
//	HomeProjectListAdapter featuredProjectsListAdapter;
 
	DatabaseHandler db;

	

	public LastMemoViewAdapter(Context context,ArrayList<HashMap<String, String>> arraylistContent, String _SO_ID,String momoID) {
		this.context = context;
		
		itemListContent = arraylistContent;
		SO_ID = _SO_ID;
		this.momoID111=momoID;
		db=new DatabaseHandler(context);
		Log.e("this.momoID111","memo..............."+ momoID111);
		
		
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
		View view2 = LayoutInflater.from(parent.getContext()).inflate(R.layout.last_memo_view_row, null);
		
		TextView ProductNametv = (TextView)view2.findViewById(R.id.ProductNametxt);
		TextView Unittv = (TextView)view2.findViewById(R.id.Unittxt);
		TextView Quantitytv = (TextView)view2.findViewById(R.id.Quantitytxt);
		TextView Amounttv = (TextView)view2.findViewById(R.id.Amounttxt);
		Button btnDelete = (Button)((Activity) context).findViewById(R.id.btnDelete);
		
//		TextView TotalTv = (TextView)((Activity) context).findViewById(R.id.TotalTv);

		

	   
		HashMap<String, String> mapContent = new HashMap<String, String>();
		
		mapContent = itemListContent.get(position);
		
		
		final String product_name= mapContent.get("Product");
	    final String Quantity= mapContent.get("Quantity");
	    final String unit= mapContent.get("unit");
		final String product_id= mapContent.get("productId");
		final String total= mapContent.get("Amount");
				
		ProductNametv.setText(product_name);
		Quantitytv.setText(Quantity);
		Unittv.setText(unit);
		Amounttv.setText(total);
		
	       float sum=0;
		for(int i=0;i<itemListContent.size();i++)
		{
			sum=sum+Float.parseFloat(itemListContent.get(i).get("Amount"));
		}

//		TotalTv.setText(String.valueOf(((ParentActivity) context).roundTwoDecimals(sum)));
		
		
		btnDelete.setOnClickListener(new OnClickListener() {
			
			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub
				AlertDialog();
			}
		});
		
		return view2;
	}


	
	
	public void AlertDialog()
	{
		  android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(context);  
	        builder.setMessage("You want to delete last memo . Are you sure?")  
	            .setCancelable(false)  
	            .setPositiveButton("YES", new DialogInterface.OnClickListener() {  
	                public void onClick(DialogInterface dialog, int id) {  
	                	UpdateVan();
	                dialog.dismiss();
	                 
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
	        alert.show();  
	}
	

	
public void UpdateVan()
{
	

	
	//String query="SELECT product_id,current_inventory_id,sales_qty FROM memo_details WHERE memo_id='"+momoID111+"'";
	String query="SELECT product_id,current_inventory_id,quantity FROM memo_details WHERE memo_no='"+momoID111+"'";
	Log.e("Memos Query:", query);
    Cursor cursor=  db.rawQuery(query);
    if(cursor!=null)
    {
    	if(cursor.moveToFirst())
    	{
    		do{
    			
       			String productID=cursor.getString(0);
    			String currentInventoryID=cursor.getString(1);
    			double SalesQty=Double.parseDouble(cursor.getString(2));
    			double vanStockQty = 0;
    			Log.e("SalesQty", " "+SalesQty);

    			
    			String queryFirstRow="SELECT  * FROM van_stocks WHERE product_id='"+productID+"' LIMIT 1";
    			Log.e("queryFirstRow", queryFirstRow);
    			Cursor c=db.rawQuery(queryFirstRow);
    			Log.e("Count","...."+ c.getCount());
    			if(c!=null)
    			{
    				if(c.moveToFirst())
    				{
    					do{
    					  Log.e("PRODUCT ID", productID);
    					  Log.e("PRIMARY ID", c.getString(0));
    					  Log.e("vanStockQty", c.getString(c.getColumnIndex("quantity")));
    					  Log.e("SalesQty", ""+SalesQty);
    					  vanStockQty = Double.parseDouble(c.getString(c.getColumnIndex("quantity")));
    					  double netAmount = vanStockQty+SalesQty;
    					  String updateQuery="UPDATE van_stocks SET quantity= '"+netAmount+"' WHERE _id='"+c.getString(0)+"'";	
    					  Log.e("UPDATE QUERY",updateQuery);
    					  db.excQuery(updateQuery);
    					}while(c.moveToNext());
    				}
    			}


    			
    			
    			
    	      //  LoginActivity.myDB.execSQL("UPDATE product_for_add_vehicle_table SET product_quantity= product_quantity+ '"+SalesQty+"' WHERE product_id= '"+productID+"' AND current_invertory_id='"+currentInventoryID+"'");
    	        
    	         
    	        
    	        
    		}while(cursor.moveToNext());
    	}
    }

    deleteMemo();
}

	
	
public void deleteMemo()
{
	
	
   String ar=	"SELECT _id FROM  memos WHERE memo_no='"+momoID111+"' AND isPushed=0";
   Cursor c=  db.rawQuery(ar);
   if(c.getCount()>0)
   {
   
	   db.excQuery("DELETE FROM memos WHERE memo_no='"+momoID111+"'");
	   db.excQuery("DELETE  FROM memo_details WHERE memo_no='"+momoID111+"'");

	
	//new delete.....................
	   db.excQuery("DELETE  FROM payments WHERE memo_no='"+momoID111+"'");
	   db.excQuery("DELETE  FROM credit_collections WHERE memo_no='"+momoID111+"'");
	   db.excQuery("DELETE  FROM instrument_no WHERE memo_no='"+momoID111+"'");
	   db.excQuery("DELETE  FROM deposits WHERE memo_no='"+momoID111+"'");

	
	
	itemListContent.clear();
	Log.e("momoID", momoID111);
	
	context.startActivity(new Intent(context,OutletAccountActivity.class));
	((Activity) context).finish();
   }
   else
	   Toast.makeText(context, "This memo already transfered!", 1000).show();
	
	notifyDataSetChanged();

}
	

}
