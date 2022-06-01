package com.arena.smc.adaper;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.os.AsyncTask;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.arena.smc.sales.Constants;
import com.arena.smc.sales.JsonParse;
import com.arena.smc.sales.R;
import com.arena.smc.util.URL;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;

public class AdapterForStockDifference extends BaseAdapter {

	// Declare Variables
	Context context;
	String SO_ID;
    ProgressDialog pDialog;
    String storeId,soId,dateTime,productId,webstock,appstock,physicalstore;
	ArrayList<HashMap<String, String>> itemListContent = new ArrayList<HashMap<String, String>>();
	HashMap<String, String> mapContent;
	String productid;
	String physcialstore;
	String macId;
	String macnumber;
	String CurrentDate;
	String response;
	JSONObject ob = new JSONObject();
	JSONArray arrJson = new JSONArray();
	JSONObject ob1 = new JSONObject();
	URL URL;
	LayoutInflater mInlfater;
	String  phystore;
    Double physicalstock;
	public AdapterForStockDifference(Context context, ArrayList<HashMap<String, String>> arraylistContent) {
		this.context = context;
		mInlfater = LayoutInflater.from(context);
		itemListContent = arraylistContent;
		URL = new URL(context);
		Log.e("itemlistcontent", String.valueOf(itemListContent.size()));
	}

	@Override
	public int getCount() {
		return itemListContent.size();
	}

	@Override
	public Object getItem(int position) {
		return null;
		//return position;
	}
	@Override
	public int getViewTypeCount() {

		return getCount();
	}

	@Override
	public int getItemViewType(int position) {

		return position;
	}

	
	@Override
	public long getItemId(int position) {
		return position;
	}

