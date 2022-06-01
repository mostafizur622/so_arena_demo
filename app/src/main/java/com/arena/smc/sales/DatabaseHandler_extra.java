package com.arena.smc.sales;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;

import org.apache.http.NameValuePair;
import org.apache.http.message.BasicNameValuePair;

import android.content.ContentValues;
import android.content.Context;
import android.content.ClipData.Item;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

public class DatabaseHandler_extra extends SQLiteOpenHelper {

	// All Static variables
	// Database Version
	private static final int DATABASE_VERSION = 18;

	// Database Name
	private static final String DATABASE_NAME = "sales_db";

	// Contacts table name
	
	
	private static final String TABLE_SESSION="session";
	private static final String TABLE_SESSION_PRODUCT="session_product";
	
	 private static final String TABLE_DOCTOR_TYPE = "doctor_type";
		private static final String TABLE_DOCTOR_QUALIFICATION = "doctor_qualification";
		private static final String TABLE_DOCTOR="doctor_registration";
		private static final String TABLE_DOCTOR_VISIT="doctor_visit";
		private static final String TABLE_DOCTOR_DETAILS="doctor_details";
		
	private static final String TABLE_INBOX_MESSAGES = "inbox_messages";
	private static final String TABLE_OUTBOX_MESSAGES = "outbox_messages";
	private static final String TABLE_DESIGNATION = "designation";
	
	private static final String TABLE_LOCATIONS = "locations";
	private static final String TABLE_CREDIT_COLLECTION = "credit_collections";
	private static final String TABLE_PRODUCT_COMBINATIONS = "product_combinations";
	private static final String TABLE_PRODUCT_PRICE = "product_prices";
	private static final String TABLE_PAYMENTS = "payments";
	private static final String TABLE_CURRENT_PROMOTIONS = "current_promotions";
	private static final String TABLE_CURRENT_PROMOTION_PRODUCTS = "current_promotion_products";
	private static final String TABLE_PRODUCT_RETURNS = "product_returns";
	private static final String TABLE_PRODUCT_RETURNS_NCB = "ncp_returns";


	private static final String TABLE_BONUSES = "bonuses";
	
	private static final String TABLE_VAN_STOCK = "van_stocks";
	private static final String TABLE_SO_STOCK="so_stocks";
	private static final String TABLE_NCP_STOCK="ncp_stocks";

	
	private static final String TABLE_PRODUCT_BOOLEAN="product_boolean_table";
	private static final String TABLE_PRODUCT="products";
	private static final String TABLE_OUTLET="outlets";
	
	private static final String TABLE_MARKET="markets";
	private static final String TABLE_BONUS_TYPE="bonus_type";
	
	private static final String TABLE_BONUS_DETAILS="bonus_details";
	private static final String TABLE_GIFT_ISSUE="gift_issue";
	private static final String TABLE_GIFT_ISSUE_DETAILS="gift_issue_details";
	private static final String TABLE_MARQUE="marquee";
	private static final String TABLE_THANA="thana";
	private static final String TABLE_NGO="ngo";
	private static final String TABLE_PRODUCT_CATEGORY="product_categories";
	private static final String TABLE_CHALLAN="challan";
	private static final String TABLE_CHALLAN_DETAILS="challan_details";
	private static final String TABLE_CHALLAN_NCP="ncp_challan";
	private static final String TABLE_CHALLAN_DETAILS_NCP="ncp_challan_details";


	private static final String TABLE_CLINIC="clinic";
	private static final String TABLE_PRODUCTS_TARGET="products_target";
	private static final String TABLE_MONTHLY_EFFECTIVE_CALL="monthly_effective_call";
	private static final String TABLE_MONTHLY_OUTLET_COVERAGE="monthly_outlet_coverage";
	private static final String TABLE_UNIT="unit";

	private static final String TABLE_GENERAL_NOTICE="general_notice";
	private static final String TABLE_INSTRUMENT_TYPE="instrument_type";
	private static final String TABLE_INSTRUMENT_NO="instrument_no";
	private static final String TABLE_SALES_WEEKS="sales_weeks";
	private static final String TABLE_POST_DEPOSIT="deposits";
	
	private static final String TABLE_MEMOS="memos";
	private static final String TABLE_MEMO_DETAILS="memo_details";
	private static final String TABLE_SO="soTable";
	private static final String TABLE_BANK_BANCH="bank_banch";
	private static final String TABLE_TERITORY="territory";
	private static final String TABLE_PRODUCT_TYPE="product_types";
	private static final String TABLE_OUTLET_CATEGORY="outlet_categories";
	private static final String TABLE_VISIT_PLAN="visit_plans";
	
	private static final String TABLE_CLAIM_TYPE = "claim_type";
	private static final String TABLE_CLAIMS = "claims";
	
	

	private static final String KEY_ID = "_id";
	private static final String KEY_OUTLET_ID = "outlet_id";
	private static final String KEY_DATE = "date";
	private static final String KEY_MEMO_NO = "memo_no";
	private static final String KEY_MEMO_VALUE = "memo_value";
	private static final String KEY_COLLECT_DATE = "collect_date";
	private static final String KEY_INST_TYPE = "inst_type";
	private static final String KEY_DUE_AMOUNT = "due_amount";
	private static final String KEY_PAID_AMOUNT = "paid_amount";

	String [] credit_collection_table_Columns = {"_id","outlet_id","date","memo_no","memo_value","collect_date","inst_type","due_amount","paid_amount"};

	SQLiteDatabase db1;

	public DatabaseHandler_extra(Context context) {
		
		super(context, DATABASE_NAME, null, DATABASE_VERSION);
		
	
	}

