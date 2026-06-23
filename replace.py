import os

files = [
    "app/src/main/java/com/inride/client/core/network/call/api/CallRepository.kt",
    "app/src/main/java/com/inride/client/core/network/call/api/CallApi.kt",
    "app/src/main/java/com/inride/client/core/network/call/ringtone/CallRingtoneManager.kt",
    "app/src/main/java/com/inride/client/core/network/call/service/CallForegroundService.kt",
    "app/src/main/java/com/inride/client/core/network/call/webrtc/WebRtcManager.kt",
    "app/src/main/java/com/inride/client/core/network/call/socket/CallSocketManager.kt",
    "app/src/main/java/com/inride/client/core/notifications/incomingcall/IncomingConstants.kt",
    "app/src/main/java/com/inride/client/core/notifications/incomingcall/IncomingBroadCastReceiver.kt",
    "app/src/main/java/com/inride/client/core/notifications/incomingcall/IncomingService.kt",
    "app/src/main/java/com/inride/client/core/notifications/incomingcall/NotificationMessageRequest.kt",
    "app/src/main/java/com/inride/client/domain/common/entity/calling/ChatNotificationRequest.kt",
    "app/src/main/java/com/inride/client/domain/call/entity/CallModels.kt",
    "app/src/main/java/com/inride/client/presentation/call/ui/CallViewModel.kt",
    "app/src/main/java/com/inride/client/presentation/call/ui/IncomingCallActivity.kt",
    "app/src/main/java/com/inride/client/presentation/call/ui/CallSharedUi.kt",
    "app/src/main/java/com/inride/client/presentation/call/ui/ActiveCallActivity.kt"
]

for f in files:
    if os.path.exists(f):
        with open(f, 'r') as file:
            content = file.read()
        
        content = content.replace("package com.inride.", "package com.inride.client.")
        content = content.replace("import com.inride.", "import com.inride.client.")
        
        with open(f, 'w') as file:
            file.write(content)
