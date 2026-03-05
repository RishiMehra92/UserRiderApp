package com.inride.client.RdieCancel;

import android.app.Activity;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Color;
import android.net.ConnectivityManager;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import com.google.gson.Gson;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;

import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import com.inride.client.HomeUtil;
import com.inride.client.Models.LoginOtp.LastEngagementInfo;
import com.inride.client.Models.SettleUserDebt;
import com.inride.client.R;
import com.inride.client.Utils.ASSL;
import com.inride.client.Utils.MyApplication;
import com.inride.client.activity.BaseActivity;
import com.inride.client.presentation.home.HomeActivityNew;
import com.inride.client.common.Preferences;
import com.inride.client.receiver.MyReceiver;
import com.inride.client.retrofit.ApiClient;
import com.inride.client.retrofit.ApiInterface;
import com.inride.client.retrofit.ApiResponseFlags;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;


public class RideCancellationActivity extends BaseActivity {

	private final String TAG = RideCancellationActivity.class.getSimpleName();

	RelativeLayout relative;
	Boolean isROR = false;

	NonScrollListView listViewCancelOptions;
	CancelOptionsListAdapter cancelOptionsListAdapter;

	boolean otherChecked = false;


	TextView buttonCancelRide,buttonnotclock;


	ScrollView scrollView;
	RelativeLayout linearLayoutMain;

