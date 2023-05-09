package com.inride.android.database;

import android.content.Context;
import android.database.Cursor;
import android.database.MatrixCursor;
import android.database.SQLException;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import java.util.ArrayList;

public class DatabaseAdapter {

    public static final String DB_NAME = "InRide.db";
    public static final int DB_VERSION = (int) 1.0;

    public static final String KEY_ID = "pkId";
    public static final String KEY_LATITUDE = "latitude";
    public static final String KEY_LONGITUDE = "longitude";
    public static final String KEY_PHONE = "phone";
    public static final String KEY_EXTRA1 = "extra1";
    public static final String KEY_EXTRA2 = "extra2";
    public static final String KEY_DATE = "created_date";
    public static final String KEY_EXTRA3 = "extra3";
    public static final String KEY_EXTRA4 = "extra4";


    public static final String DB_TABLE_LOCATION = "CREATE TABLE IF NOT EXISTS `tbl_location` (\n" +
            KEY_ID + " INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,\n" +
            KEY_LATITUDE + " text,\n" +
            KEY_LONGITUDE + " text,\n" +
            KEY_DATE + " text,\n" +
            KEY_PHONE + " text,\n" +
            KEY_EXTRA1 + " text,\n" +
            KEY_EXTRA2 + " text,\n" +
            KEY_EXTRA3 + " text)";



    Context context;
    private DatabaseHelper dbh;
    private SQLiteDatabase db;

    public DatabaseAdapter(Context context) {
        try {
            this.context = context;
            dbh = new DatabaseHelper(context);
            // sp = context.getSharedPreferences(MY_PREF, 0);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public DatabaseAdapter open() throws SQLException {
        db = dbh.getWritableDatabase();
        return this;
    }

    public SQLiteDatabase openDatabase() throws SQLException {
        db = dbh.getWritableDatabase();
        return db;
    }

    public void close() {
        dbh.close();
    }

    public void drop() {
        db.delete("tbl_notification", null, null);
    }

    public ArrayList<Cursor> getData(String Query) {
        //get writable database
        SQLiteDatabase sqlDB = dbh.getWritableDatabase();
        String[] columns = new String[]{"mesage"};
        //an array list of cursor to save two cursors one has results from the query
        //other cursor stores error message if any errors are triggered
        ArrayList<Cursor> alc = new ArrayList<>(2);
        MatrixCursor Cursor2 = new MatrixCursor(columns);
        alc.add(null);
        alc.add(null);


        try {
            String maxQuery = Query;
            //execute the query results will be save in Cursor c
            Cursor c = sqlDB.rawQuery(maxQuery, null);


            //add value to cursor2
            Cursor2.addRow(new Object[]{"Success"});

            alc.set(1, Cursor2);
            if (null != c && c.getCount() > 0) {


                alc.set(0, c);
                c.moveToFirst();

                return alc;
            }
            return alc;
        } catch (SQLException sqlEx) {
            Log.d("printing exception", sqlEx.getMessage());
            //if any exceptions are triggered save the error message to cursor an return the arraylist
            Cursor2.addRow(new Object[]{"" + sqlEx.getMessage()});
            alc.set(1, Cursor2);
            return alc;
        } catch (Exception ex) {

            Log.d("printing exception", ex.getMessage());

            //if any exceptions are triggered save the error message to cursor an return the arraylist
            Cursor2.addRow(new Object[]{"" + ex.getMessage()});
            alc.set(1, Cursor2);

            return alc;
        }
    }

    private static class DatabaseHelper extends SQLiteOpenHelper {
        public DatabaseHelper(Context context) {
            super(context, DB_NAME, null, DB_VERSION);
        }

        @Override
        public void onCreate(SQLiteDatabase db) {
            db.execSQL(DB_TABLE_LOCATION);
        }

        @Override
        public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
            switch (oldVersion) {
                case 1:
//                    if (newVersion > oldVersion) {
//                        db.execSQL("ALTER TABLE tbl_sensor ADD COLUMN mac_value Text ");
//                    }
                    break;
            }
        }



        @Override
        public void onOpen(SQLiteDatabase db) {
            super.onOpen(db);
        }
    }
}
