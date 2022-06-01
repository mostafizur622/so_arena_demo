package com.arena.smc.adaper;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.SharedPreferences.Editor;
import android.database.Cursor;
import android.database.DatabaseUtils;
import android.preference.PreferenceManager;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.arena.bonusPolicy.ExclusionOutlet;
import com.arena.bonusPolicy.ExclusionProduct;
import com.arena.bonusPolicy.PolicyBonusProduct;
import com.arena.bonusPolicy.PolicyID;
import com.arena.bonusPolicy.PolicyProduct;
import com.arena.bonusPolicy.PolicyWiseSlab;
import com.arena.pricing.CombinationPrices;
import com.arena.pricing.CombinationProductDetails;
import com.arena.pricing.GSOPrice;
import com.arena.smc.Bonus_policy;
import com.arena.smc.sales.DatabaseHandler;
import com.arena.smc.sales.R;
import com.arena.smc.util.ParentActivity;
import com.arena.smc.util.TempData;
import com.google.gson.Gson;

import java.text.DateFormat;
import java.text.DecimalFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;

import static android.content.ContentValues.TAG;
import static com.arena.smc.util.TempData.BPBonusProductView;
import static com.arena.smc.util.TempData.BPSelected_bonus;
import static com.arena.smc.util.TempData.BPSelected_option_id;
import static com.arena.smc.util.TempData.BPSelected_policy_type;
import static com.arena.smc.util.TempData.BPSelected_product;
import static com.arena.smc.util.TempData.BPSelected_set;
import static com.arena.smc.util.TempData.BPbonus_product;
import static com.arena.smc.util.TempData.BPbonus_product_t;
import static com.arena.smc.util.TempData.BPbonus_product_temp;
import static com.arena.smc.util.TempData.BonusShowList;
import static com.arena.smc.util.TempData.OldBPSelected_bonus;
import static com.arena.smc.util.TempData.OldBPSelected_option_id;
import static com.arena.smc.util.TempData.OldBPSelected_policy_type;
import static com.arena.smc.util.TempData.OldBPSelected_set;
import static com.arena.smc.util.TempData.PolicySetRelation;
import static com.arena.smc.util.TempData.TempBonus;
import static com.arena.smc.util.TempData.combination_idMap;
import static com.arena.smc.util.TempData.discount_data;
import static com.arena.smc.util.TempData.discountmap;
import static com.arena.smc.util.TempData.discountmapview;
import static com.arena.smc.util.TempData.discountoffer;
import static com.arena.smc.util.TempData.discountofferPolicyid;
import static com.arena.smc.util.TempData.discounttype;
import static com.arena.smc.util.TempData.policyArrayList;
import static com.arena.smc.util.TempData.policyBonusProductArrList;
import static com.arena.smc.util.TempData.priceMap;
import static com.arena.smc.util.TempData.price_idMap;
import static com.arena.smc.util.TempData.vatMap;

public class SalesOrderDetailsAdaper1 extends BaseAdapter {

    public static Bonus_policy bonus_policylistener;
    //Declare Variables
    boolean memoeditable = true;
    Context context;
    String SO_ID;
    int bonusPolicy = 0;
    ArrayList<String> inPolicyProductlist = new ArrayList<>();
    int policy_offer = 1;

    ArrayList<HashMap<String, String>> itemListContent = new ArrayList<HashMap<String, String>>();
    //ArrayList<HashMap<String, String>> itemListData = new ArrayList<HashMap<String, String>>();
    //HomeProjectListAdapter featuredProjectsListAdapter;
    ArrayList<HashMap<String, String>> returnContent = new ArrayList<HashMap<String, String>>();
    ArrayList<HashMap<String, String>> Bonus = new ArrayList<HashMap<String, String>>();
    /*HashMap<String, String> priceMap = new HashMap<String, String>();
      HashMap<String, String> vatMap = new HashMap<String, String>();
      HashMap<String, String> price_idMap = new HashMap<String, String>();*/

    ArrayList<Double> num = new ArrayList<Double>();
    ArrayList<Double> distnum = new ArrayList<Double>();
    //HashMap<String, String> priceMap = new HashMap<String, String>();
    ArrayList<Double> waternum = new ArrayList<Double>();
    ArrayList<String> productList = new ArrayList<String>();
    ArrayList<String> root_product_id = new ArrayList<String>();
    ArrayList<String> policy_ids = new ArrayList<String>();
    String price = "";
    String TargetCustomer = "0";
    String InstietuteID = "";
    int T;
    int state = 0;
    HashMap<String, String> policy_map = new HashMap<String, String>();
    ArrayList<HashMap<String, String>> BonusItemList = new ArrayList<HashMap<String, String>>();
    TextView policy_tag, discount;

    TextView NameTv, TPrice, txtTotal, txtCredit, txtDueChanged, txtTotalVat, Tvat, discount_details, txtBonusPolicy, netpayable;
    EditText QuantityEd, etPayment, UPrice;
    ImageView ActionBtn;
    String product_name = "", Quantity = "", quantity = "", product_id = "", has_combination = "", general_price = "";
    String outlet_ID = "";
    String vatValue = "";
    String date, memodate;
    DatabaseHandler db;
    String vat;
    Double Total_Discount = 0.0;
    String Discounttext = "";
    TextView txtBonus;
    String vatvalue = "";
    double tableQty = 0.0;
    double minQty = 0.0;

    //-------------------pricing------------------------------------------------
    ArrayList<GSOPrice> pricesArrayList;
    ArrayList<String> sgidArrayList;
    ArrayList<CombinationPrices> combinationPricesArrayList;
    ArrayList<CombinationProductDetails> combinationProductDetailsArrayList;
    //-------------------bonus_policy------------------------------------------
    ArrayList<PolicyID> policyIdsArrayList;
    ArrayList<PolicyProduct> policyProductArrayList;
    ArrayList<PolicyWiseSlab> policyWiseSlabArrayList;
    ArrayList<ExclusionProduct> exclusionArrayList;
    ArrayList<ExclusionProduct> inclusionArrayList;
    ArrayList<PolicyBonusProduct> policyBonusProductArrayList;

    //16 Nov, 2021
    ArrayList<ExclusionOutlet> exclusionOutletArrayList;


    public SalesOrderDetailsAdaper1(Context context, ArrayList<HashMap<String, String>> arraylistContent, String _SO_ID, String outlet_ID) {
        this.context = context;
        this.outlet_ID = outlet_ID;
        itemListContent = arraylistContent;

        db = new DatabaseHandler(context);
        if (TempData.policyClear) {
            db.excQuery("delete from policy_product_Option_temp");
            TempData.policyClear = true;
        }

        SO_ID = _SO_ID;

        TargetCustomer = TempData.TargetCustomer;

        if (TempData.editMemo.equalsIgnoreCase("true")) {
            date = TempData.MemoDateTime;
        } else {
            date = getCurrentDate();
        }

        bonus_policylistener = state1 -> {
            Log.e("state123", state1 + "");
            state = state1;
            UpdatePrice1();
        };

        Log.e("Date:", String.valueOf(date));
        String pattern = "yyyy-MM-dd";
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat(pattern, Locale.getDefault());
        Date datevalue = null;
        try {

            datevalue = simpleDateFormat.parse(String.valueOf(date));

            simpleDateFormat.applyPattern(pattern);
            memodate = simpleDateFormat.format(datevalue);
            Log.e("MemoDate:", String.valueOf(memodate));
        } catch (ParseException e) {
            e.printStackTrace();
        }

        InstietuteID = TempData.InstituteID;
        Log.e("Target:" + TargetCustomer, "Institude: " + InstietuteID + "OUTLETC_CATEGORY_ID" + TempData.OutletCatagoryID);
        txtBonus = ((Activity) context).findViewById(R.id.txtBonus);
        txtTotal = ((Activity) context).findViewById(R.id.TotalTv);
        txtTotalVat = ((Activity) context).findViewById(R.id.TotalVatTv);
        txtCredit = ((Activity) context).findViewById(R.id.CreditTv);
        etPayment = ((Activity) context).findViewById(R.id.etPayment);
        txtDueChanged = ((Activity) context).findViewById(R.id.txtDueChanged);
        policy_tag = ((Activity) context).findViewById(R.id.policy_tag);
        discount = ((Activity) context).findViewById(R.id.discount);
        discount_details = ((Activity) context).findViewById(R.id.discount_details);
        txtBonusPolicy = ((Activity) context).findViewById(R.id.txtBonusPolicy);
        netpayable = ((Activity) context).findViewById(R.id.netpayable);

        Log.e("TargetUser:", TargetCustomer);

        UpdatePrice1();

    }

    public void UpdatePrice1() {

        sgidArrayList = db.SpecialGroup_ID_List(memodate, outlet_ID);

        String specialGroupIds = TextUtils.join(", ", sgidArrayList);// Convert Special group id arrayList to string

        Log.e("Special_group_id", String.valueOf(specialGroupIds));

        ArrayList<String> productIDList = new ArrayList<String>();

        ArrayList<String> quantity = new ArrayList<String>();

        for (int i = 0; i < itemListContent.size(); i++) {
            productIDList.add(itemListContent.get(i).get("product_id"));
            Log.e("IDDDDDDDDDDDDDDDDDD:", itemListContent.get(i).get("product_id"));
            savePreference(itemListContent.get(i).get("product_id"), itemListContent.get(i).get("quantity"));
            if (!productList.contains(itemListContent.get(i).get("product_id")))
                productList.add(itemListContent.get(i).get("product_id"));
        }

        String cartProductIDs = TextUtils.join(", ", productIDList);// Convert product id arrayList to string
        Log.e("Cart_product_id", String.valueOf(cartProductIDs));

        try {
            for (int i = 0; i < itemListContent.size(); i++) {

                pricesArrayList = GSOPriceList(itemListContent.get(i).get("product_id"), itemListContent.get(i).get("quantity"), specialGroupIds);

                Log.e("startLog", "start");

                Log.e("startLog", pricesArrayList.get(0).getSpecial_group_id());

                if (!pricesArrayList.get(0).getSpecial_group_id().equals("0")) {

                    Log.e("startLog", "specialLog");

                    priceMap.put(itemListContent.get(i).get("product_id"), pricesArrayList.get(0).getSpecial_price());
                    vatMap.put(itemListContent.get(i).get("product_id"), CheckVat(itemListContent.get(i).get("product_id")));
                    price_idMap.put(itemListContent.get(i).get("product_id"), pricesArrayList.get(0).getSlab_id());
                    TempData.PriceSlabID = pricesArrayList.get(0).getSlab_id();

                    combinationPricesArrayList = CombinationPriceList(
                            itemListContent.get(i).get("product_id"),
                            "6",
                            pricesArrayList.get(0).getSpecial_group_id(),
                            memodate,
                            pricesArrayList.get(0).getPriceSlabEffectiveDate());

                    Log.e("special_price:", pricesArrayList.get(0).getSpecial_price());

                    if (combinationPricesArrayList.size() > 0) {

                        for (int j = 0; j < combinationPricesArrayList.size(); j++) {
                            Double price = 0.0;
                            Double CartProductQtysum = 0.0;
                            Integer priceId = 0;
                            Double combinedQty = Double.valueOf(combinationPricesArrayList.get(j).getCombinedQty());
                            String combinationId = combinationPricesArrayList.get(j).get_id();

                            combinationProductDetailsArrayList = CombinationProductList(combinationPricesArrayList.get(j).get_id(), combinedQty,
                                    "6", pricesArrayList.get(0).getSpecial_group_id(), memodate);

                            Log.e("combinedQty__:", String.valueOf(combinedQty));

                            for (int k = 0; k < combinationProductDetailsArrayList.size(); k++) {
                                Integer product_id = Integer.valueOf(combinationProductDetailsArrayList.get(k).getProducct_id());
                                String quentity = getPreference(String.valueOf(product_id));
                                CartProductQtysum = CartProductQtysum + Double.valueOf(quentity);

                                if (product_id.equals(Integer.valueOf(itemListContent.get(i).get("product_id")))) {
                                    price = Double.valueOf(combinationProductDetailsArrayList.get(k).getSpecial_price());
                                    priceId = Integer.valueOf(combinationProductDetailsArrayList.get(k).getProduct_com_id());
                                    Log.e("combinedQty_price_:", String.valueOf(price));
                                }

                                Log.e("combinedQty_pid:", String.valueOf(product_id));
                                Log.e("combinedQty_qty:", quentity);
                                Log.e("combinedQty_cart:", String.valueOf(CartProductQtysum));
                                Log.e("combinedQty_price:", combinationProductDetailsArrayList.get(k).getSpecial_price());

                                if (CartProductQtysum >= combinedQty) {
                                    priceMap.put(itemListContent.get(i).get("product_id"), String.valueOf(price));
                                    vatMap.put(itemListContent.get(i).get("product_id"), CheckVat(itemListContent.get(i).get("product_id")));
                                    combination_idMap.put(itemListContent.get(i).get("product_id"), combinationId);
                                    price_idMap.put(itemListContent.get(i).get("product_id"), String.valueOf(priceId));
                                    TempData.PriceCombinationID = String.valueOf(priceId);

                                    //  break;
                                }
                            }
                        }
                    }

                } else if (!pricesArrayList.get(0).getOutlet_category_id().equals("0")) {
                    Log.e("startLog", "outletcategory");

                    priceMap.put(itemListContent.get(i).get("product_id"), pricesArrayList.get(0).getOutlet_category_price());
                    vatMap.put(itemListContent.get(i).get("product_id"), CheckVat(itemListContent.get(i).get("product_id")));
                    price_idMap.put(itemListContent.get(i).get("product_id"), pricesArrayList.get(0).getSlab_id());
                    TempData.PriceSlabID = pricesArrayList.get(0).getSlab_id();

                    Log.e("outlet_price:", pricesArrayList.get(0).getOutlet_category_price());
                    Log.e("OutletCatagoryID:", TempData.OutletCatagoryID);

                    combinationPricesArrayList = CombinationPriceList(
                            itemListContent.get(i).get("product_id"),
                            "4",
                            pricesArrayList.get(0).getOutlet_category_id(),
                            memodate,
                            pricesArrayList.get(0).getPriceSlabEffectiveDate());

                    if (combinationPricesArrayList.size() > 0) {
                        for (int j = 0; j < combinationPricesArrayList.size(); j++) {
                            Double price = 0.0;
                            Double CartProductQtysum = 0.0;
                            Integer priceId = 0;

                            Double combinedQty = Double.valueOf(combinationPricesArrayList.get(j).getCombinedQty());
                            combinationProductDetailsArrayList = CombinationProductList(combinationPricesArrayList.get(j).get_id(), combinedQty,
                                    "4", pricesArrayList.get(0).getOutlet_category_id(), memodate);

                            Log.e("combinedQty__:", String.valueOf(combinedQty));

                            for (int k = 0; k < combinationProductDetailsArrayList.size(); k++) {
                                Integer product_id = Integer.valueOf(combinationProductDetailsArrayList.get(k).getProducct_id());
                                String quentity = getPreference(String.valueOf(product_id));
                                CartProductQtysum = CartProductQtysum + Double.valueOf(quentity);

                                if (product_id.equals(Integer.valueOf(itemListContent.get(i).get("product_id")))) {
                                    price = Double.valueOf(combinationProductDetailsArrayList.get(k).getCategory_price());
                                    priceId = Integer.valueOf(combinationProductDetailsArrayList.get(k).getProduct_com_id());
                                }

                                Log.e("combinedQty_pid:", String.valueOf(product_id));
                                Log.e("combinedQty_qty:", quentity);
                                Log.e("combinedQty_price:", combinationProductDetailsArrayList.get(k).getCategory_price());

                                if (CartProductQtysum >= combinedQty) {
                                    priceMap.put(itemListContent.get(i).get("product_id"), String.valueOf(price));
                                    vatMap.put(itemListContent.get(i).get("product_id"), CheckVat(itemListContent.get(i).get("product_id")));
                                    combination_idMap.put(itemListContent.get(i).get("product_id"), combinationPricesArrayList.get(j).get_id());
                                    price_idMap.put(itemListContent.get(i).get("product_id"), String.valueOf(priceId));
                                    TempData.PriceCombinationID = String.valueOf(priceId);
                                    // break;
                                }
                            }
                        }
                    }
                } else {
                    Log.e("startLog", "general");
                    priceMap.put(itemListContent.get(i).get("product_id"), pricesArrayList.get(0).getPrice());
                    Log.e("tradePrice", pricesArrayList.get(0).getPrice());
                    vatMap.put(itemListContent.get(i).get("product_id"), CheckVat(itemListContent.get(i).get("product_id")));
                    price_idMap.put(itemListContent.get(i).get("product_id"), pricesArrayList.get(0).getSlab_id());
                    TempData.PriceSlabID = pricesArrayList.get(0).getSlab_id();

                    combinationPricesArrayList = CombinationPriceList(
                            itemListContent.get(i).get("product_id"),
                            "1",
                            "0",
                            memodate,
                            pricesArrayList.get(0).getPriceSlabEffectiveDate());

                    Log.e("combinedQty_Cartpid:", itemListContent.get(i).get("product_id"));

                    if (combinationPricesArrayList.size() > 0) {

                        for (int j = 0; j < combinationPricesArrayList.size(); j++) {
                            Double price = 0.0;
                            Double CartProductQtysum = 0.0;
                            Integer priceId = 0;
                            Double combinedQty = Double.valueOf(combinationPricesArrayList.get(j).getCombinedQty());
                            combinationProductDetailsArrayList = CombinationProductList(combinationPricesArrayList.get(j).get_id(), combinedQty, "1", "0", memodate);

                            Log.e("combinedQty__:", String.valueOf(combinedQty));

                            for (int k = 0; k < combinationProductDetailsArrayList.size(); k++) {
                                Integer product_id = Integer.valueOf(combinationProductDetailsArrayList.get(k).getProducct_id());
                                String quentity = getPreference(String.valueOf(product_id));
                                CartProductQtysum = CartProductQtysum + Double.valueOf(quentity);

                                if (product_id.equals(Integer.valueOf(itemListContent.get(i).get("product_id")))) {
                                    price = Double.valueOf(combinationProductDetailsArrayList.get(k).getPrice());
                                    priceId = Integer.valueOf(combinationProductDetailsArrayList.get(k).getProduct_com_id());
                                }

                                Log.e("combinedQty_pid:", String.valueOf(product_id));
                                Log.e("combinedQty_qty:", quentity);
                                Log.e("combinedQty_price:", combinationProductDetailsArrayList.get(k).getPrice());

                                if (CartProductQtysum >= combinedQty) { // If total cart product greater/equal than combined quantity
                                    priceMap.put(itemListContent.get(i).get("product_id"), String.valueOf(price));
                                    Log.e("combined_price", String.valueOf(price));
                                    Log.e("sum", String.valueOf(CartProductQtysum));
                                    Log.e("combinedqty", String.valueOf(combinedQty) + CartProductQtysum);
                                    vatMap.put(itemListContent.get(i).get("product_id"), CheckVat(itemListContent.get(i).get("product_id")));

                                    combination_idMap.put(itemListContent.get(i).get("product_id"), combinationPricesArrayList.get(j).get_id());
                                    price_idMap.put(itemListContent.get(i).get("product_id"), String.valueOf(priceId));
                                    TempData.PriceCombinationID = String.valueOf(priceId);

                                    // break;
                                }
                            }
                        }
                    }

                    Log.e("flat_price:", pricesArrayList.get(0).getPrice());
                }

                Log.e("startLog", "end");

            }
        } catch (Exception e) {
            Log.e("startLog", e.getMessage());
            e.printStackTrace();
        }


        discountmap.clear();
        discountmapview.clear();
        discounttype.clear();
        discountoffer.clear();
        discountofferPolicyid.clear();

        Total_Discount = 0.0;
        Discounttext = "";
        txtBonusPolicy.setText("");
        discount_details.setText(Discounttext);
        root_product_id.clear();
        savePreference("tqty", "0");
        discount.setText("0.0");
        policy_ids.clear();

        double sum = 0.0;
        double sumvat = 0.0;

        try {

            for (int i = 0; i < itemListContent.size(); i++) {
                HashMap<String, String> map = itemListContent.get(i);
                Log.e("Tgeneral price list", priceMap.get(productIDList.get(i)) + "loth");
                Log.e("", "XXXXXXXXXXXXXXXXXXXXXXXXX  quantity " + map.get("quantity"));
                sum = sum + (Double.parseDouble(priceMap.get(productIDList.get(i))) * Double.parseDouble(map.get("quantity")));

                String vatget = vatMap.get(productIDList.get(i));
                Log.e("vatsvalue", vatget);

                Double val = calculateVat(priceMap.get(productIDList.get(i)), vatget, map.get("quantity"), map.get("product_id"));
                vatvalue = String.valueOf(val);
                Log.e("vatssvaluess", vat);

                //Log.e("vatval",vatvalue);
                sumvat = sumvat + Double.parseDouble(vatvalue);
            }

            Log.e("sumvat", String.valueOf(sumvat));
            Log.e("sumv", String.valueOf(sum));

        } catch (Exception e) {
            e.printStackTrace();
        }

        BonusPolicy(specialGroupIds, cartProductIDs, sum);

        sum = 0.0;
        sumvat = 0.0;

        try {

            for (int i = 0; i < itemListContent.size(); i++) {
                HashMap<String, String> map = itemListContent.get(i);
                Log.e("Tgeneral price list", priceMap.get(productIDList.get(i)) + "loth");
                Log.e("", "XXXXXXXXXXXXXXXXXXXXXXXXX  quantity " + map.get("quantity"));
                sum = sum + (Double.parseDouble(priceMap.get(productIDList.get(i))) * Double.parseDouble(map.get("quantity")));

                String vatget = vatMap.get(productIDList.get(i));
                Log.e("vatsvalue", vatget);

                Double val = calculateVat(priceMap.get(productIDList.get(i)), vatget, map.get("quantity"), map.get("product_id"));
                vatvalue = String.valueOf(val);
                Log.e("vatssvaluess", vat);

                //Log.e("vatval",vatvalue);
                sumvat = sumvat + Double.parseDouble(vatvalue);
            }

            Log.e("sumvat", String.valueOf(sumvat));
            Log.e("sumv", String.valueOf(sum));

        } catch (Exception e) {
            e.printStackTrace();
        }

        for (int i = 0; i < itemListContent.size(); i++) {

            if (getPreference("up" + itemListContent.get(i).get("product_id")).equalsIgnoreCase("0")) {
                itemListContent.get(i).put("general_price", priceMap.get(productIDList.get(i)));
                Log.e("pricevalue", "vvv value=  " + priceMap.get(productIDList.get(i)));
            } else if (getPreference("up" + itemListContent.get(i).get("product_id")).equalsIgnoreCase("")) {
                itemListContent.get(i).put("general_price", priceMap.get(productIDList.get(i)));
                Log.e("pricevalue", "vvv value=  " + priceMap.get(productIDList.get(i)));
            } else {
                itemListContent.get(i).put("general_price", getPreference("up" + itemListContent.get(i).get("product_id")));
                Log.e("price", "++++++++++ general_price  " + getPreference("up" + itemListContent.get(i).get("product_id")));
                Log.e("pricevalue", "i value=  " + i);
            }

            itemListContent.get(i).put("vat", vatMap.get(productIDList.get(i)));

        }

        try {

            txtTotal.setText(String.valueOf(((ParentActivity) context).roundTwoDecimals(Double.parseDouble("" + sum))));

            if (!TextUtils.isEmpty(discount.getText().toString().trim())) {
                sum = sum - Double.parseDouble(discount.getText().toString().trim());
            }

            netpayable.setText(String.valueOf(((ParentActivity) context).roundTwoDecimals(Double.parseDouble("" + sum))));//;//String.valueOf(((ParentActivity) context).roundTwoDecimals(Double.parseDouble(""+sum))));
            txtTotalVat.setText(String.valueOf(((ParentActivity) context).roundTwoDecimals(Double.parseDouble("" + sumvat))));

            if (TempData.InstituteID.equalsIgnoreCase("0") || TempData.InstituteID.equalsIgnoreCase(""))
                etPayment.setText(netpayable.getText().toString());

            double paymentAmunt = 0.0;
            double totalAmount = 0.0;

            totalAmount = Double.parseDouble(netpayable.getText().toString());

            paymentAmunt = Double.parseDouble(etPayment.getText().toString());
            if (paymentAmunt > totalAmount) {
                txtDueChanged.setText("Change:");

                txtCredit.setText(String.valueOf(paymentAmunt - totalAmount));

            } else {
                txtDueChanged.setText("Due:");
                txtCredit.setText(String.valueOf(totalAmount - paymentAmunt));
            }
        } catch (NumberFormatException e) {
            e.printStackTrace();
        } catch (Exception e) {
            e.printStackTrace();
        }

        //Bonus Policy --------------------------------------------------------------------------------------------------

        //BonusCalculation(itemListContent);
        notifyDataSetChanged();
    }

