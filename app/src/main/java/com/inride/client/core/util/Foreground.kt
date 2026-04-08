package com.inride.client.core.util

import android.app.Activity
import android.app.Application
import android.content.Context
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import com.inride.client.core.util.AppLogger
import java.util.concurrent.CopyOnWriteArrayList

/**
 * Usage:
 *
 * A. Create Application class
 * B. Insert Foreground.init(this); to onCreate() of Application class
 * C. call Foreground.get().isForeground() where you want.
 */
class Foreground private constructor() : Application.ActivityLifecycleCallbacks {
    private val logger = AppLogger.create<Foreground>()

    interface Listener {
        fun onBecameForeground()
        fun onBecameBackground()
    }

    private var foreground = false
    private var paused = true
    private val handler = Handler(Looper.getMainLooper())
    private val listeners = CopyOnWriteArrayList<Listener>()
    private var check: Runnable? = null

    val isForeground: Boolean
        get() = foreground

    val isBackground: Boolean
        get() = !foreground

    fun addListener(listener: Listener) {
        listeners.add(listener)
    }

    fun removeListener(listener: Listener) {
        listeners.remove(listener)
    }

    override fun onActivityResumed(activity: Activity) {
        paused = false
        val wasBackground = !foreground
        foreground = true

        check?.let {
            handler.removeCallbacks(it)
        }

        if (wasBackground) {
            logger.i("went foreground")
            for (l in listeners) {
                try {
                    l.onBecameForeground()
                } catch (exc: Exception) {
                    logger.e("Listener threw exception!", exc)
                }
            }
        } else {
            logger.i("still foreground")
        }
    }

    override fun onActivityPaused(activity: Activity) {
        paused = true

        check?.let {
            handler.removeCallbacks(it)
        }

        val runnable = Runnable {
            if (foreground && paused) {
                foreground = false
                logger.i("went background")
                for (l in listeners) {
                    try {
                        l.onBecameBackground()
                    } catch (exc: Exception) {
                        logger.e("Listener threw exception!", exc)
                    }
                }
            } else {
                logger.i("still foreground")
            }
        }
        check = runnable
        handler.`postDelayed`(runnable, CHECK_DELAY)
    }

    override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) {}
    override fun onActivityStarted(activity: Activity) {}
    override fun onActivityStopped(activity: Activity) {}
    override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) {}
    override fun onActivityDestroyed(activity: Activity) {}

    companion object {
        const val CHECK_DELAY: Long = 500
        
        @Volatile
        private var instance: Foreground? = null

        @JvmStatic
        fun init(application: Application): Foreground {
            return instance ?: synchronized(this) {
                instance ?: Foreground().also {
                    instance = it
                    application.registerActivityLifecycleCallbacks(it)
                }
            }
        }

        @JvmStatic
        fun get(application: Application): Foreground {
            return instance ?: init(application)
        }

        @JvmStatic
        fun get(ctx: Context): Foreground {
            val currentInstance = instance
            if (currentInstance == null) {
                val appCtx = ctx.applicationContext
                if (appCtx is Application) {
                    return init(appCtx)
                }
                throw IllegalStateException("Foreground is not initialised and cannot obtain the Application object")
            }
            return currentInstance
        }

        @JvmStatic
        fun get(): Foreground {
            return instance ?: throw IllegalStateException("Foreground is not initialised - invoke at least once with parameterised init/get")
        }
    }
}
