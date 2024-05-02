package com.arena.smc.adaper;

import java.text.DateFormat;
import java.text.DecimalFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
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
import com.arena.smc.sales.SO_ProductReturnList;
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
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.view.View.OnClickListener;
import android.view.inputmethod.EditorInfo;
import android.view.ViewGroup;
import android.webkit.WebView.FindListener;
import android.widget.ArrayAdapter;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.RatingBar;
import android.widget.SimpleCursorAdapter;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.TextView.OnEditorActionListener;

public class AdapterForProductReturnDetails extends BaseAdapter {

	// Declare Variables
	Context context;
	String SO_ID;
	ArrayList<String> product_id;
	HashMap<String,Double> stockmap;
	DatabaseHandler db;

	ArrayList<HashMap<String, String>> ItemListFromDBForDetails = new ArrayList<HashMap<String, String>>();

	public AdapterForProductReturnDetails(Context context,ArrayList<HashMap<String, String>> arraylistContent) {
		this.context = context;
		ItemListFromDBForDetails = arraylistContent;

		Log.e("ItemListFromDBForDetails----", ""+ItemListFromDBForDetails.toString());

		db=new DatabaseHandler(context);
		stockmap = new HashMap<>();
		product_id = new ArrayList<>();
		getStock();
	}
	private void getStock() {

		for (int i =0 ; i<ItemListFromDBForDetails.size(); i++){

			if (!product_id.contains(ItemListFromDBForDetails.get(i).get("product_id")))
				product_id.add(ItemListFromDBForDetails.get(i).get("product_id"));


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
		return ItemListFromDBForDetails.size();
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


		View view2 = LayoutInflater.from(parent.getContext()).inflate(R.layout.product_return_details_rows, null);
		TextView txtProductName = (TextView)view2.findViewById(R.id.txtProductName);
		TextView txtBatch = (TextView)view2.findViewById(R.id.txtBatch);
		final TextView txtExpDate = (TextView)view2.findViewById(R.id.txtExpDate);
		final TextView txtQTY = (TextView)view2.findViewById(R.id.txtQTY);
		final EditText etRetrunQuantity=(EditText)view2.findViewById(R.id.etReturnQuantity);
		final EditText etRemarks=(EditText)((Activity) context).findViewById(R.id.etRemarks);

//		Button btnDelete=(Button)view2.findViewById(R.id.btnDelete);
		final Button btnNext=(Button)((Activity) context).findViewById(R.id.btnNext);





		HashMap<String, String> mapContent = new HashMap<String, String>();
		mapContent = ItemListFromDBForDetails.get(position);
		txtProductName.setText( mapContent.get("product_name"));
		txtBatch.setText( mapContent.get("batch_no"));

		/*String expire_date="";
		if(!mapContent.get("expire_date").equals("null"))
		{
			String string = mapContent.get("expire_date");
			String[] parts = string.split("-");
			String year = parts[0]; // 004
			String month = parts[1];
			String day = parts[2];
			expire_date = month+"-"+year.substring(2, 4);
			txtExpDate.setText(expire_date);
		}*/

		String expire_date="";
		if(!mapContent.get("expire_date").equals("null"))
		{

			String ExpireDate = DateFormatedYearFirstForReturn(mapContent.get("expire_date"));

			/*String[] parts = ExpireDate.split("-");
			String day = parts[0];
			String month = parts[1];
			String year = parts[2]; // 004
			expire_date = month+"-"+year.substring(2, 4);*/
			txtExpDate.setText(ExpireDate);
		}



		txtQTY.setText(roundTwoDecimals(Double.parseDouble(mapContent.get("Stock_quantity"))));
		if (!mapContent.get("quantity").equalsIgnoreCase("0.00")) {
			etRetrunQuantity.setText(mapContent.get("quantity"));
		}else {
			etRetrunQuantity.setText("");
		}
		final String productID=mapContent.get("product_id");
//		final String product_id=mapContent.get("product_id");




		final String batch=mapContent.get("batch_no");
		final String expireDate=mapContent.get("expire_date");

		/*btnDelete.setOnClickListener(new View.OnClickListener() {

			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub
				savePreference(productID,"");
				ItemListFromDBForDetails.remove(position);
//				TempData.RerurnProductDetails.remove(position);
				notifyDataSetChanged();




			}
		});*/


		etRetrunQuantity.addTextChangedListener(new TextWatcher() {

			@Override
			public void onTextChanged(CharSequence s, int start, int before, int count) {
				// TODO Auto-generated method stub

			}

			@Override
			public void beforeTextChanged(CharSequence s, int start, int count,
										  int after) {
				// TODO Auto-generated method stub

				/*if (s.toString().length()>0){

					double GivenQuantity=Double.parseDouble(s.toString());
					stockmap.put(ItemListFromDBForDetails.get(position).get("product_id"), stockmap.get(ItemListFromDBForDetails.get(position).get("product_id"))+GivenQuantity);
				}*/


			}

			@Override
			public void afterTextChanged(Editable s) {
				// TODO Auto-generated method stub

				if(s.length()>0)//subroto
				{
					if(isDouble(s.toString()))//subroto
					{
						if(etRetrunQuantity.getText().toString().length()>0)
						{
							if(!etRetrunQuantity.getText().toString().equals("."))
							{
								double GivenQuantity=Double.parseDouble(etRetrunQuantity.getText().toString());
//					String query="SELECT sum(quantity) from so_stocks WHERE product_id='"+productID+"' and batch_no='"+batch+"' and expire_date='"+expireDate+"'";
								double Stockqty = stockmap.get(ItemListFromDBForDetails.get(position).get("product_id"));

								double givinqInallrow = getAllRowqnty(ItemListFromDBForDetails.get(position).get("product_id"),position);
								Log.e("Quantitys",GivenQuantity+"=GivenQuantity "+Stockqty+" = Stockqty "+givinqInallrow+" = givinqInallrow");


								if (GivenQuantity > (Stockqty-givinqInallrow)){

									Toast.makeText(context,"Stock Limit Exceeded",Toast.LENGTH_LONG).show();
									etRetrunQuantity.setText(Stockqty-givinqInallrow+"");
									ItemListFromDBForDetails.get(position).put("quantity",""+(Stockqty-givinqInallrow));
									return;
								}

							//stockmap.put(ItemListFromDBForDetails.get(position).get("product_id"), stockmap.get(ItemListFromDBForDetails.get(position).get("product_id"))-GivenQuantity);
								String query="SELECT sum(quantity) from so_stocks WHERE product_id='"+productID+"'";
								double StockQuantity=0;
								Cursor c=db.rawQuery(query);
								if(c!=null)
								{
									if(c.moveToFirst())
									{
										do{
											StockQuantity=Double.parseDouble(c.getString(0));
										}while(c.moveToNext());
									}
								}

								Log.e("STockQuantity:", ""+StockQuantity);
								Log.e("GivenQuantity:", ""+GivenQuantity);

								ItemListFromDBForDetails.get(position).put("quantity",""+GivenQuantity);

								Log.e("---","ItemListFromDBForDetails:"+ItemListFromDBForDetails.toString());

								double getIndexValue = getIndexValue(productID,ItemListFromDBForDetails);



								if(getIndexValue==StockQuantity)
								{
									getIndexValueFlag(productID,ItemListFromDBForDetails);
								}
								else if(getIndexValue>StockQuantity)
								{
//						etRetrunQuantity.setText(""+StockQuantity);
//						ItemListFromDBForDetails.get(position).put("quantity",""+StockQuantity);
									ItemListFromDBForDetails.get(position).put("Flag","1");
									Toast.makeText(context, "Stock limit for this produt "+StockQuantity , Toast.LENGTH_LONG).show();
								}
								else if(getIndexValue<StockQuantity)
								{
									ItemListFromDBForDetails.get(position).put("Flag","");
//						ItemListFromDBForDetails.get(position).put("quantity",""+GivenQuantity);
								}


							}
							else
							{
								ItemListFromDBForDetails.get(position).put("quantity","");
								ItemListFromDBForDetails.get(position).put("Flag","");
							}

						}
					}

				}
				else
				{
					ItemListFromDBForDetails.get(position).put("quantity",""+(0.00));
					Toast.makeText(context, "Please enter correct number format!", Toast.LENGTH_LONG).show();
//					QuantityEd.setText("");
				}


			}

		});

		etRetrunQuantity.setOnEditorActionListener(new OnEditorActionListener() {

			@Override
			public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
				ListView lv = (ListView)parent;
				if(actionId == EditorInfo.IME_ACTION_NEXT &&
						lv != null &&
						position >= lv.getLastVisiblePosition() &&
						position != ItemListFromDBForDetails.size() - 1) {  //audit object holds the data for the adapter
					lv.smoothScrollToPosition(position + 1);
					lv.postDelayed(new Runnable() {
						public void run() {
							TextView nextField = (TextView)txtExpDate.focusSearch(View.FOCUS_DOWN);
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

		btnNext.setOnClickListener(new OnClickListener() {

			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub

				Random rnd = new Random();
				int n = 100000 + rnd.nextInt(900000);

				DateFormat dateFormat = new SimpleDateFormat("MMddHHmmss");
				Calendar cal = Calendar.getInstance();
				String tempID = "RC" + getPreference("SO") + dateFormat.format(cal.getTime());


				Log.e("ItemListFromDBForDetails Size---", "" + ItemListFromDBForDetails.toString());

//				btnNext.setEnabled(false);

				double qty = 0.0;
				for (int i = 0; i < ItemListFromDBForDetails.size(); i++) {
					HashMap<String, String> dataMap = ItemListFromDBForDetails.get(i);

					Log.e("..............", "quantity: " + dataMap.get("quantity"));
					Log.e("..............", "Flag: " + dataMap.get("Flag"));
					btnNext.setEnabled(false);
					if (dataMap.get("quantity") != "") {
						qty = Double.parseDouble(dataMap.get("quantity"));

						Log.e("-----------qty--------------", "" + qty);
						HashMap<String, String> map = new HashMap<String, String>();
						map.put("so_id", getPreference("SO"));
						map.put("temp_id", tempID);
						map.put("challan_no", String.valueOf(n));
						map.put("challan_date", ((ParentActivity) context).getCurrentDate());
						map.put("product_id", dataMap.get("product_id"));
						map.put("quantity", "" + qty);
						map.put("unit", dataMap.get("unit"));
						map.put("batch_no", dataMap.get("batch_no"));
						map.put("expire_date", dataMap.get("expire_date"));
						map.put("product_category_id", dataMap.get("product_category_id"));
						map.put("remarks", etRemarks.getText().toString());
						map.put("inventory_status_id", dataMap.get("inventory_status_id"));
						map.put("so_stock_id", "");
						map.put("isPushed", "0");
						//map.put("isReplaced", "0");
						long insertedID = db.InsertTable(map, "product_returns");


						Log.e("-------******insertedID********------------", "" + insertedID);


						UpdateSOStock(dataMap.get("product_id"), "" + qty, String.valueOf(n));
							/*String UpdateQuery="UPDATE so_stocks SET quantity=quantity-"+qty+" WHERE product_id="+dataMap.get("product_id")+" AND batch_no='"+dataMap.get("batch_no")+"' AND expire_date='"+dataMap.get("expire_date")+"' AND _id=(SELECT MAX(_id) FROM so_stocks WHERE product_id="+dataMap.get("product_id")+" AND batch_no='"+dataMap.get("batch_no")+"' AND expire_date='"+dataMap.get("expire_date")+"')";
						    Log.e("update", UpdateQuery);
							db.excQuery(UpdateQuery);*/

						savePreference(dataMap.get("product_id"), "");
					}
					/* else
					 {
						 qty=0.0;
					 }*/


				}


				Toast.makeText(context, "Prodcut Return Successfully", Toast.LENGTH_LONG).show();
				Intent in = new Intent(context, SO_ProductReturnList.class);
				in.putExtra("From", "GENERAL");
				context.startActivity(in);
				((Activity) context).finish();

				clearPref();

			}


			//Log.e("Count............",""+c.getCount);

		});


		return view2;
	}

	private double getprevnumbner(double givenQuantity) {
		double doubelenuber = 0.00;
		String givenQuantitys = String.valueOf(givenQuantity);
		String [] parts = givenQuantitys.split(".");
		String numtoadd ="0.00";
		Log.e("parts",givenQuantitys);
		Log.e("parts",parts[0]+"  "+parts[1]);

		if (givenQuantity>10){
			numtoadd="";
			for (int i =0; i < parts[0].length()-1;i++){
				numtoadd=numtoadd+parts[0].charAt(i);
			}

			return (Double.parseDouble(numtoadd+"."+parts[1]));
		}

		return doubelenuber;
	}

	private double getAllRowqnty(String product_id,int position) {

		Double quantity=0.0;

		for (int i = 0 ; i < ItemListFromDBForDetails.size(); i++) {
			if (i == position) {
				continue;
			}
			if (Integer.parseInt(ItemListFromDBForDetails.get(i).get("product_id"))==Integer.parseInt(product_id)){
				Log.e("product_idTTTT",ItemListFromDBForDetails.get(i).get("quantity")+"  "+product_id+" pos"+i+"Size "+ItemListFromDBForDetails.size());
				quantity = quantity + Double.parseDouble(ItemListFromDBForDetails.get(i).get("quantity"));
		}

		}

		return quantity;
	}


	public boolean CheckValidation()
	{
		Log.e("ItemListFromDBForDetails",ItemListFromDBForDetails.toString());
		for(int i=0;i<ItemListFromDBForDetails.size();i++)
		{
			HashMap<String,String> map=ItemListFromDBForDetails.get(i);
			Log.e("quantity", map.get("quantity"));
			if(map.get("quantity").equalsIgnoreCase("0.0")||map.get("quantity").equalsIgnoreCase("0")||map.get("quantity").equalsIgnoreCase(""))
				//if(map.get("Flag").equals("1"))
				return false;
		}
		return true;
	}





	public void UpdateSOStock(String product_id,String quantity, String _ProductReturnId)
	{	Log.e("Finalquantity",quantity);
		String ProductReturnId = String.valueOf(_ProductReturnId);
		String checkAmount= "SELECT quantity,batch_no,expire_date,_id FROM so_stocks WHERE product_id= "+product_id+ " AND so_id="+getPreference("SO")+" AND quantity > 0 Order By batch_no, expire_date";
		Log.e("checkAmount1", checkAmount);
		Cursor cursor=db.rawQuery(checkAmount);
		double SellQuantity= Double.parseDouble(quantity);

		if(cursor!=null)
		{
			if(cursor.moveToFirst())
			{
				do{

					Log.e("Stock Amount1:", cursor.getString(0));

					double StrockQuantity= cursor.getDouble(0);
					Log.e("Finalquantity2",cursor.getString(0)+"  tttt  "+cursor.getDouble(0));
					int _id = Integer.parseInt(cursor.getString(3));



					double consumedQuantity = 0.0;

					if(SellQuantity!=0)
					{
						String UpdateQunatity="";
						if(StrockQuantity>=SellQuantity)
						{
							UpdateQunatity=String.valueOf(StrockQuantity-SellQuantity);
							consumedQuantity = SellQuantity;
							SellQuantity=0;

						}
						else
						{
							UpdateQunatity=String.valueOf("0");
							SellQuantity=SellQuantity-StrockQuantity;
							consumedQuantity = StrockQuantity;

						}


						Log.e("----------product_return_id--------  ", ProductReturnId+"  -----so_stock_id-------"+_id);


						HashMap<String,String> map= new HashMap<String,String>();
						map.put("quantity", ""+consumedQuantity);
						map.put("product_return_id", ProductReturnId);
						map.put("so_stock_id", ""+_id);
						db.InsertTable(map, "product_return_so_stock");
						map.clear();

						String UpdateProductReturnQuery="UPDATE product_returns SET so_stock_id='"+_id+"' WHERE product_id='"+product_id+"'";
						Log.e("----","UpdateProductReturnQuery: "+UpdateProductReturnQuery);
						db.excQuery(UpdateProductReturnQuery);
						Log.e("UpdateQunatity",UpdateQunatity);




						String update="UPDATE so_stocks SET quantity="+ParentActivity.UpdateVanQuntityMinus(consumedQuantity,StrockQuantity,product_id,db)+" WHERE product_id="+product_id+ " AND so_id="+getPreference("SO")+" AND _id="+_id;
						Log.e("update", update);
						db.excQuery(update);



					}



//       		   getIndexValueQunatity(product_id,ItemListFromDBForDetails,_id);

				}while(cursor.moveToNext());
			}
		}
		cursor.close();
		Cursor cursor1=db.rawQuery(checkAmount);

		if(cursor1!=null)
		{
			if(cursor1.moveToFirst())
			{
				do{
					Log.e("Current Stock:", cursor1.getString(0));

				}while(cursor1.moveToNext());
			}
		}

		cursor1.close();

	}

	private boolean isFractionSlabExsist(String product_id) {

		Cursor c = db.rawQuery("select sales_qty from product_fraction_slab where use_for_sale=1 and product_id='"+product_id+"'");
		if (c!=null && c.getCount()>0){

			return true;

		}else {

			return false;
		}

	}
	private String UpdateVanQuntity(double sellQuantity, double strockQuantity,String product_id) {
		Log.e("totalSell",sellQuantity+" = sellQuantity"+"strockQuantity="+strockQuantity);
		double remaindersell,remainderstock,totalSell,totalStock;
		double baseUnit =0.00,baseUnitF =0.00;
		String UpdateQunatity="";
		DecimalFormat df = new DecimalFormat("#.##");
		Cursor c1 = db.rawQuery("select qty_in_base from products where product_id='"+product_id+"'");
		c1.moveToFirst();
		if (c1!=null && c1.getCount()>0 ){

			baseUnit = c1.getDouble(0);
		}

		if(sellQuantity==Math.floor(sellQuantity)){

			totalSell = sellQuantity* baseUnit;

			totalSell = Math.round(totalSell);
			Log.e("totalSell",totalSell+"");


		}else {



			if (isFractionSlabExsist(product_id)){
				remaindersell = sellQuantity - Math.floor(sellQuantity);

				remaindersell = Double.parseDouble(df.format(remaindersell));
				Cursor c2 = db.rawQuery("select base_qty from product_fraction_slab where product_id='"+product_id+"' and sales_qty='"+remaindersell+"'");
				Log.e("totalSellquery","select base_qty from product_fraction_slab where product_id='"+product_id+"' and sales_qty='"+remaindersell+"'");
				c2.moveToFirst();
				if (c2!=null && c2.getCount()>0 ){

					baseUnitF = c2.getDouble(0);
				}

				totalSell =( Math.floor(sellQuantity)*baseUnit)+ baseUnitF;

				totalSell = Math.round(totalSell);


			}else {

				totalSell = sellQuantity* baseUnit;
				Log.e("remaindersell",sellQuantity+" baseUnit="+baseUnit+ "remaindersell "+totalSell);
				totalSell = Math.round(totalSell);

			}





		}

		Log.e("updateqtynewtinbefore","baseUnit="+baseUnit+" "+"UpdateQunatity ="+UpdateQunatity+" strockQuantity ="+ strockQuantity+" totalSell="+totalSell);

		totalStock = strockQuantity* baseUnit;
		totalStock = Math.round(totalStock);


		if(totalSell!=0)
		{

			if(totalStock>=totalSell)
			{
				UpdateQunatity=String.valueOf(totalStock-totalSell);


			}
			else
			{
				UpdateQunatity=String.valueOf("0");
				totalSell=totalSell-totalStock;

			}



		}
		Log.e("updateqtynewtin",baseUnit+" "+"UpdateQunatity ="+UpdateQunatity+" totalStock ="+ totalStock+" totalSell="+totalSell+"baseUnit="+baseUnit);
		Log.e("updateqtynew",(ParentActivity.SpecialroundTwoDecimals((Double.parseDouble(UpdateQunatity)/baseUnit)+"")));

		return (ParentActivity.SpecialroundTwoDecimals((Double.parseDouble(UpdateQunatity)/baseUnit)+""))+"";
	}
	double getIndexValue(String value,ArrayList<HashMap<String,String>> orderList){
		double Qty = 0;
		for(int i=0;i<orderList.size();i++)
		{
			HashMap<String,String> map=orderList.get(i);
			Log.e("PRODUCT_ID", map.get("product_id"));
			if(map.get("product_id").equalsIgnoreCase(value))
				if(!map.get("quantity").equals(""))
					Qty=Qty+Double.parseDouble(map.get("quantity"));
		}

		return Qty;
	}

	public void getIndexValueFlag(String value,ArrayList<HashMap<String,String>> orderList){

		for(int i=0;i<orderList.size();i++)
		{
			HashMap<String,String> map=orderList.get(i);
			Log.e("flag", map.get("product_id"));
			if(map.get("product_id").equalsIgnoreCase(value))
				ItemListFromDBForDetails.get(i).put("Flag","");
		}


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
		for(int i=0;i<ItemListFromDBForDetails.size();i++)
			savePreference(ItemListFromDBForDetails.get(i).get("product_id"), "");
	}



	public String DateFormatedYearFirst(String oldDateString)
	{
		final String OLD_FORMAT = "yyyy-mm-dd";
		final String NEW_FORMAT = "dd-MMM-yyyy";
		Date d = null;

		// August 12, 2010
//		String oldDateString = "12/08/2010";
		String newDateString;

		SimpleDateFormat sdf = new SimpleDateFormat(OLD_FORMAT);

		try {
			d = sdf.parse(oldDateString);
		} catch (ParseException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		sdf.applyPattern(NEW_FORMAT);
		newDateString = sdf.format(d);

		return newDateString;

	}

	public String DateFormatedYearFirstForReturn(String oldDateString)
	{
		final String OLD_FORMAT = "yyyy-MM-dd";
		final String NEW_FORMAT = "MMM-yy";
		Date d = null;

		// August 12, 2010
//		String oldDateString = "12/08/2010";
		String newDateString;

		SimpleDateFormat sdf = new SimpleDateFormat(OLD_FORMAT);

		try {
			d = sdf.parse(oldDateString);
		} catch (ParseException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		sdf.applyPattern(NEW_FORMAT);
		newDateString = sdf.format(d);

		return newDateString;

	}


	public void getIndexValueQunatity(String value,ArrayList<HashMap<String,String>> orderList, int  ID){

		/*for(int i=0;i<orderList.size();i++)
		{
			HashMap<String,String> map=orderList.get(i);
			Log.e("flag", map.get("product_id"));
			if(map.get("product_id").equalsIgnoreCase(value))
				ItemListFromDBForDetails.get(i).put("Flag","");*/


		double qty=0.0;
		for(int i=0;i<orderList.size();i++)
		{
			HashMap<String,String> dataMap=orderList.get(i);

			Log.e("..............", "quantity: "+dataMap.get("quantity"));
			Log.e("..............", "Flag: "+dataMap.get("Flag"));



			if(!dataMap.get("quantity").equals("") && dataMap.get("product_id").equalsIgnoreCase(value))
			{
				qty = qty+Double.parseDouble(dataMap.get("quantity"));

			}






			if(dataMap.get("quantity").equals("") && dataMap.get("product_id").equalsIgnoreCase(value))
			{


				double Stock_quantity = Double.parseDouble(dataMap.get("Stock_quantity"))-qty;

				String update="UPDATE so_stocks SET quantity="+roundTwoDecimals(Stock_quantity)+" WHERE product_id="+dataMap.get("product_id")+ " AND so_id="+getPreference("SO")+" AND _id="+ID;
				Log.e("update", update);
				db.excQuery(update);

				savePreference( dataMap.get("product_id"), "");
			}
		}

//		}


	}



	public String roundTwoDecimals(double d)
	{
		Log.e("tEST:", String.format("%.2f", d));
		Log.e("Double:", String.valueOf(d));
		Log.e("Modulus:", String.valueOf(d%1));

		return String.format("%.2f", d);
	}

	public boolean isDouble(String value) {
		try {
			Double.parseDouble(value);
			return true;
		} catch (NumberFormatException e) {
			return false;
		}
	}
}
