package com.arena.smc.util;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Environment;
import android.preference.PreferenceManager;
import android.widget.Toast;

import com.arena.smc.attach.CachedFileProvider;
import com.arena.smc.sales.DatabaseHandler;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.nio.channels.FileChannel;

public class DatabaseBackManager {

	public static void setBackUp(Context context){
		try {
		   // File sd = Environment.getDataDirectory();
		    File data = Environment.getDataDirectory();
		    //File file = new File(context.getFilesDir(), filename);
//		    if (sd.mkdirs()) {
		        String currentDBPath = "//data//"+ context.getPackageName() +"//databases//"+"sales_db_v_"+ TempData.APP_VERSION_FOR_PUSH+".db";
		        String backupDBPath = "sales_db_v_"+ TempData.APP_VERSION_FOR_PUSH+".db";
		        File currentDB = new File(data, currentDBPath);
		        File backupDB = new File(context.getCacheDir().getPath(), backupDBPath);

		        FileChannel src = new FileInputStream(currentDB).getChannel();
		        FileChannel dst = new FileOutputStream(backupDB).getChannel();
		        dst.transferFrom(src, 0, src.size());
		        src.close();
		        dst.close();
		       // Toast.makeText(context, backupDB.getAbsolutePath().toString(), Toast.LENGTH_LONG).show();
		        setEmail( backupDB,context);
//		    }
		} catch (Exception e) {
		    Toast.makeText(context, e.toString(), Toast.LENGTH_LONG).show();
		}
	}
	
	public static void setEmail(File backupDB,Context context){
		
		SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);

		Intent emailIntent = new Intent(Intent.ACTION_SEND);
		emailIntent.setType("text/plain");
		emailIntent.putExtra(Intent.EXTRA_EMAIL, new String[] {"qc@arena.com.bd","systems@smc-bd.org","tanvir.ahmed@arenaphonebd.net","abu.naser@arenaphonebd.net"});
		emailIntent.putExtra(Intent.EXTRA_SUBJECT, "SMC E_sales backup database");
		emailIntent.putExtra(Intent.EXTRA_TEXT, "User Name : "+prefs.getString("UserName", "NO PREFERENCE"));
		emailIntent.putExtra(Intent.EXTRA_STREAM, Uri.parse("content://" + CachedFileProvider.AUTHORITY + "/" + DatabaseHandler.DATABASE_NAME));
		emailIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
	
		context.startActivity(Intent.createChooser(emailIntent, "Pick an Email provider"));
	}
}
