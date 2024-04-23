package com.arena.smc.adaper;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.view.KeyEvent;
import android.view.View;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;

import com.arena.smc.HelperClass.Model.NcpMemo;
import com.arena.smc.HelperClass.NcpMemoHelper;
import com.arena.smc.sales.DatabaseHandler;
import com.arena.smc.sales.MainActivity;
import com.arena.smc.sales.NcpMemoActivity;
import com.arena.smc.sales.R;
import com.arena.smc.sales.ReportSalesReport;
import com.arena.smc.sales.ReturnManagementActivity;
import com.arena.smc.sales.ReturnManagementDetailsActivity;
import com.arena.smc.util.ParentActivity;

import java.util.ArrayList;
import java.util.HashMap;

public class NcpMemoDetails extends ParentActivity implements View.OnClickListener {

    TextView HeaderTitleTv, CodeNoTv;



    AdapterForNcpMemoDetails adapter;

    TextView  txtTotal,  txtVat;

    DatabaseHandler db;

    NcpMemo ncpMemo;

    NcpMemoHelper ncpMemoHelper;



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ncp_memo_details);

        db = new DatabaseHandler(this);
        ncpMemoHelper = new NcpMemoHelper(this);
        ncpMemo = ( NcpMemo) getIntent().getSerializableExtra("ncpMemo");
        //bxlPrinter = new BixolonPrinter(this);

        TextView txtUser = (TextView) findViewById(R.id.txtUser);
        txtUser.setText(getPreference("UserName"));

        HeaderTitleTv = (TextView) findViewById(R.id.txtTitleName);
        CodeNoTv = (TextView) findViewById(R.id.txtSOCode);

        HeaderTitleTv.setText("Details NCP Memo");
        CodeNoTv.setText("SO Code");

        DisplayMetrics dm = new DisplayMetrics();
        getWindowManager().getDefaultDisplay().getMetrics(dm);
        int width = dm.widthPixels / 15;


        txtTotal = (TextView) findViewById(R.id.txtTotal);
        txtVat = (TextView) findViewById(R.id.txtVat);
        txtTotal.setText(ncpMemo.getGross_value());
        txtVat.setText(ncpMemo.getTotal_vat());

        adapter = new AdapterForNcpMemoDetails(this,ncpMemoHelper.getMemoDetails(ncpMemo.getNcp_memo_no()));
        ListView list = (ListView) findViewById(R.id.list);
        list.setAdapter(adapter);

        Button btn_home = (Button) findViewById(R.id.btn_home);
        Button btn_back = (Button) findViewById(R.id.btn_back);
        btn_home.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View v) {
                // TODO Auto-generated method stub
                startActivity(new Intent(NcpMemoDetails.this, MainActivity.class));
                finish();
            }
        });

        btn_back.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View v) {
                // TODO Auto-generated method stub
                startActivity(new Intent(NcpMemoDetails.this, NcpMemoActivity.class));
                finish();

            }
        });


    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        // TODO Auto-generated method stub
        if(keyCode==KeyEvent.KEYCODE_BACK)
        {
            Intent idd = new Intent(NcpMemoDetails.this, NcpMemoActivity.class);
            startActivity(idd);
            finish();
            return true;
        }
        return super.onKeyDown(keyCode, event);

    }

    @Override
    public void onClick(View view) {

    }
}