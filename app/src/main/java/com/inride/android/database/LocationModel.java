package com.inride.android.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.google.android.gms.maps.model.LatLng;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class LocationModel {
    //-- Database --
    DatabaseAdapter dbAdapter;
    SQLiteDatabase db;
    Context objContext;
    int id;
    private String latitude, longitude, createDate, phone, extra1, extra2,extra3;


    public LocationModel(Context context) {
        dbAdapter = new DatabaseAdapter(context);
        objContext = context;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getLatitude() {
        return latitude;
    }

    public void setLatitude(String latitude) {
        this.latitude = latitude;
    }

    public String getLongitude() {
        return longitude;
    }

    public void setLongitude(String longitude) {
        this.longitude = longitude;
    }

    public String getCreateDate() {
        return createDate;
    }

    public void setCreateDate(String createDate) {
        this.createDate = createDate;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getExtra1() {
        return extra1;
    }

    public void setExtra1(String extra1) {
        this.extra1 = extra1;
    }

    public String getExtra2() {
        return extra2;
    }

    public void setExtra2(String extra2) {
        this.extra2 = extra2;
    }

    public String getExtra3() {
        return extra3;
    }

    public void setExtra3(String extra3) {
        this.extra3 = extra3;
    }

    public void open() {
        db = dbAdapter.openDatabase();
    }

    public void close() {
        dbAdapter.close();
    }

    /**
     * This method is used to insert employee in table
     *
     * @param locationModel
     * @return
     */
    public long insert(LocationModel locationModel) {
        open();

        Calendar c = Calendar.getInstance();
        SimpleDateFormat df0 = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String getDate = df0.format(c.getTime());
        if(checkAlreadyInserted(locationModel,getDate)){
            ContentValues initialValues = new ContentValues();
            initialValues.put(DatabaseAdapter.KEY_LATITUDE, locationModel.getLatitude());
            initialValues.put(DatabaseAdapter.KEY_LONGITUDE, locationModel.getLongitude());
            initialValues.put(DatabaseAdapter.KEY_DATE, getDate);
            initialValues.put(DatabaseAdapter.KEY_PHONE, locationModel.getPhone());
            initialValues.put(DatabaseAdapter.KEY_EXTRA1, locationModel.getExtra1());
            initialValues.put(DatabaseAdapter.KEY_EXTRA2, locationModel.getExtra2());
            long inserted_id = db.insert("tbl_location", null, initialValues);
            return inserted_id;
        }else{
            return 0;
        }
    }


    public Boolean checkAlreadyInserted(LocationModel locationModel,String getDate) {

        open();
        Cursor cursor = db.rawQuery(
                "SELECT " + DatabaseAdapter.KEY_LATITUDE + " FROM tbl_location WHERE " + DatabaseAdapter.KEY_LATITUDE + "= '" + locationModel.getLatitude() + "' " +
                "AND " + DatabaseAdapter.KEY_DATE + "= '" + getDate+"' "
                , null);
        if (cursor != null && !cursor.isClosed()) {
            if (cursor.getCount() == 0) {
                cursor.close();
                return true;
            } else {
               // return false;
                return true;
            }
        }
        //return false;
        return true;

    }

    public List<LatLng> getLatLngArray() {
        open();

        ArrayList<LatLng> OutletListArray = new ArrayList<>();

        String sql = "";

        sql = "SELECT * FROM tbl_location WHERE 1 ORDER BY " + DatabaseAdapter.KEY_ID + " ASC";


        /*if (selectedTime.equals("1")) {
            sql = "SELECT * FROM tbl_sensor WHERE " + DatabaseAdapter.KEY_TOPIC + "= '" + topic + "' AND " + DatabaseAdapter.KEY_SENSOR_TYPE + "= '" + sensor_type + "' AND " + DatabaseAdapter.KEY_DATE + " > (SELECT DATETIME('now', '-1 hour')) ORDER BY " + DatabaseAdapter.KEY_ID + " ASC";
        } else if (selectedTime.equals("2")) {
            sql = "SELECT * FROM tbl_sensor WHERE  " + DatabaseAdapter.KEY_TOPIC + "= '" + topic + "' AND " + DatabaseAdapter.KEY_SENSOR_TYPE + "= '" + sensor_type + "' AND " + DatabaseAdapter.KEY_DATE + " > (SELECT DATETIME('now', '-1 day')) ORDER BY " + DatabaseAdapter.KEY_ID + " ASC";
        } else if (selectedTime.equals("3")) {
            sql = "SELECT * FROM tbl_sensor WHERE " + DatabaseAdapter.KEY_TOPIC + "= '" + topic + "' AND " + DatabaseAdapter.KEY_SENSOR_TYPE + "= '" + sensor_type + "' AND " + DatabaseAdapter.KEY_DATE + " > (SELECT DATETIME('now', '-7 day')) ORDER BY " + DatabaseAdapter.KEY_ID + " ASC";
        } else {
            return OutletListArray;
        }*/
        System.out.println("SHUBHAM_SQL_QUERY---" + sql);

        // Array for adding json value
        Cursor cursor = db.rawQuery(sql, null);
        if (cursor != null && !cursor.isClosed()) {
            if (cursor.moveToFirst()) {
                do {
                    LatLng latLng = new LatLng(Double.parseDouble(cursor.getString(cursor.getColumnIndex(DatabaseAdapter.KEY_LATITUDE))),
                            Double.parseDouble(cursor.getString(cursor.getColumnIndex(DatabaseAdapter.KEY_LONGITUDE))));

                    OutletListArray.add(latLng);
                } while (cursor.moveToNext());
            }
            if (cursor != null && !cursor.isClosed()) {
                cursor.close();
                close();
            }

            System.out.println("SQL_RESPONSE---" + OutletListArray.size());
            return OutletListArray;
        }
        return OutletListArray;

    }


    public boolean deleteLocationData() {
        open();
        return db.delete("tbl_location", null, null) > 0;
    }


}
