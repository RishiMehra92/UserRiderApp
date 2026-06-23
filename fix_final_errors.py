import os

# 1. SocketManager mSocket access
for file_name in ["app/src/main/java/com/inride/client/core/network/socket/SocketRequestManager.kt", "app/src/main/java/com/inride/client/core/network/socket/SocketManager.kt"]:
    with open(file_name, 'r') as f:
        content = f.read()
    content = content.replace("private var mSocket: Socket?", "var mSocket: Socket?")
    with open(file_name, 'w') as f:
        f.write(content)

# 2. CallSocketManager and CallViewModel socket reference
file_name = "app/src/main/java/com/inride/client/presentation/call/ui/CallViewModel.kt"
with open(file_name, 'r') as f:
    content = f.read()
content = content.replace("?.socket", "?.mSocket")
with open(file_name, 'w') as f:
    f.write(content)

file_name = "app/src/main/java/com/inride/client/core/network/call/socket/CallSocketManager.kt"
with open(file_name, 'r') as f:
    content = f.read()
content = content.replace("?.socket", "?.mSocket")
with open(file_name, 'w') as f:
    f.write(content)

# 3. IncomingBroadCastReceiver legacy reference
file_name = "app/src/main/java/com/inride/client/core/notifications/incomingcall/IncomingBroadCastReceiver.kt"
with open(file_name, 'r') as f:
    content = f.read()
content = content.replace("com.inride.client.presentation.legacy.CallActivity", "com.inride.client.presentation.call.ui.IncomingCallActivity")
with open(file_name, 'w') as f:
    f.write(content)

# 4. IncomingService.kt Unresolved reference: driver and R
file_name = "app/src/main/java/com/inride/client/core/notifications/incomingcall/IncomingService.kt"
with open(file_name, 'r') as f:
    content = f.read()
content = content.replace("import com.inride.client.driver.R", "import com.inride.client.R")
content = content.replace("import com.inride.driver.R", "import com.inride.client.R")
if "import com.inride.client.R" not in content:
    content = content.replace("import android.app.Service", "import android.app.Service\nimport com.inride.client.R")
with open(file_name, 'w') as f:
    f.write(content)

# 5. Icons in Compose UI
for file_name in ["app/src/main/java/com/inride/client/presentation/call/ui/IncomingCallActivity.kt", "app/src/main/java/com/inride/client/presentation/call/ui/ActiveCallActivity.kt"]:
    with open(file_name, 'r') as f:
        content = f.read()
    
    # Replace Icon(imageVector = CallEnd, ...) with Icon(painter = painterResource(id = R.drawable.callrejected), ...)
    content = content.replace("imageVector = CallEnd", "painter = androidx.compose.ui.res.painterResource(id = R.drawable.callrejected)")
    content = content.replace("imageVector = VolumeUp", "imageVector = androidx.compose.material.icons.Icons.Default.Phone")
    content = content.replace("imageVector = MicOff", "imageVector = androidx.compose.material.icons.Icons.Default.Close")
    content = content.replace("imageVector = Mic", "imageVector = androidx.compose.material.icons.Icons.Default.Call")
    
    with open(file_name, 'w') as f:
        f.write(content)

