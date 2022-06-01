package com.arena.print;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.OutputStream;

import java.net.SocketTimeoutException;
import java.net.URL;
import java.nio.ByteBuffer;
import java.nio.charset.Charset;
import java.util.BitSet;
import java.util.UUID;

import com.arena.smc.util.TempData;

import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothSocket;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.os.AsyncTask;
import android.util.Log;
import android.widget.Toast;

/**
 * P25 printer connection class.
 *
 * @author Lorensius W. L. T <lorenz@londatiga.net>
 */
public class P25Connector {


    private static final byte[] PRINTER_SELECT_BIT_IMAGE_MODE = {0x1B, 0x2A, 33};
    //private final String TAG = "ThermalPrinter";
    // Pulled from calling PeripheralManager.getUartDeviceList().
    private final String UART_DEVICE_NAME = "USB1-1.2";

    private final byte[] PRINTER_INITIALIZE = {0x1B, 0x40};
    private final byte ESC_CHAR = 0x1B;
    private final byte[] PRINTER_SET_LINE_SPACE_24 = new byte[]{ESC_CHAR, 0x33, 24};
    // Slowing down the printer a little and increasing dot density, in order to make the QR
    // codes darker (they're a little faded at default settings).
    // Bytes represent the following: (first two): Print settings.
    // Max heating dots: Units of 8 dots.  11 means 88 dots.
    // Heating time: Units of 10 uS.  120 means 1.2 milliseconds.
    // Heating interval: Units of 10 uS. 50 means 0.5 milliseconds.
    private final byte[] PRINTER_DARKER_PRINTING = {0x1B, 0x37, 11, 0x7F, 50};
    private final byte[] PRINTER_PRINT_AND_FEED = {0x1B, 0x64};
    private final byte BYTE_LF = 0xA;


    private BluetoothSocket mSocket;
    private OutputStream mOutputStream;
    private ConnectTask mConnectTask;
    private P25ConnectionListener mListener;
    BitSet dots;
    private boolean mIsConnecting = false;

    private static final String TAG = "P25";
    public static final String SPP_UUID = "00001101-0000-1000-8000-00805F9B34FB";

    public P25Connector(P25ConnectionListener listener) {
        mListener = listener;
    }

    public boolean isConnecting() {
        return mIsConnecting;
    }

    public boolean isConnected() {
        return (mSocket == null) ? false : true;
    }

    public void connect(BluetoothDevice device) throws P25ConnectionException {
        if (mIsConnecting && mConnectTask != null) {
            throw new P25ConnectionException("Connection in progress");
        }

        if (mSocket != null) {
            throw new P25ConnectionException("Socket already connected");
        }

        (mConnectTask = new ConnectTask(device)).execute();
    }

    public void disconnect() throws P25ConnectionException {
        if (mSocket == null) {
            throw new P25ConnectionException("Socket is not connected");
        }

        try {
            mSocket.close();

            mSocket = null;

            mListener.onDisconnected();
        } catch (IOException e) {
            throw new P25ConnectionException(e.getMessage());
        }
    }

    public void cancel() throws P25ConnectionException {
        if (mIsConnecting && mConnectTask != null) {
            mConnectTask.cancel(true);
        } else {
            throw new P25ConnectionException("No connection is in progress");
        }
    }

