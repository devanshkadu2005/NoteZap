package com.studynotes.app

import kotlin.test.Test
import kotlin.test.assertEquals

class SanityTest {
    @Test
    fun appNameIsThePlaceholderConstant() {
        assertEquals("[AppName]", AppInfo.APP_NAME)
    }
}
