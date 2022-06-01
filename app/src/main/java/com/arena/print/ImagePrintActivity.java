package com.arena.print;

import android.app.ProgressDialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.SimpleCursorTreeAdapter;

import com.rt.printerlibrary.bean.LableSizeBean;
import com.rt.printerlibrary.bean.Position;
import com.rt.printerlibrary.cmd.Cmd;
import com.rt.printerlibrary.cmd.CpclFactory;
import com.rt.printerlibrary.cmd.EscFactory;
import com.rt.printerlibrary.cmd.PinFactory;
import com.rt.printerlibrary.cmd.TscFactory;
import com.rt.printerlibrary.cmd.ZplFactory;
import com.rt.printerlibrary.enumerate.BmpPrintMode;
import com.rt.printerlibrary.enumerate.CommonEnum;
import com.rt.printerlibrary.enumerate.PrintDirection;
import com.rt.printerlibrary.exception.SdkException;
import com.rt.printerlibrary.factory.cmd.CmdFactory;
import com.rt.printerlibrary.printer.RTPrinter;
import com.rt.printerlibrary.setting.BitmapSetting;
import com.rt.printerlibrary.setting.CommonSetting;
import com.rt.printerlibrary.utils.BitmapConvertUtil;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;

public class ImagePrintActivity extends BaseActivity implements View.OnClickListener {

    private static final int CAPTURE_IMAGE_ACTIVITY_REQUEST_CODE = 0xd0;
    private static final int ALBUM_IMAGE_ACTIVITY_REQUEST_CODE = 0xd1;

    private LinearLayout llUploadImage;
    private Button btn_print;
    private FrameLayout flContent;
    private ImageView ivImage;
    private EditText et_pic_width;

