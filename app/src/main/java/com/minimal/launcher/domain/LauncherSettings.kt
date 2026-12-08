package com.minimal.launcher.domain

import kotlinx.serialization.Serializable

enum class SwipeDirection { LEFT, RIGHT }

@Serializable
data class WeatherCity(val name: String, val latitude: Double, val longitude: Double)

@Serializable
data class LockWallpaperSettings(
    val enabled: Boolean = false,
    val intention: String = "",
    val showScreenTime: Boolean = true,
    val darkBackground: Boolean = true,
)

@Serializable
data class LauncherSettings(
    val favourites: List<String> = emptyList(),
    val hidden: Set<String> = emptySet(),
    val renames: Map<String, String> = emptyMap(),
    val swipeLeftApp: String? = null,
    val swipeRightApp: String? = null,
    val dailyLimitsMinutes: Map<String, Int> = emptyMap(),
    val mindfulDelayPackages: Set<String> = emptySet(),
    val mindfulDelaySeconds: Int = 10,
    val focusSchedules: List<FocusSchedule> = emptyList(),
    val notificationFilterEnabled: Boolean = false,
    val notificationAllowlist: Set<String> = emptySet(),
    val grayscaleEnabled: Boolean = false,
    val weatherCity: WeatherCity? = null,
    val showCalendar: Boolean = false,
    val lockWallpaper: LockWallpaperSettings = LockWallpaperSettings(),
    val onboardingDone: Boolean = false,
    val strictMode: Boolean = false,
    val blockShortVideos: Boolean = false,
    val showOpenTimer: Boolean = false,
    val openTimerPackages: Set<String> = emptySet(),
    val sessionTimerPackages: Set<String> = emptySet(),
    val adBlockEnabled: Boolean = false,
    val dnsProvider: DnsProvider = DnsProvider.ADGUARD,
    val customDnsHost: String = "",
    val showHomeSettingsButton: Boolean = true,
    val homeShowClock: Boolean = true,
    val homeShowDate: Boolean = true,
    val clockFormat: ClockFormat = ClockFormat.SYSTEM,
    val homeAlignment: HomeAlignment = HomeAlignment.START,
    val homeTextSize: HomeTextSize = HomeTextSize.MEDIUM,
    val doubleTapToLock: Boolean = true,
    val clockStyle: ClockStyle = ClockStyle.RING,
) {
    fun homeAppearance() = HomeAppearance(
        showClock = homeShowClock,
        showDate = homeShowDate,
        clockFormat = clockFormat,
        clockStyle = clockStyle,
        alignment = homeAlignment,
        textSize = homeTextSize,
        showSettingsButton = showHomeSettingsButton,
    )

    fun moveFavourite(key: String, offset: Int): LauncherSettings {
        val from = favourites.indexOf(key)
        val to = from + offset
        if (from < 0 || to !in favourites.indices) return this
        return copy(favourites = favourites.toMutableList().apply { add(to, removeAt(from)) })
    }

    fun adBlockHost(): String? = dnsProvider.host ?: customDnsHost.trim().takeIf { it.isNotEmpty() }

    fun isFavourite(key: AppKey) = key.value in favourites

    fun toggleFavourite(key: AppKey) =
        if (isFavourite(key)) copy(favourites = favourites - key.value)
        else copy(favourites = favourites + key.value)

    fun hide(key: AppKey) = copy(hidden = hidden + key.value, favourites = favourites - key.value)

    fun unhide(key: AppKey) = copy(hidden = hidden - key.value)

    fun rename(key: AppKey, label: String) =
        if (label.isBlank()) copy(renames = renames - key.value)
        else copy(renames = renames + (key.value to label.trim()))

    fun swipeApp(direction: SwipeDirection): AppKey? = when (direction) {
        SwipeDirection.LEFT -> swipeLeftApp
        SwipeDirection.RIGHT -> swipeRightApp
    }?.let(::AppKey)

    fun withSwipeApp(direction: SwipeDirection, key: AppKey?) = when (direction) {
        SwipeDirection.LEFT -> copy(swipeLeftApp = key?.value)
        SwipeDirection.RIGHT -> copy(swipeRightApp = key?.value)
    }

    fun withDailyLimit(packageName: String, minutes: Int?) =
        if (minutes == null) copy(dailyLimitsMinutes = dailyLimitsMinutes - packageName)
        else copy(dailyLimitsMinutes = dailyLimitsMinutes + (packageName to minutes))

    fun toggleMindfulDelay(packageName: String) =
        if (packageName in mindfulDelayPackages) copy(mindfulDelayPackages = mindfulDelayPackages - packageName)
        else copy(mindfulDelayPackages = mindfulDelayPackages + packageName)

    fun toggleSessionTimer(packageName: String) =
        if (packageName in sessionTimerPackages) copy(sessionTimerPackages = sessionTimerPackages - packageName)
        else copy(sessionTimerPackages = sessionTimerPackages + packageName)

    fun showsOpenTimer(packageName: String) = showOpenTimer || packageName in openTimerPackages

    fun toggleOpenTimer(packageName: String) =
        if (packageName in openTimerPackages) copy(openTimerPackages = openTimerPackages - packageName)
        else copy(openTimerPackages = openTimerPackages + packageName)

    fun upsertSchedule(schedule: FocusSchedule) =
        copy(focusSchedules = focusSchedules.filterNot { it.id == schedule.id } + schedule)

    fun removeSchedule(id: String) = copy(focusSchedules = focusSchedules.filterNot { it.id == id })
}
