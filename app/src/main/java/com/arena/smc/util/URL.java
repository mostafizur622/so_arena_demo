package com.arena.smc.util;

import android.content.Context;
import android.content.SharedPreferences;
import android.preference.PreferenceManager;
import android.util.Log;

public class URL {

    Context context;

    public URL(Context context) {
        this.context = context;
        Log.e("context1234", "Null");
    }
    public String DOMAIN = getPreference("get_url"); /// live
    public static String DOMAIN1 = "http://182.160.103.236:8079/api_data200_retrives/"; /// live
    //public String DOMAIN = "http://202.126.123.157/BLVMS/index.php/";/// live
    //production------------------------------------------------------------------------------------
    // public  static String DOMAIN = "http://202.126.123.157/smc_test/api_data174_retrives/";
    // public static String DOMAIN = "http://182.160.103.236:8079/api_data174_retrives/";

    public String TikarMSG_Table = DOMAIN + "get_ticker_message.json";
    public String Login_Table = DOMAIN + "user_login.json";
    public String ChangePassword = DOMAIN + "change_password.json";
    public String Thana_Table = DOMAIN + "get_thana.json";
    public String Product_Group = DOMAIN + "get_product_by_product_group.json";
    public String Outlate_visit_info = DOMAIN + "get_outlet_visit_information_report.json";
    public String Market_Table = DOMAIN + "get_market_list.json";
    public String Outlet_Categories_Table_URL = DOMAIN + "get_outlet_category.json";
    public String Outlet_Table_URL = DOMAIN + "get_outlet_list.json";
    public String DELETED_MEMO_LOG = DOMAIN + "deleted_memo_log.json";
    public String Product_Categories_Table_URL = DOMAIN + "get_product_categories.json";
    public String Product_Type_Table_URL = DOMAIN + "get_product_types.json";
    public String Product_Table = DOMAIN + "get_product_list.json";
    public String Received_Product_Table = DOMAIN + "get_challan_list.json";
    public String Ncp_Challan = DOMAIN + "get_ncp_challan_list.json";
    public String Ncp_ChallanList = DOMAIN + "get_so_ncp_challan_list.json";
    public String Ncp_ChallanListRcv = DOMAIN + "get_ncp_challan_list.json";
    public String GET_DAYCLOSE = DOMAIN + "get_day_close.json";
    public String Bonus_Policy = DOMAIN + "get_policy_list_v2.json";
    public String Bonus_Policy_Outlet = DOMAIN + "get_outlet_group.json";

    public String Offer_Type = DOMAIN + "get_offer_type.json";

    public String Measurement_Unit_Table = DOMAIN + "get_measurement_units.json";
    public String Measurement_Unit__Details_Table = DOMAIN + "get_product_units.json";
    public String Current_Stock_Table = DOMAIN + "get_current_stock.json";
    public String NGO_Institutes_Table = DOMAIN + "get_ngo_institutes.json";
    public String Pharmacy_Table = DOMAIN + "get_pharmacy.json";
    public String Weeks_Table = DOMAIN + "get_weeks.json";
    public String Bank_Branch_Table = DOMAIN + "get_bank_branch.json";

