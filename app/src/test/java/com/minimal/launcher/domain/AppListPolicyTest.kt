package com.minimal.launcher.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AppListPolicyTest {

    private val mail = InstalledApp("com.mail", "com.mail.Main", "Mail")
    private val camera = InstalledApp("com.cam", "com.cam.Main", "Camera")
    private val bank = InstalledApp("com.bank", "com.bank.Main", "Bank")
    private val apps = listOf(mail, camera, bank)

    @Test
    fun drawer_lists_apps_alphabetically() {
        val labels = AppListPolicy.drawerApps(apps, LauncherSettings(), "").map { it.label }

        assertEquals(listOf("Bank", "Camera", "Mail"), labels)
    }

    @Test
    fun drawer_excludes_hidden_apps() {
        val settings = LauncherSettings().hide(bank.key)

        val labels = AppListPolicy.drawerApps(apps, settings, "").map { it.label }

        assertFalse("Bank" in labels)
    }

    @Test
    fun drawer_search_matches_case_insensitively() {
        val labels = AppListPolicy.drawerApps(apps, LauncherSettings(), "cAm").map { it.label }

        assertEquals(listOf("Camera"), labels)
    }

    @Test
    fun drawer_search_matches_renamed_label_not_system_label() {
        val settings = LauncherSettings().rename(mail.key, "Letters")

        val byNewName = AppListPolicy.drawerApps(apps, settings, "letters")
        val byOldName = AppListPolicy.drawerApps(apps, settings, "mail")

        assertEquals(1, byNewName.size)
        assertTrue(byOldName.isEmpty())
    }

    @Test
    fun favourites_keep_the_order_they_were_added_in() {
        val settings = LauncherSettings().toggleFavourite(mail.key).toggleFavourite(bank.key)

        val labels = AppListPolicy.favouriteApps(apps, settings).map { it.label }

        assertEquals(listOf("Mail", "Bank"), labels)
    }

    @Test
    fun favourites_skip_apps_that_are_no_longer_installed() {
        val settings = LauncherSettings().toggleFavourite(mail.key).toggleFavourite(camera.key)

        val labels = AppListPolicy.favouriteApps(listOf(mail), settings).map { it.label }

        assertEquals(listOf("Mail"), labels)
    }

    @Test
    fun hiding_an_app_removes_it_from_favourites() {
        val settings = LauncherSettings().toggleFavourite(bank.key).hide(bank.key)

        assertFalse(settings.isFavourite(bank.key))
    }

    @Test
    fun renaming_to_blank_restores_the_system_label() {
        val settings = LauncherSettings().rename(mail.key, "Letters").rename(mail.key, "  ")

        val label = AppListPolicy.drawerApps(apps, settings, "").first { it.key == mail.key }.label

        assertEquals("Mail", label)
    }

    @Test
    fun hidden_apps_lists_only_hidden_ones() {
        val settings = LauncherSettings().hide(camera.key)

        val labels = AppListPolicy.hiddenApps(apps, settings).map { it.label }

        assertEquals(listOf("Camera"), labels)
    }
}