    public void sendData(byte[] msg) throws P25ConnectionException {
        if (mSocket == null) {
            throw new P25ConnectionException("Socket is not connected, try to call connect() first");
        }
        Log.e("AllprintName", TempData.AllprintName + " Name");
        if (TempData.AllprintName.equals("AllprintName")) {
            try {
                Log.e("FINAL Byte:", "" + msg);
                Log.e("FINAL STRING:", new String(msg));
                byte[] format = {27, 33, 0};
                byte[] arrayOfByte1 = {27, 33, 0};


                format[2] = ((byte) (0x10 | arrayOfByte1[2]));
                format[2] = ((byte) (0x31 | arrayOfByte1[2]));
                format[2] = ((byte) (0x1 | arrayOfByte1[2]));

                String str = TempData.AllprintValue;
                mOutputStream.write(format);
                mOutputStream.write(str.getBytes(), 0, str.getBytes().length);
                mOutputStream.flush();

                Log.e("final Data", new String(msg));
            } catch (Exception e) {
                throw new P25ConnectionException(e.getMessage());
            }
        } else {
            try {
                Log.e("FINAL Byte:", "" + msg);
                Log.e("FINAL STRING:", new String(msg));
                byte[] format = {27, 33, 0};
                byte[] arrayOfByte1 = {27, 33, 0};

                format[2] = ((byte) (0x10 | arrayOfByte1[2]));
                format[2] = ((byte) (0x31 | arrayOfByte1[2]));
                format[2] = ((byte) (0x1 | arrayOfByte1[2]));


                String str56 = "";
                if (TempData.printName.equals("memo"))
                    str56 = TempData.printBlankContent;


//			String str	=TempData.printTopContent;
                mOutputStream.write(format);
                mOutputStream.write(str56.getBytes(), 0, str56.getBytes().length);
                mOutputStream.flush();


                String str = "";
                if (TempData.printName.equals("memo")) {
                    str = TempData.printTopContent;

                    mOutputStream.write(format);
                    mOutputStream.write(str.getBytes(), 0, str.getBytes().length);
                    mOutputStream.flush();

                    byte[] format10 = {27, 33, 0};
                    byte[] arrayOfByte10 = {27, 33, 0};
                    format10[2] = ((byte) (0x31 | arrayOfByte10[2]));
                    format10[2] = ((byte) (0x1 | arrayOfByte10[2]));
                    format10[2] = ((byte) (0x8 | arrayOfByte10[2]));
                    String str10 = TempData.centerbin;
                    Log.e("PrintCenterbin", TempData.centerbin);
                    mOutputStream.write(format10);
                    mOutputStream.write(str10.getBytes(), 0, str10.getBytes().length);
                    mOutputStream.flush();


                    byte[] format5 = {27, 33, 0};
                    byte[] arrayOfByte5 = {27, 33, 0};
                    format5[2] = ((byte) (0x8 | arrayOfByte5[2]));
                    format5[2] = ((byte) (0x10 | arrayOfByte5[2]));
                    format5[2] = ((byte) (0x31 | arrayOfByte5[2]));
                    format5[2] = ((byte) (0x1 | arrayOfByte5[2]));
                    format5[2] = ((byte) (0x8 | arrayOfByte5[2]));
                    String str2 = TempData.PrintOutlate;
                    Log.e("PrintOutlate", TempData.PrintOutlate);
                    mOutputStream.write(format5);
                    mOutputStream.write(str2.getBytes(), 0, str2.getBytes().length);
                    mOutputStream.flush();


                    byte[] format6 = {27, 33, 0};
                    byte[] arrayOfByte6 = {27, 33, 0};
                    format6[2] = ((byte) (0x10 | arrayOfByte6[2]));
                    format6[2] = ((byte) (0x31 | arrayOfByte6[2]));
                    format6[2] = ((byte) (0x1 | arrayOfByte6[2]));
                    String str3 = TempData.PrintBody;
                    Log.e("PrintBody", TempData.PrintBody);
                    mOutputStream.write(format6);
                    mOutputStream.write(str3.getBytes(), 0, str3.getBytes().length);
                    mOutputStream.flush();

                    Log.e("printed", "printed");


                    byte[] format7 = {27, 33, 0};
                    byte[] arrayOfByte7 = {27, 33, 0};
                    format7[0] = ((byte) (0x9 | arrayOfByte7[0]));
                    //format7[2] = ((byte)(0x10 | arrayOfByte7[2]));
                    //format7[2] = ((byte) (0x31 | arrayOfByte7[2]));
                    //format7[2] = ((byte)(0x1 | arrayOfByte7[2]));
                    String str7 = TempData.printTotal;
                    Log.e("PrintTotal", TempData.printTotal);
                    mOutputStream.write(format7);
                    mOutputStream.write(str7.getBytes(), 0, str7.getBytes().length);
                    mOutputStream.flush();

//					byte[] format9 = { 27, 33, 0 };
//					byte[] arrayOfByte9 = { 27, 33, 0 };
//					format9[2] = ((byte)(0x10 | arrayOfByte9[2]));
//					format9[2] = ((byte) (0x31 | arrayOfByte9[2]));
//					//format9[2] = ((byte)(0x1 | arrayOfByte9[2]));
//					String str9=TempData.printOthers ;
//					Log.e("PrintOtherTotal",TempData.printOthers);
//					mOutputStream.write(format9);
//					mOutputStream.write(str9.getBytes(),0,str9.getBytes().length);
//					mOutputStream.flush();

                } else {
                    str = TempData.printTopContentProductReceive;
                    mOutputStream.write(format);
                    mOutputStream.write(str.getBytes(), 0, str.getBytes().length);
                    mOutputStream.flush();
                }

//			String str	=TempData.printTopContent;


                byte[] format1 = {27, 33, 0};
                byte[] arrayOfByte2 = {27, 33, 0};
                if (TempData.printName.equals("memo")) {
                    //format1[2] = ((byte) (0x8 | format1[2]));
                    //format1[2] = ((byte)(0x10 | arrayOfByte2[2]));
                    //format1[2] = ((byte) (0x31 | arrayOfByte2[2]));
                    //format1[2] = ((byte) (0x1 | format1[2]));

					/*format1[2] = ((byte)(0x10 | arrayOfByte2[2]));
					format1[2] = ((byte) (0x31 | arrayOfByte2[2]));
					format1[2] = ((byte)(0x02 | arrayOfByte2[2]));*/
                    format1[2] = ((byte) (0x10 | arrayOfByte2[2]));
                    format1[2] = ((byte) (0x31 | arrayOfByte2[2]));
                    format1[2] = ((byte) (0x1 | arrayOfByte2[2]));

                } else {
                    Log.e("print", "print");
                    format1[0] = ((byte) (0x9 | arrayOfByte2[0]));
                }

                String str1 = "";
                if (TempData.printName.equals("memo")) {
                    str1 = TempData.printBottomContent;
                    mOutputStream.write(format1);
                    mOutputStream.write(str1.getBytes(), 0, str1.getBytes().length);
                    mOutputStream.flush();
                } else if (TempData.printName.equalsIgnoreCase("so_stock")) {
                    str1 = TempData.SO_Stock_print;
                    mOutputStream.write(format);
                    mOutputStream.write(str1.getBytes(), 0, str1.getBytes().length);
                    mOutputStream.flush();
                } else {
                    str1 = TempData.printBottonText;
                    mOutputStream.write(format1);
                    mOutputStream.write(str1.getBytes(), 0, str1.getBytes().length);
                    mOutputStream.flush();
                }


//			String str1=TempData.printBottomContent;


                if (TempData.printboldthank.equals("thanku") && TempData.printName.equals("memo")) {
                    byte[] format3 = {27, 33, 0};
                    byte[] arrayOfByte3 = {27, 33, 0};
                    format3[2] = ((byte) (0x10 | arrayOfByte3[2]));
                    format3[2] = ((byte) (0x31 | arrayOfByte3[2]));
                    format3[2] = ((byte) (0x1 | arrayOfByte3[2]));

                    String str3 = TempData.printThanku;

                    mOutputStream.write(format3);
                    mOutputStream.write(str3.getBytes(), 0, str3.getBytes().length);
                    mOutputStream.flush();

                }


                Log.e("final Data", new String(msg));
            } catch (Exception e) {
                throw new P25ConnectionException(e.getMessage());
            }
        }

    }

