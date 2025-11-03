package com.arena.smc.sales;

import static android.content.ContentValues.TAG;

import static com.arena.smc.HelperClass.BonusTargetHelper.CREATE_BONUS_TARGET_TABLE;
import static com.arena.smc.HelperClass.NcpMemoHelper.CREATE_NCP_MEMO_DETAILS_TABLE;
import static com.arena.smc.HelperClass.NcpMemoHelper.CREATE_NCP_MEMO_TABLE;
import static com.arena.smc.HelperClass.SpecialPolicyHelper.CREATE_IGNORE_OUTLET_FOR_POLICY_TABLE;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import android.app.Application;
import android.content.ContentValues;
import android.content.Context;
import android.content.ClipData.Item;
import android.database.Cursor;
import android.database.sqlite.SQLiteAbortException;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.icu.text.RelativeDateTimeFormatter;
import android.text.TextUtils;
import android.util.Log;
import android.widget.Toast;

import com.arena.bonusPolicy.PolicyBonusProduct;
import com.arena.bonusPolicy.PolicyID;
import com.arena.bonusPolicy.PolicyProduct;
import com.arena.bonusPolicy.PolicyWiseSlab;
import com.arena.smc.util.TempData;
import com.google.gson.Gson;

public class DatabaseHandler extends SQLiteOpenHelper {

    // All Static variables
    // Database Version
    private static final int DATABASE_VERSION = 2;

    // Database Name
    public static final String DATABASE_NAME = "sales_db_v_" + TempData.APP_VERSION_FOR_PUSH+".db";

    // Contacts table name


    private static final String TABLE_SESSION = "session";
    private static final String TABLE_BONUS_ITEMS = "bonus_items";
    private static final String TABLE_SESSION_PRODUCT = "session_product";
    private static final String TABLE_FRACTION_SLABE = "product_fraction_slab";
    public static final String TABLE_SD_PERCENTAGE = "sd_percentage";
    public static final String TABLE_MARKET_INACTIVE_PRODUCT = "market_product_controls";

    private static final String TABLE_DOCTOR_TYPE = "doctor_type";
    private static final String TABLE_DOCTOR_QUALIFICATION = "doctor_qualification";
    private static final String TABLE_DOCTOR = "doctor_registration";
    private static final String TABLE_DOCTOR_VISIT = "doctor_visit";
    private static final String TABLE_DOCTOR_DETAILS = "doctor_details";

    private static final String TABLE_INBOX_MESSAGES = "inbox_messages";
    private static final String TABLE_OUTBOX_MESSAGES = "outbox_messages";
    private static final String TABLE_DESIGNATION = "designation";

    private static final String TABLE_LOCATIONS = "locations";
    private static final String TABLE_CREDIT_COLLECTION = "credit_collections";
    private static final String TABLE_PRODUCT_COMBINATIONS = "product_combinations";
    private static final String TABLE_DISTIBUTOR_PRODUCT_COMBINATIONS = "distributor_product_combinations";
    private static final String TABLE_PRODUCT_PRICE = "product_prices";
    private static final String TABLE_DISTIBUTOR_PRODUCT_PRICE = "distibutor_product_prices";
    private static final String TABLE_PAYMENTS = "payments";
    private static final String TABLE_CURRENT_PROMOTIONS = "current_promotions";
    private static final String TABLE_CURRENT_PROMOTION_PRODUCTS = "current_promotion_products";
    private static final String TABLE_PRODUCT_RETURNS = "product_returns";
    private static final String TABLE_PRODUCT_RETURNS_NCB = "ncp_returns";

    private static final String TABLE_HOTEL_RESTAURANT_PRICE = "water_product_prices";
    private static final String TABLE_HOTEL_RESTAURANT_PRODUCT_COMBINATION = "water_product_combination";


    private static final String TABLE_BONUSES = "bonuses";

    private static final String TABLE_VAN_STOCK = "van_stocks";
    private static final String TABLE_SO_STOCK = "so_stocks";
    private static final String TABLE_NCP_STOCK = "ncp_stocks";


    private static final String TABLE_PRODUCT_BOOLEAN = "product_boolean_table";
    private static final String TABLE_PRODUCT = "products";
    private static final String TABLE_OUTLET = "outlets";
    private static final String TABLE_TEMP_OUTLET = "temp_outlets";
    private static final String TABLE_OUTLET_PERMISSION = "outlet_permission";

    private static final String TABLE_MARKET = "markets";
    private static final String TABLE_BONUS_TYPE = "bonus_type";

    private static final String TABLE_BONUS_DETAILS = "bonus_details";
    private static final String TABLE_GIFT_ISSUE = "gift_issue";
    private static final String TABLE_GIFT_ISSUE_DETAILS = "gift_issue_details";
    private static final String TABLE_MARQUE = "marquee";
    private static final String TABLE_THANA = "thana";
    private static final String TABLE_NGO = "ngo";
    private static final String TABLE_PRODUCT_CATEGORY = "product_categories";
    private static final String TABLE_CHALLAN = "challan";
    private static final String TABLE_CHALLAN_DETAILS = "challan_details";
    private static final String TABLE_CHALLAN_NCP = "ncp_challan";
    private static final String TABLE_CHALLAN_DETAILS_NCP = "ncp_challan_details";


    private static final String TABLE_CLINIC = "clinic";
    public static final String TABLE_NCP_PRODUCT_REPLACEMENT = "ncp_product_replacement";
    private static final String TABLE_PRODUCTS_TARGET = "products_target";
    private static final String TABLE_OFFER = "offer_type";
    private static final String TABLE_MONTHLY_EFFECTIVE_CALL = "monthly_effective_call";
    private static final String TABLE_MONTHLY_OUTLET_COVERAGE = "monthly_outlet_coverage";
    private static final String TABLE_UNIT = "unit";
    private static final String TABLE_ATTENDANCE = "attendance";

    private static final String TABLE_GENERAL_NOTICE = "general_notice";
    private static final String TABLE_INSTRUMENT_TYPE = "instrument_type";
    private static final String TABLE_INSTRUMENT = "instrument";
    private static final String TABLE_INSTRUMENT_NO = "instrument_no";
    private static final String TABLE_SALES_WEEKS = "sales_weeks";
    public static final String TABLE_NCP_PRICE_AND_VAT = "ncp_price_and_vat";
    private static final String TABLE_POST_DEPOSIT = "deposits";

    private static final String TABLE_MEMOS = "memos";
    private static final String TABLE_MEMOS_LOG = "memos_LOG";
    private static final String TABLE_MEMOS_DETAILS_LOG = "memo_details_LOG";
    private static final String TABLE_MEMO_DETAILS = "memo_details";

    private static final String TABLE_MEMOS_TEMP = "memos_temp";
    private static final String TABLE_MEMO_DETAILS_TEMP = "memo_details_temp";

    private static final String TABLE_DELETE_MEMOS = "delete_memos";
    private static final String TABLE_DELETE_MEMO_DETAILS = "delete_memo_details";

    private static final String TABLE_MEMO_DETAILS_BATCH_EXP = "memo_details_batch_exp";
    private static final String TABLE_NCP_REMARKS = "ncp_remarks_list";

    private static final String TABLE_SO = "soTable";
    private static final String TABLE_BANK_BANCH = "bank_banch";
    private static final String TABLE_TERITORY = "territory";
    private static final String TABLE_PRODUCT_TYPE = "product_types";
    private static final String TABLE_OUTLET_CATEGORY = "outlet_categories";
    private static final String TABLE_VISIT_PLAN = "visit_plans";

    private static final String TABLE_CLAIM_TYPE = "claim_type";
    private static final String TABLE_CLAIMS = "claims";
    private static final String TABLE_CLAIM_DETAILS = "claim_datails";
    private static final String TABLE_PRODUCT_HISTORY = "product_history";
    private static final String TABLE_PRODUCT_HISTORY_FOR_OPER_PRICE = "product_history_for_open_price";
    private static final String TABLE_PRODUCT_HISTORY_OTHER_FOR_SLABS_V2 = "product_price_other_for_slabs_v2";


    private static final String KEY_ID = "_id";
    private static final String KEY_OUTLET_ID = "outlet_id";
    private static final String KEY_DATE = "date";
    private static final String KEY_MEMO_NO = "memo_no";
    private static final String KEY_MEMO_VALUE = "memo_value";
    private static final String KEY_COLLECT_DATE = "collect_date";
    private static final String KEY_INST_TYPE = "inst_type";
    private static final String KEY_DUE_AMOUNT = "due_amount";
    private static final String KEY_PAID_AMOUNT = "paid_amount";


    String[] credit_collection_table_Columns = {"_id", "outlet_id", "date", "memo_no", "memo_value", "collect_date", "inst_type", "due_amount", "paid_amount"};

    SQLiteDatabase db1;

