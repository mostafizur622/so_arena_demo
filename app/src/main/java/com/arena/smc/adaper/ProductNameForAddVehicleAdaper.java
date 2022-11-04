package com.arena.smc.adaper;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import com.arena.smc.sales.DatabaseHandler;
import com.arena.smc.sales.LoginActivity;
import com.arena.smc.sales.R;
import com.arena.smc.sales.SO_AddVehicleStoctDetailsActivity;
import com.arena.smc.util.ParentActivity;
import com.arena.smc.util.TempData;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.SharedPreferences.Editor;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.os.AsyncTask;
import android.preference.PreferenceManager;
import android.sax.StartElementListener;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.view.View.OnClickListener;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.ArrayAdapter;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.CompoundButton.OnCheckedChangeListener;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.RatingBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

public class ProductNameForAddVehicleAdaper extends BaseAdapter {

    // Declare Variables
    Context context;
    String SO_ID;
    DatabaseHandler db;

    ArrayList<HashMap<String, String>> itemListContent = new ArrayList<HashMap<String, String>>();
    Button NextButton;

    public static ArrayList<HashMap<String, String>> ProductQuantity = new ArrayList<HashMap<String, String>>();

    public static ArrayList<String> chxSelected = new ArrayList<String>();


//	HomeProjectListAdapter featuredProjectsListAdapter;

    String nextStratus = "";


    double updateQuantity = 0;


    public ProductNameForAddVehicleAdaper(Context context, ArrayList<HashMap<String, String>> arraylistContent, String _SO_ID) {
        this.context = context;

        itemListContent = arraylistContent;
        SO_ID = _SO_ID;

        db = new DatabaseHandler(context);


    }

    @Override
    public int getCount() {
        return itemListContent.size();
    }

    @Override
    public Object getItem(int position) {
        return null;
//		return position;
    }


    @Override
    public long getItemId(int position) {
        return position;
    }

