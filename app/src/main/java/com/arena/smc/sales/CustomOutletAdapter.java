package com.arena.smc.sales;
  
import java.util.ArrayList;
import java.util.HashMap;

import android.app.Activity;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.RadioButton;
import android.widget.TextView;

public class CustomOutletAdapter extends BaseAdapter {
    
    private Activity activity;
    private ArrayList<HashMap<String, String>> data;
    private static LayoutInflater inflater=null; 
    String  ItemName;
    int selectedLocation=-1;
    
    
    public CustomOutletAdapter(Activity a, ArrayList<HashMap<String, String>> d) {
        activity = a;
        data=d;
        inflater = (LayoutInflater)activity.getSystemService(Context.LAYOUT_INFLATER_SERVICE);  
    }

    @Override
	public int getCount() {
        return data.size();
    }

    @Override
	public Object getItem(int position) {
        return position;
    }

    @Override
	public long getItemId(int position) {
        return position;
    }
    
    public void setSelectedLocation(int position)
    {
    	selectedLocation = position;
    }
    
    @Override
	public View getView(int position, View convertView, ViewGroup parent) 
    {
      //  View vi=convertView; 
      //  if(convertView==null)
    	

		/*rmap.put("product_id", _product_id);
		rmap.put("product_name", _product_name);
		rmap.put("quantity", _quantity);
		rmap.put("batch_no", _batch_no);
		rmap.put("product_id", _unit);*/
		
        View vi = inflater.inflate(R.layout.so_product_return_row, null);

        TextView productNameTv = (TextView)vi.findViewById(R.id.productNameTv);  // title  
        TextView batchNoTv = (TextView)vi.findViewById(R.id.batchNoTv);  // title  
        TextView unitTv = (TextView)vi.findViewById(R.id.unitTv);  // title  
        TextView qtyTv = (TextView)vi.findViewById(R.id.qtyTv);  // title  
        
         
        final RadioButton radioBox = (RadioButton)vi.findViewById(R.id.ItemRadioButton); 
      
        if(position !=selectedLocation)
        radioBox.setChecked(false);
         
        HashMap<String, String> map = new HashMap<String, String>();
        map = data.get(position);
          
        // Setting all values in listview
       // DataServicePackName = map.get("PackName"); 
//        ItemName = map.get("ItemName"); //Description
        productNameTv.setText(map.get("product_name")); 
        batchNoTv.setText(map.get("batch_no")); 
        unitTv.setText(map.get("unit")); 
        qtyTv.setText(map.get("quantity")); 
       
        
       
        
        if(selectedLocation==position)
        	radioBox.setChecked(true);
        

       
        
        
    /*    // hide last rowed radio
        if(position==getCount()-1)
        	radioBox.setVisibility(View.INVISIBLE);
     */    
        final int location = position;
        radioBox.setOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View v) { 
  
				selectedLocation = location;
				CustomOutletAdapter.this.notifyDataSetChanged();  
			}
		});
 
        return vi;
    } 
}
