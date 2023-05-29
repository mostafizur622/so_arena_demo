package com.arena.smc.sales;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.arena.smc.sales.R;
import com.arena.smc.util.ParentActivity;

import java.util.HashMap;

public class Attendance extends ParentActivity implements View.OnClickListener {

    TextView date,checkIntime,checkouttime;
    int attendance=0;
    Button attendance_btn,history;
    ImageView homeBtn,backBtn;
    TextView userIdTV,titleTV ;
    String checkout="";
    private Button btnBack, btnHome;
    TextView HeaderTitleTv, CodeNoTv;
    HashMap<String,String> map = new HashMap<>();
    DatabaseHandler db;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_attendance);
        db=new DatabaseHandler(this);
        date = findViewById(R.id.date);
        checkIntime = findViewById(R.id.checkIntime);
        history = findViewById(R.id.history);
        checkouttime = findViewById(R.id.checkouttime);
        attendance_btn = findViewById(R.id.attendance);

        HeaderTitleTv = (TextView)findViewById(R.id.txtTitleName);
        CodeNoTv = (TextView)findViewById(R.id.txtSOCode);
        HeaderTitleTv.setText("Attendance");
        CodeNoTv.setText(getPreference("SO"));

        initiateButtons(btnBack, R.id.btn_back);
        initiateButtons(btnHome, R.id.btn_home);

        attendance_btn.setOnClickListener(this);

        CheckAttendanceState();

        history.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(Attendance
                        .this,Attendance_History.class));
                finish();
            }
        });

    }

    private void CheckAttendanceState() {

        date.setText(getCurrentDate());
        map = getTodayAttendance("0");
        if (map.size()>0)
            if (map.get("in_out").equalsIgnoreCase("0")){
                attendance = 1;
                checkIntime.setText(map.get("time"));
                attendance_btn.setText("Check Out");

            }

        HashMap<String,String> out = getTodayAttendance("1");

        if (out.size()>0){
            attendance = 2;
            checkouttime.setText(out.get("time"));
        }

       /* if (attendance==2){
            attendance_btn.setEnabled(false);
        }*/
    }

    private HashMap<String,String> getTodayAttendance(String in_out) {

       Cursor c=  db.rawQuery("select * from attendance where in_out='"+in_out+"' and date='"+getCurrentDate()+"'");
       c.moveToFirst();

       HashMap<String,String> map = new HashMap<>();
       // map.put("status","false");
       if (c!=null && c.getCount()>0){

           map.put("in_out",c.getString(c.getColumnIndexOrThrow("in_out")));
           map.put("time",c.getString(c.getColumnIndexOrThrow("time")));
           map.put("date",c.getString(c.getColumnIndexOrThrow("date")));
          // map.put("status","true");

       }

       return map;
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        // TODO Auto-generated method stub
        if(keyCode==KeyEvent.KEYCODE_BACK)
        {
            Intent idd = new Intent(Attendance.this, SO_AccountActivity.class);
            startActivity(idd);
            finish();
            //return true;
        }
        return super.onKeyDown(keyCode, event);

    }

    @Override
    public void onClick(View v) {
        // TODO Auto-generated method stub
        if(v.getId()==R.id.btn_back)
        {

            Intent idd = new Intent(Attendance.this, SO_AccountActivity.class);
            startActivity(idd);
            finish();
        }

        else if(v.getId()==R.id.btn_home){
            Intent intent = new Intent(Attendance.this, MainActivity.class);
            startActivity(intent);
            finish();
        }else if(v.getId()==R.id.attendance){
            setAttandance();
        }



    }

    private void setAttandance() {
        String lat=""+new GPSTracker(getApplicationContext()).getLatitude();
        String lng=""+new GPSTracker(getApplicationContext()).getLongitude();

        HashMap<String,String> map = new HashMap<>();

        String attend = attendance+"";
        String date = getCurrentDate();
        if (attendance==2)
            attend = "1";
        map.put("date",date);
        map.put("time",getCurrentTimeAMPM());
        map.put("in_out",attend);
        map.put("lat",lat);
        map.put("lan",lng);
        map.put("is_push","0");

        db.deleteattendaceData(date);
        if (attendance==2){
            db.UpdateTableAttdance(map,"attendance","in_out","1",date);
        }else
        db.InsertTable(map,"attendance");

        if (attendance==0)
        Toast.makeText(this,"Successfully Checked IN",Toast.LENGTH_LONG).show();
        else
        Toast.makeText(this,"Successfully Checked Out",Toast.LENGTH_LONG).show();
        CheckAttendanceState();





    }


    public void initiateButtons(Button btn, int id)
    {
        btn = (Button) findViewById(id);
        btn.setOnClickListener((View.OnClickListener) this);
    }
}