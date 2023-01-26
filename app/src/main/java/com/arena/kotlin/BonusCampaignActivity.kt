package com.arena.kotlin

import android.app.DatePickerDialog
import android.app.DatePickerDialog.OnDateSetListener
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.arena.smc.sales.DatabaseHandler
import com.arena.smc.sales.MainActivity
import com.arena.smc.sales.R
import com.arena.smc.sales.SO_AccountEditAllActivity
import com.arena.smc.util.TempData
import java.text.SimpleDateFormat
import java.util.*
import kotlin.collections.ArrayList

class BonusCampaignActivity : AppCompatActivity() {

    private lateinit var dataViewModel: DataViewModel
    private var bonusCampaignList = ArrayList<BonusCampaign.BonusCamInfo>()
    private var recyclerView: RecyclerView? = null
    private lateinit var layoutManager: RecyclerView.LayoutManager
    private var calendar = Calendar.getInstance()
    var fromDate: TextView? = null
    var toDate: TextView? = null
    private var dateSelection: Int? = null
    var dateFormat: SimpleDateFormat? = null
    var db: DatabaseHandler? = null
    var mac: String?=null

    private var fromDatePickerDialog: DatePickerDialog? = null
    private var toDatePickerDialog: DatePickerDialog? = null

    private var year1 = 0
    private var previous_month = 0
    private var day1 = 0
    private var current_month = 0

    private var currentMonth = 0
    private var PreviousMonth = 0

    var from = ""
    var DateFrom1 = ""
    var DateTo1 = ""
    var HeaderTitleTv: TextView? = null
    var txtUser:TextView? = null
    var btnBack:Button? = null
    var btnHome:Button? = null

