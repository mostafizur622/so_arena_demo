package com.arena.smc.sales.ncpRequisition;

import static com.bumptech.glide.gifdecoder.GifHeaderParser.TAG;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.database.Cursor;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Handler;
import android.os.Looper;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.SearchView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import com.arena.smc.sales.DatabaseHandler;
import com.arena.smc.sales.JsonParse;
import com.arena.smc.sales.MainActivity;
import com.arena.smc.sales.SO_Product_Return_NCP_ListActivity;
import com.arena.smc.sales.SyncActivity;
import com.arena.smc.util.ParentActivity;
import com.arena.smc.sales.R;
import com.arena.smc.util.TempData;
import com.arena.smc.util.URL;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;

public class NcpRequisition extends ParentActivity implements View.OnClickListener{
    TextView HeaderTitleTv, CodeNoTv;
    private Button btnBack, btnHome;
    RecyclerView recyclerView;
    DatabaseHandler db;
    NcpRequisitionAdapter adapter = null;
    private List<NcpRequisitionModel> productList;
    SearchView searchView;
    private CountDownTimer timer = null;
    private int year1;
    private int month1;
    private int day1;
    String reqNumber;
    String date = "";
    EditText note;
    private LinearLayout layout4;
    public boolean isKeyboardOpen = false;
    Spinner ncpTypeSpinner;
    List<String> typeIdArray= new ArrayList<String>();
    List<String> typeNameArray = new ArrayList<String>();
    String typeID, typeName;
    com.arena.smc.util.URL URL;
    Spinner ProductCategorySp;
    ArrayList<String> ProductCategoryID = new ArrayList<String>();
    ArrayList<String> ProductCategoryName = new ArrayList<String>();
    String _ProductCategoryID;
    public static boolean isSearchByCategory = false;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ncp_requisition);
        TextView txtUser=(TextView)findViewById(R.id.txtUser);
        txtUser.setText(getPreference("UserName"));
        db=new DatabaseHandler(this);
        URL = new URL(this);
        //Spinner
        ProductCategorySp = (Spinner) findViewById(R.id.spProductCategory);
        ProductCategoryParse();
        ProductCategorySp.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {

            @Override
            public void onItemSelected(AdapterView<?> arg0, View arg1,
                                       int arg2, long arg3) {
                // TODO Auto-generated method stub

                _ProductCategoryID = ProductCategoryID.get(arg2);
                String _ProductCategoryName = ProductCategoryName.get(arg2);
              //  if (arg2!=0){
                    // ProductFilter(_ProductCategoryID);
                     adapter.setSelectedCategoryId(_ProductCategoryID);
               // }

            }

            @Override
            public void onNothingSelected(AdapterView<?> arg0) {
                // TODO Auto-generated method stub

            }
        });

        productList = new ArrayList<>();
        searchView=findViewById(R.id.searchView);
        searchView.setMaxWidth(Integer.MAX_VALUE);
        searchView.setIconifiedByDefault(false);
        Drawable d = getResources().getDrawable(R.drawable.bg_et_rounded_orange);
        searchView.setBackground(d);
        searchView.setQueryHint("Search......");
        note=findViewById(R.id.note);
        LinearLayout rootView = findViewById(R.id.rootView);
        layout4 = findViewById(R.id.layoutBg);
        Button sendButton = findViewById(R.id.saveButton);
        ncpTypeSpinner=(Spinner)findViewById(R.id.ncpTypeSpinner);
        NcpTypeData();

        ncpTypeSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {

            @Override
            public void onItemSelected(AdapterView<?> arg0, View arg1,
                                       int arg2, long arg3) {
                // TODO Auto-generated method stub

                typeID = typeIdArray.get(arg2);
                typeName = typeNameArray.get(arg2);
            }
            @Override
            public void onNothingSelected(AdapterView<?> arg0) {
                // TODO Auto-generated method stub
            }
        });

