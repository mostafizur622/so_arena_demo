package com.arena.smc.adaper;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import com.arena.smc.sales.CollectedListActivity;
import com.arena.smc.sales.Doctor_Visit_Add;
import com.arena.smc.sales.LoginActivity;
import com.arena.smc.sales.R;
import com.arena.smc.sales.SO_AddVehicleStoctDetailsActivity;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.os.AsyncTask;
import android.sax.StartElementListener;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.view.View.OnClickListener;
import android.view.ViewGroup;
import android.webkit.WebView.FindListener;
import android.widget.ArrayAdapter;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RatingBar;
import android.widget.SimpleCursorAdapter;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

public class AdapterForSingleProductRestoreVehicle extends BaseAdapter {

    // Declare Variables
    Context context;
    String SO_ID;
    double takenQty;
    ArrayList<HashMap<String, String>> itemListContent = new ArrayList<HashMap<String, String>>();
    public AdapterForSingleProductRestoreVehicle(Context context,ArrayList<HashMap<String, String>> arraylistContent) {
        this.context = context;
        itemListContent = arraylistContent;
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


        View view2 = LayoutInflater.from(parent.getContext()).inflate(R.layout.van_stock_status_row, null);
        TextView ProductNametxt = (TextView)view2.findViewById(R.id.ProductNametxt);
        TextView ProductCodetxt = (TextView)view2.findViewById(R.id.ProductCodetxt);
        TextView StockAmounttxt = (TextView)view2.findViewById(R.id.StockAmounttxt);
        final EditText etTakenQty=(EditText)view2.findViewById(R.id.etTakenQty);


        HashMap<String, String> mapContent = new HashMap<String, String>();
        mapContent = itemListContent.get(position);
        ProductNametxt.setText( mapContent.get("product_name"));
        ProductCodetxt.setText( mapContent.get("unit"));
        StockAmounttxt.setText( mapContent.get("product_quantity"));
        etTakenQty.setText(mapContent.get("taketn_quantity"));


//		etTakenQty.setOnClickListener(new OnClickListener() {
//
//			@Override
//			public void onClick(View v) {
//				// TODO Auto-generated method stub
//				etTakenQty.requestFocus();
//			}
//		});
//

        final double stockQty=Double.parseDouble(mapContent.get("product_quantity"));

        etTakenQty.addTextChangedListener(new TextWatcher() {

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count,
                                          int after) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                // TODO Auto-generated method stub
                if(s.length()==0)
                {
                    itemListContent.get(position).put("taketn_quantity", "0");
                    //notifyDataSetChanged();
                }

                else
                {
                    if(!s.toString().equalsIgnoreCase("."))
                    {
                        try {
                            takenQty = Double.valueOf(s.toString());
                        } catch (NumberFormatException e) {
                            takenQty = 0; // your default value
                        }
                        //double takenQty=Double.parseDouble(s.toString());
                        if(takenQty>stockQty)
                        {
                            itemListContent.get(position).put("taketn_quantity", String.valueOf(stockQty));
                            Toast.makeText(context, "Maximum return quantity for this product is "+stockQty, Toast.LENGTH_LONG);
                            etTakenQty.removeTextChangedListener(this);
                            etTakenQty.setText( String.valueOf(stockQty));
                            etTakenQty.addTextChangedListener(this);
                            int pos = etTakenQty.getText().length();
                            etTakenQty.setSelection(pos);


                        }

                        else
                        {
                            itemListContent.get(position).put("taketn_quantity", etTakenQty.getText().toString());
                            etTakenQty.removeTextChangedListener(this);
                            etTakenQty.setText(etTakenQty.getText().toString());
                            etTakenQty.addTextChangedListener(this);
                            int pos = etTakenQty.getText().length();
                            etTakenQty.setSelection(pos);

                        }

                    }
                }
            }
        });



        return view2;
    }




    public ArrayList<HashMap<String,String>> TakenQuantity(){
        return itemListContent;

    }









}
