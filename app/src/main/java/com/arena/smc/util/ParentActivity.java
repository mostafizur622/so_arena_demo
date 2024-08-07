package com.arena.smc.util;




import static com.arena.smc.util.TempData.MIN_ORDER_NUMBER;

import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.SharedPreferences.Editor;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Color;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.PersistableBundle;
import android.preference.PreferenceManager;
import android.text.Spannable;
import android.text.SpannableStringBuilder;
import android.text.style.ForegroundColorSpan;
import android.util.Log;
import android.view.Window;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.arena.smc.sales.DatabaseHandler;
import com.arena.smc.sales.GPSTracker;
import com.arena.smc.sales.JsonParse;
import com.arena.smc.sales.LoginActivity;
import com.arena.smc.sales.R;
import com.arena.smc.sales.SalesOrderDetailsActivity;

import org.apache.commons.net.ntp.NTPUDPClient;
import org.apache.commons.net.ntp.TimeInfo;
import org.json.JSONException;
import org.json.JSONObject;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.InetAddress;
import java.text.DateFormat;
import java.text.DecimalFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ParentActivity extends AppCompatActivity {
	public static SQLiteDatabase myDB;
	public ProgressDialog pDialog;
	DatabaseHandler db;
	String dateTag = "Date";
	String IsTryTOFake = "try_to_fake";
	String NO_PREFERENCE = "NO PREFERENCE";
	AlertDialog progressDialog;
	AlertDialog.Builder builder;


	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		db = new DatabaseHandler(this);




	}

	@Override
	protected void onResume() {
		super.onResume();
		getServerDateTime();
	}
	public void getServerDateTime()  {

		if (isInternetOn(this))
		{
			/*JSONObject object = null;
			try {
				object = new JSONObject().put("mac", getPreference("mac")).put(IsTryTOFake,getPreference(IsTryTOFake));
			} catch (JSONException e) {
				throw new RuntimeException(e);
			}
			api.getTimeDate(convertTORequestdata(object)).enqueue(new Callback<String>() {
				@Override
				public void onResponse(Call<String> call, Response<String> response) {
					try {
						savePreference(dateTag,new JSONObject(response.body()).getString("date"));
						savePreference(IsTryTOFake,"0");
						showPrintDailog();
					} catch (JSONException e) {
						throw new RuntimeException(e);
					}
				}

				@Override
				public void onFailure(Call<String> call, Throwable throwable) {

				}
			});*/
			new GetTimeDate().execute();
		}else {
			showPrintDailog();
		}
	}

	private void showPrintDailog() {

		if (getPreference(dateTag).equalsIgnoreCase(NO_PREFERENCE)){
			return;
		}
		if (!getCurrentDate().equalsIgnoreCase(getPreference(dateTag))) {
			Log.e("dateSpookyes",getCurrentDate()+" "+getPreference(dateTag));
			savePreference(IsTryTOFake,"1");
			if (builder==null) {
				builder = new AlertDialog.Builder(this)
						.setIcon(R.drawable.alert)
						.setTitle("Warning")
						.setMessage("Device date is wrong.")
						.setCancelable(false);
			}
			if (progressDialog==null)
				progressDialog = builder.create();
			if (!progressDialog.isShowing()){
				progressDialog.show();
			}
		}else {
			Log.e("dateSpookNO",getCurrentDate()+" "+getPreference(dateTag));
			if (progressDialog!=null)
				if (progressDialog.isShowing()){
					progressDialog.dismiss();
				}
		}

	}
	public static  boolean isInternetOn(Context context) {
		ConnectivityManager connec =  (ConnectivityManager)context.getSystemService(Context.CONNECTIVITY_SERVICE);
		if ((connec.getNetworkInfo(0).getState() == NetworkInfo.State.CONNECTED) ||
				(connec.getNetworkInfo(0).getState() == NetworkInfo.State.CONNECTING) ||
				(connec.getNetworkInfo(1).getState() == NetworkInfo.State.CONNECTING) ||
				(connec.getNetworkInfo(1).getState() == NetworkInfo.State.CONNECTED)) {

			return true;
		} else if ( connec.getNetworkInfo(0).getState() == NetworkInfo.State.DISCONNECTED ||  connec.getNetworkInfo(1).getState() == NetworkInfo.State.DISCONNECTED  ) {

			return false;
		}
		return false;
	}


	public ArrayList<HashMap<String, String>> reOrder(ArrayList<HashMap<String, String>> hashArray) {



		db = new DatabaseHandler(this);
		Log.e("hashArray", hashArray.toString());
		ArrayList<Double> order = new ArrayList<Double>();
		ArrayList<Double> orderWithID = new ArrayList<Double>();
		ArrayList<HashMap<String, String>> reOrderList = new ArrayList<HashMap<String, String>>();
		reOrderList.clear();
		for (int i = 0; i < hashArray.size(); i++) {
			db.getReadableDatabase();
			String query = "SELECT product_order FROM products WHERE product_id='" + hashArray.get(i).get("product_id") + "'";
			Cursor c = db.rawQuery(query);
			if (c != null) {
				if (c.moveToFirst()) {
					do {
						order.add(c.getDouble(0));
						Log.e(".....ORDER CODE........", " "+c.getDouble(0));
						orderWithID.add(c.getDouble(0));

					} while (c.moveToNext());
				}
			}

			c.close();
			db.close();
		}
		double[] orderArray = new double[order.size()];
		for (int i = 0; i < order.size(); i++) {
			orderArray[i] = order.get(i);
			Log.e("orderWithID orderARRAY:", "" + orderArray[i]);
		}
		Arrays.sort(orderArray);

		Log.e("hashArray", hashArray.toString());
		Log.e("hashArray Length:", "" + hashArray.size());


		Log.e("orderArray Length:", "" + orderArray.length);
		Log.e("orderWithID Length:", "" + orderWithID.size());
		Log.e("orderWithID ARRAY:", "" + orderWithID.toString());


		for (int i = 0; i < orderWithID.size(); i++) {
			int pos = orderWithID.indexOf(orderArray[i]);
			Log.e("OrderArray", "" + orderArray[i]);
			Log.e("POSITION", "" + pos);
			reOrderList.add(hashArray.get(pos));
		}

		Log.e("RETURN_LIST:", reOrderList.toString());
		return reOrderList;

		//return hashArray;	

	}

	public static boolean isFractionSlabExsist(String product_id, String fraction ,DatabaseHandler db) {

		Cursor c = db.rawQuery("select base_qty from product_fraction_slab where product_id='"+product_id+"' and sales_qty='"+fraction+"' and use_for_sale='1'");
		if (c != null && c.getCount() > 0) {

			return true;

		} else {

			return false;
		}

	}

	public boolean checkMemo() {

		Cursor count = db.rawQuery("Select count(_id) from memos where isPushed='0'");

		count.moveToFirst();

		int push_count = Integer.parseInt(getPreference(MIN_ORDER_NUMBER));

		if (push_count==0){
			return false;
		}

		if (count.getInt(0)>=push_count){
			return true;
		}

		return false;
	}

	public static String UpdateVanQuntityMinus(double sellQuantity, double strockQuantity, String product_id, DatabaseHandler db) {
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
		if (baseUnit!=1) {
		if(sellQuantity==Math.floor(sellQuantity)) {

			totalSell = sellQuantity * baseUnit;

			totalSell = Math.round(totalSell);
			Log.e("totalSell", totalSell + "");
		}


		else {


			remaindersell = sellQuantity - Math.floor(sellQuantity);
			if (isFractionSlabExsist(product_id, String.valueOf(remaindersell), db)) {

				remaindersell = Double.parseDouble(df.format(remaindersell));
				Cursor c2 = db.rawQuery("select base_qty from product_fraction_slab where product_id='" + product_id + "' and sales_qty='" + remaindersell + "'");
				Log.e("totalSellquery", "select base_qty from product_fraction_slab where product_id='" + product_id + "' and sales_qty='" + remaindersell + "'");
				c2.moveToFirst();
				if (c2 != null && c2.getCount() > 0) {

					baseUnitF = c2.getDouble(0);
				}
				totalSell = (Math.floor(sellQuantity) * baseUnit) + baseUnitF;
				Log.e("totalsell", totalSell + "=" + (Math.floor(sellQuantity) + "*" + baseUnit) + " " + baseUnitF);


				totalSell = Math.round(totalSell);

				Log.e("totalsellround", totalSell + "");


			} else {

				totalSell = sellQuantity * baseUnit;
				Log.e("remaindersell", sellQuantity + " baseUnit=" + baseUnit + "remaindersell " + totalSell);
				totalSell = Math.round(totalSell);

			}
		}
		}else {

			totalSell = sellQuantity;
		}

		Log.e("updateqtynewtinbefore","baseUnit="+baseUnit+" "+"UpdateQunatity ="+UpdateQunatity+" strockQuantity ="+ strockQuantity+" totalSell="+totalSell);
		if (baseUnit!=1) {
			totalStock = strockQuantity * baseUnit;
			totalStock = Math.round(totalStock);
		}else {
			totalStock = strockQuantity;

		}

		UpdateQunatity=String.valueOf(totalStock-totalSell);


		Log.e("updateqtynewtin",baseUnit+" "+"UpdateQunatity ="+UpdateQunatity+" totalStock ="+ totalStock+" totalSell="+totalSell+"baseUnit="+baseUnit);
		Log.e("UpdateVanQuntitynew",(ParentActivity.SpecialroundTwoDecimals((Double.parseDouble(UpdateQunatity)/baseUnit)+""))+"");


		/*double consumedQuantity = 0.0;
		String UpdateQunatity = "";

		if (SellQuantity != 0) {

			if (StrockQuantity >= SellQuantity) {
				UpdateQunatity = String.valueOf(StrockQuantity - SellQuantity);
				consumedQuantity = SellQuantity;
				SellQuantity = 0;

			} else {
				UpdateQunatity = String.valueOf("0");
				SellQuantity = SellQuantity - StrockQuantity;
				consumedQuantity = StrockQuantity;

			}



		}*/
		return (ParentActivity.SpecialroundTwoDecimals((Double.parseDouble(UpdateQunatity)/baseUnit)+""));
	}


	public static String UpdateVanQuntityPlus(double sellQuantity, double strockQuantity,String product_id,DatabaseHandler db) {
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
		if (baseUnit!=1) {
			if(sellQuantity==Math.floor(sellQuantity)) {

				totalSell = sellQuantity * baseUnit;

				totalSell = Math.round(totalSell);
				Log.e("totalSell", totalSell + "");
			}


			else {


				remaindersell = sellQuantity - Math.floor(sellQuantity);
				if (isFractionSlabExsist(product_id, String.valueOf(remaindersell), db)) {


					remaindersell = Double.parseDouble(df.format(remaindersell));
					Cursor c2 = db.rawQuery("select base_qty from product_fraction_slab where product_id='" + product_id + "' and sales_qty='" + remaindersell + "'");
					Log.e("totalSellquery", "select base_qty from product_fraction_slab where product_id='" + product_id + "' and sales_qty='" + remaindersell + "'");
					c2.moveToFirst();
					if (c2 != null && c2.getCount() > 0) {

						baseUnitF = c2.getDouble(0);
					}
					totalSell = (Math.floor(sellQuantity) * baseUnit) + baseUnitF;
					Log.e("totalsell", totalSell + "=" + (Math.floor(sellQuantity) + "*" + baseUnit) + " " + baseUnitF);


					totalSell = Math.round(totalSell);

					Log.e("totalsellround", totalSell + "");


				} else {

					totalSell = sellQuantity * baseUnit;
					Log.e("remaindersell", sellQuantity + " baseUnit=" + baseUnit + "remaindersell " + totalSell);
					totalSell = Math.round(totalSell);

				}
			}
		}else {

			totalSell = sellQuantity;
		}

		Log.e("updateqtynewtinbefore","baseUnit="+baseUnit+" "+"UpdateQunatity ="+UpdateQunatity+" strockQuantity ="+ strockQuantity+" totalSell="+totalSell);
		if (baseUnit!=1) {
			totalStock = strockQuantity * baseUnit;
			totalStock = Math.round(totalStock);
		}else {
			totalStock = strockQuantity;

		}


		UpdateQunatity = String.valueOf(totalStock+totalSell);
		Log.e("updateqtynewtin",baseUnit+" "+"UpdateQunatity ="+UpdateQunatity+" totalStock ="+ totalStock+" totalSell="+totalSell);
		Log.e("UpdateVanQuntitynew",(SpecialroundTwoDecimals((Double.parseDouble(UpdateQunatity)/baseUnit)+""))+"");

		return (ParentActivity.SpecialroundTwoDecimals((Double.parseDouble(UpdateQunatity)/baseUnit)+""));
	}
	public static String UpdateVanQuntityPlus(BigDecimal sellQuantity, BigDecimal strockQuantity,String product_id,DatabaseHandler db) {


		Log.e("totalSell",sellQuantity+" = sellQuantity"+"strockQuantity="+strockQuantity);
        BigDecimal remaindersell,remainderstock,totalSell,totalStock;
		BigDecimal baseUnit=new BigDecimal("0.00"),baseUnitF =new BigDecimal("0.00");
		String UpdateQunatity="";
		DecimalFormat df = new DecimalFormat("#.##");
		Cursor c1 = db.rawQuery("select qty_in_base from products where product_id='"+product_id+"'");
		c1.moveToFirst();
		if (c1!=null && c1.getCount()>0 ){

			baseUnit = new BigDecimal(c1.getString(0));
		}
		if (baseUnit.compareTo(new BigDecimal("1"))!=0) {
			if(sellQuantity==sellQuantity.setScale(2,RoundingMode.FLOOR)) {

				totalSell = sellQuantity.multiply(baseUnit) ;

				totalSell = totalSell.setScale(0,BigDecimal.ROUND_HALF_UP);
				Log.e("totalSell", totalSell + "");
			}


			else {


				remaindersell = sellQuantity.subtract(sellQuantity.setScale(2,RoundingMode.FLOOR));
				if (isFractionSlabExsist(product_id, String.valueOf(remaindersell), db)) {


					remaindersell = new BigDecimal(remaindersell+"");
					Cursor c2 = db.rawQuery("select base_qty from product_fraction_slab where product_id='" + product_id + "' and sales_qty='" + remaindersell + "'");
					Log.e("totalSellquery", "select base_qty from product_fraction_slab where product_id='" + product_id + "' and sales_qty='" + remaindersell + "'");
					c2.moveToFirst();
					if (c2 != null && c2.getCount() > 0) {

						baseUnitF = new BigDecimal(c2.getString(0));
					}
					totalSell = (sellQuantity.setScale(2,RoundingMode.FLOOR).multiply(baseUnit)).add(baseUnitF) ;
					Log.e("totalsell", totalSell + "=" +sellQuantity.setScale(2,RoundingMode.FLOOR) + "*" + baseUnit + " " + baseUnitF);


					//totalSell = Math.round(totalSell);
					totalSell =totalSell.setScale(0,BigDecimal.ROUND_HALF_UP);

					Log.e("totalsellround", totalSell + "");


				} else {

					totalSell = sellQuantity.multiply(baseUnit);
					Log.e("remaindersell", sellQuantity + " baseUnit=" + baseUnit + "remaindersell " + totalSell);
                    totalSell =totalSell.setScale(0,BigDecimal.ROUND_HALF_UP);

				}
			}
		}else {

			totalSell = sellQuantity;
		}

		Log.e("updateqtynewtinbefore","baseUnit="+baseUnit+" "+"UpdateQunatity ="+UpdateQunatity+" strockQuantity ="+ strockQuantity+" totalSell="+totalSell);
		if (baseUnit.compareTo(new BigDecimal("1"))!=0) {
			totalStock = strockQuantity.multiply(baseUnit);
            totalStock =totalStock.setScale(0,BigDecimal.ROUND_HALF_UP);
		}else {
			totalStock = strockQuantity;

		}


		UpdateQunatity = String.valueOf(totalStock.add(totalSell));
		Log.e("updateqtynewtin",baseUnit+" "+"UpdateQunatity ="+UpdateQunatity+" totalStock ="+ totalStock+" totalSell="+totalSell);
		Log.e("UpdateVanQuntitynew",new BigDecimal(UpdateQunatity).divide(baseUnit,2,RoundingMode.FLOOR)+"");

		return new BigDecimal(UpdateQunatity).divide(baseUnit,2,RoundingMode.FLOOR)+"";
	}


	public ArrayList<HashMap<String,String>> reOrderDailyReport(ArrayList<HashMap<String,String>> hashArray)
	{
		
		db=new DatabaseHandler(this);
		Log.e("hashArray", hashArray.toString());
		ArrayList<Double> order= new ArrayList<Double>();
		ArrayList<String> orderWithID= new ArrayList<String>();
		ArrayList<HashMap<String,String>> reOrderList=new ArrayList<HashMap<String,String>>();
		reOrderList.clear();
		for(int i=0;i<hashArray.size();i++)
		{
			String query="SELECT product_order FROM products WHERE product_id='"+hashArray.get(i).get("product_id")+"'";
			Cursor c=db.rawQuery(query);
			if(c!=null)
			{
				if(c.moveToFirst())
				{
					do{
						order.add(Double.parseDouble(c.getString(0)));
						Log.e(".....ORDER CODE........", c.getString(0));
						orderWithID.add(c.getDouble(0)+"");
						
					}while(c.moveToNext());
				}
			}
			c.close();
		}

		double[] orderArray = new double[order.size()];
		for (int i = 0; i < order.size(); i++) {
			orderArray[i] = order.get(i);
		}
		Arrays.sort(orderArray);
		
		Log.e("hashArray", hashArray.toString());
		Log.e("hashArray Length:", ""+hashArray.size());
		
		
		Log.e("orderArray Length:", ""+orderArray.length);
		Log.e("orderWithID Length:", ""+orderWithID.size());
		Log.e("orderWithID ARRAY:", ""+orderWithID.toString());
		
		for(int i=0;i<orderWithID.size();i++)
		{
			int pos=orderWithID.indexOf(String.valueOf(orderArray[i]));
			Log.e("OrderArray", ""+orderArray[i]);
			Log.e("POSITION", ""+pos);

			if (pos>-1)
			reOrderList.add(hashArray.get(pos));
			
		}
		Log.e("RETURN LIST:", reOrderList.toString());
		return reOrderList;
		
		//return hashArray;	
		
	}

	
	public ArrayList<HashMap<String,String>> reOrderWithBatch(ArrayList<HashMap<String,String>> hashArray)
	{
		
		db=new DatabaseHandler(this);
		Log.e("hashArray", hashArray.toString());
		ArrayList<Integer> order= new ArrayList<Integer>();
		ArrayList<String> orderWithID= new ArrayList<String>();
		ArrayList<HashMap<String,String>> reOrderList=new ArrayList<HashMap<String,String>>();
		reOrderList.clear();
		for(int i=0;i<hashArray.size();i++)
		{
			String query="SELECT product_order FROM products WHERE product_id='"+hashArray.get(i).get("product_id")+"'";
			Cursor c=db.rawQuery(query);
			if(c!=null)
			{
				if(c.moveToFirst())
				{
					do{
						order.add(Integer.parseInt(c.getString(0)));
						Log.e(".....ORDER CODE........", c.getString(0));
						orderWithID.add(c.getString(0));
						
					}while(c.moveToNext());
				}
			}
		}
		int[] orderArray = new int[order.size()];
		for (int i = 0; i < order.size(); i++) {
			orderArray[i] = order.get(i);
		}
		Arrays.sort(orderArray);
		
		Log.e("hashArray", hashArray.toString());
		Log.e("hashArray Length:", ""+hashArray.size());
		

		Log.e("orderArray Length:", ""+orderArray.length);
		Log.e("orderWithID Length:", ""+orderWithID.size());
		Log.e("orderWithID ARRAY:", ""+orderWithID.toString());

		for(int i=0;i<orderWithID.size();i++)
		{
			int pos=orderWithID.indexOf(String.valueOf(orderArray[i]));
		    Log.e("OrderArray", ""+orderArray[i]);
		    Log.e("POSITION", ""+pos);
		    reOrderList.add(hashArray.get(pos));
		
		}
		Log.e("RETURN LIST:", reOrderList.toString());
		return reOrderList;
	
		//return hashArray;	
		
	}

	
	
	int getIndex(String value,ArrayList<HashMap<String,String>> orderList){
		  int pos = -1;
		  for(int i=0;i<orderList.size();i++)
		  {
			  HashMap<String,String> map=orderList.get(i);
			  Log.e("PRODUCT_ID", map.get("product_id"));
			  if(map.get("product_id").equalsIgnoreCase(value))
				  pos=i;
		  }
		  
		return pos;
		}


	
	 public void buildAlertMessageNoGps() {
		 Log.e("build_message","msessage");
		    final AlertDialog.Builder builder = new AlertDialog.Builder(this);
		    builder.setMessage("You need to enable GPS, do you want to enable it?")
		            .setCancelable(false)
		            .setPositiveButton("Yes", new DialogInterface.OnClickListener() {
		                public void onClick(final DialogInterface dialog, final int id) {
		                    startActivity(new Intent(android.provider.Settings.ACTION_LOCATION_SOURCE_SETTINGS));
		                }
		            })
		            .setNegativeButton("No", new DialogInterface.OnClickListener() {
		                public void onClick(final DialogInterface dialog, final int id) {
		                    dialog.cancel();
		                }
		            });
		    final AlertDialog alert = builder.create();
		    alert.show();
		}

	public  String roundTwoDecimalsVat(double d)
	{

		Log.e("tEST:", String.format("%.2f", d));
		Log.e("Double:", String.valueOf(d));
		Log.e("Modulus:", String.valueOf(d%1));

		 /* if(d%1>0.0)
		  {

	     DecimalFormat twoDForm = new DecimalFormat("#.##");
	     String value= String.valueOf(twoDForm.format(d));
	     Log.e("value:", ""+value);
	     Log.e("value.indexOf('.'):", ""+value.indexOf('.'));
	     Log.e("value.length:", ""+value.length());
	     String subValue=value.substring(value.indexOf('.'),value.length());
	     Log.e("LENGTH:", subValue);
	              //if(subValue.length()>1)
	        	 //return String.valueOf(twoDForm.format(d));
	             // else
	 	        	 //return String.valueOf(twoDForm.format(d))+"0";


		  }
		  else
		  {

			     //return String.valueOf(d)+"0";
		  }*/

		return String.format("%.0f", d);
	}


	public Date convertoDate(String datestr){



		DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
		Date date = null;
		try {
			date = dateFormat.parse(datestr);
		} catch (ParseException e) {
			throw new RuntimeException(e);
		}
		return date;
	}


	public  String roundTwoDecimals(double d)
	 {
		
	 	Log.e("tEST:", String.format("%.2f", d));
	 	Log.e("Double:", String.valueOf(d));
		Log.e("Modulus:", String.valueOf(d%1));
		
		 /* if(d%1>0.0)
		  {
			  
	     DecimalFormat twoDForm = new DecimalFormat("#.##");
	     String value= String.valueOf(twoDForm.format(d));
	     Log.e("value:", ""+value);
	     Log.e("value.indexOf('.'):", ""+value.indexOf('.'));
	     Log.e("value.length:", ""+value.length());
	     String subValue=value.substring(value.indexOf('.'),value.length());
	     Log.e("LENGTH:", subValue);
	              //if(subValue.length()>1)
	        	 //return String.valueOf(twoDForm.format(d));
	             // else
	 	        	 //return String.valueOf(twoDForm.format(d))+"0";
	  
	        
		  }
		  else
		  {
			     
			     //return String.valueOf(d)+"0";
		  }*/
		  
		  return String.format("%.2f", d);
	 }

	/*public static String SpecialroundTwoDecimals(double d)
	{
		String point="";
		Double firstnumber;
		BigDecimal bd1;
		if (d!=Math.floor(d)) {
			 bd1 = new BigDecimal(d);
		}else {
			 bd1 = new BigDecimal(d);
		}

		double remainder ;
		//Log.e("SptESTee:", String.format("%.2f", d));


		Log.e("SpDoubleee:", bd1+"str"+(bd1.toString().replace(".", ",").split(",").length));



		if (d!=Math.floor(d)) {
			String s = bd1.toString().replace(".", ",").split(",")[1];
			for (int i = 0 ; i<s.length() ;i++){

				if (s.charAt(i)=='E'){
					s="00";
					break;
				}
			}

			if (s.length()>2){
				 s= s.substring(0,2);
			}

			 remainder = Double.parseDouble("0." + s);
			//Log.e("SpDoubleee:", str+"str"+Double.toString(d)+"toString"+BigDecimal.valueOf(d)+"BigDecimal"+NumberFormat.getInstance().format(d)+"vdvdv"+d+"Math.floor(d)"+Math.floor(d)+"replace"+(Double.toString(d).replace(".", "-").split("-").length));
			firstnumber = Double.parseDouble(bd1.toString().replace(".", ",").split(",")[0]);
		}else {

			remainder = 0.0;
		}
		Log.e("remainder:", remainder+"");
//		Log.e("remainder:", remainder+"withoutparse="+"0." + (d+"".replace(".", "-").split("-")[1]));

				//d - Math.floor(d);
		*//*Log.e("SptEST:", String.format("%.2f", d));
		Log.e("SpDouble:", String.valueOf(d));
		Log.e("remainder:", remainder+"");*//*
		firstnumber = d/1.00;
		if (String.valueOf(remainder).length()>=4) {
			point = String.valueOf(remainder).substring(0, 4);
		}else {

			point = "0.00";
		}

		if (String.valueOf(remainder).length()==3 ){
			point = String.valueOf(remainder);
		}


		 *//* if(d%1>0.0)
		  {

	     DecimalFormat twoDForm = new DecimalFormat("#.##");
	     String value= String.valueOf(twoDForm.format(d));
	     Log.e("value:", ""+value);
	     Log.e("value.indexOf('.'):", ""+value.indexOf('.'));
	     Log.e("value.length:", ""+value.length());
	     String subValue=value.substring(value.indexOf('.'),value.length());
	     Log.e("LENGTH:", subValue);
	              //if(subValue.length()>1)
	        	 //return String.valueOf(twoDForm.format(d));
	             // else
	 	        	 //return String.valueOf(twoDForm.format(d))+"0";


		  }
		  else
		  {

			     //return String.valueOf(d)+"0";
		  }*//*
		 if (d>0) {
			 String Round = String.valueOf(Math.floor(d));
			 Log.e("Sppoint", point + "Round" + Round + " d" + d);
			 Log.e("final_return:", String.valueOf(Double.parseDouble(Round) + Double.parseDouble(point)));
			 return   String.valueOf(Double.parseDouble(Round)+Double.parseDouble(point));
		 }
		Log.e("Sppoint", point + "Round"  + " d" + d);
		Log.e("final_return:", ""+ Double.parseDouble(point));

		return   String.valueOf(Double.parseDouble(point)+firstnumber);

	}*/

	public static String SpecialroundTwoDecimals(String number)
	{
		String totalNumber="0.00";
		String remainder="0.00";
		String firstnumber="0.00";
		if (Double.parseDouble(number)!=Math.floor(Double.parseDouble(number))) {
			remainder = number.replace(".", ",").split(",")[1];
			firstnumber = number.replace(".", ",").split(",")[0];
			if (remainder.length()>2){
				remainder= remainder.substring(0,2);
			}
			return   firstnumber+"."+remainder;
		}else {
			return number;
		}





	}


	public String injectable_product_check()
	 {
		 String is_injectable="0";
		 Log.e("isinjectableoutuput","injectable_product_check");
		 String outlet = TempData.OutletID ;
		 Log.d("outlete",outlet);

		 String query3="SELECT p.product_id FROM product_boolean_table as pbt inner join products as p on p.product_id = pbt.product_id WHERE outlet_id='"+TempData.OutletID+"' AND boolean='true' and p.is_injectable='1'";
		// String query2="SELECT product_id FROM product_boolean_table WHERE outlet_id='"+TempData.OutletID+"' AND boolean='true'";
		 Cursor c23=db.rawQuery(query3);
		 int count22=c23.getCount();
		 Log.e("QUERY COUNT:", "..............."+count22+ "   "+query3);
		 if(c23!=null && c23.getCount()>0)
		 {
			 is_injectable="1";
		 }

		 return is_injectable;
	 }

	public void update_table_with_id(String table_name,String table_id,String newID, String previousID)
	{
		 String queryUpdateTable="UPDATE "+table_name+" SET "+table_id+"='"+ newID + "'  WHERE "+ table_id +"='"+previousID+"'";
	     myDB.execSQL(queryUpdateTable);
	     Log.e("queryUpdateTable : "+table_name, queryUpdateTable);
	}


	public void delete_table_with_id(String table_name,String table_id, String previousID)
	{
		 String queryDeleteTable="DELETE FROM "+table_name+"  WHERE "+ table_id +"='"+previousID+"'";
	     myDB.execSQL(queryDeleteTable);
	     Log.e("queryDelete : "+table_name, queryDeleteTable);
	}
	
	public void CreateTableForVehicle(ArrayList<String> key) {
		
	/*	
	       myDB =  this.openOrCreateDatabase("sales_db", SQLiteDatabase.CREATE_IF_NECESSARY, null);
	        myDB.setVersion(1);
	        myDB.setLocale(Locale.getDefault());
	        
*/
		String tableCreate="CREATE TABLE IF NOT EXISTS ";
        String tableName=key.get(0);
        String primaryKey="(_id INTEGER PRIMARY KEY,";
        String tableRowName="";
        
        
        for(int i=1;i<key.size();i++)
        {    
        	if(i!=6) 
        	{	
        	 if(i!=key.size()-1)
        	 tableRowName=tableRowName+" "+key.get(i)+" TEXT,";
        	 else
             tableRowName=tableRowName+" "+key.get(i)+" TEXT);";
        	}
        	else
        	{
        		tableRowName=tableRowName+" "+key.get(i)+" TEXT,";
        	}
        }
        
        String sqlString=tableCreate+tableName+primaryKey+tableRowName;
        Log.e("Hello", sqlString);
        myDB.execSQL(sqlString);
	}
	

	
	public void CreateTableForBonus(ArrayList<String> key) {
		
		Log.e("YESSSS", "YESSSSSSSSSSSSSSSSSSSSSSSSSSSSSSSS");
		
	/*
	       myDB =  this.openOrCreateDatabase("SMC_SALES_db", SQLiteDatabase.CREATE_IF_NECESSARY, null);
	        myDB.setVersion(1);
	        myDB.setLocale(Locale.getDefault());
	        
*/
		String tableCreate="CREATE TABLE IF NOT EXISTS ";
     String tableName=key.get(0);
     String primaryKey="(_id INTEGER PRIMARY KEY,";
     String tableRowName="";
     
     
     for(int i=1;i<key.size();i++)
     {    
    	 Log.e("key Bonus", ""+i);
    	 Log.e("Field Bonus", key.get(i));
    	 if(i==1||i==4)
    	 {
    		 tableRowName=tableRowName+" "+key.get(i)+" Integer,"; 
    	 }
    	 
    	 else if(i==3||i==6)
    	 {
    		 tableRowName=tableRowName+" "+key.get(i)+" Float,"; 
    	 }
    	 else if(i==8)
    	 {
    		 tableRowName=tableRowName+" "+key.get(i)+" TEXT);"; 
    	 }
    	 else
    	 {
    	    	if(i==7) 
    	     	{	
    	     	 
    	          tableRowName=tableRowName+" "+key.get(i)+" TEXT,";
    	     	}
    	     	else
    	     	{
    	     		tableRowName=tableRowName+" "+key.get(i)+" TEXT,";
    	     	}
    	     	
    	 
    	 }
    	 
    	 
     
     	}
  
     
     String sqlString=tableCreate+tableName+primaryKey+tableRowName;
     Log.e("Hello", sqlString);
  myDB.execSQL(sqlString);
	}
	



	public void InsertTable(ArrayList<String> key)
	{
     /*   myDB =  this.openOrCreateDatabase("SMC_SALES_db", SQLiteDatabase.CREATE_IF_NECESSARY, null);
        myDB.setVersion(1);
        myDB.setLocale(Locale.getDefault());
*/
	    String InsertString="INSERT INTO ";
		String TableName=key.get(0);
		String Values=" Values(null,";
        for(int i=1;i<key.size();i++)
        {    
        	 if(i!=key.size()-1)
        		 Values=Values+" '"+key.get(i)+"',";
        	 else
        		 Values=Values+" '"+key.get(i)+"');";
        }
        String INSERT=InsertString+TableName+Values;
        
        Log.e("INSERT", INSERT);
        myDB.execSQL(INSERT);
	}
	
	public void CreateTableWithDate(ArrayList<String> key)
	{
     /*   myDB =  this.openOrCreateDatabase("SMC_SALES_db", SQLiteDatabase.CREATE_IF_NECESSARY, null);
        myDB.setVersion(1);
        myDB.setLocale(Locale.getDefault());
*/
		String tableCreate="CREATE TABLE IF NOT EXISTS ";
        String tableName=key.get(0);
        String primaryKey="(_id INTEGER PRIMARY KEY," +key.get(1)+ " Date,";
        
        String tableRowName="";
        for(int i=2;i<key.size();i++)
        {    
        	 if(i!=key.size()-1)
        	 tableRowName=tableRowName+" "+key.get(i)+" TEXT,";
        	 else
             tableRowName=tableRowName+" "+key.get(i)+" TEXT);";
        }

        String sqlString=tableCreate+tableName+primaryKey+tableRowName;
           Log.e("Hello", sqlString);
        myDB.execSQL(sqlString);
	
	}
	public void DropTable(String table_name)
	{
     /*   myDB =  this.openOrCreateDatabase("SMC_SALES_db", SQLiteDatabase.CREATE_IF_NECESSARY, null);
        myDB.setVersion(1);
        myDB.setLocale(Locale.getDefault());
     */   myDB.execSQL("DROP TABLE IF EXISTS '" + table_name + "'");
	}
	
	
	
	public Cursor GetAllFields(String table_name)
	{
	      /*  myDB =  this.openOrCreateDatabase("SMC_SALES_db", SQLiteDatabase.CREATE_IF_NECESSARY, null);
	        myDB.setVersion(1);
	        myDB.setLocale(Locale.getDefault());
			*/Cursor  cursor = myDB.rawQuery("select * from "+table_name,null);

		return cursor;
		
	}
	
	public ArrayList<HashMap<String, String>> AllDataFromTable(String table_name)
	{
       /* myDB =  this.openOrCreateDatabase("SMC_SALES_db", SQLiteDatabase.CREATE_IF_NECESSARY, null);
        myDB.setVersion(1);
        myDB.setLocale(Locale.getDefault());
		*/Cursor  cursor = myDB.rawQuery("select * from "+table_name,null);
		 ArrayList<HashMap<String, String>> Data= new  ArrayList<HashMap<String, String>>();
		
	    try {

            if (cursor.moveToFirst()) {
                do {
                	HashMap<String, String> map= new HashMap<String, String>();
                	if(table_name.equalsIgnoreCase("doctor_table"))
                	{
                    map.put("id", cursor.getString(1));
                    map.put("name", cursor.getString(2));
                    map.put("type", cursor.getString(3));
                	}
                	
                	else if(table_name.equalsIgnoreCase("bank_branch_table"))
                	{
                    map.put("id", cursor.getString(3));
                    map.put("name", cursor.getString(2));
                	}
               	
                	else
                	{
                     map.put("id", cursor.getString(1));
                     map.put("name", cursor.getString(2));
                		
                	}
                   Data.add(map);
                } while (cursor.moveToNext());
            }

        } finally {
            try { cursor.close(); } catch (Exception ignore) {}
        }


		
		return Data;
		
	}
	