	// Creating Tables
	@Override
	public void onCreate(SQLiteDatabase db) {
		


//.....................................Bonus Party Reports...........................................
		String BonusParty = "CREATE TABLE IF NOT EXISTS " + "bonus_party" + "("
				+ "_id" + " INTEGER PRIMARY KEY," + 
				"so_id" + " INTEGER,"	+ 
				"market_id" + " INTEGER,"+
				"outlet_id" + " INTEGER,"+
				"bonus_party_id" + " INTEGER,"+
				"product_id" + " INTEGER,"	+ 
				"target_quantity" + " DOUBLE,"+ 
				"achieve_quantity" + " DOUBLE,"+ 
				"call_quantity" + " DOUBLE,"+	
				"stump" + " DOUBLE"	
				+ ")";
		db.execSQL(BonusParty);
		
		
		
		
		
//.....................................Sales Targets...........................................
			String SalesTarget = "CREATE TABLE IF NOT EXISTS " + "sales_targets" + "("
					+ "_id" + " INTEGER PRIMARY KEY," + 
					"so_id" + " INTEGER,"	+ 
					"territory_id" + " INTEGER,"+ 
					"fiscal_year_id" + " INTEGER,"+
					"month_id" + " INTEGER,"+
					"product_id" + " INTEGER,"	+ 
					"target_quantity" + " DOUBLE,"+ 
					"achieve_quantity" + " DOUBLE,"+ 
					"target_amount" + " DOUBLE,"+
					"achieve_amount" + " DOUBLE"	
					+ ")";
			db.execSQL(SalesTarget);
			
		
		
//.....................................SO Targets...........................................
		String SOTarget = "CREATE TABLE IF NOT EXISTS " + "so_targets" + "("
				+ "_id" + " INTEGER PRIMARY KEY," + 
				"so_id" + " INTEGER,"	+ 
				"territory_id" + " INTEGER,"	+ 
				"type_id" + " INTEGER,"	+  //1 for OC,2 for EC and 3 for Session
				"month_id" + " INTEGER,"	+
				"target_pharma_oc" + " DOUBLE,"	+ 
				"achieve_pharma_oc" + " DOUBLE,"	+ 
				"target_non_pharma_oc" + " DOUBLE,"+ 	
				"achieve_non_pharma_oc" + " DOUBLE,"+ 	
				"target_pharma_ec" + " DOUBLE,"+ 	
				"achieve_pharma_ec" + " DOUBLE,"+ 	
				"target_non_pharma_ec" + " DOUBLE,"+ 	
				"achieve_non_pharma_ec" + " DOUBLE,"+ 	
				"target_session" + " DOUBLE,"+ 	
				"achieve_session" + " DOUBLE,"+ 
				"target_participient" + " DOUBLE,"+	
				"achieve_participient" + " DOUBLE"
				+ ")";
		db.execSQL(SOTarget);
	
		
//.................................................Matarial Conditions..............................		
		String Matarial = "CREATE TABLE IF NOT EXISTS " + "matarials" + "("
				+ "_id" + " INTEGER PRIMARY KEY," + 
				"id" + " INTEGER,"	+ 
				"name" + " VARCHAR"	
				+ ")";
		db.execSQL(Matarial);
//.....................
		String CREATE_SESSION_TABLE = "CREATE TABLE IF NOT EXISTS " + TABLE_SESSION + "("
				+ "_id" + " INTEGER PRIMARY KEY," + 
				"session_name" + " VARCHAR,"	+ 
				"session_id" + " INTEGER,"	+ 
				"is_held" + " INTEGER,"	+ 
				"male" + " INTEGER,"	+ 
				"female" + " INTEGER,"	+ 
				"isPushed" + " INTEGER,"	+ 
				"isgiftpushed" + " INTEGER,"	+ 
				"updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" + ")";
		db.execSQL(CREATE_SESSION_TABLE);
		
		String CREATE_SESSION_PRODUCT_TABLE = "CREATE TABLE IF NOT EXISTS " + TABLE_SESSION_PRODUCT + "("
				+ "_id" + " INTEGER PRIMARY KEY," + 
				"session_id" + " INTEGER,"	+ 
				"product_id" + " INTEGER,"	+ 
				"quantity" + " DOUBLE"+ ")";
		db.execSQL(CREATE_SESSION_PRODUCT_TABLE);
		
	
		
		String CREATE_DOCTOR_TYPE_TABLE = "CREATE TABLE IF NOT EXISTS " + TABLE_DOCTOR_TYPE + "("
				+ "_id" + " INTEGER PRIMARY KEY," + 
				"doctor_type_id" + " INTEGER, " + 
				"type_name" + " VARCHAR, "+ 
				"updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" +
				")";
		db.execSQL(CREATE_DOCTOR_TYPE_TABLE);
		
		
		String CREATE_DOCTOR_QUALIFICATION_TABLE = "CREATE TABLE IF NOT EXISTS " + TABLE_DOCTOR_QUALIFICATION + "("
				+ "_id" + " INTEGER PRIMARY KEY," + 
				"doctor_type_id" + " INTEGER, " + 
				"qualification_id" + " INTEGER, "+ 
				"qualification_name" + " VARCHAR, "	+ 
				"updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" +
				")";
		db.execSQL(CREATE_DOCTOR_QUALIFICATION_TABLE);
		
		
			String CREATE_DOCTOR = "CREATE TABLE IF NOT EXISTS " + TABLE_DOCTOR + "("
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
			"isPushed"+		" INTEGER,"+
			"updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" +
			")";
			db.execSQL(CREATE_DOCTOR);
			
			

			   //.................................DOCTOR VISIT...........................................
			String CREATE_DOCTOR_VISIT = "CREATE TABLE IF NOT EXISTS " + TABLE_DOCTOR_VISIT + "("
					+ "_id" + " INTEGER PRIMARY KEY," + 
					"so_id" + " INTEGER,"	+ 
					"territory_id" + " INTEGER,"	+ 
					"place_of_visit" + " VARCHAR,"	+ 
					"night_halting" + " VARCHAR,"	+ 
					"market_id" + " INTEGER,"	+ 
					"pharmacy_id" + " INTEGER,"	+ 
					"clinic_name" + " VARCHAR,"	+ 
					"doctor_id" + " INTEGER,"	+ 
					"visit_id" + " VARCHAR,"	+ 
					"date" + " DATE,"	+ 
					"visit_date_time" + " DATETIME,"	+ 
					"lati" + " DOUBLE,"	+ 
					"longi" + " DOUBLE,"	+ 
					"isPushed"+		" INTEGER,"+
					"isgiftpushed"+		" INTEGER,"+
					"updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" +
					")";
					db.execSQL(CREATE_DOCTOR_VISIT);
	
	 
			
	   //.................................DOCTOR DETAILS...........................................
	String CREATE_DOCTOR_DETAILS = "CREATE TABLE IF NOT EXISTS " + TABLE_DOCTOR_DETAILS + "("
			+ "_id" + " INTEGER PRIMARY KEY," + 
			"so_id" + " INTEGER,"	+ 
			"visit_id" + " VARCHAR,"	+ //-id
			"product_id" + " INTEGER,"	+ 
			"product_type" + " VARCHAR,"	+ 
			"product_qty" + " DOUBLE,"	+ 
			"updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" +
			")";
			db.execSQL(CREATE_DOCTOR_DETAILS);
	
	
		
		
		String CREATE_CLAIM_TYPE_TABLE = "CREATE TABLE IF NOT EXISTS " + TABLE_CLAIM_TYPE + "("
				+ "_id" + " INTEGER PRIMARY KEY," + 
				"claim_id" + " INTEGER,"	+ 
				"claim_name" + " VARCHAR"+ ")";
		db.execSQL(CREATE_CLAIM_TYPE_TABLE);
		
		
		
		String CREATE_CLAIMS_TABLE = "CREATE TABLE IF NOT EXISTS " + TABLE_CLAIMS + "("
				+ "_id" + " INTEGER PRIMARY KEY," + 
				"challan_no" + " VARCHAR,"	+ 
				"claim_id" + " VARCHAR,"	+ 
				"claim_type" + " INTEGER,"	+ 
				"product_id" + " INTEGER,"	+ 
				"quantity" + " DOUBLE,"	+ 
				"claim_date" + " DATE,"	+ 
				"claim_by" + " INTEGER,"	+ 
				"ispushed" + " INTEGER,"	+ 
				"status" + " VARCHAR"+ ")";
		db.execSQL(CREATE_CLAIMS_TABLE);
		
		
		String CREATE_TABLE_VISIT_PLAN_TABLE = "CREATE TABLE IF NOT EXISTS " + TABLE_VISIT_PLAN + "("
				+ "_id" + " INTEGER PRIMARY KEY," + 
				"visit_plan_id" + " INTEGER,"	+ 
				"visit_plan_date" + " VARCHAR,"	+ 
				"market_id" + " VARCHAR,"	+ 
				"so_id" + " INTEGER,"+
				"description" + " VARCHAR, "+
				"isPushed" + " INTEGER, "+
				"updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))"+ ")";
		db.execSQL(CREATE_TABLE_VISIT_PLAN_TABLE);

		String CREATE_LOCATIONS_TABLE = "CREATE TABLE IF NOT EXISTS " + TABLE_LOCATIONS + "("
				+ "_id" + " INTEGER PRIMARY KEY," + 
				"location_id" + " INTEGER,"	+ 
				"location_name" + " VARCHAR,"	+ 
				"thana_id" + " INTEGER,"+ 
				//"updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))"+ ")";
				"updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))"+ ")";
				//DATETIME((DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME')), 'LOCALTIME')DATETIME((DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME')), 'LOCALTIME')
		db.execSQL(CREATE_LOCATIONS_TABLE);
		

		String CREATE_CREDIT_COLLECTION_TABLE = "CREATE TABLE IF NOT EXISTS " + TABLE_CREDIT_COLLECTION + "("
				+ KEY_ID + " INTEGER PRIMARY KEY," + 
				KEY_OUTLET_ID + " VARCHAR,"	+ 
				KEY_DATE + " DATE,"	+ 
				KEY_MEMO_NO + " VARCHAR,"	+ 
	     		KEY_MEMO_VALUE + " DOUBLE,"	+ 
				KEY_COLLECT_DATE + " DATE,"	+ 
				KEY_INST_TYPE + " INTEGER,"	+ 
				KEY_DUE_AMOUNT + " DOUBLE,"	+ 
				KEY_PAID_AMOUNT + " DOUBLE," + 
				"updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" + ")";
		db.execSQL(CREATE_CREDIT_COLLECTION_TABLE);
		
		

		
		String CREATE_PRODUCT_COMBINATIONS_TABLE = "CREATE TABLE IF NOT EXISTS " + TABLE_PRODUCT_COMBINATIONS + "("
				+ "_id" + " INTEGER PRIMARY KEY," + 
				"product_id" + " INTEGER,"	+ 
				"combination_id" + " INTEGER,"	+ 
				"min_quantity" + " DOUBLE,"	+ 
				"price" + " DOUBLE,"	+ 
				"effective_date" + " DATE," + 
				"updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" + ")";
		db.execSQL(CREATE_PRODUCT_COMBINATIONS_TABLE);
			
		String CREATE_PRODUCT_PRICE_TABLE = "CREATE TABLE IF NOT EXISTS " + TABLE_PRODUCT_PRICE + "("
				+ "_id" + " INTEGER PRIMARY KEY," + 
				"product_id" + " INTEGER,"	+ 
				"target_custommer" + " INTEGER,"	+ 
				"institute_id" + " INTEGER,"	+ 
				"price" + " DOUBLE,"	+ 
				"effective_date" + " DATE,"	+ 
				"updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" + ")";
		db.execSQL(CREATE_PRODUCT_PRICE_TABLE);
		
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
				"outlet_id" + " INTEGER,"	+ 
				"memo_no" + " VARCHAR,"	+ 
				"memo_value" + " DOUBLE,"	+ 
				"due_amount" + " DOUBLE,"	+ 
				"paid_amount" + " DOUBLE,"	+ 
				"inst_type" + " INTEGER,"	+ 
				"bank_branch_id" + " INTEGER,"	+ 
				"collect_date" + " DATE,"	+ 
				"memo_date" + " DATE,"	+ 
				"is_pushed" + " INTEGER,"	+ 
				"updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" + ")";
		db.execSQL(CREATE_PAYMENTS_TABLE);
		
		
		/*_id	int	primary key	
		so_id	int		
		message	varchar		
		message_id	int*/		

		
		String CREATE_CURRENT_PROMOTIONS_TABLE = "CREATE TABLE IF NOT EXISTS " + TABLE_CURRENT_PROMOTIONS + "("
				+ "_id" + " INTEGER PRIMARY KEY," + 
				"so_id" + " INTEGER,"	+ 
				"current_promotion_id" + " INTEGER,"	+ 
				"message" + " VARCHAR,"	+ 
				"message_id" + " INTEGER"+ ")";
		db.execSQL(CREATE_CURRENT_PROMOTIONS_TABLE);
		
		/*_id	int
		current_promotion_id	int
		product_id*/	

		
		String CREATE_CURRENT_PROMOTION_PRODUCTS_TABLE = "CREATE TABLE IF NOT EXISTS " + TABLE_CURRENT_PROMOTION_PRODUCTS + "("
				+ "_id" + " INTEGER PRIMARY KEY," + 
				"current_promotion_id" + " INTEGER,"	+ 
				"product_id" + " INTEGER,"+ 
				"updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" +")";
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
				"so_id" + " INTEGER,"	+ 
				"challan_no" + " INTEGER,"	+ 
				"challan_date" + " DATE,"	+ 
				"product_id" + " INTEGER,"	+ 
				"quantity" + " DOUBLE,"	+ 
				"unit" + " INTEGER,"	+ 
				"batch_no" + " VARCHAR,"	+ 
				"expire_date" + " DATE,"	+ 
				"product_category_id" + " INTEGER,"	+ 
				"remarks" + " VARCHAR,"	+ 
				"inventory_status_id" + " INTEGER,"	+ 
				"isPushed" + " INTEGER,"+ 
				"updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" + ")";
		db.execSQL(CREATE_PRODUCT_RETURNS_TABLE);
		
		/*_id	int 
		message	varchar
		message_date	date*/

		
		String CREATE_INBOX_MESSAGES_TABLE = "CREATE TABLE IF NOT EXISTS " + TABLE_INBOX_MESSAGES + "("
				+ "_id" + " INTEGER PRIMARY KEY," + 
				"message" + " VARCHAR,"	+ 
				"message_id" + " INTEGER,"	+ 
				"message_date" + " DATE,"+
				"updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))"+")";
				
		db.execSQL(CREATE_INBOX_MESSAGES_TABLE);
		
		
		String CREATE_DESIGNATION_TABLE = "CREATE TABLE IF NOT EXISTS " + TABLE_DESIGNATION + "("
				+ "_id" + " INTEGER PRIMARY KEY," + 
				"designation_id" + " INTEGER,"	+ 
				"designation_name" + " VARCHAR,"+ 
				"updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))"+")";
		db.execSQL(CREATE_DESIGNATION_TABLE);
		
		String CREATE_OUTBOX_MESSAGES_TABLE = "CREATE TABLE IF NOT EXISTS " + TABLE_OUTBOX_MESSAGES + "("
				+ "_id" + " INTEGER PRIMARY KEY," + 
				"message" + " VARCHAR,"	+ 
				"send_to" + " INTEGER,"	+ 
				"message_date" + " DATE,"	+ 
				"ispushed" + " INTEGER"+ ")";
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
				"mother_product_id" + " INTEGER,"	+ 
				"mother_product_qty" + " DOUBLE,"	+ 
				"bonus_product_id" + " INTEGER,"	+ 
				"bonus_product_qty" + " DOUBLE,"	+ 
				"start_date" + " DATE,"	+ 
				"end_date" + " DATE,"+ 
				"updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" + ")";
		db.execSQL(CREATE_BONUSES_TABLE);
		
		
	//...........................................VAN TABLE......................................	
		String CREATE_VAN_TABLE = "CREATE TABLE IF NOT EXISTS " + TABLE_VAN_STOCK + "("
				+ "_id" + " INTEGER PRIMARY KEY," + 
				"so_id" + " INTEGER,"	+ 
				"product_id" + " INTEGER,"	+ 
				"quantity" + " DOUBLE,"	+ 
				"unit" + " DOUBLE,"	+ 
				"product_category_id" + " INTEGER,"	+ 
				"batch_no" + " VARCHAR,"	+ 
				"expire_date" + " DATE,"	+ 
				"current_inventory_id" + " INTEGER,"	+ 
				"product_type_id" + " INTEGER,"+ 
				"updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" + ")";
				db.execSQL(CREATE_VAN_TABLE);
	
	//.......................................... SO STOCK TABLE.....................................
		String CREATE_SO_TABLE = "CREATE TABLE IF NOT EXISTS " + TABLE_SO_STOCK + "("
				+ "_id" + " INTEGER PRIMARY KEY," + 
				"so_id" + " INTEGER,"	+ 
				"product_id" + " INTEGER,"	+ 
				"quantity" + " DOUBLE,"	+ 
				"unit" + " DOUBLE,"	+ 
				"product_category_id" + " INTEGER,"	+ 
				"batch_no" + " VARCHAR,"	+ 
				"expire_date" + " DATE,"	+ 
				"current_inventory_id" + " INTEGER,"	+ 
				"product_type_id" + " INTEGER,"+ 
				"updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" + ")";
				db.execSQL(CREATE_SO_TABLE);
	

				//...........................................NCP RETURN Collection............................................
				String CREATE_PRODUCT_RETURNS_NCB = "CREATE TABLE IF NOT EXISTS " + TABLE_PRODUCT_RETURNS_NCB + "("
						+ "_id" + " INTEGER PRIMARY KEY," + 
						"so_id" + " INTEGER,"	+ 
						"market_id" + " VARCHAR,"	+ 
						"outlet_id" + " INTEGER,"	+ 
						"challan_no" + " VARCHAR,"	+ 
						"challan_date" + " DATE,"	+ 
						"product_id" + " INTEGER,"	+ 
						"quantity" + " DOUBLE,"	+ 
						"provide_quantity" + " DOUBLE,"	+ 
						"unit" + " INTEGER,"	+ 
						"batch_no" + " VARCHAR,"	+ 
						"expire_date" + " DATE,"	+ 
						"product_category_id" + " INTEGER,"	+ 
						"remarks" + " VARCHAR,"	+ 
						"isPushed" + " INTEGER,"+ 
						"updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" +")";
				db.execSQL(CREATE_PRODUCT_RETURNS_NCB);
				
				
				//.......................................... NCP STOCK TABLE.....................................
				String CREATE_SO_TABLE_NCP = "CREATE TABLE IF NOT EXISTS " + TABLE_NCP_STOCK + "("
						+ "_id" + " INTEGER PRIMARY KEY," + 
						"so_id" + " INTEGER,"	+ 
						"product_id" + " INTEGER,"	+ 
						"quantity" + " DOUBLE,"	+ 
						"unit" + " INTEGER,"	+ 
						"product_category_id" + " INTEGER,"	+ 
						"batch_no" + " VARCHAR,"	+ 
						"expire_date" + " DATE,"	+ 
						"current_inventory_id" + " INTEGER,"	+ 
						"product_type_id" + " INTEGER,"+ 
						"updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" + ")";
						db.execSQL(CREATE_SO_TABLE_NCP);
		  
						//.................................NCP CHALLAN(Pull)...................................
						String CREATE_NCP_CHALLAN = "CREATE TABLE IF NOT EXISTS " + TABLE_CHALLAN_NCP + "("
								+ "_id" + " INTEGER PRIMARY KEY," + 
								"so_id" + " INTEGER,"	+ 
								"chalan_id" + " INTEGER,"	+ 
								"chalan_no" + " VARCHAR,"	+ 
								"chalan_date" + " DATE,"	+ 
								"received_date" + " DATE,"	+ 
								"status" + " INTEGER,"	+ 
								"isProccesed" + " INTEGER,"	+ 
								"isAck" + " INTEGER,"	+ 
								"updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" +
								")";
								db.execSQL(CREATE_NCP_CHALLAN);
				//.................................NCP CHALLAN DETAILS...........................................
				String CREATE_TABLE_CHALLAN_DETAILS_NCP = "CREATE TABLE IF NOT EXISTS " + TABLE_CHALLAN_DETAILS_NCP + "("
						+ "_id" + " INTEGER PRIMARY KEY," + 
						"so_id" + " INTEGER,"	+ 
						"chalan_id" + " INTEGER,"	+ 
						"chalan_no" + " VARCHAR,"	+ 
						"product_id" + " INTEGER,"	+ 
						"quantity" + " DOUBLE,"	+ 
						"unit" + " DOUBLE,"	+ 
						"batch_no" + " VARCHAR,"	+ 
						"expire_date" + " DATE,"	+ 
						"current_inventory_id" + " INTEGER,"	+ 
						"updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" +
						")";
						db.execSQL(CREATE_TABLE_CHALLAN_DETAILS_NCP);

						

	//.........................................PRODUCT TABLE..........................................	
		String CREATE_PRODUCT_TABLE = "CREATE TABLE IF NOT EXISTS " + TABLE_PRODUCT + "("
				+ "_id" + " INTEGER PRIMARY KEY," + 
				"so_id" + " INTEGER,"	+ 
				"product_id" + " INTEGER,"	+ 
				"product_name" + " VARCHAR,"	+ 
				"quantity" + " DOUBLE,"	+ 
				"product_category_id" + " INTEGER,"	+ 
				"product_type_id" + " INTEGER,"	+ 
				"product_order" + " INTEGER,"	+ 
				"updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" +
				")";
				db.execSQL(CREATE_PRODUCT_TABLE);
	

	//.................................PRODUCT BOOLEAN TABLE...........................................
		String CREATE_TABLE_PRODUCT_BOOLEAN = "CREATE TABLE IF NOT EXISTS " + TABLE_PRODUCT_BOOLEAN + "("
				+ "_id" + " INTEGER PRIMARY KEY," + 
				"so_id" + " INTEGER,"	+ 
				"outlet_id" + " INTEGER,"	+ 
				"product_id" + " INTEGER,"	+ 
				"quantity" + " DOUBLE,"	+ 
				"boolean" + " VARCHAR,"	+ 
				"product_category_id" + " INTEGER,"	+ 
				"updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" +
				")";
				db.execSQL(CREATE_TABLE_PRODUCT_BOOLEAN);

				
			//...............................OUTLET CATEGORY......................................................
			String CREATE_OUTLET_CATEGORY = "CREATE TABLE IF NOT EXISTS " + TABLE_OUTLET_CATEGORY + "("
					+ "_id" + " INTEGER PRIMARY KEY," + 
					"outlet_category_id" + " INTEGER,"	+ 
					"outlet_category_name" + " INTEGER,"	+ 
					"updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" +
					")";
					db.execSQL(CREATE_OUTLET_CATEGORY);
			
		

	//...............................OUTLET TABLE......................................................
		String CREATE_OUTLET_TABLE = "CREATE TABLE IF NOT EXISTS " + TABLE_OUTLET + "("
				+ "_id" + " INTEGER PRIMARY KEY," + 
				"outlet_id" + " VARCHAR,"	+ 
				"so_id" + " INTEGER,"	+ 
				"thana_id" + " INTEGER,"	+ 
				"market_id" + " VARCHAR,"	+ 
				"outlet_category_id" + " INTEGER,"	+ 
				"ngo_ins_id" + " INTEGER,"	+
				"project_id" + " INTEGER,"	+ 
				"outlet_name" + " VARCHAR,"	+ 
				"incharge_name" + " VARCHAR,"	+ 
				"owner_name" + " VARCHAR,"	+ 
				"mobile" + " VARCHAR,"	+ 
				"address" + " VARCHAR,"	+ 
				"outlet_code" + " VARCHAR,"	+ 
				"pharma_type" + " INTEGER,"	+ 
				"latitude" + " DOUBLE,"	+ 
				"langitude" + " DOUBLE,"	+ 
				"isNgo" + " INTEGER,"	+ 
				"isPushed" + " INTEGER,"	+ 
				"bonus_party_type" + " INTEGER,"	+
				"isUpdated" + " INTEGER,"	+ 				
				"updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" +
				")";
				db.execSQL(CREATE_OUTLET_TABLE);

		
		//.................................MARKET TABLE...........................................
		String CREATE_TABLE_MARKET = "CREATE TABLE IF NOT EXISTS " + TABLE_MARKET + "("
				+ "_id" + " INTEGER PRIMARY KEY," + 
				"so_id" + " INTEGER,"	+ 
				"thana_id" + " INTEGER,"	+ 
				"location_type_id" + " INTEGER,"	+ 
				"territory_id" + " INTEGER,"	+ 
				"market_name" + " VARCHAR,"	+
				"is_active" + " INTEGER,"	+
				"market_code" + " VARCHAR,"	+ 
				"address" + " VARCHAR,"	+ 
				"market_id" + " VARCHAR,"	+ 
				"isPushed" + " INTEGER,"	+
				"updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" +
				")";
				db.execSQL(CREATE_TABLE_MARKET);
	
	
			
	
		//.................................BONUS TYPE...........................................
			String CREATE_TABLE_BONUS_TABLE = "CREATE TABLE IF NOT EXISTS " + TABLE_BONUS_TYPE + "("
				+ "_id" + " INTEGER PRIMARY KEY," + 
				"so_id" + " INTEGER,"	+ 
				"market_id" + " VARCHAR,"	+ 
				"bonus_type_id" + " INTEGER,"	+ 
				"bonus_type_name" + " VARCHAR,"	+ 
				"updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" +
				")";
				db.execSQL(CREATE_TABLE_BONUS_TABLE);
	
		//.................................BONUS DETAILS...........................................
		String CREATE_TABLE_BONUS_DETAILS = "CREATE TABLE IF NOT EXISTS " + TABLE_BONUS_DETAILS + "("
				+ "_id" + " INTEGER PRIMARY KEY," + 
				"so_id" + " INTEGER,"	+ 
				"outlet_id" + " INTEGER,"	+ 
				"product_id" + " INTEGER,"	+ 
				"target" + " DOUBLE,"	+ 
				"achieve" + " DOUBLE,"	+ 
				"stamp" + " DOUBLE,"	+ 
				"bonus_type_id" + " INTEGER,"	+ 
				"status" + " VARCHAR,"	+ 
				"updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" +
				")";
				db.execSQL(CREATE_TABLE_BONUS_DETAILS);

	
		//.................................GIFT ISSUE...........................................
		String CREATE_TABLE_GIFT_ISSUE = "CREATE TABLE IF NOT EXISTS " + TABLE_GIFT_ISSUE + "("
				+ "_id" + " INTEGER PRIMARY KEY," + 
				"so_id" + " INTEGER,"	+ 
				"outlet_id" + " INTEGER,"	+ 
				"gift_issue_id" + " VARCHAR,"	+ 
				"gift_issued_by" + " VARCHAR,"	+ 
				"gift_issue_date" + " DATE,"	+ 
				"memo_no" + " VARCHAR,"	+ 
				"isPushed" + " INTEGER,"	+ 
				"updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" +
				")";
				db.execSQL(CREATE_TABLE_GIFT_ISSUE);


				//.................................GIFT ISSUE...........................................
				String CREATE_TABLE_GIFT_ISSUE_DETAILS = "CREATE TABLE IF NOT EXISTS " + TABLE_GIFT_ISSUE_DETAILS + "("
						+ "_id" + " INTEGER PRIMARY KEY," + 
						"gift_issue_id" + " VARCHAR,"	+ 
						"product_id" + " INTEGER,"	+ 
						"quantity" + " DOUBLE,"	+ 
						"updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" +
						")";
						db.execSQL(CREATE_TABLE_GIFT_ISSUE_DETAILS);

				
				
		//.................................MARQUEE...........................................
		String CREATE_MARQUEE = "CREATE TABLE IF NOT EXISTS " + TABLE_MARQUE + "("
				+ "_id" + " INTEGER PRIMARY KEY," + 
				"marquee_id" + " INTEGER,"	+ 
				"marquee_name" + " VARCHAR,"	+ 
				"updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" +	")";
				db.execSQL(CREATE_MARQUEE);
		
				
		//.................................THANA...........................................
		String CREATE_THANA = "CREATE TABLE IF NOT EXISTS " + TABLE_THANA + "("
				+ "_id" + " INTEGER PRIMARY KEY," + 
				"thana_id" + " INTEGER,"	+ 
				"thana_name" + " VARCHAR,"	+ 
				"so_id" + " INTEGER,"	+ 
				"updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" +
				")";
				db.execSQL(CREATE_THANA);


		//...................................NGO.........................................
		String CREATE_NGO = "CREATE TABLE IF NOT EXISTS " + TABLE_NGO + "("
				+ "_id" + " INTEGER PRIMARY KEY," + 
				"ngo_id" + " INTEGER,"	+ 
				"ngo_name" + " VARCHAR,"	+ 
				"updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" +
				")";
				db.execSQL(CREATE_NGO);

		//.................................PRODUCT CATEGORY...........................................
		String CREATE_PRODCUCT_CATEGORY = "CREATE TABLE IF NOT EXISTS " + TABLE_PRODUCT_CATEGORY + "("
				+ "_id" + " INTEGER PRIMARY KEY," + 
				"so_id" + " INTEGER,"	+ 
				"category_id" + " INTEGER,"	+ 
				"category_name" + " VARCHAR,"	+ 
				"updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" +
				")";
				db.execSQL(CREATE_PRODCUCT_CATEGORY);

		
		//.................................CHALLAN...........................................
		String CREATE_CHALLAN = "CREATE TABLE IF NOT EXISTS " + TABLE_CHALLAN + "("
				+ "_id" + " INTEGER PRIMARY KEY," + 
				"so_id" + " INTEGER,"	+ 
				"chalan_id" + " INTEGER,"	+ 
				"chalan_no" + " VARCHAR,"	+ 
				"chalan_date" + " DATE,"	+ 
				"received_date" + " DATE,"	+ 
				"status" + " INTEGER,"	+ 
				"isProccesed" + " INTEGER,"	+ 
				"isAck" + " INTEGER,"	+ 
				"updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" +
				")";
				db.execSQL(CREATE_CHALLAN);


		//.................................CHALLAN DETAILS...........................................
		String CREATE_TABLE_CHALLAN_DETAILS = "CREATE TABLE IF NOT EXISTS " + TABLE_CHALLAN_DETAILS + "("
				+ "_id" + " INTEGER PRIMARY KEY," + 
				"so_id" + " INTEGER,"	+ 
				"chalan_id" + " INTEGER,"	+ 
				"chalan_no" + " VARCHAR,"	+ 
				"product_id" + " INTEGER,"	+ 
				"quantity" + " DOUBLE,"	+ 
				"received_quantity" + " DOUBLE,"	+ 
				"unit" + " DOUBLE,"	+ 
				"batch_no" + " VARCHAR,"	+ 
				"expire_date" + " DATE,"	+ 
				"current_inventory_id" + " INTEGER,"	+ 
				"updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" +

				")";
				db.execSQL(CREATE_TABLE_CHALLAN_DETAILS);


				
				
		//.................................UNIT...........................................
		String CREATE_TABLE_UNIT = "CREATE TABLE IF NOT EXISTS " + TABLE_UNIT + "("
				+ "_id" + " INTEGER PRIMARY KEY," + 
				"so_id" + " INTEGER,"	+ 
				"unit_id" + " INTEGER,"	+ 
				"unit_name" + " VARCHAR,"	+ 
				"updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" +
				")";
				db.execSQL(CREATE_TABLE_UNIT);
				

				
		//.................................CLINIC...........................................
		String CREATE_TABLE_CLINIC = "CREATE TABLE IF NOT EXISTS " + TABLE_CLINIC + "("
				+ "_id" + " INTEGER PRIMARY KEY," + 
				"so_id" + " INTEGER,"	+ 
				"thana_id" + " INTEGER,"	+ 
				"market_id" + " VARCHAR,"	+ 
				"clinic_name" + " VARCHAR,"	+ 
				"address" + " VARCHAR,"	+ 
				"clinic_id" + " INTEGER,"	+ 
				"updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" +
				")";
				db.execSQL(CREATE_TABLE_CLINIC);
		
		//.................................PRODCUT'S TARGET...........................................
		String CREATE_PRODUCTS_TARGET = "CREATE TABLE IF NOT EXISTS " + TABLE_PRODUCTS_TARGET + "("
				+ "_id" + " INTEGER PRIMARY KEY," + 
				"so_id" + " INTEGER,"	+ 
				"target_q" + " DOUBLE,"	+ 
				"target_v" + " DOUBLE,"	+ 
				"achievement_q" + " DOUBLE,"	+ 
				"achievement_v" + " DOUBLE,"	+ 
				"updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" +
				")";
				db.execSQL(CREATE_PRODUCTS_TARGET);

	
				
		//.................................MONTHLY EFFECTIVE CALL...........................................
		String CREATE_MONTHLY_EFFECTIVE_CALL = "CREATE TABLE IF NOT EXISTS " + TABLE_MONTHLY_EFFECTIVE_CALL + "("
				+ "_id" + " INTEGER PRIMARY KEY," + 
				"so_id" + " INTEGER,"	+ 
				"pharma" + " DOUBLE,"	+ 
				"non_pharma" + " DOUBLE,"	+ 
				"total" + " DOUBLE,"	+ 
				"updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" +
				")";
				db.execSQL(CREATE_MONTHLY_EFFECTIVE_CALL);

				
		//.................................MONTHLY EFFECTIVE CALL...........................................
		String CREATE_MONTHLY_OUTLET_COVERAGE = "CREATE TABLE IF NOT EXISTS " + TABLE_MONTHLY_OUTLET_COVERAGE + "("
				+ "_id" + " INTEGER PRIMARY KEY," + 
				"so_id" + " INTEGER,"	+ 
				"phar_t" + " DOUBLE,"	+ 
				"phar_a" + " DOUBLE,"	+ 
				"non_phar_t" + " DOUBLE,"	+ 
				"non_phar_a" + " DOUBLE,"	+ 
				"ach_phar_t" + " DOUBLE,"	+ 
				"ach_phar_a" + " DOUBLE,"	+ 
				"ach_non_phar_t" + " DOUBLE,"	+ 
				"ach_non_phar_a" + " DOUBLE,"	+
				"updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" +
				")";
				db.execSQL(CREATE_MONTHLY_OUTLET_COVERAGE);
				
	
    //.................................GENERAL NOTICE...........................................
	String CREATE_GENERAL_NOTICE = "CREATE TABLE IF NOT EXISTS " + TABLE_GENERAL_NOTICE + "("
			+ "_id" + " INTEGER PRIMARY KEY," + 
			"so_id" + " INTEGER,"	+ 
			"id" + " INTEGER,"	+ 
			"name" + " VARCHAR,"	+ 
			"updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" +
			")";
			db.execSQL(CREATE_GENERAL_NOTICE);
				
    //.................................INSTRUMENT TYPE...........................................
	String CREATE_INSTRUMENT_TYPE = "CREATE TABLE IF NOT EXISTS " + TABLE_INSTRUMENT_TYPE + "("
			+ "_id" + " INTEGER PRIMARY KEY," + 
			"instrument_type_id" + " INTEGER,"	+ 
			"instrument_type_name" + " VARCHAR,"	+ 
			"updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" +
			")";
			db.execSQL(CREATE_INSTRUMENT_TYPE);
	
	   //.................................INSTRUMENT NO...........................................
	String CREATE_INSTRUMENT_NO = "CREATE TABLE IF NOT EXISTS " + TABLE_INSTRUMENT_NO + "("
			+ "_id" + " INTEGER PRIMARY KEY," + 
			"instrument_no_id" + " INTEGER,"	+  ////???????????
			"instrument_no_name" + " VARCHAR,"	+  ////???????????
			"memo_no" + " VARCHAR,"	+ 
			"memo_value" + " DOUBLE,"	+ 
			"isUsed" + " INTEGER,"	+ 
			"payment" + " DOUBLE,"	+ 
			"updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" +
			")";
			db.execSQL(CREATE_INSTRUMENT_NO);
	

	   //.................................SALES WEEK...........................................
	String CREATE_SALES_WEEKS = "CREATE TABLE IF NOT EXISTS " + TABLE_SALES_WEEKS + "("
			+ "_id" + " INTEGER PRIMARY KEY," + 
			"sales_week_id" + " INTEGER,"	+ 
			"sales_week_name" + " VARCHAR,"	+ 
			"updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" +
			")";
			db.execSQL(CREATE_SALES_WEEKS);
	

			
	   //.................................POST DEPOSIT...........................................
	String CREATE_POST_DEPOSIT = "CREATE TABLE IF NOT EXISTS " + TABLE_POST_DEPOSIT + "("
			+ "_id" + " INTEGER PRIMARY KEY," + 
			"post_deposit_id" + " INTEGER,"	+ 
			"instrument_type_id" + " INTEGER,"	+ 
			"instrument_date" + " DATE,"	+ 
			"instrument_no_id" + " INTEGER,"	+ 
			"deposit_slip_no" + " VARCHAR,"	+ 
			"deposit_slip_date" + " DATE,"	+ 
			"sales_week_id" + " INTEGER,"	+ 
			"deposit_amount" + " DOUBLE,"	+ 
			"bank_banch_id" + " INTEGER,"	+ 
			"so_id" + " INTEGER,"	+ 
			"memo_no" + " VARCHAR,"	+ 
			"isPushed" + " INTEGER,"	+ 
			"deposit_date" + " DATE,"	+ 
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
			"memo_no" + " VARCHAR,"	+ 
			"memo_date" + " DATETIME,"	+ 
			"memo_date_time" + " DATETIME,"	+ 
			"sales_person_id" + " INTEGER,"	+ 
			"sales_to" + " INTEGER,"	+ 
			"outlet_id" + " VARCHAR,"	+ 
			"market_id" + " VARCHAR,"	+ 
			"teritory_id" + " INTEGER,"	+ 
			"gross_value" + " DOUBLE,"	+ 
			"cash_received" + " DOUBLE,"	+ 
			"credit_amount" + " DOUBLE,"	+ 
			"is_active" + " INTEGER,"	+ 
			"Latitude" + " DOUBLE,"	+ 
			"Longitude" + " DOUBLE,"	+ 
			"isPushed" + " INTEGER,"	+ 
			"updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" +
			")";
			db.execSQL(CREATE_MEMOS);
	
	
	
	   //.................................MEMO DETAILS...........................................
	String CREATE_MEMO_DETAILS = "CREATE TABLE IF NOT EXISTS " + TABLE_MEMO_DETAILS + "("
			+ "_id" + " INTEGER PRIMARY KEY," + 
			"memo_no" + " INTEGER,"	+ 
			"current_inventory_id" + " INTEGER,"	+ 
			"product_id" + " INTEGER,"	+ 
			"product_type" + " INTEGER,"	+ 
			"quantity" + " DOUBLE,"	+ 
			"price" + " DOUBLE,"	+ 
			"bonus_id" + " INTEGER,"	+ 
			"memo_date" + " DATE,"	+ 
			"updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" +
			")";
			db.execSQL(CREATE_MEMO_DETAILS);
	
	   //.................................SO ...........................................
	String CREATE_SO = "CREATE TABLE IF NOT EXISTS " + TABLE_SO + "("
			+ "_id" + " INTEGER PRIMARY KEY," + 
			"soID" + " INTEGER,"	+ 
			"soName" + " VARCHAR,"	+ 
			"updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" +

			")";
			db.execSQL(CREATE_SO);
	
	
	   //.................................BANK BANCH ...........................................
	String CREATE_BANAK_BANCH = "CREATE TABLE IF NOT EXISTS " + TABLE_BANK_BANCH + "("
			+ "_id" + " INTEGER PRIMARY KEY," + 
			"soID" + " INTEGER,"	+ 
			"bank_banch_id" + " INTEGER,"	+ 
			"bank_banch_name" + " VARCHAR,"	+ 
			"updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" +

		")";
			db.execSQL(CREATE_BANAK_BANCH);

	   //.................................TERRITORY ...........................................
	String CREATE_TERRITORY = "CREATE TABLE IF NOT EXISTS " + TABLE_TERITORY + "("
			+ "_id" + " INTEGER PRIMARY KEY," + 
			"soID" + " INTEGER,"	+ 
			"territory_id" + " INTEGER,"	+ 
			"territory_name" + " VARCHAR,"	+ 
			"updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" +
		")";
			db.execSQL(CREATE_TERRITORY);
		

	   //.................................PRODCUT TYPE ...........................................
	String CREATE_PRODUCT_TYPE = "CREATE TABLE IF NOT EXISTS " + TABLE_PRODUCT_TYPE + "("
			+ "_id" + " INTEGER PRIMARY KEY," + 
			"so_id" + " INTEGER,"	+ 
			"product_type_id" + " INTEGER,"	+ 
			"product_type_name" + " VARCHAR,"	+ 
			"updated_at" + " DATETIME DEFAULT (DATETIME(CURRENT_TIMESTAMP, 'LOCALTIME'))" +
		")";
			db.execSQL(CREATE_PRODUCT_TYPE);
			
	
			
			
			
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

		// Create tables again
		onCreate(db);
	}

