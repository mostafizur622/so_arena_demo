package com.arena.kotlin

import android.content.ContentValues
import android.content.Intent
import android.database.Cursor
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.arena.smc.sales.DatabaseHandler
import com.arena.smc.sales.MainActivity
import com.arena.smc.sales.R
import com.arena.smc.util.TempData
import java.util.*
import kotlin.collections.ArrayList
import kotlin.collections.set
import kotlin.math.floor


class OfferDetailsActivity1 : AppCompatActivity() {

    var HeaderTitleTv: TextView? = null
    var txtUser: TextView? = null
    var btnBack: Button? = null
    var btnHome: Button? = null
    var db: DatabaseHandler? = null
    var rootProduct: String? = ""
    var bProductName: String? = ""
    var bProductQty: String? = ""
    var productName: String? = ""
    var productPrice: String? = ""

    var policyOption: String? = ""
    var bonusProduct: String? = ""
    var minqrty: String? = ""
    var productItemMap = ArrayList<HashMap<String, String>>()

    var bonusDataList: List<BonusDataModel>? = null
    var recyclerView: RecyclerView? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.offer_details)
        recyclerView = findViewById(R.id.recyclerView)

        initViews()
        initRecyclerView()
    }

    private fun initViews() {

        val motherProduct: TextView = findViewById(R.id.motherProduct)
        val detailsMessage: TextView = findViewById(R.id.bonusDetails)

        db = DatabaseHandler(this)
        bonusDataList = ArrayList()

        val intent = intent
        val mProduct = intent.getStringExtra("motherProduct")
        val policyId = intent.getStringExtra("policyId")

        RootProductNameGet(policyId.toString())

        PolicyOptionDataGet(policyId.toString())

        motherProduct.text = "Mother product"
        detailsMessage.text = rootProduct

        HeaderTitleTv = findViewById<View>(R.id.txtTitleName) as TextView
        txtUser = findViewById<View>(R.id.txtUser) as TextView
        btnBack = findViewById<View>(R.id.btn_back) as Button
        btnHome = findViewById<View>(R.id.btn_home) as Button

        ReturnBackFunction()

        HeaderTitleTv!!.text = mProduct
        txtUser!!.text = TempData.getSoId
    }



    private fun RootProductNameGet(policyId: String){
        val cursorProduct = db!!.rawQuery(
            "SELECT products.product_name\n" +
                    "FROM products \n" +
                    "INNER JOIN policy_root_product ON " +
                    "policy_root_product.root_product_id = products.product_id WHERE policy_id='" + policyId + "'"
        )

        Log.i(ContentValues.TAG, cursorProduct.toString())
        Log.e("Current_product:", cursorProduct.toString())

        if (cursorProduct != null) {
            if (cursorProduct.moveToFirst()) {
                do {
                    rootProduct += "\n" + cursorProduct.getString(0)
                } while (cursorProduct.moveToNext())
            }
        }
    }

    private fun ProductNameAndPriceGet(cursorPolicyOption: Cursor, disPrice: String){

        //--------------------Product  and price ----------------------------------
        val cursorProducts = db!!.rawQuery(
            "SELECT products.product_name, price\n" +
                    "from product_combinations pc\n" +
                    "INNER join policy_option_price_slab pop on pc.slab_id=pop.slab_id\n" +
                    "INNER join products on pc.product_id=products.product_id \n" +
                    "where policy_product_option_id='" + cursorPolicyOption.getString(6) + "'"
        )

        Log.i(ContentValues.TAG, cursorProducts.toString())
        Log.e("Current_product:", cursorProducts.toString())

        if (cursorProducts != null) {
            if (cursorProducts.moveToFirst()) {
                do {
                    productName +=cursorProducts.getString(0)+ "\n"


                    productPrice +=cursorProducts.getString(1)+ "\n"

                } while (cursorProducts.moveToNext())
            }
        }
    }

    private fun BonusProductAndQtyGet(cursorPolicyOption: Cursor){

        //--------------------Bonus product and Qty ----------------------------------
        val cursorBonusProduct = db!!.rawQuery(
            "SELECT product_name, \n" +
                    "policy_bonus_product.bonus_qty, \n" +
                    "unit.unit_name\n" +
                    "from products \n" +
                    "INNER join policy_bonus_product on products.product_id=policy_bonus_product.bonus_product_id\n" +
                    " INNER join unit on policy_bonus_product.unit_id=unit.unit_id\n" +
                    "where option_id='" + cursorPolicyOption.getString(6) + "'"
        )

        Log.i(ContentValues.TAG, cursorBonusProduct.toString())
        Log.e("Current_product:", cursorBonusProduct.toString())

        if (cursorBonusProduct != null) {
            if (cursorBonusProduct.moveToFirst()) {
                do {
                    bProductName += cursorBonusProduct.getString(0)+ "\n"
                    bProductQty += cursorBonusProduct.getString(1)+ " ("+ cursorBonusProduct.getString(2)+") "+ "\n"

                } while (cursorBonusProduct.moveToNext())
            }
        }
    }

    private fun PolicyOptionDataGet(policyId: String){

        //--------------------Policy Option----------------------------------
        val cursorPolicyOption = db!!.rawQuery(
            "SELECT \n" +
                    "\tmain_min_qty,\n" +
                    "\tunit_id,\n" +
                    "\tpolicy_type,\n" +
                    "\tdiscount_amount,\n" +
                    "\tdiscount_type,\n" +
                    "\tformula_text,\n" +
                    "\toption_id,\n" +
                    "\tmin_value\n" +
                    " from policy_product_Option \n" +
                    "where policy_id='" + policyId + "'"
        )

        Log.i(ContentValues.TAG, cursorPolicyOption.toString())
        Log.e("cursorPolicyOption","SELECT \n" +
                "\tmain_min_qty,\n" +
                "\tunit_id,\n" +
                "\tpolicy_type,\n" +
                "\tdiscount_amount,\n" +
                "\tdiscount_type,\n" +
                "\tformula_text,\n" +
                "\toption_id\n" +
                "\tmin_value\n" +
                " from policy_product_Option \n" +
                "where policy_id='" + policyId + "'")

        Log.e("Current_product_:", cursorPolicyOption.toString())

        if (cursorPolicyOption != null) {
            if (cursorPolicyOption.moveToFirst()) {
                do {

                    val pmap = HashMap<String, String>()
                    pmap["minQtyUnit"] = cursorPolicyOption.getString(0) + " "+ getUnitName(cursorPolicyOption.getString(1))
                    when {
                        cursorPolicyOption.getString(2).equals("0") -> {
                            pmap["policyType"] = "Discount"
                        }
                        cursorPolicyOption.getString(2).equals("1") -> {
                            pmap["policyType"] = "Only Bonus"
                        }
                        cursorPolicyOption.getString(2).equals("2") -> {
                            pmap["policyType"] = "Dis & Bonus"
                        }
                        else -> {
                            pmap["policyType"] = "Dis/Bonus"
                        }
                    }

                    if (!cursorPolicyOption.getString(3).equals("null")) {
                        pmap["disAmount"] = floor(cursorPolicyOption.getString(3).toDouble()).toString()
                    }

                    Log.e("option_Id", cursorPolicyOption.getString(4))

                    BonusProductAndQtyGet(cursorPolicyOption)
                    ProductNameAndPriceGet(cursorPolicyOption, cursorPolicyOption.getString(3))

                    try {
                        pmap["disProName"] = productName.toString()
                        pmap["disProPrice"] = productPrice.toString()
                        pmap["bonusProName"] = bProductName.toString()
                        pmap["bonusProQty"] = bProductQty.toString()
                        pmap["disType"] = cursorPolicyOption.getString(4)
                        pmap["formula"] = cursorPolicyOption.getString(5)
                        pmap["min_value"] = cursorPolicyOption.getString(7)
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }

                    productItemMap.add(pmap)
                    bProductName=""
                    bProductQty=""
                    productName=""
                    productPrice=""

                } while (cursorPolicyOption.moveToNext())
            }
        }

    }

    private fun getUnitName(unit_id: String?): String {

        val unitquery = db!!.rawQuery("select unit_name from unit where unit_id='$unit_id'")
        unitquery.moveToFirst();
        if (unitquery.count>0 && unitquery!=null){
            return unitquery.getString(0)
        }

        return ""
    }

    private fun initRecyclerView() {
        val offerProductAdapter = OfferProductAdapter1(this, productItemMap!!)
        recyclerView!!.layoutManager = LinearLayoutManager(this)
        recyclerView!!.adapter = offerProductAdapter
    }


    override fun onBackPressed() {
        super.onBackPressed()
        val intent = Intent(this, CurrentOfferProductActivity::class.java)
        productName=""
        productPrice=""
        bProductName =""
        bProductQty=""
        startActivity(intent)
        finishAffinity()
    }

    private fun ReturnBackFunction(){
        btnBack?.setOnClickListener {
            val idd = Intent(this, CurrentOfferProductActivity::class.java)
            productName=""
            productPrice=""
            bProductName =""
            bProductQty=""
            startActivity(idd)
            finish()
        }

        btnHome?.setOnClickListener {
            BonusCampaignActivity.startDate = ""
            BonusCampaignActivity.endDate = ""
            productName=""
            productPrice=""
            bProductName =""
            bProductQty=""
            val idd = Intent(this, MainActivity::class.java)
            startActivity(idd)
            finish()
        }
    }
}