//sharedPreferance....................................................................................
	public void savePreference(String key, String value) 
	{  Log.e("valutt",key+"  "+value);
		SharedPreferences sharedPreferences = PreferenceManager.getDefaultSharedPreferences(this);
		Editor editor = sharedPreferences.edit();
		editor.putString(key, value);
		editor.commit();
	}
	
	public String getPreference(String key)
	{
		String value="";
		SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(this);
		value = prefs.getString(key, "NO PREFERENCE");
		
		return value;
		
	}
	public String getEditablePreference(String key)
	{
		String value="";
		SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(this);
		value = prefs.getString(key, "");

		return value;

	}

	public static String getCurrentDate()
	{
		DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
		Date date = new Date();
		String CurrentDate = ""+dateFormat.format(date);
		
		return CurrentDate;
		
	}

	public static String getCurrentDateforChallan()
	{
		DateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");
		Date date = new Date();
		String CurrentDate = ""+dateFormat.format(date);

		return CurrentDate;

	}

	public static String formateDate_forChallan(Date date)
	{
		DateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");
		String CurrentDate = ""+dateFormat.format(date);

		return CurrentDate;

	}

	public static String formateDate_forChallanreport(Date date)
	{
		DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
		String CurrentDate = ""+dateFormat.format(date);

		return CurrentDate;

	}


	public String getCurrentTime()
	{
		DateFormat dateFormat = new SimpleDateFormat("HH:mm:ss");
		Date date = new Date();
		String CurrentDate =dateFormat.format(date);

		return CurrentDate;

	}

	public String getPrvious3monthsDate()
	{
		SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd");
		Calendar cal = Calendar.getInstance();
		cal.add(Calendar.MONTH, -1);
		cal.set(Calendar.DAY_OF_MONTH,1);
		String formateddate = format.format(cal.getTime());
		return formateddate;
	}

	public String getCurrentDateTime()
	{
		DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		Date date = new Date();
		String CurrentDate =dateFormat.format(date);

		return CurrentDate;

	}

	public static String getCurrentDateTime24()
	{
		DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		Date date = new Date();
		String CurrentDate =dateFormat.format(date);
		return CurrentDate;

	}

	public String getCurrentTime24ForMemo()
	{
		DateFormat dateFormat = new SimpleDateFormat("kkmmss");
		Date date = new Date();
		String CurrentDate =dateFormat.format(date);
		return CurrentDate;

	}

	public String getCurrentDateTimeAMPM()
	{
		DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd hh:mm a");
		Date date = new Date();
		String CurrentDate =dateFormat.format(date);
		
		return CurrentDate;
		
	}


	public String getCurrentTimeAMPM()
	{
		DateFormat dateFormat = new SimpleDateFormat("hh:mm a");
		Date date = new Date();
		String CurrentDate =dateFormat.format(date);

		return CurrentDate;

	}

	public void getOparatortime(){
		com.arena.smc.sales.GPSTracker gps = new GPSTracker(this);
		double latitude = gps.getLatitude();
		double longitude = gps.getLongitude();
		Log.e("GPS_TIME",gps.getTime()+" ");
	}
	public String ViewFormatedDate(String date)
	{
		
		SimpleDateFormat formatter = new SimpleDateFormat("dd-MMM-yyyy");
		String formateddate = formatter.format(Date.parse(date));
		return formateddate;
	}

