package com.workout.workout_trainer

import android.app.Application
import dev.convex.android.ConvexClient
import dev.convex.android.initConvexLogging

/**
 * Application class that initializes ConvexClient for the lifetime of the app.
 */
class WorkoutTrainerApplication : Application() {
    lateinit var convex: ConvexClient
        private set

    override fun onCreate() {
        super.onCreate()

        // Initialize debug logging for Convex (logs to logcat)
        // Remove or disable in production builds
        if (BuildConfig.DEBUG) {
            initConvexLogging()
        }

        // Initialize ConvexClient with the deployment URL
        // Using buildConfigField to manage different URLs for debug/release
        convex = ConvexClient(BuildConfig.CONVEX_URL)
    }
}