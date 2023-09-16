package com.inride.android.common;

import static java.lang.Math.abs;
import static java.lang.Math.atan;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.drawable.Drawable;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.target.CustomTarget;
import com.bumptech.glide.request.transition.Transition;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.model.BitmapDescriptor;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.inride.android.Models.driveNearby.Datum;
import com.inride.android.Models.driveNearby.MapUtils;
import com.inride.android.Models.hometab.List;
import com.inride.android.Models.regionfare.Driver;

import java.util.ArrayList;

import kotlin.jvm.internal.Intrinsics;

public class ZoomIcon {

    public static void setIconAsPerZoomLevel(Context mContext,int zoomLevel, Driver mMarkerList,LatLng pastLatLngRide,LatLng newLatLngRide){

        Log.e("setIconAsPerZoomLevel",mMarkerList.getDriverId()+","+mMarkerList.getMarker().isVisible()+"");
        if(zoomLevel  <= 12){
            Log.e("zoomLevel 120",zoomLevel+"");

            Glide.with(mContext)
                    .asBitmap()
                    .load(mMarkerList.getHistoryIcon())
                    .into(new CustomTarget<Bitmap>(35,67) {
                        @Override
                        public void onResourceReady(@NonNull Bitmap resource11, @Nullable Transition<? super Bitmap> transition) {
                            try{
                                mMarkerList.getMarker().setIcon(BitmapDescriptorFactory.fromBitmap(resource11));
                                if(newLatLngRide != null && pastLatLngRide != null){
                                    float rotation = getRotation(pastLatLngRide,newLatLngRide);
                                    if (!Float.isNaN(rotation)) {
                                        mMarkerList.getMarker().setRotation(rotation);
                                    }
                                }
                            }catch (Exception e){
                                e.printStackTrace();
                            }

                            Log.e("onResourceReady","fsdfdsfds");
                        }

                        @Override
                        public void onLoadCleared(@Nullable Drawable placeholder) {
                            Log.e("sdfdsfds","fsdfdsfds");
                        }

                    });
        }
        else if(zoomLevel <= 14){
            Log.e("zoomLevel14",zoomLevel+"");

            Glide.with(mContext)
                    .asBitmap()
                    .load(mMarkerList.getHistoryIcon())
                    .into(new CustomTarget<Bitmap>(40,76) {
                        @Override
                        public void onResourceReady(@NonNull Bitmap resource11, @Nullable Transition<? super Bitmap> transition) {
                            try{
                                mMarkerList.getMarker().setIcon(BitmapDescriptorFactory.fromBitmap(resource11));
                                if(newLatLngRide != null && pastLatLngRide != null){
                                    float rotation = getRotation(pastLatLngRide,newLatLngRide);
                                    if (!Float.isNaN(rotation)) {
                                        mMarkerList.getMarker().setRotation(rotation);
                                    }
                                }
                            }catch (Exception e){
                                e.printStackTrace();
                            }

                            Log.e("onResourceReady","fsdfdsfds");
                        }

                        @Override
                        public void onLoadCleared(@Nullable Drawable placeholder) {
                            Log.e("sdfdsfds","fsdfdsfds");
                        }
                    });

        }
        else if(zoomLevel <= 16){
            Log.e("zoomLevel16",zoomLevel+"");

            Glide.with(mContext)
                    .asBitmap()
                    .load(mMarkerList.getHistoryIcon())
                    .into(new CustomTarget<Bitmap>(50,95) {
                        @Override
                        public void onResourceReady(@NonNull Bitmap resource11, @Nullable Transition<? super Bitmap> transition) {
                            try{
                                mMarkerList.getMarker().setIcon(BitmapDescriptorFactory.fromBitmap(resource11));
                                if(newLatLngRide != null && pastLatLngRide != null){
                                    float rotation = getRotation(pastLatLngRide,newLatLngRide);
                                    if (!Float.isNaN(rotation)) {
                                        mMarkerList.getMarker().setRotation(rotation);
                                    }
                                }
                            }catch (Exception e){
                                e.printStackTrace();
                            }

                            Log.e("onResourceReady","fsdfdsfds");
                        }

                        @Override
                        public void onLoadCleared(@Nullable Drawable placeholder) {
                            Log.e("sdfdsfds","fsdfdsfds");
                        }
                    });
        }
        else if(zoomLevel  <= 21){
            Log.e("zoomLevel18",zoomLevel+"");
            Glide.with(mContext)
                    .asBitmap()
                    .load(mMarkerList.getHistoryIcon())
                    .into(new CustomTarget<Bitmap>(60,114) {
                        @Override
                        public void onResourceReady(@NonNull Bitmap resource11, @Nullable Transition<? super Bitmap> transition) {
                            try{
                                mMarkerList.getMarker().setIcon(BitmapDescriptorFactory.fromBitmap(resource11));
                                if(newLatLngRide != null && pastLatLngRide != null){
                                    float rotation = getRotation(pastLatLngRide,newLatLngRide);
                                    if (!Float.isNaN(rotation)) {
                                        mMarkerList.getMarker().setRotation(rotation);
                                    }
                                }
                            }catch (Exception e){
                                e.printStackTrace();
                            }

                            Log.e("onResourceReady","fsdfdsfds");
                        }

                        @Override
                        public void onLoadCleared(@Nullable Drawable placeholder) {
                            Log.e("sdfdsfds","fsdfdsfds");
                        }
                    });
        }
    }


