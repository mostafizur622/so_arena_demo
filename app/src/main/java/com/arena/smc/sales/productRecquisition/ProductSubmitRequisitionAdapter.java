package com.arena.smc.sales.productRecquisition;

import static com.arena.smc.sales.ncpRequisition.NcpRequisition.isSearchByCategory;
import static com.arena.smc.sales.productRecquisition.ProductRequisition.isSearchByCategoryInPR;

import android.app.DatePickerDialog;
import android.content.Context;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.CheckBox;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.Filter;
import android.widget.Filterable;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.arena.smc.sales.R;
import com.arena.smc.sales.ncpRequisition.NcpRequisitionModel;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class ProductSubmitRequisitionAdapter extends RecyclerView.Adapter<ProductSubmitRequisitionAdapter.RouteViewHolder> implements Filterable {

    private List<NcpRequisitionModel> productList;
    private Context context;
    private List<NcpRequisitionModel> originalList;
    private int year1;
    private int month1;
    private int day1;
    private String selectedCategoryIdPS;  // Store the selected category ID
    public ProductSubmitRequisitionAdapter(Context context, List<NcpRequisitionModel> productList) {
        this.context = context;
        this.productList = productList;
        this.originalList = new ArrayList<>(productList);
    }

    @NonNull
    @Override
    public RouteViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.req_product_item, parent, false);
        return new RouteViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RouteViewHolder holder, int position) {
        NcpRequisitionModel product = productList.get(position);
        holder.productName.setText(product.getProductName());
        if (holder.quantityWatcher != null) {
            holder.quantity.removeTextChangedListener(holder.quantityWatcher);
        }
        if (holder.batchWatcher != null) {
            holder.batchNumber.removeTextChangedListener(holder.batchWatcher);
        }
        holder.quantityWatcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                product.setQuantity(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        };
        holder.batchWatcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                product.setBatchNumber(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {
                notifyItemChanged(position);
            }
        };

        holder.quantity.addTextChangedListener(holder.quantityWatcher);
        holder.batchNumber.addTextChangedListener(holder.batchWatcher);
        holder.checkBox.setOnCheckedChangeListener(null);
        holder.checkBox.setChecked(product.isFlag());
        holder.checkBox.setOnCheckedChangeListener((buttonView, isChecked) -> {
            product.setFlag(isChecked);

            if (isChecked) {
                holder.quantity.setVisibility(View.VISIBLE);
               // holder.batchNumber.setVisibility(View.VISIBLE);
                //holder.expiredDate.setVisibility(View.VISIBLE);
                holder.quantity.setText(product.getQuantity() != null ? product.getQuantity() : "");
                holder.batchNumber.setText(product.getBatchNumber() != null ? product.getBatchNumber() : "");
                holder.quantity.requestFocus();  // Ensure the EditText is ready for input
                holder.productName.setMaxLines(1);
                // Open the keyboard
                InputMethodManager imm = (InputMethodManager) context.getSystemService(Context.INPUT_METHOD_SERVICE);
                imm.showSoftInput(holder.quantity, InputMethodManager.SHOW_IMPLICIT);
              //  imm.showSoftInput(holder.batchNumber, InputMethodManager.SHOW_IMPLICIT);
            } else {
                holder.quantity.setVisibility(View.INVISIBLE);
               // holder.batchNumber.setVisibility(View.GONE);
               // holder.expiredDate.setVisibility(View.GONE);
                holder.quantity.setText("");
               // holder.batchNumber.setText("");
                product.setQuantity("");
               // product.setBatchNumber("");
            }
        });
        holder.quantity.setVisibility(product.isFlag() ? View.VISIBLE : View.INVISIBLE);
       // holder.batchNumber.setVisibility(product.isFlag() ? View.VISIBLE : View.GONE);
       // holder.expiredDate.setVisibility(product.isFlag() ? View.VISIBLE : View.GONE);
        holder.quantity.setText(product.getQuantity());
       // holder.batchNumber.setText(product.getBatchNumber());
       // holder.expiredDate.setText(product.getExpireDate());

        holder.expiredDate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                final Calendar c = Calendar.getInstance();
                year1  = c.get(Calendar.YEAR);
                month1 = c.get(Calendar.MONTH);
                day1   = c.get(Calendar.DAY_OF_MONTH);


                Log.e("Called", "Date Picker!");
                // Directly use OnDateSetListener inside onClick
                new DatePickerDialog(context, new DatePickerDialog.OnDateSetListener() {
                    @Override
                    public void onDateSet(DatePicker view, int selectedYear, int selectedMonth, int selectedDay) {
                        String day = "", month = "", MONTH = "";

                        // Format the selected day and month
                        if (selectedDay < 10) day = "0" + selectedDay;
                        else day = String.valueOf(selectedDay);

                        if (selectedMonth + 1 < 10) month = "0" + (selectedMonth + 1);
                        else month = String.valueOf(selectedMonth + 1);

                        Log.e("day", "Day: " + day);
                        Log.e("month", "Month: " + month);

                        // Get month abbreviation
                        switch (month) {
                            case "01": MONTH = "Jan"; break;
                            case "02": MONTH = "Feb"; break;
                            case "03": MONTH = "Mar"; break;
                            case "04": MONTH = "Apr"; break;
                            case "05": MONTH = "May"; break;
                            case "06": MONTH = "Jun"; break;
                            case "07": MONTH = "Jul"; break;
                            case "08": MONTH = "Aug"; break;
                            case "09": MONTH = "Sep"; break;
                            case "10": MONTH = "Oct"; break;
                            case "11": MONTH = "Nov"; break;
                            case "12": MONTH = "Dec"; break;
                        }

                        // Format date as "MMM-yy"
                        String date = MONTH + "-" + String.valueOf(selectedYear).substring(2, 4);
                        Log.e("SelectDate",date);

                        product.setExpireDate(date);
                        holder.expiredDate.setText(date);
                        holder.expiredDate.setVisibility(View.VISIBLE);

                        // Notify adapter that data has changed
                      //  notifyDataSetChanged();
                    }
                }, year1, month1, day1).show();
            }
        });
    }
    @Override
    public int getItemCount() {
        return productList.size();
    }

    @Override
    public Filter getFilter() {
        return new Filter() {
            @Override
            protected FilterResults performFiltering(CharSequence constraint) {
                FilterResults results = new FilterResults();
                List<NcpRequisitionModel> filteredList = new ArrayList<>();

                if (constraint == null || constraint.length() == 0) {
                    // If the search is cleared, show the original list
                    if (selectedCategoryIdPS.equals("00")){
                        filteredList.addAll(originalList);
                    }else {
                        for (NcpRequisitionModel item : originalList) {
                            boolean matchesCategoryIdAndProductName = (item.getCategoryID().equals(selectedCategoryIdPS) && item.getProductName().toLowerCase().contains(constraint.toString().toLowerCase().trim()));
                            if (matchesCategoryIdAndProductName) {
                                filteredList.add(item);
                            }
                        }
                    }

                } else {
                    // Perform search filtering
                    String filterPattern = constraint.toString().toLowerCase().trim();

                    if(isSearchByCategoryInPR){
                        Log.e("dfdf","yes");
                        Log.e("selectedCategoryId",selectedCategoryIdPS);
                        // If search is by category
                        for (NcpRequisitionModel item : originalList) {
                            boolean matchesCategory = (selectedCategoryIdPS == null || item.getCategoryID().equals(selectedCategoryIdPS));
							if (selectedCategoryIdPS.equals("00")){
								filteredList.add(item);
							}else {
								if (matchesCategory) {
									filteredList.add(item);
								}
							}
                        }
                    }else {
                        for (NcpRequisitionModel item : originalList) {
                            if (item.getProductName().toLowerCase().contains(filterPattern)&&selectedCategoryIdPS.equals("00")){
                                filteredList.add(item);
                            }else {
                                if (item.getProductName().toLowerCase().contains(filterPattern) && item.getCategoryID().equals(selectedCategoryIdPS)) {
                                    filteredList.add(item);
                                }
                            }

                        }
                    }

                }

                // Save the results
                results.values = filteredList;
                results.count = filteredList.size();
                return results;
            }

            @Override
            protected void publishResults(CharSequence constraint, FilterResults results) {
                // Clear the current list and add the filtered data
                productList.clear();
                if (results.values != null) {
                    productList.addAll((List<NcpRequisitionModel>) results.values);
                }
                notifyDataSetChanged();
            }
        };
    }
    public void setSelectedCategoryId(String categoryId) {
        this.selectedCategoryIdPS = categoryId;
        isSearchByCategoryInPR = true; // Flag search mode as category-based
        getFilter().filter(categoryId);  // Trigger the filter with the selected category
    }
    public List<NcpRequisitionModel> getCheckedProduct() {
        List<NcpRequisitionModel> selectedProductDetails = new ArrayList<>();
        for (NcpRequisitionModel product : originalList) {
            if (product.isFlag()) { // Only selected products
                selectedProductDetails.add(product); // Add the product to the list
            }
        }
        return selectedProductDetails;
    }

    public static class RouteViewHolder extends RecyclerView.ViewHolder {
        TextView productName,expiredDate;
        CheckBox checkBox;
        EditText quantity,batchNumber;
        TextWatcher quantityWatcher,batchWatcher;
        public RouteViewHolder(View itemView) {
            super(itemView);
            productName = itemView.findViewById(R.id.product_name);
            checkBox = itemView.findViewById(R.id.checkbox);
            quantity = itemView.findViewById(R.id.quantity);
            batchNumber = itemView.findViewById(R.id.batchNumber);
            expiredDate = itemView.findViewById(R.id.expiredDate);
        }
    }
}