    @SuppressLint("SetTextI18n")
    public void BonusPolicy(String specialGroupIds, String cartProductIDs, Double memoTotal) {

        OldBPSelected_bonus.clear();
        OldBPSelected_set.clear();
        OldBPSelected_policy_type.clear();

        OldBPSelected_option_id.clear();


        OldBPSelected_bonus.putAll(BPSelected_bonus);
        OldBPSelected_set.putAll(BPSelected_set);
        OldBPSelected_policy_type.putAll(BPSelected_policy_type);
        OldBPSelected_option_id.putAll(BPSelected_option_id);

        Log.e("Selected_bonus_old", new Gson().toJson(OldBPSelected_bonus));
        Log.e("Selected_bonus", new Gson().toJson(BPSelected_bonus));

        BPSelected_bonus.clear();
        BPSelected_product.clear();
        BPSelected_set.clear();
        BPSelected_policy_type.clear();
        BPSelected_option_id.clear();
        policyArrayList.clear();
        PolicySetRelation.clear();

        ArrayList<PolicyID> policyIdsArrList = new ArrayList<>();
        ArrayList<String> policyIds = new ArrayList<String>();

        Log.e("Selected_bonus_old", new Gson().toJson(OldBPSelected_bonus));
        Double CartProductQtysum = 0.0;

        policyIdsArrayList = db.getPolicy_ID_List(specialGroupIds, cartProductIDs, memodate, outlet_ID); // getting policy ids list
        policyIdsArrList = policyIdsArrayList;

        if (policyIdsArrayList.size() == 0)
            return;
        for (int i = 0; i < policyIdsArrayList.size(); i++) {
            policyIds.add(policyIdsArrayList.get(i).getPolicy_id());
        }

        String policyIdsString = TextUtils.join(", ", policyIds);// Convert policy ids arrayList to string
        Log.e("policy_id_string", String.valueOf(policyIdsString));
        policyProductArrayList = getPolicy_Product_List(policyIdsString);
        if (policyProductArrayList.size() == 0)
            return;

        //-------- making policy wise product list start------------------
        String policyId = policyProductArrayList.get(0).getPolicy_id();
        StringBuilder policyProductId = new StringBuilder();
        policyProductId.append(policyProductArrayList.get(0).getRoot_product_id());
        HashMap<String, String> policyProductMap = new HashMap<>();

        for (int p = 1; p < policyProductArrayList.size(); p++) {
            if (!policyId.equals(policyProductArrayList.get(p).getPolicy_id())) {
                policyProductMap.put(policyId, String.valueOf(policyProductId));
                policyId = policyProductArrayList.get(p).getPolicy_id();
                policyProductId.setLength(0);
                policyProductId.append(policyProductArrayList.get(p).getRoot_product_id());

            } else {
                policyProductId.append(",").append(policyProductArrayList.get(p).getRoot_product_id());
            }
        }
        policyProductMap.put(policyId, String.valueOf(policyProductId));
        Log.i(TAG, "policyProductArrayList: " + new Gson().toJson(policyProductMap));

        //-------- making policy wise product list--- end------------------------------------------------------------------------------

        for (int i = 0; i < policyIdsArrayList.size(); i++) {
            String policyProductsId = policyProductMap.get(policyIdsArrayList.get(i).getPolicy_id());
            if (policyProductsId == null) {
                continue;
            }
            Log.e("policyProductsId", policyProductsId);

            String[] policyProductsIdArray = policyProductsId.split(",");
            Log.i(TAG, "policyProductsIdArray: " + new Gson().toJson(policyProductsIdArray));
            CartProductQtysum = 0.0;
            for (int ar = 0; ar < policyProductsIdArray.length; ar++) {
                Integer product_id = Integer.valueOf(policyProductsIdArray[ar]);
                String quentity = getPreference(String.valueOf(product_id));
                Log.e("quentiry_product_id", quentity + "---" + product_id);
                CartProductQtysum += ParseDouble(quentity);
            }

            Log.e("product_id_quentity", String.valueOf(CartProductQtysum));

            policyWiseSlabArrayList = getPolicy_Wise_Slab_List(policyIdsArrayList.get(i).getPolicy_id(), String.valueOf(CartProductQtysum));
            Log.i(TAG, "policyWiseSlabArrayList: " + new Gson().toJson(policyWiseSlabArrayList));

              /*
                  Po ==policy slab
             */
            if (policyWiseSlabArrayList.size() == 0)
                continue;

            int effective_options_slab_index = 99999;//

            for (int po = 0; po < policyWiseSlabArrayList.size(); po++) {
                String minMemoVal = policyWiseSlabArrayList.get(po).getMin_memo_val();
                Log.e("minMemoVal", String.valueOf(minMemoVal));
                Log.e("minMemoVal_", String.valueOf(memoTotal));

                if (!minMemoVal.equals("null") && !minMemoVal.equals("0") && Double.valueOf(minMemoVal) > memoTotal) {
                    Log.e("minMemoVal__", String.valueOf(memoTotal));
                    continue;
                }


                //-------------------------------------------------------------------------------------------
                exclusionArrayList = getExclusion_Product_List(policyWiseSlabArrayList.get(po).getOption_id());
                int is_excluded = 0;
                Log.i(TAG, "exclusionArrayList: " + new Gson().toJson(exclusionArrayList));
                if (exclusionArrayList.size() > 0) {
                    for (int exc = 0; exc < exclusionArrayList.size(); exc++) {
                        int exProductId = Integer.parseInt(exclusionArrayList.get(exc).getProduct_id());
                        String cartProductId = getPreference(String.valueOf(exProductId));
                        Log.e("cartProductId", cartProductId);

                        String cartProductQty = getPreference(String.valueOf(exProductId));

                        try {
                            String exMinQty = exclusionArrayList.get(exc).getMin_qty();

                            if (!exMinQty.equals("null") && !exMinQty.equals("0.0") && !exMinQty.equals("0")) {
                                if (Double.parseDouble(cartProductQty) >= Double.parseDouble(exMinQty)) {
                                    is_excluded = 1;
                                    break;
                                }
                            } else {
                                if (!cartProductId.equals("0.0")) {
                                    is_excluded = 1;
                                    break;
                                }
                            }
                        } catch (NumberFormatException e) {
                            e.printStackTrace();
                        }
                    }
                }

                if (is_excluded == 1) {
                    continue;
                }

                inclusionArrayList = getInclusion_Product_List(policyWiseSlabArrayList.get(po).getOption_id());
                int is_included = 1;
                Log.i(TAG, "inclusionArrayList: " + new Gson().toJson(inclusionArrayList));
                if (inclusionArrayList.size() > 0) {
                    for (int in = 0; in < inclusionArrayList.size(); in++) {

                        int exProductId = Integer.parseInt(inclusionArrayList.get(in).getProduct_id());

                        String cartProductId = getPreference(String.valueOf(exProductId));

                        Log.e("cartProductId", cartProductId);

                        String cartProductQty = getPreference(String.valueOf(exProductId));

                        String exMinQty = inclusionArrayList.get(in).getMin_qty();

                        if (!exMinQty.equals("null") && !exMinQty.equals("0.0") && !exMinQty.equals("0")) {
                            if (Double.parseDouble(cartProductQty) < Double.parseDouble(exMinQty)) {
                                is_included = 0;
                                break;
                            }
                        } else {
                            if (cartProductId.equals("0.0")) {
                                is_included = 0;
                                break;
                            }
                        }
                    }
                }

                if (is_included == 0) {
                    continue;
                }
                effective_options_slab_index = po;
                break;
            }

            if (effective_options_slab_index == 99999) {
                continue;
            }
            Log.e("policy_id_main_loop", policyIdsArrayList.get(i).getPolicy_name());
            Log.e("effectiv_option", String.valueOf(effective_options_slab_index));
            Log.i(TAG, "effectie_price_slab: " + new Gson().toJson(policyWiseSlabArrayList.get(effective_options_slab_index)));

            int policy_type = Integer.parseInt(policyWiseSlabArrayList.get(effective_options_slab_index).getPolicy_type());
            TempData.policy_type = policy_type;
            Log.e("Policy_type", String.valueOf(policy_type));

            if (
                    OldBPSelected_option_id.get(policyIdsArrayList.get(i).getPolicy_id()) != null
                            && !OldBPSelected_option_id.get(policyIdsArrayList.get(i).getPolicy_id()).equals(policyWiseSlabArrayList.get(effective_options_slab_index).getOption_id())
            ) {

                Log.e("Selected_option_id", OldBPSelected_option_id.get(policyIdsArrayList.get(i).getPolicy_id()) + "----" + policyWiseSlabArrayList.get(effective_options_slab_index).getOption_id());
                OldBPSelected_bonus.remove(policyIdsArrayList.get(i).getPolicy_id());
                OldBPSelected_set.remove(policyIdsArrayList.get(i).getPolicy_id());
                OldBPSelected_policy_type.remove(policyIdsArrayList.get(i).getPolicy_id());
            }

            BPSelected_option_id.put(policyIdsArrayList.get(i).getPolicy_id(), policyWiseSlabArrayList.get(effective_options_slab_index).getOption_id());

            //POLICYTYPE 0 =  Only discount
            //POLICYTYPE 1 =  Only Bonus
            //POLICYTYPE 2 =  Bonus & discount
            //POLICYTYPE 3 =  Bonus / discount

            if (policy_type == 0 || policy_type == 2) {

                for (int ar = 0; ar < policyProductsIdArray.length; ar++) {

                    Integer product_id = Integer.valueOf(policyProductsIdArray[ar]);

                    setOnlydiscount(policyWiseSlabArrayList.get(effective_options_slab_index).getOption_id(),
                            policyWiseSlabArrayList.get(effective_options_slab_index).getDiscount_type(),
                            policyWiseSlabArrayList.get(effective_options_slab_index).getDiscount_amt(),
                            String.valueOf(product_id),
                            policyWiseSlabArrayList.get(effective_options_slab_index).getPolicy_id(),
                            "0",
                            policyWiseSlabArrayList.get(effective_options_slab_index).getPolicy_type()
                    );
                }
            }

            if (policy_type == 1 || policy_type == 2) {
                Quantity = String.valueOf(CartProductQtysum);

                if (policyWiseSlabArrayList.get(effective_options_slab_index).getFormula().equals("")) {
                    onlyBonus(
                            policyWiseSlabArrayList.get(effective_options_slab_index).getPolicy_type(),
                            policyWiseSlabArrayList.get(effective_options_slab_index).getOption_id(),
                            policyWiseSlabArrayList.get(effective_options_slab_index).getPolicy_id(),
                            policyIdsArrayList.get(i).getPolicy_name(),
                            policyWiseSlabArrayList.get(effective_options_slab_index).getMin_qty());


                }// end  if is  formula is null or empty

                else {

                    ArrayList<HashMap<String, String>> formulaArrayMap = parseFormula(
                            policyWiseSlabArrayList.get(effective_options_slab_index).getFormula(),
                            policyWiseSlabArrayList.get(effective_options_slab_index).getPolicy_id()); // Parse mula
                    formulaBonus(
                            policyWiseSlabArrayList.get(effective_options_slab_index).getPolicy_type(),
                            policyWiseSlabArrayList.get(effective_options_slab_index).getOption_id(),
                            policyWiseSlabArrayList.get(effective_options_slab_index).getPolicy_id(),
                            policyIdsArrayList.get(i).getPolicy_name(),
                            policyWiseSlabArrayList.get(effective_options_slab_index).getMin_qty(),
                            formulaArrayMap
                    );
                    // else  formula found ----

                }
            }

            if (policy_type == 3) {
                Quantity = String.valueOf(CartProductQtysum);
                String selected_policy_type = "1";
                if (OldBPSelected_policy_type.get(policyWiseSlabArrayList.get(effective_options_slab_index).getPolicy_id()) != null) {
                    selected_policy_type = OldBPSelected_policy_type.get(policyWiseSlabArrayList.get(effective_options_slab_index).getPolicy_id());
                }
                BPSelected_policy_type.put(policyWiseSlabArrayList.get(effective_options_slab_index).getPolicy_id(), selected_policy_type);
                HashMap<String, String> policyMap = new HashMap<>();
                policyMap.put("policy_type", policyWiseSlabArrayList.get(effective_options_slab_index).getPolicy_type());
                policyMap.put("option_id", policyWiseSlabArrayList.get(effective_options_slab_index).getOption_id());
                policyMap.put("policy_id", policyWiseSlabArrayList.get(effective_options_slab_index).getPolicy_id());
                policyMap.put("policy_name", policyIdsArrayList.get(i).getPolicy_name());
                policyMap.put("formula", policyWiseSlabArrayList.get(effective_options_slab_index).getFormula());
                policyMap.put("min_qty", policyWiseSlabArrayList.get(effective_options_slab_index).getMin_qty());
                policyMap.put("combinedQty", Quantity);
                policyMap.put("setSelection", "1");
                policyMap.put("disSelection", selected_policy_type);

                policyArrayList.add(policyMap);
                Log.e("PolicyArrayList_3", new Gson().toJson(policyArrayList));
                if (selected_policy_type.equals("1")) {
                    for (int ar = 0; ar < policyProductsIdArray.length; ar++) {
                        Integer product_id = Integer.valueOf(policyProductsIdArray[ar]);
                        setOnlydiscount(policyWiseSlabArrayList.get(effective_options_slab_index).getOption_id(),
                                policyWiseSlabArrayList.get(effective_options_slab_index).getDiscount_type(),
                                policyWiseSlabArrayList.get(effective_options_slab_index).getDiscount_amt(),
                                String.valueOf(product_id),
                                policyWiseSlabArrayList.get(effective_options_slab_index).getPolicy_id(),
                                "0",
                                policyWiseSlabArrayList.get(effective_options_slab_index).getPolicy_type()
                        );
                    }
                } else {
                    if (policyWiseSlabArrayList.get(effective_options_slab_index).getFormula().equals("")) {
                        onlyBonus(
                                policyWiseSlabArrayList.get(effective_options_slab_index).getPolicy_type(),
                                policyWiseSlabArrayList.get(effective_options_slab_index).getOption_id(),
                                policyWiseSlabArrayList.get(effective_options_slab_index).getPolicy_id(),
                                policyIdsArrayList.get(i).getPolicy_name(),
                                policyWiseSlabArrayList.get(effective_options_slab_index).getMin_qty());


                    }// end  if is  formula is null or empty

                    else {

                        ArrayList<HashMap<String, String>> formulaArrayMap = parseFormula(
                                policyWiseSlabArrayList.get(effective_options_slab_index).getFormula(),
                                policyWiseSlabArrayList.get(effective_options_slab_index).getPolicy_id()
                        ); // Parse mula
                        formulaBonus(
                                policyWiseSlabArrayList.get(effective_options_slab_index).getPolicy_type(),
                                policyWiseSlabArrayList.get(effective_options_slab_index).getOption_id(),
                                policyWiseSlabArrayList.get(effective_options_slab_index).getPolicy_id(),
                                policyIdsArrayList.get(i).getPolicy_name(),
                                policyWiseSlabArrayList.get(effective_options_slab_index).getMin_qty(),
                                formulaArrayMap
                        );
                        // else  formula found ----

                    }
                }

            }

            for (int ar = 0; ar < policyProductsIdArray.length; ar++) {
                if (discountmapview.get(policyProductsIdArray[ar]) != null) {
                    Double discount = Double.parseDouble(discountmapview.get(policyProductsIdArray[ar])) * Double.parseDouble(getPreference(policyProductsIdArray[ar]));
                    Log.e("discount=", discount + " " + discountmapview.get(policyProductsIdArray[ar]) + " " + Double.parseDouble(getPreference(policyProductsIdArray[ar])));
                    if (Double.parseDouble(roundTwoDecimal(discount)) > 0.0) {
                        Discounttext = Discounttext + getDiscountText(policyProductsIdArray[ar], roundTwoDecimal(discount));
                        discount_data = Discounttext;
                        Log.i(TAG, "discount_data_: " + new Gson().toJson(discount_data));
                    }
                    Total_Discount = Total_Discount + discount;
                }
            }

            if (Total_Discount > 0.0) {
                discount.setText(roundTwoDecimal(Total_Discount) + "");
                discount.setVisibility(View.VISIBLE);
                discount_details.setText(discount_data.substring(0, Discounttext.length() - 1));
            } else
                discount.setVisibility(View.GONE);
            discountmapview.clear();
        }
        Log.i(TAG, "edit_data_remove: " + new Gson().toJson(TempData.edit_data_remove));
        Log.e("BonusSelectedProduct", new Gson().toJson(BPSelected_product));

        setBPProductBonus();

    }

