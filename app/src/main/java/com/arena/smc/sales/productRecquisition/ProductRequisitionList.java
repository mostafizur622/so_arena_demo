package com.arena.smc.sales.productRecquisition;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.app.ProgressDialog;
import android.content.Intent;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.view.Window;
import android.view.animation.Animation;
import android.view.animation.RotateAnimation;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.arena.smc.sales.DatabaseHandler;
import com.arena.smc.sales.JsonParse;
import com.arena.smc.sales.MainActivity;
import com.arena.smc.sales.R;
import com.arena.smc.sales.SO_AccountActivity;
import com.arena.smc.util.ParentActivity;
import com.arena.smc.util.URL;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class ProductRequisitionList extends ParentActivity implements View.OnClickListener {
    public ProgressDialog pDialog;
    com.arena.smc.util.URL URL;
    DatabaseHandler db;
    TextView HeaderTitleTv, CodeNoTv;
    private Button btnBack, btnHome;
    ImageView refreshImage;
    ArrayList<ProductRequisitionModel> reportData=new ArrayList<>();
    RecyclerView recyclerView;
    ProductRequisitionAdapter adapter = null;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_requisition_list);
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
        refreshImage = (ImageView) findViewById(R.id.refresh);
        CodeNoTv = (TextView)findViewById(R.id.txtSOCode);
        HeaderTitleTv.setText("Product Requisition Report");
        CodeNoTv.setText(getPreference("SO"));
        JSONObject jsonObject=new JSONObject();
        try {
            jsonObject.put("mac",getPreference("mac_number"));
            jsonObject.put("office_id",getPreference("Office_Id"));
            jsonObject.put("territory_id",getPreference("Territory_Id"));
            jsonObject.put("so_id",getPreference("SO"));
        }catch (Exception e){
            e.printStackTrace();
        }
        if (!isInternetOn(getApplicationContext())) {
            Toast.makeText(getApplicationContext(), "Your device have no internet connectivity!", Toast.LENGTH_LONG).show();
            return;
        }
        new GetDataFromOnline(jsonObject).execute();

        refreshImage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                RotateAnimation anim = new RotateAnimation(30, 360, refreshImage.getWidth()/2, refreshImage.getHeight()/2);
                anim.setFillAfter(true);
                anim.setRepeatCount(0);
                anim.setDuration(500);
                refreshImage.startAnimation(anim);
                JSONObject jsonObject=new JSONObject();
                try {
                    jsonObject.put("mac",getPreference("mac_number"));
                    jsonObject.put("office_id",getPreference("Office_Id"));
                    jsonObject.put("territory_id",getPreference("Territory_Id"));
                    jsonObject.put("so_id",getPreference("SO"));
                }catch (Exception e){
                    e.printStackTrace();
                }
                if (!isInternetOn(getApplicationContext())) {
                    Toast.makeText(getApplicationContext(), "Your device have no internet connectivity!", Toast.LENGTH_LONG).show();
                    return;
                }

                new GetDataFromOnline(jsonObject).execute();
            }
        });
    }

    class GetDataFromOnline extends AsyncTask<String, String, String> {
        JSONObject sendData;
        public GetDataFromOnline(JSONObject jsonObject) {
            this.sendData = jsonObject;
        }
        @Override
        protected void onPreExecute() {

            super.onPreExecute();
            reportData.clear();
            pDialog = new ProgressDialog(ProductRequisitionList.this);
            pDialog.setMessage("Getting Report Please wait.....");
            pDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            pDialog.setIndeterminate(false);
            pDialog.setCancelable(false);
            pDialog.show();

        }

        @Override
        protected String doInBackground(String... args) {

            try {

                String url = URL.GetProductRequisitionReport;
                Log.e("url",url);
                String response = JsonParse.makeServiceCall(url, sendData.toString());

                new Handler(Looper.getMainLooper()).post(new Runnable() {
                    @Override
                    public void run() {
                        try {
                            JSONObject jsonObject=new JSONObject(response);
                            Log.e("response",jsonObject.toString());
                            LinearLayoutManager linearLayoutManager=new LinearLayoutManager(ProductRequisitionList.this);
                            JSONArray jsonArray=jsonObject.getJSONArray("so_product_requisition");
                            for (int k =0; k<jsonArray.length();k++){
                                JSONObject dataObject=jsonArray.getJSONObject(k);

                                JSONArray detailsArray=dataObject.getJSONArray("requisition_details");
                                // ✅ Declare and clear a fresh list for each requisition
                                List<ProductRequisitionModel.ProductDetails> detailsArrayData = new ArrayList<>();
                                for (int d=0; d <detailsArray.length();d++){
                                    JSONObject detailsObject=detailsArray.getJSONObject(d);
                                    detailsArrayData.add(new ProductRequisitionModel.ProductDetails(detailsObject.getString("product_id"),detailsObject.getString("challan_quantity")));
                                }

                                reportData.add(new ProductRequisitionModel(
                                        dataObject.getString("requisition_no"),
                                        dataObject.getString("requisition_date"),
                                        dataObject.getString("status"),
                                        detailsArrayData

                                ));

                            }
                            adapter=new ProductRequisitionAdapter(ProductRequisitionList.this,reportData);
                            recyclerView.setLayoutManager(linearLayoutManager);
                            recyclerView.setAdapter(adapter);

                        }catch (Exception e){
                            e.printStackTrace();
                        }
                    }
                });


            } catch (Exception e) {
                e.printStackTrace();
            }

            return null;
        }

        @Override
        protected void onPostExecute(String file_url) {

            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    pDialog.dismiss();

                }
            });
        }

    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        // TODO Auto-generated method stub
        if(keyCode==KeyEvent.KEYCODE_BACK)
        {
            Intent idd = new Intent(ProductRequisitionList.this, SO_AccountActivity.class);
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

            Intent idd = new Intent(ProductRequisitionList.this, SO_AccountActivity.class);
            startActivity(idd);
            finish();
        }

        else if(v.getId()==R.id.btn_home){
            Intent intent = new Intent(ProductRequisitionList.this, MainActivity.class);
            startActivity(intent);
            finish();
        }

    }
}