    public static void setIconAsPerZoomLevelCategory(String type,Context mContext, int zoomLevel, Driver mMarkerList,
                                                     LatLng pastLatLngRide, LatLng newLatLngRide){
        Log.e("setIconAsPerZoomLevelCategory",type+","+mMarkerList.getDriverId()+","+mMarkerList.getMarker().isVisible()+"");

        if(zoomLevel  <= 12){
            Log.e("zoomLevel 120",zoomLevel+"");
            Log.e("zoomLevel 120",mMarkerList.getHistoryIcon()+"");

            Glide.with(mContext)
                    .asBitmap()
                    .load(mMarkerList.getHistoryIcon())
                    .into(new CustomTarget<Bitmap>(35,67) {
                        @Override
                        public void onResourceReady(@NonNull Bitmap resource11, @Nullable Transition<? super Bitmap> transition) {
                            try{
                                if(mMarkerList.getMarker() != null){
                                    mMarkerList.getMarker().setIcon(BitmapDescriptorFactory.fromBitmap(resource11));
                                    if(newLatLngRide != null && pastLatLngRide != null){
                                        float rotation = getRotation(pastLatLngRide,newLatLngRide);
                                        if (!Float.isNaN(rotation)) {
                                            mMarkerList.getMarker().setRotation(rotation);
                                        }
                                    }
                                }
                            }catch (Exception e){
                                e.printStackTrace();
                            }


                            Log.e("onResourceReady","fsdfdsfds");
                        }

                        @Override
                        public void onLoadCleared(@Nullable Drawable placeholder) {
                            Log.e("sdfdsfds","fsdfdsfds");
                        }

                    });
        }
        else if(zoomLevel <= 14){
            Log.e("zoomLevel14",zoomLevel+"");

            Glide.with(mContext)
                    .asBitmap()
                    .load(mMarkerList.getHistoryIcon())
                    .into(new CustomTarget<Bitmap>(40,76) {
                        @Override
                        public void onResourceReady(@NonNull Bitmap resource11, @Nullable Transition<? super Bitmap> transition) {
                            try{
                                if(mMarkerList.getMarker() != null) {
                                    mMarkerList.getMarker().setIcon(BitmapDescriptorFactory.fromBitmap(resource11));
                                    if (newLatLngRide != null && pastLatLngRide != null) {
                                        float rotation = getRotation(pastLatLngRide, newLatLngRide);
                                        if (!Float.isNaN(rotation)) {
                                            mMarkerList.getMarker().setRotation(rotation);
                                        }
                                    }
                                }
                            }catch (Exception e){
                                e.printStackTrace();
                            }

                            Log.e("onResourceReady","fsdfdsfds");
                        }

                        @Override
                        public void onLoadCleared(@Nullable Drawable placeholder) {
                            Log.e("sdfdsfds","fsdfdsfds");
                        }
                    });

        }
        else if(zoomLevel <= 16){
            Log.e("zoomLevel16",zoomLevel+"");

            Glide.with(mContext)
                    .asBitmap()
                    .load(mMarkerList.getHistoryIcon())
                    .into(new CustomTarget<Bitmap>(50,95) {
                        @Override
                        public void onResourceReady(@NonNull Bitmap resource11, @Nullable Transition<? super Bitmap> transition) {
                            try{
                                if(mMarkerList.getMarker() != null) {
                                    mMarkerList.getMarker().setIcon(BitmapDescriptorFactory.fromBitmap(resource11));
                                    if (newLatLngRide != null && pastLatLngRide != null) {
                                        float rotation = getRotation(pastLatLngRide, newLatLngRide);
                                        if (!Float.isNaN(rotation)) {
                                            mMarkerList.getMarker().setRotation(rotation);
                                        }
                                    }
                                }
                            }catch (Exception e){
                                e.printStackTrace();
                            }

                            Log.e("onResourceReady","fsdfdsfds");
                        }

                        @Override
                        public void onLoadCleared(@Nullable Drawable placeholder) {
                            Log.e("sdfdsfds","fsdfdsfds");
                        }
                    });
        }
        else if(zoomLevel  <= 21){
            Log.e("zoomLevel18",zoomLevel+"");
            Glide.with(mContext)
                    .asBitmap()
                    .load(mMarkerList.getHistoryIcon())
                    .into(new CustomTarget<Bitmap>(60,114) {
                        @Override
                        public void onResourceReady(@NonNull Bitmap resource11, @Nullable Transition<? super Bitmap> transition) {
                            try{
                                if(mMarkerList.getMarker() != null) {
                                    mMarkerList.getMarker().setIcon(BitmapDescriptorFactory.fromBitmap(resource11));
                                    if (newLatLngRide != null && pastLatLngRide != null) {
                                        float rotation = getRotation(pastLatLngRide, newLatLngRide);
                                        if (!Float.isNaN(rotation)) {
                                            mMarkerList.getMarker().setRotation(rotation);
                                        }
                                    }
                                }
                            }catch (Exception e){
                                e.printStackTrace();
                            }

                            Log.e("onResourceReady","fsdfdsfds");
                        }

                        @Override
                        public void onLoadCleared(@Nullable Drawable placeholder) {
                            Log.e("sdfdsfds","fsdfdsfds");
                        }
                    });
        }
    }


    public static Float getRotation(LatLng start, LatLng end) {
        Double latDifference = abs(start.latitude - end.latitude);
        Double lngDifference = abs(start.longitude - end.longitude);
        float rotation = -1F;
        if(start.latitude < end.latitude && start.longitude < end.longitude){
            rotation = (float) Math.toDegrees(atan(lngDifference / latDifference));
        }
        if(start.latitude >= end.latitude && start.longitude < end.longitude) {
            rotation = (float) (90 - Math.toDegrees(atan(lngDifference / latDifference)) + 90);
        }
        if(start.latitude >= end.latitude && start.longitude >= end.longitude)  {
            rotation = (float) (Math.toDegrees(atan(lngDifference / latDifference)) + 180);
        }
        if(start.latitude < end.latitude && start.longitude >= end.longitude) {
            rotation =
                    (float) (90 - Math.toDegrees(atan(lngDifference / latDifference)) + 270);
        }
        return rotation;
    }


}
