package com.arena.smc.adaper;

import android.content.Context;
import android.database.Cursor;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.arena.smc.sales.DatabaseHandler;
import com.arena.smc.sales.R;

import java.util.ArrayList;
import java.util.HashMap;

/**
 * Created by User on 11/29/2017.
 */

public class AdapterForProductPriceShowing extends BaseAdapter {


    Context context;
    String SO_ID;
    DatabaseHandler db;

    ArrayList<HashMap<String, String>> itemListContent = new ArrayList<HashMap<String, String>>();
    public AdapterForProductPriceShowing(Context context, ArrayList<HashMap<String, String>> arraylistContent) {
        this.context = context;
        itemListContent = arraylistContent;
        db=new DatabaseHandler(context);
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

        Runtime.getRuntime().gc();


        View view2 = LayoutInflater.from(parent.getContext()).inflate(R.layout.product_price_show_row, null);

        /*TextView txtProductName = (TextView)view2.findViewById(R.id.txtProductName);
        TextView txtQuantity = (TextView)view2.findViewById(R.id.txtQuantity);
        TextView txtPrice = (TextView)view2.findViewById(R.id.txtPrice);*/



        HashMap<String, String> mapContent = new HashMap<String, String>();
        mapContent = itemListContent.get(position);

        Log.e("product_name","product_id1########"+mapContent.get("product_id"));

        String EffectiveDate="";
        Cursor c3 = db.rawQuery("SELECT product_id, effective_date FROM product_combinations where product_id ='"+mapContent.get("product_id")+"'and combination_id='0' ORDER BY effective_date DESC LIMIT 1");
        if (c3 != null) {
            if (c3.moveToFirst()) {
                do {

                    String ProductId = c3.getString(0);
                    EffectiveDate = c3.getString(1);

                    Log.e("product_name","product_id1+++"+ProductId);

                    Cursor c = db.rawQuery("SELECT PC.product_id, PC.min_quantity, PC.price, PC.effective_date FROM product_combinations PC where PC.effective_date >='"+EffectiveDate+"' and PC.product_id ='"+ProductId+"' and combination_id='0'");
                    int count_size = c.getCount();
                    int count =1;
                    int count3 =1;
                    if (c != null) {
                        if (c.moveToFirst()) {
                            do {

                                String product_id2 = c.getString(0);
                                String min_quantity2 = String.valueOf(c.getDouble(1));
                                String price2 = String.valueOf(c.getDouble(2));
                                String EffectiveDate2 = c.getString(3);

                                Log.e("product_name","product_id2--"+product_id2);

                                String product_name2="";
                                Cursor c5 = db.rawQuery("SELECT product_name FROM products where product_id='"+product_id2+"'");

                                if (c5 != null)
                                {
                                    if (c5.moveToFirst())
                                    {
                                        do {
                                            product_name2 = c5.getString(0);


                                            Log.e("product_name","product_name"+product_name2);
                                            Log.e("min_quantity ","min_quantity: "+min_quantity2);
                                            Log.e("price ","price: "+price2);

                                            if(count_size==1)
                                            {

                                                LinearLayout lay1 = (LinearLayout)view2.findViewById(R.id.layout100);
                                                lay1.setVisibility(View.VISIBLE);
                                                LinearLayout lay2 = (LinearLayout)view2.findViewById(R.id.layout200);
                                                lay2.setVisibility(View.GONE);
                                                LinearLayout lay3 = (LinearLayout)view2.findViewById(R.id.layout300);
                                                lay3.setVisibility(View.GONE);

                                                TextView txtProductName = (TextView)view2.findViewById(R.id.txtProductName);
                                                TextView txtQuantity = (TextView)view2.findViewById(R.id.txtQuantity);
                                                TextView txtPrice = (TextView)view2.findViewById(R.id.txtPrice);

                                                txtProductName.setText(product_name2);
                                                txtQuantity.setText(min_quantity2);
                                                txtPrice.setText(price2);


                                            }

                                            if(count_size==2)
                                            {
                                                LinearLayout lay1 = (LinearLayout)view2.findViewById(R.id.layout100);
                                                lay1.setVisibility(View.GONE);

                                                LinearLayout lay2 = (LinearLayout)view2.findViewById(R.id.layout200);
                                                lay2.setVisibility(View.VISIBLE);

                                                LinearLayout lay3 = (LinearLayout)view2.findViewById(R.id.layout300);
                                                lay3.setVisibility(View.GONE);

                                                TextView txtProductName = (TextView)view2.findViewById(R.id.txtProductName2);
                                                TextView txtQuantity1 = (TextView)view2.findViewById(R.id.txtQuantity1);
                                                TextView txtPrice1 = (TextView)view2.findViewById(R.id.txtPrice1);


                                                TextView txtQuantity2 = (TextView)view2.findViewById(R.id.txtQuantity2);
                                                TextView txtPrice2 = (TextView)view2.findViewById(R.id.txtPrice2);

                                                txtProductName.setText(product_name2);

                                                if(count ==1)
                                                {
                                                    txtQuantity1.setText(min_quantity2);
                                                    txtPrice1.setText(price2);
                                                }

                                                if(count ==2)
                                                {
                                                    txtQuantity2.setText(min_quantity2);
                                                    txtPrice2.setText(price2);
                                                }



                                               /* Log.e("product_name","product_name"+product_name2);
                                                Log.e("min_quantity ","min_quantity: "+min_quantity2);
                                                Log.e("price ","price: "+price2);*/

                                                count=count+1;
                                            }


                                            if(count_size==3)
                                            {
                                                LinearLayout lay1 = (LinearLayout)view2.findViewById(R.id.layout100);
                                                lay1.setVisibility(View.GONE);

                                                LinearLayout lay2 = (LinearLayout)view2.findViewById(R.id.layout200);
                                                lay2.setVisibility(View.GONE);

                                                LinearLayout lay3 = (LinearLayout)view2.findViewById(R.id.layout300);
                                                lay3.setVisibility(View.VISIBLE);

                                                TextView txtProductName = (TextView)view2.findViewById(R.id.txtProductName3);

                                                TextView txtQuantity31 = (TextView)view2.findViewById(R.id.txtQuantity31);
                                                TextView txtPrice31 = (TextView)view2.findViewById(R.id.txtPrice31);


                                                TextView txtQuantity32 = (TextView)view2.findViewById(R.id.txtQuantity32);
                                                TextView txtPrice32 = (TextView)view2.findViewById(R.id.txtPrice32);

                                                TextView txtQuantity33 = (TextView)view2.findViewById(R.id.txtQuantity33);
                                                TextView txtPrice33 = (TextView)view2.findViewById(R.id.txtPrice33);

                                                txtProductName.setText(product_name2);

                                                if(count3 ==1)
                                                {
                                                    txtQuantity31.setText(min_quantity2);
                                                    txtPrice31.setText(price2);
                                                }

                                                if(count3 ==2)
                                                {
                                                    txtQuantity32.setText(min_quantity2);
                                                    txtPrice32.setText(price2);
                                                }
                                                if(count3 ==3)
                                                {
                                                    txtQuantity33.setText(min_quantity2);
                                                    txtPrice33.setText(price2);
                                                }


                                               /* Log.e("product_name","product_name"+product_name2);
                                                Log.e("min_quantity ","min_quantity: "+min_quantity2);
                                                Log.e("price ","price: "+price2);*/

                                                count3=count3+1;
                                            }

                                        } while (c5.moveToNext());
                                    }
                                }




                            } while (c.moveToNext());
                        }
                    }

                } while (c3.moveToNext());
            }
        }

        c3.close();

       /* Log.e("-------- target XXXXXXXXXXXXX", ""+mapContent.get("target"));

        txtTarget.setText( mapContent.get("target"));
        txtAchieve.setText( mapContent.get("achieve"));
        txtStamp.setText( mapContent.get("stamp"));*/


        return view2;
    }


}
