import os

filepath = "app/src/main/java/com/inride/client/presentation/call/ui/CallViewModel.kt"
with open(filepath, 'r') as f:
    content = f.read()

content = content.replace("com.inride.client.InRideApplication.isCallActive", "com.inride.client.core.util.MyApplication.isCallActive")

with open(filepath, 'w') as f:
    f.write(content)
