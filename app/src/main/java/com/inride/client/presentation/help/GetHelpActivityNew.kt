package com.inride.client.presentation.help

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.inride.client.R
import com.inride.client.presentation.rideissuesupport.RideSuccessIssueSupportActivityNew
import com.inride.client.presentation.theme.InRideTheme
import dagger.hilt.android.AndroidEntryPoint
import com.inride.client.core.base.BaseComposeActivity

@AndroidEntryPoint
class GetHelpActivityNew : BaseComposeActivity() {

    private var issueHeading = ""
    private var subHeading = ""
    private var phone = ""
    private var engagementID = ""
    private var rideCancel = ""
    private var supportID = ""
    private var date = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        intent?.let {
            issueHeading = it.getStringExtra("Issue") ?: ""
            subHeading = it.getStringExtra("description") ?: ""
            phone = it.getStringExtra("phone") ?: ""
            engagementID = it.getStringExtra("engagementID") ?: ""
            rideCancel = it.getStringExtra("rideCancel") ?: ""
            supportID = it.getStringExtra("supportID") ?: ""
            date = it.getStringExtra("date") ?: ""
        }

        setContent {
            InRideTheme {
                GetHelpScreen(
                    onBackClick = { finish() },
                    onNextClick = { type -> navigateNext(type) }
                )
            }
        }
    }

    private fun navigateNext(type: String) {
        if (type == "VOICE") {
            val intent = Intent(this, ReportIssueVoiceActivityNew::class.java).apply {
                putExtra("engagementID", engagementID)
                putExtra("supportID", supportID)
                putExtra("Issue", issueHeading)
                putExtra("date", date)
            }
            startActivity(intent)
            overridePendingTransition(R.anim.right_in, R.anim.right_out)
        } else {
            val intent = Intent(this, RideSuccessIssueSupportActivityNew::class.java).apply {
                putExtra("Issue", issueHeading)
                putExtra("description", subHeading)
                putExtra("phone", phone)
                putExtra("engagementID", engagementID)
                putExtra("rideCancel", rideCancel)
                putExtra("supportID", supportID)
                putExtra("date", date)
            }
            startActivity(intent)
            overridePendingTransition(R.anim.right_in, R.anim.right_out)
        }
    }
}

@Composable
fun GetHelpScreen(
    onBackClick: () -> Unit,
    onNextClick: (String) -> Unit
) {
    var selectedType by remember { mutableStateOf("") }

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

        Spacer(modifier = Modifier.height(24.dp))

        // Text option
        HelpOption(
            title = stringResource(R.string.rasie_ticket_text),
            isSelected = selectedType == "TEXT",
            onClick = { selectedType = "TEXT" }
        )

        Divider(color = Color(0xFFE0E0E0), thickness = 1.dp, modifier = Modifier.padding(horizontal = 16.dp))

        // Voice option
        HelpOption(
            title = stringResource(R.string.raise_ticket_audio),
            isSelected = selectedType == "VOICE",
            onClick = { selectedType = "VOICE" }
        )

        Spacer(modifier = Modifier.weight(1f))

        // Next button
        Button(
            onClick = { if (selectedType.isNotEmpty()) onNextClick(selectedType) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 16.dp)
                .height(50.dp),
            enabled = selectedType.isNotEmpty(),
            shape = RoundedCornerShape(25.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF1E2046),
                disabledContainerColor = Color(0xFFBDBDBD)
            )
        ) {
            Text(
                text = stringResource(R.string.next),
                fontSize = 16.sp,
                color = Color.White,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun HelpOption(
    title: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(
            selected = isSelected,
            onClick = onClick,
            colors = RadioButtonDefaults.colors(
                selectedColor = Color(0xFF1E2046),
                unselectedColor = Color.Gray
            )
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = title,
            fontSize = 16.sp,
            color = Color.Black
        )
    }
}
