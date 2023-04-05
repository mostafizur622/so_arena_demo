package com.arena.smc.util;

import java.util.ArrayList;
import java.util.HashMap;

import org.apache.http.HttpEntity;
import org.apache.http.HttpResponse;
import org.apache.http.client.HttpClient;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.DefaultHttpClient;
import org.apache.http.protocol.HTTP;
import org.apache.http.util.EntityUtils;
import org.json.JSONArray;
import org.json.JSONObject;






import android.util.Log;

public class GetJson {
	
	public static String fetchJSON(String url, ArrayList<String> key, ArrayList<String> values) {
		
		HttpClient httpclient = new DefaultHttpClient();
		HttpPost httppost = new HttpPost(url);
		httppost.setHeader("Accept", "application/json");
		httppost.setHeader("Content-type", "application/json");
		
		Log.e("Url", url);
			
		try
		{
			JSONObject obj = new JSONObject();	
			for(int i=0;i<key.size();i++)
			{
				obj.put(key.get(i), values.get(i));
				Log.e("Parameter", key.get(i)+": "+values.get(i));
			}
		   
			Log.e("Json", obj.toString());
			StringEntity entity1 = new StringEntity(obj.toString(), HTTP.UTF_8);
		     entity1.setContentType("application/json");
		     httppost.setEntity(entity1);
			 HttpResponse response = httpclient.execute(httppost);
			 

			
			HttpEntity entity = response.getEntity();
			if (entity != null) {
				return EntityUtils.toString(entity);
			}
		}catch(Exception e){}
		
		return "NO RESPONSE";
	}


	public static String fetchAckJSON(String url, ArrayList<String> values) {
		
		HttpClient httpclient = new DefaultHttpClient();
		HttpPost httppost = new HttpPost(url);
		httppost.setHeader("Accept", "application/json");
		httppost.setHeader("Content-type", "application/json");
		
		Log.e("Url", url);
			
		try
		{
			
			Log.e("values", values.toString());
			JSONObject jsonObject = new JSONObject();

			JSONArray jarry=new JSONArray();
			for(int i=0;i<values.size();i++)
			{
				Log.e("VALUE:",  values.get(i));
				JSONObject ob=new JSONObject();
				ob.put("id", values.get(i));
				jarry.put(ob);
			}

			jsonObject.put("array",jarry);
			jsonObject.put("mac",TempData.MAC);
			jsonObject.put("so_id",TempData.SO_ID);

			
			
			
		   
			Log.e("JsonArray", jarry.toString());

			StringEntity entity1 = new StringEntity(jarry.toString(), HTTP.UTF_8);
		     entity1.setContentType("application/json");
		     httppost.setEntity(entity1);
			 HttpResponse response = httpclient.execute(httppost);
			 

			
			HttpEntity entity = response.getEntity();
			if (entity != null) {
				return EntityUtils.toString(entity);
			}
		}catch(Exception e){}
		
		return "NO RESPONSE";
	}

	
	
	public static String fetchChallanJSON(String url, String storeID, String chalanDate,String soID, String chalan,	ArrayList<HashMap<String,String>> ChallanList) {
		
		HttpClient httpclient = new DefaultHttpClient();
		HttpPost httppost = new HttpPost(url);
		httppost.setHeader("Accept", "application/json");
		httppost.setHeader("Content-type", "application/json");
		
		Log.e("Url", url);
			
		try
		{
			JSONObject obj = new JSONObject();	
			JSONObject obj1 = new JSONObject();	
			JSONArray arrJSon= new JSONArray();
			JSONObject challan=new JSONObject();
			
			for(int i=0;i<ChallanList.size();i++)
			{
				HashMap<String,String> map=ChallanList.get(i);
				 JSONObject ob = new JSONObject();
				 ob.put("product_id", map.get("product_id"));
				 ob.put("unit", map.get("unit"));
				 ob.put("quantity", map.get("taken_quantity"));
				 ob.put("batch", map.get("batch"));
				 arrJSon.put(ob);
			}
			
			obj1.put("received_date", chalanDate);
			obj1.put("so_id", soID);
			obj1.put("store_id", storeID);
			obj1.put("challan_id", chalan);
			obj1.put("challan_details", arrJSon);
			challan.put("challan", obj1);
			obj.put("challan_list", challan);
			
			
			
			Log.e("Challan_Json:", obj.toString());
			
			
			StringEntity entity1 = new StringEntity(obj.toString(), HTTP.UTF_8);
		     entity1.setContentType("application/json");
		     httppost.setEntity(entity1);
			 HttpResponse response = httpclient.execute(httppost);
			 

			
			HttpEntity entity = response.getEntity();
			if (entity != null) {
				return EntityUtils.toString(entity);
			}
		}catch(Exception e){}
		
		return "NO RESPONSE";
	}

	
	
