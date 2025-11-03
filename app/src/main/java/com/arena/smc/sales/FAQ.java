package com.arena.smc.sales;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.View;
import android.view.Window;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;

import com.arena.smc.util.ParentActivity;
import com.arena.smc.util.TempData;

import java.util.List;

/**
 * Created by User on 11/8/2017.
 */

public class FAQ extends ParentActivity implements View.OnClickListener {

    private ListView listView;
    private List<RowItem> rowItems;

    private Button btnBack, btnHome;
    TextView HeaderTitleTv, CodeNoTv;

    TextView Question1,Question2,Question3,Question4,Question5,Question6,Question7,Question8,Question9,Question10;
    TextView Question11,Question12,Question13,Question14,Question15,Question16,Question17,Question18,Question19,Question20;
    TextView Question21,Question22,Question23,Question24;
//    TextView Question25,Question26,Question27,Question28;

    TextView Answer1,Answer2,Answer3,Answer4,Answer5,Answer6,Answer7,Answer8,Answer9,Answer10;
    TextView Answer11,Answer12,Answer13,Answer14,Answer15,Answer16,Answer17,Answer18,Answer19,Answer20;
    TextView Answer21,Answer22,Answer23,Answer24;
//    TextView  Answer25,Answer26,Answer27,Answer28;

    String Distributor_Id="",RSO_Id="",RSO_Code="";
    public static final String MyPREFERENCES = "MyPrefs" ;
    SharedPreferences sharedpreferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setContentView(R.layout.faq);

        HeaderTitleTv = (TextView)findViewById(R.id.txtTitleName);
        CodeNoTv = (TextView)findViewById(R.id.txtSOCode);

        HeaderTitleTv.setText("FAQ");
        CodeNoTv.setText("SO Code");


		/*DisplayMetrics dm = new DisplayMetrics();
		getWindowManager().getDefaultDisplay().getMetrics(dm);
		int width=dm.widthPixels/20;*/

		/*LinearLayout layout = (LinearLayout)findViewById(R.id.layoutListview);
		LayoutParams params = new LayoutParams(LayoutParams.MATCH_PARENT,LayoutParams.MATCH_PARENT);
		params.setMargins(width, 0, width, 0);
		layout.setLayoutParams(params);*/