	private ApiInterface apiInterface;
	Context mContext = this;
	ProgressBar pdLoading;
	ArrayList<CancelOption> options = new ArrayList<CancelOption>();
	TextView tvToolbarTitle;
	private RelativeLayout rr_backView;
	private BroadcastReceiver mReciever = null;
	public void broadcastIntent() {
		registerReceiver(mReciever, new IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION));
	}

	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		setContentView(R.layout.activity_cancel_ride);

		mReciever = new MyReceiver(this);
		broadcastIntent();
		tvToolbarTitle =   findViewById(R.id.tvToolbarTitle);
		buttonnotclock =   findViewById(R.id.button_show);
		tvToolbarTitle.setText(mContext.getString(R.string.oh_no_what_went_wrong));
		rr_backView = (RelativeLayout) findViewById(R.id.rr_backView);
		rr_backView.setOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View v) {
				performBackPressed();
			}
		});

		isROR = getIntent().getBooleanExtra("isROR",false);

		relative = (RelativeLayout) findViewById(R.id.relative);
		listViewCancelOptions = (NonScrollListView) findViewById(R.id.listViewCancelOptions);
		cancelOptionsListAdapter = new CancelOptionsListAdapter(RideCancellationActivity.this);
		listViewCancelOptions.setAdapter(cancelOptionsListAdapter);
		pdLoading = (ProgressBar) findViewById(R.id.pdLoading);

		buttonCancelRide = (TextView) findViewById(R.id.buttonCancelRide);
		scrollView = (ScrollView) findViewById(R.id.scrollView);
		linearLayoutMain = (RelativeLayout) findViewById(R.id.linearLayoutMain);



		apiInterface = ApiClient.getClient().create(ApiInterface.class);

		try{
			JSONObject jObj = new JSONObject(Preferences.get(mContext,Preferences.CANCELATION_REASON));
			JSONArray jsonArray = jObj.getJSONArray("reasons");
			if(jsonArray != null && jsonArray.length()>0){
				for (int i = 0;i<jsonArray.length();i++){
					options.add(new CancelOption(jsonArray.get(i).toString()));
				}
			}
		}catch (Exception e){
			options.add(new CancelOption("Driver is late"));
			options.add(new CancelOption("Driver denied duty"));
			options.add(new CancelOption("Changed my mind"));
			options.add(new CancelOption("Booked another auto"));
			e.printStackTrace();
		}




		buttonCancelRide.setOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View v) {
				if(options != null) {
					String cancelReasonsStr = "";
					for (int i = 0; i < options.size(); i++) {
						if (options.get(i).checked) {
							cancelReasonsStr = options.get(i).name;
							break;
						}
					}
					if ("".equalsIgnoreCase(cancelReasonsStr)) {
						Toast.makeText(RideCancellationActivity.this, getString(R.string.please_select_one_reason), Toast.LENGTH_SHORT).show();
					} else {

						cancelRideAPI(RideCancellationActivity.this, cancelReasonsStr, "");
					}
				}

			}
		});

		setCancellationOptions();

	}



	private void setCancellationOptions() {
		try {
			if(options != null){
				for(int i=0; i<options.size(); i++){
					options.get(i).checked = false;
				}

				otherChecked = false;
				updateCheckBoxes();
			}
			else{
				performBackPressed();
			}
		} catch (Exception e) {
			e.printStackTrace();
			performBackPressed();
		}
	}


	public void performBackPressed(){
		finish();
		overridePendingTransition(R.anim.left_in, R.anim.left_out);
	}

	@Override
	public void onBackPressed() {
		performBackPressed();
		super.onBackPressed();
	}



	@Override
	public void onDestroy() {
		super.onDestroy();
		ASSL.closeActivity(relative);
		System.gc();
	}



	class ViewHolderCancelOption {
		TextView textViewCancelOption;
		ImageView imageViewCancelOptionCheck;
		LinearLayout relative;
		int id;
	}

	class CancelOptionsListAdapter extends BaseAdapter {
		LayoutInflater mInflater;
		ViewHolderCancelOption holder;
		Context context;

		public CancelOptionsListAdapter(Context context) {
			this.context = context;
			this.mInflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
		}

		@Override
		public int getCount() {
			try {
				return options.size();
			} catch (Exception e) {
				e.printStackTrace();
				return 0;
			}
		}

		@Override
		public Object getItem(int position) {
			return position;
		}

		@Override
		public long getItemId(int position) {
			return position;
		}

		@Override
		public View getView(int position, View convertView, ViewGroup parent) {
			if (convertView == null) {
				holder = new ViewHolderCancelOption();
				convertView = mInflater.inflate(R.layout.list_item_cancel_option, null);

				holder.textViewCancelOption = (TextView) convertView.findViewById(R.id.textViewCancelOption);
				holder.imageViewCancelOptionCheck = (ImageView) convertView.findViewById(R.id.imageViewCancelOptionCheck);
				holder.relative = (LinearLayout) convertView.findViewById(R.id.relative);
				holder.relative.setTag(holder);
				convertView.setTag(holder);
			} else {
				holder = (ViewHolderCancelOption) convertView.getTag();
			}

			holder.id = position;



			holder.textViewCancelOption.setText(options.get(position).name);

			if(options.get(position).checked){
				holder.relative.setBackgroundColor(Color.WHITE);
				holder.imageViewCancelOptionCheck.setImageResource(R.drawable.ic_selected_radio);
			}
			else{
				holder.relative.setBackgroundColor(Color.TRANSPARENT);
				holder.imageViewCancelOptionCheck.setImageResource(R.drawable.ic_radio_button);
			}

			holder.relative.setOnClickListener(new View.OnClickListener() {

				@Override
				public void onClick(View v) {
					buttonnotclock.setVisibility(View.GONE);
					buttonCancelRide.setVisibility(View.VISIBLE);
					holder = (ViewHolderCancelOption) v.getTag();
					for(int i=0; i<options.size(); i++){
						if(holder.id == i){
							options.get(i).checked = true;
						}
						else{
							options.get(i).checked = false;
						}
					}
					otherChecked = false;
					updateCheckBoxes();
				}
			});

			return convertView;
		}
	}

	private void updateCheckBoxes(){

		cancelOptionsListAdapter.notifyDataSetChanged();
	}

	private void cancelRideAPI(final Activity activity, final String reasons, final String addtionalReason){

		if (MyApplication.getInstance().isOnline()) {
			try {
				String access_token =    Preferences.get(this, Preferences.ACCESS_TOKEN);
				buttonCancelRide.setText("");
				pdLoading.setVisibility(View.VISIBLE);
				HashMap<String, String> params = new HashMap<>();
				params.put("access_token", access_token);
				params.put("reasons", reasons);
				params.put("addn_reason", addtionalReason);

				if(!Preferences.get(mContext,Preferences.LAST_ENGAGEMENT_DATA).equals("")) {
					Gson gson = new GsonBuilder().create();
					LastEngagementInfo lastEngagementInfo = gson.fromJson(Preferences.get(mContext, Preferences.LAST_ENGAGEMENT_DATA), new TypeToken<LastEngagementInfo>() {
					}.getType());

					params.put("op_drop_latitude", lastEngagementInfo.getOpDropLatitude()+"");
					params.put("op_drop_longitude",lastEngagementInfo.getOpDropLongitude()+"");
				}

				String lat =  Preferences.get(this, Preferences.KEY_LATITUDE);
				String longt =   Preferences.get(this, Preferences.KEY_LONGITUDE);
				params.put("latitude", "" + lat);
				params.put("longitude", "" + longt);
				if(isROR){
					params.put("is_ror", "1");
				}
				new HomeUtil().putDefaultParams(params);
				Log.i("OTPparams", "" + new JSONObject(params));
				Call<SettleUserDebt> resultCall = apiInterface.cancelRideByCustomer(params);
				resultCall.enqueue(new Callback<SettleUserDebt>() {
					@Override
					public void onResponse(Call<SettleUserDebt> call, Response<SettleUserDebt> response) {

						Gson gson = new Gson();
						String successResponse = gson.toJson(response.body());
						Log.i("OTPparams", "" + successResponse);
						int flag = 0;
						try {
							JSONObject jObj = new JSONObject(successResponse);
							flag = jObj.getInt("flag");
							if (ApiResponseFlags.ACTION_FAILED.getOrdinal() == flag) {
								pdLoading.setVisibility(View.GONE);
								Toast.makeText(activity,jObj.getString("error"),Toast.LENGTH_SHORT).show();
							} else if (ApiResponseFlags.RIDE_CANCELLED_BY_CUSTOMER.getOrdinal() == flag) {
								//Toast.makeText(mContext, "Ride has been cancelled", Toast.LENGTH_SHORT).show();
								Intent in = new Intent(mContext, HomeActivityNew.class);
								in.putExtra("RideCancel","Yes");
								startActivity(in);
								finishAffinity();
								pdLoading.setVisibility(View.GONE);
							} else  if(response.body().getFlag()== ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
									response.body().getFlag()==ApiResponseFlags.SESSION_EXPIRED101.getOrdinal()	){
								buttonCancelRide.setText(getString(R.string.cancel_ride));
								pdLoading.setVisibility(View.GONE);
								com.inride.client.Utils.Utils.logoutUser(mContext, RideCancellationActivity.this);
							}
							else if(response.body().getFlag()== ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal()){
								buttonCancelRide.setText(getString(R.string.cancel_ride));
								somethingWentWrongDialog();
								pdLoading.setVisibility(View.GONE);
							}
							else {
								Intent in = new Intent(mContext, HomeActivityNew.class);
								startActivity(in);
								finishAffinity();
								in.putExtra("RideCancel","Yes");
								pdLoading.setVisibility(View.GONE);
							}
						} catch (JSONException e) {
							e.printStackTrace();
							pdLoading.setVisibility(View.GONE);
						}
					}
					@Override
					public void onFailure(Call<SettleUserDebt> call, Throwable t) {
						pdLoading.setVisibility(View.GONE);
						buttonCancelRide.setText(getString(R.string.cancel_ride));

						somethingWentWrongDialog();	}
				});
			}
			catch (Exception e) {
				e.printStackTrace();
				buttonCancelRide.setText(getString(R.string.cancel_ride));

				Toast.makeText(mContext, "Exception", Toast.LENGTH_SHORT).show();
			}
		}
	}

}
