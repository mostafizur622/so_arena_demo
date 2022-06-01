package com.arena.smc.sales;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;

import org.json.JSONArray;
import org.json.JSONObject;

import com.arena.smc.adaper.AdapterForClaimListDetails;
import com.arena.smc.adaper.AdapterForClaimListEditDetails;
import com.arena.smc.adaper.AdapterForProductReceive;
import com.arena.smc.adaper.AdapterForVanStatus;
import com.arena.smc.util.GetJson;
import com.arena.smc.util.ParentActivity;
import com.arena.smc.util.URL;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.DatePickerDialog;
import android.app.Dialog;
import android.app.ProgressDialog;
import android.app.DatePickerDialog.OnDateSetListener;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.ParseException;
import android.os.AsyncTask;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.Window;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.RelativeLayout;
import android.widget.SimpleCursorAdapter;
import android.widget.TextView;
import android.widget.LinearLayout.LayoutParams;
import android.widget.Toast;

@SuppressLint("NewApi")
public class SO_ClaimListEditDetailsActivity extends ParentActivity implements OnClickListener{
	
	TextView chalan_no_Tv;
	private Button btnBack, btnHome;
	TextView HeaderTitleTv, CodeNoTv,ClaimDateTxt,StatusTxt, ClaimIDTxt;
	
	ListView listViewMiniStore;
	SimpleCursorAdapter adapter;
	String  claim_type="",product_id="",challan_no="",quantity="", claim_date="", status="",claim_id="";
	String _product_id="", _product_name="",_quantity_for_received="",_quantity_for_mini="";
//	Button EditBtn;
	

	
	
	 private DatePickerDialog DatePickerDialog;
	 private SimpleDateFormat dateFormatter;
	 String isProccesed="";
	    
	 String response="";
	 
	 static final int DATE_PICKER_ID1 = 1111; 
	 static final int DATE_PICKER_ID2 = 2222; 

	 private int year1;
	 private int month1;
	 private int day1;

	 AdapterForClaimListEditDetails adapter1;
	 DatabaseHandler db;
	 
	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		requestWindowFeature(Window.FEATURE_NO_TITLE);
		setContentView(R.layout.so_claim_list_edit_details);
		
		db=new DatabaseHandler(this);
		
		TextView txtUser=(TextView)findViewById(R.id.txtUser);
		txtUser.setText(getPreference("UserName"));

		/*Intent idn =new Intent(SO_ClaimListActivity.this, SO_ClaimListDetailsActivity.class);
		idn.putExtra("challan_no", _challan_no);
		idn.putExtra("claim_type", _claim_type);
		idn.putExtra("product_id", _product_id);
		idn.putExtra("quantity", _quantity);
		idn.putExtra("claim_date", DateFormatedConverter(_claim_date));
		idn.putExtra("status", _status);
		startActivity(idn);
		finish();*/
		
		
		Bundle b = getIntent().getExtras();
		challan_no = b.getString("challan_no");
		claim_id = b.getString("claim_id");
		claim_type = b.getString("claim_type");
		product_id = b.getString("product_id");
		quantity = b.getString("quantity");
		claim_date = b.getString("claim_date");
		status = b.getString("status");
	
		listViewMiniStore = (ListView)findViewById(R.id.listMiniStore);
		
		
//		 EditBtn = (Button)findViewById(R.id.edit_button);
		chalan_no_Tv = (TextView)findViewById(R.id.ChalanNoTxt);
		ClaimDateTxt = (TextView)findViewById(R.id.ChalanDateTxt);
		StatusTxt = (TextView)findViewById(R.id.StatusTxt);
		ClaimIDTxt = (TextView)findViewById(R.id.ClaimIDTxt);
		chalan_no_Tv.setText(challan_no);
		StatusTxt.setText(status);
		ClaimDateTxt.setText("Chal.Dat.:"+claim_date);
		ClaimIDTxt.setText("Claim Id:"+claim_id);
			
		HeaderTitleTv = (TextView)findViewById(R.id.txtTitleName);
		CodeNoTv = (TextView)findViewById(R.id.txtSOCode);
		HeaderTitleTv.setText("Claim Details");
		CodeNoTv.setText(getPreference("SO"));
		
		initiateButtons(btnBack, R.id.btn_back);
		initiateButtons(btnHome, R.id.btn_home); 

