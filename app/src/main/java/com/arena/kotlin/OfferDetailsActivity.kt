package com.arena.kotlin

import android.content.ContentValues
import android.content.Intent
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


class OfferDetailsActivity : AppCompatActivity() {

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
    var productItemMap = ArrayList<String>()

    var bonusDataList: List<BonusDataModel>? = null
    var recyclerView: RecyclerView? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.offer_details)
        recyclerView = findViewById(R.id.recyclerView)

        initViews()
        initRecyclerView()
    }

    //@RequiresApi(Build.VERSION_CODES.M)
    private fun initViews() {

        val motherProduct: TextView = findViewById(R.id.motherProduct)
        val detailsMessage: TextView = findViewById(R.id.bonusDetails)
        // var policyOptionTxt: TextView = findViewById(R.id.policyOption)

        db = DatabaseHandler(this)

        bonusDataList = ArrayList()

        val intent = intent
        val mProduct = intent.getStringExtra("motherProduct")
        val policyId = intent.getStringExtra("policyId")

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

        //--------------------Product  and price ----------------------------------
        val cursorProducts = db!!.rawQuery(
            "SELECT products.product_name, price\n" +
                    "from product_combinations pc\n" +
                    "INNER join policy_option_price_slab pop on pc.slab_id=pop.slab_id\n" +
                    "INNER join products on pc.product_id=products.product_id\n"
        )

        Log.i(ContentValues.TAG, cursorProducts.toString())
        Log.e("Current_product:", cursorProducts.toString())

        if (cursorProducts != null) {
            if (cursorProducts.moveToFirst()) {
                do {
                    productName += "\n" + cursorProducts.getString(0)
                    productPrice += "\n" + cursorProducts.getString(1)

                } while (cursorProducts.moveToNext())
            }
        }

        //--------------------Bonus product and Qty ----------------------------------
        val cursorBonusProduct = db!!.rawQuery(
            "SELECT product_name, \n" +
                    "policy_bonus_product.bonus_qty\n" +
                    "from products \n" +
                    "INNER join policy_bonus_product on products.product_id=policy_bonus_product.bonus_product_id\n" +
                    "where policy_id='" + policyId + "'"
        )

        Log.i(ContentValues.TAG, cursorBonusProduct.toString())
        Log.e("Current_product:", cursorBonusProduct.toString())

        if (cursorBonusProduct != null) {
            if (cursorBonusProduct.moveToFirst()) {
                do {
                    bProductName += "\n" + cursorBonusProduct.getString(0)
                    bProductQty += "\n" + cursorBonusProduct.getString(1)

                } while (cursorBonusProduct.moveToNext())
            }
        }

        //--------------------Policy Option----------------------------------
        val cursorPolicyOption = db!!.rawQuery(
            "SELECT \n" +
                    "\tmain_min_qty,\n" +
                    "\tunit.unit_name,\n" +
                    "\tpolicy_type,\n" +
                    "\tdiscount_amount,\n" +
                    "\tdiscount_type,\n" +
                    "\tformula\n" +
                    " from policy_product_Option \n" +
                    "INNER join unit on policy_product_Option.unit_id=unit.unit_id\n" +
                    "where policy_id='" + policyId + "'"
        )

        Log.i(ContentValues.TAG, cursorPolicyOption.toString())

        Log.e("Current_product_:", cursorPolicyOption.toString())

       // val parentLayout: LinearLayout = findViewById(R.id.parentOptionLayout)

        var layout_id = 0;

        val min_qty = arrayOfNulls<TextView>(3)

        if (cursorPolicyOption != null) {
            if (cursorPolicyOption.moveToFirst()) {
                do {
                    policyOption = cursorPolicyOption.getString(0)

                    (bonusDataList as ArrayList<BonusDataModel>).add(
                        BonusDataModel(
                            "Min Qty: "
                                    + cursorPolicyOption.getString(0)
                                    + " "
                                    + cursorPolicyOption.getString(1)
                        )
                    )

                    if (cursorPolicyOption.getString(2).equals("1")) {
                        (bonusDataList as ArrayList<BonusDataModel>).add(
                            BonusDataModel(
                                "Policy Type: " + "Only Bonus"
                            )
                        )
                    }

                    if (!cursorPolicyOption.getString(3).equals("null")) {
                        (bonusDataList as ArrayList<BonusDataModel>).add(
                            BonusDataModel("Discount Amount: " + cursorPolicyOption.getString(3))
                        )
                    }
                    else {
                        (bonusDataList as ArrayList<BonusDataModel>).add(
                            BonusDataModel("Discount Amount: " + "0")
                        )
                    }

                   /* if (cursorPolicyOption.getString(3).equals("null")) {
                        (bonusDataList as ArrayList<BonusDataModel>).add(
                            BonusDataModel("Discount Amount: " + "0.0")
                        )
                    } else {
                        (bonusDataList as ArrayList<BonusDataModel>).add(
                            BonusDataModel("Discount Amount: " + cursorPolicyOption.getString(3))
                        )
                    }*/

                    (bonusDataList as ArrayList<BonusDataModel>).add(
                        BonusDataModel(
                            "Discount Price Slab:",
                            productName.toString(),
                            "Price: " + productPrice.toString()
                        )
                    )

                    (bonusDataList as ArrayList<BonusDataModel>).add(
                        BonusDataModel(
                            "Bonus Product:",
                            bProductName.toString(),
                            "Qty: " + bProductQty.toString()
                        )
                    )

                    (bonusDataList as ArrayList<BonusDataModel>).add(
                        BonusDataModel(
                            "Formula: " + cursorPolicyOption.getString(5)
                        )
                    )


                    /* val layout = LinearLayout(this)
                     layout.layoutParams = LinearLayout.LayoutParams(
                         LinearLayout.LayoutParams.MATCH_PARENT,
                         LinearLayout.LayoutParams.MATCH_PARENT
                     )

                     layout.orientation = LinearLayout.HORIZONTAL
                     layout.id = layout_id
                     parentLayout.addView(layout)
                     min_qty[layout_id]= TextView(this)

                     min_qty[layout_id]!!.text =  "this is layout "+ layout_id +"--"+policyOption


                     min_qty[layout_id]?.layoutParams ?:   LinearLayout.LayoutParams(
                         LinearLayout.LayoutParams.FILL_PARENT,
                         LinearLayout.LayoutParams.WRAP_CONTENT
                     )

                     layout.addView(min_qty[layout_id])

                       policyOption+="\n"+
                         cursorPolicyOption.getString(0)+
                             cursorPolicyOption.getString(1)+
                                 cursorPolicyOption.getString(2)+
                                 cursorPolicyOption.getString(3)+
                                 cursorPolicyOption.getString(4)
                 layout_id++*/

                } while (cursorPolicyOption.moveToNext())
            }
        }

        //policyOptionTxt.text=policyOption

        motherProduct.text = "Mother product"
        detailsMessage.text = rootProduct

        /* for (i in 0 until productItemMap.size) {

         }*/

        HeaderTitleTv = findViewById<View>(R.id.txtTitleName) as TextView
        txtUser = findViewById<View>(R.id.txtUser) as TextView
        btnBack = findViewById<View>(R.id.btn_back) as Button
        btnHome = findViewById<View>(R.id.btn_home) as Button
        btnBack?.setOnClickListener {
            val idd = Intent(this, CurrentOfferProductActivity::class.java)
            startActivity(idd)
            finish()
        }

        btnHome?.setOnClickListener {
            BonusCampaignActivity.startDate = ""
            BonusCampaignActivity.endDate = ""
            val idd = Intent(this, MainActivity::class.java)
            startActivity(idd)
            finish()
        }

        HeaderTitleTv!!.text = mProduct
        txtUser!!.text = TempData.getSoId
    }

    private fun initRecyclerView() {
        val movieAdapter = BonusDataAdapter(bonusDataList!!)
        recyclerView!!.layoutManager = LinearLayoutManager(this)
        recyclerView!!.adapter = movieAdapter
    }

    override fun onBackPressed() {
        super.onBackPressed()
        val intent = Intent(this, CurrentOfferProductActivity::class.java)
        startActivity(intent)
        finishAffinity()
    }
}