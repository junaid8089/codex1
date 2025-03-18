import android.app.Activity
import android.app.Application
import android.os.Bundle

class AppLifecycleObserver : Application.ActivityLifecycleCallbacks {

    private var activityCount = 0
    var currentActivity: Activity? = null  // ✅ Store the current activity

    fun isAppInForeground(): Boolean {
        return activityCount > 0
    }
    fun getCurrentActivityName(): String {
        return currentActivity?.javaClass?.simpleName ?: "Unknown"
    }
    override fun onActivityResumed(activity: Activity) {
        activityCount++
        currentActivity = activity  // ✅ Update current activity
    }

    override fun onActivityPaused(activity: Activity) {
        activityCount--
    }

    override fun onActivityStarted(activity: Activity) {}

    override fun onActivityStopped(activity: Activity) {}

    override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) {}

    override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) {
        currentActivity = activity  // ✅ Update current activity
    }

    override fun onActivityDestroyed(activity: Activity) {
        if (currentActivity == activity) {
            currentActivity = null  // ✅ Clear reference if destroyed
        }
    }
}
