package com.inride.client.fcm;

import android.annotation.SuppressLint;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.PowerManager;
import android.text.TextUtils;
import android.util.Log;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.app.NotificationCompat;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;

import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;
import com.google.gson.Gson;

import com.google.gson.JsonObject;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.NoSubscriberEvent;
import org.greenrobot.eventbus.Subscribe;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

import com.inride.client.HomeUtil;
import com.inride.client.Models.EngagementStatus;
import com.inride.client.Models.RideResponse.LastEngagementInfo;
import com.inride.client.Models.RideResponse.LastRide;
import com.inride.client.Models.RideResponse.RideStatusResponse;
import com.inride.client.R;
import com.inride.client.Utils.EncryptionUtils;
import com.inride.client.Utils.MyApplication;
import com.inride.client.Wallet.PayoutHistory.PayoutHistoryActivity;
import com.inride.client.activity.ArrvingDriverActivity;
import com.inride.client.activity.CallActivity;
import com.inride.client.presentation.home.HomeActivityNew;
import com.inride.client.activity.NotificationCenterActivity;
 import com.inride.client.activity.SplashScreenActivity;
import com.inride.client.activity.SupportChatActivity;
import com.inride.client.common.Preferences;
import com.inride.client.common.PushFlags;
import com.inride.client.presentation.auth.login.ChooseLoginActivityNew;
import com.inride.client.presentation.notification.NotificationCenterActivityNew;
import com.inride.client.presentation.rating.RatingScreenActivityNew;
import com.inride.client.presentation.startbid.StartBidActivityNew;
import com.inride.client.presentation.wallet.WalletBalanceActivityNew;
import com.inride.client.retrofit.ApiClient;
import com.inride.client.retrofit.ApiInterface;
import com.inride.client.retrofit.ApiResponseFlags;
import com.sip.app.EventManager;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;


public class GCMIntentService extends FirebaseMessagingService implements NotificationConstant  {

	private final String TAG = GCMIntentService.class.getSimpleName();

	public static final int NOTIFICATION_ID = 1;
	public static final int PROMOTION_NOTIFICATION_ID = 1212;
	private String deliveryId;
	public static MediaPlayer mediaPlayer;

	String KEY_FLAG = "flag";
	String KEY_MESSAGE = "message";
	String TO_PAY = "to_pay";
	String KEY_TITLE = "title";
	String KEY_ERROR = "error";
	public static final int NOTIFICATION_BIG_ICON = R.drawable.ic_launcher;
	public static final int NOTIFICATON_SMALL_ICON = R.mipmap.ic_launcher;
	private static final long WAKELOCK_TIMEOUT = 5000;

	public static final String ACTION_ANSWER_CALL = "com.inride.client.ACTION_ANSWER_CALL";
	public static final String ACTION_DECLINE_CALL = "com.inride.client.ACTION_DECLINE_CALL";


	public GCMIntentService() {
	}

	@Override
	public void onCreate() {
		super.onCreate();
		EventBus.getDefault().register(this);
	}


	@Subscribe
	public void onMessageEvent(NoSubscriberEvent deadEvent) {
		// We're all done here
		//EventBus.getDefault().unregister(this);
	}

