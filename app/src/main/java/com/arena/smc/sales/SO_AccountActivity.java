package com.arena.smc.sales;

import java.util.ArrayList;
import java.util.List;

import com.arena.smc.adaper.ProductNameForAddVehicleAdaper;
import com.arena.smc.sales.productRecquisition.ProductRequisition;
import com.arena.smc.sales.productRecquisition.ProductRequisitionEditCopy;
import com.arena.smc.sales.productRecquisition.ProductRequisitionList;
import com.arena.smc.util.DatabaseBackManager;
import com.arena.smc.util.ParentActivity;
import com.arena.smc.util.TempData;


import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.os.Bundle;
import android.text.Editable;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.view.Window;
import android.view.View.OnClickListener;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;
import android.widget.LinearLayout.LayoutParams;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.AdapterView.OnItemClickListener;

public class SO_AccountActivity extends ParentActivity implements  OnClickListener, OnItemClickListener{

	/*public static final String[] titles = new String[] { "Apps Inbox",
		"Current Promotions","Visit Plan","SO Target","SO Store Status",
		"Vehicle Stock Status","Add Vehicle Stock","Product Receive",
		"Product Return","Product Return List","Claim","Claim List","Create New Market","Create New Outlet","Bonus Party Affiliation","Memo Web To App",
		"Day Close","Database Backup","Price Update","Change Password","About","Price List","FAQ"
	};*/


	/*public static final String[] titles = new String[] { "Apps Inbox",
			"Current Promotions","Visit Plan","SO Target","SO Store Status",
			"Vehicle Stock Status","Single Product Restore","Add Vehicle Stock","Product Receive",
			"Product Return","Product Return List","Claim","Claim List","Create New Market","Create New Outlet","Bonus Party Affiliation",
			"Day Close","Database Backup","Change Password","About","FAQ"
	};*/

	public static final String[] titles = new String[] { "Apps Inbox",
			"Current Promotions","Visit Plan","SO Target","SO Store Status",
			"Vehicle Stock Status","Single Product Restore","Add Vehicle Stock","Product Receive",
			"Product Return","Product Return List","Create New Market","Create New Outlet","Bonus Party Affiliation",
			"Day Close","Database Backup","Change Password","Stock Comparison Report","Attendance","About","FAQ"
	};

	public static final Integer[] images = { R.drawable.ic_launcher,
		R.drawable.ic_launcher,
		R.drawable.ic_launcher,
		R.drawable.ic_launcher,
		R.drawable.ic_launcher,
		R.drawable.ic_launcher,
		R.drawable.ic_launcher,
		R.drawable.ic_launcher,
		R.drawable.ic_launcher,
		R.drawable.ic_launcher,
		R.drawable.ic_launcher,
		R.drawable.ic_launcher,
		R.drawable.ic_launcher,
		R.drawable.ic_launcher,
		R.drawable.ic_launcher,
		R.drawable.ic_launcher,
		R.drawable.ic_launcher,
		R.drawable.ic_launcher,
		R.drawable.ic_launcher,
		R.drawable.ic_launcher,
		R.drawable.ic_launcher,
		R.drawable.ic_launcher,
		R.drawable.ic_launcher
	};
	private ListView listView;
	private List<RowItem> rowItems;

	private Button btnBack, btnHome;
	TextView HeaderTitleTv, CodeNoTv;

	String Distributor_Id="",RSO_Id="",RSO_Code="";
	public static final String MyPREFERENCES = "MyPrefs" ;
	SharedPreferences sharedpreferences;
	DatabaseHandler db;
	
	
	

	@Override 
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		requestWindowFeature(Window.FEATURE_NO_TITLE);
		setContentView(R.layout.outlet_account_details);
		TextView txtUser=(TextView)findViewById(R.id.txtUser);
		txtUser.setText(getPreference("UserName"));

/*		HeaderTitleTv = (TextView)findViewById(R.id.txtTitleName);
		CodeNoTv = (TextView)findViewById(R.id.txtSOCode);

		HeaderTitleTv.setText("SO Dashboard");
		CodeNoTv.setText("SO Code");*/

		db=new DatabaseHandler(SO_AccountActivity.this);
		DisplayMetrics dm = new DisplayMetrics();
		getWindowManager().getDefaultDisplay().getMetrics(dm);
		int width=dm.widthPixels/20;
		
		
		LinearLayout layout = (LinearLayout)findViewById(R.id.layoutListview);
		LayoutParams params = new LayoutParams(LayoutParams.MATCH_PARENT,LayoutParams.MATCH_PARENT);            
		params.setMargins(width, 0, width, 0); 
		layout.setLayoutParams(params);
		
		
		
		listView = (ListView) findViewById(R.id.listViewForOutletAccount);
		
