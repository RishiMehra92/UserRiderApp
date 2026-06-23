import os

def fix_file(filepath):
    if not os.path.exists(filepath):
        return
    with open(filepath, 'r') as f:
        content = f.read()

    # Fix CustomText
    content = content.replace('import com.inride.client.core.widgets.CustomText', 'import androidx.compose.material3.Text')
    content = content.replace('import com.inride.client.core.widgets.CustomButton', 'import androidx.compose.material3.Button')
    content = content.replace('CustomText(', 'Text(')

    # Fix Icons
    if 'import androidx.compose.material.icons.filled.VolumeUp' not in content:
        content = content.replace('import androidx.compose.material.icons.filled.CallEnd', 'import androidx.compose.material.icons.filled.CallEnd\nimport androidx.compose.material.icons.filled.VolumeUp\nimport androidx.compose.material.icons.filled.MicOff\nimport androidx.compose.material.icons.filled.Mic')

    # Fix com.inride.driver.R -> com.inride.client.R
    content = content.replace('import com.inride.client.driver.R', 'import com.inride.client.R')
    content = content.replace('import com.inride.driver.R', 'import com.inride.client.R')
    content = content.replace('import com.inride.R', 'import com.inride.client.R')

    # Fix application and network fully qualified names left over
    content = content.replace('com.inride.core.network.', 'com.inride.client.core.network.')
    content = content.replace('com.inride.core.application.', 'com.inride.client.core.application.')
    content = content.replace('com.inride.presentation.', 'com.inride.client.presentation.')
    content = content.replace('com.inride.domain.', 'com.inride.client.domain.')

    with open(filepath, 'w') as f:
        f.write(content)

files_to_fix = [
    "app/src/main/java/com/inride/client/presentation/call/ui/ActiveCallActivity.kt",
    "app/src/main/java/com/inride/client/presentation/call/ui/CallSharedUi.kt",
    "app/src/main/java/com/inride/client/presentation/call/ui/CallViewModel.kt",
    "app/src/main/java/com/inride/client/presentation/call/ui/IncomingCallActivity.kt",
    "app/src/main/java/com/inride/client/core/network/call/ringtone/CallRingtoneManager.kt",
    "app/src/main/java/com/inride/client/core/network/call/service/CallForegroundService.kt",
    "app/src/main/java/com/inride/client/core/network/call/socket/CallSocketManager.kt",
    "app/src/main/java/com/inride/client/core/notifications/incomingcall/IncomingBroadCastReceiver.kt",
    "app/src/main/java/com/inride/client/core/notifications/incomingcall/IncomingService.kt"
]

for filepath in files_to_fix:
    fix_file(filepath)

