package com.inride.client.adapters;

import android.content.Context;
import android.content.Intent;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;
import com.inride.client.Models.settingModel.SideMenu;
import com.inride.client.R;
import com.inride.client.presentation.home.HomeActivityNew;
import com.inride.client.common.Preferences;
import com.inride.client.common.Utils;
import com.inride.client.presentation.notification.NotificationCenterActivityNew;
import com.inride.client.presentation.promotion.PromotionActivityNew;
import com.inride.client.presentation.ridehistory.RideTransactionsActivityNew;
import com.inride.client.presentation.ticket.TicketActivityNew;
import com.inride.client.presentation.wallet.WalletBalanceActivityNew;

public class MenuListAdapter extends RecyclerView.Adapter<MenuListAdapter.ViewHolder> {
    List<SideMenu> userData;
    Context context;
    DrawerLayout mDrawerLayout;

    public MenuListAdapter(List<SideMenu> userData, Context activity, DrawerLayout mDrawerLayout) {
        this.userData = userData;
        this.context = activity;
        this.mDrawerLayout = mDrawerLayout;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater layoutInflater = LayoutInflater.from(parent.getContext());
        View view = layoutInflater.inflate(R.layout.list_item_menu, parent, false);
        ViewHolder viewHolder = new ViewHolder(view);
        return viewHolder;
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        final SideMenu menuList = userData.get(position);
        holder.tvMenuTitle.setText(menuList.getName());
        if (menuList.getTag().equals("offers")) {
            holder.imgIcon.setImageResource(R.drawable.promotion_new);
            if (Preferences.getInt(context, Preferences.IS_NEW_PROMO) == 1) {
                holder.imgMenuTitleNew.setVisibility(View.VISIBLE);
            } else {
                holder.imgMenuTitleNew.setVisibility(View.GONE);
            }
        } else if (menuList.getTag().equals("wallet")) {
            holder.imgIcon.setImageResource(R.drawable.payments_new);
        } else if (menuList.getTag().equals("history")) {
            holder.imgIcon.setImageResource(R.drawable.my_rides_new);
        } else if (menuList.getTag().equals("call_support")) {
            holder.imgIcon.setImageResource(R.drawable.support_new);
        } else if (menuList.getTag().equals("tickets")) {
            holder.imgIcon.setImageResource(R.drawable.support_new);
        } else if (menuList.getTag().equals("tickets")) {
            holder.imgIcon.setImageResource(R.drawable.support_new);
        } else if (menuList.getTag().equals("notifications")) {
            holder.imgIcon.setImageResource(R.drawable.notification_new);
        }

        if (menuList.isNotificationShow()) {
            holder.imgMenuNotification.setVisibility(View.VISIBLE);
        } else {
            holder.imgMenuNotification.setVisibility(View.GONE);
        }

        holder.llMenuMaster.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                mDrawerLayout.closeDrawer(GravityCompat.START);


                final Handler handler = new Handler(Looper.getMainLooper());
                handler.postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        if (context instanceof HomeActivityNew) {
                            ((HomeActivityNew) context).getSideDrawerHelper().handleMenuItemClick(menuList);
                        } else {
                            if (menuList.getTag().equals("offers")) {
                                context.startActivity(new Intent(context, PromotionActivityNew.class));
                            } else if (menuList.getTag().equals("wallet")) {
                                context.startActivity(new Intent(context, WalletBalanceActivityNew.class));
                            } else if (menuList.getTag().equals("history")) {
                                Intent in = new Intent(context, RideTransactionsActivityNew.class);
                                in.putExtra("type", "1");
                                context.startActivity(in);
                                // context.startActivity(new Intent(context, RideTransactionsActivity.class));
                            } else if (menuList.getTag().equals("tickets")) { //support
                                Intent in = new Intent(context, TicketActivityNew.class);
                                in.putExtra("type", "1");
                                context.startActivity(in);
                                // context.startActivity(new Intent(context, RideTransactionsActivity.class));
                            } else if (menuList.getTag().equals("call_support")) {
                                String supportNumber = Preferences.get(context, Preferences.CusetomerSupportNumber);
                                Utils.openCallIntent((HomeActivityNew) context, supportNumber);
                            } else if (menuList.getTag().equals("notifications")) {
                                context.startActivity(new Intent(context, NotificationCenterActivityNew.class));
                            }
                        }
                    }
                }, 180);

            }
        });

    }

    @Override
    public int getItemCount() {
        return userData.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imgIcon, imgMenuTitleNew, imgMenuNotification;
        TextView tvMenuTitle;
        LinearLayout llMenuMaster;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            llMenuMaster = itemView.findViewById(R.id.llMenuMaster);
            tvMenuTitle = itemView.findViewById(R.id.tvMenuTitle);
            imgIcon = itemView.findViewById(R.id.imgIcon);
            imgMenuTitleNew = itemView.findViewById(R.id.imgMenuTitleNew);
            imgMenuNotification = itemView.findViewById(R.id.imgMenuNotification);
        }
    }


}