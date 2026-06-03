package com.codeway.core.analytics

/**
 * Abstraction for analytics tracking.
 * Allows swapping providers (Firebase, Mixpanel, Amplitude) without
 * changing feature code. Each feature tracks events via this interface.
 *
 * Startups benefit from this abstraction:
 * - Start with Firebase Analytics (free)
 * - Migrate to paid solutions as the business scales
 * - A/B test analytics providers without code changes
 */
interface AnalyticsTracker {

    /**
     * Track a screen view.
     */
    fun trackScreen(screenName: String, params: Map<String, String> = emptyMap())

    /**
     * Track a user action event.
     */
    fun trackEvent(eventName: String, params: Map<String, Any> = emptyMap())

    /**
     * Track a conversion event (purchase, signup, etc.)
     */
    fun trackConversion(conversionName: String, value: Double? = null, currency: String? = null)

    /**
     * Set a user property for segmentation.
     */
    fun setUserProperty(key: String, value: String)

    /**
     * Set user ID for cross-device tracking.
     */
    fun setUserId(userId: String?)

    /**
     * Reset analytics state (on logout).
     */
    fun reset()
}
