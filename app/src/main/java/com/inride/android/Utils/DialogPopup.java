package com.inride.android.Utils;

import android.app.Activity;
import android.app.ProgressDialog;
import android.content.Context;
import android.graphics.drawable.AnimationDrawable;
import android.util.Log;
import android.view.View;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.RelativeLayout;

import com.inride.android.R;



public class DialogPopup {
    public static ProgressDialog progressDialog;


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
            new ASSL((Activity) context, frameLayout, 1134, 720, false);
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
}