	public View getView(final int position, View convertView, final ViewGroup parent) {


		final ViewHolder holder;
		if(convertView ==null)
		{
			convertView = mInlfater.inflate(R.layout.difference_between_app_web_row,null);
			holder = new ViewHolder();
			holder.productname = (TextView)convertView.findViewById(R.id.ProductNametxt);
			holder.webqty = (TextView)convertView.findViewById(R.id.webQtytxt);
			holder.appqty = (TextView)convertView.findViewById(R.id.appQtytxt);
			holder.difference = (TextView)convertView.findViewById(R.id.differencetxt);
			holder.physicalqty = (EditText)convertView.findViewById(R.id.physical_stock);
            holder.linearLayout = (LinearLayout) convertView.findViewById(R.id.editLinear);
			holder.save=(Button)((Activity) context).findViewById(R.id.SaveButton);
			convertView.setTag(holder);
		}
		else
		{
			holder =(ViewHolder) convertView.getTag();
		}
		/*
		View view2 = LayoutInflater.from(parent.getContext()).inflate(R.layout.difference_between_app_web_row, null);

		*/
		
		mapContent = new HashMap<String, String>();
		mapContent = itemListContent.get(position);
		productId = mapContent.get("product_id");
		holder.productname.setText( mapContent.get("product_name"));
		holder.webqty.setText( mapContent.get("web_qty"));
		holder.appqty.setText( mapContent.get("app_qty"));
		holder.difference.setText(mapContent.get("difference"));

		final double diff = Double.parseDouble(holder.difference.getText().toString());
		Log.e("diff", String.valueOf(diff));
		if(diff!=0){
			holder.productname.setBackgroundColor(context.getResources().getColor(R.color.light_yellow));
			holder.webqty.setBackgroundColor(context.getResources().getColor(R.color.light_yellow));
			holder.appqty.setBackgroundColor(context.getResources().getColor(R.color.light_yellow));
			holder.difference.setBackgroundColor(context.getResources().getColor(R.color.light_yellow));
			holder.linearLayout.setBackgroundColor(context.getResources().getColor(R.color.light_yellow));
		}else{

		}

		physicalstore = mapContent.get("physical_store");
		storeId = mapContent.get("store_id");
		soId = mapContent.get("so_id");
		macId = mapContent.get("mac");

		Log.e("storeId",storeId+"soid"+soId+"prdid"+productId+"webqty"+mapContent.get("web_qty")+"appqty"+mapContent.get("app_qty"));

		holder.physicalqty.addTextChangedListener(new TextWatcher() {
			@Override
			public void beforeTextChanged(CharSequence s, int start, int count, int after) {
			}

			@Override
			public void onTextChanged(CharSequence s, int start, int before, int count) {

			}

			@Override
			public void afterTextChanged(Editable s) {
				if(s.length()>0){
					if(holder.physicalqty.getText().toString().length()>0){
						phystore = holder.physicalqty.getText().toString();
						physicalstore = phystore;
						physicalstock = Double.parseDouble(holder.physicalqty.getText().toString());
						Log.e("physical_stock",""+physicalstock);
						itemListContent.get(position).put("so_id",soId);
						itemListContent.get(position).put("store_id",storeId);
						itemListContent.get(position).put("mac",macId);
						//itemListContent.get(position).put("product_id",productId);
						itemListContent.get(position).put("web_qty",holder.webqty.getText().toString());
						itemListContent.get(position).put("app_qty",holder.appqty.getText().toString());
						itemListContent.get(position).put("physical_store",physicalstore);
						itemListContent.get(position).put("difference",holder.difference.getText().toString());

						String diffs = holder.difference.getText().toString();
						Log.e("diffs",diffs);
					}

				}

			}
		});


		holder.physicalqty.setOnFocusChangeListener(new View.OnFocusChangeListener() {
			@Override
			public void onFocusChange(View v, boolean hasFocus) {

				Log.e("value_holder_phy",holder.physicalqty.getText().toString());
				String physicalqty_for_checking= holder.physicalqty.getText().toString();
				if (!hasFocus) {

					if(!physicalqty_for_checking.equalsIgnoreCase("")){
						Log.e("difference0", String.valueOf(diff));
						holder.productname.setBackgroundColor(context.getResources().getColor(R.color.selected_light_blue));
						holder.webqty.setBackgroundColor(context.getResources().getColor(R.color.selected_light_blue));
						holder.appqty.setBackgroundColor(context.getResources().getColor(R.color.selected_light_blue));
						holder.difference.setBackgroundColor(context.getResources().getColor(R.color.selected_light_blue));
						holder.linearLayout.setBackgroundColor(context.getResources().getColor(R.color.selected_light_blue));

					}
					else if(diff!=0 ){
						Log.e("difference0", String.valueOf(diff));
						holder.productname.setBackgroundColor(context.getResources().getColor(R.color.light_yellow));
					    holder.webqty.setBackgroundColor(context.getResources().getColor(R.color.light_yellow));
					    holder.appqty.setBackgroundColor(context.getResources().getColor(R.color.light_yellow));
					    holder.difference.setBackgroundColor(context.getResources().getColor(R.color.light_yellow));
						holder.linearLayout.setBackgroundColor(context.getResources().getColor(R.color.light_yellow));

					}else {
						holder.productname.setBackgroundColor(context.getResources().getColor(R.color.White));
						holder.webqty.setBackgroundColor(context.getResources().getColor(R.color.White));
						holder.appqty.setBackgroundColor(context.getResources().getColor(R.color.White));
						holder.difference.setBackgroundColor(context.getResources().getColor(R.color.White));
						holder.linearLayout.setBackgroundColor(context.getResources().getColor(R.color.White));

					}
//
//			      ColorDrawable cd = (ColorDrawable) holder.difference.getBackground();
//					int colorCode = cd.getColor();
//					if(colorCode==-10856593){
//						holder.productname.setBackgroundColor(context.getResources().getColor(R.color.ash));
//						holder.webqty.setBackgroundColor(context.getResources().getColor(R.color.ash));
//						holder.appqty.setBackgroundColor(context.getResources().getColor(R.color.ash));
//						holder.difference.setBackgroundColor(context.getResources().getColor(R.color.ash));
//						holder.linearLayout.setBackgroundColor(context.getResources().getColor(R.color.ash));
//					}else {
					//}
					//Log.e("colorcode", String.valueOf(colorCode));

				}else{
					holder.productname.setBackgroundColor(context.getResources().getColor(R.color.selected_light_blue));
					holder.webqty.setBackgroundColor(context.getResources().getColor(R.color.selected_light_blue));
					holder.appqty.setBackgroundColor(context.getResources().getColor(R.color.selected_light_blue));
					holder.difference.setBackgroundColor(context.getResources().getColor(R.color.selected_light_blue));
					holder.linearLayout.setBackgroundColor(context.getResources().getColor(R.color.selected_light_blue));
				}
			}
		});


		holder.save.setOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View v) {

				holder.save.setEnabled(false);
				//Toast.makeText(context, "called", Toast.LENGTH_SHORT).show();
				//SaveData tsk = new SaveData();
				//tsk.execute();


				Log.e("itemconten_size", String.valueOf(itemListContent.size()));

				for (int i = 0; i < itemListContent.size(); i++) {
					HashMap<String, String> dataMap = itemListContent.get(i);
					String physicalstock = dataMap.get("physical_store");
					String diff = dataMap.get("difference");
					Log.e("physs",physicalstock);
					Log.e("differencess",diff);
				}
				Log.e("itemconten_size", String.valueOf(itemListContent.size()));
				new AlertDialog.Builder(context)
							.setTitle("Sending physical stock")
							.setMessage("Are you sure you want to send?")

							// Specifying a listener allows you to take an action before dismissing the dialog.
							// The dialog is automatically dismissed when a dialog button is clicked.
							.setPositiveButton(android.R.string.yes, new DialogInterface.OnClickListener() {
								public void onClick(DialogInterface dialog, int which) {
									new SaveData().execute();
								}
							})

							// A null listener allows the button to dismiss the dialog and take no further action.
							.setNegativeButton(android.R.string.no, null)
							.setIcon(android.R.drawable.ic_dialog_alert)
							.show();
			}
		});

		return convertView;
	}

	static class ViewHolder
	{
		EditText physicalqty;
		TextView productname,appqty,webqty,difference;
		Button save;
		LinearLayout linearLayout;
	}

	class SaveData extends AsyncTask<String, String, String> {
		@Override
		protected void onPreExecute() {
			super.onPreExecute();

			pDialog = new ProgressDialog(context);
			pDialog.setMessage("Please wait.....");
			pDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
			pDialog.setIndeterminate(false);
			pDialog.setCancelable(false);
			pDialog.show();
		}


		@Override
		protected String doInBackground(String... args) {

			String url = URL.GET_SO_STOCK_CHECK_DATA_FROM_APPS;

			Log.e("url", url);


			for (int i = 0; i < itemListContent.size(); i++) {
				HashMap<String, String> dataMap = itemListContent.get(i);
				double difference = Double.parseDouble(dataMap.get("difference"));
				if (!dataMap.get("physical_store").equals("") || difference!=0) {

					JSONObject ob2 = new JSONObject();

					productid = dataMap.get("product_id");
					storeId = dataMap.get("store_id");
					soId = dataMap.get("so_id");
					macnumber = dataMap.get("mac");
					appstock = dataMap.get("app_qty");
					webstock = dataMap.get("web_qty");
					physcialstore = dataMap.get("physical_store");
					Log.e("storeId", "message:-" + "storeId" + storeId + "soid" + soId + "appstock" + appstock + "webstock" + webstock + "physicalstore" + physcialstore + "productid" + productid);

					DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
					Date date = new Date();
					CurrentDate = dateFormat.format(date);

					try {

						ob2.put("product_id", productid);
						ob2.put("web_stock", webstock);
						ob2.put("app_stock", appstock);
						ob2.put("physical_stock", physcialstore);


						ob1.put("current_datetime", CurrentDate);
						ob1.put("so_id", soId);
						ob1.put("store_id", storeId);
						ob1.put("mac", macnumber);
						arrJson.put(ob2);

						pDialog.dismiss();
					} catch (JSONException e) {
						// TODO Auto-generated catch block
						e.printStackTrace();
					}
				}

				//Log.e("ob",ob1.toString());
			}

			try {
				ob.put("list", ob1);
				ob.put("details", arrJson);

				response = JsonParse.makeServiceCall(url, ob.toString());
				Log.e("list", ob.toString());
			} catch (JSONException e) {
				e.printStackTrace();
			}


			return null;
		}

		@Override
		protected void onPostExecute(String file_url) {


			((Activity) context).runOnUiThread(new Runnable() {
				@Override public void run() {

					Log.e("response_SO_STOCK", response);

					try {

						if (response != null) {
							JSONObject jsonObj = new JSONObject(response);
							JSONObject status = jsonObj.getJSONObject("status");
							if (status.getString("status").equalsIgnoreCase("1")) {
								//db.excQuery("UPDATE ncp_returns SET isStored=1");
								Toast.makeText(context, "Sended..", Toast.LENGTH_SHORT).show();
								pDialog.dismiss();
							}

						}


					} catch (Exception e) {
						pDialog.dismiss();
						Toast.makeText(context, Constants.SERVER_MESSAGE, Toast.LENGTH_LONG).show();
					}

				}
			});
		}
	}


   
	public ArrayList<HashMap<String,String>> TakenQuantity(){
		return itemListContent;
		
	}




	
	

	

}