    double ParseDouble(String strNumber) {
        if (strNumber != null && strNumber.length() > 0) {
            try {
                return Double.parseDouble(strNumber);
            } catch (Exception e) {
                return -1;   // or some value to mark this field is wrong. or make a function validates field first ...
            }
        } else return 0;
    }

    public void onlyBonus(String policyType, String optionId, String policyId, String policyName, String minQty) {
        policyBonusProductArrayList = db.getBonusProductList(optionId, "");
        policyBonusProductArrList = policyBonusProductArrayList;
        Log.i(TAG, "policyBonusProductArrayList: " + new Gson().toJson(policyBonusProductArrayList));

        if (policyBonusProductArrayList.size() >= 2) {
            HashMap<String, String> policyMap = new HashMap<String, String>();
            policyMap.put("policy_type", policyType);
            policyMap.put("option_id", optionId);
            policyMap.put("policy_id", policyId);
            policyMap.put("policy_name", policyName);
            if (!policyType.equals("3")) {
                policyArrayList.add(policyMap);
            }
        }

        double provide_qty = 0.0;

        ArrayList<HashMap<String, String>> bonus_list_view = new ArrayList<HashMap<String, String>>();

        HashMap<String, HashMap<String, HashMap<String, String>>> set_map = new HashMap<>();
        HashMap<String, HashMap<String, String>> product_map = new HashMap<>();
        String set = "1";
        for (int vs = 0; vs < policyBonusProductArrayList.size(); vs++) {

            String bonus_qty = policyBonusProductArrayList.get(vs).getBonus_qty();

            String bonus_product_id = policyBonusProductArrayList.get(vs).getBonus_product_id();

            bonus_qty = String.valueOf(((Double.parseDouble(bonus_qty) * Double.parseDouble(Quantity)) / Double.parseDouble(minQty))); // Bonus Policy Change nasir vai for Joya 8 s belt


            bonus_qty = String.valueOf(Math.floor(Float.parseFloat(bonus_qty)));

            String mesurement_unit_id = policyBonusProductArrayList.get(vs).getUnit_id();
            Log.e("bonus_qty_ob", bonus_qty + " " + mesurement_unit_id);

            double stockQty = 0;
            if (bonus_product_id.equalsIgnoreCase("null")) {
                Toast.makeText(context, "Bonus Product Id is Null", Toast.LENGTH_LONG).show();
                continue;
            }

            Double bonus_value = 0.00;
            String selected = "false";


            String stockQtyquey = "SELECT SUM(quantity) as quantity FROM  van_stocks WHERE product_id='" + bonus_product_id + "'";
            Log.e("STOCK_QUERY:", stockQtyquey);

            Cursor cursor1 = db.rawQuery(stockQtyquey, "Bonus_product_Policy7");

            if (cursor1 != null) {
                if (cursor1.moveToFirst()) {

                    stockQty = cursor1.getDouble(0) - Double.parseDouble(getPreference(bonus_product_id));

                    double bonusqty = Double.parseDouble(ConvertToDispencer(bonus_product_id, bonus_qty, mesurement_unit_id));

                    Log.e("bonusqty__check", String.valueOf(bonusqty));

                    if (TempData.editMemo.equalsIgnoreCase("true")) {
                        //stockQty = stockQty + Double.parseDouble(ConvertToDispencer(bonus_product_id, getmemoqtywithpolicy(policyId) + "", mesurement_unit_id));
                        stockQty = stockQty + getmemoqty(bonus_product_id);
                    }

                    Log.d("", " ");
                    stockQty = stockQty - Double.parseDouble(getInBPqty(bonus_product_id, policyId) + "");

                    Log.e("stockQty", "PolicyId:" + policyId +
                            " stock:" + stockQty +
                            " main_stock:" + cursor1.getDouble(0) +
                            " CartQty:" + getPreference(bonus_product_id) +
                            " bonus_product_id:" + bonus_product_id +
                            " Inb Qty:" + getInBPqty(bonus_product_id, policyId) +
                            " memo Qty:" + getmemoqty(bonus_product_id)
                    );
                    if (stockQty <= 0) {
                        continue;
                    }
                    if (
                            OldBPSelected_bonus.get(policyId) != null
                                    && OldBPSelected_bonus.get(policyId).get(set) != null
                                    && (
                                    (
                                            OldBPSelected_bonus.get(policyId).get(set).get(String.valueOf(bonus_product_id)) == null
                                                    ||
                                                    (
                                                            OldBPSelected_bonus.get(policyId).get(set).get(String.valueOf(bonus_product_id)) != null
                                                                    && OldBPSelected_bonus.get(policyId).get(set).get(String.valueOf(bonus_product_id)).get("provided_qty") == null
                                                    )
                                    )
                                            ||
                                            (
                                                    OldBPSelected_bonus.get(policyId).get(set).get(String.valueOf(bonus_product_id)) != null
                                                            && Double.valueOf(OldBPSelected_bonus.get(policyId).get(set).get(String.valueOf(bonus_product_id)).get("provided_qty")).equals(Double.valueOf(bonus_qty))
                                            )
                            )
                    ) {
                        if (
                                OldBPSelected_bonus.get(policyId).get(set).get(String.valueOf(bonus_product_id)) != null
                                        && OldBPSelected_bonus.get(policyId).get(set).get(String.valueOf(bonus_product_id)).get("qty") != null
                                        && Double.valueOf(OldBPSelected_bonus.get(policyId).get(set).get(String.valueOf(bonus_product_id)).get("qty")) > 0.0
                        ) {
                            bonus_value = Double.valueOf(OldBPSelected_bonus.get(policyId).get(set).get(String.valueOf(bonus_product_id)).get("qty"));
                            selected = "true";
                        } else {
                            bonus_value = 0.0;
                            selected = "false";
                        }
                    } else {
                        if (stockQty > 0 && provide_qty != bonusqty) {
                            if (stockQty <= (bonusqty - provide_qty)) {
                                bonus_value = Double.parseDouble(ConvertDisToBonusMeasurement(
                                        policyBonusProductArrayList.get(vs).getBonus_product_id(),
                                        String.valueOf(stockQty), mesurement_unit_id));
                                provide_qty += stockQty;

                                Log.e("bonus_value_eif", bonus_value + " " + mesurement_unit_id);

                            } else if (stockQty > (bonusqty - provide_qty)) {
                                bonus_value = Double.parseDouble(ConvertDisToBonusMeasurement(
                                        policyBonusProductArrayList.get(vs).getBonus_product_id(),
                                        String.valueOf((bonusqty - provide_qty)), mesurement_unit_id));
                                provide_qty += (bonusqty - provide_qty);
                                Log.e("bonus_value_eif", bonus_value + "");
                            }
                            selected = "true";
                        }
                    }

                    cursor1.close();
                }
            }
            Log.e("bonus_value", bonus_value + "");
            HashMap<String, String> map = new HashMap<>();
            map.put("product_id", policyBonusProductArrList.get(vs).getBonus_product_id());
            map.put("policy_id", policyBonusProductArrList.get(vs).getPolicy_id());
            map.put("set", set);
            map.put("measurement_unit_id", mesurement_unit_id);
            map.put("qty", String.valueOf(bonus_value));
            map.put("provided_qty", String.valueOf(bonus_qty));
            product_map.put(policyBonusProductArrList.get(vs).getBonus_product_id(), map);
            if (bonus_value > 0) {
                map.put("item", policyBonusProductArrayList.get(vs).getProduct_name());
                map.put("measurement_unit_name", policyBonusProductArrayList.get(vs).getUnit_name());
                map.put("policy_type", policyType);
                BPSelected_product.add(map);

            }
            HashMap<String, String> map1 = new HashMap<>();
            map1.put("set", "1");
            map1.put("item", policyBonusProductArrayList.get(vs).getProduct_name());
            map1.put("measurement_unit_name", policyBonusProductArrayList.get(vs).getUnit_name());
            map1.put("quantity", String.valueOf(bonus_value));
            map1.put("provided_qty", String.valueOf(bonus_qty));
            map1.put("product_id", policyBonusProductArrayList.get(vs).getBonus_product_id());
            map1.put("selected_s", selected);
            map1.put("editable", selected);
            map1.put("policy_id", policyBonusProductArrayList.get(vs).getPolicy_id());
            map1.put("measurement_unit_id", mesurement_unit_id);
            map1.put("relation", "OR");
            bonus_list_view.add(map1);

        }

        set_map.put(set, product_map);
        BPSelected_bonus.put(policyId, set_map);
        BPBonusProductView.put(policyId, bonus_list_view);
        Log.e(TAG, "BPSelected_bonus_OB: " + new Gson().toJson(BPSelected_product));
        Log.e(TAG, "BPSelected_product_OB: " + new Gson().toJson(BPSelected_product));
        Log.e(TAG, "BPSelected_bonus_OB: " + new Gson().toJson(BPBonusProductView));

    }

