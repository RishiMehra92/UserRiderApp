package com.inride.android.RideHistory;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.core.widget.NestedScrollView;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.facebook.shimmer.Shimmer;
import com.facebook.shimmer.ShimmerFrameLayout;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.reflect.TypeToken;

import org.json.JSONArray;
import org.json.JSONObject;
import org.w3c.dom.Text;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;

import com.inride.android.HomeUtil;
import com.inride.android.Models.rideHistory.Datum;
import com.inride.android.Models.rideHistory.Datum__1;
import com.inride.android.Models.rideHistory.RideHistoryModel;
import com.inride.android.R;
import com.inride.android.RideHistory.RideDetail.RideDetailActivity;
import com.inride.android.Utils.MyApplication;
import com.inride.android.Wallet.Transaction.Tmodel.RequestTransactionHistoryModel;
import com.inride.android.activity.HomeActivity;
import com.inride.android.activity.SessionExpiredActivity;
import com.inride.android.activity.SplashScreenActivity;
import com.inride.android.common.Preferences;
import com.inride.android.retrofit.ApiClient;
import com.inride.android.retrofit.ApiInterface;
import com.inride.android.retrofit.ApiResponseFlags;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;


public class RideTransactionsFragment extends Fragment implements  SwipeRefreshLayout.OnRefreshListener {

	private final String TAG = RideTransactionsFragment.class.getSimpleName();

	private RelativeLayout relativeLayoutRoot;
	private RecyclerView recyclerViewRideTransactions;
	private LinearLayout linearLayoutNoRides;
	private TextView buttonGetRide;
	private SwipeRefreshLayout swipeRefreshLayout;
	ShimmerFrameLayout shimmer_view_container;
	Handler mHandler = new Handler();
	Context mContext;

	private RideTransactionsAdapter rideTransactionsAdapter;

	ArrayList<Datum> rideInfosList = new ArrayList<>();
	ArrayList<com.inride.android.Models.rideHistory.Datum> rideHistoryList = new ArrayList<>();
	int totalRides = 0;
	int page = 1;
	String previousMonthYear = "";
	String monthYear = "";

	private View rootView;
	private FragmentActivity activity;
	private ApiInterface apiInterface;
	LinearLayoutManager mLayoutManager;

	private boolean loading = true;
	int pastVisiblesItems, visibleItemCount, totalItemCount;
	int pageSize = 20;
	RelativeLayout rr_progress;
	public RideTransactionsFragment(){
	}
	@Override
	public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
		rootView = inflater.inflate(R.layout.fragment_ride_transactions, container, false);
		apiInterface = ApiClient.getClient().create(ApiInterface.class);
		mContext = getActivity();

		activity = getActivity();

		relativeLayoutRoot = (RelativeLayout) rootView.findViewById(R.id.relativeLayoutRoot);

		rideHistoryList = new ArrayList<>();
		totalRides = 0;

		mLayoutManager = new LinearLayoutManager(activity);
		swipeRefreshLayout = (SwipeRefreshLayout) rootView.findViewById(R.id.swipeRefreshLayout);
		shimmer_view_container =  rootView.findViewById(R.id.shimmer_view_container);
		rr_progress =  rootView.findViewById(R.id.rr_progress);
		shimmer_view_container.setShimmer(new Shimmer.AlphaHighlightBuilder().setDuration(2000L).build());
		swipeRefreshLayout.setOnRefreshListener(this);
		swipeRefreshLayout.setColorSchemeResources(R.color.white);
		swipeRefreshLayout.setProgressBackgroundColorSchemeResource(R.color.grey_icon_color);
		swipeRefreshLayout.setSize(SwipeRefreshLayout.DEFAULT);
		recyclerViewRideTransactions = (RecyclerView) rootView.findViewById(R.id.recyclerViewRideTransactions);
		recyclerViewRideTransactions.setLayoutManager(mLayoutManager);



		recyclerViewRideTransactions.addOnScrollListener(new RecyclerView.OnScrollListener() {
			@Override
			public void onScrolled(RecyclerView recyclerView, int dx, int dy) {
				if (dy > 0) { //check for scroll down
					visibleItemCount = mLayoutManager.getChildCount();
					totalItemCount = mLayoutManager.getItemCount();
					pastVisiblesItems = mLayoutManager.findFirstVisibleItemPosition();
					if (loading) {
						if ((visibleItemCount + pastVisiblesItems)  >= totalItemCount) {
							loading = false;
							Log.v("...", "Last Item Wow !");
							rr_progress.setVisibility(View.VISIBLE);
							pageSize = pageSize + 20;
							getRecentRidesAPI(activity, false);
						}
					}
				}
			}
		});




