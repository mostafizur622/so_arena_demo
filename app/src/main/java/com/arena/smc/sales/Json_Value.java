package com.arena.smc.sales;

import com.arena.smc.util.TempData;

import org.json.JSONException;
import org.json.JSONObject;

public class Json_Value {


	
	public static String AreaOffice(String value1, String value2)
	{

		String json = "";

		// 3. build jsonObject
		JSONObject jsonObject = new JSONObject();
		try {
			jsonObject.put("store_id", value2);
			jsonObject.put("last_update_date", value1);
		} catch (JSONException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

		json = jsonObject.toString();

		return json;
	}

	
	public static String storeJson(String value1, String value2,String mac,String so_id)
	{

		String json = "";

		// 3. build jsonObject
		JSONObject jsonObject = new JSONObject();
		try {
			jsonObject.put("store_id", value2);
			jsonObject.put("last_update_date", value1);
			jsonObject.put("mac", mac);
			jsonObject.put("so_id",so_id);
		} catch (JSONException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

		json = jsonObject.toString();

		return json;
	}
	public static String Login_Json(String username,String password,String version,String mac)
	{

		String json = "";

		// 3. build jsonObject
		JSONObject jsonObject = new JSONObject();
		try {
			jsonObject.put("mac", mac);
			jsonObject.put("username", username);
			jsonObject.put("password", password);
			jsonObject.put("version", version);

		} catch (JSONException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

		json = jsonObject.toString();

		return json;
	}

	public static String ChangePass_Json(String username, String OldPassword, String NewPassword,String mac,String so_id)
	{

		String json = "";

		// 3. build jsonObject
		JSONObject jsonObject = new JSONObject();
		try {
			jsonObject.put("username", username);
			jsonObject.put("old_password", OldPassword);
			jsonObject.put("new_password", NewPassword);
			jsonObject.put("mac", mac);
            jsonObject.put("so_id",so_id);

		} catch (JSONException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

		json = jsonObject.toString();

		return json;
	}

	public static String Marquee_Json(String so_id,String last_update_date, String all,String mac)
	{
	
		String json = "";
		
		// 3. build jsonObject
		JSONObject jsonObject = new JSONObject();
		try {
			jsonObject.put("so_id", so_id);
			jsonObject.put("last_update_date", last_update_date);
			jsonObject.put("all", all);
			jsonObject.put("mac", mac);
		} catch (JSONException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
		json = jsonObject.toString();
		
		return json;
	}
	
/*	public static String Market_Json(String last_update_date, String territory_id,String so)
	{
		
		String json = "";
		
		// 3. build jsonObject
		JSONObject jsonObject = new JSONObject();
		try {
			jsonObject.put("last_update_date", last_update_date);
			jsonObject.put("territory_id", territory_id);
			jsonObject.put("so_id", so);
		} catch (JSONException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
		json = jsonObject.toString();
		
		return json;
	}*/
	
	public static String Market_Json(String last_update_date, String territory_id, String so, String all)
	{
		
		String json = "";
		
		// 3. build jsonObject
		JSONObject jsonObject = new JSONObject();
		try {
			jsonObject.put("last_update_date", last_update_date);
			jsonObject.put("territory_id", territory_id);
			jsonObject.put("so_id", so);
			jsonObject.put("all", all);
		} catch (JSONException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
		json = jsonObject.toString();
		
		return json;
	}
	
	
	public static String Thana_Json(String last_update_date, String territory_id, String all)
	{

		String json = "";

		// 3. build jsonObject
		JSONObject jsonObject = new JSONObject();
		try {
			jsonObject.put("last_update_date", last_update_date);
			jsonObject.put("territory_id", territory_id);
			jsonObject.put("all", all);
		} catch (JSONException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

		json = jsonObject.toString();

		return json;
	}

	public static String Outlet_Categories_Json(String last_update_date, String all,String mac,String so_id)
	{
		
		String json = "";
		
		// 3. build jsonObject
		JSONObject jsonObject = new JSONObject();
		try {
			jsonObject.put("last_update_date", last_update_date);
			jsonObject.put("all", all);
			jsonObject.put("mac", mac);
			jsonObject.put("so_id",so_id);
		} catch (JSONException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
		json = jsonObject.toString();
		
		return json;
	}
	
	public static String CreditCollectionList_Json(String territory_id,String mac,String so_id)
	{
		
		String json = "";
		
		// 3. build jsonObject
		JSONObject jsonObject = new JSONObject();
		try {
			jsonObject.put("territory_id", territory_id);
			jsonObject.put("mac", mac);
			jsonObject.put("so_id",so_id);
		} catch (JSONException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
		json = jsonObject.toString();
		
		return json;
	}
	
	/*public static String Outlet_Json(String so,String last_update_date,String territory_id)
	{
		
		String json = "";
		
		// 3. build jsonObject
		JSONObject jsonObject = new JSONObject();
		try {
			jsonObject.put("so_id", so);
			jsonObject.put("last_update_date", last_update_date);
			jsonObject.put("territory_id", territory_id);
		} catch (JSONException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
		json = jsonObject.toString();
		
		return json;
	}*/
	
	public static String Outlet_Json(String so,String last_update_date,String territory_id, String all)
	{
		
		String json = "";
		
		// 3. build jsonObject
		JSONObject jsonObject = new JSONObject();
		try {
			jsonObject.put("so_id", so);
			jsonObject.put("last_update_date", last_update_date);
			jsonObject.put("territory_id", territory_id);
			jsonObject.put("all", all);
		} catch (JSONException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
		json = jsonObject.toString();
		
		return json;
	}
	
	public static String SMC_Products_Target_Json(String store_id, String last_update_date, String all,String mac,String so_id)
	{
		
		String json = "";
		
		// 3. build jsonObject
		JSONObject jsonObject = new JSONObject();
		try {
			jsonObject.put("store_id", store_id);
			jsonObject.put("last_update_date", last_update_date);
			jsonObject.put("all", all);
			jsonObject.put("mac", mac);
			jsonObject.put("so_id",so_id);
			
		} catch (JSONException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
		json = jsonObject.toString();
		
		return json;
	}
	
	public static String doctor_list_Json(String territory_id, String all)
	{
		
		String json = "";
		
		// 3. build jsonObject
		JSONObject jsonObject = new JSONObject();
		try {
			jsonObject.put("territory_id", territory_id);
//			jsonObject.put("last_update_date", last_update_date);
			jsonObject.put("all", all);
			
		} catch (JSONException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
		json = jsonObject.toString();
		
		return json;
	}
	

	
	
	public static String Product_Categories_Json(String last_update_date, String all,String mac,String so_id)
	{
		
		String json = "";
		
		// 3. build jsonObject
		JSONObject jsonObject = new JSONObject();
		try {
			jsonObject.put("last_update_date", last_update_date);
			jsonObject.put("all", all);
			jsonObject.put("mac", mac);
			jsonObject.put("so_id",so_id);
		} catch (JSONException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
		json = jsonObject.toString();
		
		return json;
	}
	
	/*public static String product_combination_Json(String last_update_date, String so_id)
	{
		
		String json = "";
		
		// 3. build jsonObject
		JSONObject jsonObject = new JSONObject();
		try {
			jsonObject.put("last_update_date", last_update_date);
			jsonObject.put("so_id", so_id);
			
		} catch (JSONException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
		json = jsonObject.toString();
		
		return json;
	}*/
	
	public static String product_combination_Json(String last_update_date, String so_id, String all,String mac)
	{
		
		String json = "";
		
		// 3. build jsonObject
		JSONObject jsonObject = new JSONObject();
		try {
			jsonObject.put("last_update_date", last_update_date);
			jsonObject.put("so_id", so_id);
			jsonObject.put("all", all);
			jsonObject.put("mac", mac);
			
		} catch (JSONException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
		json = jsonObject.toString();
		
		return json;
	}

	public static String Bonus_policy(String Territory_Id, String so_id,String mac)
	{

		String json = "";

		// 3. build jsonObject
		JSONObject jsonObject = new JSONObject();
		try {
			jsonObject.put("Territory_Id", Territory_Id);
			jsonObject.put("so_id", so_id);
			jsonObject.put("mac", mac);

		} catch (JSONException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

		json = jsonObject.toString();

		return json;
	}


	public static String Bonus_Discount_policy(String Territory_Id, String last_update_date, String allData, String mac,String so_id )
	{

		String json = "";

		// 3. build jsonObject
		JSONObject jsonObject = new JSONObject();
		try {
			jsonObject.put("territory_id", Territory_Id);
			jsonObject.put("last_update_date", last_update_date);
			jsonObject.put("all", allData);
			jsonObject.put("mac", mac);
			jsonObject.put("so_id", so_id);

		} catch (JSONException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

		json = jsonObject.toString();

		return json;
	}
	
	
	/*public static String Product_price_Json(String last_update_date, String so_id)
	{
		
		String json = "";
		
		// 3. build jsonObject
		JSONObject jsonObject = new JSONObject();
		try {
			jsonObject.put("last_update_date", last_update_date);
			jsonObject.put("so_id", so_id);
			
		} catch (JSONException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
		json = jsonObject.toString();
		
		return json;
	}*/
	
	public static String Product_price_Json(String last_update_date, String so_id, String all,String mac)
	{
		
		String json = "";
		
		// 3. build jsonObject
		JSONObject jsonObject = new JSONObject();
		try {
			jsonObject.put("last_update_date", last_update_date);
			jsonObject.put("so_id", so_id);
			jsonObject.put("all", all);
			jsonObject.put("mac", mac);
			
		} catch (JSONException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
		json = jsonObject.toString();
		
		return json;
	}
	
	
	public static String product_types_Json(String last_update_date, String all,String mac,String so_id)
	{
		
		String json = "";
		
		// 3. build jsonObject
		JSONObject jsonObject = new JSONObject();
		try {
			jsonObject.put("last_update_date", last_update_date);
			jsonObject.put("all", all);
			jsonObject.put("mac", mac);
			jsonObject.put("so_id",so_id);
		} catch (JSONException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
		json = jsonObject.toString();
		
		return json;
	}
	
	/*public static String products_Json(String last_update_date, String so_id)
	{
		
		String json = "";
		
		// 3. build jsonObject
		JSONObject jsonObject = new JSONObject();
		try {
			jsonObject.put("last_update_date", last_update_date);
			jsonObject.put("so_id", so_id);
			
		} catch (JSONException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
		json = jsonObject.toString();
		
		return json;
	}*/
	
	
	public static String products_Json(String last_update_date, String so_id, String all,String mac)
	{
		
		String json = "";
		
		// 3. build jsonObject
		JSONObject jsonObject = new JSONObject();
		try {
			jsonObject.put("last_update_date", last_update_date);
			jsonObject.put("so_id", so_id);
			jsonObject.put("all", all);
			jsonObject.put("mac", mac);
		} catch (JSONException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
		json = jsonObject.toString();
		
		return json;
	}


	public static String Bonus_Json(String territory_id, String last_update_date, String all,String mac,String so_id)
	{
		
		String json = "";
		
		// 3. build jsonObject
		JSONObject jsonObject = new JSONObject();
		try {
			
			jsonObject.put("territory_id", territory_id);
			jsonObject.put("last_update_date", last_update_date);
			jsonObject.put("all", all);
			jsonObject.put("mac", mac);
			jsonObject.put("so_id", so_id);
		} catch (JSONException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
		json = jsonObject.toString();
		
		return json;
	}
	
	public static String NCP_Collection(String so_id,String mac)
	{
		
		String json = "";
		
		// 3. build jsonObject
		JSONObject jsonObject = new JSONObject();
		try {
			
			jsonObject.put("so_id", so_id);
			jsonObject.put("mac", mac);
			
		} catch (JSONException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
		json = jsonObject.toString();
		
		return json;
	}

	public static String SO_Tracking(String so_id,String mac)
	{

		String json = "";

		// 3. build jsonObject
		JSONObject jsonObject = new JSONObject();
		try {

			jsonObject.put("so_id", so_id);
			jsonObject.put("mac", mac);

		} catch (JSONException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

		json = jsonObject.toString();

		return json;
	}

	/*public static String received_products_Json(String receiver_store_id, String last_update_date,String soID)
	{
		
		String json = "";
		
		// 3. build jsonObject
		JSONObject jsonObject = new JSONObject();
		try {
			jsonObject.put("store_id", receiver_store_id);
			jsonObject.put("last_update_date", last_update_date);
			jsonObject.put("so_id", soID);
		
		} catch (JSONException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
		json = jsonObject.toString();
		
		return json;
	}*/
	
	public static String received_products_Json(String receiver_store_id, String last_update_date,String soID, String all,String mac)
	{
		
		String json = "";
		
		// 3. build jsonObject
		JSONObject jsonObject = new JSONObject();
		try {
			jsonObject.put("store_id", receiver_store_id);
			jsonObject.put("last_update_date", last_update_date);
			jsonObject.put("so_id", soID);
			jsonObject.put("all", all);
			jsonObject.put("mac", mac);
		} catch (JSONException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
		json = jsonObject.toString();
		
		return json;
	}
	
	public static String Target_Json(String territory_id, String last_update_date,String target_type, String all,String mac,String so_id)
	{
		
		String json = "";
		
		// 3. build jsonObject
		JSONObject jsonObject = new JSONObject();
		try {
			jsonObject.put("territory_id", territory_id);
			jsonObject.put("last_update_date", last_update_date);
			jsonObject.put("target_type", target_type);
			jsonObject.put("all", all);
			jsonObject.put("mac", mac);
			jsonObject.put("so_id", so_id);
		} catch (JSONException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
		json = jsonObject.toString();
		
		return json;
	}
	
	
	public static String measurement_unit_Json(String last_update_date, String all,String mac,String so_id)
	{
		
		String json = "";
		
		// 3. build jsonObject
		JSONObject jsonObject = new JSONObject();
		try {
			jsonObject.put("last_update_date", last_update_date);
			jsonObject.put("all", all);
			jsonObject.put("mac", mac);
			jsonObject.put("so_id",so_id);
		} catch (JSONException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
		json = jsonObject.toString();
		
		return json;
	}
	
	public static String current_stock_Json(String store_id, String last_update_date)
	{
		
		String json = "";
		
		// 3. build jsonObject
		JSONObject jsonObject = new JSONObject();
		try {
			jsonObject.put("store_id", store_id);
			jsonObject.put("last_update_date", last_update_date);
			
		} catch (JSONException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
		json = jsonObject.toString();
		
		return json;
	}
	
	public static String ngo_institutes_Json(String office_id, String last_update_date, String all,String mac,String so_id)
	{
		
		String json = "";
		
		// 3. build jsonObject
		JSONObject jsonObject = new JSONObject();
		try {
			
			jsonObject.put("office_id", office_id);
			jsonObject.put("last_update_date", last_update_date);
			jsonObject.put("all", all);
			jsonObject.put("mac", mac);
			jsonObject.put("so_id",so_id);
			
		} catch (JSONException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
		json = jsonObject.toString();
		
		return json;
	}
	
	public static String memo_list_Json(String so_id, String last_update_date, String all, String memo_type,String mac)
	{
		
		String json = "";
		
		// 3. build jsonObject
		JSONObject jsonObject = new JSONObject();
		try {
			
			jsonObject.put("so_id", so_id);
			jsonObject.put("last_update_date", last_update_date);
			jsonObject.put("all", all);
			jsonObject.put("memo_type", memo_type);
			jsonObject.put("mac", mac);
			
		} catch (JSONException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
		json = jsonObject.toString();
		
		return json;
	}
	
	public static String common_Json(String last_update_date, String all,String mac,String so_id)
	{
		
		String json = "";
		
		// 3. build jsonObject
		JSONObject jsonObject = new JSONObject();
		try {
			
			
			jsonObject.put("last_update_date", last_update_date);
			jsonObject.put("all", all);
			jsonObject.put("mac", mac);
			jsonObject.put("so_id", so_id);
			
		} catch (JSONException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
		json = jsonObject.toString();
		
		return json;
	}
	
	public static String bank_Json(String last_update_date, String all, String territory_id,String mac,String so_id)
	{
		
		String json = "";
		
		// 3. build jsonObject
		JSONObject jsonObject = new JSONObject();
		try {
			
			jsonObject.put("last_update_date", last_update_date);
			jsonObject.put("all", all);
			jsonObject.put("territory_id", territory_id);
			jsonObject.put("mac", mac);
			jsonObject.put("so_id",so_id);
		} catch (JSONException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
		json = jsonObject.toString();
		
		return json;
	}
	public static String promotion_Json(String last_update_date, String all,String mac,String so_id)
	{
		
		String json = "";
		
		// 3. build jsonObject
		JSONObject jsonObject = new JSONObject();
		try {
			
			jsonObject.put("last_update_date", last_update_date);
			jsonObject.put("all", all);
			jsonObject.put("mac", mac);
			jsonObject.put("so_id", so_id);
			
		} catch (JSONException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
		json = jsonObject.toString();
		
		return json;
	}
	public static String general_notice_Json(String so_id, String last_update_date, String all)
	{
		
		String json = "";
		
		// 3. build jsonObject
		JSONObject jsonObject = new JSONObject();
		try {
			
			jsonObject.put("so_id", so_id);
			jsonObject.put("last_update_date", last_update_date);
			jsonObject.put("all", all);
			
		} catch (JSONException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
		json = jsonObject.toString();
		
		return json;
	}

	public static String territory_Json(String territory_id, String last_update_date, String all,String mac,String so_id)
	{

		String json = "";

		// 3. build jsonObject
		JSONObject jsonObject = new JSONObject();
		try {

			jsonObject.put("territory_id", territory_id);
			jsonObject.put("last_update_date", last_update_date);
			jsonObject.put("all", all);
			jsonObject.put("mac", mac);
			jsonObject.put("so_id", so_id);

		} catch (JSONException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

		json = jsonObject.toString();

		return json;
	}


	public static String Child_territory_Json(String so_id, String group_id,String mac)
	{

		String json = "";

		// 3. build jsonObject
		JSONObject jsonObject = new JSONObject();
		try {

			jsonObject.put("so_id", so_id);
			jsonObject.put("group_id", group_id);
			jsonObject.put("mac", mac);

		} catch (JSONException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

		json = jsonObject.toString();

		return json;
	}

	public static String getclaims_Json(String store_id, String last_update_date, String all,String mac,String so_id)
    {
        
        String json = "";
        
        // 3. build jsonObject
        JSONObject jsonObject = new JSONObject();
        try {
            
            jsonObject.put("store_id", store_id);
            jsonObject.put("last_update_date", last_update_date);
            jsonObject.put("all", all);
			jsonObject.put("mac", mac);
			jsonObject.put("so_id", so_id);
            
        } catch (JSONException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
        
        json = jsonObject.toString();
        
        return json;
    }
}