	public static void startRing(Context context, int ringType) {
		try {

			stopRing();
			AudioManager am = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
			am.setStreamVolume(AudioManager.STREAM_MUSIC, am.getStreamMaxVolume(AudioManager.STREAM_MUSIC), 0);

			mediaPlayer = RingtoneTypes.INSTANCE.getMediaPlayerFromRingtone(context, ringType, true);
			mediaPlayer.setLooping(false);
			//mediaPlayer.setLooping(true);
			mediaPlayer.setOnCompletionListener(new MediaPlayer.OnCompletionListener() {
				@Override
				public void onCompletion(MediaPlayer mp) {
					try {
						mediaPlayer.stop();
						mediaPlayer.reset();
						mediaPlayer.release();
					} catch (Exception e) {
						e.printStackTrace();
					}
				}
			});
			mediaPlayer.start();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public static void stopRing() {
		try {
			if (mediaPlayer != null && mediaPlayer.isPlaying()) {
				mediaPlayer.stop();
				mediaPlayer.reset();
				mediaPlayer.release();
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	private void notificationForUpdateFare(Context context, String message) {
		clearNotifications(context);
		try {
			long when = System.currentTimeMillis();

			NotificationManager notificationManager = getNotificationManager(this, NotificationConstant.NOTIF_CHANNEL_DEFAULT);

			Intent notificationIntent;
			if(!Preferences.get(context,Preferences.ACCESS_TOKEN).equals("")){
				Log.i("NTS_NEW","GCMIntentService : notificationManager :1");
				notificationIntent = new Intent(context, ArrvingDriverActivity.class);
			} else{
				Log.i("NTS_NEW","GCMIntentService : notificationManager :2");
				notificationIntent = new Intent(context, ChooseLoginActivityNew.class);
			}

			notificationIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP );
			notificationIntent.putExtra("messageJson",message);
			notificationIntent.putExtra("updateFare",true);
			PendingIntent intent = PendingIntent.getActivity(context, 0, notificationIntent, 0|PendingIntent.FLAG_MUTABLE);

			NotificationCompat.Builder builder = new NotificationCompat.Builder(context, NotificationConstant.NOTIF_CHANNEL_DEFAULT);
			builder.setAutoCancel(true);
			builder.setContentTitle(getString(R.string.app_name));

			try {
				JSONObject jObj = new JSONObject(message);
				builder.setStyle(new NotificationCompat.BigTextStyle().bigText(jObj.getString("message")));
				builder.setContentText(jObj.getString("message"));
				builder.setTicker(jObj.getString("message"));
			}catch (Exception e){
				e.printStackTrace();
				builder.setStyle(new NotificationCompat.BigTextStyle().bigText(message));
				builder.setContentText(message);
				builder.setTicker(message);
			}


			builder.setChannelId(NotificationConstant.NOTIF_CHANNEL_DEFAULT);

			builder.setWhen(when);
			builder.setLargeIcon(BitmapFactory.decodeResource(getResources(), R.mipmap.ic_launcher));
			builder.setSmallIcon(R.mipmap.new_notification_ic);
			builder.setContentIntent(intent);
			if(Build.VERSION.SDK_INT >= 16){
				builder.setPriority(Notification.PRIORITY_HIGH);
			}
			Log.i("NTS_NEW","GCMIntentService : notificationManager :3");
			Notification notification = builder.build();
			//hideSmallIcon(notification);
			notificationManager.notify(NOTIFICATION_ID, notification);


		} catch (Exception e) {
			e.printStackTrace();
		}

	}


	private void notificationOfferByDriver(Context context, String message) {
		try {
			long when = System.currentTimeMillis();

			NotificationManager notificationManager = getNotificationManager(this, NotificationConstant.NOTIF_CHANNEL_DEFAULT);

			Intent notificationIntent;
			if(!Preferences.get(context,Preferences.ACCESS_TOKEN).equals("")){
				Log.i("NTS_NEW","GCMIntentService : notificationManager :1");
				notificationIntent = new Intent(context, StartBidActivityNew.class);
			} else{
				Log.i("NTS_NEW","GCMIntentService : notificationManager :2");
				notificationIntent = new Intent(context, ChooseLoginActivityNew.class);
			}

			notificationIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP );
			notificationIntent.putExtra("messageJson",message);
			notificationIntent.putExtra("fromStartBid",true);
			PendingIntent intent = PendingIntent.getActivity(context, 0, notificationIntent, 0|PendingIntent.FLAG_MUTABLE);

			NotificationCompat.Builder builder = new NotificationCompat.Builder(context, NotificationConstant.NOTIF_CHANNEL_DEFAULT);
			builder.setAutoCancel(true);
			builder.setContentTitle(getString(R.string.app_name));

			int driverId = 1010;
			try {
				JSONObject jObj = new JSONObject(message);
				driverId = jObj.getInt("driver_id");
				builder.setStyle(new NotificationCompat.BigTextStyle().bigText(jObj.getString("message")));
				builder.setContentText(jObj.getString("message"));
				builder.setTicker(jObj.getString("message"));
			}catch (Exception e){
				e.printStackTrace();
				builder.setStyle(new NotificationCompat.BigTextStyle().bigText(message));
				builder.setContentText(message);
				builder.setTicker(message);
			}


			builder.setChannelId(NotificationConstant.NOTIF_CHANNEL_DEFAULT);

			builder.setWhen(when);
			builder.setLargeIcon(BitmapFactory.decodeResource(getResources(), R.drawable.new_notification_ic));
			builder.setSmallIcon(R.drawable.notification_small_ic);

			//	builder.setLargeIcon(BitmapFactory.decodeResource(getResources(), R.mipmap.ic_launcher));
			//	builder.setSmallIcon(R.mipmap.notification_icon);
			builder.setContentIntent(intent);
			if(Build.VERSION.SDK_INT >= 16){
				builder.setPriority(Notification.PRIORITY_HIGH);
			}
			Log.i("NTS_NEW","GCMIntentService : notificationManager :3");
			Notification notification = builder.build();
			//hideSmallIcon(notification);

			if(MyApplication.appMinimized){
				if (notificationManager != null) {
					notificationManager.notify(2090, notification);
				}
			}else{
				if(MyApplication.appActivity.equals("com.inride.client.activity.StartBidActivity")){

				}else{
					Log.v("SHUBHAMmessage2222","Inn");
					if (notificationManager != null) {
						notificationManager.notify(NOTIFICATION_ID, notification);
					}
				}
			}



		} catch (Exception e) {
			e.printStackTrace();
		}
	}


	private void supportChatNotification(Context context, String title, String message, int playSound, long engagement_id,long mEngagemId) {
		Log.v("SHUBHAMmessage111","supportChatNotification"+engagement_id);

		try {
			long when = System.currentTimeMillis();

			NotificationManager notificationManager = getNotificationManager(this, NotificationConstant.NOTIF_CHANNEL_DEFAULT);

			Intent notificationIntent;
			if(!Preferences.get(context,Preferences.ACCESS_TOKEN).equals("")){
				notificationIntent = new Intent(context, SupportChatActivity.class);
			} else{
				notificationIntent = new Intent(context, ChooseLoginActivityNew.class);
			}
			notificationIntent.putExtra("engagementID",mEngagemId+"");
			notificationIntent.putExtra("ticket_status",0);
			notificationIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
			PendingIntent intent = PendingIntent.getActivity(context, 0, notificationIntent, PendingIntent.FLAG_IMMUTABLE);
			NotificationCompat.Builder builder = new NotificationCompat.Builder(context, NotificationConstant.NOTIF_CHANNEL_DEFAULT);
			builder.setAutoCancel(true);
			builder.setContentTitle(title);
			builder.setStyle(new NotificationCompat.BigTextStyle().bigText(message));
			builder.setContentText(message);
			builder.setTicker(message);
			builder.setChannelId(NotificationConstant.NOTIF_CHANNEL_DEFAULT);
			setPlaySound(builder, playSound);
			builder.setWhen(when);
			builder.setLargeIcon(BitmapFactory.decodeResource(getResources(), R.mipmap.ic_launcher));
			builder.setSmallIcon(R.mipmap.new_notification_ic);
			builder.setContentIntent(intent);
			if(Build.VERSION.SDK_INT >= 16){
				builder.setPriority(Notification.COLOR_DEFAULT);
			}
			Log.i("NTS_NEW","GCMIntentService : notificationManager :3");
			Notification notification = builder.build();
			//hideSmallIcon(notification);

			Log.v("SHUBHAMmessage111","Inn"+MyApplication.appMinimized);
			if(MyApplication.appMinimized){
				if (notificationManager != null) {
					Log.v("SHUBHAMmessage111","20902090");
					notificationManager.notify(2090, notification);
				}
			}else{
				Log.v("SHUBHAMmessage1110","Inn"+MyApplication.appActivity);

				if(MyApplication.appActivity.equals("com.inride.client.activity.ArrvingDriverActivity")){

				}else{
					Log.v("SHUBHAMmessage2222","Inn");
					if (notificationManager != null) {
						notificationManager.notify(NOTIFICATION_ID, notification);
					}
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}

	}


	private void displayNotification(Context context, String title, String message, int playSound, int flag) {
		Log.v("SHUBHAMmessage111","Inn"+MyApplication.appMinimized);

		try {
			long when = System.currentTimeMillis();

			NotificationManager notificationManager = getNotificationManager(this, NotificationConstant.NOTIF_CHANNEL_DEFAULT);

			Intent notificationIntent;
			if(!Preferences.get(context,Preferences.ACCESS_TOKEN).equals("")){
				notificationIntent = new Intent(context, NotificationCenterActivity.class);
			} else{
				notificationIntent = new Intent(context, ChooseLoginActivityNew.class);
			}
			notificationIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
			PendingIntent intent = PendingIntent.getActivity(context, 0, notificationIntent, PendingIntent.FLAG_IMMUTABLE);
			NotificationCompat.Builder builder = new NotificationCompat.Builder(context, NotificationConstant.NOTIF_CHANNEL_DEFAULT);
			builder.setAutoCancel(true);
			builder.setContentTitle(title);
			builder.setStyle(new NotificationCompat.BigTextStyle().bigText(message));
			builder.setContentText(message);
			builder.setTicker(message);
			builder.setChannelId(NotificationConstant.NOTIF_CHANNEL_DEFAULT);
			setPlaySound(builder, playSound);
			builder.setWhen(when);
			builder.setLargeIcon(BitmapFactory.decodeResource(getResources(), R.mipmap.ic_launcher));
			builder.setSmallIcon(R.mipmap.new_notification_ic);
			builder.setContentIntent(intent);
			if(Build.VERSION.SDK_INT >= 16){
				builder.setPriority(Notification.COLOR_DEFAULT);
			}
			Log.i("NTS_NEW","GCMIntentService : notificationManager :3");
			Notification notification = builder.build();
			//hideSmallIcon(notification);

			Log.v("SHUBHAMmessage111","Inn"+MyApplication.appMinimized);
			if(MyApplication.appMinimized){
				if (notificationManager != null) {
					Log.v("SHUBHAMmessage111","20902090");
					notificationManager.notify(2090, notification);
				}
			}else{
				Log.v("SHUBHAMmessage1110","Inn"+MyApplication.appActivity);

				if(MyApplication.appActivity.equals("com.inride.client.activity.ArrvingDriverActivity")){

				}else{
					Log.v("SHUBHAMmessage2222","Inn");
					if (notificationManager != null) {
						notificationManager.notify(NOTIFICATION_ID, notification);
					}
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}

	}



	private void notificationManager(Context context, String title, String message, int playSound, int flag) {
		clearNotifications(context);
		try {
			long when = System.currentTimeMillis();

			NotificationManager notificationManager = getNotificationManager(this, NotificationConstant.NOTIF_CHANNEL_DEFAULT);

			Intent notificationIntent;
			if(!Preferences.get(context,Preferences.ACCESS_TOKEN).equals("")){

				if (PushFlags.RIDE_ACCEPTED.getOrdinal() == flag){
					notificationIntent = new Intent(context, SplashScreenActivity.class);
					//notificationIntent = new Intent(context, ArrvingDriverActivity.class);
				}else if (PushFlags.DRIVER_ARRIVED.getOrdinal() == flag){
					//notificationIntent = new Intent(context, ArrvingDriverActivity.class);
					notificationIntent = new Intent(context, SplashScreenActivity.class);
				}else if (PushFlags.RIDE_STARTED.getOrdinal() == flag){
					//notificationIntent = new Intent(context, ArrvingDriverActivity.class);
					notificationIntent = new Intent(context, SplashScreenActivity.class);
				} else if (PushFlags.RIDE_ENDED.getOrdinal() == flag){
					notificationIntent = new Intent(context, SplashScreenActivity.class);
				} else if (PushFlags.ACCEPTED_RIDE_OF_RIDE.getOrdinal() == flag){
					notificationIntent = new Intent(context, SplashScreenActivity.class);
				}else if (PushFlags.REQUESTED_MOENY.getOrdinal() == flag){
					notificationIntent = new Intent(context, PayoutHistoryActivity.class);
				}else if (PushFlags.RECEIVED_MOENY.getOrdinal() == flag){
					notificationIntent = new Intent(context, WalletBalanceActivityNew.class);
				}else if (PushFlags.Nitifi.getOrdinal() == flag){
					notificationIntent = new Intent(context, NotificationCenterActivityNew.class);
				}else {
					notificationIntent = new Intent(context, SplashScreenActivity.class);
				}
				Log.i("NTS_NEW","GCMIntentService : notificationManager :1");

			} else{
				Log.i("NTS_NEW","GCMIntentService : notificationManager :2");
				notificationIntent = new Intent(context, ChooseLoginActivityNew.class);
			}
			notificationIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
			PendingIntent intent = PendingIntent.getActivity(context, 0, notificationIntent, PendingIntent.FLAG_IMMUTABLE);
			NotificationCompat.Builder builder = new NotificationCompat.Builder(context, NotificationConstant.NOTIF_CHANNEL_DEFAULT);
			builder.setAutoCancel(true);
			builder.setContentTitle(title);
			builder.setStyle(new NotificationCompat.BigTextStyle().bigText(message));
			builder.setContentText(message);
			builder.setTicker(message);
			builder.setChannelId(NotificationConstant.NOTIF_CHANNEL_DEFAULT);
			setPlaySound(builder, playSound);
			builder.setWhen(when);
			builder.setLargeIcon(BitmapFactory.decodeResource(getResources(), R.mipmap.ic_launcher));
			builder.setSmallIcon(R.mipmap.new_notification_ic);
			builder.setContentIntent(intent);
			if(Build.VERSION.SDK_INT >= 16){
				builder.setPriority(Notification.COLOR_DEFAULT);
			}
			Log.i("NTS_NEW","GCMIntentService : notificationManager :3");
			Notification notification = builder.build();
			//hideSmallIcon(notification);

			Log.v("SHUBHAMmessage111","Inn"+MyApplication.appMinimized);
			if(MyApplication.appMinimized){
				if (notificationManager != null) {
					Log.v("SHUBHAMmessage111","20902090");
					notificationManager.notify(2090, notification);
				}
			}else{
				Log.v("SHUBHAMmessage1110","Inn"+MyApplication.appActivity);

				if(MyApplication.appActivity.equals("com.inride.client.activity.ArrvingDriverActivity")){

				}else{
					Log.v("SHUBHAMmessage2222","Inn");
					if (notificationManager != null) {
						notificationManager.notify(NOTIFICATION_ID, notification);
					}
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}

	}


	private void notificatioSoundRideAccepte(Context context, String title, String message, int playSound, int flag) {
		clearNotifications(context);
		try {
			long when = System.currentTimeMillis();

			NotificationManager notificationManager = getNotificationManager(this, NotificationConstant.NOTIF_CHANNEL_DEFAULT);

			Intent notificationIntent;
			if(!Preferences.get(context,Preferences.ACCESS_TOKEN).equals("")){
				notificationIntent = new Intent(context, SplashScreenActivity.class);
				Log.i("NTS_NEW","GCMIntentService : notificationManager :1");
			} else{
				Log.i("NTS_NEW","GCMIntentService : notificationManager :2");
				notificationIntent = new Intent(context, ChooseLoginActivityNew.class);
			}
			notificationIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
			PendingIntent intent = PendingIntent.getActivity(context, 0, notificationIntent, PendingIntent.FLAG_IMMUTABLE);
			NotificationCompat.Builder builder = new NotificationCompat.Builder(context, NotificationConstant.NOTIF_CHANNEL_DEFAULT);
			builder.setAutoCancel(true);
			builder.setContentTitle(title);
			builder.setStyle(new NotificationCompat.BigTextStyle().bigText(message));
			builder.setContentText(message);
			builder.setTicker(message);
			builder.setChannelId(NotificationConstant.NOTIF_CHANNEL_DEFAULT);
			setPlaySound(builder, playSound);
			builder.setWhen(when);
			builder.setLargeIcon(BitmapFactory.decodeResource(getResources(), R.mipmap.ic_launcher));
			builder.setSmallIcon(R.mipmap.new_notification_ic);
			builder.setContentIntent(intent);
			if(Build.VERSION.SDK_INT >= 16){
				builder.setPriority(Notification.COLOR_DEFAULT);
			}
			Log.i("NTS_NEW","GCMIntentService : notificationManager :3");
			Notification notification = builder.build();
			//hideSmallIcon(notification);

			if(MyApplication.appMinimized){
				if (notificationManager != null) {
					notificationManager.notify(2090, notification);
				}
			}else{
				if(MyApplication.appActivity.equals("com.inride.client.activity.ArrvingDriverActivity")){

				}else{
					Log.v("SHUBHAMmessage2222","Inn");
					if (notificationManager != null) {
						notificationManager.notify(NOTIFICATION_ID, notification);
					}
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}

	}



	private void setPlaySound(NotificationCompat.Builder builder, int playSound){
		if(playSound == 1) {
			builder.setDefaults(Notification.DEFAULT_ALL);
		} else{
			builder.setDefaults(Notification.DEFAULT_LIGHTS);
		}
	}

	private void notificationManagerCustomID(Context context, String title, String message, int notificationId, int deepindex,
											 Bitmap bitmap, String url, int playSound, int showDialog, int showPush, int tabIndex, int flag){
		notificationManagerCustomID(context, title, message, notificationId, deepindex, bitmap, url, playSound, showDialog, showPush, tabIndex, flag,
				0, 1, 0, -1, -1);
	}


	// 0, ProductType.AUTO.getOrdinal(), 0, -1
	private void notificationManagerCustomID(Context context, String title, String message, int notificationId, int deepindex,
											 Bitmap bitmap, String url, int playSound, int showDialog, int showPush, int tabIndex, int flag,
											 int orderId, int productType, int campaignId, int postId, int postNotificationId) {

		try {
			if(TextUtils.isEmpty(message)){
				return;
			}

			long when = System.currentTimeMillis();

			NotificationManager notificationManager = getNotificationManager(this, NotificationConstant.NOTIF_CHANNEL_DEFAULT);

			Intent notificationIntent = new Intent();
			notificationIntent.setAction(Intent.ACTION_VIEW); // jungooautos://app?deepindex=0
			if("".equalsIgnoreCase(url)){
				notificationIntent.setClass(context, SplashScreenActivity.class);

				deepindex = showDialog == 1 ? -1 : deepindex;
				notificationIntent.setData(Uri.parse("jungooautos://app?deepindex=" + deepindex));
				notificationIntent.putExtra(NotificationConstant.KEY_PUSH_CLICKED, "1");
				notificationIntent.putExtra(NotificationConstant.KEY_TAB_INDEX, tabIndex);
				notificationIntent.putExtra(NotificationConstant.KEY_PRODUCT_TYPE, productType);
				notificationIntent.putExtra(NotificationConstant.KEY_POST_ID, postId);
				notificationIntent.putExtra(NotificationConstant.KEY_POST_NOTIFICATION_ID, postNotificationId);
				if(deliveryId!=null && !deliveryId.isEmpty()) {
					notificationIntent.putExtra(KEY_DELIVERY_ID,deliveryId);
				}

			} else{
				notificationIntent.setData(Uri.parse(url));
			}

			notificationIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
			@SuppressLint("UnspecifiedImmutableFlag") PendingIntent intent = PendingIntent.getActivity(context, 0, notificationIntent, PendingIntent.FLAG_CANCEL_CURRENT);

			NotificationCompat.Builder builder = new NotificationCompat.Builder(context, NotificationConstant.NOTIF_CHANNEL_DEFAULT);
			builder.setAutoCancel(true);
			builder.setContentTitle(title);
			builder.setChannelId(NotificationConstant.NOTIF_CHANNEL_DEFAULT);

			if(bitmap == null){
				builder.setStyle(new NotificationCompat.BigTextStyle().bigText(message));
			} else{
				builder.setStyle(new NotificationCompat.BigPictureStyle().bigPicture(bitmap)
						.setBigContentTitle(title).setSummaryText(message));
			}

			builder.setContentText(message);
			builder.setTicker(message);
			setPlaySound(builder, playSound);
			builder.setWhen(when);

			builder.setLargeIcon(BitmapFactory.decodeResource(getResources(), R.mipmap.ic_launcher));

			builder.setSmallIcon(R.mipmap.new_notification_ic);
			builder.setContentIntent(intent);
			if(Build.VERSION.SDK_INT >= 16){
				builder.setPriority(Notification.PRIORITY_HIGH);
			}

			if(showDialog == 1 && showPush == 0){

			} else{
				Notification notification = builder.build();
				notificationManager.notify(notificationId, notification);
			}

		} catch (Exception e) {
			e.printStackTrace();
		}

	}


	public static NotificationManager getNotificationManager(final Context context, String channel) {

		NotificationManager notificationManager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);

		if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
			// The user-visible name of the channel.
			CharSequence name = context.getString(R.string.notification_channel_default);
			// The user-visible description of the channel.
			String description = context.getString(R.string.notification_channel_description_default);
			int importance = NotificationManager.IMPORTANCE_HIGH;
			NotificationChannel mChannel = new NotificationChannel(channel, name, importance);
			// Configure the notification channel.
			mChannel.setDescription(description);
			notificationManager.createNotificationChannel(mChannel);
		}
		return notificationManager;
	}



	public static void notificationForAcceptedRide(Context context, String title,String message) {
		//clearNotifications(context);
		try {
			long when = System.currentTimeMillis();

			NotificationManager notificationManager = getNotificationManager(context, NotificationConstant.NOTIF_CHANNEL_DEFAULT);
			NotificationCompat.Builder builder = new NotificationCompat.Builder(context, NotificationConstant.NOTIF_CHANNEL_DEFAULT);
			builder.setAutoCancel(true);
			builder.setContentTitle(title);

			try {
				builder.setStyle(new NotificationCompat.BigTextStyle().bigText(message));
				builder.setContentText(message);
				builder.setTicker(message);
			}catch (Exception e){
				e.printStackTrace();
				builder.setStyle(new NotificationCompat.BigTextStyle().bigText(message));
				builder.setContentText(message);
				builder.setTicker(message);
			}

			Intent notificationIntent = new Intent(context, SplashScreenActivity.class);
			PendingIntent intent;
			if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
				intent = PendingIntent.getActivity(context, 0, notificationIntent, PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
			} else {
				intent =  PendingIntent.getActivity(context, 0, notificationIntent, PendingIntent.FLAG_UPDATE_CURRENT);
			}


			builder.setChannelId(NotificationConstant.NOTIF_CHANNEL_DEFAULT);

			builder.setWhen(when);
			builder.setLargeIcon(BitmapFactory.decodeResource(context.getResources(), R.mipmap.ic_launcher));
			builder.setSmallIcon(R.mipmap.new_notification_ic);
 			if(Build.VERSION.SDK_INT >= 16){
				builder.setPriority(Notification.PRIORITY_HIGH);
			}
			builder.setContentIntent(intent);
			Log.i("NTS_NEW","GCMIntentService : notificationManager :3");
			Notification notification = builder.build();
			//hideSmallIcon(notification);
			notificationManager.notify(202, notification);


		} catch (Exception e) {
			Log.e("cachyyy","fdsf");
			e.printStackTrace();
		}

	}



	public static void clearNotifications(Context context) {
		NotificationManager notificationManager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
		notificationManager.cancel(NOTIFICATION_ID);
	}

	public static void clearNotification(Context context, int notifId) {
		NotificationManager notificationManager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
		notificationManager.cancel(notifId);
	}

	@SuppressLint("InvalidWakeLockTag")
    public static void notificationManagerResumeAction(Context context, String message, boolean ring) {

		try {
			long when = System.currentTimeMillis();

			NotificationManager notificationManager = GCMIntentService.getNotificationManager(context, NotificationConstant.NOTIF_CHANNEL_DEFAULT);


			JSONObject jObj = new JSONObject(message);
			Log.i("push_notification", String.valueOf(jObj));
			String title = jObj.optString(NotificationConstant.KEY_TITLE, "InRide");
			String titleMessage = jObj.optString(NotificationConstant.KEY_MESSAGE, "InRide");

			Log.v("SHUBHAMmessage", "," + MyApplication.appActivity);
			//Intent notificationIntent = new Intent(context, ArrvingDriverActivity.class);
			Intent notificationIntent = new Intent(context, SplashScreenActivity.class);
			notificationIntent.putExtra("messageJson",message);
			PendingIntent intent;
			if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
				intent = PendingIntent.getActivity(context, 0, notificationIntent, PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
			} else {
				intent =  PendingIntent.getActivity(context, 0, notificationIntent, PendingIntent.FLAG_UPDATE_CURRENT);
			}

			NotificationCompat.Builder builder = new NotificationCompat.Builder(context, NotificationConstant.NOTIF_CHANNEL_DEFAULT);
			builder.setAutoCancel(true);
			builder.setContentTitle(title);
			builder.setStyle(new NotificationCompat.BigTextStyle().bigText(titleMessage));
			builder.setContentText(titleMessage);
			builder.setPriority(NotificationCompat.PRIORITY_LOW);
			builder.setChannelId(NotificationConstant.NOTIF_CHANNEL_DEFAULT);

			if (ring) {
				builder.setLights(Color.GREEN, 500, 500);
			}

			builder.setWhen(when);


			 builder.setLargeIcon(BitmapFactory.decodeResource(context.getResources(),NOTIFICATION_BIG_ICON));

			 if (android.os.Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
				builder.setSmallIcon(GCMIntentService.NOTIFICATON_SMALL_ICON);
				builder.setColor(context.getResources().getColor(R.color.dark_blue));
			} else {
				builder.setSmallIcon(GCMIntentService.NOTIFICATON_SMALL_ICON);
			}
			builder.setContentIntent(intent);

			Notification notification = builder.build();

			Log.v("SHUBHAMmessage2222", "," + MyApplication.appActivity+","+MyApplication.appMinimized);

			// TO avoid notification when user on chat screen
			if(MyApplication.appMinimized){
				if (notificationManager != null) {
					notificationManager.notify(2090, notification);
				}
			}else{
				if(MyApplication.appActivity.equals("com.inride.client.activity.ChatActivity")){

				}else{
					if (notificationManager != null) {
						notificationManager.notify(2090, notification);
					}
				}
			}

			PowerManager pm = (PowerManager) context.getSystemService(Context.POWER_SERVICE);
			PowerManager.WakeLock wl;
			if (pm != null) {
				wl = pm.newWakeLock(PowerManager.FULL_WAKE_LOCK | PowerManager.ACQUIRE_CAUSES_WAKEUP, "TAG");
				wl.acquire(WAKELOCK_TIMEOUT);
			}

		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	@Override
	public void onMessageReceived(RemoteMessage remoteMessage) {
		try {
			Log.e(TAG, "onMessageReceived remoteMessage=" + remoteMessage);

			if (remoteMessage.getData().size() > 0) {
				Bundle extras = new Bundle();
				for (Map.Entry<String, String> entry : remoteMessage.getData().entrySet()) {
					extras.putString(entry.getKey(), entry.getValue());
				}
			}
		} catch (Throwable t) {
			//Logger.logFine("Error parsing FCM message", t);
		}
		try {
			String from = remoteMessage.getFrom();
			Map data = remoteMessage.getData();
			Log.e(TAG, "onMessageReceived data=" + data);

			//EventBus.getDefault().register(this);

			// Post the notification for an activity
			EventBus.getDefault().post(data);

			if (!"".equalsIgnoreCase(String.valueOf(data.get(KEY_MESSAGE)))) {

				String message = String.valueOf(data.get(KEY_MESSAGE));

				try {
					JSONObject jObj = new JSONObject(message);

					if(jObj.has(KEY_FLAG)){

					}

					int flag = jObj.getInt(KEY_FLAG);
					String title = jObj.optString(KEY_TITLE, getResources().getString(R.string.app_name));

					int deepindex = jObj.optInt(KEY_DEEPINDEX, -1);
					String message1 = jObj.optString(KEY_MESSAGE, "");
					int tabIndex = jObj.optInt(KEY_TAB_INDEX, 0);
					int playSound = jObj.optInt(KEY_PLAY_SOUND, 1);

					String url = jObj.optString(KEY_URL, "");
					int showDialog = jObj.optInt(NotificationConstant.KEY_SHOW_DIALOG, 0);
					int showPush = jObj.optInt(NotificationConstant.KEY_SHOW_PUSH, 1);


					if (PushFlags.OFFER_RECEVIED_BY_DRIVER.getOrdinal() == flag) {
						Log.i("GCMIntentServices","RIDE_ACCEPTED :");
						Log.i("GCMIntentServices","DRIVER_ARRIVED :");
						startRing(this,1);
						String updateFaremessage = String.valueOf(data.get(KEY_MESSAGE));
						notificationOfferByDriver(this,updateFaremessage);
					}
					else if (PushFlags.RIDE_ACCEPTED.getOrdinal() == flag) {
						if(jObj.has("request_from_cron") && jObj.getInt("request_from_cron") == 1) {
							GCMIntentService.startRing(this,1);
						}
						Log.i("GCMIntentServices","RIDE_ACCEPTED :");
						callApiLoginAccessToken(this);
						notificationManager(this, title, "" + message1, playSound,flag);

					}
					else if (PushFlags.FLAG_REQUEST_DIRECTLY.getOrdinal() == flag) {
						Log.i("GCMIntentServices","FLAG_REQUEST_DIRECTLY :");
						notificationManager(this, title, "" + message1, playSound,flag);
						callApiLoginAccessToken(this);
						GCMIntentService.startRing(this,1);
					}
					else if (PushFlags.ACCEPTED_RIDE_OF_RIDE.getOrdinal() == flag) {
						Log.i("GCMIntentServices","ACCEPTED_RIDE_OF_RIDE :");
						callApiLoginAccessToken(this);
						notificationManager(this, title, "" + message1, playSound,flag);
					}
					else if (PushFlags.UPDATE_FARE_REQUEST.getOrdinal() == flag) {
						Log.i("GCMIntentServices","DRIVER_ARRIVED :");
						String updateFaremessage = String.valueOf(data.get(KEY_MESSAGE));
						notificationForUpdateFare(this,updateFaremessage);
					}
					else if (PushFlags.DRIVER_ARRIVED.getOrdinal() == flag) {
						Log.i("GCMIntentServices","DRIVER_ARRIVED :");
						notificationManager(this, title, "" + message1, playSound,flag);
						callApiLoginAccessToken(this);
					}
					else if (PushFlags.RIDE_STARTED.getOrdinal() == flag) {
						Log.i("GCMIntentServices","RIDE_STARTED :");
						String message1s = jObj.optString(KEY_MESSAGE, getString(R.string.your_ride_has_started));
						notificationManager(this, title, "" + message1, playSound,flag);
						callApiLoginAccessToken(this);

					}
					else if (PushFlags.RIDE_ENDED.getOrdinal() == flag) {
						Log.i("GCMIntentServices","RIDE_ENDED :"+jObj.get("total_fare"));
						Preferences.save(this,Preferences.LAST_ENGAGEMENT_DATA,"");
						notificationManager(this, title, "" + message1, playSound,flag);
						callApiLoginAccessToken(this);
					}
					else if (PushFlags.RIDE_REJECTED_BY_DRIVER.getOrdinal() == flag) {
						notificationManager(this, title, "" + message1, playSound,flag);
//						Intent intent  = new Intent(this,HomeActivity.class);
//						intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
//						startActivity(intent);

						//Prefs.with(this).save(KEY_SP_LAST_OPENED_CLIENT_ID, Config.getAutosClientId());
					}
					else if (PushFlags.WAITING_STARTED.getOrdinal() == flag
							|| PushFlags.WAITING_ENDED.getOrdinal() == flag) {
						message1 = jObj.getString("message");
						notificationManager(this, title, "" + message1, playSound,flag);

					}
					else if (PushFlags.Nitifi.getOrdinal() == flag) {
						message1 = jObj.getString("message");
						displayNotification(this, title, "" + message1, playSound,flag);

					}else if (PushFlags.SUPPORT_CHAT_MESSAGE.getOrdinal() == flag) {
						message1 = jObj.getString("message");
						long engagementId = jObj.getLong("engagement_id");
						supportChatNotification(this, title, "" + message1, playSound,engagementId,engagementId);

					}
					else if (PushFlags.NO_DRIVERS_AVAILABLE.getOrdinal() == flag) {
						Log.i("GCMIntentServices","NO_DRIVERS_AVAILABLE :");
					}
					else if (PushFlags.CHANGE_STATE.getOrdinal() == flag) {
						Log.i("GCMIntentServices","CHANGE_STATE :");

					}
					else if (PushFlags.DISPLAY_MESSAGE.getOrdinal() == flag
							|| PushFlags.PROS_STATUS_SILENT.getOrdinal() == flag || PushFlags.SHOW_NOTIFICATION_WITH_DEEPLINK.getOrdinal()==flag) {
						if (jObj.has("client_id") && PushFlags.SHOW_NOTIFICATION_WITH_DEEPLINK.getOrdinal()!=flag) {
							String clientId = jObj.getString("client_id");
							Log.i("GCMIntentServices","RIDE_STARTED :");
						} else {

							Log.i("GCMIntentServices","DISPLAY_MESSAGE :");
							if(PushFlags.PROS_STATUS_SILENT.getOrdinal() != flag) {
								// if picture is not empty first fetch picture via Picasso loading and then
								// display bitmap along push else display push directly

							}

							if (PushFlags.SHOW_NOTIFICATION_WITH_DEEPLINK.getOrdinal() != flag) {

							}

						}

					}
					else if (PushFlags.CHAT_MSG.getOrdinal() == flag) {
						String chatMessage = String.valueOf(data.get(KEY_MESSAGE));
						Log.i("GCMIntentServices","PAYMENT_RECEIVED :");
						notificationManagerResumeAction(this, chatMessage, false);

					}
					else if (PushFlags.CHAT_MSG.getOrdinal() == flag) {
						String chatMessage = String.valueOf(data.get(KEY_MESSAGE));
						Log.i("GCMIntentServices","PAYMENT_RECEIVED :");
						notificationManagerResumeAction(this, chatMessage, false);

					}
					else if (PushFlags.PAYMENT_RECEIVED.getOrdinal() == flag) {
						double balance = jObj.getDouble("balance");
						Log.i("GCMIntentServices","PAYMENT_RECEIVED :");
						notificationManager(this, title, message1, playSound,flag);

					}
					else if (PushFlags.EMERGENCY_CONTACT_VERIFIED.getOrdinal() == flag) {
						Log.i("GCMIntentServices","EMERGENCY_CONTACT_VERIFIED :");
						notificationManager(this, title, message1, playSound,flag);

					}
					else if (PushFlags.OTP_VERIFIED_BY_CALL.getOrdinal() == flag) {
						String otp = jObj.getString("message");
						Log.i("GCMIntentServices","OTP_VERIFIED_BY_CALL :");
						notificationManagerCustomID(this, title, getString(R.string.your_account_has_been_verified), NOTIFICATION_ID, -1,
								null, "", playSound, 0, 1, 0, flag);

					}
					else if (PushFlags.CLEAR_ALL_MESSAGE.getOrdinal() == flag) {
						Log.i("GCMIntentServices","CLEAR_ALL_MESSAGE :");
					}
					else if (PushFlags.DELETE_NOTIFICATION_ID.getOrdinal() == flag) {
						if(jObj.has(KEY_NOTIFICATION_ID)) {
							Log.i("GCMIntentServices","KEY_NOTIFICATION_ID :");
						}
					}
					else if(PushFlags.DRIVER_ETA.getOrdinal() == flag){
						String eta = jObj.optString(KEY_ETA, "-1");
						String phoneNo = jObj.optString(KEY_PHONE_NO, "");
						Log.i("GCMIntentServices","DRIVER_ETA :");
					}
					else if(PushFlags.UPDATE_POOL_RIDE_STATUS.getOrdinal() == flag){
						Log.i("GCMIntentServices","UPDATE_POOL_RIDE_STATUS :");

					}
					else if (PushFlags.CUSTOMER_EMERGENCY_LOCATION.getOrdinal() == flag){
						Log.i("GCMIntentServices","CUSTOMER_EMERGENCY_LOCATION :");
					}
					else if(PushFlags.FETCH_WALLET_API_HIT.getOrdinal()==flag){
						Log.i("GCMIntentServices","FETCH_WALLET_API_HIT :");
					}
					else if(PushFlags.NO_DRIVER_FOUND_HELP.getOrdinal() == flag) {
						Log.i("GCMIntentServices","NO_DRIVER_FOUND_HELP :");

					}
					else if(PushFlags.INCOMING_CALL.getOrdinal() == flag) {
						try
						{
							String msgPayload = String.valueOf(data.get(KEY_MESSAGE));


								JSONObject breakJson = new JSONObject(jObj.getString(KEY_MESSAGE));
								String callerName = breakJson.getString("otherusername");
							    notificationForCall(this,msgPayload,callerName);
								//String callerImage = breakJson.getString("sender_image");
								/*Intent receiveCallAction = new Intent(getApplicationContext(), CallActivity.class);
								receiveCallAction.putExtra("callerName",callerName);
								//receiveCallAction.putExtra("callerImage",callerImage);
								receiveCallAction.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
								startActivity(receiveCallAction);*/

						}catch(Exception e){
							e.printStackTrace();
						}

					}
					else if(PushFlags.START_OUTGOING.getOrdinal() == flag) {
						Log.i("GCMIntentServices","Start outgoing :");
						Intent intent1 = new Intent(EventManager.BROADCAST_EVENT);
						intent1.putExtra("value", PushFlags.START_OUTGOING.getOrdinal());
						LocalBroadcastManager.getInstance(getApplicationContext()).sendBroadcast(intent1);
					}
				} catch (Exception e) {
					e.printStackTrace();
				}
			}

		} catch (Exception e) {
			e.printStackTrace();
		}
	}


	private static final String TAG1 = "MyInstanceIDLS";

	@Override
	public void onNewToken(@NonNull final String s) {
		super.onNewToken(s);
		Preferences.save(this,Preferences.KEY_DEVICE_TOKEN,s);
		if(!Preferences.get(this,Preferences.ACCESS_TOKEN).equals("")){
			//refreshDeviceToken();
		}

	}

	public void refreshDeviceToken() {
		try {
			if (MyApplication.getInstance().isOnline()) {
				try {
					ApiInterface apiInterface = ApiClient.getClient().create(ApiInterface.class);
					final HashMap<String, String> params = new HashMap<>();
					params.put("access_token", Preferences.get(this,Preferences.ACCESS_TOKEN));
					params.put("device_token", Preferences.get(this,Preferences.KEY_DEVICE_TOKEN));
					new HomeUtil().putDefaultParams(params);
					Log.i("callAddAddress-Prams", "" + new JSONObject(params));

					Call<JsonObject> resultCall = apiInterface.refreshDeviceToken(params);
					resultCall.enqueue(new Callback<JsonObject>() {
						@Override
						public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {

						}
						@Override
						public void onFailure(Call<JsonObject> call, Throwable t) {
							t.printStackTrace();
						}
					});
				}
				catch (Exception e) {
					e.printStackTrace();
				}

			}
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	private void callApiLoginAccessToken(Context mContext) {
		if (MyApplication.getInstance().isOnline()) {
			try {
				// DialogPopup.showLoadingDialog(activity, getString(R.string.loading));
				HashMap<String, String> params = new HashMap<>();
				String lat =  Preferences.get(this, Preferences.KEY_LATITUDE);
				String longt =   Preferences.get(this, Preferences.KEY_LONGITUDE);
				params.put("access_token", Preferences.get(mContext,Preferences.ACCESS_TOKEN));
				params.put("device_name", MyApplication.getInstance().deviceName());
				params.put("os_version", MyApplication.getInstance().osVersion());
				params.put("country", MyApplication.getInstance().country());
				params.put("latitude", "" + lat);
				params.put("longitude", "" + longt);
				// params.put("client_id", Config.getAutosClientId());
				params.put("login_type", "0");
				//   params.put("reg_wallet_type", String.valueOf(linkedWallet));

				new HomeUtil().putDefaultParams(params);
				Log.i("OTPparams", "" + new JSONObject(params));
				ApiInterface apiInterface = ApiClient.getClient().create(ApiInterface.class);

				Call<RideStatusResponse> resultCall = apiInterface.getUserCurrentStatus(params);
				resultCall.enqueue(new Callback<RideStatusResponse>() {
					@Override
					public void onResponse(Call<RideStatusResponse> call, Response<RideStatusResponse> response) {
						if (ApiResponseFlags.ENGAGEMENT_DATA.getOrdinal() == response.body().getFlag()) {

							Gson gson = new Gson();
							String successResponse = gson.toJson(response.body());
							Preferences.save(mContext,Preferences.LAST_RIDE_DATA,"");
							if(response.body().getLastEngagementInfo()!= null &&
									(response.body().getFlag() == 132 || response.body().getFlag() == 105) ){
								LastEngagementInfo lastEngagementInfo = response.body().getLastEngagementInfo().get(0);
								String mLastEngagmentData = gson.toJson(lastEngagementInfo);

								if (EngagementStatus.ACCEPTED.getOrdinal() == lastEngagementInfo.getStatus() ||
										EngagementStatus.STARTED.getOrdinal() == lastEngagementInfo.getStatus() ||
										EngagementStatus.RIDE_ON_RIDE.getOrdinal() == lastEngagementInfo.getStatus() ||
										EngagementStatus.ARRIVED.getOrdinal() == lastEngagementInfo.getStatus()) {
									Preferences.save(mContext,Preferences.LAST_ENGAGEMENT_DATA,mLastEngagmentData);
									Intent i  = new Intent(mContext,ArrvingDriverActivity.class);
									i.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
									i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
									startActivity(i);

								}else{
									Preferences.save(mContext,Preferences.LAST_ENGAGEMENT_DATA,"");
									new Handler().postDelayed(() -> {
										Intent intent = new Intent(mContext, HomeActivityNew.class);
										intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
										intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
										startActivity(intent);

									},1000);
								}
							}else if(response.body()!= null &&
									response.body().getFlag() == 134){

								Preferences.save(mContext,Preferences.LAST_ENGAGEMENT_DATA,"");
								LastRide lastRide = response.body().getLastRide();
								String mLastRideData = gson.toJson(lastRide);
								Preferences.save(mContext,Preferences.LAST_RIDE_DATA,mLastRideData);

								ArrvingDriverActivity.cancelETATime();
								Intent intent = new Intent(mContext, RatingScreenActivityNew.class);
								intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
								intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
								startActivity(intent);

							}
							else{
								Preferences.save(mContext,Preferences.LAST_ENGAGEMENT_DATA,"");
								new Handler().postDelayed(() -> {
									Intent intent = new Intent(mContext, HomeActivityNew.class);
									intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
									intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
									startActivity(intent);
								},1000);
							}

						}
						else if (ApiResponseFlags.ACTION_RIDE.getOrdinal() == (response.body() != null ? response.body().getFlag() : null)){
							Gson gson = new Gson();
							if(Preferences.get(mContext,Preferences.ENCRYPTION_URLS).contains("get_current_user_status")){
								String decryptedData = EncryptionUtils.decrypt(response.body().getEncryptData());
								RideStatusResponse mDataResponse = gson.fromJson(decryptedData, RideStatusResponse.class);
								Log.e("EVI===",decryptedData+"");
								decryptedDataGetCurrentUserStatus(mDataResponse,mContext);
								//response.body().setData(mDataResponse);
							}
						}
						else if(response.body()!= null &&
								response.body().getFlag() == 134){
							Gson gson = new Gson();
							Preferences.save(mContext,Preferences.LAST_ENGAGEMENT_DATA,"");
							LastRide lastRide = response.body().getLastRide();
							String mLastRideData = gson.toJson(lastRide);
							Preferences.save(mContext,Preferences.LAST_RIDE_DATA,mLastRideData);
							ArrvingDriverActivity.cancelETATime();
							Intent intent = new Intent(mContext, RatingScreenActivityNew.class);
							intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
							intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
							startActivity(intent);

						}
						else if(response.body().getFlag()==101 || response.body().getFlag()==401){
							Toast.makeText(mContext, response.body().getError(), Toast.LENGTH_SHORT).show();
							Intent intent = new Intent(mContext,ChooseLoginActivityNew.class);
							intent.putExtra("no_anim", "yes");
							intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
							intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
							mContext.startActivity(intent);
						}

						else
						{
							//Toast.makeText(mContext, response.body().getError(), Toast.LENGTH_SHORT).show();
//							Intent intent = new Intent(mContext,ChooseLoginActivityNew.class);
//							intent.putExtra("no_anim", "yes");
//							intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
//							mContext.startActivity(intent);
						}
					}
					@Override
					public void onFailure(Call<RideStatusResponse> call, Throwable t) {
						t.printStackTrace();
						//	Toast.makeText(mContext,  getString(R.string.we_are_unable_to_process_your_request), Toast.LENGTH_SHORT).show();
					}
				});
			}
			catch (Exception e) {
				e.printStackTrace();
			}
		}
	}

	private void notificationForCall(Context context, String message,String callerName) {
		try {
			Log.e("Testtestes","testestees");
			long when = System.currentTimeMillis();

			NotificationManager notificationManager = getNotificationManager(this, NotificationConstant.NOTIF_CHANNEL_DEFAULT);

			Intent notificationIntent;
			notificationIntent = new Intent(context, CallActivity.class);

			notificationIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP );
			notificationIntent.putExtra("messageJson",message);
			notificationIntent.putExtra("updateFare",true);
			PendingIntent intent = PendingIntent.getActivity(context, 0, notificationIntent, 0|PendingIntent.FLAG_MUTABLE);


			Intent answerIntent = new Intent(context, CallActivity.class);  // Replace with your BroadcastReceiver or Service
			answerIntent.setAction(ACTION_ANSWER_CALL);
			PendingIntent answerPendingIntent = PendingIntent.getBroadcast(context, 0, answerIntent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

			Intent declineIntent = new Intent(context, CallActivity.class);  // Replace with your BroadcastReceiver or Service
			declineIntent.setAction(ACTION_DECLINE_CALL);
			PendingIntent declinePendingIntent = PendingIntent.getBroadcast(context, 1, declineIntent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);


			NotificationCompat.Builder builder = new NotificationCompat.Builder(context, NotificationConstant.NOTIF_CHANNEL_DEFAULT)
					.setSmallIcon(R.drawable.notification_icon)
					.setContentTitle(callerName+" Calling..")
					.setContentText("Imcoming call")
					.setPriority(NotificationCompat.PRIORITY_HIGH)
					.setCategory(NotificationCompat.CATEGORY_CALL)
					.setAutoCancel(true)
					.setChannelId(NotificationConstant.NOTIF_CHANNEL_DEFAULT)
					.setContentIntent(intent)
					.addAction(R.drawable.ic_chat_icon, "Answer", answerPendingIntent)
					.addAction(R.drawable.ic_chat_icon, "Decline", declinePendingIntent)
					.setDefaults(Notification.DEFAULT_ALL);

			notificationManager.notify(9001, builder.build());


		} catch (Exception e) {
			e.printStackTrace();
		}

	}


	public void decryptedDataGetCurrentUserStatus(RideStatusResponse mDataResponse,Context mContext){
		if (ApiResponseFlags.ENGAGEMENT_DATA.getOrdinal() == mDataResponse.getFlag()) {

			Gson gson = new Gson();
			Preferences.save(mContext,Preferences.LAST_RIDE_DATA,"");
			if(mDataResponse.getLastEngagementInfo()!= null &&
					(mDataResponse.getFlag() == 132 || mDataResponse.getFlag() == 105) ){
				LastEngagementInfo lastEngagementInfo = mDataResponse.getLastEngagementInfo().get(0);
				String mLastEngagmentData = gson.toJson(lastEngagementInfo);

				if (EngagementStatus.ACCEPTED.getOrdinal() == lastEngagementInfo.getStatus() ||
						EngagementStatus.STARTED.getOrdinal() == lastEngagementInfo.getStatus() ||
						EngagementStatus.RIDE_ON_RIDE.getOrdinal() == lastEngagementInfo.getStatus() ||
						EngagementStatus.ARRIVED.getOrdinal() == lastEngagementInfo.getStatus()) {
					Preferences.save(mContext,Preferences.LAST_ENGAGEMENT_DATA,mLastEngagmentData);
					Intent i  = new Intent(mContext,ArrvingDriverActivity.class);
					i.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
					i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
					startActivity(i);

				}else{
					Preferences.save(mContext,Preferences.LAST_ENGAGEMENT_DATA,"");
					new Handler().postDelayed(() -> {
						Intent intent = new Intent(mContext, HomeActivityNew.class);
						intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
						intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
						startActivity(intent);

					},1000);
				}
			}else if(mDataResponse!= null &&
					mDataResponse.getFlag() == 134){

				Preferences.save(mContext,Preferences.LAST_ENGAGEMENT_DATA,"");
				LastRide lastRide = mDataResponse.getLastRide();
				String mLastRideData = gson.toJson(lastRide);
				Preferences.save(mContext,Preferences.LAST_RIDE_DATA,mLastRideData);

				ArrvingDriverActivity.cancelETATime();
				Intent intent = new Intent(mContext, RatingScreenActivityNew.class);
				intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
				intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
				startActivity(intent);

			}
			else{
				Preferences.save(mContext,Preferences.LAST_ENGAGEMENT_DATA,"");
				new Handler().postDelayed(() -> {
					Intent intent = new Intent(mContext, HomeActivityNew.class);
					intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
					intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
					startActivity(intent);
				},1000);
			}

		}
		else if(mDataResponse!= null &&
				mDataResponse.getFlag() == 134){
			Gson gson = new Gson();
			Preferences.save(mContext,Preferences.LAST_ENGAGEMENT_DATA,"");
			LastRide lastRide = mDataResponse.getLastRide();
			String mLastRideData = gson.toJson(lastRide);
			Preferences.save(mContext,Preferences.LAST_RIDE_DATA,mLastRideData);
			ArrvingDriverActivity.cancelETATime();
			Intent intent = new Intent(mContext, RatingScreenActivityNew.class);
			intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
			intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
			startActivity(intent);

		}
		else if(mDataResponse.getFlag()==101 || mDataResponse.getFlag()==401){
			Toast.makeText(mContext, mDataResponse.getError(), Toast.LENGTH_SHORT).show();
			Intent intent = new Intent(mContext,ChooseLoginActivityNew.class);
			intent.putExtra("no_anim", "yes");
			intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
			intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
			mContext.startActivity(intent);
		}
	}












	}