//Asynctask Service.........................................................................................................
	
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
	
	
	public String DateFormatedConverter(String oldDateString)
	{
		DateFormat originalFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH);
		DateFormat targetFormat = new SimpleDateFormat("dd-MMM-yyyy");
		Date date;
		String formattedDate="";
		try {
			date = originalFormat.parse(oldDateString);
			 formattedDate = targetFormat.format(date); 
		} catch (ParseException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return formattedDate;
		
	}  
	
	public String DateFormatedConverter1(String oldDateString)
	{
		DateFormat originalFormat = new SimpleDateFormat("dd-MM-yyyy", Locale.ENGLISH);
		DateFormat targetFormat = new SimpleDateFormat("dd-MMM-yyyy");
		Date date;
		String formattedDate="";
		try {
			date = originalFormat.parse(oldDateString);
			 formattedDate = targetFormat.format(date); 
		} catch (ParseException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		Log.e("DATE AFTER CONVERT:", formattedDate);
		return formattedDate;
		
	}

	public String DateFormatedConverter1Ncp(String oldDateString)
	{ //4/04/2023
		DateFormat originalFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.ENGLISH);
		DateFormat targetFormat = new SimpleDateFormat("dd-MMM-yyyy");
		Date date;
		String formattedDate="";
		try {
			date = originalFormat.parse(oldDateString);
			formattedDate = targetFormat.format(date);
		} catch (ParseException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		Log.e("DATE AFTER CONVERT:", formattedDate);
		return formattedDate;

	}
	public String GetUpdatedDate(String tableName, String tableFieldId)
	{
		String getDate = "";
		
		Cursor c = LoginActivity.myDB.rawQuery("SELECT * FROM "+tableName+" ORDER BY "+tableFieldId+" DESC limit 1", null);
		if (c != null) {
			if (c.moveToFirst()) {
				do {
					
					 
					getDate = c.getString(c.getColumnIndex("update_date"));
					
				} while (c.moveToNext());
			}
		}
		return getDate;
	}

	
	public void   addAsMandetory(TextView text,String lavel)
	{
		SpannableStringBuilder builder = new SpannableStringBuilder();
		builder.append(lavel);
		int start = builder.length();
		builder.append("*");
		int end = builder.length();

		builder.setSpan(new ForegroundColorSpan(Color.RED), start, end, 
		                Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);

		text.setText(builder);
	}

	public String GetID(String tableName, String tableFieldId)
	{
		String ID_Value = "";
		
		Cursor c = LoginActivity.myDB.rawQuery("SELECT * FROM "+tableName+" ORDER BY "+tableFieldId+" DESC limit 1", null);
		if (c != null) {
			if (c.moveToFirst()) {
				do {
					
					
					ID_Value = c.getString(c.getColumnIndex("_id"));
					
				} while (c.moveToNext());
			}
		}
		return ID_Value;
	}

	
	public class AckJson extends AsyncTask<String, String, String> {
		 String Url;
		 ArrayList<String> VALUE;
		 String RESPONSE = "";
		
		  public AckJson(String url, ArrayList<String> values){
			  this.Url=getPreference("get_url")+url;
			  this.VALUE=values;
		  }

		
		@Override
		protected void onPreExecute() {
			super.onPreExecute();
			
			pDialog = new ProgressDialog(ParentActivity.this);
			pDialog.setMessage("Calling Back to server. Please wait...");
			pDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
			pDialog.setIndeterminate(false);
			pDialog.setCancelable(false);
			pDialog.show();
		}

		@Override
		protected String doInBackground(String... args) {
			
					
			Log.e("SUBROTO VALUE******", ""+VALUE);
			RESPONSE= GetJson.fetchAckJSON(Url, VALUE);
			return null;
		}

		@Override
		public void onPostExecute(String file_url) {
			runOnUiThread(new Runnable() {
				@SuppressLint("SetJavaScriptEnabled")
				@Override
				public void run() {

					try {
						Log.e("RESPONSE:("+Url+")", RESPONSE);
						
						Log.e("RESPONSE :", RESPONSE);
						
					} catch (Exception e) { }

				}

			});
			
			pDialog.dismiss();

		}
		
	}


	public class GetTimeDate extends AsyncTask<String, String, String> {
		String Url="http://202.126.123.157/smc_only_dms/api_data_dist145_retrives/get_system_current_date_time.json";
		ArrayList<String> VALUE;
		String RESPONSE = "";




		@Override
		protected void onPreExecute() {
			super.onPreExecute();


		}

		@Override
		protected String doInBackground(String... args) {

			try {
			Log.e("SUBROTO VALUE******", ""+VALUE);
			String so_id = getPreference("SO");
			JSONObject object = new JSONObject();
			object.put("so_id",so_id);
			object.put("mac",getPreference("mac_number"));
			object.put(IsTryTOFake,getPreference(IsTryTOFake));
			RESPONSE= JsonParse.makeServiceCall(Url, object.toString());
			} catch (JSONException e) {
				throw new RuntimeException(e);
			}
			return null;
		}

		@Override
		public void onPostExecute(String file_url) {
			runOnUiThread(new Runnable() {
				@SuppressLint("SetJavaScriptEnabled")
				@Override
				public void run() {

					try {
						Log.e("RESPONSE:("+Url+")", RESPONSE);

						Log.e("RESPONSE :", RESPONSE);


							savePreference(dateTag,new JSONObject(RESPONSE).getString("date"));
							savePreference(IsTryTOFake,"0");
							showPrintDailog();
						} catch (JSONException e) {
						 Log.e("JSONException :", e.getLocalizedMessage());
							//throw new RuntimeException(e);
						}



				}

			});

		//	pDialog.dismiss();

		}

	}




}
