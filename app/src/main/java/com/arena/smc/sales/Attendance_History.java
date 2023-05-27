package com.arena.smc.sales;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import com.arena.smc.util.ParentActivity;

public class Attendance_History extends ParentActivity implements View.OnClickListener{
    private Button btnBack, btnHome;
    TextView HeaderTitleTv, CodeNoTv;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_attendance_history);


        HeaderTitleTv = (TextView)findViewById(R.id.txtTitleName);
        CodeNoTv = (TextView)findViewById(R.id.txtSOCode);
        HeaderTitleTv.setText("SO Store Status");
        CodeNoTv.setText(getPreference("SO"));

        initiateButtons(btnBack, R.id.btn_back);
        initiateButtons(btnHome, R.id.btn_home);
    }

    @Override
    public void onClick(View v) {
        // TODO Auto-generated method stub
        if(v.getId()==R.id.btn_back)
        {

            Intent idd = new Intent(Attendance_History.this, MainActivity.class);
            startActivity(idd);
            finish();
        }

        else if(v.getId()==R.id.btn_home){
            Intent intent = new Intent(Attendance_History.this, MainActivity.class);
            startActivity(intent);
            finish();
        }



    }


    public void initiateButtons(Button btn, int id)
    {
        btn = (Button) findViewById(id);
        btn.setOnClickListener((View.OnClickListener) this);
    }
}