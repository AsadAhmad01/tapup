package com.asad.tapup.gesturebridge

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ResolveInfo
import android.util.Log

class DelegationController(private val context: Context) {

    companion object {
        private const val PREFS_NAME = "DelegationPrefs"
        private const val KEY_REAL_LAUNCHER_PACKAGE = "real_launcher_package"
        private const val KEY_REAL_LAUNCHER_CLASS = "real_launcher_class"
    }

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun getSavedRealLauncher(): Intent? {
        val pkg = prefs.getString(KEY_REAL_LAUNCHER_PACKAGE, null)
        val cls = prefs.getString(KEY_REAL_LAUNCHER_CLASS, null)
        if (pkg != null && cls != null) {
            val intent = Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_HOME)
                setClassName(pkg, cls)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED
            }
            return intent
        }
        return null
    }

    fun saveRealLauncher(resolveInfo: ResolveInfo) {
        val pkg = resolveInfo.activityInfo.packageName
        val cls = resolveInfo.activityInfo.name
        prefs.edit()
            .putString(KEY_REAL_LAUNCHER_PACKAGE, pkg)
            .putString(KEY_REAL_LAUNCHER_CLASS, cls)
            .apply()
    }

    fun clearSavedLauncher() {
        prefs.edit().clear().apply()
    }

    fun getAvailableLaunchers(): List<ResolveInfo> {
        val pm = context.packageManager
        val intent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_HOME)
        }
        val flags = PackageManager.MATCH_DEFAULT_ONLY or PackageManager.MATCH_ALL
        val launchers = pm.queryIntentActivities(intent, flags)

        // Filter out our own proxy launcher
        val myPackage = context.packageName
        return launchers.filter { it.activityInfo.packageName != myPackage }
    }

    fun delegateToRealLauncher(): Boolean {
        var intent = getSavedRealLauncher()
        
        if (intent == null) {
            val launchers = getAvailableLaunchers()
            if (launchers.isNotEmpty()) {
                // For simplicity first time: just pick the first available one that is not us.
                // In a complete app, we'd prompt the user.
                saveRealLauncher(launchers[0])
                intent = getSavedRealLauncher()
            }
        }

        if (intent != null) {
            try {
                Log.d("DelegationController", "Delegating to: ${intent.component?.packageName}")
                context.startActivity(intent)
                return true
            } catch (e: Exception) {
                Log.e("DelegationController", "Error delegating: ${e.message}")
            }
        } else {
            Log.e("DelegationController", "No real launcher found. Package queries might be blocked.")
        }
        return false
    }
}