    var spProductName: Spinner? = null
    var productItemMap = ArrayList<HashMap<String, String>>()
    var productId: String?=null
    var searchBtn: Button?=null

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_bonus_campaign)

        db = DatabaseHandler(this)

        dataViewModel = ViewModelProvider(
            this,
            DataViewModelFactory(this.application)
        )[DataViewModel::class.java]
        recyclerView = findViewById<View>(R.id.bonusCam_list_id) as RecyclerView

        spProductName = findViewById<View>(R.id.spProduct) as Spinner
        searchBtn = findViewById<View>(R.id.SearchBtn) as Button
      //  Log.e("TestMyJson", MyJson.toString())
        searchBtn?.setOnClickListener {
            dataViewModel.getBonusCampaignData(fromDate?.text.toString(), toDate?.text.toString(), TempData.MAC, productId!!, TempData.so_id!!)
        }

        val productList = java.util.ArrayList<String>()
        val cursorProduct = db!!.rawQuery("SELECT product_name,product_id FROM  products where product_type_id=1")
        if (cursorProduct != null) {
            if (cursorProduct.moveToFirst()) {
                do {
                    val pmap = HashMap<String, String>()
                    pmap["product_id"] = cursorProduct.getString(1)
                    pmap["name"] = cursorProduct.getString(0)
                    productItemMap.add(pmap)
                    productList.add(cursorProduct.getString(0))
                } while (cursorProduct.moveToNext())
            }
        }

        val productAdapter: ArrayAdapter<String> = ArrayAdapter<String>(this, R.layout.spinner_text, productList)
        productAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spProductName?.adapter = productAdapter

        spProductName?.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                arg0: AdapterView<*>?, arg1: View,
                arg2: Int, arg3: Long
            ) {
                // TODO Auto-generated method stub
                productId=productItemMap[arg2]["product_id"]
                dataViewModel.getBonusCampaignData(fromDate?.text.toString(), toDate?.text.toString(), TempData.MAC, productId!!, TempData.so_id, )
            }

            override fun onNothingSelected(arg0: AdapterView<*>?) {


            }
        }

        initObservables()

    }

    private fun initObservables() {

        dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)

        fromDate = findViewById(R.id.FromDateEd)

        toDate = findViewById(R.id.ToDateEd)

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
            startDate=""
            endDate=""
            val idd = Intent(this, MainActivity::class.java)
            startActivity(idd)
            finish()
        }


        HeaderTitleTv!!.text = "Bonus Campaign"
        txtUser!!.text = TempData.getSoId

        //------------Selected One month -----------------------------------------------------------

        val c2 = Calendar.getInstance()
        year1 = c2[Calendar.YEAR]
        currentMonth = c2[Calendar.MONTH]
        current_month = c2[Calendar.MONTH] + 1
        day1 = c2[Calendar.DAY_OF_MONTH]
        if (current_month == 1) {
            previous_month = 12
            PreviousMonth = 12
        } else {
            previous_month = current_month - 1
            PreviousMonth = currentMonth - 1
        }

        Log.e("--------", "  previous_month $previous_month")
        Log.e("--------", "  current_month $current_month")
        Log.e("--------", "  c2.get(Calendar.MONTH) " + c2[Calendar.MONTH])

        var day = ""
        var month = ""
        var monthPrev = ""
        day = if (day1 < 10) "0" + day1.toString() else day1.toString()

        month = if (current_month < 10) "0" + current_month.toString() else current_month.toString()

        monthPrev =
            if (previous_month < 10) "0" + previous_month.toString() else previous_month.toString()

        Log.e("day", "Day$day")
        Log.e("month", month)

        if (monthPrev.equals("12", ignoreCase = true)) {
            DateFrom1 = StringBuilder().append(year1 - 1)
                .append("-").append(monthPrev).append("-").append(day)
                .append("").toString()
        } else {
            DateFrom1 = StringBuilder().append(year1)
                .append("-").append(monthPrev).append("-").append(day)
                .append("").toString()
        }

        DateTo1 = StringBuilder().append(year1)
            .append("-").append(month).append("-").append(day)
            .append("").toString()

        if (startDate == "") {

            fromDate?.text = DateFrom1

        } else {
            fromDate?.text = startDate
        }
        if (endDate == "") {
            toDate?.text = DateTo1
        } else {
            toDate?.text = endDate
        }

        setDateTimeField()


        fromDate?.setOnClickListener {
            fromDatePickerDialog?.show()
            /* dateSelection=1
             MyUtilsClass.showsDatePicker(this, dateSetListener)*/
        }

        toDate?.setOnClickListener {
            toDatePickerDialog?.show()
            /*dateSelection = 2
            MyUtilsClass.showsDatePicker(this, dateSetListener)*/
        }

        layoutManager = LinearLayoutManager(applicationContext)

        dataViewModel.bonusCampaignList.observe(this, androidx.lifecycle.Observer { bonusCamList ->
            this.bonusCampaignList = bonusCamList as ArrayList<BonusCampaign.BonusCamInfo>
            setAdapter(bonusCamList)
        })
    }

    private fun setAdapter(bonusCamList: List<BonusCampaign.BonusCamInfo>) {
        recyclerView?.layoutManager = LinearLayoutManager(this)
        recyclerView?.setHasFixedSize(true)
        recyclerView?.adapter = BonusCamAdapter(this, bonusCamList)
    }

    private val dateSetListener = OnDateSetListener { view, year, monthOfYear, dayOfMonth ->

        calendar.set(Calendar.YEAR, year)
        calendar.set(Calendar.MONTH, monthOfYear)
        calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth)

        when (dateSelection) {
            1 -> {
                startDate = dateFormat?.format(calendar.time)!!
                fromDate?.text = startDate
                dataViewModel.getBonusCampaignData(
                    fromDate?.text.toString(),
                    toDate?.text.toString(),
                    "",
                    "", ""
                )
            }
            2 -> {
                endDate = dateFormat?.format(calendar.time)!!
                toDate?.text = endDate
                dataViewModel.getBonusCampaignData(
                    fromDate?.text.toString(),
                    toDate?.text.toString(),
                    "",
                    "", ""
                )
            }
        }

    }

    override fun onBackPressed() {
        super.onBackPressed()
        val intent = Intent(this, SO_AccountEditAllActivity::class.java)
        startActivity(intent)
        finishAffinity()
    }

    companion object {
        var startDate: String = ""
        var endDate: String = ""
        var dayOfMonth: String = ""
    }

    private fun setDateTimeField() {

        val newCalendar = Calendar.getInstance()
        fromDatePickerDialog = DatePickerDialog(
            this, { view, year, monthOfYear, dayOfMonth ->
                val newDate = Calendar.getInstance()
                newDate[year, monthOfYear] = dayOfMonth

                startDate = dateFormat?.format(newDate.time)!!
                fromDate?.text = startDate
                dataViewModel.getBonusCampaignData(
                    fromDate?.text.toString(),
                    toDate?.text.toString(),
                    TempData.MAC!!,
                    productId!!,
                    TempData.so_id
                )

            }, newCalendar[Calendar.YEAR], newCalendar[Calendar.MONTH],
            newCalendar[Calendar.DAY_OF_MONTH]
        )

        toDatePickerDialog = DatePickerDialog(
            this, { view, year, monthOfYear, dayOfMonth ->
                val newDate = Calendar.getInstance()
                newDate[year, monthOfYear] = dayOfMonth

                endDate = dateFormat?.format(newDate.time)!!
                toDate?.text = endDate
                dataViewModel.getBonusCampaignData(
                    fromDate?.text.toString(),
                    toDate?.text.toString(),
                    TempData.MAC!!,
                    productId!!, TempData.so_id
                )

            }, newCalendar[Calendar.YEAR], newCalendar[Calendar.MONTH],
            newCalendar[Calendar.DAY_OF_MONTH]
        )
    }
}