package com.inride.client.presentation.adapters

import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.shape.CircleShape
import com.inride.client.domain.models.Datum1
import com.inride.client.R
import com.inride.client.presentation.supportchat.SupportChatActivity
import com.inride.client.presentation.theme.InRideColors
import com.inride.client.presentation.components.PoppinsText
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

/**
 * Jetpack Compose version of TicketListAdapter
 * Displays a list of support tickets with unread count and status indicators
 */
@Composable
fun TicketListAdapterCompose(
    userData: List<Datum1>,
    context: Context,
    modifier: Modifier = Modifier
) {
    LazyColumn(modifier = modifier) {
        itemsIndexed(userData) { _, item ->
            TicketListItem(
                ticket = item,
                context = context
            )
        }
    }
}

@Composable
private fun TicketListItem(
    ticket: Datum1,
    context: Context,
    modifier: Modifier = Modifier
) {
    val statusText = when (ticket.ticket_status) {
        1 -> stringResource(id = R.string.status_closed)
        else -> stringResource(id = R.string.status_pending)
    }

    val message = if (ticket.message?.isNotEmpty() == true) {
        ticket.message ?: "--"
    } else {
        "--"
    }

    val isVoiceNote = ticket.message_type?.equals("1", ignoreCase = true) == false
    val messageDisplay = if (isVoiceNote) {
        stringResource(id = R.string.voice_note)
    } else {
        message
    }

    val timeDisplay = ticket.last_message_on?.let {
        TicketListAdapter.formatDate(it)
    } ?: "--"
    Log.d("timeDisplay== ",timeDisplay)

    val unreadCount = ticket.un_read_message ?: 0

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clickable {
                Intent(context, SupportChatActivity::class.java).apply {
                    putExtra("Issue", ticket.subject)
                    putExtra("support_id", ticket.supportId)
                    putExtra("engagementID", "${ticket.engagementId}")
                    putExtra("ticket_status", ticket.ticket_status)
                    putExtra("supportID", "${ticket.supportId}")
                    putExtra("date", "${ticket.updatedAt}")
                    putExtra("is_from_side_menu", true)
                    context.startActivity(this)
                }
            }
            .background(InRideColors.White)
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    PoppinsText(
                        text = "${stringResource(id = R.string.team_inride)} #${ticket.engagementId}",
                        modifier = Modifier.padding(bottom = 4.dp),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        color = InRideColors.Black
                    )

                    PoppinsText(
                        text = messageDisplay,
                        modifier = Modifier.padding(bottom = 4.dp),
                        fontSize = 12.sp,
                        color = InRideColors.GreyIcon
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        PoppinsText(
                            text = timeDisplay,
                            fontSize = 11.sp,
                            color = InRideColors.GreyIcon
                        )

                        Spacer(modifier = Modifier.width(8.dp))

                        PoppinsText(
                            text = statusText,
                            fontSize = 11.sp,
                            color = if (ticket.ticket_status == 1) InRideColors.Red else InRideColors.BlueLight
                        )
                    }
                }

                if (unreadCount > 0) {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .background(InRideColors.DarkBlue, shape = CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        PoppinsText(
                            text = unreadCount.toString(),
                            fontSize = 11.sp,
                            color = InRideColors.White
                        )
                    }
                }
            }

            if (isVoiceNote) {
                Row(
                    modifier = Modifier.padding(top = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.mic),
                        contentDescription = stringResource(id = R.string.voice_note),
                        modifier = Modifier.size(16.dp),
                        tint = InRideColors.GreyIcon
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    PoppinsText(
                        text = stringResource(id = R.string.voice_note),
                        fontSize = 11.sp,
                        color = InRideColors.GreyIcon
                    )
                }
            }
        }
    }
}

/**
 * Companion object with helper functions for date formatting
 */
object TicketListAdapter {
    fun formatDate(isoDate: String): String {
        if (isoDate.isEmpty()) return ""
        val formats = listOf(
            "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
            "yyyy-MM-dd HH:mm:ss",
            "yyyy-MM-dd'T'HH:mm:ss'Z'",
            "yyyy-MM-dd'T'HH:mm:ss.SSS",
            "yyyy-MM-dd'T'HH:mm:ss"
        )
        var parsedDate: java.util.Date? = null
        for (fmt in formats) {
            try {
                val sdf = SimpleDateFormat(fmt, Locale.ENGLISH)
                if (fmt.contains("'Z'")) {
                    sdf.timeZone = TimeZone.getTimeZone("UTC")
                }
                parsedDate = sdf.parse(isoDate)
                if (parsedDate != null) break
            } catch (_: Exception) {}
        }
        if (parsedDate == null) return isoDate
        return try {
            val outFormat = SimpleDateFormat("d MMM yyyy h:mma", Locale.ENGLISH)
            outFormat.format(parsedDate)
        } catch (e: Exception) {
            isoDate
        }
    }
}
