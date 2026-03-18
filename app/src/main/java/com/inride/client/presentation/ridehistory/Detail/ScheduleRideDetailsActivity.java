/*
package com.inride.client.presentation.ridehistory.Detail;

import android.app.Activity;
import android.app.Dialog;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.media.Image;
import android.net.ConnectivityManager;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.Window;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;

import com.google.android.gms.maps.CameraUpdate;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptor;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.LatLngBounds;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.gson.Gson;
import java.util.HashMap;
import com.inride.client.R;
import com.inride.client.presentation.ridehistory.UpcomingRideResponse;
import com.inride.client.core.util.ASSL;
import com.inride.client.core.util.MyApplication;
import com.inride.client.core.base.BaseActivity;
import com.inride.client.core.common.Preferences;
import com.inride.client.core.common.Utils;
import com.inride.client.core.receiver.MyReceiver;
import com.inride.client.core.network.retrofit.ApiClient;
import com.inride.client.core.network.retrofit.ApiInterface;
import com.inride.client.core.network.retrofit.ApiResponseFlags;
import com.squareup.picasso.Picasso;

import de.hdodenhof.circleimageview.CircleImageView;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;


public class ScheduleRideDetailsActivity extends BaseActivity {

	private final String TAG = ScheduleRideDetailsActivity.class.getSimpleName();
	TextView textViewTime,text_call_support,text_cancelRide,textViewEndRideDriverName,textViewDetailsValue;
	CardView relativeLayoutMap;
	GoogleMap mapLite;
	private LatLngBounds.Builder latLngBoundsBuilderPool;
	private final float HOME_MARKER_ZINDEX = 2.0f;
	private ApiInterface apiInterface;
	Context mContext = this;
	TextView tvToolbarTitle;
	private RelativeLayout rr_backView;
	ImageView imgCall;
	String phone_no = "";
	private BroadcastReceiver mReciever = null;
	public void broadcastIntent() {
		registerReceiver(mReciever, new IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION));
	}

	CircleImageView img_ViewProfileImage;

	@Override
	protected void onResume() {
		super.onResume();
	}

	@Override
	protected void onPause() {
		super.onPause();

	}

	@Override
	protected void onCreate(Bundle savedInstanceState) {
		//	setStatusBarColor();
		super.onCreate(savedInstanceState);
		setContentView(R.layout.activity_rides_schedule_detail);
		mReciever = new MyReceiver(this);
		broadcastIntent();
		rr_backView = findViewById(R.id.rr_backView);

		tvToolbarTitle =   findViewById(R.id.tvToolbarTitle);

		text_call_support = findViewById(R.id.text_call_support);
		text_cancelRide = findViewById(R.id.text_cancelRide);
		textViewDetailsValue = findViewById(R.id.textViewDetailsValue);
		textViewEndRideDriverName = findViewById(R.id.textViewEndRideDriverName);
		relativeLayoutMap =  findViewById(R.id.relativeLayoutMap);
		img_ViewProfileImage =  findViewById(R.id.img_ViewProfileImage);
		imgCall =  findViewById(R.id.imgCall);

		apiInterface = ApiClient.getClient().create(ApiInterface.class);


		Intent in = getIntent();
		String pickup_id = 	in.getStringExtra("pickup_id");
		Double latitude =  	in.getDoubleExtra("latitude",0);
		Double longitude =  	in.getDoubleExtra("longitude",0);
		Double op_drop_latitude =  	in.getDoubleExtra("op_drop_latitude",0);
		Double op_drop_longitude =  	in.getDoubleExtra("op_drop_longitude",0);
		String pickup_location_address = 	in.getStringExtra("pickup_location_address");
		String drop_location_address = 	in.getStringExtra("drop_location_address");
		String pickup_time = 	in.getStringExtra("pickup_time");
		String vehical_type = 	in.getStringExtra("vehical_type");
		String status = 	in.getStringExtra("status");
		String fare = String.valueOf(in.getIntExtra("fare",0));
		String driverName = in.getStringExtra("driverName");
		String vehicle_no = in.getStringExtra("vehicle_no");
		String color_text = in.getStringExtra("color_text");
		String driverImgge = in.getStringExtra("dImage");

		if(driverImgge != null && !driverImgge.isEmpty()){


			Picasso.get()
					.load(driverImgge)
					.error(R.drawable.ic_driver)
					.placeholder(R.drawable.ic_driver)
					.into(img_ViewProfileImage);

		}



		String brandName = in.getStringExtra("brand");
		if (brandName==null){
			brandName = "";
		}
		String modelName = in.getStringExtra("model");
		if (modelName==null){
			modelName = "";
		}




		phone_no = in.getStringExtra("phone_no");
		LatLng source = new LatLng(latitude,longitude);
		LatLng destination = new LatLng(op_drop_latitude,op_drop_longitude);
		tvToolbarTitle.setText(pickup_time);


		textViewEndRideDriverName.setText(vehical_type+" "+"("+status+") - "+fare+" "+Preferences.get(mContext,Preferences.CURRENCY));

		if(status.equals("Ride Scheduled")){
 			text_cancelRide.setClickable(true);
			text_cancelRide.setEnabled(true);
			text_cancelRide.setText(mContext.getString(R.string.cancel_ride));
			text_cancelRide.setTextColor(getResources().getColor(R.color.theme_red_color));
			textViewDetailsValue.setVisibility(View.VISIBLE);
			imgCall.setVisibility(View.GONE);
		}else if(status.equals("Cancelled")){
			text_cancelRide.setClickable(false);
			text_cancelRide.setEnabled(false);
			text_cancelRide.setText(status);
			text_cancelRide.setTextColor(getResources().getColor(R.color.grey_dark));
			textViewDetailsValue.setVisibility(View.VISIBLE);
			imgCall.setVisibility(View.GONE);
		}
		else{
			text_cancelRide.setClickable(true);
			text_cancelRide.setEnabled(true);
			text_cancelRide.setText(mContext.getString(R.string.cancel_ride));
			textViewDetailsValue.setText(driverName+" - "+modelName+"\n"+brandName+", "+color_text+", "+vehicle_no);
			textViewDetailsValue.setVisibility(View.VISIBLE);
			imgCall.setVisibility(View.VISIBLE);
		}



		//	new RideTransactionsActivity().CardView_Tab.setVisibility(View.GONE);


		rr_backView.setOnClickListener(new OnClickListener() {
			@Override
			public void onClick(View v) {
				finish();
			}
		});
		text_call_support.setOnClickListener(new OnClickListener() {
			@Override
			public void onClick(View v) {
				String supportNumber =  Preferences.get(ScheduleRideDetailsActivity.this, Preferences.CusetomerSupportNumber);
				Utils.openCallIntent(ScheduleRideDetailsActivity.this,
						supportNumber);
			}
		});
		text_cancelRide.setOnClickListener(new OnClickListener() {
			@Override
			public void onClick(View v) {
				dialogRide(pickup_id);
			}
		});

		imgCall.setOnClickListener(new OnClickListener() {
			@Override
			public void onClick(View view) {
				Utils.openCallIntent(ScheduleRideDetailsActivity.this,
						phone_no);
			}
		});


		runOnUiThread(new Runnable() {
			@Override
			public void run() {

				new Handler().postDelayed(new Runnable() {
					@Override
					public void run() {
						((SupportMapFragment) getSupportFragmentManager().findFragmentById(R.id.mapLite)).getMapAsync(new OnMapReadyCallback() {
							@Override
							public void onMapReady(GoogleMap googleMap) {
								mapLite = googleMap;
								if (mapLite != null) {
									mapLite.getUiSettings().setAllGesturesEnabled(false);
									mapLite.getUiSettings().setZoomControlsEnabled(false);
									mapLite.getUiSettings().setTiltGesturesEnabled(false);
									mapLite.getUiSettings().setMyLocationButtonEnabled(false);
									mapLite.setMapType(GoogleMap.MAP_TYPE_NORMAL);
									mapLite.setOnMarkerClickListener(new GoogleMap.OnMarkerClickListener() {
										@Override
										public boolean onMarkerClick(Marker marker) {
											return true;
										}
									});
									LatLng PickupLatLOng = new LatLng(source.latitude, source.longitude);
									LatLng DropLatLOng = new LatLng(destination.latitude, destination.longitude);
									mapLite.addMarker(
											new MarkerOptions()
													.position(PickupLatLOng)
													.icon(getBitmapFromVector(getApplicationContext(), R.drawable.ic_ride_complete_source)));
									// mapLite.moveCamera(CameraUpdateFactory.newLatLngZoom(new LatLng(PickupLatLOng.latitude, PickupLatLOng.longitude), 20f));
									LatLngBounds.Builder builder = new LatLngBounds.Builder();
									builder.include(PickupLatLOng);

									mapLite.addMarker(
											new MarkerOptions()
													.position(DropLatLOng)
													.icon(getBitmapFromVector(getApplicationContext(), R.drawable.ic_ride_complete_destination)));
									//  mapLite.moveCamera(CameraUpdateFactory.newLatLngZoom(new LatLng(DropLatLOng.latitude, DropLatLOng.longitude), 20f));
									builder.include(DropLatLOng);

									LatLngBounds bounds = builder.build();
									CameraUpdate cu = CameraUpdateFactory.newLatLngBounds(bounds, 100, 100, 5 );
									//  mapLite.animateCamera(cu);
									mapLite.moveCamera(cu);
								}
							}
						});

					}
				},1000);

			}
		});
	}

	public static BitmapDescriptor getBitmapFromVector(@NonNull Context context, @DrawableRes int vectorResourceId) {

		Drawable vectorDrawable = ContextCompat.getDrawable(context, vectorResourceId);
		Bitmap bitmap = Bitmap.createBitmap(50,
				50, Bitmap.Config.ARGB_8888);
		Canvas canvas = new Canvas(bitmap);
		vectorDrawable.setBounds(0, 0, canvas.getWidth(), canvas.getHeight());
		vectorDrawable.draw(canvas);

		return BitmapDescriptorFactory.fromBitmap(bitmap);
	}

	@Override
	public void onBackPressed() {
		finish();
	}
	public static Bitmap createMarkerBitmapForResource(Activity activity, int resourceId){
		float scale = Math.min(ASSL.Xscale(), ASSL.Yscale());
		int width = (int)(90.0f * scale * 0.85f);
		int height = (int)(90.0f * scale * 0.85f);
		Bitmap mDotMarkerBitmap = Bitmap.createBitmap(77, 137, Bitmap.Config.ARGB_8888);
		Canvas canvas = new Canvas(mDotMarkerBitmap);
		Drawable shape = activity.getResources().getDrawable(resourceId);
		shape.setBounds(0, 0, mDotMarkerBitmap.getWidth(), mDotMarkerBitmap.getHeight());
		shape.draw(canvas);
		return mDotMarkerBitmap;
	}
	private void dialogRide(String pickup_id) {
		final Dialog dialog = new Dialog(this, R.style.DialogTheme);
		dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
		dialog.getWindow().setGravity(Gravity.BOTTOM);

		dialog.setCancelable(false);
		dialog.setContentView(R.layout.dialog_cancel_schedule_ride);
		dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
		TextView btnBack = dialog.findViewById(R.id.btnBack);
		ProgressBar pdLoading_view = dialog.findViewById(R.id.pdLoading_view);

		btnBack.setOnClickListener(new OnClickListener() {
			@Override
			public void onClick(View view) {

				dialog.dismiss();
			}
		});

		TextView brnCancel = dialog.findViewById(R.id.brnCancel);

		brnCancel.setOnClickListener(new OnClickListener() {
			@Override
			public void onClick(View view) {

				 deleteUpcomingRide(pickup_id,dialog,pdLoading_view,brnCancel);

			}
		});

		dialog.show();

	}

	public void deleteUpcomingRide(String pickup_id,Dialog dialog,ProgressBar pdLoading_view,TextView brnCancel) {
		if(MyApplication.getInstance().isOnline()) {

			brnCancel.setText("");
			brnCancel.setClickable(false);
			brnCancel.setEnabled(false);
			pdLoading_view.setVisibility(View.VISIBLE);

			String access_token =    Preferences.get(ScheduleRideDetailsActivity.this, Preferences.ACCESS_TOKEN);

			HashMap<String, String> params = new HashMap<>();
			params.put("access_token", access_token);
			params.put("pickup_id",pickup_id);
			Log.i("ScheduledRide","deleteUpcomingRide : params :"+params);
			Call<UpcomingRideResponse> resultCall = apiInterface.deleteScheduleRide(params);
			resultCall.enqueue(new Callback<UpcomingRideResponse>() {
				@Override
				public void onResponse(Call<UpcomingRideResponse> call, Response<UpcomingRideResponse> response) {
					try {

						Gson gson = new Gson();
						String successResponse = gson.toJson(response.body());
						Log.i("OTPparams", "" +successResponse);
						if(response.body().getFlag() == 143)
						{
							dialog.dismiss();
							finish();
						}
						else if(response.body().getFlag()== ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
								response.body().getFlag()==ApiResponseFlags.SESSION_EXPIRED101.getOrdinal()	){

							com.inride.client.core.util.Utils.logoutUser(mContext, ScheduleRideDetailsActivity.this);
						}
						else {
							brnCancel.setText("Yes, cancel");
							brnCancel.setClickable(true);
							brnCancel.setEnabled(true);
							pdLoading_view.setVisibility(View.VISIBLE);
							Toast.makeText(mContext,   getString(R.string.we_are_unable_to_process_your_request), Toast.LENGTH_SHORT).show();
						}
					} catch (Exception exception) {
						exception.printStackTrace();
						Toast.makeText(mContext,   getString(R.string.we_are_unable_to_process_your_request), Toast.LENGTH_SHORT).show();
						brnCancel.setText("Yes, cancel");
						brnCancel.setClickable(true);
						brnCancel.setEnabled(true);
					}
				}

				@Override
				public void onFailure(Call<UpcomingRideResponse> call, Throwable t) {
					// pdLoading.setVisibility(View.GONE);
					brnCancel.setText("Yes, cancel");
					brnCancel.setClickable(true);
					brnCancel.setEnabled(true);
					Toast.makeText(mContext,  getString(R.string.we_are_unable_to_process_your_request), Toast.LENGTH_SHORT).show();
				}
			});
		}


	}

}
*/