    private RTPrinter rtPrinter;
    private Uri imageUri;
    private Bitmap mBitmap, mTempBmp;
    private final static String TAG = "ImagePrint";
    private int bmpPrintWidth = 40;
    ProgressDialog progressDialog;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        initView();
        addListener();
        init();
    }


    public ImagePrintActivity(Bitmap mBitmap) {
        this.mBitmap = mBitmap;
    }

    @Override
    public void initView() {
        BaseApplication.instance.setCurrentCmdType(BaseEnum.CMD_ESC);
    }

    @Override
    public void init() {
        rtPrinter = BaseApplication.getInstance().getRtPrinter();
    }

    @Override
    public void addListener() {
        llUploadImage.setOnClickListener(this);
        btn_print.setOnClickListener(this);
        progressDialog=new ProgressDialog(this);
    }

    @Override
    public void onClick(View view) {

    }

    protected void print() throws SdkException {

        if (mBitmap == null) {

            return;
        }
        try {
            bmpPrintWidth = 48;

            escPrint();
        } catch (Exception e) {
            e.printStackTrace();
        }
       // Log.e("getCurrentCmdType", "print: "+BaseApplication.getInstance().getCurrentCmdType() );

        /*switch (BaseApplication.getInstance().getCurrentCmdType()) {
            case BaseEnum.CMD_PIN:
                pinPrint();
                break;
            case BaseEnum.CMD_ESC:

                break;
            case BaseEnum.CMD_TSC:
                tscPrint();
                break;
            case BaseEnum.CMD_CPCL:
                cpclPrint();
                break;
            case BaseEnum.CMD_ZPL:
                zplPrint();
                break;
            default:
                break;
        }*/
    }

    private void cpclPrint() throws SdkException {

        new Thread(new Runnable() {
            @Override
            public void run() {
                showProgressDialog(null);

                CmdFactory cpclFactory = new CpclFactory();
                Cmd cmd = cpclFactory.create();

                cmd.append(cmd.getCpclHeaderCmd(80, 60, 1, 0));
                BitmapSetting bitmapSetting = new BitmapSetting();
                bitmapSetting.setPrintPostion(new Position(20, 20));
                bitmapSetting.setBimtapLimitWidth(bmpPrintWidth * 8);
                bitmapSetting.setBmpPrintMode(BmpPrintMode.MODE_SINGLE_COLOR);
                try {
                    cmd.append(cmd.getBitmapCmd(bitmapSetting, mBitmap));
                } catch (SdkException e) {
                    e.printStackTrace();
                }
                cmd.append(cmd.getEndCmd());
                if (rtPrinter != null) {
                    rtPrinter.writeMsg(cmd.getAppendCmds());
                }
                hideProgressDialog();
            }
        }).start();


    }

    private void tscPrint() throws SdkException {

        new Thread(new Runnable() {
            @Override
            public void run() {

                showProgressDialog(null);
                CmdFactory tscFac = new TscFactory();
                Cmd tscCmd = tscFac.create();

                tscCmd.append(tscCmd.getHeaderCmd());
                CommonSetting commonSetting = new CommonSetting();
                commonSetting.setLableSizeBean(new LableSizeBean(72, 220));
                commonSetting.setLabelGap(2);
                commonSetting.setPrintDirection(PrintDirection.NORMAL);
                tscCmd.append(tscCmd.getHeaderCmd());
                tscCmd.append(tscCmd.getCommonSettingCmd(commonSetting));


                BitmapSetting bitmapSetting = new BitmapSetting();
                bitmapSetting.setPrintPostion(new Position(10, 10));
                bitmapSetting.setBimtapLimitWidth(bmpPrintWidth * 8);
                bitmapSetting.setBmpPrintMode(BmpPrintMode.MODE_SINGLE_COLOR);
                try {
                    tscCmd.append(tscCmd.getBitmapCmd(bitmapSetting, mBitmap));
                    tscCmd.append(tscCmd.getPrintCopies(1));//Print Copies setting
                } catch (SdkException e) {
                    e.printStackTrace();
                }

                if (rtPrinter != null) {
                    LogUtils.d("mydebug","writeMsg-getIsPrinting="+String.valueOf(rtPrinter.getIsPrinting()));
                    rtPrinter.writeMsg(tscCmd.getAppendCmds());
                    if (rtPrinter.getIsPrinting()) {
                        LogUtils.d("mydebug","getIsPrinting=true-ok");
                    } else {
                        LogUtils.d("mydebug", "getIsPrinting=false-nook");
                    }
                    while (rtPrinter.getIsPrinting())  {
                        try {
                            Thread.sleep(100);
                        } catch (Exception e) {

                        }
                    }
                    LogUtils.d("mydebug","print ok");
                    // rtPrinter.disConnect();


                }

                hideProgressDialog();
            }
        }).start();

    }

    private void zplPrint() throws SdkException {
        new Thread(new Runnable() {
            @Override
            public void run() {

                showProgressDialog(null);

                CmdFactory zplFac = new ZplFactory();
                Cmd zplCmd = zplFac.create();

                zplCmd.append(zplCmd.getHeaderCmd());
                CommonSetting commonSetting = new CommonSetting();
                commonSetting.setLableSizeBean(new LableSizeBean(80, 100));
                commonSetting.setLabelGap(3);
                commonSetting.setPrintDirection(PrintDirection.NORMAL);
                zplCmd.append(zplCmd.getHeaderCmd());
                zplCmd.append(zplCmd.getCommonSettingCmd(commonSetting));


                BitmapSetting bitmapSetting = new BitmapSetting();
                bitmapSetting.setPrintPostion(new Position(20, 20));
                bitmapSetting.setBimtapLimitWidth(bmpPrintWidth * 8);
                try {
                    zplCmd.append(zplCmd.getBitmapCmd(bitmapSetting, mBitmap));
                    zplCmd.append(zplCmd.getPrintCopies(1));
                } catch (SdkException e) {
                    e.printStackTrace();
                }

                zplCmd.append(zplCmd.getEndCmd());
                if (rtPrinter != null) {
                    rtPrinter.writeMsg(zplCmd.getAppendCmds());
                }
                hideProgressDialog();
            }
        }).start();

    }

    /**
     * 图片测试
     */
    private void testPrint() {

        if (mBitmap == null) {//未选择图片
            return;
        }

        CmdFactory cmdFactory = new PinFactory();
        Cmd cmd = cmdFactory.create();


        byte[] toPrintBytes = new byte[]{0x00};//要发送的字节流数据
        cmd.append(toPrintBytes);

        rtPrinter.writeMsgAsync(cmd.getAppendCmds());

    }

    private void escPrint() throws SdkException {
        rtPrinter = BaseApplication.getInstance().getRtPrinter();
        new Thread(new Runnable() {
            @Override
            public void run() {

                showProgressDialog("Loading...");

                CmdFactory cmdFactory = new EscFactory();
                Cmd cmd = cmdFactory.create();
                cmd.append(cmd.getHeaderCmd());

                CommonSetting commonSetting = new CommonSetting();
                commonSetting.setAlign(CommonEnum.ALIGN_RIGHT);
                cmd.append(cmd.getCommonSettingCmd(commonSetting));

                BitmapSetting bitmapSetting = new BitmapSetting();

                /**
                 * MODE_MULTI_COLOR - 适合多阶灰度打印<br/> Suitable for multi-level grayscale printing<br/>
                 * MODE_SINGLE_COLOR-适合白纸黑字打印<br/>Suitable for printing black and white paper
                 */
                bitmapSetting.setBmpPrintMode(BmpPrintMode.MODE_SINGLE_COLOR);
//                bitmapSetting.setBmpPrintMode(BmpPrintMode.MODE_MULTI_COLOR);


//                if (bmpPrintWidth > 72) {
//                    bmpPrintWidth = 72;
//                    runOnUiThread(new Runnable() {
//                        @Override
//                        public void run() {
//                            et_pic_width.setText(bmpPrintWidth + "");
//                        }
//                    });
//                }
                bitmapSetting.setBimtapLimitWidth(bmpPrintWidth * 8);
                try {
                    cmd.append(cmd.getBitmapCmd(bitmapSetting, mBitmap));
                } catch (SdkException e) {
                    e.printStackTrace();
                }
                cmd.append(cmd.getLFCRCmd());

                if (rtPrinter != null) {
                    rtPrinter.writeMsg(" ".getBytes());
                    rtPrinter.writeMsgAsync(" ".getBytes());
                    rtPrinter.writeMsg(cmd.getAppendCmds());//Sync Write

                }else {
                    Log.e("print_Null","null");
                }

                hideProgressDialog();
            }
        }).start();

        //将指令保存到bin文件中，路径地址为sd卡根目录
//        final byte[] btToFile = cmd.getAppendCmds();
//        TonyUtils.createFileWithByte(btToFile, "Esc_imageCmd.bin");
//        TonyUtils.saveFile(FuncUtils.ByteArrToHex(btToFile), "Esc_imageHex");

    }

    private void pinPrint() throws SdkException {

        new Thread(new Runnable() {
            @Override
            public void run() {
                showProgressDialog(null);
                CmdFactory cmdFactory = new PinFactory();
                Cmd cmd = cmdFactory.create();
//               cmd.append(cmd.getHeaderCmd());

                int limitDots = Integer.parseInt(et_pic_width.getText().toString())*8;
                BitmapSetting bitmapSetting = new BitmapSetting();
                CommonSetting commonSetting = new CommonSetting();

                commonSetting.setAlign(CommonEnum.ALIGN_MIDDLE);//Left, Middle, Right
                cmd.append(cmd.getCommonSettingCmd(commonSetting));

                cmd.append(cmd.getLFCRCmd());
                cmd.append(cmd.getLFCRCmd());

                bitmapSetting.setBimtapLimitWidth(limitDots);

                try {
                    cmd.append(cmd.getBitmapCmd(bitmapSetting, mBitmap));
                } catch (SdkException e) {
                    e.printStackTrace();
                }

                cmd.append(cmd.getEndCmd());

                rtPrinter.writeMsg(cmd.getAppendCmds());

                hideProgressDialog();

                //将指令保存到bin文件中，路径地址为sd卡根目录
//                final byte[] btToFile = cmd.getAppendCmds();
//                TonyUtils.createFileWithByte(btToFile, "imageCmd.bin");
//                TonyUtils.saveFile(FuncUtils.ByteArrToHex(btToFile), "Pin_imageHex");
            }
        }).start();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        switch (requestCode) {
            case CAPTURE_IMAGE_ACTIVITY_REQUEST_CODE:
                if (resultCode == RESULT_OK) {
                    showImage(imageUri);
                }
                SimpleCursorTreeAdapter adapter;
                break;
            case ALBUM_IMAGE_ACTIVITY_REQUEST_CODE:
                if (resultCode == RESULT_OK) {
                    imageUri = data.getData();
                    showImage(imageUri);
                }
                break;
        }
    }

    private void showImage(Uri uri) {
        llUploadImage.setVisibility(View.GONE);
        flContent.setVisibility(View.VISIBLE);
        if (mBitmap != null) {
            mBitmap.recycle();
            mBitmap = null;
            System.gc();
        }
        try {
            mBitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), uri);
        } catch (IOException e) {
            e.printStackTrace();
        }
        if (BaseApplication.getInstance().getCurrentCmdType() == BaseEnum.CMD_ESC) {
            if (mBitmap.getWidth() > 48 * 8) {
//                if (mBitmap.getWidth() > 72 * 8) {//ZAC用户打印110无法满屏的问题添加
//                    mBitmap = BitmapConvertUtil.decodeSampledBitmapFromUri(ImagePrintActivity.this, uri, 110 * 8, 4000);
//                }else {
                mBitmap = BitmapConvertUtil.decodeSampledBitmapFromUri(ImagePrintActivity.this, uri, 48 * 8, 4000);
//                }
            }
        } else if (BaseApplication.getInstance().getCurrentCmdType() == BaseEnum.CMD_PIN) {
            if (mBitmap.getWidth() > 210 * 8) {
                mBitmap = BitmapConvertUtil.decodeSampledBitmapFromUri(ImagePrintActivity.this, uri, 210 * 8, 4000);
            }
        } else {
            if (mBitmap.getWidth() > 72 * 8) {
                mBitmap = BitmapConvertUtil.decodeSampledBitmapFromUri(ImagePrintActivity.this, uri, 72 * 8, 4000);
            }
        }

        Log.d(TAG, "mBitmap getWidth = " + mBitmap.getWidth());
        Log.d(TAG, "mBitmap getHeight = " + mBitmap.getHeight());
        ivImage.setImageBitmap(mBitmap);
    }
    ArrayList<byte[]> dotArrayList = new ArrayList<>();
    private void sendData() {
        if(progressDialog!=null)progressDialog.show();
        for (int i = 0; i < dotArrayList.size(); i++) {
            CmdFactory cmdFactory = new EscFactory();
            Cmd cmd = cmdFactory.create();
            if(i==0){
                cmd.append(cmd.getHeaderCmd());
                CommonSetting commonSetting = new CommonSetting();
                commonSetting.setAlign(CommonEnum.ALIGN_MIDDLE);
                cmd.append(cmd.getCommonSettingCmd(commonSetting));
            }
            cmd.append(dotArrayList.get(i));
            rtPrinter.writeMsg(cmd.getAppendCmds());
        }
        if(progressDialog!=null) progressDialog.dismiss();
    }
}
