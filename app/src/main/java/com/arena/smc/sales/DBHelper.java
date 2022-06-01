package com.arena.smc.sales;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DBHelper extends SQLiteOpenHelper {

	  public DBHelper(Context context) {
	    super(context, "database.db", null, 1);
	  }
	  @Override
	  public void onCreate(SQLiteDatabase db) {
	   // final String position = "CREATE TABLE test (" +
	            //"test TEXT NOT NULL);";
	    //db.execSQL(position);
	  }
	@Override
	public void onUpgrade(SQLiteDatabase arg0, int arg1, int arg2) {
		// TODO Auto-generated method stub
		
	}
	
	}

	