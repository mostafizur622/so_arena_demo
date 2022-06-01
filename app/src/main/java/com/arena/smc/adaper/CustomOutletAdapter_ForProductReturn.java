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

import com.arena.smc.sales.Doctor_Visit_Add;
import com.arena.smc.sales.LoginActivity;
import com.arena.smc.sales.ProductReturnNCPDetailsActivity;
import com.arena.smc.sales.R;
import com.arena.smc.sales.SO_AddVehicleStoctDetailsActivity;
import com.arena.smc.sales.SO_ProductReturnActivity;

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

public class CustomOutletAdapter_ForProductReturn extends BaseAdapter {

	// Declare Variables
	Context context;
	String SO_ID;

	ArrayList<HashMap<String, String>> itemListContent = new ArrayList<HashMap<String, String>>();
	public CustomOutletAdapter_ForProductReturn(Context context,ArrayList<HashMap<String, String>> arraylistContent) {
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

		View view2 = LayoutInflater.from(parent.getContext()).inflate(R.layout.product_return_for_so_row, null);
		TextView ProductNametxt = (TextView)view2.findViewById(R.id.ProductNametxt);
		TextView BatchNotxt = (TextView)view2.findViewById(R.id.BatchNotxt);
		TextView Unittxt = (TextView)view2.findViewById(R.id.Unittxt);
		EditText QuantityEdTxt = (EditText)view2.findViewById(R.id.QuantityEdTxt);
		ImageView ActionBtn = (ImageView)view2.findViewById(R.id.ActionBtn12);



		/*rmap.put("product_id", _product_id);
		rmap.put("product_name", _product_name);
		rmap.put("quantity", _quantity);
		rmap.put("batch_no", _batch_no);
		rmap.put("unit", _unit);*/

		HashMap<String, String> mapContent = new HashMap<String, String>();
		
		final String product_name12 =mapContent.get("product_name");
		mapContent = itemListContent.get(position);
		ProductNametxt.setText(mapContent.get("product_name"));
		BatchNotxt.setText(mapContent.get("batch_no"));
		Unittxt.setText(mapContent.get("unit"));
		QuantityEdTxt.setText(mapContent.get("quantity"));
		final String productID =mapContent.get("product_id");

		ActionBtn.setOnClickListener(new OnClickListener() {

			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub

				Log.e("RRRRRRRRRRRRRRRRRR", "RRRRRRRRRRRRRRRRRRR "+productID);
				//				LoginActivity.myDB.execSQL("DELETE FROM product_return_table where product_id = "+"'"+productID+"'");
				LoginActivity.myDB.execSQL("DELETE FROM product_return_table where product_id="+"'"+productID+"'");
				Toast.makeText(context, product_name12+" has deleted successfully", Toast.LENGTH_LONG).show();

				Intent idn = new Intent(context, SO_ProductReturnActivity.class);
				context.startActivity(idn);
				((Activity)context).finish();
			}
		});


		return view2;
	}











}