		linearLayoutNoRides = (LinearLayout)rootView.findViewById(R.id.linearLayoutNoRides);
		buttonGetRide = (TextView) rootView.findViewById(R.id.buttonGetRide);
		buttonGetRide.setOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View view) {
				Intent i = new Intent(getContext(), HomeActivity.class);
				i.putExtra("comesFrom","ride");
				startActivity(i);
			}
		});
		linearLayoutNoRides.setVisibility(View.GONE);

		rideTransactionsAdapter = new RideTransactionsAdapter(rideHistoryList, activity,
				new RideTransactionsAdapter.Callback() {
					@Override
					public void onClick(int position, Datum__1 rideInfo) {
						try {
							Intent in = new Intent(getContext(), RideDetailActivity.class);
							in.putExtra("E_id",rideInfo.getEngagementId());
							startActivity(in);

						} catch (Exception e) {
							e.printStackTrace();
						}
					}

					@Override
					public void onShowMoreClick() {
						page = page + 1;
						getRecentRidesAPI(activity, false);
					}
				}, totalRides,1);
		recyclerViewRideTransactions.setAdapter(rideTransactionsAdapter);
		getRecentRidesAPI(activity, true);

		return rootView;
	}



	@Override
	public void onDestroyView() {
		super.onDestroyView();
		if(activity instanceof RideTransactionsActivity){
			//((RideTransactionsActivity)activity).getDrawerLayout().setDrawerLockMode(DrawerLayout.LOCK_MODE_LOCKED_CLOSED);
		}
	}


	private void getRecentRidesAPI(final Activity activity, final boolean refresh) {
		if (MyApplication.getInstance().isOnline()) {
			try {
				String access_token =    Preferences.get(getContext(), Preferences.ACCESS_TOKEN);
				HashMap<String,String> params = new HashMap<>();

				RequestTransactionHistoryModel requestTransactionHistoryModel = new RequestTransactionHistoryModel();
				requestTransactionHistoryModel.setAccessToken(access_token);
				requestTransactionHistoryModel.setAppVersion(String.valueOf(MyApplication.getInstance().appVersion()));
				requestTransactionHistoryModel.setClientId("EEBUOvQq7RRJBxJm");
				requestTransactionHistoryModel.setOperatorToken("249469694e7e17f335cf23e203dd64ba");
				requestTransactionHistoryModel.setLoginType("1");
				requestTransactionHistoryModel.setDeviceType("1");
				requestTransactionHistoryModel.setPage(page);
				requestTransactionHistoryModel.setLocale(Preferences.get(activity, Preferences.KEY_LANGUAGE));
				requestTransactionHistoryModel.setParPageLimit(pageSize);
				requestTransactionHistoryModel.setLatitude(Double.parseDouble(Preferences.get(mContext,Preferences.KEY_LATITUDE)));
				requestTransactionHistoryModel.setLongitude(Double.parseDouble(Preferences.get(mContext,Preferences.KEY_LONGITUDE)));

				new HomeUtil().putDefaultParams(params);
				Call<RideHistoryModel> resultCall = apiInterface.getRecentRides(requestTransactionHistoryModel);
				resultCall.enqueue(new Callback<RideHistoryModel>() {
					@Override
					public void onResponse(Call<RideHistoryModel> call, Response<RideHistoryModel> upcomingRideResponse) {

						new Handler().postDelayed(new Runnable() {
							@Override
							public void run() {
								shimmer_view_container.stopShimmer();
								shimmer_view_container.setVisibility(View.GONE);
							}
						},1000);

						swipeRefreshLayout.setRefreshing(false);
						if(upcomingRideResponse.code()==401){
							loading = false;
							logoutUser();
						}else{
							mHandler.postDelayed(new Runnable() {
								@Override
								public void run() {
									try{
										rr_progress.setVisibility(View.GONE);
										if (upcomingRideResponse.body().getData().size()>0){
											loading = true;
											rideHistoryList = (ArrayList<Datum>) upcomingRideResponse.body().getData();
											totalRides = upcomingRideResponse.body().getData().size();
											rideTransactionsAdapter.notifyList(totalRides,rideHistoryList);
											updateListData();
										}
										else{
											loading = false;
										}

									}catch (Exception e){
										e.printStackTrace();
										updateListData();
									}
								}
							},1000);

						}
					}
					@Override
					public void onFailure(Call<RideHistoryModel> call, Throwable t) {
						shimmer_view_container.stopShimmer();
						loading = false;
						shimmer_view_container.setVisibility(View.GONE);
						swipeRefreshLayout.setRefreshing(false);
						Toast.makeText(getContext(),  getString(R.string.we_are_unable_to_process_your_request), Toast.LENGTH_SHORT).show();
						swipeRefreshLayout.setRefreshing(false);
						updateListData();

					}
				});
			}
			catch (Exception e) {
				loading = false;
				shimmer_view_container.stopShimmer();
				shimmer_view_container.setVisibility(View.GONE);
				e.printStackTrace();
				swipeRefreshLayout.setRefreshing(false);
				updateListData();

			}
		}
	}

	public  void logoutUser() {
		try {
			Preferences.clearPreference(mContext);

			activity.runOnUiThread(new Runnable() {

				@Override
				public void run() {


					Intent intent = new Intent(mContext, SessionExpiredActivity.class);
					intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
					mContext.startActivity(intent);
					activity.finish();

					/*AlertDialog.Builder builder = new AlertDialog.Builder(mContext,AlertDialog.THEME_DEVICE_DEFAULT_LIGHT);
					builder.setMessage(mContext.getResources().getString(R.string.your_login_session_expired)).setTitle(mContext.getResources().getString(R.string.alert));
					builder.setCancelable(false);
					builder.setPositiveButton(getResources().getString(R.string.ok), new DialogInterface.OnClickListener() {
						@Override
						public void onClick(DialogInterface dialog, int which) {
							try {
								dialog.dismiss();
								Intent intent = new Intent(mContext, SplashScreenActivity.class);
								intent.putExtra("no_anim", "yes");
								mContext.startActivity(intent);
								activity.finish();
								activity.overridePendingTransition(
										R.anim.left_in,
										R.anim.left_out);
							} catch (Exception e) {
								Log.i("excption logout",
										e.toString());
							}
						}
					});

					AlertDialog alertDialog = builder.create();
					alertDialog.show();*/
				}
			});

			//TODO commented branch.io
//            Branch.getInstance(cont).logout();

		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public void updateListData(){
		if(page == 1 && rideHistoryList.size()==0){
			linearLayoutNoRides.setVisibility(View.VISIBLE);
		}else{
			linearLayoutNoRides.setVisibility(View.GONE);
		}

	}


	@Override
	public void onRefresh() {
		getRecentRidesAPI(activity, true);
	}



}
