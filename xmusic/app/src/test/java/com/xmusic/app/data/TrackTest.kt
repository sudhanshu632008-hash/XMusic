package com.xmusic.app.data

import android.net.Uri
import org.junit.Assert.assertEquals
import org.junit.Test

class TrackTest {
    @Test
    fun trackKeepsItsLibraryMetadata() {
        val track = Track(
            id = 42L,
            title = "Night Drive",
            artist = "X Artist",
            album = "After Hours",
            durationMs = 215_000L,
            contentUri = Uri.parse("content://media/external/audio/media/42")
        )

        assertEquals(42L, track.id)
        assertEquals("Night Drive", track.title)
        assertEquals("X Artist", track.artist)
        assertEquals("After Hours", track.album)
        assertEquals(215_000L, track.durationMs)
        assertEquals("content://media/external/audio/media/42", track.contentUri.toString())
    }
}
