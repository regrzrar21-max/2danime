package com.example.firebase

import android.content.Context
import android.content.Intent
import android.util.Log
import com.example.BuildConfig
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.appcheck.FirebaseAppCheck
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory
import com.google.firebase.appcheck.recaptcha.RecaptchaAppCheckProviderFactory

private const val TAG = "AppCheckInit"

private const val DEBUG_TOKEN_EXTRA = "FIREBASE_APP_CHECK_DEBUG_TOKEN"
private const val DEBUG_STORE_PREFIX = "com.google.firebase.appcheck.debug.store."
private const val DEBUG_SECRET_KEY = "com.google.firebase.appcheck.debug.secret"
private const val RECAPTCHA_SITE_KEY_RES = "recaptcha_site_key"

private fun ensureDefaultFirebaseApp(context: Context): FirebaseApp? {
    val existingApps = FirebaseApp.getApps(context)
    if (existingApps.isNotEmpty()) {
        return FirebaseApp.getInstance()
    }

    FirebaseApp.initializeApp(context)?.let { return it }

    return try {
        val fallbackOptions = FirebaseOptions.Builder()
            .setApplicationId("1:000000000000:android:0000000000000000")
            .setProjectId("local-fallback-project")
            .setApiKey("AIzaSyDummyKeyForFallbackOnly000000000")
            .build()
        FirebaseApp.initializeApp(context, fallbackOptions)
    } catch (t: Throwable) {
        Log.e(TAG, "Failed to create fallback FirebaseApp", t)
        null
    }
}

fun configureAppCheck(context: Context, intent: Intent?) {
    try {
        val appContext = context.applicationContext ?: context
        val app = ensureDefaultFirebaseApp(appContext)
        if (app == null) {
            Log.w(TAG, "FirebaseApp unavailable; skipping AppCheck")
            return
        }

        val appCheck = FirebaseAppCheck.getInstance(app)

        if (BuildConfig.DEBUG) {
            val debugToken = intent?.getStringExtra(DEBUG_TOKEN_EXTRA)
            if (!debugToken.isNullOrEmpty()) {
                val persistenceKey = app.persistenceKey
                val prefs = appContext.getSharedPreferences(
                    "$DEBUG_STORE_PREFIX$persistenceKey",
                    Context.MODE_PRIVATE
                )
                prefs.edit()
                    .putString(DEBUG_SECRET_KEY, debugToken)
                    .commit()
                Log.d(TAG, "App Check debug secret saved")
            } else {
                Log.w(TAG, "No debug token found in intent")
            }

            appCheck.installAppCheckProviderFactory(
                DebugAppCheckProviderFactory.getInstance()
            )
            Log.d(TAG, "DebugAppCheckProviderFactory installed")
        } else {
            val resId = appContext.resources.getIdentifier(
                RECAPTCHA_SITE_KEY_RES,
                "string",
                appContext.packageName
            )
            if (resId != 0) {
                val siteKey = appContext.getString(resId)
                if (siteKey.isNotBlank()) {
                    appCheck.installAppCheckProviderFactory(
                        RecaptchaAppCheckProviderFactory.getInstance(siteKey)
                    )
                    Log.d(TAG, "RecaptchaAppCheckProviderFactory installed")
                } else {
                    Log.e(TAG, "recaptcha_site_key string is blank")
                }
            } else {
                Log.e(TAG, "recaptcha_site_key resource not found")
            }
        }
    } catch (t: Throwable) {
        Log.e(TAG, "Failed to initialize Firebase AppCheck", t)
    }
}