    private void formulaBonus(String policyType, String option_id, String policyId, String policyName, String minQty, ArrayList<HashMap<String, String>> formulaArrayMap) {
        ArrayList<HashMap<String, String>> bonus_list_view = new ArrayList<HashMap<String, String>>();
        if (formulaArrayMap.size() > 1) {
            if (PolicySetRelation.get(policyId).equals("AND")) {
                HashMap<String, String> policyMap = new HashMap<String, String>();

                HashMap<String, HashMap<String, HashMap<String, String>>> set_map = new HashMap<>();
                for (int fm = 0; fm < formulaArrayMap.size(); fm++) {
                    String set = String.valueOf(fm + 1);
                    HashMap<String, HashMap<String, String>> product_map = new HashMap<>();

                    if (formulaArrayMap.get(fm).get("relation").equals("AND")) {
                        String[] elementSplit = formulaArrayMap.get(fm).get("element").split(",");

                        for (int es = 0; es < elementSplit.length; es++) {
                            ArrayList<PolicyBonusProduct> policyBonusProductArrList = db.getBonusProductList(option_id, elementSplit[es]);


                            String bonus_qty = policyBonusProductArrList.get(0).getBonus_qty();

                            Log.e("bonusqty_from", String.valueOf(bonus_qty));

                            String bonus_product_id = policyBonusProductArrList.get(0).getBonus_product_id();
                            Log.e("bonusqty_check_quantity", String.valueOf(Quantity));

                            bonus_qty = String.valueOf(((Double.parseDouble(bonus_qty) * Double.parseDouble(Quantity)) / Double.parseDouble(minQty))); // Bonus Policy Change nasir vai for Joya 8 s belt

                            bonus_qty = String.valueOf(Math.floor(Float.parseFloat(bonus_qty)));

                            String mesurement_unit_id = policyBonusProductArrList.get(0).getUnit_id();

                            Log.e("bonusqty_check_quantity", String.valueOf(Quantity));
                            Log.e("policy_min_quantity", minQty);
                            Log.e("bonusqty_check", String.valueOf(Math.round(Float.parseFloat(bonus_qty))));

                            double stockQty = 0;
                            if (bonus_product_id.equalsIgnoreCase("null")) {
                                Toast.makeText(context, "Bonus Product Id is Null", Toast.LENGTH_LONG).show();
                                continue;
                            }
                            Double bonus_value = 0.00;
                            String selected = "false";

                            String stockQtyquey = "SELECT SUM(quantity) as quantity FROM  van_stocks WHERE product_id='" + bonus_product_id + "'";
                            Log.e("STOCK_QUERY:", stockQtyquey);

                            Cursor cursor1 = db.rawQuery(stockQtyquey, "Bonus_product_Policy7");

                            if (cursor1 != null) {
                                if (cursor1.moveToFirst()) {
                                    stockQty = cursor1.getDouble(0) - Double.parseDouble(getPreference(bonus_product_id));

                                    double bonusqty = Double.parseDouble(ConvertToDispencer(bonus_product_id, bonus_qty, mesurement_unit_id));

                                    Log.e("bonusqty__check", String.valueOf(bonusqty));

                                    Log.e("stockQty", stockQty + " no " + cursor1.getDouble(0) + " yes" + getPreference(bonus_product_id) + "bonus_product_id");
                                    if (TempData.editMemo.equalsIgnoreCase("true")) {
                                        stockQty = stockQty + getmemoqty(bonus_product_id);
                                    }

                                    Log.d("", " ");
                                    stockQty = stockQty - Double.parseDouble(getInBPqty(bonus_product_id, policyId) + "");
                                    Log.e("stockQty", "PolicyId:" + policyId +
                                            " stock:" + stockQty +
                                            " main_stock:" + cursor1.getDouble(0) +
                                            " CartQty:" + getPreference(bonus_product_id) +
                                            " bonus_product_id:" + bonus_product_id +
                                            " Inb Qty:" + getInBPqty(bonus_product_id, policyId) +
                                            " memo Qty:" + getmemoqty(bonus_product_id)
                                    );

                                    if (stockQty <= 0.0) {
                                        continue;
                                    } else {
                                        if (
                                                OldBPSelected_bonus.get(policyId) != null
                                                        && OldBPSelected_bonus.get(policyId).get(set) != null
                                                        && (
                                                        (
                                                                OldBPSelected_bonus.get(policyId).get(set).get(String.valueOf(bonus_product_id)) == null
                                                                        ||
                                                                        (
                                                                                OldBPSelected_bonus.get(policyId).get(set).get(String.valueOf(bonus_product_id)) != null
                                                                                        && OldBPSelected_bonus.get(policyId).get(set).get(String.valueOf(bonus_product_id)).get("provided_qty") == null
                                                                        )
                                                        )
                                                                ||
                                                                (
                                                                        OldBPSelected_bonus.get(policyId).get(set).get(String.valueOf(bonus_product_id)) != null
                                                                                && Double.valueOf(OldBPSelected_bonus.get(policyId).get(set).get(String.valueOf(bonus_product_id)).get("provided_qty")).equals(Double.valueOf(bonus_qty))
                                                                )
                                                )

                                        ) {
                                            if (
                                                    OldBPSelected_bonus.get(policyId).get(set).get(String.valueOf(bonus_product_id)) != null &&
                                                            OldBPSelected_bonus.get(policyId).get(set).get(String.valueOf(bonus_product_id)).get("qty") != null
                                                            && Double.valueOf(OldBPSelected_bonus.get(policyId).get(set).get(String.valueOf(bonus_product_id)).get("qty")) > 0.0
                                            ) {
                                                bonus_value = Double.valueOf(OldBPSelected_bonus.get(policyId).get(set).get(String.valueOf(bonus_product_id)).get("qty"));
                                                selected = "true";
                                            } else {
                                                bonus_value = 0.0;
                                                selected = "false";
                                            }
                                        } else {
                                            if (stockQty >= bonusqty) {
                                                bonus_value = Double.valueOf(bonus_qty);
                                            } else {

                                                String given_qty = ConvertDisToBonusMeasurement(
                                                        policyBonusProductArrList.get(0).getBonus_product_id(),
                                                        String.valueOf(stockQty), mesurement_unit_id);
                                                bonus_value = Double.valueOf(given_qty);

                                            }
                                            selected = "true";
                                        }

                                    }

                                    cursor1.close();

                                }
                            }

                            HashMap<String, String> map = new HashMap<>();
                            map.put("product_id", policyBonusProductArrList.get(0).getBonus_product_id());
                            map.put("policy_id", policyBonusProductArrList.get(0).getPolicy_id());
                            map.put("set", set);
                            map.put("measurement_unit_id", mesurement_unit_id);
                            map.put("qty", String.valueOf(bonus_value));
                            map.put("provided_qty", String.valueOf(bonus_qty));
                            product_map.put(policyBonusProductArrList.get(0).getBonus_product_id(), map);
                            if (bonus_value > 0) {
                                map.put("item", policyBonusProductArrList.get(0).getProduct_name());
                                map.put("measurement_unit_name", policyBonusProductArrList.get(0).getUnit_name());
                                map.put("policy_type", policyType);
                                BPSelected_product.add(map);
                            }
                            HashMap<String, String> map1 = new HashMap<>();
                            map1.put("item", policyBonusProductArrList.get(0).getProduct_name());
                            map1.put("measurement_unit_name", policyBonusProductArrList.get(0).getUnit_name());
                            map1.put("set", set);
                            map1.put("quantity", String.valueOf(bonus_value));
                            map1.put("provided_qty", String.valueOf(bonus_qty));
                            map1.put("product_id", policyBonusProductArrList.get(0).getBonus_product_id());
                            map1.put("selected_s", selected);
                            map1.put("editable", selected);
                            map1.put("policy_id", policyBonusProductArrList.get(0).getPolicy_id());
                            map1.put("measurement_unit_id", mesurement_unit_id);
                            map1.put("relation", "AND");
                            bonus_list_view.add(map1);

                        }
                    }//-------------------------end of AND

                    else if (formulaArrayMap.get(fm).get("relation").equals("OR")) {
                        double provide_qty = 0.0;

                        policyMap.put("policy_type", policyType);
                        policyMap.put("option_id", option_id);
                        policyMap.put("policy_id", policyId);
                        policyMap.put("policy_name", policyName);
                        policyMap.put("min_qty", minQty);
                        policyMap.put("combinedQty", Quantity);
                        policyMap.put("setSelection", "1");

                        String[] elementSplit = formulaArrayMap.get(fm).get("element").split(",");


                        for (int es = 0; es < elementSplit.length; es++) {
                            ArrayList<PolicyBonusProduct> policyBonusProductArrList = db.getBonusProductList(option_id, elementSplit[es]);
                            String bonus_qty = policyBonusProductArrList.get(0).getBonus_qty();
                            String bonus_product_id = policyBonusProductArrList.get(0).getBonus_product_id();

                            bonus_qty = String.valueOf(((Double.parseDouble(bonus_qty) * Double.parseDouble(Quantity)) / Double.parseDouble(minQty))); // Bonus Policy Change nasir vai for Joya 8 s belt

                            bonus_qty = String.valueOf(Math.floor(Float.parseFloat(bonus_qty)));

                            String mesurement_unit_id = policyBonusProductArrList.get(0).getUnit_id();

                            Log.e("bonusqty_check_quantity", String.valueOf(Quantity));
                            Log.e("policy_min_quantity", minQty);
                            Log.e("bonusqty_check", String.valueOf(Math.round(Float.parseFloat(bonus_qty))));

                            double stockQty = 0;
                            if (bonus_product_id.equalsIgnoreCase("null")) {
                                Toast.makeText(context, "Bonus Product Id is Null", Toast.LENGTH_LONG).show();
                                continue;
                            }

                            Double bonus_value = 0.00;
                            String selected = "false";

                            String stockQtyquey = "SELECT SUM(quantity) as quantity FROM  van_stocks WHERE product_id='" + bonus_product_id + "'";
                            Log.e("STOCK_QUERY:", stockQtyquey);

                            Cursor cursor1 = db.rawQuery(stockQtyquey, "Bonus_product_Policy7");

                            if (cursor1 != null) {
                                if (cursor1.moveToFirst()) {

                                    stockQty = cursor1.getDouble(0) - Double.parseDouble(getPreference(bonus_product_id));


                                    double bonusqty = Double.parseDouble(ConvertToDispencer(bonus_product_id, bonus_qty, mesurement_unit_id));

                                    Log.e("bonusqty__check", String.valueOf(bonusqty));

                                    Log.e("stockQty", stockQty + " no " + cursor1.getDouble(0) + " yes" + getPreference(bonus_product_id) + "bonus_product_id");
                                    if (TempData.editMemo.equalsIgnoreCase("true")) {
                                        stockQty = stockQty + getmemoqty(bonus_product_id);
                                    }

                                    Log.d("", " ");
                                    stockQty = stockQty - Double.parseDouble(getInBPqty(bonus_product_id, policyId) + "");
                                    Log.e("stockQty", "PolicyId:" + policyId +
                                            " stock:" + stockQty +
                                            " main_stock:" + cursor1.getDouble(0) +
                                            " CartQty:" + getPreference(bonus_product_id) +
                                            " bonus_product_id:" + bonus_product_id +
                                            " Inb Qty:" + getInBPqty(bonus_product_id, policyId) +
                                            " memo Qty:" + getmemoqty(bonus_product_id)
                                    );

                                    if (stockQty <= 0.0) {
                                        continue;
                                    }
                                    if (
                                            OldBPSelected_bonus.get(policyId) != null
                                                    && OldBPSelected_bonus.get(policyId).get(set) != null
                                                    && (
                                                    (
                                                            OldBPSelected_bonus.get(policyId).get(set).get(String.valueOf(bonus_product_id)) == null
                                                                    ||
                                                                    (
                                                                            OldBPSelected_bonus.get(policyId).get(set).get(String.valueOf(bonus_product_id)) != null
                                                                                    && OldBPSelected_bonus.get(policyId).get(set).get(String.valueOf(bonus_product_id)).get("provided_qty") == null
                                                                    )
                                                    )
                                                            ||
                                                            (
                                                                    OldBPSelected_bonus.get(policyId).get(set).get(String.valueOf(bonus_product_id)) != null
                                                                            && Double.valueOf(OldBPSelected_bonus.get(policyId).get(set).get(String.valueOf(bonus_product_id)).get("provided_qty")).equals(Double.valueOf(bonus_qty))
                                                            )
                                            )

                                    ) {
                                        if (
                                                OldBPSelected_bonus.get(policyId).get(set).get(String.valueOf(bonus_product_id)) != null &&
                                                        OldBPSelected_bonus.get(policyId).get(set).get(String.valueOf(bonus_product_id)).get("qty") != null
                                                        && Double.valueOf(OldBPSelected_bonus.get(policyId).get(set).get(String.valueOf(bonus_product_id)).get("qty")) > 0.0
                                        ) {
                                            bonus_value = Double.valueOf(OldBPSelected_bonus.get(policyId).get(set).get(String.valueOf(bonus_product_id)).get("qty"));
                                            selected = "true";
                                        } else {
                                            bonus_value = 0.0;
                                            selected = "false";
                                        }
                                    } else {
                                        if (stockQty > 0 && provide_qty != bonusqty) {
                                            if (stockQty <= (bonusqty - provide_qty)) {
                                                bonus_value = Double.parseDouble(ConvertDisToBonusMeasurement(
                                                        policyBonusProductArrList.get(0).getBonus_product_id(),
                                                        String.valueOf(stockQty), mesurement_unit_id));
                                                provide_qty += stockQty;
                                            } else if (stockQty > (bonusqty - provide_qty)) {
                                                bonus_value = Double.parseDouble(ConvertDisToBonusMeasurement(
                                                        policyBonusProductArrList.get(0).getBonus_product_id(),
                                                        String.valueOf((bonusqty - provide_qty)), mesurement_unit_id));
                                                provide_qty += (bonusqty - provide_qty);
                                            }
                                            selected = "true";
                                        }
                                    }

                                    cursor1.close();
                                }
                            }

                            Log.e("bonus_value", bonus_value + "");
                            HashMap<String, String> map = new HashMap<>();
                            map.put("product_id", policyBonusProductArrList.get(0).getBonus_product_id());
                            map.put("policy_id", policyBonusProductArrList.get(0).getPolicy_id());
                            map.put("set", set);
                            map.put("measurement_unit_id", mesurement_unit_id);
                            map.put("qty", String.valueOf(bonus_value));
                            map.put("provided_qty", String.valueOf(bonus_qty));
                            product_map.put(policyBonusProductArrList.get(0).getBonus_product_id(), map);
                            if (bonus_value > 0) {
                                map.put("item", policyBonusProductArrList.get(0).getProduct_name());
                                map.put("measurement_unit_name", policyBonusProductArrList.get(0).getUnit_name());
                                map.put("policy_type", policyType);
                                BPSelected_product.add(map);
                            }
                            HashMap<String, String> map1 = new HashMap<>();
                            map1.put("item", policyBonusProductArrList.get(0).getProduct_name());
                            map1.put("set", set);
                            map1.put("measurement_unit_name", policyBonusProductArrList.get(0).getUnit_name());
                            map1.put("quantity", String.valueOf(bonus_value));
                            map1.put("provided_qty", String.valueOf(bonus_qty));
                            map1.put("product_id", policyBonusProductArrList.get(0).getBonus_product_id());
                            map1.put("selected_s", selected);
                            map1.put("editable", selected);
                            map1.put("policy_id", policyBonusProductArrList.get(0).getPolicy_id());
                            map1.put("measurement_unit_id", mesurement_unit_id);
                            map1.put("relation", "OR");
                            bonus_list_view.add(map1);
                        }

                        Log.i(TAG, "BPbonus_product: " + new Gson().toJson(BPbonus_product));
                        Log.i(TAG, "BPbonus_product: " + new Gson().toJson(BPbonus_product_t));

                    } // end of OR---------------
                    set_map.put(set, product_map);
                }
                BPSelected_bonus.put(policyId, set_map);
                if (!policyType.equals("3")) {
                    policyArrayList.add(policyMap);
                }

            } else if (PolicySetRelation.get(policyId).equals("OR")) {
                String selected_set = "1";
                Log.e("selected_set", selected_set);
                Log.e("selected_set_map_old", new Gson().toJson(OldBPSelected_set));
                if (OldBPSelected_set.get(policyId) != null) {
                    selected_set = OldBPSelected_set.get(policyId);
                }
                BPSelected_set.put(policyId, selected_set);
                Log.e("selected_set", selected_set);
                Log.e("selected_set_map", new Gson().toJson(BPSelected_set));
                HashMap<String, String> policyMap = new HashMap<>();
                policyMap.put("policy_type", policyType);
                policyMap.put("option_id", option_id);
                policyMap.put("policy_id", policyId);
                policyMap.put("policy_name", policyName);
                policyMap.put("min_qty", minQty);
                policyMap.put("combinedQty", Quantity);
                policyMap.put("setSelection", selected_set);
                if (!policyType.equals("3")) {
                    policyArrayList.add(policyMap);
                }
                int from_set = 0;
                int end_set = 1;
                if (selected_set.equals("1")) {
                    from_set = 0;
                    end_set = 1;
                } else {
                    from_set = 1;
                    end_set = formulaArrayMap.size();
                }
                Log.e("selected_from_set", from_set + "---" + end_set);
                for (int fm = from_set; fm < end_set; fm++) {
                    HashMap<String, HashMap<String, HashMap<String, String>>> set_map = new HashMap<>();
                    String set = String.valueOf(fm + 1);
                    HashMap<String, HashMap<String, String>> product_map = new HashMap<>();
                    if (formulaArrayMap.get(fm).get("relation").equals("AND")) {
                        Log.e("ProductRelation", formulaArrayMap.get(fm).get("element"));
                        String[] elementSplit = formulaArrayMap.get(fm).get("element").split(",");

                        for (int es = 0; es < elementSplit.length; es++) {
                            ArrayList<PolicyBonusProduct> policyBonusProductArrList = db.getBonusProductList(option_id, elementSplit[es]);

                            Log.e("fm", fm + "");

                            String bonus_qty = policyBonusProductArrList.get(0).getBonus_qty();

                            Log.e("bonusqty_from", String.valueOf(bonus_qty));

                            String bonus_product_id = policyBonusProductArrList.get(0).getBonus_product_id();
                            Log.e("bonusqty_check_quantity", String.valueOf(Quantity));

                            bonus_qty = String.valueOf(((Double.parseDouble(bonus_qty) * Double.parseDouble(Quantity)) / Double.parseDouble(minQty))); // Bonus Policy Change nasir vai for Joya 8 s belt

                            bonus_qty = String.valueOf(Math.floor(Float.parseFloat(bonus_qty)));

                            String mesurement_unit_id = policyBonusProductArrList.get(0).getUnit_id();

                            Log.e("bonusqty_check_quantity", String.valueOf(Quantity));
                            Log.e("policy_min_quantity", minQty);
                            Log.e("bonusqty_check", String.valueOf(Math.round(Float.parseFloat(bonus_qty))));

                            double stockQty = 0;
                            if (bonus_product_id.equalsIgnoreCase("null")) {
                                Toast.makeText(context, "Bonus Product Id is Null", Toast.LENGTH_LONG).show();
                                continue;
                            }
                            String stockQtyquey = "SELECT SUM(quantity) as quantity FROM  van_stocks WHERE product_id='" + bonus_product_id + "'";
                            Log.e("STOCK_QUERY:", stockQtyquey);

                            Cursor cursor1 = db.rawQuery(stockQtyquey, "Bonus_product_Policy7");
                            Double bonus_value = 0.00;
                            String selected = "false";
                            if (cursor1 != null) {
                                if (cursor1.moveToFirst()) {

                                    stockQty = cursor1.getDouble(0) - Double.parseDouble(getPreference(bonus_product_id));


                                    double bonusqty = Double.parseDouble(ConvertToDispencer(bonus_product_id, bonus_qty, mesurement_unit_id));

                                    Log.e("bonusqty__check", String.valueOf(bonusqty));

                                    Log.e("stockQty", stockQty + " no " + cursor1.getDouble(0) + " yes" + getPreference(bonus_product_id) + "bonus_product_id");
                                    Log.e("prev_memo_qty", TempData.editMemo + "");
                                    if (TempData.editMemo.equalsIgnoreCase("true")) {
                                        Log.e("prev_memo_qty", stockQty + "");
                                        stockQty = stockQty + getmemoqty(bonus_product_id);
                                    }

                                    Log.d("", " ");
                                    stockQty = stockQty - Double.parseDouble(getInBPqty(bonus_product_id, policyId) + "");
                                    Log.e("stockQty", "PolicyId:" + policyId +
                                            " stock:" + stockQty +
                                            " main_stock:" + cursor1.getDouble(0) +
                                            " CartQty:" + getPreference(bonus_product_id) +
                                            " bonus_product_id:" + bonus_product_id +
                                            " Inb Qty:" + getInBPqty(bonus_product_id, policyId) +
                                            " memo Qty:" + getmemoqty(bonus_product_id)
                                    );


                                    if (stockQty <= 0.0) {
                                        continue;
                                    } else {
                                        if (stockQty >= bonusqty) {
                                            bonus_value = Double.valueOf(bonus_qty);
                                        } else {

                                            String given_qty = ConvertDisToBonusMeasurement(
                                                    policyBonusProductArrList.get(0).getBonus_product_id(),
                                                    String.valueOf(stockQty), mesurement_unit_id);
                                            bonus_value = Double.valueOf(given_qty);

                                        }
                                        selected = "true";

                                    }
                                    Log.e("stockQty", stockQty + "");


                                    cursor1.close();
                                }
                            }
                            HashMap<String, String> map = new HashMap<>();

                            map.put("product_id", policyBonusProductArrList.get(0).getBonus_product_id());
                            map.put("policy_id", policyBonusProductArrList.get(0).getPolicy_id());
                            map.put("set", set);
                            map.put("measurement_unit_id", mesurement_unit_id);
                            map.put("qty", String.valueOf(bonus_value));
                            map.put("provided_qty", String.valueOf(bonus_qty));
                            product_map.put(policyBonusProductArrList.get(0).getBonus_product_id(), map);
                            if (bonus_value > 0) {
                                map.put("item", policyBonusProductArrList.get(0).getProduct_name());
                                map.put("measurement_unit_name", policyBonusProductArrList.get(0).getUnit_name());
                                map.put("policy_type", policyType);
                                Log.e("selected_map", new Gson().toJson(map));
                                BPSelected_product.add(map);
                            }
                            HashMap<String, String> map1 = new HashMap<>();
                            map1.put("item", policyBonusProductArrList.get(0).getProduct_name());
                            map1.put("set", set);
                            map1.put("measurement_unit_name", policyBonusProductArrList.get(0).getUnit_name());
                            map1.put("quantity", String.valueOf(bonus_value));
                            map1.put("provided_qty", String.valueOf(bonus_qty));
                            map1.put("product_id", policyBonusProductArrList.get(0).getBonus_product_id());
                            map1.put("selected_s", selected);
                            map1.put("editable", selected);
                            map1.put("policy_id", policyBonusProductArrList.get(0).getPolicy_id());
                            map1.put("measurement_unit_id", mesurement_unit_id);
                            map1.put("relation", "AND");
                            bonus_list_view.add(map1);
                            Log.e("stockQty", stockQty + "");

                        }
                    }//-------------------------end of AND

                    else if (formulaArrayMap.get(fm).get("relation").equals("OR") || formulaArrayMap.get(fm).get("relation").equals("")) {
                        double provide_qty = 0.0;

                        String[] elementSplit = formulaArrayMap.get(fm).get("element").split(",");


                        for (int es = 0; es < elementSplit.length; es++) {
                            ArrayList<PolicyBonusProduct> policyBonusProductArrList = db.getBonusProductList(option_id, elementSplit[es]);
                            String bonus_qty = policyBonusProductArrList.get(0).getBonus_qty();
                            String bonus_product_id = policyBonusProductArrList.get(0).getBonus_product_id();

                            bonus_qty = String.valueOf(((Double.parseDouble(bonus_qty) * Double.parseDouble(Quantity)) / Double.parseDouble(minQty))); // Bonus Policy Change nasir vai for Joya 8 s belt

                            bonus_qty = String.valueOf(Math.floor(Float.parseFloat(bonus_qty)));

                            String mesurement_unit_id = policyBonusProductArrList.get(0).getUnit_id();

                            Log.e("bonusqty_check_quantity", String.valueOf(Quantity));
                            Log.e("policy_min_quantity", minQty);
                            Log.e("bonusqty_check", String.valueOf(Math.round(Float.parseFloat(bonus_qty))));

                            double stockQty = 0;
                            if (bonus_product_id.equalsIgnoreCase("null")) {
                                Toast.makeText(context, "Bonus Product Id is Null", Toast.LENGTH_LONG).show();
                                continue;
                            }

                            Double bonus_value = 0.00;
                            String selected = "false";


                            String stockQtyquey = "SELECT SUM(quantity) as quantity FROM  van_stocks WHERE product_id='" + bonus_product_id + "'";
                            Log.e("STOCK_QUERY:", stockQtyquey);

                            Cursor cursor1 = db.rawQuery(stockQtyquey, "Bonus_product_Policy7");

                            if (cursor1 != null) {
                                if (cursor1.moveToFirst()) {
                                    stockQty = cursor1.getDouble(0) - Double.parseDouble(getPreference(bonus_product_id));

                                    double bonusqty = Double.parseDouble(ConvertToDispencer(bonus_product_id, bonus_qty, mesurement_unit_id));

                                    Log.e("bonusqty__check", String.valueOf(bonusqty));

                                    Log.e("stockQty", stockQty + " no " + cursor1.getDouble(0) + " yes" + getPreference(bonus_product_id) + "bonus_product_id");
                                    Log.e("prev_memo_qty", TempData.editMemo + "");
                                    if (TempData.editMemo.equalsIgnoreCase("true")) {
                                        Log.e("prev_memo_qty", stockQty + "");
                                        stockQty = stockQty + getmemoqty(bonus_product_id);
                                    }

                                    Log.d("", " ");
                                    stockQty = stockQty - Double.parseDouble(getInBPqty(bonus_product_id, policyId) + "");
                                    Log.e("stockQty", "PolicyId:" + policyId +
                                            " stock:" + stockQty +
                                            " main_stock:" + cursor1.getDouble(0) +
                                            " CartQty:" + getPreference(bonus_product_id) +
                                            " bonus_product_id:" + bonus_product_id +
                                            " Inb Qty:" + getInBPqty(bonus_product_id, policyId) +
                                            " memo Qty:" + getmemoqty(bonus_product_id)
                                    );
                                    if (stockQty <= 0.0) {
                                        continue;
                                    }
                                    if (
                                            OldBPSelected_bonus.get(policyId) != null
                                                    && OldBPSelected_bonus.get(policyId).get(set) != null
                                                    && (
                                                    (
                                                            OldBPSelected_bonus.get(policyId).get(set).get(String.valueOf(bonus_product_id)) == null
                                                                    ||
                                                                    (
                                                                            OldBPSelected_bonus.get(policyId).get(set).get(String.valueOf(bonus_product_id)) != null
                                                                                    && OldBPSelected_bonus.get(policyId).get(set).get(String.valueOf(bonus_product_id)).get("provided_qty") == null
                                                                    )
                                                    )
                                                            ||
                                                            (
                                                                    OldBPSelected_bonus.get(policyId).get(set).get(String.valueOf(bonus_product_id)) != null
                                                                            && Double.valueOf(OldBPSelected_bonus.get(policyId).get(set).get(String.valueOf(bonus_product_id)).get("provided_qty")).equals(Double.valueOf(bonus_qty))
                                                            )
                                            )

                                    ) {
                                        if (
                                                OldBPSelected_bonus.get(policyId).get(set).get(String.valueOf(bonus_product_id)) != null
                                                        && OldBPSelected_bonus.get(policyId).get(set).get(String.valueOf(bonus_product_id)).get("qty") != null
                                                        && Double.valueOf(OldBPSelected_bonus.get(policyId).get(set).get(String.valueOf(bonus_product_id)).get("qty")) > 0.0
                                        ) {
                                            bonus_value = Double.valueOf(OldBPSelected_bonus.get(policyId).get(set).get(String.valueOf(bonus_product_id)).get("qty"));
                                            selected = "true";
                                        } else {
                                            bonus_value = 0.0;
                                            selected = "false";
                                        }
                                    } else {
                                        if (stockQty > 0 && provide_qty != bonusqty) {
                                            if (stockQty <= (bonusqty - provide_qty)) {
                                                bonus_value = Double.parseDouble(ConvertDisToBonusMeasurement(
                                                        policyBonusProductArrList.get(0).getBonus_product_id(),
                                                        String.valueOf(stockQty), mesurement_unit_id));
                                                provide_qty += stockQty;
                                            } else if (stockQty > (bonusqty - provide_qty)) {
                                                bonus_value = Double.parseDouble(ConvertDisToBonusMeasurement(
                                                        policyBonusProductArrList.get(0).getBonus_product_id(),
                                                        String.valueOf((bonusqty - provide_qty)), mesurement_unit_id));
                                                provide_qty += (bonusqty - provide_qty);
                                            }
                                            selected = "true";
                                        }
                                    }

                                    Log.e("stockQty", stockQty + "");

                                    cursor1.close();
                                }
                            }

                            Log.e("bonus_value", bonus_value + "");
                            HashMap<String, String> map = new HashMap<>();
                            map.put("product_id", policyBonusProductArrList.get(0).getBonus_product_id());
                            map.put("policy_id", policyBonusProductArrList.get(0).getPolicy_id());
                            map.put("set", set);
                            map.put("measurement_unit_id", mesurement_unit_id);
                            map.put("qty", String.valueOf(bonus_value));
                            map.put("provided_qty", String.valueOf(bonus_qty));
                            product_map.put(policyBonusProductArrList.get(0).getBonus_product_id(), map);
                            if (bonus_value > 0) {
                                map.put("item", policyBonusProductArrList.get(0).getProduct_name());
                                map.put("measurement_unit_name", policyBonusProductArrList.get(0).getUnit_name());
                                map.put("policy_type", policyType);
                                BPSelected_product.add(map);
                            }
                            HashMap<String, String> map1 = new HashMap<>();
                            map1.put("item", policyBonusProductArrList.get(0).getProduct_name());
                            map1.put("set", set);
                            map1.put("measurement_unit_name", policyBonusProductArrList.get(0).getUnit_name());
                            map1.put("quantity", String.valueOf(bonus_value));
                            map1.put("provided_qty", String.valueOf(bonus_qty));
                            map1.put("product_id", policyBonusProductArrList.get(0).getBonus_product_id());
                            map1.put("selected_s", selected);
                            map1.put("editable", selected);
                            map1.put("policy_id", policyBonusProductArrList.get(0).getPolicy_id());
                            map1.put("measurement_unit_id", mesurement_unit_id);
                            map1.put("relation", "OR");
                            bonus_list_view.add(map1);
                        }

                    } // end of OR---------------
                    set_map.put(set, product_map);
                    BPSelected_bonus.put(policyId, set_map);
                }

            }

        } else {
            String set = "1";
            HashMap<String, HashMap<String, HashMap<String, String>>> set_map = new HashMap<>();
            HashMap<String, HashMap<String, String>> product_map = new HashMap<>();

            if (formulaArrayMap.get(0).get("relation").equals("AND")) {
                String[] elementSplit = formulaArrayMap.get(0).get("element").split(",");
                double provide_qty = 0.0;
                for (int es = 0; es < elementSplit.length; es++) {
                    ArrayList<PolicyBonusProduct> policyBonusProductArrList = db.getBonusProductList(option_id, elementSplit[es]);

                    String bonus_qty = policyBonusProductArrList.get(0).getBonus_qty();

                    Log.e("bonusqty_from", String.valueOf(bonus_qty));

                    String bonus_product_id = policyBonusProductArrList.get(0).getBonus_product_id();
                    Log.e("bonusqty_check_quantity", String.valueOf(Quantity));

                    bonus_qty = String.valueOf(((Double.parseDouble(bonus_qty) * Double.parseDouble(Quantity)) / Double.parseDouble(minQty))); // Bonus Policy Change nasir vai for Joya 8 s belt

                    bonus_qty = String.valueOf(Math.floor(Float.parseFloat(bonus_qty)));

                    String mesurement_unit_id = policyBonusProductArrList.get(0).getUnit_id();

                    Log.e("bonusqty_check_quantity", String.valueOf(Quantity));
                    Log.e("policy_min_quantity", minQty);
                    Log.e("bonusqty_check", String.valueOf(Math.round(Float.parseFloat(bonus_qty))));

                    double stockQty = 0;
                    if (bonus_product_id.equalsIgnoreCase("null")) {
                        Toast.makeText(context, "Bonus Product Id is Null", Toast.LENGTH_LONG).show();
                        continue;
                    }

                    Double bonus_value = 0.00;
                    String selected = "false";

                    String stockQtyquey = "SELECT SUM(quantity) as quantity FROM  van_stocks WHERE product_id='" + bonus_product_id + "'";
                    Log.e("STOCK_QUERY:", stockQtyquey);

                    Cursor cursor1 = db.rawQuery(stockQtyquey, "Bonus_product_Policy7");

                    if (cursor1 != null) {
                        if (cursor1.moveToFirst()) {
                            stockQty = cursor1.getDouble(0) - Double.parseDouble(getPreference(bonus_product_id));

                            double bonusqty = Double.parseDouble(ConvertToDispencer(bonus_product_id, bonus_qty, mesurement_unit_id));

                            Log.e("bonusqty__check", String.valueOf(bonusqty));

                            Log.e("stockQty", stockQty + " no " + cursor1.getDouble(0) + " yes" + getPreference(bonus_product_id) + "bonus_product_id");
                            if (TempData.editMemo.equalsIgnoreCase("true")) {
                                stockQty = stockQty + getmemoqty(bonus_product_id);
                            }

                            Log.d("", " ");
                            stockQty = stockQty - Double.parseDouble(getInBPqty(bonus_product_id, policyId) + "");
                            Log.e("stockQty", "PolicyId:" + policyId +
                                    " stock:" + stockQty +
                                    " main_stock:" + cursor1.getDouble(0) +
                                    " CartQty:" + getPreference(bonus_product_id) +
                                    " bonus_product_id:" + bonus_product_id +
                                    " Inb Qty:" + getInBPqty(bonus_product_id, policyId) +
                                    " memo Qty:" + getmemoqty(bonus_product_id)
                            );
                            if (stockQty <= 0.0) {
                                continue;
                            }
                            if (
                                    OldBPSelected_bonus.get(policyId) != null
                                            && OldBPSelected_bonus.get(policyId).get(set) != null
                                            && (
                                            (
                                                    OldBPSelected_bonus.get(policyId).get(set).get(String.valueOf(bonus_product_id)) == null
                                                            ||
                                                            (
                                                                    OldBPSelected_bonus.get(policyId).get(set).get(String.valueOf(bonus_product_id)) != null
                                                                            && OldBPSelected_bonus.get(policyId).get(set).get(String.valueOf(bonus_product_id)).get("provided_qty") == null
                                                            )
                                            )
                                                    ||
                                                    (
                                                            OldBPSelected_bonus.get(policyId).get(set).get(String.valueOf(bonus_product_id)) != null
                                                                    && Double.valueOf(OldBPSelected_bonus.get(policyId).get(set).get(String.valueOf(bonus_product_id)).get("provided_qty")).equals(Double.valueOf(bonus_qty))
                                                    )
                                    )

                            ) {
                                if (
                                        OldBPSelected_bonus.get(policyId).get(set).get(String.valueOf(bonus_product_id)) != null
                                                && OldBPSelected_bonus.get(policyId).get(set).get(String.valueOf(bonus_product_id)).get("qty") != null
                                                && Double.valueOf(OldBPSelected_bonus.get(policyId).get(set).get(String.valueOf(bonus_product_id)).get("qty")) > 0.0
                                ) {
                                    bonus_value = Double.valueOf(OldBPSelected_bonus.get(policyId).get(set).get(String.valueOf(bonus_product_id)).get("qty"));
                                    selected = "true";
                                } else {
                                    bonus_value = 0.0;
                                    selected = "false";
                                }
                            } else {
                                if (stockQty >= bonusqty) {
                                    bonus_value = Double.valueOf(bonus_qty);
                                } else {

                                    String given_qty = ConvertDisToBonusMeasurement(
                                            policyBonusProductArrList.get(0).getBonus_product_id(),
                                            String.valueOf(stockQty), mesurement_unit_id);
                                    bonus_value = Double.valueOf(given_qty);

                                }
                                selected = "true";
                            }

                            cursor1.close();
                        }
                    }
                    Log.e("bonus_value", bonus_value + "");
                    HashMap<String, String> map = new HashMap<>();

                    map.put("product_id", policyBonusProductArrList.get(0).getBonus_product_id());
                    map.put("policy_id", policyBonusProductArrList.get(0).getPolicy_id());
                    map.put("set", set);
                    map.put("measurement_unit_id", mesurement_unit_id);
                    map.put("qty", String.valueOf(bonus_value));
                    map.put("provided_qty", String.valueOf(bonus_qty));
                    product_map.put(policyBonusProductArrList.get(0).getBonus_product_id(), map);
                    if (bonus_value > 0) {
                        map.put("item", policyBonusProductArrList.get(0).getProduct_name());
                        map.put("measurement_unit_name", policyBonusProductArrList.get(0).getUnit_name());
                        map.put("policy_type", policyType);
                        BPSelected_product.add(map);
                    }
                    HashMap<String, String> map1 = new HashMap<>();
                    map1.put("item", policyBonusProductArrList.get(0).getProduct_name());
                    map1.put("set", "1");
                    map1.put("measurement_unit_name", policyBonusProductArrList.get(0).getUnit_name());
                    map1.put("quantity", String.valueOf(bonus_value));
                    map1.put("provided_qty", String.valueOf(bonus_qty));
                    map1.put("product_id", policyBonusProductArrList.get(0).getBonus_product_id());
                    map1.put("selected_s", selected);
                    map1.put("editable", selected);
                    map1.put("policy_id", policyBonusProductArrList.get(0).getPolicy_id());
                    map1.put("measurement_unit_id", mesurement_unit_id);
                    map1.put("relation", "OR");
                    bonus_list_view.add(map1);
                }
            } else if (formulaArrayMap.get(0).get("relation").equals("OR")) {
                double provide_qty = 0.0;

                HashMap<String, String> policyMap = new HashMap<String, String>();
                policyMap.put("policy_type", policyType);
                policyMap.put("option_id", option_id);
                policyMap.put("policy_id", policyId);
                policyMap.put("policy_name", policyName);
                if (!policyType.equals("3")) {
                    policyArrayList.add(policyMap);
                }

                String[] elementSplit = formulaArrayMap.get(0).get("element").split(",");
                for (int es = 0; es < elementSplit.length; es++) {
                    ArrayList<PolicyBonusProduct> policyBonusProductArrList = db.getBonusProductList(option_id, elementSplit[es]);
                    String bonus_qty = policyBonusProductArrList.get(0).getBonus_qty();
                    String bonus_product_id = policyBonusProductArrList.get(0).getBonus_product_id();

                    bonus_qty = String.valueOf(((Double.parseDouble(bonus_qty) * Double.parseDouble(Quantity)) / Double.parseDouble(minQty))); // Bonus Policy Change nasir vai for Joya 8 s belt

                    bonus_qty = String.valueOf(Math.floor(Float.parseFloat(bonus_qty)));

                    String mesurement_unit_id = policyBonusProductArrList.get(0).getUnit_id();

                    Log.e("bonusqty_check_quantity", String.valueOf(Quantity));
                    Log.e("policy_min_quantity", minQty);
                    Log.e("bonusqty_check", String.valueOf(Math.round(Float.parseFloat(bonus_qty))));

                    double stockQty = 0;
                    if (bonus_product_id.equalsIgnoreCase("null")) {
                        Toast.makeText(context, "Bonus Product Id is Null", Toast.LENGTH_LONG).show();
                        continue;
                    }
                    Double bonus_value = 0.00;
                    String selected = "false";

                    String stockQtyquey = "SELECT SUM(quantity) as quantity FROM  van_stocks WHERE product_id='" + bonus_product_id + "'";
                    Log.e("STOCK_QUERY:", stockQtyquey);

                    Cursor cursor1 = db.rawQuery(stockQtyquey, "Bonus_product_Policy7");

                    if (cursor1 != null) {
                        if (cursor1.moveToFirst()) {
                            stockQty = cursor1.getDouble(0) - Double.parseDouble(getPreference(bonus_product_id));

                            double bonusqty = Double.parseDouble(ConvertToDispencer(bonus_product_id, bonus_qty, mesurement_unit_id));

                            Log.e("bonusqty__check", String.valueOf(bonusqty));

                            Log.e("stockQty", stockQty + " no " + cursor1.getDouble(0) + " yes" + getPreference(bonus_product_id) + "bonus_product_id");
                            if (TempData.editMemo.equalsIgnoreCase("true")) {
                                stockQty = stockQty + getmemoqty(bonus_product_id);
                            }

                            Log.d("", " ");
                            stockQty = stockQty - Double.parseDouble(getInBPqty(bonus_product_id, policyId) + "");
                            Log.e("stockQty", "PolicyId:" + policyId +
                                    " stock:" + stockQty +
                                    " main_stock:" + cursor1.getDouble(0) +
                                    " CartQty:" + getPreference(bonus_product_id) +
                                    " bonus_product_id:" + bonus_product_id +
                                    " Inb Qty:" + getInBPqty(bonus_product_id, policyId) +
                                    " memo Qty:" + getmemoqty(bonus_product_id)
                            );
                            Log.d("", " ");

                            if (stockQty <= 0.0) {
                                continue;
                            }
                            if (
                                    OldBPSelected_bonus.get(policyId) != null
                                            && OldBPSelected_bonus.get(policyId).get(set) != null
                                            &&
                                            (
                                                    (
                                                            OldBPSelected_bonus.get(policyId).get(set).get(String.valueOf(bonus_product_id)) == null
                                                                    ||
                                                                    (
                                                                            OldBPSelected_bonus.get(policyId).get(set).get(String.valueOf(bonus_product_id)) != null
                                                                                    && OldBPSelected_bonus.get(policyId).get(set).get(String.valueOf(bonus_product_id)).get("provided_qty") == null
                                                                    )
                                                    )
                                                            ||
                                                            (
                                                                    OldBPSelected_bonus.get(policyId).get(set).get(String.valueOf(bonus_product_id)) != null
                                                                            && Double.valueOf(OldBPSelected_bonus.get(policyId).get(set).get(String.valueOf(bonus_product_id)).get("provided_qty")).equals(Double.valueOf(bonus_qty))
                                                            )
                                            )

                            ) {
                                if (
                                        OldBPSelected_bonus.get(policyId).get(set).get(String.valueOf(bonus_product_id)) != null
                                                && OldBPSelected_bonus.get(policyId).get(set).get(String.valueOf(bonus_product_id)).get("qty") != null
                                                && Double.valueOf(OldBPSelected_bonus.get(policyId).get(set).get(String.valueOf(bonus_product_id)).get("qty")) > 0.0
                                ) {
                                    bonus_value = Double.valueOf(OldBPSelected_bonus.get(policyId).get(set).get(String.valueOf(bonus_product_id)).get("qty"));
                                    selected = "true";
                                    Log.e("bonus_value", bonus_value.toString());
                                } else {
                                    bonus_value = 0.0;
                                    selected = "false";
                                }
                            } else {
                                if (stockQty > 0 && provide_qty != bonusqty) {
                                    if (stockQty <= (bonusqty - provide_qty)) {
                                        bonus_value = Double.parseDouble(ConvertDisToBonusMeasurement(
                                                policyBonusProductArrList.get(0).getBonus_product_id(),
                                                String.valueOf(stockQty), mesurement_unit_id));
                                        provide_qty += stockQty;
                                    } else if (stockQty > (bonusqty - provide_qty)) {
                                        bonus_value = Double.parseDouble(ConvertDisToBonusMeasurement(
                                                policyBonusProductArrList.get(0).getBonus_product_id(),
                                                String.valueOf((bonusqty - provide_qty)), mesurement_unit_id));
                                        provide_qty += (bonusqty - provide_qty);
                                    }
                                    selected = "true";
                                }
                            }


                            cursor1.close();
                        }
                    }
                    Log.e("bonus_value_or", bonus_value + "");
                    HashMap<String, String> map = new HashMap<>();

                    map.put("product_id", policyBonusProductArrList.get(0).getBonus_product_id());
                    map.put("policy_id", policyBonusProductArrList.get(0).getPolicy_id());
                    map.put("set", set);
                    map.put("measurement_unit_id", mesurement_unit_id);
                    map.put("qty", String.valueOf(bonus_value));
                    map.put("provided_qty", String.valueOf(bonus_qty));
                    product_map.put(policyBonusProductArrList.get(0).getBonus_product_id(), map);
                    if (bonus_value > 0) {
                        map.put("item", policyBonusProductArrList.get(0).getProduct_name());
                        map.put("measurement_unit_name", policyBonusProductArrList.get(0).getUnit_name());
                        map.put("policy_type", policyType);
                        BPSelected_product.add(map);
                    }
                    HashMap<String, String> map1 = new HashMap<>();
                    map1.put("item", policyBonusProductArrList.get(0).getProduct_name());
                    map1.put("set", "1");
                    map1.put("measurement_unit_name", policyBonusProductArrList.get(0).getUnit_name());
                    map1.put("quantity", String.valueOf(bonus_value));
                    map1.put("provided_qty", String.valueOf(bonus_qty));
                    map1.put("product_id", policyBonusProductArrList.get(0).getBonus_product_id());
                    map1.put("selected_s", selected);
                    map1.put("editable", selected);
                    map1.put("policy_id", policyBonusProductArrList.get(0).getPolicy_id());
                    map1.put("measurement_unit_id", mesurement_unit_id);
                    map1.put("relation", "OR");
                    bonus_list_view.add(map1);

                }

                Log.i(TAG, "BPbonus_product: " + new Gson().toJson(BPbonus_product));
                Log.i(TAG, "BPbonus_product: " + new Gson().toJson(BPbonus_product_t));

            }
            set_map.put(set, product_map);
            BPSelected_bonus.put(policyId, set_map);
        }

        BPBonusProductView.put(policyId, bonus_list_view);
    }

