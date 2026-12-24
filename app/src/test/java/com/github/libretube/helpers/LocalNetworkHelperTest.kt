package com.github.libretube.helpers

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LocalNetworkHelperTest {
    @Test
    fun localHosts() {
        for (host in listOf(
            "192.168.1.10", "10.0.0.5", "172.16.0.1", "169.254.1.1", "fd12:3456::1", "fe80::1", "nas.local"
        )) {
            assertTrue(host, LocalNetworkHelper.isLocalHost(host))
        }
    }

    @Test
    fun publicAndLoopbackHosts() {
        for (host in listOf("1.1.1.1", "172.32.0.1", "2606:4700:4700::1111", "127.0.0.1", "::1")) {
            assertFalse(host, LocalNetworkHelper.isLocalHost(host))
        }
    }
}
