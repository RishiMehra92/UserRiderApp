package com.inride.client.core.database

import android.content.Context
import android.database.Cursor
import android.database.MatrixCursor
import android.database.SQLException
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.inride.client.core.util.AppLogger

class DatabaseAdapter(context: Context?) {
    private val logger = AppLogger.create<DatabaseAdapter>()
    var context: Context? = null
    private var dbh: DatabaseHelper? = null
    private var db: SQLiteDatabase? = null

    init {
        try {
            this.context = context
            dbh = DatabaseHelper(context)
            // sp = context.getSharedPreferences(MY_PREF, 0);
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    @Throws(SQLException::class)
    fun open(): DatabaseAdapter {
        db = dbh!!.getWritableDatabase()
        return this
    }

    @Throws(SQLException::class)
    fun openDatabase(): SQLiteDatabase {
        db = dbh!!.getWritableDatabase()
        return db!!
    }

    fun close() {
        dbh!!.close()
    }

    fun drop() {
        db!!.delete("tbl_notification", null, null)
    }

    fun getData(Query: String): ArrayList<Cursor?> {
        //get writable database
        val sqlDB = dbh!!.getWritableDatabase()
        val columns: Array<String?> = arrayOf<String?>("mesage")
        //an array list of cursor to save two cursors one has results from the query
        //other cursor stores error message if any errors are triggered
        val alc = ArrayList<Cursor?>(2)
        val Cursor2 = MatrixCursor(columns)
        alc.add(null)
        alc.add(null)


        try {
            val maxQuery = Query
            //execute the query results will be save in Cursor c
            val c = sqlDB.rawQuery(maxQuery, null)


            //add value to cursor2
            Cursor2.addRow(arrayOf<Any>("Success"))

            alc.set(1, Cursor2)
            if (null != c && c.getCount() > 0) {
                alc.set(0, c)
                c.moveToFirst()

                return alc
            }
            return alc
        } catch (sqlEx: SQLException) {
            logger.e("Database query exception: ${sqlEx.message}", sqlEx)
            //if any exceptions are triggered save the error message to cursor an return the arraylist
            Cursor2.addRow(arrayOf<Any>("" + sqlEx.message))
            alc.set(1, Cursor2)
            return alc
        } catch (ex: Exception) {
            logger.e("General exception in query: ${ex.message}", ex)

            //if any exceptions are triggered save the error message to cursor an return the arraylist
            Cursor2.addRow(arrayOf<Any>("" + ex.message))
            alc.set(1, Cursor2)

            return alc
        }
    }

    private class DatabaseHelper(context: Context?) :
        SQLiteOpenHelper(context, DB_NAME, null, DB_VERSION) {
        override fun onCreate(db: SQLiteDatabase) {
            db.execSQL(DB_TABLE_LOCATION)
        }

        override fun onUpgrade(db: SQLiteDatabase?, oldVersion: Int, newVersion: Int) {
            when (oldVersion) {
                1 -> {}
            }
        }


        override fun onOpen(db: SQLiteDatabase?) {
            super.onOpen(db)
        }
    }

    companion object {
        const val DB_NAME: String = "InRide.db"
        val DB_VERSION: Int = 1.0.toInt()

        const val KEY_ID: String = "pkId"
        const val KEY_LATITUDE: String = "latitude"
        const val KEY_LONGITUDE: String = "longitude"
        const val KEY_PHONE: String = "phone"
        const val KEY_EXTRA1: String = "extra1"
        const val KEY_EXTRA2: String = "extra2"
        const val KEY_DATE: String = "created_date"
        const val KEY_EXTRA3: String = "extra3"
        const val KEY_EXTRA4: String = "extra4"


        val DB_TABLE_LOCATION: String = "CREATE TABLE IF NOT EXISTS `tbl_location` (\n" +
                KEY_ID + " INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,\n" +
                KEY_LATITUDE + " text,\n" +
                KEY_LONGITUDE + " text,\n" +
                KEY_DATE + " text,\n" +
                KEY_PHONE + " text,\n" +
                KEY_EXTRA1 + " text,\n" +
                KEY_EXTRA2 + " text,\n" +
                KEY_EXTRA3 + " text)"
    }
}
