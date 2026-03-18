package com.inride.client.presentation.wallet.PayoutHistory;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.inride.client.R;
import com.inride.client.core.util.DateOperations;
import com.inride.client.presentation.wallet.payoutlist.PayloutListResponse;
import com.inride.client.core.common.Preferences;

import java.util.ArrayList;

/**
 * Created by shubham on 10/6/24.
 */
public class PayoutHistoryAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

	private static final int TYPE_FOOTER = 2;
	private static final int TYPE_ITEM = 1;
	private Context context;
	private ArrayList<PayloutListResponse.Datum> transactionInfoList;
	private Callback callback;
	int toalRides = 0;

	public PayoutHistoryAdapter(Context context, ArrayList<PayloutListResponse.Datum> transactionInfoList,
                                Callback callback, int totalRides) {
		this.context = context;
		this.transactionInfoList = transactionInfoList;
		this.callback = callback;
		this.toalRides = totalRides;
	}

	public void notifyList(int totalRide, ArrayList<PayloutListResponse.Datum> mTransactionList){
		transactionInfoList.clear();
		transactionInfoList.addAll(mTransactionList);
		this.toalRides = totalRide;
		this.notifyDataSetChanged();
	}

	@Override
	public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
		if (viewType == TYPE_FOOTER) {
			View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.list_item_show_more, parent, false);
			return new ViewFooterHolder(v, context);
		} else{
			View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.list_item_payout_history, parent, false);
			return new ViewHolder(v, context);
		}
	}


	@Override
	public void onBindViewHolder(RecyclerView.ViewHolder viewholder, int position) {
		PayloutListResponse.Datum payoutList = transactionInfoList.get(position);

		if(viewholder instanceof ViewHolder && payoutList != null) {
			ViewHolder holder = (ViewHolder) viewholder;
			holder.tvPaymentRequest.setText(payoutList.getCreatedAt());
			holder.tvAmount.setText(Preferences.get(context,Preferences.CURRENCY)+" "+payoutList.getAmount());
			holder.tvStatus.setText(payoutList.getPayout_status_text());

			holder.tvDate.setText(DateOperations.convertDateViaFormat(payoutList.getCreatedAt()));
			if(payoutList.getAdminComment() != null){
				holder.tvStatement.setText(payoutList.getAdminComment());
			}else{
				holder.tvStatement.setText("");
			}
		}
		else if(viewholder instanceof ViewFooterHolder){
			ViewFooterHolder holder = (ViewFooterHolder) viewholder;
			holder.relativeLayoutShowMore.setOnClickListener(new View.OnClickListener() {
				@Override
				public void onClick(View v) {
					callback.onShowMoreClick();
				}
			});
		}

	}

	@Override
	public int getItemCount() {
		if (transactionInfoList == null || transactionInfoList.size() == 0) {
			return 0;
		} else {
			if (toalRides > transactionInfoList.size()) {
				return transactionInfoList.size() + 1;
			} else {
				return transactionInfoList.size();
			}
		}
	}

	@Override
	public int getItemViewType(int position) {
		if (isPositionFooter(position)) {
			return TYPE_FOOTER;
		}
		return TYPE_ITEM;
	}

	private boolean isPositionFooter(int position) {
		return position == transactionInfoList.size();
	}

	private PayloutListResponse.Datum getItem(int position) {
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
		public TextView tvStatement;

		public ViewHolder(View convertView, Context context) {
			super(convertView);
			tvPaymentRequest = (TextView) convertView.findViewById(R.id.tvPaymentRequest);
			tvAmount = (TextView) convertView.findViewById(R.id.tvAmount);
			tvStatus = (TextView) convertView.findViewById(R.id.tvStatus);
			tvDate = (TextView) convertView.findViewById(R.id.tvDate);
			tvStatement = (TextView) convertView.findViewById(R.id.tvStatement);
		}
	}


	public class ViewFooterHolder extends RecyclerView.ViewHolder {
		public LinearLayout relativeLayoutShowMore;
		public TextView textViewShowMore;
		public ViewFooterHolder(View convertView, Context context) {
			super(convertView);
			relativeLayoutShowMore =  convertView.findViewById(R.id.relativeLayoutShowMore);
			textViewShowMore = (TextView) convertView.findViewById(R.id.textViewShowMore);
			textViewShowMore.setText(context.getResources().getString(R.string.show_more));
		}
	}

	public interface Callback{
		void onShowMoreClick();
	}

}
