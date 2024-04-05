package com.arena.smc.adaper;

import java.util.ArrayList;
import java.util.Calendar;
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
import com.arena.smc.sales.OutleReturnNCPSOListActivity;
import com.arena.smc.sales.R;
import com.arena.smc.sales.SO_AddVehicleStoctDetailsActivity;
import com.arena.smc.sales.SO_ProductReturnActivity;
import com.arena.smc.util.ParentActivity;
import com.arena.smc.util.TempData;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.DatePickerDialog;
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
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.view.View.OnClickListener;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.webkit.WebView.FindListener;
import android.widget.ArrayAdapter;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.RatingBar;
import android.widget.SimpleCursorAdapter;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.TextView.OnEditorActionListener;
import android.widget.Toast;

public class NCPAdapterForProductReturnDetails extends BaseAdapter {

	// Declare Variables
	Context context;
	String SO_ID;
	
	DatabaseHandler db;
	HashMap<String,Double> stockmap;
	 static final int DATE_PICKER_ID1 = 1111; 
	 ArrayList<String> product_id;
	 private int year1;
	 private int month1;
	 private int day1;
	 int pos=0;

	ArrayList<String> remark_id_list;
	
	ArrayList<HashMap<String, String>> itemListContent = new ArrayList<HashMap<String, String>>();
	public Button etExpDate;
	public NCPAdapterForProductReturnDetails(Context context,ArrayList<HashMap<String, String>> arraylistContent,ArrayList<String> remark_id_list) {
		this.context = context;
		itemListContent = arraylistContent;
		db=new DatabaseHandler(context);
		stockmap = new HashMap<>();
		product_id = new ArrayList<>();
		this.remark_id_list = remark_id_list;
		getStock();




	}

