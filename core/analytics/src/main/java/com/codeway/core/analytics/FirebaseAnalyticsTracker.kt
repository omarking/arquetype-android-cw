package com.codeway.core.analytics

import android.os.Bundle
import com.google.firebase.analytics.FirebaseAnalytics
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Firebase Analytics implementation of [AnalyticsTracker].
 * Default provider included in the archetype. Zero cost, reliable, integrates with
 * Google Ads and Play Console acquisition reports.
 */
@Singleton
class FirebaseAnalyticsTracker @Inject constructor(
    private val firebaseAnalytics: FirebaseAnalytics
) : AnalyticsTracker {

    override fun trackScreen(screenName: String, params: Map<String, String>) {
        val bundle = Bundle().apply {
            putString(FirebaseAnalytics.Param.SCREEN_NAME, screenName)
            params.forEach { (key, value) -> putString(key, value) }
        }
        firebaseAnalytics.logEvent(FirebaseAnalytics.Event.SCREEN_VIEW, bundle)
        Timber.d("Analytics: screen_view → $screenName")
    }

    override fun trackEvent(eventName: String, params: Map<String, Any>) {
        val bundle = Bundle().apply {
            params.forEach { (key, value) ->
                when (value) {
                    is String -> putString(key, value)
                    is Int -> putInt(key, value)
                    is Long -> putLong(key, value)
                    is Double -> putDouble(key, value)
                    is Boolean -> putBoolean(key, value)
                    else -> putString(key, value.toString())
                }
            }
        }
        firebaseAnalytics.logEvent(eventName, bundle)
        Timber.d("Analytics: event → $eventName $params")
    }

    override fun trackConversion(conversionName: String, value: Double?, currency: String?) {
        val bundle = Bundle().apply {
            putString(FirebaseAnalytics.Param.ITEM_NAME, conversionName)
            value?.let { putDouble(FirebaseAnalytics.Param.VALUE, it) }
            currency?.let { putString(FirebaseAnalytics.Param.CURRENCY, it) }
        }
        firebaseAnalytics.logEvent(conversionName, bundle)
        Timber.d("Analytics: conversion → $conversionName (value=$value $currency)")
    }

    override fun setUserProperty(key: String, value: String) {
        firebaseAnalytics.setUserProperty(key, value)
    }

    override fun setUserId(userId: String?) {
        firebaseAnalytics.setUserId(userId)
    }

    override fun reset() {
        firebaseAnalytics.setUserId(null)
        firebaseAnalytics.resetAnalyticsData()
    }
}
