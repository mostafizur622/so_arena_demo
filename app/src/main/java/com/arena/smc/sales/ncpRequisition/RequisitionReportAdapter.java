package com.arena.smc.sales.ncpRequisition;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.arena.smc.sales.R;

import java.util.ArrayList;

public class RequisitionReportAdapter extends RecyclerView.Adapter<RequisitionReportAdapter.ViewHolder> {
    ArrayList<RequisitionReportModel> arrayList=new ArrayList<>();

    public RequisitionReportAdapter(ArrayList<RequisitionReportModel> arrayList) {
        this.arrayList = arrayList;
    }

    @NonNull
    @Override
    public RequisitionReportAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view= LayoutInflater.from(parent.getContext()).inflate(R.layout.requisition_report_child,parent,false);

        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RequisitionReportAdapter.ViewHolder holder, int position) {
        holder.outlet.setText(arrayList.get(position).getOutlet());
        holder.productName.setText(arrayList.get(position).getProduct_name());
        holder.collection_qty.setText(arrayList.get(position).getCollection_qty());
        holder.issue_qty.setText(arrayList.get(position).getIssue_qty());

    }

    @Override
    public int getItemCount() {
        return arrayList.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {

        TextView outlet,productName,collection_qty,issue_qty;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);

            outlet=itemView.findViewById(R.id.outlet);
            productName=itemView.findViewById(R.id.product_name);
            collection_qty=itemView.findViewById(R.id.collection_qty);
            issue_qty=itemView.findViewById(R.id.issue_qty);
        }
    }
}