	private void getStock() {

		for (int i =0 ; i<itemListContent.size(); i++){

			if (!product_id.contains(itemListContent.get(i).get("product_id")))
			product_id.add(itemListContent.get(i).get("product_id"));


		}



		for (int j = 0 ; j<product_id.size(); j++) {
			Cursor cursor = db.rawQuery("select sum(quantity) from so_stocks where product_id='"+product_id.get(j)+"'");
			cursor.moveToFirst();
			if (cursor!=null && cursor.getCount()>0){

				stockmap.put(product_id.get(j),cursor.getDouble(0));

			}



		}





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

	public View getView(final int position, View convertView, final ViewGroup parent) {
	
		
		View view2 = LayoutInflater.from(parent.getContext()).inflate(R.layout.ncp_product_return_details_rows, null);
		final TextView txtProductName = (TextView)view2.findViewById(R.id.txtProductName);
		final EditText etQuantity=(EditText)view2.findViewById(R.id.etQuantity);
		Button etExpDate=(Button)view2.findViewById(R.id.etExpDate);
		EditText etBatch=(EditText)view2.findViewById(R.id.etBatch);

		final EditText etRemarks=(EditText)((Activity) context).findViewById(R.id.etRemarks);
		final Spinner remarkstype=(Spinner)((Activity) context).findViewById(R.id.remarks);

	
		
		
		Button btnDelete=(Button)view2.findViewById(R.id.btnDelete);
		final Button btnNext=(Button)((Activity) context).findViewById(R.id.btnNext);
	
		
	
		
		
		HashMap<String, String> mapContent = new HashMap<String, String>();
		mapContent = itemListContent.get(position);
		txtProductName.setText( mapContent.get("product_name"));
		etQuantity.setText( mapContent.get("quantity"));
		etExpDate.setText( mapContent.get("expire_date"));
		etBatch.setText( mapContent.get("batch_no"));

		
		
		final String productID=mapContent.get("product_id");
		
		btnDelete.setOnClickListener(new View.OnClickListener() {
			
			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub
				savePreference(productID,"");
				
				
				Log.e("itemListContent:", itemListContent.toString());
				Log.e("TEmpDataDetails:", TempData.RerurnProductDetails.toString());
				Log.e("Position:", "...."+position);
				itemListContent.remove(position);
				
				//TempData.RerurnProductDetails.remove(position);
				
				
				notifyDataSetChanged();
				
			}
		});

		
		
	
		etBatch.addTextChangedListener(new TextWatcher() {
			@Override
			public void onTextChanged(CharSequence s, int start, int before, int count) {}
			@Override
			public void beforeTextChanged(CharSequence s, int start, int count,int after) {
			}
			@Override
			public void afterTextChanged(Editable s) {
				if(s.toString().length()>0)
				{
				TempData.RerurnProductDetails.get(position).put("batch_no", s.toString());
				itemListContent.get(position).put("batch_no", s.toString());
				//notifyDataSetChanged();
				}
		}
		});
		
		etQuantity.addTextChangedListener(new TextWatcher() {
			@Override
			public void onTextChanged(CharSequence s, int start, int before, int count) {}
			@Override
			public void beforeTextChanged(CharSequence s, int start, int count,int after) {
				/*if (s.toString().length()>0){

					double GivenQuantity=Double.parseDouble(etQuantity.getText().toString());
					 stockmap.put(itemListContent.get(position).get("product_id"), stockmap.get(itemListContent.get(position).get("product_id"))+GivenQuantity);
				}*/

			}
			@Override
			public void afterTextChanged(Editable s) {
				if(s.toString().length()>0)
				{
					double GivenQuantity=Double.parseDouble(etQuantity.getText().toString());
//					String query="SELECT sum(quantity) from so_stocks WHERE product_id='"+productID+"' and batch_no='"+batch+"' and expire_date='"+expireDate+"'";
					double Stockqty = stockmap.get(itemListContent.get(position).get("product_id"));

//					if (GivenQuantity > Stockqty){
//
//						Toast.makeText(context,"Stock Limit Exceeded",Toast.LENGTH_LONG).show();
//
//
//						etQuantity.setText(Stockqty+"");
//						//return;
//					}else {
						stockmap.put(itemListContent.get(position).get("product_id"), stockmap.get(itemListContent.get(position).get("product_id"))-GivenQuantity);

						TempData.RerurnProductDetails.get(position).put("quanity", s.toString());
						itemListContent.get(position).put("quantity", s.toString());
					//}
				//notifyDataSetChanged();
				}
			}
		});
		
/*		etBatch.setOnEditorActionListener(new OnEditorActionListener() {
			  
				@Override
				public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
			        ListView lv = (ListView)parent;
			        if(actionId == EditorInfo.IME_ACTION_NEXT &&
			           lv != null &&
			           position >= lv.getLastVisiblePosition() &&
			           position != itemListContent.size() - 1) {  //audit object holds the data for the adapter
			                lv.smoothScrollToPosition(position + 1);
			                lv.postDelayed(new Runnable() {
			                    public void run() {
			                        TextView nextField = (TextView)txtProductName.focusSearch(View.FOCUS_DOWN);
			                        if(nextField != null) {
			                            nextField.requestFocus();
			                        }
			                    }
			                }, 200);
			                return true;
			        }
			        return false;
				}
			});
		
		etQuantity.setOnEditorActionListener(new OnEditorActionListener() {
		  
			@Override
			public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
		        ListView lv = (ListView)parent;
		        if(actionId == EditorInfo.IME_ACTION_NEXT &&
		           lv != null &&
		           position >= lv.getLastVisiblePosition() &&
		           position != itemListContent.size() - 1) {  //audit object holds the data for the adapter
		                lv.smoothScrollToPosition(position + 1);
		                lv.postDelayed(new Runnable() {
		                    public void run() {
		                        TextView nextField = (TextView)txtProductName.focusSearch(View.FOCUS_DOWN);
		                        if(nextField != null) {
		                            nextField.requestFocus();
		                        }
		                    }
		                }, 200);
		                return true;
		        }
		        return false;
			}
		});
	
*/		
		etExpDate.setOnClickListener(new OnClickListener() {
			
			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub
				pos=position;
			    final Calendar c = Calendar.getInstance();
		        year1  = c.get(Calendar.YEAR);
		        month1 = c.get(Calendar.MONTH);
		        day1   = c.get(Calendar.DAY_OF_MONTH);

				
				Log.e("Called", "Date Picker!");
				new DatePickerDialog(context, dateListener, year1, month1,
                        day1).show();			
				
			}
		});
		
