package com.minimal.launcher.domain

import kotlinx.serialization.Serializable

enum class SwipeDirection { LEFT, RIGHT }

@Serializable
data class LauncherSettings(
    val favourites: List<String> = emptyList(),
    val hidden: Set<String> = emptySet(),
    val renames: Map<String, String> = emptyMap(),
    val swipeLeftApp: String? = null,
    val swipeRightApp: String? = null,
) {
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
}
