package com.arena.print;



import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;


import com.arena.smc.sales.R;
import com.rt.printerlibrary.printer.RTPrinter;
import com.splunk.mint.Mint;

/**
 * Created by Tony on 2017/12/1.
 */

public class BaseApplication extends Application {
    public static final String SP_KEY_LABEL_OFFSET = "labelOffset";
    public static final String SP_KEY_LABEL_SIZE = "labelSize";
    private static final String SP_KEY_LABEL_GAP = "labelGap";//For TSC
    private static final String SP_KEY_LABEL_SPEED = "labelSpeed";
    private static final String SP_KEY_LABEL_TYPE = "labelType";
    public static BaseApplication instance = null;
    private RTPrinter rtPrinter;

    @BaseEnum.CmdType
    private int currentCmdType = BaseEnum.CMD_PIN;//默认为针打
    public static Context context;
    @BaseEnum.ConnectType
    private int currentConnectType = BaseEnum.NONE;//默认未连接

    public static final String SP_NAME_SETTING = "setting";

    public static String labelSizeStr = "80*40", labelWidth="80", labelHeight="40", labelSpeed="2", labelType="CPCL", labelOffset="0";

    @Override
    public void onCreate() {
        super.onCreate();
        context = this;
        Mint.initAndStartSession(this, "d90f6d0f");
        SharedPreferences sp = getSharedPreferences(BaseApplication.SP_NAME_SETTING, Context.MODE_PRIVATE);
       // String labelSize = sp.getString(SP_KEY_LABEL_SIZE, getResources().getStringArray(R.array.label_setting_size)[0]);
        String labelSize = sp.getString(SP_KEY_LABEL_SIZE, getResources().getStringArray(R .array.label_setting_size)[0]);
        String[] temp = labelSize.split("\\*");
        labelWidth = temp[0];
        labelHeight = temp[1];
        instance = this;
    }

    public static BaseApplication getInstance() {
        return instance;
    }


    public RTPrinter getRtPrinter() {
        return rtPrinter;
    }

    public void setRtPrinter(RTPrinter rtPrinter) {
        this.rtPrinter = rtPrinter;
    }

    @BaseEnum.CmdType
    public int getCurrentCmdType() {
        return currentCmdType;
    }

    public void setCurrentCmdType(@BaseEnum.CmdType int currentCmdType) {
        this.currentCmdType = currentCmdType;
    }

    @BaseEnum.ConnectType
    public int getCurrentConnectType() {
        return currentConnectType;
    }

    public void setCurrentConnectType(@BaseEnum.ConnectType int currentConnectType) {
        this.currentConnectType = currentConnectType;
    }
}
