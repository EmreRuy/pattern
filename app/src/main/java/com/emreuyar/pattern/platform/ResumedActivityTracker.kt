package com.emreuyar.pattern.platform

import android.app.Activity
import android.app.Application
import android.os.Bundle
import java.lang.ref.WeakReference
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Knows the activity in the foreground, for the few system screens that need one to be opened from,
 * such as the store's purchase screen, so that no view model has to hold an activity.
 */
@Singleton
class ResumedActivityTracker @Inject constructor() : Application.ActivityLifecycleCallbacks {

    private var resumed: WeakReference<Activity>? = null

    /** The activity in the foreground, or null while the app is in the background. */
    val activity: Activity? get() = resumed?.get()

    override fun onActivityResumed(activity: Activity) {
        resumed = WeakReference(activity)
    }

    override fun onActivityPaused(activity: Activity) {
        if (resumed?.get() === activity) resumed = null
    }

    override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) = Unit
    override fun onActivityStarted(activity: Activity) = Unit
    override fun onActivityStopped(activity: Activity) = Unit
    override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) = Unit
    override fun onActivityDestroyed(activity: Activity) = Unit
}
