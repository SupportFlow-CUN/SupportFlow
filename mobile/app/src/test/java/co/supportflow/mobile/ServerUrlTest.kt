package co.supportflow.mobile

import co.supportflow.mobile.data.normalizeServerUrl
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ServerUrlTest {
    @Test
    fun removesSpacesAndTrailingSlash() {
        assertEquals("http://192.168.1.5:3000", normalizeServerUrl(" http://192.168.1.5:3000/ "))
    }

    @Test
    fun rejectsInvalidAddresses() {
        listOf("", "192.168.1.5:3000", "ftp://servidor", "http://").forEach {
            assertNull(it, normalizeServerUrl(it))
        }
    }
}