    public DatabaseHandler(Context context) {

        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    // Creating Tables
    @Override
    public void onCreate(SQLiteDatabase db) {

        //.................................DiscountBonusPolicyToExcludingOutletGroupSo ...............................................

        String DiscountBonusPolicyToExcludingOutletGroupSo  = "CREATE TABLE IF NOT EXISTS " + "DiscountBonusPolicyToExcludingOutletGroupSo" + "("
                + "id" + " INTEGER PRIMARY KEY," +
                "_id" + " VARCHAR," +
                "discount_bonus_policy_id" + " VARCHAR," +
                "create_for" + " VARCHAR," +
                "reffrence_id" + " VARCHAR," +
                "for_so_sr" + " VARCHAR," +
                "updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" +
                ")";

        db.execSQL(DiscountBonusPolicyToExcludingOutletGroupSo);



        //.................................product_price_other_for_slabs_v2 ...............................................

        String product_price_other_for_slabs_v2  = "CREATE TABLE IF NOT EXISTS " + "product_price_other_for_slabs_v2" + "("
                + "id" + " INTEGER PRIMARY KEY," +
                "product_combination_id" + " INT," +
                "type" + " INT," +
                "reference_id" + " INT," +
                "price" + " decimal," +                  //no need to app
                "updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" +
                ")";
        db.execSQL(product_price_other_for_slabs_v2);

  //.................................ncp product ncp replacement ...............................................

        String ncp_product_replacement  = "CREATE TABLE IF NOT EXISTS " + TABLE_NCP_PRODUCT_REPLACEMENT + "("
                + "id" + " INTEGER PRIMARY KEY," +
                "from_product_id" + " VARCHAR," +
                "replacement_product_id" + " VARCHAR," +
                "is_active" + " INT," +
                "updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" +
                ")";
        db.execSQL(ncp_product_replacement);



        //.................................Special_Group ...............................................

        String special_group  = "CREATE TABLE IF NOT EXISTS " + "special_group" + "("
                + "id" + " INTEGER PRIMARY KEY," +
                "pid" + " VARCHAR," +
                "name" + " VARCHAR," +
                "remarks" + " VARCHAR," +
                "start_date" + " DATE," +
                "end_date" + " DATE," +
                "is_dist" + " VARCHAR," +
                "updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" +
                ")";
        db.execSQL(special_group);

        //.................................Special_Group_Details ...............................................

        String special_group_details  = "CREATE TABLE IF NOT EXISTS " + "special_group_details" + "("
                + "id" + " INTEGER PRIMARY KEY," +
                "_id" + " VARCHAR," +
                "special_group_id" + " VARCHAR," +
                "create_for" + " VARCHAR," +
                "reffrence_id" + " VARCHAR," +
                "updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" +
                ")";
        db.execSQL(special_group_details);

        //.................................Product_combination_list .......................................................

        String product_combination_list  = "CREATE TABLE IF NOT EXISTS " + "product_combination_list" + "("
                + "id" + " INTEGER PRIMARY KEY," +
                "_id" + " VARCHAR," +
                "name" + " VARCHAR," +
                "effective_date" + " VARCHAR," +
                "create_for" + " VARCHAR," +
                "reference_id" + " VARCHAR," +
                "combined_qty" + " VARCHAR," +
                "updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" +
                ")";
        db.execSQL(product_combination_list);

        //.................................Product_combination_list_details ...............................................

        String Product_combination_list_details_v2  = "CREATE TABLE IF NOT EXISTS " + "Product_combination_list_details_v2" + "("
                + "id" + " INTEGER PRIMARY KEY," +
                "_id" + " VARCHAR," +
                "combination_id" + " VARCHAR," +
                "product_id" + " VARCHAR," +
                "product_combination_id" + " VARCHAR," +
                "updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" +
                ")";

        db.execSQL(Product_combination_list_details_v2);

        //.................................DiscountBonusPolicyToSpecialGroupSo ...............................................

        String DiscountBonusPolicyToSpecialGroupSo  = "CREATE TABLE IF NOT EXISTS " + "DiscountBonusPolicyToSpecialGroupSo" + "("
                + "id" + " INTEGER PRIMARY KEY," +
                "_id" + " VARCHAR," +
                "discount_bonus_policy_id" + " VARCHAR," +
                "create_for" + " VARCHAR," +
                "reffrence_id" + " VARCHAR," +
                "updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" +
                ")";

        db.execSQL(DiscountBonusPolicyToSpecialGroupSo);

        //.................................DiscountBonusPolicyOptionExclusionProduct ...............................................

        String DiscountBonusPolicyOptionExclusionProduct  = "CREATE TABLE IF NOT EXISTS " + "DiscountBonusPolicyOptionExclusionProduct" + "("
                + "id" + " INTEGER PRIMARY KEY," +
                "discount_bonus_policy_id" + " VARCHAR," +
                "discount_bonus_policy_option_id" + " VARCHAR," +
                "product_id" + " VARCHAR," +
                "min_qty" + " VARCHAR," +
                "updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" +
                ")";

        db.execSQL(DiscountBonusPolicyOptionExclusionProduct);

        //.................................DiscountBonusPolicyOptionExclusionProduct ...............................................

        String DiscountBonusPolicyOptionInclusionProduct  = "CREATE TABLE IF NOT EXISTS " + "DiscountBonusPolicyOptionInclusionProduct" + "("
                + "id" + " INTEGER PRIMARY KEY," +
                "discount_bonus_policy_id" + " VARCHAR," +
                "discount_bonus_policy_option_id" + " VARCHAR," +
                "product_id" + " VARCHAR," +
                "min_qty" + " VARCHAR," +
                "updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" +
                ")";

        db.execSQL(DiscountBonusPolicyOptionInclusionProduct);


        //.................................product history...............................................................
        String CREATE_PRODUCT_HISTORY = "CREATE TABLE IF NOT EXISTS " + TABLE_PRODUCT_HISTORY + "("
                + "_id" + " INTEGER PRIMARY KEY," +
                "is_bonus" + " INTEGER," +
                "start_date" + " DATETIME," +
                "end_date" + " DATETIME," +
                "product_id" + " INTEGER," +
                "combination_id" + " INTEGER " +
                ")";
        db.execSQL(CREATE_PRODUCT_HISTORY);

        //.................................product history For open price ..................................................
        String CREATE_PRODUCT_HISTORY_FOR_OPEN_PRICE = "CREATE TABLE IF NOT EXISTS " + TABLE_PRODUCT_HISTORY_FOR_OPER_PRICE + "("
                + "_id" + " INTEGER PRIMARY KEY," +
                "is_bonus" + " INTEGER," +
                "start_date" + " DATETIME," +
                "end_date" + " DATETIME," +
                "product_id" + " INTEGER," +
                "combination_id" + " INTEGER " +
                ")";
        db.execSQL(CREATE_PRODUCT_HISTORY_FOR_OPEN_PRICE);


        String CREATE_PRODUCT_FRACTION_SLABE = "CREATE TABLE IF NOT EXISTS " + TABLE_FRACTION_SLABE + "("
                + "_id" + " INTEGER PRIMARY KEY," +
                "sales_qty" + " INTEGER," +
                "bonus_qty" + " INTEGER," +
                "base_qty" + " INTEGER," +
                "use_for_sale" + " INTEGER," +
                "use_for_bonus" + " INTEGER," +
                "product_id" + " INTEGER," +
                "updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" +
                ")";
        db.execSQL(CREATE_PRODUCT_FRACTION_SLABE);

        //.................................outlet delete...........................................
        String CREATE_OUTLET_VISIT = "CREATE TABLE IF NOT EXISTS " + "outlet_visit" + "("
                + "_id" + " INTEGER PRIMARY KEY," +
                "outlet_id" + " VARCHAR," +
                "so_id" + " INTEGER," +
                "latitude" + " DOUBLE," +
                "longitude" + " DOUBLE," +
                "isPushed" + " INTEGER," +
                "updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" +
                ")";
        db.execSQL(CREATE_OUTLET_VISIT);


        //.................................outlet delete...........................................
        String CREATE_OUTLET_DALETE = "CREATE TABLE IF NOT EXISTS " + "outlet_delete" + "("
                + "_id" + " INTEGER PRIMARY KEY," +
                "outlet_id" + " VARCHAR," +
                "isPushed" + " INTEGER," +
                "updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" +
                ")";
        db.execSQL(CREATE_OUTLET_DALETE);


        String CREATE_fiscal_years = "CREATE TABLE IF NOT EXISTS " + "fiscal_years" + "("
                + "_id" + " INTEGER PRIMARY KEY," +
                "fiscal_year_code" + " VARCHAR," +
                "fiscal_year_id" + " INTEGER," +
                "updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" +
                ")";
        db.execSQL(CREATE_fiscal_years);


        //.................................outlet delete...........................................
        String CREATE_DEPOSIT_DALETE = "CREATE TABLE IF NOT EXISTS " + "deposit_delete" + "("
                + "_id" + " INTEGER PRIMARY KEY," +
                "deposit_id" + " VARCHAR," +
                "isPushed" + " INTEGER," +
                "updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" +
                ")";
        db.execSQL(CREATE_DEPOSIT_DALETE);


        //.................................Deposit_Balance..........................................
        String CREATE_Deposit_Balance = "CREATE TABLE IF NOT EXISTS " + "deposit_balance" + "("
                + "_id" + " INTEGER PRIMARY KEY," +
                "deposit_balance_amount" + " DOUBLE," +
                "instrument_type_id" + " INTEGER" +
                ")";
        db.execSQL(CREATE_Deposit_Balance);


        //.................................doctor_visit_plan...........................................
        String CREATE_GPS_TRACKING_TIME = "CREATE TABLE IF NOT EXISTS " + "gps_tracking_time" + "("
                + "_id" + " INTEGER PRIMARY KEY," +
                "start_time" + " TIME," +
                "end_time" + " TIME," +
                "interval" + " INTEGER" +
                ")";
        db.execSQL(CREATE_GPS_TRACKING_TIME);


        //-------------------Bonus Item Table--------------------------
        String CREATE_BONUS_ITEM_TABLE = "CREATE TABLE IF NOT EXISTS " + TABLE_BONUS_ITEMS + "("
                + "_id" + " INTEGER PRIMARY KEY," +
                "outlet_id" + " VARCHAR," +
                "product_id" + " INTEGER," +
                "quantity" + " DOUBLE," +
                "is_draft" + " INTEGER," +
                "updated_at" + " DATETIME" +
                ")";
        db.execSQL(CREATE_BONUS_ITEM_TABLE);

        //.................................thana_territory...........................................
        String CREATE_THANA_TERRITORY = "CREATE TABLE IF NOT EXISTS " + "thana_territory" + "("
                + "_id" + " INTEGER PRIMARY KEY," +
                "thana_id" + " INTEGER," +
                "territory_id" + " INTEGER" +
                ")";
        db.execSQL(CREATE_THANA_TERRITORY);

        //.................................doctor_visit_plan...........................................
        String CREATE_GPS_TRACKER = "CREATE TABLE IF NOT EXISTS " + "gps_tracker" + "("
                + "_id" + " INTEGER PRIMARY KEY," +
                "so_id" + " INTEGER," +
                "latitude" + " DOUBLE," +
                "longitude" + " DOUBLE," +
                "gps_bts" + " VARCHAR," +
                "isPushed" + " INTEGER," +
                "updated_at" + " DATETIME" +
                ")";
        db.execSQL(CREATE_GPS_TRACKER);

        //.................................doctor_visit_plan...........................................
        String CREATE_DOCTOR_VISIT_PLAN = "CREATE TABLE IF NOT EXISTS " + "doctor_visit_plan" + "("
                + "_id" + " INTEGER PRIMARY KEY," +
                "territory_id" + " INTEGER," +
                "market_id" + " INTEGER," +
                "doctor_id" + " INTEGER," +
                "visit_plan_date" + " DATE" +
                ")";
        db.execSQL(CREATE_DOCTOR_VISIT_PLAN);


        //.................................Product Return SO Stock...........................................
        String CREATE_PRODUCT_RETURN_SO_STOCK = "CREATE TABLE IF NOT EXISTS " + "product_return_so_stock" + "("
                + "_id" + " INTEGER PRIMARY KEY," +
                "quantity" + " DOUBLE," +
                "product_return_id" + " INTEGER," +
                "so_stock_id" + " INTEGER" +
                ")";
        db.execSQL(CREATE_PRODUCT_RETURN_SO_STOCK);


        //.................................MEMOS...........................................
        String CREATE_MEMOS_DRAFT = "CREATE TABLE IF NOT EXISTS " + "memos_draft" + "("
                + "_id" + " INTEGER PRIMARY KEY," +
                "isPushed" + " INTEGER," +
                "ngo_ins_id" + " INTEGER," +
                "project_id" + " INTEGER," +
                "outlet_id" + " VARCHAR," +
                "market_id" + " VARCHAR" +
                ")";
        db.execSQL(CREATE_MEMOS_DRAFT);


//.....................................Bonus Party Reports...........................................
        String BonusParty = "CREATE TABLE IF NOT EXISTS " + "bonus_party" + "("
                + "_id" + " INTEGER PRIMARY KEY," +
                "so_id" + " INTEGER," +
                "market_id" + " INTEGER," +
                "outlet_id" + " INTEGER," +
                "bonus_party_id" + " INTEGER," +
                "product_id" + " INTEGER," +
                "fiscal_year_id" + " INTEGER," +
                "target_quantity" + " DOUBLE," +
                "achieve_quantity" + " DOUBLE," +
                "call_quantity" + " DOUBLE," +
                "stump" + " DOUBLE," +
                "isPushed" + " INTEGER," +
                "updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" +
                ")";
        db.execSQL(BonusParty);


//.....................................Sales Targets...........................................
        String SalesTarget = "CREATE TABLE IF NOT EXISTS " + "sales_targets" + "("
                + "_id" + " INTEGER PRIMARY KEY," +
                "sale_target_id" + " INTEGER," +
                "so_id" + " INTEGER," +
                "territory_id" + " INTEGER," +
                "fiscal_year_id" + " INTEGER," +
                "month_id" + " INTEGER," +
                "product_id" + " INTEGER," +
                "target_quantity" + " DOUBLE," +
                "achieve_quantity" + " DOUBLE," +
                "target_amount" + " DOUBLE," +
                "achieve_amount" + " DOUBLE," +
                "isPushed" + " INTEGER," +
                "updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" +
                ")";
        db.execSQL(SalesTarget);


//.....................................SO Targets...........................................
        String SOTarget = "CREATE TABLE IF NOT EXISTS " + "so_targets" + "("
                + "_id" + " INTEGER PRIMARY KEY," +
                "so_target_id" + " INTEGER," +
                "so_id" + " INTEGER," +
                "territory_id" + " INTEGER," +
                "type_id" + " INTEGER," +  //1 for OC,2 for EC and 3 for Session
                "fiscal_year_id" + " INTEGER," +
                "month_id" + " INTEGER," +
                "target_pharma_oc" + " DOUBLE," +
                "achieve_pharma_oc" + " DOUBLE," +
                "target_non_pharma_oc" + " DOUBLE," +
                "achieve_non_pharma_oc" + " DOUBLE," +
                "target_pharma_ec" + " DOUBLE," +
                "achieve_pharma_ec" + " DOUBLE," +
                "target_non_pharma_ec" + " DOUBLE," +
                "achieve_non_pharma_ec" + " DOUBLE," +
                "target_session" + " DOUBLE," +
                "achieve_session" + " DOUBLE," +
                "target_participient" + " DOUBLE," +
                "achieve_participient" + " DOUBLE," +
                "isPushed" + " INTEGER," +
                "updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" +
                ")";
        db.execSQL(SOTarget);


//.................................................Matarial Conditions..............................		
        String Matarial = "CREATE TABLE IF NOT EXISTS " + "matarials" + "("
                + "_id" + " INTEGER PRIMARY KEY," +
                "id" + " INTEGER," +
                "name" + " VARCHAR"
                + ")";
        db.execSQL(Matarial);
//.....................
        String CREATE_SESSION_TABLE = "CREATE TABLE IF NOT EXISTS " + TABLE_SESSION + "("
                + "_id" + " INTEGER PRIMARY KEY," +
                "session_name" + " VARCHAR," +
                "session_id" + " INTEGER," +
                "is_held" + " INTEGER," +
                "male" + " INTEGER," +
                "female" + " INTEGER," +
                "Latitude" + " DOUBLE," +
                "Longitude" + " DOUBLE," +
                "isPushed" + " INTEGER," +
                "isgiftpushed" + " INTEGER," +
                "updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" + ")";
        db.execSQL(CREATE_SESSION_TABLE);

        String CREATE_SESSION_PRODUCT_TABLE = "CREATE TABLE IF NOT EXISTS " + TABLE_SESSION_PRODUCT + "("
                + "_id" + " INTEGER PRIMARY KEY," +
                "session_id" + " INTEGER," +
                "product_id" + " INTEGER," +
                "quantity" + " DOUBLE" + ")";
        db.execSQL(CREATE_SESSION_PRODUCT_TABLE);


        String CREATE_SESSION_NOG_PROJECT = "CREATE TABLE IF NOT EXISTS " + "Outlet_Project_relation" + "("
                + "_id" + " INTEGER PRIMARY KEY," +
                "outlet_id" + " INTEGER," +
                "product_price_id" + " INTEGER," +
                "start_Date" + " DATETIME," +
                "end_dateta" + " DATETIME," +
                "project_id" + " INTEGER" + ")";
        db.execSQL(CREATE_SESSION_NOG_PROJECT);


        String CREATE_DOCTOR_TYPE_TABLE = "CREATE TABLE IF NOT EXISTS " + TABLE_DOCTOR_TYPE + "("
                + "_id" + " INTEGER PRIMARY KEY," +
                "doctor_type_id" + " INTEGER, " +
                "type_name" + " VARCHAR, " +
                "updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" +
                ")";
        db.execSQL(CREATE_DOCTOR_TYPE_TABLE);


        String CREATE_DOCTOR_QUALIFICATION_TABLE = "CREATE TABLE IF NOT EXISTS " + TABLE_DOCTOR_QUALIFICATION + "("
                + "_id" + " INTEGER PRIMARY KEY," +
                "doctor_type_id" + " INTEGER, " +
                "qualification_id" + " INTEGER, " +
                "qualification_name" + " VARCHAR, " +
                "updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" +
                ")";
        db.execSQL(CREATE_DOCTOR_QUALIFICATION_TABLE);


        String CREATE_DOCTOR = "CREATE TABLE IF NOT EXISTS " + TABLE_DOCTOR + "("
                + "_id" + " INTEGER PRIMARY KEY," +
                "so_id" + " INTEGER," +
                "doctor_id" + " VARCHAR," + //D-SO-GetTime
                "territory_id" + " INTEGER," +
                "thana_id" + " INTEGER," +
                "market_id" + " VARCHAR," +
                "outlet_id" + " INTEGER," +
                "doctor_name" + " VARCHAR," +
                "sex" + " VARCHAR," +
                "qualification_id" + " INTEGER," +
                "doctor_type_id" + " INTEGER," +
                "clinic_name" + " VARCHAR," +
                "is_active" + " INTEGER," +
                "isPushed" + " INTEGER," +
                "updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" +
                ")";
        db.execSQL(CREATE_DOCTOR);


        //.................................DOCTOR VISIT...........................................
        String CREATE_DOCTOR_VISIT = "CREATE TABLE IF NOT EXISTS " + TABLE_DOCTOR_VISIT + "("
                + "_id" + " INTEGER PRIMARY KEY," +
                "so_id" + " INTEGER," +
                "territory_id" + " INTEGER," +
                "place_of_visit" + " VARCHAR," +
                "night_halting" + " VARCHAR," +
                "thana_id" + " INTEGER," +
                "market_id" + " INTEGER," +
                "pharmacy_id" + " INTEGER," +
                "clinic_name" + " VARCHAR," +
                "doctor_id" + " INTEGER," +
                "visit_id" + " VARCHAR," +
                "date" + " DATE," +
                "visit_date_time" + " DATETIME," +
                "lati" + " DOUBLE," +
                "longi" + " DOUBLE," +
                "isPushed" + " INTEGER," +
                "isgiftpushed" + " INTEGER," +
                "updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" +
                ")";
        db.execSQL(CREATE_DOCTOR_VISIT);


        //.................................DOCTOR DETAILS...........................................
        String CREATE_DOCTOR_DETAILS = "CREATE TABLE IF NOT EXISTS " + TABLE_DOCTOR_DETAILS + "("
                + "_id" + " INTEGER PRIMARY KEY," +
                "so_id" + " INTEGER," +
                "visit_id" + " VARCHAR," + //-id
                "product_id" + " INTEGER," +
                "product_type" + " VARCHAR," +
                "product_qty" + " DOUBLE," +
                "updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" +
                ")";
        db.execSQL(CREATE_DOCTOR_DETAILS);


        String CREATE_CLAIM_TYPE_TABLE = "CREATE TABLE IF NOT EXISTS " + TABLE_CLAIM_TYPE + "("
                + "_id" + " INTEGER PRIMARY KEY," +
                "claim_id" + " INTEGER," +
                "claim_name" + " VARCHAR" + ")";
        db.execSQL(CREATE_CLAIM_TYPE_TABLE);


        String CREATE_CLAIMS_TABLE = "CREATE TABLE IF NOT EXISTS " + TABLE_CLAIMS + "("
                + "_id" + " INTEGER PRIMARY KEY," +
                "challan_no" + " VARCHAR," +
                "claim_id" + " VARCHAR," +
                "claim_date" + " DATE," +
                "claim_by" + " INTEGER," +
                "ispushed" + " INTEGER," +
                "status" + " VARCHAR" + ")";
        db.execSQL(CREATE_CLAIMS_TABLE);


        String CREATE_CLAIM_DETAILS_TABLE = "CREATE TABLE IF NOT EXISTS " + TABLE_CLAIM_DETAILS + "("
                + "_id" + " INTEGER PRIMARY KEY," +
                "claim_id" + " VARCHAR," +
                "claim_type" + " INTEGER," +
                "product_id" + " INTEGER," +
                "quantity" + " DOUBLE," +
                "expire_date" + " DATE," +
                "batch_no" + " VARCHAR" + ")";
        db.execSQL(CREATE_CLAIM_DETAILS_TABLE);

        String CREATE_TABLE_VISIT_PLAN_TABLE = "CREATE TABLE IF NOT EXISTS " + TABLE_VISIT_PLAN + "("
                + "_id" + " INTEGER PRIMARY KEY," +
                "visit_plan_id" + " INTEGER," +
                "visit_plan_date" + " VARCHAR," +
                "market_id" + " VARCHAR," +
                "so_id" + " INTEGER," +
                "description" + " VARCHAR, " +
                "isPushed" + " INTEGER, " +
                "updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" + ")";
        db.execSQL(CREATE_TABLE_VISIT_PLAN_TABLE);

        String CREATE_LOCATIONS_TABLE = "CREATE TABLE IF NOT EXISTS " + TABLE_LOCATIONS + "("
                + "_id" + " INTEGER PRIMARY KEY," +
                "location_id" + " INTEGER," +
                "location_name" + " VARCHAR," +
                "thana_id" + " INTEGER," +
                //"updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))"+ ")";
                "updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" + ")";
        //DATETIME((DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME')), 'LOCALTIME')DATETIME((DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME')), 'LOCALTIME')
        db.execSQL(CREATE_LOCATIONS_TABLE);


        String CREATE_CREDIT_COLLECTION_TABLE = "CREATE TABLE IF NOT EXISTS " + TABLE_CREDIT_COLLECTION + "("
                + KEY_ID + " INTEGER PRIMARY KEY," +
                KEY_OUTLET_ID + " VARCHAR," +
                KEY_DATE + " DATE," +
                KEY_MEMO_NO + " VARCHAR," +
                KEY_MEMO_VALUE + " DOUBLE," +
                KEY_COLLECT_DATE + " DATE," +
                KEY_INST_TYPE + " INTEGER," +
                KEY_DUE_AMOUNT + " DOUBLE," +
                KEY_PAID_AMOUNT + " DOUBLE," +
                "isPushed" + " INTEGER, " +
                "updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" + ")";
        db.execSQL(CREATE_CREDIT_COLLECTION_TABLE);


        String CREATE_PRODUCT_COMBINATIONS_TABLE = "CREATE TABLE IF NOT EXISTS " + TABLE_PRODUCT_COMBINATIONS + "("
                + "_id" + " INTEGER PRIMARY KEY," +
                "product_id" + " INTEGER," +
                "combination_id" + " INTEGER," +
                "min_quantity" + " DOUBLE," +
                "price" + " DOUBLE," +
                "effective_date" + " DATE," +
                "slab_id" + " INTEGER," +
                "product_price_id" + " INTEGER," +
                "updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" + ")";
        db.execSQL(CREATE_PRODUCT_COMBINATIONS_TABLE);


        String CREATE_Project_PRODUCT_COMBINATIONS_TABLE = "CREATE TABLE IF NOT EXISTS " + "Project_Price_combination " + "("
                + "_id" + " INTEGER PRIMARY KEY," +
                "product_id" + " INTEGER," +
                "combination_id" + " INTEGER," +
                "product_price_id" + " INTEGER," +
                "min_quantity" + " DOUBLE," +
                "price" + " DOUBLE," +
                "effective_date" + " DATE," +
                "updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" + ")";
        db.execSQL(CREATE_Project_PRODUCT_COMBINATIONS_TABLE);


        String CREATE_DISTIBUTOR_PRODUCT_COMBINATIONS_TABLE = "CREATE TABLE IF NOT EXISTS " + TABLE_DISTIBUTOR_PRODUCT_COMBINATIONS + "("
                + "_id" + " INTEGER PRIMARY KEY," +
                "product_id" + " INTEGER," +
                "combination_id" + " INTEGER," +
                "min_quantity" + " DOUBLE," +
                "price" + " DOUBLE," +
                "effective_date" + " DATE," +
                "updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" + ")";
        db.execSQL(CREATE_DISTIBUTOR_PRODUCT_COMBINATIONS_TABLE);


        String CREATE_HOTEL_RESTAURANT_COMBINATIONS_TABLE = "CREATE TABLE IF NOT EXISTS " + TABLE_HOTEL_RESTAURANT_PRODUCT_COMBINATION + "("
                + "_id" + " INTEGER PRIMARY KEY," +
                "product_id" + " INTEGER," +
                "combination_id" + " INTEGER," +
                "min_quantity" + " DOUBLE," +
                "price" + " DOUBLE," +
                "effective_date" + " DATE," +
                "updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" + ")";
        db.execSQL(CREATE_HOTEL_RESTAURANT_COMBINATIONS_TABLE);


        String CREATE_PRODUCT_PRICE_TABLE = "CREATE TABLE IF NOT EXISTS " + TABLE_PRODUCT_PRICE + "("
                + "_id" + " INTEGER PRIMARY KEY," +
                "product_id" + " INTEGER," +
                "target_custommer" + " INTEGER," +
                "institute_id" + " INTEGER," +
                "project_id" + " INTEGER," +
                "vat" + " DOUBLE," +
                "has_combination" + " INTEGER," +
                "price" + " DOUBLE," +
                "effective_date" + " DATE," +
                "updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" + ")";
        db.execSQL(CREATE_PRODUCT_PRICE_TABLE);

        String CREATE_PROJECT_PRODUCT_PRICE_TABLE = "CREATE TABLE IF NOT EXISTS " + "Project_product_prices " + "("
                + "_id" + " INTEGER PRIMARY KEY," +
                "product_id" + " INTEGER," +
                "target_custommer" + " INTEGER," +
                "institute_id" + " INTEGER," +
                "product_price_id" + " INTEGER," +
                "project_id" + " INTEGER," +
                "vat" + " DOUBLE," +
                "has_combination" + " INTEGER," +
                "price" + " DOUBLE," +
                "effective_date" + " DATE," +
                "updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" + ")";
        db.execSQL(CREATE_PROJECT_PRODUCT_PRICE_TABLE);


        String CREATE_DISTIBUTOR_PRODUCT_PRICE_TABLE = "CREATE TABLE IF NOT EXISTS " + TABLE_DISTIBUTOR_PRODUCT_PRICE + "("
                + "_id" + " INTEGER PRIMARY KEY," +
                "product_id" + " INTEGER," +
                "target_custommer" + " INTEGER," +
                "institute_id" + " INTEGER," +
                "vat" + " DOUBLE," +
                "has_combination" + " INTEGER," +
                "price" + " DOUBLE," +
                "effective_date" + " DATE," +
                "updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" + ")";
        db.execSQL(CREATE_DISTIBUTOR_PRODUCT_PRICE_TABLE);

        String CREATE_HOTEL_RESTAURANT_PRICE_TABLE = "CREATE TABLE IF NOT EXISTS " + TABLE_HOTEL_RESTAURANT_PRICE + "("
                + "_id" + " INTEGER PRIMARY KEY," +
                "product_id" + " INTEGER," +
                "target_custommer" + " INTEGER," +
                "institute_id" + " INTEGER," +
                "vat" + " DOUBLE," +
                "has_combination" + " INTEGER," +
                "price" + " DOUBLE," +
                "effective_date" + " DATE," +
                "updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" + ")";
        db.execSQL(CREATE_HOTEL_RESTAURANT_PRICE_TABLE);
		
		/*memo_no	varchar
		memo_value	double
		due_amount	double
		paid_amount	double
		inst_type	int 
		bank_branch_id	int 
		collect_date	date
		memo_date	date
		is_pushed	int */


        String CREATE_PAYMENTS_TABLE = "CREATE TABLE IF NOT EXISTS " + TABLE_PAYMENTS + "("
                + "_id" + " INTEGER PRIMARY KEY," +
                "payment_temp_id" + " INTEGER," +
                "outlet_id" + " INTEGER," +
                "memo_no" + " VARCHAR," +
                "memo_value" + " DOUBLE," +
                "due_amount" + " DOUBLE," +
                "paid_amount" + " DOUBLE," +
                "inst_type" + " INTEGER," +
                "inst" + " INTEGER," +
                "bank_branch_id" + " INTEGER," +
                "collect_date" + " DATE," +
                "memo_date" + " DATE," +
                "is_pushed" + " INTEGER," +
                "is_credit_collection" + " DOUBLE," +
                "tax_amount" + " DOUBLE," +
                "tax_no" + " VARCHAR," +
                "instrument_no" + " INTEGER," +
                "payment_id" + " VARCHAR," +
                "updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" + ")";
        db.execSQL(CREATE_PAYMENTS_TABLE);
		
		
		/*_id	int	primary key	
		so_id	int		
		message	varchar		
		message_id	int*/


        String CREATE_CURRENT_PROMOTIONS_TABLE = "CREATE TABLE IF NOT EXISTS " + TABLE_CURRENT_PROMOTIONS + "("
                + "_id" + " INTEGER PRIMARY KEY," +
                "so_id" + " INTEGER," +
                "current_promotion_id" + " INTEGER," +
                "message" + " VARCHAR," +
                "message_id" + " INTEGER" + ")";
        db.execSQL(CREATE_CURRENT_PROMOTIONS_TABLE);
		
		/*_id	int
		current_promotion_id	int
		product_id*/


        String CREATE_CURRENT_PROMOTION_PRODUCTS_TABLE = "CREATE TABLE IF NOT EXISTS " + TABLE_CURRENT_PROMOTION_PRODUCTS + "("
                + "_id" + " INTEGER PRIMARY KEY," +
                "current_promotion_id" + " INTEGER," +
                "product_id" + " INTEGER," +
                "updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" + ")";
        db.execSQL(CREATE_CURRENT_PROMOTION_PRODUCTS_TABLE);
		
		
		/*_id	int
		so_id	int
		product_id	int
		quantity	double
		unit	int
		batch_no	varchar
		expire_date	date
		product_category_id	int
		remarks	varchar*/


        //........................................PRODUCT RETURN..................................................

        String CREATE_PRODUCT_RETURNS_TABLE = "CREATE TABLE IF NOT EXISTS " + TABLE_PRODUCT_RETURNS + "("
                + "_id" + " INTEGER PRIMARY KEY," +
                "so_id" + " INTEGER," +
                "temp_id" + " INTEGER," +
                "challan_no" + " INTEGER," +
                "challan_date" + " DATE," +
                "product_id" + " INTEGER," +
                "quantity" + " DOUBLE," +
                "unit" + " INTEGER," +
                "batch_no" + " VARCHAR," +
                "expire_date" + " DATE," +
                "product_category_id" + " INTEGER," +
                "remarks" + " VARCHAR," +
                "inventory_status_id" + " INTEGER," +
                "so_stock_id" + " INTEGER," +
                "isPushed" + " INTEGER," +
                "updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" + ")";
        db.execSQL(CREATE_PRODUCT_RETURNS_TABLE);
		
		/*_id	int 
		message	varchar
		message_date	date*/


        String CREATE_INBOX_MESSAGES_TABLE = "CREATE TABLE IF NOT EXISTS " + TABLE_INBOX_MESSAGES + "("
                + "_id" + " INTEGER PRIMARY KEY," +
                "message" + " VARCHAR," +
                "message_id" + " INTEGER," +
                "message_date" + " DATE," +
                "updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" + ")";

        db.execSQL(CREATE_INBOX_MESSAGES_TABLE);


        String CREATE_DESIGNATION_TABLE = "CREATE TABLE IF NOT EXISTS " + TABLE_DESIGNATION + "("
                + "_id" + " INTEGER PRIMARY KEY," +
                "designation_id" + " INTEGER," +
                "designation_name" + " VARCHAR," +
                "updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" + ")";
        db.execSQL(CREATE_DESIGNATION_TABLE);

        String CREATE_OUTBOX_MESSAGES_TABLE = "CREATE TABLE IF NOT EXISTS " + TABLE_OUTBOX_MESSAGES + "("
                + "_id" + " INTEGER PRIMARY KEY," +
                "message" + " VARCHAR," +
                "send_to" + " INTEGER," +
                "message_date" + " DATE," +
                "ispushed" + " INTEGER" + ")";
        db.execSQL(CREATE_OUTBOX_MESSAGES_TABLE);
		
		
		/*_id	int
		mother_product_id	int
		mother_product_qty	double
		bonus_product_id	int
		bonus_product_qty	double
		start_date	date
		end_date	date*/


        String CREATE_BONUSES_TABLE = "CREATE TABLE IF NOT EXISTS " + TABLE_BONUSES + "("
                + "_id" + " INTEGER PRIMARY KEY," +
                "mother_product_id" + " INTEGER," +
                "mother_product_qty" + " DOUBLE," +
                "bonus_product_id" + " INTEGER," +
                "bonus_product_qty" + " DOUBLE," +
                "start_date" + " DATE," +
                "end_date" + " DATE," +
                "updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" + ")";
        db.execSQL(CREATE_BONUSES_TABLE);


        //...........................................VAN TABLE......................................
        String CREATE_VAN_TABLE = "CREATE TABLE IF NOT EXISTS " + TABLE_VAN_STOCK + "("
                + "_id" + " INTEGER PRIMARY KEY," +
                "so_id" + " INTEGER," +
                "product_id" + " INTEGER," +
                "quantity" + " DOUBLE," +
                "unit" + " DOUBLE," +
                "product_category_id" + " INTEGER," +
                "batch_no" + " VARCHAR," +
                "expire_date" + " DATE," +
                "current_inventory_id" + " INTEGER," +
                "product_type_id" + " INTEGER," +
                "so_stock_id" + " INTEGER," +
                "updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" + ")";
        db.execSQL(CREATE_VAN_TABLE);

        //.......................................... SO STOCK TABLE.....................................
        String CREATE_SO_TABLE = "CREATE TABLE IF NOT EXISTS " + TABLE_SO_STOCK + "("
                + "_id" + " INTEGER PRIMARY KEY," +
                "so_id" + " INTEGER," +
                "product_id" + " INTEGER," +
                "quantity" + " DOUBLE," +
                "unit" + " DOUBLE," +
                "product_category_id" + " INTEGER," +
                "batch_no" + " VARCHAR," +
                "expire_date" + " DATE," +
                "current_inventory_id" + " INTEGER," +
                "product_type_id" + " INTEGER," +
                "updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" + ")";
        db.execSQL(CREATE_SO_TABLE);


        //...........................................NCP RETURN Collection............................................
        String CREATE_PRODUCT_RETURNS_NCB = "CREATE TABLE IF NOT EXISTS " + TABLE_PRODUCT_RETURNS_NCB + "("
                + "_id" + " INTEGER PRIMARY KEY," +
                "so_id" + " INTEGER," +
                "market_id" + " VARCHAR," +
                "outlet_id" + " VARCHAR," +
                "challan_no" + " VARCHAR," +
                "challan_date" + " DATE," +
                "product_id" + " INTEGER," +
                "temp_id" + " VARCHAR," +
                "quantity" + " DOUBLE," +
                "provide_quantity" + " DOUBLE," +
                "unit" + " INTEGER," +
                "batch_no" + " VARCHAR," +
                "expire_date" + " DATE," +
                "product_category_id" + " INTEGER," +
                "remarks" + " VARCHAR," +
                "isPushed" + " INTEGER," +
                "remarks_type" + " VARCHAR," +
                "isStored" + " INTEGER," +
                "isReplaced" + " INTEGER," +
                "updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" + ")";
        db.execSQL(CREATE_PRODUCT_RETURNS_NCB);


        //.......................................... NCP STOCK TABLE.....................................
        String CREATE_SO_TABLE_NCP = "CREATE TABLE IF NOT EXISTS " + TABLE_NCP_STOCK + "("
                + "_id" + " INTEGER PRIMARY KEY," +
                "so_id" + " INTEGER," +
                "product_id" + " INTEGER," +
                "quantity" + " DOUBLE," +
                "unit" + " INTEGER," +
                "product_category_id" + " INTEGER," +
                "batch_no" + " VARCHAR," +
                "expire_date" + " DATE," +
                "current_inventory_id" + " INTEGER," +
                "product_type_id" + " INTEGER," +
                "isStored" + " INTEGER," +
                "updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" + ")";
        db.execSQL(CREATE_SO_TABLE_NCP);

        //.................................NCP CHALLAN(Pull)...................................
        String CREATE_NCP_CHALLAN = "CREATE TABLE IF NOT EXISTS " + TABLE_CHALLAN_NCP + "("
                + "_id" + " INTEGER PRIMARY KEY," +
                "so_id" + " INTEGER," +
                "chalan_id" + " INTEGER," +
                "chalan_no" + " VARCHAR," +
                "chalan_date" + " DATE," +
                "received_date" + " DATE," +
                "status" + " INTEGER," +
                "isProccesed" + " INTEGER," +
                "isAck" + " INTEGER," +
                "updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" +
                ")";
        db.execSQL(CREATE_NCP_CHALLAN);
        //.................................NCP CHALLAN DETAILS...........................................
        String CREATE_TABLE_CHALLAN_DETAILS_NCP = "CREATE TABLE IF NOT EXISTS " + TABLE_CHALLAN_DETAILS_NCP + "("
                + "_id" + " INTEGER PRIMARY KEY," +
                "so_id" + " INTEGER," +
                "chalan_id" + " INTEGER," +
                "chalan_no" + " VARCHAR," +
                "product_id" + " INTEGER," +
                "quantity" + " DOUBLE," +
                "unit" + " DOUBLE," +
                "batch_no" + " VARCHAR," +
                "expire_date" + " DATE," +
                "current_inventory_id" + " INTEGER," +
                "updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" +
                ")";
        db.execSQL(CREATE_TABLE_CHALLAN_DETAILS_NCP);


        //.........................................PRODUCT TABLE..........................................
        String CREATE_PRODUCT_TABLE = "CREATE TABLE IF NOT EXISTS " + TABLE_PRODUCT + "("
                + "_id" + " INTEGER PRIMARY KEY," +
                "so_id" + " INTEGER," +
                "product_id" + " INTEGER," +
                "product_name" + " VARCHAR," +
                "quantity" + " DOUBLE," +
                "qty_in_base" + " DOUBLE," +
                "product_category_id" + " INTEGER," +
                "product_type_id" + " INTEGER," +
                "product_order" + " DOUBLE," +
                "price_open_start" + " DATETIME," +
                "price_open_end" + " DATETIME," +
                "price_bonus_start" + " DATETIME," +
                "price_bonus_end" + " DATETIME," +
                "is_injectable" + " INTEGER," +
                "sale_unit_id" + " INTEGER," +
                "base_unit_id" + " INTEGER," +
                "is_virtual" + " INTEGER," +
                "parent_id" + " INTEGER," +
                "is_useable" + " INTEGER," +
                "product_display_name" + " VARCHAR," +
                "is_sd" + " VARCHAR," +
                "is_active" + " VARCHAR," +
                "updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" +
                ")";
        db.execSQL(CREATE_PRODUCT_TABLE);


        //.................................PRODUCT BOOLEAN TABLE...........................................
        String CREATE_TABLE_PRODUCT_BOOLEAN = "CREATE TABLE IF NOT EXISTS " + TABLE_PRODUCT_BOOLEAN + "("
                + "_id" + " INTEGER PRIMARY KEY," +
                "so_id" + " INTEGER," +
                "outlet_id" + " INTEGER," +
                "product_id" + " INTEGER," +
                "quantity" + " DOUBLE," +
                "boolean" + " VARCHAR," +
                "product_category_id" + " INTEGER," +
                "product_type_id" + " INTEGER," +
                "updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" +
                ")";
        db.execSQL(CREATE_TABLE_PRODUCT_BOOLEAN);


        //...............................OUTLET CATEGORY......................................................
        String CREATE_OUTLET_CATEGORY = "CREATE TABLE IF NOT EXISTS " + TABLE_OUTLET_CATEGORY + "("
                + "_id" + " INTEGER PRIMARY KEY," +
                "outlet_category_id" + " INTEGER," +
                "outlet_category_name" + " INTEGER," +
                "updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" +
                ")";
        db.execSQL(CREATE_OUTLET_CATEGORY);


        //...............................OUTLET TABLE......................................................
        String CREATE_OUTLET_TABLE = "CREATE TABLE IF NOT EXISTS " + TABLE_OUTLET + "("
                + "_id" + " INTEGER PRIMARY KEY," +
                "outlet_id" + " VARCHAR," +
                "so_id" + " INTEGER," +
                "territory_id" + " INTEGER," +
                "thana_id" + " INTEGER," +
                "market_id" + " VARCHAR," +
                "outlet_category_id" + " INTEGER," +
                "ngo_ins_id" + " INTEGER," +
                "project_id" + " INTEGER," +
                "outlet_name" + " VARCHAR," +
                "incharge_name" + " VARCHAR," +
                "owner_name" + " VARCHAR," +
                "mobile" + " VARCHAR," +
                "address" + " VARCHAR," +
                "outlet_code" + " VARCHAR," +
                "pharma_type" + " INTEGER," +
                "latitude" + " DOUBLE," +
                "langitude" + " DOUBLE," +
                "isNgo" + " INTEGER," +
                "isPushed" + " INTEGER," +
                "isDeactivated" + " INTEGER," +
                "bonus_party_type" + " INTEGER," +
                "isUpdated" + " INTEGER," +
                "is_within_group" + " INTEGER," +
                "updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" +
                ")";
        db.execSQL(CREATE_OUTLET_TABLE);

        //...............................TEMP OUTLET TABLE......................................................
        String CREATE_TEMP_OUTLET_TABLE = "CREATE TABLE IF NOT EXISTS " + TABLE_TEMP_OUTLET + "("
                + "_id" + " INTEGER PRIMARY KEY," +
                "outlet_id" + " VARCHAR," +
                "so_id" + " INTEGER," +
                "territory_id" + " INTEGER," +
                "thana_id" + " INTEGER," +
                "market_id" + " VARCHAR," +
                "outlet_category_id" + " INTEGER," +
                "ngo_ins_id" + " INTEGER," +
                "project_id" + " INTEGER," +
                "outlet_name" + " VARCHAR," +
                "incharge_name" + " VARCHAR," +
                "owner_name" + " VARCHAR," +
                "mobile" + " VARCHAR," +
                "address" + " VARCHAR," +
                "outlet_code" + " VARCHAR," +
                "pharma_type" + " INTEGER," +
                "latitude" + " DOUBLE," +
                "langitude" + " DOUBLE," +
                "isNgo" + " INTEGER," +
                "isPushed" + " INTEGER," +
                "isDeactivated" + " INTEGER," +
                "bonus_party_type" + " INTEGER," +
                "isUpdated" + " INTEGER," +
                "is_within_group" + " INTEGER," +
                "updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" +
                ")";
        db.execSQL(CREATE_TEMP_OUTLET_TABLE);



        //...............................OUTLET Permission TABLE......................................................
        String Outlet_Permission = "CREATE TABLE IF NOT EXISTS " + TABLE_OUTLET_PERMISSION + "("
                + "_id" + " INTEGER PRIMARY KEY," +
                "start_time" + " VARCHAR," +
                "end_time" + " INTEGER," +
                "no_of_outlet" + " INTEGER," +
                "updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" +
                ")";
        db.execSQL(Outlet_Permission);


        //.................................MARKET TABLE...........................................
        String CREATE_TABLE_MARKET = "CREATE TABLE IF NOT EXISTS " + TABLE_MARKET + "("
                + "_id" + " INTEGER PRIMARY KEY," +
                "so_id" + " INTEGER," +
                "thana_id" + " INTEGER," +
                "location_type_id" + " INTEGER," +
                "territory_id" + " INTEGER," +
                "market_name" + " VARCHAR," +
                "is_active" + " INTEGER," +
                "market_code" + " VARCHAR," +
                "address" + " VARCHAR," +
                "isDeactivated" + " INTEGER," +
                "market_id" + " VARCHAR," +
                "isPushed" + " INTEGER," +
                "updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" +
                ")";
        db.execSQL(CREATE_TABLE_MARKET);


        //.................................BONUS TYPE...........................................
        String CREATE_TABLE_BONUS_TABLE = "CREATE TABLE IF NOT EXISTS " + TABLE_BONUS_TYPE + "("
                + "_id" + " INTEGER PRIMARY KEY," +
                "so_id" + " INTEGER," +
                "market_id" + " VARCHAR," +
                "bonus_type_id" + " INTEGER," +
                "bonus_type_name" + " VARCHAR," +
                "updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" +
                ")";
        db.execSQL(CREATE_TABLE_BONUS_TABLE);

        //.................................BONUS DETAILS...........................................
        String CREATE_TABLE_BONUS_DETAILS = "CREATE TABLE IF NOT EXISTS " + TABLE_BONUS_DETAILS + "("
                + "_id" + " INTEGER PRIMARY KEY," +
                "so_id" + " INTEGER," +
                "outlet_id" + " INTEGER," +
                "product_id" + " INTEGER," +
                "target" + " DOUBLE," +
                "achieve" + " DOUBLE," +
                "stamp" + " DOUBLE," +
                "bonus_type_id" + " INTEGER," +
                "status" + " VARCHAR," +
                "updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" +
                ")";
        db.execSQL(CREATE_TABLE_BONUS_DETAILS);


        //.................................GIFT ISSUE...........................................
        String CREATE_TABLE_GIFT_ISSUE = "CREATE TABLE IF NOT EXISTS " + TABLE_GIFT_ISSUE + "("
                + "_id" + " INTEGER PRIMARY KEY," +
                "so_id" + " INTEGER," +
                "temp_id" + " INTEGER," +
                "outlet_id" + " INTEGER," +
                "gift_issue_id" + " VARCHAR," +
                "gift_issued_by" + " VARCHAR," +
                "gift_issue_date" + " DATE," +
                "memo_no" + " VARCHAR," +
                "isPushed" + " INTEGER," +
                "updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" +
                ")";
        db.execSQL(CREATE_TABLE_GIFT_ISSUE);


        //.................................GIFT ISSUE...........................................
        String CREATE_TABLE_GIFT_ISSUE_DETAILS = "CREATE TABLE IF NOT EXISTS " + TABLE_GIFT_ISSUE_DETAILS + "("
                + "_id" + " INTEGER PRIMARY KEY," +
                "gift_issue_id" + " VARCHAR," +
                "product_id" + " INTEGER," +
                "quantity" + " DOUBLE," +
                "updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" +
                ")";
        db.execSQL(CREATE_TABLE_GIFT_ISSUE_DETAILS);


        //.................................MARQUEE...........................................
        String CREATE_MARQUEE = "CREATE TABLE IF NOT EXISTS " + TABLE_MARQUE + "("
                + "_id" + " INTEGER PRIMARY KEY," +
                "marquee_id" + " INTEGER," +
                "marquee_name" + " VARCHAR," +
                "updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" + ")";
        db.execSQL(CREATE_MARQUEE);


        //.................................THANA...........................................
        String CREATE_THANA = "CREATE TABLE IF NOT EXISTS " + TABLE_THANA + "("
                + "_id" + " INTEGER PRIMARY KEY," +
                "thana_id" + " INTEGER," +
                "thana_name" + " VARCHAR," +
                "so_id" + " INTEGER," +
                "updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" +
                ")";
        db.execSQL(CREATE_THANA);


        //...................................NGO.........................................
        String CREATE_NGO = "CREATE TABLE IF NOT EXISTS " + TABLE_NGO + "("
                + "_id" + " INTEGER PRIMARY KEY," +
                "ngo_id" + " INTEGER," +
                "ngo_name" + " VARCHAR," +
                "updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" +
                ")";
        db.execSQL(CREATE_NGO);

        //.................................PRODUCT CATEGORY...........................................
        String CREATE_PRODCUCT_CATEGORY = "CREATE TABLE IF NOT EXISTS " + TABLE_PRODUCT_CATEGORY + "("
                + "_id" + " INTEGER PRIMARY KEY," +
                "so_id" + " INTEGER," +
                "category_id" + " INTEGER," +
                "category_name" + " VARCHAR," +
                "updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" +
                ")";
        db.execSQL(CREATE_PRODCUCT_CATEGORY);


        //.................................CHALLAN...........................................
        String CREATE_CHALLAN = "CREATE TABLE IF NOT EXISTS " + TABLE_CHALLAN + "("
                + "_id" + " INTEGER PRIMARY KEY," +
                "so_id" + " INTEGER," +
                "chalan_id" + " INTEGER," +
                "chalan_no" + " VARCHAR," +
                "chalan_date" + " DATE," +
                "received_date" + " DATE," +
                "status" + " INTEGER," +
                "isProccesed" + " INTEGER," +
                "isAck" + " INTEGER," +
                "updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" +
                ")";
        db.execSQL(CREATE_CHALLAN);


        //.................................CHALLAN DETAILS...........................................
        String CREATE_TABLE_CHALLAN_DETAILS = "CREATE TABLE IF NOT EXISTS " + TABLE_CHALLAN_DETAILS + "("
                + "_id" + " INTEGER PRIMARY KEY," +
                "so_id" + " INTEGER," +
                "chalan_id" + " INTEGER," +
                "chalan_no" + " VARCHAR," +
                "product_id" + " INTEGER," +
                "quantity" + " DOUBLE," +
                "received_quantity" + " DOUBLE," +
                "unit" + " DOUBLE," +
                "batch_no" + " VARCHAR," +
                "expire_date" + " DATE," +
                "current_inventory_id" + " INTEGER," +
                "updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" +

                ")";
        db.execSQL(CREATE_TABLE_CHALLAN_DETAILS);


        //.................................UNIT...........................................
        String CREATE_TABLE_UNIT = "CREATE TABLE IF NOT EXISTS " + TABLE_UNIT + "("
                + "_id" + " INTEGER PRIMARY KEY," +
                "so_id" + " INTEGER," +
                "unit_id" + " INTEGER," +
                "unit_name" + " VARCHAR," +
                "updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" +
                ")";
        db.execSQL(CREATE_TABLE_UNIT);


        //.................................Attendance...........................................
        String CREATE_TABLE_ATTENDANCE = "CREATE TABLE IF NOT EXISTS " + TABLE_ATTENDANCE + "("
                + "_id" + " INTEGER PRIMARY KEY," +
                "date" + " DATE," +
                "time" + " TIME," +
                "in_out" + " INTEGER," +
                "is_push" + " INTEGER," +
                "lat" + " VARCHAR," +
                "lan" + " VARCHAR," +
                "updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" +
                ")";
        db.execSQL(CREATE_TABLE_ATTENDANCE);


        //.................................UNIT_Details...........................................
        String CREATE_TABLE_UNIT_details = "CREATE TABLE IF NOT EXISTS " + "unit_details" + "("
                + "_id" + " INTEGER PRIMARY KEY," +
                "product_id" + " INTEGER," +
                "qty_in_base" + " INTEGER," +
                "unit_name" + " VARCHAR," +
                "measurement_unit_id" + " VARCHAR," +
                "updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" +
                ")";
        db.execSQL(CREATE_TABLE_UNIT_details);


        //.................................CLINIC...........................................
        String CREATE_TABLE_CLINIC = "CREATE TABLE IF NOT EXISTS " + TABLE_CLINIC + "("
                + "_id" + " INTEGER PRIMARY KEY," +
                "so_id" + " INTEGER," +
                "thana_id" + " INTEGER," +
                "market_id" + " VARCHAR," +
                "clinic_name" + " VARCHAR," +
                "address" + " VARCHAR," +
                "clinic_id" + " INTEGER," +
                "updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" +
                ")";
        db.execSQL(CREATE_TABLE_CLINIC);

        //.................................PRODCUT'S TARGET...........................................
        String CREATE_PRODUCTS_TARGET = "CREATE TABLE IF NOT EXISTS " + TABLE_PRODUCTS_TARGET + "("
                + "_id" + " INTEGER PRIMARY KEY," +
                "so_id" + " INTEGER," +
                "target_q" + " DOUBLE," +
                "target_v" + " DOUBLE," +
                "achievement_q" + " DOUBLE," +
                "achievement_v" + " DOUBLE," +
                "updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" +
                ")";
        db.execSQL(CREATE_PRODUCTS_TARGET);

 //.................................PRODCUT'S TARGET...........................................
        String CREATE_OFFER_TABLE = "CREATE TABLE IF NOT EXISTS " + TABLE_OFFER + "("
                + "_id" + " INTEGER PRIMARY KEY," +
                "offer_id" + " INTEGER," +
                "offer_name" + " VARCHAR," +
                "status" + " INTEGER," +
                "start_date" + " DATE," +
                "end_date" + " DATE," +
                "updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" +
                ")";
        db.execSQL(CREATE_OFFER_TABLE);


        //.................................MONTHLY EFFECTIVE CALL...........................................
        String CREATE_MONTHLY_EFFECTIVE_CALL = "CREATE TABLE IF NOT EXISTS " + TABLE_MONTHLY_EFFECTIVE_CALL + "("
                + "_id" + " INTEGER PRIMARY KEY," +
                "so_id" + " INTEGER," +
                "pharma" + " DOUBLE," +
                "non_pharma" + " DOUBLE," +
                "total" + " DOUBLE," +
                "updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" +
                ")";
        db.execSQL(CREATE_MONTHLY_EFFECTIVE_CALL);


        //.................................MONTHLY EFFECTIVE CALL...........................................
        String CREATE_MONTHLY_OUTLET_COVERAGE = "CREATE TABLE IF NOT EXISTS " + TABLE_MONTHLY_OUTLET_COVERAGE + "("
                + "_id" + " INTEGER PRIMARY KEY," +
                "so_id" + " INTEGER," +
                "phar_t" + " DOUBLE," +
                "phar_a" + " DOUBLE," +
                "non_phar_t" + " DOUBLE," +
                "non_phar_a" + " DOUBLE," +
                "ach_phar_t" + " DOUBLE," +
                "ach_phar_a" + " DOUBLE," +
                "ach_non_phar_t" + " DOUBLE," +
                "ach_non_phar_a" + " DOUBLE," +
                "updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" +
                ")";
        db.execSQL(CREATE_MONTHLY_OUTLET_COVERAGE);


        //.................................GENERAL NOTICE...........................................
        String CREATE_GENERAL_NOTICE = "CREATE TABLE IF NOT EXISTS " + TABLE_GENERAL_NOTICE + "("
                + "_id" + " INTEGER PRIMARY KEY," +
                "so_id" + " INTEGER," +
                "id" + " INTEGER," +
                "name" + " VARCHAR," +
                "updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" +
                ")";
        db.execSQL(CREATE_GENERAL_NOTICE);

        //.................................INSTRUMENT TYPE...........................................
        String CREATE_INSTRUMENT_TYPE = "CREATE TABLE IF NOT EXISTS " + TABLE_INSTRUMENT_TYPE + "("
                + "_id" + " INTEGER PRIMARY KEY," +
                "instrument_type_id" + " INTEGER," +
                "instrument_type_name" + " VARCHAR," +
                "updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" +
                ")";
        db.execSQL(CREATE_INSTRUMENT_TYPE);


        //.................................INSTRUMENT TYPE...........................................
        String CREATE_INSTRUMENT = "CREATE TABLE IF NOT EXISTS " + TABLE_INSTRUMENT + "("
                + "_id" + " INTEGER PRIMARY KEY," +
                "instrument_type_id" + " INTEGER," +
                "instrument_type_name" + " VARCHAR," +
                "updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" +
                ")";
        db.execSQL(CREATE_INSTRUMENT);


        //.................................INSTRUMENT NO...........................................
        String CREATE_INSTRUMENT_NO = "CREATE TABLE IF NOT EXISTS " + TABLE_INSTRUMENT_NO + "("
                + "_id" + " INTEGER PRIMARY KEY," +
                "instrument_no_id" + " INTEGER," +  ////???????????
                "instrument_no_name" + " VARCHAR," +  ////???????????
                "memo_no" + " VARCHAR," +
                "memo_value" + " DOUBLE," +
                "isUsed" + " INTEGER," +
                "payment" + " DOUBLE," +
                "payment_id" + " VARCHAR," +
                "isPushed" + " INTEGER," +
                "updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" +
                ")";
        db.execSQL(CREATE_INSTRUMENT_NO);


        //.................................SALES WEEK...........................................
        String CREATE_SALES_WEEKS = "CREATE TABLE IF NOT EXISTS " + TABLE_SALES_WEEKS + "("
                + "_id" + " INTEGER PRIMARY KEY," +
                "sales_week_id" + " INTEGER," +
                "sales_week_name" + " VARCHAR," +
                "updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" +
                ")";
        db.execSQL(CREATE_SALES_WEEKS);

  //.................................NCP Price And Vat...........................................
        String CREATE_NCP_PRICE_AND_VAT = "CREATE TABLE IF NOT EXISTS " + TABLE_NCP_PRICE_AND_VAT + "("
                + "_id" + " INTEGER PRIMARY KEY," +
                "product_id" + " INTEGER," +
                "price" + " DOUBLE," +
                "vat" + " DOUBLE," +
                "updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" +
                ")";
        db.execSQL(CREATE_NCP_PRICE_AND_VAT);


        //.................................PO¬ST DEPOSIT...........................................
        String CREATE_POST_DEPOSIT = "CREATE TABLE IF NOT EXISTS " + TABLE_POST_DEPOSIT + "("
                + "_id" + " INTEGER PRIMARY KEY," +
                "deposit_id" + " INTEGER," +
                "post_deposit_id" + " INTEGER," +
                "instrument_type_id" + " INTEGER," +
                "inst_id" + " INTEGER," +
                "instrument_date" + " DATE," +
                "instrument_no_id" + " INTEGER," +
                "instrument_ref_no" + " VARCHAR," +
                "deposit_slip_no" + " VARCHAR," +
                "deposit_slip_date" + " DATE," +
                "sales_week_id" + " INTEGER," +
                "deposit_amount" + " DOUBLE," +
                "bank_banch_id" + " INTEGER," +
                "so_id" + " INTEGER," +
                "memo_no" + " VARCHAR," +
                "isPushed" + " INTEGER," +
                "deposit_date" + " DATE," +
                "payment_id" + " VARCHAR," +
                "updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" +
                ")";
        db.execSQL(CREATE_POST_DEPOSIT);

        //.................................DOCTOR REGISTRATION...........................................
/*	String CREATE_DOCTOR = "CREATE TABLE IF NOT EXISTS " + TABLE_DOCTOR + "("
			+ "_id" + " INTEGER PRIMARY KEY," + 
			"so_id" + " INTEGER,"	+ 
			"doctor_id" + " VARCHAR,"	+ //D-SO-GetTime
			"territory_id" + " INTEGER,"	+ 
			"thana_id" + " INTEGER,"	+ 
			"market_id" + " VARCHAR,"	+ 
			"outlet_id" + " INTEGER,"	+ 
			"doctor_name" + " VARCHAR,"	+ 
			"sex" + " VARCHAR,"	+ 
			"qualification_id" + " INTEGER,"	+ 
			"doctor_type_id" + " INTEGER,"	+ 
			"clinic_name" + " VARCHAR,"	+ 
			"isPushed"+		"INTEGER,"+
			"updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" +
			")";
			db.execSQL(CREATE_DOCTOR);*/

        //.................................DOCTOR VISIT...........................................
	/*String CREATE_DOCTOR_VISIT = "CREATE TABLE IF NOT EXISTS " + TABLE_DOCTOR_VISIT + "("
			+ "_id" + " INTEGER PRIMARY KEY," + 
			"so_id" + " INTEGER,"	+ 
			"territory_id" + " INTEGER,"	+ 
			"place_of_visit" + " VARCHAR,"	+ 
			"night_halting" + " VARCHAR,"	+ 
			"pharmacy_id" + " INTEGER,"	+ 
			"doctor_id" + " INTEGER,"	+ 
			"details_id" + " INTEGER,"	+ 
			"date" + " DATE,"	+ 
			"lati" + " DOUBLE,"	+ 
			"longi" + " DOUBLE,"	+ 
			"updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" +
			")";
			db.execSQL(CREATE_DOCTOR_VISIT);*/

        //.................................DOCTOR DETAILS...........................................
	/*String CREATE_DOCTOR_DETAILS = "CREATE TABLE IF NOT EXISTS " + TABLE_DOCTOR_DETAILS + "("
			+ "_id" + " INTEGER PRIMARY KEY," + 
			"so_id" + " INTEGER,"	+ 
			"visit_id" + " INTEGER,"	+ //-id
			"product_id" + " INTEGER,"	+ 
			"product_type" + " VARCHAR,"	+ 
			"product_qty" + " DOUBLE,"	+ 
			"updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" +
			")";
			db.execSQL(CREATE_DOCTOR_VISIT);*/


        //.................................MEMOS...........................................
        String CREATE_MEMOS = "CREATE TABLE IF NOT EXISTS " + TABLE_MEMOS + "("
                + "_id" + " INTEGER PRIMARY KEY," +
                "memo_no" + " VARCHAR," +
                "memo_date" + " DATETIME," +
                "memo_date_time" + " DATETIME," +
                "memo_create_start_time" + " DATETIME," +
                "memo_create_end_time" + " DATETIME," +
                "sales_person_id" + " INTEGER," +
                "sales_to" + " INTEGER," +
                "outlet_id" + " VARCHAR," +
                "market_id" + " VARCHAR," +
                "teritory_id" + " INTEGER," +
                "gross_value" + " DOUBLE," +
                "cash_received" + " DOUBLE," +
                "credit_amount" + " DOUBLE," +
                "is_active" + " INTEGER," +
                "Latitude" + " DOUBLE," +
                "Longitude" + " DOUBLE," +
                "from_app" + " VARCHAR," +
                "for_memo_delete" + " INTEGER," +
                "editable" + " INTEGER," +
                "isPushed" + " INTEGER," +
                "isDistibutor" + " INTEGER," +
                "ncp_challan" + " VARCHAR," +
                "total_discount" + " DOUBLE," +
                "provided_bonus" + " INTEGER," +
                "memoSync" + " VARCHAR," +
                "memoType" + " VARCHAR," +
                "updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" +
                ")";
        db.execSQL(CREATE_MEMOS);


        String CREATE_MEMOS_LOG = "CREATE TABLE IF NOT EXISTS " + TABLE_MEMOS_LOG + "("
                + "_id" + " INTEGER PRIMARY KEY," +
                "memo_no" + " VARCHAR," +
                "temp_id" + " VARCHAR," +
                "memo_date" + " DATETIME," +
                "memo_date_time" + " DATETIME," +
                "memo_create_start_time" + " DATETIME," +
                "memo_create_end_time" + " DATETIME," +
                "sales_person_id" + " INTEGER," +
                "sales_to" + " INTEGER," +
                "outlet_id" + " VARCHAR," +
                "market_id" + " VARCHAR," +
                "teritory_id" + " INTEGER," +
                "gross_value" + " DOUBLE," +
                "cash_received" + " DOUBLE," +
                "credit_amount" + " DOUBLE," +
                "is_active" + " INTEGER," +
                "Latitude" + " DOUBLE," +
                "Longitude" + " DOUBLE," +
                "from_app" + " VARCHAR," +
                "delete_time" + " DATETIME," +
                "for_memo_delete" + " INTEGER," +
                "editable" + " INTEGER," +
                "isPushed" + " INTEGER," +
                "isDeleted" + " INTEGER," +
                "isDistibutor" + " INTEGER," +
                "total_discount" + " DOUBLE," +
                "updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" +
                ")";
        db.execSQL(CREATE_MEMOS_LOG);


        //.................................MEMO DETAILS...........................................
        String CREATE_MEMO_DETAILS = "CREATE TABLE IF NOT EXISTS " + TABLE_MEMO_DETAILS + "("
                + "_id" + " INTEGER PRIMARY KEY," +
                "memo_no" + " INTEGER," +
                "current_inventory_id" + " INTEGER," +
                "product_id" + " INTEGER," +
                "product_type" + " INTEGER," +
                "quantity" + " DOUBLE," +
                "price" + " DOUBLE," +
                "vat" + " DOUBLE," +
                "bonus_id" + " INTEGER," +
                "memo_date" + " DATE," +
                "is_bonus" + " INTEGER," +
                "discount_amount" + " DOUBLE," +
                "discount_type" + " INTEGER," +
                "policy_type" + " INTEGER," +
                "selected_set" + " INTEGER," +
                "provided_qty" + " DOUBLE ," +
                "target_policy" + " INTEGER DEFAULT 0," +
                "policy_id" + " INTEGER," +
                "Unit_id" + " INTEGER," +
                "price_id" + " INTEGER," +
                "virtual_product_id" + " INTEGER," +
                "combination_id" + " INTEGER," +
                "updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" +
                ")";
        db.execSQL(CREATE_MEMO_DETAILS);


        String CREATE_MEMO_LOG_DETAILS = "CREATE TABLE IF NOT EXISTS " + TABLE_MEMOS_DETAILS_LOG + "("
                + "_id" + " INTEGER PRIMARY KEY," +
                "memo_no" + " INTEGER," +
                "memo_pid" + " INTEGER," +
                "current_inventory_id" + " INTEGER," +
                "product_id" + " INTEGER," +
                "product_type" + " INTEGER," +
                "quantity" + " DOUBLE," +
                "price" + " DOUBLE," +
                "vat" + " DOUBLE," +
                "bonus_id" + " INTEGER," +
                "memo_date" + " DATE," +
                "is_bonus" + " INTEGER," +
                "discount_amount" + " DOUBLE," +
                "discount_type" + " INTEGER," +
                "policy_type" + " INTEGER," +
                "policy_id" + " INTEGER," +
                "Unit_id" + " INTEGER," +
                "total_discount" + " DOUBLE," +
                "updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" +
                ")";
        db.execSQL(CREATE_MEMO_LOG_DETAILS);

        //.................................MEMOS _TEMP...........................................
        String CREATE_MEMOS_TEMP = "CREATE TABLE IF NOT EXISTS " + TABLE_MEMOS_TEMP + "("
                + "_id" + " INTEGER PRIMARY KEY," +
                "memo_no" + " VARCHAR," +
                "memo_date" + " DATETIME," +
                "memo_date_time" + " DATETIME," +
                "sales_person_id" + " INTEGER," +
                "sales_to" + " INTEGER," +
                "outlet_id" + " VARCHAR," +
                "market_id" + " VARCHAR," +
                "teritory_id" + " INTEGER," +
                "gross_value" + " DOUBLE," +
                "cash_received" + " DOUBLE," +
                "credit_amount" + " DOUBLE," +
                "is_active" + " INTEGER," +
                "Latitude" + " DOUBLE," +
                "Longitude" + " DOUBLE," +
                "from_app" + " VARCHAR," +
                "editable" + " INTEGER," +
                "isPushed" + " INTEGER," +
                "isDistibutor" + " INTEGER," +
                "total_discount" + " DOUBLE," +
                "updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))," +
                "memo_create_start_time" + " DATETIME," +
                "memo_create_end_time" + " DATETIME" +
                ")";
        db.execSQL(CREATE_MEMOS_TEMP);


        //.................................MEMO DETAILS _TEMP...........................................
        String CREATE_MEMO_DETAILS_TEMP = "CREATE TABLE IF NOT EXISTS " + TABLE_MEMO_DETAILS_TEMP + "("
                + "_id" + " INTEGER PRIMARY KEY," +
                "memo_no" + " INTEGER," +
                "current_inventory_id" + " INTEGER," +
                "product_id" + " INTEGER," +
                "product_type" + " INTEGER," +
                "quantity" + " DOUBLE," +
                "price" + " DOUBLE," +
                "vat" + " DOUBLE," +
                "bonus_id" + " INTEGER," +
                "memo_date" + " DATE," +
                "is_bonus" + " INTEGER," +
                "discount_amount" + " DOUBLE," +
                "discount_type" + " INTEGER," +
                "policy_type" + " INTEGER," +
                "selected_set" + " INTEGER," +
                "provided_qty" + " DOUBLE," +
                "policy_id" + " INTEGER," +
                "target_policy" + " INTEGER DEFAULT 0," +
                "virtual_product_id" + " INTEGER," +
                "Unit_id" + " INTEGER," +
                "updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))," +
                "memo_create_start_time" + " DATETIME," +
                "memo_create_end_time" + " DATETIME" +
                ")";
        db.execSQL(CREATE_MEMO_DETAILS_TEMP);


        //.................................Delete MEMOS...........................................
        String CREATE_DELETE_MEMOS = "CREATE TABLE IF NOT EXISTS " + TABLE_DELETE_MEMOS + "("
                + "_id" + " INTEGER primary key," +
                "memo_no" + " VARCHAR," +
                "memo_date" + " DATETIME," +
                "memo_date_time" + " DATETIME," +
                "sales_person_id" + " INTEGER," +
                "sales_to" + " INTEGER," +
                "outlet_id" + " VARCHAR," +
                "market_id" + " VARCHAR," +
                "teritory_id" + " INTEGER," +
                "gross_value" + " DOUBLE," +
                "cash_received" + " DOUBLE," +
                "credit_amount" + " DOUBLE," +
                "is_active" + " INTEGER," +
                "Latitude" + " DOUBLE," +
                "Longitude" + " DOUBLE," +
                "from_app" + " VARCHAR," +
                "for_memo_delete" + " INTEGER," +
                "editable" + " INTEGER," +
                "isPushed" + " INTEGER," +
                "delete_time" + " DATETIME," +
                "updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))," +
                "memo_create_start_time" + " DATETIME," +
                "memo_create_end_time" + " DATETIME" +
                ")";
        db.execSQL(CREATE_DELETE_MEMOS);


        //.................................DELETE MEMO DETAILS...........................................
        String CREATE_DELETE_MEMO_DETAILS = "CREATE TABLE IF NOT EXISTS " + TABLE_DELETE_MEMO_DETAILS + "("
                + "_id" + " INTEGER PRIMARY KEY," +
                "memo_no" + " INTEGER," +
                "current_inventory_id" + " INTEGER," +
                "product_id" + " INTEGER," +
                "product_type" + " INTEGER," +
                "quantity" + " DOUBLE," +
                "price" + " DOUBLE," +
                "vat" + " DOUBLE," +
                "bonus_id" + " INTEGER," +
                "memo_date" + " DATE," +
                "delete_time" + " DATE," +
                "is_bonus" + " INTEGER," +
                "discount_amount" + " DOUBLE," +
                "discount_type" + " INTEGER," +
                "policy_type" + " INTEGER," +
                "policy_id" + " INTEGER," +
                "Unit_id" + " INTEGER," +
                "updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" +
                ")";
        db.execSQL(CREATE_DELETE_MEMO_DETAILS);


        String CREATE_MEMO_DETAILS_BATCH_EXP = "CREATE TABLE IF NOT EXISTS " + TABLE_MEMO_DETAILS_BATCH_EXP + "("
                + "_id" + " INTEGER PRIMARY KEY," +
                "memo_no" + " INTEGER," +
                "current_inventory_id" + " INTEGER," +
                "product_id" + " INTEGER," +
                "quantity" + " DOUBLE," +
                "batch_no" + " VARCHAR," +
                "expire_date" + " DATE" +
                ")";
        db.execSQL(CREATE_MEMO_DETAILS_BATCH_EXP);

    String CREATE_NCP_REMARKS_LIST = "CREATE TABLE IF NOT EXISTS " + TABLE_NCP_REMARKS + "("
                + "_id" + " INTEGER PRIMARY KEY," +
                "name" + " VARCHAR," +
                "remarks_id" + " INTEGER" +
                ")";
        db.execSQL(CREATE_NCP_REMARKS_LIST);

        //.................................SO ...........................................
        String CREATE_SO = "CREATE TABLE IF NOT EXISTS " + TABLE_SO + "("
                + "_id" + " INTEGER PRIMARY KEY," +
                "soID" + " INTEGER," +
                "soName" + " VARCHAR," +
                "updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" +

                ")";
        db.execSQL(CREATE_SO);


        //.................................BANK BANCH ...........................................
        String CREATE_BANAK_BANCH = "CREATE TABLE IF NOT EXISTS " + TABLE_BANK_BANCH + "("
                + "_id" + " INTEGER PRIMARY KEY," +
                "soID" + " INTEGER," +
                "bank_banch_id" + " INTEGER," +
                "bank_banch_name" + " VARCHAR," +
                "updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" +

                ")";
        db.execSQL(CREATE_BANAK_BANCH);

        //.................................TERRITORY ...........................................
        String CREATE_TERRITORY = "CREATE TABLE IF NOT EXISTS " + TABLE_TERITORY + "("
                + "_id" + " INTEGER PRIMARY KEY," +
                "soID" + " INTEGER," +
                "territory_id" + " INTEGER," +
                "territory_name" + " VARCHAR," +
                "type" + " INTEGER," +
                "updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" +
                ")";
        db.execSQL(CREATE_TERRITORY);


        //.................................PRODCUT TYPE ...........................................
        String CREATE_PRODUCT_TYPE = "CREATE TABLE IF NOT EXISTS " + TABLE_PRODUCT_TYPE + "("
                + "_id" + " INTEGER PRIMARY KEY," +
                "so_id" + " INTEGER," +
                "product_type_id" + " INTEGER," +
                "product_type_name" + " VARCHAR," +
                "updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" +
                ")";
        db.execSQL(CREATE_PRODUCT_TYPE);


        //.................................Bonus Eligible Group...........................................
        String CREATE_Bonus_Eligible_Group = "CREATE TABLE IF NOT EXISTS " + "Bonus_Eligible_Group" + "("
                + "_id" + " INTEGER PRIMARY KEY," +
                "outlet_group_id" + " VARCHAR," +
                "policy_id" + " VARCHAR," +
                "updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" +
                ")";
        db.execSQL(CREATE_Bonus_Eligible_Group);


        //.................................Bonus Eligible Outlets...........................................
        String CREATE_Bonus_Eligible_Outlets = "CREATE TABLE IF NOT EXISTS " + "Bonus_Eligible_Outlets" + "("
                + "_id" + " INTEGER PRIMARY KEY," +
                "outlet_id" + " VARCHAR," +
                "Group_id" + " VARCHAR," +
                "updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" +
                ")";
        db.execSQL(CREATE_Bonus_Eligible_Outlets);

        //.................................Bonus Eligible Outlet Categories ...........................................
        String Bonus_Eligible_Outlet_Categories = "CREATE TABLE IF NOT EXISTS " + "Bonus_Eligible_Outlet_Categories" + "("
                + "_id" + " INTEGER PRIMARY KEY," +
                "category_id" + " VARCHAR," +
                "policy_id" + " VARCHAR," +
                "updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" +
                ")";
        db.execSQL(Bonus_Eligible_Outlet_Categories);

        //.................................Policy Table ...........................................
        String Policy_Table = "CREATE TABLE IF NOT EXISTS " + "Policy_Table" + "("
                + "_id" + " INTEGER PRIMARY KEY," +
                "policy_id" + " VARCHAR," +
                "policy_name" + " TEXT," +
                "start_date" + " DATE," +
                "end_date" + " DATE," +
                "bonus_applicable" + " VARCHAR," +
                "updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" +
                ")";
        db.execSQL(Policy_Table);

        //.................................policy_Root_product ...........................................
        String policy_Root_product = "CREATE TABLE IF NOT EXISTS " + "policy_root_product" + "("
                + "_id" + " INTEGER PRIMARY KEY," +
                "policy_id" + " VARCHAR," +
                "root_product_id" + " VARCHAR," +
                "updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" +
                ")";
        db.execSQL(policy_Root_product);
        db.execSQL(CREATE_NCP_MEMO_TABLE);
        db.execSQL(CREATE_NCP_MEMO_DETAILS_TABLE);
        db.execSQL(CREATE_BONUS_TARGET_TABLE);
        db.execSQL(CREATE_IGNORE_OUTLET_FOR_POLICY_TABLE);

        //.................................Policy_product_Option ...........................................
        String policy_product_Option = "CREATE TABLE IF NOT EXISTS " + "policy_product_Option" + "("
                + "_id" + " INTEGER PRIMARY KEY," +
                "policy_id" + " VARCHAR," +
                "option_id" + " VARCHAR," +
                "option_product_id" + " VARCHAR," +
                "min_qty" + " DOUBLE," +
                "main_min_qty" + " DOUBLE," +
                "bonus_product_id" + " VARCHAR," +
                "bonus_qty" + " Double," +
                "discount_type" + " VARCHAR," +
                "discount_amount" + " VARCHAR," +
                "policy_type" + " VARCHAR," +
                "unit_id" + " VARCHAR," +
                "min_memo_val" + " VARCHAR," +
                "formula" + " VARCHAR," +
                "formula_text" + " VARCHAR," +
                "qty_value_flag" + " INTEGER," +
                "deduct_from_value" + " INTEGER," +
                "min_value" + " DOUBLE," +
                "updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" +
                ")";
        db.execSQL(policy_product_Option);


        //................................. default Bonus product ...........................................
        String policy_default_product = "CREATE TABLE IF NOT EXISTS " + "policy_default_product" + "("
                + "_id" + " INTEGER PRIMARY KEY," +
                "policy_id" + " VARCHAR," +
                "product_id" + " VARCHAR," +
                "discount_bonus_policy_option_id" + " VARCHAR," +
                "updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" +
                ")";
        db.execSQL(policy_default_product);

        //.................................Policy_product_Option_temp ...........................................
        String policy_product_Option_temp = "CREATE TABLE IF NOT EXISTS " + "policy_product_Option_temp" + "("
                + "_id" + " INTEGER PRIMARY KEY," +
                "policy_id" + " VARCHAR," +
                "option_id" + " VARCHAR," +
                "policy_type" + " VARCHAR," +
                "updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" +
                ")";
        db.execSQL(policy_product_Option_temp);

        //.................................policy_option_price_slab ...........................................
        String Policy_option_price_slab  = "CREATE TABLE IF NOT EXISTS " + "policy_option_price_slab" + "("
                + "_id" + " INTEGER PRIMARY KEY," +
                "policy_product_option_id" + " VARCHAR," +
                "option_product_id" + " VARCHAR," +
                "slab_id" + " VARCHAR," +
                "updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" +
                ")";
        db.execSQL(Policy_option_price_slab);

        //.................................policy_option_price_slab ...........................................
        String Policy_Bonus_product  = "CREATE TABLE IF NOT EXISTS " + "policy_bonus_product" + "("
                + "_id" + " INTEGER PRIMARY KEY," +
                "policy_id" + " VARCHAR," +
                "option_id" + " VARCHAR," +
                "bonus_product_id" + " VARCHAR," +
                "bonus_qty" + " Double," +
                "relation" + " VARCHAR," +
                "unit_id" + " VARCHAR," +
                "updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" +
                ")";
        db.execSQL(Policy_Bonus_product);

        //.................................policy_option_price_slab ...........................................
        String Policy_Bonus_product_temp  = "CREATE TABLE IF NOT EXISTS " + "policy_bonus_product_temp" + "("
                + "_id" + " INTEGER PRIMARY KEY," +
                "policy_id" + " VARCHAR," +
                "product_id" + " VARCHAR," +
                "item" + " VARCHAR," +
                "quantity" + " Double," +
                "relation" + " VARCHAR," +
                "measurement_unit_id" + " VARCHAR," +
                "measurement_unit_name" + " VARCHAR," +
                "selected_s" + " VARCHAR," +
                "updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" +
                ")";
        db.execSQL(Policy_Bonus_product_temp);

        //.................................discount Policy ...........................................
        String discount_policy  = "CREATE TABLE IF NOT EXISTS " + "discount_policy" + "("
                + "_id" + " INTEGER PRIMARY KEY," +
                "dis_policy" + " INT," +
                "start_date" + " DATETIME," +
                "end_date" + " DATETIME," +
                "total_price" + " DOUBLE," +
                "percentage" + " DOUBLE," +
                "updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" +
                ")";
        db.execSQL(discount_policy);

        //.................................SD_VAT ...........................................
        String CREATE_SD_PERCENTAGE = "CREATE TABLE IF NOT EXISTS " + TABLE_SD_PERCENTAGE + "("
                + "_id" + " INTEGER PRIMARY KEY," +
                "product_type" + " INTEGER," +
                "product_id" + " INTEGER," +
                "sd_percentage" + " DOUBLE," +
                "updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" +
                ")";
        db.execSQL(CREATE_SD_PERCENTAGE);

        //.................................MARKET-INACTIVE-PRODUCT ...........................................
        String CREATE_MARKET_INACTIVE_PRODUCT = "CREATE TABLE IF NOT EXISTS " + TABLE_MARKET_INACTIVE_PRODUCT + "("
                + "_id" + " INTEGER PRIMARY KEY," +
                "market_id" + " INTEGER," +
                "product_id" + " INTEGER," +
                "updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" +
                ")";
        db.execSQL(CREATE_MARKET_INACTIVE_PRODUCT);


        db.execSQL("INSERT INTO discount_policy (dis_policy, start_date, end_date,percentage,total_price ) VALUES ( '1','2022-11-08','2022-11-29',10,1000 )");
        db.execSQL("INSERT INTO discount_policy (dis_policy, start_date, end_date,percentage,total_price ) VALUES ( '1','2022-12-06','2023-01-31',10,1000 )");
        db.execSQL("INSERT INTO discount_policy (dis_policy, start_date, end_date,percentage,total_price ) VALUES ( '2','2022-12-13','2022-12-31',12,500 )");
        db.execSQL("INSERT INTO discount_policy (dis_policy, start_date, end_date,percentage,total_price ) VALUES ( '2','2022-12-13','2022-12-31',16,1501 )");
        db.execSQL("INSERT INTO discount_policy (dis_policy, start_date, end_date,percentage,total_price ) VALUES ( '2','2023-01-03','2023-02-28',8,500 )");
        db.execSQL("INSERT INTO discount_policy (dis_policy, start_date, end_date,percentage,total_price ) VALUES ( '2','2023-01-03','2023-02-28',10,1501 )");


        //.................................discount Policy Products...........................................
        String discount_policy_products  = "CREATE TABLE IF NOT EXISTS " + "discount_policy_products" + "("
                + "_id" + " INTEGER PRIMARY KEY," +
                "product_list" + " VARCHAR," +
                "updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" +
                ")";
        db.execSQL(discount_policy_products);

        db.execSQL("INSERT INTO discount_policy_products (  product_list ) VALUES ( '135,136,137,138,142,143,144,145,146')");
        db.execSQL("INSERT INTO discount_policy_products (  product_list ) VALUES ( '51,52,451')");


    }

    // Upgrading database
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Drop older table if existed
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_CREDIT_COLLECTION);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PRODUCT_COMBINATIONS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PRODUCT_PRICE);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PAYMENTS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_CURRENT_PROMOTIONS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_CURRENT_PROMOTION_PRODUCTS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PRODUCT_RETURNS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_INBOX_MESSAGES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_OUTBOX_MESSAGES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_BONUSES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_LOCATIONS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_DISTIBUTOR_PRODUCT_PRICE);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_DISTIBUTOR_PRODUCT_COMBINATIONS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_LOCATIONS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_MEMOS_TEMP);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_MEMO_DETAILS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_MEMOS_DETAILS_LOG);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_MEMOS_LOG);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_MEMO_DETAILS_TEMP);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_HOTEL_RESTAURANT_PRICE);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_HOTEL_RESTAURANT_PRODUCT_COMBINATION);
        db.execSQL("DROP TABLE IF EXISTS " + "fiscal_years");
        db.execSQL("DROP TABLE IF EXISTS " + "CREATE_SESSION_NOG_PROJECT");
        db.execSQL("DROP TABLE IF EXISTS " + "Project_Price_combination");
        db.execSQL("DROP TABLE IF EXISTS " + "Project_product_prices");
        db.execSQL("DROP TABLE IF EXISTS " + "Bonus_Eligible_Outlet_Categories");
        db.execSQL("DROP TABLE IF EXISTS " + "CREATE_Bonus_Eligible_Outlets");
        db.execSQL("DROP TABLE IF EXISTS " + "policy_bonus_product");
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PRODUCT_HISTORY_OTHER_FOR_SLABS_V2);
        db.execSQL("DROP TABLE IF EXISTS " + "special_group");
        db.execSQL("DROP TABLE IF EXISTS " + "DiscountBonusPolicyToExcludingOutletGroupSo");
        // Create tables again
        onCreate(db);
    }

	/*public void dropTable(String tableName)
	{
		db1.execSQL("DROP TABLE IF EXISTS " + tableName);
	}*/

    public void deleteDoctorPush(String tableName) {
        SQLiteDatabase db1 = this.getReadableDatabase();
        db1.execSQL("DELETE  FROM " + tableName + " where isPushed='1'");

        Log.e("DELETED:", tableName);
    }

    public void deleteOulet(String tableName, String row) {
        SQLiteDatabase db1 = this.getReadableDatabase();
        db1.execSQL("DELETE  FROM " + tableName + " where outlet_id='" + row + "'");

        Log.e("DELETED:", tableName);
    }

    public void deleteDepodit(String tableName, String row) {
        SQLiteDatabase db1 = this.getReadableDatabase();
        db1.execSQL("DELETE  FROM " + tableName + " where deposit_id='" + row + "'");

        Log.e("DELETED:", tableName);
    }

    public void deleteAllRow(String tableName) {
        SQLiteDatabase db1 = this.getReadableDatabase();
        db1.execSQL("DELETE FROM " + tableName);

        Log.e("DELETED:", tableName);
    }

    public void deleteVanRow(String tableName, String row) {
        SQLiteDatabase db1 = this.getReadableDatabase();
        db1.execSQL("DELETE  FROM " + tableName + " where product_id='" + row + "'");

        Log.e("DELETED:", tableName);
    }

    public void deleteRowInst(String tableName, String row) {
        SQLiteDatabase db1 = this.getReadableDatabase();
        db1.execSQL("DELETE  FROM " + tableName + " where payment_id='" + row + "'");

        Log.e("DELETED:", tableName);
    }


    public void deleteRow(String tableName, String row) {
        SQLiteDatabase db1 = this.getReadableDatabase();
        db1.execSQL("DELETE  FROM " + tableName + " where gift_issue_id='" + row + "'");

        Log.e("DELETED:", tableName);
    }

    public void deleteRowOFDraft(String tableName, String row) {
        SQLiteDatabase db1 = this.getReadableDatabase();
        db1.execSQL("DELETE  FROM " + tableName + " where outlet_id='" + row + "'");

        Log.e("DELETED:", tableName);
    }

    public void deleteRowOFSession(String tableName, String row) {
        SQLiteDatabase db1 = this.getReadableDatabase();
        db1.execSQL("DELETE  FROM " + tableName + " where session_id='" + row + "'");

        Log.e("DELETED:", tableName);
    }

    public void deleteRowOfMemo(String tableName, String row) {
        SQLiteDatabase db1 = this.getReadableDatabase();
        db1.execSQL("DELETE  FROM " + tableName + " where memo_no='" + row + "'");

        Log.e("DELETED:", tableName);
    }

    public long InsertTable(HashMap<String, String> data, String TableName) {

        try {


        ContentValues values = new ContentValues();

        Iterator it = data.entrySet().iterator();
        long insertedID = 0;

        while (it.hasNext()) {
            Map.Entry<String, String> pair = (Map.Entry) it.next();
            values.put(pair.getKey(), pair.getValue()); // Contact Name

            it.remove();
        }
        if (TableName.equalsIgnoreCase("product_history")) {
            Log.e("Content producthistory:", values.toString());
        }

        if (TableName.equalsIgnoreCase("delete_memo_details")) {
            Log.e("delete_memo_detailsLOG:", values.toString());
        }
        Log.e(" Content values  :", values.toString());
        Log.e(TableName, "   :" + "INSERTED");
        SQLiteDatabase db = this.getWritableDatabase();
        insertedID = db.insert(TableName, null, values);
        this.close();
        db.close();

        return insertedID;
        }catch (SQLiteAbortException e){
            Log.e("sqlexp",e.getMessage());
        }
        return 0;
    }

    public long InsertTable(HashMap<String, String> data, String TableName,String tag) {

        try {


            ContentValues values = new ContentValues();

            Iterator it = data.entrySet().iterator();
            long insertedID = 0;

            while (it.hasNext()) {
                Map.Entry<String, String> pair = (Map.Entry) it.next();
                values.put(pair.getKey(), pair.getValue()); // Contact Name

                it.remove();
            }
            if (TableName.equalsIgnoreCase("product_history")) {
                Log.e("Content producthistory:", values.toString());
            }

            if (TableName.equalsIgnoreCase("delete_memo_details")) {
                Log.e("delete_memo_detailsLOG:", values.toString());
            }
            Log.e(tag, values.toString());
            Log.e(TableName, "   :" + "INSERTED");
            SQLiteDatabase db = this.getWritableDatabase();
            insertedID = db.insert(TableName, null, values);
            this.close();
            db.close();

            return insertedID;
        }catch (SQLiteAbortException e){
            Log.e("sqlexp",e.getMessage());
        }
        return 0;
    }

    public long InsertTable(ContentValues contentValues, String TableName) {

        try {


            long insertedID = 0;

            SQLiteDatabase db = this.getWritableDatabase();
            insertedID = db.insert(TableName, null, contentValues);
            this.close();
            db.close();
            return insertedID;
        }catch (SQLiteAbortException e){
            Log.e("NEWINSERT",e.getMessage());
        }
        return 0;
    }
	
	
	
