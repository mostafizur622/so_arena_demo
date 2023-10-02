package com.arena.smc.sales;

import android.annotation.TargetApi;
import android.app.DatePickerDialog;
import android.app.DatePickerDialog.OnDateSetListener;
import android.content.Intent;
import android.database.Cursor;
import android.os.Build;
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
import android.widget.TextView;

import com.arena.print.PrintReportDailySalesReportActivity;
import com.arena.smc.adaper.AdapterForDailySalesReport;
import com.arena.smc.util.ParentActivity;
import com.arena.smc.util.TempData;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

public class ReportDailySalesReport extends ParentActivity implements OnClickListener {

	private Button btnBack, btnHome;
	TextView HeaderTitleTv, CodeNoTv;

	Button FromDateEd, ToDateEd;
	private DatePickerDialog fromDatePickerDialog;
	private DatePickerDialog toDatePickerDialog;

	private SimpleDateFormat dateFormatter;
	ArrayList<HashMap<String, String>> ItemListFromDB = new ArrayList<HashMap<String, String>>();

	ListView listView;

	static final int DATE_PICKER_ID1 = 1111;
	static final int DATE_PICKER_ID2 = 2222;

	private int year1;
	private int month1;
	private int day1;
	private int year2;
	private int month2;
	private int day2;
	AdapterForDailySalesReport adapter;
	ArrayList<HashMap<String, String>> Data;
	TextView txtTotal;
	DatabaseHandler db;
	double totalSaleValue = 0.0;

	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		requestWindowFeature(Window.FEATURE_NO_TITLE);
		setContentView(R.layout.daily_sales_report);

		db = new DatabaseHandler(this);

		TextView txtUser = (TextView) findViewById(R.id.txtUser);
		txtUser.setText(getPreference("UserName"));
		txtTotal = (TextView) findViewById(R.id.txtTotal);


		HeaderTitleTv = (TextView) findViewById(R.id.txtTitleName);
		CodeNoTv = (TextView) findViewById(R.id.txtSOCode);
		HeaderTitleTv.setText("Product Wise Sales Report");
		CodeNoTv.setText(getPreference("FiscalYearID"));

		initiateButtons(btnBack, R.id.btn_back);
		initiateButtons(btnHome, R.id.btn_home);

		DisplayMetrics dm = new DisplayMetrics();
		getWindowManager().getDefaultDisplay().getMetrics(dm);
		int width = dm.widthPixels / 23;


		FromDateEd = (Button) findViewById(R.id.FromDateEd);
		ToDateEd = (Button) findViewById(R.id.ToDateEd);
       //btnSearch=(Button)findViewById(R.id.btnSearch);
		listView = (ListView) findViewById(R.id.list);

		LinearLayout PrintLinearLayout = (LinearLayout) findViewById(R.id.PrintLinearLayout);
		PrintLinearLayout.setVisibility(View.VISIBLE);

		Button btnPrint = (Button) findViewById(R.id.btnPrint);

		Date today = new Date();

		Calendar calendar = Calendar.getInstance();
		calendar.setTime(today);

		calendar.add(Calendar.MONTH, 1);
		calendar.set(Calendar.DAY_OF_MONTH, 1);
		calendar.add(Calendar.DATE, -1);

		Date lastDayOfMonth = calendar.getTime();

		DateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
		System.out.println("Today            : " + sdf.format(today));
		System.out.println("Last Day of Month: " + sdf.format(lastDayOfMonth));

		String[] parts = sdf.format(lastDayOfMonth).split("-", 3);
		String Year = parts[1];  // 004
		String Month = parts[2];  // 004

		FromDateEd.setText(getCurrentDate());
		ToDateEd.setText(getCurrentDate());

		dateFormatter = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
		setDateTimeField();
		DataView();

