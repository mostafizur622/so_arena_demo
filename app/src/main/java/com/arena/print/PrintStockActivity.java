package com.arena.print;

import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.database.Cursor;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Bundle;
import android.util.Log;
import android.view.KeyEvent;
import android.view.Menu;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.arena.smc.sales.DatabaseHandler;
import com.arena.smc.sales.MemoDetails;
import com.arena.smc.sales.OutletAccountActivity;
import com.arena.smc.sales.R;
import com.arena.smc.sales.SO_Mini_Store_StatusActivity;
import com.arena.smc.util.ParentActivity;
import com.arena.smc.util.TempData;
import com.rt.printerlibrary.connect.PrinterInterface;
import com.rt.printerlibrary.factory.printer.PrinterFactory;
import com.rt.printerlibrary.factory.printer.ThermalPrinterFactory;
import com.rt.printerlibrary.observer.PrinterObserver;
import com.rt.printerlibrary.observer.PrinterObserverManager;
import com.rt.printerlibrary.printer.RTPrinter;

import java.lang.reflect.Method;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.Set;

public class PrintStockActivity extends ParentActivity implements PrinterObserver {
	private Button mConnectBtn;
	private Button mEnableBtn;
	private Button mPrintDemoBtn;

	private Spinner mDeviceSp;
	 BluetoothDevice mmDevice;
	private ProgressDialog mProgressDlg;
	private ProgressDialog mConnectingDlg;

	private BluetoothAdapter mBluetoothAdapter;

	private P25Connector mConnector;


	DatabaseHandler db;