    public void sendDataforImage(byte[] msg) throws P25ConnectionException {
        if (mSocket == null) {
            throw new P25ConnectionException("Socket is not connected, try to call connect() first");
        }


        try {

            mOutputStream.write(msg, 0, msg.length);
            mOutputStream.flush();
        } catch (IOException e) {
            e.printStackTrace();
        }


    }

    private void writeToPrinterBuffer(byte[] command) {
        try {
            mOutputStream.write(command);
        } catch (IOException e) {
            Log.d(TAG, "IO Exception while writing printer data to buffer.", e);
        }
    }

    private ByteArrayOutputStream getOutputStream() {
        return new ByteArrayOutputStream();
    }

    void printImage(Bitmap bitmap) {

        int width = bitmap.getWidth();
        int height = bitmap.getHeight();

        final byte[] controlByte = {(byte) (0x00ff & width), (byte) ((0xff00 & width) >> 8)};
        int[] pixels = new int[width * height];

        bitmap.getPixels(pixels, 0, width, 0, 0, width, height);

        final int BAND_HEIGHT = 24;

        // Bands of pixels are sent that are 8 pixels high.  Iterate through bitmap
        // 24 rows of pixels at a time, capturing bytes representing vertical slices 1 pixel wide.
        // Each bit indicates if the pixel at that position in the slice should be dark or not.
        for (int row = 0; row < height; row += BAND_HEIGHT) {
            ByteArrayOutputStream imageData = getOutputStream();

            writeToPrinterBuffer(PRINTER_SET_LINE_SPACE_24);

            // Need to send these two sets of bytes at the beginning of each row.
            writeToPrinterBuffer(PRINTER_SELECT_BIT_IMAGE_MODE);
            writeToPrinterBuffer(controlByte);

            // Columns, unlike rows, are one at a time.
            for (int col = 0; col < width; col++) {

                byte[] bandBytes = {0x0, 0x0, 0x0};

                // Ugh, the nesting of forloops.  For each starting row/col position, evaluate
                // each pixel in a column, or "band", 24 pixels high.  Convert into 3 bytes.
                for (int rowOffset = 0; rowOffset < 8; rowOffset++) {

                    // Because the printer only maintains correct height/width ratio
                    // at the highest density, where it takes 24 bit-deep slices, process
                    // a 24-bit-deep slice as 3 bytes.
                    int[] pixelSlice = new int[3];
                    int pixel2Row = row + rowOffset + 8;
                    int pixel3Row = row + rowOffset + 16;

                    // If we go past the bottom of the image, just send white pixels so the printer
                    // doesn't do anything.  Everything still needs to be sent in sets of 3 rows.
                    pixelSlice[0] = bitmap.getPixel(col, row + rowOffset);
                    pixelSlice[1] = (pixel2Row >= bitmap.getHeight()) ?
                            Color.WHITE : bitmap.getPixel(col, pixel2Row);
                    pixelSlice[2] = (pixel3Row >= bitmap.getHeight()) ?
                            Color.WHITE : bitmap.getPixel(col, pixel3Row);

                    boolean[] isDark = {pixelSlice[0] == Color.BLACK,
                            pixelSlice[1] == Color.BLACK,
                            pixelSlice[2] == Color.BLACK};

                    // Towing that fine line between "should I forloop or not".  This will only
                    // ever be 3 elements deep.
                    if (isDark[0]) bandBytes[0] |= 1 << (7 - rowOffset);
                    if (isDark[1]) bandBytes[1] |= 1 << (7 - rowOffset);
                    if (isDark[2]) bandBytes[2] |= 1 << (7 - rowOffset);
                }
                writeToPrinterBuffer(bandBytes);
            }
            addLineFeed(imageData, 1);
            print(imageData);
        }
    }

