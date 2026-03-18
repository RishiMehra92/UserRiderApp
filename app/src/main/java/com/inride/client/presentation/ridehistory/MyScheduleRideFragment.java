package com.inride.client.presentation.ridehistory;

import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.facebook.shimmer.Shimmer;
import com.facebook.shimmer.ShimmerFrameLayout;
import com.google.gson.Gson;

import java.util.List;
import com.inride.client.R;
import com.inride.client.core.util.MyApplication;
import com.inride.client.presentation.wallet.Transaction.Tmodel.RequestTransactionHistoryModel;
import com.inride.client.core.common.Preferences;
import com.inride.client.core.network.retrofit.ApiClient;
import com.inride.client.core.network.retrofit.ApiInterface;
import com.inride.client.core.network.retrofit.ApiResponseFlags;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;


public class MyScheduleRideFragment extends Fragment/* implements ScheduleRideAdapterInterface*/ {

	private final String TAG = MyScheduleRideFragment.class.getSimpleName();
	private ApiInterface apiInterface;
	RecyclerView rv_schedule_ride;
	LinearLayout tv_no_data,topBar;
	private View rootView;
	private FragmentActivity activity;
	ShimmerFrameLayout shimmer_view_container;
	int page = 1;


	public MyScheduleRideFragment(){
	}



	@Override
	public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
		rootView = inflater.inflate(R.layout.activity_scheduled_ride, container, false);

		activity = getActivity();
		apiInterface = ApiClient.getClient().create(ApiInterface.class);
		rv_schedule_ride = rootView.findViewById(R.id.rv_scheduleRide);
		topBar = rootView.findViewById(R.id.topBar);
		topBar.setVisibility(View.GONE);
		shimmer_view_container =  rootView.findViewById(R.id.shimmer_view_container);
		shimmer_view_container.setShimmer(new Shimmer.AlphaHighlightBuilder().setDuration(2000L).build());


		tv_no_data=rootView.findViewById(R.id.lay_no_data);
		RecyclerView.LayoutManager lm = new LinearLayoutManager(getContext());
		rv_schedule_ride.setLayoutManager(lm);
		getActivity().runOnUiThread(new Runnable() {
			@Override
			public void run() {
				//	getAllUpcomingRide();


			}
		});