		DisplayMetrics dm = new DisplayMetrics();
		getWindowManager().getDefaultDisplay().getMetrics(dm);
		int width=dm.widthPixels/22;
		
		
		LinearLayout layout = (LinearLayout)findViewById(R.id.layoutBg);
		LayoutParams params = new LayoutParams(LayoutParams.MATCH_PARENT,LayoutParams.MATCH_PARENT);            
		params.setMargins(width, 0, width, 0); 
		layout.setLayoutParams(params);
		
		

		
		
				
//		Cursor c =LoginActivity.myDB.rawQuery("SELECT ,product_name,quantity,unit,batch_no FROM product_received_view_table where chalan_id="+"'"+chalan_id+"'"+"and so_id="+"'"+getPreference("SO")+"'", null);
        
		Cursor c1=db.rawQuery("SELECT claims.product_id, claims.quantity, products.product_name, claim_type.claim_name FROM claims LEFT JOIN products ON (claims.product_id = products.product_id) " +
				"LEFT JOIN claim_type ON (claims.claim_type = claim_type.claim_id) where claims.claim_id = '"+claim_id+"'");
		ArrayList<HashMap<String,String>> productList=new ArrayList<HashMap<String,String>>();
	    if(c1!=null)
	    {
	    	if(c1.moveToFirst())
	    	{
	    		do{
	    			
	    			HashMap<String,String> map=new HashMap<String,String>();
	    			map.put("product_id", c1.getString(0));
	    			map.put("product_quantity", c1.getString(1));
	    			map.put("product_name", c1.getString(2));
    			   	map.put("claim_type", c1.getString(3));
    			   	map.put("claim_id", "");
    			 
 			
	    			
	    			Log.e("product_id", c1.getString(0));
	    			Log.e("product_quantity", c1.getString(1));
	    			Log.e("product_name", c1.getString(2));
	    			Log.e("claim_type", c1.getString(3));
	    			
	    		
		
	    			productList.add(map);
  		}while(c1.moveToNext());
	    	}
	    }
		
	    adapter1=new AdapterForClaimListEditDetails(SO_ClaimListEditDetailsActivity.this, productList);
		listViewMiniStore.setAdapter(adapter1);
	
	
	}
	



	   public final boolean isInternetOn() {
	    	ConnectivityManager connec =  (ConnectivityManager)getSystemService(Context.CONNECTIVITY_SERVICE); 
	    	if ( connec.getNetworkInfo(0).getState() == NetworkInfo.State.CONNECTED ||
	    	connec.getNetworkInfo(0).getState() == NetworkInfo.State.CONNECTING ||
	    	connec.getNetworkInfo(1).getState() == NetworkInfo.State.CONNECTING ||
	    	connec.getNetworkInfo(1).getState() == NetworkInfo.State.CONNECTED ) {
	    	 
	    	return true;
	    	} else if ( connec.getNetworkInfo(0).getState() == NetworkInfo.State.DISCONNECTED ||  connec.getNetworkInfo(1).getState() == NetworkInfo.State.DISCONNECTED  ) {
	    	 
	    	return false;
	    	}
	    	return false; 
	    }

	
	@Override
	public boolean onKeyDown(int keyCode, KeyEvent event) {
		// TODO Auto-generated method stub
		if(keyCode==KeyEvent.KEYCODE_BACK)
		{
			Intent idd = new Intent(SO_ClaimListEditDetailsActivity.this, SO_ClaimListEditActivity.class);
			startActivity(idd);
			finish();
			return true;
		}
		return super.onKeyDown(keyCode, event);

	}
	
	
	public void initiateButtons(Button btn, int id)
	{ 
		btn = (Button) findViewById(id);
		btn.setOnClickListener((OnClickListener) this);  
	}

	@SuppressLint("NewApi")
	@Override
	public void onClick(View v) {
		// TODO Auto-generated method stub
		
		if(v.getId()==R.id.btn_back)
		{

			Intent idd = new Intent(SO_ClaimListEditDetailsActivity.this, SO_ClaimListEditActivity.class);
			startActivity(idd);
			finish();
		}

		else if(v.getId()==R.id.btn_home){ 
			Intent intent = new Intent(SO_ClaimListEditDetailsActivity.this, MainActivity.class);
			startActivity(intent);
			finish();  
		}
		
	}


	
	
}
