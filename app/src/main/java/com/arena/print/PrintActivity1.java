package com.arena.print;


import static com.arena.print.P25Connector.SPP_UUID;
import static com.arena.smc.sales.MemoDetails.discount_info;
import static com.arena.smc.util.TempData.BonusShowList;
import static com.arena.smc.util.TempData.discountmap;
import static com.arena.smc.util.TempData.oldDevice;

import android.Manifest;
import android.app.Activity;
import android.app.ProgressDialog;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothSocket;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.media.MediaScannerConnection;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.text.SpannableStringBuilder;
import android.util.Log;
import android.view.KeyEvent;
import android.view.Menu;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.RequiresApi;
import androidx.core.app.ActivityCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.arena.smc.adaper.AdapterForMemoDetails;
import com.arena.smc.sales.DatabaseHandler;
import com.arena.smc.sales.MemoDetails;
import com.arena.smc.sales.OutletAccountActivity;
import com.arena.smc.sales.R;
import com.arena.smc.sales.SalesOrderDetailsActivity;
import com.arena.smc.util.ParentActivity;
import com.arena.smc.util.TempData;
import com.rt.printerlibrary.bean.BluetoothEdrConfigBean;
import com.rt.printerlibrary.bean.PrinterStatusBean;
import com.rt.printerlibrary.connect.PrinterInterface;
import com.rt.printerlibrary.enumerate.CommonEnum;
import com.rt.printerlibrary.exception.SdkException;
import com.rt.printerlibrary.factory.connect.BluetoothFactory;
import com.rt.printerlibrary.factory.connect.PIFactory;
import com.rt.printerlibrary.factory.printer.PrinterFactory;
import com.rt.printerlibrary.factory.printer.ThermalPrinterFactory;
import com.rt.printerlibrary.observer.PrinterObserver;
import com.rt.printerlibrary.observer.PrinterObserverManager;
import com.rt.printerlibrary.printer.RTPrinter;
import com.rt.printerlibrary.utils.PrintStatusCmd;
import com.rt.printerlibrary.utils.PrinterStatusPareseUtils;

import org.json.JSONArray;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.lang.reflect.Method;
import java.nio.ByteBuffer;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

public class PrintActivity1 extends ParentActivity implements PrinterObserver {
    private static String hexStr = "0123456789ABCDEF";
    private static String[] binaryArray = {"0000", "0001", "0010", "0011",
            "0100", "0101", "0110", "0111", "1000", "1001", "1010", "1011",
            "1100", "1101", "1110", "1111"};

    String alphabet[]= {"A","B","C","D","E","F","G","H","I","J","K","L","M","N","O","P","Q","R","S","T","U","V","W","X","Y","Z"};

    private RTPrinter rtPrinter =BaseApplication.getInstance().getRtPrinter();
    private PrinterInterface curPrinterInterface = null;
    private Object configObj;
    BluetoothEdrConfigBean bluetoothEdrConfigBean;
    private Button mConnectBtn;
    ImagePrintActivity imp;
    private Button mEnableBtn;
    private Button mPrintDemoBtn;
    String JSONResponse_Route = "";
    private Spinner mDeviceSp;
    BluetoothDevice mmDevice;
    private ProgressDialog mProgressDlg;
    private ProgressDialog mConnectingDlg;
    public BluetoothSocket mmSocket;
    private BluetoothAdapter mBluetoothAdapter;
    ProgressDialog pDialog;
    private P25Connector mConnector;
    JSONArray OrderList = null;
    JSONArray details = null;
    String invoice_no = "", shop_code = "", total_priceMain = "", date = "", memo_date = "";
    public static final int FROM_HTML_MODE_LEGACY = 0;
    String appName = "";
    String appContent = "";
    String initialContent = "";
    String OutlateBold = "";
    String body = "";
    int runcount = 0;
    ProgressDialog progressDialog;
    String bottomContent = "";
    String boldtext = "";
    String boldthanku = "";
    ArrayList<String> productList = new ArrayList<String>();
    ArrayList<String> quantityList = new ArrayList<String>();
    ArrayList<String> PriceList = new ArrayList<String>();
    String vat;
    String totaltext = "";
    String othertotal = "";
    String centerbin = "";
    String address = "";
    String totalvat = "";
    String totalprice = "", received_amt, flag;
    private PrinterFactory printerFactory;
    private ArrayList<BluetoothDevice> mDeviceList = new ArrayList<BluetoothDevice>();
    DatabaseHandler db;
    //Create image------------------------------------------------------------------
    ProgressDialog pd;
    Button saveButton;
    LinearLayout savingLayout;
    TextView area_office, outlet_name_category_address, market_thana, order_memo_no_date, txtBonusPolicy, discounttv, Recived, refund,freeprofuct,hin2;
    TextView discountTxt, bonus, gift, total_bill, discount, vatCal, vat_cal_bonus,net_payable, sr_db_name;
    View viewBonuslist;
    private RecyclerView printRecylerview,nonSellAbleProduct;

    private PrintRecyclerAdapter mAdapter;
    private PrintUnitRecyclerAdapter nAdapter;
    LinearLayout extra;
    private int f = 0;
    ProgressDialog p;

    LinearLayout nonsellablelay;
    //private static final String SPP_UUID = "00001101-0000-1000-8000-00805F9B34FB";
    boolean disconnect= true;
    double bonusvat = 0.0;
    Double totalSD = 0.0;
    TextView totaSDText,totalSDInVat;
    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        setContentView(R.layout.test_print);
        db = new DatabaseHandler(this);
        nonsellablelay = findViewById(R.id.vatdetails);
        vat_cal_bonus = (TextView) findViewById(R.id.vat_cal_bonus);
        Log.e("print1activity", "onCreate: ");
        Log.e("mytest",  TempData.BonusArrayList.size()+" log");




//       for (int i = 0 ; i<TempData.BonusArrayList.size() ; i++) {
//           Log.e("TanvirDateCheck",getbonusvat(TempData.BonusArrayList.get(i))+"");
//          bonusvat += getbonusvat(TempData.BonusArrayList.get(i),);
//      }
//
//        for (int i = 0 ; i<TempData.GiftArrayList.size() ; i++) {
//            Log.e("TanvirDateCheck1",getbonusvat(TempData.BonusArrayList.get(i))+"");
//            bonusvat += getbonusvat(TempData.GiftArrayList.get(i));
//        }
      //  BaseApplication.getInstance().setRtPrinter(null);

      freeprofuct =   findViewById(R.id.freeprofuct);

        Log.e("bonusvat", bonusvat+"");
        //vat_cal_bonus.setText("Total Vat: "+ ParentActivity.SpecialroundTwoDecimals(bonusvat+""));
        //Start--Create image for print android ----------------------------
        progressDialog = new ProgressDialog(this);
        progressDialog.setTitle("Please Wait Printer Getting Ready");
        progressDialog.setCancelable(true);