    public View getView(final int position, View convertView, ViewGroup parent) {


        View view2 = LayoutInflater.from(parent.getContext()).inflate(R.layout.product_row, null);
        TextView NameTv = (TextView) view2.findViewById(R.id.prodcutName);
        final EditText QuantityEd = (EditText) view2.findViewById(R.id.QuantityEdTxtforProduct);
        final CheckBox chbox = (CheckBox) view2.findViewById(R.id.checkBox1);


        HashMap<String, String> mapContent = new HashMap<String, String>();

        mapContent = itemListContent.get(position);


        final String product_name = mapContent.get("product_name");
        final String boolean100 = mapContent.get("boolean12");
        final String _product_id = mapContent.get("product_id");
        final String product_category_id = mapContent.get("product_category_id");


        NameTv.setText(product_name);
		
		/*ListView listView = (ListView)((Activity) context).findViewById(R.id.ProductListView);
		listView.requestFocus();*/


//		if(chxSelected.contains(""+position)&&!getPreference(_product_id).equalsIgnoreCase(""))
        if (chxSelected.contains("" + position))//subroto 20-7-2017
        {
            chbox.setChecked(true);
            QuantityEd.setVisibility(View.VISIBLE);
            QuantityEd.setText(getPreference(_product_id));
        }

        // QuantityEd.setText(getPreference(_product_id));

        chbox.setOnCheckedChangeListener(new OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                // TODO Auto-generated method stub
                InputMethodManager imm = (InputMethodManager) context.getSystemService(Context.INPUT_METHOD_SERVICE);
                if (isChecked) {
                    if (imm != null) {
                        imm.toggleSoftInput(0, InputMethodManager.SHOW_IMPLICIT);
                    }

                    chbox.setFocusable(true);
                    //QuantityEd.setFocusable(true);
                    Log.e("Position:", "" + position);
                    chxSelected.add("" + position);
                    QuantityEd.setVisibility(View.VISIBLE);
                    QuantityEd.setFocusableInTouchMode(true);
                    QuantityEd.requestFocus();
                    QuantityEd.setText("");  //subroto 20-7-2017

                    Log.e("GETINDEX ProductID", "" + QuantityEd.getText().toString());
//			if(QuantityEd.getText().toString().length()>=1)	//subroto
                    if (QuantityEd.getText().toString().length() > 0) {
                        Log.e("GETINDEX ProductID", "" + _product_id);
                        Log.e("GETINDEX", "" + getIndex(_product_id));
                        Log.e("ProductQuantity Push", "" + ProductQuantity.toString());
                        if (getIndex(_product_id) < 0) {
                            HashMap<String, String> map = new HashMap<String, String>();
                            map.put("product_id", _product_id);
                            map.put("quantity", getPreference(_product_id));
                            ProductQuantity.add(map);
                        } else {
                            ProductQuantity.get(getIndex(_product_id)).put("quantity", getPreference(_product_id));
                        }
                    }

                    for (int i = 0; i < chxSelected.size(); i++)
                        Log.e("SELECTED POSITION:", "" + chxSelected.get(i));


                } else {

                    if (imm != null) {
                        imm.hideSoftInputFromWindow(QuantityEd.getWindowToken(), 0);
                    }
                    chxSelected.remove("" + position);
                    for (int i = 0; i < chxSelected.size(); i++)
                        Log.e("SELECTED POSITION:", "" + chxSelected.get(i));


                    int index = getIndex(_product_id);
                    Log.e("INDEX", "" + index);

                    Log.e("BEFORE", ProductQuantity.toString());
                    if (index != -1) {
                        ProductQuantity.remove(index);
                    }

                    Log.e("AFTER", ProductQuantity.toString());


                    QuantityEd.setVisibility(View.INVISIBLE);
                }
            }
        });


        NextButton = (Button) ((Activity) context).findViewById(R.id.NextButton);
        NextButton.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View v) {

                NextButton.setEnabled(false);
                TempData.VehicalList.clear();
                int BatchCount = 0;

                if (ProductQuantity.size() >= 1) {

                    Log.e("Hello", ProductQuantity.get(0).get("quantity"));
                    // TODO Auto-generated method stub
                    Log.e("Sized:", "" + ProductQuantity.size());
                    String ProductName = "";


                    Log.e("ProductQuantity Array Before", "" + "" + ProductQuantity.toString());
                    for (int i = 0; i < ProductQuantity.size(); i++) {


                        Log.e("ProductID", ProductQuantity.get(i).get("product_id"));
                        Log.e("QUANTITY", " " + ProductQuantity.get(i).get("quantity"));
                        Log.e("QUANTITY111", " " + ProductQuantity.get(i).get("quantity").length());
                        Log.e("", "...................................................");


                        Log.e("ProductQuantity Array", "" + "" + ProductQuantity.toString());
                        Log.e("ProductQuantity length for an index", "" + ProductQuantity.get(i).get("quantity").trim().length());
                        Log.e("ProductQuantity Index", "" + "" + "" + i);
                        if (ProductQuantity.get(i).get("quantity").trim().length() != 0) {
                          //  String query = "SELECT SS.*,P.product_name FROM so_stocks SS LEFT JOIN products P ON(SS.product_id=P.product_id) WHERE SS.product_id='" + ProductQuantity.get(i).get("product_id") + "' " + " GROUP BY SS.batch_no,SS.expire_date  ";
                            String query = "SELECT SS.*,P.product_name FROM so_stocks SS LEFT JOIN products P ON(SS.product_id=P.product_id) WHERE SS.quantity!=0 AND SS.product_id='" + ProductQuantity.get(i).get("product_id") + "' " + " order by SS.product_id,SS.expire_date ";
                            Log.e("query", query);
                            Cursor cursor = db.rawQuery(query);
                            Log.e("COUNT:", "" + cursor.getCount());

                            if (cursor.getCount() > 1) {
                                BatchCount = BatchCount + (cursor.getCount() - 1);
                            }

                            if (cursor != null) {

                                if (cursor.moveToFirst()) {
                                    do {
                                        double productQuantity = 0;
                                        if (!getPreference(cursor.getString(2)).equalsIgnoreCase(""))
                                            productQuantity = Double.parseDouble(getPreference(cursor.getString(2)));

                                        Log.e("tanvir5", String.valueOf(getPreference(cursor.getString(2))));


                                        if (ProductName.equalsIgnoreCase(cursor.getString(11))) {
                                            Log.e("Batch:", "   " + cursor.getString(6));
                                            double givenQty = updateQuantity;
                                            double stockQty = cursor.getDouble(3);

                                            Log.e("givenQty", givenQty + "");
                                            Log.e("stockQty", stockQty + "");
                                            Log.e("updateQuantity", updateQuantity + "");

                                            if (updateQuantity > 0) {
                                                if (givenQty > stockQty) {
                                                    productQuantity = stockQty;


                                                    updateQuantity = updateQuantity - stockQty;
                                                    updateQuantity = Double.parseDouble(roundTwoDecimals(updateQuantity));
                                                    Log.e("tanvir7", String.valueOf(productQuantity));

                                                    Log.e("tanvir7+", "updateQuantity" + updateQuantity + " up next" + updateQuantity + "stockQty" + stockQty);

                                                } else {

                                                    productQuantity = givenQty;
                                                    updateQuantity = 0;
                                                    Log.e("tanvir8", String.valueOf(productQuantity));
                                                }

                                            } else {

                                                productQuantity = 0;
                                            }


                                        }
                                        else
                                        {
                                            ProductName = cursor.getString(11);

                                            double givenQty = 0;
                                            if (!getPreference(cursor.getString(2)).equalsIgnoreCase(""))
                                                givenQty = Double.parseDouble(getPreference(cursor.getString(2)));

                                            Log.e("tanvir1", String.valueOf(givenQty));

                                            double stockQty = cursor.getDouble(3); //quantity String/Double


                                            if (givenQty > stockQty) {
                                                productQuantity = stockQty;
                                                updateQuantity = Double.parseDouble(getPreference(cursor.getString(2))) - stockQty;
                                                updateQuantity = Double.parseDouble(roundTwoDecimals(updateQuantity));
                                                Log.e("tanvir4", String.valueOf(productQuantity));
                                            } else {
                                                productQuantity = givenQty;
                                                Log.e("tanvir2", String.valueOf(productQuantity));
                                            }
                                        }


                                        Log.e("tanvir6", String.valueOf(productQuantity));

                                        if (productQuantity <= 0) {
                                            BatchCount = BatchCount - 1;
                                        }
                                        Log.e("-----------", "--------productQuantity------" + productQuantity);
                                        if (productQuantity > 0) {


                                            HashMap<String, String> map = new HashMap<String, String>();
                                            map.put("outlet_id", "");
                                            map.put("so_id", cursor.getString(cursor.getColumnIndex("so_id")));
                                            map.put("product_id", cursor.getString(cursor.getColumnIndex("product_id")));
                                            map.put("product_name", cursor.getString(11));
                                            map.put("products_code", "");
                                            map.put("stock_amount", cursor.getDouble(cursor.getColumnIndex("quantity")) + "");
                                            Log.e("tanvir32", cursor.getDouble(cursor.getColumnIndex("quantity")) + " ");
                                            map.put("unit", cursor.getString(cursor.getColumnIndex("unit")));
                                            map.put("stock_date", "");
                                            map.put("batch_no", cursor.getString(cursor.getColumnIndex("batch_no")));
                                            map.put("expire_date", cursor.getString(cursor.getColumnIndex("expire_date")));
                                            map.put("current_inventory_id", cursor.getString(cursor.getColumnIndex("current_inventory_id")));
                                            map.put("quantity", String.valueOf(productQuantity));

                                            Log.e("tanvir3", String.valueOf(productQuantity));
                                            map.put("product_category_id", map.get("product_category_id"));
                                            Log.e("mapString",map.toString());
                                            TempData.VehicalList.add(map);


                                        }

                                    } while (cursor.moveToNext());
                                }
                            }


                        }


                    }

                }

                Log.e("Hhhhhhhhhhhhhhhhhh:", TempData.VehicalList.toString() + " size " + TempData.VehicalList.size() + " chxSelected" + chxSelected.size());

                Set<String> hs = new HashSet<String>();
                hs.addAll(chxSelected);
                chxSelected.clear();
                chxSelected.addAll(hs);


                Log.e("Size1", "" + (chxSelected.size() + BatchCount));
                Log.e("Size2", "" + TempData.VehicalList.size());


                for (int i = 0; i < chxSelected.size(); i++)
                    Log.e("chxSelected", "" + chxSelected.get(i));

                for (int i = 0; i < TempData.VehicalList.size(); i++)
                    Log.e("VehicalList", "" + TempData.VehicalList.get(i));


                if (TempData.VehicalList.size() == (chxSelected.size() + BatchCount) && TempData.VehicalList.size() > 0) {
                    Log.e("Hhhhhhhhhhhhhhhhhh:", TempData.VehicalList.toString() + " size " + TempData.VehicalList.size() + " chxSelected" + chxSelected.size());
                    Intent idn = new Intent(context, SO_AddVehicleStoctDetailsActivity.class);
                    context.startActivity(idn);
                    ((Activity) context).finish();
                } else {
                    Toast.makeText((Activity) context, "Quantity not set/ NO selected product!", Toast.LENGTH_LONG).show();
                }


            }
        });


        QuantityEd.addTextChangedListener(new TextWatcher() {

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                // TODO Auto-generated method stub
            }

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count,
                                          int after) {
                // TODO Auto-generated method stub
            }

            @Override
            public void afterTextChanged(Editable s) {
                // TODO Auto-generated method stub

                Log.e("Length:", "......................" + s.length());
                if (s.length() <= 0) {
                    Log.e("b_product_quantity:", ".........." + getPreference(_product_id));
                    savePreference(_product_id, " ");
                    Log.e("a_product_quantity:", "..........." + getPreference(_product_id));

                    if (getIndex(_product_id) < 0) {
                        HashMap<String, String> map = new HashMap<String, String>();
                        map.put("product_id", _product_id);
                        map.put("quantity", getPreference(_product_id));
                        ProductQuantity.add(map);
                    } else {
                        ProductQuantity.get(getIndex(_product_id)).put("quantity", getPreference(_product_id));
                    }

                }

                Log.e("Quantity_Length:", "" + s.length());

                if (s.length() > 0) {
                    if (isDouble(s.toString())) {
                        Cursor c = db.rawQuery("SELECT sum(quantity)  FROM so_stocks WHERE  product_id = '" + _product_id + "' and so_id='" + SO_ID + "'");
                        Log.e(".......COUNT:", "" + c.getCount());
                        String Quantity = s.toString().trim();
                        double giventQty = Double.parseDouble(Quantity);
                        double stockqty = 0;
                        if (c != null) {
                            if (c.moveToFirst()) {
                                do {
                                    stockqty = stockqty + Double.parseDouble(c.getString(0));
                                    Log.e("vanqty", "" + stockqty+" hjh"+ParentActivity.SpecialroundTwoDecimals(c.getDouble(0)+""));
                                } while (c.moveToNext());
                            }
                        }
                        stockqty =  Double.parseDouble(roundTwoDecimals(stockqty));

                        if (giventQty > stockqty) {


                            QuantityEd.setText(stockqty+"");
                            savePreference(_product_id, String.valueOf(stockqty));
                            Log.e("INDEX1", "" + getIndex(_product_id));
                            Log.e("ProductID", _product_id);
                            Log.e("SEARCHING ID(IN IF)", "" + getIndex(_product_id));

                            if (getIndex(_product_id) < 0) {
                                HashMap<String, String> map = new HashMap<String, String>();
                                map.put("product_id", _product_id);
                                map.put("quantity", getPreference(_product_id));
                                ProductQuantity.add(map);
                            } else {
                                ProductQuantity.get(getIndex(_product_id)).put("quantity", getPreference(_product_id));
                            }


                            Toast.makeText(context, "Your stock limit for this product is " + stockqty, 1000).show();

                        } else {
                            Log.e("INDEX2", "" + getIndex(_product_id));

                            Log.e("ProductID", _product_id);
                            savePreference(_product_id, Quantity);
                            Log.e("SEARCHING ID(IN ELSE)", "" + getIndex(_product_id));
                            if (getIndex(_product_id) < 0) {
                                HashMap<String, String> map = new HashMap<String, String>();
                                map.put("product_id", _product_id);
                                map.put("quantity", getPreference(_product_id));
                                ProductQuantity.add(map);
                            } else {
                                ProductQuantity.get(getIndex(_product_id)).put("quantity", getPreference(_product_id));
                            }

                        }

                    } else {
                        Toast.makeText(context, "Please enter correct number format!", 1000).show();
                        QuantityEd.setText("");
                    }
                }
            }
        });


        return view2;
    }


    public boolean isDouble(String value) {
        try {
            Double.parseDouble(value);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    public  String roundTwoDecimals(double d)
    {

        Log.e("tEST:", String.format("%.2f", d));
        Log.e("Double:", String.valueOf(d));
        Log.e("Modulus:", String.valueOf(d%1));

		 /* if(d%1>0.0)
		  {

	     DecimalFormat twoDForm = new DecimalFormat("#.##");
	     String value= String.valueOf(twoDForm.format(d));
	     Log.e("value:", ""+value);
	     Log.e("value.indexOf('.'):", ""+value.indexOf('.'));
	     Log.e("value.length:", ""+value.length());
	     String subValue=value.substring(value.indexOf('.'),value.length());
	     Log.e("LENGTH:", subValue);
	              //if(subValue.length()>1)
	        	 //return String.valueOf(twoDForm.format(d));
	             // else
	 	        	 //return String.valueOf(twoDForm.format(d))+"0";


		  }
		  else
		  {

			     //return String.valueOf(d)+"0";
		  }*/

        return String.format("%.2f", d);
    }

    int getIndex(String value) {
        int pos = -1;
        for (int i = 0; i < ProductQuantity.size(); i++) {
            HashMap<String, String> map = ProductQuantity.get(i);
            Log.e("PRODUCT_ID", map.get("product_id"));
            if (map.get("product_id").equalsIgnoreCase(value))
                pos = i;
        }

        return pos;
    }

    public void savePreference(String key, String value) {
        SharedPreferences sharedPreferences = PreferenceManager.getDefaultSharedPreferences(context);
        Editor editor = sharedPreferences.edit();
        editor.putString(key, value);
        editor.commit();

    }

    public String getPreference(String key) {
        String value = "";
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
        value = prefs.getString(key, "");

        return value;

    }


}
