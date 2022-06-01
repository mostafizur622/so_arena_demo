package com.arena.smc.sales;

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
import com.arena.smc.sales.OutletAccountActivity;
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
import android.widget.AdapterView;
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
import android.widget.AdapterView.OnItemSelectedListener;

public class ProductNameForAddVehicleDeatils extends BaseAdapter {

	// Declare Variables
	Context context;
	public static SQLiteDatabase myDB;
	String SO_ID;

	ArrayList<HashMap<String, String>> itemListContent = new ArrayList<HashMap<String, String>>();

	ArrayList<String> BatchNo=new ArrayList<String>();
	//	ArrayList<String> ThanaName=new ArrayList<String>();
	String _BatchNo;


	ArrayList<String> ExpireDate=new ArrayList<String>();
	ArrayList<String> FullExpireDate=new ArrayList<String>();
	//	ArrayList<String> MarketName=new ArrayList<String>();
	String _ExpireDate,_FullExpireDate;

	TextView txtBatchNo,txtexpireDate;
	
	EditText QuantityEdTxt;


	//	HomeProjectListAdapter featuredProjectsListAdapter;




	public ProductNameForAddVehicleDeatils(Context context,ArrayList<HashMap<String, String>> arraylistContent, String _SO_ID) {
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
		View view2 = LayoutInflater.from(parent.getContext()).inflate(R.layout.so_add_vehicle_stock_details_row, null);

		TextView NameTv = (TextView)view2.findViewById(R.id.ProductNametxt);
		 EditText QuantityEd = (EditText)view2.findViewById(R.id.QuantityEdTxt);
		ImageView ActionBtn = (ImageView)view2.findViewById(R.id.ActionBtn);

		txtBatchNo = (TextView)view2.findViewById(R.id.txtBatchNo);
		txtexpireDate = (TextView)view2.findViewById(R.id.txtexpireDate);



		HashMap<String, String> mapContent = new HashMap<String, String>();

		mapContent = itemListContent.get(position);


		final String product_name= mapContent.get("products_name");
		final String Quantity= mapContent.get("quantity");
		final String product_id= mapContent.get("product_id");

		NameTv.setText(product_name);
		QuantityEd.setText(Quantity);
		txtBatchNo.setText(mapContent.get("batch_no"));
		txtexpireDate.setText(mapContent.get("expire_date"));
		
		
     


		ActionBtn.setOnClickListener(new OnClickListener() {

			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub
				
				itemListContent.remove(position);
				notifyDataSetChanged();

			}
		});

		QuantityEd.addTextChangedListener(new TextWatcher() {

			public void afterTextChanged(Editable s) {

				
				if(s.toString().length()>0)
				{
                HashMap<String,String> map=TempData.VehicalList.get(position);
                map.put("outlet_id", map.get("outlet_id"));
                map.put("so_id", map.get("so_id"));
                map.put("products_id", map.get("products_id"));
                map.put("products_name", map.get("products_name"));
                map.put("products_code", map.get("products_code"));
                map.put("project_type_id", map.get("project_type_id"));
                map.put("stock_amount", map.get("stock_amount"));
                map.put("unit", map.get("unit"));
                map.put("stock_date", map.get("stock_date"));
                map.put("batch_no", map.get("batch_no"));
                map.put("expire_date", map.get("expire_date"));
                map.put("current_inventory_id", map.get("current_inventory_id"));
                map.put("quantity",  s.toString());
				
				itemListContent.set(position, map);
				notifyDataSetChanged();
				}
			}

			public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

			public void onTextChanged(CharSequence s, int start, int before, int count) {

/*				String Quantity = s.toString();
				Log.e("EEEEEEEEEEEEEEEE", "EEEEEEEEEEEEEEEEEEEEEEEEE"+ s.toString());

				LoginActivity.myDB.execSQL("UPDATE product_for_add_vehicle_table SET product_quantity = "+"'"+Quantity+"'"+" WHERE product_id = "+"'"+product_id+"'");

*/			}
		});
		
		
	


		return view2;
	}



	public ArrayList<HashMap<String, String>> getArrayList() {
		// TODO Auto-generated method stub
		TempData.VehicalList=itemListContent;
		return itemListContent;
		
		
	}



}
