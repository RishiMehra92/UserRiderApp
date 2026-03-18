package com.inride.client

import com.inride.client.core.util.MyApplication
import dagger.hilt.android.HiltAndroidApp

/**
 * NEW Application class with @HiltAndroidApp for Hilt dependency injection.
 *
 * Extends the existing MyApplication (which extends MultiDexApplication)
 * so ALL existing logic (socket init, Firebase, lifecycle callbacks,
 * getInstance(), REF_SMART_APPLICATION, isOnline(), appVersion(),
 * deviceName(), osVersion(), country(), getIPAddress(), getNetworkType(),
 * refreshDeviceToken(), mMessageReceiver, ActivityLifecycleCallbacks, etc.)
 * continues to work exactly as before.
 *
 * 823 references to MyApplication across 78 files remain valid because
 * InRideApplication IS-A MyApplication (inheritance).
 *
 * AndroidManifest.xml points to:
 *   android:name=".InRideApplication"
 *
 * This means:
 * - MyApplication.getInstance() returns this instance (upcast to MyApplication)
 * - MyApplication.REF_SMART_APPLICATION is set in MyApplication.onCreate()
 * - All socket managers, Firebase token, Foreground tracking, Facebook events
 *   are initialized by MyApplication.onCreate() which runs via super.onCreate()
 * - Hilt generates the DI component graph at compile time and injects via
 *   the @HiltAndroidApp annotation on this subclass
 *
 * When we migrate more screens in the future, we can gradually move logic
 * from MyApplication.java into this class. For now, the old class remains
 * the single source of truth for all existing functionality.
 */
@HiltAndroidApp
class InRideApplication : MyApplication()