	/*public void dropTable(String tableName)
	{
		db1.execSQL("DROP TABLE IF EXISTS " + tableName);
	}*/

	public void deleteAllRow(String tableName)
	{
		SQLiteDatabase db1 = this.getReadableDatabase();
		db1.execSQL("DELETE FROM " + tableName);
		
		Log.e("DELETED:",tableName);
	}

	public void InsertTable(HashMap<String, String> data, String TableName) {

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

	}

	public Cursor SelectTable(String query) {



		ArrayList<HashMap<String, String>> Data= new  ArrayList<HashMap<String, String>>();


		SQLiteDatabase db = this.getReadableDatabase();


		Cursor c = db.rawQuery(query, null);
		
		if (c != null) {
			if (c.moveToFirst()) {
				do {

					HashMap<String, String> map= new HashMap<String, String>();
					
					for(int itertor=0;itertor<credit_collection_table_Columns.length;itertor++)
					{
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
		SQLiteDatabase db = this.getReadableDatabase();
		 db.execSQL(query);

	}


	
	public Cursor rawQuery(String query) {
		SQLiteDatabase db = this.getReadableDatabase();
		Cursor c = db.rawQuery(query, null);
//		db.close();
		return c;
	}

	
	
	public void update_table_with_id(String table_name,String table_id,String newID, String previousID)
	{		SQLiteDatabase db = this.getReadableDatabase();

		 String queryUpdateTable="UPDATE "+table_name+" SET "+table_id+"='"+ newID + "'  WHERE "+ table_id +"='"+previousID+"'";
		 db.execSQL(queryUpdateTable);
	     Log.e("queryUpdateTable : "+table_name, queryUpdateTable);
	}
	
	

	public void UpdateTable(HashMap<String,String> map,String tableName,String updateCullumn,String UpdateCullumnValue)
	{
		String Query="UPDATE "+tableName+" SET ";
		for (Entry<String, String> entry : map.entrySet()) {
			Query=Query+entry.getKey()+"= '"+entry.getValue()+"',";
		}
		Query=Query.substring(0,Query.length()-1)+" WHERE "+updateCullumn+"= "+UpdateCullumnValue;
		Log.e("Query", Query);
	    SQLiteDatabase db = this.getReadableDatabase();
	    db.execSQL(Query);

	}
	
	
	public void UpdateClaim(HashMap<String,String> map,String tableName,String updateCullumn,String UpdateCullumnValue)
	{
		String Query="UPDATE "+tableName+" SET ";
		for (Entry<String, String> entry : map.entrySet()) {
			Query=Query+entry.getKey()+"= '"+entry.getValue()+"',";
		}
		Query=Query.substring(0,Query.length()-1)+" WHERE "+updateCullumn+"= '"+UpdateCullumnValue+"'";
		Log.e("Query", Query);
	    SQLiteDatabase db = this.getReadableDatabase();
	    db.execSQL(Query);

	}


	public void delete_table_with_id(String table_name,String table_id, String previousID)
	{			SQLiteDatabase db = this.getReadableDatabase();

		 String queryDeleteTable="DELETE FROM "+table_name+"  WHERE "+ table_id +"='"+previousID+"'";
		 db.execSQL(queryDeleteTable);
	     Log.e("queryDelete : "+table_name, queryDeleteTable);
	}

	

public void dropTable(String table_name)
    {
	
	SQLiteDatabase db1 = this.getReadableDatabase();
	db1.execSQL("DELETE FROM " + table_name);	
	Log.e("DELETED:",table_name);
    }




	public String GetUpdatedDate(String tableName, String tableFieldId)
	{
		String getDate = "";
		SQLiteDatabase db = this.getReadableDatabase();

		Cursor c = db.rawQuery("SELECT * FROM "+tableName+" ORDER BY "+tableFieldId+" DESC limit 1", null);
		if (c != null) {
			if (c.moveToFirst()) {
				do {
					 
					getDate = c.getString(c.getColumnIndex("updated_at"));
				} while (c.moveToNext());
			}
		}
		return getDate;
	}

	
	
	public boolean checkDuplicate(String tableName, String culumnName, String culumnValue)
	{
		String getDate = "";
		SQLiteDatabase db = this.getReadableDatabase();

		Cursor c = db.rawQuery("SELECT * FROM "+tableName+" WHERE "+culumnName+"= '"+culumnValue+"'", null);
		 if(c.getCount()>0)
			 return true;
		 else
			 return false;
	}

	
	public ArrayList<HashMap<String, String>> AllDataFromTable(String table_name)
	{
		SQLiteDatabase db = this.getReadableDatabase();

      Cursor  cursor = db.rawQuery("select * from "+table_name,null);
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
                	
                	 if(table_name.equalsIgnoreCase("bank_banch"))
                	{
                    map.put("id", cursor.getString(2));
                    map.put("name", cursor.getString(3));
                	}
 
                	 if(table_name.equalsIgnoreCase("instrument_type"))
                	{
                    map.put("id", cursor.getString(1));
                    map.put("name", cursor.getString(2));
                	}
               	
                	 if(table_name.equalsIgnoreCase("instrument_no"))
                	{
                    map.put("id", cursor.getString(1));
                    map.put("name", cursor.getString(2));
                	}
                	 if(table_name.equalsIgnoreCase("sales_weeks"))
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
	
	
	
	

}