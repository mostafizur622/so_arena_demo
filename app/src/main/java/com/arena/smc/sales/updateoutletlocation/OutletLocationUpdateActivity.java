package com.arena.smc.sales.updateoutletlocation;

import android.app.Activity;
import android.content.Context;
import android.location.Location;
import android.os.Bundle;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.Button;
import android.widget.TextView;

import com.arena.smc.location.MyLocation;
import com.arena.smc.location.MyLocation.LocationResult;
import com.arena.smc.sales.R;

public class OutletLocationUpdateActivity extends Activity implements OnClickListener {

	private Context context;
	private TextView saveLocationTextView;
	private TextView currentLocationTextView;
	private Button updateGpsButton;
	private Location currentLocation;
	
	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		setContentView(R.layout.activity_outlet_location_update);
		this.context=this;
		saveLocationTextView=(TextView)findViewById(R.id.saveLocationTextView);
		currentLocationTextView=(TextView)findViewById(R.id.currentLocationTextView);
		updateGpsButton=(Button)findViewById(R.id.updateGpsButton);
		updateGpsButton.setOnClickListener(this);
		new MyLocation().getLocation(context, new LocationResult() {
			
			@Override
			public void gotLocation(Location location) {
				currentLocation=location;
				currentLocationTextView.setText("Current Location: "+location.getLatitude()+" , "+location.getLongitude());
			}
		});
	}

	@Override
	public void onClick(View view) {
		switch (view.getId()) {
		case R.id.updateGpsButton:
			
			break;
		default:
			break;
		}
		
	}

}