	String printcontent ="";
	String botttomcontent ="";
	private ArrayList<BluetoothDevice> mDeviceList = new ArrayList<BluetoothDevice>();
    Cursor c1;
    String StockQuery;
	String ProductCategoryId,ProductType_ID;
	private RTPrinter rtPrinter =BaseApplication.getInstance().getRtPrinter();
	private PrinterFactory printerFactory;
	private PrinterInterface curPrinterInterface = null;

	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);

		setContentView(R.layout.print_main1);

		if(rtPrinter==null) {
			/*BaseApplication.instance.setCurrentCmdType(BaseEnum.CMD_ESC);
			printerFactory = new ThermalPrinterFactory();
			rtPrinter = printerFactory.create();
			rtPrinter.setPrinterInterface(curPrinterInterface);
			PrinterObserverManager.getInstance().add(this);*/

		}
		else {
			rtPrinter.disConnect();
			TempData.selectedDevice="0";
		}

		Bundle b = getIntent().getExtras();
		final String FROM = b.getString("From");
		ProductCategoryId = b.getString("ProductCategoryId");
		ProductType_ID = b.getString("ProductType_ID");


		Button btnLastMemo=(Button)findViewById(R.id.btnLastMemo);

		btnLastMemo.setOnClickListener(new OnClickListener() {

			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub

				if(FROM.equalsIgnoreCase("SalesOrderDetails"))
				{
					try {
						mConnector.disconnect();
					} catch (P25ConnectionException e) {
						e.printStackTrace();
					}

					startActivity(new Intent(PrintStockActivity.this,OutletAccountActivity.class));
					finish();
				}

				else if(FROM.equalsIgnoreCase("StoreStatus")) {
					try {
						mConnector.disconnect();
					} catch (P25ConnectionException e) {
						e.printStackTrace();
					}

					startActivity(new Intent(PrintStockActivity.this, SO_Mini_Store_StatusActivity.class));
					finish();
				}

				else if(FROM.equalsIgnoreCase("MemoDetails"))
				{
					try {
						mConnector.disconnect();
					} catch (P25ConnectionException e) {
						e.printStackTrace();
					}
					TempData.editMemo="";
					TempData.SalesMemoNo="";
					TempData.From_App="";
					startActivity(new Intent(PrintStockActivity.this,MemoDetails.class));
					finish();
				}
			}
		});


		MakeText();



		mBluetoothAdapter = BluetoothAdapter.getDefaultAdapter();
		mConnectBtn			= (Button) findViewById(R.id.btn_connect);
		mEnableBtn			= (Button) findViewById(R.id.btn_enable);
		mPrintDemoBtn 		= (Button) findViewById(R.id.btn_print_demo1);
		/*mPrintBarcodeBtn 	= (Button) findViewById(R.id.btn_print_barcode);
		mPrintImageBtn 		= (Button) findViewById(R.id.btn_print_image);
		mPrintReceiptBtn 	= (Button) findViewById(R.id.btn_print_receipt);
		mPrintTextBtn		= (Button) findViewById(R.id.btn_print_text);*/
		mDeviceSp 			= (Spinner) findViewById(R.id.sp_device);


		mDeviceSp.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
			@Override
			public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {

				mmDevice = mDeviceList.get(i);
			}

			@Override
			public void onNothingSelected(AdapterView<?> adapterView) {

			}
		});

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
					mmDevice =mDeviceList.get(0);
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
					Log.e("conSuccess", "Success");

				}

				@Override
				public void onConnectionFailed(String error) {
					mConnectingDlg.dismiss();
					Log.e("conFail", error);
				}

				@Override
				public void onConnectionCancelled() {
					mConnectingDlg.dismiss();
					Log.e("conCancel", "Cancel");
				}

				@Override
				public void onDisconnected() {
					showDisonnected();
					Log.e("conDis", "Discount");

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
						Toast.makeText(PrintStockActivity.this, "Please enable bluetooth!", Toast.LENGTH_LONG).show();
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
						Toast.makeText(PrintStockActivity.this, "Please pair your mobile with bluetooth printer!", Toast.LENGTH_LONG).show();
					}

				}
			});


			//print demo text
			mPrintDemoBtn.setOnClickListener(new OnClickListener() {
				@Override
				public void onClick(View v) {
					//Toast.makeText(PrintStockActivity.this, "you hava get", Toast.LENGTH_SHORT).show();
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
		//mmDevice = mBluetoothAdapter.getRemoteDevice(device1.toString());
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

	private void printDemoContent(){

        //Toast.makeText(this, ""+ printcontent, Toast.LENGTH_SHORT).show();
		byte[] top = Printer.printfont(printcontent,FontDefine.FONT_24PX,
				FontDefine.Align_CENTER,(byte)0x1A,PocketPos.LANGUAGE_ENGLISH);
		byte[] bottom	= Printer.printfont(botttomcontent,FontDefine.FONT_24PX,FontDefine.Align_CENTER,(byte)0x1A,PocketPos.LANGUAGE_ENGLISH);

		byte[] topText = Printer.printfont(printcontent,
				FontDefine.FONT_24PX,FontDefine.Align_CENTER,(byte)0x1A,PocketPos.LANGUAGE_ENGLISH);
		Log.e("TOP:", Arrays.toString(top));
		Log.e("TOP(String):", new String(top));
		Log.e("","................................................");
		Log.e("BOTTOM:", Arrays.toString(bottom));
		Log.e("BOTTOM(String):", new String(bottom));
		Log.e("","................................................");

		top=removeBytes(top,getByteIndex(top));
		bottom=removeBytes(bottom,getByteIndex(bottom));

		byte[] totladata =  new byte[top.length + bottom.length];
		int offset = 0;
		System.arraycopy(top, 0, totladata, offset, top.length);
		offset += top.length;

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
	
	public int getByteIndex(byte[] a)
	{
		for (int i = 4; i < a.length; i++) {
		       if(a[i]==27)
		       {
		    	   return i;
		       }
		  }
		
		return 0;
		
	}
	
	public int getByteIndex1(byte[] a)
	{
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
				//updateDeviceLis();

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
	
	 public void MakeText()
	 {

		 db=new DatabaseHandler(PrintStockActivity.this);

         StringBuffer receiptHeadBuffer = new StringBuffer();
         receiptHeadBuffer.append("\n");
         receiptHeadBuffer.append(Util.center("Arena Phone BD Ltd.",40));
         receiptHeadBuffer.append("\n");
         receiptHeadBuffer.append("Area Office: "+getPreference("office_name"));
         receiptHeadBuffer.append("\n");
         receiptHeadBuffer.append(getPreference("office_address")+", "+getPreference("office_phone"));
		 receiptHeadBuffer.append("\n");
		 receiptHeadBuffer.append("#Date"+", "+getCurrentDateTime1());

		 receiptHeadBuffer.append("\n");
		 receiptHeadBuffer.append("..........................................");

         String value = String.format("%1$-13s %2$11s %3$15s","ProductName", "Unit", "Stock QTY");
         receiptHeadBuffer.append(value);
		 receiptHeadBuffer.append("\n");
         receiptHeadBuffer.append("..........................................");


		 if(ProductCategoryId.equals("0"))
			 StockQuery = "select ss.product_id ,p.product_name,u.unit_name, ss.quantity2+vs.quantity1 as stock_quantity,ss.unit from (Select ss.product_id,sum(quantity) as quantity2,product_type_id, unit from so_stocks ss group by product_id) as ss INNER JOIN (Select vs.product_id,sum(quantity) as quantity1 from van_stocks vs group by product_id) as vs  on ss.product_id=vs.product_id LEFT JOIN Unit u on ss.unit==u.unit_id LEFT JOIN products as p on vs.product_id==p.product_id WHERE  ss.product_type_id='"+ProductType_ID+"' AND stock_quantity!=0 Group By SS.product_id order by p.product_order ASC";
		 else
			 StockQuery = "select ss.product_id ,p.product_name,u.unit_name, ss.quantity2+vs.quantity1 as stock_quantity,ss.unit from (Select ss.product_id,sum(quantity) as quantity2,product_type_id, unit from so_stocks ss group by product_id) as ss INNER JOIN (Select vs.product_id,sum(quantity) as quantity1 from van_stocks vs group by product_id) as vs  on ss.product_id=vs.product_id LEFT JOIN Unit u on ss.unit==u.unit_id LEFT JOIN products as p on vs.product_id==p.product_id WHERE p.product_category_id="+"'"+ProductCategoryId+"' AND ss.product_type_id='"+ProductType_ID+"' AND stock_quantity!=0 Group By SS.product_id order by p.product_order ASC";

		 c1=db.rawQuery(StockQuery);
		 Log.e("SO STORE STOCK QUERY",""+StockQuery );

		 ArrayList<HashMap<String,String>> productList=new ArrayList<HashMap<String,String>>();
		 if(c1!=null) {
			 if (c1.moveToFirst()) {
				 do {

					 HashMap<String, String> map = new HashMap<String, String>();

					 String productname = c1.getString(1);
					 String unit = c1.getString(2);
					 String quantity = roundTwoDecimals(c1.getDouble(3));

					 Log.e("product_id", c1.getString(0));
					 Log.e("product_namevalue", c1.getString(1));
					 Log.e("product_unitvalue", c1.getString(2));
					 Log.e("product_Quantityvalue", roundTwoDecimals(c1.getDouble(3)));
					 Log.e("UnitIDvalue", c1.getString(4));

					 if(productname.length()<=13)
					 {
						 String value1 = String.format("%1$-13s %2$13s %3$13s",productname, unit, quantity);
						 receiptHeadBuffer.append(value1);
					 }
					 else
					 {
						 String firstPart=productname.substring(0,14);
						 String secondPart=productname.substring(14,productname.length());
						 String value1 = String.format("%1$-13s %2$13s %3$13s", firstPart, unit, quantity);
						 receiptHeadBuffer.append(value1);

						 receiptHeadBuffer.append("\n");
						 String value2 = String.format("%1$-13s %2$13s %3$13s", secondPart, "", "");
						 receiptHeadBuffer.append(value2);
					 }

					 //String value1 = String.format("%1$-15s %2$9s %3$9s", productname, unit, quantity);
					 //receiptHeadBuffer.append(value1);
					 StringBuffer receiptHeadBuffer1 = new StringBuffer();
                     receiptHeadBuffer1.append("\n"+"Thank You!");
                     receiptHeadBuffer1.append("\n\n\n\n\n");

                     printcontent = receiptHeadBuffer.toString();
					 botttomcontent = receiptHeadBuffer1.toString();

					 TextView txtText=(TextView)findViewById(R.id.txtText);
					 txtText.setText(printcontent+botttomcontent);
					 receiptHeadBuffer.append("\n");

				 } while (c1.moveToNext());
			 }
		 }

		 printcontent = receiptHeadBuffer.toString();
		 Log.e("appcontent", printcontent);
         TempData.SO_Stock_print=printcontent+botttomcontent;
         TempData.printName="so_stock";
         TempData.printTopContent=" ";
		 TempData.printBottomContent=" ";
		 TempData.printTopContentProductReceive="";
		 TempData.printBottonText="";
		 TempData.AllprintValue="";
		 TempData.AllprintName="";
	 }

	 @Override
    public void onBackPressed() {
    	super.onBackPressed();
    	startActivity(new Intent(PrintStockActivity.this,SO_Mini_Store_StatusActivity.class));
    	finish();
    }
	
	private void LogoutDialog() {
		AlertDialog.Builder alertDialogBuilder = new AlertDialog.Builder(
				PrintStockActivity.this);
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

	@Override
	public void printerObserverCallback(PrinterInterface printerInterface, int i) {

	}

	@Override
	public void printerReadMsgCallback(PrinterInterface printerInterface, byte[] bytes) {

	}
}
	
