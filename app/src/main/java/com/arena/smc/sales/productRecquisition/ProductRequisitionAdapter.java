package com.arena.smc.sales.productRecquisition;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.arena.smc.sales.R;

import java.io.Serializable;
import java.util.ArrayList;

public class ProductRequisitionAdapter extends RecyclerView.Adapter<ProductRequisitionAdapter.ViewHolder> {

    Context context;
    ArrayList<ProductRequisitionModel> list=new ArrayList<>();

    public ProductRequisitionAdapter(Context context, ArrayList<ProductRequisitionModel> list) {
        this.context = context;
        this.list = list;
    }

    @NonNull
    @Override
    public ProductRequisitionAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
         View view= LayoutInflater.from(context).inflate(R.layout.product_req_child,parent,false);

         return  new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductRequisitionAdapter.ViewHolder holder, int position) {


        holder.req_date.setText(list.get(position).getRequisition_no());
        holder.req_no.setText(list.get(position).getRequisition_date());
        //holder.status.setText(list.get(position).getStatus());

        if (list.get(position).getStatus().equals("1")){
            holder.status.setText("Pending");
            holder.copyL.setVisibility(View.GONE);
            holder.status.setTextColor(Color.parseColor("#D60000"));
        }
        if (list.get(position).getStatus().equals("2")){
            holder.status.setText("Receive");
            holder.editL.setVisibility(View.GONE);
            holder.status.setTextColor(Color.parseColor("#00BD00"));
//            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
//                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.MATCH_PARENT);
//            params.weight = 1.2f;
//            holder.details.setLayoutParams(params);
//            holder.copy.setLayoutParams(params);

        }
        if (list.get(position).getStatus().equals("3")){
            holder.status.setText("Cancel");
            holder.status.setTextColor(Color.parseColor("#D60000"));
            holder.edit.setVisibility(View.INVISIBLE);
            holder.copyL.setVisibility(View.GONE);
        }

        holder.details.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(context, ProductRequisitionDetails.class);
                Bundle bundle = new Bundle();
                bundle.putSerializable("requisition_details", (Serializable) list.get(position).getRequisition_details());
                intent.putExtras(bundle);
                context.startActivity(intent);
            }
        });

        holder.edit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(context, ProductRequisitionEditCopy.class);
                Bundle bundle = new Bundle();
                bundle.putString("flag","1");
                bundle.putString("from","Edit");
                bundle.putString("reqNumber",list.get(position).getRequisition_no());
                bundle.putString("reqDate",list.get(position).getRequisition_date());
                bundle.putSerializable("requisition_details", (Serializable) list.get(position).getRequisition_details());
                intent.putExtras(bundle);
                context.startActivity(intent);
            }
        });

        holder.copy.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(context, ProductRequisitionEditCopy.class);
                Bundle bundle = new Bundle();
                bundle.putString("flag","2");
                bundle.putString("from","Copy");
                bundle.putString("reqNumber",list.get(position).getRequisition_no());
                bundle.putString("reqDate",list.get(position).getRequisition_date());
                bundle.putSerializable("requisition_details", (Serializable) list.get(position).getRequisition_details());
                intent.putExtras(bundle);
                context.startActivity(intent);
            }
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        TextView sl, req_no, req_date, status;
        ImageView details,edit,copy;
        LinearLayout copyL,editL;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
           // sl=itemView.findViewById(R.id.req_no);
            req_no=itemView.findViewById(R.id.req_no);
            req_date=itemView.findViewById(R.id.req_date);
            status=itemView.findViewById(R.id.status);
            details=itemView.findViewById(R.id.view);
            edit=itemView.findViewById(R.id.edit);
            copy=itemView.findViewById(R.id.copy);
            copyL=itemView.findViewById(R.id.copyL);
            editL=itemView.findViewById(R.id.editL);
        }
    }
}
