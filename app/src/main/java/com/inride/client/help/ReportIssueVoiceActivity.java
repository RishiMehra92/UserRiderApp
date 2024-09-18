package com.inride.client.help;

import android.Manifest;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.media.MediaPlayer;
import android.media.MediaRecorder;
import android.net.ConnectivityManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.core.app.ActivityCompat;

import com.google.android.material.snackbar.Snackbar;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.inride.client.HomeUtil;
import com.inride.client.R;
import com.inride.client.RideIssueSupport.RideSuccessIssueSupportActivity;
import com.inride.client.activity.BaseActivity;
import com.inride.client.activity.HomeActivity;
import com.inride.client.common.Preferences;
import com.inride.client.interfacee.Internetchange;
import com.inride.client.receiver.MyReceiver;
import com.inride.client.retrofit.ApiClient;
import com.inride.client.retrofit.ApiInterface;
import com.inride.client.retrofit.ApiResponseFlags;

import org.json.JSONObject;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ReportIssueVoiceActivity extends BaseActivity implements Internetchange {
    TextView txt_heading;
    RelativeLayout rr_back,rr_continue;

    TextView txt_submit;
    ProgressBar imgWaiting;
    ImageView imgStartAudio;
    TextView txtAudioRecordTime;
    Context mContext = this;
    private static final int REQUEST_ID_PERMISSIONS = 1010;
    LinearLayout llRecording;
    String recrodingStatus = "STOP";
    LinearLayout llListeMessage;
    ImageView imgWave;
    TextView tvStartRecording;
    RelativeLayout rr_continue_disable;
    ProgressBar pdLoadingRecording;
    ImageView imgRedDot;
    MediaRecorder mRecorder;
    String outPath;
    MediaPlayer mp;
    ImageView imgListen;
    ProgressBar pdLoadingPlay;


    private BroadcastReceiver mReciever = null;
    public void broadcastIntent() {
        registerReceiver(mReciever, new IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION));
    }


    String engagementID ="";
    String supportID ="";
    String IssueHeading ="";
    String rideDate ="";



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_report_voice);


        txt_heading = findViewById(R.id.tvToolbarTitle);
        rr_back = findViewById(R.id.rr_backView);


        txt_heading.setText(mContext.getString(R.string.get_help_with_ride));


        rr_back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onBackPressed();
            }
        });

        Intent intent = getIntent();
        engagementID =intent.getStringExtra("engagementID");
        supportID = intent.getStringExtra("supportID");
        rideDate = intent.getStringExtra("date");
        IssueHeading = intent.getStringExtra("Issue");

        init();

    }


    private void init(){
        pdLoadingPlay = findViewById(R.id.pdLoadingPlay);
        imgListen = findViewById(R.id.imgListen);
        llRecording = findViewById(R.id.llRecording);
        llListeMessage = findViewById(R.id.llListeMessage);
        txtAudioRecordTime = findViewById(R.id.txtAudioRecordTime);
        imgStartAudio = findViewById(R.id.imgStartAudio);
        imgWaiting = findViewById(R.id.imgWaiting);
        txt_heading = findViewById(R.id.txt_heading);
        txt_submit = findViewById(R.id.txt_submit);
        rr_back = findViewById(R.id.rr_back);
        rr_continue = findViewById(R.id.rr_continue);
        rr_continue_disable = findViewById(R.id.rr_continue_disable);
        pdLoadingRecording = findViewById(R.id.pdLoadingRecording);
        imgWave = findViewById(R.id.imgWave);
        imgRedDot = findViewById(R.id.imgRedDot);
        tvStartRecording = findViewById(R.id.tvStartRecording);



        llRecording.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(recrodingStatus.equals("STOP")){
                    if (checkStoragePermission()) {
                        imgWave.setVisibility(View.GONE);
                        tvStartRecording.setVisibility(View.VISIBLE);
                        new Handler().postDelayed(new Runnable() {
                            @Override
                            public void run() {
                                tvStartRecording.setText(mContext.getString(R.string.recording));
                                imgRedDot.setVisibility(View.VISIBLE);
                                rr_continue_disable.setVisibility(View.VISIBLE);
                                rr_continue.setVisibility(View.GONE);
                                imgStartAudio.setBackgroundResource(R.drawable.stoprec);
                                txtAudioRecordTime.setText(mContext.getString(R.string.stop_recording));
                                recrodingStatus = "START";
                                startRecording();
                            }
                        },500);
                    } else {
                        requestStoragePermission();
                    }
                }else if(recrodingStatus.equals("RECORDAGAIN")){
                    if (checkStoragePermission()) {
                        new Handler().postDelayed(new Runnable() {
                            @Override
                            public void run() {
                                tvStartRecording.setText(mContext.getString(R.string.recording));
                                imgRedDot.setVisibility(View.VISIBLE);
                                imgWave.setVisibility(View.GONE);
                                rr_continue_disable.setVisibility(View.VISIBLE);
                                rr_continue.setVisibility(View.GONE);
                                tvStartRecording.setVisibility(View.VISIBLE);
                                llListeMessage.setVisibility(View.GONE);
                                imgStartAudio.setBackgroundResource(R.drawable.stoprec);
                                txtAudioRecordTime.setText(mContext.getString(R.string.stop_recording));
                                recrodingStatus = "STOP";
                                startRecording();
                            }
                        },500);
                    } else {
                        requestStoragePermission();
                    }
                }else{
                    stopRecording();
                    pdLoadingRecording.setVisibility(View.VISIBLE);
                    imgStartAudio.setVisibility(View.GONE);
                    txtAudioRecordTime.setVisibility(View.GONE);
                    tvStartRecording.setText(mContext.getString(R.string.start_recording));
                    imgRedDot.setVisibility(View.GONE);

                    new Handler().postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            imgStartAudio.setVisibility(View.VISIBLE);
                            txtAudioRecordTime.setVisibility(View.VISIBLE);
                            pdLoadingRecording.setVisibility(View.GONE);
                            rr_continue_disable.setVisibility(View.GONE);
                            rr_continue.setVisibility(View.VISIBLE);
                            recrodingStatus = "RECORDAGAIN";
                            imgWave.setVisibility(View.VISIBLE);
                            tvStartRecording.setVisibility(View.GONE);
                            imgStartAudio.setBackgroundResource(R.drawable.mic);
                            txtAudioRecordTime.setText(mContext.getString(R.string.record_again));
                            llListeMessage.setVisibility(View.VISIBLE);
                        }
                    },1000);

                }
            }
        });

        rr_continue.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                //sendIssue(messageStr,view);
                if(outPath != null){
                    File outFile = new File(outPath);
                    sendAudioToS3(outFile);
                }else{
                    Toast.makeText(mContext, "Please record your voice", Toast.LENGTH_SHORT).show();
                }
            }
        });



        llListeMessage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                new Handler().postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        try{
                            if(outPath != null){
                                if(mp != null && mp.isPlaying()){
                                    mp.pause();
                                    imgListen.setBackgroundResource(R.drawable.play);
                                }else{
                                    mp = new MediaPlayer();

                                    mp.setOnCompletionListener(new MediaPlayer.OnCompletionListener() {
                                        @Override
                                        public void onCompletion(MediaPlayer mediaPlayer) {
                                            imgListen.setBackgroundResource(R.drawable.play);
                                        }
                                    });
                                    mp.setDataSource(outPath);
                                    mp.prepare();
                                    mp.start();
                                    mp.setVolume(10, 10);
                                    imgListen.setBackgroundResource(R.drawable.stoprec);
                                }

                            }else{
                                Toast.makeText(mContext, "Unable to play!", Toast.LENGTH_SHORT).show();
                            }
                        }catch (Exception e){
                            e.printStackTrace();
                        }
                    }
                },1000);

            }
        });
    }


    private boolean checkStoragePermission() {
        int currentapiVersion = Build.VERSION.SDK_INT;
        // if current version is M or greater than M
        if(currentapiVersion >= Build.VERSION_CODES.TIRAMISU){
            return (ActivityCompat.checkSelfPermission(mContext,
                    android.Manifest.permission.READ_MEDIA_AUDIO) == PackageManager.PERMISSION_GRANTED &&
                    ActivityCompat.checkSelfPermission(mContext,
                            android.Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED);
        }else{
            return (ActivityCompat.checkSelfPermission(mContext,
                    android.Manifest.permission.WRITE_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED &&
                    ActivityCompat.checkSelfPermission(mContext,
                            Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED);
        }

    }

    private void requestStoragePermission() {
        int currentapiVersion = Build.VERSION.SDK_INT;
        // if current version is M or greater than M
        if(currentapiVersion >= Build.VERSION_CODES.TIRAMISU){

            String[] array = {
                    Manifest.permission.READ_MEDIA_IMAGES,
                    Manifest.permission.READ_MEDIA_VIDEO,
                    Manifest.permission.READ_MEDIA_AUDIO,
                    Manifest.permission.RECORD_AUDIO,
            };

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                requestPermissions(array, REQUEST_ID_PERMISSIONS);
            }
        }else{
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                requestPermissions(new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE,
                                Manifest.permission.RECORD_AUDIO},
                        REQUEST_ID_PERMISSIONS);
            }
        }

    }

    private void startRecording() {
        mRecorder = new MediaRecorder();
        mRecorder.setAudioSource(MediaRecorder.AudioSource.MIC);
        mRecorder.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4);
        outPath = makeRingtoneFilename();
        mRecorder.setOutputFile(outPath);
        mRecorder.setAudioEncoder(MediaRecorder.AudioEncoder.AAC);

        try {
            mRecorder.prepare();
        } catch (IOException e) {

            Log.e("Statuss", "prepare() failed");
        }

        mRecorder.start();
    }

    private void stopRecording() {
        try {
            if(mRecorder != null){
                mRecorder.stop();
                mRecorder.release();
                mRecorder = null;
            }
        }catch (Exception e){
            e.printStackTrace();
        }

    }


    @Override
    protected void onResume() {
        super.onResume();
        mReciever = new MyReceiver(this);
        broadcastIntent();
    }


    public void sendAudioToS3(File mFile) {
        try {
            imgWaiting.setVisibility(View.VISIBLE);
            txt_submit.setVisibility(View.GONE);

            RequestBody imgBody = RequestBody.create(MediaType.parse("audio/*"), mFile);
            MultipartBody.Part part = MultipartBody.Part.createFormData("file", mFile.getName(), imgBody);

            ApiInterface apiInterface = ApiClient.getClient().create(ApiInterface.class);
            HashMap<String, RequestBody> params = new HashMap<String, RequestBody>();

            //new HomeUtil().putDefaultParams(params);
            Log.i("callDriverProfile-Prams", "" + new JSONObject(params));
          //  String url = "https://payout.in-ride.com/audio/upload_img_to_s3";
            String url = "https://payout.inridenow.com/audio/upload_img_to_s3";
            Call<JsonObject> resultCall = apiInterface.uploadVoiceNote(url,params,part);
            resultCall.enqueue(new Callback<JsonObject>() {
                @Override
                public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                    try{
                        JSONObject jObj = new JSONObject(response.body().toString());
                        if(jObj.getInt("status") == 143){
                            String url = jObj.getString("url");
                            sendIssue(url);
                        }else{
                            imgWaiting.setVisibility(View.GONE);
                            txt_submit.setText(getString(R.string.submit));
                            Toast.makeText(ReportIssueVoiceActivity.this, getString(R.string.we_are_unable_to_process_your_request), Toast.LENGTH_SHORT).show();
                        }

                    }catch (Exception e){
                        imgWaiting.setVisibility(View.GONE);
                        txt_submit.setText(getString(R.string.submit));
                        Toast.makeText(ReportIssueVoiceActivity.this, getString(R.string.we_are_unable_to_process_your_request), Toast.LENGTH_SHORT).show();
                        e.printStackTrace();
                    }

                }

                @Override
                public void onFailure(Call<JsonObject> call, Throwable t) {
                    t.printStackTrace();
                    txt_submit.setText(getString(R.string.submit));
                    imgWaiting.setVisibility(View.GONE);
                    Toast.makeText(ReportIssueVoiceActivity.this, getString(R.string.we_are_unable_to_process_your_request), Toast.LENGTH_SHORT).show();
                    imgWaiting.setVisibility(View.GONE);
                }
            });

        } catch (Exception e) {
            txt_submit.setText(getString(R.string.submit));
            e.printStackTrace();
            imgWaiting.setVisibility(View.GONE);
        }
    }

    public void sendIssue(String message) {
        try {

            ApiInterface apiInterface = ApiClient.getClient().create(ApiInterface.class);
            txt_submit.setText("");
            HashMap<String, String> params = new HashMap<String, String>();
            params.put("support_feedback_text", message);
            params.put("engagement_id", engagementID);
            params.put("ticket_type", "1");
            params.put("support_id", ""+supportID);
            params.put("issue_title", IssueHeading);
            params.put("ride_date", rideDate);

            params.put("access_token", Preferences.get(mContext, Preferences.ACCESS_TOKEN));
            new HomeUtil().putDefaultParams(params);
            Log.i("callDriverProfile-Prams", "" + new JSONObject(params));
            Call<JsonObject> resultCall = apiInterface.generateSupportTicketVoice(params);
            resultCall.enqueue(new Callback<JsonObject>() {
                @Override
                public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                    try {
                        Gson gson = new Gson();
                        String jsonString  = gson.toJson(response.body());
                        imgWaiting.setVisibility(View.GONE);
                        final JSONObject jObj;
                        jObj = new JSONObject(jsonString);
                        if (!jObj.isNull("error")) {
                            String errorMessage = jObj.getString("error");
                            if (ApiResponseFlags.AUTH_REGISTRATION_SUCCESSFUL.equals(errorMessage.toLowerCase())) {
                                //HomeActivity.logoutUser(activity, null);
                                txt_submit.setText(getString(R.string.submit));
                            }
                        } else {
                            // DialogPopup.dismissLoadingDialog();
                            int flag = jObj.getInt("flag");
                            if (ApiResponseFlags.ACTION_RIDE.getOrdinal() == flag) {
                                imgWaiting.setVisibility(View.GONE);
                                Toast.makeText(mContext, "Thank you, we will back shortly", Toast.LENGTH_SHORT).show();
                                Intent i = new Intent(mContext, HomeActivity.class);
                                startActivity(i);
                                finishAffinity();
                            }else{
                                imgWaiting.setVisibility(View.GONE);
                                txt_submit.setVisibility(View.VISIBLE);
                                txt_submit.setText(getString(R.string.submit));
                                Toast.makeText(mContext, jObj.getString("message"), Toast.LENGTH_SHORT).show();
                            }
                        }
                    } catch (Exception exception) {
                        exception.printStackTrace();
                        txt_submit.setVisibility(View.VISIBLE);
                        imgWaiting.setVisibility(View.GONE);
                        txt_submit.setText(getString(R.string.submit));
                    }
                }

                @Override
                public void onFailure(Call<JsonObject> call, Throwable t) {
                    t.printStackTrace();
                    txt_submit.setText(getString(R.string.submit));
                    imgWaiting.setVisibility(View.GONE);
                    txt_submit.setVisibility(View.VISIBLE);
                    Toast.makeText(mContext, getString(R.string.we_are_unable_to_process_your_request), Toast.LENGTH_SHORT).show();
                }
            });

        } catch (Exception e) {
            txt_submit.setText(getString(R.string.submit));
            e.printStackTrace();
            imgWaiting.setVisibility(View.GONE);
        }
    }



    private void snackbar(String msg,View v){
        final Snackbar snackbar = Snackbar.make(v, "", Snackbar.LENGTH_LONG);
        View customSnackView = getLayoutInflater().inflate(R.layout.custom_snackbar, null);
        snackbar.getView().setBackgroundColor(Color.TRANSPARENT);
        Snackbar.SnackbarLayout snackbarLayout = (Snackbar.SnackbarLayout) snackbar.getView();
        snackbarLayout.setPadding(0, 0, 0, 0);
        TextView txt_status_msg = customSnackView.findViewById(R.id.txt_status_msg);
        txt_status_msg.setText(msg);
        snackbarLayout.addView(customSnackView, 0);
        snackbar.addCallback(new Snackbar.Callback() {

            @Override
            public void onDismissed(Snackbar snackbar, int event) {
                if (event == Snackbar.Callback.DISMISS_EVENT_TIMEOUT) {
                    finish();
                }
            }

            @Override
            public void onShown(Snackbar snackbar) {

            }
        });
        snackbar.show();
    }

    @Override
    public void onInternetStateChange(Boolean status) {

    }

    private String makeRingtoneFilename() {
        String subDir;
        String externalRootDir =  getCacheDir().getPath();
        subDir = "/media/audio/music/";
        String parentDir = externalRootDir + subDir;

        // Create the parent directory
        File parentDirFile = new File(parentDir);
        parentDirFile.mkdirs();

        // If we can't write to that special path, try just writing
        // directly to the sdcard
        if (!parentDirFile.isDirectory()) {
            parentDir = externalRootDir;
        }

        // Turn the title into a filename
        return  parentDir+"/RecordFileName.mp4";

        /*for (int i = 0; i < title.length(); i++) {
            if (Character.isLetterOrDigit(title.charAt(i))) {
                filename += title.charAt(i);
            }
        }*/

        /*// Try to make the filename unique
        String path = null;
        for (int i = 0; i < 100; i++) {
            if (i > 0)
                path = parentDir + filename + i + extension;
            else
                path = parentDir + filename + extension;

            try {
                RandomAccessFile f = new RandomAccessFile(new File(path), "r");
                f.close();
            } catch (Exception e) {
                // Good, the file didn't exist
                path = path;
                break;
            }
        }*/

        //return path;
    }

    @Override
    protected void onPause() {
        super.onPause();
        stopRecordingAndBackToInitial();
    }

    private void stopRecordingAndBackToInitial() {
        if(mRecorder != null){
            mRecorder.stop();
            mRecorder.release();
            mRecorder = null;
            tvStartRecording.setText(mContext.getString(R.string.start_recording));
            imgRedDot.setVisibility(View.GONE);
            imgWave.setVisibility(View.GONE);
            rr_continue_disable.setVisibility(View.VISIBLE);
            rr_continue.setVisibility(View.GONE);
            tvStartRecording.setVisibility(View.VISIBLE);
            llListeMessage.setVisibility(View.GONE);
            imgStartAudio.setBackgroundResource(R.drawable.mic);
            txtAudioRecordTime.setText(mContext.getString(R.string.start_recording));
            recrodingStatus = "STOP";
        }

    }

}