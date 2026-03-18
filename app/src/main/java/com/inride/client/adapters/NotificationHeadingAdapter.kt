package com.inride.client.adapters;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;


import com.inride.client.R;
import com.inride.client.responseModel.notification.Datum;
import com.inride.client.responseModel.notification.Push;

import java.util.ArrayList;

/**
 * Created by shubham on 20/3/25.
 */
public class NotificationHeadingAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

	private ArrayList<Push> rideHistoryItems;
	Context activity;
 	private static final int TYPE_FOOTER = 2;
	private int totalRides;
	private static final int TYPE_ITEM = 1;
	NotifyAdapter	myNotificationAdapter;
	public NotificationHeadingAdapter(Context activity, ArrayList<Push> items, int totalRides) {
		this.activity = activity;
		this.rideHistoryItems = items;
 		this.totalRides = totalRides;
	}

	public void setList(ArrayList<Push> slots, int totalRides){
		this.totalRides = totalRides;
		if (rideHistoryItems.size()>0) {
			int position = rideHistoryItems.size()-1;
			String key = rideHistoryItems.get(position).getKey();
			for (int i = 0; i < slots.size(); i++) {
				String Newkey = slots.get(i).getKey();
				if (Newkey.equalsIgnoreCase(key)){
					rideHistoryItems.get(position).getData().add((Datum) slots.get(i).getData());
				}else {
					rideHistoryItems.add(slots.get(i));
				}
			}
		}else {
			rideHistoryItems.addAll(slots);

		}

		final Handler handler = new Handler(Looper.getMainLooper());
		handler.postDelayed(new Runnable() {
			@Override
			public void run() {
				notifyDataSetChanged();
				myNotificationAdapter.notifyDataSetChanged();
			}
		}, 600);


	}

	@Override
	public int getItemCount() {
		return rideHistoryItems.size();
	}

	@Override
	public void onBindViewHolder(RecyclerView.ViewHolder viewHolder, int i) {
		if (viewHolder instanceof RideInfoViewHolder) {
			RideInfoViewHolder holder = (RideInfoViewHolder) viewHolder;
			final Push itr = rideHistoryItems.get(i);
			holder.textDate_Time.setText(itr.getKey());

			myNotificationAdapter = new NotifyAdapter(activity, (ArrayList<Datum>) itr.getData(),totalRides);
			holder.recyclerInsideTrans.setAdapter(myNotificationAdapter);
			holder.recyclerInsideTrans.setNestedScrollingEnabled(false);

		}

	}

	@Override
	public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup viewGroup, int viewType) {

		View itemView = LayoutInflater.
				from(viewGroup.getContext()).
				inflate(R.layout.list_item_ride_history_heading_new, viewGroup, false);

		return new RideInfoViewHolder(itemView);

	}

	public class RideInfoViewHolder extends RecyclerView.ViewHolder {

		protected TextView textDate_Time;
		RecyclerView recyclerInsideTrans;
		public RideInfoViewHolder(View v) {
			super(v);
			recyclerInsideTrans =  itemView.findViewById(R.id.recyclerInsideTrans);
			recyclerInsideTrans.setLayoutManager(new LinearLayoutManager(activity));
			textDate_Time = (TextView) itemView.findViewById(R.id.textDate_Time);
		}
	}


}