    public String SMC_Products_Target_Table = DOMAIN + "get_product_target.json";
    public String Monthly_Outlet_Coverage_Target_Table = DOMAIN + "";
    public String Monthly_Effective_Call_Target_Table = DOMAIN + "";
    public String Visit_Plan_Table = DOMAIN + "get_visit_list.json";
    public String Territory_Table = DOMAIN + "get_territory.json";
    public String Child_Territory_Table = DOMAIN + "get_child_territories.json";
    public String Get_LAST_ATTENDANCE = DOMAIN + "so_check_in_out_last_row.json";
    public String DoctorName_Table = DOMAIN + "get_doctor_list.json";
    public String product_combination_Table = DOMAIN + "get_product_combination_list.json";
    public String product_Distibutor_combination_Table = DOMAIN + "get_dist_product_combination_list.json";
    //public  String Product_price_Table = DOMAIN +"get_product_price_list.json";
    public String Product_price_Table = DOMAIN + "get_product_price_v2.json";
    public String Product_project_price_Table = DOMAIN + "get_project_price.json";
    public String Product_Distibutor_price_Table = DOMAIN + "get_dist_product_price_list.json";
    public String GET_OUTLET_VISIT = DOMAIN + "get_outlet_visit.json";
    public String CreditCollectionList = DOMAIN + "credit_collection_list.json";
    public String GetBounus = DOMAIN + "get_bonus_product_list.json";
    public String GetCurrentStock = DOMAIN + "get_current_stock.json";
    public String GetMetarials = DOMAIN + "get_inventory_status.json";
    public String GetReturnChallan = DOMAIN + "get_return_challan.json";
    public String CreatetReturnChallan = DOMAIN + "create_return_challan.json";
    public String NCPCreatetReturnChallan = DOMAIN + "create_so_ncp_return_challan1.json";
    public String NCPCOLLECTION = DOMAIN + "update_ncp_collection_list.json";
    public String Get_NCPCOLLECTION = DOMAIN + "get_ncp_collection_list.json";
    public String Get_NCP_STOCK = DOMAIN + "get_ncp_stock.json";
    public String UPDATE_NCP_STOCK = DOMAIN + "update_ncp_stock";
    public String GET_DOCTOR_VISIT_HISTORY = DOMAIN + "get_doctor_visit_history.json";
    public String GET_DOCTOR_VISIT_PLAN = DOMAIN + "get_user_doctor_visit_plan_list.json";
    public String GET_GIFT_ISSUE = DOMAIN + "get_gift_issue.json";
    public String GET_DEPOSIT_LIST = DOMAIN + "get_deposit_list.json";
    public String GET_PAYMENTS = DOMAIN + "get_collection_list.json";
    public String GET_CreditCollection = DOMAIN + "get_credit_collection_list.json";
    public String Get_SO_TrackingTime = DOMAIN + "live_sales_tracking.json";
    public String GetTerritoryThana = DOMAIN + "get_territory_thana.json";
    public String GetDepositBalance = DOMAIN + "get_deposit_balance.json";
    public String GetInstrument = DOMAIN + "get_instrument_type.json";
    public String GET_NCP_VAT_PRICE = DOMAIN + "get_product_vat_price_list.json";
    public String GET_SD_VAT = DOMAIN + "get_sd_product.json";
    public String GET_MARKET_INACTIVE_PRODUCT = DOMAIN + "territory_wise_market_product_controls.json";

    public String Inbox_Designation_Table = DOMAIN + "get_user_groups.json";
    public String General_Notice_Table = DOMAIN + "get_inbox_message.json";
    public String Current_Promotion = DOMAIN + "get_promotion_message.json";
    public String GetInboxMessage = DOMAIN + "get_inbox_message.json";

    public String SO_Claims = DOMAIN + "create_claim";
    public String GetClaimsList = DOMAIN + "get_claim_list.json";
    public String giftIssue = DOMAIN + "giftitem_received.json";
    public String get_doctor_type = DOMAIN + "get_doctor_type.json";
    public String get_doctor_qualification = DOMAIN + "get_doctor_qualification.json";
    public String DoctorVisit = DOMAIN + "create_doctor_visit.json";
    public String SessionPush = DOMAIN + "update_sessions.json";
    public String SessionPull = DOMAIN + "get_sessions.json";
    public String SessionProductPull = DOMAIN + "get_session_product_history.json";
    public String TargetPull = DOMAIN + "get_target_list.json";
    public String OutOfVisitPlan = DOMAIN + "create_out_of_plan.json";

