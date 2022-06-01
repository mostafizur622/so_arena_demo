package com.arena.smc.sales;

import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.database.Cursor;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.AsyncTask;
import android.os.Bundle;
import android.telephony.TelephonyManager;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import com.arena.smc.util.ParentActivity;
import com.arena.smc.util.TempData;
import com.arena.smc.util.URL;

import org.json.JSONObject;

import java.util.HashMap;

/**
 * Created by User on 3/27/2018.
 */

public class ChangePasswordActivity extends ParentActivity implements View.OnClickListener {

    TextView loadingName, CodeTv,PasswordTv;
    Button buttonChange,btnLogout;
    EditText ConfirmPasswordEd, PasswordOldEd, PasswordNewEd;
    TelephonyManager telephonyManager;
    String MAC_Number;
    private Button btnBack, btnHome;
    TextView HeaderTitleTv, CodeNoTv;
    URL URL;
    String response="";
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setContentView(R.layout.change_password);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        URL = new URL(this);
        MAC_Number = getPreference("mac_number");

        DisplayMetrics dm = new DisplayMetrics();
        getWindowManager().getDefaultDisplay().getMetrics(dm);
        int width=dm.widthPixels/20;


        LinearLayout layout = (LinearLayout)findViewById(R.id.layoutBg);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.MATCH_PARENT);
        params.setMargins(width, 0, width, 0);
        layout.setLayoutParams(params);



        Button btn_home=(Button)findViewById(R.id.btn_home);
        Button btn_back=(Button)findViewById(R.id.btn_back);
        btn_home.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View v) {
                // TODO Auto-generated method stub
                startActivity(new Intent(ChangePasswordActivity.this,MainActivity.class));
                finish();
            }
        });

        btn_back.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View v) {
                // TODO Auto-generated method stub
                startActivity(new Intent(ChangePasswordActivity.this,SO_AccountActivity.class));
                finish();

            }
        });


        btnLogout = (Button)findViewById(R.id.btnLogout);
        buttonChange = (Button)findViewById(R.id.buttonLogin);
        ConfirmPasswordEd = (EditText)findViewById(R.id.editTextConfirmPassword);
        PasswordOldEd = (EditText)findViewById(R.id.editTextOldPass);
        PasswordNewEd = (EditText)findViewById(R.id.editTextNewPass);
        loadingName = (TextView)findViewById(R.id.loadingName);
        CodeTv = (TextView)findViewById(R.id.UserCodeTextView);
        PasswordTv = (TextView)findViewById(R.id.PassTextView);

        TextView txtUser=(TextView)findViewById(R.id.txtUser);
        txtUser.setText(getPreference("UserName"));

        HeaderTitleTv = (TextView)findViewById(R.id.txtTitleName);
        CodeNoTv = (TextView)findViewById(R.id.txtSOCode);

        HeaderTitleTv.setText("Change Password");
        CodeNoTv.setText("SO Code");



        buttonChange.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {


                if(PasswordOldEd.getText().toString().equals(""))
                {
                    Toast.makeText(ChangePasswordActivity.this, "Enter Old Password", Toast.LENGTH_LONG).show();
                }
                else if(PasswordNewEd.getText().toString().equals(""))
                {
                    Toast.makeText(ChangePasswordActivity.this, "Enter New Password", Toast.LENGTH_LONG).show();
                }
                else if(PasswordNewEd.getText().toString().length()<6)
                {
                    Toast.makeText(ChangePasswordActivity.this, "Enter 6 Characters", Toast.LENGTH_LONG).show();
                }
                else if(ConfirmPasswordEd.getText().toString().equals(""))
                {
                    Toast.makeText(ChangePasswordActivity.this, "Enter Confirm Password", Toast.LENGTH_LONG).show();
                }
                else if(!ConfirmPasswordEd.getText().toString().equals(PasswordNewEd.getText().toString()))
                {
                    Toast.makeText(ChangePasswordActivity.this, "Your Password is not match", Toast.LENGTH_LONG).show();
                }
                else {

                    if (isInternetOn()) {

                        new AsyncChangePassword_Table().execute();
                    } else {
                        Toast.makeText(getApplicationContext(), "No Internet Connection!", Toast.LENGTH_LONG).show();
                    }
                }
            }
        });
    }

    public void initiateButtons(Button btn, int id)
    {
        btn = (Button) findViewById(id);
        btn.setOnClickListener((View.OnClickListener) this);
    }
    @Override
    public void onClick(View view) {

        if(view.getId()==R.id.btn_back)
        {

            Intent idd = new Intent(ChangePasswordActivity.this, SO_AccountActivity.class);
            startActivity(idd);
            finish();
        }

        else if(view.getId()==R.id.btn_home){
            Intent intent = new Intent(ChangePasswordActivity.this, MainActivity.class);
            startActivity(intent);
            finish();
        }

    }


    class AsyncChangePassword_Table extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();

            pDialog = new ProgressDialog(ChangePasswordActivity.this);
            pDialog.setMessage(" Change Password.....");
            pDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            pDialog.setIndeterminate(false);
            pDialog.setCancelable(false);
            pDialog.show();
        }

        @Override
        protected String doInBackground(String... args) {

            try {
                String url= URL.ChangePassword;

                String MyJson = Json_Value.ChangePass_Json(getPreference("UserName"),PasswordOldEd.getEditableText().toString(),ConfirmPasswordEd.getEditableText().toString(),MAC_Number,getPreference("SO"));

                Log.e("MyJson:", "MyJson "+MyJson);
                response = JsonParse.makeServiceCall(url, MyJson);
                Log.e("ChangePass_Json:", "ChangePass_Json"+MyJson);

                Log.e("ChangePass_Json:", ""+response);



            } catch (Exception e) {
            }

            return null;
        }

        @Override
        protected void onPostExecute(String file_url) {

            runOnUiThread(new Runnable() {
                @Override
                public void run() {


                    try {

                        if (response != null) {

                            Log.e("response Change pass", response);
                            JSONObject jsonObj = new JSONObject(response);

                            JSONObject objson = jsonObj.getJSONObject("response");
                            if (objson.getString("status").equalsIgnoreCase("1")) {


                                AlertDialog alertDialog = new AlertDialog.Builder(ChangePasswordActivity.this).create();
//                                alertDialog.setTitle("Alert");
                                alertDialog.setMessage("Your Password has changed Successfully");
                                alertDialog.setButton(AlertDialog.BUTTON_NEUTRAL, "OK",
                                        new DialogInterface.OnClickListener() {
                                            public void onClick(DialogInterface dialog, int which) {

                                                Intent idn = new Intent(ChangePasswordActivity.this, LoginActivity.class);
                                                startActivity(idn);
                                                finish();
                                                dialog.dismiss();
                                            }
                                        });
                                alertDialog.show();

//                                Toast.makeText(getApplicationContext(), "Password Change Successfully", Toast.LENGTH_LONG);


                            } else {
                                Toast.makeText(getApplicationContext(), objson.getString("message"), Toast.LENGTH_LONG);
                            }

                        } else {
                            Log.e("ServiceHandler", "Couldn't get any data from the url");
                        }
                    } catch (Exception e) {/*Toast.makeText(getApplicationContext(), Constants.SERVER_MESSAGE, 1000).show();*/}
                }
            });
            pDialog.dismiss();
        }

    }

    public final boolean isInternetOn() {
        ConnectivityManager connec =  (ConnectivityManager)getSystemService(Context.CONNECTIVITY_SERVICE);
        if ( connec.getNetworkInfo(0).getState() == NetworkInfo.State.CONNECTED ||
                connec.getNetworkInfo(0).getState() == NetworkInfo.State.CONNECTING ||
                connec.getNetworkInfo(1).getState() == NetworkInfo.State.CONNECTING ||
                connec.getNetworkInfo(1).getState() == NetworkInfo.State.CONNECTED ) {
            return true;
        } else if ( connec.getNetworkInfo(0).getState() == NetworkInfo.State.DISCONNECTED ||  connec.getNetworkInfo(1).getState() == NetworkInfo.State.DISCONNECTED  ) {
            return false;
        }
        return false;
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        // TODO Auto-generated method stub
        if(keyCode==KeyEvent.KEYCODE_BACK)
        {
            Intent idd = new Intent(ChangePasswordActivity.this, SO_AccountActivity.class);
            startActivity(idd);
            finish();
            return true;
        }
        return super.onKeyDown(keyCode, event);

    }
}
