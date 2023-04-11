package com.arena.smc.sales;

import android.app.ProgressDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.database.Cursor;
import android.database.DatabaseUtils;
import android.os.AsyncTask;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.Window;
import android.widget.AdapterView;
import android.widget.AdapterView.OnItemSelectedListener;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.LinearLayout.LayoutParams;
import android.widget.ListView;
import android.widget.SimpleCursorAdapter;
import android.widget.Spinner;
import android.widget.TextView;

import com.arena.print.PrintOfVanStoctActivity;
import com.arena.smc.adaper.AdapterForVanStatus;
import com.arena.smc.util.ParentActivity;
import com.arena.smc.util.TempData;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;

public class SO_ViewVehicleStoctActivity extends ParentActivity implements OnClickListener {

    TextView DateTv;
    private Button btnBack, btnHome;
    TextView HeaderTitleTv, CodeNoTv;

    ListView listViewMiniStore;
    SimpleCursorAdapter adapter;
    String date = "";

    ArrayList<String> ProductID = new ArrayList<String>();
    ArrayList<String> ProductName = new ArrayList<String>();
    String _ProductID;

    Spinner ProductCategorySp, ProductNameSp;
    Button btnRestore;
    ProgressDialog pdailog;
    DatabaseHandler db;

    AdapterForVanStatus adapter1 = null;

    @SuppressWarnings("deprecation")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setContentView(R.layout.mini_store);

        TextView txtUser = (TextView) findViewById(R.id.txtUser);
        txtUser.setText(getPreference("UserName"));
        db = new DatabaseHandler(this);

        listViewMiniStore = (ListView) findViewById(R.id.listMiniStore);


        DateTv = (TextView) findViewById(R.id.DateTxt);


        HeaderTitleTv = (TextView) findViewById(R.id.txtTitleName);
        CodeNoTv = (TextView) findViewById(R.id.txtSOCode);
        HeaderTitleTv.setText("Vehicle Stock Status");
        CodeNoTv.setText(getPreference("SO"));

        initiateButtons(btnBack, R.id.btn_back);
        initiateButtons(btnHome, R.id.btn_home);


        DisplayMetrics dm = new DisplayMetrics();
        getWindowManager().getDefaultDisplay().getMetrics(dm);
        int width = dm.widthPixels / 20;


