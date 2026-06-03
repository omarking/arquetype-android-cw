package com.codeway.core.analytics

/**
 * Centralized event name constants for analytics.
 * Every feature should add its event names here to maintain a single catalog.
 *
 * Naming convention: <category>_<action>_<target>
 * Examples: auth_login_success, cart_add_item, payment_complete
 */
object AnalyticsEvents {

    // Auth
    const val AUTH_LOGIN_SUCCESS = "auth_login_success"
    const val AUTH_LOGIN_FAILED = "auth_login_failed"
    const val AUTH_REGISTER_SUCCESS = "auth_register_success"
    const val AUTH_LOGOUT = "auth_logout"

    // Onboarding
    const val ONBOARDING_STARTED = "onboarding_started"
    const val ONBOARDING_COMPLETED = "onboarding_completed"
    const val ONBOARDING_SKIPPED = "onboarding_skipped"
    const val ONBOARDING_PAGE_VIEWED = "onboarding_page_viewed"

    // Navigation
    const val NAV_SCREEN_VIEWED = "nav_screen_viewed"
    const val NAV_TAB_CHANGED = "nav_tab_changed"

    // Engagement
    const val ENGAGEMENT_SHARE = "engagement_share"
    const val ENGAGEMENT_SEARCH = "engagement_search"
    const val ENGAGEMENT_FILTER = "engagement_filter"
    const val ENGAGEMENT_PULL_REFRESH = "engagement_pull_refresh"

    // Errors
    const val ERROR_API_CALL = "error_api_call"
    const val ERROR_CRASH = "error_crash"

    // Business (customize per project)
    const val BUSINESS_ITEM_VIEWED = "business_item_viewed"
    const val BUSINESS_ITEM_FAVORITED = "business_item_favorited"
    const val BUSINESS_ORDER_PLACED = "business_order_placed"
    const val BUSINESS_PAYMENT_COMPLETED = "business_payment_completed"
}

/**
 * Common parameter keys for analytics events.
 */
object AnalyticsParams {
    const val ITEM_ID = "item_id"
    const val ITEM_NAME = "item_name"
    const val CATEGORY = "category"
    const val SOURCE = "source"
    const val METHOD = "method"
    const val ERROR_CODE = "error_code"
    const val ERROR_MESSAGE = "error_message"
    const val PAGE_INDEX = "page_index"
    const val SEARCH_TERM = "search_term"
    const val VALUE = "value"
    const val CURRENCY = "currency"
}
