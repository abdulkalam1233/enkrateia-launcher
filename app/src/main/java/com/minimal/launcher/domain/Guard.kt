package com.minimal.launcher.domain

object ShortFormVideo {
    private val feedViewIds = mapOf(
        "com.google.android.youtube" to listOf("reel_recycler", "reel_player_page_container", "reel_watch_player"),
        "com.instagram.android" to listOf("clips_viewer_view_pager", "clips_video_container"),
    )

    val packages: Set<String> = feedViewIds.keys

    fun viewIdsFor(packageName: String): List<String> =
        feedViewIds[packageName].orEmpty().map { "$packageName:id/$it" }
}

data class AppSession(val packageName: String, val minutes: Int, val endsAtMillis: Long) {
    fun remainingMillis(nowMillis: Long) = (endsAtMillis - nowMillis).coerceAtLeast(0)

    fun isOver(nowMillis: Long) = nowMillis >= endsAtMillis
}

fun formatClock(millis: Long): String {
    val totalSeconds = millis / 1_000
    val hours = totalSeconds / 3_600
    val minutes = (totalSeconds % 3_600) / 60
    val seconds = totalSeconds % 60
    return if (hours > 0) "%d:%02d:%02d".format(hours, minutes, seconds) else "%d:%02d".format(minutes, seconds)
}

enum class DnsProvider(val host: String?) {
    ADGUARD("dns.adguard-dns.com"),
    MULLVAD("adblock.dns.mullvad.net"),
    CUSTOM(null),
}
