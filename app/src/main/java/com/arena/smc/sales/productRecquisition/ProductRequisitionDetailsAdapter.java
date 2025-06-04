package com.arena.smc.sales.productRecquisition;

import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.arena.smc.sales.DBHelper;
import com.arena.smc.sales.DatabaseHandler;
import com.arena.smc.sales.R;

import java.io.Serializable;
import java.util.ArrayList;

public class ProductRequisitionDetailsAdapter extends RecyclerView.Adapter<ProductRequisitionDetailsAdapter.ViewHolder> {

    Context context;
    ArrayList<ProductRequisitionModel.ProductDetails> list=new ArrayList<>();

    DatabaseHandler dbHelper;
    public ProductRequisitionDetailsAdapter(Context context, ArrayList<ProductRequisitionModel.ProductDetails> list, DatabaseHandler dbHelper) {
        this.context = context;
        this.list = list;
        this.dbHelper=dbHelper;
    }

    @NonNull
    @Override
    public ProductRequisitionDetailsAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
         View view= LayoutInflater.from(context).inflate(R.layout.p_r_details_child,parent,false);

         return  new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductRequisitionDetailsAdapter.ViewHolder holder, int position) {


        holder.productName.setText(getProductName(list.get(position).getProduct_id()));
        holder.qty.setText(list.get(position).getChallan_quantity());

    }
    private String getProductName(String bonus_product_id) {
        String productQuery = "SELECT product_id,product_name FROM  products WHERE product_id='" + bonus_product_id + "' limit 1";
        Cursor cursor = dbHelper.rawQuery(productQuery, "productQuery");
        cursor.moveToFirst();
        if (cursor != null && cursor.getCount() > 0) {
            return cursor.getString(1);
        }

        return "unDefine";
    }
    @Override
    public int getItemCount() {
        return list.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        TextView  productName, qty;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            productName=itemView.findViewById(R.id.name);
            qty=itemView.findViewById(R.id.qty);
        }
    }
}