		HeaderTitleTv = (TextView)findViewById(R.id.txtTitleName);
		CodeNoTv = (TextView)findViewById(R.id.txtSOCode);
		HeaderTitleTv.setText("SO Dashboard");
		CodeNoTv.setText(getPreference("SO"));
		
		initiateButtons(btnBack, R.id.btn_back);
		initiateButtons(btnHome, R.id.btn_home); 
		
//		 startService(new Intent(this, GPSUpdateService.class));


		rowItems = new ArrayList<RowItem>();


		for (int i = 0; i < titles.length; i++) {
			RowItem item = new RowItem(images[i], titles[i]);
			rowItems.add(item);
		}

		
		CustomAdapter adapter = new CustomAdapter(this,
				R.layout.list_item_leaf, rowItems);
		listView.setAdapter(adapter); 
		listView.setOnItemClickListener(this);

	}


	public void initiateButtons(Button btn, int id)
	{ 
		btn = (Button) findViewById(id);
		btn.setOnClickListener((OnClickListener) this);  
	}

	
	@Override
	public void onClick(View v) {
		// TODO Auto-generated method stub

		if(v.getId()==R.id.btn_back)
		{

			Intent idd = new Intent(SO_AccountActivity.this, MainActivity.class);
			startActivity(idd);
			finish();
		}

		else if(v.getId()==R.id.btn_home){ 
			Intent intent = new Intent(SO_AccountActivity.this, MainActivity.class);
			startActivity(intent);
			finish();  
		}
		
	}



	@Override
	public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
		// TODO Auto-generated method stub
		Intent intent;

		Log.e("positions", String.valueOf(position));
		switch (position) {

		case 0:

			intent = new Intent(SO_AccountActivity.this, SO_InboxActivity.class);
			startActivity(intent);
			finish();  
			break;

		case 1:
			intent = new Intent(SO_AccountActivity.this, CurrentPromotionsActivity.class);
			startActivity(intent);
			finish();  
			break;
		case 2:
			intent = new Intent(SO_AccountActivity.this, SO_VisitPlanActivity.class);
			startActivity(intent);
			finish();  
			break;
		/*case 3:
			intent = new Intent(SO_AccountActivity.this, SO_DoctorVisitPlanActivity.class);
			startActivity(intent);
			finish();  
			break;*/
		case 3:
			intent = new Intent(SO_AccountActivity.this, SO_Target_ListActivity.class);
			startActivity(intent);
			finish();  
			break;
		case 4:
			intent = new Intent(SO_AccountActivity.this, SO_Mini_Store_StatusActivity.class);
			startActivity(intent);
			finish();  
			break;
		case 5:
			intent = new Intent(SO_AccountActivity.this, SO_ViewVehicleStoctActivity.class);
			startActivity(intent);
			finish();  
			break;

		case 6:
			intent = new Intent(SO_AccountActivity.this, SingleProductRestoreVehicleActivity.class);
			startActivity(intent);
			finish();
			break;

		case 7:
		ProductNameForAddVehicleAdaper.chxSelected.clear();
			ProductNameForAddVehicleAdaper.ProductQuantity.clear();
			intent = new Intent(SO_AccountActivity.this, SO_AddVehicleStoctActivity.class);
			intent.putExtra("Name", "AddVehicleStoct");
			startActivity(intent);
			finish();  
			break;
		case 8:
			intent = new Intent(SO_AccountActivity.this, SO_Receive_ProductActivity.class);
			intent.putExtra("From", "SO");
			startActivity(intent);
			finish();  
			break;
		case 9:
			intent = new Intent(SO_AccountActivity.this, SO_ProductReturnActivity.class);
			TempData.RerurnProductDetails.clear();
			TempData.SelectedProductList.clear();
			intent.putExtra("From", "GENERAL");
			startActivity(intent);
			finish();  
			break;
		case 10:
			intent = new Intent(SO_AccountActivity.this, SO_ProductReturnList.class);
			startActivity(intent);
			finish();  
			break;
			
		/*case 11:
			TempData.ChallanNo="";
			TempData.claimID="";
			intent = new Intent(SO_AccountActivity.this, SO_AddVehicleStoctActivity.class);
			intent.putExtra("Name", "Claim");
			startActivity(intent);
			finish();  
			break;*/
			
		/*case 12:
			intent = new Intent(SO_AccountActivity.this, SO_ClaimListActivity.class);
			startActivity(intent);
			finish();  
			break;*/
			
		case 11:
			intent = new Intent(SO_AccountActivity.this, SO_Create_New_MarketActivity.class);
			intent.putExtra("PathName", "OSAccount");
			startActivity(intent);
			finish();  
			break;
		case 12:


			if(db.checkOutletCreatePermission(getCurrentDateTime())) {
			intent = new Intent(SO_AccountActivity.this, SO_New_OutletActivity.class);
			intent.putExtra("PathName", "OSAccount");
			startActivity(intent);
			finish();
			}else {
				Toast.makeText(SO_AccountActivity.this,"You Don't Have Permission To Create Outlet",Toast.LENGTH_LONG).show();
			}
			break;
		case 13:
			intent = new Intent(SO_AccountActivity.this, BonusPartyAffiliationActivity.class);
			intent.putExtra("Name","SO_AccountActivity");
			startActivity(intent);
			finish();  
			break;



		case 14:
			intent = new Intent(SO_AccountActivity.this, SO_CloseDayActivity.class);
			startActivity(intent);
			finish();  
			break;

		case 15:
			 DatabaseBackUp();
			break;


			case 16:
				intent = new Intent(SO_AccountActivity.this, ChangePasswordActivity.class);
				startActivity(intent);
				finish();
				break;
			
		case 17:
			String queryFirstRow="SELECT product_id,sum(quantity) FROM van_stocks GROUP By product_id HAVING sum(quantity) > 0";
			Log.e("queryFirstRow", queryFirstRow);
			Cursor c=db.rawQuery(queryFirstRow);
			Log.e("Count","...."+ c.getCount());
			if(c.getCount() > 0)
			{
				Toast.makeText(this, "Please restore product from van", Toast.LENGTH_LONG).show();
			} else{
				intent = new Intent(SO_AccountActivity.this, Difference_Between_Web_And_Stock.class);
				startActivity(intent);
				finish();
			}

             break;

			case 18:
				intent = new Intent(SO_AccountActivity.this, Attendance.class);
				startActivity(intent);
				finish();
				break;

			case 19:
				intent = new Intent(SO_AccountActivity.this, AboutActivity.class);
				startActivity(intent);
				finish();
			break;

			case 20:
				intent = new Intent(SO_AccountActivity.this, FAQ.class);
				startActivity(intent);
				finish();
				break;
			
			
			
		}
	}
	
	
	public void DatabaseBackUp()
	{
		AlertDialog.Builder alert = new AlertDialog.Builder(SO_AccountActivity.this); 
		final EditText edittext = new EditText(SO_AccountActivity.this);
		
		edittext.setText(getPreference("SO"));
	
		alert.setTitle("Enter Your Password");

		alert.setView(edittext);

		alert.setPositiveButton("Ok", new DialogInterface.OnClickListener() {
		    public void onClick(DialogInterface dialog, int whichButton) {
		        //What ever you want to do with the value
		        Editable YouEditTextValue = edittext.getText();
		        //OR
		        String result = edittext.getText().toString();
		       
		        String so=getPreference("SO");
		        if(result.equals(so+"55555")){
		        	 DatabaseBackManager.setBackUp(SO_AccountActivity.this);
		        }else{
		        	Toast.makeText(getApplicationContext(), "Your Password is Wrong", Toast.LENGTH_SHORT).show();
		        }
		    }
		});

		alert.setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
		    public void onClick(DialogInterface dialog, int whichButton) {
		        // what ever you want to do with No option.
		    }
		});

		alert.show();

	}
	
	public void UpdatePrice()
	{
		AlertDialog.Builder alert = new AlertDialog.Builder(SO_AccountActivity.this); 
		final EditText edittext = new EditText(SO_AccountActivity.this);
	
		alert.setTitle("Enter Your Password");

		alert.setView(edittext);

		alert.setPositiveButton("Ok", new DialogInterface.OnClickListener() {
		    public void onClick(DialogInterface dialog, int whichButton) {
		        //What ever you want to do with the value
		        Editable YouEditTextValue = edittext.getText();
		        //OR
		        String result = edittext.getText().toString();
		       
		        String so=getPreference("SO");
		        if(result.equals("smc"+so)){
		        	PullUpdatePrice pu=new PullUpdatePrice(getApplicationContext(), SO_AccountActivity.this);
		        	pu.CallServices();
		        }else{
		        	Toast.makeText(getApplicationContext(), "Your Password is Wrong", Toast.LENGTH_SHORT).show();
		        }
		    }
		});

		alert.setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
		    public void onClick(DialogInterface dialog, int whichButton) {
		        // what ever you want to do with No option.
		    }
		});

		alert.show();
	}
	


	@Override
	public boolean onKeyDown(int keyCode, KeyEvent event) {
		// TODO Auto-generated method stub
		if(keyCode==KeyEvent.KEYCODE_BACK)
		{
			Intent idd = new Intent(SO_AccountActivity.this, MainActivity.class);
			startActivity(idd);
			finish();
			return true;
		}
		return super.onKeyDown(keyCode, event);

	}
}
