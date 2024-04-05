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
import com.arena.smc.sales.MemoDetails;
import com.arena.smc.sales.OutletAccountActivity;
import com.arena.smc.sales.R;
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
import android.graphics.Color;
import android.graphics.Typeface;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.text.Html;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.TextUtils;
import android.text.style.ForegroundColorSpan;
import android.text.style.StyleSpan;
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

public class PrintActivity extends ParentActivity {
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
	String invoice_no ="", shop_code="",total_priceMain="",date="",memo_date="";
	public static final int FROM_HTML_MODE_LEGACY = 0;
	String appName = "";
	String appContent="";
	String initialContent="";
	String OutlateBold="";
	String body="";
	String bottomContent="";
	String boldtext = "";
	String boldthanku="";
	ArrayList<String> productList=new ArrayList<String>();
	ArrayList<String> quantityList=new ArrayList<String>();
	ArrayList<String> PriceList=new ArrayList<String>();
	String vat;
	String totaltext="";
	String othertotal="";
	String centerbin="";
	String address="";
	String totalvat="";
	String totalprice="", received_amt;

	private ArrayList<BluetoothDevice> mDeviceList = new ArrayList<BluetoothDevice>();

	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);

		setContentView(R.layout.print_main);

		Bundle b = getIntent().getExtras();
		final String FROM = b.getString("From");

        totalprice=b.getString("total_price");
		received_amt=b.getString("received_amt");

		if (received_amt==null){
			//received_amt=totalprice;
		}

		Log.e("log_received_amt", received_amt);

		Button btnLastMemo= findViewById(R.id.btnLastMemo);

		btnLastMemo.setOnClickListener(v -> {
			// TODO Auto-generated method stub

			if(FROM.equalsIgnoreCase("SalesOrderDetails"))
			{
				startActivity(new Intent(PrintActivity.this,OutletAccountActivity.class));
				finish();
			}
			else if(FROM.equalsIgnoreCase("MemoDetails"))
			{
				TempData.editMemo="";
				TempData.SalesMemoNo="";
				TempData.From_App="";
				startActivity(new Intent(PrintActivity.this,MemoDetails.class));
				finish();
			}

		});


		MakeText();

		mBluetoothAdapter = BluetoothAdapter.getDefaultAdapter();
		mConnectBtn			= findViewById(R.id.btn_connect);
		mEnableBtn			= findViewById(R.id.btn_enable);
		mPrintDemoBtn 		= findViewById(R.id.btn_print_demo);
		/*mPrintBarcodeBtn 	= (Button) findViewById(R.id.btn_print_barcode);
		mPrintImageBtn 		= (Button) findViewById(R.id.btn_print_image);
		mPrintReceiptBtn 	= (Button) findViewById(R.id.btn_print_receipt);
		mPrintTextBtn		= (Button) findViewById(R.id.btn_print_text);*/
		mDeviceSp 			= findViewById(R.id.sp_device);

		mBluetoothAdapter	= BluetoothAdapter.getDefaultAdapter();

		if (mBluetoothAdapter == null) {
			showUnsupported();
		}
		else {
			if (!mBluetoothAdapter.isEnabled())
			{
				showDisabled();
			}
			else {

				showEnabled();

				Set<BluetoothDevice> pairedDevices = mBluetoothAdapter.getBondedDevices();

				if (pairedDevices != null) {
					mDeviceList.addAll(pairedDevices);
					updateDeviceLis();
				}

			}

			mProgressDlg 	= new ProgressDialog(this);

			mProgressDlg.setMessage("Scanning...");
			mProgressDlg.setCancelable(false);
			mProgressDlg.setButton(DialogInterface.BUTTON_NEGATIVE, "Cancel", new DialogInterface.OnClickListener() {
				@Override
				public void onClick(DialogInterface dialog, int which) {
					dialog.dismiss();

					mBluetoothAdapter.cancelDiscovery();
				}
			});

			mConnectingDlg 	= new ProgressDialog(this);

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
			mEnableBtn.setOnClickListener(new OnClickListener() {
				@Override
				public void onClick(View v) {

					try {

						Intent intent = new Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE);
						startActivityForResult(intent, 1000);

					} catch (Exception e) {
						Toast.makeText(PrintActivity.this, "Please enable bluetooth!", Toast.LENGTH_LONG).show();
					}

				}
			});

			//connect/disconnect
			mConnectBtn.setOnClickListener(new OnClickListener() {
				@Override
				public void onClick(View arg0) {

					try {
						connect();
					} catch (Exception e) {
						Toast.makeText(PrintActivity.this, "Please pair your mobile with bluetooth printer!", Toast.LENGTH_LONG).show();
					}

				}
			});

			//print demo text
			mPrintDemoBtn.setOnClickListener(new OnClickListener() {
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

		int size	= data.size();
		list		= new String[size];

		for (int i = 0; i < size; i++) {
			list[i] = data.get(i).getName();
		}

		return list;
	}

	private void showToast(String message) {
		Toast.makeText(getApplicationContext(), message, Toast.LENGTH_SHORT).show();
	}

	private void updateDeviceLis() {
		ArrayAdapter<String> adapter = new ArrayAdapter<String>(this,R.layout.simple_spinner_dropdown_item, getArra(mDeviceList));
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

		Log.e("NUmber of devices:", ""+pairedDevices.size());
		if (pairedDevices.size() > 0) {
			for (BluetoothDevice device : pairedDevices) {

				Log.e("adnan","Device :"+device.toString());

				device1=device;
				Log.e("DEVICE NAME:",	".........."+device1.getName());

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
			Log.e("error",e.getMessage());
		}
	}


	private void createBond(BluetoothDevice device) throws Exception {

		try {
			Class<?> cl 	= Class.forName("android.bluetooth.BluetoothDevice");
			Class<?>[] par 	= {};

			Method method 	= cl.getMethod("createBond", par);

			method.invoke(device);

		} catch (Exception e) {
			e.printStackTrace();
			Log.e("error",e.getMessage());
			throw e;
		}
	}

	private void sendData(byte[] bytes) {
		try {
			//	Log.d("adnan","Here bb "+bytes.toString());
			mConnector.sendData(bytes);
		} catch (P25ConnectionException e) {
			Log.e("error",e.getMessage());
			e.printStackTrace();
		}
	}

	private void printDemoContent(){
		byte[] initialtop = Printer.printfont(initialContent,FontDefine.FONT_24PX,
				FontDefine.Align_CENTER,(byte)0x1A,PocketPos.LANGUAGE_ENGLISH);
		byte[] top = Printer.printfont(appContent,FontDefine.FONT_24PX,
				FontDefine.Align_CENTER,(byte)0x1A,PocketPos.LANGUAGE_ENGLISH);
		byte[] outlate = Printer.printfont(OutlateBold,FontDefine.FONT_24PX,
				FontDefine.Align_CENTER,(byte)0x1A,PocketPos.LANGUAGE_ENGLISH);
		byte[] bodyb = Printer.printfont(body,FontDefine.FONT_24PX,
				FontDefine.Align_CENTER,(byte)0x1A,PocketPos.LANGUAGE_ENGLISH);
		byte[] bottom	= Printer.printfont(bottomContent,FontDefine.FONT_24PX,FontDefine.Align_CENTER,(byte)0x1A,PocketPos.LANGUAGE_ENGLISH);

		byte[] topText = Printer.printfont(appContent,
				FontDefine.FONT_24PX,FontDefine.Align_CENTER,(byte)0x1A,PocketPos.LANGUAGE_ENGLISH);
		Log.e("TOP:", Arrays.toString(top));
		Log.e("TOP(String):", new String(top));
		Log.e("","................................................");
		Log.e("BOTTOM:", Arrays.toString(bottom));
		Log.e("BOTTOM(String):", new String(bottom));
		Log.e("","................................................");

		initialtop=removeBytes(initialtop,getByteIndex(initialtop));
		top=removeBytes(top,getByteIndex(top));
		bottom=removeBytes(bottom,getByteIndex(bottom));
		outlate=removeBytes(outlate,getByteIndex(outlate));
		bodyb=removeBytes(bodyb,getByteIndex(bodyb));


		byte[] totladata =  new byte[initialtop.length + top.length +outlate.length+ bodyb.length + bottom.length ];
		int offset = 0;

		System.arraycopy(initialtop, 0, totladata, offset, initialtop.length);
		offset += initialtop.length;

		System.arraycopy(top, 0, totladata, offset, top.length);
		offset += top.length;

		System.arraycopy(outlate, 0, totladata, offset, outlate.length);
		offset += outlate.length;

		System.arraycopy(bodyb, 0, totladata, offset, bodyb.length);
		offset += bodyb.length;

		System.arraycopy(bottom, 0, totladata, offset, bottom.length);
		offset+= bottom.length;

		byte[] senddata = PocketPos.FramePack(PocketPos.FRAME_TOF_PRINT, totladata, 0, totladata.length);

		Log.e("TOP:", Arrays.toString(top));
		Log.e("TOP(String):", new String(top));
		Log.e("","................................................");
		Log.e("BOTTOM:", Arrays.toString(bottom));
		Log.e("BOTTOM(String):", new String(bottom));
		Log.e("","................................................");
		Log.e("SEND:", Arrays.toString(senddata));
		Log.e("SEND(String):", new String(senddata));
		Log.e("","................................................");

		senddata=removeBytes(senddata,getByteIndex(senddata));
		senddata=Arrays.copyOfRange(senddata, 0, getByteIndex1(senddata));

		Log.e("SEND:", Arrays.toString(senddata));
		Log.e("SEND(String):", new String(senddata));
		Log.e("","................................................");

		sendData(senddata);

	}

	public int getByteIndex(byte[] a) {
		for (int i = 4; i < a.length; i++) {
			if(a[i]==27)
			{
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
*/		       if(a[i]==90&&a[i+1]==88&&a[i+2]==90&&a[i+3]==88)
			{
				return i-1;
			}
		}

		return 0;
	}

	public byte[] removeBytes(byte[] a,int n) {
		for (int i = n; i < a.length-1; i++) {
			a[i-n]=a[i];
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
					mBluetoothAdapter = BluetoothAdapter.getDefaultAdapter();
					Set<BluetoothDevice> pairedDevices = mBluetoothAdapter.getBondedDevices();

					if (pairedDevices != null) {

						mDeviceList.addAll(pairedDevices);

						updateDeviceLis();
					}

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
				BluetoothDevice device = intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE);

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


/*
	private final BroadcastReceiver mReceiver = new BroadcastReceiver() {
		public void onReceive(Context context, Intent intent) {

			String action = intent.getAction();

			if (BluetoothAdapter.ACTION_STATE_CHANGED.equals(action)) {
				final int state 	= intent.getIntExtra(BluetoothAdapter.EXTRA_STATE, BluetoothAdapter.ERROR);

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
				BluetoothDevice device = intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE);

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
*/

	public void MakeText() {
		String discount="0.0";
		//date=getCurrentDateTime1();
		DatabaseHandler db=new DatabaseHandler(PrintActivity.this);
		Cursor c=db.rawQuery("SELECT memo_date_time,memo_date,Total_discount FROM memos WHERE memo_no='"+TempData.SalesMemoNo+"'");
		String query = "SELECT memo_date_time,memo_date FROM memos WHERE memo_no='"+TempData.SalesMemoNo+"'";
		Log.e("query",query);

		if(c.getCount()>0)
		{
			if(c.moveToFirst())
				do{
				date=c.getString(0);
                memo_date=c.getString(1);
				discount = c.getString(2);
			}while(c.moveToNext());
		}

		date=date.substring(0, date.length()-3);
        memo_date = DateFormatedConverter(memo_date);

		SpannableStringBuilder receiptHeadBuffer56 = new SpannableStringBuilder();
		receiptHeadBuffer56.append(" ");

		SpannableStringBuilder receiptHeadBuffer = new SpannableStringBuilder();
		receiptHeadBuffer.append("\n");
		//String value3 = String.format("%1$-11s %2$8s %3$8s %4$9s"," ",""," ","Mushak - 6.3");
		//receiptHeadBuffer.append(value3);
		receiptHeadBuffer.append(Util.center("Government of the People's Republic",40));
		receiptHeadBuffer.append("\n");
		receiptHeadBuffer.append(Util.center(" of Bangladesh.",40));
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

		Log.e("officename",getPreference("office_name"));
		Log.e("officeadd",getPreference("office_address"));
		Log.e("officephone",getPreference("office_phone"));

		receiptHeadBuffer.append(getPreference("office_name")+","+" "+getPreference("office_address")+", "+getPreference("office_phone"));

		receiptHeadBuffer.append("\n");

		SpannableStringBuilder receiptHeadBufferOutlate = new SpannableStringBuilder();
		receiptHeadBufferOutlate.append(TempData.OutletName+" "+"("+getPreference("OutletCategoryName")+")");

		receiptHeadBufferOutlate.append("\n");
		SpannableStringBuilder receiptHeadBufferBody = new SpannableStringBuilder();
		receiptHeadBufferBody.append(TempData.tempMarket+", "+TempData.tempThana);
		receiptHeadBufferBody.append("\n");

		Log.e("memo_date",memo_date);
		receiptHeadBufferBody.append("Challan#:"+TempData.SalesMemoNo+", "+memo_date);

        receiptHeadBufferBody.append("\n");

        String value = String.format("%1$3s %2$9s %3$11s %4$5s %5$9s", "Item","VAT","Price*","Qty","Total");
        receiptHeadBufferBody.append(value);

		//receiptHeadBufferBody.append(value);

		receiptHeadBufferBody.append("..........................................");
        receiptHeadBufferBody.append("\n");

		Log.e("-----------","----TempData.INVOICE_DETAILS.size()------"+TempData.INVOICE_DETAILS.size());


		if(TempData.INVOICE_DETAILS.size()==1)
		{
			int i;
			for( i=0;i<TempData.INVOICE_DETAILS.size();i++)
			{
				HashMap<String,String> map=TempData.INVOICE_DETAILS.get(i);

				Log.e("valtest",map.get("vat"));
				try{
					if(!map.get("vat").equalsIgnoreCase("null")){
						double mapvat = Double.parseDouble(map.get("vat"));
						vat=String.valueOf(roundTwoDecimals(mapvat));
						if(vat.equalsIgnoreCase("0.00")){
                            vat = "00.00";
						}else{
							vat = String.valueOf(roundTwoDecimals(mapvat));
						}
						Log.e("valtestval",vat);
					} else{
                        vat = "00.00";
					}
				}catch (NumberFormatException e){
					e.printStackTrace();
				}

				String price=String.valueOf(roundTwoDecimals(Double.parseDouble(map.get("price"))));
				totalvat = String.valueOf(roundTwoDecimals(Double.parseDouble(map.get("totalvat"))));
				String total_price=String.valueOf(roundTwoDecimals(Double.parseDouble(map.get("price"))*Double.parseDouble(map.get("quantity"))));

				Log.e("prodcut_length","Product_Name"+map.get("product_name")+"length"+ map.get("product_name").length());
                if(map.get("product_name").length()<=8)
                {
                    int vat_space=(8-map.get("product_name").length())+7;
                    String value1 = String.format("%1$3s %2$"+vat_space+"s %3$9s %4$5s %5$9s", map.get("product_name"),vat,price,map.get("quantity"),total_price);
                    receiptHeadBufferBody.append(value1);
                }
                else
                {
                    String firstPart=map.get("product_name").substring(0,8);
                    String secondPart=map.get("product_name").substring(8).trim();
                    String value1 = String.format("%1$3s %2$7s %3$9s %4$5s %5$9s", firstPart,vat,price,map.get("quantity"),total_price);
                    receiptHeadBufferBody.append(value1);

                    String value2 = String.format("%1$1s %2$2s %3$4s %4$3s %5$8s", secondPart,"","","","");
                    receiptHeadBufferBody.append(value2);
                }

                if(TempData.INVOICE_DETAILS.size()-1!=i)
					receiptHeadBufferBody.append("\n");
			}


			receiptHeadBufferBody.append("\n..........................................");
			String total = String.valueOf(roundTwoDecimals(Double.parseDouble(totalprice)));
			String receivedAmt = String.valueOf(roundTwoDecimals(Double.parseDouble(received_amt)));

			SpannableStringBuilder receiptHeadBufferTotal = new SpannableStringBuilder();

			if (!discount.equalsIgnoreCase("null") && !discount.equalsIgnoreCase("")) {
                receiptHeadBufferTotal.append("" + String.format("%1$-2s %2$3s %3$3s %4$2s %5$5s", "", "", "",
                        "Total Bill:", (Double.parseDouble(total) + Double.parseDouble(discount))));
                receiptHeadBufferTotal.append("\n" + String.format("%1$-2s %2$3s %3$3s %4$2s %5$5s", "", "", "",
                        "(-) Discount:", discount));
            }else
                receiptHeadBufferTotal.append(""+String.format("%1$-2s %2$3s %3$3s %4$2s %5$5s", "","","",
                        "Total Bill:",(Double.parseDouble(total))));

			try {

			receiptHeadBufferTotal.append("\n"+String.format("%1$-2s %2$3s %3$3s %4$2s %5$5s", "","","",
					"Net Payable:",total));

			receiptHeadBufferTotal.append("\n"+String.format("%1$-4s %2$3s %3$2s %4$1s %5$5s", "","","",
					"Total VAT:",totalvat));

			//receiptHeadBufferTotal.append("\n"+String.format("%1$-4s %2$3s %3$3s %4$2s %5$5s", "","", "","Received:", roundTwoDecimals(Double.parseDouble(TempData.InvoicePayment))));
			receiptHeadBufferTotal.append("\n"+String.format("%1$-4s %2$3s %3$3s %4$2s %5$5s", "","", "","Received:", receivedAmt)); // previous memmo cache issue

			//	Double due = (Double.parseDouble(TempData.InvoiceTotal)) - (Double.parseDouble(TempData.InvoiceTotal));
				Double due = (Double.parseDouble(total)) - (Double.parseDouble(total));

				//receiptHeadBufferTotal.append("\n"+String.format("%1$-4s %2$3s %3$5s %4$4s %5$5s", "","", "","Refund:",roundTwoDecimals(due)));
				receiptHeadBufferTotal.append("\n"+String.format("%1$-4s %2$3s %3$5s %4$4s %5$5s", "","", "","Refund:",due));

			} catch (NumberFormatException e) {
				e.printStackTrace();
			}

			if((TempData.TempGift !="Nill"&&TempData.TempGift!="")||TempData.TempBonus!=""||TempData.TempExtraBonus!=""||MemoDetails.discount_info.length()>0)

				receiptHeadBufferTotal.append("\n...............................");

			SpannableStringBuilder receiptHeadBuffer1 = new SpannableStringBuilder();

			if(TempData.TempGift !="Nill" && TempData.TempGift!="")
			{
				receiptHeadBuffer1.append("\n"+String.format("%1$-38s", "Gift:"+TempData.TempGift));
			}
			if(TempData.TempBonus!="" && TempData.TempExtraBonus.equals(""))
				receiptHeadBuffer1.append("\n"+String.format("%1$-38s", "Bonus:"+TempData.TempBonus));

			if(TempData.TempBonus.equals("") && TempData.TempExtraBonus!="")
				receiptHeadBuffer1.append("\n"+String.format("%1$-38s", "Bonus:"+TempData.TempExtraBonus));

			if(TempData.txtBonusPolicy!="")
			receiptHeadBuffer1.append("\n"+String.format("%1$-38s", "Bonus:"+TempData.txtBonusPolicy));

			if(TempData.TempBonus!="" && TempData.TempExtraBonus!="")
				receiptHeadBuffer1.append("\n"+String.format("%1$-38s", "Bonus:"+TempData.TempBonus+","+TempData.TempExtraBonus));

			if(MemoDetails.discount_info!="")
				receiptHeadBuffer1.append("\n"+String.format("%1$-38s", "Discount:"+MemoDetails.discount_info));


			Log.e("BUFFER1 AFTER APPEND:", ""+receiptHeadBuffer.toString());

			receiptHeadBuffer1.append("\n..........................................");

			SpannableStringBuilder receiptHeadBuffer3 = new SpannableStringBuilder();
			receiptHeadBuffer3.append("\n\n"+getPreference("Name")+"("+getPreference("Territory_Name")+")");
			receiptHeadBuffer3.append("\n"+"Sales Officer");
			receiptHeadBuffer3.append("\n"+"* Product(s) price are SD free & including VAT");
			receiptHeadBuffer3.append("\n"+"Thank You!");
			receiptHeadBuffer3.append("\n");
			receiptHeadBuffer3.append("\n");
			receiptHeadBuffer3.append("\n");
			receiptHeadBuffer3.append("\n");

			initialContent = receiptHeadBuffer56.toString();
			appContent = receiptHeadBuffer.toString();
			bottomContent = receiptHeadBuffer1.toString();
			boldthanku = receiptHeadBuffer3.toString();
			OutlateBold = receiptHeadBufferOutlate.toString();
			body = receiptHeadBufferBody.toString();
			totaltext = receiptHeadBufferTotal.toString();
			//othertotal = receiptHeadBuffer11.toString();
			TextView txtText= findViewById(R.id.txtText);
			txtText.setText(initialContent+appContent+OutlateBold+body+totaltext+othertotal+bottomContent+boldthanku);

			TempData.printBlankContent=initialContent;
			TempData.printTopContent=appContent;
			TempData.PrintOutlate=OutlateBold;
			TempData.PrintBody=body;
			TempData.printBottomContent=bottomContent;
			TempData.printName="memo";
			TempData.printTotal=totaltext;
			TempData.printOthers=othertotal;
			TempData.AllprintName="memo";
			TempData.printboldthank="thanku";
			TempData.printThanku=boldthanku;
			Log.e("Tetst", TempData.TempBonus);
			TempData.INVOICE_DETAILS.clear();
			TempData.TempGift="";
			TempData.TempBonus="";
			TempData.TempExtraBonus="";
			TempData.txtBonusPolicy="";
			Log.e("length",TempData.printThanku.getBytes().length+"");



		}
		else
		{
			int i;
			for( i=0;i<TempData.INVOICE_DETAILS.size();i++)
			{
				HashMap<String,String> map=TempData.INVOICE_DETAILS.get(i);

				//Log.e("valtesting",map.get("vat"));
				try{
					if(!map.get("vat").equalsIgnoreCase("null")){
						double mapvat = Double.parseDouble(map.get("vat"));
						vat=String.valueOf(roundTwoDecimals(mapvat));
						if(vat.equalsIgnoreCase("0.00")){
							vat = "00.00";
						}else{
							vat = String.valueOf(roundTwoDecimals(mapvat));
						}
						Log.e("valtesting",vat);
					}else{
						vat="00.00";
					}

				}catch (NumberFormatException e){
					e.printStackTrace();
				}

				String price=String.valueOf(roundTwoDecimals(Double.parseDouble(map.get("price"))));
				totalvat = String.valueOf(roundTwoDecimals(Double.parseDouble(map.get("totalvat"))));
				String total_price=String.valueOf(roundTwoDecimals(Double.parseDouble(map.get("price"))*Double.parseDouble(map.get("quantity"))));

				Log.e("prodcut_length","Product_Name"+map.get("product_name")+"length"+ map.get("product_name").length());

                if(map.get("product_name").length()<=8)
                {
                    int vat_space=(8-map.get("product_name").length())+7;
                    String value1 = String.format("%1$3s %2$"+vat_space+"s %3$9s %4$5s %5$9s", map.get("product_name"),vat,price,map.get("quantity"),total_price);
                    receiptHeadBufferBody.append(value1);
                }
                else
                {
                    String firstPart=map.get("product_name").substring(0,8);
                    String secondPart=map.get("product_name").substring(8).trim();
                    String value1 = String.format("%1$3s %2$7s %3$9s %4$5s %5$9s", firstPart,vat,price,map.get("quantity"),total_price);
                    receiptHeadBufferBody.append(value1);

                    String value2 = String.format("%1$1s %2$2s %3$4s %4$3s %5$8s", secondPart,"","","","");
                    receiptHeadBufferBody.append(value2);


                }

				if(TempData.INVOICE_DETAILS.size()-1!=i)
					receiptHeadBufferBody.append("\n");

			}



			receiptHeadBufferBody.append("\n..........................................");
			String total = String.valueOf(roundTwoDecimals(Double.parseDouble(totalprice)));
			String receivedAmt = String.valueOf(roundTwoDecimals(Double.parseDouble(received_amt)));

			SpannableStringBuilder receiptHeadBufferTotal = new SpannableStringBuilder();

            Log.e("discount&total",discount+"  "+total);
            if (!discount.equalsIgnoreCase("null") && !discount.equalsIgnoreCase("")) {
                receiptHeadBufferTotal.append("" + String.format("%1$-2s %2$3s %3$3s %4$2s %5$5s", "", "", "",
                        "Total Bill:", (Double.parseDouble(total) + Double.parseDouble(discount))));

                receiptHeadBufferTotal.append("\n"+String.format("%1$-2s %2$3s %3$3s %4$2s %5$5s", "","","",
                        "(-) Discount:",discount));
            }else
                receiptHeadBufferTotal.append(""+String.format("%1$-2s %2$3s %3$3s %4$2s %5$5s", "","","",
                        "Total Bill:",(Double.parseDouble(total))));


			receiptHeadBufferTotal.append("\n"+String.format("%1$-2s %2$3s %3$3s %4$2s %5$5s", "","","",
					"Net Payable:",total));

			receiptHeadBufferTotal.append("\n"+String.format("%1$-4s %2$3s %3$2s %4$1s %5$5s", "","","",
					"Total Vat:",totalvat));

			//receiptHeadBufferTotal.append("\n"+String.format("%1$-4s %2$3s %3$3s %4$2s %5$5s", "","", "","Received:",String.valueOf(roundTwoDecimals(Double.parseDouble(TempData.InvoicePayment)))));
			receiptHeadBufferTotal.append("\n"+String.format("%1$-4s %2$3s %3$3s %4$2s %5$5s", "","", "","Received:", receivedAmt));

			//Double due = (Double.parseDouble(TempData.InvoiceTotal)) - (Double.parseDouble(TempData.InvoiceTotal));
			Double due = (Double.parseDouble(total)) - (Double.parseDouble(total));

			receiptHeadBufferTotal.append("\n"+String.format("%1$-4s %2$3s %3$5s %4$4s %5$5s", "","",
					"","Refund:",due));


			if((TempData.TempGift !="Nill"&&TempData.TempGift!="")||TempData.TempBonus!=""||TempData.TempExtraBonus!=""||MemoDetails.discount_info.length()>0)

				receiptHeadBufferTotal.append("\n................................");

			SpannableStringBuilder receiptHeadBuffer1 = new SpannableStringBuilder();

			if(TempData.TempGift !="Nill"&&TempData.TempGift!="")
			{
				receiptHeadBuffer1.append("\n"+String.format("%1$-38s", "Gift:"+TempData.TempGift));
			}

			if(TempData.TempBonus!="" && TempData.TempExtraBonus.equals(""))
				receiptHeadBuffer1.append("\n"+String.format("%1$-38s", "Bonus:"+TempData.TempBonus));

			if(TempData.TempBonus.equals("") && TempData.TempExtraBonus!="")
				receiptHeadBuffer1.append("\n"+String.format("%1$-38s", "Bonus:"+TempData.TempExtraBonus));


			if(TempData.txtBonusPolicy!="")
				receiptHeadBuffer1.append("\n"+String.format("%1$-38s", "Bonus:"+TempData.txtBonusPolicy));

			if(TempData.TempBonus!="" && TempData.TempExtraBonus!="")
				receiptHeadBuffer1.append("\n"+String.format("%1$-38s", "Bonus:"+TempData.TempBonus+","+TempData.TempExtraBonus));
			if(MemoDetails.discount_info!="")
				receiptHeadBuffer1.append("\n"+String.format("%1$-38s", "Discount:"+MemoDetails.discount_info));

			Log.e("BUFFER1 AFTER APPEND:", ""+receiptHeadBuffer.toString());


			receiptHeadBuffer1.append("\n..........................................");
			SpannableStringBuilder receiptHeadBuffer3 = new SpannableStringBuilder();
			receiptHeadBuffer3.append("\n\n"+getPreference("Name")+"("+getPreference("Territory_Name")+")");
			receiptHeadBuffer3.append("\n"+"Sales Officer");
			receiptHeadBuffer3.append("\n"+"* Product(s) price are SD free & including VAT");
			receiptHeadBuffer3.append("\n"+"Thank You!");
			receiptHeadBuffer3.append("\n");
			receiptHeadBuffer3.append("\n");
			receiptHeadBuffer3.append("\n");
			receiptHeadBuffer3.append("\n");

			initialContent = receiptHeadBuffer56.toString();
			appContent = receiptHeadBuffer.toString();
			bottomContent = receiptHeadBuffer1.toString();
			boldthanku = receiptHeadBuffer3.toString();
			OutlateBold = receiptHeadBufferOutlate.toString();
			body = receiptHeadBufferBody.toString();
			totaltext = receiptHeadBufferTotal.toString();
			//othertotal = receiptHeadBuffer11.toString();
			TextView txtText= findViewById(R.id.txtText);
			txtText.setText(initialContent+appContent+OutlateBold+body+totaltext+othertotal+bottomContent+boldthanku);

			TempData.printBlankContent=initialContent;
			TempData.printTopContent=appContent;
			TempData.centerbin=centerbin;
			TempData.printBottomContent=bottomContent;
			TempData.PrintOutlate=OutlateBold;
			TempData.PrintBody=body;
			TempData.printName="memo";
			TempData.printTotal=totaltext;
			TempData.printOthers=othertotal;
			TempData.AllprintName="memo";
			TempData.printboldthank="thanku";
			TempData.printThanku=boldthanku;
			Log.e("Tetst", receiptHeadBuffer.toString());
			TempData.INVOICE_DETAILS.clear();
			TempData.TempGift="";
			TempData.TempBonus="";
			TempData.TempExtraBonus="";
            TempData.txtBonusPolicy="";
			Log.e("Tetst", TempData.TempBonus+"no data");
		}
	}

	public String roundTwoDecimals(double d) {

		Log.e("Double:", String.valueOf(d));
		Log.e("Modulus:", String.valueOf(d%1));
		return String.format("%.2f", d);
	}

	public static String rightPadding(String str, int num) {
		return String.format("%1$-" + num + "s", str);
	}

	@Override
	public void onBackPressed() {
		super.onBackPressed();
		startActivity(new Intent(PrintActivity.this,SalesOrderDetailsActivity.class));
		finish();
	}

	private void LogoutDialog() {
		AlertDialog.Builder alertDialogBuilder = new AlertDialog.Builder(
				PrintActivity.this);
		alertDialogBuilder
				.setMessage("Are you sure?")
				.setCancelable(false)
				.setNegativeButton("Yes",new DialogInterface.OnClickListener() {
					public void onClick(DialogInterface dialog,int id) {
						//startActivity(new Intent(PrintActivity.this,Login.class));
						dialog.cancel();
						finish();
					}
				});
		alertDialogBuilder.setPositiveButton("Cancel", new DialogInterface.OnClickListener() {
			public void onClick(DialogInterface dialog,int id) {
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

			pDialog = new ProgressDialog(PrintActivity.this);
			pDialog.setMessage("Please wait...");
			pDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
			pDialog.setIndeterminate(false);
			pDialog.setCancelable(false);
			pDialog.show();
		}

		@Override
		protected String doInBackground(String... args) {


			String url=URL.PRINT_JSON;

			JSONObject jsonObject = new JSONObject();
			try {
				jsonObject.accumulate("product_order_id", "7");
			} catch (JSONException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}

			Log.d("adnan","Json :"+jsonObject.toString());
			JSONResponse_Route = JsonParse.makeServiceCall(url,jsonObject.toString());
			Log.d("adnan","GGGGG "+JSONResponse_Route);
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

					} catch (Exception e) { }

				}

				private void parseXmlresponseForProductCatagory(String response) throws JSONException
				{


					if (response != null)
					{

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

					}
					else
					{
						Log.e("ServiceHandler", "Couldn't get any data from the url");
					}


				}


			});

			pDialog.dismiss();
		}
	}

	public String getCurrentDateTime1()
	{
		DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd hh:mm");
		Date date = new Date();
		String CurrentDate =dateFormat.format(date);

		return CurrentDate;

	}

	@Override
	public boolean onKeyDown(int keyCode, KeyEvent event) {
		if(keyCode==KeyEvent.KEYCODE_BACK)


			return false;
		return false;

	}
}