		btnPrint.setOnClickListener(new OnClickListener() {

			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub
				String CurrentDate = DateFormatedConverter(getCurrentDate());
				Log.e("CurrentDate--------", CurrentDate);
				Intent idn = new Intent(ReportDailySalesReport.this, PrintReportDailySalesReportActivity.class);
				idn.putExtra("totalSaleValue", TempData.TotalSaleValue);
				idn.putExtra("Date", CurrentDate);
				startActivity(idn);
				finish();

			}
		});

	}


	private void DataView() {


		ItemListFromDB.clear();

		Double discount = 0.0;
		Double dis = 0.0;

		//Cursor c =myDB.rawQuery("SELECT SUM(sales_qty) as sales_qty,SUM(price) as price,product_id FROM memo_details where memo_date>="+"'"+FromDateEd.getText().toString()+"'"+" and memo_date <="+"'"+ToDateEd.getText().toString()+"' AND price!='' GROUP BY product_id", null);
//		Cursor c =db.rawQuery("SELECT quantity, price, product_id FROM memo_details where memo_date>="+"'"+FromDateEd.getText().toString()+"'"+" and memo_date <="+"'"+ToDateEd.getText().toString()+"' AND price!='' and product_type='0'");
		Cursor c = db.rawQuery("SELECT quantity, price, product_id, product_type,memo_no,discount_amount FROM memo_details where memo_date>=" + "'" + FromDateEd.getText().toString() + "'" + " and memo_date <=" + "'" + ToDateEd.getText().toString() + "' and product_type=='0'");

		Log.e("QRY", "QRY " + "SELECT quantity, price, product_id, product_type,memo_no FROM memo_details where memo_date>=" + "'" + FromDateEd.getText().toString() + "'" + " and memo_date <=" + "'" + ToDateEd.getText().toString() + "' and product_type=='0'");

		Log.e("COUNT:", "" + c.getCount());
		if (c != null) {
			if (c.moveToFirst()) {
				do {

					Log.e("ProductID", "" + c.getString(2));
					Log.e("Price", "............." + c.getDouble(1));
					Log.e("Quantity", "" + c.getString(0));
					Log.e("product_type", "" + c.getString(3));
					Log.e("memo_no", "" + c.getString(4));
					Log.e("discount_amount", "" + c.getString(5));

					String product_name = "";
					String query1 = "SELECT product_name from products WHERE product_id='" + c.getString(2) + "'";
					Cursor c1 = db.rawQuery(query1);
					if (c1 != null && c1.getCount() >= 1) {
						if (c1.moveToFirst()) {
							do {
								product_name = c1.getString(0);

							} while (c1.moveToNext());
						}
					}

					c1.close();

					int MEMO_Count = 0;
					String MEMO_query = "SELECT memo_no from memo_details WHERE product_id='" + c.getString(2) + "' and product_type=='0' and memo_date>=" + "'" + FromDateEd.getText().toString() + "'" + " and memo_date <=" + "'" + ToDateEd.getText().toString() + "'";
					Cursor c5 = db.rawQuery(MEMO_query);
					MEMO_Count = c5.getCount();
					c5.close();

					HashMap<String, String> map = new HashMap<String, String>();
					Log.e("index"+c.getString(2),getIndex(product_name)+"");
					if (getIndex(product_name) >= 0) {

						double LIST_QUANTITY = Double.parseDouble(ItemListFromDB.get(getIndex(product_name)).get("qty"));
						double LIST_Bonus_QTY = Double.parseDouble(ItemListFromDB.get(getIndex(product_name)).get("Bonus_QTY"));
						double LIST_SALE_VALUE = 0.0;

						if (!ItemListFromDB.get(getIndex(product_name)).get("sale_value").equals("")) {
							LIST_SALE_VALUE = Double.parseDouble(ItemListFromDB.get(getIndex(product_name)).get("sale_value"));
							Log.e("list_sales_value", String.valueOf(LIST_SALE_VALUE));
						}

						if (c.getString(3).equalsIgnoreCase("1")) {
							double qty1 = Double.parseDouble(c.getString(0));

							double QUANTITY = LIST_Bonus_QTY + qty1;

							ItemListFromDB.get(getIndex(product_name)).put("qty", "0");
							ItemListFromDB.get(getIndex(product_name)).put("sale_value", "0");
							ItemListFromDB.get(getIndex(product_name)).put("Bonus_QTY", roundTwoDecimals(QUANTITY));

							ItemListFromDB.get(getIndex(product_name)).put("memo_no", "" + MEMO_Count);
							ItemListFromDB.get(getIndex(product_name)).put("product_id", "" + c.getString(2));
							//ItemListFromDB.get(getIndex(product_name)).put("discount_amount", ""+dis);
						} else {
							double price1 = c.getDouble(1);

							if (c.getString(5) != null) {

								price1 = price1 - c.getDouble(5);
							}

							double qty1 = Double.parseDouble(c.getString(0));

							if (c.getString(5) == null) {
								dis = 0.0;
							} else {
								discount = Double.valueOf(c.getString(5));
								dis = discount * qty1;
							}
							totalSaleValue = totalSaleValue + (price1 * qty1);
							Log.e("totalSaleValue", String.valueOf(totalSaleValue));

							double QUANTITY = LIST_QUANTITY + qty1;
							double SAle_Value = (LIST_SALE_VALUE + (price1 * qty1));
							Log.e("SAle_Value", String.valueOf(SAle_Value));

							ItemListFromDB.get(getIndex(product_name)).put("qty", roundTwoDecimals(QUANTITY));
							ItemListFromDB.get(getIndex(product_name)).put("sale_value", roundTwoDecimals(SAle_Value));
							ItemListFromDB.get(getIndex(product_name)).put("Bonus_QTY", "0");

							ItemListFromDB.get(getIndex(product_name)).put("memo_no", "" + MEMO_Count);
							ItemListFromDB.get(getIndex(product_name)).put("product_id", "" + c.getString(2));
							//ItemListFromDB.get(getIndex(product_name)).put("discount_amount", ""+dis);

						}

					} else {
						String Bonus_QTY = "0";
						if (c.getString(3).equalsIgnoreCase("1")) {
							Bonus_QTY = c.getString(0);

							map.put("product_id", c.getString(2));
							map.put("product_name", product_name);
							map.put("memo_no", "" + MEMO_Count);
							map.put("qty", "0");
							map.put("Bonus_QTY", Bonus_QTY);
							//map.put("discount_amount", String.valueOf(dis));
							if (!c.getString(1).equalsIgnoreCase("")) {
								double price1 = c.getDouble(1);
								double qty1 = Double.parseDouble(c.getString(0));

								if (c.getString(5) == null) {
									dis = 0.0;
								} else {
									discount = Double.valueOf(c.getString(5));
									dis = discount * qty1;
								}
								totalSaleValue = totalSaleValue + (price1 * qty1);

								if (!c.getString(1).equalsIgnoreCase("") && c.getString(1) != null)
									map.put("sale_value", roundTwoDecimals((price1 * qty1)-dis));
							} else {
								map.put("sale_value", "0");
							}
							ItemListFromDB.add(map);
						} else {

							map.put("product_id", c.getString(2));
							map.put("product_name", product_name);
							map.put("memo_no", "" + MEMO_Count);
							map.put("qty", c.getString(0));
							map.put("Bonus_QTY", Bonus_QTY);
							//map.put("discount_amount", String.valueOf(dis));

							if (!c.getString(1).equalsIgnoreCase("")) {
								double price1 = c.getDouble(1);
								double qty1 = Double.parseDouble(c.getString(0));

								if (c.getString(5) == null) {
									dis = 0.0;
								} else {
									discount = Double.valueOf(c.getString(5));
									dis = discount * qty1;
								}

								totalSaleValue = totalSaleValue + (price1 * qty1);

								if (!c.getString(1).equalsIgnoreCase("") && c.getString(1) != null)
									map.put("sale_value", roundTwoDecimals((price1 * qty1)-dis));
							} else {
								map.put("sale_value", "0");
							}
							ItemListFromDB.add(map);
						}

					}


				} while (c.moveToNext());
				c.close();
				db.close();
			}
		}
		TempData.ReportDailySalesReportPrint = reOrderDailyReport(ItemListFromDB);
		Log.e(" ", "ReportDailySalesReportPrint: " + TempData.ReportDailySalesReportPrint.toString());
		Log.e(" ", "ItemListFromDB: " + ItemListFromDB.toString());
		txtTotal.setText("");
		adapter = new AdapterForDailySalesReport(ReportDailySalesReport.this, reOrderDailyReport(ItemListFromDB));
		listView.setAdapter(adapter);

	}


	int getIndex(String value) {
		int pos = -1;
		for (int i = 0; i < ItemListFromDB.size(); i++) {
			HashMap<String, String> map = ItemListFromDB.get(i);
			if (map.get("product_name").equalsIgnoreCase(value))
				pos = i;
		}

		return pos;
	}


	@Override
	public boolean onKeyDown(int keyCode, KeyEvent event) {
		// TODO Auto-generated method stub
		if (keyCode == KeyEvent.KEYCODE_BACK) {
			Intent idd = new Intent(ReportDailySalesReport.this, ReportList.class);
			startActivity(idd);
			finish();
			return true;
		}
		return super.onKeyDown(keyCode, event);

	}

	public void initiateButtons(Button btn, int id) {
		btn = (Button) findViewById(id);
		btn.setOnClickListener((OnClickListener) this);
	}

	@Override
	public void onClick(View v) {
		// TODO Auto-generated method stub

		if (v.getId() == R.id.btn_back) {

			Intent idd = new Intent(ReportDailySalesReport.this, ReportList.class);
			startActivity(idd);
			finish();
		} else if (v.getId() == R.id.btn_home) {
			Intent intent = new Intent(ReportDailySalesReport.this, MainActivity.class);
			startActivity(intent);
			finish();
		}

		if (v == FromDateEd) {
			fromDatePickerDialog.show();
			// MSC_Products();
		} else if (v == ToDateEd) {
			toDatePickerDialog.show();

		}

	}

	@TargetApi(Build.VERSION_CODES.HONEYCOMB)
	private void setDateTimeField() {
		FromDateEd.setOnClickListener(this);
		ToDateEd.setOnClickListener(this);

		Calendar newCalendar = Calendar.getInstance();
		fromDatePickerDialog = new DatePickerDialog(this, new OnDateSetListener() {

			public void onDateSet(DatePicker view, int year, int monthOfYear, int dayOfMonth) {
				Calendar newDate = Calendar.getInstance();
				newDate.set(year, monthOfYear, dayOfMonth);
				FromDateEd.setText(dateFormatter.format(newDate.getTime()));
				DataView();
			}

		}, newCalendar.get(Calendar.YEAR), newCalendar.get(Calendar.MONTH), newCalendar.get(Calendar.DAY_OF_MONTH));

		long currentmili = System.currentTimeMillis();
		Long fourtyDAYS = TimeUnit.DAYS.toMillis(40);
		Long value = currentmili - TimeUnit.DAYS.toMillis(40);

		Log.e("value", value + " fourty days" + fourtyDAYS + "cmils :" + currentmili);
		fromDatePickerDialog.getDatePicker().setMinDate(value);

		toDatePickerDialog = new DatePickerDialog(this, new OnDateSetListener() {

			public void onDateSet(DatePicker view, int year, int monthOfYear, int dayOfMonth) {
				Calendar newDate = Calendar.getInstance();
				newDate.set(year, monthOfYear, dayOfMonth);
				ToDateEd.setText(dateFormatter.format(newDate.getTime()));
				DataView();

			}

		}, newCalendar.get(Calendar.YEAR), newCalendar.get(Calendar.MONTH), newCalendar.get(Calendar.DAY_OF_MONTH));

	       /* Intent idn = new Intent(SO_TargetActivity.this, SO_TargetActivity.class);
			 startActivity(idn);
			 finish();*/
	}

}
