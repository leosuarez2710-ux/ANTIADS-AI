
package com.antiads.ai

import java.util.Locale

object AdBlocker {

    private val blockedDomains = setOf(
        // Google Ads
        "doubleclick.net",
        "googlesyndication.com",
        "googleadservices.com",
        "adservice.google.com",
        "google-analytics.com",
        "googletagservices.com",
        "googletagmanager.com",
        "pagead2.googlesyndication.com",

        // Redes publicitarias
        "adnxs.com",
        "advertising.com",
        "adsrvr.org",
        "adform.net",
        "adcolony.com",
        "applovin.com",
        "vungle.com",
        "unityads.unity3d.com",
        "unity.com",
        "smartadserver.com",
        "casalemedia.com",
        "criteo.com",
        "pubmatic.com",
        "rubiconproject.com",
        "openx.net",
        "bidswitch.net",
        "33across.com",
        "media.net",
        "zedo.com",

        // Publicidad y seguimiento
        "taboola.com",
        "outbrain.com",
        "scorecardresearch.com",
        "moatads.com",
        "popads.net",
        "propellerads.com",
        "lijit.com",
        "quantserve.com",
        "demdex.net",
        "exelator.com",
        "bluekai.com",
        "rlcdn.com",
        "agkn.com",
        "eyeota.net",
        "serving-sys.com",
        "adroll.com",
        "sharethrough.com",
        "indexexchange.com",
        "yieldmo.com",
        "inmobi.com"
    ).map { it.lowercase(Locale.ROOT) }.toSet()

    fun shouldBlock(domain: String): Boolean {

        val host = domain
            .trim()
            .trimEnd('.')
            .lowercase(Locale.ROOT)

        if (host.isEmpty()) return false

        return blockedDomains.any { blocked ->
            host == blocked || host.endsWith(".$blocked")
        }
    }
}