        ActivityCompat.requestPermissions(PrintActivity1.this,
                new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE}, 1);
        savingLayout = (LinearLayout) findViewById(R.id.layout_save_image);

        /*---------------------- new printer sdk code ---------------------*/

        pd = new ProgressDialog(PrintActivity1.this);
        saveButton = (Button) findViewById(R.id.btnSave);

           /* BaseApplication.instance.setCurrentCmdType(BaseEnum.CMD_ESC);
            printerFactory = new ThermalPrinterFactory();
            rtPrinter = printerFactory.create();
            rtPrinter.setPrinterInterface(curPrinterInterface);
            PrinterObserverManager.getInstance().add(this);*/

        /*------------------- new printer sdk code ----------------------------- */
        saveButton.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {

                Log.e("this", "clicks");
                SaveClick(v); // Save converted layout image to storage

            }
        });

        printRecylerview = (RecyclerView) findViewById(R.id.product_list_recycler_view);
        nonSellAbleProduct = (RecyclerView) findViewById(R.id.non_sell_able_product);
        printRecylerview.setNestedScrollingEnabled(false);
        nonSellAbleProduct.setNestedScrollingEnabled(false);
        Log.e("size", TempData.INVOICE_DETAILS.size() + "");

        RecyclerView.LayoutManager mLayoutManager = new LinearLayoutManager(getApplicationContext(), LinearLayoutManager.VERTICAL,
                false) {

            @Override
            public boolean canScrollHorizontally() {
                return false;
            }
        };

        RecyclerView.LayoutManager nLayoutManager = new LinearLayoutManager(getApplicationContext(), LinearLayoutManager.VERTICAL,
                false) {

            @Override
            public boolean canScrollHorizontally() {
                return false;
            }
        };
        totaSDText=findViewById(R.id.totalSD);
        totalSDInVat=findViewById(R.id.totalSDInVat);
        printRecylerview.setLayoutManager(mLayoutManager);
        nonSellAbleProduct.setLayoutManager(nLayoutManager);
        mAdapter = new PrintRecyclerAdapter(this, TempData.INVOICE_DETAILS);
        Log.e("BonusShowList", BonusShowList.size()+"");
         ArrayList<HashMap<String, String>> nonsellable = new ArrayList<HashMap<String, String>>();
         nonsellable.clear();
         nonsellable.addAll(TempData.BonusShowList);
         nonsellable.addAll(TempData.GiftArrayList);
         if (nonsellable.size()==0){
             nonsellablelay.setVisibility(View.GONE);
             totalSDInVat.setVisibility(View.GONE);
             totaSDText.setVisibility(View.VISIBLE);
         }
        nAdapter = new PrintUnitRecyclerAdapter(this, nonsellable,db);
        printRecylerview.setAdapter(mAdapter);
        nonSellAbleProduct.setAdapter(nAdapter);

        area_office = (TextView) findViewById(R.id.area_office);
        outlet_name_category_address = (TextView) findViewById(R.id.outlet_name_category_address);
        market_thana = (TextView) findViewById(R.id.market_thana);
        order_memo_no_date = (TextView) findViewById(R.id.order_memo_no_date);
        extra = (LinearLayout) findViewById(R.id.extra);

        discountTxt = (TextView) findViewById(R.id.discountTxt);
        discounttv = (TextView) findViewById(R.id.discounttv);
        Recived = (TextView) findViewById(R.id.Recived);
        refund = (TextView) findViewById(R.id.refund);
        bonus = (TextView) findViewById(R.id.bonus);
        txtBonusPolicy = (TextView) findViewById(R.id.txtBonusPolicy);
        total_bill = (TextView) findViewById(R.id.total_bill);
        discount = (TextView) findViewById(R.id.discount);
        vatCal = (TextView) findViewById(R.id.vatCal);
        hin2 = (TextView) findViewById(R.id.hin2);

        net_payable = (TextView) findViewById(R.id.net_payable);
        sr_db_name = (TextView) findViewById(R.id.sr_db_name);
        gift = (TextView) findViewById(R.id.gift);
        viewBonuslist = (View) findViewById(R.id.viewBonuslist);
        //showBluetoothDeviceChooseDialog();
        Bundle b = getIntent().getExtras();


        final String FROM = b.getString("From");
         p =new ProgressDialog(this);
        p.setTitle("Loading");
        p.show();

        totalprice = b.getString("total_price");
        flag = b.getString("flag");

        received_amt = b.getString("received_amt");
        if (received_amt == null) {
            //received_amt=totalprice;
        }

        Log.e("log_received_amt", received_amt);

        Button btnLastMemo = findViewById(R.id.btnLastMemo);

        btnLastMemo.setOnClickListener(v -> {
            // TODO Auto-generated method stub
            /*if (rtPrinter != null && rtPrinter.getPrinterInterface() != null) {
                rtPrinter.disConnect();
            }*/
            if (FROM.equalsIgnoreCase("SalesOrderDetails")) {
                TempData.Flag = "1";

                startActivity(new Intent(PrintActivity1.this, OutletAccountActivity.class));
                finishAffinity();
            } else if (FROM.equalsIgnoreCase("MemoDetails")) {
                TempData.Flag = "1";

                TempData.editMemo = "";
                TempData.SalesMemoNo = "";
                TempData.From_App = "";

                startActivity(new Intent(PrintActivity1.this, MemoDetails.class));
                finishAffinity();
            }

        });

        new Handler().postDelayed(() -> {
            try {
                MakeText();
                Log.e("size12", String.valueOf(nonsellable.size()));
                if(nonsellable.size()!=0){
                    try {
                        totalSDInVat.setVisibility(View.VISIBLE);
                        Log.e("myTotalSD",totalSD.toString());
                        totaSDText.setVisibility(View.GONE);
                    }catch (NumberFormatException e){
                        e.printStackTrace();
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }, 1000);

        mBluetoothAdapter = BluetoothAdapter.getDefaultAdapter();
        mConnectBtn = findViewById(R.id.btn_connect);
        mEnableBtn = findViewById(R.id.btn_enable);
        mPrintDemoBtn = findViewById(R.id.btn_print_demo);

        mDeviceSp = findViewById(R.id.sp_device);



        mBluetoothAdapter = BluetoothAdapter.getDefaultAdapter();

        if (mBluetoothAdapter == null) {
            showUnsupported();
        } else {
            if (!mBluetoothAdapter.isEnabled()) {
                showDisabled();
            } else {
                showEnabled();

                Set<BluetoothDevice> pairedDevices = mBluetoothAdapter.getBondedDevices();

                if (pairedDevices != null) {
                    mDeviceList.addAll(pairedDevices);

                    updateDeviceLis();
                }
            }
                if (rtPrinter==null) {
                    BaseApplication.instance.setCurrentCmdType(BaseEnum.CMD_ESC);
                    printerFactory = new ThermalPrinterFactory();
                    rtPrinter = printerFactory.create();
                    rtPrinter.setPrinterInterface(curPrinterInterface);
                }
              PrinterObserverManager.getInstance().clear();
                PrinterObserverManager.getInstance().add(this);


            if (BaseApplication.getInstance().getRtPrinter() == null) {
                //showDisonnected();
            }

           /* try {

                mProgressDlg = new ProgressDialog(this);

                mProgressDlg.setMessage("Scanning...");
                mProgressDlg.setCancelable(false);
                mProgressDlg.setButton(DialogInterface.BUTTON_NEGATIVE, "Cancel", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        dialog.dismiss();
                        mBluetoothAdapter.cancelDiscovery();
                    }
                });


                mConnectingDlg = new ProgressDialog(this);

                mConnectingDlg.setMessage("Connecting...");

                mConnectingDlg.setCancelable(false);

                mConnector = new P25Connector(new P25Connector.P25ConnectionListener() {

                    @Override
                    public void onStartConnecting() {
                        mConnectingDlg.show();
                    }

                    @Override
                    public void onConnectionSuccess() {
                        mConnectingDlg.dismiss();
                        // showConnected();
                    }

                    @Override
                    public void onConnectionFailed(String error) {
                        mConnectingDlg.dismiss();
                    }

                    @Override
                    public void onConnectionCancelled() {
                        mConnectingDlg.dismiss();
                    }

                    @Override
                    public void onDisconnected() {
                        //showDisonnected();
                    }
                });
            } catch (Exception e) {
                e.printStackTrace();
            }*/

            /* printer connecttion state change if connected */
            String connected_state = String.valueOf(rtPrinter.getConnectState());
            Log.e("printer state initial", "Printer :" + connected_state);
            Log.e("printer state initial interface", "Printer :" + rtPrinter.getPrinterInterface());
            Log.e("printer state interface", "Printer :" + CommonEnum.CONNECT_STATE_SUCCESS);;
            if(connected_state.equals("Connected")){
                f = 1;
                showConnected();
            } else {
                f = 0;
                showDisonnected();
            }
            //enable bluetooth
            mEnableBtn.setOnClickListener(new OnClickListener() {
                @Override
                public void onClick(View v) {
                    try {
                        Intent intent = new Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE);
                        startActivityForResult(intent, 1000);

                    } catch (Exception e) {
                        Toast.makeText(PrintActivity1.this, "Please enable bluetooth!", Toast.LENGTH_LONG).show();
                    }
                }
            });






            //connect/disconnect
            mConnectBtn.setOnClickListener(new OnClickListener() {
                @Override
                public void onClick(View arg0) {


                    try {

                        Log.e("Click_Connect", "Click_Connect"+f);

                        Log.e("printer state above if", "Printer " + rtPrinter.getConnectState());

                        if (f == 0) {
                            String connected_state = String.valueOf(rtPrinter.getConnectState());

                            if(!connected_state.equals("Connected")){
                               // f = 1;
                                Log.e("show","dailog");
                               // progressDialog.show();
                                configObj = new BluetoothEdrConfigBean(mDeviceList.get(mDeviceSp.getSelectedItemPosition()));

                                Log.e("selectedItemPos", String.valueOf(mDeviceList.get(mDeviceSp.getSelectedItemPosition())));

                                TempData.selectedDevice=String.valueOf(mDeviceSp.getSelectedItemPosition());

                                bluetoothEdrConfigBean = (BluetoothEdrConfigBean) configObj;

                                Log.e("printer state cn", "Printer " + rtPrinter.getConnectState());
                                disconnect=true;
                                connectBluetooth(bluetoothEdrConfigBean);

                              //  showConnected();
                                Log.e("printer state cn after", "Printer " + rtPrinter.getConnectState());
                            }else {
                                showConnected();
                            }
                        } else {

                            Log.e("printer state", "Printer " + rtPrinter.getConnectState());

                            String connected_state = String.valueOf(rtPrinter.getConnectState());
                            if (rtPrinter != null && rtPrinter.getPrinterInterface() != null) {
                                rtPrinter.disConnect();
                            }

                            Log.e("printer state below if", "Printer " + rtPrinter.getConnectState()+disconnect);
                            Log.e("disconnect",disconnect+"");
                            disconnect=false;
                           showDisonnected();

                            //f = 0;
                        }

                    } catch (Exception e) {
                        Toast.makeText(PrintActivity1.this, "Please pair your mobile with bluetooth printer!", Toast.LENGTH_LONG).show();
                    }



                }
            });


            //print demo text
            mPrintDemoBtn.setOnClickListener(v -> {

            });
        }

        IntentFilter filter = new IntentFilter();

        filter.addAction(BluetoothAdapter.ACTION_STATE_CHANGED);
        filter.addAction(BluetoothDevice.ACTION_FOUND);
        filter.addAction(BluetoothDevice.ACTION_BOND_STATE_CHANGED);
        filter.addAction(BluetoothAdapter.ACTION_DISCOVERY_STARTED);
        filter.addAction(BluetoothAdapter.ACTION_DISCOVERY_FINISHED);

        registerReceiver(mReceiver, filter);
        // registerReceiver(mReceiver, new IntentFilter("android.bleutooth.device.action.UUID"));

        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {


               Connect();
            }
        },100)    ;




    }

    private double getbonusvat(HashMap<String, String> map) {

        HashMap<String,Double> vatandPrice = CheckBonusVat(map.get("product_id"));
        Log.e("product_id"+map.get("product_id"), vatandPrice.toString() +"  "+getproductQtyinbase(map.get("product_id"),map.get("Unit_id")));

        return (calculateVat(vatandPrice.get("vat"),vatandPrice.get("price"),map.get("product_id"))*Double.parseDouble(map.get("quantity")));

    }

    private Double calculateVat(Double vatvalues,Double product_price, String product_id) {



        vatvalues = vatvalues + 100;


//        if (discountmap.get(product_id) != null) {
//            Log.e("product_priceb" + product_id, product_price + "");
//            product_price = product_price - Double.parseDouble(discountmap.get(product_id));
//            Log.e("product_pricea" + product_id, product_price + "");
//        }
        Double vatprice = product_price - product_price * 100 / vatvalues;
        Log.e("VatDetails",vatprice+" "+product_price+" "+vatvalues );
        return vatprice;
    }


    public Double getgeneralPrice(String product_id, String memodate) {

        String minQty = "1";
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
                "left join product_price_other_for_slabs_v2  pc_for_special on pc_for_special.product_combination_id=pc.slab_id and pc_for_special.type=1 and pc_for_special.reference_id in (" + " " + ")\n" +
                "left join product_price_other_for_slabs_v2 pc_for_outlet_category on pc_for_outlet_category.product_combination_id=pc.slab_id and pc_for_outlet_category.type=2 " + "\n" +
                "where pc.min_quantity <=" + minQty + " and pc.product_id=" + product_id + "\n" + "\n" +
                "order by pc.effective_date desc,pc.min_quantity desc,pc_for_special.reference_id desc,pc_for_outlet_category.reference_id desc\n" +
                "limit 1";

        Log.e("SG_ID_QUERY:", query2);
        Cursor cursor = db.rawQuery(query2);
        cursor.moveToFirst();

        return cursor.getDouble(3);
    }


    public Double CheckVat(String product_id) {
        Double vat = 0.00;
        try {
            String queryforvat = "SELECT vat From product_prices WHERE product_id='" + product_id + "' AND effective_date=(SELECT max(effective_date) from product_prices where product_id='" + product_id + "' AND has_combination=0 AND effective_date<='" + TempData.MemoDate + "') AND has_combination=0 ORDER BY  vat DESC LIMIT 1";
           // Log.e("queryvatnormal", queryforvat);
            Cursor cursorvat = db.rawQuery(queryforvat);

            if (cursorvat.getCount() > 0) {
                try {
                    if (cursorvat.moveToFirst()) {
                        do {
                            vat = cursorvat.getDouble(0);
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

    public HashMap<String,Double> CheckBonusVat(String product_id) {
        Double vat = 0.00;

        HashMap<String,Double> map = new HashMap<>();
        map.put("vat",0.00);
        map.put("price",0.00);
        try {
            String queryforvat = "select price,vat from "+DatabaseHandler.TABLE_NCP_PRICE_AND_VAT+" where product_id='"+product_id+"'";
            // Log.e("queryvatnormal", queryforvat);
            Cursor cursorvat = db.rawQuery(queryforvat);

            if (cursorvat.getCount() > 0) {
                try {
                    if (cursorvat.moveToFirst()) {
                        do {
                            vat = cursorvat.getDouble(0);
                            map.put("vat",cursorvat.getDouble(1));
                            map.put("price",cursorvat.getDouble(0));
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
        return map;
    }

    public Double getPriecForNonSellable(String product_id) {
        Double vat = 0.00;
        try {
            String queryforvat = "select price,vat from "+DatabaseHandler.TABLE_NCP_PRICE_AND_VAT+" where product_id='"+product_id+"'";
            // Log.e("queryvatnormal", queryforvat);
            Cursor cursorvat = db.rawQuery(queryforvat);

            if (cursorvat.getCount() > 0) {
                try {
                    if (cursorvat.moveToFirst()) {
                        do {
                            vat = cursorvat.getDouble(0);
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
    private String getsaleUnit(String product_id) {

        Cursor c = db.rawQuery("select sale_unit_id from products where  product_id='" + product_id + "'");
        c.moveToFirst();
        if (c != null && c.getCount() > 0) {

            return c.getString(0);

        } else
            return "7";

    }
    private Double getproductQtyinbase(String product_id, String measurement_unit_id) {
        if (measurement_unit_id == null || measurement_unit_id.equalsIgnoreCase("null")) {
            return 0.00;
        }

        String saleunit_id = getsaleUnit(product_id);
        Double quantityd = 0.0;
        Double measurement_unit_idd = Double.parseDouble(measurement_unit_id);

        if (measurement_unit_idd == Double.parseDouble(saleunit_id)) {
            return 1.00;
        } else {

            Cursor cursor = db.rawQuery("select qty_in_base from unit_details where product_id='" + product_id + "' and measurement_unit_id ='" + measurement_unit_id + "'");

            cursor.moveToFirst();

            if (cursor.getCount() > 0 && cursor != null) {

               // quantityd = quantityd * cursor.getDouble(0);
                cursor.close();
                Log.e("quantityd*", quantityd + "");
                Cursor cursor1 = db.rawQuery("select qty_in_base from unit_details where product_id='" + product_id + "' and measurement_unit_id ='" + saleunit_id + "'");

                cursor1.moveToFirst();

                if (cursor1.getCount() > 0 && cursor1 != null) {
                    quantityd= cursor1.getDouble(0);
                  /*  quantityd = quantityd / cursor1.getDouble(0);
                    quantityd = Double.parseDouble(ParentActivity.SpecialroundTwoDecimals(quantityd + ""));
                    Log.e("quantityd/", quantityd + "");*/
                } else {
                    quantityd = cursor.getDouble(0);
                }

                cursor1.close();

            } else {
                Cursor cursor1 = db.rawQuery("select qty_in_base from unit_details where product_id='" + product_id + "' and measurement_unit_id ='" + saleunit_id + "'");

                cursor1.moveToFirst();

                if (cursor1.getCount() > 0 && cursor1 != null) {



                    quantityd =  cursor1.getDouble(0);

                }
                cursor1.close();
            }

            cursor.close();

            //Log.e("quantityd", quantityd + " pn" + getProductName(product_id));

            return quantityd ;

        }

    }

    private void Connect() {


        String connected_state = String.valueOf(rtPrinter.getConnectState());
        Log.e("connected_state",connected_state+"pos "+mDeviceSp.getSelectedItemPosition());
        //String connected_state = String.valueOf(rtPrinter.getConnectState());
        if(connected_state.equals("Connected")){
            showConnected();
        }
        if(!connected_state.equals("Connected") && oldDevice!=null  && mDeviceList.size()>0) {
            configObj = new BluetoothEdrConfigBean(mDeviceList.get(mDeviceSp.getSelectedItemPosition()));
            Log.e("show","dailog");

            Log.e("selectedItemPos", String.valueOf(mDeviceList.get(mDeviceSp.getSelectedItemPosition())));

            TempData.selectedDevice=String.valueOf(mDeviceSp.getSelectedItemPosition());

            bluetoothEdrConfigBean = (BluetoothEdrConfigBean) configObj;

            Log.e("printer state cn", "Printer " + rtPrinter.getConnectState());

            connectBluetooth(bluetoothEdrConfigBean);
        }



    }

    private void connectBluetooth(BluetoothEdrConfigBean bluetoothEdrConfigBean) {
      //  rtPrinter.disConnect();
        PIFactory piFactory = new BluetoothFactory();
        PrinterInterface printerInterface = piFactory.create();
        printerInterface.setConfigObject(bluetoothEdrConfigBean);
        rtPrinter.setPrinterInterface(printerInterface);

        try {
            disconnect=false;
            rtPrinter.connect(bluetoothEdrConfigBean);
            progressDialog.show();
        } catch (Exception e) {
            e.printStackTrace();
            Log.e("Exception", e.getMessage());
        } finally {

        }


        BaseApplication.getInstance().setRtPrinter(rtPrinter);
    }


    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main, menu);

        return true;
    }


    @Override
    public void onPause() {
        if (mBluetoothAdapter != null) {
            if (mBluetoothAdapter.isDiscovering()) {
                mBluetoothAdapter.cancelDiscovery();
            }
        }
        /*------------ old printer sd  object ----------------*/
        /*if (mConnector.isConnected()) {
            try {
                mConnector.disconnect();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }*/
        /*------------ old printer sd  object ----------------*/

        super.onPause();
    }

    @Override
    public void onDestroy() {
        unregisterReceiver(mReceiver);

        super.onDestroy();
    }

    private void showBluetoothDeviceChooseDialog() {
        BluetoothDeviceChooseDialog bluetoothDeviceChooseDialog = new BluetoothDeviceChooseDialog();
        bluetoothDeviceChooseDialog.setOnDeviceItemClickListener(new BluetoothDeviceChooseDialog.onDeviceItemClickListener() {
            @Override
            public void onDeviceItemClick(BluetoothDevice device) {
//				if (TextUtils.isEmpty(device.getName())) {
//					tv_device_selected.setText(device.getAddress());
//				} else {
//					tv_device_selected.setText(device.getName() + " [" + device.getAddress() + "]");
//				}

                //	tv_device_selected.setTag(BaseEnum.HAS_DEVICE);
                //	isConfigPrintEnable(configObj);
            }
        });
        bluetoothDeviceChooseDialog.show(this.getFragmentManager(), null);
    }

    private String[] getArra(ArrayList<BluetoothDevice> data) {
        String[] list = new String[0];

        if (data == null) return list;

        int size = data.size();
        list = new String[size];

        for (int i = 0; i < size; i++) {
            list[i] = data.get(i).getName();
        }

        return list;
    }

    private void showToast(String message) {
        Toast.makeText(getApplicationContext(), message, Toast.LENGTH_SHORT).show();
    }

    private void updateDeviceLis() {

        ArrayAdapter<String> adapter = new ArrayAdapter<String>(this, R.layout.simple_spinner_dropdown_item, getArra(mDeviceList));
        adapter.setDropDownViewResource(R.layout.simple_spinner_dropdown_item);
        adapter.setDropDownViewResource(R.layout.simple_spinner_dropdown_item);
        mDeviceSp.setAdapter(adapter);
        mDeviceSp.setSelection(Integer.parseInt(TempData.selectedDevice));
    }


    private void showDisabled() {
        showToast("Bluetooth disabled");

        mEnableBtn.setVisibility(View.VISIBLE);
        mConnectBtn.setVisibility(View.GONE);
        mDeviceSp.setVisibility(View.GONE);
    }

    private void showEnabled() {
        showToast("Bluetooth enabled");

        mEnableBtn.setVisibility(View.GONE);
        mConnectBtn.setVisibility(View.VISIBLE);
        mDeviceSp.setVisibility(View.VISIBLE);
        updateDeviceLis();
    }

    private void showUnsupported() {
        showToast("Bluetooth is unsupported by this device");

        mConnectBtn.setEnabled(false);
        mPrintDemoBtn.setEnabled(false);

        mDeviceSp.setEnabled(false);
    }

    private void showConnected() {

        showToast("Connected");
        f=1;
        mConnectBtn.setText("Disconnect");
        saveButton.setEnabled(true);
        mPrintDemoBtn.setEnabled(true);
        progressDialog.dismiss();
        mDeviceSp.setEnabled(false);
    }

    private void showDisonnected() {
        showToast("Disconnected");
        f=0;
        Log.e("disconnect",disconnect+"");
        if (oldDevice!=null && runcount<5 &&  disconnect){

            Connect();
            runcount++;
        }

        mConnectBtn.setText("Connect");
        saveButton.setEnabled(true);
        mPrintDemoBtn.setEnabled(false);

        mDeviceSp.setEnabled(true);
    }

    private void connect(String SelectedBt) {

        if (mDeviceList == null || mDeviceList.size() == 0) {
            return;
        }
        //"00:19:5D:25:3A:2A"

        Set<BluetoothDevice> pairedDevices = mBluetoothAdapter.getBondedDevices();

        BluetoothDevice device1 = null;

        Log.e("NUmber of devices:", "" + pairedDevices.size());
        Log.e("NUmber of devices sl:", "" + SelectedBt);

        if (pairedDevices.size() > 0) {

            for (BluetoothDevice device : pairedDevices) {

                Log.e("adnan", "Device :" + device.toString());
                if (SelectedBt.equals(device.toString()))
                    device1 = device;


            }
        }
        Log.e("DEVICE NAME:", ".........." + device1.getName());

        Log.e("DEVICE:", device1.toString());
        //mmDevice = mBluetoothAdapter.getRemoteDevice("00:19:5D:25:3A:2A");
        mmDevice = mBluetoothAdapter.getRemoteDevice(device1.toString());

        Log.e("Device", mmDevice.toString());
        Log.e("Device bond", String.valueOf(mmDevice.getBondState()));

        if (mmDevice.getBondState() == BluetoothDevice.BOND_NONE) {
            try {
                createBond(mmDevice);
                Log.e("Device_", mmDevice.toString());

            } catch (Exception e) {
                showToast("Failed to pair device");
                return;
            }
        } else {

            try {

                mmDevice = null;

                //Open the socket to an SPP device (UUID taken from Android API for createRfcommSocketToServiceRecord)
                BluetoothSocket btSocket = mmDevice.createRfcommSocketToServiceRecord(UUID.fromString(SPP_UUID));

                //Close the socket
                btSocket.close();
                //Sleep time of 1000ms after closing the socket

                Thread.sleep(500);

            } catch (IOException e) {
                e.printStackTrace();
            } catch (Exception e) {
                Log.e("Device_", e.getMessage());
            }
        }


       /* else if (mmDevice.getBondState() == BluetoothDevice.BOND_BONDED){
            showConnected();
        }

        else {
            showDisonnected();
        }*/



    /*    try {
            if (!mConnector.isConnected()) {
                mConnector.connect(mmDevice);
                Log.e("connect", "connect");
                showConnected();
            }

            else if (mConnector.isConnected()) {
                mConnector.disconnect();
                Log.e("disconnect", "disconnect");
                showDisonnected();
            }
        } catch (P25ConnectionException e) {
            e.printStackTrace();
            Log.e("error_", e.getMessage());
        }*/


    }

    private void createBond(BluetoothDevice device) throws Exception {

        try {
            Class<?> cl = Class.forName("android.bluetooth.BluetoothDevice");
            Class<?>[] par = {};

            Method method = cl.getMethod("createBond", par);

            method.invoke(device);

        } catch (Exception e) {
            e.printStackTrace();
            Log.e("error", e.getMessage());
            throw e;
        }
    }

    private void sendData(byte[] bytes) {
        try {
            //	Log.d("adnan","Here bb "+bytes.toString());
            mConnector.sendDataforImage(bytes);
        } catch (P25ConnectionException e) {
            Log.e("error", e.getMessage());
            e.printStackTrace();
        }
    }


    private final BroadcastReceiver mReceiver = new BroadcastReceiver() {
        public void onReceive(Context context, Intent intent) {

            String action = intent.getAction();

            if (BluetoothAdapter.ACTION_STATE_CHANGED.equals(action)) {

                final int state = intent.getIntExtra(BluetoothAdapter.EXTRA_STATE, BluetoothAdapter.ERROR);

                if (state == BluetoothAdapter.STATE_ON) {
                    showEnabled();
                    mBluetoothAdapter = BluetoothAdapter.getDefaultAdapter();
                    Set<BluetoothDevice> pairedDevices = mBluetoothAdapter.getBondedDevices();

                    if (pairedDevices != null) {

                        mDeviceList.addAll(pairedDevices);

                        updateDeviceLis();
                    }

                    Log.e("Log_Check_Broadcast", "Log_Check_Broadcast");

                } else if (state == BluetoothAdapter.STATE_OFF) {

                    Log.e("Log_Check_Broadcast_", "Log_Check_Broadcast");

                    showDisabled();
                }
            } else if (BluetoothAdapter.ACTION_DISCOVERY_STARTED.equals(action)) {
                Log.e("Log_Check_Broadcast__", "Log_Check_Broadcast");


                mDeviceList = new ArrayList<BluetoothDevice>();

              //  mProgressDlg.show();

            } else if (BluetoothAdapter.ACTION_DISCOVERY_FINISHED.equals(action)) {
                // Log.e("Log_Check_Broadca___", "Log_Check_Broadcast");

                //  mProgressDlg.dismiss();

                //updateDeviceLis();
                // connect();


            } else if (BluetoothDevice.ACTION_FOUND.equals(action)) {
                Log.e("Log_Check_Bro____", "Log_Check_Broadcast");

                BluetoothDevice device = intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE);

                mDeviceList.add(device);

                showToast("Found device " + device.getName());
            } else if (BluetoothDevice.ACTION_BOND_STATE_CHANGED.equals(action)) {
                Log.e("Log_Check_B_____", "Log_Check_Broadcast");

                final int state = intent.getIntExtra(BluetoothDevice.EXTRA_BOND_STATE, BluetoothDevice.ERROR);

                if (state == BluetoothDevice.BOND_BONDED) {

                    showToast("Paired");

                    //connect();
                }
            }else if (BluetoothDevice.ACTION_ACL_DISCONNECTED.equals(action)) {
                Log.e("Disconected", "Log_Check_Broadcast");

                //final int state = intent.getIntExtra(BluetoothDevice.EXTRA_BOND_STATE, BluetoothDevice.ERROR);



                    showToast("Disconected");

                    //connect();

            }
        }
    };


    @Override
    public void onBackPressed() {
        super.onBackPressed();
        startActivity(new Intent(PrintActivity1.this, SalesOrderDetailsActivity.class));
        finish();
    }


    public final boolean isInternetOn() {
        ConnectivityManager connec = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        if (connec.getNetworkInfo(0).getState() == NetworkInfo.State.CONNECTED
                || connec.getNetworkInfo(0).getState() == NetworkInfo.State.CONNECTING
                || connec.getNetworkInfo(1).getState() == NetworkInfo.State.CONNECTING
                || connec.getNetworkInfo(1).getState() == NetworkInfo.State.CONNECTED) {
            return true;
        } else if (connec.getNetworkInfo(0).getState() == NetworkInfo.State.DISCONNECTED
                || connec.getNetworkInfo(1).getState() == NetworkInfo.State.DISCONNECTED) {

            return false;
        }
        return false;
    }

    @Override
    public void printerObserverCallback(PrinterInterface printerInterface, int state) {

        Log.e("Result", "on    "+printerInterface.getConnectState());
        Log.e("Observer_state", "on" + state+"   "+printerInterface.getConnectState());
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                mConnectBtn.setText("Disconnect");
                //pb_connect.setVisibility(View.GONE);
                switch (state) {
                    case CommonEnum.CONNECT_STATE_SUCCESS:
                        try {

                        if( mDeviceSp.getSelectedItemPosition() >=0)

                        oldDevice=mDeviceList.get(mDeviceSp.getSelectedItemPosition());
                        curPrinterInterface = printerInterface;
                        if (oldDevice!=null)
                        Log.e("success", oldDevice.getAddress());
                        showConnected();
                        progressDialog.cancel();
                        rtPrinter.setPrinterInterface(printerInterface);
                        Log.e("success2", oldDevice.getAddress());
                        }catch (Exception e){
                            Log.e("success6", e.getLocalizedMessage());
                        }



                        break;
                    case CommonEnum.CONNECT_STATE_INTERRUPTED:

                        progressDialog.isShowing();
                        curPrinterInterface = null;

                        showDisonnected();
                      // Toast.makeText(PrintActivity1.this,"Can not Connect Please try again",Toast.LENGTH_LONG).show();

                        break;
                    default:
                        break;
                }
                Log.e("dailogstatus",progressDialog.isShowing()+"");

            }


        });


    }

    @Override
    public void printerReadMsgCallback(PrinterInterface printerInterface, byte[] bytes) {

        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                PrinterStatusBean StatusBean = PrinterStatusPareseUtils.parsePrinterStatusResult(bytes);
                if (StatusBean.printStatusCmd == PrintStatusCmd.cmd_PrintFinish) {
                    if (StatusBean.blPrintSucc) {
                        //  Log.e("mydebug","print ok");
                        //ToastUtil.show(MainActivity.this,"print ok");
                    } else {
                        //	ToastUtil.show(MainActivity.this,PrinterStatusPareseUtils.getPrinterStatusStr(StatusBean));

                    }


                } else if (StatusBean.printStatusCmd == PrintStatusCmd.cmd_Normal) {
                    //ToastUtil.show(MainActivity.this,"print status："+PrinterStatusPareseUtils.getPrinterStatusStr(StatusBean));

                } else if (StatusBean.printStatusCmd == PrintStatusCmd.cmd_Print_RPP02N) {
                    Log.e("printhalf", "print");
                }

			/*	else  if (StatusBean.printStatusCmd== PrintStatusCmd.cmd_Print_RPP02N){
					String msg= FuncUtils.PrinterStatusToStr(StatusBean);
					if (!msg.isEmpty())
						//ToastUtil.show(MainActivity.this, "print status：" + msg);
				}*/
            }
        });

    }


    public String getCurrentDateTime1() {

        DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd hh:mm");

        Date date = new Date();

        String CurrentDate = dateFormat.format(date);

        return CurrentDate;
    }

    @RequiresApi(api = Build.VERSION_CODES.N)
    public void MakeText() {



        String discount = "0.0";
        //date=getCurrentDateTime1();
        DatabaseHandler db = new DatabaseHandler(PrintActivity1.this);
        Cursor c = db.rawQuery("SELECT memo_date_time,memo_date,Total_discount FROM memos WHERE memo_no='" + TempData.SalesMemoNo + "'");
        String query = "SELECT memo_date_time,memo_date FROM memos WHERE memo_no='" + TempData.SalesMemoNo + "'";
        Log.e("query", query);

        try {

            if (c.getCount() > 0) {
                if (c.moveToFirst())
                    do {
                        date = c.getString(0);
                        memo_date = c.getString(1);
                        discount = c.getString(2);
                    } while (c.moveToNext());
            }

            date = date.substring(0, date.length() - 3);
            memo_date = DateFormatedConverter(memo_date);
        } catch (StringIndexOutOfBoundsException e) {
            e.printStackTrace();
        }

        SpannableStringBuilder receiptHeadBuffer56 = new SpannableStringBuilder();
        receiptHeadBuffer56.append(" ");

        SpannableStringBuilder receiptHeadBuffer = new SpannableStringBuilder();
        receiptHeadBuffer.append("\n");
/*        String value3 = String.format("%1$-11s %2$8s %3$8s %4$9s", " ", "", " ", "Mushak - 6.3");
        receiptHeadBuffer.append(value3);*/
        receiptHeadBuffer.append(Util.center("Government of the People's Republic", 40));
        receiptHeadBuffer.append("\n");
        receiptHeadBuffer.append(Util.center(" of Bangladesh.", 40));
        receiptHeadBuffer.append("\n");
        receiptHeadBuffer.append(Util.center("NBR, Dhaka",40));
        receiptHeadBuffer.append("\n");
        receiptHeadBuffer.append(Util.center("TAX CHALLAN PATRA",40));
        receiptHeadBuffer.append("\n");
        receiptHeadBuffer.append(Util.center("See Clauses (c) and (f) of Sub-Rule(1)",40));
        receiptHeadBuffer.append("\n");
        receiptHeadBuffer.append(Util.center("of Rule 40]",40));
        receiptHeadBuffer.append("\n");
        receiptHeadBuffer.append("SMC Enterprise Ltd.");
        receiptHeadBuffer.append("\n");
        receiptHeadBuffer.append("33, Banani C/A, Dhaka-1213");
        receiptHeadBuffer.append("\n");
        receiptHeadBuffer.append("Central BIN:000049992-0101");
        receiptHeadBuffer.append("\n");

        Log.e("officename", getPreference("office_name"));
        Log.e("officeadd", getPreference("office_address"));
        Log.e("officephone", getPreference("office_phone"));

        area_office.setText(getPreference("office_name") + "," + " " + getPreference("office_address") + ", " + getPreference("office_phone"));


        receiptHeadBuffer.append("\n");

        SpannableStringBuilder receiptHeadBufferOutlate = new SpannableStringBuilder();
        String test="";
        outlet_name_category_address.setTextLocale(Locale.ENGLISH);

        if(!getencoding(TempData.OutletName)){
            test = TempData.OutletName + " " + "(" + getPreference("OutletCategoryName") + ")";
        }else{
            test="????????  (" + getPreference("OutletCategoryName") + ")";
        }

        outlet_name_category_address.setText(test);

        receiptHeadBufferOutlate.append("\n");
        SpannableStringBuilder receiptHeadBufferBody = new SpannableStringBuilder();

        String testmarket="";
        market_thana.setTextLocale(Locale.ENGLISH);

        if(!getencoding(TempData.tempMarket)){
            testmarket = TempData.tempMarket + ", " + TempData.tempThana;
        }else{
            testmarket="?????????" + " , " + TempData.tempThana;
        }


        market_thana.setText(testmarket);

        receiptHeadBufferBody.append("\n");

        Log.e("memo_date", memo_date);

        order_memo_no_date.setText("Challan#:" + TempData.SalesMemoNo + ", " + memo_date);

        receiptHeadBufferBody.append("\n");

        String value = String.format("%1$3s %2$9s %3$11s %4$5s %5$9s", "Item", "VAT", "Price*", "Qty", "Total");

        receiptHeadBufferBody.append(value);

        //receiptHeadBufferBody.append(value);

        receiptHeadBufferBody.append("..........................................");
        receiptHeadBufferBody.append("\n");

        Log.e("-----------", "----TempData.INVOICE_DETAILS.size()------" + TempData.INVOICE_DETAILS.size());

        if (true) {

            int i;

            for (i = 0; i < TempData.INVOICE_DETAILS.size(); i++) {
                HashMap<String, String> map = TempData.INVOICE_DETAILS.get(i);

                Log.e("valtest", map.get("vat"));
                try {
                    if (!map.get("vat").equalsIgnoreCase("null")) {
                        double mapvat = Double.parseDouble(map.get("vat"));
                        vat = String.valueOf(roundTwoDecimals(mapvat));
                        if (vat.equalsIgnoreCase("0.00")) {
                            vat = "00.00";
                        } else {
                            vat = String.valueOf(roundTwoDecimals(mapvat));
                        }
                        Log.e("valtestval", vat);
                    } else {
                        vat = "00.00";
                    }
                } catch (NumberFormatException e) {
                    e.printStackTrace();
                }

                String price = String.valueOf(roundTwoDecimals(Double.parseDouble(map.get("price"))));
                totalvat = String.valueOf(roundTwoDecimals(Double.parseDouble(map.get("totalvat"))));

                String total_price = String.valueOf(roundTwoDecimals(Double.parseDouble(map.get("price")) * Double.parseDouble(map.get("quantity"))));

                Log.e("prodcut_length", "Product_Name" + map.get("product_name") + "length" + map.get("product_name").length());
                if (map.get("product_name").length() <= 8) {
                    int vat_space = (8 - map.get("product_name").length()) + 7;
                    String value1 = String.format("%1$3s %2$" + vat_space + "s %3$9s %4$5s %5$9s", map.get("product_name"), vat, price, map.get("quantity"), total_price);
                    receiptHeadBufferBody.append(value1);
                } else {
                    String firstPart = map.get("product_name").substring(0, 8);
                    String secondPart = map.get("product_name").substring(8).trim();
                    String value1 = String.format("%1$3s %2$7s %3$9s %4$5s %5$9s", firstPart, vat, price, map.get("quantity"), total_price);
                    receiptHeadBufferBody.append(value1);

                    String value2 = String.format("%1$1s %2$2s %3$4s %4$3s %5$8s", secondPart, "", "", "", "");
                    receiptHeadBufferBody.append(value2);
                }

                if (TempData.INVOICE_DETAILS.size() - 1 != i)
                    receiptHeadBufferBody.append("\n");
            }


            receiptHeadBufferBody.append("\n..........................................");
            String total = String.valueOf(roundTwoDecimals(Double.parseDouble(totalprice)));
            String receivedAmt = String.valueOf(roundTwoDecimals(Double.parseDouble(received_amt)));

            SpannableStringBuilder receiptHeadBufferTotal = new SpannableStringBuilder();

            if (!discount.equalsIgnoreCase("null") && !discount.equalsIgnoreCase("") && !total.isEmpty()) {

                total_bill.setText("Total Bill :" + total);
                discounttv.setText("(-) Discount:" + discount);


            }

            try {
                Log.e("freetest",total+" T");
                if (!total.equalsIgnoreCase("0.00")) {
                    hin2.setText("Value excluding all Taxes: " + roundTwoDecimals((Double.parseDouble(total) - Double.parseDouble(discount) - Double.parseDouble(totalvat))));
                    freeprofuct.setText("Total  VAT: "+ParentActivity.SpecialroundTwoDecimals((Double.parseDouble(vat_cal_bonus.getText().toString().trim().split(" ")[1].trim())+Double.parseDouble(totalvat))+""));
                }else {
                    hin2.setText("Value excluding all Taxes: 0.00");
                    freeprofuct.setText("Total  VAT: " + ParentActivity.SpecialroundTwoDecimals((Double.parseDouble(vat_cal_bonus.getText().toString().trim().split(" ")[1].trim())) + ""));
                }
                Log.e("freetest1",total+" T");

                freeprofuct.setText("Total  VAT: "+ParentActivity.SpecialroundTwoDecimals((Double.parseDouble(vat_cal_bonus.getText().toString().trim().split(" ")[1].trim())+Double.parseDouble(totalvat))+""));
                net_payable.setText("Net Payable:" + roundTwoDecimals(Double.parseDouble(total)-Double.parseDouble(discount)));

                vatCal.setText("VAT: " + totalvat);
                Recived.setText("Received: " + receivedAmt);


                //Double due = (Double.parseDouble(TempData.InvoiceTotal)) - (Double.parseDouble(TempData.InvoiceTotal));
                Double due = (Double.parseDouble(total)) - (Double.parseDouble(total));
                refund.setText("Refund:" + due);
                //receiptHeadBufferTotal.append("\n"+String.format("%1$-4s %2$3s %3$5s %4$4s %5$5s", "","", "","Refund:",roundTwoDecimals(due)));
                receiptHeadBufferTotal.append("\n" + String.format("%1$-4s %2$3s %3$5s %4$4s %5$5s", "", "", "", "Refund:", due));

            } catch (Exception e) {
               Log.e("freetest",e.getLocalizedMessage());
            }

            if ((TempData.TempGift != "Nill" && TempData.TempGift != "") || TempData.TempBonus != "" || TempData.TempExtraBonus != "" || discount_info.length() > 0)

                receiptHeadBufferTotal.append("\n...............................");

            SpannableStringBuilder receiptHeadBuffer1 = new SpannableStringBuilder();

//            if (!TempData.TempGift.equals("Nill") && !TempData.TempGift.equals("")) {
//                gift.setText("Gift:" + TempData.TempGift);
//                extra.setVisibility(View.VISIBLE);
//            }else
//                gift.setVisibility(View.GONE);

//            if (!TempData.TempBonus.equals("") && TempData.TempExtraBonus.equals("")){
//                bonus.setText("Bonus:" + TempData.TempBonus);
//            extra.setVisibility(View.VISIBLE);
//        }

//            if (TempData.TempBonus.equals("") && !TempData.TempExtraBonus.equals("")) {
//                bonus.setText("Bonus:" + TempData.TempExtraBonus);
//                extra.setVisibility(View.VISIBLE);
//
//            }

//            if (!TempData.txtBonusPolicy.equals("")){
//                txtBonusPolicy.setText("Bonus:" + TempData.txtBonusPolicy);
//                extra.setVisibility(View.VISIBLE);
//            }
//            else
//                txtBonusPolicy.setVisibility(View.GONE);

//            if (!TempData.TempBonus.equals("") && !TempData.TempExtraBonus.equals("")) {
//                bonus.setText("Bonus:" + TempData.TempBonus + "," + TempData.TempExtraBonus);
//                extra.setVisibility(View.VISIBLE);
//
//            }

            if(MemoDetails.discount_info_display_product!="") {
                discountTxt.setText("Discount:" + MemoDetails.discount_info_display_product);
                extra.setVisibility(View.VISIBLE);
            }
            else
                discountTxt.setVisibility(View.GONE);

          /*  if (discount_info.equals("") &&
                    TempData.TempExtraBonus.equals("")  &&
                    TempData.TempBonus.equals("") &&
                    TempData.txtBonusPolicy.equals("") &&
                    TempData.TempGift.equals("")
            )
                viewBonuslist.setVisibility(View.GONE);*/


            Log.e("BUFFER1 AFTER APPEND:", "" + receiptHeadBuffer.toString());

            receiptHeadBuffer1.append("\n..........................................");

            SpannableStringBuilder receiptHeadBuffer3 = new SpannableStringBuilder();
            sr_db_name.setText(getPreference("Name") + "(" + getPreference("Territory_Name") + ")");
            receiptHeadBuffer3.append("\n\n" + getPreference("Name") + "(" + getPreference("Territory_Name") + ")");
            receiptHeadBuffer3.append("\n" + "Sales Officer");
            receiptHeadBuffer3.append("\n" + "* Product(s) price are SD free & including VAT");
            receiptHeadBuffer3.append("\n" + "Thank You!");

            new Handler().postDelayed(new Runnable() {
                @Override
                public void run() {
                    p.dismiss();
                }
            },100);

            Log.e("showpdailog","true");

            initialContent = receiptHeadBuffer56.toString();
            appContent = receiptHeadBuffer.toString();
            bottomContent = receiptHeadBuffer1.toString();
            boldthanku = receiptHeadBuffer3.toString();
            OutlateBold = receiptHeadBufferOutlate.toString();
            body = receiptHeadBufferBody.toString();
            totaltext = receiptHeadBufferTotal.toString();
            //othertotal = receiptHeadBuffer11.toString();
//			TextView txtText= findViewById(R.id.txtText);
//			txtText.setText(initialContent+appContent+OutlateBold+body+totaltext+othertotal+bottomContent+boldthanku);

            TempData.printBlankContent = initialContent;
            TempData.printTopContent = appContent;
            TempData.PrintOutlate = OutlateBold;
            TempData.PrintBody = body;
            TempData.printBottomContent = bottomContent;
            TempData.printName = "memo";
            TempData.printTotal = totaltext;
            TempData.printOthers = othertotal;
            TempData.AllprintName = "memo";
            TempData.printboldthank = "thanku";
            TempData.printThanku = boldthanku;
            Log.e("Tetst", TempData.TempBonus);
            //	TempData.INVOICE_DETAILS.clear();
            TempData.TempGift = "";
            TempData.TempBonus = "";
            TempData.TempExtraBonus = "";
            TempData.txtBonusPolicy = "";
            Log.e("length", TempData.printThanku.getBytes().length + "");

        } else {
            int i;
            for (i = 0; i < TempData.INVOICE_DETAILS.size(); i++) {
                HashMap<String, String> map = TempData.INVOICE_DETAILS.get(i);

                //Log.e("valtesting",map.get("vat"));
                try {
                    if (!map.get("vat").equalsIgnoreCase("null")) {
                        double mapvat = Double.parseDouble(map.get("vat"));
                        vat = String.valueOf(roundTwoDecimals(mapvat));
                        if (vat.equalsIgnoreCase("0.00")) {
                            vat = "00.00";
                        } else {
                            vat = String.valueOf(roundTwoDecimals(mapvat));
                        }
                        Log.e("valtesting", vat);
                    } else {
                        vat = "00.00";
                    }

                } catch (NumberFormatException e) {
                    e.printStackTrace();
                }

                String price = String.valueOf(roundTwoDecimals(Double.parseDouble(map.get("price"))));
                totalvat = String.valueOf(roundTwoDecimals(Double.parseDouble(map.get("totalvat"))));
                String total_price = String.valueOf(roundTwoDecimals(Double.parseDouble(map.get("price")) * Double.parseDouble(map.get("quantity"))));

                Log.e("prodcut_length", "Product_Name" + map.get("product_name") + "length" + map.get("product_name").length());

                if (map.get("product_name").length() <= 8) {
                    int vat_space = (8 - map.get("product_name").length()) + 7;
                    String value1 = String.format("%1$3s %2$" + vat_space + "s %3$9s %4$5s %5$9s", map.get("product_name"), vat, price, map.get("quantity"), total_price);
                    receiptHeadBufferBody.append(value1);
                } else {
                    String firstPart = map.get("product_name").substring(0, 8);
                    String secondPart = map.get("product_name").substring(8).trim();
                    String value1 = String.format("%1$3s %2$7s %3$9s %4$5s %5$9s", firstPart, vat, price, map.get("quantity"), total_price);
                    receiptHeadBufferBody.append(value1);

                    String value2 = String.format("%1$1s %2$2s %3$4s %4$3s %5$8s", secondPart, "", "", "", "");
                    receiptHeadBufferBody.append(value2);

                }

                if (TempData.INVOICE_DETAILS.size() - 1 != i)
                    receiptHeadBufferBody.append("\n");

            }


            receiptHeadBufferBody.append("\n..........................................");
            String total = String.valueOf(roundTwoDecimals(Double.parseDouble(totalprice)));
            String receivedAmt = String.valueOf(roundTwoDecimals(Double.parseDouble(received_amt)));

            SpannableStringBuilder receiptHeadBufferTotal = new SpannableStringBuilder();

            Log.e("discount&total", discount + "  " + total);
            if (!discount.equalsIgnoreCase("null") && !discount.equalsIgnoreCase("")) {
                receiptHeadBufferTotal.append("" + String.format("%1$-2s %2$3s %3$3s %4$2s %5$5s", "", "", "",
                        "Total Bill:", (Double.parseDouble(total) + Double.parseDouble(discount))));

                receiptHeadBufferTotal.append("\n" + String.format("%1$-2s %2$3s %3$3s %4$2s %5$5s", "", "", "",
                        "(-) Discount:", discount));
            } else
                receiptHeadBufferTotal.append("" + String.format("%1$-2s %2$3s %3$3s %4$2s %5$5s", "", "", "",
                        "Total Bill:", (Double.parseDouble(total))));


            receiptHeadBufferTotal.append("\n" + String.format("%1$-2s %2$3s %3$3s %4$2s %5$5s", "", "", "",
                    "Net Payable:", total));

            receiptHeadBufferTotal.append("\n" + String.format("%1$-4s %2$3s %3$2s %4$1s %5$5s", "", "", "",
                    "Total Vat:", totalvat));

            //receiptHeadBufferTotal.append("\n"+String.format("%1$-4s %2$3s %3$3s %4$2s %5$5s", "","", "","Received:",String.valueOf(roundTwoDecimals(Double.parseDouble(TempData.InvoicePayment)))));
            receiptHeadBufferTotal.append("\n" + String.format("%1$-4s %2$3s %3$3s %4$2s %5$5s", "", "", "", "Received:", receivedAmt));

            //Double due = (Double.parseDouble(TempData.InvoiceTotal)) - (Double.parseDouble(TempData.InvoiceTotal));
            Double due = (Double.parseDouble(total)) - (Double.parseDouble(total));

            receiptHeadBufferTotal.append("\n" + String.format("%1$-4s %2$3s %3$5s %4$4s %5$5s", "", "",
                    "", "Refund:", due));


            if ((TempData.TempGift != "Nill" && TempData.TempGift != "") || TempData.TempBonus != "" || TempData.TempExtraBonus != "" || discount_info.length() > 0)

                receiptHeadBufferTotal.append("\n................................");

            SpannableStringBuilder receiptHeadBuffer1 = new SpannableStringBuilder();

            if (TempData.TempGift != "Nill" && TempData.TempGift != "") {
                receiptHeadBuffer1.append("\n" + String.format("%1$-38s", "Gift:" + TempData.TempGift));
            }


            if (TempData.TempBonus != "" && TempData.TempExtraBonus.equals(""))
                receiptHeadBuffer1.append("\n" + String.format("%1$-38s", "Bonus:" + TempData.TempBonus));

            if (TempData.TempBonus.equals("") && TempData.TempExtraBonus != "")
                receiptHeadBuffer1.append("\n" + String.format("%1$-38s", "Bonus:" + TempData.TempExtraBonus));


            if (TempData.txtBonusPolicy != "")
                receiptHeadBuffer1.append("\n" + String.format("%1$-38s", "Bonus:" + TempData.txtBonusPolicy));

            if (TempData.TempBonus != "" && TempData.TempExtraBonus != "")
                receiptHeadBuffer1.append("\n" + String.format("%1$-38s", "Bonus:" + TempData.TempBonus + "," + TempData.TempExtraBonus));
            //if(MemoDetails.discount_info!="")
            if (discount_info.equals(""))
                receiptHeadBuffer1.append("\n" + String.format("%1$-38s", "Discount:" + discount_info));

            Log.e("BUFFER1 AFTER APPEND:", "" + receiptHeadBuffer.toString());


            receiptHeadBuffer1.append("\n..........................................");
            SpannableStringBuilder receiptHeadBuffer3 = new SpannableStringBuilder();
            receiptHeadBuffer3.append("\n\n" + getPreference("Name") + "(" + getPreference("Territory_Name") + ")");
            receiptHeadBuffer3.append("\n" + "Sales Officer");
            receiptHeadBuffer3.append("\n" + "* Product(s) price are SD free & including VAT");
            receiptHeadBuffer3.append("\n" + "Thank You!");


            initialContent = receiptHeadBuffer56.toString();
            appContent = receiptHeadBuffer.toString();
            bottomContent = receiptHeadBuffer1.toString();
            boldthanku = receiptHeadBuffer3.toString();
            OutlateBold = receiptHeadBufferOutlate.toString();
            body = receiptHeadBufferBody.toString();
            totaltext = receiptHeadBufferTotal.toString();
            //othertotal = receiptHeadBuffer11.toString();
            //TextView txtText= findViewById(R.id.txtText);
            //txtText.setText(initialContent+appContent+OutlateBold+body+totaltext+othertotal+bottomContent+boldthanku);



            TempData.printBlankContent = initialContent;
            TempData.printTopContent = appContent;
            TempData.centerbin = centerbin;
            TempData.printBottomContent = bottomContent;
            TempData.PrintOutlate = OutlateBold;
            TempData.PrintBody = body;
            TempData.printName = "memo";
            TempData.printTotal = totaltext;
            TempData.printOthers = othertotal;
            TempData.AllprintName = "memo";
            TempData.printboldthank = "thanku";
            TempData.printThanku = boldthanku;
            Log.e("Tetst", receiptHeadBuffer.toString());
            TempData.INVOICE_DETAILS.clear();
            TempData.TempGift = "";
            TempData.TempBonus = "";
            TempData.TempExtraBonus = "";
            TempData.txtBonusPolicy = "";
            Log.e("Tetst", TempData.TempBonus + "no data"+ TempData.BonusShowList.size());



        }

        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {

                Bitmap bitmap = getBitmapFromView(savingLayout);
                imp = new ImagePrintActivity(bitmap);

                ImageView im = findViewById(R.id.image);
                //im.setImageBitmap(bitmap);


            }
        },100);

        try {
            SdCalculation();
        }catch (NullPointerException | NumberFormatException e){
            e.printStackTrace();
        }

    }
    private void SdCalculation() {
        double totalSD = 0.0;
        // Corrected Query String
        String query = "SELECT product_id, quantity, price, vat, discount_type, discount_amount, virtual_product_id, Unit_id, virtual_product_id " +
                "FROM memo_details WHERE memo_no='" + TempData.SalesMemoNo + "' AND product_type='0'";

        Log.e("MemoDetailsQuery", query);

        Cursor cursor = db.rawQuery(query, null); // Corrected query execution

        if (cursor != null && cursor.moveToFirst()) {
            do {
                Log.e("vatprice", roundTwoDecimals(cursor.getDouble(3)));

                Double price = cursor.getDouble(2) - getDiscountAmount(cursor.getString(0), TempData.SalesMemoNo);

                if (getIsSd(cursor.getString(0)).equals("1")) {
                    double sd_vat=get_sd_vat(cursor.getString(0));
                    Double sd = calculateSD(price, sd_vat, cursor.getDouble(1));
                    totalSD += sd; // Accumulate totalSD
                }
            } while (cursor.moveToNext());

            cursor.close();
        } else {
            Log.e("Cursor", "No data found.");
        }
        // Handle Bonus Items
        Log.e("BonusSize", String.valueOf(TempData.BonusShowList.size()));
        for (int i = 0; i < TempData.BonusShowList.size(); i++) {
            if (getIsSd(TempData.BonusShowList.get(i).get("product_id")).equals("1")) {
                double sd_vat=get_sd_vat(TempData.BonusShowList.get(i).get("product_id"));
                Double sd = calculateSD(
                        Double.parseDouble(TempData.BonusShowList.get(i).get("price")),
                        sd_vat,
                        Double.parseDouble(TempData.BonusShowList.get(i).get("quantity"))
                );
                totalSD += sd; // Accumulate totalSD
            }
        }
        for (int i = 0; i < TempData.GiftArrayList.size(); i++) {
            if (getIsSd(TempData.GiftArrayList.get(i).get("product_id")).equals("1")) {
                double sd_vat=get_sd_vat(TempData.GiftArrayList.get(i).get("product_id"));
                Double sd = calculateSD(
                        Double.parseDouble(TempData.GiftArrayList.get(i).get("price")),
                        sd_vat,
                        Double.parseDouble(TempData.GiftArrayList.get(i).get("quantity"))
                );
                totalSD += sd; // Accumulate totalSD
            }
        }

        // Update UI with Final Total SD
        totaSDText.setText("Total SD: " + roundTwoDecimals(totalSD));
        totalSDInVat.setText("Total SD: " + roundTwoDecimals(totalSD));
    }
    public static String getIsSd(String product_id) {
        DatabaseHandler db = new DatabaseHandler(BaseApplication.context);
        String isSd ="";
        String query = "SELECT is_sd from products WHERE  product_id='" + product_id + "'";
        Cursor c1 = db.rawQuery(query);
        Log.e("query_product_name",query);
        if (c1 != null) {
            if (c1.moveToFirst()) {
                do {
                    isSd = c1.getString(0);

                } while (c1.moveToNext());
            }

        }
        return isSd;
    }

    public static Double get_sd_vat(String product_id) {
        DatabaseHandler db = new DatabaseHandler(BaseApplication.context);
        double vat_percentage =0.0;
        String query = "SELECT sd_percentage from sd_percentage WHERE  product_id='" + product_id + "'";
        Cursor c1 = db.rawQuery(query);
        Log.e("query_product_name",query);
        if (c1 != null) {
            if (c1.moveToFirst()) {
                do {
                    vat_percentage = Double.parseDouble(c1.getString(0));

                } while (c1.moveToNext());
            }

        }
        return vat_percentage;
    }
    private Double calculateSD(double price, double vat, double quantity) {
        Log.e("vat", String.valueOf(vat));
        double vatvalue = vat + 100 ;
        Log.e("vatvalue", String.valueOf(vatvalue));
        Double totalVat = vatvalue / 100;
        Log.e("totalVat", String.valueOf(totalVat));
        Double productTotalPrice=price * quantity;
        Log.e("productTotalPrice", String.valueOf(productTotalPrice));
        Double vatFree=productTotalPrice / totalVat ;
        Log.e("vatFree",vatFree.toString());
        double vatFree1=vatFree / totalVat;
        Log.e("vatFree1",String.valueOf(vatFree1));
        double actualVat= vat/100;
        Log.e("actualVat",String.valueOf(actualVat));
        double actualSDPrice = vatFree1 * actualVat;
        Log.e("actualSDPrice", String.valueOf(actualSDPrice));
        Log.e("sdPrice",totalSD+" "+price);
        return actualSDPrice;
    }
    private double getDiscountAmount(String product_id, String selectedMemoID) {

        String  memo_id = "SELECT product_id, quantity, price, vat,discount_type,discount_amount,virtual_product_id FROM memo_details WHERE memo_no='" +selectedMemoID + "' AND product_type='0' and product_id='"+product_id+"'";
        Log.e("getDiscountAmount",memo_id);
        Cursor c = db.rawQuery(memo_id);
        c.moveToFirst();
        Double discount = 0.0;
        if (c.getCount()>0 && c!=null){
            discount = c.getDouble(5);
        }

        Log.e("DiscountQQQ",discount+" ");
        return discount;

    }
    @RequiresApi(api = Build.VERSION_CODES.N)
    private boolean getencoding(String outletName) {


        int length = outletName.length();
        for (int i = 0; i < length; i++){
            char ch = outletName.charAt(i);
            Character.UnicodeBlock block = Character.UnicodeBlock.of(ch);
            if (Character.UnicodeBlock.BENGALI.equals(block)){
                return true;
            }
        }
        return false;


    }

    private String converttoBangla(String number) {

        String[] en = {"0", "1", "2", "3", "4", "5", "6", "7", "8", "9"};
        String[] bn = {"০", "১", "২", "৩", "৪", "৫", "৬", "৭", "৮", "৯"};
        String result = "";
        for (int i = 0; i < number.length(); i++) {


            if (number.charAt(i) != '.')
                result = result + bn[Integer.parseInt(String.valueOf(number.charAt(i)))];
            else {
                result = result + ".";
            }

            Log.e("bangla", en[i] + bn[i]);
        }

        return result;
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_BACK)
            return false;
        return false;
    }

    // New Code Added------------------
    //school----school-----------------

    // Create image for printing Bangla----------------------------------------------------------------------------
    public void SaveClick(View view) {

        //pd.setMessage("saving your image");



        try {
            imp.print();
        } catch (SdkException e) {
            Log.e("SdkException", "There was an issue saving the image." + e.getMessage());
        }

    }

    public Bitmap toGrayScale(byte[] mImageBuffer) {
        byte[] Bits = new byte[mImageBuffer.length * 4];
        for (int i = 0; i < mImageBuffer.length; i++) {
            Bits[i * 4] = Bits[i * 4 + 1] = Bits[i * 4 + 2] = mImageBuffer[i];
            Bits[i * 4 + 3] = -1;
        }
        Bitmap bmpGrayScale = Bitmap.createBitmap(100, 200, Bitmap.Config.ARGB_8888);
        bmpGrayScale.copyPixelsFromBuffer(ByteBuffer.wrap(Bits));
        return bmpGrayScale;
    }


    public Bitmap toGrayscale(Bitmap bmpOriginal) {
        int width, height;
        height = bmpOriginal.getHeight();
        width = bmpOriginal.getWidth();

        Bitmap bmpGrayscale = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(bmpGrayscale);
        Paint paint = new Paint();
        ColorMatrix cm = new ColorMatrix();
        cm.setSaturation(0);
        ColorMatrixColorFilter f = new ColorMatrixColorFilter(cm);
        paint.setColorFilter(f);
        c.drawBitmap(bmpOriginal, 0, 0, paint);
        return bmpGrayscale;
    }


    public byte[] gebyte(Bitmap bmp) {

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        bmp.compress(Bitmap.CompressFormat.PNG, 100, baos);
        byte[] imageBytes = baos.toByteArray();
        //String encodedImage = android.util.Base64.encodeToString(imageBytes, Base64.DEFAULT);
        return imageBytes;

    }

    //create bitmap from view and returns it
    private Bitmap getBitmapFromView(View view) {

        //Define a bitmap with the same size as the view

        savingLayout.getHeight();

        savingLayout.getWidth();

        Log.i("TAG", String.valueOf(savingLayout.getHeight()));
        Log.i("TAG", String.valueOf(savingLayout.getWidth()));

        int height = 0;

        if (savingLayout.getHeight() >= 250) {
            height = savingLayout.getHeight();
            height = 250;
        }

        Bitmap returnedBitmap = Bitmap.createBitmap(view.getWidth(), view.getHeight(), Bitmap.Config.ARGB_8888);
        //Bind a canvas to it---------------------
        Canvas canvas = new Canvas(returnedBitmap);
        //Get the view's background
        Drawable bgDrawable = view.getBackground();
        if (bgDrawable != null) {
            //has background drawable, then draw it on the canvas
            bgDrawable.draw(canvas);
        } else {
            //does not have background drawable, then draw white background on the canvas
            canvas.drawColor(Color.WHITE);
        }
        // draw the view on the canvas
        view.draw(canvas);
        //return the bitmap
        return returnedBitmap;
    }

    // used for scanning gallery
    private void scanGallery(Context cntx, String path) {
        try {
            MediaScannerConnection.scanFile(cntx, new String[]{path}, null, new MediaScannerConnection.OnScanCompletedListener() {
                public void onScanCompleted(String path, Uri uri) {


                }
            });
        } catch (Exception e) {
            e.printStackTrace();
            Log.i("TAG", "There was an issue scanning gallery.");
        }
    }


//    private Double calculateVat(String general_price, String vatvalue, String quantity, String product_id) {
//        String vatval = "";
//        if (vatvalue.equals("null")) {
//            vatval = "0.00";
//        } else {
//            vatval = vatvalue;
//        }
//
//        Double vatvalues = Double.parseDouble(vatval);
//        vatvalues = vatvalues + 100;
//
//
//        Double product_price = Double.parseDouble(general_price);
//        if (discountmap.get(product_id) != null) {
//            Log.e("product_priceb" + product_id, product_price + "");
//            product_price = product_price - Double.parseDouble(discountmap.get(product_id));
//            Log.e("product_pricea" + product_id, product_price + "");
//        }
//        Double vatprice = product_price - product_price * 100 / vatvalues;
//        Double totalvat = vatprice * Double.parseDouble(quantity);
//        return totalvat;
//    }
}

