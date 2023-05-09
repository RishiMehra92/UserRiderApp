package com.inride.android.mydialog;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.app.ProgressDialog;
import android.content.ComponentName;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.drawable.AnimationDrawable;
import android.location.LocationManager;
import android.net.Uri;
import android.text.method.LinkMovementMethod;
import android.util.Log;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.inride.android.R;


public class DialogPopup {


	public static Dialog dialog;
	public static void alertPopup(Context activity, String title, String message) {
		try {
				if("".equalsIgnoreCase(title)){
					title = activity.getResources().getString(R.string.alert);
				}

				dialog = new Dialog(activity, android.R.style.Theme_Translucent_NoTitleBar);
				dialog.setContentView(R.layout.dialog_custom_one_button);

				RelativeLayout frameLayout = (RelativeLayout) dialog.findViewById(R.id.rv);

				WindowManager.LayoutParams layoutParams = dialog.getWindow().getAttributes();
				layoutParams.dimAmount = 0.6f;
				dialog.getWindow().addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
				dialog.setCancelable(true);
				dialog.setCanceledOnTouchOutside(true);

				RelativeLayout relativeLayoutInner = (RelativeLayout) dialog.findViewById(R.id.relativeLayoutInner);
				TextView textHead = (TextView) dialog.findViewById(R.id.textHead);
				TextView textMessage = (TextView) dialog.findViewById(R.id.textMessage);

				textMessage.setMovementMethod(LinkMovementMethod.getInstance());

				textMessage.setText(message);

				textHead.setVisibility(View.GONE);

				Button btnOk = (Button) dialog.findViewById(R.id.btnOk);


				View.OnClickListener dismissOnClickListener = new View.OnClickListener() {
					@Override
					public void onClick(View view) {
						dialog.dismiss();
					}

				};
				btnOk.setOnClickListener(dismissOnClickListener);
				frameLayout.setOnClickListener(dismissOnClickListener);
				relativeLayoutInner.setOnClickListener(new View.OnClickListener() {
					@Override
					public void onClick(View v) {
					}
				});

				if(dialog != null && activity != null) {
					dialog.show();
				}

		} catch (Exception e) {
			e.printStackTrace();
		}
	}




	public static CharSequence trim(CharSequence s) {
		if(s.length()==0)
			return "";

		int start = 0;
		int end = s.length();
		while (start < end && Character.isWhitespace(s.charAt(start))) {
			start++;
		}

		while (end > start && Character.isWhitespace(s.charAt(end - 1))) {
			end--;
		}

		return s.subSequence(start, end);
	}

	public static void dismissAlertPopup(){
		try{
			if(dialog != null && dialog.isShowing()){
				dialog.dismiss();
			}
		}catch(Exception e){
		}
	}







    public static ProgressDialog progressDialog;

    /**
     * @param context
     * @param message
     */
    public static void showLoadingDialog(Context context, String message) {
        try {
            if (isDialogShowing()) {
                dismissLoadingDialog();
            }


            if (context instanceof Activity) {
                Activity activity = (Activity) context;
                if (activity.isFinishing()) {
                    return;
                }
            }

            progressDialog = new ProgressDialog(context, android.R.style.Theme_Translucent_NoTitleBar);
            progressDialog.show();
            WindowManager.LayoutParams layoutParams = progressDialog.getWindow().getAttributes();
            layoutParams.dimAmount = 0.6f;
            progressDialog.getWindow().addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
            progressDialog.setCancelable(false);
            progressDialog.setContentView(R.layout.dialog_loading_box);
            RelativeLayout frameLayout = (RelativeLayout) progressDialog.findViewById(R.id.dlgProgress);
            final View loader = progressDialog.findViewById(R.id.ivAnimation);
            if(loader instanceof ImageView){
				loader.setBackgroundResource(R.drawable.loader_new_frame_anim);
				loader.post(new Runnable() {
					@Override
					public void run() {
						AnimationDrawable frameAnimation =
								(AnimationDrawable) loader.getBackground();
						frameAnimation.start();
					}
				});
			}
			/*GlideDrawableImageViewTarget imageViewTarget = new GlideDrawableImageViewTarget(animImageView);
			Glide.with(context)
					.load(R.drawable.jugnoo_logo)
					.placeholder(R.drawable.jugnoo_logo)
					.into(imageViewTarget);*/
        } catch(Exception e){
            e.printStackTrace();
        }
    }

