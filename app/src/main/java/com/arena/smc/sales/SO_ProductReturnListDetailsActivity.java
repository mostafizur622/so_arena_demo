package com.arena.smc.sales;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;

import com.arena.smc.adaper.AdapterForProductReturnDetails;
import com.arena.smc.adaper.AdapterForProductReturnListDetails;
import com.arena.smc.adaper.AdpaterForProductReturn;
import com.arena.smc.adaper.CustomOutletAdapter_ForProductReturn;
import com.arena.smc.adaper.ProductNameForAddVehicleAdaper;
import com.arena.smc.util.ParentActivity;
import com.arena.smc.util.TempData;



import android.app.Activity;
import android.app.DatePickerDialog;
import android.app.DatePickerDialog.OnDateSetListener;
import android.content.DialogInterface;
import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.View.OnClickListener;
import android.widget.AdapterView;
import android.widget.AdapterView.OnItemClickListener;
import android.widget.AdapterView.OnItemSelectedListener;
import android.widget.ArrayAdapter;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.LinearLayout.LayoutParams;
import android.widget.Toast;

public class SO_ProductReturnListDetailsActivity extends ParentActivity implements OnClickListener,OnItemClickListener{

	private Button btnBack, btnHome;
	TextView HeaderTitleTv, CodeNoTv;

	Button buttonAdd, SaveBtn;
	ArrayList<HashMap<String, String>> ItemListFromDB = new ArrayList<HashMap<String, String>>();

	

	

	DatabaseHandler db;
	AdapterForProductReturnListDetails adapter;
	
	TextView txtChallanNo,txtChallanDate;
	Button btnDelete;

	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		requestWindowFeature(Window.FEATURE_NO_TITLE);
		setContentView(R.layout.product_return_list_details);

		TextView txtUser=(TextView)findViewById(R.id.txtUser);
		txtUser.setText(getPreference("UserName"));
		
		db=new DatabaseHandler(this);
		
		HeaderTitleTv = (TextView)findViewById(R.id.txtTitleName);
		CodeNoTv = (TextView)findViewById(R.id.txtSOCode);
		HeaderTitleTv.setText("Product Return");
		CodeNoTv.setText(getPreference("SO"));

		initiateButtons(btnBack, R.id.btn_back);
		initiateButtons(btnHome, R.id.btn_home); 


		DisplayMetrics dm = new DisplayMetrics();
		getWindowManager().getDefaultDisplay().getMetrics(dm);
		int width=dm.widthPixels/20;


		String date="";
		String query="SELECT p.product_id, p.product_name, pr.challan_date, pr.batch_no, pr.expire_date, pr.quantity, u.unit_name, pr.isPushed FROM product_returns pr LEFT JOIN products p ON(pr.product_id=p.product_id) LEFT JOIN unit u ON(pr.unit=u.unit_id) WHERE pr.challan_no='"+TempData.ReturnListChallanNO+"' and pr.quantity != '0.0' ORDER BY  p.product_id";
		Log.e("QueryForReturnDetails",query);
		Cursor c=db.rawQuery(query);
		if(c!=null)
		{
			if(c.moveToFirst())
			{
				do{
					HashMap<String,String> map=new HashMap<String,String>();
					map.put("product_id", c.getString(0));
					map.put("product_name",getProductNameWithPrice(c.getString(1), c.getString(0)));
					map.put("challan_no", TempData.ReturnListChallanNO);
					map.put("challan_date", c.getString(2));
					map.put("batch_no", c.getString(3));
					map.put("expire_date", c.getString(4));
					map.put("quantity", c.getString(5));
					map.put("unit_name", c.getString(6));
					map.put("isPushed", c.getString(7));

					date=c.getString(2);
					ItemListFromDB.add(map);
				}while(c.moveToNext());
			}
		}
		
		
		TextView txtChallanDate=(TextView)findViewById(R.id.txtChallanDate);
		TextView txtChallanNo=(TextView)findViewById(R.id.txtChallanNo);
		txtChallanNo.setText("Challan No: "+TempData.ReturnListChallanNO);
		txtChallanDate.setText("Challan Date: "+date);
	
		
//		Log.e("PRODUCT RETRUN DEATILS",TempData.RerurnProductDetails.toString());

