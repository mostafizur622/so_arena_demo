package com.arena.kotlin

import android.content.ContentValues.TAG
import android.content.Intent
import android.database.DatabaseUtils
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.Spinner
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.arena.smc.sales.DatabaseHandler
import com.arena.smc.sales.MainActivity
import com.arena.smc.sales.R
import com.arena.smc.sales.SO_AccountEditAllActivity
import com.arena.smc.util.TempData
import com.google.gson.Gson
import java.text.DateFormat
import java.text.SimpleDateFormat
import java.util.*
import kotlin.collections.ArrayList

class CurrentOfferProductActivity : AppCompatActivity() {

    private lateinit var dataViewModel: DataViewModel
    private var bonusCampaignList = ArrayList<BonusCampaign.BonusCamInfo>()
    private var recyclerView: RecyclerView? = null
    private lateinit var layoutManager: RecyclerView.LayoutManager
    var fromDate: TextView? = null
    var toDate: TextView? = null
    var dateFormat: SimpleDateFormat? = null
    var db: DatabaseHandler? = null
    var mac: String? = null

    var from = ""
    var HeaderTitleTv: TextView? = null
    var txtUser: TextView? = null
    var btnBack: Button? = null
    var btnHome: Button? = null

    var spProductName: Spinner? = null
    var productItemMap = ArrayList<HashMap<String, String>>()
    var productId: String? = null
    var searchBtn: Button? = null


    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        setContentView(R.layout.current_offer_product_list)

        db = DatabaseHandler(this)

        dataViewModel = ViewModelProvider(
            this,
            DataViewModelFactory(this.application)
        )[DataViewModel::class.java]

        recyclerView = findViewById<View>(R.id.currentProduct_list_id) as RecyclerView

        val productList = java.util.ArrayList<String>()

        val cursorProduct = db!!.rawQuery("SELECT policy_name, start_date, end_date, policy_id FROM  Policy_Table where end_date>='"+getCurrentDate()+"' and start_date<='"+getCurrentDate()+"'")

        Log.i(TAG, cursorProduct.toString())
        Log.e("Current_product:", "SELECT policy_name, start_date, end_date, policy_id FROM  Policy_Table where end_date>='"+getCurrentDate()+"' and start_date<='"+getCurrentDate()+"'")

        if (cursorProduct != null) {
            if (cursorProduct.moveToFirst()) {
                do {
                    val pmap = HashMap<String, String>()
                    pmap["policy_name"] = cursorProduct.getString(0)
                    pmap["start_date"] = cursorProduct.getString(1)
                    pmap["end_date"] = cursorProduct.getString(2)
                    pmap["policy_id"] = cursorProduct.getString(3)
                    productItemMap.add(pmap)
                } while (cursorProduct.moveToNext())
            }
        }

        Log.i(TAG, "productItemMap: " + Gson().toJson(productItemMap))

        Log.d("dbdump", DatabaseUtils.dumpCursorToString(cursorProduct))

        initObservables()

    }

    fun getCurrentDate(): String {
        val dateFormat: DateFormat = SimpleDateFormat("yyyy-MM-dd")
        val date = Date()
        return "" + dateFormat.format(date)
    }

    private fun initObservables() {

        HeaderTitleTv = findViewById<View>(R.id.txtTitleName) as TextView
        txtUser = findViewById<View>(R.id.txtUser) as TextView
        btnBack = findViewById<View>(R.id.btn_back) as Button
        btnHome = findViewById<View>(R.id.btn_home) as Button

        btnBack?.setOnClickListener {
            val idd = Intent(this, SO_AccountEditAllActivity::class.java)
            startActivity(idd)
            finish()
        }

        btnHome?.setOnClickListener {
            val idd = Intent(this, MainActivity::class.java)
            startActivity(idd)
            finish()
        }

        HeaderTitleTv!!.text = "Bonus Campaign"

        txtUser!!.text = TempData.getSoId

        layoutManager = LinearLayoutManager(applicationContext)

        setAdapter(productItemMap)

        /* dataViewModel.bonusCampaignList.observe(this, androidx.lifecycle.Observer { bonusCamList ->
             this.bonusCampaignList = bonusCamList as ArrayList<BonusCampaign.BonusCamInfo>
             setAdapter(bonusCamList)
         })*/

    }

    private fun setAdapter(policyData: ArrayList<HashMap<String, String>>) {
        recyclerView?.layoutManager = LinearLayoutManager(this)
        recyclerView?.setHasFixedSize(true)
        recyclerView?.adapter = OfferProductAdapter(this, policyData)
    }

    override fun onBackPressed() {
        super.onBackPressed()
        val intent = Intent(this, SO_AccountEditAllActivity::class.java)
        startActivity(intent)
        finishAffinity()
    }

    companion object {

    }
}