    public static boolean isDialogShowing() {
        try {
            if (progressDialog == null) {
                return false;
            } else {
                return progressDialog.isShowing();
            }
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Dismisses above loading dialog
     */
    public static void dismissLoadingDialog() {
        try {
            if (progressDialog != null) {
                progressDialog.dismiss();
                progressDialog = null;
            }
        } catch (Exception e) {
            Log.e("e", "=" + e);
        }
    }


	public static ProgressDialog showLoadingDialogNewInstance(Context context, String message) {
		try {
			if (context instanceof Activity) {
				Activity activity = (Activity) context;
				if (activity.isFinishing()) {
					return null;
				}
			}

			ProgressDialog progressDialog = new ProgressDialog(context, android.R.style.Theme_Translucent_NoTitleBar);
			progressDialog.show();
			WindowManager.LayoutParams layoutParams = progressDialog.getWindow().getAttributes();
			layoutParams.dimAmount = 0.6f;
			progressDialog.getWindow().addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
			progressDialog.setCancelable(false);
			progressDialog.setContentView(R.layout.dialog_loading_box);
			RelativeLayout frameLayout = (RelativeLayout) progressDialog.findViewById(R.id.dlgProgress);
			final View loader = progressDialog.findViewById(R.id.ivAnimation);
			if(loader instanceof ImageView){
				loader.setBackgroundResource(R.drawable.loader_new_frame_anim);
				loader.post(new Runnable() {
					@Override
					public void run() {
						AnimationDrawable frameAnimation =
								(AnimationDrawable) loader.getBackground();
						frameAnimation.start();
					}
				});
			}

			return progressDialog;
		} catch(Exception e){
			e.printStackTrace();
			return null;
		}
	}
	
	
	
	public static AlertDialog googlePlayAlertDialog;
	/**
	 * Function to show settings alert dialog
	 * On pressing Settings button will lauch Settings Options
	 * */
	public static void showGooglePlayErrorAlert(final Activity mContext){
		try{
			if(googlePlayAlertDialog != null && googlePlayAlertDialog.isShowing()){
				googlePlayAlertDialog.dismiss();
			}
				AlertDialog.Builder alertDialogPrepare = new AlertDialog.Builder(mContext);
		   	 
		        // Setting Dialog Title
		        alertDialogPrepare.setTitle(R.string.google_play_services_error);
		        alertDialogPrepare.setCancelable(false);
		 
		        // Setting Dialog Message
		        alertDialogPrepare.setMessage(R.string.google_play_services_outdated_please_update);
		 
		        // On pressing Settings button
		        alertDialogPrepare.setPositiveButton(R.string.ok, new DialogInterface.OnClickListener() {
		            public void onClick(DialogInterface dialog,int which) {
		            	dialog.dismiss();
                        try {
                            Intent intent = new Intent(Intent.ACTION_VIEW);
                            intent.setData(Uri.parse("https://play.google.com/store/apps/details?id=com.google.android.gms"));
                            ComponentName componentName = intent.resolveActivity(mContext.getPackageManager());
                            if(componentName != null){
                                mContext.startActivity(intent);
                            }
                        } catch(Exception e){
                            e.printStackTrace();
                        }
		            }
		        });
		 
		        // on pressing cancel button
		        alertDialogPrepare.setNegativeButton(R.string.cancel, new DialogInterface.OnClickListener() {
		            public void onClick(DialogInterface dialog, int which) {
		            	dialog.dismiss();
		            	mContext.finish();
		            }
		        });
		 
		        googlePlayAlertDialog = alertDialogPrepare.create();
		        
		        // Showing Alert Message
		        googlePlayAlertDialog.show();
		} catch(Exception e){
			e.printStackTrace();
		}
	}
	
	
	
	
	
	
	
	
	
	
	public static AlertDialog locationAlertDialog;
	/**
	 * Function to show settings alert dialog
	 * On pressing Settings button will lauch Settings Options
	 * */
	public static void showLocationSettingsAlert(final Context mContext){
		try{

			if(!((LocationManager) mContext.getSystemService(Context.LOCATION_SERVICE)).isProviderEnabled(LocationManager.NETWORK_PROVIDER)
					&&
					!((LocationManager) mContext.getSystemService(Context.LOCATION_SERVICE)).isProviderEnabled(LocationManager.GPS_PROVIDER)){
			if(locationAlertDialog != null && locationAlertDialog.isShowing()){
				locationAlertDialog.dismiss();
			}
				AlertDialog.Builder alertDialogPrepare = new AlertDialog.Builder(mContext);
		   	 
		        // Setting Dialog Title
		        alertDialogPrepare.setTitle(R.string.location_settings);
		        alertDialogPrepare.setCancelable(false);
		 
		        // Setting Dialog Message
		        alertDialogPrepare.setMessage(R.string.location_not_enabled_enable_from_settings);
		 
		        // On pressing Settings button
		        alertDialogPrepare.setPositiveButton(R.string.settings, new DialogInterface.OnClickListener() {
		            public void onClick(DialogInterface dialog,int which) {
		            	Intent intent = new Intent(android.provider.Settings.ACTION_LOCATION_SOURCE_SETTINGS);
		            	mContext.startActivity(intent);
		            	dialog.dismiss();
		            }
		        });
		 
		        locationAlertDialog = alertDialogPrepare.create();
		        
		        // Showing Alert Message
		        locationAlertDialog.show();
			}
		} catch(Exception e){
			e.printStackTrace();
		}
	}


    public static void showLocationSettingsAlertGPS(final Context mContext){
        try{

            if(!((LocationManager) mContext.getSystemService(Context.LOCATION_SERVICE)).isProviderEnabled(LocationManager.GPS_PROVIDER)){
                if(locationAlertDialog != null && locationAlertDialog.isShowing()){
                    locationAlertDialog.dismiss();
                }
                AlertDialog.Builder alertDialogPrepare = new AlertDialog.Builder(mContext);

                // Setting Dialog Title
                alertDialogPrepare.setTitle(R.string.location_settings);
                alertDialogPrepare.setCancelable(false);

                // Setting Dialog Message
                alertDialogPrepare.setMessage(R.string.gps_not_enabled_enable_from_settings);

                // On pressing Settings button
                alertDialogPrepare.setPositiveButton(R.string.settings, new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog,int which) {
                        Intent intent = new Intent(android.provider.Settings.ACTION_LOCATION_SOURCE_SETTINGS);
                        mContext.startActivity(intent);
                        dialog.dismiss();
                    }
                });

                locationAlertDialog = alertDialogPrepare.create();

                // Showing Alert Message
                locationAlertDialog.show();
            }
        } catch(Exception e){
            e.printStackTrace();
        }
    }




}
