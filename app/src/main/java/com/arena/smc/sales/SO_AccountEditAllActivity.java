package com.arena.smc.sales;

import android.app.Application;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.Window;
import android.widget.AdapterView;
import android.widget.AdapterView.OnItemClickListener;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.LinearLayout.LayoutParams;
import android.widget.ListView;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;

import com.arena.kotlin.BonusCampaignActivity;
import com.arena.kotlin.CurrentOfferProductActivity;
import com.arena.kotlin.DataViewModel;
import com.arena.kotlin.DataViewModelFactory;
import com.arena.smc.util.ParentActivity;
import com.arena.smc.util.TempData;
import com.google.gson.JsonObject;

import java.util.ArrayList;
import java.util.List;

import static com.arena.print.URL.context;

public class SO_AccountEditAllActivity extends ParentActivity implements  OnClickListener, OnItemClickListener{

	public static final String[] titles = new String[] {"Collection","Deposit","Market","Outlet","Doctor","Gift","Memo Web To App","Price List","Price Update","Bonus Campaign","Current Offer Product","Pending Outlets"};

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
			R.drawable.ic_launcher
	};

	private ListView listView;
	private List<RowItem> rowItems;

	private Button btnBack, btnHome;
	TextView HeaderTitleTv, CodeNoTv;

	String Distributor_Id="",RSO_Id="",RSO_Code="";
	public static final String MyPREFERENCES = "MyPrefs" ;
	SharedPreferences sharedpreferences;

	DataViewModel dataViewModel;
	String json_all_data, json;
	Application application;
	DatabaseHandler db;
	String MAC_Number;

	public SO_AccountEditAllActivity() {
		dataViewModel = null;
	}

	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		requestWindowFeature(Window.FEATURE_NO_TITLE);
		setContentView(R.layout.outlet_account_details);
		TextView txtUser=(TextView)findViewById(R.id.txtUser);
		txtUser.setText(getPreference("UserName"));

		db = new DatabaseHandler(context);
		MAC_Number = getPreference("mac_number");
		TempData.MAC=getPreference("mac");
		TempData.so_id=getPreference("SO");

		TempData.getSoId=getPreference("UserName");

		dataViewModel  = new ViewModelProvider(this, new DataViewModelFactory(this.getApplication())).get(DataViewModel.class);
		// Create the observer which updates the UI.
		final Observer<String> statusObserver = new Observer<String>() {
			@Override
			public void onChanged(@Nullable final String status) {

				Log.e("SuccessMessage", status);

			}
		};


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
		HeaderTitleTv.setText("Edit Menu");
		CodeNoTv.setText(getPreference("SO"));

		initiateButtons(btnBack, R.id.btn_back);
		initiateButtons(btnHome, R.id.btn_home);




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

			Intent idd = new Intent(SO_AccountEditAllActivity.this, MainActivity.class);
			startActivity(idd);
			finish();
		}

		else if(v.getId()==R.id.btn_home){
			Intent intent = new Intent(SO_AccountEditAllActivity.this, MainActivity.class);
			startActivity(intent);
			finish();
		}

	}



	@Override
	public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
		// TODO Auto-generated method stub
		Intent intent;

		switch (position) {
			case 0:

				savePreference("FromDateCollected", "NO PREFERENCE");
				savePreference("ToDateCollected", "NO PREFERENCE");
				intent = new Intent(SO_AccountEditAllActivity.this, EditCollectedListActivity.class);
				startActivity(intent);
				finish();
				break;

			case 1:
				intent = new Intent(SO_AccountEditAllActivity.this, EditDepositListActivity_New.class);
				startActivity(intent);
				finish();
				break;


			case 2:
				intent = new Intent(SO_AccountEditAllActivity.this, MarketListActivity.class);
				startActivity(intent);
				finish();
				break;
			case 3:

				savePreference("MarketID_Edit", "NO PREFERENCE");
				savePreference("ThanaID_Edit", "NO PREFERENCE");
				intent = new Intent(SO_AccountEditAllActivity.this, OutletListActivity.class);
				startActivity(intent);
				finish();
				break;

			case 4:
				savePreference("ThanaID_Doctor_Edit", "NO PREFERENCE");
				savePreference("MarketID_Doctor_Edit", "NO PREFERENCE");
				intent = new Intent(SO_AccountEditAllActivity.this, Docor_Regi_Edit_List.class);
				startActivity(intent);
				finish();
				break;

			case 5:
				intent = new Intent(SO_AccountEditAllActivity.this, GiftIssueEditListActivity.class);
				startActivity(intent);
				finish();
				break;

		  /*case 6:
			intent = new Intent(SO_AccountEditAllActivity.this, DraftMemosListActivity.class);
			startActivity(intent);
			finish();
			break;*/

			case 6:
				intent = new Intent(SO_AccountEditAllActivity.this, TempMemo.class);
				startActivity(intent);
				finish();
				break;


			case 7:
				intent = new Intent(SO_AccountEditAllActivity.this, ProductPriceShowingActivity.class);
				startActivity(intent);
				finish();
				break;

			case 8:
				db.excQuery("delete from product_price_other_for_slabs_v2");
				db.excQuery("delete from special_group");
				db.excQuery("delete from special_group_details");
				db.excQuery("delete from product_combination_list");
				db.excQuery("delete from Product_combination_list_details_v2");
				db.excQuery("delete from product_combinations");

				JsonObject jsonObject = null;

				jsonObject = new JsonObject();
				jsonObject.addProperty("territory_id", db.SingleTerritoryId("1")); //33
				jsonObject.addProperty("last_update_date", "2016-11-01");
				jsonObject.addProperty("all", "1");
				jsonObject.addProperty("mac", MAC_Number); //3bb9d8f6-5602-4542-8635-5e1860a93844
				jsonObject.addProperty("so_id", getPreference("SO"));// 123

				Log.e("jsonObj__", jsonObject.toString());

				dataViewModel.getProductCombinationV2Data(jsonObject);

				dataViewModel.getProductCombinationListData(jsonObject);

				dataViewModel.getSpecialGroupData(jsonObject);

				PullUpdatePrice pu=new PullUpdatePrice(getApplicationContext(), SO_AccountEditAllActivity.this);

				pu.CallServices();

				break;

			case 9:
				intent = new Intent(SO_AccountEditAllActivity.this, BonusCampaignActivity.class);
				intent.putExtra("so_id", getPreference("UserName"));
				intent.putExtra("so_id", getPreference("SO"));
				intent.putExtra("mac", getPreference("mac_number"));

				startActivity(intent);
				finish();
				break;

			case 10:
				intent = new Intent(SO_AccountEditAllActivity.this, CurrentOfferProductActivity.class);
				intent.putExtra("so_id", getPreference("UserName"));
				intent.putExtra("so_id", getPreference("SO"));
				intent.putExtra("mac", getPreference("mac_number"));
				startActivity(intent);
				finish();
				break;
			case 11:
				intent = new Intent(SO_AccountEditAllActivity.this, PendingOutlet.class);

				startActivity(intent);
				finish();
				break;
		}
	}


	@Override
	public boolean onKeyDown(int keyCode, KeyEvent event) {
		// TODO Auto-generated method stub
		if(keyCode==KeyEvent.KEYCODE_BACK)
		{
			Intent idd = new Intent(SO_AccountEditAllActivity.this, MainActivity.class);
			startActivity(idd);
			finish();
			return true;
		}
		return super.onKeyDown(keyCode, event);

	}
}
