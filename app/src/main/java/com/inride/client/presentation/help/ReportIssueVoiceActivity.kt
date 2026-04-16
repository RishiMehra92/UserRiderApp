package com.inride.client.presentation.help

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import com.inride.client.core.util.AppLogger
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.ActivityCompat
import com.google.gson.Gson
import com.google.gson.JsonObject
import com.inride.client.core.util.HomeUtil
import com.inride.client.R
import com.inride.client.core.common.Preferences
import com.inride.client.core.network.retrofit.ApiClient
import com.inride.client.core.network.retrofit.ApiInterface
import com.inride.client.core.network.retrofit.ApiResponseFlags
import dagger.hilt.android.AndroidEntryPoint
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody
import org.json.JSONObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.io.File
import java.io.IOException
import java.util.HashMap
import com.inride.client.core.base.BaseComposeActivity
import com.inride.client.presentation.home.HomeActivity

private const val REQUEST_ID_PERMISSIONS = 1010

@AndroidEntryPoint
class ReportIssueVoiceActivity : BaseComposeActivity() {

    private var engagementID = ""
    private var supportID = ""
    private var issueHeading = ""
    private var rideDate = ""

    override val logger = AppLogger.create<ReportIssueVoiceActivity>()

    private var mRecorder: MediaRecorder? = null
    private var mp: MediaPlayer? = null
    private var outPath: String? = null

    // Compose state
    private var recordingState = mutableStateOf(RecordingUiState())
    private var isSubmitting = mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        intent?.let {
            engagementID = it.getStringExtra("engagementID") ?: ""
            supportID = it.getStringExtra("supportID") ?: ""
            rideDate = it.getStringExtra("date") ?: ""
            issueHeading = it.getStringExtra("Issue") ?: ""
        }

