package com.arena.print;

import android.app.Activity;
import android.content.Context;
import android.database.Cursor;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.arena.smc.sales.DatabaseHandler;
import com.arena.smc.sales.R;
import com.arena.smc.util.ParentActivity;
import com.arena.smc.util.TempData;

import java.util.ArrayList;
import java.util.HashMap;

public class PrintUnitRecyclerAdapter extends RecyclerView.Adapter<PrintUnitRecyclerAdapter.SingleItemRowHolder> {

    private ArrayList<HashMap<String,String>>  itemsList;
    private Context mContext;
    DatabaseHandler db;
    TextView vat_cal_bonus;
    Double allvat = 0.0 ;


    public PrintUnitRecyclerAdapter(Context context, ArrayList<HashMap<String,String>> itemsList, DatabaseHandler db) {
        Log.e("PrintRecyclerAdapter", TempData.INVOICE_DETAILS.size()+"");
        this.itemsList = itemsList;
        this.mContext = context;
        this.db = db;
        this.allvat = 0.00;

        vat_cal_bonus = ((Activity) context).findViewById(R.id.vat_cal_bonus);


    }

    @Override
    public SingleItemRowHolder onCreateViewHolder(ViewGroup viewGroup, int i) {
        View v = LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.print_item_unit, null);
        SingleItemRowHolder mh = new SingleItemRowHolder(v);
        return mh;
    }

    @Override
    public void onBindViewHolder(SingleItemRowHolder holder, int i) {

        String price = String.valueOf(roundTwoDecimals(Double.parseDouble(itemsList.get(i).get("price"))));
        Double qty = Double.parseDouble(ConvertDisToBonusMeasurement(itemsList.get(i).get("product_id"),itemsList.get(i).get("quantity"),itemsList.get(i).get("unit_id")));
        Double vat =0.0;
        if (!itemsList.get(i).get("vat").equalsIgnoreCase("null")){
            vat =  Double.parseDouble(itemsList.get(i).get("vat"));
        }
        Double total_price = Double.parseDouble(itemsList.get(i).get("price")) * qty;

        String total_vat = String.valueOf(roundTwoDecimals(calculateVat(vat,total_price)));

        allvat+=calculateVat(vat,total_price);

                    vat_cal_bonus.setText("VAT: "+roundTwoDecimals(allvat));



            holder.itemName.setText(itemsList.get(i).get("product_display_name")+"("+itemsList.get(i).get("unit_title")+")");

            holder.vat.setText(itemsList.get(i).get("vat"));

            if (holder.vat.getText().toString().trim().equalsIgnoreCase("null"))
                holder.vat.setText("0");
                holder.price.setText(price);
                holder.qty.setText(itemsList.get(i).get("quantity"));
                holder.total.setText(total_vat);
                //holder.unit.setText(itemsList.get(i).get("unit_title"));

        Log.e("Unit",itemsList.get(i).get("unit_title")+" ");
    }

    @Override
    public int getItemCount() {
        return itemsList.size();
    }

    public class SingleItemRowHolder extends RecyclerView.ViewHolder {

        protected TextView itemName;
        protected TextView vat;
        protected TextView price;
        protected TextView qty;
        protected TextView total;
        protected TextView unit;

        public SingleItemRowHolder(View view) {

            super(view);

            this.itemName = (TextView) view.findViewById(R.id.itemName);
            this.vat = (TextView) view.findViewById(R.id.vat);
            this.price = (TextView) view.findViewById(R.id.price);
            this.qty = (TextView) view.findViewById(R.id.qty);
            this.total = (TextView) view.findViewById(R.id.total);
            this.unit = (TextView) view.findViewById(R.id.unit);

        }

    }

    public String roundTwoDecimals(double d) {

        Log.e("Double:", String.valueOf(d));
        Log.e("Modulus:", String.valueOf(d % 1));
        return String.format("%.2f", d);
    }

    private String ConvertDisToBonusMeasurement(String product_id, String quantity, String measurement_unit_id) {
        if (measurement_unit_id == null || measurement_unit_id.equalsIgnoreCase("null")) {
            return quantity;
        }

        Double quantityd = Double.parseDouble(quantity);
        Double measurement_unit_idd = Double.parseDouble(measurement_unit_id);


        Cursor cursor = db.rawQuery("select \n" +
                "\tROUND(((case when ud.qty_in_base is null then 1 else ud.qty_in_base end)*" + quantityd + "),0)\n" +
                "from \n" +
                "unit_details ud\n" +
                "where \n" +
                "\tud.product_id=" + product_id + "\n" +
                " and ud.measurement_unit_id="+measurement_unit_id+ "\n" +
                "limit 1");
        Log.e("ConvertCursor", "select \n" +
                "\tROUND(((case when ud.qty_in_base is null then 1 else ud.qty_in_base end)*" + quantityd + "),0)\n" +
                "from \n" +
                "unit_details ud\n" +
                "where \n" +
                "\tud.product_id=" + product_id + "\n" +
                " and ud.measurement_unit_id="+measurement_unit_id+ "\n" +
                "limit 1");
        cursor.moveToFirst();

        if (cursor.getCount() > 0 && cursor != null) {

            quantityd = cursor.getDouble(0);


        }
        return quantityd + "";


    }

    private Double calculateVat(Double vatvalues,Double product_price) {

        vatvalues = vatvalues + 100;
        Double vatprice = product_price - product_price * 100 / vatvalues;
        Log.e("product_pricea",vatprice+" "+product_price+" "+vatvalues);
        return vatprice;
    }

}
