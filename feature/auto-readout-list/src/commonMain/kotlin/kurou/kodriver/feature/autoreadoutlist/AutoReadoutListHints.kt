package kurou.kodriver.feature.autoreadoutlist

internal fun autoReadoutItemStartIndex(
    isPreReleaseNoticeShown: Boolean,
    isGt7Ps5DesktopHintShown: Boolean = false,
): Int = 1 + (if (isPreReleaseNoticeShown) 1 else 0) + (if (isGt7Ps5DesktopHintShown) 1 else 0)
