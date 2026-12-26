
package com.antiads.ai

object AdBlocker {

    private val blockedDomains = setOf(
        "doubleclick.net",
        "googlesyndication.com",
        "googleadservices.com",
        "adservice.google.com",
        "adnxs.com",
        "adcolony.com",
        "unityads.unity3d.com",
        "applovin.com",
        "vungle.com",
        "scorecardresearch.com",
        "adsrvr.org",
        "adform.net",
        "taboola.com",
        "outbrain.com",
        "smartadserver.com",
        "casalemedia.com",
        "criteo.com",
        "pubmatic.com",
        "rubiconproject.com"
    )

    fun shouldBlock(domain: String): Boolean {
        val host = domain
            .lowercase()
            .trim()
            .trimEnd('.')

        return blockedDomains.any { blocked ->
            host == blocked || host.endsWith(".$blocked")
        }
    }
}