/*	public void InsertTable(HashMap<String, String> data, String TableName) {

		SQLiteDatabase db = this.getReadableDatabase();
		ContentValues values = new ContentValues();

		Iterator it = data.entrySet().iterator();

		while(it.hasNext())
		{
			Map.Entry<String, String> pair = (Map.Entry)it.next();
			values.put(pair.getKey(), pair.getValue()); // Contact Name
			
			it.remove();
		}

		Log.e(" Content values  :",values.toString());
		Log.e(TableName,"   :"+"INSERTED");
		db.insert(TableName, null, values);
		db.close();

	}*/


    public Cursor SelectTable(String query) {

        ArrayList<HashMap<String, String>> Data = new ArrayList<HashMap<String, String>>();

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor c = db.rawQuery(query, null);

        if (c != null) {
            if (c.moveToFirst()) {
                do {

                    HashMap<String, String> map = new HashMap<String, String>();

                    for (int itertor = 0; itertor < credit_collection_table_Columns.length; itertor++) {
                        String column_value = c.getString(c.getColumnIndex(credit_collection_table_Columns[itertor]));
                        map.put(credit_collection_table_Columns[itertor], column_value);
                    }

                    Data.add(map);
                } while (c.moveToNext());
            }
        }

        return c;
    }


    public void excQuery(String query) {
        Log.e("excQuery",query);
        SQLiteDatabase db = this.getReadableDatabase();
        db.execSQL(query);
        //db.close();
    }


    public Cursor rawQuery(String query) {
        SQLiteDatabase db = this.getWritableDatabase();
        Cursor c = db.rawQuery(query, null);
        //db.close();
        //c.close();
        return c;
    }

    public Cursor rawQuery(String query,String tag) {
        SQLiteDatabase db = this.getWritableDatabase();
        Cursor c = db.rawQuery(query, null);
        Log.e(tag,query);
        //db.close();
        //c.close();
        return c;
    }


    public void update_table_with_id(String table_name, String table_id, String newID, String previousID) {
        SQLiteDatabase db = this.getReadableDatabase();

        String queryUpdateTable = "UPDATE " + table_name + " SET " + table_id + "='" + newID + "'  WHERE " + table_id + "='" + previousID + "'";
        db.execSQL(queryUpdateTable);
        Log.e("queryUpdateTable : " + table_name, queryUpdateTable);
    }


    public void UpdateTable(HashMap<String, String> map, String tableName, String updateCullumn, String UpdateCullumnValue) {
        String Query = "UPDATE " + tableName + " SET ";
        for (Entry<String, String> entry : map.entrySet()) {
            String value = entry.getValue().replace("'", "''");  // Escaping single quotes
            Query = Query + entry.getKey() + "= '" + value + "',";
        }
        Query = Query.substring(0, Query.length() - 1) + " WHERE " + updateCullumn + "= " + UpdateCullumnValue;
        Log.e("Query", Query);
        SQLiteDatabase db = this.getReadableDatabase();
        db.execSQL(Query);

    }


    public void UpdateTableAttdance(HashMap<String, String> map, String tableName, String updateCullumn, String UpdateCullumnValue,String date) {
        String Query = "UPDATE " + tableName + " SET ";
        for (Entry<String, String> entry : map.entrySet()) {
            Query = Query + entry.getKey() + "= '" + entry.getValue() + "',";
        }
        Query = Query.substring(0, Query.length() - 1) + " WHERE " + updateCullumn + "= " + UpdateCullumnValue +" and date='"+date+"'";
        Log.e("Query", Query);
        SQLiteDatabase db = this.getReadableDatabase();
        db.execSQL(Query);

    }

    public void UpdateClaim(HashMap<String, String> map, String tableName, String updateCullumn, String UpdateCullumnValue) {
        String Query = "UPDATE " + tableName + " SET ";
        for (Entry<String, String> entry : map.entrySet()) {
            Query = Query + entry.getKey() + "= '" + entry.getValue() + "',";
        }
        Query = Query.substring(0, Query.length() - 1) + " WHERE " + updateCullumn + "= '" + UpdateCullumnValue + "'";
        Log.e("Query", Query);
        SQLiteDatabase db = this.getReadableDatabase();
        db.execSQL(Query);

    }


    public void delete_table_with_id(String table_name, String table_id, String previousID) {
        SQLiteDatabase db = this.getReadableDatabase();

        String queryDeleteTable = "DELETE FROM " + table_name + "  WHERE " + table_id + "='" + previousID + "'";
        db.execSQL(queryDeleteTable);
        Log.e("queryDelete : " + table_name, queryDeleteTable);
    }


    public void delete_Temp(String table_name, String memoNo) {
        SQLiteDatabase db = this.getReadableDatabase();

        String queryDeleteTable = "DELETE FROM " + table_name + "  WHERE memo_no='" + memoNo + "'";
        db.execSQL(queryDeleteTable);
        Log.e("queryDelete : " + table_name, queryDeleteTable);
    }


    public void dropTable(String table_name) {

        SQLiteDatabase db = this.getReadableDatabase();
//		db =  this.openOrCreateDatabase("SMC_SALES_db", SQLiteDatabase.CREATE_IF_NECESSARY, null);
//		db.setVersion(1);
//		db.setLocale(Locale.getDefault());
        db.execSQL("DROP TABLE IF EXISTS '" + table_name + "'");
    }


    public String GetUpdatedDate(String tableName, String tableFieldId) {
        Runtime.getRuntime().gc();

        String getDate = "";
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c=null;
        try {
             c = db.rawQuery("SELECT * FROM " + tableName + " ORDER BY " + tableFieldId + " DESC limit 1", null);
            if (c != null) {
                if (c.moveToFirst()) {
                    do {

                        getDate = c.getString(c.getColumnIndex("updated_at"));
                    } while (c.moveToNext());
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            c.close();
        }


        return getDate;
    }

    public String GetMemoNO(String memoNo) {
        String memo_no = "";
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor c = db.rawQuery("SELECT * FROM memos_temp where memo_no='" + memoNo + "'", null);
        if (c != null) {
            if (c.moveToFirst()) {
                do {

                    memo_no = c.getString(c.getColumnIndex("memo_no"));
                } while (c.moveToNext());
            }
            c.close();
        }
        return memo_no;
    }

    public String GetMemoNO_FromApp(String memoNo) {
        String memo_no = "";
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor c = db.rawQuery("SELECT * FROM memos where memo_no='" + memoNo + "'", null);
        if (c != null) {
            if (c.moveToFirst()) {
                do {

                    memo_no = c.getString(c.getColumnIndex("memo_no"));
                } while (c.moveToNext());
            }
            c.close();
        }
        return memo_no;
    }




    public boolean checkDuplicate(String tableName, String culumnName, String culumnValue) {
        String getDate = "";
        SQLiteDatabase db = this.getReadableDatabase();
        if (tableName.equalsIgnoreCase(TABLE_NCP_PRODUCT_REPLACEMENT))
            Log.e("Duplicate Check Query", "SELECT * FROM " + tableName + " WHERE " + culumnName + "= '" + culumnValue + "'");

        Cursor c = db.rawQuery("SELECT * FROM " + tableName + " WHERE " + culumnName + "= '" + culumnValue + "'", null);

        if (c.getCount() > 0) {
            c.close();
            return true;
        } else {
            c.close();
            return false;
        }
    }


    public boolean checkDuplicateForBonus(String tableName, String product_id, String outlet_id, String bonus_party_id) {
        String getDate = "";
        SQLiteDatabase db = this.getReadableDatabase();


        Cursor c = db.rawQuery("SELECT * FROM " + tableName + " WHERE product_id='" + product_id + "' and outlet_id='" + outlet_id + "' and bonus_party_id='" + bonus_party_id + "'", null);
        if (c.getCount() > 0) {
            c.close();
            return true;
        } else {
            c.close();
            return false;
        }
    }

    public boolean checkDuplicateForNCP_Collection(String tableName, String product_id, String batch_no, String expire_date, String outlet_id, String challan_no) {
        String getDate = "";
        SQLiteDatabase db = this.getReadableDatabase();


        Cursor c = db.rawQuery("SELECT * FROM " + tableName + " WHERE product_id='" + product_id + "' and batch_no='" + batch_no + "' and expire_date='" + expire_date + "' and outlet_id='" + outlet_id + "' and challan_no='" + challan_no + "'", null);
        if (c.getCount() > 0)
            return true;
        else
            return false;
    }


    public void UpdateForBonus(HashMap<String, String> map, String tableName, String product_id, String outlet_id, String bonus_party_id) {

        String Query = "UPDATE " + tableName + " SET ";
        for (Entry<String, String> entry : map.entrySet()) {
            Query = Query + entry.getKey() + "= '" + entry.getValue() + "',";
        }
        Query = Query.substring(0, Query.length() - 1) + " WHERE product_id='" + product_id + "' and outlet_id='" + outlet_id + "' and bonus_party_id='" + bonus_party_id + "'";
        Log.e("Query", Query);
        SQLiteDatabase db = this.getReadableDatabase();
        db.execSQL(Query);


    }

//	product_id, batch_no, exp_date, outlet_id, challan_no

    public void UpdateForNCP_Collection(HashMap<String, String> map, String tableName, String product_id, String batch_no, String expire_date, String outlet_id, String challan_no) {

        String Query = "UPDATE " + tableName + " SET ";
        for (Entry<String, String> entry : map.entrySet()) {
            Query = Query + entry.getKey() + "= '" + entry.getValue() + "',";
        }
        Query = Query.substring(0, Query.length() - 1) + " WHERE product_id='" + product_id + "' and batch_no='" + batch_no + "' and expire_date='" + expire_date + "' and outlet_id='" + outlet_id + "' and challan_no='" + challan_no + "'";
        Log.e("Query", Query);
        SQLiteDatabase db = this.getReadableDatabase();
        db.execSQL(Query);
    }

    public String checkDuplicateForTarget(String tableName, String culumnName, String culumnValue) {
        String GetValue = "";
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor c = db.rawQuery("SELECT * FROM " + tableName + " WHERE " + culumnName + "= '" + culumnValue + "'", null);
        if (c != null) {
            if (c.moveToFirst()) {
                do {

                    GetValue = c.getString(c.getColumnIndex("culumnName"));
                } while (c.moveToNext());
            }
            c.close();
        }
        return GetValue;
    }


    public ArrayList<HashMap<String, String>> AllDataFromTable(String table_name) {
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery("select * from " + table_name, null);
        ArrayList<HashMap<String, String>> Data = new ArrayList<HashMap<String, String>>();

        try {
            if (cursor.moveToFirst()) {
                do {
                    HashMap<String, String> map = new HashMap<String, String>();
                    if (table_name.equalsIgnoreCase("doctor_table")) {
                        map.put("id", cursor.getString(1));
                        map.put("name", cursor.getString(2));
                        map.put("type", cursor.getString(3));
                    }

                    if (table_name.equalsIgnoreCase("bank_banch")) {
                        map.put("id", cursor.getString(2));
                        map.put("name", cursor.getString(3));
                    }
 
                	/* if(table_name.equalsIgnoreCase("instrument_type"))
                	{
                    map.put("id", cursor.getString(1));
                    map.put("name", cursor.getString(2));
                	}*/

                    if (table_name.equalsIgnoreCase("instrument_no")) {
                        map.put("id", cursor.getString(1));
                        map.put("name", cursor.getString(2));
                    }
                    if (table_name.equalsIgnoreCase("sales_weeks")) {
                        map.put("id", cursor.getString(1));
                        map.put("name", cursor.getString(2));
                    }
                    Data.add(map);
                } while (cursor.moveToNext());
            }

        } finally {
            try {
                cursor.close();
            } catch (Exception ignore) {
            }
        }


        return Data;

    }


    public ArrayList<HashMap<String, String>> AllDataFromTableForInstrumentType(String table_name) {
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery("select * from " + table_name + " where instrument_type_id in (1,2)", null);
        ArrayList<HashMap<String, String>> Data = new ArrayList<HashMap<String, String>>();

        try {

            if (cursor.moveToFirst()) {
                do {
                    HashMap<String, String> map = new HashMap<String, String>();

                    if (table_name.equalsIgnoreCase("instrument_type")) {
                        map.put("id", cursor.getString(1));
                        map.put("name", cursor.getString(2));
                    }

                    Data.add(map);
                } while (cursor.moveToNext());
            }

        } finally {
            try {
                cursor.close();
            } catch (Exception ignore) {
            }
        }


        return Data;

    }


    public String SingleTerritoryId(String Type) {
        //0 all
        //1 self person
        //2 assign
        String Territory_ID = "";
        Cursor c;
        SQLiteDatabase db = this.getReadableDatabase();

        if (Type.equalsIgnoreCase("0"))
            c = db.rawQuery("SELECT * FROM territory", null);
        else
            c = db.rawQuery("SELECT * FROM territory WHERE type= '" + Type + "'", null);

        if (c != null) {
            if (c.moveToFirst()) {
                do {


                    Territory_ID = c.getString(c.getColumnIndex("territory_id"));

                    Log.e("territory_id", Territory_ID);


                } while (c.moveToNext());
            }
            c.close();
        }
        db.close();
        return Territory_ID;
    }


    public String MultiTerritoryId(String all, String last_update_date, String Territory, String so_id, String Type, String mac) throws JSONException {

        SQLiteDatabase db = this.getReadableDatabase();
        JSONArray arrChallan = new JSONArray();
        JSONObject obTerritory = new JSONObject();
        obTerritory.put("all", all);
        obTerritory.put("last_update_date", last_update_date);
        obTerritory.put("so_id", so_id);
        obTerritory.put("territory_id", Territory);
        obTerritory.put("mac", mac);
        Cursor c1;
        JSONArray arrDetail = new JSONArray();
//		Cursor c1=db.rawQuery("SELECT * FROM territory",null);
        if (Type.equalsIgnoreCase("0"))
            c1 = db.rawQuery("SELECT * FROM territory", null);
        else
            c1 = db.rawQuery("SELECT * FROM territory WHERE type= '" + Type + "'", null);
        if (c1 != null) {
            if (c1.moveToFirst()) {
                do {
                    JSONObject obDetails = new JSONObject();
                    obDetails.put("id", c1.getString(c1.getColumnIndex("territory_id")));
                    arrDetail.put(obDetails);

                } while (c1.moveToNext());
            }
            c1.close();
        }

        obTerritory.put("child_territories", arrDetail);
        arrChallan.put(obTerritory);

//		JSONObject obJson=new JSONObject();
//		obJson.put("inst_list", arrChallan);

        String Json = arrChallan.toString().substring(1, arrChallan.toString().length() - 1);
        Log.e("Territory json:", Json);
        return Json;
    }


    public ArrayList<PolicyBonusProduct> getBonusProductList(String optionId, String product_id) {
        String ohter_con="";
        if(!product_id.equals(""))
        {
            ohter_con+=" AND bonus_product_id ="+product_id;
        }

        SQLiteDatabase db = this.getReadableDatabase();

        ArrayList<PolicyBonusProduct> policyBonusProductsArrayList = new ArrayList<PolicyBonusProduct>();
        String query2 = "select \n" +
                "\tpbp.policy_id,\n" +
                "\tpbp.option_id,\n" +
                "\tpbp.bonus_product_id,\n" +
                "\tpbp.bonus_qty,\n" +
                "\tpbp.unit_id,\n" +
                "\tp.product_name,\n" +
                "\tu.unit_name\n" +
                "from  policy_bonus_product  pbp\n" +
                "left join products p on p.product_id=pbp.bonus_product_id\n" +
                "left join unit u on u.unit_id=pbp.unit_id\n" +
                "where option_id=" + optionId+ohter_con;

        Log.e("policy_Bonus_Query:", query2);
        Cursor cursor = db.rawQuery(query2, null);

        // looping through all rows and adding to list
        if (cursor.moveToFirst()) {
            do {
                PolicyBonusProduct policyBonusProduct = new PolicyBonusProduct();
                policyBonusProduct.setPolicy_id(cursor.getString(0));
                policyBonusProduct.setOption_id(cursor.getString(1));
                policyBonusProduct.setBonus_product_id(cursor.getString(2));
                policyBonusProduct.setBonus_qty(cursor.getString(3));
                policyBonusProduct.setUnit_id(cursor.getString(4));
                policyBonusProduct.setProduct_name(cursor.getString(5));
                policyBonusProduct.setUnit_name(cursor.getString(6));

                Log.e("policyBonusProduct", policyBonusProduct.getBonus_product_id());

                // Adding bonus product to list
                policyBonusProductsArrayList.add(policyBonusProduct);
            } while (cursor.moveToNext());
        }
        // return bonus product list
        return policyBonusProductsArrayList;

    }

    public ArrayList<PolicyID> getPolicy_ID_List(String specialGroupId, String rootProductId, String memodate, String outlet_ID) {

        SQLiteDatabase db = this.getReadableDatabase();

        ArrayList<String> excludeArrayList = new ArrayList<String>();
        String exclude_policy_ID = "";

        String excluding_outlet_query="select \n" +
                "     pt.policy_id,\n" +
                "     pt.policy_name,\n" +
                "     pt.start_date,\n" +
                "     pt.end_date \n" +
                "    from Policy_Table pt\n" +
                "    inner join policy_root_product prp on pt.policy_id=prp.policy_id\n" +
                "    inner join DiscountBonusPolicyToExcludingOutletGroupSo exclud_ot on exclud_ot.discount_bonus_policy_id=pt.policy_id and exclud_ot.create_for=5\n" +
                "    inner join Bonus_Eligible_Outlets beo on beo.group_id=exclud_ot.reffrence_id and beo.outlet_id=  '" + outlet_ID + "'\n" +
                "    where\n" +
                "'" + memodate + "' between pt.start_date and pt.end_date\n" +
                "     and prp.root_product_id in (" + rootProductId + ")\n" +
                "    group by \n" +
                "    pt.policy_id,\n" +
                "    pt.policy_name,\n" +
                "    pt.start_date,\n" +
                "    pt.end_date";

        Log.e("POLICY_ID_QUERY_:", excluding_outlet_query);

        Cursor cursorEx = db.rawQuery(excluding_outlet_query, null);
        if (cursorEx.moveToFirst()) {
            do {
                exclude_policy_ID = cursorEx.getString(0);
                Log.e("ex_policy_id_cr", exclude_policy_ID);
                // Adding price to list
                excludeArrayList.add(exclude_policy_ID);
            } while (cursorEx.moveToNext());
        }

        String ExcludepolicyIdsString = TextUtils.join(", ", excludeArrayList);// Convert policy ids arrayList to string
        String excluding_condition="";
        if(ExcludepolicyIdsString.length()>0)
            excluding_condition="and pt.policy_id not in ("+ExcludepolicyIdsString+")";


        //------------------------------------------------------------------------------------------
        ArrayList<PolicyID> policyIDSArrayList = new ArrayList<>();
        String query2 = "select \n" +
                " pt.policy_id,\n" +
                " pt.policy_name,\n" +
                " pt.start_date,\n" +
                " pt.end_date \n" +
                "from Policy_Table pt\n" +
                "inner join policy_root_product prp on pt.policy_id=prp.policy_id\n" +
                "left join Bonus_Eligible_Group beg on beg.policy_id=pt.policy_id\n" +
                "left join Bonus_Eligible_Outlets beo on beo.group_id=beg.outlet_group_id and beo.outlet_id= '" + outlet_ID + "' \n" + "\n" +
                "left join Bonus_Eligible_Outlet_Categories beoc on beoc.policy_id=pt.policy_id and beoc.category_id=" + TempData.OutletCatagoryID + "\n" + "\n" +
                "left join DiscountBonusPolicyToSpecialGroupSo spg on spg.discount_bonus_policy_id=pt.policy_id and spg.reffrence_id in (" + specialGroupId + ")\n" +
                "where\n" +
                "'" + memodate + "' between pt.start_date and pt.end_date\n" + excluding_condition+
                "and pt.bonus_applicable=1 and prp.root_product_id in (" + rootProductId + ")\n" +
                " and (beo._id is not null or beoc._id is not null or spg.id is not null)\n" +
                "group by \n" +
                "pt.policy_id,\n" +
                "pt.policy_name,\n" +
                "pt.start_date,\n" +
                "pt.end_date";

        Log.e("POLICY_ID_QUERY:", query2);

        Cursor cursor = db.rawQuery(query2, null);

        // looping through all rows and adding to list
        if (cursor.moveToFirst()) {
            do {
                PolicyID policyID = new PolicyID();
                policyID.setPolicy_id(cursor.getString(0));
                policyID.setPolicy_name(cursor.getString(1));
                policyID.setStart_date(cursor.getString(2));
                policyID.setEnd_date(cursor.getString(3));

                Log.e("policy_id_from_cursor", policyID.getPolicy_id());

                // Adding price to list
                policyIDSArrayList.add(policyID);
            } while (cursor.moveToNext());
        }
        // return policy Id list
        return policyIDSArrayList;
    }

    public ArrayList<String> SpecialGroup_ID_List(String memodate, String outlet_ID) {
        SQLiteDatabase db = this.getReadableDatabase();

        ArrayList<String> sgIDArrayList = new ArrayList<String>();

        String Special_G_ID = "";
        String query2 = "select sg.pid from special_group sg\n" +
                "left join special_group_details sgdo on sg.pid=sgdo.special_group_id and sgdo.create_for=4\n" +
                "left join Bonus_Eligible_Outlets eo on eo.Group_id=sgdo.reffrence_id and eo.outlet_id= '" + outlet_ID + "' \n" + "\n" +
                "left join special_group_details sgdc on sg.pid=sgdc.special_group_id and sgdc.create_for=3 and" +
                " sgdc.reffrence_id=" + TempData.OutletCatagoryID + "\n" + "\n" +
                "where '" + memodate + "' between sg.start_date and sg.end_date\n" +
                "and (eo._id is not null or sgdc._id is not null)\n" +
                "group by sg.pid";

        Log.e("SG_ID_QUERY__:", query2);
        Cursor cursor = db.rawQuery(query2, null);

        // looping through all rows and adding to list
        if (cursor.moveToFirst()) {
            do {
                Special_G_ID = cursor.getString(0);
                Log.e("SG_ID", cursor.getString(0));
                // Adding SG_ID to list
                sgIDArrayList.add(Special_G_ID);
            } while (cursor.moveToNext());
        }
        // return contact list
        return sgIDArrayList;
    }

    public ArrayList<PolicyProduct> getPolicy_Product_List(String policyIds) {
        SQLiteDatabase db = this.getReadableDatabase();

        ArrayList<PolicyProduct> policyProductsArrayList = new ArrayList<PolicyProduct>();
        String query2 = "select\n" +
                "policy_id,\n" +
                "root_product_id\n" +
                "from policy_root_product \n" +
                "where policy_id in (" + policyIds + ")\n" +
                "order by policy_id";


        Log.e("POLICY_PRODUCT_QUERY:", query2);
        Cursor cursor = db.rawQuery(query2, null);

        // looping through all rows and adding to list
        if (cursor.moveToFirst()) {
            do {
                PolicyProduct policyProduct = new PolicyProduct();
                policyProduct.setPolicy_id(cursor.getString(0));
                policyProduct.setRoot_product_id(cursor.getString(1));

                Log.e("root_product_id_cur", policyProduct.getPolicy_id());

                // Adding policy product to list
                policyProductsArrayList.add(policyProduct);
            } while (cursor.moveToNext());
        }
        // return policy product list
        return policyProductsArrayList;
    }

    public ArrayList<HashMap<String, String>> getOption_List(String option_id) {
        SQLiteDatabase db = this.getReadableDatabase();

        ArrayList<HashMap<String, String>> policyWiseSlabsArrayList = new ArrayList<>();

        String query2 = "select \n" +
                "policy_id,\n" +
                "option_id,\n" +
                "min_qty,\n" +
                "policy_type,\n" +
                "discount_amount,\n" +
                "discount_type,\n" +
                "min_memo_val,\n" +
                "formula\n" +
                "from policy_product_Option\n" +
                "where \n" +
                "option_id=" + option_id + "\n" + "\n" +
                "order by min_qty desc";

        Log.e("POLICY_SLAB_QUERY:", query2);
        Cursor cursor = db.rawQuery(query2, null);

        // looping through all rows and adding to list
        if (cursor.moveToFirst()) {
            do {
                HashMap<String, String> policyWiseSlab = new HashMap<>();
                policyWiseSlab.put("Policy_id", cursor.getString(0));
                policyWiseSlab.put("Option_id",cursor.getString(1));
                policyWiseSlab.put("Min_qty",cursor.getString(2));
                policyWiseSlab.put("Policy_type", cursor.getString(3));
                policyWiseSlab.put("Discount_amt",cursor.getString(4));
                policyWiseSlab.put("Discount_type", cursor.getString(5));
                policyWiseSlab.put("Min_memo_val", cursor.getString(6));
                policyWiseSlab.put("Formula", cursor.getString(7));
                // Adding policy wise slab to list
                policyWiseSlabsArrayList.add(policyWiseSlab);
            } while (cursor.moveToNext());
        }
        // return policy product list
        return policyWiseSlabsArrayList;
    }


    public void deleteattendaceData(String date) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("delete from attendance  where date!='"+date+"' and is_push='1'", null);

    }

    public ArrayList<String> getunPushableMemo() {

        SQLiteDatabase db = this.getReadableDatabase();

        ArrayList<String> memos = new ArrayList<>();

        String query2 = "select memo_no from memos where provided_bonus =1";

        Log.e("POLICY_SLAB_QUERY:", query2);
        Cursor cursor = db.rawQuery(query2, null);

        // looping through all rows and adding to list
        if (cursor.moveToFirst()) {
            do {

                memos.add(cursor.getString(0));
            } while (cursor.moveToNext());
        }
        // return policy product list
        return memos;
    }


    public boolean checkOutletCreatePermission(String currentDateTime) {
        Cursor c = rawQuery("Select * from outlet_permission where '"+currentDateTime+"' between start_time and end_time and no_of_outlet>0");

        c.moveToFirst();
        if (c.getCount()>0 && c!=null){

            return true;
        }

        return false;

    }

    public void updatePermission(String currentDateTime) {

        excQuery( "update outlet_permission set no_of_outlet=(no_of_outlet-1) where '"+currentDateTime+"' between start_time and end_time and no_of_outlet>0");

    }
}