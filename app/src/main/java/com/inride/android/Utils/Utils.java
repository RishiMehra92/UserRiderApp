package com.inride.android.Utils;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;

import com.google.android.gms.maps.model.LatLng;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

import com.inride.android.Models.hometab.Datum;
import com.inride.android.activity.SessionExpiredActivity;
import com.inride.android.common.Preferences;
import com.inride.android.picker.Country;
import com.inride.android.picker.CountryPicker;
import com.inride.android.responseModel.RecentSearchModel;
import com.inride.android.responseModel.autocompleteResponse.Prediction;

public class Utils {

    public static final String CLIENT_SHARED_SECRET = "gJJi0mlw2iVU5Syu58ImglbNYm0tJKyB";

    public static void hideSoftKeyboard(Activity activity, View searchET) {
        try {
            InputMethodManager mgr = (InputMethodManager) activity.getSystemService(Context.INPUT_METHOD_SERVICE);
            mgr.hideSoftInputFromWindow(searchET.getWindowToken(), 0);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    public static boolean isEmailValid(CharSequence email) {
        return android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches();
    }
    public static void showKeyboard(Activity activity, EditText editText){
        InputMethodManager inputMethodManager = (InputMethodManager)activity.getSystemService(Context.INPUT_METHOD_SERVICE);
        inputMethodManager.showSoftInput(editText, InputMethodManager.SHOW_FORCED);
    }


    public static void logoutUser(Context context, Activity activity) {
        try {
            Preferences.clearPreference(context);

            activity.runOnUiThread(new Runnable() {

                @Override
                public void run() {
                    Intent intent = new Intent(context, SessionExpiredActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    context.startActivity(intent);
                    activity.finish();
                }
            });

            //TODO commented branch.io
//            Branch.getInstance(cont).logout();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }



    public static String retrieveOTPFromSMS(String message){
        String[] arr = message.split("\\ ");
        for(String iarr : arr){
            iarr = iarr.replace(".", "");
            if(iarr.length() >= 3 && checkIfOnlyDigits(iarr)){
                return iarr;
            }
        }
        return "";
    }

    public static void showSoftKeyboard(Activity activity, View searchET){
        try {
            InputMethodManager keyboard = (InputMethodManager) activity.getSystemService(Context.INPUT_METHOD_SERVICE);
            keyboard.showSoftInput(searchET, 0);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void hideKeyboard(Activity activity){
        View view = activity.getCurrentFocus();
        if (view != null) {
            InputMethodManager imm = (InputMethodManager) activity.getSystemService(Context.INPUT_METHOD_SERVICE);
            imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
        }
    }

    public static boolean checkIfOnlyDigits(String strTocheck){
        String regex = "[0-9+]+";
        if(strTocheck.matches(regex)){
            return true;
        }
        else{
            return false;
        }
    }
    public static String retrievePhoneNumberTenChars(String phoneNo, String countryCode){
        phoneNo = phoneNo.replace(" ", "");
        phoneNo = phoneNo.replace("(", "");
        phoneNo = phoneNo.replace("/", "");
        phoneNo = phoneNo.replace(")", "");
        phoneNo = phoneNo.replace("N", "");
        phoneNo = phoneNo.replace(",", "");
        phoneNo = phoneNo.replace("*", "");
        phoneNo = phoneNo.replace(";", "");
        phoneNo = phoneNo.replace("#", "");
        phoneNo = phoneNo.replace("-", "");
        phoneNo = phoneNo.replace(".", "");
        phoneNo = phoneNo.replace(countryCode, "");
        phoneNo = phoneNo.replace("+", "");
        return phoneNo;
    }
    public static boolean validPhoneNumber(String phoneNo){
        if(phoneNo.length() >= 7 && phoneNo.length() <= 14 && checkIfOnlyDigits(phoneNo)){
            return isPhoneValid(phoneNo);
        }
        else{
            return false;
        }
    }
    public static boolean isPhoneValid(CharSequence phone) {
        return android.util.Patterns.PHONE.matcher(phone).matches();
    }
    public static Country getCountry(Context context){
        Country country = CountryPicker.getCountryFromSIM(context);
        return country;
    } public static Country getCountryLocale(Context context){
        Country country = CountryPicker.getCountryLocale(context);
        return country;
    }

    public static String shorAddres(String address) {
        String addressVisible = "";
        if(address.equals("")){
            return  "";
        }else{
            if(address.contains(",")){
                String splitAddress2[] = address.split(",");
                addressVisible = splitAddress2[0]+", "+splitAddress2[1];
            }else if(address.contains("،")){
                String splitAddress2[] = address.split("،");
                addressVisible = splitAddress2[0]+", "+splitAddress2[1];
            }else{
                return address;
            }
        }

        return addressVisible;

    }

    public static boolean isDeviceRooted() {
        return checkRootMethod1() || checkRootMethod2() || checkRootMethod3();
    }
    private static boolean checkRootMethod1() {
        String buildTags = android.os.Build.TAGS;
        return buildTags != null && buildTags.contains("test-keys");
    }
    private static boolean checkRootMethod2() {
        String[] paths = { "/system/app/Superuser.apk", "/sbin/su", "/system/bin/su", "/system/xbin/su", "/data/local/xbin/su", "/data/local/bin/su", "/system/sd/xbin/su",
                "/system/bin/failsafe/su", "/data/local/su" };
        for (String path : paths) {
            if (new File(path).exists()) return true;
        }
        return false;
    }
    private static boolean checkRootMethod3() {
        Process process = null;
        try {
            process = Runtime.getRuntime().exec(new String[] { "/system/xbin/which", "su" });
            BufferedReader in = new BufferedReader(new InputStreamReader(process.getInputStream()));
            if (in.readLine() != null) return true;
            return false;
        } catch (Throwable t) {
            return false;
        } finally {
            if (process != null) process.destroy();
        }
    }


    public  static  void setRecentList(Context context, Prediction list){
        if (Preferences.get(context, Preferences.KEY_RECENT_SEARCH).equals("")) {
            ArrayList<RecentSearchModel> mRecentArray = new ArrayList<>();

            RecentSearchModel mRecentSearchModel = new RecentSearchModel();
            mRecentSearchModel.setLatitude(list.getLat());
            if(list.getDescription().contains(",")){
                String[] splitAddress = list.getDescription().split(",");
                mRecentSearchModel.setName(splitAddress[0]);
            }else{
                mRecentSearchModel.setName(list.getDescription());
            }
            mRecentSearchModel.setLongitude(list.getLng());
            mRecentSearchModel.setPlaceId(list.getPlaceId());
            mRecentSearchModel.setAddress(list.getDescription());
            mRecentSearchModel.setType("recent");
            mRecentArray.add(mRecentSearchModel);
            Gson gson = new GsonBuilder().create();
            String myJson = gson.toJson(mRecentArray);
            Preferences.save(context, Preferences.KEY_RECENT_SEARCH, myJson);
        } else {
            Gson gson = new GsonBuilder().create();
            ArrayList<RecentSearchModel> mRecentArray = gson.fromJson(Preferences.get(context, Preferences.KEY_RECENT_SEARCH), new TypeToken<List<RecentSearchModel>>() {
            }.getType());
            if (mRecentArray != null && mRecentArray.size() > 0) {
                Boolean isAlreadyAdded = false;
                for (int i = 0; i < mRecentArray.size(); i++) {
                    if (mRecentArray.get(i).getLatitude().equals(list.getLat())) {
                        isAlreadyAdded = true;
                        break;
                    }
                }
                if (isAlreadyAdded == false) {
                    if (mRecentArray != null && mRecentArray.size() == 10) {
                        mRecentArray.remove(0);
                    }
                    RecentSearchModel mRecentSearchModel = new RecentSearchModel();
                    mRecentSearchModel.setLatitude(list.getLat());
                    if(list.getDescription().contains(",")){
                        String[] splitAddress = list.getDescription().split(",");
                        mRecentSearchModel.setName(splitAddress[0]);
                    }else{
                        mRecentSearchModel.setName(list.getDescription());
                    }
                    mRecentSearchModel.setLongitude(list.getLng());
                    mRecentSearchModel.setPlaceId(list.getPlaceId());
                    mRecentSearchModel.setAddress(list.getDescription());
                    mRecentSearchModel.setType("recent");
                    mRecentArray.add(mRecentSearchModel);
                    String myJson = gson.toJson(mRecentArray);
                    Preferences.save(context, Preferences.KEY_RECENT_SEARCH, myJson);
                }
            } else {
                if (mRecentArray != null && mRecentArray.size() == 10) {
                    mRecentArray.remove(0);
                }
                RecentSearchModel mRecentSearchModel = new RecentSearchModel();
                mRecentSearchModel.setLatitude(list.getLat());
                if(list.getDescription().contains(",")){
                    String[] splitAddress = list.getDescription().split(",");
                    mRecentSearchModel.setName(splitAddress[0]);
                }else{
                    mRecentSearchModel.setName(list.getDescription());
                }
                mRecentSearchModel.setLongitude(list.getLng());
                mRecentSearchModel.setPlaceId(list.getPlaceId());
                mRecentSearchModel.setAddress(list.getDescription());
                mRecentSearchModel.setType("recent");
                mRecentArray.add(mRecentSearchModel);
                String myJson = gson.toJson(mRecentArray);
                Preferences.save(context, Preferences.KEY_RECENT_SEARCH, myJson);
            }
        }
    }

    public  static  void setSavedAddressOnLocalHomeTab(Context context, com.inride.android.Models.hometab.List list, String typee){
        if (!Preferences.get(context, Preferences.KEY_HOME_TAB_LIST).equals("")) {
            Gson gson = new GsonBuilder().create();
            ArrayList<Datum> mHomeTabList = gson.fromJson(Preferences.get(context, Preferences.KEY_HOME_TAB_LIST), new TypeToken<List<Datum>>() {
            }.getType());
            if (mHomeTabList != null && mHomeTabList.size() > 0) {
                Boolean isAlreadyAdded = false;
                for (int i = 0; i < mHomeTabList.size(); i++) {
                    if(mHomeTabList.get(i).getTypeName().equalsIgnoreCase(typee)){
                        for (int j=0;j<mHomeTabList.get(i).getList().size();j++){
                            if (mHomeTabList.get(i).getList().get(j).getLatitude() == list.getLatitude()) {
                                isAlreadyAdded = true;
                                break;
                            }
                        }
                    }
                }
                if (!isAlreadyAdded) {

                    Boolean isSavedAvailable = false;
                    List<com.inride.android.Models.hometab.List> mHomeTabInside = new ArrayList<>();
                    Datum homeTabMasterList = new Datum();
                    homeTabMasterList.setTypeId(-1);
                    homeTabMasterList.setTypeName(typee);
                    if (mHomeTabList != null && mHomeTabList.size() > 0) {
                        for (int i = 0; i < mHomeTabList.size(); i++) {
                            if(mHomeTabList.get(i).getTypeName().equalsIgnoreCase(typee)){
                                 isSavedAvailable = true;
                                 mHomeTabInside = mHomeTabList.get(i).getList();
                                 break;
                            }
                        }
                    }

                    if(isSavedAvailable){
                        Boolean isCurrentLocationAdded = false;
                        if(mHomeTabInside != null ){
                            for (int k=0;k<mHomeTabInside.size();k++){
                                if(mHomeTabInside.get(k).getAddressName().equals("Current Location")){
                                    isCurrentLocationAdded = true;
                                    break;
                                }
                            }
                        }

                        if(!isCurrentLocationAdded){
                            com.inride.android.Models.hometab.List mTabList = new com.inride.android.Models.hometab.List();
                            mTabList.setAddressName("Current Location");
                            mTabList.setAddressDes("Set your current location");
                            mHomeTabInside.add(0,mTabList);

                            com.inride.android.Models.hometab.List mTabList1 = new com.inride.android.Models.hometab.List();
                            mTabList1.setAddressName("Set On Map");
                            mTabList1.setAddressDes("Set location on map");
                            mHomeTabInside.add(1,mTabList1);
                        }

                        mHomeTabInside.add(2,list);
                    }else{

                        com.inride.android.Models.hometab.List mTabList = new com.inride.android.Models.hometab.List();
                        mTabList.setAddressName("Current Location");
                        mTabList.setAddressDes("Set your current location");
                        mHomeTabInside.add(0,mTabList);

                        com.inride.android.Models.hometab.List mTabList1 = new com.inride.android.Models.hometab.List();
                        mTabList1.setAddressName("Set On Map");
                        mTabList1.setAddressDes("Set location on map");
                        mHomeTabInside.add(1,mTabList1);

                        mHomeTabInside.add(2,list);
                        homeTabMasterList.setList(mHomeTabInside);
                        if(typee.equals("Recent")){
                            mHomeTabList.add(1,homeTabMasterList);
                        }else{
                            mHomeTabList.add(0,homeTabMasterList);
                        }
                    }
                    String myJson = gson.toJson(mHomeTabList);
                    Preferences.save(context, Preferences.KEY_HOME_TAB_LIST, myJson);
                }
            }
        }
    }


    public  static  void deleteSavedAddres(Context context, int addressID, String typee){
        if (!Preferences.get(context, Preferences.KEY_HOME_TAB_LIST).equals("")) {
            Gson gson = new GsonBuilder().create();
            ArrayList<Datum> mHomeTabList = gson.fromJson(Preferences.get(context, Preferences.KEY_HOME_TAB_LIST), new TypeToken<List<Datum>>() {
            }.getType());
            if (mHomeTabList != null && mHomeTabList.size() > 0) {
                Boolean isAlreadyAdded = false;
                for (int i = 0; i < mHomeTabList.size(); i++) {
                    if(mHomeTabList.get(i).getTypeName().equalsIgnoreCase(typee)){
                        for (int j=0;j<mHomeTabList.get(i).getList().size();j++){
                            if (mHomeTabList.get(i).getList().get(j).getAddressID() == addressID) {
                                mHomeTabList.get(i).getList().remove(j);
                                if(mHomeTabList.get(i).getList().size() == 2){
                                    mHomeTabList.remove(i);
                                }
                                break;
                            }
                        }
                    }
                }


                String myJson = gson.toJson(mHomeTabList);
                Preferences.save(context, Preferences.KEY_HOME_TAB_LIST, myJson);
            }
        }
    }



    public  static List<com.inride.android.Models.hometab.List> getSavedAddres(Context context){
        ArrayList<com.inride.android.Models.hometab.List> mSavedLocationList = new ArrayList<>();
        if (!Preferences.get(context, Preferences.KEY_HOME_TAB_LIST).equals("")) {
            Gson gson = new GsonBuilder().create();
            ArrayList<Datum> mHomeTabList = gson.fromJson(Preferences.get(context, Preferences.KEY_HOME_TAB_LIST), new TypeToken<List<Datum>>() {
            }.getType());
            if (mHomeTabList != null && mHomeTabList.size() > 0) {
                for (int i = 0; i < mHomeTabList.size(); i++) {
                    if(mHomeTabList.get(i).getTypeName().equalsIgnoreCase("Saved")){
                        for (int j=2;j<mHomeTabList.get(i).getList().size();j++){
                            mSavedLocationList.add(mHomeTabList.get(i).getList().get(j));
                        }
                    }
                }
            }
        }

        return  mSavedLocationList;
    }


    public static List<LatLng> getLatLngListFromOSM(String result){
        try {
            final JSONObject json = new JSONObject(result);
            JSONArray routeArray = json.getJSONArray("routes");
            JSONObject routes = routeArray.getJSONObject(0);
            JSONArray legs = routes.getJSONArray("legs");
            JSONObject legs0 = legs.getJSONObject(0);
            JSONArray steps = legs0.getJSONArray("steps");
            List<LatLng> list = new ArrayList<>();
            if(steps != null && steps.length()>0){
                for (int i=0;i<steps.length();i++){
                    JSONObject insideStep = steps.getJSONObject(i);
                    JSONObject maneuver = insideStep.getJSONObject("maneuver");
                    JSONArray mLocationArray = maneuver.getJSONArray("location");
                    LatLng m = new LatLng(Double.parseDouble(mLocationArray.get(1).toString()),Double.parseDouble(mLocationArray.get(0).toString()));
                    list.add(m);

                    JSONArray intersect = insideStep.getJSONArray("intersections");
                    if(intersect != null && intersect.length()>0){
                        for (int j=0;j<intersect.length();j++){
                            JSONObject insideIntersect = intersect.getJSONObject(j);
                            JSONArray mInsideLocationArray = insideIntersect.getJSONArray("location");
                            LatLng m1 = new LatLng(Double.parseDouble(mInsideLocationArray.get(1).toString()),Double.parseDouble(mInsideLocationArray.get(0).toString()));
                            list.add(m1);
                        }
                    }
                }
            }
            Log.d("listSIZEEE",list.size()+"");

//			JSONObject overviewPolylines = routes.getJSONObject("overview_polyline");
//			String encodedString = overviewPolylines.getString("points");
//			List<LatLng> list = MapUtils.decodeDirectionsPolyline(encodedString);
//			Log.d("listSIZEEE",list.size()+"");
//			if(list != null){
//				for (int i=0;i<list.size();i++){
//					Log.d("listSIZEEE",list.get(i).latitude+"");
//				}
//			}

            return list;
        }
        catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<LatLng>();
        }
    }

    public static int dpToPx(Context context, int dp) {
        DisplayMetrics displayMetrics = context.getResources().getDisplayMetrics();
        int px = Math.round(dp * (displayMetrics.xdpi / DisplayMetrics.DENSITY_DEFAULT));
        return px;
    }

}