    private void addLineFeed(ByteArrayOutputStream printerBuffer, int numLines) {
        try {
            if (numLines <= 1) {
                printerBuffer.write(BYTE_LF);
            } else {
                printerBuffer.write(PRINTER_PRINT_AND_FEED);
                printerBuffer.write(numLines);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void print(ByteArrayOutputStream output) {
        try {
            writeUartData(output.toByteArray());
        } catch (IOException e) {
            Log.d(TAG, "IO Exception while printing.", e);
        }

    }

    private synchronized void writeUartData(byte[] data) throws IOException {


        // In the case of writing images, let's assume we shouldn't send more than 400 bytes
        // at a time to avoid buffer overrun - At which point the thermal printer tends to
        // either lock up or print garbage.
        final int DEFAULT_CHUNK_SIZE = 400;

        byte[] chunk = new byte[DEFAULT_CHUNK_SIZE];
        ByteBuffer byteBuffer = ByteBuffer.wrap(data);
        while (byteBuffer.remaining() > DEFAULT_CHUNK_SIZE) {
            byteBuffer.get(chunk);
            mOutputStream.write(chunk, 0, chunk.length);
//			try {
//				this.wait(100);
//			} catch (InterruptedException e) {
//				e.printStackTrace();
//			}
        }
        if (byteBuffer.hasRemaining()) {
            byte[] lastChunk = new byte[byteBuffer.remaining()];
            byteBuffer.get(lastChunk);
            mOutputStream.write(lastChunk, 0, lastChunk.length);
        }
    }

    public String convertBitmap(Bitmap inputBitmap) {

        int mWidth = inputBitmap.getWidth();
        int mHeight = inputBitmap.getHeight();

        convertArgbToGrayscale(inputBitmap, mWidth, mHeight);

        return "ok";

    }

    private void convertArgbToGrayscale(Bitmap bmpOriginal, int width, int height) {
        int pixel;
        int k = 0;
        int B = 0, G = 0, R = 0;
        dots = new BitSet();
        try {

            for (int x = 0; x < height; x++) {

                for (int y = 0; y < width; y++) {

                    // get one pixel color
                    pixel = bmpOriginal.getPixel(y, x);

                    // retrieve color of all channels
                    R = Color.red(pixel);
                    G = Color.green(pixel);
                    B = Color.blue(pixel);
                    // take conversion up to one single value by calculating
                    // pixel intensity.
                    R = G = B = (int) (0.299 * R + 0.587 * G + 0.114 * B);
                    // set bit into bitset, by calculating the pixel's luma
                    if (R < 55) {
                        dots.set(k);//this is the bitset that i'm printing
                    }
                    k++;
                }
            }

        } catch (Exception e) {
            // TODO: handle exception
            Log.e(TAG, e.toString());
        }
    }

    public void print_image(String file) throws IOException {
        File fl = new File(file);
        if (fl.exists()) {
            Bitmap bmp = BitmapFactory.decodeFile(file);
            convertBitmap(bmp);
            mOutputStream.write(PrinterCommands.SET_LINE_SPACING_24);
            mOutputStream.flush();

            int offset = 0;
            while (offset < bmp.getHeight()) {

                mOutputStream.write(PrinterCommands.SELECT_BIT_IMAGE_MODE);
                for (int x = 0; x < bmp.getWidth(); ++x) {

                    for (int k = 0; k < 3; ++k) {

                        byte slice = 0;
                        for (int b = 0; b < 8; ++b) {
                            int y = (((offset / 8) + k) * 8) + b;
                            int i = (y * bmp.getWidth()) + x;
                            boolean v = false;
                            if (i < dots.length()) {
                                v = dots.get(i);
                            }
                            slice |= (byte) ((v ? 1 : 0) << (7 - b));
                        }
                        mOutputStream.write(slice);
                        mOutputStream.flush();
                    }
                }
                offset += 24;


                mOutputStream.write(PrinterCommands.FEED_LINE);
                mOutputStream.write(PrinterCommands.FEED_LINE);
                mOutputStream.write(PrinterCommands.FEED_LINE);
                mOutputStream.write(PrinterCommands.FEED_LINE);
                mOutputStream.write(PrinterCommands.FEED_LINE);
            }
            mOutputStream.write(PrinterCommands.SET_LINE_SPACING_30);


        } else {

        }
    }

    public interface P25ConnectionListener {
        public abstract void onStartConnecting();

        public abstract void onConnectionCancelled();

        public abstract void onConnectionSuccess();

        public abstract void onConnectionFailed(String error);

        public abstract void onDisconnected();
    }

    public class ConnectTask extends AsyncTask<URL, Integer, Long> {
        BluetoothDevice device;
        String error = "";

        public ConnectTask(BluetoothDevice device) {
            this.device = device;
        }

        protected void onCancelled() {
            mIsConnecting = false;

            mListener.onConnectionCancelled();
        }

        protected void onPreExecute() {
            mListener.onStartConnecting();

            mIsConnecting = true;
        }

        protected Long doInBackground(URL... urls) {
            long result = 0;

            try {
                mSocket = device.createRfcommSocketToServiceRecord(UUID.fromString(SPP_UUID));

                mSocket.connect();

                mOutputStream = mSocket.getOutputStream();


                result = 1;
            } catch (IOException e) {
                e.printStackTrace();

                error = e.getMessage();
            }

            return result;
        }

        protected void onProgressUpdate(Integer... progress) {

        }

        protected void onPostExecute(Long result) {
            mIsConnecting = false;

            if (mSocket != null && result == 1) {
                mListener.onConnectionSuccess();
            } else {
                mListener.onConnectionFailed("Connection failed " + error);
            }
        }
    }

}