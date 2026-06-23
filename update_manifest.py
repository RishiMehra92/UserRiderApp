import re

manifest_path = "app/src/main/AndroidManifest.xml"
with open(manifest_path, 'r') as file:
    content = file.read()

entries = """
        <!-- In-App Calling Components -->
        <activity
            android:name="com.inride.client.presentation.call.ui.IncomingCallActivity"
            android:exported="false"
            android:screenOrientation="portrait"
            android:theme="@style/Theme.Bee"
            android:showOnLockScreen="true"
            android:turnScreenOn="true" />

        <activity
            android:name="com.inride.client.presentation.call.ui.ActiveCallActivity"
            android:exported="false"
            android:screenOrientation="portrait"
            android:theme="@style/Theme.Bee"
            android:showOnLockScreen="true"
            android:turnScreenOn="true" />

        <receiver
            android:name="com.inride.client.core.notifications.incomingcall.IncomingBroadCastReceiver"
            android:exported="true">
            <intent-filter>
                <action android:name="RECEIVE_CALL" />
            </intent-filter>
        </receiver>

        <service
            android:name="com.inride.client.core.notifications.incomingcall.IncomingService"
            android:exported="false"
            android:foregroundServiceType="location" />

        <service
            android:name="com.inride.client.core.network.call.service.CallForegroundService"
            android:exported="false"
            android:foregroundServiceType="microphone" />
"""

if "IncomingCallActivity" not in content:
    content = content.replace("</application>", entries + "\n    </application>")
    with open(manifest_path, 'w') as file:
        file.write(content)