// Set OnFocusChangeListener to detect when the EditText is focused
        note.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                // Check if EditText has focus
                if (hasFocus) {
                    // Add a listener to detect the keyboard status
                    note.getViewTreeObserver().addOnPreDrawListener(new ViewTreeObserver.OnPreDrawListener() {
                        @Override
                        public boolean onPreDraw() {
                            // Check if the keyboard is open by comparing the height of the root view
                            Rect r = new Rect();
                            note.getRootView().getWindowVisibleDisplayFrame(r);
                            int screenHeight = note.getRootView().getHeight();
                            int keypadHeight = screenHeight - r.bottom;

                            // If keypadHeight is more than a threshold, it means the keyboard is open
                            if (keypadHeight > screenHeight / 4) {
                                if (!isKeyboardOpen) {
                                    // Keyboard just opened
                                    isKeyboardOpen = true;
                                    // Set your flag to true
                                    LinearLayout.LayoutParams editTextParams = (LinearLayout.LayoutParams) note.getLayoutParams();
                                    LinearLayout.LayoutParams buttonParams = (LinearLayout.LayoutParams) sendButton.getLayoutParams();
                                    // LinearLayout.LayoutParams buttonParams = (LinearLayout.LayoutParams) button.getLayoutParams();
                                    editTextParams.height = 65;  // Set new height
                                    buttonParams.height = 60;  // Set new height
                                    note.setLayoutParams(editTextParams);
                                    sendButton.setLayoutParams(buttonParams);
                                    Log.d("KeyboardStatus", "Keyboard Opened");
                                }
                            } else {
                                if (isKeyboardOpen) {
                                    // Keyboard just closed
                                    isKeyboardOpen = false;
                                    LinearLayout.LayoutParams editTextParams = (LinearLayout.LayoutParams) note.getLayoutParams();
                                    LinearLayout.LayoutParams buttonParams = (LinearLayout.LayoutParams) sendButton.getLayoutParams();
                                    // LinearLayout.LayoutParams buttonParams = (LinearLayout.LayoutParams) button.getLayoutParams();
                                    editTextParams.height = 0;  // Set new height
                                    buttonParams.height = 0;
                                    note.setLayoutParams(editTextParams);
                                    sendButton.setLayoutParams(buttonParams);
                                    // Set your flag to false
                                    Log.d("KeyboardStatus", "Keyboard Closed");
                                }
                            }
                            return true;
                        }
                    });
                } else {
                    // If the EditText loses focus, reset the keyboard flag
                    if (isKeyboardOpen) {
                        isKeyboardOpen = false;
                        Log.d("KeyboardStatus", "Keyboard Closed");
                    }
                }
            }
        });
        timer = new CountDownTimer(1000, 20) {
            @Override
            public void onTick(long millisUntilFinished) {
                // No implementation needed as in Kotlin
            }

            @Override
            public void onFinish() {
                timer.start();
                try {
                    new Handler().postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            searchView.setQueryHint("Search.");
                        }
                    }, 300);
                    new Handler().postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            searchView.setQueryHint("Search..");
                        }
                    }, 500);
                    new Handler().postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            searchView.setQueryHint("Search...");
                        }
                    }, 700);
                    new Handler().postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            searchView.setQueryHint("Search....");
                        }
                    }, 900);
                    new Handler().postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            searchView.setQueryHint("Search.....");
                        }
                    }, 1100);
                    new Handler().postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            searchView.setQueryHint("Search......");
                        }
                    }, 1300);
                } catch (Exception e) {
                    Log.e("Error", "Error: " + e.toString());
                }
            }
        }.start();
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                return false; // You can perform any actions when the user submits the query
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                // Call the filter method when query changes
                isSearchByCategory = false; // Reset to name-based search
                adapter.getFilter().filter(newText);
                return true;
            }
        });
        DisplayMetrics dm = new DisplayMetrics();
        getWindowManager().getDefaultDisplay().getMetrics(dm);
        int width=dm.widthPixels/12;

        initiateButtons(btnBack, R.id.btn_back);
        initiateButtons(btnHome, R.id.btn_home);

        LinearLayout layout = (LinearLayout)findViewById(R.id.layoutBg);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.MATCH_PARENT);
        params.setMargins(width, 0, width, 0);
        layout.setLayoutParams(params);

        HeaderTitleTv = (TextView)findViewById(R.id.txtTitleName);
        CodeNoTv = (TextView)findViewById(R.id.txtSOCode);
        HeaderTitleTv.setText("Send to Area office");
        CodeNoTv.setText(getPreference("SO"));

        Intent i= getIntent();

        recyclerView =findViewById(R.id.list);
        String query = "";
        query = "SELECT P.product_id,P.product_name,P.base_unit_id,P.product_category_id FROM products P WHERE product_type_id='1' group by P.product_id,P.so_id,P.product_name,P.quantity,P.product_category_id,P.product_type_id ORDER BY P.product_order ASC";

        Cursor c = db.rawQuery(query);

        if (c!=null){
            if (c.moveToFirst()){
                do {
                    Log.e("ProductName",c.getString(0));
                    Log.e("ProductId",c.getString(1));
                    productList.add(new NcpRequisitionModel(c.getString(0),c.getString(1),c.getString(2),c.getString(3)));
                }while (c.moveToNext());
            }
        }
        LinearLayoutManager linearLayoutManager=new LinearLayoutManager(NcpRequisition.this);
        adapter=new NcpRequisitionAdapter(NcpRequisition.this,productList);
        recyclerView.setLayoutManager(linearLayoutManager);
        recyclerView.setAdapter(adapter);


        sendButton.setOnClickListener(v -> {
            MakeReqNumber(true);
            JSONObject jsonObject=new JSONObject();
            JSONArray jsonArray=new JSONArray();
            // Get selected products
            List<NcpRequisitionModel> selectedProducts = adapter.getCheckedProduct();

            if (!isInternetOn(getApplicationContext())) {
                Toast.makeText(getApplicationContext(), "Your device have no internet connectivity!", Toast.LENGTH_LONG).show();
                return;
            }
            // Check if any product is selected
            if (selectedProducts.isEmpty()) {
                Toast.makeText(this, "No product select", Toast.LENGTH_SHORT).show();
                return;
            }

            // Validate quantities for all selected products
            for (NcpRequisitionModel product : selectedProducts) {
                String productName = product.getProductName();
                String quantity = product.getQuantity();
                String batchNumber = product.getBatchNumber();
                String expDate = product.getExpireDate();

                // Check if quantity is valid
                if (quantity == null || quantity.isEmpty() || quantity.equals("Qty")) {
                    Toast.makeText(this, "Please provide a valid data for " + productName, Toast.LENGTH_SHORT).show();
                    return; // Exit if any product has invalid data
                }
            }
            // Check ncp type
            if (typeID.equals("0")) {
                Toast.makeText(this, "Please select NCP type", Toast.LENGTH_SHORT).show();
                return;
            }
            AlertDialog.Builder alertDialogBuilder = new AlertDialog.Builder(
                    NcpRequisition.this);
            alertDialogBuilder
                    .setMessage("Are you sure went to create ncp requisition?")
                    .setCancelable(false)
                    .setNegativeButton("Yes", new DialogInterface.OnClickListener() {
                        public void onClick(DialogInterface dialog, int id) {
                            dialog.cancel();
                            // Proceed with saving only if all products are valid
                            for (NcpRequisitionModel product : selectedProducts) {
                                JSONObject dataObject=new JSONObject();
                                String productId = product.getProductId();
                                String quantity = product.getQuantity();
                                String baseUnit = product.getUnit();
                                String batchNumber = product.getBatchNumber();
                                String expireDate = product.getExpireDate();

                                // Log valid products
                                Log.e("Selected Product", product.getProductName() + " - Qty: " + quantity + " - Product ID: " + productId + " - Base Uit: "+ baseUnit + " - Batch Number: "+ batchNumber + " - Exp Date: "+ expireDate);
                                // Prepare the requisition details map
                                HashMap<String, String> reqDetailsMap = new HashMap<>();
                                reqDetailsMap.put("challan_no", reqNumber);
                                reqDetailsMap.put("product_id", productId);
                                reqDetailsMap.put("quantity", quantity);
                                try {
                                    dataObject.put("requisition_no",reqNumber);
                                    dataObject.put("product_id",productId);
                                    dataObject.put("quantity",quantity);
                                    dataObject.put("measurement_unit_id",baseUnit);
                                   // dataObject.put("batch_no",batchNumber);
                                    //dataObject.put("expire_date",expireDate);
                                } catch (JSONException e) {
                                    throw new RuntimeException(e);
                                }
                                jsonArray.put(dataObject);
                            }

                            // Prepare and insert data for the requisition
                            HashMap<String, String> reqMap = new HashMap<>();
                            reqMap.put("requisition_no", reqNumber);
                            reqMap.put("office_id", getPreference("Office_Id"));
                            reqMap.put("territory_id", getPreference("Territory_Id"));
                            reqMap.put("so_id", getPreference("SO"));
                            reqMap.put("mac", getPreference("mac_number"));
                            reqMap.put("requisition_date", ParentActivity.getCurrentDate());
                            reqMap.put("isPushed", "0");
                            reqMap.put("note", note.getText().toString());
                            Log.e("Store_Id",getPreference("Store_Id"));
                            Log.e("Office_Id",getPreference("Office_Id"));
                            try {
                                jsonObject.put("challan_no",reqNumber);
                                jsonObject.put("store_id",getPreference("Store_Id"));
                                jsonObject.put("sales_person_id", getPreference("SO"));
                                jsonObject.put("mac", getPreference("mac_number"));
                                jsonObject.put("ncp_type",typeID);
                                jsonObject.put("date",ParentActivity.getCurrentDate());
                                jsonObject.put("remarks",note.getText().toString());
                                jsonObject.put("office_id",getPreference("Office_Id"));
                                jsonObject.put("details",jsonArray);

                            } catch (JSONException e) {
                                throw new RuntimeException(e);
                            }
                            Log.e("PostData",jsonObject.toString());
                            new AsyncNcpMemo(jsonObject).execute();
                        }
                    });
            alertDialogBuilder.setPositiveButton("Cancel", new DialogInterface.OnClickListener() {
                public void onClick(DialogInterface dialog, int id) {
                    dialog.cancel();
                }

            });
            AlertDialog alertDialog = alertDialogBuilder.create();
            alertDialog.show();


        });

    }
    class AsyncNcpMemo extends AsyncTask<String, String, String> {
        JSONObject sendData;
        public AsyncNcpMemo(JSONObject jsonObject) {
            this.sendData = jsonObject;
        }
        @Override
        protected void onPreExecute() {

            super.onPreExecute();

            pDialog = new ProgressDialog(NcpRequisition.this);
            pDialog.setMessage("Create Ncp Requisition Please wait.....");
            pDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            pDialog.setIndeterminate(false);
            pDialog.setCancelable(false);
            pDialog.show();

        }

        @Override
        protected String doInBackground(String... args) {

            try {

                String url = URL.SubmitNCPRequisition;
                Log.e("url",url);
                String response = JsonParse.makeServiceCall(url, sendData.toString());

                    new Handler(Looper.getMainLooper()).post(new Runnable() {
                        @Override
                        public void run() {
                          try {
                              JSONObject jsonObject=new JSONObject(response);
                              JSONObject dataObject=jsonObject.getJSONObject("temp_return_challan");
                              Toast.makeText(getApplicationContext(),dataObject.getString("message"),Toast.LENGTH_SHORT).show();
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
                      Intent idd = new Intent(NcpRequisition.this, SO_Product_Return_NCP_ListActivity.class);
                      startActivity(idd);
                      finish();
                }
            });
        }

    }
    private void NcpTypeData()
    {
        typeIdArray.clear();
        typeNameArray.clear();
        typeIdArray.add("0");
        typeNameArray.add("Select Type");
        Cursor c = db.rawQuery("SELECT * FROM ncp_remarks_list");
        if (c != null) {
            if (c.moveToFirst()) {
                do {

                    String id = c.getString(c.getColumnIndex("remarks_id"));
                    String name = c.getString(c.getColumnIndex("name"));

                    typeIdArray.add(id);
                    typeNameArray.add(name);

                } while (c.moveToNext());
            }

            ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(NcpRequisition.this,R.layout.spinner_text, typeNameArray);
            dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            ncpTypeSpinner.setAdapter(dataAdapter);
        }
    }
    private void ProductCategoryParse() {
        String proIn = "IN(";
        Cursor c1 = db.rawQuery("SELECT  VS.product_category_id FROM van_stocks VS INNER JOIN products P ON(P.product_id = VS.product_id) where VS.so_id=" + "'" + getPreference("SO") + "' AND VS.quantity >0 and P.product_type_id IN (1,2,3)");
        Log.e("VanSizeRow", "count..........." + c1.getCount());

        if (c1 != null) {
            if (c1.moveToFirst()) {
                do {

                    String product_id = c1.getString(0);
                    proIn = proIn + "'" + product_id + "'" + ",";

                } while (c1.moveToNext());
            }
            //Log.e("proIn", " "+proIn);
            if (proIn != "IN(")
                proIn = proIn.substring(0, proIn.length() - 1);
        }
        proIn = proIn + ")";
        Log.e("proIn111111.", " " + proIn);


        ProductCategoryID.add("00");
        ProductCategoryName.add("All");
        Cursor c = db.rawQuery("SELECT * FROM product_categories");
        //  Cursor c = db.rawQuery("SELECT * FROM product_categories where so_id=" + "'" + getPreference("SO") + "' AND category_id " + proIn);
        Log.e("CATEGORY COUNT:", "count..." + c.getCount());

        if (c != null) {
            if (c.moveToFirst()) {
                do {

                    String product_category_id = c.getString(c.getColumnIndex("category_id"));
                    String product_category_name = c.getString(c.getColumnIndex("category_name"));

                    ProductCategoryID.add(product_category_id);
                    ProductCategoryName.add(product_category_name);

                } while (c.moveToNext());
            }
            ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(NcpRequisition.this, R.layout.spinner_text, ProductCategoryName);
            dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            ProductCategorySp.setAdapter(dataAdapter);

        }

    }
    private boolean isKeyboardShown(View rootView) {
        /* 128dp = 32dp * 4, minimum button height 32dp and generic 4 rows soft keyboard */
        final int SOFT_KEYBOARD_HEIGHT_DP_THRESHOLD = 128;

        Rect r = new Rect();
        rootView.getWindowVisibleDisplayFrame(r);
        DisplayMetrics dm = rootView.getResources().getDisplayMetrics();
        /* heightDiff = rootView height - status bar height (r.top) - visible frame height (r.bottom - r.top) */
        int heightDiff = rootView.getBottom() - r.bottom;
        /* Threshold size: dp to pixels, multiply with display density */
        boolean isKeyboardShown = heightDiff > SOFT_KEYBOARD_HEIGHT_DP_THRESHOLD * dm.density;

        Log.d(TAG, "isKeyboardShown ? " + isKeyboardShown + ", heightDiff:" + heightDiff + ", density:" + dm.density
                + "root view height:" + rootView.getHeight() + ", rect:" + r);

        return isKeyboardShown;
    }
    // Adjust the height of the EditText and Button when the keyboard is open
    private void adjustViewsForKeyboard() {
        // Example: Reduce EditText height and Button height when keyboard is shown
        LinearLayout.LayoutParams editTextParams = (LinearLayout.LayoutParams) note.getLayoutParams();
        // LinearLayout.LayoutParams buttonParams = (LinearLayout.LayoutParams) button.getLayoutParams();

        editTextParams.height = 70;  // Set new height
        //buttonParams.height = 100;    // Set new height

        note.setLayoutParams(editTextParams);
        // button.setLayoutParams(buttonParams);
    }

    // Reset the height of EditText and Button when the keyboard is hidden
    private void resetViewsToNormal() {
        // Reset to original sizes
        LinearLayout.LayoutParams editTextParams = (LinearLayout.LayoutParams) note.getLayoutParams();
        // LinearLayout.LayoutParams buttonParams = (LinearLayout.LayoutParams) button.getLayoutParams();

        editTextParams.height = 50;
        // buttonParams.height = LinearLayout.LayoutParams.WRAP_CONTENT;

        note.setLayoutParams(editTextParams);
        // button.setLayoutParams(buttonParams);
    }
    public void MakeReqNumber(Boolean number) {
        final Calendar c = Calendar.getInstance();
        year1 = c.get(Calendar.YEAR);
        month1 = c.get(Calendar.MONTH);
        day1 = c.get(Calendar.DAY_OF_MONTH);

        String day = "", month = "", year;


        String year_ = String.valueOf(year1);
        year = year_.substring(2, 4);


        if (day1 < 10)
            day = "0" + String.valueOf(day1);
        else
            day = String.valueOf(day1);
        if (month1 + 1 < 10)
            month = "0" + String.valueOf(month1 + 1);
        else
            month = String.valueOf(month1 + 1);
        date = year1 + "-" + month + "-" + day;
        Log.e("FiscalYearID", TempData.OutletID);
        Log.e("SO", getPreference("SO"));
        Log.e("Day", day);
        Log.e("year", year);
        Log.e("Month", month);
        Log.e("Hour", "" + c.get(c.HOUR_OF_DAY));
        Log.e("Minute", "" + c.get(c.MINUTE));
        Log.e("SECOND", "" + c.get(c.SECOND));

        if (number) {
            reqNumber = "C"+getPreference("SO") + year + day + month + getCurrentTime24ForMemo();
        }
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        // TODO Auto-generated method stub
        if(keyCode==KeyEvent.KEYCODE_BACK)
        {
            Intent idd = new Intent(NcpRequisition.this, SO_Product_Return_NCP_ListActivity.class);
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

            Intent idd = new Intent(NcpRequisition.this, SO_Product_Return_NCP_ListActivity.class);
            startActivity(idd);
            finish();
        }

        else if(v.getId()==R.id.btn_home){
            Intent intent = new Intent(NcpRequisition.this, MainActivity.class);
            startActivity(intent);
            finish();
        }

    }
}