package com.bgm.personal.ui

internal const val DEFAULT_RECENT_MATCHES_COUNT = 5
internal const val MIN_RECENT_MATCHES_COUNT = 1
internal const val MAX_RECENT_MATCHES_COUNT = 20

internal fun isValidRecentMatchesCount(count: Int): Boolean =
    count in MIN_RECENT_MATCHES_COUNT..MAX_RECENT_MATCHES_COUNT
