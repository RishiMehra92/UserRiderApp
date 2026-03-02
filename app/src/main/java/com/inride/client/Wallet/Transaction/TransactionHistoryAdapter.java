package com.inride.client.Wallet.Transaction;

import android.app.Activity;
import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.recyclerview.widget.RecyclerView;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.inride.client.HomeUtil;
import com.inride.client.R;
import com.inride.client.Utils.DateOperations;
import com.inride.client.Utils.MyApplication;
import com.inride.client.Utils.Utils;
import com.inride.client.Wallet.TransactionModel.Tnx;
import com.inride.client.Wallet.UpdateP.UpdatePay;
import com.inride.client.Wallet.payoutlist.PayloutListResponse;
import com.inride.client.presentation.home.HomeActivity;
import com.inride.client.common.Preferences;
import com.inride.client.retrofit.ApiClient;
import com.inride.client.retrofit.ApiInterface;
import com.inride.client.retrofit.ApiResponseFlags;

import org.json.JSONObject;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.TimeZone;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Created by shubham on 10/6/24.
 */
public class TransactionHistoryAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

	private static final int TYPE_FOOTER = 2;
	private static final int TYPE_ITEM = 1;
	private Context context;
	private boolean isRecentRideClick;
	private ArrayList<Tnx> transactionInfoList;
	public TransactionHistoryAdapter(Context context, ArrayList<Tnx> transactionInfoList,boolean isRecentRideClick) {
		this.context = context;
		this.transactionInfoList = transactionInfoList;
		this.isRecentRideClick = isRecentRideClick;

	}

	public void notifyList(int totalRide, ArrayList<Tnx> mTransactionList){
		transactionInfoList.clear();
		transactionInfoList.addAll(mTransactionList);
		this.notifyDataSetChanged();
	}

	@Override
	public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {

		View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.list_item_transaction_history, parent, false);
		return new ViewHolder(v, context);

	}


	public   String  convertDate(String  originalDateString) {
		try {
			SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'");
			inputFormat.setTimeZone(TimeZone.getTimeZone("UTC"));
			Date date = inputFormat.parse(originalDateString);
			SimpleDateFormat outputFormat = new SimpleDateFormat("dd-MMM-yyyy", Locale.ENGLISH);
			String formattedDate = outputFormat.format(date).toLowerCase();
			return  formattedDate;

		} catch (ParseException e) {
			e.printStackTrace();
			return originalDateString;
		}
	}


	public String timeFromat (String originalDateString) {
		try {
			SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'");
			//inputFormat.setTimeZone(TimeZone.getTimeZone());
			Date date = inputFormat.parse(originalDateString);
			SimpleDateFormat outputFormat = new SimpleDateFormat("h:mm a", Locale.ENGLISH);
			String formattedTime = outputFormat.format(date);
			return  formattedTime;
		} catch (ParseException e) {
			return  originalDateString;
		}
	}


	@Override
	public void onBindViewHolder(RecyclerView.ViewHolder viewholder, int position) {
		Tnx payoutList = transactionInfoList.get(position);


		ViewHolder holder = (ViewHolder) viewholder;

		holder.tvAmount.setText(Preferences.get(context,Preferences.CURRENCY)+" "+payoutList.getAmount());
		holder.tvDate.setText(convertDate(payoutList.getCreatedOn()));
		holder.tvTime.setText(timeFromat(payoutList.getCreatedOn()));

		String userID = Preferences.get(context, Preferences.KEY_USER_ID);




		if (isRecentRideClick){
			holder.llButtonView.setVisibility(View.GONE);
			holder.tvStatus.setVisibility(View.GONE);
			if (userID.equals(payoutList.getReceiverId().toString())){
				holder.tvPaymentRequest.setText(R.string.received_from);
				holder.tvName.setText(payoutList.getSender_name());
				holder.tvMobile.setText(payoutList.getSender_no());
			}else{
				holder.tvPaymentRequest.setText(R.string.send_too);
				holder.tvName.setText(payoutList.getReceiver_name());
				holder.tvMobile.setText(payoutList.getReceiver_no());
			}
		}else{

			if (userID.equals(payoutList.getSenderId().toString())){
				holder.tvPaymentRequest.setText(R.string.request_to);
				holder.tvName.setText(payoutList.getReceiver_name());
				holder.tvMobile.setText(payoutList.getReceiver_no());
			}else{
				holder.tvPaymentRequest.setText(R.string.request_from);
				holder.tvName.setText(payoutList.getSender_name());
				holder.tvMobile.setText(payoutList.getSender_no());
			}

			holder.tvStatus.setVisibility(View.VISIBLE);
			if (payoutList.getTnxStatus()==1){
				if (userID.equals(payoutList.getSenderId().toString())){
					holder.llButtonView.setVisibility(View.GONE);

				}else{
					holder.llButtonView.setVisibility(View.VISIBLE);
				}
				holder.tvStatus.setText(R.string.pending_txt);


			} else if (payoutList.getTnxStatus()==2) {
				holder.llButtonView.setVisibility(View.GONE);
				holder.tvStatus.setText(R.string.reject);
			}else if (payoutList.getTnxStatus()==3) {
				holder.llButtonView.setVisibility(View.GONE);
				holder.tvStatus.setText(R.string.timeout);
			}else if (payoutList.getTnxStatus()==4) {
				holder.llButtonView.setVisibility(View.GONE);
				holder.tvStatus.setText(R.string.approved);
			}


		}

		holder.relAccept.setOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View v) {
				updateTransaction(""+payoutList.getId(),"4",holder);
			}
		});

		holder.ll_reject.setOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View v) {

				updateTransaction(""+payoutList.getId(),"2",holder);

			}
		});


	}

	@Override
	public int getItemCount() {
		return transactionInfoList.size();
	}

	@Override
	public int getItemViewType(int position) {

		return TYPE_ITEM;
	}

	private boolean isPositionFooter(int position) {
		return position == transactionInfoList.size();
	}

	private Tnx getItem(int position) {
		if (isPositionFooter(position)) {
			return null;
		}
		return transactionInfoList.get(position);
	}



	public class ViewHolder extends RecyclerView.ViewHolder {
		public TextView tvPaymentRequest;
		public TextView tvAmount;
		public TextView tvStatus;
		public TextView tvDate;
		public TextView tvName;
		public TextView tvReject;
		public TextView tvAccept;
		public TextView tvMobile;
		public TextView tvTime;
		public LinearLayout llButtonView;
		public RelativeLayout relAccept;
		public RelativeLayout ll_reject;
		public ProgressBar pdLoadingA;
		public ProgressBar pdLoadingB;

		public ViewHolder(View convertView, Context context) {
			super(convertView);
			tvPaymentRequest = (TextView) convertView.findViewById(R.id.tvPaymentRequest);
			tvAmount = (TextView) convertView.findViewById(R.id.tvAmount);
			tvStatus = (TextView) convertView.findViewById(R.id.tvStatus);
			tvAccept = (TextView) convertView.findViewById(R.id.tvAccept);
			tvDate = (TextView) convertView.findViewById(R.id.tvDate);
			tvName = (TextView) convertView.findViewById(R.id.tvName);
			tvReject = (TextView) convertView.findViewById(R.id.tvReject);
			tvMobile = (TextView) convertView.findViewById(R.id.tvMobile);
			tvTime = (TextView) convertView.findViewById(R.id.tvTime);
			llButtonView = (LinearLayout) convertView.findViewById(R.id.llButtonView);
			relAccept = (RelativeLayout) convertView.findViewById(R.id.relAccept);
			ll_reject = (RelativeLayout) convertView.findViewById(R.id.ll_reject);
			pdLoadingA = (ProgressBar) convertView.findViewById(R.id.pdLoadingA);
			pdLoadingB = (ProgressBar) convertView.findViewById(R.id.pdLoadingB);
		}
	}


	private void updateTransaction(String pID,String TnxStatus,ViewHolder holder) {
		try {
			if (MyApplication.getInstance().isOnline()) {

				if (TnxStatus.equals("4")){
					holder.pdLoadingA.setVisibility(View.VISIBLE);
					holder.tvAccept.setText("");
				}else {
					holder.pdLoadingB.setVisibility(View.VISIBLE);
					holder.tvReject.setText("");
				}
				HashMap<String, String> params = new HashMap<String, String>();
				params.put("access_token", Preferences.get(context, Preferences.ACCESS_TOKEN));
				params.put("client_id", "EEBUOvQq7RRJBxJm");
				params.put("latitude", Preferences.get(context,Preferences.KEY_LATITUDE) + "");
				params.put("longitude", Preferences.get(context,Preferences.KEY_LONGITUDE) + "");
				params.put("payment_id",pID);
				params.put("tnx_status", TnxStatus);

				new HomeUtil().putDefaultParams(params);
				Log.i("callDriverProfile-Prams", "" + new JSONObject(params));
				ApiInterface apiInterface = ApiClient.getClient().create(ApiInterface.class);
				Call<UpdatePay> resultCall = apiInterface.updateTxnPayment(params);
				resultCall.enqueue(new Callback<UpdatePay>() {
					@Override
					public void onResponse(Call<UpdatePay> call, Response<UpdatePay> response) {
						try {

							Gson gson = new Gson();
							String jsonString  = gson.toJson(response.body());
							Log.d("TransactionResponse",""+jsonString);

                            if (200 == response.body().getFlag()) {
                                try{
//									if (TnxStatus.equalsIgnoreCase("1")){
//										holder.pdLoadingA.setVisibility(View.GONE);
//										holder.tvAccept.setText("");
//									}else {
//										holder.pdLoadingB.setVisibility(View.GONE);
//										holder.tvReject.setText("");
//									}

											((TransferHistoryActivity)context).getTransferHistory("0");


								}catch (Exception e){
                                    e.printStackTrace();
                                }
                            }
                            else if (ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() == response.body().getFlag() ||
                                    ApiResponseFlags.SESSION_EXPIRED101.getOrdinal() == response.body().getFlag()) {
                                Utils.logoutUser(context, (Activity) context);
								if (TnxStatus.equalsIgnoreCase("1")){
									holder.pdLoadingA.setVisibility(View.GONE);
									holder.tvAccept.setText(R.string.accept);
								}else {
									holder.pdLoadingB.setVisibility(View.GONE);
									holder.tvReject.setText(R.string.reject);
								}
                            }  else {
								Toast.makeText(context, ""+response.body().getMessage(), Toast.LENGTH_SHORT).show();
								if (TnxStatus.equalsIgnoreCase("1")){
									holder.pdLoadingA.setVisibility(View.GONE);
									holder.tvAccept.setText(R.string.accept);
								}else {
									holder.pdLoadingB.setVisibility(View.GONE);
									holder.tvReject.setText(R.string.reject);
								}
							}
						} catch (Exception e) {
							e.printStackTrace();
							if (TnxStatus.equalsIgnoreCase("1")){
								holder.pdLoadingA.setVisibility(View.GONE);
								holder.tvAccept.setText(R.string.accept);
							}else {
								holder.pdLoadingB.setVisibility(View.GONE);
								holder.tvReject.setText(R.string.reject);
							}
						}
					}
					@Override
					public void onFailure(Call<UpdatePay> call, Throwable t) {
						t.printStackTrace();

						if (TnxStatus.equalsIgnoreCase("1")){
							holder.pdLoadingA.setVisibility(View.GONE);
							holder.tvAccept.setText(R.string.accept);
						}else {
							holder.pdLoadingB.setVisibility(View.GONE);
							holder.tvReject.setText(R.string.reject);
						}


					}
				});
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
	}






}
