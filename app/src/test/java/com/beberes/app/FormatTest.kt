package com.beberes.app

import com.beberes.app.domain.formatSize
import org.junit.Assert.assertEquals
import org.junit.Test

class FormatTest {
    @Test fun bytes() = assertEquals("512 B", formatSize(512))
    @Test fun kilobytes() = assertEquals("1.5 KB", formatSize(1536))
    @Test fun gigabytes() = assertEquals("2.0 GB", formatSize(2L * 1024 * 1024 * 1024))
}
