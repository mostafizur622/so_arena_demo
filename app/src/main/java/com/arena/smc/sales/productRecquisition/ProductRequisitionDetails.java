package com.arena.smc.sales.productRecquisition;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.arena.smc.sales.DatabaseHandler;
import com.arena.smc.sales.MainActivity;
import com.arena.smc.sales.R;
import com.arena.smc.sales.SO_Product_Return_NCP_ListActivity;
import com.arena.smc.util.ParentActivity;
import com.arena.smc.util.URL;

import java.util.ArrayList;
import java.util.List;

public class ProductRequisitionDetails extends ParentActivity implements View.OnClickListener {
    com.arena.smc.util.URL URL;
    DatabaseHandler db;
    TextView HeaderTitleTv, CodeNoTv;
    private Button btnBack, btnHome;
    RecyclerView recyclerView;
    ProductRequisitionDetailsAdapter adapter = null;
    ArrayList<ProductRequisitionModel.ProductDetails> detailsArrayData=new ArrayList<>();
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_requisition_details);
        TextView txtUser=(TextView)findViewById(R.id.txtUser);
        txtUser.setText(getPreference("UserName"));
        db=new DatabaseHandler(this);
        DisplayMetrics dm = new DisplayMetrics();
        recyclerView=findViewById(R.id.list);
        getWindowManager().getDefaultDisplay().getMetrics(dm);
        int width=dm.widthPixels/35;
        URL = new URL(this);
        initiateButtons(btnBack, R.id.btn_back);
        initiateButtons(btnHome, R.id.btn_home);

        LinearLayout layout = (LinearLayout)findViewById(R.id.layoutBg);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.MATCH_PARENT);
        params.setMargins(width, 0, width, 0);
        layout.setLayoutParams(params);

        HeaderTitleTv = (TextView)findViewById(R.id.txtTitleName);
        CodeNoTv = (TextView)findViewById(R.id.txtSOCode);
        HeaderTitleTv.setText("Product Requisition Report Details");

        Intent intent = getIntent();
        Bundle bundle = intent.getExtras();

        if (bundle != null) {
            List<ProductRequisitionModel.ProductDetails> requisitionDetails =
                    (List<ProductRequisitionModel.ProductDetails>) bundle.getSerializable("requisition_details");

            // Now you can use the requisitionDetails list
            for (ProductRequisitionModel.ProductDetails detail : requisitionDetails) {
                LinearLayoutManager linearLayoutManager=new LinearLayoutManager(ProductRequisitionDetails.this);
                Log.d("Details", detail.getProduct_id() + " - " + detail.getChallan_quantity());
                detailsArrayData.add(new ProductRequisitionModel.ProductDetails(detail.getProduct_id(),detail.getChallan_quantity()));
                adapter=new ProductRequisitionDetailsAdapter(ProductRequisitionDetails.this,detailsArrayData,db);
                recyclerView.setLayoutManager(linearLayoutManager);
                recyclerView.setAdapter(adapter);

            }
        }


    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        // TODO Auto-generated method stub
        if(keyCode==KeyEvent.KEYCODE_BACK)
        {
            Intent idd = new Intent(ProductRequisitionDetails.this, ProductRequisitionList.class);
            startActivity(idd);
            finish();
            return true;
        }
        return super.onKeyDown(keyCode, event);

    }

    public void initiateButtons(Button btn, int id)
    {
        btn = (Button) findViewById(id);
        btn.setOnClickListener((View.OnClickListener) this);
    }

    @Override
    public void onClick(View v) {
        // TODO Auto-generated method stub

        if(v.getId()==R.id.btn_back)
        {

            Intent idd = new Intent(ProductRequisitionDetails.this, ProductRequisitionList.class);
            startActivity(idd);
            finish();
        }

        else if(v.getId()==R.id.btn_home){
            Intent intent = new Intent(ProductRequisitionDetails.this, MainActivity.class);
            startActivity(intent);
            finish();
        }

    }
}