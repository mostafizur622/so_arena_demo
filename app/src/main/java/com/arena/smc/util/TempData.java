package com.arena.smc.util;

import android.bluetooth.BluetoothDevice;
import android.util.Log;

import com.arena.bonusPolicy.PolicyBonusProduct;
import com.arena.bonusPolicy.PolicyID;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.HashMap;

public class TempData {

    public static String SO_ID;
    public static String so_id;
    public static String MAC = "";

    public static final String MIN_ORDER_NUMBER = "push_memo_setting";
    public static String JsonResponse = "";
    public static ArrayList<HashMap<String, String>> tempData = new ArrayList<HashMap<String, String>>();
    public static String getSoId = "";

	/* public static String APP_VERSION="VERSION(1.7.1)";
	 public static String APP_VERSION_FOR_PUSH="1.7.1";|
	 public static String APP_VERSION="VERSION(1.7.2)";//
	 public static String APP_VERSION_FOR_PUSH="1.7.2";
	 public static String APP_VERSION="VERSION(1.7.3)";//
	 public static String APP_VERSION_FOR_PUSH="1.7.3";
     public static String APP_VERSION_FOR_PUSH="1.7.4";//*/

   /* public static String APP_VERSION = "VERSION(1.7.5)";// change on : 05/31/2021
    public static String APP_VERSION_FOR_PUSH = "1.7.5";*/

	// change on : 27/01/2022
	public static String APP_VERSION_FOR_PUSH="2.0.0";
	public static String NEW_DISCOUNT_POLICY="986";
	public static String NEW_DISCOUNT_POLICY2="985";
    public static String APP_VERSION="VERSION("+APP_VERSION_FOR_PUSH+")";
    public static String InstituteID = "";
    public static String TargetCustomer = "";
    public static String ProjectID = "";
    public static String PriceSlabID = "";
    public static String PriceCombinationID = "";

    public static ArrayList<HashMap<String, String>> INVOICE_DETAILS_FOR_ALL_PRODUCT = new ArrayList<HashMap<String, String>>();
    public static ArrayList<HashMap<String, String>> INVOICE_DETAILS = new ArrayList<HashMap<String, String>>();
    public static ArrayList<HashMap<String, String>> INVOICE_DETAILS_DRAFT_PRINT = new ArrayList<HashMap<String, String>>();
    public static String InvoiceTotal = "";
    public static String InvoicePayment = "";
    public static String Current_Date = "";
    public static String DATE = "date";
    public static String InvoiceGrand = "";
    public static String TempBonus = "";
    public static String TempBonusHoreca = "";

    public static String txtBonusPolicy = "";
    public static String TempExtraBonus = "";
    public static String TempGift = "";
    public static String SO_Stock_print = "";
    public static String OutletID = "";
    public static String OutletName = "";
    public static String SalesMemoNo = "";
    public static String MemoDate = "";
    public static String sessionID = "";
    public static String sessionName = "";
    public static String PrintBold = "";

    public static String MarketID = "";
    public static String TeritoryID = "";
    public static String CurrentInventoryID = "";
    public static String SelectedMemoID = "";
    public static String From_App = "";
    public static String MemoDateTime = "";
    public static String MemoSync = "0";
    public static String DayCloseMemoEditable = "";
    public static String gross_value = "";
    public static String for_memo_delete = "";

    public static String printThanku = "";
    public static String printboldthank = "";
    public static String printTotal = "";
    public static String printOthers = "";
    public static String centerbin = "";

    //public static Double cash_received = 0.0;

    public static ArrayList<String> chxSelected = new ArrayList<String>();
    public static ArrayList<HashMap<String, String>> VehicalList = new ArrayList<HashMap<String, String>>();
    public static ArrayList<HashMap<String, String>> ProductQuantity = new ArrayList<HashMap<String, String>>();
    public static ArrayList<HashMap<String, String>> SampleProductList = new ArrayList<HashMap<String, String>>();
    public static ArrayList<HashMap<String, String>> GiftProductList = new ArrayList<HashMap<String, String>>();
    public static ArrayList<HashMap<String, String>> TotalProductList = new ArrayList<HashMap<String, String>>();

    public static ArrayList<HashMap<String, String>> TotalBonusProductList = new ArrayList<HashMap<String, String>>();
    public static ArrayList<HashMap<String, String>> BonusProductQuantity = new ArrayList<HashMap<String, String>>();
    public static ArrayList<String> BonusChxSelected = new ArrayList<String>();

    public static ArrayList<HashMap<String, String>> SelectedProductList = new ArrayList<HashMap<String, String>>();

    public static ArrayList<HashMap<String, String>> VanStockPrint = new ArrayList<HashMap<String, String>>();
    public static ArrayList<HashMap<String, String>> ReportDailySalesReportPrint = new ArrayList<HashMap<String, String>>();
    public static ArrayList<HashMap<String, String>> AddVehicleStoctDetailsPrint = new ArrayList<HashMap<String, String>>();
    public static ArrayList<HashMap<String, String>> ReceiveProductPrint = new ArrayList<HashMap<String, String>>();

    public static String MemoTotalView = "";
    public static String tempThana = "";
    public static String tempMarket = "";
    public static String printTopContentProductReceive = "";
    public static String printBlankContent = "";
    public static String printTopContent = "";
    public static String printBottonText = "";
    public static String printTopText = "";
    public static String printName = "";
    public static String AllprintName = "";
    public static String AllprintValue = "";
    public static String Flag = "0";
    public static String selectedDevice = "0";
    public static BluetoothDevice oldDevice = null;
    public static String printBottomContent = "";