    public ArrayList<HashMap<String, String>> parseFormula(String str, String policy_id) {

        String[] arrOfStr = str.split(" ");
        String set_relation = "";
        ArrayList<HashMap<String, String>> arrayList = new ArrayList<>();
        Log.e("formula_", str);

        String element = "";
        String relation = "";
        for (int a = 0; a < arrOfStr.length; a++) {
            if (arrOfStr[a].equals("(")) {
                continue;
            } else if (arrOfStr[a].equals(")")) {
                HashMap<String, String> map = new HashMap<>();
                if (relation.length() == 0) {
                    relation = "AND";
                }
                map.put("element", element);
                map.put("relation", relation);
                arrayList.add(map);
                if (a + 1 < arrOfStr.length) {
                    set_relation = arrOfStr[a + 1];
                    a++;
                }
                element = "";
                relation = "";
                continue;
            } else {
                if (arrOfStr[a].matches("-?\\d+(\\.\\d+)?")) {
                    if (element.equals("")) {

                        element += arrOfStr[a];
                        continue;

                    } else {
                        element += "," + arrOfStr[a];
                        continue;
                    }
                } else {
                    relation = arrOfStr[a];
                    // Log.e("formula_", relation);

                    continue;
                }
            }
        }
        if (!element.equals("") && relation.equals("")) {
            relation = "AND";
        }
        if (!element.equals("") && !relation.equals("")) {
            HashMap<String, String> map = new HashMap<>();
            map.put("element", element);
            map.put("relation", relation);
            arrayList.add(map);
        }

        PolicySetRelation.put(policy_id, set_relation);
        TempData.SetRelation = set_relation;

        Log.e("formula_", TempData.SetRelation);
        Log.e("PolicySetRelationmap", PolicySetRelation.toString());
        Log.i(TAG, "formula_: " + new Gson().toJson(arrayList));


        return arrayList;
    }

    private String ConvertDisToBonusMeasurement(String product_id, String quantity, String measurement_unit_id) {
        if (measurement_unit_id == null || measurement_unit_id.equalsIgnoreCase("null")) {
            return quantity;
        }

        Double quantityd = Double.parseDouble(quantity);
        Double measurement_unit_idd = Double.parseDouble(measurement_unit_id);


        Cursor cursor = db.rawQuery("select \n" +
                "\tROUND(((case when ud.qty_in_base is null then 1 else ud.qty_in_base end)*" + quantityd + "),0)\n" +
                "from \n" +
                "products p\n" +
                "left join unit_details ud on ud.product_id=p.product_id and ud.measurement_unit_id=p.sale_unit_id\n" +
                "where \n" +
                "\tp.product_id=" + product_id + "\n" +
                "limit 1");
        Log.e("ConvertCursor", "select \n" +
                "\tROUND(((case when ud.qty_in_base is null then 1 else ud.qty_in_base end)*" + quantityd + "),0)\n" +
                "from \n" +
                "products p\n" +
                "left join unit_details ud on ud.product_id=p.product_id and ud.measurement_unit_id=p.sale_unit_id\n" +
                "where \n" +
                "\tp.product_id=" + product_id + "\n" +
                "limit 1");
        cursor.moveToFirst();

        if (cursor.getCount() > 0 && cursor != null) {

            quantityd = cursor.getDouble(0);
            cursor.close();
            Log.e("quantityd*", quantityd + "");
            Cursor cursor1 = db.rawQuery("select \n" +
                    "\tprintf('%.2f'," + quantityd + "/(case when ud.qty_in_base is null then 1 else ud.qty_in_base end))\n" +
                    "from \n" +
                    "products p\n" +
                    "left join unit_details ud on ud.product_id=p.product_id and ud.measurement_unit_id=" + measurement_unit_id + "\n" +
                    "where \n" +
                    "\tp.product_id==" + product_id + "\n" +
                    "limit 1");
            Log.e("ConvertCursor1", "select \n" +
                    "\tprintf('%.2f'," + quantityd + "/(case when ud.qty_in_base is null then 1 else ud.qty_in_base end))\n" +
                    "from \n" +
                    "products p\n" +
                    "left join unit_details ud on ud.product_id=p.product_id and ud.measurement_unit_id=" + measurement_unit_id + "\n" +
                    "where \n" +
                    "\tp.product_id==" + product_id + "\n" +
                    "limit 1");
            cursor1.moveToFirst();

            if (cursor1.getCount() > 0 && cursor1 != null) {

                quantityd = cursor1.getDouble(0);
                quantityd = Double.parseDouble(ParentActivity.SpecialroundTwoDecimals(quantityd + ""));
                Log.e("quantityd/", quantityd + "");
            }

            cursor1.close();

        }
        return quantityd + "";


    }