        Button btn_home=(Button)findViewById(R.id.btn_home);
        Button btn_back=(Button)findViewById(R.id.btn_back);
        btn_home.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View v) {
                // TODO Auto-generated method stub
                startActivity(new Intent(FAQ.this,MainActivity.class));
                finish();
            }
        });

        btn_back.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View v) {
                // TODO Auto-generated method stub
                startActivity(new Intent(FAQ.this,SO_AccountActivity.class));
                finish();

            }
        });






        TextView txtUser=(TextView)findViewById(R.id.txtUser);
        txtUser.setText(getPreference("UserName"));

        Question1=(TextView)findViewById(R.id.Question1);
        Question2=(TextView)findViewById(R.id.Question2);
        Question3=(TextView)findViewById(R.id.Question3);
        Question4=(TextView)findViewById(R.id.Question4);
        Question5=(TextView)findViewById(R.id.Question5);
        Question6=(TextView)findViewById(R.id.Question6);
        Question7=(TextView)findViewById(R.id.Question7);
        Question8=(TextView)findViewById(R.id.Question8);
        Question9=(TextView)findViewById(R.id.Question9);
        Question10=(TextView)findViewById(R.id.Question10);

        Question11=(TextView)findViewById(R.id.Question11);
        Question12=(TextView)findViewById(R.id.Question12);
        Question13=(TextView)findViewById(R.id.Question13);
        Question14=(TextView)findViewById(R.id.Question14);
        Question15=(TextView)findViewById(R.id.Question15);
        Question16=(TextView)findViewById(R.id.Question16);
        Question17=(TextView)findViewById(R.id.Question17);
        Question18=(TextView)findViewById(R.id.Question18);
        Question19=(TextView)findViewById(R.id.Question19);
        Question20=(TextView)findViewById(R.id.Question20);

        Question21=(TextView)findViewById(R.id.Question21);
        Question22=(TextView)findViewById(R.id.Question22);
        Question23=(TextView)findViewById(R.id.Question23);
        Question24=(TextView)findViewById(R.id.Question24);
       /* Question25=(TextView)findViewById(R.id.Question25);
        Question26=(TextView)findViewById(R.id.Question26);
        Question27=(TextView)findViewById(R.id.Question27);
        Question28=(TextView)findViewById(R.id.Question28);*/


        Answer1=(TextView)findViewById(R.id.Answer1);
        Answer2=(TextView)findViewById(R.id.Answer2);
        Answer3=(TextView)findViewById(R.id.Answer3);
        Answer4=(TextView)findViewById(R.id.Answer4);
        Answer5=(TextView)findViewById(R.id.Answer5);
        Answer6=(TextView)findViewById(R.id.Answer6);
        Answer7=(TextView)findViewById(R.id.Answer7);
        Answer8=(TextView)findViewById(R.id.Answer8);
        Answer9=(TextView)findViewById(R.id.Answer9);
        Answer10=(TextView)findViewById(R.id.Answer10);

        Answer11=(TextView)findViewById(R.id.Answer11);
        Answer12=(TextView)findViewById(R.id.Answer12);
        Answer13=(TextView)findViewById(R.id.Answer13);
        Answer14=(TextView)findViewById(R.id.Answer14);
        Answer15=(TextView)findViewById(R.id.Answer15);
        Answer16=(TextView)findViewById(R.id.Answer16);
        Answer17=(TextView)findViewById(R.id.Answer17);
        Answer18=(TextView)findViewById(R.id.Answer18);
        Answer19=(TextView)findViewById(R.id.Answer19);
        Answer20=(TextView)findViewById(R.id.Answer20);

        Answer21=(TextView)findViewById(R.id.Answer21);
        Answer22=(TextView)findViewById(R.id.Answer22);
        Answer23=(TextView)findViewById(R.id.Answer23);
        Answer24=(TextView)findViewById(R.id.Answer24);
        /*Answer25=(TextView)findViewById(R.id.Answer25);
        Answer26=(TextView)findViewById(R.id.Answer26);
        Answer27=(TextView)findViewById(R.id.Answer27);
        Answer28=(TextView)findViewById(R.id.Answer28);*/

        Question1.setText("1. অ্যাপ্লিকেশন  ইনস্টল  করব  কিভাবে");
        Answer1.setText("উত্তর: Web browser এ গিয়ে arenaphone.us/arena_e_sales   url টি লিখে প্রথমে ডাউনলোড করুন এবং তারপর ইনস্টল করুন");

        Question2.setText("2. অ্যাপ্লিকেশন  আনইনস্টল  করব  কিভাবে");
        Answer2.setText("উত্তর: Arena আইকনটি ধরে উপরে Delete Icon এ রাখলেই আন ইনস্টল হয়ে যাবে");

        Question3.setText("3.  কিভাবে লগ ইন করব");
        Answer3.setText("উত্তর: Arena Sales আইকনটি Click করলে User Name  & Password আসবে,সেটি Fill up করে Login এ Click করলেই Login হয়ে যাবে");

        Question4.setText("4. কোথায় চালান খুজে পাবে");
        Answer4.setText("উত্তর: SO Account Icon এ  গিয়ে Product Receive click করলেই চালান খুজে পাবেন");

        Question5.setText("5.  চালান কিভাবে পাব");
        Answer5.setText("উত্তর: SO Account Icon এ গিয়ে Receive Product এ যাইতে হবে ,এরপর Process এ চাপতে  হবে এবং Save করতে হবে");

        Question6.setText("6. গাড়ি বা ভ্যানে স্টক যোগ করব কিভাবে");
        Answer6.setText("উত্তর: SO Account Icon এ  গিয়ে Add vechile stock select করে Product select করে সংখ্যা ");

        Question7.setText("7. কিভাবে market তৈরী করব");
        Answer7.setText("উত্তর: SO Account Icon এ গিয়ে Create New Market  সব Field পূরণ করে Save দিলেই নতুন Market তৈরী হবে");

        Question8.setText("8. কিভাবে আউটলেট তৈরী করব");
        Answer8.setText("উত্তর: SO Account Icon গিয়ে Create New outlet এর সব Field পুরণ করে Save করলেই নতুন Outlet তৈরী হবে");

        Question9.setText("9. Market কিভাবে  edit করব");
        Answer9.setText("উত্তর: Other Icon গিয়ে Market Select করে Market List  এ যাইতে হবে এবং Edit করা যাবে");

        Question10.setText("10. Outlet কিভাবে  edit করব");
        Answer10.setText("উত্তর: Other Icon গিয়ে Outlet Select করে Outlet List  এ যাইতে হবে এবং Edit করা যাবে");

        Question11.setText("11. কিভাবে মেমো তৈরী করব");
        Answer11.setText("উত্তর: Outlet Account  এ গিয়ে Sales Memo Select করে ..Thana,Market,outlate type ,outlet fill up করে  Next button চাপতে হবে, এরপর Product select করে Product এর সংখ্যা দিয়ে Save দিতে হবে, এভাবে Memo তৈরী হবে ");

        Question12.setText("12. মেমো প্রিন্ট কিভাবে করব");
        Answer12.setText("উত্তর: Report Icon এ গিয়ে sales Report এ Click করতে হবে, Sales Report এ Action  চাপতে হবে Details Sales Report এ গিয়ে Print Memo চাপতে হবে  ");

        Question13.setText("13. কিভাবে মোবাইল সাথে প্রিন্টার জয়েন করব");
        Answer13.setText("উত্তর: প্রথমে আপনাকে ব্লুটুথ দ্বারা মোবাইল এবং প্রিন্টার pair করতে হবে তারপর আপনি অ্যাপ্লিকেশন থেকে print করতে পারেন");

        Question14.setText("14. কিভাবে মেমো edit করব");
        Answer14.setText("উত্তর: Report Icon এ গিয়ে sales Report এ Click করতে হবে, Sales Report এ Action Buttion চাপতে হবে Details Sales Report এ গিয়ে Edit Menu চাপতে হবে এবং Save দিতে হবে ");

        Question15.setText("15. কোথায় আগের মেমো খুজে পাব");
        Answer15.setText("উত্তর: Report Icon এ গিয়ে Sales Report  Select করে , Date Select করলেই Date অনুযায়ী আগের Memo পাওয়া যাবে");

        Question16.setText("16. কিভাবে মেমো delete ফেলব");
        Answer16.setText("উত্তর: Report Icon এ গিয়ে Sales Report  Select করে , Date Change করে  Action Buttion Click করতে হবে, তারপর Delete Memo  এ Click করতে হবে ");

        Question17.setText("17. খসড়া মেমো কিভাবে সংরক্ষণ করব");
        Answer17.setText("উত্তর: Outlet Account  এ গিয়ে Order Collect Select করে Next এ যেতে হবে এবং  Product sales এ গিয়ে Draft print চাপতে হবে তারপর Back to Outlet চাপতে হবে");

        Question18.setText("18. কিভাবে খসড়া মেমো খুজে পাব");
        Answer18.setText("উত্তর: Other Icon গিয়ে Draft Memo চাপতে হবে এবং এরপর Details চাপতে হবে ");

        Question19.setText("19. কিভাবে Server ডাটা পুশ করব");
        Answer19.setText("উত্তর: SYNC Icon গিয়ে Push To Server  এ click করলেই Server থেকে তথ্য পাওয়া যাবে");

        Question20.setText("2o. কিভাবে Server থেকে তথ্য টানব");
        Answer20.setText("উত্তর: SYNC Icon গিয়ে Pull From Server  এ click করলেই Server থেকে তথ্য পাওয়া যাবে");


        Question21.setText("21. গাড়ি বা ভ্যান থেকে স্টক পুনরুদ্ধার কিভাবে করব ");
        Answer21.setText("উত্তর:  SO Account এ Icon টি click  করে Product Return এ গিয়ে Product Select করে Next Button চাপতে হবে , Return Quantity লিখে Save চাপতে হবে");

        Question22.setText("22. স্টক কিভাবে চেক করব");
        Answer22.setText("উত্তর: SO Account গিয়ে Store Stock Click করলেই Stock চেক করা যাবে ");

        Question23.setText("23. ডাটাবেস ব্যাকআপ কিভাবে  পাটাতে হবে");
        Answer23.setText("উত্তর: SO Account  এ গিয়ে database backup  Click করতে হবে এবং Password লিখে Mail ID দিতে হবে");

        Question24.setText("24. অফলাইনে কিভাবে যাব");
        Answer24.setText("উত্তর: Net connection বন্ধ করে দিলেই Offline যাওয়া যাবে ");

       /* Question25.setText("");
        Answer25.setText("উত্তর:");

        Question26.setText("");
        Answer26.setText("উত্তর:");

        Question27.setText("");
        Answer27.setText("উত্তর:");

        Question28.setText("");
        Answer28.setText("উত্তর:");*/




    }



    public void initiateButtons(Button btn, int id)
    {
        btn = (Button) findViewById(id);
        btn.setOnClickListener((View.OnClickListener) this);
    }

    @Override
    public void onClick(View v) {
        // TODO Auto-generated method stub

        if(v.getId()==R.id.btn_back)
        {

            Intent idd = new Intent(FAQ.this, SO_AccountActivity.class);
            startActivity(idd);
            finish();
        }

        else if(v.getId()==R.id.btn_home){
            Intent intent = new Intent(FAQ.this, MainActivity.class);
            startActivity(intent);
            finish();
        }

    }






    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        // TODO Auto-generated method stub
        if(keyCode==KeyEvent.KEYCODE_BACK)
        {
            Intent idd = new Intent(FAQ.this, SO_AccountActivity.class);
            startActivity(idd);
            finish();
            return true;
        }
        return super.onKeyDown(keyCode, event);

    }


}