		btnNext.setOnClickListener(new OnClickListener() {
			
			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub
				
				Random rnd = new Random();
				int n = 100000 + rnd.nextInt(900000);

			if(	CheckValidation())
			{
				btnNext.setEnabled(false);
				for(int i=0;i<TempData.RerurnProductDetails.size();i++)
				{
					HashMap<String,String> dataMap=TempData.RerurnProductDetails.get(i);
	
					
					if(dataMap.get("quanity")!=null&&dataMap.get("expire_date")!=null&&dataMap.get("batch_no")!=null)
					{
					HashMap<String,String> map= new HashMap<String,String>();
					map.put("so_id", getPreference("SO"));
					map.put("market_id",TempData.MarketID );
					map.put("outlet_id",TempData.OutletID );
					map.put("challan_no",String.valueOf(n) );
					map.put("challan_date",((ParentActivity) context).getCurrentDate() );
					map.put("product_id", dataMap.get("product_id"));
					map.put("quantity", dataMap.get("quanity"));
					map.put("provide_quantity", "0");
					map.put("unit", dataMap.get("unit"));
					map.put("batch_no", dataMap.get("batch_no"));
					map.put("expire_date", dataMap.get("expire_date"));
					map.put("product_category_id", dataMap.get("product_category_id"));
					map.put("remarks", etRemarks.getText().toString());
					map.put("remarks_type", remark_id_list.get(remarkstype.getSelectedItemPosition()));
					map.put("isPushed", "0");
					map.put("isStored", "0");
					map.put("isReplaced", "0");

/*					Cursor c=db.rawQuery("SELECT *FROM ncp_returns  WHERE product_id="+dataMap.get("product_id")+" AND outlet_id='"+TempData.OutletID+"'");
					if(c.getCount()!=0)
					db.excQuery("UPDATE ncp_returns SET quantity=quantity+"+Double.parseDouble(dataMap.get("quanity"))+" WHERE product_id="+dataMap.get("product_id")+" AND outlet_id='"+TempData.OutletID+"'");
					else
*/					
					Log.e("-----------NCP-Returns--------", map.toString());
					
					db.InsertTable(map, "ncp_returns");
					
					savePreference(dataMap.get("product_id"), "");
					
					
					
					}

				}
				
				Toast.makeText(context, "Prodcut Return Successfully", 1000).show();
				
				Intent in=new Intent(context,OutleReturnNCPSOListActivity.class);
				in.putExtra("From", "NCP");
				context.startActivity(in);
				((Activity) context).finish();
				clearPref();
			}
			
			else
			Toast.makeText(context, "Enter all feild!", 1000).show();
			}
	});
		
	    	return view2;
	}
   
	
 DatePickerDialog.OnDateSetListener dateListener =  new DatePickerDialog.OnDateSetListener() {

         @Override
         public void onDateSet(DatePicker view, int selectedYear, int selectedMonth,
                 int selectedDay) {
             // TODO Auto-generated method stub
         
	            year1  = selectedYear;
	            month1 = selectedMonth;
	            day1  = selectedDay;
	            String day="",month="", MONTH="";
	            if(day1<10)
	            day="0"+String.valueOf(day1);
	            else
	            day=String.valueOf(day1);	
	            if(month1+1<10)
	            	month="0"+String.valueOf(month1+1);
	            else
	            month=String.valueOf(month1+1);
	            Log.e("day","Day"+ String.valueOf(day));
	            Log.e("month", String.valueOf(month));

	           if(month.equals("01"))
	           {
	        	   MONTH = "Jan";
	           }
	           else if(month.equals("02"))
	           {
	        	   MONTH = "Feb";
	           }
	           else if(month.equals("03"))
	           {
	        	   MONTH = "Mar";
	           }
	           else if(month.equals("04"))
	           {
	        	   MONTH = "Apr";
	           }
	           else if(month.equals("05"))
	           {
	        	   MONTH = "May";
	           }
	           else if(month.equals("06"))
	           {
	        	   MONTH = "Jun";
	           }
	           else if(month.equals("07"))
	           {
	        	   MONTH = "Jul";
	           }
	           else if(month.equals("08"))
	           {
	        	   MONTH = "Aug";
	           }
	           else if(month.equals("09"))
	           {
	        	   MONTH = "Sep";
	           }
	           else if(month.equals("10"))
	           {
	        	   MONTH = "Oct";
	           }
	           else if(month.equals("11"))
	           {
	        	   MONTH = "Nov";
	           }
	           else if(month.equals("12"))
	           {
	        	   MONTH = "Dec";
	           }
	            String date=MONTH+"-"+String.valueOf(year1).substring(2,4);
				TempData.RerurnProductDetails.get(pos).put("expire_date", date);
				itemListContent.get(pos).put("expire_date", date);
                notifyDataSetChanged();
	            
	   
	          
         }
         
         

  }; 



public boolean CheckValidation()
{

	Log.e("tanvir",TempData.RerurnProductDetails.size()+"");
	for(int i=0;i<TempData.RerurnProductDetails.size();i++)
	{
		HashMap<String,String> map=TempData.RerurnProductDetails.get(i);
		Log.e("Batch", map.get("batch_no"));
		Log.e("expire_date", map.get("expire_date"));
		Log.e("quantity", map.get("quanity"));

		if(map.get("batch_no").equalsIgnoreCase("")||map.get("expire_date").equalsIgnoreCase("")||map.get("quanity").equalsIgnoreCase(""))
			return false;
	}

   return true;
}


protected Dialog onCreateDialog(int id){
     switch(id) {
     case DATE_PICKER_ID1:
         return new DatePickerDialog(context, dateListener, year1, month1, day1);

     }
     return null;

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


	public void clearPref()
	{
		for(int i=0;i<TempData.RerurnProductDetails.size();i++)
			 savePreference(TempData.RerurnProductDetails.get(i).get("product_id"), "");
	}
	

	

}