        setThemedContent {
                val state by recordingState
                val submitting by isSubmitting

                ReportIssueVoiceScreen(
                    state = state,
                    isSubmitting = submitting,
                    onBackClick = { finish() },
                    onRecordClick = { handleRecordClick() },
                    onListenClick = { handleListenClick() },
                    onSubmitClick = { handleSubmitClick() }
                )
            }
    }

    private fun handleRecordClick() {
        val state = recordingState.value
        when (state.status) {
            RecordingStatus.IDLE, RecordingStatus.RECORDED -> {
                if (checkStoragePermission()) {
                    Handler(Looper.getMainLooper()).postDelayed({
                        startRecording()
                        recordingState.value = state.copy(
                            status = RecordingStatus.RECORDING,
                            statusText = getString(R.string.recording)
                        )
                    }, 500)
                } else {
                    requestStoragePermission()
                }
            }
            RecordingStatus.RECORDING -> {
                stopRecording()
                recordingState.value = state.copy(
                    status = RecordingStatus.RECORDED,
                    statusText = getString(R.string.record_again),
                    hasRecording = true
                )
            }
            else -> {}
        }
    }

    private fun handleListenClick() {
        if (outPath == null) {
            Toast.makeText(this, getString(R.string.unable_to_play), Toast.LENGTH_SHORT).show()
            return
        }
        try {
            if (mp != null && mp!!.isPlaying) {
                mp!!.pause()
                recordingState.value = recordingState.value.copy(isPlaying = false)
            } else {
                mp = MediaPlayer().apply {
                    setOnCompletionListener {
                        recordingState.value = recordingState.value.copy(isPlaying = false)
                    }
                    setDataSource(outPath)
                    prepare()
                    start()
                    setVolume(10f, 10f)
                }
                recordingState.value = recordingState.value.copy(isPlaying = true)
            }
        } catch (e: Exception) {
            logger.e("Listen error", e)
        }
    }

    private fun handleSubmitClick() {
        if (outPath != null) {
            sendAudioToS3(File(outPath!!))
        } else {
            Toast.makeText(this, getString(R.string.please_record_voice), Toast.LENGTH_SHORT).show()
        }
    }

    // ── Audio Recording ──

    private fun startRecording() {
        mRecorder = MediaRecorder().apply {
            setAudioSource(MediaRecorder.AudioSource.MIC)
            setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            outPath = makeRingtoneFilename()
            setOutputFile(outPath)
            setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            try { prepare() } catch (e: IOException) { logger.e("VoiceRecord: prepare() failed", e) }
            start()
        }
    }

    private fun stopRecording() {
        try {
            mRecorder?.stop()
            mRecorder?.release()
            mRecorder = null
        } catch (e: Exception) { logger.e("Stop recording error", e) }
    }

    private fun makeRingtoneFilename(): String {
        val parentDir = "${cacheDir.path}/media/audio/music/"
        File(parentDir).mkdirs()
        return "${parentDir}RecordFileName.mp4"
    }

    // ── Permissions ──

    private fun checkStoragePermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ActivityCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
        } else {
            ActivityCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED &&
            ActivityCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
        }
    }

    private fun requestStoragePermission() {
        val perms = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            arrayOf(Manifest.permission.RECORD_AUDIO)
        } else {
            arrayOf(Manifest.permission.WRITE_EXTERNAL_STORAGE, Manifest.permission.RECORD_AUDIO)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            requestPermissions(perms, REQUEST_ID_PERMISSIONS)
        }
    }

    // ── API Calls ──

    private fun sendAudioToS3(file: File) {
        try {
            isSubmitting.value = true
            val imgBody = RequestBody.create("audio/*".toMediaTypeOrNull(), file)
            val part = MultipartBody.Part.createFormData("file", file.name, imgBody)

            val apiInterface = ApiClient.client.create(ApiInterface::class.java)
            val params = HashMap<String, RequestBody>()

            val url = "https://payout.inridenow.com/audio/upload_img_to_s3"
            apiInterface.uploadVoiceNoteCallback(url, params, part).enqueue(object : Callback<JsonObject> {
                override fun onResponse(call: Call<JsonObject>, response: Response<JsonObject>) {
                    try {
                        val jObj = JSONObject(response.body().toString())
                        if (jObj.getInt("status") == 143) {
                            sendIssue(jObj.getString("url"))
                        } else {
                            isSubmitting.value = false
                            Toast.makeText(this@ReportIssueVoiceActivity, getString(R.string.we_are_unable_to_process_your_request), Toast.LENGTH_SHORT).show()
                        }
                        } catch (e: Exception) {
                            isSubmitting.value = false
                            Toast.makeText(this@ReportIssueVoiceActivity, getString(R.string.we_are_unable_to_process_your_request), Toast.LENGTH_SHORT).show()
                            logger.e("uploadVoiceNote parse error", e)
                        }
                }

                override fun onFailure(call: Call<JsonObject>, t: Throwable) {
                    isSubmitting.value = false
                    Toast.makeText(this@ReportIssueVoiceActivity, getString(R.string.we_are_unable_to_process_your_request), Toast.LENGTH_SHORT).show()
                }
            })
        } catch (e: Exception) {
            isSubmitting.value = false
            logger.e("sendAudioToS3 error", e)
        }
    }

    private fun sendIssue(audioUrl: String) {
        try {
            val apiInterface = ApiClient.client.create(ApiInterface::class.java)
            val params = HashMap<String, String>().apply {
                put("support_feedback_text", audioUrl)
                put("engagement_id", engagementID)
                put("ticket_type", "1")
                put("support_id", supportID)
                put("issue_title", issueHeading)
                put("ride_date", rideDate)
                put("access_token", Preferences.get(this@ReportIssueVoiceActivity, Preferences.ACCESS_TOKEN))
            }
            HomeUtil().putDefaultParams(params)

            apiInterface.generateSupportTicketVoice(params).enqueue(object : Callback<JsonObject> {
                override fun onResponse(call: Call<JsonObject>, response: Response<JsonObject>) {
                    try {
                        isSubmitting.value = false
                        val jObj = JSONObject(Gson().toJson(response.body()))
                        if (!jObj.isNull("error")) {
                            // error case
                        } else {
                            val flag = jObj.getInt("flag")
                            if (ApiResponseFlags.ACTION_RIDE.getOrdinal() == flag) {
                                Toast.makeText(this@ReportIssueVoiceActivity, getString(R.string.thank_you_back_shortly), Toast.LENGTH_SHORT).show()
                                startActivity(Intent(this@ReportIssueVoiceActivity, HomeActivity::class.java))
                                finishAffinity()
                            } else {
                                Toast.makeText(this@ReportIssueVoiceActivity, jObj.getString("message"), Toast.LENGTH_SHORT).show()
                            }
                        }
                    } catch (e: Exception) {
                        isSubmitting.value = false
                        logger.e("sendIssue parse error", e)
                    }
                }

                override fun onFailure(call: Call<JsonObject>, t: Throwable) {
                    isSubmitting.value = false
                    Toast.makeText(this@ReportIssueVoiceActivity, getString(R.string.we_are_unable_to_process_your_request), Toast.LENGTH_SHORT).show()
                }
            })
        } catch (e: Exception) {
            isSubmitting.value = false
            logger.e("sendIssue error", e)
        }
    }

    override fun onPause() {
        super.onPause()
        if (mRecorder != null) {
            try {
                mRecorder?.stop()
                mRecorder?.release()
                mRecorder = null
            } catch (_: Exception) {}
            recordingState.value = RecordingUiState()
        }
    }
}

