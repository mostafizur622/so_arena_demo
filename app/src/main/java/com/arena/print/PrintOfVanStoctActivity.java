package com.arena.print;

import java.lang.reflect.Method;
import java.text.DateFormat;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.Set;
import java.util.UUID;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;


import com.arena.smc.sales.DatabaseHandler;
import com.arena.smc.sales.LastMemoViewActivity;
import com.arena.smc.sales.MainActivity;
import com.arena.smc.sales.OutletAccountActivity;
import com.arena.smc.sales.R;
import com.arena.smc.sales.SO_ViewVehicleStoctActivity;
import com.arena.smc.sales.SalesOrderDetailsActivity;
import com.arena.smc.util.ParentActivity;
import com.arena.smc.util.TempData;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothSocket;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.database.Cursor;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.KeyEvent;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.Window;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

public class PrintOfVanStoctActivity extends ParentActivity {
    private Button mConnectBtn;
    private Button mEnableBtn;
    private Button mPrintDemoBtn;
    String JSONResponse_Route = "";
    private Spinner mDeviceSp;
    BluetoothDevice mmDevice;
    private ProgressDialog mProgressDlg;
    private ProgressDialog mConnectingDlg;
    BluetoothSocket mmSocket;
    private BluetoothAdapter mBluetoothAdapter;
    ProgressDialog pDialog;
    private P25Connector mConnector;
    JSONArray OrderList = null;
    JSONArray details = null;
    String invoice_no = "", shop_code = "", total_priceMain = "", date = "";

    String appName = "";
    String appContent = "";
    String bottomContent = "";
    ArrayList<String> productList = new ArrayList<String>();
    ArrayList<String> quantityList = new ArrayList<String>();
    ArrayList<String> PriceList = new ArrayList<String>();
    private ArrayList<BluetoothDevice> mDeviceList = new ArrayList<BluetoothDevice>();
    String Date;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setContentView(R.layout.print_main);


        Bundle b = getIntent().getExtras();
        Date = b.getString("Date");


        Button btnLastMemo = (Button) findViewById(R.id.btnLastMemo);

        btnLastMemo.setText("Back");