	public static String fetchDepositJSON(String url, ArrayList<HashMap<String,String>> values,String mac,String so_id) {
		
		HttpClient httpclient = new DefaultHttpClient();
		HttpPost httppost = new HttpPost(url);
		httppost.setHeader("Accept", "application/json");
		httppost.setHeader("Content-type", "application/json");
		
		Log.e("Url", url);
			
		try
		{
			JSONObject obj = new JSONObject();	
			JSONArray arrJSon= new JSONArray();
			for(int i=0;i<values.size();i++)
			{
				JSONObject obj1 = new JSONObject();	
				HashMap<String,String> map=values.get(i); 
				obj1.put("so_id", map.get("so_id"));
				obj1.put("deposit_id", map.get("deposit_id"));
				obj1.put("type", map.get("instrument_type_id"));
				obj1.put("instrument_type", map.get("inst_id"));
				obj1.put("instrument_ref_no", map.get("instrument_ref_no"));
				obj1.put("slip_no", map.get("slip_no"));
				obj1.put("deposit_date", map.get("deposit_date"));
				obj1.put("week_id", map.get("week_id"));
				obj1.put("deposit_amount", map.get("deposit_amount"));
				obj1.put("bank_branch_id", map.get("bank_branch_id"));
				obj1.put("memo_id", map.get("memo_id"));
				obj1.put("post_deposit_id", map.get("post_deposit_id"));
				obj1.put("payment_id", map.get("payment_id"));

				
				arrJSon.put(obj1);
				
				
				
			
			}
		   
			obj.put("deposit_list", arrJSon);
			obj.put("mac", mac);
			obj.put("so_id", so_id);
			Log.e("Json", obj.toString());
			StringEntity entity1 = new StringEntity(obj.toString(), HTTP.UTF_8);
		     entity1.setContentType("application/json");
		     httppost.setEntity(entity1);
			 HttpResponse response = httpclient.execute(httppost);
			 

			
			HttpEntity entity = response.getEntity();
			if (entity != null) {
				return EntityUtils.toString(entity);
			}
		}catch(Exception e){}
		
		return "NO RESPONSE";
	}
	
	
public static String fetchPaymentJSON(String url, ArrayList<HashMap<String,String>> values,String mac,String so_id) {
		
		HttpClient httpclient = new DefaultHttpClient();
		HttpPost httppost = new HttpPost(url);
		httppost.setHeader("Accept", "application/json");
		httppost.setHeader("Content-type", "application/json");
		
		Log.e("Url", url);
		
		try
		{
			JSONObject obj = new JSONObject();	
			JSONArray arrJSon= new JSONArray();
			for(int i=0;i<values.size();i++)
			{
				JSONObject obj1 = new JSONObject();	
				HashMap<String,String> map=values.get(i); 
				obj1.put("payment_temp_id", map.get("payment_temp_id"));
				obj1.put("outlet_id", map.get("outlet_id"));
				obj1.put("memo_no", map.get("memo_no"));
				obj1.put("memo_value", map.get("memo_value"));
				obj1.put("credit_or_due", map.get("credit_or_due"));
				obj1.put("payment_amount", map.get("payment_amount"));
				obj1.put("inst_type_id", map.get("inst"));
				obj1.put("type", map.get("inst_type"));

				obj1.put("tax_amount", map.get("tax_amount"));
				obj1.put("tax_no", map.get("tax_no"));

				obj1.put("instrument_no", map.get("instrument_no"));
				obj1.put("payment_id", map.get("payment_id"));

				obj1.put("inst_no", map.get("inst_no"));
				obj1.put("bank_branch_id", map.get("bank_branch"));
				obj1.put("collect_date", map.get("collect_date"));
				obj1.put("memo_date", map.get("memo_date"));
				obj1.put("so_id", map.get("so_id"));
				obj1.put("is_credit_collection", map.get("is_credit_collection"));
			
							
				arrJSon.put(obj1);
				
			}
			
			obj.put("payment_list", arrJSon);
			obj.put("mac", mac);
			obj.put("so_id", so_id);
			Log.e("requestCollection", obj.toString());
			StringEntity entity1 = new StringEntity(obj.toString(), HTTP.UTF_8);
			entity1.setContentType("application/json");
			httppost.setEntity(entity1);
			HttpResponse response = httpclient.execute(httppost);
			
			
			
			HttpEntity entity = response.getEntity();
			if (entity != null) {
				return EntityUtils.toString(entity);
			}
		}catch(Exception e){}
		
		return "NO RESPONSE";
	}


	
public static String fetchCreditCollectionJSON(String url, ArrayList<HashMap<String,String>> values,String mac,String so_id) {
	
	HttpClient httpclient = new DefaultHttpClient();
	HttpPost httppost = new HttpPost(url);
	httppost.setHeader("Accept", "application/json");
	httppost.setHeader("Content-type", "application/json");
	
	Log.e("Url", url);
	
	try
	{
		JSONObject obj = new JSONObject();	
		JSONArray arrJSon= new JSONArray();
		for(int i=0;i<values.size();i++)
		{
			
			/*HashMap<String,String> map=new HashMap<String,String>();
			map.put("outlet_id", c1.getString(c1.getColumnIndex("outlet_id")));
			map.put("date", c1.getString(c1.getColumnIndex("date")));
			map.put("memo_no", c1.getString(c1.getColumnIndex("memo_no")));
			map.put("memo_value", c1.getString(c1.getColumnIndex("memo_value")));
			map.put("collect_date", c1.getString(c1.getColumnIndex("collect_date")));
			map.put("inst_type", c1.getString(c1.getColumnIndex("inst_type")));
			map.put("due_amount", c1.getString(c1.getColumnIndex("due_amount")));
			map.put("paid_amount", c1.getString(c1.getColumnIndex("paid_amount")));*/
			
			
			JSONObject obj1 = new JSONObject();	
			HashMap<String,String> map=values.get(i); 
			obj1.put("outlet_id", map.get("outlet_id"));
			obj1.put("date", map.get("date"));
			obj1.put("memo_no", map.get("memo_no"));
			obj1.put("memo_value", map.get("memo_value"));
			obj1.put("collect_date", map.get("collect_date"));
			obj1.put("inst_type", map.get("inst_type"));
			obj1.put("due_amount", map.get("due_amount"));
			obj1.put("paid_amount", map.get("paid_amount"));
			obj1.put("so_id", map.get("so_id"));
		
			arrJSon.put(obj1);
			
		}
		
		obj.put("credit_collection", arrJSon);
		obj.put("mac", mac);
		obj.put("so_id", so_id);
		Log.e("Json", obj.toString());
		StringEntity entity1 = new StringEntity(obj.toString(), HTTP.UTF_8);
		entity1.setContentType("application/json");
		httppost.setEntity(entity1);
		HttpResponse response = httpclient.execute(httppost);
		
		
		
		HttpEntity entity = response.getEntity();
		if (entity != null) {
			return EntityUtils.toString(entity);
		}
	}catch(Exception e){}
	
	return "NO RESPONSE";
}


	public static String fetchJSONByUrl(String url) {
	
	
		
		HttpClient httpclient = new DefaultHttpClient();
		HttpPost httppost = new HttpPost(url);
		httppost.setHeader("Accept", "application/json");
		httppost.setHeader("Content-type", "application/json");
		
		Log.e("Url", url);
			
		try
		{
		 HttpResponse response = httpclient.execute(httppost);
			 
			HttpEntity entity = response.getEntity();
			if (entity != null) {
				return EntityUtils.toString(entity);
			}
		}catch(Exception e){}
		
		return "NO RESPONSE";
	}



}