    public static String claimID = "";
    public static String ChallanNo = "";

    public static String SaleScreen = "";
    public static boolean policyClear = true;
    public static String DraftMemo = "";
    public static String editMemo = "";
    public static String isPushed = "";

    public static String LastUpdateData = "2025-05-19";
    public static String editMarketID = "";
    public static String editOutletID = "";
    public static String SESSIONID = "";
    public static String SESSION_SCREEN = "";
    public static String SalesUPricePosition = "";
    public static String SalesUPrice = "";
    public static String Test = "";

    public static String OpenBonusSave = "";
    public static String ProductBonusSave = "";
    public static String TotalSaleValue = "";

    public static ArrayList<HashMap<String, String>> RerurnProductDetails = new ArrayList<HashMap<String, String>>();
    public static String ReturnListChallanNO = "";
    public static ArrayList<HashMap<String, String>> MatarialConditions = new ArrayList<HashMap<String, String>>();
    public static HashMap<String, String> discountmap = new HashMap<String, String>();
    public static HashMap<String, String> discountmapview = new HashMap<String, String>();
    public static HashMap<String, String> discountoffer = new HashMap<String, String>();
    public static ArrayList<String> all_selected_polices = new ArrayList<>();
    public static HashMap<String, String> discountofferPolicyid = new HashMap<String, String>();
    public static HashMap<String, String> discounttype = new HashMap<String, String>();
    public static ArrayList<HashMap<String, String>> BPbonus_product = new ArrayList<HashMap<String, String>>();
    public static ArrayList<HashMap<String, String>> BPbonus_product_Edit = new ArrayList<HashMap<String, String>>();
    public static ArrayList<HashMap<String, String>> BPbonus_product_temp = new ArrayList<HashMap<String, String>>();
    public static ArrayList<HashMap<String, String>> BPbonus_product_t = new ArrayList<HashMap<String, String>>();
    public static ArrayList<HashMap<String, String>> GiftArrayList = new ArrayList<HashMap<String, String>>();
    public static ArrayList<HashMap<String, String>> BonusArrayList = new ArrayList<HashMap<String, String>>();
    public static ArrayList<HashMap<String, String>> BonusShowList = new ArrayList<HashMap<String, String>>();
    public static ArrayList<HashMap<String, String>> BonusShowHorecaList = new ArrayList<HashMap<String, String>>();
    public static ArrayList<HashMap<String, String>> BonusShowListExtra = new ArrayList<HashMap<String, String>>();


    public static HashMap<String, HashMap<String, HashMap<String, HashMap<String, String>>>> BPSelected_bonus = new HashMap<String, HashMap<String, HashMap<String, HashMap<String, String>>>>();
    public static HashMap<String, String> BPSelected_set = new HashMap<String, String>();
    public static HashMap<String, String> BPSelected_policy_type = new HashMap<String, String>();
    public static HashMap<String, String> BPSelected_option_id = new HashMap<String, String>();
    public static HashMap<String, String> PolicySetRelation = new HashMap<String, String>();
    public static HashMap<String, ArrayList<HashMap<String, String>>> BPBonusProductView = new HashMap<String, ArrayList<HashMap<String, String>>>();
    public static ArrayList<HashMap<String, String>> BPSelected_product = new ArrayList<HashMap<String, String>>();

    public static HashMap<String, HashMap<String, HashMap<String, HashMap<String, String>>>> OldBPSelected_bonus = new HashMap<String, HashMap<String, HashMap<String, HashMap<String, String>>>>();

    public static HashMap<String, String> OldBPSelected_set = new HashMap<String, String>();
    public static HashMap<String, String> OldBPSelected_policy_type = new HashMap<String, String>();
    public static HashMap<String, String> OldBPSelected_option_id = new HashMap<String, String>();

    public static String PrintOutlate;
    public static String PrintBody;
    public static String OutletCatagoryID = "";
    public static String SetRelation = "";

    public static ArrayList<PolicyBonusProduct> policyBonusProductArrList = new ArrayList<>();

    public static ArrayList<HashMap<String, String>> policyArrayList = new ArrayList<>();

    public static String SetSelection = "1";

    public static HashMap<String, String> priceMap = new HashMap<String, String>();
    public static ArrayList<String> open_bonus = new ArrayList<>();
    public static HashMap<String, String> price_idMap = new HashMap<String, String>();
    public static HashMap<String, String> discount10 = new HashMap<String, String>();
    public static HashMap<String, String> vatMap = new HashMap<String, String>();
    public static HashMap<String, String> combination_idMap = new HashMap<String, String>();

    public static String discount_info_flag = "0";
    public static String discount_data = "";
    public static int policy_type = 0;
    public static String policy_id = "";
    public static String disselection = "";
    public static String edit_data_remove = "0";
    public static String SPPolicyID = "794";

    public static String roundTwoDecimal(double d) {

        Log.e("Double:", String.valueOf(d));
        Log.e("Modulus:", String.valueOf(d % 1));

        if (d % 1 > 0.0) {
            DecimalFormat twoDForm = new DecimalFormat("#.##");

            Log.e("twoDForm:", twoDForm.format(d));
           /*
            String value = String.valueOf(twoDForm.format(d));
            String subValue = value.substring(value.indexOf('.'), value.length() - 1);
            Log.e("LENGTH:", subValue);
            if (subValue.length() > 1)
                return String.valueOf(twoDForm.format(d));
            else*/
            return String.valueOf(twoDForm.format(d));


        } else {

            return String.valueOf(d);
        }
    }

}