        btnLastMemo.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View v) {
                // TODO Auto-generated method stub
                TempData.VanStockPrint.clear();
                startActivity(new Intent(PrintOfVanStoctActivity.this, SO_ViewVehicleStoctActivity.class));
                finish();
            }
        });


        MakeText();


        mBluetoothAdapter = BluetoothAdapter.getDefaultAdapter();
        mConnectBtn = (Button) findViewById(R.id.btn_connect);
        mEnableBtn = (Button) findViewById(R.id.btn_enable);
        mPrintDemoBtn = (Button) findViewById(R.id.btn_print_demo);
		/*mPrintBarcodeBtn 	= (Button) findViewById(R.id.btn_print_barcode);
		mPrintImageBtn 		= (Button) findViewById(R.id.btn_print_image);
		mPrintReceiptBtn 	= (Button) findViewById(R.id.btn_print_receipt);
		mPrintTextBtn		= (Button) findViewById(R.id.btn_print_text);*/
        mDeviceSp = (Spinner) findViewById(R.id.sp_device);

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

                    showConnected();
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
                    showDisonnected();
                }
            });

            //enable bluetooth
            mEnableBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {

                    try {

                        Intent intent = new Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE);
                        startActivityForResult(intent, 1000);

                    } catch (Exception e) {
                        Toast.makeText(PrintOfVanStoctActivity.this, "Please enable bluetooth!", Toast.LENGTH_LONG).show();
                    }

                }
            });

            //connect/disconnect
            mConnectBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View arg0) {
                    try {
                        connect();
                    } catch (Exception e) {
                        Toast.makeText(PrintOfVanStoctActivity.this, "Please pair your mobile with bluetooth printer!", Toast.LENGTH_LONG).show();
                    }
                }
            });

            //print demo text
            mPrintDemoBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    printDemoContent();
                }
            });


        }

        IntentFilter filter = new IntentFilter();

        filter.addAction(BluetoothAdapter.ACTION_STATE_CHANGED);
        filter.addAction(BluetoothDevice.ACTION_FOUND);
        filter.addAction(BluetoothAdapter.ACTION_DISCOVERY_STARTED);
        filter.addAction(BluetoothAdapter.ACTION_DISCOVERY_FINISHED);
        filter.addAction(BluetoothDevice.ACTION_BOND_STATE_CHANGED);

        registerReceiver(mReceiver, filter);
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

        if (mConnector != null) {
            try {
                mConnector.disconnect();
            } catch (P25ConnectionException e) {
                e.printStackTrace();
            }
        }

        super.onPause();
    }

    @Override
    public void onDestroy() {
        unregisterReceiver(mReceiver);

        super.onDestroy();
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
        //mDeviceSp.setSelection(0);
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
    }

    private void showUnsupported() {
        showToast("Bluetooth is unsupported by this device");

        mConnectBtn.setEnabled(false);
        mPrintDemoBtn.setEnabled(false);

        mDeviceSp.setEnabled(false);
    }

    private void showConnected() {
        showToast("Connected");

        mConnectBtn.setText("Disconnect");

        mPrintDemoBtn.setEnabled(true);


        mDeviceSp.setEnabled(false);
    }

    private void showDisonnected() {
        showToast("Disconnected");

        mConnectBtn.setText("Connect");

        mPrintDemoBtn.setEnabled(false);


        mDeviceSp.setEnabled(true);
    }

    private void connect() {

		
		
		
		/*	if (mDeviceList == null || mDeviceList.size() == 0) {
			return;
		}*/
        //"00:19:5D:25:3A:2A"

        Set<BluetoothDevice> pairedDevices = mBluetoothAdapter
                .getBondedDevices();
        BluetoothDevice device1 = null;

        Log.e("NUmber of devices:", "" + pairedDevices.size());
        if (pairedDevices.size() > 0) {
            for (BluetoothDevice device : pairedDevices) {

                Log.e("adnan", "Device :" + device.toString());

                device1 = device;
                Log.e("DEVICE NAME:", ".........." + device1.getName());


                Log.e("DEVICE:", device1.toString());

            }
        }
        //mmDevice = mBluetoothAdapter.getRemoteDevice("00:19:5D:25:3A:2A");
        mmDevice = mBluetoothAdapter.getRemoteDevice(device1.toString());
        //Log.e("Device", mmDevice.toString());

        if (mmDevice.getBondState() == BluetoothDevice.BOND_NONE) {
            try {
                createBond(mmDevice);
            } catch (Exception e) {
                showToast("Failed to pair device");

                return;
            }
        }

        try {
            if (!mConnector.isConnected()) {
                mConnector.connect(mmDevice);
            } else {
                mConnector.disconnect();

                showDisonnected();
            }
        } catch (P25ConnectionException e) {
            e.printStackTrace();
        }
    }

    private void createBond(BluetoothDevice device) throws Exception {

        try {
            Class<?> cl = Class.forName("android.bluetooth.BluetoothDevice");
            Class<?>[] par = {};

            Method method = cl.getMethod("createBond", par);

            method.invoke(device);

        } catch (Exception e) {
            e.printStackTrace();

            throw e;
        }
    }

    private void sendData(byte[] bytes) {
        try {
            //	Log.d("adnan","Here bb "+bytes.toString());
            mConnector.sendData(bytes);
        } catch (P25ConnectionException e) {
            e.printStackTrace();
        }
    }

    private void printDemoContent() {


        byte[] top = Printer.printfont(appContent, FontDefine.FONT_24PX,
                FontDefine.Align_CENTER, (byte) 0x1A, PocketPos.LANGUAGE_ENGLISH);
        byte[] bottom = Printer.printfont(bottomContent, FontDefine.FONT_26PX, FontDefine.Align_CENTER, (byte) 0x1A, PocketPos.LANGUAGE_ENGLISH);


        byte[] topText = Printer.printfont(appContent,
                FontDefine.FONT_24PX, FontDefine.Align_CENTER, (byte) 0x1A, PocketPos.LANGUAGE_ENGLISH);
        Log.e("TOP:", Arrays.toString(top));
        Log.e("TOP(String):", new String(top));
        Log.e("", "................................................");
        Log.e("BOTTOM:", Arrays.toString(bottom));
        Log.e("BOTTOM(String):", new String(bottom));
        Log.e("", "................................................");

        top = removeBytes(top, getByteIndex(top));
        bottom = removeBytes(bottom, getByteIndex(bottom));

        byte[] totladata = new byte[top.length + bottom.length];
        int offset = 0;
        System.arraycopy(top, 0, totladata, offset, top.length);
        offset += top.length;

        System.arraycopy(bottom, 0, totladata, offset, bottom.length);
        offset += bottom.length;

        byte[] senddata = PocketPos.FramePack(PocketPos.FRAME_TOF_PRINT, totladata, 0, totladata.length);


        Log.e("TOP:", Arrays.toString(top));
        Log.e("TOP(String):", new String(top));
        Log.e("", "................................................");
        Log.e("BOTTOM:", Arrays.toString(bottom));
        Log.e("BOTTOM(String):", new String(bottom));
        Log.e("", "................................................");
        Log.e("SEND:", Arrays.toString(senddata));
        Log.e("SEND(String):", new String(senddata));
        Log.e("", "................................................");

        senddata = removeBytes(senddata, getByteIndex(senddata));
        senddata = Arrays.copyOfRange(senddata, 0, getByteIndex1(senddata));

        Log.e("SEND:", Arrays.toString(senddata));
        Log.e("SEND(String):", new String(senddata));
        Log.e("", "................................................");


        sendData(senddata);
    }

    public int getByteIndex(byte[] a) {
        for (int i = 4; i < a.length; i++) {
            if (a[i] == 27) {
                return i;
            }
        }

        return 0;

    }

    public int getByteIndex1(byte[] a) {
        for (int i = 4; i < a.length; i++) {
/*		       if(a[i]==10&&a[i+1]==10&&a[i+2]==10)
		       {
		    	   return i+2;
		       }
*/
            if (a[i] == 90 && a[i + 1] == 88 && a[i + 2] == 90 && a[i + 3] == 88) {
                return i - 1;
            }
        }

        return 0;

    }

    public byte[] removeBytes(byte[] a, int n) {
        for (int i = n; i < a.length - 1; i++) {
            a[i - n] = a[i];
        }

        return a;
    }


    private final BroadcastReceiver mReceiver = new BroadcastReceiver() {
        public void onReceive(Context context, Intent intent) {
            String action = intent.getAction();

            if (BluetoothAdapter.ACTION_STATE_CHANGED.equals(action)) {
                final int state = intent.getIntExtra(BluetoothAdapter.EXTRA_STATE, BluetoothAdapter.ERROR);

                if (state == BluetoothAdapter.STATE_ON) {
                    showEnabled();
                } else if (state == BluetoothAdapter.STATE_OFF) {
                    showDisabled();
                }
            } else if (BluetoothAdapter.ACTION_DISCOVERY_STARTED.equals(action)) {
                mDeviceList = new ArrayList<BluetoothDevice>();

                mProgressDlg.show();
            } else if (BluetoothAdapter.ACTION_DISCOVERY_FINISHED.equals(action)) {
                mProgressDlg.dismiss();

                //updateDeviceList();
            } else if (BluetoothDevice.ACTION_FOUND.equals(action)) {
                BluetoothDevice device = (BluetoothDevice) intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE);

                mDeviceList.add(device);

                showToast("Found device " + device.getName());
            } else if (BluetoothDevice.ACTION_BOND_STATE_CHANGED.equals(action)) {
                final int state = intent.getIntExtra(BluetoothDevice.EXTRA_BOND_STATE, BluetoothDevice.ERROR);

                if (state == BluetoothDevice.BOND_BONDED) {
                    showToast("Paired");

                    connect();
                }
            }
        }
    };

    public void MakeText() {

		 
 
	/*		long milis		= System.currentTimeMillis();
			
			String date		= DateUtil.timeMilisToString(milis, "MMM dd, yyyy");
			String time		= DateUtil.timeMilisToString(milis, "hh:mm a");
*/


        //date=getCurrentDateTime1();
		   /*   DatabaseHandler db=new DatabaseHandler(PrintOfVanStoctActivity.this);   
		      Cursor c=db.rawQuery("SELECT memo_date_time FROM memos WHERE memo_no='"+TempData.SalesMemoNo+"'");
			   if(c.getCount()>0)
			   {
				   if(c.moveToFirst())do{
					   date=c.getString(0);
				   }while(c.moveToNext());
			   }
		      
			   date=date.substring(0, date.length()-3);*/
        StringBuffer receiptHeadBuffer = new StringBuffer();
			/*receiptHeadBuffer.append("\n");
			receiptHeadBuffer.append(Util.center("SMC Enterprise Ltd.",40));
			receiptHeadBuffer.append("\n");
			receiptHeadBuffer.append("Area Office: "+getPreference("office_name"));
			receiptHeadBuffer.append("\n");
			receiptHeadBuffer.append(getPreference("office_address")+", "+getPreference("office_phone"));
		
			
			receiptHeadBuffer.append("\n");
			receiptHeadBuffer.append(TempData.OutletName+", "+TempData.tempMarket+", "+TempData.tempThana);
			receiptHeadBuffer.append("\n");
			receiptHeadBuffer.append("Memo# "+TempData.SalesMemoNo+", "+date);
			receiptHeadBuffer.append("\n..........................................");*/
        //receiptHeadBuffer.append("\n");

//			String value = String.format("%1$-11s %2$8s %3$8s  %4$11s", "Items","Unit","Qty","Total"); 

//			receiptHeadBuffer.append("Vehicle Stock");
        receiptHeadBuffer.append("\n");
        receiptHeadBuffer.append("Vehicle Stock");
//			receiptHeadBuffer.append(Util.center("Vehicle Stock",40));
        receiptHeadBuffer.append("\n");
        receiptHeadBuffer.append("SO Name: " + getPreference("UserName"));
        receiptHeadBuffer.append("\n");
        receiptHeadBuffer.append("Date:" + Date);
        receiptHeadBuffer.append("\n..........................................");

        String value = String.format("%1$-15s %2$8s %3$8s  %4$8s", "Items", "Unit", "Qty", "");
        receiptHeadBuffer.append(value);
        receiptHeadBuffer.append(".....................................     ");

        int i;
        for (i = 0; i < TempData.VanStockPrint.size(); i++) {
            HashMap<String, String> map = TempData.VanStockPrint.get(i);


//			   String price=String.valueOf(roundTwoDecimals(Double.parseDouble(map.get("price"))));
//			   String total_price=String.valueOf(roundTwoDecimals(Double.parseDouble(map.get("price"))*Double.parseDouble(map.get("product_quantity"))));

            if (map.get("product_name").length() <= 11) {
                String value1 = String.format("%1$-15s %2$8s %3$8s  %4$8s", map.get("product_name"), map.get("unit"), map.get("product_quantity"), "");
                receiptHeadBuffer.append(value1);
            } else {
                String firstPart = map.get("product_name").substring(0, 10);
                String secondPart = map.get("product_name").substring(10, map.get("product_name").length());
                String value1 = String.format("%1$-15s %2$8s %3$8s  %4$8s", firstPart, map.get("unit"), map.get("product_quantity"), "");
                receiptHeadBuffer.append(value1);

                String value2 = String.format("%1$-15s %2$8s %3$8s", secondPart, "", "");
                receiptHeadBuffer.append(value2);


            }


            if (TempData.VanStockPrint.size() - 1 != i)
                receiptHeadBuffer.append("\n");


        }
			
			
			
			
			/*if((TempData.TempGift !="Nill"&&TempData.TempGift!="")||TempData.TempBonus!="")
				receiptHeadBuffer.append("\n..........................................");*/
			
			
			
			/*if(TempData.TempGift !="Nill"&&TempData.TempGift!="")
			{
			receiptHeadBuffer.append("\n"+String.format("%1$-38s", "Gift:"+TempData.TempGift));
			}
			if(TempData.TempBonus!="")
			receiptHeadBuffer.append("\n"+String.format("%1$-38s", "Bonus:"+TempData.TempBonus));
			
			
			Log.e("BUFFER1 AFTER APPEND:", ""+receiptHeadBuffer.toString());*/


//			receiptHeadBuffer.append("\n..........................................");


//			StringBuffer receiptHeadBuffer1 = new StringBuffer();

//			receiptHeadBuffer1.append(""+String.format("%1$-8s %2$6s %3$12s  %4$12s", "","","Total Bill:",String.valueOf(roundTwoDecimals(Double.parseDouble(TempData.InvoiceTotal)))));
//			receiptHeadBuffer1.append("\n"+String.format("%1$-8s %2$6s %3$12s  %4$12s", "","","Received:",String.valueOf(roundTwoDecimals(Double.parseDouble(TempData.InvoicePayment)))));

//			if((Double.parseDouble(TempData.InvoiceTotal)>=Double.parseDouble(TempData.InvoicePayment)))
//			receiptHeadBuffer1.append("\n"+String.format("%1$-8s %2$6s %3$12s  %4$12s", "","","Due:",String.valueOf(roundTwoDecimals(Double.parseDouble(TempData.InvoiceGrand)))));
//			else
//			receiptHeadBuffer1.append("\n"+String.format("%1$-8s %2$6s %3$12s  %4$12s", "","","Change:",String.valueOf(roundTwoDecimals(Double.parseDouble(TempData.InvoiceGrand)))));


        receiptHeadBuffer.append("\n" + "Thank You!");
        receiptHeadBuffer.append("\n\n\n\n\n");


        appContent = receiptHeadBuffer.toString();
        bottomContent = receiptHeadBuffer.toString();

        TextView txtText = (TextView) findViewById(R.id.txtText);
        txtText.setText(appContent);

        TempData.printTopContentProductReceive = appContent;
//			TempData.printBottomContent=bottomContent;
        TempData.printName = "VanStock";
        TempData.AllprintName = "VanStock";
        TempData.printBottonText = "";
        TempData.VanStockPrint.clear();

    }


    public String roundTwoDecimals(double d) {

        Log.e("Double:", String.valueOf(d));
        Log.e("Modulus:", String.valueOf(d % 1));
        return String.format("%.2f", d);
    }

    public static String rightPadding(String str, int num) {
        return String.format("%1$-" + num + "s", str);
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        startActivity(new Intent(PrintOfVanStoctActivity.this, SalesOrderDetailsActivity.class));
        finish();
    }

    private void LogoutDialog() {
        AlertDialog.Builder alertDialogBuilder = new AlertDialog.Builder(
                PrintOfVanStoctActivity.this);
        alertDialogBuilder
                .setMessage("Are you sure?")
                .setCancelable(false)
                .setNegativeButton("Yes", new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int id) {
                        //startActivity(new Intent(PrintActivity.this,Login.class));
                        dialog.cancel();
                        finish();
                    }
                });
        alertDialogBuilder.setPositiveButton("Cancel", new DialogInterface.OnClickListener() {
            public void onClick(DialogInterface dialog, int id) {
                dialog.cancel();
            }

        });
        AlertDialog alertDialog = alertDialogBuilder.create();
        alertDialog.show();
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

    class PrintJson extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();

            pDialog = new ProgressDialog(PrintOfVanStoctActivity.this);
            pDialog.setMessage("Please wait...");
            pDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            pDialog.setIndeterminate(false);
            pDialog.setCancelable(false);
            pDialog.show();
        }

        @Override
        protected String doInBackground(String... args) {


            String url = URL.PRINT_JSON;

            JSONObject jsonObject = new JSONObject();
            try {
                jsonObject.accumulate("product_order_id", "7");
            } catch (JSONException e) {
                // TODO Auto-generated catch block
                e.printStackTrace();
            }

            Log.d("adnan", "Json :" + jsonObject.toString());
            JSONResponse_Route = JsonParse.makeServiceCall(url, jsonObject.toString());
            Log.d("adnan", "GGGGG " + JSONResponse_Route);
            return null;
        }

        @Override
        protected void onPostExecute(String file_url) {
            runOnUiThread(new Runnable() {
                @SuppressLint("SetJavaScriptEnabled")
                @Override
                public void run() {

                    try {


                        parseXmlresponseForProductCatagory(JSONResponse_Route);

                    } catch (Exception e) {
                    }

                }

                private void parseXmlresponseForProductCatagory(String response) throws JSONException {


                    if (response != null) {

                        JSONObject jsonObj = new JSONObject(response);

                        // Getting JSON Array node

                        details = jsonObj.getJSONArray("details");
                        for (int i = 0; i < details.length(); i++) {
                            JSONObject c = details.getJSONObject(i);
                            invoice_no = c.getString("invoice_no");
                            shop_code = c.getString("shop_code");
                            total_priceMain = c.getString("total_price");
                            date = c.getString("order_at");
                        }


                        OrderList = jsonObj.getJSONArray("order");


                        // looping through All Contacts
                        for (int i = 0; i < OrderList.length(); i++) {
                            JSONObject c = OrderList.getJSONObject(i);

                            String product_code = c.getString("product_code");
                            String quantity = c.getString("quantity");
                            String trade_price = c.getString("trade_price");
                            String discount = c.getString("discount");
                            String total_price = c.getString("total_price");

                            // tmp hashmap for single contact
                            HashMap<String, String> contact = new HashMap<String, String>();

                            // adding each child node to HashMap key => value
                            contact.put("product_code", product_code);
                            contact.put("quantity", quantity);
                            contact.put("trade_price", trade_price);
                            contact.put("discount", discount);
                            contact.put("total_price", total_price);

                            productList.add(product_code);
                            quantityList.add(quantity);
                            PriceList.add(total_price);

                        }

                    } else {
                        Log.e("ServiceHandler", "Couldn't get any data from the url");
                    }


                }


            });

            pDialog.dismiss();
        }
    }

    public String getCurrentDateTime1() {
        DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd hh:mm");
        Date date = new Date();
        String CurrentDate = dateFormat.format(date);

        return CurrentDate;

    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_BACK)


            return false;
        return false;

    }
}
	
