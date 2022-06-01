package com.arena.print;

import android.content.Context;

import com.arena.smc.sales.LoginActivity;

public class URL {
	
	//public static String DOMAIN_LOGIN="http://202.126.120.118/sales_track1/index.php/login_api/";

	public static String DOMAIN_LOGIN="http://202.126.120.118/sales_track/index.php/login_api/";
	public static String DOMAIN_LEAVE="http://202.126.120.118/sales_track/index.php/leave_api/";
	public static String DOMAIN_PRODUCT="http://202.126.120.118/sales_track/index.php/product_api/";
	public static String login2="http://202.126.120.118/sales_track/index.php/login_api/";

    //LOGIN
	public static String LOGIN=DOMAIN_LOGIN+"check_login";
	public static String IN=DOMAIN_LOGIN+"daily_login";
	public static String OUT=DOMAIN_LOGIN+"daily_logout";
	public static String LUNCH_BREAK=DOMAIN_LOGIN+"daily_lunch_time";
	
	//LEAVE
	public static String LEAVE_TYPE=DOMAIN_LEAVE+"leave_type_list";
	public static String LEAVE_SUBMIT=DOMAIN_LEAVE+"appy_leave";
	public static String LEAVE_APPLY_LIST=DOMAIN_LEAVE+"leave_list";
	public static String LEAVE_DETAILS=DOMAIN_LEAVE+"leave_details";
	
	//PRODUCT
	public static String PRODUCT_CATAGORY=DOMAIN_PRODUCT+"product_category";
	public static String PRODUCT_RETAILER="http://202.126.120.118/sales_track/index.php/product_api/shop_list";
	public static String PRODUCT_SUB_CATAGORY=DOMAIN_PRODUCT+"product_subcategory";
	public static String PRODUCT_LIST="http://202.126.120.118/sales_track/index.php/product_api/product_list";
	public static String PRODUCT_STOCK="http://202.126.120.118/sales_track/index.php/product_api/product_stock_list";
	public static String PRODUCT_ORDER_SUBMIT="http://202.126.120.118/sales_track/index.php/product_api/add_order";
	public static String PRODUCT_PREVIOUS_ORDER="http://202.126.120.118/sales_track/index.php/product_api/order_list";
	public static String PRODUCT_PREVIOUS_ORDER_DETAILS="http://202.126.120.118/sales_track/index.php/product_api/order_details";
	public static String PRODUCT_STATUS_SUBMIT="http://202.126.120.118/sales_track/index.php/product_api/update_order";
	public static String PRODUCT_STROCK_LIST="http://202.126.120.118/sales_track/index.php/product_api/product_stock_list";
	public static String PRODUCT_ORDER_DETAILS="http://202.126.120.118/sales_track/index.php/product_api/order_details";
	public static String PRODUCT_RETURN_ORDER="http://202.126.120.118/sales_track/index.php/product_api/add_return_order";
	public static String PRODUCT_RETURN_ORDER_LIST="http://202.126.120.118/sales_track/index.php/product_api/return_order_list";
	public static String SHOP_ROUTE_LIST="http://202.126.120.118/sales_track/index.php/shop_api/route_list";
	public static String ROUTE_LIST="http://202.126.120.118/sales_track/index.php/shop_api/route_list";
	//RETAILER
/*	public static String ROUTE_LIST="http://202.126.120.118/sales_track/index.php/shop_api/route_list";
	public static String RETAILER_SUBMIT="http://202.126.120.118/sales_track/index.php/shop_api/add_shop";
*/	
	//VISIT REPORT
	public static String VISIT_RETAILER="http://202.126.120.118/sales_track/index.php/visit_api/shop_list";
	public static String VISIT_SO="http://202.126.120.118/sales_track/index.php/visit_api/so_list";
	public static String VISIT_ADD="http://202.126.120.118/sales_track/index.php/visit_api/add_visit";
	public static String VISIT_REPORT_LIST="http://202.126.120.118/sales_track/index.php/visit_api/visit_list";



	//url_address
	 public static String Address_url="http://maps.googleapis.com/maps/api/geocode/json?latlng=";


	 //URL Shop JSON
	 public static String SHOPNAMEID="http://202.126.120.118/sales_track/index.php/shop_api/route_list";
	 public static String PROODUCT_ORDER_WISE_REPORT="http://202.126.120.118/sales_track/index.php/product_api/product_order";
	 public static String OUTLET_WISE_ORDERLIST="http://202.126.120.118/sales_track/index.php/product_api/all_order_outletwise";
	 public static String SHOP_LIST_JSON = "http://202.126.120.118/sales_track/index.php/shop_api/shop_list";
	 
	 
	//PRODUCT
	 
	 public static String PRODUCT_PREVIOUS_ORDER_JSON="http://202.126.120.118/sales_track/index.php/product_api/order_list";
	 //---------------
	 public static String PRODUCT_STROCK_LIST_JSON="http://202.126.120.118/sales_track/index.php/product_api/product_stock_list";
	 
