package dev.hermeskotlin.ui.sessions

import dev.hermeskotlin.core.profiles.Profile
import kotlin.test.Test
import kotlin.test.assertEquals

class MainHeaderTitleTest {
    private val profiles = listOf(
        Profile("default", isDefault = true),
        Profile("research", displayName = "Research"),
        Profile("writing", displayName = "Writing"),
    )

    @Test
    fun theActiveProfilesLabelIsTheTitle() {
        assertEquals("Research", mainHeaderTitle(profiles, "research"))
    }

    @Test
    fun switchingProfilesChangesTheTitle() {
        assertEquals("default", mainHeaderTitle(profiles, "default"))
        assertEquals("Research", mainHeaderTitle(profiles, "research"))
        assertEquals("Writing", mainHeaderTitle(profiles, "writing"))
    }

    @Test
    fun withOneProfileItsLabelIsStillTheTitle() {
        assertEquals("Research", mainHeaderTitle(listOf(Profile("research", displayName = "Research")), "research"))
    }

    @Test
    fun aDisplayLabelReplacesTheProfileName() {
        assertEquals("Research", mainHeaderTitle(listOf(Profile("research", displayName = "  Research  ")), "research"))
    }

    @Test
    fun aBlankDisplayLabelFallsBackToTheProfileName() {
        assertEquals("research", mainHeaderTitle(listOf(Profile("research", displayName = "  ")), "research"))
    }

    @Test
    fun withNoActiveProfileTheTitleStaysKyllene() {
        assertEquals("Kyllene", mainHeaderTitle(emptyList(), null))
        assertEquals("Kyllene", mainHeaderTitle(emptyList(), "research"))
        assertEquals("Kyllene", mainHeaderTitle(profiles, null))
        assertEquals("Kyllene", mainHeaderTitle(profiles, "gone"))
    }
}