		return rootView;
	}
	private void getAllUpcomingRide() {
		if (MyApplication.getInstance().isOnline()) {
			try {
				String access_token =    Preferences.get(getContext(), Preferences.ACCESS_TOKEN);
				RequestTransactionHistoryModel requestTransactionHistoryModel = new RequestTransactionHistoryModel();
				requestTransactionHistoryModel.setAccessToken(access_token);
				requestTransactionHistoryModel.setAppVersion(String.valueOf(MyApplication.getInstance().appVersion()));
				requestTransactionHistoryModel.setClientId("EEBUOvQq7RRJBxJm");
				requestTransactionHistoryModel.setOperatorToken("249469694e7e17f335cf23e203dd64ba");
				requestTransactionHistoryModel.setLoginType("1");
				requestTransactionHistoryModel.setDeviceType("1");
				requestTransactionHistoryModel.setLocale(Preferences.get(activity, Preferences.KEY_LANGUAGE));
				requestTransactionHistoryModel.setPage(page);
				requestTransactionHistoryModel.setParPageLimit(30);
				requestTransactionHistoryModel.setLatitude(Double.parseDouble(Preferences.get(getContext(),Preferences.KEY_LATITUDE)));
				requestTransactionHistoryModel.setLongitude(Double.parseDouble(Preferences.get(getContext(),Preferences.KEY_LONGITUDE)));
				requestTransactionHistoryModel.setParPageLimit(30);


				Call<UpcomingRideResponse> resultCall = apiInterface.upcomingRides(requestTransactionHistoryModel);
				resultCall.enqueue(new Callback<UpcomingRideResponse>() {
					@Override
					public void onResponse(Call<UpcomingRideResponse> call, Response<UpcomingRideResponse> upcomingRideResponse) {

						new Handler().postDelayed(new Runnable() {
							@Override
							public void run() {
								shimmer_view_container.stopShimmer();
								shimmer_view_container.setVisibility(View.GONE);
							}
						},1000);

						new Handler().postDelayed(new Runnable() {
							@Override
							public void run() {
								Gson gson = new Gson();
								String successResponse = gson.toJson(upcomingRideResponse.body());
								Log.i("UpcommingRide",successResponse);
								if(upcomingRideResponse.body().getFlag() == ApiResponseFlags.ACTION_COMPLETE.getOrdinal())
								{
									if(upcomingRideResponse.body().getList().size() > 0)
									{
										rv_schedule_ride.setVisibility(View.VISIBLE);
										tv_no_data.setVisibility(View.GONE);
										updateData(upcomingRideResponse.body().getList());
									}
									else
									{
										rv_schedule_ride.setVisibility(View.GONE);
										tv_no_data.setVisibility(View.VISIBLE);
									}

								}
								else if(upcomingRideResponse.body().getFlag()== ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
										upcomingRideResponse.body().getFlag()==ApiResponseFlags.SESSION_EXPIRED101.getOrdinal()	){

									com.inride.client.core.util.Utils.logoutUser(getContext(), getActivity());
								}

								else
								{
									rv_schedule_ride.setVisibility(View.GONE);
									tv_no_data.setVisibility(View.VISIBLE);
								}
							}
						},1000);

					}
					@Override
					public void onFailure(Call<UpcomingRideResponse> call, Throwable t) {
						shimmer_view_container.stopShimmer();
						shimmer_view_container.setVisibility(View.GONE);
						// pdLoading.setVisibility(View.GONE);
						Toast.makeText(getContext(),  getString(R.string.we_are_unable_to_process_your_request), Toast.LENGTH_SHORT).show();

					}
				});
			}
			catch (Exception e) {
				shimmer_view_container.stopShimmer();
				shimmer_view_container.setVisibility(View.GONE);
				e.printStackTrace();
			}
		}
	}


	/*public void deleteUpcomingRide(String pickup_id)
	{

		HashMap<String,String> param = new HashMap<>();
		param.put("access_token", Data.userData.accessToken);
		param.put("pickup_id",pickup_id);
		Log.i("ScheduledRide","deleteUpcomingRide : params :"+param);
		RestClient.getApiService().deleteScheduleRide(param, new Callback<UpcomingRideResponse>() {
			@Override
			public void success(UpcomingRideResponse upcomingRideResponse, Response response) {
				String responseStr = new String(((TypedByteArray) response.getBody()).getBytes());
				Log.i("ScheduledRide","deleteUpcomingRide : "+responseStr);
				if(upcomingRideResponse.flag == ApiResponseFlags.ACTION_COMPLETE.getOrdinal())
				{
					Toast.makeText(activity, "Successful", Toast.LENGTH_SHORT).show();
					getAllUpcomingRide();
				}


			}

			@Override
			public void failure(RetrofitError error) {
				Toast.makeText(activity, "Fail", Toast.LENGTH_SHORT).show();
			}
		});
	}*/

	public void updateData(List<UpcomingRide> list)
	{
		ScheduleRideAdapter adapter = new ScheduleRideAdapter(getContext(),list);
		adapter.notifyDataSetChanged();
		rv_schedule_ride.setAdapter(adapter);
	}

	@Override
	public void onResume() {
		super.onResume();
		getActivity().runOnUiThread(new Runnable() {
			@Override
			public void run() {
				getAllUpcomingRide();


			}
		});
	}

	/*
	@Override
	public void onClickDelete(String pickup_id) {

		DialogPopup.alertPopupTwoButtonsWithListeners(activity, getString(R.string.are_you_sure_delete_schedule_ride), new View.OnClickListener() {
			@Override
			public void onClick(View v) {
				deleteUpcomingRide(pickup_id);
			}
		});

	}*/
}