	 public static String PRODUCT_ORDER_LIST_EDIT = "http://202.126.120.118/sales_track/index.php/product_api/order_edit";
	 
	 public static String PRODUCT_ORDER_RECORDED = "http://202.126.120.118/sales_track/index.php/product_api/order_recored";
	 
	 public static String PRODUCT_ORDER_SUBMIT_JSON="http://202.126.120.118/sales_track/index.php/product_api/add_order";
	 
	 public static String PRODUCT_NO_ORDER_SUBMIT_JSON="http://202.126.120.118/sales_track/index.php/product_api/no_order";
	 
	 public static String PRODUCT_ORDER_DETAILS_JSON="http://202.126.120.118/sales_track/index.php/product_api/return_order_details";
	 
	 public static String PRODUCT_STATUS_SUBMIT_JSON="http://202.126.120.118/sales_track/index.php/product_api/update_order";
	
	 public static String PRODUCT_STATUS_SUBMIT_RETURN="http://202.126.120.118/sales_track/index.php/product_api/update_return_order";

	 
	 public static String ROOT_LIST_JSON="http://202.126.120.118/sales_track/index.php/shop_api/route_list";
	 
	 public static String BRAND_LIST_JSON="http://202.126.120.118/sales_track/index.php/product_api/brand_list";
	 
	 public static String CATEGORY_LIST_JSON="http://202.126.120.118/sales_track/index.php/product_api/category_list";
	 
	 
	//RETAILER
		public static String ROUTE_LIST_JSON="http://202.126.120.118/sales_track/index.php/shop_api/route_list";
		
		public static String RETAILER_SUBMIT_JSON="http://202.126.120.118/sales_track/index.php/shop_api/add_shop";
		
		public static String RETAILER_UPDATE_JSON="http://202.126.120.118/sales_track/index.php/shop_api/update_shop";
		
		public static String RETAILER_DELETE_JSON = "http://202.126.120.118/sales_track/index.php/shop_api/delete_shop";
		
		public static String EMPLOYEE_LOGIN_HISTORY_WISE_REPORT="http://202.126.120.118/sales_track/index.php/product_api/employee_order_history";
		//LOGIN
		public static String IN_JSON = "http://202.126.120.118/sales_track/index.php/login_api/daily_login";


		
		public static String OUT_JSON = "http://202.126.120.118/sales_track/index.php/login_api/daily_logout";
		public static String LUNCH_BREAK_JSON="http://202.126.120.118/sales_track/index.php/login_api/daily_lunch_time";
		
		
		//LEAVE
		public static String LEAVE_APPLY_LIST_JSON = "http://202.126.120.118/sales_track/index.php/leave_api/leave_list";
		public static String LEAVE_TYPE_JSON = "http://202.126.120.118/sales_track/index.php/leave_api/leave_type_list";
		public static String LEAVE_SUBMIT_JSON="http://202.126.120.118/sales_track/index.php/leave_api/appy_leave";
		
		//VISIT REPORT JSON
		public static String VISIT_RETAILER_JSON="http://202.126.120.118/sales_track/index.php/visit_api/shop_list";
		public static String vISIT_SO_JSON="http://202.126.120.118/sales_track/index.php/visit_api/so_list";
		public static String VISIT_ADD_JSON="http://202.126.120.118/sales_track/index.php/visit_api/add_visit";
		public static String VISIT_REPORT_LIST_JSON="http://202.126.120.118/sales_track/index.php/visit_api/visit_list";
		
		 public static String PRODUCT_RETAILER_LIST="http://202.126.120.118/sales_track/index.php/product_api/shop_list";
		 
		 public static String  VISIT_DISTRIBUTOR_LIST ="http://202.126.120.118/sales_track/index.php/visit_api/get_distributor";
		 
		 public static String  VISIT_SALES_LIST ="http://202.126.120.118/sales_track/index.php/visit_api/get_so";
		 
		 public static String VISIT_ROUTE_LIST ="http://202.126.120.118/sales_track/index.php/visit_api/get_route";
		 
		 public static String VISIT_OUTLET_LIST = "http://202.126.120.118/sales_track/index.php/visit_api/get_outlat";
		public static String VISIT_LIST ="http://202.126.120.118/sales_track/index.php/visit_api/visit_list"; 
		 
		 // Return Product
		 
		 public static String PRODUCT_RETURN_ORDER_="http://202.126.120.118/sales_track/index.php/product_api/return_order_list";
		 
		 public static String PRODUCT_LIST_JSON="http://202.126.120.118/sales_track/index.php/product_api/product_list";
		 
		 public static String PRODUCT_ORDER_SUBMIT_RETURN="http://202.126.120.118/sales_track/index.php/product_api/add_return_order";
		 
		 public static String PRODUCT_ORDER_DETAILS_RETURN="http://202.126.120.118/sales_track/index.php/product_api/return_order_details";
		 
		 // Print
		 public static String PRINT_JSON = "http://202.126.120.118/sales_track/index.php/product_api/print_invoice";

			public static String distributor_stock = "http://202.126.120.118/sales_track/index.php//product_api/distributor_stock";


    public static  Context context;
}