        LinearLayout layout = (LinearLayout) findViewById(R.id.layoutBg);
        LayoutParams params = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT);
        params.setMargins(width, 0, width, 0);
        layout.setLayoutParams(params);

        ProductCategorySp = (Spinner) findViewById(R.id.spProductCategory);
        ProductNameSp = (Spinner) findViewById(R.id.spProductName);

        LinearLayout ProductCategoryLinearLayout = (LinearLayout) findViewById(R.id.ProductCategoryLinearLayout);
        ProductCategoryLinearLayout.setVisibility(View.GONE);

        TextView ProductCategoryTv = (TextView) findViewById(R.id.ProductCategoryTv);
        ProductCategoryTv.setVisibility(View.GONE);
        ProductCategorySp.setVisibility(View.GONE);

        LinearLayout PrintLinearLayout = (LinearLayout) findViewById(R.id.PrintLinearLayout);
        PrintLinearLayout.setVisibility(View.VISIBLE);

        Button btnPrint = (Button) findViewById(R.id.btnPrint);


        DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        Date date = new Date();
        DateTv.setText(DateFormatedConverter(dateFormat.format(date)));


        ProductNameParse();

        ProductNameSp.setOnItemSelectedListener(new OnItemSelectedListener() {

            @Override
            public void onItemSelected(AdapterView<?> arg0, View arg1,
                                       int arg2, long arg3) {
                // TODO Auto-generated method stub

                _ProductID = ProductID.get(arg2);

                if (!_ProductID.equals("0")) {

                    String StockQuery = "SELECT SS.product_id,P.product_name,U.unit_name,SUM(SS.quantity) as stock_quantity FROM van_stocks SS LEFT JOIN products P ON(SS.product_id = P.product_id) LEFT JOIN unit U ON(SS.unit=U.unit_id) where SS.product_id = " + "'" + _ProductID + "'" + " Group By SS.product_id order by p.product_order ASC";

                    Cursor c1 = db.rawQuery(StockQuery);
                    Log.e("ROW Count..........", "" + c1.getCount());

                    ArrayList<HashMap<String, String>> productList = new ArrayList<HashMap<String, String>>();
                    if (c1 != null) {
                        if (c1.moveToFirst()) {
                            do {

                                HashMap<String, String> map = new HashMap<String, String>();
                                map.put("product_id", c1.getString(0));
                                map.put("product_name", c1.getString(1));
                                map.put("unit", c1.getString(2));
                                map.put("product_quantity", c1.getString(3));
                                map.put("taketn_quantity", c1.getString(3));

                                Log.e("product_id", c1.getString(0));
                                Log.e("product_name", c1.getString(1));
                                Log.e("product_unit", c1.getString(2));
                                Log.e("product_Quantity", c1.getString(3));

                                productList.add(map);
                            } while (c1.moveToNext());
                        }
                    }

                    adapter1 = new AdapterForVanStatus(getApplicationContext(), reOrder(productList));
                    listViewMiniStore.setAdapter(adapter1);


                } else {
                    ShowAllProduct();
                }


            }

            @Override
            public void onNothingSelected(AdapterView<?> arg0) {
                // TODO Auto-generated method stub

            }
        });


        btnRestore = (Button) findViewById(R.id.btnRestore);
        btnRestore.setVisibility(View.VISIBLE);
        btnRestore.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View v) {
                // TODO Auto-generated method stub
                AlertDialog();
            }
        });


        btnPrint.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View v) {
                // TODO Auto-generated method stub
                Log.e("TempData.VanStockPrint-", "" + TempData.VanStockPrint.toString());
                Intent idn = new Intent(SO_ViewVehicleStoctActivity.this, PrintOfVanStoctActivity.class);
                idn.putExtra("Date", DateFormatedConverter(getCurrentDate()));
                startActivity(idn);
                finish();

            }
        });

    }

    public void ShowAllProduct() {

        TempData.VanStockPrint.clear();

        String StockQuery = "SELECT SS.product_id,P.product_name,U.unit_name,SUM(SS.quantity) as stock_quantity , SS.batch_no, SS.expire_date FROM van_stocks SS LEFT JOIN products P ON(SS.product_id = P.product_id) LEFT JOIN unit U ON(SS.unit=U.unit_id) where SS.quantity!=0 Group By SS.product_id";

        Cursor c1 = db.rawQuery(StockQuery);

        Log.e("ROW Count..........", "" + c1.getCount());

        ArrayList<HashMap<String, String>> productList = new ArrayList<HashMap<String, String>>();

        Log.e("size224", c1.getCount() + "");
        if (c1 != null) {
            if (c1.moveToFirst()) {
                do {

                    HashMap<String, String> map = new HashMap<String, String>();
                    map.put("product_id", c1.getString(0));
                    map.put("product_name", c1.getString(1));
                    map.put("unit", c1.getString(2));
                    map.put("product_quantity", roundTwoDecimals(c1.getDouble(3)));
                    map.put("batch", c1.getString(4));
                    map.put("expire_date", c1.getString(5));
                    map.put("taketn_quantity", roundTwoDecimals(c1.getDouble(3)));

                    Log.e("product_id", "....." + c1.getString(0));
                    Log.e("product_name", "....." + c1.getString(1));
                    Log.e("product_unit", "....." + c1.getString(2));
                    Log.e("product_Quantity", "....." + roundTwoDecimals(c1.getDouble(3)));

                    productList.add(map);
//	    			TempData.VanStockPrint.add(map);
                } while (c1.moveToNext());
            }
        }

        TempData.VanStockPrint = reOrder(productList);
        adapter1 = new AdapterForVanStatus(getApplicationContext(), reOrder(productList));
        listViewMiniStore.setAdapter(adapter1);


    }


    public void AlertDialog() {
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(this);
        builder.setMessage("You want to restore  products from van to stock. Are you sure?")
                .setCancelable(false)
                .setPositiveButton("YES", new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int id) {
                        dialog.dismiss();
                        new asyncRestore().execute();
//	                RestoreVanToStock();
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
        alert.setTitle("Restore Alert!");
        alert.show();
    }


    public class asyncRestore extends AsyncTask<Void, Void, Void> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            pdailog = new ProgressDialog(SO_ViewVehicleStoctActivity.this);
            pdailog.setMessage("Please Wait....");
            pdailog.setCancelable(false);
            pdailog.show();
        }

        @Override
        protected Void doInBackground(Void... voids) {


            Restore();
            return null;
        }
    }

    /*public void Restore() {

        String query="SELECT * FROM van_stocks where quantity>0 order by product_id , expire_date DESC ";
        Log.e("Query:", query);
        Cursor pfavt = db.rawQuery(query);

        if(pfavt != null)
        {
            if(pfavt.moveToFirst()){

                do{
                    String currentInventoryID = pfavt.getString(8);
                    String batchNo = pfavt.getString(6);
                    String expDate = pfavt.getString(7);
                    String productID=pfavt.getString(2);

                    String stock_amount="";
                    if(GetTakenQuantity(productID,batchNo,expDate)==null)
                        stock_amount="0";
                    else
                        stock_amount=GetTakenQuantity(productID,batchNo,expDate);
                    Log.e("Restore Amount Taken", ""+stock_amount);

                if(stock_amount!=null&&!stock_amount.equalsIgnoreCase(""))
                {

                    if(batchNo.length() == 0)
                        batchNo = "";
                    if(expDate.length() == 0)
                        expDate = "";
                    if(currentInventoryID.length() == 0)
                        currentInventoryID = "";
                    Log.e("stock_amount"," "+stock_amount);
                    Log.e("currentInventoryID"," "+currentInventoryID );
                    Log.e("batchNo", " "+batchNo );
                    Log.e("expDate"," "+expDate);




                    Log.e("stock_amount", "stock:"+stock_amount);
                    String _id = "";
                    double vanstock_amount = 0;
                    double amountToAdd = 0;
                    amountToAdd = Double.parseDouble(stock_amount);
                    if(Double.parseDouble(stock_amount)> 0)
                    {
                        String selectQuery="SELECT quantity,product_id,_id  FROM so_stocks  WHERE batch_no='"+batchNo+ "' AND expire_date = '"+expDate+"'  AND current_inventory_id ='"+currentInventoryID+"' AND product_id='"+productID+"'" ;
                        Log.e("Query:", selectQuery);
                    Cursor c=	 db.rawQuery(selectQuery);

                         if(c!=null)
                         {
                             if(c. moveToFirst())
                             {
                                 do{
                                     Log.e("stock_amount", c.getFloat(0)+"");
                                     Log.e("prduct_id", c.getString(1));

                                     productID=c.getString(1);
                                     _id = c.getString(2);
                                      vanstock_amount = Double.parseDouble(c.getString(0));

                                 }while(c.moveToNext());
                             }
                         }
                    double netAmount = amountToAdd+vanstock_amount;
                         Log.e("Stock_restore",netAmount+" "+amountToAdd+" "+vanstock_amount);


                    String UpdateQuery="UPDATE so_stocks SET quantity="+Double.valueOf(roundTwoDecimals( amountToAdd+vanstock_amount))+" WHERE product_id="+productID+" AND batch_no='"+batchNo+"' AND expire_date='"+expDate+"' ";*//*AND _id=(SELECT MAX(_id) FROM so_stocks WHERE product_id="+productID+" AND batch_no='"+batchNo+"' AND expire_date='"+expDate+"')";*//*
								 Log.e("UpdateQueryForRestore:", UpdateQuery);

								 double givenQty= amountToAdd;
								 double updateQuantity = 1;
								 String UpdateQueryVan;
								 String query_van= "SELECT _id,quantity,batch_no,expire_date FROM van_stocks  WHERE product_id='"+productID+"'";
								 Cursor c2=	 db.rawQuery(query_van);
								 if(c2!=null)
								 {
									 if(c2. moveToFirst())
									 {
										 do{

											 Integer   Id=c2.getInt(0);
											 Float  Quantity=c2.getFloat(1);
											 String  Batch_no=c2.getString(2);
											 String  Expire_date=c2.getString(3);

								if(updateQuantity>=1)
								{


									if(givenQty>=Quantity)
									{



										givenQty=givenQty-Quantity;



										UpdateQueryVan="UPDATE van_stocks SET quantity="+roundTwoDecimals(Quantity-Quantity)+" WHERE _id="+Id;
										Log.e("UpdateVanStock2", UpdateQueryVan);
										//updateQuantity=updateQuantity-stockQty;
									}
									else
									{
	//									productQuantity=givenQty;
										updateQuantity=0;

										UpdateQueryVan="UPDATE van_stocks SET quantity="+roundTwoDecimals(Quantity-givenQty)+" WHERE _id="+Id;
										Log.e("UpdateVanStock1", UpdateQueryVan);
									}

									db.excQuery(UpdateQueryVan);

								}


							 }while(c2.moveToNext());
						 }
					 }




					db.excQuery(UpdateQuery);


					}
				}
				}
				while(pfavt.moveToNext());
			}

		}

		pdailog.dismiss();
		startActivity(new Intent(SO_ViewVehicleStoctActivity.this, SO_AccountActivity.class));
		finish();
	}*/

    /*public void Restore() {

        String query = "SELECT product_id FROM van_stocks where quantity>0 group by product_id";
        Log.e("Query:", query);
        Cursor pfavt = db.rawQuery(query);

        if (pfavt != null) {
            if (pfavt.moveToFirst()) {

                do {

                    String productID = pfavt.getString(0);

                    String user_given_qty = "";
                    if (GetTakenQuantity(productID) == null)
                        user_given_qty = "0";
                    else
                        user_given_qty = GetTakenQuantity(productID);
                    Log.e("Restore Amount Taken", "" + user_given_qty);

                    if (user_given_qty != null && !user_given_qty.equalsIgnoreCase("")) {

                        Log.e("stock_amount", "stock:" + user_given_qty);
                        String _id = "";
                        double vanstock_amount = 0;
                        double amountToAdd = 0;
                        amountToAdd = Double.parseDouble(user_given_qty);
                        if (Double.parseDouble(user_given_qty) > 0) {


                            BigDecimal givenQty = new BigDecimal(amountToAdd);
                            double updateQuantity = 1;
                            String UpdateQueryVan;

                            String query_van = "SELECT _id,quantity,batch_no,expire_date FROM van_stocks  WHERE quantity>0 and product_id='" + productID + "' order by expire_date DESC";
                            Cursor c2 = db.rawQuery(query_van);
                            if (c2 != null) {
                                if (c2.moveToFirst()) {
                                    do {

                                        Integer Id = c2.getInt(0);
                                        // double Quantity =Double.parseDouble(ParentActivity.SpecialroundTwoDecimals(c2.getFloat(1)));
                                        // double Quantity =Double.parseDouble(c2.getString(1));
                                        BigDecimal Quantity =new BigDecimal(c2.getString(1));
                                        Log.e("vanQuantity",Quantity+"c2.getFloat(1)"+c2.getString(1));
                                        String Batch_no = c2.getString(2);
                                        String Expire_date = c2.getString(3);

                                        if (updateQuantity >= 1) {


                                            if (givenQty >= Quantity) {

                                                Log.e("UpdateVanStock2", givenQty+" givenQty "+ Quantity+"");

                                                //  givenQty =  Double.parseDouble(ParentActivity.UpdateVanQuntityMinus(givenQty,Quantity , productID,db));

                                                BigDecimal bg1,bg2;


                                                bg1 = new BigDecimal(givenQty);
                                                bg2 = new BigDecimal(Quantity);

                                                // print bg1 and bg2 value
                                                Log.e("Object Value is ","" + bg1);
                                                Log.e("Augend value is ","" + bg2);
                                                Log.e("Augendvalueis ","" + bg1.subtract(bg2));
                                                givenQty =Double.parseDouble(String.valueOf(bg1.subtract(bg2)));
                                                givenQty =   Double.parseDouble(roundTwoDecimals(givenQty));
                                                double so_stock = GetSo_stock(productID,Batch_no,Expire_date);

                                                Log.e("UpdateVanStock2", givenQty+" givenQty "+ Quantity+"so_stock"+so_stock);
                                                UpdateQueryVan = "UPDATE van_stocks SET quantity= '0.00' WHERE _id=" + Id;



                                                String Update_so_stock ;
                                                Update_so_stock = "UPDATE so_stocks SET quantity="+ParentActivity.UpdateVanQuntityPlus(Quantity,so_stock,productID,db)+" WHERE product_id="+productID+" AND batch_no='"+Batch_no+"' AND expire_date='"+Expire_date+"'";
                                                db.excQuery(Update_so_stock);
                                                Log.e("UpdateVanStock2", Update_so_stock);
                                                //updateQuantity=updateQuantity-stockQty;
                                            } else {
                                                //									productQuantity=givenQty;
                                                updateQuantity = 0;

                                                //   UpdateQueryVan = "UPDATE van_stocks SET quantity=" + ParentActivity.UpdateVanQuntityMinus(givenQty,Quantity , productID,db) + " WHERE _id=" + Id;

                                                UpdateQueryVan="UPDATE van_stocks SET quantity="+roundTwoDecimals(Quantity-givenQty)+" WHERE _id="+Id;
                                                Log.e("UpdateVanStock1", UpdateQueryVan);
                                                double so_stock = GetSo_stock(productID,Batch_no,Expire_date);

                                                String Update_so_stock ;
                                                Update_so_stock = "UPDATE so_stocks SET quantity="+ParentActivity.UpdateVanQuntityPlus(givenQty,so_stock,productID,db)+" WHERE product_id="+productID+" AND batch_no='"+Batch_no+"' AND expire_date='"+Expire_date+"'";
                                                db.excQuery(Update_so_stock);
                                                Log.e("vanso_stock", so_stock+" givenQty "+ Update_so_stock+"");
                                            }

                                            db.excQuery(UpdateQueryVan);

                                        }


                                    } while (c2.moveToNext());
                                }
                            }





                        }
                    }
                }
                while (pfavt.moveToNext());
            }

        }

        pdailog.dismiss();
        startActivity(new Intent(SO_ViewVehicleStoctActivity.this, SO_AccountActivity.class));
        finish();
    }*/


    public void Restore() {

        String query = "SELECT product_id FROM van_stocks where quantity>0 group by product_id";
        Log.e("Query:", query);
        Cursor pfavt = db.rawQuery(query);

        if (pfavt != null) {
            if (pfavt.moveToFirst()) {

                do {

                    String productID = pfavt.getString(0);

                    String user_given_qty = "";
                    if (GetTakenQuantity(productID) == null)
                        user_given_qty = "0";
                    else
                        user_given_qty = GetTakenQuantity(productID);
                    Log.e("Restore Amount Taken", "" + user_given_qty);

                    if (user_given_qty != null && !user_given_qty.equalsIgnoreCase("")) {

                        Log.e("stock_amount", "stock:" + user_given_qty);
                        String _id = "";
                        double vanstock_amount = 0;
                        BigDecimal amountToAdd ;
                        amountToAdd = new BigDecimal(user_given_qty);
                        if (Double.parseDouble(user_given_qty) > 0) {


                            BigDecimal givenQty = amountToAdd;
                            double updateQuantity = 1;
                            String UpdateQueryVan;

                            String query_van = "SELECT _id,cast(quantity as text) qty,batch_no,expire_date FROM van_stocks  WHERE quantity>0 and product_id='" + productID + "' order by expire_date DESC";
                            Cursor c2 = db.rawQuery(query_van);
                            Log.e("Cursor Object", DatabaseUtils.dumpCursorToString(c2)+"query_van"+query_van);
                            if (c2 != null) {
                                if (c2.moveToFirst()) {
                                    do {

                                        Integer Id = c2.getInt(0);
                                       // double Quantity =Double.parseDouble(ParentActivity.SpecialroundTwoDecimals(c2.getFloat(1)));
                                       // double Quantity =Double.parseDouble(c2.getString(1));
                                        BigDecimal Quantity =new BigDecimal(c2.getString(1));

                                        Log.e("vanQuantity",Quantity+"c2.getFloat(1)"+c2.getString(1)+"c2.getDouble(1)"+c2.getString(1));
                                        String Batch_no = c2.getString(2);
                                        String Expire_date = c2.getString(3);

                                        if (updateQuantity >= 1) {


                                            if (givenQty.compareTo(Quantity) == 0||givenQty.compareTo(Quantity) == 1) {

                                                Log.e("UpdateVanStock2", givenQty+" givenQty "+ Quantity+"");

                                              //  givenQty =  Double.parseDouble(ParentActivity.UpdateVanQuntityMinus(givenQty,Quantity , productID,db));



                                                // print bg1 and bg2 value

                                               givenQty =givenQty.subtract(Quantity);
                                             // givenQty =   Double.parseDouble(roundTwoDecimals(givenQty));
                                                BigDecimal so_stock = new BigDecimal(GetSo_stock(productID,Batch_no,Expire_date));

                                                Log.e("UpdateVanStock2", givenQty+" givenQty "+ Quantity+"so_stock"+so_stock);
                                                UpdateQueryVan = "UPDATE van_stocks SET quantity= '0.00' WHERE _id=" + Id;



                                                String Update_so_stock ;
                                                Update_so_stock = "UPDATE so_stocks SET quantity="+ParentActivity.UpdateVanQuntityPlus(Quantity,so_stock,productID,db)+" WHERE product_id="+productID+" AND batch_no='"+Batch_no+"' AND expire_date='"+Expire_date+"'";
                                                db.excQuery(Update_so_stock);
                                                Log.e("UpdateVanStock2", Update_so_stock);
                                                //updateQuantity=updateQuantity-stockQty;
                                            } else {
                                                //									productQuantity=givenQty;
                                                updateQuantity = 0;

                                             //   UpdateQueryVan = "UPDATE van_stocks SET quantity=" + ParentActivity.UpdateVanQuntityMinus(givenQty,Quantity , productID,db) + " WHERE _id=" + Id;

                                                UpdateQueryVan="UPDATE van_stocks SET quantity="+Quantity.subtract(givenQty)+" WHERE _id="+Id;
                                                Log.e("UpdateVanStock1", UpdateQueryVan);
                                                BigDecimal so_stock = new BigDecimal(GetSo_stock(productID,Batch_no,Expire_date));

                                                String Update_so_stock ;
                                                Update_so_stock = "UPDATE so_stocks SET quantity="+ParentActivity.UpdateVanQuntityPlus(givenQty,so_stock,productID,db)+" WHERE product_id="+productID+" AND batch_no='"+Batch_no+"' AND expire_date='"+Expire_date+"'";
                                                db.excQuery(Update_so_stock);
                                                Log.e("vanso_stock", so_stock+" givenQty "+ Update_so_stock+"");
                                            }

                                            db.excQuery(UpdateQueryVan);

                                        }


                                    } while (c2.moveToNext());
                                }
                            }





                        }
                    }
                }
                while (pfavt.moveToNext());
            }

        }

        pdailog.dismiss();
        startActivity(new Intent(SO_ViewVehicleStoctActivity.this, SO_AccountActivity.class));
        finish();
    }

    private String GetSo_stock(String productID, String batchNo, String expDate) {

        String Query = "SELECT quantity FROM so_stocks  WHERE batch_no='"+batchNo+ "' AND expire_date = '"+expDate+"'  AND product_id='"+productID+"'";
        Log.e("Query",Query);

        Cursor cursor = db.rawQuery(Query);
        cursor.moveToFirst();
        if (cursor!=null && cursor.getCount()>0){
            return cursor.getString(0);
        }

        return "0.00";
    }

    public void RestoreVanToStock() {

        double UpdateQunatity = 0.0;
        String query2 = "SELECT product_id, SUM(quantity) as quantity FROM van_stocks group by product_id";
        Log.e("Query:", query2);
        Cursor pfavt2 = db.rawQuery(query2);

        if (pfavt2 != null) {
            if (pfavt2.moveToFirst()) {

                do {
                    String ProductID = pfavt2.getString(0);
                    Double QTY = pfavt2.getDouble(1);


                    Log.e("-ProductID-==--------", "" + ProductID);
                    Log.e("-QTY-======-------", "" + QTY);

                    double Given_stock = 0.0;
                    String Van_stock = "";
                    double Given_stock_Amount = 0.0;
                    if (GetTakenQuantityVan(ProductID) == null)
                        Van_stock = "0";
                    else
                        Van_stock = GetTakenQuantityVan(ProductID);
                    Log.e("Restore Amount Taken", "" + Given_stock);

                    if (Van_stock != null && !Van_stock.equalsIgnoreCase("")) {
                        Given_stock = Double.parseDouble(Van_stock);

                        Given_stock_Amount = Given_stock;
                        String query = "SELECT * FROM van_stocks where product_id='" + ProductID + "' AND quantity > 0 Order By batch_no, expire_date";
                        Log.e("Query:", query);
                        Cursor pfavt = db.rawQuery(query);

                        if (pfavt != null) {
                            if (pfavt.moveToFirst()) {

                                do {
                                    String currentInventoryID = pfavt.getString(8);
                                    String batchNo = pfavt.getString(6);
                                    String expDate = pfavt.getString(7);
                                    String productID = pfavt.getString(2);
                                    String so_stock_id = pfavt.getString(10);
                                    Double Van_Quantity = pfavt.getDouble(3);

                                    Log.e("Van_Quantity", " " + Van_Quantity);
                                    Log.e("productID", " " + productID);
                                    Log.e("batchNo", " " + batchNo);
                                    Log.e("expDate", " " + expDate);
                                    Log.e("so_stock_id", " " + so_stock_id);

                                    if (batchNo.length() == 0)
                                        batchNo = "";
                                    if (expDate.length() == 0)
                                        expDate = "";


                                    if (Van_Quantity != 0) {
                                        double consumedQuantity = 0.0;
                                        if (Given_stock >= Van_Quantity) {
                                            UpdateQunatity = Given_stock - Van_Quantity;
                                            consumedQuantity = Van_Quantity;
                                            Van_Quantity = 0.0;
                                            Log.e("-------Before----------", "" + Given_stock);
                                            Given_stock = UpdateQunatity;
                                            Log.e("-------After----------", "" + Given_stock);

                                        } else {
                                            //											UpdateQunatity=0.0;
                                            Van_Quantity = Van_Quantity - Given_stock;
                                            consumedQuantity = Given_stock;

                                        }

                                        //										Given_stock=UpdateQunatity;
//										String UpdateQuery="UPDATE so_stocks SET quantity=quantity+"+consumedQuantity+" WHERE _id='"+so_stock_id+"'";
                                        String UpdateQuery = "UPDATE so_stocks SET quantity=quantity+" + Double.valueOf(roundTwoDecimals(consumedQuantity)) + " WHERE _id='" + so_stock_id + "'";
                                        Log.e("UpdateQueryForRestore:", UpdateQuery);
                                        db.excQuery(UpdateQuery);

                                        Log.e("Van_Quantity----------", "" + Van_Quantity);

                                        String UpdateQueryVan = "UPDATE van_stocks SET quantity='" + Van_Quantity + "' WHERE so_stock_id='" + so_stock_id + "'";
                                        Log.e("UpdateVanStock", UpdateQueryVan);
                                        db.excQuery(UpdateQueryVan);

										/*if(Van_Quantity==0.0)
										{
											db.deleteVanRow("van_stocks", ProductID);
										}
										else
										{
											String UpdateQueryVan="UPDATE van_stocks SET quantity='"+Van_Quantity+"' WHERE so_stock_id='"+so_stock_id+"'";
											Log.e("UpdateVanStock", UpdateQueryVan);
											db.excQuery(UpdateQueryVan);
										}*/
                                    }


                                } while (pfavt.moveToNext());
                            }

                        }
						/*Double QTYCheck = QTY-Given_stock_Amount;
						Log.e("-------QTYCheck---------", ""+QTYCheck);
						if(QTYCheck==0.0)
						{
							db.deleteVanRow("van_stocks", ProductID);
						}
						else
						{
							String UpdateQueryVan="UPDATE van_stocks SET quantity='"+QTYCheck+"' WHERE product_id='"+ProductID+"'";
							Log.e("UpdateVanStock", UpdateQueryVan);
							db.excQuery(UpdateQueryVan);
						}*/


                    }
                } while (pfavt2.moveToNext());
            }

        }
						
		
					
					
		
		/*String query="SELECT * FROM van_stocks ";
		Log.e("Query:", query);
		Cursor pfavt = db.rawQuery(query);
		
		if(pfavt != null)
		{
			if(pfavt.moveToFirst()){
				
				do{
					String currentInventoryID = pfavt.getString(8);
					String batchNo = pfavt.getString(6);
					String expDate = pfavt.getString(7);
					String productID=pfavt.getString(2);
					String so_stock_id=pfavt.getString(10);
					Double Quantity=pfavt.getDouble(10);
					
					String Van_stock="";
					if(GetTakenQuantity(productID,batchNo,expDate)==null)
						Van_stock="0";
					else
						Van_stock=GetTakenQuantity(productID,batchNo,expDate);
					Log.e("Restore Amount Taken", ""+Van_stock);
					
					if(Van_stock!=null&&!Van_stock.equalsIgnoreCase(""))
					{
						
						if(batchNo.length() == 0)
							batchNo = "";
						if(expDate.length() == 0)
							expDate = "";
						if(currentInventoryID.length() == 0)
							currentInventoryID = "";
						Log.e("stock_amount"," "+Van_stock);
						Log.e("currentInventoryID"," "+currentInventoryID );
						Log.e("batchNo", " "+batchNo );
						Log.e("expDate"," "+expDate);
						
						
						
						
						Log.e("stock_amount", "stock:"+Van_stock);
						String _id = "";
						double So_stock_amount = 0;
						double Van_stock_amount = 0;
						Van_stock_amount = Double.parseDouble(Van_stock);
						if(Double.parseDouble(Van_stock)> 0)
						{	
							
							
							double givenQty= Van_stock_amount;
							String UpdateQueryVan;
							
							if(givenQty>=Quantity)
							{
								givenQty=givenQty-Quantity;
								UpdateQueryVan="UPDATE van_stocks SET quantity=quantity-"+Quantity+" WHERE so_stock_id='"+so_stock_id+"'";
								
								//updateQuantity=updateQuantity-stockQty;
							}
							else
							{
								//									productQuantity=givenQty;
//								updateQuantity=0;
								UpdateQueryVan="UPDATE van_stocks SET quantity=quantity-"+givenQty+" WHERE so_stock_id='"+so_stock_id+"'";
								
							}
							Log.e("UpdateVanStock", UpdateQueryVan);
							db.excQuery(UpdateQueryVan);
							
								
							String UpdateQuery="UPDATE so_stocks SET quantity=quantity+"+Van_stock_amount+" WHERE _id='"+so_stock_id+"'";
							Log.e("UpdateQueryForRestore:", UpdateQuery);
							db.excQuery(UpdateQuery);*/
							
							
							
							/*String query_van= "SELECT _id,quantity,batch_no,expire_date FROM van_stocks  WHERE product_id='"+productID+"'";
							Cursor c2=	 db.rawQuery(query_van);	
							if(c2!=null)
							{
								if(c2. moveToFirst())
								{
									do{
										
										Integer   Id=c2.getInt(0);
										Double  Quantity=c2.getDouble(1);
										String  Batch_no=c2.getString(2);
										String  Expire_date=c2.getString(3);
										
										if(updateQuantity>=1)
										{
											
											
											if(givenQty>=Quantity)
											{
												givenQty=givenQty-Quantity;
												UpdateQueryVan="UPDATE van_stocks SET quantity=quantity-"+Quantity+" WHERE _id="+Id;
												
												//updateQuantity=updateQuantity-stockQty;
											}
											else
											{
												//									productQuantity=givenQty;
												updateQuantity=0;
												UpdateQueryVan="UPDATE van_stocks SET quantity=quantity-"+givenQty+" WHERE _id="+Id;
												
											}
											Log.e("UpdateVanStock", UpdateQueryVan);
											db.excQuery(UpdateQueryVan);
										}
										
										
									}while(c2.moveToNext());
								}
							}*/


//							db.excQuery(UpdateQuery);
							
							
					/*	}
					}
				}
				while(pfavt.moveToNext());
			}
			
		}*/


        startActivity(new Intent(SO_ViewVehicleStoctActivity.this, SO_AccountActivity.class));
        finish();
    }


    private void ProductNameParse() {

        ProductID.clear();
        ProductName.clear();
        ProductID.add("0");
        ProductName.add("All");


        Cursor c = db.rawQuery("SELECT VS.product_id as product_id,P.product_name as product_name  FROM van_stocks VS LEFT JOIN products P ON(VS.product_id = P.product_id) where VS.quantity>0 group by vs.product_id order by p.product_order ASC");

        ArrayList<HashMap<String, String>> ListProductInfo = new ArrayList<HashMap<String, String>>();

        if (c != null) {
            if (c.moveToFirst()) {
                do {

                    String product_id = c.getString(c.getColumnIndex("product_id"));
                    String product_name = c.getString(c.getColumnIndex("product_name"));
                    HashMap<String, String> mp = new HashMap<String, String>();
                    mp.put("product_id", product_id);
                    mp.put("product_name", product_name);
                    ListProductInfo.add(mp);

                } while (c.moveToNext());
            }

            ListProductInfo = reOrder(ListProductInfo);
            for (int i = 0; i < ListProductInfo.size(); i++) {
                ProductID.add(ListProductInfo.get(i).get("product_id"));
                ProductName.add(ListProductInfo.get(i).get("product_name"));
            }

            ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(SO_ViewVehicleStoctActivity.this, R.layout.spinner_text, ProductName);
            dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            ProductNameSp.setAdapter(dataAdapter);


        }
    }

    public String GetTakenQuantity(String product_id, String batch_no, String expire_date) {
        Log.e("GetTakenQuantity", adapter1.TakenQuantity().toString());
        for (int i = 0; i < adapter1.TakenQuantity().size(); i++) {
            if (adapter1.TakenQuantity().get(i).get("product_id").equalsIgnoreCase(product_id) &&
                    adapter1.TakenQuantity().get(i).get("batch").equals(batch_no) &&
                    adapter1.TakenQuantity().get(i).get("expire_date").equalsIgnoreCase(expire_date)) {


                return adapter1.TakenQuantity().get(i).get("taketn_quantity");

            }
        }
        return "";
    }

    public String GetTakenQuantity(String product_id) {

        for (int i = 0; i < adapter1.TakenQuantity().size(); i++) {
            if (adapter1.TakenQuantity().get(i).get("product_id").equalsIgnoreCase(product_id)) {

                Log.e("GetTakenQuantity",  adapter1.TakenQuantity().get(i).get("taketn_quantity"));
                return adapter1.TakenQuantity().get(i).get("taketn_quantity");

            }
        }
        return "";
    }

    public String GetTakenQuantityVan(String product_id) {
        Log.e("GetTakenQuantity", adapter1.TakenQuantity().toString());
        for (int i = 0; i < adapter1.TakenQuantity().size(); i++) {
            if (adapter1.TakenQuantity().get(i).get("product_id").equalsIgnoreCase(product_id)) {


                return adapter1.TakenQuantity().get(i).get("taketn_quantity");

            }
        }
        return "";
    }


    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        // TODO Auto-generated method stub
        if (keyCode == KeyEvent.KEYCODE_BACK) {
            Intent idd = new Intent(SO_ViewVehicleStoctActivity.this, SO_AccountActivity.class);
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

            Intent idd = new Intent(SO_ViewVehicleStoctActivity.this, SO_AccountActivity.class);
            startActivity(idd);
            finish();
        } else if (v.getId() == R.id.btn_home) {
            Intent intent = new Intent(SO_ViewVehicleStoctActivity.this, MainActivity.class);
            startActivity(intent);
            finish();
        }

    }


}
