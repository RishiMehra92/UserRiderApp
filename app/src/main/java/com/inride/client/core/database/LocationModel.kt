package com.inride.client.core.database

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import com.google.android.gms.maps.model.LatLng
import java.text.SimpleDateFormat
import java.util.Calendar
import com.inride.client.core.util.AppLogger

class LocationModel(context: Context?) {
    private val logger = AppLogger.create<LocationModel>()
    //-- Database --
    var dbAdapter: DatabaseAdapter
    var db: SQLiteDatabase? = null
    var objContext: Context?
    var id: Int = 0
    var latitude: String? = null
    var longitude: String? = null
    var createDate: String? = null
    var phone: String? = null
    var extra1: String? = null
    var extra2: String? = null
    var extra3: String? = null


    init {
        dbAdapter = DatabaseAdapter(context)
        objContext = context
    }

    fun open() {
        db = dbAdapter.openDatabase()
    }

    fun close() {
        dbAdapter.close()
    }

    /**
     * This method is used to insert employee in table
     * 
     * @param locationModel
     * @return
     */
    fun insert(locationModel: LocationModel): Long {
        open()

        val c = Calendar.getInstance()
        val df0 = SimpleDateFormat("yyyy-MM-dd HH:mm:ss")
        val getDate = df0.format(c.getTime())
        if (checkAlreadyInserted(locationModel, getDate)) {
            val initialValues = ContentValues()
            initialValues.put(DatabaseAdapter.KEY_LATITUDE, locationModel.latitude)
            initialValues.put(DatabaseAdapter.KEY_LONGITUDE, locationModel.longitude)
            initialValues.put(DatabaseAdapter.KEY_DATE, getDate)
            initialValues.put(DatabaseAdapter.KEY_PHONE, locationModel.phone)
            initialValues.put(DatabaseAdapter.KEY_EXTRA1, locationModel.extra1)
            initialValues.put(DatabaseAdapter.KEY_EXTRA2, locationModel.extra2)
            val inserted_id = db!!.insert("tbl_location", null, initialValues)
            return inserted_id
        } else {
            return 0
        }
    }


    fun checkAlreadyInserted(locationModel: LocationModel, getDate: String?): Boolean {
        open()
        val cursor = db!!.rawQuery(
            "SELECT " + DatabaseAdapter.KEY_LATITUDE + " FROM tbl_location WHERE " + DatabaseAdapter.KEY_LATITUDE + "= '" + locationModel.latitude + "' " +
                    "AND " + DatabaseAdapter.KEY_DATE + "= '" + getDate + "' ",
            null
        )
        if (cursor != null && !cursor.isClosed()) {
            if (cursor.getCount() == 0) {
                cursor.close()
                return true
            } else {
                // return false;
                return true
            }
        }
        //return false;
        return true
    }

    val latLngArray: MutableList<LatLng?>
        get() {
            open()

            val OutletListArray =
                ArrayList<LatLng?>()

            var sql = ""

            sql = "SELECT * FROM tbl_location WHERE 1 ORDER BY " + DatabaseAdapter.KEY_ID + " ASC"


            /*if (selectedTime.equals("1")) {
        sql = "SELECT * FROM tbl_sensor WHERE " + DatabaseAdapter.KEY_TOPIC + "= '" + topic + "' AND " + DatabaseAdapter.KEY_SENSOR_TYPE + "= '" + sensor_type + "' AND " + DatabaseAdapter.KEY_DATE + " > (SELECT DATETIME('now', '-1 hour')) ORDER BY " + DatabaseAdapter.KEY_ID + " ASC";
    } else if (selectedTime.equals("2")) {
        sql = "SELECT * FROM tbl_sensor WHERE  " + DatabaseAdapter.KEY_TOPIC + "= '" + topic + "' AND " + DatabaseAdapter.KEY_SENSOR_TYPE + "= '" + sensor_type + "' AND " + DatabaseAdapter.KEY_DATE + " > (SELECT DATETIME('now', '-1 day')) ORDER BY " + DatabaseAdapter.KEY_ID + " ASC";
    } else if (selectedTime.equals("3")) {
        sql = "SELECT * FROM tbl_sensor WHERE " + DatabaseAdapter.KEY_TOPIC + "= '" + topic + "' AND " + DatabaseAdapter.KEY_SENSOR_TYPE + "= '" + sensor_type + "' AND " + DatabaseAdapter.KEY_DATE + " > (SELECT DATETIME('now', '-7 day')) ORDER BY " + DatabaseAdapter.KEY_ID + " ASC";
    } else {
        return OutletListArray;
    }*/
            logger.d("SQL_QUERY: $sql")

            // Array for adding json value
            val cursor = db!!.rawQuery(sql, null)
            if (cursor != null && !cursor.isClosed()) {
                if (cursor.moveToFirst()) {
                    do {
                        val latLng =
                            LatLng(
                                cursor.getString(cursor.getColumnIndex(DatabaseAdapter.KEY_LATITUDE))
                                    .toDouble(),
                                cursor.getString(cursor.getColumnIndex(DatabaseAdapter.KEY_LONGITUDE))
                                    .toDouble()
                            )

                        OutletListArray.add(latLng)
                    } while (cursor.moveToNext())
                }
                if (cursor != null && !cursor.isClosed()) {
                    cursor.close()
                    close()
                }

                logger.d("SQL_RESPONSE size: ${OutletListArray.size}")
                return OutletListArray
            }
            return OutletListArray
        }


    fun deleteLocationData(): Boolean {
        open()
        return db!!.delete("tbl_location", null, null) > 0
    }
}
