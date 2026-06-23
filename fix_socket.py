import os

def fix_file(filepath):
    if not os.path.exists(filepath):
        return
    with open(filepath, 'r') as f:
        content = f.read()

    # CallSocketManager.kt
    content = content.replace('com.inride.client.presentation.legacy.SplashActivity.mSocketRequestManager?.socket', 'com.inride.client.core.util.MyApplication.getInstance().getSocketRequestManager()?.socket')
    content = content.replace('import com.inride.client.presentation.legacy.SplashActivity', '')

    # CallViewModel.kt
    content = content.replace('(application as InRideApplication).socketManager?.socket', 'com.inride.client.core.util.MyApplication.getInstance().getSocketManager()?.socket')
    content = content.replace('(application as com.inride.client.InRideApplication).socketManager?.socket', 'com.inride.client.core.util.MyApplication.getInstance().getSocketManager()?.socket')
    content = content.replace('(application as MyApplication).socketManager?.socket', 'com.inride.client.core.util.MyApplication.getInstance().getSocketManager()?.socket')
    
    with open(filepath, 'w') as f:
        f.write(content)

fix_file("app/src/main/java/com/inride/client/core/network/call/socket/CallSocketManager.kt")
fix_file("app/src/main/java/com/inride/client/presentation/call/ui/CallViewModel.kt")
