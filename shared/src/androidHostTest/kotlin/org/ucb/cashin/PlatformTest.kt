package org.ucb.cashin
import kotlin.test.Test
import kotlin.test.assertEquals
class PlatformTest {
    @Test fun identificaAndroid() { assertEquals("Android", nombrePlataforma()) }
}