    public String Attendance_push = DOMAIN + "so_check_in_out.json";
    public String UpdatePushTime = DOMAIN + "update_data_push_time.json";
    public String TotalMemoPush = DOMAIN + "create_total_memo.json";
    public String DayClose = DOMAIN + "create_day_close.json";
    public String SubmitNCPRequisition = DOMAIN + "create_temp_return_challans";
    public String SubmitProductRequisition = DOMAIN + "create_so_product_requisition";
    public String GetNcpReport = DOMAIN + "get_ncp_report.json";
    public String GetProductRequisitionReport = DOMAIN + "get_so_product_requisition_list.json";
    public String Update_So_Current_Inventory = DOMAIN + "update_so_current_inventory.json";
    public String BonusParty = DOMAIN + "get_stamp_target_info.json";
    public String Get_Memo_List = DOMAIN + "get_memo_list.json";
    public String CallBack_Memo_List = DOMAIN + "callback_memo_list.json";
    public String GetInstrumentNo = DOMAIN + "get_installment_no.json";
    public String NCP_REMARKS_LIST = DOMAIN + "get_ncp_type.json";
    public String get_token = DOMAIN + "get_ncp_type.json";

    //push data
    public String Create_Market = DOMAIN + "create_market.json";
    public String Create_Outlet = DOMAIN + "create_outlet.json";
    public String Create_temp_Outlet = DOMAIN + "create_temp_outlet.json";
    //public  String Create_Outlet = "http://192.168.0.183/pushdata.php";
    public String Challan_Received = DOMAIN + "challan_received.json";
    public String Ncp_Challan_Received = DOMAIN + "ncp_return_challan_received.json";
    public String CreateDoctor = DOMAIN + "create_doctor.json";
    public String Doctor_Visit = DOMAIN + "create_doctor_visit.json";
    public String Memos = DOMAIN + "create_memo.json";
    public String SO_Send_MSG = DOMAIN + "send_message";
    public String OutOfPlanVisitEntry = DOMAIN + "";
    public String Create_Clinic = DOMAIN + "";
    public String PostDeposite = DOMAIN + "create_deposit";
    public String Payment = DOMAIN + "create_payment";
    public String PUSH_CREDIT_COLLECTION = DOMAIN + "update_credit_collection.json";
    public String CREATE_NCP_MEMO = DOMAIN + "create_ncp_memo.json";
    public String PUSH_SO_Tracking = DOMAIN + "map_sales_tracking.json";
    public String DELETE_MEMOS = DOMAIN + "delete_memo";
    public String DELETE_OUTLET = DOMAIN + "delete_outlets";
    public String DELETE_DEPOSIT = DOMAIN + "delete_deposits";
    public String OUTLET_Visit = DOMAIN + "create_outlet_visit.json";
    public String TradeOfferPolicy = DOMAIN + "policy_bonus_applicable_checking.json";
    public String CreateInstrumentNo = DOMAIN + "create_installment_no";
    public String CurrentStockwithoutBatch = DOMAIN + "get_current_stock_without_batch.json";
    public String Attendance_history = DOMAIN + "so_check_in_out_history.json";
    public String PRODUCT_HISTORY_Table = DOMAIN + "get_product_wise_open_bonus_and_price_combination.json";
    public String GET_SO_STOCK_CHECK_DATA_FROM_APPS = DOMAIN + "get_so_stock_check_data_from_apps.json";

    public String WATER_PRODUCT_PRICE = DOMAIN + "get_hotel_resturent_product_price_list.json";
    public String WATER_PRODUCT_COMBINATION = DOMAIN + "get_hotel_resturent_product_combination_list.json";
    public String GET_PRODUCT_FRACTION_SLABE = DOMAIN + "get_product_fraction_slab.json";
    public String OUTLET_PERMISSION = DOMAIN + "get_outlet_permission_list.json";
    public String TEMP_OUTLET_STATUS = DOMAIN + "get_temp_outlet_status.json";
    public String GET_PENDING_OUTLET_LIST = DOMAIN + "get_pending_temp_outlet_list.json";
    public String GET_NCP_REPLACMENT_SETTING =   DOMAIN+"get_replace_product_web_setting.json";
    public String GET_BONUS_TARGET =  DOMAIN+"get_territory_trade_offer_target.json";
    public String IGNORE_OUTLET_FOR_POLICY =  DOMAIN+"get_so_outlet_list_for_policy_slab.json";

    public String getPreference(String key) {

        String value = "";
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(com.arena.print.URL.context);
        value = prefs.getString(key, "NO PREFERENCE");

        return value;
    }
}