    private double chekVanstock(String product_id) {
        double stockqty = 0.00;
        String stockQtyquey = "SELECT SUM(quantity) as quantity FROM  van_stocks WHERE product_id='" + product_id + "'";
        Log.e("STOCK_QUERY:", stockQtyquey);

        Cursor cursor1 = db.rawQuery(stockQtyquey, "Bonus_product_Policy7");
        if (cursor1 != null) {
            if (cursor1.moveToFirst()) {
                stockqty = cursor1.getDouble(0) - Double.parseDouble(getPreference(product_id));
                return stockqty;
            }
        } else {
            return stockqty;
        }
        return stockqty;
    }

    public ArrayList<String> SpecialGroup_ID_List() {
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
        Cursor cursor = db.rawQuery(query2);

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

    public ArrayList<GSOPrice> GSOPriceList(String product_id, String minQty, String str) {
        if (Double.valueOf(minQty) < 1.0) {
            minQty = "1.0";
        }
        ArrayList<GSOPrice> pricessArrayList = new ArrayList<GSOPrice>();
//        pc.effective_date <='" + memodate + "' and
        String query2 = "select \n" +
                "pc.slab_id,\n" +
                "pc.effective_date,\n" +
                "pc.min_quantity,\n" +
                "pc.price,\n" +
                "pc_for_special.reference_id as special_group_id,\n" +
                "pc_for_special.price as special_price,\n" +
                "pc_for_outlet_category.reference_id as outlet_category_id,\n" +
                "pc_for_outlet_category.price as outlet_category_price\n" +
                "from product_combinations pc \n" +
                "inner join (select effective_date from product_prices where product_id=" + product_id + " and effective_date <='" + memodate + "' order by effective_date desc,_id desc limit 1) pp on pp.effective_date=pc.effective_date\n" +
                "left join product_price_other_for_slabs_v2  pc_for_special on pc_for_special.product_combination_id=pc.slab_id and pc_for_special.type=1 and pc_for_special.reference_id in (" + str + ")\n" +
                "left join product_price_other_for_slabs_v2 pc_for_outlet_category on pc_for_outlet_category.product_combination_id=pc.slab_id and pc_for_outlet_category.type=2 and pc_for_outlet_category.reference_id=" + TempData.OutletCatagoryID + "\n" + "\n" +
                "where pc.min_quantity <=" + minQty + " and pc.product_id=" + product_id + "\n" + "\n" +
                "order by pc.effective_date desc,pc.min_quantity desc,pc_for_special.reference_id desc,pc_for_outlet_category.reference_id desc\n" +
                "limit 1";

        Log.e("SG_ID_QUERY:", query2);
        Cursor cursor = db.rawQuery(query2);

        try {
            // looping through all rows and adding to list
            if (cursor.moveToFirst()) {
                do {
                    GSOPrice gsoPrice = new GSOPrice();
                    gsoPrice.setSlab_id(cursor.getString(0));

                    gsoPrice.setPriceSlabEffectiveDate(cursor.getString(1));
                    gsoPrice.setMin_quantity(cursor.getString(2));
                    gsoPrice.setPrice(cursor.getString(3));
                    if (cursor.getString(4) != null) {
                        gsoPrice.setSpecial_group_id(cursor.getString(4));
                    } else {
                        gsoPrice.setSpecial_group_id("0");
                    }
                    gsoPrice.setSpecial_price(cursor.getString(5));
                    if (cursor.getString(6) != null) {
                        gsoPrice.setOutlet_category_id(cursor.getString(6));
                    } else {
                        gsoPrice.setOutlet_category_id("0");
                    }
                    gsoPrice.setOutlet_category_price(cursor.getString(7));

                    // Adding price to list
                    pricessArrayList.add(gsoPrice);
                } while (cursor.moveToNext());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        // return contact list
        Log.e("arraylist", pricessArrayList.get(0).getPrice());
        return pricessArrayList;
    }

    public ArrayList<CombinationPrices> CombinationPriceList(String product_id, String createFor, String ReferenceId, String memDate, String priceSlabEffectiveDate) {

        ArrayList<CombinationPrices> combinePricesArrayList = new ArrayList<CombinationPrices>();
        String query2 = "select \n" +
                "\tpcl._id,\n" +
                "\tpcl.effective_date,\n" +
                "\tpcl.combined_qty\n" +
                "from \n" +
                "product_combination_list pcl\n" +
                "inner join Product_combination_list_details_v2 pcld on pcl._id=pcld.combination_id\n" +
                "inner join product_combinations pc on pc.min_quantity=pcl.combined_qty and pc.effective_date='" + priceSlabEffectiveDate + "'\n" +
                "inner join (\n" +
                "\t\tselect\n" +
                "\t\t\tpcl.combined_qty,\n" +
                "\t\t\tmax(pcl.effective_date) as effective_date\n" +
                "\t\tfrom \n" +
                "\t\tproduct_combination_list pcl\n" +
                "\t\tinner join Product_combination_list_details_v2 pcld on pcl._id=pcld.combination_id\n" +
                "\t\tinner join product_combinations pc on pc.min_quantity=pcl.combined_qty and pc.effective_date='" + priceSlabEffectiveDate + "'\n" +
                "\t\twhere\n" +
                "\t\t\tpcl.effective_date <='" + memDate + "'\n" +
                "\t\t\tand pcld.product_id=" + product_id + "\n" +
                "\t\tgroup by\n" +
                "\t\t\tpcl.combined_qty\n" +
                "\t) mes on mes.combined_qty=pcl.combined_qty and mes.effective_date=pcl.effective_date\n" +
                "where\n" +
                "\tpcl.effective_date <='" + memDate + "'\n" +
                "\tand pcld.product_id=" + product_id + "\n" +
                "group by \n" +
                "\tpcl._id,\n" +
                "\tpcl.effective_date,\n" +
                "\tpcl.combined_qty\n" +
                "order by\n" +
                "\tpcl.combined_qty desc";

        Log.e("SG_ID_com_QUERY:", query2);
        Cursor cursor = db.rawQuery(query2);

        // looping through all rows and adding to list
        if (cursor.moveToFirst()) {
            do {
                CombinationPrices comPrice = new CombinationPrices();
                comPrice.set_id(cursor.getString(0));
                comPrice.setEffective_date(cursor.getString(1));
                comPrice.setCombinedQty(cursor.getString(2));

                Log.e("min_qty", comPrice.getCombinedQty());

                // Adding price to list
                combinePricesArrayList.add(comPrice);
            } while (cursor.moveToNext());
        }
        // return contact list
        return combinePricesArrayList;
    }

    public ArrayList<CombinationProductDetails> CombinationProductList(String combination_id, Double combined_qty, String createFor, String reference_id, String memo_date) {

        String extra_field = "";
        String join = "";

        if (createFor.equals("4")) {
            extra_field += ", ppos.price as category_price";
            join += "inner join product_price_other_for_slabs_v2 ppos on ppos.product_combination_id=pc.slab_id and ppos.type=2 and ppos.reference_id=" + reference_id;
        } else if (createFor.equals("6")) {
            extra_field += ", ppos.price as special_price";
            join += "inner join product_price_other_for_slabs_v2 ppos on ppos.product_combination_id=pc.slab_id and ppos.type=1 and ppos.reference_id=" + reference_id;
        }

        ArrayList<CombinationProductDetails> combineDetailsArrayList = new ArrayList<CombinationProductDetails>();
        String query2 = "select \n" +
                "\tpcl.product_id,\n" +
                "\t pc.slab_id as product_combination_id,\n" +
                "\tpc.price\n" +
                extra_field +
                "\nfrom \n" +
                "Product_combination_list_details_v2 pcl\n" +
                "inner join product_combinations pc on pc.product_id=pcl.product_id and pc.min_quantity=" + combined_qty + "\n" +
                "inner join (select product_id,max(effective_date) as effective_date from product_prices where effective_date <='" + memo_date + "'  group by product_id) pp on pp.product_id=pc.product_id and pp.effective_date=pc.effective_date \n" +
                join +
                "\nwhere \n" +
                "\tpcl.combination_id=" + combination_id + "\n" +
                "\t\n" +
                "group by\n" +
                "\tpcl.product_id,\n" +
                "\tpcl.product_combination_id,\n" +
                "\tpc.price";

        Log.e("query_com_details:", query2);
        Cursor cursor = db.rawQuery(query2);

        // looping through all rows and adding to list
        if (cursor.moveToFirst()) {
            do {
                CombinationProductDetails comPrice = new CombinationProductDetails();
                comPrice.setProducct_id(cursor.getString(0));
                comPrice.setProduct_com_id(cursor.getString(1));
                comPrice.setPrice(cursor.getString(2));
                if (createFor.equals("6")) {
                    comPrice.setSpecial_price(cursor.getString(3));
                } else if (createFor.equals("4")) {
                    comPrice.setCategory_price(cursor.getString(3));
                }
                Log.e("price", comPrice.getPrice());

                // Adding price to list
                combineDetailsArrayList.add(comPrice);
            } while (cursor.moveToNext());
        }
        // return contact list
        return combineDetailsArrayList;
    }

    //----------Bonus policy------------------------------------------------------------------------

    public ArrayList<PolicyID> getPolicy_ID_List(String specialGroupId, String rootProductId) {

        ArrayList<PolicyID> policyIDSArrayList = new ArrayList<>();
        String query2 = "select \n" +
                " pt.policy_id,\n" +
                " pt.policy_name,\n" +
                " pt.start_date,\n" +
                " pt.end_date \n" +
                "from Policy_Table pt\n" +
                "inner join policy_root_product prp on pt.policy_id=prp.policy_id\n" +
                "left join Bonus_Eligible_Group beg on beg.policy_id=pt.policy_id\n" +
                "left join Bonus_Eligible_Outlets beo on beo.group_id=beg.outle_group_id and beo.outlet_id= '" + outlet_ID + "' \n" + "\n" +
                "left join Bonus_Eligible_Outlet_Categories beoc on beoc.policy_id=pt.policy_id and beoc.category_id=" + TempData.OutletCatagoryID + "\n" + "\n" +
                "left join DiscountBonusPolicyToSpecialGroupSo spg on spg.discount_bonus_policy_id=pt.policy_id and spg.reffrence_id in (" + specialGroupId + ")\n" +
                "where\n" +
                "'" + memodate + "' between pt.start_date and pt.end_date\n" +
                " and prp.root_product_id in (" + rootProductId + ")\n" +
                " and (beo._id is not null or beoc._id is not null or spg.id is not null)\n" +
                "group by \n" +
                "pt.policy_id,\n" +
                "pt.policy_name,\n" +
                "pt.start_date,\n" +
                "pt.end_date";

        Log.e("POLICY_ID_QUERY:", query2);
        Cursor cursor = db.rawQuery(query2);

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

    public ArrayList<PolicyProduct> getPolicy_Product_List(String policyIds) {

        ArrayList<PolicyProduct> policyProductsArrayList = new ArrayList<PolicyProduct>();
        String query2 = "select\n" +
                "policy_id,\n" +
                "root_product_id\n" +
                "from policy_root_product \n" +
                "where policy_id in (" + policyIds + ")\n" +
                "order by policy_id";

        Log.e("POLICY_PRODUCT_QUERY:", query2);
        Cursor cursor = db.rawQuery(query2);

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

    public ArrayList<PolicyWiseSlab> getPolicy_Wise_Slab_List(String policyId, String minQty) {

        ArrayList<PolicyWiseSlab> policyWiseSlabsArrayList = new ArrayList<PolicyWiseSlab>();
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
                "policy_id=" + policyId + "\n" + "\n" +
                "and min_qty <=" + minQty + "\n" + "\n" +
                "order by min_qty desc";

        Log.e("POLICY_SLAB_QUERY:", query2);
        Cursor cursor = db.rawQuery(query2);

        // looping through all rows and adding to list
        if (cursor.moveToFirst()) {
            do {
                PolicyWiseSlab policyWiseSlab = new PolicyWiseSlab();
                policyWiseSlab.setPolicy_id(cursor.getString(0));
                policyWiseSlab.setOption_id(cursor.getString(1));
                policyWiseSlab.setMin_qty(cursor.getString(2));
                policyWiseSlab.setPolicy_type(cursor.getString(3));
                policyWiseSlab.setDiscount_amt(cursor.getString(4));
                policyWiseSlab.setDiscount_type(cursor.getString(5));
                policyWiseSlab.setMin_memo_val(cursor.getString(6));
                policyWiseSlab.setFormula(cursor.getString(7));

                Log.e("root_product_slab_cur", policyWiseSlab.getPolicy_id());

                // Adding policy wise slab to list
                policyWiseSlabsArrayList.add(policyWiseSlab);
            } while (cursor.moveToNext());
        }
        // return policy product list
        return policyWiseSlabsArrayList;
    }

    public ArrayList<ExclusionOutlet> getExclusion_Outlet_List(String policyId) {

        ArrayList<ExclusionOutlet> exclusionOutletsArrayList = new ArrayList<ExclusionOutlet>();
        String query2 = "select * from DiscountBonusPolicyToExcludingOutletGroupSo \n" +
                "where \n" +
                "discount_bonus_policy_id=" + policyId;

        Log.e("Outlet_Exclusion_QUERY:", query2);
        Cursor cursor = db.rawQuery(query2);

        // looping through all rows and adding to list
        if (cursor.moveToFirst()) {
            do {
                ExclusionOutlet exclusionOutlet = new ExclusionOutlet();
                exclusionOutlet.setId(cursor.getString(0));
                exclusionOutlet.setDis_bonus_policy_id(cursor.getString(1));
                exclusionOutlet.setFor_so_Sr(cursor.getString(2));
                exclusionOutlet.setCreate_for(cursor.getString(3));
                exclusionOutlet.setReference_id(cursor.getString(4));
                exclusionOutlet.setUpdated_at(cursor.getString(5));

                Log.e("ex_outlet_id", exclusionOutlet.getDis_bonus_policy_id());

                // Adding exclusion outlet to list
                exclusionOutletsArrayList.add(exclusionOutlet);
            } while (cursor.moveToNext());
        }
        // return exclusion product list
        return exclusionOutletsArrayList;
    }


    public ArrayList<ExclusionProduct> getExclusion_Product_List(String policyId) {

        ArrayList<ExclusionProduct> exclusionProductsArrayList = new ArrayList<ExclusionProduct>();
        String query2 = "select * from DiscountBonusPolicyOptionExclusionProduct \n" +
                "where \n" +
                "discount_bonus_policy_option_id=" + policyId;

        Log.e("Exclusion_QUERY:", query2);
        Cursor cursor = db.rawQuery(query2);

        // looping through all rows and adding to list
        if (cursor.moveToFirst()) {
            do {
                ExclusionProduct exclusionProduct = new ExclusionProduct();
                exclusionProduct.setId(cursor.getString(0));
                exclusionProduct.setDis_bonus_policy_id(cursor.getString(1));
                exclusionProduct.setDis_bonus_policy_option_id(cursor.getString(2));
                exclusionProduct.setProduct_id(cursor.getString(3));
                exclusionProduct.setMin_qty(cursor.getString(4));
                exclusionProduct.setUpdated_at(cursor.getString(5));

                Log.e("ex_bonus_id_cur", exclusionProduct.getDis_bonus_policy_id());

                // Adding exclusion product to list
                exclusionProductsArrayList.add(exclusionProduct);
            } while (cursor.moveToNext());
        }
        // return exclusion product list
        return exclusionProductsArrayList;
    }


    public ArrayList<ExclusionProduct> getInclusion_Product_List(String policyId) {

        ArrayList<ExclusionProduct> inclusionProductsArrayList = new ArrayList<ExclusionProduct>();
        String query2 = "select * from DiscountBonusPolicyOptioninclusionProduct \n" +
                "where \n" +
                "discount_bonus_policy_option_id=" + policyId;

        Log.e("Inclusion_QUERY:", query2);

        Cursor cursor = db.rawQuery(query2);

        // looping through all rows and adding to list
        if (cursor.moveToFirst()) {
            do {
                ExclusionProduct inclusionProduct = new ExclusionProduct();
                inclusionProduct.setId(cursor.getString(0));
                inclusionProduct.setDis_bonus_policy_id(cursor.getString(1));
                inclusionProduct.setDis_bonus_policy_option_id(cursor.getString(2));
                inclusionProduct.setProduct_id(cursor.getString(3));
                inclusionProduct.setMin_qty(cursor.getString(4));
                inclusionProduct.setUpdated_at(cursor.getString(5));

                Log.e("in_bonus_product_id_cur", inclusionProduct.getProduct_id());

                // Adding exclusion product to list
                inclusionProductsArrayList.add(inclusionProduct);
            } while (cursor.moveToNext());
        }
        // return exclusion product list
        return inclusionProductsArrayList;
    }

    public ArrayList<PolicyBonusProduct> getBonusProductList(String optionId) {

        ArrayList<PolicyBonusProduct> policyBonusProductsArrayList = new ArrayList<PolicyBonusProduct>();
        String query2 = "select \n" +
                "\tpbp.policy_id,\n" +
                "\tpbp.option_id,\n" +
                "\tpbp.bonus_product_id,\n" +
                "\tpbp.bonus_qty,\n" +
                "\tpbp.unit_id\n" +
                "from  policy_bonus_product  pbp\n" +
                "\n" +
                "where option_id=" + optionId;

        Log.e("policy_Bonus_Query:", query2);
        Cursor cursor = db.rawQuery(query2);

        // looping through all rows and adding to list
        if (cursor.moveToFirst()) {
            do {
                PolicyBonusProduct policyBonusProduct = new PolicyBonusProduct();
                policyBonusProduct.setPolicy_id(cursor.getString(0));
                policyBonusProduct.setOption_id(cursor.getString(1));
                policyBonusProduct.setBonus_product_id(cursor.getString(2));
                policyBonusProduct.setBonus_qty(cursor.getString(3));
                policyBonusProduct.setUnit_id(cursor.getString(4));

                Log.e("policyBonusProduct", policyBonusProduct.getBonus_product_id());

                // Adding bonus product to list
                policyBonusProductsArrayList.add(policyBonusProduct);
            } while (cursor.moveToNext());
        }
        // return bonus product list
        return policyBonusProductsArrayList;
    }

    @Override
    public int getCount() {
        return itemListContent.size();
    }

    @Override
    public Object getItem(int position) {
        return null;
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    public View getView(final int position, View convertView, ViewGroup parent) {

        T = position;
        returnContent = itemListContent;

        // Declare Variables
        View view2 = LayoutInflater.from(parent.getContext()).inflate(R.layout.sales_order_details_row, null);

        NameTv = view2.findViewById(R.id.ProductNametxt);
        UPrice = view2.findViewById(R.id.U_Pricetxt);
        TPrice = view2.findViewById(R.id.T_Pricetxt);
        Tvat = view2.findViewById(R.id.T_Vattxt);
        QuantityEd = view2.findViewById(R.id.QuantityEdTxt);
        ActionBtn = view2.findViewById(R.id.ActionBtn);

        HashMap<String, String> mapContent = new HashMap<String, String>();
        mapContent = itemListContent.get(position);
        product_name = mapContent.get("product_name");
        Quantity = mapContent.get("quantity");
        Log.e("mapContent_qty", Quantity);

        product_id = mapContent.get("product_id");
        vat = mapContent.get("vat");

        try {
            Log.e("vatoutput", vat);
        } catch (Exception e) {
            e.printStackTrace();
        }

        has_combination = mapContent.get("has_combination");
        general_price = mapContent.get("general_price");
        Log.e("general_price", "....." + general_price);

        String is_bonus = mapContent.get("is_bonus");

        Log.e("valuse", product_id + "isbonus" + is_bonus);
        UPrice.setEnabled(is_bonus.equalsIgnoreCase("0"));

        if (!Quantity.equals("")) {

            if (general_price == null) {
                NameTv.setText(product_name);
                QuantityEd.setText(Quantity);

            } else {
                Double _generalPrice = Double.parseDouble(general_price);
                Double _Quantity = Double.parseDouble(Quantity);
                Double T_Price = _generalPrice * _Quantity;

                NameTv.setText(product_name);
                if (Quantity.equalsIgnoreCase("0")) {
                    QuantityEd.setText("");
                    UPrice.setText(String.valueOf(((ParentActivity) context).roundTwoDecimals(Double.parseDouble("0.00"))));

                } else {
                    Log.e("UPrice product_id: ", "" + getPreference("up" + itemListContent.get(position).get("product_id")));
                    Log.e("SalesUPrice: ", TempData.SalesUPricePosition);

                    if (getPreference("up" + itemListContent.get(position).get("product_id")).equalsIgnoreCase("0")) {
                        UPrice.setText(String.valueOf(((ParentActivity) context).roundTwoDecimals(Double.parseDouble(general_price))));

                    } else if (getPreference("up" + itemListContent.get(position).get("product_id")).equalsIgnoreCase("")) {
                        UPrice.setText(String.valueOf(((ParentActivity) context).roundTwoDecimals(Double.parseDouble(general_price))));

                    } else {
                        UPrice.setText(String.valueOf(((ParentActivity) context).roundTwoDecimals(Double.parseDouble(getPreference("up" + itemListContent.get(position).get("product_id"))))));
                        T_Price = Double.parseDouble(getPreference("up" + itemListContent.get(position).get("product_id"))) * _Quantity;
                    }

                    QuantityEd.setText(Quantity);
                }

                Log.e("SCROLLING PRICE:", "......." + T_Price);
                Log.e("Valuettt :", getPreference("up" + mapContent.get("product_id")) + "   n");

                try {
                    TPrice.setText(String.valueOf(((ParentActivity) context).roundTwoDecimals(Double.parseDouble("" + T_Price))));
                    if (!vat.equalsIgnoreCase("null")) {
                        Tvat.setText(roundTwoDecimal(Double.parseDouble(vat)) + "%");
                    } else {
                        Tvat.setText((Double.parseDouble("0")) + "%");
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }

                if (TempData.editMemo.equalsIgnoreCase("true")) { // if memo in edit moad then & open  price applied then open price will show from memo
                    Log.e("Valuettt", getPreference("up" + mapContent.get("product_id")));
                    if (getPreference("up" + itemListContent.get(position).get("product_id")).equalsIgnoreCase("0")) {
                        Log.e("Value", getPreference("up" + mapContent.get("product_id")));
                        UPrice.setText(String.valueOf(((ParentActivity) context).roundTwoDecimals(Double.parseDouble(general_price))));

                    } else {
                        UPrice.setText(String.valueOf(((ParentActivity) context).roundTwoDecimals(Double.parseDouble(getPreference("up" + mapContent.get("product_id"))))));
                    }
                }

            }

        }

        // TODO Auto-generated method stub
        QuantityEd.addTextChangedListener(new TextWatcher() {
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

            }

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count,
                                          int after) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                // TODO Auto-generated method stub
                Log.e("AFTER:", s.toString());
                Quantity = s.toString();

                if (s.toString().length() == 0) {
                    itemListContent.get(position).put("quantity", "0");
                    String query = "UPDATE product_boolean_table SET quantity = " + "'" + s.toString() + "'" + " WHERE product_id = " + "'" + itemListContent.get(position).get("product_id") + "'" + " AND outlet_id='" + outlet_ID + "'";
                    db.excQuery(query);
                    Log.e("QUERY", query);

                    policyArrayList.clear();

                    UpdatePrice1();

                } else {
                    if (isDouble(s.toString())) {
                        Cursor c = db.rawQuery("SELECT quantity  FROM van_stocks WHERE  product_id = '" + itemListContent.get(position).get("product_id") + "' and so_id='" + SO_ID + "'");
                        Log.e(".......COUNT:", "" + c.getCount());
                        Log.e(".......QUERY:", "SELECT product_quantity  FROM product_for_add_vehicle_table WHERE  product_id = '" + itemListContent.get(position).get("product_id") + "' and so_id='" + SO_ID + "'");
                        String Quantity = s.toString();
                        double giventQty = Double.parseDouble(Quantity);
                        double stockqty = 0;

                        if (c != null) {
                            if (c.moveToFirst()) {
                                do {
                                    stockqty = stockqty + Double.parseDouble(c.getString(0));
                                    Log.e("vanqty", "" + stockqty);
                                } while (c.moveToNext());
                            }
                        }
                        c.close();

                        if (TempData.editMemo.equalsIgnoreCase("true")) {
                            Cursor c1 = db.rawQuery("SELECT quantity  FROM memo_details WHERE  product_id = '" + itemListContent.get(position).get("product_id") + "' AND memo_no='" + TempData.SalesMemoNo + "'" + " And price > 0");
                            if (c1 != null) {
                                if (c1.moveToFirst()) {
                                    do {
                                        stockqty = stockqty + Double.parseDouble(c1.getString(0));
                                    } while (c1.moveToNext());
                                }
                            }
                            c1.close();
                        }


                        String QUANTITY = "";
                        if (giventQty > stockqty) {
                            QUANTITY = "" + stockqty;
                            Toast.makeText(context, "Stoct limit of this product " + stockqty, Toast.LENGTH_LONG).show();

                        } else {
                            QUANTITY = "" + giventQty;

                        }

                        Log.e("quantity..........", "" + QUANTITY);
                        Log.e("QuantityEd quantity: ", "" + QuantityEd.getText().toString());

                        String query = "UPDATE product_boolean_table SET quantity = " + "'" + QUANTITY + "'" + " WHERE product_id = " + "'" + itemListContent.get(position).get("product_id") + "'" + " AND outlet_id='" + outlet_ID + "'";
                        Log.e("QUERY", query);
                        db.excQuery(query);
                        itemListContent.get(position).put("quantity", QUANTITY);

                        policyArrayList.clear();

                        UpdatePrice1();

                    } else {
                        Toast.makeText(context, "Please enter correct number format!", Toast.LENGTH_LONG).show();
                        QuantityEd.setText("");
                    }
                }
            }
        });


        // TODO Auto-generated method stub
        UPrice.addTextChangedListener(new TextWatcher() {
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                if (s.toString().equals(".")) {

                }

                // TODO Auto-generated method stub
                Log.e("AFTER:", s.toString());
                Log.e("Position Logg:", "" + position);

                //assign position string value to a temp variable
                TempData.SalesUPricePosition = "" + position;

                TempData.SalesUPrice = "" + s.toString();

                savePreference("up" + itemListContent.get(position).get("product_id"), s.toString());

                Log.e("test114", s.toString());
                Log.e("product_id_Position", itemListContent.get(position).get("product_id"));
                Log.e("product_id_Sales", getPreference(itemListContent.get(position).get("product_id")));

                if (s.toString().length() == 0) {
                    UpdatePrice1();

                } else {
                    if (isDouble(s.toString())) {
                        HashMap<String, String> mapContent = new HashMap<String, String>();
                        mapContent = itemListContent.get(position);
                        //product_name= mapContent.get("product_name");
                        String Quantity = mapContent.get("quantity");
                        double giventQty = Double.parseDouble(Quantity);
                        double stockqty = 0;
                        String QUANTITY = "";
                        QUANTITY = "" + giventQty;
                        Log.e("quantity..........", "" + QUANTITY);
                        policyArrayList.clear();

                        UpdatePrice1();

                    } else {
                        Toast.makeText(context, "Please enter correct number format!", Toast.LENGTH_LONG).show();
                        QuantityEd.setText("");
                    }
                }
            }
        });

        ActionBtn.setOnClickListener(v -> {
            // TODO Auto-generated method stub

            Log.e("positionclick", position + " size " + itemListContent.size());
            db.excQuery("UPDATE product_boolean_table SET boolean = " + "'" + "false" + "'" + ", quantity=" + "'" + "" + "'" + " WHERE product_id = " + "'" + itemListContent.get(position).get("product_id") + "'" + "and so_id=" + "'" + SO_ID + "' AND outlet_id='" + outlet_ID + "'");
            Toast.makeText(context, "Product has deleted successfully", Toast.LENGTH_LONG).show();

            Log.e("ProductID_FromPosition", itemListContent.get(position).get("product_id"));

            savePreference(itemListContent.get(position).get("product_id"), "0.0");
            savePreference("up" + itemListContent.get(position).get("product_id"), "0");

            itemListContent.remove(position);
            notifyDataSetChanged();
            policyArrayList.clear();

            BPbonus_product_t.clear();

            UpdatePrice1();

        });

        etPayment.addTextChangedListener(new TextWatcher() {

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count,
                                          int after) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                // TODO Auto-generated method stub

                double paymentAmunt = 0.0;
                double totalAmount = 0.0;
                totalAmount = Double.parseDouble(netpayable.getText().toString());
                Log.e("-------------", "~~~~~~s.toString().length()~~~~~~" + s.toString().length());

                if (!s.toString().equalsIgnoreCase(".")) {
                    if (s.toString().length() != 0) {
                        paymentAmunt = Double.parseDouble(s.toString());
                        if (paymentAmunt > totalAmount) {
                            txtDueChanged.setText("Change:");
                            txtCredit.setText(String.valueOf(paymentAmunt - totalAmount));
                        } else {
                            txtDueChanged.setText("Due:");
                            txtCredit.setText(String.valueOf(totalAmount - paymentAmunt));
                        }
                    }
                }
            }
        });

        return view2;
    }

    public boolean isDouble(String value) {
        try {
            Double.parseDouble(value);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }


    //---------------------------------------------------------Bonus related code-------------------------------------------------------------------------------------------

    private boolean checkEligiblity(String salesMemoNo) {
        boolean flag = true;

        Cursor cursor = db.rawQuery("select product_id,quantity, Unit_id from memo_details where memo_no='" + salesMemoNo + "' and product_type='0'");
        cursor.moveToFirst();
        if (cursor != null && cursor.getCount() > 0) {

            do {

                if (cursor.getDouble(1) != Double.parseDouble(getPreference(cursor.getString(0)))) {

                    return false;
                }

            } while (cursor.moveToNext());

        }
        cursor.close();

        Cursor cursor1 = db.rawQuery("select count(_id) from memo_details where memo_no='" + salesMemoNo + "' and product_type='0'");
        Cursor cursor2 = db.rawQuery("select count(_id) from product_boolean_table where outlet_id='" + TempData.OutletID + "' and boolean='true'", "cursor2");
        cursor2.moveToFirst();
        cursor1.moveToFirst();
        if (cursor1 != null && cursor2 != null) {
            Log.e("check123", cursor2.getInt(0) + " " + cursor1.getInt(0));
            if (cursor2.getInt(0) != cursor1.getInt(0)) {
                return false;
            }
        }

        return flag;

    }

    private String getProductName(String bonus_product_id) {
        Cursor cursor = null;
        try {
            String pname = "";
            String productsquery = "SELECT product_id,product_name FROM  products WHERE product_id='" + bonus_product_id + "' limit 1";
            Log.e("STOCK QUERY:", productsquery);
            cursor = db.rawQuery(productsquery, "Bonus_product_Policy8");
            cursor.moveToFirst();
            if (cursor != null && cursor.getCount() > 0) {
                pname = cursor.getString(1);
                cursor.close();
                return pname;
            }

            cursor.close();
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            cursor.close();
        }

        return "unDefine";
    }

    public static String removeDuplicates(String txt, String splitterRegex) {
        List<String> values = new ArrayList<String>();
        String[] splitted = txt.split(splitterRegex);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < splitted.length; ++i) {
            if (!values.contains(splitted[i])) {
                values.add(splitted[i]);
                sb.append('-');
                sb.append(splitted[i]);
            }
        }
        return sb.substring(1);
    }

    private void setBPProductBonus() {
        String bonusString = "";

        Log.e("BPbonus_product_e", new Gson().toJson(BPSelected_product));

        for (int i = 0; i < BPSelected_product.size(); i++) {
            bonusString = bonusString + BPSelected_product.get(i).get("item") + "(" + BPSelected_product.get(i).get("qty") + " " + BPSelected_product.get(i).get("measurement_unit_name") + ")";

            if (i != BPSelected_product.size() - 1)
                bonusString = bonusString + ",";
        }

        if (bonusString.length() > 0) {

            Log.e("bonusStringT__", bonusString);
            txtBonusPolicy.setVisibility(View.VISIBLE);
            txtBonusPolicy.setText(bonusString);
        } else {
            txtBonusPolicy.setText("");
            discount_details.setVisibility(View.VISIBLE);
        }

       /*  if (TempData.editMemo.equalsIgnoreCase("true")){
            txtBonusPolicy.setVisibility(View.VISIBLE);
            txtBonusPolicy.setText(TempBonus);
        }*/

    }

    private String getDiscountText(String s, String discount) {
        String line = "";
        String productsquery = "SELECT product_id,product_name FROM  products WHERE product_id='" + s + "' limit 1";
        Log.e("STOCK_QUERY:", productsquery + " " + discount);
        Cursor cursor = db.rawQuery(productsquery, "Bonus_product_Policy8");
        cursor.moveToFirst();
        if (cursor != null && cursor.getCount() > 0) {

            line = cursor.getString(1) + "(" + discount + "),";
        }
        cursor.close();
        return line;
    }


    private void messionFailed(String policy_id) {
        Log.e("mission_failed", policy_id);
        db.excQuery("delete from policy_product_Option_temp where policy_id ='" + policy_id + "'");

    }

    private String ConvertToDispencer(String product_id, String quantity, String measurement_unit_id) {
        if (measurement_unit_id == null || measurement_unit_id.equalsIgnoreCase("null")) {
            return quantity;
        }

        String saleunit_id = getsaleUnit(product_id);
        Double quantityd = Double.parseDouble(quantity);
        Double measurement_unit_idd = Double.parseDouble(measurement_unit_id);

        if (measurement_unit_idd == Double.parseDouble(saleunit_id)) {
            return quantity;
        } else {

            Cursor cursor = db.rawQuery("select qty_in_base from unit_details where product_id='" + product_id + "' and measurement_unit_id ='" + measurement_unit_id + "'");

            cursor.moveToFirst();

            if (cursor.getCount() > 0 && cursor != null) {

                quantityd = quantityd * cursor.getDouble(0);
                cursor.close();
                Log.e("quantityd*", quantityd + "");
                Cursor cursor1 = db.rawQuery("select qty_in_base from unit_details where product_id='" + product_id + "' and measurement_unit_id ='" + saleunit_id + "'");

                cursor1.moveToFirst();

                if (cursor1.getCount() > 0 && cursor1 != null) {

                    quantityd = quantityd / cursor1.getDouble(0);
                    quantityd = Double.parseDouble(ParentActivity.SpecialroundTwoDecimals(quantityd + ""));
                    Log.e("quantityd/", quantityd + "");
                } else {
                    return quantity;
                }

                cursor1.close();

            } else {
                Cursor cursor1 = db.rawQuery("select qty_in_base from unit_details where product_id='" + product_id + "' and measurement_unit_id ='" + saleunit_id + "'");

                cursor1.moveToFirst();

                if (cursor1.getCount() > 0 && cursor1 != null) {

                    quantityd = quantityd / cursor1.getDouble(0);
                    quantityd = Double.parseDouble(ParentActivity.SpecialroundTwoDecimals(quantityd + ""));
                    Log.e("quantityd/", quantityd + "");
                }
                cursor1.close();
            }

            cursor.close();

            Log.e("quantityd", quantityd + " pn" + getProductName(product_id));

            return quantityd + "";

        }

    }

    private String getsaleUnit(String product_id) {

        Cursor c = db.rawQuery("select sale_unit_id from products where  product_id='" + product_id + "'");
        c.moveToFirst();
        if (c != null && c.getCount() > 0) {

            return c.getString(0);

        } else
            return "7";

    }

    private String ConvertToAnyUnitFromDispencer(String product_id, String quantity, String measurement_unit_id) {
        if (measurement_unit_id == null || measurement_unit_id.equalsIgnoreCase("null")) {
            return quantity;
        }

        Double quantityd = Double.parseDouble(quantity);
        Double measurement_unit_idd = Double.parseDouble(measurement_unit_id);

        if (measurement_unit_idd == 7) {
            return quantity;
        } else {

            Cursor cursor = db.rawQuery("select qty_in_base from unit_details where product_id='" + product_id + "' and measurement_unit_id ='" + measurement_unit_id + "'");

            cursor.moveToFirst();

            if (cursor.getCount() > 0 && cursor != null) {

                quantityd = quantityd * cursor.getDouble(0);
                cursor.close();
                Log.e("quantityd*", quantityd + "");
                Cursor cursor1 = db.rawQuery("select qty_in_base from unit_details where product_id='" + product_id + "' and measurement_unit_id ='7'");

                cursor1.moveToFirst();

                if (cursor1.getCount() > 0 && cursor1 != null) {

                    quantityd = quantityd / cursor1.getDouble(0);
                    quantityd = Double.parseDouble(ParentActivity.SpecialroundTwoDecimals(quantityd + ""));
                    Log.e("quantityd/", quantityd + "");
                }

                cursor1.close();

            } else {
                Cursor cursor1 = db.rawQuery("select qty_in_base from unit_details where product_id='" + product_id + "' and measurement_unit_id ='7'");

                cursor1.moveToFirst();

                if (cursor1.getCount() > 0 && cursor1 != null) {

                    quantityd = quantityd * cursor1.getDouble(0);
                    quantityd = Double.parseDouble(ParentActivity.SpecialroundTwoDecimals(quantityd + ""));
                    Log.e("quantityd/", quantityd + "");
                    Log.e("quantityd_qty", quantityd + "");

                }
                cursor1.close();
            }

            cursor.close();

            Log.e("quantityd_last", quantityd + " pn" + getProductName(product_id));
            return quantityd + "";

        }


    }


    private String getInBPqty(String bonus_product_id, String policy_id) {
        double qty = 0.00;
        Log.e("InbQtycheckReq", "policy_id :-" + policy_id + " Product_id :-" + bonus_product_id);
        if (BPSelected_product.size() > 0) {
            for (int i = 0; i < BPSelected_product.size(); i++) {
                Log.e("InbQtyCheck", new Gson().toJson(BPSelected_product.get(i)));
                if (
                        !BPSelected_product.get(i).get("policy_id").equals(policy_id)
                                && BPSelected_product.get(i).get("product_id").equals(bonus_product_id)
                ) {
                    qty += Double.parseDouble(
                            ConvertToDispencer(bonus_product_id,
                                    BPSelected_product.get(i).get("qty") + "",
                                    BPSelected_product.get(i).get("measurement_unit_id")
                            )
                    );
                }
            }
        }

        Log.e("getInBPqty", qty + "");
        return qty + "";
    }

    private String getMeasurementUnitName(String mesurement_unit_id) {
        try {
            Cursor c = db.rawQuery("select unit_name from unit where unit_id='" + mesurement_unit_id + "'");
            c.moveToFirst();
            if (c.getCount() > 0) {
                return c.getString(0);
            }
            c.close();
        } catch (Exception e) {
            e.printStackTrace();
        }

        return "Not specified";
    }

    private void checkBonusproductscalculation(HashMap<String, String> map) {
        Log.e("mapDetailstemp", map.toString());

        if (BPbonus_product_temp.size() == 0) {
            Log.e("size_Zero", map.toString());
            BPbonus_product_temp.add(map);
            return;
        } else {
            for (int i = 0; i < BPbonus_product_temp.size(); i++) {
                Log.e("mapdental", map.toString() + " i=" + i);
                Log.e("size_product_id", BPbonus_product_temp.get(i).get("product_id") + "  size " + BPbonus_product_temp.size() + "  " + BPbonus_product_temp.get(i).get("measurement_unit_id") + " " + map.get("quantity"));
                if (BPbonus_product_temp.get(i).get("product_id").equalsIgnoreCase(map.get("product_id")) && BPbonus_product_temp.get(i).get("measurement_unit_id").equalsIgnoreCase(map.get("measurement_unit_id")) && BPbonus_product_temp.get(i).get("policy_id").equalsIgnoreCase(map.get("policy_id"))) {
                    //Log.e("mapdental",map.toString());
                    Log.e("map123", map.get("product_id") + "  BPbonus_product_temp  " + Double.parseDouble(map.get("quantity")) + " " + BPbonus_product_temp.get(i).get("quantity") + " i=" + i);
                    if (BPbonus_product_temp.get(i).get("quantity") != null) {
                        Log.e("map1234", map.get("product_id") + " BPbonus_product_temp  " + (Double.parseDouble(BPbonus_product_temp.get(i).get("quantity")) + Double.parseDouble(map.get("quantity"))) + " i=" + i);
                        BPbonus_product_temp.get(i).put("quantity", (Double.parseDouble(BPbonus_product_temp.get(i).get("quantity")) + Double.parseDouble(map.get("quantity"))) + "");
                    }
                    return;

                } else {
                    if (containbonusProductcal(map)) {
                        BPbonus_product_temp.add(map);
                        return;
                    }

                    Log.e("not_match", map.toString());

                }

            }

        }

    }

    private boolean containbonusProduct(HashMap<String, String> map) {
        Log.e("containbonusProduct", map.toString());
        for (int i = 0; i < BPbonus_product.size(); i++) {
            Log.e("BPbonus_product", BPbonus_product.get(i).toString() + " i=" + i);
            Log.e("size_product_id", BPbonus_product.get(i).get("product_id") + "  size " + BPbonus_product.size() + "  " + BPbonus_product.get(i).get("measurement_unit_id"));
            if (BPbonus_product.get(i).get("product_id").equalsIgnoreCase(map.get("product_id")) && BPbonus_product.get(i).get("measurement_unit_id").equalsIgnoreCase(map.get("measurement_unit_id")) && BPbonus_product.get(i).get("policy_id").equalsIgnoreCase(map.get("policy_id"))) {

                // Log.e("map1", "  BPbonus_product  " + BPbonus_product.get(i).toString());
                //Log.e("map12", "  BPbonus_product  " + (Double.parseDouble(BPbonus_product.get(i).get("quantity")) + Double.parseDouble(map.get("quantity"))));
                //  BPbonus_product.get(i).put("quantity", (Double.parseDouble(BPbonus_product.get(i).get("quantity")) + Double.parseDouble(map.get("quantity"))) + "");
                return false;

            }
        }
        return true;
    }

    private boolean containbonusProductcal(HashMap<String, String> map) {
        for (int i = 0; i < BPbonus_product_temp.size(); i++) {
            Log.e("size_product_id", BPbonus_product_temp.get(i).get("product_id") + "  size " + BPbonus_product_temp.size() + "  " + BPbonus_product_temp.get(i).get("measurement_unit_id"));
            if (BPbonus_product_temp.get(i).get("product_id").equalsIgnoreCase(map.get("product_id")) && BPbonus_product_temp.get(i).get("measurement_unit_id").equalsIgnoreCase(map.get("measurement_unit_id")) && BPbonus_product_temp.get(i).get("policy_id").equalsIgnoreCase(map.get("policy_id"))) {

                // Log.e("map1", "  BPbonus_product  " + BPbonus_product.get(i).toString());
                //Log.e("map12", "  BPbonus_product  " + (Double.parseDouble(BPbonus_product.get(i).get("quantity")) + Double.parseDouble(map.get("quantity"))));
                //  BPbonus_product.get(i).put("quantity", (Double.parseDouble(BPbonus_product.get(i).get("quantity")) + Double.parseDouble(map.get("quantity"))) + "");
                return false;

            }
        }
        return true;
    }


    private double getmemoqty(String bonus_product_id) {
        Double Qty = 0.0;
        try {
            Cursor memo_product = db.rawQuery("select quantity,unit_id,product_id from memo_details where memo_no='" + TempData.SalesMemoNo + "' and product_id ='" + bonus_product_id + "'", "getmemoqty");

            if (memo_product != null && memo_product.getCount() > 0) {
                if (memo_product.moveToFirst()) {
                    do {
                        if (
                                memo_product.getString(1) == null
                                        || memo_product.getString(1).equalsIgnoreCase("null")
                                        || memo_product.getString(1).equalsIgnoreCase("0")
                                        || memo_product.getString(1).equalsIgnoreCase("")
                        ) {
                            Qty += Double.parseDouble(memo_product.getString(0));
                        } else
                            Qty += Double.parseDouble(ConvertToDispencer(bonus_product_id, memo_product.getString(0), memo_product.getString(1)));
                    } while (memo_product.moveToNext());
                }
            }
            memo_product.close();
        } catch (Exception e) {
            e.printStackTrace();
        }

        return Qty;
    }

    private double getmemoqty(String bonus_product_id, String policy_id) {

        try {
            Cursor cursor = db.rawQuery("select quantity from memo_details where memo_no='" + TempData.SalesMemoNo + "' and product_id ='" + bonus_product_id + "' and is_bonus='3' and policy_id=" + policy_id, "getmemoqty");
            cursor.moveToFirst();
            if (cursor != null && cursor.getCount() > 0) {

                return cursor.getDouble(0);
            }
            cursor.close();
        } catch (Exception e) {
            e.printStackTrace();
        }

        return 0.0;
    }

    private double getpolicymemoqty(String policy_id) {

        try {
            Cursor cursor = db.rawQuery("select sum(quantity) from memo_details where memo_no='" + TempData.SalesMemoNo + "' and is_bonus='3' and policy_id=" + policy_id, "getmemoqty");
            cursor.moveToFirst();
            if (cursor != null && cursor.getCount() > 0) {

                return cursor.getDouble(0);
            }
            cursor.close();
        } catch (Exception e) {
            e.printStackTrace();
        }

        return 0.0;
    }

    private double getmemoqtywithpolicy(String policy_id) {

        try {
            Cursor cursor = db.rawQuery("select Sum(quantity) from memo_details where memo_no='" + TempData.SalesMemoNo + "' and policy_id ='" + policy_id + "' and is_bonus='3'", "getmemoqty");
            cursor.moveToFirst();
            if (cursor != null && cursor.getCount() > 0) {

                return cursor.getDouble(0);
            }
            cursor.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0.0;
    }

    private void setOnlydiscount(String option_id, String discount_type, String discount_amount, String option_product_id, String policy_id, String recall_Qty, String policy_type) {

        try {
            //discount_type 0 % and 1 amount
            Cursor cursor = db.rawQuery("select pc.price, pc.slab_id from product_combinations as pc inner join policy_option_price_slab as pops on pops.slab_id = pc.slab_id where pops.policy_product_option_id='" + option_id + "' and pops.option_product_id='" + option_product_id + "' and pc.product_id = '" + option_product_id + "'", "Bonus_product_Policy6");
            Log.d("discount", DatabaseUtils.dumpCursorToString(cursor) + " : " + discount_amount);

            cursor.moveToFirst();

            if (cursor != null && cursor.getCount() > 0) {
                Double price, discount = 0.0;

                Log.e("discount_type", discount_type);
                discounttype.put(option_product_id, discount_type);
                if (Integer.parseInt(discount_type) == 0) {
                    discount = (Double.parseDouble(cursor.getString(0)) / 100.00) * Double.parseDouble(discount_amount);
                    price = Double.parseDouble(cursor.getString(0)) - discount;
                } else {
                    discount = Double.parseDouble(discount_amount);
                    price = Double.parseDouble(cursor.getString(0)) - discount;
                }

                Log.e("discountmap", discount + "temp+ price =" + cursor.getString(0) + " discount_amount" + discount_amount);

                savePreference("up" + option_product_id, "0");

                priceMap.put(option_product_id, cursor.getString(0) + ""); //51482
                discountmap.put(option_product_id, roundTwoDecimal(discount) + "");
                discountmapview.put(option_product_id, roundTwoDecimal(discount) + "");
                vatMap.put(option_product_id, CheckVat(option_product_id));
                price_idMap.put(option_product_id, cursor.getString(1) + ""); //51482
                discountoffer.put(option_product_id, policy_type);
                discountofferPolicyid.put(option_product_id, policy_id);
                Log.d("discountmapview", new Gson().toJson(discountmapview));

              /*  if(Double.parseDouble(recall_Qty)>0)
                setPolicyType(Double.parseDouble(recall_Qty),policy_id);*/

            }
            cursor.close();
        } catch (NumberFormatException e) {
            e.printStackTrace();
        }

    }

    private boolean isRootProductAvailable(String policy_id) {
        boolean allproductIn = false;
        try {

            allproductIn = false;

            Log.e("Size", root_product_id.size() + "");

            Log.e("productList", productList.toString() + "");

            Cursor cursor = db.rawQuery("select * from policy_root_product where policy_id='" + policy_id + "'", "Bonus_product_Policy10");
            cursor.moveToFirst();
            if (cursor != null && cursor.getCount() > 0) {

                for (int i = 0; i < cursor.getCount(); i++) {
                    if (!root_product_id.contains(cursor.getString(cursor.getColumnIndex("root_product_id")))) {
                        root_product_id.add(cursor.getString(cursor.getColumnIndex("root_product_id")));
                        Log.e("Size2", false + " " + cursor.getString(cursor.getColumnIndex("root_product_id")));
                    } else {
                        cursor.close();
                        return false;
                    }
                    if (productList.contains(cursor.getString(cursor.getColumnIndex("root_product_id")))) {
                        allproductIn = true;
                        cursor.close();
                        return allproductIn;
                    }

                    cursor.moveToNext();

                }

                cursor.close();
            }
            cursor.close();
        } catch (Exception e) {
            e.printStackTrace();
        }

        return allproductIn;
    }

    public ArrayList<HashMap<String, String>> getAdapterHashMapList() {
        return returnContent;
    }

    public ArrayList<HashMap<String, String>> getBonusMapList() {
        return Bonus;
    }


    public String getCurrentDate() {
        DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        Date date = new Date();
        String CurrentDate = "" + dateFormat.format(date);

        return CurrentDate;

    }


    private Double calculateVat(String general_price, String vatvalue, String quantity, String product_id) {
        String vatval = "";
        if (vatvalue.equals("null")) {
            vatval = "0.00";
        } else {
            vatval = vatvalue;
        }

        Double vatvalues = Double.parseDouble(vatval);
        vatvalues = vatvalues + 100;


        Double product_price = Double.parseDouble(general_price);
        if (discountmap.get(product_id) != null) {
            Log.e("product_priceb" + product_id, product_price + "");
            product_price = product_price - Double.parseDouble(discountmap.get(product_id));
            Log.e("product_pricea" + product_id, product_price + "");
        }
        Double vatprice = product_price - product_price * 100 / vatvalues;
        Double totalvat = vatprice * Double.parseDouble(quantity);
        return totalvat;
    }


    public String CheckVat(String product_id) {
        try {
            String queryforvat = "SELECT vat From product_prices WHERE product_id='" + product_id + "' AND effective_date=(SELECT max(effective_date) from product_prices where product_id='" + product_id + "' AND has_combination=0 AND effective_date<='" + memodate + "') AND has_combination=0 ORDER BY  vat DESC LIMIT 1";
            Log.e("queryvatnormal", queryforvat);
            Cursor cursorvat = db.rawQuery(queryforvat);
            vat = "0.0";
            if (cursorvat.getCount() > 0) {
                try {
                    if (cursorvat.moveToFirst()) {
                        do {
                            vat = cursorvat.getString(0);
                        } while (cursorvat.moveToNext());
                    }

                } finally {
                    try {
                        cursorvat.close();
                    } catch (Exception ignore) {
                    }
                }
                cursorvat.close();
            }
            cursorvat.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return vat;
    }


    int getIndex(String value) {
        int pos = -1;
        for (int i = 0; i < Bonus.size(); i++) {
            HashMap<String, String> map = Bonus.get(i);
            Log.e("PRODUCT_ID", map.get("product_id"));
            if (map.get("product_id").equalsIgnoreCase(value))
                pos = i;
        }

        return pos;
    }

    public void savePreference(String key, String value) {

        SharedPreferences sharedPreferences = PreferenceManager.getDefaultSharedPreferences(context);
        Editor editor = sharedPreferences.edit();
        editor.putString(key, value);
        editor.commit();
    }

    public String getPreference(String key) {
        String value = "";
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
        value = prefs.getString(key, "0");

        return value;

    }

    public String roundTwoDecimal(double d) {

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

    private void getmemoBonusProduct(String salesMemoNo) {
        Cursor cursor = db.rawQuery("select product_id,quantity,Unit_id,policy_id from memo_details where memo_no='" + salesMemoNo + "' and is_bonus='3'");
        cursor.moveToFirst();
        if (cursor != null && cursor.getCount() > 0) {

            do {
                String mesurement_unit_id = cursor.getString(2);
                HashMap<String, String> map = new HashMap<String, String>();
                map.put("product_id", cursor.getString(0));
                map.put("item", getProductName(cursor.getString(0)));
                map.put("selected_s", "true");
                map.put("policy_id", cursor.getString(3));
                if (mesurement_unit_id != null) {
                    map.put("measurement_unit_id", mesurement_unit_id);
                    map.put("measurement_unit_name", getMeasurementUnitName(mesurement_unit_id));
                }
                Log.e("quantitytask", cursor.getString(1));
                map.put("quantity", cursor.getString(1));
                BPbonus_product.add(map);
                // BPbonus_product_t.add(map);

            } while (cursor.moveToNext());
        }
        cursor.close();

    }


    public void BonusCalculation(ArrayList<HashMap<String, String>> itemListContent) {


        Log.e("enter_memo_here", "memo cutting--");

        try {

            txtBonus.setText("");

            Bonus.clear();

            for (int i = 0; i < itemListContent.size(); i++) {

                String givenQty = itemListContent.get(i).get("quantity");
                String ProductID = itemListContent.get(i).get("product_id");
                Log.e("BONUS_QUANTITY------", givenQty);
                Log.e("PRODUCT_ID------", ProductID);

                //String currentDate=getCurrentDate();
                //Log.e("CURRENTDATE",currentDate);

                String query = "SELECT B.bonus_product_id, P.product_name, B.bonus_product_qty, B.mother_product_qty FROM bonuses B LEFT JOIN products P ON(B.bonus_product_id=P.product_id)  WHERE B.mother_product_id='" + ProductID + "' AND  B.mother_product_qty<='" + givenQty + "' AND '" + memodate + "'>=B.start_date  AND '" + memodate + "'<=B.end_date limit 1";
                Log.e("BONUS_QUERY:", query);

                Cursor cursor = db.rawQuery(query);
                Log.e("COURSOR_COUNT:", "" + cursor.getCount());
                if (cursor.getCount() > 0) {
                    if (cursor.moveToFirst()) {
                        do {
                            HashMap<String, String> map = new HashMap<String, String>();
                            map.put("product_id", cursor.getString(0));
                            map.put("item", cursor.getString(1));

                            double bonusQty = Double.parseDouble(cursor.getString(2)); //1 // bonus_product_id
                            Log.e("bonusQty", String.valueOf(bonusQty));
                            tableQty = Double.parseDouble(cursor.getString(3));//12 // Mother quentity
                            Log.e("tableQty", String.valueOf(tableQty));

                            double qty = (Double.parseDouble(givenQty) / tableQty) * bonusQty; //4.66*1.0

                            qty = (int) qty; // 4
                            String QuantityCheck = "";
                            Log.e("_qtry_print", String.valueOf(qty));

                            Log.e("QUANTITY_TABLE:", String.valueOf(tableQty));
                            Log.e("QUANTITY_GIVEN:", givenQty);
                            Log.e("QUANTITY_PARSE:", String.valueOf(qty));

                            double stockQty = 0;
                            String stockQtyquey = "SELECT SUM(quantity) as quantity FROM  van_stocks WHERE product_id='" + ProductID + "'";
                            Log.e("STOCK_QUERY:", stockQtyquey);
                            Cursor cursor1 = db.rawQuery(stockQtyquey);
                            if (cursor1 != null) {

                                if (cursor1.moveToFirst()) {
                                    do {
                                        //                                    stockQty=Double.parseDouble(cursor1.getString(0));  //0 edit
                                        stockQty = cursor1.getDouble(0);  //0 edit 14.05.2018

                                        if (TempData.editMemo.equalsIgnoreCase("true")) {
                                            ///TempData.SalesMemoNo memo no
                                            /// query and get all memo details from memo_details table with memo no and product id cursor.getString(0))
                                            // loop through the memo details records and get quantity for cursor.getString(0)) product

                                            String MemoTablequey = "SELECT SUM(quantity) as quantity FROM  memo_details WHERE product_id='" + ProductID + "' and memo_no='" + TempData.SalesMemoNo + "'";
                                            Log.e("MemoTable_query:", MemoTablequey);

                                            Cursor cur = db.rawQuery(MemoTablequey);
                                            if (cur != null) {
                                                if (cur.moveToFirst()) {
                                                    do {
                                                        stockQty = stockQty + cur.getDouble(0);
                                                    } while (cur.moveToNext());
                                                }
                                            }
                                        }

                                    } while (cursor1.moveToNext());
                                }
                            }

                            double GivenAndBonusQty = Double.parseDouble(givenQty) + qty;  //22 edit
                            Log.e("stockQty", "" + stockQty);
                            Log.e("GivenAndBonusQty", "" + GivenAndBonusQty);

                            if (GivenAndBonusQty > stockQty) {
                                qty = stockQty - Double.parseDouble(givenQty);
                                Log.e("quantityvalue", String.valueOf(qty));
                            }


                            if (getIndex(cursor.getString(0)) < 0) {
                                Log.e("String.valueOf(qty)", String.valueOf(qty));
                                map.put("quantity", String.valueOf(qty));
                                Bonus.add(map);
                            } else {
                                double QUANTITY = Double.parseDouble(Bonus.get(getIndex(cursor.getString(4))).get("quantity")) + qty;
                                Log.e("Quantity", String.valueOf(QUANTITY));
                                Bonus.get(getIndex(cursor.getString(4))).put("quantity", String.valueOf(QUANTITY));  ///// Why index 4 where as query has 3 indexes
                            }
                        } while (cursor.moveToNext());
                    }
                }

                cursor.close();

            }

            String bonusString = "";
            BonusShowList.clear();
            // Bonus.addAll(BPbonus_product);
            for (int i = 0; i < Bonus.size(); i++) {
                bonusString = bonusString + Bonus.get(i).get("item") + "(" + Bonus.get(i).get("quantity") + ")";

                HashMap<String, String> product_map = new HashMap<String, String>();

                product_map.put("bonus_name", Bonus.get(i).get("item"));
                product_map.put("quantity", Bonus.get(i).get("quantity"));


                //          BonusItemList.add(product_map);
                BonusShowList.add(product_map);

                if (i != Bonus.size() - 1)
                    bonusString = bonusString + ", ";
            }

            if (bonusString.length() > 0) {
                Log.e("bonusStringT", bonusString);
                txtBonus.setVisibility(View.VISIBLE);
                txtBonus.setText(bonusString);// there are three types of bonus here txtbonus== product bonus
                TempData.Test = BonusItemList.toString();
                TempData.ProductBonusSave = bonusString;
                Log.e("openbonus", bonusString);

            } else
                txtBonus.setText("");
            //txtBonus.setVisibility(View.GONE);

            txtBonus.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {

                }

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {

                }

                @Override
                public void afterTextChanged(Editable s) {
                    Log.e("txtBonus", s.toString());
                }
            });
        } catch (NumberFormatException e) {
            e.printStackTrace();
        }

    }


}