		adapter = new AdapterForProductReturnListDetails(this, ItemListFromDB);
		 ListView listView = (ListView) findViewById(R.id.list);
		 listView.setAdapter(adapter);
		 
		 
		 btnDelete=(Button)findViewById(R.id.btnDelete);
		 
			if(ItemListFromDB.get(0).get("isPushed").equals("1"))
			{
				btnDelete.setVisibility(View.INVISIBLE);
			}
		
		 
		 btnDelete.setOnClickListener(new OnClickListener() {
			
			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub
				
				AlertDialog();
			}
		});
	}

	private String getProductNameWithPrice(String product_name,String Product_id) {
		Cursor c = db.rawQuery("select price from product_combinations where product_id ="+Product_id+" order by min_quantity ASC limit 1");
		c.moveToFirst();
		if (c!=null && c.getCount()>0){
			product_name= product_name+"("+c.getString(0)+")";
		}

		return product_name;
	}



	public void AlertDialog()
	{
		  android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(this);  
	        builder.setMessage("You want to delete this product. Are you sure?")  
	            .setCancelable(false)  
	            .setPositiveButton("YES", new DialogInterface.OnClickListener() {  
	                public void onClick(DialogInterface dialog, int id) {  
	                finish(); 
	                DeleteProduct();
	                }

				
	            })  
	            .setNegativeButton("NO", new DialogInterface.OnClickListener() {  
	                public void onClick(DialogInterface dialog, int id) {  
	                //  Action for 'NO' Button  
	                dialog.cancel();  
	             }  
	            });  
	  
	        //Creating dialog box  
	        android.app.AlertDialog alert = builder.create();  
	        //Setting the title manually  
	        alert.setTitle("Delete Alert!");  
	        alert.show();  
	}


	public void DeleteProduct()
	{
		String deleteQuery="DELETE FROM product_returns WHERE challan_no='"+TempData.ReturnListChallanNO+"'";
		db.excQuery(deleteQuery);
		Toast.makeText(SO_ProductReturnListDetailsActivity.this, "Deleted successfully!", 1000).show();
		
		
		for(int i=0;i<ItemListFromDB.size();i++)
		{
			HashMap<String,String> mapContent=ItemListFromDB.get(i);
			 double qty=Double.parseDouble( mapContent.get("quantity"));
			 String batch=mapContent.get("batch_no");
			 String expire_date=mapContent.get("expire_date");
			 String product_id=mapContent.get("product_id");

			 String UpdateQuery="UPDATE so_stocks SET quantity=quantity+"+qty+" WHERE product_id="+product_id+" AND batch_no='"+batch+"' AND expire_date='"+expire_date+"' AND _id=(SELECT MAX(_id) FROM so_stocks WHERE product_id="+product_id+" AND batch_no='"+batch+"' AND expire_date='"+expire_date+"')";
             db.excQuery(UpdateQuery);


		}
		

		startActivity(new Intent(SO_ProductReturnListDetailsActivity.this,SO_ProductReturnList.class));
		finish();

	}


	@Override
	public boolean onKeyDown(int keyCode, KeyEvent event) {
		// TODO Auto-generated method stub
		if(keyCode==KeyEvent.KEYCODE_BACK)
		{
			Intent idd = new Intent(SO_ProductReturnListDetailsActivity.this, SO_ProductReturnList.class);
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

	@Override
	public void onClick(View v) {
		// TODO Auto-generated method stub

		if(v.getId()==R.id.btn_back)
		{

			Intent idd = new Intent(SO_ProductReturnListDetailsActivity.this, SO_ProductReturnList.class);
			startActivity(idd);
			finish();
		}

		else if(v.getId()==R.id.btn_home){ 
			Intent intent = new Intent(SO_ProductReturnListDetailsActivity.this, MainActivity.class);
			startActivity(intent);
			finish();  
		}

	}


	@Override
	public void onItemClick(AdapterView<?> arg0, View arg1, int arg2, long arg3) {
		// TODO Auto-generated method stub

	}


}
