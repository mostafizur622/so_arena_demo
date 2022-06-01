package com.arena.kotlin

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.arena.smc.sales.MainActivity
import com.arena.smc.sales.R
import com.arena.smc.util.TempData
import com.bumptech.glide.Glide

class BonusDetailsActivity : AppCompatActivity() {

    var HeaderTitleTv: TextView? = null
    var txtUser:TextView? = null
    var btnBack:Button? = null
    var btnHome:Button? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_bonus_campaign_details)
        initViews()
    }

    private fun initViews() {

        val detailsMessage: TextView = findViewById(R.id.bonusDetails)
        val motherProduct: TextView = findViewById(R.id.motherProduct)
        val imageView: ImageView = findViewById(R.id.attachment)

        val intent = intent
        val tMessage = intent.getStringExtra("bonusDetails")
        val mProduct = intent.getStringExtra("motherProduct")
        val attachment = intent.getStringExtra("attachment")
        detailsMessage.text = tMessage
        motherProduct.text = mProduct

        if (!attachment.isNullOrEmpty()) {
            Glide.with(applicationContext)
                .load(attachment)
                .asBitmap()
                .placeholder(R.drawable.logo)
                .into(imageView)
        }

        HeaderTitleTv = findViewById<View>(R.id.txtTitleName) as TextView
        txtUser = findViewById<View>(R.id.txtUser) as TextView
        btnBack = findViewById<View>(R.id.btn_back) as Button
        btnHome = findViewById<View>(R.id.btn_home) as Button
        btnBack?.setOnClickListener {
            val idd = Intent(this, BonusCampaignActivity::class.java)
            startActivity(idd)
            finish()
        }

        btnHome?.setOnClickListener {
            BonusCampaignActivity.startDate =""
            BonusCampaignActivity.endDate =""
            val idd = Intent(this, MainActivity::class.java)
            startActivity(idd)
            finish()
        }

        HeaderTitleTv!!.text = "Bonus Campaign"
        txtUser!!.text = TempData.getSoId
    }

    override fun onBackPressed() {
        super.onBackPressed()
        val intent = Intent(this, BonusCampaignActivity::class.java)
        startActivity(intent)
        finishAffinity()
    }

}