// ── UI State ──

enum class RecordingStatus { IDLE, RECORDING, RECORDED }

data class RecordingUiState(
    val status: RecordingStatus = RecordingStatus.IDLE,
    val statusText: String = "",
    val hasRecording: Boolean = false,
    val isPlaying: Boolean = false
)

// ── Compose Screen ──

@Composable
fun ReportIssueVoiceScreen(
    state: RecordingUiState,
    isSubmitting: Boolean,
    onBackClick: () -> Unit,
    onRecordClick: () -> Unit,
    onListenClick: () -> Unit,
    onSubmitClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        // Toolbar
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shadowElevation = 4.dp,
            color = Color.White
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "←",
                    fontSize = 22.sp,
                    modifier = Modifier.clickable { onBackClick() }
                )
                Spacer(modifier = Modifier.width(16.dp))
                Text(
                    text = stringResource(R.string.get_help_with_ride),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.Black
                )
            }
        }

        Spacer(modifier = Modifier.height(40.dp))

        // Recording area
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Mic button
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .clip(CircleShape)
                    .background(
                        if (state.status == RecordingStatus.RECORDING) Color(0xFFE53935)
                        else Color(0xFF1E2046)
                    )
                    .clickable { onRecordClick() },
                contentAlignment = Alignment.Center
            ) {
                if (state.status == RecordingStatus.RECORDING) {
                    // Stop icon (square)
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .background(Color.White, RoundedCornerShape(4.dp))
                    )
                } else {
                    Text("🎤", fontSize = 36.sp)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Status text
            Text(
                text = when (state.status) {
                    RecordingStatus.IDLE -> stringResource(R.string.start_recording)
                    RecordingStatus.RECORDING -> stringResource(R.string.stop_recording)
                    RecordingStatus.RECORDED -> stringResource(R.string.record_again)
                },
                fontSize = 14.sp,
                color = if (state.status == RecordingStatus.RECORDING) Color.Red else Color.Gray
            )

            // Recording indicator
            if (state.status == RecordingStatus.RECORDING) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(Color.Red)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.recording),
                        fontSize = 13.sp,
                        color = Color.Red,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            // Listen button (after recording)
            if (state.hasRecording && state.status == RecordingStatus.RECORDED) {
                Spacer(modifier = Modifier.height(24.dp))
                Button(
                    onClick = onListenClick,
                    shape = RoundedCornerShape(20.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFF5F5F5)
                    )
                ) {
                    Text(
                        text = if (state.isPlaying) "⏸ Pause" else "▶ Listen",
                        color = Color(0xFF1E2046),
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        // Submit button
        Button(
            onClick = onSubmitClick,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 16.dp)
                .height(50.dp),
            enabled = state.hasRecording && !isSubmitting,
            shape = RoundedCornerShape(25.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF1E2046),
                disabledContainerColor = Color(0xFFBDBDBD)
            )
        ) {
            if (isSubmitting) {
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    color = Color.White,
                    strokeWidth = 2.dp
                )
            } else {
                Text(
                    text = stringResource(R.string.submit),
                    fontSize = 16.sp,
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}
