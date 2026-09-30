package com.notezap.app

import kotlin.test.Test
import kotlin.test.assertEquals

class SanityTest {
    @Test
    fun appNameIsNoteZap() {
        assertEquals("NoteZap", AppInfo.APP_NAME)
    }
}
